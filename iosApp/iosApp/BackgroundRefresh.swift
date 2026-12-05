import BackgroundTasks
import Foundation
import SharedLogic

enum BackgroundRefresh {
    static let taskIdentifier = "com.muliamaulana.weatherapp.refresh"

    static func register(
        service: WeatherService,
        lastLocationStore: LastLocationStore
    ) {
        BGTaskScheduler.shared.register(
            forTaskWithIdentifier: taskIdentifier,
            using: nil
        ) { task in
            guard let task = task as? BGAppRefreshTask else { return }
            schedule()

            let work = Task {
                let location = lastLocationStore.getLastLocation()
                    ?? WeatherObservable.defaultLocation
                do {
                    let weather = try await service.getWeather(
                        latitude: location.latitude,
                        longitude: location.longitude
                    )
                    // cachedAt tidak nil berarti jaringan gagal dan yang kembali hanya cache lama.
                    task.setTaskCompleted(success: weather.cachedAt == nil)
                } catch {
                    task.setTaskCompleted(success: false)
                }
            }
            task.expirationHandler = {
                work.cancel()
            }
        }
    }

    static func schedule() {
        let request = BGAppRefreshTaskRequest(identifier: taskIdentifier)
        request.earliestBeginDate = Date(timeIntervalSinceNow: 60 * 60)
        try? BGTaskScheduler.shared.submit(request)
    }
}
