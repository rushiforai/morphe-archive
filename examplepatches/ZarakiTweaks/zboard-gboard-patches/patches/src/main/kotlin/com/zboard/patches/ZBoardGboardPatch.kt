package com.zboard.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val LATIN_IME_CLASS =
    "Lcom/android/inputmethod/latin/LatinIME;"
private const val INPUT_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/inputview/InputView;"
private const val SOFT_KEY_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;"
private const val BASIC_POPUP_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;"
private const val SILK_RECT_POPUP_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/popup/SilkRectangularPopupView;"
private const val MATERIAL_RECT_POPUP_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/popup/MaterialRectangularPopupView;"
private const val ACCESS_POINTS_PANEL_CLASS =
    "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;"

private const val KEYBOARD_RUNTIME =
    "Lcom/zboard/extension/runtime/ZBoardKeyboardRuntime;"
private const val MOTION_RUNTIME =
    "Lcom/zboard/extension/motion/ZBoardMotionRuntime;"
private const val POPUP_RUNTIME =
    "Lcom/zboard/extension/motion/ZBoardPopupRuntime;"

@Suppress("unused")
val zBoardUiPatch = patch(
    name = "Z-Board UI & Glass",
    description = "Z-Board frosted glass backdrop blur, luminous top/bottom contour glow, rounded top corners, seamless gesture bar, dynamic Monet Enter accent, Z-Board outline icons, minimal monochrome key popups, full sub-panel styling, glitch fixes, and the Z-Board Tweaks settings page. If stacking with jasonwu1994/Gboard-patches, disable its Frosted Glass & Rounded Panel patches.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    dependsOn(zBoardSettingsResourcePatch)

    extendWith("extensions/zboard-extension.mpe")

    execute {
        // 1. InputView lifecycle hooks (live backdrop blur, contour glow, keycaps, Monet Enter, seamless nav)
        val inputView = mutableClassDefBy(INPUT_VIEW_CLASS)
        hookOrAddOverride(
            targetClass = inputView,
            methodName = "onAttachedToWindow",
            parameterTypes = emptyList(),
            accessFlags = AccessFlags.PROTECTED.value,
            registerCount = 1,
            superCall = { superType -> "invoke-super {p0}, $superType->onAttachedToWindow()V" },
            hookInvocation = "invoke-static {p0}, $KEYBOARD_RUNTIME->onInputViewAttached(Landroid/view/View;)V",
            hookBeforeSuper = false,
        )
        hookOrAddOverride(
            targetClass = inputView,
            methodName = "onDetachedFromWindow",
            parameterTypes = emptyList(),
            accessFlags = AccessFlags.PROTECTED.value,
            registerCount = 1,
            superCall = { superType -> "invoke-super {p0}, $superType->onDetachedFromWindow()V" },
            hookInvocation = "invoke-static {p0}, $KEYBOARD_RUNTIME->onInputViewDetached(Landroid/view/View;)V",
            hookBeforeSuper = true,
        )
        hookOrAddOverride(
            targetClass = inputView,
            methodName = "onWindowVisibilityChanged",
            parameterTypes = listOf("I"),
            accessFlags = AccessFlags.PROTECTED.value,
            registerCount = 2,
            superCall = { superType -> "invoke-super {p0, p1}, $superType->onWindowVisibilityChanged(I)V" },
            hookInvocation = "invoke-static {p0, p1}, $KEYBOARD_RUNTIME->onInputViewWindowVisibilityChanged(Landroid/view/View;I)V",
            hookBeforeSuper = false,
        )
        hookOrAddBooleanOverride(
            targetClass = inputView,
            methodName = "dispatchTouchEvent",
            parameterTypes = listOf("Landroid/view/MotionEvent;"),
            accessFlags = AccessFlags.PUBLIC.value,
            registerCount = 3,
            superCall = { superType -> "invoke-super {p0, p1}, $superType->dispatchTouchEvent(Landroid/view/MotionEvent;)Z" },
            hookInvocation = "invoke-static {p0, p1}, $MOTION_RUNTIME->onInputViewTouchEvent(Landroid/view/View;Landroid/view/MotionEvent;)V",
        )

        // 2. SoftKeyView touch & press hooks (120fps spring squeeze, AGSL fingertip spotlight, O-Haptics 490)
        val softKeyView = mutableClassDefBy(SOFT_KEY_VIEW_CLASS)
        hookOrAddOverride(
            targetClass = softKeyView,
            methodName = "setPressed",
            parameterTypes = listOf("Z"),
            accessFlags = AccessFlags.PUBLIC.value,
            registerCount = 2,
            superCall = { superType -> "invoke-super {p0, p1}, $superType->setPressed(Z)V" },
            hookInvocation = "invoke-static {p0, p1}, $MOTION_RUNTIME->onKeyPressedChanged(Landroid/view/View;Z)V",
            hookBeforeSuper = false,
        )
        hookOrAddOverride(
            targetClass = softKeyView,
            methodName = "drawableHotspotChanged",
            parameterTypes = listOf("F", "F"),
            accessFlags = AccessFlags.PUBLIC.value,
            registerCount = 3,
            superCall = { superType -> "invoke-super {p0, p1, p2}, $superType->drawableHotspotChanged(FF)V" },
            hookInvocation = "invoke-static {p0, p1, p2}, $MOTION_RUNTIME->onKeyHotspotChanged(Landroid/view/View;FF)V",
            hookBeforeSuper = false,
        )

        // 3. PopupView hooks (minimal monochrome key preview popups and frosted multi-choice strips)
        for (popupClassName in listOf(BASIC_POPUP_VIEW_CLASS, SILK_RECT_POPUP_VIEW_CLASS, MATERIAL_RECT_POPUP_VIEW_CLASS)) {
            val popupView = mutableClassDefBy(popupClassName)
            hookOrAddOverride(
                targetClass = popupView,
                methodName = "onAttachedToWindow",
                parameterTypes = emptyList(),
                accessFlags = AccessFlags.PROTECTED.value,
                registerCount = 1,
                superCall = { superType -> "invoke-super {p0}, $superType->onAttachedToWindow()V" },
                hookInvocation = "invoke-static {p0}, $POPUP_RUNTIME->onPopupAttached(Landroid/view/View;)V",
                hookBeforeSuper = false,
            )
            hookOrAddOverride(
                targetClass = popupView,
                methodName = "onVisibilityChanged",
                parameterTypes = listOf("Landroid/view/View;", "I"),
                accessFlags = AccessFlags.PROTECTED.value,
                registerCount = 3,
                superCall = { superType -> "invoke-super {p0, p1, p2}, $superType->onVisibilityChanged(Landroid/view/View;I)V" },
                hookInvocation = "invoke-static {p0, p2}, $POPUP_RUNTIME->onPopupVisibilityChanged(Landroid/view/View;I)V",
                hookBeforeSuper = false,
            )
        }

        // 4. AccessPointsPanelV2 hooks (Toolbox overflow menu: Settings, Sticker, GIF, Theme, One-handed, Text editing)
        val panelClass = mutableClassDefBy(ACCESS_POINTS_PANEL_CLASS)
        hookOrAddOverride(
            targetClass = panelClass,
            methodName = "onAttachedToWindow",
            parameterTypes = emptyList(),
            accessFlags = AccessFlags.PROTECTED.value,
            registerCount = 1,
            superCall = { superType -> "invoke-super {p0}, $superType->onAttachedToWindow()V" },
            hookInvocation = "invoke-static {p0}, $KEYBOARD_RUNTIME->onAccessPointsPanelAttached(Landroid/view/View;)V",
            hookBeforeSuper = false,
        )
        hookOrAddOverride(
            targetClass = panelClass,
            methodName = "onVisibilityChanged",
            parameterTypes = listOf("Landroid/view/View;", "I"),
            accessFlags = AccessFlags.PROTECTED.value,
            registerCount = 3,
            superCall = { superType -> "invoke-super {p0, p1, p2}, $superType->onVisibilityChanged(Landroid/view/View;I)V" },
            hookInvocation = "invoke-static {p0, p2}, $KEYBOARD_RUNTIME->onAccessPointsPanelVisibilityChanged(Landroid/view/View;I)V",
            hookBeforeSuper = false,
        )
        // 5. Hook concrete InputMethodService implementation (e.g. Lpki; in 18.8.3) without
        // overriding final methods on LatinIME.
        var imeClass: MutableClass? = mutableClassDefBy(LATIN_IME_CLASS)
        while (imeClass != null) {
            if (imeClass.methods.any { it.name == "onStartInputView" }) break
            val sup = imeClass.superclass ?: break
            if (sup == "Landroid/inputmethodservice/InputMethodService;") break
            imeClass = mutableClassDefBy(sup)
        }
        if (imeClass != null && imeClass.methods.any { it.name == "onStartInputView" }) {
            hookOrAddOverride(
                targetClass = imeClass,
                methodName = "onStartInputView",
                parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
                accessFlags = AccessFlags.PUBLIC.value,
                registerCount = 3,
                superCall = { superType -> "invoke-super {p0, p1, p2}, $superType->onStartInputView(Landroid/view/inputmethod/EditorInfo;Z)V" },
                hookInvocation = "invoke-static {p0, p1}, $KEYBOARD_RUNTIME->onServiceStartInputView(Landroid/inputmethodservice/InputMethodService;Landroid/view/inputmethod/EditorInfo;)V",
                hookBeforeSuper = false,
            )
            hookOrAddOverride(
                targetClass = imeClass,
                methodName = "onUpdateSelection",
                parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
                accessFlags = AccessFlags.PUBLIC.value,
                registerCount = 7,
                superCall = { superType -> "invoke-super/range {p0 .. p6}, $superType->onUpdateSelection(IIIIII)V" },
                hookInvocation = "invoke-static {p0}, $KEYBOARD_RUNTIME->onServiceUpdateSelection(Landroid/inputmethodservice/InputMethodService;)V",
                hookBeforeSuper = false,
            )
            hookOrAddOverride(
                targetClass = imeClass,
                methodName = "onFinishInputView",
                parameterTypes = listOf("Z"),
                accessFlags = AccessFlags.PUBLIC.value,
                registerCount = 2,
                superCall = { superType -> "invoke-super {p0, p1}, $superType->onFinishInputView(Z)V" },
                hookInvocation = "invoke-static {}, $KEYBOARD_RUNTIME->onServiceFinishInputView()V",
                hookBeforeSuper = false,
            )
        }
    }
}

