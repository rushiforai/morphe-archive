package app.template.patches.dialer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_DIALER
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val MIC_CLASS = "Lapp/template/extension/dialermic/DialerMicRuntime;"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val SHIZUKU_PROVIDER_CLASS = "rikka.shizuku.ShizukuProvider"
private const val SHIZUKU_PERMISSION = "moe.shizuku.manager.permission.API_V23"

/*
 * Phone by Google 248.0.1022333004-go.
 *
 * com.android.incallui.InCallServiceImpl is not obfuscated and overrides the framework's
 * InCallService callbacks, so both fingerprints are plain name + signature lookups.
 * onCallAdded fires for outgoing calls and for incoming calls while they ring.
 */
private object CallAddedFingerprint : Fingerprint(
    definingClass = "Lcom/android/incallui/InCallServiceImpl;",
    name = "onCallAdded",
    returnType = "V",
    parameters = listOf("Landroid/telecom/Call;"),
)

private object CallRemovedFingerprint : Fingerprint(
    definingClass = "Lcom/android/incallui/InCallServiceImpl;",
    name = "onCallRemoved",
    returnType = "V",
    parameters = listOf("Landroid/telecom/Call;"),
)

/**
 * Shizuku hands its binder to an app through a ContentProvider declared in the app's manifest, and
 * apps that use it declare the API_V23 permission so the Shizuku app lists them. Not selectable.
 */
internal val dialerShizukuManifestPatch = resourcePatch {
    finalize {
        var packageName = ""
        document("AndroidManifest.xml").use {
            packageName = it.documentElement.getAttribute("package")
            addShizukuToManifest(it, packageName)
        }
        check(packageName.isNotBlank()) { "Could not read the package name from AndroidManifest.xml" }
    }
}

@Suppress("unused")
val dialerAutoUnblockMicPatch = patch(
    name = "Auto unblock microphone",
    description = "Unblocks the microphone (Android's microphone privacy toggle) through Shizuku " +
        "when a call starts or rings, and blocks it again when the last call ends. " +
        "Needs Shizuku running and the Phone app allowed in Shizuku.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DIALER)

    dependsOn(dialerShizukuManifestPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // p0 = this (InCallServiceImpl, which extends android.telecom.InCallService).
        CallAddedFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $MIC_CLASS->onCallAdded(Landroid/telecom/InCallService;)V"
        )
        CallRemovedFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $MIC_CLASS->onCallRemoved(Landroid/telecom/InCallService;)V"
        )
    }
}

private fun addShizukuToManifest(document: Document, packageName: String) {
    val root = document.documentElement
    val application = root.childElements("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    if (root.childElements("uses-permission").none { it.androidName() == SHIZUKU_PERMISSION }) {
        val permission = document.createElement("uses-permission")
        permission.setAttributeNS(ANDROID_NS, "android:name", SHIZUKU_PERMISSION)
        root.appendChild(permission)
    }

    val provider = application.childElements("provider")
        .firstOrNull { it.androidName() == SHIZUKU_PROVIDER_CLASS }
        ?: document.createElement("provider").also(application::appendChild)
    provider.setAttributeNS(ANDROID_NS, "android:name", SHIZUKU_PROVIDER_CLASS)
    provider.setAttributeNS(ANDROID_NS, "android:authorities", "$packageName.shizuku")
    provider.setAttributeNS(ANDROID_NS, "android:enabled", "true")
    provider.setAttributeNS(ANDROID_NS, "android:exported", "true")
    provider.setAttributeNS(ANDROID_NS, "android:multiprocess", "false")
    provider.setAttributeNS(ANDROID_NS, "android:permission", "android.permission.INTERACT_ACROSS_USERS_FULL")
}

private fun Element.androidName(): String? {
    val namespaced = getAttributeNS(ANDROID_NS, "name")
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:name").takeIf { it.isNotBlank() }
}

private fun Element.childElements(tagName: String): List<Element> {
    val result = ArrayList<Element>()
    for (i in 0 until childNodes.length) {
        val node = childNodes.item(i)
        if (node is Element && node.tagName == tagName) {
            result.add(node)
        }
    }
    return result
}
