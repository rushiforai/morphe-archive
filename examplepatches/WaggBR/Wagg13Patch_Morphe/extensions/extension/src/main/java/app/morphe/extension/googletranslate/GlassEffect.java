/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.extension.googletranslate;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Efeito "vidro" (glass) na tela principal do Google Tradutor 10.47.83.
 *
 * Inspirado no GlassView do expo-glass-effect (Liquid Glass do iOS 26), que não existe no
 * Android: aqui o vidro é emulado com três camadas.
 *
 *  1) Botões de vidro (a tela principal é feita de Views, não de Compose): cada botão ganha
 *     um GlassButtonDrawable — backdrop desfoqueado gravado em RenderNode (LiquidGlassBackdrop,
 *     adaptado de amfakh-fakh-patches), faixa de luz, brilho especular e brilho diagonal,
 *     como na foto de referência. O ripple original é preservado envolvendo o vidro.
 *  2) Desfoque do fundo da janela: a janela é translúcida (tema) e aqui ligamos
 *     Window.setBackgroundBlurRadius (API 31+). O que aparece borrado é o papel de parede.
 *  3) scaleSchemeColors: escala o alpha das SURFACE/SURFACE_CONTAINER_* no resolvedor qsh
 *     (cobre componentes resolvidos via qsh/okl; a tela principal não passa por ele).
 *
 * Sem desfoque de janela (API < 31 ou aparelho sem suporte: ro.surface_flinger
 * .supports_background_blur=0, como o Moto G6 Play) o fundo NÃO é pintado de opaco: com a
 * janela transparente do tema (windowShowWallpaper), o papel de parede aparece através das
 * superfícies translúcidas (glass_*), então o vidro continua visível, só sem o desfoque.
 *
 * Todos os métodos chamados pelo smali são estáticos e usam só tipos estáveis (Activity).
 */
public final class GlassEffect {

    private static final String TAG = "GlassEffect";

    // ---- Ajustes ---------------------------------------------------------------------------
    /** Raio do desfoque do fundo da janela, em dp. */
    private static final int BLUR_RADIUS_DP = 36;
    /** Tinta (0-255) sobre o fundo borrado, com a cor de fundo original do app. */
    private static final int SCRIM_ALPHA = 0x66;
    // ---------------------------------------------------------------------------------------

    /** Nomes de recursos do app (não são ofuscados: ficam no resources.arsc). */
    private static final String BACKGROUND_COLOR_NAME = "gm3_default_color_background";

    private GlassEffect() {}

