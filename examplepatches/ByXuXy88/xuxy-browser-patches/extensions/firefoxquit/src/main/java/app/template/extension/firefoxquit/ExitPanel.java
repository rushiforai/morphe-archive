package app.template.extension.firefoxquit;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.functions.Function0;

/** Adds confirmation without changing Firefox's own destructive settings. */
public final class ExitPanel {
    private static final String TAG = "MorpheExitPanel";
    private static final String PREFS = "morphe_firefox_exit_choices";
    private static final String MASK = "mask";
    private static final String TYPE =
            "org.mozilla.fenix.settings.deletebrowsingdata.DeleteBrowsingDataOnQuitType";
    private static final String EVENT = "mozilla.components.compose.menu.store.MenuEvent";
    private static final String FENIX = "org.mozilla.fenix.";
    private static final String NAV = "androidx.navigation.NavController";
    private static final String DIRECTIONS = "androidx.navigation.NavDirections";
    private static final String ACCESS = FENIX + "components.menu.MenuAccessPoint";
    private static final String HOST = "org.mozilla.fenix.components.menu.DefaultMenuHost";
    private static final String[] KEYS = {
            "HISTORY", "TABS", "COOKIES", "CACHE", "PERMISSIONS", "DOWNLOADS"
    };
    private static final int ALL = (1 << KEYS.length) - 1;
    private static final String[] ES = {
            "Historial y búsquedas", "Pestañas abiertas", "Cookies y datos de sitios",
            "Imágenes y archivos en caché", "Permisos de sitios", "Historial de descargas"
    };
    private static final String[] EN = {
            "Browsing and search history", "Open tabs", "Cookies and site data",
            "Cached images and files", "Site permissions", "Download history"
    };

    private static WeakReference<Activity> activity = new WeakReference<>(null);
    private static WeakReference<Dialog> panel = new WeakReference<>(null);
    private static final Handler ui = new Handler(Looper.getMainLooper());
    private static ToolbarRequest toolbarRequest;
    private static final ThreadLocal<Armed> approved = new ThreadLocal<>();

    private ExitPanel() {}
    public static void bind(Activity current) {
        activity = new WeakReference<>(current);
    }

    /** Queried by the toolbar editor only when this patch is installed and bound. */
    public static boolean toolbarAvailable(Activity host) {
        return host != null && host == activity.get() && !host.isFinishing() && !host.isDestroyed();
    }

    /**
     * Ask Firefox to create its real menu provider, then use the same confirmation panel as the
     * stock Quit item. Creation/navigation never runs a deletion. Any missing anchor fails closed.
     */
    public static void openFromToolbar(Activity host, Object nav, boolean home) {
        if (!toolbarAvailable(host) || nav == null || toolbarRequest != null) return;
        Dialog shown = panel.get();
        if (shown != null && shown.isShowing()) return;
        try {
            ClassLoader l = host.getClassLoader();
            Class<?> navClass = l.loadClass(NAV);
            Class<?> access = l.loadClass(ACCESS);
            Object source = access.getField(home ? "Home" : "Browser").get(null);
            String direction = home ? "home.HomeFragmentDirections$ActionHomeFragmentToMenuFragment"
                : "browser.BrowserFragmentDirections$ActionBrowserFragmentToMenuFragment";
            Object args = l.loadClass(FENIX + direction).getConstructor(access).newInstance(source);
            Object menuHost = l.loadClass(HOST).getConstructor(navClass).newInstance(nav);
            ToolbarRequest request = new ToolbarRequest(host, menuHost);
            toolbarRequest = request;
            ui.postDelayed(() -> { if (toolbarRequest == request) toolbarRequest = null; }, 2500);
            navClass.getMethod("navigate", l.loadClass(DIRECTIONS)).invoke(nav, args);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            toolbarRequest = null;
            Log.w(TAG, "Could not open toolbar exit confirmation", error);
        }
    }

    /** Called after the real menu Quit provider has been completely initialized. */
    public static void onToolbarProviderReady(Object provider, Function0<?> quit) {
        ToolbarRequest request = toolbarRequest;
        if (request == null || request.queued || !toolbarAvailable(request.host) || quit == null) return;
        request.queued = true;
        ui.post(() -> {
            if (toolbarRequest != request) return;
            toolbarRequest = null;
            if (!toolbarAvailable(request.host)) return;
            try {
                Object event = request.host.getClassLoader().loadClass(
                    FENIX + "components.menu.store.MenuAction$DeleteBrowsingDataAndQuit").getField("INSTANCE").get(null);
                request.menu.getClass().getMethod("dismiss").invoke(request.menu);
                intercept(provider, event, request.menu, quit);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                Log.w(TAG, "Native toolbar exit confirmation could not be opened", error);
            }
        });
    }

