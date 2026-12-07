package app.saurabh.patches.flipkart.settings

import app.saurabh.patches.shared.Constants.AD_SETTINGS_ACTIVITY
import app.saurabh.patches.shared.Constants.EXTENSION_PACKAGE
import app.saurabh.patches.flipkart.settings.CustomBrowserNavigationFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Internal patch (no name, so it is not listed in Morphe Manager; it is pulled in by the three
 * ad-block patches).
 *
 * Two parts:
 *
 * 1. Declares the settings screen (plain Java in the extension, AdSettingsActivity) in the
 *    manifest. It has NO launcher intent filter: there is no separate app icon any more. It is
 *    opened from the "Ad Blocker Settings" row that AdFilter adds to the Account tab.
 *
 * 2. Hooks ChromeCustomTabsMiddleware.dispatch(): when the tapped action is of type
 *    CUSTOM_BROWSER_NAVIGATION and its URL is our marker, start AdSettingsActivity and return
 *    instead of opening a browser.
 */
val adBlockSettingsPatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("activity") {
                setAttribute("android:name", AD_SETTINGS_ACTIVITY)
                setAttribute("android:label", "Ad Blocker")
                setAttribute("android:exported", "true")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.Light.NoActionBar")
            }
        }

        // dispatch(Action p1, Store p2, Dispatcher p3) has .locals 7, so v0/v1 are free here.
        // m = com.flipkart.android.redux.actions.m (navigation action wrapper)
        // common/a field f = the action "url", field a = the middleware Context
        CustomBrowserNavigationFingerprint.method.addInstructions(
            0,
            """
                instance-of v0, p1, Lcom/flipkart/android/redux/actions/m;
                if-eqz v0, :fk_continue
                move-object v0, p1
                check-cast v0, Lcom/flipkart/android/redux/actions/m;
                invoke-virtual {v0}, Lcom/flipkart/android/redux/actions/m;->getRomeAction()Lcom/flipkart/rome/datatypes/response/common/a;
                move-result-object v0
                if-eqz v0, :fk_continue
                iget-object v0, v0, Lcom/flipkart/rome/datatypes/response/common/a;->f:Ljava/lang/String;
                iget-object v1, p0, Lcom/flipkart/android/redux/middleware/ChromeCustomTabsMiddleware;->a:Landroid/content/Context;
                invoke-static { v1, v0 }, $EXTENSION_PACKAGE/AdSettingsLauncher;->tryOpen(Landroid/content/Context;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :fk_continue
                return-void
                :fk_continue
                nop
            """
        )
    }
}
