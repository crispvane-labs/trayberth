import SwiftUI

public struct HelpSheetView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var expandedTopicID: String?

    public init() {}

    public var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 10) {
                    ForEach(HelpCatalog.topics) { topic in
                        let isExpanded = expandedTopicID == topic.id
                        HelpTopicCardView(
                            topic: topic,
                            isExpanded: isExpanded,
                            onToggle: {
                                expandedTopicID = isExpanded ? nil : topic.id
                            }
                        )
                    }
                }
                .padding(20)
            }
            .navigationTitle("Help")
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

private struct HelpTopicCardView: View {
    let topic: HelpTopic
    let isExpanded: Bool
    let onToggle: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Button(action: onToggle) {
                HStack {
                    Text(topic.title)
                        .font(.subheadline.weight(.semibold))
                        .foregroundStyle(.primary)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Text(isExpanded ? "Hide" : "Open")
                        .font(.caption.weight(.semibold))
                        .foregroundStyle(.secondary)
                }
                .frame(minHeight: 48)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityAddTraits(.isButton)
            .accessibilityValue(isExpanded ? "Expanded" : "Collapsed")

            if !isExpanded {
                Text(topic.summary)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            } else {
                Text(topic.body)
                    .font(.footnote)
                    .foregroundStyle(.primary)
                    .textSelection(.enabled)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .background(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .fill(Color(.secondarySystemBackground))
        )
    }
}
