package app.gngpatch.patches.oqee.seek

import app.morphe.patcher.Fingerprint

private const val PLAYER_PACKAGE = "Lnet/oqee/core/services/player"

/** Seek state of the anti ad-skipping handler of the first player. */
internal object SeekStateCanSeekFingerprint : Fingerprint(
    definingClass = "$PLAYER_PACKAGE/ads/AntiAdSkippingHandler\$SeekState;",
    name = "canSeek",
    returnType = "Z",
    parameters = listOf("J"),
)

/** Seek state of the anti ad-skipping handler of the v2 player. */
internal object SeekStateV2CanSeekFingerprint : Fingerprint(
    definingClass = "$PLAYER_PACKAGE/v2/ads/AntiAdSkippingHandler\$SeekState;",
    name = "canSeek",
    returnType = "Z",
    parameters = listOf("J"),
)
