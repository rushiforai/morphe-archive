package app.aqua.patches.gboard

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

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
    "Ldev/coloros17/gboard/extension/runtime/ColorOs17KeyboardRuntime;"
private const val MOTION_RUNTIME =
    "Ldev/coloros17/gboard/extension/motion/ColorOs17MotionRuntime;"
private const val POPUP_RUNTIME =
    "Ldev/coloros17/gboard/extension/motion/ColorOs17PopupRuntime;"

@Suppress("unused")
val colorOs17UiPatch = patch(
    name = "ColorOS 17 UI & Glass",
    description = "Transforms Gboard with ColorOS 17 frosted glass backdrop blur, luminous top/bottom contour glow, dynamic wallpaper Monet Enter accent, 120fps spring key press & neighbor glow animations, minimal monochrome key popups, ColorOS icons & typography, full sub-panel glass theming, optional O-Haptics, and a live customization screen. Works standalone or stacked alongside jasonwu1994/Gboard-patches.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    dependsOn(colorOs17SettingsResourcePatch, gboardAquaExtensionPatch)

    execute {
        // 1. InputView lifecycle hooks (live backdrop blur, contour glow, keycaps, Monet Enter, seamless nav)
        // Resolve each lifecycle method independently across LatinIME's base classes.
        val hooks = mutableMapOf(
            "requestHideSelf(I)V" to "onEditorFinishing",
            "onFinishInputView(Z)V" to "onEditorFinishing",
            "onFinishInput()V" to "onEditorFinishing",
            "onStartInputView(Landroid/view/inputmethod/EditorInfo;Z)V" to "onInputEditor",
            "onWindowShown()V" to "onEditorStarted",
        )
        var imeType = "Lcom/android/inputmethod/latin/LatinIME;"
        while (hooks.isNotEmpty() && imeType != "Landroid/inputmethodservice/InputMethodService;") {
            if (classDefByOrNull { it.type == imeType } == null) break
            val ime = mutableClassDefBy(imeType)
            for (method in ime.methods) {
                if (method.implementation == null) continue
                val signature = method.name + "(" + method.parameterTypes.joinToString("") + ")" + method.returnType
                val callback = hooks.remove(signature) ?: continue
                val instruction = if (callback == "onInputEditor") {
                    "invoke-static/range {p1 .. p1}, $KEYBOARD_RUNTIME->onInputEditor(Landroid/view/inputmethod/EditorInfo;)V"
                } else {
                    "invoke-static {}, $KEYBOARD_RUNTIME->$callback()V"
                }
                method.addInstructions(0, instruction)
            }
            imeType = ime.superclass ?: break
        }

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
