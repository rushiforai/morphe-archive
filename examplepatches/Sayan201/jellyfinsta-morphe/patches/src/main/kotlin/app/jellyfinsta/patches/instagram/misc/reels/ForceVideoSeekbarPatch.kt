/*
 * Copyright (C) 2026 Jellyfinsta / Sayan201 <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.reels

import app.jellyfinsta.patches.instagram.misc.mobileconfig.overrideMobileConfigBooleanFlag
import app.jellyfinsta.patches.instagram.misc.settings.settingsPatch
import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.jellyfinsta.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.jellyfinsta.patches.instagram.utils.enableSettings
import app.jellyfinsta.patches.instagram.utils.parameterRegisterStart
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"
private const val EXTENSION = "$PATCHES_DESCRIPTOR/reels/ForceVideoSeekbar;"
private const val SHOULD_FORCE = "$EXTENSION->shouldForceSeekbar()Z"
private const val DRAW_GLOW_DOT =
    "$EXTENSION->drawSeekbarGlowDot(Landroid/widget/SeekBar;Landroid/graphics/Canvas;)V"
private const val IGNORE_DOCK_TOUCH =
    "$EXTENSION->shouldIgnoreDockTouch(Landroid/widget/SeekBar;Landroid/view/MotionEvent;)Z"
private const val VIDEO_SCRUBBER_SEEKBAR = "Lcom/instagram/ui/mediaactions/VideoScrubberSeekBar;"
private const val APP_COMPAT_SEEKBAR = "Landroidx/appcompat/widget/AppCompatSeekBar;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"

private object BelowMinScrubberDurationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(USER_SESSION, "J", "Z"),
    returnType = "Z",
    filters = listOf(
        literal(36601208788030152L),
        literal(36601208785343172L),
    ),
)

private object ShowCarouselScrubberForDurationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(USER_SESSION, "J", "Z", "Z"),
    returnType = "Z",
    filters = listOf(
        literal(36601208788030152L),
        literal(36601208785343172L),
    ),
)

private object UniversalScrubberDurationGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(USER_SESSION, "J", "Z"),
    returnType = "Z",
    filters = listOf(
        literal(36319733809557818L),
        literal(36601208786326215L),
    ),
)

private object ScrubberBinderMountFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "requireViewById",
        ),
        string("clips_attached_scrubber_view_tag"),
    ),
)

internal fun installForceBooleanReturnHook(
    method: MutableMethod,
    returnTrue: Boolean,
) {
    val returnConst = if (returnTrue) "0x1" else "0x0"
    method.addInstructions(
        0,
        """
        invoke-static {}, $SHOULD_FORCE
        move-result t0
        if-eqz t0, :jelly_keep_scrubber_check
        const/4 t0, $returnConst
        return t0
        """.trimIndent(),
        ExternalLabel("jelly_keep_scrubber_check", method.getInstruction(0)),
    )
}

internal fun installScrubberBinderAudioGuardBypass(method: MutableMethod) {
    val tagIndex = method.instructions.indexOfFirst { instr ->
        (instr.opcode == Opcode.CONST_STRING || instr.opcode == Opcode.CONST_STRING_JUMBO) &&
            instr.getReference<com.android.tools.smali.dexlib2.iface.reference.StringReference>()?.string ==
            "clips_attached_scrubber_view_tag"
    }
    if (tagIndex <= 0) return

    val requireViewIdx = (0 until tagIndex).lastOrNull { idx ->
        val ref = method.getInstruction(idx).getReference<MethodReference>()
        ref?.definingClass == "Landroid/view/View;" && ref.name == "requireViewById"
    } ?: return

    val sessionBoolCallIdx = (0 until requireViewIdx).lastOrNull { idx ->
        val instr = method.getInstruction(idx)
        val ref = instr.getReference<MethodReference>()
        instr.opcode == Opcode.INVOKE_STATIC &&
            ref?.parameterTypes?.map(CharSequence::toString) == listOf(USER_SESSION) &&
            ref.returnType == "Z"
    } ?: return

    val moveResultIdx = sessionBoolCallIdx + 1
    if (moveResultIdx >= method.instructions.size ||
        method.getInstruction(moveResultIdx).opcode != Opcode.MOVE_RESULT
    ) {
        return
    }
    val resultReg = (method.getInstruction(moveResultIdx) as OneRegisterInstruction).registerA
    val keepInstr = method.getInstruction(moveResultIdx + 1)

    method.addInstructions(
        moveResultIdx + 1,
        """
        invoke-static {}, $SHOULD_FORCE
        move-result t0
        if-eqz t0, :jelly_keep_binder_guard
        const/4 t0, 0x0
        move/from16 v$resultReg, t0
        """.trimIndent(),
        ExternalLabel("jelly_keep_binder_guard", keepInstr),
    )
}

private object VideoScrubberSeekBarInitFingerprint : Fingerprint(
    definingClass = VIDEO_SCRUBBER_SEEKBAR,
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
)

internal fun installVideoScrubberGlowDotOnClass(seekBarClass: MutableClass): Boolean {
    if (seekBarClass.methods.any {
            it.name == "onDraw" && it.parameterTypes.map(CharSequence::toString) == listOf(CANVAS)
        }
    ) {
        return false
    }
    val superType = seekBarClass.superclass ?: APP_COMPAT_SEEKBAR
    val onDrawMethod = ImmutableMethod(
        seekBarClass.type,
        "onDraw",
        listOf(ImmutableMethodParameter(CANVAS, emptySet(), null)),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.DECLARED_SYNCHRONIZED.value,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(2),
    ).toMutable()
    onDrawMethod.addInstructions(
        0,
        """
        invoke-super {v0, v1}, $superType->onDraw($CANVAS)V
        invoke-static {v0, v1}, $DRAW_GLOW_DOT
        return-void
        """.trimIndent(),
    )
    seekBarClass.methods.add(onDrawMethod)
    return true
}

internal fun installVideoScrubberGlowDotHook() {
    val seekBarClass = VideoScrubberSeekBarInitFingerprint.matchOrNull()?.classDef ?: return
    if (installVideoScrubberGlowDotOnClass(seekBarClass)) {
        enableSettings("seekbarGlowDot")
    }
}

internal fun installVideoScrubberDockTouchGuardOnClass(seekBarClass: MutableClass): Boolean {
    val existing = seekBarClass.methods.firstOrNull {
        it.name == "dispatchTouchEvent" && it.parameterTypes.map(CharSequence::toString) == listOf(MOTION_EVENT)
    }
    if (existing != null) {
        val alreadyHooked = existing.instructions.any { instr ->
            instr.opcode == Opcode.INVOKE_STATIC &&
                instr.getReference<MethodReference>()?.let {
                    it.definingClass == EXTENSION && it.name == "shouldIgnoreDockTouch"
                } == true
        }
        if (alreadyHooked) return false
        val thisReg = parameterRegisterStart(existing)
        val eventReg = thisReg + 1
        existing.addInstructions(
            0,
            """
            move-object/from16 t0, v$thisReg
            move-object/from16 t1, v$eventReg
            invoke-static {t0, t1}, $IGNORE_DOCK_TOUCH
            move-result t0
            if-eqz t0, :jelly_allow_seek_touch
            const/4 t0, 0x0
            return t0
            """.trimIndent(),
            ExternalLabel("jelly_allow_seek_touch", existing.getInstruction(0)),
        )
        return true
    }

    val superType = seekBarClass.superclass ?: APP_COMPAT_SEEKBAR
    val dispatchMethod = ImmutableMethod(
        seekBarClass.type,
        "dispatchTouchEvent",
        listOf(ImmutableMethodParameter(MOTION_EVENT, emptySet(), null)),
        "Z",
        AccessFlags.PUBLIC.value,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(3),
    ).toMutable()
    dispatchMethod.addInstructions(
        0,
        """
        invoke-static {v1, v2}, $IGNORE_DOCK_TOUCH
        move-result v0
        if-eqz v0, :jelly_allow_seek_touch
        const/4 v0, 0x0
        return v0
        :jelly_allow_seek_touch
        invoke-super {v1, v2}, $superType->dispatchTouchEvent($MOTION_EVENT)Z
        move-result v0
        return v0
        """.trimIndent(),
    )
    seekBarClass.methods.add(dispatchMethod)
    return true
}

internal fun installVideoScrubberDockTouchGuardHook() {
    val seekBarClass = VideoScrubberSeekBarInitFingerprint.matchOrNull()?.classDef ?: return
    installVideoScrubberDockTouchGuardOnClass(seekBarClass)
}

@Suppress("unused")
val forceVideoSeekbarPatch =
    patch(
        name = "Force video seekbar",
        description = "Forces every Reel and video (including short clips and saved-audio Reels) to display an interactive seekbar",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(
            settingsPatch,
            overrideMobileConfigBooleanFlag(
                // Ensure the MobileConfig boolean hook is installed; dynamic scrubber overrides are
                // gated at runtime by ForceVideoSeekbar.shouldForceSeekbar().
                override = "BOGUS" to true,
            ),
        )

        execute {
            val belowMinMethod = BelowMinScrubberDurationFingerprint.matchOrNull()?.method
                ?: throw PatchException("Force video seekbar: could not find minimum scrubber duration gate")
            installForceBooleanReturnHook(belowMinMethod, returnTrue = false)

            ShowCarouselScrubberForDurationFingerprint.matchOrNull()?.method?.let {
                installForceBooleanReturnHook(it, returnTrue = true)
            }
            UniversalScrubberDurationGateFingerprint.matchOrNull()?.method?.let {
                installForceBooleanReturnHook(it, returnTrue = true)
            }
            ScrubberBinderMountFingerprint.matchOrNull()?.method?.let {
                installScrubberBinderAudioGuardBypass(it)
            }

            installVideoScrubberGlowDotHook()
            installVideoScrubberDockTouchGuardHook()
            enableSettings("forceVideoSeekbar")
        }
    }
