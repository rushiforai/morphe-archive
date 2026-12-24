package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.indexOfOnly
import com.android.tools.smali.dexlib2.Opcode

// Runs the mobile app as a signed-in guest with no RTP account, matching the Android TV build. The
// account manager pt/rtp/play/utils/x1 is the single place that gates and performs the user-account
// API calls, and it is structurally identical in 2.0.75 and 2.0.76:
//   b0()               -> true : the app treats itself as signed in (it otherwise needs a user
//                                token and profile id to be set).
//   E(url, method, body)       : every favorites, continue-watching and write request goes through
//                                here. It is served from the on-device GuestStore instead of the
//                                RTP account API, wrapped in a y1 HTTP-200 response.
//   j0()                       : the OAuth token refresh is a no-op, since there is no real account
//                                token to refresh.
// Favorites and continue watching live in private SharedPreferences (rtp_guest). Nothing is synced
// to an RTP account or server. The account manager class and method names are obfuscated and shared
// by both supported versions, so they are pinned here and may need re-checking on a new release.
private const val ACCOUNT = "Lpt/rtp/play/utils/x1;"
private const val RESPONSE = "Lpt/rtp/play/utils/y1;"
private const val GUEST_STORE = "Lapp/x70ny0/extension/rtp/GuestStore;"

// E() declares .locals 3, so only v0-v2 are free and p0 (this) must survive untouched because the
// method is synchronized. The Context comes from the account manager's WeakReference field n.
private fun localResponseSmali() =
    """
        iget-object v0, p0, $ACCOUNT->n:Ljava/lang/ref/WeakReference;
        invoke-virtual {v0}, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;
        move-result-object v0
        check-cast v0, Landroid/content/Context;
        invoke-static {v0, p1, p2, p3}, $GUEST_STORE->handle(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v0
        new-instance v1, $RESPONSE
        const/16 v2, 0xc8
        invoke-direct {v1, v2, v0}, $RESPONSE-><init>(ILjava/lang/String;)V
        return-object v1
    """.trimIndent()

@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Runs the app with a local profile on the device. Favorites and continue watching are stored privately on the device and never synced to a server.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    extendWith("extensions/extension.mpe")

    execute {
        // Treat the app as signed in.
        Fingerprint(
            definingClass = ACCOUNT,
            name = "b0",
            returnType = "Z",
            parameters = listOf(),
        ).method.returnEarly(true)

        // Serve favorites and continue watching from the on-device store.
        Fingerprint(
            definingClass = ACCOUNT,
            name = "E",
            returnType = RESPONSE,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
        ).method.addInstructions(0, localResponseSmali())

        // No account token to refresh.
        Fingerprint(
            definingClass = ACCOUNT,
            name = "j0",
            returnType = "V",
            parameters = listOf("Z"),
        ).method.returnEarly()

        // Show the profile initial for the local account, and keep progress writes on the device
        // instead of posting them to the account API with an empty token.
        method(ACCOUNT, "<init>", "V", "Landroid/content/Context;").apply {
            val end = indexOfOnly("return-void") { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                end,
                """
                    const-string v0, "Assinante"
                    iput-object v0, p0, $ACCOUNT->a:Ljava/lang/String;
                """.trimIndent(),
            )
        }
        method(
            ACCOUNT,
            "B",
            "V",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "J",
            "J",
            "Z",
            "Landroid/app/Activity;",
        ).addInstructions(0, "const/4 p7, 0x0")
    }
}
