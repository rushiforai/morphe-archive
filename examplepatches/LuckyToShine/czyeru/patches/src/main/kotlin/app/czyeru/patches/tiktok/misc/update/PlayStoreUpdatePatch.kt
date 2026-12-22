/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0). Ported from Hushfeed at b05529fe9,
 * the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.misc.update

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.czyeru.patches.shared.compat.AppCompatibilities

/** TikTok 48.3.2, 48.1.3 and 48.0.2, the builds this patch declares; any other version code is refused. */
private val TIKTOK_VERSION_CODES = setOf("2024803020", "2024801030", "2024800020")

private const val MAX_VERSION_CODE = Int.MAX_VALUE

@Suppress("unused")
val hidePlayStoreUpdatePatch = resourcePatch(
    name = "Hide Play Store update offer",
    description = "Stops the Play Store offering to swap the patched TikTok for the store " +
        "version. The catch: a build with a lower version number won't install over it, and " +
        "uninstalling to go back can erase TikTok's data on your phone.",
    default = false,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        document("AndroidManifest.xml").use { xml ->
            val manifest = xml.documentElement
            val attributes = manifest.attributes
            val versionCode = (0 until attributes.length)
                .map { attributes.item(it) }
                .singleOrNull { it.nodeName.substringAfterLast(':') == "versionCode" }
                ?: throw PatchException("TikTok manifest has no version code")
            if (versionCode.nodeValue !in TIKTOK_VERSION_CODES) {
                throw PatchException("Unexpected TikTok version code ${versionCode.nodeValue}; refusing to change it")
            }
            versionCode.nodeValue = MAX_VERSION_CODE.toString()
        }
        document("AndroidManifest.xml").use { xml ->
            val attributes = xml.documentElement.attributes
            check((0 until attributes.length).map { attributes.item(it) }
                .singleOrNull { it.nodeName.substringAfterLast(':') == "versionCode" }
                ?.nodeValue == MAX_VERSION_CODE.toString()) { "Raised TikTok version code was not saved" }
        }
    }
}
