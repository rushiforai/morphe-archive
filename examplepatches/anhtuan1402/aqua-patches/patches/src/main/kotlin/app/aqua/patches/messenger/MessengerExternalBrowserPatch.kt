package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// Static launcher: A0B(Context, Uri, FbUserSession, MessengerBrowserLauncher, Message, MessengerInAppBrowserLaunchParam, LX/5kO)V
private object BrowserLauncherStaticLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/net/Uri;",
        "Lcom/facebook/auth/usersession/FbUserSession;",
        "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;",
        "Lcom/facebook/messaging/model/messages/Message;",
        "Lcom/facebook/xapp/messaging/browser/model/MessengerInAppBrowserLaunchParam;",
        "L",
    ),
)

// Instance launcher: A0J(Context, Uri, FbUserSession, LX/4sx, LX/5kO)V
private object BrowserLauncherInstanceLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/net/Uri;",
        "Lcom/facebook/auth/usersession/FbUserSession;",
        "L",
        "L",
    ),
    custom = { method, _ ->
        (method.accessFlags and AccessFlags.STATIC.value) == 0
    },
)

// Core openBrowser entry: A0I(Context, Uri, Bundle, FbUserSession, Message, ThreadKey, LX/4sx, LX/5kO)LX/5N9;
private object BrowserLauncherOpenBrowserFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;",
    filters = listOf(
        string("Start openBrowser."),
    ),
)

@Suppress("unused")
val messengerExternalBrowserPatch = patch(
    name = "External browser & clean links",
    description = "Opens links in your external browser, unwraps l.facebook.com redirect shims, and strips tracking parameters (fbclid, utm_*, mibextid).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachExternalBrowser")

        // 1. Static MessengerBrowserLauncher.A0B(Context p0, Uri p1, ...)
        check(BrowserLauncherStaticLaunchFingerprint.matchAll(1..1).size == 1)
        BrowserLauncherStaticLaunchFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                invoke-static {v1}, $MESSENGER_EXTERNAL_BROWSER->cleanUri(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object v1
                move-object/from16 p1, v1
                invoke-static {v0, v1}, $MESSENGER_EXTERNAL_BROWSER->tryOpenExternal(Landroid/content/Context;Landroid/net/Uri;)Z
                move-result v0
                if-eqz v0, :aqua_iab_static
                return-void
                :aqua_iab_static
                nop
            """.trimIndent(),
        )

        // 2. Instance MessengerBrowserLauncher.A0J(this p0, Context p1, Uri p2, ...)
        check(BrowserLauncherInstanceLaunchFingerprint.matchAll(1..1).size == 1)
        BrowserLauncherInstanceLaunchFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p1
                move-object/from16 v1, p2
                invoke-static {v1}, $MESSENGER_EXTERNAL_BROWSER->cleanUri(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object v1
                move-object/from16 p2, v1
                invoke-static {v0, v1}, $MESSENGER_EXTERNAL_BROWSER->tryOpenExternal(Landroid/content/Context;Landroid/net/Uri;)Z
                move-result v0
                if-eqz v0, :aqua_iab_inst
                return-void
                :aqua_iab_inst
                nop
            """.trimIndent(),
        )

        // 3. Core openBrowser(this p0, Context p1, Uri p2, ...) — cleans tracking params even if IAB is used.
        check(BrowserLauncherOpenBrowserFingerprint.matchAll(1..1).size == 1)
        BrowserLauncherOpenBrowserFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p2
                invoke-static {v0}, $MESSENGER_EXTERNAL_BROWSER->cleanUri(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object v0
                move-object/from16 p2, v0
            """.trimIndent(),
        )
    }
}
