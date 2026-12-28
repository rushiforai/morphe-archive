package app.template.patches.opera.gx

import app.template.patches.patchLog
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.opera.OPERA_GX_COMPATIBILITY
import app.template.patches.opera.OPERA_GX_DIRECT_COMPATIBILITY

/**
 * Opera GX (the WebView-based 3.x app, package com.opera.gx) pre-seeds its start
 * page from the JSON files in `assets/preloadedTopSites`. Half of the default tiles are
 * sponsored: affiliate entries routed through Opera's `operagx.gg` shortener
 * (Eneba, Instant Gaming), entries with an explicit `realUrl` partner field, and
 * Amazon storefronts tagged `?tag=operagx-mob-sp-sd-*` in the per-country
 * variants. The loader (`qp4` in 3.3.18) reads the same directory and expects a
 * flat JSON array of {title, url[, realUrl]} objects.
 *
 * This resource patch rewrites every `topSites*.json` in that directory, dropping
 * sponsored entries while keeping organic ones (YouTube, Twitch, ...). Files
 * without sponsored entries are left untouched.
 *
 * GX's ad-blocker configuration itself is downloaded at runtime
 * (`download.opera.com/download/get/?resource=adblocker_v2`, 52 lists including
 * uBO/AdGuard/Fanboy lists that can be enabled under Settings → Ad blocking →
 * Manage lists); it cannot be edited by a static APK patch — see the README.
 */
@Suppress("unused")
val gxRemoveSponsoredTilesPatch = resourcePatch(
    name = "Remove sponsored Speed Dial",
    description = "Removes sponsored tiles (Eneba, Instant Gaming, Amazon and other " +
        "affiliate links routed through operagx.gg) from Opera GX's preloaded start " +
        "page, keeping the organic default tiles.",
    default = true,
) {
    compatibleWith(OPERA_GX_COMPATIBILITY, OPERA_GX_DIRECT_COMPATIBILITY)

    execute {
        val topSitesDirectory = get("assets/preloadedTopSites")
        if (!topSitesDirectory.isDirectory) {
            throw PatchException(
                "Decoded APK does not contain assets/preloadedTopSites/. " +
                    "Is this an unsupported Opera GX version?",
            )
        }

        val jsonFiles = topSitesDirectory.listFiles().orEmpty()
            .filter { it.isFile && it.name.endsWith(".json") }
            .sortedBy { it.name }
        if (jsonFiles.isEmpty()) {
            throw PatchException("assets/preloadedTopSites/ contains no JSON files.")
        }

        var removed = 0
        val touched = mutableListOf<String>()

        for (json in jsonFiles) {
            val result = stripSponsoredEntries(json.readText(Charsets.UTF_8)) ?: continue
            json.writeText(result.first, Charsets.UTF_8)
            removed += result.second
            touched += "${json.name} (-${result.second})"
        }

        if (removed == 0) {
            throw PatchException(
                "No sponsored entries found in assets/preloadedTopSites/. " +
                    "Either they were already removed, or this Opera GX version " +
                    "uses a different layout.",
            )
        }

        patchLog.info("Opera GX sponsored tiles: removed $removed entr(y/ies) — ${touched.joinToString(", ")}")
    }
}
