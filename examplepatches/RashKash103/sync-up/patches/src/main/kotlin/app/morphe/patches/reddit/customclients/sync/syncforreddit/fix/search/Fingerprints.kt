package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.search

import app.morphe.patcher.Fingerprint

/** Where the search button in the full-screen picture viewer builds its address and opens it. */
internal val searchByPictureFingerprint = Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("https://images.google.com/searchbyimage?image_url="),
    custom = { _, classDef -> classDef.sourceFile == "ImageViewerFragment.java" },
)
