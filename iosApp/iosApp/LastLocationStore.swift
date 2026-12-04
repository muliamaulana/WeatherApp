import Foundation
import SharedLogic

protocol LastLocationStore {
    func getLastLocation() -> Location?

    func saveLastLocation(_ location: Location)
}

final class UserDefaultsLastLocationStore: LastLocationStore {
    private let defaults: UserDefaults

    init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
    }

    func getLastLocation() -> Location? {
        guard
            let name = defaults.string(forKey: Keys.name),
            let latitude = defaults.object(forKey: Keys.latitude) as? Double,
            let longitude = defaults.object(forKey: Keys.longitude) as? Double
        else {
            return nil
        }

        let id = defaults.object(forKey: Keys.id) as? Int64

        return Location(
            id: id.map { KotlinLong(value: $0) },
            name: name,
            country: defaults.string(forKey: Keys.country) ?? "",
            adminArea: defaults.string(forKey: Keys.adminArea),
            latitude: latitude,
            longitude: longitude
        )
    }

    func saveLastLocation(_ location: Location) {
        defaults.set(location.name, forKey: Keys.name)
        defaults.set(location.country, forKey: Keys.country)
        defaults.set(location.latitude, forKey: Keys.latitude)
        defaults.set(location.longitude, forKey: Keys.longitude)
        defaults.set(location.id?.int64Value, forKey: Keys.id)
        defaults.set(location.adminArea, forKey: Keys.adminArea)
    }

    private enum Keys {
        static let id = "last_location_id"
        static let name = "last_location_name"
        static let country = "last_location_country"
        static let adminArea = "last_location_admin_area"
        static let latitude = "last_location_latitude"
        static let longitude = "last_location_longitude"
    }
}
