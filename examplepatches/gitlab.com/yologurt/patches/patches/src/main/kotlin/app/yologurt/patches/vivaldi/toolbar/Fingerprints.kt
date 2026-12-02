package app.yologurt.patches.vivaldi.toolbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val OPTIONAL_BUTTON_VIEW_CLASS =
    "Lorg/chromium/chrome/browser/toolbar/optional_button/OptionalButtonView;"

internal const val PANEL_BUTTON_CLASS = "Lorg/vivaldi/browser/toolbar/PanelButton;"

/**
 * Constructor of the address bar button that shows "New tab" (+) and other actions.
 * Its first dimension lookup is the width of the button (52 dp).
 */
internal object OptionalButtonViewConstructorFingerprint : Fingerprint(
    definingClass = OPTIONAL_BUTTON_VIEW_CLASS,
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    filters = listOf(
        methodCall(definingClass = "this", parameters = listOf("I"), returnType = "I"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(definingClass = "this", type = "I", opcode = Opcode.IPUT, location = MatchAfterImmediately()),
    )
)

internal object OptionalButtonViewOnFinishInflateFingerprint : Fingerprint(
    definingClass = OPTIONAL_BUTTON_VIEW_CLASS,
    name = "onFinishInflate",
    returnType = "V",
    parameters = listOf(),
)