private fun hookOrAddOverride(
    targetClass: MutableClass,
    methodName: String,
    parameterTypes: List<String>,
    accessFlags: Int,
    registerCount: Int,
    superCall: (String) -> String,
    hookInvocation: String,
    hookBeforeSuper: Boolean,
) {
    val existing = targetClass.methods.firstOrNull {
        it.name == methodName && it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == parameterTypes
    }
    if (existing != null) {
        existing.addInstructions(0, hookInvocation)
        return
    }

    val superType = targetClass.superclass
        ?: error("Class ${targetClass.type} has no superclass")
    val body = if (hookBeforeSuper) {
        """
            $hookInvocation
            ${superCall(superType)}
            return-void
        """.trimIndent()
    } else {
        """
            ${superCall(superType)}
            $hookInvocation
            return-void
        """.trimIndent()
    }

    val method = ImmutableMethod(
        targetClass.type,
        methodName,
        parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
        "V",
        accessFlags,
        emptySet(),
        emptySet(),
        ImmutableMethodImplementation(
            registerCount,
            emptyList(),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()

    method.addInstructions(0, body)
    targetClass.methods.add(method)
}

private fun hookOrAddBooleanOverride(
    targetClass: MutableClass,
    methodName: String,
    parameterTypes: List<String>,
    accessFlags: Int,
    registerCount: Int,
    superCall: (String) -> String,
    hookInvocation: String,
) {
    val existing = targetClass.methods.firstOrNull {
        it.name == methodName && it.returnType == "Z" && it.parameterTypes.map { p -> p.toString() } == parameterTypes
    }
    if (existing != null) {
        existing.addInstructions(0, hookInvocation)
        return
    }

    val superType = targetClass.superclass
        ?: error("Class ${targetClass.type} has no superclass")
    val body = """
        $hookInvocation
        ${superCall(superType)}
        move-result v0
        return v0
    """.trimIndent()

    val method = ImmutableMethod(
        targetClass.type,
        methodName,
        parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
        "Z",
        accessFlags,
        emptySet(),
        emptySet(),
        ImmutableMethodImplementation(
            registerCount,
            emptyList(),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()

    method.addInstructions(0, body)
    targetClass.methods.add(method)
}
