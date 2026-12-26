/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.pinterest.actions.BoardDownloads;
import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;

/**
 * The one place both list families take items out.
 *
 * <p>Pinterest hands every page of a feed, search, related pins and boards to one of three list
 * holders before anything is drawn, and the pages built its newer way, such as visual search, to a
 * fourth. The patch passes the list each holder is built with through {@link #filter}, or
 * {@link #filterPage} for the fourth, which drops what Hide ads and Hide AI-labeled pins each say to
 * and hands back the rest in order. A module that stays, such as a row of ideas or a group of
 * products, has the same done to the pins inside it, and goes when none are left
 * ({@link ModuleItems}). A pin of yours, such
 * as one on your own board, and a board of yours on your profile only ever go for being an ad
 * ({@link YourPins}). With every switch off, or paused, the list goes through untouched. A pin
 * Blur AI pins instead keeps stays in its place, marked for its grid cell to blur ({@link BlurredPins}).
 *
 * <p>Download board reads what's left, untouched, to keep the pins of a board's own pages. It never
 * throws and never changes the list, so the filtering is the same with it or without it.
 */
public final class FeedFilter {
    private FeedFilter() {}

    /** How many of the models kept last are remembered, a few pages' worth. */
    static final int JUDGED_LIMIT = 1_024;

    /** A model a page kept, and whether that was a page of one person's own, where nobody's pins leave for being theirs. */
    private static final class Kept extends WeakReference<Object> {
        final boolean ownPage;

        Kept(Object model, boolean ownPage) {
            super(model);
            this.ownPage = ownPage;
        }
    }

    /** The models kept last, by identity, oldest replaced first. Guarded by itself. */
    private static final Kept[] JUDGED = new Kept[JUDGED_LIMIT];
    private static int nextJudged;
    /**
     * What {@link #JUDGED} was filled under: the switches, the muted words, who pins leave for being
     * from, and who's signed in. Under anything else nothing in it counts. Only what's the same for
     * every page goes in, or two lists loading at once would forget each other's.
     */
    private static Object judgedUnder;
    /** How many lists were begun, and the newest of them {@link #JUDGED} holds. Guarded by {@link #JUDGED}. */
    private static long begun, judgedSince;

    /**
     * Injected at the start of each list holder's constructor, on its list parameter. Returns the
     * same list when nothing goes, or a new one without the items that do. Never throws.
     */
    public static List<?> filter(List<?> items) {
        return filter(items, true);
    }

