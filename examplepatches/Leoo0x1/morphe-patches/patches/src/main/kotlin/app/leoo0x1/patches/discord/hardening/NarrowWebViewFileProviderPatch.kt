package app.leoo0x1.patches.discord.hardening

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * `com.discord.fileprovider` is used by the React Native WebView to hand local files to
 * web content. Its only declared root is `<external-path path="."/>`, which covers all of
 * shared storage: a granted URI can point at any file on the SD card.
 *
 * Discord only passes files from its app-specific external directory, so the root is
 * narrowed to `discord/` inside it.
 */
@Suppress("unused")
val narrowWebViewFileProviderPatch = patch(
    name = "Narrow WebView file provider",
    description = "Limits the WebView's content provider to Discord's own external files " +
        "directory. Its manifest root covered the whole of shared storage, so a URI grant " +
        "could point at any file on the SD card."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        resourceXml("res/xml/file_provider_paths.xml").use { xml ->
            xml.root.children("external-path").forEach { externalPath ->
                externalPath.tag = "external-files-path"
                externalPath.setAttribute("path", "discord/")
            }
        }
    }
}
