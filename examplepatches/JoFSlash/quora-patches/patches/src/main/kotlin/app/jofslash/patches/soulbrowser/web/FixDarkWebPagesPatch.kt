package app.jofslash.patches.soulbrowser.web

import app.jofslash.patches.soulbrowser.shared.Constants.COMPATIBILITY_SOUL_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags

// MainUtil's check whether the WebView darkens pages itself (algorithmic darkening). When it can,
// Soul Browser leaves dark pages to the WebView; when it can't, Soul Browser darkens them itself.
internal object AlgorithmicDarkeningFingerprint : Fingerprint(
    definingClass = "Lcom/mycompany/app/main/MainUtil;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("ALGORITHMIC_DARKENING")),
)

@Suppress("unused")
val fixDarkWebPagesPatch = bytecodePatch(
    name = "Fix dark web pages",
    description = "Makes \"Dark mode\" darken web pages in the patched app. The WebView doesn't darken them " +
            "for the patched app, so Soul Browser darkens them itself, as it does on older WebViews.",
    default = true
) {
    category("Web")
    compatibleWith(COMPATIBILITY_SOUL_BROWSER)

    execute {
        // true: "the WebView can't darken pages", so Soul Browser's own dark style is used.
        AlgorithmicDarkeningFingerprint.method.returnEarly(true)
    }
}
