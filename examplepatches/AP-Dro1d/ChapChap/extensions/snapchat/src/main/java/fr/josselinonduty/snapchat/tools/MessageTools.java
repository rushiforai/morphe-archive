package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.BreakIterator;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/**
 * ChapChap Section 6A message-hold tools:
 * BC03 precise timestamps, BC04 local bookmarks, BC08 select part / copy-or-quote,
 * BC09 copy a fenced code block, BC10 quote card preview. All actions stay local; sharing only
 * happens after an explicit tap in the Android share sheet, and nothing sends a chat.
 */
public final class MessageTools {
    private static final int ID_TEXT_VIEW = 0x7f0b1ce5;
    private static final Map<View, View.OnLongClickListener> WRAPPED = new WeakHashMap<>();
    private static final Map<View, RowMeta> META = new WeakHashMap<>();
    private static volatile Snapshot last;

    private MessageTools() {}

    public static final class Snapshot {
        public String conv = "";
        public String sender = "";
        public String text = "";
        public long orderKey, messageId, createdAt;
        public boolean edited;
        public final List<String> reactions = new ArrayList<>();
    }

    private static final class RowMeta {
        String conv, sender, text;
        long orderKey, messageId, createdAt;
        boolean edited;
        List<String> reactions = new ArrayList<>();
    }

    private static final String[] TOOL_IDS = {"details", "select", "code", "quote", "bookmark", "bookmarks", "reactions", "remind", "keywords", "spoilers", "pin"};
    private static final String[] TOOL_LABELS = {
            "Details & time \u00b7 precise timestamps (BC03)",
            "Copy & quote \u00b7 select text (BC08)",
            "Copy & quote \u00b7 copy a code block (BC09)",
            "Copy & quote \u00b7 share as quote preview (BC10)",
            "Organise \u00b7 bookmark this message (BC04)",
            "Organise \u00b7 bookmark list (BC04)",
            "Details & time \u00b7 reactions grouped by emoji (BC12)",
            "Organise \u00b7 remind me (BC05)",
            "Organise \u00b7 keyword highlights config (BC06)",
            "Organise \u00b7 spoiler and word filters (BC07)",
            "Organise \u00b7 pin up to two shortcuts (BC11)"
    };

    // ------------------------------------------------------------------ long-press capture

    public static void attachRow(final View itemView, String conv, long orderKey, long messageId,
                                 String sender, long createdAt, boolean edited, List<String> reactions) {
        attachRow(itemView, conv, orderKey, messageId, sender, createdAt, edited, reactions, null);
    }

    public static void attachRow(final View itemView, String conv, long orderKey, long messageId,
                                 String sender, long createdAt, boolean edited, List<String> reactions,
                                 String fallbackText) {
        if (itemView == null) return;
        try {
            RowMeta m = new RowMeta();
            m.conv = conv == null ? "" : conv;
            m.orderKey = orderKey;
            m.messageId = messageId;
            m.sender = sender == null ? "" : sender;
            m.createdAt = createdAt;
            m.edited = edited;
            if (reactions != null) m.reactions = new ArrayList<>(reactions);
            String extracted = extractText(itemView);
            m.text = extracted == null || extracted.isEmpty()
                    ? (fallbackText == null ? "" : fallbackText) : extracted;
            META.put(itemView, m);
            final View rootRef = itemView;
            View target = findLongTarget(itemView, 0);
            if (target == null) target = itemView;
            final View.OnLongClickListener existing = readLongClick(target);
            View.OnLongClickListener ours = WRAPPED.get(target);
            if (existing != null && existing == ours) return;
            final View.OnLongClickListener prev = existing;
            View.OnLongClickListener wrapper = view -> {
                RowMeta fresh = META.get(rootRef);
                if (fresh != null) {
                    Snapshot s = new Snapshot();
                    String live = extractText(rootRef);
                    s.conv = fresh.conv;
                    s.sender = fresh.sender;
                    s.text = live == null || live.isEmpty() ? fresh.text : live;
                    s.orderKey = fresh.orderKey;
                    s.messageId = fresh.messageId;
                    s.createdAt = fresh.createdAt;
                    s.edited = fresh.edited;
                    s.reactions.addAll(fresh.reactions);
                    last = s;
                }
                return prev != null && prev.onLongClick(view);
            };
            WRAPPED.put(target, wrapper);
            target.setOnLongClickListener(wrapper);
        } catch (Throwable ignored) {
        }
    }

