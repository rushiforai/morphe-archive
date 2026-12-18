package app.morphe.extension.pixellauncher;

import android.app.ActivityOptions;
import android.app.Application;
import android.content.ContentResolver;
import android.content.Context;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;
import android.util.AttributeSet;
import android.os.Looper;
import android.os.Handler;
import android.content.SharedPreferences;
import android.content.DialogInterface;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.provider.Settings;
import android.view.SurfaceControl;
import android.util.Log;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executor;
import org.lsposed.hiddenapibypass.HiddenApiBypass;

/* JADX INFO: loaded from: C:\Users\Wagg13\AppData\Local\Temp\opencode\mpp-extract\extensions_extension.mpe */
public final class CompatShim {
    private static final Set<String> LOGGED = Collections.synchronizedSet(new HashSet());
    private static final String PERMISSION_REMOTE_ANIMATIONS = "android.permission.CONTROL_REMOTE_APP_TRANSITION_ANIMATIONS";
    private static final String TAG = "PixelLauncherCompat";
    private static volatile boolean initialised;
    private static volatile Boolean remoteAnimationsAllowed;

    private CompatShim() {
    }

    public static void init() {
        if (initialised) {
            return;
        }
        initialised = true;
        try {
            Log.i(TAG, "hidden API exemptions ".concat(HiddenApiBypass.addHiddenApiExemptions("L") ? "applied" : "refused by the runtime"));
        } catch (Throwable th) {
            Log.w(TAG, "could not lift hidden API restrictions", th);
        }
    }

    // ── DeviceConfig ──────────────────────────────────────────────────────

    public static boolean deviceConfigGetBoolean(String str, String str2, boolean z) {
        try {
            return ((Boolean) deviceConfigClass().getMethod("getBoolean", String.class, String.class, Boolean.TYPE).invoke(null, str, str2, Boolean.valueOf(z))).booleanValue();
        } catch (Throwable th) {
            logOnce("DeviceConfig.getBoolean", th);
            return z;
        }
    }

    public static int deviceConfigGetInt(String str, String str2, int i) {
        try {
            return ((Integer) deviceConfigClass().getMethod("getInt", String.class, String.class, Integer.TYPE).invoke(null, str, str2, Integer.valueOf(i))).intValue();
        } catch (Throwable th) {
            logOnce("DeviceConfig.getInt", th);
            return i;
        }
    }

    public static void deviceConfigAddListener(String str, Executor executor, Object obj) {
        try {
            deviceConfigClass().getMethod("addOnPropertiesChangedListener", String.class, Executor.class, Class.forName("android.provider.DeviceConfig$OnPropertiesChangedListener")).invoke(null, str, executor, obj);
        } catch (Throwable th) {
            logOnce("DeviceConfig.addOnPropertiesChangedListener", th);
        }
    }

    public static void deviceConfigRemoveListener(Object obj) {
        try {
            deviceConfigClass().getMethod("removeOnPropertiesChangedListener", Class.forName("android.provider.DeviceConfig$OnPropertiesChangedListener")).invoke(null, obj);
        } catch (Throwable th) {
            logOnce("DeviceConfig.removeOnPropertiesChangedListener", th);
        }
    }

    private static Class<?> deviceConfigClass() throws ClassNotFoundException {
        return Class.forName("android.provider.DeviceConfig");
    }

    // ── Remote animations ─────────────────────────────────────────────────

    public static ActivityOptions makeRemoteAnimation(Object obj, Object obj2) {
        if (remoteAnimationsAllowed()) {
            try {
                return (ActivityOptions) ActivityOptions.class.getMethod("makeRemoteAnimation", Class.forName("android.view.RemoteAnimationAdapter"), Class.forName("android.window.RemoteTransition")).invoke(null, obj, obj2);
            } catch (Throwable th) {
                logOnce("ActivityOptions.makeRemoteAnimation", th);
            }
        }
        return ActivityOptions.makeBasic();
    }

    public static ActivityOptions makeRemoteTransition(Object obj) {
        if (remoteAnimationsAllowed()) {
            try {
                return (ActivityOptions) ActivityOptions.class.getMethod("makeRemoteTransition", Class.forName("android.window.RemoteTransition")).invoke(null, obj);
            } catch (Throwable th) {
                logOnce("ActivityOptions.makeRemoteTransition", th);
            }
        }
        return ActivityOptions.makeBasic();
    }

