package dev.androidtv.patches.zoom.label

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Finds `us.zoom.bizcommon.utils.i.o()`, which decides whether Zoom shows its device status label
 * ("UN-certified", "Beta", or "Test") on the main screen and in meetings.
 *
 * The method returns `true` when the device is not in Zoom's product whitelist, is in the beta list,
 * or is a test build. The label text itself comes from `i.g()`; `o()` only controls whether the
 * label views are visible.
 */
object DeviceStatusLabelVisibilityFingerprint : Fingerprint(
    definingClass = "Lus/zoom/bizcommon/utils/i;",
    name = "o",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(smali = "Lcom/zipow/videobox/vendors/VendorUtil;->isInProductWhiteList()Z"),
        methodCall(smali = "Lcom/zipow/videobox/vendors/VendorUtil;->isInBetaList()Z"),
        methodCall(smali = "Lus/zoom/bizcommon/utils/i;->n()Z"),
    ),
)
