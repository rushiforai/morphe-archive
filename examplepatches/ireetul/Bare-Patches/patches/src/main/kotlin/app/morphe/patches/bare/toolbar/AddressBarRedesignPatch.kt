package app.morphe.patches.bare.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x

// -----------------------------------------------------------------------------
// Tunable visual constants
// -----------------------------------------------------------------------------
private const val RESTING_INSET_DP = 26f        // Side inset shortening the resting pill (dp).
private const val PILL_ELEVATION_DP = 6f        // Floating shadow elevation (dp).
private const val PILL_CORNER_RADIUS_DP = 1000f // Clamped to height/2 for true circular ends.
private const val STROKE_WIDTH_DP = 1f          // Pill border thickness (dp).
private const val OUTER_PILL_PADDING_DP = 14f   // Target inner left/right clearance from pill edges (dp).

// 80% opaque / 20% transparent frosted fill (ARGB 0xCC000000 as signed 32-bit hex).
private const val DARK_PILL_ALPHA_MASK = "-0x34000000"
private const val LIGHT_PILL_ALPHA_MASK = "-0x34000000"
private const val DARK_STROKE_COLOR = "0x2effffff"  // ~18% white 1dp border.
private const val LIGHT_STROKE_COLOR = "0x1f000000" // ~12% black 1dp border.

// -----------------------------------------------------------------------------
// Unobfuscated Chromium / Android class descriptors
// -----------------------------------------------------------------------------
private const val TOOLBAR_HAIRLINE_VIEW =
    "Lorg/chromium/chrome/browser/toolbar/ToolbarHairlineView;"
private const val TOOLBAR_CONTROL_CONTAINER =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarControlContainer;"
private const val TOOLBAR_COORDINATOR_LAYOUT =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarControlContainer\$ToolbarViewResourceCoordinatorLayout;"
private const val TOOLBAR_PHONE =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarPhone;"
private const val STATUS_ICON_VIEW =
    "Lorg/chromium/chrome/browser/omnibox/status/StatusIconView;"
private const val STATUS_VIEW =
    "Lorg/chromium/chrome/browser/omnibox/status/StatusView;"
private const val URL_BAR =
    "Lorg/chromium/chrome/browser/omnibox/UrlBarApi26;"
private const val LOCATION_BAR_MODEL =
    "Lorg/chromium/chrome/browser/toolbar/LocationBarModel;"
private const val TAB_INTERFACE =
    "Lorg/chromium/chrome/browser/tab/Tab;"
private const val GURL_TYPE =
    "Lorg/chromium/url/GURL;"

private const val DRAW_LOCATION_BAR_ANCHOR = "ToolbarPhone.drawLocationBar"
private const val GET_URL_BAR_DATA_ANCHOR = "LocationBarModel.getUrlBarData"

// -----------------------------------------------------------------------------
// Synthesized helper names
// -----------------------------------------------------------------------------
private const val HIDE_HAIRLINE_METHOD = "morpheHideHairline"
private const val DISABLE_VIEWGROUP_CLIP_METHOD = "morpheDisableViewGroupClipping"
private const val DISABLE_CONTAINER_CLIP_METHOD = "morpheDisableContainerClipping"
private const val GET_RESTING_INSET_METHOD = "morpheGetRestingInset"
private const val CONFIGURE_FLOATING_METHOD = "morpheConfigureFloatingToolbar"
private const val APPLY_FROSTED_PILL_METHOD = "morpheApplyFrostedPill"
private const val APPLY_CORNER_RADIUS_METHOD = "morpheApplyCornerRadius"
private const val APPLY_CORNER_RADII_METHOD = "morpheApplyCornerRadii"
private const val FORCE_HIDE_STATUS_ICON_METHOD = "morpheForceHideStatusIcon"
private const val HIDE_STATUS_VIEW_METHOD = "morpheHideStatusView"
private const val SYNC_URL_BAR_PADDING_METHOD = "morpheSyncUrlBarPadding"
private const val CLAMP_URL_BAR_SCROLL_METHOD = "morpheClampUrlBarScroll"
private const val CENTER_URL_BAR_CANVAS_METHOD = "morpheCenterUrlBarCanvas"
private const val ON_URL_BAR_FOCUS_METHOD = "morpheOnUrlBarFocusChanged"
private const val ORIG_GET_URL_BAR_DATA_METHOD = "morpheOrigGetUrlBarData"
private const val APPLY_PAGE_TITLE_METHOD = "morpheApplyPageTitle"
private const val NOTIFY_URL_ON_TITLE_METHOD = "morpheNotifyUrlOnTitleChanged"

// -----------------------------------------------------------------------------
// Small bytecode helpers
// -----------------------------------------------------------------------------
private fun Float.toSmaliHex(): String {
    val bits = java.lang.Float.floatToRawIntBits(this)
    return if (bits < 0) {
        "-0x" + (-bits.toLong()).toString(16)
    } else {
        "0x" + bits.toString(16)
    }
}

private fun FieldReference.toSmali() = "$definingClass->$name:$type"

private fun MethodReference.toSmali() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Instruction.invokeArgRegister(argIndex: Int): Int = when (this) {
    is FiveRegisterInstruction -> when (argIndex) {
        0 -> registerC
        1 -> registerD
        2 -> registerE
        3 -> registerF
        4 -> registerG
        else -> throw IllegalArgumentException("Unsupported argIndex=$argIndex")
    }
    is RegisterRangeInstruction -> startRegister + argIndex
    else -> throw PatchException("Unexpected invoke instruction format: $opcode")
}

private fun MutableMethod.thisParamRegister(): Int {
    val impl = implementation ?: throw PatchException("$definingClass->$name has no implementation.")
    val paramWords = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    return impl.registerCount - paramWords - 1
}

private fun invokeStatic1(reg: Int, methodSmali: String): String =
    if (reg <= 15) {
        "invoke-static { v$reg }, $methodSmali"
    } else {
        "invoke-static/range { v$reg .. v$reg }, $methodSmali"
    }

private fun invokeStatic2(reg1: Int, reg2: Int, methodSmali: String): String? = when {
    reg1 <= 15 && reg2 <= 15 -> "invoke-static { v$reg1, v$reg2 }, $methodSmali"
    reg2 == reg1 + 1 -> "invoke-static/range { v$reg1 .. v$reg2 }, $methodSmali"
    else -> null
}

private fun invokeDirect1(reg: Int, methodSmali: String): String =
    if (reg <= 15) {
        "invoke-direct { v$reg }, $methodSmali"
    } else {
        "invoke-direct/range { v$reg .. v$reg }, $methodSmali"
    }

private fun hookPostSuperConstructors(
    targetClass: MutableClass,
    helperSmali: String,
    required: Boolean,
) {
    val superType = targetClass.superclass
        ?: throw PatchException("${targetClass.type} has no superclass.")
    var hookedCount = 0

    for (ctor in targetClass.methods) {
        if (ctor.name != "<init>") continue
        val insns = ctor.implementation?.instructions ?: continue
        val thisReg = ctor.thisParamRegister()

        val superInitIdx = insns.indexOfFirst { insn ->
            if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) {
                return@indexOfFirst false
            }
            val ref = (insn as ReferenceInstruction).reference as MethodReference
            ref.name == "<init>" &&
                ref.definingClass == superType &&
                insn.invokeArgRegister(0) == thisReg
        }
        if (superInitIdx < 0) continue

        ctor.addInstructions(superInitIdx + 1, invokeStatic1(thisReg, helperSmali))
        hookedCount++
    }

    if (required && hookedCount == 0) {
        throw PatchException("No super.<init> constructor hook point found in ${targetClass.type}.")
    }
}

