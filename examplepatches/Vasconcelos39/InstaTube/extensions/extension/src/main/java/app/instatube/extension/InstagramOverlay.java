package app.instatube.extension;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.ref.WeakReference;

/**
 * A camada do Instagram que aparece por cima do YouTube.
 *
 * Ocupa a tela toda menos a barra inferior do YouTube (a PivotBar), então a barra
 * continua visível e tocável. Guarda os dois WebViews (Reels e Conversas), que
 * ficam vivos enquanto a Activity do YouTube existir: trocar de aba não recarrega.
 *
 * Uma instância por Activity. Se o YouTube recriar a Activity, criamos outra.
 */
final class InstagramOverlay {

    static final int PANE_REELS = 0;
    static final int PANE_INBOX = 1;
    static final int PANE_FEED = 2;
    static final int PANE_PROFILE = 3;

    private static final String TAG = "InstaTube";

    // Guarda a Activity, mas é limpo em destroy() quando a Activity é destruída
    // (ver lifecycle.onActivityDestroyed), então não vaza.
    @SuppressLint("StaticFieldLeak")
    private static InstagramOverlay current;

    private final Activity activity;
    private final ViewGroup content;
    private final FrameLayout container;
    private WeakReference<View> anchorRef = new WeakReference<>(null);

    private InstagramPane reels;
    private InstagramPane inbox;
    private InstagramPane feed;
    private InstagramPane profile;
    private int shownPane = -1;
    private Object audioFocusRequest; // AudioFocusRequest
    private Object backCallback; // OnBackInvokedCallback (Android 13+)

    private final ViewTreeObserver.OnGlobalLayoutListener layoutListener = this::updateLayout;

    /** Overlay da Activity dona desta view (a barra inferior). Cria se preciso. */
    static InstagramOverlay forView(View barView) {
        Activity activity = findActivity(barView.getContext());
        if (activity == null) {
            Log.w(TAG, "Activity não encontrada a partir da barra");
            return null;
        }
        if (current != null && current.activity != activity) {
            current.destroy();
        }
        if (current == null) {
            current = new InstagramOverlay(activity);
        }
        current.anchorRef = new WeakReference<>(barView);
        return current;
    }

    static InstagramOverlay getIfExists() {
        return current;
    }

    private InstagramOverlay(Activity activity) {
        this.activity = activity;
        this.content = activity.findViewById(android.R.id.content);

        container = new FrameLayout(activity);
        container.setBackgroundColor(Color.BLACK);
        container.setClickable(true); // toques não vazam para o YouTube por baixo
        container.setVisibility(View.GONE);
        container.setOutlineProvider(null); // sem sombra sobre a barra
        container.setTranslationZ(dp(64)); // desenha acima das views do YouTube

        ViewGroup.LayoutParams lp = content instanceof FrameLayout
                ? new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT, Gravity.TOP)
                : new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        content.addView(container, lp);

