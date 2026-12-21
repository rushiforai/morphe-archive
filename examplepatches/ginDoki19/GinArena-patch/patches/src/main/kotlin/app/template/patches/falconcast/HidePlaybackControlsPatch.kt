package app.template.patches.falconcast

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FALCONCAST
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PLAYER_ACTIVITY = "Lcom/falconnew/live/activities/PlayerActivity;"
private const val PLAYER_VIEW = "Landroidx/media3/ui/PlayerView;"

private object FalconCastControllerSetupFingerprint : Fingerprint(
    definingClass = PLAYER_ACTIVITY,
    name = "I",
    returnType = "V",
    parameters = emptyList(),
)

private object FalconCastStreamAttachFingerprint : Fingerprint(
    definingClass = PLAYER_ACTIVITY,
    name = "C",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
    ),
)

private object FalconCastFullscreenToggleFingerprint : Fingerprint(
    definingClass = PLAYER_ACTIVITY,
    name = "G",
    returnType = "V",
    parameters = emptyList(),
)

private object FalconCastPictureInPictureFingerprint : Fingerprint(
    definingClass = PLAYER_ACTIVITY,
    name = "onPictureInPictureModeChanged",
    returnType = "V",
    parameters = listOf("Z", "Landroid/content/res/Configuration;"),
)

private object FalconCastPlayerViewHideFingerprint : Fingerprint(
    definingClass = PLAYER_VIEW,
    name = "b",
    returnType = "V",
    parameters = emptyList(),
)

private fun Instruction.usesRegister(register: Int): Boolean = when (this) {
    is OneRegisterInstruction -> registerA == register
    is TwoRegisterInstruction -> registerA == register || registerB == register
    is ThreeRegisterInstruction -> registerA == register || registerB == register || registerC == register
    is FiveRegisterInstruction -> registerC == register || registerD == register || registerE == register ||
        registerF == register || registerG == register
    is RegisterRangeInstruction -> register in startRegister until (startRegister + registerCount)
    else -> false
}

/**
 * FalconCast explicitly turns Media3 auto-show on in PlayerActivity.I() immediately before
 * playback. Its C() stream path attaches the player before invoking I(), so the first attachment
 * can still use PlayerView's default auto-show policy. Disable auto-show before setPlayer(), then
 * hide again after playWhenReady is set; also retain the I() correction and explicit refresh hide.
 * The fullscreen toggle is PlayerActivity.G(), where we re-hide on either orientation path.
 * Returning from PiP explicitly re-enables auto-show in onPictureInPictureModeChanged(); force it
 * off again there and hide after the player is paused on the return path.
 */
