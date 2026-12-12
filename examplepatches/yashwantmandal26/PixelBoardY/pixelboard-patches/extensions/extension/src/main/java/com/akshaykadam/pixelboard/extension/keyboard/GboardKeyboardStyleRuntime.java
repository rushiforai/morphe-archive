package com.akshaykadam.pixelboard.extension.keyboard;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.VectorDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.akshaykadam.pixelboard.extension.settings.GboardKeyboardStyleSettings;
import com.akshaykadam.pixelboard.extension.settings.GboardKeyboardStyleSettings.Style;

import java.util.WeakHashMap;

/** Draws PixelBoard's optional keyboard surfaces without replacing key views or gestures. */
public final class GboardKeyboardStyleRuntime {
    private static final ColorStateList GLYPH_COLORS = new ColorStateList(
            new int[][] {new int[] {-android.R.attr.state_enabled}, new int[0]},
            new int[] {0xff9aa5b5, 0xfff5f7ff});
    // These callbacks run on the view's UI thread. Weak keys let detached views be collected.
    private static final WeakHashMap<View, Drawable> originalBackgrounds = new WeakHashMap<>();
    private static final WeakHashMap<TextView, ColorStateList> originalTextColors = new WeakHashMap<>();
    private static final WeakHashMap<ImageView, ColorStateList> originalIconTints = new WeakHashMap<>();

    private GboardKeyboardStyleRuntime() {
    }

    public static void onKeyboardLayout(View keyboard) {
        if (keyboard == null) {
            return;
        }
        try {
            Style style = GboardKeyboardStyleSettings.read(keyboard.getContext());
            if (style == Style.CURRENT && originalBackgrounds.isEmpty()) {
                return;
            }
            applyBackground(keyboard, style, false);
            styleChildren(keyboard, style, false);
        } catch (RuntimeException ignored) {
            // Styling failure must not interfere with Gboard's view layout.
        }
    }

    private static void styleChildren(View view, Style style, boolean insideKey) {
        if (view.getClass().getName().endsWith(".SoftKeyView")) {
            applyBackground(view, style, true);
            insideKey = true;
        }
        insideKey |= view.getClass().getSimpleName().contains("Candidate");
        if (view instanceof TextView text && insideKey) {
            if (style == Style.CURRENT) {
                ColorStateList original = originalTextColors.remove(text);
                if (original != null && text.getTextColors() == GLYPH_COLORS) {
                    text.setTextColor(original);
                }
            } else if (text.getTextColors() != GLYPH_COLORS) {
                originalTextColors.put(text, text.getTextColors());
                text.setTextColor(GLYPH_COLORS);
            }
        } else if (insideKey && view instanceof ImageView icon) {
            ColorStateList tint = icon.getImageTintList();
            if (style == Style.CURRENT) {
                if (originalIconTints.containsKey(icon)) {
                    ColorStateList original = originalIconTints.remove(icon);
                    if (tint == GLYPH_COLORS) {
                        icon.setImageTintList(original);
                    }
                }
            } else if (tint != GLYPH_COLORS && (tint != null || icon.getDrawable() instanceof VectorDrawable)) {
                originalIconTints.put(icon, tint);
                icon.setImageTintList(GLYPH_COLORS);
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                styleChildren(group.getChildAt(i), style, insideKey);
            }
        }
    }

    private static void applyBackground(View view, Style style, boolean key) {
        Drawable current = view.getBackground();
        if (style == Style.CURRENT) {
            if (current instanceof StyleDrawable) {
                setBackgroundPreservingPadding(view, originalBackgrounds.remove(view));
            } else {
                originalBackgrounds.remove(view);
            }
            return;
        }
        if (current instanceof StyleDrawable themed && themed.style == style && themed.key == key) {
            return;
        }
        if (!(current instanceof StyleDrawable)) {
            originalBackgrounds.put(view, current);
        }
        float density = view.getResources().getDisplayMetrics().density;
        setBackgroundPreservingPadding(view, new StyleDrawable(style, key, density));
    }

    private static void setBackgroundPreservingPadding(View view, Drawable background) {
        int start = view.getPaddingStart();
        int top = view.getPaddingTop();
        int end = view.getPaddingEnd();
        int bottom = view.getPaddingBottom();
        view.setBackground(background);
        view.setPaddingRelative(start, top, end, bottom);
    }

    static final class StyleDrawable extends Drawable {
        final Style style;
        final boolean key;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF face = new RectF();
        private final RectF shadow = new RectF();
        private Shader releasedFace;
        private Shader pressedFace;
        private Shader panelFill;
        private RenderNode blurredBackdrop;
        private int alpha = 255;

