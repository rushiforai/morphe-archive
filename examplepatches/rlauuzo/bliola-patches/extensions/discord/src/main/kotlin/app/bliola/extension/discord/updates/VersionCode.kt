/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2470
 *
 * File-Specific License Notice (GPLv3 Section 7 Terms)
 *
 * This file is part of the Morphe project and is licensed under
 * the GNU General Public License version 3 (GPLv3), with the Additional
 * Terms under Section 7 described in the LICENSE file.
 *
 * https://www.gnu.org/licenses/gpl-3.0.html
 *
 * Section 7b: Notice Preservation
 * -------------------------------
 * This entire comment block must be preserved in all copies,
 * distributions, and derivative works of this file, in both
 * original and modified source forms.
 *
 * Portions of this software are provided "AS IS" by the Morphe software project.
 * Any express or implied warranties, including the implied warranties of
 * merchantability and fitness for a particular purpose, are disclaimed.
 */

package app.bliola.extension.discord.updates

import android.annotation.TargetApi
import android.content.pm.PackageInfo
import android.os.Build

/** Reads the version code of an app, and Discord's real one for the app that has the patched one. */
@Suppress("unused")
object VersionCode {
    /** The patch makes this return Discord's version code. */
    @JvmStatic
    private fun original(): Int = 0

    @Suppress("DEPRECATION")
    @JvmStatic
    fun get(info: PackageInfo): Int = if (info.versionCode == Int.MAX_VALUE) original() else info.versionCode

    @TargetApi(Build.VERSION_CODES.P)
    @JvmStatic
    fun getLong(info: PackageInfo): Long =
        if (info.longVersionCode == Int.MAX_VALUE.toLong()) original().toLong() else info.longVersionCode
}
