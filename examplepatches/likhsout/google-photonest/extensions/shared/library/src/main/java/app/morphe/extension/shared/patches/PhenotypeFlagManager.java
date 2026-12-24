package app.morphe.extension.shared.patches;

import android.app.Activity;
import android.app.Dialog;
import android.content.*;
import android.content.res.*;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import org.json.JSONObject;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import javax.xml.parsers.DocumentBuilderFactory;
import app.morphe.extension.shared.*;
import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry;
import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.CuratedFlag;
import app.morphe.extension.shared.settings.MorpheSettingsScreen;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;
import static app.morphe.extension.shared.settings.MorpheUiPrimitives.*;

/** Material 3 Phenotype Flag Manager with virtualized ListView, debounced search, and JSON/XML/KV import. */
public final class PhenotypeFlagManager {
    public static boolean isPatchIncluded() { return false; }
    public static boolean shouldApplyCuratedPresets() { return false; }

    private static final String PREF_NAME = "com.google.android.apps.photos.phenotype", SETTINGS_PILL_TAG = "morphe_photos_flags_pill";
    public static final String CUSTOM_FLAGS_KEY = "_morphe_custom_flag_ids", SEEDED_MARKER = "_morphe_flags_seeded";
    public static final String SETTINGS_CARD_TAG = "morphe_settings_card", SETTINGS_TOP_CHIP_TAG = "morphe_settings_top_chip";
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    public static final int DOCK_TAB_FLAGS = 0, DOCK_TAB_TOOLKIT = 1, DOCK_TAB_LOGS = 2;

    private static volatile String sPatchComponentsMode = "both";
    private static Dialog sCurrentOpenDialog;
    private static final int TAG_ABOUT_HOOKED = 0x7E3A9101;
    private static volatile int sInternalStringResId;
    private static final String[][] CATEGORY_TITLE_MAP = {
        {"Video Remix", "Video Remix & AI Styling"}, {"Photo Remix", "Photo Remix (Prompt Art)"},
        {"Highlight Video", "Highlight Video Recipes"}, {"Outfit Try-on", "Virtual Outfit Try-On"},
        {"My Fits", "Virtual Outfit Try-On"}, {"Collage", "Collage & Scrapbook"},
        {"Scrapbook", "Collage & Scrapbook"}, {"Cinematic Photo", "Cinematic 3D Photos"},
        {"Animation", "Animations & GIF Editor"}, {"Moods", "Moods Color Grading"},
        {"Storefront", "Creative Studio Hub"}, {"Creative Studio", "Creative Studio Hub"},
        {"3D Pop-Out", "Memories: 3D Pop-Out"}, {"Cutouts", "Memories: 3D Pop-Out"},
        {"Player Controls", "Memories: Player & Music"}, {"Sound", "Memories: Player & Music"},
        {"Navigation", "Floating Navigation Bar"}, {"Floating Bar", "Floating Navigation Bar"},
        {"Collections", "Collections & Shelves V2"}, {"Shelves", "Collections & Shelves V2"},
        {"AI Photo", "AI Magic Editor Suite"}, {"Editor Tools", "AI Magic Editor Suite"},
        {"Magic Editor", "AI Magic Editor Suite"}, {"OneGoogle", "Subscriber Avatar Ring"},
        {"Avatar Rings", "Subscriber Avatar Ring"}
    };

    private PhenotypeFlagManager() {}
    public static void setCurrentOpenDialog(Dialog d) { sCurrentOpenDialog = d; }
    public static Dialog getCurrentOpenDialog() { return sCurrentOpenDialog; }
    public static void dismissCurrentOpenDialog() {
        if (sCurrentOpenDialog != null) { try { if (sCurrentOpenDialog.isShowing()) sCurrentOpenDialog.dismiss(); } catch (Throwable ignored) {} sCurrentOpenDialog = null; }
    }

    public static void updateDockTabState(Activity a, int activeTab) {
        if (a == null) return;
        a.runOnUiThread(() -> {
            try {
                FrameLayout content = a.findViewById(android.R.id.content);
                View dockView = content != null ? content.findViewWithTag(SETTINGS_PILL_TAG) : null;
                if (!(dockView instanceof ViewGroup)) return;
                ViewGroup dock = (ViewGroup) dockView; Theme theme = Theme.get(a);
                Object[][] tabs = {{"dock_item_flags", DOCK_TAB_FLAGS, MaterialVectorDrawable.TYPE_TUNE},
                        {"dock_item_toolkit", DOCK_TAB_TOOLKIT, MaterialVectorDrawable.TYPE_TOOLKIT},
                        {"dock_item_logs", DOCK_TAB_LOGS, MaterialVectorDrawable.TYPE_LOGS}};
                for (Object[] t : tabs) styleDockItem(dock.findViewWithTag((String) t[0]), activeTab == (Integer) t[1], (Integer) t[2], theme);
            } catch (Throwable t) { Logger.printException(() -> "Error updating dock tab state", t); }
        });
    }

