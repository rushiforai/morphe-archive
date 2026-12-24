package fr.josselinonduty.snapchat.ui;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import fr.josselinonduty.snapchat.Hooks;
import fr.josselinonduty.snapchat.Loc;
import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.filter.RemoveAnythingCatalog;
import fr.josselinonduty.snapchat.filter.UpsellHider;
import fr.josselinonduty.snapchat.tools.AutoSnapDialog;
import fr.josselinonduty.snapchat.tools.AutoSnapScheduler;
import fr.josselinonduty.snapchat.vault.MediaVault;

/**
 * ChapChap Section 2: in-host Valdi subscreen router.
 * Loads the injected chapchap_host Valdi module into Snapchat's own Valdi runtime, renders a
 * NavigationRoot page stack (push/pop/back), and drives real FeatureRegistry/PresetStore state
 * from Java callbacks.
 */
public final class ValdiHost {
    private static final String COMPONENT_PATH = "SnapHostRoot@chapchap_nav_probe/src/HostRoot";
    private static final String TAG = "ChapChapValdiHost";

    private static final Map<String, String> searchQueries = new HashMap<>();
    private static final Handler main = new Handler(Looper.getMainLooper());

    private static Dialog hostDialog;
    private static Activity hostActivity;
    private static FrameLayout hostContainer;
    private static ModPanel hostEmbeddedPanel;
    private static View hostEmbeddedView;
    private static String hostEntry = "home";
    private static volatile Object jsBackFunction;

    private ValdiHost() {}

    public interface EventHandler {
        String handle(String arg);
    }

    public static boolean isOpen() {
        return hostDialog != null && hostDialog.isShowing();
    }

    /** Opens the single native SnapTweaks hub; keeps legacy callers on one consistent menu. */
    public static void open(final Activity activity, final String tab) {
        if (activity == null || activity.isFinishing()) return;
        dismissInternal();
        ModOverlay.openPanel(activity, normalizeEntry(tab));
    }

