import SwiftUI

public struct FoodCourtSquareView: View {
    public let cluster: GelCluster
    public let stallBorders: StallBorders

    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    @State private var displayedCells: Set<GridCell>

    public init(cluster: GelCluster, stallBorders: StallBorders) {
        self.cluster = cluster
        self.stallBorders = stallBorders
        self._displayedCells = State(initialValue: cluster.availableCells)
    }

    private var accessibilityMapDescription: String {
        let zoneLabel = cluster.zoneCount == 1 ? "1 green zone" : "\(cluster.zoneCount) green zones"
        return "Food court 2D floor plan square. " +
            "Top border: \(stallBorders.top). Bottom border: \(stallBorders.bottom). " +
            "Left border: \(stallBorders.left). Right border: \(stallBorders.right). " +
            "\(cluster.availableCount) of \(OrganicGelEngine.totalTables) tables available in solid green (\(zoneLabel)); " +
            "\(cluster.unavailableCount) tables unavailable in red with diagonal lines."
    }

    public var body: some View {
        let isDark = colorScheme == .dark

        VStack(spacing: 6) {
            StallLabelView(text: stallBorders.top)

            HStack(spacing: 4) {
                VerticalStallLabelView(text: stallBorders.left, clockwise: false)
                    .frame(width: 24)

                GeometryReader { _ in
                    Canvas { context, size in
                        drawUnavailableRedGel(context: &context, size: size, isDark: isDark)
                        drawAvailableGreenGel(
                            context: &context,
                            size: size,
                            cells: displayedCells,
                            isDark: isDark
                        )

                        let frameStroke: CGFloat = 3
                        let frameRect = CGRect(
                            x: frameStroke / 2,
                            y: frameStroke / 2,
                            width: size.width - frameStroke,
                            height: size.height - frameStroke
                        )
                        context.stroke(
                            Path(frameRect),
                            with: .color(TrayberthPalette.squareBorder(isDark: isDark)),
                            lineWidth: frameStroke
                        )
                    }
                    .clipped()
                }
                .aspectRatio(1, contentMode: .fit)
                .accessibilityElement(children: .ignore)
                .accessibilityLabel(accessibilityMapDescription)

                VerticalStallLabelView(text: stallBorders.right, clockwise: true)
                    .frame(width: 24)
            }

            StallLabelView(text: stallBorders.bottom)
        }
        .onChange(of: cluster) { _, newValue in
            if reduceMotion {
                displayedCells = newValue.availableCells
            } else {
                withAnimation(.easeInOut(duration: 0.28)) {
                    displayedCells = newValue.availableCells
                }
            }
        }
    }

    private func drawUnavailableRedGel(context: inout GraphicsContext, size: CGSize, isDark: Bool) {
        let fullRect = CGRect(origin: .zero, size: size)
        context.fill(Path(fullRect), with: .color(TrayberthPalette.redFill(isDark: isDark)))

        let stripeSpacing: CGFloat = 12
        let stripeWidth: CGFloat = 2.5
        let maxSpan = size.width + size.height
        var stripePath = Path()
        var offset: CGFloat = -size.height
        while offset <= maxSpan {
            stripePath.move(to: CGPoint(x: offset, y: 0))
            stripePath.addLine(to: CGPoint(x: offset + size.height, y: size.height))
            offset += stripeSpacing
        }
        context.stroke(stripePath, with: .color(TrayberthPalette.redStripe), lineWidth: stripeWidth)
    }

    private func drawAvailableGreenGel(
        context: inout GraphicsContext,
        size: CGSize,
        cells: Set<GridCell>,
        isDark: Bool
    ) {
        guard !cells.isEmpty else { return }

        let greenFill = TrayberthPalette.greenFill(isDark: isDark)
        let fullRect = CGRect(origin: .zero, size: size)

        if cells.count == OrganicGelEngine.totalTables {
            context.fill(Path(fullRect), with: .color(greenFill))
            context.fill(
                Path(fullRect),
                with: .linearGradient(
                    Gradient(colors: [TrayberthPalette.greenGloss, .clear]),
                    startPoint: .zero,
                    endPoint: CGPoint(x: size.width * 0.65, y: size.height * 0.65)
                )
            )
            return
        }

        let cellW = size.width / CGFloat(OrganicGelEngine.gridColumns)
        let cellH = size.height / CGFloat(OrganicGelEngine.gridRows)
        let cornerRadius = min(cellW, cellH) * 0.42

        var gelPath = Path()
        for cell in cells {
            let cx = (CGFloat(cell.col) + 0.5) * cellW
            let cy = (CGFloat(cell.row) + 0.5) * cellH
            let halfW = cellW * 0.515
            let halfH = cellH * 0.515

            let rect = CGRect(
                x: cx - halfW,
                y: cy - halfH,
                width: halfW * 2,
                height: halfH * 2
            )
            gelPath.addRoundedRect(in: rect, cornerSize: CGSize(width: cornerRadius, height: cornerRadius))

            if cells.contains(GridCell(row: cell.row, col: cell.col + 1)) {
                gelPath.addRect(CGRect(x: cx, y: cy - halfH, width: cellW, height: halfH * 2))
            }
            if cells.contains(GridCell(row: cell.row + 1, col: cell.col)) {
                gelPath.addRect(CGRect(x: cx - halfW, y: cy, width: halfW * 2, height: cellH))
            }
        }

        // Draw outer white rim FIRST at double width (4 pt) so opaque green fill covers all
        // interior contours completely (true zero interior lines + crisp 2 pt outer separator)
        context.stroke(gelPath, with: .color(TrayberthPalette.greenRim), lineWidth: 4)
        context.fill(gelPath, with: .color(greenFill))

        context.drawLayer { layer in
            layer.clip(to: gelPath)
            layer.fill(
                Path(fullRect),
                with: .linearGradient(
                    Gradient(colors: [TrayberthPalette.greenGloss, .clear]),
                    startPoint: .zero,
                    endPoint: CGPoint(x: size.width * 0.75, y: size.height * 0.75)
                )
            )
        }
    }
}

private struct StallLabelView: View {
    let text: String

    var body: some View {
        Text(text)
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(.primary)
            .lineLimit(1)
            .truncationMode(.tail)
    }
}

private struct VerticalStallLabelView: View {
    let text: String
    let clockwise: Bool

    var body: some View {
        Text(text)
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(.primary)
            .lineLimit(1)
            .fixedSize()
            .rotationEffect(.degrees(clockwise ? 90 : -90))
    }
}
