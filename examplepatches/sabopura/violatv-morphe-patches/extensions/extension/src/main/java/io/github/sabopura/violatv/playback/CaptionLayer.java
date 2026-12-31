package io.github.sabopura.violatv.playback;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Draws live captions (and optional translation) with a 2-tier rolling history (previous finalized
 * utterance dimmed above, latest finalized utterance crisp below) so continuous speech remains easy
 * to read without thrashing. Supports three visual themes (frosted pill, outline, broadcast box),
 * three placements (bottom of video, top of video, or docked below the video in portrait), four
 * text sizes, four background opacities, and four translation colours.
 *
 * <p>Because [CaptionLayer] shares the player's [ViewOverlay] with 120Hz [io.github.sabopura.violatv.danmaku.Layer],
 * [PaintSet] and [PreparedFrame] cache all paints, metrics, wrapped lines, and box coordinates so steady
 * frames execute only [Canvas.drawRoundRect] and [Canvas.drawText] with zero heap allocations.
 */
public final class CaptionLayer extends Drawable {
    static final String[] HOSTS = {"playback_view_container", "player_pane"};
    static final long IDLE_MS = 7_500L;
    static final float MIN_WIDTH_TEXTS = 10f;

    static final String THEME_PILL = "pill";
    static final String THEME_OUTLINE = "outline";
    static final String THEME_BOX = "box";

    static final String POS_TOP = "top";
    static final String POS_BELOW = "below";

    static final String LINES_TWO = "two";

    static final int PILL_RGB = 0x0C0B11;
    static final int BOX_RGB = 0x000000;
    static final int BORDER_COLOR = 0x2EFFFFFF;
    static final int STROKE_COLOR = 0xE6000000;
    static final int SUB_TEXT_COLOR = 0xFFD4CCEE;
    static final int HINT_TEXT_COLOR = 0xFFB3A3F7;

