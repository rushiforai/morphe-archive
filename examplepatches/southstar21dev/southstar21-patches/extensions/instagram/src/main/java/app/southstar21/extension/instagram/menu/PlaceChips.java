package app.southstar21.extension.instagram.menu;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Where an option acts, as chips in its "?" sheet: a tick and green where it does, a cross and grey
 * where it leaves things alone. The chips wrap onto as many centered lines as they need.
 */
final class PlaceChips extends ViewGroup {
    private static final float GAP_DP = 8;

    private final float density;

    PlaceChips(Context context, Fluid.Palette p, String[] places) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        for (String place : places) {
            boolean not = place.startsWith("!");
            String name = not ? place.substring(1) : place;
            int ink = not ? p.sub : (p.dark ? 0xFF7AD9A0 : 0xFF1F7A45);
            int fill = not ? ColorMath.mix(p.card, p.sub, p.dark ? 0.22f : 0.12f)
                    : (p.dark ? 0xFF143323 : 0xFFE3F4EA);
            TextView chip = Fluid.text(context, name, 13, ink, Fluid.BOLD);
            chip.setSingleLine(true);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setCompoundDrawablesRelativeWithIntrinsicBounds(PatchIcons.line(not ? "close" : "tick", ink, density, 14, 2.4f),
                    null, null, null);
            chip.setCompoundDrawablePadding(dp(5));
            chip.setPadding(dp(11), 0, dp(12), 0);
            chip.setBackground(Fluid.pill(fill));
            chip.setContentDescription(not ? Tr.f("Not %s", Tr.t(name)) : Tr.t(name));
            addView(chip, new LayoutParams(LayoutParams.WRAP_CONTENT, dp(30)));
        }
    }

    private int dp(float v) {
        return Dims.dp(density, v);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int max = MeasureSpec.getSize(widthSpec);
        int gap = dp(GAP_DP);
        int x = 0, lines = 1;
        for (int i = 0; i < getChildCount(); i++) {
            View chip = getChildAt(i);
            chip.measure(MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(dp(30), MeasureSpec.EXACTLY));
            int cw = chip.getMeasuredWidth();
            if (x > 0 && x + gap + cw > max) {
                lines++;
                x = cw;
            } else {
                x += (x > 0 ? gap : 0) + cw;
            }
        }
        int height = getChildCount() == 0 ? 0 : lines * dp(30) + (lines - 1) * gap;
        setMeasuredDimension(max, height);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int max = r - l;
        int gap = dp(GAP_DP);
        int i = 0, y = 0;
        while (i < getChildCount()) {
            // One line: as many chips as fit, centered.
            int end = i, lineW = 0;
            while (end < getChildCount()) {
                int cw = getChildAt(end).getMeasuredWidth();
                int next = lineW + (end > i ? gap : 0) + cw;
                if (end > i && next > max) break;
                lineW = next;
                end++;
            }
            int x = (max - lineW) / 2;
            for (int j = i; j < end; j++) {
                View chip = getChildAt(j);
                int cw = chip.getMeasuredWidth();
                chip.layout(x, y, x + cw, y + chip.getMeasuredHeight());
                x += cw + gap;
            }
            y += dp(30) + gap;
            i = end;
        }
    }
}
