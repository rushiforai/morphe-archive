package app.template.extension.firefoxquit;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** The layout is ours; colors and vector icons come from the installed Fenix/Acorn resources. */
final class ExitSheet {
    interface ChoiceChanged { void update(int index, boolean checked); }

    private static final String[] ICONS = {
        "history", "tab", "cookies", "image", "shield_checkmark", "download"
    };
    private final Activity host;
    private final boolean night, oled;
    private final int surface, layer, text, muted, outline, primary, danger, onDanger;

    private ExitSheet(Activity host) {
        this.host = host;
        int mode = host.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        night = mode == Configuration.UI_MODE_NIGHT_YES;
        oled = useOledPanel(host);
        surface = color("surface", night ? 0xff1c1b22 : 0xffffffff);
        layer = color("surface_container_low", night ? 0xff292831 : 0xfff5f4f9);
        text = color("on_surface", night ? 0xfffbf9ff : 0xff201a2a);
        muted = color("on_surface_variant", night ? 0xffd0c9d7 : 0xff57505f);
        outline = color("outline_variant", night ? 0xff53505b : 0xffded8e7);
        primary = color("primary", night ? 0xffcbb2ff : 0xff6332ab);
        danger = color("error", night ? 0xffffb4ae : 0xffb1223a);
        onDanger = color("on_error", night ? 0xff33100d : Color.WHITE);
    }

    static Dialog create(Activity host, boolean es, String[] labels, boolean[] checked,
                         ChoiceChanged callback, Runnable quit, Runnable erase) {
        return new ExitSheet(host).build(es, labels, checked, callback, quit, erase);
    }