        activity.registerActivityLifecycleCallbacks(lifecycle);
    }

    boolean isShowing() {
        return container.getVisibility() == View.VISIBLE;
    }

    int getShownPane() {
        return shownPane;
    }

    void show(int pane) {
        InstagramPane target = pane == PANE_REELS ? reels() : pane == PANE_INBOX ? inbox()
                : pane == PANE_PROFILE ? profile() : feed();
        for (InstagramPane other : new InstagramPane[]{reels, inbox, feed, profile}) {
            if (other != null && other != target) {
                other.pause();
                other.getView().setVisibility(View.GONE);
            }
        }
        target.getView().setVisibility(View.VISIBLE);
        target.getView().requestFocus();

        boolean wasHidden = !isShowing();
        container.setVisibility(View.VISIBLE);
        container.bringToFront();
        shownPane = pane;

        target.resume();
        target.showIfNeeded();

        if (wasHidden) {
            content.getViewTreeObserver().addOnGlobalLayoutListener(layoutListener);
            registerBack();
            // Só ao aparecer: pedir de novo com um Reel tocando tiraria o foco do próprio WebView.
            requestAudioFocus();
        }
        updateLayout();
    }

    void hide() {
        if (!isShowing()) return;
        pauseAll();
        abandonAudioFocus();

        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(container.getWindowToken(), 0);

        container.setVisibility(View.GONE);
        shownPane = -1;
        content.getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener);
        unregisterBack();
        InstaTube.onOverlayHidden();
    }

    /** Recarrega a tela mostrada do começo (2 toques na aba). */
    void refreshShownPane() {
        InstagramPane pane = shownPane();
        if (pane != null) pane.reloadFromStart();
    }

    /** Voltar: primeiro volta dentro do Instagram; sem histórico, fecha a camada. */
    private void handleBack() {
        InstagramPane pane = shownPane();
        if (pane != null && pane.goBack()) return;
        hide();
    }

    // ---------- tamanho e posição ----------

    /**
     * Altura = do topo do conteúdo até o topo da barra inferior.
     * Padding de cima = barra de status; padding de baixo = parte coberta pelo teclado.
     */
    private void updateLayout() {
        if (!isShowing()) return;

        int[] contentLoc = new int[2];
        content.getLocationOnScreen(contentLoc);
        int height = content.getHeight();

        View anchor = anchorRef.get();
        if (anchor != null && anchor.isShown() && anchor.getHeight() > 0
                && anchor.getWidth() > anchor.getHeight()) { // barra deitada (não a lateral do tablet)
            int[] anchorLoc = new int[2];
            anchor.getLocationOnScreen(anchorLoc);
            int untilBar = anchorLoc[1] - contentLoc[1];
            if (untilBar > content.getHeight() / 2) height = untilBar;
        }

        int statusTop = 0;
        int imeBottom = 0;
        WindowInsets insets = content.getRootWindowInsets();
        if (insets != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                statusTop = insets.getInsets(WindowInsets.Type.statusBars()).top;
                imeBottom = insets.getInsets(WindowInsets.Type.ime()).bottom;
            } else {
                statusTop = insets.getSystemWindowInsetTop();
                imeBottom = Math.max(0, insets.getSystemWindowInsetBottom() - insets.getStableInsetBottom());
            }
        }
        int topPad = Math.max(0, statusTop - contentLoc[1]);

        int bottomPad = 0;
        if (imeBottom > 0) {
            int screenHeight = content.getRootView().getHeight();
            int overlayBottom = contentLoc[1] + height;
            bottomPad = Math.max(0, overlayBottom - (screenHeight - imeBottom));
        }

        ViewGroup.LayoutParams lp = container.getLayoutParams();
        if (lp.height != height) {
            lp.height = height;
            container.setLayoutParams(lp);
        }
        if (container.getPaddingTop() != topPad || container.getPaddingBottom() != bottomPad) {
            container.setPadding(0, topPad, 0, bottomPad);
        }
        applyPaneHeights(height - topPad - bottomPad, bottomPad > 0);
    }

    /**
     * No Reels a barra do Instagram fica invisível mas ocupa espaço (sem ela o scroll
     * engasga). Para essa faixa vazia não aparecer, o WebView fica mais alto que a área
     * visível exatamente a altura da barra: ela fica "para fora", cortada pelo container.
     * Com o teclado aberto, nada de esticar.
     */
    private void applyPaneHeights(int visibleHeight, boolean keyboardOpen) {
        for (InstagramPane pane : new InstagramPane[]{reels, inbox, feed, profile}) {
            if (pane == null) continue;
            int extra = keyboardOpen ? 0 : pane.getExtraBottomPx();
            int wanted = extra > 0 ? visibleHeight + extra : ViewGroup.LayoutParams.MATCH_PARENT;
            ViewGroup.LayoutParams lp = pane.getView().getLayoutParams();
            if (lp != null && lp.height != wanted) {
                lp.height = wanted;
                pane.getView().setLayoutParams(lp);
            }
        }
    }

    // ---------- voltar ----------

    private void registerBack() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backCallback == null) {
            OnBackInvokedCallback callback = this::handleBack;
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
            backCallback = callback;
        }
    }

    private void unregisterBack() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backCallback != null) {
            activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                    (OnBackInvokedCallback) backCallback);
            backCallback = null;
        }
    }

    /** Android 12 e anteriores: a tecla voltar chega como evento de tecla no WebView. */
    private void attachBackKey(InstagramPane pane) {
        // Sempre: no Android 13+ o OnBackInvokedCallback só vale se o app ativou o "voltar
        // preditivo"; se não, a tecla chega aqui. Quando o callback vale, a tecla não vem.
        pane.getWebView().setOnKeyListener((v, keyCode, event) -> {
            if (keyCode != KeyEvent.KEYCODE_BACK) return false;
            if (event.getAction() == KeyEvent.ACTION_UP) handleBack();
            return true;
        });
    }

    // ---------- telas ----------

    private InstagramPane reels() {
        if (reels == null) reels = createPane(InstagramPane.URL_REELS);
        return reels;
    }

    private InstagramPane inbox() {
        if (inbox == null) inbox = createPane(InstagramPane.URL_INBOX);
        return inbox;
    }

    private InstagramPane feed() {
        if (feed == null) feed = createPane(InstagramPane.URL_FEED);
        return feed;
    }

    private InstagramPane profile() {
        if (profile == null) profile = createPane(InstagramPane.URL_PROFILE);
        return profile;
    }

    private InstagramPane shownPane() {
        return shownPane == PANE_REELS ? reels : shownPane == PANE_INBOX ? inbox
                : shownPane == PANE_FEED ? feed : shownPane == PANE_PROFILE ? profile : null;
    }

    private void pauseAll() {
        if (reels != null) reels.pause();
        if (inbox != null) inbox.pause();
        if (feed != null) feed.pause();
        if (profile != null) profile.pause();
    }

    // ---------- foco de áudio ----------

    /**
     * Pede o foco de áudio ao mostrar o Instagram. O player do YouTube perde o foco
     * e pausa sozinho (vídeo aberto ou no miniplayer), como faz com outro app tocando.
     * Ao perder o foco só esquecemos o pedido: o próprio WebView pode pegar o foco
     * ao tocar um Reel, e pausar aí faria o Instagram se pausar sozinho.
     */
    private void requestAudioFocus() {
        if (audioFocusRequest != null) return;
        AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
        if (am == null) return;
        AudioFocusRequest request = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                        .build())
                .setOnAudioFocusChangeListener(change -> {
                    if (change == AudioManager.AUDIOFOCUS_LOSS) {
                        audioFocusRequest = null;
                    }
                })
                .build();
        if (am.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            audioFocusRequest = request;
        }
    }

    private void abandonAudioFocus() {
        if (audioFocusRequest == null) return;
        AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
        if (am != null) am.abandonAudioFocusRequest((AudioFocusRequest) audioFocusRequest);
        audioFocusRequest = null;
    }

    private InstagramPane createPane(String url) {
        InstagramPane pane = new InstagramPane(activity, url);
        container.addView(pane.getView(), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        attachBackKey(pane);
        pane.setOnExtraBottomChanged(this::updateLayout);
        return pane;
    }

    private void destroy() {
        try {
            activity.unregisterActivityLifecycleCallbacks(lifecycle);
            content.getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener);
            unregisterBack();
            abandonAudioFocus();
            pauseAll();
            content.removeView(container);
            container.removeAllViews();
            if (reels != null) reels.destroy();
            if (inbox != null) inbox.destroy();
            if (feed != null) feed.destroy();
            if (profile != null) profile.destroy();
        } catch (Throwable t) {
            Log.e(TAG, "Falha ao destruir o overlay", t);
        }
        if (current == this) current = null;
    }

    // ---------- ciclo de vida da Activity do YouTube ----------

    private final Application.ActivityLifecycleCallbacks lifecycle = new Application.ActivityLifecycleCallbacks() {
        @Override
        public void onActivityPaused(Activity a) {
            if (a != activity) return;
            pauseAll();
        }

        @Override
        public void onActivityResumed(Activity a) {
            if (a != activity || !isShowing()) return;
            InstagramPane pane = shownPane();
            if (pane != null) pane.resume();
            requestAudioFocus();
        }

        @Override
        public void onActivityDestroyed(Activity a) {
            if (a == activity) destroy();
        }

        @Override
        public void onActivityCreated(Activity a, Bundle b) {
        }

        @Override
        public void onActivityStarted(Activity a) {
        }

        @Override
        public void onActivityStopped(Activity a) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity a, Bundle b) {
        }
    };

    // ---------- ajudantes ----------

    static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private float dp(int value) {
        return value * activity.getResources().getDisplayMetrics().density;
    }
}
