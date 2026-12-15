package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.theme

import app.morphe.patcher.Fingerprint

/**
 * One method of Sync's palette, `gb.i`, found by the line it logs when the system's own colours
 * are in use. Its class is the palette, whose every other method is one part of the theme.
 */
internal val paletteFingerprint = Fingerprint(
    returnType = "I",
    parameters = listOf(),
    strings = listOf("Using monet system: "),
)

/** Where the palette is worked out again after a colour of the theme changes. */
internal val paletteReloadFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Reloading monet"),
)

/**
 * Sync's colour row's answer to "what is drawn here when nothing is chosen", which knows its six
 * keys and throws for any other.
 */
internal val colourRowDefaultFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/ui/preferences/defaults/monet/MonetDarkColorOverridePreference;",
    returnType = "I",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("Unexpected color key: "),
)

private const val SETTINGS = "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton;"

/**
 * Reads a whole number setting by finding the field of that name on Sync's settings, which a key
 * of ours has no field for.
 */
internal val settingReadFingerprint = Fingerprint(
    definingClass = SETTINGS,
    returnType = "I",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("int", "Not found: ", "Error grabbing key: "),
)

/** Writes one the same way. */
internal val settingWriteFingerprint = Fingerprint(
    definingClass = SETTINGS,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I"),
    strings = listOf("int", "Error grabbing key: "),
)

/** Where every setting is read in afresh: a start, a restore, and a change of account. */
internal val settingsLoadFingerprint = Fingerprint(
    definingClass = SETTINGS,
    returnType = "Lcom/laurencedawson/reddit_sync/singleton/SettingsSingleton\$Settings;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("monet_manual_theme_color"),
)

/**
 * Where a text view is given its size, its face, and its link colour, which it takes from a
 * private method of its own that answers with the highlight colour.
 */
internal val textViewDressedFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/text/BaseTextView;",
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString()
                ?.endsWith("->setLinkTextColor(I)V") == true
        } == true
    },
)

/** Theme management's *Share theme*, which writes the theme out as JSON. */
internal val shareThemeFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;"),
    strings = listOf("monet_system", "THEME", "Error exporting thtme"),
)

/** The sheet *Load theme* opens, which reads a theme back out of JSON. */
internal val loadThemeFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("Theme loaded", "Could not load theme"),
)

/**
 * The theme's own preview, which draws its link example in the highlight colour by asking for it
 * directly rather than through a text view.
 */
internal val themePreviewFingerprint = Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/preferences/SingleThemePreferencePreview;",
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString() == "Lgb/i;->r(Z)I"
        } == true
    },
)
