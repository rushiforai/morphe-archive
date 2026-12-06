package io.github.matthewriley05.machu.patches.snowmountainwallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.matthewriley05.machu.patches.snowmountainwallpaper.Constants.COMPATIBILITY_SNOW_MOUNTAIN_SUPER_WALLPAPER

private fun BytecodePatchContext.removeGlobalSettingsWrites(fingerprint: Fingerprint) {
    val match = fingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $fingerprint")

    val method = match.method
    val instructions = method.implementation!!.instructions

    var removedWrites = 0
    for (index in instructions.indices.reversed()) {
        val instruction = instructions[index]
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference

        if (reference != null &&
            reference.definingClass == SETTINGS_GLOBAL &&
            (reference.name == "putLong" || reference.name == "putInt")
        ) {
            method.replaceInstruction(index, "nop")
            removedWrites++
        }
    }

    if (removedWrites == 0) {
        throw PatchException("No Settings.Global writes found in $fingerprint")
    }
}

private fun BytecodePatchContext.addPreviewReturnAfterSuper(fingerprint: Fingerprint) {
    val match = fingerprint.matchOrNull()
        ?: throw PatchException("Failed to match $fingerprint")

    val method = match.method
    val superIndex = method.implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_SUPER
    }

    if (superIndex < 0) {
        throw PatchException("Method ${method.name} has no super call")
    }

    val afterSuper = method.getInstruction(superIndex + 1)

    method.addInstructionsWithLabels(
        superIndex + 1,
        """
            invoke-virtual { p0 }, $BASE_SUPER_ENGINE->isPreview()Z
            move-result v0
            if-eqz v0, :continue_after_super
            return-void
        """,
        ExternalLabel("continue_after_super", afterSuper),
    )
}

private fun clearInstructionsAfter(method: MutableMethod, keepCount: Int, tailInstruction: String) {
    val impl = method.implementation!!
    val oldSize = impl.instructions.size
    method.addInstructions(keepCount, tailInstruction)
    val addedCount = impl.instructions.size - oldSize
    for (index in impl.instructions.lastIndex downTo (keepCount + addedCount)) {
        method.removeInstruction(index)
    }
}

private fun stripHapticUtilInitReferences(method: MutableMethod) {
    val instructions = method.implementation!!.instructions
    for (index in instructions.indices.reversed()) {
        val instr = instructions[index]
        val ref = (instr as? ReferenceInstruction)?.reference
        when {
            ref is MethodReference && ref.definingClass == "Lmiui/util/HapticFeedbackUtil;" -> {
                if (instr.opcode == Opcode.INVOKE_STATIC) {
                    val resultReg = method.getInstruction<OneRegisterInstruction>(index + 1).registerA
                    method.replaceInstruction(index, "const/4 v$resultReg, 0x0")
                    method.replaceInstruction(index + 1, "nop")
                } else {
                    method.replaceInstruction(index, "nop")
                }
            }
            ref is FieldReference && ref.type == "Lmiui/util/HapticFeedbackUtil;" ->
                method.replaceInstruction(index, "nop")
            ref is TypeReference && ref.type == "Lmiui/util/HapticFeedbackUtil;" -> {
                val reg = method.getInstruction<OneRegisterInstruction>(index).registerA
                if (instr.opcode == Opcode.CONST_CLASS) {
                    method.replaceInstruction(index, "const-class v$reg, Ljava/lang/Object;")
                } else {
                    method.replaceInstruction(index, "nop")
                }
            }
        }
    }
}

private fun removeHapticFeedbackCalls(method: MutableMethod) {
    val instructions = method.implementation!!.instructions
    var removedCalls = 0
    for (index in instructions.indices.reversed()) {
        val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        if (ref != null && ref.definingClass == "Lmiui/util/HapticFeedbackUtil;") {
            val resultReg = method.getInstruction<OneRegisterInstruction>(index + 1).registerA
            method.replaceInstruction(index, "const/4 v$resultReg, 0x0")
            method.replaceInstruction(index + 1, "nop")
            removedCalls++
        }
    }
    if (removedCalls == 0) {
        throw PatchException("Expected HapticFeedbackUtil calls in ${method.definingClass}.${method.name}()")
    }
}