@Suppress("unused")
val falconCastHidePlaybackControlsPatch = bytecodePatch(
    name = "Hide playback controls at stream open",
    description = "Disables Media3 auto-show before the first player attachment and hides at stream start, fullscreen changes, and PiP return. Controls remain user-accessible.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FALCONCAST)

    execute {
        check(
            packageMetadata.packageName == "com.falconnew.live" &&
                packageMetadata.versionName == "4.3.4" &&
                packageMetadata.versionCode == "14",
        ) { "This playback-controls patch is pinned to FalconCast 4.3.4 (14)." }

        // Check raw definitions first. Resolving a Fingerprint marks its class mutable, so do not
        // resolve one until the all-or-nothing re-patch guard has established the current state.
        val playerClass = classDefByOrNull(PLAYER_ACTIVITY)
            ?: throw PatchException("FalconCast PlayerActivity class not found.")
        val setupRaw = playerClass.methods.firstOrNull {
            it.name == "I" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not read PlayerActivity.I() controller setup.")
        val streamAttachRaw = playerClass.methods.firstOrNull {
            it.name == "C" && it.returnType == "V" && it.parameterTypes == listOf(
                "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;",
            )
        }?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not read PlayerActivity.C() stream-attach path.")
        val fullscreenRaw = playerClass.methods.firstOrNull {
            it.name == "G" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not read PlayerActivity.G() fullscreen toggle.")
        val pictureInPictureRaw = playerClass.methods.firstOrNull {
            it.name == "onPictureInPictureModeChanged" && it.returnType == "V" &&
                it.parameterTypes == listOf("Z", "Landroid/content/res/Configuration;")
        }?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not read PlayerActivity.onPictureInPictureModeChanged().")

        fun hideCallCount(insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>): Int =
            insns.count { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode in setOf(
                    Opcode.INVOKE_VIRTUAL,
                    Opcode.INVOKE_INTERFACE,
                    Opcode.INVOKE_SUPER,
                    Opcode.INVOKE_STATIC,
                    Opcode.INVOKE_DIRECT,
                ) && ref?.definingClass == PLAYER_VIEW && ref.name == "b" &&
                    ref.returnType == "V" && ref.parameterTypes.isEmpty()
            }

        val setupHideCalls = hideCallCount(setupRaw)
        val streamAttachHideCalls = hideCallCount(streamAttachRaw)
        val fullscreenHideCalls = hideCallCount(fullscreenRaw)
        val pictureInPictureHideCalls = hideCallCount(pictureInPictureRaw)
        if (setupHideCalls == 1 && streamAttachHideCalls == 1 && fullscreenHideCalls == 2 && pictureInPictureHideCalls == 2) return@execute
        check(setupHideCalls == 0 && streamAttachHideCalls == 0 && fullscreenHideCalls == 0 && pictureInPictureHideCalls == 1) {
            "Playback-controls patch is partially applied or has an unexpected shape; use stock FalconCast 4.3.4."
        }

        val hideImpl = FalconCastPlayerViewHideFingerprint.method.instructions.toList()
        val hideField = (hideImpl.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
        val hideCall = (hideImpl.getOrNull(2) as? ReferenceInstruction)?.reference as? MethodReference
        check(
            hideImpl.size == 4 && hideImpl[0].opcode == Opcode.IGET_OBJECT &&
                hideField?.definingClass == PLAYER_VIEW && hideField.name == "j" && hideField.type == "Lk4/n;" &&
                hideImpl[1].opcode == Opcode.IF_EQZ && hideImpl[2].opcode == Opcode.INVOKE_VIRTUAL &&
                hideCall?.definingClass == "Lk4/n;" && hideCall.name == "g" &&
                hideCall.returnType == "V" && hideCall.parameterTypes.isEmpty() &&
                hideImpl[3].opcode == Opcode.RETURN_VOID,
        ) { "Unexpected FalconCast Media3 hide implementation; refusing to patch." }

        // First-attachment fix: C() calls PlayerView.setPlayer() before I() turns auto-show off.
        // The initial PlayerView can therefore show controls under Media3's default policy while
        // later stream choices inherit the already-disabled state. Disable it before attachment,
        // then explicitly hide once more after playWhenReady is set.
        val streamAttach = FalconCastStreamAttachFingerprint.method
        val attachInsns = streamAttach.instructions.toList()
        check(streamAttach.implementation?.registerCount == 37) {
            "Unexpected PlayerActivity.C() register layout."
        }
        val playerAttachIndices = attachInsns.indices.filter { index ->
            val ref = (attachInsns[index] as? ReferenceInstruction)?.reference as? MethodReference
            attachInsns[index].opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == PLAYER_VIEW &&
                ref.name == "setPlayer" && ref.returnType == "V" && ref.parameterTypes == listOf("Lu1/w0;")
        }
        val attachIndex = playerAttachIndices.singleOrNull()
            ?: throw PatchException("Expected one PlayerView.setPlayer() in PlayerActivity.C().")
        val attachInvoke = attachInsns[attachIndex] as? Instruction35c
            ?: throw PatchException("Unexpected PlayerView.setPlayer() invoke form.")
        val attachViewLoad = attachInsns.getOrNull(attachIndex - 2) as? ReferenceInstruction
        val attachViewField = attachViewLoad?.reference as? FieldReference
        val attachPlayerLoad = attachInsns.getOrNull(attachIndex - 1) as? ReferenceInstruction
        val attachPlayerField = attachPlayerLoad?.reference as? FieldReference
        check(
            attachInvoke.registerCount == 2 && attachInvoke.registerC == 0 && attachInvoke.registerD == 3 &&
                attachViewLoad?.opcode == Opcode.IGET_OBJECT && attachViewField?.definingClass == PLAYER_ACTIVITY &&
                attachViewField.name == "K" && attachViewField.type == PLAYER_VIEW &&
                attachPlayerLoad?.opcode == Opcode.IGET_OBJECT && attachPlayerField?.definingClass == PLAYER_ACTIVITY &&
                attachPlayerField.name == "I" && attachPlayerField.type == "Le2/i0;",
        ) { "Unexpected FalconCast PlayerView/player attachment sequence; refusing to patch." }
        val scratchRegister = 13
        check(attachInsns.drop(attachIndex + 1).none { it.usesRegister(scratchRegister) }) {
            "The verified scratch register is live after PlayerView.setPlayer(); refusing to patch."
        }
        streamAttach.addInstructions(attachIndex, """
            const/4 v$scratchRegister, 0x0
            invoke-virtual {v0, v$scratchRegister}, Landroidx/media3/ui/PlayerView;->setControllerAutoShow(Z)V
        """.trimIndent())

        val attachAfterPolicy = streamAttach.instructions.toList()
        val playWhenReadyIndices = attachAfterPolicy.indices.filter { index ->
            val ref = (attachAfterPolicy[index] as? ReferenceInstruction)?.reference as? MethodReference
            attachAfterPolicy[index].opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Le2/i0;" &&
                ref.name == "setPlayWhenReady" && ref.returnType == "V" && ref.parameterTypes == listOf("Z")
        }
        check(playWhenReadyIndices.size == 1) { "Expected one setPlayWhenReady() in PlayerActivity.C()." }
        val playReadyIdx = playWhenReadyIndices.single()
        streamAttach.addInstructions(playReadyIdx + 1, """
            iget-object v0, v1, Lcom/falconnew/live/activities/PlayerActivity;->K:Landroidx/media3/ui/PlayerView;
            invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V
        """.trimIndent())

        // Stream-open policy: preserve setUseController(true), but change only the immediately
        // following setControllerAutoShow(true) argument to false, then explicitly hide once after
        // PlayerView.h() refreshes playback/controller state.
        val setup = FalconCastControllerSetupFingerprint.method
        val setupInsns = setup.instructions.toList()
        val autoShowIndices = setupInsns.indices.filter { index ->
            val ref = (setupInsns[index] as? ReferenceInstruction)?.reference as? MethodReference
            setupInsns[index].opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == PLAYER_VIEW && ref.name == "setControllerAutoShow" &&
                ref.returnType == "V" && ref.parameterTypes == listOf("Z")
        }
        check(autoShowIndices.size == 2) { "Expected two PlayerView.setControllerAutoShow calls in PlayerActivity.I()." }

        val enableAutoShowIdx = autoShowIndices.first()
        val autoShowInvoke = setupInsns[enableAutoShowIdx] as? Instruction35c
            ?: throw PatchException("Unexpected setControllerAutoShow invoke form.")
        val previousControllerCall = (setupInsns.getOrNull(enableAutoShowIdx - 2) as? ReferenceInstruction)
            ?.reference as? MethodReference
        val previousConst = setupInsns.getOrNull(enableAutoShowIdx - 3)
        val previousConstInsn = previousConst as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
        val previousConstReg = previousConst as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
        check(
            autoShowInvoke.registerCount == 2 && autoShowInvoke.registerC == 0 && autoShowInvoke.registerD == 1 &&
                previousControllerCall?.definingClass == PLAYER_VIEW && previousControllerCall.name == "setUseController" &&
                previousControllerCall.parameterTypes == listOf("Z") &&
                previousConst?.opcode == Opcode.CONST_4 && previousConstReg?.registerA == 1 &&
                previousConstInsn?.narrowLiteral == 1,
        ) { "Unexpected normal-stream controller setup; refusing to patch." }

        setup.addInstructions(enableAutoShowIdx, "const/4 v1, 0x0")

        val setupAfterPolicy = setup.instructions.toList()
        val refreshIdx = setupAfterPolicy.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == PLAYER_VIEW &&
                ref.name == "h" && ref.returnType == "V" && ref.parameterTypes.isEmpty()
        }
        check(refreshIdx >= 0 &&
            (setupAfterPolicy[refreshIdx] as? Instruction35c)?.let { it.registerCount == 1 && it.registerC == 0 } == true) {
            "Could not identify PlayerView.h() refresh in PlayerActivity.I()."
        }
        setup.addInstructions(refreshIdx + 1, "invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V")

        // Fullscreen toggle: re-hide after each branch has applied orientation, resize, and view
        // geometry. Check branch targets first so no return path can skip the injected hide call.
        val fullscreen = FalconCastFullscreenToggleFingerprint.method
        val fullscreenInsns = fullscreen.instructions.toList()
        check(fullscreen.implementation?.registerCount == 5) { "Unexpected PlayerActivity.G() register layout." }
        val returns = fullscreenInsns.indices.filter { fullscreenInsns[it].opcode == Opcode.RETURN_VOID }
        val methodRefs = fullscreenInsns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        val playerViewLoads = fullscreenInsns.count { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET_OBJECT && ref?.definingClass == PLAYER_ACTIVITY &&
                ref.name == "K" && ref.type == PLAYER_VIEW
        }
        check(
            returns.size == 2 && playerViewLoads == 2 &&
                methodRefs.count { it.definingClass == "Landroid/app/Activity;" && it.name == "setRequestedOrientation" &&
                    it.parameterTypes == listOf("I") } == 2 &&
                methodRefs.count { it.definingClass == PLAYER_VIEW && it.name == "setResizeMode" &&
                    it.parameterTypes == listOf("I") } == 2,
        ) { "Unexpected fullscreen toggle operations; refusing to patch." }

        val pcs = fullscreenInsns.runningFold(0) { pc, instruction -> pc + instruction.codeUnits }
        val returnPcs = returns.map { pcs[it] }.toSet()
        check(fullscreenInsns.indices.none { index ->
            val branch = fullscreenInsns[index] as? OffsetInstruction
            branch != null && pcs[index] + branch.codeOffset in returnPcs
        }) { "A fullscreen branch targets return directly; refusing to patch." }

        returns.asReversed().forEach { index ->
            fullscreen.addInstructions(index, """
                iget-object v0, p0, Lcom/falconnew/live/activities/PlayerActivity;->K:Landroidx/media3/ui/PlayerView;
                invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V
            """.trimIndent())
        }

        // PiP entry already disables auto-show. The stock PiP-return branch re-enables it using
        // !o0, which explains why controls can come back after leaving PiP. Override only that
        // return-path argument and hide after the branch finishes restoring the activity/player.
        val pictureInPicture = FalconCastPictureInPictureFingerprint.method
        val pipInsns = pictureInPicture.instructions.toList()
        check(pictureInPicture.implementation?.registerCount == 4) {
            "Unexpected PlayerActivity.onPictureInPictureModeChanged() register layout."
        }
        val pipAutoShowIndices = pipInsns.indices.filter { index ->
            val ref = (pipInsns[index] as? ReferenceInstruction)?.reference as? MethodReference
            pipInsns[index].opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == PLAYER_VIEW && ref.name == "setControllerAutoShow" &&
                ref.returnType == "V" && ref.parameterTypes == listOf("Z")
        }
        val pipReturns = pipInsns.indices.filter { pipInsns[it].opcode == Opcode.RETURN_VOID }
        val pauseCount = pipInsns.count { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Le3/e;" &&
                ref.name == "pause" && ref.returnType == "V" && ref.parameterTypes.isEmpty()
        }
        check(pipAutoShowIndices.size == 2 && pipReturns.size == 2 && pauseCount == 1) {
            "Unexpected FalconCast PiP controller policy; refusing to patch."
        }
        val pipReturnAutoShow = pipInsns[pipAutoShowIndices.last()] as? Instruction35c
            ?: throw PatchException("Unexpected PiP-return setControllerAutoShow invoke form.")
        val pipReturnArgument = pipInsns.getOrNull(pipAutoShowIndices.last() - 1)
            as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
        check(
            pipReturnAutoShow.registerCount == 2 && pipReturnAutoShow.registerC == 2 &&
                pipReturnArgument?.opcode == Opcode.XOR_INT_LIT8 && pipReturnArgument.registerA == 3,
        ) { "Unexpected PiP-return auto-show expression; refusing to patch." }
        pictureInPicture.addInstructions(pipAutoShowIndices.last(), "const/4 p2, 0x0")

        val pipAfterPolicy = pictureInPicture.instructions.toList()
        val finalReturn = pipAfterPolicy.indices.last { pipAfterPolicy[it].opcode == Opcode.RETURN_VOID }
        pictureInPicture.addInstructions(finalReturn, """
            iget-object v0, p0, Lcom/falconnew/live/activities/PlayerActivity;->K:Landroidx/media3/ui/PlayerView;
            invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V
        """.trimIndent())
    }
}
