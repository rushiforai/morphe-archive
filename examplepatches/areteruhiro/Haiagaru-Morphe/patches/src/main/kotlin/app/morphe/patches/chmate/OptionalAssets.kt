package app.morphe.patches.chmate

internal const val OPTIONAL_ASSET_GUIDE = "https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/optional-assets.md"

internal val IMAGE_VPN_NOTICES = listOf("open-sstp/LICENSE", "image-stack/NOTICE.md") +
    listOf("go", "gvisor", "btree", "x-mobile", "x-sys", "x-time").map { "image-stack/$it/LICENSE" }
