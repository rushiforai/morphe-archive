package app.morphe.extension.shared.diagnostics;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Material 3 Diagnostics & Log Viewer Dialog with live search, session picker, and sanitized export/share.
 */
public final class DiagnosticsDialog {

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final String[][] CHIP_DEFS = {
            {"ALL", "All"}, {"ERROR", "🚨 Errors & Crashes"}, {"WARN", "⚠️ Warnings"}, {"INFO", "ℹ️ Info"}, {"MORPHE", "🧩 Morphe"}
    };

    private interface SessionConsumer { void accept(SessionLogManager.SessionInfo session); }

    private DiagnosticsDialog() {}

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        float d = activity.getResources().getDisplayMetrics().density;
        Theme theme = Theme.get(activity);
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        Dialog dialog = isLarge ? new Dialog(activity) : new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        int fallbackStatusPx = MorpheUiPrimitives.resolveFallbackStatusBarHeight(activity, d);
        Window win = dialog.getWindow();
        if (win != null && !isLarge) {
            MorpheUiPrimitives.applyWindowChrome(win, theme);
            win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        LinearLayout root = MorpheUiPrimitives.col(activity);
        root.setLayoutParams(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setTag("no_avatar");
        if (isLarge) {
            root.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.surface, theme.cardBorder, (int) Math.max(1, d), 28 * d));
            MorpheUiPrimitives.clipToRoundedRect(root, 28 * d);
        } else {
            root.setBackgroundColor(theme.surface);
        }

