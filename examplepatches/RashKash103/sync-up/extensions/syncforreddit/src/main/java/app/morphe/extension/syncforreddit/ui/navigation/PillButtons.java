package app.morphe.extension.syncforreddit.ui.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.ButtonsEditor;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * The navigation pill's buttons row: which buttons the pill carries, and in what order.
 *
 * <p>Each button keeps the switch setting it always had, so a backup from before the order
 * existed restores the same buttons, and one from after it restores into an older build as the
 * same buttons in the pill's own order.
 */
public final class PillButtons {
    private PillButtons() {}

    /** Wires the row as a settings screen loads, where the screen holds it. */
    public static void settle(pa.d screen) {
        try {
            androidx.preference.Preference row = screen.y(NavigationPill.ORDER);
            if (row == null) return;
            row.D0(summary());
            row.A0(tapped -> {
                Activity activity = activityOf(tapped.k());
                if (activity != null) edit(activity, tapped);
                return true;
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pill: could not settle the buttons' row: " + ex);
        }
    }

    private static String summary() {
        List<String> names = new ArrayList<>();
        for (String button : NavigationPill.order()) {
            if (NavigationPill.shows(button)) names.add(nameOf(button));
        }
        return names.isEmpty() ? "None" : TextUtils.join(", ", names);
    }

    private static void edit(Activity activity, androidx.preference.Preference row) {
        float density = activity.getResources().getDisplayMetrics().density;
        List<ButtonsEditor.Choice> all = new ArrayList<>();
        List<String> shown = new ArrayList<>();
        for (String button : NavigationPill.order()) {
            all.add(new ButtonsEditor.Choice(button, nameOf(button), iconOf(button, density))
                    .note(noteOf(button)));
            if (NavigationPill.shows(button)) shown.add(button);
        }
        List<String> defaults = new ArrayList<>();
        for (String button : NavigationPill.BUTTONS) {
            if (!NavigationPill.REFRESH.equals(button) && !NavigationPill.TOP.equals(button)
                    && !NavigationPill.END.equals(button)) {
                defaults.add(button);
            }
        }
        boolean across = NavigationPill.HORIZONTAL.equals(
                SyncUpSettings.word(NavigationPill.DIRECTION, NavigationPill.VERTICAL));
        ButtonsEditor.show(activity, new ButtonsEditor.Spec()
                        .title("Navigation pill buttons")
                        .note("Drag a button by its handle, and turn one on or off with its "
                                + "switch. A button only appears where it means something, such "
                                + "as Picture count in an album.")
                        .ends(across ? "Left" : "Top", across ? "Right" : "Bottom"),
                all, shown, defaults, chosen -> {
                    SharedPreferences store = SyncUpSettings.store();
                    if (store == null) return;
                    SharedPreferences.Editor edit = store.edit();
                    List<String> order = new ArrayList<>(chosen);
                    for (String button : NavigationPill.order()) {
                        if (!order.contains(button)) order.add(button);
                    }
                    edit.putString(NavigationPill.ORDER, TextUtils.join(",", order));
                    for (String button : NavigationPill.BUTTONS) {
                        edit.putBoolean(NavigationPill.SHOW + button, chosen.contains(button));
                    }
                    edit.apply();
                    row.D0(summary());
                });
    }

    static String nameOf(String button) {
        switch (button) {
            case NavigationPill.REFRESH: return "Refresh";
            case NavigationPill.TOP: return "Top";
            case NavigationPill.PREVIOUS: return "Previous";
            case NavigationPill.POSITION: return "Picture count";
            case NavigationPill.OPEN: return "Open";
            case NavigationPill.NEXT: return "Next";
            case NavigationPill.END: return "End";
            case NavigationPill.COMMENTS: return "Comments";
            default: return "Back";
        }
    }

    /** Where a button appears, where that is not everywhere, or what holding it does. */
    @Nullable
    private static String noteOf(String button) {
        switch (button) {
            case NavigationPill.REFRESH: return "On feeds only";
            case NavigationPill.PREVIOUS: return "Hold it to go to the top";
            case NavigationPill.POSITION: return "In an album only";
            case NavigationPill.OPEN: return "On feeds and in a post";
            case NavigationPill.NEXT: return "Hold it to go to the end";
            case NavigationPill.END: return "In a post or an album only";
            case NavigationPill.COMMENTS: return "In the picture and video viewer only";
            case NavigationPill.BACK: return "Everywhere but the main feed";
            default: return null;
        }
    }

    @Nullable
    private static Drawable iconOf(String button, float density) {
        PillIcon.Shape shape;
        switch (button) {
            case NavigationPill.REFRESH: shape = PillIcon.Shape.REFRESH; break;
            case NavigationPill.TOP: shape = PillIcon.Shape.TOP; break;
            case NavigationPill.PREVIOUS: shape = PillIcon.Shape.UP; break;
            case NavigationPill.OPEN: shape = PillIcon.Shape.ENTER; break;
            case NavigationPill.NEXT: shape = PillIcon.Shape.DOWN; break;
            case NavigationPill.END: shape = PillIcon.Shape.END; break;
            case NavigationPill.COMMENTS: shape = PillIcon.Shape.COMMENTS; break;
            case NavigationPill.BACK: shape = PillIcon.Shape.BACK; break;
            case NavigationPill.POSITION: return new Count(density);
            default: return null;
        }
        try {
            return new PillIcon(shape, 0xFF000000, Math.max(2f, 2 * density));
        } catch (Throwable ex) {
            return null;
        }
    }

    /** The picture count, drawn as the pill draws it: a short fraction. */
    private static final class Count extends Drawable {
        private final android.graphics.Paint paint =
                new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        Count(float density) {
            paint.setColor(0xFF000000);
            paint.setTextSize(11 * density);
            paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            paint.setTextAlign(android.graphics.Paint.Align.CENTER);
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            android.graphics.Paint.FontMetrics metrics = paint.getFontMetrics();
            float baseline = bounds.exactCenterY() - (metrics.ascent + metrics.descent) / 2f;
            canvas.drawText("1/5", bounds.exactCenterX(), baseline, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }

        @Override
        public void setColorFilter(@Nullable android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
