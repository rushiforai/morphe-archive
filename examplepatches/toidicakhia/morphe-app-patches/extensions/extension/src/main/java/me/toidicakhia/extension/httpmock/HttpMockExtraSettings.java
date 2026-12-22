/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.httpmock;

import android.content.Context;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * Runtime switches for the HTTP Sniffer Extra panel. Every switch defaults to on,
 * so a fresh install behaves like the standalone feature patches.
 *
 * <p>The payload is patched to read the public static FLAG_* fields directly with
 * {@code sget-boolean}; this avoids adding method references to a dex that is
 * already at the 65,536 method-id ceiling.
 */
public final class HttpMockExtraSettings {

    public static final BoolSetting BLOCK_ADS = new BoolSetting(
            "httpmock_extra_block_ads", true, HttpMockExtraPreferences.PROVIDER)
            .desc("Blocks banner, interstitial and rewarded ads.");

    public static final BoolSetting UNLOCK_FEATURES = new BoolSetting(
            "httpmock_extra_unlock_features", true, HttpMockExtraPreferences.PROVIDER)
            .desc("Removes pro feature limits on forwarding, cURL copy, bulk rules and decrypt.");

    public static final BoolSetting AI_PROFESSIONAL = new BoolSetting(
            "httpmock_extra_ai_professional", true, HttpMockExtraPreferences.PROVIDER)
            .desc("Grants the AI assistant the Professional tier entitlement.");

    public static final BoolSetting UNLOCK_THEMES = new BoolSetting(
            "httpmock_extra_unlock_themes", true, HttpMockExtraPreferences.PROVIDER)
            .desc("Unlocks every theme color and removes theme purchase prompts.");

    public static volatile boolean FLAG_BLOCK_ADS = true;
    public static volatile boolean FLAG_UNLOCK_FEATURES = true;
    public static volatile boolean FLAG_AI_PROFESSIONAL = true;
    public static volatile boolean FLAG_UNLOCK_THEMES = true;

    private HttpMockExtraSettings() {}

    public static synchronized void sync() {
        FLAG_BLOCK_ADS = BLOCK_ADS.get();
        FLAG_UNLOCK_FEATURES = UNLOCK_FEATURES.get();
        FLAG_AI_PROFESSIONAL = AI_PROFESSIONAL.get();
        FLAG_UNLOCK_THEMES = UNLOCK_THEMES.get();
    }

    public static synchronized void reload(Context context) {
        if (context != null) {
            HttpMockExtraPreferences.init(context);
        }
        sync();
    }

    public static boolean adsEnabled() {
        return BLOCK_ADS.get();
    }

    public static boolean featureRestrictionsUnlocked() {
        return UNLOCK_FEATURES.get();
    }

    public static boolean aiProfessionalEnabled() {
        return AI_PROFESSIONAL.get();
    }

    public static boolean themesUnlocked() {
        return UNLOCK_THEMES.get();
    }

    public static void reset(Context context) {
        BLOCK_ADS.set(context, true);
        UNLOCK_FEATURES.set(context, true);
        AI_PROFESSIONAL.set(context, true);
        UNLOCK_THEMES.set(context, true);
        reload(context);
    }
}
