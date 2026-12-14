package app.template.patches.shazam.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// The classes below are R8-renamed, so each is found through its data class toString(), whose
// prefix string is unique in the dex (the names are 17.2.0's).

// AppleMusicUpsellCardItem (a10): the "Try Apple Music free for 1 month" card that the Library tab
// puts first in its Recent Shazams row.
internal object AppleMusicUpsellCardItemToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("AppleMusicUpsellCardItem(title=", StringComparisonType.STARTS_WITH)),
)

// AppleMusicUpsellUiModel (h10): the "Get 1 month of Apple Music free" banner of the "Open song in"
// sheet.
internal object AppleMusicUpsellUiModelToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("AppleMusicUpsellUiModel(text=", StringComparisonType.STARTS_WITH)),
)

// BottomSheetDefaultStreamingProviderSelectorUiModel (xv0): the state of the "Open song in" sheet,
// which holds that banner (null = no banner).
internal object StreamingProviderSelectorUiModelToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("BottomSheetDefaultStreamingProviderSelectorUiModel(streamingProviders=", StringComparisonType.STARTS_WITH),
    ),
)

// AppleMusicClassicalAnnouncement (wz): the "Get Apple Music Classical" card of the home screen.
internal object AppleMusicClassicalAnnouncementToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("AppleMusicClassicalAnnouncement(title=", StringComparisonType.STARTS_WITH)),
)
