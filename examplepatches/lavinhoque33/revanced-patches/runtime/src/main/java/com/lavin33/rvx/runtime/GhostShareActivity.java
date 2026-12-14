/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import app.morphe.extension.shared.runtime.GhostProtocol;
import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** Receives text only. Playback policy (including any prompt) is always applied by YouTube. */
public final class GhostShareActivity extends Activity {
    private static final int OPEN_LINK = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android restores the activity/result relationship itself on recreation.
        if (savedInstanceState != null) return;

        Intent incoming = getIntent();
        if (!Intent.ACTION_SEND.equals(incoming.getAction()) || !"text/plain".equals(incoming.getType())) {
            finish();
            return;
        }

        String link;
        boolean self;
        try {
            link = GhostProtocol.findSharedLink(incoming.getCharSequenceExtra(Intent.EXTRA_TEXT), true);
            // Ignore any sender-supplied referrer when deciding if YouTube shared its own link.
            Uri referrer = incoming.hasExtra(Intent.EXTRA_REFERRER) || incoming.hasExtra(Intent.EXTRA_REFERRER_NAME)
                    ? null : getReferrer();
            self = referrer != null && "android-app".equals(referrer.getScheme())
                    && RuntimeProtocol.YOUTUBE.equals(referrer.getAuthority());
        } catch (RuntimeException malformed) {
            link = null;
            self = false;
        }
        if (link == null) {
            Toast.makeText(this, "No supported YouTube link in this share.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (RuntimeProtocol.trusted(this, RuntimeProtocol.YOUTUBE)) {
            // Never put the selected playable URL into data: an unpatched host cannot open it normally.
            // For-result preserves Android's authenticated calling package, even with a cold host.
            // YouTube strips unknown extras before resolving links. Only pass a short-lived, opaque identifier.
            String id = GhostShareProvider.offer(link, self);
            Intent handoff = new Intent(Intent.ACTION_VIEW, Uri.parse(GhostProtocol.HANDOFF_DATA + id))
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .setComponent(new ComponentName(RuntimeProtocol.YOUTUBE, GhostProtocol.URL_ACTIVITY));
            try {
                startActivityForResult(handoff, OPEN_LINK);
                return;
            } catch (ActivityNotFoundException | SecurityException unavailable) {
                // There is no safe playback fallback.
            }
        }
        finishWithFailure();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OPEN_LINK) {
            if (resultCode == RESULT_OK) finish();
            else finishWithFailure();
        }
    }

    private void finishWithFailure() {
        Toast.makeText(this, "Could not open the link with Ghost mode.", Toast.LENGTH_SHORT).show();
        finish();
    }
}