    public static ActivityOptions setRemoteTransition(ActivityOptions activityOptions, Object obj) {
        if (activityOptions != null && remoteAnimationsAllowed()) {
            try {
                return (ActivityOptions) ActivityOptions.class.getMethod("setRemoteTransition", Class.forName("android.window.RemoteTransition")).invoke(activityOptions, obj);
            } catch (Throwable th) {
                logOnce("ActivityOptions.setRemoteTransition", th);
            }
        }
        return activityOptions;
    }

    private static boolean remoteAnimationsAllowed() {
        String str;
        Boolean bool = remoteAnimationsAllowed;
        if (bool != null) {
            return bool.booleanValue();
        }
        try {
            Application application = (Application) Class.forName("android.app.ActivityThread").getMethod("currentApplication", null).invoke(null, null);
            if (application == null) {
                return false;
            }
            boolean z = application.checkSelfPermission(PERMISSION_REMOTE_ANIMATIONS) == 0;
            remoteAnimationsAllowed = Boolean.valueOf(z);
            if (z) {
                str = "CONTROL_REMOTE_APP_TRANSITION_ANIMATIONS granted: using launcher animations";
            } else {
                str = "CONTROL_REMOTE_APP_TRANSITION_ANIMATIONS missing: using the ROM's default launch animation";
            }
            Log.i(TAG, str);
            return z;
        } catch (Throwable th) {
            logOnce("permission check", th);
            return false;
        }
    }

    // ── register / unregister remote animations ───────────────────────────

    public static void registerRemoteAnimations(Object activity, Object definition) {
        if (remoteAnimationsAllowed()) {
            try {
                Class.forName("android.app.Activity").getMethod("registerRemoteAnimations", Class.forName("android.view.RemoteAnimationDefinition")).invoke(activity, definition);
            } catch (Throwable th) {
                logOnce("Activity.registerRemoteAnimations", th);
            }
        }
    }

    public static void unregisterRemoteAnimations(Object activity) {
        if (remoteAnimationsAllowed()) {
            try {
                Class.forName("android.app.Activity").getMethod("unregisterRemoteAnimations").invoke(activity);
            } catch (Throwable th) {
                logOnce("Activity.unregisterRemoteAnimations", th);
            }
        }
    }

    // ── InputMonitor (gesture / minus-one) ────────────────────────────────

    public static SurfaceControl inputMonitorGetSurface(Object monitor) {
        try {
            return (SurfaceControl) monitor.getClass().getMethod("getSurface").invoke(monitor);
        } catch (Throwable th) {
            logOnce("InputMonitorCompat.getSurface", th);
            return null;
        }
    }

    public static void inputMonitorDispose(Object monitor) {
        try {
            monitor.getClass().getMethod("dispose").invoke(monitor);
        } catch (Throwable th) {
            logOnce("InputMonitorCompat.dispose", th);
        }
    }

    public static void inputMonitorPilferPointers(Object monitor) {
        try {
            monitor.getClass().getMethod("pilferPointers").invoke(monitor);
        } catch (Throwable th) {
            logOnce("InputMonitorCompat.pilferPointers", th);
        }
    }

    public static Object inputMonitorGetChannel(Object monitor) {
        try {
            return monitor.getClass().getMethod("getInputReceiver").invoke(monitor);
        } catch (Throwable th) {
            logOnce("InputMonitorCompat.getInputReceiver", th);
            return null;
        }
    }

    public static boolean inputMonitorAllowed() {
        try {
            return (Boolean) Class.forName("android.view.InputManagerGlobal").getMethod("monitorGestureInput").invoke(null);
        } catch (Throwable th) {
            logOnce("InputManagerGlobal.monitorGestureInput", th);
            return false;
        }
    }

    public static Object monitorGestureInput(Object context, String pkg, int pid) {
        try {
            return Class.forName("android.view.InputManagerGlobal")
                    .getMethod("monitorGestureInput", Object.class, String.class, int.class)
                    .invoke(null, context, pkg, pid);
        } catch (Throwable th) {
            logOnce("InputManagerGlobal.monitorGestureInput(context)", th);
            return null;
        }
    }

