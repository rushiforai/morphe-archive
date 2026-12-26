/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.navigation

import app.jellyfinsta.patches.instagram.utils.parameterRegisterStart
import app.jellyfinsta.patches.instagram.misc.reels.installVideoScrubberGlowDotHook
import app.jellyfinsta.patches.instagram.misc.settings.settingsPatch
import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.jellyfinsta.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.jellyfinsta.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION = "$PATCHES_DESCRIPTOR/navigation/LiquidGlassDock;"
private const val OBJECT = "Ljava/lang/Object;"
private const val VIEW = "Landroid/view/View;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val OUTLINE_PROVIDER = "Landroid/view/ViewOutlineProvider;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"

private object FragmentPerformCreateFingerprint : Fingerprint(
    definingClass = FRAGMENT,
    name = "performCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

private object FragmentPerformViewCreatedFingerprint : Fingerprint(
    definingClass = FRAGMENT,
    name = "performViewCreated",
    parameters = listOf(),
    returnType = "V",
)

private object FragmentPerformStartFingerprint : Fingerprint(
    definingClass = FRAGMENT,
    name = "performStart",
    parameters = listOf(),
    returnType = "V",
)

private object FragmentPerformResumeFingerprint : Fingerprint(
    definingClass = FRAGMENT,
    name = "performResume",
    parameters = listOf(),
    returnType = "V",
)

private object FragmentPerformStopFingerprint : Fingerprint(
    definingClass = FRAGMENT,
    name = "performStop",
    parameters = listOf(),
    returnType = "V",
)

private object FragmentPerformDestroyViewFingerprint : Fingerprint(
    definingClass = FRAGMENT,
    name = "performDestroyView",
    parameters = listOf(),
    returnType = "V",
)

private object FragmentPerformDestroyFingerprint : Fingerprint(
    definingClass = FRAGMENT,
    name = "performDestroy",
    parameters = listOf(),
    returnType = "V",
)

private object ApplyTabBarStyleFingerprint : Fingerprint(
    strings = listOf("MainTabUtil.applyTabBarStyle"),
)

private object ApplyFloatingTabBarStyleFingerprint : Fingerprint(
    classFingerprint = ApplyTabBarStyleFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(ACTIVITY, VIEW, "Ljava/lang/Integer;", "I"),
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.COLOR, "floating_tab_bar_shadow"),
        methodCall(definingClass = "Landroid/graphics/drawable/InsetDrawable;", name = "<init>"),
        fieldAccess(
            definingClass = OUTLINE_PROVIDER,
            name = "BACKGROUND",
            opcode = Opcode.SGET_OBJECT,
        ),
        methodCall(
            parameters = listOf(VIEW, OUTLINE_PROVIDER, "I"),
            returnType = "V",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterWithin(4),
        ),
    ),
)

private object ApplyStandardTabBarStyleFingerprint : Fingerprint(
    classFingerprint = ApplyTabBarStyleFingerprint,
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf(ACTIVITY, VIEW, "L", "L", "L", "Ljava/lang/Integer;", "I", "I"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/drawable/ColorDrawable;", name = "<init>"),
        fieldAccess(
            definingClass = OUTLINE_PROVIDER,
            name = "BACKGROUND",
            opcode = Opcode.SGET_OBJECT,
        ),
    ),
)

private object UpdateTabBarBackgroundColorFingerprint : Fingerprint(
    classFingerprint = ApplyTabBarStyleFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(VIEW, "I"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/Paint;", name = "setColor"),
        methodCall(definingClass = "Landroid/graphics/drawable/Drawable;", name = "invalidateSelf"),
    ),
)

private object UpdateFloatingGradientFingerprint : Fingerprint(
    classFingerprint = ApplyTabBarStyleFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(ACTIVITY, VIEW, "I"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/drawable/GradientDrawable;", name = "setOrientation"),
    ),
)

private object SetTabBarVisibilityFingerprint : Fingerprint(
    classFingerprint = ApplyTabBarStyleFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(ACTIVITY, "I"),
    returnType = "V",
    filters = listOf(
        methodCall(returnType = "V", parameters = listOf("I")),
    ),
)

