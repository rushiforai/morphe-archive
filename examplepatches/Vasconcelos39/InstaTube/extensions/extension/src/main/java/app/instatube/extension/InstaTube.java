package app.instatube.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Pontos de entrada chamados pelo código que o patch injeta no YouTube.
 *
 * Modo Shorts (padrão): o YouTube funciona igual ao normal. Só contamos os
 * toques na aba Shorts; no 3º seguido (600 ms), trocamos para o modo Instagram.
 *
 * Modo Instagram: toques em Início (feed), Shorts ("Reels"), Inscrições ("Conversas") e
 * Você (perfil do Instagram) são
 * engolidos antes do YouTube ver, e mostramos o Instagram por cima. Tocar em
 * qualquer outra aba esconde o Instagram e o YouTube segue normal. 3 toques em
 * "Reels" voltam para o modo Shorts.
 *
 * O modo fica salvo em SharedPreferences.
 */
@SuppressWarnings("unused")
public final class InstaTube {

    private static final String TAG = "InstaTube";
    private static final String PREFS = "instatube";
    private static final String KEY_INSTAGRAM_MODE = "instagram_mode";

    private static final int TAB_NONE = 0;
    private static final int TAB_HOME = 1;
    private static final int TAB_SHORTS = 2;
    private static final int TAB_SUBS = 3;
    private static final int TAB_YOU = 4;

    // Nomes do enum de ícones de cada aba (os mesmos que o Morphe usa em NavigationBar.NavigationButton).
    private static final List<String> HOME_ENUMS = Arrays.asList("PIVOT_HOME", "TAB_HOME_CAIRO");
    private static final List<String> SHORTS_ENUMS = Arrays.asList("TAB_SHORTS", "TAB_SHORTS_CAIRO");
    private static final List<String> SUBS_ENUMS = Arrays.asList("PIVOT_SUBSCRIPTIONS", "TAB_SUBSCRIPTIONS_CAIRO");
    // A aba Você não tem enum (logado); deslogado ela usa ACCOUNT_CIRCLE. Mesma regra do Morphe.
    private static final String YOU_NO_ENUM = "YOU_SEM_ENUM";
    private static final List<String> YOU_ENUMS = Arrays.asList(YOU_NO_ENUM, "ACCOUNT_CIRCLE", "ACCOUNT_CIRCLE_CAIRO");

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final TripleTapDetector TRIPLE_TAP = new TripleTapDetector();

    private static String lastEnumName;
    private static WeakReference<View> homeTab = new WeakReference<>(null);
    private static WeakReference<View> shortsTab = new WeakReference<>(null);
    private static WeakReference<View> subsTab = new WeakReference<>(null);
    private static WeakReference<View> youTab = new WeakReference<>(null);
    // Ícone/rótulo originais do YouTube, por view de aba (a barra é criada mais de uma vez).
    private static final Map<View, TabOriginal> originals = new WeakHashMap<>();

    // O modo só vive na memória e vale para uma tela (Activity) do YouTube: abrir o app de
    // novo (depois de fechar, ou depois do Android encerrar) sempre começa no modo YouTube.
    // Sair pelo botão Home e voltar mantém o modo, porque a tela continua a mesma.
    private static boolean instagramMode;
    private static WeakReference<android.app.Activity> modeActivity = new WeakReference<>(null);

    // Gesto atual na barra.
    private static int downTab = TAB_NONE;
    private static float downX;
    private static float downY;
    private static long downTime;
    private static boolean consumingGesture;

    // Seleção visual das abas antes de mostrar o Instagram, para restaurar depois.
    private static final Map<View, Boolean> savedSelection = new WeakHashMap<>();

    private InstaTube() {
    }

    // =====================================================================
    // Pontos de injeção: criação das abas
    // =====================================================================

    /** Injetado: enum da aba que está sendo criada. */
    public static void setLastAppNavigationEnum(Enum<?> navigationEnum) {
        if (navigationEnum != null) {
            lastEnumName = navigationEnum.name();
        }
    }

    /** Injetado: aba criada a partir de um recurso de imagem (Criar, Você). Sem enum = Você. */
    public static void navigationImageResourceTabLoaded(View tab) {
        if (lastEnumName == null) lastEnumName = YOU_NO_ENUM;
        navigationTabLoaded(tab);
    }