    private static void styleDockItem(View item, boolean active, int iconType, Theme theme) {
        if (!(item instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) item;
        if (vg.getBackground() instanceof GradientDrawable) ((GradientDrawable) vg.getBackground()).setColor(active ? theme.primaryContainer : Color.TRANSPARENT);
        int fg = active ? theme.onPrimaryContainer : theme.textPrimary;
        if (vg.getChildCount() > 0 && vg.getChildAt(0) instanceof ImageView) ((ImageView) vg.getChildAt(0)).setImageDrawable(new MaterialVectorDrawable(iconType, fg));
        if (vg.getChildCount() > 1 && vg.getChildAt(1) instanceof TextView) ((TextView) vg.getChildAt(1)).setTextColor(fg);
    }

    public static Drawable getStockDrawable(Context ctx, String name, int tint) {
        if (ctx == null || name == null) return null;
        try {
            int id = ctx.getResources().getIdentifier(name, "drawable", ctx.getPackageName());
            Drawable d = id != 0 ? ctx.getDrawable(id) : null;
            if (d != null) { d = d.mutate(); if (Build.VERSION.SDK_INT >= 21) d.setTint(tint); return d; }
        } catch (Throwable t) { Logger.printException(() -> "Error loading stock drawable: " + name, t); }
        return null;
    }

    private static String cleanCategoryTitle(String cat) {
        if (cat == null) return "";
        String s = cat.trim();
        for (String[] p : CATEGORY_TITLE_MAP) if (s.contains(p[0])) return p[1];
        s = s.replaceAll("^[\\p{So}\\p{Cs}\\p{Cn}\\p{Sk}\\p{Sc}\\s]+", "").replaceAll("(?i)^Create\\s*Tab:\\s*(Tool\\s*\\d+\\s*—\\s*)?", "")
                .replaceAll("(?i)^Editor:\\s*", "").replaceAll("\\s*\\((?:Stamp\\s*M2|AMC\\s*Recipes)\\)", "").replaceAll("[🎨🎬👗📄🎥🎞️✨⚡📊🛠️🔍➕⋮✕▶▼▲⭕🏛️🎵🧭📁🪄🖼️]", "").trim();
        return s.isEmpty() ? cat : s;
    }

    private static String cleanCategorySubtitle(String desc, String cat) {
        if (desc == null || desc.isEmpty()) desc = PhotoFlagsRegistry.getCategoryTriggerDescription(cat);
        if (desc == null) return null;
        String s = desc.trim().replaceAll("^[\\p{So}\\s]*⚡?\\s*Triggers:\\s*", "").replaceAll("(?i)\\s*in\\s*Create\\s*Tab$", "").replaceAll("[⚡✨🎨🎬👗📄🎥🎞️]", "").trim();
        return s.isEmpty() ? null : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static boolean isDarkTheme(Context ctx) { return MorpheUiPrimitives.isDarkTheme(ctx); }
    public static SharedPreferences getPrefs(Context ctx) { return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE); }
    public static void setComponentsMode(String m) { if (m != null && !m.trim().isEmpty()) sPatchComponentsMode = m.trim().toLowerCase(); }
    public static String getComponentsMode() { return sPatchComponentsMode; }

    public static String getEffectiveComponentsMode(Context ctx) {
        if (sPatchComponentsMode != null && !"both".equalsIgnoreCase(sPatchComponentsMode.trim())) return sPatchComponentsMode.trim().toLowerCase();
        try {
            if (ctx != null) {
                SharedPreferences sp = getPrefs(ctx);
                if (sp.getBoolean("_components_mode_user_explicit", false)) {
                    String saved = sp.getString("_components_mode", null);
                    if (saved != null && !saved.trim().isEmpty()) return saved.trim().toLowerCase();
                }
            }
        } catch (Throwable ignored) {}
        return "both";
    }

    public static void refreshFloatingPill(Activity a) { if (a != null && !a.isFinishing() && !a.isDestroyed()) injectSettingsCard(a); }

    public static void hookAboutActivity(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        a.runOnUiThread(() -> { try { View dec = a.getWindow().getDecorView(); dec.getViewTreeObserver().addOnGlobalLayoutListener(() -> { try { attachAboutEasterEgg(a, dec); } catch (Throwable ignored) {} }); } catch (Throwable ignored) {} });
    }

    private static void attachAboutEasterEgg(Activity a, View v) {
        if (v instanceof TextView) {
            TextView tv = (TextView) v; CharSequence cs = tv.getText(); if (cs == null || tv.getTag(TAG_ABOUT_HOOKED) != null) return;
            String s = cs.toString().trim();
            if (s.equalsIgnoreCase("Version") || s.toLowerCase().startsWith("version ") || s.matches("^\\d+\\.\\d+(\\.\\d+)?.*")) {
                tv.setTag(TAG_ABOUT_HOOKED, Boolean.TRUE);
                View.OnLongClickListener lc = x -> { try { PhotosModelSeeder.showModelManagerDialog(a); } catch (Throwable ignored) {} return true; };
                tv.setOnLongClickListener(lc);
                if (tv.getParent() instanceof View) { ((View) tv.getParent()).setOnLongClickListener(lc); if (((View) tv.getParent()).getParent() instanceof View) ((View) ((View) tv.getParent()).getParent()).setOnLongClickListener(lc); }
            }
        } else if (v instanceof ViewGroup) { ViewGroup vg = (ViewGroup) v; for (int i = 0; i < vg.getChildCount(); i++) attachAboutEasterEgg(a, vg.getChildAt(i)); }
    }

    private static int getBoundInternalStringResId() { return 0; }
    private static int getBoundTuneIconResId() { return 0; }
    private static int getBoundActionBarContainerId() { return 0; }

    public static String resolveSettingsString(int resId) {
        if (resId <= 0) return "";
        int bound = getBoundInternalStringResId();
        if ((bound != 0 && resId == bound) || (sInternalStringResId != 0 && resId == sInternalStringResId)) return "Morphe";
        if (bound != 0) return null;
        try {
            Context ctx = Utils.getContext();
            if (ctx != null && "photos_settings_internal".equals(ctx.getResources().getResourceEntryName(resId))) { sInternalStringResId = resId; return "Morphe"; }
        } catch (Throwable ignored) {}
        return null;
    }

    public static void hookInternalActivity(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        a.runOnUiThread(() -> {
            try { if (a.getActionBar() != null) a.getActionBar().hide(); } catch (Throwable ignored) {}
            try { Object ab = a.getClass().getMethod("getSupportActionBar").invoke(a); if (ab != null) ab.getClass().getMethod("hide").invoke(ab); } catch (Throwable ignored) {}
            try {
                int abId = getBoundActionBarContainerId();
                if (abId == 0) abId = a.getResources().getIdentifier("action_bar_container", "id", a.getPackageName());
                View abView = abId != 0 ? a.findViewById(abId) : null; if (abView != null) abView.setVisibility(View.GONE);
            } catch (Throwable ignored) {}
            applyWindowChrome(a.getWindow(), Theme.get(a));
            View rootView = MorpheSettingsScreen.createRootView(a, a::finish, false);
            FrameLayout content = a.findViewById(android.R.id.content);
            if (content != null) { content.removeAllViews(); content.addView(rootView, new FrameLayout.LayoutParams(MATCH, MATCH)); } else a.setContentView(rootView);
        });
    }

    public static void injectSettingsCardFlags(Activity a) { setComponentsMode("flags"); hookSettingsActivity(a); }
    public static void injectSettingsCardToolkit(Activity a) { setComponentsMode("toolkit"); hookSettingsActivity(a); }
    public static void injectSettingsCardBoth(Activity a) { setComponentsMode("both"); hookSettingsActivity(a); }
    public static void injectSettingsCard(Activity a) { hookSettingsActivity(a); }

    public static void hookSettingsActivity(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        if (getBoundInternalStringResId() == 0 && sInternalStringResId == 0) try {
            int id = a.getResources().getIdentifier("photos_settings_internal", "string", a.getPackageName()); if (id != 0) sInternalStringResId = id;
        } catch (Throwable ignored) {}
        try {
            int tune = getBoundTuneIconResId();
            if (tune == 0) tune = a.getResources().getIdentifier("quantum_gm_ic_tune_vd_theme_24", "drawable", a.getPackageName());
            if (tune == 0) tune = a.getResources().getIdentifier("gs_discover_tune_vd_theme_24", "drawable", a.getPackageName());
            if (tune != 0) updateSettingsItemIcon(a, tune);
        } catch (Throwable t) { Logger.printException(() -> "Error configuring settings item icon", t); }
        a.runOnUiThread(() -> {
            applyWindowChrome(a.getWindow(), Theme.get(a));
            try {
                FrameLayout content = a.findViewById(android.R.id.content);
                if (content != null) for (String tag : new String[]{SETTINGS_PILL_TAG, SETTINGS_CARD_TAG, SETTINGS_TOP_CHIP_TAG}) {
                    View l = content.findViewWithTag(tag); if (l != null) content.removeView(l);
                }
                attachAboutEasterEgg(a, a.getWindow().getDecorView());
            } catch (Throwable ignored) {}
        });
    }

    private static void updateSettingsItemIcon(Activity a, int tuneResId) {
        try {
            for (Field f : a.getClassLoader().loadClass("bgaq").getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && "r".equals(f.getName())) {
                    f.setAccessible(true); Object item = f.get(null); if (item == null) continue;
                    for (Field inf : item.getClass().getDeclaredFields()) if (inf.getType().equals(Integer.class)) { inf.setAccessible(true); inf.set(item, tuneResId); return; }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void maybeSyncAvatar(Context ctx, String key) {
        if ("45781251".equals(key) || "45531621".equals(key) || "45531625".equals(key)) GooglePhotosAccountAvatar.syncOneGoogleFlags(ctx);
    }

    private static final int ITEM_TYPE_HEADER = 0, ITEM_TYPE_FLAG = 1;
    public static class DisplayItem {
        final int type; final String headerTitle, customKey; final CuratedFlag curatedFlag; Object value;
        DisplayItem(String h) { type = ITEM_TYPE_HEADER; headerTitle = h; curatedFlag = null; customKey = null; }
        DisplayItem(CuratedFlag cf, Object v) { type = ITEM_TYPE_FLAG; headerTitle = null; curatedFlag = cf; customKey = cf.key; value = v; }
        DisplayItem(String k, Object v) { type = ITEM_TYPE_FLAG; headerTitle = null; curatedFlag = null; customKey = k; value = v; }
        boolean isHeader() { return type == ITEM_TYPE_HEADER; }
        String getKey() { return customKey; }
        String getTitle() { return curatedFlag != null ? curatedFlag.title : customKey; }
        String getDescription() { return curatedFlag != null ? curatedFlag.description : null; }
        String getTrigger() { return curatedFlag != null ? curatedFlag.triggerTarget : null; }
    }
    public static class DisplayRow {
        final int type; final DisplayItem item1, item2;
        DisplayRow(DisplayItem i1, DisplayItem i2) { item1 = i1; item2 = i2; type = (i1 != null && i1.isHeader()) ? ITEM_TYPE_HEADER : ITEM_TYPE_FLAG; }
        boolean isHeader() { return type == ITEM_TYPE_HEADER; }
    }
    public interface TabUpdateListener { void onTabsUpdated(int curatedCount, int customCount, int selectedTab); }
    private static class FlagCardVH { LinearLayout root; TextView tvTitle, tvTriggerBadge, tvDesc, tvKey, valChip; Switch swToggle; ImageView btnDelete; }
    private static class DualFlagVH { FlagCardVH card1, card2; }
    private static class HeaderVH { LinearLayout root; TextView tvTitle, tvBadge, btnToggleAll, tvTrigger; ImageView ivChevron; }

    public static class FlagAdapter extends BaseAdapter {
        public static final int TAB_CURATED = 0, TAB_CUSTOM = 1;
        private final Activity activity; private final SharedPreferences prefs; private final float d; private final Theme theme;
        private final List<DisplayItem> allItems = new ArrayList<>(), curatedItems = new ArrayList<>(), customItems = new ArrayList<>();
        private final List<DisplayRow> displayedRows = new ArrayList<>();
        private final Set<String> customKeysSet = new HashSet<>(), expandedCats = new HashSet<>(), searchCollapsedCats = new HashSet<>();
        private final TextView tvSub; private final LinearLayout emptyContainer;
        private int selectedTab = TAB_CURATED, totalFlagsCount, curatedTotalCount;
        private String currentFilterQuery = ""; private TabUpdateListener tabListener;

        public FlagAdapter(Activity a, SharedPreferences sp, TextView sub, LinearLayout empty) {
            activity = a; prefs = sp; d = a.getResources().getDisplayMetrics().density; theme = Theme.get(a); tvSub = sub; emptyContainer = empty;
        }
        public void setTabUpdateListener(TabUpdateListener l) { tabListener = l; }
        public int getSelectedTab() { return selectedTab; }
        public String getCurrentFilterQuery() { return currentFilterQuery != null ? currentFilterQuery : ""; }
        public void setSelectedTab(int tab) {
            selectedTab = tab; updateActiveList(); filter(currentFilterQuery);
            if (tabListener != null) tabListener.onTabsUpdated(curatedTotalCount, customKeysSet.size(), selectedTab);
        }
        public void expandAll() { setAllCatsExpanded(true); }
        public void collapseAll() { setAllCatsExpanded(false); }
        private void setAllCatsExpanded(boolean exp) {
            Set<String> t = !currentFilterQuery.isEmpty() ? searchCollapsedCats : expandedCats; t.clear();
            if (exp == currentFilterQuery.isEmpty()) for (DisplayItem it : allItems) if (it.isHeader()) t.add(it.headerTitle);
            filter(currentFilterQuery);
        }
        private static boolean matchesText(String k, String t, String d, String tr, Object v, String q) {
            if (q == null || q.isEmpty()) return true;
            return (k + " " + t + " " + (d != null ? d : "") + " " + (tr != null ? tr : "") + " " + v).toLowerCase().contains(q);
        }
        private static boolean matchesQuery(DisplayItem it, String q) { return matchesText(it.getKey(), it.getTitle(), it.getDescription(), it.getTrigger(), it.value, q); }
        public List<DisplayItem> getActiveFilteredFlags() {
            List<DisplayItem> list = new ArrayList<>();
            for (DisplayItem it : allItems) if (!it.isHeader() && matchesQuery(it, currentFilterQuery)) list.add(it);
            return list;
        }
        @Override public int getCount() { return displayedRows.size(); }
        @Override public DisplayRow getItem(int p) { return displayedRows.get(p); }
        @Override public long getItemId(int p) { return p; }
        @Override public int getViewTypeCount() { return 2; }
        @Override public int getItemViewType(int p) { return displayedRows.get(p).type; }
        @Override public boolean isEnabled(int p) { return !displayedRows.get(p).isHeader(); }

        private static boolean isFlagEnabled(SharedPreferences sp, CuratedFlag cf) {
            if (!sp.contains(cf.key)) return false;
            try { return cf.type == PhotoFlagsRegistry.FlagType.BOOLEAN ? sp.getBoolean(cf.key, false) : (cf.type != PhotoFlagsRegistry.FlagType.LONG || sp.getLong(cf.key, 0L) > 0); }
            catch (Exception e) { return false; }
        }
        private Object sanitizeValue(String key, Object raw) {
            if (!(raw instanceof String)) return raw;
            String s = stripCommentAndQuotes((String) raw);
            if (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("false")) { boolean b = s.equalsIgnoreCase("true"); prefs.edit().remove(key).putBoolean(key, b).apply(); return b; }
            if (s.matches("^-?\\d+$")) try { long lv = Long.parseLong(s); prefs.edit().remove(key).putLong(key, lv).apply(); return lv; } catch (Exception ignored) {}
            return s;
        }
        public void reloadData() {
            curatedItems.clear(); customItems.clear(); customKeysSet.clear(); curatedTotalCount = 0;
            Map<String, ?> all = prefs.getAll();
            if (prefs.getBoolean("_presets_loaded", true)) for (String cat : PhotoFlagsRegistry.getCategories()) {
                List<CuratedFlag> flags = PhotoFlagsRegistry.getFlagsForCategory(cat); if (flags.isEmpty()) continue;
                curatedItems.add(new DisplayItem(cat));
                for (CuratedFlag f : flags) { curatedTotalCount++; Object raw = all.get(f.key); curatedItems.add(new DisplayItem(f, raw != null ? sanitizeValue(f.key, raw) : (f.defaultValue != null ? f.defaultValue : Boolean.FALSE))); }
            }
            for (String k : prefs.getStringSet(CUSTOM_FLAGS_KEY, Collections.emptySet())) if (!k.startsWith("_") && !PhotoFlagsRegistry.FLAG_MAP.containsKey(k)) customKeysSet.add(k);
            if (!customKeysSet.isEmpty()) {
                List<String> keys = new ArrayList<>(customKeysSet); Collections.sort(keys);
                customItems.add(new DisplayItem("Custom Flags (" + keys.size() + ")"));
                for (String k : keys) customItems.add(new DisplayItem(k, sanitizeValue(k, all.get(k))));
            } else selectedTab = TAB_CURATED;
            updateActiveList();
            if (tabListener != null) tabListener.onTabsUpdated(curatedTotalCount, customKeysSet.size(), selectedTab);
            filter(currentFilterQuery);
        }
        private void updateActiveList() {
            allItems.clear(); boolean useCur = selectedTab == TAB_CURATED || customKeysSet.isEmpty();
            allItems.addAll(useCur ? curatedItems : customItems); totalFlagsCount = useCur ? curatedTotalCount : customKeysSet.size();
        }
        private void updateSubtitleText(int matched) {
            if (totalFlagsCount == 0) {
                emptyContainer.setVisibility(View.VISIBLE);
                renderEmptySlate(activity, emptyContainer, d, theme, () -> {
                    PhotoFlagsRegistry.applyCuratedDefaults(prefs); prefs.edit().putBoolean("_presets_loaded", true).apply();
                    GooglePhotosAccountAvatar.syncOneGoogleFlags(activity); reloadData();
                    toast(activity, "Loaded " + PhotoFlagsRegistry.CURATED_FLAGS.size() + " Morphe presets!", false);
                });
                tvSub.setText("0 Flags Configured");
            } else if (!currentFilterQuery.isEmpty() && matched == 0) {
                emptyContainer.setVisibility(View.VISIBLE); renderEmptyMessage(emptyContainer, "No flags matched \"" + currentFilterQuery + "\"", d, theme);
                tvSub.setText("0 Flags Matched (" + totalFlagsCount + " Total)");
            } else {
                emptyContainer.setVisibility(View.GONE);
                tvSub.setText(selectedTab == TAB_CUSTOM ? customKeysSet.size() + " Custom Flags" : (currentFilterQuery.isEmpty() ? totalFlagsCount + " Flags Configured" : matched + " Found (" + totalFlagsCount + " Total)"));
            }
        }
        private int countMatches(String q) { if (q == null || q.isEmpty()) return totalFlagsCount; int n = 0; for (DisplayItem it : allItems) if (!it.isHeader() && matchesQuery(it, q)) n++; return n; }
        public void filter(String q) {
            String nq = q == null ? "" : q.toLowerCase().trim();
            if (!nq.equals(currentFilterQuery)) searchCollapsedCats.clear();
            currentFilterQuery = nq; displayedRows.clear();
            DisplayItem curH = null; List<DisplayItem> sec = new ArrayList<>(); int matched = 0;
            for (DisplayItem it : allItems) {
                if (it.isHeader()) { if (curH != null && (nq.isEmpty() || !sec.isEmpty())) { appendSection(curH, sec); matched += sec.size(); } curH = it; sec.clear(); }
                else if (matchesQuery(it, nq)) sec.add(it);
            }
            if (curH != null && (nq.isEmpty() || !sec.isEmpty())) { appendSection(curH, sec); matched += sec.size(); }
            notifyDataSetChanged(); updateSubtitleText(matched);
        }
        private void appendSection(DisplayItem h, List<DisplayItem> sec) {
            displayedRows.add(new DisplayRow(h, null));
            boolean exp = (h.headerTitle != null && h.headerTitle.startsWith("Custom Flags")) || (currentFilterQuery.isEmpty() ? expandedCats.contains(h.headerTitle) : !searchCollapsedCats.contains(h.headerTitle));
            if (!exp) return;
            if (isLargeScreen(activity)) for (int i = 0; i < sec.size(); i += 2) displayedRows.add(new DisplayRow(sec.get(i), i + 1 < sec.size() ? sec.get(i + 1) : null));
            else for (DisplayItem it : sec) displayedRows.add(new DisplayRow(it, null));
        }

        @Override public View getView(int pos, View cv, ViewGroup parent) {
            DisplayRow r = getItem(pos);
            if (r.isHeader()) return bindHeaderView(r.item1, cv);
            if (!isLargeScreen(activity)) {
                FlagCardVH vh = (cv != null && cv.getTag() instanceof FlagCardVH) ? (FlagCardVH) cv.getTag() : createCardVH();
                bindFlagCard(vh, r.item1); return vh.root;
            }
            DualFlagVH dvh;
            if (cv == null || !(cv.getTag() instanceof DualFlagVH)) {
                dvh = new DualFlagVH(); LinearLayout rl = row(activity);
                rl.setLayoutParams(new AbsListView.LayoutParams(MATCH, WRAP));
                dvh.card1 = createCardVH(); dvh.card2 = createCardVH();
                rl.addView(dvh.card1.root, margins(lp(0, WRAP, 1f), 0, 0, dp(d, 4), 0));
                rl.addView(dvh.card2.root, margins(lp(0, WRAP, 1f), dp(d, 4), 0, 0, 0));
                rl.setTag(dvh); cv = rl;
            } else dvh = (DualFlagVH) cv.getTag();
            bindFlagCard(dvh.card1, r.item1); dvh.card1.root.setVisibility(View.VISIBLE);
            dvh.card2.root.setVisibility(r.item2 != null ? View.VISIBLE : View.INVISIBLE);
            if (r.item2 != null) bindFlagCard(dvh.card2, r.item2);
            return cv;
        }

        private View bindHeaderView(DisplayItem item, View cv) {
            HeaderVH h;
            if (cv != null && cv.getTag() instanceof HeaderVH) h = (HeaderVH) cv.getTag();
            else {
                h = new HeaderVH(); LinearLayout card = pad(col(activity), dp(d, 14), dp(d, 10)), top = row(activity);
                h.tvTitle = tv(activity, "", 13.5f, theme.textPrimary, true);
                h.tvBadge = pad(tv(activity, "", 11f, theme.textSecondary, true), dp(d, 7), dp(d, 2));
                h.btnToggleAll = pad(tv(activity, "", 11.5f, theme.textPrimary, true), dp(d, 10), dp(d, 4)); h.btnToggleAll.setClickable(true);
                h.ivChevron = new ImageView(activity);
                top.addView(h.tvTitle, lp(0, WRAP, 1f));
                top.addView(h.tvBadge, margins(lp(WRAP, WRAP), 0, 0, dp(d, 8), 0));
                top.addView(h.btnToggleAll, margins(lp(WRAP, WRAP), 0, 0, dp(d, 6), 0));
                top.addView(h.ivChevron, lp(dp(d, 20), dp(d, 20)));
                h.tvTrigger = pad(tv(activity, "", 11.5f, theme.textSecondary, false), 0, dp(d, 4), 0, 0);
                card.addView(top); card.addView(h.tvTrigger); h.root = card; card.setTag(h);
            }
            h.root.setBackground(cardBg(false, d, theme)); h.tvTitle.setTextColor(theme.textPrimary); h.tvTrigger.setTextColor(theme.textSecondary);
            if (item.headerTitle != null && item.headerTitle.startsWith("Custom Flags")) {
                h.tvTitle.setText("Custom Flags (" + customKeysSet.size() + ")");
                h.tvBadge.setVisibility(View.GONE); h.ivChevron.setVisibility(View.GONE); h.tvTrigger.setVisibility(View.GONE);
                h.btnToggleAll.setVisibility(View.VISIBLE); h.btnToggleAll.setText("Clear All");
                h.btnToggleAll.setTextColor(dangerFg(theme)); h.btnToggleAll.setBackground(roundedDrawable(dangerBg(theme), 10 * d));
                h.btnToggleAll.setOnClickListener(v -> createM3MessageDialog(activity, "Clear All Custom Flags?",
                        "Are you sure you want to remove all " + customKeysSet.size() + " custom flags?\n\nCurated Morphe flags will remain intact.",
                        "Clear all", () -> {
                            PhenotypeSeedData.restoreOfficialFlags(activity, prefs, customKeysSet);
                            prefs.edit().remove(CUSTOM_FLAGS_KEY).apply();
                            selectedTab = TAB_CURATED; reloadData(); toast(activity, "Reverted custom flags to official baseline", false);
                        }, true).show());
                h.root.setOnClickListener(null); h.root.setClickable(false);
                return h.root;
            }
            String cat = item.headerTitle;
            h.tvTitle.setText(cleanCategoryTitle(cat)); h.tvBadge.setVisibility(View.VISIBLE); h.ivChevron.setVisibility(View.VISIBLE);
            boolean exp = currentFilterQuery.isEmpty() ? expandedCats.contains(cat) : !searchCollapsedCats.contains(cat);
            h.ivChevron.setImageDrawable(new MaterialVectorDrawable(exp ? MaterialVectorDrawable.TYPE_CHEVRON_UP : MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
            List<CuratedFlag> flags = new ArrayList<>(); int enabled = 0;
            for (CuratedFlag cf : PhotoFlagsRegistry.getFlagsForCategory(cat)) {
                if (matchesText(cf.key, cf.title, cf.description, cf.triggerTarget, "", currentFilterQuery)) { flags.add(cf); if (isFlagEnabled(prefs, cf)) enabled++; }
            }
            int total = flags.size();
            h.tvBadge.setText(enabled + "/" + total); h.tvBadge.setTextColor(enabled == 0 ? theme.textSecondary : theme.primary);
            h.tvBadge.setBackground(roundedDrawable(enabled == 0 ? theme.surfaceContainer : theme.primaryContainer, 10 * d));
            String desc = cleanCategorySubtitle(null, cat); h.tvTrigger.setVisibility(desc != null ? View.VISIBLE : View.GONE); if (desc != null) h.tvTrigger.setText(desc);
            View.OnClickListener toggle = v -> { Set<String> t = currentFilterQuery.isEmpty() ? expandedCats : searchCollapsedCats; if (!t.remove(cat)) t.add(cat); filter(currentFilterQuery); };
            for (View v : new View[]{h.root, h.tvTitle, h.tvBadge, h.ivChevron, h.tvTrigger}) v.setOnClickListener(toggle);
            h.root.setClickable(true);
            if (total > 0) {
                boolean allOn = enabled == total;
                h.btnToggleAll.setVisibility(View.VISIBLE); h.btnToggleAll.setText(allOn ? "Disable all" : "Enable all");
                h.btnToggleAll.setTextColor(allOn ? theme.disableAllText : theme.enableAllText);
                h.btnToggleAll.setBackground(roundedDrawable(allOn ? theme.disableAllBg : theme.enableAllBg, 10 * d));
                h.btnToggleAll.setOnClickListener(v -> {
                    boolean next = !allOn; SharedPreferences.Editor ed = prefs.edit();
                    for (CuratedFlag cf : flags) applyCuratedValue(ed, cf, next);
                    ed.apply(); GooglePhotosAccountAvatar.syncOneGoogleFlags(activity); reloadData();
                    toast(activity, (next ? "Enabled " : "Disabled ") + total + " flags in " + cat, false);
                });
            } else h.btnToggleAll.setVisibility(View.GONE);
            return h.root;
        }

        private FlagCardVH createCardVH() {
            FlagCardVH vh = new FlagCardVH();
            vh.root = pad(row(activity), dp(d, 14), dp(d, 10)); vh.root.setLayoutParams(lp(MATCH, WRAP));
            LinearLayout c = col(activity);
            vh.tvTitle = tv(activity, "", 14f, theme.textPrimary, true);
            vh.tvTriggerBadge = pad(tv(activity, "", 10f, theme.primary, true), dp(d, 6), dp(d, 2));
            vh.tvDesc = pad(tv(activity, "", 12f, theme.textSecondary, false), 0, dp(d, 2));
            vh.tvKey = tv(activity, "", 10f, theme.textTertiary, false);
            c.addView(vh.tvTitle); c.addView(vh.tvTriggerBadge, margins(lp(WRAP, WRAP), 0, dp(d, 2), 0, dp(d, 2)));
            c.addView(vh.tvDesc); c.addView(vh.tvKey); vh.root.addView(c, lp(0, WRAP, 1f));
            vh.root.addView(vh.swToggle = new Switch(activity));
            vh.root.addView(vh.valChip = pad(tv(activity, "", 13f, theme.primary, true), dp(d, 10), dp(d, 6)));
            int ds = dp(d, 34), dp5 = dp(d, 5);
            vh.btnDelete = pad(new ImageView(activity), dp5, dp5); vh.btnDelete.setClickable(true); vh.btnDelete.setFocusable(true); vh.btnDelete.setVisibility(View.GONE);
            vh.root.addView(vh.btnDelete, margins(lp(ds, ds), dp(d, 6), 0, 0, 0)); vh.root.setTag(vh);
            return vh;
        }

        private void bindFlagCard(FlagCardVH vh, DisplayItem item) {
            if (item == null) return;
            vh.tvTitle.setTextColor(theme.textPrimary); vh.tvDesc.setTextColor(theme.textSecondary); vh.tvKey.setTextColor(theme.textTertiary);
            vh.tvTriggerBadge.setTextColor(theme.primary); vh.tvTriggerBadge.setBackground(roundedDrawable(theme.isDark ? 0xFF173832 : 0xFFE6F4F1, 6 * d));
            vh.valChip.setTextColor(theme.primary); vh.valChip.setBackground(roundedDrawable(theme.primaryContainer, 8 * d));
            if (Build.VERSION.SDK_INT >= 23) {
                int[][] states = {{android.R.attr.state_checked}, {-android.R.attr.state_checked}};
                vh.swToggle.setThumbTintList(new ColorStateList(states, new int[]{theme.primary, theme.textSecondary}));
                vh.swToggle.setTrackTintList(new ColorStateList(states, new int[]{theme.primaryContainer, theme.isDark ? 0xFF353A38 : theme.outline}));
            }
            String trig = item.getTrigger(); vh.tvTriggerBadge.setVisibility(trig != null && !trig.isEmpty() ? View.VISIBLE : View.GONE);
            if (trig != null && !trig.isEmpty()) vh.tvTriggerBadge.setText(cleanCategorySubtitle(trig, null));
            if (item.curatedFlag != null) {
                vh.tvTitle.setText(item.curatedFlag.title); vh.tvDesc.setVisibility(View.VISIBLE); vh.tvDesc.setText(item.curatedFlag.description);
                vh.tvKey.setText("ID: " + item.curatedFlag.key + " • " + item.curatedFlag.type + ": " + item.value); vh.btnDelete.setVisibility(View.GONE);
            } else {
                vh.tvTitle.setText(item.customKey); vh.tvDesc.setVisibility(View.GONE); vh.tvKey.setText(typeLabel(item.value, false) + " • Value: " + item.value);
                vh.btnDelete.setVisibility(View.VISIBLE); vh.btnDelete.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_DELETE, dangerFg(theme)));
                vh.btnDelete.setOnClickListener(v -> createM3MessageDialog(activity, "Delete Custom Flag?",
                        "Are you sure you want to delete custom override \"" + item.getKey() + "\"?\n\nIt will revert to the official baseline value.",
                        "Delete", () -> {
                            PhenotypeSeedData.restoreOfficialFlags(activity, prefs, Collections.singleton(item.getKey()));
                            Set<String> set = new HashSet<>(prefs.getStringSet(CUSTOM_FLAGS_KEY, Collections.emptySet()));
                            set.remove(item.getKey()); prefs.edit().putStringSet(CUSTOM_FLAGS_KEY, set).apply();
                            reloadData(); toast(activity, "Reverted to official baseline: " + item.getKey(), false);
                        }, true).show());
            }
            if (item.value instanceof Boolean) {
                vh.valChip.setVisibility(View.GONE); vh.swToggle.setVisibility(View.VISIBLE);
                boolean chk = Boolean.TRUE.equals(item.value); vh.root.setBackground(cardBg(chk, d, theme));
                vh.swToggle.setOnClickListener(null); vh.swToggle.setChecked(chk);
                View.OnClickListener act = v -> {
                    boolean next = !Boolean.TRUE.equals(item.value); item.value = next; vh.swToggle.setChecked(next); vh.root.setBackground(cardBg(next, d, theme));
                    prefs.edit().putBoolean(item.getKey(), next).apply(); maybeSyncAvatar(activity, item.getKey());
                    updateSubtitleText(countMatches(currentFilterQuery)); notifyDataSetChanged(); toast(activity, "Updated: " + item.getTitle(), false);
                };
                vh.swToggle.setOnClickListener(act); vh.root.setClickable(true); vh.root.setOnClickListener(act);
            } else {
                vh.swToggle.setVisibility(View.GONE); vh.valChip.setVisibility(View.VISIBLE); vh.root.setBackground(cardBg(false, d, theme));
                vh.valChip.setText("[" + typeLabel(item.value, false) + "] " + item.value); vh.root.setClickable(true);
                vh.root.setOnClickListener(v -> showEditValueDialog(activity, prefs, item.getKey(), item.getTitle(), item.value, () -> {
                    Object nv = prefs.getAll().get(item.getKey()); if (nv != null) { item.value = nv; notifyDataSetChanged(); }
                }));
            }
        }
    }

    private static void applyCuratedValue(SharedPreferences.Editor ed, CuratedFlag cf, boolean en) {
        if (cf.type == PhotoFlagsRegistry.FlagType.BOOLEAN) ed.putBoolean(cf.key, en);
        else if (cf.type == PhotoFlagsRegistry.FlagType.LONG) ed.putLong(cf.key, en ? ((Number) cf.defaultValue).longValue() : 0L);
    }
    private static String typeLabel(Object val, boolean v) {
        if (val instanceof Boolean) return "Boolean";
        if (val instanceof Float || val instanceof Double) return v ? "Float (Decimal)" : "Float";
        return val instanceof Number ? (v ? "Long (Integer)" : "Long") : "String";
    }

    public static void showFlagManagerDialog(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        float d = a.getResources().getDisplayMetrics().density; Theme theme = Theme.get(a); SharedPreferences prefs = getPrefs(a);
        boolean isLarge = isLargeScreen(a);
        Dialog dlg = isLarge ? new Dialog(a) : new Dialog(a, android.R.style.Theme_DeviceDefault_NoActionBar);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int fallStatus = resolveFallbackStatusBarHeight(a, d); Window win = dlg.getWindow();
        if (win != null && !isLarge) { applyWindowChrome(win, theme); win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND); }
        LinearLayout root = col(a); root.setLayoutParams(lp(MATCH, MATCH)); root.setTag("no_avatar");
        if (isLarge) { root.setBackground(outlinedDrawable(theme.surface, theme.cardBorder, Math.max(1, dp(d, 1)), 28 * d)); clipToRoundedRect(root, 28 * d); }
        else root.setBackgroundColor(theme.surface);

        int tbPad = dp(d, 16);
        LinearLayout topBar = pad(row(a), tbPad, isLarge ? dp(d, 12) : (fallStatus + dp(d, 8)), tbPad, dp(d, 8));
        if (!isLarge) {
            Drawable back = getStockDrawable(a, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
            if (back == null) back = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
            View btnBack = createHeaderIconButton(a, back, d, theme, "Navigate back", dlg::dismiss);
            ((LinearLayout.LayoutParams) btnBack.getLayoutParams()).setMargins(dp(d, -8), 0, dp(d, 4), 0);
            topBar.addView(btnBack);
        } else topBar.addView(iconWell(a, d, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_TUNE, theme.primary), theme.surfaceContainer, 10f, 34, 20), margins(lp(dp(d, 34), dp(d, 34)), 0, 0, dp(d, 10), 0));

        LinearLayout titleCol = col(a); TextView tvTitle = tv(a, "Photos Flags", 17.5f, theme.textPrimary, true), tvSub = tv(a, "Loading flags...", 11.5f, theme.textSecondary, false);
        View.OnLongClickListener egg = v -> { PhotosModelSeeder.showModelManagerDialog(a); return true; };
        tvTitle.setOnLongClickListener(egg); titleCol.setOnLongClickListener(egg);
        titleCol.addView(tvTitle); titleCol.addView(tvSub); topBar.addView(titleCol, lp(0, WRAP, 1f));

        final FlagAdapter[] adRef = new FlagAdapter[1]; final Runnable[] toggleSearch = new Runnable[1];
        topBar.addView(createHeaderIconButton(a, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_SEARCH, theme.textSecondary), d, theme, "Search", () -> { if (toggleSearch[0] != null) toggleSearch[0].run(); }));
        topBar.addView(createHeaderIconButton(a, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ADD, theme.textSecondary), d, theme, "Add flag", () -> showAddCustomFlagDialog(a, prefs, () -> { if (adRef[0] != null) adRef[0].reloadData(); })));
        topBar.addView(createHeaderIconButton(a, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_MORE, theme.textSecondary), d, theme, "Options", () -> showOptionsMenu(a, prefs, () -> { if (adRef[0] != null) adRef[0].reloadData(); })));
        if (isLarge) topBar.addView(createHeaderIconButton(a, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary), d, theme, "Close", dlg::dismiss));
        root.addView(topBar);

