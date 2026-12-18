package app.laftel.extension.settings;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.laftel.extension.bundle.RuntimeBundle;

/**
 * Bottom tab order (Tab order patch).
 *
 * The patch registers one runtime bundle edit in group {@link #GROUP}: the five
 * {@code DefineOwnInDenseArray} instructions that build the tab navigator's children. Its params
 * name the position of each tab's index byte inside the edit ({@code home:3,loop:46,...}).
 * At start-up {@link #apply} writes the saved order into those bytes.
 */
public final class TabOrder {

    /** Runtime bundle group and settings key of the Tab order patch. */
    public static final String GROUP = "tab_order";

    private static final String PREF_ORDER = "tab_order.order";

    /** Tab keys in the app's original order. "loop" is the Loop / library tab slot. */
    public static final List<String> ORIGINAL = Collections.unmodifiableList(
            Arrays.asList("home", "loop", "store", "tagsearch", "my"));

    /**
     * Default custom order ("이전 버전 순서"): Home, Tag search, Store, Library/Loop, MY. This is the
     * tab order from before Laftel added Store (홈, 태그검색, 보관함, MY), with Store in the middle.
     */
    public static final List<String> DEFAULT = Collections.unmodifiableList(
            Arrays.asList("home", "tagsearch", "store", "loop", "my"));

    /** Order the running JS bundle uses; set when a patched bundle with the edit is prepared. */
    private static volatile List<String> activeOrder = ORIGINAL;

    private TabOrder() {
    }

    /** Saved order, or {@link #DEFAULT} if none or invalid. */
    public static List<String> get() {
        SharedPreferences prefs = PatchSettings.prefs();
        String raw = prefs == null ? null : prefs.getString(PREF_ORDER, null);
        List<String> parsed = parse(raw);
        return parsed != null ? parsed : DEFAULT;
    }

    static void set(List<String> order) {
        if (parse(format(order)) == null) throw new IllegalArgumentException("Bad tab order " + order);
        SharedPreferences prefs = PatchSettings.prefs();
        // commit, not apply: the user may restart the process right after this.
        if (prefs != null) prefs.edit().putString(PREF_ORDER, format(order)).commit();
    }

    /** True if the saved order differs from the app's own order, so the edit is needed. */
    public static boolean isCustom() {
        return !get().equals(ORIGINAL);
    }

    public static List<String> getActiveOrder() {
        return activeOrder;
    }

    /** Settings variant for the runtime bundle cache key. */
    public static String variantKey() {
        return format(get());
    }

    /**
     * Returns {@code edit} with {@code variant} (an order from {@link #variantKey}) written into its
     * index bytes. Called by RuntimeBundle for every enabled edit of {@link #GROUP}.
     */
    public static RuntimeBundle.Edit apply(RuntimeBundle.Edit edit, String variant) {
        List<String> order = parse(variant);
        if (order == null) throw new IllegalArgumentException("Bad tab order " + variant);
        if (edit.params == null) throw new IllegalArgumentException("Tab order edit without params");
        Map<String, Integer> slots = new LinkedHashMap<>();
        for (String part : edit.params.split(",")) {
            String[] kv = part.split(":");
            if (kv.length != 2) throw new IllegalArgumentException("Bad tab order params " + edit.params);
            slots.put(kv[0], Integer.parseInt(kv[1]));
        }
        if (!slots.keySet().containsAll(ORIGINAL) || slots.size() != ORIGINAL.size()) {
            throw new IllegalArgumentException("Tab order params do not name every tab: " + edit.params);
        }
        byte[] replacement = edit.replacement.clone();
        for (int index = 0; index < order.size(); index++) {
            int slot = slots.get(order.get(index));
            if (slot < 0 || slot >= replacement.length) {
                throw new IllegalArgumentException("Tab order slot out of range: " + slot);
            }
            replacement[slot] = (byte) index;
        }
        return edit.withReplacement(replacement);
    }

    /** Called by RuntimeBundle once a patched bundle with the saved order is going to load. */
    public static void markActive(String variant) {
        List<String> order = parse(variant);
        if (order != null) activeOrder = order;
    }

    static String format(List<String> order) {
        StringBuilder sb = new StringBuilder();
        for (String key : order) {
            if (sb.length() > 0) sb.append(',');
            sb.append(key);
        }
        return sb.toString();
    }

    /** Parses "home,loop,..."; null unless it is a permutation of {@link #ORIGINAL}. */
    static List<String> parse(String raw) {
        if (raw == null) return null;
        List<String> order = Arrays.asList(raw.split(","));
        if (order.size() != ORIGINAL.size() || !order.containsAll(ORIGINAL)) return null;
        return Collections.unmodifiableList(new ArrayList<>(order));
    }
}
