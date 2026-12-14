import XCTest

final class WeatherAppUITests: XCTestCase {

    private var app: XCUIApplication!

    override func setUpWithError() throws {
        continueAfterFailure = false
        app = XCUIApplication()
        app.launch()
    }

    func testToolbarButtonsAreVisible() {
        XCTAssertTrue(app.buttons["Cari kota"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["Gunakan lokasi saya"].exists)
    }

    func testWeatherOrErrorIsShown() {
        let weather = app.staticTexts["Kelembapan"]
        let error = app.staticTexts["Gagal memuat cuaca"]

        let appeared = NSPredicate { _, _ in
            weather.exists || error.exists
        }
        let expectation = XCTNSPredicateExpectation(
            predicate: appeared,
            object: nil
        )

        XCTAssertEqual(
            XCTWaiter().wait(for: [expectation], timeout: 30),
            .completed
        )
    }

    func testSearchSheetOpensAndCloses() {
        let searchButton = app.buttons["Cari kota"]
        XCTAssertTrue(searchButton.waitForExistence(timeout: 10))

        searchButton.tap()

        XCTAssertTrue(app.navigationBars["Cari Kota"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.searchFields["Cari kota..."].exists)

        let searchBar = app.navigationBars["Cari Kota"]
        searchBar.buttons.firstMatch.tap()

        let closeButton = app.buttons["Tutup"]
        XCTAssertTrue(closeButton.waitForExistence(timeout: 5))
        closeButton.tap()

        let closed = XCTNSPredicateExpectation(
            predicate: NSPredicate(format: "exists == false"),
            object: searchBar
        )

        XCTAssertEqual(
            XCTWaiter().wait(for: [closed], timeout: 5),
            .completed
        )
    }
}
