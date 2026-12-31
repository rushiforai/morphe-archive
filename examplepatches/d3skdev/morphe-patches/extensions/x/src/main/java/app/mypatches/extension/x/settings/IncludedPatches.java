// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x.settings;

/** Each selected patch rewrites its method here to return true, so only its switches are shown. */
final class IncludedPatches {
    private IncludedPatches() {
    }

    static boolean disableVideoLoop() {
        return false;
    }

    static boolean videoScreenTimeout() {
        return false;
    }

    static boolean closePopup() {
        return false;
    }

    static boolean showViewCount() {
        return false;
    }
}
