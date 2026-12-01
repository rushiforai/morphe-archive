package app.kyurem39.patches.mpvex

import app.kyurem39.patches.shared.Constants.COMPATIBILITY_MPVEX
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PLAYER_VIEW_MODEL = "Lapp/marlboroadvance/mpvex/ui/player/PlayerViewModel;"
private const val VIDEO_ASPECT = "Lapp/marlboroadvance/mpvex/ui/player/VideoAspect;"
private const val ASPECT_RESTORE =
    "Lapp/marlboroadvance/mpvex/ui/player/PlayerActivity\$handleFileLoaded\$1\$1;"
private const val PREFERENCES = "Lapp/marlboroadvance/mpvex/preferences/PlayerPreferences;"
private const val ANDROID_PREFERENCE =
    "Lapp/marlboroadvance/mpvex/preferences/preference/AndroidPreference;"
private const val MORPHE_HOOK = "Lapp/kyurem39/extension/MorpheHook;"
private const val MORPHE_AUTO_FILL = "Lapp/kyurem39/extension/MorpheAutoFill;"

private object ChangeVideoAspectFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(VIDEO_ASPECT, "Z"),
    strings = listOf("panscan", "video-aspect-override"),
    custom = { method, classDef ->
        classDef.type == PLAYER_VIEW_MODEL && method.name == "changeVideoAspect"
    },
)

@Suppress("unused")
val autoFillScreenPatch = bytecodePatch(
    name = "Auto fill screen",
    description = "Automatically crops or stretches videos that do not fill the height at playback start in landscape.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MPVEX)
    dependsOn(patchSettingsPatch, playerObserverPatch)

    execute {
        val setter = ChangeVideoAspectFingerprint.match().method
        val implementation = setter.implementation!!
        val instructions = implementation.instructions
        val savedAspect = instructions.indexOfFirst { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            field?.definingClass == PREFERENCES && field.name == "defaultVideoAspect"
        }
        val savedRatio = instructions.indexOfFirst { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            field?.definingClass == PREFERENCES && field.name == "defaultCustomAspectRatio"
        }
        val writes = instructions.mapIndexedNotNull { index, instruction ->
            val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            index.takeIf { method?.definingClass == ANDROID_PREFERENCE && method.name == "set" }
        }
        val afterWrites = writes.lastOrNull()?.plus(1) ?: -1
        val showUpdate = instructions.getOrNull(afterWrites) as? OneRegisterInstruction
        if (savedAspect < 2 || savedRatio != savedAspect + 4 ||
            writes != listOf(savedAspect + 1, savedRatio + 1) ||
            showUpdate?.opcode != Opcode.IF_EQZ ||
            showUpdate.registerA != implementation.registerCount - 1
        ) {
            throw PatchException("Could not isolate the saved aspect writes in changeVideoAspect.")
        }

        // Skip only the preference writes. The renderer, current aspect and update still use stock code.
        setter.addInstructionsWithLabels(
            savedAspect - 2,
            """
                invoke-static {}, $MORPHE_AUTO_FILL->isApplying()Z
                move-result v0
                if-nez v0, :show_update
            """,
            ExternalLabel("show_update", instructions[afterWrites]),
        )
        setter.addInstructions(
            0,
            "invoke-static {p2}, $MORPHE_AUTO_FILL->onAspectChange(Z)V",
        )

        val restore = mutableClassDefBy(ASPECT_RESTORE).methods.singleOrNull {
            it.name == "invokeSuspend" && it.parameterTypes.map { type -> type.toString() } ==
                listOf("Ljava/lang/Object;")
        } ?: throw PatchException("Could not find the file-load aspect restoration method.")
        val restoreInstructions = restore.implementation!!.instructions
        val callIndex = restoreInstructions.indices.singleOrNull { index ->
            val call = (restoreInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == PLAYER_VIEW_MODEL && call.name == setter.name &&
                call.parameterTypes.map { it.toString() } == listOf(VIDEO_ASPECT, "Z") &&
                call.returnType == "V"
        } ?: throw PatchException("Could not find the aspect setter in file-load restoration.")
        val call = restoreInstructions[callIndex] as? FiveRegisterInstruction
        if (call?.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 3) {
            throw PatchException("Unexpected aspect restoration call.")
        }
        restore.addInstructions(
            callIndex + 1,
            "invoke-static {v${call.registerC}, v${call.registerD}}, " +
                "$MORPHE_AUTO_FILL->onAspectRestored(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        val hook = mutableClassDefBy(MORPHE_HOOK)
        hook.methods.single { it.name == "onPlayerEvent" }.addInstructions(
            0,
            "invoke-static {p0, p1}, $MORPHE_AUTO_FILL->onPlayerEvent(Ljava/lang/Object;I)V",
        )
        hook.methods.single { it.name == "isAutoFillAvailable" }.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