    static final Typeface BOLD_SANS = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);

    static final class Slot {
        final String primary;
        final String secondary;

        Slot(String primary, String secondary) {
            this.primary = primary == null ? "" : primary.trim();
            this.secondary = secondary == null ? "" : secondary.trim();
        }

        boolean isEmpty() {
            return primary.isEmpty() && secondary.isEmpty();
        }

        static boolean same(Slot a, Slot b) {
            return a == b || (a != null && b != null && a.primary.equals(b.primary) && a.secondary.equals(b.secondary));
        }
    }

    static final class Look {
        final String theme;
        final String position;
        final String size;
        final String opacity;
        final String color;
        final String lines;
        final Typeface face = CustomFonts.displayFace(null);

        Look(String theme, String position, String size, String opacity, String color, String lines) {
            this.theme = theme;
            this.position = position;
            this.size = size;
            this.opacity = opacity;
            this.color = color;
            this.lines = lines;
        }

        boolean matches(String theme, String position, String size, String opacity, String color, String lines) {
            return Objects.equals(this.theme, theme)
                    && Objects.equals(this.position, position)
                    && Objects.equals(this.size, size)
                    && Objects.equals(this.opacity, opacity)
                    && Objects.equals(this.color, color)
                    && Objects.equals(this.lines, lines);
        }

        boolean same(Look other) {
            return this == other || (other != null && face == other.face && matches(
                    other.theme, other.position, other.size, other.opacity, other.color, other.lines));
        }

        static Look current(Look cached) {
            String theme = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME);
            String position = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION);
            String size = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SIZE);
            String opacity = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_OPACITY);
            String color = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_COLOR);
            String lines = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LINES);
            if (cached != null && cached.face == CustomFonts.displayFace(null)
                    && cached.matches(theme, position, size, opacity, color, lines)) return cached;
            return new Look(theme, position, size, opacity, color, lines);
        }
    }

    /** Reusable paints and scratch rectangle so 120Hz redraws allocate zero native Paint or RectF objects. */
    static final class PaintSet {
        final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint mainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF boxRect = new RectF();

        void border(Canvas canvas, float density, float radius) {
            borderPaint.setStrokeWidth(Math.max(1f, density));
            canvas.drawRoundRect(boxRect, radius, radius, borderPaint);
        }

        PaintSet() {
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setColor(BORDER_COLOR);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
        }

        void configure(float mainSize, float subSize, float strokeWidth, Typeface face) {
            mainPaint.setTypeface(face == null ? BOLD_SANS : face);
            subPaint.setTypeface(face == null ? Typeface.SANS_SERIF : face);
            mainPaint.setTextSize(mainSize);
            subPaint.setTextSize(subSize);
            strokePaint.setStrokeWidth(strokeWidth);
            strokePaint.setColor(STROKE_COLOR);
        }
    }

    /** Immutable pre-measured layout for a caption frame, re-rendered in O(lines) with zero allocations. */
    static final class PreparedFrame {
        final float regLeft, regTop, regRight, regBottom;
        final float density;
        final Look look;
        final Slot upper;
        final Slot lower;
        final boolean provisional;
        final boolean isHint;
        final boolean belowDocked;

        final boolean empty;
        final boolean hasBg;
        final int bgColor;
        final float boxLeft, boxTop, boxRight, boxBottom;
        final float boxRadius;
        final boolean hasBorder;
        final float mainSize, subSize, strokeWidth;
        final boolean outlineMode;
        final String[] texts;
        final float[] xs;
        final float[] ys;
        final boolean[] isMain;
        final int[] fillColors;
        final int[] strokeAlphas;

        private PreparedFrame(float regLeft, float regTop, float regRight, float regBottom,
                              float density, Look look, Slot upper, Slot lower,
                              boolean provisional, boolean isHint, boolean belowDocked,
                              boolean empty, boolean hasBg, int bgColor,
                              float boxLeft, float boxTop, float boxRight, float boxBottom,
                              float boxRadius, boolean hasBorder,
                              float mainSize, float subSize, float strokeWidth, boolean outlineMode,
                              String[] texts, float[] xs, float[] ys, boolean[] isMain,
                              int[] fillColors, int[] strokeAlphas) {
            this.regLeft = regLeft;
            this.regTop = regTop;
            this.regRight = regRight;
            this.regBottom = regBottom;
            this.density = density;
            this.look = look;
            this.upper = upper;
            this.lower = lower;
            this.provisional = provisional;
            this.isHint = isHint;
            this.belowDocked = belowDocked;
            this.empty = empty;
            this.hasBg = hasBg;
            this.bgColor = bgColor;
            this.boxLeft = boxLeft;
            this.boxTop = boxTop;
            this.boxRight = boxRight;
            this.boxBottom = boxBottom;
            this.boxRadius = boxRadius;
            this.hasBorder = hasBorder;
            this.mainSize = mainSize;
            this.subSize = subSize;
            this.strokeWidth = strokeWidth;
            this.outlineMode = outlineMode;
            this.texts = texts;
            this.xs = xs;
            this.ys = ys;
            this.isMain = isMain;
            this.fillColors = fillColors;
            this.strokeAlphas = strokeAlphas;
        }

        boolean matches(float regLeft, float regTop, float regRight, float regBottom,
                        float density, Look look, Slot upper, Slot lower,
                        boolean provisional, boolean isHint, boolean belowDocked) {
            return this.regLeft == regLeft
                    && this.regTop == regTop
                    && this.regRight == regRight
                    && this.regBottom == regBottom
                    && this.density == density
                    && this.provisional == provisional
                    && this.isHint == isHint
                    && this.belowDocked == belowDocked
                    && this.look.same(look)
                    && Slot.same(this.upper, upper)
                    && Slot.same(this.lower, lower);
        }

        static PreparedFrame emptyFrame(float regLeft, float regTop, float regRight, float regBottom,
                                        float density, Look look, Slot upper, Slot lower,
                                        boolean provisional, boolean isHint, boolean belowDocked) {
            return new PreparedFrame(regLeft, regTop, regRight, regBottom, density, look, upper, lower,
                    provisional, isHint, belowDocked, true, false, 0, 0f, 0f, 0f, 0f, 0f, false,
                    0f, 0f, 0f, false, null, null, null, null, null, null);
        }

        static PreparedFrame build(PaintSet paints, float regLeft, float regTop, float regRight, float regBottom,
                                   float density, Look look, Slot upper, Slot lower,
                                   boolean provisional, boolean isHint, boolean belowDocked) {
            float w = regRight - regLeft;
            float h = regBottom - regTop;
            if (w <= 0f || h <= 0f) {
                return emptyFrame(regLeft, regTop, regRight, regBottom, density, look, upper, lower, provisional, isHint, belowDocked);
            }
            float mainSize = textSizePx(density, look.size);
            if (w < mainSize * MIN_WIDTH_TEXTS) {
                return emptyFrame(regLeft, regTop, regRight, regBottom, density, look, upper, lower, provisional, isHint, belowDocked);
            }

            float subSize = mainSize * 0.80f;
            float strokeWidth = Math.max(2.5f * density, mainSize * 0.18f);
            boolean outlineMode = THEME_OUTLINE.equals(look.theme) || "none".equals(look.opacity);
            paints.configure(mainSize, subSize, strokeWidth, look.face);

            float padH = 12f * density;
            float padV = 6.5f * density;
            float maxTextW = w * 0.88f - padH * 2f;

            List<String> upSub = (upper != null && !upper.secondary.isEmpty())
                    ? wrapLines(upper.secondary, paints.subPaint, maxTextW, 1) : Collections.emptyList();
            List<String> upMain = (upper != null && !upper.primary.isEmpty())
                    ? wrapLines(upper.primary, paints.mainPaint, maxTextW, 1) : Collections.emptyList();
            List<String> loSub = (lower != null && !lower.secondary.isEmpty())
                    ? wrapLines(lower.secondary, paints.subPaint, maxTextW, 2) : Collections.emptyList();
            List<String> loMain = (lower != null && !lower.primary.isEmpty())
                    ? wrapLines(lower.primary, paints.mainPaint, maxTextW, 2) : Collections.emptyList();

            int totalLines = upSub.size() + upMain.size() + loSub.size() + loMain.size();
            if (totalLines == 0) {
                return emptyFrame(regLeft, regTop, regRight, regBottom, density, look, upper, lower, provisional, isHint, belowDocked);
            }

            float maxMeasured = 0f;
            for (String s : upSub) maxMeasured = Math.max(maxMeasured, paints.subPaint.measureText(s));
            for (String s : upMain) maxMeasured = Math.max(maxMeasured, paints.mainPaint.measureText(s));
            for (String s : loSub) maxMeasured = Math.max(maxMeasured, paints.subPaint.measureText(s));
            for (String s : loMain) maxMeasured = Math.max(maxMeasured, paints.mainPaint.measureText(s));

            Paint.FontMetrics subFm = paints.subPaint.getFontMetrics();
            Paint.FontMetrics mainFm = paints.mainPaint.getFontMetrics();
            float subAscent = subFm != null ? subFm.ascent : -(subSize * 0.85f);
            float subDescent = subFm != null ? subFm.descent : (subSize * 0.2f);
            float mainAscent = mainFm != null ? mainFm.ascent : -(mainSize * 0.85f);
            float mainDescent = mainFm != null ? mainFm.descent : (mainSize * 0.2f);

            float subStep = subDescent - subAscent + 1.5f * density;
            float mainStep = mainDescent - mainAscent + 2f * density;
            boolean hasUpper = !upSub.isEmpty() || !upMain.isEmpty();
            boolean hasLower = !loSub.isEmpty() || !loMain.isEmpty();
            float tierGap = (hasUpper && hasLower) ? 5f * density : 0f;
            float pairGapUp = (!upSub.isEmpty() && !upMain.isEmpty()) ? 1.5f * density : 0f;
            float pairGapLo = (!loSub.isEmpty() && !loMain.isEmpty()) ? 2f * density : 0f;

            float totalH = upSub.size() * subStep + upMain.size() * mainStep + pairGapUp
                    + tierGap
                    + loSub.size() * subStep + loMain.size() * mainStep + pairGapLo;

            float boxW = Math.min(w * 0.92f, maxMeasured + padH * 2f);
            float boxH = totalH + padV * 2f;
            float left = regLeft + (w - boxW) * 0.5f;
            float top;
            if (POS_TOP.equals(look.position)) {
                top = regTop + Math.max(8f * density, h * 0.08f);
            } else if (belowDocked) {
                top = regTop + 4f * density;
            } else {
                float bottomMargin = Math.max(10f * density, h * 0.06f);
                top = Math.max(regTop + 6f * density, regBottom - bottomMargin - boxH);
            }

            int alpha = bgAlpha(look.opacity, look.theme);
            boolean hasBg = alpha > 0;
            int bgColor = hasBg ? ((alpha << 24) | (THEME_BOX.equals(look.theme) ? BOX_RGB : PILL_RGB)) : 0;
            float boxRadius = THEME_BOX.equals(look.theme) ? 4f * density : 10f * density;
            boolean hasBorder = hasBg && THEME_PILL.equals(look.theme);

            String[] texts = new String[totalLines];
            float[] xs = new float[totalLines];
            float[] ys = new float[totalLines];
            boolean[] isMain = new boolean[totalLines];
            int[] fillColors = new int[totalLines];
            int[] strokeAlphas = new int[totalLines];

            int primaryRgb = isHint ? (HINT_TEXT_COLOR & 0xFFFFFF) : mainColorRgb(look.color);
            int subRgb = SUB_TEXT_COLOR & 0xFFFFFF;
            float centerX = regLeft + w * 0.5f;
            float y = top + padV;
            int idx = 0;

            if (hasUpper) {
                idx = recordLines(upSub, idx, centerX, y, subAscent, subStep, paints.subPaint, false, subRgb, 145,
                        texts, xs, ys, isMain, fillColors, strokeAlphas);
                y += upSub.size() * subStep + pairGapUp;
                idx = recordLines(upMain, idx, centerX, y, mainAscent, mainStep, paints.mainPaint, true, primaryRgb, 175,
                        texts, xs, ys, isMain, fillColors, strokeAlphas);
                y += upMain.size() * mainStep + tierGap;
            }
            if (hasLower) {
                idx = recordLines(loSub, idx, centerX, y, subAscent, subStep, paints.subPaint, false, subRgb, provisional ? 185 : 225,
                        texts, xs, ys, isMain, fillColors, strokeAlphas);
                y += loSub.size() * subStep + pairGapLo;
                recordLines(loMain, idx, centerX, y, mainAscent, mainStep, paints.mainPaint, true, primaryRgb, provisional ? 215 : 255,
                        texts, xs, ys, isMain, fillColors, strokeAlphas);
            }

            return new PreparedFrame(regLeft, regTop, regRight, regBottom, density, look, upper, lower,
                    provisional, isHint, belowDocked, false, hasBg, bgColor,
                    left, top, left + boxW, top + boxH, boxRadius, hasBorder,
                    mainSize, subSize, strokeWidth, outlineMode, texts, xs, ys, isMain, fillColors, strokeAlphas);
        }

        private static int recordLines(List<String> lines, int idx, float centerX, float startY,
                                       float ascent, float step, Paint measurePaint, boolean main,
                                       int rgb, int alpha, String[] texts, float[] xs, float[] ys,
                                       boolean[] isMain, int[] fillColors, int[] strokeAlphas) {
            int color = (alpha << 24) | (rgb & 0xFFFFFF);
            int strokeAlpha = Math.min(230, alpha);
            float y = startY;
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                texts[idx] = line;
                xs[idx] = centerX - measurePaint.measureText(line) * 0.5f;
                ys[idx] = y - ascent;
                isMain[idx] = main;
                fillColors[idx] = color;
                strokeAlphas[idx] = strokeAlpha;
                idx++;
                y += step;
            }
            return idx;
        }

        void render(Canvas canvas, PaintSet paints) {
            if (empty) return;
            if (hasBg) {
                paints.bgPaint.setColor(bgColor);
                paints.boxRect.set(boxLeft, boxTop, boxRight, boxBottom);
                canvas.drawRoundRect(paints.boxRect, boxRadius, boxRadius, paints.bgPaint);
                if (hasBorder) paints.border(canvas, density, boxRadius);
            }
            paints.configure(mainSize, subSize, strokeWidth, look.face);
            for (int i = 0; i < texts.length; i++) {
                boolean main = isMain[i];
                Paint fill = main ? paints.mainPaint : paints.subPaint;
                if (outlineMode) {
                    paints.strokePaint.setTypeface(fill.getTypeface());
                    paints.strokePaint.setTextSize(main ? mainSize : subSize);
                    paints.strokePaint.setAlpha(strokeAlphas[i]);
                    canvas.drawText(texts[i], xs[i], ys[i], paints.strokePaint);
                }
                fill.setColor(fillColors[i]);
                canvas.drawText(texts[i], xs[i], ys[i], fill);
            }
        }
    }

    private final View player;
    private final ViewGroup container;
    private View videoHost;
    private View overlayHost;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable autoClear = this::clearText;
    private final int[] childLoc = new int[2];
    private final int[] hostLoc = new int[2];

    Slot prevSlot;
    Slot currSlot;
    private Slot hintSlot;
    private boolean provisional;
    boolean attached;
    private int width;
    private int height;

    static PaintSet previewPaints;
    PaintSet paints;
    Look cachedLook;
    PreparedFrame prepared;

    CaptionLayer(View player, ViewGroup container) {
        this.player = player;
        this.container = container;
    }

    private PaintSet paintSet() {
        if (paints == null) paints = new PaintSet();
        return paints;
    }

    Context appContext() {
        return player.getContext().getApplicationContext();
    }

    /** Commits a finalized utterance, rolling the previous one cleanly to the upper tier. */
    void pushFinal(String primary, String secondary) {
        Slot next = new Slot(primary, secondary);
        if (next.isEmpty()) return;
        hintSlot = null;
        if (currSlot != null && !currSlot.isEmpty() && !provisional && !Slot.same(currSlot, next)) {
            prevSlot = currSlot;
        }
        currSlot = next;
        provisional = false;
        scheduleShow(IDLE_MS);
    }

    /** Updates an in-progress utterance (used only in Original-only mode without translation). */
    void showProvisional(String primary) {
        Slot next = new Slot(primary, "");
        if (next.isEmpty()) return;
        hintSlot = null;
        currSlot = next;
        provisional = true;
        scheduleShow(IDLE_MS);
    }

    /** Shows a brief status hint (e.g. loading model or missing API key). */
    void showHint(String text) {
        String hintText = text == null ? "" : text.trim();
        if (hintText.isEmpty()) {
            hintSlot = null;
            if (currSlot == null && prevSlot == null) detach();
            return;
        }
        hintSlot = new Slot(hintText, "");
        scheduleShow(3_800L);
    }

    void refreshLook() {
        if (!attached || overlayHost == null) {
            Look nextLook = Look.current(cachedLook);
            if (nextLook != cachedLook) {
                cachedLook = nextLook;
                prepared = null;
            }
            return;
        }
        Look prevLook = cachedLook;
        View prevHost = overlayHost;
        int prevW = width;
        int prevH = height;
        ensureAttached();
        if (prevLook != cachedLook || prevHost != overlayHost || prevW != width || prevH != height) {
            prepared = null;
            overlayHost.invalidate();
        }
    }

    void clearText() {
        prevSlot = null;
        currSlot = null;
        hintSlot = null;
        provisional = false;
        prepared = null;
        main.removeCallbacks(autoClear);
        detach();
    }

    void leave() {
        clearText();
        videoHost = null;
        overlayHost = null;
    }

    private void scheduleShow(long holdMs) {
        main.removeCallbacks(autoClear);
        ensureAttached();
        if (overlayHost != null) overlayHost.invalidate();
        main.postDelayed(autoClear, holdMs);
    }

    private void ensureAttached() {
        View vh = findVideoHost();
        if (vh == null) return;
        videoHost = vh;
        cachedLook = Look.current(cachedLook);
        Look look = cachedLook;
        float density = densityOf(player);
        View dockHost = findDockHost(vh);
        boolean useBelowDock = POS_BELOW.equals(look.position)
                && dockHost != null
                && dockHost != vh
                && dockHost.getHeight() > vh.getHeight() + Math.round(120f * density);
        View target = useBelowDock ? dockHost : vh;
        if (overlayHost != target) {
            detach();
            overlayHost = target;
        }
        width = target.getWidth();
        height = target.getHeight();
        setBounds(0, 0, width, height);
        if (!attached) {
            target.getOverlay().add(this);
            attached = true;
        }
    }

    private View findDockHost(View vh) {
        View root = player.getRootView();
        if (root != null) {
            View content = root.findViewById(android.R.id.content);
            if (content != null && content.getHeight() > vh.getHeight()) return content;
            if (root.getHeight() > vh.getHeight()) return root;
        }
        return container;
    }

    private void detach() {
        if (attached && overlayHost != null) {
            overlayHost.getOverlay().remove(this);
            overlayHost.invalidate();
        }
        attached = false;
    }

    private View findVideoHost() {
        if (videoHost != null && videoHost.isAttachedToWindow()) return videoHost;
        Context ctx = player.getContext();
        for (String name : HOSTS) {
            int id = Ids.of(ctx, name);
            if (id == 0) continue;
            for (ViewParent p = player.getParent(); p instanceof View; p = p.getParent()) {
                if (((View) p).getId() == id) return (View) p;
            }
            if (container != null) {
                View found = container.findViewById(id);
                if (found != null) return found;
            }
        }
        return container;
    }

    private static float densityOf(View view) {
        if (view == null || view.getResources() == null || view.getResources().getDisplayMetrics() == null) {
            return 1f;
        }
        float d = view.getResources().getDisplayMetrics().density;
        return d > 0f ? d : 1f;
    }

    static float textSizePx(float density, String sizeChoice) {
        float sp;
        if ("small".equals(sizeChoice)) sp = 12.5f;
        else if ("large".equals(sizeChoice)) sp = 18f;
        else if ("xlarge".equals(sizeChoice)) sp = 21f;
        else sp = 15f;
        return sp * density;
    }

    static int bgAlpha(String opacityChoice, String theme) {
        if (THEME_OUTLINE.equals(theme)) return 0;
        if ("none".equals(opacityChoice)) return 0;
        if ("light".equals(opacityChoice)) return 120;
        if ("dark".equals(opacityChoice)) return 235;
        return 196;
    }

    static int mainColorRgb(String colorChoice) {
        if ("yellow".equals(colorChoice)) return 0xFFEB8A;
        if ("lavender".equals(colorChoice)) return 0xD7CBFF;
        if ("cyan".equals(colorChoice)) return 0x9CEEFF;
        return 0xFFFFFF;
    }

    static List<String> wrapLines(String text, Paint paint, float maxWidth, int maxLines) {
        List<String> out = new ArrayList<>(maxLines);
        if (text == null || text.isEmpty() || maxWidth <= 0f) return out;
        int start = 0;
        int len = text.length();
        while (start < len && out.size() < maxLines) {
            int count = paint.breakText(text, start, len, true, maxWidth, null);
            if (count <= 0) break;
            int end = start + count;
            if (end < len && out.size() + 1 < maxLines) {
                int space = text.lastIndexOf(' ', end);
                if (space > start + count / 3) end = space + 1;
            }
            String piece = text.substring(start, end).trim();
            if (!piece.isEmpty()) out.add(piece);
            start = end;
            while (start < len && text.charAt(start) == ' ') start++;
        }
        if (start < len && !out.isEmpty()) {
            int last = out.size() - 1;
            String prev = out.get(last);
            if (prev.length() > 1) out.set(last, prev.substring(0, prev.length() - 1) + "…");
        }
        return out;
    }

    @Override
    public void draw(Canvas canvas) {
        try {
            if (overlayHost != null) {
                int w = overlayHost.getWidth();
                int h = overlayHost.getHeight();
                if (w != width || h != height) {
                    width = w;
                    height = h;
                    setBounds(0, 0, w, h);
                }
            }
            if (width <= 0 || height <= 0) return;

            float density = densityOf(player);
            cachedLook = Look.current(cachedLook);
            Look look = cachedLook;
            boolean belowDocked = overlayHost != null && overlayHost != videoHost
                    && videoHost != null && POS_BELOW.equals(look.position);

            Slot upper;
            Slot lower;
            boolean isProv;
            boolean isHint;
            if (hintSlot != null && (currSlot == null || currSlot.isEmpty())) {
                upper = null;
                lower = hintSlot;
                isProv = false;
                isHint = true;
            } else {
                if ((currSlot == null || currSlot.isEmpty()) && (prevSlot == null || prevSlot.isEmpty())) return;
                upper = LINES_TWO.equals(look.lines) ? prevSlot : null;
                lower = currSlot;
                isProv = provisional;
                isHint = false;
            }

            float regLeft = 0f;
            float regTop = 0f;
            float regRight = width;
            float regBottom = height;
            if (belowDocked) {
                int topY = relativeBottom(videoHost, overlayHost);
                int dockH = Math.min(height - topY, Math.round(140f * density));
                regTop = topY;
                regBottom = topY + Math.max(dockH, Math.round(68f * density));
            }

            PaintSet ps = paintSet();
            PreparedFrame frame = prepared;
            if (frame == null || !frame.matches(regLeft, regTop, regRight, regBottom, density, look, upper, lower, isProv, isHint, belowDocked)) {
                frame = PreparedFrame.build(ps, regLeft, regTop, regRight, regBottom, density, look, upper, lower, isProv, isHint, belowDocked);
                prepared = frame;
            }
            frame.render(canvas, ps);
        } catch (Throwable error) {
            Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS, error);
        }
    }

    private int relativeBottom(View child, View host) {
        child.getLocationInWindow(childLoc);
        host.getLocationInWindow(hostLoc);
        int y = (childLoc[1] - hostLoc[1]) + child.getHeight();
        return Math.max(0, y);
    }

    /**
     * Renders a live preview sample into [videoRect] (with optional [belowRect] for portrait dock
     * preview) using the exact same drawing logic and current Settings values as the live player.
     */
    public static void drawPreview(Canvas canvas, RectF videoRect, RectF belowRect, float density, boolean japanese) {
        Look look = Look.current(null);
        String style = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE);
        Slot prev;
        Slot curr;
        if ("original".equals(style)) {
            prev = new Slot("One of the greatest scenes.", "");
            curr = new Slot("What did he say?", "");
        } else if ("translated".equals(style)) {
            prev = new Slot(japanese ? "史上最高のシーンの 1 つ。" : "One of the greatest scenes.", "");
            curr = new Slot(japanese ? "彼は何と言ったの？" : "What did he say?", "");
        } else {
            prev = new Slot(japanese ? "史上最高のシーンの 1 つ。" : "One of the greatest scenes.",
                    japanese ? "One of the greatest scenes." : "史上最高のシーンの 1 つ。");
            curr = new Slot(japanese ? "彼は何と言ったの？" : "What did he say?",
                    japanese ? "What did he say?" : "彼は何と言ったの？");
        }
        Slot upper = LINES_TWO.equals(look.lines) ? prev : null;
        boolean below = POS_BELOW.equals(look.position) && belowRect != null;
        RectF region = below ? belowRect : videoRect;
        if (region == null) return;
        float previewDensity = density * 0.65f;
        drawSlots(canvas, region.left, region.top, region.left + region.width(), region.top + region.height(),
                previewDensity, look, upper, curr, false, false, below);
    }

    static synchronized void drawSlots(Canvas canvas, float regLeft, float regTop, float regRight, float regBottom,
                                       float density, Look look, Slot upper, Slot lower,
                                       boolean provisional, boolean isHint, boolean belowDocked) {
        if (previewPaints == null) previewPaints = new PaintSet();
        PreparedFrame.build(previewPaints, regLeft, regTop, regRight, regBottom, density, look, upper, lower,
                provisional, isHint, belowDocked).render(canvas, previewPaints);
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
