package app.morphe.patches.bare.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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

private const val TOOLBAR_HAIRLINE_VIEW =
    "Lorg/chromium/chrome/browser/toolbar/ToolbarHairlineView;"
private const val TOOLBAR_CONTROL_CONTAINER =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarControlContainer;"
private const val TOOLBAR_COORDINATOR_LAYOUT =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarControlContainer\$ToolbarViewResourceCoordinatorLayout;"
private const val TOOLBAR_PHONE =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarPhone;"
private const val DRAW_LOCATION_BAR_ANCHOR = "ToolbarPhone.drawLocationBar"
private const val TOP_TOOLBAR_VIEW_BINDER = "Lzfh;"
private const val TOP_TOOLBAR_MEDIATOR = "Lhgh;"
private const val BOTTOM_CHIN_SCENE_LAYER = "Lpf5;"
private const val TAB_WEB_CONTENTS_DELEGATE =
    "Lorg/chromium/chrome/browser/tab/TabWebContentsDelegateAndroidImpl;"

// Synthesized helper names.
private const val HIDE_HAIRLINE_METHOD = "morpheHideHairline"
private const val DISABLE_VIEWGROUP_CLIP_METHOD = "morpheDisableViewGroupClipping"
private const val DISABLE_CONTAINER_CLIP_METHOD = "morpheDisableContainerClipping"
private const val GET_RESTING_INSET_METHOD = "morpheGetRestingInset"
private const val CONFIGURE_FLOATING_METHOD = "morpheConfigureFloatingToolbar"
private const val APPLY_FROSTED_PILL_METHOD = "morpheApplyFrostedPill"

// Visual tuning constants (IEEE-754 float bits; ARGB >= 0x80000000 as signed 32-bit hex).
private const val RESTING_INSET_DP_HEX = "0x41b00000"   // 22.0f dp
private const val PILL_ELEVATION_DP_HEX = "0x40c00000"  // 6.0f dp
private const val DARK_PILL_ALPHA_MASK = "-0x34000000"  // 0xCC000000 (~80% opaque)
private const val LIGHT_PILL_ALPHA_MASK = "-0x2a000000" // 0xD6000000 (~84% opaque)
private const val DARK_STROKE_COLOR = "0x2effffff"      // ~18% white 1dp border
private const val LIGHT_STROKE_COLOR = "0x1f000000"     // ~12% black 1dp border

private fun FieldReference.toSmali() = "$definingClass->$name:$type"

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

