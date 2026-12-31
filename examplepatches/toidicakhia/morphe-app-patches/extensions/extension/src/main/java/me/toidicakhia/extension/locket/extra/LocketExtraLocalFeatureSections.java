package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.displaytime.PostCaptureTimeSettings;
import me.toidicakhia.extension.locket.theme.LocketThemeStudio;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.unread.LocketUnreadSettings;

/** One settings host; these patches do not insert competing rows into native Privacy Compose. */
final class LocketExtraLocalFeatureSections {
    private LocketExtraLocalFeatureSections() {}

    static void buildTheme(LocketExtraDialog self, Activity host, LinearLayout card) {
        if (!LocketSettings.isApplied("customThemeStudio")) return;
        TextView row = self.ui.addActionRow(card, "ic_palette", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.local_theme_title"),
                LocketStrings.t("locket.local_theme_description"),
                LocketTheme.COLOR_WHITE, () -> LocketThemeStudio.openSettings(host));
        self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(row), null,
                "custom theme studio palette gradient colors", "",
                LocketExtraDialog.FilterCategory.APPEARANCE, null);
    }

    static void buildFeatures(LocketExtraDialog self, Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();
        if (LocketSettings.isApplied("postCaptureTimeDisplay")) {
            action(self, card, LocketStrings.t("locket.local_display_time_title"),
                    LocketStrings.t("locket.local_display_time_description"),
                    () -> PostCaptureTimeSettings.openSettings(host),
                    "display capture time history local timestamp", LocketExtraDialog.FilterCategory.SYSTEM);
        }
        if (LocketSettings.isApplied("unreadCountSpoof")) {
            action(self, card, LocketStrings.t("locket.local_unread_title"),
                    LocketStrings.t("locket.local_unread_description"),
                    () -> LocketUnreadSettings.openSettings(host),
                    "local unread pill count spoof display", LocketExtraDialog.FilterCategory.PRIVACY);
        }
        if (LocketSettings.isApplied("localAccountArchive")) {
            action(self, card, LocketStrings.t("locket.local_archive_title"),
                    LocketStrings.t("locket.local_archive_description"),
                    () -> me.toidicakhia.extension.locket.account.LocketLocalArchive.openSettings(host),
                    "account export friends information local own photos download archive", LocketExtraDialog.FilterCategory.PRIVACY);
            self.search.addFeatureToggle(host, card, LocketSettings.LOCAL_ACCOUNT_ARCHIVE, "ic_save", false,
                    LocketStrings.t("locket.local_archive_retain_photos"),
                    me.toidicakhia.extension.locket.ui.LocketSheetComponents.ToggleMode.LIVE,
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    "retain own captured private photos archive from now on", null);
        }
        if (card.getChildCount() > 0) {
            self.search.registerSection(content, LocketStrings.t("locket.local_features"), card);
        }
    }

    private static void action(LocketExtraDialog self, LinearLayout card, String title, String note,
            Runnable click, String search, LocketExtraDialog.FilterCategory category) {
        TextView row = self.ui.addActionRow(card, "ic_settings", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT, title, note, LocketTheme.COLOR_WHITE, click);
        self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(row), null, search, "", category, null);
    }
}
