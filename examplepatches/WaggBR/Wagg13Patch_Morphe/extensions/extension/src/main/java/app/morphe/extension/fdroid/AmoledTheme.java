package app.morphe.extension.fdroid;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Tema "Black (AMOLED)" do F-Droid 2.0.3.
 *
 * O app só conhece três valores de tema ("light", "dark", "followSystem"). O valor novo
 * "black" é gravado normalmente na preferência existente e traduzido aqui:
 *
 *  - {@link #onThemeChanged}: devolve "dark" ao AppCompat quando o valor é "black" (o modo
 *    noturno do sistema é o mesmo) e guarda a flag; recria a tela quando só a flag mudou.
 *  - {@link #applyScheme}: chamado dentro de FDroidContent, troca o ColorScheme escuro pelo preto.
 *  - {@link #label}: texto da opção na lista de temas.
 *  - {@link #init}: callbacks de Activity (fundo da janela preto, Activity visível).
 *
 * Todos os métodos chamados pelo smali são estáticos e usam só tipos estáveis (Object,
 * String, Resources, Application, boolean), conforme docs/patcher-notes.md §11.
 */
public final class AmoledTheme {

    private static final String TAG = "AmoledTheme";

    /** Valor gravado na preferência de tema. */
    public static final String THEME_BLACK = "black";

    private static volatile boolean black;
    private static boolean initialized;
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static boolean failureLogged;

    private AmoledTheme() {}

    /** App.onCreate: registra o acompanhamento de Activities (uma vez por processo). */
    public static void init(Application application) {
        if (application == null || initialized) return;
        initialized = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                // Sem isso a janela aparece cinza (#303030 do AppCompat escuro) antes do primeiro
                // quadro do Compose e nas telas em views (Nearby/Swap).
                if (black) {
                    try {
                        activity.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                    } catch (Throwable t) {
                        Log.w(TAG, "window background", t);
                    }
                }
            }

            @Override
            public void onActivityResumed(Activity activity) {
                resumed = new WeakReference<>(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (resumed.get() == activity) resumed = new WeakReference<>(null);
            }

            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    /**
     * Início de UiUtilsKt.applyNewTheme(String). Devolve o valor que o código original deve usar.
     */
    public static String onThemeChanged(String theme) {
        boolean nowBlack = THEME_BLACK.equals(theme);
        boolean wasBlack = black;
        black = nowBlack;

        if (wasBlack != nowBlack) recreateIfNeeded(theme);
        return nowBlack ? "dark" : theme;
    }

    /**
     * Dark <-> Black não muda o modo noturno, então o AppCompat não recria a Activity sozinho.
     * Quando o modo muda (claro <-> escuro) o AppCompat já recria, e uma segunda recriação
     * causaria piscada dupla; por isso só recriamos se a tela já é escura e continuará escura.
     */
    private static void recreateIfNeeded(String theme) {
        final Activity activity = resumed.get();
        if (activity == null || activity.isFinishing()) return;

        boolean currentlyDark = isNight(activity.getResources().getConfiguration());
        boolean willBeDark;
        if ("light".equals(theme)) {
            willBeDark = false;
        } else if (THEME_BLACK.equals(theme) || "dark".equals(theme) || "night".equals(theme)) {
            willBeDark = true;
        } else {
            willBeDark = isNight(Resources.getSystem().getConfiguration());
        }

        if (currentlyDark && willBeDark) {
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) activity.recreate();
            });
        }
    }

    private static boolean isNight(Configuration configuration) {
        return (configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * FDroidContent, logo antes de MaterialTheme(...). {@code scheme} é o ColorScheme escolhido
     * (estático ou Material You) e {@code dark} diz se é o escuro.
     */
    public static Object applyScheme(Object scheme, boolean dark) {
        if (!black || !dark) return scheme;
        Object result = AmoledColors.toBlack(scheme);
        Throwable failure = AmoledColors.failure();
        if (failure != null && !failureLogged) {
            failureLogged = true;
            Log.e(TAG, "ColorScheme não pôde ser convertido; usando o tema escuro normal", failure);
        }
        return result;
    }

    /** Rótulo da opção na lista de temas. Sem recurso novo: evita depender de id de R.string. */
    public static String label(Resources resources) {
        Locale locale = Locale.getDefault();
        try {
            if (Build.VERSION.SDK_INT >= 24 && !resources.getConfiguration().getLocales().isEmpty()) {
                locale = resources.getConfiguration().getLocales().get(0);
            }
        } catch (Throwable ignored) {
            // mantém Locale.getDefault()
        }
        switch (locale.getLanguage()) {
            case "pt": return "Preto (AMOLED)";
            case "es": return "Negro (AMOLED)";
            case "fr": return "Noir (AMOLED)";
            case "de": return "Schwarz (AMOLED)";
            case "it": return "Nero (AMOLED)";
            default: return "Black (AMOLED)";
        }
    }
}
