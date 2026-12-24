package app.streetview.patches.profile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * `sxz.a(Optional)` is the account observer of the "your content" profile tab (`syf`).
 * When no account is signed in, it sets the full-screen `content_scrim` view to VISIBLE (0),
 * which intercepts every tap on the local Photo Sphere cards and only shows a "sign in" toast.
 *
 * The second `Lsyf;->ao` read is the signed-out branch:
 *
 *     iget-object p1, v0, Lsyf;->ao:Landroid/view/View;
 *     const/4 v0, 0x0
 *     invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V
 */
object SignedOutProfileScrimObserverFingerprint : Fingerprint(
    definingClass = "Lsxz;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lsyf;",
            name = "ao",
            type = "Landroid/view/View;"
        ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lsyf;",
            name = "ao",
            type = "Landroid/view/View;"
        ),
        opcode(Opcode.CONST_4),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setVisibility",
            parameters = listOf("I"),
            returnType = "V"
        )
    )
)

/**
 * `syf.o()` also shows the `content_scrim` when local items exist and the account Optional is
 * empty. This is the second `Lsyf;->ao` read in that method; the following call uses v6 (0,
 * VISIBLE) instead of v7 (8, GONE).
 */
object LocalItemsProfileScrimFingerprint : Fingerprint(
    definingClass = "Lsyf;",
    name = "o",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lsyf;",
            name = "ao",
            type = "Landroid/view/View;"
        ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lsyf;",
            name = "ao",
            type = "Landroid/view/View;"
        ),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setVisibility",
            parameters = listOf("I"),
            returnType = "V"
        )
    )
)
