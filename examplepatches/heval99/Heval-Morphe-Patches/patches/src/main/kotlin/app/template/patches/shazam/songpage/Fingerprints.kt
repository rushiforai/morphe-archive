package app.template.patches.shazam.songpage

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// The song page's section models are R8-renamed data classes, found through their toString() prefix.

/** The toString of a section model starting with [prefix]. */
internal open class SongPageSectionFingerprint(prefix: String) : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string(prefix, StringComparisonType.STARTS_WITH)),
)

internal object ConcertsSectionFingerprint : SongPageSectionFingerprint("ArtistEventsUiModel(localArtistEvents=")
internal object TopSongsSectionFingerprint : SongPageSectionFingerprint("AppleMusicTopSongsUiModel(artistAdamId=")
internal object VideoSectionFingerprint : SongPageSectionFingerprint("VideoUiModel(url=")
internal object RelatedSongsSectionFingerprint : SongPageSectionFingerprint("RelatedSongsUiModel(musicDetailsTrackKey=")
internal object AnnouncementSectionFingerprint : SongPageSectionFingerprint("TrackPageAnnouncementUiModel(title=")
