package app.zaxor.patches.maps.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * The "Sign in" pill's click case, inside the same kind of shared,
 * switch-dispatched onClick(View) as the legacy profile-click case above.
 * Confirmed live via Frida: the tap reaches the pill wrapper's own
 * performClick(), which funnels into GMS connection plumbing that gets no
 * real provider and silently does nothing. This span covers only that
 * three-instruction tail (cast the already-resolved view, click it, return);
 * whatever loads the view before the cast is untouched.
 */
internal object SignInClickFingerprint : Fingerprint(
    name = "onClick",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        checkCast("Lbrav;"),
        methodCall(
            definingClass = "Lbrav;",
            name = "performClick",
            opcode = Opcode.INVOKE_VIRTUAL,
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)

/** 26.47 renamed the pill view class to `brjb`; the case lives in the shared switch lambda. */
internal object SignInClickFingerprint2647 : Fingerprint(
    name = "onClick",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        checkCast("Lbrjb;"),
        methodCall(
            definingClass = "Lbrjb;",
            name = "performClick",
            opcode = Opcode.INVOKE_VIRTUAL,
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)

/** 26.49 renamed the pill view class to `brle`; the case lives in `bhtf.onClick`. */
internal object SignInClickFingerprint2649 : Fingerprint(
    name = "onClick",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        checkCast("Lbrle;"),
        methodCall(
            definingClass = "Lbrle;",
            name = "performClick",
            opcode = Opcode.INVOKE_VIRTUAL,
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)
