package app.badfella.patches.wanderlog

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// Adapted from arandomhooman/hoomans-morphe-patches (GPLv3); see NOTICE.
// HBC98 inlines the original tier resolver into six functions in the reviewed builds.
@Suppress("unused")
val wanderlogProPatch = resourcePatch(
    name = "Wanderlog Pro features",
    description = "Enables local Pro checks, removes paywalls, follows device dark mode, and disables Expo OTA updates. Server AI, downloads, and flight tracking remain unavailable.",
) {
    compatibleWith(Compatibility(
        name = "Wanderlog", packageName = "com.wanderlog.android", apkFileType = ApkFileType.APKM,
        appIconColor = 0xF75940,
        targets = listOf(
            AppTarget(version = null, isExperimental = true,
                description = "Any version (experimental). Every patch verifies its own anchors."),
            AppTarget(
                version = "2.227",
                versionCode = 2026102307,
                description = "Version 2.227, build 2026102307 (universal).",
            ),
            AppTarget(
                version = "2.228",
                versionCode = 2026110208,
                description = "Version 2.228, build 2026110208 (universal).",
            ),
            AppTarget(
                version = "2.229",
                versionCode = 2026111701,
                description = "Version 2.229, build 2026111701 (universal).",
            ),
            AppTarget(
                version = "2.230",
                versionCode = 2026112404,
                description = "Version 2.230, build 2026112404 (universal).",
            ),
        ),
    ))
    execute {
        val bundle = get("assets/index.android.bundle")
        bundle.writeBytes(patchWanderlogBundle(bundle.readBytes()))
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("meta-data")
            val metadata = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
            val enabled = metadata.single { it.getAttribute("android:name") == "expo.modules.updates.ENABLED" }
            check(enabled.getAttribute("android:value") == "true") { "Wanderlog Expo configuration changed" }
            enabled.setAttribute("android:value", "false")
            metadata.single { it.getAttribute("android:name") == "expo.modules.updates.EXPO_UPDATE_URL" }
                .setAttribute("android:value", "")
        }
    }
}
