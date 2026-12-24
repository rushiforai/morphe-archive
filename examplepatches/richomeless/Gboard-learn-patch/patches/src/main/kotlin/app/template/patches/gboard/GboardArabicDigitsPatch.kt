package app.template.patches.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val DIGITS_CLASS = "Lapp/template/extension/digits/ArabicDigitsRuntime"
private const val DIGITS_META_NAME = "lw_arabic_digits"
private const val DIGITS_ANDROID_NS = "http://schemas.android.com/apk/res/android"

/*
 * Gboard 18.8.3: SoftKeyView.s(SoftKeyDef, long) is setSoftKeyDef (its trace section says so),
 * the bind every keyboard key goes through. The class and SoftKeyDef keep their real names; only
 * the method name is obfuscated, so this patch is pinned to that version like the others. The
 * runtime swaps the Arabic-Indic / Western digit pair of the definition before it is bound, and
 * returns the original definition untouched for every other key or when the setting is off.
 */
private object SoftKeyBindFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;",
    name = "s",
    returnType = "Z",
    parameters = listOf(
        "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;",
        "J",
    ),
)

/**
 * Marks the manifest so the "LW patch" screen knows this patch was applied and shows its switch
 * (the extension code itself is shared by all patches of this bundle). Not selectable.
 */
internal val arabicDigitsManifestPatch = resourcePatch {
    finalize {
        document("AndroidManifest.xml").use { addDigitsMarker(it) }
    }
}

@Suppress("unused")
val englishDigitsOnArabicKeyboardPatch = patch(
    name = "English digits on Arabic keyboard",
    description = "The Arabic keyboard shows and types English digits (123) instead of " +
        "Arabic-Indic digits (١٢٣), and the Arabic-Indic digit becomes the first long-press " +
        "alternative of the key. Covers the number row, the symbols page and the digits on the " +
        "top letter row. Can be turned off under \"LW patch\" in Gboard settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(learnWordsExtensionPatch)
    dependsOn(lwHubResourcePatch)
    dependsOn(arabicDigitsManifestPatch)

    execute {
        // p0 = the key view, p1 = the definition about to be bound; replaced by the swapped copy.
        SoftKeyBindFingerprint.method.addInstructions(
            0,
            "invoke-static {p0, p1}, $DIGITS_CLASS;->onBind(" +
                "Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n" +
                "move-result-object p1\n" +
                "check-cast p1, " +
                "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;"
        )
    }
}

private fun addDigitsMarker(document: Document) {
    val application = document.documentElement.digitsChildren("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    val meta = application.digitsChildren("meta-data")
        .firstOrNull { it.digitsAttr("name") == DIGITS_META_NAME }
        ?: document.createElement("meta-data").also(application::appendChild)
    meta.setAttributeNS(DIGITS_ANDROID_NS, "android:name", DIGITS_META_NAME)
    meta.setAttributeNS(DIGITS_ANDROID_NS, "android:value", "true")
}

private fun Element.digitsAttr(localName: String): String? {
    val namespaced = getAttributeNS(DIGITS_ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.digitsChildren(tagName: String): List<Element> {
    val result = ArrayList<Element>()
    for (i in 0 until childNodes.length) {
        val node = childNodes.item(i)
        if (node is Element && node.tagName == tagName) {
            result.add(node)
        }
    }
    return result
}
