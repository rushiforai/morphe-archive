package app.template.extension.settings;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import app.template.extension.watch.RatingsRow;

import java.util.WeakHashMap;

/**
 * Applies independent streaming and external-ratings visibility within the native watch fragment.
 */
public final class HideSections {

    private static final WeakHashMap<View, Boolean> ATTACHED = new WeakHashMap<>();

    private HideSections() {}

    /**
     * Injected at the top of {@code WhereToWatchFragment.onViewCreated}. That method sets its own
     * view {@code GONE} first, then a coroutine updates its visibility asynchronously.
     * Keep the injected external ratings row visible by hiding only the two stock children.
     */
    public static void enforceWhereToWatch(final Fragment fragment) {
        try {
            final View view = fragment.getView();
            if (view == null || Boolean.TRUE.equals(ATTACHED.get(view))) return;
            ATTACHED.put(view, Boolean.TRUE);

            view.getViewTreeObserver().addOnGlobalLayoutListener(() -> refreshWhereToWatch(view));
            refreshWhereToWatch(view);
        } catch (Throwable ignored) {
        }
    }

    static ViewGroup watchContent(View container) {
        if (!(container instanceof ViewGroup)) return null;
        View child = ((ViewGroup) container).getChildAt(0);
        if (!(child instanceof LinearLayout)) return null;
        ViewGroup content = (ViewGroup) child;
        return content.getChildCount() >= 2 ? content : null;
    }

    public static void refreshWhereToWatch(View view) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) view;
        if (root.getChildCount() < 2) return;
        boolean editing = FilmSectionsEditor.active();
        boolean hideWatch = !editing && Prefs.hideWhereToWatch();
        FilmSections.overrideVisibility(root.getChildAt(0), hideWatch ? View.GONE : null);
        FilmSections.overrideVisibility(root.getChildAt(1), hideWatch ? View.GONE : null);

        View ratings = root.findViewWithTag(RatingsRow.TAG);
        if (ratings != null) {
            boolean hideRatings = !editing && !FilmSections.sectionShown("external_ratings");
            FilmSections.overrideVisibility(ratings, hideRatings ? View.GONE : null);
        }
        boolean showRatings = ratings != null && ratings.getVisibility() == View.VISIBLE;
        Integer hostVisibility = null;
        if (showRatings) hostVisibility = View.VISIBLE;
        else if (hideWatch) hostVisibility = View.GONE;
        FilmSections.overrideVisibility(root, hostVisibility);
    }
}
