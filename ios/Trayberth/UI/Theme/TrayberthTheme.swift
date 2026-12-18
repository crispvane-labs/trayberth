import SwiftUI

public enum TrayberthPalette {
    // WCAG 2.2 SC 1.4.11 compliant palette matching verified Android v0.6.0
    public static func greenFill(isDark: Bool) -> Color {
        isDark
            ? Color(red: 0x38 / 255.0, green: 0x8E / 255.0, blue: 0x3C / 255.0)
            : Color(red: 0x2E / 255.0, green: 0x7D / 255.0, blue: 0x32 / 255.0)
    }

    public static let greenGloss = Color(red: 0xA5 / 255.0, green: 0xD6 / 255.0, blue: 0xA7 / 255.0, opacity: 0.33)
    public static let greenRim = Color.white

    public static func redFill(isDark: Bool) -> Color {
        isDark
            ? Color(red: 0xB7 / 255.0, green: 0x1C / 255.0, blue: 0x1C / 255.0)
            : Color(red: 0xC6 / 255.0, green: 0x28 / 255.0, blue: 0x28 / 255.0)
    }

    public static let redStripe = Color(red: 0xFF / 255.0, green: 0xCD / 255.0, blue: 0xD2 / 255.0)

    public static func squareBorder(isDark: Bool) -> Color {
        isDark
            ? Color(red: 0xCF / 255.0, green: 0xD8 / 255.0, blue: 0xDC / 255.0)
            : Color(red: 0x26 / 255.0, green: 0x32 / 255.0, blue: 0x38 / 255.0)
    }
}

/// High-contrast monochrome button style with four rounded corners:
/// - Light mode: pure black background, pure white foreground
/// - Dark mode: pure white background, pure black foreground
public struct TrayberthMonochromeButtonStyle: ButtonStyle {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.isEnabled) private var isEnabled

    private let minHeight: CGFloat
    private let horizontalPadding: CGFloat

    public init(minHeight: CGFloat = 48, horizontalPadding: CGFloat = 16) {
        self.minHeight = minHeight
        self.horizontalPadding = horizontalPadding
    }

    public func makeBody(configuration: Configuration) -> some View {
        let isDark = colorScheme == .dark
        let bg: Color = {
            if !isEnabled {
                return isDark
                    ? Color(red: 0x9E / 255.0, green: 0x9E / 255.0, blue: 0x9E / 255.0)
                    : Color(red: 0x61 / 255.0, green: 0x61 / 255.0, blue: 0x61 / 255.0)
            }
            return isDark ? .white : .black
        }()
        let fg: Color = isDark ? .black : .white

        configuration.label
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(fg)
            .padding(.horizontal, horizontalPadding)
            .frame(minHeight: minHeight)
            .background(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .fill(bg)
            )
            .opacity(configuration.isPressed ? 0.82 : 1.0)
    }
}
