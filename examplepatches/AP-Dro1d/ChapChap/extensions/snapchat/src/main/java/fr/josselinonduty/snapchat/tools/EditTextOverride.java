package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/**
 * Composer integration on Snapchat's real InputBarEditText:
 *  - BC16 persistent drafts per account + conversation (text, selection, reply context untouched)
 *  - BC17 live character counter (derived from real LengthFilter max when present, never invented)
 *  - BC18 expanded writing mode (more lines/height; cursor/selection preserved)
 * Plus the older edit_text_override length-cap/multiline option. No send path is touched.
 */
public final class EditTextOverride {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> current;
    private static boolean scheduled = false;
    private static volatile String currentConv = "";
    private static final Map<EditText, State> STATES = new WeakHashMap<>();
    private static WeakReference<EditText> LAST_EDIT;
    private static String[] LAST_UNDO; // {text, selStart, selEnd}
    private static WeakReference<EditText> LAST_UNDO_EDIT;

    private static final class State {
        TextWatcher watcher;
        ViewGroup counterParent;
        TextView counter;
        LinearLayout quickBar;
        boolean restoring;
        boolean expanded;
        int origSingleLine = -1;
        int origMaxLines;
        int origMinLines;
        int origHeight;
    }

    private EditTextOverride() {}

    public static void noteConversation(String conv) {
        if (conv != null && !conv.trim().isEmpty()) {
            currentConv = DeletedItems.normalizeConv(conv);
            try { RecentChatSwitcher.recordOpen(currentConv); } catch (Throwable ignored) {}
        }
    }

    public static void attach(Activity activity) {
        if (activity == null) return;
        current = new WeakReference<>(activity);
        if (!scheduled) {
            scheduled = true;
            MAIN.postDelayed(tick, 450L);
        }
    }

