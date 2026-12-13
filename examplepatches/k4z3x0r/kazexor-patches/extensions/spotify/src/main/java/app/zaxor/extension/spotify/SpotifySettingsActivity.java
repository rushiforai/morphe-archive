/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySettingsActivity.java
// Java 8 / Android API 26+ / Deep-link & launcher shortcut host Activity for Spotify X0R Hub

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;

@SuppressWarnings("unused")
public final class SpotifySettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SpotifySettings.init(this);
        SpotifyAppLock.ensureUnlocked(this, new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;
                SpotifySettingsDialog dlg = new SpotifySettingsDialog(SpotifySettingsActivity.this);
                dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        if (!isFinishing()) finish();
                    }
                });
                dlg.show();
            }
        });
    }
}
