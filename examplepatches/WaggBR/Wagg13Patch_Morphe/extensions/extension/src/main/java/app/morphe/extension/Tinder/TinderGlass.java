package app.morphe.extension.tinder.patches;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.RadioButton;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * "Liquid glass" na interface principal do Tinder 17.46.1: barra de abas flutuante, gamepad
 * do swipe (pílula + discos com glow) e cabeçalho (círculos laterais + segmented control).
 *
 * <p>Motor de backdrop blur adaptado do {@code GlassNavBar} do Pinterest (já validado neste
 * aparelho): uma captura reduzida da tela inteira (sem as superfícies de vidro) é desenhada
 * desfocada e saturada atrás de cada alvo, recortada no formato dele, com tint escuro por
 * cima, brilho especular no topo, borda de luz em degradê diagonal e glow radial opcional.
 * O caminho RenderNode/RenderEffect não desenhou nada no Poco X6, por isso a captura.
 *
 * <p>Sem detecção de tema: o vidro é sempre escuro (referência é vidro escuro sobre foto).
 * A versão anterior adivinhava "superfície clara" pelo tema da barra e rendia cinza chapado.
 *
 * <p>Entradas (bytecode no fim dos construtores, ver TinderGlassPatch):
 * {@link #nav(View)} = BottomTabLayout; {@link #gamepad(View)} = GamepadView.
 * Tudo na thread principal, idempotente, qualquer erro vira log e o visual original fica.
 */
@SuppressWarnings("unused")
public final class TinderGlass {
    private static final String TAG = "TinderGlass";
    private static final String CARD_VIEW = "androidx.cardview.widget.CardView";

    // Tints (ARGB) por superfície.
    private static final int TINT_NAV = 0x9E000000;        // barra de abas: preto 62%
    private static final int TINT_PAD = 0x8C000000;        // pílula do gamepad: preto 55%
    private static final int TINT_HEADER = 0x8F000000;     // segmented control: preto 56%
    private static final int TINT_HEADER_CIRCLE = 0xA6000000; // círculos do topo: preto 65%
    private static final int TINT_DISC = 0x14FFFFFF;       // discos do gamepad: branco 8%
    private static final int TINT_CHIP_SELECTED = 0x33FFFFFF; // chip selecionado: branco 20%

    private static final float SATURATION = 1.7f;
    private static final int BLUR_SCALE = 14;
    private static final long CAPTURE_INTERVAL_MS = 50;
    private static final long SCAN_INTERVAL_MS = 200;
    private static final int MAX_DEPTH = 10;

    /** Glow por botão do gamepad, na ordem esquerda→direita (rewind, pass, superlike, like, boost/block). */
    private static final int[] DISC_GLOWS = {
            0x00000000,
            0x40FF5A7A,
            0x8C4D9FFF,
            0xB3FF2E63,
            0x00000000,
    };
    private static final int GLOW_BOOST = 0x59FF2E63;
    private static final int PINK = 0xFFFF2E63;

    private static final Set<View> MARGINS_DONE =
            Collections.newSetFromMap(new WeakHashMap<View, Boolean>());
    private static final Set<View> ANCHORS_HIDDEN =
            Collections.newSetFromMap(new WeakHashMap<View, Boolean>());
    private static final Set<ViewGroup> PADS =
            Collections.newSetFromMap(new WeakHashMap<ViewGroup, Boolean>());
    private static final Set<View> HEADER_ROOTS =
            Collections.newSetFromMap(new WeakHashMap<View, Boolean>());
    private static final Set<View> NAVS =
            Collections.newSetFromMap(new WeakHashMap<View, Boolean>());
    private static final Map<View, Boolean> CHIP_SELECTED =
            new WeakHashMap<View, Boolean>();
    private static final Map<View, Integer> CHIP_SURFACE =
            new WeakHashMap<View, Integer>();
    private static final Map<View, GlassDrawable> NAV_DRAWABLES =
            new WeakHashMap<View, GlassDrawable>();
    private static View lastSelectedNavItem;
    private static int profileBtnId = -1;

    private TinderGlass() {
    }

    // ------------------------------------------------------------------ entradas

    public static void nav(final View bar) {
        try {
            if (bar == null) return;
            // A BottomTabLayout (c25) herda 56dp de android:minHeight, mas o construtor instala
            // um listener de insets (cr9.n + k20.g) que soma o systemWindowInsetBottom ao
            // paddingBottom; o onMeasure então mede padding + minHeight = 72dp. Substituir o
            // listener por um no-op zera esse padding e devolve a barra ao piso real de 56dp.
            // Sem isso, nenhuma mudança de minHeight/LayoutParams reduz a altura (o menu interno
            // também trava em 56dp).
            bar.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    return insets;
                }
            });
            bar.setPadding(0, 0, 0, 0);
            bar.setMinimumHeight(dp(bar.getContext(), 56));
            bar.requestLayout();
            NAVS.add(bar);
            ANCHORS_HIDDEN.add(bar);
            bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    try {
                        if (!(v.getBackground() instanceof GlassDrawable)) {
                            v.setBackground(navDrawableFor(v));
                        }
                        v.setClipToOutline(true);
                        v.setOutlineProvider(new ViewOutlineProvider() {
                            @Override
                            public void getOutline(View view, Outline outline) {
                                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                                        view.getHeight() / 2f);
                            }
                        });
                        v.setElevation(0f);
                        applyFloatingMargins(v);
                        registerEngine(v);
                        ensureOverlay(v);
                        styleHeader(v);
                    } catch (Throwable t) {
                        Log.w(TAG, "nav attach", t);
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    try {
                        v.getViewTreeObserver().removeOnPreDrawListener(ENGINE_TICK);
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "nav", t);
        }
    }

    public static void gamepad(final View pad) {
        try {
            if (!(pad instanceof ViewGroup) || PADS.contains(pad)) return;
            PADS.add((ViewGroup) pad);
            ANCHORS_HIDDEN.add(pad);
            pad.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    try {
                        applyPadBackground(v);
                        scanGamepads();
                    } catch (Throwable t) {
                        Log.w(TAG, "gamepad attach", t);
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "gamepad", t);
        }
    }

    private static void applyFloatingMargins(View bar) {
        try {
            ViewGroup.LayoutParams lp = bar.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams && MARGINS_DONE.add(bar)) {
                ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) lp;
                Context ctx = bar.getContext();
                // 16dp deixa a barra com o mesmo respiro da referência até a home indicator
                // (24px na referência escalados para a altura nova ≈ 19px neste aparelho).
                m.setMargins(dp(ctx, 12), m.topMargin, dp(ctx, 12), dp(ctx, 16));
                bar.setLayoutParams(m);
            }
        } catch (Throwable t) {
            Log.w(TAG, "margins", t);
        }
    }

    private static void applyPadBackground(View pad) {
        Drawable bg = pad.getBackground();
        if (bg instanceof InsetDrawable
                && ((InsetDrawable) bg).getDrawable() instanceof GlassDrawable) {
            return;
        }
        Context ctx = pad.getContext();
        GlassDrawable glass = new GlassDrawable(pad, TINT_PAD, 0);
        pad.setBackground(new InsetDrawable(glass, dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8)));
    }

    // ------------------------------------------------------------------ cabeçalho

    private static void styleHeader(View anchor) {
        try {
            View root = anchor.getRootView();
            View header = findByName(root, "contextual_top_nav_container");
            if (header != null) {
                HEADER_ROOTS.add(header);
                ANCHORS_HIDDEN.add(header);
            }
            scanHeader();
        } catch (Throwable t) {
            Log.w(TAG, "header", t);
        }
    }

    private static void scanHeader() {
        for (View header : new ArrayList<View>(HEADER_ROOTS)) {
            try {
                scanHeaderRoot(header);
            } catch (Throwable t) {
                Log.w(TAG, "header scan", t);
            }
        }
    }

    private static void scanHeaderRoot(View header) {
        Context ctx = header.getContext();
        if (ctx == null) return;

        // Segmented control do meio: pílula escura + chip selecionado claro.
        View middle = findByName(header, "middle_container");
        if (middle != null) {
            if (!(middle.getBackground() instanceof GlassDrawable)) {
                middle.setBackground(new GlassDrawable(middle, TINT_HEADER, 0));
            }
            applyChipGlass(middle, resolveCheckedId(middle), 0);
        }

        // Círculo da esquerda (filtros/engrenagem): vidro escuro no próprio ImageView.
        View start = findByName(header, "start_contextual_nav_item_container");
        if (start instanceof ViewGroup) {
            View first = ((ViewGroup) start).getChildCount() > 0
                    ? ((ViewGroup) start).getChildAt(0) : null;
            if (first != null && !(first.getBackground() instanceof GlassDrawable)) {
                first.setBackground(new GlassDrawable(first, TINT_HEADER_CIRCLE, 0));
            }
        }

        // Direita: disco do boost (com glow rosa) quando é o boost; senão, círculos dos filhos.
        View end = findByName(header, "end_contextual_nav_item_container");
        if (end != null) {
            View boost = findByName(end, "boost_button");
            List<View> cards = new ArrayList<View>();
            collectByClass(boost != null ? boost : end, CARD_VIEW, cards, 0);
            if (!cards.isEmpty()) {
                for (View card : cards) {
                    makeDiscTransparent(card);
                    View frame = card.getParent() instanceof View ? (View) card.getParent() : null;
                    if (frame != null && !(frame.getBackground() instanceof GlassDrawable)) {
                        frame.setBackground(new GlassDrawable(frame, TINT_HEADER_CIRCLE, GLOW_BOOST));
                    }
                }
            } else if (boost == null && end instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) end;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View child = g.getChildAt(i);
                    if (child != null && child.getWidth() > 0
                            && Math.abs(child.getWidth() - child.getHeight()) <= child.getWidth() / 4
                            && !(child.getBackground() instanceof GlassDrawable)) {
                        child.setBackground(new GlassDrawable(child, TINT_HEADER_CIRCLE, 0));
                    }
                }
            }
        }
    }

    /**
     * Id do chip marcado: procura para BAIXO a partir do contêiner um ChipGroup/RadioGroup
     * (getCheckedChipId/getCheckedRadioButtonId por reflexão). -1 se não houver nenhum.
     */
    private static int resolveCheckedId(View view) {
        int depth = 0;
        List<View> level = new ArrayList<View>();
        level.add(view);
        while (!level.isEmpty() && depth <= 5) {
            List<View> next = new ArrayList<View>();
            for (View v : level) {
                for (String name : new String[]{"getCheckedChipId", "getCheckedRadioButtonId"}) {
                    try {
                        Method m = v.getClass().getMethod(name);
                        if (m.getReturnType() == Integer.TYPE || m.getReturnType() == Object.class) {
                            Object r = m.invoke(v);
                            if (r instanceof Number && ((Number) r).intValue() != -1) {
                                return ((Number) r).intValue();
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (v instanceof ViewGroup) {
                    ViewGroup g = (ViewGroup) v;
                    for (int i = 0; i < g.getChildCount(); i++) next.add(g.getChildAt(i));
                }
            }
            level = next;
            depth++;
        }
        return -1;
    }

    /** Chip do Material não é RadioButton de verdade (só anuncia assim na acessibilidade). */
    private static boolean isChip(View v) {
        if (v instanceof RadioButton) return true;
        for (Class<?> c = v.getClass(); c != null; c = c.getSuperclass()) {
            if ("com.google.android.material.chip.Chip".equals(c.getName())) return true;
        }
        return false;
    }

    private static boolean chipIsChecked(View v) {
        if (v instanceof RadioButton) return ((CompoundButton) v).isChecked();
        try {
            Method m = v.getClass().getMethod("isChecked");
            Object r = m.invoke(v);
            return r instanceof Boolean && (Boolean) r;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isOurGlassBg(Drawable bg) {
        if (bg instanceof GlassDrawable) return true;
        return bg instanceof InsetDrawable
                && ((InsetDrawable) bg).getDrawable() instanceof GlassDrawable;
    }

    /** Cor da superfície do Chip do Material (setChipBackgroundColor), se ele expuser a API. */
    private static void applyChipSurface(View chip, int argb) {
        Integer cur = CHIP_SURFACE.get(chip);
        if (cur != null && cur.intValue() == argb) return;
        try {
            Method m = chip.getClass().getMethod("setChipBackgroundColor", ColorStateList.class);
            m.invoke(chip, ColorStateList.valueOf(argb));
            CHIP_SURFACE.put(chip, argb);
        } catch (Throwable ignored) {
            // Chip sem essa API: vale só o background da View.
        }
    }

    private static void applyChipGlass(View view, int checkedId, int depth) {
        if (depth > MAX_DEPTH || !(view instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) view;
        for (int i = 0; i < g.getChildCount(); i++) {
            View child = g.getChildAt(i);
            if (child == null) continue;
            if (isChip(child)) {
                boolean selected = checkedId != -1 && child.getId() != View.NO_ID
                        ? child.getId() == checkedId
                        : chipIsChecked(child);
                Boolean prev = CHIP_SELECTED.get(child);
                if (prev == null || prev.booleanValue() != selected) {
                    CHIP_SELECTED.put(child, selected);
                    Log.i(TAG, "chip id=" + child.getId() + " selected=" + selected
                            + " checkedId=" + checkedId);
                }
                Drawable bg = child.getBackground();
                if (selected) {
                    if (!isOurGlassBg(bg)) {
                        // Pílula recuada dentro dos bounds do chip: respiro entre a borda do
                        // container e a pílula clara, em vez de encostar nela.
                        Context cctx = child.getContext();
                        child.setBackground(new InsetDrawable(
                                new GlassDrawable(child, TINT_CHIP_SELECTED, 0),
                                dp(cctx, 5), dp(cctx, 4), dp(cctx, 5), dp(cctx, 4)));
                    }
                    if (child.getForeground() instanceof GlassDrawable) {
                        child.setForeground(null);
                    }
                    // Superfície do delegate transparente: quem desenha a pílula é o
                    // background recuado acima (sob o texto, sem cobrir o respiro).
                    applyChipSurface(child, 0x00000000);
                } else {
                    // Só limpa o NOSSO vidro da seleção anterior; o fundo do app (dot etc.) fica.
                    if (isOurGlassBg(bg)) child.setBackground(null);
                    if (child.getForeground() instanceof GlassDrawable) {
                        child.setForeground(null);
                    }
                    if (CHIP_SURFACE.containsKey(child)) {
                        applyChipSurface(child, 0x00000000);
                    }
                }
            } else {
                applyChipGlass(child, checkedId, depth + 1);
            }
        }
    }

    // ------------------------------------------------------------------ gamepad

    private static Method cardSetColor;
    private static Method cardGetColor;
    private static Method cardSetElevation;
    private static boolean cardResolved;

    private static void resolveCard() {
        if (cardResolved) return;
        cardResolved = true;
        try {
            Class<?> c = Class.forName(CARD_VIEW);
            cardSetColor = c.getMethod("setCardBackgroundColor", int.class);
            cardGetColor = c.getMethod("getCardBackgroundColor");
            cardSetElevation = c.getMethod("setCardElevation", float.class);
        } catch (Throwable t) {
            Log.w(TAG, "CardView not resolvable", t);
        }
    }

    private static void makeDiscTransparent(View card) {
        resolveCard();
        if (cardSetColor == null) return;
        try {
            if (cardGetColor != null) {
                Object cur = cardGetColor.invoke(card);
                if (cur instanceof ColorStateList
                        && ((ColorStateList) cur).getDefaultColor() == 0x00000000) {
                    return;
                }
            }
            cardSetColor.invoke(card, 0x00000000);
            if (cardSetElevation != null) cardSetElevation.invoke(card, 0f);
        } catch (Throwable t) {
            Log.w(TAG, "disc transparent", t);
        }
    }

    private static void scanGamepads() {
        for (ViewGroup pad : new ArrayList<ViewGroup>(PADS)) {
            try {
                applyPadBackground(pad);
                List<View> cards = new ArrayList<View>();
                collectByClass(pad, CARD_VIEW, cards, 0);
                final int[] loc = new int[2];
                Collections.sort(cards, new Comparator<View>() {
                    @Override
                    public int compare(View a, View b) {
                        a.getLocationInWindow(loc);
                        int ax = loc[0];
                        b.getLocationInWindow(loc);
                        return ax - loc[0];
                    }
                });
                for (int i = 0; i < cards.size(); i++) {
                    View card = cards.get(i);
                    makeDiscTransparent(card);
                    View frame = card.getParent() instanceof View ? (View) card.getParent() : null;
                    int glow = i < DISC_GLOWS.length ? DISC_GLOWS[i] : 0;
                    if (frame != null && !(frame.getBackground() instanceof GlassDrawable)) {
                        frame.setBackground(new GlassDrawable(frame, TINT_DISC, glow));
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "gamepad scan", t);
            }
        }
    }

    // ------------------------------------------------------------------ aba ativa rosa

    private static GlassDrawable navDrawableFor(View nav) {
        GlassDrawable d = NAV_DRAWABLES.get(nav);
        if (d == null) {
            d = new GlassDrawable(nav, TINT_NAV, 0);
            NAV_DRAWABLES.put(nav, d);
        }
        return d;
    }

    private static final Map<View, BubbleOverlayView> OVERLAYS =
            new WeakHashMap<View, BubbleOverlayView>();


    /**
     * Overlay de tela do decor que desenha a bolha da aba ativa. A bolha fica dentro da barra,
     * mas continua aqui porque o background da barra é recortado no outline da pílula; a view
     * é não-clicável, então os toques passam para a barra normalmente.
     */
    private static BubbleOverlayView ensureOverlay(View nav) {
        BubbleOverlayView ov = OVERLAYS.get(nav);
        if (ov != null) return ov;
        try {
            View root = nav.getRootView();
            if (!(root instanceof ViewGroup) || ov != null) return ov;
            ov = new BubbleOverlayView(nav);
            ((ViewGroup) root).addView(ov,
                    new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
            OVERLAYS.put(nav, ov);
        } catch (Throwable t) {
            Log.w(TAG, "overlay", t);
            return null;
        }
        return ov;
    }

    /** Aba ativa da barra inferior em rosa com glow, como na referência. */
    private static void scanNavSelection() {
        for (View nav : new ArrayList<View>(NAVS)) {
            try {
                List<View> selected = new ArrayList<View>();
                collectSelected(nav, selected, 0);
                View sel = selected.size() == 1 ? selected.get(0) : null;
                // Sem aba selecionada ou com a barra fora de cena (detalhe de perfil), o
                // overlay precisa ser invalidado para apagar o último frame da bolha;
                // senão a cápsula fica congelada por cima da outra tela.
                BubbleOverlayView existing = OVERLAYS.get(nav);
                if (existing != null && !isNavEffectivelyVisible(nav)) {
                    existing.invalidate();
                }
                if (sel == null) continue;
                if (sel != lastSelectedNavItem) {
                    if (lastSelectedNavItem != null) {
                        clearNavItem(lastSelectedNavItem);
                    }
                    lastSelectedNavItem = sel;
                }
                tintNavItem(sel);
                // A geometria roda a cada varredura: é barata, o beginBubbleSlide só reinicia
                // a animação quando o alvo realmente muda e, assim, a bolha se ajusta quando o
                // contador da aba aparece depois do toque.
                syncBubble(nav, sel);
            } catch (Throwable t) {
                Log.w(TAG, "nav selection", t);
            }
        }
    }

    /**
     * A barra só sustenta a bolha quando está realmente em cena. No detalhe de perfil ela
     * continua VISIBLE nas mesmas coordenadas, apenas coberta pelo fragmento acima —
     * isShown/alpha/translação dela não bastam. Vale também para ancestrais (alpha e
     * translação acumulada) e para oclusão: um irmão posterior opaco cobrindo o centro
     * da barra significa outra tela por cima.
     */
    private static boolean isNavEffectivelyVisible(View nav) {
        if (nav == null || !nav.isShown() || nav.getAlpha() <= 0.99f
                || nav.getWindowVisibility() != View.VISIBLE) {
            return false;
        }
        int[] loc = new int[2];
        nav.getLocationInWindow(loc);
        int cx = loc[0] + nav.getWidth() / 2;
        int cy = loc[1] + nav.getHeight() / 2;
        Rect cover = new Rect();
        float accumulatedY = 0f;
        View current = nav;
        while (current != null) {
            if (current.getAlpha() <= 0.99f) return false;
            accumulatedY += current.getTranslationY();
            if (Math.abs(accumulatedY) >= 1f) return false;
            if (!(current.getParent() instanceof ViewGroup)) break;
            ViewGroup group = (ViewGroup) current.getParent();
            int index = group.indexOfChild(current);
            for (int i = index + 1; i < group.getChildCount(); i++) {
                View sibling = group.getChildAt(i);
                if (sibling == null || sibling instanceof BubbleOverlayView) continue;
                if (!sibling.isShown() || sibling.getAlpha() <= 0.99f) continue;
                if (sibling.getGlobalVisibleRect(cover) && cover.contains(cx, cy)) {
                    return false;
                }
            }
            current = group;
        }
        return true;
    }

    /** Calcula e aplica a cápsula da aba ativa, contida na barra. */
    private static void syncBubble(View nav, View sel) {
        BubbleOverlayView overlay = ensureOverlay(nav);
        if (overlay == null) return;
        if (!isNavEffectivelyVisible(nav)) {
            overlay.invalidate();
            return;
        }
        int[] ovLoc = new int[2];
        overlay.getLocationInWindow(ovLoc);
        int[] itemLoc = new int[2];
        sel.getLocationInWindow(itemLoc);
        int[] navLoc = new int[2];
        nav.getLocationInWindow(navLoc);
        float itemLeft = (itemLoc[0] - ovLoc[0]) + sel.getTranslationX();
        float cell = sel.getWidth();
        float barLeft = navLoc[0] - ovLoc[0];
        float barRight = barLeft + nav.getWidth();
        // Bolha da referência: ~0.956× a célula do item (≈219px numa célula de 230px),
        // centrada; nas abas das pontas ela encosta na ponta da barra.
        float halfW = cell * 0.478f;
        // Aba com contador: só nela a bolha alarga para as laterais, até o topo reto cobrir o
        // chip do número, para o aro passar acima do contador em vez de cortá-lo no canto.
        // O chip é detectado pela geometria (filho direto baixo, colado no topo do item),
        // não pelo nome da classe: o contador do Tinder tem ~0,3× a altura do item e começa
        // ~4% abaixo do topo, enquanto o container de conteúdo ocupa quase a altura toda.
        if (sel instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) sel;
            float centerX = itemLoc[0] + cell / 2f;
            float chipDx = -1f;
            for (int i = 0; i < g.getChildCount(); i++) {
                View child = g.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (child.getWidth() <= 0 || child.getHeight() <= 0) continue;
                if (child.getHeight() > sel.getHeight() * 0.6f) continue;
                int[] childLoc = new int[2];
                child.getLocationInWindow(childLoc);
                if (childLoc[1] - itemLoc[1] > sel.getHeight() * 0.2f) continue;
                chipDx = Math.max(chipDx, Math.max(
                        Math.abs(childLoc[0] - centerX),
                        Math.abs(childLoc[0] + child.getWidth() - centerX)));
            }
            float radius = nav.getHeight() / 2f;
            if (chipDx > 0f && radius + chipDx + dp(nav.getContext(), 2) > halfW) {
                halfW = Math.min(radius + chipDx + dp(nav.getContext(), 2),
                        nav.getWidth() / 2f - dp(nav.getContext(), 1));
            }
        }
        float bubbleW = halfW * 2f;
        float l = itemLeft + (cell - bubbleW) / 2f;
        float r = l + bubbleW;
        if (itemLeft <= barLeft + 1f) {
            l = barLeft + 1f;
            r = l + bubbleW;
        } else if (itemLeft + cell >= barRight - 1f) {
            r = barRight - 1f;
            l = r - bubbleW;
        }
        overlay.beginBubbleSlide(l, r);
    }

    private static void collectSelected(View view, List<View> out, int depth) {
        if (view == null || depth > MAX_DEPTH) return;
        if (view.isClickable() && view.isSelected()) out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                collectSelected(g.getChildAt(i), out, depth + 1);
            }
        }
    }

    private static void tintNavItem(View item) {
        if (!(item instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) item;
        for (int i = 0; i < g.getChildCount(); i++) {
            View child = g.getChildAt(i);
            if (child instanceof android.widget.ImageView) {
                android.widget.ImageView iv = (android.widget.ImageView) child;
                Drawable d = iv.getDrawable();
                // Foto (avatar da aba Perfil) não recebe filtro rosa.
                if (d != null && !(d instanceof android.graphics.drawable.BitmapDrawable)) {
                    iv.setColorFilter(PINK);
                }
            } else if (child instanceof android.widget.TextView) {
                ((android.widget.TextView) child).setTextColor(PINK);
            } else if (child instanceof ViewGroup) {
                tintNavItem(child);
            }
        }
        if (!(item.getForeground() instanceof GlowDrawable)) {
            item.setForeground(new GlowDrawable(PINK));
        }
    }

    private static void clearNavItem(View item) {
        if (!(item instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) item;
        for (int i = 0; i < g.getChildCount(); i++) {
            View child = g.getChildAt(i);
            if (child instanceof android.widget.ImageView) {
                ((android.widget.ImageView) child).setColorFilter(null);
            } else if (child instanceof ViewGroup) {
                clearNavItem(child);
            }
        }
        if (item.getForeground() instanceof GlowDrawable) {
            item.setForeground(null);
        }
    }

    /** Glow radial rosa atrás do ícone da aba ativa. */
    private static final class GlowDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int color;

        GlowDrawable(int color) {
            this.color = color;
        }

        @Override
        public void draw(Canvas c) {
            if (capturing) return;
            try {
                Rect b = getBounds();
                if (b.isEmpty()) return;
                float cx = b.exactCenterX();
                float cy = b.top + b.height() * 0.34f;
                float r = Math.min(b.width(), b.height()) * 0.48f;
                int gc = Color.argb(Math.round(Color.alpha(color) * 0.28f),
                        Color.red(color), Color.green(color), Color.blue(color));
                paint.setShader(new RadialGradient(cx, cy, r, gc,
                        Color.argb(0, Color.red(color), Color.green(color), Color.blue(color)),
                        Shader.TileMode.CLAMP));
                c.drawCircle(cx, cy, r, paint);
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // ------------------------------------------------------------------ extras (seta do perfil)

    /** Seta "abrir perfil" sobre a foto (profile_action_button) em círculo de vidro. */
    private static void scanExtras() {
        View root = engineRoot;
        if (root == null) return;
        try {
            if (profileBtnId == -1) {
                profileBtnId = root.getResources().getIdentifier(
                        "profile_action_button", "id", root.getContext().getPackageName());
            }
            if (profileBtnId == 0) return;
            List<View> matches = new ArrayList<View>();
            collectById(root, profileBtnId, matches, 0, new int[]{8000});
            for (View v : matches) {
                if (!v.isShown() || v.getWidth() <= 0) continue;
                ANCHORS_HIDDEN.add(v);
                if (!(v.getBackground() instanceof GlassDrawable)) {
                    v.setBackground(new GlassDrawable(v, TINT_HEADER_CIRCLE, 0));
                    Log.i(TAG, "profile_action_button glass applied");
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "extras scan", t);
        }
    }

    private static void collectById(View view, int id, List<View> out, int depth, int[] budget) {
        // Dentro dos itens do RecyclerView do deck a seta fica além de MAX_DEPTH.
        if (view == null || depth > 24 || budget[0]-- <= 0) return;
        if (view.getId() == id) out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                collectById(g.getChildAt(i), id, out, depth + 1, budget);
            }
        }
    }

    // ------------------------------------------------------------------ motor de captura

    private static final ViewTreeObserver.OnPreDrawListener ENGINE_TICK =
            new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    try {
                        if (capturing) return true;
                        scanNavSelection();
                        long now = SystemClock.uptimeMillis();
                        if (now - lastScan >= SCAN_INTERVAL_MS) {
                            lastScan = now;
                            scanGamepads();
                            scanHeader();
                            scanExtras();
                            for (View nav : new ArrayList<View>(NAVS)) {
                                if (!(nav.getBackground() instanceof GlassDrawable)) {
                                    nav.setBackground(navDrawableFor(nav));
                                }
                                // A altura vem do fix de insets em nav() (56dp); não forçar
                                // LayoutParams/LayoutParams.height aqui.
                            }
                        }
                        if (now - lastCapture >= CAPTURE_INTERVAL_MS) {
                            lastCapture = now;
                            capture();
                        }
                    } catch (Throwable ignored) {
                        // nunca atrapalha o desenho
                    }
                    return true;
                }
            };

    private static View engineAnchor;
    private static View engineRoot;
    private static Bitmap bitmap;
    private static Canvas canvas;
    private static int[] pixels;
    private static long lastCapture;
    private static long lastScan;
    private static int lastHash;
    private static int originX;
    private static int originY;
    private static int rootW;
    private static int rootH;
    private static boolean capturing;

    private static void registerEngine(View anchor) {
        if (engineAnchor == anchor) return;
        engineAnchor = anchor;
        engineRoot = anchor.getRootView();
        ViewTreeObserver vto = anchor.getViewTreeObserver();
        vto.removeOnPreDrawListener(ENGINE_TICK);
        vto.addOnPreDrawListener(ENGINE_TICK);
    }

    private static void capture() {
        View root = engineRoot;
        if (root == null || root.getWidth() <= 0 || !root.isShown()) return;
        int w = root.getWidth();
        int h = root.getHeight();
        int sw = Math.max(1, w / BLUR_SCALE);
        int sh = Math.max(1, h / BLUR_SCALE);
        if (bitmap == null || bitmap.getWidth() != sw || bitmap.getHeight() != sh) {
            bitmap = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
            canvas = new Canvas(bitmap);
            pixels = new int[sw * sh];
            lastHash = 0;
        }
        rootW = w;
        rootH = h;
        int[] loc = new int[2];
        root.getLocationInWindow(loc);
        originX = loc[0];
        originY = loc[1];

        bitmap.eraseColor(Color.TRANSPARENT);
        canvas.save();
        canvas.scale(1f / BLUR_SCALE, 1f / BLUR_SCALE);
        canvas.translate(-loc[0], -loc[1]);
        List<View> hidden = new ArrayList<View>();
        List<Integer> prevVis = new ArrayList<Integer>();
        capturing = true;
        try {
            for (View anchor : new ArrayList<View>(ANCHORS_HIDDEN)) {
                if (anchor == null) continue;
                hidden.add(anchor);
                prevVis.add(anchor.getVisibility());
                anchor.setVisibility(View.INVISIBLE);
            }
            root.draw(canvas);
        } catch (Throwable ignored) {
            // captura parcial vale o que sair
        } finally {
            for (int i = hidden.size() - 1; i >= 0; i--) {
                try {
                    hidden.get(i).setVisibility(prevVis.get(i));
                } catch (Throwable ignored) {
                }
            }
            capturing = false;
            canvas.restore();
        }
        bitmap.getPixels(pixels, 0, sw, 0, 0, sw, sh);
        int hash = 1;
        for (int p : pixels) hash = 31 * hash + p;
        if (hash != lastHash) {
            lastHash = hash;
            root.invalidate();
        }
    }

    // ------------------------------------------------------------------ desenho do vidro

    private static final class GlassDrawable extends Drawable {
        private final View target;
        private final int tint;
        private final int glow;
        private final Paint blurPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();
        private final RectF rimRect = new RectF();
        private final int[] loc = new int[2];
        private final Rect dst = new Rect();
        private int cachedW = -1;
        private int cachedH = -1;
        private int cachedL;
        private int cachedT;
        private float alphaScale = 1f;

        GlassDrawable(View target, int tint, int glow) {
            this.target = target;
            this.tint = tint;
            this.glow = glow;
            rimPaint.setStyle(Paint.Style.STROKE);
            try {
                ColorMatrix saturate = new ColorMatrix();
                saturate.setSaturation(SATURATION);
                blurPaint.setColorFilter(new ColorMatrixColorFilter(saturate));
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void draw(Canvas c) {
            if (capturing) return;
            try {
                Rect b = getBounds();
                if (b.isEmpty()) return;
                float radius = Math.min(b.width(), b.height()) / 2f;
                if (b.width() != cachedW || b.height() != cachedH
                        || b.left != cachedL || b.top != cachedT) {
                    cachedW = b.width();
                    cachedH = b.height();
                    cachedL = b.left;
                    cachedT = b.top;
                    path.reset();
                    rect.set(b);
                    path.addRoundRect(rect, radius, radius, Path.Direction.CW);
                }

                int save = c.save();
                try {
                    c.clipPath(path);
                    // 1) fundo desfocado e saturado
                    Bitmap bmp = bitmap;
                    if (bmp != null) {
                        target.getLocationInWindow(loc);
                        int left = b.left + originX - loc[0];
                        int top = b.top + originY - loc[1];
                        dst.set(left, top, left + rootW, top + rootH);
                        c.drawBitmap(bmp, null, dst, blurPaint);
                    }
                    // 2) tint translúcido
                    tintPaint.setColor(withAlpha(tint));
                    c.drawPath(path, tintPaint);
                    // 3) glow radial (cor do botão)
                    if (glow != 0) {
                        float cx = b.exactCenterX();
                        float cy = b.exactCenterY();
                        float gr = Math.min(b.width(), b.height()) * 0.72f;
                        int gc = withAlpha(glow);
                        glowPaint.setShader(new RadialGradient(cx, cy, gr,
                                gc, Color.argb(0, Color.red(gc), Color.green(gc), Color.blue(gc)),
                                Shader.TileMode.CLAMP));
                        c.drawCircle(cx, cy, gr, glowPaint);
                    }
                    // 4) brilho especular no topo
                    sheenPaint.setShader(new LinearGradient(0f, b.top, 0f,
                            b.top + b.height() * 0.55f,
                            withAlpha(0x40FFFFFF), withAlpha(0x00FFFFFF),
                            Shader.TileMode.CLAMP));
                    c.drawPath(path, sheenPaint);
                } finally {
                    c.restoreToCount(save);
                }

                // 5) borda de luz em degradê diagonal
                float stroke = Math.max(1f, dp(target.getContext(), 1));
                rimPaint.setStrokeWidth(stroke);
                rimPaint.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom,
                        withAlpha(0xE6FFFFFF), withAlpha(0x33FFFFFF), Shader.TileMode.CLAMP));
                rimRect.set(b);
                rimRect.inset(stroke / 2f, stroke / 2f);
                float rr = Math.max(0f, radius - stroke / 2f);
                c.drawRoundRect(rimRect, rr, rr, rimPaint);
            } catch (Throwable ignored) {
                // sem vidro neste quadro
            }
        }

        private int withAlpha(int argb) {
            int a = Math.round(Color.alpha(argb) * alphaScale);
            return Color.argb(a, Color.red(argb), Color.green(argb), Color.blue(argb));
        }

        @Override
        public void setAlpha(int alpha) {
            alphaScale = alpha / 255f;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public boolean setState(int[] state) {
            return super.setState(state);
        }
    }

    // ------------------------------------------------------------------ bolha da aba ativa

    /**
     * Cápsula de vidro ao redor da aba ativa, desenhada num overlay de tela cheia sobre o decor.
     * A bolha fica DENTRO dos limites da barra (como na referência), mas continua no overlay
     * porque a barra recorta o próprio background no outline da pílula e o overlay mantém a
     * animação independente do layout/medição da barra.
     * stretch de líquido no meio do caminho e swell de escala; fill quase transparente com
     * rim contínuo, como na referência.
     */
    private static final class BubbleOverlayView extends View {
        private static final long SPRING_MS = 600;
        private static final long SLIDE_MS = 280;
        private static final double SPRING_SPEED = 2 * Math.PI / 0.4;
        private static final double SPRING_DAMPING = 0.65;
        private static final float BUBBLE_SWELL = 0.05f;
        private static final float STRETCH_SHARE = 0.22f;
        private static final float STRETCH_THIN = 0.12f;

        private final View nav;
        private float fromLeft = Float.NaN;
        private float fromRight;
        private float toLeft;
        private float toRight;
        private float nowLeft;
        private float nowRight;
        private long slideStart;
        private float bubbleFrom = 1f;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint halo = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Matrix matrix = new android.graphics.Matrix();
        private final Path barClip = new Path();
        private final RectF capsule = new RectF();
        private final int[] locA = new int[2];
        private final int[] locB = new int[2];

        BubbleOverlayView(View nav) {
            super(nav.getContext());
            this.nav = nav;
            setClickable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            sheen.setShader(new LinearGradient(0, 0, 0, 1,
                    0x14FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            // Na referência o aro é um brilho macio (pico ~55-60% de branco no topo, ~28%
            // nas laterais, ~30% na base), não uma linha branca. O halo largo por baixo do
            // aro fino reproduz esse falloff sem custo de BlurMaskFilter.
            halo.setStyle(Paint.Style.STROKE);
            halo.setShader(new LinearGradient(0, 0, 0, 1,
                    0x1AFFFFFF, 0x08FFFFFF, Shader.TileMode.CLAMP));
            rim.setStyle(Paint.Style.STROKE);
            rim.setShader(new LinearGradient(0, 0, 0, 1,
                    0x66FFFFFF, 0x2EFFFFFF, Shader.TileMode.CLAMP));
        }

        void beginBubbleSlide(float targetLeft, float targetRight) {
            long now = AnimationUtils.currentAnimationTimeMillis();
            if (Float.isNaN(fromLeft)) {
                fromLeft = nowLeft = toLeft = targetLeft;
                fromRight = nowRight = toRight = targetRight;
                slideStart = now - SPRING_MS;
                bubbleFrom = 1f;
            } else if (Math.abs(targetLeft - toLeft) > 0.5f
                    || Math.abs(targetRight - toRight) > 0.5f) {
                float cur = bubbleScale(now - slideStart, bubbleFrom);
                fromLeft = nowLeft;
                fromRight = nowRight;
                toLeft = targetLeft;
                toRight = targetRight;
                slideStart = now;
                bubbleFrom = cur;
            }
            invalidate();
        }

        private static float springProgress(long elapsed) {
            if (elapsed >= SPRING_MS) return 1f;
            if (elapsed <= 0) return 0f;
            double t = elapsed / 1000d;
            double fade = SPRING_DAMPING * SPRING_SPEED;
            double swing = SPRING_SPEED * Math.sqrt(1d - SPRING_DAMPING * SPRING_DAMPING);
            return (float) (1d - Math.exp(-fade * t)
                    * (Math.cos(swing * t) + fade / swing * Math.sin(swing * t)));
        }

        private static float bubbleScale(long elapsed, float from) {
            if (elapsed >= SLIDE_MS) return 1f;
            float t = Math.max(0f, elapsed) / (float) SLIDE_MS;
            float swell = 1f + BUBBLE_SWELL * (float) Math.sin(Math.PI * t);
            float carried = 1f + Math.max(0f, from - 1f) * (1f - t);
            return Math.max(swell, carried);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            if (capturing || Float.isNaN(fromLeft) || nav == null || !isNavEffectivelyVisible(nav)) return;
            Context ctx = getContext();
            if (ctx == null || nav.getHeight() <= 0) return;
            nav.getLocationInWindow(locA);
            getLocationInWindow(locB);
            float barLeft = locA[0] - locB[0];
            float barTop = locA[1] - locB[1];
            float barH = nav.getHeight();
            // Cápsula da referência (medida na imagem): altura ≈ barra − 1dp, contida dentro
            // da barra; a largura (≈0.956× a célula do item) vem de scanNavSelection.
            float bubbleH = barH - dp(ctx, 1);
            float cy = barTop + barH / 2f;

            long now = AnimationUtils.currentAnimationTimeMillis();
            long elapsed = now - slideStart;
            float progress = springProgress(elapsed);
            float scale = bubbleScale(elapsed, bubbleFrom);
            nowLeft = fromLeft + (toLeft - fromLeft) * progress;
            nowRight = fromRight + (toRight - fromRight) * progress;
            float stretch = (progress > 0f && progress < 1f)
                    ? STRETCH_SHARE * (float) Math.sin(Math.PI * progress) : 0f;
            if (stretch > 0f) {
                boolean rightward = toLeft > fromLeft;
                float dist = toLeft - fromLeft;
                nowLeft += dist * (rightward ? -stretch : stretch);
                nowRight += dist * (rightward ? stretch : -stretch);
            }
            RectF cap = capsule;
            float barRight = barLeft + nav.getWidth();
            cap.set(Math.max(nowLeft, barLeft), cy - bubbleH / 2f,
                    Math.min(nowRight, barRight), cy + bubbleH / 2f);
            if (stretch > 0f) {
                float thin = cap.height() * STRETCH_THIN * (stretch / STRETCH_SHARE) / 2f;
                cap.top += thin;
                cap.bottom -= thin;
            }
            float corner = cap.height() / 2f;
            if (scale != 1f) {
                float swell = (scale - 1f) / 2f;
                cap.inset(-cap.width() * swell, -cap.height() * swell);
                corner *= scale;
                // O swell do slide nunca fura a barra: a cápsula fica limitada aos limites dela.
                cap.set(Math.max(cap.left, barLeft), Math.max(cap.top, barTop),
                        Math.min(cap.right, barRight), Math.min(cap.bottom, barTop + barH));
                corner = Math.min(corner, cap.height() / 2f);
            }
            // Recorte na pílula da barra: a bolha e o halo do aro nunca ultrapassam a barra.
            barClip.reset();
            barClip.addRoundRect(barLeft, barTop, barRight, barTop + barH,
                    barH / 2f, barH / 2f, Path.Direction.CW);
            int save = c.save();
            try {
                c.clipPath(barClip);
                fill.setColor(0x08FFFFFF);
                c.drawRoundRect(cap, corner, corner, fill);
                matrix.setScale(1f, Math.max(1f, cap.height()));
                matrix.postTranslate(0f, cap.top);
                if (sheen.getShader() != null) sheen.getShader().setLocalMatrix(matrix);
                if (halo.getShader() != null) halo.getShader().setLocalMatrix(matrix);
                if (rim.getShader() != null) rim.getShader().setLocalMatrix(matrix);
                c.drawRoundRect(cap, corner, corner, sheen);
                float stroke = Math.max(1f, ctx.getResources().getDisplayMetrics().density * 1.0f);
                float half = stroke / 2f;
                cap.inset(half, half);
                float innerCorner = Math.max(0f, corner - half);
                halo.setStrokeWidth(dp(ctx, 3));
                c.drawRoundRect(cap, innerCorner, innerCorner, halo);
                rim.setStrokeWidth(stroke);
                c.drawRoundRect(cap, innerCorner, innerCorner, rim);
                cap.inset(-half, -half);
            } finally {
                c.restoreToCount(save);
            }
            if (elapsed < SPRING_MS) invalidate();
        }
    }

    // ------------------------------------------------------------------ auxiliares

    private static View findByName(View root, String name) {
        try {
            int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
            return id != 0 ? root.findViewById(id) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void collectByClass(View view, String className, List<View> out, int depth) {
        if (view == null || depth > MAX_DEPTH) return;
        if (className.equals(view.getClass().getName())) out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                collectByClass(g.getChildAt(i), className, out, depth + 1);
            }
        }
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
