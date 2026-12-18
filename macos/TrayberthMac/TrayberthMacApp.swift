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
    @State private var showSettingsSheet = false
    @State private var showHelpSheet = false
    @State private var activeHelpTopicID: String?

    private var colorSchemeOverride: ColorScheme? {
        switch viewModel.themeMode {
        case .system: return nil
        case .light: return .light
        case .dark: return .dark
        }
    }

    var body: some Scene {
        Window("Trayberth", id: "main") {
            MacFloorPlanView(
                viewModel: viewModel,
                showSettingsSheet: $showSettingsSheet,
                activeHelpTopicID: $activeHelpTopicID,
                showHelpSheet: $showHelpSheet
            )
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

            // Single-instance Settings menu with Switch Light/Dark modes nested inside
            CommandMenu("Settings") {
                Menu("Switch Light/Dark modes") {
                    ForEach(ThemeMode.allCases, id: \.self) { mode in
                        Button(viewModel.themeMode == mode ? "✓ \(mode.label)" : mode.label) {
                            viewModel.onThemeModeSelected(mode)
                        }
                    }
                }
                Divider()
                Button("Customize Stall Names…") {
                    openWindow(id: "main")
                    NSApp.activate(ignoringOtherApps: true)
                    showSettingsSheet = true
                }
            }

            // Standardized macOS Help menu (omits About, which remains under the Trayberth menu)
            CommandGroup(replacing: .help) {
                ForEach(MacHelpSheetView.macHelpTopics) { topic in
                    Button(topic.title) {
                        openWindow(id: "main")
                        NSApp.activate(ignoringOtherApps: true)
                        activeHelpTopicID = topic.id
                        showHelpSheet = true
                    }
                }
            }
        }

        // Standard macOS Settings scene (Cmd+,)
        Settings {
            MacSettingsSheetView(
                themeMode: viewModel.themeMode,
                stallBorders: viewModel.stallBorders,
                onSelectThemeMode: viewModel.onThemeModeSelected,
                onSaveStallBorders: viewModel.onSaveStallBorders,
                onResetStallBorders: viewModel.onResetStallBorders
            )
            .preferredColorScheme(colorSchemeOverride)
        }
    }
}
