package app.morphe.extension.pinterest;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.OvershootInterpolator;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Efeito "vidro" (liquid glass) nos botões da barra de navegação flutuante do Pinterest.
 *
 * A barra em si (a faixa larga) NÃO é mexida. Em tempo de execução a extensão procura, dentro da barra,
 * as views que têm um fundo visível e não ocupam a barra inteira (os botões ou a pílula que os agrupa)
 * e troca o fundo delas por um "vidro", de baixo para cima:
 *   1. conteúdo que está atrás, desfocado (captura reduzida da tela, só se BLUR = true), recortado
 *      no formato exato do fundo original;
 *   2. fundo original, deixado translúcido (mantém forma e cor do tema);
 *   3. brilho no topo + borda de luz fina.
 *
 * Quando o app troca o fundo de um botão (por exemplo ao mudar de aba), o vidro é aplicado de novo
 * na próxima verificação. Tudo é protegido por try/catch: se algo falhar, o fundo original fica como estava.
 * Ajuste as constantes abaixo para mudar o visual.
 *
 * o caminho RenderNode/RenderEffect não renderizou no Poco X6 — ver BlurLayer; o blur
 * enviado é só por redução da captura (BLUR_SCALE) em todos os níveis de API, sem raio).
 *
 * Modos (o patch escolhe a entrada): separado (vidro por botão, com swell), pílula única
 * (vidro no contêiner dos botões, fundos dos botões limpos, sem swell) e menu de long-press
 * do pin (vidro nos ContextMenuItemView; base escura sintetizada quando o item não tem fundo
 * mesmo motor daqui).
 */
@SuppressWarnings("unused")
public final class GlassNavBar {
    private GlassNavBar() {}

    /** Desfoca o que passa atrás dos botões. false = só translúcido, sem captura de tela. */
    private static final boolean BLUR = true;
    /** Opacidade do fundo original do botão (0 = invisível, 255 = igual ao original). */
    private static final int TINT_ALPHA = 200;
    /** Brilho do topo (0 a 255). */
    private static final int SHEEN_ALPHA = 115;
    /** Brilho da borda de luz (0 a 255), mais forte no canto superior esquerdo. */
    private static final int RIM_ALPHA = 215;
    /** Saturação do conteúdo atrás do vidro (filtro do paint). 1.0 = original. */
    private static final float SATURATION = 1.8f;
    /** Espessura da borda em dp. */
    private static final float RIM_DP = 1f;
    /** Fator de redução da captura: maior = mais desfoque e menos custo. */
    private static final int BLUR_SCALE = 14;
    /** Intervalo mínimo entre capturas, em ms. */
    private static final long CAPTURE_INTERVAL_MS = 60;
    /** Intervalo mínimo entre verificações dos botões, em ms. */
    private static final long SCAN_INTERVAL_MS = 250;
    /** Tamanho mínimo (dp) de um botão para receber vidro; ignora ícones e textos soltos. */
    private static final int MIN_SIZE_DP = 36;
    /** Views mais largas que esta fração da barra são tratadas como contêineres, não como botão. */
    private static final float MAX_WIDTH_FRACTION = 0.75f;
    /** Profundidade máxima da busca dentro da barra. */
    private static final int MAX_DEPTH = 8;

    private static final String BAR_CLASS = "com.pinterest.navigation.view.FloatingBottomNavBar";
    private static final String MENU_CLASS = "com.pinterest.ui.menu.ContextMenuView";
    private static final String MENU_ITEM_CLASS = "com.pinterest.ui.menu.ContextMenuItemView";
    private static final String MENU_ICON_CLASS = "com.pinterest.ui.text.IconView";

    /** Modos do Snapshot: o que a busca do preDraw procura dentro da view âncora. */
    private static final int MODE_SEPARATE = 0;
    private static final int MODE_PILL = 1;
    private static final int MODE_MENU = 2;

