# KazeXor Patches — Global Translation Glossary & Style Rules

## Invariant Brand & Technical Terms
Keep the following product names, technical acronyms, and proper nouns consistent across all 38 locales unless a natural localized parenthetical is standard:

| Term | Rule | Notes |
| :--- | :--- | :--- |
| **Aurora X0R** / **KazeXor** | Keep verbatim | Product & design system identity |
| **Morphe Patcher** | Keep verbatim | Upstream open-source patcher attribution (`GPL-3.0`) |
| **Non-Root** | Localize concept or pair with `Non-Root` | Emphasize 100% root-free operation |
| **AMOLED** | Keep verbatim | Display hardware term |
| **AGSL** / **GPU** | Keep verbatim | Android Graphics Shading Language / GPU rendering |
| **Material You** | Keep verbatim | Android 12+ (API 31+) dynamic wallpaper color system |
| **JSON** / **Hex** / `#RRGGBB` | Keep verbatim | Portable theme export/import & color formats |
| **WCAG** / **RTL** / **LTR** | Keep verbatim | Accessibility contrast & layout direction indicators |
| **GitHub** / **Telegram** | Keep verbatim | External channel names |
| `nguyenngocanhtuwork@gmail.com` | **Never translate or alter** | Official developer support email |
| `https://github.com/k4z3x0r/kazexor-patches` | **Never translate or alter** | Official repository URL |

## Placeholder & Formatting Rules
1. **Positional Placeholders**: Preserve exact Java positional markers (`%1$s`, `%1$d`, `%2$d`) and their data types (`s` = string, `d` = integer). Reordering `%2$d` before `%1$d` is permitted when required by target-language grammar.
2. **Literal Percentages**: Write natural localized percentages (`100%`, `100 %`, `%100`). `AuroraI18n.sf()` automatically escapes literal `%` characters before calling `String.format`.
3. **Conciseness for Compact UI Controls**: Keep chip labels, tab titles, and action buttons short enough to fit single-line pills on 360dp portrait screens without mid-word clipping (all buttons enforce `Ellipsize.END` or balanced 2-column wrapping).
4. **No Raw Emojis in Shared Controls**: Shared Aurora chrome uses crisp vector glyphs (`AuroraGraphics.Icon`) instead of platform-dependent emojis to avoid rendering drift across Android 7–18 OEM fonts.
5. **RTL Punctuation & Mixed-Script Order**: Ensure technical codes (`API 31+`, `60–144Hz`, `#RRGGBB`, `%1$s`) read cleanly inside Arabic, Persian, Hebrew, and Urdu sentences.
