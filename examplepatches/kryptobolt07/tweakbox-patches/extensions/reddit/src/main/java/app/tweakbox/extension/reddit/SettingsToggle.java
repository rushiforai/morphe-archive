package app.tweakbox.extension.reddit;

import android.content.Context;
import android.view.View;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

/** One of Reddit's own list rows with a switch, bound to a stored setting. */
final class SettingsToggle {
    private static final Map<View, Runnable> BINDERS = new WeakHashMap<>();

    /** What each switch shows, so a refresh redraws only the rows whose setting changed. Main thread only. */
    private static final Map<View, Boolean> SHOWN = new WeakHashMap<>();

    private SettingsToggle() {}

    /**
     * @param label builds the title and description as plain views, so they keep Reddit's text styles
     * @param read  the stored value
     * @param write stores a new value; the row redraws right away
     */
    static View create(Context context, Function<Context, View> label, Predicate<Context> read,
                       BiConsumer<Context, Boolean> write) {
        View view = RedditCompose.create(context);
        if (Diagnostics.RECORDING) Diagnostics.delegated(view, "settings.toggle");
        Function1<Context, View> factory = label::apply;
        Function2<Object, Integer, Object> title = (composer, flags) -> {
            RedditCompose.renderAndroidView(factory, ignored -> RedditCompose.unit(), composer);
            return RedditCompose.unit();
        };
        final Runnable rebind = () -> {
            boolean value = read.test(view.getContext());
            if (value != Boolean.TRUE.equals(SHOWN.get(view))) bind(view, title, read, write, value);
        };
        synchronized (BINDERS) {
            BINDERS.put(view, rebind);
        }
        bind(view, title, read, write, read.test(context));
        try {
            // Reddit draws the label later; read its words now so settings search can find the row.
            SettingsPage.words(view, SettingsPage.searchText(label.apply(context)));
        } catch (RuntimeException ignored) {
            // A label that needs its row to be on screen is found by its page and section instead.
        }
        return view;
    }

    /** Re-reads the bound setting and updates the switch to match. */
    static void refresh(View view) {
        if (view == null) return;
        final Runnable rebind;
        synchronized (BINDERS) {
            rebind = BINDERS.get(view);
        }
        if (rebind != null) rebind.run();
    }

    /** A title over a description, in the text styles of Reddit's settings rows. */
    static View label(Context context, String title, String summary) {
        android.widget.LinearLayout column = new android.widget.LinearLayout(context);
        column.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.widget.TextView top = ChatSearchUi.text(context, "Body");
        top.setText(title);
        top.setTextColor(ChatSearchUi.color(context, "rdt_ds_color_tone1"));
        top.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15);
        top.setTypeface(top.getTypeface(), android.graphics.Typeface.BOLD);
        column.addView(top);
        android.widget.TextView below = ChatSearchUi.text(context, "Body.Small");
        below.setText(summary);
        below.setTextColor(ChatSearchUi.color(context, "rdt_ds_color_tone2"));
        below.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(-1, -2);
        params.topMargin = ChatSearchUi.dp(context, 3);
        column.addView(below, params);
        return column;
    }

    private static void bind(View view, Function2<Object, Integer, Object> title, Predicate<Context> read,
                             BiConsumer<Context, Boolean> write, boolean checked) {
        SHOWN.put(view, checked);
        Function1<Boolean, Object> change = value -> {
            if (view.isAttachedToWindow() && value != read.test(view.getContext())) {
                if (Diagnostics.RECORDING) Diagnostics.event("settings toggle action received");
                write.accept(view.getContext(), value);
                // The store may refuse a change; show what it kept.
                bind(view, title, read, write, read.test(view.getContext()));
            }
            return RedditCompose.unit();
        };
        RedditCompose.content(view, (composer, flags) -> {
            RedditCompose.renderToggle(title, checked, change, composer);
            return RedditCompose.unit();
        });
    }
}
