package app.fblite.extension.hideads;

import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Hides sponsored posts in the news feed.
 *
 * The feed is the container with component id 30001. A post is not one child but a run of children
 * (separator, header, text, media, actions) sharing the same group id (X.0hd.A0w). A sponsored post's
 * header is tappable (A2Z, A2m) and has the references in X.0hg.A0M, which organic headers lack; this
 * holds whatever the language of the "Sponsored" label. The header must also hold a text with letters (the
 * advertiser name): the per-photo action rows of a multi-photo post are tappable with references too, and
 * hiding their group hid the photos.
 *
 * A post opened on its own (from Saved, a notification or a link) is one child that holds the whole post and
 * is tappable with references, so the rule would hide all of it and leave only the comments. That child carries
 * the string "fb_permalink" in a field of the component, and is never treated as a sponsored header. The
 * field is found by its value, not by its obfuscated name.
 *
 * Children are never removed, because the server updates the feed by child index. They are marked
 * hidden (A2c, which the renderer and hit testing skip) and get height 0, and the feed list stacks
 * rows by height, so no gap is left.
 *
 * Sponsored reels are handled by {@link ReelAds}, called from here for every decoded component.
 *
 * Field names are for Facebook Lite 536.0.0.11.107.
 */
public final class SponsoredPosts {
    private static final int FEED_CONTAINER_ID = 30001;
    private static final int MENU_COMPONENT_ID = 27;
    private static final int STORIES_MAX_INDEX = 4;
    private static final long SETTINGS_CHECK_MS = 1000;

    private static final int FLAG_PERMALINK = 1;
    private static final int FLAG_STORIES = 1 << 1;
    private static final int FLAG_SUGGESTED = 1 << 2;
    private static final int FLAG_REELS = 1 << 3;
    private static final int FLAG_TEXT_SCANNED = 1 << 4;
    private static final Map<Object, Integer> NODE_FLAGS =
            Collections.synchronizedMap(new WeakHashMap<Object, Integer>());

    private static volatile boolean disabled;
    private static volatile boolean resolved;
    private static Field id, group, height, hidden, parent, tappable, tappableFlag, references;
    private static Field[] strings;
    private static final AtomicInteger PERMALINK_LOGS = new AtomicInteger();
    private static Method children;

    private static long settingsCheckedAt = -SETTINGS_CHECK_MS;
    private static boolean cachedSuggested;
    private static boolean cachedStories;
    private static boolean cachedReels;

    /** Children at least this tall (px) are Reels. */
    private static final int REELS_HEIGHT = 1800;

    private SponsoredPosts() {
    }

    /** Called after the app decoded the props of a component. */
    public static void afterDecode(Object component) {
        if (component == null) return;
        AdTrace.onDecode(component);
        // Sponsored reels are collapsed here too, in the Reels list only (see ReelAds).
        ReelAds.afterDecode(component);
        if (disabled) return;
        try {
            if (!resolved) resolve();
            Object feed = null;
            if (((Short) id.get(component)) == FEED_CONTAINER_ID) {
                feed = component;
            } else {
                Object p = parent.get(component);
                if (p != null && ((Short) id.get(p)) == FEED_CONTAINER_ID) feed = p;
            }
            if (feed != null) {
                if (component != feed) NODE_FLAGS.remove(component);
                hide(feed);
            }
        } catch (Throwable t) {
            disabled = true;
            Log.e(OriginalClass.TAG, "Hiding sponsored posts failed, turning it off", t);
        }
    }

    private static synchronized void refreshSettings() {
        long now = SystemClock.uptimeMillis();
        if (now - settingsCheckedAt < SETTINGS_CHECK_MS) return;
        settingsCheckedAt = now;
        cachedSuggested = AdLog.setting("hide_suggested_posts", false);
        cachedStories = AdLog.setting("hide_feed_stories", false);
        cachedReels = AdLog.setting("hide_feed_reels", false);
    }

