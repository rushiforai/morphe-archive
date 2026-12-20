package dev.jason.gboardpatches.extension.symbolfooter;

import android.app.Activity;
import android.content.*;
import android.util.Log;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;
import static dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettings.*;

public final class GboardSymbolFooterOrderSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private static final String[] TAB_KEYS = {
            SYMBOL_FOOTER_TAB_EMOJI, SYMBOL_FOOTER_TAB_CUSTOM_SYMBOLS, SYMBOL_FOOTER_TAB_EMOTICON,
            SYMBOL_FOOTER_TAB_GIF, SYMBOL_FOOTER_TAB_STICKER
    };
    private static final int[] TAB_LABEL_RES = {
            R.string.gboard_patches_symbol_tab_emoji, R.string.gboard_patches_symbol_tab_custom_symbols,
            R.string.gboard_patches_symbol_tab_emoticon, R.string.gboard_patches_symbol_tab_gif,
            R.string.gboard_patches_symbol_tab_sticker
    };
    private final Context stringContext;
    public GboardSymbolFooterOrderSettingsFeature() { this(null); }
    public GboardSymbolFooterOrderSettingsFeature(Context context) { this.stringContext = context; }
    private String t(int resId) { return GboardSettingsText.get(stringContext, resId); }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_symbol_footer_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_symbol_footer_summary); }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_SYMBOL_FOOTER_ORDER);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            Context ctx = host.getContext(); SharedPreferences prefs = preferences(ctx); ensureDefaults(prefs);
            List<String> currentOrder = visibleOrder(readSymbolFooterOrder(prefs), availableTabTypes(ctx));
            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(),
                    t(R.string.gboard_patches_symbol_footer_header_summary), Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_symbol_footer_section_current),
                                    Collections.singletonList(new GboardPatchesSettingsContract.DetailRow(
                                            t(R.string.gboard_patches_symbol_footer_current_title),
                                            buildCurrentOrderSummary(currentOrder), true, true))),
                            new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_symbol_footer_section_behavior),
                                    Collections.singletonList(new GboardPatchesSettingsContract.CommandRow(
                                            t(R.string.gboard_patches_symbol_footer_reorder_title),
                                            t(R.string.gboard_patches_symbol_footer_reorder_summary), true, () -> showReorderDialog(host)))),
                            new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_symbol_footer_section_advanced), null,
                                    GboardPatchesSettingsContract.SectionStyle.ADVANCED,
                                    Collections.singletonList(new GboardPatchesSettingsContract.DangerRow(
                                            t(R.string.gboard_patches_symbol_footer_reset_title),
                                            t(R.string.gboard_patches_symbol_footer_reset_summary), true, () -> resetOrder(host),
                                            t(R.string.gboard_patches_symbol_footer_reset_confirm_title),
                                            t(R.string.gboard_patches_symbol_footer_reset_confirm_message))))));
        } catch (Throwable t) { Log.w(TAG, "Failed to render Emojis, stickers & GIFs settings screen", t); return buildErrorScreen(); }
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(),
                t(R.string.gboard_patches_symbol_footer_header_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        t(R.string.gboard_patches_symbol_footer_error_title),
                        t(R.string.gboard_patches_symbol_footer_error_summary), GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private void showReorderDialog(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null || !(host.getContext() instanceof Activity activity)) return;
        try {
            List<String> available = availableTabTypes(activity);
            if (available.isEmpty()) { Log.i(TAG, "Skipping reorder dialog because no tabs are available"); return; }
            List<String> stored = readSymbolFooterOrder(activity), current = visibleOrder(stored, available);
            GboardPatchesSettingsContract.showManagedDialog(host, onDismiss ->
                    GboardSymbolFooterOrderEditorDialog.show(activity, current, this::tabLabel,
                            reordered -> saveReorderedOrder(activity, host, stored, available, reordered), onDismiss));
        } catch (Throwable t) { Log.w(TAG, "Failed to show Emojis, stickers & GIFs reorder dialog", t); }
    }

    private static void saveReorderedOrder(Context ctx, GboardPatchesSettingsContract.FeatureHost host,
            List<String> storedOrder, List<String> availableTabs, List<String> reordered) {
        try {
            List<String> merged = mergeStoredAndVisibleOrder(storedOrder, reordered, availableTabs);
            Log.i(TAG, "Saving expression footer tab order: visible=" + reordered + ", merged=" + merged
                    + ", stored=" + storedOrder + ", available=" + availableTabs);
            writeSymbolFooterOrder(ctx, merged);
        } catch (Throwable t) { Log.w(TAG, "Failed to save expression footer tab order", t); }
        finally { safeRefresh(host); }
    }

    private static void resetOrder(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null) return;
        try { writeSymbolFooterOrder(host.getContext(), DEFAULT_SYMBOL_FOOTER_ORDER); }
        catch (Throwable t) { Log.w(TAG, "Failed to reset expression footer tab order", t); }
        safeRefresh(host);
    }

    private static List<String> availableTabTypes(Context ctx) {
        boolean hasCustom = GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_CUSTOM_SYMBOLS);
        List<String> tabs = new ArrayList<>();
        for (String tab : DEFAULT_SYMBOL_FOOTER_ORDER) if (hasCustom || !SYMBOL_FOOTER_TAB_CUSTOM_SYMBOLS.equals(tab)) tabs.add(tab);
        return tabs;
    }

    private static List<String> visibleOrder(List<String> storedOrder, List<String> availableTabs) {
        LinkedHashSet<String> allowed = new LinkedHashSet<>(availableTabs), visible = new LinkedHashSet<>();
        if (storedOrder != null) for (String tab : storedOrder) if (allowed.contains(tab)) visible.add(tab);
        visible.addAll(availableTabs); return new ArrayList<>(visible);
    }

    private static List<String> mergeStoredAndVisibleOrder(
            List<String> storedOrder, List<String> visibleOrder, List<String> availableTabs) {
        List<String> stored = storedOrder != null && !storedOrder.isEmpty() ? storedOrder : DEFAULT_SYMBOL_FOOTER_ORDER;
        List<String> visible = visibleOrder(visibleOrder, availableTabs);
        LinkedHashSet<String> availableSet = new LinkedHashSet<>(availableTabs);
        Map<Integer, List<String>> hiddenBySlot = new LinkedHashMap<>();
        int visibleCount = 0;
        for (String tab : stored) {
            if (availableSet.contains(tab)) { visibleCount++; continue; }
            hiddenBySlot.computeIfAbsent(visibleCount, k -> new ArrayList<>()).add(tab);
        }
        List<String> merged = new ArrayList<>();
        if (hiddenBySlot.get(0) != null) merged.addAll(hiddenBySlot.get(0));
        for (int i = 0; i < visible.size(); i++) {
            merged.add(visible.get(i));
            if (hiddenBySlot.get(i + 1) != null) merged.addAll(hiddenBySlot.get(i + 1));
        }
        return merged;
    }

    private String buildCurrentOrderSummary(List<String> currentOrder) {
        if (currentOrder == null || currentOrder.isEmpty()) return t(R.string.gboard_patches_symbol_footer_empty_summary);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < currentOrder.size(); i++) { if (i > 0) sb.append('\n'); sb.append(i + 1).append(". ").append(tabLabel(currentOrder.get(i))); }
        return sb.toString();
    }

    private String tabLabel(String tabType) {
        if (tabType == null) return null;
        for (int i = 0; i < TAB_KEYS.length; i++) if (TAB_KEYS[i].equals(tabType)) return t(TAB_LABEL_RES[i]);
        return tabType;
    }

    private static void safeRefresh(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null) return;
        try { GboardPatchesSettingsContract.refresh(host); }
        catch (Throwable t) { Log.w(TAG, "Failed to refresh settings after expression footer update", t); }
    }
}