@Suppress("unused")
val snowmountainSuperWallpaperPatch = bytecodePatch(
    name = "Snow Mountain Super Wallpaper (AOSP)",
    description = "Makes the official Snow Mountain Super Wallpaper work on non-MIUI Android: " +
        "removes MIUI framework crashes, fixes ambient-mode and weather settings, " +
        "restores the unlock animation, and keeps picker applies stable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SNOW_MOUNTAIN_SUPER_WALLPAPER)

    // Applied with this patch but not listed separately.
    dependsOn(snowmountainSuperWallpaperResourcePatch)

    // Provides DelayedAodTransition for the optional screen-off delay patch.
    extendWith("extensions/extension.mpe")

    execute {
        if (classDefByOrNull(SNOWMOUNTAIN_SUPER_WALLPAPER) == null ||
            classDefByOrNull(BASE_SUPER_WALLPAPER) == null ||
            classDefByOrNull(BASE_SUPER_ENGINE) == null
        ) {
            throw PatchException(
                "This patch requires the official Snow Mountain build (ALPHA-2.7.575-12301939-vulkan).",
            )
        }

        // Remove miui.os.UserHandle.myUserId() from wallpaper manager static initializer.
        val userHandleMatch = UserHandleMyUserIdFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $UserHandleMyUserIdFingerprint")
        userHandleMatch.method.replaceInstruction(
            userHandleMatch.instructionMatches.first().index,
            "nop",
        )

        // Remove MiuiSettings$System.getBoolean() from dark wallpaper mode observer.
        val darkModeMatch = DarkModeMiuiSettingsFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $DarkModeMiuiSettingsFingerprint")
        val darkModeMethod = darkModeMatch.method
        val darkModeCallIndex = darkModeMatch.instructionMatches.last().index
        val darkModeResult = darkModeMethod.getInstruction<OneRegisterInstruction>(darkModeCallIndex + 1)
        darkModeMethod.replaceInstruction(darkModeCallIndex, "const/4 v${darkModeResult.registerA}, 0x0")
        darkModeMethod.replaceInstruction(darkModeCallIndex + 1, "nop")

        // miui.os.Build boolean reads -> false
        listOf(
            DisplayUtilsIsTabletFingerprint,
            IsInternationalBuildFingerprint,
        ).forEach { fingerprint ->
            val match = fingerprint.matchOrNull()
                ?: throw PatchException("Failed to match $fingerprint")

            val instrMatch = match.instructionMatches.first()
            val register = instrMatch.getInstruction<OneRegisterInstruction>().registerA
            match.method.replaceInstruction(instrMatch.index, "const/4 v$register, 0x0")
        }

        // Remove miui.os.Build.DEVICE reads from WallpaperAuthorityUtils.
        val deviceMatch = WallpaperAuthorityDeviceFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $WallpaperAuthorityDeviceFingerprint")
        val deviceMethod = deviceMatch.method
        val deviceInstructions = deviceMethod.implementation!!.instructions
        var replacedDeviceReads = 0
        for (index in deviceInstructions.indices.reversed()) {
            val instruction = deviceInstructions[index]
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference

            if (field != null && field.definingClass == "Lmiui/os/Build;" && field.name == "DEVICE") {
                val register = (instruction as OneRegisterInstruction).registerA
                deviceMethod.replaceInstruction(index, "const-string v$register, \"\"")
                replacedDeviceReads++
            }
        }
        if (replacedDeviceReads == 0) {
            throw PatchException("Failed to remove miui.os.Build.DEVICE reads")
        }

        // Use AOSP-safe defaults for MIUI settings that have no equivalent.
        listOf(
            IsThemeLockLiveWallpaperFingerprint,
            IsAodOpenedFingerprint,
            IsAodUsingSuperWallpaperStyleFingerprint,
        ).forEach { fingerprint ->
            val match = fingerprint.matchOrNull()
                ?: throw PatchException("Failed to match $fingerprint")

            match.method.returnEarly(true)
        }

        // Remove unguarded Settings.Global writes from sunrise/sunset helpers.
        removeGlobalSettingsWrites(WeatherSettingsWritesFingerprint)
        removeGlobalSettingsWrites(SunTimeSettingsWritesFingerprint)

        // Preview engines: skip singleton renderer manipulation so preview/applied handoff stays clean.
        addPreviewReturnAfterSuper(EngineCreateFingerprint)
        addPreviewReturnAfterSuper(BaseEngineCreateFingerprint)
        addPreviewReturnAfterSuper(BaseEngineDestroyFingerprint)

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

        // Keep visible animation running instead of pausing after a few seconds.
        listOf(
            BaseSuperDeskPauseDelayFingerprint,
            BaseSuperWakePauseDelayFingerprint,
            BaseSuperOffsetPauseDelayFingerprint,
            SnowmountainBaseDeskPauseDelayFingerprint,
            SnowmountainBaseWakePauseDelayFingerprint,
            SnowmountainBaseOffsetPauseDelayFingerprint,
            SnowmountainDeskWakePauseDelayFingerprint,
        ).forEach { fingerprint ->
            val match = fingerprint.matchOrNull()
                ?: throw PatchException("Failed to match $fingerprint")

            match.method.returnEarly(Int.MAX_VALUE)
        }

        listOf(
            EngineActionLandPauseFingerprint,
            EngineVisiblePauseFingerprint,
            DarkModeCallbackPauseFingerprint,
            InitRunnablePauseFingerprint,
        ).forEach { fingerprint ->
            val match = fingerprint.matchOrNull()
                ?: throw PatchException("Failed to match $fingerprint")

            val instrMatch = match.instructionMatches.last()
            val register = instrMatch.getInstruction<OneRegisterInstruction>().registerA
            match.method.replaceInstruction(instrMatch.index, "const-wide/32 v$register, 0x7fffffff")
        }

        // Always continue USER_PRESENT on unlock and post Desk transition immediately.
        val userPresentMatch = UserPresentBranchFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $UserPresentBranchFingerprint")
        val userPresentMethod = userPresentMatch.method
        val delayMatch = userPresentMatch.instructionMatches[1]
        val delayRegister = delayMatch.getInstruction<OneRegisterInstruction>().registerA
        userPresentMethod.replaceInstruction(delayMatch.index, "const-wide/16 v$delayRegister, 0x0")
        userPresentMethod.replaceInstruction(userPresentMatch.instructionMatches.last().index, "nop")

        // Do not discard unlock transition while display/keyguard state is updating.
        val displayStateMatch = DisplayStateBranchFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $DisplayStateBranchFingerprint")
        val displayStateMethod = displayStateMatch.method
        val branchIndex = displayStateMatch.instructionMatches[1].index
        val branch = displayStateMethod.getInstruction<BuilderOffsetInstruction>(branchIndex)
        val target = branch.target.location.instruction!!
        displayStateMethod.addInstructionsWithLabels(
            branchIndex,
            "goto :run_desk_action",
            ExternalLabel("run_desk_action", target),
        )
        displayStateMethod.removeInstruction(branchIndex + 1)

        // Strip unused MIUIX haptic & nested-scroll framework calls so DEX verification passes cleanly.
        val platformCheckMatch = PlatformConstantsCheckVersionFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $PlatformConstantsCheckVersionFingerprint")
        clearInstructionsAfter(
            platformCheckMatch.method,
            keepCount = 0,
            tailInstruction = "const/4 v0, 0x0\nreturn v0",
        )

        listOf(
            LinearVibratorInitFingerprint,
            LinearVibratorPerformFingerprint,
            LinearVibratorSupportFingerprint,
        ).forEach { fingerprint ->
            val match = fingerprint.matchOrNull()
                ?: throw PatchException("Failed to match $fingerprint")
            removeHapticFeedbackCalls(match.method)
        }

        val hapticInitMatch = HapticFeedbackCompatInitFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $HapticFeedbackCompatInitFingerprint")
        stripHapticUtilInitReferences(hapticInitMatch.method)

        val hapticExtMatch = HapticFeedbackCompatPerformExtFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $HapticFeedbackCompatPerformExtFingerprint")
        clearInstructionsAfter(
            hapticExtMatch.method,
            keepCount = 0,
            tailInstruction = "const/4 v0, 0x0\nreturn v0",
        )

        val viewParentMatch = MiuiViewParentCompatFingerprint.matchOrNull()
            ?: throw PatchException("Failed to match $MiuiViewParentCompatFingerprint")
        val viewParentClass = mutableClassDefBy(viewParentMatch.classDef.type)
        viewParentClass.methods.forEach { method ->
            val instructions = method.implementation?.instructions ?: return@forEach
            var index = 0
            while (index < instructions.size) {
                val instr = instructions[index]
                val typeRef = (instr as? ReferenceInstruction)?.reference as? TypeReference
                if (instr.opcode == Opcode.INSTANCE_OF &&
                    typeRef != null &&
                    typeRef.type.startsWith("Lmiui/core/view/NestedScrollingParent")
                ) {
                    val branch = instructions[index + 1] as? BuilderOffsetInstruction
                        ?: throw PatchException("Unexpected instruction after MIUI NestedScrollingParent instanceof")
                    val targetIndex = branch.target.location.index
                    for (removeIdx in targetIndex - 1 downTo index) {
                        method.removeInstruction(removeIdx)
                    }
                    index = 0
                    continue
                }
                index++
            }
        }
    }
}
