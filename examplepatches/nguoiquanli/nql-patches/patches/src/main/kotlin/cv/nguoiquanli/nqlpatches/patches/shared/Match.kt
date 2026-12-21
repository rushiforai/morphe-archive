package cv.nguoiquanli.nqlpatches.patches.shared

import app.morphe.patcher.Fingerprint

internal fun Fingerprint.uniqueMatch() = matchAll(1..1).single()