    /** Fim de TranslateActivity.onCreate: liga o vidro nessa Activity. */
    public static void apply(Activity activity) {
        if (activity == null) return;
        try {
            final Window window = activity.getWindow();
            final View decor = window.getDecorView();
            final WindowState state = new WindowState(activity, window);

            if (Build.VERSION.SDK_INT >= 31) {
                final WindowManager wm = activity.getWindowManager();
                final Consumer<Boolean> listener = new Consumer<Boolean>() {
                    @Override
                    public void accept(final Boolean enabled) {
                        // O callback pode vir fora da thread principal.
                        decor.post(new Runnable() {
                            @Override
                            public void run() {
                                state.update(Boolean.TRUE.equals(enabled));
                            }
                        });
                    }
                };
                state.update(wm.isCrossWindowBlurEnabled());
                wm.addCrossWindowBlurEnabledListener(listener);
                decor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) {}

                    @Override
                    public void onViewDetachedFromWindow(View v) {
                        try {
                            wm.removeCrossWindowBlurEnabledListener(listener);
                        } catch (Throwable ignored) {
                            // já removido
                        }
                    }
                });
            } else {
                state.update(false);
            }

            installGlassButtons(activity, decor);
        } catch (Throwable t) {
            // Nunca derrubar o app por causa de um enfeite visual.
            Log.w(TAG, "apply failed", t);
        }
    }

    /**
     * Escala o alpha das cores de superfície no resolvedor de cores do app (qsh: só os tokens
     * SURFACE/SURFACE_CONTAINER_*). Chamado no fim de qsh.c, depois que o mapa é montado.
     * Os campos são os nomes ofuscados da versão travada (10.47.83): qsh.b é o qsg montado
     * e qsg.b é o LinkedHashMap<Yfx,Integer> das cores.
     *
     * O que a sonda em aparelho mostrou: o Compose da tela principal NÃO lê os atributos de
     * superfície do tema da Activity (colorSurface resolvia alpha=255) e qsh.c nem executa
     * nesse caminho — a fonte do ColorScheme da tela principal ainda não foi localizada.
     * Este gancho cobre os componentes resolvidos via qsh/okl; nas outras telas o fundo da
     * janela continua opaco, então qualquer translucidez some sozinha sobre a mesma cor.
     */
    public static void scaleSchemeColors(Object scheme) {
        try {
            final Field schemeField = scheme.getClass().getDeclaredField("b");
            schemeField.setAccessible(true);
            final Object resolved = schemeField.get(scheme);
            if (resolved == null) return;
            final Field mapField = resolved.getClass().getDeclaredField("b");
            mapField.setAccessible(true);
            final Object mapObject = mapField.get(resolved);
            if (!(mapObject instanceof Map)) return;
            final Map<?, ?> map = (Map<?, ?>) mapObject;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!(entry.getKey() instanceof Enum) || !(entry.getValue() instanceof Number)) {
                    continue;
                }
                final String name = ((Enum<?>) entry.getKey()).name();
                final float factor;
                switch (name) {
                    case "SURFACE": factor = 0.66f; break;
                    case "SURFACE_CONTAINER_LOWEST": factor = 0.55f; break;
                    case "SURFACE_CONTAINER_LOW": factor = 0.62f; break;
                    case "SURFACE_CONTAINER": factor = 0.70f; break;
                    case "SURFACE_CONTAINER_HIGH": factor = 0.76f; break;
                    default: continue;
                }
                final int color = ((Number) entry.getValue()).intValue();
                @SuppressWarnings("unchecked")
                final Map<Object, Object> mutable = (Map<Object, Object>) map;
                mutable.put(entry.getKey(), withAlpha(color, Math.round(Color.alpha(color) * factor)));
            }
        } catch (Throwable t) {
            Log.w(TAG, "scaleSchemeColors failed", t);
        }
    }

    // ---- Botões de vidro -------------------------------------------------------------------
    // A área de controles vem de layout inflado depois do onCreate, então esperamos o layout
    // até achar os botões com tamanho. Sonda em aparelho (removida) confirmou: pílulas de
    // idioma têm texto próprio; microfone/câmera/conversa têm o ícone em compound drawable à
    // esquerda; todos tinham background RippleDrawable — trocar o background é seguro, e o
    // ripple é preservado no foreground.
    //
    // Os listeners são PERSISTENTES (não removem após instalar): a conversa é um fragmento na
    // mesma Activity, e ao voltar a view da home é recriada com os backgrounds originais —
    // sem onCreate novo para reaplicar o vidro (bug reproduzido em aparelho). O layout cobre
    // a view recriada; o pre-draw com throttle cobre o caso de o app só trocar o background
    // da mesma instância. installGlass é idempotente (pula quem já está com o vidro).

    private static void installGlassButtons(final Activity activity, final View decor) {
        final ViewTreeObserver vto = decor.getViewTreeObserver();
        vto.addOnGlobalLayoutListener(() -> ensureGlassButtons(activity));
        final long[] lastPreDrawCheck = {0};
        vto.addOnPreDrawListener(() -> {
            final long now = android.os.SystemClock.uptimeMillis();
            if (now - lastPreDrawCheck[0] >= 500) {
                lastPreDrawCheck[0] = now;
                ensureGlassButtons(activity);
            }
            return true;
        });
    }

    private static void ensureGlassButtons(Activity activity) {
        try {
            final View mic = activity.findViewById(idOf(activity, "dictation_button"));
            if (mic != null && mic.getWidth() > 0) {
                installGlass(activity);
            }
        } catch (Throwable t) {
            Log.w(TAG, "glass buttons failed", t);
        }
    }

    private static void installGlass(Activity activity) {
        final float density = activity.getResources().getDisplayMetrics().density;
        final int pillBase = resolveAttrColor(activity, "colorSurfaceContainerHigh",
                isNight(activity) ? 0xFF23262D : 0xFFE8E0F0);
        final int micBase = saturate(resolveAttrColor(activity, "colorPrimary",
                isNight(activity) ? 0xFFA8C7FA : 0xFF0B57D0));
        setGlassBackground(activity, "language_button_a", pillBase, density, false);
        setGlassBackground(activity, "language_button_b", pillBase, density, false);
        setGlassBackground(activity, "start_side_sub_hero_button", pillBase, density, false);
        setGlassBackground(activity, "camera_button", pillBase, density, false);
        setGlassBackground(activity, "dictation_button", micBase, density, true);
    }

    private static void setGlassBackground(Activity activity, String idName, int base,
            float density, boolean sphere) {
        final View view = activity.findViewById(idOf(activity, idName));
        if (!(view instanceof Button) || view.getWidth() <= 0) return;
        final Drawable current = view.getBackground();
        if (current instanceof GlassButtonDrawable) {
            return;
        }
        final GlassButtonDrawable glass = new GlassButtonDrawable(base, density, sphere);
        final float radius = Math.min(view.getWidth(), view.getHeight()) / 2f;
        final float[] corners = {radius, radius, radius, radius, radius, radius, radius, radius};
        final Drawable mask = new ShapeDrawable(new RoundRectShape(corners, null, null));
        final int rippleColor = isNight(activity) ? 0x33FFFFFF : 0x1F000000;
        // Vidro direto no background; ripple preservado no foreground. (RippleDrawable no
        // background disparava o mutate() do MaterialButton, que exige ConstantState dos
        // filhos — aviso "Invalid drawable added to LayerDrawable" e cópia que perdia o stir.)
        view.setBackground(glass);
        if (view.getForeground() == null) {
            view.setForeground(new RippleDrawable(
                    ColorStateList.valueOf(rippleColor), null, mask));
        }
        view.setOnTouchListener((v, event) -> {
            glass.stir();
            return false;
        });
    }

    /** Satura e escurece um pouco a cor primária, para a bolha do microfone ficar azul como na referência. */
    private static int saturate(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.min(1f, hsv[1] * 1.9f + 0.10f);
        hsv[2] = Math.max(0f, hsv[2] * 0.88f);
        return Color.HSVToColor(hsv);
    }

    private static int resolveAttrColor(Activity activity, String attrName, int fallback) {
        try {
            final int attrId = activity.getResources()
                    .getIdentifier(attrName, "attr", activity.getPackageName());
            final TypedValue tv = new TypedValue();
            if (attrId != 0 && activity.getTheme().resolveAttribute(attrId, tv, true)) {
                return tv.resourceId != 0
                        ? activity.getResources().getColor(tv.resourceId, activity.getTheme())
                        : tv.data;
            }
        } catch (Throwable ignored) {
            // cai no padrão abaixo
        }
        return fallback;
    }

    private static int idOf(Activity activity, String name) {
        return activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    // ---- Janela ----------------------------------------------------------------------------

    private static final class WindowState {
        private final Activity activity;
        private final Window window;

        WindowState(Activity activity, Window window) {
            this.activity = activity;
            this.window = window;
        }

        void update(boolean blurAvailable) {
            try {
                final int base = backgroundColor(activity);
                if (blurAvailable && Build.VERSION.SDK_INT >= 31) {
                    window.setBackgroundDrawable(new ColorDrawable(withAlpha(base, SCRIM_ALPHA)));
                    window.setBackgroundBlurRadius(dp(activity, BLUR_RADIUS_DP));
                } else {
                    if (Build.VERSION.SDK_INT >= 31) window.setBackgroundBlurRadius(0);
                    // Sem blur de janela: NÃO pintar fundo opaco (isso anulava a translucidez
                    // das superfícies glass_*). Transparente + windowShowWallpaper do tema =
                    // papel de parede visível através delas, sem desfoque.
                    window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                }
            } catch (Throwable t) {
                Log.w(TAG, "window update failed", t);
            }
        }
    }

    /** Cor de fundo original e opaca do app (muda entre claro e escuro). */
    private static int backgroundColor(Activity activity) {
        final Resources res = activity.getResources();
        final int id = res.getIdentifier(BACKGROUND_COLOR_NAME, "color", activity.getPackageName());
        if (id != 0) {
            try {
                return opaque(res.getColor(id, activity.getTheme()));
            } catch (Throwable ignored) {
                // cai no padrão abaixo
            }
        }
        return isNight(activity) ? 0xFF121212 : 0xFFFFFFFF;
    }

    // ---- Utilidades ------------------------------------------------------------------------

    private static boolean isNight(Activity activity) {
        final int mode = activity.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private static int opaque(int color) {
        return color | 0xFF000000;
    }
}
