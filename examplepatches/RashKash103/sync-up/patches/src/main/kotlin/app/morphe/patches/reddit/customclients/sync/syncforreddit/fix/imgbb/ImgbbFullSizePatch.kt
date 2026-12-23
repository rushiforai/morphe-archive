package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.imgbb

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/imgbb/ImgbbFullSizePatch;"

@Suppress("unused")
val imgbbFullSizePatch = bytecodePatch(
    name = "Load full-size ImgBB pictures",
    description = "Opens pictures hosted on ImgBB at full size, where ImgBB served the app a " +
        "small, blurry thumbnail.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, interceptHttpRequests)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)
    }
}