    // ── TaskFragmentOrganizer ─────────────────────────────────────────────

    public static boolean taskFragmentOrganizerAllowed() {
        try {
            return (Boolean) Class.forName("android.app.TaskFragmentOrganizer").getMethod("registerOrganizer").invoke(null);
        } catch (Throwable th) {
            logOnce("TaskFragmentOrganizer.registerOrganizer", th);
            return false;
        }
    }

    public static void applySystemTransaction(Object organizer, Object transaction, int flags, Object callback) {
        if (taskFragmentOrganizerAllowed()) {
            try {
                organizer.getClass().getMethod("applySystemTransaction", Class.forName("android.app.ITransaction"), int.class, Class.forName("android.app.ITaskFragmentOrganizerCallback")).invoke(organizer, transaction, flags, callback);
            } catch (Throwable th) {
                logOnce("TaskFragmentOrganizer.applySystemTransaction", th);
            }
        }
    }

    // ── Settings @hide ────────────────────────────────────────────────────

    public static int settingsSystemGetInt(ContentResolver resolver, String name, int def) {
        try {
            return (Integer) Class.forName("android.provider.Settings$System").getMethod("getInt", ContentResolver.class, String.class, int.class).invoke(null, resolver, name, def);
        } catch (Throwable th) {
            logOnce("Settings.System.getInt", th);
            return def;
        }
    }

    public static int settingsGlobalGetInt(ContentResolver resolver, String name, int def) {
        try {
            return (Integer) Class.forName("android.provider.Settings$Global").getMethod("getInt", ContentResolver.class, String.class, int.class).invoke(null, resolver, name, def);
        } catch (Throwable th) {
            logOnce("Settings.Global.getInt", th);
            return def;
        }
    }

    public static int settingsSecureGetInt(ContentResolver resolver, String name, int def) {
        try {
            return (Integer) Class.forName("android.provider.Settings$Secure").getMethod("getInt", ContentResolver.class, String.class, int.class).invoke(null, resolver, name, def);
        } catch (Throwable th) {
            logOnce("Settings.Secure.getInt", th);
            return def;
        }
    }

    // ── WindowManager ─────────────────────────────────────────────────────

    public static boolean shouldShowSystemDecors(Object windowManager, int type) {
        try {
            return (Boolean) windowManager.getClass().getMethod("shouldShowSystemDecors", int.class).invoke(windowManager, type);
        } catch (Throwable th) {
            logOnce("WindowManager.shouldShowSystemDecors", th);
            return true;
        }
    }

    /**
     * Sobrescreve o valor de navigation_mode lido por WindowManagerProxy.getNavigationMode().
     * Em ROMs não-Pixel (ex.: HyperOS) o recurso config_navBarInteractionMode costuma ficar 0
     * (3 botões) mesmo quando o usuário escolheu gestos, pois o RRO da navbar não é alternado.
     * Tenta ler Settings.Secure.navigation_mode (@Readable); se falhar, devolve o valor original.
     */
    public static int navigationModeOverride(int configMode) {
        try {
            Context ctx = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication", null).invoke(null, null);
            if (ctx != null) {
                ContentResolver res = ctx.getContentResolver();
                int userMode = Settings.Secure.getInt(
                        res, "navigation_mode", configMode);
                return userMode;
            }
        } catch (Throwable th) {
            logOnce("navigationModeOverride", th);
        }
        return configMode;
    }

    // ── DesktopExperienceFlag ─────────────────────────────────────────────

    public static Object newDesktopExperienceFlag(Object supplier, boolean defaultValue, String name) {
        try {
            return Class.forName("android.window.DesktopExperienceFlags$DesktopExperienceFlag")
                    .getConstructor(Class.forName("java.util.function.BooleanSupplier"), boolean.class, String.class)
                    .newInstance(supplier, defaultValue, name);
        } catch (NoSuchMethodException e) {
            try {
                return Class.forName("android.window.DesktopExperienceFlags$DesktopExperienceFlag")
                        .getConstructor(Class.forName("java.util.function.BooleanSupplier"), boolean.class)
                        .newInstance(supplier, defaultValue);
            } catch (Throwable th) {
                logOnce("DesktopExperienceFlag ctor", th);
                return null;
            }
        } catch (Throwable th) {
            logOnce("DesktopExperienceFlag ctor", th);
            return null;
        }
    }

