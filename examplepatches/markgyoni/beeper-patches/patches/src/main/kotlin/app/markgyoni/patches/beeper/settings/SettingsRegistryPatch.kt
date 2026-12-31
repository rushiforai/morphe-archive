package app.markgyoni.patches.beeper.settings

import app.markgyoni.patches.shared.SETTINGS_CLASS
import app.markgyoni.patches.shared.fillPlaceholder
import app.markgyoni.patches.shared.toSmaliString
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val STRING = "Ljava/lang/String;"

private object BooperApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/beeper/chat/booper/BooperApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/** Sections of the Morphe settings page, in the order of the page. */
internal enum class SettingsSection(val title: String) {
    INBOX("Inbox"),
    CHATS("Chats"),
    PLAN_FEATURES("Plan features"),
    SAVED_MESSAGES("Deleted and edited messages"),
    ADVERTS("Adverts and popups"),
    PRIVACY("Privacy"),
    GOOGLE("Google login"),
    ADVANCED("Advanced"),
}

/** A row of the settings page. [smali] adds it to the extension, and can use v0 to v5. */
private class Row(val section: SettingsSection, val isSwitch: Boolean, val title: String, val smali: String)

private val rows = mutableListOf<Row>()

private fun strings(vararg values: String) =
    values.withIndex().joinToString("\n") { (index, value) -> "const-string v$index, \"${value.toSmaliString()}\"" }

/**
 * Adds a switch to the Morphe settings page. Call it from the `execute` block of a patch that depends on
 * [settingsRegistryPatch], and read the setting in the app with `Settings.isEnabled(key)`.
 */
internal fun registerSwitch(
    section: SettingsSection,
    key: String,
    title: String,
    summary: String,
    default: Boolean = true,
) {
    rows += Row(
        section, true, title,
        """
            ${strings(section.title, key, title, summary)}
            const/4 v4, ${if (default) "0x1" else "0x0"}
            invoke-static { v0, v1, v2, v3, v4 }, $SETTINGS_CLASS->addSwitch($STRING$STRING$STRING${STRING}Z)V
        """,
    )
}

/** Adds a row to the Morphe settings page that opens an activity of another app. */
internal fun registerLink(
    section: SettingsSection,
    title: String,
    summary: String,
    packageName: String,
    activityName: String,
    notFoundMessage: String,
) {
    rows += Row(
        section, false, title,
        """
            ${strings(section.title, title, summary, packageName, activityName, notFoundMessage)}
            invoke-static/range { v0 .. v5 }, $SETTINGS_CLASS->addLink(${STRING.repeat(6)})V
        """,
    )
}

/** Adds the row that clears the messages of the "Keep deleted messages" and "Edit history" patches. */
internal fun registerClearSavedMessages(section: SettingsSection, title: String, summary: String) {
    if (rows.any { it.title == title }) return
    rows += Row(
        section, false, title,
        """
            ${strings(section.title, title, summary)}
            invoke-static { v0, v1, v2 }, $SETTINGS_CLASS->addClearSavedMessages(${STRING.repeat(3)})V
        """,
    )
}

/**
 * Adds the settings of all other patches to the app. It has no name, because the other patches need it
 * also when the user does not select "Morphe settings". The settings then keep their default values.
 */
internal val settingsRegistryPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        // The same patch objects can run more than once in one process.
        rows.clear()

        BooperApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $SETTINGS_CLASS->setContext(Landroid/content/Context;)V",
        )
    }

    // This runs after all patches that depend on this one.
    finalize {
        // The switches of a section come first.
        val addRows = rows.sortedWith(compareBy({ it.section }, { !it.isSwitch }, { it.title }))
            .joinToString("\n") { it.smali }

        mutableClassDefBy(SETTINGS_CLASS)
            .fillPlaceholder("registerSettings", 6, "$addRows\nreturn-void")
    }
}
