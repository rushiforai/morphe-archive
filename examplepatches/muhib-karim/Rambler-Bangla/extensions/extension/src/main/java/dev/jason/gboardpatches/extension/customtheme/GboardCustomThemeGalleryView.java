package dev.jason.gboardpatches.extension.customtheme;

import android.app.AlertDialog;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.text.*;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

/** Rboard pack tabs and two-column gallery matching the validated Android UI. */
final class GboardCustomThemeGalleryView {
    static final String SELECTED_PACK_KEY = "custom_theme_selected_pack_sha256";
    private final GboardPatchesSettingsContract.FeatureHost host;
    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newFixedThreadPool(2);
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private final LinearLayout root, tabs;
    private final HorizontalScrollView tabScroller;
    private final GridLayout grid;
    private final TextView status;
    private final ProgressBar progress;
    private final List<Bitmap> previews = new ArrayList<>();
    private List<GboardCustomThemeCatalog.Pack> packs = new ArrayList<>();
    private GboardCustomThemeCatalog.Pack selectedPack;
    private View selectedTab;
    private GboardCustomThemeGalleryFeature.SlotTarget slotTarget = GboardCustomThemeGalleryFeature.SlotTarget.BOTH;
    private boolean previewReady, previewDownloading, previewDownloadFailed, closed;

