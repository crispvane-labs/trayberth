import SwiftUI

struct MacSettingsSheetView: View {
    let themeMode: ThemeMode
    let stallBorders: StallBorders
    let onSelectThemeMode: (ThemeMode) -> Void
    let onSaveStallBorders: (_ top: String, _ bottom: String, _ left: String, _ right: String) -> Void
    let onResetStallBorders: () -> Void
    let onDismiss: (() -> Void)?

    @State private var topInput: String
    @State private var bottomInput: String
    @State private var leftInput: String
    @State private var rightInput: String

    init(
        themeMode: ThemeMode,
        stallBorders: StallBorders,
        onSelectThemeMode: @escaping (ThemeMode) -> Void,
        onSaveStallBorders: @escaping (_ top: String, _ bottom: String, _ left: String, _ right: String) -> Void,
        onResetStallBorders: @escaping () -> Void,
        onDismiss: (() -> Void)? = nil
    ) {
        self.themeMode = themeMode
        self.stallBorders = stallBorders
        self.onSelectThemeMode = onSelectThemeMode
        self.onSaveStallBorders = onSaveStallBorders
        self.onResetStallBorders = onResetStallBorders
        self.onDismiss = onDismiss
        self._topInput = State(initialValue: stallBorders.top)
        self._bottomInput = State(initialValue: stallBorders.bottom)
        self._leftInput = State(initialValue: stallBorders.left)
        self._rightInput = State(initialValue: stallBorders.right)
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                HStack {
                    Text("Settings")
                        .font(.title2.bold())
                    Spacer()
                    if let onDismiss {
                        Button("Done") { onDismiss() }
                            .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 36, horizontalPadding: 14))
                    }
                }

                // Mandatory Settings -> Switch Light/Dark modes
                Text("Switch Light/Dark modes")
                    .font(.headline)

                HStack(spacing: 10) {
                    ForEach(ThemeMode.allCases, id: \.self) { mode in
                        let isSelected = themeMode == mode
                        let label = isSelected ? "✓ \(mode.label)" : mode.label
                        Button {
                            onSelectThemeMode(mode)
                        } label: {
                            Text(label)
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 42, horizontalPadding: 10))
                        .accessibilityAddTraits(isSelected ? .isSelected : [])
                    }
                }

                Divider()

                VStack(alignment: .leading, spacing: 4) {
                    Text("Food Court Border Stall Names")
                        .font(.headline)
                    Text("Customize the 4 border stall labels for your local mall. Saved strictly on this Mac (blank restores default; avoid entering sensitive personal data).")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }

                MacStallField(title: "Top Border Stall", text: Binding(
                    get: { topInput },
                    set: { topInput = TrayberthPreferences.sanitizeLiveStallInput($0) }
                ))
                MacStallField(title: "Bottom Border Stall", text: Binding(
                    get: { bottomInput },
                    set: { bottomInput = TrayberthPreferences.sanitizeLiveStallInput($0) }
                ))
                MacStallField(title: "Left Border Stall", text: Binding(
                    get: { leftInput },
                    set: { leftInput = TrayberthPreferences.sanitizeLiveStallInput($0) }
                ))
                MacStallField(title: "Right Border Stall", text: Binding(
                    get: { rightInput },
                    set: { rightInput = TrayberthPreferences.sanitizeLiveStallInput($0) }
                ))

                HStack(spacing: 12) {
                    Button {
                        onResetStallBorders()
                        topInput = StallBorders.defaultTop
                        bottomInput = StallBorders.defaultBottom
                        leftInput = StallBorders.defaultLeft
                        rightInput = StallBorders.defaultRight
                    } label: {
                        Text("Reset Defaults")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 42, horizontalPadding: 14))

                    Button {
                        onSaveStallBorders(topInput, bottomInput, leftInput, rightInput)
                        onDismiss?()
                    } label: {
                        Text("Save Names")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 42, horizontalPadding: 14))
                }
                .padding(.top, 4)
            }
            .padding(20)
        }
        .frame(minWidth: 440, minHeight: 500)
    }
}

private struct MacStallField: View {
    let title: String
    @Binding var text: String

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title)
                .font(.caption.weight(.medium))
                .foregroundStyle(.secondary)
            TextField(title, text: $text)
                .textFieldStyle(.plain)
                .padding(.horizontal, 10)
                .frame(minHeight: 36)
                .background(
                    RoundedRectangle(cornerRadius: 8, style: .continuous)
                        .strokeBorder(Color.secondary.opacity(0.45), lineWidth: 1.2)
                )
        }
    }
}