    private static final Map<View, Snapshot> SNAPSHOTS = new WeakHashMap<>();
    /** Âncoras já registradas (listener de preDraw + de attach instalados); evita duplicar a
     *  cada chamada repetida (ex.: o menu é exibido várias vezes sem detach entre elas). */
    private static final Set<View> REGISTERED = Collections.newSetFromMap(new WeakHashMap<View, Boolean>());
    /** Views com swell em andamento (View.isAnimating não está no stub público). */
    private static final Map<View, ValueAnimator> SWELLS = new WeakHashMap<>();
    /** Indicador de aba ativa por contêiner da pílula (só MODE_PILL). O drawable não guarda
     *  o contêiner (só a densidade), então o valor não prende a chave do WeakHashMap. */
    private static final Map<View, TabIndicator> INDICATORS = new WeakHashMap<>();

    // ------------------------------------------------------------------ chamada do patch

    /** Chamado no início de FloatingBottomNavBar.onAttachedToWindow(): vidro por botão (padrão). */
    public static void onAttached(final View bar) {
        try {
            if (bar == null || !BAR_CLASS.equals(bar.getClass().getName())) return;
            register(bar, MODE_SEPARATE, false);
        } catch (Throwable ignored) {
            // sem vidro: a barra fica como no app original
        }
    }

    /** Mesmo ponto da barra, modo pílula única: vidro no contêiner dos botões. */
    public static void onAttachedPill(final View bar) {
        try {
            if (bar == null || !BAR_CLASS.equals(bar.getClass().getName())) return;
            register(bar, MODE_PILL, false);
        } catch (Throwable ignored) {
            // sem vidro: a barra fica como no app original
        }
    }

    /**
     * Chamado na entrada de ContextMenuView.a(List), quando a lista final de itens é entregue.
     * Os itens ainda não foram adicionados/medidos nesse instante: a busca roda no preDraw.
     * O menu pode ainda não estar ligado à janela, então o registro se refaz no attach.
     */
    public static void onContextMenuShown(final View menu) {
        try {
            if (menu == null || !MENU_CLASS.equals(menu.getClass().getName())) return;
            register(menu, MODE_MENU, true);
        } catch (Throwable ignored) {
            // sem vidro: o menu fica como no app original
        }
    }

    /** Liga o snapshot da âncora ao preDraw dela; no detach, desliga e se remove.
     *  Chamadas repetidas para a mesma âncora (menu reexibido sem detach) são no-op depois
     *  da primeira: sem isso, cada exibição acumularia listeners duplicados até o detach. */
    private static void register(final View anchor, int mode, final boolean reRegisterOnAttach) {
        final Snapshot snap = snapshotFor(anchor, mode);
        synchronized (REGISTERED) {
            if (REGISTERED.contains(anchor)) return;
            REGISTERED.add(anchor);
        }
        anchor.getViewTreeObserver().addOnPreDrawListener(snap);
        anchor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                // Menu: a listener registrada antes do attach mora no observer que morre no
                // attach (observer "flutuante"); registra de novo no observer vivo.
                if (reRegisterOnAttach) {
                    try {
                        v.getViewTreeObserver().addOnPreDrawListener(snap);
                    } catch (Throwable ignored) {
                        // observer já descartado
                    }
                }
            }