    /**
     * Renders SnapRailButton from chapchap_nav_probe into a small ValdiRootView using Snap Map's
     * own MapChrome Valdi runtime, for the Location Spoofer right-rail button.
     */
    public static View createRailButtonView(final Activity activity, final Runnable onTap) {
        if (activity == null || activity.isFinishing()) return null;
        final Object runtime = Hooks.getMapValdiRuntime();
        if (runtime == null) return null;
        try {
            Object rootView = createValdiRoot(activity, runtime);
            if (rootView == null) return null;
            HashMap<String, Object> vm = new HashMap<>();
            vm.put("onTap", makeValdiFunction("ChapChapRailButtonTap", false, arg -> {
                try {
                    if (onTap != null) onTap.run();
                } catch (Throwable ignored) {
                }
                return null;
            }));
            Method p = findP(runtime);
            if (p == null) return null;
            p.invoke(runtime, rootView, "SnapRailButton@chapchap_nav_probe/src/HostRoot", vm, null, null, null, null);
            View view = (View) rootView;
            view.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            android.util.Log.i(TAG, "Valdi rail button created runtime=" + runtime.getClass().getSimpleName());
            return view;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "Valdi rail button failed: " + t);
            return null;
        }
    }

    /** Re-renders the Valdi rail button with its active (spoofing) accent state. */
    public static void updateRailButtonActive(final View view, final boolean active, final Runnable onTap) {
        if (view == null) return;
        try {
            HashMap<String, Object> vm = new HashMap<>();
            vm.put("onTap", makeValdiFunction("ChapChapRailButtonTap", false, arg -> {
                try {
                    if (onTap != null) onTap.run();
                } catch (Throwable ignored) {
                }
                return null;
            }));
            vm.put("active", active);
            Method m = view.getClass().getMethod("setViewModelUntyped", Object.class);
            m.invoke(view, vm);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "Valdi rail button update failed: " + t);
        }
    }

    private static Object createValdiRoot(Activity activity, Object runtime) {
        try {
            Class<?> rootCls = Class.forName("com.snap.valdi.views.ValdiRootView");
            return rootCls.getConstructor(android.content.Context.class).newInstance(activity);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "ValdiRootView creation failed: " + t);
            return null;
        }
    }

    private static Method findP(Object runtime) {
        for (Method m : runtime.getClass().getMethods()) {
            if ("p".equals(m.getName()) && m.getParameterTypes().length == 7) return m;
        }
        return null;
    }

    private static void dismissInternal() {
        closeEmbeddedPanel();
        Dialog d = hostDialog;
        hostDialog = null;
        FrameLayout c = hostContainer;
        hostContainer = null;
        if (c != null) {
            try { c.removeAllViews(); } catch (Throwable ignored) {}
        }
        if (d != null) {
            try { d.dismiss(); } catch (Throwable ignored) {}
        }
    }

    /** Hosts a native ModPanel page above the Valdi host page stack; closing restores the Valdi page/scroll. */
    private static void openEmbeddedPanel(final String tab) {
        final Activity a = hostActivity;
        final FrameLayout container = hostContainer;
        if (a == null || container == null) return;
        closeEmbeddedPanel();
        try {
            final ModPanel panel = new ModPanel(a, tab == null || tab.isEmpty() ? "home" : tab);
            final View view = panel.prepareEmbedded(ValdiHost::closeEmbeddedPanel);
            if (view == null) return;
            if (view.getParent() instanceof ViewGroup) {
                ((ViewGroup) view.getParent()).removeView(view);
            }
            hostEmbeddedPanel = panel;
            hostEmbeddedView = view;
            float d = a.getResources().getDisplayMetrics().density;
            view.setAlpha(0f);
            view.setTranslationY(24f * d);
            container.addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            view.animate().alpha(1f).translationY(0f).setDuration(220L).start();
            android.util.Log.i(TAG, "native panel hosted inside Valdi dialog tab=" + tab);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "native panel host failed tab=" + tab + " : " + t);
            closeEmbeddedPanel();
            final Activity fallback = a;
            final String fallbackTab = tab == null || tab.isEmpty() ? "home" : tab;
            dismissInternal();
            main.postDelayed(() -> {
                try { if (fallback != null) ModOverlay.openPanel(fallback, fallbackTab); } catch (Throwable ignored) {}
            }, 80L);
        }
    }

    private static void closeEmbeddedPanel() {
        ModPanel panel = hostEmbeddedPanel;
        View view = hostEmbeddedView;
        hostEmbeddedPanel = null;
        hostEmbeddedView = null;
        if (view != null) {
            try {
                ViewGroup parent = (ViewGroup) view.getParent();
                if (parent != null) parent.removeView(view);
            } catch (Throwable ignored) {}
        }
        if (panel != null) {
            android.util.Log.i(TAG, "native panel closed; Valdi page stack preserved");
        }
    }

    private static String normalizeEntry(String tab) {
        String t = tab == null ? "home" : tab;
        if ("friend_notes".equals(t)) return "detail:friend_notes";
        if ("privacy".equals(t)) return "category:privacy";
        if ("travel".equals(t)) return "category:travel";
        if ("features".equals(t) || "style".equals(t) || "about".equals(t)
                || "deleted_settings".equals(t) || "quickjump".equals(t) || "presets".equals(t)) return t;
        if (t.startsWith("detail:") || t.startsWith("category:") || "home".equals(t)) return t;
        return "home";
    }

    private static Object makeRegisterBackFunction() {
        try {
            Class<?> vf = Class.forName("com.snap.valdi.callable.ValdiFunction");
            return Proxy.newProxyInstance(vf.getClassLoader(), new Class<?>[]{vf}, (proxy, method, args) -> {
                try {
                    if ("perform".equals(method.getName()) && args != null && args.length == 1 && args[0] != null) {
                        Object marshaller = args[0];
                        int size = ((Number) marshaller.getClass().getMethod("getSize").invoke(marshaller)).intValue();
                        if (size > 0) {
                            Object fn = marshaller.getClass().getMethod("getFunction", int.class).invoke(marshaller, 0);
                            if (fn != null) jsBackFunction = fn;
                        }
                        return false;
                    }
                    if ("toString".equals(method.getName())) return "ChapChapHostRegisterBack";
                    if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                    if ("equals".equals(method.getName())) return proxy == (args != null && args.length > 0 ? args[0] : null);
                } catch (Throwable t) {
                    android.util.Log.w(TAG, "registerBack failed: " + t);
                }
                return false;
            });
        } catch (Throwable t) {
            android.util.Log.w(TAG, "registerBack bridge unavailable: " + t);
            return null;
        }
    }

    private static boolean invokeJsBack() {
        final Object fn = jsBackFunction;
        if (fn == null) return false;
        Object marshaller = null;
        try {
            Class<?> marshallerCls = Class.forName("com.snap.valdi.utils.ValdiMarshaller");
            marshaller = marshallerCls.getMethod("create").invoke(null);
            Class<?> vf = Class.forName("com.snap.valdi.callable.ValdiFunction");
            vf.getMethod("perform", marshallerCls).invoke(fn, marshaller);
            return true;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "invokeJsBack failed: " + t);
            return false;
        } finally {
            if (marshaller != null) {
                try { marshaller.getClass().getMethod("destroy").invoke(marshaller); } catch (Throwable ignored) {}
            }
        }
    }

    // ------------------------------------------------------------------ Valdi function bridge

    private static Object makeValdiFunction(final String label, final boolean returnsString, final EventHandler handler) {
        try {
            Class<?> vf = Class.forName("com.snap.valdi.callable.ValdiFunction");
            return Proxy.newProxyInstance(vf.getClassLoader(), new Class<?>[]{vf}, (proxy, method, args) -> {
                try {
                    if ("perform".equals(method.getName()) && args != null && args.length == 1 && args[0] != null) {
                        Object marshaller = args[0];
                        String arg0 = null;
                        try {
                            int size = ((Number) marshaller.getClass().getMethod("getSize").invoke(marshaller)).intValue();
                            if (size > 0) {
                                arg0 = (String) marshaller.getClass().getMethod("getString", int.class).invoke(marshaller, 0);
                            }
                        } catch (Throwable ignored) {
                        }
                        String result = handler.handle(arg0);
                        if (returnsString) {
                            if (result == null) result = "noop";
                            marshaller.getClass().getMethod("pushString", String.class).invoke(marshaller, result);
                            return true;
                        }
                        return false;
                    }
                    if ("toString".equals(method.getName())) return label;
                    if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                    if ("equals".equals(method.getName())) return proxy == (args != null && args.length > 0 ? args[0] : null);
                } catch (Throwable t) {
                    android.util.Log.w(TAG, "callback " + label + " failed: " + t);
                }
                return false;
            });
        } catch (Throwable t) {
            android.util.Log.w(TAG, "ValdiFunction bridge unavailable: " + t);
            return null;
        }
    }

    // ------------------------------------------------------------------ event handling

    private static String handleEvent(String action) {
        try {
            if (action == null) return "noop";
            if (action.startsWith("search|")) {
                String[] parts = action.split("\\|", 3);
                if (parts.length < 3) return "noop";
                String key = parts[1];
                String query = parts[2];
                searchQueries.put(key, query);
                return "update:" + buildPage(key, query);
            }
            if (action.startsWith("route|")) {
                String route = action.substring("route|".length());
                return "push:" + buildPage(route, searchQueries.get(route));
            }
            if (action.startsWith("toggle|")) {
                String[] parts = action.split("\\|", 3);
                if (parts.length < 3) return "noop";
                String returnRoute = parts[1];
                String featureId = parts[2];
                FeatureRegistry.Feature f = FeatureRegistry.byId(featureId);
                if (f == null) return "noop";
                boolean next = !FeatureRegistry.isOn(f);
                applyToggle(f, next);
                return "update:" + buildPage(returnRoute, searchQueries.get(returnRoute));
            }
            if (action.startsWith("setchoice|")) {
                String[] parts = action.split("\\|", 4);
                if (parts.length < 4) return "noop";
                String featureId = parts[1];
                String returnRoute = parts[2];
                int index = Integer.parseInt(parts[3]);
                FeatureRegistry.Feature f = FeatureRegistry.byId(featureId);
                if (f != null && f.kind == FeatureRegistry.KIND_CHOICE && f.values != null
                        && index >= 0 && index < f.values.length) {
                    Prefs.setInt(f.prefKey, f.values[index]);
                }
                return "update:" + buildPage(returnRoute, searchQueries.get(returnRoute));
            }
            if (action.startsWith("applypreset|")) {
                String[] parts = action.split("\\|", 3);
                if (parts.length >= 2) {
                    PresetStore.Preset preset = PresetStore.byId(parts[1]);
                    if (preset != null) {
                        try { PresetStore.apply(preset); } catch (Throwable ignored) {}
                    }
                }
                return "update:" + buildPage("presets", null);
            }
            if (action.startsWith("action|")) {
                String[] parts = action.split("\\|", 3);
                String name = parts.length > 1 ? parts[1] : "";
                String arg = parts.length > 2 ? parts[2] : "";
                if ("native_panel".equals(name)) {
                    final String tab = arg.isEmpty() ? "home" : arg;
                    main.post(() -> openEmbeddedPanel(tab));
                    return "noop";
                }
                if ("tool_auto_snap".equals(name)) {
                    final Activity a = hostActivity;
                    dismissInternal();
                    main.postDelayed(() -> {
                        try { if (a != null) new AutoSnapDialog(a).show(); } catch (Throwable ignored) {}
                    }, 80L);
                    return "close";
                }
                if ("account_switcher".equals(name)) {
                    final Activity a = hostActivity;
                    main.post(() -> {
                        try { if (a != null) AccountSwitcherDialog.show(a); } catch (Throwable ignored) {}
                    });
                    return "noop";
                }
                if ("open_map".equals(name)) {
                    final Activity a = hostActivity;
                    dismissInternal();
                    main.postDelayed(() -> {
                        try { if (a != null) ModOverlay.openTraveler(a); } catch (Throwable ignored) {}
                    }, 80L);
                    return "close";
                }
                if ("close".equals(name)) {
                    return "close";
                }
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "event failed action=" + action + " : " + t);
        }
        return "noop";
    }

    private static void applyToggle(FeatureRegistry.Feature f, boolean value) {
        try {
            Activity activity = hostActivity;
            if (activity == null || !FeatureRegistry.available(f)) return;
            RemoveAnythingCatalog.Entry ra = RemoveAnythingCatalog.byId(f.id);
            if (ra != null && !ra.eligible) return;
            if (f.kind == FeatureRegistry.KIND_STEALTH) {
                Prefs.setStealth(value);
                return;
            }
            if (Prefs.AUTO_SCHEDULE_ENABLED.equals(f.prefKey)) {
                Prefs.setBool(Prefs.AUTO_SCHEDULE_ENABLED, value);
                try { AutoSnapScheduler.setEnabled(activity.getApplicationContext(), value); } catch (Throwable ignored) {}
                return;
            }
            Prefs.setBool(f.prefKey, value);
            if (ra != null) {
                try { UpsellHider.refresh(activity); } catch (Throwable ignored) {}
            }
            if (Prefs.HIDE_UPSELLS.equals(f.prefKey) || Prefs.HIDE_AI.equals(f.prefKey)) {
                try { UpsellHider.refresh(activity); } catch (Throwable ignored) {}
            } else if (Prefs.SECURE_WINDOW.equals(f.prefKey) || Prefs.KEEP_SCREEN_ON.equals(f.prefKey)) {
                try { ModOverlay.applyWindowFlags(activity); } catch (Throwable ignored) {}
            } else if (Prefs.AUTO_SAVE_MEDIA.equals(f.prefKey)) {
                try { MediaVault.sync(); } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "toggle failed: " + t);
        }
    }

    // ------------------------------------------------------------------ page models

    private static String buildPage(String route, String query) {
        try {
            if (route == null) route = "home";
            if ("features".equals(route)) return buildFeatures(route, query).toString();
            if (route.startsWith("category:")) return buildCategory(route.substring("category:".length()), route, query).toString();
            if (route.startsWith("detail:")) return buildDetail(route.substring("detail:".length())).toString();
            if ("style".equals(route)) return buildStyle().toString();
            if ("about".equals(route)) return buildAbout().toString();
            if ("deleted_settings".equals(route)) return buildDeletedSettings().toString();
            if ("quickjump".equals(route)) return buildQuickJump().toString();
            if ("presets".equals(route)) return buildPresets().toString();
            return buildHub().toString();
        } catch (Throwable t) {
            android.util.Log.w(TAG, "buildPage failed route=" + route + " : " + t);
            JSONObject fallback = new JSONObject();
            try {
                fallback.put("title", "SnapTweaks");
                fallback.put("topInset", 48);
                fallback.put("bottomInset", 28);
                fallback.put("sections", new JSONArray());
            } catch (Throwable ignored) {}
            return fallback.toString();
        }
    }

    private static JSONObject basePage(String title) throws Exception {
        JSONObject page = new JSONObject();
        page.put("title", Loc.t(title));
        Activity a = hostActivity;
        double top = 48;
        double bottom = 28;
        String accent = "#FFFC00";
        try {
            float density = a.getResources().getDisplayMetrics().density;
            top = (BC.statusBar(a) / density) + 8.0;
            bottom = (BC.navBar(a) / density) + 24.0;
            accent = String.format(Locale.US, "#%06X", 0xFFFFFF & BC.accent(a));
        } catch (Throwable ignored) {
        }
        page.put("topInset", top);
        page.put("bottomInset", bottom);
        page.put("accent", accent);
        // Palette mirrors BC theme (default light) so the Valdi host is not hardcoded black.
        try {
            JSONObject pal = new JSONObject();
            pal.put("bg", hexColor(BC.bg()));
            pal.put("card", hexColor(BC.card()));
            pal.put("cardAlt", hexColor(BC.cardAlt()));
            pal.put("text", hexColor(BC.text()));
            pal.put("dim", hexColor(BC.dim()));
            pal.put("faint", hexColor(BC.faint()));
            pal.put("divider", BC.light() ? "#E6E6E6" : "#222632");
            pal.put("accent", accent);
            pal.put("onAccent", hexColor(a != null ? BC.onAccent(a) : 0xFF111111));
            page.put("palette", pal);
        } catch (Throwable ignored) {
        }
        boolean reduceMotion = false;
        try {
            reduceMotion = Prefs.getBool(Prefs.REDUCE_MOTION, false);
            if (a != null) {
                float scale = android.provider.Settings.Global.getFloat(
                        a.getContentResolver(), android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
                if (scale == 0f) reduceMotion = true;
            }
        } catch (Throwable ignored) {
        }
        page.put("reduceMotion", reduceMotion);
        return page;
    }

    private static String hexColor(int color) {
        return String.format(Locale.US, "#%06X", 0xFFFFFF & color);
    }

    private static JSONObject item(String title, String subtitle, String kind, String action) throws Exception {
        JSONObject o = new JSONObject();
        o.put("title", title == null ? "" : Loc.t(title));
        if (subtitle != null && !subtitle.isEmpty()) o.put("subtitle", Loc.t(subtitle));
        if (kind != null) o.put("kind", kind);
        if (action != null) o.put("action", action);
        return o;
    }

    private static JSONObject section(String header, JSONArray items) throws Exception {
        JSONObject sec = new JSONObject();
        if (header != null) sec.put("header", Loc.t(header));
        sec.put("items", items);
        return sec;
    }

    private static String choiceLabel(FeatureRegistry.Feature f) {
        try {
            int v = PresetStore.readValue(f);
            return PresetStore.valueLabel(f, v);
        } catch (Throwable t) {
            return "";
        }
    }

    private static JSONObject featureItem(FeatureRegistry.Feature f, String returnRoute) throws Exception {
        JSONObject o = new JSONObject();
        o.put("title", Loc.t(f.title));
        String desc = f.desc == null ? "" : Loc.t(f.desc);
        if (f.kind == FeatureRegistry.KIND_CHOICE) {
            o.put("subtitle", desc);
            o.put("kind", "choice");
            o.put("value", Loc.t(choiceLabel(f)));
            o.put("action", "route|detail:" + f.id);
        } else {
            o.put("subtitle", f.tag == null || f.tag.isEmpty() ? desc : (desc));
            o.put("kind", "toggle");
            o.put("on", FeatureRegistry.isOn(f));
            o.put("action", "toggle|" + returnRoute + "|" + f.id);
        }
        return o;
    }

    private static JSONObject buildHub() throws Exception {
        JSONObject page = basePage("SnapTweaks Hub");
        int[] counts = FeatureRegistry.counts();
        boolean paused = false;
        try { paused = Prefs.getBool(Prefs.BC_PAUSED, false); } catch (Throwable ignored) {}
        JSONObject hero = new JSONObject();
        hero.put("title", Loc.t("SnapTweaks 3.36.0"));
        hero.put("subtitle", (paused ? Loc.t("Paused · ") : "") + Loc.t(counts[0] + " of " + counts[1] + " active") + " · " + Loc.t("72/72 Section 6A live-verified"));
        hero.put("progress", counts[1] <= 0 ? 0.0 : (double) counts[0] / (double) counts[1]);
        page.put("hero", hero);
        JSONArray sections = new JSONArray();

        JSONArray shortcuts = new JSONArray();
        shortcuts.put(item("All Patches", Loc.t(counts[0] + " of " + counts[1] + " active") + " · " + Loc.t("search, filters, categories"), "nav", "route|features"));
        shortcuts.put(item("Auto Snap", "Scheduled native sender configuration", "nav", "action|tool_auto_snap"));
        shortcuts.put(item("Streak Reminders", "Streak expiry alert configuration", "nav", "route|detail:streak_alert"));
        shortcuts.put(item("Camera Config", "Camera config overrides (JPEG quality, camera session flags)", "nav", "route|detail:config_override"));
        shortcuts.put(item("Themes & Looks", "Theme, accent and icon appearance", "nav", "route|category:look"));
        shortcuts.put(item("Quick Presets", "One-tap configuration presets", "nav", "route|presets"));
        try {
            int hidden = RemoveAnythingCatalog.activeCount();
            shortcuts.put(item("Remove Anything", hidden + " controls hidden · visibility rules by screen", "nav", "action|native_panel|remove_anything"));
        } catch (Throwable ignored) {
        }
        shortcuts.put(item("Privacy Controls", "Ghost and privacy switches", "nav", "route|category:privacy"));
        sections.put(section("SHORTCUTS", shortcuts));

        JSONArray pinned = new JSONArray();
        String rawPins = Prefs.getString(Prefs.BC_PINNED_FEATURES, "");
        if (rawPins != null) {
            for (String part : rawPins.split(",")) {
                String id = part.trim();
                if (id.isEmpty()) continue;
                FeatureRegistry.Feature f = FeatureRegistry.byId(id);
                if (f != null && FeatureRegistry.available(f)) pinned.put(featureItem(f, "home"));
            }
        }
        if (pinned.length() > 0) sections.put(section("PINNED FAVOURITES", pinned));

        JSONArray more = new JSONArray();
        more.put(item("Location spoofer", "Snap Map right rail: Teleport, Routes, Schedules, Instant reset", "nav", "action|open_map"));
        try {
            more.put(item("Account switcher", "Custom manual sign-in vault \u00b7 official saved login tiles cleared", "nav", "action|account_switcher"));
        } catch (Throwable ignored) {
        }
        more.put(item("Features & Patches", "Search, filters and categories for every switch and choice", "nav", "route|features"));
        more.put(item("Extensions & Styling", "Current theme, icon treatment and interface editor", "nav", "route|style"));
        more.put(item("About & Troubleshooting", "Version, compatibility, diagnostics, recovery and backup", "nav", "route|about"));
        more.put(item("Quick Jump", "Search destinations across SnapTweaks", "nav", "route|quickjump"));
        more.put(item("Friend notes", "Local per-friend notes shown as a pill on chat rows", "nav", "route|detail:friend_notes"));
        more.put(item("Deleted Chats & Snaps", "Inline deleted rows, edit history, highlight style", "nav", "route|deleted_settings"));
        sections.put(section("DESTINATIONS", more));

        JSONArray system = new JSONArray();
        system.put(item("Backup, diagnostics & recovery", "Settings backup JSON, import preview, redacted diagnostics", "nav", "action|native_panel|about"));
        sections.put(section("SYSTEM", system));

        page.put("sections", sections);
        return page;
    }

    private static List<FeatureRegistry.Feature> filterFeatures(String query) {
        List<FeatureRegistry.Feature> out = new ArrayList<>();
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
        String[] tokens = q.isEmpty() ? new String[0] : q.split("[^a-z0-9]+");
        for (FeatureRegistry.Feature f : FeatureRegistry.features()) {
            if (!FeatureRegistry.available(f)) continue;
            if (tokens.length == 0) {
                out.add(f);
                continue;
            }
            FeatureRegistry.Category cat = FeatureRegistry.category(f.category);
            String hay = ((f.title == null ? "" : f.title) + " " + (f.desc == null ? "" : f.desc) + " "
                    + Loc.t(f.title) + " " + Loc.t(f.desc) + " "
                    + f.id + " " + (f.tag == null ? "" : f.tag) + " " + (cat == null ? "" : cat.title)).toLowerCase(Locale.US);
            boolean ok = true;
            for (String t : tokens) {
                if (!t.isEmpty() && !hay.contains(t)) { ok = false; break; }
            }
            if (ok) out.add(f);
        }
        return out;
    }

    private static JSONObject buildFeatures(String route, String query) throws Exception {
        JSONObject page = basePage("Features & Patches");
        String q = query == null ? "" : query;
        page.put("search", true);
        page.put("searchQuery", q);
        page.put("searchPrefix", "search|" + route + "|");
        JSONArray sections = new JSONArray();
        if (q.trim().isEmpty()) {
            JSONArray cats = new JSONArray();
            for (FeatureRegistry.Category cat : FeatureRegistry.categories()) {
                int[] cc = FeatureRegistry.categoryCounts(cat.id);
                cats.put(item(cat.title, cc[0] + " of " + cc[1] + " active · " + cat.blurb, "nav", "route|category:" + cat.id));
            }
            sections.put(section("CATEGORIES", cats));
        } else {
            List<FeatureRegistry.Feature> matches = filterFeatures(q);
            JSONArray rows = new JSONArray();
            int limit = Math.min(matches.size(), 120);
            for (int i = 0; i < limit; i++) {
                rows.put(featureItem(matches.get(i), route));
            }
            if (rows.length() == 0) {
                rows.put(item("No matching features", "Try another search term or clear the field", null, null));
            }
            sections.put(section("RESULTS · " + matches.size(), rows));
        }
        page.put("sections", sections);
        return page;
    }

    private static JSONObject buildCategory(String catId, String route, String query) throws Exception {
        FeatureRegistry.Category cat = FeatureRegistry.category(catId);
        String title = cat == null ? "Features" : cat.title;
        JSONObject page = basePage(title);
        String q = query == null ? "" : query;
        page.put("search", true);
        page.put("searchQuery", q);
        page.put("searchPrefix", "search|" + route + "|");
        JSONArray sections = new JSONArray();
        JSONArray rows = new JSONArray();
        String[] tokens = q.trim().isEmpty() ? new String[0] : q.trim().toLowerCase(Locale.US).split("[^a-z0-9]+");
        for (FeatureRegistry.Feature f : FeatureRegistry.byCategory(catId)) {
            if (!FeatureRegistry.available(f)) continue;
            if (tokens.length > 0) {
                String hay = ((f.title == null ? "" : f.title) + " " + (f.desc == null ? "" : f.desc) + " " + Loc.t(f.title) + " " + Loc.t(f.desc) + " " + f.id).toLowerCase(Locale.US);
                boolean ok = true;
                for (String t : tokens) if (!t.isEmpty() && !hay.contains(t)) { ok = false; break; }
                if (!ok) continue;
            }
            rows.put(featureItem(f, route));
        }
        if (rows.length() == 0) rows.put(item("No matching features", "Clear the search to see this category", null, null));
        int[] cc = FeatureRegistry.categoryCounts(catId);
        sections.put(section((cat == null ? title : cat.blurb) + " · " + cc[0] + "/" + cc[1], rows));
        page.put("sections", sections);
        return page;
    }

    private static JSONObject buildDetail(String id) throws Exception {
        FeatureRegistry.Feature f = FeatureRegistry.byId(id);
        if (f == null) {
            JSONObject page = basePage("Feature");
            JSONArray sections = new JSONArray();
            JSONArray rows = new JSONArray();
            rows.put(item("Feature not found", id, null, null));
            sections.put(section(null, rows));
            page.put("sections", sections);
            return page;
        }
        JSONObject page = basePage(f.title);
        JSONObject hero = new JSONObject();
        hero.put("title", f.title);
        hero.put("subtitle", f.desc == null ? "" : f.desc);
        page.put("hero", hero);
        JSONArray sections = new JSONArray();
        JSONArray state = new JSONArray();
        String returnRoute = "detail:" + f.id;
        if (f.kind == FeatureRegistry.KIND_CHOICE && f.options != null && f.values != null) {
            int current = PresetStore.readValue(f);
            for (int i = 0; i < f.options.length && i < f.values.length; i++) {
                JSONObject row = item(f.options[i], "", "nav", "setchoice|" + f.id + "|" + returnRoute + "|" + i);
                if (f.values[i] == current) row.put("value", "Current");
                state.put(row);
            }
        } else {
            JSONObject row = item(f.kind == FeatureRegistry.KIND_STEALTH ? "Stealth mode" : f.title,
                    "Tap to " + (FeatureRegistry.isOn(f) ? "disable" : "enable"), "toggle", "toggle|" + returnRoute + "|" + f.id);
            row.put("on", FeatureRegistry.isOn(f));
            state.put(row);
        }
        sections.put(section("STATE", state));

        JSONArray info = new JSONArray();
        FeatureRegistry.Category cat = FeatureRegistry.category(f.category);
        info.put(item("Category", cat == null ? f.category : cat.title, null, null));
        info.put(item("Kind", f.kind == FeatureRegistry.KIND_CHOICE ? "Choice" : (f.kind == FeatureRegistry.KIND_STEALTH ? "Stealth toggle" : "Switch"), null, null));
        if (f.tag != null && !f.tag.isEmpty()) info.put(item("Tag", f.tag, null, null));
        info.put(item("Key", f.kind == FeatureRegistry.KIND_STEALTH ? "stealth group (4 keys)" : String.valueOf(f.prefKey), null, null));
        sections.put(section("DETAILS", info));
        page.put("sections", sections);
        return page;
    }

    private static JSONObject buildStyle() throws Exception {
        JSONObject page = basePage("Extensions & Styling");
        JSONObject hero = new JSONObject();
        hero.put("title", Loc.t("Extensions & Styling"));
        hero.put("subtitle", Loc.t("Theme, icon treatment and interface appearance"));
        page.put("hero", hero);
        JSONArray sections = new JSONArray();
        JSONArray rows = new JSONArray();
        for (FeatureRegistry.Feature f : FeatureRegistry.byCategory("look")) {
            if (FeatureRegistry.available(f)) rows.put(featureItem(f, "style"));
        }
        sections.put(section("APPEARANCE", rows));
        JSONArray more = new JSONArray();
        more.put(item("Open full appearance editor", "Native styling and interface editor controls", "nav", "action|native_panel|style"));
        sections.put(section("MORE", more));
        page.put("sections", sections);
        return page;
    }

    private static JSONObject buildAbout() throws Exception {
        JSONObject page = basePage("About & Troubleshooting");
        JSONObject hero = new JSONObject();
        hero.put("title", Loc.t("SnapTweaks 3.36.0"));
        hero.put("subtitle", "Snapchat 14.37.0.56 · com.snapchat.android");
        page.put("hero", hero);
        JSONArray sections = new JSONArray();
        JSONArray info = new JSONArray();
        info.put(item("Version", "3.36.0 · ChapChap build", null, null));
        info.put(item("Registry inventory", "409 keys · 397 switches (152 + stealth) · 12 choices/65 options · 244 rules", null, null));
        info.put(item("Section 6A proposals", "72/72 live-verified (BC01–BC64, CC01–CC08)", null, null));
        info.put(item("Compatibility", "Snapchat 14.33.1.0 · com.snapchat.android · Morphe · no root", null, null));
        sections.put(section("DIAGNOSTICS", info));
        JSONArray actions = new JSONArray();
        actions.put(item("Backup, import preview & redacted diagnostics", "Open Settings backup JSON, import preview, diagnostics and recovery", "nav", "action|native_panel|about"));
        actions.put(item("Recovery & maintenance", "Message vault recovery, cache, battery and settings reset", "nav", "action|native_panel|tools"));
        sections.put(section("ACTIONS", actions));
        page.put("sections", sections);
        return page;
    }

    private static JSONObject buildDeletedSettings() throws Exception {
        JSONObject page = basePage("Deleted Chats & Snaps");
        JSONObject hero = new JSONObject();
        hero.put("title", Loc.t("Deleted Chats & Snaps"));
        hero.put("subtitle", Loc.t("Inline deletion rows, edit history, saved copies and highlight style"));
        page.put("hero", hero);
        JSONArray sections = new JSONArray();
        JSONArray rows = new JSONArray();
        List<FeatureRegistry.Feature> matches = filterFeatures("deleted");
        for (FeatureRegistry.Feature f : matches) {
            if (f.kind == FeatureRegistry.KIND_CHOICE) continue;
            rows.put(featureItem(f, "deleted_settings"));
        }
        for (FeatureRegistry.Feature f : filteredEdit()) {
            rows.put(featureItem(f, "deleted_settings"));
        }
        sections.put(section("DELETED & EDIT SETTINGS", rows));
        JSONArray more = new JSONArray();
        more.put(item("Open full Deleted Chats & Snaps settings", "Highlight style, tint, brightness, bar widths and edit-history controls", "nav", "action|native_panel|deleted_settings"));
        sections.put(section("MORE", more));
        page.put("sections", sections);
        return page;
    }

    private static List<FeatureRegistry.Feature> filteredEdit() {
        List<FeatureRegistry.Feature> out = new ArrayList<>();
        for (FeatureRegistry.Feature f : FeatureRegistry.features()) {
            if (!FeatureRegistry.available(f)) continue;
            String id = f.id == null ? "" : f.id.toLowerCase(Locale.US);
            String title = f.title == null ? "" : f.title.toLowerCase(Locale.US);
            if (id.contains("edit") && !out.contains(f)) out.add(f);
            else if (title.contains("edit") && !out.contains(f)) out.add(f);
        }
        return out;
    }

    private static JSONObject buildQuickJump() throws Exception {
        JSONObject page = basePage("Quick Jump");
        JSONArray sections = new JSONArray();
        JSONArray routes = new JSONArray();
        routes.put(item("SnapTweaks Hub", "Version, active count, shortcuts and tools", "nav", "route|home"));
        routes.put(item("Features & Patches", "Search, filters and categories", "nav", "route|features"));
        routes.put(item("Extensions & Styling", "Theme, icon treatment and appearance", "nav", "route|style"));
        routes.put(item("About & Troubleshooting", "Version, compatibility, diagnostics, recovery", "nav", "route|about"));
        routes.put(item("Friend notes", "Local per-friend notes", "nav", "route|detail:friend_notes"));
        routes.put(item("Deleted Chats & Snaps", "Deleted rows and edit history", "nav", "route|deleted_settings"));
        sections.put(section("TOOLS & ROUTES", routes));
        page.put("sections", sections);
        return page;
    }

    private static JSONObject buildPresets() throws Exception {
        JSONObject page = basePage("Quick Presets");
        JSONArray sections = new JSONArray();
        JSONArray rows = new JSONArray();
        List<PresetStore.Preset> presets = new ArrayList<>();
        try { presets.addAll(PresetStore.builtins()); } catch (Throwable ignored) {}
        try { presets.addAll(PresetStore.customPresets()); } catch (Throwable ignored) {}
        for (PresetStore.Preset p : presets) {
            rows.put(item(p.title, p.desc, "nav", "applypreset|" + p.id + "|presets"));
        }
        if (rows.length() == 0) rows.put(item("No presets available", "Create presets from the native Presets screen", "nav", "action|native_panel|presets"));
        sections.put(section("PRESETS", rows));
        JSONArray more = new JSONArray();
        more.put(item("Open native Presets editor", "Save current settings as a preset, undo and delete custom presets", "nav", "action|native_panel|presets"));
        sections.put(section("MORE", more));
        page.put("sections", sections);
        return page;
    }
}