    /**
     * Injected at the start of the constructor of the page Pinterest's newer lists are loaded as, on
     * its list parameter. Visual search (the lens) is one of them, and reads Pinterest's answer on
     * its own, so its pins reach no other holder. Each item is the screen's own object around the pin
     * or module it draws, and that model is what's judged. About half of these pages are made from a
     * list {@link #filter} already went through, so a model kept there stays as it was decided. That
     * includes one kept to be blurred: in 14.47.0 a board's saves and the cutout picker's related pins
     * are such pages, and both draw their pins in the grid cell {@link BlurredPins} blurs.
     *
     * <p>Any other pin a Blur switch would keep in place goes instead: the lens draws its pins itself,
     * in no grid cell, and a page doesn't say which way its screen draws. A page left empty makes
     * Pinterest ask for the next one on its own, three times over. Returns the same list when nothing
     * goes. Never throws.
     */
    public static List<?> filterPage(List<?> items) {
        try {
            int size = items == null ? 0 : items.size();
            List<Object> models = new ArrayList<>(size);
            boolean[] asked = new boolean[size];
            for (int i = 0; i < size; i++) {
                Object model = ModuleItems.model(items.get(i));
                if (model == null) continue;
                asked[i] = true;
                models.add(model);
            }
            List<?> shown = filter(models, false);
            if (shown.size() == models.size()) return items;
            List<Object> kept = new ArrayList<>(size);
            // What's shown is the models in their order without the ones that go, so one pass lines them up.
            int next = 0, left = 0;
            for (int i = 0; i < size; i++) {
                if (asked[i]) {
                    Object model = models.get(next++);
                    if (left == shown.size() || shown.get(left) != model) continue;
                    left++;
                }
                kept.add(items.get(i));
            }
            return kept;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ADS, "page filter", t);
            return items;
        }
    }

    /**
     * Whether [model] is one of the models kept last, the very same object, under the same [switches].
     * One kept on a person's own page counts only on a page that can be theirs too ([theirs]), since it
     * was never asked who it's from.
     */
    private static boolean judged(Object model, Object switches, boolean theirs) {
        synchronized (JUDGED) {
            if (!switches.equals(judgedUnder)) return false;
            // The newer of two equal ones, so the page's next item compares by identity and not person by person.
            judgedUnder = switches;
            for (Kept seen : JUDGED) {
                if (seen == null) return false;
                if (seen.get() == model && (theirs || !seen.ownPage)) return true;
            }
        }
        return false;
    }

    /** The number of a list that begins now, before it reads any switch. */
    private static long begin() {
        synchronized (JUDGED) {
            return ++begun;
        }
    }

    /**
     * Remembers what one page [kept] under [switches], in place of the models kept longest ago. A list
     * that [began] before the last change, and only ends now, adds nothing.
     */
    private static void remember(List<?> kept, Object switches, boolean ownPage, long began) {
        synchronized (JUDGED) {
            if (!switches.equals(judgedUnder)) {
                if (began < judgedSince) return;
                Arrays.fill(JUDGED, null);
                nextJudged = 0;
            }
            judgedSince = Math.max(judgedSince, began);
            judgedUnder = switches;
            for (Object model : kept) {
                JUDGED[nextJudged] = new Kept(model, ownPage);
                nextJudged = (nextJudged + 1) % JUDGED_LIMIT;
            }
        }
    }

    /** Forgets every model kept so far. */
    static void clearForTests() {
        synchronized (JUDGED) {
            Arrays.fill(JUDGED, null);
            nextJudged = 0;
            judgedUnder = null;
        }
    }

    /** Whether any of [models] is a pin, which says who saved it. A row of pins doesn't. */
    private static boolean hasPin(List<?> models) {
        for (Object model : models) {
            if (model != null && PinWords.isPin(ModelFields.of(model.getClass()))) return true;
        }
        return false;
    }

    /**
     * What {@link #filter} does. [cells] is whether the page's pins are drawn in grid cells a Blur
     * switch can blur. On a page without them, a pin another list already kept stays as it is.
     */
    private static List<?> filter(List<?> items, boolean cells) {
        // Each family's patch marks its list capability once the hook is in.
        boolean ads = PatchFamily.Capability.FEED_ADS.installed();
        boolean ai = PatchFamily.Capability.FEED_AI_PINS.installed();
        boolean shopping = PatchFamily.Capability.FEED_SHOPPING.installed();
        boolean videos = PatchFamily.Capability.FEED_VIDEO_PINS.installed();
        boolean muting = PatchFamily.Capability.FEED_MUTED_WORDS.installed();
        boolean suggestions = PatchFamily.Capability.FEED_HOME_SUGGESTIONS.installed();
        boolean blocking = PatchFamily.Capability.FEED_BLOCKED_PEOPLE.installed();
        if (ads) HookStatus.invoked(FamilyNames.HIDE_ADS);
        if (ai) HookStatus.invoked(FamilyNames.HIDE_AI_PINS);
        if (shopping) HookStatus.invoked(FamilyNames.HIDE_SHOPPING);
        if (videos || muting || suggestions || blocking) HookStatus.invoked(FamilyNames.FILTER_FEED);
        if (items == null || items.isEmpty()) return items;
        long began = begin();
        ads = ads && Ads.active();
        // Hide pins that say they're AI rides the same hook as Hide AI-labeled pins, on its own switch.
        boolean aiWords = ai && AiPins.wordsActive();
        ai = ai && AiPins.active();
        // Hide Paid link pins rides Hide shopping's hook on its own switch (#6).
        boolean paidLinks = shopping && Shopping.paidLinksActive();
        shopping = shopping && Shopping.active();
        videos = videos && VideoPins.active();
        // Hide Refine your search reads story types on the same capability as Home suggestions, on its own switch.
        boolean refine = suggestions && RefineSearch.active();
        suggestions = suggestions && HomeSuggestions.active();
        List<String> muted = muting ? MutedWords.phrases() : Collections.emptyList();
        List<String> mutedSites = MutedWords.sites(muted);
        List<BlockedPeople.Match> everyone = people(muting, blocking);
        // A page whose every pin one of them saved is their own profile or board, opened on purpose, so
        // nobody's pins leave it for being theirs.
        boolean ownPage = !everyone.isEmpty() && BlockedPeople.ownPage(items, everyone);
        List<BlockedPeople.Match> people = ownPage ? Collections.<BlockedPeople.Match>emptyList() : everyone;
        if (!ads && !ai && !aiWords && !shopping && !paidLinks && !videos && !suggestions && !refine && muted.isEmpty()
                && everyone.isEmpty()) {
            BoardDownloads.record(items);
            return items;
        }
        boolean hideAds = ads, hideAi = ai, hideAiWords = aiWords, hideShopping = shopping, hideVideos = videos,
                hideSuggestions = suggestions, hideRefine = refine;
        boolean debug = debugLogging();
        // What the loop takes out, counted only once the whole list went through: a list that fails
        // partway is shown as it was, so nothing was removed from it. A module pruned before the
        // failure keeps its own counts, since it did lose those entries. Pins of yours left in are
        // counted here too.
        List<String[]> removed = new ArrayList<>();
        // Every pin that stays, the ones inside a module too, for a newer page made from this one. A
        // module joins them once it was opened: one inside another module never is.
        List<Object> stay = new ArrayList<>();
        // A pin you saved keeps its place on your boards and anywhere else it shows (#49), and your
        // boards keep theirs on your profile (#60). Ads still go.
        String viewer = YourPins.viewer();
        ModuleItems.Verdict verdict = model -> {
            String family = family(model, hideAds, hideAi, hideAiWords, hideShopping, paidLinks, hideVideos, muted,
                    mutedSites, people, hideSuggestions, hideRefine);
            if (family == null && !ModuleItems.isModule(model)) stay.add(model);
            if (family == null || FamilyNames.HIDE_ADS.equals(family)) return family;
            String yours = YourPins.why(model, viewer);
            if (yours == null) {
                if (debug) Logger.printDebug(() -> "Took out a pin that " + family + " matched " + YourPins.signals(model, viewer));
                return family;
            }
            String what = YourPins.isBoard(yours) ? "board" : "pin";
            stay.add(model);
            removed.add(new String[]{owner(family), what + " of yours left in"});
            if (debug) Logger.printDebug(() -> "Kept a " + what + " of yours (" + yours + ") that " + family + " matched");
            return null;
        };
        String owner = ads ? FamilyNames.HIDE_ADS : ai || aiWords ? FamilyNames.HIDE_AI_PINS
                : shopping || paidLinks ? FamilyNames.HIDE_SHOPPING : FamilyNames.FILTER_FEED;
        // The same switches with every filter that blurs left out: what takes a pin out for good.
        boolean keepAi = hideAi && BlurredPins.blurs(FamilyNames.HIDE_AI_PINS);
        boolean keepAiWords = hideAiWords && BlurredPins.blurs(AiPins.SELF_DESCRIBED);
        List<String> mutedForGood = BlurredPins.blurs(MutedWords.MUTED) ? Collections.<String>emptyList() : muted;
        List<String> sitesForGood = MutedWords.sites(mutedForGood);
        List<BlockedPeople.Match> peopleForGood = forGood(people);
        ModuleItems.Verdict forGood = model -> family(model, hideAds, hideAi && !keepAi, hideAiWords && !keepAiWords,
                hideShopping, paidLinks, hideVideos, mutedForGood, sitesForGood, peopleForGood, hideSuggestions, hideRefine);
        Object switches = Arrays.asList(hideAds, hideAi, hideAiWords, hideShopping, paidLinks, hideVideos, hideSuggestions,
                hideRefine, muted, mutedSites, everyone, keepAi, keepAiWords, BlurredPins.blurs(MutedWords.MUTED),
                BlurredPins.blurs(BlockedPeople.BLOCKED), viewer);
        List<?> shown;
        try {
            // A newer page of nothing but rows can't say whose it is, and a row kept on a person's page is theirs still.
            boolean theirs = ownPage || !cells && !hasPin(items);
            List<Object> kept = null;
            int size = items.size();
            for (int i = 0; i < size; i++) {
                Object item = items.get(i);
                int counted = removed.size();
                boolean known = !cells && judged(item, switches, theirs);
                String family = known ? null : judge(item, verdict, owner, debug, removed, stay);
                // A Blur switch (AI, muted or blocked pins) keeps a pin its filter takes out, marked for
                // its grid cell to blur, and counts it as blurred. Another filter that takes the same pin
                // out for good wins, so an AI-labeled video still goes with Hide video pins on. A pin kept
                // for any other reason loses an earlier mark, but one on its person's own page is only
                // clear there.
                if (cells && family != null && removed.size() == counted + 1 && BlurredPins.blurs(family)) {
                    String gone = forGood.family(item);
                    if (gone != null) {
                        removed.set(counted, new String[]{owner(gone), removal(gone)});
                    } else if (BlurredPins.keep(item, family)) {
                        removed.set(counted, new String[]{owner(family), BlurredPins.counted(family)});
                        stay.add(item);
                        family = null;
                    }
                } else if (cells && family == null) {
                    if (ownPage) BlurredPins.showClear(item);
                    else BlurredPins.unmark(item);
                }
                if (family != null) {
                    if (kept == null) kept = new ArrayList<>(items.subList(0, i));
                } else if (kept != null) {
                    kept.add(item);
                }
            }
            shown = kept == null ? items : kept;
        } catch (Throwable t) {
            HookStatus.threw(owner, "list filter", t);
            return items;
        }
        for (String[] entry : removed) HookStatus.counted(entry[0], entry[1]);
        remember(stay, switches, ownPage, began);
        // What a Home page kept, so a report says what a suggestion row that got through is (#30).
        if (debug && suggestions) HomeSuggestions.logKept(shown);
        // Outside the filter's own failure handling: what's kept for a board never decides what's shown.
        BoardDownloads.record(shown);
        return shown;
    }

    /**
     * The family that takes [item] out, or null to keep it, adding its count to [removed]. An item that
     * can't be read stays, and the rest of the page is still filtered, so one odd model never lets
     * every ad on it through.
     */
    static String judge(Object item, ModuleItems.Verdict verdict, String owner, boolean debug, List<String[]> removed) {
        return judge(item, verdict, owner, debug, removed, null);
    }

    /** The same, adding [item] to [opened] when it's a module that stays and all of it could be read. */
    private static String judge(Object item, ModuleItems.Verdict verdict, String owner, boolean debug,
                                List<String[]> removed, @Nullable List<Object> opened) {
        try {
            String family = verdict.family(item);
            String count = null;
            // A module that stays loses what's inside it that goes, and goes too when that's everything.
            if (family == null && ModuleItems.isModule(item)) {
                family = ModuleItems.prune(item, verdict, owner, opened);
                if (family != null) count = "module left empty removed";
            } else if (family != null) {
                count = removal(family);
            }
            // A kept item with commercial fields set is what a report of an ad that got through needs (#6),
            // and its saved fields say why Hide pins you've already saved left it in.
            if (family == null && debug) {
                String marks = ModuleItems.markers(item);
                if (!marks.isEmpty()) Logger.printDebug(() -> "Kept " + item.getClass().getSimpleName() + marks);
            }
            if (count != null) removed.add(new String[]{owner(family), count});
            return family;
        } catch (Throwable t) {
            HookStatus.threw(owner, "item filter", t);
            return null;
        }
    }

    /** Whether Debug logging is on, read once a page; never throws. */
    static boolean debugLogging() {
        try {
            return Utils.settingsReady() && BaseSettings.DEBUG.get();
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Who a pin leaves for being from (#65): the people you've blocked while Hide pins from people
     * you've blocked is on, and the accounts muted words' {@code @username} entries name. Never throws.
     */
    private static List<BlockedPeople.Match> people(boolean muting, boolean blocking) {
        try {
            List<BlockedPeople.Match> people = new ArrayList<>(2);
            BlockedPeople.Match blocked = blocking ? BlockedPeople.match() : null;
            if (blocked != null) people.add(blocked);
            BlockedPeople.Match accounts = muting ? MutedWords.accounts() : null;
            if (accounts != null) people.add(accounts);
            return people;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_FEED, "people read", t);
            return Collections.emptyList();
        }
    }

    /** Those of [people] whose pins go for good: the ones no Blur switch keeps in place. Never throws. */
    private static List<BlockedPeople.Match> forGood(List<BlockedPeople.Match> people) {
        if (people.isEmpty()) return people;
        List<BlockedPeople.Match> going = new ArrayList<>(people.size());
        for (BlockedPeople.Match match : people) {
            if (!BlurredPins.blurs(match.family)) going.add(match);
        }
        return going;
    }

    /**
     * The first switch on that takes [item] out, in the order ads, AI label, AI words, shopping,
     * Paid link, video, muted words, who it's from, Home suggestions, Refine your search, or null to
     * keep it. A pin that says it's AI is named {@link AiPins#SELF_DESCRIBED}, a Paid link one
     * {@link Shopping#PAID_LINK}, a muted one {@link MutedWords#MUTED}, one from someone you've
     * blocked {@link BlockedPeople#BLOCKED}, a suggestion row {@link HomeSuggestions#SUGGESTION} and
     * a Refine your search list {@link RefineSearch#REFINE}, each counted apart.
     */
    private static String family(Object item, boolean ads, boolean ai, boolean aiWords, boolean shopping,
                                 boolean paidLinks, boolean videos, List<String> muted, List<String> mutedSites,
                                 List<BlockedPeople.Match> people, boolean suggestions, boolean refine) {
        String from;
        return ads && Ads.isAd(item) ? FamilyNames.HIDE_ADS
                : ai && AiPins.isLabeled(item) ? FamilyNames.HIDE_AI_PINS
                : aiWords && AiPins.saysItIsAi(item) ? AiPins.SELF_DESCRIBED
                : shopping && Shopping.isShopping(item) ? FamilyNames.HIDE_SHOPPING
                : paidLinks && Shopping.hasPaidLink(item) ? Shopping.PAID_LINK
                : videos && VideoPins.isVideo(item) ? FamilyNames.FILTER_FEED
                : MutedWords.isMuted(item, muted, mutedSites) ? MutedWords.MUTED
                : (from = BlockedPeople.family(item, people)) != null ? from
                : suggestions && HomeSuggestions.isSuggestion(item) ? HomeSuggestions.SUGGESTION
                : refine && RefineSearch.isRefine(item) ? RefineSearch.REFINE : null;
    }

    /** The family whose report counts a removal [family] names. */
    static String owner(String family) {
        return AiPins.SELF_DESCRIBED.equals(family) ? FamilyNames.HIDE_AI_PINS
                : Shopping.PAID_LINK.equals(family) ? FamilyNames.HIDE_SHOPPING
                : MutedWords.MUTED.equals(family) || SavedPins.SAVED.equals(family) || SeenPins.SEEN.equals(family)
                    || HomeSuggestions.SUGGESTION.equals(family) || RefineSearch.REFINE.equals(family)
                    || BlockedPeople.BLOCKED.equals(family)
                    ? FamilyNames.FILTER_FEED : family;
    }

    /** What a removal by [family] is counted as. English, for the report. */
    static String removal(String family) {
        return family.equals(FamilyNames.HIDE_ADS) ? "promoted pin removed"
                : family.equals(FamilyNames.HIDE_AI_PINS) ? "AI-labeled pin removed"
                : family.equals(AiPins.SELF_DESCRIBED) ? "self-described AI pin removed"
                : family.equals(Shopping.PAID_LINK) ? "Paid link pin removed"
                : family.equals(FamilyNames.FILTER_FEED) ? "video pin removed"
                : family.equals(MutedWords.MUTED) ? "muted word pin removed"
                : family.equals(BlockedPeople.BLOCKED) ? "blocked account pin removed"
                : family.equals(SavedPins.SAVED) ? "saved pin removed"
                : family.equals(SeenPins.SEEN) ? "seen pin removed"
                : family.equals(HomeSuggestions.SUGGESTION) ? "Home suggestion removed"
                : family.equals(RefineSearch.REFINE) ? "Refine your search list removed" : "shopping placement removed";
    }
}
