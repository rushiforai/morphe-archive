package io.github.jordanwoodson.patches.kick.ads

import app.morphe.patcher.Fingerprint

// Kick's own Kotlin player classes keep their names and their methods' names.

internal const val AD_EVENT = "Lcom/kick/mobile/playerv3/datazoom/MediaTailorAdEventPayload;"

/** The player's Datazoom monitor, which keeps its MediaTailor session. From 40.35.8 the player owns it, not a view. */
internal const val DATAZOOM_MONITOR = "Lcom/kick/mobile/playerv3/datazoom/DatazoomMonitor;"

/**
 * Where the monitor hands a MediaTailor ad event (adStart, adProgress, adEnd) to every player view registered with it,
 * each of which hands it to React Native: its session's ad observer ends here, and so does the adEnd the monitor makes
 * itself when a session goes while an ad is on.
 */
internal object MediaTailorAdEventFingerprint : Fingerprint(
    definingClass = DATAZOOM_MONITOR, name = "emitMediaTailorAdEvent", returnType = "V", parameters = listOf(AD_EVENT),
)
