/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.direct;

import android.content.Context;
import android.view.Menu;

import java.util.List;

/** HushGram's per chat Seen choice, which wasn't ported. */
final class SeenChoiceButton {
    static final String TAG = "vetra_seen_choice";

    private SeenChoiceButton() {
    }

    static boolean addChoices(Context context, Menu menu, int group, List<Runnable> actions) {
        return false;
    }
}
