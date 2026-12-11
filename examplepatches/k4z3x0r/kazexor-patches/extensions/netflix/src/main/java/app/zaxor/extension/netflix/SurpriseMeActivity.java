/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/SurpriseMeActivity.java
// Java / Android API 26+ / Screenless launcher target opening a random genre from NetflixGenreCatalog

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.util.Random;

/**
 * Screenless launcher shortcut target that opens a random curated Netflix genre inside the app.
 */
@SuppressWarnings("unused")
public final class SurpriseMeActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NetflixSettings.init(this);
        if (!NetflixSettings.isActive(NetflixPatchFeature.HIDDEN_CATEGORIES)) {
            Toast.makeText(this, NetflixI18n.t(
                    "Thể loại ẩn đang tắt hoặc đang tạm dừng.",
                    "Hidden Categories is disabled or paused."), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        NetflixAppLock.ensureUnlocked(this, this::launchRandomGenreAndFinish);
    }

    private void launchRandomGenreAndFinish() {
        try {
            NetflixGenreCatalog.CatalogData catalog = NetflixGenreCatalog.loadFromAssets(this);
            NetflixGenreCatalog.GenreEntry picked = NetflixGenreCatalog.pickRandom(catalog.entries, new Random());
            if (picked == null) {
                Toast.makeText(this, NetflixI18n.t("Không có thể loại ẩn nào.", "No categories available."), Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(NetflixGenreCatalog.buildGenreUrl(picked.id)));
                intent.setPackage(getPackageName());
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        } catch (Throwable t) {
            NetflixLogger.error("SurpriseMeActivity failed", t);
            Toast.makeText(this, NetflixI18n.t("Không thể mở thể loại ngẫu nhiên.", "Could not open random category."), Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
