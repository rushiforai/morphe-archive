/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.feed;

import android.app.Activity;
import android.graphics.Rect;
import android.text.Layout;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import app.morphe.extension.pinedrama.blockauthor.CurrentVideoAuthor;
import app.morphe.extension.pinedrama.blockauthor.FeedVisibility;
import app.morphe.extension.pinedrama.blockauthor.Reflect;
import app.morphe.extension.pinedrama.interaction.GestureActions;
import app.morphe.extension.pinedrama.navigation.FrontWindow;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.shared.GlobalLayoutHook;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

/**
 * Puts the country a video was posted from next to the creator's name on the feed, and on a
 * video opened from search, a profile or a sound, which plays in a detail pager of its own. It
 * also keeps the countries the comment rows fall back on.
 *
 * <p>The name lives in a {@code title} view, a generic id other screens use as well. PineDrama
 * has no post time beside it (48.0.4, 48.2.3) to tell the feed's row apart, so the row is the
 * one the creator row component was bound with: each bind hands over the row and its video, and
 * the row whose video is the one {@link CurrentVideoAuthor} says is playing is the one decorated.
 */
public final class AuthorRegion {
    /** The creator's name in the row, the second text view VideoAuthorInfoRelationAssem finds. */
    private static final String NAME_ID = "title";

    /** Separates a comment's time from its country, matching the row's own middle dot. */
    public static final String SEPARATOR = " · ";

    private static final String FIRST_STRONG_ISOLATE = String.valueOf((char) 0x2068);
    private static final String POP_DIRECTIONAL_ISOLATE = String.valueOf((char) 0x2069);

    private static int nameViewId;

    private static WeakReference<Activity> activityReference = new WeakReference<>(null);
    private static final GlobalLayoutHook LAYOUT_HOOK = new GlobalLayoutHook();

    /** The name as PineDrama wrote it, before a country was appended to it. */
    private static WeakReference<TextView> decoratedName = new WeakReference<>(null);
    private static CharSequence originalName;

    /** Exactly what was written over it, so a row PineDrama has since rebound is left alone. */
    private static CharSequence decoratedText;

    /** What that text was asked to say, so a name shortened to fit still counts as settled. */
    private static String decoratedHandle;
    private static String decoratedRegion;
    private static boolean decoratedIsolated;

    /** The row's width when the name was cut to fit, or -1 while no cut of ours is showing. */
    private static int fittedRowWidth = -1;

    /**
     * The hook follows whichever feed window comes to the front, the main feed or a detail pager,
     * and goes back to the feed when a detail page pauses.
     */
    private static final FrontWindow FRONT = new FrontWindow(true, new FrontWindow.Listener() {
        @Override public void onFront(Activity activity) {
            if (activity != activityReference.get()) installNow(activity);
        }

        @Override public void onGone(Activity activity) {
        }
    });

    /** The region is read by reflection, so it is resolved once per video, not per frame. */
    private static WeakReference<Object> regionAweme = new WeakReference<>(null);
    private static String regionValue;

    private static WeakReference<Object> handleAweme = new WeakReference<>(null);
    private static String handleValue;

    /**
     * The video each creator row was last bound to, by the row's own view. Weak both ways: the
     * row and the video are PineDrama's.
     */
    private static final Map<View, WeakReference<Object>> BOUND_ROWS = new WeakHashMap<>();

    private AuthorRegion() {
    }

