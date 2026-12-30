package app.southstar21.extension.instagram.reels;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import app.southstar21.extension.shared.settings.SystemColors;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Disable Reels patch: entry points for every hook and their settings.
 * <ul>
 *   <li>Home feed: Instagram parses each feed item through one method, which returns null
 *       here for reels and reel units. Every caller skips null items.</li>
 *   <li>Explore: same for each section of the grid that holds a reel. Removing single tiles
 *       would break Instagram's fixed grid layouts, so whole sections go.</li>
 *   <li>Reels player: its vertical ViewPager2 is recognized by its view id.</li>
 * </ul>
 */
public final class DisableReelsPatch {
    /** Where its parts record that they stopped working. */
    private static final Health.Feature HOME_FEED = Health.feature("Disable Reels", "Home feed"),
            EXPLORE = Health.feature("Disable Reels", "Explore"),
            STOP_SCROLLING = Health.feature("Disable Reels", "Stop scrolling"),
            PLAYER_BLOCK = Health.feature("Disable Reels", "Block Reels player"),
            QUIET = Health.feature("Disable Reels", "Quiet shared reels");

    private static final String TAG = "southstar21/DisableReels";

    static final BooleanSetting HIDE_IN_FEED = new BooleanSetting("reels_hide_in_feed",
            "Home feed", "Reel posts and suggested reels carousels.", false, false)
            .help("Reel posts and the Suggested reels rows are left out of the home feed as it loads, and the "
                    + "posts around them close up. Posts loaded before you switch it on may still show once.")
            .places("Home feed", "!Reels tab", "!Chats");
    static final BooleanSetting HIDE_IN_EXPLORE = new BooleanSetting("reels_hide_in_explore",
            "Explore", "Grid sections that contain a reel.", false, false)
            .help("Explore's grid comes in sections. Every section with a reel in it is left out, so the grid "
                    + "holds only photos and carousels. Whole sections go, because Instagram's fixed grid can't "
                    + "lose single tiles.")
            .places("Explore grid", "!Search results");
    static final BooleanSetting NO_SCROLLING = new BooleanSetting("reels_no_scrolling",
            "Stop scrolling", "A reel opened outside the Reels tab plays alone, no swiping to the next one.",
            false, false)
            .help("A reel you open outside the Reels tab plays on its own. Swiping up does nothing, so one reel "
                    + "from a chat doesn't turn into twenty. The Reels tab itself still scrolls.")
            .places("Reels in posts", "Sent in chats", "Opened from Explore", "!Reels tab");
    static final BooleanSetting BLOCK_PLAYER = new BooleanSetting("reels_block_player",
            "Block Reels player", "Reels don't open at all, including ones sent in messages.", false, false)
            .help("Reels don't open at all, wherever you tap one, also when a friend sends you one. Switch it "
                    + "off for a moment to watch a reel someone sent you.")
            .places("Posts", "Chats", "Explore");
    static final BooleanSetting QUIET_SHARES = new BooleanSetting("reels_quiet_shares",
            "Quiet shared reels", "Reels and posts sent to you in chats notify silently.", false, false)
            .help("When someone sends you a reel or a post, its notification comes without a sound, a vibration "
                    + "or a popup. It's still in the notification list, and the chat stays unread. Written "
                    + "messages, photos, voice messages and replies to your stories notify as before.")
            .places("Reels sent to you", "Posts sent to you", "!Written messages");

    public static final PatchSettings SETTINGS = new PatchSettings("reels",
            "Disable Reels",
            "Removes Reels from Instagram.",
            DisableReelsPatch::isIncluded,
            new SettingsGroup("Remove Reels from",
                    "Changes apply to newly loaded posts. The Reels tab is in Navigation buttons.",
                    HIDE_IN_FEED, HIDE_IN_EXPLORE),
            new SettingsGroup("Player", NO_SCROLLING, BLOCK_PLAYER),
            new SettingsGroup("Notifications", QUIET_SHARES))
            .scenes(ReelsScene::create)
            .heroes(ReelsHero::create, "Instagram without the endless reels")
            .icon(Icons.Glyph.NO_REELS, SystemColors.PINK_LIGHT)
            .about("Takes Reels out of the places they show up uninvited: reel posts and suggested reels in "
                    + "the home feed, and grid sections with reels in Explore. A reel someone sends you can play "
                    + "alone, with no swiping to the next one, or not open at all. Each part is off until you "
                    + "switch it on. The Reels tab itself is hidden in Navigation buttons.",
                    "Reels are the most addictive part of Instagram: short, endless and picked to keep you "
                    + "swiping. This keeps Instagram about the people you follow.");

