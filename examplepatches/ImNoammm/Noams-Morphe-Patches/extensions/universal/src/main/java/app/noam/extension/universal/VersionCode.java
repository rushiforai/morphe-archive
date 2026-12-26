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

// Changed for Noam's Morphe Patches (December 2026).

package app.noam.extension.universal;

import android.content.pm.PackageInfo;

import androidx.annotation.RequiresApi;

/** Gives the app its real version code back after the patch raised the one in the manifest. */
@SuppressWarnings("unused")
public final class VersionCode {
    private VersionCode() {
    }

    /** The patch puts the app's real version code here. */
    private static int original() {
        return 0;
    }

    @SuppressWarnings("deprecation")
    public static int get(PackageInfo info) {
        return info.versionCode == Integer.MAX_VALUE ? original() : info.versionCode;
    }

    @RequiresApi(28)
    public static long getLong(PackageInfo info) {
        long code = info.getLongVersionCode();
        if ((code & 0xFFFFFFFFL) != Integer.MAX_VALUE) return code;
        // The upper half is versionCodeMajor, which the patch leaves alone.
        return (code & 0xFFFFFFFF00000000L) | original();
    }
}
