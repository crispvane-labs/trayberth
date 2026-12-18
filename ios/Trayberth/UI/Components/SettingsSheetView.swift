import SwiftUI

public struct SettingsSheetView: View {
    public let themeMode: ThemeMode
    public let stallBorders: StallBorders
    public let onSelectThemeMode: (ThemeMode) -> Void
    public let onSaveStallBorders: (_ top: String, _ bottom: String, _ left: String, _ right: String) -> Void
    public let onResetStallBorders: () -> Void

    @Environment(\.dismiss) private var dismiss

    @State private var topInput: String
    @State private var bottomInput: String
    @State private var leftInput: String
    @State private var rightInput: String

    public init(
        themeMode: ThemeMode,
        stallBorders: StallBorders,
        onSelectThemeMode: @escaping (ThemeMode) -> Void,
        onSaveStallBorders: @escaping (_ top: String, _ bottom: String, _ left: String, _ right: String) -> Void,
        onResetStallBorders: @escaping () -> Void
    ) {
        self.themeMode = themeMode
        self.stallBorders = stallBorders
        self.onSelectThemeMode = onSelectThemeMode
        self.onSaveStallBorders = onSaveStallBorders
        self.onResetStallBorders = onResetStallBorders
        self._topInput = State(initialValue: stallBorders.top)
        self._bottomInput = State(initialValue: stallBorders.bottom)
        self._leftInput = State(initialValue: stallBorders.left)
        self._rightInput = State(initialValue: stallBorders.right)
    }

    public var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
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
                            .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 48, horizontalPadding: 8))
                            .accessibilityAddTraits(isSelected ? .isSelected : [])
                        }
                    }

                    Divider()

                    // Local custom border stall names
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Food Court Border Stall Names")
                            .font(.headline)
                        Text("Customize the 4 border stall labels for your local mall. Saved strictly on this device (blank restores default; avoid entering sensitive personal data).")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }

                    StallField(title: "Top Border Stall", text: Binding(
                        get: { topInput },
                        set: { topInput = TrayberthPreferences.sanitizeLiveStallInput($0) }
                    ))
                    StallField(title: "Bottom Border Stall", text: Binding(
                        get: { bottomInput },
                        set: { bottomInput = TrayberthPreferences.sanitizeLiveStallInput($0) }
                    ))
                    StallField(title: "Left Border Stall", text: Binding(
                        get: { leftInput },
                        set: { leftInput = TrayberthPreferences.sanitizeLiveStallInput($0) }
                    ))
                    StallField(title: "Right Border Stall", text: Binding(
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
                        .buttonStyle(TrayberthMonochromeButtonStyle())

                        Button {
                            onSaveStallBorders(topInput, bottomInput, leftInput, rightInput)
                            dismiss()
                        } label: {
                            Text("Save Names")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(TrayberthMonochromeButtonStyle())
                    }
                    .padding(.top, 4)
                }
                .padding(20)
            }
            .navigationTitle("Settings")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Done") { dismiss() }
                        .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 36, horizontalPadding: 12))
                }
            }
        }
    }
}

private struct StallField: View {
    let title: String
    @Binding var text: String

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title)
                .font(.caption.weight(.medium))
                .foregroundStyle(.secondary)
            TextField(title, text: $text)
                .padding(.horizontal, 12)
                .frame(minHeight: 44)
                .background(
                    RoundedRectangle(cornerRadius: 10, style: .continuous)
                        .strokeBorder(Color.secondary.opacity(0.45), lineWidth: 1.2)
                )
        }
    }
}