    /** The patch makes this return true, so the menu only shows patches that were applied. */
    @SuppressWarnings("unused")
    public static boolean isIncluded() {
        return false;
    }

    // The methods below are overwritten by the patch to call Instagram's obfuscated getters, or
    // to name an obfuscated class.

    /** FeedItem's type, an enum such as MEDIA, AD or CLIPS_NETEGO. */
    @SuppressWarnings("unused")
    public static Object feedItemType(Object feedItem) {
        return null;
    }

    /** FeedItem's media, or null if it isn't a post. */
    @SuppressWarnings("unused")
    public static Object feedItemMedia(Object feedItem) {
        return null;
    }

    /** Media's ProductType enum, CLIPS for reels. */
    @SuppressWarnings("unused")
    public static Object productType(Object media) {
        return null;
    }

    /** The name of Instagram's class for a post, which 459 obfuscated. The patch makes this return it. */
    @SuppressWarnings("unused")
    public static String mediaClassName() {
        return "com.instagram.feed.media.Media";
    }

    // region Home feed

    /** Feed units that are all about reels, whatever media they hold. */
    private static final String[] REEL_FEED_ITEM_TYPES = {
            "CLIPS_NETEGO",                 // "Suggested reels" carousel
            "IMMERSIVE_SEGUE_ITEM",         // "Keep watching" entry into the reels viewer
            "HATCH_IMMERSIVE_IN_FEED_UNIT", // Full screen reels unit inside the feed
            "VIBES_IN_FEED_UNIT",           // AI video reels unit
    };

    /** Called with each feed item Instagram parses. Returning null drops it. */
    @SuppressWarnings("unused")
    public static Object filterFeedItem(Object item) {
        if (item == null) return null;
        try {
            if (SETTINGS.isActive() && HIDE_IN_FEED.get() && isReelFeedItem(item)) return null;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to filter feed item", t);
            Health.report(HOME_FEED, t);
        }
        return item;
    }

    private static boolean isReelFeedItem(Object item) {
        Object type = null;
        try {
            type = feedItemType(item);
        } catch (Throwable ignored) {
            // Instagram's getter throws if the item has no type yet.
        }
        if (type instanceof Enum) {
            String name = ((Enum<?>) type).name();
            for (String reelType : REEL_FEED_ITEM_TYPES) {
                if (reelType.equals(name)) return true;
            }
        }
        Object media = null;
        try {
            media = feedItemMedia(item);
        } catch (Throwable ignored) {
            // Some builds' getter throws if the item has no content yet.
        }
        return isReel(media);
    }

    // endregion

    // region Explore

    private static final int MAX_DEPTH = 6;
    private static final int MAX_VISITED = 400;
    private static final String MEDIA_CLASS = mediaClassName();
    private static final Map<Class<?>, Field[]> fieldCache = new HashMap<>();

