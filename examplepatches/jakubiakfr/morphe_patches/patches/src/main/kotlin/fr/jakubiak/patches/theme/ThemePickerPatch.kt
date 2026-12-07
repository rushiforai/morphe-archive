package fr.jakubiak.patches.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import fr.jakubiak.patches.shared.Constants.COMPATIBILITY_REMARKABLE
import fr.jakubiak.patches.shared.QtOpenUrlFingerprint
import fr.jakubiak.patches.shared.editAppLibrary
import fr.jakubiak.patches.shared.editEveryQml
import fr.jakubiak.patches.shared.editQml
import fr.jakubiak.patches.shared.qmlResourcesPatch
import fr.jakubiak.patches.shared.replaceOnce

/** How the design tokens spell a colour. Their debug colour switch is dropped. */
private val TOKEN_COLOR = Regex(
    """Settings\.usingDebugColors \? Settings\.convertColor\(Qt\.color\("(#\w+)"\)\) : Qt\.color\("\1"\)""",
)
private const val TOKEN_MARKER = "Settings.convertColor(Qt.color("

/** Light colour of the app to its dark and black theme replacements. Others stay as they are. */
private val PALETTE = mapOf(
    // Surfaces, from the page background to pressed and disabled states.
    "#f9f6f1" to ("#1b1918" to "#000000"),
    "#ede8de" to ("#262322" to "#101010"),
    "#ece6da" to ("#262322" to "#101010"),
    "#e7e1d5" to ("#2e2a28" to "#181818"),
    "#e0dacc" to ("#363230" to "#202020"),
    "#d9d2c4" to ("#3f3a37" to "#2a2a2a"),
    "#d2cabc" to ("#48423f" to "#363636"),
    "#b3f2f0ea" to ("#b31b1918" to "#b3000000"),
    // Text, icons and the inverted surfaces.
    "#fcfbf8" to ("#151312" to "#000000"),
    "#6e635e" to ("#a0968f" to "#9a9a9a"),
    "#635954" to ("#b0a69f" to "#aaaaaa"),
    "#584f4b" to ("#bfb6af" to "#bababa"),
    "#4d4542" to ("#cfc7c0" to "#cacaca"),
    "#423c38" to ("#d8d1cb" to "#d4d4d4"),
    "#37322f" to ("#e2dcd6" to "#dedede"),
    "#2c2826" to ("#e8e3dd" to "#e6e6e6"),
    "#211e1c" to ("#f4f0ea" to "#f2f2f2"),
    // Text without a colour of its own.
    "#000000" to ("#f4f0ea" to "#f2f2f2"),
    // Accent blue, lightened to stay readable.
    "#1142d4" to ("#7c9bff" to "#7c9bff"),
)

private const val EXTENSION = "Lfr/jakubiak/extension/theme/SystemBars;"

private val THEMES = listOf("Light", "Dark", "Black")

/** The colour lookup, added to the token singleton with the most room to spare, `Toolbar`. */
private val THEME_LOOKUP = buildString {
    // One "light dark black;" record per colour, which compresses better than a JS object.
    val table = PALETTE.entries.joinToString("", ";") { (light, themed) ->
        "$light ${themed.first} ${themed.second};"
    }
    appendLine("function c(v,t){")
    appendLine("const m=t?\"$table\".split(\";\"+v+\" \")[1]:0")
    appendLine("return m?m.split(/[ ;]/)[t-1]:v")
    appendLine("}")
}

/** Added to the token singleton `Style`: the selected theme, which every colour depends on. */
private const val THEME_PROPERTY = "property int theme:0\nfunction c(v){return Toolbar.c(v,theme)}\n"

private fun String.useTokens(lookup: String) =
    replace(TOKEN_COLOR) { "$lookup(\"${it.groupValues[1].lowercase()}\")" }

private fun String.importTokens() =
    replaceFirst("import QtQuick\n", "import QtQuick\nimport ark.tokens as ArkTokens\n")
        .also { if (it == this) throw PatchException("No QtQuick import to add the tokens after") }

private const val TYPOGRAPHY_COMMENT = "/// Default accessibility depends on ArkTokens.Settings.accessibility"

/**
 * Titles and other typography set no colour, so Qt draws them black. The source is stored
 * uncompressed: the colour takes the place of a comment of at least its length.
 */
private fun themeTypography(library: ByteArray) {
    val text = String(library, Charsets.ISO_8859_1)
    val start = text.indexOf(TYPOGRAPHY_COMMENT)
    if (start < 0 || start != text.lastIndexOf(TYPOGRAPHY_COMMENT)) {
        throw PatchException("Expected one typography source")
    }
    "color:ArkTokens.Style.c(\"#000000\")"
        .padEnd(TYPOGRAPHY_COMMENT.length)
        .toByteArray(Charsets.ISO_8859_1)
        .copyInto(library, start)
}

/** A few resources are stored uncompressed. Their colours are replaced and padded with spaces. */
private fun themeUncompressedTokens(library: ByteArray) {
    // Latin-1 maps every byte to one character, so indices are byte offsets.
    val matches = TOKEN_COLOR.findAll(String(library, Charsets.ISO_8859_1)).toList()
    if (matches.isEmpty()) throw PatchException("Expected uncompressed design tokens")
    matches.forEach { match ->
        "Style.c(\"${match.groupValues[1].lowercase()}\")"
            .padEnd(match.value.length)
            .toByteArray(Charsets.ISO_8859_1)
            .copyInto(library, match.range.first)
    }
}