    /** Capture the live row under the last touch point when the native hold sheet opens. */
    public static boolean captureForPoint(float rawX, float rawY) {
        try {
            java.util.List<Map.Entry<View, RowMeta>> entries = new ArrayList<>(META.entrySet());
            View bestView = null;
            RowMeta bestMeta = null;
            int bestArea = Integer.MAX_VALUE;
            for (Map.Entry<View, RowMeta> en : entries) {
                View v = en.getKey();
                RowMeta m = en.getValue();
                if (v == null || m == null) continue;
                try {
                    if (!v.isAttachedToWindow() || v.getVisibility() != View.VISIBLE) continue;
                } catch (Throwable ignored) {
                    continue;
                }
                android.graphics.Rect r = new android.graphics.Rect();
                if (!v.getGlobalVisibleRect(r) || r.width() <= 0 || r.height() <= 0) continue;
                if (rawX < r.left || rawX > r.right || rawY < r.top || rawY > r.bottom) continue;
                int area = r.width() * r.height();
                if (area < bestArea) {
                    bestArea = area;
                    bestView = v;
                    bestMeta = m;
                }
            }
            if (bestView == null || bestMeta == null) return false;
            String live = extractText(bestView);
            String txt = live == null || live.isEmpty() ? bestMeta.text : live;
            if (txt == null || txt.trim().isEmpty()) return false;
            Snapshot s = new Snapshot();
            s.conv = bestMeta.conv;
            s.sender = bestMeta.sender;
            s.text = txt;
            s.orderKey = bestMeta.orderKey;
            s.messageId = bestMeta.messageId;
            s.createdAt = bestMeta.createdAt;
            s.edited = bestMeta.edited;
            s.reactions.addAll(bestMeta.reactions);
            last = s;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Prefer a descendant that actually owns Snapchat's long-press listener; fall back to the row. */
    private static View findLongTarget(View v, int depth) {
        if (v == null || depth > 12) return null;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            int count = Math.min(g.getChildCount(), 40);
            for (int i = 0; i < count; i++) {
                View hit = findLongTarget(g.getChildAt(i), depth + 1);
                if (hit != null) return hit;
            }
        }
        return readLongClick(v) != null ? v : null;
    }

    private static View.OnLongClickListener readLongClick(View v) {
        try {
            Object info = View.class.getMethod("getListenerInfo").invoke(v);
            if (info == null) return null;
            Field f = info.getClass().getDeclaredField("mOnLongClickListener");
            f.setAccessible(true);
            Object o = f.get(info);
            return o instanceof View.OnLongClickListener ? (View.OnLongClickListener) o : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractText(View root) {
        try {
            View tv = root.findViewById(ID_TEXT_VIEW);
            if (tv instanceof TextView) {
                CharSequence cs = ((TextView) tv).getText();
                return cs == null ? "" : cs.toString();
            }
            if (root instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) root;
                for (int i = 0; i < g.getChildCount(); i++) {
                    String t = extractText(g.getChildAt(i));
                    if (t != null && !t.isEmpty()) return t;
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    public static Snapshot current() {
        return last;
    }

    public static boolean hasCurrent() {
        Snapshot s = last;
        return s != null && s.text != null && !s.text.trim().isEmpty();
    }

    // ------------------------------------------------------------------ pure helpers

    /** BC03: precise sent/edited time with seconds and local zone, or null when unavailable. */
    public static String preciseTime(long epochMillis) {
        if (epochMillis <= 0L) return null;
        try {
            SimpleDateFormat f = new SimpleDateFormat("MMM d, yyyy HH:mm:ss z", Locale.US);
            return f.format(new Date(epochMillis));
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** BC09: fenced code blocks; surrounding chat text excluded, indentation preserved. */
    public static List<String> extractCodeBlocks(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        String[] lines = text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        StringBuilder cur = null;
        for (String line : lines) {
            String trimmed = line.trim();
            boolean fence = trimmed.startsWith("```") || trimmed.startsWith("~~~");
            if (fence) {
                if (cur == null) {
                    cur = new StringBuilder();
                } else {
                    String block = cur.toString();
                    if (block.endsWith("\n")) block = block.substring(0, block.length() - 1);
                    out.add(block);
                    cur = null;
                }
            } else if (cur != null) {
                cur.append(line).append('\n');
            }
        }
        return out;
    }

    /** BC10: quote card text; author identity hidden unless explicitly requested. */
    public static String quoteText(Snapshot s, boolean showAuthor) {
        if (s == null || s.text == null) return "";
        StringBuilder sb = new StringBuilder();
        String[] lines = s.text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) sb.append('\n');
            String ln = lines[i];
            sb.append("> ").append(ln);
        }
        if (showAuthor && s.sender != null && !s.sender.isEmpty()) {
            sb.append("\n\u2014 ").append(s.sender);
        }
        return sb.toString();
    }

    /** BC08: keep surrogate/emoji clusters intact when selection edges fall inside a cluster. */
    public static String safeSelection(String text, int start, int end) {
        if (text == null || text.isEmpty()) return "";
        int s = Math.max(0, Math.min(start, text.length()));
        int e = Math.max(s, Math.min(end, text.length()));
        if (s == e) return "";
        try {
            BreakIterator bi = BreakIterator.getCharacterInstance(Locale.US);
            bi.setText(text);
            s = bi.isBoundary(s) ? s : bi.preceding(s);
            e = bi.isBoundary(e) ? e : bi.following(e);
            s = Math.max(0, Math.min(s, text.length()));
            e = Math.max(s, Math.min(e, text.length()));
            return text.substring(s, e);
        } catch (Throwable ignored) {
            return text.substring(s, e);
        }
    }

    // ------------------------------------------------------------------ bookmarks (BC04)

    public static boolean addBookmark(Snapshot s, String tag) {
        if (s == null || s.text == null || s.text.trim().isEmpty()) return false;
        try {
            JSONArray arr = bookmarks();
            JSONObject o = new JSONObject();
            o.put("id", Long.toString(System.currentTimeMillis()) + "-" + arr.length());
            o.put("conv", s.conv == null ? "" : s.conv);
            o.put("orderKey", s.orderKey);
            o.put("messageId", s.messageId);
            o.put("text", s.text);
            o.put("tag", tag == null ? "" : tag.trim());
            o.put("when", System.currentTimeMillis());
            o.put("available", true);
            arr.put(o);
            Prefs.setString(Prefs.BC_BOOKMARKS, arr.toString());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static JSONArray bookmarks() {
        try {
            String raw = Prefs.getString(Prefs.BC_BOOKMARKS, "[]");
            return new JSONArray(raw == null ? "[]" : raw);
        } catch (Throwable ignored) {
            return new JSONArray();
        }
    }

    public static JSONArray searchBookmarks(String query) {
        JSONArray out = new JSONArray();
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
        JSONArray arr = bookmarks();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String hay = (o.optString("text", "") + " " + o.optString("tag", "") + " " + o.optString("conv", "")).toLowerCase(Locale.US);
            if (q.isEmpty() || hay.contains(q)) out.put(o);
        }
        return out;
    }

    public static boolean removeBookmark(String id) {
        try {
            JSONArray arr = bookmarks();
            JSONArray next = new JSONArray();
            boolean removed = false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                if (id != null && id.equals(o.optString("id", ""))) removed = true;
                else next.put(o);
            }
            if (removed) Prefs.setString(Prefs.BC_BOOKMARKS, next.toString());
            return removed;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ------------------------------------------------------------------ UI actions

    public static void show(final Activity activity) {
        if (activity == null) return;
        final Snapshot s = last;
        if (s == null || s.text == null || s.text.isEmpty()) {
            Toast.makeText(activity, Loc.t("Hold a message first (or open the demo from ChapChap)"), Toast.LENGTH_SHORT).show();
            return;
        }
        showSnapshot(activity, s);
    }

    public static void showDemo(final Activity activity) {
        if (activity == null) return;
        Snapshot s = new Snapshot();
        s.conv = "demo-conversation";
        s.sender = "Wynie";
        s.orderKey = 42L;
        s.messageId = 4242L;
        s.createdAt = 1_765_000_000_000L;
        s.edited = true;
        s.text = "Meet at 4 by the station\n```java\n    int x = 42;\n    System.out.println(x);\n```\nBring the blue notebook.";
        s.reactions.add("\uD83D\uDE02|a1b2c3d4");
        s.reactions.add("\u2764\uFE0F|d4c3b2a1");
        s.reactions.add("\uD83D\uDE02|99887766");
        showSnapshot(activity, s);
    }

    /** BC11: up to two pinned shortcuts first, then the remaining tools grouped, no duplicates. */
    public static List<String> orderedToolIds() {
        List<String> pinned = new ArrayList<>();
        String raw = Prefs.getString(Prefs.BC_PINNED_TOOLS, "");
        if (raw != null) {
            for (String part : raw.split(",")) {
                String id = part.trim();
                if (id.isEmpty() || pinned.contains(id)) continue;
                boolean known = false;
                for (String k : TOOL_IDS) if (k.equals(id)) { known = true; break; }
                if (known && pinned.size() < 2) pinned.add(id);
            }
        }
        List<String> out = new ArrayList<>(pinned);
        for (String id : TOOL_IDS) if (!out.contains(id)) out.add(id);
        return out;
    }

    private static String labelFor(String id) {
        for (int i = 0; i < TOOL_IDS.length; i++) if (TOOL_IDS[i].equals(id)) return TOOL_LABELS[i];
        return id;
    }

    public static Map<String, List<String>> groupReactions(List<String> reactions) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        if (reactions == null) return out;
        for (String r : reactions) {
            if (r == null) continue;
            int bar = r.indexOf('|');
            String emoji = bar >= 0 ? r.substring(0, bar) : r;
            String user = bar >= 0 ? r.substring(bar + 1) : "";
            List<String> users = out.get(emoji);
            if (users == null) {
                users = new ArrayList<>();
                out.put(emoji, users);
            }
            users.add(user);
        }
        return out;
    }

    private static void showSnapshot(final Activity activity, final Snapshot s) {
        final List<String> order = orderedToolIds();
        final List<String> pinned = new ArrayList<>();
        String raw = Prefs.getString(Prefs.BC_PINNED_TOOLS, "");
        if (raw != null) for (String p : raw.split(",")) if (!p.trim().isEmpty() && order.indexOf(p.trim()) < 2) pinned.add(p.trim());
        String[] items = new String[order.size()];
        for (int i = 0; i < order.size(); i++) {
            String id = order.get(i);
            items[i] = (pinned.contains(id) ? "\u2605 Pinned \u00b7 " : "") + labelFor(id);
        }
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Message tools"))
                .setItems(items, (d, which) -> {
                    String id = order.get(which);
                    if ("details".equals(id)) showDetails(activity, s);
                    else if ("select".equals(id)) showSelect(activity, s);
                    else if ("code".equals(id)) showCodeBlocks(activity, s);
                    else if ("quote".equals(id)) showQuoteCard(activity, s);
                    else if ("bookmark".equals(id)) showBookmarkTag(activity, s);
                    else if ("bookmarks".equals(id)) showBookmarks(activity);
                    else if ("reactions".equals(id)) showReactions(activity, s);
                    else if ("remind".equals(id)) showRemind(activity, s);
                    else if ("keywords".equals(id)) showKeywordConfig(activity);
                    else if ("spoilers".equals(id)) showSpoilerConfig(activity);
                    else if ("pin".equals(id)) showPinConfig(activity);
                })
                .setNegativeButton(Loc.t("Close"), null)
                .show();
    }

    private static void showReactions(final Activity a, final Snapshot s) {
        final Map<String, List<String>> groups = groupReactions(s.reactions);
        if (groups.isEmpty()) {
            Toast.makeText(a, Loc.t("No reactions on this message"), Toast.LENGTH_SHORT).show();
            return;
        }
        final List<String> emojis = new ArrayList<>(groups.keySet());
        String[] labels = new String[emojis.size()];
        for (int i = 0; i < emojis.size(); i++) {
            String em = emojis.get(i);
            labels[i] = em + "  " + groups.get(em).size() + (groups.get(em).size() == 1 ? " reaction" : " reactions");
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Reactions"))
                .setItems(labels, (d, which) -> {
                    String em = emojis.get(which);
                    List<String> users = groups.get(em);
                    StringBuilder sb = new StringBuilder();
                    for (String u : users) {
                        sb.append("\u2022 ").append(u == null || u.isEmpty() ? "unknown" : (u.length() > 8 ? u.substring(0, 8) : u)).append('\n');
                    }
                    sb.append("\nFiltered view only \u2014 no reaction was added.");
                    new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(em + Loc.t(" reactions"))
                            .setMessage(sb.toString())
                            .setPositiveButton(Loc.t("Close"), null).show();
                })
                .setNegativeButton(Loc.t("Close"), null).show();
    }

    private static void showRemind(final Activity a, final Snapshot s) {
        final String[] labels = {"15 minutes", "1 hour", "3 hours", "Tomorrow 09:00", "Custom minutes\u2026", "Cancel existing reminder"};
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Remind me"))
                .setItems(labels, (d, which) -> {
                    if (which == 5) {
                        Toast.makeText(a, MessageReminders.cancel(a, s) ? Loc.t("Reminder cancelled") : Loc.t("No reminder to cancel"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int opt = which + 1;
                    if (opt == MessageReminders.OPT_CUSTOM) {
                        final EditText input = new EditText(a);
                        input.setInputType(InputType.TYPE_CLASS_NUMBER);
                        input.setHint(Loc.t("Minutes from now (1-10080)"));
                        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                                .setTitle(Loc.t("Custom reminder"))
                                .setView(input)
                                .setPositiveButton(Loc.t("Set"), (dd, ww) -> {
                                    int mins;
                                    try { mins = Integer.parseInt(input.getText().toString().trim()); }
                                    catch (Throwable t) { mins = -1; }
                                    if (mins < 1 || mins > 10080) {
                                        Toast.makeText(a, Loc.t("Enter minutes 1-10080"), Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    setReminder(a, s, MessageReminders.computeAt(System.currentTimeMillis(), opt, mins));
                                }).setNegativeButton(Loc.t("Cancel"), null).show();
                        return;
                    }
                    setReminder(a, s, MessageReminders.computeAt(System.currentTimeMillis(), opt, 0));
                })
                .setNegativeButton(Loc.t("Close"), null).show();
    }

    private static void setReminder(Activity a, Snapshot s, long at) {
        boolean ok = MessageReminders.schedule(a, s, at);
        Toast.makeText(a, ok ? Loc.t("Reminder set for ") + MessageReminders.format(at) + Loc.t(" (replaces any old one)") : Loc.t("Could not set reminder"), Toast.LENGTH_LONG).show();
    }

    private static void showKeywordConfig(final Activity a) {
        LinearLayout box = BC.vertical(a);
        box.setPadding(28, 16, 28, 8);
        final EditText words = new EditText(a);
        words.setHint(Loc.t("Whole words or phrases, comma separated"));
        words.setText(Prefs.getString(Prefs.BC_KEYWORD_RULES, ""));
        words.setTextColor(BC.text()); words.setHintTextColor(BC.dim());
        box.addView(BC.text(a, "Highlight keywords", 13f, BC.text(), true));
        box.addView(words);
        final EditText muted = new EditText(a);
        muted.setHint(Loc.t("Muted conversation hex ids, comma separated"));
        muted.setText(Prefs.getString(Prefs.BC_KEYWORD_MUTED, ""));
        muted.setTextColor(BC.text()); muted.setHintTextColor(BC.dim());
        box.addView(BC.text(a, "Muted threads (stay silent)", 13f, BC.text(), true));
        box.addView(muted);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Keyword highlights"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.BC_KEYWORD_RULES, words.getText().toString().trim());
                    Prefs.setString(Prefs.BC_KEYWORD_MUTED, muted.getText().toString().trim());
                    Toast.makeText(a, Loc.t("Keyword highlights saved"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    public static void applyRowHighlights(View itemView, String conv) {
        try {
            String rules = Prefs.getString(Prefs.BC_KEYWORD_RULES, "");
            if (rules == null || rules.trim().isEmpty()) return;
            View tv = itemView.findViewById(ID_TEXT_VIEW);
            if (!(tv instanceof TextView)) return;
            CharSequence plain = ((TextView) tv).getText();
            if (plain == null || plain.length() == 0) return;
            CharSequence out = applyKeywordHighlights(plain, rules, conv, Prefs.getString(Prefs.BC_KEYWORD_MUTED, ""), 0xFFFFD54F);
            if (out != plain) ((TextView) tv).setText(out, TextView.BufferType.SPANNABLE);
        } catch (Throwable ignored) {
        }
    }

    private static final class KeywordSpan extends CharacterStyle {
        final int color;
        KeywordSpan(int color) { this.color = color; }
        @Override public void updateDrawState(TextPaint tp) { tp.bgColor = color; }
    }

    /**
     * BC06 live-row path: StackDrawLayout text drawables (j321.a0) receive message bubble text
     * here while a chat screen is foreground and the bound conversation is not muted. A zero
     * leading margin forces StaticLayout so TextLine draws the KeywordSpan TextPaint.bgColor.
     */
    public static CharSequence applyLiveKeywordHighlights(CharSequence input) {
        try {
            if (input == null || input.length() == 0) return input;
            String rules = Prefs.getString(Prefs.BC_KEYWORD_RULES, "");
            if (rules == null || rules.trim().isEmpty()) return input;
            if (!DeletedItems.isChatScreenActive()) return input;
            String conv = DeletedItems.lastLiveChatConv();
            String muted = Prefs.getString(Prefs.BC_KEYWORD_MUTED, "");
            boolean hasMuted = muted != null && !muted.trim().isEmpty();
            if ((conv == null || conv.isEmpty()) && hasMuted) return input;
            CharSequence out = applyKeywordHighlights(input, rules, conv, muted, 0xFFFFD54F);
            if (out == input) return input;
            if (out instanceof SpannableStringBuilder) {
                SpannableStringBuilder sb = (SpannableStringBuilder) out;
                try {
                    sb.setSpan(new android.text.style.LeadingMarginSpan.Standard(0, 0),
                            0, sb.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
                } catch (Throwable ignored) {
                }
            }
            return out;
        } catch (Throwable ignored) {
            return input;
        }
    }

    private static final Map<String, String> LIVE_ROW_PREFIX = java.util.Collections.synchronizedMap(
            new LinkedHashMap<String, String>(64, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) { return size() > 400; }
            });
    private static volatile String livePrefixConv = "";
    private static final java.util.Set<String> SPOILER_MASKED_SEEN = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    private static final java.util.Set<String> SPOILER_REBIND_TRIED = java.util.Collections.synchronizedSet(new java.util.HashSet<>());

    /** BC07 live-row path: masks spoiler occurrences in StackDraw chat text using the bound row key prefix. */
    public static CharSequence applyLiveSpoilerMask(CharSequence input) {
        try {
            if (input == null || input.length() == 0) return input;
            String rules = Prefs.getString(Prefs.BC_SPOILER_WORDS, "");
            if (rules == null || rules.trim().isEmpty()) return input;
            if (!DeletedItems.isChatScreenActive()) return input;
            String plain = input.toString();
            String prefix;
            synchronized (LIVE_ROW_PREFIX) { prefix = LIVE_ROW_PREFIX.get(plain); }
            if (prefix == null || prefix.isEmpty()) return input;
            String masked = maskSpoilers(plain, rules, prefix, SPOILER_REVEALED);
            SPOILER_MASKED_SEEN.add(prefix + "#" + rules.trim());
            if (masked == null || masked.equals(plain)) return input;
            return masked;
        } catch (Throwable ignored) {
            return input;
        }
    }

    /** Called from DeletedItems.onLiveMessageRowBind for each bound live chat row (BC07/BC49/BC50). */
    public static void onLiveRowBound(final View itemRoot, String conv, long orderKey, long messageId, String body) {
        try {
            String c = DeletedItems.normalizeConv(conv);
            if (c == null) c = "";
            if (!c.isEmpty() && !c.equals(livePrefixConv)) {
                livePrefixConv = c;
                synchronized (LIVE_ROW_PREFIX) { LIVE_ROW_PREFIX.clear(); }
            }
            if (itemRoot == null) return;
            final String text = body == null ? "" : body;
            final String prefix = c + ":" + orderKey + ":" + messageId;
            if (!text.isEmpty() && !c.isEmpty()) {
                synchronized (LIVE_ROW_PREFIX) { LIVE_ROW_PREFIX.put(text, prefix); }
            }
            if (!text.isEmpty() && Prefs.getBool(Prefs.BC_LINK_LABELS, true)) {
                attachLiveLinkLabel(itemRoot, text);
            }
            String rules = Prefs.getString(Prefs.BC_SPOILER_WORDS, "");
            if (!text.isEmpty() && rules != null && !rules.trim().isEmpty()) {
                attachLiveSpoilerButton(itemRoot, c, orderKey, messageId, text, rules);
                String hidden = firstHiddenSpoilerKey(text, rules, prefix, SPOILER_REVEALED);
                if (hidden != null) {
                    final String seen = prefix + "#" + rules.trim();
                    if (!SPOILER_MASKED_SEEN.contains(seen) && SPOILER_REBIND_TRIED.add(seen)) {
                        itemRoot.post(() -> {
                            try {
                                if (!SPOILER_MASKED_SEEN.contains(seen)) notifyLiveRowChanged(itemRoot);
                            } catch (Throwable ignored) {
                            }
                        });
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attachLiveLinkLabel(final View itemRoot, String text) {
        try {
            final java.util.List<String> labels = LinkTools.extractLinkLabels(text);
            if (labels.isEmpty()) return;
            final java.util.List<String> urls = LinkTools.extractUrls(text);
            final String firstUrl = urls.isEmpty() ? "" : urls.get(0);
            final Context c = itemRoot.getContext();
            TextView label = BC.text(c, "Link: " + android.text.TextUtils.join(" \u00b7 ", labels), 11f, BC.dim());
            label.setTag("chapchap_link_label");
            label.setPadding(0, 4, 0, 2);
            label.setClickable(true);
            label.setOnClickListener(v -> {
                Activity a = findActivity(c);
                if (a != null && Prefs.getBool(Prefs.BC_LINK_PREVIEWS, true) && !firstUrl.isEmpty()) LinkTools.showLinkPreview(a, firstUrl);
            });
            label.setOnLongClickListener(v -> {
                Activity a = findActivity(c);
                if (a != null && !firstUrl.isEmpty()) {
                    new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Full link address")).setMessage(Loc.t(firstUrl))
                            .setPositiveButton(Loc.t("Close"), null).show();
                    return true;
                }
                return false;
            });
            if (itemRoot instanceof ViewGroup) {
                ((ViewGroup) itemRoot).addView(label, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attachLiveSpoilerButton(final View itemRoot, final String c, final long orderKey,
                                                final long messageId, final String body, final String rules) {
        try {
            final String prefix = c + ":" + orderKey + ":" + messageId;
            final String hidden = firstHiddenSpoilerKey(body, rules, prefix, SPOILER_REVEALED);
            if (hidden == null) return;
            final Context ctx = itemRoot.getContext();
            TextView btn = BC.text(ctx, "Reveal spoiler", 11f, BC.accent(ctx), true);
            btn.setTag(TAG_SPOILER_BTN);
            btn.setPadding(0, 6, 0, 4);
            btn.setClickable(true);
            btn.setOnClickListener(v -> {
                SPOILER_REVEALED.add(hidden);
                notifyLiveRowChanged(itemRoot);
            });
            if (itemRoot instanceof ViewGroup) {
                ((ViewGroup) itemRoot).addView(btn, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        } catch (Throwable ignored) {
        }
    }

    private static final Map<View, Runnable> LIVE_ROW_REBIND =
            java.util.Collections.synchronizedMap(new WeakHashMap<View, Runnable>());

    /** DeletedItems registers a direct native-binder rebind runnable for each live row view. */
    public static void registerLiveRowRebind(View row, Runnable rebind) {
        if (row == null || rebind == null) return;
        LIVE_ROW_REBIND.put(row, rebind);
    }

    private static void notifyLiveRowChanged(View row) {
        try {
            Runnable rebind = row == null ? null : LIVE_ROW_REBIND.get(row);
            if (rebind != null) {
                rebind.run();
                return;
            }
        } catch (Throwable ignored) {
        }
        try {
            if (row != null) { row.requestLayout(); row.invalidate(); }
        } catch (Throwable ignored) {
        }
    }

    /** Rebind the live chat list after spoiler/link config changes so masks and labels refresh. */
    public static void refreshLiveChat() {
        try {
            Activity a = ModOverlay.getCurrentActivity();
            if (a == null || a.getWindow() == null) return;
            View decor = a.getWindow().getDecorView();
            if (decor == null) return;
            int rid = a.getResources().getIdentifier("chat_message_list", "id", a.getPackageName());
            View rv = rid > 0 ? decor.findViewById(rid) : null;
            if (rv == null) return;
            Object adapter = rv.getClass().getMethod("getAdapter").invoke(rv);
            if (adapter == null) return;
            try {
                adapter.getClass().getMethod("notifyDataSetChanged").invoke(adapter);
            } catch (Throwable ignored) {
                try { rv.getClass().getMethod("invalidate").invoke(rv); } catch (Throwable ignored2) {}
            }
        } catch (Throwable ignored) {
        }
    }

    /** BC06: whole-word/phrase highlights; muted thread returns input unchanged. */
    public static CharSequence applyKeywordHighlights(CharSequence input, String rules, String conv, String muted, int color) {
        if (input == null) return null;
        String c = DeletedItems.normalizeConv(conv);
        if (muted != null && !muted.trim().isEmpty() && c != null && !c.isEmpty()) {
            for (String m : muted.split("[,\n;]+")) {
                if (c.equals(DeletedItems.normalizeConv(m))) return input;
            }
        }
        if (rules == null || rules.trim().isEmpty()) return input;
        SpannableStringBuilder ssb = new SpannableStringBuilder(input);
        Object[] old = ssb.getSpans(0, ssb.length(), KeywordSpan.class);
        for (Object o : old) ssb.removeSpan(o);
        String plain = input.toString();
        boolean added = false;
        for (String raw : rules.split("[,\n;]+")) {
            String kw = raw.trim();
            if (kw.isEmpty()) continue;
            try {
                java.util.regex.Pattern p = java.util.regex.Pattern.compile(
                        "(?i)(?<![\\p{L}\\p{N}_])" + java.util.regex.Pattern.quote(kw) + "(?![\\p{L}\\p{N}_])");
                java.util.regex.Matcher m = p.matcher(plain);
                while (m.find()) {
                    if (m.end() > m.start()) {
                        ssb.setSpan(new KeywordSpan(color), m.start(), m.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        added = true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return added ? ssb : input;
    }

    private static final int ID_MESSAGE_CONTENT = 0x7f0b063c;
    public static void applyRowLinkLabels(View itemView, String conv) {
        try {
            if (!Prefs.getBool(Prefs.BC_LINK_LABELS, true)) return;
            View tv = itemView.findViewById(ID_TEXT_VIEW);
            if (!(tv instanceof TextView)) return;
            String text = ((TextView) tv).getText() == null ? "" : ((TextView) tv).getText().toString();
            final java.util.List<String> labels = LinkTools.extractLinkLabels(text);
            if (labels.isEmpty()) return;
            final java.util.List<String> urls = LinkTools.extractUrls(text);
            final String firstUrl = urls.isEmpty() ? "" : urls.get(0);
            View parent = itemView.findViewById(ID_MESSAGE_CONTENT);
            if (!(parent instanceof ViewGroup)) return;
            final Context c = ((TextView) tv).getContext();
            TextView label = BC.text(c, "Link: " + android.text.TextUtils.join(" \u00b7 ", labels), 11f, BC.dim());
            label.setTag("chapchap_link_label");
            label.setPadding(0, 4, 0, 2);
            label.setClickable(true);
            label.setOnClickListener(v -> {
                Activity a = findActivity(c);
                if (a != null && Prefs.getBool(Prefs.BC_LINK_PREVIEWS, true) && !firstUrl.isEmpty()) LinkTools.showLinkPreview(a, firstUrl);
            });
            label.setOnLongClickListener(v -> {
                Activity a = findActivity(c);
                if (a != null && !firstUrl.isEmpty()) {
                    new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Full link address"))
                            .setMessage(Loc.t(firstUrl))
                            .setPositiveButton(Loc.t("Close"), null).show();
                    return true;
                }
                return false;
            });
            ((ViewGroup) parent).addView(label, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } catch (Throwable ignored) {
        }
    }

    private static Activity findActivity(Context c) {
        Context cur = c;
        while (cur instanceof android.content.ContextWrapper) {
            if (cur instanceof Activity) return (Activity) cur;
            Context b = ((android.content.ContextWrapper) cur).getBaseContext();
            if (b == null || b == cur) break;
            cur = b;
        }
        try { return ModOverlay.getCurrentActivity(); } catch (Throwable ignored) { return null; }
    }


    private static final String TAG_SPOILER_BTN = "chapchap_spoiler";
    private static final java.util.Set<String> SPOILER_REVEALED = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    private static final Map<TextView, String> SPOILER_BASE = new WeakHashMap<>();

    private static void showSpoilerConfig(final Activity a) {
        final EditText input = new EditText(a);
        input.setHint(Loc.t("Words or phrases, comma separated"));
        input.setText(Prefs.getString(Prefs.BC_SPOILER_WORDS, ""));
        input.setTextColor(BC.text()); input.setHintTextColor(BC.dim());
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Spoiler and word filters"))
                .setMessage(Loc.t("Matching words are covered in Chat rows and feed previews. Reveal one occurrence at a time without disabling the filter."))
                .setView(input)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.BC_SPOILER_WORDS, input.getText().toString().trim());
                    Toast.makeText(a, Loc.t("Spoiler filters saved"), Toast.LENGTH_SHORT).show();
                    refreshLiveChat();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    /** BC07 pure masker: hidden occurrences become block characters; revealed keys stay visible. */
    public static String maskSpoilers(String input, String rules, String keyPrefix, java.util.Set<String> revealed) {
        if (input == null || rules == null || rules.trim().isEmpty()) return input;
        int n = input.length();
        boolean[] hide = new boolean[n];
        boolean any = false;
        for (String raw : rules.split("[,\n;]+")) {
            String kw = raw.trim();
            if (kw.isEmpty()) continue;
            try {
                java.util.regex.Pattern p = java.util.regex.Pattern.compile(
                        "(?i)(?<![\\p{L}\\p{N}_])" + java.util.regex.Pattern.quote(kw) + "(?![\\p{L}\\p{N}_])");
                java.util.regex.Matcher m = p.matcher(input);
                while (m.find()) {
                    if (m.end() <= m.start()) continue;
                    String rk = (keyPrefix == null ? "" : keyPrefix) + ":" + m.start() + ":" + m.end();
                    boolean shown = revealed != null && revealed.contains(rk);
                    if (!shown) {
                        for (int i = m.start(); i < m.end() && i < n; i++) hide[i] = true;
                        any = true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (!any) return input;
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(hide[i] ? '\u2588' : input.charAt(i));
        return sb.toString();
    }

    public static String firstHiddenSpoilerKey(String input, String rules, String keyPrefix, java.util.Set<String> revealed) {
        if (input == null || rules == null) return null;
        for (String raw : rules.split("[,\n;]+")) {
            String kw = raw.trim();
            if (kw.isEmpty()) continue;
            try {
                java.util.regex.Pattern p = java.util.regex.Pattern.compile(
                        "(?i)(?<![\\p{L}\\p{N}_])" + java.util.regex.Pattern.quote(kw) + "(?![\\p{L}\\p{N}_])");
                java.util.regex.Matcher m = p.matcher(input);
                while (m.find()) {
                    String rk = (keyPrefix == null ? "" : keyPrefix) + ":" + m.start() + ":" + m.end();
                    if (revealed == null || !revealed.contains(rk)) return rk;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static String maskPreview(String preview) {
        try {
            String rules = Prefs.getString(Prefs.BC_SPOILER_WORDS, "");
            if (rules == null || rules.trim().isEmpty() || preview == null) return preview;
            return maskSpoilers(preview, rules, "preview", java.util.Collections.emptySet());
        } catch (Throwable ignored) {
            return preview;
        }
    }

    public static void applyRowSpoiler(View itemView, String conv, long orderKey, long messageId) {
        try {
            String rules = Prefs.getString(Prefs.BC_SPOILER_WORDS, "");
            if (rules == null || rules.trim().isEmpty()) return;
            View tv = itemView.findViewById(ID_TEXT_VIEW);
            if (!(tv instanceof TextView)) return;
            final TextView textView = (TextView) tv;
            String base = textView.getText() == null ? "" : textView.getText().toString();
            SPOILER_BASE.put(textView, base);
            applySpoilerWithBase(itemView, textView, base, rules, conv, orderKey, messageId);
        } catch (Throwable ignored) {
        }
    }

    private static void applySpoilerWithBase(final View itemView, final TextView textView, final String base,
                                             final String rules, final String conv, final long orderKey, final long messageId) {
        try {
            removeSpoilerButtons(itemView);
            final String prefix = DeletedItems.normalizeConv(conv) + ":" + orderKey + ":" + messageId;
            String key = firstHiddenSpoilerKey(base, rules, prefix, SPOILER_REVEALED);
            if (key == null) {
                textView.setText(base);
                return;
            }
            String masked = maskSpoilers(base, rules, prefix, SPOILER_REVEALED);
            textView.setText(masked);
            View parent = itemView.findViewById(ID_MESSAGE_CONTENT);
            if (!(parent instanceof ViewGroup)) return;
            final ViewGroup content = (ViewGroup) parent;
            TextView btn = BC.text(textView.getContext(), "Reveal spoiler", 11f, BC.accent(textView.getContext()), true);
            btn.setTag(TAG_SPOILER_BTN);
            btn.setPadding(0, 6, 0, 4);
            btn.setClickable(true);
            final String revealKey = key;
            btn.setOnClickListener(v -> {
                SPOILER_REVEALED.add(revealKey);
                applySpoilerWithBase(itemView, textView, base, rules, conv, orderKey, messageId);
            });
            content.addView(btn, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } catch (Throwable ignored) {
        }
    }

    private static void removeSpoilerButtons(View root) {
        try {
            if (TAG_SPOILER_BTN.equals(root.getTag())) {
                ViewGroup p = root.getParent() instanceof ViewGroup ? (ViewGroup) root.getParent() : null;
                if (p != null) p.removeView(root);
                return;
            }
            if (root instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) root;
                for (int i = g.getChildCount() - 1; i >= 0; i--) removeSpoilerButtons(g.getChildAt(i));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void showPinConfig(final Activity a) {
        final String[] ids = TOOL_IDS;
        String raw = Prefs.getString(Prefs.BC_PINNED_TOOLS, "");
        final boolean[] checked = new boolean[ids.length];
        if (raw != null) for (String p : raw.split(",")) {
            for (int i = 0; i < ids.length; i++) if (ids[i].equals(p.trim())) checked[i] = true;
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Pin up to two shortcuts"))
                .setMultiChoiceItems(TOOL_LABELS, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    StringBuilder sb = new StringBuilder();
                    int n = 0;
                    for (int i = 0; i < ids.length; i++) {
                        if (!checked[i]) continue;
                        if (n >= 2) break;
                        if (sb.length() > 0) sb.append(',');
                        sb.append(ids[i]);
                        n++;
                    }
                    Prefs.setString(Prefs.BC_PINNED_TOOLS, sb.toString());
                    Toast.makeText(a, n + Loc.t(" shortcut(s) pinned"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    private static void showDetails(Activity a, Snapshot s) {
        String sent = preciseTime(s.createdAt);
        StringBuilder sb = new StringBuilder();
        sb.append("Sent: ").append(sent == null ? "Unavailable" : sent).append('\n');
        if (s.edited) {
            sb.append("Edited: unavailable precision (edited marker present)\n");
        } else {
            sb.append("Edited: no\n");
        }
        sb.append("Message id: ").append(s.messageId == 0L ? "unavailable" : Long.toString(s.messageId)).append('\n');
        sb.append("Conversation: ").append(s.conv == null || s.conv.isEmpty() ? "unavailable" : s.conv);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Message details"))
                .setMessage(sb.toString())
                .setPositiveButton(Loc.t("Close"), null).show();
    }

    private static void showSelect(final Activity a, final Snapshot s) {
        final TextView tv = new TextView(a);
        tv.setText(s.text);
        tv.setTextIsSelectable(true);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        tv.setTextColor(BC.text());
        tv.setPadding(32, 24, 32, 24);
        ScrollView sc = new ScrollView(a);
        sc.addView(tv);
        AlertDialog d = new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Select part of message"))
                .setView(sc)
                .setPositiveButton(Loc.t("Copy selection"), null)
                .setNeutralButton(Loc.t("Quote in draft"), null)
                .setNegativeButton(Loc.t("Cancel"), null)
                .create();
        d.show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int st = tv.getSelectionStart(), en = tv.getSelectionEnd();
            if (st < 0 || en < 0 || st == en) {
                Toast.makeText(a, Loc.t("Drag the selection handles first"), Toast.LENGTH_SHORT).show();
                return;
            }
            String picked = safeSelection(tv.getText().toString(), Math.min(st, en), Math.max(st, en));
            copy(a, picked);
            Toast.makeText(a, Loc.t("Selected text copied"), Toast.LENGTH_SHORT).show();
            d.dismiss();
        });
        d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            int st = tv.getSelectionStart(), en = tv.getSelectionEnd();
            String picked = (st < 0 || en < 0 || st == en) ? tv.getText().toString()
                    : safeSelection(tv.getText().toString(), Math.min(st, en), Math.max(st, en));
            copy(a, "> " + picked.replace("\n", "\n> "));
            Toast.makeText(a, Loc.t("Quoted in clipboard \u2014 paste into the draft"), Toast.LENGTH_LONG).show();
            d.dismiss();
        });
    }

    private static void showCodeBlocks(final Activity a, final Snapshot s) {
        final List<String> blocks = extractCodeBlocks(s.text);
        if (blocks.isEmpty()) {
            Toast.makeText(a, Loc.t("No fenced code block in this message"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (blocks.size() == 1) {
            copy(a, blocks.get(0));
            Toast.makeText(a, Loc.t("Code block copied"), Toast.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[blocks.size()];
        for (int i = 0; i < blocks.size(); i++) {
            String first = blocks.get(i).split("\n", 2)[0].trim();
            labels[i] = "Block " + (i + 1) + ": " + (first.length() > 36 ? first.substring(0, 36) + "\u2026" : first);
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Choose a code block"))
                .setItems(labels, (d, which) -> {
                    copy(a, blocks.get(which));
                    Toast.makeText(a, Loc.t("Code block copied"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    private static void showQuoteCard(final Activity a, final Snapshot s) {
        LinearLayout box = BC.vertical(a);
        box.setPadding(28, 20, 28, 12);
        TextView preview = BC.text(a, quoteText(s, false), 14f, BC.text());
        preview.setTypeface(Typeface.MONOSPACE);
        preview.setBackground(BC.round(BC.cardAlt(), BC.dpf(a, 12f)));
        preview.setPadding(24, 18, 24, 18);
        box.addView(preview, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        CheckBox author = new CheckBox(a);
        author.setText(Loc.t("Show author attribution"));
        author.setChecked(false);
        author.setTextColor(BC.dim());
        box.addView(author, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 10, 0, 0));
        author.setOnCheckedChangeListener((v, checked) -> preview.setText(quoteText(s, checked)));
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Quote card preview"))
                .setView(box)
                .setPositiveButton(Loc.t("Share\u2026"), (d, w) -> {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TEXT, quoteText(s, author.isChecked()));
                    try {
                        a.startActivity(Intent.createChooser(i, "Share quote"));
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private static void showBookmarkTag(final Activity a, final Snapshot s) {
        final EditText input = new EditText(a);
        input.setHint(Loc.t("Optional tag"));
        input.setSingleLine(true);
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.dim());
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Bookmark message"))
                .setView(input)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    boolean ok = addBookmark(s, input.getText().toString());
                    Toast.makeText(a, ok ? Loc.t("Bookmarked locally") : Loc.t("Could not bookmark"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    private static void showBookmarks(final Activity a) {
        final LinearLayout box = BC.vertical(a);
        final EditText search = new EditText(a);
        search.setHint(Loc.t("Search tag, text or conversation"));
        search.setSingleLine(true);
        search.setTextColor(BC.text());
        search.setHintTextColor(BC.dim());
        box.addView(search, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final LinearLayout list = BC.vertical(a);
        ScrollView sc = new ScrollView(a);
        sc.addView(list);
        box.addView(sc, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, 320));
        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            list.removeAllViews();
            JSONArray arr = searchBookmarks(search.getText().toString());
            if (arr.length() == 0) {
                list.addView(BC.text(a, "No bookmarks match", 13f, BC.dim()));
                return;
            }
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id", "");
                String tag = o.optString("tag", "");
                String text = o.optString("text", "");
                boolean available = text != null && !text.trim().isEmpty();
                LinearLayout row = BC.horizontal(a);
                row.setPadding(0, 10, 0, 10);
                LinearLayout col = BC.vertical(a);
                col.addView(BC.text(a, (tag.isEmpty() ? "Untagged" : tag) + " \u00b7 " + (available ? "available locally" : "unavailable"), 13f, BC.text(), true));
                String snippet = text.replace('\n', ' ');
                if (snippet.length() > 80) snippet = snippet.substring(0, 80) + "\u2026";
                col.addView(BC.text(a, snippet.isEmpty() ? "(no stored body)" : snippet, 11.5f, BC.dim()));
                row.addView(col, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                Button rm = new Button(a);
                rm.setText(Loc.t("Remove"));
                rm.setTextSize(11f);
                rm.setOnClickListener(v -> {
                    removeBookmark(id);
                    if (refresh[0] != null) refresh[0].run();
                });
                row.addView(rm);
                list.addView(row);
            }
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { if (refresh[0] != null) refresh[0].run(); }
        });
        refresh[0].run();
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Bookmarks"))
                .setView(box)
                .setPositiveButton(Loc.t("Close"), null).show();
    }

    private static void copy(Context c, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("ChapChap", text));
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ self-test

    public static String runSelfTest(Context c) {
        StringBuilder sb = new StringBuilder();
        int pass = 0, fail = 0;
        String old = Prefs.getString(Prefs.BC_BOOKMARKS, "[]");
        String oldPins = Prefs.getString(Prefs.BC_PINNED_TOOLS, "");
        String oldRem = Prefs.getString(Prefs.BC_REMINDERS, "[]");
        String oldSpoiler = Prefs.getString(Prefs.BC_SPOILER_WORDS, "");
        try {
            String t = preciseTime(1_765_000_000_000L);
            boolean timeOk = t != null && t.matches(".*\\d{2}:\\d{2}:\\d{2} .*");
            sb.append(line(timeOk, "precise_timestamp_seconds_zone")); if (timeOk) pass++; else fail++;
            boolean omit = preciseTime(0L) == null;
            sb.append(line(omit, "unavailable_precision_omitted")); if (omit) pass++; else fail++;

            String code = "hello\n```java\n    int x = 42;\n    int y = x + 1;\n```\nmid\n```\nline two\n```\nbye";
            List<String> blocks = extractCodeBlocks(code);
            boolean codeOk = blocks.size() == 2 && blocks.get(0).equals("    int x = 42;\n    int y = x + 1;") && blocks.get(1).equals("line two");
            sb.append(line(codeOk, "code_blocks_indent_preserved")); if (codeOk) pass++; else fail++;

            Snapshot s = new Snapshot();
            s.sender = "Wynie";
            s.text = "hello world";
            s.orderKey = 1;
            s.messageId = 2;
            s.conv = "selftest";
            boolean quoteHidden = quoteText(s, false).equals("> hello world") && !quoteText(s, false).contains("Wynie");
            boolean quoteShown = quoteText(s, true).contains("Wynie");
            sb.append(line(quoteHidden && quoteShown, "quote_identity_hidden_by_default")); if (quoteHidden && quoteShown) pass++; else fail++;

            String emoji = "hi \uD83D\uDE00 there";
            String sel = safeSelection(emoji, 4, 4); // inside surrogate pair
            boolean emojiOk = sel.isEmpty() || (!sel.contains("\uFFFD") && Character.codePointCount(sel, 0, sel.length()) == 1);
            String sel2 = safeSelection(emoji, 4, 5);
            emojiOk = emojiOk && sel2.equals("\uD83D\uDE00");
            sb.append(line(emojiOk, "selection_keeps_emoji_cluster")); if (emojiOk) pass++; else fail++;

            Prefs.setString(Prefs.BC_BOOKMARKS, "[]");
            s.text = "bookmark me alpha";
            boolean added = addBookmark(s, "alpha");
            JSONArray found = searchBookmarks("alpha");
            boolean searched = found.length() == 1;
            boolean removed = removeBookmark(found.optJSONObject(0).optString("id", ""));
            boolean gone = bookmarks().length() == 0;
            boolean bookOk = added && searched && removed && gone;
            sb.append(line(bookOk, "bookmark_add_search_remove")); if (bookOk) pass++; else fail++;

            if (c != null) {
                View card = buildQuotePreviewForTest(c, s);
                boolean built = card != null;
                sb.append(line(built, "quote_preview_builds")); if (built) pass++; else fail++;
            }

            // BC11: two pinned shortcuts first, remaining grouped, no duplicate ids.
            Prefs.setString(Prefs.BC_PINNED_TOOLS, "reactions,details,bogus");
            List<String> ordered = orderedToolIds();
            boolean pinOk = ordered.size() == TOOL_IDS.length && ordered.get(0).equals("reactions")
                    && ordered.get(1).equals("details")
                    && new java.util.HashSet<>(ordered).size() == ordered.size();
            sb.append(line(pinOk, "organized_actions_pin_two_no_duplicates")); if (pinOk) pass++; else fail++;

            // BC12: reactions group by emoji without adding anything.
            List<String> rr = new ArrayList<>();
            rr.add("\uD83D\uDE02|aa");
            rr.add("\uD83D\uDE02|bb");
            rr.add("\u2764\uFE0F|cc");
            Map<String, List<String>> groups = groupReactions(rr);
            boolean reactOk = groups.size() == 2 && groups.get("\uD83D\uDE02").size() == 2
                    && groups.get("\u2764\uFE0F").size() == 1;
            sb.append(line(reactOk, "reaction_groups_filter_read_only")); if (reactOk) pass++; else fail++;

            // BC05: schedule arithmetic, one reminder per message key (replace), cancel.
            long now = 1_765_000_000_000L;
            boolean times = MessageReminders.computeAt(now, MessageReminders.OPT_15M, 0) == now + 900_000L
                    && MessageReminders.computeAt(now, MessageReminders.OPT_1H, 0) == now + 3_600_000L
                    && MessageReminders.computeAt(now, MessageReminders.OPT_3H, 0) == now + 10_800_000L
                    && MessageReminders.computeAt(now, MessageReminders.OPT_CUSTOM, 7) == now + 420_000L;
            Prefs.setString(Prefs.BC_REMINDERS, "[]");
            Snapshot rs = new Snapshot();
            rs.conv = "selftest-rem"; rs.orderKey = 5; rs.messageId = 6; rs.text = "remind test";
            boolean s1 = MessageReminders.schedule(null, rs, now + 1000L);
            boolean s2 = MessageReminders.schedule(null, rs, now + 2000L);
            JSONArray rem = MessageReminders.all();
            boolean replaced = s1 && s2 && rem.length() == 1 && rem.optJSONObject(0).optLong("at") == now + 2000L;
            boolean cancelled = MessageReminders.cancel(null, rs) && MessageReminders.all().length() == 0;
            boolean remOk = times && replaced && cancelled;
            sb.append(line(remOk, "reminder_times_replace_cancel")); if (remOk) pass++; else fail++;

            // BC06: whole-word/phrase highlights, muted thread untouched.
            CharSequence hid = applyKeywordHighlights("hello world streak restreak", "streak,hello world", "convA", "", 0x33FFD54F);
            boolean spansOk = hid instanceof Spanned && ((Spanned) hid).getSpans(0, hid.length(), KeywordSpan.class).length == 2;
            CharSequence mutedOut = applyKeywordHighlights("streak", "streak", "convA", "convA", 0x33FFD54F);
            boolean kwOk = spansOk && mutedOut.toString().equals("streak") && !(mutedOut instanceof Spanned);
            sb.append(line(kwOk, "keyword_whole_word_phrase_mute")); if (kwOk) pass++; else fail++;

            // BC07: spoiler masks both occurrences, reveals one occurrence at a time, maskPreview masks all.
            Prefs.setString(Prefs.BC_SPOILER_WORDS, "secret");
            String orig = "secret plan and secret note";
            String pre = "convS:1:2";
            String masked = maskSpoilers(orig, "secret", pre, java.util.Collections.emptySet());
            String firstKey = firstHiddenSpoilerKey(orig, "secret", pre, java.util.Collections.emptySet());
            java.util.Set<String> revealed = new java.util.HashSet<>();
            if (firstKey != null) revealed.add(firstKey);
            String oneShown = maskSpoilers(orig, "secret", pre, revealed);
            boolean spoilerOk = masked.equals("\u2588\u2588\u2588\u2588\u2588\u2588 plan and \u2588\u2588\u2588\u2588\u2588\u2588 note")
                    && oneShown.startsWith("secret plan and \u2588\u2588\u2588\u2588\u2588\u2588 note")
                    && maskPreview("secret plan").indexOf("secret") < 0;
            sb.append(line(spoilerOk, "spoiler_mask_reveal_one_occurrence")); if (spoilerOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append(line(false, "selftest_exception_" + e.getClass().getSimpleName()));
            fail++;
        } finally {
            try { Prefs.setString(Prefs.BC_BOOKMARKS, old == null ? "[]" : old); } catch (Throwable ignored) {}
            try { Prefs.setString(Prefs.BC_PINNED_TOOLS, oldPins == null ? "" : oldPins); } catch (Throwable ignored) {}
            try { Prefs.setString(Prefs.BC_REMINDERS, oldRem == null ? "[]" : oldRem); } catch (Throwable ignored) {}
            try { Prefs.setString(Prefs.BC_SPOILER_WORDS, oldSpoiler == null ? "" : oldSpoiler); } catch (Throwable ignored) {}
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }

    private static View buildQuotePreviewForTest(Context c, Snapshot s) {
        try {
            TextView tv = BC.text(c, quoteText(s, false), 14f, BC.text());
            return tv;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String line(boolean ok, String name) {
        return (ok ? "PASS " : "FAIL ") + name + "\n";
    }
}
