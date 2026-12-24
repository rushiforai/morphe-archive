package fr.josselinonduty.snapchat.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import fr.josselinonduty.snapchat.FeatureFlags;
import fr.josselinonduty.snapchat.Loc;
import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.filter.RemoveAnythingCatalog;
import fr.josselinonduty.snapchat.filter.RemoveAnythingEditor;
import fr.josselinonduty.snapchat.filter.UpsellHider;
import fr.josselinonduty.snapchat.tools.AutoSnapDialog;
import fr.josselinonduty.snapchat.tools.AutoSnapScheduler;
import fr.josselinonduty.snapchat.tools.AutoSpotlightDialog;
import fr.josselinonduty.snapchat.tools.AutoSpotlightRunner;
import fr.josselinonduty.snapchat.tools.AutoSpotlightScheduler;
import fr.josselinonduty.snapchat.tools.BatteryOptimization;
import fr.josselinonduty.snapchat.tools.CacheCleaner;
import fr.josselinonduty.snapchat.tools.DeletedItems;
import fr.josselinonduty.snapchat.tools.FriendNotesDialog;
import fr.josselinonduty.snapchat.tools.LinkTools;
import fr.josselinonduty.snapchat.tools.LinkVaultDialog;
import fr.josselinonduty.snapchat.tools.MessageVault;
import fr.josselinonduty.snapchat.tools.MessageVaultDialog;
import fr.josselinonduty.snapchat.tools.NativeSendDialog;
import fr.josselinonduty.snapchat.tools.VaultBrowserDialog;
import fr.josselinonduty.snapchat.travel.LocationSpoofer;
import fr.josselinonduty.snapchat.vault.MediaVault;

