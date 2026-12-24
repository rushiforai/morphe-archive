package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.util.Base64;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Auto Snap Streak target store. UiChatList.bind feeds every visible chat row's FeedEntry here,
 * which exposes the conversation UUID, display name and StreakMetadata (count / expiry / frozen).
 * Targets and the multi-select set persist in prefs; targetsForRun() resolves either everyone with
 * a streak, the checked people (with or without streaks), or both.
 */
public final class AutoStreak {
    public static final String MODE_STREAKS = "streaks";
    public static final String MODE_SELECTED = "selected";
    public static final String MODE_BOTH = "both";
    public static final String KIND_SNAP = "snap";
    public static final String KIND_CHAT = "chat";

    public static final class Target {
        public String conv;
        public String title;
        public int streakCount;
        public long streakExpiration;
        public boolean streakFrozen;
        public boolean isGroup;
        public long lastSeen;
        public boolean selected;
    }

    private static final Map<String, Target> targets = new LinkedHashMap<>();
    private static boolean loaded;
    private static volatile String pendingLongPressConv;
    private static volatile String pendingLongPressTitle;
    private static volatile long pendingLongPressAt;
    private static final Pattern TITLE_PATTERN = Pattern.compile("feedDisplayName[:=]\\s*([^,\\n]+)");
    private static final Pattern STREAK_LEN_PATTERN = Pattern.compile("streakLength=(\\d+)");
    private static final Pattern STREAK_EXP_PATTERN = Pattern.compile("streakExpiration=(\\d+)");

    private AutoStreak() {}

