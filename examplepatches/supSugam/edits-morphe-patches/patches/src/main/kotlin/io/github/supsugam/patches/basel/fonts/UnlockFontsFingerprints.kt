package io.github.supsugam.patches.basel.fonts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

internal const val FLAG_IMPORT_FONT = 36333207121064509L
internal const val FLAG_FONT_BENGUIAT = 36335779806935395L
internal const val FLAG_FONT_GHOST = 36335779806476637L
internal const val FLAG_FONT_NEW_YEAR = 36335779807328617L
internal const val FLAG_FONT_STRANGER_THINGS = 36335779807197543L
internal const val FLAG_FONT_TAB_SEASONAL = 36335779806542174L
internal const val FLAG_FONT_TAB_SAVED = 36335754036672841L
internal const val FLAG_FONT_TAB_FEATURED = 36335754036738378L
internal const val FLAG_FONT_COLLECTION_A = 36335689612163358L
internal const val FLAG_FONT_COLLECTION_B = 36336144878697032L

internal object FontProviderCreateFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf(),
    strings = listOf("benguiat_pro_itc_bold_condensed", "ghost", "new_year", "stranger_things"),
    filters = listOf(
        literal(FLAG_IMPORT_FONT),
        literal(FLAG_FONT_TAB_SEASONAL),
    ),
)

internal object SavedFontTabFlagFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lcom/instagram/common/session/UserSession;"),
    filters = listOf(literal(FLAG_FONT_TAB_SAVED)),
)

internal object FeaturedFontTabFlagFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lcom/instagram/common/session/UserSession;"),
    filters = listOf(literal(FLAG_FONT_TAB_FEATURED)),
)

internal object SeasonalFontCategoryMethodFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "Lcom/instagram/common/session/UserSession;",
        "Z",
        "Z",
        "Z",
        "Z",
        "Z",
        "Z",
    ),
    strings = listOf("new_year"),
    filters = listOf(literal(FLAG_FONT_NEW_YEAR)),
)
