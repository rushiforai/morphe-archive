package app.template.patches.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val MIC_CLASS = "Lapp/template/extension/micunblock/MicUnblockRuntime"

private const val ANDROID_NS_MIC = "http://schemas.android.com/apk/res/android"
private const val SHIZUKU_PROVIDER_CLASS = "rikka.shizuku.ShizukuProvider"
private const val SHIZUKU_PERMISSION = "moe.shizuku.manager.permission.API_V23"

/*
 * Gboard 18.8.3 (obfuscated names, so this patch is pinned to that version like the others).
 *
 * iqp.g(ojj): handler of Gboard's key events for voice typing. The key code is
 *   ojj.b[0].c  (-10042 = LAUNCH_VOICE_IME, -10066 = STOP_VOICE_IME, see the log strings in g()).
 * isz.run(): the "Dictating state changed: dictating=%s" callback of NgaExtension.
 */
private object VoiceKeyHandlerFingerprint : Fingerprint(
    definingClass = "Liqp;",
    name = "g",
    returnType = "Z",
    parameters = listOf("Lojj;"),
)

private object DictatingStateFingerprint : Fingerprint(
    definingClass = "Lisz;",
    name = "run",
    returnType = "V",
    parameters = listOf(),
)

/**
 * InputMethodService.onStartInputView(EditorInfo, boolean) of Gboard's input service. Starts the
 * watcher of Rambler's activation log lines (Rambler skips the two hooks above) and logs which
 * app/field the keyboard opened in.
 */
private object MicStartInputViewFingerprint : Fingerprint(
    definingClass = "Lpki;",
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

/**
 * InputMethodService.onWindowHidden() of Gboard's input service (the same method the learn-words
 * patch hooks, so it is known to exist in "pki"; onWindowShown is not hooked because Gboard may
 * not override it). Logged for diagnosis, and drives the keyboard-drop recovery: when an input
 * reload aborts a just-started Rambler session and the keyboard drops with it, it is shown again
 * once.
 */
private object MicWindowHiddenFingerprint : Fingerprint(
    definingClass = "Lpki;",
    name = "onWindowHidden",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Shizuku hands its binder to an app through a ContentProvider declared in the app's manifest, and
 * apps that use it declare the API_V23 permission so the Shizuku app lists them. Not selectable.
 */
internal val micUnblockManifestPatch = resourcePatch {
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
val autoUnblockMicPatch = patch(
    name = "Auto unblock microphone",
    description = "When you tap Gboard's voice typing key, unblocks the microphone through Shizuku " +
        "(cmd sensor_privacy) and blocks it again 90 seconds after voice typing ends, or shortly " +
        "after the keyboard closes. If the keyboard drops " +
        "right after a voice session aborts, it is reopened once automatically. Needs Shizuku " +
        "running and Gboard allowed in Shizuku.",
    default = false
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(learnWordsExtensionPatch)
    dependsOn(micUnblockManifestPatch)

    execute {
        // p0 = the input service, p1 = EditorInfo, p2 = restarting.
        MicStartInputViewFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p2}, $MIC_CLASS;->start(" +
                "Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;Z)V"
        )

        // p0 = the input service.
        MicWindowHiddenFingerprint.method.addInstructions(
            0,
            "invoke-static {p0}, $MIC_CLASS;->onWindowHidden(Ljava/lang/Object;)V"
        )

        // p1 = the key event (register v25, too high for iget-object, so copy it to v0 first).
        // v0 / v1 are free at method entry.
        VoiceKeyHandlerFingerprint.method.addInstructions(
            0,
            "move-object/from16 v0, p1\n" +
                "iget-object v0, v0, Lojj;->b:[Lqey;\n" +
                "const/4 v1, 0x0\n" +
                "aget-object v0, v0, v1\n" +
                "iget v0, v0, Lqey;->c:I\n" +
                "invoke-static {v0}, $MIC_CLASS;->onVoiceKey(I)V"
        )

        // Same first lines as the original method: read the "dictating" flag, then report it.
        // p0 = this runnable; v0..v2 are free at method entry.
        DictatingStateFingerprint.method.addInstructionsWithLabels(
            0,
            "move-object/from16 v0, p0\n" +
                "iget-object v0, v0, Lisz;->b:Lkxk;\n" +
                "iget v1, v0, Lkxk;->b:I\n" +
                "const/4 v2, 0x3\n" +
                "if-ne v1, v2, :mic_default\n" +
                "iget-object v0, v0, Lkxk;->c:Ljava/lang/Object;\n" +
                "check-cast v0, Lkxx;\n" +
                "goto :mic_read\n" +
                ":mic_default\n" +
                "sget-object v0, Lkxx;->a:Lkxx;\n" +
                ":mic_read\n" +
                "iget-boolean v0, v0, Lkxx;->b:Z\n" +
                "invoke-static {v0}, $MIC_CLASS;->onDictating(Z)V"
        )
    }
}

private fun addShizukuToManifest(document: Document, packageName: String) {
    val root = document.documentElement
    val application = root.childElements("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    if (root.childElements("uses-permission").none { it.androidName() == SHIZUKU_PERMISSION }) {
        val permission = document.createElement("uses-permission")
        permission.setAttributeNS(ANDROID_NS_MIC, "android:name", SHIZUKU_PERMISSION)
        root.appendChild(permission)
    }

    val provider = application.childElements("provider")
        .firstOrNull { it.androidName() == SHIZUKU_PROVIDER_CLASS }
        ?: document.createElement("provider").also(application::appendChild)
    provider.setAttributeNS(ANDROID_NS_MIC, "android:name", SHIZUKU_PROVIDER_CLASS)
    provider.setAttributeNS(ANDROID_NS_MIC, "android:authorities", "$packageName.shizuku")
    provider.setAttributeNS(ANDROID_NS_MIC, "android:enabled", "true")
    provider.setAttributeNS(ANDROID_NS_MIC, "android:exported", "true")
    provider.setAttributeNS(ANDROID_NS_MIC, "android:multiprocess", "false")
    provider.setAttributeNS(ANDROID_NS_MIC, "android:permission", "android.permission.INTERACT_ACROSS_USERS_FULL")
}

private fun Element.androidName(): String? {
    val namespaced = getAttributeNS(ANDROID_NS_MIC, "name")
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
