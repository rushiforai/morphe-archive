package app.sledgesune.patches.pixiv.discovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

private const val NAVIGATION_VIEW = "Lcom/google/android/material/navigation/NavigationView;"
private const val EXTENSION_CLASS = "Lapp/sledgesune/extension/pixiv/DiscoveryFeedPatch;"

/**
 * pixiv's in-app home feed (`POST /v1/home/all`, and the older `/v1/illust/recommended?filter=for_android`) is
 * filtered by the server and has no R-18 switch. pixiv.net/discovery does include R-18 works, but needs a website
 * login. This patch adds a Discovery tab to the home screen (see `HomeTab.kt`) that reads
 * `www.pixiv.net/ajax/discovery/artworks` after one website sign-in, shows the works in pixiv's own thumbnail view and
 * opens them in its `IllustDetailSingleActivity`. A drawer row below Home goes to the tab.
 *
 * The drawer hook is the Material library's `NavigationView.setNavigationItemSelectedListener` (real name, kept because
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
val discoveryFeedPatch = bytecodePatch(
    name = "Discovery feed",
    description = "Adds a Discovery tab to the home screen that shows pixiv.net's recommended works, R-18 included " +
        "(All / R-18 / Safe, plus New lists without artists you follow). Needs a one-time sign-in to pixiv.net on " +
        "that tab and R-18 turned on in your pixiv.net settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXIV)

    extendWith("extensions/pixiv.mpe")

    execute {
        addHomeTab()
        findWorkConverter()
        // Runs every time a screen wires up its drawer; the extension adds the row once per menu.
        SetNavigationListenerFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->addDrawerItem(Ljava/lang/Object;)V",
        )
    }
}