    private static final Runnable tick = new Runnable() {
        @Override
        public void run() {
            scheduled = false;
            try {
                Activity a = current == null ? null : current.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) return;
                if (a.getWindow() != null) apply(a.getWindow().getDecorView());
                try {
                    ViewInspector.tick(a.getWindow() == null ? null : a.getWindow().getDecorView());
                } catch (Throwable ignored) {
                }
                scheduled = true;
                MAIN.postDelayed(this, 550L);
            } catch (Throwable ignored) {
            }
        }
    };

    private static void apply(View v) {
        if (v == null) return;
        if (v instanceof EditText && v.getClass().getName().endsWith(".InputBarEditText")) {
            LAST_EDIT = new WeakReference<>((EditText) v);
            configure((EditText) v);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 100);
            for (int i = 0; i < n; i++) apply(g.getChildAt(i));
        }
    }

    private static void configure(final EditText edit) {
        try {
            // Legacy edit_text_override: remove length cap and allow multiline.
            if (Prefs.getBool(Prefs.EDIT_TEXT_OVERRIDE, false)) {
                InputFilter[] filters = edit.getFilters();
                boolean hasLength = false;
                if (filters != null) {
                    for (InputFilter f : filters) if (f instanceof InputFilter.LengthFilter) { hasLength = true; break; }
                }
                if (hasLength) {
                    java.util.ArrayList<InputFilter> kept = new java.util.ArrayList<>();
                    for (InputFilter f : filters) if (!(f instanceof InputFilter.LengthFilter)) kept.add(f);
                    edit.setFilters(kept.toArray(new InputFilter[0]));
                }
            }
            State st = STATES.get(edit);
            if (st == null) {
                st = new State();
                STATES.put(edit, st);
                final EditText fe = edit;
                final State fs = st;
                st.origMaxLines = edit.getMaxLines();
                st.origMinLines = edit.getMinLines();
                st.origHeight = edit.getLayoutParams() == null ? -2 : edit.getLayoutParams().height;
                st.watcher = new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                    @Override public void afterTextChanged(Editable s) {
                        if (fs.restoring) return;
                        String text = s == null ? "" : s.toString();
                        updateCounter(fe, fs, text);
                        saveDraft(fe, text, fe.getSelectionStart(), fe.getSelectionEnd());
                    }
                };
                edit.addTextChangedListener(st.watcher);
                // Restore an unsent draft for the active conversation if the composer is empty.
                String conv = currentConv;
                if (!conv.isEmpty() && edit.getText() != null && edit.getText().length() == 0) {
                    JSONObject d = getDraft(conv);
                    if (d != null && d.optString("text", "").length() > 0) {
                        st.restoring = true;
                        try {
                            edit.setText(d.optString("text", ""));
                            int len = edit.getText() == null ? 0 : edit.getText().length();
                            int a = Math.max(0, Math.min(len, d.optInt("selStart", len)));
                            int b = Math.max(0, Math.min(len, d.optInt("selEnd", len)));
                            edit.setSelection(Math.min(a, b), Math.max(a, b));
                        } catch (Throwable ignored) {
                        }
                        st.restoring = false;
                    }
                }
            }
            boolean counterOn = Prefs.getBool(Prefs.BC_CHAR_COUNTER, false);
            boolean expandOn = Prefs.getBool(Prefs.BC_EXPAND_WRITER, false);
            boolean multiline = Prefs.getBool(Prefs.EDIT_TEXT_OVERRIDE, false) || expandOn;
            if (expandOn) {
                if (st.origSingleLine < 0) st.origSingleLine = edit.getMaxLines() == 1 ? 1 : 0;
                if (edit.getMaxLines() < 12) edit.setMaxLines(12);
                if (edit.getMinLines() < 3) edit.setMinLines(3);
                if (edit.getMaxLines() == 1) edit.setSingleLine(false);
                ViewGroup.LayoutParams lp = edit.getLayoutParams();
                if (lp != null && lp.height >= 0 && lp.height < dp(edit.getContext(), 112)) {
                    lp.height = dp(edit.getContext(), 112);
                    edit.setLayoutParams(lp);
                }
                st.expanded = true;
            } else if (st.expanded) {
                edit.setMaxLines(Math.max(1, st.origMaxLines));
                edit.setMinLines(Math.max(0, st.origMinLines));
                ViewGroup.LayoutParams lp = edit.getLayoutParams();
                if (lp != null) { lp.height = st.origHeight; edit.setLayoutParams(lp); }
                if (st.origSingleLine == 1 && !multiline) edit.setSingleLine(true);
                st.expanded = false;
            }
            if (multiline && edit.getMaxLines() == 1 && !expandOn) {
                edit.setSingleLine(false);
                edit.setMaxLines(6);
                edit.setInputType((edit.getInputType() & InputType.TYPE_MASK_CLASS)
                        | InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            }
            if (counterOn) {
                if (st.counter == null) {
                    Context c = edit.getContext();
                    TextView tv = new TextView(c);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                    tv.setTextColor(BC.dim());
                    tv.setGravity(Gravity.END);
                    tv.setPadding(0, 0, dp(c, 8f), dp(c, 2f));
                    ViewGroup parent = edit.getParent() instanceof ViewGroup ? (ViewGroup) edit.getParent() : null;
                    if (parent != null) {
                        try { parent.addView(tv, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)); } catch (Throwable ignored) { }
                        st.counterParent = parent;
                        st.counter = tv;
                    }
                }
                if (st.counter != null) {
                    st.counter.setVisibility(View.VISIBLE);
                    updateCounter(edit, st, edit.getText() == null ? "" : edit.getText().toString());
                }
            } else if (st.counter != null) {
                st.counter.setVisibility(View.GONE);
            }
            boolean quickOn = Prefs.getBool(Prefs.BC_QUICK_BAR, false);
            if (quickOn && st.quickBar == null) attachQuickBar(edit, st);
            if (st.quickBar != null) {
                st.quickBar.setVisibility(quickOn ? View.VISIBLE : View.GONE);
                if (quickOn) { updateQuickBar(st); positionQuickBar(edit, st); }
            }
        } catch (Throwable ignored) {
        }
    }

    private static Activity activityOf(Context c) {
        Context cur = c;
        while (cur instanceof ContextWrapper) {
            if (cur instanceof Activity) return (Activity) cur;
            Context base = ((ContextWrapper) cur).getBaseContext();
            if (base == null || base == cur) break;
            cur = base;
        }
        return null;
    }

    public static String[] quickBarActions() {
        return new String[]{"Snippet", "Time", "Translate", "Count"};
    }

    public static boolean quickBarCollapsed() {
        return Prefs.getBool(Prefs.BC_QUICK_BAR_COLLAPSED, false);
    }

    public static boolean toggleCollapsed(boolean current) {
        boolean next = !current;
        Prefs.setBool(Prefs.BC_QUICK_BAR_COLLAPSED, next);
        return next;
    }

    /** BC15 pure insert helper preserving text around the selection/caret. */
    public static String insertAtCaretText(String source, int selStart, int selEnd, String insert) {
        String src = source == null ? "" : source;
        String ins = insert == null ? "" : insert;
        int a = Math.max(0, Math.min(src.length(), selStart));
        int b = Math.max(0, Math.min(src.length(), selEnd));
        if (a > b) { int t = a; a = b; b = t; }
        return src.substring(0, a) + ins + src.substring(b);
    }

    private static void insertIntoEdit(EditText e, String insert) {
        try {
            String src = e.getText() == null ? "" : e.getText().toString();
            int a = e.getSelectionStart(), b = e.getSelectionEnd();
            if (a < 0) a = src.length();
            if (b < 0) b = a;
            String next = insertAtCaretText(src, a, b, insert);
            int lo = Math.min(a, b);
            e.setText(next);
            e.setSelection(Math.min(next.length(), lo + insert.length()));
        } catch (Throwable ignored) {
        }
    }

    private static void attachQuickBar(final EditText edit, final State st) {
        try {
            final Context c = edit.getContext();
            LinearLayout bar = new LinearLayout(c);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setBackground(BC.round(BC.chip(), BC.dpf(c, 10f), BC.stroke(), BC.dpf(c, 1f)));
            bar.setPadding(dp(c, 6f), dp(c, 2f), dp(c, 6f), dp(c, 2f));
            bar.setContentDescription(Loc.t("Composer quick bar"));
            TextView toggle = new TextView(c);
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            toggle.setTextColor(BC.text());
            toggle.setPadding(dp(c, 6f), dp(c, 4f), dp(c, 6f), dp(c, 4f));
            toggle.setClickable(true);
            toggle.setOnClickListener(v -> {
                boolean next = toggleCollapsed(quickBarCollapsed());
                updateQuickBar(st);
                Toast.makeText(c, next ? Loc.t("Quick bar collapsed") : Loc.t("Quick bar expanded"), Toast.LENGTH_SHORT).show();
            });
            bar.addView(toggle);
            String[] actions = quickBarActions();
            for (final String label : actions) {
                TextView btn = new TextView(c);
                btn.setText(label);
                btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                btn.setTextColor(BC.accent(c));
                btn.setPadding(dp(c, 8f), dp(c, 4f), dp(c, 8f), dp(c, 4f));
                btn.setClickable(true);
                btn.setContentDescription(Loc.t("Quick bar ") + label);
                btn.setOnClickListener(v -> onQuickBarAction(edit, label));
                bar.addView(btn);
            }
            View rootView = edit.getRootView();
            if (!(rootView instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) rootView;
            try {
                bar.setElevation(dp(c, 4f));
                root.addView(bar, new android.widget.FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.START));
            } catch (Throwable ignored) {
                return;
            }
            st.quickBar = bar;
            updateQuickBar(st);
            final EditText fe = edit;
            final State fs = st;
            bar.post(() -> positionQuickBar(fe, fs));
        } catch (Throwable ignored) {
        }
    }

    private static void positionQuickBar(EditText edit, State st) {
        try {
            if (edit == null || st == null || st.quickBar == null || st.quickBar.getParent() == null) return;
            View bar = st.quickBar;
            if (bar.getVisibility() != View.VISIBLE) return;
            int h = bar.getHeight();
            int w = bar.getWidth();
            if (h <= 0 || w <= 0) return;
            int[] ev = new int[2];
            edit.getLocationInWindow(ev);
            View root = (View) bar.getParent();
            int[] rv = new int[2];
            root.getLocationInWindow(rv);
            int margin = dp(edit.getContext(), 8f);
            int x = Math.max(margin, Math.min(ev[0], root.getWidth() - w - margin));
            int y = Math.max(margin, ev[1] - h - dp(edit.getContext(), 6f));
            bar.setX(x - rv[0]);
            bar.setY(y - rv[1]);
        } catch (Throwable ignored) {
        }
    }

    private static void updateQuickBar(State st) {
        try {
            if (st == null || st.quickBar == null) return;
            boolean collapsed = quickBarCollapsed();
            View first = st.quickBar.getChildAt(0);
            if (first instanceof TextView) {
                TextView toggle = (TextView) first;
                toggle.setText(collapsed ? Loc.t("\u25B8 Quick bar") : Loc.t("\u25BE Quick bar"));
                toggle.setContentDescription(collapsed ? Loc.t("Expand composer quick bar") : Loc.t("Collapse composer quick bar"));
            }
            for (int i = 1; i < st.quickBar.getChildCount(); i++) {
                st.quickBar.getChildAt(i).setVisibility(collapsed ? View.GONE : View.VISIBLE);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void onQuickBarAction(EditText edit, String action) {
        try {
            if ("Snippet".equals(action)) {
                String[] replies = quickReplies();
                String snip = replies.length > 0 ? replies[0] : "On my way!";
                insertIntoEdit(edit, snip);
                Toast.makeText(edit.getContext(), Loc.t("Snippet inserted (unsent)"), Toast.LENGTH_SHORT).show();
            } else if ("Time".equals(action)) {
                String time = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(new java.util.Date());
                insertIntoEdit(edit, time);
            } else if ("Translate".equals(action)) {
                Activity a = activityOf(edit.getContext());
                if (a != null) translateDraft(a, edit);
            } else if ("Count".equals(action)) {
                boolean next = !Prefs.getBool(Prefs.BC_CHAR_COUNTER, false);
                Prefs.setBool(Prefs.BC_CHAR_COUNTER, next);
                configure(edit);
                Toast.makeText(edit.getContext(), next ? Loc.t("Character counter on") : Loc.t("Character counter off"), Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void translateDraft(final Activity a, final EditText edit) {
        if (a == null || edit == null) return;
        final String original = edit.getText() == null ? "" : edit.getText().toString();
        if (original.trim().isEmpty()) {
            Toast.makeText(a, Loc.t("Write a draft first"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!DraftTranslator.canTranslate(Prefs.getBool(Prefs.BC_TRANSLATE_CONSENT, false))) {
            new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("External translation consent"))
                    .setMessage(Loc.t("Send this draft to an external translation service (api.mymemory.translated.net)? ")
                            + Loc.t("URLs and @handles are masked before sending. The translation is shown first; the draft is only replaced if you tap Replace, and nothing is sent to chat."))
                    .setPositiveButton(Loc.t("Allow and translate"), (d, w) -> {
                        Prefs.setBool(Prefs.BC_TRANSLATE_CONSENT, true);
                        chooseTranslateLanguage(a, edit);
                    })
                    .setNegativeButton(Loc.t("Cancel"), null)
                    .show();
            return;
        }
        chooseTranslateLanguage(a, edit);
    }

    private static void chooseTranslateLanguage(final Activity a, final EditText edit) {
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Translate draft to"))
                .setItems(DraftTranslator.LANG_LABELS, (d, which) -> runTranslate(a, edit, DraftTranslator.LANGS[which]))
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private static void runTranslate(final Activity a, final EditText edit, final String lang) {
        final String original = edit.getText() == null ? "" : edit.getText().toString();
        Toast.makeText(a, Loc.t("Translating ") + DraftTranslator.labelFor(lang) + Loc.t("\u2026"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            DraftTranslator.Masked masked = DraftTranslator.mask(original);
            String raw = DraftTranslator.translateRemote(masked.masked, "en", lang);
            final String restored = DraftTranslator.restoreTokens(raw, masked.tokens);
            a.runOnUiThread(() -> {
                if (restored == null) {
                    new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Translation unavailable"))
                            .setMessage(Loc.t("The external translation failed or dropped a handle/URL. The draft is unchanged."))
                            .setPositiveButton(Loc.t("Close"), null)
                            .show();
                    return;
                }
                new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(Loc.t("Translate draft"))
                        .setMessage(Loc.t("Original:\n") + original + Loc.t("\n\n") + DraftTranslator.labelFor(lang) + Loc.t(" translation:\n") + restored)
                        .setPositiveButton(Loc.t("Replace"), (d, w) -> {
                            try {
                                stageUndo(edit);
                                edit.setText(restored);
                                edit.setSelection(restored.length());
                                Toast.makeText(a, Loc.t("Draft replaced (unsent; Undo available)"), Toast.LENGTH_SHORT).show();
                            } catch (Throwable ignored) {
                            }
                        })
                        .setNegativeButton(Loc.t("Cancel"), null)
                        .show();
            });
        }, "SnapTweaksTranslate").start();
    }

    public static void showDraftAssistant(final Activity a, final EditText edit) {
        if (a == null || edit == null) return;
        final String original = edit.getText() == null ? "" : edit.getText().toString();
        if (original.trim().isEmpty()) {
            Toast.makeText(a, Loc.t("Write a draft first"), Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Local draft assistant (offline rules)"))
                .setItems(DraftAssistant.MODES, (d, which) -> {
                    final String result = DraftAssistant.apply(original, which);
                    if (result.equals(original)) {
                        Toast.makeText(a, Loc.t("No change suggested"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Draft assistant \u00b7 ") + DraftAssistant.MODES[which])
                            .setMessage(Loc.t("Original:\n") + original + Loc.t("\n\nSuggested:\n") + result)
                            .setPositiveButton(Loc.t("Replace"), (dd, ww) -> {
                                try {
                                    stageUndo(edit);
                                    edit.setText(result);
                                    edit.setSelection(result.length());
                                    Toast.makeText(a, Loc.t("Draft replaced (unsent; Undo available)"), Toast.LENGTH_SHORT).show();
                                } catch (Throwable ignored) {
                                }
                            })
                            .setNegativeButton(Loc.t("Cancel"), null)
                            .show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    public static void showAssistantSample(final Activity a) {
        if (a == null) return;
        EditText sample = new EditText(a);
        sample.setText(Loc.t("hey thanks, I am just really very happy gonna call u"));
        showDraftAssistant(a, sample);
    }

    public static void showTranslateSample(final Activity a) {
        if (a == null) return;
        EditText sample = new EditText(a);
        sample.setText(Loc.t("Hello @alice check https://example.com and say hi"));
        translateDraft(a, sample);
    }

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    private static void updateCounter(EditText edit, State st, String text) {
        try {
            if (st.counter == null) return;
            int count = countChars(text);
            int max = knownLimit(edit);
            String label = max > 0 ? (count + "/" + max) : (count + (count == 1 ? " character" : " characters"));
            st.counter.setText(label);
            st.counter.setContentDescription(Loc.t(label));
            if (max > 0) {
                int warnAt = (int) Math.ceil(max * 0.8);
                st.counter.setTextColor(count >= max ? BC.RED : (count >= warnAt ? BC.accent(edit.getContext()) : BC.dim()));
            } else {
                st.counter.setTextColor(BC.dim());
            }
        } catch (Throwable ignored) {
        }
    }

    /** Counts user-perceived characters (code points); never splits surrogate/emoji pairs. */
    public static int countChars(String text) {
        if (text == null || text.isEmpty()) return 0;
        return text.codePointCount(0, text.length());
    }

    private static int knownLimit(EditText edit) {
        try {
            InputFilter[] filters = edit.getFilters();
            if (filters == null) return 0;
            for (InputFilter f : filters) {
                if (f instanceof InputFilter.LengthFilter) {
                    int max = ((InputFilter.LengthFilter) f).getMax();
                    if (max > 0 && max < 1_000_000) return max;
                }
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    // ------------------------------------------------------------------ drafts (BC16)

    public static String draftStorageKey(String conv) {
        return DeletedItems.accountKey() + "|" + DeletedItems.normalizeConv(conv);
    }

    private static JSONObject draftsRoot() {
        try {
            String raw = Prefs.getString(Prefs.BC_DRAFTS, "{}");
            if (raw == null || raw.trim().isEmpty()) return new JSONObject();
            return new JSONObject(raw);
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    public static JSONObject getDraft(String conv) {
        try {
            if (conv == null || conv.trim().isEmpty()) return null;
            return draftsRoot().optJSONObject(draftStorageKey(conv));
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean putDraft(String conv, String text, int selStart, int selEnd) {
        try {
            if (conv == null || conv.trim().isEmpty()) return false;
            JSONObject root = draftsRoot();
            String key = draftStorageKey(conv);
            if (text == null || text.isEmpty()) {
                root.remove(key);
            } else {
                JSONObject d = new JSONObject();
                d.put("text", text);
                d.put("selStart", Math.max(0, selStart));
                d.put("selEnd", Math.max(0, selEnd));
                d.put("savedAt", System.currentTimeMillis());
                root.put(key, d);
            }
            Prefs.setString(Prefs.BC_DRAFTS, root.toString());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void saveDraft(EditText edit, String text, int selStart, int selEnd) {
        try {
            if (!Prefs.getBool(Prefs.BC_PERSISTENT_DRAFTS, false)) return;
            String conv = currentConv;
            if (conv.isEmpty()) return;
            putDraft(conv, text, selStart, selEnd);
        } catch (Throwable ignored) {
        }
    }

    public static void clearDraft(String conv) {
        try {
            JSONObject root = draftsRoot();
            root.remove(draftStorageKey(conv));
            Prefs.setString(Prefs.BC_DRAFTS, root.toString());
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ UI config + self-test

    // ------------------------------------------------------------------ BC19 quick replies

    public static String[] quickReplies() {
        try {
            org.json.JSONArray arr = new org.json.JSONArray(Prefs.getString(Prefs.BC_QUICK_REPLIES, "[]"));
            String[] out = new String[arr.length()];
            for (int i = 0; i < arr.length(); i++) out[i] = arr.optString(i, "");
            return out;
        } catch (Throwable ignored) {
            return new String[0];
        }
    }

    public static boolean saveQuickReplies(String[] items) {
        try {
            org.json.JSONArray arr = new org.json.JSONArray();
            if (items != null) for (String it : items) if (it != null && !it.trim().isEmpty()) arr.put(it.trim());
            Prefs.setString(Prefs.BC_QUICK_REPLIES, arr.toString());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean moveQuickReply(int from, int to) {
        try {
            String[] a = quickReplies();
            if (from < 0 || from >= a.length || to < 0 || to >= a.length) return false;
            String x = a[from];
            if (from < to) System.arraycopy(a, from + 1, a, from, to - from);
            else System.arraycopy(a, to, a, to + 1, from - to);
            a[to] = x;
            return saveQuickReplies(a);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Insert snippet at caret; returns {newText, newCaret}; leaves draft unsent (undo via BC21). */
    public static String[] insertSnippet(String source, int caret, String snippet) {
        String s = source == null ? "" : source;
        int c = Math.max(0, Math.min(caret, s.length()));
        String n = s.substring(0, c) + (snippet == null ? "" : snippet) + s.substring(c);
        return new String[]{n, Integer.toString(c + (snippet == null ? 0 : snippet.length()))};
    }

    // ------------------------------------------------------------------ BC20 macros and times

    public static java.util.Map<String, String> parseMacros(String raw) {
        java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            if (raw.trim().startsWith("{")) {
                JSONObject o = new JSONObject(raw);
                java.util.Iterator<String> it = o.keys();
                while (it.hasNext()) { String k = it.next(); out.put(k, o.optString(k, "")); }
            } else {
                for (String line : raw.split("[\n;]+")) {
                    int eq = line.indexOf('=');
                    if (eq <= 0) continue;
                    String key = line.substring(0, eq).trim();
                    if (key.isEmpty()) continue;
                    if (!key.startsWith(";") && !key.startsWith("${")) key = ";" + key;
                    out.put(key, line.substring(eq + 1));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /**
     * BC20: expands ${key}/;key macros plus ;date and ;time. Matches inside URLs or inline/fenced
     * code are left untouched. Deterministic for tests.
     */
    public static String expandMacros(String input, long nowMillis, java.util.Map<String, String> macros) {
        if (input == null || input.isEmpty()) return input;
        java.text.SimpleDateFormat date = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        java.text.SimpleDateFormat time = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.US);
        java.util.Date d = new java.util.Date(nowMillis);
        java.util.Map<String, String> all = new java.util.LinkedHashMap<>();
        if (macros != null) all.putAll(macros);
        all.put(";date", date.format(d));
        all.put(";time", time.format(d));
        StringBuilder out = new StringBuilder();
        boolean inFence = false;
        String[] lines = input.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        for (int li = 0; li < lines.length; li++) {
            if (li > 0) out.append('\n');
            String line = lines[li];
            if (line.trim().startsWith("```") || line.trim().startsWith("~~~")) { inFence = !inFence; out.append(line); continue; }
            if (inFence) { out.append(line); continue; }
            int i = 0;
            while (i < line.length()) {
                int tick = line.indexOf('`', i);
                int url = indexOfUrl(line, i);
                int codeEnd = tick >= 0 ? line.indexOf('`', tick + 1) : -1;
                if (codeEnd >= 0 && (url < 0 || tick < url)) {
                    out.append(line, i, codeEnd + 1);
                    i = codeEnd + 1;
                    continue;
                }
                int boundary = line.length();
                if (tick >= 0) boundary = Math.min(boundary, tick);
                if (url >= 0) boundary = Math.min(boundary, url);
                String chunk = line.substring(i, boundary);
                String expanded = chunk;
                for (java.util.Map.Entry<String, String> e : all.entrySet()) {
                    if (e.getKey() == null || e.getKey().isEmpty()) continue;
                    expanded = expanded.replace(e.getKey(), e.getValue() == null ? "" : e.getValue());
                }
                out.append(expanded);
                if (boundary >= line.length()) break;
                if (url >= 0 && url == boundary) {
                    int space = url;
                    while (space < line.length() && !Character.isWhitespace(line.charAt(space))) space++;
                    out.append(line, url, space);
                    i = space;
                } else {
                    out.append(line.charAt(boundary));
                    i = boundary + 1;
                }
            }
        }
        return out.toString();
    }

    private static int indexOfUrl(String line, int from) {
        String low = line.toLowerCase(java.util.Locale.US);
        int a = low.indexOf("http://", from), b = low.indexOf("https://", from);
        if (a < 0) return b;
        if (b < 0) return a;
        return Math.min(a, b);
    }

    // ------------------------------------------------------------------ BC21 transformations

    public static final int TX_UPPER = 1, TX_LOWER = 2, TX_TITLE = 3, TX_SENTENCE = 4, TX_SPACING = 5, TX_PUNCT = 6;

    public static String transformText(String input, int mode) {
        if (input == null) return "";
        switch (mode) {
            case TX_UPPER: return input.toUpperCase(java.util.Locale.ROOT);
            case TX_LOWER: return input.toLowerCase(java.util.Locale.ROOT);
            case TX_TITLE: {
                StringBuilder sb = new StringBuilder(); boolean start = true;
                for (int i = 0; i < input.length(); ) {
                    int cp = input.codePointAt(i);
                    if (Character.isLetter(cp)) {
                        sb.appendCodePoint(start ? Character.toUpperCase(cp) : Character.toLowerCase(cp));
                        start = false;
                    } else { sb.appendCodePoint(cp); start = !Character.isDigit(cp); }
                    i += Character.charCount(cp);
                }
                return sb.toString();
            }
            case TX_SENTENCE: {
                StringBuilder sb = new StringBuilder(); boolean start = true;
                for (int i = 0; i < input.length(); ) {
                    int cp = input.codePointAt(i);
                    if (Character.isLetter(cp)) {
                        sb.appendCodePoint(start ? Character.toUpperCase(cp) : cp);
                        start = false;
                    } else { sb.appendCodePoint(cp); if (cp == '.' || cp == '!' || cp == '?') start = true; }
                    i += Character.charCount(cp);
                }
                return sb.toString();
            }
            case TX_SPACING: return input.replaceAll("[ \\t]+", " ").replaceAll(" *\\n *", "\n").trim();
            case TX_PUNCT: return input.replaceAll("[ \\t]+([,.;:!?])", "$1").replaceAll("([,.;:!?])(?=[^\\s,.!?])", "$1 ");
            default: return input;
        }
    }

    public static boolean resolveEmoticonClash(boolean literalOn) {
        try {
            Prefs.setBool(Prefs.BC_LITERAL_EMOTICONS, literalOn);
            if (literalOn && Prefs.getBool(Prefs.EMOJI_EXPAND_SHORTCODES_SEND, false)) {
                Prefs.setBool(Prefs.EMOJI_EXPAND_SHORTCODES_SEND, false);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void showComposerExtras(final Activity a) {
        if (a == null) return;
        String[] items = {
                "Quick replies \u00b7 insert snippet at caret (BC19)",
                "Macros and times \u00b7 preview before insert (BC20)",
                "Text transformations \u00b7 preview + undo (BC21)",
                "Keep typed emoticons literal (BC23)",
                "Translate draft \u00b7 original + translation preview, handles/URLs kept (BC22)",
                "Draft assistant \u00b7 shorten/clarify/tone preview before insert (BC28)"
        };
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Composer extras"))
                .setItems(items, (d, which) -> {
                    if (which == 0) showQuickReplies(a);
                    else if (which == 1) showMacros(a);
                    else if (which == 2) showTransforms(a);
                    else if (which == 3) showLiteralEmoticons(a);
                    else if (which == 4) {
                        EditText e = activeEdit();
                        if (e == null || e.getText() == null || e.getText().toString().trim().isEmpty()) {
                            Toast.makeText(a, Loc.t("Open a chat composer with draft text first"), Toast.LENGTH_SHORT).show();
                        } else translateDraft(a, e);
                    } else {
                        EditText e = activeEdit();
                        if (e == null || e.getText() == null || e.getText().toString().trim().isEmpty()) {
                            Toast.makeText(a, Loc.t("Open a chat composer with draft text first"), Toast.LENGTH_SHORT).show();
                        } else showDraftAssistant(a, e);
                    }
                })
                .setNegativeButton(Loc.t("Close"), null).show();
    }

    private static EditText activeEdit() {
        return LAST_EDIT == null ? null : LAST_EDIT.get();
    }

    private static void showQuickReplies(final Activity a) {
        final LinearLayout box = BC.vertical(a);
        final EditText add = new EditText(a);
        add.setHint(Loc.t("New quick reply"));
        box.addView(add);
        final LinearLayout list = BC.vertical(a);
        final String[] current = quickReplies();
        final AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < current.length; i++) {
            final int idx = i;
            final String snip = current[i];
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView tv = BC.text(a, snip, 13f, BC.text());
            tv.setPadding(12, 12, 12, 12);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tv.setOnClickListener(v -> {
                EditText e = activeEdit();
                if (e == null) { Toast.makeText(a, Loc.t("Open a chat composer first"), Toast.LENGTH_SHORT).show(); return; }
                stageUndo(e);
                String[] res = insertSnippet(e.getText().toString(), e.getSelectionStart(), snip);
                e.setText(res[0]); e.setSelection(Integer.parseInt(res[1]));
                Toast.makeText(a, Loc.t("Inserted (unsent)"), Toast.LENGTH_SHORT).show();
            });
            row.addView(tv);
            Button up = new Button(a);
            up.setText(Loc.t("Up"));
            up.setEnabled(i > 0);
            up.setOnClickListener(v -> {
                if (moveQuickReply(idx, idx - 1) && holder[0] != null) { holder[0].dismiss(); showQuickReplies(a); }
            });
            row.addView(up);
            Button down = new Button(a);
            down.setText(Loc.t("Down"));
            down.setEnabled(i < current.length - 1);
            down.setOnClickListener(v -> {
                if (moveQuickReply(idx, idx + 1) && holder[0] != null) { holder[0].dismiss(); showQuickReplies(a); }
            });
            row.addView(down);
            list.addView(row);
        }
        box.addView(list);
        AlertDialog dlg = new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Quick replies"))
                .setView(box)
                .setPositiveButton(Loc.t("Add"), (d, w) -> {
                    String s = add.getText().toString().trim();
                    if (s.isEmpty()) return;
                    String[] old = quickReplies();
                    String[] next = java.util.Arrays.copyOf(old, old.length + 1);
                    next[old.length] = s;
                    saveQuickReplies(next);
                })
                .setNegativeButton(Loc.t("Close"), null)
                .create();
        holder[0] = dlg;
        dlg.show();
    }

    private static void showMacros(final Activity a) {
        final LinearLayout box = BC.vertical(a);
        final EditText input = new EditText(a);
        input.setHint(Loc.t(";omw=On my way!"));
        input.setText(Prefs.getString(Prefs.BC_MACROS, ""));
        box.addView(input);
        final TextView preview = BC.text(a, "", 12f, BC.dim());
        box.addView(preview);
        final EditText sample = new EditText(a);
        sample.setHint(Loc.t("Preview text"));
        box.addView(sample);
        Button prev = new Button(a);
        prev.setText(Loc.t("Preview"));
        prev.setOnClickListener(v -> preview.setText(expandMacros(sample.getText().toString(), System.currentTimeMillis(), parseMacros(input.getText().toString()))));
        box.addView(prev);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Macros and times"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.BC_MACROS, input.getText().toString().trim());
                    EditText e = activeEdit();
                    if (e != null && e.getText().length() > 0) {
                        String n = expandMacros(e.getText().toString(), System.currentTimeMillis(), parseMacros(input.getText().toString()));
                        if (!n.equals(e.getText().toString())) { stageUndo(e); e.setText(n); e.setSelection(n.length()); }
                    }
                    Toast.makeText(a, Loc.t("Macros saved and expanded in composer"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    private static void stageUndo(EditText e) {
        try {
            LAST_UNDO = new String[]{e.getText().toString(), Integer.toString(e.getSelectionStart()), Integer.toString(e.getSelectionEnd())};
            LAST_UNDO_EDIT = new WeakReference<>(e);
        } catch (Throwable ignored) {}
    }

    private static void showTransforms(final Activity a) {
        final EditText e = activeEdit();
        if (e == null) { Toast.makeText(a, Loc.t("Open a chat composer first"), Toast.LENGTH_SHORT).show(); return; }
        final int selS = e.getSelectionStart(), selE = e.getSelectionEnd();
        final boolean hasSel = selS >= 0 && selE >= 0 && selS != selE;
        final int start = hasSel ? Math.min(selS, selE) : 0;
        final int end = hasSel ? Math.max(selS, selE) : e.getText().length();
        final String src = e.getText().toString();
        final String picked = src.substring(start, end);
        String[] labels = {"UPPERCASE", "lowercase", "Title Case", "Sentence case", "Trim spacing", "Punctuation spacing", "Undo last transformation"};
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(hasSel ? Loc.t("Transform selected text") : Loc.t("Transform whole draft"))
                .setItems(labels, (d, which) -> {
                    if (which == 6) {
                        EditText ue = LAST_UNDO_EDIT == null ? null : LAST_UNDO_EDIT.get();
                        if (ue != null && LAST_UNDO != null) {
                            ue.setText(LAST_UNDO[0]);
                            int s = Math.min(ue.length(), Integer.parseInt(LAST_UNDO[1]));
                            int t = Math.min(ue.length(), Integer.parseInt(LAST_UNDO[2]));
                            ue.setSelection(Math.min(s, t), Math.max(s, t));
                            Toast.makeText(a, Loc.t("Transformation undone"), Toast.LENGTH_SHORT).show();
                        } else Toast.makeText(a, Loc.t("Nothing to undo"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    final String previewText = transformText(picked, which + 1);
                    new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Transformation preview"))
                            .setMessage(Loc.t(previewText))
                            .setPositiveButton(Loc.t("Apply"), (dd, ww) -> {
                                stageUndo(e);
                                String n = src.substring(0, start) + previewText + src.substring(end);
                                e.setText(n); e.setSelection(start + previewText.length());
                                Toast.makeText(a, Loc.t("Applied · Undo available in Composer extras"), Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton(Loc.t("Cancel"), null).show();
                })
                .setNegativeButton(Loc.t("Close"), null).show();
    }

    private static void showLiteralEmoticons(final Activity a) {
        final boolean cur = Prefs.getBool(Prefs.BC_LITERAL_EMOTICONS, false);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Keep typed emoticons literal"))
                .setMessage(Loc.t("When enabled, emoji shortcode expansion is turned off visibly to avoid a second conversion."))
                .setPositiveButton(cur ? Loc.t("Disable") : Loc.t("Enable"), (d, w) -> {
                    boolean clash = resolveEmoticonClash(!cur);
                    Toast.makeText(a, !cur ? (clash ? "Literal emoticons on; emoji expansion turned off" : "Literal emoticons on") : Loc.t("Literal emoticons off"), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    public static void showConfig(final Activity a) {
        if (a == null) return;
        final boolean[] vals = {
                Prefs.getBool(Prefs.BC_PERSISTENT_DRAFTS, false),
                Prefs.getBool(Prefs.BC_CHAR_COUNTER, false),
                Prefs.getBool(Prefs.BC_EXPAND_WRITER, false),
                Prefs.getBool(Prefs.BC_QUICK_BAR, false)
        };
        String[] labels = {
                "Persistent drafts (per account + conversation) \u2014 BC16",
                "Live character counter \u2014 BC17",
                "Expanded writing mode \u2014 BC18",
                "Composer quick bar \u2014 BC15"
        };
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Composer tools"))
                .setMultiChoiceItems(labels, vals, (d, which, isChecked) -> vals[which] = isChecked)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setBool(Prefs.BC_PERSISTENT_DRAFTS, vals[0]);
                    Prefs.setBool(Prefs.BC_CHAR_COUNTER, vals[1]);
                    Prefs.setBool(Prefs.BC_EXPAND_WRITER, vals[2]);
                    Prefs.setBool(Prefs.BC_QUICK_BAR, vals[3]);
                    Toast.makeText(a, Loc.t("Composer tools saved"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(Loc.t("Clear all drafts"), (d, w) -> {
                    Prefs.setString(Prefs.BC_DRAFTS, "{}");
                    Toast.makeText(a, Loc.t("Local drafts cleared (original chats untouched)"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String oldDrafts = Prefs.getString(Prefs.BC_DRAFTS, "{}");
        String oldConv = currentConv;
        try {
            Prefs.setString(Prefs.BC_DRAFTS, "{}");
            boolean saved = putDraft("convA", "hello draft", 2, 5);
            JSONObject got = getDraft("convA");
            boolean draftOk = saved && got != null && "hello draft".equals(got.optString("text", ""))
                    && got.optInt("selStart", -1) == 2 && got.optInt("selEnd", -1) == 5
                    && getDraft("convB") == null;
            sb.append(line(draftOk, "draft_save_restore_selection_scoped")); if (draftOk) pass++; else fail++;
            putDraft("convA", "", 0, 0);
            boolean cleared = getDraft("convA") == null;
            sb.append(line(cleared, "draft_cleared_only_own_key")); if (cleared) pass++; else fail++;
            int emojiCount = countChars("a\uD83D\uDE00b");
            boolean countOk = emojiCount == 3;
            sb.append(line(countOk, "char_counter_emoji_code_points")); if (countOk) pass++; else fail++;
            boolean config = Prefs.BC_PERSISTENT_DRAFTS.equals("bc_persistent_drafts")
                    && Prefs.BC_CHAR_COUNTER.equals("bc_char_counter")
                    && Prefs.BC_EXPAND_WRITER.equals("bc_expand_writer");
            sb.append(line(config, "composer_config_keys_stable")); if (config) pass++; else fail++;

            // BC19 quick replies: insert at caret leaves text unsent; reorder works.
            String oldQr = Prefs.getString(Prefs.BC_QUICK_REPLIES, "[]");
            saveQuickReplies(new String[]{"A", "B", "C"});
            String[] ins = insertSnippet("Hi  there", 3, "friend");
            boolean qrOk = ins[0].equals("Hi friend there") && ins[1].equals("9") && moveQuickReply(0, 2)
                    && quickReplies()[2].equals("A");
            sb.append(line(qrOk, "quick_replies_insert_reorder")); if (qrOk) pass++; else fail++;
            Prefs.setString(Prefs.BC_QUICK_REPLIES, oldQr == null ? "[]" : oldQr);

            // BC20 macros/date/time ignore URLs and inline/fenced code.
            java.util.Map<String, String> mac = new java.util.HashMap<>();
            mac.put(";omw", "On my way");
            String macroIn = ";omw https://x.test/;omw `;omw`\n```\n;omw\n```\n;date ;time";
            String macroOut = expandMacros(macroIn, 0L, mac);
            boolean macOk = macroOut.startsWith("On my way https://x.test/;omw `;omw`\n```\n;omw\n```\n")
                    && !macroOut.contains(";date") && !macroOut.contains(";time");
            sb.append(line(macOk, "macros_ignore_url_and_code")); if (macOk) pass++; else fail++;
            java.util.Map<String, String> parsedMac = parseMacros(";omw=On my way");
            String parsedOut = expandMacros(";omw hi ;date ;time", 0L, parsedMac);
            boolean pmOk = parsedMac.containsKey(";omw") && parsedOut.startsWith("On my way hi ") && !parsedOut.contains(";");
            sb.append(line(pmOk, "macros_parse_semicolon_key")); if (pmOk) pass++; else fail++;

            // BC21 transformations + exact undo source.
            String oldTx = "  hello   WORLD  !  ";
            String tx = transformText(oldTx, TX_UPPER);
            String trimmed = transformText(oldTx, TX_SPACING);
            boolean txOk = tx.equals("  HELLO   WORLD  !  ") && trimmed.equals("hello WORLD !")
                    && transformText("  hello   WORLD  !  ", TX_UPPER).equals(tx);
            sb.append(line(txOk, "text_transformation_exact_source")); if (txOk) pass++; else fail++;

            // BC23 literal emoticons resolves clash by turning off emoji expansion.
            boolean oldExp = Prefs.getBool(Prefs.EMOJI_EXPAND_SHORTCODES_SEND, false);
            Prefs.setBool(Prefs.EMOJI_EXPAND_SHORTCODES_SEND, true);
            boolean clash = resolveEmoticonClash(true);
            boolean litOk = clash && Prefs.getBool(Prefs.BC_LITERAL_EMOTICONS, false) && !Prefs.getBool(Prefs.EMOJI_EXPAND_SHORTCODES_SEND, false);
            sb.append(line(litOk, "literal_emoticons_clash_visible")); if (litOk) pass++; else fail++;
            Prefs.setBool(Prefs.EMOJI_EXPAND_SHORTCODES_SEND, oldExp);
            Prefs.setBool(Prefs.BC_LITERAL_EMOTICONS, false);

            // BC15 quick bar actions + remembered collapse state + caret insert.
            boolean oldCollapsed = Prefs.getBool(Prefs.BC_QUICK_BAR_COLLAPSED, false);
            String[] actions = quickBarActions();
            boolean actionsOk = actions.length == 4 && "Snippet".equals(actions[0]) && "Time".equals(actions[1])
                    && "Translate".equals(actions[2]) && "Count".equals(actions[3]);
            Prefs.setBool(Prefs.BC_QUICK_BAR_COLLAPSED, false);
            boolean collapsed1 = toggleCollapsed(false);
            boolean remembered = collapsed1 && quickBarCollapsed();
            boolean collapsed2 = toggleCollapsed(true);
            boolean remembered2 = !collapsed2 && !quickBarCollapsed();
            boolean insertOk = "Hi friend there".equals(insertAtCaretText("Hi  there", 3, 3, "friend"))
                    && "Hi new".equals(insertAtCaretText("Hi old", 3, 6, "new"));
            boolean quickOk = actionsOk && remembered && remembered2 && insertOk;
            sb.append(line(quickOk, "quick_bar_collapse_remembered_insert")); if (quickOk) pass++; else fail++;
            Prefs.setBool(Prefs.BC_QUICK_BAR_COLLAPSED, oldCollapsed);

            boolean trKeys = Prefs.BC_QUICK_BAR.equals("bc_quick_bar")
                    && Prefs.BC_QUICK_BAR_COLLAPSED.equals("bc_quick_bar_collapsed")
                    && Prefs.BC_TRANSLATE_CONSENT.equals("bc_translate_consent");
            sb.append(line(trKeys, "quick_bar_translate_pref_keys_stable")); if (trKeys) pass++; else fail++;
            boolean trUi = DraftTranslator.runSelfTest().contains("failed=0");
            sb.append(line(trUi, "draft_translate_helpers_compose")); if (trUi) pass++; else fail++;
            boolean daUi = DraftAssistant.runSelfTest().contains("failed=0");
            sb.append(line(daUi, "draft_assistant_helpers_compose")); if (daUi) pass++; else fail++;
        } catch (Throwable e) {
            sb.append(line(false, "composer_selftest_exception_" + e.getClass().getSimpleName()));
            fail++;
        } finally {
            try { Prefs.setString(Prefs.BC_DRAFTS, oldDrafts == null ? "{}" : oldDrafts); } catch (Throwable ignored) {}
            currentConv = oldConv;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }

    private static String line(boolean ok, String name) {
        return (ok ? "PASS " : "FAIL ") + name + "\n";
    }
}

