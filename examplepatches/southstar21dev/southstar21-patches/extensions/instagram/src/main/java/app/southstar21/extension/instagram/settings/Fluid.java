package app.southstar21.extension.instagram.settings;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * The menu's building blocks: a big bold title, solid rounded cards with a thin light
 * edge, thick pill sliders with their label inside, segmented controls, round glass buttons and
 * a floating glass bar, all of which give a little when pressed and spring back.
 * <p>
 * It's built to cost no more than the glass people already run in the feed: cards and controls
 * are flat fills, and the only blur is in {@link Glass}, which re-records what's behind it when
 * that scrolls, at a quarter of its size, and blurs it once.
 */
public final class Fluid {
    private Fluid() {
    }

    public static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);
    public static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);

    // region Palette

    /** The colors of one theme, light or dark. */
    public static final class Palette {
        public final boolean dark;
        public final int bg, card, text, sub, track, off, idle, seg, segSel, div, accent, icon, tick,
                rim, glassFill, glassRim, scrim, warn;
        /** Red for what can't be taken back: Delete, Discard, Reset all. */
        public final int danger;
        /** The accent as words: a lighter tint on dark cards, where the accent itself reads dim. */
        public final int accentInk;

        public Palette(boolean dark) {
            this.dark = dark;
            accent = 0xFF4F5BD5;
            accentInk = dark ? 0xFF9BA3F5 : accent;
            warn = 0xFFE8590C;
            danger = dark ? 0xFFFF6B6E : 0xFFE5484D;
            if (dark) {
                bg = Color.BLACK;
                card = 0xFF1C1C21;
                text = 0xFFF4F4F8;
                sub = 0xFFA9A9B4;
                track = 0xFF2A2A31;
                off = 0xFF3A3A42;
                idle = 0x14FFFFFF;
                seg = 0xFF1C1C21;
                segSel = 0xFF34343C;
                div = 0x12FFFFFF;
                icon = 0xFFF4F4F8;
                tick = 0x59FFFFFF;
                rim = 0x12FFFFFF;
                glassFill = 0x1FFFFFFF;
                glassRim = 0x29FFFFFF;
                scrim = 0x99000000;
            } else {
                bg = 0xFFEDEEF2;
                card = 0xFFF9F9FB;
                text = 0xFF141414;
                sub = 0xFF5C5C66;
                track = 0xFFE4E5EA;
                off = 0xFFCFCFD6;
                idle = 0x1F78788C;
                seg = 0xFFE1E2E8;
                segSel = Color.WHITE;
                div = 0x0F000000;
                icon = 0xFF141414;
                tick = 0x38000000;
                rim = 0xE6FFFFFF;
                glassFill = 0x8CFFFFFF;
                glassRim = 0xBFFFFFFF;
                scrim = 0x520A0C18;
            }
        }

        /** Follows the system's dark theme, like the rest of the menu. */
        public static Palette of(Context context) {
            int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return new Palette(mode == Configuration.UI_MODE_NIGHT_YES);
        }
    }

    // endregion

    // region Small helpers

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static TextView text(Context context, CharSequence s, float sp, int color, Typeface face) {
        TextView t = new TextView(context);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(face);
        t.setIncludeFontPadding(false);
        return t;
    }

    /** The page's big bold title, left aligned. */
    public static TextView title(Context context, CharSequence s, Palette p) {
        TextView t = text(context, s, 32, p.text, BOLD);
        t.setLetterSpacing(-0.015f);
        return t;
    }

    /** A small grey heading over a card. */
    public static TextView heading(Context context, CharSequence s, Palette p) {
        TextView t = text(context, s, 14, p.sub, MEDIUM);
        t.setPadding(dp(context, 32), dp(context, 22), dp(context, 32), dp(context, 10));
        return t;
    }

    /** A solid card: rounded, with a thin light edge. A plain shape, no shadow or blur. */
    public static GradientDrawable card(Context context, Palette p, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(p.card);
        d.setCornerRadius(dp(context, radiusDp));
        d.setStroke(Math.max(1, dp(context, 1)), p.rim);
        return d;
    }

    /** The color of the "Beta" badge. */
    public static final int BETA = 0xFFE8590C;

    /**
     * The one "Beta" badge, wherever a beta is named (menu rows, page titles, sheets): orange
     * words on a faint orange pill, the words lighter in the dark.
     */
    public static TextView betaBadge(Context context, Palette p) {
        int ink = p.dark ? Color.rgb(Color.red(BETA) + (255 - Color.red(BETA)) * 35 / 100,
                Color.green(BETA) + (255 - Color.green(BETA)) * 35 / 100,
                Color.blue(BETA) + (255 - Color.blue(BETA)) * 35 / 100) : BETA;
        TextView badge = text(context, "Beta", 12, ink, BOLD);
        badge.setLineSpacing(0, 1f);
        badge.setSingleLine(true);
        badge.setPadding(dp(context, 9), dp(context, 4), dp(context, 9), dp(context, 4));
        badge.setBackground(pill((BETA & 0x00FFFFFF) | (p.dark ? 0x33000000 : 0x1F000000)));
        return badge;
    }

    public static GradientDrawable pill(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(10000f);
        return d;
    }

    /**
     * Gives {@code view} an elastic press: it squeezes a little while
     * held and eases back to its size when let go, never past it (that would be clipped). Scale only, so nothing is laid out again.
     * Doesn't take the touch: clicks work as before.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void press(View view, float squeezeX, float squeezeY) {
        view.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(squeezeX).scaleY(squeezeY).setDuration(120).setInterpolator(EASE).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(EASE).start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    public static void press(View view) {
        press(view, 0.94f, 0.92f);
    }

    // endregion

    // region Icons

    public enum Icon { BACK, NEXT, PREV, RESET, EYE, BUILDS, PLUS, CHECK, DOTS }

    /** A line icon on a 24 unit grid, drawn at {@code sizeDp}. */
    public static Drawable icon(Context context, Icon kind, int color, float sizeDp) {
        return new IconDrawable(kind, color, dp(context, sizeDp), context.getResources().getDisplayMetrics().density);
    }

    private static final class IconDrawable extends Drawable {
        private final Icon kind;
        private final int size;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        IconDrawable(Icon kind, int color, int size, float density) {
            this.kind = kind;
            this.size = size;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            // On the 24 unit grid: draw() scales the canvas to the icon's size.
            paint.setStrokeWidth(2f);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void draw(Canvas canvas) {
            float s = getBounds().width() / 24f;
            int save = canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(s, s);
            path.reset();
            paint.setStyle(Paint.Style.STROKE);
            switch (kind) {
                case BACK:
                case PREV:
                    path.moveTo(15, 5);
                    path.lineTo(8, 12);
                    path.lineTo(15, 19);
                    canvas.drawPath(path, paint);
                    break;
                case NEXT:
                    path.moveTo(9, 5);
                    path.lineTo(16, 12);
                    path.lineTo(9, 19);
                    canvas.drawPath(path, paint);
                    break;
                case RESET:
                    canvas.drawArc(5, 5, 19, 19, -30, 290, false, paint);
                    path.moveTo(19.4f, 3.5f);
                    path.lineTo(19.2f, 8.2f);
                    path.lineTo(14.6f, 7.6f);
                    canvas.drawPath(path, paint);
                    break;
                case EYE:
                    path.moveTo(2.5f, 12);
                    path.cubicTo(5.5f, 6.5f, 18.5f, 6.5f, 21.5f, 12);
                    path.cubicTo(18.5f, 17.5f, 5.5f, 17.5f, 2.5f, 12);
                    canvas.drawPath(path, paint);
                    canvas.drawCircle(12, 12, 3, paint);
                    break;
                case BUILDS:
                    canvas.drawRoundRect(4, 9, 20, 20, 3, 3, paint);
                    path.moveTo(6.5f, 5.5f);
                    path.lineTo(17.5f, 5.5f);
                    canvas.drawPath(path, paint);
                    break;
                case PLUS:
                    path.moveTo(12, 5);
                    path.lineTo(12, 19);
                    path.moveTo(5, 12);
                    path.lineTo(19, 12);
                    canvas.drawPath(path, paint);
                    break;
                case CHECK:
                    path.moveTo(5, 12.5f);
                    path.lineTo(10, 17);
                    path.lineTo(19, 7.5f);
                    canvas.drawPath(path, paint);
                    break;
                case DOTS:
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(6, 12, 1.8f, paint);
                    canvas.drawCircle(12, 12, 1.8f, paint);
                    canvas.drawCircle(18, 12, 1.8f, paint);
                    break;
                default:
                    break;
            }
            canvas.restoreToCount(save);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * A round button for the top of a page: a light, see-through fill and a bright edge, meant to
     * sit on a {@link Glass} band, which does the blurring for all of them at once.
     */
    public static View roundButton(Context context, Palette p, Icon kind, String description, Runnable action) {
        FrameLayout b = new FrameLayout(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(p.glassFill);
        bg.setStroke(Math.max(1, dp(context, 1)), p.glassRim);
        b.setBackground(bg);
        android.widget.ImageView i = new android.widget.ImageView(context);
        i.setImageDrawable(icon(context, kind, p.icon, 22));
        b.addView(i, new FrameLayout.LayoutParams(dp(context, 22), dp(context, 22), Gravity.CENTER));
        b.setContentDescription(description);
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
        press(b, 0.9f, 0.84f);
        return b;
    }

    /**
     * A full width pill button. {@code primary} fills it with the accent; otherwise it's a card
     * colored pill.
     */
    public static TextView button(Context context, Palette p, CharSequence label, boolean primary, Runnable action) {
        TextView b = text(context, label, 16, primary ? Color.WHITE : p.text, BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(pill(primary ? p.accent : p.card));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> action.run());
        press(b);
        return b;
    }

    // endregion

    // region Pill slider

    /**
     * A thick pill slider: the filled part is the accent, its name sits inside on
     * the left and its value on the right. Taps and
     * sideways drags set it; vertical drags are left to the page's scrolling. An optional line
     * through it marks Instagram's own (or the default) value.
     */
    public static final class PillSlider extends View {
        public interface Listener {
            void onChanged(int value, boolean fromUser);
        }

        public interface Format {
            String format(int value);
        }

        private final Palette p;
        private final float density;
        private final int min, max;
        private int value;
        private int stock = Integer.MIN_VALUE;
        private String label;
        private Format format;
        private Listener listener;
        private Runnable onRelease;
        /** A line icon before the label, or null; drawn in the label's color. */
        private Drawable icon;
        private android.graphics.ColorFilter iconOnTrack, iconOnFill;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint notchPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path pillPath = new Path();
        private final int slop;
        private float downX, downY;
        private boolean dragging, decided;

        public PillSlider(Context context, Palette p, String label, int min, int max, int value) {
            super(context);
            this.p = p;
            this.density = context.getResources().getDisplayMetrics().density;
            this.label = label;
            this.min = min;
            this.max = max;
            this.value = clamp(value);
            trackPaint.setColor(p.track);
            fillPaint.setColor(p.accent);
            textPaint.setTypeface(BOLD);
            notchPaint.setColor(p.tick);
            slop = ViewConfiguration.get(context).getScaledTouchSlop();
            setFocusable(true);
            setClickable(true);
        }

        public void setListener(Listener listener) {
            this.listener = listener;
        }

        public void setOnRelease(Runnable onRelease) {
            this.onRelease = onRelease;
        }

        public void setFormat(Format format) {
            this.format = format;
            invalidate();
        }

        /** Marks {@code stock} with a line through the pill; {@link Integer#MIN_VALUE} for none. */
        public void setStock(int stock) {
            this.stock = stock;
            invalidate();
        }

        public void setLabel(String label) {
            this.label = label;
            invalidate();
        }

        /**
         * Puts a line icon before the label, inside the pill: in the text color on the track and
         * white where the fill covers it, like the words. Null for none.
         */
        public void setIcon(Drawable icon) {
            this.icon = icon;
            iconOnTrack = new android.graphics.PorterDuffColorFilter(p.text, PorterDuff.Mode.SRC_IN);
            iconOnFill = new android.graphics.PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
            invalidate();
        }

        /** Where the label starts: after the icon, when there is one. */
        private float labelStart() {
            return (icon != null ? 16 + 19 + 8 : 16) * density;
        }

        public int value() {
            return value;
        }

        public void setValue(int v) {
            v = clamp(v);
            if (v == value) return;
            value = v;
            invalidate();
        }

        private int clamp(int v) {
            return Math.max(min, Math.min(max, v));
        }

        private String valueText() {
            return format != null ? format.format(value) : String.valueOf(value);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(44 * density));
        }

        private float fraction(int v) {
            return max == min ? 0f : (v - min) / (float) (max - min);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), r = h / 2f;
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, r, r, trackPaint);
            pillPath.reset();
            pillPath.addRoundRect(rect, r, r, Path.Direction.CW);
            int clip = canvas.save();
            canvas.clipPath(pillPath);
            // The fill ends in a straight edge, cut to the pill's round ends.
            float fill = fraction(value) * w;
            canvas.drawRect(0, 0, fill, h, fillPaint);
            // At either end the pill's own end marks stock: a line there would only be a sliver
            // poking out of the round end.
            if (stock != Integer.MIN_VALUE && stock > min && stock < max) {
                // A line where the fill's edge sits at stock, kept clear of the words.
                float edge = 6 * density;
                float x = Math.max(edge, Math.min(w - edge, fraction(stock) * w));
                notchPaint.setColor(x < fill ? 0x73FFFFFF : p.tick);
                float half = 0.75f * density;
                textPaint.setTextSize(15 * density);
                float labelEnd = labelStart() + textPaint.measureText(label);
                textPaint.setTextSize(14 * density);
                float valueStart = w - 16 * density - textPaint.measureText(valueText());
                float gap = 6 * density;
                boolean onWords = x > 16 * density - gap && x < labelEnd + gap || x > valueStart - gap;
                if (onWords) {
                    float textHalf = 10 * density;
                    canvas.drawRect(x - half, 0, x + half, h / 2f - textHalf, notchPaint);
                    canvas.drawRect(x - half, h / 2f + textHalf, x + half, h, notchPaint);
                } else {
                    canvas.drawRect(x - half, 0, x + half, h, notchPaint);
                }
            }
            canvas.restoreToCount(clip);
            // The words in the page's colors, then again in white on the filled part only, so
            // a word the fill's edge crosses changes color right at the edge.
            drawWords(canvas, w, h, p.text, p.sub);
            int save = canvas.save();
            canvas.clipRect(0, 0, fill, h);
            drawWords(canvas, w, h, Color.WHITE, Color.WHITE);
            canvas.restoreToCount(save);
        }

        private void drawWords(Canvas canvas, float w, float h, int labelColor, int valueColor) {
            textPaint.setTextSize(15 * density);
            float base = h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f;
            textPaint.setColor(labelColor);
            if (icon != null) {
                int size = Math.round(19 * density), left = Math.round(16 * density);
                int top = Math.round((h - size) / 2f);
                icon.setBounds(left, top, left + size, top + size);
                icon.setColorFilter(labelColor == Color.WHITE ? iconOnFill : iconOnTrack);
                icon.draw(canvas);
            }
            canvas.drawText(label, labelStart(), base, textPaint);
            String vt = valueText();
            textPaint.setTextSize(14 * density);
            float vw = textPaint.measureText(vt);
            textPaint.setColor(valueColor);
            canvas.drawText(vt, w - 16 * density - vw, base, textPaint);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX();
                    downY = e.getY();
                    dragging = false;
                    decided = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!decided) {
                        float dx = Math.abs(e.getX() - downX), dy = Math.abs(e.getY() - downY);
                        if (dx < slop && dy < slop) return true;
                        decided = true;
                        if (dy > dx) return false;
                        dragging = true;
                        ViewParent parent = getParent();
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                    }
                    if (dragging) setFromX(e.getX());
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!decided) setFromX(e.getX());
                    // fall through
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    if (onRelease != null) onRelease.run();
                    return true;
                default:
                    return true;
            }
        }

        private void setFromX(float x) {
            float h = getHeight();
            float f = (x - h / 2f) / Math.max(1f, getWidth() - h);
            int v = clamp(Math.round(min + Math.max(0f, Math.min(1f, f)) * (max - min)));
            if (v == value) return;
            value = v;
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            invalidate();
            if (listener != null) listener.onChanged(v, true);
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return android.widget.SeekBar.class.getName();
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setContentDescription(label + ", " + valueText());
            info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                    AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, min, max, value));
            if (value < max) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            if (value > min) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            int step = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? 1
                    : action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD ? -1 : 0;
            if (step == 0) return super.performAccessibilityAction(action, arguments);
            int v = clamp(value + step);
            if (v == value) return false;
            value = v;
            invalidate();
            if (listener != null) listener.onChanged(v, true);
            if (onRelease != null) onRelease.run();
            return true;
        }
    }

    // endregion

    // region Segmented control

    /** A row of choices in a grey pill, the chosen one on a white (or lighter) pill that glides. */
    public static final class Segmented extends View {
        public interface Listener {
            void onPicked(int index);
        }

        private final Palette p;
        private final float density;
        private final String[] labels;
        private int chosen;
        /** Where the pill is, in tabs (0 is the first). */
        private float at;
        private ValueAnimator glide;
        private Listener listener;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float heightDp, textSp;
        private final int slop;
        private float downX, downY, grabOffset;
        private boolean dragging;
        private int hovered;

        public Segmented(Context context, Palette p, String[] labels, int chosen, float heightDp, float textSp) {
            super(context);
            this.p = p;
            this.density = context.getResources().getDisplayMetrics().density;
            this.labels = labels;
            this.chosen = chosen;
            this.at = chosen;
            this.hovered = chosen;
            this.heightDp = heightDp;
            this.textSp = textSp;
            this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
            textPaint.setTextAlign(Paint.Align.CENTER);
            setClickable(true);
            setFocusable(true);
            // The pill's shadow needs a software layer only before Android 9 (see SpringSwitch).
            if (!p.dark && android.os.Build.VERSION.SDK_INT < 28) setLayerType(LAYER_TYPE_SOFTWARE, null);
        }

        public void setListener(Listener listener) {
            this.listener = listener;
        }

        public int chosen() {
            return chosen;
        }

        public void setChosen(int index, boolean animate) {
            if (index == chosen && at == index) return;
            chosen = index;
            hovered = index;
            if (glide != null) glide.cancel();
            if (!animate) {
                at = index;
                invalidate();
                return;
            }
            glideTo(index);
        }

        /** Slides the pill to a tab. It never goes past it, so it stays inside the track. */
        private void glideTo(int index) {
            if (glide != null) glide.cancel();
            if (at == index) {
                invalidate();
                return;
            }
            glide = ValueAnimator.ofFloat(at, index);
            glide.setDuration(300);
            glide.setInterpolator(EASE);
            glide.addUpdateListener(a -> {
                at = (float) a.getAnimatedValue();
                invalidate();
            });
            glide.start();
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(heightDp * density));
        }

        private float pad() {
            return 3 * density;
        }

        private float cell() {
            return (getWidth() - 2 * pad()) / labels.length;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), pad = pad();
            paint.clearShadowLayer();
            paint.setColor(p.seg);
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, h / 2f, h / 2f, paint);
            float cell = cell();
            float left = pad + at * cell;
            rect.set(left, pad, left + cell, h - pad);
            paint.setColor(p.segSel);
            if (!p.dark) paint.setShadowLayer(3 * density, 0, density, 0x1F000000);
            float r = rect.height() / 2f;
            canvas.drawRoundRect(rect, r, r, paint);
            paint.clearShadowLayer();
            textPaint.setTextSize(textSp * density);
            float base = h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f;
            int lit = dragging ? hovered : chosen;
            for (int i = 0; i < labels.length; i++) {
                boolean sel = i == lit;
                textPaint.setTypeface(sel ? BOLD : MEDIUM);
                textPaint.setColor(sel ? p.text : p.sub);
                canvas.drawText(labels[i], pad + (i + 0.5f) * cell, base, textPaint);
            }
        }

        private int indexAt(float x) {
            int i = (int) ((x - pad()) / cell());
            return Math.max(0, Math.min(labels.length - 1, i));
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    downX = e.getX();
                    downY = e.getY();
                    dragging = false;
                    // Held on the pill: it moves with the finger from where it was grabbed.
                    // Anywhere else: a drag brings it under the finger.
                    grabOffset = indexAt(downX) == chosen ? (downX - pad()) / cell() - 0.5f - at : 0f;
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    float dx = e.getX() - downX, dy = e.getY() - downY;
                    if (!dragging && Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy)) {
                        dragging = true;
                        ViewParent parent = getParent();
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                        if (glide != null) glide.cancel();
                    }
                    if (dragging) {
                        int last = labels.length - 1;
                        at = Math.max(0f, Math.min(last, (e.getX() - pad()) / cell() - 0.5f - grabOffset));
                        int near = Math.round(at);
                        if (near != hovered) {
                            hovered = near;
                            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        }
                        invalidate();
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    int pick = chosen;
                    if (dragging) pick = hovered;
                    else if (e.getActionMasked() == MotionEvent.ACTION_UP) pick = indexAt(e.getX());
                    boolean changed = pick != chosen;
                    dragging = false;
                    chosen = pick;
                    hovered = pick;
                    glideTo(pick);
                    if (changed) {
                        if (e.getActionMasked() == MotionEvent.ACTION_UP) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        if (listener != null) listener.onPicked(pick);
                    }
                    return true;
                }
                default:
                    return true;
            }
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setContentDescription(TextUtils.join(", ", labels) + ". " + labels[chosen] + " chosen");
        }
    }

    // endregion

    // region Glass

    /**
     * The menu's glass: what scrolls behind it, blurred, under a light wash and a bright edge.
     * As a {@link #BAR} it's a pill (a floating action bar); as a {@link #BAND} it's the strip
     * along the top of a page, fading out at its bottom, under the page's round buttons.
     * <p>
     * It costs what one piece of the feed's glass does: the content behind it is recorded at a
     * quarter of its size and blurred once, again only when the page scrolls or is laid out. No
     * compositing layers, nothing redrawn while the page sits still. Before Android 12, where
     * there's no blur, it's a near solid fill.
     */
    @SuppressLint({"NewApi", "ViewConstructor"})
    public static final class Glass extends FrameLayout {
        public static final int BAR = 0, BAND = 1;
        private static final float SCALE = 0.25f;

        private final Palette p;
        private final int kind;
        private final float density;
        private final float blurPx;
        private View source;
        private RenderNode node;
        private float nodeBlur = -1f;
        private final Paint washPaint = new Paint();
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fadePaint = new Paint();
        private final RectF rect = new RectF();
        private final int[] here = new int[2], there = new int[2];
        private int fadeHeight = -1;
        private final ViewTreeObserver.OnScrollChangedListener onScroll = this::invalidate;
        private final ViewTreeObserver.OnGlobalLayoutListener onLayout = this::invalidate;

        public Glass(Context context, Palette p, int kind) {
            super(context);
            this.p = p;
            this.kind = kind;
            this.density = context.getResources().getDisplayMetrics().density;
            this.blurPx = (kind == BAR ? 18 : 14) * density;
            setWillNotDraw(false);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(1f, density));
            rimPaint.setColor(p.dark ? 0x24FFFFFF : 0xCCFFFFFF);
            fadePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            if (kind == BAR) {
                setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), view.getHeight() / 2f);
                    }
                });
                setClipToOutline(true);
                setElevation(8 * density);
                if (Build.VERSION.SDK_INT >= 28) {
                    setOutlineAmbientShadowColor(p.dark ? Color.BLACK : 0xFF141428);
                    setOutlineSpotShadowColor(p.dark ? Color.BLACK : 0xFF141428);
                }
            }
        }

        /** What's behind it, usually the page's ScrollView (its scrolling is followed). */
        public void setSource(View source) {
            this.source = source;
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnScrollChangedListener(onScroll);
            getViewTreeObserver().addOnGlobalLayoutListener(onLayout);
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnScrollChangedListener(onScroll);
            getViewTreeObserver().removeOnGlobalLayoutListener(onLayout);
            super.onDetachedFromWindow();
        }

        private boolean blurs(Canvas canvas) {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && canvas.isHardwareAccelerated()
                    && source != null && source.isAttachedToWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            boolean blur = blurs(canvas);
            if (kind == BAND) {
                // Only once the page has scrolled under it: at the top there's nothing to blur,
                // and the page's own title stays sharp.
                float shown = source instanceof ScrollView
                        ? Math.min(1f, source.getScrollY() / (24f * density)) : 1f;
                if (shown <= 0f) return;
                int layer = canvas.saveLayerAlpha(0, 0, w, h, Math.round(255 * shown));
                if (blur) drawBlur(canvas, w, h);
                washPaint.setColor(blur ? (p.bg & 0x00FFFFFF) | 0xCC000000 : p.bg);
                canvas.drawRect(0, 0, w, h, washPaint);
                updateFade(h);
                canvas.drawRect(0, 0, w, h, fadePaint);
                canvas.restoreToCount(layer);
                return;
            }
            if (blur) drawBlur(canvas, w, h);
            int wash = p.dark ? 0x8C28283A : 0x99F9F9FB;
            washPaint.setColor(blur ? wash : (p.card & 0x00FFFFFF) | 0xF2000000);
            canvas.drawRect(0, 0, w, h, washPaint);
            float inset = rimPaint.getStrokeWidth() / 2f;
            rect.set(inset, inset, w - inset, h - inset);
            canvas.drawRoundRect(rect, h / 2f, h / 2f, rimPaint);
        }

        private void updateFade(int h) {
            if (h == fadeHeight) return;
            fadeHeight = h;
            // Solid down past the buttons on it, then a short fade: content shows sharp only below them.
            fadePaint.setShader(new LinearGradient(0, 0, 0, h, new int[]{Color.BLACK, Color.BLACK, Color.TRANSPARENT},
                    new float[]{0f, 0.8f, 1f}, Shader.TileMode.CLAMP));
        }

        private void drawBlur(Canvas canvas, int w, int h) {
            if (node == null) node = new RenderNode("FluidGlass");
            float r = blurPx * SCALE;
            if (r != nodeBlur) {
                node.setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
                nodeBlur = r;
            }
            int sw = Math.max(1, Math.round(w * SCALE)), sh = Math.max(1, Math.round(h * SCALE));
            node.setPosition(0, 0, sw, sh);
            getLocationInWindow(here);
            source.getLocationInWindow(there);
            RecordingCanvas rc = node.beginRecording(sw, sh);
            try {
                rc.drawColor(p.bg);
                rc.scale(SCALE, SCALE);
                rc.translate(there[0] - here[0], there[1] - here[1]);
                // A ScrollView's own drawing leaves its scroll to the view drawing it: apply it here.
                if (source instanceof ScrollView || source instanceof android.widget.HorizontalScrollView) {
                    rc.translate(-source.getScrollX(), -source.getScrollY());
                }
                source.draw(rc);
            } finally {
                node.endRecording();
            }
            int save = canvas.save();
            canvas.scale(1f / SCALE, 1f / SCALE);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(save);
        }
    }

    // endregion

    // region Rows

    /**
     * A row for a card: a name, an optional line under it, and a switch at the end. Tapping the
     * row flips the switch.
     */
    public static LinearLayout switchRow(Context context, Palette p, String name, String sub, SpringSwitch sw) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 20), dp(context, 12), dp(context, 16), dp(context, 12));
        row.setMinimumHeight(dp(context, 56));
        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView n = text(context, name, 16, p.text, BOLD);
        words.addView(n);
        TextView s = text(context, sub == null ? "" : sub, 13, p.sub, Typeface.DEFAULT);
        s.setPadding(0, dp(context, 3), 0, 0);
        s.setVisibility(TextUtils.isEmpty(sub) ? GONE : VISIBLE);
        s.setLineSpacing(0, 1.15f);
        words.addView(s);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        // Room between the words and the switch, so a long line never runs into it.
        swLp.leftMargin = dp(context, 12);
        row.addView(sw, swLp);
        row.setOnClickListener(v -> sw.toggle());
        row.setTag(s);
        return row;
    }

    /** Sets the line under a {@link #switchRow}'s name. */
    public static void setRowSub(LinearLayout row, String sub) {
        if (!(row.getTag() instanceof TextView)) return;
        TextView s = (TextView) row.getTag();
        s.setText(sub);
        s.setVisibility(TextUtils.isEmpty(sub) ? View.GONE : View.VISIBLE);
    }

    private static final int GONE = View.GONE, VISIBLE = View.VISIBLE;

    // endregion
}
