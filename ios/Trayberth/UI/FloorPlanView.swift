import SwiftUI

public struct FloorPlanView: View {
    @Bindable var viewModel: TrayberthViewModel
    @FocusState private var isInputFocused: Bool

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
                    // Header subtitle directly below Trayberth title
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Trayberth")
                            .font(.title2.bold())
                            .lineLimit(1)
                        Text("Food Court Available Table Finder")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                            .lineLimit(1)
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
        }
    }
}