private val themePickerQmlPatch = patch {
    dependsOn(qmlResourcesPatch)

    execute {
        // Design tokens: every colour of the component library goes through the lookup.
        editEveryQml(TOKEN_MARKER) { source ->
            // The spaces around the colons are dropped to make room.
            source.useTokens("Style.c").replace(" : ", ":").replace(" {", "{").also {
                if ("convertColor" in it) throw PatchException("Unknown colour expression in the design tokens")
            }
        }
        editQml("property var divider_inverted: QtObject") { source ->
            // Inside Style the function is in scope without a qualifier.
            source.replace("Style.c(", "c(")
                .replaceOnce("property int dividerSize", "${THEME_PROPERTY}property int dividerSize")
        }
        editQml("// file: toolbar.qml") { source ->
            source.replaceOnce("id: root\n", "id: root\n$THEME_LOOKUP")
        }
        editAppLibrary(::themeUncompressedTokens)
        editAppLibrary(::themeTypography)

        // The app's own palette. Black and white stay: they are used for shadows and paper.
        editQml("readonly property color selectionHandleBlue") { source ->
            Regex("""(readonly property color \w+: )"(#\w+)"""")
                .replace(source.importTokens()) {
                    val color = it.groupValues[2].lowercase()
                    if (color in PALETTE && color != "#000000") "${it.groupValues[1]}ArkTokens.Style.c(\"$color\")" else it.value
                }
        }

        // The window holds the picker page, because the settings source has no room for it. It also
        // loads the stored choice and tells Android which status bar icons to draw.
        editQml("id: setInitialSafeMarginsTimer") { source ->
            val names = THEMES.joinToString(",", "[", "]") { "\"$it\"" }
            val picker = listOf(
                "readonly property string theme: $names[ArkTokens.Style.theme]",
                "function setTheme(t) {",
                "ArkTokens.Style.theme = t",
                "Settings.setRawValue(\"morphe\", \"theme\", t)",
                "Qt.styleHints.colorScheme = t ? Qt.Dark : Qt.Light",
                "Qt.openUrlExternally(\"rmtheme:\" + t)",
                "}",
                "function themes() {",
                "stack.push(themePage)",
                "}",
                "property Component themePage: Component {",
                "StackPage {",
                "title: \"Theme\"",
                "backButtonEnabled: true",
                "isSettingsPage: true",
                "SettingsDialog {",
                "id: dialog",
                "title.text: \"\"",
                "opacity: 1",
                "padding: Values.contentMargin * 1.5",
                "flickable.contentHeight: card.height",
                "model: ObjectModel {",
                "Rectangle {",
                "id: card",
                "color: Colors.gray6",
                "radius: 8 * Values.scale",
                "width: dialog.cellWidth",
                "height: list.height + list.y * 2",
                "Column {",
                "id: list",
                "x: 48 * Values.scale",
                "y: x",
                "spacing: Values.contentMargin",
                "Repeater {",
                "model: $names",
                "delegate: RMRadioButton {",
                "text: modelData",
                "checked: index === ArkTokens.Style.theme",
                "onClicked: {",
                "setTheme(index)",
                "stack.pop()",
                "}",
                "}",
                "}",
                "}",
                "}",
                "}",
                "}",
                "}",
                "}",
            ).joinToString("\n")
            val restore = "listMode = PlatformHelpers.getValue(PlatformHelpers.ListMode, false);"
            val signal = "signal androidBackButtonClicked()"
            source.importTokens()
                .replaceOnce(restore, "$restore\nsetTheme(Number(Settings.rawValue(\"morphe\", \"theme\")) || 0)")
                .replaceOnce(signal, "$picker\n$signal")
        }

        // The entry to the picker, below Language in the settings.
        editQml("actions.openSupportPageAction.trigger()") { source ->
            val language = "onClicked: actions.languagePickerAction.trigger()"
            source.replaceOnce(
                language,
                "$language\n}\nArkControls.CellItem {\ntext: \"Theme\"\nstatus: window.theme\n" +
                    "onClicked: window.themes()",
                // The spaces after the colons are dropped to make room.
            ).replace(": ", ":")
        }
    }
}

private val themeSystemBarsPatch = patch {
    extendWith("extensions/theme.mpe")

    execute {
        // Qt does not keep the navigation bar in step with a theme chosen inside the app.
        val method = QtOpenUrlFingerprint.method
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION->apply(Landroid/content/Context;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :open
                return v0
            """,
            ExternalLabel("open", method.getInstruction(0)),
        )
    }
}

@Suppress("unused")
val themePickerPatch = patch(
    name = "Dark and black themes",
    description = "Adds a dark and a pure black theme to the app, chosen under Theme in Settings.",
) {
    compatibleWith(COMPATIBILITY_REMARKABLE)

    dependsOn(themePickerQmlPatch, themeSystemBarsPatch)
}
