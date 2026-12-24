package app.x70ny0.patches.rtp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.returnTrue

// Makes RTP Play work with no account or login. ag/w is the app's account manager (obfuscated,
// pinned to 1.0.70):
//   x()  -> true  : the app treats itself as logged in.
//   h(), i()      : the favorites and watched/continue-watching network calls are served from the
//                   on-device GuestStore extension instead of an RTP account API.
//   E(), F(), j() : session refresh, logout and sync are no-ops.
// Favorites and watched progress live in private SharedPreferences (rtp_guest). Nothing is synced
// to an RTP account or telemetry API.
private const val GUEST_STORE = "Lapp/x70ny0/extension/rtp/GuestStore;"

// Each of h and i reads the Context from the account manager's WeakReference field n, routes the
// request to GuestStore, and wraps the JSON result in an ag/x HTTP-200 response.
private fun localResponseSmali() =
    """
        iget-object v0, p0, Lag/w;->n:Ljava/lang/ref/WeakReference;
        invoke-virtual {v0}, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;
        move-result-object v0
        check-cast v0, Landroid/content/Context;
        invoke-static {v0, p1, p2, p3}, $GUEST_STORE->handle(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v1
        new-instance v2, Lag/x;
        const/16 v3, 0xc8
        invoke-direct {v2, v3, v1}, Lag/x;-><init>(ILjava/lang/String;)V
        return-object v2
    """.trimIndent()

@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Runs the app with a local profile on the device. Favorites and continue watching are stored privately on the device and never synced to a server.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    extendWith("extensions/extension.mpe")

    execute {
        // Treat the app as logged in.
        Fingerprint(
            definingClass = "Lag/w;",
            name = "x",
            returnType = "Z",
            parameters = listOf(),
        ).method.returnEarly(true)

        // Favorites and watched requests are served locally.
        Fingerprint(
            definingClass = "Lag/w;",
            name = "h",
            returnType = "Lag/x;",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
        ).method.addInstructions(0, localResponseSmali())

        Fingerprint(
            definingClass = "Lag/w;",
            name = "i",
            returnType = "Lag/x;",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
        ).method.addInstructions(0, localResponseSmali())

        // Session refresh and logout do nothing. Favorites loading (j) stays untouched so saved
        // favorites reload from GuestStore.
        Fingerprint(definingClass = "Lag/w;", name = "E", returnType = "V", parameters = listOf())
            .method.returnEarly()
        Fingerprint(definingClass = "Lag/w;", name = "F", returnType = "V", parameters = listOf())
            .method.returnEarly()

        // The local profile shows a single initial and logout answers success without a request.
        method("Lag/w;", "q", "Ljava/lang/String;").addInstructions(
            0,
            "const-string v0, \"A\"\nreturn-object v0",
        )
        returnTrue("Lag/w;", "B")
    }
}
