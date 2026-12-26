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
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.toggle;

import android.content.Context;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Collections;
import java.util.Set;

import app.hushpinterest.extension.pinterest.privacy.RecentsPreview;
import app.hushpinterest.extension.shared.L10n;

/** The Privacy page: what Pinterest reports, and what this phone remembers. */
@SuppressWarnings("deprecation")
final class PrivacyPage {
    private PrivacyPage() {}

    static void add(HushPinterestPreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        if (!Collections.disjoint(build, PatchFamily.PRIVACY_PAGE)) {
            PreferenceCategory privacy = category(screen, L10n.t("Privacy"));
            patchToggle(privacy, context, build, PatchFamily.DISABLE_ANALYTICS, Settings.DISABLE_ANALYTICS,
                    L10n.t("Disable analytics"), L10n.t("Stops usage reports and analytics tasks. Restart after turning "
                        + "off or pausing. Google's analytics stays off "
                        + "until you patch again without Disable analytics."), SettingsIcons.BLOCK);
            // Its own hooks: a build where Pinterest's invite logger or direct share wasn't found has no row
            // for Plain pin links, and then the row above it doesn't point at a switch that isn't there.
            boolean plainLinks = build.contains(PatchFamily.STRIP_LINK_TRACKING) && PatchFamily.Capability.PLAIN_PIN_LINKS.installed();
            patchToggle(privacy, context, build, PatchFamily.STRIP_LINK_TRACKING, Settings.STRIP_LINK_TRACKING,
                    L10n.t("Strip link tracking"), plainLinks
                        ? L10n.t("Removes tracking tags from copied and shared links. "
                            + "Short pin.it links stay unchanged unless Plain pin links is on.")
                        : L10n.t("Removes tracking tags from copied and shared links. "
                            + "Short pin.it links stay unchanged."), SettingsIcons.LINKS);
            if (plainLinks) {
                privacy.addPreference(mark(toggle(context, Settings.PLAIN_PIN_LINKS, L10n.t("Plain pin links"),
                        L10n.t("Replaces short and country-site pin links with pinterest.com links that don't identify who shared them. "
                                + "Unknown copied short links change only if a background check finds the pin. "
                                + "Sharing doesn't wait for that check.")),
                        SettingsIcons.LINKS));
            }
            patchToggle(privacy, context, build, PatchFamily.HIDE_ADVERTISING_ID, Settings.HIDE_ADVERTISING_ID,
                    L10n.t("Hide advertising ID"), L10n.t("Shows an empty ad ID with tracking limited, as if you deleted "
                        + "it in Android. Also stops Google's Block Store from keeping Pinterest's browser ID across reinstalls."),
                        SettingsIcons.BLOCK);
            // Android has the call from 13 on, so older Android isn't offered the switch.
            if (RecentsPreview.supported()) {
                patchToggle(privacy, context, build, PatchFamily.HIDE_RECENTS_PREVIEW, Settings.HIDE_RECENTS_PREVIEW,
                        L10n.t("Hide recent apps preview"), L10n.t("Keeps Pinterest's picture off Android's recent apps "
                            + "screen, so the boards and searches you had open don't show there. Screenshots still work. "
                            + "The change shows the next time you leave Pinterest."), SettingsIcons.BLOCK);
            }
            patchToggle(privacy, context, build, PatchFamily.LIKE_COMMENT_HISTORY, Settings.LIKE_COMMENT_HISTORY,
                    L10n.t("Like and comment history"),
                    L10n.t("Keeps a list of the pins you like and the comments you post. Open it from Your likes and "
                        + "comments below. The list stays on this phone."), SettingsIcons.UPDATES);
            // The list it keeps, on the phone only, whether the switch is on or not.
            if (build.contains(PatchFamily.LIKE_COMMENT_HISTORY)) {
                privacy.addPreference(mark(new ActivityHistoryPreference(context), SettingsIcons.UPDATES));
            }
            // A patch-time fact with no switch: an explanation, so it takes the info mark.
            if (build.contains(PatchFamily.REMOVE_AD_TRACKING_PERMISSIONS)) {
                privacy.addPreference(mark(info(context, L10n.t("Remove ad tracking permissions"),
                        L10n.t("Pinterest can no longer use Google's ad ID permission or Android's ad services. "
                            + "This was set when you patched. Patch again without it to bring them back.")),
                        SettingsIcons.ABOUT));
            }
            if (build.contains(PatchFamily.SPOOF_SIGNATURE)) {
                privacy.addPreference(mark(info(context, L10n.t("Spoof signature for Google sign-in"),
                        L10n.t("Helps Google sign-in with XSpoofSignatures, or with microG-RE when GmsCore support is "
                            + "patched in too. Stock Google Play services ignores it. Set when patching. Patch again "
                            + "without it to remove it.")),
                        SettingsIcons.ABOUT));
            }
            if (build.contains(PatchFamily.GMS_CORE_SUPPORT)) {
                String mismatch = MicroGTarget.mismatch(context);
                privacy.addPreference(mark(info(context, L10n.t("GmsCore support"), mismatch != null ? mismatch
                        : L10n.t("Google sign-in and push notifications go through microG-RE instead of Google Play "
                            + "services, so microG-RE has to stay installed. Set when patching. Patch again without it "
                            + "to go back.")),
                        SettingsIcons.ABOUT));
            }
            // Every switch with the red !, in one list with one tap to turn them all off.
            if (PinterestSees.inBuild(build)) {
                privacy.addPreference(mark(new PinterestSeesPreference(page, context), SettingsIcons.MENU));
            }
        }
    }
}
