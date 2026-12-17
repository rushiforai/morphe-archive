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
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Draws live captions (and optional translation) with a 2-tier rolling history (previous finalized
 * utterance dimmed above, latest finalized utterance crisp below) so continuous speech remains easy
 * to read without thrashing. Supports three visual themes (frosted pill, outline, broadcast box),
 * three placements (bottom of video, top of video, or docked below the video in portrait), four
 * text sizes, four background opacities, and four translation colours.
 */
public final class CaptionLayer extends Drawable {
    static final String[] HOSTS = {"playback_view_container", "player_pane"};
    static final long IDLE_MS = 7_500L;
    static final float MIN_WIDTH_TEXTS = 10f;

    static final String THEME_PILL = "pill";
    static final String THEME_OUTLINE = "outline";
    static final String THEME_BOX = "box";

    static final String POS_BOTTOM = "bottom";
    static final String POS_TOP = "top";
    static final String POS_BELOW = "below";

    static final String LINES_TWO = "two";
    static final String LINES_ONE = "one";

    static final int PILL_RGB = 0x0C0B11;
    static final int BOX_RGB = 0x000000;
    static final int BORDER_COLOR = 0x2EFFFFFF;
    static final int STROKE_COLOR = 0xE6000000;
    static final int SUB_TEXT_COLOR = 0xFFD4CCEE;
    static final int HINT_TEXT_COLOR = 0xFFB3A3F7;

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
    }

    static final class Look {
        final String theme;
        final String position;
        final String size;
        final String opacity;
        final String color;
        final String lines;

        Look(String theme, String position, String size, String opacity, String color, String lines) {
            this.theme = theme;
            this.position = position;
            this.size = size;
            this.opacity = opacity;
            this.color = color;
            this.lines = lines;
        }

        static Look current() {
            return new Look(
                    Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THEME),
                    Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_POSITION),
                    Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SIZE),
                    Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_OPACITY),
                    Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_COLOR),
                    Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LINES));
        }
    }

    private final View player;
    private final ViewGroup container;
    private View videoHost;
    private View overlayHost;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable autoClear = this::clearText;

    Slot prevSlot;
    Slot currSlot;
    private String hintText = "";
    private boolean provisional;
    boolean attached;
    private int width;
    private int height;

    CaptionLayer(View player, ViewGroup container) {
        this.player = player;
        this.container = container;
    }

    Context appContext() {
        return player.getContext().getApplicationContext();
    }

    /** Commits a finalized utterance, rolling the previous one cleanly to the upper tier. */
    void pushFinal(String primary, String secondary) {
        Slot next = new Slot(primary, secondary);
        if (next.isEmpty()) return;
        hintText = "";
        if (currSlot != null && !currSlot.isEmpty() && !provisional) {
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
        hintText = "";
        currSlot = next;
        provisional = true;
        scheduleShow(IDLE_MS);
    }

    /** Shows a brief status hint (e.g. loading model or missing API key). */
    void showHint(String text) {
        hintText = text == null ? "" : text.trim();
        if (hintText.isEmpty()) {
            if (currSlot == null && prevSlot == null) detach();
            return;
        }
        scheduleShow(3_800L);
    }

    void refreshLook() {
        if (attached && overlayHost != null) {
            ensureAttached();
            if (overlayHost != null) overlayHost.invalidate();
        }
    }

    void clearText() {
        prevSlot = null;
        currSlot = null;
        hintText = "";
        provisional = false;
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
        Look look = Look.current();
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
                width = overlayHost.getWidth();
                height = overlayHost.getHeight();
                setBounds(0, 0, width, height);
            }
            if (width <= 0 || height <= 0) return;

            float density = densityOf(player);
            Look look = Look.current();
            boolean belowDocked = overlayHost != null && overlayHost != videoHost
                    && videoHost != null && POS_BELOW.equals(look.position);

            if (!hintText.isEmpty() && (currSlot == null || currSlot.isEmpty())) {
                float[] r = computeRegion(look, density);
                drawSlots(canvas, r[0], r[1], r[2], r[3], density, look, null, new Slot(hintText, ""), false, true, belowDocked);
                return;
            }
            if ((currSlot == null || currSlot.isEmpty()) && (prevSlot == null || prevSlot.isEmpty())) return;

            float[] r = computeRegion(look, density);
            Slot upper = LINES_TWO.equals(look.lines) ? prevSlot : null;
            drawSlots(canvas, r[0], r[1], r[2], r[3], density, look, upper, currSlot, provisional, false, belowDocked);
        } catch (Throwable error) {
            Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS, error);
        }
    }

    private float[] computeRegion(Look look, float density) {
        if (overlayHost != null && overlayHost != videoHost && videoHost != null && POS_BELOW.equals(look.position)) {
            int topY = relativeBottom(videoHost, overlayHost);
            int dockH = Math.min(height - topY, Math.round(140f * density));
            return new float[]{0f, topY, width, topY + Math.max(dockH, Math.round(68f * density))};
        }
        return new float[]{0f, 0f, width, height};
    }

    private static int relativeBottom(View child, View host) {
        int[] childLoc = new int[2];
        int[] hostLoc = new int[2];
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
        Look look = Look.current();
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
        // Scale density gently for miniature preview card while preserving relative size differences
        float previewDensity = density * 0.65f;
        drawSlots(canvas, region.left, region.top, region.left + region.width(), region.top + region.height(),
                previewDensity, look, upper, curr, false, false, below);
    }

    static void drawSlots(Canvas canvas, float regLeft, float regTop, float regRight, float regBottom,
                          float density, Look look, Slot upper, Slot lower,
                          boolean provisional, boolean isHint, boolean belowDocked) {
        float w = regRight - regLeft;
        float h = regBottom - regTop;
        if (w <= 0f || h <= 0f) return;

        float mainSize = textSizePx(density, look.size);
        if (w < mainSize * MIN_WIDTH_TEXTS) return;

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint mainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        mainPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        mainPaint.setTextSize(mainSize);
        subPaint.setTypeface(Typeface.SANS_SERIF);
        subPaint.setTextSize(mainSize * 0.80f);

        boolean outlineMode = THEME_OUTLINE.equals(look.theme) || "none".equals(look.opacity);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokePaint.setStrokeWidth(Math.max(2.5f * density, mainSize * 0.18f));
        strokePaint.setColor(STROKE_COLOR);

        float padH = 12f * density;
        float padV = 6.5f * density;
        float maxTextW = w * 0.88f - padH * 2f;

        List<String> upSub = (upper != null && !upper.secondary.isEmpty())
                ? wrapLines(upper.secondary, subPaint, maxTextW, 1) : java.util.Collections.emptyList();
        List<String> upMain = (upper != null && !upper.primary.isEmpty())
                ? wrapLines(upper.primary, mainPaint, maxTextW, 1) : java.util.Collections.emptyList();
        List<String> loSub = (lower != null && !lower.secondary.isEmpty())
                ? wrapLines(lower.secondary, subPaint, maxTextW, 2) : java.util.Collections.emptyList();
        List<String> loMain = (lower != null && !lower.primary.isEmpty())
                ? wrapLines(lower.primary, mainPaint, maxTextW, 2) : java.util.Collections.emptyList();

        if (upSub.isEmpty() && upMain.isEmpty() && loSub.isEmpty() && loMain.isEmpty()) return;

        float maxMeasured = 0f;
        for (String s : upSub) maxMeasured = Math.max(maxMeasured, subPaint.measureText(s));
        for (String s : upMain) maxMeasured = Math.max(maxMeasured, mainPaint.measureText(s));
        for (String s : loSub) maxMeasured = Math.max(maxMeasured, subPaint.measureText(s));
        for (String s : loMain) maxMeasured = Math.max(maxMeasured, mainPaint.measureText(s));

        Paint.FontMetrics subFm = subPaint.getFontMetrics();
        Paint.FontMetrics mainFm = mainPaint.getFontMetrics();
        float subAscent = subFm != null ? subFm.ascent : -(mainSize * 0.80f * 0.85f);
        float subDescent = subFm != null ? subFm.descent : (mainSize * 0.80f * 0.2f);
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
        if (alpha > 0) {
            int rgb = THEME_BOX.equals(look.theme) ? BOX_RGB : PILL_RGB;
            bgPaint.setColor((alpha << 24) | rgb);
            RectF box = new RectF(left, top, left + boxW, top + boxH);
            float radius = THEME_BOX.equals(look.theme) ? 4f * density : 10f * density;
            canvas.drawRoundRect(box, radius, radius, bgPaint);
            if (THEME_PILL.equals(look.theme)) {
                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(Math.max(1f, density));
                borderPaint.setColor(BORDER_COLOR);
                canvas.drawRoundRect(box, radius, radius, borderPaint);
            }
        }

        int primaryRgb = isHint ? (HINT_TEXT_COLOR & 0xFFFFFF) : mainColorRgb(look.color);
        float centerX = regLeft + w * 0.5f;
        float y = top + padV;

        if (hasUpper) {
            drawLines(canvas, upSub, centerX, y, subAscent, subStep, subPaint, strokePaint, outlineMode, SUB_TEXT_COLOR & 0xFFFFFF, 145);
            y += upSub.size() * subStep + pairGapUp;
            drawLines(canvas, upMain, centerX, y, mainAscent, mainStep, mainPaint, strokePaint, outlineMode, primaryRgb, 175);
            y += upMain.size() * mainStep + tierGap;
        }
        if (hasLower) {
            drawLines(canvas, loSub, centerX, y, subAscent, subStep, subPaint, strokePaint, outlineMode, SUB_TEXT_COLOR & 0xFFFFFF, provisional ? 185 : 225);
            y += loSub.size() * subStep + pairGapLo;
            drawLines(canvas, loMain, centerX, y, mainAscent, mainStep, mainPaint, strokePaint, outlineMode, primaryRgb, provisional ? 215 : 255);
        }
    }

    private static void drawLines(Canvas canvas, List<String> lines, float centerX, float startY,
                                  float ascent, float step, Paint fillPaint, Paint strokePaint,
                                  boolean drawStroke, int rgb, int alpha) {
        if (lines.isEmpty()) return;
        fillPaint.setColor((alpha << 24) | (rgb & 0xFFFFFF));
        float y = startY;
        for (String line : lines) {
            float x = centerX - fillPaint.measureText(line) * 0.5f;
            float base = y - ascent;
            if (drawStroke) {
                strokePaint.setTypeface(fillPaint.getTypeface());
                strokePaint.setTextSize(fillPaint.getTextSize());
                strokePaint.setAlpha(Math.min(230, alpha));
                canvas.drawText(line, x, base, strokePaint);
            }
            canvas.drawText(line, x, base, fillPaint);
            y += step;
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
