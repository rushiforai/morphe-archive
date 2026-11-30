import SwiftUI

/// Interactive SwiftUI keyboard preview embedded inside host app so testing works immediately without switching system keyboards.
struct InAppKeyboardPreviewContainer: View {
    let palette: GboardPalette
    @ObservedObject var store: GboardSettingsStore
    let onInsertText: (String) -> Void
    let onBackspace: () -> Void
    var onOpenRambler: (() -> Void)? = nil
    var onApplyWritingTool: ((WritingToolStyle) -> Void)? = nil

    @State private var shifted = false
    @State private var symbolsMode = false
    @State private var emojiMode = false
    @State private var showWritingTools = false

    private var activeLang: KeyboardLanguageItem {
        LanguageCatalog.item(for: store.activeLanguageCode)
    }

    var body: some View {
        VStack(spacing: 6) {
            if store.showSuggestionStrip {
                HStack(spacing: 6) {
                    WaterDropOrbIcon(systemName: "g.circle.fill", palette: palette, size: 32)
                    Button {
                        withAnimation(.spring(response: 0.25, dampingFraction: 0.85)) {
                            showWritingTools.toggle()
                        }
                    } label: {
                        WaterDropOrbIcon(systemName: "sparkles", palette: palette, size: 32)
                    }
                    .buttonStyle(.plain)

                    Spacer()

                    if showWritingTools {
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 6) {
                                ForEach(WritingToolStyle.allCases) { style in
                                    Button {
                                        onApplyWritingTool?(style)
                                    } label: {
                                        Text(style.shortBadge)
                                            .font(.system(size: 12, weight: .semibold))
                                            .foregroundColor(palette.accent)
                                            .padding(.horizontal, 9)
                                            .padding(.vertical, 5)
                                            .background(Capsule().fill(palette.surfaceAlt))
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                        }
                    } else {
                        ForEach(GboardSuggestionEngine.suggestions(for: ""), id: \.self) { word in
                            Button {
                                onInsertText(word + " ")
                            } label: {
                                Text(word)
                                    .font(.system(size: 14, weight: .medium))
                                    .foregroundColor(palette.textPrimary)
                                    .padding(.horizontal, 10)
                                    .padding(.vertical, 6)
                            }
                            .buttonStyle(.plain)
                        }
                    }

                    Spacer()

                    Button {
                        emojiMode.toggle()
                    } label: {
                        WaterDropOrbIcon(systemName: emojiMode ? "keyboard" : "face.smiling", palette: palette, size: 32)
                    }
                    .buttonStyle(.plain)

                    Button {
                        onOpenRambler?()
                    } label: {
                        ZStack {
                            Circle()
                                .fill(palette.accent)
                                .frame(width: 34, height: 34)
                            Image(systemName: "mic.fill")
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(palette.ctaForeground)
                        }
                    }
                    .buttonStyle(.plain)
                    .accessibilityIdentifier("btn_keyboard_rambler_mic")
                }
                .padding(.horizontal, 8)
                .padding(.vertical, 4)
                .background(
                    Group {
                        if palette.isLiquidGlass {
                            Capsule()
                                .fill(palette.surface.opacity(0.82))
                                .overlay(Capsule().stroke(palette.surfaceStroke, lineWidth: 0.8))
                        }
                    }
                )
                .padding(.horizontal, 6)
                .padding(.top, 6)
            }

            if emojiMode {
                ScrollView {
                    LazyVGrid(columns: [GridItem(.adaptive(minimum: 38))], spacing: 8) {
                        ForEach(LanguageCatalog.emojiGrid, id: \.self) { emoji in
                            Button {
                                onInsertText(emoji)
                            } label: {
                                Text(emoji).font(.system(size: 26))
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(10)
                }
            } else {
                let rows = symbolsMode ? LanguageCatalog.symbolRows : activeLang.rows
                if store.numberRowEnabled && !symbolsMode {
                    keyRow(LanguageCatalog.numberRow, isFirstLetterRow: false, isFunctionRow: false)
                }
                ForEach(Array(rows.enumerated()), id: \.offset) { idx, row in
                    HStack(spacing: 5) {
                        if idx == 1 && row.count == 9 && !symbolsMode {
                            Spacer().frame(width: 12)
                        }
                        if idx == rows.count - 1 {
                            specialKey(icon: symbolsMode ? "textformat.abc" : (shifted ? "shift.fill" : "shift"), width: 42) {
                                if !symbolsMode { shifted.toggle() }
                            }
                        }
                        keyRow(row, isFirstLetterRow: idx == 0 && !symbolsMode, isFunctionRow: false)
                        if idx == 1 && row.count == 9 && !symbolsMode {
                            Spacer().frame(width: 12)
                        }
                        if idx == rows.count - 1 {
                            specialKey(icon: "delete.left", width: 42) {
                                onBackspace()
                            }
                        }
                    }
                    .padding(.horizontal, 6)
                }
                HStack(spacing: 5) {
                    specialKey(title: symbolsMode ? "ABC" : "?123", width: 48, isCapsule: true) {
                        symbolsMode.toggle()
                    }
                    specialKey(title: ",", width: 32) {
                        onInsertText(",")
                    }
                    specialKey(icon: "globe", width: 34) {
                        store.cycleActiveLanguage()
                    }
                    Button {
                        onInsertText(" ")
                    } label: {
                        Text(activeLang.layoutLabel)
                            .font(.system(size: 13.5, weight: .medium))
                            .foregroundColor(palette.textSecondary)
                            .frame(maxWidth: .infinity, minHeight: 42)
                            .background(keyShape(isFunction: false, isCapsule: true))
                    }
                    .buttonStyle(.plain)
                    specialKey(title: ".", width: 32) {
                        onInsertText(".")
                    }
                    specialKey(icon: "return", width: 54, isAccent: true, isCapsule: true) {
                        onInsertText("\n")
                    }
                }
                .padding(.horizontal, 6)
                .padding(.bottom, 8)
            }
        }
        .background(Color(hex: palette.keyboardBackgroundHex))
        .cornerRadius(palette.isLiquidGlass ? 22 : 14)
    }

    @ViewBuilder
    private func keyRow(_ keys: [String], isFirstLetterRow: Bool, isFunctionRow: Bool) -> some View {
        let showHints = isFirstLetterRow && !store.numberRowEnabled && activeLang.code == "en-US" && keys.count == 10
        HStack(spacing: 5) {
            ForEach(Array(keys.enumerated()), id: \.offset) { idx, key in
                let display = shifted ? key.uppercased() : key
                Button {
                    onInsertText(display)
                    if shifted { shifted = false }
                } label: {
                    ZStack(alignment: .topTrailing) {
                        Text(display)
                            .font(.system(size: 19, weight: .regular))
                            .foregroundColor(palette.textPrimary)
                            .frame(maxWidth: .infinity, minHeight: 42)
                        if showHints {
                            Text(LanguageCatalog.numberRow[idx])
                                .font(.system(size: 9, weight: .semibold))
                                .foregroundColor(palette.textSecondary.opacity(0.75))
                                .padding(.top, 2)
                                .padding(.trailing, 4)
                        }
                    }
                    .background(keyShape(isFunction: isFunctionRow, isCapsule: false))
                }
                .buttonStyle(.plain)
            }
        }
    }

    @ViewBuilder
    private func specialKey(title: String? = nil, icon: String? = nil, width: CGFloat, isAccent: Bool = false, isCapsule: Bool = false, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Group {
                if let icon {
                    Image(systemName: icon).font(.system(size: 16, weight: .medium))
                } else if let title {
                    Text(title).font(.system(size: 14, weight: .semibold))
                }
            }
            .foregroundColor(isAccent ? palette.ctaForeground : palette.textPrimary)
            .frame(width: width, height: 42)
            .background(
                Group {
                    if isAccent {
                        Capsule().fill(palette.accent)
                    } else {
                        keyShape(isFunction: true, isCapsule: isCapsule)
                    }
                }
            )
        }
        .buttonStyle(.plain)
    }

    @ViewBuilder
    private func keyShape(isFunction: Bool, isCapsule: Bool) -> some View {
        let base = Color(hex: isFunction ? palette.keyFunctionHex : palette.keyBackgroundHex)
        let radius: CGFloat = isCapsule ? 21 : (palette.isLiquidGlass ? 12 : 8)
        RoundedRectangle(cornerRadius: radius, style: .continuous)
            .fill(base)
            .overlay(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .stroke(palette.isLiquidGlass ? palette.surfaceStroke : Color.black.opacity(palette.isDark ? 0.25 : 0.08), lineWidth: 0.8)
            )
            .shadow(color: palette.isAmoled ? .clear : Color.black.opacity(palette.isDark ? 0.22 : 0.09), radius: 1, x: 0, y: 1)
    }
}
