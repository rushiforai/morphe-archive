package io.github.kelsios.patches.artistfix

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** The name must differ from that of every other patch bundle, because all of them are read together. */
private const val EXTENSION = "extensions/tidal-artist-fix.mpe"
private const val HOOKS = "Lio/github/kelsios/artistfix/Hooks;"

private val TIDAL = Compatibility(
    name = "TIDAL",
    packageName = "com.aspiro.tidal",
    appIconColor = 0x000000,
    targets = listOf(
        AppTarget(version = "2.222.0"),
        AppTarget(version = "2.220.1"),
    ),
)

/**
 * Works with TIDAL alone and next to other patches. Other patches may change the same three methods, before
 * or after this one: nothing is replaced or moved here, and nothing depends on a position in the code.
 */
@Suppress("unused")
val artistFixPatch = patch(
    name = "Artist Fix",
    description = "Cleans up artist pages where TIDAL mixes artists of the same name, adds releases and guest songs " +
        "filed under another profile, and lists every artist once in the search. Settings are in TIDAL's own settings.",
    default = true,
) {
    category("Artists")
    compatibleWith(TIDAL)
    extendWith(EXTENSION)

    execute {
        AppOnCreateFingerprint.matchSingle().method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $HOOKS->onAppCreate(Landroid/app/Application;)V",
        )

        HttpClientBuildFingerprint.matchSingle().method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $HOOKS->onBuild($HTTP_CLIENT_BUILDER)V",
        )

        val settings = SettingsItemsFingerprint.matchSingle()
        connectSettingsRow(findSettingsTypes(settings.classDef))
        settings.method.apply {
            val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
            if (returns.isEmpty()) {
                throw PatchException("The settings of TIDAL are built in an unknown way")
            }
            // From the end, so that the places before stay where they are.
            returns.asReversed().forEach { index ->
                val list = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static/range { v$list .. v$list }, $HOOKS->onSettingsBuilt(Ljava/util/List;)V",
                )
            }
        }
    }
}
