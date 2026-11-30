import UIKit
import SwiftUI

/// System-wide iOS & iPadOS Custom Keyboard Extension (UIInputViewController)
/// supporting Classic Material UI, 3D Liquid Glass UI, AMOLED Pure Black, Gemini Rambler Voice + Writing Tools,
/// Multi-Language Switching, Adaptive iPhone + iPad Keyboards, Emoji/Clipboard Drawers, and Gesture Typing.
final class GboardKeyboardViewController: UIInputViewController {

    private enum ShiftState {
        case lowercase
        case shifted
        case capsLock
    }

    private enum DrawerMode {
        case letters
        case symbols
        case emoji
        case clipboard
        case rambler
    }

    private let store = GboardSettingsStore()
    private let glassBackdropView = UIVisualEffectView(effect: UIBlurEffect(style: .systemUltraThinMaterial))
    private let rootStack = UIStackView()
    private let toolbarWrapper = UIView()
    private let topBarStack = UIStackView()
    private let keysContainer = UIStackView()
    private let emojiCollectionContainer = UIView()
    private let clipboardContainer = UIView()
    private let ramblerContainer = UIView()
    private let glideOverlay = GlideTrailOverlayView()
    private let popupBubble = UILabel()

    private var suggestionButtons: [UIButton] = []
    private var pasteVoiceChipButton: UIButton?
    private var letterButtons: [(button: LiquidGlassKeyButton, keyValue: String)] = []
    private var heightConstraint: NSLayoutConstraint?

    private var shiftState: ShiftState = .lowercase
    private var drawerMode: DrawerMode = .letters
    private var lastShiftTapTime: TimeInterval = 0
    private var lastSpaceTapTime: TimeInterval = 0
    private var backspaceTimer: Timer?
    private var hapticGenerator: UIImpactFeedbackGenerator?

    private var activeWordBuffer: String = ""
    private var glideSwipedKeys: [String] = []
    private var isGliding = false

    private var currentPalette: GboardPalette {
        let isDark = (traitCollection.userInterfaceStyle == .dark) || store.amoledBlackEnabled
        return GboardPalette.resolve(
            style: store.uiStyleMode,
            theme: store.selectedTheme,
            isDark: isDark,
            isAmoled: store.amoledBlackEnabled
        )
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        setupHierarchy()
        registerDarwinObserver()
        rebuildAll()
    }

    deinit {
        CFNotificationCenterRemoveEveryObserver(
            CFNotificationCenterGetDarwinNotifyCenter(),
            Unmanaged.passUnretained(self).toOpaque()
        )
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        store.reloadFromSharedDefaults()
        updateHeightConstraint()
        rebuildAll()
    }

    override func traitCollectionDidChange(_ previousTraitCollection: UITraitCollection?) {
        super.traitCollectionDidChange(previousTraitCollection)
        if previousTraitCollection?.userInterfaceStyle != traitCollection.userInterfaceStyle
            || previousTraitCollection?.horizontalSizeClass != traitCollection.horizontalSizeClass {
            updateHeightConstraint()
            rebuildAll()
        }
    }

    override func textDidChange(_ textInput: UITextInput?) {
        super.textDidChange(textInput)
        syncAutoCapitalization()
        refreshSuggestions()
    }

    private func registerDarwinObserver() {
        let center = CFNotificationCenterGetDarwinNotifyCenter()
        let observer = Unmanaged.passUnretained(self).toOpaque()
        let callback: CFNotificationCallback = { _, obs, _, _, _ in
            guard let obs else { return }
            let vc = Unmanaged<GboardKeyboardViewController>.fromOpaque(obs).takeUnretainedValue()
            DispatchQueue.main.async {
                vc.store.reloadFromSharedDefaults()
                vc.updateHeightConstraint()
                vc.rebuildAll()
            }
        }
        CFNotificationCenterAddObserver(
            center,
            observer,
            callback,
            AppGroupConfig.darwinNotifyName as CFString,
            nil,
            .deliverImmediately
        )
    }

