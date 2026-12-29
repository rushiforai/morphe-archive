/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.widget.LinearLayout;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.ToggleMode;

/** Native feature-entitlement switches, separate from custom feature implementations. */
final class LocketExtraFeatureGateSections {
    private LocketExtraFeatureGateSections() {}

    static void build(LocketExtraDialog self, Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();
        add(self, host, card, LocketSettings.APP_ICON_PICKER, "ic_palette", "locket.app_icon_picker_title", "native app icon picker");
        add(self, host, card, LocketSettings.CAMERA_ROLL_GATE, "ic_photo_library", "locket.camera_roll_access_title", "native camera roll access");
        add(self, host, card, LocketSettings.CAMERA_THEME, "ic_palette", "locket.camera_theme_title", "native camera theme");
        add(self, host, card, LocketSettings.CUSTOM_WIDGET_FRAMES, "ic_integrations", "locket.custom_widget_frames_title", "native custom widget frames");
        add(self, host, card, LocketSettings.LOCKET_VIEWS, "ic_people", "locket.locket_views_title", "native locket views");
        add(self, host, card, LocketSettings.LONG_CAPTIONS_ENTITLEMENT, "ic_text", "locket.long_captions_entitlement_title", "stock long captions entitlement");
        add(self, host, card, LocketSettings.LONGER_VIDEO_ENTITLEMENT, "ic_videocam", "locket.longer_video_entitlement_title", "stock longer video entitlement");
        add(self, host, card, LocketSettings.VIDEO_ENTITLEMENT, "ic_videocam", "locket.video_entitlement_title", "stock video support entitlement");
        add(self, host, card, LocketSettings.PROFILE_BADGE_ENTITLEMENT, "ic_crown", "locket.profile_badge_entitlement_title", "stock gold profile badge entitlement");
        add(self, host, card, LocketSettings.UNLIMITED_FRIENDS_ENTITLEMENT, "ic_people", "locket.unlimited_friends_entitlement_title", "stock unlimited friends entitlement");
        add(self, host, card, LocketSettings.RESTORE_PURCHASES, "ic_person", "locket.restore_purchases_title", "real restore purchases storefront recovery");
        add(self, host, card, LocketSettings.HOME_TRIP_TOP_REFRESH, "ic_refresh", "locket.home_trip_top_refresh_title", "home trip top pull refresh");
        add(self, host, card, LocketSettings.SHOW_GOLD_SUBSCRIBE_BUTTON, "ic_crown", "locket.show_gold_subscribe_button_title", "show stock subscribe gold action");
        self.search.registerSection(content, LocketStrings.t("locket.hidden_features"), card);
    }

    private static void add(LocketExtraDialog self, Activity host, LinearLayout card,
            FeatureBoolSetting feature, String icon, String titleId, String search) {
        self.search.addFeatureToggle(host, card, feature, icon, false, LocketStrings.t(titleId),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.SYSTEM, search, null);
    }
}
