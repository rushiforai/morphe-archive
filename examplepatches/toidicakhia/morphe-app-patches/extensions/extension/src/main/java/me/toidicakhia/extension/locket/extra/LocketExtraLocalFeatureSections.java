package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.captions.social.LocketSocialCaptionSettings;
import me.toidicakhia.extension.locket.displaytime.PostCaptureTimeSettings;
import me.toidicakhia.extension.locket.reactions.ScopedReactionEditorDialog;
import me.toidicakhia.extension.locket.reply.LocketReplySettings;
import me.toidicakhia.extension.locket.reply.LocketReplyToLocketBridge;
import me.toidicakhia.extension.locket.theme.LocketThemeStudio;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.unread.LocketUnreadSettings;

/** One settings host; these patches do not insert competing rows into native Privacy Compose. */
final class LocketExtraLocalFeatureSections {
    private LocketExtraLocalFeatureSections() {}

    static void buildTheme(LocketExtraDialog self, Activity host, LinearLayout card) {
        if (!LocketSettings.isApplied("customThemeStudio")) return;
        TextView row = self.ui.addActionRow(card, "ic_palette", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT, "Custom Theme Studio",
                "Native window colors and selected Compose tokens; local and independent of OLED.",
                LocketTheme.COLOR_WHITE, () -> LocketThemeStudio.openSettings(host));
        self.search.registerSearchEntry(row, null, "custom theme studio palette gradient colors", "",
                LocketExtraDialog.FilterCategory.APPEARANCE, null);
    }

    static void buildFeatures(LocketExtraDialog self, Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();
        if (LocketSettings.isApplied("postCaptureTimeDisplay")) {
            action(self, card, "Displayed capture time", "Local History text only; timestamp and upload are unchanged.",
                    () -> PostCaptureTimeSettings.openSettings(host),
                    "display capture time history local timestamp", LocketExtraDialog.FilterCategory.SYSTEM);
        }
        if (LocketSettings.isApplied("scopedReactionSelection")) {
            action(self, card, "Reactions by friend & Locket", "Default off; only your explicit stock reaction taps.",
                    () -> ScopedReactionEditorDialog.show(host),
                    "reaction per friend per moment locket emoji", LocketExtraDialog.FilterCategory.CAPTIONS);
        }
        if (LocketSettings.isApplied("unreadCountSpoof")) {
            action(self, card, "Local unread count", "Default off; changes the local count, never read state.",
                    () -> LocketUnreadSettings.openSettings(host),
                    "local unread pill count spoof display", LocketExtraDialog.FilterCategory.PRIVACY);
        }
        if (LocketSettings.isApplied("localAccountArchive")) {
            action(self, card, "Export local account archive", "Account/friend info and available own photos in a local ZIP; no secrets.",
                    () -> me.toidicakhia.extension.locket.account.LocketLocalArchive.openSettings(host),
                    "account export friends information local own photos download archive", LocketExtraDialog.FilterCategory.PRIVACY);
            self.search.addFeatureToggle(host, card, LocketSettings.LOCAL_ACCOUNT_ARCHIVE, "ic_save", false,
                    "Retain own captured photos", me.toidicakhia.extension.locket.ui.LocketSheetComponents.ToggleMode.LIVE,
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    "retain own captured private photos archive from now on", null);
        }
        if (LocketSocialCaptionSettings.MAP_LOCATION_CAPTION.isApplied()
                || LocketSocialCaptionSettings.INSTAGRAM_CAPTION.isApplied()) {
            action(self, card, "Social captions", "Optional local Map/Instagram-branded static captions.",
                    () -> LocketSocialCaptionSettings.openSettings(host),
                    "map location instagram caption custom static", LocketExtraDialog.FilterCategory.CAPTIONS);
        }
        if (LocketSettings.isApplied(LocketReplySettings.EDITOR)
                || LocketSettings.isApplied(LocketReplySettings.CAPTURE)
                || LocketSettings.isApplied(LocketReplySettings.HANDOFF)) {
            action(self, card, "Reply to Locket", "Local original-reference editor; ordinary photo sharing only.",
                    () -> LocketReplyToLocketBridge.openSettings(host),
                    "reply local photo reference editor gallery camera", LocketExtraDialog.FilterCategory.CAMERA);
        }
        if (card.getChildCount() > 0) {
            self.search.registerSection(content, LocketStrings.t("locket.local_features"), card);
        }
    }

    private static void action(LocketExtraDialog self, LinearLayout card, String title, String note,
            Runnable click, String search, LocketExtraDialog.FilterCategory category) {
        TextView row = self.ui.addActionRow(card, "ic_settings", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT, title, note, LocketTheme.COLOR_WHITE, click);
        self.search.registerSearchEntry(row, null, search, "", category, null);
    }
}
