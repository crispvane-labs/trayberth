import SwiftUI

public struct AvailabilityLegendView: View {
    public let availableCount: Int
    public let unavailableCount: Int
    public let availabilityPercent: Int

    @Environment(\.colorScheme) private var colorScheme

    public init(availableCount: Int, unavailableCount: Int, availabilityPercent: Int) {
        self.availableCount = availableCount
        self.unavailableCount = unavailableCount
        self.availabilityPercent = availabilityPercent
    }

    public var body: some View {
        let isDark = colorScheme == .dark
        let announcement = "\(availableCount) of \(OrganicGelEngine.totalTables) tables available " +
            "(\(availabilityPercent) percent). \(unavailableCount) tables unavailable."

        HStack(spacing: 12) {
            LegendSwatchView(
                label: "Available: \(availableCount) / \(OrganicGelEngine.totalTables) (\(availabilityPercent)%)",
                fillColor: TrayberthPalette.greenFill(isDark: isDark),
                stripeColor: nil
            )
            .frame(maxWidth: .infinity, alignment: .leading)

            LegendSwatchView(
                label: "Unavailable: \(unavailableCount) / \(OrganicGelEngine.totalTables)",
                fillColor: TrayberthPalette.redFill(isDark: isDark),
                stripeColor: TrayberthPalette.redStripe
            )
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(Color(.secondarySystemBackground))
        )
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(announcement)
    }
}

private struct LegendSwatchView: View {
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
                .font(.caption.weight(.semibold))
                .foregroundStyle(.primary)
        }
    }
}
