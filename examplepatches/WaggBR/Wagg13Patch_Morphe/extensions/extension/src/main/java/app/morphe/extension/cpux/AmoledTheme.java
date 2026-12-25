package app.morphe.extension.cpux;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tema "Black AMOLED" do CPU X 4.1.8.
 *
 * O app só conhece três valores em prefer_theme: "l", "d", "s". O patch acrescenta
 * "b" à lista de opções do Settings e traduz "b" para "d" onde o app decide o modo
 * noturno (mantendo "b" gravado na preferência). Os hooks desta classe aplicam o
 * estilo preto às views XML e o ColorScheme AMOLED ao Compose somente quando "b"
 * está selecionado; "Dark" continua com o tema escuro original.
 */
public final class AmoledTheme {

    private static final String TAG = "CpuxAmoledTheme";
    static final String THEME_BLACK = "b";
    private static final String STYLE_NAME = "Theme.CPUX_new.BlackAmoled";

    private static volatile boolean black;
    private static boolean failureLogged;
    private static boolean callbacksRegistered;
    private static final Set<WeakReference<Activity>> ACTIVITIES = new HashSet<>();

    private AmoledTheme() {}

    /** Valor lido pelo fluxo de tema no boot (API < 31): "b" entra como "d". */
    public static String startupTheme(String value) {
        return THEME_BLACK.equals(value) ? "d" : value;
    }

    /** Chamado no início de androidx.fragment.app.x.onCreate: aplica estilo antes das views. */
    public static void applyActivityTheme(Activity activity) {
        if (activity == null) return;
        black = isBlack(activity);
        synchronized (ACTIVITIES) {
            ACTIVITIES.add(new WeakReference<>(activity));
            Application app = activity.getApplication();
            if (app != null && !callbacksRegistered) {
                callbacksRegistered = true;
                app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityCreated(Activity a, Bundle state) {}
                    @Override public void onActivityStarted(Activity a) {}
                    @Override public void onActivityResumed(Activity a) {}
                    @Override public void onActivityPaused(Activity a) {}
                    @Override public void onActivityStopped(Activity a) {}
                    @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
                    @Override public void onActivityDestroyed(Activity a) {
                        synchronized (ACTIVITIES) {
                            ACTIVITIES.removeIf(ref -> ref.get() == a || ref.get() == null);
                        }
                    }
                });
            }
        }
        if (!black) return;
        try {
            int style = activity.getResources().getIdentifier(
                    STYLE_NAME, "style", activity.getPackageName());
            if (style != 0) activity.setTheme(style);
            activity.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        } catch (Throwable t) {
            logFailure("applyActivityTheme", t);
        }
    }

    /** Chamado quando pref_theme muda: atualiza a flag e recria as telas ao trocar Dark <-> Black. */
    public static void onThemeChanged(Context context) {
        if (context == null) return;
        boolean nowBlack = isBlack(context);
        boolean changed = nowBlack != black;
        black = nowBlack;
        if (!changed) return;
        List<Activity> targets = new ArrayList<>();
        synchronized (ACTIVITIES) {
            ACTIVITIES.removeIf(ref -> ref.get() == null);
            for (WeakReference<Activity> ref : ACTIVITIES) {
                Activity activity = ref.get();
                if (activity != null) targets.add(activity);
            }
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            for (Activity activity : targets) {
                if (!activity.isFinishing() && !activity.isDestroyed()) activity.recreate();
            }
        });
    }

    /** Chamado no Theme composable: troca o ColorScheme escuro pelo AMOLED se "b" estiver ativo. */
    public static Object applyScheme(Object scheme, boolean dark) {
        if (!black || !dark || scheme == null) return scheme;
        Object result = CpuxAmoledColors.toBlack(scheme);
        Throwable failure = CpuxAmoledColors.failure();
        if (failure != null) logFailure("applyScheme", failure);
        return result;
    }

    private static boolean isBlack(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(
                context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        return THEME_BLACK.equals(prefs.getString("pref_theme", "s"));
    }

    private static void logFailure(String where, Throwable t) {
        if (failureLogged) return;
        failureLogged = true;
        Log.e(TAG, where + " falhou; usando tema escuro normal", t);
    }
}
