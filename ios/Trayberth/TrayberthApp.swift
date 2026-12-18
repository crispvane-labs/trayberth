import SwiftUI

@main
struct TrayberthApp: App {
    @State private var viewModel = TrayberthViewModel()

    private var colorSchemeOverride: ColorScheme? {
        switch viewModel.themeMode {
        case .system: return nil
        case .light: return .light
        case .dark: return .dark
        }
    }

    var body: some Scene {
        WindowGroup {
            FloorPlanView(viewModel: viewModel)
                .preferredColorScheme(colorSchemeOverride)
        }
    }
}
