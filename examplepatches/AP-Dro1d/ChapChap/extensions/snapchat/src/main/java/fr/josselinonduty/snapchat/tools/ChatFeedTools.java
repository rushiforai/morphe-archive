package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;
import fr.josselinonduty.snapchat.ui.NativeUi;

/**
 * BC39 private favourite conversations + CC07 per-chat display profiles.
 * Both stores are local, separate from the 409 registry and independent of native pins/global prefs.
 */
public final class ChatFeedTools {
    private ChatFeedTools() {}

    public static final class ChatEntry {
        public String conv = "";
        public String title = "";
        public boolean group;
        public String key = "";
    }

    public static final class Profile {
        public Boolean note;
        public Boolean thumb;
        public String density = "";
    }

    private interface IndexSink { void accept(int index); }

    private static String key(String conv, String title) {
        String n = AutoStreak.normalizeHex(conv);
        if (n != null) return "c:" + n;
        if (title != null && !title.trim().isEmpty()) return "t:" + title.trim().toLowerCase(Locale.US);
        return "";
    }

    // ------------------------------------------------------------------ BC39 favourites

    public static synchronized Set<String> favourites() {
        Set<String> out = new LinkedHashSet<>();
        try {
            String raw = Prefs.getString(Prefs.BC_FAV_CONVERSATIONS, "[]");
            if (raw == null || raw.trim().isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                String k = arr.optString(i, "");
                if (k != null && !k.isEmpty()) out.add(k);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static synchronized void saveFavourites(Set<String> set) {
        try {
            JSONArray arr = new JSONArray();
            for (String k : set) if (k != null && !k.isEmpty()) arr.put(k);
            Prefs.setString(Prefs.BC_FAV_CONVERSATIONS, arr.toString());
        } catch (Throwable ignored) {
        }
    }

    public static synchronized boolean isFavourite(String conv, String title) {
        Set<String> set = favourites();
        String ck = key(conv, null);
        if (!ck.isEmpty() && set.contains(ck)) return true;
        String tk = key(null, title);
        return !tk.isEmpty() && set.contains(tk);
    }

    public static synchronized boolean toggleFavourite(String conv, String title) {
        String primary = key(conv, title);
        if (primary.isEmpty()) return false;
        Set<String> set = favourites();
        boolean next = !isFavourite(conv, title);
        set.remove(key(conv, null));
        set.remove(key(null, title));
        if (next) set.add(primary);
        saveFavourites(set);
        return next;
    }

    public static synchronized boolean setFavourite(String conv, String title, boolean favourite) {
        String primary = key(conv, title);
        if (primary.isEmpty()) return false;
        Set<String> set = favourites();
        set.remove(key(conv, null));
        set.remove(key(null, title));
        if (favourite) set.add(primary);
        saveFavourites(set);
        return favourite == isFavourite(conv, title);
    }

    public static boolean hiddenByFavouriteFilter(String conv, String title) {
        if (!Prefs.getBool(Prefs.BC_FAV_ONLY_FEED, false)) return false;
        return !isFavourite(conv, title);
    }

    /** Newest list of known conversations from learned AutoStreak targets plus MessageVault titles. */
    public static List<ChatEntry> knownChats() {
        Map<String, ChatEntry> map = new LinkedHashMap<>();
        try {
            for (AutoStreak.Target t : AutoStreak.allTargets()) {
                if (t == null || t.conv == null || t.title == null) continue;
                ChatEntry e = new ChatEntry();
                e.conv = t.conv;
                e.title = t.title;
                e.group = t.isGroup;
                e.key = key(t.conv, t.title);
                if (!e.key.isEmpty()) map.put(e.key, e);
            }
        } catch (Throwable ignored) {
        }
        try {
            for (String title : MessageVault.knownTitles()) {
                if (title == null || title.trim().isEmpty()) continue;
                String conv = MessageVault.findConversationHex(title.trim());
                String k = key(conv, title);
                if (k.isEmpty() || map.containsKey(k)) continue;
                ChatEntry e = new ChatEntry();
                e.conv = conv == null ? "" : conv;
                e.title = title.trim();
                e.key = k;
                map.put(k, e);
            }
        } catch (Throwable ignored) {
        }
        List<ChatEntry> out = new ArrayList<>(map.values());
        Collections.sort(out, new Comparator<ChatEntry>() {
            @Override public int compare(ChatEntry a, ChatEntry b) {
                return String.valueOf(a.title).compareToIgnoreCase(String.valueOf(b.title));
            }
        });
        return out;
    }

    // ------------------------------------------------------------------ CC07 profiles

    private static JSONObject profilesRoot() {
        try {
            String raw = Prefs.getString(Prefs.BC_CHAT_PROFILES, "{}");
            return raw == null || raw.trim().isEmpty() ? new JSONObject() : new JSONObject(raw);
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    public static synchronized Profile profileFor(String conv, String title) {
        Profile p = new Profile();
        String k = key(conv, title);
        if (k.isEmpty()) return p;
        try {
            JSONObject obj = profilesRoot().optJSONObject(k);
            if (obj == null) return p;
            if (obj.has("note") && !obj.isNull("note")) p.note = obj.optBoolean("note");
            if (obj.has("thumb") && !obj.isNull("thumb")) p.thumb = obj.optBoolean("thumb");
            String d = obj.optString("density", "");
            if ("compact".equals(d) || "comfortable".equals(d)) p.density = d;
        } catch (Throwable ignored) {
        }
        return p;
    }

    private static synchronized void saveProfile(String k, Profile p) {
        if (k == null || k.isEmpty()) return;
        try {
            JSONObject root = profilesRoot();
            if (p == null || (p.note == null && p.thumb == null && (p.density == null || p.density.isEmpty()))) {
                root.remove(k);
            } else {
                JSONObject obj = new JSONObject();
                if (p.note != null) obj.put("note", p.note.booleanValue());
                if (p.thumb != null) obj.put("thumb", p.thumb.booleanValue());
                if (p.density != null && !p.density.isEmpty()) obj.put("density", p.density);
                root.put(k, obj);
            }
            Prefs.setString(Prefs.BC_CHAT_PROFILES, root.toString());
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void setNote(String conv, String title, Boolean value) {
        String k = key(conv, title);
        Profile p = profileFor(conv, title);
        p.note = value;
        saveProfile(k, p);
    }

    public static synchronized void setThumb(String conv, String title, Boolean value) {
        String k = key(conv, title);
        Profile p = profileFor(conv, title);
        p.thumb = value;
        saveProfile(k, p);
    }

    public static synchronized void setDensity(String conv, String title, String density) {
        String k = key(conv, title);
        Profile p = profileFor(conv, title);
        p.density = ("compact".equals(density) || "comfortable".equals(density)) ? density : "";
        saveProfile(k, p);
    }

    public static synchronized void clearProfile(String conv, String title) {
        saveProfile(key(conv, title), null);
    }

    public static boolean noteEnabled(String conv, String title, boolean globalDefault) {
        Profile p = profileFor(conv, title);
        return p.note != null ? p.note.booleanValue() : globalDefault;
    }

    public static boolean thumbEnabled(String conv, String title, boolean globalDefault) {
        Profile p = profileFor(conv, title);
        return p.thumb != null ? p.thumb.booleanValue() : globalDefault;
    }

    public static float densityScale(String conv, String title) {
        Profile p = profileFor(conv, title);
        if ("compact".equals(p.density)) return 0.90f;
        if ("comfortable".equals(p.density)) return 1.08f;
        return 1.0f;
    }

    public static String profileSummary(Profile p) {
        if (p == null || (p.note == null && p.thumb == null && (p.density == null || p.density.isEmpty()))) {
            return "Default \u00b7 notes, thumbnail and density follow global prefs";
        }
        String note = p.note == null ? "default" : (p.note ? "show" : "hide");
        String thumb = p.thumb == null ? "default" : (p.thumb ? "show" : "hide");
        String dens = p.density == null || p.density.isEmpty() ? "default" : p.density;
        return "Notes: " + note + " \u00b7 Thumbnail: " + thumb + " \u00b7 Density: " + dens;
    }

    // ------------------------------------------------------------------ dialogs

    public static void showFavouritesDialog(final Activity a) {
        if (a == null) return;
        LinearLayout box = BC.vertical(a);
        box.setPadding(BC.dp(a, 20f), BC.dp(a, 8f), BC.dp(a, 20f), BC.dp(a, 8f));
        final CheckBox only = new CheckBox(a);
        only.setText(Loc.t("Favourites only in Chat feed"));
        only.setTextColor(BC.text());
        only.setTextSize(13.5f);
        only.setChecked(Prefs.getBool(Prefs.BC_FAV_ONLY_FEED, false));
        only.setOnCheckedChangeListener((v, checked) -> {
            Prefs.setBool(Prefs.BC_FAV_ONLY_FEED, checked);
            Toast.makeText(a, checked ? Loc.t("Chat feed shows only favourites") : Loc.t("Chat feed shows all chats again"), Toast.LENGTH_SHORT).show();
        });
        box.addView(only);
        TextView hint = BC.text(a, "Private local stars, separate from Snapchat pins. Unstarring never changes pin order.", 11.5f, BC.dim());
        hint.setPadding(0, 0, 0, BC.dp(a, 6f));
        box.addView(hint);
        final List<ChatEntry> entries = knownChats();
        ScrollView scroll = new ScrollView(a);
        LinearLayout list = BC.vertical(a);
        if (entries.isEmpty()) {
            list.addView(BC.text(a, "No chats learned yet. Open Snapchat's Chat list once, then reopen this screen.", 12.5f, BC.dim()));
        }
        for (final ChatEntry e : entries) {
            LinearLayout row = BC.horizontal(a);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(BC.dp(a, 10f), BC.dp(a, 8f), BC.dp(a, 10f), BC.dp(a, 8f));
            row.setBackground(BC.pressable(BC.round(BC.card(), BC.dpf(a, 12f), BC.stroke(), BC.dpf(a, 1f)), BC.alpha(0xFFFFFFFF, 0.08f)));
            row.setClickable(true);
            final boolean fav = isFavourite(e.conv, e.title);
            final TextView star = BC.text(a, fav ? "\u2605" : "\u2606", 20f, fav ? BC.accent(a) : BC.dim(), true);
            star.setGravity(Gravity.CENTER);
            row.addView(star, BC.lp(BC.dp(a, 34f), BC.dp(a, 40f)));
            LinearLayout col = BC.vertical(a);
            TextView title = BC.text(a, e.title, 14f, BC.text(), true);
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            col.addView(title);
            col.addView(BC.text(a, (e.group ? "Group" : "Direct") + " \u00b7 " + e.key, 10.5f, BC.dim()));
            row.addView(col, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.setContentDescription((fav ? "Remove favourite " : "Favourite ") + e.title);
            row.setOnClickListener(v -> {
                boolean now = toggleFavourite(e.conv, e.title);
                star.setText(now ? Loc.t("\u2605") : Loc.t("\u2606"));
                star.setTextColor(now ? BC.accent(a) : BC.dim());
                row.setContentDescription((now ? "Remove favourite " : "Favourite ") + e.title);
                Toast.makeText(a, now ? ("Favourited " + e.title) : ("Removed " + e.title + " from favourites"), Toast.LENGTH_SHORT).show();
            });
            list.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(a, 5f)));
        }
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(a, 360f)));
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Favourite conversations"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    public static void showProfilesDialog(final Activity a) {
        if (a == null) return;
        LinearLayout box = BC.vertical(a);
        box.setPadding(BC.dp(a, 20f), BC.dp(a, 8f), BC.dp(a, 20f), BC.dp(a, 8f));
        TextView hint = BC.text(a, "Override note visibility, thumbnail visibility and text density for one chat. Use default removes the override without changing global prefs.", 11.5f, BC.dim());
        hint.setPadding(0, 0, 0, BC.dp(a, 6f));
        box.addView(hint);
        final List<ChatEntry> entries = knownChats();
        ScrollView scroll = new ScrollView(a);
        LinearLayout list = BC.vertical(a);
        if (entries.isEmpty()) {
            list.addView(BC.text(a, "No chats learned yet. Open Snapchat's Chat list once, then reopen this screen.", 12.5f, BC.dim()));
        }
        for (final ChatEntry e : entries) {
            LinearLayout row = BC.vertical(a);
            row.setPadding(BC.dp(a, 12f), BC.dp(a, 9f), BC.dp(a, 12f), BC.dp(a, 9f));
            row.setBackground(BC.pressable(BC.round(BC.card(), BC.dpf(a, 12f), BC.stroke(), BC.dpf(a, 1f)), BC.alpha(0xFFFFFFFF, 0.08f)));
            row.setClickable(true);
            TextView title = BC.text(a, e.title + (e.group ? "  [group]" : ""), 14f, BC.text(), true);
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            row.addView(title);
            final TextView summary = BC.text(a, profileSummary(profileFor(e.conv, e.title)), 11f, BC.dim());
            summary.setPadding(0, BC.dp(a, 3f), 0, 0);
            row.addView(summary);
            row.setOnClickListener(v -> showProfileEditor(a, e, () -> summary.setText(profileSummary(profileFor(e.conv, e.title)))));
            list.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(a, 5f)));
        }
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(a, 360f)));
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Per-chat display profiles"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    private static void showProfileEditor(final Activity a, final ChatEntry e, final Runnable onChanged) {
        LinearLayout box = BC.vertical(a);
        box.setPadding(BC.dp(a, 20f), BC.dp(a, 8f), BC.dp(a, 20f), BC.dp(a, 8f));
        box.addView(BC.text(a, e.title, 16f, BC.text(), true));
        TextView hint = BC.text(a, "Local override for this conversation only. Global preferences stay unchanged.", 11.5f, BC.dim());
        hint.setPadding(0, BC.dp(a, 2f), 0, BC.dp(a, 6f));
        box.addView(hint);
        final Profile p = profileFor(e.conv, e.title);
        final AlertDialog[] holder = new AlertDialog[1];
        addOptionGroup(a, box, "Notes", new String[]{"Default", "Show", "Hide"},
                p.note == null ? 0 : (p.note ? 1 : 2), idx -> {
                    setNote(e.conv, e.title, idx == 0 ? null : Boolean.valueOf(idx == 1));
                    if (onChanged != null) onChanged.run();
                }, holder, a, e, onChanged);
        addOptionGroup(a, box, "Thumbnail", new String[]{"Default", "Show", "Hide"},
                p.thumb == null ? 0 : (p.thumb ? 1 : 2), idx -> {
                    setThumb(e.conv, e.title, idx == 0 ? null : Boolean.valueOf(idx == 1));
                    if (onChanged != null) onChanged.run();
                }, holder, a, e, onChanged);
        String dens = p.density == null || p.density.isEmpty() ? "default" : p.density;
        int densIdx = "compact".equals(dens) ? 1 : ("comfortable".equals(dens) ? 2 : 0);
        addOptionGroup(a, box, "Text density", new String[]{"Default", "Compact", "Comfortable"},
                densIdx, idx -> {
                    setDensity(e.conv, e.title, idx == 0 ? "" : (idx == 1 ? "compact" : "comfortable"));
                    if (onChanged != null) onChanged.run();
                }, holder, a, e, onChanged);
        AlertDialog dialog = new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Display profile"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null)
                .setNeutralButton(Loc.t("Clear override"), (d, w) -> {
                    clearProfile(e.conv, e.title);
                    if (onChanged != null) onChanged.run();
                    Toast.makeText(a, Loc.t("Override cleared; global preferences unchanged"), Toast.LENGTH_SHORT).show();
                })
                .create();
        holder[0] = dialog;
        dialog.show();
    }

