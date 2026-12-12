package dev.jason.gboardpatches.patches.gboard.features.expressivelook

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val EXPRESSIVE_LOOK_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.expressive_look"

/**
 * 18.8.3 TopRoundedKeyboard.applyOutline (Lrfo;->t)
 * Hooks the keyboard outline application to style header keys.
 */
private const val TOP_ROUNDED_KEYBOARD = "Lrfo;"
private const val APPLY_OUTLINE_SIG = "(Lqgi;Landroid/view/View;)V"

/**
 * 18.8.3 WidgetSoftKeyboardView.onLayout (WidgetSoftKeyboardView;->onLayout)
 * Hooks companion widget layout for expressive styling.
 */
private const val WIDGET_SOFT_KEYBOARD_VIEW = "Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;"
private const val ON_LAYOUT_SIG = "(ZIIII)V"

/**
 * 18.8.3 SoftKeyView.setPressed (SoftKeyView;->setPressed)
 * Hooks key press state for spring animation and scale effects.
 */
private const val SOFT_KEY_VIEW = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;"
private const val SET_PRESSED_SIG = "(Z)V"

/**
 * 18.8.3 BasicPopupView.show (BasicPopupView;->show)
 * Hooks popup view display for entrance physics.
 */
private const val BASIC_POPUP_VIEW = "Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;"
private const val SHOW_SIG = "(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[IZ)V"

private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/expressivelook/GboardExpressiveLookRuntime;"

/**
 * Declares the feature marker for the Expressive Look patch.
 */
internal val gboardExpressiveLookManifestPatch = resourcePatch(
    description = "Mark the Material 3 Expressive Look feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        applyFeatureMarker(EXPRESSIVE_LOOK_FEATURE_MARKER)
    }
}

/**
 * Bytecode hooks for Material 3 Expressive Look (M3 Expressive sunburst/4-leaf clover
 * toolbar + spring physics). Distinct from GboardExpressiveKeyboardPatch which handles
 * font/color styling at SoftKey bind.
 */
internal val gboardExpressiveLookBytecodePatch = bytecodePatch(
    description = "Material 3 Expressive Look: toolbar wave animation, spring key press, popup physics.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        // Hook 1: TopRoundedKeyboard.applyOutline (Lrfo;->t)
        val topRoundedKeyboard = mutableClass(TOP_ROUNDED_KEYBOARD)
        val applyOutline = topRoundedKeyboard.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == "Lqgi;" &&
                method.parameterTypes[1].toString() == "Landroid/view/View;" &&
                method.implementation != null
        } ?: error("Expected TopRoundedKeyboard.applyOutline in $TOP_ROUNDED_KEYBOARD.")

        if (!applyOutline.callsRuntime("onKeyboardView")) {
            applyOutline.addInstructions(
                0,
                "invoke-static {p2}, $HELPER_CLASS->onKeyboardView(Landroid/view/View;)V",
            )
        }
        check(applyOutline.callsRuntime("onKeyboardView")) {
            "TopRoundedKeyboard applyOutline hook was not installed."
        }

        // Hook 2: WidgetSoftKeyboardView.onLayout
        val widgetKeyboardView = mutableClass(WIDGET_SOFT_KEYBOARD_VIEW)
        val onLayout = widgetKeyboardView.methods.firstOrNull { method ->
            method.name == "onLayout" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 5 &&
                method.parameterTypes[0].toString() == "Z" &&
                method.parameterTypes[1].toString() == "I" &&
                method.parameterTypes[2].toString() == "I" &&
                method.parameterTypes[3].toString() == "I" &&
                method.parameterTypes[4].toString() == "I" &&
                method.implementation != null
        } ?: error("Expected WidgetSoftKeyboardView.onLayout in $WIDGET_SOFT_KEYBOARD_VIEW.")

        if (!onLayout.callsRuntime("onCompanionWidget")) {
            onLayout.addInstructions(
                0,
                "invoke-static {p0}, $HELPER_CLASS->onCompanionWidget(Landroid/view/View;)V",
            )
        }
        check(onLayout.callsRuntime("onCompanionWidget")) {
            "WidgetSoftKeyboardView onLayout hook was not installed."
        }

        // Hook 3: SoftKeyView.setPressed (add/override)
        val softKeyView = mutableClass(SOFT_KEY_VIEW)
        val setPressed = softKeyView.methods.firstOrNull { method ->
            method.name == "setPressed" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Z" &&
                method.implementation != null
        } ?: error("Expected SoftKeyView.setPressed in $SOFT_KEY_VIEW.")

        if (!setPressed.callsRuntime("onSoftKeyPressed")) {
            // Find the super.setPressed call
            val superCallIndex = setPressed.instructions.indexOfFirst { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference != null && reference.name == "setPressed" && reference.definingClass != SOFT_KEY_VIEW
            }
            val insertIndex = if (superCallIndex >= 0) superCallIndex + 1 else 0
            setPressed.addInstructions(
                insertIndex,
                "invoke-static {p0, p1}, $HELPER_CLASS->onSoftKeyPressed(Landroid/view/View;Z)V",
            )
        }
        check(setPressed.callsRuntime("onSoftKeyPressed")) {
            "SoftKeyView setPressed hook was not installed."
        }

        // Hook 4: BasicPopupView.show
        val basicPopupView = mutableClass(BASIC_POPUP_VIEW)
        val showPopup = basicPopupView.methods.firstOrNull { method ->
            method.name == "show" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 7 &&
                method.parameterTypes[0].toString() == "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;" &&
                method.parameterTypes[1].toString() == "Landroid/view/View;" &&
                method.parameterTypes[2].toString() == "F" &&
                method.parameterTypes[3].toString() == "F" &&
                method.parameterTypes[4].toString() == "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;" &&
                method.parameterTypes[5].toString() == "[I" &&
                method.parameterTypes[6].toString() == "Z" &&
                method.implementation != null
        } ?: error("Expected BasicPopupView.show in $BASIC_POPUP_VIEW.")

        if (!showPopup.callsRuntime("onPopupView")) {
            showPopup.addInstructions(
                0,
                "invoke-static {p1}, $HELPER_CLASS->onPopupView(Landroid/view/View;)V",
            )
        }
        check(showPopup.callsRuntime("onPopupView")) {
            "BasicPopupView show hook was not installed."
        }
    }
}

@Suppress("unused")
val gboardExpressiveLookPatch = bytecodePatch(
    name = "Material 3 Expressive Look",
    description = "M3 Expressive sunburst/4-leaf clover toolbar + spring physics. Styles header keys, companion widget, key press scale, and popup entrance.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardExpressiveLookManifestPatch,
        gboardExpressiveLookBytecodePatch,
    )
}

private fun MutableMethod.callsRuntime(name: String): Boolean =
    instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == HELPER_CLASS && reference.name == name
    }