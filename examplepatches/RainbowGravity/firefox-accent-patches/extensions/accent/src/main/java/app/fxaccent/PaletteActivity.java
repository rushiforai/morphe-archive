package app.fxaccent;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.fxaccent.mcu.dynamiccolor.DynamicScheme;
import app.fxaccent.mcu.dynamiccolor.MaterialDynamicColors;
import java.util.ArrayList;
import java.util.List;

/**
 * Settings > Customize > Colors: picks the palette of Firefox, like the color picker of Android 17. "Device
 * colors" has the system palette (it follows the system) and the colors of the wallpaper; "Other colors" the
 * presets of Android. The color strength is the style the palette is generated with. The screen shows the
 * palette picked; Apply saves it and restarts Firefox, which reads its colors when it starts.
 */
public final class PaletteActivity extends Activity {

    /** The color strengths, from the least to the most colorful, and the names of their labels. */
    private static final String[] STRENGTHS = {Palette.SPRITZ, Palette.TONAL_SPOT, Palette.VIBRANT, Palette.EXPRESSIVE};
    private static final String[] STRENGTH_LABELS = {
        "fxaccent_palette_neutral", "fxaccent_palette_soft", "fxaccent_palette_bright", "fxaccent_palette_bold",
    };
    private static final String[] STRENGTH_FALLBACKS = {"Neutral", "Soft", "Bright", "Bold"};

    private static final String STATE_SEED = "seed";
    private static final String STATE_STYLE = "style";

    // The choice: seed -1 and style null for the ones of the system.
    private int seed;
    private String style;
    private int savedSeed;
    private String savedStyle;

    private int systemSeed;
    private String systemStyle;
    private List<Integer> wallpaperSeeds;
    private Presets presets;
    private boolean dark;
    private int sdk;

    private Colors colors;
    private LinearLayout root;
    private TextView title;
    private TextView apply;
    private TextView close;
    private PreviewView preview;
    private LinearLayout panel;
    private FrameLayout sectionBar;
    private LinearLayout swatches;
    private TextView strengthTitle;
    private LinearLayout strengths;
    private LinearLayout followRow;
    private TextView followLabel;
    private ToggleView follow;
    private HorizontalScrollView swatchScroll;
    private boolean scrolledToPick;
    // The name of each section of the row, and the line before it (none before the first).
    private final List<String> sectionNames = new ArrayList<>();
    private final List<View> sectionDividers = new ArrayList<>();

    // region Firefox's theme