    /** Called with each Explore grid section Instagram parses. Returning null drops it. */
    @SuppressWarnings("unused")
    public static Object filterExploreSection(Object section) {
        if (section == null) return null;
        try {
            if (SETTINGS.isActive() && HIDE_IN_EXPLORE.get()
                    && containsReel(section, 0, new IdentityHashMap<>())) {
                return null;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to filter explore section", t);
            Health.report(EXPLORE, t);
        }
        return section;
    }

    /**
     * Sections are obfuscated models (package X) nesting layout items, lists and Media, so
     * this walks their fields by type rather than by name.
     */
    private static boolean containsReel(Object value, int depth, IdentityHashMap<Object, Boolean> visited)
            throws IllegalAccessException {
        if (value == null || depth > MAX_DEPTH || visited.size() > MAX_VISITED) return false;
        if (visited.put(value, Boolean.TRUE) != null) return false;

        Class<?> type = value.getClass();
        if (MEDIA_CLASS.equals(type.getName())) return isReel(value);
        if (value instanceof Collection) {
            for (Object element : (Collection<?>) value) {
                if (containsReel(element, depth + 1, visited)) return true;
            }
            return false;
        }
        if (!type.getName().startsWith("X.")) return false;

        for (Field field : fieldsOf(type)) {
            if (containsReel(field.get(value), depth + 1, visited)) return true;
        }
        return false;
    }

    /** Instance fields that can hold a model, a list or Media. */
    private static Field[] fieldsOf(Class<?> type) {
        synchronized (fieldCache) {
            Field[] fields = fieldCache.get(type);
            if (fields != null) return fields;
            List<Field> list = new ArrayList<>();
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || fieldType == String.class) continue;
                field.setAccessible(true);
                list.add(field);
            }
            fields = list.toArray(new Field[0]);
            fieldCache.put(type, fields);
            return fields;
        }
    }

    // endregion

    private static boolean isReel(Object media) {
        if (media == null) return false;
        Object type = productType(media);
        return type instanceof Enum && "CLIPS".equals(((Enum<?>) type).name());
    }

    // region Notifications

    /**
     * Called for each notification Instagram is about to show, with its push's category: the kind
     * of thing it is about, which Instagram's server names the same in every language. Whether to
     * show it silently, as Instagram does with notifications it finds less important.
     */
    @SuppressWarnings("unused")
    public static boolean showsQuietly(String category) {
        try {
            return isSharedPost(category) && SETTINGS.isActive() && QUIET_SHARES.get();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to check a notification", t);
            Health.report(QUIET, t);
            return false;
        }
    }

    /**
     * A reel or a post sent in a chat. Everything else isn't: a story someone sent
     * ("story_share") or answered ("reel_share": Instagram calls stories reels there) can hold words.
     */
    static boolean isSharedPost(String category) {
        return "direct_v2_clips_share".equals(category) || "direct_v2_media_share".equals(category);
    }

    // endregion

    // region Player

    private static int reelsPagerId = -1;
    /** Players already closed, by fragment: Instagram reuses a player's view for the next one. */
    private static final WeakHashMap<Object, WeakReference<View>> blockedViewers = new WeakHashMap<>();
    /** Player views hidden as they were closed, shown again if a player that's let through gets one. */
    private static final WeakHashMap<View, Boolean> hiddenViews = new WeakHashMap<>();

    private static boolean isReelsPager(View pager) {
        if (reelsPagerId == -1) {
            reelsPagerId = pager.getResources().getIdentifier(
                    "clips_viewer_view_pager", "id", "com.instagram.android");
        }
        return reelsPagerId != 0 && pager.getId() == reelsPagerId;
    }

    private static boolean stopsScrolling() {
        return SETTINGS.isActive() && NO_SCROLLING.get();
    }

    private static int tabPagerId = -1;

    /**
     * The Reels tab uses the same pager as the player opened from a message or profile. Only the
     * latter is locked: the tab is where Reels are meant to be scrolled (it's hidden in
     * Navigation buttons instead).
     */
    private static boolean inReelsTab(View pager) {
        if (tabPagerId == -1) {
            tabPagerId = pager.getResources().getIdentifier(
                    "swipeable_tab_view_pager", "id", "com.instagram.android");
        }
        if (tabPagerId == 0) return false;
        for (android.view.ViewParent p = pager.getParent(); p instanceof View; p = p.getParent()) {
            if (((View) p).getId() == tabPagerId) return true;
        }
        return false;
    }

    private static void setUserInputEnabled(View pager, boolean enabled) throws Exception {
        pager.getClass().getMethod("setUserInputEnabled", boolean.class).invoke(pager, enabled);
    }

    /** Called when any ViewPager2 gets an adapter. Locks the Reels player's pager. */
    @SuppressWarnings("unused")
    public static void onPagerAdapterSet(View pager) {
        try {
            if (!stopsScrolling() || !isReelsPager(pager)) return;
            if (pager.isAttachedToWindow()) {
                if (!inReelsTab(pager)) setUserInputEnabled(pager, false);
                return;
            }
            // Not in the hierarchy yet, so it can't tell whether it's the tab: lock it for now and
            // decide once it's attached.
            setUserInputEnabled(pager, false);
            pager.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    v.removeOnAttachStateChangeListener(this);
                    try {
                        if (inReelsTab(v)) setUserInputEnabled(v, true);
                    } catch (Throwable t) {
                        Log.e(TAG, "Failed to unlock the Reels tab", t);
                        Health.report(STOP_SCROLLING, t);
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Failed to lock reels pager", t);
            Health.report(STOP_SCROLLING, t);
        }
    }

    /** Called from ViewPager2.setUserInputEnabled. Keeps the Reels player's pager locked. */
    @SuppressWarnings("unused")
    public static boolean pagerUserInputEnabled(View pager, boolean enabled) {
        try {
            if (enabled && stopsScrolling() && isReelsPager(pager)
                    && !(pager.isAttachedToWindow() && inReelsTab(pager))) {
                return false;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to check reels pager", t);
            Health.report(STOP_SCROLLING, t);
        }
        return enabled;
    }

    /**
     * Called from ViewPager2.setUserInputEnabled right after it stored {@code enabled}. Turns the
     * Reels player's pager off again if it has to stay locked; that call comes back here with
     * false and stops.
     */
    @SuppressWarnings("unused")
    public static void onPagerUserInputSet(View pager, boolean enabled) {
        if (!enabled || pagerUserInputEnabled(pager, true)) return;
        try {
            setUserInputEnabled(pager, false);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to keep reels pager locked", t);
            Health.report(STOP_SCROLLING, t);
        }
    }

    private static int fragmentTagId = -1;

    /** The player's fragment, which Instagram keeps in a view tag, or null. */
    private static Object fragmentOf(View viewer) {
        if (fragmentTagId == -1) {
            fragmentTagId = viewer.getResources().getIdentifier(
                    "fragment_container_view_tag", "id", "com.instagram.android");
        }
        return fragmentTagId == 0 ? null : viewer.getTag(fragmentTagId);
    }

    /**
     * Whether {@code fragment} is the Reels tab's player. It names itself through getModuleName(),
     * which isn't obfuscated.
     */
    private static boolean isReelsTab(Object fragment) {
        if (fragment == null) return false;
        try {
            Object module = fragment.getClass().getMethod("getModuleName").invoke(fragment);
            return "clips_viewer_clips_tab".equals(module);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Called when the Reels player's view is created. Closes it again if it's blocked. The Reels
     * tab's player is left alone: the tab is hidden in Navigation buttons instead.
     */
    @SuppressWarnings("unused")
    public static void onReelsViewerCreated(View view) {
        try {
            if (view == null || !SETTINGS.isActive() || !BLOCK_PLAYER.get()) return;
            Object fragment = fragmentOf(view);
            if (isReelsTab(fragment)) {
                if (hiddenViews.remove(view) != null) view.setVisibility(View.VISIBLE);
                return;
            }
            Object key = fragment != null ? fragment : view;
            WeakReference<View> blocked = blockedViewers.get(key);
            if (blocked != null && blocked.get() == view) return;
            // Its page is still there and made its view again: hidden and closed again, unless it
            // is on its way out by then.
            boolean again = blocked != null;
            blockedViewers.put(key, new WeakReference<>(view));
            Activity activity = activityOf(view.getContext());
            if (activity == null) return;
            if (!again) Toast.makeText(activity, Tr.t("Reels are disabled"), Toast.LENGTH_SHORT).show();
            view.setVisibility(View.INVISIBLE);
            hiddenViews.put(view, Boolean.TRUE);
            view.post(() -> {
                if (!activity.isFinishing() && (!again || view.isAttachedToWindow())) activity.onBackPressed();
            });
        } catch (Throwable t) {
            Log.e(TAG, "Failed to block reels player", t);
            Health.report(PLAYER_BLOCK, t);
        }
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    // endregion
}
