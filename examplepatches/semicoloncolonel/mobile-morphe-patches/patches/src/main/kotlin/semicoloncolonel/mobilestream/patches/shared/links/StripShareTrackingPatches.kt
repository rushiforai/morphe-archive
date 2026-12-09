package semicoloncolonel.mobilestream.patches.shared.links

import semicoloncolonel.mobilestream.patches.espn.shared.Constants as Espn
import semicoloncolonel.mobilestream.patches.fandango.shared.Constants as Fandango
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants as Netflix
import semicoloncolonel.mobilestream.patches.nfl.shared.Constants as Nfl
import semicoloncolonel.mobilestream.patches.primevideo.shared.Constants as PrimeVideo
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants as Tubi
import semicoloncolonel.mobilestream.patches.xumo.shared.Constants as Xumo
import semicoloncolonel.mobilestream.patches.yttv.shared.Constants as YouTubeTv

// ─────────────────────────────────────────────────────────────────────────────
// "Strip tracking from shared links" for the streaming and sports apps. Each
// app shares links through a system share sheet (an ACTION_SEND intent, often
// in a chooser) or copies them to the clipboard, and both pass through the
// share-only path of AffiliateLinkCleaner. What each app adds to its links:
//
//   Fandango at Home  ?cid=share&scid=android&kwid=<id> (util/D0 on 10.24)
//   ESPN              utm_* and ex_cid on links from the server, shared
//                     through com/espn/share/h.createChooser
//   NFL               utm_* on links shared by React Native's ShareModule
//   YouTube TV        utm_* and the si share identifier
//   Tubi              utm_* from ShareHandler.withShareAttribution
//   Xumo Play         ?utm_source=android from ShareKt.share
//   Prime Video       &ref_= from SportsShareViewModel.shareUrl
//   Netflix           trkid and trg on title links
//
// utm_* is dropped from every link; the other names are dropped on the app's
// own host only (HOST_PARAMS in the cleaner).
// ─────────────────────────────────────────────────────────────────────────────

private const val DESCRIPTION_SUFFIX = " Experimental and not yet confirmed on a device."

@Suppress("unused")
val fandangoStripShareTrackingPatch = stripShareTrackingPatch(
    Fandango.COMPATIBILITY,
    description = "Removes the share campaign tags from links you share or copy." + DESCRIPTION_SUFFIX,
)

@Suppress("unused")
val espnStripShareTrackingPatch = stripShareTrackingPatch(
    Espn.COMPATIBILITY,
    description = "Removes campaign tracking tags from links you share or copy." + DESCRIPTION_SUFFIX,
)

@Suppress("unused")
val nflStripShareTrackingPatch = stripShareTrackingPatch(
    Nfl.COMPATIBILITY,
    description = "Removes campaign tracking tags from links you share or copy." + DESCRIPTION_SUFFIX,
)

@Suppress("unused")
val youTubeTvStripShareTrackingPatch = stripShareTrackingPatch(
    YouTubeTv.COMPATIBILITY,
    description = "Removes campaign tags and the share identifier from links you share or copy." +
        DESCRIPTION_SUFFIX,
)

@Suppress("unused")
val tubiStripShareTrackingPatch = stripShareTrackingPatch(
    Tubi.COMPATIBILITY,
    description = "Removes the share attribution tags from links you share or copy." + DESCRIPTION_SUFFIX,
)

@Suppress("unused")
val xumoStripShareTrackingPatch = stripShareTrackingPatch(
    Xumo.COMPATIBILITY,
    description = "Removes the share attribution tag from links you share or copy." + DESCRIPTION_SUFFIX,
)

@Suppress("unused")
val primeVideoStripShareTrackingPatch = stripShareTrackingPatch(
    PrimeVideo.COMPATIBILITY,
    description = "Removes the referral tag from links you share or copy." + DESCRIPTION_SUFFIX,
)

@Suppress("unused")
val netflixStripShareTrackingPatch = stripShareTrackingPatch(
    Netflix.COMPATIBILITY,
    description = "Removes the tracking IDs from title links you share or copy." + DESCRIPTION_SUFFIX,
)
