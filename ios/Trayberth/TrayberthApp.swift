import SwiftUI

@main
struct TrayberthApp: App {
    @State private var viewModel = TrayberthViewModel()

    var body: some Scene {
        WindowGroup {
            FloorPlanView(viewModel: viewModel)
        }
    }
}
