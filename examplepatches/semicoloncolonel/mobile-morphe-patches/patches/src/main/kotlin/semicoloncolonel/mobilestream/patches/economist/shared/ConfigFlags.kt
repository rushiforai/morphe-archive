package semicoloncolonel.mobilestream.patches.economist.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.hasSignature
import semicoloncolonel.mobilestream.patches.shared.misc.prependGate

// ─────────────────────────────────────────────────────────────────────────────
// The Economist 4.114.0 switches its features with remote flags, all named in
// one enum, RemoteConfigKey. Its id (getId()) is the flag's name on the
// server, such as "ads_articles_enabled".
//
// Every boolean read goes through two layers:
//   1. The local override map (the in-app debug flag menu), a method that
//      takes a key and returns a Boolean, or null when there is no override.
//      The app's config service asks it first.
//   2. The remote config services (Amplitude Experiment and Firebase Remote
//      Config), each with g(key): Boolean and c(key, default): Boolean, plus
//      h(key): String for JSON and text flags.
//
// The patches put a check at the top of each of these readers, so a listed
// flag reads as off (or, for a text flag, as the patch's value) wherever the
// app reads it. Every other flag is read as usual.
// ─────────────────────────────────────────────────────────────────────────────

internal const val ECONOMIST_FLAGS = "Lsemicoloncolonel/mobilestream/extension/economist/EconomistFlags;"
private const val KEY = "Lcom/economist/liskov/core/config/remoteconfig/RemoteConfigKey;"
private const val GET_ID = "$KEY->getId()Ljava/lang/String;"

internal object LocalFlagOverrideFingerprint : Fingerprint(
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(KEY),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("key"),
)

// An instance method with code and a free register for the check. A reader
// without one (a plain delegate) passes the read on to a reader that has one.
private fun Method.isAppMethod(): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags)) return false
    val registers = implementation?.registerCount ?: return false
    return registers > 1 + parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L }
}

/** Puts a check on [check] (EconomistFlags.check(String id): boolean) in every boolean flag reader. */
internal fun BytecodePatchContext.offFlags(check: String) {
    val gate = """
        if-eqz p1, :msp_orig
        invoke-virtual { p1 }, $GET_ID
        move-result-object v0
        invoke-static { v0 }, $ECONOMIST_FLAGS->$check(Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :msp_orig
    """

    LocalFlagOverrideFingerprint.method.prependGate(
        gate + """
            sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            return-object v0
        """,
    )

    val readers = forEachMatchingMethod(
        classFilter = { !it.type.startsWith("Lsemicoloncolonel/") },
        methodFilter = { method ->
            method.isAppMethod() &&
                (method.hasSignature("Z", KEY) || method.hasSignature("Z", KEY, "Z"))
        },
    ) { method ->
        method.prependGate(
            gate + """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
    // The two remote config services, and the config repositories over them.
    if (readers < 4) throw PatchException("Economist flag readers not found ($readers)")
}

/**
 * Puts a check on [check] (EconomistFlags.check(String id): String) in every text flag
 * reader: a non-null answer is returned as the flag's value.
 */
internal fun BytecodePatchContext.replaceTextFlags(check: String) {
    val readers = forEachMatchingMethod(
        classFilter = { !it.type.startsWith("Lsemicoloncolonel/") },
        methodFilter = { method -> method.isAppMethod() && method.hasSignature("Ljava/lang/String;", KEY) },
    ) { method ->
        method.prependGate(
            """
                if-eqz p1, :msp_orig
                invoke-virtual { p1 }, $GET_ID
                move-result-object v0
                invoke-static { v0 }, $ECONOMIST_FLAGS->$check(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :msp_orig
                return-object v0
            """,
        )
    }
    if (readers < 2) throw PatchException("Economist text flag readers not found ($readers)")
}
