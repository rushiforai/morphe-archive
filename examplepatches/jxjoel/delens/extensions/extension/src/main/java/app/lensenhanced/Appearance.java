// SPDX-License-Identifier: Apache-2.0
package app.lensenhanced;

import android.animation.*;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.view.*;
import android.view.animation.PathInterpolator;
import java.util.Arrays;

/** Local presentation state. No wallpaper access or downloaded assets. */
final class Appearance {
    static final String[] THEMES = {"System", "Light", "Dark", "AMOLED"};
    static final String DYNAMIC = "Dynamic colour";
    static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    static final PathInterpolator EASE = new PathInterpolator(.2f, 0, 0, 1);
    final boolean black, dark, glass;
    static final String GLASS_PREF = "glass_enabled";
    final int mode, accent;
    final int base, sheet, raised, text, muted, primary, onPrimary, tone, onTone, outline;
    final int[] dynamic;

    Appearance(Context context, boolean blackDefault) {
        this(context, blackDefault, false);
    }
    Appearance(Context context, boolean blackDefault, boolean glassInstalled) {
        SharedPreferences prefs = context.getSharedPreferences("lens_enhanced", 0);
        // Preferences cannot enable a patch missing from the manifest.
        glass = glassInstalled && prefs.getBoolean(GLASS_PREF, true);
        String fallback = THEMES[blackDefault ? 3 : 0];
        mode = Math.max(0, Arrays.asList(THEMES).indexOf(prefs.getString("theme", fallback)));
        black = mode == 3;
        int ui = context.getResources().getConfiguration().uiMode;
        dark = mode >= 2 || mode == 0 && (ui & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        dynamic = Build.VERSION.SDK_INT >= 31 ? system(context, dark) : null;
        accent = Math.max(0, Arrays.asList(accents()).indexOf(prefs.getString("accent", Palettes.LABELS[0])));
        int[] c = colors(accent);
        base = black ? Color.BLACK : c[0];
        sheet = black ? Color.BLACK : c[1];
        raised = c[2];
        text = c[3];
        muted = c[4];
        primary = c[5];
        onPrimary = c[6];
        tone = c[7];
        onTone = c[8];
        outline = c[9];
    }
    String[] accents() {
        int count = Palettes.LABELS.length;
        if (dynamic == null) return Palettes.LABELS;
        String[] result = Arrays.copyOf(Palettes.LABELS, count + 1);
        result[count] = DYNAMIC;
        return result;
    }
    int[] colors(int index) {
        if (index == Palettes.LABELS.length) return dynamic;
        return Palettes.COLORS[index * 2 + (dark ? 1 : 0)];
    }
    // API 31+ exposes public, wallpaper-derived tonal resources without permissions.
    @android.annotation.TargetApi(31)
    private static int[] system(Context context, boolean night) {
        try {
            int[] c = night ? new int[]{
                android.R.color.system_neutral1_1000, android.R.color.system_neutral1_900,
                android.R.color.system_neutral1_800, android.R.color.system_neutral1_100,
                android.R.color.system_neutral2_200, android.R.color.system_accent1_200,
                android.R.color.system_accent1_800, android.R.color.system_accent1_700,
                android.R.color.system_accent1_100, android.R.color.system_neutral2_700
            } : new int[]{
                android.R.color.system_neutral1_10, android.R.color.system_neutral1_50,
                android.R.color.system_neutral1_100, android.R.color.system_neutral1_900,
                android.R.color.system_neutral2_700, android.R.color.system_accent1_600,
                android.R.color.system_accent1_0, android.R.color.system_accent1_100,
                android.R.color.system_accent1_800, android.R.color.system_neutral2_200
            };
            for (int i = 0; i < c.length; i++) c[i] = context.getColor(c[i]);
            if (night) c[0] = Color.rgb(Color.red(c[1])/2,Color.green(c[1])/2,Color.blue(c[1])/2);
            if (contrast(c[5],c[6]) < 4.5 || contrast(c[7],c[8]) < 4.5 ||
                    contrast(c[3],c[1]) < 4.5 || contrast(c[4],c[1]) < 4.5) return null;
            return c;
        } catch (Resources.NotFoundException missing) { return null; }
    }
    static double contrast(int a, int b) {
        double x = Color.luminance(a), y = Color.luminance(b);
        return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);
    }

    void bars(Window w) {
        View decor = w.getDecorView();
        int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= 26) mask |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility((decor.getSystemUiVisibility() & ~mask) | (dark ? 0 : mask));
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = w.getInsetsController();
            int lights = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS |
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if (controller != null) controller.setSystemBarsAppearance(dark ? 0 : lights, lights);
        }
        if (Build.VERSION.SDK_INT < 26)
            w.setNavigationBarColor(dark ? Color.TRANSPARENT : 0xff202329);
    }
    static GradientDrawable round(int color, float r) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(r);
        return shape;
    }
    // Optional native treatment only. Change fill opacity, never the text or touch target.
    private static int tint(int color, int alpha) {
        return (color & 0xffffff) | (alpha << 24);
    }
    // A flat opaque backdrop made the old translucent layers nearly invisible.
    // Use the selected colour behind the camera controls, never the camera frames.
    Drawable cameraBackground() {
        if (!glass || black) return new ColorDrawable(base);
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{tone, base, tone});
    }
    GradientDrawable reviewPanel(int edge) {
        if (!glass) return round(sheet, 0);
        // Fade to the surface colour behind the small print. Retain black at the
        // bottom in AMOLED mode even when the upper rim carries the accent.
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{tint(tone, black ? 146 : 110), tint(sheet, 191), tint(sheet, 246)});
        shape.setStroke(Math.max(1,edge), dark ? 0x80ffffff : 0xdfffffff);
        return shape;
    }
    RippleDrawable control(int color, int ink, int radius, int edge) {
        if (!glass) return ripple(color, ink, radius);
        // Reflected edge and a transparent middle, even on a solid black background.
        boolean filled = color == primary;
        int gloss = filled ? color : dark ? 0xff677994 : Color.WHITE;
        GradientDrawable lens = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{tint(gloss, 228), tint(color, 188), tint(color, 218), tint(gloss, 208)});
        lens.setCornerRadius(radius);
        lens.setStroke(Math.max(1,edge), dark ? 0x91ffffff : tint(primary, 110));
        return ripple(lens, ink, radius);
    }
    static RippleDrawable ripple(int bg, int fg, int radius) {
        return ripple(round(bg, radius), fg, radius);
    }
    static RippleDrawable ripple(Drawable bg, int fg, int radius) {
        return new RippleDrawable(ColorStateList.valueOf((fg & 0xffffff) | 0x29000000),
                bg, round(Color.WHITE, radius));
    }
    // Native property animators follow the system duration scale and never gate input.
    static void press(View v) {
        StateListAnimator states = new StateListAnimator();
        states.addState(new int[]{android.R.attr.state_pressed, android.R.attr.state_enabled}, scale(v,.94f,100));
        states.addState(new int[]{}, scale(v,1f,190));
        v.setStateListAnimator(states);
    }
    private static Animator scale(View v, float value, int duration) {
        ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(v,
                PropertyValuesHolder.ofFloat(View.SCALE_X, value),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, value));
        a.setInterpolator(EASE);
        return a.setDuration(duration);
    }
    static void enter(View view) {
        if (!view.isAttachedToWindow() || !view.isShown()) return;
        if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;
        view.animate().cancel();
        view.setTranslationY(8 * view.getResources().getDisplayMetrics().density);
        view.setAlpha(.65f);
        view.animate().translationY(0).alpha(1f).setInterpolator(EASE).setDuration(220).start();
    }
}