    private static void hide(Object feed) throws Exception {
        List<?> posts = (List<?>) children.invoke(feed);
        if (posts == null) return;

        refreshSettings();
        boolean hideSuggested = cachedSuggested;
        boolean hideStories = cachedStories;
        boolean hideReels = cachedReels;
        boolean needCustom = hideSuggested || hideStories || hideReels;

        Set<Integer> sponsored = null;
        int idx = 0;
        for (Object child : posts) {
            int curIdx = idx++;
            if (child == null) continue;
            int g = (Integer) group.get(child);
            boolean alreadyHiddenChild = (Boolean) hidden.get(child);
            if (g == 0 && alreadyHiddenChild) continue;

            Integer cached = NODE_FLAGS.get(child);
            int f = cached != null ? cached : (isPermalink(child) ? FLAG_PERMALINK : 0);
            if (cached == null) {
                NODE_FLAGS.put(child, f);
            }
            boolean permalink = (f & FLAG_PERMALINK) != 0;

            boolean matchedCustom = false;
            if (needCustom && !permalink) {
                try {
                    if ((f & FLAG_TEXT_SCANNED) == 0) {
                        ScanState st = new ScanState();
                        scanSubtree(child, 0, st);
                        f &= ~(FLAG_STORIES | FLAG_SUGGESTED | FLAG_REELS);
                        if (st.isStories) f |= FLAG_STORIES;
                        if (st.isSuggested) f |= FLAG_SUGGESTED;
                        if (st.isReels && !st.isMenu) f |= FLAG_REELS;
                        int h = (Integer) height.get(child);
                        if (st.hasText || h > 0 || alreadyHiddenChild) {
                            f |= FLAG_TEXT_SCANNED;
                        }
                        NODE_FLAGS.put(child, f);
                    }
                    if (hideStories && curIdx < STORIES_MAX_INDEX && (f & FLAG_STORIES) != 0) {
                        if (!alreadyHiddenChild) {
                            hidden.setBoolean(child, true);
                            height.setInt(child, 0);
                        }
                        matchedCustom = true;
                    }
                } catch (Throwable ignored) {
                    // Never allow optional feed filters to disable core sponsored-post hiding.
                }
            }
            if (matchedCustom) continue;

            if (g != 0 && (Boolean) tappable.get(child) && (Boolean) tappableFlag.get(child) && references.get(child) != null
                    && !permalink && AdTrace.hasNameText(child)) {
                if (sponsored == null) sponsored = new HashSet<>();
                sponsored.add(g);
                continue;
            }

            if (needCustom && !permalink) {
                try {
                    if (hideSuggested && g != 0 && (f & FLAG_SUGGESTED) != 0) {
                        if (sponsored == null) sponsored = new HashSet<>();
                        sponsored.add(g);
                        continue;
                    }
                    if (hideReels && (f & FLAG_REELS) != 0 && ((Short) id.get(child)) != MENU_COMPONENT_ID) {
                        if (g != 0) {
                            if (sponsored == null) sponsored = new HashSet<>();
                            sponsored.add(g);
                        } else if (!alreadyHiddenChild) {
                            hidden.setBoolean(child, true);
                            height.setInt(child, 0);
                        }
                    }
                } catch (Throwable ignored) {
                    // Isolate optional feed filters from core sponsored-post hiding.
                }
            }
        }
        if (AdLog.enabled()) AdTrace.checkFeed(posts, sponsored);

        int byGroup = 0;
        int byLabel = 0;
        int alreadyHidden = 0;
        for (Object child : posts) {
            if (child == null) continue;
            boolean isHidden = (Boolean) hidden.get(child);
            if (isHidden) alreadyHidden++;
            if (sponsored != null && sponsored.contains((Integer) group.get(child))) {
                if (!isHidden) {
                    hidden.setBoolean(child, true);
                    height.setInt(child, 0);
                }
                byGroup++;
                continue;
            }
            // A child that carries a sponsored label ("Sponsored" in the feed, "Ad" in Marketplace, where an ad row holds
            // two ads under two advertiser names) is hidden whatever its structure. Items as tall as a screen are Reels,
            // which are left to SponsoredReels.
            if (!isHidden && (Integer) height.get(child) < REELS_HEIGHT && AdTrace.hasSponsoredLabel(child)) {
                if (AdLog.enabled()) AdLog.log("ads", "HIDE labelled item " + AdTrace.describe(child));
                hidden.setBoolean(child, true);
                height.setInt(child, 0);
                byLabel++;
            }
        }
        if (AdLog.enabled()) summarize(posts, byGroup, byLabel, alreadyHidden);
    }

    private static final class ScanState {
        int visited;
        boolean hasText;
        boolean isMenu;
        boolean isStories;
        boolean isSuggested;
        boolean isReels;
        String prevToken;
    }