@Suppress("unused")
val addressBarRedesignPatch = bytecodePatch(
    name = "Redesign address bar",
    description = "Styles the address bar as a shorter, circular frosted pill with border, hides the website icon, displays the page title instead of the URL, and centers the text.",
) {
    compatibleWith(
        Compatibility(
            name = "Bare Browser",
            packageName = "org.barebrowser",
        ),
    )

    execute {
        val restingInsetHex = RESTING_INSET_DP.toSmaliHex()
        val pillElevationHex = PILL_ELEVATION_DP.toSmaliHex()
        val pillCornerRadiusHex = PILL_CORNER_RADIUS_DP.toSmaliHex()
        val strokeWidthHex = STROKE_WIDTH_DP.toSmaliHex()
        val outerPaddingHex = OUTER_PILL_PADDING_DP.toSmaliHex()

        // =====================================================================
        // MODULE 1: Floating pill geometry, shorter width, hairline & unclipping
        // =====================================================================

        // 1a. ToolbarHairlineView: hide divider via setAlpha(0f).
        val hairlineClass = mutableClassDefBy(TOOLBAR_HAIRLINE_VIEW)
        val hideHairlineHelper = MutableMethod(
            ImmutableMethod(
                TOOLBAR_HAIRLINE_VIEW,
                HIDE_HAIRLINE_METHOD,
                listOf(ImmutableMethodParameter("Landroid/view/View;", null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    2,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        hideHairlineHelper.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual { p0, v0 }, Landroid/view/View;->setAlpha(F)V
            """.trimIndent(),
        )
        hairlineClass.methods.add(hideHairlineHelper)

        hookPostSuperConstructors(
            targetClass = hairlineClass,
            helperSmali = "$TOOLBAR_HAIRLINE_VIEW->$HIDE_HAIRLINE_METHOD(Landroid/view/View;)V",
            required = true,
        )

        // 1b. Unclip ToolbarControlContainer & ToolbarViewResourceCoordinatorLayout
        //     (append-only so swipeHideAddressBarPatch stacks cleanly in any order).
        for (viewGroupType in listOf(TOOLBAR_CONTROL_CONTAINER, TOOLBAR_COORDINATOR_LAYOUT)) {
            val vgClass = runCatching { mutableClassDefBy(viewGroupType) }.getOrNull() ?: continue
            val unclipHelper = MutableMethod(
                ImmutableMethod(
                    viewGroupType,
                    DISABLE_VIEWGROUP_CLIP_METHOD,
                    listOf(ImmutableMethodParameter("Landroid/view/ViewGroup;", null, null)),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        2,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        null,
                        null,
                    ),
                ),
            )
            unclipHelper.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->setClipChildren(Z)V
                    invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->setClipToPadding(Z)V
                """.trimIndent(),
            )
            vgClass.methods.add(unclipHelper)

            hookPostSuperConstructors(
                targetClass = vgClass,
                helperSmali = "$viewGroupType->$DISABLE_VIEWGROUP_CLIP_METHOD(Landroid/view/ViewGroup;)V",
                required = (viewGroupType == TOOLBAR_CONTROL_CONTAINER),
            )
        }

        val containerClass = mutableClassDefBy(TOOLBAR_CONTROL_CONTAINER)
        val containerSuper = containerClass.superclass
            ?: throw PatchException("$TOOLBAR_CONTROL_CONTAINER has no superclass.")
        val coordinatorField = containerClass.fields.firstOrNull {
            it.type == TOOLBAR_COORDINATOR_LAYOUT
        }

        val coordClipBlock = if (coordinatorField != null) {
            """
                iget-object v1, p0, ${coordinatorField.toSmali()}
                if-eqz v1, :skip_coord
                invoke-virtual { v1, v0 }, Landroid/view/ViewGroup;->setClipChildren(Z)V
                invoke-virtual { v1, v0 }, Landroid/view/ViewGroup;->setClipToPadding(Z)V
                :skip_coord
            """.trimIndent()
        } else {
            ""
        }

        val containerClipHelper = MutableMethod(
            ImmutableMethod(
                TOOLBAR_CONTROL_CONTAINER,
                DISABLE_CONTAINER_CLIP_METHOD,
                listOf(ImmutableMethodParameter(TOOLBAR_CONTROL_CONTAINER, null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    4,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        containerClipHelper.addInstructionsWithLabels(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->setClipChildren(Z)V
                invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->setClipToPadding(Z)V
                $coordClipBlock
                invoke-virtual { p0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                move-result-object v1
                instance-of v2, v1, Landroid/view/ViewGroup;
                if-eqz v2, :skip_parent
                check-cast v1, Landroid/view/ViewGroup;
                invoke-virtual { v1, v0 }, Landroid/view/ViewGroup;->setClipChildren(Z)V
                invoke-virtual { v1, v0 }, Landroid/view/ViewGroup;->setClipToPadding(Z)V
                :skip_parent
                nop
            """.trimIndent(),
        )
        containerClass.methods.add(containerClipHelper)

        val containerHelperSmali =
            "$TOOLBAR_CONTROL_CONTAINER->$DISABLE_CONTAINER_CLIP_METHOD($TOOLBAR_CONTROL_CONTAINER)V"
        val containerOnFinishInflate = containerClass.methods.firstOrNull {
            it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        if (containerOnFinishInflate != null) {
            val insns = containerOnFinishInflate.implementation?.instructions
                ?: throw PatchException("$TOOLBAR_CONTROL_CONTAINER.onFinishInflate has no implementation.")

            val coordIputIdx = if (coordinatorField != null) {
                insns.indexOfFirst { insn ->
                    insn.opcode == Opcode.IPUT_OBJECT &&
                        (insn as ReferenceInstruction).reference == coordinatorField
                }
            } else {
                -1
            }

            if (coordIputIdx >= 0) {
                val thisReg = (insns[coordIputIdx] as TwoRegisterInstruction).registerB
                containerOnFinishInflate.addInstructions(
                    coordIputIdx + 1,
                    invokeStatic1(thisReg, containerHelperSmali),
                )
            } else {
                val superInflateIdx = insns.indexOfFirst { insn ->
                    (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let {
                            it.name == "onFinishInflate" && it.parameterTypes.isEmpty()
                        }
                }
                if (superInflateIdx >= 0) {
                    val thisReg = insns[superInflateIdx].invokeArgRegister(0)
                    containerOnFinishInflate.addInstructions(
                        superInflateIdx + 1,
                        invokeStatic1(thisReg, containerHelperSmali),
                    )
                } else {
                    val thisReg = containerOnFinishInflate.thisParamRegister()
                    containerOnFinishInflate.addInstructions(
                        0,
                        invokeStatic1(thisReg, containerHelperSmali),
                    )
                }
            }
        } else {
            val synthesizedOnFinishInflate = MutableMethod(
                ImmutableMethod(
                    TOOLBAR_CONTROL_CONTAINER,
                    "onFinishInflate",
                    emptyList(),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        1,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        null,
                        null,
                    ),
                ),
            )
            synthesizedOnFinishInflate.addInstructions(
                0,
                """
                    invoke-super { p0 }, $containerSuper->onFinishInflate()V
                    invoke-static { p0 }, $containerHelperSmali
                """.trimIndent(),
            )
            containerClass.methods.add(synthesizedOnFinishInflate)
        }

        // 1c. ToolbarPhone: dynamically resolve pill Drawable (u0) and resting inset (H0:I).
        val toolbarPhoneClass = mutableClassDefBy(TOOLBAR_PHONE)

        val drawLocationBarMethod = toolbarPhoneClass.methods.firstOrNull { method ->
            method.parameterTypes == listOf("Landroid/graphics/Canvas;", "J") &&
                method.returnType == "Z" &&
                method.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((insn as ReferenceInstruction).reference as? StringReference)?.string == DRAW_LOCATION_BAR_ANCHOR
                } == true
        } ?: throw PatchException("Method anchored by \"$DRAW_LOCATION_BAR_ANCHOR\" not found in $TOOLBAR_PHONE.")

        val drawLocInsns = drawLocationBarMethod.implementation?.instructions
            ?: throw PatchException("drawLocationBar method has no implementation.")

        val pillDrawableField = drawLocInsns.asSequence()
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .filter { it.definingClass == TOOLBAR_PHONE && !it.type.startsWith("Landroid/") }
            .distinctBy { it.name }
            .firstOrNull { fieldRef ->
                val cls = runCatching { classDefBy(fieldRef.type) }.getOrNull() ?: return@firstOrNull false
                cls.superclass == "Landroid/graphics/drawable/Drawable;" &&
                    cls.fields.any { it.type == "Landroid/graphics/drawable/GradientDrawable;" }
            } ?: throw PatchException("Pill Drawable field not found in drawLocationBar.")

        val toolbarInit = toolbarPhoneClass.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes == listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
        } ?: throw PatchException("<init>(Context, AttributeSet) not found in $TOOLBAR_PHONE.")

        val toolbarInitInsns = toolbarInit.implementation?.instructions
            ?: throw PatchException("$TOOLBAR_PHONE.<init> has no implementation.")

        val initIntFields = toolbarInitInsns.asSequence()
            .filter { it.opcode == Opcode.IPUT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .filter { it.definingClass == TOOLBAR_PHONE && it.type == "I" }
            .toSet()

        val marginMethodRefs = drawLocInsns.asSequence()
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .filter {
                it.definingClass == TOOLBAR_PHONE &&
                    it.parameterTypes == listOf("I") &&
                    it.returnType == "I"
            }
            .distinctBy { it.name }
            .toList()

        val restingInsetField = marginMethodRefs.firstNotNullOfOrNull { ref ->
            val method = toolbarPhoneClass.methods.firstOrNull {
                it.name == ref.name && it.parameterTypes == ref.parameterTypes && it.returnType == ref.returnType
            } ?: return@firstNotNullOfOrNull null
            val intGets = method.implementation?.instructions.orEmpty().asSequence()
                .filter { it.opcode == Opcode.IGET }
                .map { (it as ReferenceInstruction).reference as FieldReference }
                .filter { it.definingClass == TOOLBAR_PHONE && it.type == "I" && it in initIntFields }
                .distinctBy { it.name }
                .toList()
            intGets.singleOrNull()
        } ?: throw PatchException("Resting side-inset field could not be resolved in $TOOLBAR_PHONE.")

        // 1d. ToolbarPhone.<init>: shorten resting bar width via 26dp side inset.
        val getRestingInsetHelper = MutableMethod(
            ImmutableMethod(
                TOOLBAR_PHONE,
                GET_RESTING_INSET_METHOD,
                listOf(ImmutableMethodParameter("Landroid/view/View;", null, null)),
                "I",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    3,
                    listOf(ImmutableInstruction11x(Opcode.RETURN, 0)),
                    null,
                    null,
                ),
            ),
        )
        getRestingInsetHelper.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v0
                invoke-virtual { v0 }, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v0
                iget v0, v0, Landroid/util/DisplayMetrics;->density:F
                const v1, $restingInsetHex
                mul-float/2addr v0, v1
                invoke-static { v0 }, Ljava/lang/Math;->round(F)I
                move-result v0
            """.trimIndent(),
        )
        toolbarPhoneClass.methods.add(getRestingInsetHelper)

        val insetIputIndices = toolbarInitInsns.indices.filter { idx ->
            val insn = toolbarInitInsns[idx]
            insn.opcode == Opcode.IPUT && (insn as ReferenceInstruction).reference == restingInsetField
        }
        if (insetIputIndices.isEmpty()) {
            throw PatchException("No iput to ${restingInsetField.toSmali()} found in $TOOLBAR_PHONE.<init>.")
        }
        for (idx in insetIputIndices.asReversed()) {
            val iput = toolbarInitInsns[idx] as TwoRegisterInstruction
            val valReg = iput.registerA
            val thisReg = iput.registerB
            toolbarInit.addInstructions(
                idx + 1,
                """
                    ${invokeStatic1(thisReg, "$TOOLBAR_PHONE->$GET_RESTING_INSET_METHOD(Landroid/view/View;)I")}
                    move-result v$valReg
                    iput v$valReg, v$thisReg, ${restingInsetField.toSmali()}
                """.trimIndent(),
            )
        }

        // 1e. ToolbarPhone.onFinishInflate: unclip ToolbarPhone & elevate pill view (v0).
        //     (Leaves t0 backdrop and dispatchDraw untouched for removeBottomBlockPatch.)
        val onFinishInflate = toolbarPhoneClass.methods.firstOrNull {
            it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("onFinishInflate()V not found in $TOOLBAR_PHONE.")

        val inflateInsns = onFinishInflate.implementation?.instructions
            ?: throw PatchException("$TOOLBAR_PHONE.onFinishInflate has no implementation.")

        val v0IputIdx = inflateInsns.indices.lastOrNull { idx ->
            val insn = inflateInsns[idx]
            if (insn.opcode != Opcode.IPUT_OBJECT) return@lastOrNull false
            val fieldRef = (insn as ReferenceInstruction).reference as FieldReference
            if (fieldRef.definingClass != TOOLBAR_PHONE || fieldRef.type != "Landroid/view/View;") {
                return@lastOrNull false
            }
            val hasFindViewById = (maxOf(0, idx - 3) until idx).any { prevIdx ->
                val prev = inflateInsns[prevIdx]
                if (prev.opcode != Opcode.INVOKE_VIRTUAL) return@any false
                val ref = (prev as ReferenceInstruction).reference as MethodReference
                ref.name == "findViewById" && ref.parameterTypes == listOf("I")
            }
            if (!hasFindViewById) return@lastOrNull false

            var sawFlagCheck = false
            var sawGet = false
            for (nextIdx in (idx + 1)..minOf(inflateInsns.lastIndex, idx + 10)) {
                val next = inflateInsns[nextIdx]
                if (!sawFlagCheck && next.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = (next as ReferenceInstruction).reference as MethodReference
                    if (ref.parameterTypes.isEmpty() && ref.returnType == "Z") {
                        sawFlagCheck = true
                    }
                } else if (sawFlagCheck && !sawGet && next.opcode == Opcode.IGET_OBJECT &&
                    (next as ReferenceInstruction).reference == fieldRef
                ) {
                    sawGet = true
                } else if (sawGet && next.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = (next as ReferenceInstruction).reference as MethodReference
                    if (ref.name == "setVisibility" && ref.parameterTypes == listOf("I")) {
                        return@lastOrNull true
                    }
                }
            }
            false
        }

        val v0Field = v0IputIdx?.let {
            (inflateInsns[it] as ReferenceInstruction).reference as FieldReference
        }

        val elevationBlock = if (v0Field != null) {
            """
                iget-object v0, p0, ${v0Field.toSmali()}
                if-eqz v0, :skip_elevation
                invoke-virtual { p0 }, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v1
                invoke-virtual { v1 }, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v1
                iget v1, v1, Landroid/util/DisplayMetrics;->density:F
                const v2, $pillElevationHex
                mul-float/2addr v1, v2
                invoke-virtual { v0, v1 }, Landroid/view/View;->setElevation(F)V
                :skip_elevation
            """.trimIndent()
        } else {
            ""
        }

        val configureFloatingHelper = MutableMethod(
            ImmutableMethod(
                TOOLBAR_PHONE,
                CONFIGURE_FLOATING_METHOD,
                listOf(ImmutableMethodParameter(TOOLBAR_PHONE, null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    4,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        configureFloatingHelper.addInstructionsWithLabels(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->setClipChildren(Z)V
                invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->setClipToPadding(Z)V
                $elevationBlock
                nop
            """.trimIndent(),
        )
        toolbarPhoneClass.methods.add(configureFloatingHelper)

        val configureSmali = "$TOOLBAR_PHONE->$CONFIGURE_FLOATING_METHOD($TOOLBAR_PHONE)V"
        if (v0IputIdx != null) {
            val v0ThisReg = (inflateInsns[v0IputIdx] as TwoRegisterInstruction).registerB
            onFinishInflate.addInstructions(v0IputIdx + 1, invokeStatic1(v0ThisReg, configureSmali))
        } else {
            val superIdx = inflateInsns.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                    ((insn as ReferenceInstruction).reference as MethodReference).name == "onFinishInflate"
            }
            if (superIdx >= 0) {
                val thisReg = inflateInsns[superIdx].invokeArgRegister(0)
                onFinishInflate.addInstructions(superIdx + 1, invokeStatic1(thisReg, configureSmali))
            } else {
                val thisReg = onFinishInflate.thisParamRegister()
                onFinishInflate.addInstructions(0, invokeStatic1(thisReg, configureSmali))
            }
        }

        // =====================================================================
        // MODULE 2: Frosted transparency (80% opaque), 1dp border & circular pill
        // =====================================================================
        val pillClass = mutableClassDefBy(pillDrawableField.type)
        val gradField = pillClass.fields.singleOrNull {
            it.type == "Landroid/graphics/drawable/GradientDrawable;"
        } ?: throw PatchException("Expected unique GradientDrawable field in ${pillClass.type}.")

        var setColorMethod: MutableMethod? = null
        var setColorIdx = -1
        for (method in pillClass.methods) {
            if (method.parameterTypes != listOf("I") || method.returnType != "V") continue
            val insns = method.implementation?.instructions ?: continue
            val idx = insns.indexOfFirst { insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                    return@indexOfFirst false
                }
                val ref = (insn as ReferenceInstruction).reference as MethodReference
                ref.definingClass == "Landroid/graphics/drawable/GradientDrawable;" &&
                    ref.name == "setColor" &&
                    ref.parameterTypes == listOf("I")
            }
            if (idx >= 0) {
                setColorMethod = method
                setColorIdx = idx
                break
            }
        }
        val colorMethod = setColorMethod
            ?: throw PatchException("GradientDrawable.setColor(I)V caller not found in ${pillClass.type}.")
        val colorInsns = colorMethod.implementation?.instructions
            ?: throw PatchException("${pillClass.type}.${colorMethod.name} has no implementation.")

        val darkFlagField = (setColorIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
            val insn = colorInsns[idx]
            if (insn.opcode != Opcode.IPUT_BOOLEAN) return@firstNotNullOfOrNull null
            val ref = (insn as ReferenceInstruction).reference as FieldReference
            if (ref.definingClass == pillClass.type) ref else null
        } ?: throw PatchException("Dark-pill boolean flag not found in ${pillClass.type}.${colorMethod.name}.")

        val gradGetIdx = (setColorIdx - 1 downTo maxOf(0, setColorIdx - 4)).firstOrNull { idx ->
            val insn = colorInsns[idx]
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as ReferenceInstruction).reference == gradField
        } ?: throw PatchException("iget-object on ${gradField.toSmali()} not found before setColor.")

        val pillThisReg = (colorInsns[gradGetIdx] as TwoRegisterInstruction).registerB
        val colorArgReg = colorInsns[setColorIdx].invokeArgRegister(1)
        val applyFrostedCall = invokeStatic2(
            pillThisReg,
            colorArgReg,
            "${pillClass.type}->$APPLY_FROSTED_PILL_METHOD(${pillClass.type}I)V",
        ) ?: throw PatchException(
            "Unexpected high registers (this=v$pillThisReg, color=v$colorArgReg) in ${pillClass.type}.${colorMethod.name}.",
        )

        val densityField = pillClass.methods.asSequence()
            .filter { it.name == "<init>" }
            .firstNotNullOfOrNull { initMethod ->
                val insns = initMethod.implementation?.instructions ?: return@firstNotNullOfOrNull null
                val dmDensityIdx = insns.indexOfFirst { insn ->
                    if (insn.opcode != Opcode.IGET) return@indexOfFirst false
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    ref.definingClass == "Landroid/util/DisplayMetrics;" && ref.name == "density"
                }
                if (dmDensityIdx < 0) return@firstNotNullOfOrNull null
                ((dmDensityIdx + 1)..minOf(insns.lastIndex, dmDensityIdx + 6)).firstNotNullOfOrNull { idx ->
                    val insn = insns[idx]
                    if (insn.opcode != Opcode.IPUT) return@firstNotNullOfOrNull null
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    if (ref.definingClass == pillClass.type && ref.type == "F") ref else null
                }
            }

        val loadDensitySmali = if (densityField != null) {
            "iget v1, p0, ${densityField.toSmali()}"
        } else {
            """
                invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;
                move-result-object v1
                invoke-virtual { v1 }, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v1
                iget v1, v1, Landroid/util/DisplayMetrics;->density:F
            """.trimIndent()
        }

        // Snapshot existing pill methods before adding synthesized helpers so corner hooks
        // only rewrite original Chromium calls.
        val existingPillMethods = pillClass.methods.toList()

        val frostedPillHelper = MutableMethod(
            ImmutableMethod(
                pillClass.type,
                APPLY_FROSTED_PILL_METHOD,
                listOf(
                    ImmutableMethodParameter(pillClass.type, null, null),
                    ImmutableMethodParameter("I", null, null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    6,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        frostedPillHelper.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, ${gradField.toSmali()}
                if-eqz v0, :done
                ushr-int/lit8 v1, p1, 0x18
                if-nez v1, :apply_frosted
                invoke-virtual { v0, p1 }, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
                const/4 v1, 0x0
                invoke-virtual { v0, v1, v1 }, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V
                return-void
                :apply_frosted
                const v1, 0x00ffffff
                and-int/2addr v1, p1
                iget-boolean v2, p0, ${darkFlagField.toSmali()}
                if-eqz v2, :light_mode
                const v2, $DARK_PILL_ALPHA_MASK
                or-int/2addr v1, v2
                const v2, $DARK_STROKE_COLOR
                goto :apply_style
                :light_mode
                const v2, $LIGHT_PILL_ALPHA_MASK
                or-int/2addr v1, v2
                const v2, $LIGHT_STROKE_COLOR
                :apply_style
                invoke-virtual { v0, v1 }, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
                $loadDensitySmali
                const v3, $strokeWidthHex
                mul-float/2addr v1, v3
                invoke-static { v1 }, Ljava/lang/Math;->round(F)I
                move-result v1
                const/4 v3, 0x1
                invoke-static { v3, v1 }, Ljava/lang/Math;->max(II)I
                move-result v1
                invoke-virtual { v0, v1, v2 }, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V
                const v1, $pillCornerRadiusHex
                invoke-virtual { v0, v1 }, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V
                :done
                nop
            """.trimIndent(),
        )
        pillClass.methods.add(frostedPillHelper)
        colorMethod.replaceInstruction(setColorIdx, applyFrostedCall)

        // Keep corners circular even if Chromium calls setCornerRadius(F) or setCornerRadii([F)
        // during bounds or focus transitions (preserves 0f if Chromium intentionally squares it).
        val cornerRadiusHelper = MutableMethod(
            ImmutableMethod(
                pillClass.type,
                APPLY_CORNER_RADIUS_METHOD,
                listOf(
                    ImmutableMethodParameter("Landroid/graphics/drawable/GradientDrawable;", null, null),
                    ImmutableMethodParameter("F", null, null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    4,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        cornerRadiusHelper.addInstructionsWithLabels(
            0,
            """
                if-eqz p0, :done
                const/4 v0, 0x0
                cmpl-float v1, p1, v0
                if-lez v1, :do_set
                const p1, $pillCornerRadiusHex
                :do_set
                invoke-virtual { p0, p1 }, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V
                :done
                nop
            """.trimIndent(),
        )

        val cornerRadiiHelper = MutableMethod(
            ImmutableMethod(
                pillClass.type,
                APPLY_CORNER_RADII_METHOD,
                listOf(
                    ImmutableMethodParameter("Landroid/graphics/drawable/GradientDrawable;", null, null),
                    ImmutableMethodParameter("[F", null, null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    9,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        cornerRadiiHelper.addInstructionsWithLabels(
            0,
            """
                if-eqz p0, :done
                if-nez p1, :clone_radii
                invoke-virtual { p0, p1 }, Landroid/graphics/drawable/GradientDrawable;->setCornerRadii([F)V
                return-void
                :clone_radii
                array-length v0, p1
                new-array v1, v0, [F
                const/4 v2, 0x0
                const/4 v3, 0x0
                const v4, $pillCornerRadiusHex
                :loop
                if-ge v2, v0, :apply
                aget v5, p1, v2
                cmpl-float v6, v5, v3
                if-lez v6, :store
                move v5, v4
                :store
                aput v5, v1, v2
                add-int/lit8 v2, v2, 0x1
                goto :loop
                :apply
                invoke-virtual { p0, v1 }, Landroid/graphics/drawable/GradientDrawable;->setCornerRadii([F)V
                :done
                nop
            """.trimIndent(),
        )

        var hookedCornerRadius = false
        var hookedCornerRadii = false
        val cornerRadiusSmali =
            "${pillClass.type}->$APPLY_CORNER_RADIUS_METHOD(Landroid/graphics/drawable/GradientDrawable;F)V"
        val cornerRadiiSmali =
            "${pillClass.type}->$APPLY_CORNER_RADII_METHOD(Landroid/graphics/drawable/GradientDrawable;[F)V"

        for (method in existingPillMethods) {
            val insns = method.implementation?.instructions ?: continue
            for (idx in insns.indices.reversed()) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                    continue
                }
                val ref = (insn as ReferenceInstruction).reference as MethodReference
                if (ref.definingClass != "Landroid/graphics/drawable/GradientDrawable;") continue

                val reg0 = insn.invokeArgRegister(0)
                val reg1 = insn.invokeArgRegister(1)
                when {
                    ref.name == "setCornerRadius" && ref.parameterTypes == listOf("F") -> {
                        val replacement = invokeStatic2(reg0, reg1, cornerRadiusSmali) ?: continue
                        method.replaceInstruction(idx, replacement)
                        hookedCornerRadius = true
                    }
                    ref.name == "setCornerRadii" && ref.parameterTypes == listOf("[F") -> {
                        val replacement = invokeStatic2(reg0, reg1, cornerRadiiSmali) ?: continue
                        method.replaceInstruction(idx, replacement)
                        hookedCornerRadii = true
                    }
                }
            }
        }
        if (hookedCornerRadius) pillClass.methods.add(cornerRadiusHelper)
        if (hookedCornerRadii) pillClass.methods.add(cornerRadiiHelper)

        // Delegate getOutline(Outline) to GradientDrawable so v0 casts a circular pill shadow.
        val hasGetOutline = pillClass.methods.any {
            it.name == "getOutline" &&
                it.parameterTypes == listOf("Landroid/graphics/Outline;") &&
                it.returnType == "V"
        }
        if (!hasGetOutline) {
            val getOutlineMethod = MutableMethod(
                ImmutableMethod(
                    pillClass.type,
                    "getOutline",
                    listOf(ImmutableMethodParameter("Landroid/graphics/Outline;", null, null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        3,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        null,
                        null,
                    ),
                ),
            )
            getOutlineMethod.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, ${gradField.toSmali()}
                    if-eqz v0, :fallback_super
                    invoke-virtual { v0, p1 }, Landroid/graphics/drawable/GradientDrawable;->getOutline(Landroid/graphics/Outline;)V
                    return-void
                    :fallback_super
                    invoke-super { p0, p1 }, Landroid/graphics/drawable/Drawable;->getOutline(Landroid/graphics/Outline;)V
                """.trimIndent(),
            )
            pillClass.methods.add(getOutlineMethod)
        }

        // =====================================================================
        // MODULE 3 (v2): Hide all omnibox icons (StatusIconView + Bare's
        //                StatusView.t favicon) and collapse StatusView to 0px
        // =====================================================================

        // 3a. StatusIconView (typing-mode icon + placeholder Space)
        val statusIconClass = mutableClassDefBy(STATUS_ICON_VIEW)
        val statusIconChildField = statusIconClass.fields.firstOrNull {
            it.type == "Landroid/view/View;"
        }
        val statusSpaceField = statusIconClass.fields.firstOrNull {
            it.type == "Landroid/widget/Space;"
        }

        val hideChildIconBlock = if (statusIconChildField != null) {
            """
                iget-object v1, p0, ${statusIconChildField.toSmali()}
                if-eqz v1, :skip_icon_child
                invoke-virtual { v1, v0 }, Landroid/view/View;->setVisibility(I)V
                :skip_icon_child
            """.trimIndent()
        } else {
            ""
        }

        val hideSpaceBlock = if (statusSpaceField != null) {
            """
                iget-object v1, p0, ${statusSpaceField.toSmali()}
                if-eqz v1, :skip_space_child
                invoke-virtual { v1, v0 }, Landroid/view/View;->setVisibility(I)V
                :skip_space_child
            """.trimIndent()
        } else {
            ""
        }

        val existingStatusIconMethods = statusIconClass.methods.toList()

        val forceHideStatusIconHelper = MutableMethod(
            ImmutableMethod(
                STATUS_ICON_VIEW,
                FORCE_HIDE_STATUS_ICON_METHOD,
                emptyList(),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                null,
                null,
                ImmutableMethodImplementation(
                    3,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        forceHideStatusIconHelper.addInstructionsWithLabels(
            0,
            """
                const/16 v0, 0x8
                invoke-super { p0, v0 }, Landroid/view/View;->setVisibility(I)V
                $hideChildIconBlock
                $hideSpaceBlock
                nop
            """.trimIndent(),
        )
        statusIconClass.methods.add(forceHideStatusIconHelper)

        val forceHideStatusIconSmali = "$STATUS_ICON_VIEW->$FORCE_HIDE_STATUS_ICON_METHOD()V"

        val statusIconInflate = existingStatusIconMethods.firstOrNull {
            it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        if (statusIconInflate != null) {
            val insns = statusIconInflate.implementation?.instructions
                ?: throw PatchException("$STATUS_ICON_VIEW.onFinishInflate has no implementation.")
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (retIdx >= 0) {
                val thisReg = statusIconInflate.thisParamRegister()
                statusIconInflate.addInstructions(retIdx, invokeDirect1(thisReg, forceHideStatusIconSmali))
            }
        }

        val statusIconSetVis = existingStatusIconMethods.firstOrNull {
            it.name == "setVisibility" && it.parameterTypes == listOf("I") && it.returnType == "V"
        }
        if (statusIconSetVis != null) {
            val thisReg = statusIconSetVis.thisParamRegister()
            statusIconSetVis.addInstructions(
                0,
                """
                    ${invokeDirect1(thisReg, forceHideStatusIconSmali)}
                    return-void
                """.trimIndent(),
            )
        }

        for (method in existingStatusIconMethods) {
            if (method.parameterTypes != listOf("Z") || method.returnType != "V") continue
            val callsSuperSetVis = method.implementation?.instructions?.any { insn ->
                (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                    ((insn as ReferenceInstruction).reference as MethodReference).let {
                        it.name == "setVisibility" && it.parameterTypes == listOf("I")
                    }
            } == true
            if (callsSuperSetVis) {
                val thisReg = method.thisParamRegister()
                method.addInstructions(
                    0,
                    """
                        ${invokeDirect1(thisReg, forceHideStatusIconSmali)}
                        return-void
                    """.trimIndent(),
                )
            }
        }

        // 3b. StatusView + Bare's custom circular website favicon (StatusView.t, 0x7F0107EB).
        //     Forcing StatusView itself GONE collapses its ConstraintLayout slot to 0px and
        //     prevents any child (including StatusView.t when StatusViewBinder updates it)
        //     from rendering or consuming horizontal space.
        val statusViewClass = mutableClassDefBy(STATUS_VIEW)
        val statusViewSuper = statusViewClass.superclass ?: "Landroid/widget/LinearLayout;"
        val statusViewImageFields = statusViewClass.fields
            .filter { it.type == "Landroid/widget/ImageView;" }
            .toList()

        val existingStatusViewMethods = statusViewClass.methods.toList()

        // Force StatusView.setVisibility(I)V to always pass View.GONE (0x8).
        val statusViewSetVis = existingStatusViewMethods.firstOrNull {
            it.name == "setVisibility" && it.parameterTypes == listOf("I") && it.returnType == "V"
        }
        if (statusViewSetVis != null) {
            val visReg = statusViewSetVis.thisParamRegister() + 1
            statusViewSetVis.addInstructions(0, "const/16 v$visReg, 0x8")
        } else {
            val synthesizedStatusViewSetVis = MutableMethod(
                ImmutableMethod(
                    STATUS_VIEW,
                    "setVisibility",
                    listOf(ImmutableMethodParameter("I", null, null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        2,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        null,
                        null,
                    ),
                ),
            )
            synthesizedStatusViewSetVis.addInstructions(
                0,
                """
                    const/16 p1, 0x8
                    invoke-super { p0, p1 }, $statusViewSuper->setVisibility(I)V
                """.trimIndent(),
            )
            statusViewClass.methods.add(synthesizedStatusViewSetVis)
        }

        // Zero out all ImageViews inside StatusView (s & Bare's circular favicon t)
        // and collapse StatusView itself to GONE in onFinishInflate().
        val hideStatusViewImagesBlock = buildString {
            statusViewImageFields.forEachIndexed { idx, field ->
                appendLine("iget-object v0, p0, ${field.toSmali()}")
                appendLine("if-eqz v0, :skip_sv_img_$idx")
                appendLine("invoke-virtual { v0, v2 }, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V")
                appendLine("invoke-virtual { v0, v1 }, Landroid/view/View;->setAlpha(F)V")
                appendLine("invoke-virtual { v0, v3 }, Landroid/widget/ImageView;->setVisibility(I)V")
                appendLine("invoke-virtual { v0 }, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup\$LayoutParams;")
                appendLine("move-result-object v0")
                appendLine("if-eqz v0, :skip_sv_img_$idx")
                appendLine("iput v1, v0, Landroid/view/ViewGroup\$LayoutParams;->width:I")
                appendLine("iput v1, v0, Landroid/view/ViewGroup\$LayoutParams;->height:I")
                appendLine("instance-of v4, v0, Landroid/view/ViewGroup\$MarginLayoutParams;")
                appendLine("if-eqz v4, :skip_sv_img_$idx")
                appendLine("check-cast v0, Landroid/view/ViewGroup\$MarginLayoutParams;")
                appendLine("iput v1, v0, Landroid/view/ViewGroup\$MarginLayoutParams;->leftMargin:I")
                appendLine("iput v1, v0, Landroid/view/ViewGroup\$MarginLayoutParams;->rightMargin:I")
                appendLine("invoke-virtual { v0, v1 }, Landroid/view/ViewGroup\$MarginLayoutParams;->setMarginStart(I)V")
                appendLine("invoke-virtual { v0, v1 }, Landroid/view/ViewGroup\$MarginLayoutParams;->setMarginEnd(I)V")
                appendLine(":skip_sv_img_$idx")
            }
        }.trimEnd()

        val hideStatusViewHelper = MutableMethod(
            ImmutableMethod(
                STATUS_VIEW,
                HIDE_STATUS_VIEW_METHOD,
                listOf(ImmutableMethodParameter(STATUS_VIEW, null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    6,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        hideStatusViewHelper.addInstructionsWithLabels(
            0,
            """
                if-eqz p0, :done
                const/4 v1, 0x0
                const/4 v2, 0x0
                const/16 v3, 0x8
                $hideStatusViewImagesBlock
                invoke-virtual { p0, v3 }, Landroid/view/View;->setVisibility(I)V
                :done
                nop
            """.trimIndent(),
        )
        statusViewClass.methods.add(hideStatusViewHelper)

        val hideStatusViewSmali = "$STATUS_VIEW->$HIDE_STATUS_VIEW_METHOD($STATUS_VIEW)V"
        val statusViewInflate = existingStatusViewMethods.firstOrNull {
            it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("onFinishInflate()V not found in $STATUS_VIEW.")

        run {
            val insns = statusViewInflate.implementation?.instructions
                ?: throw PatchException("$STATUS_VIEW.onFinishInflate has no implementation.")
            val thisReg = statusViewInflate.thisParamRegister()
            val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }.reversed()
            for (retIdx in returnIndices) {
                statusViewInflate.addInstructions(retIdx, invokeStatic1(thisReg, hideStatusViewSmali))
            }
        }

        // =====================================================================
        // MODULE 4 (v2): Symmetric outer-edge padding, unfocused scroll clamp,
        //                and read-only Canvas centering in UrlBarApi26
        // =====================================================================
        val urlBarClass = mutableClassDefBy(URL_BAR)

        // 4a. Helper: symmetric 14dp outer-edge clearance (accounts for layout_goneMarginEnd
        //     and visible right-side buttons; guarded to prevent layout loops).
        val syncPaddingHelper = MutableMethod(
            ImmutableMethod(
                URL_BAR,
                SYNC_URL_BAR_PADDING_METHOD,
                listOf(ImmutableMethodParameter(URL_BAR, null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    9,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        syncPaddingHelper.addInstructionsWithLabels(
            0,
            """
                if-eqz p0, :done
                invoke-virtual { p0 }, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v0
                invoke-virtual { v0 }, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v0
                iget v0, v0, Landroid/util/DisplayMetrics;->density:F
                const v1, $outerPaddingHex
                mul-float/2addr v0, v1
                invoke-static { v0 }, Ljava/lang/Math;->round(F)I
                move-result v0

                invoke-virtual { p0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                move-result-object v1
                instance-of v2, v1, Landroid/view/View;
                if-eqz v2, :done
                check-cast v1, Landroid/view/View;
                invoke-virtual { v1 }, Landroid/view/View;->getWidth()I
                move-result v1
                if-lez v1, :done

                invoke-virtual { p0 }, Landroid/view/View;->getLeft()I
                move-result v2
                if-gez v2, :left_ok
                const/4 v2, 0x0
                :left_ok

                invoke-virtual { p0 }, Landroid/view/View;->getRight()I
                move-result v3
                sub-int v3, v1, v3
                if-gez v3, :right_ok
                const/4 v3, 0x0
                :right_ok

                sub-int v2, v0, v2
                if-gez v2, :pad_l_ok
                const/4 v2, 0x0
                :pad_l_ok

                sub-int v3, v0, v3
                if-gez v3, :pad_r_ok
                const/4 v3, 0x0
                :pad_r_ok

                invoke-virtual { p0 }, Landroid/view/View;->getPaddingLeft()I
                move-result v4
                invoke-virtual { p0 }, Landroid/view/View;->getPaddingRight()I
                move-result v5
                if-ne v4, v2, :apply_pad
                if-eq v5, v3, :done

                :apply_pad
                invoke-virtual { p0 }, Landroid/view/View;->getPaddingTop()I
                move-result v6
                invoke-virtual { p0 }, Landroid/view/View;->getPaddingBottom()I
                move-result v7
                invoke-virtual { p0, v2, v6, v3, v7 }, Landroid/view/View;->setPadding(IIII)V

                :done
                nop
            """.trimIndent(),
        )
        urlBarClass.methods.add(syncPaddingHelper)

        val syncPaddingSmali = "$URL_BAR->$SYNC_URL_BAR_PADDING_METHOD($URL_BAR)V"

        // 4b. Helper: clamp scrollX to 0 when unfocused inside UrlBarApi26.l(IZ)V
        //     while letting Bare's Lzyh.r ellipsis pass complete untouched.
        val clampScrollHelper = MutableMethod(
            ImmutableMethod(
                URL_BAR,
                CLAMP_URL_BAR_SCROLL_METHOD,
                listOf(
                    ImmutableMethodParameter("Landroid/view/View;", null, null),
                    ImmutableMethodParameter("I", null, null),
                    ImmutableMethodParameter("I", null, null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    4,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        clampScrollHelper.addInstructionsWithLabels(
            0,
            """
                invoke-virtual { p0 }, Landroid/view/View;->hasFocus()Z
                move-result v0
                if-nez v0, :do_scroll
                const/4 p1, 0x0
                :do_scroll
                invoke-virtual { p0, p1, p2 }, Landroid/view/View;->scrollTo(II)V
            """.trimIndent(),
        )
        urlBarClass.methods.add(clampScrollHelper)

        val clampScrollSmali = "$URL_BAR->$CLAMP_URL_BAR_SCROLL_METHOD(Landroid/view/View;II)V"

        // 4c. Helper: read-only Canvas centering inside UrlBarApi26.onDraw(Canvas).
        //     Leaves UrlBarApi26 in native Gravity.START + horizontallyScrolling = true
        //     (zero 1M-pixel blank-text bug) and centers both page titles and NTP hint.
        val centerCanvasHelper = MutableMethod(
            ImmutableMethod(
                URL_BAR,
                CENTER_URL_BAR_CANVAS_METHOD,
                listOf(
                    ImmutableMethodParameter(URL_BAR, null, null),
                    ImmutableMethodParameter("Landroid/graphics/Canvas;", null, null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    13,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        centerCanvasHelper.addInstructionsWithLabels(
            0,
            """
                invoke-virtual { p0 }, Landroid/view/View;->hasFocus()Z
                move-result v0
                if-nez v0, :done

                invoke-virtual { p0 }, Landroid/view/View;->getScrollX()I
                move-result v0
                if-nez v0, :done

                invoke-virtual { p0 }, Landroid/view/View;->getWidth()I
                move-result v0
                if-lez v0, :done

                invoke-virtual { p0 }, Landroid/widget/TextView;->getCompoundPaddingLeft()I
                move-result v1
                invoke-virtual { p0 }, Landroid/widget/TextView;->getCompoundPaddingRight()I
                move-result v2

                sub-int v3, v0, v1
                sub-int v3, v3, v2
                if-lez v3, :done

                int-to-float v4, v1
                sub-int v5, v0, v2
                int-to-float v5, v5
                int-to-float v3, v3

                invoke-virtual { p0 }, Landroid/widget/TextView;->length()I
                move-result v6
                if-lez v6, :measure_hint

                invoke-virtual { p0 }, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;
                move-result-object v6
                if-eqz v6, :done
                invoke-virtual { v6 }, Landroid/text/Layout;->getLineCount()I
                move-result v7
                if-lez v7, :done

                const/4 v8, 0x0
                invoke-virtual { v6, v8 }, Landroid/text/Layout;->getLineLeft(I)F
                move-result v7
                invoke-virtual { v6, v8 }, Landroid/text/Layout;->getLineRight(I)F
                move-result v8

                add-float v6, v4, v7
                add-float v7, v4, v8
                goto :have_bounds

                :measure_hint
                invoke-virtual { p0 }, Landroid/widget/TextView;->getHint()Ljava/lang/CharSequence;
                move-result-object v6
                if-eqz v6, :done
                invoke-interface { v6 }, Ljava/lang/CharSequence;->length()I
                move-result v7
                if-lez v7, :done

                invoke-virtual { p0 }, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;
                move-result-object v8
                if-eqz v8, :done
                const/4 v9, 0x0
                invoke-virtual { v8, v6, v9, v7 }, Landroid/graphics/Paint;->measureText(Ljava/lang/CharSequence;II)F
                move-result v8

                invoke-virtual { p0 }, Landroid/view/View;->getLayoutDirection()I
                move-result v9
                const/4 v10, 0x1
                if-ne v9, v10, :ltr_hint
                sub-float v6, v5, v8
                move v7, v5
                goto :have_bounds

                :ltr_hint
                move v6, v4
                add-float v7, v4, v8

                :have_bounds
                sub-float v8, v7, v6
                const/4 v9, 0x0
                cmpl-float v10, v8, v9
                if-lez v10, :done

                cmpl-float v10, v8, v3
                if-gez v10, :done

                cmpg-float v10, v6, v9
                if-ltz v10, :done
                int-to-float v10, v0
                cmpl-float v10, v6, v10
                if-gtz v10, :done

                const/high16 v9, 0x3f000000
                int-to-float v8, v0
                mul-float/2addr v8, v9

                invoke-virtual { p0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                move-result-object v10
                instance-of v1, v10, Landroid/view/View;
                if-eqz v1, :have_target
                check-cast v10, Landroid/view/View;
                invoke-virtual { v10 }, Landroid/view/View;->getWidth()I
                move-result v1
                if-lez v1, :have_target
                int-to-float v8, v1
                mul-float/2addr v8, v9
                invoke-virtual { p0 }, Landroid/view/View;->getLeft()I
                move-result v1
                int-to-float v1, v1
                sub-float/2addr v8, v1
                invoke-virtual { p0 }, Landroid/view/View;->getTranslationX()F
                move-result v1
                sub-float/2addr v8, v1

                :have_target
                add-float v1, v6, v7
                mul-float/2addr v1, v9
                sub-float/2addr v8, v1

                sub-float v1, v4, v6
                sub-float v2, v5, v7
                cmpl-float v10, v1, v2
                if-gtz v10, :done

                cmpg-float v10, v8, v1
                if-gez v10, :check_max
                move v8, v1
                goto :apply_tx

                :check_max
                cmpl-float v10, v8, v2
                if-lez v10, :apply_tx
                move v8, v2

                :apply_tx
                const/4 v9, 0x0
                cmpl-float v10, v8, v9
                if-eqz v10, :done
                invoke-virtual { p1, v8, v9 }, Landroid/graphics/Canvas;->translate(FF)V

                :done
                nop
            """.trimIndent(),
        )
        urlBarClass.methods.add(centerCanvasHelper)

        val centerCanvasSmali =
            "$URL_BAR->$CENTER_URL_BAR_CANVAS_METHOD(${URL_BAR}Landroid/graphics/Canvas;)V"

        // 4d. Helper: reset scroll & refresh frame 1 on focus transitions.
        val onFocusHelper = MutableMethod(
            ImmutableMethod(
                URL_BAR,
                ON_URL_BAR_FOCUS_METHOD,
                listOf(
                    ImmutableMethodParameter(URL_BAR, null, null),
                    ImmutableMethodParameter("Z", null, null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    3,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        onFocusHelper.addInstructionsWithLabels(
            0,
            """
                if-nez p1, :sync
                const/4 v0, 0x0
                invoke-virtual { p0, v0, v0 }, Landroid/view/View;->scrollTo(II)V
                :sync
                invoke-static { p0 }, $syncPaddingSmali
                invoke-virtual { p0 }, Landroid/view/View;->invalidate()V
            """.trimIndent(),
        )
        urlBarClass.methods.add(onFocusHelper)

        val onFocusSmali = "$URL_BAR->$ON_URL_BAR_FOCUS_METHOD(${URL_BAR}Z)V"

        // 4e. Hook UrlBarApi26.layout(IIII)V -> sync symmetric 14dp padding after layout.
        val urlBarLayout = urlBarClass.methods.firstOrNull {
            it.name == "layout" &&
                it.parameterTypes == listOf("I", "I", "I", "I") &&
                it.returnType == "V"
        } ?: throw PatchException("layout(IIII)V not found in $URL_BAR.")

        run {
            val insns = urlBarLayout.implementation?.instructions
                ?: throw PatchException("$URL_BAR.layout has no implementation.")
            val thisReg = urlBarLayout.thisParamRegister()
            val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }.reversed()
            for (retIdx in returnIndices) {
                urlBarLayout.addInstructions(retIdx, invokeStatic1(thisReg, syncPaddingSmali))
            }
        }

        // 4f. Hook UrlBarApi26.l(IZ)V -> preserve Bare's Lzyh.r ellipsis, clamp unfocused scrollTo to 0.
        val scrollDisplayTextMethod = urlBarClass.methods.firstOrNull { m ->
            if (m.parameterTypes != listOf("I", "Z") || m.returnType != "V") return@firstOrNull false
            val insns = m.implementation?.instructions ?: return@firstOrNull false
            var hasEllipsize = false
            var hasScrollTo = false
            for (insn in insns) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == "Landroid/text/TextUtils;" && ref.name == "ellipsize") {
                    hasEllipsize = true
                }
                if (ref.name == "scrollTo" && ref.parameterTypes == listOf("I", "I")) {
                    hasScrollTo = true
                }
            }
            hasEllipsize && hasScrollTo
        } ?: throw PatchException("scrollDisplayText(IZ)V not found in $URL_BAR.")

        run {
            val insns = scrollDisplayTextMethod.implementation?.instructions
                ?: throw PatchException("$URL_BAR.${scrollDisplayTextMethod.name} has no implementation.")
            for (idx in insns.indices.reversed()) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                    continue
                }
                val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: continue
                if (ref.name != "scrollTo" || ref.parameterTypes != listOf("I", "I")) continue

                when (insn) {
                    is FiveRegisterInstruction -> scrollDisplayTextMethod.replaceInstruction(
                        idx,
                        "invoke-static { v${insn.registerC}, v${insn.registerD}, v${insn.registerE} }, $clampScrollSmali",
                    )
                    is RegisterRangeInstruction -> {
                        val endReg = insn.startRegister + insn.registerCount - 1
                        scrollDisplayTextMethod.replaceInstruction(
                            idx,
                            "invoke-static/range { v${insn.startRegister} .. v$endReg }, $clampScrollSmali",
                        )
                    }
                }
            }
        }

        // 4g. Hook UrlBarApi26.onDraw(Canvas) -> translate canvas right before super.onDraw(canvas)
        //     (strictly inside save/clipRect/restore and after Bare's Lpd1 download-overlay guard).
        val urlBarOnDraw = urlBarClass.methods.firstOrNull {
            it.name == "onDraw" &&
                it.parameterTypes == listOf("Landroid/graphics/Canvas;") &&
                it.returnType == "V"
        } ?: throw PatchException("onDraw(Canvas)V not found in $URL_BAR.")

        run {
            val insns = urlBarOnDraw.implementation?.instructions
                ?: throw PatchException("$URL_BAR.onDraw has no implementation.")
            val superDrawIdx = insns.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                    ((insn as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                        ref.name == "onDraw" && ref.parameterTypes == listOf("Landroid/graphics/Canvas;")
                    } == true
            }
            if (superDrawIdx < 0) {
                throw PatchException("super.onDraw(Canvas) not found in $URL_BAR.onDraw.")
            }
            val superDrawInsn = insns[superDrawIdx]
            val reg0 = superDrawInsn.invokeArgRegister(0)
            val reg1 = superDrawInsn.invokeArgRegister(1)
            val centerCall = invokeStatic2(reg0, reg1, centerCanvasSmali)
                ?: throw PatchException("Unexpected high registers in $URL_BAR.onDraw.")
            urlBarOnDraw.addInstructions(superDrawIdx, centerCall)
        }

        // 4h. Hook UrlBarApi26.onFocusChanged(ZILandroid/graphics/Rect;)V right before p0 is
        //     overwritten by this.K (after Chromium's n/o/g/setEllipsize/l(IZ) complete).
        val urlBarFocus = urlBarClass.methods.firstOrNull {
            it.name == "onFocusChanged" &&
                it.parameterTypes == listOf("Z", "I", "Landroid/graphics/Rect;") &&
                it.returnType == "V"
        } ?: throw PatchException("onFocusChanged(Z,I,Rect)V not found in $URL_BAR.")

        run {
            val insns = urlBarFocus.implementation?.instructions
                ?: throw PatchException("$URL_BAR.onFocusChanged has no implementation.")
            val thisReg = urlBarFocus.thisParamRegister()
            val focusedReg = thisReg + 1
            val focusCall = invokeStatic2(thisReg, focusedReg, onFocusSmali)
                ?: throw PatchException("Non-contiguous parameter registers in $URL_BAR.onFocusChanged.")

            val clobberIdx = insns.indexOfLast { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    insn is TwoRegisterInstruction &&
                    insn.registerA == thisReg &&
                    insn.registerB == thisReg &&
                    ((insn as ReferenceInstruction).reference as? FieldReference)?.definingClass == URL_BAR
            }
            val insertIdx = if (clobberIdx >= 0) {
                clobberIdx
            } else {
                insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            }
            urlBarFocus.addInstructions(insertIdx, focusCall)
        }

        // =====================================================================
        // MODULE 5: Page title as label (real URL on tap) + live title refresh
        // =====================================================================
        val locationBarModelClass = mutableClassDefBy(LOCATION_BAR_MODEL)

        val getUrlBarDataMethod = locationBarModelClass.methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType.startsWith("L") &&
                method.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((insn as ReferenceInstruction).reference as? StringReference)?.string == GET_URL_BAR_DATA_ANCHOR
                } == true
        } ?: throw PatchException("Method anchored by \"$GET_URL_BAR_DATA_ANCHOR\" not found in $LOCATION_BAR_MODEL.")

        val urlBarDataType = getUrlBarDataMethod.returnType
        val urlBarDataClass = classDefBy(urlBarDataType)

        val emptyDataField = urlBarDataClass.staticFields.firstOrNull {
            it.type == urlBarDataType
        } ?: throw PatchException("UrlBarData.EMPTY static field not found in $urlBarDataType.")

        val urlField = urlBarDataClass.instanceFields.singleOrNull {
            it.type == GURL_TYPE
        } ?: throw PatchException("GURL field not found in $urlBarDataType.")

        val displayTextField = urlBarDataClass.instanceFields.singleOrNull {
            it.type == "Ljava/lang/CharSequence;"
        } ?: throw PatchException("displayText CharSequence field not found in $urlBarDataType.")

        val editingTextField = urlBarDataClass.instanceFields.singleOrNull {
            it.type == "Ljava/lang/String;"
        } ?: throw PatchException("editingText String field not found in $urlBarDataType.")

        val createDataMethod = urlBarDataClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                method.parameterTypes == listOf(
                    GURL_TYPE,
                    "Ljava/lang/CharSequence;",
                    "I",
                    "I",
                    "Ljava/lang/String;",
                ) &&
                method.returnType == urlBarDataType
        } ?: throw PatchException("UrlBarData.create(...) factory method not found in $urlBarDataType.")

        val tabField = locationBarModelClass.instanceFields.singleOrNull {
            it.type == TAB_INTERFACE
        } ?: throw PatchException("Tab field not found in $LOCATION_BAR_MODEL.")

        // 5a. Add helper that swaps displayText to Tab.getTitle() while preserving editingText.
        val applyPageTitleHelper = MutableMethod(
            ImmutableMethod(
                LOCATION_BAR_MODEL,
                APPLY_PAGE_TITLE_METHOD,
                listOf(
                    ImmutableMethodParameter(LOCATION_BAR_MODEL, null, null),
                    ImmutableMethodParameter(urlBarDataType, null, null),
                ),
                urlBarDataType,
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    8,
                    listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)),
                    null,
                    null,
                ),
            ),
        )
        applyPageTitleHelper.addInstructionsWithLabels(
            0,
            """
                if-eqz p0, :return_orig
                if-eqz p1, :return_orig

                sget-object v0, ${emptyDataField.toSmali()}
                if-eq p1, v0, :return_orig

                iget-object v0, p0, ${tabField.toSmali()}
                if-eqz v0, :return_orig

                invoke-interface { v0 }, $TAB_INTERFACE->isNativePage()Z
                move-result v1
                if-nez v1, :return_orig

                invoke-interface { v0 }, $TAB_INTERFACE->getTitle()Ljava/lang/String;
                move-result-object v1
                if-eqz v1, :return_orig
                invoke-virtual { v1 }, Ljava/lang/String;->trim()Ljava/lang/String;
                move-result-object v1
                invoke-virtual { v1 }, Ljava/lang/String;->length()I
                move-result v2
                if-lez v2, :return_orig

                const-string v3, "about:blank"
                invoke-virtual { v1, v3 }, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                move-result v3
                if-nez v3, :return_orig

                const-string v3, "http://"
                invoke-virtual { v1, v3 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v3
                if-nez v3, :return_orig

                const-string v3, "https://"
                invoke-virtual { v1, v3 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v3
                if-nez v3, :return_orig

                const-string v3, "chrome://"
                invoke-virtual { v1, v3 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v3
                if-nez v3, :return_orig

                const-string v3, "bare://"
                invoke-virtual { v1, v3 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v3
                if-nez v3, :return_orig

                iget-object v3, p1, ${urlField.toSmali()}
                iget-object v4, p1, ${editingTextField.toSmali()}
                if-nez v4, :has_edit_text
                iget-object v5, p1, ${displayTextField.toSmali()}
                if-eqz v5, :has_edit_text
                invoke-interface { v5 }, Ljava/lang/CharSequence;->toString()Ljava/lang/String;
                move-result-object v4
                :has_edit_text

                const/4 v5, 0x0
                invoke-static { v3, v1, v5, v2, v4 }, ${createDataMethod.toSmali()}
                move-result-object v0
                return-object v0

                :return_orig
                move-object v0, p1
            """.trimIndent(),
        )

        // 5b. Move original getUrlBarData() to a private helper and wrap it cleanly
        //     (avoids touching try/catch blocks or p0 clobber inside getUrlBarData).
        val origGetUrlBarDataImpl = getUrlBarDataMethod.implementation
            ?: throw PatchException("$LOCATION_BAR_MODEL.${getUrlBarDataMethod.name} has no implementation.")

        val origCopyMethod = MutableMethod(
            ImmutableMethod(
                LOCATION_BAR_MODEL,
                ORIG_GET_URL_BAR_DATA_METHOD,
                emptyList(),
                urlBarDataType,
                AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                null,
                null,
                origGetUrlBarDataImpl,
            ),
        )

        val wrapperGetUrlBarData = MutableMethod(
            ImmutableMethod(
                LOCATION_BAR_MODEL,
                getUrlBarDataMethod.name,
                emptyList(),
                urlBarDataType,
                getUrlBarDataMethod.accessFlags,
                getUrlBarDataMethod.annotations,
                getUrlBarDataMethod.hiddenApiRestrictions,
                ImmutableMethodImplementation(
                    2,
                    listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)),
                    null,
                    null,
                ),
            ),
        )
        wrapperGetUrlBarData.addInstructions(
            0,
            """
                invoke-direct { p0 }, $LOCATION_BAR_MODEL->$ORIG_GET_URL_BAR_DATA_METHOD()$urlBarDataType
                move-result-object v0
                invoke-static { p0, v0 }, $LOCATION_BAR_MODEL->$APPLY_PAGE_TITLE_METHOD($LOCATION_BAR_MODEL$urlBarDataType)$urlBarDataType
                move-result-object v0
            """.trimIndent(),
        )

        locationBarModelClass.methods.remove(getUrlBarDataMethod)
        locationBarModelClass.methods.add(origCopyMethod)
        locationBarModelClass.methods.add(applyPageTitleHelper)
        locationBarModelClass.methods.add(wrapperGetUrlBarData)

        // 5c. Live refresh: dynamically resolve notifyUrlChanged(Z)V and notifyTitleChanged()V,
        //     and trigger notifyUrlChanged(false) whenever a page title updates.
        var notifyUrlChangedMethod: MutableMethod? = null
        var observerListField: FieldReference? = null
        var observerInterfaceType: String? = null

        for (method in locationBarModelClass.methods) {
            if (method.parameterTypes != listOf("Z") || method.returnType != "V") continue
            val insns = method.implementation?.instructions ?: continue
            val obsCall = insns.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.INVOKE_INTERFACE) {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    if (ref.parameterTypes == listOf("Z") && ref.returnType == "V") ref else null
                } else {
                    null
                }
            } ?: continue
            val listField = insns.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    if (ref.definingClass == LOCATION_BAR_MODEL) ref else null
                } else {
                    null
                }
            } ?: continue

            notifyUrlChangedMethod = method
            observerListField = listField
            observerInterfaceType = obsCall.definingClass
            break
        }

        if (notifyUrlChangedMethod != null && observerListField != null && observerInterfaceType != null) {
            val notifyTitleMethods = locationBarModelClass.methods.filter { method ->
                if (method.parameterTypes.isNotEmpty() || method.returnType != "V") return@filter false
                val insns = method.implementation?.instructions ?: return@filter false

                val modelFieldReads = insns.asSequence()
                    .filter {
                        it.opcode == Opcode.IGET ||
                            it.opcode == Opcode.IGET_OBJECT ||
                            it.opcode == Opcode.IGET_BOOLEAN
                    }
                    .map { (it as ReferenceInstruction).reference as FieldReference }
                    .filter { it.definingClass == LOCATION_BAR_MODEL }
                    .distinct()
                    .toList()

                val invokesObserverVoid = insns.any { insn ->
                    insn.opcode == Opcode.INVOKE_INTERFACE &&
                        ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                            ref.definingClass == observerInterfaceType &&
                                ref.parameterTypes.isEmpty() &&
                                ref.returnType == "V"
                        }
                }

                modelFieldReads.size == 1 &&
                    modelFieldReads.first() == observerListField &&
                    invokesObserverVoid
            }

            if (notifyTitleMethods.isNotEmpty()) {
                val notifyHelper = MutableMethod(
                    ImmutableMethod(
                        LOCATION_BAR_MODEL,
                        NOTIFY_URL_ON_TITLE_METHOD,
                        listOf(ImmutableMethodParameter(LOCATION_BAR_MODEL, null, null)),
                        "V",
                        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                        null,
                        null,
                        ImmutableMethodImplementation(
                            2,
                            listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                            null,
                            null,
                        ),
                    ),
                )
                notifyHelper.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        invoke-virtual { p0, v0 }, ${notifyUrlChangedMethod.toSmali()}
                    """.trimIndent(),
                )
                locationBarModelClass.methods.add(notifyHelper)

                val notifySmali =
                    "$LOCATION_BAR_MODEL->$NOTIFY_URL_ON_TITLE_METHOD($LOCATION_BAR_MODEL)V"
                for (titleMethod in notifyTitleMethods) {
                    val thisReg = titleMethod.thisParamRegister()
                    titleMethod.addInstructions(0, invokeStatic1(thisReg, notifySmali))
                }
            }
        }
    }
}
