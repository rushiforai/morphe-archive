package app.morphe.extension.swiftkey;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.os.UserManager;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import app.morphe.extension.swiftkey.mods.settings.ModSettings;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import org.json.JSONArray;
import org.json.JSONObject;

public final class ToolbarHooks {
    static final String PREFS = "swiftkey_clean_toolbar";
    static final String PREF_MAX_ICONS = "max_icons";
    static final String PREF_OVERFLOW_ONLY_SELECTED = "overflow_only_selected";
    static final int MIN_MANUAL_ICONS = 2;
    static final int MAX_MANUAL_ICONS = 12;
    static final float SLOT_MIN_DP = 38f;
    private static WeakReference<View> currentToolbar = new WeakReference<>(null);
    private static WeakReference<View> trackedRootConstraintLayout = new WeakReference<>(null);
    private static WeakReference<View> trackedToolbarHeightTarget = new WeakReference<>(null);
    private static volatile Context appContext;
    private static Set<Integer> lastRememberedIds;
    private static final WeakHashMap<View, Integer> baseToolbarHeights = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> toolbarFrameGuards = new WeakHashMap<>();
    private static volatile boolean applyingToolbarGuard = false;
    private static boolean sizingApplied;
    private static volatile int lastToolbarHeightDeltaPx = 0;
    private static volatile boolean livePreviewActive = false;
    private static volatile boolean livePreviewEnabled = false;
    private static volatile String livePreviewOrder = "";
    private static volatile int livePreviewMaxIcons = 0;
    private static volatile boolean livePreviewOverflowOnly = false;
    private ToolbarHooks() {}

    /** Applies in-memory draft toolbar changes immediately to the live keyboard without mutating prefs. */
    public static void setLivePreview(boolean enabled, List<Integer> order, int maxIcons, boolean overflowOnly) {
        livePreviewEnabled = enabled;
        livePreviewOrder = ToolbarSelection.encode(order != null ? order : List.of());
        livePreviewMaxIcons = maxIcons;
        livePreviewOverflowOnly = overflowOnly;
        livePreviewActive = true;
        refresh();
    }

    /** Clears the live draft preview and restores the persisted toolbar configuration. */
    public static void clearLivePreview() {
        if (!livePreviewActive) return;
        livePreviewActive = false;
        refresh();
    }

    public static int currentToolbarHeightDeltaPx() {
        return lastToolbarHeightDeltaPx;
    }

    /** Registers SwiftKey's RootConstraintLayout so {@link #beforeConstraintLayoutMeasure} hooks only it. */
    public static void registerTrackedRoot(View root) {
        if (root != null) {
            trackedRootConstraintLayout = new WeakReference<>(root);
        }
    }

    /**
     * Called at index 0 of {@code ConstraintLayout.onMeasure(int, int)}.
     * Fast-exits in 2 pointer checks for unrelated ConstraintLayouts; for SwiftKey's
     * {@code RootConstraintLayout} and {@code candidates_view}, restores mod heights and weights
     * in place BEFORE Pass-1 measure/layout/{@code onComputeInsets}, preventing both keyboard
     * flicker and host-app search-bar / IME-inset jumps on language switch.
     */
    public static void beforeConstraintLayoutMeasure(View layout) {
        if (layout == null) return;
        View trackedRoot = trackedRootConstraintLayout.get();
        if (layout == trackedRoot) {
            enforceToolbarHeightInPlace();
            try {
                app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.enforceRibbonHeightInPlace();
            } catch (Throwable ignored) {
            }
            return;
        }
        try {
            app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.enforceCandidateLayoutInPlaceIfMatches(layout);
        } catch (Throwable ignored) {
        }
    }

