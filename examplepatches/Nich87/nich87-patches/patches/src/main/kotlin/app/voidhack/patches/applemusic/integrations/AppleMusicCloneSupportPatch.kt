package app.voidhack.patches.applemusic.integrations

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicResourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element
import org.w3c.dom.Node

val appleMusicCloneSupportPatch = appleMusicResourcePatch(
    name = "Apple Music clone support",
    description = "Use with Morphe's Clone app to install a separately signed copy alongside Apple Music.",
    default = false,
) { finish ->
    category("Integrations & System")

    compatibleWith(appleMusicCompatibility)

    var clonedProviders: Map<String, String>? = null
    dependsOn(bytecodePatch {
        finalize {
            val providers = clonedProviders ?: return@finalize
            val original = packageMetadata.packageName
            val artwork = "$original.provider.ArtworkProvider"
            val clonedArtwork = providers.getValue("$original.provider.ArtworkContentProvider")
            replaceAuthority(artwork, clonedArtwork, "getArtworkUrl", "Lcom/apple/android/music/playback/model/LibraryMediaItem;")
            replaceAuthority(artwork, clonedArtwork, "<clinit>", "Lcom/apple/android/music/provider/ArtworkContentProvider;")
            replaceAuthority("$original.provider", providers.getValue("androidx.core.content.FileProvider"), "invokeSuspend")
        }
    })

    // Patcher finalizes in reverse execution order. This patch sorts before "Clone app",
    // so its finalizer sees the package name written by the cloner.
    finish {
        val originalPackage = packageMetadata.packageName
        clonedProviders = null
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val packageName = root.getAttribute("package")
            if (packageName.isEmpty() || packageName == originalPackage) return@use
            val providers = root.getElementsByTagName("provider")
            clonedProviders = (0 until providers.length).associate { index ->
                val provider = providers.item(index) as Element
                provider.getAttribute("android:name") to provider.getAttribute("android:authorities")
            }

            if (root.getAttribute("android:sharedUserId") == "com.apple.android") {
                root.removeAttribute("android:sharedUserId")
                root.removeAttribute("android:sharedUserLabel")
                root.removeAttribute("android:sharedUserMaxSdkVersion")
            }
        }
        if (clonedProviders == null) return@finish

        qualifyRelativeLayoutBehaviors(originalPackage)
    }
}

private fun BytecodePatchContext.replaceAuthority(
    original: String,
    replacement: String,
    methodName: String,
    owner: String? = null,
) {
    if (original == replacement) return
    require(replacement.isNotBlank()) { "Missing provider authority for $original" }
    val match = Fingerprint(
        definingClass = owner,
        name = methodName,
        filters = listOf(string(original, StringComparisonType.EQUALS)),
    ).matchAll().single()
    val index = match.instructionMatches.single().index
    val register = match.method.getInstruction<OneRegisterInstruction>(index).registerA
    match.method.replaceInstruction(index, "const-string v$register, \"$replacement\"")
}

private fun ResourcePatchContext.qualifyRelativeLayoutBehaviors(originalPackage: String) {
    val relativeBehavior = Regex("""layout_behavior\s*=\s*["']\.""")
    // The tablet finalizer can move layouts. decode() lists the current paths, including new variants.
    for (path in decode("res/layout*/*.xml")) {
        val file = get(path, false)
        if (!file.isFile) continue
        val bytes = file.readBytes()
        val isPlainXml = bytes.firstOrNull()?.toInt()?.toChar() == '<'
        if (isPlainXml && !relativeBehavior.containsMatchIn(bytes.decodeToString())) continue

        document(path).use { doc ->
            qualifyElement(doc.documentElement, originalPackage)
        }
    }
}

private fun qualifyElement(element: Element, originalPackage: String) {
    val attributes = element.attributes
    for (i in 0 until attributes.length) {
        val attr = attributes.item(i)
        val localName = attr.localName ?: attr.nodeName.substringAfter(':')
        if (localName == "layout_behavior") {
            val value = attr.nodeValue
            if (value != null && value.startsWith(".")) {
                attr.nodeValue = originalPackage + value
            }
        }
    }
    var child: Node? = element.firstChild
    while (child != null) {
        if (child is Element) {
            qualifyElement(child, originalPackage)
        }
        child = child.nextSibling
    }
}