/** SnapTweaks 3.0 hub: Bettercord-style dark feature browser (hub -> features -> detail + tools). */
public final class ModPanel extends Dialog {
    private static final String VERSION = "3.36.0";

    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());

    private String screen = "hub";
    private String entryScreen = "hub";
    private final java.util.ArrayDeque<String> backStack = new java.util.ArrayDeque<>();
    private String focusCategory = null;
    private String detailId = null;
    private String search = "";
    private int filter = 0; // 0 all, 1 on, 2 off, 3 categories, 4 starred, 5 recent, 6 new, 7 beta, 8 risk, 9 reset
    private final Set<String> expanded = new HashSet<>();
    private int savedScroll = 0;
    private boolean catalogueEdit = false;
    private boolean toolsExpanded = false;
    private boolean systemExpanded = false;
    private String raQuery = "";
    private boolean raEdit = false;
    private final LinkedHashMap<String, Boolean> raUndo = new LinkedHashMap<>();

    private FrameLayout root;
    private LinearLayout headerBox;
    private ScrollView scroll;
    private LinearLayout contentBox;

    public ModPanel(Activity activity, String tab) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.activity = activity;
        String t = tab == null ? "home" : tab;
        if ("privacy".equals(t)) { screen = "features"; focusCategory = "privacy"; }
        else if ("travel".equals(t)) { screen = "features"; focusCategory = "travel"; }
        else if ("features".equals(t)) { screen = "features"; }
        else if ("style".equals(t)) { screen = "style"; }
        else if ("tools".equals(t)) { screen = "tools"; }
        else if ("about".equals(t)) { screen = "about"; }
        else if ("deleted_settings".equals(t)) { screen = "deleted_settings"; }
        else if ("presets".equals(t)) { screen = "presets"; }
        else if ("remove_anything".equals(t)) { screen = "remove_anything"; }
        else if ("friend_notes".equals(t)) { screen = "detail"; detailId = "friend_notes"; focusCategory = "messages"; }
        if ("home".equals(t) && Prefs.getBool(Prefs.REOPEN_LAST_SCREEN, false)) {
            String ls = Prefs.getString(Prefs.LAST_SCREEN, "hub");
            if ("features".equals(ls)) {
                screen = "features";
                String savedCat = Prefs.getString(Prefs.LAST_CATEGORY, "");
                focusCategory = savedCat.isEmpty() ? null : savedCat;
                if (focusCategory != null) expanded.add(focusCategory);
            } else if ("detail".equals(ls)) {
                String d = Prefs.getString(Prefs.LAST_DETAIL, "");
                if (FeatureRegistry.byId(d) != null) {
                    screen = "detail";
                    detailId = d;
                }
            } else if ("tools".equals(ls) || "about".equals(ls)) {
                screen = ls;
            }
        }
        entryScreen = screen;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            WindowManager.LayoutParams lp = window.getAttributes();
            if (Prefs.getBool(Prefs.PANEL_DIM, true)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                lp.dimAmount = 0.55f;
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                lp.dimAmount = 0f;
            }
            window.setAttributes(lp);
            applyBlur(window);
        }
        setContentView(buildContent());
    }

    private FrameLayout buildContent() {
        root = new FrameLayout(getContext());
        root.setBackgroundColor(BC.bg());
        LinearLayout column = BC.vertical(getContext());
        int top = BC.statusBar(getContext()) + BC.dp(getContext(), 8f);
        int nav = BC.navBar(getContext()) + BC.dp(getContext(), 8f);
        column.setPadding(BC.dp(getContext(), 20f), top, BC.dp(getContext(), 20f), nav);

        headerBox = BC.vertical(getContext());
        column.addView(headerBox, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        scroll = new ScrollView(getContext());
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        contentBox = BC.vertical(getContext());
        int hPad = BC.dp(getContext(), 2f);
        contentBox.setPadding(hPad, BC.dp(getContext(), 4f), hPad, BC.dp(getContext(), 24f));
        scroll.addView(contentBox, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        render();
        return root;
    }

    private boolean embedded;
    private Runnable embeddedClose;

    /** Builds the native panel content for hosting inside another window (no Dialog.show()); dismiss() calls onClose. */
    public View prepareEmbedded(Runnable onClose) {
        this.embedded = true;
        this.embeddedClose = onClose;
        FrameLayout content = buildContent();
        content.setClickable(true);
        return content;
    }

    @Override
    public void dismiss() {
        if (embedded) {
            Runnable close = embeddedClose;
            embeddedClose = null;
            if (close != null) close.run();
            return;
        }
        super.dismiss();
    }

    private void applyBlur(Window window) {
        if (Prefs.getBool(Prefs.PERFORMANCE_MODE, false)) return;
        if (!Prefs.getBool(Prefs.BLUR_ENABLED, true)) return;
        if (Build.VERSION.SDK_INT >= 31) {
            int blur = Prefs.getInt(Prefs.BLUR, 24);
            if (blur > 0) {
                try {
                    WindowManager.LayoutParams lp = window.getAttributes();
                    lp.setBlurBehindRadius(BC.dp(getContext(), blur));
                    window.setAttributes(lp);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    // ------------------------------------------------------------------ navigation

    private void showIconPackPreview() {
        final String original = fr.josselinonduty.snapchat.tools.IconPacks.activePack();
        final fr.josselinonduty.snapchat.tools.IconPacks.Preview state = new fr.josselinonduty.snapchat.tools.IconPacks.Preview(original);
        Context c = getContext();
        LinearLayout box = BC.vertical(c);
        box.setPadding(BC.dp(c, 18f), BC.dp(c, 8f), BC.dp(c, 18f), BC.dp(c, 8f));
        final TextView status = BC.text(c, Loc.t("Active pack: ") + fr.josselinonduty.snapchat.tools.IconPacks.label(original) + Loc.t(" \u00b7 preview: ") + fr.josselinonduty.snapchat.tools.IconPacks.label(original), 12f, BC.dim());
        box.addView(status);
        box.addView(BC.text(c, "Preview approved local variants for ChapChap controls only; standard Snapchat glyphs stay unchanged.", 11.5f, BC.dim()));
        final java.util.List<IconView> previews = new java.util.ArrayList<>();
        String[] sampleIcons = {"star", "shield", "bell", "clock", "flame", "folder-open", "image", "link", "activity", "sparkles", "users", "trash"};
        LinearLayout grid = BC.vertical(c);
        for (int r = 0; r < 3; r++) {
            LinearLayout row = BC.horizontal(c);
            for (int col = 0; col < 4; col++) {
                String key = sampleIcons[r * 4 + col];
                LinearLayout cell = BC.vertical(c);
                cell.setGravity(Gravity.CENTER);
                IconView iv = new IconView(c, key, 24, BC.text());
                iv.setPack(original);
                previews.add(iv);
                cell.addView(iv, BC.lp(BC.dp(c, 28f), BC.dp(c, 28f)));
                TextView lbl = BC.text(c, key, 10f, BC.dim());
                lbl.setGravity(Gravity.CENTER);
                cell.addView(lbl);
                row.addView(cell, BC.margins(BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 0, BC.dp(c, 8f), 0, BC.dp(c, 8f)));
            }
            grid.addView(row);
        }
        box.addView(grid);
        LinearLayout packRow = BC.horizontal(c);
        for (final String pack : fr.josselinonduty.snapchat.tools.IconPacks.PACKS) {
            View chip = NativeUi.button(c, fr.josselinonduty.snapchat.tools.IconPacks.label(pack), pack.equals(original), true, () -> {
                String chosen = state.choose(pack);
                for (IconView iv : previews) iv.setPack(chosen);
                status.setText(Loc.t("Active pack: ") + fr.josselinonduty.snapchat.tools.IconPacks.label(original)
                        + Loc.t(" \u00b7 preview: ") + fr.josselinonduty.snapchat.tools.IconPacks.label(chosen) + Loc.t(" (not applied yet)"));
            });
            packRow.addView(chip, BC.margins(BC.lp(0, BC.dp(c, 38f), 1f), 0, 0, BC.dp(c, 6f), 0));
        }
        box.addView(packRow);
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Icon pack preview"))
                .setView(box)
                .setPositiveButton(Loc.t("Apply"), (d, w) -> {
                    state.commit();
                    Toast.makeText(activity, Loc.t("Icon pack applied: ") + fr.josselinonduty.snapchat.tools.IconPacks.label(state.candidate()), Toast.LENGTH_SHORT).show();
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), (d, w) -> {
                    state.cancel();
                    Toast.makeText(activity, Loc.t("Icon pack preview cancelled; kept ") + fr.josselinonduty.snapchat.tools.IconPacks.label(original), Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void navigate(String newScreen) {
        if (screen != null && !screen.equals(newScreen)) backStack.push(screen);
        screen = newScreen;
        Prefs.setString(Prefs.LAST_SCREEN, newScreen);
        savedScroll = 0;
        render();
    }

    private void openFeatures(String category) {
        if (screen != null && !"features".equals(screen)) backStack.push(screen);
        screen = "features";
        focusCategory = category;
        Prefs.setString(Prefs.LAST_SCREEN, "features");
        Prefs.setString(Prefs.LAST_CATEGORY, category == null ? "" : category);
        search = "";
        filter = 0;
        expanded.clear();
        if (category != null) expanded.add(category);
        savedScroll = 0;
        render();
    }

    private void openDetail(String id) {
        if (screen != null && !("detail".equals(screen) && id != null && id.equals(detailId))) {
            backStack.push(screen);
        }
        screen = "detail";
        detailId = id;
        noteRecent(id);
        Prefs.setString(Prefs.LAST_SCREEN, "detail");
        Prefs.setString(Prefs.LAST_DETAIL, id);
        Prefs.setString(Prefs.LAST_CATEGORY, focusCategory == null ? "" : focusCategory);
        savedScroll = 0;
        render();
    }

    private void back() {
        if (!backStack.isEmpty()) {
            screen = backStack.pop();
            if ("hub".equals(screen)) focusCategory = null;
            Prefs.setString(Prefs.LAST_SCREEN, screen);
            savedScroll = 0;
            render();
            return;
        }
        if ("deleted_settings".equals(screen)) {
            screen = "detail";
            if (detailId == null || !"keep_deleted".equals(detailId)) detailId = "keep_deleted";
            Prefs.setString(Prefs.LAST_SCREEN, "detail");
            Prefs.setString(Prefs.LAST_DETAIL, detailId);
        } else if ("detail".equals(screen)) {
            screen = "features";
            Prefs.setString(Prefs.LAST_SCREEN, "features");
        } else if ("features".equals(screen) || "tools".equals(screen) || "about".equals(screen)
                || "presets".equals(screen) || "remove_anything".equals(screen)) {
            screen = "hub";
            focusCategory = null;
            Prefs.setString(Prefs.LAST_SCREEN, "hub");
        }
        savedScroll = 0;
        render();
    }

    private void rerender() {
        savedScroll = scroll.getScrollY();
        render();
    }

    @Override
    public void onBackPressed() {
        if (entryScreen != null && entryScreen.equals(screen)) {
            super.onBackPressed();
            return;
        }
        if (!backStack.isEmpty()) {
            back();
            return;
        }
        if (!"hub".equals(screen) && entryScreen == null) {
            back();
            return;
        }
        super.onBackPressed();
    }

    // ------------------------------------------------------------------ chrome

    /** Centered title bar cloned from Snapchat's native Settings header (plain back/close icons). */
    private LinearLayout topBar(String title, boolean showBack) {
        Context c = getContext();
        FrameLayout bar = new FrameLayout(c);
        bar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 56f)));
        View left = iconButton(c, showBack ? "chevron-left" : "chevron-left", 44, showBack ? this::onBackPressed : this::dismiss);
        FrameLayout.LayoutParams leftLp = new FrameLayout.LayoutParams(BC.dp(c, 44f), BC.dp(c, 44f));
        leftLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        left.setVisibility(showBack ? View.VISIBLE : View.INVISIBLE);
        bar.addView(left, leftLp);
        TextView t = BC.text(c, title, 19f, BC.text(), true);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tLp.gravity = Gravity.CENTER;
        tLp.leftMargin = BC.dp(c, 52f);
        tLp.rightMargin = BC.dp(c, 52f);
        bar.addView(t, tLp);
        View right = iconButton(c, "x", 44, this::dismiss);
        FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(BC.dp(c, 44f), BC.dp(c, 44f));
        rightLp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        bar.addView(right, rightLp);
        // Wrap in a vertical LinearLayout to keep the old return type.
        LinearLayout holder = BC.vertical(c);
        holder.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        holder.addView(bar);
        return holder;
    }

    private View iconButton(Context c, String key, int sizeDp, Runnable onClick) {
        FrameLayout box = new FrameLayout(c);
        box.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.12f)));
        int inner = Math.round(sizeDp * 0.46f);
        IconView iv = new IconView(c, key, inner, BC.text());
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(BC.dp(c, inner), BC.dp(c, inner));
        ilp.gravity = Gravity.CENTER;
        box.addView(iv, ilp);
        box.setLayoutParams(new LinearLayout.LayoutParams(BC.dp(c, sizeDp), BC.dp(c, sizeDp)));
        box.setClickable(true);
        box.setContentDescription(Loc.t(key));
        box.setOnClickListener(v -> onClick.run());
        return box;
    }

    private void render() {
        applyPanelBackground();
        headerBox.removeAllViews();
        contentBox.removeAllViews();
        switch (screen) {
            case "features":
                renderFeatures();
                break;
            case "detail":
                renderDetail();
                break;
            case "tools":
                renderTools();
                break;
            case "deleted_settings":
                renderDeletedSettings();
                break;
            case "about":
                renderAbout();
                break;
            case "style":
                renderStyle();
                break;
            case "presets":
                renderPresets();
                break;
            case "remove_anything":
                renderRemoveAnything();
                break;
            case "hub":
            default:
                renderHub();
                break;
        }
        final int target = savedScroll;
        scroll.post(() -> scroll.scrollTo(0, target));
        animateContentIn();
    }

    private void animateContentIn() {
        int speed = Prefs.getInt(Prefs.ANIM_SPEED, 1);
        if (Prefs.getBool(Prefs.PERFORMANCE_MODE, false) || Prefs.getBool(Prefs.REDUCE_MOTION, false) || speed == 0) {
            contentBox.setAlpha(1f);
            contentBox.setTranslationY(0f);
            headerBox.setAlpha(1f);
            return;
        }
        long dur = speed == 2 ? 110L : 230L;
        Context c = getContext();
        contentBox.animate().cancel();
        contentBox.setAlpha(0f);
        contentBox.setTranslationY(BC.dpf(c, 22f));
        contentBox.animate().alpha(1f).translationY(0f).setDuration(dur)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f)).start();
        headerBox.animate().cancel();
        headerBox.setAlpha(0.35f);
        headerBox.animate().alpha(1f).setDuration(Math.max(60L, dur * 3 / 4)).start();
    }

    // ------------------------------------------------------------------ pinned favourites

    private List<String> pinnedIds() {
        List<String> out = new ArrayList<>();
        String raw = Prefs.getString(Prefs.BC_PINNED_FEATURES, "");
        if (raw == null) return out;
        for (String part : raw.split(",")) {
            String id = part.trim();
            if (!id.isEmpty() && !out.contains(id) && FeatureRegistry.byId(id) != null) out.add(id);
        }
        return out;
    }

    private boolean isPinned(String id) {
        return id != null && pinnedIds().contains(id);
    }

    private void togglePin(String id) {
        if (id == null) return;
        List<String> ids = pinnedIds();
        if (ids.contains(id)) ids.remove(id);
        else ids.add(id);
        StringBuilder sb = new StringBuilder();
        for (String x : ids) {
            if (sb.length() > 0) sb.append(',');
            sb.append(x);
        }
        Prefs.setString(Prefs.BC_PINNED_FEATURES, sb.toString());
    }

    // ------------------------------------------------------------------ branding & wallpaper helpers

    private String hubTitle() {
        if (Prefs.getBool(Prefs.BC_INAPP_BRANDING, false)) {
            String t = Prefs.getString(Prefs.BC_HUB_TITLE, "").trim();
            if (!t.isEmpty()) return t.length() > 32 ? t.substring(0, 32) : t;
        }
        return "ChapChap";
    }

    private String hubSubtitle() {
        if (Prefs.getBool(Prefs.BC_INAPP_BRANDING, false)) {
            String s = Prefs.getString(Prefs.BC_HUB_SUBTITLE, "").trim();
            if (!s.isEmpty()) return s.length() > 64 ? s.substring(0, 64) : s;
        }
        return "SnapTweaks " + VERSION;
    }

    private String snapVersionLine() {
        try {
            android.content.pm.PackageInfo pi = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
            return "Snapchat " + pi.versionName + " (" + code + ") \u00b7 " + activity.getPackageName();
        } catch (Throwable t) {
            return "Snapchat (unknown version) \u00b7 " + activity.getPackageName();
        }
    }

    private int manifestOptionCount() {
        try {
            android.content.pm.ApplicationInfo info = activity.getPackageManager()
                    .getApplicationInfo(activity.getPackageName(), android.content.pm.PackageManager.GET_META_DATA);
            if (info.metaData == null) return 0;
            int n = 0;
            for (String key : info.metaData.keySet()) {
                if (key != null && key.startsWith("fr.josselinonduty.snapchat.opt.")) n++;
            }
            return n;
        } catch (Throwable t) {
            return 0;
        }
    }

    private int[] wallpaperPalette(int style, boolean light) {
        String[] hex;
        switch (style) {
            case 1: hex = light ? new String[]{"#E8F7EF", "#D7E8FF", "#F3E6FF"} : new String[]{"#071A17", "#0B1B2E", "#1A0F2E"}; break;
            case 2: hex = light ? new String[]{"#E8EEF9", "#D6E0F5", "#EEF2FF"} : new String[]{"#030712", "#0B1226", "#111C3A"}; break;
            case 3: hex = light ? new String[]{"#FFF1E6", "#FFE0CC", "#F8EDE5"} : new String[]{"#1A0A05", "#2A1008", "#3A150B"}; break;
            case 4: hex = light ? new String[]{"#E6F7FF", "#CCEFFF", "#D9F2F7"} : new String[]{"#04141C", "#062430", "#0A3442"}; break;
            case 5: hex = light ? new String[]{"#FFF0F5", "#FFE4EC", "#FFE9D6"} : new String[]{"#1B0A1E", "#2C1024", "#3A1520"}; break;
            default: return null;
        }
        int[] out = new int[hex.length];
        for (int i = 0; i < hex.length; i++) out[i] = Color.parseColor(hex[i]);
        return out;
    }

    private void applyPanelBackground() {
        if (root == null) return;
        int style = Prefs.getInt(Prefs.BC_WALLPAPER, 0);
        boolean performance = Prefs.getBool(Prefs.PERFORMANCE_MODE, false);
        if (performance) style = 0;
        int[] colors = style > 0 ? wallpaperPalette(style, BC.light()) : null;
        if (colors == null) {
            root.setBackgroundColor(BC.bg());
            if (performance && lastWallpaperLogged != -99) {
                lastWallpaperLogged = -99;
                android.util.Log.i("ChapChapPerf", "Performance mode active: wallpaper bypassed, panel blur and motion skipped");
            }
            return;
        }
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        root.setBackground(gd);
        if (style != lastWallpaperLogged) {
            lastWallpaperLogged = style;
            android.util.Log.i("ChapChapWallpaper", "Applied panel wallpaper style=" + style + " light=" + BC.light());
        }
    }

    private int lastWallpaperLogged = -1;

    // ------------------------------------------------------------------ hub

    private void renderHub() {
        Context c = getContext();
        headerBox.addView(topBar(hubTitle(), false));
        int[] counts = FeatureRegistry.counts();
        boolean paused = pausedNow();
        boolean narrow = c.getResources().getConfiguration().screenWidthDp < 360
                || c.getResources().getConfiguration().fontScale >= 1.3f;

        // 1. Conditional recovery / restart / paused banners.
        try {
            if (fr.josselinonduty.snapchat.tools.PhotoDraftStore.hasDraft(c)) {
                fr.josselinonduty.snapchat.tools.PhotoDraftStore.Draft d = fr.josselinonduty.snapchat.tools.PhotoDraftStore.loadMeta(c);
                String detail = d == null ? "Unsent photo edits are saved locally" : fr.josselinonduty.snapchat.tools.PhotoDraftStore.describe(d);
                addHubBanner(c, "image", "Unsent photo draft available", detail, "Recover draft", () -> {
                    try {
                        Intent i = new Intent(activity, PhotoSnapActivity.class);
                        activity.startActivity(i);
                    } catch (Throwable t) {
                        Toast.makeText(activity, Loc.t("Could not open Photo Snap"), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } catch (Throwable ignored) {
        }
        try {
            if (Prefs.getInt(Prefs.APP_NIGHT_MODE, 0) != 0 || Prefs.getInt(Prefs.BOOTSTRAP_APPEARANCE, 0) != 0) {
                addHubBanner(c, "refresh-cw", "Restart needed", "Snapchat app theme / bootstrap change applies on next launch.", "Restart Snapchat", this::restartSnapchat);
            }
        } catch (Throwable ignored) {
        }
        if (paused) {
            long safeAt = Prefs.getLong(Prefs.BC_SAFE_MODE_AT, 0L);
            String pausedDetail = counts[0] + " saved preferences are kept; visibility filters are suspended until Resume.";
            if (safeAt > 0L && System.currentTimeMillis() - safeAt < 600_000L) {
                pausedDetail = "Crash-loop safe mode paused optional effects after repeated startup exits. Review diagnostics, then Resume.";
            }
            addHubBanner(c, "pause", "Optional effects paused", pausedDetail, "Resume", this::togglePause);
        }

        // 1b. First-run welcome card (Bettercord-style local onboarding; dismissible).
        if (!Prefs.getBool(Prefs.BC_HUB_WELCOME_SEEN, false)) {
            LinearLayout welcome = BC.vertical(c);
            welcome.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
            welcome.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            welcome.addView(BC.text(c, Loc.t("Welcome to") + " " + hubTitle(), 16.5f, BC.text(), true));
            TextView wb = BC.text(c, "A local-first control center for Snapchat. Jump to any feature, apply a preset, pick a panel wallpaper, or open Tools for archives, transcript export and troubleshooting. Nothing here signs in or talks to Snapchat servers.", 12.5f, BC.dim());
            wb.setLineSpacing(BC.dpf(c, 3f), 1.05f);
            wb.setPadding(0, BC.dp(c, 6f), 0, BC.dp(c, 10f));
            welcome.addView(wb);
            LinearLayout wbButtons = BC.horizontal(c);
            wbButtons.addView(smallActionButton(c, "layout-grid", "Explore patches", () -> {
                Prefs.setBool(Prefs.BC_HUB_WELCOME_SEEN, true);
                openFeatures(null);
            }), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 8f), 0));
            wbButtons.addView(smallActionButton(c, "check-check", "Dismiss", () -> {
                Prefs.setBool(Prefs.BC_HUB_WELCOME_SEEN, true);
                rerender();
            }));
            welcome.addView(wbButtons);
            contentBox.addView(welcome, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        }

        // 2. Summary card.
        LinearLayout summary = BC.vertical(c);
        summary.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        summary.setPadding(BC.dp(c, 16f), BC.dp(c, 16f), BC.dp(c, 16f), BC.dp(c, 16f));
        LinearLayout top = BC.horizontal(c);
        LinearLayout leading = BC.vertical(c);
        leading.addView(BC.text(c, hubTitle(), 18f, BC.text(), true));
        leading.addView(BC.text(c, hubSubtitle(), 11.5f, BC.accent(c)));
        String countLine = paused ? ("Paused \u00b7 " + counts[0] + " preferences kept") : (counts[0] + " of " + counts[1] + " active");
        leading.addView(BC.text(c, countLine, 12f, BC.dim()));
        LinearLayout headerButtons = BC.horizontal(c);
        headerButtons.addView(smallActionButton(c, "search", "Jump", this::showQuickJump), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        headerButtons.addView(smallActionButton(c, "layers", "Presets", () -> navigate("presets")));
        if (narrow) {
            top.setOrientation(LinearLayout.VERTICAL);
            top.addView(leading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = BC.dp(c, 8f);
            top.addView(headerButtons, blp);
        } else {
            top.addView(leading, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            top.addView(headerButtons);
        }
        summary.addView(top);

        if (Prefs.getBool(Prefs.SHOW_PROGRESS, true)) {
            ProgressBar bar = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(Math.max(1, counts[1]));
            bar.setProgress(paused ? 0 : counts[0]);
            if (Build.VERSION.SDK_INT >= 21) {
                bar.setProgressTintList(ColorStateList.valueOf(BC.accent(c)));
                bar.setProgressBackgroundTintList(ColorStateList.valueOf(BC.chip()));
            }
            summary.addView(bar, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 5f)), 0, BC.dp(c, 12f), 0, BC.dp(c, 10f)));
        }
        LinearLayout summaryActions = BC.horizontal(c);
        summaryActions.addView(smallActionButton(c, "layout-grid", "All Patches", () -> openFeatures(null)), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 6, 0, BC.dp(c, 8f), 0));
        summaryActions.addView(smallActionButton(c, paused ? "play" : "pause", paused ? "Resume" : "Pause all", this::togglePause));
        summary.addView(summaryActions);
        contentBox.addView(summary, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        // 2b. Custom manual-sign-in account switcher entry.
        LinearLayout accountsCard = BC.vertical(c);
        accountsCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        try {
            addSettingsRow(accountsCard, "users", "Account switcher",
                    fr.josselinonduty.snapchat.tools.AccountSwitcher.summary(c), null,
                    () -> fr.josselinonduty.snapchat.ui.AccountSwitcherDialog.show(activity), false);
            contentBox.addView(accountsCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        } catch (Throwable ignored) {
        }

        // 2c. Language row: visible directly on the hub; also available in Quick Jump and System.
        LinearLayout langCard = BC.vertical(c);
        langCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        addSettingsRow(langCard, "sliders-horizontal", "Language", Loc.t("Interface language") + " \u00b7 " + Loc.languageLabel(), null, this::showLanguageDialog, false);
        contentBox.addView(langCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        // 3. Two-column shortcut grid (48.5% cards, one column on narrow / large text).
        sectionLabel("Shortcuts");
        String themeSummary = "Dark";
        FeatureRegistry.Feature themeF = FeatureRegistry.byId("theme_mode");
        if (themeF != null) themeSummary = currentChoiceLabel(themeF);
        FeatureRegistry.Feature appThemeF = FeatureRegistry.byId("app_theme");
        if (appThemeF != null) {
            String at = currentChoiceLabel(appThemeF);
            if (at != null && !at.isEmpty() && !"Off".equals(at)) themeSummary = at;
        }
        String autoSnapSummary;
        try {
            autoSnapSummary = AutoSnapScheduler.isEnabled() ? AutoSnapScheduler.cadenceLabel() : "Not scheduled";
        } catch (Throwable t) {
            autoSnapSummary = "Not scheduled";
        }
        int reminderCount;
        try {
            reminderCount = fr.josselinonduty.snapchat.tools.MessageReminders.count();
        } catch (Throwable t) {
            reminderCount = 0;
        }
        String streakSummary = Loc.count(reminderCount, "reminder", "reminders");
        boolean cameraConfig = Prefs.getBool(Prefs.CONFIG_OVERRIDE, false);
        String qualitySummary = cameraConfig ? "Optimised" : "Standard";
        int presetCount = PresetStore.builtins().size() + PresetStore.customPresets().size();
        String presetSummary = Loc.count(presetCount, "preset", "presets");
        int hiddenControls = RemoveAnythingCatalog.activeCount();
        String removeSummary = hiddenControls + " controls hidden";
        int[] privCounts = FeatureRegistry.categoryCounts("privacy");
        String privacySummary = privCounts[0] + " of " + privCounts[1] + " active";

        final Runnable[] shortcuts = new Runnable[8];
        String[] shortIcons = {"layout-grid", "zap", "clock", "film", "look", "bookmark", "eye-off", "shield"};
        String[] shortTitles = {"All Patches", "Auto Snap", "Streak Reminders", "Camera Config", "Themes & Looks", "Quick Presets", "Remove Anything", "Privacy Controls"};
        String[] shortSummaries = {
                counts[0] + " of " + counts[1] + " active", autoSnapSummary, streakSummary, qualitySummary,
                themeSummary, presetSummary, removeSummary, privacySummary};
        Runnable[] shortActions = {
                () -> openFeatures(null),
                () -> new AutoSnapDialog(activity).show(),
                () -> openDetail("streak_alert"),
                () -> openDetail("config_override"),
                () -> openFeatures("look"),
                () -> navigate("presets"),
                () -> navigate("remove_anything"),
                () -> openFeatures("privacy")};
        if (narrow) {
            for (int i = 0; i < shortTitles.length; i++) {
                if (!shortcutAvailable(i)) continue;
                contentBox.addView(shortcutCard(c, shortIcons[i], shortTitles[i], shortSummaries[i], shortActions[i]),
                        BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));
            }
        } else {
            LinearLayout row = null;
            int col = 0;
            for (int i = 0; i < shortTitles.length; i++) {
                if (!shortcutAvailable(i)) continue;
                if (col % 2 == 0) {
                    row = BC.horizontal(c);
                    contentBox.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));
                }
                LinearLayout card = shortcutCard(c, shortIcons[i], shortTitles[i], shortSummaries[i], shortActions[i]);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (col % 2 == 0) lp.rightMargin = BC.dp(c, 8f); else lp.leftMargin = BC.dp(c, 0f);
                row.addView(card, lp);
                col++;
            }
        }
        contentBox.addView(BC.text(c, "Live summaries reflect Saved settings and local state. Tap a shortcut to open its destination.", 11f, BC.dim()),
                BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        // 4. Pinned favourites.
        List<String> pinnedNow = pinnedIds();
        List<String> pinnedVisible = new ArrayList<>();
        for (String id : pinnedNow) if (!isHidden(id) && FeatureRegistry.byId(id) != null) pinnedVisible.add(id);
        if (!pinnedVisible.isEmpty()) {
            sectionLabel("Pinned favourites");
            LinearLayout pinnedCard = BC.vertical(c);
            pinnedCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
            boolean firstPin = true;
            for (final String pid : pinnedVisible) {
                final FeatureRegistry.Feature pf = FeatureRegistry.byId(pid);
                if (pf == null) continue;
                String catTitle = FeatureRegistry.category(pf.category) != null ? FeatureRegistry.category(pf.category).title : "";
                String state = pf.kind == FeatureRegistry.KIND_CHOICE ? currentChoiceLabel(pf) : (FeatureRegistry.isOn(pf) ? "On" : "Off");
                addSettingsRow(pinnedCard, pf.icon, pf.title, Loc.t(catTitle) + " \u00b7 " + Loc.t(state), null, () -> {
                    FeatureRegistry.Feature live = FeatureRegistry.byId(pid);
                    RemoveAnythingCatalog.Entry ra = RemoveAnythingCatalog.byId(pid);
                    boolean locked = ra != null && !ra.eligible;
                    if (live != null && !locked && (live.kind == FeatureRegistry.KIND_TOGGLE || live.kind == FeatureRegistry.KIND_STEALTH) && FeatureRegistry.available(live)) {
                        if (applyToggle(live, !FeatureRegistry.isOn(live))) {
                            rerender();
                            return;
                        }
                    }
                    openDetail(pid);
                }, !firstPin);
                firstPin = false;
            }
            contentBox.addView(pinnedCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        }

        // 5. Tools & Archives - collapsed on first visit.
        LinearLayout toolsCard = BC.vertical(c);
        toolsCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        addCollapsibleHeader(toolsCard, "archive", "Tools & archives", "Saved messages, SnapVault, links, drafts and reminders", toolsExpanded, () -> { toolsExpanded = !toolsExpanded; rerender(); });
        if (toolsExpanded) {
            int[] mv = MessageVault.counts();
            String vaultSummary = "Local copies \u00b7 " + fr.josselinonduty.snapchat.tools.VaultTools.favourites().size() + " favourites";
            int drafts = draftCount(c);
            String draftSummary = Loc.count(drafts, "draft saved", "drafts saved");
            String linkSummary = "Saved direct media links \u00b7 download locally";
            addSettingsRow(toolsCard, "archive", "Saved messages", mv[0] + " kept \u00b7 " + mv[1] + " deleted locally", null, () -> new MessageVaultDialog(activity).show(), true);
            addSettingsRow(toolsCard, "folder-open", "SnapVault", vaultSummary, null, () -> new VaultBrowserDialog(activity).show(), true);
            addSettingsRow(toolsCard, "link", "Saved links", linkSummary, null, () -> new LinkVaultDialog(activity).show(), true);
            addSettingsRow(toolsCard, "pencil", "Drafts", draftSummary, null, () -> {
                if (fr.josselinonduty.snapchat.tools.PhotoDraftStore.hasDraft(c)) {
                    try { activity.startActivity(new Intent(activity, PhotoSnapActivity.class)); } catch (Throwable t) { Toast.makeText(activity, Loc.t("Could not open Photo Snap"), Toast.LENGTH_SHORT).show(); }
                } else {
                    Toast.makeText(activity, Loc.t("No photo draft saved; unsent chats restore in their conversation."), Toast.LENGTH_LONG).show();
                }
            }, true);
            addSettingsRow(toolsCard, "clock", "Reminders", Loc.count(reminderCount, "pending local reminder", "pending local reminders"), null, this::showRemindersDialog, false);
        }
        contentBox.addView(toolsCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        // 6. System & Diagnostics - collapsed independently; accessible while paused.
        LinearLayout systemCard = BC.vertical(c);
        systemCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        addCollapsibleHeader(systemCard, "wrench", "System & diagnostics", "Backup, import preview, redacted diagnostics, recovery, About, restart", systemExpanded, () -> { systemExpanded = !systemExpanded; rerender(); });
        if (systemExpanded) {
            addSettingsRow(systemCard, "sliders-horizontal", "Language", Loc.t("Interface language") + " \u00b7 " + Loc.languageLabel(), null, this::showLanguageDialog, true);
            addSettingsRow(systemCard, "download", "Settings backup", "Copy every ChapChap setting as JSON to clipboard", null, this::exportConfigJson, true);
            addSettingsRow(systemCard, "send", "Import preview", "Paste JSON, review confirmation, then apply", null, this::importConfigJson, true);
            addSettingsRow(systemCard, "info", "Redacted diagnostics", "Version, hook flags, active counts; no account identifiers", null, this::copyDiagnostics, true);
            addSettingsRow(systemCard, "restore", "Recovery & maintenance", "Message vault recovery, cache, battery and settings reset", null, () -> navigate("tools"), true);
            addSettingsRow(systemCard, "info", "About & troubleshooting", "Version, compatibility, build selection", null, () -> navigate("about"), true);
            addSettingsRow(systemCard, "refresh-cw", "Restart Snapchat", "Explicitly relaunch the app; pending sends/posts are never dispatched", null, this::restartSnapchat, false);
        }
        contentBox.addView(systemCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
    }

    private boolean shortcutAvailable(int i) {
        switch (i) {
            case 1: return FeatureRegistry.byId("schedule") != null || FeatureRegistry.byId("auto_spotlight") != null;
            case 2: return FeatureRegistry.byId("streak_alert") != null;
            case 3: return FeatureRegistry.byId("config_override") != null;
            case 4: return FeatureRegistry.category("look") != null;
            case 7: return FeatureRegistry.category("privacy") != null;
            default: return true;
        }
    }

    private void addHubBanner(Context c, String icon, String title, String detail, String actionLabel, Runnable action) {
        LinearLayout card = BC.horizontal(c);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(BC.round(BC.cardAlt(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        card.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 12f), BC.dp(c, 12f));
        card.addView(BC.icon(c, icon, 22, false), BC.margins(BC.lp(BC.dp(c, 22f), BC.dp(c, 22f)), 0, 0, BC.dp(c, 10f), 0));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, title, 13.5f, BC.text(), true));
        TextView d = BC.text(c, detail, 11.5f, BC.dim());
        d.setMaxLines(2);
        d.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(d);
        card.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(smallActionButton(c, "chevron-right", actionLabel, action), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), BC.dp(c, 6f), 0, 0, 0));
        contentBox.addView(card, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));
    }

    private LinearLayout shortcutCard(Context c, String icon, String title, String summary, Runnable action) {
        LinearLayout card = BC.vertical(c);
        card.setBackground(BC.pressable(BC.round(BC.card(), BC.dpf(c, 14f), BC.stroke(), BC.dpf(c, 1f)), BC.alpha(BC.accent(c), 0.10f)));
        card.setPadding(BC.dp(c, 12f), BC.dp(c, 12f), BC.dp(c, 12f), BC.dp(c, 12f));
        card.setMinimumHeight(BC.dp(c, 98f));
        card.setClickable(true);
        card.setContentDescription(title + Loc.t(", ") + summary);
        card.addView(BC.icon(c, icon, 24, false), BC.margins(BC.lp(BC.dp(c, 24f), BC.dp(c, 24f)), 0, 0, 0, BC.dp(c, 6f)));
        card.addView(BC.text(c, title, 14f, BC.text(), true));
        TextView s = BC.text(c, summary, 11.5f, BC.dim());
        s.setPadding(0, BC.dp(c, 3f), 0, 0);
        card.addView(s);
        card.setOnClickListener(v -> action.run());
        return card;
    }

    private void addCollapsibleHeader(LinearLayout parent, String icon, String title, String summary, boolean expanded, Runnable onToggle) {
        Context c = getContext();
        LinearLayout row = BC.horizontal(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(BC.dp(c, 14f), BC.dp(c, 13f), BC.dp(c, 10f), BC.dp(c, 13f));
        row.setMinimumHeight(BC.dp(c, 58f));
        row.setClickable(true);
        row.setContentDescription((expanded ? "Collapse " : "Expand ") + title);
        row.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.08f)));
        row.addView(BC.icon(c, icon, 28, false), BC.margins(BC.lp(BC.dp(c, 28f), BC.dp(c, 28f)), 0, 0, BC.dp(c, 14f), 0));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, title, 15.5f, BC.text(), true));
        if (summary != null && !summary.isEmpty()) {
            TextView d = BC.text(c, summary, 12f, BC.dim());
            d.setSingleLine(true);
            d.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(d);
        }
        row.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        IconView chev = new IconView(c, "chevron-right", 16, BC.faint());
        if (expanded) chev.setRotation(90f);
        row.addView(chev, BC.margins(BC.lp(BC.dp(c, 18f), BC.dp(c, 18f)), BC.dp(c, 4f), 0, 0, 0));
        row.setOnClickListener(v -> onToggle.run());
        parent.addView(row);
    }

    private int draftCount(Context c) {
        int n = 0;
        try {
            if (fr.josselinonduty.snapchat.tools.PhotoDraftStore.hasDraft(c)) n++;
        } catch (Throwable ignored) {
        }
        try {
            org.json.JSONObject root = new org.json.JSONObject(Prefs.getString(Prefs.BC_DRAFTS, "{}"));
            String prefix = fr.josselinonduty.snapchat.tools.DeletedItems.accountKey() + "|";
            java.util.Iterator<String> it = root.keys();
            while (it.hasNext()) {
                String k = it.next();
                if (k.startsWith(prefix)) n++;
            }
        } catch (Throwable ignored) {
        }
        return n;
    }

    private void togglePause() {
        boolean next = !pausedNow();
        Prefs.setBool(Prefs.BC_PAUSED, next);
        try {
            UpsellHider.refresh(activity);
        } catch (Throwable ignored) {
        }
        Toast.makeText(activity, next ? Loc.t("Optional effects paused; preferences kept") : Loc.t("Resumed; effective state recomputed"), Toast.LENGTH_SHORT).show();
        rerender();
    }

    private void restartSnapchat() {
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Restart Snapchat?"))
                .setMessage(Loc.t("Closes this dialog and relaunches Snapchat. Saved settings are kept; pending sends and posts are never dispatched on launch."))
                .setPositiveButton(Loc.t("Restart"), (d, w) -> {
                    try {
                        dismiss();
                        Context ctx = getContext();
                        Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
                        if (launch != null) {
                            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            activity.startActivity(launch);
                        }
                        activity.finishAffinity();
                    } catch (Throwable t) {
                        Toast.makeText(activity, Loc.t("Restart is not available in this host"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void showRemindersDialog() {
        int n = 0;
        StringBuilder sb = new StringBuilder();
        try {
            org.json.JSONArray arr = fr.josselinonduty.snapchat.tools.MessageReminders.all();
            n = arr.length();
            for (int i = 0; i < arr.length() && i < 30; i++) {
                org.json.JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String text = o.optString("text", "");
                long at = o.optLong("at", 0L);
                if (sb.length() > 0) sb.append("\n");
                sb.append("\u2022 ").append(text.isEmpty() ? "Message reminder" : text);
                if (at > 0) sb.append(" \u00b7 ").append(fr.josselinonduty.snapchat.tools.MessageReminders.format(at));
            }
        } catch (Throwable ignored) {
        }
        String msg = n == 0 ? "No pending local reminders. Add one from a message long-press \u2192 Tools \u2192 Remind me." : (n + " pending local reminder(s):\n\n" + sb);
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Reminders"))
                .setMessage(Loc.t(msg))
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    private void showLanguageDialog() {
        final int current = Prefs.getIntRaw(Prefs.APP_LANGUAGE, Loc.LANG_EN);
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Language"))
                .setSingleChoiceItems(Loc.OPTION_LABELS, current, (d, which) -> {
                    Prefs.setInt(Prefs.APP_LANGUAGE, which == Loc.LANG_TR ? Loc.LANG_TR : Loc.LANG_EN);
                    d.dismiss();
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void showQuickJump() {
        Context c = getContext();
        LinearLayout box = BC.vertical(c);
        box.setPadding(BC.dp(c, 14f), BC.dp(c, 8f), BC.dp(c, 14f), BC.dp(c, 8f));
        EditText q = new EditText(c);
        q.setHint(Loc.t("Search enabled features, favourites, presets, tools"));
        q.setSingleLine(true);
        q.setTextColor(BC.text());
        q.setHintTextColor(BC.faint());
        q.setBackground(BC.round(BC.card(), BC.dpf(c, 12f)));
        q.setPadding(BC.dp(c, 12f), BC.dp(c, 9f), BC.dp(c, 12f), BC.dp(c, 9f));
        box.addView(q, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 44f)), 0, 0, 0, BC.dp(c, 8f)));
        ScrollView sc = new ScrollView(c);
        LinearLayout list = BC.vertical(c);
        sc.addView(list);
        box.addView(sc, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 420f)));
        final AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Quick Jump"))
                .setView(box)
                .setNegativeButton(Loc.t("Close"), null)
                .create();
        final Runnable[] populate = new Runnable[1];
        populate[0] = () -> {
            list.removeAllViews();
            String query = q.getText() == null ? "" : q.getText().toString().trim().toLowerCase(Locale.US);
            boolean any = false;
            List<FeatureRegistry.Feature> enabled = new ArrayList<>();
            for (FeatureRegistry.Feature f : FeatureRegistry.features()) {
                if (!isHidden(f.id) && FeatureRegistry.available(f) && FeatureRegistry.isOn(f)) enabled.add(f);
            }
            any |= populateJumpSection(list, "Enabled features", enabled.size(), i -> {
                FeatureRegistry.Feature f = enabled.get(i);
                return new String[]{f.title, Loc.t(FeatureRegistry.category(f.category) == null ? "" : FeatureRegistry.category(f.category).title) + " \u00b7 " + Loc.t("On"), "open:" + f.id};
            }, query, dialog);
            List<String> pins = new ArrayList<>();
            for (String id : pinnedIds()) if (!isHidden(id) && FeatureRegistry.byId(id) != null) pins.add(id);
            any |= populateJumpSection(list, "Favourites", pins.size(), i -> {
                String id = pins.get(i);
                FeatureRegistry.Feature f = FeatureRegistry.byId(id);
                return new String[]{f.title, Loc.t("Pinned") + " \u00b7 " + Loc.t(FeatureRegistry.isOn(f) ? "On" : "Off"), "open:" + id};
            }, query, dialog);
            List<PresetStore.Preset> presets = new ArrayList<>();
            presets.addAll(PresetStore.builtins());
            presets.addAll(PresetStore.customPresets());
            any |= populateJumpSection(list, "Presets", presets.size(), i -> {
                PresetStore.Preset p = presets.get(i);
                return new String[]{p.title, p.desc, "presets"};
            }, query, dialog);
            String[][] tools = {
                    {"Message vault", "Kept and deleted messages", "tool:vault"},
                    {"SnapVault", "Saved media copies and favourites", "tool:snapvault"},
                    {"Friend notes", "Private per-friend notes", "tool:notes"},
                    {"Deleted Chats & Snaps", "Inline deletion appearance and preview", "open:keep_deleted_extra"},
                    {"Remove Anything", RemoveAnythingCatalog.activeCount() + " controls hidden \u00b7 visibility rules by screen", "tool:remove"},
                    {"Themes & Looks", "Theme, accent, blur and app appearance", "tool:themes"},
                    {"Extensions & Styling", "Wallpaper, in-app branding, performance mode, icon packs and theme JSON", "tool:style"},
                    {"Tools & archives", "Vault, transcript export, maintenance and developer tools", "tool:tools"},
                    {"Troubleshooting report", "Dynamic version, hooks, manifest defaults and memory", "action:report"},
                    {"Export chat transcript", "Save local TXT transcript from MessageVault to ChatExports", "action:export"},
                    {"Export HTML transcript", "Save offline readable HTML transcript to ChatExports", "action:html"},
                    {"Raw data inspector", "Redacted local state, manifest defaults and recent vault rows as JSON", "action:raw"},
                    {"Reverse image search", "Open an image URL in Lens, TinEye, SauceNAO or Yandex", "action:reverse"},
                    {"Link shortener", "Create an is.gd or TinyURL link after confirmation", "action:shorten"},
                    {"Language", "Panel interface language: English or T\u00fcrk\u00e7e", "action:language"},
                    {"Panel wallpaper", "Gradient backdrop behind the ChapChap panel", "open:panel_wallpaper"},
                    {"Performance mode", "Skip blur, animations and wallpaper for maximum speed", "open:performance_mode"},
                    {"Custom in-app branding", "Custom hub title and subtitle", "open:in_app_branding"}};
            any |= populateJumpTools(list, tools, query, dialog);
            if (!any) {
                TextView empty = BC.text(c, "No Quick Jump matches \"" + query + "\"", 13f, BC.dim());
                empty.setPadding(BC.dp(c, 8f), BC.dp(c, 18f), BC.dp(c, 8f), BC.dp(c, 18f));
                list.addView(empty);
            }
        };
        q.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { populate[0].run(); }
        });
        populate[0].run();
        dialog.show();
    }

    private boolean populateJumpSection(LinearLayout list, String title, int count, JumpRow row, String query, AlertDialog dialog) {
        if (count <= 0) return false;
        boolean header = false;
        for (int i = 0; i < count; i++) {
            String[] data = row.get(i);
            if (data == null) continue;
            String hay = (data[0] + " " + data[1] + " " + Loc.t(data[0]) + " " + Loc.t(data[1])).toLowerCase(Locale.US);
            if (!query.isEmpty() && !hay.contains(query)) continue;
            if (!header) { addJumpHeader(list, title); header = true; }
            final String action = data[2];
            addJumpRow(list, data[0], data[1], () -> {
                dialog.dismiss();
                runJumpAction(action);
            });
        }
        return header;
    }

    private boolean populateJumpTools(LinearLayout list, String[][] tools, String query, AlertDialog dialog) {
        boolean header = false;
        for (final String[] t : tools) {
            String hay = (t[0] + " " + t[1] + " " + Loc.t(t[0]) + " " + Loc.t(t[1])).toLowerCase(Locale.US);
            if (!query.isEmpty() && !hay.contains(query)) continue;
            if (!header) { addJumpHeader(list, "Tools & routes"); header = true; }
            addJumpRow(list, t[0], t[1], () -> {
                dialog.dismiss();
                runJumpAction(t[2]);
            });
        }
        return header;
    }

    private interface JumpRow { String[] get(int i); }

    private void addJumpHeader(LinearLayout list, String title) {
        Context c = getContext();
        TextView h = BC.text(c, Loc.upper(title), 11f, BC.dim(), true);
        h.setPadding(BC.dp(c, 4f), BC.dp(c, 10f), BC.dp(c, 4f), BC.dp(c, 4f));
        list.addView(h);
    }

    private void addJumpRow(LinearLayout list, String title, String subtitle, Runnable action) {
        Context c = getContext();
        LinearLayout row = BC.vertical(c);
        row.setPadding(BC.dp(c, 10f), BC.dp(c, 9f), BC.dp(c, 10f), BC.dp(c, 9f));
        row.setBackground(BC.pressable(BC.round(BC.card(), BC.dpf(c, 12f)), BC.alpha(BC.accent(c), 0.10f)));
        row.setClickable(true);
        row.setContentDescription(Loc.t(title));
        row.addView(BC.text(c, title, 14f, BC.text(), true));
        TextView s = BC.text(c, subtitle, 11.5f, BC.dim());
        s.setSingleLine(true);
        s.setEllipsize(android.text.TextUtils.TruncateAt.END);
        row.addView(s);
        row.setOnClickListener(v -> action.run());
        list.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 4f)));
    }

    private void runJumpAction(String action) {
        if (action == null) return;
        if (action.startsWith("open:")) {
            String id = action.substring(5);
            if ("keep_deleted_extra".equals(id)) {
                backStack.push(screen);
                screen = "deleted_settings";
                Prefs.setString(Prefs.LAST_SCREEN, "deleted_settings");
                savedScroll = 0;
                render();
            } else {
                openDetail(id);
            }
        } else if ("presets".equals(action)) {
            navigate("presets");
        } else if ("tool:vault".equals(action)) {
            new MessageVaultDialog(activity).show();
        } else if ("tool:snapvault".equals(action)) {
            new VaultBrowserDialog(activity).show();
        } else if ("tool:notes".equals(action)) {
            FriendNotesDialog.show(activity);
        } else if ("tool:remove".equals(action)) {
            navigate("remove_anything");
        } else if ("tool:themes".equals(action)) {
            openFeatures("look");
        } else if ("tool:style".equals(action)) {
            navigate("style");
        } else if ("tool:tools".equals(action)) {
            navigate("tools");
        } else if ("action:report".equals(action)) {
            showTroubleshootingReport();
        } else if ("action:export".equals(action)) {
            exportChatTranscript();
        } else if ("action:html".equals(action)) {
            if (Prefs.getBool(Prefs.BC_HTML_EXPORT, true)) exportChatTranscriptHtml();
            else Toast.makeText(activity, Loc.t("Enable HTML transcript export in All Patches first"), Toast.LENGTH_SHORT).show();
        } else if ("action:raw".equals(action)) {
            if (Prefs.getBool(Prefs.BC_RAW_DATA_INSPECTOR, true)) showRawDataInspector();
            else Toast.makeText(activity, Loc.t("Enable Raw data inspector in All Patches first"), Toast.LENGTH_SHORT).show();
        } else if ("action:reverse".equals(action)) {
            if (Prefs.getBool(Prefs.BC_REVERSE_IMAGE_SEARCH, false)) reverseImageSearchDialog();
            else Toast.makeText(activity, Loc.t("Enable Reverse image search in All Patches first"), Toast.LENGTH_SHORT).show();
        } else if ("action:shorten".equals(action)) {
            if (Prefs.getBool(Prefs.BC_LINK_SHORTENER, false)) shortenLinkDialog();
            else Toast.makeText(activity, Loc.t("Enable Link shortener in All Patches first"), Toast.LENGTH_SHORT).show();
        } else if ("action:language".equals(action)) {
            showLanguageDialog();
        }
    }

    private View categoryCard(Context c, FeatureRegistry.Category cat) {
        int[] cc = FeatureRegistry.categoryCounts(cat.id);
        LinearLayout card = BC.vertical(c);
        card.setBackground(BC.pressable(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)), BC.alpha(BC.accent(c), 0.14f)));
        card.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 12f), BC.dp(c, 12f));
        LinearLayout top = BC.horizontal(c);
        top.addView(BC.icon(c, cat.icon, 34, cc[0] > 0));
        View spacer = new View(c);
        top.addView(spacer, BC.lp(0, BC.dp(c, 1f), 1f));
        IconView chev = new IconView(c, "chevron-right", 16, BC.faint());
        top.addView(chev, BC.lp(BC.dp(c, 18f), BC.dp(c, 18f)));
        card.addView(top);
        TextView title = BC.text(c, cat.title, 14.5f, BC.text(), true);
        title.setPadding(0, BC.dp(c, 10f), 0, 0);
        card.addView(title);
        if (Prefs.getBool(Prefs.SHOW_CAT_BLURB, true)) {
            TextView blurb = BC.text(c, cat.blurb, 11.5f, BC.dim());
            blurb.setPadding(0, BC.dp(c, 3f), 0, 0);
            blurb.setMaxLines(1);
            blurb.setEllipsize(android.text.TextUtils.TruncateAt.END);
            card.addView(blurb);
        }
        TextView cnt = BC.text(c, cc[0] + " of " + cc[1] + " active", 11.5f, cc[0] > 0 ? BC.GREEN : BC.faint(), true);
        cnt.setPadding(0, BC.dp(c, 6f), 0, 0);
        card.addView(cnt);
        card.setOnClickListener(v -> openFeatures(cat.id));
        return card;
    }

    // ------------------------------------------------------------------ tools

    private interface Action {
        void run();
    }

    private final List<Action> toolActions = new ArrayList<>();

    private void addToolRow(LinearLayout parent, String glyph, String title, String desc, Action action, boolean divider) {
        addSettingsRow(parent, glyph, title, desc, null, action, divider);
    }

    /** Row cloned from Snapchat's native Settings list: plain row, icon, white title, gray detail, divider. */
    private void addSettingsRow(LinearLayout parent, String glyph, String title, String desc, String trailing, Action action, boolean divider) {
        Context c = getContext();
        if (divider) {
            View line = new View(c);
            line.setBackgroundColor(BC.divider());
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, BC.dp(c, 0.5f)));
            llp.leftMargin = BC.dp(c, 56f);
            parent.addView(line, llp);
        }
        LinearLayout row = BC.horizontal(c);
        row.setPadding(BC.dp(c, 14f), BC.dp(c, 13f), BC.dp(c, 10f), BC.dp(c, 13f));
        row.setMinimumHeight(BC.dp(c, 58f));
        row.setClickable(true);
        row.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.08f)));
        row.addView(BC.icon(c, glyph, 28, false), BC.margins(BC.lp(BC.dp(c, 28f), BC.dp(c, 28f)), 0, 0, BC.dp(c, 14f), 0));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, title, 15.5f, BC.text(), true));
        boolean showDesc = Prefs.getBool(Prefs.SHOW_TOOL_DESC, true);
        if (showDesc && desc != null && !desc.isEmpty()) {
            TextView d = BC.text(c, desc, 12.5f, BC.dim());
            d.setSingleLine(true);
            d.setEllipsize(android.text.TextUtils.TruncateAt.END);
            d.setPadding(0, BC.dp(c, 2f), 0, 0);
            texts.addView(d);
        }
        row.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (trailing != null && !trailing.isEmpty()) {
            TextView tr = BC.text(c, trailing, 12.5f, BC.dim());
            tr.setSingleLine(true);
            row.addView(tr, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), BC.dp(c, 8f), 0, BC.dp(c, 4f), 0));
        }
        IconView rowChev = new IconView(c, "chevron-right", 15, BC.faint());
        row.addView(rowChev, BC.margins(BC.lp(BC.dp(c, 16f), BC.dp(c, 16f)), BC.dp(c, 4f), 0, 0, 0));
        row.setOnClickListener(v -> {
            try {
                action.run();
            } catch (Throwable ignored) {
            }
        });
        parent.addView(row);
    }

    private void renderTools() {
        Context c = getContext();
        headerBox.addView(topBar("Tools & Archives", true));

        sectionLabel("Vault & logs");
        LinearLayout v = BC.vertical(c);
        v.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        addToolRow(v, "archive", "Message vault", "Kept and deleted messages", () -> new MessageVaultDialog(activity).show(), false);
        addToolRow(v, "download", "Export chat transcript", "Save a local TXT transcript from MessageVault to ChatExports", this::exportChatTranscript, true);
        if (Prefs.getBool(Prefs.BC_HTML_EXPORT, true)) {
            addToolRow(v, "download", "Export HTML transcript", "Save an offline styled HTML transcript to ChatExports", this::exportChatTranscriptHtml, true);
        }
        if (Prefs.getBool(Prefs.BC_REVERSE_IMAGE_SEARCH, false)) {
            addToolRow(v, "search", "Reverse image search", "Open an image URL in Google Lens, TinEye, SauceNAO or Yandex", this::reverseImageSearchDialog, true);
        }
        addToolRow(v, "send", "Native chat sender", "Send a chat through ConversationManager", () -> new NativeSendDialog(activity).show(), true);
        addToolRow(v, "folder-open", "SnapVault browser", "Saved media, favourites, duplicate review & audio mini player", () -> new VaultBrowserDialog(activity).show(), true);
        addToolRow(v, "link", "Link Vault", "Download direct media links", () -> new LinkVaultDialog(activity).show(), true);
        addToolRow(v, "trash", "Clear message vault", "Delete the local message log", () -> {
            MessageVault.clearAll(activity);
            Toast.makeText(activity, Loc.t("Message vault cleared"), Toast.LENGTH_SHORT).show();
        }, true);
        addToolRow(v, "trash", "Clear SnapVault dedupe list", "Allow re-saving the same files", () -> {
            Prefs.setPrefsStrings("vault_hashes", new HashSet<>());
            Toast.makeText(activity, Loc.t("SnapVault dedupe list cleared"), Toast.LENGTH_SHORT).show();
        }, true);
        contentBox.addView(v, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        sectionLabel("Automation & background");
        LinearLayout a = BC.vertical(c);
        a.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        addToolRow(a, "zap", "Chat spammer config", AutoSnapScheduler.nextTriggerLabel(), () -> new AutoSnapDialog(activity).show(), false);
        if (Prefs.getBool(Prefs.CONVERSATION_TOOLBOX, false)) {
            addToolRow(a, "message-circle", "Conversation toolbox", "Clear a chat natively, open the message vault, inspect chat ids", () -> fr.josselinonduty.snapchat.tools.ConversationToolboxDialog.show(activity), false);
        }
        addToolRow(a, "download", "Auto Spotlight", AutoSpotlightScheduler.isEnabled() ? AutoSpotlightScheduler.nextTriggerLabel() : "Trending video + description -> native Spotlight post every 2-3 min", () -> new AutoSpotlightDialog(activity).show(), false);
        addToolRow(a, "media", "Photo Snap composer", "Pick/take photo, compare presets, full-quality choice, edit, draft recovery, send", () -> {
            try {
                activity.startActivity(new Intent(activity, PhotoSnapActivity.class));
            } catch (Throwable ignored) {
            }
        }, false);
        addToolRow(a, "trash", "Chat nuke (native)", "Clear a chat's history via ConversationManager", this::nukeChatDialog, true);
        addToolRow(a, "shield", "AppLock PIN", "Set the 4-8 digit PIN required while AppLock is on", this::appLockPinDialog, true);
        addToolRow(a, "battery-charging", "Battery optimization", BatteryOptimization.statusLabel(activity), () -> BatteryOptimization.openRequest(activity), true);
        if (Build.VERSION.SDK_INT >= 31 && !AutoSnapScheduler.canScheduleExact(activity)) {
            addToolRow(a, "clock", "Exact alarms", "Allow on-time background runs", () -> {
                Intent i = AutoSnapScheduler.exactAlarmSettingsIntent(activity);
                if (i != null) {
                    try {
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                    }
                }
            }, true);
        }
        addToolRow(a, "wrench", "Developer options", "Mock location app for Fake Traveler", () -> {
            try {
                activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
            } catch (Throwable ignored) {
            }
        }, true);
        contentBox.addView(a, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        sectionLabel("Maintenance");
        LinearLayout m = BC.vertical(c);
        m.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        if (Prefs.getBool(Prefs.BC_LINK_SHORTENER, false)) {
            addToolRow(m, "link", "Shorten a link", "Create an is.gd or TinyURL short link after confirmation", this::shortenLinkDialog, false);
        }
        addToolRow(m, "paintbrush", "Custom JSON theme", "Colors: bg, card, text, accent, chip", this::editCustomTheme, false);
        addToolRow(m, "eraser", "Clear Snapchat cache", CacheCleaner.formatBytes(CacheCleaner.cacheSize(activity)) + " disposable cache", () -> {
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Clear Snapchat cache?"))
                    .setMessage(Loc.t("Removes disposable cache files. SnapVault, map tiles, chats and settings stay."))
                    .setPositiveButton(Loc.t("Clear"), (d, w) -> {
                        long freed = CacheCleaner.clear(activity);
                        Toast.makeText(activity, Loc.t("Freed ") + CacheCleaner.formatBytes(freed), Toast.LENGTH_SHORT).show();
                        rerender();
                    })
                    .setNegativeButton(Loc.t("Cancel"), null)
                    .show();
        }, false);
        addToolRow(m, "clipboard-check", "Clean clipboard now", "Strip tracking parameters", () -> {
            String cleaned = LinkTools.cleanClipboard(activity);
            Toast.makeText(activity, cleaned == null ? Loc.t("Clipboard is already clean") : Loc.t("Clipboard link cleaned"), Toast.LENGTH_SHORT).show();
        }, true);
        addToolRow(m, "info", "Show welcome card again", "Re-display the hub onboarding card", () -> {
            Prefs.remove(Prefs.BC_HUB_WELCOME_SEEN);
            Toast.makeText(activity, Loc.t("Welcome card restored"), Toast.LENGTH_SHORT).show();
            rerender();
        }, true);
        addToolRow(m, "restore", "Reset SnapTweaks settings", "Restore feature defaults", () -> {
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Reset SnapTweaks settings?"))
                    .setMessage(Loc.t("Features, privacy switches and appearance go back to defaults."))
                    .setPositiveButton(Loc.t("Reset"), (d, w) -> {
                        Prefs.resetTweaks();
                        UpsellHider.refresh(activity);
                        MediaVault.sync();
                        ModOverlay.applyWindowFlags(activity);
                        Toast.makeText(activity, Loc.t("Settings reset"), Toast.LENGTH_SHORT).show();
                        savedScroll = 0;
                        render();
                    })
                    .setNegativeButton(Loc.t("Cancel"), null)
                    .show();
        }, true);
        contentBox.addView(m, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        sectionLabel("Developer");
        LinearLayout dev = BC.vertical(c);
        dev.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        addToolRow(dev, "download", "Export config JSON", "Copy every SnapTweaks setting to clipboard", this::exportConfigJson, false);
        addToolRow(dev, "send", "Import config JSON", "Paste a JSON settings object and apply it", this::importConfigJson, true);
        addToolRow(dev, "info", "Copy diagnostics", "Version, hook flags and active counts", this::copyDiagnostics, true);
        if (Prefs.getBool(Prefs.BC_RAW_DATA_INSPECTOR, true)) {
            addToolRow(dev, "info", "Raw data inspector", "Redacted local state, manifest defaults and recent vault rows as JSON", this::showRawDataInspector, true);
        }
        if (Prefs.getBool(Prefs.DEVELOPER_MODE, false)) {
            addToolRow(dev, "shield", "SnapCrack audit (offline)", "Check a password's strength locally - no login attempts", this::snapCrackAuditDialog, true);
            addToolRow(dev, "list-filter", "Wordlist weakness report", "Audit a pasted list locally - no login attempts", this::wordlistAuditDialog, true);
        }
        contentBox.addView(dev, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        sectionLabel("About");
        LinearLayout aboutCard = BC.vertical(c);
        aboutCard.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        addToolRow(aboutCard, "info", "About SnapTweaks", "Version, build and hook status", () -> navigate("about"), false);
        contentBox.addView(aboutCard);
    }

    private void sectionLabel(String s) {
        Context c = getContext();
        TextView tv = BC.text(c, s, 13f, BC.dim(), true);
        tv.setLetterSpacing(0.01f);
        contentBox.addView(tv, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), BC.dp(c, 4f), BC.dp(c, 12f), 0, BC.dp(c, 7f)));
    }

    // ------------------------------------------------------------------ about

    // ------------------------------------------------------------------ deleted Chats & Snaps settings

    private void renderDeletedSettings() {
        Context c = getContext();
        headerBox.addView(topBar("Deleted Chats & Snaps", true));

        LinearLayout intro = BC.vertical(c);
        intro.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        intro.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
        intro.addView(BC.text(c, "Inline presentation", 16f, BC.text(), true));
        TextView body = BC.text(c, "Deleted Chat and Snap rows stay in their original conversation position. Only copies Snapchat built for this account or a local saved copy are shown; nothing is fetched, replayed or captured.", 12f, BC.dim());
        body.setLineSpacing(BC.dpf(c, 2.5f), 1.08f);
        body.setPadding(0, BC.dp(c, 6f), 0, 0);
        intro.addView(body);
        contentBox.addView(intro, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        sectionLabel("Live preview");
        View preview = DeletedItems.buildPreview(c);
        contentBox.addView(preview, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        TextView previewNote = BC.text(c, "Fictional content \u00b7 same renderer as real rows \u00b7 current fill " + DeletedItems.fillHex()
                + " \u00b7 bar " + (DeletedItems.tintOnly() ? "tint-only" : DeletedItems.barDp() + " dp")
                + " \u00b7 brightness " + DeletedItems.brightness(), 11.5f, BC.dim());
        previewNote.setPadding(0, 0, 0, BC.dp(c, 10f));
        contentBox.addView(previewNote);

        sectionLabel("Visibility");
        LinearLayout vis = BC.vertical(c);
        vis.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        addPrefToggleRow(vis, "Chat", "Deleted text rows and recovered body", Prefs.BC_DELETED_CHAT_VISIBLE, true, false);
        addPrefToggleRow(vis, "Photo Snaps", "Deleted photo Snap cards and saved photos", Prefs.BC_DELETED_PHOTO_VISIBLE, true, true);
        addPrefToggleRow(vis, "Video Snaps", "Deleted video Snap cards and saved videos", Prefs.BC_DELETED_VIDEO_VISIBLE, true, true);
        addPrefToggleRow(vis, "Edit history", "Show up to ten earlier versions above the latest body", Prefs.BC_EDIT_HISTORY_VISIBLE, true, true);
        contentBox.addView(vis, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        sectionLabel("Highlight style");
        LinearLayout styleCard = BC.vertical(c);
        styleCard.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        styleCard.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 14f), BC.dp(c, 12f));

        LinearLayout colorRow = BC.horizontal(c);
        View swatch = new View(c);
        swatch.setBackground(BC.round(DeletedItems.highlightColor(), BC.dpf(c, 16f)));
        colorRow.addView(swatch, BC.lp(BC.dp(c, 32f), BC.dp(c, 32f)));
        LinearLayout colorTexts = BC.vertical(c);
        colorTexts.setPadding(BC.dp(c, 10f), 0, 0, 0);
        TextView colorTitle = BC.text(c, "Highlight colour", 14.5f, BC.text(), true);
        TextView colorValue = BC.text(c, DeletedItems.fillHex() + " at brightness " + DeletedItems.brightness()
                + " \u00b7 default #1AF23F43 at 50", 11.5f, BC.dim());
        colorTexts.addView(colorTitle);
        colorTexts.addView(colorValue);
        colorRow.addView(colorTexts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView changeColor = BC.badge(c, "Edit", BC.text(), BC.chip());
        changeColor.setPadding(BC.dp(c, 12f), BC.dp(c, 7f), BC.dp(c, 12f), BC.dp(c, 7f));
        changeColor.setOnClickListener(v -> editHighlightColor());
        colorRow.addView(changeColor);
        styleCard.addView(colorRow);

        TextView brightLabel = BC.text(c, "Brightness", 13.5f, BC.text(), true);
        brightLabel.setPadding(0, BC.dp(c, 14f), 0, BC.dp(c, 6f));
        styleCard.addView(brightLabel);
        android.widget.HorizontalScrollView brightScroll = new android.widget.HorizontalScrollView(c);
        brightScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout brightRow = BC.horizontal(c);
        int[] stops = {0, 25, 50, 75, 100};
        for (int stop : stops) {
            final int value = stop;
            boolean selected = DeletedItems.brightness() == stop;
            TextView chip = BC.badge(c, stop + "%", selected ? BC.onAccent(c) : BC.text(), selected ? BC.accent(c) : BC.chip());
            chip.setPadding(BC.dp(c, 13f), BC.dp(c, 8f), BC.dp(c, 13f), BC.dp(c, 8f));
            chip.setOnClickListener(v -> {
                Prefs.setInt(Prefs.BC_HIGHLIGHT_BRIGHTNESS, value);
                rerender();
            });
            brightRow.addView(chip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        }
        boolean customVal = true;
        for (int stop : stops) if (DeletedItems.brightness() == stop) customVal = false;
        TextView customChip = BC.badge(c, customVal ? "Custom " + DeletedItems.brightness() : "Custom", customVal ? BC.onAccent(c) : BC.text(), customVal ? BC.accent(c) : BC.chip());
        customChip.setPadding(BC.dp(c, 13f), BC.dp(c, 8f), BC.dp(c, 13f), BC.dp(c, 8f));
        customChip.setOnClickListener(v -> editCustomBrightness());
        brightRow.addView(customChip);
        brightScroll.addView(brightRow);
        styleCard.addView(brightScroll);

        TextView barLabel = BC.text(c, "Leading bar width", 13.5f, BC.text(), true);
        barLabel.setPadding(0, BC.dp(c, 12f), 0, BC.dp(c, 6f));
        styleCard.addView(barLabel);
        LinearLayout barRow = BC.horizontal(c);
        int[] widths = {0, 2, 4, 6, 8};
        for (int width : widths) {
            final int value = width;
            boolean selected = DeletedItems.barDp() == width && !DeletedItems.tintOnly();
            TextView chip = BC.badge(c, width == 0 ? "None" : width + " dp", selected ? BC.onAccent(c) : BC.text(), selected ? BC.accent(c) : BC.chip());
            chip.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), BC.dp(c, 8f));
            chip.setOnClickListener(v -> {
                Prefs.setBool(Prefs.BC_HIGHLIGHT_TINT_ONLY, value == 0);
                Prefs.setInt(Prefs.BC_HIGHLIGHT_BAR_DP, value == 0 ? 2 : value);
                rerender();
            });
            barRow.addView(chip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        }
        styleCard.addView(barRow);

        addPrefToggleRow(styleCard, "Tint-only style", "Turn the leading bar off and keep only the subtle fill", Prefs.BC_HIGHLIGHT_TINT_ONLY, false, false);
        styleCard.addView(BC.hDivider(c), BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, BC.dp(c, 1f))), 0, BC.dp(c, 8f), 0, BC.dp(c, 8f)));

        TextView samplesLabel = BC.text(c, "Live samples", 13f, BC.text(), true);
        styleCard.addView(samplesLabel);
        LinearLayout samples = BC.horizontal(c);
        samples.setPadding(0, BC.dp(c, 8f), 0, 0);
        samples.addView(accentSample(c, "Reply", 0xFF8AB4F8, DeletedItems.highlightColor(), false), BC.margins(BC.lp(0, BC.dp(c, 58f), 1f), 0, 0, BC.dp(c, 6f), 0));
        samples.addView(accentSample(c, "Mention", BC.ACCENT_DEFAULT, DeletedItems.highlightColor(), false), BC.margins(BC.lp(0, BC.dp(c, 58f), 1f), 0, 0, BC.dp(c, 6f), 0));
        samples.addView(accentSample(c, "Deleted", DeletedItems.highlightColor(), DeletedItems.highlightColor(), true), BC.lp(0, BC.dp(c, 58f), 1f));
        styleCard.addView(samples);
        TextView prio = BC.text(c, "Deletion takes priority over keyword, mention and reply tint; a deleted mention shows a single accent.", 11f, BC.dim());
        prio.setPadding(0, BC.dp(c, 5f), 0, 0);
        styleCard.addView(prio);

        contentBox.addView(styleCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        sectionLabel("History & local controls");
        LinearLayout historyCard = BC.vertical(c);
        historyCard.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        int[] dc = DeletedItems.counts();
        addToolRow(historyCard, "archive", "Message history", dc[0] + " local records \u00b7 " + dc[1] + " deleted \u00b7 " + dc[2] + " earlier versions", () -> new MessageVaultDialog(activity).show(), false);
        addToolRow(historyCard, "eraser", "Clear edit history only", "Removes earlier versions; keeps latest bodies and saved copies", () -> {
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Clear edit history?"))
                    .setMessage(Loc.t("Earlier edit versions are removed. Latest message bodies and independently saved media stay."))
                    .setPositiveButton(Loc.t("Clear history"), (d, w) -> {
                        DeletedItems.clearHistoryOnly();
                        rerender();
                    }).setNegativeButton(Loc.t("Cancel"), null).show();
        }, true);
        addToolRow(historyCard, "restore", "Reset appearance", "Restore #F23F43, brightness 50, 2 dp bar; leaves history untouched", () -> {
            DeletedItems.resetAppearance();
            rerender();
        }, true);
        addToolRow(historyCard, "info", "Run synthetic renderer check", "Local fixtures only; no conversation or network action", () -> {
            String result = DeletedItems.runSyntheticSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Deleted items self-test"))
                    .setMessage(Loc.t(result))
                    .setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "message-circle", "Message tools demo", "Precise details, select/copy, code block, quote card, bookmarks", () -> fr.josselinonduty.snapchat.tools.MessageTools.showDemo(activity), true);
        addToolRow(historyCard, "pencil", "Composer tools (BC15/BC16/BC17/BC18)", "Persistent drafts, char counter, expanded writer, quick bar", () -> fr.josselinonduty.snapchat.tools.EditTextOverride.showConfig(activity), true);
        addToolRow(historyCard, "send", "Composer extras (BC19/BC20/BC21/BC22/BC23)", "Quick replies, macros, transforms, translate draft, literal emoticons", () -> fr.josselinonduty.snapchat.tools.EditTextOverride.showComposerExtras(activity), true);
        addToolRow(historyCard, "sparkles", "Translate draft sample (BC22)", "Consent -> language -> original/translation preview with Replace/Cancel; handles and URLs masked", () -> fr.josselinonduty.snapchat.tools.EditTextOverride.showTranslateSample(activity), true);
        addToolRow(historyCard, "check-check", "Run draft translator self-test", "BC22 masks @handles/URLs, restores strictly, rejects lossy result, consent/lang gate", () -> {
            String result = fr.josselinonduty.snapchat.tools.DraftTranslator.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Draft translator self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run composer tools self-test", "Draft save/restore/scope, emoji counter, stable keys", () -> {
            String result = fr.josselinonduty.snapchat.tools.EditTextOverride.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Composer tools self-test"))
                    .setMessage(Loc.t(result))
                    .setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "bell", "Unread & mentions inbox (BC30)", "All/Direct/Groups/Mentions filters, per-row badges, display-only", () -> fr.josselinonduty.snapchat.tools.ChatFeedIndex.showInbox(activity), true);
        addToolRow(historyCard, "message-circle", "Groups in common (BC34)", "Visible active-user group chats from ChatFeedIndex; private membership not exposed", () -> fr.josselinonduty.snapchat.tools.GroupsInCommon.showDialog(activity), true);
        addToolRow(historyCard, "shield", "Confirm before calling (BC53)", "Call confirmation with contact/group name and call type; Preview and Enable/Disable", () -> fr.josselinonduty.snapchat.tools.CallGuard.showToggle(activity), true);
        addToolRow(historyCard, "clock", "Call tools (BC54/55/57/58/59/60)", "Connected timer, haptics, keep screen on, route picker, compact bar, join muted", () -> fr.josselinonduty.snapchat.tools.CallTools.showSettings(activity), true);
        addToolRow(historyCard, "clock", "Call sleep timer (BC56)", "Off / 15 / 30 / 60 / 120 minutes before auto hang-up attempt", () -> fr.josselinonduty.snapchat.tools.CallTools.showSleepTimer(activity), true);
        addToolRow(historyCard, "activity", "Audio routes (BC58)", "List system audio output routes with current marker and select route", () -> fr.josselinonduty.snapchat.tools.CallTools.showRoutePicker(activity), true);
        addToolRow(historyCard, "image", "Landscape / wide chat layout (BC64)", "Enable/Disable sensor rotation for Snapchat activities; draft kept by BC16", () -> fr.josselinonduty.snapchat.tools.WideChat.showToggle(activity), true);
        addToolRow(historyCard, "message-circle", "Voice-note cancel guard (BC24)", "State machine demo: start, cancel boundary, move back, release, discard, permission lost", () -> fr.josselinonduty.snapchat.tools.VoiceNoteGuard.showDemo(activity), true);
        addToolRow(historyCard, "message-circle", "Friend action guard (BC41)", "Demo dialog: Remove Example Friend / Cancel; Block and Report stay reachable", () -> fr.josselinonduty.snapchat.tools.FriendActionGuard.showDemo(activity), true);
        addToolRow(historyCard, "message-circle", "Leave group confirmation (BC42)", "Demo dialog: Example Group consequences, Leave / Cancel preserves membership", () -> fr.josselinonduty.snapchat.tools.GroupLeaveGuard.showDemo(activity), true);
        addToolRow(historyCard, "image", "Sticker playback demo (BC48)", "Demo: Tap / Row leaves / Row re-enters, reduce motion honoured", () -> fr.josselinonduty.snapchat.tools.StickerPlayback.showDemo(activity), true);
        addToolRow(historyCard, "link", "Invite preview (BC40)", "Paste invite link/code; Preview available or expired without membership change", () -> fr.josselinonduty.snapchat.tools.InvitePreview.showDialog(activity), true);
        addToolRow(historyCard, "message-circle", "Swipe-to-reply choice (BC14)", "Turn swipe-to-reply off/on independent of double-tap chat actions", () -> fr.josselinonduty.snapchat.tools.SwipeReplyChoice.showToggle(activity), true);
        addToolRow(historyCard, "check-check", "Reaction confirmation (BC26)", "Confirm reactions on older messages past threshold minutes; cancel keeps count", () -> fr.josselinonduty.snapchat.tools.ReactionGuard.showConfig(activity), true);
        addToolRow(historyCard, "check-check", "Sticker confirmation (BC27)", "Preview sticker and recipient before sending", () -> fr.josselinonduty.snapchat.tools.StickerGuard.showConfig(activity), true);
        addToolRow(historyCard, "sparkles", "Stable name colours (BC38)", "Sample names on AMOLED #0B0D13, deterministic readable palette", () -> fr.josselinonduty.snapchat.tools.NameColours.showPreview(activity), true);
        addToolRow(historyCard, "sparkles", "Draft assistant sample (BC28)", "Offline rewrite modes: Shorten / Clarify / More formal / More casual", () -> fr.josselinonduty.snapchat.tools.EditTextOverride.showAssistantSample(activity), true);
        addToolRow(historyCard, "image", "Bio tools preview (BC36/BC37)", "Natural-height bio reader, Show less / Show more, selectable body", () -> fr.josselinonduty.snapchat.tools.BioTools.showSample(activity), true);
        addToolRow(historyCard, "star", "Favourite conversations (BC39)", "Learned chats with star toggles; Favourites only in Chat feed switch", () -> fr.josselinonduty.snapchat.tools.ChatFeedTools.showFavouritesDialog(activity), true);
        addToolRow(historyCard, "message-circle", "Per-chat display profiles (CC07)", "Notes / Thumbnail / Text density overrides per chat; Clear override", () -> fr.josselinonduty.snapchat.tools.ChatFeedTools.showProfilesDialog(activity), true);
        addToolRow(historyCard, "clock", "Recent chat switcher (BC29)", "Bounded last-20 opened chats, searchable list, remove entry, Clear recents", () -> fr.josselinonduty.snapchat.tools.RecentChatSwitcher.showDialog(activity), true);
        addToolRow(historyCard, "clock", "Quiet hours (BC61)", "Local start/end window, midnight crossing, important reminder exception", () -> fr.josselinonduty.snapchat.tools.QuietHours.showConfig(activity), true);
        addToolRow(historyCard, "check-check", "Run quiet hours self-test", "Parse, midnight crossing, important exception toggle", () -> {
            String result = fr.josselinonduty.snapchat.tools.QuietHours.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Quiet hours self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "link", "Link controls (BC49/BC50)", "Destination hostname labels, full-address hold preview, local preview retry/remove", () -> fr.josselinonduty.snapchat.tools.LinkTools.showLinkConfig(activity), true);
        addToolRow(historyCard, "check-check", "Run link tools self-test", "Extract host, label mismatch, preview remove retains URL", () -> {
            String result = fr.josselinonduty.snapchat.tools.LinkTools.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Link tools self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "pencil", "Friend extras (BC31/BC32/BC35)", "Private nickname, manual time zone, compact friend card", () -> fr.josselinonduty.snapchat.tools.FriendExtras.showConfig(activity, "", ""), true);
        addToolRow(historyCard, "check-check", "Run friend extras self-test", "Nickname scope/reset, timezone DST/day, compact card", () -> {
            String result = fr.josselinonduty.snapchat.tools.FriendExtras.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Friend extras self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "flame", "Streak priority list (CC02)", "Known deadlines by urgency, unknown times separate, tap to snooze 1h", () -> fr.josselinonduty.snapchat.tools.StreakPriority.show(activity), true);
        addToolRow(historyCard, "check-check", "Run streak priority self-test", "Urgent/unknown order, snooze, renewed leaves urgent", () -> {
            String result = fr.josselinonduty.snapchat.tools.StreakPriority.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Streak priority self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run vault audio player self-test", "BC51 time format, account switch stop, play/pause state, name fallback", () -> {
            String result = fr.josselinonduty.snapchat.tools.VaultAudioPlayer.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Vault audio player self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run final extras self-test", "BC29/34/38/40/41/42/48: recents, groups, colours, invites, guards, stickers", () -> {
            String result = "Recent chats:\n" + fr.josselinonduty.snapchat.tools.RecentChatSwitcher.runSelfTest()
                    + "Groups in common:\n" + fr.josselinonduty.snapchat.tools.GroupsInCommon.runSelfTest()
                    + "Name colours:\n" + fr.josselinonduty.snapchat.tools.NameColours.runSelfTest()
                    + "Invite preview:\n" + fr.josselinonduty.snapchat.tools.InvitePreview.runSelfTest()
                    + "Friend action guard:\n" + fr.josselinonduty.snapchat.tools.FriendActionGuard.runSelfTest()
                    + "Leave group guard:\n" + fr.josselinonduty.snapchat.tools.GroupLeaveGuard.runSelfTest()
                    + "Sticker playback:\n" + fr.josselinonduty.snapchat.tools.StickerPlayback.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Final extras self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run chat extras self-test", "BC14/24/26/27/28/36/37 helpers: swipe, voice guard, reaction, sticker, assistant, bio", () -> {
            String result = "Swipe reply:\n" + fr.josselinonduty.snapchat.tools.SwipeReplyChoice.runSelfTest()
                    + "Voice note guard:\n" + fr.josselinonduty.snapchat.tools.VoiceNoteGuard.runSelfTest()
                    + "Reaction guard:\n" + fr.josselinonduty.snapchat.tools.ReactionGuard.runSelfTest()
                    + "Sticker guard:\n" + fr.josselinonduty.snapchat.tools.StickerGuard.runSelfTest()
                    + "Draft assistant:\n" + fr.josselinonduty.snapchat.tools.DraftAssistant.runSelfTest()
                    + "Bio tools:\n" + fr.josselinonduty.snapchat.tools.BioTools.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Chat extras self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run wide chat self-test", "BC64 sensor rotation gate, restore orientation, stable pref key", () -> {
            String result = fr.josselinonduty.snapchat.tools.WideChat.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Wide chat self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run chat jump self-test", "BC13 oldest target, save/return offset, graceful history boundary", () -> {
            String result = fr.josselinonduty.snapchat.tools.ChatJump.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Chat jump self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run call tools self-test", "BC54-60 timer grace, haptic edges, format, routes, sleep timer, keep-screen", () -> {
            String result = fr.josselinonduty.snapchat.tools.CallTools.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Call tools self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run call guard self-test", "BC53 confirm message contact/type, cancel never starts call, stable pref", () -> {
            String result = fr.josselinonduty.snapchat.tools.CallGuard.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Call guard self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run unread inbox self-test", "BC30 parse unread/mention/group counts, filters, badges, bounded persistence", () -> {
            String result = fr.josselinonduty.snapchat.tools.ChatFeedIndex.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Unread inbox self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run audience check self-test", "CC04 summary fields, empty caption, manual gate, stable pref key", () -> {
            String result = fr.josselinonduty.snapchat.tools.SpotlightAudience.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Audience check self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run photo draft recovery self-test", "CC08 draft save/restore, caption/filter/edits summary, discard clears", () -> {
            String result = fr.josselinonduty.snapchat.tools.PhotoDraftStore.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Photo draft recovery self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run camera presets self-test", "CC05 preset table, preview/commit, cancel restores previous, clamped index", () -> {
            String result = fr.josselinonduty.snapchat.tools.CameraPresets.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Camera presets self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run icon pack self-test", "BC63 multipliers, preview-only, cancel keeps active, apply persists", () -> {
            String result = fr.josselinonduty.snapchat.tools.IconPacks.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Icon pack self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run image editor self-test", "BC44 rotate/crop/text/shapes/mosaic, undo/reset preserves original", () -> {
            String result = fr.josselinonduty.snapchat.tools.ImageEditor.runSelfTest();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Image editor self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run chat feed tools self-test", "BC39 favourites keep pins, CC07 note/thumb/density overrides scoped", () -> {
            String result = fr.josselinonduty.snapchat.tools.ChatFeedTools.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Chat feed tools self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run recipient review self-test", "CC03 added/removed diff, groups isolated, duplicate names flagged", () -> {
            String result = fr.josselinonduty.snapchat.tools.RecipientReview.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Recipient review self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run vault tools self-test", "BC47 favourites keep originals, SHA-256 duplicate groups, keep-one guard", () -> {
            String result = fr.josselinonduty.snapchat.tools.VaultTools.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Vault tools self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run attachment tools self-test", "Size labels, neutral upload name, compression estimate", () -> {
            String result = fr.josselinonduty.snapchat.tools.AttachmentTools.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Attachment tools self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "activity", "Startup & memory report (BC62)", "Live Android process/memory metrics, redacted", () -> fr.josselinonduty.snapchat.tools.DiagnosticsReport.show(activity), true);
        addToolRow(historyCard, "check-check", "Run diagnostics self-test", "Byte formatting, report sections, redaction check", () -> {
            String result = fr.josselinonduty.snapchat.tools.DiagnosticsReport.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Diagnostics self-test")).setMessage(Loc.t(result)).setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        addToolRow(historyCard, "check-check", "Run message tools self-test", "BC03/BC04/BC08/BC09/BC10 local fixture checks", () -> {
            String result = fr.josselinonduty.snapchat.tools.MessageTools.runSelfTest(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Message tools self-test"))
                    .setMessage(Loc.t(result))
                    .setPositiveButton(Loc.t("Close"), null).show();
        }, true);
        contentBox.addView(historyCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
    }

    private void addPrefToggleRow(LinearLayout parent, String title, String desc, final String key, boolean def, boolean divider) {
        Context c = getContext();
        if (divider) {
            parent.addView(BC.hDivider(c), BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, BC.dp(c, 1f))), BC.dp(c, 14f), 0, 0, 0));
        }
        LinearLayout row = BC.horizontal(c);
        row.setPadding(BC.dp(c, 14f), BC.dp(c, 11f), BC.dp(c, 12f), BC.dp(c, 11f));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, title, 14.5f, BC.text(), true));
        TextView d = BC.text(c, desc, 11.5f, BC.dim());
        d.setPadding(0, BC.dp(c, 2f), 0, 0);
        texts.addView(d);
        row.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final ToggleView sw = new ToggleView(c);
        sw.setChecked(Prefs.getBool(key, def));
        sw.setOnCheckedChangeListener((view, checked) -> {
            Prefs.setBool(key, checked);
            rerender();
        });
        row.addView(sw, BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)));
        parent.addView(row);
    }

    private View accentSample(Context c, String label, int accent, int deletedColor, boolean deleted) {
        LinearLayout box = BC.vertical(c);
        box.setGravity(Gravity.CENTER);
        box.setBackground(BC.round(deleted ? (DeletedItems.alphaForBrightness(DeletedItems.brightness()) << 24) | (deletedColor & 0x00FFFFFF) : BC.chip(), BC.dpf(c, 10f)));
        TextView t = BC.text(c, label, 11.5f, BC.text(), true);
        t.setGravity(Gravity.CENTER);
        box.addView(t);
        return box;
    }

    private void editHighlightColor() {
        Context c = getContext();
        EditText input = new EditText(c);
        input.setSingleLine(true);
        input.setText(Prefs.getString(Prefs.BC_HIGHLIGHT_COLOR, DeletedItems.DEFAULT_COLOR));
        input.setHint(Loc.t("#F23F43"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Highlight colour"))
                .setView(input)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String raw = input.getText().toString().trim();
                    if (!raw.startsWith("#")) raw = "#" + raw;
                    try {
                        int parsed = Color.parseColor(raw);
                        Prefs.setString(Prefs.BC_HIGHLIGHT_COLOR, String.format(Locale.US, "#%06X", parsed & 0x00FFFFFF));
                        rerender();
                    } catch (Throwable t) {
                        Toast.makeText(activity, Loc.t("Use a hex colour such as #F23F43"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton(Loc.t("Default"), (d, w) -> {
                    Prefs.setString(Prefs.BC_HIGHLIGHT_COLOR, DeletedItems.DEFAULT_COLOR);
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editCustomBrightness() {
        Context c = getContext();
        EditText input = new EditText(c);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(DeletedItems.brightness()));
        input.setHint(Loc.t("0-100"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Custom brightness (0-100)"))
                .setView(input)
                .setPositiveButton(Loc.t("Apply"), (d, w) -> {
                    try {
                        int v = Integer.parseInt(input.getText().toString().trim());
                        Prefs.setInt(Prefs.BC_HIGHLIGHT_BRIGHTNESS, Math.max(0, Math.min(100, v)));
                        rerender();
                    } catch (Throwable t) {
                        Toast.makeText(activity, Loc.t("Enter a number from 0 to 100"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void renderAbout() {
        Context c = getContext();
        headerBox.addView(topBar("About & Troubleshooting", true));
        LinearLayout card = BC.vertical(c);
        card.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        card.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
        card.addView(BC.text(c, hubTitle() + " " + VERSION, 17f, BC.text(), true));
        TextView body = BC.text(c, snapVersionLine() + "\n" + Loc.t("No root, no WebView, no launcher icon, no floating overlay.") + "\n" + Loc.t("Entry: Chat \u22EF \u2192 Patch menu \u00B7 Deleted Chats & Snaps \u00B7 Friend Notes."), 12.5f, BC.dim());
        body.setLineSpacing(BC.dpf(c, 3f), 1.05f);
        body.setPadding(0, BC.dp(c, 8f), 0, 0);
        card.addView(body);
        TextView flags = BC.text(c, Loc.t("Hooks") + ": " + flagLine() + "\n" + Loc.t("Manifest patch defaults loaded") + ": " + manifestOptionCount()
                + " \u00b7 " + Loc.t("registry entries") + ": " + FeatureRegistry.features().size(), 11.5f, BC.faint());
        flags.setPadding(0, BC.dp(c, 10f), 0, 0);
        card.addView(flags);
        addToolRow(card, "info", "Troubleshooting report", "Dynamic version, hooks, manifest defaults, memory and registry counts", this::showTroubleshootingReport, true);
        contentBox.addView(card, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        LinearLayout credits = BC.vertical(c);
        credits.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        credits.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        TextView cr = BC.text(c, "Base: josselinonduty/morphe-patches (GPLv3)\nUI & feature inspiration: Bettercord-Patches by Kevz-ozz (GPLv3)\nReusable port hooks: hollowify / PurrfectSnap\nUI uses Snapchat's own Settings layout, SnapButtonView and SnapSwitch\nFakeTraveler, SnapGlass, AutoSnapSender ideas credited in README.", 12f, BC.dim());
        cr.setLineSpacing(BC.dpf(c, 3f), 1.05f);
        credits.addView(cr);
        contentBox.addView(credits);
    }

    private String flagLine() {
        List<String> flags = new ArrayList<>();
        flags.add(FeatureFlags.menu ? "menu" : "menu?");
        flags.add(FeatureFlags.ads ? "ads" : "ads-");
        flags.add(FeatureFlags.privacy ? "privacy" : "privacy-");
        flags.add(FeatureFlags.traveler ? "traveler" : "traveler-");
        flags.add(FeatureFlags.vault ? "vault" : "vault-");
        flags.add(FeatureFlags.messages ? "messages" : "messages-");
        flags.add(FeatureFlags.fakeScore ? "fake-score" : "fake-score-");
        flags.add(FeatureFlags.ssl ? "ssl-unpin" : "ssl-unpin-");
        return android.text.TextUtils.join(" \u00B7 ", flags);
    }

    // ------------------------------------------------------------------ features list

    private void renderPresets() {
        Context c = getContext();
        headerBox.addView(topBar("Presets", true));
        int[] counts = FeatureRegistry.counts();
        int builtinCount = PresetStore.builtins().size();
        int customCount = PresetStore.customPresets().size();

        LinearLayout info = BC.vertical(c);
        info.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        info.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
        info.addView(BC.text(c, "Snapchat-oriented presets", 16f, BC.text(), true));
        TextView meta = BC.text(c, builtinCount + " built-in \u00b7 " + customCount + " custom \u00b7 " + counts[0] + " of " + counts[1] + " active", 12f, BC.dim());
        meta.setPadding(0, BC.dp(c, 4f), 0, BC.dp(c, 8f));
        info.addView(meta);
        info.addView(BC.text(c, "Preview every change, skip and restart before applying. Sensitive actions, permissions and audit-only keys are excluded. Custom presets snapshot both toggles and choices.", 11.5f, BC.dim()));
        LinearLayout actions = BC.horizontal(c);
        actions.setPadding(0, BC.dp(c, 10f), 0, 0);
        actions.addView(smallActionButton(c, "pencil", "Save current as preset", this::showSavePresetDialog), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 8f), 0));
        if (PresetStore.hasUndo()) {
            actions.addView(smallActionButton(c, "restore", "Undo last apply", () -> {
                int n = PresetStore.undoLast();
                Toast.makeText(activity, Loc.t("Restored ") + n + Loc.t(" setting(s)"), Toast.LENGTH_SHORT).show();
                rerender();
            }));
        }
        info.addView(actions);
        contentBox.addView(info, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        sectionLabel("Built-in presets");
        LinearLayout builtCard = BC.vertical(c);
        builtCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        int n = 0;
        for (final PresetStore.Preset p : PresetStore.builtins()) {
            PresetStore.Preview pr = PresetStore.preview(p);
            String desc = Loc.t(p.desc) + " \u00b7 " + pr.changes.size() + " " + Loc.t("change(s)") + (pr.skips.isEmpty() ? "" : ", " + pr.skips.size() + " " + Loc.t("skipped"));
            addSettingsRow(builtCard, "layout-grid", p.title, desc, null, () -> showPresetPreview(p), n > 0);
            n++;
        }
        if (n == 0) {
            TextView empty = BC.text(c, "No built-in presets have available settings in this build.", 12.5f, BC.dim());
            empty.setPadding(BC.dp(c, 14f), BC.dp(c, 14f), BC.dp(c, 14f), BC.dp(c, 14f));
            builtCard.addView(empty);
        }
        contentBox.addView(builtCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        sectionLabel("Custom presets");
        LinearLayout customCard = BC.vertical(c);
        customCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        List<PresetStore.Preset> customs = PresetStore.customPresets();
        int cn = 0;
        for (final PresetStore.Preset p : customs) {
            PresetStore.Preview pr = PresetStore.preview(p);
            String desc = Loc.t(p.desc) + " \u00b7 " + pr.changes.size() + " " + Loc.t("change(s)") + " \u00b7 " + Loc.t("tap to preview or delete");
            addSettingsRow(customCard, "bookmark", p.title, desc, null, () -> showPresetPreview(p), cn > 0);
            cn++;
        }
        if (cn == 0) {
            TextView empty = BC.text(c, "No custom presets yet. Tap Save current as preset to store today's supported toggles and choices.", 12.5f, BC.dim());
            empty.setPadding(BC.dp(c, 14f), BC.dp(c, 14f), BC.dp(c, 14f), BC.dp(c, 14f));
            customCard.addView(empty);
        }
        contentBox.addView(customCard);
    }

    private void showSavePresetDialog() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setHint(Loc.t("Preset name"));
        input.setSingleLine(true);
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 14f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Save custom preset"))
                .setMessage(Loc.t("Captures current supported toggles and choice values; excludes sensitive, permission and audit-only keys."))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    PresetStore.Preset saved = PresetStore.saveCurrentAsCustom(input.getText() == null ? "" : input.getText().toString());
                    if (saved == null) {
                        Toast.makeText(activity, Loc.t("Enter a preset name"), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(activity, Loc.t("Saved preset: ") + saved.title, Toast.LENGTH_SHORT).show();
                        rerender();
                    }
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void showPresetPreview(final PresetStore.Preset p) {
        final PresetStore.Preview pr = PresetStore.preview(p);
        StringBuilder sb = new StringBuilder();
        if (pr.changes.isEmpty()) {
            sb.append(Loc.t("No setting changes; current values already match this preset.")).append("\n");
        } else {
            sb.append(Loc.t("Changes")).append(" (").append(pr.changes.size()).append("):\n");
            for (PresetStore.Change ch : pr.changes) {
                sb.append("\u2022 ").append(Loc.t(ch.title)).append(": ").append(Loc.t(ch.oldLabel)).append(" \u2192 ").append(Loc.t(ch.newLabel)).append("\n");
            }
        }
        if (!pr.skips.isEmpty()) {
            sb.append("\n").append(Loc.t("Skipped")).append(" (").append(pr.skips.size()).append("):\n");
            for (String s : pr.skips) sb.append("\u2022 ").append(s).append("\n");
        }
        if (!pr.restarts.isEmpty()) {
            sb.append("\n").append(Loc.t("Restarts")).append(" (").append(pr.restarts.size()).append("):\n");
            for (String s : pr.restarts) sb.append("\u2022 ").append(s).append("\n");
        }
        if (!pr.unchanged.isEmpty()) {
            sb.append("\n").append(Loc.t("Unchanged")).append(": ").append(pr.unchanged.size()).append(" ").append(Loc.t("setting(s) already at target.")).append("\n");
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t(p.title))
                .setMessage(sb.toString().trim());
        if (!pr.changes.isEmpty()) {
            b.setPositiveButton(Loc.t("Apply"), (d, w) -> {
                int applied = PresetStore.apply(p);
                Toast.makeText(activity, Loc.t(p.title) + Loc.t(" applied: ") + applied + Loc.t(" change(s)"), Toast.LENGTH_SHORT).show();
                rerender();
            });
        } else {
            b.setPositiveButton(Loc.t("Close"), null);
        }
        if (!p.builtin) {
            b.setNeutralButton(Loc.t("Delete"), (d, w) -> confirmDeletePreset(p));
        }
        b.setNegativeButton(Loc.t("Cancel"), null);
        b.show();
    }

    private void confirmDeletePreset(final PresetStore.Preset p) {
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Delete custom preset \"") + p.title + Loc.t("\"?"))
                .setMessage(Loc.t("Removes only the saved preset; current settings are untouched."))
                .setPositiveButton(Loc.t("Delete"), (d, w) -> {
                    boolean removed = PresetStore.deleteCustom(p.id);
                    Toast.makeText(activity, removed ? Loc.t("Deleted preset: ") + p.title : Loc.t("Preset not found"), Toast.LENGTH_SHORT).show();
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private String normQuery(String raw) {
        String s = raw == null ? "" : raw.trim().toLowerCase(Locale.US);
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }

    private boolean raMatches(RemoveAnythingCatalog.Entry e, String q) {
        if (q == null || q.isEmpty()) return true;
        String hay = normQuery(e.title + " " + e.label + " " + e.id + " " + e.prefKey + " " + e.screen + " " + e.mode);
        return hay.contains(q);
    }

    private android.graphics.drawable.Drawable dashedEditorOutline(Context c) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(BC.card());
        gd.setCornerRadius(BC.dpf(c, 12f));
        try {
            gd.setStroke(Math.max(1, BC.dp(c, 1f)), BC.accent(c), BC.dp(c, 4f), BC.dp(c, 3f));
        } catch (Throwable t) {
            gd.setStroke(Math.max(1, BC.dp(c, 1f)), BC.accent(c));
        }
        return gd;
    }

    private void renderRemoveAnything() {
        Context c = getContext();
        headerBox.addView(topBar("Remove Anything", true));
        final int eligible = RemoveAnythingCatalog.eligibleCount();
        int active = RemoveAnythingCatalog.activeCount();

        LinearLayout summary = BC.vertical(c);
        summary.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        summary.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
        summary.addView(BC.text(c, active + " of " + eligible + " optional controls hidden", 16f, BC.text(), true));
        TextView sub = BC.text(c, "244 mapped visibility rules by screen \u00b7 " + RemoveAnythingCatalog.protectedCount()
                + " preserved targets \u00b7 " + RemoveAnythingCatalog.ambiguousCount() + " ambiguous labels kept in ledger", 11.5f, BC.dim());
        sub.setPadding(0, BC.dp(c, 4f), 0, BC.dp(c, 8f));
        summary.addView(sub);
        LinearLayout btnRow = BC.horizontal(c);
        if (!RemoveAnythingEditor.isActive()) {
            btnRow.addView(smallActionButton(c, "pencil", "Edit controls", () -> {
                RemoveAnythingEditor.start();
                UpsellHider.refresh(activity);
                rerender();
            }), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 8f), 0));
        } else {
            btnRow.addView(smallActionButton(c, "check-check", "Done", () -> {
                RemoveAnythingEditor.stop();
                rerender();
            }), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 8f), 0));
        }
        if (RemoveAnythingEditor.hasUndo()) {
            btnRow.addView(smallActionButton(c, "restore", "Undo", () -> {
                int restored = RemoveAnythingEditor.undo();
                Toast.makeText(activity, Loc.t("Restored ") + restored + Loc.t(" control(s)"), Toast.LENGTH_SHORT).show();
                rerender();
            }));
        }
        summary.addView(btnRow);
        if (RemoveAnythingEditor.isActive()) {
            TextView editHint = BC.text(c, "Edit session active \u00b7 temporary (exits on relaunch). Close this panel to browse Snapchat: eligible controls show a fine dashed outline and \u00d7 badge in place; tap \u00d7 to confirm exact control and screen. Done commits, Undo reverts this session.", 11.5f, BC.accent(c));
            editHint.setPadding(0, BC.dp(c, 8f), 0, 0);
            summary.addView(editHint);
        }
        if (active > 0) {
            TextView restoreAll = BC.badge(c, "Restore all hidden controls", BC.onAccent(c), BC.accent(c));
            restoreAll.setPadding(BC.dp(c, 13f), BC.dp(c, 8f), BC.dp(c, 13f), BC.dp(c, 8f));
            restoreAll.setContentDescription(Loc.t("Restore all hidden controls"));
            restoreAll.setOnClickListener(v -> confirmRestoreAll());
            summary.addView(restoreAll, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, BC.dp(c, 10f), 0, 0));
        }
        contentBox.addView(summary, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        EditText searchField = new EditText(c);
        searchField.setHint(Loc.t("Search by screen, label or rule key"));
        searchField.setText(raQuery);
        searchField.setSingleLine(true);
        searchField.setHintTextColor(BC.faint());
        searchField.setTextColor(BC.text());
        searchField.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14.5f);
        searchField.setBackground(BC.round(BC.card(), BC.dpf(c, 12f)));
        searchField.setPadding(BC.dp(c, 14f), BC.dp(c, 11f), BC.dp(c, 14f), BC.dp(c, 11f));
        contentBox.addView(searchField, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 44f)), 0, 0, 0, BC.dp(c, 10f)));

        final LinearLayout listBox = BC.vertical(c);
        contentBox.addView(listBox, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                raQuery = s == null ? "" : s.toString();
                populateRemoveAnythingList(listBox);
            }
        });
        populateRemoveAnythingList(listBox);
    }

    private void populateRemoveAnythingList(LinearLayout listBox) {
        Context c = getContext();
        listBox.removeAllViews();
        String q = normQuery(raQuery);
        int shownScreens = 0;
        for (String screen : RemoveAnythingCatalog.screens()) {
            List<RemoveAnythingCatalog.Entry> list = new ArrayList<>();
            int hiddenInScreen = 0;
            int totalInScreen = 0;
            for (RemoveAnythingCatalog.Entry e : RemoveAnythingCatalog.entries()) {
                if (!e.eligible || !e.screen.equals(screen)) continue;
                totalInScreen++;
                if (RemoveAnythingEditor.isHidden(e)) hiddenInScreen++;
                if (raMatches(e, q)) list.add(e);
            }
            if (list.isEmpty()) continue;
            java.util.Collections.sort(list, (a, b) -> {
                boolean ah = RemoveAnythingEditor.isHidden(a);
                boolean bh = RemoveAnythingEditor.isHidden(b);
                if (ah != bh) return ah ? -1 : 1;
                int sc = a.screen.compareToIgnoreCase(b.screen);
                if (sc != 0) return sc;
                return a.title.compareToIgnoreCase(b.title);
            });
            LinearLayout block = BC.vertical(c);
            block.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            block.setClipToOutline(true);
            LinearLayout header = BC.vertical(c);
            header.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 14f), BC.dp(c, 10f));
            header.addView(BC.text(c, screen, 15f, BC.text(), true));
            header.addView(BC.text(c, hiddenInScreen + " hidden \u00b7 " + totalInScreen + " mapped eligible rules" + (list.size() != totalInScreen ? " \u00b7 " + list.size() + " shown" : ""), 11.5f, BC.dim()));
            block.addView(header);
            for (RemoveAnythingCatalog.Entry e : list) {
                block.addView(BC.hDivider(c), BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, BC.dp(c, 1f))), BC.dp(c, 14f), 0, 0, 0));
                block.addView(removeAnythingRow(c, e));
            }
            listBox.addView(block, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            shownScreens++;
        }
        if (shownScreens == 0) {
            TextView empty = BC.text(c, "No visibility rules match \"" + raQuery + "\"", 13f, BC.dim());
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, BC.dp(c, 24f), 0, BC.dp(c, 24f));
            listBox.addView(empty, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        LinearLayout note = BC.vertical(c);
        note.setBackground(BC.round(BC.cardAlt(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        note.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 14f), BC.dp(c, 12f));
        note.addView(BC.text(c, "Preserved & ledger-only", 13.5f, BC.text(), true));
        TextView nt = BC.text(c, RemoveAnythingCatalog.protectedCount() + " protected targets and " + RemoveAnythingCatalog.ambiguousCount()
                + " ambiguous labels stay in the 409 ledger and are never offered for hiding here. Settings, Back, consent, destructive confirmations, reporting, blocking, account security and content disclosures remain reachable.", 11.5f, BC.dim());
        nt.setPadding(0, BC.dp(c, 4f), 0, 0);
        note.addView(nt);
        listBox.addView(note, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View removeAnythingRow(Context c, final RemoveAnythingCatalog.Entry e) {
        boolean active = RemoveAnythingEditor.isHidden(e);
        LinearLayout row = BC.horizontal(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(BC.dp(c, 12f), BC.dp(c, 9f), BC.dp(c, 10f), BC.dp(c, 9f));
        if (RemoveAnythingEditor.isActive()) {
            row.setBackground(dashedEditorOutline(c));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.leftMargin = BC.dp(c, 10f);
            rlp.rightMargin = BC.dp(c, 10f);
            rlp.topMargin = BC.dp(c, 3f);
            rlp.bottomMargin = BC.dp(c, 3f);
            row.setLayoutParams(rlp);
        } else {
            row.setBackground(new ColorDrawable(Color.TRANSPARENT));
        }
        row.setContentDescription(e.title + Loc.t(", ") + (active ? "hidden" : "shown") + Loc.t(", ") + e.screen);
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, e.title, 14f, BC.text(), true));
        TextView d = BC.text(c, (active ? "Hidden \u00b7 " : "Shown \u00b7 ") + "label \u201c" + e.label + "\u201d \u00b7 " + (e.prefix ? "prefix" : "exact") + " \u00b7 " + e.id, 11.5f, active ? BC.accent(c) : BC.dim());
        d.setSingleLine(true);
        d.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(d);
        row.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (RemoveAnythingEditor.isActive()) {
            TextView x = BC.text(c, "\u00d7", 22f, BC.accent(c), true);
            x.setGravity(Gravity.CENTER);
            x.setPadding(BC.dp(c, 12f), BC.dp(c, 4f), BC.dp(c, 12f), BC.dp(c, 4f));
            x.setContentDescription(Loc.t("Review ") + e.title + Loc.t(" on ") + e.screen);
            x.setOnClickListener(v -> showRemoveConfirm(e));
            row.addView(x);
        } else if (active) {
            TextView back = BC.badge(c, "Bring back", BC.onAccent(c), BC.accent(c));
            back.setPadding(BC.dp(c, 12f), BC.dp(c, 7f), BC.dp(c, 12f), BC.dp(c, 7f));
            back.setContentDescription(Loc.t("Bring back ") + e.title);
            back.setOnClickListener(v -> setRuleValue(e, false));
            row.addView(back);
        }
        return row;
    }

    private void showRemoveConfirm(final RemoveAnythingCatalog.Entry e) {
        final boolean active = RemoveAnythingEditor.isHidden(e);
        final boolean willHide = !active;
        String msg = "Control label: \u201c" + e.label + "\u201d\nScreen: " + e.screen + "\nRule key: " + e.id + " \u00b7 " + e.mode
                + " \u00b7 " + (e.prefix ? "prefix labels" : "exact label") + "\n\n"
                + (willHide ? "Only this identified optional label is hidden. Settings, Back, consent, destructive confirmations, reporting, blocking, account security and content disclosures stay reachable."
                : "The control returns immediately on the identified screen.");
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(willHide ? Loc.t("Hide this control?") : Loc.t("Bring back this control?"))
                .setMessage(Loc.t(msg))
                .setPositiveButton(willHide ? Loc.t("Hide") : Loc.t("Bring back"), (d, w) -> setRuleValue(e, willHide))
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void setRuleValue(RemoveAnythingCatalog.Entry e, boolean value) {
        if (e == null || !e.eligible) return;
        RemoveAnythingEditor.setRule(e, value);
        rerender();
    }

    private void confirmRestoreAll() {
        final int active = RemoveAnythingCatalog.activeCount();
        if (active == 0) {
            Toast.makeText(activity, Loc.t("No hidden controls to restore"), Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Restore all hidden controls?"))
                .setMessage(Loc.t("Bring back all ") + active + Loc.t(" hidden optional label(s). Other settings, edit history and saved media are untouched."))
                .setPositiveButton(Loc.t("Restore all"), (d, w) -> {
                    int n = RemoveAnythingEditor.restoreAll();
                    Toast.makeText(activity, Loc.t("Restored ") + n + Loc.t(" control(s)"), Toast.LENGTH_SHORT).show();
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void renderStyle() {
        Context c = getContext();
        headerBox.addView(topBar("Extensions & Styling", true));
        LinearLayout meta = BC.horizontal(c);
        meta.setGravity(Gravity.CENTER);
        meta.addView(BC.text(c, "Current theme, icon treatment and interface editor", 12.5f, BC.dim()));
        contentBox.addView(meta, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, BC.dp(c, 2f), 0, BC.dp(c, 10f)));

        sectionLabel("Appearance");
        LinearLayout appearance = BC.vertical(c);
        appearance.setBackground(BC.round(BC.card(), BC.dpf(c, 16f)));
        addSettingsRow(appearance, "layout-grid", "Themes & Look", "Theme, accent, blur and app appearance controls", null,
                () -> openFeatures("look"), true);
        addPrefToggleRow(appearance, "Liquid glass navbar", "Floating frosted-glass capsule on Snapchat's bottom tab bar", fr.josselinonduty.snapchat.ui.LiquidGlassNav.PREF_KEY, true, true);
        String activePack = fr.josselinonduty.snapchat.tools.IconPacks.label(
                fr.josselinonduty.snapchat.tools.IconPacks.activePack());
        addSettingsRow(appearance, "sparkles", "Icon pack preview", Loc.t("Active: ") + activePack + " \u00b7 " + Loc.t("preview Regular/Bold/Light, apply or cancel"), null,
                this::showIconPackPreview, true);
        addPrefToggleRow(appearance, "Performance mode", "Skip panel blur, slide motion and wallpaper; solid cards", Prefs.PERFORMANCE_MODE, false, true);
        addPrefToggleRow(appearance, "Custom in-app branding", "Use your own hub title and subtitle", Prefs.BC_INAPP_BRANDING, false, true);
        addSettingsRow(appearance, "pencil", "Edit hub title & subtitle", Loc.t("Current: ") + hubTitle() + " \u00b7 " + hubSubtitle(), null,
                this::editBrandingDialog, true);
        addSettingsRow(appearance, "image", "Panel wallpaper", "Gradient backdrop: Off, Aurora, Midnight, Ember, Ocean, Sunset", null,
                () -> openDetail("panel_wallpaper"), true);
        addSettingsRow(appearance, "paintbrush", "Theme JSON", "bg, card, cardAlt, text, dim, chip, accent \u00b7 reset overrides", null,
                this::editCustomTheme, true);
        addSettingsRow(appearance, "eye-off", "Deleted Chats & Snaps appearance", "Tint, bar widths, brightness and edit-history visibility", null,
                () -> openDetail("keep_deleted"), true);
        addSettingsRow(appearance, "eye-off", "Remove Anything", RemoveAnythingCatalog.activeCount() + " hidden of " + RemoveAnythingCatalog.eligibleCount()
                + " optional controls \u00b7 244 visibility rules by screen", null, () -> navigate("remove_anything"), true);
        contentBox.addView(appearance, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
    }

    private void renderFeatures() {
        Context c = getContext();
        headerBox.addView(topBar("Features", true));

        LinearLayout searchRow = BC.horizontal(c);
        EditText searchField = new EditText(c);
        searchField.setHint(Loc.t("Search"));
        searchField.setText(search);
        searchField.setSingleLine(true);
        searchField.setHintTextColor(BC.faint());
        searchField.setTextColor(BC.text());
        searchField.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14.5f);
        searchField.setBackground(BC.round(BC.card(), BC.dpf(c, 12f)));
        searchField.setPadding(BC.dp(c, 14f), BC.dp(c, 11f), BC.dp(c, 14f), BC.dp(c, 11f));
        searchRow.addView(searchField, BC.margins(BC.lp(0, BC.dp(c, 44f), 1f), 0, 0, BC.dp(c, 8f), 0));
        TextView editBtn = BC.badge(c, catalogueEdit ? "Done" : "Edit", BC.text(), BC.chip());
        editBtn.setPadding(BC.dp(c, 13f), BC.dp(c, 9f), BC.dp(c, 13f), BC.dp(c, 9f));
        editBtn.setContentDescription(catalogueEdit ? Loc.t("Done editing catalogue") : Loc.t("Edit catalogue"));
        editBtn.setOnClickListener(v -> { catalogueEdit = !catalogueEdit; rerender(); });
        searchRow.addView(editBtn, BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        contentBox.addView(searchRow, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        int[] counts = FeatureRegistry.counts();
        TextView countPill = BC.badge(c, counts[0] + "/" + counts[1] + " active", BC.onAccent(c), BC.accent(c));
        android.widget.HorizontalScrollView chipScroll = new android.widget.HorizontalScrollView(c);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipsRow = BC.horizontal(c);
        chipsRow.addView(countPill, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 8f), 0));
        int[] chipValues = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        String[] chipLabels = {"All", "On", "Off", "Categories", "Starred", "Recent", "New", "Beta", "Account Risk", "Reset"};
        for (int i = 0; i < chipValues.length; i++) {
            final int val = chipValues[i];
            if (val == 4 && pinnedIds().isEmpty()) continue;
            if (val == 5 && recentIds().isEmpty()) continue;
            if ((val == 6 || val == 7 || val == 8 || val == 9) && filterCount(val) == 0) continue;
            TextView chip = BC.badge(c, chipLabels[i], filter == val ? BC.onAccent(c) : BC.text(), filter == val ? BC.accent(c) : BC.cardAlt());
            chip.setPadding(BC.dp(c, 13f), BC.dp(c, 8f), BC.dp(c, 13f), BC.dp(c, 8f));
            chip.setContentDescription(Loc.t("Filter ") + chipLabels[i]);
            chip.setOnClickListener(v -> { filter = val; rerender(); });
            chipsRow.addView(chip, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        }
        chipScroll.addView(chipsRow);
        contentBox.addView(chipScroll, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        if (filter == 3 || focusCategory != null) {
            android.widget.HorizontalScrollView catScroll = new android.widget.HorizontalScrollView(c);
            catScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout catRow = BC.horizontal(c);
            TextView allCat = BC.badge(c, "All categories", focusCategory == null ? BC.onAccent(c) : BC.text(), focusCategory == null ? BC.accent(c) : BC.cardAlt());
            allCat.setPadding(BC.dp(c, 12f), BC.dp(c, 7f), BC.dp(c, 12f), BC.dp(c, 7f));
            allCat.setOnClickListener(v -> { focusCategory = null; rerender(); });
            catRow.addView(allCat, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
            for (FeatureRegistry.Category cat : FeatureRegistry.categories()) {
                boolean sel = cat.id.equals(focusCategory);
                TextView cc = BC.badge(c, cat.title, sel ? BC.onAccent(c) : BC.text(), sel ? BC.accent(c) : BC.cardAlt());
                cc.setPadding(BC.dp(c, 12f), BC.dp(c, 7f), BC.dp(c, 12f), BC.dp(c, 7f));
                cc.setContentDescription(Loc.t("Category ") + cat.title);
                cc.setOnClickListener(v -> { focusCategory = cat.id; filter = 3; rerender(); });
                catRow.addView(cc, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
            }
            catScroll.addView(catRow);
            contentBox.addView(catScroll, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));
        }

        String q = search == null ? "" : search.trim();
        if (q.isEmpty() && filter == 0) {
            LinearLayout controls = BC.horizontal(c);
            controls.addView(smallActionButton(c, "chevron-down", "Expand all", () -> {
                for (FeatureRegistry.Category cat : FeatureRegistry.categories()) expanded.add(cat.id);
                rerender();
            }), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 8f), 0));
            controls.addView(smallActionButton(c, "chevron-right", "Collapse all", () -> { expanded.clear(); rerender(); }));
            contentBox.addView(controls, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));
        }
        if (catalogueEdit) {
            TextView hint = BC.text(c, "Catalogue edit: the eye hides a row from this browser only; its setting and Snapchat UI stay untouched. Restore from Hidden features.", 11.5f, BC.dim());
            hint.setPadding(0, 0, 0, BC.dp(c, 8f));
            contentBox.addView(hint);
        }

        if (q.isEmpty() && filter == 0) {
            List<String> pinnedNow = pinnedIds();
            if (!pinnedNow.isEmpty()) {
                sectionLabel("Pinned items");
                LinearLayout pinnedBox = BC.vertical(c);
                pinnedBox.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
                boolean firstPin = true;
                for (String pid : pinnedNow) {
                    FeatureRegistry.Feature pf = FeatureRegistry.byId(pid);
                    if (pf == null || isHidden(pid)) continue;
                    if (!firstPin) pinnedBox.addView(BC.hDivider(c), BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, BC.dp(c, 1f))), BC.dp(c, 58f), 0, 0, 0));
                    firstPin = false;
                    pinnedBox.addView(featureRow(c, pf, () -> rerender(), () -> openDetail(pf.id)));
                }
                if (!firstPin) contentBox.addView(pinnedBox, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            }
        }

        LinearLayout listBox = BC.vertical(c);
        contentBox.addView(listBox, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Runnable[] repopulate = new Runnable[1];
        repopulate[0] = () -> populateFeatureList(listBox, countPill, repopulate[0]);
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                search = s == null ? "" : s.toString();
                populateFeatureList(listBox, countPill, repopulate[0]);
            }
        });
        populateFeatureList(listBox, countPill, repopulate[0]);
        if (scroll != null && !search.isEmpty()) {
            searchField.setSelection(searchField.getText().length());
        }
    }

    private int filterCount(int val) {
        int n = 0;
        for (FeatureRegistry.Feature f : FeatureRegistry.features()) {
            if (isHidden(f.id)) continue;
            if (filterAllows(f, val)) n++;
        }
        return n;
    }

    private boolean filterAllows(FeatureRegistry.Feature f, int val) {
        if (f == null) return false;
        switch (val) {
            case 1: return FeatureRegistry.isOn(f);
            case 2: return !FeatureRegistry.isOn(f);
            case 3: return true;
            case 4: return isPinned(f.id);
            case 5: return recentIds().contains(f.id);
            case 6: return isNewFeature(f);
            case 7: return "Experimental".equalsIgnoreCase(f.tag);
            case 8: return RISK_IDS.contains(f.id);
            case 9: return isChangedFromDefault(f);
            default: return true;
        }
    }

    private static final Set<String> NEW_IDS = new HashSet<>(Arrays.asList(
            "friend_notes", "friend_feed_preview", "message_indicators", "hide_ai_rows",
            "hide_sponsored_rows", "hide_upsell_rows", "block_chat_ad_request", "compact_rows",
            "show_cat_blurb", "show_tool_desc", "show_version_badge", "friend_notes"));
    private static final Set<String> RISK_IDS = new HashSet<>(Arrays.asList(
            "plus_entitlement", "plus_features", "plus_spoof", "fake_score", "fake_streak",
            "device_spoofer", "cof_override", "config_override", "send_override", "auto_reply",
            "auto_open_snaps", "auto_read", "auto_delete_sent", "schedule", "auto_spotlight",
            "travel_enable", "travel_boot", "account_switcher", "stealth", "meo_bypass"));

    private boolean isNewFeature(FeatureRegistry.Feature f) {
        return f != null && NEW_IDS.contains(f.id);
    }

    private boolean isChangedFromDefault(FeatureRegistry.Feature f) {
        if (f == null || !FeatureRegistry.available(f)) return false;
        if (f.kind == FeatureRegistry.KIND_STEALTH) return Prefs.isStealth();
        if (f.kind == FeatureRegistry.KIND_CHOICE) return Prefs.getIntRaw(f.prefKey, PresetStore.choiceDefault(f)) != PresetStore.choiceDefault(f);
        return Prefs.getBoolRaw(f.prefKey, f.def) != f.def;
    }

    private Set<String> hiddenFeatureSet() {
        Set<String> out = new HashSet<>();
        String raw = Prefs.getString(Prefs.BC_HIDDEN_FEATURES, "");
        if (raw == null) return out;
        for (String part : raw.split(",")) {
            String id = part.trim();
            if (!id.isEmpty()) out.add(id);
        }
        return out;
    }

    private boolean isHidden(String id) {
        return id != null && hiddenFeatureSet().contains(id);
    }

    private void setHiddenFeature(String id, boolean hidden) {
        if (id == null) return;
        Set<String> ids = hiddenFeatureSet();
        if (hidden) ids.add(id); else ids.remove(id);
        StringBuilder sb = new StringBuilder();
        for (String x : ids) {
            if (sb.length() > 0) sb.append(',');
            sb.append(x);
        }
        Prefs.setString(Prefs.BC_HIDDEN_FEATURES, sb.toString());
    }

    private List<String> recentIds() {
        List<String> out = new ArrayList<>();
        String raw = Prefs.getString(Prefs.BC_RECENT_FEATURES, "");
        if (raw == null) return out;
        for (String part : raw.split(",")) {
            String id = part.trim();
            if (!id.isEmpty() && !out.contains(id) && FeatureRegistry.byId(id) != null) out.add(id);
        }
        return out;
    }

    private void noteRecent(String id) {
        if (id == null || FeatureRegistry.byId(id) == null) return;
        List<String> ids = recentIds();
        ids.remove(id);
        ids.add(0, id);
        while (ids.size() > 8) ids.remove(ids.size() - 1);
        StringBuilder sb = new StringBuilder();
        for (String x : ids) {
            if (sb.length() > 0) sb.append(',');
            sb.append(x);
        }
        Prefs.setString(Prefs.BC_RECENT_FEATURES, sb.toString());
    }

    private boolean pausedNow() {
        return Prefs.getBool(Prefs.BC_PAUSED, false);
    }

    private LinearLayout smallActionButton(Context c, String icon, String label, Runnable onClick) {
        LinearLayout b = BC.horizontal(c);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), BC.dp(c, 8f));
        b.setBackground(BC.pressable(BC.round(BC.chip(), BC.dpf(c, 14f)), BC.alpha(BC.accent(c), 0.16f)));
        b.setClickable(true);
        b.setContentDescription(Loc.t(label));
        b.addView(BC.icon(c, icon, 16, false), BC.margins(BC.lp(BC.dp(c, 16f), BC.dp(c, 16f)), 0, 0, BC.dp(c, 6f), 0));
        b.addView(BC.text(c, label, 12.5f, BC.text(), true));
        b.setOnClickListener(v -> onClick.run());
        return b;
    }

    private FrameLayout iconTap(Context c, String key, int sizeDp, String contentDesc, Runnable onClick) {
        FrameLayout box = new FrameLayout(c);
        box.setContentDescription(Loc.t(contentDesc));
        IconView iv = new IconView(c, key, sizeDp, BC.faint());
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(BC.dp(c, sizeDp), BC.dp(c, sizeDp));
        ilp.gravity = Gravity.CENTER;
        box.addView(iv, ilp);
        box.setPadding(BC.dp(c, 8f), BC.dp(c, 8f), BC.dp(c, 8f), BC.dp(c, 8f));
        box.setClickable(true);
        box.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.10f)));
        box.setOnClickListener(v -> onClick.run());
        return box;
    }

    private TextView filterChip(String label, int value) {
        Context c = getContext();
        TextView tv = BC.badge(c, label, BC.text(), BC.cardAlt());
        tv.setPadding(BC.dp(c, 15f), BC.dp(c, 8f), BC.dp(c, 15f), BC.dp(c, 8f));
        tv.setOnClickListener(v -> {});
        return tv;
    }

    private void styleChip(TextView tv, boolean selected, int accent) {
        tv.setBackground(BC.round(selected ? accent : BC.cardAlt(), BC.dpf(getContext(), 18f)));
        tv.setTextColor(selected ? BC.onAccent(getContext()) : BC.text());
    }

    private boolean matches(FeatureRegistry.Feature f) {
        if (isHidden(f.id)) return false;
        if (!filterAllows(f, filter)) return false;
        String q = search == null ? "" : java.text.Normalizer.normalize(search.trim().toLowerCase(Locale.US), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        if (q.isEmpty()) return true;
        FeatureRegistry.Category cat = FeatureRegistry.category(f.category);
        String catTitle = cat == null ? "" : cat.title + " " + cat.id + " " + cat.blurb;
        RemoveAnythingCatalog.Entry ra = RemoveAnythingCatalog.byId(f.id);
        String raHint = ra == null ? "" : (ra.screen + " " + ra.label + " remove anything visibility rule " + ra.mode);
        String hay = java.text.Normalizer.normalize((f.title + " " + f.desc + " " + Loc.t(f.title) + " " + Loc.t(f.desc) + " " + f.id + " " + f.category + " " + catTitle + " " + f.tag + " " + featureAliases(f) + " " + raHint), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.US);
        if (hay.contains(q)) return true;
        for (String token : q.split("\\s+")) {
            if (token.length() < 3) continue;
            for (String word : hay.split("[^a-z0-9_]+")) {
                if (word.length() < 3) continue;
                if (word.startsWith(token) || (token.length() >= 4 && editDistanceAtMostOne(token, word))) return true;
            }
        }
        return false;
    }

    private String featureAliases(FeatureRegistry.Feature f) {
        if ("friend_notes".equals(f.id)) return "friend note private note friendship profile local note";
        if ("keep_deleted".equals(f.id) || "restore_deleted".equals(f.id) || "deleted_marker".equals(f.id) || "restore_db".equals(f.id))
            return "deleted chats snaps edit history highlight style saved copy dismiss deleted message snap";
        if ("friend_feed_preview".equals(f.id)) return "preview row feed";
        if ("theme_mode".equals(f.id)) return "amoled light dark appearance black";
        if ("accent".equals(f.id)) return "colour color highlight yellow";
        if ("remove_anything".equals(f.id)) return "visibility rule screen editor";
        return "";
    }

    private static boolean editDistanceAtMostOne(String a, String b) {
        if (Math.abs(a.length() - b.length()) > 1) return false;
        int i = 0, j = 0, edits = 0;
        while (i < a.length() && j < b.length()) {
            if (a.charAt(i) == b.charAt(j)) { i++; j++; continue; }
            if (++edits > 1) return false;
            if (a.length() == b.length()) { i++; j++; }
            else if (a.length() > b.length()) i++;
            else j++;
        }
        if (i < a.length() || j < b.length()) edits++;
        return edits <= 1;
    }

    private void populateFeatureList(LinearLayout listBox, TextView countPill, Runnable onListChanged) {
        Context c = getContext();
        listBox.removeAllViews();
        int[] counts = FeatureRegistry.counts();
        countPill.setText((pausedNow() ? "Paused ? " : "") + counts[0] + Loc.t("/") + counts[1] + Loc.t(" active"));

        String q = search == null ? "" : search.trim();
        boolean flat = !q.isEmpty() || (filter != 0 && filter != 3);
        int shown = 0;
        int matched = 0;
        for (FeatureRegistry.Category cat : FeatureRegistry.categories()) {
            if (focusCategory != null && !focusCategory.equals(cat.id) && q.isEmpty()) continue;
            List<FeatureRegistry.Feature> list = new ArrayList<>();
            for (FeatureRegistry.Feature f : FeatureRegistry.byCategory(cat.id)) {
                if (matches(f)) list.add(f);
            }
            if (list.isEmpty()) continue;
            matched += list.size();
            final boolean expandedNow = flat || expanded.contains(cat.id);
            LinearLayout block = BC.vertical(c);
            block.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            block.setClipToOutline(true);

            LinearLayout header = BC.horizontal(c);
            header.setPadding(BC.dp(c, 12f), BC.dp(c, 12f), BC.dp(c, 12f), BC.dp(c, 12f));
            header.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(BC.accent(c), 0.10f)));
            header.addView(BC.icon(c, cat.icon, 36, FeatureRegistry.categoryCounts(cat.id)[0] > 0), BC.margins(BC.lp(BC.dp(c, 36f), BC.dp(c, 36f)), 0, 0, BC.dp(c, 11f), 0));
            LinearLayout texts = BC.vertical(c);
            texts.addView(BC.text(c, cat.title, 15f, BC.text(), true));
            int[] cc = FeatureRegistry.categoryCounts(cat.id);
            texts.addView(BC.text(c, cc[0] + " of " + cc[1] + " active" + (flat ? " \u00b7 " + list.size() + " shown" : ""), 11.5f, BC.dim()));
            header.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            IconView chev = new IconView(c, "chevron-right", 16, BC.faint());
            if (expandedNow) chev.setRotation(90f);
            header.addView(chev, BC.margins(BC.lp(BC.dp(c, 20f), BC.dp(c, 20f)), BC.dp(c, 6f), 0, BC.dp(c, 4f), 0));
            if (!flat) {
                header.setContentDescription((expandedNow ? "Collapse " : "Expand ") + cat.title);
                header.setOnClickListener(v -> {
                    if (expanded.contains(cat.id)) expanded.remove(cat.id);
                    else expanded.add(cat.id);
                    rerender();
                });
            }
            block.addView(header);

            if (expandedNow) {
                boolean first = true;
                for (FeatureRegistry.Feature f : list) {
                    if (!first) block.addView(BC.hDivider(c), BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, BC.dp(c, 1f))), BC.dp(c, 58f), 0, 0, 0));
                    first = false;
                    block.addView(featureRow(c, f, () -> rerender(), () -> openDetail(f.id)));
                    shown++;
                }
            }
            listBox.addView(block, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        }
        if (matched == 0) {
            TextView empty = BC.text(c, "No features match \"" + (search == null ? "" : search) + "\"", 13f, BC.dim());
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, BC.dp(c, 30f), 0, BC.dp(c, 30f));
            listBox.addView(empty, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        Set<String> hiddenNow = hiddenFeatureSet();
        if (!hiddenNow.isEmpty()) {
            sectionLabel("Hidden features");
            LinearLayout hiddenBox = BC.vertical(c);
            hiddenBox.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            hiddenBox.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 14f), BC.dp(c, 12f));
            int count = 0;
            StringBuilder names = new StringBuilder();
            for (String id : hiddenNow) {
                FeatureRegistry.Feature hf = FeatureRegistry.byId(id);
                if (hf == null) continue;
                count++;
                if (names.length() > 0) names.append(", ");
                names.append(hf.title);
            }
            hiddenBox.addView(BC.text(c, count + " hidden from the catalogue", 13.5f, BC.text(), true));
            TextView hd = BC.text(c, names.toString(), 12f, BC.dim());
            hd.setPadding(0, BC.dp(c, 4f), 0, BC.dp(c, 8f));
            hiddenBox.addView(hd);
            TextView showAll = BC.badge(c, "Show all", BC.onAccent(c), BC.accent(c));
            showAll.setPadding(BC.dp(c, 14f), BC.dp(c, 8f), BC.dp(c, 14f), BC.dp(c, 8f));
            showAll.setContentDescription(Loc.t("Show all hidden features"));
            showAll.setOnClickListener(v -> {
                Prefs.setString(Prefs.BC_HIDDEN_FEATURES, "");
                rerender();
            });
            hiddenBox.addView(showAll, BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            listBox.addView(hiddenBox, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        }
    }

    private View featureRow(Context c, FeatureRegistry.Feature f, Runnable onChanged, Runnable openDetail) {
        boolean avail = FeatureRegistry.available(f);
        boolean on = FeatureRegistry.isOn(f);
        boolean compact = Prefs.getBool(Prefs.COMPACT_ROWS, false);
        int vPad = BC.dp(c, compact ? 6f : 10f);
        int iconSize = compact ? 30 : 36;
        LinearLayout row = BC.horizontal(c);
        row.setPadding(BC.dp(c, 14f), vPad, BC.dp(c, 10f), vPad);
        row.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(BC.accent(c), 0.08f)));
        row.addView(BC.icon(c, f.icon, iconSize, on && avail), BC.margins(BC.lp(BC.dp(c, iconSize), BC.dp(c, iconSize)), 0, 0, BC.dp(c, compact ? 10f : 12f), 0));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, f.title, compact ? 13.5f : 14.5f, avail ? BC.text() : BC.faint(), true));
        RemoveAnythingCatalog.Entry ra = RemoveAnythingCatalog.byId(f.id);
        boolean lockedRule = ra != null && !ra.eligible;
        String descText = !avail ? "Patch not selected in this build" : (lockedRule ? (ra.ambiguous ? "Ledger only \u00b7 ambiguous label, UI kept intact" : "Preserved \u00b7 never offered as a hide target") : f.desc);
        TextView d = BC.text(c, descText, compact ? 10.5f : 11.5f, BC.dim());
        d.setSingleLine(true);
        d.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(d);
        row.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (f.kind == FeatureRegistry.KIND_CHOICE) {
            TextView val = BC.badge(c, currentChoiceLabel(f), BC.dim(), BC.chip());
            row.addView(val, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 4f), 0));
        } else if (lockedRule) {
            TextView val = BC.badge(c, ra.ambiguous ? "Ledger" : "Preserved", BC.dim(), BC.chip());
            row.addView(val, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 4f), 0));
        } else {
            final ToggleView sw = new ToggleView(c);
            sw.setChecked(on && avail);
            sw.setEnabled(avail);
            sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (applyToggle(f, isChecked)) {
                    if (onChanged != null) onChanged.run();
                } else {
                    buttonView.setChecked(!isChecked);
                }
            });
            row.addView(sw, BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)));
        }
        final boolean pinned = isPinned(f.id);
        TextView pin = BC.text(c, "\u2605", 15f, pinned ? BC.accent(c) : BC.faint());
        pin.setGravity(Gravity.CENTER);
        pin.setContentDescription(pinned ? Loc.t("Unpin ") + f.title : Loc.t("Pin ") + f.title);
        pin.setPadding(BC.dp(c, 8f), BC.dp(c, 8f), BC.dp(c, 8f), BC.dp(c, 8f));
        pin.setOnClickListener(v -> {
            togglePin(f.id);
            rerender();
        });
        row.addView(pin, BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (catalogueEdit) {
            FrameLayout eye = iconTap(c, "eye-off", 16, "Hide " + f.title + " from catalogue", () -> {
                setHiddenFeature(f.id, true);
                rerender();
            });
            row.addView(eye);
        }
        IconView chev = new IconView(c, "chevron-right", 15, BC.faint());
        row.addView(chev, BC.margins(BC.lp(BC.dp(c, 17f), BC.dp(c, 17f)), BC.dp(c, 2f), 0, 0, 0));
        row.setOnClickListener(v -> openDetail.run());
        if (!avail) row.setAlpha(0.55f);
        return row;
    }

    private String currentChoiceLabel(FeatureRegistry.Feature f) {
        int def = 0;
        if (Prefs.ANIM_SPEED.equals(f.prefKey)) def = 1;
        else if (Prefs.ACCENT.equals(f.prefKey)) def = BC.ACCENT_DEFAULT;
        int cur = Prefs.getIntRaw(f.prefKey, def);
        for (int i = 0; i < f.values.length; i++) {
            if (f.values[i] == cur) return f.options[i];
        }
        return f.options.length > 0 ? f.options[0] : "";
    }

    // ------------------------------------------------------------------ detail

    private void renderDetail() {
        Context c = getContext();
        FeatureRegistry.Feature f = FeatureRegistry.byId(detailId);
        if (f == null) {
            back();
            return;
        }
        boolean avail = FeatureRegistry.available(f);
        boolean on = FeatureRegistry.isOn(f);
        RemoveAnythingCatalog.Entry raDetail = RemoveAnythingCatalog.byId(f.id);
        final boolean lockedDetail = raDetail != null && !raDetail.eligible;
        headerBox.addView(topBar(f.title, true));

        LinearLayout card = BC.vertical(c);
        card.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
        card.setPadding(BC.dp(c, 14f), BC.dp(c, 14f), BC.dp(c, 14f), BC.dp(c, 14f));

        LinearLayout top = BC.horizontal(c);
        top.addView(BC.icon(c, f.icon, 44, on && avail), BC.margins(BC.lp(BC.dp(c, 44f), BC.dp(c, 44f)), 0, 0, BC.dp(c, 12f), 0));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, f.title, 17f, BC.text(), true));
        String catTitle = FeatureRegistry.category(f.category) != null ? FeatureRegistry.category(f.category).title : "";
        texts.addView(BC.text(c, catTitle, 12f, BC.dim()));
        top.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final boolean pinnedDetail = isPinned(f.id);
        FrameLayout pinBox = new FrameLayout(c);
        pinBox.setContentDescription(pinnedDetail ? Loc.t("Unpin ") + f.title : Loc.t("Pin ") + f.title);
        IconView pinIcon = new IconView(c, "star", 19, pinnedDetail ? BC.accent(c) : BC.faint());
        FrameLayout.LayoutParams pinLp = new FrameLayout.LayoutParams(BC.dp(c, 19f), BC.dp(c, 19f));
        pinLp.gravity = Gravity.CENTER;
        pinBox.addView(pinIcon, pinLp);
        pinBox.setPadding(BC.dp(c, 8f), BC.dp(c, 8f), BC.dp(c, 8f), BC.dp(c, 8f));
        pinBox.setClickable(true);
        pinBox.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.12f)));
        pinBox.setOnClickListener(v -> {
            togglePin(f.id);
            rerender();
        });
        top.addView(pinBox, BC.margins(BC.lp(BC.dp(c, 36f), BC.dp(c, 36f)), 0, 0, BC.dp(c, 4f), 0));
        if (f.kind != FeatureRegistry.KIND_CHOICE && !lockedDetail) {
            final ToggleView sw = new ToggleView(c);
            sw.setChecked(on && avail);
            sw.setEnabled(avail);
            sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (applyToggle(f, isChecked)) rerender();
                else buttonView.setChecked(!isChecked);
            });
            top.addView(sw, BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)));
        }
        card.addView(top);

        LinearLayout chips = BC.horizontal(c);
        chips.setPadding(0, BC.dp(c, 12f), 0, 0);
        if (lockedDetail) {
            chips.addView(BC.badge(c, raDetail.ambiguous ? "Ledger only" : "Preserved", BC.dim(), BC.chip()), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        } else if (f.kind == FeatureRegistry.KIND_CHOICE) {
            chips.addView(BC.badge(c, "Setting", BC.dim(), BC.chip()), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        } else if (on && avail) {
            chips.addView(BC.badge(c, "Active", BC.GREEN, BC.alpha(BC.GREEN, 0.14f)), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        } else {
            chips.addView(BC.badge(c, "Off", BC.dim(), BC.chip()), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        }
        chips.addView(BC.badge(c, f.tag, BC.dim(), BC.chip()), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        if (isNewFeature(f)) {
            chips.addView(BC.badge(c, "New", BC.onAccent(c), BC.accent(c)), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        }
        if ("Experimental".equalsIgnoreCase(f.tag)) {
            chips.addView(BC.badge(c, "Beta", BC.YELLOW, BC.alpha(BC.YELLOW, 0.14f)), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        }
        if (RISK_IDS.contains(f.id)) {
            chips.addView(BC.badge(c, "Account risk", BC.YELLOW, BC.alpha(BC.YELLOW, 0.14f)), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        }
        if (Prefs.APP_NIGHT_MODE.equals(f.prefKey) || Prefs.BOOTSTRAP_APPEARANCE.equals(f.prefKey)) {
            chips.addView(BC.badge(c, "Restart needed", BC.dim(), BC.chip()), BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, BC.dp(c, 6f), 0));
        }
        if (Prefs.getBool(Prefs.SHOW_VERSION_BADGE, true)) {
            chips.addView(BC.badge(c, "v" + VERSION, BC.dim(), BC.chip()));
        }
        android.widget.HorizontalScrollView chipScroll = new android.widget.HorizontalScrollView(c);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.addView(chips);
        card.addView(chipScroll);

        String scopeLine = lockedDetail
                ? (raDetail.ambiguous ? "Ledger only: ambiguous label target retained in the 409 audit; UI stays intact." : "Preserved target: always stays reachable and is never offered as a hide target.")
                : ("Local".equalsIgnoreCase(f.tag) ? "Verified scope: local change on this device only."
                : ("Experimental".equalsIgnoreCase(f.tag) ? "Verified scope: beta / unverified; effects depend on host build and are not guaranteed."
                : ("Advanced".equalsIgnoreCase(f.tag) ? "Verified scope: advanced tool; unverified for normal use."
                : "Verified scope: client-only behaviour; no account-safety guarantee.")));
        TextView desc = BC.text(c, (lockedDetail ? "" : Loc.t(f.desc) + ". ") + Loc.t(scopeLine), 13f, BC.dim());
        desc.setPadding(0, BC.dp(c, 12f), 0, 0);
        desc.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        card.addView(desc);
        if (!avail) {
            TextView warn = BC.text(c, "This feature's patch is not selected in this build.", 12f, BC.YELLOW);
            warn.setPadding(0, BC.dp(c, 8f), 0, 0);
            card.addView(warn);
        }
        contentBox.addView(card, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));

        if (f.kind == FeatureRegistry.KIND_CHOICE) {
            sectionLabel(f.id.equals("accent") ? "Color" : "Options");
            LinearLayout optCard = BC.vertical(c);
            optCard.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            int def = f.id.equals("anim_speed") ? 1 : f.id.equals("accent") ? BC.ACCENT_DEFAULT : 0;
            int cur = Prefs.getIntRaw(f.prefKey, def);
            for (int i = 0; i < f.options.length; i++) {
                final int value = f.values[i];
                boolean selected = cur == value;
                LinearLayout row = BC.horizontal(c);
                row.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 12f), BC.dp(c, 12f));
                row.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(BC.accent(c), 0.10f)));
                if (f.id.equals("accent")) {
                    View dot = new View(c);
                    dot.setBackground(BC.round(value, BC.dpf(c, 12f)));
                    row.addView(dot, BC.margins(BC.lp(BC.dp(c, 22f), BC.dp(c, 22f)), 0, 0, BC.dp(c, 10f), 0));
                }
                TextView t = BC.text(c, f.options[i], 14.5f, selected ? BC.text() : BC.dim(), selected);
                row.addView(t, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                if (selected) row.addView(new IconView(c, "check", 16, BC.accent(c)), BC.lp(BC.dp(c, 18f), BC.dp(c, 18f)));
                row.setOnClickListener(v -> {
                    Prefs.setInt(f.prefKey, value);
                    if (Prefs.GLOBAL_TINT.equals(f.prefKey) || Prefs.GLOBAL_FILTER.equals(f.prefKey)
                            || Prefs.WINDOW_BG.equals(f.prefKey) || Prefs.WINDOW_CHROME.equals(f.prefKey)) {
                        // Manual control takes over from an app-theme preset.
                        if (Prefs.getInt(Prefs.APP_THEME, 0) != 0) Prefs.setInt(Prefs.APP_THEME, 0);
                    }
                    if (Prefs.THEME_MODE.equals(f.prefKey) || Prefs.ACCENT.equals(f.prefKey)) {
                        try {
                            Window w = getWindow();
                            if (w != null) {
                                w.getDecorView().setBackgroundColor(BC.bg());
                                root.setBackgroundColor(BC.bg());
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    rerender();
                });
                optCard.addView(row);
                if (i < f.options.length - 1) optCard.addView(BC.hDivider(c), BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, BC.dp(c, 1f))), BC.dp(c, 14f), 0, 0, 0));
            }
            contentBox.addView(optCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        }

        // Feature-specific stats + actions.
        if (f.id.equals("keep_deleted") || f.id.equals("restore_deleted") || f.id.equals("deleted_marker")) {
            int[] mv = MessageVault.counts();
            sectionLabel("Stats");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, mv[0] + " messages kept", 15f, BC.text(), true));
            View mvLine = BC.hDivider(c);
            stat.addView(mvLine, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, BC.dp(c, 1f))), 0, BC.dp(c, 10f), 0, BC.dp(c, 10f)));
            stat.addView(BC.text(c, mv[1] + " deleted messages kept, saved on this phone.", 12.5f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "eye-off", "Deleted Chats & Snaps", "Inline deleted rows, edit history, highlight style and live preview", () -> {
                if (!"deleted_settings".equals(screen)) backStack.push(screen);
                screen = "deleted_settings";
                Prefs.setString(Prefs.LAST_SCREEN, "deleted_settings");
                savedScroll = 0;
                render();
            }, false);
            addToolRow(actions, "archive", "Message history", "Kept and deleted messages with filters", () -> new MessageVaultDialog(activity).show(), true);
            addToolRow(actions, "trash", "Clear message vault", "Delete the local message log", () -> {
                MessageVault.clearAll(activity);
                rerender();
            }, true);
            contentBox.addView(actions);
        } else if (f.id.equals("fake_score") || f.id.equals("fake_streak")) {
            final boolean streak = f.id.equals("fake_streak");
            final String valueKey = streak ? Prefs.FAKE_SNAPSTREAK : Prefs.FAKE_SNAP_SCORE;
            sectionLabel(streak ? "Displayed streak" : "Displayed score");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            String cur = Prefs.getString(valueKey, "");
            stat.addView(BC.text(c, cur.isEmpty() ? "Not set" : cur, 22f, BC.text(), true));
            stat.addView(BC.text(c, streak ? "Shown near the streak label on your profile only." : "Shown on your profile and score dialog only.", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", streak ? "Set fake streak" : "Set fake score", streak ? "Digits only, 0-9999" : "Digits only, up to 9,999,999",
                    () -> editFakeScore(valueKey, streak ? "Fake Snapstreak" : "Fake Snapscore"), false);
            contentBox.addView(actions);
        } else if (f.id.equals("schedule")) {
            sectionLabel("Schedule");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, AutoSnapScheduler.nextTriggerLabel(), 13.5f, BC.text(), true));
            TextView last = BC.text(c, AutoSnapScheduler.lastRunLabel(), 12f, BC.dim());
            last.setPadding(0, BC.dp(c, 5f), 0, 0);
            stat.addView(last);
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "zap", "Configure native auto-sender", "Recipients, burst, cadence, send now", () -> new AutoSnapDialog(activity).show(), false);
            addToolRow(actions, "flame", "Auto Snap Streak (multi-select)", "Long-press chat rows or pick people with/without streaks; native multi-recipient test + spam", () -> {
                fr.josselinonduty.snapchat.tools.AutoStreak.refreshFromKnown(activity);
                new fr.josselinonduty.snapchat.tools.AutoStreakDialog(activity).show();
            }, true);
            contentBox.addView(actions);
        } else if (f.id.equals("auto_spotlight")) {
            sectionLabel("Auto Spotlight loop");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, AutoSpotlightScheduler.nextTriggerLabel(), 13.5f, BC.text(), true));
            TextView last = BC.text(c, AutoSpotlightScheduler.lastRunLabel(), 12f, BC.dim());
            last.setPadding(0, BC.dp(c, 5f), 0, 0);
            stat.addView(last);
            stat.addView(BC.text(c, "Posted " + Prefs.getInt(Prefs.AUTO_SPOTLIGHT_COUNT, 0)
                    + " Â· Seen " + AutoSpotlightRunner.seenCount() + " videos", 12f, BC.dim()));
            try {
                stat.addView(BC.text(c, "Filter: " + fr.josselinonduty.snapchat.tools.AutoSpotlightFilter.summary(), 11.5f, BC.dim()));
            } catch (Throwable ignored) {
            }
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "download", "Configure Auto Spotlight", "Interval 2-3 min, run now, test alarm, activity log", () -> new AutoSpotlightDialog(activity).show(), false);
            contentBox.addView(actions);
        } else if (f.id.equals("autosave") || f.id.equals("save_photos") || f.id.equals("save_videos") || f.id.equals("save_audio")) {
            sectionLabel("On-demand save");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, Prefs.getString("vault_last_ondemand_status", "No on-demand scan yet"), 12.5f, BC.text(), true));
            stat.addView(BC.text(c, Prefs.getString("vault_last_resolved_status", "No ContentManager media captured yet"), 11.5f, BC.dim()));
            stat.addView(BC.text(c, "Scans Snapchat cache/files once and saves every valid stable JPEG/PNG/WebP/GIF/HEIC/MP4/WebM/MP3/OGG now, even when auto-save is off. With auto-save on, SnapVault also captures media resolved through Snapchat's ContentManager (getFilePath / getZipEntryFilePath / retrieveIfSingleFile) as Opera stories and chat snaps are viewed, deduped by SHA-1.", 11.5f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "download", "Save cached media now", "One-shot scan of Snapchat cache, deduped by SHA-1", () -> {
                fr.josselinonduty.snapchat.vault.MediaVault.saveNowAsync(activity);
                Toast.makeText(activity, Loc.t("Scanning Snapchat cache..."), Toast.LENGTH_SHORT).show();
                contentBox.postDelayed(this::rerender, 1200L);
            }, false);
            addToolRow(actions, "folder-open", "Open SnapVault browser", "Saved media, favourites, duplicate review & audio mini player", () -> new VaultBrowserDialog(activity).show(), true);
            addToolRow(actions, "trash", "Clear dedupe list", "Allow re-saving the same files", () -> {
                Prefs.setPrefsStrings("vault_hashes", new HashSet<>());
                Toast.makeText(activity, Loc.t("SnapVault dedupe list cleared"), Toast.LENGTH_SHORT).show();
            }, true);
            contentBox.addView(actions);
        } else if (f.id.equals("emoji_custom")) {
            sectionLabel("Custom emoji map");
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit emoji JSON", "{\"\\uD83D\\uDD25\":\"FIRE\"} key -> replacement", this::editEmojiMap, false);
            contentBox.addView(actions);
        } else if (f.id.equals("custom_theme")) {
            sectionLabel("Theme JSON");
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "paintbrush", "Edit theme JSON", "bg, card, cardAlt, text, dim, chip, accent", this::editCustomTheme, false);
            addToolRow(actions, "restore", "Reset theme JSON", "Remove all color overrides", () -> {
                Prefs.setString(Prefs.CUSTOM_THEME_JSON, "");
                root.setBackgroundColor(BC.bg());
                rerender();
            }, true);
            contentBox.addView(actions);
        } else if (f.id.equals("travel_enable") || f.id.equals("travel_boot")) {
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "navigation", "Open Fake Traveler map", "Search, teleport, routes, favourites", () -> ModOverlay.openTraveler(activity), false);
            contentBox.addView(actions);
        } else if (f.id.equals("hide_friend_feed")) {
            sectionLabel("Hidden chat names");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            String names = Prefs.getString(Prefs.HIDDEN_CHAT_NAMES, "");
            stat.addView(BC.text(c, names.trim().isEmpty() ? "No hidden friends yet" : names, 13f, BC.text(), true));
            stat.addView(BC.text(c, "Chat rows whose display name matches are hidden from the feed.", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit hidden names", "Comma or newline separated chat names", this::editHiddenFriends, false);
            contentBox.addView(actions);
        } else if (f.id.equals("auto_reply")) {
            sectionLabel("Auto reply settings");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            String replyText = Prefs.getString(Prefs.AUTO_REPLY_TEXT, "Auto reply: I'll get back to you soon.");
            stat.addView(BC.text(c, replyText, 13.5f, BC.text(), true));
            stat.addView(BC.text(c, "Cooldown: " + Math.max(5, Prefs.getInt(Prefs.AUTO_REPLY_COOLDOWN, 60)) + "s per chat", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit auto-reply text", "Sent through native ConversationManager", this::editAutoReply, false);
            contentBox.addView(actions);
        } else if (f.id.equals("better_transcript")) {
            sectionLabel("Transcript language");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, Prefs.getString(Prefs.TRANSCRIPT_LANGUAGE, "en-US"), 16f, BC.text(), true));
            stat.addView(BC.text(c, "Applied to VoiceML BaseASRConfig mLanguageModel + mUiLanguage before native asrTranscribe.", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit transcript language", "BCP-47 tag such as en-US, es-ES, fr-FR", this::editTranscriptLanguage, false);
            contentBox.addView(actions);
        } else if (f.id.equals("instant_translation")) {
            sectionLabel("Translation");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, "Target: " + Prefs.getString(Prefs.TRANSLATE_TARGET, "en"), 15f, BC.text(), true));
            stat.addView(BC.text(c, "Kept CHAT text is translated through translate.googleapis.com and rewritten before the bubble renders (GTX endpoint, 4 s timeout).", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit target language", "Language code such as en, es, fr, de, ar, hi", this::editTranslateTarget, false);
            contentBox.addView(actions);
        } else if (f.id.equals("pin_conversations")) {
            sectionLabel("Pinned chats");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            String pins = Prefs.getString(Prefs.PINNED_CONVERSATIONS, "");
            stat.addView(BC.text(c, pins.trim().isEmpty() ? "No pinned chats yet" : pins, 13f, BC.text(), true));
            stat.addView(BC.text(c, "Chat titles or conversation hex ids. Native pin/unpin actions are also recorded.", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit pinned chats", "Comma or newline separated chat titles / hex ids", this::editPinnedChats, false);
            contentBox.addView(actions);
        } else if (f.id.equals("snap_preview")) {
            sectionLabel("Snap preview");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            String uri = Prefs.getString("vault_last_image_uri", "");
            stat.addView(BC.text(c, uri.isEmpty() ? "No SnapVault image saved yet" : ("Latest: " + uri), 12f, BC.text(), true));
            stat.addView(BC.text(c, "Shows the latest SnapVault-saved snap image as a thumbnail on SNAP/EXTERNAL_MEDIA chat rows.", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        } else if (f.id.equals("profile_picture_download")) {
            sectionLabel("Profile picture");
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            String lastPic = Prefs.getString("profile_picture_last_path", "");
            addToolRow(actions, "download", "Save current profile picture", lastPic.isEmpty() ? "Open a profile page first, then tap here" : ("Last: " + lastPic), () -> fr.josselinonduty.snapchat.tools.ProfilePictureDownloader.save(activity), false);
            contentBox.addView(actions);
        } else if (f.id.equals("chat_wallpaper_download")) {
            sectionLabel("Saved wallpapers");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            String last = Prefs.getString("chat_wallpaper_last_path", "");
            stat.addView(BC.text(c, last.isEmpty() ? "Nothing saved yet" : last, 12.5f, BC.text(), true));
            stat.addView(BC.text(c, "Decrypts AES-256-CBC chat wallpapers to Pictures/SnapTweaks/ChatWallpapers.", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        } else if (f.id.equals("config_override")) {
            sectionLabel("Overridden config keys");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, "LIBJPEG_IMAGE_ENCODING_QUALITY = 100\nLIBJPEG_IMAGE_ENCODING_QUALITY_V2 = 100\nBYPASS_AD_FEATURE_GATE = true\nEARLY_CAMERA_HARDWARE_START = true\nFORCE_CAMERA_HIGHEST_FPS = true\nANDROID_MEDIA_RECORDER_SURFACE_RECORDING_ENABLED = true\nPOPULATE_TAKE_PICTURE_API_JPEG_ORIENTATION = true\nCAMERA_FEATURE_CONTINUITY = true\nCAMERA2_CAPTURE_SESSION_WITH_SESSION_CONFIGURATION = true\nCAMERA_USE_SCOPED_CONFIG_PROVIDER = true\nCAMERA_ENABLE_LEGACY_BATCH_CAPTURE = true\nCAMERA_ENABLE_CAMERA_SESSIONS = true\nALLOW_CAMERA1_ULTRAWIDE = true\nCAMERA_ANDROID_ENABLE_IMAGE_READER_FOR_FRONT_CAMERA = true\nCAMERA_ENABLE_TP_METHOD_DECISION_MAKER_FOR_HD_MODE = true\nCAMERA_ANDROID_HD_MODE_STACKED_CAMERA = true\nCAMERA_ANDROID_HD_MODE_PERSISTENCE = true", 11.5f, BC.text(), true));
            stat.addView(BC.text(c, "Hooks fqh.A/a/E/u and hxf.A/a via tail rewriting (configOverrideBooleanResult / configOverrideIntResult). Camera boolean names verified against the pn9 config enum in 14.33.1.0.", 11.5f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        } else if (f.id.equals("message_indicators")) {
            sectionLabel("Indicators");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, "Latest-message flags on chat rows", 13.5f, BC.text(), true));
            stat.addView(BC.text(c, "Uses MessageContent/MessageMetadata: snap/note/media type, quoted reply, one-time snap, audio, bundle, poll, tip and ENC fallback.", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        } else if (f.id.equals("friend_notes")) {
            sectionLabel("Friend notes");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            int count = FriendNotesDialog.noteCount();
            stat.addView(BC.text(c, count + (count == 1 ? " private note on this account" : " private notes on this account"), 15f, BC.text(), true));
            String notes = Prefs.getString(Prefs.FRIEND_NOTES_JSON, "{}");
            TextView raw = BC.text(c, notes.length() > 260 ? notes.substring(0, 260) + "\u2026" : notes, 11.5f, BC.dim());
            raw.setPadding(0, BC.dp(c, 6f), 0, 0);
            stat.addView(raw);
            TextView help = BC.text(c, "Local only, account-scoped and keyed by conversation when known. Disabling Friend notes hides the row pill but keeps every note. Edit from Friendship Profile or here; never sent to Snapchat.", 12f, BC.dim());
            help.setPadding(0, BC.dp(c, 6f), 0, 0);
            stat.addView(help);
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit friend note", "Pick a chat or type a name; stored per active account", () -> FriendNotesDialog.show(activity), false);
            addToolRow(actions, "restore", "Reset appearance of deleted items", "Leaves edit history and friend notes untouched", () -> {
                DeletedItems.resetAppearance();
                rerender();
            }, false);
            contentBox.addView(actions);
        } else if (f.id.equals("conversation_toolbox")) {
            sectionLabel("Conversation toolbox");
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "message-circle", "Open conversation toolbox", "Clear chat natively, open message vault, chat id lookup", () -> fr.josselinonduty.snapchat.tools.ConversationToolboxDialog.show(activity), false);
            contentBox.addView(actions);
        } else if (f.id.equals("streak_alert")) {
            sectionLabel("Alerts");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, "Local notification when a streak expires within 24 h", 13.5f, BC.text(), true));
            stat.addView(BC.text(c, "Checks streak rows as Snapchat renders them and reports exact hours/minutes left.", 12f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        } else if (f.id.equals("call_recorder")) {
            sectionLabel("Call recorder");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, Prefs.getString("call_recorder_last_status", "No call recording yet"), 12.5f, BC.text(), true));
            String path = Prefs.getString("call_recorder_last_path", "");
            stat.addView(BC.text(c, path.isEmpty() ? "Records VOICE_CALL -> VOICE_COMMUNICATION -> MIC audio while a call is OFFHOOK or audio mode is in call; saves WAV to Music/SnapTweaks/CallRecordings." : ("Last: " + path), 12f, BC.dim()));
            stat.addView(BC.text(c, "Partial: remote-party audio depends on device call routing and system rights; use Test 5 second recording to verify the local mic/WAV pipeline.", 11.5f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout callActions = BC.vertical(c);
            callActions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(callActions, "music", "Test 5 second recording", "Record 5 s now and publish WAV to Music/SnapTweaks/CallRecordings", () -> {
                fr.josselinonduty.snapchat.tools.CallRecorder.testRecording(activity, 5);
                Toast.makeText(activity, Loc.t("Recording 5 seconds..."), Toast.LENGTH_SHORT).show();
                contentBox.postDelayed(this::rerender, 6000L);
            }, false);
            contentBox.addView(callActions, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
        } else if (f.id.equals("account_switcher")) {
            sectionLabel("Account backup");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, Prefs.getString("account_switcher_last_status", "No backup yet"), 12.5f, BC.text(), true));
            String backup = Prefs.getString("account_switcher_last_path", "");
            stat.addView(BC.text(c, backup.isEmpty() ? "Archives shared_prefs, databases and small files into SnapTweaks/AccountBackups; restore copies the newest zip back." : ("Last: " + backup), 12f, BC.dim()));
            stat.addView(BC.text(c, fr.josselinonduty.snapchat.tools.AccountSwitcherBackup.summary(activity), 12f, BC.dim()));
            stat.addView(BC.text(c, "Backup + restore: restores shared_prefs/databases/small files and preserves SnapTweaks settings; restart Snapchat afterwards. Live account switching/login automation is not performed.", 11.5f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "archive", "Back up account data now", "Zip shared_prefs + databases + small files", () -> {
                fr.josselinonduty.snapchat.tools.AccountSwitcherBackup.run(activity);
                contentBox.postDelayed(this::rerender, 1200L);
            }, false);
            addToolRow(actions, "restore", "Restore latest backup", "Overwrite shared_prefs/databases/small files from newest zip, then restart Snapchat", () -> {
                final java.io.File latest = fr.josselinonduty.snapchat.tools.AccountSwitcherBackup.latestBackup(activity);
                if (latest == null) {
                    Toast.makeText(activity, Loc.t("No backup archive found"), Toast.LENGTH_SHORT).show();
                    return;
                }
                new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(Loc.t("Restore account backup?"))
                        .setMessage(latest.getName() + Loc.t(" will replace Snapchat shared_prefs/databases/small files. SnapTweaks settings are preserved. Restart Snapchat after restore."))
                        .setPositiveButton(Loc.t("Restore"), (d, w) -> {
                            fr.josselinonduty.snapchat.tools.AccountSwitcherBackup.restoreLatest(activity);
                            contentBox.postDelayed(this::rerender, 1500L);
                        })
                        .setNegativeButton(Loc.t("Cancel"), null)
                        .show();
            }, true);
            contentBox.addView(actions);
        } else if (f.id.equals("convert_message_edit")) {
            sectionLabel("Local message conversion");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, Prefs.getString("convert_message_status", "No conversion yet"), 12.5f, BC.text(), true));
            stat.addView(BC.text(c, fr.josselinonduty.snapchat.tools.LocalMessageConverter.summary(), 12f, BC.dim()));
            stat.addView(BC.text(c, "Rewrites the newest SNAP content proto (field 11 payload -> EXTERNAL_MEDIA field 3/3), swaps mContent/mContentType and pushes onConversationUpdated through the captured gfh delegate. Local only; restore puts the original bytes back.", 11.5f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "image", "Convert latest SNAP to external media", "Uses the latest SNAP built in this session", () -> {
                fr.josselinonduty.snapchat.tools.LocalMessageConverter.convertLatest(activity);
                contentBox.postDelayed(this::rerender, 400L);
            }, false);
            addToolRow(actions, "restore", "Restore original message content", "Put the original SNAP bytes and type back", () -> {
                fr.josselinonduty.snapchat.tools.LocalMessageConverter.restoreLatest(activity);
                contentBox.postDelayed(this::rerender, 400L);
            }, true);
            contentBox.addView(actions);
        } else if (f.id.equals("cof_override")) {
            sectionLabel("Forced config IDs");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            String ids = Prefs.getString(Prefs.COF_EXPERIMENTS, "");
            int count = 0;
            for (String id : ids.split("[,\\s]+")) if (!id.trim().isEmpty()) count++;
            stat.addView(BC.text(c, count == 0 ? "No config IDs listed yet" : (count + " ID(s): " + ids), 12.5f, BC.text(), true));
            stat.addView(BC.text(c, "Hooks fqh.A/a and hxf.A/a (i9g) boolean getters at RETURN via Hooks.configOverrideBooleanResult; listed IDs return true, prefix ! to force false (e.g. !SOME_FLAG). Observable/Single config streams (fqh.C/D/Single/Observable) are not wrapped.", 11.5f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit forced config IDs", "Comma or newline separated config names, e.g. ANDROID_ACTION_MENU_V2", this::editCofIds, false);
            contentBox.addView(actions);
        } else if (f.id.equals("device_spoofer")) {
            sectionLabel("Spoofed Build fields");
            LinearLayout stat = BC.vertical(c);
            stat.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            stat.setPadding(BC.dp(c, 16f), BC.dp(c, 14f), BC.dp(c, 16f), BC.dp(c, 14f));
            stat.addView(BC.text(c, Prefs.getString("device_spoofer_status", "Not applied yet"), 12.5f, BC.text(), true));
            String cfg = Prefs.getString(Prefs.DEVICE_SPOOF_CONFIG, "");
            stat.addView(BC.text(c, cfg.isEmpty() ? "No key=value entries yet" : cfg, 12f, BC.dim()));
            stat.addView(BC.text(c, "Allowed keys: MODEL, MANUFACTURER, BRAND, DEVICE, PRODUCT, HARDWARE, BOARD, DISPLAY, ID, FINGERPRINT, BOOTLOADER, HOST, USER, TAGS, ANDROID_ID, INSTALLER_PACKAGE. Rewrites android.os.Build static String fields (reflection write + read-back) plus app-side Settings.Secure android_id reads (ojp/oq7/xic) and getInstallerPackageName reads (el81/hdb0/iz00/m3u0/pzb/BuildInfo); restoring happens when toggled off. Partial: framework property readers (TelephonyManager, WifiInfo) and native __system_property_get are not hooked.", 11.5f, BC.dim()));
            contentBox.addView(stat, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 10f)));
            LinearLayout actions = BC.vertical(c);
            actions.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 1f)));
            addToolRow(actions, "pencil", "Edit Build field overrides", "One KEY=VALUE per line, e.g. MODEL=Pixel 8 Pro", this::editDeviceSpoofConfig, false);
            contentBox.addView(actions);
        }
        if (!lockedDetail) {
            sectionLabel("This feature");
            LinearLayout resetCard = BC.vertical(c);
            resetCard.setBackground(BC.round(BC.card(), BC.dpf(c, 18f), BC.stroke(), BC.dpf(c, 0.5f)));
            addToolRow(resetCard, "restore", Loc.t("Reset") + ": " + Loc.t(f.title), "Restore only this feature's default; other settings stay untouched", () -> {
                if (f.kind == FeatureRegistry.KIND_STEALTH) {
                    Prefs.setStealth(false);
                } else if (f.kind == FeatureRegistry.KIND_CHOICE) {
                    Prefs.setInt(f.prefKey, PresetStore.choiceDefault(f));
                } else {
                    Prefs.setBool(f.prefKey, f.def);
                }
                try { UpsellHider.refresh(activity); } catch (Throwable ignored) {}
                Toast.makeText(activity, Loc.t("Reset ") + f.title + Loc.t(" to default"), Toast.LENGTH_SHORT).show();
                rerender();
            }, false);
            contentBox.addView(resetCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, BC.dp(c, 10f), 0, BC.dp(c, 10f)));
        }
    }

    private void editDeviceSpoofConfig() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setHint(Loc.t("MODEL=Pixel 8 Pro\nMANUFACTURER=Google\nBRAND=google\nDEVICE=husky\nPRODUCT=husky"));
        input.setText(Prefs.getString(Prefs.DEVICE_SPOOF_CONFIG, ""));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Build field overrides"))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.DEVICE_SPOOF_CONFIG, input.getText().toString().trim());
                    rerender();
                })
                .setNeutralButton(Loc.t("Clear"), (d, w) -> {
                    Prefs.setString(Prefs.DEVICE_SPOOF_CONFIG, "");
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editCofIds() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setHint(Loc.t("ANDROID_ACTION_MENU_V2, ANDROID_FF_ACTION_MENU_CLEANUP"));
        input.setText(Prefs.getString(Prefs.COF_EXPERIMENTS, ""));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("COF forced config IDs"))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.COF_EXPERIMENTS, input.getText().toString().trim());
                    rerender();
                })
                .setNeutralButton(Loc.t("Clear"), (d, w) -> {
                    Prefs.setString(Prefs.COF_EXPERIMENTS, "");
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editTranslateTarget() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(Loc.t("en"));
        input.setText(Prefs.getString(Prefs.TRANSLATE_TARGET, "en"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Translation target language"))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String v = input.getText().toString().trim();
                    Prefs.setString(Prefs.TRANSLATE_TARGET, v.isEmpty() ? "en" : v);
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editTranscriptLanguage() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(Loc.t("en-US"));
        input.setText(Prefs.getString(Prefs.TRANSCRIPT_LANGUAGE, "en-US"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Transcript language"))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String v = input.getText().toString().trim();
                    Prefs.setString(Prefs.TRANSCRIPT_LANGUAGE, v.isEmpty() ? "en-US" : v);
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editPinnedChats() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setHint(Loc.t("Alice, Bob, 0123abcdef..."));
        input.setText(Prefs.getString(Prefs.PINNED_CONVERSATIONS, ""));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Pinned chats"))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.PINNED_CONVERSATIONS, input.getText().toString().trim());
                    rerender();
                })
                .setNeutralButton(Loc.t("Clear"), (d, w) -> {
                    Prefs.setString(Prefs.PINNED_CONVERSATIONS, "");
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editHiddenFriends() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setHint(Loc.t("Alice, Bob, Team Snapchat"));
        input.setText(Prefs.getString(Prefs.HIDDEN_CHAT_NAMES, ""));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Hide friends from chat feed"))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.HIDDEN_CHAT_NAMES, input.getText().toString().trim());
                    rerender();
                })
                .setNeutralButton(Loc.t("Clear"), (d, w) -> {
                    Prefs.setString(Prefs.HIDDEN_CHAT_NAMES, "");
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editAutoReply() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setHint(Loc.t("Auto reply text"));
        input.setText(Prefs.getString(Prefs.AUTO_REPLY_TEXT, "Auto reply: I'll get back to you soon."));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Auto-reply text"))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.AUTO_REPLY_TEXT, input.getText().toString().trim());
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editFakeScore(final String key, String title) {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(Loc.t("e.g. 1234567"));
        input.setText(Prefs.getString(key, ""));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t(title))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(key, input.getText().toString().trim());
                    rerender();
                })
                .setNeutralButton(Loc.t("Clear"), (d, w) -> {
                    Prefs.setString(key, "");
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void copyToClipboard(String label, String text) {
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(android.content.ClipData.newPlainText(label, text));
            Toast.makeText(activity, label + Loc.t(" copied"), Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("Clipboard unavailable"), Toast.LENGTH_SHORT).show();
        }
    }

    private void exportConfigJson() {
        copyToClipboard("SnapTweaks config", Prefs.exportJson());
    }

    private void snapCrackAuditDialog() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint(Loc.t("Password to audit locally"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("SnapCrack audit (offline)"))
                .setMessage(Loc.t("Local credential-strength check: dictionary words, sequences, repeats, years, entropy and offline crack time. No network, no login attempts, nothing stored."))
                .setView(wrap)
                .setPositiveButton(Loc.t("Analyze"), (d, w) -> {
                    String pw = input.getText().toString();
                    String rep = fr.josselinonduty.snapchat.tools.PasswordAudit.report(pw);
                    input.setText(Loc.t(""));
                    new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Audit result"))
                            .setMessage(Loc.t(rep))
                            .setPositiveButton(Loc.t("Close"), null)
                            .show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void wordlistAuditDialog() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint(Loc.t("One entry per line, e.g.\npassword\nsnapchat123\nqwerty"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f);
        input.setTypeface(android.graphics.Typeface.MONOSPACE);
        input.setPadding(BC.dp(c, 12f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        input.setMinLines(4);
        input.setMaxLines(7);
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Wordlist weakness report"))
                .setMessage(Loc.t("Audit a pasted list locally: duplicates, weak/fair/strong counts, average entropy and common patterns. No network, no login attempts, nothing stored."))
                .setView(wrap)
                .setPositiveButton(Loc.t("Analyze"), (d, w) -> {
                    String rep = fr.josselinonduty.snapchat.tools.WordlistAudit.report(input.getText().toString());
                    input.setText(Loc.t(""));
                    new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Wordlist report"))
                            .setMessage(Loc.t(rep))
                            .setPositiveButton(Loc.t("Close"), null)
                            .show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void copyDiagnostics() {
        showTroubleshootingReport();
    }

    private void showTroubleshootingReport() {
        int[] counts = FeatureRegistry.counts();
        StringBuilder sb = new StringBuilder();
        sb.append(hubTitle()).append(" troubleshooting report\n");
        sb.append(snapVersionLine()).append("\n");
        sb.append("Panel version: ").append(VERSION).append("\n");
        sb.append("Active toggles: ").append(counts[0]).append("/").append(counts[1]).append("\n");
        sb.append("Registry entries: ").append(FeatureRegistry.features().size()).append("\n");
        sb.append("Manifest patch defaults loaded: ").append(manifestOptionCount()).append("\n");
        sb.append("Paused: ").append(pausedNow()).append("\n");
        sb.append("Performance mode: ").append(Prefs.getBool(Prefs.PERFORMANCE_MODE, false))
                .append(" \u00b7 wallpaper=").append(Prefs.getInt(Prefs.BC_WALLPAPER, 0)).append("\n");
        sb.append("Custom branding: ").append(Prefs.getBool(Prefs.BC_INAPP_BRANDING, false))
                .append(" \u00b7 title=").append(hubTitle()).append("\n");
        long safeAt = Prefs.getLong(Prefs.BC_SAFE_MODE_AT, 0L);
        if (safeAt > 0L) sb.append("Safe mode last triggered: ").append(new java.util.Date(safeAt)).append("\n");
        sb.append("Hooks: ").append(flagLine()).append("\n\n");
        sb.append(fr.josselinonduty.snapchat.tools.DiagnosticsReport.build(activity));
        final String report = sb.toString();
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Troubleshooting report"))
                .setMessage(Loc.t(report))
                .setPositiveButton(Loc.t("Copy"), (d, w) -> copyToClipboard("ChapChap troubleshooting report", report))
                .setNegativeButton(Loc.t("Close"), null)
                .show();
    }

    private void exportChatTranscript() {
        try {
            java.io.File out = fr.josselinonduty.snapchat.tools.ChatExporter.export(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Chat transcript exported"))
                    .setMessage(Loc.t("Saved locally to:\n") + out.getAbsolutePath() + Loc.t("\n\n") + out.length() + Loc.t(" bytes. No network request was made."))
                    .setPositiveButton(Loc.t("Close"), null)
                    .show();
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("Export failed: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void exportChatTranscriptHtml() {
        try {
            java.io.File out = fr.josselinonduty.snapchat.tools.ChatExporter.exportHtml(activity);
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("HTML transcript exported"))
                    .setMessage(Loc.t("Saved offline HTML to:\n") + out.getAbsolutePath() + Loc.t("\n\n") + out.length() + Loc.t(" bytes. No network request was made."))
                    .setPositiveButton(Loc.t("Close"), null)
                    .show();
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("HTML export failed: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showRawDataInspector() {
        try {
            org.json.JSONObject root = new org.json.JSONObject();
            root.put("panel_version", VERSION);
            root.put("snapchat", snapVersionLine());
            int[] counts = FeatureRegistry.counts();
            root.put("active_toggles", counts[0]);
            root.put("counted_toggles", counts[1]);
            root.put("registry_entries", FeatureRegistry.features().size());
            root.put("manifest_patch_defaults", manifestOptionCount());
            root.put("paused", pausedNow());
            root.put("performance_mode", Prefs.getBool(Prefs.PERFORMANCE_MODE, false));
            root.put("wallpaper_style", Prefs.getInt(Prefs.BC_WALLPAPER, 0));
            root.put("branding_enabled", Prefs.getBool(Prefs.BC_INAPP_BRANDING, false));
            org.json.JSONObject opts = new org.json.JSONObject();
            try {
                android.content.pm.ApplicationInfo info = activity.getPackageManager()
                        .getApplicationInfo(activity.getPackageName(), android.content.pm.PackageManager.GET_META_DATA);
                android.os.Bundle meta = info.metaData;
                if (meta != null) {
                    for (String key : meta.keySet()) {
                        if (key != null && key.startsWith("fr.josselinonduty.snapchat.opt.")) {
                            Object v = meta.get(key);
                            opts.put(key.substring("fr.josselinonduty.snapchat.opt.".length()), String.valueOf(v));
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            root.put("manifest_opt_metadata", opts);
            org.json.JSONArray rows = new org.json.JSONArray();
            try {
                ArrayList<MessageVault.Row> recent = MessageVault.list(false, 5);
                for (MessageVault.Row r : recent) {
                    org.json.JSONObject o = new org.json.JSONObject();
                    o.put("conversation", r.convTitle == null || r.convTitle.isEmpty() ? String.valueOf(r.conv) : r.convTitle);
                    o.put("sender", r.sender == null ? "" : r.sender);
                    o.put("content_type", r.contentType == null ? "" : r.contentType);
                    o.put("created_at_ms", r.createdAt);
                    o.put("deleted", r.deleted);
                    String text = r.text == null ? "" : r.text.replace("\n", " ");
                    o.put("text_preview", text.length() > 80 ? text.substring(0, 80) + "\u2026" : text);
                    rows.put(o);
                }
            } catch (Throwable ignored) {
            }
            root.put("recent_vault_rows", rows);
            root.put("note", Loc.t("Local redacted snapshot; message previews stay on this device. Never share tokens or private chats."));
            final String json = root.toString(2);
            android.util.Log.i("ChapChapRawData", "Raw data inspector opened json_bytes=" + json.length());
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Raw data inspector"))
                    .setMessage(Loc.t(json))
                    .setPositiveButton(Loc.t("Copy JSON"), (d, w) -> copyToClipboard("ChapChap raw data", json))
                    .setNegativeButton(Loc.t("Close"), null)
                    .show();
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("Raw data unavailable: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void reverseImageSearchDialog() {
        Context c = getContext();
        LinearLayout box = BC.vertical(c);
        box.setPadding(BC.dp(c, 16f), BC.dp(c, 8f), BC.dp(c, 16f), 0);
        box.addView(BC.text(c, "Paste a public image URL. The selected provider opens in your browser and receives the URL.", 11.5f, BC.dim()));
        final EditText input = new EditText(c);
        input.setSingleLine(true);
        input.setHint(Loc.t("https://example.com/image.jpg"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                String clip = String.valueOf(cm.getPrimaryClip().getItemAt(0).coerceToText(activity)).trim();
                if (fr.josselinonduty.snapchat.tools.ReverseImageSearch.validImageUrl(clip)) input.setText(clip);
            }
        } catch (Throwable ignored) {
        }
        box.addView(input, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 46f)), 0, BC.dp(c, 8f), 0, 0));
        final AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Reverse image search"))
                .setView(box)
                .setPositiveButton(Loc.t("Choose provider"), null)
                .setNegativeButton(Loc.t("Cancel"), null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            final String url = input.getText() == null ? "" : input.getText().toString().trim();
            if (!fr.josselinonduty.snapchat.tools.ReverseImageSearch.validImageUrl(url)) {
                Toast.makeText(activity, Loc.t("Enter a valid http(s) image URL"), Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Open with"))
                    .setItems(fr.josselinonduty.snapchat.tools.ReverseImageSearch.PROVIDERS, (dd, which) -> {
                        try {
                            String target = fr.josselinonduty.snapchat.tools.ReverseImageSearch.searchUrl(which, url);
                            Intent i = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(target));
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            activity.startActivity(i);
                            android.util.Log.i("ChapChapReverseImage", "Opened provider=" + which + " target_host=" + android.net.Uri.parse(target).getHost());
                            dialog.dismiss();
                        } catch (Throwable t) {
                            Toast.makeText(activity, Loc.t("No browser available: ") + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton(Loc.t("Cancel"), null)
                    .show();
        }));
        dialog.show();
    }

    private void shortenLinkDialog() {
        Context c = getContext();
        LinearLayout box = BC.vertical(c);
        box.setPadding(BC.dp(c, 16f), BC.dp(c, 8f), BC.dp(c, 16f), 0);
        box.addView(BC.text(c, "The link text leaves your device only after you confirm the provider.", 11.5f, BC.dim()));
        final EditText input = new EditText(c);
        input.setSingleLine(true);
        input.setHint(Loc.t("https://example.com/long-link"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                String clip = String.valueOf(cm.getPrimaryClip().getItemAt(0).coerceToText(activity)).trim();
                if (fr.josselinonduty.snapchat.tools.LinkShortener.validate(clip) != null) input.setText(clip);
            }
        } catch (Throwable ignored) {
        }
        box.addView(input, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 46f)), 0, BC.dp(c, 8f), 0, 0));
        final AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Shorten link"))
                .setView(box)
                .setPositiveButton(Loc.t("Continue"), null)
                .setNegativeButton(Loc.t("Cancel"), null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            final String url = input.getText() == null ? "" : input.getText().toString().trim();
            if (fr.josselinonduty.snapchat.tools.LinkShortener.validate(url) == null) {
                Toast.makeText(activity, Loc.t("Enter a valid http(s) URL"), Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Send URL to shortener?"))
                    .setMessage(Loc.t("This sends the full link text to an external shortener:\n\n") + url)
                    .setPositiveButton(Loc.t("is.gd"), (dd, w) -> { dialog.dismiss(); runLinkShorten(url, "is.gd"); })
                    .setNeutralButton(Loc.t("TinyURL"), (dd, w) -> { dialog.dismiss(); runLinkShorten(url, "tinyurl"); })
                    .setNegativeButton(Loc.t("Cancel"), null)
                    .show();
        }));
        dialog.show();
    }

    private void runLinkShorten(final String url, final String provider) {
        String host = "";
        try { host = android.net.Uri.parse(url).getHost(); } catch (Throwable ignored) {}
        android.util.Log.i("ChapChapLinkShortener", "Request provider=" + provider + " host=" + host);
        new Thread(() -> {
            try {
                final String shortUrl = fr.josselinonduty.snapchat.tools.LinkShortener.shorten(url, provider);
                android.util.Log.i("ChapChapLinkShortener", "Shortened provider=" + provider + " result=" + shortUrl);
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing()) return;
                    new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Short link ready"))
                            .setMessage(Loc.t(shortUrl))
                            .setPositiveButton(Loc.t("Copy"), (d, w) -> copyToClipboard("Short link", shortUrl))
                            .setNegativeButton(Loc.t("Close"), null)
                            .show();
                });
            } catch (Throwable t) {
                final String message = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
                android.util.Log.w("ChapChapLinkShortener", "Failed provider=" + provider + ": " + message);
                activity.runOnUiThread(() -> Toast.makeText(activity, Loc.t("Shorten failed: ") + message, Toast.LENGTH_LONG).show());
            }
        }, "ChapChapLinkShorten").start();
    }

    private void editBrandingDialog() {
        Context c = getContext();
        LinearLayout box = BC.vertical(c);
        box.setPadding(BC.dp(c, 16f), BC.dp(c, 8f), BC.dp(c, 16f), 0);
        box.addView(BC.text(c, "Shown in the hub header and About screen when Custom in-app branding is enabled. Leave empty to use defaults.", 11.5f, BC.dim()));
        final EditText title = new EditText(c);
        title.setSingleLine(true);
        title.setHint(Loc.t("Hub title (default ChapChap)"));
        title.setText(Prefs.getString(Prefs.BC_HUB_TITLE, ""));
        title.setTextColor(BC.text());
        title.setHintTextColor(BC.faint());
        box.addView(title);
        final EditText subtitle = new EditText(c);
        subtitle.setSingleLine(true);
        subtitle.setHint(Loc.t("Hub subtitle (default SnapTweaks ") + VERSION + Loc.t(")"));
        subtitle.setText(Prefs.getString(Prefs.BC_HUB_SUBTITLE, ""));
        subtitle.setTextColor(BC.text());
        subtitle.setHintTextColor(BC.faint());
        box.addView(subtitle);
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("In-app branding"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String t = title.getText() == null ? "" : title.getText().toString().trim();
                    String s = subtitle.getText() == null ? "" : subtitle.getText().toString().trim();
                    if (t.length() > 32) t = t.substring(0, 32);
                    if (s.length() > 64) s = s.substring(0, 64);
                    Prefs.setString(Prefs.BC_HUB_TITLE, t);
                    Prefs.setString(Prefs.BC_HUB_SUBTITLE, s);
                    Prefs.setBool(Prefs.BC_INAPP_BRANDING, true);
                    android.util.Log.i("ChapChapBranding", "Saved custom branding title=" + hubTitle() + " subtitle=" + hubSubtitle());
                    rerender();
                })
                .setNeutralButton(Loc.t("Reset"), (d, w) -> {
                    Prefs.remove(Prefs.BC_HUB_TITLE);
                    Prefs.remove(Prefs.BC_HUB_SUBTITLE);
                    Prefs.setBool(Prefs.BC_INAPP_BRANDING, false);
                    android.util.Log.i("ChapChapBranding", "Reset to default hub branding");
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void importConfigJson() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint(Loc.t("{\"hide_reads\": true, \"fake_snap_score\": \"1234567\"}"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12f);
        input.setTypeface(android.graphics.Typeface.MONOSPACE);
        input.setPadding(BC.dp(c, 12f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence clip = cm.getPrimaryClip().getItemAt(0).coerceToText(activity);
                if (clip != null && clip.toString().trim().startsWith("{")) input.setText(clip.toString().trim());
            }
        } catch (Throwable ignored) {
        }
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 10f), BC.dp(c, 8f), BC.dp(c, 10f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 220f)));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Import config JSON"))
                .setView(wrap)
                .setPositiveButton(Loc.t("Import"), (d, w) -> {
                    int n = Prefs.importJson(input.getText().toString().trim());
                    if (n >= 0) {
                        Toast.makeText(activity, Loc.t("Imported ") + n + Loc.t(" setting(s)"), Toast.LENGTH_SHORT).show();
                        root.setBackgroundColor(BC.bg());
                        rerender();
                    } else {
                        Toast.makeText(activity, Loc.t("Invalid JSON"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editEmojiMap() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        String cur = Prefs.getString(Prefs.CUSTOM_EMOJI_JSON, "");
        input.setText(cur.isEmpty() ? Loc.t("{\n  \"\\uD83D\\uDD25\": \"FIRE\",\n  \"\\uD83D\\uDE02\": \"lol\"\n}") : cur);
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12f);
        input.setTypeface(android.graphics.Typeface.MONOSPACE);
        input.setPadding(BC.dp(c, 12f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 10f), BC.dp(c, 8f), BC.dp(c, 10f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 200f)));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Custom emoji map (JSON)"))
                .setMessage(Loc.t("Keys are emojis, values are the replacement text used when sending."))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.CUSTOM_EMOJI_JSON, input.getText().toString().trim());
                    Prefs.setBool(Prefs.CUSTOM_EMOJI_ON, true);
                    rerender();
                })
                .setNeutralButton(Loc.t("Disable"), (d, w) -> {
                    Prefs.setBool(Prefs.CUSTOM_EMOJI_ON, false);
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void appLockPinDialog() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setHint(Loc.t("4-8 digit PIN (default 1234)"));
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setSingleLine(true);
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16f);
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("AppLock PIN"))
                .setMessage(Loc.t("Used when Privacy -> AppLock is on. Unlocks for 2 minutes or until Snapchat restarts."))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String raw = input.getText().toString();
                    if (fr.josselinonduty.snapchat.tools.AppLock.setPin(raw)) {
                        fr.josselinonduty.snapchat.tools.AppLock.lockNow();
                        Toast.makeText(activity, Loc.t("AppLock PIN saved"), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(activity, Loc.t("PIN must be 4-8 digits"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editCustomTheme() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setText(Prefs.getString(Prefs.CUSTOM_THEME_JSON,
                "{\n  \"bg\": \"#0A0C11\",\n  \"card\": \"#11141C\",\n  \"cardAlt\": \"#161A24\",\n  \"text\": \"#F4F6FB\",\n  \"dim\": \"#9AA3B5\",\n  \"chip\": \"#1A1E29\",\n  \"accent\": \"#5B6CFF\"\n}"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12f);
        input.setTypeface(android.graphics.Typeface.MONOSPACE);
        input.setPadding(BC.dp(c, 12f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 10f), BC.dp(c, 8f), BC.dp(c, 10f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 240f)));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Custom JSON theme"))
                .setMessage(Loc.t("Colors as #RRGGBB: bg, card, cardAlt, stroke, divider, text, dim, faint, chip, accent."))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(Prefs.CUSTOM_THEME_JSON, input.getText().toString().trim());
                    Prefs.setBool(Prefs.CUSTOM_THEME_ON, true);
                    root.setBackgroundColor(BC.bg());
                    rerender();
                })
                .setNeutralButton(Loc.t("Disable"), (d, w) -> {
                    Prefs.setBool(Prefs.CUSTOM_THEME_ON, false);
                    root.setBackgroundColor(BC.bg());
                    rerender();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void nukeChatDialog() {
        Context c = getContext();
        final EditText input = new EditText(c);
        input.setHint(Loc.t("Exact chat name from your chat list"));
        input.setSingleLine(true);
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(c, 16f), BC.dp(c, 12f), BC.dp(c, 16f), BC.dp(c, 12f));
        FrameLayout wrap = new FrameLayout(c);
        wrap.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Chat nuke (native)"))
                .setMessage(Loc.t("Calls ConversationManager.clearConversationHistory for the learned chat id. Native Snapchat behaviour applies."))
                .setView(wrap)
                .setPositiveButton(Loc.t("Nuke"), (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) return;
                    String immediate = fr.josselinonduty.snapchat.tools.NativeSender.clearChat(name, (ok, msg) ->
                            Toast.makeText(activity, Loc.t(msg), Toast.LENGTH_LONG).show());
                    if (immediate != null) Toast.makeText(activity, Loc.t(immediate), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    // ------------------------------------------------------------------ toggle engine

    private boolean applyToggle(FeatureRegistry.Feature f, boolean value) {
        try {
            if (!FeatureRegistry.available(f)) return false;
            RemoveAnythingCatalog.Entry ra = RemoveAnythingCatalog.byId(f.id);
            if (ra != null && !ra.eligible) {
                Toast.makeText(activity, ra.ambiguous ? Loc.t("Ledger-only rule: target is ambiguous") : Loc.t("Preserved target stays reachable"), Toast.LENGTH_SHORT).show();
                return false;
            }
            noteRecent(f.id);
            if (f.kind == FeatureRegistry.KIND_STEALTH) {
                Prefs.setStealth(value);
                return true;
            }
            if (Prefs.SPOOFER_ENABLED.equals(f.prefKey)) {
                if (value) {
                    boolean ok = LocationSpoofer.start();
                    if (!ok) {
                        showMockHelp();
                        return false;
                    }
                } else {
                    LocationSpoofer.stop();
                }
                Prefs.setBool(Prefs.SPOOFER_ENABLED, value);
                return true;
            }
            if (Prefs.AUTO_SCHEDULE_ENABLED.equals(f.prefKey)) {
                Prefs.setBool(Prefs.AUTO_SCHEDULE_ENABLED, value);
                AutoSnapScheduler.setEnabled(activity.getApplicationContext(), value);
                if (value && Build.VERSION.SDK_INT >= 31 && !AutoSnapScheduler.canScheduleExact(activity)) {
                    new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Allow exact alarms"))
                            .setMessage(Loc.t("Android 12+ needs Alarms & reminders so background runs fire on time."))
                            .setPositiveButton(Loc.t("Allow"), (d, w) -> {
                                Intent i = AutoSnapScheduler.exactAlarmSettingsIntent(activity);
                                if (i != null) {
                                    try {
                                        activity.startActivity(i);
                                    } catch (Throwable ignored) {
                                    }
                                }
                            })
                            .setNegativeButton(Loc.t("Later"), null)
                            .show();
                }
                return true;
            }
            Prefs.setBool(f.prefKey, value);
            if (ra != null) {
                try { UpsellHider.refresh(activity); } catch (Throwable ignored) {}
            }
            if (Prefs.HIDE_UPSELLS.equals(f.prefKey) || Prefs.HIDE_AI.equals(f.prefKey)) {
                UpsellHider.refresh(activity);
            } else if (Prefs.SECURE_WINDOW.equals(f.prefKey) || Prefs.KEEP_SCREEN_ON.equals(f.prefKey)) {
                ModOverlay.applyWindowFlags(activity);
            } else if (Prefs.AUTO_SAVE_MEDIA.equals(f.prefKey)) {
                MediaVault.sync();
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private void showMockHelp() {
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Allow Snapchat as mock location app"))
                .setMessage(Loc.t("Developer options \u2192 Select mock location app \u2192 Snapchat, then turn the spoofer on again.\n\nSamsung: Settings \u2192 About phone \u2192 Software information \u2192 tap Build number 7\u00D7 if Developer options is hidden."))
                .setPositiveButton(Loc.t("Developer options"), (d, w) -> {
                    try {
                        activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(Loc.t("Close"), null)
                .show();
    }
}
