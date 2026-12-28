package dev.jason.gboardpatches.extension.secondtoolbar;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import java.lang.reflect.Method;
import java.util.*;
import dev.jason.gboardpatches.extension.accesspoint.GboardAccessPointContributionsRuntime;
import dev.jason.gboardpatches.extension.accesspointvisibility.GboardAccessPointVisibilityRuntime;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardAccessPointCatalogBinding.DiscoveredAccessPoint;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarConfig.CatalogEntry;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarRuntime.*;
import dev.jason.gboardpatches.extension.settings.*;

/** In-process lifecycle and Access Point catalog/dispatch bridge for the persistent Second Toolbar Row. */
public final class GboardSecondToolbarLifecycleRuntime {
    private static final String TAG = "GboardPatches";
    private static volatile GboardAccessPointCatalogBinding catalogBinding;
    private static volatile ClassLoader catalogBindingLoader;
    private static volatile String lastSyncedCatalogFingerprint = "", lastSyncedCatalogJson = "";

    private static final ToolbarHost TOOLBAR_HOST = new ToolbarHost() {
        @Override public ToolbarState loadState(Context context) {
            try {
                if (!isSecondToolbarEnabled(context)) return new ToolbarState(false, true, false, Collections.emptyList());
                SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
                if (prefs == null) return new ToolbarState(false, true, false, Collections.emptyList());
                GboardSecondToolbarSettings.Snapshot s = GboardSecondToolbarSettings.readRuntime(prefs, null);
                if (!s.enabled || s.selectedTokens.isEmpty()) {
                    return new ToolbarState(false, s.positionAbove, s.alignment, s.visibleCount, s.iconScalePercent, s.rowHeightPercent, false, 0, Collections.emptyList());
                }
                List<String> visibleTokens = visibleTokens(prefs, s.selectedTokens);
                if (visibleTokens.isEmpty()) {
                    return new ToolbarState(false, s.positionAbove, s.alignment, s.visibleCount, s.iconScalePercent, s.rowHeightPercent, false, 0, Collections.emptyList());
                }
                Object controller = GboardAccessPointContributionsRuntime.activeController();
                GboardAccessPointCatalogBinding binding = resolveCatalogBinding(controller);
                if (controller == null || binding == null) {
                    return new ToolbarState(true, s.positionAbove, s.alignment, s.visibleCount, s.iconScalePercent, s.rowHeightPercent, false, visibleTokens.size(), Collections.emptyList());
                }
                List<ToolbarButton> buttons = new ArrayList<>(visibleTokens.size());
                for (String token : visibleTokens) {
                    DiscoveredAccessPoint ap = binding.findAccessPoint(controller, context, token);
                    if (ap != null) buttons.add(new ToolbarButton(ap.token, ap.label, ap.drawable, ap.disabled));
                    else if ("rambler_voice_translate".equals(token)) buttons.add(new ToolbarButton(token, "Voice Translate", null, false));
                    else if ("rambler_bangla_ai".equals(token)) buttons.add(new ToolbarButton(token, "Bangla AI", null, false));
                }
                return new ToolbarState(true, s.positionAbove, s.alignment, s.visibleCount, s.iconScalePercent, s.rowHeightPercent,
                        !buttons.isEmpty() || binding.hasCatalogEntries(controller), visibleTokens.size(), buttons);
            } catch (Throwable failure) {
                logWarningSafely("Failed to load Second Toolbar state", failure);
                return new ToolbarState(false, true, false, Collections.emptyList());
            }
        }

        @Override public boolean triggerButton(InputMethodService service, String token) {
            try {
                if (service == null) return false;
                if ("rambler_voice_translate".equals(token) && toggleRamblerSheet("dev.abotmaker.ramblerenhancements.RamblerVoiceTranslateSheet", service)) return true;
                if ("rambler_bangla_ai".equals(token) && toggleRamblerSheet("dev.abotmaker.ramblerenhancements.RamblerBanglaAiSheet", service)) return true;
                Object controller = GboardAccessPointContributionsRuntime.activeController();
                GboardAccessPointCatalogBinding binding = resolveCatalogBinding(controller);
                return controller != null && binding != null && binding.triggerAccessPoint(controller, service, token);
            } catch (Throwable failure) {
                logWarningSafely("Failed to trigger Second Toolbar button: " + token, failure);
                return false;
            }
        }

        @Override public void setEnabled(Context context, boolean enabled) {
            try { if (context != null) GboardSecondToolbarSettings.applyEnabledFromKeyboard(context, enabled); }
            catch (Throwable failure) { logWarningSafely("Failed to persist Second Toolbar toggle", failure); }
        }

        @Override public void saveToolbarOrder(Context context, List<String> visibleOrder) {
            try { persistVisibleOrder(context, visibleOrder); }
            catch (Throwable failure) { logWarningSafely("Failed to persist Second Toolbar order", failure); }
        }

        @Override public boolean addToolbarToken(Context context, String token, int visibleInsertIndex) {
            return persistPlacedToken(context, token, visibleInsertIndex);
        }

        @Override public boolean removeToolbarToken(Context context, String token) {
            return persistRemovedToken(context, token);
        }

        @Override public void maybeSyncCatalog(Context context) {
            try {
                if (!isSecondToolbarEnabled(context)) return;
                Object controller = GboardAccessPointContributionsRuntime.activeController();
                GboardAccessPointCatalogBinding binding = resolveCatalogBinding(controller);
                if (controller == null || binding == null) return;
                String fingerprint = binding.catalogTokenFingerprint(controller);
                if (fingerprint.isEmpty() || fingerprint.equals(lastSyncedCatalogFingerprint)) return;
                List<DiscoveredAccessPoint> discovered = binding.snapshotCatalog(controller, context);
                if (discovered.isEmpty()) return;
                discovered.sort(Comparator.comparing(item -> item.label, String.CASE_INSENSITIVE_ORDER));
                List<CatalogEntry> entries = new ArrayList<>(discovered.size());
                for (DiscoveredAccessPoint item : discovered) {
                    if (!GboardSecondToolbarConfig.TOOLBAR_TOGGLE_TOKEN.equals(item.token)) entries.add(new CatalogEntry(item.token, item.label, item.iconResId, item.iconResName, item.labelResId));
                }
                String serialized = GboardSecondToolbarConfig.serializeCatalogJson(entries);
                if (serialized.equals(lastSyncedCatalogJson)) { lastSyncedCatalogFingerprint = fingerprint; return; }
                if (GboardSecondToolbarSettings.writeDiscoveredCatalogJson(context, serialized)) { lastSyncedCatalogJson = serialized; lastSyncedCatalogFingerprint = fingerprint; }
            } catch (Throwable failure) { logWarningSafely("Failed to sync Second Toolbar catalog", failure); }
        }
    };

