package app.morphe.extension.youtube.settings.preference;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;
import app.morphe.extension.shared.ui.glass.LiquidGlassBar;
import app.morphe.extension.youtube.patches.YouTubeGlassNavigationBar;
import app.morphe.extension.youtube.settings.Settings;

/**
 * V12.44: the navigation bar over a drawn page, in the settings. The bar is the same {@link LiquidGlassBar} and
 * shader as the real one, at its real size, and samples the page behind it in the same way. The page is
 * dragged up and down to see the glass bend it. Nothing is animated: it is drawn again only when a setting
 * changes or the page is dragged. No resource IDs, no video and no copy of the screen.
 */
@SuppressLint("ViewConstructor")
final class LiquidGlassBarPreview extends FrameLayout {
    static final int HEIGHT_DP = 150;
    private static final int BAR_DP = 56, BOTTOM_DP = 12, CARD_DP = 178;

    private final float density = getResources().getDisplayMetrics().density;
    private final boolean dark = Utils.isDarkModeEnabled(), ko;
    private final Page page;
    private final Bar bar;
    private final LiquidGlassBar glass;
    private int[] shown;
    private int shownQuality;
    private Boolean shownEnabled;
    private float lastY;

    LiquidGlassBarPreview(Context context, boolean ko) {
        super(context);
        this.ko = ko;
        setContentDescription(ko ? "하단바 유리 미리보기, 위아래로 끌면 뒤 화면이 움직임"
                : "Preview of the glass bar, drag up or down to move the page behind it");
        setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(16));
            }
        });
        setClipToOutline(true);
        // The page has to be an earlier sibling of the bar: that is where the renderer looks for it.
        page = new Page(context);
        addView(page, new LayoutParams(-1, -1));
        bar = new Bar(context);
        addView(bar, new LayoutParams(-1, dp(BAR_DP + BOTTOM_DP), android.view.Gravity.BOTTOM));
        GlassCapsuleDrawable capsule = new GlassCapsuleDrawable(bar, bar,
                SeekBarPreference.clampToRange(Settings.NAVIGATION_BAR_GLASS_OPACITY) / 50f, false,
                YouTubeGlassNavigationBar.getRimScale());
        glass = new LiquidGlassBar(bar, bar, capsule);
        bar.setBackground(capsule);
        page.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        bar.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    private int dp(float n) { return Math.round(n * density); }

    /** @param values blur, refraction, opacity and reflection in percent, as they are saved. */
    void show(boolean enabled, int[] values, int quality) {
        if (shownEnabled != null && shownEnabled == enabled && shownQuality == quality
                && java.util.Arrays.equals(shown, values)) return;
        // Battery saver is left out, so the settings can be seen. No touch motion: nothing keeps running.
        glass.configure(values, false, false, quality);
        if (shownEnabled == null || shownEnabled != enabled) {
            // As on the real bar, which is clipped to the capsule while Liquid Glass is on.
            bar.setClipToOutline(enabled);
            bar.invalidateOutline();
        }
        shownEnabled = enabled;
        shownQuality = quality;
        shown = values.clone();
        glass.refresh();
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) { return true; }

    @SuppressLint("ClickableViewAccessibility")
    @Override public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
                lastY = event.getY();
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            case MotionEvent.ACTION_MOVE -> {
                final float move = event.getY() - lastY;
                lastY = event.getY();
                if (move == 0) return true;
                page.offset -= move;
                page.invalidate();
                glass.refresh();
            }
            default -> { }
        }
        return true;
    }

    /** Cards of a feed, repeated without an end. */
    private final class Page extends View {
        private final int background = ThemeUtils.getAppBackgroundColor();
        private final int ink = dark ? 0xFFF1F1F1 : 0xFF0F0F0F, faint = dark ? 0xFFAAAAAA : 0xFF606060;
        private final int[][] skies = {{0xFFFFB36B, 0xFFE0567A}, {0xFFF7F7F2, 0xFFDDE6F2}, {0xFF1C9BD6, 0xFF17415F}};
        private final String[] titles = ko
                ? new String[]{"노을 지는 바다에서 보낸 하루", "흰 배경에서도 잘 보일까?", "밤의 도시를 걷다 4K"}
                : new String[]{"A day by the sea at sunset", "Still readable over white?", "Walking the city at night 4K"};
        private final Shader[] shaders = new Shader[3];
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        /** Starts with the bright picture and its lettering behind the bar, below the title of the first card. */
        float offset = dp(138);

        Page(Context context) { super(context); }

        @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            for (int i = 0; i < 3; i++) {
                shaders[i] = new LinearGradient(0, 0, 0, dp(110), skies[i][0], skies[i][1], Shader.TileMode.CLAMP);
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            canvas.drawColor(background);
            final int card = dp(CARD_DP);
            for (int i = (int) Math.floor(offset / card); i * card < offset + getHeight(); i++) {
                final int save = canvas.save();
                canvas.translate(0, i * card - offset);
                drawCard(canvas, Math.floorMod(i, 3));
                canvas.restoreToCount(save);
            }
        }

        private void drawCard(Canvas canvas, int kind) {
            final float w = getWidth(), h = dp(110);
            paint.setShader(shaders[kind]);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
            switch (kind) {
                case 0 -> {
                    paint.setColor(0xFFFFF0B8);
                    canvas.drawCircle(w * 0.7f, dp(52), dp(20), paint);
                    paint.setColor(0xFF7A2E5C);
                    path.rewind();
                    path.moveTo(0, h);
                    path.lineTo(0, dp(70));
                    path.lineTo(w * 0.18f, dp(40));
                    path.lineTo(w * 0.36f, dp(78));
                    path.lineTo(w * 0.5f, dp(60));
                    path.lineTo(w * 0.68f, h);
                    path.close();
                    canvas.drawPath(path, paint);
                    paint.setColor(0xFF2E1B45);
                    canvas.drawRect(0, dp(96), w, h, paint);
                }
                case 1 -> {
                    paint.setColor(0xFFE8322F);
                    canvas.drawCircle(w * 0.14f, dp(62), dp(30), paint);
                    paint.setColor(0xFFFFC53D);
                    canvas.drawRect(w * 0.7f, dp(12), w * 0.78f, h, paint);
                    paint.setColor(0xFF2F7BEA);
                    canvas.drawRoundRect(w * 0.82f, dp(24), w * 1.1f, dp(92), dp(10), dp(10), paint);
                    paint.setColor(0xFF1B1B1F);
                    paint.setTextAlign(Paint.Align.LEFT);
                    paint.setTypeface(Typeface.DEFAULT_BOLD);
                    paint.setTextSize(dp(30));
                    canvas.drawText("GLASS", w * 0.3f, dp(40), paint);
                    canvas.drawText("4K 60", w * 0.3f, dp(76), paint);
                }
                default -> {
                    for (int i = 0; i < 9; i++) {
                        final float left = w * i / 9f, top = dp(34 + (i * 37) % 46);
                        paint.setColor(i % 2 == 0 ? 0xFF0B1D33 : 0xFF122C4A);
                        canvas.drawRect(left, top, left + w / 9f + 1, h, paint);
                        paint.setColor(0xFFFFD766);
                        for (float y = top + dp(6); y < h - dp(6); y += dp(12)) {
                            canvas.drawRect(left + dp(7), y, left + dp(12), y + dp(5), paint);
                            canvas.drawRect(left + dp(19), y, left + dp(24), y + dp(5), paint);
                        }
                    }
                }
            }
            paint.setColor(skies[kind][1]);
            canvas.drawCircle(dp(30), dp(136), dp(16), paint);
            paint.setTextAlign(Paint.Align.LEFT);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(dp(15));
            paint.setColor(ink);
            canvas.drawText(titles[kind], dp(56), dp(134), paint);
            paint.setTypeface(Typeface.DEFAULT);
            paint.setTextSize(dp(12));
            paint.setColor(faint);
            canvas.drawText(ko ? "조회수 12만회 · 3일 전" : "120K views · 3 days ago", dp(56), dp(152), paint);
        }
    }

    /** Laid out as the real bar: the capsule has room at its sides and below it. */
    private final class Bar extends LinearLayout implements GlassCapsuleDrawable.Host {
        private final RectF clip = new RectF();
        private final Rect clipBounds = new Rect(), viewBounds = new Rect();

        Bar(Context context) {
            super(context);
            setPadding(YouTubeGlassNavigationBar.MARGIN_HORIZONTAL, 0,
                    YouTubeGlassNavigationBar.MARGIN_HORIZONTAL, dp(BOTTOM_DP));
            String[] labels = ko ? new String[]{"홈", "Shorts", "", "구독", "내 페이지"}
                    : new String[]{"Home", "Shorts", "", "Subs", "You"};
            for (int i = 0; i < 5; i++) addView(new Tab(context, i, labels[i]), new LayoutParams(0, -1, 1));
            setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    viewBounds.set(0, 0, view.getWidth(), view.getHeight());
                    getCapsule(viewBounds, clip);
                    clip.round(clipBounds);
                    outline.setRoundRect(clipBounds, getCornerRadius(clip));
                }
            });
        }

        @Override public void getCapsule(Rect bounds, RectF capsule) {
            capsule.set(bounds.left + getPaddingLeft(), bounds.top,
                    bounds.right - getPaddingRight(), bounds.bottom - getPaddingBottom());
        }

        @Override public View getSelectedTabView() { return getChildAt(0); }

        @Override public boolean drawCapsule(GlassCapsuleDrawable drawable, Canvas canvas, RectF capsule) {
            if (shownEnabled == null || !shownEnabled) return false;
            glass.draw(canvas, capsule);
            return true;
        }

        @Override public float getCornerRadius(RectF capsule) {
            return capsule.height() * (shownEnabled != null && shownEnabled ? 0.5f
                    : YouTubeGlassNavigationBar.getCornerRadiusFraction());
        }
    }

    /** An icon and a label, drawn here so no icon of the app is needed. */
    private final class Tab extends View {
        private final int kind;
        private final String label;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Tab(Context context, int kind, String label) {
            super(context);
            this.kind = kind;
            this.label = label;
            paint.setColor(dark ? 0xFFFFFFFF : 0xFF0F0F0F);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(9 * density);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            path.rewind();
            switch (kind) {
                case 0 -> {
                    path.moveTo(0, dp(-9)); path.lineTo(dp(9), dp(-2)); path.lineTo(dp(9), dp(9));
                    path.lineTo(dp(3), dp(9)); path.lineTo(dp(3), dp(3)); path.lineTo(dp(-3), dp(3));
                    path.lineTo(dp(-3), dp(9)); path.lineTo(dp(-9), dp(9)); path.lineTo(dp(-9), dp(-2));
                    path.close();
                }
                case 1 -> {
                    path.addRoundRect(dp(-7), dp(-9), dp(7), dp(9), dp(5), dp(5), Path.Direction.CW);
                    path.moveTo(dp(-2), dp(-4)); path.lineTo(dp(4), 0); path.lineTo(dp(-2), dp(4)); path.close();
                }
                case 2 -> {
                    path.addCircle(0, 0, dp(14), Path.Direction.CW);
                    path.moveTo(dp(-6), 0); path.lineTo(dp(6), 0); path.moveTo(0, dp(-6)); path.lineTo(0, dp(6));
                }
                case 3 -> {
                    path.addRoundRect(dp(-9), dp(-4), dp(9), dp(9), dp(3), dp(3), Path.Direction.CW);
                    path.moveTo(dp(-6), dp(-8)); path.lineTo(dp(6), dp(-8));
                }
                default -> {
                    path.addCircle(0, dp(-4), dp(4), Path.Direction.CW);
                    path.addArc(dp(-8), dp(3), dp(8), dp(17), 200, 140);
                }
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            final float x = getWidth() / 2f;
            final int save = canvas.save();
            canvas.translate(x, kind == 2 ? getHeight() / 2f : dp(20));
            // The selected tab has a filled icon, as in the app.
            paint.setStyle(kind == 0 ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.6f));
            canvas.drawPath(path, paint);
            canvas.restoreToCount(save);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawText(label, x, dp(45), paint);
        }
    }
}
