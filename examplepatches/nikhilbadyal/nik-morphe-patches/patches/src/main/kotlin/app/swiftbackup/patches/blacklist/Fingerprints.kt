package app.swiftbackup.patches.blacklist

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/** Match the normalization boundary, where loading and saving both truncate the blacklist. */
object BlacklistStorageLimitFingerprint : Fingerprint(
    returnType = "Lorg/swiftapps/swiftbackup/blacklist/data/BlacklistData;",
    parameters = listOf("Lorg/swiftapps/swiftbackup/blacklist/data/BlacklistData;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/swiftapps/swiftbackup/blacklist/data/BlacklistData;",
            name = "getItems"
        ),
        literal(100)
    )
)

/** The shared click listener's unique limit message pins the blacklist screen's add-button guard. */
object BlacklistAddLimitFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(literal(100), string(" (100/100)"))
)

/** The per-app overflow menu has its own gate, separate from the blacklist screen's add button. */
object BlacklistAppMenuLimitFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/swiftapps/swiftbackup/blacklist/data/BlacklistData;",
            name = "getItems"
        ),
        literal(100)
    )
)

/** Selection changes enforce the maximum again and refresh the selection counter in the dialog. */
object BlacklistSelectionLimitFingerprint : Fingerprint(
    name = "onClick",
    parameters = listOf("Landroid/content/DialogInterface;", "I", "Z"),
    returnType = "V",
    filters = listOf(literal(100))
)

/**
 * Selection counters: the toolbar count and the initial multi-selection dialog title format
 * "selected/maximum" through Const.p. Exactly two shared callbacks pass it a 100-app maximum.
 */
object BlacklistCounterFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    // Filters match in order: the maximum is loaded before the call (5.1.1 hoists it to the prologue).
    filters = listOf(
        literal(100),
        methodCall(definingClass = "Lorg/swiftapps/swiftbackup/common/Const;", name = "p")
    )
)
