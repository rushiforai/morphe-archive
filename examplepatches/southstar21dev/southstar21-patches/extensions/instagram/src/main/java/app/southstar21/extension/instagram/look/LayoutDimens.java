package app.southstar21.extension.instagram.look;

import android.util.TypedValue;

import java.util.ArrayList;
import java.util.List;

/**
 * Works out the sizes Look's Layout puts in the table. The engine calls it next to Shapes.compute.
 */
public final class LayoutDimens {
    private LayoutDimens() {
    }

    /*
     * The story viewer's progress bar height (1.6dp). Its three uses are the bar view, the bar in
     * the compose viewer and the viewer's header height sum, so all of them follow the bar.
     */
    private static final String STORY_BAR = "segmented_progress_bar_default_height";
    private static final float STORY_BAR_FACTOR = 2f;

    /** Every dimen override for {@code values}, from Instagram's own ({@code dimens}). Pure. */
    public static List<Shapes.Override> compute(LookSettings.Values values, ResourceScan dimens) {
        List<Shapes.Override> out = new ArrayList<>();
        if (values == null || dimens == null) return out;
        if (values.thickStoryBar) scale(out, dimens, STORY_BAR, STORY_BAR_FACTOR);
        return out;
    }

    /** Adds an override of {@code name} to {@code factor} times Instagram's dp value, when it is one. */
    private static void scale(List<Shapes.Override> out, ResourceScan dimens, String name, float factor) {
        int i = dimens.indexOf(name);
        if (i < 0) return;
        int now = dimens.day[i];
        if (now == 0 || (now & 0xF) != TypedValue.COMPLEX_UNIT_DIP) return;
        float to = Shapes.complexToFloat(now) * factor;
        out.add(new Shapes.Override(name, dimens.ids[i], Shapes.encode(to, TypedValue.COMPLEX_UNIT_DIP)));
    }
}
