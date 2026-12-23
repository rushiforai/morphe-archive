package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Material 3 Expressive's emphasized type: headings a weight heavier. A settings page's title
 * and its categories' headings, a sheet's title, and a feed's large header are drawn medium, in
 * whatever font the app is drawn in, through Sync's own typeface for medium.
 */
final class Type {
    private Type() {}

    private static final String[] HEADINGS = {"title_textview", "section_header_view_textview"};
    private static final String[] HOLDING_HEADINGS = {"title_wrapper", "toolbar_large_header_view"};

    /** Each heading's own typeface, given back where the style is off. */
    private static final Map<TextView, Typeface> had = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return had.isEmpty();
    }

    static void dress(View root, boolean on) {
        Typeface medium = null;
        if (on) {
            try {
                medium = t7.r0.d(2);
            } catch (Throwable ex) {
                medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
            }
        }
        for (String name : HEADINGS) {
            for (View view : ExpressiveLook.all(root, name)) {
                if (view instanceof TextView) weigh((TextView) view, medium);
            }
        }
        for (String name : HOLDING_HEADINGS) {
            for (View holder : ExpressiveLook.all(root, name)) {
                TextView largest = largest(holder, 5, null);
                if (largest != null) weigh(largest, medium);
            }
        }
    }

    private static TextView largest(View view, int depth, TextView best) {
        if (view instanceof TextView && view.getVisibility() == View.VISIBLE) {
            TextView words = (TextView) view;
            if (best == null || words.getTextSize() > best.getTextSize()) return words;
            return best;
        }
        if (view instanceof ViewGroup && depth > 0) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                best = largest(group.getChildAt(at), depth - 1, best);
            }
        }
        return best;
    }

    private static void weigh(TextView words, Typeface medium) {
        if (medium == null) {
            if (had.containsKey(words)) words.setTypeface(had.remove(words));
            return;
        }
        if (words.getTypeface() == medium) return;
        if (!had.containsKey(words)) had.put(words, words.getTypeface());
        words.setTypeface(medium);
    }
}
