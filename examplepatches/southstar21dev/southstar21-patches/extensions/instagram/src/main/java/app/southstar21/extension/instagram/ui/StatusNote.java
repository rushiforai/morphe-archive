package app.southstar21.extension.instagram.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.community.HealthMessages;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.Tr;

/**
 * My status messages on a patch ({@link HealthMessages}), the way {@link StoppedNote} says a part
 * stopped: a quiet line with a dot in the level's color on the patch's page, and a short one
 * under its row on Home.
 */
public final class StatusNote {
    private StatusNote() {
    }

    /** The level's dot: blue for info, orange for a known issue, indigo while it's fixed, green once it is. */
    public static int color(HealthMessages.Level level, boolean dark) {
        switch (level) {
            case KNOWN_ISSUE:
                return StoppedNote.color(dark);
            case FIXING:
                return SystemColors.INDIGO;
            case FIXED:
                return dark ? SystemColors.GREEN : SystemColors.GREEN_LIGHT;
            default:
                return SystemColors.BLUE;
        }
    }

    private static View dot(Context context, HealthMessages.Level level, boolean dark) {
        View dot = new View(context);
        dot.setBackground(Fluid.pill(color(level, dark)));
        dot.setContentDescription(Tr.t(level.title));
        return dot;
    }

    /**
     * The lines under a patch's own switch, one per message: a dot, "Known issue: Reels glass." and
     * the message. Null when there's none for {@code patch}. Never throws.
     *
     * @param sideDp the lines' inset on each side, to line up with the notes around them
     */
    public static View lines(Activity activity, Fluid.Palette p, String patch, int sideDp) {
        try {
            List<HealthMessages.Message> messages = HealthMessages.of(patch);
            if (messages.isEmpty()) return null;
            float density = activity.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            for (HealthMessages.Message m : messages) {
                LinearLayout line = new LinearLayout(activity);
                line.setGravity(Gravity.TOP);
                line.setPadding(Dims.dp(density, sideDp), Dims.dp(density, 10), Dims.dp(density, sideDp),
                        Dims.dp(density, 2));
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(Dims.dp(density, 7), Dims.dp(density, 7));
                dotLp.setMarginEnd(Dims.dp(density, 8));
                // In line with the first line of words.
                dotLp.topMargin = Dims.dp(density, 6);
                line.addView(dot(activity, m.level, p.dark), dotLp);
                TextView words = Fluid.text(activity, m.headline() + ". " + m.text, 13, p.sub, Typeface.DEFAULT);
                words.setLineSpacing(0, 1.2f);
                line.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                box.addView(line);
            }
            return box;
        } catch (Throwable t) {
            android.util.Log.e(InstagramHooks.TAG, "Status note failed", t);
            return null;
        }
    }

    /**
     * The short line under a patch's row on Home: a dot and "Known issue: Reels glass", "and 1 more"
     * when there are more. Null when there's none for {@code patch}. Never throws.
     */
    public static View homeLine(Context context, Fluid.Palette p, String patch) {
        try {
            List<HealthMessages.Message> messages = HealthMessages.of(patch);
            if (messages.isEmpty()) return null;
            float density = context.getResources().getDisplayMetrics().density;
            HealthMessages.Message first = messages.get(0);
            LinearLayout line = new LinearLayout(context);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setPadding(0, Dims.dp(density, 3), 0, 0);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(Dims.dp(density, 7), Dims.dp(density, 7));
            dotLp.setMarginEnd(Dims.dp(density, 6));
            line.addView(dot(context, first.level, p.dark), dotLp);
            int more = messages.size() - 1;
            TextView words = Fluid.text(context, more > 0 ? Tr.f("%1$s, and %2$s more", first.headline(), more) : first.headline(), 13,
                    p.sub, Typeface.DEFAULT);
            words.setSingleLine(true);
            words.setEllipsize(TextUtils.TruncateAt.END);
            line.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            return line;
        } catch (Throwable t) {
            android.util.Log.e(InstagramHooks.TAG, "Status note failed", t);
            return null;
        }
    }
}