    /**
     * Called from the patched {@code MainActivity.onCreate} and {@code DetailActivity.onCreate};
     * the work is posted. A copy recreated behind the window in front runs it after it has
     * stopped again, and leaves the hook where it is.
     */
    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        FRONT.add(activity);
        Utils.runOnMainThread(() -> {
            if (FRONT.mayTake(activity)) installNow(activity);
        });
    }

    private static void installNow(Activity activity) {
        try {
            if (activity.isFinishing()) {
                // Only the window the hook is on is torn down. A detail page whose posted install
                // runs after the user has already gone back would otherwise strip the feed's row.
                if (activity == activityReference.get()) {
                    stop();
                }
                return;
            }
            if (activity != activityReference.get()) {
                // The row in the window left behind gets its own name back.
                restore();
            }
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) {
                stop();
                Logger.printInfo(() -> "Author region found no content view to watch");
                return;
            }
            // The running package: a cloned build renames it, resource table and all.
            if (nameViewId == 0) {
                nameViewId = activity.getResources().getIdentifier(NAME_ID, "id", activity.getPackageName());
            }
            if (nameViewId == 0) {
                stop();
                HookStatus.missingViewId("author region", NAME_ID);
                return;
            }

            boolean installed = LAYOUT_HOOK.install(root, AuthorRegion::apply);
            activityReference = new WeakReference<>(activity);
            if (installed) {
                Logger.printDebug(() -> "Author region installed");
            }
            // A window coming back from behind a detail page need not lay out again.
            Utils.runOnMainThread(AuthorRegion::apply);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not install the author region", ex);
        }
    }

    /** Takes the hook off and forgets the window it was on. */
    private static void stop() {
        LAYOUT_HOOK.detach();
        restore();
        activityReference = new WeakReference<>(null);
    }

    /**
     * The player moved on to another video. A layout pass usually follows and does this anyway,
     * but a detail page lays out first while the feed's video is still the current one.
     */
    public static void onVideoChanged() {
        if (!active() || activityReference.get() == null) {
            return;
        }
        Utils.runOnMainThread(AuthorRegion::apply);
    }

    /**
     * Called as PineDrama binds a creator's row, with the row component and the VideoItemParams
     * it was handed.
     */
    public static void onRowBound(Object row, Object params) {
        if (!active()) return;
        try {
            Object view = Reflect.property(row, "getContainerView", "containerView");
            if (!(view instanceof View)) return;
            Object video = Reflect.property(params, "getAweme", "aweme");
            Object before;
            synchronized (BOUND_ROWS) {
                WeakReference<Object> previous = video == null
                        ? BOUND_ROWS.remove(view)
                        : BOUND_ROWS.put((View) view, new WeakReference<>(video));
                before = previous == null ? null : previous.get();
            }
            // A row bound again to another video need not lay out again if its text came back
            // the same length.
            if (before != video) onVideoChanged();
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not read the creator row's video", ex);
        }
    }

    private static void apply() {
        try {
            Activity activity = activityReference.get();
            if (activity == null) {
                LAYOUT_HOOK.detach();
                return;
            }
            if (activity.isFinishing()) {
                stop();
                return;
            }
            if (!FeedVisibility.isOnFeed(activity)) {
                restore();
                return;
            }

            // Resolving the text first keeps the row search off the layout path for every video
            // that has nothing to show.
            Object aweme = CurrentVideoAuthor.getAweme();
            String[] wanted = decoration(aweme);
            if (wanted == null) {
                restore();
                return;
            }
            TextView name = findName(activity, aweme);
            if (name == null) {
                restore();
                return;
            }
            HookStatus.bound("author region", NAME_ID);
            decorate(name, wanted[0], wanted[1]);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not show the author region", ex);
        }
    }

    /**
     * The name in the row bound to {@code aweme}, in {@code activity}'s window and shown. The
     * pager keeps the cells either side attached, each with a row of its own, so the video
     * decides which one. Should two rows carry it, the one whose cell shows most wins.
     */
    static TextView findName(Activity activity, Object aweme) {
        String id = idOf(aweme);
        if (id == null) return null;
        View window = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        List<View> rows = new ArrayList<>(2);
        synchronized (BOUND_ROWS) {
            for (Map.Entry<View, WeakReference<Object>> entry : BOUND_ROWS.entrySet()) {
                Object bound = entry.getValue().get();
                if (bound == aweme || id.equals(idOf(bound))) rows.add(entry.getKey());
            }
        }
        Rect visible = new Rect();
        TextView best = null;
        float bestShare = -1;
        for (View row : rows) {
            if (window != null && row.getRootView() != window) continue;
            View found = row.findViewById(nameViewId);
            if (!(found instanceof TextView) || !found.isShown()) continue;
            View cell = GestureActions.cellOf(found);
            float share = cell == found ? 1 : GestureActions.onScreenShare(cell, visible);
            if (share > bestShare) {
                best = (TextView) found;
                bestShare = share;
            }
        }
        return bestShare > 0 ? best : null;
    }

    private static String idOf(Object aweme) {
        return aweme == null ? null : Reflect.string(aweme, "getAid", "aid");
    }

    /**
     * Writes the row once. The handle replaces the display name; the country is appended after
     * whichever of the two is showing. PineDrama rewrites the row's text on every bind, so what
     * is read here is its own text unless this already ran against the view.
     */
    static void decorate(TextView name, String handle, String region) {
        if (name == null || (handle == null && region == null)) {
            restore();
            return;
        }

        CharSequence current = name.getText();
        CharSequence written = decoratedText;
        boolean ours = name == decoratedName.get() && current != null && written != null
                && current.toString().equals(written.toString());

        if (ours && Objects.equals(handle, decoratedHandle) && Objects.equals(region, decoratedRegion)
                && decoratedIsolated == (region != null && isolate(name, label(originalName, handle), region))) {
            // Already saying this. Every layout pass lands here, and the first one after the
            // write is when a name PineDrama cut short can be fitted.
            if (!name.isLayoutRequested()) refit(name, originalName, handle, region);
            return;
        }

        // Put back whatever was written before, then read the name again: on a video change the
        // text read a moment ago belonged to the previous video.
        restore();

        CharSequence text = name.getText();
        CharSequence updated = build(name, text, handle, region);
        if (text == null || updated == null || updated.toString().equals(text.toString())) {
            return;
        }

        decoratedName = new WeakReference<>(name);
        originalName = text;
        decoratedText = updated;
        decoratedHandle = handle;
        decoratedRegion = region;
        decoratedIsolated = region != null && isolate(name, label(text, handle), region);
        name.setText(updated);
        if (hasFixedWidth(name)) {
            // A row with a fixed width takes the new text without a layout pass, so no later pass
            // would come to fit it. Its layout is already rebuilt here.
            refit(name, text, handle, region);
        } else {
            // A weighted name keeps its old width on setText without asking for a layout, and
            // the country would be squeezed into the width of the name alone.
            name.requestLayout();
        }
    }

    /** A width the row can't change by measuring the text again. */
    private static boolean hasFixedWidth(TextView name) {
        ViewGroup.LayoutParams params = name.getLayoutParams();
        return params != null && params.width > 0;
    }

    private static void refit(TextView name, CharSequence original, String handle, String region) {
        CharSequence fitted = fit(name, label(original, handle), region);
        if (fitted != null && !fitted.toString().equals(String.valueOf(name.getText()))) {
            decoratedText = fitted;
            // Taken now, while the row still has the width the whole name overflowed.
            fittedRowWidth = name.getParent() instanceof View ? ((View) name.getParent()).getWidth() : -1;
            name.setText(fitted);
        } else if (fitted == null) {
            regrow(name, original, handle, region);
        }
    }

    /** Gives a name cut to fit more of its text back once the row has made room. */
    private static void regrow(TextView name, CharSequence original, String handle, String region) {
        CharSequence whole = build(name, original, handle, region);
        CharSequence label = label(original, handle);
        CharSequence shown = name.getText();
        if (whole == null || label == null || region == null || shown == null || fittedRowWidth < 0
                || whole.toString().equals(shown.toString()) || !(name.getParent() instanceof View)) {
            return;
        }
        boolean isolated = isolate(name, label, region);
        String tail = tail(region, isolated);
        if (!shown.toString().endsWith(tail)) return;
        String cutName = shown.subSequence(isolated ? 1 : 0, shown.length() - tail.length()).toString();
        int gaveUp = Math.max(0, fittedRowWidth - ((View) name.getParent()).getWidth());
        float room = name.getWidth() - name.getCompoundPaddingLeft() - name.getCompoundPaddingRight()
                + gaveUp - name.getPaint().measureText(tail);
        if (room <= 0) return;
        String longer = TextUtils.ellipsize(label, name.getPaint(), room, TextUtils.TruncateAt.END).toString();
        if (longer.equals(cutName) || longer.length() < cutName.length()) return;
        fittedRowWidth = -1;
        decoratedText = whole;
        name.setText(whole);
        name.requestLayout();
    }

    /**
     * PineDrama cuts a long name short with an ellipsis, and the country after it went with it.
     * Once the row has been laid out cut, the name itself is shortened so the country reads
     * whole. Null when the row fits, isn't laid out yet, or has no room for the country.
     */
    static CharSequence fit(TextView name, CharSequence label, String region) {
        if (label == null || region == null) {
            return null;
        }
        Layout layout = name.getLayout();
        if (layout == null || layout.getLineCount() != 1 || layout.getEllipsisCount(0) == 0) {
            return null;
        }
        boolean isolated = isolate(name, label, region);
        String tail = tail(region, isolated);
        float room = name.getWidth() - name.getCompoundPaddingLeft() - name.getCompoundPaddingRight()
                - name.getPaint().measureText(tail);
        if (room <= 0) {
            return null;
        }
        CharSequence shortened = TextUtils.ellipsize(label, name.getPaint(), room, TextUtils.TruncateAt.END);
        return shortened.length() == 0 ? null : join(shortened, tail, isolated);
    }

    /**
     * What the row should say. The handle replaces the display name outright; the country follows
     * whichever of the two is showing. concat rather than string addition, so a styled name keeps
     * its spans.
     */
    private static CharSequence build(TextView name, CharSequence original, String handle, String region) {
        CharSequence text = label(original, handle);
        if (text == null) {
            return null;
        }
        if (region == null) return text;
        boolean isolated = isolate(name, text, region);
        return join(text, tail(region, isolated), isolated);
    }

    /** Keep names and suffixes separate, letting their separator follow the paragraph's direction. */
    private static boolean isolate(TextView name, CharSequence label, String region) {
        if (hasRtl(label) || hasRtl(region)) return true;
        switch (name.getTextDirection()) {
            case View.TEXT_DIRECTION_RTL:
            case View.TEXT_DIRECTION_FIRST_STRONG_RTL:
                return true;
            case View.TEXT_DIRECTION_LOCALE:
                return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == View.LAYOUT_DIRECTION_RTL;
            case View.TEXT_DIRECTION_INHERIT:
            case View.TEXT_DIRECTION_FIRST_STRONG:
                return name.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            default:
                return false;
        }
    }

    private static boolean hasRtl(CharSequence text) {
        for (int at = 0; at < text.length();) {
            int point = Character.codePointAt(text, at);
            at += Character.charCount(point);
            byte direction = Character.getDirectionality(point);
            if (direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT
                    || direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
                    || direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING
                    || direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE || point == 0x2067) return true;
        }
        return false;
    }

    private static String tail(String region, boolean isolated) {
        String text = SEPARATOR + region;
        // Country and rate are separate fields. Their own directions keep localized numbers
        // intact, while the paragraph puts the country nearest the name in either direction.
        return isolated ? POP_DIRECTIONAL_ISOLATE + SEPARATOR + FIRST_STRONG_ISOLATE
                + region.replace(SEPARATOR, POP_DIRECTIONAL_ISOLATE + SEPARATOR + FIRST_STRONG_ISOLATE)
                + POP_DIRECTIONAL_ISOLATE : text;
    }

    private static CharSequence join(CharSequence label, String tail, boolean isolated) {
        return isolated ? TextUtils.concat(FIRST_STRONG_ISOLATE, label, tail) : TextUtils.concat(label, tail);
    }

    /** The name part of the row: the handle when asked for, otherwise PineDrama's own name. */
    private static CharSequence label(CharSequence original, String handle) {
        if (original == null) {
            return null;
        }
        return handle == null ? original : "@" + handle;
    }

    /** Lets a test drive the id the activity's resources would otherwise supply. */
    static void setNameViewId(int nameId) {
        nameViewId = nameId;
    }

    /** Lets a test stand in for the patched bind and the activity it runs in. */
    static void resetForTests() {
        synchronized (BOUND_ROWS) {
            BOUND_ROWS.clear();
        }
        restore();
        regionAweme = new WeakReference<>(null);
        regionValue = null;
        handleAweme = new WeakReference<>(null);
        handleValue = null;
    }

    /**
     * The handle and what follows the name for the video on screen, in that order, or null when
     * no switch asks for anything this video can supply. Each switch only ever reads its own
     * value: turning the country on must not start showing handles.
     */
    static String[] decoration(Object aweme) {
        if (!active() || aweme == null) return null;
        boolean names = SettingsStatus.authorRegionEnabled;
        String handle = names && Settings.SHOW_AUTHOR_HANDLE.get() ? handle(aweme) : null;
        String region = names && Settings.SHOW_AUTHOR_REGION.get() ? shown(region(aweme)) : null;
        String rate = EngagementRate.forVideo(aweme);
        String tail = region == null ? rate : rate == null ? region : region + SEPARATOR + rate;
        return handle == null && tail == null ? null : new String[]{handle, tail};
    }

    /** Whether a patch that writes beside the creator's name is in this build. */
    private static boolean active() {
        return SettingsStatus.authorRegionEnabled || SettingsStatus.engagementRateEnabled;
    }

    /** The two letter country the current video was posted from, upper case. */
    private static String region(Object aweme) {
        if (aweme == null) {
            regionAweme = new WeakReference<>(null);
            regionValue = null;
            return null;
        }
        if (aweme == regionAweme.get()) {
            return regionValue;
        }
        regionValue = regionCode(Reflect.string(aweme, "getRegion", "region"));
        regionAweme = new WeakReference<>(aweme);
        return regionValue;
    }

    /** The creator's @name for the current video, without the at sign. */
    private static String handle(Object aweme) {
        if (aweme == null) {
            handleAweme = new WeakReference<>(null);
            handleValue = null;
            return null;
        }
        if (aweme == handleAweme.get()) {
            return handleValue;
        }
        Object author = Reflect.property(aweme, "getAuthor", "author");
        String unique = Reflect.string(author, "getUniqueId", "uniqueId");
        String trimmed = unique == null ? null : unique.trim();
        handleValue = trimmed == null || trimmed.isEmpty() ? null : trimmed;
        handleAweme = new WeakReference<>(aweme);
        return handleValue;
    }

    static void restore() {
        TextView name = decoratedName.get();
        CharSequence previous = originalName;
        CharSequence written = decoratedText;
        decoratedName = new WeakReference<>(null);
        originalName = null;
        decoratedText = null;
        decoratedHandle = null;
        decoratedRegion = null;
        decoratedIsolated = false;
        fittedRowWidth = -1;

        if (name == null || previous == null || written == null) {
            return;
        }

        // Only undo the exact edit made here. A row PineDrama has rebound since carries its own
        // text, and a new creator's name can begin with the old one.
        CharSequence now = name.getText();
        if (now != null && now.toString().equals(written.toString())) {
            name.setText(previous);
            if (!hasFixedWidth(name)) name.requestLayout();
        }
    }

    /** How many creators' countries are kept for the comment list to fall back on. */
    private static final int MAX_SEEN = 256;

    /**
     * The country of every creator whose video came up in the feed lately, by handle. Access ordered
     * and bounded, so it keeps the creators the reader met last; the video change runs on the main
     * thread but the comment cell may ask from another, so every touch is under the map's lock.
     */
    private static final Map<String, String> SEEN_AT_BIND = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_SEEN;
        }
    };

    /**
     * One spelling of a handle for both sides of the cache: the at sign and spaces off, lower
     * case, because handles are not case sensitive. Null for no handle.
     */
    static String handleKey(String handle) {
        if (handle == null) {
            return null;
        }
        String key = handle.trim();
        if (key.startsWith("@")) {
            key = key.substring(1).trim();
        }
        return key.isEmpty() ? null : key.toLowerCase(Locale.ROOT);
    }

    /**
     * The same countries by account id (#201). A uid never changes spelling or owner, so it
     * answers for a commenter whose handle is missing or was changed since the video was bound.
     * Bounded and access ordered like the handle cache, under its own lock.
     */
    private static final Map<String, String> SEEN_BY_UID = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_SEEN;
        }
    };

    /**
     * The video on screen changed: its creator's country is the one thing PineDrama sends that a
     * comment row can use, when that creator comments on a video.
     */
    public static void rememberVideo(Object aweme) {
        if (aweme == null) {
            return;
        }
        Object author = Reflect.property(aweme, "getAuthor", "author");
        rememberSeen(Reflect.string(author, "getUid", "uid"), Reflect.string(author, "getUniqueId", "uniqueId"),
                Reflect.string(aweme, "getRegion", "region"));
    }

    public static void rememberSeen(String handle, String region) {
        rememberSeen(null, handle, region);
    }

    /** Remembers a country under the account's id and its handle, whichever of the two is known. */
    public static void rememberSeen(String uid, String handle, String region) {
        String code = regionCode(region);
        if (code == null) {
            return;
        }
        String key = handleKey(handle);
        if (key != null) {
            synchronized (SEEN_AT_BIND) {
                SEEN_AT_BIND.put(key, code);
            }
        }
        String id = uid == null ? null : uid.trim();
        if (id != null && !id.isEmpty()) {
            synchronized (SEEN_BY_UID) {
                SEEN_BY_UID.put(id, code);
            }
        }
    }

    /**
     * What a comment's own account carried, kept for the same person's later comments: the uid
     * always, the handle only when the feed hasn't already remembered one, so a country the
     * feed bound is never replaced by a comment's.
     */
    public static void learnFromComment(String uid, String handle, String region) {
        String code = regionCode(region);
        if (code == null) {
            return;
        }
        String key = handleKey(handle);
        if (key != null) {
            synchronized (SEEN_AT_BIND) {
                if (!SEEN_AT_BIND.containsKey(key)) {
                    SEEN_AT_BIND.put(key, code);
                }
            }
        }
        rememberSeen(uid, null, code);
    }

    /** The country last remembered for this account id, or null. */
    public static String seenRegionByUid(String uid) {
        String id = uid == null ? null : uid.trim();
        if (id == null || id.isEmpty()) {
            return null;
        }
        synchronized (SEEN_BY_UID) {
            return SEEN_BY_UID.get(id);
        }
    }

    /**
     * The country a creator's video last showed in the feed, or null when none was bound with
     * one. The exact handle is the key, so a different commenter never gets someone else's.
     */
    public static String seenRegion(String handle) {
        String key = handleKey(handle);
        if (key == null) {
            return null;
        }
        synchronized (SEEN_AT_BIND) {
            return SEEN_AT_BIND.get(key);
        }
    }

    /** Lets a test start from no remembered creators. */
    public static void forgetSeenRegions() {
        synchronized (SEEN_AT_BIND) {
            SEEN_AT_BIND.clear();
        }
        synchronized (SEEN_BY_UID) {
            SEEN_BY_UID.clear();
        }
    }

    /** A country code the way HushPine shows one, trimmed and upper case, or null when there's none. */
    public static String regionCode(String raw) {
        String trimmed = raw == null ? null : raw.trim();
        return trimmed == null || trimmed.isEmpty() ? null : trimmed.toUpperCase(Locale.ROOT);
    }

    /**
     * A country code the way the reader asked to see it: its flag with Show the country as a
     * flag on (#157), made of the two regional indicator letters every flag emoji is, or else the
     * code. Anything that isn't two letters A to Z stays as it is.
     */
    public static String shown(String code) {
        if (code == null || code.length() != 2 || !Settings.REGION_AS_FLAG.get()) {
            return code;
        }
        StringBuilder flag = new StringBuilder(4);
        for (int i = 0; i < 2; i++) {
            char letter = code.charAt(i);
            if (letter < 'A' || letter > 'Z') {
                return code;
            }
            flag.appendCodePoint(0x1F1E6 + (letter - 'A'));
        }
        return flag.toString();
    }
}
