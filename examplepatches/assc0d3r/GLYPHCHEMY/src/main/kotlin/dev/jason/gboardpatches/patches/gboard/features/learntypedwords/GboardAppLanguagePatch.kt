package dev.jason.gboardpatches.patches.gboard.features.learntypedwords

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8And18_8_3
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val APP_LANG_CLASS = "Lapp/template/extension/applanguage/AppLanguageRuntime"
private const val APP_LANG_ACTIVITY = "app.template.extension.applanguage.AppLanguageActivity"
private const val APP_LANG_ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val QUERY_ALL_PACKAGES = "android.permission.QUERY_ALL_PACKAGES"

/** InputMethodService.onStartInputView(EditorInfo, boolean) of Gboard 18.8.x (class "pki"). */
private object AppLanguageStartInputViewFingerprint : Fingerprint(
    definingClass = "Lpki;",
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

/**
 * Resources of the patch (not selectable on its own): the settings screen activity and the
 * permission to list the installed apps. Depends on the shared "LW patch" settings entry.
 */
internal val appLanguageResourcePatch = resourcePatch(
    description = "App keyboard language settings screen and QUERY_ALL_PACKAGES permission.",
) {
    compatibleWith(gboardCompatibility18_8And18_8_3())
    dependsOn(gboardLwHubPatch)

    finalize {
        document("AndroidManifest.xml").use { addAppLanguageManifest(it) }
    }
}

@Suppress("unused")
val perAppKeyboardLanguagePatch = patch(
    name = "Per-app keyboard language",
    description = "Adds an \"App keyboard language\" screen (under \"LW patch\" in Gboard settings): " +
        "pick, for each installed app, which of your Gboard languages the keyboard switches to " +
        "when it opens there (or Default to leave it). Apps set to Default get the previous " +
        "language back.",
    default = true
) {
    compatibleWith(gboardCompatibility18_8And18_8_3())
    dependsOn(gboardLearnTypedWordsBytecodePatch)
    dependsOn(appLanguageResourcePatch)

    execute {
        // p0 = the input service, p1 = EditorInfo (has the app's package name), p2 = restarting.
        AppLanguageStartInputViewFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p2}, $APP_LANG_CLASS;->onInputViewStarted(" +
                "Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;Z)V"
        )
    }
}

private fun addAppLanguageManifest(document: Document) {
    val root = document.documentElement
    val application = root.appLangChildren("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    if (root.appLangChildren("uses-permission").none { it.appLangAttr("name") == QUERY_ALL_PACKAGES }) {
        val permission = document.createElement("uses-permission")
        permission.setAttributeNS(APP_LANG_ANDROID_NS, "android:name", QUERY_ALL_PACKAGES)
        root.appendChild(permission)
    }

    val activity = application.appLangChildren("activity")
        .firstOrNull { it.appLangAttr("name") == APP_LANG_ACTIVITY }
        ?: document.createElement("activity").also(application::appendChild)
    activity.setAttributeNS(APP_LANG_ANDROID_NS, "android:name", APP_LANG_ACTIVITY)
    // Only the LW patch screen opens it, through an explicit intent.
    activity.setAttributeNS(APP_LANG_ANDROID_NS, "android:exported", "false")
    activity.setAttributeNS(
        APP_LANG_ANDROID_NS, "android:theme", "@android:style/Theme.DeviceDefault.DayNight"
    )
}

private fun Element.appLangAttr(localName: String): String? {
    val namespaced = getAttributeNS(APP_LANG_ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.appLangChildren(tagName: String? = null): List<Element> {
    val result = ArrayList<Element>()
    for (i in 0 until childNodes.length) {
        val node = childNodes.item(i)
        if (node is Element && (tagName == null || node.tagName == tagName)) {
            result.add(node)
        }
    }
    return result
}
