/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushpinterest.extension.pinterest.settings;

import static app.hushpinterest.extension.pinterest.settings.SettingsRows.category;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.info;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.mark;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.patchToggle;

import android.content.Context;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Set;

import app.hushpinterest.extension.shared.L10n;

/** The Links and Notifications pages, and the list of Pinterest's own settings. */
@SuppressWarnings("deprecation")
final class LinksPage {
    private LinksPage() {}

    static void add(HushPinterestPreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        // In every build: a patched Pinterest isn't verified for its own links, so Android opens them
        // here only for the addresses selected on the app's Open by default page.
        PreferenceCategory links = category(screen, L10n.t("Links"));
        patchToggle(links, context, build, PatchFamily.EXTERNAL_BROWSER, Settings.EXTERNAL_BROWSER,
                L10n.t("Open links in your browser"), L10n.t("Opens a pin's Visit link and profile websites in your browser."), SettingsIcons.LINKS);
        links.addPreference(mark(page.supportedLinksRow(context), SettingsIcons.LINKS));
        // An explanation, not a control: the info mark says so, as it does for Version on About.
        links.addPreference(mark(info(context, L10n.t("Selecting links by hand"),
                L10n.t("Android sends pinterest.com and pin.it links to a patched Pinterest only after you select "
                    + "those addresses for it. Selecting them sends their links here. Your other link settings "
                    + "stay as they are.")),
                SettingsIcons.ABOUT));

        // Only with one of its patches: Firebase signs a patched Pinterest up for push notifications
        // only when it names Pinterest's own certificate (PushNotifications), and the Inbox's Updates
        // section is Pinterest's own list of notices.
        if (build.contains(PatchFamily.FIX_PUSH_NOTIFICATIONS) || build.contains(PatchFamily.HIDE_INBOX_UPDATES)) {
            PreferenceCategory notifications = category(screen, L10n.t("Notifications"));
            patchToggle(notifications, context, build, PatchFamily.FIX_PUSH_NOTIFICATIONS, Settings.FIX_PUSH_NOTIFICATIONS,
                    L10n.t("Fix push notifications"),
                    L10n.t("Lets a patched Pinterest sign up for push notifications, which it can't do on its own. A "
                        + "change applies the next time Pinterest starts."), SettingsIcons.BELL);
            patchToggle(notifications, context, build, PatchFamily.HIDE_INBOX_UPDATES, Settings.HIDE_INBOX_UPDATES,
                    L10n.t("Hide Inbox updates"),
                    L10n.t("Leaves the Updates section out of your Inbox, and Pinterest doesn't load it. Your messages "
                        + "stay. The change shows the next time you open the Inbox."), SettingsIcons.BELL);
            notifications.addPreference(mark(page.notificationSettingsRow(context), SettingsIcons.BELL));
        }

        // In every build: where Pinterest keeps its own controls for what no switch here covers. The
        // rows name each path in Pinterest's own words where the build has them (NativeControls).
        PreferenceCategory pinterest = category(screen, L10n.t("Pinterest's own settings"));
        pinterest.addPreference(mark(info(context, L10n.t("Finding them"),
                L10n.t("Open Pinterest's settings from the gear on your Saved tab. HushPinterest doesn't change any of "
                    + "these.")), SettingsIcons.ABOUT));
        for (NativeControls.Control control : NativeControls.controls(context)) {
            pinterest.addPreference(mark(info(context, control.title, NativeControls.summary(context, control)),
                    SettingsIcons.SETTINGS));
        }
    }
}
