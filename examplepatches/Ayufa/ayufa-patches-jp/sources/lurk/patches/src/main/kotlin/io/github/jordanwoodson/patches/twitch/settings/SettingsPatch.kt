package io.github.jordanwoodson.patches.twitch.settings

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.apps.TWITCH
import io.github.jordanwoodson.patches.shared.apps.lurkSettings
import io.github.jordanwoodson.patches.shared.apps.reactNativeBundleLoader
import io.github.jordanwoodson.patches.shared.settings.SETTINGS_CLASS
import io.github.jordanwoodson.patches.twitch.shared.addInstruction
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

internal val twitchSettings = TWITCH.settings
internal const val TWITCH_BUNDLE = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchBundle;"
private const val STRING = "Ljava/lang/String;"

internal val twitchSettingsPatch = bytecodePatch(
    description = "Adds Lurk settings to Twitch: a Lurk row in Twitch's own Settings, the Lurk settings " +
        "launcher shortcut and the app settings link on Android's App info page.",
) {
    lurkSettings(TWITCH) {
        addComposeRow()
    }
}

/** Only Hermes consumers need this hook. Native-only patch combinations never read a manifest. */
internal val twitchBundleLoaderPatch = bytecodePatch {
    reactNativeBundleLoader(TWITCH, twitchSettingsPatch)
}

/**
 * Twitch's main Settings screen (MainSettingsFragmentV2; the legacy list screen MainSettingsFragment was
 * removed in 32.4.0) draws the About section's rows with row(title, description, onClick, icon, ?, composer,
 * $changed, $default). The Lurk row is drawn after Privacy Notice by a method added next to the section, with
 * the ghost icon and an onClick from the extension (Twitch's R8 renamed Kotlin's Function0, so the extension
 * implements the type the row takes).
 */
private fun BytecodePatchContext.addComposeRow() {
    val match = SettingsAboutSectionFingerprint.twitchMatch("Settings section with Privacy Notice")
    val section = match.method
    val instructions = section.implementation!!.instructions.toList()
    fun rowCall(index: Int) = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference

    // (title, description, onClick, icon, ?, composer, $changed, $default): the first call after the title.
    val privacy = match.instructionMatches.last().index
    val rowIndex = (privacy + 1 until instructions.size).firstOrNull { index ->
        instructions[index].opcode == Opcode.INVOKE_STATIC_RANGE && rowCall(index).let { call ->
            call != null && call.returnType == "V" && call.parameterTypes.map { it.toString() }.let {
                it.size == 8 && it[0] == STRING && it[1] == STRING && it[3] == "I" && it[6] == "I" && it[7] == "I"
            }
        }
    } ?: throw PatchException("Twitch: no Privacy Notice row in the Settings section")
    val row = rowCall(rowIndex)!!
    val rows = instructions.indices.count { rowCall(it) == row }
    if (rows < 5) throw PatchException("Twitch: the Settings section draws $rows rows with its row composable")
    Locators.record("twitch.settings.about_section", section)
    Locators.record("twitch.settings.row", row)
    val function0 = row.parameterTypes[2].toString()
    val composer = row.parameterTypes[5].toString()
    section.requireNotBranchTarget(rowIndex + 1, "the code after the Privacy Notice row")

    val rowMethod = "lurkSettingsRow"
    match.classDef.methods.add(
        ImmutableMethod(
            section.definingClass,
            rowMethod,
            listOf(ImmutableMethodParameter(composer, null, null)),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(9),
        ).toMutable().apply {
            // Like Twitch's own rows: no description and the fifth argument left at their defaults (0x12).
            addInstructions(
                0,
                """
                    const-string v0, "Lurk"
                    const/4 v1, 0x0
                    const-class v2, $function0
                    invoke-static { v2 }, $SETTINGS_CLASS->openAction(Ljava/lang/Class;)Ljava/lang/Object;
                    move-result-object v2
                    check-cast v2, $function0
                    const v3, ${resourceId(ResourceType.DRAWABLE, "ghost")}
                    const/4 v4, 0x0
                    move-object v5, p0
                    const/4 v6, 0x0
                    const/16 v7, 0x12
                    invoke-static/range { v0 .. v7 }, $row
                    return-void
                """,
            )
        },
    )
    val composerRegister = (instructions[rowIndex] as RegisterRangeInstruction).startRegister + 5
    section.addInstruction(
        rowIndex + 1,
        "invoke-static/range { v$composerRegister .. v$composerRegister }, " +
            "${section.definingClass}->$rowMethod($composer)V",
    )
}
