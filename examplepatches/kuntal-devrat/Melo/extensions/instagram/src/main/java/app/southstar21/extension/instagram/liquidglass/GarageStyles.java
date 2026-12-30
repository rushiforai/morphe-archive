package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.GlassGarage.round;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.liquidglass.GlassGarage.Scrub;
import app.southstar21.extension.instagram.liquidglass.GlassGarage.ScrubHost;

/** The garage's starter builds: a row of tiles, each a build's bar on a small still stage, slid across to preview. */
final class GarageStyles {
    private final GlassGarage garage;

    GarageStyles(GlassGarage garage) {
        this.garage = garage;
    }

    PresetTiles presetStrip;

    /** The starter builds, as a row of tiles. */
    View presets() {
        presetStrip = new PresetTiles();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(16), 0, dp(16), 0);
        presetStrip.setLayoutParams(lp);
        return presetStrip;
    }

    static void tick(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /** A build's name: the starter build it matches, or "My build". */
    private static String buildLabel(Map<String, Integer> values) {
        String preset = NavbarStyle.presetMatching(values);
        return preset != null ? preset : "My build";
    }

    private static Map<String, Integer> presetValues(String name) {
        Map<String, Integer> values = NavbarStyle.defaultValues();
        Map<String, Integer> preset = NavbarStyle.PRESETS.get(name);
        if (preset != null) values.putAll(preset);
        return values;
    }

    /** How far the ring around the loaded starter build sits outside its tile, in dp. */
    private static final float RING_OUT = 4.5f;

    /**
     * The starter builds as tiles: each its bar on a small still stage over a poster, its name
     * under it. Tap one to load it; slide a finger across them and the stage shows each build
     * under it, keeping the one you let go on.
     */
    final class PresetTiles extends FrameLayout {
        private final List<String> names = new ArrayList<>(NavbarStyle.PRESETS.keySet());
        private final List<View> tiles = new ArrayList<>();
        private final List<TextView> labels = new ArrayList<>();
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int hover = -1;
        private Map<String, Integer> atDown;
        private String wasName;
        /** The starter build the draft is, as last drawn; "" for none. */
        private String shown;

        PresetTiles() {
            super(garage.activity);
            setWillNotDraw(false);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(2.5f * garage.density);
            ring.setColor(garage.accent);
            for (int i = 0; i < names.size(); i++) {
                // A plain tile until the garage has opened: see build().
                View tile = new View(garage.activity);
                tile.setBackground(round(SystemColors.PREVIEW_DARK, dp(18)));
                tiles.add(tile);
                addView(tile);
                TextView label = Fluid.text(garage.activity, names.get(i), 12, garage.subColor, Fluid.MEDIUM);
                label.setGravity(Gravity.CENTER);
                label.setSingleLine(true);
                labels.add(label);
                addView(label);
            }
            setContentDescription("Starter builds");
        }

        private boolean built;

        /**
         * Puts each build's still on its tile. Once the garage has opened, so the stills don't
         * draw their glass during its opening; they're built one a frame, then kept as pictures.
         */
        void build() {
            if (built) return;
            built = true;
            for (int i = 0; i < names.size(); i++) {
                Builds.Stage still = Builds.stage(garage.activity, BuildCode.encode(presetValues(names.get(i))), 220,
                        dp(18), false);
                if (still == null) continue;
                still.poster(i);
                View old = tiles.get(i);
                removeView(old);
                tiles.set(i, still.view);
                addView(still.view);
            }
            requestLayout();
        }

        /** Room on each side for the ring around the first and last tiles. */
        private int edge() {
            return Math.round(RING_OUT * garage.density + ring.getStrokeWidth());
        }

        private int tileSize(int width) {
            int n = names.size();
            return Math.max(dp(36), Math.min(dp(72), (width - 2 * edge() - (n - 1) * dp(10)) / n));
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int w = MeasureSpec.getSize(widthSpec);
            int size = tileSize(w);
            int cell = w / Math.max(1, names.size());
            for (int i = 0; i < names.size(); i++) {
                tiles.get(i).measure(MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY));
                labels.get(i).measure(MeasureSpec.makeMeasureSpec(cell, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            }
            int labelH = labels.isEmpty() ? 0 : labels.get(0).getMeasuredHeight();
            setMeasuredDimension(w, dp(6) + size + dp(8) + labelH + dp(6));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int w = r - l, n = names.size();
            int size = tileSize(w);
            int edge = edge();
            int gap = n > 1 ? (w - 2 * edge - n * size) / (n - 1) : 0;
            int cell = w / Math.max(1, n);
            // The first build is at the start: on the right when laid out right to left.
            boolean rtl = Dims.isRtl(this);
            for (int i = 0; i < n; i++) {
                int x = edge + i * (size + gap), top = dp(6);
                if (rtl) x = w - x - size;
                tiles.get(i).layout(x, top, x + size, top + size);
                tiles.get(i).setPivotX(size / 2f);
                tiles.get(i).setPivotY(size / 2f);
                int cx = x + size / 2, lt = top + size + dp(8);
                int lx = Math.max(0, Math.min(w - cell, cx - cell / 2));
                labels.get(i).layout(lx, lt, lx + cell, lt + labels.get(i).getMeasuredHeight());
            }
        }

        /** Rings the starter build the draft is, and names it in the accent. */
        void update() {
            String current = NavbarStyle.presetMatching(garage.draft);
            String now = current != null ? current : "";
            if (now.equals(shown)) return;
            shown = now;
            for (int i = 0; i < names.size(); i++) {
                boolean on = names.get(i).equals(current);
                labels.get(i).setTextColor(on ? garage.accentInk : garage.subColor);
                labels.get(i).setTypeface(on ? Fluid.BOLD : Fluid.MEDIUM);
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int i = names.indexOf(shown);
            if (i < 0) return;
            View tile = tiles.get(i);
            float out = RING_OUT * garage.density;
            rect.set(tile.getLeft() - out, tile.getTop() - out, tile.getRight() + out, tile.getBottom() + out);
            float r = dp(18) + out;
            canvas.drawRoundRect(rect, r, r, ring);
        }

        // To TalkBack: the build loaded, and an action to load each of them.
        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            if (Build.VERSION.SDK_INT >= 30) info.setStateDescription(buildLabel(garage.draft));
            for (int i = 0; i < names.size(); i++) {
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(ACTION_BASE + i, "Load " + names.get(i)));
            }
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            int i = action - ACTION_BASE;
            if (i < 0 || i >= names.size()) return super.performAccessibilityAction(action, arguments);
            garage.setAll(presetValues(names.get(i)));
            return true;
        }

        /** Ids for the load-a-build actions; any not used by Android's own. */
        private static final int ACTION_BASE = 0x7f5a1000;

        private int indexAt(float x) {
            int n = names.size();
            if (Dims.isRtl(this)) x = getWidth() - x;
            return Math.max(0, Math.min(n - 1, (int) (x / Math.max(1f, getWidth() / (float) n))));
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            return scrub.onTouch(e);
        }

        final Scrub scrub = garage.new Scrub(this, new ScrubHost() {
            @Override
            public void scrubStart(float x, float y) {
                garage.handler.removeCallbacks(garage.unfocus);
                garage.playButtons.stopSweep();
                atDown = new HashMap<>(garage.draft);
                wasName = buildLabel(atDown);
                garage.yourBarNew.syncWipe();
                hoverAt(x);
            }

            @Override
            public void scrubMove(float x, float y) {
                hoverAt(x);
            }

            @Override
            public void scrubEnd(boolean keep) {
                // The build under the finger is already on the stage: letting go keeps it.
                setHover(-1);
                garage.hideChip();
                if (keep) {
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    // It replaced the whole draft: a few seconds to get the draft back, as a loaded build has.
                    Map<String, Integer> before = atDown;
                    if (before != null && !before.equals(garage.draft)) {
                        garage.playButtons.showToast("“" + buildLabel(garage.draft) + "” is in the garage", () -> garage.setAll(before));
                    }
                } else if (atDown != null) {
                    garage.setAll(atDown);
                }
                garage.releaseFocus();
            }
        });

        /** The tile under the finger dips a little; the one it left eases back. */
        private void setHover(int i) {
            if (i == hover) return;
            if (hover >= 0) {
                tiles.get(hover).animate().scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
            }
            hover = i;
            if (i >= 0) tiles.get(i).animate().scaleX(0.92f).scaleY(0.92f).setDuration(Motion.FAST).setInterpolator(Motion.EASE).start();
        }

        /** Puts the build under the finger on the stage, with its name above the finger. */
        private void hoverAt(float x) {
            int i = indexAt(x);
            String name = names.get(i);
            if (i != hover) {
                if (hover != -1) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                setHover(i);
                garage.setAll(presetValues(name));
            }
            View tile = tiles.get(i);
            garage.showChip(this, (tile.getLeft() + tile.getRight()) / 2f, name, name.equals(wasName) ? "now" : "was " + wasName);
        }
    }

    private int dp(float value) {
        return garage.dp(value);
    }
}
