package app.logm1lo.patches.mtools.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * Common.E() — the single premium gate. Body is `return j() >= 2;` where j() reads the
 * stored license status. Every Pro feature is behind `if (Common.E()) { run } else { show
 * lock }` (32 call sites across the card/sniffer/store fragments). Forcing it to return true
 * unlocks all gated features. Disambiguated from the other no-arg boolean statics in Common
 * (F/G/H/J...) by the invoke-static call to Common.j()I.
 */
internal object MToolsPremiumGateFingerprint : Fingerprint(
    definingClass = "Ltk/toolkeys/mtools/Common;",
    name = "E",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Ltk/toolkeys/mtools/Common;",
            name = "j",
            returnType = "I",
            parameters = listOf(),
        ),
    ),
)

/**
 * ac.s.b() — the Java signature/tamper check. Compares the app's own signing-cert SHA-1
 * (field b) against the expected value (field c) via String.equals. MainActivity.onCreate
 * calls finish() when both b() checks fail, so a re-signed APK closes on launch. Forcing b()
 * to return true passes the tamper guard. Disambiguated from the other methods in ac.s by the
 * String.equals(Object)Z call (only b() uses it).
 */
internal object MToolsSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lac/s;",
    name = "b",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Ljava/lang/String;",
            name = "equals",
            returnType = "Z",
            parameters = listOf("Ljava/lang/Object;"),
        ),
    ),
)

/**
 * MainActivity.initAnnouncementDialog(HashMap) — builds the server-driven announcement popup
 * and stores it in the static announcementDialog field. For a re-signed APK the server returns
 * status "3" ("unverified version"), whose dialog button calls Activity.finish() and force-closes
 * the app on every launch. This method is the only writer of announcementDialog, and the show
 * path only runs when the field is non-null, so no-op'ing it leaves the field null and the popup
 * (including the forced-exit one) never appears. No other feature depends on it.
 */
internal object MToolsAnnouncementDialogFingerprint : Fingerprint(
    definingClass = "Ltk/toolkeys/mtools/MainActivity;",
    name = "initAnnouncementDialog",
    returnType = "V",
    parameters = listOf("Ljava/util/HashMap;"),
)