    private static void scanSubtree(Object node, int depth, ScanState st) {
        if (node == null || depth > 40 || ++st.visited > 4000) return;
        String raw = AdTrace.textOf(node);
        if (raw != null && !raw.isEmpty()) {
            String cleaned = AdTrace.clean(raw);
            if (!cleaned.isEmpty()) {
                st.hasText = true;
                String t = Normalizer.normalize(cleaned, Normalizer.Form.NFKC);
                if ("邀請朋友".equals(t) || "Invite friends".equals(t) || "粉絲專頁".equals(t) || "動態回顧".equals(t)) {
                    st.isMenu = true;
                }
                if ("建立限時動態".equals(t) || "Create story".equals(t)) {
                    st.isStories = true;
                }
                if ("為你推薦".equals(t) || "Suggested for you".equals(t)
                        || t.startsWith("• 追蹤") || t.startsWith("• Follow")
                        || ("•".equals(st.prevToken) && ("追蹤".equals(t) || "Follow".equals(t)))) {
                    st.isSuggested = true;
                }
                if ("瀏覽 Reels".equals(t) || "Watch Reels".equals(t) || "Explore Reels".equals(t)
                        || "Reels".equals(t) || "連續短片".equals(t)) {
                    st.isReels = true;
                }
                st.prevToken = t;
            }
        }
        for (Object sub : AdTrace.children(node)) {
            scanSubtree(sub, depth + 1, st);
        }
    }

    /** True for the child that holds a whole post opened on its own (component field value "fb_permalink"). */
    static boolean isPermalink(Object child) {
        try {
            if (!resolved) resolve();
            for (Field f : strings) {
                Object v = f.get(child);
                if (v instanceof String && ((String) v).startsWith("fb_permalink")) {
                    if (AdLog.enabled() && PERMALINK_LOGS.getAndIncrement() < 5) {
                        AdLog.log("ads", "KEEP permalink post " + AdTrace.describe(child));
                    }
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static final Object SUMMARY_LOCK = new Object();
    private static String lastSummary = "";

    /**
     * Debug log: one line per decode of container 30001 that is small (an empty or nearly empty screen, such as a
     * creator's Reels page that says "No reels yet") or where this class hid something. It shows whether the
     * patch touched the list, and the texts of its children, so a list that arrives empty from the server can be told
     * from one that was emptied here.
     */
    private static void summarize(List<?> posts, int byGroup, int byLabel, int alreadyHidden) {
        if (posts.size() > 12 && byGroup + byLabel == 0) return;
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("LIST30001 children=").append(posts.size()).append(" hidden-by-group-rule=").append(byGroup)
                    .append(" hidden-by-label-rule=").append(byLabel).append(" hidden-before=").append(alreadyHidden);
            int shown = 0;
            for (Object child : posts) {
                if (shown++ >= 12) break;
                sb.append("\n    [").append(shown - 1).append("] ").append(AdLog.cut(AdTrace.describe(child), 160))
                        .append(" hidden=").append(hidden.get(child)).append(" h=").append(height.get(child));
            }
            String line = sb.toString();
            synchronized (SUMMARY_LOCK) {
                if (line.equals(lastSummary)) return;
                lastSummary = line;
            }
            AdLog.log("listcheck", line);
        } catch (Throwable ignored) {
        }
    }

    private static synchronized void resolve() throws Exception {
        if (resolved) return;
        ClassLoader app = SponsoredPosts.class.getClassLoader();
        Class<?> component = Class.forName("X.0hd", false, app);
        Class<?> container = Class.forName("X.0hg", false, app);
        id = declared(component, "A1c");
        group = declared(component, "A0w");
        height = declared(component, "A0j");
        hidden = declared(component, "A2e");
        parent = declared(component, "A19");
        tappable = declared(component, "A2Z");
        tappableFlag = declared(component, "A2m");
        references = declared(container, "A0M");
        children = Class.forName("X.0hc", false, app).getMethod("ADt");
        List<Field> found = new ArrayList<>();
        for (Field f : component.getDeclaredFields()) {
            if (f.getType() != String.class || Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
            } catch (Throwable ignored) {
            }
            found.add(f);
        }
        strings = found.toArray(new Field[0]);
        resolved = true;
    }

    private static Field declared(Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
}