    /** Firefox can be in light or dark theme whatever the system is: its setting is followed here too. */
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(withFirefoxTheme(base));
    }

    /** The context in the light or dark theme of Firefox. */
    static Context withFirefoxTheme(Context base) {
        int night = 0;
        try {
            SharedPreferences preferences = FxPalette.preferences(base);
            if (preferences.getBoolean("pref_key_dark_theme", false) || preferences.getBoolean("pref_key_oled_theme", false)) {
                night = Configuration.UI_MODE_NIGHT_YES;
            }
            else if (preferences.getBoolean("pref_key_light_theme", false)) night = Configuration.UI_MODE_NIGHT_NO;
        } catch (Exception ignored) {
            // The theme of the system.
        }
        if (night != 0) {
            Configuration configuration = new Configuration(base.getResources().getConfiguration());
            configuration.uiMode = (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | night;
            base = base.createConfigurationContext(configuration);
        }
        return base;
    }

    // endregion

    @Override
    protected void onCreate(Bundle state) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        sdk = Build.VERSION.SDK_INT;
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        systemSeed = FxPalette.systemSeed(this);
        systemStyle = FxPalette.systemStyle(this);
        wallpaperSeeds = new ArrayList<>();
        // Two colors of the wallpaper, like the picker of the system.
        for (int wallpaperSeed : FxPalette.wallpaperSeeds(this, false)) {
            if (wallpaperSeeds.size() < 2) wallpaperSeeds.add(wallpaperSeed);
        }
        presets = Presets.load(this);

        savedSeed = FxPalette.pickedSeed(this);
        savedStyle = FxPalette.pickedStyle(this);
        seed = savedSeed;
        style = savedStyle;
        if (state != null) {
            seed = state.getInt(STATE_SEED, seed);
            style = state.getString(STATE_STYLE, style);
        }

        buildViews();
        setContentView(root);
        refresh();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt(STATE_SEED, seed);
        state.putString(STATE_STYLE, style);
    }

    // region Choice

    private int effectiveSeed() {
        return seed < 0 ? systemSeed : seed;
    }

    private String effectiveStyle() {
        return style != null ? style : systemStyle;
    }

    private static boolean isStrength(String style) {
        for (String strength : STRENGTHS) if (strength.equals(style)) return true;
        return false;
    }

    /** The palette of the system, followed as it changes: no seed and no style of its own. */
    private boolean following() {
        return seed < 0 && style == null;
    }

    private void pickSystem() {
        seed = -1;
        style = null;
        refresh();
    }

    /** Stops following the system: its palette of now is kept. */
    private void freeze() {
        style = effectiveStyle();
        seed = effectiveSeed();
    }

    private void pickSeed(int newSeed, String presetStyle) {
        seed = newSeed;
        if (presetStyle != null) style = presetStyle;
        else style = isStrength(effectiveStyle()) ? effectiveStyle() : Palette.TONAL_SPOT;
        refresh();
    }

    private void pickStrength(String strength) {
        if (seed < 0) freeze();
        style = strength;
        refresh();
    }

    private boolean changed() {
        return seed != savedSeed || !TextUtils.equals(style, savedStyle);
    }

    private void applyChoice() {
        // A dialog over this screen asks before the restart, and saves the choice only for it: Cancel leaves
        // the choice here, picked and not applied.
        try {
            startActivity(new Intent().setClassName(this, RestartConfirmActivity.class.getName())
                    .putExtra(RestartConfirmActivity.EXTRA_SEED, seed)
                    .putExtra(RestartConfirmActivity.EXTRA_STYLE, style));
            overridePendingTransition(0, 0);
        } catch (Exception e) {
            // Saved then, for the next start.
            FxPalette.save(this, seed, style);
            savedSeed = seed;
            savedStyle = style;
            refresh();
        }
    }

    // endregion

    // region Views

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private String text(String name, String fallback) {
        int id = getResources().getIdentifier(name, "string", getPackageName());
        if (id != 0) {
            try {
                return getString(id);
            } catch (Exception ignored) {
                // The fallback.
            }
        }
        return fallback;
    }

    private TextView label(float size, boolean bold) {
        TextView view = new TextView(this);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        if (bold) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    private static GradientDrawable shape(int color, float radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private void buildViews() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsets.CONSUMED;
        });

        // Top bar: close, title, apply.
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(16), dp(8), dp(16), dp(8));
        close = label(22, false);
        close.setText("✕");
        close.setGravity(Gravity.CENTER);
        close.setContentDescription(getString(android.R.string.cancel));
        close.setOnClickListener(view -> finish());
        bar.addView(close, new LinearLayout.LayoutParams(dp(48), dp(48)));
        title = label(24, false);
        title.setText(text("fxaccent_palette_title", "Colors"));
        title.setPadding(dp(16), 0, dp(16), 0);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        apply = label(16, true);
        apply.setText(text("fxaccent_palette_apply", "Apply"));
        apply.setGravity(Gravity.CENTER);
        apply.setPadding(dp(24), 0, dp(24), 0);
        apply.setOnClickListener(view -> applyChoice());
        bar.addView(apply, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Preview of Firefox with the palette.
        preview = new PreviewView(this);
        FrameLayout previewFrame = new FrameLayout(this);
        previewFrame.setPadding(dp(24), dp(8), dp(24), dp(16));
        previewFrame.addView(preview, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(previewFrame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        // The panel: colors and strengths.
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(20), 0, dp(20));
        // The name of the section in sight: the colors of the wallpaper, of the devices, or the others.
        // The names of the sections, over the row: each rides in with the line before its section.
        sectionBar = new FrameLayout(this);
        sectionBar.setPadding(0, 0, 0, dp(12));
        panel.addView(sectionBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        swatchScroll = scroll;
        scroll.setOnScrollChangeListener((view, x, y, oldX, oldY) -> placeSectionNames());
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(dp(16), 0, dp(16), 0);
        swatches = new LinearLayout(this);
        swatches.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) -> placeSectionNames());
        scroll.addView(swatches);
        panel.addView(scroll);
        strengthTitle = label(16, true);
        strengthTitle.setText(text("fxaccent_palette_strength", "Color strength"));
        strengthTitle.setPadding(dp(24), dp(20), dp(24), dp(12));
        panel.addView(strengthTitle);
        strengths = new LinearLayout(this);
        strengths.setPadding(dp(12), 0, dp(12), 0);
        panel.addView(strengths);
        // Follow the system: on by default, off as soon as a color or a strength is picked.
        followRow = new LinearLayout(this);
        followRow.setGravity(Gravity.CENTER_VERTICAL);
        followRow.setPadding(dp(24), dp(16), dp(20), 0);
        followLabel = label(16, false);
        followLabel.setText(text("fxaccent_palette_follow_system", "Follow system"));
        followRow.addView(followLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        follow = new ToggleView(this);
        followRow.addView(follow, new LinearLayout.LayoutParams(dp(52), dp(32)));
        followRow.setContentDescription(followLabel.getText());
        followRow.setOnClickListener(view -> {
            if (following()) {
                freeze();
                refresh();
            } else {
                pickSystem();
            }
        });
        // Android 12+ has a palette of its own: nothing to follow before.
        followRow.setVisibility(sdk >= Build.VERSION_CODES.S ? View.VISIBLE : View.GONE);
        panel.addView(followRow);
        LinearLayout.LayoutParams panelParams =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.setMargins(dp(16), 0, dp(16), dp(16));
        root.addView(panel, panelParams);

    }

    /** Recolors the screen with the palette picked and updates the selection. */
    private void refresh() {
        DynamicScheme scheme = Palette.scheme(effectiveSeed(), effectiveStyle(), dark, sdk);
        colors = new Colors(scheme);

        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setDecorFitsSystemWindows(false);
        WindowInsetsController controller = window.getInsetsController();
        if (controller != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            controller.setSystemBarsAppearance(dark ? 0 : light, light);
        }

        root.setBackgroundColor(colors.surfaceContainer);
        title.setTextColor(colors.onSurface);
        close.setTextColor(colors.onSurfaceVariant);
        close.setBackground(ripple(shape(colors.surfaceContainerHighest, dp(24)), colors.onSurface));
        boolean canApply = changed();
        apply.setEnabled(canApply);
        apply.setTextColor(canApply ? colors.onPrimary : withAlpha(colors.onSurface, 0.38f));
        apply.setBackground(ripple(shape(canApply ? colors.primary : withAlpha(colors.onSurface, 0.12f), dp(24)), colors.onPrimary));

        preview.setColors(colors);
        panel.setBackground(shape(colors.surfaceBright, dp(28)));
        strengthTitle.setTextColor(colors.onSurface);

        fillSwatches();
        fillStrengths();

        followLabel.setTextColor(colors.onSurface);
        follow.set(following(), colors);
        followRow.setBackground(ripple(shape(Color.TRANSPARENT, dp(16)), colors.onSurface));
        followRow.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(following());
            }
        });

        // The picked color in sight, when the screen opens.
        if (!scrolledToPick) {
            scrolledToPick = true;
            for (int i = 0; i < swatches.getChildCount(); i++) {
                View swatch = swatches.getChildAt(i);
                if (!swatch.isSelected()) continue;
                swatchScroll.post(() -> swatchScroll.scrollTo(
                        Math.max(0, swatch.getLeft() + swatch.getWidth() / 2 - swatchScroll.getWidth() / 2), 0));
                break;
            }
        }
        swatchScroll.post(this::placeSectionNames);
    }

    /**
     * Places the names of the sections, like the headers of a list that stick: the name of the section in
     * sight stays in the middle, the name of the next one comes in with the line before its section, and
     * pushes the one before out when it gets to it.
     */
    private void placeSectionNames() {
        int count = sectionBar.getChildCount();
        if (count == 0 || swatchScroll.getWidth() == 0) return;
        // From the row to the bar: both lie in the panel.
        int offset = swatchScroll.getLeft() + swatchScroll.getPaddingLeft() - swatchScroll.getScrollX() - sectionBar.getLeft();
        int gap = dp(6);
        for (int i = 0; i < count; i++) {
            View name = sectionBar.getChildAt(i);
            int width = name.getMeasuredWidth();
            View before = sectionDividers.get(i);
            View after = i + 1 < count ? sectionDividers.get(i + 1) : null;
            float start = before == null ? Float.NEGATIVE_INFINITY : offset + before.getRight() + gap;
            float end = after == null ? Float.POSITIVE_INFINITY : offset + after.getLeft() - gap;
            float x = (sectionBar.getWidth() - width) / 2f;
            x = Math.min(Math.max(x, start), end - width);
            name.setTranslationX(x);
            // Fades out as it leaves the panel, and in as it comes.
            float inside = Math.min(x + width, sectionBar.getWidth()) - Math.max(x, 0);
            name.setAlpha(width == 0 ? 1f : Math.max(0f, Math.min(1f, inside / width)));
            name.setVisibility(View.VISIBLE);
        }
    }

    private void fillSwatches() {
        swatches.removeAllViews();
        String strength = isStrength(effectiveStyle()) ? effectiveStyle() : Palette.TONAL_SPOT;
        // Following the system, its color is the one shown picked.
        int picked = effectiveSeed();
        sectionNames.clear();
        sectionDividers.clear();
        // One row, like the picker of the system: the colors of the wallpaper, of the devices, then the others.
        if (!wallpaperSeeds.isEmpty()) {
            section(text("fxaccent_palette_wallpaper", "Wallpaper colors"));
            for (int wallpaperSeed : wallpaperSeeds) {
                String shown = picked == wallpaperSeed ? effectiveStyle() : strength;
                SwatchView view = swatch(swatchOf(wallpaperSeed, shown), picked == wallpaperSeed);
                view.setContentDescription(String.format("#%06X", wallpaperSeed));
                view.setOnClickListener(clicked -> pickSeed(wallpaperSeed, null));
            }
        }
        if (!presets.device.isEmpty()) {
            section(text("fxaccent_palette_device", "Device colors"));
            presetSwatches(presets.device, picked);
        }
        section(text("fxaccent_palette_other", "Other colors"));
        presetSwatches(presets.other, picked);
        nameSections();
    }

    /** Puts the names of the sections in the bar, in the colors of the palette; placed once laid out. */
    private void nameSections() {
        boolean same = sectionBar.getChildCount() == sectionNames.size();
        for (int i = 0; same && i < sectionNames.size(); i++) {
            same = sectionNames.get(i).contentEquals(((TextView) sectionBar.getChildAt(i)).getText());
        }
        if (!same) {
            sectionBar.removeAllViews();
            for (String sectionName : sectionNames) {
                TextView name = label(14, false);
                name.setSingleLine(true);
                name.setText(sectionName);
                name.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                name.setVisibility(View.INVISIBLE);
                sectionBar.addView(name, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.TOP));
            }
        }
        for (int i = 0; i < sectionBar.getChildCount(); i++) {
            ((TextView) sectionBar.getChildAt(i)).setTextColor(withAlpha(colors.onSurfaceVariant, 0.7f));
        }
    }

    /** Starts a section of the row: a line after the one before, and its name for the header. */
    private void section(String name) {
        sectionDividers.add(swatches.getChildCount() > 0 ? divider() : null);
        sectionNames.add(name);
    }

    private void presetSwatches(List<Presets.Preset> list, int picked) {
        for (Presets.Preset preset : list) {
            // The picked one shows the palette Apply gives, in the strength picked for it.
            String shown = picked == preset.seed ? effectiveStyle() : preset.style;
            SwatchView view = swatch(swatchOf(preset.seed, shown), picked == preset.seed);
            view.setContentDescription(String.format("#%06X", preset.seed));
            view.setOnClickListener(clicked -> pickSeed(preset.seed, preset.style));
        }
    }

    private Swatch swatchOf(int seed, String style) {
        boolean split = Palette.MONOCHROMATIC.equals(style) || Palette.FRUIT_SALAD.equals(style);
        return split ? Swatch.split(seed, style, sdk) : Swatch.solid(seed, style, sdk);
    }

    /** The line between two sections. */
    private View divider() {
        View line = new View(this);
        line.setBackground(shape(colors.outlineVariant, dp(1)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(2), dp(24));
        params.gravity = Gravity.CENTER_VERTICAL;
        params.setMargins(dp(8), 0, dp(8), 0);
        swatches.addView(line, params);
        return line;
    }

    private SwatchView swatch(Swatch swatch, boolean selected) {
        SwatchView view = new SwatchView(this);
        view.set(swatch, selected, colors.primary);
        view.setSelected(selected);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(44), dp(44));
        params.setMargins(dp(4), 0, dp(4), 0);
        swatches.addView(view, params);
        return view;
    }

    private void fillStrengths() {
        strengths.removeAllViews();
        String current = effectiveStyle();
        for (int i = 0; i < STRENGTHS.length; i++) {
            String strength = STRENGTHS[i];
            LinearLayout option = new LinearLayout(this);
            option.setOrientation(LinearLayout.VERTICAL);
            option.setGravity(Gravity.CENTER_HORIZONTAL);
            option.setPadding(0, dp(4), 0, dp(4));
            SwatchView view = new SwatchView(this);
            boolean selected = strength.equals(current);
            view.set(Swatch.split(effectiveSeed(), strength, sdk), selected, colors.primary);
            option.addView(view, new LinearLayout.LayoutParams(dp(56), dp(56)));
            TextView name = label(13, selected);
            name.setText(text(STRENGTH_LABELS[i], STRENGTH_FALLBACKS[i]));
            name.setTextColor(selected ? colors.onSurface : colors.onSurfaceVariant);
            name.setGravity(Gravity.CENTER);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            name.setPadding(dp(2), dp(6), dp(2), 0);
            name.setAutoSizeTextTypeUniformWithConfiguration(10, 13, 1, TypedValue.COMPLEX_UNIT_SP);
            option.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            option.setBackground(ripple(shape(Color.TRANSPARENT, dp(16)), colors.onSurface));
            option.setSelected(selected);
            option.setContentDescription(name.getText());
            option.setOnClickListener(clicked -> pickStrength(strength));
            strengths.addView(option, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
    }

    private static RippleDrawable ripple(GradientDrawable content, int color) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(content.getCornerRadius());
        return new RippleDrawable(ColorStateList.valueOf(withAlpha(color, 0.12f)), content, mask);
    }

    private static int withAlpha(int color, float alpha) {
        return (Math.round(alpha * 255) << 24) | (color & 0xFFFFFF);
    }

    // endregion

    // region Colors

    /** The colors of a scheme the screen and the preview use. */
    static final class Colors {
        final int surface, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest, surfaceBright;
        final int onSurface, onSurfaceVariant, outline, outlineVariant;
        final int primary, onPrimary, primaryContainer, secondary, secondaryContainer, onSecondaryContainer, tertiary;

        Colors(DynamicScheme scheme) {
            MaterialDynamicColors roles = new MaterialDynamicColors();
            surface = roles.surface().getArgb(scheme);
            surfaceContainer = roles.surfaceContainer().getArgb(scheme);
            surfaceContainerHigh = roles.surfaceContainerHigh().getArgb(scheme);
            surfaceContainerHighest = roles.surfaceContainerHighest().getArgb(scheme);
            surfaceBright = roles.surfaceBright().getArgb(scheme);
            onSurface = roles.onSurface().getArgb(scheme);
            onSurfaceVariant = roles.onSurfaceVariant().getArgb(scheme);
            outline = roles.outline().getArgb(scheme);
            outlineVariant = roles.outlineVariant().getArgb(scheme);
            primary = roles.primary().getArgb(scheme);
            onPrimary = roles.onPrimary().getArgb(scheme);
            primaryContainer = roles.primaryContainer().getArgb(scheme);
            secondary = roles.secondary().getArgb(scheme);
            secondaryContainer = roles.secondaryContainer().getArgb(scheme);
            onSecondaryContainer = roles.onSecondaryContainer().getArgb(scheme);
            tertiary = roles.tertiary().getArgb(scheme);
        }
    }

    /** The colors of a swatch: one color, or the primary, secondary and tertiary ones. */
    static final class Swatch {
        final int top, bottomStart, bottomEnd;

        private Swatch(int top, int bottomStart, int bottomEnd) {
            this.top = top;
            this.bottomStart = bottomStart;
            this.bottomEnd = bottomEnd;
        }

        static Swatch split(int seed, String style, int sdk) {
            DynamicScheme scheme = Palette.scheme(seed, style, false, sdk);
            return new Swatch(
                    scheme.primaryPalette.tone(40), scheme.secondaryPalette.tone(80), scheme.tertiaryPalette.tone(70));
        }

        static Swatch solid(int seed, String style, int sdk) {
            int color = Palette.scheme(seed, style, false, sdk).primaryPalette.tone(50);
            return new Swatch(color, color, color);
        }
    }

    // endregion

    // region Drawing

    /** A switch of Material 3, in the colors of the palette picked. */
    static final class ToggleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean on;
        private Colors colors;

        ToggleView(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void set(boolean on, Colors colors) {
            this.on = on;
            this.colors = colors;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (colors == null) return;
            float density = getResources().getDisplayMetrics().density;
            float width = getWidth(), height = getHeight(), radius = height / 2;
            rect.set(0, 0, width, height);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(on ? colors.primary : colors.surfaceContainerHighest);
            canvas.drawRoundRect(rect, radius, radius, paint);
            if (!on) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * density);
                paint.setColor(colors.outline);
                rect.inset(density, density);
                canvas.drawRoundRect(rect, radius - density, radius - density, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            float thumb = (on ? 12 : 8) * density;
            float x = on ? width - radius : radius;
            paint.setColor(on ? colors.onPrimary : colors.outline);
            canvas.drawCircle(x, height / 2, thumb, paint);
        }
    }

    /** A round swatch, ringed when selected. */
    static final class SwatchView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private Swatch swatch;
        private boolean picked;
        private int ring;

        SwatchView(Context context) {
            super(context);
        }

        void set(Swatch swatch, boolean picked, int ring) {
            this.swatch = swatch;
            this.picked = picked;
            this.ring = ring;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (swatch == null) return;
            float size = Math.min(getWidth(), getHeight());
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float ringWidth = size * 0.05f;
            float radius = picked ? size / 2f - ringWidth * 2.2f : size / 2f - ringWidth;
            if (picked) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(ringWidth);
                paint.setColor(ring);
                canvas.drawCircle(cx, cy, size / 2f - ringWidth / 2f, paint);
            }
            paint.setStyle(Paint.Style.FILL);
            oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
            // A whole circle under the parts, so no seam shows between parts of one color.
            paint.setColor(swatch.top);
            canvas.drawCircle(cx, cy, radius, paint);
            if (swatch.bottomStart != swatch.top || swatch.bottomEnd != swatch.top) {
                paint.setColor(swatch.bottomStart);
                canvas.drawArc(oval, 0, 180, true, paint);
                if (swatch.bottomEnd != swatch.bottomStart) {
                    paint.setColor(swatch.bottomEnd);
                    canvas.drawArc(oval, 0, 90, true, paint);
                }
            }
        }
    }

    /** A sketch of Firefox's homepage in the palette: toolbar, address bar, shortcuts, cards, navigation bar. */
    static final class PreviewView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private Colors colors;

        PreviewView(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setColors(Colors colors) {
            this.colors = colors;
            invalidate();
        }

        private void round(float left, float top, float right, float bottom, float radius, int color) {
            paint.setColor(color);
            rect.set(left, top, right, bottom);
            canvas.drawRoundRect(rect, radius, radius, paint);
        }

        private Canvas canvas;

        @Override
        protected void onDraw(Canvas canvas) {
            if (colors == null) return;
            this.canvas = canvas;
            float density = getResources().getDisplayMetrics().density;
            // A phone screen of 9:19.5, as large as fits.
            float height = getHeight();
            float width = Math.min(getWidth(), height * 9f / 19.5f);
            height = Math.min(height, width * 19.5f / 9f);
            float left = (getWidth() - width) / 2f, top = (getHeight() - height) / 2f;
            float u = width / 100f; // A hundredth of the width.

            // The screen, outlined, and the toolbar at its top.
            round(left, top, left + width, top + height, 6 * u, colors.surfaceContainer);
            canvas.save();
            rect.set(left, top, left + width, top + height);
            android.graphics.Path clip = new android.graphics.Path();
            clip.addRoundRect(rect, 6 * u, 6 * u, android.graphics.Path.Direction.CW);
            canvas.clipPath(clip);
            paint.setColor(colors.surfaceContainer);
            canvas.drawRect(left, top, left + width, top + 22 * u, paint);
            canvas.restore();

            // Address bar at the top: the field, the search engine button, the menu.
            float barTop = top + 5 * u;
            round(left + 4 * u, barTop, left + width - 14 * u, barTop + 12 * u, 6 * u, colors.surfaceContainerHighest);
            round(left + 6 * u, barTop + 2 * u, left + 18 * u, barTop + 10 * u, 4 * u, colors.surfaceContainer);
            paint.setColor(colors.primary);
            canvas.drawCircle(left + 12 * u, barTop + 6 * u, 2.2f * u, paint);
            round(left + 22 * u, barTop + 5 * u, left + 60 * u, barTop + 7 * u, u, withAlpha(colors.onSurfaceVariant, 0.6f));
            for (int i = 0; i < 3; i++) {
                paint.setColor(colors.onSurfaceVariant);
                canvas.drawCircle(left + width - 7 * u, barTop + 3 * u + i * 3 * u, 0.9f * u, paint);
            }

            // Wordmark and the shortcuts.
            float y = barTop + 24 * u;
            paint.setColor(colors.primary);
            canvas.drawCircle(left + 14 * u, y + 5 * u, 5 * u, paint);
            round(left + 22 * u, y + 3 * u, left + 50 * u, y + 7 * u, 2 * u, colors.onSurface);
            y += 16 * u;
            for (int i = 0; i < 4; i++) {
                float x = left + 6 * u + i * 23 * u;
                round(x, y, x + 19 * u, y + 19 * u, 5 * u, colors.surfaceBright);
                paint.setColor(i % 2 == 0 ? colors.primary : colors.tertiary);
                canvas.drawCircle(x + 9.5f * u, y + 9.5f * u, 4 * u, paint);
                round(x + 3 * u, y + 22 * u, x + 16 * u, y + 24 * u, u, withAlpha(colors.onSurfaceVariant, 0.7f));
            }

            // Cards.
            y += 32 * u;
            for (int i = 0; i < 2; i++) {
                round(left + 4 * u, y, left + width - 4 * u, y + 30 * u, 5 * u, colors.surfaceBright);
                round(left + 8 * u, y + 5 * u, left + 30 * u, y + 25 * u, 3 * u, colors.secondaryContainer);
                round(left + 35 * u, y + 8 * u, left + width - 12 * u, y + 11 * u, u, colors.onSurface);
                round(left + 35 * u, y + 15 * u, left + width - 30 * u, y + 18 * u, u, withAlpha(colors.onSurfaceVariant, 0.7f));
                y += 35 * u;
            }

            // A button.
            if (y + 12 * u < top + height - 20 * u) {
                round(left + 25 * u, y, left + width - 25 * u, y + 10 * u, 5 * u, colors.primary);
                round(left + 38 * u, y + 4 * u, left + width - 38 * u, y + 6 * u, u, colors.onPrimary);
            }

            // Navigation bar at the bottom.
            float bottom = top + height;
            canvas.save();
            rect.set(left, top, left + width, top + height);
            android.graphics.Path screen = new android.graphics.Path();
            screen.addRoundRect(rect, 6 * u, 6 * u, android.graphics.Path.Direction.CW);
            canvas.clipPath(screen);
            paint.setColor(colors.surfaceContainer);
            canvas.drawRect(left, bottom - 14 * u, left + width, bottom, paint);
            canvas.restore();
            paint.setColor(colors.outlineVariant);
            canvas.drawRect(left, bottom - 14 * u, left + width, bottom - 14 * u + Math.max(1, density / 2), paint);
            for (int i = 0; i < 5; i++) {
                float x = left + width * (i + 0.5f) / 5f;
                if (i == 3) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(0.8f * u);
                    paint.setColor(colors.onSurfaceVariant);
                    rect.set(x - 2.5f * u, bottom - 9.5f * u, x + 2.5f * u, bottom - 4.5f * u);
                    canvas.drawRoundRect(rect, u, u, paint);
                    paint.setStyle(Paint.Style.FILL);
                } else {
                    paint.setColor(colors.onSurfaceVariant);
                    canvas.drawCircle(x, bottom - 7 * u, 1.6f * u, paint);
                }
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1, density));
            paint.setColor(colors.outlineVariant);
            rect.set(left, top, left + width, top + height);
            canvas.drawRoundRect(rect, 6 * u, 6 * u, paint);
            paint.setStyle(Paint.Style.FILL);
            this.canvas = null;
        }
    }

    // endregion
}
