package app.saurabh.patches.flipkart.settings

import app.saurabh.patches.shared.Constants.AD_FEATURES_CLASS
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The single funnel every Gson-parsed API response of the app goes through (page/fetch included):
 *
 *   com.flipkart.mapi.client.converter.h
 *     public Object convert(okhttp3.c0 body, java.io.Reader reader)
 *
 * (In 9.16 the class is called "h"; its name is obfuscated, but the package, the method name and
 * the parameter types are stable, and no other class in that package has a convert method with
 * a Reader parameter.)
 *
 * We hand the Reader to the extension first. The extension returns a Reader over the same JSON
 * with the ads removed, and the original code then parses that instead.
 */
object ResponseConvertFingerprint : Fingerprint(
    definingClass = "Lcom/flipkart/mapi/client/converter/",
    name = "convert",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    // Obfuscated types are declared as just "L" so the match survives renames.
    parameters = listOf("L", "Ljava/io/Reader;"),
)

// Feature flags in our own extension (AdFeatures.java). Each ad-block patch rewrites its own one
// to "return true".

object HomeAdBlockFlagFingerprint : Fingerprint(
    definingClass = AD_FEATURES_CLASS,
    name = "isHomeAdBlockPatched",
    returnType = "Z",
)

object ProductAdBlockFlagFingerprint : Fingerprint(
    definingClass = AD_FEATURES_CLASS,
    name = "isProductAdBlockPatched",
    returnType = "Z",
)

object SearchAdBlockFlagFingerprint : Fingerprint(
    definingClass = AD_FEATURES_CLASS,
    name = "isSearchAdBlockPatched",
    returnType = "Z",
)

/**
 * The redux middleware that opens "CUSTOM_BROWSER_NAVIGATION" actions (external links) in a
 * Chrome custom tab. The server-sent Account-tab row we inject (see AdFilter.injectSettingsEntry)
 * uses that action type with the marker URL "saurabh://settings", so this is where a tap on our
 * row arrives. The class name is not obfuscated.
 */
object CustomBrowserNavigationFingerprint : Fingerprint(
    definingClass = "Lcom/flipkart/android/redux/middleware/ChromeCustomTabsMiddleware;",
    name = "dispatch",
    returnType = "V",
)