private object SetNativeTabBarVisibilityBridgeFingerprint : Fingerprint(
    definingClass = EXTENSION,
    name = "setNativeTabBarVisibility",
    parameters = listOf(ACTIVITY, "I"),
    returnType = "V",
)

private object SettingsScreenFragmentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L", "Ljava/lang/String;"),
    strings = listOf("screen_id", "entry_point"),
)

private object SettingsScreenOnViewCreatedFingerprint : Fingerprint(
    classFingerprint = SettingsScreenFragmentFingerprint,
    name = "onViewCreated",
    parameters = listOf(VIEW, "Landroid/os/Bundle;"),
    returnType = "V",
)

private object SettingsScreenOnResumeFingerprint : Fingerprint(
    classFingerprint = SettingsScreenFragmentFingerprint,
    name = "onResume",
    parameters = listOf(),
    returnType = "V",
)

private object IgFragmentOnDestroyFingerprint : Fingerprint(
    strings = listOf("IgFragment.onDestroy"),
    name = "onDestroy",
    parameters = listOf(),
    returnType = "V",
)

private object IgTabHostFragmentOnResumeFingerprint : Fingerprint(
    strings = listOf("IgTabHostFragment.onResume"),
    name = "onResume",
    parameters = listOf(),
    returnType = "V",
)

private object DefaultMainTabClassFingerprint : Fingerprint(
    strings = listOf("notification_type_count"),
    parameters = listOf("L"),
    returnType = "V",
)

private object DefaultMainTabSelectedPillFingerprint : Fingerprint(
    classFingerprint = DefaultMainTabClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        literal(0x42900000L),
        literal(0x010100a1L),
        methodCall(
            definingClass = "Landroid/graphics/drawable/StateListDrawable;",
            name = "addState",
        ),
    ),
)

private object ReelsOverlayComponentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    strings = listOf(
        "clips_info_overlay_component",
        "trans_key_scrubber",
        "clips_ufi_component",
    ),
    filters = listOf(
        string("clips_info_overlay_component"),
    ),
)

private object ReelsAttachedScrubberFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    strings = listOf("trans_key_scrubber"),
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = listOf("L", "J"),
            opcode = Opcode.INVOKE_DIRECT,
        ),
        string("trans_key_scrubber"),
    ),
)

private object ReelsAttachedScrubberDimenFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    strings = listOf("trans_key_scrubber"),
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = listOf("J"),
            returnType = "V",
            opcode = Opcode.INVOKE_DIRECT,
        ),
        methodCall(
            parameters = listOf("L", "L", "L", "L", "L", "L", "L", "L", "L"),
            location = MatchAfterWithin(15),
        ),
        string("trans_key_scrubber"),
    ),
)

private object TabItemTouchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    name = "onTouch",
    parameters = listOf(VIEW, "Landroid/view/MotionEvent;"),
    returnType = "Z",
    strings = listOf("TOUCH_DOWN", "finger_released_in_view_bounds"),
)

private object IgGrootPlayerClassFingerprint : Fingerprint(
    strings = listOf("IgGrootPlayer.createTextureViewSurfaceController"),
)

private object IgGrootPlayerShouldUseSurfaceViewFingerprint : Fingerprint(
    classFingerprint = IgGrootPlayerClassFingerprint,
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        methodCall(name = "getEnforceTextureView", returnType = "Z"),
    ),
)

private object SimpleVideoLayoutEnforceTextureViewFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/ui/simplevideolayout/SimpleVideoLayout;",
    name = "getEnforceTextureView",
    parameters = listOf(),
    returnType = "Z",
)

private object MediaFrameLayoutEnforceTextureViewFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/ui/widget/framelayout/MediaFrameLayout;",
    name = "getEnforceTextureView",
    parameters = listOf(),
    returnType = "Z",
)

private object RoundedCornerFrameLayoutEnforceTextureViewFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/ui/widget/roundedcornerlayout/RoundedCornerFrameLayout;",
    name = "getEnforceTextureView",
    parameters = listOf(),
    returnType = "Z",
)

