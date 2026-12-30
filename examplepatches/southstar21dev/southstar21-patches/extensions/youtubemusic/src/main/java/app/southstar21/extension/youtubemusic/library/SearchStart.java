package app.southstar21.extension.youtubemusic.library;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Library tweaks: search opens empty, without your past searches and YouTube Music's suggestions
 * under the search field. What it suggests while you type still shows.
 */
final class SearchStart {
    private static int listId, fieldId;
    /** The suggestions this hid. */
    private static WeakReference<View> hidden = new WeakReference<>(null);

    private SearchStart() {
    }

    /** On each layout, before the frame is drawn. */
    static void onLayout(Activity activity) {
        boolean on = Settings.hideSearchStart();
        View before = hidden.get();
        if (!on && before == null) return;
        if (listId == 0) {
            listId = Res.id(activity, "suggestions_container");
            fieldId = Res.id(activity, "search_edit_text");
            if (listId == 0 || fieldId == 0) return;
        }
        View decor = activity.getWindow().getDecorView();
        View list = before != null && before.isAttachedToWindow() ? before : decor.findViewById(listId);
        if (list == null) return;
        // The field in the same page: a playlist's own search has one too.
        View page = list.getParent() instanceof View ? (View) list.getParent() : decor;
        View field = page.findViewById(fieldId);
        boolean empty = on && field instanceof TextView && ((TextView) field).length() == 0;
        if (empty) {
            if (list.getVisibility() == View.VISIBLE) {
                list.setVisibility(View.INVISIBLE);
                hidden = new WeakReference<>(list);
            }
        } else if (before != null) {
            before.setVisibility(View.VISIBLE);
            hidden.clear();
        }
    }
}