    /** Injetado: view da aba recém-criada (o enum dela veio logo antes). */
    public static void navigationTabLoaded(View tab) {
        try {
            String name = lastEnumName;
            lastEnumName = null;
            if (name == null || tab == null) return;
            resetModeIfNewActivity(tab);

            if (HOME_ENUMS.contains(name)) {
                homeTab = new WeakReference<>(tab);
            } else if (SHORTS_ENUMS.contains(name)) {
                shortsTab = new WeakReference<>(tab);
                tab.post(() -> applyVisual(tab, TAB_SHORTS, false));
                Log.i(TAG, "Aba Shorts encontrada (" + name + ")");
            } else if (YOU_ENUMS.contains(name)) {
                youTab = new WeakReference<>(tab);
            } else if (SUBS_ENUMS.contains(name)) {
                subsTab = new WeakReference<>(tab);
                tab.post(() -> applyVisual(tab, TAB_SUBS, false));
                Log.i(TAG, "Aba Inscrições encontrada (" + name + ")");
            }
        } catch (Throwable t) {
            Log.e(TAG, "navigationTabLoaded", t);
        }
    }

    // =====================================================================
    // Ponto de injeção: toques na barra
    // =====================================================================

    /**
     * Injetado no início de PivotBar.dispatchTouchEvent.
     *
     * @return true para engolir o toque (o YouTube não o vê).
     */
    public static boolean onPivotBarTouch(ViewGroup bar, MotionEvent event) {
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downTab = hitTab(event.getRawX(), event.getRawY());
                    downX = event.getRawX();
                    downY = event.getRawY();
                    downTime = event.getEventTime();
                    consumingGesture = isInstagramMode(bar.getContext())
                            && downTab != TAB_NONE;
                    return consumingGesture;

                case MotionEvent.ACTION_UP: {
                    boolean tap = isTap(bar, event);
                    if (consumingGesture) {
                        consumingGesture = false;
                        if (tap) onInstagramTabTapped(bar, downTab);
                        return true;
                    }
                    if (tap) {
                        onYouTubeTabTapped(bar, downTab);
                    } else if (isInstagramMode(bar.getContext()) && downTab != TAB_NONE) {
                        // Toque lento numa aba do YouTube: o YouTube ainda troca de tela, então
                        // o Instagram tem que sair da frente mesmo assim.
                        InstagramOverlay overlay = InstagramOverlay.getIfExists();
                        if (overlay != null) overlay.hide();
                    }
                    return false;
                }

                case MotionEvent.ACTION_CANCEL: {
                    boolean wasConsuming = consumingGesture;
                    consumingGesture = false;
                    return wasConsuming;
                }

                default:
                    return consumingGesture;
            }
        } catch (Throwable t) {
            Log.e(TAG, "onPivotBarTouch", t);
            consumingGesture = false;
            return false;
        }
    }

    /** Toque que o YouTube vai tratar (qualquer aba no modo Shorts; outras abas no modo Instagram). */
    private static void onYouTubeTabTapped(View bar, int tab) {
        if (isInstagramMode(bar.getContext())) {
            // Outra aba do YouTube: esconde o Instagram antes do YouTube trocar de tela.
            TRIPLE_TAP.reset();
            InstagramOverlay overlay = InstagramOverlay.getIfExists();
            if (overlay != null) overlay.hide();
            return;
        }

        if (tab == TAB_SHORTS) {
            if (TRIPLE_TAP.onTap(SystemClock.uptimeMillis())) {
                // Espera o YouTube terminar de tratar este toque.
                MAIN.post(() -> setInstagramMode(bar, true));
            }
        } else {
            TRIPLE_TAP.reset();
        }
    }

    /** Toque engolido (modo Instagram, em Reels ou Conversas). */
    private static void onInstagramTabTapped(View bar, int tab) {
        int pane = tab == TAB_SHORTS ? InstagramOverlay.PANE_REELS
                : tab == TAB_SUBS ? InstagramOverlay.PANE_INBOX
                : tab == TAB_YOU ? InstagramOverlay.PANE_PROFILE
                : InstagramOverlay.PANE_FEED;
        int tapsInARow = countTapsInARow(tab);
        showOverlay(bar, pane);

        if (tab == TAB_SHORTS) {
            if (TRIPLE_TAP.onTap(SystemClock.uptimeMillis())) {
                // 3º toque: troca de modo (e cancela o recarregar do 2º toque).
                cancelPendingRefresh();
                setInstagramMode(bar, false);
                return;
            }
            if (tapsInARow == 2) {
                // 2 toques recarregam, mas no Reels o 2º toque pode ser o começo dos 3
                // que trocam de modo: espera um instante antes de recarregar.
                cancelPendingRefresh();
                pendingRefresh = () -> {
                    pendingRefresh = null;
                    refreshPane(pane);
                };
                MAIN.postDelayed(pendingRefresh, 400);
            }
        } else {
            TRIPLE_TAP.reset();
            if (tapsInARow == 2) refreshPane(pane);
        }
    }

    // Toques seguidos na mesma aba do Instagram (2 = recarregar a tela).
    private static int tapRowTab = TAB_NONE;
    private static int tapRowCount;
    private static long tapRowStartedAt;
    private static Runnable pendingRefresh;

    private static int countTapsInARow(int tab) {
        long now = SystemClock.uptimeMillis();
        if (tab != tapRowTab || now - tapRowStartedAt > 600) {
            tapRowTab = tab;
            tapRowCount = 1;
            tapRowStartedAt = now;
        } else {
            tapRowCount++;
        }
        return tapRowCount;
    }

    private static void cancelPendingRefresh() {
        if (pendingRefresh != null) {
            MAIN.removeCallbacks(pendingRefresh);
            pendingRefresh = null;
        }
    }

    private static void refreshPane(int pane) {
        InstagramOverlay overlay = InstagramOverlay.getIfExists();
        if (overlay != null && overlay.isShowing() && overlay.getShownPane() == pane) {
            Log.i(TAG, "Recarregando a aba (2 toques)");
            overlay.refreshShownPane();
        }
    }

    /**
     * Uma tela nova do YouTube (o app foi aberto de novo) sempre começa no modo YouTube.
     * A barra pode ser recriada dentro da mesma tela; aí o modo continua.
     */
    private static void resetModeIfNewActivity(View tab) {
        android.app.Activity activity = InstagramOverlay.findActivity(tab.getContext());
        if (activity == null || activity == modeActivity.get()) return;
        modeActivity = new WeakReference<>(activity);
        if (instagramMode) Log.i(TAG, "App aberto de novo: voltando ao modo YouTube");
        instagramMode = false;
    }

    /**
     * Deixa por baixo do Instagram uma tela do YouTube que não toca nada sozinha: a aba
     * "Você" (o Início toca prévias dos vídeos; o Shorts toca o Short). Se ela não existir,
     * usa o Início, como antes.
     */
    private static void moveYouTubeAwayFromAutoplay() {
        View target = youTab.get();
        if (target == null || !target.isAttachedToWindow()) target = homeTab.get();
        if (target != null) target.performClick();
    }

    // =====================================================================
    // Troca de modo
    // =====================================================================

    private static void setInstagramMode(View bar, boolean on) {
        Context context = bar.getContext();
        instagramMode = on;
        // Versões antigas salvavam o modo; apaga para não sobrar lixo.
        prefs(context).edit().remove(KEY_INSTAGRAM_MODE).apply();
        Log.i(TAG, "Modo " + (on ? "Instagram" : "Shorts"));

        View shorts = shortsTab.get();
        View subs = subsTab.get();
        if (shorts != null) applyVisual(shorts, TAB_SHORTS, true);
        if (subs != null) applyVisual(subs, TAB_SUBS, true);
        TabSwapAnimator.confirmHaptic(bar);

        if (on) {
            // Sai do Shorts do YouTube (para o player dele parar), sem ir para o Início
            // (que toca prévias), e mostra o Reels por cima.
            moveYouTubeAwayFromAutoplay();
            MAIN.postDelayed(() -> showOverlay(bar, InstagramOverlay.PANE_REELS), 150);
        } else {
            InstagramOverlay overlay = InstagramOverlay.getIfExists();
            if (overlay != null) overlay.hide();
            // Abre o Shorts do YouTube, que é onde o usuário estava tocando.
            if (shorts != null) MAIN.post(shorts::performClick);
        }
    }

    private static void showOverlay(View bar, int pane) {
        InstagramOverlay overlay = InstagramOverlay.forView(bar);
        if (overlay == null) return;
        if (!overlay.isShowing()) saveSelection();
        markSelected(tabFor(pane));
        overlay.show(pane);

        // Se o YouTube acabou de trocar de tela (moveYouTubeAwayFromAutoplay), ele marca a
        // aba dele como selecionada um pouco depois, por cima da nossa. Quando isso acontece,
        // guarda essa seleção (é a que vale quando o Instagram sair) e reafirma a nossa.
        MAIN.postDelayed(() -> {
            InstagramOverlay o = InstagramOverlay.getIfExists();
            if (o == null || !o.isShowing() || o.getShownPane() != pane) return;
            View ours = tabFor(pane);
            ViewGroup row = tabRow();
            if (row == null) return;
            boolean youTubeChangedSelection = false;
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child != ours && child.isSelected()) youTubeChangedSelection = true;
            }
            if (youTubeChangedSelection) {
                saveSelection();
                markSelected(ours);
            }
        }, 700);
    }

    private static View tabFor(int pane) {
        return pane == InstagramOverlay.PANE_REELS ? shortsTab.get()
                : pane == InstagramOverlay.PANE_INBOX ? subsTab.get()
                : pane == InstagramOverlay.PANE_PROFILE ? youTab.get() : homeTab.get();
    }

    /** Chamado pelo overlay quando ele some (outra aba, voltar, troca de modo). */
    static void onOverlayHidden() {
        for (Map.Entry<View, Boolean> entry : savedSelection.entrySet()) {
            View view = entry.getKey();
            boolean selected = entry.getValue();
            view.setSelected(selected);
            view.setActivated(selected);
        }
        savedSelection.clear();
    }

    // =====================================================================
    // Visual das abas
    // =====================================================================

    /** Ícone e rótulo da aba conforme o modo atual (com ou sem animação). */
    private static void applyVisual(View tab, int which, boolean animate) {
        try {
            // Uma view antiga (de antes da barra ser recriada) não é mais tocada.
            if (tab != shortsTab.get() && tab != subsTab.get()) return;

            ImageView icon = findFirst(tab, ImageView.class);
            TextView label = findFirst(tab, TextView.class);

            TabOriginal original = originals.get(tab);
            if (original == null) {
                original = new TabOriginal(
                        icon != null ? icon.getDrawable() : null,
                        label != null ? label.getText() : null);
                originals.put(tab, original);
            }

            Drawable newIcon;
            CharSequence newLabel;
            if (isInstagramMode(tab.getContext())) {
                int size = icon != null && icon.getWidth() > 0
                        ? icon.getWidth()
                        : Math.round(24 * tab.getResources().getDisplayMetrics().density);
                ColorStateList colors = label != null ? label.getTextColors() : null;
                newIcon = new TabIconDrawable(
                        which == TAB_SHORTS ? TabIconDrawable.REELS : TabIconDrawable.CHAT, size, colors, label);
                newLabel = which == TAB_SHORTS ? "Reels" : "Conversas";
            } else {
                newIcon = original.icon;
                newLabel = original.label;
            }

            if (animate && icon != null && label != null) {
                TabSwapAnimator.swap(icon, label, newIcon, newLabel);
            } else {
                if (icon != null && newIcon != null) icon.setImageDrawable(newIcon);
                if (label != null && newLabel != null) label.setText(newLabel);
            }
        } catch (Throwable t) {
            Log.e(TAG, "applyVisual", t);
        }
    }

    private static void saveSelection() {
        savedSelection.clear();
        ViewGroup row = tabRow();
        if (row == null) return;
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            savedSelection.put(child, child.isSelected());
        }
    }

    private static void markSelected(View target) {
        ViewGroup row = tabRow();
        if (row == null) return;
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            boolean selected = child == target;
            child.setSelected(selected);
            child.setActivated(selected);
        }
    }

    /** O ViewGroup que contém as abas lado a lado. */
    private static ViewGroup tabRow() {
        View tab = shortsTab.get();
        if (tab == null) tab = subsTab.get();
        if (tab == null || !(tab.getParent() instanceof ViewGroup)) return null;
        return (ViewGroup) tab.getParent();
    }

    // =====================================================================
    // Ajudantes
    // =====================================================================

    private static boolean isInstagramMode(Context context) {
        return instagramMode;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static int hitTab(float rawX, float rawY) {
        if (isInside(shortsTab.get(), rawX, rawY)) return TAB_SHORTS;
        if (isInside(subsTab.get(), rawX, rawY)) return TAB_SUBS;
        if (isInside(homeTab.get(), rawX, rawY)) return TAB_HOME;
        if (isInside(youTab.get(), rawX, rawY)) return TAB_YOU;
        return TAB_NONE;
    }

    private static boolean isInside(View view, float rawX, float rawY) {
        if (view == null || !view.isShown()) return false;
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        return rawX >= loc[0] && rawX < loc[0] + view.getWidth()
                && rawY >= loc[1] && rawY < loc[1] + view.getHeight();
    }

    private static boolean isTap(View bar, MotionEvent up) {
        int slop = ViewConfiguration.get(bar.getContext()).getScaledTouchSlop() * 2;
        return Math.abs(up.getRawX() - downX) < slop
                && Math.abs(up.getRawY() - downY) < slop
                && up.getEventTime() - downTime < ViewConfiguration.getLongPressTimeout();
    }

    private static <T extends View> T findFirst(View root, Class<T> type) {
        ArrayDeque<View> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            View view = queue.poll();
            if (type.isInstance(view)) return type.cast(view);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) queue.add(group.getChildAt(i));
            }
        }
        return null;
    }

    /** Ícone e rótulo originais do YouTube, para restaurar no modo Shorts. */
    private static final class TabOriginal {
        final Drawable icon;
        final CharSequence label;

        TabOriginal(Drawable icon, CharSequence label) {
            this.icon = icon;
            this.label = label;
        }
    }
}
