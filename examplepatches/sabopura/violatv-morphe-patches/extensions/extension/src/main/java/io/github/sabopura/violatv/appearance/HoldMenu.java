package io.github.sabopura.violatv.appearance;

import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

import io.github.sabopura.violatv.playback.Tools;

/** Temporary, non-interactive overlay. Only the theatre's existing gesture hook owns the pointer. */
public final class HoldMenu extends FrameLayout {
    private final View player;
    private final Object presenter;
    private final float x, y, unit, radius;
    private final List<String> tools;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextView caption;
    private final RateDial dial;
    private int selection = -1;
    private boolean tuning;
    private float origin;
    private static final int DWELL_MS = 300;
    private final Runnable activate = this::startTuning;
    private boolean waiting;
    private float aimX, aimY;
    private int initial;

    public static boolean hasTools() {
        return !LauncherOrder.load().visible().isEmpty();
    }

    public static HoldMenu open(View player, Object presenter, float x, float y) {
        List<String> tools = LauncherOrder.load().visible();
        if (tools.isEmpty()) return null;
        return show((ViewGroup) player, presenter, x, y, tools);
    }

    static HoldMenu show(ViewGroup player, Object presenter, float x, float y, List<String> tools) {
        HoldMenu menu = new HoldMenu(player, presenter, x, y, tools);
        player.getOverlay().add(menu);
        menu.measure(MeasureSpec.makeMeasureSpec(player.getWidth(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(player.getHeight(), MeasureSpec.EXACTLY));
        menu.layout(0, 0, player.getWidth(), player.getHeight());
        player.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        return menu;
    }

    private HoldMenu(View player, Object presenter, float x, float y, List<String> tools) {
        super(player.getContext());
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        this.player = player;
        this.presenter = presenter;
        this.x = x;
        this.y = y;
        this.tools = tools;
        unit = getResources().getDisplayMetrics().density;
        radius = Math.min(104 * unit, Math.min(Math.min(x, player.getWidth() - x) - 27 * unit, y - 60 * unit));
        setBackgroundColor(0x5906080E);
        line.setPathEffect(new DashPathEffect(new float[]{3 * unit, 4 * unit}, 0));
        for (int i = 0; i < tools.size(); i++) {
            String tool = tools.get(i);
            ImageView button = new ImageView(getContext());
            StageIcon icon = new StageIcon(tool, 0xFFFFFFFF);
            icon.set(tool, Tools.active(tool));
            button.setImageDrawable(icon);
            button.setBackground(PlayerStyle.face(PlayerStyle.FACE, PlayerStyle.RIM, 22 * unit, unit));
            int pad = Math.round(11 * unit);
            button.setPadding(pad, pad, pad, pad);
            button.setElevation(5 * unit);
            double angle = (i - (tools.size() - 1) / 2f) * step();
            int size = Math.round(44 * unit);
            LayoutParams p = new LayoutParams(size, size, Gravity.START | Gravity.TOP);
            p.leftMargin = Math.round(x + (float) Math.sin(angle) * radius - size / 2f);
            p.topMargin = Math.round(y - (float) Math.cos(angle) * radius - size / 2f);
            addView(button, p);
        }
        caption = new TextView(getContext());
        caption.setTextColor(0xFFFFFFFF);
        caption.setTextSize(13);
        caption.setGravity(Gravity.CENTER);
        caption.setBackground(PlayerStyle.face(0xEA101218, PlayerStyle.RIM, 16 * unit, unit));
        caption.setVisibility(INVISIBLE);
        LayoutParams cap = new LayoutParams(Math.round(116 * unit), Math.round(29 * unit), Gravity.TOP | Gravity.START);
        cap.leftMargin = Math.round(x - cap.width / 2f);
        cap.topMargin = Math.round(y - radius - 59 * unit);
        addView(caption, cap);
        dial = new RateDial(getContext(), player, presenter);
        dial.setVisibility(INVISIBLE);
        LayoutParams track = new LayoutParams(Math.round(190 * unit), Math.round(58 * unit), Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        track.topMargin = Math.round(12 * unit);
        addView(dial, track);
    }

    private double step() {
        return Math.toRadians(Math.min(70, 170f / (tools.size() - 1)));
    }

    int pick(float dx, float dy) {
        if (Math.hypot(dx, dy) < radius * .41f || dy > 12 * unit) return -1;
        return Math.max(0, Math.min(tools.size() - 1, (int) Math.round(Math.atan2(dx, -dy) / step() + (tools.size() - 1) / 2f)));
    }

    public void move(float dx, float dy) {
        // A horizontal sweep from an outer slot passes through the centre. Cancel it by pulling down.
        if (tuning && (dy > 12 * unit || (Math.abs(origin) < radius * .65f && Math.hypot(dx, dy) < radius * .20f))) {
            tuning = false;
            dial.setProgress(initial);
            dial.setVisibility(INVISIBLE);
            for (int i = 0; i < tools.size(); i++) getChildAt(i).setVisibility(VISIBLE);
            setBackgroundColor(0x5906080E);
        }
        if (tuning) {
            int rate = Math.max(0, Math.min(dial.getMax(), initial + Math.round(dial.steps(dx - origin))));
            if (rate != dial.getProgress()) {
                dial.setProgress(rate);
                player.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }
            return;
        }
        int next = pick(dx, dy);
        // Merely crossing the speed sector while reading the fan must never capture the gesture.
        boolean aiming = next >= 0 && Tools.SPEED.equals(tools.get(next)) && Math.hypot(dx, dy) > radius * .72f;
        aim(aiming, dx, dy);
        if (next == selection) return;
        selection = next;
        for (int i = 0; i < tools.size(); i++) {
            ImageView button = (ImageView) getChildAt(i);
            boolean selected = i == next;
            float scale = selected ? 1.22f : 1;
            button.animate().scaleX(scale).scaleY(scale).setDuration(140).start();
            ((GradientDrawable) button.getBackground()).setColor(selected ? 0xFFFFFFFF : PlayerStyle.FACE);
            ((StageIcon) button.getDrawable()).setColor(selected ? 0xFF111318 : 0xFFFFFFFF);
        }
        caption.setVisibility(next < 0 ? INVISIBLE : VISIBLE);
        if (next >= 0) {
            String tool = tools.get(next);
            caption.setText(Tools.title(tool));
            player.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
        invalidate();
    }

    void aim(boolean aiming, float dx, float dy) {
        if (waiting && (!aiming || Math.hypot(dx - aimX, dy - aimY) > 9 * unit)) {
            player.removeCallbacks(activate);
            waiting = false;
        }
        if (aiming && !waiting) {
            aimX = dx;
            aimY = dy;
            waiting = player.postDelayed(activate, DWELL_MS);
        }
    }

    void startTuning() {
        if (!waiting) return;
        waiting = false;
        try {
            tuning = true;
            origin = aimX;
            initial = dial.getProgress();
            for (int i = 0; i <= tools.size(); i++) getChildAt(i).setVisibility(INVISIBLE);
            setBackgroundColor(0);
            dial.setVisibility(VISIBLE);
            player.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        } catch (Throwable error) {
            io.github.sabopura.violatv.core.Guard.failed(io.github.sabopura.violatv.core.Features.PLAYBACK_GESTURES, error);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (tuning) return;
        line.setColor(0x55FFFFFF);
        canvas.drawCircle(x, y, 15 * unit, line);
        line.setColor(0xFFFFFFFF);
        canvas.drawCircle(x, y, 5 * unit, line);
        if (selection < 0) return;
        View button = getChildAt(selection);
        line.setStrokeWidth(1.5f * unit);
        canvas.drawLine(x, y, button.getX() + button.getWidth() / 2f, button.getY() + button.getHeight() / 2f, line);
    }

    public void finish(boolean commit) {
        if (waiting) {
            waiting = false;
            player.removeCallbacks(activate);
        }
        ((ViewGroup) player).getOverlay().remove(this);
        if (!commit || selection < 0 || !Tools.samePlayer(player, presenter)) return;
        String tool = tools.get(selection);
        if (tuning) {
            Tools.adjustSpeed(player, presenter, dial.getProgress());
            showRate((ViewGroup) player, Tools.state(tool));
        } else Tools.tap(tool, player);
    }

    static void showRate(ViewGroup player, String speed) {
        TextView note = new TextView(player.getContext());
        float d = player.getResources().getDisplayMetrics().density;
        note.setText(speed.replace('x', '×') + "  ▸▸");
        note.setTextColor(PlayerStyle.AMBER);
        note.setTextSize(15);
        note.setGravity(Gravity.CENTER);
        note.setBackground(PlayerStyle.face(0xEB101218, PlayerStyle.RIM, 16 * d, d));
        int left = player.getWidth() / 2 - Math.round(42 * d);
        note.measure(MeasureSpec.makeMeasureSpec(Math.round(84 * d), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.round(32 * d), MeasureSpec.EXACTLY));
        note.layout(left, Math.round(12 * d), left + Math.round(84 * d), Math.round(44 * d));
        player.getOverlay().add(note);
        player.postDelayed(() -> player.getOverlay().remove(note), 900);
    }
}
