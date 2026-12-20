package dev.jason.gboardpatches.extension.editingaccesspoints;

import android.content.Context;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.Looper;
import android.view.inputmethod.InputConnection;
import java.lang.ref.WeakReference;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardEditingAccessPointsRuntime {
    private static final EditorActionSession SESSION = new EditorActionSession();
    private static WeakReference<InputMethodService> service = new WeakReference<>(null);
    private static EditorActionSession.Editor editor;

    private GboardEditingAccessPointsRuntime() {}

    public static boolean enabled(Context context, EditorAction action) {
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferences(context);
            return GboardEditingAccessPointsSettings.read(prefs, GboardEditingAccessPointsSettings.ENABLED)
                    && GboardEditingAccessPointsSettings.read(prefs, GboardEditingAccessPointsSettings.key(action));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void start(Object receiver) {
        end();
        try {
            if (receiver instanceof InputMethodService ime) {
                service = new WeakReference<>(ime);
                WeakReference<InputMethodService> ref = service;
                editor = new EditorActionSession.Editor() {
                    @Override public InputConnection connection() { InputMethodService c = ref.get(); return c == null ? null : c.getCurrentInputConnection(); }
                    @Override public InputMethodService inputMethodService() { return ref.get(); }
                };
                SESSION.begin(editor);
            }
        } catch (Throwable ignored) {
            end();
        }
    }

    public static void end() { SESSION.end(); service.clear(); editor = null; }

    public static void click(EditorAction action) {
        try {
            if (Looper.myLooper() == Looper.getMainLooper() && enabled(service.get(), action)) {
                boolean selectAll = GboardPatchesSettings.readRuntimeSetting(service.get(),
                        p -> GboardEditingAccessPointsSettings.read(p, GboardEditingAccessPointsSettings.SELECT_ALL_WHEN_UNSELECTED), false);
                SESSION.execute(action, selectAll);
            }
        } catch (Throwable ignored) {}
    }
}
