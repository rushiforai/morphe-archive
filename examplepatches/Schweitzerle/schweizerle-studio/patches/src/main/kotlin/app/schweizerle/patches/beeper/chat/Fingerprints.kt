package app.schweizerle.patches.beeper.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

private const val MESSAGE_PACKAGE = "Lcom/beeper/conversation/ui/components/message/"
private const val REPLY_ICON = 0x7f080216L

/** Float bits of 10/11, the share of the pull at which Beeper shows the reply icon. */
internal const val REPLY_THRESHOLD_BITS = 0x3f68ba2fL

/** Date of a chat: (date, time, neighbours, modifier, inner modifier, floating, composer, flags, defaults). */
internal object DatePillFingerprint : Fingerprint(
    definingClass = "Luki;",
    returnType = "V",
    filters = listOf(
        methodCall(smali = "Lx38;->c(JLr7c;Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;"),
        methodCall(smali = "Lzjh;->h(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;"),
    ),
    custom = { method, _ ->
        method.name == "a" && method.parameterTypes.take(2).all { it.toString() == "Ljava/lang/String;" }
    },
)

/** Text of the date above the chat for the message at the top of the screen. */
internal object StickyDateFingerprint : Fingerprint(
    definingClass = "${MESSAGE_PACKAGE}a;",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lmx2;", "Landroid/content/Context;", "Lfb3;"),
    custom = { method, _ -> method.name == "P" },
)

/** The row with "Unread messages" between two lines. */
internal object UnreadLineFingerprint : Fingerprint(
    definingClass = "Lg8e;",
    filters = listOf(
        methodCall(smali = "Landroidx/compose/foundation/layout/b;->i(Landroidx/compose/ui/Modifier;FFI)Landroidx/compose/ui/Modifier;"),
        methodCall(smali = "Lnlb;->a(Ltz;Llf;Lqg2;I)Lolb;"),
    ),
    custom = { method, _ -> method.name == "invoke" },
)

/** Draws the reply icon beside a message that is pulled aside. Its size is set right after the icon is loaded. */
internal object ReplyIconFingerprint : Fingerprint(
    definingClass = "Lne2;",
    filters = listOf(
        literal(REPLY_ICON),
        methodCall(smali = "Landroidx/compose/foundation/layout/b;->o(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;"),
    ),
    custom = { method, _ -> method.name == "invoke" },
)

/** The two variants of a message's layout. Both compare the pull with the threshold of the icon. */
internal class ReplyProgressFingerprint(variant: Int) : Fingerprint(
    definingClass = "${MESSAGE_PACKAGE}ConversationMessageKt\$ConversationMessage-ME7Oeuc\$\$inlined\$ConstraintLayout\$$variant;",
    filters = listOf(literal(REPLY_THRESHOLD_BITS)),
    custom = { method, _ -> method.name == "invoke" },
)
