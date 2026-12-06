package io.github.matthewriley05.machu.patches.unitywallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private fun BytecodePatchContext.replaceBooleanMethodCallWithFalse(fingerprint: Fingerprint) {
    val match = fingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $fingerprint")

    val method = match.method
    val callIndex = match.instructionMatches.first().index
    val moveResult = method.getInstruction<OneRegisterInstruction>(callIndex + 1)

    method.replaceInstruction(callIndex, "const/4 v${moveResult.registerA}, 0x0")
    method.replaceInstruction(callIndex + 1, "nop")
}

/**
 * Applies the shared AOSP compatibility, preview isolation, desk-position,
 * unlock-animation, and pause-delay patches for official Unity Super
 * Wallpaper builds (`ALPHA-2.6.574`).
 */
internal fun BytecodePatchContext.applyUnitySuperWallpaperAospPatches(
    targetClass: String,
    positionClass: String? = null,
) {
    if (classDefByOrNull(targetClass) == null ||
        classDefByOrNull(BASE_SUPER_WALLPAPER) == null
    ) {
        throw PatchException(
            "This patch requires the official Unity build (ALPHA-2.6.574).",
        )
    }

    // miui.os.Build reads -> false
    listOf(
        IsInternationalBuildFingerprint,
        IsTabletFingerprint,
        MiuiWallpaperManagerIsTabletFingerprint,
    ).forEach { fingerprint ->
        val match = fingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $fingerprint")

        val index = match.instructionMatches.first().index
        val register =
            match.instructionMatches.first()
                .getInstruction<OneRegisterInstruction>().registerA

        match.method.replaceInstruction(index, "const v$register, 0x0")
    }

    // Remove MIUI Settings and FeatureParser calls that do not exist on AOSP.
    replaceBooleanMethodCallWithFalse(DarkModeMiuiSettingsFingerprint)
    replaceBooleanMethodCallWithFalse(SupportAodFingerprint)

    // Use AOSP-safe defaults for MIUI settings that have no equivalent.
    listOf(
        IsThemeLockLiveWallpaperFingerprint to true,
        IsAodOpenedFingerprint to true,
        IsAodUsingSuperWallpaperStyleFingerprint to true,
    ).forEach { (fingerprint, value) ->
        val match = fingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $fingerprint")

        match.method.returnEarly(value)
    }

    // Remove `miui.os.Build.DEVICE` loads from supportVideo24Wallpaper().
    val video24Match = SupportVideo24WallpaperFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $SupportVideo24WallpaperFingerprint")

    val video24Method = video24Match.method
    val video24Instructions = video24Method.implementation!!.instructions

    var replacedDeviceReads = 0
    for (index in video24Instructions.indices.reversed()) {
        val instruction = video24Instructions[index]
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference

        if (field != null && field.definingClass == MIUI_BUILD && field.name == "DEVICE") {
            val register = (instruction as OneRegisterInstruction).registerA
            video24Method.replaceInstruction(index, "const-string v$register, \"\"")
            replacedDeviceReads++
        }
    }

    if (replacedDeviceReads == 0) {
        throw PatchException(
            "supportVideo24Wallpaper() no longer reads miui.os.Build.DEVICE; " +
                "update the AOSP compatibility patch.",
        )
    }

    // Weather/day-night settings: remove unguarded Settings.Global writes.
    val weatherMatch = WeatherSettingsWritesFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $WeatherSettingsWritesFingerprint")

    val weatherMethod = weatherMatch.method
    val weatherInstructions = weatherMethod.implementation!!.instructions

    var removedWrites = 0
    for (index in weatherInstructions.indices.reversed()) {
        val instruction = weatherInstructions[index]
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference

        if (reference != null &&
            reference.definingClass == SETTINGS_GLOBAL &&
            (reference.name == "putLong" || reference.name == "putInt")
        ) {
            weatherMethod.replaceInstruction(index, "nop")
            removedWrites++
        }
    }

    if (removedWrites == 0) {
        throw PatchException(
            "WeatherUtils.onPostExecute() no longer writes Settings.Global; " +
                "update the weather-settings patch.",
        )
    }

    // Preview engines: skip Unity player manipulation so preview/applied handoff stays clean.
    val engineCreateMatch = EngineCreateFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $EngineCreateFingerprint")

    val engineCreateMethod = engineCreateMatch.method
    val superIndex = engineCreateMethod.implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_SUPER
    }

    if (superIndex < 0) {
        throw PatchException("Engine onCreate() has no super call")
    }

    val afterSuper = engineCreateMethod.getInstruction(superIndex + 1)

    engineCreateMethod.addInstructionsWithLabels(
        superIndex + 1,
        """
            invoke-virtual { p0 }, $BASE_SUPER_ENGINE->isPreview()Z
            move-result v0
            if-eqz v0, :continue_create
            return-void
        """,
        ExternalLabel("continue_create", afterSuper),
    )

    listOf(
        EngineOnCommandFingerprint to "const/4 v0, 0x0\nreturn-object v0",
        EngineOnVisibilityChangedFingerprint to "return-void",
        EngineOnOffsetsChangedFingerprint to "return-void",
        EngineOnAmbientModeChangedFingerprint to "return-void",
        EngineOnTouchEventFingerprint to "return-void",
        EngineOnSurfaceCreatedFingerprint to "return-void",
        EngineOnSurfaceChangedFingerprint to "return-void",
    ).forEach { (fingerprint, returnCode) ->
        val match = fingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $fingerprint")

        val method = match.method
        val originalFirstInstruction = method.getInstruction(0)

        method.addInstructionsWithLabels(
            0,
            """
                invoke-virtual { p0 }, $BASE_SUPER_ENGINE->isPreview()Z
                move-result v0
                if-eqz v0, :continue_callback
                $returnCode
            """,
            ExternalLabel("continue_callback", originalFirstInstruction),
        )
    }

    // Desk positions: derive from service class name or return 0 for single-position packs.
    val positionMatch = SuperWallpaperHomePositionFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $SuperWallpaperHomePositionFingerprint")

    val positionMethod = positionMatch.method
    if (positionClass != null) {
        val originalFirstInstruction = positionMethod.getInstruction(0)
        positionMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $positionClass->get(Ljava/lang/String;)I
                move-result v0
                if-ltz v0, :original_position_lookup
                return v0
            """,
            ExternalLabel("original_position_lookup", originalFirstInstruction),
        )
    } else {
        positionMethod.returnEarly(0)
    }

    // Do not pause Unity while the wallpaper is visible.
    listOf(
        UnityDeskPauseDelayFingerprint to false,
        UnityAod2LockPauseDelayFingerprint to false,
        UnityWallPaperOffsetDelayFingerprint to false,
        UnitySendInitBlockPauseFingerprint to true,
        UnityInitBlockRunnablePauseFingerprint to true,
        UnityDarkModeCallbackPauseFingerprint to true,
        UnityActionLandPauseFingerprint to true,
    ).forEach { (fingerprint, isWide) ->
        val match = fingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $fingerprint")

        val instructionMatch = match.instructionMatches.last()
        val register = instructionMatch.getInstruction<OneRegisterInstruction>().registerA
        val replacement = if (isWide) {
            "const-wide/32 v$register, 0x7fffffff"
        } else {
            "const v$register, 0x7fffffff"
        }

        match.method.replaceInstruction(instructionMatch.index, replacement)
    }

    // Register ACTION_USER_PRESENT unconditionally on Android 14+.
    val filterMatch = UnityUserPresentIntentFilterFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $UnityUserPresentIntentFilterFingerprint")

    val addActionCall = filterMatch.instructionMatches.last()
    val addActionInstr = addActionCall.getInstruction<FiveRegisterInstruction>()
    val filterRegister = addActionInstr.registerC
    val actionStringRegister = addActionInstr.registerD

    filterMatch.method.addInstructions(
        addActionCall.index + 1,
        """
            const-string v$actionStringRegister, "android.intent.action.USER_PRESENT"
            invoke-virtual { v$filterRegister, v$actionStringRegister }, Landroid/content/IntentFilter;->addAction(Ljava/lang/String;)V
        """,
    )

    // Always continue the USER_PRESENT branch on unlock.
    val userPresentMatch = UnityUserPresentBranchFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $UnityUserPresentBranchFingerprint")

    val userPresentMethod = userPresentMatch.method
    userPresentMethod.replaceInstruction(userPresentMatch.instructionMatches[2].index, "nop")

    val previewBranchIndex = userPresentMatch.instructionMatches[4].index
    val previewBranch =
        userPresentMethod.getInstruction<BuilderOffsetInstruction>(previewBranchIndex)
    val previewContinueTarget = previewBranch.target.location.instruction!!

    userPresentMethod.addInstructionsWithLabels(
        previewBranchIndex,
        "goto :continue_user_present",
        ExternalLabel("continue_user_present", previewContinueTarget),
    )
    userPresentMethod.removeInstruction(previewBranchIndex + 1)

    // Do not discard the unlock while the display state is changing.
    val displayStateMatch = UnityDisplayStateCheckFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $UnityDisplayStateCheckFingerprint")

    val branchIndex = displayStateMatch.instructionMatches[3].index
    val displayStateMethod = displayStateMatch.method
    val branch = displayStateMethod.getInstruction<BuilderOffsetInstruction>(branchIndex)
    val target = branch.target.location.instruction!!

    displayStateMethod.addInstructionsWithLabels(
        branchIndex,
        "goto :run_desk_action",
        ExternalLabel("run_desk_action", target),
    )
    displayStateMethod.removeInstruction(branchIndex + 1)

    // Post the "Desk" Unity message immediately instead of 100 ms later.
    val deskMessageMatch = UnityDeskMessagePostFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $UnityDeskMessagePostFingerprint")

    val deskMessageCall = deskMessageMatch.instructionMatches.last()
    val delayRegister =
        deskMessageCall.getInstruction<FiveRegisterInstruction>().registerE

    deskMessageMatch.method.addInstruction(
        deskMessageCall.index,
        "const-wide/16 v$delayRegister, 0x0",
    )
}

/**
 * Delays `SuperWallpaperEngine.goToAodState()` on screen-off so the device's
 * closing animation finishes first, cancelling on wake or destroy.
 */
internal fun BytecodePatchContext.applyUnityAodDelayPatch(
    targetClass: String,
    delayMs: Int,
) {
    if (classDefByOrNull(targetClass) == null ||
        classDefByOrNull(BASE_SUPER_WALLPAPER) == null
    ) {
        throw PatchException(
            "This patch requires the official Unity build (ALPHA-2.6.574).",
        )
    }

    val aodStateMatch = AodStateMethodFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $AodStateMethodFingerprint")

    val aodStateMethod = aodStateMatch.method
    aodStateMethod.setAccessFlags(
        aodStateMethod.accessFlags and AccessFlags.PRIVATE.value.inv(),
    )

    val callMatch = AodStateCallFingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $AodStateCallFingerprint")

    val index = callMatch.instructionMatches.first().index
    val method = callMatch.method

    method.replaceInstruction(
        index,
        "iget-object v1, p0, $BASE_SUPER_ENGINE->this\$0:$BASE_SUPER_WALLPAPER",
    )
    method.addInstructions(
        index + 1,
        """
            invoke-static { v1 }, $BASE_SUPER_WALLPAPER->access${'$'}100($BASE_SUPER_WALLPAPER)Landroid/os/Handler;
            move-result-object v1
            const-wide/16 v2, 0x${delayMs.toString(16)}
            invoke-static { v1, p0, v0, v2, v3 }, $AOD_DELAY_HELPER->post(Landroid/os/Handler;${BASE_SUPER_ENGINE}IJ)V
        """,
    )

    listOf(AodWakeUpFingerprint, AodDestroyFingerprint).forEach { fingerprint ->
        val match = fingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $fingerprint")

        match.method.addInstruction(
            0,
            "invoke-static {}, $AOD_DELAY_HELPER->cancel()V",
        )
    }
}