        LinearLayout searchBox = pad(row(a), tbPad, dp(d, 6), tbPad, dp(d, 10)), inputWrap = row(a);
        searchBox.setVisibility(View.GONE); inputWrap.setBackground(roundedDrawable(theme.searchInputBg, 14 * d)); inputWrap.setLayoutParams(lp(MATCH, dp(d, 44)));
        ImageView ivS = new ImageView(a); ivS.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_SEARCH, theme.textSecondary));
        inputWrap.addView(ivS, margins(lp(dp(d, 18), dp(d, 18)), dp(d, 12), 0, dp(d, 4), 0));
        EditText etSearch = new EditText(a); etSearch.setHint("Search flags, keys or values..."); etSearch.setTextSize(13.5f); etSearch.setTextColor(theme.textPrimary); etSearch.setHintTextColor(theme.textSecondary);
        etSearch.setBackground(null); singleLine(etSearch); etSearch.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_FILTER);
        etSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI); pad(etSearch, dp(d, 8), 0, dp(d, 6), 0);
        inputWrap.addView(etSearch, lp(0, MATCH, 1f));
        ImageView btnClear = pad(new ImageView(a), dp(d, 10), 0); btnClear.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary));
        btnClear.setScaleType(ImageView.ScaleType.CENTER_INSIDE); btnClear.setVisibility(View.GONE);
        inputWrap.addView(btnClear); searchBox.addView(inputWrap); root.addView(searchBox);

        LinearLayout tabBar = pad(row(a), tbPad, dp(d, 2), tbPad, dp(d, 6)); tabBar.setVisibility(View.GONE);
        TextView tabCur = makeTabPill(a, d, "Morphe Flags"), tabCust = makeTabPill(a, d, "Custom Flags");
        tabBar.addView(tabCur, margins(lp(0, WRAP, 1f), 0, 0, dp(d, 4), 0)); tabBar.addView(tabCust, margins(lp(0, WRAP, 1f), dp(d, 4), 0, 0, 0)); root.addView(tabBar);

        int gap = dp(d, 4);
        LinearLayout globalBar = pad(row(a), dp(d, 12), dp(d, 3), dp(d, 12), dp(d, 8));
        LinearLayout bEnable = quickPill(a, MaterialVectorDrawable.TYPE_CHECK, "Enable all", d, theme);
        LinearLayout bDisable = quickPill(a, MaterialVectorDrawable.TYPE_CLOSE, "Disable all", d, theme);
        LinearLayout bExpand = quickPill(a, MaterialVectorDrawable.TYPE_EXPAND, "Expand all", d, theme);
        LinearLayout bCollapse = quickPill(a, MaterialVectorDrawable.TYPE_COLLAPSE, "Collapse all", d, theme);
        LinearLayout.LayoutParams disableLp = margins(lp(0, WRAP, 1f), 0, 0, gap, 0);
        globalBar.addView(bEnable, margins(lp(0, WRAP, 1f), 0, 0, gap, 0)); globalBar.addView(bDisable, disableLp);
        globalBar.addView(bExpand, margins(lp(0, WRAP, 1f), 0, 0, gap, 0)); globalBar.addView(bCollapse, lp(0, WRAP, 1f));
        root.addView(globalBar);

        FrameLayout listFrame = new FrameLayout(a); ListView listView = new ListView(a);
        listView.setLayoutParams(new FrameLayout.LayoutParams(MATCH, MATCH)); listView.setDivider(null); listView.setDividerHeight(dp(d, 6));
        pad(listView, tbPad, dp(d, 8), tbPad, dp(d, 16)); listView.setClipToPadding(false); listView.setFastScrollEnabled(false); listView.setVerticalScrollBarEnabled(false);
        LinearLayout emptyContainer = col(a); emptyContainer.setGravity(Gravity.CENTER); emptyContainer.setVisibility(View.GONE);
        listFrame.addView(listView); listFrame.addView(emptyContainer, new FrameLayout.LayoutParams(MATCH, MATCH));
        root.addView(listFrame, lp(MATCH, 0, 1f));

        LinearLayout bottomDock = pad(col(a), tbPad, dp(d, 8), tbPad, dp(d, 14)); bottomDock.setGravity(Gravity.CENTER);
        TextView btnApply = pillButton(a, d, theme, "Apply and restart", theme.primary, theme.onPrimary, Color.TRANSPARENT, 24f, () -> { dlg.dismiss(); GooglePhotosAccountAvatar.syncOneGoogleFlags(a); Utils.restartApp(a); });
        btnApply.setTextSize(14.5f); bottomDock.addView(btnApply, lp(isLarge ? dp(d, 360) : MATCH, dp(d, 48))); root.addView(bottomDock);
        if (!isLarge) applyEdgeToEdgeInsets(root, topBar, null, bottomDock, tbPad, dp(d, 8), dp(d, 14), fallStatus);

        FlagAdapter adapter = new FlagAdapter(a, prefs, tvSub, emptyContainer); adRef[0] = adapter; listView.setAdapter(adapter);
        clickable(bEnable, () -> applyBulkFlagState(a, prefs, adapter, true)); clickable(bDisable, () -> applyBulkFlagState(a, prefs, adapter, false));
        clickable(bExpand, () -> { adapter.expandAll(); toast(a, "Expanded all categories", false); });
        clickable(bCollapse, () -> { adapter.collapseAll(); toast(a, "Collapsed all categories", false); });
        clickable(tabCur, () -> adapter.setSelectedTab(FlagAdapter.TAB_CURATED)); clickable(tabCust, () -> adapter.setSelectedTab(FlagAdapter.TAB_CUSTOM));
        clickable(btnClear, () -> { etSearch.setText(""); adapter.filter(""); });

        adapter.setTabUpdateListener((curCnt, custCnt, selTab) -> {
            globalBar.setVisibility((selTab == FlagAdapter.TAB_CURATED ? curCnt : custCnt) > 0 ? View.VISIBLE : View.GONE);
            boolean custom = selTab == FlagAdapter.TAB_CUSTOM;
            bExpand.setVisibility(custom ? View.GONE : View.VISIBLE); bCollapse.setVisibility(custom ? View.GONE : View.VISIBLE);
            disableLp.rightMargin = custom ? 0 : gap; bDisable.setLayoutParams(disableLp);
            tabBar.setVisibility(custCnt == 0 ? View.GONE : View.VISIBLE);
            if (custCnt > 0) {
                tabCur.setText("Morphe Flags (" + curCnt + ")"); tabCust.setText("Custom Flags (" + custCnt + ")");
                TextView active = !custom ? tabCur : tabCust, idle = !custom ? tabCust : tabCur;
                active.setBackground(roundedDrawable(theme.primary, 14 * d)); active.setTextColor(theme.onPrimary);
                idle.setBackground(outlinedDrawable(theme.surfaceContainer, theme.outline, 1, 14 * d)); idle.setTextColor(theme.textSecondary);
            }
        });
        toggleSearch[0] = () -> {
            InputMethodManager imm = (InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (searchBox.getVisibility() == View.VISIBLE) { searchBox.setVisibility(View.GONE); etSearch.setText(""); if (imm != null) imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0); }
            else { searchBox.setVisibility(View.VISIBLE); etSearch.requestFocus(); if (imm != null) imm.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT); }
        };
        etSearch.setOnEditorActionListener((v, aid, ev) -> {
            if (aid == EditorInfo.IME_ACTION_SEARCH || aid == EditorInfo.IME_ACTION_DONE || (ev != null && ev.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                InputMethodManager imm = (InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
                etSearch.clearFocus(); return true;
            }
            return false;
        });
        Runnable[] searchRun = new Runnable[1];
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a1) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                btnClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                if (searchRun[0] != null) MAIN_HANDLER.removeCallbacks(searchRun[0]);
                String q = s.toString(); searchRun[0] = () -> adapter.filter(q); MAIN_HANDLER.postDelayed(searchRun[0], 200);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        dlg.setOnDismissListener(d1 -> {
            if (sCurrentOpenDialog == dlg) sCurrentOpenDialog = null;
            InputMethodManager imm = (InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && a.getCurrentFocus() != null) imm.hideSoftInputFromWindow(a.getCurrentFocus().getWindowToken(), 0);
        });
        adapter.reloadData(); dlg.setContentView(root); dlg.show();
        setCurrentOpenDialog(dlg); updateDockTabState(a, DOCK_TAB_FLAGS);
        if (isLarge) applyAdaptiveDialogBounds(dlg, a); else if (win != null) { win.setLayout(MATCH, MATCH); win.setGravity(Gravity.CENTER); }
    }

    private static TextView makeTabPill(Activity a, float d, String text) {
        TextView t = pad(tv(a, text, 13f, 0, true), dp(d, 8), dp(d, 7)); t.setGravity(Gravity.CENTER); t.setIncludeFontPadding(false); singleLine(t);
        if (Build.VERSION.SDK_INT >= 26) t.setAutoSizeTextTypeUniformWithConfiguration(9, 13, 1, TypedValue.COMPLEX_UNIT_SP);
        return t;
    }

    private static void applyBulkFlagState(Activity a, SharedPreferences prefs, FlagAdapter ad, boolean en) {
        List<DisplayItem> flags = ad.getActiveFilteredFlags(); String verb = en ? "Enable" : "Disable";
        if (flags.isEmpty()) { toast(a, "No matching flags to " + verb.toLowerCase(), false); return; }
        int cnt = flags.size(); boolean cust = ad.getSelectedTab() == FlagAdapter.TAB_CUSTOM; String q = ad.getCurrentFilterQuery();
        String msg = q.isEmpty() ? "Are you sure you want to " + verb.toLowerCase() + " all " + cnt + (cust ? " custom flags?" : " Morphe flags?")
                : "Are you sure you want to " + verb.toLowerCase() + " " + cnt + " flags matching \"" + q + "\"?";
        createM3MessageDialog(a, verb + " " + cnt + (cust ? " Custom Flags?" : " Flags?"), msg, verb + " (" + cnt + ")", () -> {
            SharedPreferences.Editor ed = prefs.edit();
            for (DisplayItem it : flags) {
                if (!cust && it.curatedFlag != null) applyCuratedValue(ed, it.curatedFlag, en);
                else if (cust) {
                    String k = it.getKey();
                    if (it.value instanceof Boolean) ed.putBoolean(k, en);
                    else if (it.value instanceof Long) { long lv = (Long) it.value; ed.putLong(k, en ? (lv == 0L ? 1L : lv) : 0L); }
                    else if (it.value instanceof Integer) { int iv = (Integer) it.value; ed.putInt(k, en ? (iv == 0 ? 1 : iv) : 0); }
                }
            }
            ed.apply(); GooglePhotosAccountAvatar.syncOneGoogleFlags(a); ad.reloadData();
            toast(a, (en ? "Enabled " : "Disabled ") + cnt + " flags! Tap 'Apply and restart' to apply.", false);
        }, false).show();
    }

    public static boolean isLargeScreen(Activity a) { return a != null && (a.getResources().getConfiguration().smallestScreenWidthDp >= 600 || Utils.isTablet()); }
    public static void applyAdaptiveDialogBounds(Dialog dlg, Activity a) {
        Window w = dlg != null && a != null ? dlg.getWindow() : null; if (w == null) return;
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        float d = a.getResources().getDisplayMetrics().density; int sw = a.getResources().getDisplayMetrics().widthPixels, sh = a.getResources().getDisplayMetrics().heightPixels;
        boolean land = a.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE, lg = isLargeScreen(a);
        int dw = lg ? (land ? Math.min((int) (sw * 0.92f), dp(d, 1050)) : Math.min((int) (sw * 0.90f), dp(d, 720))) : Math.min((int) (sw * 0.94f), dp(d, 520));
        int dh = lg ? (land ? Math.min((int) (sh * 0.92f), dp(d, 760)) : (int) (sh * 0.86f)) : (int) (sh * 0.88f);
        w.setLayout(dw, dh); w.setGravity(Gravity.CENTER);
    }

    private static void renderEmptySlate(Activity a, LinearLayout box, float d, Theme theme, Runnable onLoad) {
        box.removeAllViews(); LinearLayout c = pad(col(a), dp(d, 40), dp(d, 40)); c.setGravity(Gravity.CENTER);
        c.addView(iconWell(a, d, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_PRESETS, theme.primary), theme.surfaceContainer, 32f, 64, 32));
        TextView title = pad(tv(a, "No Flags Configured", 16f, theme.textPrimary, true), 0, dp(d, 14), 0, dp(d, 4)); title.setGravity(Gravity.CENTER); c.addView(title);
        TextView desc = tv(a, "Google Photos is running in stock mode.\nLoad Morphe presets or tap + to add a custom flag.", 13f, theme.textSecondary, false); desc.setGravity(Gravity.CENTER); c.addView(desc);
        if (onLoad != null) { TextView btn = pillButton(a, d, theme, "Load Recommended Presets", true, onLoad); pad(btn, dp(d, 20), dp(d, 10)); c.addView(btn, margins(lp(WRAP, WRAP), 0, dp(d, 16), 0, 0)); }
        box.addView(c);
    }

    private static void renderEmptyMessage(LinearLayout box, String msg, float d, Theme theme) {
        box.removeAllViews(); TextView v = pad(tv(box.getContext(), msg, 13f, theme.textSecondary, false), dp(d, 32), dp(d, 32)); v.setGravity(Gravity.CENTER); box.addView(v);
    }

    public static void showCuratedPresetsDialog(Activity a, Runnable onDone) {
        SharedPreferences prefs = getPrefs(a);
        createM3MessageDialog(a, "Load Recommended Presets",
                "This will activate all " + PhotoFlagsRegistry.CURATED_FLAGS.size() + " curated Morphe feature flags across AI tools, Create Tab, Stories, and Navigation.\n\nExisting values will be kept, and missing overrides will be enabled.",
                "Apply presets", () -> {
                    PhotoFlagsRegistry.applyCuratedDefaults(prefs); prefs.edit().putBoolean("_presets_loaded", true).apply();
                    GooglePhotosAccountAvatar.syncOneGoogleFlags(a); if (onDone != null) onDone.run();
                    toast(a, "Loaded " + PhotoFlagsRegistry.CURATED_FLAGS.size() + " Morphe presets! Restart to take effect.", true);
                }, false).show();
    }

    public static void resetAllFlags(Activity a, Runnable onDone) {
        SharedPreferences prefs = getPrefs(a); prefs.edit().clear().putBoolean("_presets_loaded", false).commit();
        PhenotypeSeedData.restoreOfficialFlags(a, prefs); GooglePhotosAccountAvatar.syncOneGoogleFlags(a);
        for (String sub : new String[]{"phenotype/shared", "phenotype"}) try {
            File[] fs = new File(a.getFilesDir(), sub).listFiles();
            if (fs != null) for (File f : fs) if (f.isFile() || "phenotype/shared".equals(sub)) f.delete();
        } catch (Throwable ignored) {}
        if (onDone != null) onDone.run();
    }

    private static void showOptionsMenu(Activity a, SharedPreferences prefs, Runnable onRefresh) {
        float d = a.getResources().getDisplayMetrics().density; Theme theme = Theme.get(a);
        LinearLayout list = pad(col(a), dp(d, 16), dp(d, 4), dp(d, 16), dp(d, 16));
        Dialog dlg = createM3Dialog(a, "Flag Options", null);
        Object[][] items = {
            {"quantum_gm_ic_file_download_vd_theme_24", MaterialVectorDrawable.TYPE_IMPORT, "Import from File", "Load flags from a .json or .txt backup via system file picker", (Runnable) () -> launchSafImport(a, prefs, onRefresh)},
            {"quantum_gm_ic_save_alt_vd_theme_24", MaterialVectorDrawable.TYPE_EXPORT, "Export to File", "Save configured flags to storage via system document creator", (Runnable) () -> launchSafExport(a, prefs)},
            {"photos_quantum_gm_ic_edit_vd_theme_18", MaterialVectorDrawable.TYPE_PASTE, "Bulk Paste Text", "Paste key=value lines, JSON, or XML directly", (Runnable) () -> showBulkPasteDialog(a, prefs, onRefresh)},
            {"quantum_gm_ic_content_copy_vd_theme_24", MaterialVectorDrawable.TYPE_CLIPBOARD, "Copy All to Clipboard", "Copy all configured flags to clipboard as JSON", (Runnable) () -> copyToClipboard(a, "Flags JSON", generateExportJson(prefs, true), "Copied flags to clipboard")},
            {"quantum_gm_ic_share_vd_theme_24", MaterialVectorDrawable.TYPE_EXPORT, "Share Flags Backup", "Share active flags JSON via messaging, cloud, or notes", (Runnable) () -> {
                try { a.startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, generateExportJson(prefs, true)).setType("text/plain"), "Share Flags Backup")); }
                catch (Exception e) { toast(a, "Share failed: " + e.getMessage(), false); }
            }}
        };
        for (Object[] it : items) {
            LinearLayout r = pad(row(a), dp(d, 14), dp(d, 10)); r.setBackground(cardBg(false, d, theme));
            Drawable dr = getStockDrawable(a, (String) it[0], theme.primary); if (dr == null) dr = new MaterialVectorDrawable((Integer) it[1], theme.primary);
            r.addView(iconWell(a, d, dr, theme.surfaceContainer, 12f, 36, 22));
            LinearLayout tc = pad(col(a), dp(d, 12), 0, 0, 0);
            tc.addView(tv(a, (String) it[2], 14.5f, theme.textPrimary, true)); tc.addView(tv(a, (String) it[3], 11.5f, theme.textSecondary, false));
            r.addView(tc, lp(0, WRAP, 1f));
            Runnable action = (Runnable) it[4]; clickable(r, () -> { dlg.dismiss(); action.run(); });
            list.addView(r, margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6)));
        }
        ScrollView sv = new ScrollView(a); sv.setVerticalScrollBarEnabled(false); sv.addView(list);
        ((LinearLayout) ((ViewGroup) dlg.findViewById(android.R.id.content)).getChildAt(0)).addView(sv, lp(MATCH, WRAP));
        dlg.show();
    }

    public static Dialog showLoadingDialog(Activity a, String title, String msg) {
        float d = a.getResources().getDisplayMetrics().density; Theme theme = Theme.get(a);
        Dialog dlg = new Dialog(a); dlg.requestWindowFeature(Window.FEATURE_NO_TITLE); dlg.setCancelable(false);
        LinearLayout root = pad(row(a), dp(d, 20), dp(d, 20)); root.setBackground(roundedDrawable(theme.surface, 28 * d)); clipToRoundedRect(root, 28 * d);
        root.addView(new ProgressBar(a), margins(lp(dp(d, 40), dp(d, 40)), 0, 0, dp(d, 16), 0));
        LinearLayout tc = col(a); tc.addView(tv(a, title, 16f, theme.textPrimary, true)); tc.addView(pad(tv(a, msg, 12f, theme.textSecondary, false), 0, dp(d, 2), 0, 0));
        root.addView(tc, lp(0, WRAP, 1f)); dlg.setContentView(root);
        Window w = dlg.getWindow();
        if (w != null) { w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT)); w.setLayout(Math.min((int) (a.getResources().getDisplayMetrics().widthPixels * 0.88f), dp(d, 420)), WRAP); w.setGravity(Gravity.CENTER); }
        dlg.show(); return dlg;
    }

    public static class SafHelperFragment extends android.app.Fragment {
        private static final int REQ_OPEN = 8011, REQ_CREATE = 8012;
        public interface FileCallback { void onFileSelected(Uri uri); }
        private FileCallback openCb, createCb;
        public void setOpenCallback(FileCallback cb) { openCb = cb; }
        public void setCreateCallback(FileCallback cb) { createCb = cb; }
        public void openDocument(String[] mimeTypes) {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
            if (mimeTypes != null && mimeTypes.length > 0) i.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
            startActivityForResult(i, REQ_OPEN);
        }
        public void createDocument(String name, String mime) {
            startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE, name), REQ_CREATE);
        }
        @Override public void onActivityResult(int req, int res, Intent data) {
            super.onActivityResult(req, res, data);
            if (res == Activity.RESULT_OK && data != null && data.getData() != null) {
                Uri u = data.getData();
                if (req == REQ_OPEN && openCb != null) openCb.onFileSelected(u);
                else if (req == REQ_CREATE && createCb != null) createCb.onFileSelected(u);
            }
            if (getFragmentManager() != null) getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        }
    }

    private static SafHelperFragment attachSaf(Activity a, String tag) {
        SafHelperFragment f = new SafHelperFragment();
        a.getFragmentManager().beginTransaction().add(f, tag).commitAllowingStateLoss(); a.getFragmentManager().executePendingTransactions();
        return f;
    }

    private static void launchSafImport(Activity a, SharedPreferences prefs, Runnable onRefresh) {
        try {
            SafHelperFragment f = attachSaf(a, "saf_import");
            f.setOpenCallback(uri -> {
                if (uri == null) return;
                Dialog loading = showLoadingDialog(a, "Importing Flags...", "Reading file and saving overrides...");
                IO_EXECUTOR.execute(() -> {
                    int n = 0;
                    try (InputStream is = a.getContentResolver().openInputStream(uri)) { if (is != null) n = importFlagsStream(a, prefs, new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))); }
                    catch (Throwable t) { Logger.printException(() -> "Error importing file from SAF", t); }
                    int fn = n; a.runOnUiThread(() -> { loading.dismiss(); toast(a, "✓ Imported " + fn + " flags from file!", false); if (onRefresh != null) onRefresh.run(); });
                });
            });
            f.openDocument(new String[]{"text/plain", "application/json", "text/xml", "*/*"});
        } catch (Throwable t) { toast(a, "Could not open file picker", false); }
    }

    private static void launchSafExport(Activity a, SharedPreferences prefs) {
        try {
            SafHelperFragment f = attachSaf(a, "saf_export");
            f.setCreateCallback(uri -> {
                if (uri == null) return;
                IO_EXECUTOR.execute(() -> {
                    boolean ok = false;
                    try (OutputStream os = a.getContentResolver().openOutputStream(uri)) { if (os != null) { os.write(generateExportJson(prefs, false).getBytes(StandardCharsets.UTF_8)); os.flush(); ok = true; } }
                    catch (Throwable t) { Logger.printException(() -> "Error exporting file to SAF", t); }
                    boolean finalOk = ok; a.runOnUiThread(() -> toast(a, finalOk ? "✓ Exported flags to file!" : "Failed to save file", false));
                });
            });
            f.createDocument("morphe_photos_flags.json", "application/json");
        } catch (Throwable t) { toast(a, "Could not open file saver", false); }
    }

    private static String generateExportJson(SharedPreferences prefs, boolean pretty) {
        JSONObject json = new JSONObject();
        try { for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) if (!e.getKey().startsWith("_")) json.put(e.getKey(), e.getValue()); return pretty ? json.toString(2) : json.toString(); }
        catch (Exception ignored) { return json.toString(); }
    }

    private static void showBulkPasteDialog(Activity a, SharedPreferences prefs, Runnable onRefresh) {
        float d = a.getResources().getDisplayMetrics().density; Theme theme = Theme.get(a);
        LinearLayout layout = pad(col(a), dp(d, 18), 0, dp(d, 18), dp(d, 8));
        layout.addView(pad(tv(a, "Paste Key=Value lines, JSON preset, or Phenotype XML:", 12f, theme.textSecondary, false), 0, 0, 0, dp(d, 6)));
        LinearLayout actionRow = pad(row(a), 0, 0, 0, dp(d, 8)), btnPaste = pad(row(a, Gravity.CENTER), dp(d, 12), dp(d, 7));
        btnPaste.setBackground(ripplePillDrawable(theme.primaryContainer, 0x22888888, Color.TRANSPARENT, 0, 14 * d));
        int icCol = theme.isDark ? theme.onPrimaryContainer : theme.primary;
        ImageView iv = new ImageView(a); iv.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_PASTE, icCol));
        btnPaste.addView(iv, margins(lp(dp(d, 14), dp(d, 14)), 0, 0, dp(d, 6), 0)); btnPaste.addView(tv(a, "Paste from clipboard", 12f, icCol, true));
        TextView tvCount = tv(a, "0 flags detected", 12f, theme.textSecondary, false); tvCount.setGravity(Gravity.END);
        actionRow.addView(btnPaste); actionRow.addView(tvCount, lp(0, WRAP, 1f)); layout.addView(actionRow);
        EditText et = makeStyledInput(a, d, theme, "Paste flags here...\ne.g.\n45705305=true\n45762698=2\n45531621=true", 13f, 12);
        et.setMinLines(6); et.setMaxLines(12); et.setGravity(Gravity.TOP); layout.addView(et);
        Runnable[] cntRun = new Runnable[1];
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a1) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                if (cntRun[0] != null) MAIN_HANDLER.removeCallbacks(cntRun[0]);
                String text = s.toString(); cntRun[0] = () -> IO_EXECUTOR.execute(() -> { int n = countFlagsInText(text); a.runOnUiThread(() -> tvCount.setText(n + " flags detected")); });
                MAIN_HANDLER.postDelayed(cntRun[0], 250);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        clickable(btnPaste, () -> { String c = readClipboardText(a); if (c != null) { et.setText(c); toast(a, "Pasted from clipboard", false); } else toast(a, "Clipboard is empty", false); });
        createM3ActionDialog(a, "Bulk Paste Flags", layout, "Import all", () -> {
            String t = et.getText().toString().trim(); if (t.isEmpty()) return;
            Dialog loading = showLoadingDialog(a, "Importing Flags...", "Parsing flags and saving overrides...");
            IO_EXECUTOR.execute(() -> { int n = importFlagsStream(a, prefs, new BufferedReader(new StringReader(t))); a.runOnUiThread(() -> { loading.dismiss(); toast(a, "✓ Imported " + n + " flags!", false); if (onRefresh != null) onRefresh.run(); }); });
        }).show();
    }

    private static boolean isCommentLine(String l) { return l.isEmpty() || l.startsWith("#") || l.startsWith("//") || l.startsWith(";") || l.startsWith("<!--"); }
    private static int countFlagsInText(String content) {
        if (content == null || content.isEmpty()) return 0;
        if (content.trim().startsWith("{")) try { JSONObject j = new JSONObject(content); int c = 0; for (Iterator<String> it = j.keys(); it.hasNext(); ) if (!it.next().startsWith("_")) c++; return c; } catch (Exception ignored) {}
        int c = 0;
        for (String raw : content.split("\\n")) {
            String l = raw.trim(); if (isCommentLine(l)) continue; int eq = l.indexOf('=');
            if ((eq > 0 && !l.substring(0, eq).trim().startsWith("#")) || l.contains("<flag") || l.contains("<boolean") || l.contains("<long") || l.contains("<string")) c++;
        }
        return c;
    }

    private static int importFlagsStream(Activity a, SharedPreferences prefs, BufferedReader reader) {
        int count = 0; SharedPreferences.Editor ed = prefs.edit();
        Set<String> customKeys = new HashSet<>(prefs.getStringSet(CUSTOM_FLAGS_KEY, Collections.emptySet()));
        try {
            StringBuilder full = new StringBuilder(); String first = "", line; List<String> lines = new ArrayList<>();
            while ((line = reader.readLine()) != null) { lines.add(line); full.append(line).append('\n'); if (first.isEmpty() && !isCommentLine(line.trim())) first = line.trim(); }
            if (first.startsWith("{")) {
                JSONObject json = new JSONObject(full.toString());
                for (Iterator<String> keys = json.keys(); keys.hasNext(); ) {
                    String k = keys.next(); if (k.startsWith("_")) continue; ed.remove(k);
                    Object v = json.get(k);
                    if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
                    else if (v instanceof Float || v instanceof Double) ed.putFloat(k, ((Number) v).floatValue());
                    else if (v instanceof Number) ed.putLong(k, ((Number) v).longValue());
                    else ed.putString(k, String.valueOf(v));
                    if (!PhotoFlagsRegistry.FLAG_MAP.containsKey(k)) customKeys.add(k); count++;
                }
            } else if (first.contains("<flag") || first.startsWith("<?xml") || first.startsWith("<map") || first.startsWith("<package")) {
                Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(full.toString())));
                for (String tag : new String[]{"flag", "boolean", "long", "string"}) {
                    NodeList nodes = doc.getElementsByTagName(tag);
                    for (int i = 0; i < nodes.getLength(); i++) {
                        Element el = (Element) nodes.item(i); String k = el.getAttribute("name"); if (k.isEmpty() || k.startsWith("_")) continue;
                        ed.remove(k); writeTypedFlag(ed, k, "flag".equals(tag) ? el.getAttribute("type") : tag, "string".equals(tag) ? el.getTextContent() : el.getAttribute("value"));
                        if (!PhotoFlagsRegistry.FLAG_MAP.containsKey(k)) customKeys.add(k); count++;
                    }
                }
            } else for (String l : lines) if (parseKvLine(l, ed, customKeys)) count++;
            ed.putStringSet(CUSTOM_FLAGS_KEY, customKeys).apply(); GooglePhotosAccountAvatar.syncOneGoogleFlags(a);
        } catch (Exception e) { Logger.printException(() -> "Streaming import failed", e); }
        return count;
    }

    private static String stripCommentAndQuotes(String s) {
        if (s == null) return ""; s = s.trim();
        for (String c : new String[]{"#", "//", ";"}) { int i = s.indexOf(c); if (i != -1) s = s.substring(0, i).trim(); }
        if (s.length() >= 2 && ((s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') || (s.charAt(0) == '\'' && s.charAt(s.length() - 1) == '\''))) s = s.substring(1, s.length() - 1).trim();
        return s;
    }

    private static boolean parseKvLine(String line, SharedPreferences.Editor ed, Set<String> customKeys) {
        if (line == null) return false; String l = line.trim(); int eq = isCommentLine(l) ? -1 : l.indexOf('='); if (eq <= 0) return false;
        String k = l.substring(0, eq).trim(), v = stripCommentAndQuotes(l.substring(eq + 1));
        if (k.isEmpty() || v.isEmpty() || isCommentLine(k)) return false;
        ed.remove(k);
        if (v.equalsIgnoreCase("true") || v.equalsIgnoreCase("false")) ed.putBoolean(k, v.equalsIgnoreCase("true"));
        else if (v.matches("^-?\\d+$")) writeTypedFlag(ed, k, "long", v);
        else if (v.matches("^-?\\d*\\.\\d+$")) writeTypedFlag(ed, k, "float", v);
        else ed.putString(k, v);
        if (!PhotoFlagsRegistry.FLAG_MAP.containsKey(k)) customKeys.add(k); return true;
    }

    private static void writeTypedFlag(SharedPreferences.Editor ed, String k, String type, String v) {
        if ("boolean".equalsIgnoreCase(type)) ed.putBoolean(k, Boolean.parseBoolean(v));
        else if ("float".equalsIgnoreCase(type) || "double".equalsIgnoreCase(type)) try { ed.putFloat(k, Float.parseFloat(v)); } catch (Exception ex) { ed.putString(k, v); }
        else if ("long".equalsIgnoreCase(type) || "int".equalsIgnoreCase(type) || "integer".equalsIgnoreCase(type)) try { ed.putLong(k, Long.parseLong(v)); } catch (Exception ex) { ed.putString(k, v); }
        else ed.putString(k, v);
    }

    private static void showAddCustomFlagDialog(Activity a, SharedPreferences prefs, Runnable onRefresh) {
        float d = a.getResources().getDisplayMetrics().density; Theme theme = Theme.get(a);
        LinearLayout layout = pad(col(a), dp(d, 18), 0, dp(d, 18), dp(d, 8)), typeRow = pad(row(a), 0, 0, 0, dp(d, 10));
        layout.addView(pad(tv(a, "Flag Data Type:", 12f, theme.textSecondary, false), 0, 0, 0, dp(d, 6)));
        int[] sel = {0}; String[] types = {"Boolean", "Long", "Float", "String"}; TextView[] btns = new TextView[4];
        EditText etKey = makeStyledInput(a, d, theme, "Flag ID (e.g. 45705305)", 14f, 10), etVal = makeStyledInput(a, d, theme, "true or false", 14f, 10); etVal.setText("true");
        Runnable refresh = () -> {
            for (int i = 0; i < 4; i++) {
                boolean act = sel[0] == i; btns[i].setBackground(ripplePillDrawable(act ? theme.primary : theme.searchInputBg, 0x22888888, Color.TRANSPARENT, 0, 8 * d));
                btns[i].setTextColor(act ? theme.onPrimary : theme.textPrimary);
            }
            etVal.setHint(sel[0] == 0 ? "true or false" : sel[0] == 1 ? "Integer value (e.g. 2, 3)" : sel[0] == 2 ? "Decimal value (e.g. 1.5, 2.0)" : "String value");
        };
        for (int i = 0; i < 4; i++) {
            final int ti = i; TextView b = pad(tv(a, types[i], 11.5f, theme.textPrimary, true), dp(d, 6), dp(d, 7));
            b.setGravity(Gravity.CENTER); clickable(b, () -> { sel[0] = ti; refresh.run(); });
            btns[i] = b; typeRow.addView(b, margins(lp(0, WRAP, 1f), i > 0 ? dp(d, 4) : 0, 0, 0, 0));
        }
        refresh.run(); layout.addView(typeRow); layout.addView(etKey); layout.addView(etVal, margins(lp(MATCH, WRAP), 0, dp(d, 8), 0, 0));
        createM3ActionDialog(a, "Add Custom Flag", layout, "Save", () -> {
            String k = etKey.getText().toString().trim(), v = etVal.getText().toString().trim(); if (k.isEmpty() || v.isEmpty()) return;
            SharedPreferences.Editor ed = prefs.edit(); writeTypedFlag(ed, k, types[sel[0]], v);
            if (!PhotoFlagsRegistry.FLAG_MAP.containsKey(k)) { Set<String> c = new HashSet<>(prefs.getStringSet(CUSTOM_FLAGS_KEY, Collections.emptySet())); c.add(k); ed.putStringSet(CUSTOM_FLAGS_KEY, c); }
            ed.apply(); maybeSyncAvatar(a, k); toast(a, "✓ Saved custom flag (" + types[sel[0]] + ")", false); onRefresh.run();
        }).show();
    }

    private static void showEditValueDialog(Activity a, SharedPreferences prefs, String key, String title, Object cur, Runnable onRefresh) {
        float d = a.getResources().getDisplayMetrics().density; Theme theme = Theme.get(a);
        LinearLayout layout = pad(col(a), dp(d, 18), 0, dp(d, 18), dp(d, 8));
        layout.addView(pad(tv(a, "Editing " + typeLabel(cur, true) + " for:\n" + title, 13f, theme.textSecondary, false), 0, 0, 0, dp(d, 8)));
        EditText etVal = makeStyledInput(a, d, theme, null, 14f, 10); etVal.setText(String.valueOf(cur)); layout.addView(etVal);
        createM3ActionDialog(a, "Edit Flag Value", layout, "Save", () -> {
            String v = etVal.getText().toString().trim(); if (v.isEmpty()) return;
            SharedPreferences.Editor ed = prefs.edit(); writeTypedFlag(ed, key, typeLabel(cur, false), v);
            ed.apply(); maybeSyncAvatar(a, key); toast(a, "Updated " + title, false); onRefresh.run();
        }).show();
    }

    private static EditText makeStyledInput(Activity a, float d, Theme theme, String hint, float sp, float radiusDp) {
        EditText et = new EditText(a); if (hint != null) et.setHint(hint); et.setTextSize(sp); et.setTextColor(theme.textPrimary); et.setHintTextColor(theme.textSecondary);
        et.setBackground(roundedDrawable(theme.searchInputBg, radiusDp * d)); int p = dp(d, radiusDp); et.setPadding(p, p, p, p); return et;
    }

    private static LinearLayout quickPill(Activity a, int iconType, String text, float d, Theme theme) {
        LinearLayout pill = pad(row(a, Gravity.CENTER), dp(d, 3.5f), dp(d, 8.5f)); pill.setMinimumHeight(dp(d, 38));
        pill.setBackground(ripplePillDrawable(theme.surfaceContainer, 0x22888888, Color.TRANSPARENT, 0, 14 * d));
        ImageView iv = new ImageView(a); iv.setImageDrawable(new MaterialVectorDrawable(iconType, theme.textPrimary));
        pill.addView(iv, margins(lp(dp(d, 15), dp(d, 15)), 0, 0, dp(d, 3.5f), 0));
        TextView v = tv(a, text, 11f, theme.textPrimary, true); v.setIncludeFontPadding(false); singleLine(v); pill.addView(v);
        return pill;
    }

    private static GradientDrawable cardBg(boolean active, float d, Theme t) {
        return outlinedDrawable(active ? t.cardActive : t.card, active ? t.cardBorderActive : t.cardBorder, dp(d, active ? 1.5f : 1f), 16 * d);
    }
    public static Dialog createM3Dialog(Activity a, String title, View v) { return MorpheUiPrimitives.createM3Dialog(a, title, v); }
    public static Dialog createM3ActionDialog(Activity a, String title, View v, String ok, Runnable r) { return MorpheUiPrimitives.createM3ActionDialog(a, title, v, ok, r, false); }
    public static Dialog createM3ActionDialog(Activity a, String title, View v, String ok, Runnable r, boolean destr) { return MorpheUiPrimitives.createM3ActionDialog(a, title, v, ok, r, destr); }
    public static Dialog createM3MessageDialog(Activity a, String title, CharSequence msg, String ok, Runnable r, boolean destr) { return MorpheUiPrimitives.createM3MessageDialog(a, title, msg, ok, r, destr); }
}
