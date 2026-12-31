/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.feed;

import androidx.annotation.Nullable;

/** HushGram reads the signed in account off Home. Not ported: the sent requests then show for every account. */
public final class HiddenAccounts {
    private HiddenAccounts() {
    }

    @Nullable
    public static String signedInAccount() {
        return null;
    }
}
