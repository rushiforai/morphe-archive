package app.template.patches.sofascore.misc.links

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The app's in-app browser opener (26.11.16: our.Q(Context, String)V): a static (Context, String)V method
 * that builds the Custom Tabs intent (the Chromium extra below is one of its constants) and falls back to
 * its browser launcher (the default browser by package, else the system browser selector). The string alone also sits in an ad SDK's builder that returns an object, so the
 * void return, the (Context, String) parameters and the static flag pick this one.
 */
internal object CustomTabOpenerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf(
        string("org.chromium.chrome.browser.customtabs.EXTRA_DISABLE_DOWNLOAD_BUTTON", StringComparisonType.EQUALS),
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null },
)
