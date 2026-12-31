package io.github.sabopura.violatv.appearance;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.MotionEvent;
import android.widget.SeekBar;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.playback.Tools;

/** Native discrete slider for touch, keys and TalkBack. Drag previews, release commits to the original player. */
final class RateDial extends SeekBar implements SeekBar.OnSeekBarChangeListener {
    static final int NORMAL = 2; // 1× in Speed.RATES.
    private final float unit;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arrows = new Path();
    private final String[] rates = Tools.speeds();
    private final View player;
    private final Object presenter;
    private static final int STEP_DP = 32;
    private float origin;
    private int start;
    private boolean dragging;
    private boolean canceled;

    RateDial(Context context, View player, Object presenter) {
        super(context);
        this.player = player;
        this.presenter = presenter;
        unit = getResources().getDisplayMetrics().density;
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        setMax(rates.length - 1);
        setKeyProgressIncrement(1);
        setPadding(Math.round(16 * unit), 0, Math.round(16 * unit), 0);
        setBackground(PlayerStyle.face(0xF0101218, PlayerStyle.RIM, 18 * unit, unit));
        paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(17 * unit);
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int x : new int[]{0, 7}) {
            arrows.moveTo(x * unit, -4 * unit);
            arrows.lineTo((x + 5) * unit, 0);
            arrows.lineTo(x * unit, 4 * unit);
            arrows.close();
        }
        setOnSeekBarChangeListener(this);
        sync();
    }

    void sync() {
        if (dragging) return;
        String current = Tools.state(Tools.SPEED);
        for (int i = 0; i < rates.length; i++) {
            if (rates[i].equals(current)) setProgress(i);
        }
    }

    void choose(int index) {
        if (index < 0 || index > getMax()) return;
        Tools.adjustSpeed(player, presenter, index);
        sync();
    }

    float steps(float distance) {
        return distance / (STEP_DP * unit);
    }

    /** The pointer is stationary in the middle of the ruler. Keep Android's key and drag handling,
     * but start at the current rate wherever the finger landed, just as in the hold menu. */
    @Override public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            origin = event.getX();
            start = getProgress();
        }
        canceled = action == MotionEvent.ACTION_CANCEL;
        float position = start + steps(event.getX() - origin);
        int track = getWidth() - getPaddingLeft() - getPaddingRight();
        MotionEvent mapped = MotionEvent.obtain(event);
        try {
            mapped.setLocation(getPaddingLeft() + track * position / getMax(), event.getY());
            return super.onTouchEvent(mapped);
        } finally {
            mapped.recycle();
        }
    }

    @Override public void onStartTrackingTouch(SeekBar bar) {
        dragging = true;
    }

    @Override public void onStopTrackingTouch(SeekBar bar) {
        dragging = false;
        if (canceled) sync();
        else choose(getProgress());
    }

    @Override public void onProgressChanged(SeekBar bar, int progress, boolean user) {
        if (android.os.Build.VERSION.SDK_INT >= 30) setStateDescription(rates[progress]);
        if (!user) return;
        if (dragging) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        else choose(progress);
    }

    @Override protected void onDraw(Canvas canvas) {
        try {
            drawScale(canvas, getProgress(), getWidth(), getHeight());
        } catch (Throwable error) {
            Guard.failed(Features.PLAYBACK_SPEED, error);
        }
    }

    void drawScale(Canvas canvas, int index, int width, int height) {
        String text = rates[index].replace('x', '×');
        int accent = index < NORMAL ? 0xFF9BDCF5 : index == NORMAL ? 0xFFFFFFFF : PlayerStyle.AMBER;
        float center = width / 2f, header = height * .30f, bottom = height - 10 * unit;
        paint.setColor(accent);
        canvas.drawText(text, center - 9 * unit, header - (paint.ascent() + paint.descent()) / 2, paint);
        paint.setColor(0xFFF5F6FA);
        canvas.save();
        canvas.translate(center + paint.measureText(text) / 2 - 3 * unit, header);
        canvas.drawPath(arrows, paint);
        canvas.restore();
        float span = center - 12 * unit;
        paint.setStrokeWidth(1.5f * unit);
        for (int i = -12; i <= 12; i++) {
            if (i == 0 || i < -4 * index || i > 4 * (rates.length - 1 - index)) continue;
            float x = i * STEP_DP * unit / 4;
            if (Math.abs(x) >= span) continue;
            boolean major = i % 4 == 0;
            paint.setAlpha(Math.round((major ? 210 : 98) * Math.min(1, 3 * (1 - Math.abs(x) / span))));
            canvas.drawLine(center + x, bottom, center + x, bottom - (major ? 12 : 6) * unit, paint);
        }
        paint.setColor(accent);
        paint.setStrokeWidth(3 * unit);
        canvas.drawLine(center, bottom, center, bottom - 18 * unit, paint);
    }
}
