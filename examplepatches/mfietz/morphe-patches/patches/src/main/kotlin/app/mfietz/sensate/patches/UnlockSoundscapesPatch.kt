package app.mfietz.sensate.patches

import app.mfietz.sensate.patches.Constants.SENSATE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockSoundscapesPatch = patch(
    name = "Unlock soundscapes",
    description = "Unlocks all premium soundscapes without a Sensate Plus subscription.",
    default = true,
) {
    compatibleWith(SENSATE)

    execute {
        SubscriptionManagerIsSubscribedFingerprint.method.returnEarly(true)
    }
}
