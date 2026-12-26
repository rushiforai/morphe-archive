package dev.androidtv.patches.zoom.unlock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * Finds the two device-compatibility gates in `LauncherActivity.onResume()`.
 *
 * In Zoom for Home TV 6.7.0.9021, `onResume()` calls two methods and branches on their boolean
 * results:
 *
 * - `VendorUtil.isInProductWhiteList()` rejects devices outside Zoom's product list.
 * - `VendorUtil.hasZoomForTVFeature()` requires the `com.zoom.zoomforhome.tv` feature.
 *
 * The fingerprint matches both calls and the `move-result` instruction that immediately follows
 * each one. Those two results are replaced with `true`; the calls themselves and every other check
 * in the method are left alone.
 */
object LauncherOnResumeFingerprint : Fingerprint(
    definingClass = "Lus/zoom/zoompresence/LauncherActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(smali = "Lcom/zipow/videobox/vendors/VendorUtil;->isInProductWhiteList()Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        methodCall(smali = "Lcom/zipow/videobox/vendors/VendorUtil;->hasZoomForTVFeature()Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
