package app.tweakbox.extension.reddit;

import android.content.Context;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

/**
 * Hooks of the blocked profile patch. Reddit shows "You have blocked …" before a profile the viewer blocked. With
 * the switch on, the profile opens directly. The screen itself offers the switch as a checkbox, which takes effect
 * only once the viewer continues to that profile.
 */
@SuppressWarnings("unused")
public final class BlockedProfiles {
    private static final String TAG = "Tweakbox";

    /** The checkbox on the open screen is ticked. Saved when the viewer continues, dropped on Back. */
    private static volatile boolean ticked;

    private BlockedProfiles() {}

    /**
     * Reddit decides whether the screen shows.
     *
     * @param continued the viewer already tapped Continue to profile
     * @param show      Reddit's answer
     */
    public static boolean showsScreen(boolean continued, boolean show) {
        try {
            if (continued && ticked) {
                ticked = false;
                ExtraFeatures.set(AppContext.get(), ExtraFeatures.OPEN_BLOCKED, true);
            }
            return show && !ExtraFeatures.read(ExtraFeatures.OPEN_BLOCKED);
        } catch (RuntimeException | LinkageError failure) {
            Log.w(TAG, "Could not read the blocked profile setting", failure);
            return show;
        }
    }

    /** The screen's buttons, with Reddit's checkbox above them. */
    public static Function2<Object, Integer, Object> buttons(Function2<Object, Integer, Object> reddit) {
        return (composer, flags) -> {
            try {
                RedditCompose.renderAndroidView(BlockedProfiles::checkbox, ignored -> RedditCompose.unit(), composer);
            } catch (RuntimeException | LinkageError failure) {
                Log.w(TAG, "Could not draw the blocked profile checkbox", failure);
            }
            return reddit.invoke(composer, flags);
        };
    }

    private static View checkbox(Context context) {
        ticked = false;
        View view = RedditCompose.create(context);
        if (Diagnostics.RECORDING) Diagnostics.delegated(view, "blocked.checkbox");
        String text = context.getString(ChatSearchUi.resource(context, "string",
                "tweakbox_reddit_blocked_always_open"));
        Function1<Context, View> factory = owner -> label(owner, text);
        Function2<Object, Integer, Object> label = (composer, flags) -> {
            RedditCompose.renderAndroidView(factory, ignored -> RedditCompose.unit(), composer);
            return RedditCompose.unit();
        };
        bind(view, label, false);
        return view;
    }

    private static void bind(View view, Function2<Object, Integer, Object> label, boolean checked) {
        Function1<Boolean, Object> change = value -> {
            ticked = value;
            bind(view, label, value);
            return RedditCompose.unit();
        };
        RedditCompose.content(view, (composer, flags) -> {
            RedditCompose.renderCheckbox(checked, change, label, composer);
            return RedditCompose.unit();
        });
    }

    private static View label(Context context, String text) {
        TextView view = ChatSearchUi.text(context, "Body");
        view.setText(text);
        view.setTextColor(ChatSearchUi.color(context, "rdt_ds_color_tone1"));
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        return view;
    }
}
