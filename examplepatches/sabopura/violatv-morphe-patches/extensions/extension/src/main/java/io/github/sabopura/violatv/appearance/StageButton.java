package io.github.sabopura.violatv.appearance;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;

import io.github.sabopura.violatv.playback.Tools;

/**
 * One of Clear Stage's buttons, drawn in code: a face with the message box's corners inset in a touch area
 * of 48dp or more, a line icon, and, for the larger kinds, its name (and in the sheet what it is set to, in up to two
 * lines, and whether it is pinned: on one line "1080p60 (source)" was cut to "1080p60 (s…", Q8-9). A press shrinks the face to 0.97 in 120 ms and answers with a short tick; nothing else moves.
 */
final class StageButton extends View {
    /** An icon alone, in the message bar. */
    static final int THUMB = 0;
    /** An icon over its name, in the row above the bar. */
    static final int TILE = 1;
    /** An icon, its name and its state, in the sheet. */
    static final int CARD = 2;

    static final int INSET_DP = 2;
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0, 0, 1);

    private final int kind;
    private final float density;
    private final StageColors colors;
    private final StageIcon icon;
    private final StageIcon pin;
    private final Paint face = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint name = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint state = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private String tool = "";
    private String title = "";
    private String detail;
    /** Null: no pin shows; true or false: the sheet is editing pins and this tool is or isn't pinned. */
    private Boolean pinned;
    private float press;
    private ValueAnimator pressing;

    StageButton(Context context, int kind, StageColors colors) {
        super(context);
        this.kind = kind;
        this.colors = colors;
        density = context.getResources().getDisplayMetrics().density;
        icon = new StageIcon(StageIcon.MORE, colors.text);
        icon.setCallback(this);
        pin = new StageIcon(StageIcon.PIN, colors.text2);
        pin.setCallback(this);
        face.setColor(colors.face);
        name.setColor(colors.text);
        name.setTypeface(CustomFonts.displayFace(colors.semibold));
        name.setTextAlign(Paint.Align.CENTER);
        // The words grow with Android's font size as Twitch's own labels do, up to 1.2 times so they stay inside the
        // face. A name too long for the face at that size is drawn smaller, down to its size at
        // 100% ("再読み込み" was cut to "再読み…" at 130%, Q8-9), and only then cut with an ellipsis; TalkBack reads it whole.
        float type = Math.max(density, Math.min(1.2f * density, context.getResources().getDisplayMetrics().scaledDensity));
        name.setTextSize((kind == CARD ? 14 : 11.5f) * type);
        state.setColor(colors.text2);
        state.setTypeface(CustomFonts.displayFace(colors.regular));
        state.setTextAlign(Paint.Align.CENTER);
        state.setTextSize(12.5f * type);
        setClickable(true);
        setFocusable(true);
    }

    /** Shows [tool] as [title], set to [detail], [active] (drawn heavier); true when anything shown changed. */
    boolean show(String tool, String title, String detail, boolean active, Boolean pinned) {
        boolean changed = icon.set(tool, active) | !tool.equals(this.tool) | !title.equals(this.title)
                | !TextUtils.equals(detail, this.detail) | !java.util.Objects.equals(pinned, this.pinned);
        if (kind == CARD) setSelected(active);
        this.tool = tool;
        this.title = title;
        this.detail = detail;
        this.pinned = pinned;
        if (pinned != null) pin.set(pinned ? StageIcon.PINNED : StageIcon.PIN, false);
        pin.setColor(pinned != null && pinned ? colors.accent : colors.text2);
        if (changed) {
            String said = detail == null || kind == THUMB && !active ? title : title + ", " + detail;
            if (pinned != null) said += pinned ? ", " + colors.text("pinned", "ピン留め中") : ", " + colors.text("tap to pin", "押すとピン留め");
            setContentDescription(said);
            invalidate();
        }
        return changed;
    }

    void refreshDetail(String value) {
        show(tool, title, value, false, pinned);
    }

    String tool() {
        return tool;
    }

    /** Read out as a button, as Twitch's own buttons beside it are. */
    @Override
    public CharSequence getAccessibilityClassName() {
        return android.widget.Button.class.getName();
    }

    @Override
    protected boolean verifyDrawable(android.graphics.drawable.Drawable who) {
        return who == icon || who == pin || super.verifyDrawable(who);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) pressTo(1);
        else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) pressTo(0);
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        return super.performClick();
    }

    /** Eases the press to [to] (1 pressed) in 120 ms, or at once while Android's animations are off. */
    private void pressTo(float to) {
        if (pressing != null) pressing.cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            press = to;
            invalidate();
            return;
        }
        pressing = ValueAnimator.ofFloat(press, to);
        pressing.setDuration(120);
        pressing.setInterpolator(EASE);
        pressing.addUpdateListener(this::pressed);
        pressing.start();
    }

    void pressed(ValueAnimator animation) {
        press = (float) animation.getAnimatedValue();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (pressing != null) pressing.cancel();
        press = 0;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float inset = INSET_DP * density;
        float width = getWidth(), height = getHeight();
        canvas.save();
        float scale = 1 - 0.03f * press;
        canvas.scale(scale, scale, width / 2, height / 2);
        box.set(inset, inset, width - inset, height - inset);
        int base = StreamTint.face(colors.face);
        boolean thumb = kind == THUMB && Nocturne.on();
        float radius = thumb ? height / 2 : colors.corner;
        if (kind == CARD) {
            base = isSelected() ? StageColors.mix(colors.sheet, colors.accent, .20f)
                    : Nocturne.on() ? base : StageColors.mix(base, colors.text, .055f);
            radius = 16 * density;
        }
        face.setColor(StageColors.mix(base, colors.text, 0.08f * press));
        canvas.drawRoundRect(box, radius, radius, face);
        if (thumb || (kind == CARD && Nocturne.on())) {
            face.setStyle(Paint.Style.STROKE);
            face.setStrokeWidth(density);
            face.setColor(StageColors.mix(base, colors.text, .16f));
            canvas.drawRoundRect(box, radius, radius, face);
            face.setStyle(Paint.Style.FILL);
        }
        float size = (thumb ? 21 : 24) * density;
        if (kind == THUMB) {
            place(width / 2, height / 2, size);
        } else if (kind == TILE) {
            float top = box.top + (box.height() - size - 4 * density - name.getTextSize()) / 2;
            place(width / 2, top + size / 2, size);
            drawName(canvas, title, name, top + size + 4 * density - name.ascent());
        } else {
            float stateSize = state.getTextSize();
            String[] details = detail == null ? new String[0] : fitDetail(detail, state, room(), 12.5f * density);
            float lines = name.getTextSize() * 1.3f + details.length * state.getTextSize() * 1.35f;
            float gap = 8 * density;
            if (name.getTypeface() != colors.semibold) {
                // User fonts can have taller ascenders than Twitch's. Centre the complete
                // block using its actual baselines, including two-line quality labels.
                lines = name.descent() - name.ascent();
                if (details.length > 0) lines += 2 * density + state.descent() - state.ascent()
                        + (details.length - 1) * state.getTextSize() * 1.35f;
                gap = Math.max(2 * density, Math.min(gap, box.height() - size - lines - 9 * density));
            }
            float top = box.top + (box.height() - size - gap - lines) / 2;
            place(width / 2, top + size / 2, size);
            float baseline = top + size + gap - name.ascent();
            String label = Tools.RELOAD.equals(tool) && name.measureText(title) > room()
                    ? colors.text("Reload", "再読込") : title;
            drawName(canvas, label, name, baseline);
            float line = baseline + name.descent() + 2 * density - state.ascent();
            for (String part : details) {
                drawName(canvas, part, state, line);
                line += state.getTextSize() * 1.35f;
            }
            state.setTextSize(stateSize);
            if (pinned != null) {
                float small = 16 * density;
                pin.setBounds((int) (box.right - small - 8 * density), (int) (box.top + 8 * density),
                        (int) (box.right - 8 * density), (int) (box.top + 8 * density + small));
                pin.draw(canvas);
            }
        }
        icon.draw(canvas);
        canvas.restore();
    }

    private void place(float x, float y, float size) {
        icon.setBounds(Math.round(x - size / 2), Math.round(y - size / 2), Math.round(x + size / 2), Math.round(y + size / 2));
    }

    private void drawName(Canvas canvas, String text, TextPaint paint, float baseline) {
        float size = paint.getTextSize();
        float smallest = (paint == name ? (kind == CARD ? 14 : 11.5f) : 12.5f) * density;
        float wide = paint.measureText(text);
        if (wide > room() && size > smallest) paint.setTextSize(Math.max(smallest, size * room() / wide));
        // Leave room for rounding after the name is scaled to fit, before dropping letters.
        float limit = room() + (kind == CARD && paint == name ? 4 * density : 0);
        canvas.drawText(TextUtils.ellipsize(text, paint, limit, TextUtils.TruncateAt.END).toString(), getWidth() / 2f, baseline, paint);
        paint.setTextSize(size);
    }

    /** The width words have inside the face. */
    private float room() {
        return getWidth() - 2 * (INSET_DP + 6) * density;
    }

    /**
     * [detail] in one or two lines of [room] pixels at one size: [paint]'s, made smaller down to [smallest] while a line
     * still runs past the room, so both lines show at the same size (the second line was shrunk alone, Q12-R8). The
     * paint is left at that size for the drawing.
     */
    static String[] fitDetail(String detail, TextPaint paint, float room, float smallest) {
        String[] lines = twoLines(detail, paint, room);
        for (int tries = 0; tries < 3; tries++) {
            float widest = 0;
            for (String line : lines) widest = Math.max(widest, paint.measureText(line));
            float size = paint.getTextSize();
            if (widest <= room || size <= smallest) return lines;
            paint.setTextSize(Math.max(smallest, size * room / widest));
            lines = twoLines(detail, paint, room);
        }
        return lines;
    }

    /**
     * [text] in one line of [room] pixels, or in two: broken at the last space that leaves a first line that fits (where
     * the room ends, for words without spaces). The second line is cut with an ellipsis when it is still too long.
     */
    static String[] twoLines(String text, TextPaint paint, float room) {
        if (paint.measureText(text) <= room) return new String[] {text};
        int fits = paint.breakText(text, true, room, null);
        if (fits <= 0 || fits >= text.length()) return new String[] {text};
        int space = text.lastIndexOf(' ', fits);
        int end = space > 0 ? space : fits;
        return new String[] {text.substring(0, end), text.substring(space > 0 ? space + 1 : end)};
    }
}