internal fun installReelsBottomDimenHook(
    method: MutableMethod,
    initIndex: Int,
    helperName: String = "adjustReelsOverlayBottomDimen",
) {
    val regs = method.getInstruction(initIndex).registersUsed
    val longReg = when {
        regs.size == 3 && regs[2] == regs[1] + 1 -> regs[1]
        regs.size >= 4 && regs[3] == regs[2] + 1 -> regs[2]
        else -> throw PatchException("Reels style prop constructor expected wide register pair, got $regs")
    }

    method.addInstructionsAtControlFlowLabel(
        initIndex,
        """
        invoke-static/range {v$longReg .. v${longReg + 1}}, $EXTENSION->$helperName(J)J
        move-result-wide v$longReg
        """.trimIndent(),
    )
}

internal fun findPrecedingWideStylePropInit(
    method: MutableMethod,
    beforeIndex: Int,
): Int {
    val start = (beforeIndex - 15).coerceAtLeast(0)
    return (beforeIndex - 1 downTo start).firstOrNull { index ->
        val instr = method.getInstruction(index)
        val ref = instr.getReference<MethodReference>()
        instr.opcode == Opcode.INVOKE_DIRECT &&
            ref?.name == "<init>" &&
            ref.parameterTypes.size == 2 &&
            ref.parameterTypes[1].toString() == "J"
    } ?: throw PatchException("Reels overlay missing preceding bottom padding style prop <init>")
}

internal fun installFloatingContentInsetHook(method: MutableMethod) {
    val valueOfIndex = method.instructions.indexOfFirst { instr ->
        val ref = instr.getReference<MethodReference>()
        instr.opcode == Opcode.INVOKE_STATIC &&
            ref?.definingClass == "Ljava/lang/Integer;" &&
            ref.name == "valueOf" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("I")
    }
    if (valueOfIndex < 0) {
        throw PatchException("Floating tab bar missing Integer.valueOf(I) for content inset")
    }

    val insetRegister = method.getInstruction(valueOfIndex).registersUsed.firstOrNull()
        ?: throw PatchException("Floating tab bar content inset missing register")
    val activityRegister = parameterRegisterStart(method)

    method.addInstructionsAtControlFlowLabel(
        valueOfIndex,
        """
        move-object/from16 t0, v$activityRegister
        move/from16 t1, v$insetRegister
        invoke-static {t0, t1}, $EXTENSION->adjustFloatingContentInset(${ACTIVITY}I)I
        move-result t0
        move/from16 v$insetRegister, t0
        """.trimIndent(),
    )
}

