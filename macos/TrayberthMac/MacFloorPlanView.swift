import SwiftUI

struct MacFloorPlanView: View {
    @Bindable var viewModel: TrayberthViewModel
    @Binding var showSettingsSheet: Bool
    @Binding var activeHelpTopicID: String?
    @Binding var showHelpSheet: Bool

    private var inputBinding: Binding<String> {
        Binding(
            get: { viewModel.inputText },
            set: { viewModel.onInputChanged($0) }
        )
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                // Header: Trayberth + subtitle on left; alphabetically ordered Help, Settings on right
                HStack(alignment: .center, spacing: 8) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Trayberth")
                            .font(.title.bold())
                            .lineLimit(1)
                        Text("Food Court Available Table Finder")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                            .lineLimit(1)
                    }

                    Spacer(minLength: 12)

                    Button("Help") {
                        activeHelpTopicID = nil
                        showHelpSheet = true
                    }
                    .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 40, horizontalPadding: 14))

                    Button("Settings") {
                        showSettingsSheet = true
                    }
                    .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 40, horizontalPadding: 14))
                }

                // Single digits-only numeric textbox above the square
                VStack(alignment: .leading, spacing: 6) {
                    Text("Enter the number of available tables (between 1 to 88)")
                        .font(.callout.weight(.medium))
                        .foregroundStyle(.secondary)

                    HStack(spacing: 12) {
                        TextField("1 - 88", text: inputBinding)
                            .textFieldStyle(.plain)
                            .padding(.horizontal, 12)
                            .frame(minHeight: 42)
                            .background(
                                RoundedRectangle(cornerRadius: 10, style: .continuous)
                                    .strokeBorder(
                                        viewModel.validationError != nil ? Color.red : Color.secondary.opacity(0.45),
                                        lineWidth: 1.5
                                    )
                            )

                        Button("Shuffle Spot") {
                            viewModel.onShuffleSpot()
                        }
                        .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 42, horizontalPadding: 16))
                        .disabled(viewModel.availableCount == 0)
                    }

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

                // 2D Food Court Square (1:1) with 4 stall borders & 88-table multi-zone organic gel
                FoodCourtSquareView(
                    cluster: viewModel.cluster,
                    stallBorders: viewModel.stallBorders
                )
                .frame(maxWidth: 460)
                .frame(maxWidth: .infinity, alignment: .center)
                .padding(.top, 4)

                // Concise colour & pattern legend card (WCAG 2.2 AA & VoiceOver)
                MacAvailabilityLegendView(
                    availableCount: viewModel.availableCount,
                    unavailableCount: viewModel.cluster.unavailableCount,
                    availabilityPercent: viewModel.availabilityPercent
                )
                .padding(.top, 2)
            }
            .padding(22)
        }
        .frame(minWidth: 520, minHeight: 680)
        .sheet(isPresented: $showHelpSheet) {
            MacHelpSheetView(
                initialTopicID: activeHelpTopicID,
                onDismiss: { showHelpSheet = false }
            )
        }
        .sheet(isPresented: $showSettingsSheet) {
            MacSettingsSheetView(
                themeMode: viewModel.themeMode,
                stallBorders: viewModel.stallBorders,
                onSelectThemeMode: viewModel.onThemeModeSelected,
                onSaveStallBorders: viewModel.onSaveStallBorders,
                onResetStallBorders: viewModel.onResetStallBorders,
                onDismiss: { showSettingsSheet = false }
            )
        }
    }
}

private struct MacAvailabilityLegendView: View {
    let availableCount: Int
    let unavailableCount: Int
    let availabilityPercent: Int

    @Environment(\.colorScheme) private var colorScheme

    var body: some View {
        let isDark = colorScheme == .dark
        let announcement = "\(availableCount) of \(OrganicGelEngine.totalTables) tables available " +
            "(\(availabilityPercent) percent). \(unavailableCount) tables unavailable."

        HStack(spacing: 16) {
            MacLegendSwatchView(
                label: "Available: \(availableCount) / \(OrganicGelEngine.totalTables) (\(availabilityPercent)%)",
                fillColor: TrayberthPalette.greenFill(isDark: isDark),
                stripeColor: nil
            )
            .frame(maxWidth: .infinity, alignment: .leading)

            MacLegendSwatchView(
                label: "Unavailable: \(unavailableCount) / \(OrganicGelEngine.totalTables)",
                fillColor: TrayberthPalette.redFill(isDark: isDark),
                stripeColor: TrayberthPalette.redStripe
            )
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .fill(Color(nsColor: .controlBackgroundColor))
        )
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(announcement)
    }
}

private struct MacLegendSwatchView: View {
    let label: String
    let fillColor: Color
    let stripeColor: Color?

    var body: some View {
        HStack(spacing: 8) {
            Canvas { context, size in
                let rect = CGRect(origin: .zero, size: size)
                context.fill(Path(rect), with: .color(fillColor))
                if let stripeColor {
                    var path = Path()
                    var offset: CGFloat = -size.height
                    while offset <= size.width + size.height {
                        path.move(to: CGPoint(x: offset, y: 0))
                        path.addLine(to: CGPoint(x: offset + size.height, y: size.height))
                        offset += 6
                    }
                    context.stroke(path, with: .color(stripeColor), lineWidth: 1.8)
                }
            }
            .frame(width: 20, height: 20)
            .clipShape(RoundedRectangle(cornerRadius: 5, style: .continuous))

            Text(label)
                .font(.callout.weight(.semibold))
                .foregroundStyle(.primary)
        }
    }
}
