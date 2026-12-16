package app.blurp76.patches.discogs

import app.morphe.patcher.patch.patch

@Suppress("unused")
val collectionInstanceIdPatch = patch(
    name = "64-bit collection instance IDs",
    description = "Preserves collection instance IDs larger than a signed 32-bit integer.",
    default = true,
) {
    compatibleWith(discogsCompatibility)
    dependsOn(collectionRealmPatch, collectionActionsPatch)
}