    private static void enforceToolbarHeightInPlace() {
        if (applyingToolbarGuard) return;
        View v = trackedToolbarHeightTarget.get();
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        float heightScale = ModSettings.toolbarHeightScale();
        Integer base = baseToolbarHeights.get(v);
        if (Math.abs(heightScale - 1f) < 0.005f && base == null) return;
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp == null || (lp.height == 0 && v.getHeight() == 0)) return;
        if (base == null) {
            int measured = lp.height > 0 ? lp.height : v.getHeight();
            if (measured > 0) {
                base = measured;
                baseToolbarHeights.put(v, base);
            } else {
                return;
            }
        }
        int expected = Math.max(1, Math.round(base * heightScale));
        lastToolbarHeightDeltaPx = expected - base;
        if (lp.height != expected) {
            lp.height = expected;
        }
        if (v.getMinimumHeight() != expected) {
            applyingToolbarGuard = true;
            try {
                v.setMinimumHeight(expected);
            } finally {
                applyingToolbarGuard = false;
            }
        }
    }

    static int computeCapacity(int widthPx, float density) {
        if (widthPx <= 0 || density <= 0f) return 2;
        return Math.max(2, (int) (widthPx / (SLOT_MIN_DP * density)));
    }

    static int effectiveCapacity(int widthPx, float density, int maxIconsPref) {
        if (maxIconsPref > 0) {
            int clamped = Math.max(MIN_MANUAL_ICONS, Math.min(MAX_MANUAL_ICONS, maxIconsPref));
            return clamped + 1; // reserve 1 slot for "More"
        }
        return computeCapacity(widthPx, density);
    }

    private static int resolveWidthPx(Context context) {
        View tb = currentToolbar.get();
        if (tb != null && tb.getWidth() > 0) return tb.getWidth();
        return context.getResources().getDisplayMetrics().widthPixels;
    }

    static int autoVisibleIcons(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, computeCapacity(resolveWidthPx(context), density) - 1);
    }

    static int maxVisibleIcons(Context context, int maxIconsPref) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, effectiveCapacity(resolveWidthPx(context), density, maxIconsPref) - 1);
    }

    public static void onToolbarRender(View toolbar) {
        if (toolbar == null) return;
        currentToolbar = new WeakReference<>(toolbar);
        Context ctx = toolbar.getContext();
        if (ctx != null) appContext = ctx.getApplicationContext();
        scheduleApplySizing(toolbar);
    }

    private static Context resolveContext() {
        View toolbar = currentToolbar.get();
        if (toolbar != null && toolbar.getContext() != null) {
            Context ctx = toolbar.getContext().getApplicationContext();
            if (ctx != null) {
                appContext = ctx;
                return ctx;
            }
            return toolbar.getContext();
        }
        Context cached = appContext;
        if (cached != null) return cached;
        try {
            Object app = Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null);
            if (app instanceof Context) {
                Context ctx = ((Context) app).getApplicationContext();
                appContext = ctx != null ? ctx : (Context) app;
                return appContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void resetToStock(Context context) {
        prefs(context).edit()
            .remove("order")
            .remove(PREF_MAX_ICONS)
            .remove(PREF_OVERFLOW_ONLY_SELECTED)
            .putBoolean("enabled", false)
            .apply();
        refresh();
    }

    /** Replaces the native six-slot customiser entry without changing the other menu buttons. */
    public static void bindEditor(View entry, View.OnClickListener originalListener) {
        entry.setOnClickListener(clicked -> {
            Context context = clicked.getContext();
            Intent intent = new Intent(context, ToolbarSettingsActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(intent);
        });
    }

    public static ArrayList<?>[] transformState(List<?> dynamic, List<?> fixed, List<?> overflow) {
        Context ctx = resolveContext();
        if (ctx == null) return null;
        UserManager userManager = (UserManager) ctx.getSystemService(Context.USER_SERVICE);
        if (userManager != null && !userManager.isUserUnlocked()) return null;
        LinkedHashMap<Integer, Object> available = new LinkedHashMap<>();
        for (List<?> source : new List<?>[]{dynamic, fixed, overflow}) {
            if (source == null) continue;
            for (Object item : source) available.putIfAbsent(ToolbarBridge.itemId(item), item);
        }
        SharedPreferences preferences = prefs(ctx);
        if (lastRememberedIds == null || !lastRememberedIds.equals(available.keySet()) || !preferences.contains("order")) {
            remember(preferences, available, dynamic != null ? dynamic : List.of());
            lastRememberedIds = new LinkedHashSet<>(available.keySet());
        }
        boolean isEnabled = livePreviewActive ? livePreviewEnabled : preferences.getBoolean("enabled", false);
        if (!isEnabled) {
            return new ArrayList<?>[]{
                moveMicToRightDynamic(dynamic),
                fixed != null ? new ArrayList<>(fixed) : new ArrayList<>(),
                overflow != null ? new ArrayList<>(overflow) : new ArrayList<>()
            };
        }
        View tb = currentToolbar.get();
        int width = (tb != null && tb.getWidth() > 0)
            ? tb.getWidth()
            : ctx.getResources().getDisplayMetrics().widthPixels;
        float density = ctx.getResources().getDisplayMetrics().density;
        int maxIcons = livePreviewActive ? livePreviewMaxIcons : preferences.getInt(PREF_MAX_ICONS, 0);
        int capacity = effectiveCapacity(width, density, maxIcons);
        boolean overflowOnlySelected = livePreviewActive
            ? livePreviewOverflowOnly
            : preferences.getBoolean(PREF_OVERFLOW_ONLY_SELECTED, false);
        String orderStr = livePreviewActive ? livePreviewOrder : preferences.getString("order", "");
        ToolbarSelection.Split<Object> split = ToolbarSelection.split(
            available,
            ToolbarSelection.parse(orderStr),
            capacity,
            overflowOnlySelected);
        // The host's ConstraintSet chain rejects fewer than two views.
        if (split.dynamic.size() + split.fixed.size() < 2) return null;
        return new ArrayList<?>[]{ split.dynamic, split.fixed, split.overflow };
    }

    private static void remember(SharedPreferences preferences, LinkedHashMap<Integer, Object> available,
                                 List<?> dynamic) {
        try {
            // Keep descriptors, never host item objects, keyboard context or typed text.
            LinkedHashMap<Integer, JSONObject> descriptors = new LinkedHashMap<>();
            JSONArray old = new JSONArray(preferences.getString("catalog", "[]"));
            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.getJSONObject(i);
                descriptors.put(item.getInt("id"), item);
            }
            for (int id : available.keySet()) {
                if (id == ToolbarSelection.MORE) continue;
                Object item = available.get(id);
                String label = ToolbarBridge.caption(item);
                if (id == 90) label = I18n.tr("Заглавная I", "Capital I", "I mayúscula"); else if (id == 91) label = I18n.tr("Ввод двумя пальцами", "Two-thumb typing", "Escritura con dos pulgares");
                if (label == null || label.isEmpty()) continue;
                descriptors.put(id, new JSONObject().put("id", id).put("label", label)
                    .put("icon", ToolbarBridge.icon(item)));
            }
            JSONArray catalog = new JSONArray();
            for (JSONObject descriptor : descriptors.values()) catalog.put(descriptor);
            String encoded = catalog.toString();
            SharedPreferences.Editor editor = preferences.edit();
            boolean changed = !encoded.equals(preferences.getString("catalog", "[]"));
            if (changed) editor.putString("catalog", encoded);
            if (!preferences.contains("order")) {
                List<Integer> ids = new ArrayList<>();
                for (Object item : dynamic) ids.add(ToolbarBridge.itemId(item));
                editor.putString("order", ToolbarSelection.encode(ids));
                changed = true;
            }
            if (changed) editor.apply();
        } catch (org.json.JSONException ignored) {
            preferences.edit().remove("catalog").apply();
        }
    }

    private static ArrayList<Object> moveMicToRightDynamic(List<?> dynamic) {
        ArrayList<Object> reordered = new ArrayList<>(dynamic != null ? dynamic.size() : 0);
        if (dynamic == null) return reordered;
        Object micItem = null;
        for (Object item : dynamic) {
            String cap = ToolbarBridge.caption(item);
            if (micItem == null
                    && hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceHook.isVoiceMicDescription(cap)) {
                micItem = item;
                continue;
            }
            reordered.add(item);
        }
        if (micItem != null) reordered.add(micItem);
        return reordered;
    }

    static void refresh() {
        View toolbar = currentToolbar.get();
        if (toolbar != null && toolbar.isAttachedToWindow()) {
            toolbar.post(() -> {
                ToolbarBridge.refresh(toolbar);
                applySizing(toolbar);
            });
        }
    }

    /** Re-applies toolbar height, icon size, and candidate strip visibility/sizing on live views. */
    public static void refreshSizing() {
        View toolbar = currentToolbar.get();
        if (toolbar != null && toolbar.isAttachedToWindow()) {
            toolbar.post(() -> applySizing(toolbar));
        }
        try {
            app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.refreshCandidateSizing();
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleApplySizing(View toolbar) {
        if (toolbar == null) return;
        boolean toolbarNeedsSizing = sizingApplied
                || ModSettings.toolbarHeightScale() != 1f
                || ModSettings.toolbarIconSizeScale() != 1f;
        boolean candidateNeedsSizing = !ModSettings.showCandidateStrip()
                || ModSettings.candidateStripHeightScale() != 1f
                || ModSettings.candidateFontSizeScale() != 1f;
        if (!toolbarNeedsSizing && !candidateNeedsSizing) {
            return;
        }
        // Apply immediately so OnPreDrawListener guards are attached BEFORE the first draw frame
        // (prevents 1-frame stock-height flashes on language switch / toolbar re-render).
        if (toolbarNeedsSizing) {
            applySizing(toolbar);
        }
        if (candidateNeedsSizing) {
            try {
                View rv = toolbar.getRootView();
                if (rv != null) {
                    app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.applyCandidateSizingFromRoot(rv);
                }
            } catch (Throwable ignored) {
            }
        }
        toolbar.post(() -> {
            if (toolbarNeedsSizing) {
                applySizing(toolbar);
            }
            try {
                app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.applyCandidateSizingFromRoot(toolbar.getRootView());
            } catch (Throwable ignored) {
            }
        });
    }

    /** Applies ModSettings toolbar height % and icon size % to a live toolbar view. */
    public static void applySizing(View toolbar) {
        if (toolbar == null) return;
        float heightScale = ModSettings.toolbarHeightScale();
        float iconScale = ModSettings.toolbarIconSizeScale();
        if (!sizingApplied && heightScale == 1f && iconScale == 1f) return;
        try {
            View frame = findAncestorByResName(toolbar, "toolbar_frame");
            View heightTarget = frame != null ? frame : toolbar;
            trackedToolbarHeightTarget = new WeakReference<>(heightTarget);
            if (heightTarget.getParent() instanceof View) {
                registerTrackedRoot((View) heightTarget.getParent());
            }
            if (heightScale != 1f || baseToolbarHeights.containsKey(heightTarget)) {
                ensureToolbarFrameGuard(heightTarget, toolbar);
                if (heightTarget.getVisibility() == View.VISIBLE) {
                    applyingToolbarGuard = true;
                    try {
                        ViewGroup.LayoutParams lp = heightTarget.getLayoutParams();
                        if (lp != null && !(lp.height == 0 && heightTarget.getHeight() == 0)) {
                            Integer base = baseToolbarHeights.get(heightTarget);
                            if (base == null) {
                                int measured = lp.height > 0 ? lp.height : heightTarget.getHeight();
                                if (measured > 0) {
                                    base = measured;
                                    baseToolbarHeights.put(heightTarget, base);
                                }
                            }
                            if (base != null && base > 0) {
                                int target = Math.max(1, Math.round(base * heightScale));
                                lastToolbarHeightDeltaPx = target - base;
                                if (lp.height != target || heightTarget.getMinimumHeight() != target) {
                                    lp.height = target;
                                    heightTarget.setMinimumHeight(target);
                                    heightTarget.setLayoutParams(lp);
                                    heightTarget.requestLayout();
                                    View root = heightTarget.getRootView();
                                    if (root != null) root.requestLayout();
                                }
                            }
                        }
                    } finally {
                        applyingToolbarGuard = false;
                    }
                }
            }
            applyIconScaleRecursive(toolbar, iconScale);
            sizingApplied = heightScale != 1f || iconScale != 1f;
        } catch (Throwable ignored) {
        }
    }

    private static View findAncestorByResName(View v, String resName) {
        if (v == null || resName == null) return null;
        try {
            int id = v.getResources().getIdentifier(resName, "id", v.getContext().getPackageName());
            if (id == 0) return null;
            View cur = v;
            for (int i = 0; i < 6 && cur != null; i++) {
                if (cur.getId() == id) return cur;
                android.view.ViewParent p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Intercepts SwiftKey Pose ConstraintSet height resets synchronously right before draw via
     * {@link ViewTreeObserver.OnPreDrawListener} and cancels the stock-height draw frame so
     * language switches never jump vertically.
     */
    private static void ensureToolbarFrameGuard(View heightTarget, View toolbar) {
        if (heightTarget == null || Boolean.TRUE.equals(toolbarFrameGuards.get(heightTarget))) return;
        toolbarFrameGuards.put(heightTarget, Boolean.TRUE);
        final WeakReference<View> targetRef = new WeakReference<>(heightTarget);
        final WeakReference<View> toolbarRef = new WeakReference<>(toolbar);
        final int[] consecutiveCancels = new int[1];
        heightTarget.getViewTreeObserver().addOnPreDrawListener(() -> {
            View v = targetRef.get();
            if (v == null || !v.isAttachedToWindow() || applyingToolbarGuard
                    || v.getVisibility() != View.VISIBLE) {
                consecutiveCancels[0] = 0;
                return true;
            }
            float heightScale = ModSettings.toolbarHeightScale();
            Integer base = baseToolbarHeights.get(v);
            if (Math.abs(heightScale - 1f) < 0.005f && base == null) {
                consecutiveCancels[0] = 0;
                return true;
            }
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp == null || (lp.height == 0 && v.getHeight() == 0)) {
                consecutiveCancels[0] = 0;
                return true;
            }
            if (base == null) {
                int measured = lp.height > 0 ? lp.height : v.getHeight();
                if (measured > 0) {
                    base = measured;
                    baseToolbarHeights.put(v, base);
                } else {
                    consecutiveCancels[0] = 0;
                    return true;
                }
            }
            int expected = Math.max(1, Math.round(base * heightScale));
            boolean lpMismatch = lp.height != expected || v.getMinimumHeight() != expected;
            boolean laidOutMismatch = v.getHeight() > 0 && Math.abs(v.getHeight() - expected) > 1;
            if (lpMismatch || laidOutMismatch) {
                applyingToolbarGuard = true;
                try {
                    lastToolbarHeightDeltaPx = expected - base;
                    if (lpMismatch) {
                        lp.height = expected;
                        v.setMinimumHeight(expected);
                        v.setLayoutParams(lp);
                    }
                    v.requestLayout();
                    View root = v.getRootView();
                    if (root != null) root.requestLayout();
                    View tb = toolbarRef.get();
                    if (tb != null && tb.isAttachedToWindow()) {
                        applyIconScaleRecursive(tb, ModSettings.toolbarIconSizeScale());
                    }
                } finally {
                    applyingToolbarGuard = false;
                }
                if (consecutiveCancels[0] < 2) {
                    consecutiveCancels[0]++;
                    return false;
                }
            }
            consecutiveCancels[0] = 0;
            return true;
        });
    }

    private static void applyIconScaleRecursive(View view, float iconScale) {
        if (view instanceof ImageView) {
            if (Math.abs(view.getScaleX() - iconScale) > 0.005f) {
                view.setScaleX(iconScale);
                view.setScaleY(iconScale);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyIconScaleRecursive(vg.getChildAt(i), iconScale);
            }
        }
    }
}