    private static final class ToolbarRequest {
        final Activity host;
        final Object menu;
        boolean queued;
        ToolbarRequest(Activity host, Object menu) { this.host = host; this.menu = menu; }
    }

    /** Returns false only for our one synchronous re-entry into the stock coroutine launcher. */
    public static boolean intercept(Object provider, Object event, Object menu, Function0<?> quit) {
        Armed request = approved.get();
        if (request != null && request.provider == provider && request.event == event
                && request.menu == menu && request.quit == quit) return false;

        Activity current = activity.get();
        if (current == null || current.isFinishing() || current.isDestroyed()) {
            // Window already leaving: never fall through to automatic deletion.
            return true;
        }
        Dialog open = panel.get();
        if (open != null && open.isShowing()) return true;

        boolean spanish = "es".equals(current.getResources().getConfiguration().getLocales().get(0).getLanguage());
        SharedPreferences prefs = current.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        final int[] choices = {prefs.getInt(MASK, ALL) & ALL};
        String[] labels = spanish ? ES : EN;
        boolean[] checked = new boolean[KEYS.length];
        for (int i = 0; i < checked.length; i++) checked[i] = (choices[0] & (1 << i)) != 0;
        try {
            Dialog dialog = ExitSheet.create(current, spanish, labels, checked,
                (which, value) -> {
                    int bit = 1 << which;
                    choices[0] = value ? choices[0] | bit : choices[0] & ~bit;
                    prefs.edit().putInt(MASK, choices[0]).apply();
                }, () -> quit.invoke(), () -> {
                    if (choices[0] == 0) { quit.invoke(); return; }
                    runApproved(current, spanish, provider, event, menu, quit, choices[0]);
                });
            panel = new WeakReference<>(dialog);
            ExitSheet.show(dialog);
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not show exit confirmation", error);
            unavailable(current, spanish);
        }
        return true;
    }

    private static void runApproved(Activity current, boolean spanish, Object provider,
                                    Object event, Object menu, Function0<?> quit, int mask) {
        try {
            ClassLoader loader = provider.getClass().getClassLoader();
            Class<?> type = Class.forName(TYPE, false, loader);
            if (!type.isEnum()) throw new IllegalStateException("Firefox exit category type changed.");
            Object[] constants = type.getEnumConstants();
            ArrayList<Object> selected = new ArrayList<>();
            for (int i = 0; i < KEYS.length; i++) {
                if ((mask & (1 << i)) == 0) continue;
                Object found = null;
                for (Object candidate : constants) {
                    if (KEYS[i].equals(((Enum<?>) candidate).name())) {
                        found = candidate;
                        break;
                    }
                }
                if (found == null) throw new IllegalStateException("Missing Firefox deletion category.");
                selected.add(found);
            }
            Class<?> eventClass = Class.forName(EVENT, false, loader);
            Class<?> hostClass = Class.forName(HOST, false, loader);
            Method reenter = provider.getClass().getMethod("onEvent", eventClass, hostClass);
            Armed request = new Armed(provider, event, menu, quit, selected);
            approved.set(request);
            try {
                reenter.invoke(provider, event, menu);
            } finally {
                approved.remove();
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Firefox cleanup was not dispatched", error);
            unavailable(current, spanish);
        }
    }

    private static void unavailable(Activity activity, boolean spanish) {
        Toast.makeText(activity, spanish ? "No se pudo iniciar el borrado."
                                         : "Could not start data deletion.", Toast.LENGTH_LONG).show();
    }

    /** Wrap only the callback bound to the approved action; subsequent calls remain native. */
    public static Function0<?> decorate(Object provider, Function0<?> quit) {
        Armed request = approved.get();
        if (request == null || request.provider != provider || request.quit != quit) {
            return quit;
        }
        return new SelectedCompletion(quit, request.types);
    }

    /** Replaces exactly the controller's isEmpty check, keeping its coroutine and completion. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean isEmptyWithSelection(ArrayList nativeSelection, Object callback) {
        if (callback instanceof SelectedCompletion) {
            nativeSelection.clear();
            nativeSelection.addAll(((SelectedCompletion) callback).types);
        }
        return nativeSelection.isEmpty();
    }

    private static final class Armed {
        final Object provider, event, menu;
        final Function0<?> quit;
        final List<Object> types;
        Armed(Object provider, Object event, Object menu, Function0<?> quit, List<Object> types) {
            this.provider = provider;
            this.event = event;
            this.menu = menu;
            this.quit = quit;
            this.types = types;
        }
    }

    private static final class SelectedCompletion implements Function0<Object> {
        final Function0<?> quit;
        final List<Object> types;
        SelectedCompletion(Function0<?> quit, List<Object> types) {
            this.quit = quit;
            this.types = new ArrayList<>(types);
        }
        @Override public Object invoke() { return quit.invoke(); }
    }
}