    private GboardSecondToolbarLifecycleRuntime() {}

    static List<String> visibleTokens(SharedPreferences prefs, List<String> selectedTokens) {
        if (selectedTokens == null || selectedTokens.isEmpty()) return Collections.emptyList();
        Set<String> hiddenTokens = GboardAccessPointVisibilityRuntime.readHidden(prefs);
        List<String> visible = new ArrayList<>(selectedTokens.size());
        for (String token : selectedTokens) if (!hiddenTokens.contains(token)) visible.add(token);
        return visible;
    }

    /**
     * Applies a new order for the visible row while leaving hidden selected tokens in their
     * existing slots, so hiding a button never drops it from the saved selection.
     */
    static boolean persistVisibleOrder(Context context, List<String> visibleOrder) {
        if (context == null || visibleOrder == null) return false;
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            if (prefs == null) return false;
            GboardSecondToolbarSettings.Snapshot snapshot = GboardSecondToolbarSettings.readRuntime(prefs, null);
            List<String> selected = new ArrayList<>(snapshot.selectedTokens);
            List<String> visible = visibleTokens(prefs, selected);
            if (visible.size() < 2 || visible.size() != visibleOrder.size()) return false;
            Set<String> visibleSet = new LinkedHashSet<>(visible);
            Set<String> orderSet = new LinkedHashSet<>(visibleOrder);
            if (visibleSet.size() != visible.size() || orderSet.size() != visibleOrder.size()
                    || !visibleSet.equals(orderSet)) return false;
            int next = 0;
            for (int i = 0; i < selected.size(); i++) {
                if (visibleSet.contains(selected.get(i))) selected.set(i, visibleOrder.get(next++));
            }
            return GboardSecondToolbarSettings.writeSelectedTokens(context, selected);
        } catch (Throwable ignored) { return false; }
    }

    /** Places a natively dragged access point at the visible drop position without disturbing hidden tokens. */
    static boolean persistPlacedToken(Context context, String rawToken, int visibleInsertIndex) {
        if (context == null) return false;
        try {
            String token = GboardSecondToolbarConfig.normalizeToken(rawToken);
            if (token.isEmpty()) return false;
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            if (prefs == null) return false;
            GboardSecondToolbarSettings.Snapshot snapshot = GboardSecondToolbarSettings.readRuntime(prefs, null);
            List<String> selected = new ArrayList<>(snapshot.selectedTokens);
            List<String> visibleBefore = visibleTokens(prefs, selected);
            int existingVisibleIndex = visibleBefore.indexOf(token);
            boolean alreadySelected = selected.remove(token);
            if (!alreadySelected && selected.size() >= GboardSecondToolbarConfig.MAX_SELECTED_TOKENS) return false;
            int insertIndex = visibleInsertIndex;
            if (alreadySelected && existingVisibleIndex >= 0 && insertIndex > existingVisibleIndex) insertIndex--;
            List<String> visible = visibleTokens(prefs, selected);
            insertIndex = Math.max(0, Math.min(insertIndex, visible.size()));
            int selectedInsert = insertIndex < visible.size() ? selected.indexOf(visible.get(insertIndex)) : selected.size();
            if (selectedInsert < 0) selectedInsert = selected.size();
            selected.add(selectedInsert, token);
            return GboardSecondToolbarSettings.writeSelectedTokens(context, selected);
        } catch (Throwable ignored) { return false; }
    }

    static boolean persistRemovedToken(Context context, String rawToken) {
        if (context == null) return false;
        try {
            String token = GboardSecondToolbarConfig.normalizeToken(rawToken);
            if (token.isEmpty()) return false;
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            if (prefs == null) return false;
            GboardSecondToolbarSettings.Snapshot snapshot = GboardSecondToolbarSettings.readRuntime(prefs, null);
            List<String> selected = new ArrayList<>(snapshot.selectedTokens);
            if (!selected.remove(token)) return false;
            return GboardSecondToolbarSettings.writeSelectedTokens(context, selected);
        } catch (Throwable ignored) { return false; }
    }

    public static void ensureToolbarHostInstalled() {
        try { GboardSecondToolbarRuntime.setToolbarHost(TOOLBAR_HOST); } catch (Throwable failure) { logWarningSafely("Failed to install Second Toolbar host", failure); }
    }

    public static boolean isToolbarToggleEnabled(Context context) {
        try {
            if (!isSecondToolbarEnabled(context)) return false;
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            return prefs != null && GboardSecondToolbarSettings.readToolbarToggleEnabled(prefs);
        } catch (Throwable failure) { logWarningSafely("Failed to read Second Toolbar toggle preference", failure); return false; }
    }

    public static void start(Object service) {
        try { ensureToolbarHostInstalled(); GboardSecondToolbarRuntime.onInputViewStarted(service); } catch (Throwable failure) { logWarningSafely("Second Toolbar start hook failed", failure); }
    }

    public static void end() {
        try { GboardSecondToolbarRuntime.onSessionEnded(); } catch (Throwable failure) { logWarningSafely("Second Toolbar end hook failed", failure); }
    }

    private static boolean isSecondToolbarEnabled(Context context) {
        return context != null && GboardPatchesFeatureAvailability.hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_SECOND_TOOLBAR);
    }

    private static boolean toggleRamblerSheet(String className, InputMethodService service) {
        try {
            Class<?> cls = GboardReflect.classOrNull(className, service.getClassLoader());
            Method m = cls == null ? null : GboardReflect.findMethod(cls, "toggleFromSecondToolbar", InputMethodService.class);
            return m != null && Boolean.TRUE.equals(m.invoke(null, service));
        } catch (Throwable ignored) { return false; }
    }

    private static synchronized GboardAccessPointCatalogBinding resolveCatalogBinding(Object controller) {
        if (controller == null) return catalogBinding;
        ClassLoader loader = controller.getClass().getClassLoader();
        if (loader == null) return null;
        if (catalogBinding != null && catalogBindingLoader == loader) return catalogBinding;
        try {
            catalogBinding = GboardAccessPointCatalogBinding.resolve(loader);
            catalogBindingLoader = loader;
            return catalogBinding;
        } catch (Throwable failure) { logWarningSafely("Failed to resolve Access Point catalog binding", failure); return null; }
    }

    private static void logWarningSafely(String message, Throwable failure) {
        try { Log.w(TAG, message, failure); } catch (Throwable ignored) {}
    }
}
