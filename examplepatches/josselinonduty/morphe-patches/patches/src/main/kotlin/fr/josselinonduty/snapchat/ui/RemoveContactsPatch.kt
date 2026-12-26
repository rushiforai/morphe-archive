package fr.josselinonduty.snapchat.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import fr.josselinonduty.shared.prepend
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.core.spoofSignaturePatch

private const val CONTACT_FILTER = "Lfr/josselinonduty/snapchat/ContactFilter;"

// Anchor: the SELECT entry point of the app's SQLite driver (class tagged "SnapSqliteDBDriver"),
// (id, sql, mapper, parameter count, binder). Every Friend query goes through it.
object SqlQueryFingerprint : Fingerprint(
    classFingerprint = Fingerprint(strings = listOf("SnapSqliteDBDriver")),
    returnType = "L",
    parameters = listOf(
        "Ljava/lang/Integer;",
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function1;",
        "I",
        "Lkotlin/jvm/functions/Function1;",
    ),
)

// Shared hook (hidden dependency): rewrites the SQL of every query before it runs, so that the
// accounts chosen by the patches below are never returned by the contact queries.
val contactFilterHookPatch = bytecodePatch {
    compatibleWith(SNAPCHAT)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/snapchat.mpe")

    execute {
        SqlQueryFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p2}, $CONTACT_FILTER->rewrite(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """,
        )
    }
}

/**
 * Removes one account from the contact lists for good (new chat, send to, search...), instead of
 * hiding its row. [mask] is its constant in `ContactFilter`; the account itself (username) and
 * its switch are declared there too.
 */
fun removeContact(mask: Int) = SqlQueryFingerprint.method.prepend(
    """
        const/4 v0, 0x$mask
        invoke-static {v0}, $CONTACT_FILTER->enable(I)V
    """,
)
