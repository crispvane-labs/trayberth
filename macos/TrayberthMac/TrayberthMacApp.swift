import AppKit
import SwiftUI

final class TrayberthMacAppDelegate: NSObject, NSApplicationDelegate {
    var reopenMainWindow: (() -> Void)?

    /// Passes the Mac App Store "Invisible Window" Reopen Test:
    /// clicking the Dock icon after closing the main window via red X reopens it cleanly.
    func applicationShouldHandleReopen(_ sender: NSApplication, hasVisibleWindows flag: Bool) -> Bool {
        if !flag {
            reopenMainWindow?()
        }
        return true
    }
}

@main
struct TrayberthMacApp: App {
    @NSApplicationDelegateAdaptor(TrayberthMacAppDelegate.self) private var appDelegate
    @Environment(\.openWindow) private var openWindow
    @State private var viewModel = TrayberthViewModel()

    private var colorSchemeOverride: ColorScheme? {
        switch viewModel.themeMode {
        case .system: return nil
        case .light: return .light
        case .dark: return .dark
        }
    }

    var body: some Scene {
        Window("Trayberth", id: "main") {
            MacFloorPlanView(viewModel: viewModel)
                .preferredColorScheme(colorSchemeOverride)
                .onAppear {
                    appDelegate.reopenMainWindow = {
                        openWindow(id: "main")
                        NSApp.activate(ignoringOtherApps: true)
                    }
                }
        }
        .defaultSize(width: 560, height: 740)
        .commands {
            // Reopen main window from File menu (paired with Dock reopen delegate)
            CommandGroup(replacing: .newItem) {
                Button("Show Trayberth Window") {
                    openWindow(id: "main")
                    NSApp.activate(ignoringOtherApps: true)
                }
                .keyboardShortcut("n", modifiers: [.command])
            }
        }
    }
}
