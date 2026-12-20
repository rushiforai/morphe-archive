package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.graphics.drawable.Icon;
import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Draggable tools-menu Access Point that opens the floating snippets & scripts panel. */
public final class GboardTopRowPanelAccessPointContribution {
    public static final String TOKEN = "custom_top_row_panel";
    static final String ENGLISH_LABEL = "Snippets & Scripts";
    static final String ENGLISH_CLOSE = "Close";
    public static final GboardTopRowPanelAccessPointContribution INSTANCE = new GboardTopRowPanelAccessPointContribution();

    private static volatile Handles handles;

    private GboardTopRowPanelAccessPointContribution() {}

    public Object extendOrderCatalog(Context context, Object original) {
        try {
            if (!(original instanceof Collection<?> stock)) return original;
            GboardTopRowSwipeSettings.RuntimeSettings snapshot = GboardTopRowPanelRuntime.readActiveRuntimeSettings(context);
            if (snapshot == null) return original;
            List<String> result = copyStrings(stock);
            boolean changed = false;
            if (snapshot.toolbarPanelEnabled && !result.contains(TOKEN)) { result.add(TOKEN); changed = true; }
            if (snapshot.actions != null) {
                for (GboardTopRowSwipeSettings.SlotText action : snapshot.actions) {
                    if (action == null || !action.showInToolbar) continue;
                    String actionToken = GboardSnippetToolbarIcons.actionTokenForId(action.id);
                    if (actionToken != null && !result.contains(actionToken)) { result.add(actionToken); changed = true; }
                }
            }
            if (!changed) return original;
            prepare(context.getClassLoader());
            Method copy = Class.forName("wpa", false, original.getClass().getClassLoader()).getDeclaredMethod("n", Collection.class);
            copy.setAccessible(true);
            return copy.invoke(null, result);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static synchronized void prepare(ClassLoader loader) throws ReflectiveOperationException {
        if (handles == null || handles.loader != loader) handles = new Handles(loader);
    }

    public void register(Object controller, Context context) throws Throwable {
        if (controller == null || context == null) return;
        GboardTopRowSwipeSettings.RuntimeSettings snapshot = GboardTopRowPanelRuntime.readActiveRuntimeSettings(context);
        if (snapshot == null) return;
        prepare(controller.getClass().getClassLoader());
        Handles activeHandles = handles;
        if (snapshot.toolbarPanelEnabled) {
            try {
                Icon icon = GboardTopRowPanelIcon.createIcon(context);
                if (icon != null) {
                    String label = label(context);
                    activeHandles.register(controller, TOKEN, icon, label, new TogglePanelAction(
                            context, label, closeLabel(context), pinLabel(context), settingsLabel(context), undoLabel(context)));
                }
            } catch (Throwable ignored) {}
        }
        if (snapshot.actions == null) return;
        for (GboardTopRowSwipeSettings.SlotText action : snapshot.actions) {
            if (action == null || !action.showInToolbar) continue;
            try {
                String actionToken = GboardSnippetToolbarIcons.actionTokenForId(action.id);
                Icon actionIcon = actionToken != null ? GboardSnippetToolbarIcons.createIcon(
                        context, action.toolbarIcon, action.toolbarLabel, action.displayText, action.isJavaScript) : null;
                if (actionToken == null || actionIcon == null) continue;
                String displayLabel = action.displayText != null && !action.displayText.trim().isEmpty()
                        ? action.displayText.trim() : action.id;
                activeHandles.register(controller, actionToken, actionIcon, displayLabel, new ExecutePinnedAction(context, action.id));
            } catch (Throwable ignored) {}
        }
    }

    static String label(Context c) { return GboardSettingsText.packagedOrDefault(c, R.string.gboard_patches_top_row_ap_label, ENGLISH_LABEL); }
    static String closeLabel(Context c) { return GboardSettingsText.packagedOrDefault(c, R.string.gboard_patches_dialog_close, ENGLISH_CLOSE); }
    static String pinLabel(Context c) { return GboardSettingsText.packagedOrDefault(c, R.string.gboard_patches_top_row_panel_pin_cd, "Keep panel open"); }
    static String settingsLabel(Context c) { return GboardSettingsText.packagedOrDefault(c, R.string.gboard_patches_top_row_panel_settings_cd, "Open settings"); }
    static String undoLabel(Context c) { return GboardSettingsText.packagedOrDefault(c, R.string.gboard_patches_top_row_panel_undo_cd, "Undo last script"); }

    static List<String> appendToken(Collection<?> stock) {
        List<String> result = copyStrings(stock);
        if (!result.contains(TOKEN)) result.add(TOKEN);
        return result;
    }

    private static List<String> copyStrings(Collection<?> values) {
        List<String> result = new ArrayList<>();
        if (values != null) for (Object v : values) if (v instanceof String s && !result.contains(s)) result.add(s);
        return result;
    }

    private static final class TogglePanelAction implements Runnable {
        private final WeakReference<Context> contextReference;
        private final String panelTitle, closeDescription, pinDescription, settingsDescription, undoDescription;

        private TogglePanelAction(Context c, String title, String close, String pin, String settings, String undo) {
            Context stable = c != null && c.getApplicationContext() != null ? c.getApplicationContext() : c;
            this.contextReference = new WeakReference<>(stable);
            this.panelTitle = title; this.closeDescription = close; this.pinDescription = pin;
            this.settingsDescription = settings; this.undoDescription = undo;
        }

        @Override
        public void run() {
            try {
                Context context = contextReference.get();
                if (context == null) context = GboardTopRowFloatingPanelRuntime.activeInputMethodService();
                if (!GboardTopRowPanelRuntime.isToolbarPanelEnabled(context)) {
                    GboardTopRowFloatingPanelRuntime.dismiss();
                    return;
                }
                GboardTopRowPanelRuntime.ensurePanelHostInstalled();
                GboardTopRowFloatingPanelRuntime.toggle(context, panelTitle, closeDescription, pinDescription, settingsDescription, undoDescription);
            } catch (Throwable ignored) {}
        }
    }

    private static final class ExecutePinnedAction implements Runnable {
        private final WeakReference<Context> rawContextReference, appContextReference;
        private final String actionId;

        private ExecutePinnedAction(Context c, String actionId) {
            this.rawContextReference = new WeakReference<>(c);
            Context app = c != null ? c.getApplicationContext() : null;
            this.appContextReference = new WeakReference<>(app != null ? app : c);
            this.actionId = actionId;
        }

        @Override
        public void run() {
            try {
                InputMethodService svc = GboardTopRowFloatingPanelRuntime.activeInputMethodService();
                if (svc == null) svc = GboardTopRowUi.unwrapContext(rawContextReference.get(), InputMethodService.class);
                if (svc == null) return;
                Context stored = appContextReference.get(), eff = stored != null ? stored : svc;
                GboardTopRowSwipeSettings.RuntimeSettings snap = GboardTopRowPanelRuntime.readActiveRuntimeSettings(eff);
                if (snap == null || snap.actions == null) return;
                for (int i = 0; i < snap.actions.size(); i++) {
                    GboardTopRowSwipeSettings.SlotText slot = snap.actions.get(i);
                    if (slot == null || !actionId.equals(slot.id)) continue;
                    if (!slot.showInToolbar) return;
                    if (slot.isJavaScript) {
                        GboardQuickJsFeature.consumePanelScript(eff, svc,
                                new GboardQuickJsFeature.QuickJsSlotConfig(i, slot.scriptText, slot.timeoutMs, slot.autoUseAllInput));
                    } else {
                        InputConnection ic = svc.getCurrentInputConnection();
                        if (ic != null && slot.commitText != null && !slot.commitText.isEmpty()) ic.commitText(slot.commitText, 1);
                    }
                    return;
                }
            } catch (Throwable ignored) {}
        }
    }

    static final class Handles {
        final ClassLoader loader;
        final Method factory, token, icon, runnable, build, register;
        final Field iconObject, title;

        Handles(ClassLoader loader) throws ReflectiveOperationException {
            this.loader = loader;
            Class<?> descriptor = Class.forName("mtr", false, loader);
            Class<?> builder = Class.forName("mtm", false, loader);
            Class<?> controller = Class.forName("mwv", false, loader);
            factory = method(descriptor, "c", builder, true);
            token = method(builder, "l", void.class, false, String.class);
            icon = method(builder, "i", void.class, false, int.class);
            runnable = method(builder, "q", void.class, false, Runnable.class);
            build = method(builder, "a", descriptor, false);
            register = method(controller, "g", void.class, false, descriptor, boolean.class);
            iconObject = field(builder, "c", Icon.class);
            title = field(builder, "d", String.class);
        }

        void register(Object controller, String tokenVal, Icon img, String text, Runnable cb) throws ReflectiveOperationException {
            Object builder = factory.invoke(null);
            token.invoke(builder, tokenVal); icon.invoke(builder, 0);
            iconObject.set(builder, img); title.set(builder, text);
            runnable.invoke(builder, cb);
            register.invoke(controller, build.invoke(builder), false);
        }

        private static Field field(Class<?> o, String name, Class<?> type) throws ReflectiveOperationException {
            Field f = o.getDeclaredField(name);
            if (f.getType() != type || Modifier.isStatic(f.getModifiers())) throw new NoSuchFieldException(name);
            f.setAccessible(true);
            return f;
        }

        private static Method method(Class<?> o, String name, Class<?> ret, boolean isStatic, Class<?>... args)
                throws ReflectiveOperationException {
            Method m = o.getDeclaredMethod(name, args);
            if (m.getReturnType() != ret || Modifier.isStatic(m.getModifiers()) != isStatic) throw new NoSuchMethodException(name);
            m.setAccessible(true);
            return m;
        }
    }
}
