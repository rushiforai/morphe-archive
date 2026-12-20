/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.linkedin.extension;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;

/**
 * Invisible screen behind the items Jigar Morphe adds to a post's ⋯ menu (jigarmorphe://post/...): does the action
 * and closes. LinkedIn opens the item's URL with an ACTION_VIEW intent.
 */
@SuppressWarnings("unused")
public final class PostActionActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Uri uri = getIntent() == null ? null : getIntent().getData();
            if (uri != null && PostMenu.SCHEME.equals(uri.getScheme()) && PostMenu.HOST.equals(uri.getHost())) {
                PostMenu.perform(this, uri);
            }
        } catch (Throwable t) {
            Diagnostics.error("post action failed", t);
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
