package app.adish.patches.lingq

import app.adish.patches.shared.Constants.COMPATIBILITY_LINGQ
import app.adish.patches.shared.createGmsCoreSupportPatch

private const val SPOOFED_SIGNATURE_SHA1 = "ae86639acf06aa48403837819cb50ffd1a386fa3"

@Suppress("unused")
val lingqGmsCoreSupportPatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_LINGQ,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