    // ── SearchSession ─────────────────────────────────────────────────────

    public static void searchSessionRegisterEmptyCallback(Object session, Object listener, Object callback) {
        try {
            session.getClass().getMethod("registerEmptyQueryResultUpdateCallback", Executor.class, Class.forName("android.app.search.SearchSession$Callback")).invoke(session, listener, callback);
        } catch (Throwable th) {
            logOnce("SearchSession.registerEmptyQueryResultUpdateCallback", th);
        }
    }

    public static void searchSessionQuery(Object session, Object app, Object args, Object callback) {
        try {
            session.getClass().getMethod("query", Class.forName("android.app.search.Query"), Executor.class, Class.forName("java.util.function.Consumer")).invoke(session, app, args, callback);
        } catch (Throwable th) {
            logOnce("SearchSession.query", th);
        }
    }

    public static void searchSessionNotifyEvent(Object session, Object event, Object data) {
        try {
            session.getClass().getMethod("notifyEvent", Class.forName("android.app.search.Query"), Class.forName("android.app.search.SearchTargetEvent")).invoke(session, event, data);
        } catch (Throwable th) {
            logOnce("SearchSession.notifyEvent", th);
        }
    }

    // ── IWindowManager: gesture exclusion ─────────────────────────────────
    // O launcher registra um ISystemGestureExclusionListener no WM (GestureExclusionManager). Sem
    // permissão o servidor lança SecurityException na thread UiThreadHelper e o processo cai.

    public static void registerSystemGestureExclusionListener(Object windowManager, Object listener, int displayId) {
        callGestureExclusion("registerSystemGestureExclusionListener", windowManager, listener, displayId);
    }

    public static void unregisterSystemGestureExclusionListener(Object windowManager, Object listener, int displayId) {
        callGestureExclusion("unregisterSystemGestureExclusionListener", windowManager, listener, displayId);
    }

    private static void callGestureExclusion(String name, Object windowManager, Object listener, int displayId) {
        try {
            Class.forName("android.view.IWindowManager")
                    .getMethod(name, Class.forName("android.view.ISystemGestureExclusionListener"), int.class)
                    .invoke(windowManager, listener, Integer.valueOf(displayId));
        } catch (Throwable th) {
            logOnce("IWindowManager." + name, th);
        }
    }

    // ── IActivityTaskManager: animação para a próxima Activity ───────────

    public static void registerRemoteAnimationForNextActivityStart(Object activityTaskManager, Object packageName, Object adapter, Object launchCookie) {
        if (!remoteAnimationsAllowed()) {
            return;
        }
        try {
            Class.forName("android.app.IActivityTaskManager")
                    .getMethod("registerRemoteAnimationForNextActivityStart", String.class,
                            Class.forName("android.view.RemoteAnimationAdapter"), Class.forName("android.os.IBinder"))
                    .invoke(activityTaskManager, packageName, adapter, launchCookie);
        } catch (Throwable th) {
            logOnce("IActivityTaskManager.registerRemoteAnimationForNextActivityStart", th);
        }
    }

    // ── LauncherApps / SearchUiManager ────────────────────────────────────

    /** LauncherApps.getActivityOverrides(): API de sistema. Sem permissão, mapa vazio. */
    public static Object getActivityOverrides(Object launcherApps) {
        try {
            Object result = Class.forName("android.content.pm.LauncherApps")
                    .getMethod("getActivityOverrides").invoke(launcherApps);
            if (result != null) {
                return result;
            }
        } catch (Throwable th) {
            logOnce("LauncherApps.getActivityOverrides", th);
        }
        return Collections.emptyMap();
    }

