package app.morphe.patches.youtube.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal object CreatorEndscreenOverlayFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("player_overlay_creator_endscreen"),
)

internal object AutonavEndscreenOverlayFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[1].toString() == "Z" &&
            classDef.methods.any { m ->
                m.returnType == "Ljava/lang/String;" &&
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.CONST_STRING &&
                            (insn as? ReferenceInstruction)?.getReference<StringReference>()?.string ==
                                "player_overlay_player_autonav_endscreen"
                    } == true
            }
    },
)

internal object OverlayIdentifierEmitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I"),
    strings = listOf("Null overlayIdentifier"),
)

@Suppress("unused")
val playerEnhancementsPatch = patch(
    name = "Player enhancements",
    description = "Adds PatchLab settings toggles to hide creator endscreen cards, channel watermarks, " +
        "autoplay countdowns, suggested action chips, info cards, timed reactions, seek/speedmaster " +
        "tooltips, paid-promo overlays, and comment teasers.",
    default = true,
) {
    category("Player")
    dependsOn(patchLabSettingsPatch)
    compatibleWith(*AppCompatibilities.youtube())
    extendWith(::playerEnhancementsHelperDex)

    execute {
        CreatorEndscreenOverlayFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PLAYER_ENHANCEMENTS_HELPER_DESCRIPTOR->filterCreatorEndscreen(Z)Z
                move-result p1
            """.trimIndent(),
        )

        AutonavEndscreenOverlayFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $PLAYER_ENHANCEMENTS_HELPER_DESCRIPTOR->filterAutoplayEndscreen(Z)Z
                move-result p2
            """.trimIndent(),
        )

        OverlayIdentifierEmitFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $PLAYER_ENHANCEMENTS_HELPER_DESCRIPTOR->filterOverlayState(Ljava/lang/String;I)I
                move-result p2
            """.trimIndent(),
        )
    }
}
