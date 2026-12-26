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
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.mark;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.patchToggle;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.toggle;

import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Collections;
import java.util.Set;

import app.hushpinterest.extension.pinterest.ads.BlockedPeople;
import app.hushpinterest.extension.pinterest.ads.SeenPins;
import app.hushpinterest.extension.pinterest.settings.SettingsRows.Row;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;

/** The Feed page: what Home, search and related pins leave out. */
@SuppressWarnings("deprecation")
final class FeedPage {
    private FeedPage() {}

    static void add(HushPinterestPreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        if (!Collections.disjoint(build, PatchFamily.FEED_PAGE)) {
            PreferenceCategory feed = category(screen, L10n.t("Feed"));
            if (build.contains(PatchFamily.HIDE_ADS)) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_ADS, L10n.t("Hide ads"),
                        PatchFamily.HIDE_ADS.coverageSummary(L10n.t("Removes promoted pins from your home feed, "
                            + "search, related pins and boards, and hides "
                            + "panels that only hold ads."))), SettingsIcons.BLOCK));
            }
            if (build.contains(PatchFamily.HIDE_AI_PINS)) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_AI_PINS, L10n.t("Hide AI-labeled pins"),
                        PatchFamily.HIDE_AI_PINS.coverageSummary(L10n.t("Removes pins that Pinterest labels as made "
                            + "or changed with AI from your home feed, search, related pins and other people's boards. "
                            + "AI images without the label still show."))), SettingsIcons.BLOCK));
                // Its own switch on the same list hook, so a build where that hook didn't go in has no row for it.
                if (PatchFamily.Capability.FEED_AI_PINS.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.HIDE_AI_SELF_DESCRIBED, L10n.t("Hide pins that say they're AI"),
                            L10n.t("Removes pins without the label whose title or description calls them AI art, "
                                + "or that come from an AI image site. It goes by their words, so some still show.")),
                            SettingsIcons.BLOCK));
                }
                // The grid cell's draw, touch and click hooks: no row where they didn't go in.
                if (PatchFamily.Capability.BLUR_AI_PINS.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.BLUR_AI_PINS, L10n.t("Blur AI pins instead"),
                            L10n.t("Pins the two switches above would take out stay in place, blurred, with the reason "
                                + "on top. Tap one to see it until you restart Pinterest. Video pins still go.")), SettingsIcons.BLOCK));
                }
                // Pinterest's Gen AI interests cut AI pins where they're picked, before any list reaches the hook.
                feed.addPreference(mark(page.pinterestAiSetting(context), SettingsIcons.OPENING));
                // The pin's label getter has a hook of its own, so a build without it has no row for it (#48).
                if (PatchFamily.Capability.AI_LABEL.installed()) {
                    feed.addPreference(mark(new AiLabelPreference(context), SettingsIcons.SETTINGS));
                }
                // The label's request field and early bind go in together or not at all (#48).
                if (PatchFamily.Capability.AI_LABEL_FIRST.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.AI_LABEL_FIRST, L10n.t("Show the AI label right away"),
                            L10n.t("A pin Pinterest labels as AI shows its label as soon as its page opens, not after "
                                + "the likes load. Restart Pinterest to see the change.")), SettingsIcons.OPENING));
                }
            }
            patchToggle(feed, context, build, PatchFamily.HIDE_SHOPPING, Settings.HIDE_SHOPPING,
                    L10n.t("Hide shopping and product pins"), L10n.t("Hides product pins, shopping stories, other "
                        + "people's shop boards, Shop the look under pins and a Deal Board tab on Home. Your own "
                        + "boards and a pin's Visit button stay."), SettingsIcons.BLOCK);
            // Its own switch on Hide shopping's list hook, so a build where that hook didn't go in has no row for it (#6).
            if (build.contains(PatchFamily.HIDE_SHOPPING) && PatchFamily.Capability.FEED_SHOPPING.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_PAID_LINKS, L10n.t("Hide Paid link pins"),
                        L10n.t("Removes pins tagged Paid link, whose links pay their creator, from your home feed, "
                            + "search, related pins and other people's boards. Your own pins stay.")), SettingsIcons.BLOCK));
            }
            patchToggle(feed, context, build, PatchFamily.FILTER_FEED, Settings.HIDE_VIDEO_PINS,
                    L10n.t("Hide video pins"), L10n.t("Removes pins that play a video from your home feed, search, "
                        + "related pins and other people's boards. Photos and GIFs stay."), SettingsIcons.BLOCK);
            // Its own hooks, on Home's request and pages: no row where they didn't go in.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_SAVED_PINS.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_SAVED_PINS, L10n.t("Hide pins you've already saved"),
                        L10n.t("Takes pins you've saved out of your home feed. Your boards still show them.")),
                        SettingsIcons.BLOCK));
            }
            // Its own hooks, on the search and More to explore requests and lists: no row where neither went in.
            if (build.contains(PatchFamily.FILTER_FEED) && (PatchFamily.Capability.FEED_SAVED_SEARCH.installed()
                    || PatchFamily.Capability.FEED_SAVED_RELATED.installed())) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_SAVED_PINS_ELSEWHERE,
                        L10n.t("Hide saved pins in search and More to explore"),
                        L10n.t("Takes pins you've saved out of search results and the More to explore pins under a pin "
                            + "you open. Your boards still show them.")),
                        SettingsIcons.BLOCK));
            }
            // Its own hook on every pin cell, read with Home's page hook (#52): no rows where they didn't go in.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_SEEN_PINS.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_SEEN_PINS, L10n.t("Hide pins you've already seen"),
                        L10n.t("Takes pins you've scrolled past or opened on Home out of your home feed from then on. "
                            + "Boards still show them. The change shows the next time Home loads.")),
                        SettingsIcons.BLOCK));
                // Search's page hook carries it there too.
                if (PatchFamily.Capability.FEED_SAVED_SEARCH.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.HIDE_SEEN_PINS_SEARCH, L10n.t("Hide seen pins in search"),
                            L10n.t("Search results leave out pins you've already seen, and pins you scroll past in search "
                                + "count as seen too.")),
                            SettingsIcons.BLOCK));
                }
                feed.addPreference(mark(new SeenPinsForPreference(context), SettingsIcons.SETTINGS));
                feed.addPreference(mark(new SeenPinsLimitPreference(context), SettingsIcons.SETTINGS));
                feed.addPreference(mark(forgetSeenPinsRow(context), SettingsIcons.DELETE));
            }
            // Its own hooks, on the list hook and the pin's feedback bubble: no row where neither went in.
            if (build.contains(PatchFamily.FILTER_FEED) && (PatchFamily.Capability.FEED_HOME_SUGGESTIONS.installed()
                    || PatchFamily.Capability.FEEDBACK_FLYOUT.installed())) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_HOME_SUGGESTIONS, L10n.t("Hide Home suggestions"),
                        L10n.t("Takes the \"More ideas for your board\" and \"Inspired by your interests\" rows off Home, "
                            + "and the \"See more like this?\" bubble off pins. The change shows the next time Home loads.")),
                        SettingsIcons.BLOCK));
            }
            // Read off each page's story types on the list hook, the way Home suggestions are: no row without it.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_HOME_SUGGESTIONS.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_REFINE_SEARCH, L10n.t("Hide Refine your search"),
                        L10n.t("Takes the \"Refine your search\" lists of suggested searches out of search results, and "
                            + "the pins close up where they were. The change shows the next time results load.")),
                        SettingsIcons.BLOCK));
            }
            // A list rather than a switch, on Filter feed's hook: no row where that capability didn't go in.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_MUTED_WORDS.installed()) {
                feed.addPreference(mark(new MutedWordsPreference(context), SettingsIcons.BLOCK));
                // Filter feed's grid cell hooks, the same ones Blur AI pins uses: no row where they didn't go in.
                if (PatchFamily.Capability.BLUR_FILTERED_PINS.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.BLUR_MUTED_PINS, L10n.t("Blur muted pins instead"),
                            L10n.t("Pins your muted words would take out stay in place, blurred, with the reason on top. "
                                + "Tap one to see it until you restart Pinterest. Video pins still go.")), SettingsIcons.BLOCK));
                }
            }
            // Its own hooks, on block results and the Blocked accounts list (#65): no rows where they didn't go in.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.FEED_BLOCKED_PEOPLE.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_BLOCKED_PEOPLE,
                        L10n.t("Hide pins from people you've blocked"), blockedPeopleSummary()), SettingsIcons.BLOCK));
                if (PatchFamily.Capability.BLUR_FILTERED_PINS.installed()) {
                    feed.addPreference(mark(toggle(context, Settings.BLUR_BLOCKED_PINS, L10n.t("Blur blocked people's pins instead"),
                            L10n.t("Pins from people you've blocked stay in place, blurred, with the reason on top. "
                                + "Tap one to see it until you restart Pinterest. Video pins still go.")), SettingsIcons.BLOCK));
                }
                feed.addPreference(mark(forgetBlockedPeopleRow(context), SettingsIcons.DELETE));
            }
            // Its own hook, on the board's tab select: no row where it wasn't found.
            if (build.contains(PatchFamily.FILTER_FEED) && PatchFamily.Capability.BOARDS_OPEN_ON_SAVES.installed()) {
                feed.addPreference(mark(toggle(context, Settings.BOARDS_OPEN_ON_SAVES, L10n.t("Open boards on All saves"),
                        L10n.t("Boards open on All saves even when Pinterest's \"Show recommendations first\" is on for them, so "
                            + "its suggestions don't come first. The ideas tab is still one tap away, and nothing changes on your "
                            + "account. The change shows the next time you open a board.")), SettingsIcons.BLOCK));
            }
            patchToggle(feed, context, build, PatchFamily.KEEP_HOME_FEED, Settings.KEEP_HOME_FEED,
                    L10n.t("Keep Home feed"), L10n.t("Home keeps the pins you were looking at when you come back to "
                        + "Pinterest or to the Home tab. Pull down on Home to load new pins."), SettingsIcons.BLOCK);
            // Its own hook, on Home's Back handler: no row where that wasn't found.
            if (build.contains(PatchFamily.KEEP_HOME_FEED) && PatchFamily.Capability.HOME_BACK.installed()) {
                feed.addPreference(mark(toggle(context, Settings.BACK_LEAVES_HOME, L10n.t("Back leaves Home right away"),
                        L10n.t("When you've scrolled down Home, Back leaves Pinterest instead of jumping to the top "
                            + "and loading new pins first.")), SettingsIcons.BLOCK));
            }
            // Its own hook, on Home's refresh prompt: no row where that wasn't found.
            if (build.contains(PatchFamily.KEEP_HOME_FEED) && PatchFamily.Capability.REFRESH_PILL.installed()) {
                feed.addPreference(mark(toggle(context, Settings.HIDE_REFRESH_PILL, L10n.t("Hide the refresh pill"),
                        L10n.t("Home no longer shows the pill that offers new pins after you've been away. Pull down "
                            + "on Home when you want them.")), SettingsIcons.BLOCK));
            }
        }
    }

    /**
     * Forget pins you've seen (#52): a tap forgets them at once, so each can show again, and the next
     * tap brings them back until Pinterest restarts. Nothing opens, so the row goes without a chevron.
     */
    private static Preference forgetSeenPinsRow(Context context) {
        Row row = new Row(context);
        row.setKey("action_forget_seen_pins");
        row.setTitle(L10n.t("Forget pins you've seen"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        row.setSummary(forgetSeenPinsSummary());
        row.setOnPreferenceClickListener(tapped -> {
            String said;
            if (SeenPins.forgotten() > 0) {
                int back = SeenPins.bringBack();
                said = L10n.quantity(back, "Brought back one pin you've seen.", "Brought back %d pins you've seen.", back);
            } else {
                int gone = SeenPins.forget();
                said = gone == 0 ? L10n.t("No pins remembered yet.")
                        : L10n.quantity(gone, "Forgot one pin you've seen.", "Forgot %d pins you've seen.", gone);
            }
            tapped.setSummary(forgetSeenPinsSummary());
            Utils.showToastLong(said);
            return true;
        });
        return row;
    }

    static String forgetSeenPinsSummary() {
        int gone = SeenPins.forgotten();
        if (gone > 0) {
            return L10n.quantity(gone, "Forgot one pin. Tap again to bring it back.",
                    "Forgot %d pins. Tap again to bring them back.", gone);
        }
        int kept = SeenPins.remembered();
        if (kept == 0) return L10n.t("No pins remembered yet.");
        return L10n.quantity(kept, "Remembers one pin you've seen. Tap to forget it, so it can show again.",
                "Remembers %d pins you've seen. Tap to forget them, so they can show again.", kept);
    }

    /**
     * Hide pins from people you've blocked (#65): what it does, where it learns who they are, and
     * how many it knows, which is what a person checks against Pinterest's own list.
     */
    static String blockedPeopleSummary() {
        int known = BlockedPeople.remembered();
        return L10n.t("Takes pins saved or made by accounts you've blocked out of your home feed, search and "
                + "related pins. Open Blocked accounts in Pinterest's settings once so it knows who they are.")
                + "\n\n" + (known == 0 ? L10n.t("Knows no blocked accounts yet.")
                : L10n.quantity(known, "Knows one blocked account.", "Knows %d blocked accounts.", known));
    }

    /**
     * Forget blocked accounts (#65): a tap forgets every account the switch above learned, so their
     * pins show again until it learns them again, and the next tap brings them back until Pinterest
     * restarts. Nothing opens, so the row goes without a chevron.
     */
    private static Preference forgetBlockedPeopleRow(Context context) {
        Row row = new Row(context);
        row.setKey("action_forget_blocked_people");
        row.setTitle(L10n.t("Forget blocked accounts"));
        row.setPersistent(false);
        row.actsAtOnce = true;
        row.setSummary(forgetBlockedPeopleSummary());
        row.setOnPreferenceClickListener(tapped -> {
            String said;
            if (BlockedPeople.forgotten() > 0) {
                int back = BlockedPeople.bringBack();
                said = L10n.quantity(back, "Brought back one blocked account.", "Brought back %d blocked accounts.", back);
            } else {
                int gone = BlockedPeople.forget();
                said = gone == 0 ? L10n.t("Knows no blocked accounts yet.")
                        : L10n.quantity(gone, "Forgot one blocked account.", "Forgot %d blocked accounts.", gone);
            }
            tapped.setSummary(forgetBlockedPeopleSummary());
            Preference toggle = tapped.getPreferenceManager() == null ? null
                    : tapped.getPreferenceManager().findPreference(Settings.HIDE_BLOCKED_PEOPLE.key);
            if (toggle != null) toggle.setSummary(blockedPeopleSummary());
            Utils.showToastLong(said);
            return true;
        });
        return row;
    }

    static String forgetBlockedPeopleSummary() {
        int gone = BlockedPeople.forgotten();
        if (gone > 0) {
            return L10n.quantity(gone, "Forgot one account. Tap again to bring it back.",
                    "Forgot %d accounts. Tap again to bring them back.", gone);
        }
        return L10n.t("Tap to forget the accounts it knows, so their pins can show again.");
    }
}
