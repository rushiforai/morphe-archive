package oto.settings;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

public final class OtoDialogs {
    private OtoDialogs() {}

    public static Dialog show(Context context, String title, String message, View content,
                              String negative, String neutral, String positive) {
        Drawable background = context.getDrawable(0x7f080200);
        int surface = themeColor(context, 0x7f040175, Color.BLACK);
        float elevation = context.getResources().getDimension(0x7f07060b);
        Spec spec = new Spec(title, message, content, negative, neutral, positive);
        Dialog dialog = createNative(context, background, surface, elevation, spec);
        dialog.show();
        int foreground = themeColor(context, 0x7f04015e, Color.WHITE);
        ensureContrast(dialog.findViewById(android.R.id.button1), spec.surface, foreground);
        ensureContrast(dialog.findViewById(android.R.id.button2), spec.surface, foreground);
        ensureContrast(dialog.findViewById(android.R.id.button3), spec.surface, foreground);
        return dialog;
    }

    private static Dialog createNative(Context context, Drawable background, int surface, float elevation, Spec spec) {
        throw new AssertionError("Manca il collegamento ai popup di Oto");
    }

    private static final class Spec {
        final String title;
        final String message;
        final View content;
        final String negative;
        final String neutral;
        final String positive;
        int surface;

        Spec(String title, String message, View content, String negative, String neutral, String positive) {
            this.title = title;
            this.message = message;
            this.content = content;
            this.negative = negative;
            this.neutral = neutral;
            this.positive = positive;
        }
    }

    private static void ensureContrast(Button button, int surface, int foreground) {
        if (button == null || button.getVisibility() != View.VISIBLE) return;
        int label = button.getTextColors().getColorForState(new int[]{android.R.attr.state_enabled}, button.getCurrentTextColor());
        if (contrast(label, surface) >= 4.5) return;
        if (contrast(foreground, surface) < 4.5) {
            foreground = contrast(Color.WHITE, surface) >= contrast(Color.BLACK, surface) ? Color.WHITE : Color.BLACK;
        }
        button.setTextColor(new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}},
                new int[]{(foreground & 0x00ffffff) | 0x61000000, foreground}));
    }

    private static double contrast(int text, int surface) {
        float opacity = Color.alpha(text) / 255f;
        int visible = Color.rgb(
                Math.round(Color.red(text) * opacity + Color.red(surface) * (1f - opacity)),
                Math.round(Color.green(text) * opacity + Color.green(surface) * (1f - opacity)),
                Math.round(Color.blue(text) * opacity + Color.blue(surface) * (1f - opacity)));
        double a = Color.luminance(visible);
        double b = Color.luminance(surface);
        return (Math.max(a, b) + .05) / (Math.min(a, b) + .05);
    }

    public static LinearLayout form(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(context, 24);
        layout.setPaddingRelative(padding, padding / 2, padding, padding / 2);
        return layout;
    }

    public static ScrollView scroll(View content) {
        ScrollView view = new ScrollView(content.getContext());
        view.addView(content);
        return view;
    }

    public static EditText inputField(LinearLayout form, int inputType) {
        Context context = form.getContext();
        EditText field = new EditText(context);
        field.setId(View.generateViewId());
        field.setSingleLine(true);
        field.setSaveEnabled(false);
        field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        field.setInputType(inputType);
        field.setTextAppearance(0x7f150405);
        int inset = dp(context, 12);
        field.setPaddingRelative(inset, inset, inset, inset);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, 14));
        background.setColor(themeColor(context, 0x7f040179, Color.TRANSPARENT));
        field.setBackground(background);
        form.addView(field);
        return field;
    }

    private static int themeColor(Context context, int attribute, int fallback) {
        TypedArray array = context.obtainStyledAttributes(new int[]{attribute});
        try {
            return array.getColor(0, fallback);
        } finally {
            array.recycle();
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
