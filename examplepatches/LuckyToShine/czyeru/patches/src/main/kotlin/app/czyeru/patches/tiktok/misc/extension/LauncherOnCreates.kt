/*
 * Adapted from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, GPL-3.0.
 */
package app.czyeru.patches.tiktok.misc.extension

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/** Each onCreate the app's main screen can start from. czyeru targets TikTok only, not Lite. */
@Suppress("UNUSED_PARAMETER")
internal fun BytecodePatchContext.launcherOnCreates(packageName: String): List<MutableMethod> =
    listOf(MainActivityOnCreateFingerprint.method)
