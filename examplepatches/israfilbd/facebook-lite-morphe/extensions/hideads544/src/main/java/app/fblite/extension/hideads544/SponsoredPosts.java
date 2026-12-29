package app.fblite.extension.hideads544;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Hides sponsored posts in the news feed of Facebook Lite 544.0.0.11.106.
 *
 * The feed is the container with component id 30001. A post is a run of its children that share a group
 * id. When a child carries a "Sponsored" label, every child of its group is marked hidden and gets height 0.
 * Children are never removed, because the server updates the feed by child index.
 *
 * The rule reads the label text, so it works for the languages in {@link #LABELS}.
 *
 * Names in 544.0.0.11.106: component base X.0hc with id A1e, group A0x, height A0k, hidden A2g, parent A1A;
 * list container X.0hl with children in A0S or A04; text component X.0i6 with its text in AJh().
 */
public final class SponsoredPosts {
    private static final int FEED_CONTAINER_ID = 30001;
    /** Children at least this tall (px) are Reels, which this class does not handle. */
    private static final int REELS_HEIGHT = 1800;
    /** A post is a few rows. A larger "group" is not one post, so only the labelled child is hidden. */
    private static final int MAX_GROUP = 12;

    /** "Ad" is matched separately, with its capital, so that the word "ad" in a text does not count. */
    private static final Set<String> LABELS = new HashSet<>(Arrays.asList(
            "sponsored", "promoted", "advertisement", "được tài trợ", "quảng cáo", "স্পনসর্ড", "বিজ্ঞাপন",
            "प्रायोजित", "سپانسرڈ", "ممول", "إعلان ممول", "patrocinado", "patrocinada", "publicidad", "gesponsert",
            "sponsorisé", "sponsorizzato", "disponsori", "bersponsor", "реклама", "ได้รับการสนับสนุน", "赞助", "贊助",
            "広告", "スポンサー", "광고", "sponsorlu", "sponsrad", "gesponsord", "sponsoroitu"));

    /** The app's style markup: a backslash and one character. */
    private static final Pattern MARKUP = Pattern.compile("\\\\[\\s\\S]");
    private static final Pattern CONTROL = Pattern.compile("[\\x00-\\x1f]");
    /** Icon glyphs (private use area) and invisible characters around a label. */
    private static final Pattern GLYPHS = Pattern.compile("[\\uE000-\\uF8FF\\u200B-\\u200F\\u00A0]");
    private static final Pattern SEPARATOR = Pattern.compile("[·•∙⋅]");

    private static boolean resolved;
    private static boolean disabled;
    private static Class<?> listClass, textClass;
    private static Method text;
    private static Field id, group, height, hidden, parent, pendingChildren, childList;
    private static String lastSummary = "";

    private SponsoredPosts() {
    }

    /** Called after the app decoded the props of a container. */
    public static void afterDecode(Object component) {
        if (component == null || disabled) return;
        try {
            if (!resolved) resolve();
            if ((Short) id.get(component) == FEED_CONTAINER_ID) {
                hide(component);
                return;
            }
            Object p = parent.get(component);
            if (p != null && (Short) id.get(p) == FEED_CONTAINER_ID) hide(p);
        } catch (Throwable t) {
            disabled = true;
            Log.e(OriginalClass.TAG, "Hiding sponsored posts failed, turning it off", t);
            AdLog.log("ads544", "Hiding sponsored posts failed, turning it off", t);
        }
    }

    private static void hide(Object feed) throws Exception {
        Object[] posts = children(feed);
        int[] groups = new int[posts.length];
        boolean[] labelled = new boolean[posts.length];
        Map<Integer, Integer> sizes = new HashMap<>();
        Set<Integer> sponsored = new HashSet<>();

        for (int i = 0; i < posts.length; i++) {
            groups[i] = group.getInt(posts[i]);
            Integer size = sizes.get(groups[i]);
            sizes.put(groups[i], size == null ? 1 : size + 1);
            labelled[i] = height.getInt(posts[i]) < REELS_HEIGHT && hasLabel(posts[i], 0, new int[] {0});
        }
        for (int i = 0; i < posts.length; i++) {
            if (labelled[i] && groups[i] != 0 && sizes.get(groups[i]) <= MAX_GROUP) sponsored.add(groups[i]);
        }
        if (AdLog.enabled()) summarize(posts, groups, labelled, sponsored);

        for (int i = 0; i < posts.length; i++) {
            if (labelled[i] || (groups[i] != 0 && sponsored.contains(groups[i]))) {
                hidden.setBoolean(posts[i], true);
                height.setInt(posts[i], 0);
            }
        }
    }

    /** True when the tree under this node carries a sponsored label. */
    static boolean hasLabel(Object node) throws Exception {
        if (!resolved) resolve();
        return hasLabel(node, 0, new int[] {0});
    }

    /** The texts of the tree, for the debug log. */
    static String describe(Object node) throws Exception {
        if (!resolved) resolve();
        StringBuilder out = new StringBuilder();
        texts(node, 0, out, 600);
        return out.toString();
    }

    private static boolean hasLabel(Object node, int depth, int[] visited) throws Exception {
        if (node == null || depth > 40 || ++visited[0] > 600) return false;
        if (isLabel(textOf(node))) return true;
        for (Object child : children(node)) {
            if (hasLabel(child, depth + 1, visited)) return true;
        }
        return false;
    }

    /** True for "Sponsored" or "Ad", alone or followed by a dot and more ("Sponsored · Paid for by ..."). */
    static boolean isLabel(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > 200) return false;
        String t = clean(raw);
        String head = SEPARATOR.split(t + " ", 2)[0].trim();
        return head.equals("Ad") || LABELS.contains(head.toLowerCase(Locale.ROOT));
    }

    private static String clean(String raw) {
        String t = CONTROL.matcher(MARKUP.matcher(raw).replaceAll("")).replaceAll("");
        return GLYPHS.matcher(t).replaceAll(" ").trim();
    }

    private static String textOf(Object node) throws Exception {
        if (!textClass.isInstance(node)) return null;
        Object value = text.invoke(node);
        return value == null ? null : value.toString();
    }

    /**
     * A copy of the node's children, read from the fields so that nothing in the app changes. The list is
     * read by index, because the app changes its lists while it runs.
     */
    static Object[] children(Object node) throws Exception {
        if (!listClass.isInstance(node)) return new Object[0];
        Object value = pendingChildren.get(node);
        if (!(value instanceof List)) value = childList.get(node);
        if (!(value instanceof List)) return new Object[0];
        List<?> list = (List<?>) value;
        List<Object> out = new ArrayList<>();
        int n = list.size();
        for (int i = 0; i < n; i++) {
            Object child = list.get(i);
            if (child != null) out.add(child);
        }
        return out.toArray();
    }

    /** Debug log (Morphe settings, Debug logging): what the feed holds and what is hidden. */
    private static void summarize(Object[] posts, int[] groups, boolean[] labelled, Set<Integer> sponsored) {
        try {
            StringBuilder sb = new StringBuilder("FEED children=").append(posts.length).append(" sponsoredGroups=").append(sponsored);
            for (int i = 0; i < posts.length && i < 60; i++) {
                StringBuilder texts = new StringBuilder();
                texts(posts[i], 0, texts, 100);
                sb.append("\n    [").append(i).append("] ").append(posts[i].getClass().getName())
                        .append(" group=").append(groups[i]).append(" h=").append(height.getInt(posts[i]))
                        .append(labelled[i] ? " LABEL" : "").append(" | ").append(AdLog.cut(texts.toString(), 100));
            }
            String line = sb.toString();
            if (line.equals(lastSummary)) return;
            lastSummary = line;
            AdLog.log("ads544", line);
        } catch (Throwable ignored) {
        }
    }

    private static void texts(Object node, int depth, StringBuilder out, int max) throws Exception {
        if (node == null || depth > 40 || out.length() > max) return;
        String value = textOf(node);
        if (value != null) {
            String t = clean(value);
            if (!t.isEmpty()) out.append(t.replace('\n', ' ')).append(" / ");
        }
        for (Object child : children(node)) texts(child, depth + 1, out, max);
    }

    private static synchronized void resolve() throws Exception {
        ClassLoader app = SponsoredPosts.class.getClassLoader();
        Class<?> component = Class.forName("X.0hc", false, app);
        id = declared(component, "A1e");
        group = declared(component, "A0x");
        height = declared(component, "A0k");
        hidden = declared(component, "A2g");
        parent = declared(component, "A1A");
        listClass = Class.forName("X.0hl", false, app);
        childList = declared(listClass, "A04");
        pendingChildren = declared(Class.forName("X.0hf", false, app), "A0S");
        textClass = Class.forName("X.0i6", false, app);
        text = textClass.getMethod("AJh");
        resolved = true;
    }

    private static Field declared(Class<?> owner, String name) throws Exception {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
}
