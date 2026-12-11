package app.template.patches.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private fun parseXml(file: File): Document {
    val factory = DocumentBuilderFactory.newInstance()
    factory.isNamespaceAware = true
    return factory.newDocumentBuilder().parse(file)
}

private fun writeXml(file: File, document: Document) {
    val transformer = TransformerFactory.newInstance().newTransformer()
    transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8")
    transformer.setOutputProperty(OutputKeys.INDENT, "no")
    file.outputStream().use { output ->
        transformer.transform(DOMSource(document), StreamResult(output))
    }
}

/**
 * Manifest and label edits that let the leanback build install and
 * show up as its own keyboard on a phone or tablet:
 *
 * - <uses-feature android.software.leanback> is declared required
 *   in the leanback build, which makes Android refuse to install
 *   it on devices without the leanback feature. It is relaxed to
 *   not required.
 * - The IME name (ime_name, used as the application and input
 *   method label) becomes "Gboard TV", so the keyboard picker can
 *   tell it apart from the regular Gboard.
 */
private val gboardTvResourcePatch = resourcePatch {
    execute {
        val manifestFile = get("AndroidManifest.xml")
        val manifest = parseXml(manifestFile)
        var leanbackFound = false
        val features = manifest.getElementsByTagName("uses-feature")
        for (i in 0 until features.length) {
            val element = features.item(i) as Element
            var name = element.getAttributeNS(ANDROID_NS, "name")
            if (name.isEmpty()) name = element.getAttribute("android:name")
            if (name == "android.software.leanback") {
                if (element.getAttributeNS(ANDROID_NS, "name").isNotEmpty()) {
                    element.setAttributeNS(ANDROID_NS, "android:required", "false")
                } else {
                    element.setAttribute("android:required", "false")
                }
                leanbackFound = true
            }
        }
        if (!leanbackFound) {
            throw PatchException(
                "No android.software.leanback uses-feature found. " +
                    "This does not look like the leanback (Android TV) build of Gboard; " +
                    "the phone build has no TV keyboard UI to unlock."
            )
        }
        writeXml(manifestFile, manifest)

        var labelUpdated = false
        for (path in listOf("res/values/strings.xml", "res/values-ja/strings.xml")) {
            val stringsFile = get(path)
            if (!stringsFile.exists()) continue
            val strings = parseXml(stringsFile)
            val nodes = strings.getElementsByTagName("string")
            var changed = false
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as Element
                if (element.getAttribute("name") == "ime_name") {
                    element.textContent = "Gboard TV"
                    changed = true
                    labelUpdated = true
                }
            }
            if (changed) writeXml(stringsFile, strings)
        }
        if (!labelUpdated) {
            throw PatchException("ime_name string was not found in res/values/strings.xml")
        }
    }
}

/**
 * Makes the leanback (Android TV) build of Gboard usable as a TV
 * keyboard on phones and tablets.
 *
 * The TV keyboard UI only exists in the leanback build, which
 * shares the phone build's package name; the phone build cannot be
 * patched into showing it. The leanback build refuses to run
 * outside a TV in two ways, and both are removed:
 *
 * 1. The manifest declares the leanback feature as required, so
 *    the APK does not install on phones (handled by the resource
 *    patch above, which also renames the IME to "Gboard TV").
 * 2. TVLatinApp verifies at startup that the APK is signed with
 *    one of Google's certificates and throws otherwise. The
 *    Arrays.equals() comparison against the known certificate
 *    hashes is forced to succeed, so a re-signed (patched) copy
 *    starts normally.
 *
 * The package name is left unchanged, so the result replaces the
 * regular Gboard. Combine with Morphe's Clone app patch to keep
 * both keyboards side by side.
 */
@Suppress("unused")
val gboardTvPatch = patch(
    name = "Gboard TV",
    description = "Apply to the leanback (Android TV) build of Gboard (version ending in -tv_release), not the phone build: makes its TV keyboard UI installable and usable on phones and tablets, renamed to \"Gboard TV\". The package name stays the same, so it replaces the regular Gboard unless combined with the Clone app patch.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardTvResourcePatch)

    execute {
        val match = SignatureCheckFingerprint.matchOrNull()
            ?: throw PatchException(
                "TVLatinApp signature check not found. " +
                    "This does not look like the leanback (Android TV) build of Gboard; " +
                    "the phone build has no TV keyboard UI to unlock."
            )
        val method = match.method
        val equalsIndex = match.instructionMatches[0].index
        val moveResultIndex = (equalsIndex + 1..equalsIndex + 3).firstOrNull { index ->
            method.getInstruction(index).opcode == Opcode.MOVE_RESULT
        } ?: throw PatchException("Arrays.equals() result not found after the signature comparison")
        val register = method.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
        // Force the certificate comparison to succeed. The original
        // branch then takes the "recognized certificate" path and
        // initialization continues instead of throwing.
        method.addInstructions(moveResultIndex + 1, "const/4 v$register, 0x1")
    }
}