            @Override public void onViewDetachedFromWindow(View v) {
                try {
                    v.getViewTreeObserver().removeOnPreDrawListener(snap);
                } catch (Throwable ignored) {
                    // observer já descartado
                }
                v.removeOnAttachStateChangeListener(this);
                synchronized (REGISTERED) {
                    REGISTERED.remove(v);
                }
            }
        });
    }

    // ------------------------------------------------------------------ busca dos botões

    private static void scan(View bar, View view, int depth) {
        if (depth > MAX_DEPTH || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            Drawable bg = child.getBackground();
            if (bg instanceof GlassDrawable) continue; // já tem vidro; não mexe nos filhos
            if (qualifies(bar, child, bg)) {
                child.setBackground(new GlassDrawable(bar, child, bg));
                swell(child);
            } else {
                scan(bar, child, depth + 1);
            }
        }
    }

    // ------------------------------------------------------------------ modo pílula

    /**
     * Pílula única: o vidro vai no contêiner dos botões (não em cada botão) e os fundos dos
     * botões são limpos — inclusive se o app recolocar algum fundo depois (a limpeza roda a
     * cada scan; o contêiner já embrulhado não é re-embrulhado). Sem swell no modo pílula.
     */
    private static void scanPill(View bar) {
        ViewGroup container = findPillContainer(bar, 0);
        if (container == null) return;
        try {
            Drawable bg = container.getBackground();
            if (!(bg instanceof GlassDrawable)) {
                Drawable base = (bg != null && visiblyFilled(bg)) ? bg : darkBase(container, false);
                container.setBackground(new GlassDrawable(bar, container, base));
            }
            // Aba selecionada: o app marca exatamente um filho clicável com isSelected=true
            // (diagnosticado em aparelho, task-ind: sel rotaciona 0/1/2 com o toque). Sem sinal
            // ou sinal ambíguo num scan, o indicador mantém a última posição válida (não pisca).
            View selected = null;
            int selectedCount = 0;
            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (!child.isClickable()) continue;
                if (child.isSelected()) { selected = child; selectedCount++; }
                Drawable childBg = child.getBackground();
                if (childBg != null && !(childBg instanceof GlassDrawable)) {
                    child.setBackground(null);
                }
                // O fundo-squircle de cada botão pode morar num descendente do tamanho exato
                // do botão (ex.: ConstraintLayout tab_item_root 156x156 dentro do botão
                // clicável 156x156, provado em aparelho no P2): sem limpar esse descendente,
                // os 3 squircles desenham por cima da pílula. Só o mesmo tamanho conta —
                // descendentes menores (avatar, ícones) ficam intactos.
                clearEqualSizeDescendantBgs(child, child, 0);
            }
            if (selectedCount == 1 && selected != null && selected.getWidth() > 0) {
                updateTabIndicator(container, selected);
            }
        } catch (Throwable ignored) {
            // sem pílula neste scan; o próximo tenta de novo
        }
    }

    /**
     * Instala/atualiza o indicador de aba ativa como foreground do contêiner da pílula.
     * Só instala se o contêiner não tiver foreground próprio do app (não sobrescreve às cegas);
     * um foreground nosso já instalado é reutilizado.
     */
    private static void updateTabIndicator(ViewGroup container, View selected) {
        TabIndicator ind;
        synchronized (INDICATORS) {
            ind = INDICATORS.get(container);
        }
        Drawable fg = container.getForeground();
        if (fg instanceof TabIndicator) {
            ind = (TabIndicator) fg;
        } else if (fg != null) {
            return; // foreground do app: não mexer
        } else {
            if (ind == null) ind = new TabIndicator(density(container));
            container.setForeground(ind);
        }
        synchronized (INDICATORS) {
            INDICATORS.put(container, ind);
        }
        float centerX = selected.getLeft() + selected.getWidth() / 2f;
        ind.moveTo(centerX, selected.getWidth() * 0.38f);
    }

    /**
     * Limpa o fundo de descendentes do botão clicável com o MESMO tamanho (largura e altura)
     * dele — é onde o app esconde o squircle de cada aba. Roda a cada scan (o app pode
     * recolocar o fundo ao trocar de aba). Nunca alcança o contêiner (ancestral), então o
     * GlassDrawable da pílula jamais é limpo aqui; um GlassDrawable obsoleto num descendente
     * é limpo junto.
     */
    private static void clearEqualSizeDescendantBgs(View button, View view, int depth) {
        if (depth > MAX_DEPTH || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child.getWidth() == button.getWidth() && child.getHeight() == button.getHeight()
                    && child.getWidth() > 0 && child.getBackground() != null) {
                child.setBackground(null);
            }
            clearEqualSizeDescendantBgs(button, child, depth + 1);
        }
    }

    /** Primeiro ViewGroup descendente da barra com >= 3 filhos visíveis clicáveis lado a lado. */
    private static ViewGroup findPillContainer(View view, int depth) {
        if (depth > MAX_DEPTH || !(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (!(child instanceof ViewGroup)) continue;
            if (countClickableChildren((ViewGroup) child) >= 3) return (ViewGroup) child;
            ViewGroup found = findPillContainer(child, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static int countClickableChildren(ViewGroup group) {
        if (group.getWidth() <= 0 || group.getHeight() <= 0) return 0;
        int count = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE && child.isClickable()
                    && child.getWidth() > 0 && child.getHeight() > 0) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------------ modo menu

    /**
     * Vidro nos itens do menu circular: embrulha o fundo do IconView de cada ContextMenuItemView
     * uma vez (quem já tem GlassDrawable é pulado). IconView sem fundo visível recebe base oval
     * escura sintetizada, embrulhada do mesmo jeito. Mesmas camadas/constantes do modo separado.
     */
    private static void scanMenu(View menu, View view, int depth) {
        if (depth > MAX_DEPTH || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (MENU_ITEM_CLASS.equals(child.getClass().getName())) {
                wrapMenuItem(menu, child);
            } else {
                scanMenu(menu, child, depth + 1);
            }
        }
    }

    /**
     * O ContextMenuItemView é um overlay em tela cheia (1220x2712) posicionado por translação:
     * o círculo visível é o seu filho IconView (campo k), não o item. Por isso o vidro vai no
     * IconView — embrulhar o item desenharia o vidro nas bounds da tela inteira.
     */
    private static void wrapMenuItem(View menu, View item) {
        try {
            View icon = findMenuIcon(item, 0);
            if (icon == null) return; // ícone ainda não montado; o próximo scan tenta de novo
            if (icon.getWidth() <= 0 || icon.getHeight() <= 0) return; // mede no próximo scan
            Drawable bg = icon.getBackground();
            if (bg instanceof GlassDrawable) return; // já embrulhado
            Drawable base = (bg != null && visiblyFilled(bg)) ? bg : darkBase(icon, true);
            icon.setBackground(new GlassDrawable(menu, icon, base));
        } catch (Throwable ignored) {
            // item fica como no app original neste scan
        }
    }

    /** Primeiro descendente IconView (com.pinterest.ui.text.IconView) na subárvore do item. */
    private static View findMenuIcon(View view, int depth) {
        if (depth > MAX_DEPTH || !(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == null) continue;
            String name = child.getClass().getName();
            if (MENU_ICON_CLASS.equals(name)
                    || (name.startsWith("com.pinterest.ui.text.") && "IconView".equals(child.getClass().getSimpleName()))) {
                return child;
            }
            View found = findMenuIcon(child, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    /** Base escura para contêiner/item sem fundo visível; a TranslucentLayer ajusta o alpha. */
    private static GradientDrawable darkBase(View v, boolean oval) {
        GradientDrawable base = new GradientDrawable();
        base.setShape(oval ? GradientDrawable.OVAL : GradientDrawable.RECTANGLE);
        base.setColor(0xff2a2a2c);
        if (!oval && v.getHeight() > 0) {
            try {
                base.setCornerRadius(v.getHeight() / 2f);
            } catch (Throwable ignored) {
                // o raio da pílula também sai da proporção em cornerRadius()
            }
        }
        return base;
    }

    /** Swell ao trocar de aba: a view pulsa de 0.92 para 1.0 com overshoot. Sem touch listener. */
    private static void swell(final View v) {
        try {
            synchronized (SWELLS) {
                if (SWELLS.containsKey(v)) return;
                SWELLS.put(v, null);
            }
            v.setPivotX(v.getWidth() / 2f);
            v.setPivotY(v.getHeight() / 2f);
            final ValueAnimator anim = ValueAnimator.ofFloat(0.92f, 1.0f);
            anim.setDuration(260);
            anim.setInterpolator(new OvershootInterpolator(1.6f));
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    float s = (Float) a.getAnimatedValue();
                    v.setScaleX(s);
                    v.setScaleY(s);
                }
            });
            anim.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator a) { clearSwell(v, anim); }
                @Override public void onAnimationCancel(Animator a) { clearSwell(v, anim); }
            });
            synchronized (SWELLS) { SWELLS.put(v, anim); }
            anim.start();
        } catch (Throwable ignored) {
            clearSwell(v, null);
            // sem animação: o estado novo vale igual
        }
    }

    private static void clearSwell(View v, ValueAnimator anim) {
        try {
            v.setScaleX(1f);
            v.setScaleY(1f);
        } catch (Throwable ignored) {
            // view já descartada
        }
        try {
            synchronized (SWELLS) {
                if (SWELLS.get(v) == anim) SWELLS.remove(v);
            }
        } catch (Throwable ignored) {
            // mapa já limpo
        }
    }

    /** O fundo é um "botão" quando é visível de verdade, tem tamanho de botão e não é a barra inteira. */
    private static boolean qualifies(View bar, View v, Drawable bg) {
        if (bg == null) return false;
        float d = density(v);
        int w = v.getWidth();
        int h = v.getHeight();
        if (w < MIN_SIZE_DP * d || h < MIN_SIZE_DP * d) return false;
        if (w > bar.getWidth() * MAX_WIDTH_FRACTION) return false;
        return visiblyFilled(bg);
    }

    /** Desenha uma cópia do fundo num bitmap minúsculo e confere se o centro realmente tem cor.
     *  Evita aplicar vidro em fundos só de "ripple" (toque), que não desenham nada parado. */
    private static boolean visiblyFilled(Drawable bg) {
        try {
            Drawable.ConstantState state = bg.getConstantState();
            if (state == null) return false;
            Drawable copy = state.newDrawable().mutate();
            Bitmap probe = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
            copy.setBounds(0, 0, 16, 16);
            copy.draw(new Canvas(probe));
            return Color.alpha(probe.getPixel(8, 8)) >= 48;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ------------------------------------------------------------------ auxiliares

    /** Só busca (o desenho do vidro não pode trocar o modo de um snapshot já registrado). */
    private static synchronized Snapshot snapshotFor(View anchor) {
        Snapshot s = SNAPSHOTS.get(anchor);
        if (s == null) {
            s = new Snapshot(anchor, MODE_SEPARATE);
            SNAPSHOTS.put(anchor, s);
        }
        return s;
    }

    private static synchronized Snapshot snapshotFor(View anchor, int mode) {
        Snapshot s = SNAPSHOTS.get(anchor);
        if (s == null) {
            s = new Snapshot(anchor, mode);
            SNAPSHOTS.put(anchor, s);
        } else {
            s.mode = mode;
        }
        return s;
    }

    private static float density(View v) {
        return v.getResources().getDisplayMetrics().density;
    }

    /** Raio dos cantos do fundo original; se não der para saber, estima pela proporção. */
    private static float cornerRadius(Drawable base, int w, int h) {
        float max = Math.min(w, h) / 2f;
        try {
            Outline outline = new Outline();
            base.getOutline(outline); // Drawable.getOutline(Outline) é void; outline vazio tem raio -1
            float r = outline.getRadius();
            if (r > 0f) return Math.min(r, max);
        } catch (Throwable ignored) {
            // usa a estimativa abaixo
        }
        // Pílula comprida = cantos totalmente redondos; botão quase quadrado = cantos menores.
        return (w >= h * 1.6f || h >= w * 1.6f) ? max : Math.min(max, Math.min(w, h) * 0.3f);
    }

    // ------------------------------------------------------------------ captura do que fica atrás

    /**
     * Guarda uma imagem pequena (e portanto suave) do que está atrás da view âncora (barra ou
     * menu) e vigia os alvos do vidro dentro dela. A captura esconde a própria âncora durante
     * o desenho, para o vidro não capturar a si mesmo.
     */
    private static final class Snapshot implements ViewTreeObserver.OnPreDrawListener {
        /** true enquanto a tela está sendo desenhada na captura: o vidro não se desenha de novo. */
        static boolean capturing;

        private final View anchor;
        private int mode;
        private Bitmap bitmap;
        private Canvas canvas;
        private int[] pixels;
        private long lastCapture;
        private long lastScan;
        private int lastHash;
        private final int[] location = new int[2];
        private final int[] origin = new int[2];

        Snapshot(View anchor, int mode) {
            this.anchor = anchor;
            this.mode = mode;
        }

        Bitmap bitmap() {
            return bitmap;
        }

        /** Posição da âncora na janela, da última captura. */
        int originX() { return origin[0]; }
        int originY() { return origin[1]; }

        @Override
        public boolean onPreDraw() {
            try {
                if (capturing) return true;
                long now = SystemClock.uptimeMillis();
                if (now - lastScan >= SCAN_INTERVAL_MS) {
                    lastScan = now;
                    if (mode == MODE_PILL) {
                        scanPill(anchor);
                    } else if (mode == MODE_MENU) {
                        scanMenu(anchor, anchor, 0);
                    } else {
                        scan(anchor, anchor, 0);
                    }
                }
                if (BLUR && now - lastCapture >= CAPTURE_INTERVAL_MS) {
                    lastCapture = now;
                    capture();
                }
            } catch (Throwable ignored) {
                // nunca atrapalha o desenho da tela
            }
            return true;
        }

        private void capture() {
            int w = anchor.getWidth();
            int h = anchor.getHeight();
            if (w <= 0 || h <= 0 || !anchor.isShown()) return;
            int sw = Math.max(1, w / BLUR_SCALE);
            int sh = Math.max(1, h / BLUR_SCALE);
            if (bitmap == null || bitmap.getWidth() != sw || bitmap.getHeight() != sh) {
                bitmap = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
                canvas = new Canvas(bitmap);
                pixels = new int[sw * sh];
                lastHash = 0;
            }
            anchor.getLocationInWindow(location);
            origin[0] = location[0];
            origin[1] = location[1];
            bitmap.eraseColor(Color.TRANSPARENT);
            canvas.save();
            canvas.scale(1f / BLUR_SCALE, 1f / BLUR_SCALE);
            canvas.translate(-location[0], -location[1]);
            // Esconde a própria âncora durante a captura: sem isso a imagem atrás dos alvos
            // é o próprio vidro (base translúcida + ícones) sobre o pin, e o desfoque converge
            // para um cinza-escuro uniforme sem deixar o fundo passar.
            int prevVis = anchor.getVisibility();
            capturing = true;
            try {
                anchor.setVisibility(View.INVISIBLE);
                anchor.getRootView().draw(canvas);
            } finally {
                anchor.setVisibility(prevVis);
                capturing = false;
                canvas.restore();
            }
            // Só redesenha se a imagem mudou: com a tela parada não há custo nem laço de redesenho.
            bitmap.getPixels(pixels, 0, sw, 0, 0, sw, sh);
            int hash = 1;
            for (int p : pixels) hash = 31 * hash + p;
            if (hash != lastHash) {
                lastHash = hash;
                anchor.invalidate();
            }
        }
    }

    // ------------------------------------------------------------------ indicador de aba ativa (só pílula)

    /**
     * Barrinha branca arredondada sob o ícone da aba ativa, como foreground do contêiner da
     * pílula. Primeiro posicionamento nasce no lugar certo (sem animação); trocas de aba
     * deslizam em 400ms com OvershootInterpolator(1.2). Cancel externo faz snap para o alvo —
     * nunca deixa posição intermediária errada. Não guarda a view (só a densidade capturada).
     */
    private static final class TabIndicator extends Drawable {
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();
        private float centerX = -1f;
        private float targetCenterX = -1f;
        private float barWidth;
        private ValueAnimator anim;

        TabIndicator(float density) {
            this.density = density;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(230, 255, 255, 255));
        }

        void moveTo(float target, float width) {
            barWidth = width;
            // Mesmo alvo de novo (rescan a cada 250ms durante o slide de 400ms): NÃO
            // reiniciar a animação — cancelar+reiniciar a cada scan truncaria o overshoot
            // sem parar e manteria frames/scans em loop. Animação em andamento continua
            // rumo ao mesmo alvo; parada, só faz snap fino.
            if (centerX >= 0f && Math.abs(target - targetCenterX) < 0.5f) {
                if (anim == null || !anim.isRunning()) {
                    centerX = target;
                    invalidateSelf();
                }
                return;
            }
            targetCenterX = target;
            if (centerX < 0f) { // primeira instalação: nasce na posição certa
                centerX = target;
                invalidateSelf();
                return;
            }
            if (Math.abs(centerX - target) < 0.5f && (anim == null || !anim.isRunning())) {
                centerX = target;
                invalidateSelf();
                return;
            }
            stopAnimKeepPosition();
            final float from = centerX;
            final float to = target;
            ValueAnimator a = ValueAnimator.ofFloat(from, to);
            a.setDuration(400);
            a.setInterpolator(new OvershootInterpolator(1.2f));
            a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator animation) {
                    centerX = (Float) animation.getAnimatedValue();
                    invalidateSelf();
                }
            });
            a.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    centerX = to;
                    anim = null;
                    invalidateSelf();
                }
                @Override public void onAnimationCancel(Animator animation) {
                    centerX = to; // snap p/ alvo: sem posição intermediária errada
                    anim = null;
                    invalidateSelf();
                }
            });
            anim = a;
            a.start();
        }

        private void stopAnimKeepPosition() {
            if (anim != null && anim.isRunning()) {
                anim.removeAllListeners(); // nosso cancel faria snap p/ alvo antigo
                anim.cancel();
            }
            anim = null;
        }

        @Override
        public void draw(Canvas c) {
            if (Snapshot.capturing || centerX < 0f) return;
            try {
                Rect b = getBounds();
                if (b.isEmpty() || barWidth <= 0f) return;
                float h = 4f * density;
                float bottom = b.bottom - 10f * density;
                rect.set(centerX - barWidth / 2f, bottom - h, centerX + barWidth / 2f, bottom);
                float r = h / 2f;
                path.reset();
                path.addRoundRect(rect, r, r, Path.Direction.CW);
                c.drawPath(path, paint);
            } catch (Throwable ignored) {
                // sem barrinha neste quadro
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // ------------------------------------------------------------------ desenho do vidro

    /** Fundo de vidro: [desfoque, fundo base translúcido, brilho e borda]. */
    private static final class GlassDrawable extends LayerDrawable {
        GlassDrawable(View anchor, View target, Drawable base) {
            super(new Drawable[] {
                    new BlurLayer(anchor, target, base),
                    new TranslucentLayer(base),
                    new RimLayer(target, base),
            });
        }
    }

    /**
     * Camada 2: fundo original com alpha TINT_ALPHA via saveLayer do canvas.
     * NÃO usar Drawable.setAlpha aqui: testado no aparelho que o alpha do GradientDrawable
     * mutado era ignorado nesta montagem (base opaca mesmo com alpha 0) — o alpha do
     * saveLayer é do canvas e não depende disso.
     */
    private static final class TranslucentLayer extends Drawable {
        private final Drawable copy;
        private final Paint alphaPaint = new Paint();
        private int alpha = TINT_ALPHA;

        TranslucentLayer(Drawable base) {
            Drawable c = null;
            try {
                Drawable.ConstantState state = base.getConstantState();
                if (state != null) c = state.newDrawable().mutate();
            } catch (Throwable ignored) {
                c = null;
            }
            this.copy = c;
            alphaPaint.setAlpha(alpha);
        }

        @Override
        public void draw(Canvas c) {
            if (copy == null || Snapshot.capturing) return;
            try {
                Rect b = getBounds();
                if (b.isEmpty()) return;
                int save = c.saveLayer(b.left, b.top, b.right, b.bottom, alphaPaint);
                try {
                    copy.setBounds(b);
                    copy.draw(c);
                } finally {
                    c.restoreToCount(save);
                }
            } catch (Throwable ignored) {
                // sem tint neste quadro
            }
        }

        @Override public void setAlpha(int a) { alpha = a; alphaPaint.setAlpha(a); }
        @Override public boolean setState(int[] state) {
            boolean changed = super.setState(state);
            if (copy != null) {
                changed = copy.setState(state) || changed;
                invalidateSelf();
            }
            return changed;
        }
        @Override public void setColorFilter(ColorFilter colorFilter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Camada 1: a imagem desfocada do que está atrás, recortada no formato exato do fundo original. */
    private static final class BlurLayer extends Drawable {
        private final View anchor;
        private final View target;
        private final Drawable base;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Rect dst = new Rect();
        private final int[] loc = new int[2];
        private final Path pill = new Path();
        private final RectF pillRect = new RectF();
        private int pillW = -1;
        private int pillH = -1;
        private float pillRadius;

        BlurLayer(View anchor, View target, Drawable base) {
            this.anchor = anchor;
            this.target = target;
            this.base = base;
            // Saturação do fundo via filtro do paint (o caminho direto não tem RenderEffect).
            try {
                ColorMatrix saturate = new ColorMatrix();
                saturate.setSaturation(SATURATION);
                paint.setColorFilter(new ColorMatrixColorFilter(saturate));
            } catch (Throwable ignored) {
                // sem saturação: vale a captura como está
            }
        }

        /** Clip no formato do fundo original (rounded rect), refeito só quando o tamanho muda. */
        private Path pillPath(Rect b) {
            if (pillW != b.width() || pillH != b.height()) {
                pillW = b.width();
                pillH = b.height();
                pillRadius = cornerRadius(base, b.width(), b.height());
            }
            pillRect.set(b);
            pill.reset();
            pill.addRoundRect(pillRect, pillRadius, pillRadius, Path.Direction.CW);
            return pill;
        }

        @Override
        public void draw(Canvas c) {
            if (!BLUR || Snapshot.capturing) return;
            try {
                Snapshot snap = snapshotFor(anchor);
                Bitmap bmp = snap.bitmap();
                Rect b = getBounds();
                if (bmp == null || b.isEmpty()) return;

                // Onde a captura (que cobre a âncora inteira) cai, em relação ao alvo.
                target.getLocationInWindow(loc);
                int left = b.left + snap.originX() - loc[0];
                int top = b.top + snap.originY() - loc[1];
                dst.set(left, top, left + anchor.getWidth(), top + anchor.getHeight());

                // Caminho direto: captura reduzida (BLUR_SCALE) esticada = desfoque;
                // saturação pelo filtro do paint. O caminho via RenderNode+RenderEffect
                // foi testado no Poco X6 (API 36) e não desenhou pixel algum (fix round 2),
                // então o direto é o caminho oficial. Recorte por clipPath (a antiga máscara
                // DST_IN apagava o interior no aparelho).
                int save = c.save();
                try {
                    c.clipPath(pillPath(b));
                    c.drawBitmap(bmp, null, dst, paint);
                } finally {
                    c.restoreToCount(save);
                }
            } catch (Throwable ignored) {
                // sem desfoque neste quadro
            }
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter colorFilter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Camada 3: brilho no topo e borda de luz com degradê (mais forte em cima, à esquerda). */
    private static final class RimLayer extends Drawable {
        private final View target;
        private final Drawable base;
        private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        RimLayer(View target, Drawable base) {
            this.target = target;
            this.base = base;
            rim.setStyle(Paint.Style.STROKE);
        }

        @Override
        public void draw(Canvas c) {
            if (Snapshot.capturing) return;
            try {
                Rect b = getBounds();
                if (b.isEmpty()) return;
                float stroke = Math.max(1f, RIM_DP * density(target));
                float r = cornerRadius(base, b.width(), b.height());

                // Brilho: branco suave no topo que some até o meio.
                rect.set(b);
                sheen.setShader(new LinearGradient(
                        0f, b.top, 0f, b.top + b.height() * 0.6f,
                        Color.argb(SHEEN_ALPHA, 255, 255, 255), Color.argb(0, 255, 255, 255),
                        Shader.TileMode.CLAMP));
                c.drawRoundRect(rect, r, r, sheen);

                // Borda: degradê diagonal, luz forte no canto superior esquerdo.
                rim.setStrokeWidth(stroke);
                rim.setShader(new LinearGradient(
                        b.left, b.top, b.right, b.bottom,
                        Color.argb(RIM_ALPHA, 255, 255, 255), Color.argb(RIM_ALPHA / 8, 255, 255, 255),
                        Shader.TileMode.CLAMP));
                rect.inset(stroke / 2f, stroke / 2f);
                float rr = Math.max(0f, r - stroke / 2f);
                c.drawRoundRect(rect, rr, rr, rim);
            } catch (Throwable ignored) {
                // sem brilho neste quadro
            }
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter colorFilter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
