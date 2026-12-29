package app.template.extension.waze;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** A page with cards that is opened from the "Ursus patch settings" page. */
abstract class PatchPageActivity extends Activity {
    /** Stays above the content when that is scrolled. */
    LinearLayout top;
    LinearLayout content;

    int cardColor;
    int tileColor;
    int textColor;
    int faintColor;
    int deleteColor;
    /** For text that belongs together. */
    int accentColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(android.R.style.Theme_DeviceDefault_DayNight);
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        content.setPadding(padding, padding, padding, padding);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(top);
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        // Android 15 and later draw the page behind the system bars and the keyboard.
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                                | WindowInsets.Type.ime());
                addInsets(scroll, bars.left, bars.top, bars.right, bars.bottom);
            } else {
                addInsets(scroll, insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(page);
        chooseColors();
    }

    private void addInsets(View scroll, int left, int above, int right, int below) {
        boolean hasTop = top.getChildCount() > 0;
        ((View) top.getParent()).setPadding(left, hasTop ? above : 0, right, 0);
        scroll.setPadding(0, hasTop ? 0 : above, 0, below);
    }

    private void chooseColors() {
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        cardColor = dark ? 0xFF24272C : 0xFFFFFFFF;
        tileColor = dark ? 0xFF32363D : 0xFFEEF1F5;
        textColor = dark ? 0xFFF1F3F5 : 0xFF1B1D21;
        faintColor = dark ? 0xFFA9B0BA : 0xFF5C6470;
        accentColor = dark ? 0xFF6BB4FF : 0xFF0066C7;
        deleteColor = dark ? 0xFFFF8A80 : 0xFFC62828;
        colorPage(dark ? 0xFF141619 : 0xFFF3F5F8, dark);
    }

    private void colorPage(int color, boolean dark) {
        ScrollView page = (ScrollView) content.getParent();
        ((View) page.getParent()).setBackgroundColor(color);
        // The list is also visible behind the system bars.
        page.setClipToPadding(false);
        // Android 15 and later ignore these colors, and show the page there.
        getWindow().setStatusBarColor(color);
        getWindow().setNavigationBarColor(color);
        // Dark icons on a light page.
        View window = getWindow().getDecorView();
        int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        int flags = window.getSystemUiVisibility();
        window.setSystemUiVisibility(dark ? flags & ~light : flags | light);
    }

    final void start(Intent intent, int request) {
        try {
            startActivityForResult(intent, request);
        } catch (ActivityNotFoundException e) {
            ThemePacks.toast("This phone has no app to choose a file");
        }
    }

    /** The title of the page and a short explanation. */
    final void header(String title, String help) {
        content.addView(label(title, 26, textColor, true));
        TextView view = label(help, 14, faintColor, false);
        view.setPadding(0, dp(4), 0, dp(16));
        content.addView(view);
    }

    /** Adds a card to the page. */
    final LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(shape(cardColor, 16));
        card.setElevation(dp(1));
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        layout.topMargin = dp(12);
        content.addView(card, layout);
        return card;
    }

    final TextView label(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    final View iconButton(String name, String icon, int background, int color, Runnable action) {
        TextView label = label(name, 15, color, true);
        label.setCompoundDrawablesRelativeWithIntrinsicBounds(
                new PatchIcon(icon, color, dp(20)), null, null, null);
        label.setCompoundDrawablePadding(dp(8));
        label.setGravity(Gravity.CENTER_VERTICAL);
        // The outer view keeps the icon next to the text, in the middle of the button.
        LinearLayout button = new LinearLayout(this);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(dp(48));
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        button.addView(label);
        button.setBackground(ripple(background, color, 24));
        button.setOnClickListener(view -> action.run());
        button.setAccessibilityDelegate(new ButtonRole());
        return button;
    }

    /** Only an icon. A long press shows its name. */
    final View smallButton(String name, String icon, int color, Runnable action) {
        ImageButton button = new ImageButton(this);
        button.setImageDrawable(new PatchIcon(icon, color, dp(22)));
        button.setBackground(ripple(tileColor, color, 24));
        button.setPadding(0, 0, 0, 0);
        button.setContentDescription(name);
        if (Build.VERSION.SDK_INT >= 26) button.setTooltipText(name);
        button.setOnClickListener(view -> action.run());
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(dp(48), dp(48));
        layout.setMarginStart(dp(8));
        layout.gravity = Gravity.CENTER_VERTICAL;
        button.setLayoutParams(layout);
        return button;
    }

    /** Lets a screen reader say that the view is a button. */
    private static final class ButtonRole extends View.AccessibilityDelegate {
        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            info.setClassName(Button.class.getName());
        }
    }

    private Drawable ripple(int background, int color, int radius) {
        return new RippleDrawable(ColorStateList.valueOf(color & 0x00FFFFFF | 0x33000000),
                shape(background, radius), null);
    }

    /** The sample map with buttons to zoom. */
    final View withZoom(MapStylePreview map) {
        FrameLayout frame = new FrameLayout(this);
        frame.addView(map);

        TextView zoom = label("", 12, 0xFFFFFFFF, false);
        zoom.setBackground(shape(0xB3000000, 10));
        zoom.setPadding(dp(8), dp(2), dp(8), dp(2));
        FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START);
        corner.setMargins(dp(8), dp(8), dp(8), dp(8));
        frame.addView(zoom, corner);

        LinearLayout buttons = zoomButtons(map, LinearLayout.VERTICAL,
                () -> zoom.setText("Zoom " + map.zoom()));
        FrameLayout.LayoutParams right = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_VERTICAL | Gravity.END);
        right.setMarginEnd(dp(8));
        frame.addView(buttons, right);
        return frame;
    }

    /** The action runs now, and after each change of the zoom. */
    final LinearLayout zoomButtons(MapStylePreview map, int orientation, Runnable action) {
        ImageButton in = zoomButton("Zoom in", PatchIcon.ADD);
        ImageButton out = zoomButton("Zoom out", PatchIcon.REMOVE);
        Runnable update = () -> {
            enable(in, map.canZoom(-1));
            enable(out, map.canZoom(1));
            action.run();
        };
        in.setOnClickListener(view -> {
            map.zoom(-1);
            update.run();
        });
        out.setOnClickListener(view -> {
            map.zoom(1);
            update.run();
        });
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(orientation);
        // As on other maps: + is above or on the right.
        boolean vertical = orientation == LinearLayout.VERTICAL;
        buttons.addView(vertical ? in : out);
        buttons.addView(vertical ? out : in);
        update.run();
        return buttons;
    }

    private ImageButton zoomButton(String name, String icon) {
        ImageButton button = new ImageButton(this);
        button.setImageDrawable(new PatchIcon(icon, textColor, dp(22)));
        button.setBackground(ripple(cardColor, textColor, 22));
        button.setElevation(dp(2));
        button.setPadding(0, 0, 0, 0);
        button.setContentDescription(name);
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(dp(44), dp(44));
        layout.setMargins(dp(4), dp(4), dp(4), dp(4));
        button.setLayoutParams(layout);
        return button;
    }

    private static void enable(ImageButton button, boolean enabled) {
        button.setEnabled(enabled);
        button.setImageAlpha(enabled ? 255 : 80);
    }

    final GradientDrawable shape(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    final int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
