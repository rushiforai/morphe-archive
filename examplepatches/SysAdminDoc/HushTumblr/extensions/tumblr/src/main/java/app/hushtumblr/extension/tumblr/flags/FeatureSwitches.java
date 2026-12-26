/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.flags;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;

/**
 * Turns some of Tumblr's own features off by answering its feature check.
 *
 * <p>Every boolean feature check in Tumblr ends in one method: it reads the server's value for the
 * flag, compares it with "true", logs the answer and returns it. The patch puts {@link #isEnabled}
 * right after that comparison, so a family whose switch is on can answer off for the flags it
 * claims here. A switch that only works this way is a restart-needing setting, and the settings
 * screen shows its shared restart line and toast when it changes.
 *
 * <p>Tumblr doesn't keep every answer, though: it asks SMART_BANNER_ADS again each time a feed
 * builds its ad sources. Answered off at launch, Tumblr never configured Smart's SDK, so a feed
 * rebuilt after Hide ads went off (a font size change will do it) built Smart's banner source and
 * it threw "The Smart Display SDK is not yet configured", which closed Tumblr. So a family that has
 * turned a flag off in this run keeps every flag it claims off until Tumblr restarts, whatever its
 * switch says by then. A family whose ad network or tracker start {@link
 * app.hushtumblr.extension.tumblr.privacy.SdkStartup} skipped is held off the same way. A switch
 * turned on during a run still takes effect for the flags asked after it.
 *
 * <p>Tumblr checks flags while it starts, before HushTumblr has a context. Nothing here loads the
 * settings until {@link Utils#settingsReady()} says it may: the table names each family by its
 * {@link PatchFamily} constant and its patch name, both plain text, and until then every flag gets
 * Tumblr's own answer. Reading Tumblr 46.5.0.109 found no claimed flag asked that early: every
 * reader sits in code the app's onCreate or a later screen starts. A claimed flag that is asked
 * early anyway, with Tumblr's answer on, is counted under its family as {@link #READ_EARLY}, so the
 * diagnostics report shows it.
 */
public final class FeatureSwitches {
    private FeatureSwitches() {}

    /**
     * The count a claimed flag asked before the settings are ready lands under. Tumblr may keep its
     * first answer, so that flag can stay on until the next start whatever the switch says.
     */
    static final String READ_EARLY = "flag read before HushTumblr started";

    /** The count for a flag held off because its family turned it off earlier in this run. */
    static final String HELD_OFF = "Tumblr feature kept off until restart";

    /**
     * The {@link PatchFamily} constants, by name, that turned a flag off or skipped a start in this
     * run. Names rather than the enum, so loading this class never loads the settings.
     */
    private static final Set<String> OFF_THIS_RUN = ConcurrentHashMap.newKeySet();

    /** The family that forces a flag off: its {@link PatchFamily} constant and its patch name. */
    static final class Claim {
        final String family;
        final String patchName;

        Claim(String family, String patchName) {
            this.family = family;
            this.patchName = patchName;
        }
    }

    /** Each claimed flag, by the constant name Tumblr's feature enum keeps for it. */
    private static final Map<String, Claim> CLAIMS = claims();

