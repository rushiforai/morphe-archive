package app.schweizerle.patches.beeper.chatlist

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val OBJECT = "Ljava/lang/Object;"

/**
 * Composable of one row of the chat list. It builds the avatar slot as a lambda that gets the
 * chat and its avatar URL, then calls the shared list item composable with the row's background
 * color as its first argument.
 */
internal object ChatRowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        // new AvatarSlotLambda(chat, avatarUrl, ..., variant)
        methodCall(
            name = "<init>",
            parameters = List(6) { OBJECT } + "I",
            opcode = Opcode.INVOKE_DIRECT_RANGE,
        ),
        // ListItem(containerColor, leading, ...)
        methodCall(
            definingClass = "Lcom/beeper/compose/listitems/",
            returnType = "V",
            opcode = Opcode.INVOKE_STATIC_RANGE,
        ),
    ),
    custom = { method, _ ->
        method.parameterTypes.firstOrNull()?.toString()?.startsWith("L") == true &&
            method.parameterTypes.getOrNull(1)?.toString() == "Ljava/lang/String;"
    },
)

/**
 * Compose's canvas wrapper: drawRect(left, top, right, bottom, paint). It converts the paint and
 * calls the framework canvas. Every rectangle of the app, row backgrounds included, goes through it.
 */
internal object ComposeDrawRectFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F", "F", "F", "F", "L"),
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V"),
    ),
)

/** Compose's canvas wrapper: drawLine(start, end, paint), with both points packed into longs. */
internal object ComposeDrawLineFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("J", "J", "L"),
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V"),
    ),
)

/** Compose's canvas wrapper: drawRoundRect(left, top, right, bottom, radiusX, radiusY, paint). */
internal object ComposeDrawRoundRectFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F", "F", "F", "F", "F", "F", "L"),
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V"),
    ),
)

/** Compose's canvas wrapper: drawCircle(radius, center, paint), with the centre packed into a long. */
internal object ComposeDrawCircleFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F", "J", "L"),
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V"),
    ),
)

/**
 * Compose's canvas wrapper: drawPath(path, paint). Generic shapes such as message bubbles go
 * through it. Only the class that also has the drawCircle(radius, center, paint) wrapper counts.
 */
internal object ComposeDrawPathFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L"),
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V"),
    ),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            method.returnType == "V" &&
                method.parameterTypes.map { it.toString().take(1) } == listOf("F", "J", "L")
        }
    },
)

/** Only the idle branch of Beeper 4.64's SwipeToDismissBox background. */
internal object InboxSwipeFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(literal(-613187453L), literal(-1828904068L)),
    custom = { method, _ ->
        method.parameterTypes.take(2).map { it.toString() } ==
            List(2) { "Landroidx/compose/material3/SwipeToDismissBoxValue;" }
    },
)

/** Active space, outside the animated content that may also compose a previous inbox. */
internal object ActiveInboxFingerprint : Fingerprint(
    definingClass = "Lcom/beeper/inbox4/ui/a;",
    returnType = "V",
    parameters = listOf("Ls0a;", "Lqg2;", "I"),
    filters = listOf(methodCall(smali = "Lbk6;->a(Lvj6;)Landroidx/compose/foundation/lazy/b;")),
    custom = { method, _ -> method.name == "H" },
)

internal object InboxTouchFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/platform/AndroidComposeView;",
    parameters = listOf("Landroid/view/MotionEvent;"),
    returnType = "Z",
    custom = { method, _ -> method.name == "dispatchTouchEvent" },
)

// The shared container of Beeper's clickable and informational preference rows.
internal object PreferenceSurfaceFingerprint : Fingerprint(
    definingClass = "Lcom/beeper/chat/booper/settings/g;",
    returnType = "V",
    parameters = listOf("Landroidx/compose/ui/Modifier;", "Lxkb;", "Ltd5;", "F",
        "Landroidx/compose/runtime/internal/a;", "Lqg2;", "I", "I"),
    custom = { method, _ -> method.name == "s" },
)

// Resolved containerColor captured by Material's popup content lambda, including explicit colours.
internal object DropdownSurfaceFingerprint : Fingerprint(
    definingClass = "Lsl;",
    returnType = "V",
    filters = listOf(
        methodCall(
            smali = "Lpl;-><init>(Landroidx/compose/ui/Modifier;Lyb9;Ltb9;Ltsb;Lr7c;JFLandroidx/compose/runtime/internal/a;)V",
            opcode = Opcode.INVOKE_DIRECT_RANGE,
        ),
    ),
)

// The inbox title menu and other Beeper-owned popovers use a separate surface.
internal object BeeperPopupFingerprint : Fingerprint(
    definingClass = "Lzii;",
    returnType = "V",
    parameters = listOf("Landroidx/compose/ui/Modifier;", "Z", "Lvd5;", "F", "F", "F",
        "Landroidx/compose/runtime/internal/a;", "Lqg2;", "I", "I"),
    custom = { method, _ -> method.name == "a" },
)

// Three dropdowns add a second opaque background inside the Material container.
internal class DropdownCoverFingerprint(owner: String) : Fingerprint(
    definingClass = owner,
    filters = listOf(
        methodCall(
            smali = "Lsl;->a(ZLtd5;Landroidx/compose/ui/Modifier;JLtsb;Lkka;Lr7c;JFLandroidx/compose/runtime/internal/a;Lqg2;II)V",
        ),
    ),
    custom = { method, _ -> method.name == "invoke" },
)