    /** SearchUiManager.createSearchSession(SearchContext). manager é null onde o serviço não existe (MIUI): devolve null. */
    public static Object createSearchSession(Object manager, Object searchContext) {
        try {
            return Class.forName("android.app.search.SearchUiManager")
                    .getMethod("createSearchSession", Class.forName("android.app.search.SearchContext"))
                    .invoke(manager, searchContext);
        } catch (Throwable th) {
            logOnce("SearchUiManager.createSearchSession", th);
            return null;
        }
    }

    private static void logOnce(String str, Throwable th) {
        if (LOGGED.add(str)) {
            if (th.getCause() != null) {
                th = th.getCause();
            }
            Log.w(TAG, str + " failed, using fallback: " + th);
        }
    }

    /**
     * Botão "Pesquisar Google" da barra de busca. O caminho original faz uma chamada gRPC ao app do
     * Google, recusada (1st-party only) para APK reassinado: a busca nunca abria. Aqui abrimos a
     * busca direto por Intent. Devolve true se abriu (o chamador então pula o gRPC).
     */
    public static boolean openWebSearch(View view, String query) {
        try {
            if (view == null || query == null) return false;
            String q = query.trim();
            if (q.isEmpty() || android.webkit.URLUtil.isValidUrl(q)) return false; // URL: fluxo original
            Context ctx = view.getContext();
            try {
                Intent i = new Intent(Intent.ACTION_WEB_SEARCH)
                        .setPackage("com.google.android.googlequicksearchbox")
                        .putExtra("query", q)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(i);
                return true;
            } catch (Throwable ignored) {
                // app do Google ausente/recusou: cai no navegador
            }
            Intent web = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/search?q=" + Uri.encode(q)))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(web);
            return true;
        } catch (Throwable th) {
            Log.w(TAG, "openWebSearch failed, using original path: " + th);
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Personalização (ícones temáticos, forma do ícone, grade).
    // No Pixel essas opções só são alteradas pelo app Wallpaper & style do Google, através de um
    // provider que exige BIND_WALLPAPER/assinatura do Google. Aqui escrevemos direto nas
    // preferências locais do launcher (sem permissão) e reiniciamos o processo para aplicar.
    // ---------------------------------------------------------------------------------------------

    private static final String LAUNCHER_PREFS = "com.android.launcher3.prefs";
    private static final String KEY_THEME = "icon_theme_id";
    private static final String KEY_SHAPE = "icon_shape_model";
    private static final String KEY_GRID = "idp_grid_name";
    private static final String THEME_ON = "mono-icons:with-theme";
    private static final String ENTRY_KEY = "morphe_customize";

    private static final String[] SHAPE_VALUES = {"", "circle", "square", "arch", "four_sided_cookie", "seven_sided_cookie"};
    private static final String[] GRID_VALUES = {"small", "medium", "large", "xl"};

    private static boolean pt() {
        return "pt".equals(Locale.getDefault().getLanguage());
    }

    private static String tr(String pt, String en) {
        return pt() ? pt : en;
    }

    private static Object getField(Object target, Class<?> owner, String name) throws Exception {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Chamado no fim de LauncherSettingsFragment.onViewCreated. Adiciona a entrada na tela raiz. */
    public static void addCustomizationPrefs(Object fragment) {
        try {
            Class<?> fragCls = Class.forName("androidx.preference.PreferenceFragmentCompat");
            Class<?> prefCls = Class.forName("androidx.preference.Preference");
            Class<?> groupCls = Class.forName("androidx.preference.PreferenceGroup");
            Object screen = fragCls.getMethod("getPreferenceScreen").invoke(fragment);
            if (screen == null) return;
            if (getField(screen, prefCls, "mKey") != null) return; // só a tela raiz
            Method find = groupCls.getMethod("findPreference", CharSequence.class);
            if (find.invoke(screen, ENTRY_KEY) != null) return;      // já adicionada
            final Context ctx = (Context) getField(screen, prefCls, "mContext");

            Constructor<?> ctor = prefCls.getConstructor(Context.class, AttributeSet.class);
            Object pref = ctor.newInstance(ctx, null);
            prefCls.getMethod("setKey", String.class).invoke(pref, ENTRY_KEY);
            prefCls.getMethod("setTitle", CharSequence.class).invoke(pref,
                    tr("Personalização (Morphe)", "Customization (Morphe)"));
            prefCls.getMethod("setSummary", CharSequence.class).invoke(pref,
                    tr("Ícones temáticos, forma dos ícones e grade", "Themed icons, icon shape and grid"));

            Field lf = prefCls.getDeclaredField("mOnClickListener");
            lf.setAccessible(true);
            Object listener = Proxy.newProxyInstance(lf.getType().getClassLoader(), new Class<?>[]{lf.getType()},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String n = method.getName();
                            if (n.equals("hashCode")) return System.identityHashCode(proxy);
                            if (n.equals("equals")) return proxy == (args == null ? null : args[0]);
                            if (n.equals("toString")) return "MorpheCustomizeClick";
                            try {
                                showCustomizationMenu(ctx);
                            } catch (Throwable t) {
                                Log.w(TAG, "customization menu failed: " + t);
                            }
                            return Boolean.TRUE;
                        }
                    });
            lf.set(pref, listener);
            groupCls.getMethod("addPreference", prefCls).invoke(screen, pref);
        } catch (Throwable t) {
            Log.w(TAG, "addCustomizationPrefs failed: " + t);
        }
    }

    private static SharedPreferences launcherPrefs(Context ctx) {
        return ctx.getSharedPreferences(LAUNCHER_PREFS, Context.MODE_PRIVATE);
    }

    private static void showCustomizationMenu(final Context ctx) {
        SharedPreferences sp = launcherPrefs(ctx);
        boolean themed = THEME_ON.equals(sp.getString(KEY_THEME, ""));
        final String[] items = {
                tr("Ícones temáticos: ", "Themed icons: ") + (themed ? tr("ligado", "on") : tr("desligado", "off")),
                tr("Forma dos ícones", "Icon shape"),
                tr("Grade da tela inicial", "Home screen grid"),
        };
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Personalização", "Customization"))
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (which == 0) {
                            SharedPreferences p = launcherPrefs(ctx);
                            boolean on = THEME_ON.equals(p.getString(KEY_THEME, ""));
                            applyAndRestart(ctx, KEY_THEME, on ? "" : THEME_ON);
                        } else if (which == 1) {
                            showShapeDialog(ctx);
                        } else {
                            showGridDialog(ctx);
                        }
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showShapeDialog(final Context ctx) {
        String[] labels = {
                tr("Padrão do sistema", "System default"), tr("Círculo", "Circle"), tr("Quadrado", "Square"),
                tr("Arco", "Arch"), tr("Cookie de 4 lados", "4-sided cookie"), tr("Cookie de 7 lados", "7-sided cookie")};
        String cur = launcherPrefs(ctx).getString(KEY_SHAPE, "");
        int sel = 0;
        for (int i = 0; i < SHAPE_VALUES.length; i++) if (SHAPE_VALUES[i].equals(cur)) sel = i;
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Forma dos ícones", "Icon shape"))
                .setSingleChoiceItems(labels, sel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                        applyAndRestart(ctx, KEY_SHAPE, SHAPE_VALUES[which]);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void showGridDialog(final Context ctx) {
        String[] labels = {tr("Pequena", "Small"), tr("Média", "Medium"), tr("Grande", "Large"), tr("Extra grande", "Extra large")};
        String cur = launcherPrefs(ctx).getString(KEY_GRID, null);
        int sel = -1;
        for (int i = 0; i < GRID_VALUES.length; i++) if (GRID_VALUES[i].equals(cur)) sel = i;
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Grade (experimental)", "Grid (experimental)"))
                .setMessage(tr("Trocar a grade pode reorganizar ou ocultar itens da tela inicial.",
                        "Changing the grid may rearrange or hide home screen items."))
                .setSingleChoiceItems(labels, sel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                        applyAndRestart(ctx, KEY_GRID, GRID_VALUES[which]);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void applyAndRestart(Context ctx, String key, String value) {
        launcherPrefs(ctx).edit().putString(key, value).commit();
        android.widget.Toast.makeText(ctx, tr("Aplicando… o launcher vai reiniciar.",
                "Applying… the launcher will restart."), android.widget.Toast.LENGTH_SHORT).show();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        }, 600);
    }
}