    private static Map<String, Claim> claims() {
        Map<String, Claim> claims = new HashMap<>();
        // Tumblr's own requests to its ad networks, and the pop-up and full-screen ads the timeline
        // filter can't see. Ads the server puts in a page come whatever these say. The last three
        // are the full-screen ad shown on opening a blog or a post. With
        // MAKE_NIMBUS_INTERSTITIAL_CLIENT_AD_REQUESTS off, Tumblr's interstitial manager (crb.m in
        // 47.7.0.108) logs "Skipping: flag off" before it asks for or shows one, and Tumblr never
        // sets the ad source up (ju.f); every blog and post open, from anywhere, goes through that
        // check. The two triggers only end their routes into the manager earlier:
        // INTERSTITIAL_ADS_BLOG_OPENING_TRIGGERS the one a blog opened from notifications, messages
        // and notes takes (crb.o), INTERSTITIAL_ADS_POST_OPEN_TRIGGER the one a post opened from
        // notifications, notes and the post route sxg.a takes (crb.p). Two interstitial flags stay
        // Tumblr's, and both are read only past the manager's check: CAP_ON_PRESENTATION (crb.m,
        // after an ad has been shown) and CLIENT_COOLDOWN (orb.a, asked by crb.m and by the
        // preloader arb.c, whose load wt.z tests the Nimbus flag again through iu.k's q59
        // condition). Off, either one would take a limit away, not an ad.
        claim(claims, "HIDE_ADS", FamilyNames.HIDE_ADS,
                "MAKE_ADX_REQUESTS", "MAKE_APS_AD_REQUESTS", "MAKE_DISPLAY_IO_REQUEST",
                "MAKE_DISPLAY_IO_INTERSCROLLER_REQUEST", "MAKE_FAN_REQUESTS", "MAKE_NIMBUS_CLIENT_AD_REQUESTS",
                "GOOGLE_BANNER_ADS", "GOOGLE_NATIVE_ADS", "GOOGLE_REWARDED_ADS", "SMART_BANNER_ADS",
                "RENDER_NIMBUS_ADS", "RENDER_VUNGLE_ADS", "RENDER_DISPLAY_IO_INTERSCROLLER_S2S_ADS",
                "MAKE_NIMBUS_INTERSTITIAL_CLIENT_AD_REQUESTS", "INTERSTITIAL_ADS_BLOG_OPENING_TRIGGERS",
                "INTERSTITIAL_ADS_POST_OPEN_TRIGGER");
        // Tumblr's own tracking: LiveRamp's ID on its requests, Open Measurement and Moat ad
        // measurement, its log of which flags you were shown, and its network, performance and ad
        // supply logging. The two Moat flags have no reader in 46.5.0.109 and are here for the
        // builds that read them.
        claim(claims, "DISABLE_ANALYTICS", FamilyNames.DISABLE_ANALYTICS,
                "LIVERAMP_ATS", "ENABLE_OM_SDK", "MOAT_VIDEO_AD_BEACONING",
                "LITTLE_SISTER_MOAT_LOGGING", "SEND_FEATURE_EXPOSED_ANALYTICS",
                "SEND_NETWORK_USAGE_DATA", "MOBILE_PERFORMANCE_LOGGING", "SUPPLY_LOGGING");
        // The banner selling Ad-Free Browsing that Tumblr's tabbed dashboard shows.
        claim(claims, "HIDE_AD_FREE_BANNER", FamilyNames.HIDE_AD_FREE_BANNER,
                "AD_FREE_CTA_BANNER");
        // The Tumblr TV tab in the bottom bar (RootActivity's tab list), and the jump to Tumblr TV
        // at the end of sign-up. Tumblr 47.7.0.108 has neither flag, since it took the tab out.
        claim(claims, "HIDE_TUMBLR_TV", FamilyNames.HIDE_TUMBLR_TV,
                "TUMBLR_TV_MOBILE_NAV", "TUMBLR_TV_ONBOARDING_REDIRECT");
        // The Communities tips in the post editor (CanvasActivity). The tab's own flag,
        // COMMUNITIES_TAB_BAR_ITEM, is left to Tumblr on purpose. Off, the tab leaves RootActivity's
        // list, and the bottom bar then skips the one method that decides the tab's button and finds
        // its badge: the button stays on the bar with nothing behind it, and the next unread count is
        // written to a badge that was never found. BottomBarTabs hides the button instead.
        claim(claims, "HIDE_COMMUNITIES_TAB", FamilyNames.HIDE_COMMUNITIES_TAB,
                "COMMUNITIES_TOOLTIPS");
        // Blaze, paying Tumblr to promote a post: the entry points in your blog's header and on the
        // dashboard and notifications, the nudge after you post, and the settings and landing page
        // banners. The landing page banner has no reader in 46.5.0.109.
        claim(claims, "HIDE_BLAZE_PROMPTS", FamilyNames.HIDE_BLAZE_PROMPTS,
                "BLAZE_DASHBOARD_ENTRYPOINT_IN_USER_BLOG_HEADER",
                "BLAZE_DASHBOARD_ENTRYPOINT_NEAR_PREMIUM", "BLAZE_NUDGE_AFTER_POST",
                "SHOW_BLAZE_SETTINGS_BANNER", "TUMBLR_BLAZE_LANDING_PAGE_BANNER");
        // Screenshots: Tumblr watches for one in its screens, then opens its share sheet, which
        // offers to save the post as an image. The sign-up, the watcher and the callback all read
        // this one flag.
        claim(claims, "TURN_OFF_SCREENSHOT_SHARING", FamilyNames.TURN_OFF_SCREENSHOT_SHARING,
                "SCREENSHOT_INTERCEPTION");
        // Tumblr's own update check, which asks Google Play for a newer Tumblr and opens Play's
        // update prompt. With the flag off it logs "not today" and stops there.
        claim(claims, "DISABLE_UPDATE_PROMPTS", FamilyNames.DISABLE_UPDATE_PROMPTS,
                "IN_APP_UPDATE");
        // Tumblr's new dashboard header (47.3.0.110): a menu button that opens a side drawer
        // listing every tab plus TumblrMart and Go Premium. With the flag off the dashboard keeps
        // its classic header and nothing builds the drawer.
        claim(claims, "HIDE_SIDE_MENU", FamilyNames.HIDE_SIDE_MENU,
                "SIDE_NAVIGATION_DRAWER");
        // Moving avatars, a TumblrMart buy. Tumblr's avatar loader reads the flag before it asks for
        // the moving picture, and asks for the still one it keeps for every blog without it.
        claim(claims, "PAUSE_ANIMATED_AVATARS", FamilyNames.PAUSE_ANIMATED_AVATARS,
                "ANIMATED_AVATARS");
        // The sort a post's replies open on. Its one reader, the replies sort holder's start value
        // (guc.e in 47.7.0.108), reads this flag first: on, every replies screen opens on Tumblr's
        // default, Best first while COMMENT_RANKING is on and Oldest first without it. Off, it opens
        // on the pick Tumblr saved under sort_order_key, which it writes on every pick (guc$b), so
        // the last pick carries to the next post and across restarts. COMMENT_RANKING stays
        // Tumblr's, since the replies screen reads it as well (notes.view.replies.a) and this
        // switch only keeps a pick, it doesn't change which sorts are offered.
        claim(claims, "REMEMBER_COMMENT_SORT", FamilyNames.REMEMBER_COMMENT_SORT,
                "NON_STICKY_COMMENT_SORT");
        return Collections.unmodifiableMap(claims);
    }

