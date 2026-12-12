/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSettingsActivity.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.os.Bundle;

/**
 * Deep-link and launcher shortcut entry Activity ({@code zaxor-netflix://settings}) that hosts
 * {@link NetflixSettingsDialog} cleanly without modifying Netflix's navigation graph.
 */
@SuppressWarnings("unused")
public final class NetflixSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getIntent() != null && getIntent().getBooleanExtra("x0r_soft_reload_sacrifice", false)) {
            if (savedInstanceState != null) {
                finish();
            }
            return;
        }
        NetflixSettings.init(this);
        NetflixAppLock.ensureUnlocked(this, new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                NetflixSettingsDialog.show(NetflixSettingsActivity.this, new Runnable() {
                    @Override
                    public void run() {
                        if (!isFinishing()) {
                            finish();
                        }
                    }
                });
            }
        });
    }
}