    GboardCustomThemeGalleryView(GboardPatchesSettingsContract.FeatureHost host) {
        this.host = host; context = host.getContext();
        int primaryText = resolveColor(android.R.attr.textColorPrimary, isNightMode() ? Color.WHITE : Color.BLACK);
        root = new LinearLayout(context); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(0, 0, 0, dp(16));

        LinearLayout statusRow = new LinearLayout(context);
        statusRow.setOrientation(LinearLayout.HORIZONTAL); statusRow.setGravity(Gravity.CENTER_VERTICAL);
        statusRow.setPadding(dp(16), dp(6), dp(12), dp(8));
        progress = new ProgressBar(context); progress.setVisibility(View.INVISIBLE);
        statusRow.addView(progress, new LinearLayout.LayoutParams(dp(32), dp(32)));
        status = new TextView(context); status.setTextColor(primaryText); status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        status.setSingleLine(true); status.setEllipsize(TextUtils.TruncateAt.MARQUEE); status.setMarqueeRepeatLimit(-1);
        status.setHorizontallyScrolling(true); status.setSelected(true); status.setPadding(dp(10), 0, dp(8), 0);
        statusRow.addView(status, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(statusRow, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout tabRow = new LinearLayout(context); tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setGravity(Gravity.CENTER_VERTICAL); tabRow.setPadding(dp(4), 0, dp(4), dp(2));
        tabRow.addView(buildPackPickerButton(primaryText), new LinearLayout.LayoutParams(dp(52), dp(48)));
        tabScroller = new HorizontalScrollView(context); tabScroller.setHorizontalScrollBarEnabled(false); tabScroller.setFillViewport(true);
        tabs = new LinearLayout(context); tabs.setOrientation(LinearLayout.HORIZONTAL); tabs.setGravity(Gravity.CENTER_VERTICAL);
        tabs.setPadding(dp(8), 0, dp(8), dp(6));
        tabScroller.addView(tabs, new HorizontalScrollView.LayoutParams(-2, -2));
        tabRow.addView(tabScroller, new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(tabRow);

        grid = new GridLayout(context); grid.setColumnCount(2); grid.setUseDefaultMargins(false);
        grid.setPadding(dp(8), dp(4), dp(8), dp(96));
        root.addView(grid, new LinearLayout.LayoutParams(-1, -2));
        load();
    }

    View getView() { return root; }
    void setSlotTarget(GboardCustomThemeGalleryFeature.SlotTarget t) {
        slotTarget = t == null ? GboardCustomThemeGalleryFeature.SlotTarget.BOTH : t; refreshStatus();
    }

    void close() {
        if (closed) return;
        closed = true; worker.shutdownNow(); grid.removeAllViews(); releasePreviews();
    }

    private void load() {
        try {
            packs = GboardCustomThemeCatalog.load(context);
            if (packs.isEmpty()) throw new IllegalStateException("Catalog is empty");
            String sel = prefs().getString(SELECTED_PACK_KEY, "");
            selectedPack = packs.get(0);
            for (GboardCustomThemeCatalog.Pack p : packs) if (p.sha256.equals(sel)) { selectedPack = p; break; }
            rebuildTabs(); startPreviewDownload(); rebuildGrid();
        } catch (Throwable failure) { status.setText(text(R.string.gboard_patches_custom_theme_catalog_failed)); }
    }

    private View buildPackPickerButton(int color) {
        View button = new View(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            { paint.setStyle(Paint.Style.STROKE); paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeWidth(dp(2)); }
            @Override protected void onDraw(Canvas canvas) {
                super.onDraw(canvas); paint.setColor(color);
                float left = (getWidth() - dp(24)) / 2f, top = (getHeight() - dp(24)) / 2f;
                for (int y : new int[]{7, 12, 17}) canvas.drawLine(left + dp(5), top + dp(y), left + dp(19), top + dp(y), paint);
            }
        };
        button.setContentDescription(text(R.string.gboard_patches_custom_theme_choose_pack));
        button.setOnClickListener(view -> invokeSafely(this::showPackChooser));
        return button;
    }

    private void rebuildTabs() {
        tabs.removeAllViews(); selectedTab = null;
        int accent = resolveColor(android.R.attr.colorAccent, Color.rgb(66, 133, 244));
        int textColor = resolveColor(android.R.attr.textColorPrimary, isNightMode() ? Color.WHITE : Color.BLACK);
        for (GboardCustomThemeCatalog.Pack pack : packs) {
            TextView tab = new TextView(context);
            String marker = GboardCustomThemeRepository.isCachePresent(context, pack) ? "✓ " : "";
            SpannableString label = new SpannableString(marker + pack.name + " (" + pack.themes.size() + ")");
            if (!marker.isEmpty()) label.setSpan(new ForegroundColorSpan(Color.rgb(46, 160, 67)), 0, marker.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tab.setText(label); tab.setGravity(Gravity.CENTER); tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            tab.setPadding(dp(16), dp(10), dp(16), dp(10));
            boolean sel = pack == selectedPack; if (sel) selectedTab = tab;
            tab.setTextColor(sel ? accent : textColor);
            tab.setBackground(roundedBg(sel ? Color.argb(36, Color.red(accent), Color.green(accent), Color.blue(accent)) : Color.TRANSPARENT, 18));
            tab.setOnClickListener(view -> invokeSafely(() -> selectPack(pack)));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, dp(44)); params.setMargins(dp(4), 0, dp(4), 0);
            tabs.addView(tab, params);
        }
        tabScroller.post(this::scrollSelectedTabIntoView);
    }

    private void selectPack(GboardCustomThemeCatalog.Pack pack) {
        if (closed || busy.get()) return;
        if (pack == selectedPack) { tabScroller.post(this::scrollSelectedTabIntoView); return; }
        selectedPack = pack; prefs().edit().putString(SELECTED_PACK_KEY, pack.sha256).commit();
        rebuildTabs(); rebuildGrid();
    }

    private void scrollSelectedTabIntoView() {
        if (closed || selectedTab == null) return;
        int target = Math.max(0, selectedTab.getLeft() - tabs.getPaddingLeft());
        int maximum = Math.max(0, tabs.getWidth() - tabScroller.getWidth());
        tabScroller.smoothScrollTo(Math.min(target, maximum), 0);
    }

    private void showPackChooser() {
        if (closed || packs.isEmpty()) return;
        String[] labels = new String[packs.size()]; int checked = 0;
        for (int i = 0; i < packs.size(); i++) {
            GboardCustomThemeCatalog.Pack p = packs.get(i);
            labels[i] = (GboardCustomThemeRepository.isCachePresent(context, p) ? "✓ " : "") + p.name;
            if (p == selectedPack) checked = i;
        }
        new AlertDialog.Builder(context).setTitle(text(R.string.gboard_patches_custom_theme_choose_pack))
                .setSingleChoiceItems(labels, checked, (d, w) -> invokeSafely(() -> { selectPack(packs.get(w)); d.dismiss(); }))
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    void showDeletePacksDialog() {
        try {
            if (closed) return;
            List<GboardCustomThemeCatalog.Pack> cached = new ArrayList<>();
            for (GboardCustomThemeCatalog.Pack p : packs) if (GboardCustomThemeRepository.isCachePresent(context, p)) cached.add(p);
            if (cached.isEmpty()) { Toast.makeText(context, text(R.string.gboard_patches_custom_theme_no_downloads), Toast.LENGTH_SHORT).show(); return; }
            String[] labels = new String[cached.size()]; boolean[] checked = new boolean[cached.size()];
            for (int i = 0; i < cached.size(); i++) labels[i] = cached.get(i).name + " (" + formatBytes(cached.get(i).bytes) + ")";
            AlertDialog dialog = new AlertDialog.Builder(context).setTitle(text(R.string.gboard_patches_custom_theme_delete_downloads))
                    .setMultiChoiceItems(labels, checked, (ignored, w, sel) -> invokeSafely(() -> checked[w] = sel))
                    .setNeutralButton(text(R.string.gboard_patches_custom_theme_select_all), null)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(text(R.string.gboard_patches_custom_theme_delete), (ignored, w) -> invokeSafely(() -> {
                        int removed = 0;
                        for (int i = 0; i < cached.size(); i++) if (checked[i]) removed += GboardCustomThemeRepository.deletePackCache(context, cached.get(i));
                        rebuildTabs(); refreshStatus();
                        Toast.makeText(context, GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_deleted, removed), Toast.LENGTH_SHORT).show();
                    })).create();
            dialog.setOnShowListener(ignored -> invokeSafely(() -> dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> invokeSafely(() -> {
                for (int i = 0; i < checked.length; i++) { checked[i] = true; dialog.getListView().setItemChecked(i, true); }
            }))));
            dialog.show();
        } catch (Throwable ignored) {}
    }

    private void rebuildGrid() {
        grid.removeAllViews(); previews.clear(); refreshStatus();
        int width = Math.max(dp(148), (context.getResources().getDisplayMetrics().widthPixels - dp(42)) / 2);
        for (GboardCustomThemeCatalog.Theme theme : selectedPack.themes) {
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = width; params.height = ViewGroup.LayoutParams.WRAP_CONTENT; params.setMargins(dp(5), dp(5), dp(5), dp(5));
            grid.addView(createThemeCard(theme, width), params);
        }
    }

    private void startPreviewDownload() {
        if (closed) return;
        previewReady = GboardCustomThemePreviewRepository.isInstalled(context);
        if (previewReady) { previewDownloadFailed = false; return; }
        previewDownloadFailed = false; previewDownloading = true;
        progress.setIndeterminate(true); progress.setVisibility(View.VISIBLE);
        status.setText(text(R.string.gboard_patches_custom_theme_preview_downloading));
        worker.execute(() -> {
            try {
                GboardCustomThemePreviewRepository.ensureInstalled(context, new GboardCustomThemePreviewRepository.Progress() {
                    @Override public void update(long done, long total) {
                        postSafely(() -> updatePreviewDownloadProgress(done, total));
                    }
                    @Override public void preparing() {
                        postSafely(() -> {
                            if (!closed && !busy.get()) { progress.setIndeterminate(true); status.setText(text(R.string.gboard_patches_custom_theme_preview_preparing)); }
                        });
                    }
                });
                postSafely(() -> {
                    if (closed) return;
                    previewReady = true; previewDownloading = false; previewDownloadFailed = false;
                    if (!busy.get()) progress.setVisibility(View.INVISIBLE);
                    rebuildGrid();
                });
            } catch (Throwable failure) {
                postSafely(() -> {
                    if (closed) return;
                    previewReady = false; previewDownloading = false; previewDownloadFailed = true;
                    if (!busy.get()) { progress.setVisibility(View.INVISIBLE); status.setText(text(R.string.gboard_patches_custom_theme_preview_failed)); }
                });
            }
        });
    }

    private View createThemeCard(GboardCustomThemeCatalog.Theme theme, int width) {
        int textColor = resolveColor(android.R.attr.textColorPrimary, isNightMode() ? Color.WHITE : Color.BLACK);
        LinearLayout card = new LinearLayout(context); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(8), dp(8), dp(8), dp(8));
        card.setBackground(roundedBg(resolveColor(android.R.attr.colorBackgroundFloating, isNightMode() ? Color.rgb(38, 38, 38) : Color.rgb(245, 245, 245)), 16));
        Bitmap bmp = decodePreview(theme.previewAsset, width - dp(16));
        ImageView image = new ImageView(context); image.setScaleType(bmp == null ? ImageView.ScaleType.CENTER : ImageView.ScaleType.CENTER_CROP);
        if (bmp == null) image.setImageResource(android.R.drawable.ic_menu_gallery); else { previews.add(bmp); image.setImageBitmap(bmp); }
        card.addView(image, new LinearLayout.LayoutParams(-1, dp(116)));
        TextView name = new TextView(context); name.setText(theme.name); name.setTextColor(textColor); name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        name.setMaxLines(2); name.setPadding(dp(4), dp(8), dp(4), 0); card.addView(name);
        TextView pack = new TextView(context); pack.setText((GboardCustomThemeRepository.isCachePresent(context, selectedPack) ? "✓ " : "") + selectedPack.name);
        pack.setTextColor(textColor); pack.setAlpha(0.68f); pack.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); pack.setPadding(dp(4), dp(3), dp(4), dp(2));
        card.addView(pack);
        card.setClickable(true); card.setFocusable(true);
        card.setContentDescription(GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_apply, theme.name));
        card.setOnClickListener(view -> invokeSafely(() -> apply(theme)));
        return card;
    }

    private void apply(GboardCustomThemeCatalog.Theme theme) {
        if (closed || busy.get()) return;
        SharedPreferences prefs = prefs();
        if (!GboardCustomThemeSettings.readEnabled(prefs)) return;
        if (slotTarget == GboardCustomThemeGalleryFeature.SlotTarget.DAY) { executeThemeApply(theme, Boolean.FALSE); return; }
        if (slotTarget == GboardCustomThemeGalleryFeature.SlotTarget.NIGHT) { executeThemeApply(theme, Boolean.TRUE); return; }
        if (GboardCustomThemeSettings.readDayNightEnabled(prefs)) {
            new AlertDialog.Builder(context).setTitle(GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_apply_target_title, theme.name))
                    .setItems(new CharSequence[]{ text(R.string.gboard_patches_custom_theme_apply_target_day),
                                    text(R.string.gboard_patches_custom_theme_apply_target_night), text(R.string.gboard_patches_custom_theme_apply_target_both) },
                            (ignored, w) -> invokeSafely(() -> {
                                if (w == 0) executeThemeApply(theme, Boolean.FALSE);
                                else if (w == 1) executeThemeApply(theme, Boolean.TRUE);
                                else { GboardCustomThemeSettings.writeDayNightEnabled(prefs, false); executeThemeApply(theme, null); }
                            })).setNegativeButton(android.R.string.cancel, null).show();
            return;
        }
        executeThemeApply(theme, null);
    }

    private void executeThemeApply(GboardCustomThemeCatalog.Theme theme, Boolean slotForNight) {
        if (closed || !busy.compareAndSet(false, true)) return;
        if (!GboardCustomThemeSettings.readEnabled(prefs())) { busy.set(false); return; }
        final GboardCustomThemeCatalog.Pack pack = selectedPack;
        prefs().edit().putString(SELECTED_PACK_KEY, pack.sha256).commit();
        boolean cached = GboardCustomThemeRepository.isCached(context, pack);
        progress.setIndeterminate(cached); progress.setVisibility(View.VISIBLE);
        status.setText(GboardSettingsText.format(context, cached ? R.string.gboard_patches_custom_theme_applying : R.string.gboard_patches_custom_theme_downloading,
                cached ? theme.name : pack.name));
        worker.execute(() -> {
            try {
                File inner = GboardCustomThemeRepository.extractTheme(context, pack, theme, (done, total) -> postSafely(() -> {
                    if (closed) return;
                    long eff = total > 0 ? total : pack.bytes; int pct = eff > 0 ? (int) Math.min(100L, done * 100L / eff) : 0;
                    progress.setIndeterminate(false); progress.setMax(100); progress.setProgress(pct);
                    status.setText(GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_download_progress, pack.name, pct));
                }));
                if (slotForNight != null) {
                    GboardCustomThemeInstaller.installForSlot(context, inner, theme.preferKeyBorder, slotForNight, theme.name);
                    postSafely(() -> {
                        if (closed) return;
                        busy.set(false); progress.setVisibility(View.INVISIBLE); refreshStatus();
                        Toast.makeText(context, GboardSettingsText.format(context,
                                slotForNight ? R.string.gboard_patches_custom_theme_slot_set_night : R.string.gboard_patches_custom_theme_slot_set_day, theme.name),
                                Toast.LENGTH_SHORT).show();
                    });
                } else {
                    GboardCustomThemeInstaller.install(context, inner, theme.preferKeyBorder);
                    postSafely(() -> handleCommittedInstall(theme.name));
                }
            } catch (Throwable failure) {
                postSafely(() -> {
                    if (closed) return;
                    busy.set(false); progress.setVisibility(View.INVISIBLE);
                    status.setText(GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_failed, theme.name));
                    Toast.makeText(context, text(R.string.gboard_patches_custom_theme_failed_toast), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    void handleCommittedInstall(String themeName) {
        // Restart after a committed install before checking closed.
        try { GboardPatchesSettingsContract.requestTargetRestart(host); } catch (Throwable ignored) {}
        if (closed) return;
        try {
            busy.set(false); progress.setVisibility(View.INVISIBLE);
            Toast.makeText(context, GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_applied, themeName), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
    }

    private void refreshStatus() {
        if (selectedPack == null || previewDownloading || busy.get()) return;
        if (previewDownloadFailed) { status.setText(text(R.string.gboard_patches_custom_theme_preview_failed)); return; }
        String base = GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_pack_loaded, selectedPack.name, selectedPack.themes.size(), formatBytes(selectedPack.bytes));
        status.setText(slotTarget == GboardCustomThemeGalleryFeature.SlotTarget.DAY ? GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_gallery_target_day, base)
                : (slotTarget == GboardCustomThemeGalleryFeature.SlotTarget.NIGHT ? GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_gallery_target_night, base) : base));
    }

    private Bitmap decodePreview(String assetPath, int targetWidth) {
        if (!previewReady || assetPath == null || assetPath.isEmpty()) return null;
        try {
            File preview = GboardCustomThemePreviewRepository.resolve(context, assetPath); if (preview == null) return null;
            BitmapFactory.Options opts = new BitmapFactory.Options(); opts.inJustDecodeBounds = true;
            try (FileInputStream in = new FileInputStream(preview)) { BitmapFactory.decodeStream(in, null, opts); }
            int s = 1; while (opts.outWidth / s > targetWidth * 2) s *= 2;
            opts.inJustDecodeBounds = false; opts.inSampleSize = Math.max(1, s); opts.inPreferredConfig = Bitmap.Config.RGB_565;
            try (FileInputStream in = new FileInputStream(preview)) { return BitmapFactory.decodeStream(in, null, opts); }
        } catch (Throwable ignored) { return null; }
    }

    private void updatePreviewDownloadProgress(long done, long total) {
        if (closed || busy.get()) return;
        if (total <= 0L) { progress.setIndeterminate(true); status.setText(text(R.string.gboard_patches_custom_theme_preview_downloading)); return; }
        int pct = (int) Math.min(100L, done * 100L / total);
        progress.setIndeterminate(false); progress.setMax(100); progress.setProgress(pct);
        status.setText(GboardSettingsText.format(context, R.string.gboard_patches_custom_theme_preview_download_progress, pct));
    }

    private void releasePreviews() { previews.clear(); }

    private static String formatBytes(long b) { return b >= 1_000_000L ? String.format(Locale.US, "%.2fMB", b / 1_000_000d) : Math.max(1L, Math.round(b / 1_000d)) + "KB"; }
    private GradientDrawable roundedBg(int color, int radiusDp) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(radiusDp)); return g; }

    private int resolveColor(int attr, int fallback) {
        TypedValue v = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, v, true)) {
            if (v.resourceId != 0) try { return context.getColor(v.resourceId); } catch (Throwable ignored) { return fallback; }
            return v.data;
        }
        return fallback;
    }

    private boolean isNightMode() { return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES; }
    private int dp(int v) { return Math.round(v * context.getResources().getDisplayMetrics().density); }
    private SharedPreferences prefs() { return GboardPatchesSettings.preferences(context); }
    private String text(int id) { return GboardSettingsText.get(context, id); }
    private void invokeSafely(Runnable callback) { try { callback.run(); } catch (Throwable ignored) {} }
    private void postSafely(Runnable r) { main.post(() -> invokeSafely(r)); }
}
