/*
 * Copyright (C) 2027 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.loki.extension;

import android.content.Context;

/** The account menu's storage card. */
@SuppressWarnings("unused")
public final class PhotosStorage {
    private PhotosStorage() {}

    /**
     * Google's server can send a ready-made storage card ("x% of 15 GB used"), which Photos shows instead of its own.
     * It knows nothing of the Pixel offer, so Photos' own card ("Unlimited storage") stays while that is on, and no
     * card at all while promos are hidden.
     */
    public static Object serverCard(Object card) {
        try {
            if (card == null) return null;
            Context context = LokiLog.application();
            if (context == null) return card;
            boolean unlimited = MenuInfo.on(context, "app.loki.menu.pixelspoof") && PhotosDevice.uploadsFree();
            if (!unlimited && !LokiSwitches.hidePromos()) return card;
            LokiLog.debug("photos: Google's own storage card left out");
            return null;
        } catch (Throwable error) {
            return card;
        }
    }
}
