import SwiftUI

public struct FloorPlanView: View {
    @Bindable var viewModel: TrayberthViewModel
    @FocusState private var isInputFocused: Bool
    @State private var showHelp = false
    @State private var showSettings = false

    public init(viewModel: TrayberthViewModel) {
        self.viewModel = viewModel
    }

    private var inputBinding: Binding<String> {
        Binding(
            get: { viewModel.inputText },
            set: { viewModel.onInputChanged($0) }
        )
    }

    public var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    // Header row: Trayberth + subtitle on left; Settings on right (Help added left of Settings in Feature 3)
                    HStack(alignment: .center, spacing: 8) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Trayberth")
                                .font(.title2.bold())
                                .lineLimit(1)
                            Text("Food Court Available Table Finder")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                                .lineLimit(1)
                        }

                        Spacer(minLength: 8)

                        // Alphabetically ordered menu bar row: Help, Settings
                        Button("Help") {
                            isInputFocused = false
                            showHelp = true
                        }
                        .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 48, horizontalPadding: 12))

                        Button("Settings") {
                            isInputFocused = false
                            showSettings = true
                        }
                        .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 48, horizontalPadding: 12))
                    }

                    // Single digits-only numeric textbox above the square
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Enter the number of available tables (between 1 to 88)")
                            .font(.footnote.weight(.medium))
                            .foregroundStyle(.secondary)

                        TextField("1 - 88", text: inputBinding)
                            .keyboardType(.numberPad)
                            .focused($isInputFocused)
                            .padding(.horizontal, 12)
                            .frame(minHeight: 48)
                            .background(
                                RoundedRectangle(cornerRadius: 10, style: .continuous)
                                    .strokeBorder(
                                        viewModel.validationError != nil ? Color.red : Color.secondary.opacity(0.45),
                                        lineWidth: 1.5
                                    )
                            )

                        if let error = viewModel.validationError {
                            Text(error)
                                .font(.caption)
                                .foregroundStyle(.red)
                        } else if viewModel.availableCount == 0 {
                            Text("No tables entered — 100% unavailable (red with diagonal lines)")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        } else {
                            Text(
                                "\(viewModel.availableCount) of 88 available (solid green) • " +
                                    "\(viewModel.cluster.unavailableCount) unavailable (red diagonal lines)"
                            )
                            .font(.caption)
                            .foregroundStyle(.secondary)
                        }
                    }

                    HStack {
                        Spacer()
                        Button("Shuffle Spot") {
                            isInputFocused = false
                            viewModel.onShuffleSpot()
                        }
                        .buttonStyle(TrayberthMonochromeButtonStyle())
                        .disabled(viewModel.availableCount == 0)
                    }

                    // 2D Food Court Square (1:1) with 4 stall borders & 88-table organic gel
                    FoodCourtSquareView(
                        cluster: viewModel.cluster,
                        stallBorders: viewModel.stallBorders
                    )
                    .padding(.top, 4)

                    // Colour & pattern legend card (WCAG 2.2 AA & VoiceOver)
                    AvailabilityLegendView(
                        availableCount: viewModel.availableCount,
                        unavailableCount: viewModel.cluster.unavailableCount,
                        availabilityPercent: viewModel.availabilityPercent
                    )
                    .padding(.top, 4)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 12)
            }
            .toolbar {
                ToolbarItemGroup(placement: .keyboard) {
                    Spacer()
                    Button("Done") {
                        isInputFocused = false
                    }
                }
            }
            .sheet(isPresented: $showHelp) {
                HelpSheetView()
            }
            .sheet(isPresented: $showSettings) {
                SettingsSheetView(
                    themeMode: viewModel.themeMode,
                    stallBorders: viewModel.stallBorders,
                    onSelectThemeMode: viewModel.onThemeModeSelected,
                    onSaveStallBorders: viewModel.onSaveStallBorders,
                    onResetStallBorders: viewModel.onResetStallBorders
                )
            }
        }
    }
}
