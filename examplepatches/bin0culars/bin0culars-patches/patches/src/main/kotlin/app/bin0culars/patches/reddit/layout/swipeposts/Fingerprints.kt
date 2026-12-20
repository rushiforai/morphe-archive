package app.bin0culars.patches.reddit.layout.swipeposts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/SwipePostsPatch;"

object FeedCardClickFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "post_a11y_long_click_label_more_actions"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf(
                "L",
                "L",
                "L",
                "Z",
                "Ljava/lang/String;",
                "L",
                "Ljava/lang/String;",
                "Lkotlin/jvm/functions/Function0;",
                "Lkotlin/jvm/functions/Function0;",
                "I",
            ),
            returnType = "L",
        ),
    ),
)

object DraggableModifierFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    parameters = listOf(
        "L",
        "L",
        "Landroidx/compose/foundation/gestures/Orientation;",
        "Z",
        "L",
        "Z",
        "L",
        "L",
        "Z",
        "I",
    ),
    custom = { _, classDef ->
        classDef.type.startsWith("Landroidx/compose/foundation/gestures/")
    },
)

object HiddenPostRowFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Lcom/reddit/feeds/ui/events/PostHidden;",
            type = "Lcom/reddit/feeds/ui/events/PostHiddenSource;",
        ),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT_RANGE,
            name = "<init>",
            parameters = listOf(
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Z",
                "L",
                "Z",
                "L",
                "Lcom/reddit/feeds/ui/events/PostHiddenSource;",
                "L",
                "L",
                "Z",
            ),
        ),
    ),
)