    private func setupHierarchy() {
        glassBackdropView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(glassBackdropView)
        NSLayoutConstraint.activate([
            glassBackdropView.topAnchor.constraint(equalTo: view.topAnchor),
            glassBackdropView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            glassBackdropView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            glassBackdropView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])

        rootStack.axis = .vertical
        rootStack.spacing = 7
        rootStack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(rootStack)

        NSLayoutConstraint.activate([
            rootStack.topAnchor.constraint(equalTo: view.topAnchor, constant: 6),
            rootStack.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 5),
            rootStack.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -5),
            rootStack.bottomAnchor.constraint(equalTo: view.bottomAnchor, constant: -5)
        ])

        toolbarWrapper.layer.cornerRadius = 21
        toolbarWrapper.layer.masksToBounds = true
        toolbarWrapper.heightAnchor.constraint(equalToConstant: 42).isActive = true

        topBarStack.axis = .horizontal
        topBarStack.alignment = .center
        topBarStack.spacing = 5
        topBarStack.translatesAutoresizingMaskIntoConstraints = false
        toolbarWrapper.addSubview(topBarStack)
        NSLayoutConstraint.activate([
            topBarStack.topAnchor.constraint(equalTo: toolbarWrapper.topAnchor, constant: 2),
            topBarStack.bottomAnchor.constraint(equalTo: toolbarWrapper.bottomAnchor, constant: -2),
            topBarStack.leadingAnchor.constraint(equalTo: toolbarWrapper.leadingAnchor, constant: 4),
            topBarStack.trailingAnchor.constraint(equalTo: toolbarWrapper.trailingAnchor, constant: -4)
        ])

        keysContainer.axis = .vertical
        keysContainer.distribution = .fillEqually
        keysContainer.spacing = 7

        rootStack.addArrangedSubview(toolbarWrapper)
        rootStack.addArrangedSubview(keysContainer)

        emojiCollectionContainer.isHidden = true
        clipboardContainer.isHidden = true
        ramblerContainer.isHidden = true
        rootStack.addArrangedSubview(emojiCollectionContainer)
        rootStack.addArrangedSubview(clipboardContainer)
        rootStack.addArrangedSubview(ramblerContainer)

        glideOverlay.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(glideOverlay)
        NSLayoutConstraint.activate([
            glideOverlay.topAnchor.constraint(equalTo: keysContainer.topAnchor),
            glideOverlay.leadingAnchor.constraint(equalTo: keysContainer.leadingAnchor),
            glideOverlay.trailingAnchor.constraint(equalTo: keysContainer.trailingAnchor),
            glideOverlay.bottomAnchor.constraint(equalTo: keysContainer.bottomAnchor)
        ])

        let pan = UIPanGestureRecognizer(target: self, action: #selector(handleGlidePan(_:)))
        pan.cancelsTouchesInView = false
        keysContainer.addGestureRecognizer(pan)

        popupBubble.isHidden = true
        popupBubble.textAlignment = .center
        popupBubble.font = .systemFont(ofSize: 26, weight: .medium)
        popupBubble.layer.cornerRadius = 11
        popupBubble.layer.masksToBounds = true
        view.addSubview(popupBubble)

        updateHeightConstraint()
    }

    private func updateHeightConstraint() {
        let isPad = traitCollection.userInterfaceIdiom == .pad
        let baseHeight: CGFloat = isPad ? 324 : 262
        let rowExtra: CGFloat = (store.numberRowEnabled && drawerMode == .letters) ? (isPad ? 48 : 38) : 0
        let barHeight: CGFloat = store.showSuggestionStrip ? 48 : 0
        let total = (baseHeight + rowExtra) * CGFloat(store.keyboardHeightScale) + barHeight

        if let existing = heightConstraint {
            existing.constant = total
        } else {
            let c = view.heightAnchor.constraint(equalToConstant: total)
            c.priority = UILayoutPriority(999)
            c.isActive = true
            heightConstraint = c
        }
    }

    private func rebuildAll() {
        let palette = currentPalette
        let bg = UIColor(hex: palette.keyboardBackgroundHex)
        if palette.isLiquidGlass && !palette.isAmoled {
            glassBackdropView.isHidden = false
            glassBackdropView.effect = UIBlurEffect(style: palette.isDark ? .systemUltraThinMaterialDark : .systemUltraThinMaterialLight)
            view.backgroundColor = bg.withAlphaComponent(0.76)
        } else {
            glassBackdropView.isHidden = true
            view.backgroundColor = bg
        }

        glideOverlay.trailColor = UIColor(palette.accent)
        buildTopBar(palette: palette)
        buildMainKeyboardGrid(palette: palette)
        buildEmojiDrawer(palette: palette)
        buildClipboardDrawer(palette: palette)
        buildRamblerDrawer(palette: palette)
        applyDrawerVisibility()
        refreshSuggestions()
    }

    private func buildTopBar(palette: GboardPalette) {
        toolbarWrapper.isHidden = !store.showSuggestionStrip
        if palette.isLiquidGlass {
            toolbarWrapper.backgroundColor = UIColor(palette.surface).withAlphaComponent(palette.isDark ? 0.55 : 0.72)
            toolbarWrapper.layer.borderColor = UIColor(palette.surfaceStroke).cgColor
            toolbarWrapper.layer.borderWidth = 0.8
        } else {
            toolbarWrapper.backgroundColor = .clear
            toolbarWrapper.layer.borderWidth = 0
        }

        topBarStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        suggestionButtons.removeAll()
        pasteVoiceChipButton = nil

        let gBtn = makeToolbarOrbButton(systemName: "g.circle.fill", palette: palette, role: .orbButton) { [weak self] in
            self?.openHostURL("gboardpro://settings")
        }
        let toolsBtn = makeToolbarOrbButton(
            systemName: drawerMode == .rambler ? "keyboard" : "sparkles",
            palette: palette,
            role: .orbButton
        ) { [weak self] in
            guard let self else { return }
            self.drawerMode = (self.drawerMode == .rambler) ? .letters : .rambler
            self.rebuildAll()
        }
        topBarStack.addArrangedSubview(gBtn)
        topBarStack.addArrangedSubview(toolsBtn)

        let pending = store.pendingRamblerText.trimmingCharacters(in: .whitespacesAndNewlines)
        if !pending.isEmpty {
            let chip = UIButton(type: .custom)
            let shortPreview = pending.count > 24 ? String(pending.prefix(24)) + "…" : pending
            chip.setTitle("✨ Paste: \(shortPreview)", for: .normal)
            chip.setTitleColor(UIColor(palette.ctaForeground), for: .normal)
            chip.titleLabel?.font = .systemFont(ofSize: 12.5, weight: .semibold)
            chip.backgroundColor = UIColor(palette.accent)
            chip.layer.cornerRadius = 15
            chip.contentEdgeInsets = UIEdgeInsets(top: 5, left: 10, bottom: 5, right: 10)
            chip.addAction(UIAction { [weak self] _ in
                guard let self, let text = self.store.consumePendingRamblerText() else { return }
                self.triggerHaptic()
                self.textDocumentProxy.insertText(text + " ")
                self.rebuildAll()
            }, for: .touchUpInside)
            pasteVoiceChipButton = chip
            topBarStack.addArrangedSubview(chip)
        } else {
            let suggestionsHolder = UIStackView()
            suggestionsHolder.axis = .horizontal
            suggestionsHolder.distribution = .fillEqually
            suggestionsHolder.spacing = 4
            for idx in 0..<3 {
                let b = UIButton(type: .custom)
                b.titleLabel?.font = .systemFont(ofSize: 14.5, weight: .medium)
                b.setTitleColor(UIColor(palette.textPrimary), for: .normal)
                b.tag = idx
                b.addTarget(self, action: #selector(handleSuggestionTap(_:)), for: .touchUpInside)
                suggestionButtons.append(b)
                suggestionsHolder.addArrangedSubview(b)
            }
            topBarStack.addArrangedSubview(suggestionsHolder)
        }

        let clipBtn = makeToolbarOrbButton(systemName: "doc.on.clipboard", palette: palette, role: .orbButton) { [weak self] in
            guard let self else { return }
            self.drawerMode = (self.drawerMode == .clipboard) ? .letters : .clipboard
            self.applyDrawerVisibility()
        }
        let emojiBtn = makeToolbarOrbButton(
            systemName: drawerMode == .emoji ? "keyboard" : "face.smiling",
            palette: palette,
            role: .orbButton
        ) { [weak self] in
            guard let self else { return }
            self.drawerMode = (self.drawerMode == .emoji) ? .letters : .emoji
            self.applyDrawerVisibility()
        }
        let ramblerMicBtn = makeToolbarOrbButton(
            systemName: "mic.fill",
            palette: palette,
            role: .accentAction
        ) { [weak self] in
            guard let self else { return }
            self.triggerHaptic()
            self.drawerMode = (self.drawerMode == .rambler) ? .letters : .rambler
            self.rebuildAll()
        }
        topBarStack.addArrangedSubview(clipBtn)
        topBarStack.addArrangedSubview(emojiBtn)
        topBarStack.addArrangedSubview(ramblerMicBtn)
    }

    private func makeToolbarOrbButton(
        systemName: String,
        palette: GboardPalette,
        role: KeyboardOrbRole,
        action: @escaping () -> Void
    ) -> LiquidGlassKeyButton {
        let btn = LiquidGlassKeyButton(type: .custom)
        btn.palette = palette
        btn.orbRole = role
        btn.isCircularOrb = true
        btn.tintColor = UIColor(role == .accentAction ? palette.ctaForeground : palette.textPrimary)
        let config = UIImage.SymbolConfiguration(pointSize: 15, weight: .semibold)
        btn.setImage(UIImage(systemName: systemName, withConfiguration: config), for: .normal)
        btn.widthAnchor.constraint(equalToConstant: 34).isActive = true
        btn.heightAnchor.constraint(equalToConstant: 34).isActive = true
        btn.addAction(UIAction { _ in action() }, for: .touchUpInside)
        return btn
    }

    private func buildMainKeyboardGrid(palette: GboardPalette) {
        keysContainer.arrangedSubviews.forEach { $0.removeFromSuperview() }
        letterButtons.removeAll()

        let isPad = traitCollection.userInterfaceIdiom == .pad
        let lang = LanguageCatalog.item(for: store.activeLanguageCode)
        let showNumbers = store.numberRowEnabled && drawerMode == .letters

        if showNumbers {
            keysContainer.addArrangedSubview(makeCharacterRow(LanguageCatalog.numberRow, palette: palette, isFirstLetterRow: false, langCode: lang.code))
        }

        let rows = (drawerMode == .symbols) ? LanguageCatalog.symbolRows : lang.rows
        for (idx, rowKeys) in rows.enumerated() {
            let rowStack = UIStackView()
            rowStack.axis = .horizontal
            rowStack.spacing = isPad ? 7 : 5
            rowStack.distribution = .fill

            let isCenteredMiddleRow = (idx == 1 && rowKeys.count == 9 && drawerMode == .letters)
            if isCenteredMiddleRow {
                let leftPad = UIView()
                leftPad.widthAnchor.constraint(equalToConstant: isPad ? 22 : 13).isActive = true
                rowStack.addArrangedSubview(leftPad)
            }

            if idx == rows.count - 1 {
                let leftShift = makeSpecialButton(
                    title: drawerMode == .symbols ? "ABC" : nil,
                    systemName: drawerMode == .symbols ? nil : shiftIconName(),
                    palette: palette,
                    role: .functionKey,
                    widthMultiplier: isPad ? 1.5 : 1.35
                ) { [weak self] in
                    self?.handleShiftOrSymbolToggle()
                }
                rowStack.addArrangedSubview(leftShift)
            }

            let isFirstLetterRow = (idx == 0 && drawerMode == .letters)
            let innerStack = makeCharacterRow(rowKeys, palette: palette, isFirstLetterRow: isFirstLetterRow, langCode: lang.code)
            rowStack.addArrangedSubview(innerStack)

            if isCenteredMiddleRow {
                let rightPad = UIView()
                rightPad.widthAnchor.constraint(equalToConstant: isPad ? 22 : 13).isActive = true
                rowStack.addArrangedSubview(rightPad)
            }

            if idx == rows.count - 1 {
                let deleteBtn = makeSpecialButton(
                    title: nil,
                    systemName: "delete.left",
                    palette: palette,
                    role: .functionKey,
                    widthMultiplier: isPad ? 1.5 : 1.35
                ) { [weak self] in
                    self?.performBackspace()
                }
                let longPress = UILongPressGestureRecognizer(target: self, action: #selector(handleBackspaceLongPress(_:)))
                longPress.minimumPressDuration = 0.25
                deleteBtn.addGestureRecognizer(longPress)
                rowStack.addArrangedSubview(deleteBtn)
            }

            keysContainer.addArrangedSubview(rowStack)
        }

        keysContainer.addArrangedSubview(makeBottomControlRow(lang: lang, palette: palette, isPad: isPad))
    }

    private func makeCharacterRow(
        _ chars: [String],
        palette: GboardPalette,
        isFirstLetterRow: Bool,
        langCode: String
    ) -> UIStackView {
        let isPad = traitCollection.userInterfaceIdiom == .pad
        let stack = UIStackView()
        stack.axis = .horizontal
        stack.distribution = .fillEqually
        stack.spacing = isPad ? 7 : 5
        let showHints = isFirstLetterRow && !store.numberRowEnabled && langCode == "en-US" && chars.count == 10

        for (idx, ch) in chars.enumerated() {
            let btn = LiquidGlassKeyButton(type: .custom)
            btn.palette = palette
            btn.orbRole = .normal
            if showHints {
                btn.hintText = LanguageCatalog.numberRow[idx]
            }
            let displayed = (drawerMode == .letters && shiftState != .lowercase) ? ch.uppercased() : ch
            btn.setTitle(displayed, for: .normal)
            btn.setTitleColor(UIColor(palette.textPrimary), for: .normal)
            btn.titleLabel?.font = .systemFont(ofSize: isPad ? 22 : 21, weight: .regular)
            btn.addTarget(self, action: #selector(handleKeyTouchDown(_:)), for: .touchDown)
            btn.addTarget(self, action: #selector(handleCharacterKeyTap(_:)), for: .touchUpInside)
            btn.addTarget(self, action: #selector(handleKeyTouchCancel(_:)), for: [.touchUpOutside, .touchCancel])
            letterButtons.append((btn, ch))
            stack.addArrangedSubview(btn)
        }
        return stack
    }

    private func makeBottomControlRow(lang: KeyboardLanguageItem, palette: GboardPalette, isPad: Bool) -> UIStackView {
        let row = UIStackView()
        row.axis = .horizontal
        row.spacing = isPad ? 7 : 5
        row.distribution = .fill

        let symBtn = makeSpecialButton(
            title: drawerMode == .symbols ? "ABC" : "?123",
            systemName: nil,
            palette: palette,
            role: .functionKey,
            fixedWidth: isPad ? 62 : 48,
            isCapsulePill: true
        ) { [weak self] in
            guard let self else { return }
            self.drawerMode = (self.drawerMode == .symbols) ? .letters : .symbols
            self.rebuildAll()
        }
        row.addArrangedSubview(symBtn)

        let commaBtn = makeSpecialButton(
            title: ",",
            systemName: nil,
            palette: palette,
            role: .functionKey,
            fixedWidth: isPad ? 42 : 32
        ) { [weak self] in
            self?.commitCharacter(",")
        }
        row.addArrangedSubview(commaBtn)

        if needsInputModeSwitchKey {
            let globeBtn = makeSpecialButton(
                title: nil,
                systemName: "globe",
                palette: palette,
                role: .functionKey,
                fixedWidth: isPad ? 46 : 36
            ) { [weak self] in
                self?.advanceToNextInputMode()
            }
            row.addArrangedSubview(globeBtn)
        }

        let spaceBtn = LiquidGlassKeyButton(type: .custom)
        spaceBtn.palette = palette
        spaceBtn.orbRole = .normal
        spaceBtn.isCapsulePill = true
        spaceBtn.setTitle(lang.layoutLabel, for: .normal)
        spaceBtn.setTitleColor(UIColor(palette.textSecondary), for: .normal)
        spaceBtn.titleLabel?.font = .systemFont(ofSize: 13.5, weight: .medium)
        spaceBtn.addTarget(self, action: #selector(handleSpaceTap), for: .touchUpInside)
        let spaceLongPress = UILongPressGestureRecognizer(target: self, action: #selector(handleSpaceLongPress(_:)))
        spaceBtn.addGestureRecognizer(spaceLongPress)
        let cursorPan = UIPanGestureRecognizer(target: self, action: #selector(handleSpaceCursorPan(_:)))
        spaceBtn.addGestureRecognizer(cursorPan)
        row.addArrangedSubview(spaceBtn)

        let periodBtn = makeSpecialButton(
            title: ".",
            systemName: nil,
            palette: palette,
            role: .functionKey,
            fixedWidth: isPad ? 42 : 32
        ) { [weak self] in
            self?.commitCharacter(".")
        }
        row.addArrangedSubview(periodBtn)

        let returnBtn = makeSpecialButton(
            title: nil,
            systemName: "return",
            palette: palette,
            role: .accentAction,
            fixedWidth: isPad ? 72 : 56,
            isCapsulePill: true
        ) { [weak self] in
            self?.commitCharacter("\n")
        }
        row.addArrangedSubview(returnBtn)

        if isPad && !needsInputModeSwitchKey {
            let dismissBtn = makeSpecialButton(
                title: nil,
                systemName: "keyboard.chevron.compact.down",
                palette: palette,
                role: .functionKey,
                fixedWidth: 48
            ) { [weak self] in
                self?.dismissKeyboard()
            }
            row.addArrangedSubview(dismissBtn)
        }

        return row
    }

    private func makeSpecialButton(
        title: String?,
        systemName: String?,
        palette: GboardPalette,
        role: KeyboardOrbRole,
        fixedWidth: CGFloat? = nil,
        widthMultiplier: CGFloat? = nil,
        isCapsulePill: Bool = false,
        action: @escaping () -> Void
    ) -> LiquidGlassKeyButton {
        let btn = LiquidGlassKeyButton(type: .custom)
        btn.palette = palette
        btn.orbRole = role
        btn.isCapsulePill = isCapsulePill
        btn.tintColor = UIColor(role == .accentAction ? palette.ctaForeground : palette.textPrimary)
        if let systemName {
            let cfg = UIImage.SymbolConfiguration(pointSize: 16, weight: .medium)
            btn.setImage(UIImage(systemName: systemName, withConfiguration: cfg), for: .normal)
        }
        if let title {
            btn.setTitle(title, for: .normal)
            btn.setTitleColor(UIColor(role == .accentAction ? palette.ctaForeground : palette.textPrimary), for: .normal)
            btn.titleLabel?.font = .systemFont(ofSize: 14, weight: .semibold)
        }
        if let fixedWidth {
            btn.widthAnchor.constraint(equalToConstant: fixedWidth).isActive = true
        } else if let widthMultiplier {
            btn.widthAnchor.constraint(equalToConstant: 36 * widthMultiplier).isActive = true
        }
        btn.addAction(UIAction { _ in action() }, for: .touchUpInside)
        return btn
    }

    private func buildEmojiDrawer(palette: GboardPalette) {
        emojiCollectionContainer.subviews.forEach { $0.removeFromSuperview() }
        let scroll = UIScrollView()
        scroll.translatesAutoresizingMaskIntoConstraints = false
        emojiCollectionContainer.addSubview(scroll)
        NSLayoutConstraint.activate([
            scroll.topAnchor.constraint(equalTo: emojiCollectionContainer.topAnchor),
            scroll.leadingAnchor.constraint(equalTo: emojiCollectionContainer.leadingAnchor),
            scroll.trailingAnchor.constraint(equalTo: emojiCollectionContainer.trailingAnchor),
            scroll.bottomAnchor.constraint(equalTo: emojiCollectionContainer.bottomAnchor),
            scroll.heightAnchor.constraint(equalToConstant: 214)
        ])

        let outer = UIStackView()
        outer.axis = .vertical
        outer.spacing = 6
        outer.translatesAutoresizingMaskIntoConstraints = false
        scroll.addSubview(outer)
        NSLayoutConstraint.activate([
            outer.topAnchor.constraint(equalTo: scroll.topAnchor, constant: 6),
            outer.leadingAnchor.constraint(equalTo: scroll.leadingAnchor, constant: 6),
            outer.trailingAnchor.constraint(equalTo: scroll.trailingAnchor, constant: -6),
            outer.bottomAnchor.constraint(equalTo: scroll.bottomAnchor, constant: -6),
            outer.widthAnchor.constraint(equalTo: scroll.widthAnchor, constant: -12)
        ])

        let columns = traitCollection.userInterfaceIdiom == .pad ? 12 : 8
        let emojis = LanguageCatalog.emojiGrid
        for start in stride(from: 0, to: emojis.count, by: columns) {
            let row = UIStackView()
            row.axis = .horizontal
            row.distribution = .fillEqually
            let end = min(start + columns, emojis.count)
            for idx in start..<end {
                let emoji = emojis[idx]
                let b = UIButton(type: .custom)
                b.setTitle(emoji, for: .normal)
                b.titleLabel?.font = .systemFont(ofSize: 26)
                b.addAction(UIAction { [weak self] _ in
                    self?.commitCharacter(emoji)
                }, for: .touchUpInside)
                row.addArrangedSubview(b)
            }
            outer.addArrangedSubview(row)
        }
    }

    private func buildClipboardDrawer(palette: GboardPalette) {
        clipboardContainer.subviews.forEach { $0.removeFromSuperview() }
        if hasFullAccess, let sysClip = UIPasteboard.general.string, !sysClip.isEmpty {
            store.saveClipboardEntry(sysClip)
        }

        let scroll = UIScrollView()
        scroll.translatesAutoresizingMaskIntoConstraints = false
        clipboardContainer.addSubview(scroll)
        NSLayoutConstraint.activate([
            scroll.topAnchor.constraint(equalTo: clipboardContainer.topAnchor),
            scroll.leadingAnchor.constraint(equalTo: clipboardContainer.leadingAnchor),
            scroll.trailingAnchor.constraint(equalTo: clipboardContainer.trailingAnchor),
            scroll.bottomAnchor.constraint(equalTo: clipboardContainer.bottomAnchor),
            scroll.heightAnchor.constraint(equalToConstant: 214)
        ])

        let list = UIStackView()
        list.axis = .vertical
        list.spacing = 8
        list.translatesAutoresizingMaskIntoConstraints = false
        scroll.addSubview(list)
        NSLayoutConstraint.activate([
            list.topAnchor.constraint(equalTo: scroll.topAnchor, constant: 8),
            list.leadingAnchor.constraint(equalTo: scroll.leadingAnchor, constant: 10),
            list.trailingAnchor.constraint(equalTo: scroll.trailingAnchor, constant: -10),
            list.bottomAnchor.constraint(equalTo: scroll.bottomAnchor, constant: -8),
            list.widthAnchor.constraint(equalTo: scroll.widthAnchor, constant: -20)
        ])

        for item in store.clipboardItems {
            let btn = UIButton(type: .custom)
            btn.setTitle(item, for: .normal)
            btn.setTitleColor(UIColor(palette.textPrimary), for: .normal)
            btn.contentHorizontalAlignment = .leading
            btn.backgroundColor = UIColor(palette.surface)
            btn.layer.cornerRadius = 12
            btn.contentEdgeInsets = UIEdgeInsets(top: 10, left: 12, bottom: 10, right: 12)
            btn.addAction(UIAction { [weak self] _ in
                self?.textDocumentProxy.insertText(item)
                self?.drawerMode = .letters
                self?.applyDrawerVisibility()
            }, for: .touchUpInside)
            list.addArrangedSubview(btn)
        }
    }

    private func buildRamblerDrawer(palette: GboardPalette) {
        ramblerContainer.subviews.forEach { $0.removeFromSuperview() }

        let container = UIStackView()
        container.axis = .vertical
        container.spacing = 10
        container.translatesAutoresizingMaskIntoConstraints = false
        ramblerContainer.addSubview(container)
        NSLayoutConstraint.activate([
            container.topAnchor.constraint(equalTo: ramblerContainer.topAnchor, constant: 6),
            container.leadingAnchor.constraint(equalTo: ramblerContainer.leadingAnchor, constant: 8),
            container.trailingAnchor.constraint(equalTo: ramblerContainer.trailingAnchor, constant: -8),
            container.bottomAnchor.constraint(equalTo: ramblerContainer.bottomAnchor, constant: -6),
            container.heightAnchor.constraint(equalToConstant: 202)
        ])

        let headerLabel = UILabel()
        headerLabel.text = "Gemini Rambler • Voice & AI Writing Tools"
        headerLabel.font = .systemFont(ofSize: 13.5, weight: .bold)
        headerLabel.textColor = UIColor(palette.textPrimary)
        container.addArrangedSubview(headerLabel)

        let voiceBtn = LiquidGlassKeyButton(type: .custom)
        voiceBtn.palette = palette
        voiceBtn.orbRole = .accentAction
        voiceBtn.isCapsulePill = true
        voiceBtn.setTitle("  🎙 Start Gemini Rambler Voice Mic", for: .normal)
        voiceBtn.setTitleColor(UIColor(palette.ctaForeground), for: .normal)
        voiceBtn.titleLabel?.font = .systemFont(ofSize: 15, weight: .semibold)
        voiceBtn.heightAnchor.constraint(equalToConstant: 44).isActive = true
        voiceBtn.addAction(UIAction { [weak self] _ in
            self?.triggerHaptic()
            self?.openHostURL("gboardpro://rambler")
        }, for: .touchUpInside)
        container.addArrangedSubview(voiceBtn)

        let statusHint = UILabel()
        let currentContext = (textDocumentProxy.documentContextBeforeInput ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        if !store.pendingRamblerText.isEmpty {
            statusHint.text = "Voice text ready! Tap below to insert:"
        } else if currentContext.isEmpty {
            statusHint.text = "Type a sentence in your app, then tap an AI Writing Tool:"
        } else {
            statusHint.text = "Transform your current sentence directly in-place:"
        }
        statusHint.font = .systemFont(ofSize: 12, weight: .medium)
        statusHint.textColor = UIColor(palette.textSecondary)
        container.addArrangedSubview(statusHint)

        if !store.pendingRamblerText.isEmpty {
            let insertBtn = LiquidGlassKeyButton(type: .custom)
            insertBtn.palette = palette
            insertBtn.orbRole = .functionKey
            insertBtn.setTitle("✓ Insert: \(store.pendingRamblerText)", for: .normal)
            insertBtn.setTitleColor(UIColor(palette.textPrimary), for: .normal)
            insertBtn.titleLabel?.font = .systemFont(ofSize: 13.5, weight: .semibold)
            insertBtn.heightAnchor.constraint(equalToConstant: 38).isActive = true
            insertBtn.addAction(UIAction { [weak self] _ in
                guard let self, let text = self.store.consumePendingRamblerText() else { return }
                self.triggerHaptic()
                self.textDocumentProxy.insertText(text + " ")
                self.drawerMode = .letters
                self.rebuildAll()
            }, for: .touchUpInside)
            container.addArrangedSubview(insertBtn)
        }

        let toolsRow1 = UIStackView()
        toolsRow1.axis = .horizontal
        toolsRow1.distribution = .fillEqually
        toolsRow1.spacing = 6

        let toolsRow2 = UIStackView()
        toolsRow2.axis = .horizontal
        toolsRow2.distribution = .fillEqually
        toolsRow2.spacing = 6

        for (idx, style) in WritingToolStyle.allCases.enumerated() {
            let btn = LiquidGlassKeyButton(type: .custom)
            btn.palette = palette
            btn.orbRole = .normal
            btn.setTitle(style.shortBadge, for: .normal)
            btn.setTitleColor(UIColor(palette.textPrimary), for: .normal)
            btn.titleLabel?.font = .systemFont(ofSize: 13, weight: .semibold)
            btn.heightAnchor.constraint(equalToConstant: 38).isActive = true
            btn.addAction(UIAction { [weak self] _ in
                self?.applyWritingToolInPlace(style: style)
            }, for: .touchUpInside)
            if idx < 3 {
                toolsRow1.addArrangedSubview(btn)
            } else {
                toolsRow2.addArrangedSubview(btn)
            }
        }
        container.addArrangedSubview(toolsRow1)
        container.addArrangedSubview(toolsRow2)
    }

    private func applyWritingToolInPlace(style: WritingToolStyle) {
        triggerHaptic()
        guard let rawBefore = textDocumentProxy.documentContextBeforeInput,
              !rawBefore.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            return
        }
        let targetSegment: String
        if let lastNewline = rawBefore.lastIndex(of: "\n") {
            targetSegment = String(rawBefore[rawBefore.index(after: lastNewline)...])
        } else {
            targetSegment = rawBefore
        }
        guard !targetSegment.isEmpty else { return }
        let transformed = GeminiRamblerEngine.transform(targetSegment, style: style)
        for _ in targetSegment {
            textDocumentProxy.deleteBackward()
        }
        textDocumentProxy.insertText(transformed)
        drawerMode = .letters
        rebuildAll()
    }

    private func applyDrawerVisibility() {
        keysContainer.isHidden = (drawerMode == .emoji || drawerMode == .clipboard || drawerMode == .rambler)
        emojiCollectionContainer.isHidden = (drawerMode != .emoji)
        clipboardContainer.isHidden = (drawerMode != .clipboard)
        ramblerContainer.isHidden = (drawerMode != .rambler)
        glideOverlay.isHidden = keysContainer.isHidden
    }

    private func triggerHaptic() {
        guard store.hapticFeedbackEnabled else { return }
        if hapticGenerator == nil {
            hapticGenerator = UIImpactFeedbackGenerator(style: .light)
        }
        hapticGenerator?.impactOccurred(intensity: CGFloat(store.hapticStrength))
    }

    @objc private func handleKeyTouchDown(_ sender: LiquidGlassKeyButton) {
        triggerHaptic()
        guard store.keyPressPopupEnabled,
              traitCollection.userInterfaceIdiom != .pad,
              let title = sender.title(for: .normal) else { return }
        let frameInView = sender.convert(sender.bounds, to: view)
        let palette = currentPalette
        popupBubble.text = title
        popupBubble.textColor = UIColor(palette.textPrimary)
        popupBubble.backgroundColor = UIColor(palette.surface)
        popupBubble.frame = CGRect(x: frameInView.midX - 24, y: frameInView.minY - 52, width: 48, height: 48)
        popupBubble.isHidden = false
    }

    @objc private func handleKeyTouchCancel(_ sender: UIButton) {
        popupBubble.isHidden = true
    }

    @objc private func handleCharacterKeyTap(_ sender: UIButton) {
        popupBubble.isHidden = true
        guard !isGliding, let title = sender.title(for: .normal) else { return }
        commitCharacter(title)
    }

    private func commitCharacter(_ str: String) {
        textDocumentProxy.insertText(str)
        if str == " " || str == "\n" || str == "." || str == "," {
            activeWordBuffer = ""
        } else {
            activeWordBuffer.append(str)
        }
        if drawerMode == .letters && shiftState == .shifted {
            shiftState = .lowercase
            updateLetterButtonCases()
        }
        syncAutoCapitalization()
        refreshSuggestions()
    }

    @objc private func handleSpaceTap() {
        triggerHaptic()
        let now = Date.timeIntervalSinceReferenceDate
        if store.doubleSpacePeriodEnabled && (now - lastSpaceTapTime) < 0.35 {
            textDocumentProxy.deleteBackward()
            textDocumentProxy.insertText(". ")
            lastSpaceTapTime = 0
        } else {
            commitCharacter(" ")
            lastSpaceTapTime = now
        }
    }

    @objc private func handleSpaceLongPress(_ gesture: UILongPressGestureRecognizer) {
        if gesture.state == .began {
            store.cycleActiveLanguage()
            triggerHaptic()
            rebuildAll()
        }
    }

    private var spacePanAnchorX: CGFloat = 0
    @objc private func handleSpaceCursorPan(_ gesture: UIPanGestureRecognizer) {
        let locX = gesture.location(in: gesture.view).x
        switch gesture.state {
        case .began:
            spacePanAnchorX = locX
        case .changed:
            let dx = locX - spacePanAnchorX
            if abs(dx) >= 14 {
                let offset = dx > 0 ? 1 : -1
                textDocumentProxy.adjustTextPosition(byCharacterOffset: offset)
                spacePanAnchorX = locX
            }
        default:
            break
        }
    }

    @objc private func handleGlidePan(_ gesture: UIPanGestureRecognizer) {
        guard store.glideTypingEnabled, drawerMode == .letters else { return }
        let pt = gesture.location(in: keysContainer)
        switch gesture.state {
        case .began:
            glideSwipedKeys.removeAll()
            isGliding = false
        case .changed:
            if let hit = letterButtons.first(where: { $0.button.convert($0.button.bounds, to: keysContainer).contains(pt) }) {
                if glideSwipedKeys.last != hit.keyValue {
                    glideSwipedKeys.append(hit.keyValue)
                }
            }
            if glideSwipedKeys.count >= 2 {
                isGliding = true
                if store.showGestureTrail {
                    glideOverlay.appendPoint(pt)
                }
            }
        case .ended, .cancelled:
            if isGliding, let word = GboardSuggestionEngine.matchGlideWord(swipedKeys: glideSwipedKeys) {
                let finalWord = (shiftState != .lowercase) ? word.capitalized : word
                textDocumentProxy.insertText(finalWord + " ")
                if shiftState == .shifted {
                    shiftState = .lowercase
                    updateLetterButtonCases()
                }
                refreshSuggestions()
            }
            isGliding = false
            glideSwipedKeys.removeAll()
            glideOverlay.clearTrail()
        default:
            break
        }
    }

    private func handleShiftOrSymbolToggle() {
        triggerHaptic()
        if drawerMode == .symbols {
            drawerMode = .letters
            rebuildAll()
            return
        }
        let now = Date.timeIntervalSinceReferenceDate
        if shiftState == .shifted && (now - lastShiftTapTime) < 0.35 {
            shiftState = .capsLock
        } else if shiftState == .lowercase {
            shiftState = .shifted
        } else {
            shiftState = .lowercase
        }
        lastShiftTapTime = now
        updateLetterButtonCases()
    }

    private func shiftIconName() -> String {
        switch shiftState {
        case .lowercase: return "shift"
        case .shifted: return "shift.fill"
        case .capsLock: return "capslock.fill"
        }
    }

    private func updateLetterButtonCases() {
        for pair in letterButtons {
            let display = (shiftState == .lowercase) ? pair.keyValue : pair.keyValue.uppercased()
            pair.button.setTitle(display, for: .normal)
        }
    }

    private func syncAutoCapitalization() {
        guard store.autoCapitalizationEnabled, drawerMode == .letters, shiftState != .capsLock else { return }
        let before = textDocumentProxy.documentContextBeforeInput ?? ""
        let trimmed = before.trimmingCharacters(in: .whitespaces)
        if before.isEmpty || trimmed.hasSuffix(".") || trimmed.hasSuffix("!") || trimmed.hasSuffix("?") || before.hasSuffix("\n") {
            shiftState = .shifted
        }
        updateLetterButtonCases()
    }

    private func performBackspace() {
        triggerHaptic()
        textDocumentProxy.deleteBackward()
        if !activeWordBuffer.isEmpty {
            activeWordBuffer.removeLast()
        }
        refreshSuggestions()
    }

    @objc private func handleBackspaceLongPress(_ gesture: UILongPressGestureRecognizer) {
        switch gesture.state {
        case .began:
            backspaceTimer = Timer.scheduledTimer(withTimeInterval: 0.08, repeats: true) { [weak self] _ in
                self?.textDocumentProxy.deleteBackward()
            }
        case .ended, .cancelled, .failed:
            backspaceTimer?.invalidate()
            backspaceTimer = nil
        default:
            break
        }
    }

    @objc private func handleSuggestionTap(_ sender: UIButton) {
        guard let word = sender.title(for: .normal), !word.isEmpty else { return }
        triggerHaptic()
        for _ in activeWordBuffer {
            textDocumentProxy.deleteBackward()
        }
        activeWordBuffer = ""
        textDocumentProxy.insertText(word + " ")
        refreshSuggestions()
    }

    private func refreshSuggestions() {
        let list = GboardSuggestionEngine.suggestions(for: activeWordBuffer)
        for (idx, btn) in suggestionButtons.enumerated() {
            btn.setTitle(idx < list.count ? list[idx] : "", for: .normal)
        }
    }

    private func openHostURL(_ urlString: String) {
        guard let url = URL(string: urlString) else { return }
        extensionContext?.open(url) { [weak self] success in
            if !success {
                DispatchQueue.main.async {
                    var responder: UIResponder? = self
                    let selector = NSSelectorFromString("openURL:")
                    while let current = responder {
                        if current.responds(to: selector) {
                            _ = current.perform(selector, with: url)
                            return
                        }
                        responder = current.next
                    }
                }
            }
        }
    }
}