    static void show(Dialog dialog) {
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            Configuration config = dialog.getContext().getResources().getConfiguration();
            int available = config.screenWidthDp;
            int width = available < 520 ? ViewGroup.LayoutParams.MATCH_PARENT
                : Math.round(500 * dialog.getContext().getResources().getDisplayMetrics().density);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private Dialog build(boolean es, String[] labels, boolean[] checked,
                         ChoiceChanged callback, Runnable quit, Runnable erase) {
        Dialog dialog = new Dialog(host);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            if ((host.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            window.setDimAmount(.46f);
            applyFirefoxSheetMotion(window);
        }

        ScrollView scroll = new ScrollView(host) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                int visible = Math.max(100, host.getResources().getConfiguration().screenHeightDp - 24);
                int max = dp(visible);
                if (MeasureSpec.getMode(heightSpec) != MeasureSpec.UNSPECIFIED) {
                    max = Math.min(max, MeasureSpec.getSize(heightSpec));
                }
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(false);
        GradientDrawable shell = rounded(surface, 0, 0);
        float radius = dp(28);
        shell.setCornerRadii(new float[]{radius,radius,radius,radius,0,0,0,0});
        scroll.setBackground(shell);
        scroll.setClipToOutline(true);

        LinearLayout content = vertical();
        content.setPadding(dp(20), dp(12), dp(20), dp(12));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));

        View grip = new View(host);
        grip.setBackground(rounded(outline, 4, 0));
        LinearLayout.LayoutParams gripParams = new LinearLayout.LayoutParams(dp(32), dp(4));
        gripParams.gravity = Gravity.CENTER_HORIZONTAL;
        gripParams.bottomMargin = dp(18);
        content.addView(grip, gripParams);

        TextView title = label(es ? "¿Salir de Firefox?" : "Quit Firefox?", 24, text, true);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        content.addView(title);
        TextView prompt = label(es ? "Elige qué datos quieres borrar antes de salir."
                                  : "Choose what to clear before you quit.", 14, muted, false);
        addBelow(content, prompt, 7);

        LinearLayout card = vertical();
        card.setBackground(rounded(layer, 18, 0));
        addBelow(content, card, 16);
        String[] notes = new String[labels.length];
        notes[2] = es ? "Cierra las sesiones de las webs" : "Signs you out of websites";
        notes[5] = es ? "Conserva los archivos descargados" : "Keeps downloaded files";
        Button delete = action(es ? "Borrar y salir" : "Delete and quit", onDanger, danger, 0);
        for (int i = 0; i < labels.length; i++) {
            if (i > 0) {
                View line = new View(host);
                line.setBackgroundColor(outline);
                LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(-1, dp(1));
                lineParams.setMarginStart(dp(50));
                lineParams.setMarginEnd(dp(12));
                card.addView(line, lineParams);
            }
            LinearLayout row = new LinearLayout(host);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(48));
            row.setPaddingRelative(dp(12), dp(5), dp(8), dp(5));
            row.setBackground(ripple(layer, 13, 0, primary));
            card.addView(row, new LinearLayout.LayoutParams(-1, -2));

            ImageView image = new ImageView(host);
            int imageId = id("drawable", "mozac_ic_" + ICONS[i] + "_24");
            if (imageId != 0) image.setImageResource(imageId);
            image.setImageTintList(ColorStateList.valueOf(muted));
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(image, new LinearLayout.LayoutParams(dp(24), dp(24)));

            LinearLayout copy = vertical();
            LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(0, -2, 1);
            copyParams.setMarginStart(dp(12));
            copy.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            row.addView(copy, copyParams);
            copy.addView(label(labels[i], 15, text, true));
            if (notes[i] != null) {
                TextView detail = label(notes[i], 12, muted, false);
                addBelow(copy, detail, 2);
            }
            CheckBox box = new CheckBox(host);
            box.setContentDescription(labels[i] + (notes[i] == null ? "" : ". " + notes[i]));
            box.setGravity(Gravity.CENTER);
            box.setMinWidth(0);
            box.setMinimumWidth(0);
            box.setPaddingRelative(dp(7), 0, 0, 0);
            box.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[0]},
                new int[]{primary, muted}));
            box.setChecked(checked[i]);
            row.addView(box, new LinearLayout.LayoutParams(dp(42), dp(42)));
            final int idx = i;
            box.setOnCheckedChangeListener((btn, value) -> {
                checked[idx] = value;
                callback.update(idx, value);
                refreshDelete(delete, checked, true);
            });
            row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.setOnClickListener(v -> box.toggle());
            row.setFocusable(false);
        }

        Button keep = action(es ? "Salir sin borrar" : "Quit without deleting", primary, surface, outline);
        Button cancel = action(es ? "Cancelar" : "Cancel", primary, surface, 0);
        keep.setOnClickListener(v -> { dialog.dismiss(); quit.run(); });
        cancel.setOnClickListener(v -> dialog.cancel());
        delete.setOnClickListener(v -> { dialog.dismiss(); erase.run(); });
        refreshDelete(delete, checked, false);
        addBelow(content, delete, 16);
        addBelow(content, keep, 8);
        addBelow(content, cancel, 2);
        dialog.setContentView(scroll);
        return dialog;
    }

    /**
     * The pinned Firefox MenuFragment uses BottomSheetDialog. Read the actual dialog theme's
     * window animation instead of stacking a separate view animation on top of it.
     */
    private void applyFirefoxSheetMotion(Window window) {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            // Clear the dialog window animation as well as local view transitions.
            window.setWindowAnimations(0);
            return;
        }
        try {
            TypedValue sheet = new TypedValue();
            int attr = id("attr", "bottomSheetDialogTheme");
            if (attr != 0 && host.getTheme().resolveAttribute(attr, sheet, true)
                && sheet.resourceId != 0) {
                ContextThemeWrapper wrapped = new ContextThemeWrapper(host, sheet.resourceId);
                TypedValue motion = new TypedValue();
                if (wrapped.getTheme().resolveAttribute(android.R.attr.windowAnimationStyle, motion, true)
                    && motion.resourceId != 0) {
                    window.setWindowAnimations(motion.resourceId);
                    return;
                }
            }
            int style = id("style", "Animation.MaterialComponents.BottomSheetDialog");
            if (style != 0) window.setWindowAnimations(style);
        } catch (Resources.NotFoundException ignored) {
            // The original platform behavior is still usable if the pinned resource is missing.
        }
    }

    private void refreshDelete(Button button, boolean[] checked, boolean transition) {
        boolean any = false;
        for (boolean selected : checked) any |= selected;
        boolean changed = button.isEnabled() != any;
        button.setEnabled(any); // A destructive action is never available during the fade.
        float end = any ? 1f : .45f;
        if (!transition || !ValueAnimator.areAnimatorsEnabled() || !button.isLaidOut()) {
            button.animate().cancel();
            button.setAlpha(end);
        } else if (changed) {
            button.animate().cancel();
            int duration = id("integer", "m3_sys_motion_duration_short2");
            int curve = id("interpolator", "fast_out_slow_in");
            Interpolator interpolator = curve == 0 ? new PathInterpolator(.4f, 0f, .2f, 1f)
                : AnimationUtils.loadInterpolator(host, curve);
            button.animate().alpha(end)
                .setDuration(duration == 0 ? 100 : host.getResources().getInteger(duration))
                .setInterpolator(interpolator).start();
        }
    }

    private int id(String type, String key) {
        return host.getResources().getIdentifier(key, type, host.getPackageName());
    }

    /**
     * Match selected Firefox OLED only in normal browsing. This check is repeated in each
     * independent extension; the actual palette lives in one optional OLED resource patch.
     */
    private static boolean useOledPanel(Activity current) {
        try {
            if (current.getResources().getIdentifier("morphe_firefox_oled_surface", "color",
                current.getPackageName()) == 0) return false;
            if (!current.getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE)
                .getBoolean("pref_key_oled_theme", false)) return false;
            Object manager = current.getClass().getMethod("getBrowsingModeManager").invoke(current);
            if (manager == null) return false;
            Object mode = manager.getClass().getMethod("getMode").invoke(manager);
            return mode instanceof Enum<?> && "Normal".equals(((Enum<?>) mode).name());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    private int color(String token, int fallback) {
        if (oled) {
            int oledToken = id("color", "morphe_firefox_oled_" + token);
            if (oledToken != 0) return host.getColor(oledToken);
        }
        boolean privateTheme = (host.getWindow().getAttributes().flags
                                & WindowManager.LayoutParams.FLAG_SECURE) != 0;
        int id = id("color", "fx_mobile_" + (privateTheme ? "private_" : "") + token);
        return id != 0 ? host.getColor(id) : fallback;
    }

    private int dp(float value) {
        return Math.round(value * host.getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int fill, int radius, int stroke) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(radius));
        if (stroke != 0) shape.setStroke(dp(1), stroke);
        return shape;
    }

    private Drawable ripple(int fill, int radius, int stroke, int tint) {
        return new RippleDrawable(ColorStateList.valueOf((tint & 0x00ffffff) | 0x25000000),
                                  rounded(fill, radius, stroke), rounded(Color.WHITE, radius, 0));
    }

    private TextView label(String value, int sp, int tint, boolean emphasis) {
        TextView text = new TextView(host);
        text.setText(value);
        text.setTextSize(sp);
        text.setTextColor(tint);
        if (emphasis) text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return text;
    }

    private Button action(String value, int tint, int fill, int stroke) {
        Button b = new Button(host);
        b.setText(value);
        b.setTextColor(tint);
        b.setTextSize(15);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setAllCaps(false);
        b.setMinHeight(dp(48));
        b.setMinimumHeight(dp(48));
        b.setPadding(dp(16), dp(9), dp(16), dp(9));
        b.setStateListAnimator(null);
        b.setBackgroundTintList(null);
        b.setBackground(ripple(fill, 14, stroke, tint));
        return b;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(host);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void addBelow(LinearLayout parent, View child, int gap) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(gap);
        parent.addView(child, lp);
    }
}