/**
 * Hooks every non-delegating constructor of [targetClass] immediately after its `super.<init>` call,
 * guaranteeing `this` is initialized, non-clobbered, and overrides XML attributes parsed in super.
 */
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
val floatingAddressBarPatch = patch(
    name = "Floating frosted address bar",
    description = "Styles Bare Browser's bottom address bar as a floating frosted capsule with adaptive stroke and shadow.",
) {
    compatibleWith(
        Compatibility(
            name = "Bare Browser",
            packageName = "org.barebrowser",
        ),
    )

    execute {
        // -------------------------------------------------------------------------
        // 1. ToolbarHairlineView: hide divider via setAlpha(0.0f) post-super.<init>.
        // -------------------------------------------------------------------------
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

        // -------------------------------------------------------------------------
        // 2. Unclip ToolbarControlContainer & ToolbarViewResourceCoordinatorLayout in <init>,
        //    plus container + w + parent in ToolbarControlContainer.onFinishInflate().
        // -------------------------------------------------------------------------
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
        containerClipHelper.addInstructions(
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

        // -------------------------------------------------------------------------
        // 3. ToolbarPhone: dynamic symbol resolution anchored on "ToolbarPhone.drawLocationBar".
        // -------------------------------------------------------------------------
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

        // 3a. Resolve u0 (pill Drawable field -> Lqx8;): Drawable subclass containing a GradientDrawable field.
        val pillDrawableField = drawLocInsns.asSequence()
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .filter { it.definingClass == TOOLBAR_PHONE && !it.type.startsWith("Landroid/") }
            .distinctBy { it.name }
            .firstOrNull { fieldRef ->
                val cls = runCatching { classDefBy(fieldRef.type) }.getOrNull() ?: return@firstOrNull false
                cls.superclass == "Landroid/graphics/drawable/Drawable;" &&
                    cls.fields.any { it.type == "Landroid/graphics/drawable/GradientDrawable;" }
            } ?: throw PatchException("Pill Drawable field (u0) not found in drawLocationBar.")

        // 3b. Resolve H0:I via (I)I margin methods called in drawLocationBar, cross-checked against <init>.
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
        } ?: throw PatchException("Resting side-inset field (H0:I) could not be resolved from I0(I)I.")

        // -------------------------------------------------------------------------
        // 4. ToolbarPhone.<init>: override every assignment to H0:I with Math.round(22f * density).
        // -------------------------------------------------------------------------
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
                const v1, $RESTING_INSET_DP_HEX
                mul-float/2addr v0, v1
                invoke-static { v0 }, Ljava/lang/Math;->round(F)I
                move-result v0
            """.trimIndent(),
        )
        toolbarPhoneClass.methods.add(getRestingInsetHelper)

        val h0IputIndices = toolbarInitInsns.indices.filter { idx ->
            val insn = toolbarInitInsns[idx]
            insn.opcode == Opcode.IPUT && (insn as ReferenceInstruction).reference == restingInsetField
        }
        if (h0IputIndices.isEmpty()) {
            throw PatchException("No iput to ${restingInsetField.toSmali()} found in $TOOLBAR_PHONE.<init>.")
        }
        for (idx in h0IputIndices.asReversed()) {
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

        // -------------------------------------------------------------------------
        // 5. ToolbarPhone.onFinishInflate: NOP setBackground(t0), unclip ToolbarPhone, elevate v0.
        // -------------------------------------------------------------------------
        val onFinishInflate = toolbarPhoneClass.methods.firstOrNull {
            it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("onFinishInflate()V not found in $TOOLBAR_PHONE.")

        val inflateInsns = onFinishInflate.implementation?.instructions
            ?: throw PatchException("$TOOLBAR_PHONE.onFinishInflate has no implementation.")

        val t0IputIdx = inflateInsns.indexOfFirst { insn ->
            if (insn.opcode != Opcode.IPUT_OBJECT) return@indexOfFirst false
            val ref = (insn as ReferenceInstruction).reference as FieldReference
            ref.definingClass == TOOLBAR_PHONE && ref.type == "Landroid/graphics/drawable/ColorDrawable;"
        }
        if (t0IputIdx < 0) {
            throw PatchException("Outer toolbar ColorDrawable field (t0) not found in onFinishInflate.")
        }
        val t0Field = (inflateInsns[t0IputIdx] as ReferenceInstruction).reference as FieldReference

        val setBgIdx = ((t0IputIdx + 1)..inflateInsns.lastIndex).firstOrNull { idx ->
            val insn = inflateInsns[idx]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
            val ref = (insn as ReferenceInstruction).reference as MethodReference
            if (ref.name != "setBackground" ||
                ref.parameterTypes != listOf("Landroid/graphics/drawable/Drawable;")
            ) {
                return@firstOrNull false
            }
            val start = maxOf(t0IputIdx, idx - 3)
            (start until idx).any { prevIdx ->
                val prev = inflateInsns[prevIdx]
                (prev.opcode == Opcode.IGET_OBJECT || prev.opcode == Opcode.IPUT_OBJECT) &&
                    (prev as ReferenceInstruction).reference == t0Field
            }
        } ?: throw PatchException("setBackground(t0) call not found in $TOOLBAR_PHONE.onFinishInflate.")

        // Resolve v0 (pill background View): last View field bound via findViewById, gated by a ()Z flag check before setVisibility(I).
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
        } ?: throw PatchException("Pill background View field (v0) not found in $TOOLBAR_PHONE.onFinishInflate.")

        val v0Field = (inflateInsns[v0IputIdx] as ReferenceInstruction).reference as FieldReference
        val v0ThisReg = (inflateInsns[v0IputIdx] as TwoRegisterInstruction).registerB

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
        configureFloatingHelper.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->setClipChildren(Z)V
                invoke-virtual { p0, v0 }, Landroid/view/ViewGroup;->setClipToPadding(Z)V
                iget-object v0, p0, ${v0Field.toSmali()}
                if-eqz v0, :skip_elevation
                invoke-virtual { p0 }, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v1
                invoke-virtual { v1 }, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v1
                iget v1, v1, Landroid/util/DisplayMetrics;->density:F
                const v2, $PILL_ELEVATION_DP_HEX
                mul-float/2addr v1, v2
                invoke-virtual { v0, v1 }, Landroid/view/View;->setElevation(F)V
                :skip_elevation
                nop
            """.trimIndent(),
        )
        toolbarPhoneClass.methods.add(configureFloatingHelper)

        val configureCall = invokeStatic1(
            v0ThisReg,
            "$TOOLBAR_PHONE->$CONFIGURE_FLOATING_METHOD($TOOLBAR_PHONE)V",
        )
        if (v0IputIdx > setBgIdx) {
            onFinishInflate.addInstructions(v0IputIdx + 1, configureCall)
            onFinishInflate.replaceInstruction(setBgIdx, "nop")
        } else {
            onFinishInflate.replaceInstruction(setBgIdx, "nop")
            onFinishInflate.addInstructions(v0IputIdx + 1, configureCall)
        }

        // -------------------------------------------------------------------------
        // 6. ToolbarPhone.dispatchDraw: force guard branch before t0 draw to jump to skip block (:cond_2e).
        // -------------------------------------------------------------------------
        val dispatchDraw = toolbarPhoneClass.methods.firstOrNull {
            it.name == "dispatchDraw" &&
                it.parameterTypes == listOf("Landroid/graphics/Canvas;") &&
                it.returnType == "V"
        } ?: throw PatchException("dispatchDraw(Canvas)V not found in $TOOLBAR_PHONE.")

        val dispatchInsns = dispatchDraw.implementation?.instructions
            ?: throw PatchException("$TOOLBAR_PHONE.dispatchDraw has no implementation.")

        val firstT0GetIdx = dispatchInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as ReferenceInstruction).reference == t0Field
        }
        if (firstT0GetIdx < 0) {
            throw PatchException("iget-object on ${t0Field.toSmali()} not found in dispatchDraw.")
        }

        val guardIdx = (firstT0GetIdx - 1 downTo maxOf(0, firstT0GetIdx - 6)).firstOrNull { idx ->
            val op = dispatchInsns[idx].opcode
            op == Opcode.IF_NEZ || op == Opcode.IF_EQZ
        } ?: throw PatchException("Guard branch before t0 draw not found in dispatchDraw.")

        val guardInsn = dispatchInsns[guardIdx]
        val guardReg = (guardInsn as OneRegisterInstruction).registerA
        val forcedConst = if (guardInsn.opcode == Opcode.IF_NEZ) "0x1" else "0x0"

        dispatchDraw.addInstructions(guardIdx, "const/16 v$guardReg, $forcedConst")

        // -------------------------------------------------------------------------
        // 7. Pill Drawable (Lqx8;): translucent frosted fill + adaptive 1dp stroke + getOutline().
        // -------------------------------------------------------------------------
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
            ?: throw PatchException("GradientDrawable.setColor(I)V caller (b(I)V) not found in ${pillClass.type}.")
        val colorInsns = colorMethod.implementation?.instructions
            ?: throw PatchException("${pillClass.type}.${colorMethod.name} has no implementation.")

        val darkFlagField = (setColorIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
            val insn = colorInsns[idx]
            if (insn.opcode != Opcode.IPUT_BOOLEAN) return@firstNotNullOfOrNull null
            val ref = (insn as ReferenceInstruction).reference as FieldReference
            if (ref.definingClass == pillClass.type) ref else null
        } ?: throw PatchException("Dark-pill flag (r:Z) not found in ${pillClass.type}.${colorMethod.name}.")

        val gradGetIdx = (setColorIdx - 1 downTo maxOf(0, setColorIdx - 4)).firstOrNull { idx ->
            val insn = colorInsns[idx]
            insn.opcode == Opcode.IGET_OBJECT &&
                (insn as ReferenceInstruction).reference == gradField
        } ?: throw PatchException("iget-object on ${gradField.toSmali()} not found before setColor.")

        val pillThisReg = (colorInsns[gradGetIdx] as TwoRegisterInstruction).registerB
        val colorArgReg = colorInsns[setColorIdx].invokeArgRegister(1)
        if (pillThisReg > 15 || colorArgReg > 15) {
            throw PatchException(
                "Unexpected high registers (this=v$pillThisReg, color=v$colorArgReg) in ${pillClass.type}.${colorMethod.name}.",
            )
        }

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
        frostedPillHelper.addInstructions(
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
                invoke-static { v1 }, Ljava/lang/Math;->round(F)I
                move-result v1
                const/4 v3, 0x1
                invoke-static { v3, v1 }, Ljava/lang/Math;->max(II)I
                move-result v1
                invoke-virtual { v0, v1, v2 }, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V
                :done
                nop
            """.trimIndent(),
        )
        pillClass.methods.add(frostedPillHelper)

        colorMethod.replaceInstruction(
            setColorIdx,
            "invoke-static { v$pillThisReg, v$colorArgReg }, ${pillClass.type}->$APPLY_FROSTED_PILL_METHOD(${pillClass.type}I)V",
        )

        // Delegate getOutline(Outline) to GradientDrawable so v0 casts a rounded elevation shadow.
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
            getOutlineMethod.addInstructions(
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

        // -------------------------------------------------------------------------
        // 8. TopToolbarOverlayViewBinder (Lzfh;): neutralize C++ toolbar backdrop
        //    and shadow while keeping VISIBLE intact for scroll handoffs.
        // -------------------------------------------------------------------------
        val topToolbarBinderClass = mutableClassDefBy(TOP_TOOLBAR_VIEW_BINDER)
        var binderMethod: MutableMethod? = null
        var binderJniIdx = -1
        for (method in topToolbarBinderClass.methods) {
            if (method.parameterTypes != listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;") ||
                method.returnType != "V"
            ) {
                continue
            }
            val insns = method.implementation?.instructions ?: continue
            val idx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "LJ/N;" && ref.name == "VFFFIIIIJOOZZZ"
                    }
            }
            if (idx >= 0) {
                binderMethod = method
                binderJniIdx = idx
                break
            }
        }
        val topToolbarBinderMethod = binderMethod
            ?: throw PatchException("LJ/N;->VFFFIIIIJOOZZZ caller not found in $TOP_TOOLBAR_VIEW_BINDER.")

        val binderInsns = topToolbarBinderMethod.implementation?.instructions
            ?: throw PatchException("$TOP_TOOLBAR_VIEW_BINDER.${topToolbarBinderMethod.name} has no implementation.")
        val startReg = (binderInsns[binderJniIdx] as RegisterRangeInstruction).startRegister

        val toolbarBgReg = startReg + 4    // v7: Ligh.e (TOOLBAR_BACKGROUND_COLOR)
        val urlBarColorReg = startReg + 6  // v9: Ligh.f (URL_BAR_COLOR)
        val showShadowReg = startReg + 11  // v14: Ligh.d (SHOW_SHADOW)

        topToolbarBinderMethod.addInstructions(
            binderJniIdx,
            """
                const/16 v$toolbarBgReg, 0x0
                const/16 v$urlBarColorReg, 0x0
                const/16 v$showShadowReg, 0x0
            """.trimIndent(),
        )

        // -------------------------------------------------------------------------
        // 9. TopToolbarOverlayMediator (Lhgh;): hide C++ snapshot only while the
        //    live Android ToolbarControlContainer is visible (r() == 0).
        // -------------------------------------------------------------------------
        val topToolbarMediatorClass = mutableClassDefBy(TOP_TOOLBAR_MEDIATOR)
        val updateVisibilityMethod = topToolbarMediatorClass.methods.firstOrNull {
            it.name == "h" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("h()V not found in $TOP_TOOLBAR_MEDIATOR.")

        updateVisibilityMethod.addInstructions(
            0,
            """
                iget-object v0, p0, Lhgh;->y:Lce2;
                if-eqz v0, :morphe_normal_h
                invoke-virtual { v0 }, Lce2;->r()I
                move-result v0
                if-nez v0, :morphe_normal_h
                iget-object v0, p0, Lhgh;->B:Lorg/chromium/ui/modelutil/PropertyModel;
                sget-object v1, Ligh;->h:Lpjc;
                const/4 v2, 0x0
                invoke-virtual { v0, v1, v2 }, Lorg/chromium/ui/modelutil/PropertyModel;->o(Lpjc;Z)V
                return-void
                :morphe_normal_h
                nop
            """.trimIndent(),
        )

        // -------------------------------------------------------------------------
        // 10. EdgeToEdgeBottomChinSceneLayer (Lpf5;): hide C++ solid bottom chin.
        // -------------------------------------------------------------------------
        val bottomChinClass = mutableClassDefBy(BOTTOM_CHIN_SCENE_LAYER)
        val bottomChinShowing = bottomChinClass.methods.firstOrNull {
            it.name == "o1" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("o1()Z not found in $BOTTOM_CHIN_SCENE_LAYER.")

        bottomChinShowing.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // -------------------------------------------------------------------------
        // 11. TabWebContentsDelegateAndroidImpl: return false for controlsResizeView()
        //     so webpages render edge-to-edge behind the floating pill without
        //     breaking scroll-to-hide height math.
        // -------------------------------------------------------------------------
        val webContentsDelegateClass = mutableClassDefBy(TAB_WEB_CONTENTS_DELEGATE)
        val controlsResizeView = webContentsDelegateClass.methods.firstOrNull {
            it.name == "controlsResizeView" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("controlsResizeView()Z not found in $TAB_WEB_CONTENTS_DELEGATE.")

        controlsResizeView.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
