package app.morphe.extension.syncforreddit.ui.fonts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * The app font's row: a choice of family, each shown with a sentence using every letter drawn in
 * that family, so they can be told apart before one is chosen.
 *
 * @noinspection unused
 */
public final class FontPicker {
    private FontPicker() {}

    /** A sentence holding every letter of the alphabet. */
    private static final String PANGRAM = "The quick brown fox jumps over the lazy dog";

    /** Each family: its key, its name, and the languages it covers fully. Matches the patch. */
    private static final String[][] FAMILIES = {
            {Fonts.SYNC, "Sync's own", "Google Sans and Roboto"},
            {"system", "System", "The phone's own font, every language"},
            {"roboto", "Roboto", "Latin, Greek, and Cyrillic"},
            {"google_sans", "Google Sans", "Latin"},
            {"googlesansflex", "Google Sans Flex",
                    "Material 3 Expressive's own · Latin and Vietnamese"},
            {"inter", "Inter", "Latin, Greek, Cyrillic, and Vietnamese"},
            {"geist", "Geist", "Latin and Vietnamese"},
            {"figtree", "Figtree", "Latin"},
            {"manrope", "Manrope", "Latin and Vietnamese"},
            {"plusjakartasans", "Plus Jakarta Sans", "Latin and Vietnamese"},
            {"nunito", "Nunito", "Rounded · Latin, Cyrillic, and Vietnamese"},
            {"lora", "Lora", "A serif for reading · Latin, Cyrillic, and Vietnamese"},
            {"atkinsonhyperlegiblenext", "Atkinson Hyperlegible Next",
                    "Every letter easy to tell apart · Latin"},
            {"spacegrotesk", "Space Grotesk", "Quirky · Latin and Vietnamese"},
            {"lexend", "Lexend", "Wide and open · Latin and Vietnamese"},
            {"shantellsans", "Shantell Sans", "Comic and bouncy · Latin, Cyrillic, and Vietnamese"},
            {"fredoka", "Fredoka", "Bubbly · Latin"},
            {"caveat", "Caveat", "Handwritten, slanting · Latin and Cyrillic"},
            {"pixelifysans", "Pixelify Sans", "Pixel art · Latin, Greek, and Cyrillic"},
            {"playpensans", "Playpen Sans",
                    "A casual hand · Latin, Greek, Cyrillic, and Vietnamese"},
            {"patrickhand", "Patrick Hand", "Handwritten, upright · Latin and Vietnamese"},
    };

    /** Wires the app font's row as a settings screen loads, where the screen holds it. */
    public static void settle(pa.d screen) {
        try {
            Preference row = screen.y(Fonts.KEY);
            if (row == null) return;
            row.D0(nameOf(Fonts.appFont()));
            row.A0(tapped -> {
                // A style holding the font draws the row faded and turned off, but this answer
                // is asked all the same, so it asks the lock itself.
                if (app.morphe.extension.syncforreddit.settings.StyleLocks.locked(Fonts.KEY)
                        != null) {
                    return true;
                }
                Activity activity = activityOf(tapped.k());
                if (activity != null) choose(activity, tapped);
                return true;
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not settle the app font's row: " + ex);
        }
    }

    private static String nameOf(String key) {
        for (String[] family : FAMILIES) if (family[0].equals(key)) return family[1];
        return FAMILIES[0][1];
    }

    @Nullable
    private static Typeface previewOf(String key) {
        if (Fonts.SYNC.equals(key)) return Fonts.syncFile(11);
        int family = Fonts.indexOf(key);
        return family < 0 ? null : Fonts.family(family, 1);
    }

    private static void choose(Activity activity, Preference row) {
        float density = activity.getResources().getDisplayMetrics().density;
        int text = textColor(activity);
        String now = Fonts.appFont();

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        int side = Math.round(20 * density);
        list.setPadding(side, Math.round(8 * density), side, 0);
        AlertDialog[] dialog = new AlertDialog[1];

        for (String[] family : FAMILIES) {
            LinearLayout option = new LinearLayout(activity);
            option.setOrientation(LinearLayout.VERTICAL);
            int pad = Math.round(12 * density);
            option.setPadding(pad, pad, pad, pad);
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(14 * density);
            boolean picked = family[0].equals(now);
            shape.setColor(picked ? (text & 0x00FFFFFF) | 0x1F000000 : 0);
            if (picked) {
                shape.setStroke(Math.max(1, Math.round(density * 1.5f)),
                        (text & 0x00FFFFFF) | 0x66000000);
            }
            option.setBackground(new RippleDrawable(
                    ColorStateList.valueOf((text & 0x00FFFFFF) | 0x22000000), shape, null));

            TextView name = new TextView(activity);
            name.setText(family[1]);
            name.setTextColor(text);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            name.setAlpha(0.7f);
            option.addView(name);

            TextView sample = new TextView(activity);
            sample.setText(PANGRAM);
            sample.setTextColor(text);
            sample.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            Typeface typeface = previewOf(family[0]);
            if (typeface != null) sample.setTypeface(typeface);
            sample.setPadding(0, Math.round(4 * density), 0, Math.round(2 * density));
            option.addView(sample);

            TextView covers = new TextView(activity);
            covers.setText(family[2]);
            covers.setTextColor(text);
            covers.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            covers.setAlpha(0.6f);
            option.addView(covers);

            option.setOnClickListener(tapped -> {
                if (dialog[0] != null) dialog[0].dismiss();
                row.D0(family[1]);
                // The screens are made again in the new font by the listener on this setting.
                SyncUpSettings.store().edit().putString(Fonts.KEY, family[0]).apply();
            });
            LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gap.bottomMargin = Math.round(6 * density);
            list.addView(option, gap);
        }

        ScrollView scrolling = new ScrollView(activity);
        scrolling.addView(list);
        dialog[0] = OnScreen.show(new AlertDialog.Builder(activity)
                .setTitle("App font")
                .setView(scrolling)
                .setNegativeButton("Cancel", null));
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int textColor(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, value, true)) {
            try {
                return value.resourceId != 0
                        ? context.getColorStateList(value.resourceId).getDefaultColor()
                        : value.data;
            } catch (Throwable ignored) {
                // Fall through.
            }
        }
        return 0xFF808080;
    }
}