        StyleDrawable(Style style, boolean key, float density) {
            this.style = style;
            this.key = key;
            this.density = density;
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            if (bounds.isEmpty()) {
                return;
            }
            blurredBackdrop = null;
            if (key) {
                boolean dark = style == Style.DARK_3D;
                releasedFace = gradient(bounds.top, bounds.bottom,
                        dark ? 0xff505966 : 0x38c6e8ff, dark ? 0xff242930 : 0x403f5c86);
                pressedFace = gradient(bounds.top, bounds.bottom,
                        dark ? 0xff3c434d : 0x56ceeaff, dark ? 0xff313942 : 0x7053759d);
            } else {
                panelFill = gradient(bounds.top, bounds.bottom,
                        style == Style.DARK_3D ? 0xff1d2025 : 0xff27364e,
                        style == Style.DARK_3D ? 0xff111318 : 0xff172037);
            }
        }

        private static Shader gradient(float top, float bottom, int start, int end) {
            return new LinearGradient(0, top, 0, bottom, start, end, Shader.TileMode.CLAMP);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            if (!key) {
                setPaintColor(Color.WHITE);
                paint.setShader(panelFill);
                canvas.drawRect(bounds, paint);
                paint.setShader(null);
                if (style == Style.LIQUID_GLASS) {
                    drawFrostedBackdrop(canvas, bounds);
                }
                return;
            }

            boolean dark = style == Style.DARK_3D;
            boolean pressed = hasState(android.R.attr.state_pressed);
            float inset = Math.min(2f * density, Math.min(bounds.width(), bounds.height()) / 8f);
            float radius = Math.min((dark ? 7f : 11f) * density, bounds.height() / 3f);
            shadow.set(bounds);
            shadow.inset(inset, inset);
            face.set(shadow);
            if (dark) {
                positionDarkFace(face, density, pressed);
                setPaintColor(0xff0d1015);
                canvas.drawRoundRect(shadow, radius, radius, paint);
            }
            setPaintColor(Color.WHITE);
            paint.setShader(pressed ? pressedFace : releasedFace);
            canvas.drawRoundRect(face, radius, radius, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density * 0.7f));
            setPaintColor(dark ? (pressed ? 0xff535b66 : 0xff697482) : 0x99dcefff);
            canvas.drawRoundRect(face, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        private void drawFrostedBackdrop(Canvas canvas, Rect bounds) {
            if (Build.VERSION.SDK_INT >= 31 && canvas.isHardwareAccelerated()) {
                try {
                    if (blurredBackdrop == null) {
                        blurredBackdrop = Api31.frostedBackdrop(bounds, density);
                    }
                    canvas.drawRenderNode(blurredBackdrop);
                    return;
                } catch (RuntimeException ignored) {
                    blurredBackdrop = null;
                }
            }
            drawLight(canvas, bounds, 0.22f, 0.24f, 0x4070c8ff);
            drawLight(canvas, bounds, 0.79f, 0.78f, 0x387f84ed);
        }

        private static void drawLight(Canvas canvas, Rect bounds, float x, float y, int color) {
            float centerX = bounds.left + bounds.width() * x;
            float centerY = bounds.top + bounds.height() * y;
            float radius = Math.max(bounds.width(), bounds.height()) * 0.49f;
            Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
            light.setShader(new RadialGradient(centerX, centerY, radius,
                    color, color & 0x00ffffff, Shader.TileMode.CLAMP));
            canvas.drawCircle(centerX, centerY, radius, light);
        }

        private boolean hasState(int state) {
            for (int current : getState()) {
                if (current == state) {
                    return true;
                }
            }
            return false;
        }

        private void setPaintColor(int color) {
            paint.setColor(color);
            paint.setAlpha(Color.alpha(color) * alpha / 255);
        }

        @Override
        public boolean isStateful() {
            return key;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static void positionDarkFace(RectF face, float density, boolean pressed) {
        float depth = Math.min(2.5f * density, face.height() / 4f);
        face.bottom -= pressed ? depth / 4f : depth;
        if (pressed) {
            face.top += depth * 0.75f;
        }
    }

    private static final class Api31 {
        static RenderNode frostedBackdrop(Rect bounds, float density) {
            RenderNode node = new RenderNode("PixelBoard glass backdrop");
            node.setPosition(bounds.left, bounds.top, bounds.right, bounds.bottom);
            Canvas surface = node.beginRecording(bounds.width(), bounds.height());
            Rect local = new Rect(0, 0, bounds.width(), bounds.height());
            StyleDrawable.drawLight(surface, local, 0.22f, 0.24f, 0x5070c8ff);
            StyleDrawable.drawLight(surface, local, 0.79f, 0.78f, 0x487f84ed);
            node.endRecording();
            float radius = Math.max(1f, 11f * density);
            node.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
            return node;
        }
    }
}