        // 1. Top Bar
        int padH = MorpheUiPrimitives.dp(d, 16);
        LinearLayout topBar = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(activity),
                padH, isLarge ? MorpheUiPrimitives.dp(d, 12) : (fallbackStatusPx + MorpheUiPrimitives.dp(d, 8)),
                padH, MorpheUiPrimitives.dp(d, 8));
        if (!isLarge) {
            Drawable back = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
            if (back == null) back = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
            View btnBack = MorpheUiPrimitives.createHeaderIconButton(activity, back, d, theme, "Navigate back", dialog::dismiss);
            ((LinearLayout.LayoutParams) btnBack.getLayoutParams()).setMargins(MorpheUiPrimitives.dp(d, -8), 0, MorpheUiPrimitives.dp(d, 4), 0);
            topBar.addView(btnBack);
        } else {
            topBar.addView(MorpheUiPrimitives.iconWell(activity, d,
                    new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_LOGS, theme.primary), theme.surfaceContainer, 10f, 34, 20),
                    MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(MorpheUiPrimitives.dp(d, 34), MorpheUiPrimitives.dp(d, 34)),
                            0, 0, MorpheUiPrimitives.dp(d, 10), 0));
        }

        LinearLayout titleCol = MorpheUiPrimitives.col(activity);
        titleCol.addView(MorpheUiPrimitives.tv(activity, "Diagnostics & Logs", 17.5f, theme.textPrimary, true));
        titleCol.addView(MorpheUiPrimitives.tv(activity, "Inspection & Session Analyzer", 11.5f, theme.textSecondary, false));
        topBar.addView(titleCol, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (isLarge) {
            topBar.addView(MorpheUiPrimitives.createHeaderIconButton(activity,
                    new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary), d, theme, "Close", dialog::dismiss));
        }
        root.addView(topBar);

        // 2. Active Session Selector + Crash Warning Card
        LinearLayout sessionCard = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 12), MorpheUiPrimitives.dp(d, 8));
        sessionCard.setBackground(MorpheUiPrimitives.roundedDrawable(theme.surfaceContainer, 14 * d));
        sessionCard.setLayoutParams(MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                padH, MorpheUiPrimitives.dp(d, 4), padH, MorpheUiPrimitives.dp(d, 8)));
        sessionCard.addView(MorpheUiPrimitives.tv(activity, "Active Log Session", 11.5f, theme.primary, true));

        LinearLayout selectorBox = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(activity),
                MorpheUiPrimitives.dp(d, 12), MorpheUiPrimitives.dp(d, 9));
        selectorBox.setClickable(true); selectorBox.setFocusable(true);
        selectorBox.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.card, theme.cardBorder, (int) Math.max(1, d), 12 * d));
        TextView tvSession = MorpheUiPrimitives.tv(activity, "Select session...", 13f, theme.textPrimary, true);
        tvSession.setSingleLine(true); tvSession.setEllipsize(TextUtils.TruncateAt.END);
        selectorBox.addView(tvSession, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView ivChevron = new ImageView(activity);
        ivChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
        selectorBox.addView(ivChevron, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(MorpheUiPrimitives.dp(d, 16), MorpheUiPrimitives.dp(d, 16)),
                MorpheUiPrimitives.dp(d, 8), 0, 0, 0));
        sessionCard.addView(selectorBox, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 6), 0, 0));

        LinearLayout crashBanner = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 10), MorpheUiPrimitives.dp(d, 6));
        crashBanner.setBackground(MorpheUiPrimitives.roundedDrawable(theme.isDark ? 0x33BA1A1A : 0x22BA1A1A, 8 * d));
        crashBanner.setVisibility(View.GONE);
        TextView tvCrash = MorpheUiPrimitives.tv(activity, "", 11.5f, theme.isDark ? 0xFFFFB4AB : 0xFFBA1A1A, true);
        crashBanner.addView(tvCrash);
        sessionCard.addView(crashBanner, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 6), 0, 0));
        root.addView(sessionCard);

        // 3. Search Bar & Category Filter Chips
        LinearLayout filterBar = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity), padH, 0, padH, MorpheUiPrimitives.dp(d, 6));
        LinearLayout searchWrap = MorpheUiPrimitives.row(activity);
        searchWrap.setBackground(MorpheUiPrimitives.roundedDrawable(theme.searchInputBg, 14 * d));
        searchWrap.setLayoutParams(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, MorpheUiPrimitives.dp(d, 44)));

        ImageView ivSearch = new ImageView(activity);
        ivSearch.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_SEARCH, theme.textSecondary));
        int si = MorpheUiPrimitives.dp(d, 18);
        searchWrap.addView(ivSearch, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(si, si), MorpheUiPrimitives.dp(d, 12), 0, MorpheUiPrimitives.dp(d, 4), 0));

        EditText etSearch = new EditText(activity);
        etSearch.setHint("Search logs (e.g. backup, album, toolkit, exception)...");
        etSearch.setTextSize(13.5f); etSearch.setTextColor(theme.textPrimary); etSearch.setHintTextColor(theme.textSecondary);
        etSearch.setBackground(null); etSearch.setSingleLine(true); etSearch.setMaxLines(1);
        etSearch.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_FILTER);
        etSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        MorpheUiPrimitives.pad(etSearch, MorpheUiPrimitives.dp(d, 8), 0);
        searchWrap.addView(etSearch, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        ImageView btnClearSearch = new ImageView(activity);
        btnClearSearch.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary));
        btnClearSearch.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        MorpheUiPrimitives.pad(btnClearSearch, MorpheUiPrimitives.dp(d, 10), 0);
        btnClearSearch.setVisibility(View.GONE); btnClearSearch.setClickable(true); btnClearSearch.setFocusable(true);
        searchWrap.addView(btnClearSearch);
        filterBar.addView(searchWrap);

        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false); chipScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout chipRow = MorpheUiPrimitives.row(activity);
        chipScroll.addView(chipRow);
        String[] activeCat = {"ALL"};
        Runnable[] loadRef = new Runnable[1];
        TextView[] chipViews = new TextView[CHIP_DEFS.length];
        Runnable styleChips = () -> {
            for (int i = 0; i < CHIP_DEFS.length; i++) {
                boolean sel = CHIP_DEFS[i][0].equals(activeCat[0]);
                chipViews[i].setBackground(sel
                        ? MorpheUiPrimitives.roundedDrawable(theme.primary, 14 * d)
                        : MorpheUiPrimitives.outlinedDrawable(theme.surfaceContainer, theme.outline, 1, 14 * d));
                chipViews[i].setTextColor(sel ? theme.onPrimary : theme.textSecondary);
                chipViews[i].setTypeface(null, sel ? Typeface.BOLD : Typeface.NORMAL);
            }
        };
        for (int i = 0; i < CHIP_DEFS.length; i++) {
            final String key = CHIP_DEFS[i][0];
            TextView cv = MorpheUiPrimitives.pad(MorpheUiPrimitives.tv(activity, CHIP_DEFS[i][1], 12f, theme.textSecondary, false),
                    MorpheUiPrimitives.dp(d, 12), MorpheUiPrimitives.dp(d, 6));
            cv.setGravity(Gravity.CENTER); cv.setClickable(true); cv.setFocusable(true);
            cv.setOnClickListener(v -> {
                if (!activeCat[0].equals(key)) {
                    activeCat[0] = key; styleChips.run();
                    if (loadRef[0] != null) loadRef[0].run();
                }
            });
            chipViews[i] = cv;
            chipRow.addView(cv, MorpheUiPrimitives.margins(
                    MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                    0, 0, MorpheUiPrimitives.dp(d, 6), 0));
        }
        styleChips.run();
        filterBar.addView(chipScroll, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 8), 0, 0));
        root.addView(filterBar);

        // 4. Terminal Log Output
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setBackground(MorpheUiPrimitives.roundedDrawable(theme.isDark ? 0xFF141616 : 0xFF1E2022, 14 * d));
        TextView tvLogs = MorpheUiPrimitives.pad(MorpheUiPrimitives.tv(activity, "", 11f, 0xFFE1E3E5, false),
                MorpheUiPrimitives.dp(d, 12), MorpheUiPrimitives.dp(d, 12));
        tvLogs.setTypeface(Typeface.MONOSPACE);
        scrollView.addView(tvLogs);
        root.addView(scrollView, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f),
                padH, MorpheUiPrimitives.dp(d, 4), padH, MorpheUiPrimitives.dp(d, 8)));

        // 5. Bottom Action Dock
        LinearLayout bottomDock = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(activity),
                padH, MorpheUiPrimitives.dp(d, 6), padH, MorpheUiPrimitives.dp(d, 16));
        LinearLayout btnExport = makeDockPill(activity, d, MaterialVectorDrawable.TYPE_EXPORT, "Export File", theme.onPrimary, theme.primary, 0);
        LinearLayout btnCopy = makeDockPill(activity, d, MaterialVectorDrawable.TYPE_CLIPBOARD, "Copy (GitHub)", theme.primary, theme.surfaceContainer, theme.outline);
        FrameLayout btnShare = makeDockIcon(activity, d, MaterialVectorDrawable.TYPE_EXPORT, theme.textPrimary, theme.surfaceContainer, theme.outline, "Share diagnostics", 18, true);
        FrameLayout btnClear = makeDockIcon(activity, d, MaterialVectorDrawable.TYPE_DELETE, theme.isDark ? 0xFFFFB4AB : 0xFFBA1A1A,
                theme.surfaceContainer, theme.isDark ? 0xFF5C2020 : 0xFFFFDAD6, "Clear diagnostic sessions", 20, false);

        bottomDock.addView(btnExport, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(0, MorpheUiPrimitives.dp(d, 44), 1.0f), 0, 0, MorpheUiPrimitives.dp(d, 6), 0));
        bottomDock.addView(btnCopy, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(0, MorpheUiPrimitives.dp(d, 44), 1.15f), 0, 0, MorpheUiPrimitives.dp(d, 6), 0));
        bottomDock.addView(btnShare);
        bottomDock.addView(btnClear);
        root.addView(bottomDock);

        if (!isLarge) {
            MorpheUiPrimitives.applyEdgeToEdgeInsets(root, topBar, null, bottomDock, padH, MorpheUiPrimitives.dp(d, 8), MorpheUiPrimitives.dp(d, 16), fallbackStatusPx);
        }

        // Data Binding & Session Loading
        List<SessionLogManager.SessionInfo> sessions = new ArrayList<>();
        SessionLogManager.SessionInfo[] activeSession = new SessionLogManager.SessionInfo[1];
        Runnable loadLogs = () -> {
            if (activeSession[0] == null) { tvLogs.setText("No log session selected."); return; }
            String q = etSearch.getText().toString(), cat = activeCat[0];
            new Thread(() -> {
                String c = SessionLogManager.readSessionContent(activeSession[0], q, cat, 1000);
                MAIN_HANDLER.post(() -> { tvLogs.setText(c); scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN)); });
            }).start();
        };
        loadRef[0] = loadLogs;

        Runnable reloadSessions = () -> {
            sessions.clear();
            sessions.addAll(SessionLogManager.getAllSessions());
            if (sessions.isEmpty()) { tvSession.setText("No sessions found"); tvLogs.setText("No sessions found yet."); return; }
            int idx = 0;
            for (int i = 0; i < sessions.size(); i++) if (sessions.get(i).isCurrent) { idx = i; break; }
            if (idx + 1 < sessions.size() && !sessions.get(idx).isCrashed && sessions.get(idx + 1).isCrashed) idx++;
            activeSession[0] = sessions.get(idx);
            tvSession.setText(activeSession[0].getDisplayName());
            updateCrashBanner(crashBanner, tvCrash, activeSession[0]);
            loadLogs.run();
        };

        selectorBox.setOnClickListener(v -> {
            if (!sessions.isEmpty()) showSessionPicker(activity, theme, sessions, activeSession[0], s -> {
                activeSession[0] = s;
                tvSession.setText(s.getDisplayName());
                updateCrashBanner(crashBanner, tvCrash, s);
                loadLogs.run();
            });
        });

        Runnable[] debounce = new Runnable[1];
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                btnClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                if (debounce[0] != null) MAIN_HANDLER.removeCallbacks(debounce[0]);
                debounce[0] = loadLogs;
                MAIN_HANDLER.postDelayed(debounce[0], 250);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        btnClearSearch.setOnClickListener(v -> { etSearch.setText(""); loadLogs.run(); });
        etSearch.setOnEditorActionListener((v, actionId, ev) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
                etSearch.clearFocus();
                return true;
            }
            return false;
        });

        btnExport.setOnClickListener(v -> { if (activeSession[0] != null) showTransferOptions(activity, theme, activeSession[0], etSearch.getText().toString(), activeCat[0], false); });
        btnCopy.setOnClickListener(v -> { if (activeSession[0] != null) SessionLogManager.copyGitHubMarkdown(activity, activeSession[0], etSearch.getText().toString(), activeCat[0]); });
        btnCopy.setOnLongClickListener(v -> { if (activeSession[0] != null) SessionLogManager.copyToClipboard(activity, activeSession[0], etSearch.getText().toString(), activeCat[0]); return true; });
        btnShare.setOnClickListener(v -> { if (activeSession[0] != null) showTransferOptions(activity, theme, activeSession[0], etSearch.getText().toString(), activeCat[0], true); });
        btnClear.setOnClickListener(v -> MorpheUiPrimitives.createM3MessageDialog(activity, "Clear Old Sessions?",
                "This will delete all previous session logs. The active session log will be kept.", "Clear", () -> {
                    SessionLogManager.clearAllSessions(() -> {
                        reloadSessions.run();
                        android.widget.Toast.makeText(activity, "Cleared previous sessions", android.widget.Toast.LENGTH_SHORT).show();
                    });
                }, true).show());

        dialog.setOnDismissListener(dlg -> {
            if (PhenotypeFlagManager.getCurrentOpenDialog() == dialog) PhenotypeFlagManager.setCurrentOpenDialog(null);
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && activity.getCurrentFocus() != null) imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        });

        reloadSessions.run();
        dialog.setContentView(root);
        dialog.show();
        PhenotypeFlagManager.setCurrentOpenDialog(dialog);
        PhenotypeFlagManager.updateDockTabState(activity, PhenotypeFlagManager.DOCK_TAB_LOGS);
        if (isLarge) {
            PhenotypeFlagManager.applyAdaptiveDialogBounds(dialog, activity);
        } else if (win != null) {
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            win.setGravity(Gravity.CENTER);
        }
    }

    private static LinearLayout makeDockPill(Activity a, float d, int iconType, String label, int fg, int fill, int stroke) {
        LinearLayout btn = MorpheUiPrimitives.row(a, Gravity.CENTER);
        btn.setBackground(stroke != 0 ? MorpheUiPrimitives.outlinedDrawable(fill, stroke, 1, 22 * d)
                : MorpheUiPrimitives.roundedDrawable(fill, 22 * d));
        btn.setClickable(true); btn.setFocusable(true);
        ImageView iv = new ImageView(a);
        iv.setImageDrawable(new MaterialVectorDrawable(iconType, fg));
        int sz = MorpheUiPrimitives.dp(d, 18);
        btn.addView(iv, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(sz, sz), 0, 0, MorpheUiPrimitives.dp(d, 6), 0));
        btn.addView(MorpheUiPrimitives.tv(a, label, stroke != 0 ? 12.5f : 13f, fg, true));
        return btn;
    }

    private static FrameLayout makeDockIcon(Activity a, float d, int iconType, int fg, int fill, int stroke, String desc, int icDp, boolean rightGap) {
        FrameLayout f = new FrameLayout(a);
        f.setBackground(MorpheUiPrimitives.outlinedDrawable(fill, stroke, 1, 22 * d));
        f.setContentDescription(desc); f.setClickable(true); f.setFocusable(true);
        int sz = MorpheUiPrimitives.dp(d, 44);
        f.setLayoutParams(MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(sz, sz), 0, 0, rightGap ? MorpheUiPrimitives.dp(d, 6) : 0, 0));
        ImageView iv = new ImageView(a);
        iv.setImageDrawable(new MaterialVectorDrawable(iconType, fg));
        int ic = MorpheUiPrimitives.dp(d, icDp);
        f.addView(iv, new FrameLayout.LayoutParams(ic, ic, Gravity.CENTER));
        return f;
    }

    private static void showSessionPicker(Activity a, Theme theme, List<SessionLogManager.SessionInfo> sessions,
                                          SessionLogManager.SessionInfo current, SessionConsumer onSelect) {
        float d = a.getResources().getDisplayMetrics().density;
        ScrollView sv = MorpheUiPrimitives.fadedScroll(a, d, 340);
        LinearLayout list = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(a),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 12));
        sv.addView(list);
        Dialog dlg = MorpheUiPrimitives.createM3Dialog(a, "Log Sessions", sv);
        for (SessionLogManager.SessionInfo s : sessions) {
            boolean sel = current != null && s.id.equals(current.id);
            LinearLayout card = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(a), MorpheUiPrimitives.dp(d, 14), MorpheUiPrimitives.dp(d, 12));
            card.setClickable(true); card.setFocusable(true);
            card.setBackground(MorpheUiPrimitives.outlinedDrawable(
                    sel ? theme.cardActive : (theme.isDark ? 0xFF1E2120 : 0xFFFFFFFF),
                    sel ? theme.cardBorderActive : theme.cardBorder, 1, 12 * d));
            View dot = new View(a);
            GradientDrawable db = new GradientDrawable();
            db.setShape(GradientDrawable.OVAL);
            db.setColor(s.isCrashed ? 0xFFFF5252 : (s.isCurrent ? theme.primary : theme.textTertiary));
            dot.setBackground(db);
            int ds = MorpheUiPrimitives.dp(d, 8);
            card.addView(dot, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(ds, ds), 0, 0, MorpheUiPrimitives.dp(d, 12), 0));

            LinearLayout info = MorpheUiPrimitives.col(a);
            info.addView(MorpheUiPrimitives.tv(a, s.getDisplayName(), 13.5f, sel ? theme.primary : theme.textPrimary, sel));
            String sizeStr = s.sizeBytes > 1024 ? ((s.sizeBytes / 1024) + " KB") : (s.sizeBytes + " B");
            info.addView(MorpheUiPrimitives.tv(a, sizeStr + (s.isCrashed ? " • Crashed" : ""), 11f,
                    s.isCrashed ? 0xFFFF5252 : theme.textSecondary, false));
            card.addView(info, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.setOnClickListener(v -> { dlg.dismiss(); onSelect.accept(s); });
            list.addView(card, MorpheUiPrimitives.margins(
                    MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                    0, 0, 0, MorpheUiPrimitives.dp(d, 8)));
        }
        dlg.show();
    }

    private static void updateCrashBanner(View banner, TextView bannerText, SessionLogManager.SessionInfo session) {
        String msg = null;
        if (session != null && session.isCrashed) {
            msg = session.crashSummary != null && !session.crashSummary.isEmpty() ? session.crashSummary : "Crash detected in this session";
        } else if (session != null && session.isCurrent && SessionLogManager.didLastSessionCrash()) {
            String last = SessionLogManager.getLastCrashSummary();
            msg = last != null && !last.isEmpty() ? last : "Previous session crashed";
        }
        banner.setVisibility(msg != null ? View.VISIBLE : View.GONE);
        if (msg != null) bannerText.setText("🚨 " + msg);
    }

    private static void showTransferOptions(Activity a, Theme theme, SessionLogManager.SessionInfo session,
                                            String query, String level, boolean share) {
        float d = a.getResources().getDisplayMetrics().density;
        boolean filtered = (level != null && !level.equalsIgnoreCase("ALL")) || (query != null && !query.trim().isEmpty());
        String desc = SessionLogManager.getFilterDescription(level, query);
        String title = share ? (filtered ? "Share Filtered Log" : "Share Diagnostics")
                : (filtered ? "Export Filtered Log" : "Export Log File");
        String intro = share
                ? (filtered ? "Active Filter: [" + desc + "]\nSelect how to share:" : "Select how to share this session:")
                : (filtered ? "Active Filter: [" + desc + "]\nSelect format to save into Downloads/Morphe/:" : "Select file format to save into Downloads/Morphe/:");

        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(a),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 18));
        layout.addView(MorpheUiPrimitives.tv(a, intro, 13f, theme.textSecondary, false),
                MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                        0, 0, 0, MorpheUiPrimitives.dp(d, 14)));

        Dialog dlg = MorpheUiPrimitives.createM3Dialog(a, title, layout);
        String[][] items = {
                {"📄", share ? (filtered ? "Share Filtered Log (.log)" : "Share Log File (.log)") : (filtered ? "Filtered Log (.log)" : "Sanitized Log (.log)"),
                        share ? (filtered ? "Sends filtered log (" + desc + ") via Android share sheet" : "Sends actual .log file attachment via Android share sheet")
                                : (filtered ? "Saves matching lines for [" + desc + "]" : "Redacted session log and stack traces"), "false"},
                {"🐙", share ? (filtered ? "Share Filtered GitHub Report (.md)" : "Share GitHub Report (.md)") : (filtered ? "Filtered GitHub Report (.md)" : "GitHub Markdown (.md)"),
                        share ? (filtered ? "Sends filtered Markdown report (" + desc + ") via share sheet" : "Sends formatted Markdown report attachment via share sheet")
                                : (filtered ? "Formatted report containing filtered logs for [" + desc + "]" : "Formatted report with device specs, crash summary & <details> tags"), "true"}
        };
        for (int i = 0; i < items.length; i++) {
            final boolean isMd = "true".equals(items[i][3]);
            addTransferOption(a, layout, d, theme, items[i][0], items[i][1], items[i][2], i > 0, () -> {
                dlg.dismiss();
                SessionLogManager.previewAction(a, session, isMd, query, level, snap -> {
                    if (share) SessionLogManager.shareSessionFile(a, session, isMd, query, level, snap);
                    else SessionLogManager.exportSessionToFile(a, session, isMd, query, level, snap);
                });
            });
        }
        if (filtered) {
            addTransferOption(a, layout, d, theme, "📦",
                    share ? "Share Full Log (.log)" : "Full Unfiltered Log (.log)",
                    share ? "Sends complete unmodified session log file" : "Exports the complete redacted session without search filters",
                    true, () -> {
                        dlg.dismiss();
                        SessionLogManager.previewAction(a, session, false, null, "ALL", snap -> {
                            if (share) SessionLogManager.shareSessionFile(a, session, false, null, "ALL", snap);
                            else SessionLogManager.exportSessionToFile(a, session, false, null, "ALL", snap);
                        });
                    });
        }
        dlg.show();
    }

    private static void addTransferOption(Activity a, LinearLayout parent, float d, Theme theme,
                                          String emoji, String title, String subtitle, boolean topGap, Runnable onClick) {
        LinearLayout card = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(a), MorpheUiPrimitives.dp(d, 12), MorpheUiPrimitives.dp(d, 12));
        card.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.surfaceContainer, theme.outline, 1, 14 * d));
        card.setClickable(true); card.setFocusable(true);
        card.setOnClickListener(v -> onClick.run());
        card.addView(MorpheUiPrimitives.tv(a, emoji, 20f, theme.textPrimary, false),
                MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                        0, 0, MorpheUiPrimitives.dp(d, 12), 0));
        LinearLayout tc = MorpheUiPrimitives.col(a);
        tc.addView(MorpheUiPrimitives.tv(a, title, 14f, theme.textPrimary, true));
        tc.addView(MorpheUiPrimitives.tv(a, subtitle, 11.5f, theme.textSecondary, false));
        card.addView(tc, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(card, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, topGap ? MorpheUiPrimitives.dp(d, 8) : 0, 0, 0));
    }
}
