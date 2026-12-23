package app.morphe.extension.syncforreddit.ui.theme;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.haptics.Haptics;

/**
 * Picks a color off the screen, with Android 17's eyedropper, or off a picture, in Sync's color
 * dialog.
 *
 * <p>Sync's dialog for choosing a color has a field for its hex value over a swatch of it, and
 * typing into that field moves the sliders and the swatch along with it. So the eyedropper only
 * has to write what it picked into that field, and everything else is the dialog's own. A button
 * for it goes at the right-hand end of the swatch, only where Android has an eyedropper to open,
 * and one for a picture beside it on every Android, since the eyedropper cannot reach another
 * app: a screenshot of it can be picked from instead.
 *
 * @noinspection unused
 */
public final class ScreenColor {
    /** Intent.ACTION_OPEN_EYE_DROPPER, Android 17. */
    private static final String EYE_DROPPER = "android.intent.action.OPEN_EYE_DROPPER";

    /** Intent.EXTRA_COLOR, what the eyedropper answers with. */
    private static final String PICKED = "android.intent.extra.COLOR";

    /** Under 65536, or a fragment would be handed the answer instead of the activity. */
    private static final int ASKED = 0x5C0;

    /** The same, for a picture chosen with the photo picker. */
    private static final int ASKED_PICTURE = 0x5C1;

    private static final String ICON = "sync_up_eyedropper";

    private static final String PICTURE_ICON = "sync_up_pick_picture";

    /** The field the next answer goes into. */
    private static WeakReference<EditText> waiting = new WeakReference<>(null);

