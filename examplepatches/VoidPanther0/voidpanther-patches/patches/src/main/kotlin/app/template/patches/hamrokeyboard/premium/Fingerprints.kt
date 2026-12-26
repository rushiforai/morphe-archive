package app.template.patches.hamrokeyboard.premium

import app.morphe.patcher.Fingerprint

object ThemeIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/hamrokeyboard/backend/theme/Theme;",
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

object StickerPackageIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/hamrokeyboard/backend/stickers/StickerPackage;",
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

object AssetBasedStickerPackIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/hamrokeyboard/richcontent/stickers/AssetBasedStickerPack;",
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

object BackgroundImageIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/hamrokeyboard/backend/asset/BackgroundImage;",
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

object EcardPackageIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/hamrokeyboard/backend/ecards/EcardPackage;",
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

object TemplateMessageIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/hamrokeyboard/backend/message/TempleteMessage;",
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)
