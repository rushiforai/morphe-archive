package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val APP_LANG_CLASS = "Ldev/electroundead/gboardvoice/applanguage/AppLanguageRuntime;"
private const val APP_LANG_ACTIVITY = "dev.electroundead.gboardvoice.applanguage.AppLanguageActivity"
private const val APP_LANG_ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val QUERY_ALL_PACKAGES = "android.permission.QUERY_ALL_PACKAGES"

/** InputMethodService.onStartInputView(EditorInfo, boolean) of Gboard 18.8.3 (class "pki"). */
private object AppLanguageStartInputViewFingerprint : Fingerprint(
    definingClass = "Lpki;",
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

internal val perAppLanguageResourcePatch = resourcePatch {
    finalize {
        document("AndroidManifest.xml").use { addAppLanguageManifest(it) }
    }
}

@Suppress("unused")
val perAppKeyboardLanguagePatch = bytecodePatch(
    name = "Per-app keyboard language",
    description = "Adds an \"App keyboard language\" screen inside GigaAM Voice settings: " +
        "pick, for each installed app, which of your Gboard languages the keyboard switches to " +
        "when it opens there (or Default to leave it).",
    default = true,
) {
    compatibleWith(VoiceConstants.STOCK)

    dependsOn(voiceExtensionCarrierPatch)
    dependsOn(perAppLanguageResourcePatch)

    execute {
        AppLanguageStartInputViewFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p2}, ${APP_LANG_CLASS}->onInputViewStarted(" +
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
    activity.setAttributeNS(APP_LANG_ANDROID_NS, "android:exported", "false")
    activity.setAttributeNS(
        APP_LANG_ANDROID_NS, "android:theme", "@android:style/Theme.DeviceDefault.DayNight"
    )
}

private fun Element.appLangAttr(localName: String): String? {
    val namespaced = getAttributeNS(APP_LANG_ANDROID_NS, localName)
    if (namespaced.isNotBlank()) return namespaced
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