internal fun installForceFloatingStyleHook(method: MutableMethod) {
    if (method.parameterTypes.size < 3) {
        throw PatchException("MainTabUtil.applyTabBarStyle unexpected parameter count: ${method.parameterTypes.size}")
    }
    val styleType = method.parameterTypes[2].toString()
    val checkTagIndex = method.instructions.indexOfFirst { instr ->
        val ref = instr.getReference<MethodReference>()
        instr.opcode == Opcode.INVOKE_STATIC &&
            ref?.definingClass == method.definingClass &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(VIEW) &&
            ref.returnType == styleType
    }
    if (checkTagIndex < 0) {
        throw PatchException("MainTabUtil.applyTabBarStyle missing tag lookup before switch")
    }

    val floatingField = (0 until checkTagIndex)
        .mapNotNull { idx ->
            val instr = method.getInstruction(idx)
            if (instr.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
            val ref = instr.getReference<FieldReference>() ?: return@mapNotNull null
            if (ref.definingClass == styleType && ref.type == styleType) ref else null
        }
        .getOrNull(1)
        ?: throw PatchException("MainTabUtil.applyTabBarStyle missing FLOATING enum reference")

    val styleRegister = parameterRegisterStart(method) + 2

    method.addInstructionsAtControlFlowLabel(
        checkTagIndex,
        """
        invoke-static {}, $EXTENSION->shouldForceFloatingTabBarStyle()Z
        move-result t0
        if-eqz t0, :piko_keep_style
        sget-object t0, ${floatingField.definingClass}->${floatingField.name}:${floatingField.type}
        move-object/from16 v$styleRegister, t0
        """.trimIndent(),
        ExternalLabel("piko_keep_style", method.getInstruction(checkTagIndex)),
    )
}

internal fun installFloatingTabBarHook(
    method: MutableMethod,
    outlineCallIndex: Int,
) {
    val viewRegister = method.getInstruction(outlineCallIndex).registersUsed.firstOrNull()
        ?: throw PatchException("Floating tab bar outline call missing view register")

    method.addInstructionsAtControlFlowLabel(
        outlineCallIndex + 1,
        """
        move-object/from16 t0, v$viewRegister
        invoke-static {t0}, $EXTENSION->onFloatingTabBarStyled($VIEW)V
        """.trimIndent(),
    )
}

internal fun installStandardTabBarHook(method: MutableMethod) {
    val returnIndex = method.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex < 0) {
        throw PatchException("Standard tab bar method missing return-void")
    }
    val activityRegister = parameterRegisterStart(method) + 1
    val viewRegister = parameterRegisterStart(method) + 2

    method.addInstructionsAtControlFlowLabel(
        returnIndex,
        """
        move-object/from16 t0, v$activityRegister
        move-object/from16 t1, v$viewRegister
        invoke-static {t0, t1}, $EXTENSION->onFloatingTabBarStyled(${ACTIVITY}${VIEW})V
        """.trimIndent(),
    )
}

internal fun installColorUpdateHook(method: MutableMethod) {
    val viewRegister = parameterRegisterStart(method)
    val colorRegister = viewRegister + 1

    method.addInstructions(
        0,
        """
        move-object/from16 t0, v$viewRegister
        move/from16 t1, v$colorRegister
        invoke-static {t0, t1}, $EXTENSION->onTabBarColorUpdated(${VIEW}I)Z
        move-result t0
        if-eqz t0, :piko_continue
        return-void
        """.trimIndent(),
        ExternalLabel("piko_continue", method.getInstruction(0)),
    )
}

internal fun installGradientSuppressionHook(method: MutableMethod) {
    val heightRegister = parameterRegisterStart(method) + 2

    method.addInstructions(
        0,
        """
        invoke-static {}, $EXTENSION->shouldSuppressFloatingGradient()Z
        move-result t0
        if-eqz t0, :piko_continue
        const/4 t0, 0x0
        move/from16 v$heightRegister, t0
        """.trimIndent(),
        ExternalLabel("piko_continue", method.getInstruction(0)),
    )
}

internal fun installSelectedTabPillFilter(
    method: MutableMethod,
    addStateIndex: Int,
) {
    val setBgIndex = (addStateIndex + 1 until method.instructions.size).firstOrNull { index ->
        val instr = method.getInstruction(index)
        val ref = instr.getReference<MethodReference>()
        instr.opcode == Opcode.INVOKE_STATIC &&
            ref?.returnType == "V" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(DRAWABLE, VIEW, "I")
    } ?: throw PatchException("Expected tab pill background setter after StateListDrawable.addState")

    val registers = method.getInstruction(setBgIndex).registersUsed
    if (registers.size < 2) {
        throw PatchException("Tab pill background setter expected at least 2 registers")
    }
    val drawableRegister = registers[0]
    val viewRegister = registers[1]

    method.addInstructionsAtControlFlowLabel(
        setBgIndex,
        """
        move-object/from16 t0, v$viewRegister
        move-object/from16 t1, v$drawableRegister
        invoke-static {t0, t1}, $EXTENSION->filterTabItemBackground($VIEW$DRAWABLE)$DRAWABLE
        move-result-object t0
        move-object/from16 v$drawableRegister, t0
        """.trimIndent(),
    )
}