    private static void addOptionGroup(final Activity a, LinearLayout box, String label, String[] options, int selectedIdx,
                                       final IndexSink sink, final AlertDialog[] holder, final Activity host,
                                       final ChatEntry entry, final Runnable onChanged) {
        TextView labelView = BC.text(a, label.toUpperCase(Locale.US), 10.5f, BC.dim(), true);
        labelView.setLetterSpacing(0.08f);
        labelView.setPadding(0, BC.dp(a, 10f), 0, BC.dp(a, 4f));
        box.addView(labelView);
        LinearLayout row = BC.horizontal(a);
        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            View chip = NativeUi.button(a, options[i], i == selectedIdx, true, () -> {
                sink.accept(idx);
                if (holder[0] != null) {
                    try { holder[0].dismiss(); } catch (Throwable ignored) {}
                }
                showProfileEditor(host, entry, onChanged);
            });
            row.addView(chip, BC.margins(BC.lp(0, BC.dp(a, 38f), 1f), 0, 0, i < options.length - 1 ? BC.dp(a, 6f) : 0, 0));
        }
        box.addView(row);
    }

    // ------------------------------------------------------------------ self-test

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String oldFav = Prefs.getString(Prefs.BC_FAV_CONVERSATIONS, null);
        String oldProfiles = Prefs.getString(Prefs.BC_CHAT_PROFILES, null);
        String oldPins = Prefs.getString(Prefs.PINNED_CONVERSATIONS, null);
        String oldFavOnly = Prefs.getString(Prefs.BC_FAV_ONLY_FEED, null);
        String oldNotePref = Prefs.getString(Prefs.FRIEND_NOTES, null);
        String oldSnapPref = Prefs.getString(Prefs.SNAP_PREVIEW, null);
        String convA = "0123456789abcdef0123456789abcdef";
        String convB = "fedcba9876543210fedcba9876543210";
        try {
            // BC39: favourite store is independent of PINNED_CONVERSATIONS.
            Prefs.setString(Prefs.PINNED_CONVERSATIONS, "pinned:existing");
            Prefs.setString(Prefs.BC_FAV_CONVERSATIONS, "[]");
            Prefs.setBool(Prefs.BC_FAV_ONLY_FEED, false);
            boolean added = toggleFavourite(convA, "Alice");
            boolean stored = isFavourite(convA, "Alice");
            Prefs.setBool(Prefs.BC_FAV_ONLY_FEED, true);
            boolean filterShows = !hiddenByFavouriteFilter(convA, "Alice") && hiddenByFavouriteFilter(convB, "Bob");
            boolean removed = !toggleFavourite(convA, "Alice") && !isFavourite(convA, "Alice");
            boolean pinsUntouched = "pinned:existing".equals(Prefs.getString(Prefs.PINNED_CONVERSATIONS, ""));
            boolean favOk = added && stored && filterShows && removed && pinsUntouched;
            sb.append((favOk ? "PASS " : "FAIL ") + "favourite_filter_keeps_pins\n");
            if (favOk) pass++; else fail++;

            // CC07: per-chat note override is scoped and default restores global behavior.
            Prefs.setString(Prefs.BC_CHAT_PROFILES, "{}");
            Prefs.setBool(Prefs.FRIEND_NOTES, false);
            setNote(convA, "Alice", Boolean.TRUE);
            boolean noteOn = noteEnabled(convA, "Alice", false) && !noteEnabled(convB, "Bob", false);
            setNote(convB, "Bob", Boolean.FALSE);
            boolean noteOff = !noteEnabled(convB, "Bob", true) && noteEnabled(convA, "Alice", false);
            boolean globalStays = !Prefs.getBool(Prefs.FRIEND_NOTES, false);
            clearProfile(convA, "Alice");
            boolean defaultBack = !noteEnabled(convA, "Alice", false);
            boolean noteOk = noteOn && noteOff && globalStays && defaultBack;
            sb.append((noteOk ? "PASS " : "FAIL ") + "profile_note_override_scoped_default\n");
            if (noteOk) pass++; else fail++;

            // CC07: thumbnail + density override, clear removes local override only.
            Prefs.setBool(Prefs.SNAP_PREVIEW, true);
            setThumb(convA, "Alice", Boolean.FALSE);
            boolean thumbOff = !thumbEnabled(convA, "Alice", true) && thumbEnabled(convB, "Bob", true);
            setDensity(convA, "Alice", "compact");
            setDensity(convB, "Bob", "comfortable");
            boolean dens = Math.abs(densityScale(convA, "Alice") - 0.90f) < 0.001f
                    && Math.abs(densityScale(convB, "Bob") - 1.08f) < 0.001f;
            boolean snapGlobal = Prefs.getBool(Prefs.SNAP_PREVIEW, true);
            setThumb(convA, "Alice", null);
            setDensity(convA, "Alice", "");
            boolean cleared = thumbEnabled(convA, "Alice", true) && Math.abs(densityScale(convA, "Alice") - 1.0f) < 0.001f;
            boolean thumbOk = thumbOff && dens && snapGlobal && cleared && Prefs.getBool(Prefs.SNAP_PREVIEW, true);
            sb.append((thumbOk ? "PASS " : "FAIL ") + "profile_thumb_density_default_clear\n");
            if (thumbOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL chat_feed_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        } finally {
            try {
                if (oldFav == null) Prefs.remove(Prefs.BC_FAV_CONVERSATIONS); else Prefs.setString(Prefs.BC_FAV_CONVERSATIONS, oldFav);
                if (oldProfiles == null) Prefs.remove(Prefs.BC_CHAT_PROFILES); else Prefs.setString(Prefs.BC_CHAT_PROFILES, oldProfiles);
                if (oldPins == null) Prefs.remove(Prefs.PINNED_CONVERSATIONS); else Prefs.setString(Prefs.PINNED_CONVERSATIONS, oldPins);
                if (oldFavOnly == null) Prefs.remove(Prefs.BC_FAV_ONLY_FEED); else Prefs.setString(Prefs.BC_FAV_ONLY_FEED, oldFavOnly);
                if (oldNotePref == null) Prefs.remove(Prefs.FRIEND_NOTES); else Prefs.setString(Prefs.FRIEND_NOTES, oldNotePref);
                if (oldSnapPref == null) Prefs.remove(Prefs.SNAP_PREVIEW); else Prefs.setString(Prefs.SNAP_PREVIEW, oldSnapPref);
            } catch (Throwable ignored) {
            }
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