    /** Adds [flags] to [claims] for one family. A flag claimed twice is a mistake in this table. */
    private static void claim(Map<String, Claim> claims, String family, String patchName, String... flags) {
        Claim claim = new Claim(family, patchName);
        for (String flag : flags) {
            if (claims.put(flag, claim) != null) throw new IllegalStateException(flag + " is claimed twice");
        }
    }

    /** Every claimed flag, sorted. */
    static Set<String> claimedFlags() {
        return Collections.unmodifiableSet(new TreeSet<>(CLAIMS.keySet()));
    }

    /** The claim on [flag], or null when no family claims it. */
    static Claim claimOn(String flag) {
        return CLAIMS.get(flag);
    }

    /**
     * Placed right after Tumblr's feature check compares a flag's server value with "true". Answers
     * false for a flag that a family in this build claims while that family's switch is on, or
     * once that family has turned a flag off in this run, and Tumblr's own answer otherwise: for
     * every other flag, before the settings are ready, while paused, and when anything here fails.
     * Never throws.
     */
    public static boolean isEnabled(Enum<?> feature, boolean server) {
        Claim claim = null;
        try {
            if (feature == null) return server;
            claim = CLAIMS.get(feature.name());
            if (claim == null) return server;
            if (!Utils.settingsReady()) {
                // Counting reads no setting, so it's safe this early.
                if (server) HookStatus.counted(claim.patchName, READ_EARLY);
                return server;
            }
            // The hook is in every build with one flag-backed patch, so a claim of a family this
            // build leaves out is passed over before it's counted as that family's.
            PatchFamily family = PatchFamily.valueOf(claim.family);
            if (!family.inBuild()) return server;
            HookStatus.invoked(claim.patchName);
            if (!server) return false;
            if (anyOn(family)) {
                OFF_THIS_RUN.add(claim.family);
                HookStatus.counted(claim.patchName, "Tumblr feature turned off");
                return false;
            }
            if (!OFF_THIS_RUN.contains(claim.family)) return true;
            HookStatus.counted(claim.patchName, HELD_OFF);
            return false;
        } catch (Throwable failure) {
            // Only a claimed flag gets past the table lookup, so a failure always has a family.
            if (claim != null) HookStatus.threw(claim.patchName, "feature flag", failure);
            return server;
        }
    }

    /**
     * Holds every flag [family] claims off for the rest of this run, for a family that skipped
     * the start of something those flags lead to. [family] is a {@link PatchFamily} constant's
     * name.
     */
    public static void keepOffThisRun(String family) {
        OFF_THIS_RUN.add(family);
    }

    /** A new run, for tests: no family has turned anything off yet. */
    static void resetForTests() {
        OFF_THIS_RUN.clear();
    }

    /**
     * Whether any switch that can turn [family] on answers on. An option such as Keep Blaze posts
     * can't. Paused, every one answers off.
     */
    private static boolean anyOn(PatchFamily family) {
        for (BooleanSetting setting : family.enablers()) {
            if (setting.get()) return true;
        }
        return false;
    }
}
