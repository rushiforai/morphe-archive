package tw.pamogug.engine

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import tw.pamogug.core.Packages
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/**
 * Names what the patches in [bundle] are: the same for two builds of the same patches, another as soon as anything in
 * them differs. META-INF is left out, for it holds the version and when the bundle was built.
 */
fun revisionOf(bundle: File): String {
    val parts = ZipFile(bundle).use { zip ->
        zip.entries().asSequence().filter { !it.isDirectory && !it.name.startsWith("META-INF/") }.map { "${it.name} ${it.size} ${it.crc}" }.sorted().toList()
    }
    val digest = MessageDigest.getInstance("SHA-256").digest(parts.joinToString("\n").toByteArray())
    // With a letter in front, or Android may take it for a number.
    return "r" + digest.take(8).joinToString("") { "%02x".format(it) }
}

/** Writes [revision] into the manifest of the patched Maps, by which the app knows later what it was patched with. */
internal fun markPatch(revision: String) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                manifest.createElement("meta-data").apply {
                    setAttribute("android:name", Packages.PATCHES_MARK)
                    setAttribute("android:value", revision)
                },
            )
        }
    }
}