internal fun installSetNativeTabBarVisibilityBridge(
    bridgeMethod: MutableMethod,
    targetMethod: MutableMethod,
) {
    val actReg = parameterRegisterStart(bridgeMethod)
    val visReg = actReg + 1

    bridgeMethod.addInstructions(
        0,
        """
        invoke-static/range {v$actReg .. v$visReg}, ${targetMethod.definingClass}->${targetMethod.name}(${ACTIVITY}I)V
        return-void
        """.trimIndent(),
    )
}

internal fun installNativeTabBarVisibilityGuard(method: MutableMethod) {
    val actReg = parameterRegisterStart(method)
    val visReg = actReg + 1

    method.addInstructions(
        0,
        """
        move-object/from16 t0, v$actReg
        move/from16 t1, v$visReg
        invoke-static {t0, t1}, $EXTENSION->onNativeTabBarVisibilityRequested(${ACTIVITY}I)I
        move-result t0
        move/from16 v$visReg, t0
        """.trimIndent(),
    )
}

internal fun installSettingsScreenOpenedHook(method: MutableMethod) {
    val thisReg = parameterRegisterStart(method)
    method.addInstructions(
        0,
        "invoke-static/range {v$thisReg .. v$thisReg}, $EXTENSION->onSettingsScreenOpened($OBJECT)V",
    )
}

internal fun installSettingsScreenDestroyedHook(method: MutableMethod) {
    val thisReg = parameterRegisterStart(method)
    method.addInstructions(
        0,
        "invoke-static/range {v$thisReg .. v$thisReg}, $EXTENSION->onSettingsScreenDestroyed($OBJECT)V",
    )
}

internal fun installTabHostResumedHook(method: MutableMethod) {
    val thisReg = parameterRegisterStart(method)
    method.addInstructions(
        0,
        "invoke-static/range {v$thisReg .. v$thisReg}, $EXTENSION->onTabHostResumed($OBJECT)V",
    )
}

internal fun installFragmentLifecycleHook(method: MutableMethod, hookName: String) {
    val thisReg = parameterRegisterStart(method)
    method.addInstructions(
        0,
        "invoke-static/range {v$thisReg .. v$thisReg}, $EXTENSION->$hookName($OBJECT)V",
    )
}

internal fun installTabItemTouchHook(method: MutableMethod) {
    val viewReg = parameterRegisterStart(method) + 1
    val eventReg = viewReg + 1
    method.addInstructions(
        0,
        """
        move-object/from16 t0, v$viewReg
        move-object/from16 t1, v$eventReg
        invoke-static {t0, t1}, $EXTENSION->onTabChildTouch(${VIEW}Landroid/view/MotionEvent;)Z
        move-result t0
        if-eqz t0, :piko_continue
        const/4 t0, 0x1
        return t0
        """.trimIndent(),
        ExternalLabel("piko_continue", method.getInstruction(0)),
    )
}

internal fun installForceTextureViewHook(method: MutableMethod, returnWhenEnforced: Boolean) {
    val retVal = if (returnWhenEnforced) "0x1" else "0x0"
    method.addInstructions(
        0,
        """
        invoke-static {}, $EXTENSION->shouldEnforceTextureView()Z
        move-result t0
        if-eqz t0, :piko_continue
        const/4 t0, $retVal
        return t0
        """.trimIndent(),
        ExternalLabel("piko_continue", method.getInstruction(0)),
    )
}