    private ScreenColor() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /** Called with Sync's color dialog once its views are made. */
    public static void offer(Object dialog) {
        if (!isPatchIncluded() || dialog == null) return;
        try {
            EditText hex = fieldOf(dialog);
            if (hex == null || !(hex.getParent() instanceof RelativeLayout)) return;
            Context context = hex.getContext();
            Activity activity = activityOf(context);
            if (activity == null) return;

            // The eyedropper at the right-hand end where Android has one, and a picture beside
            // it, or in its place, everywhere.
            int end = 8;
            if (Build.VERSION.SDK_INT >= 37 && new Intent(EYE_DROPPER)
                    .resolveActivity(context.getPackageManager()) != null) {
                if (button(hex, ICON, "Pick a color from the screen", end, () -> {
                    waiting = new WeakReference<>(hex);
                    activity.startActivityForResult(new Intent(EYE_DROPPER), ASKED);
                })) {
                    end += 44;
                }
            }
            button(hex, PICTURE_ICON, "Pick a color from a picture", end, () -> {
                waiting = new WeakReference<>(hex);
                activity.startActivityForResult(ColorFromPicture.pickerIntent(activity),
                        ASKED_PICTURE);
            });
            presets(hex);
            Logger.printInfo(() -> "eyedropper: offered");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "eyedropper: not offered: " + ex);
        }
    }

    /**
     * One round button over the swatch, at this many dp from its right-hand end.
     *
     * @return Whether it was added, which it is not where its icon is missing.
     */
    private static boolean button(EditText hex, String iconName, String words, int endDp,
                                  Runnable tapped) {
        Context context = hex.getContext();
        int id = context.getResources().getIdentifier(iconName, "drawable",
                context.getPackageName());
        Drawable icon = id == 0 ? null : context.getDrawable(id);
        if (icon == null) return false;
        ImageView button = new ImageView(context);
        Drawable tinted = icon.mutate();
        tinted.setTint(hex.getCurrentTextColor());
        button.setImageDrawable(tinted);
        // Sync writes the hex in black or white by whichever reads over the swatch, so the
        // button follows the words rather than keeping the color it was made with.
        int[] last = {hex.getCurrentTextColor()};
        button.getViewTreeObserver().addOnPreDrawListener(() -> {
            int now = hex.getCurrentTextColor();
            if (now != last[0]) {
                last[0] = now;
                tinted.setTint(now);
            }
            return true;
        });
        button.setContentDescription(words);
        int padding = dp(context, 10);
        button.setPadding(padding, padding, padding, padding);
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
            button.setBackgroundResource(ripple.resourceId);
        }
        button.setOnClickListener(v -> {
            try {
                tapped.run();
            } catch (Throwable ex) {
                Logger.printInfo(() -> "eyedropper: could not open: " + ex);
            }
        });

        RelativeLayout.LayoutParams at = new RelativeLayout.LayoutParams(
                dp(context, 44), dp(context, 44));
        at.addRule(RelativeLayout.ALIGN_PARENT_END);
        at.addRule(RelativeLayout.CENTER_VERTICAL);
        at.setMarginEnd(dp(context, endDp));
        ((ViewGroup) hex.getParent()).addView(button, at);
        return true;
    }

    /** The colors offered ready-made under the dialog's swatch. */
    private static final int[] PRESETS = {
            0xFFE53935, 0xFFFB8C00, 0xFFFDD835, 0xFF7CB342, 0xFF43A047, 0xFF00897B,
            0xFF00ACC1, 0xFF1E88E5, 0xFF3949AB, 0xFF8E24AA, 0xFFD81B60, 0xFF6D4C41,
            0xFF546E7A, 0xFF9E9E9E, 0xFFFFFFFF, 0xFF000000,
    };

    /**
     * A row of ready-made colors under the dialog's swatch, each a circle that writes itself
     * into the hex field when tapped, which is all the dialog needs to take it up. Sync's dialog
     * has only its sliders and the hex field, so there was no quick way to a plain color.
     */
    private static void presets(EditText hex) {
        // The nearest column above the swatch: the swatch is nested a layer or two down.
        View swatch = (View) hex.getParent();
        android.widget.LinearLayout column = null;
        while (swatch.getParent() instanceof ViewGroup) {
            ViewGroup above = (ViewGroup) swatch.getParent();
            if (above instanceof android.widget.LinearLayout && ((android.widget.LinearLayout) above)
                    .getOrientation() == android.widget.LinearLayout.VERTICAL) {
                column = (android.widget.LinearLayout) above;
                break;
            }
            swatch = above;
        }
        if (column == null) return;
        Context context = hex.getContext();
        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setContentDescription("Preset colors");
        android.widget.LinearLayout row = new android.widget.LinearLayout(context);
        int side = dp(context, 16);
        row.setPadding(side, dp(context, 12), side, dp(context, 4));
        for (int color : PRESETS) {
            View circle = new View(context);
            android.graphics.drawable.GradientDrawable round =
                    new android.graphics.drawable.GradientDrawable();
            round.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            round.setColor(color);
            round.setStroke(Math.max(1, dp(context, 1)), 0x33888888);
            circle.setBackground(round);
            circle.setContentDescription(String.format(Locale.US, "#%06X", color & 0xFFFFFF));
            circle.setOnClickListener(v -> write(hex, color));
            android.widget.LinearLayout.LayoutParams size =
                    new android.widget.LinearLayout.LayoutParams(dp(context, 34), dp(context, 34));
            size.setMarginEnd(dp(context, 10));
            row.addView(circle, size);
        }
        scroll.addView(row);
        column.addView(scroll, column.indexOfChild(swatch) + 1,
                new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** From every activity's onActivityResult, before anything else sees it. */
    public static void whatCameBack(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode != ASKED && requestCode != ASKED_PICTURE) return;
        EditText hex = waiting.get();
        waiting = new WeakReference<>(null);
        if (hex == null || resultCode != Activity.RESULT_OK || data == null) return;
        if (requestCode == ASKED_PICTURE) {
            Uri picture = data.getData();
            if (picture == null && data.getClipData() != null
                    && data.getClipData().getItemCount() > 0) {
                picture = data.getClipData().getItemAt(0).getUri();
            }
            Activity activity = activityOf(hex.getContext());
            if (picture != null && activity != null) {
                ColorFromPicture.show(activity, picture, color -> write(hex, color));
            }
            return;
        }
        if (!data.hasExtra(PICKED)) return;
        write(hex, data.getIntExtra(PICKED, 0));
    }

    /** A picked color into the hex field, which the dialog redraws everything from. */
    static void write(EditText hex, int color) {
        String written = String.format(Locale.US, "%06x", color & 0xFFFFFF);
        hex.setText(written);
        hex.setSelection(written.length());
        Haptics.perform(hex, Haptics.CONFIRM, Haptics.EYEDROPPER);
        Logger.printInfo(() -> "eyedropper: picked #" + written);
    }

    /** The dialog's hex field, found by its type since its name is the minifier's. */
    @Nullable
    @SuppressLint("DiscouragedPrivateApi")
    static EditText fieldOf(Object dialog) throws IllegalAccessException {
        for (Class<?> type = dialog.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (EditText.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object value = field.get(dialog);
                    if (value instanceof EditText) return (EditText) value;
                }
            }
        }
        return null;
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
