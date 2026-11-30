import UIKit

enum KeyboardOrbRole {
    case normal
    case functionKey
    case accentAction
    case orbButton
}

/// Memory-efficient CoreGraphics keycap / water-drop orb view tailored for iOS Keyboard Extension (~50 MB watchdog safe).
final class LiquidGlassKeyButton: UIButton {
    var palette: GboardPalette? {
        didSet { setNeedsDisplay() }
    }
    var orbRole: KeyboardOrbRole = .normal {
        didSet { setNeedsDisplay() }
    }
    var isCircularOrb: Bool = false {
        didSet { setNeedsDisplay() }
    }
    var isCapsulePill: Bool = false {
        didSet { setNeedsDisplay() }
    }
    var hintText: String? {
        didSet { setNeedsDisplay() }
    }

    override var isHighlighted: Bool {
        didSet {
            if oldValue != isHighlighted {
                setNeedsDisplay()
                UIView.animate(
                    withDuration: isHighlighted ? 0.06 : 0.22,
                    delay: 0,
                    options: [.allowUserInteraction, .curveEaseOut]
                ) {
                    self.transform = self.isHighlighted
                        ? CGAffineTransform(scaleX: 0.93, y: 0.93)
                        : .identity
                }
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        contentMode = .redraw
        isOpaque = false
        backgroundColor = .clear
        adjustsImageWhenHighlighted = false
        showsTouchWhenHighlighted = false
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func draw(_ rect: CGRect) {
        guard let ctx = UIGraphicsGetCurrentContext(), let palette else { return }
        let insetRect = rect.insetBy(dx: 0.75, dy: 0.75)
        let radius: CGFloat
        if isCircularOrb || isCapsulePill {
            radius = min(insetRect.width, insetRect.height) / 2.0
        } else {
            radius = palette.isLiquidGlass ? 11.5 : 7.0
        }

        let path = UIBezierPath(roundedRect: insetRect, cornerRadius: radius)

        if !palette.isLiquidGlass {
            let fillColor: UIColor
            switch orbRole {
            case .accentAction:
                fillColor = UIColor(palette.accent)
            case .functionKey, .orbButton:
                fillColor = UIColor(hex: palette.keyFunctionHex)
            case .normal:
                fillColor = UIColor(hex: palette.keyBackgroundHex)
            }
            let effective = isHighlighted ? fillColor.withAlphaComponent(0.76) : fillColor
            ctx.saveGState()
            if !palette.isAmoled {
                ctx.setShadow(
                    offset: CGSize(width: 0, height: 1),
                    blur: 0.6,
                    color: UIColor.black.withAlphaComponent(palette.isDark ? 0.34 : 0.18).cgColor
                )
            }
            effective.setFill()
            path.fill()
            ctx.restoreGState()
            drawSuperscriptHintIfNeeded(in: insetRect, palette: palette)
            return
        }

        // 3D Water-Drop / Frosted Keycap Lens
        ctx.saveGState()
        path.addClip()

        let colors: [CGColor]
        switch orbRole {
        case .accentAction:
            colors = [
                UIColor(palette.accent).withAlphaComponent(0.95).cgColor,
                UIColor(palette.accent).cgColor
            ]
        case .functionKey, .orbButton:
            if orbRole == .orbButton {
                colors = [
                    UIColor(hex: palette.orbBodyTopHex).withAlphaComponent(0.92).cgColor,
                    UIColor(hex: palette.orbBodyMidHex).withAlphaComponent(0.88).cgColor,
                    UIColor(hex: palette.orbBodyBotHex).withAlphaComponent(0.94).cgColor
                ]
            } else if palette.isAmoled {
                colors = [UIColor(hex: 0x263046).cgColor, UIColor(hex: 0x06080E).cgColor, UIColor(hex: 0x1B2336).cgColor]
            } else {
                let topFn = UIColor(hex: palette.keyFunctionHex).withAlphaComponent(0.92)
                let midFn = UIColor(hex: palette.orbBodyMidHex).withAlphaComponent(0.88)
                let botFn = UIColor(hex: palette.keyFunctionHex).withAlphaComponent(0.94)
                colors = [topFn.cgColor, midFn.cgColor, botFn.cgColor]
            }
        case .normal:
            if palette.isAmoled {
                colors = [UIColor(hex: 0x1D2333).cgColor, UIColor(hex: 0x0D1018).cgColor, UIColor(hex: 0x171D2B).cgColor]
            } else {
                colors = [
                    UIColor(hex: palette.keyBackgroundHex).withAlphaComponent(0.94).cgColor,
                    UIColor(hex: palette.orbBodyMidHex).withAlphaComponent(0.86).cgColor,
                    UIColor(hex: palette.keyBackgroundHex).withAlphaComponent(0.94).cgColor
                ]
            }
        }

        let space = CGColorSpaceCreateDeviceRGB()
        let locations: [CGFloat] = colors.count == 3 ? [0.0, 0.55, 1.0] : [0.0, 1.0]
        if let grad = CGGradient(colorsSpace: space, colors: colors as CFArray, locations: locations) {
            ctx.drawLinearGradient(
                grad,
                start: CGPoint(x: insetRect.minX, y: insetRect.minY),
                end: CGPoint(x: insetRect.maxX, y: insetRect.maxY),
                options: []
            )
        }

        // Upper-left water-drop specular dome
        let domeAlpha: CGFloat = palette.isDark || palette.isAmoled ? 0.34 : 0.72
        let domeColors = [UIColor.white.withAlphaComponent(domeAlpha).cgColor, UIColor.clear.cgColor] as CFArray
        if let dome = CGGradient(colorsSpace: space, colors: domeColors, locations: [0.0, 1.0]) {
            let center = CGPoint(x: insetRect.minX + insetRect.width * 0.28, y: insetRect.minY + insetRect.height * 0.24)
            ctx.drawRadialGradient(
                dome,
                startCenter: center,
                startRadius: 0,
                endCenter: center,
                endRadius: max(insetRect.width, insetRect.height) * 0.62,
                options: []
            )
        }

        if isHighlighted {
            UIColor(palette.accent).withAlphaComponent(0.30).setFill()
            ctx.fill(insetRect)
        }
        ctx.restoreGState()

        // Fresnel Outer Specular Rim
        ctx.saveGState()
        let rimColor: UIColor = palette.isDark || palette.isAmoled
            ? UIColor.white.withAlphaComponent(0.45)
            : UIColor.white.withAlphaComponent(0.92)
        rimColor.setStroke()
        path.lineWidth = 1.15
        path.stroke()
        ctx.restoreGState()

        drawSuperscriptHintIfNeeded(in: insetRect, palette: palette)
    }

    private func drawSuperscriptHintIfNeeded(in rect: CGRect, palette: GboardPalette) {
        guard let hintText, !hintText.isEmpty else { return }
        let attrs: [NSAttributedString.Key: Any] = [
            .font: UIFont.systemFont(ofSize: 9.5, weight: .semibold),
            .foregroundColor: UIColor(palette.textSecondary).withAlphaComponent(0.75)
        ]
        let size = hintText.size(withAttributes: attrs)
        let origin = CGPoint(x: rect.maxX - size.width - 4.5, y: rect.minY + 2.5)
        hintText.draw(at: origin, withAttributes: attrs)
    }
}
