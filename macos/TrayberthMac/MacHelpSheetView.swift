import SwiftUI

/// Strictly macOS Help sheet: omits "About" from Help because "About Trayberth"
/// belongs exclusively under the "Trayberth" application menu on macOS.
struct MacHelpSheetView: View {
    let initialTopicID: String?
    let onDismiss: () -> Void

    @State private var expandedTopicID: String?

    init(initialTopicID: String? = nil, onDismiss: @escaping () -> Void) {
        self.initialTopicID = initialTopicID
        self.onDismiss = onDismiss
        self._expandedTopicID = State(initialValue: initialTopicID)
    }

    static var macHelpTopics: [HelpTopic] {
        HelpCatalog.topics.filter { $0.id != "about" }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                HStack {
                    Text("Help")
                        .font(.title2.bold())
                    Spacer()
                    Button("Done") { onDismiss() }
                        .buttonStyle(TrayberthMonochromeButtonStyle(minHeight: 36, horizontalPadding: 14))
                }

                ForEach(Self.macHelpTopics) { topic in
                    let isExpanded = expandedTopicID == topic.id
                    VStack(alignment: .leading, spacing: 8) {
                        Button {
                            expandedTopicID = isExpanded ? nil : topic.id
                        } label: {
                            HStack {
                                Text(topic.title)
                                    .font(.subheadline.weight(.semibold))
                                    .foregroundStyle(.primary)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                Text(isExpanded ? "Hide" : "Open")
                                    .font(.caption.weight(.semibold))
                                    .foregroundStyle(.secondary)
                            }
                            .frame(minHeight: 40)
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
                                .font(.callout)
                                .foregroundStyle(.primary)
                                .textSelection(.enabled)
                        }
                    }
                    .padding(.horizontal, 14)
                    .padding(.vertical, 10)
                    .background(
                        RoundedRectangle(cornerRadius: 10, style: .continuous)
                            .fill(Color(nsColor: .controlBackgroundColor))
                    )
                }
            }
            .padding(20)
        }
        .frame(minWidth: 460, minHeight: 460)
    }
}
