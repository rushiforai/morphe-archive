package app.template.patches.samsungkeyboard.misc

import app.morphe.patcher.Fingerprint

private const val STICKER_URL = "samsungapps://CategoryList/0000005276"
private const val CURATION_CONTENT_LAYOUT =
    "Lcom/samsung/android/honeyboard/icecone/sticker/view/content/curation/CurationContentLayout;"

/** The sticker panel's "download more" button: opens the Galaxy Store sticker category with a bare startActivity. */
internal object StickerStoreClickFingerprint : Fingerprint(
    definingClass = CURATION_CONTENT_LAYOUT,
    returnType = "V",
    parameters = listOf(CURATION_CONTENT_LAYOUT, "Landroid/view/View;"),
    strings = listOf(STICKER_URL),
)
