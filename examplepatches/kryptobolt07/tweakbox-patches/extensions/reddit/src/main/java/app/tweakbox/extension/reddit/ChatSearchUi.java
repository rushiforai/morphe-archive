package app.tweakbox.extension.reddit;

import android.content.Context;
import android.util.TypedValue;
import android.widget.TextView;

/** Looks up Reddit's own resources by name so the extension never references obfuscated R fields. */
final class ChatSearchUi {
    static final String PREFIX = "tweakbox_reddit_chat_search_";

    private ChatSearchUi() {}

    static TextView text(Context context, String appearance) {
        TextView view = new TextView(context);
        view.setTextAppearance(resource(context, "style", "TextAppearance.RedditBase." + appearance));
        return view;
    }

    static int dp(Context context, int value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    static int string(Context context, String suffix) {
        return resource(context, "string", PREFIX + suffix);
    }

    static int icon(Context context, String name) {
        return resource(context, "drawable", name);
    }

    static int resource(Context context, String type, String name) {
        int id = context.getResources().getIdentifier(name, type, context.getPackageName());
        if (id == 0) throw new IllegalStateException("Missing Reddit " + type + " resource " + name);
        return id;
    }

    static int attribute(Context context, int id) {
        TypedValue value = new TypedValue();
        return context.getTheme().resolveAttribute(id, value, true) ? value.resourceId : 0;
    }

    static int color(Context context, String name) {
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(resource(context, "attr", name), value, true)) {
            throw new IllegalStateException("Missing Reddit theme attribute " + name);
        }
        return value.resourceId == 0 ? value.data : context.getColor(value.resourceId);
    }

    /** Reddit's native orange-red brand accent (#FF4500 across light, dark, and AMOLED themes). */
    static int accent(Context context) {
        return color(context, "rdt_ds_color_upvote");
    }

    static String plural(Context activity, String key, int value) {
        return activity.getResources().getQuantityString(
                resource(activity, "plurals", ChatSearchUi.PREFIX + key), value, value);
    }
}
