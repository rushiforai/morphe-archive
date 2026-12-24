package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.Iterator;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/**
 * Account-scoped local Friend Notes (Section 1A). Notes are keyed by stable conversation id when
 * known, with a lower-cased title fallback only for legacy/manual entries. Nothing is uploaded.
 */
public final class FriendNotesDialog {
    private static final String ROOT_ACCOUNTS = "__accounts";
    private FriendNotesDialog() {}

    public static String noteFor(String conv, String title) {
        try {
            JSONObject acct = accountNotes();
            if (conv != null) {
                String hex = DeletedItems.normalizeConv(conv);
                if (!hex.isEmpty()) {
                    String note = acct.optString("c:" + hex, "");
                    if (!note.isEmpty()) return note;
                }
            }
            if (title != null && !title.trim().isEmpty()) {
                String t = title.trim().toLowerCase(Locale.US);
                String note = acct.optString("t:" + t, "");
                if (!note.isEmpty()) return note;
                // Legacy entries stored under the raw title in the old flat map.
                JSONObject legacy = legacyNotes();
                String old = legacy.optString(title.trim(), "");
                if (!old.isEmpty() && "local".equals(DeletedItems.accountKey())) return old;
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    /** Compatibility wrapper for title/hex callers. */
    public static String noteFor(String titleOrHex) {
        if (titleOrHex == null || titleOrHex.trim().isEmpty()) return "";
        String s = titleOrHex.trim();
        if (looksLikeHex(s)) return noteFor(s, null);
        return noteFor(null, s);
    }

    public static void putNote(String conv, String title, String note) {
        try {
            JSONObject root = root();
            JSONObject acct = accountNotes(root);
            String key = null;
            if (conv != null && !DeletedItems.normalizeConv(conv).isEmpty()) {
                key = "c:" + DeletedItems.normalizeConv(conv);
            } else if (title != null && !title.trim().isEmpty()) {
                key = "t:" + title.trim().toLowerCase(Locale.US);
            }
            if (key == null) return;
            if (note == null || note.trim().isEmpty()) acct.remove(key);
            else acct.put(key, note.trim());
            JSONObject accounts = root.optJSONObject(ROOT_ACCOUNTS);
            if (accounts == null) accounts = new JSONObject();
            accounts.put(DeletedItems.accountKey(), acct);
            root.put(ROOT_ACCOUNTS, accounts);
            Prefs.setString(Prefs.FRIEND_NOTES_JSON, root.toString());
        } catch (Throwable ignored) {
        }
    }

    /** Compatibility wrapper: hex -> conversation key, otherwise title fallback. */
    public static void putNote(String titleOrHex, String note) {
        if (titleOrHex == null || titleOrHex.trim().isEmpty()) return;
        String s = titleOrHex.trim();
        if (looksLikeHex(s)) putNote(s, null, note);
        else putNote(null, s, note);
    }

    public static int noteCount() {
        return accountNotes().length();
    }

    public static JSONObject accountNotes() {
        return accountNotes(root());
    }

    private static JSONObject root() {
        try {
            String raw = Prefs.getString(Prefs.FRIEND_NOTES_JSON, "{}");
            if (raw == null || raw.trim().isEmpty()) return new JSONObject();
            return new JSONObject(raw);
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    private static JSONObject legacyNotes() {
        JSONObject root = root();
        if (root.has(ROOT_ACCOUNTS)) {
            JSONObject acct = root.optJSONObject(ROOT_ACCOUNTS).optJSONObject("local");
            return acct == null ? new JSONObject() : acct;
        }
        return root;
    }

    private static JSONObject accountNotes(JSONObject root) {
        try {
            JSONObject accounts = root.optJSONObject(ROOT_ACCOUNTS);
            if (accounts == null) {
                // First read of the old flat map: copy its entries into a separate "local"
                // account object. Never put `root` itself under ROOT_ACCOUNTS because that
                // creates a self-reference and makes root.toString() throw when saving.
                JSONObject legacy = new JSONObject();
                Iterator<String> keys = root.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (ROOT_ACCOUNTS.equals(k)) continue;
                    legacy.put(k, root.opt(k));
                }
                accounts = new JSONObject();
                accounts.put("local", legacy);
                root.put(ROOT_ACCOUNTS, accounts);
            }
            String accountKey = DeletedItems.accountKey();
            JSONObject acct = accounts.optJSONObject(accountKey);
            if (acct == null) {
                acct = new JSONObject();
                accounts.put(accountKey, acct);
            }
            return acct;
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    private static boolean looksLikeHex(String s) {
        if (s.length() < 16) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = Character.toLowerCase(s.charAt(i));
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || c == '-')) return false;
        }
        return true;
    }

    public static void show(final Activity activity) {
        showEditor(activity, "", "");
    }

    /** Used by the profile row: prefills the detected friend and resolves a unique conversation id. */
    public static void showForFriend(final Activity activity, String friendTitle, String conv) {
        String title = friendTitle == null ? "" : friendTitle.trim();
        String hex = DeletedItems.normalizeConv(conv);
        if (hex.isEmpty() && !title.isEmpty()) {
            String found = MessageVault.findConversationHex(title);
            if (found != null) hex = found;
        }
        showEditor(activity, title, hex);
    }

    public static void showEditor(final Activity activity, String prefillTitle, String prefillConv) {
        if (activity == null || activity.isFinishing()) return;
        Context c = activity;
        LinearLayout box = BC.vertical(c);
        box.setPadding(BC.dp(c, 18f), BC.dp(c, 10f), BC.dp(c, 18f), BC.dp(c, 4f));

        String acct = DeletedItems.accountKey();
        TextView hint = BC.text(c, "Private on this account (" + MessageVault.shortId(acct) + "). Never sent to Snapchat.", 11.5f, BC.dim());
        hint.setMaxLines(3);
        box.addView(hint);

        String current = noteFor(prefillConv, prefillTitle);
        EditText name = new EditText(c);
        name.setHint(Loc.t("Friend / chat name"));
        name.setSingleLine(true);
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        name.setTextColor(BC.text());
        name.setHintTextColor(BC.faint());
        name.setText(prefillTitle == null ? Loc.t("") : prefillTitle);
        name.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), BC.dp(c, 8f));
        box.addView(name, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 42f)), 0, BC.dp(c, 8f), 0, 0));

        EditText note = new EditText(c);
        note.setHint(Loc.t("Private note"));
        note.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        note.setTextColor(BC.text());
        note.setHintTextColor(BC.faint());
        note.setText(current);
        note.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), BC.dp(c, 8f));
        box.addView(note, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 76f)));

        if (!prefillConv.isEmpty()) {
            TextView bound = BC.text(c, "Linked to conversation " + MessageVault.shortId(prefillConv), 10.5f, BC.faint());
            bound.setPadding(0, BC.dp(c, 6f), 0, 0);
            box.addView(bound);
        }

        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Friend note"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String n = name.getText().toString().trim();
                    String value = note.getText().toString();
                    if (n.isEmpty() && prefillConv.isEmpty()) {
                        Toast.makeText(activity, Loc.t("Enter a friend name"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String conv = prefillConv;
                    if (conv.isEmpty() && !n.isEmpty()) {
                        String found = MessageVault.findConversationHex(n);
                        if (found != null) conv = found;
                    }
                    putNote(conv, n, value);
                    Toast.makeText(activity, value.trim().isEmpty() ? Loc.t("Note removed") : Loc.t("Private note saved"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(Loc.t("Remove"), (d, w) -> {
                    if (!prefillConv.isEmpty()) putNote(prefillConv, null, "");
                    else if (!prefillTitle.isEmpty()) putNote(null, prefillTitle, "");
                    Toast.makeText(activity, Loc.t("Note removed"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    /**
     * Detects the profile's display name from the top of the screen for the profile-row editor.
     * Falls back to the chat title mapping when the header cannot be read.
     */
    public static String detectProfileName(Activity activity) {
        if (activity == null || activity.getWindow() == null) return "";
        try {
            View decor = activity.getWindow().getDecorView();
            int screenH = activity.getResources().getDisplayMetrics().heightPixels;
            String[] skip = {"Our Chat", "Group Members", "Public Profile", "Friendships are Private",
                    "Snapchat", "SnapTweaks", "Add", "Chat", "Call", "Story", "Saved in Chat", "My Account",
                    "Create My Avatar", "Earliest", "Snapchat+ badge", "Stealth mode", "Fake Snapscore",
                    "Fake Snapstreak", "Open full ChapChap panel", "Private friend note", "Nickname & local time",
                    "Friend card", "Read full bio", "Select bio text",
                    "Show the gold Snapchat+ badge on your profile", "Ghost reads, saves, typing and presence together",
                    "Custom score shown on your own profile", "Custom Snapstreak count shown on your profile",
                    "Open the full ChapChap control panel", "Add or edit a local note for this friend",
                    "Private nickname and manual friend time zone", "Compact nickname, note and local time",
                    "Open long bio at natural height with Show less", "Selectable bio text, line breaks preserved"};
            java.util.HashSet<String> known = new java.util.HashSet<>();
            for (String t : MessageVault.knownTitles()) {
                if (t != null && !t.trim().isEmpty()) known.add(t.trim().toLowerCase(Locale.US));
            }
            String knownHit = scanKnownTitle(decor, 0, known, skip, "", new float[]{-1f}, new int[]{Integer.MAX_VALUE});
            if (knownHit != null && !knownHit.isEmpty()) return knownHit;
            String best = "";
            best = scanTitles(decor, 0, screenH, skip, best, new float[]{-1f}, new int[]{Integer.MAX_VALUE});
            return best == null ? "" : best;
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Prefer a visible text/content-desc that exactly matches a learned conversation title; largest text wins, then topmost. */
    private static String scanKnownTitle(View v, int depth, java.util.Set<String> known, String[] skip,
                                         String best, float[] bestSize, int[] bestTop) {
        if (v == null || depth > 30) return best;
        if (v.getVisibility() == View.VISIBLE && !(v instanceof EditText)) {
            String cand = "";
            float size = 0f;
            if (v instanceof TextView) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null) cand = cs.toString().trim();
                size = ((TextView) v).getTextSize();
            }
            if (cand.isEmpty()) {
                CharSequence cd = v.getContentDescription();
                if (cd != null) cand = cd.toString().trim();
            }
            if (cand.length() >= 2 && cand.length() <= 60) {
                boolean blocked = false;
                for (String x : skip) if (x.equalsIgnoreCase(cand)) { blocked = true; break; }
                if (!blocked && known.contains(cand.toLowerCase(Locale.US))) {
                    int[] loc = new int[2];
                    v.getLocationOnScreen(loc);
                    int top = loc[1];
                    boolean better = size > bestSize[0] + 0.5f
                            || (Math.abs(size - bestSize[0]) <= 0.5f && top < bestTop[0]);
                    if (better) {
                        bestSize[0] = size;
                        bestTop[0] = top;
                        best = cand;
                    }
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 80);
            for (int i = 0; i < n; i++) {
                best = scanKnownTitle(g.getChildAt(i), depth + 1, known, skip, best, bestSize, bestTop);
            }
        }
        return best;
    }

    private static String scanTitles(View v, int depth, int screenH, String[] skip, String best,
                                     float[] bestSize, int[] bestTop) {
        if (v == null || depth > 30) return best;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String s = cs.toString().trim();
                String low = s.toLowerCase(Locale.US);
                if (s.length() >= 2 && s.length() <= 40 && !s.startsWith("http")
                        && !low.contains(" ago") && !low.contains("do not disturb")) {
                    boolean blocked = false;
                    for (String x : skip) if (x.equalsIgnoreCase(s)) { blocked = true; break; }
                    if (!blocked) {
                        int[] loc = new int[2];
                        v.getLocationOnScreen(loc);
                        int top = loc[1];
                        float size = ((TextView) v).getTextSize();
                        if (top > 0 && top < screenH * 0.42f && v.getVisibility() == View.VISIBLE) {
                            boolean better = size > bestSize[0] + 0.5f
                                    || (Math.abs(size - bestSize[0]) <= 0.5f && top < bestTop[0]);
                            if (better) {
                                bestSize[0] = size;
                                bestTop[0] = top;
                                best = s;
                            }
                        }
                    }
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 80);
            for (int i = 0; i < n; i++) {
                best = scanTitles(g.getChildAt(i), depth + 1, screenH, skip, best, bestSize, bestTop);
            }
        }
        return best;
    }
}