    private static synchronized void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        targets.clear();
        try {
            String raw = Prefs.getString(Prefs.AUTO_STREAK_TARGETS, "");
            if (raw == null) return;
            for (String line : raw.split("\\n")) {
                String s = line.trim();
                if (s.isEmpty()) continue;
                String[] p = s.split("\\|", -1);
                if (p.length < 6) continue;
                Target t = new Target();
                t.conv = p[0];
                try {
                    t.title = new String(Base64.decode(p[1], Base64.NO_WRAP | Base64.URL_SAFE), StandardCharsets.UTF_8);
                } catch (Throwable ignored) {
                    t.title = p[1];
                }
                try { t.streakCount = Integer.parseInt(p[2]); } catch (Throwable ignored) {}
                try { t.streakExpiration = Long.parseLong(p[3]); } catch (Throwable ignored) {}
                t.streakFrozen = "1".equals(p[4]);
                try { t.lastSeen = Long.parseLong(p[5]); } catch (Throwable ignored) {}
                t.isGroup = p.length >= 7 && "1".equals(p[6]);
                if (t.conv == null || t.conv.isEmpty() || t.title == null || t.title.isEmpty()) continue;
                targets.put(t.conv, t);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String serializeTargets() {
        StringBuilder sb = new StringBuilder();
        for (Target t : targets.values()) {
            if (t == null || t.conv == null || t.title == null) continue;
            String b64 = Base64.encodeToString(t.title.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP | Base64.URL_SAFE);
            if (sb.length() > 0) sb.append('\n');
            sb.append(t.conv).append('|').append(b64).append('|').append(t.streakCount).append('|')
                    .append(t.streakExpiration).append('|').append(t.streakFrozen ? '1' : '0').append('|')
                    .append(t.lastSeen).append('|').append(t.isGroup ? '1' : '0');
        }
        return sb.toString();
    }

    private static synchronized void save() {
        try {
            Prefs.setString(Prefs.AUTO_STREAK_TARGETS, serializeTargets());
        } catch (Throwable ignored) {
        }
    }

    /** CC03: forget the learned recipient pool so Refresh can re-learn known chats. */
    public static synchronized void clearTargets() {
        ensureLoaded();
        targets.clear();
        save();
    }

    /** CC03: snapshot/restore the learned target pool around a Refresh review. */
    public static synchronized String exportTargetsRaw() {
        ensureLoaded();
        return serializeTargets();
    }

    public static synchronized void restoreTargetsRaw(String raw) {
        targets.clear();
        loaded = false;
        try {
            Prefs.setString(Prefs.AUTO_STREAK_TARGETS, raw == null ? "" : raw);
        } catch (Throwable ignored) {
        }
        ensureLoaded();
    }

    /** Called on every chat-row bind; stores title, UUID and streak info when available. */
    public static void record(Object feedRow) {
        if (feedRow == null) return;
        try {
            String raw = String.valueOf(feedRow);
            Object feed = findConversationFeed(feedRow);
            if (feed == null) return;
            Object uuid = invokeNoArg(feed, "getConversationId");
            String conv = uuidHex(uuid);
            if (conv == null || conv.isEmpty()) return;
            String title = null;
            Matcher tm = TITLE_PATTERN.matcher(raw);
            if (tm.find()) title = tm.group(1).trim();
            if (title == null || title.isEmpty()) {
                Object ct = invokeNoArg(feed, "getConversationTitle");
                if (ct instanceof String) title = ((String) ct).trim();
            }
            if (title == null || title.isEmpty()) title = MessageVault.titleForConversationHex(conv);
            if (title == null || title.isEmpty()) return;
            if (title.length() > 100) title = title.substring(0, 100);

            int count = 0;
            long exp = 0L;
            boolean frozen = false;
            Object streak = invokeNoArg(feed, "getStreakMetadata");
            if (streak != null) {
                count = intCall(streak, "getCount", 0);
                exp = longCall(streak, "getExpirationTimestampMs", 0L);
                frozen = boolCall(streak, "getIsFrozen", false);
            }
            if (count <= 0) {
                Matcher lm = STREAK_LEN_PATTERN.matcher(raw);
                if (lm.find()) {
                    try { count = Integer.parseInt(lm.group(1)); } catch (Throwable ignored) {}
                }
                Matcher em = STREAK_EXP_PATTERN.matcher(raw);
                if (em.find()) {
                    try { exp = Long.parseLong(em.group(1)); } catch (Throwable ignored) {}
                }
            }

            boolean group = false;
            try {
                Object ct = invokeNoArg(feed, "getConversationType");
                if (ct != null && String.valueOf(ct).toUpperCase(Locale.US).contains("GROUP")) group = true;
                else if (raw.toUpperCase(Locale.US).contains("USERCREATEDGROUP")) group = true;
            } catch (Throwable ignored) {
            }

            synchronized (AutoStreak.class) {
                ensureLoaded();
                Target old = targets.get(conv);
                boolean changed = old == null || !title.equals(old.title) || count != old.streakCount
                        || exp != old.streakExpiration || frozen != old.streakFrozen || group != old.isGroup;
                if (old == null) {
                    old = new Target();
                    old.conv = conv;
                    targets.put(conv, old);
                }
                old.title = title;
                old.streakCount = Math.max(0, count);
                old.streakExpiration = exp;
                old.streakFrozen = frozen;
                old.isGroup = group;
                old.lastSeen = System.currentTimeMillis();
                if (changed) save();
            }
        } catch (Throwable ignored) {
        }
    }

    private static Object findConversationFeed(Object feedRow) {
        Object cur = feedRow;
        for (int depth = 0; depth < 4 && cur != null; depth++) {
            if (hasMethod(cur, "getConversationId")) return cur;
            Object next = field(cur, "a");
            if (next == null || next == cur) break;
            cur = next;
        }
        return null;
    }

    private static boolean hasMethod(Object o, String name) {
        if (o == null) return false;
        try {
            o.getClass().getMethod(name);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object field(Object owner, String name) {
        if (owner == null) return null;
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(owner);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static Object invokeNoArg(Object owner, String name) {
        if (owner == null) return null;
        try {
            Method m = owner.getClass().getMethod(name);
            m.setAccessible(true);
            return m.invoke(owner);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int intCall(Object owner, String name, int def) {
        Object v = invokeNoArg(owner, name);
        if (v instanceof Number) return ((Number) v).intValue();
        return def;
    }

    private static long longCall(Object owner, String name, long def) {
        Object v = invokeNoArg(owner, name);
        if (v instanceof Number) return ((Number) v).longValue();
        return def;
    }

    private static boolean boolCall(Object owner, String name, boolean def) {
        Object v = invokeNoArg(owner, name);
        if (v instanceof Boolean) return (Boolean) v;
        return def;
    }

    private static String uuidHex(Object uuid) {
        if (uuid == null) return null;
        try {
            Object id = invokeNoArg(uuid, "getId");
            byte[] b = null;
            if (id instanceof byte[]) b = (byte[]) id;
            if (b == null) {
                Object f = field(uuid, "mId");
                if (f instanceof byte[]) b = (byte[]) f;
            }
            if (b == null || b.length == 0) return null;
            StringBuilder sb = new StringBuilder(b.length * 2);
            for (byte x : b) sb.append(String.format(Locale.US, "%02x", x & 0xff));
            return sb.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Re-reads all known chat titles from MessageVault and adds any missing picker rows. */
    /** Record the feed row targeted by the latest long-press so the native chat-row menu can pre-select it. */
    public static void setPendingLongPress(String conv, String title) {
        pendingLongPressConv = conv;
        pendingLongPressTitle = title;
        pendingLongPressAt = System.currentTimeMillis();
    }

    public static String pendingLongPressConv() {
        return pendingLongPressConv;
    }

    public static String pendingLongPressTitle() {
        return pendingLongPressTitle;
    }

    public static long pendingLongPressAt() {
        return pendingLongPressAt;
    }

    public static void clearPendingLongPress() {
        pendingLongPressConv = null;
        pendingLongPressTitle = null;
        pendingLongPressAt = 0L;
    }

    public static int refreshFromKnown(Context context) {
        int added = 0;
        try {
            synchronized (AutoStreak.class) {
                ensureLoaded();
                for (String title : MessageVault.knownTitles()) {
                    if (title == null || title.trim().isEmpty()) continue;
                    String conv = MessageVault.findConversationHex(title.trim());
                    if (conv == null || targets.containsKey(conv)) continue;
                    Target t = new Target();
                    t.conv = conv;
                    t.title = title.trim();
                    t.lastSeen = System.currentTimeMillis();
                    t.isGroup = MessageVault.isGroupConversation(conv);
                    targets.put(conv, t);
                    added++;
                }
                if (added > 0) save();
            }
        } catch (Throwable ignored) {
        }
        return added;
    }

    public static String convFor(Object feedRow) {
        try {
            Object feed = findConversationFeed(feedRow);
            if (feed != null) {
                String h = uuidHex(invokeNoArg(feed, "getConversationId"));
                if (h != null) return h;
            }
            if (feedRow != null) {
                Object iv = field(feedRow, "i");
                if (iv instanceof String) {
                    String h = normalizeHex((String) iv);
                    if (h != null) return h;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static String normalizeHex(String raw) {
        if (raw == null) return null;
        String s = raw.replace("-", "").replace(" ", "").trim().toLowerCase(Locale.US);
        if (s.startsWith("uuid{")) s = s.substring(5);
        if (s.endsWith("}")) s = s.substring(0, s.length() - 1);
        if (s.length() != 32) return null;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f'))) return null;
        }
        return s;
    }

    public static synchronized String titleFor(String conv) {
        ensureLoaded();
        String n = normalizeHex(conv);
        if (n == null) return null;
        Target t = targets.get(n);
        return t == null ? null : t.title;
    }

    public static synchronized void ensureTarget(String conv, String title) {
        String n = normalizeHex(conv);
        if (n == null) return;
        ensureLoaded();
        Target t = targets.get(n);
        if (t == null) {
            t = new Target();
            t.conv = n;
            t.title = title == null || title.trim().isEmpty() ? MessageVault.shortId(n) : title.trim();
            targets.put(n, t);
            save();
        } else if ((t.title == null || t.title.isEmpty()) && title != null && !title.trim().isEmpty()) {
            t.title = title.trim();
            save();
        }
    }

    public static synchronized List<Target> allTargets() {
        ensureLoaded();
        Set<String> sel = selectedSetLocked();
        List<Target> out = new ArrayList<>();
        for (Target t : targets.values()) {
            Target c = copy(t);
            c.selected = sel.contains(c.conv);
            out.add(c);
        }
        Collections.sort(out, new Comparator<Target>() {
            @Override
            public int compare(Target a, Target b) {
                int ca = a.streakCount > 0 ? 0 : 1;
                int cb = b.streakCount > 0 ? 0 : 1;
                if (ca != cb) return ca - cb;
                return String.valueOf(a.title).compareToIgnoreCase(String.valueOf(b.title));
            }
        });
        return out;
    }

    private static Target copy(Target t) {
        Target c = new Target();
        c.conv = t.conv;
        c.title = t.title;
        c.streakCount = t.streakCount;
        c.streakExpiration = t.streakExpiration;
        c.streakFrozen = t.streakFrozen;
        c.isGroup = t.isGroup;
        c.lastSeen = t.lastSeen;
        return c;
    }

    public static synchronized List<Target> targetsForRun() {
        ensureLoaded();
        String mode = mode();
        Set<String> sel = selectedSetLocked();
        List<Target> out = new ArrayList<>();
        for (Target t : targets.values()) {
            boolean hasStreak = t.streakCount > 0;
            boolean isSelected = sel.contains(t.conv);
            boolean take = MODE_STREAKS.equals(mode) ? hasStreak
                    : (MODE_SELECTED.equals(mode) ? isSelected : (hasStreak || isSelected));
            if (take) {
                Target c = copy(t);
                c.selected = isSelected;
                out.add(c);
            }
        }
        Collections.sort(out, new Comparator<Target>() {
            @Override
            public int compare(Target a, Target b) {
                return String.valueOf(a.title).compareToIgnoreCase(String.valueOf(b.title));
            }
        });
        return out;
    }

    public static String mode() {
        String m = Prefs.getString(Prefs.AUTO_STREAK_MODE, MODE_STREAKS);
        if (MODE_SELECTED.equals(m) || MODE_BOTH.equals(m)) return m;
        return MODE_STREAKS;
    }

    public static void setMode(String m) {
        Prefs.setString(Prefs.AUTO_STREAK_MODE, MODE_SELECTED.equals(m) || MODE_BOTH.equals(m) ? m : MODE_STREAKS);
    }

    public static String modeLabel() {
        String m = mode();
        if (MODE_SELECTED.equals(m)) return "Selected people";
        if (MODE_BOTH.equals(m)) return "Streaks + selected";
        return "People with streaks";
    }

    public static String kind() {
        return KIND_CHAT.equalsIgnoreCase(Prefs.getString(Prefs.AUTO_STREAK_KIND, KIND_SNAP)) ? KIND_CHAT : KIND_SNAP;
    }

    public static void setKind(String k) {
        Prefs.setString(Prefs.AUTO_STREAK_KIND, KIND_CHAT.equalsIgnoreCase(k) ? KIND_CHAT : KIND_SNAP);
    }

    public static boolean isEnabled() {
        return Prefs.getBool(Prefs.AUTO_STREAK_ENABLED, false);
    }

    public static synchronized Set<String> selectedSet() {
        ensureLoaded();
        return selectedSetLocked();
    }

    private static Set<String> selectedSetLocked() {
        Set<String> out = new LinkedHashSet<>();
        try {
            String raw = Prefs.getString(Prefs.AUTO_STREAK_SELECTED, "");
            if (raw != null) {
                for (String p : raw.split("[,\\s]+")) {
                    String s = p.trim();
                    if (!s.isEmpty()) out.add(s);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void saveSelected(Set<String> sel) {
        StringBuilder sb = new StringBuilder();
        for (String s : sel) {
            if (sb.length() > 0) sb.append(',');
            sb.append(s);
        }
        Prefs.setString(Prefs.AUTO_STREAK_SELECTED, sb.toString());
    }

    public static synchronized void toggleSelected(String conv) {
        if (conv == null) return;
        ensureLoaded();
        Set<String> sel = selectedSetLocked();
        if (!sel.remove(conv)) sel.add(conv);
        saveSelected(sel);
    }

    public static synchronized void selectOnly(String conv) {
        ensureLoaded();
        Set<String> sel = new LinkedHashSet<>();
        if (conv != null) sel.add(conv);
        saveSelected(sel);
    }

    public static synchronized void selectAll() {
        ensureLoaded();
        Set<String> sel = new LinkedHashSet<>();
        for (Target t : targets.values()) sel.add(t.conv);
        saveSelected(sel);
    }

    public static synchronized void clearSelected() {
        ensureLoaded();
        saveSelected(new LinkedHashSet<String>());
    }

    public static synchronized int streakCount() {
        ensureLoaded();
        int n = 0;
        for (Target t : targets.values()) if (t.streakCount > 0) n++;
        return n;
    }

    public static synchronized String summary() {
        ensureLoaded();
        return targets.size() + " known chat(s), " + streakCount() + " with a streak, "
                + selectedSetLocked().size() + " selected · mode: " + modeLabel();
    }
}