@Suppress("unused")
val liquidGlassNavigationDockPatch =
    patch(
        name = "Liquid glass navigation dock",
        description = "Replaces Instagram's bottom navigation bar across all tabs with translucent liquid glass and an animated selection droplet",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(settingsPatch)

        execute {
            ApplyFloatingTabBarStyleFingerprint.let {
                installFloatingTabBarHook(it.method, it.instructionMatches.last().index)
                installFloatingContentInsetHook(it.method)
            }
            installForceFloatingStyleHook(ApplyTabBarStyleFingerprint.method)
            ApplyStandardTabBarStyleFingerprint.matchOrNull()?.let {
                installStandardTabBarHook(it.method)
            }
            installColorUpdateHook(UpdateTabBarBackgroundColorFingerprint.method)
            installGradientSuppressionHook(UpdateFloatingGradientFingerprint.method)
            DefaultMainTabSelectedPillFingerprint.matchOrNull()?.let {
                installSelectedTabPillFilter(it.method, it.instructionMatches.last().index)
            }
            ReelsOverlayComponentFingerprint.matchOrNull()?.let {
                val initIndex = findPrecedingWideStylePropInit(it.method, it.instructionMatches.last().index)
                installReelsBottomDimenHook(it.method, initIndex)
            }
            (ReelsAttachedScrubberFingerprint.matchOrNull()?.let { it to it.instructionMatches.first().index }
                ?: ReelsAttachedScrubberDimenFingerprint.matchOrNull()?.let { it to it.instructionMatches.first().index })
                ?.let { (match, initIndex) ->
                    installReelsBottomDimenHook(
                        match.method,
                        initIndex,
                        "adjustReelsScrubberBottomDimen",
                    )
                }
            SetTabBarVisibilityFingerprint.matchOrNull()?.let { target ->
                installSetNativeTabBarVisibilityBridge(
                    SetNativeTabBarVisibilityBridgeFingerprint.method,
                    target.method,
                )
                installNativeTabBarVisibilityGuard(target.method)
            }
            if (SettingsScreenFragmentFingerprint.matchOrNull() != null) {
                SettingsScreenOnViewCreatedFingerprint.matchOrNull()?.let {
                    installSettingsScreenOpenedHook(it.method)
                }
                SettingsScreenOnResumeFingerprint.matchOrNull()?.let {
                    installSettingsScreenOpenedHook(it.method)
                }
            }
            IgFragmentOnDestroyFingerprint.matchOrNull()?.let {
                installSettingsScreenDestroyedHook(it.method)
            }
            IgTabHostFragmentOnResumeFingerprint.matchOrNull()?.let {
                installTabHostResumedHook(it.method)
            }
            FragmentPerformCreateFingerprint.matchOrNull()?.let {
                installFragmentLifecycleHook(it.method, "onFragmentCreated")
            }
            FragmentPerformViewCreatedFingerprint.matchOrNull()?.let {
                installFragmentLifecycleHook(it.method, "onFragmentViewCreated")
            }
            FragmentPerformStartFingerprint.matchOrNull()?.let {
                installFragmentLifecycleHook(it.method, "onFragmentStarted")
            }
            FragmentPerformResumeFingerprint.matchOrNull()?.let {
                installFragmentLifecycleHook(it.method, "onFragmentResumed")
            }
            FragmentPerformStopFingerprint.matchOrNull()?.let {
                installFragmentLifecycleHook(it.method, "onFragmentStopped")
            }
            FragmentPerformDestroyViewFingerprint.matchOrNull()?.let {
                installFragmentLifecycleHook(it.method, "onFragmentViewDestroyed")
            }
            FragmentPerformDestroyFingerprint.matchOrNull()?.let {
                installFragmentLifecycleHook(it.method, "onFragmentDestroyed")
            }
            TabItemTouchFingerprint.matchOrNull()?.let {
                installTabItemTouchHook(it.method)
            }
            IgGrootPlayerShouldUseSurfaceViewFingerprint.matchOrNull()?.let {
                // IgGrootPlayer.shouldUseSurfaceView(): return false to force TextureView
                installForceTextureViewHook(it.method, returnWhenEnforced = false)
            }
            SimpleVideoLayoutEnforceTextureViewFingerprint.matchOrNull()?.let {
                installForceTextureViewHook(it.method, returnWhenEnforced = true)
            }
            MediaFrameLayoutEnforceTextureViewFingerprint.matchOrNull()?.let {
                installForceTextureViewHook(it.method, returnWhenEnforced = true)
            }
            RoundedCornerFrameLayoutEnforceTextureViewFingerprint.matchOrNull()?.let {
                installForceTextureViewHook(it.method, returnWhenEnforced = true)
            }
            installVideoScrubberGlowDotHook()
            enableSettings("liquidGlassDock")
        }
    }
