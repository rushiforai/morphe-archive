package app.southstar21.extension.instagram.preview;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import java.util.HashMap;
import java.util.Map;

import app.southstar21.extension.instagram.menu.Performance;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.HeroView;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The top of a patch's page: one object that stands for the patch, centered on a soft glow of its
 * color, which moves when an option changes. Every movement is a spring (stiffness and damping, as
 * iOS animates), so a change made while another is still moving carries on from where it is.
 * A small black capsule springs open at the top with what changed, then closes.
 * <p>
 * Subclasses draw in dp ({@link #w} by {@link #h}) and keep their moving values in
 * {@link Spring}s; the view draws frames only while something moves, plus a slow breath of the
 * glow while it's on screen.
 */
@SuppressLint("ViewConstructor")
public abstract class Hero extends HeroView implements Changes {
    protected final PatchSettings patch;
    /** The page's background, its words and the grey under them. */
    protected final int page, ink, sub;
    protected final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final RectF rect = new RectF();

    private final Map<String, Drawable> icons = new HashMap<>();

    static {
        lighterMenu(Performance.LIGHTER_MENU::get);
    }

    protected Hero(Context context, PatchSettings patch) {
        super(context, Fluid.Palette.of(context).dark);
        this.patch = patch;
        Fluid.Palette p = Fluid.Palette.of(context);
        page = p.bg;
        ink = p.text;
        sub = p.sub;
        text.setTextAlign(Paint.Align.CENTER);
    }

    // region Changes

    /** An option of the patch changed: the object moves to it, and the capsule says what changed. */
    @Override
    public void changed(Setting setting) {
        if (patch == null) return;
        boolean own = setting == patch.enabled || patch.settings.contains(setting);
        if (!own) return;
        update(setting);
        say(setting == patch.enabled ? Tr.t(patch.title) + "  " + Tr.t(patch.enabled.get() ? "On" : "Off")
                : Tr.t(setting.title) + "  " + Tr.t(valueText(setting)));
    }

    /** Moves the springs to the stored values; {@code setting} is what changed, or null at the start. */
    protected abstract void update(Setting setting);

    /** The word for a switch in the capsule. */
    protected String word(BooleanSetting s, boolean on) {
        return on ? "On" : "Off";
    }

    protected String valueText(Setting s) {
        if (s instanceof BooleanSetting) return word((BooleanSetting) s, ((BooleanSetting) s).get());
        if (s instanceof IntSetting) {
            return Scene.unit((IntSetting) s, ((IntSetting) s).get());
        }
        if (s instanceof TimeSetting) return TimeSetting.format(((TimeSetting) s).get());
        if (s instanceof ChoiceSetting) {
            ChoiceSetting c = (ChoiceSetting) s;
            int i = c.get();
            return c.labels != null && i >= 0 && i < c.labels.length ? c.labels[i] : "";
        }
        return "";
    }

    private final Spring capsule = spring(0f, 260f, 0.72f);
    private String capsuleText = "";
    private final Runnable closeCapsule = () -> capsule.to(0f);

    /** {@code s} is translated already, part by part: glued together it's in no table. */
    private void say(String s) {
        capsuleText = s;
        capsule.to(1f);
        removeCallbacks(closeCapsule);
        postDelayed(closeCapsule, 1900);
        setContentDescription(s);
        announceForAccessibility(s);
    }

    // endregion

    // region Drawing

    /** One of the menu's line icons, {@code size} dp, centered on ({@code cx}, {@code cy}). */
    protected void icon(Canvas c, String kind, float cx, float cy, float size, int color, float stroke, float alpha) {
        String key = kind + "/" + color + "/" + stroke;
        Drawable d = icons.get(key);
        if (d == null) {
            d = PatchIcons.line(kind, color, 1f, 24f, stroke);
            if (d == null) return;
            icons.put(key, d);
        }
        c.save();
        c.translate(cx - size / 2f, cy - size / 2f);
        c.scale(size / 24f, size / 24f);
        d.setBounds(0, 0, 24, 24);
        d.setAlpha(Math.round(255 * Math.max(0f, Math.min(1f, alpha))));
        d.draw(c);
        c.restore();
    }

    /** Words centered on {@code cx}. */
    protected void say(Canvas c, String s, float cx, float y, float sp, int color, boolean bold) {
        text.setTextSize(sp);
        text.setColor(color);
        text.setTypeface(bold ? MEDIUM : Typeface.DEFAULT);
        c.drawText(Tr.t(s), cx, y, text);
    }

    protected static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    protected static int withAlpha(int color, float a) {
        int alpha = Math.round(((color >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, a)));
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    protected static float lerp(float a, float b, float f) {
        return a + (b - a) * f;
    }

    protected static int mix(int a, int b, float f) {
        return app.southstar21.extension.shared.settings.ColorMath.mix(a, b, Math.max(0f, Math.min(1f, f)));
    }

    /** The capsule: a black pill that grows from a dot at the top, with a teal light and what changed. */
    @Override
    protected void paintOver(Canvas c) {
        float f = capsule.x;
        if (f <= 0.01f || capsuleText.isEmpty()) return;
        text.setTextSize(13.5f);
        text.setTypeface(MEDIUM);
        float full = text.measureText(capsuleText) + 46f;
        float cw = lerp(12f, full, f), ch = lerp(12f, 34f, Math.min(1f, f));
        // Low enough that its whole shadow (12 blur, 4 down) stays inside the header.
        float cx = w / 2f, top = 22f;
        rect.set(cx - cw / 2f, top, cx + cw / 2f, top + ch);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(withAlpha(0xFF000000, Math.min(1f, f * 3f)));
        paint.setShadowLayer(12f, 0f, 4f, withAlpha(0x66000000, Math.min(1f, f)));
        c.drawRoundRect(rect, ch / 2f, ch / 2f, paint);
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.6f);
        paint.setColor(withAlpha(0x33FFFFFF, Math.min(1f, f)));
        c.drawRoundRect(rect, ch / 2f, ch / 2f, paint);
        paint.setStyle(Paint.Style.FILL);
        float words = Math.max(0f, Math.min(1f, f * 2f - 1f));
        if (words <= 0f) return;
        c.save();
        c.clipRect(rect);
        paint.setColor(withAlpha(0xFF30D1C4, words));
        c.drawCircle(rect.left + 18f, rect.centerY(), 4f, paint);
        text.setColor(withAlpha(0xFFFFFFFF, words));
        text.setTextAlign(Paint.Align.LEFT);
        c.drawText(capsuleText, rect.left + 30f, rect.centerY() + 4.8f, text);
        text.setTextAlign(Paint.Align.CENTER);
        c.restore();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(closeCapsule);
        super.onDetachedFromWindow();
    }

    // endregion
}
