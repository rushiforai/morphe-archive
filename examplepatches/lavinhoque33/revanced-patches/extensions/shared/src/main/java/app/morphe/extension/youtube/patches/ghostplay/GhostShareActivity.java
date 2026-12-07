/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Share target for the links that other apps share as text. The link opens the same way as a video link
 * that another app opens: normally, in Ghost mode, or after asking.
 * <p>
 * The target is only enabled while its setting is on. It reads the shared text and nothing else of the intent:
 * no stream, no other extra, and no flag.
 */
public class GhostShareActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            handleShare(getIntent());
        } catch (Exception ex) {
            Logger.printException(() -> "onCreate failure", ex);
        }
        finish();
    }

    private void handleShare(Intent intent) {
        if (!GhostPlayPatch.isEnabled() || !Settings.GHOST_PLAY_EXTERNAL_LINKS_SHARE.get()) {
            // The component stays enabled after the settings are gone, and then it removes itself.
            GhostExternalLinks.setShareTargetEnabled(this, false);
            return;
        }
        if (!Intent.ACTION_SEND.equals(intent.getAction()) || !"text/plain".equals(intent.getType())) {
            return;
        }

        String link = GhostExternalLinks.findSharedLink(readSharedText(intent));
        if (link == null) {
            Utils.showToastShort(str("morphe_ghost_play_share_no_link_toast"));
            return;
        }
        boolean sharedByApp = !GhostExternalLinks.isExternalOrigin(intent, getReferrer(), getPackageName());
        GhostExternalLinks.openSharedLink(this, link, sharedByApp);
    }

    @Nullable
    private static CharSequence readSharedText(Intent intent) {
        try {
            return intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
        } catch (RuntimeException ex) {
            // The other app sent something else than text.
            return null;
        }
    }
}
