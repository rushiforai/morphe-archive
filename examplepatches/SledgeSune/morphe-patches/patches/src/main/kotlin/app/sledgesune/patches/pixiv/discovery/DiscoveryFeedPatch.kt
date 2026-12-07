package app.sledgesune.patches.pixiv.discovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

private const val NAVIGATION_VIEW = "Lcom/google/android/material/navigation/NavigationView;"
private const val EXTENSION_CLASS = "Lapp/sledgesune/extension/pixiv/DiscoveryFeedPatch;"

/**
 * pixiv's in-app home feed (`POST /v1/home/all`, and the older `/v1/illust/recommended?filter=for_android`) is
 * filtered by the server and has no R-18 switch. pixiv.net/discovery does include R-18 works, but needs a website
 * login. This patch adds a "Discovery" row to the side drawer that opens a page built by the extension: it signs
 * in to pixiv.net once in a WebView, reads `www.pixiv.net/ajax/discovery/artworks`, and opens a tapped work through
 * pixiv's own `https://www.pixiv.net/artworks/<id>` link handler.
 *
 * The hook is the Material library's `NavigationView.setNavigationItemSelectedListener` (real name, kept because
 * layouts inflate the class). The row carries its own click listener, which the menu runs before pixiv's drawer
 * listener, so no obfuscated pixiv code is touched.
 */
/** `NavigationView.setNavigationItemSelectedListener(listener)`; the listener's type is obfuscated. */
private object SetNavigationListenerFingerprint : Fingerprint(
    definingClass = NAVIGATION_VIEW,
    name = "setNavigationItemSelectedListener",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

@Suppress("unused")
val discoveryFeedPatch = patch(
    name = "Discovery feed",
    description = "Adds a Discovery page to the side drawer that shows pixiv.net's recommended works, R-18 " +
        "included (All / R-18 / Safe). Needs a one-time sign-in to pixiv.net on that page and R-18 turned on " +
        "in your pixiv.net settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXIV)

    extendWith("extensions/extension.mpe")

    execute {
        // Runs every time a screen wires up its drawer; the extension adds the row once per menu.
        SetNavigationListenerFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->addDrawerItem(Ljava/lang/Object;)V",
        )
    }
}
