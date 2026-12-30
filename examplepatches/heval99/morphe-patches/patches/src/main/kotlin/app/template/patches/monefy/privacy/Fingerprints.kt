package app.template.patches.monefy.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val MONEY_TEXT_VIEW = "Lcom/monefy/widget/MoneyTextView;"
internal const val PIE_GRAPH = "Lcom/monefy/chart/PieGraph;"

// Joins title, separator and formatted amount and sets the text (1.23.7: x). setTitle and setAmount both end here, and it
// is the only place that sets the text of the app's amount views; R8 kept the class name.
internal object SetMoneyTextFingerprint : Fingerprint(
    definingClass = MONEY_TEXT_VIEW,
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;", "Lcom/monefy/service/MoneyAmount;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "concat"),
        methodCall(name = "setText", parameters = listOf("Ljava/lang/CharSequence;")),
    ),
)

// Looks for the slice under the finger (Region.contains), then acts on the action.
internal object ChartTouchFingerprint : Fingerprint(
    definingClass = PIE_GRAPH,
    name = "onTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/Region;", name = "contains", returnType = "Z"),
        methodCall(definingClass = "Landroid/view/MotionEvent;", name = "getAction"),
    ),
)
