package app.southstar21.extension.instagram.liquidglass;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.Window;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ColorWheelView;
import app.southstar21.extension.instagram.settings.Fluid;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.SpringSwitch;

/**
 * The glass garage: a full screen builder for the liquid glass bar, like tuning a car in a game.
 * The real bar renders on a stage at the top from a draft of the look; touching a setting makes
 * the stage point at what it changes (a caption, rulers, a close-up), dragging along a slider
 * or across the tints and builds puts that look on the stage, and once it differs from the bar
 * a line splits the stage: the bar as it is on the left, the new look on the right, moved by
 * dragging. Play runs a setting from end to end. Nothing is stored until Apply.
 */
final class GlassGarage {
    // Fixed colors: the stage's own marks, which sit on the stage's backdrop, not on the page.
    private static final int ORANGE = 0xFFFF9F0A;
    private static final int GREEN = 0xFF30D158;
    private static final int STAGE_TEXT = 0xFFF5F5F5;
    /** Small labels: the same face as the rest of the menu, in capitals. */
    private static final Typeface COND = Typeface.create("sans-serif-medium", Typeface.BOLD);
    private static final Typeface BOLD = Typeface.create("sans-serif-medium", Typeface.BOLD);
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);
    /** Quick out, soft landing, and never past the end: anything that grew past its size would be clipped. */
    private static final PathInterpolator SPRING = new PathInterpolator(0.25f, 1f, 0.35f, 1f);
    private static final long UNFOCUS_MS = 1800;
    /** The stage's selected tab: the middle one, so the line splits the selection at the start. */
    private static final int SPLIT_TAB = 2;
    /** Room on the stage above the tallest of the two bars, for the line's handle and the rulers. */
    private static final int HEADROOM_DP = 48;

    /** Each look setting's place in the garage and how it explains itself. */
    private static final class Part {
        final Setting setting;
        String lo = "", hi = "";
        /** Where the stage points: bar, topEdge, leftEnd, rightEnd, under, cap; or null. */
        String at;
        /** Rulers to draw: h, side, gap, round, tabInset, selW, selIn; or null. */
        String dims;
        boolean loupe, dim, press, grid;
        /** Only shows in this theme: true dark, false light, null both. */
        Boolean dark;
        int minSdk;
        Say say;
        String note;
        /** The name the header shows, where the setting's own reads oddly there; null for its title. */
        String name;
        /** What the line under the slider says while nothing hides it; null for the usual words. */
        String maskOk;

        Part(Setting setting) {
            this.setting = setting;
        }

        Part name(String name) {
            this.name = name;
            return this;
        }

        Part maskOk(String text) {
            this.maskOk = text;
            return this;
        }

        String title() {
            return name != null ? name : setting.title;
        }

        Part range(String lo, String hi) {
            this.lo = lo;
            this.hi = hi;
            return this;
        }

        Part at(String at) {
            this.at = at;
            return this;
        }

        Part dims(String dims) {
            this.dims = dims;
            return this;
        }

        /** Shows on a grid backdrop: its straight lines show where the glass bends them. */
        Part grid() {
            grid = true;
            return this;
        }

        Part loupe() {
            loupe = true;
            return this;
        }

        Part dim() {
            dim = true;
            return this;
        }

        Part press() {
            press = true;
            return this;
        }

        Part onlyDark(boolean dark) {
            this.dark = dark;
            return this;
        }

        Part sdk(int minSdk) {
            this.minSdk = minSdk;
            return this;
        }

        Part say(Say say) {
            this.say = say;
            return this;
        }

        Part note(String note) {
            this.note = note;
            return this;
        }

        /** Another setting that can hide this one, and how to undo that. */
        Setting maskedBy;
        Hides hides;
        String maskWhy;
        int fixValue;
        String fixLabel;

        /**
         * Notes that {@code other} hides this setting while {@code hides} holds for its value:
         * the card and the caption then say why ({@code why}, with the value for %s) and offer
         * to set it to {@code fixValue}.
         */
        Part maskedBy(Setting other, Hides hides, String why, int fixValue, String fixLabel) {
            this.maskedBy = other;
            this.hides = hides;
            this.maskWhy = why;
            this.fixValue = fixValue;
            this.fixLabel = fixLabel;
            return this;
        }
    }

    private interface Say {
        String say(int value);
    }

    private interface Hides {
        boolean hides(int value);
    }

    /** Opacity from which the material covers most of what the glass does to the backdrop. */
    private static final int OPAQUE_FROM = 60;

    /** Why {@code part} barely shows with the draft as it is, or null when nothing hides it. */
    private String masked(Part part) {
        if (part.maskedBy == null) return null;
        int v = value(part.maskedBy);
        return part.hides.hides(v) ? String.format(part.maskWhy, format(part.maskedBy, v)) : null;
    }

    private static final String[] CATEGORIES = {"Glass", "Light", "Paint", "Shape", "Select", "Motion"};
    private final List<List<Part>> parts = new ArrayList<>();

    private void defineParts() {
        List<Part> glass = new ArrayList<>(), light = new ArrayList<>(), paint = new ArrayList<>(),
                shape = new ArrayList<>(), select = new ArrayList<>(), motion = new ArrayList<>();
        glass.add(new Part(LiquidGlassNavBarPatch.BLUR_RADIUS).range("Sharp", "Frosted").at("bar").sdk(31)
                .say(x -> x <= 2 ? "Sharp: you can still read what's behind the bar."
                        : x <= 14 ? "Soft: shapes and colors show through." : "Frosted: only colors come through.")
                .maskedBy(NavbarStyle.OPACITY, o -> o >= OPAQUE_FROM + 20,
                        "Opacity %s covers most of the blur.", 50, "Lower to 50%"));
        glass.add(new Part(LiquidGlassNavBarPatch.REFRACTION).range("Flat", "Thick lens").at("leftEnd").loupe().grid().sdk(33)
                .say(x -> x < 10 ? "Flat: the rim doesn't bend anything."
                        : x < 60 ? "The rim bends what's behind it a little." : "Thick lens: the rim bends the feed strongly.")
                .note("On a grid now: watch the lines curve at the bar's rounded ends.")
                .maskedBy(NavbarStyle.OPACITY, o -> o >= OPAQUE_FROM,
                        "Opacity %s covers most of the bend.",
                        30, "Lower to 30%"));
        glass.add(new Part(NavbarStyle.OPACITY).range("Clear", "Solid").at("bar")
                .say(x -> x < 35 ? "Mostly clear glass." : x < 75 ? "Half glass, half material."
                        : "Mostly solid material, little shows through.")
                .note("From about " + OPAQUE_FROM + "%, the material hides most of Refraction, and Blur and "
                        + "Vibrancy show less."));
        glass.add(new Part(NavbarStyle.VIBRANCY).range("Muted", "Vivid").at("bar")
                .say(x -> x < 95 ? "Colors behind the bar are muted."
                        : x < 150 ? "Colors behind the bar are a little richer." : "Colors behind the bar pop.")
                .maskedBy(NavbarStyle.OPACITY, o -> o >= OPAQUE_FROM + 20,
                        "Opacity %s covers most of the colors.", 50,
                        "Lower to 50%"));

        light.add(new Part(NavbarStyle.RIM).range("None", "Bright").at("topEdge").dim()
                .say(x -> x < 30 ? "No visible outline." : x < 130 ? "A fine line traces the bar."
                        : "A bright, glowing outline."));
        light.add(new Part(NavbarStyle.EDGE_CLARITY).range("Hazy", "Clear").at("leftEnd").loupe().grid().onlyDark(true)
                .say(x -> x < 35 ? "The rim blurs what it bends." : x < 75 ? "The rim shows what it bends, softly."
                        : "The rim shows what it bends, sharply."));
        light.add(new Part(NavbarStyle.GLARE).range("None", "Strong").at("rightEnd").loupe().onlyDark(false)
                .say(x -> x < 10 ? "No glare on the ends." : x < 55 ? "A soft white sheen on the rounded ends."
                        : "Bright white glare on the rounded ends."));
        light.add(new Part(NavbarStyle.SHADOW).range("Flat", "Floating").at("under").dim()
                .say(x -> x < 15 ? "The bar sits flat on the page." : x < 60 ? "A soft shadow lifts the bar."
                        : "A deep shadow: the bar floats high."));
        light.add(new Part(LiquidGlassNavBarPatch.TILT_LIGHT).at("topEdge").dim()
                .say(x -> x != 0 ? "A glint slides along the rim as you tilt the phone."
                        : "The rim's light stays put."));

        paint.add(new Part(NavbarStyle.TINT).at("bar").dim().say(x -> x == 0 ? "Plain glass, no color mixed in."
                : "A color mixed into the whole glass: subtle in light mode, stronger in dark."));

        shape.add(new Part(NavbarStyle.HEIGHT).range("Slim", "Tall").dims("h").say(x -> "The bar is " + x + " dp tall."));
        shape.add(new Part(NavbarStyle.SIDE_MARGIN).range("Wide bar", "Narrow bar").dims("side")
                .say(x -> x + " dp between the bar and each screen edge."));
        shape.add(new Part(NavbarStyle.BOTTOM_GAP).range("Low", "High").dims("gap")
                .say(x -> "The bar sits " + x + " dp above the bottom edge."));
        shape.add(new Part(NavbarStyle.ROUNDNESS).range("Square", "Pill").dims("round")
                .say(x -> x >= 95 ? "A full pill." : x >= 50 ? "A rounded rectangle." : "Nearly square corners."));
        shape.add(new Part(NavbarStyle.TAB_INSET).range("Spread out", "Tucked in").dims("tabInset")
                .say(x -> "The outer tabs sit " + x + " dp in from the ends."));

        select.add(new Part(NavbarStyle.SELECTION_SHADE).range("Hidden", "Bold").at("cap").dim()
                .say(x -> x < 30 ? "The selected tab has almost no capsule."
                        : x < 150 ? "A grey capsule marks the selected tab." : "A bold capsule marks the selected tab."));
        select.add(new Part(NavbarStyle.SELECTION_WIDTH).range("Tight", "Wide").dims("selW")
                .say(x -> "The capsule is " + x + " dp wider than its tab."));
        select.add(new Part(NavbarStyle.SELECTION_INSET).range("Fills the bar", "Floats inside").dims("selIn")
                .say(x -> x + " dp between the capsule and the bar's top and bottom."));
        select.add(new Part(LiquidGlassNavBarPatch.GLASSY_PILL).at("cap").dim()
                .say(x -> x != 0 ? "The capsule gets a glass body: highlight, rim and shadow."
                        : "A flat capsule."));

        motion.add(new Part(LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE).name("Press style").at("cap").press()
                .say(x -> x != 0 ? "Pressed, the selection swells into a drop and the bar leans in."
                        : "Pressed, the grey capsule glides along the bar, like iOS."));
        motion.add(new Part(NavbarStyle.DROP_SIZE).range("No swell", "Big drop").at("cap").dim().press()
                .say(x -> "A pressed tab swells to " + x + "%.")
                .maskedBy(LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE, st -> st == 0,
                        "The %s style has no drop.", 1,
                        "Switch style")
                .maskOk("Shows: the southstar21 style swells into a drop."));
        motion.add(new Part(LiquidGlassNavBarPatch.GLASS_WHILE_DRAGGING).at("cap").dim().press()
                .say(x -> x != 0 ? "Under your finger the capsule turns to clear glass."
                        : "The capsule stays grey while you drag it."));
        motion.add(new Part(LiquidGlassNavBarPatch.EDGE_COLORS).range("None", "Rainbow").at("cap").dim().press().sdk(33)
                .say(x -> x < 10 ? "No colored fringe on the pressed selection."
                        : "Rainbow fringes on the pressed selection's edge."));

        parts.add(glass);
        parts.add(light);
        parts.add(paint);
        parts.add(shape);
        parts.add(select);
        parts.add(motion);
    }

    private final Activity activity;
    private final float density;
    private final Runnable onClose;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Dialog dialog;
    /** The window's content: the garage, and over it the welcome note on a first open. */
    private FrameLayout frame;
    private FrameLayout root;
    /** The garage's own page under the builds page: the scrolling list, the stage, the glass. */
    private FrameLayout column;
    /** The window's insets, kept for the pages, sheets and notes laid out over them. */
    private int insetLeft, insetTop, insetRight, insetBottom;
    private final android.graphics.RectF origin;

    /** The page's colors: the menu's look, light or dark with the system. */
    private final Fluid.Palette pal;
    private final int accent, accentInk, warn, good, bad, pageBg, cardBg, innerBg, trackColor,
            textColor, subColor, faintColor;

    /** The look being built, the look on the bar now, and the stock look; by setting key. */
    private final Map<String, Integer> draft;
    private Map<String, Integer> saved;
    private final Map<String, Integer> stock;
    private NavbarStyle draftStyle, stockStyle;
    private boolean styleStale = true;

    private NavbarPreview preview;
    private Annotations annotations;
    private LinearLayout caption;
    private TextView captionName, captionValue, captionSay;
    private TextView stamp, driveLabel, buildName, applyButton;
    private Stats stats;
    private LinearLayout partsList;
    private ScrollView partsScroll;
    private View categoryRow;
    private int category;
    private final List<Runnable> refreshers = new ArrayList<>();

    private Part focus;
    private String themeNote;
    private boolean comparing, driving, closing;
    private ValueAnimator sweep;
    private Part sweeping;
    private final Runnable unfocus = () -> setFocus(null);

    /** The value under the finger while dragging, and what it was. */
    private LinearLayout chip;
    private TextView chipValue, chipWas;

    /**
     * Your bar | New: while the draft differs from the bar the feed stops, and the stage left of a
     * line the user drags shows a picture of the stage with the bar as it is, so the two looks
     * meet on the same backdrop.
     */
    private FrameLayout stageView;
    private View stageHolder;
    private ValueAnimator stageResize;
    private Compare compare;
    /**
     * The bar as it is, live: a second stage over the first, shown left of the line, in step
     * with it (feed, tab, glide, backdrop, theme, close-up), so both looks show at once.
     */
    private NavbarPreview yourBar;
    private FrameLayout yourBarClip;
    private Map<String, Integer> savedFor;
    private NavbarStyle savedStyle;
    private boolean compareOn;
    /** Where the line is, as a fraction of the stage's width. */
    private float wipeAt = 0.5f;
    /** Whether the stage last showed the draft with no changes, i.e. the stored look. */
    private boolean cleanShown = true;

    private boolean refreshPending;
    private final Choreographer.FrameCallback refreshFrame = t -> {
        refreshPending = false;
        refresh();
    };

    private GlassGarage(Activity activity, View from, Runnable onClose) {
        this.activity = activity;
        this.density = activity.getResources().getDisplayMetrics().density;
        this.onClose = onClose;
        pal = Fluid.Palette.of(activity);
        boolean dark = pal.dark;
        accent = pal.accent;
        // The accent as text: a lighter tint on dark cards, where the accent itself reads dim.
        accentInk = pal.accentInk;
        warn = pal.warn;
        good = dark ? GREEN : 0xFF1E9E4A;
        bad = pal.danger;
        pageBg = pal.bg;
        cardBg = pal.card;
        // Fields, groups and small buttons inside a card or a sheet.
        innerBg = dark ? pal.track : pal.bg;
        trackColor = pal.track;
        textColor = pal.text;
        subColor = pal.sub;
        faintColor = dark ? 0xFF74747E : 0xFF8C8C96;
        if (from != null && from.isAttachedToWindow()) {
            int[] at = new int[2];
            from.getLocationOnScreen(at);
            origin = new RectF(at[0], at[1], at[0] + from.getWidth(), at[1] + from.getHeight());
        } else {
            origin = null;
        }
        saved = NavbarStyle.storedValues();
        draft = new HashMap<>(saved);
        stock = NavbarStyle.defaultValues();
        defineParts();
    }

    /**
     * Opens the garage, growing out of {@code from} (the card that opens it).
     *
     * @param onClose runs once it's closed, e.g. to rebuild the page under it
     */
    static void open(Activity activity, View from, Runnable onClose) {
        open(activity, from, onClose, null);
    }

    /** Like {@link #open(Activity, View, Runnable)}, with {@code onClosing} run as it starts to close. */
    static void openWithClosing(Activity activity, View from, Runnable onClosing, Runnable onClose) {
        GlassGarage garage = new GlassGarage(activity, from, onClose);
        garage.onClosing = onClosing;
        garage.show();
    }

    private Runnable onClosing;

    /** Opens the garage with a build in it as the draft, e.g. a community theme to try. */
    static void openWithBuild(Activity activity, String name, String code, Runnable onClose) {
        Map<String, Integer> values;
        try {
            values = BuildCode.decode(code);
        } catch (BuildCode.BadCode e) {
            return;
        }
        GlassGarage garage = new GlassGarage(activity, null, onClose);
        garage.show();
        garage.handler.postDelayed(() -> garage.loadBuild(name, BuildCode.encode(values), garage.loadable(values)), 420);
    }

    /** Opens the garage on {@code focus}: its category, scrolled to it and pointed at on the stage. */
    static void open(Activity activity, View from, Runnable onClose, Setting focus) {
        GlassGarage garage = new GlassGarage(activity, from, onClose);
        garage.show();
        if (focus != null) garage.handler.postDelayed(() -> garage.reveal(focus), 420);
    }

    private void reveal(Setting setting) {
        for (int c = 0; c < parts.size(); c++) {
            List<Part> list = parts.get(c);
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).setting != setting) continue;
                Part part = list.get(i);
                int index = i;
                categorySeg.setChosen(c, true);
                showCategory(c);
                partsList.post(() -> {
                    View card = partsList.getChildAt(index);
                    if (card == null) return;
                    int y = partsList.getTop() + card.getTop() - stageCover() - dp(12);
                    partsScroll.smoothScrollTo(0, Math.max(0, y));
                    setFocus(part);
                    releaseFocus();
                    flash(card);
                });
                return;
            }
        }
    }

    /** Lights up {@code card} (a setting in the Tune card) for a moment, so the eye finds it. */
    private void flash(View card) {
        android.graphics.drawable.Drawable before = card.getBackground();
        GradientDrawable lit = round((accent & 0x00FFFFFF) | 0x1F000000, dp(18));
        lit.setStroke(dp(2), accent);
        card.setBackground(lit);
        handler.postDelayed(() -> card.setBackground(before), 1600);
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    // region Looks

    /** What the stage shows: the draft, or the stock look while held. Always the glass. */
    private NavbarStyle stageStyle() {
        if (styleStale) {
            draftStyle = look(draft);
            styleStale = false;
        }
        if (comparing) {
            if (stockStyle == null) stockStyle = look(stock);
            return stockStyle;
        }
        return draftStyle;
    }

    /** The look stored on the bar, for the picture left of the line. */
    private NavbarStyle savedStyle() {
        if (savedFor != saved) {
            savedFor = saved;
            savedStyle = look(saved);
        }
        return savedStyle;
    }

    private static NavbarStyle look(Map<String, Integer> values) {
        Map<String, Integer> map = new HashMap<>(values);
        map.put(LiquidGlassNavBarPatch.SOLID.key, 0);
        map.put(LiquidGlassNavBarPatch.HAPTICS.key, 0);
        return NavbarStyle.withOverrides(map);
    }

    private int value(Setting setting) {
        Integer v = draft.get(setting.key);
        return v != null ? v : 0;
    }

    private void set(Setting setting, int value) {
        Integer old = draft.get(setting.key);
        if (old != null && old == value) return;
        draft.put(setting.key, value);
        changed();
    }

    private void setAll(Map<String, Integer> values) {
        // A build leaves the Custom tint's color alone.
        String customKey = NavbarStyle.TINT.customKey();
        Integer custom = draft.get(customKey);
        draft.clear();
        draft.putAll(values);
        if (custom != null && !values.containsKey(customKey)) draft.put(customKey, custom);
        changed();
    }

    /** Marks the draft changed; the page catches up once, on the next frame, however many changes come. */
    private void changed() {
        styleStale = true;
        syncWipe();
        if (refreshPending) return;
        refreshPending = true;
        Choreographer.getInstance().postFrameCallback(refreshFrame);
    }

    private int changes() {
        int count = 0;
        for (Map.Entry<String, Integer> e : draft.entrySet()) {
            if (!e.getValue().equals(saved.get(e.getKey()))) count++;
        }
        return count;
    }

    private String format(Setting setting, int v) {
        if (setting instanceof IntSetting) {
            String unit = ((IntSetting) setting).unit;
            return v + ("%".equals(unit) ? "%" : " " + unit);
        }
        if (setting instanceof ChoiceSetting) return ((ChoiceSetting) setting).labels[Math.max(0,
                Math.min(((ChoiceSetting) setting).labels.length - 1, v))];
        if (setting == LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE) return v != 0 ? "southstar21" : "iOS";
        return v != 0 ? "On" : "Off";
    }

    // endregion

    // region Window

    /** The row of round buttons at the top, under the status bar. */
    private static final int TOP_ROW_DP = 56;
    /** The page's color around the stage, above and below it, while it's docked under the top. */
    private static final int DOCK_TOP_DP = 8, DOCK_BOTTOM_DP = 10;
    /** The floating bar's height with its margins, which the list leaves room for at its end. */
    private static final int BAR_ROOM_DP = 100;

    /** The list's start, where the stage sits in it, and the room at its end (see {@link #fitTail}). */
    private View topSpace, stageSlot, tail;
    private LinearLayout content;
    /** The page's color over the band and a short fade under the stage, while the stage is docked. */
    private View dockCap, dockFade;
    /** A short fade under the cap while the stage scrolls with the page; the stage covers it once docked. */
    private View capFade;
    private FrameLayout topRow;
    private View actionBar;

    private void show() {
        dialog = new Dialog(activity, pal.dark ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar) {
            @Override
            public void onBackPressed() {
                if (buildsPage != null) closeBuilds();
                else if (welcome != null) dismissWelcome();
                else requestClose();
            }

            // A touch anywhere but the value being typed finishes typing it.
            @Override
            public boolean dispatchTouchEvent(android.view.MotionEvent ev) {
                stir();
                View typing = getCurrentFocus();
                if (ev.getActionMasked() == android.view.MotionEvent.ACTION_DOWN && typing instanceof android.widget.EditText) {
                    int[] at = new int[2];
                    typing.getLocationOnScreen(at);
                    float x = ev.getRawX(), y = ev.getRawY();
                    if (x < at[0] || x > at[0] + typing.getWidth() || y < at[1] || y > at[1] + typing.getHeight()) {
                        typing.clearFocus();
                    }
                }
                return super.dispatchTouchEvent(ev);
            }
        };
        root = new FrameLayout(activity);
        root.setBackgroundColor(pageBg);
        // Holds focus itself, so a typed value letting go of it doesn't hand it to the next one.
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        // Focused out of touch mode (a hardware key), Android would grey the whole page.
        if (Build.VERSION.SDK_INT >= 26) root.setDefaultFocusHighlightEnabled(false);
        column = new FrameLayout(activity);
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // The page scrolls under a glass band at the top and a floating bar at the bottom. The
        // stage scrolls with it until it reaches the top, then stays there, docked under the
        // round buttons, so whatever you tune further down shows on it.
        partsScroll = new ScrollView(activity);
        partsScroll.setVerticalScrollBarEnabled(false);
        partsScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        topSpace = new View(activity);
        content.addView(topSpace, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(TOP_ROW_DP)));
        content.addView(titleBlock());
        stageSlot = new View(activity);
        content.addView(stageSlot, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dockHeight()));
        content.addView(stageControls());
        content.addView(Fluid.heading(activity, "Styles", pal));
        content.addView(presets());
        stats = new Stats();
        FrameLayout statsCard = new FrameLayout(activity);
        statsCard.setBackground(Fluid.card(activity, pal, 24));
        statsCard.setPadding(dp(18), dp(14), dp(18), dp(12));
        statsCard.addView(stats, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(24)));
        LinearLayout.LayoutParams statsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        statsLp.setMargins(dp(16), dp(16), dp(16), 0);
        content.addView(statsCard, statsLp);
        content.addView(Fluid.heading(activity, "Tune", pal));
        categoryRow = categories();
        content.addView(categoryRow);
        // One card for the category's settings.
        partsList = new LinearLayout(activity);
        partsList.setOrientation(LinearLayout.VERTICAL);
        partsList.setBackground(Fluid.card(activity, pal, 24));
        partsList.setPadding(0, dp(6), 0, dp(6));
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.setMargins(dp(16), dp(12), dp(16), 0);
        content.addView(partsList, listLp);
        footnote = Fluid.text(activity, "", 13, subColor, Typeface.DEFAULT);
        footnote.setLineSpacing(0, 1.2f);
        footnote.setPadding(dp(32), dp(12), dp(32), 0);
        content.addView(footnote);
        TextView hint = Fluid.text(activity, "Touch any setting and the stage points at what it changes. Once your "
                + "build differs from your bar, a line splits the stage: your bar on the left, the new look on the "
                + "right. Drag it across to compare. Play runs a setting from end to end.", 12, faintColor,
                Typeface.DEFAULT);
        hint.setLineSpacing(0, 1.2f);
        hint.setPadding(dp(32), dp(10), dp(32), 0);
        content.addView(hint);
        tail = new View(activity);
        content.addView(tail, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BAR_ROOM_DP)));
        partsScroll.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(partsScroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // Tall enough that the category row can always scroll up under the docked stage, so
        // switching to a short category doesn't drop the page.
        partsScroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> partsScroll.post(this::fitTail));

        stageHolder = stage();
        updateThemeButton();
        column.addView(stageHolder, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dockHeight(),
                Gravity.TOP));
        // Under the docked stage, the list fades in rather than starting at a hard edge.
        dockFade = new View(activity);
        dockFade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{pageBg, pageBg & 0x00FFFFFF}));
        dockFade.setAlpha(0f);
        column.addView(dockFade, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(16),
                Gravity.TOP));
        partsScroll.setOnScrollChangeListener((v, x, y, ox, oy) -> {
            placeStage();
            // Room held after a category switch goes as it scrolls out of sight.
            if (y < oy) fitTail();
        });
        stageSlot.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> placeStage());

        header();
        actionBar = buttons();
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        barLp.setMargins(dp(16), 0, dp(16), dp(18));
        column.addView(actionBar, barLp);

        chip = buildChip();
        root.addView(chip, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        chip.setVisibility(View.GONE);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            applyInsets(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });

        frame = new FrameLayout(activity);
        frame.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        dialog.setContentView(frame);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setWindowAnimations(0);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | (pal.dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
            // Typing a value: the page shrinks above the keyboard, the stage stays where it is.
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        dialog.setOnDismissListener(d -> {
            uncoverMenu();
            stopSweep();
            endCompare();
            if (stageResize != null) stageResize.cancel();
            Choreographer.getInstance().removeFrameCallback(refreshFrame);
            handler.removeCallbacksAndMessages(null);
            if (onClose != null) onClose.run();
        });
        showCategory(0);
        refresh();
        root.setAlpha(0f);
        dialog.show();
        root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                root.getViewTreeObserver().removeOnPreDrawListener(this);
                // The middle tab, so the line splits the selection.
                preview.selectTab(SPLIT_TAB);
                animateOpen(true, () -> {
                    // Grown over the whole screen: the stages under it pause.
                    if (!closing && covered == null) covered = NavbarPreview.cover(root);
                    presetStrip.build();
                    handler.postDelayed(GlassGarage.this::maybeWelcome, 450);
                });
                return true;
            }
        });
    }

    /** Lays the page out around the status bar, the navigation bar and the keyboard. */
    private void applyInsets(int left, int top, int right, int bottom) {
        insetLeft = left;
        insetTop = top;
        insetRight = right;
        insetBottom = bottom;
        column.setPadding(left, 0, right, bottom);
        ViewGroup.LayoutParams spaceLp = topSpace.getLayoutParams();
        spaceLp.height = top + dp(TOP_ROW_DP);
        topSpace.setLayoutParams(spaceLp);
        // Down to where the docked stage's card starts.
        ViewGroup.LayoutParams capLp = dockCap.getLayoutParams();
        capLp.height = top + dp(TOP_ROW_DP);
        dockCap.setLayoutParams(capLp);
        FrameLayout.LayoutParams capFadeLp = (FrameLayout.LayoutParams) capFade.getLayoutParams();
        capFadeLp.topMargin = top + dp(TOP_ROW_DP);
        capFade.setLayoutParams(capFadeLp);
        FrameLayout.LayoutParams rowLp = (FrameLayout.LayoutParams) topRow.getLayoutParams();
        rowLp.topMargin = top;
        topRow.setLayoutParams(rowLp);
        FrameLayout.LayoutParams holderLp = (FrameLayout.LayoutParams) captionHolder.getLayoutParams();
        holderLp.topMargin = top - dp(CAPTION_SPILL_DP);
        captionHolder.setLayoutParams(holderLp);
        // The keyboard is up: the bar would only hide the value being typed.
        actionBar.setVisibility(bottom > dp(160) ? View.INVISIBLE : View.VISIBLE);
        if (buildsPage != null) {
            View col = buildsPage.getChildAt(0);
            col.setPadding(left, top, right, bottom);
        }
        placeStage();
    }

    /** Where the stage docks: right under the round buttons. */
    private int pinnedStageY() {
        return insetTop + dp(TOP_ROW_DP - DOCK_TOP_DP);
    }

    /** How much of the page the docked stage covers from the top. */
    private int stageCover() {
        return pinnedStageY() + (stageHolder != null ? stageHolder.getHeight() : dockHeight());
    }

    private int dockHeight() {
        return stageHeight() + dp(DOCK_TOP_DP + DOCK_BOTTOM_DP);
    }

    /** Puts the stage over its place in the list, or docked at the top once that's scrolled past. */
    private void placeStage() {
        if (stageHolder == null || stageSlot == null) return;
        float free = stageSlot.getTop() - partsScroll.getScrollY();
        float y = Math.max(pinnedStageY(), free);
        if (stageHolder.getTranslationY() != y) stageHolder.setTranslationY(y);
        // Docked: a fade under the stage, eased in over the last stretch before it docks; the
        // fade under the top's own edge hands over to it, as the stage then covers that edge.
        float docked = Math.max(0f, Math.min(1f, 1f - (free - pinnedStageY()) / dp(24)));
        if (dockFade != null && dockFade.getAlpha() != docked) {
            dockFade.setAlpha(docked);
            capFade.setAlpha(1f - docked);
        }
        if (dockFade != null) {
            float under = y + (stageHolder.getHeight() > 0 ? stageHolder.getHeight() : dockHeight());
            if (dockFade.getTranslationY() != under) dockFade.setTranslationY(under);
        }
    }

    /** Sizes the room at the list's end so the category row can scroll up to the docked stage. */
    private void fitTail() {
        int viewport = partsScroll.getHeight();
        if (viewport == 0 || tail == null || categoryRow == null) return;
        ViewGroup.LayoutParams lp = tail.getLayoutParams();
        int below = content.getHeight() - lp.height - categoryRow.getTop();
        int want = Math.max(dp(BAR_ROOM_DP), viewport - stageCover() - below);
        // Never so short that the page ends above where it's scrolled to: it would jump.
        want = Math.max(want, partsScroll.getScrollY() + viewport - (content.getHeight() - lp.height));
        if (lp.height == want) return;
        lp.height = want;
        tail.setLayoutParams(lp);
    }

    private static final PathInterpolator BOUNCE = new PathInterpolator(0.25f, 1f, 0.35f, 1f);

    /** Grows the garage out of the card that opened it, or shrinks it back in. */
    private void animateOpen(boolean open, Runnable end) {
        float w = root.getWidth(), h = root.getHeight();
        RectF from = new RectF();
        if (origin != null && w > 0) {
            int[] at = new int[2];
            ((View) root.getParent()).getLocationOnScreen(at);
            from.set(origin);
            from.offset(-at[0], -at[1]);
        } else {
            from.set(w * 0.1f, h * 0.3f, w * 0.9f, h * 0.6f);
        }
        ValueAnimator animator = ValueAnimator.ofFloat(open ? 0f : 1f, open ? 1f : 0f);
        animator.setDuration(open ? 480 : 380);
        animator.setInterpolator(open ? BOUNCE : EASE);
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            float left = from.left + (0 - from.left) * f, top = from.top + (0 - from.top) * f;
            float right = from.right + (w - from.right) * f, bottom = from.bottom + (h - from.bottom) * f;
            float scale = (right - left) / w;
            float clipH = (bottom - top) / Math.max(0.01f, scale);
            float radius = (20 * density + (38 - 20) * density * Math.min(1f, f)) * (f > 0.9f ? Math.max(0f, (1f - f) / 0.1f) : 1f);
            root.setPivotX(0);
            root.setPivotY(0);
            root.setScaleX(scale);
            root.setScaleY(scale);
            root.setTranslationX(left);
            root.setTranslationY(top);
            root.setAlpha(Math.min(1f, Math.max(0f, f / 0.2f)));
            boolean full = f >= 1f;
            root.setClipToOutline(!full);
            int clip = Math.round(Math.min(h, clipH));
            float r = radius / Math.max(0.01f, scale);
            root.setOutlineProvider(full ? ViewOutlineProvider.BACKGROUND : new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), clip, r);
                }
            });
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (end != null) end.run();
            }
        });
        animator.start();
    }

    // region Welcome

    private static final String PREFERENCES = "southstar21_garage";
    private static final String WELCOMED = "welcomed";
    private View welcome, welcomeVeil;
    private ValueAnimator welcomeBlur;

    /** On the first open only: a note from me over the garage, blurred behind it. */
    private void maybeWelcome() {
        if (closing || welcome != null) return;
        android.content.SharedPreferences prefs = activity.getSharedPreferences(PREFERENCES, android.content.Context.MODE_PRIVATE);
        if (prefs.getBoolean(WELCOMED, false)) return;
        prefs.edit().putBoolean(WELCOMED, true).apply();
        showWelcome();
    }

    private void showWelcome() {
        View veil = new View(activity);
        veil.setBackgroundColor(pal.scrim);
        veil.setAlpha(0f);
        veil.setOnClickListener(v -> dismissWelcome());
        veil.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        frame.addView(veil, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        veil.animate().alpha(1f).setDuration(360).start();
        welcomeVeil = veil;
        blurGarage(true);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(activity, pal, 30));
        card.setElevation(dp(24));
        card.setPadding(dp(22), dp(22), dp(22), dp(18));
        card.setClickable(true);

        LinearLayout from = new LinearLayout(activity);
        from.setGravity(Gravity.CENTER_VERTICAL);
        from.addView(text("A note from", 13, subColor, false));
        View logo = new View(activity);
        logo.setBackground(new app.southstar21.extension.instagram.settings.Logo(pal.dark));
        logo.setContentDescription("southstar21");
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(146), dp(20));
        logoLp.leftMargin = dp(4);
        from.addView(logo, logoLp);
        card.addView(from);

        TextView title = Fluid.text(activity, "Thanks for downloading my patch!", 24, textColor, Fluid.BOLD);
        title.setLetterSpacing(-0.01f);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(8);
        card.addView(title, titleLp);

        TextView body = text("This version brings the Glass garage, a new way to customize the navigation bar. "
                + "Here's what you can do:", 15, textColor, false);
        body.setLineSpacing(0f, 1.12f);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLp.topMargin = dp(12);
        card.addView(body, bodyLp);

        String[][] features = {
                {"A live stage", "Your real bar at the top, changing as you drag. Touch a setting and the stage "
                        + "points at what it does."},
                {"Your bar | New", "Drag the line across the stage to compare your bar with the new look."},
                {"Builds", "Start from iOS, Clear, Frosted, Bold, Minimal or Neon and tweak from there."},
                {"Help where it hides", "If one setting covers another, the garage tells you and fixes it in a tap."},
        };
        int[] colors = {accent, 0xFF5E5CE6, ORANGE, GREEN};
        List<View> rows = new ArrayList<>();
        for (int i = 0; i < features.length; i++) {
            LinearLayout row = new LinearLayout(activity);
            // The tile's top lines up with the title, as in a list of what's new on iOS.
            row.setGravity(Gravity.TOP);
            row.addView(new FeatureIcon(i, colors[i]), new LinearLayout.LayoutParams(dp(40), dp(40)));
            LinearLayout words = new LinearLayout(activity);
            words.setOrientation(LinearLayout.VERTICAL);
            TextView name = text(features[i][0], 15, textColor, true);
            name.setIncludeFontPadding(false);
            words.addView(name);
            TextView say = text(features[i][1], 13, subColor, false);
            say.setLineSpacing(dp(1), 1f);
            say.setIncludeFontPadding(false);
            say.setPadding(0, dp(3), 0, 0);
            words.addView(say);
            LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            wordsLp.leftMargin = dp(14);
            row.addView(words, wordsLp);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(i == 0 ? 18 : 14);
            card.addView(row, rowLp);
            rows.add(row);
        }

        TextView foot = text("Nothing changes on your bar until you press Apply.", 13, subColor, false);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        footLp.topMargin = dp(16);
        card.addView(foot, footLp);

        TextView go = Fluid.button(activity, pal, "Let's tune! \u2764\uFE0F", true, this::dismissWelcome);
        LinearLayout.LayoutParams goLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        goLp.topMargin = dp(16);
        card.addView(go, goLp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.setMargins(dp(12), 0, dp(12), insetBottom + dp(16));
        frame.addView(card, lp);
        welcome = card;

        card.setAlpha(0f);
        card.setTranslationY(dp(40));
        card.setScaleX(0.92f);
        card.setScaleY(0.92f);
        card.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f).setDuration(560)
                .setInterpolator(BOUNCE).start();
        for (int i = 0; i < rows.size(); i++) {
            View row = rows.get(i);
            row.setAlpha(0f);
            row.setTranslationX(-dp(10));
            row.animate().alpha(1f).translationX(0f).setStartDelay(260 + i * 70L).setDuration(380)
                    .setInterpolator(BOUNCE).start();
        }
        card.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_FOCUSED);
        go.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    private void dismissWelcome() {
        View card = welcome, veil = welcomeVeil;
        if (card == null) return;
        welcome = null;
        welcomeVeil = null;
        card.animate().cancel();
        card.animate().alpha(0f).translationY(dp(16)).scaleX(0.96f).scaleY(0.96f).setDuration(220)
                .setInterpolator(EASE).withEndAction(() -> frame.removeView(card)).start();
        if (veil != null) veil.animate().alpha(0f).setDuration(260).withEndAction(() -> frame.removeView(veil)).start();
        blurGarage(false);
    }

    /** Blurs the garage behind the welcome note (Android 12+), or brings it back. */
    private void blurGarage(boolean on) {
        if (Build.VERSION.SDK_INT < 31) return;
        if (welcomeBlur != null) welcomeBlur.cancel();
        float max = 22 * density;
        ValueAnimator a = ValueAnimator.ofFloat(on ? 0f : 1f, on ? 1f : 0f);
        a.setDuration(on ? 380 : 260);
        a.setInterpolator(EASE);
        a.addUpdateListener(v -> {
            float r = max * (float) v.getAnimatedValue();
            root.setRenderEffect(r < 0.5f ? null
                    : android.graphics.RenderEffect.createBlurEffect(r, r, android.graphics.Shader.TileMode.CLAMP));
        });
        welcomeBlur = a;
        a.start();
    }

    /** A colored tile with a small line icon for each thing the welcome note lists. */
    private final class FeatureIcon extends View {
        private final int kind, color;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        FeatureIcon(int kind, int color) {
            super(activity);
            this.kind = kind;
            this.color = color;
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
            ink.setColor(Color.WHITE);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            fill.setColor(color);
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, 12 * density, 12 * density, fill);
            // Drawn on a 24 unit grid, 22dp across, in the middle of the tile.
            float u = 22 * density / 24f;
            canvas.save();
            canvas.translate((w - 24 * u) / 2f, (h - 24 * u) / 2f);
            canvas.scale(u, u);
            ink.setStrokeWidth(2f);
            path.reset();
            switch (kind) {
                case 0: { // sliders being tuned
                    float[] ys = {6, 12, 18}, xs = {15, 8, 13};
                    for (int i = 0; i < 3; i++) {
                        canvas.drawLine(4, ys[i], 20, ys[i], ink);
                        fill.setColor(color);
                        canvas.drawCircle(xs[i], ys[i], 2.6f, fill);
                        canvas.drawCircle(xs[i], ys[i], 2.6f, ink);
                    }
                    break;
                }
                case 1: // the line with its handle's arrows
                    path.moveTo(12, 3);
                    path.lineTo(12, 21);
                    path.moveTo(7.5f, 8);
                    path.lineTo(3.5f, 12);
                    path.lineTo(7.5f, 16);
                    path.moveTo(16.5f, 8);
                    path.lineTo(20.5f, 12);
                    path.lineTo(16.5f, 16);
                    canvas.drawPath(path, ink);
                    break;
                case 2: // four builds
                    for (int i = 0; i < 4; i++) {
                        float x = i % 2 == 0 ? 3.5f : 13.5f, y = i < 2 ? 3.5f : 13.5f;
                        rect.set(x, y, x + 7, y + 7);
                        canvas.drawRoundRect(rect, 2f, 2f, ink);
                    }
                    break;
                default: // a warning sign
                    path.moveTo(12, 3.5f);
                    path.lineTo(21, 19.5f);
                    path.lineTo(3, 19.5f);
                    path.close();
                    canvas.drawPath(path, ink);
                    canvas.drawLine(12, 9.5f, 12, 13.5f, ink);
                    canvas.drawPoint(12, 16.5f, ink);
                    break;
            }
            canvas.restore();
        }
    }

    // endregion

    private void close() {
        if (closing) return;
        closing = true;
        preview.carryOut();
        // What's under the garage shows again as it shrinks away.
        uncoverMenu();
        if (onClosing != null) onClosing.run();
        stopSweep();
        hideChip();
        endCompare();
        animateOpen(false, () -> {
            if (dialog.isShowing()) dialog.dismiss();
        });
    }

    /** The stages under the garage, paused while it covers them (see NavbarPreview#cover). */
    private Object covered;

    private void uncoverMenu() {
        if (covered == null) return;
        NavbarPreview.uncover(covered);
        covered = null;
    }

    /**
     * While the line shows and nothing happens for this long (no touch, no change, nothing
     * played or glided), both stages hold still: two stills cost nothing, two live stages run
     * the glass twice every frame.
     */
    private static final long IDLE_HOLD_MS = 3000;
    private boolean idleHeld;
    private final Runnable idleHold = new Runnable() {
        @Override
        public void run() {
            if (!compareOn || closing) return;
            if (comparing || driving || sweeping != null || (focus != null && focus.press)) {
                // Still going: look again a little later.
                handler.postDelayed(this, 500);
                return;
            }
            idleHeld = true;
            preview.hold();
        }
    };

    /** Something happened: the stages go on if they had settled, and settle again after a while. */
    private void stir() {
        handler.removeCallbacks(idleHold);
        if (idleHeld) {
            idleHeld = false;
            preview.letGo();
        }
        if (compareOn && !closing) handler.postDelayed(idleHold, IDLE_HOLD_MS);
    }

    /** Closes, first asking what to do with changes that aren't on the bar yet. */
    private void requestClose() {
        int count = changes();
        if (count == 0) {
            close();
            return;
        }
        LinearLayout card = openSheet("Apply your build?", false);
        card.addView(sheetText(count == 1 ? "You changed 1 setting that isn't on your bar yet."
                : "You changed " + count + " settings that aren't on your bar yet."));
        TextView applyNow = sheetButton("Apply", true);
        applyNow.setOnClickListener(v -> {
            closeSheet();
            apply();
            close();
        });
        LinearLayout.LayoutParams applyLp = below(18);
        applyLp.height = dp(52);
        card.addView(applyNow, applyLp);
        TextView discard = sheetButton("Discard", false);
        discard.setTextColor(bad);
        discard.setOnClickListener(v -> {
            closeSheet();
            close();
        });
        TextView keep = sheetButton("Keep tuning", false);
        keep.setOnClickListener(v -> closeSheet());
        card.addView(sheetButtons(discard, keep), below(10));
    }

    // endregion

    // region Header and stage

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(activity);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Fluid.BOLD);
        return t;
    }

    private TextView cond(String s, float sp, int color) {
        // A small label in sentence case, like the menu's headings.
        TextView t = text(s, sp + 1, color, false);
        t.setTypeface(Fluid.MEDIUM);
        return t;
    }

    private static GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    /** The menu's elastic press: squeezes a little while held, springs back when let go. */
    private View pressable(View view) {
        Fluid.press(view);
        return view;
    }

    /**
     * A round button like the menu's, for the top of a page, with one of the garage's glyphs.
     * {@code solid}: a card colored one, for a page with no glass under it.
     */
    private View roundGlyph(String glyph, String description, boolean solid, Runnable action) {
        FrameLayout b = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(solid ? cardBg : pal.glassFill);
        bg.setStroke(Math.max(1, dp(1)), solid ? pal.rim : pal.glassRim);
        b.setBackground(bg);
        b.addView(new Glyph(glyph, pal.icon), new FrameLayout.LayoutParams(dp(21), dp(21), Gravity.CENTER));
        b.setContentDescription(description);
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
        Fluid.press(b, 0.9f, 0.84f);
        return b;
    }

    /** A card colored round button for the builds page, which has no glass at its top. */
    private View solidRound(Fluid.Icon icon, String description, Runnable action) {
        View b = Fluid.roundButton(activity, pal, icon, description, action);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(cardBg);
        bg.setStroke(Math.max(1, dp(1)), pal.rim);
        b.setBackground(bg);
        b.setElevation(dp(1));
        return b;
    }

    /** The big title and, under it, the draft's name and how far it is from the bar. */
    private View titleBlock() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(2), dp(24), dp(4));
        TextView title = Fluid.title(activity, "Glass garage", pal);
        // The welcome note again, for anyone who skipped it.
        title.setOnClickListener(v -> {
            if (welcome == null) showWelcome();
        });
        title.setContentDescription("Glass garage. Shows what's new.");
        pressable(title);
        box.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        buildName = Fluid.text(activity, "My build", 14, subColor, Typeface.DEFAULT);
        buildName.setPadding(0, dp(6), 0, 0);
        box.addView(buildName);
        return box;
    }

    /**
     * The top: a strip in the page's color with the round buttons on it, back on the left; share, builds and
     * reset on the right. While a setting is touched its caption takes the right side's place.
     */
    private void header() {
        // The top in the page's own color, no glass: the page slides under it and out of sight.
        dockCap = new View(activity);
        dockCap.setBackgroundColor(pageBg);
        column.addView(dockCap, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(TOP_ROW_DP), Gravity.TOP));
        capFade = new View(activity);
        capFade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{pageBg, pageBg & 0x00FFFFFF}));
        column.addView(capFade, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(12),
                Gravity.TOP));

        FrameLayout row = new FrameLayout(activity);
        row.setPadding(dp(14), 0, dp(14), 0);
        // Back to the page the garage opened from, as on every page of the menu.
        View back = Fluid.roundButton(activity, pal, Fluid.Icon.BACK,
                "Back to " + LiquidGlassNavBarPatch.SETTINGS.title, this::requestClose);
        row.addView(back, new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));
        headerBack = back;

        LinearLayout tools = new LinearLayout(activity);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        // Share what's on the stage, saved or not: the way to share that's always in reach.
        tools.addView(roundGlyph("share", "Share this build", false,
                () -> openShare(draftName(), BuildCode.encode(draft), new HashMap<>(draft))),
                new LinearLayout.LayoutParams(dp(44), dp(44)));
        LinearLayout.LayoutParams buildsLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        buildsLp.leftMargin = dp(8);
        tools.addView(Fluid.roundButton(activity, pal, Fluid.Icon.BUILDS, "My builds: save, load and share",
                this::openBuilds), buildsLp);
        resetButton = Fluid.roundButton(activity, pal, Fluid.Icon.RESET, "Undo all changes, back to your bar",
                this::resetDraft);
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        resetLp.leftMargin = dp(8);
        tools.addView(resetButton, resetLp);
        row.addView(tools, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44),
                Gravity.END | Gravity.CENTER_VERTICAL));
        headerShare = tools;

        // What the touched setting does, in words: the stage is only as tall as the bar, with no
        // room for it.
        caption = new LinearLayout(activity);
        caption.setOrientation(LinearLayout.VERTICAL);
        caption.setGravity(Gravity.CENTER_HORIZONTAL);
        // A pill of its own, as wide as its words, in the middle of the screen.
        caption.setBackground(Fluid.card(activity, pal, 26));
        // Snug, so two lines of words fit the top row and never reach up over the status bar.
        caption.setPadding(dp(16), dp(3), dp(16), dp(4));
        LinearLayout top = new LinearLayout(activity);
        top.setGravity(Gravity.CENTER);
        captionName = text("", 15, accentInk, true);
        top.addView(captionName);
        captionValue = text("", 15, textColor, true);
        captionValue.setPadding(dp(8), 0, 0, 0);
        top.addView(captionValue);
        caption.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        captionSay = text("", 12, subColor, false);
        captionSay.setMaxLines(2);
        captionSay.setEllipsize(TextUtils.TruncateAt.END);
        captionSay.setLineSpacing(0f, 0.92f);
        captionSay.setGravity(Gravity.CENTER_HORIZONTAL);
        caption.addView(captionSay, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        caption.setVisibility(View.GONE);
        // The whole row is its room (the buttons make way while it shows), in the middle. It
        // sits a fixed gap above the stage and grows upward, so a second line never presses
        // onto the stage.
        FrameLayout.LayoutParams capLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        capLp.setMargins(dp(16), 0, dp(16), dp(CAPTION_GAP_DP));
        captionHolder = new FrameLayout(activity);
        captionHolder.addView(caption, capLp);

        topRow = row;
        column.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(TOP_ROW_DP),
                Gravity.TOP));
        column.addView(captionHolder, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(TOP_ROW_DP + CAPTION_SPILL_DP), Gravity.TOP));
    }

    /** How far the caption may reach above the top row: none, the status bar stays clear. */
    private static final int CAPTION_SPILL_DP = 0;
    /** The caption's gap above the stage. */
    private static final int CAPTION_GAP_DP = 4;
    private FrameLayout captionHolder;
    private View headerBack;

    /** The top's share, builds and reset buttons: they make way while a caption shows. */
    private View headerShare;
    private View resetButton;

    /** Takes the draft back to the look on the bar, with a few seconds to undo it. */
    private void resetDraft() {
        if (changes() == 0) return;
        Map<String, Integer> before = new HashMap<>(draft);
        String wasCode = loadedCode, wasName = loadedName;
        stopSweep();
        setAll(saved);
        showToast("Back to your bar", () -> {
            loadedCode = wasCode;
            loadedName = wasName;
            setAll(before);
        });
    }

    /** The stage, in a rounded frame, on a strip of the page's color that docks under the top. */
    private View stage() {
        FrameLayout stage = new FrameLayout(activity);
        stageView = stage;
        stage.setClipToOutline(true);
        stage.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 28 * density);
            }
        });
        // A thin light edge, as on the cards.
        GradientDrawable edge = new GradientDrawable();
        edge.setCornerRadius(dp(28));
        edge.setStroke(Math.max(1, dp(1)), pal.rim);
        stage.setForeground(edge);

        preview = NavbarPreview.garage(activity, this::stageStyle);
        // The preview zooms inside this for a close-up; the line and the pointers stay over it.
        // Touches on it reach your bar's stage too, so a press or a drag on the bar shows on both.
        zoomLayer = new FrameLayout(activity) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                if (yourBar != null) {
                    MotionEvent copy = MotionEvent.obtain(e);
                    yourBar.dispatchTouchEvent(copy);
                    copy.recycle();
                }
                return super.dispatchTouchEvent(e);
            }
        };
        zoomLayer.addView(preview, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        yourBar = NavbarPreview.twinOf(activity, preview, this::savedStyle);
        yourBar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        yourBarClip = new FrameLayout(activity) {
            private final android.graphics.Matrix toLayer = new android.graphics.Matrix();
            private final float[] at = new float[2];

            @Override
            protected void dispatchDraw(Canvas canvas) {
                // The line is on the stage; this is inside the zoomed layer.
                zoomLayer.getMatrix().invert(toLayer);
                at[0] = compare.lineX();
                at[1] = 0f;
                toLayer.mapPoints(at);
                int save = canvas.save();
                canvas.clipRect(0f, 0f, at[0], getHeight());
                super.dispatchDraw(canvas);
                canvas.restoreToCount(save);
            }

            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                // The stage under it takes the touch; the zoom layer hands your bar a copy.
                return false;
            }
        };
        yourBarClip.addView(yourBar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        yourBarClip.setVisibility(View.GONE);
        zoomLayer.addView(yourBarClip, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        stage.addView(zoomLayer, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        preview.garageTheme(true);
        // A tapped tab moves the selection on the New side: once it has glided over, the picture
        // of the bar as it is is taken again with the same tab.
        preview.onSelectionChange(() -> {
            handler.removeCallbacks(syncWipe);
            handler.postDelayed(syncWipe, 480);
        });
        stage.addOnLayoutChangeListener((v, l, top, r, bottom, ol, ot, or, ob) -> {
            if (r - l != or - ol || bottom - top != ob - ot) stage.post(this::syncWipe);
        });

        compare = new Compare();
        stage.addView(compare, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        annotations = new Annotations();
        stage.addView(annotations, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // In the room above the bar, where the line's handle is (hidden while held), clear of the bar.
        stamp = text("Stock iOS 26", 13, Color.WHITE, true);
        stamp.setIncludeFontPadding(false);
        stamp.setBackground(round(0xCC000000, dp(13)));
        stamp.setPadding(dp(12), dp(6), dp(12), dp(6));
        stamp.setVisibility(View.GONE);
        FrameLayout.LayoutParams stampLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        stampLp.topMargin = dp(12);
        stage.addView(stamp, stampLp);

        driveLabel = text("Test drive", 13, Color.BLACK, true);
        driveLabel.setBackground(round(ORANGE, dp(10)));
        driveLabel.setPadding(dp(10), dp(4), dp(10), dp(4));
        driveLabel.setVisibility(View.GONE);
        FrameLayout.LayoutParams driveLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        driveLp.setMargins(0, dp(12), dp(14), 0);
        stage.addView(driveLabel, driveLp);

        // The strip under the stage: the page's own color, so the list scrolls away under it.
        FrameLayout dock = new FrameLayout(activity);
        dock.setBackgroundColor(pageBg);
        dock.setPadding(dp(16), dp(DOCK_TOP_DP), dp(16), dp(DOCK_BOTTOM_DP));
        dock.addView(stage, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return dock;
    }

    private Fluid.Segmented backdropSegments;
    private View themeButton;
    /** The backdrop picked below the stage, and whether a setting swapped in the grid for now. */
    private int backdrop;
    private boolean gridOn;

    /** Under the stage: its backdrop, its theme, and a pill to hold for the stock look. */
    private View stageControls() {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), 0);
        backdropSegments = new Fluid.Segmented(activity, pal, new String[]{"Photos", "Text", "Colors"}, 0, 42, 13);
        backdropSegments.setListener(i -> {
            backdrop = i;
            gridOn = false;
            preview.garageBackdrop(i);
            wipeAfterFade();
        });
        row.addView(backdropSegments, new LinearLayout.LayoutParams(0, dp(42), 1f));

        // The stage's own theme: the bar as it looks in dark or in light mode.
        FrameLayout theme = new FrameLayout(activity);
        theme.setBackground(cardPill());
        ImageView themeIcon = new ImageView(activity);
        themeIcon.setImageDrawable(new HalfMoon(pal.icon));
        theme.addView(themeIcon, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        theme.setOnClickListener(v -> {
            tick(v);
            setTheme(!preview.isDark(), null);
        });
        pressable(theme);
        themeButton = theme;
        LinearLayout.LayoutParams themeLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        themeLp.leftMargin = dp(10);
        row.addView(theme, themeLp);

        LinearLayout hold = new LinearLayout(activity);
        hold.setGravity(Gravity.CENTER_VERTICAL);
        hold.setBackground(cardPill());
        hold.setPadding(dp(14), 0, dp(14), 0);
        ImageView eye = new ImageView(activity);
        eye.setImageDrawable(Fluid.icon(activity, Fluid.Icon.EYE, textColor, 16));
        hold.addView(eye, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView holdText = Fluid.text(activity, "Stock", 13, textColor, Fluid.BOLD);
        holdText.setPadding(dp(6), 0, 0, 0);
        hold.addView(holdText);
        hold.setContentDescription("Hold to see the stock iOS 26 look");
        hold.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                setComparing(true);
                v.animate().scaleX(0.92f).scaleY(0.88f).setDuration(120).setInterpolator(EASE).start();
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                setComparing(false);
                v.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(EASE).start();
            }
            return true;
        });
        LinearLayout.LayoutParams holdLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        holdLp.leftMargin = dp(10);
        row.addView(hold, holdLp);
        updateThemeButton();
        return row;
    }

    /** A card colored pill with the cards' thin edge: the small buttons by the stage. */
    private GradientDrawable cardPill() {
        GradientDrawable d = Fluid.pill(cardBg);
        d.setStroke(Math.max(1, dp(1)), pal.rim);
        return d;
    }

    private void updateThemeButton() {
        if (themeButton == null || preview == null) return;
        boolean dark = preview.isDark();
        themeButton.setContentDescription("Stage in " + (dark ? "dark" : "light") + " mode. Switches to "
                + (dark ? "light." : "dark."));
        View icon = ((ViewGroup) themeButton).getChildAt(0);
        float turn = dark ? 0f : 180f;
        if (icon.getRotation() != turn) {
            icon.animate().rotation(turn).setDuration(420).setInterpolator(SPRING).start();
        }
    }

    /** A circle half filled: the stage's dark or light mode. */
    static final class HalfMoon extends android.graphics.drawable.Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();

        HalfMoon(int color) {
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float s = b.width() / 24f;
            canvas.save();
            canvas.translate(b.left, b.top);
            canvas.scale(s, s);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f);
            canvas.drawCircle(12, 12, 8.5f, paint);
            paint.setStyle(Paint.Style.FILL);
            oval.set(3.5f, 3.5f, 20.5f, 20.5f);
            canvas.drawArc(oval, 90, 180, true, paint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /** Switches the stage's theme; {@code note} says why when a setting switched it. */
    private void setTheme(boolean dark, String note) {
        preview.garageTheme(dark);
        updateThemeButton();
        themeNote = note;
        syncWipe();
        annotations.invalidate();
    }

    private void setComparing(boolean on) {
        if (comparing == on) return;
        comparing = on;
        if (on) {
            stamp.setVisibility(View.VISIBLE);
            stamp.setScaleX(0.9f);
            stamp.setScaleY(0.9f);
            stamp.setAlpha(0f);
            stamp.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(260).setInterpolator(SPRING).start();
            stamp.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        } else {
            stamp.animate().alpha(0f).setDuration(160).withEndAction(() -> stamp.setVisibility(View.GONE)).start();
        }
        annotations.invalidate();
        compare.invalidate();
        updateCaption();
        if (!on) syncWipe();
    }

    // endregion


    // region Saved builds

    /** The builds page over the garage, or null. */
    private FrameLayout buildsPage;
    /** Closes the sheet open over the page (share, name, load, a build's menu), or null. */
    private Runnable sheetClose;
    /** Whether a sheet's window is up (open or closing), and the sheet waiting for it to go. */
    private boolean sheetUp;
    private Runnable nextSheet;
    /** The page while it slides away, and whether the stage's line waits for it to be gone. */
    private View leavingPage;
    private LinearLayout buildsList;
    /** The builds page's button at its bottom: save the build in the garage, or rename it. */
    private TextView buildsSave;
    /** The saved builds, read once and kept in step with every change. */
    private List<SavedBuilds.Build> savedBuilds;
    /** The last build loaded from a code, so the header can name it while it's unchanged. */
    private String loadedCode, loadedName;

    private List<SavedBuilds.Build> savedBuilds() {
        if (savedBuilds == null) savedBuilds = SavedBuilds.all();
        return savedBuilds;
    }

    private void savedBuildsChanged() {
        savedBuilds = null;
        fillBuilds();
        refresh();
    }

    /** The saved build {@code values} are, or null. */
    private SavedBuilds.Build savedBuildOf(Map<String, Integer> values) {
        String code = BuildCode.encode(values);
        for (SavedBuilds.Build b : savedBuilds()) if (b.code.equals(code)) return b;
        return null;
    }

    /** The draft's name for the header: a saved build's, a starter build's, or a loaded one's. */
    private String draftName() {
        SavedBuilds.Build build = savedBuildOf(draft);
        if (build != null) return build.name;
        String preset = NavbarStyle.presetMatching(draft);
        if (preset != null) return preset + " build";
        if (loadedCode != null && loadedCode.equals(BuildCode.encode(draft))) return loadedName;
        return changes() == 0 ? "My build" : "My build, edited";
    }

    /** Whether the draft is saved, and how far it is from the bar. */
    private String draftStatus() {
        int n = changes();
        String bar = n == 0 ? "on your bar" : n == 1 ? "1 change from your bar" : n + " changes from your bar";
        return (savedBuildOf(draft) != null ? "Saved, " : "Not saved yet, ") + bar;
    }

    /** The line under the page's title: the draft's name, and what of it isn't on the bar yet. */
    private String statusLine() {
        int n = changes();
        String name = draftName();
        if (name.equals("My build, edited")) name = "My build";
        return name + (n == 0 ? ", on your bar now"
                : n == 1 ? ", 1 change not applied yet" : ", " + n + " changes not applied yet");
    }

    private void openBuilds() {
        if (buildsPage != null || closing) return;
        releaseFocus();
        stopSweep();
        hideChip();
        savedBuilds = null;
        FrameLayout page = new FrameLayout(activity);
        page.setBackgroundColor(pageBg);
        page.setClickable(true);
        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(insetLeft, insetTop, insetRight, insetBottom);
        page.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        col.addView(buildsHeader());
        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        buildsList = new LinearLayout(activity);
        buildsList.setOrientation(LinearLayout.VERTICAL);
        buildsList.setPadding(0, 0, 0, dp(20));
        scroll.addView(buildsList);
        col.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        // At the bottom, on the page's own color: no glass here, the garage's is under the page.
        FrameLayout bottom = new FrameLayout(activity);
        bottom.setPadding(dp(16), dp(8), dp(16), dp(14));
        buildsSave = Fluid.button(activity, pal, "", true, () -> {
        });
        bottom.addView(buildsSave, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        col.addView(bottom);
        buildsPage = page;
        fillBuilds();
        page.setTranslationX(root.getWidth());
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        // Slides in once it's laid out, so the first frame isn't spent building it; then the
        // garage under it stops drawing.
        afterLayout(page, () -> page.animate().translationX(0f).setDuration(340).setInterpolator(EASE).withLayer()
                .withEndAction(() -> {
                    if (buildsPage == page) column.setVisibility(View.INVISIBLE);
                }).start());
    }

    private void closeBuilds() {
        FrameLayout page = buildsPage;
        if (page == null) return;
        closeSheet();
        buildsPage = null;
        buildsList = null;
        buildsSave = null;
        hideKeyboard(page);
        column.setVisibility(View.VISIBLE);
        leavingPage = page;
        page.animate().translationX(root.getWidth()).setDuration(280).setInterpolator(EASE).withLayer()
                .withEndAction(() -> {
                    root.removeView(page);
                    if (leavingPage == page) leavingPage = null;
                }).start();
    }

    /** Runs {@code then} once {@code view} has been laid out, before it draws. */
    private static void afterLayout(View view, Runnable then) {
        view.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                view.getViewTreeObserver().removeOnPreDrawListener(this);
                then.run();
                return true;
            }
        });
    }

    /** The builds page's top: back to the garage, and a button to add a build from a code. */
    private View buildsHeader() {
        FrameLayout bar = new FrameLayout(activity);
        bar.setPadding(dp(14), 0, dp(14), 0);
        bar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(TOP_ROW_DP)));
        bar.addView(solidRound(Fluid.Icon.BACK, "Back to the garage", this::closeBuilds),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));
        bar.addView(solidRound(Fluid.Icon.PLUS, "Load a build from a code", this::loadSheet),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));
        return bar;
    }

    /** (Re)builds the page: your builds two by two, then the build in the garage to share. */
    private void fillBuilds() {
        LinearLayout list = buildsList;
        if (list == null) return;
        list.removeAllViews();
        String barCode = BuildCode.encode(saved);
        String draftCode = BuildCode.encode(draft);
        SavedBuilds.Build current = savedBuildOf(draft);

        // Your builds, two by two.
        List<View> tiles = new ArrayList<>();
        for (SavedBuilds.Build build : savedBuilds()) {
            Map<String, Integer> values;
            try {
                values = loadable(BuildCode.decode(build.code));
            } catch (BuildCode.BadCode e) {
                continue;
            }
            tiles.add(buildTile(build, values, build.code.equals(barCode), build.code.equals(draftCode), tiles.size()));
        }

        LinearLayout head = new LinearLayout(activity);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(24), dp(2), dp(24), 0);
        head.addView(Fluid.title(activity, "My builds", pal));
        // Counts the builds shown: one this version can't read is left out.
        int n = tiles.size();
        TextView count = Fluid.text(activity, n == 0 ? "Save a build and it shows up here, ready to load again or share."
                : n == 1 ? "1 saved. Tap it to load it into the garage."
                : n + " saved. Tap one to load it into the garage.", 14, subColor, Typeface.DEFAULT);
        count.setLineSpacing(0, 1.15f);
        count.setPadding(0, dp(6), 0, 0);
        head.addView(count);
        list.addView(head);

        for (int i = 0; i < tiles.size(); i += 2) {
            LinearLayout row = new LinearLayout(activity);
            row.setBaselineAligned(false);
            for (int k = 0; k < 2; k++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (k == 1) lp.leftMargin = dp(12);
                row.addView(i + k < tiles.size() ? tiles.get(i + k) : new View(activity), lp);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.setMargins(dp(16), dp(i == 0 ? 22 : 12), dp(16), 0);
            list.addView(row, rowLp);
        }

        // The build in the garage: big and live, its name to name it, and its code to share.
        list.addView(Fluid.heading(activity, "In the garage", pal));
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(activity, pal, 26));
        card.setPadding(dp(6), dp(6), dp(6), dp(16));
        card.addView(realStage(new HashMap<>(draft), 360, dp(20), true),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(170)));

        LinearLayout nameRow = new LinearLayout(activity);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        nameRow.setPadding(dp(12), dp(14), dp(12), 0);
        TextView name = Fluid.text(activity, draftName(), 18, textColor, Fluid.BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        nameRow.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0f));
        LinearLayout.LayoutParams pencilLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        pencilLp.leftMargin = dp(8);
        nameRow.addView(new Glyph("pencil", subColor), pencilLp);
        nameRow.setContentDescription(current != null ? "Rename " + current.name : "Name and save this build");
        nameRow.setOnClickListener(v -> {
            if (current != null) renameBuild(current);
            else saveDraft();
        });
        card.addView(nameRow);
        TextView status = Fluid.text(activity, draftStatus(), 13, subColor, Typeface.DEFAULT);
        status.setPadding(dp(12), dp(4), dp(12), 0);
        card.addView(status);

        LinearLayout codeRow = new LinearLayout(activity);
        codeRow.setGravity(Gravity.CENTER_VERTICAL);
        codeRow.setPadding(dp(12), dp(12), dp(10), 0);
        TextView code = Fluid.text(activity, draftCode, 14, subColor, Typeface.MONOSPACE);
        code.setLetterSpacing(0.03f);
        code.setSingleLine(true);
        code.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        codeRow.addView(code, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView copy = smallPill("Copy", false);
        copy.setOnClickListener(v -> copyCode(draftCode, copy));
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        copyLp.leftMargin = dp(10);
        codeRow.addView(copy, copyLp);
        TextView send = smallPill("Send", true);
        send.setContentDescription("Share this build");
        send.setOnClickListener(v -> openShare(draftName(), draftCode, new HashMap<>(draft)));
        LinearLayout.LayoutParams sendLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        sendLp.leftMargin = dp(8);
        codeRow.addView(send, sendLp);
        card.addView(codeRow);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(dp(16), 0, dp(16), 0);
        list.addView(card, cardLp);

        // Save it, or rename it once it's saved.
        TextView save = buildsSave;
        if (save != null) {
            if (current == null) {
                save.setText("Save the build in the garage");
                save.setTextColor(Color.WHITE);
                save.setBackground(Fluid.pill(accent));
                save.setOnClickListener(v -> saveDraft());
            } else {
                save.setText("Rename “" + current.name + "”");
                save.setTextColor(textColor);
                save.setBackground(cardPill());
                save.setOnClickListener(v -> renameBuild(current));
            }
        }
    }

    /** A small pill button: the card's Copy and Send. */
    private TextView smallPill(String label, boolean primary) {
        TextView b = Fluid.text(activity, label, 14, primary ? Color.WHITE : textColor, Fluid.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setBackground(primary ? Fluid.pill(accent) : Fluid.pill(innerBg));
        b.setContentDescription(label);
        pressable(b);
        return b;
    }

    /** A wide rounded button with a glyph and a label: the share sheet's Copy, Send and Community. */
    private LinearLayout actionButton(String label, String glyph, boolean primary) {
        LinearLayout b = new LinearLayout(activity);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Fluid.pill(primary ? accent : innerBg));
        int color = primary ? Color.WHITE : textColor;
        b.addView(new Glyph(glyph, color), new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView t = text(label, 15, color, true);
        t.setPadding(dp(8), 0, 0, 0);
        b.addView(t);
        b.setContentDescription(label);
        pressable(b);
        return b;
    }

    private void copyCode(String code, TextView label) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Build code", code));
        CharSequence was = label.getText();
        int color = label.getCurrentTextColor();
        label.setText("Copied");
        label.setTextColor(good);
        label.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        handler.postDelayed(() -> {
            label.setText(was);
            label.setTextColor(color);
        }, 1600);
    }

    /**
     * A saved build: its bar on a small still stage over a poster, its name and when it was saved,
     * and a button for its menu. Tap to load it, hold for the menu.
     */
    private View buildTile(SavedBuilds.Build build, Map<String, Integer> values, boolean onBar, boolean inGarage,
                           int index) {
        LinearLayout tile = new LinearLayout(activity);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setBackground(Fluid.card(activity, pal, 26));
        tile.setPadding(dp(6), dp(6), dp(6), dp(6));
        if (inGarage) {
            GradientDrawable ring = new GradientDrawable();
            ring.setCornerRadius(dp(26));
            ring.setStroke(dp(2), accent);
            tile.setForeground(ring);
        }
        FrameLayout picture = new FrameLayout(activity);
        Builds.Stage still = Builds.stage(activity, build.code, 300, dp(20), false);
        if (still != null) {
            still.poster(index);
            picture.addView(still.view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        }
        if (onBar) {
            LinearLayout chipOn = new LinearLayout(activity);
            chipOn.setGravity(Gravity.CENTER_VERTICAL);
            chipOn.setBackground(Fluid.pill(0xE6FFFFFF));
            chipOn.setPadding(dp(8), 0, dp(9), 0);
            chipOn.addView(new Glyph("check", pal.accent), new LinearLayout.LayoutParams(dp(12), dp(12)));
            TextView on = Fluid.text(activity, "On your bar", 11, pal.accent, Fluid.BOLD);
            on.setPadding(dp(4), 0, 0, 0);
            chipOn.addView(on);
            FrameLayout.LayoutParams chipLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(22),
                    Gravity.TOP | Gravity.START);
            chipLp.setMargins(dp(10), dp(10), 0, 0);
            picture.addView(chipOn, chipLp);
        }
        tile.addView(picture, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(120)));

        LinearLayout info = new LinearLayout(activity);
        info.setGravity(Gravity.CENTER_VERTICAL);
        info.setPadding(dp(8), dp(10), dp(2), 0);
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView name = Fluid.text(activity, build.name, 15, textColor, Fluid.BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(name);
        String state = onBar ? "On your bar" : inGarage ? "In the garage" : savedLabel(build.savedAt);
        TextView stateText = Fluid.text(activity, inGarage ? "In the garage" : savedLabel(build.savedAt), 12,
                inGarage ? accentInk : subColor, inGarage ? Fluid.BOLD : Typeface.DEFAULT);
        stateText.setSingleLine(true);
        stateText.setPadding(0, dp(3), 0, 0);
        words.addView(stateText);
        info.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout more = new FrameLayout(activity);
        more.setBackground(Fluid.pill(innerBg));
        more.addView(new Glyph("dots", textColor), new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER));
        more.setContentDescription("More for " + build.name);
        more.setOnClickListener(v -> buildMenu(build));
        Fluid.press(more, 0.9f, 0.84f);
        info.addView(more, new LinearLayout.LayoutParams(dp(30), dp(30)));
        tile.addView(info);

        tile.setContentDescription(build.name + ", " + state + ". Opens it in the garage.");
        tile.setOnClickListener(v -> loadBuild(build.name, build.code, values));
        tile.setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            buildMenu(build);
            return true;
        });
        pressable(tile);
        return tile;
    }

    private static String savedLabel(long at) {
        if (at <= 0) return "Saved";
        java.util.Locale locale = java.util.Locale.getDefault();
        String pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "dMMM");
        return "Saved " + new java.text.SimpleDateFormat(pattern, locale).format(new java.util.Date(at));
    }

    /** {@code values} over the draft: the look settings a code leaves out keep what the draft has. */
    private Map<String, Integer> loadable(Map<String, Integer> values) {
        Map<String, Integer> merged = new HashMap<>(draft);
        merged.putAll(values);
        return merged;
    }

    /** Opens a build in the garage as the draft, with a few seconds to undo it. Nothing is stored. */
    private void loadBuild(String name, String code, Map<String, Integer> values) {
        Map<String, Integer> before = new HashMap<>(draft);
        String wasCode = loadedCode, wasName = loadedName;
        loadedCode = code;
        loadedName = name;
        closeBuilds();
        setAll(values);
        showToast("“" + name + "” is in the garage", () -> {
            loadedCode = wasCode;
            loadedName = wasName;
            setAll(before);
        });
    }

    /** A glyph drawn in a 24 unit box: the page's icons, and the stage's tab icons. */
    private static void drawGlyph(Canvas canvas, Paint paint, String kind, float left, float top, float size, int color) {
        canvas.save();
        canvas.translate(left, top);
        canvas.scale(size / 24f, size / 24f);
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        Path p = new Path();
        switch (kind) {
            case "save":
                p.moveTo(6, 4);
                p.lineTo(18, 4);
                p.lineTo(18, 20);
                p.lineTo(12, 16);
                p.lineTo(6, 20);
                p.close();
                break;
            case "check":
                p.moveTo(5, 12.5f);
                p.lineTo(10, 17);
                p.lineTo(19, 7);
                break;
            case "share":
                p.moveTo(12, 3);
                p.lineTo(12, 15);
                p.moveTo(7.5f, 7.5f);
                p.lineTo(12, 3);
                p.lineTo(16.5f, 7.5f);
                p.moveTo(7, 11);
                p.lineTo(5, 11);
                p.lineTo(5, 20);
                p.lineTo(19, 20);
                p.lineTo(19, 11);
                p.lineTo(17, 11);
                break;
            case "copy":
                p.addRoundRect(new RectF(8, 8, 20, 20), 3, 3, Path.Direction.CW);
                p.moveTo(16, 8);
                p.lineTo(16, 4);
                p.lineTo(4, 4);
                p.lineTo(4, 16);
                p.lineTo(8, 16);
                break;
            case "pencil":
                p.moveTo(5, 19);
                p.lineTo(6, 15);
                p.lineTo(16, 5);
                p.lineTo(19, 8);
                p.lineTo(9, 18);
                p.close();
                break;
            case "trash":
                p.moveTo(4.5f, 7);
                p.lineTo(19.5f, 7);
                p.moveTo(9.5f, 7);
                p.lineTo(9.5f, 4.5f);
                p.lineTo(14.5f, 4.5f);
                p.lineTo(14.5f, 7);
                p.moveTo(6.5f, 7);
                p.lineTo(7.5f, 19.5f);
                p.lineTo(16.5f, 19.5f);
                p.lineTo(17.5f, 7);
                p.moveTo(10.5f, 11);
                p.lineTo(10.5f, 16);
                p.moveTo(13.5f, 11);
                p.lineTo(13.5f, 16);
                break;
            case "paste":
                p.addRoundRect(new RectF(5, 5, 19, 21), 3, 3, Path.Direction.CW);
                canvas.drawPath(p, paint);
                p.reset();
                paint.setStyle(Paint.Style.FILL);
                p.addRoundRect(new RectF(9, 3, 15, 7), 1.5f, 1.5f, Path.Direction.CW);
                break;
            case "dots":
                paint.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 3; i++) p.addCircle(6 + 6 * i, 12, 1.8f, Path.Direction.CW);
                break;
            case "home":
                p.moveTo(4, 11);
                p.lineTo(12, 5);
                p.lineTo(20, 11);
                p.lineTo(20, 19);
                p.lineTo(4, 19);
                p.close();
                break;
            case "reels":
                p.addRoundRect(new RectF(4, 4, 20, 20), 5, 5, Path.Direction.CW);
                canvas.drawPath(p, paint);
                p.reset();
                paint.setStyle(Paint.Style.FILL);
                p.moveTo(10, 9);
                p.lineTo(15, 12);
                p.lineTo(10, 15);
                p.close();
                break;
            case "send":
                p.moveTo(4, 12);
                p.lineTo(20, 5);
                p.lineTo(14, 21);
                p.lineTo(11, 15);
                p.close();
                break;
            case "search":
                p.addCircle(11, 11, 6, Path.Direction.CW);
                p.moveTo(16, 16);
                p.lineTo(20, 20);
                break;
            case "profile":
                paint.setStyle(Paint.Style.FILL);
                paint.setAlpha(Math.round(Color.alpha(color) * 0.85f));
                p.addCircle(12, 12, 8, Path.Direction.CW);
                break;
            default:
                break;
        }
        canvas.drawPath(p, paint);
        canvas.restore();
        paint.setStyle(Paint.Style.FILL);
    }

    /** One glyph as a view, filling its padded size. */
    private final class Glyph extends View {
        private final String kind;
        private int color;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Glyph(String kind, int color) {
            super(activity);
            this.kind = kind;
            this.color = color;
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setColor(int color) {
            this.color = color;
            invalidate();
        }

        @Override
        public void setOnClickListener(OnClickListener l) {
            super.setOnClickListener(l);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float size = Math.min(getWidth() - getPaddingLeft() - getPaddingRight(),
                    getHeight() - getPaddingTop() - getPaddingBottom());
            drawGlyph(canvas, paint, kind, getPaddingLeft(), getPaddingTop(), size, color);
        }
    }

    /**
     * The real stage, as in the garage: the bar drawn in {@code values} over the feed, laid out
     * {@code virtualDp} wide and scaled to fit, so a small one shows the same as a big one. A
     * still draws until its glass has settled and stops; a live one keeps the feed moving and
     * takes touches (a tap moves the selection). Rounded by {@code corner}.
     */
    private View realStage(Map<String, Integer> values, float virtualDp, float corner, boolean live) {
        NavbarStyle style = NavbarStyle.withOverrides(values);
        NavbarPreview preview = NavbarPreview.standalone(activity, () -> style);
        preview.garageTheme(true);
        preview.garageBackdrop(0);
        if (!live) preview.still();
        preview.setPivotX(0);
        preview.setPivotY(0);
        int virtualW = dp(virtualDp);
        FrameLayout box = new FrameLayout(activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                // A still is a picture: touches go to what holds it, e.g. a tile to load.
                return !live;
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                return false;
            }

            @Override
            protected void onSizeChanged(int w, int h, int oldW, int oldH) {
                super.onSizeChanged(w, h, oldW, oldH);
                if (w == 0) return;
                float s = w / (float) virtualW;
                preview.setScaleX(s);
                preview.setScaleY(s);
                int virtualH = (int) Math.ceil(h / s);
                ViewGroup.LayoutParams lp = preview.getLayoutParams();
                if (lp.height != virtualH) {
                    lp.height = virtualH;
                    post(() -> preview.setLayoutParams(lp));
                }
            }
        };
        if (corner > 0) {
            box.setBackground(round(Color.BLACK, corner));
            box.setClipToOutline(true);
        }
        box.setClipChildren(true);
        box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        box.addView(preview, new FrameLayout.LayoutParams(virtualW, Math.round(virtualW * 0.55f)));
        // A still is kept as a picture once settled: scrolling moves it without drawing the glass.
        if (!live) box.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        return box;
    }

    /** A text field in the garage's look: a soft rounded fill, ringed in the accent while typing. */
    private android.widget.EditText field(String hint, float sp) {
        android.widget.EditText field = new android.widget.EditText(activity);
        field.setHint(hint);
        field.setTextColor(textColor);
        field.setHintTextColor(faintColor);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        field.setSingleLine(true);
        GradientDrawable bg = round(innerBg, dp(16));
        bg.setStroke(dp(2), innerBg);
        field.setBackground(bg);
        field.setOnFocusChangeListener((v, has) -> bg.setStroke(dp(2), has ? accent : innerBg));
        field.setPadding(dp(16), dp(14), dp(16), dp(14));
        field.setHighlightColor((accent & 0x00FFFFFF) | 0x66000000);
        if (Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(accent);
            cursor.setSize(dp(2), dp(20));
            field.setTextCursorDrawable(cursor);
        }
        return field;
    }

    /** The last text pasted in, whole, for the build's name in it. */
    private String pendingPaste;

    /** A loaded build's name: yours or a starter's, the one in the shared message, or "Shared build". */
    private String nameFor(String typed, String code, Map<String, Integer> values) {
        SavedBuilds.Build mine = savedBuildOf(values);
        if (mine != null) return mine.name;
        String preset = NavbarStyle.presetMatching(values);
        if (preset != null) return preset;
        String pastedCode = BuildCode.find(pendingPaste);
        String message = pastedCode != null && pastedCode.equalsIgnoreCase(BuildCode.find(typed)) ? pendingPaste : typed;
        String name = BuildCode.nameIn(message);
        return name != null ? name : "Shared build";
    }

    // Sheets: share, a name, a code to load, a build's menu. One at a time, in the garage's look.

    /**
     * Opens a sheet, the menu's own (it springs up, drags down to close), with its handle and a
     * title unless null, and returns it to fill. {@code typing}: it has a field to type in.
     */
    private LinearLayout openSheet(String title, boolean typing) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardBg);
        float r = dp(34);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        card.setBackground(bg);
        card.setPadding(dp(18), dp(8), dp(18), dp(18));
        View handle = new View(activity);
        handle.setBackground(round(pal.off, dp(3)));
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(36), dp(5));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(14);
        card.addView(handle, handleLp);
        if (title != null) {
            TextView head = Fluid.text(activity, title, 20, textColor, Fluid.BOLD);
            head.setGravity(Gravity.CENTER);
            head.setSingleLine(true);
            head.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(head, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        Runnable show = () -> {
            Runnable[] mine = new Runnable[1];
            mine[0] = app.southstar21.extension.instagram.settings.BottomSheet.present(activity, card,
                    pal.dark ? 0.45f : 0.3f, pal.dark,
                    typing, () -> {
                        if (sheetClose == mine[0]) sheetClose = null;
                        sheetUp = false;
                        // A sheet opened from this one (Rename from a build's menu) comes up now
                        // it's gone, not over it while it slides away.
                        Runnable next = nextSheet;
                        nextSheet = null;
                        if (next != null && buildsPage != null) next.run();
                    });
            sheetClose = mine[0];
            sheetUp = true;
        };
        if (sheetUp) {
            nextSheet = show;
            closeSheet();
        } else {
            show.run();
        }
        return card;
    }

    private void closeSheet() {
        Runnable close = sheetClose;
        sheetClose = null;
        if (close != null) close.run();
    }

    private TextView sheetText(String s) {
        TextView say = text(s, 14, subColor, false);
        say.setGravity(Gravity.CENTER);
        say.setLineSpacing(0, 1.15f);
        say.setPadding(dp(8), dp(8), dp(8), 0);
        return say;
    }

    /** Two buttons side by side at the bottom of a sheet. */
    private LinearLayout sheetButtons(View left, View right) {
        LinearLayout row = new LinearLayout(activity);
        row.addView(left, new LinearLayout.LayoutParams(0, dp(52), 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        lp.leftMargin = dp(10);
        row.addView(right, lp);
        return row;
    }

    private LinearLayout.LayoutParams below(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(top);
        return lp;
    }

    /** A build's menu: share, rename or delete it. */
    private void buildMenu(SavedBuilds.Build build) {
        LinearLayout card = openSheet(build.name, false);
        LinearLayout group = new LinearLayout(activity);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setBackground(round(innerBg, dp(20)));
        // Share opens the share sheet, which also shares to Community when that's there.
        String[] items = {"Share", "Rename", "Delete"};
        String[] glyphs = {"share", "pencil", "trash"};
        int delete = items.length - 1;
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                View line = new View(activity);
                line.setBackgroundColor(pal.dark ? 0x14FFFFFF : 0x12000000);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                lp.leftMargin = dp(53);
                lp.rightMargin = dp(16);
                group.addView(line, lp);
            }
            // Like the menu's rows: a line icon first, in the words' color.
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(18), 0, dp(16), 0);
            int ink = i == delete ? bad : textColor;
            row.addView(new Glyph(glyphs[i], ink), new LinearLayout.LayoutParams(dp(21), dp(21)));
            TextView word = text(items[i], 16, ink, true);
            word.setPadding(dp(14), 0, 0, 0);
            row.addView(word, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            pressable(row);
            String item = items[i];
            row.setOnClickListener(v -> {
                if ("Share".equals(item)) {
                    try {
                        openShare(build.name, build.code, loadable(BuildCode.decode(build.code)));
                    } catch (BuildCode.BadCode ignored) {
                        closeSheet();
                    }
                } else if ("Rename".equals(item)) {
                    renameBuild(build);
                } else {
                    closeSheet();
                    deleteBuild(build);
                }
            });
            group.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
        }
        card.addView(group, below(18));
    }

    private void deleteBuild(SavedBuilds.Build build) {
        int index = 0;
        List<SavedBuilds.Build> builds = savedBuilds();
        for (int i = 0; i < builds.size(); i++) if (builds.get(i).code.equals(build.code)) index = i;
        int at = index;
        SavedBuilds.remove(build.code);
        savedBuildsChanged();
        showToast("Deleted “" + build.name + "”", () -> {
            SavedBuilds.restore(at, build);
            savedBuildsChanged();
        });
    }

    private void saveDraft() {
        nameSheet("Save build", "Keeps it here to load again or share", suggestedName(), "Save",
                new HashMap<>(draft), name -> {
                    SavedBuilds.add(name, BuildCode.encode(draft));
                    loadedCode = null;
                    savedBuildsChanged();
                });
    }

    private void renameBuild(SavedBuilds.Build build) {
        Map<String, Integer> values;
        try {
            values = loadable(BuildCode.decode(build.code));
        } catch (BuildCode.BadCode e) {
            return;
        }
        nameSheet("Rename build", null, build.name, "Rename", values, name -> {
            SavedBuilds.rename(build.code, name);
            savedBuildsChanged();
        });
    }

    /** The draft's name, made unique among the saved builds. */
    private String suggestedName() {
        String base = draftName();
        if (base.equals("My build, edited")) base = "My build";
        java.util.Set<String> taken = new java.util.HashSet<>();
        for (SavedBuilds.Build b : savedBuilds()) taken.add(b.name);
        String name = base;
        for (int n = 2; taken.contains(name); n++) name = base + " " + n;
        return name;
    }

    private interface NameCallback {
        void named(String name);
    }

    /**
     * Asks for a name in a sheet over the keyboard: the build small, a title and what saving
     * does, the name all selected, with a button to clear it.
     */
    private void nameSheet(String title, String say, String start, String ok, Map<String, Integer> values,
                           NameCallback then) {
        LinearLayout card = openSheet(null, true);
        LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(realStage(values, 360, dp(10), false),
                new LinearLayout.LayoutParams(dp(72), dp(46)));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPadding(dp(12), 0, 0, 0);
        words.addView(Fluid.text(activity, title, 18, textColor, Fluid.BOLD));
        if (say != null) {
            TextView sub = text(say, 13, subColor, false);
            sub.setPadding(0, dp(2), 0, 0);
            words.addView(sub);
        }
        head.addView(words);
        card.addView(head);

        FrameLayout box = new FrameLayout(activity);
        android.widget.EditText field = field("Name", 17);
        field.setPadding(dp(14), dp(13), dp(44), dp(13));
        field.setText(start);
        field.setSelectAllOnFocus(true);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(40)});
        box.addView(field, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        View clear = new View(activity) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void onDraw(Canvas canvas) {
                float c = getWidth() / 2f, r = dp(11);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(pal.dark ? 0xFF55555E : 0xFFB4B4BE);
                canvas.drawCircle(c, c, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1.8f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(innerBg);
                float k = dp(4);
                canvas.drawLine(c - k, c - k, c + k, c + k, paint);
                canvas.drawLine(c + k, c - k, c - k, c + k, paint);
            }
        };
        clear.setContentDescription("Clear the name");
        clear.setOnClickListener(v -> field.setText(""));
        FrameLayout.LayoutParams clearLp = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.END | Gravity.CENTER_VERTICAL);
        clearLp.rightMargin = dp(4);
        box.addView(clear, clearLp);
        clear.setVisibility(start.isEmpty() ? View.GONE : View.VISIBLE);
        card.addView(box, below(16));

        TextView cancel = sheetButton("Cancel", false);
        cancel.setOnClickListener(v -> closeSheet());
        TextView done = sheetButton(ok, true);
        card.addView(sheetButtons(cancel, done), below(14));

        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                clear.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        Runnable finish = () -> {
            String name = SavedBuilds.clean(field.getText().toString());
            closeSheet();
            then.named(name);
            done.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        };
        done.setOnClickListener(v -> finish.run());
        field.setOnEditorActionListener((v, actionId, event) -> {
            finish.run();
            return true;
        });
        // The keyboard comes up with the sheet.
        field.post(() -> {
            field.requestFocus();
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        });
    }

    /** A full width button for a sheet. */
    private TextView sheetButton(String s, boolean primary) {
        TextView b = Fluid.text(activity, s, 16, primary ? Color.WHITE : textColor, Fluid.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Fluid.pill(primary ? accent : innerBg));
        b.setClickable(true);
        b.setFocusable(true);
        pressable(b);
        return b;
    }

    /** A button for a sheet with a glyph before its label. */
    private LinearLayout sheetAction(String label, String glyph, boolean primary) {
        return actionButton(label, glyph, primary);
    }

    /** The sheet to paste a code: Paste reads the clipboard and loads it right away. */
    private void loadSheet() {
        LinearLayout card = openSheet("Load a build", true);
        card.addView(sheetText("Paste a code someone shared. It opens in the garage first, "
                + "and nothing changes until you tap Apply."));
        android.widget.EditText field = field("SS21-G1-…", 16);
        field.setTypeface(Typeface.MONOSPACE);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        field.setContentDescription("Build code");
        card.addView(field, below(16));
        TextView error = text("", 13, bad, false);
        error.setPadding(dp(4), dp(8), dp(4), 0);
        error.setVisibility(View.GONE);
        card.addView(error);
        LinearLayout paste = sheetAction("Paste", "paste", false);
        TextView load = sheetButton("Load", true);
        card.addView(sheetButtons(paste, load), below(14));

        Runnable tryLoad = () -> {
            String text = field.getText().toString();
            try {
                Map<String, Integer> values = loadable(BuildCode.decode(text));
                String code = BuildCode.encode(values);
                String name = nameFor(text, code, values);
                closeSheet();
                loadBuild(name, code, values);
            } catch (BuildCode.BadCode e) {
                error.setText(e.getMessage());
                error.setVisibility(View.VISIBLE);
                field.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
        };
        load.setOnClickListener(v -> tryLoad.run());
        field.setOnEditorActionListener((v, actionId, event) -> {
            tryLoad.run();
            return true;
        });
        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (error.getVisibility() != View.GONE) error.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        paste.setOnClickListener(v -> {
            android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                    activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            android.content.ClipData clip = clipboard != null ? clipboard.getPrimaryClip() : null;
            CharSequence pasted = clip != null && clip.getItemCount() > 0 ? clip.getItemAt(0).coerceToText(activity) : null;
            if (pasted == null || pasted.length() == 0) {
                error.setText("Nothing to paste: copy a build code first.");
                error.setVisibility(View.VISIBLE);
                return;
            }
            // A whole shared message: keep its name, show only the code.
            String code = BuildCode.find(pasted.toString());
            pendingPaste = pasted.toString();
            field.setText(code != null ? code : pasted.toString());
            field.setSelection(field.getText().length());
            if (code != null) tryLoad.run();
        });
    }

    /** The share sheet: the build, its code to copy, and Send to share it with its name. */
    private void openShare(String name, String code, Map<String, Integer> values) {
        LinearLayout card = openSheet("Share “" + name + "”", false);
        View preview = realStage(values, 360, dp(18), false);
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(140));
        previewLp.topMargin = dp(14);
        card.addView(preview, previewLp);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackground(round(innerBg, dp(20)));
        box.setPadding(dp(10), dp(16), dp(10), dp(14));
        TextView label = cond("Build code", 11, faintColor);
        box.addView(label);
        TextView codeText = text(code, 18, textColor, true);
        codeText.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        codeText.setGravity(Gravity.CENTER);
        codeText.setPadding(0, dp(8), 0, 0);
        box.addView(codeText);
        TextView say = text("Holds every tuning value. Paste it into any garage.", 12, subColor, false);
        say.setGravity(Gravity.CENTER);
        say.setPadding(0, dp(8), 0, 0);
        box.addView(say);
        card.addView(box, below(14));

        // With Community themes: for everyone, after a look. Not saved first: sending is enough.
        boolean community = app.southstar21.extension.instagram.community.CommunityPatch.isIncluded();
        if (community) {
            LinearLayout everyone = sheetAction("Share to Community", "send", true);
            everyone.setOnClickListener(v -> {
                closeSheet();
                // Once this sheet has gone down.
                handler.postDelayed(() -> app.southstar21.extension.instagram.community.Community
                        .shareBuild(activity, name, code), 280);
            });
            LinearLayout.LayoutParams everyoneLp = below(14);
            everyoneLp.height = dp(52);
            card.addView(everyone, everyoneLp);
        }
        LinearLayout copy = sheetAction("Copy", "copy", false);
        copy.setOnClickListener(v -> copyCode(code, (TextView) copy.getChildAt(1)));
        LinearLayout send = sheetAction("Send", "share", !community);
        send.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(android.content.Intent.EXTRA_TEXT, BuildCode.message(name, code));
            try {
                activity.startActivity(android.content.Intent.createChooser(intent, "Share “" + name + "”"));
            } catch (RuntimeException ignored) {
                // Nothing to share with: the code is still there to copy.
            }
        });
        card.addView(sheetButtons(copy, send), below(community ? 10 : 14));
    }

    // endregion

    // region Styles

    private PresetTiles presetStrip;

    /** The starter builds, as a row of tiles. */
    private View presets() {
        presetStrip = new PresetTiles();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(16), 0, dp(16), 0);
        presetStrip.setLayoutParams(lp);
        return presetStrip;
    }

    private static void tick(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /** A build's name: the starter build it matches, or "My build". */
    private static String buildLabel(Map<String, Integer> values) {
        String preset = NavbarStyle.presetMatching(values);
        return preset != null ? preset : "My build";
    }

    private static Map<String, Integer> presetValues(String name) {
        Map<String, Integer> values = NavbarStyle.defaultValues();
        Map<String, Integer> preset = NavbarStyle.PRESETS.get(name);
        if (preset != null) values.putAll(preset);
        return values;
    }

    /**
     * The starter builds as tiles: each its bar on a small still stage over a poster, its name
     * under it. Tap one to load it; slide a finger across them and the stage shows each build
     * under it, keeping the one you let go on.
     */
    /** What a {@link Scrub} drives: a slide across a row or grid of options, previewing each. */
    private interface ScrubHost {
        void scrubStart(float x, float y);

        void scrubMove(float x, float y);

        /** @param keep let go on an option (keep it), or the page took the touch (go back). */
        void scrubEnd(boolean keep);
    }

    /**
     * Tells sliding across options from scrolling the page. A finger that lands on the options
     * doesn't take the touch yet: moving up or down scrolls the page, moving sideways or holding
     * still a moment starts the slide (and only then does the page stop scrolling), and a tap
     * picks the option under it.
     */
    private final class Scrub {
        private static final long HOLD_MS = 220;
        private final View view;
        private final ScrubHost host;
        private final int slop;
        private boolean on;
        private float downX, downY, lastX, lastY;
        private final Runnable hold = this::begin;

        Scrub(View view, ScrubHost host) {
            this.view = view;
            this.host = host;
            this.slop = android.view.ViewConfiguration.get(activity).getScaledTouchSlop();
        }

        private void begin() {
            if (on) return;
            on = true;
            android.view.ViewParent parent = view.getParent();
            if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
            host.scrubStart(lastX, lastY);
        }

        boolean onTouch(MotionEvent e) {
            float x = e.getX(), y = e.getY();
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    on = false;
                    downX = lastX = x;
                    downY = lastY = y;
                    handler.postDelayed(hold, HOLD_MS);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    lastX = x;
                    lastY = y;
                    if (on) {
                        host.scrubMove(x, y);
                        return true;
                    }
                    float dx = Math.abs(x - downX), dy = Math.abs(y - downY);
                    if (dx > slop && dx >= dy) {
                        handler.removeCallbacks(hold);
                        begin();
                        host.scrubMove(x, y);
                    } else if (dy > slop) {
                        // A scroll: the page takes it from here.
                        handler.removeCallbacks(hold);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    handler.removeCallbacks(hold);
                    lastX = x;
                    lastY = y;
                    // A tap picks what's under the finger, the same as a slide that ends there.
                    begin();
                    host.scrubEnd(true);
                    on = false;
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(hold);
                    if (on) host.scrubEnd(false);
                    on = false;
                    return true;
                default:
                    return true;
            }
        }
    }

    /** How far the ring around the loaded starter build sits outside its tile, in dp. */
    private static final float RING_OUT = 4.5f;

    private final class PresetTiles extends FrameLayout {
        private final List<String> names = new ArrayList<>(NavbarStyle.PRESETS.keySet());
        private final List<View> tiles = new ArrayList<>();
        private final List<TextView> labels = new ArrayList<>();
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int hover = -1;
        private Map<String, Integer> atDown;
        private String wasName;
        /** The starter build the draft is, as last drawn; "" for none. */
        private String shown;

        PresetTiles() {
            super(activity);
            setWillNotDraw(false);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(2.5f * density);
            ring.setColor(accent);
            for (int i = 0; i < names.size(); i++) {
                // A plain tile until the garage has opened: see build().
                View tile = new View(activity);
                tile.setBackground(round(0xFF0B0F14, dp(18)));
                tiles.add(tile);
                addView(tile);
                TextView label = Fluid.text(activity, names.get(i), 12, subColor, Fluid.MEDIUM);
                label.setGravity(Gravity.CENTER);
                label.setSingleLine(true);
                labels.add(label);
                addView(label);
            }
            setContentDescription("Starter builds");
        }

        private boolean built;

        /**
         * Puts each build's still on its tile. Once the garage has opened, so the stills don't
         * draw their glass during its opening; they're built one a frame, then kept as pictures.
         */
        void build() {
            if (built) return;
            built = true;
            for (int i = 0; i < names.size(); i++) {
                Builds.Stage still = Builds.stage(activity, BuildCode.encode(presetValues(names.get(i))), 220,
                        dp(18), false);
                if (still == null) continue;
                still.poster(i);
                View old = tiles.get(i);
                removeView(old);
                tiles.set(i, still.view);
                addView(still.view);
            }
            requestLayout();
        }

        /** Room on each side for the ring around the first and last tiles. */
        private int edge() {
            return Math.round(RING_OUT * density + ring.getStrokeWidth());
        }

        private int tileSize(int width) {
            int n = names.size();
            return Math.max(dp(36), Math.min(dp(72), (width - 2 * edge() - (n - 1) * dp(10)) / n));
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int w = MeasureSpec.getSize(widthSpec);
            int size = tileSize(w);
            int cell = w / Math.max(1, names.size());
            for (int i = 0; i < names.size(); i++) {
                tiles.get(i).measure(MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY));
                labels.get(i).measure(MeasureSpec.makeMeasureSpec(cell, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            }
            int labelH = labels.isEmpty() ? 0 : labels.get(0).getMeasuredHeight();
            setMeasuredDimension(w, dp(6) + size + dp(8) + labelH + dp(6));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int w = r - l, n = names.size();
            int size = tileSize(w);
            int edge = edge();
            int gap = n > 1 ? (w - 2 * edge - n * size) / (n - 1) : 0;
            int cell = w / Math.max(1, n);
            for (int i = 0; i < n; i++) {
                int x = edge + i * (size + gap), top = dp(6);
                tiles.get(i).layout(x, top, x + size, top + size);
                tiles.get(i).setPivotX(size / 2f);
                tiles.get(i).setPivotY(size / 2f);
                int cx = x + size / 2, lt = top + size + dp(8);
                int lx = Math.max(0, Math.min(w - cell, cx - cell / 2));
                labels.get(i).layout(lx, lt, lx + cell, lt + labels.get(i).getMeasuredHeight());
            }
        }

        /** Rings the starter build the draft is, and names it in the accent. */
        void update() {
            String current = NavbarStyle.presetMatching(draft);
            String now = current != null ? current : "";
            if (now.equals(shown)) return;
            shown = now;
            for (int i = 0; i < names.size(); i++) {
                boolean on = names.get(i).equals(current);
                labels.get(i).setTextColor(on ? accentInk : subColor);
                labels.get(i).setTypeface(on ? Fluid.BOLD : Fluid.MEDIUM);
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int i = names.indexOf(shown);
            if (i < 0) return;
            View tile = tiles.get(i);
            float out = RING_OUT * density;
            rect.set(tile.getLeft() - out, tile.getTop() - out, tile.getRight() + out, tile.getBottom() + out);
            float r = dp(18) + out;
            canvas.drawRoundRect(rect, r, r, ring);
        }

        // To TalkBack: the build loaded, and an action to load each of them.
        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            if (Build.VERSION.SDK_INT >= 30) info.setStateDescription(buildLabel(draft));
            for (int i = 0; i < names.size(); i++) {
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(ACTION_BASE + i, "Load " + names.get(i)));
            }
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            int i = action - ACTION_BASE;
            if (i < 0 || i >= names.size()) return super.performAccessibilityAction(action, arguments);
            setAll(presetValues(names.get(i)));
            return true;
        }

        /** Ids for the load-a-build actions; any not used by Android's own. */
        private static final int ACTION_BASE = 0x7f5a1000;

        private int indexAt(float x) {
            int n = names.size();
            return Math.max(0, Math.min(n - 1, (int) (x / Math.max(1f, getWidth() / (float) n))));
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            return scrub.onTouch(e);
        }

        private final Scrub scrub = new Scrub(this, new ScrubHost() {
            @Override
            public void scrubStart(float x, float y) {
                handler.removeCallbacks(unfocus);
                stopSweep();
                atDown = new HashMap<>(draft);
                wasName = buildLabel(atDown);
                syncWipe();
                hoverAt(x);
            }

            @Override
            public void scrubMove(float x, float y) {
                hoverAt(x);
            }

            @Override
            public void scrubEnd(boolean keep) {
                // The build under the finger is already on the stage: letting go keeps it.
                setHover(-1);
                hideChip();
                if (keep) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                else if (atDown != null) setAll(atDown);
                releaseFocus();
            }
        });

        /** The tile under the finger dips a little; the one it left eases back. */
        private void setHover(int i) {
            if (i == hover) return;
            if (hover >= 0) {
                tiles.get(hover).animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(EASE).start();
            }
            hover = i;
            if (i >= 0) tiles.get(i).animate().scaleX(0.92f).scaleY(0.92f).setDuration(120).setInterpolator(EASE).start();
        }

        /** Puts the build under the finger on the stage, with its name above the finger. */
        private void hoverAt(float x) {
            int i = indexAt(x);
            String name = names.get(i);
            if (i != hover) {
                if (hover != -1) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                setHover(i);
                setAll(presetValues(name));
            }
            View tile = tiles.get(i);
            showChip(this, (tile.getLeft() + tile.getRight()) / 2f, name, name.equals(wasName) ? "now" : "was " + wasName);
        }
    }

    // endregion

    // region Stats

    private static int clamp(double v) {
        return (int) Math.max(0, Math.min(100, Math.round(v)));
    }

    /** Frost, clarity, shine and performance, from a look's values: a rough guide, like a car's. */
    private static int[] statsOf(Map<String, Integer> v) {
        double blur = get(v, LiquidGlassNavBarPatch.BLUR_RADIUS), opac = get(v, NavbarStyle.OPACITY);
        double edge = get(v, NavbarStyle.EDGE_CLARITY), rim = get(v, NavbarStyle.RIM);
        double glare = get(v, NavbarStyle.GLARE), vib = get(v, NavbarStyle.VIBRANCY);
        double refr = get(v, LiquidGlassNavBarPatch.REFRACTION);
        boolean tilt = get(v, LiquidGlassNavBarPatch.TILT_LIGHT) != 0;
        boolean ss = get(v, LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE) != 0;
        return new int[]{
                clamp(blur / 40 * 70 + opac * 0.3),
                clamp((100 - opac) * 0.45 + edge * 0.35 + (1 - blur / 40) * 20),
                clamp(rim / 200 * 40 + glare * 0.25 + (vib - 50) / 150 * 20 + (tilt ? 15 : 0)),
                clamp(100 - blur / 40 * 30 - refr * 0.25 - (tilt ? 15 : 0) - (ss ? 12 : 0) - Math.max(0, vib - 100) / 10)
        };
    }

    private static int get(Map<String, Integer> values, Setting setting) {
        Integer v = values.get(setting.key);
        return v != null ? v : 0;
    }

    /**
     * Performance as a bar: what's on the bar now, with the draft's gain in green or loss in red.
     * (The other stats, Frost, Clarity and Shine, are still worked out but not shown.)
     */
    private final class Stats extends View {
        private final String[] names = {"Frost", "Clarity", "Shine", "Performance"};
        /** Which of the stats show. */
        private final int[] shown = {3};
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float[] shownNow = new float[4], shownWas = new float[4];
        private int[] now = new int[4], was = new int[4];
        private boolean first = true;
        private long lastFrame;

        Stats() {
            super(activity);
        }

        void update() {
            int[] n = statsOf(draft), w = statsOf(saved);
            if (!first && java.util.Arrays.equals(n, now) && java.util.Arrays.equals(w, was)) return;
            now = n;
            was = w;
            if (first) {
                first = false;
                for (int i = 0; i < 4; i++) {
                    shownNow[i] = n[i];
                    shownWas[i] = w[i];
                }
            }
            invalidate();
            setContentDescription(describe());
        }

        /** Moves the bars a step toward their values; true while they're still moving. */
        private boolean step() {
            long t = System.nanoTime();
            float dt = lastFrame == 0 ? 0.016f : Math.min(0.05f, (t - lastFrame) / 1e9f);
            lastFrame = t;
            float k = 1f - (float) Math.exp(-dt * 14f);
            boolean moving = false;
            for (int i = 0; i < 4; i++) {
                shownNow[i] += (now[i] - shownNow[i]) * k;
                shownWas[i] += (was[i] - shownWas[i]) * k;
                if (Math.abs(now[i] - shownNow[i]) > 0.2f || Math.abs(was[i] - shownWas[i]) > 0.2f) moving = true;
                else {
                    shownNow[i] = now[i];
                    shownWas[i] = was[i];
                }
            }
            return moving;
        }

        private String describe() {
            StringBuilder s = new StringBuilder();
            for (int i : shown) s.append(names[i]).append(' ').append(now[i]).append(". ");
            return s.toString();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (step()) postInvalidateOnAnimation();
            else lastFrame = 0;
            float colW = getWidth();
            for (int i : shown) {
                float x = 0f, y = 0f;
                paint.setTypeface(Fluid.MEDIUM);
                paint.setTextSize(12.5f * density);
                paint.setTextAlign(Paint.Align.LEFT);
                paint.setColor(subColor);
                canvas.drawText(names[i], x, y + 12 * density, paint);
                paint.setTypeface(Fluid.BOLD);
                paint.setTextSize(12 * density);
                paint.setTextAlign(Paint.Align.RIGHT);
                paint.setColor(textColor);
                String value = String.valueOf(now[i]);
                canvas.drawText(value, x + colW, y + 12 * density, paint);
                int d = now[i] - was[i];
                if (d != 0) {
                    paint.setColor(d > 0 ? good : bad);
                    canvas.drawText((d > 0 ? "+" : "") + d + "  ", x + colW - paint.measureText(value), y + 12 * density, paint);
                }
                float barY = y + 18 * density, barH = 5 * density;
                rect.set(x, barY, x + colW, barY + barH);
                paint.setColor(trackColor);
                canvas.drawRoundRect(rect, barH / 2, barH / 2, paint);
                float a = shownWas[i], b = shownNow[i];
                float lo = Math.min(a, b), hi = Math.max(a, b);
                rect.set(x, barY, x + colW * lo / 100f, barY + barH);
                paint.setColor(pal.dark ? 0xFFE5E5EA : 0xFF6A6A74);
                canvas.drawRoundRect(rect, barH / 2, barH / 2, paint);
                if (hi - lo > 0.3f) {
                    rect.set(x + colW * lo / 100f, barY, x + colW * hi / 100f, barY + barH);
                    paint.setColor(b > a ? good : (bad & 0x00FFFFFF) | 0xB3000000);
                    canvas.drawRoundRect(rect, barH / 2, barH / 2, paint);
                }
            }
        }
    }

    // endregion

    // region Categories and parts

    private Fluid.Segmented categorySeg;
    /** Under the Tune card: what to know about the category's settings. */
    private TextView footnote;
    /** The setting whose value is being typed, or null. */
    private Part typing;

    private static final String SLIDERS_NOTE = " The mark on each slider is stock. Tap a value to type one.";
    private static final String[] NOTES = {
            "Blur needs Android 12, refraction Android 13." + SLIDERS_NOTE,
            "Clear edge shows in dark mode and end glare in light: touching one switches the stage."
                    + SLIDERS_NOTE,
            "Slide across the colors to preview each, and let go on the one you want. Custom opens a color wheel.",
            "Sizes are in dp, like the rest of Android." + SLIDERS_NOTE,
            "Tap the tabs on the stage to move the selection." + SLIDERS_NOTE,
            "Press and hold a tab on the stage to feel it." + SLIDERS_NOTE,
    };

    private View categories() {
        FrameLayout box = new FrameLayout(activity);
        box.setPadding(dp(16), 0, dp(16), 0);
        categorySeg = new Fluid.Segmented(activity, pal, CATEGORIES, 0, 40, 12);
        categorySeg.setListener(this::showCategory);
        box.addView(categorySeg, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        return box;
    }

    private void showCategory(int index) {
        category = index;
        // A shorter category would end the page above where it's scrolled to, and the page
        // would drop in one jump: the room at the end takes over the old settings' height
        // first, and gives it up only as far as it's out of sight (see fitTail).
        if (tail != null) {
            ViewGroup.LayoutParams lp = tail.getLayoutParams();
            lp.height += partsList.getHeight();
            tail.setLayoutParams(lp);
        }
        partsList.removeAllViews();
        refreshers.clear();
        for (Part part : parts.get(index)) partsList.addView(partView(part));
        // The new settings' texts and warnings come from the draft as it is now.
        for (Runnable r : refreshers) r.run();
        footnote.setText(NOTES[Math.min(index, NOTES.length - 1)]);
        // Keep the category row in view: back up to it if the old category was scrolled past it.
        int top = categoryRow.getTop() - stageCover();
        if (partsScroll.getScrollY() > top) partsScroll.smoothScrollTo(0, Math.max(0, top));
        partsScroll.post(this::fitTail);
        // The new settings rise in one after another.
        for (int i = 0; i < partsList.getChildCount(); i++) {
            View child = partsList.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(dp(12));
            child.animate().alpha(1f).translationY(0f).setStartDelay(i * 35L).setDuration(320).setInterpolator(EASE).start();
        }
    }

    private View partView(Part part) {
        Setting s = part.setting;
        // Touching a setting anywhere points the stage at it, for as long as it's touched.
        LinearLayout box = new LinearLayout(activity) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) setFocus(part);
                boolean handled = super.dispatchTouchEvent(e);
                // A touch nothing in here takes (between two cards) gets no up or cancel: let go now.
                boolean ends = a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL
                        || a == MotionEvent.ACTION_DOWN && !handled;
                if (ends && typing != part) releaseFocus();
                return handled;
            }
        };
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(6), dp(16), dp(6));
        box.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        if (s == LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE) return styleCards(box, part);
        if (s instanceof IntSetting) return sliderPart(box, part, (IntSetting) s);
        if (s instanceof ChoiceSetting) return swatchPart(box, part, (ChoiceSetting) s);
        return switchPart(box, part, (BooleanSetting) s);
    }

    private TextView badge(Part part) {
        if (part.minSdk == 0 || Build.VERSION.SDK_INT >= part.minSdk) return null;
        TextView b = Fluid.text(activity, "Android " + (part.minSdk == 31 ? "12"
                : part.minSdk == 33 ? "13" : String.valueOf(part.minSdk)) + "+", 10, Color.WHITE, Fluid.BOLD);
        b.setBackground(Fluid.pill(warn));
        b.setPadding(dp(7), dp(2), dp(7), dp(2));
        b.setContentDescription("Needs a newer Android, so it won't show on this phone");
        return b;
    }

    /** Play: runs the setting from its value up to the top, down to the bottom and back. */
    private View playButton(Part part, IntSetting s) {
        View play = new View(activity) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path tri = new Path();
            private final RectF square = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                boolean on = sweeping == part;
                p.setColor(on ? accent : trackColor);
                float c = getWidth() / 2f, d = density;
                canvas.drawCircle(c, c, c, p);
                p.setColor(on ? Color.WHITE : textColor);
                if (on) {
                    // Playing: a stop, which a tap is.
                    square.set(c - 4.5f * d, c - 4.5f * d, c + 4.5f * d, c + 4.5f * d);
                    canvas.drawRoundRect(square, 1.5f * d, 1.5f * d, p);
                    return;
                }
                tri.reset();
                tri.moveTo(c - 3.5f * d, c - 5.5f * d);
                tri.lineTo(c + 5.5f * d, c);
                tri.lineTo(c - 3.5f * d, c + 5.5f * d);
                tri.close();
                canvas.drawPath(tri, p);
            }
        };
        play.setContentDescription("Show what " + s.title + " does");
        play.setOnClickListener(v -> startSweep(part, s));
        Fluid.press(play, 0.9f, 0.84f);
        refreshers.add(play::invalidate);
        return play;
    }

    /** Puts the cursor in a value and brings up the number keyboard. */
    private void editValue(android.widget.EditText field) {
        field.requestFocus();
        field.selectAll();
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
    }

    private void hideKeyboard(View view) {
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    /**
     * A slider setting: a thick pill with its name inside and its value at the end (tap the value
     * to type one), Play beside it, and under it its two ends with the stock value between them,
     * which a tap goes back to.
     */
    private View sliderPart(LinearLayout box, Part part, IntSetting s) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        SliderBox slider = new SliderBox(part, s);
        row.addView(slider, new LinearLayout.LayoutParams(0, dp(44), 1f));
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        playLp.leftMargin = dp(8);
        row.addView(playButton(part, s), playLp);
        box.addView(row);

        LinearLayout ends = new LinearLayout(activity);
        ends.setGravity(Gravity.CENTER_VERTICAL);
        ends.setPadding(dp(14), dp(3), dp(14 + 52), 0);
        TextView lo = Fluid.text(activity, part.lo, 11, subColor, Fluid.MEDIUM);
        lo.setSingleLine(true);
        ends.addView(lo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView badge = badge(part);
        if (badge != null) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.rightMargin = dp(4);
            ends.addView(badge, blp);
        }
        TextView stockText = Fluid.text(activity, "Stock " + format(s, s.getDefault()), 11, faintColor, Fluid.MEDIUM);
        stockText.setGravity(Gravity.CENTER);
        stockText.setPadding(dp(6), dp(3), dp(6), dp(3));
        stockText.setContentDescription("Back to stock, " + format(s, s.getDefault()));
        stockText.setOnClickListener(v -> {
            if (value(s) == s.getDefault()) return;
            setFocus(part);
            set(s, s.getDefault());
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            releaseFocus();
        });
        ends.addView(stockText);
        TextView hi = Fluid.text(activity, part.hi, 11, subColor, Fluid.MEDIUM);
        hi.setSingleLine(true);
        hi.setGravity(Gravity.END);
        ends.addView(hi, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(ends);

        View hint = maskHint(part);
        if (hint != null) box.addView(hint);

        int[] last = {Integer.MIN_VALUE};
        refreshers.add(() -> {
            int v = value(s);
            if (v == last[0]) return;
            last[0] = v;
            slider.slider.setValue(v);
            if (!slider.field.hasFocus()) slider.field.setText(String.valueOf(v));
            stockText.setTextColor(v == s.getDefault() ? faintColor : accentInk);
        });
        return box;
    }

    /**
     * A setting's pill slider, with its value typed in place: a tap on the value at its end opens
     * a field there; a tap anywhere else, or a drag, sets it as usual. Dragging shows the value and
     * what it was over the finger, and snaps to stock close to it.
     */
    private final class SliderBox extends FrameLayout {
        final Fluid.PillSlider slider;
        final android.widget.EditText field;
        private final LinearLayout editor;
        private final Part part;
        private final IntSetting s;
        private final int slop;
        private float downX, downY;
        private long downAt;
        private boolean touching;
        private int atDown;

        SliderBox(Part part, IntSetting s) {
            super(activity);
            this.part = part;
            this.s = s;
            slop = android.view.ViewConfiguration.get(activity).getScaledTouchSlop();
            slider = new Fluid.PillSlider(activity, pal, s.title, s.min, s.max, value(s));
            slider.setFormat(v -> format(s, v));
            slider.setStock(s.getDefault());
            int snap = Math.max(1, Math.round((s.max - s.min) * 0.03f));
            slider.setListener((v, fromUser) -> {
                if (!fromUser) return;
                // Keeps the stage on it for as long as it moves.
                setFocus(part);
                if (v != s.getDefault() && Math.abs(v - s.getDefault()) <= snap) {
                    v = s.getDefault();
                    slider.setValue(v);
                }
                set(s, v);
                if (touching) {
                    showChip(slider, chipX(v), format(s, v), v == atDown ? "no change" : "was " + format(s, atDown));
                }
            });
            slider.setOnRelease(() -> {
                hideChip();
                // Without a touch, from TalkBack: the box isn't there to let go of the focus.
                if (!touching) releaseFocus();
            });
            slider.setAccessibilityDelegate(new AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.addAction(new AccessibilityNodeInfo.AccessibilityAction(TYPE_ACTION, "Type a value"));
                    if (Build.VERSION.SDK_INT >= 24) {
                        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);
                    }
                }

                @Override
                public boolean performAccessibilityAction(View host, int action, Bundle args) {
                    if (action == TYPE_ACTION) {
                        openEditor();
                        return true;
                    }
                    if (Build.VERSION.SDK_INT >= 24 && action == android.R.id.accessibilityActionSetProgress
                            && args != null) {
                        int to = Math.round(args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE));
                        setFocus(part);
                        set(s, Math.max(s.min, Math.min(s.max, to)));
                        releaseFocus();
                        return true;
                    }
                    return super.performAccessibilityAction(host, action, args);
                }
            });
            addView(slider, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            // The value being typed: an accent pill over the slider's value.
            editor = new LinearLayout(activity);
            editor.setGravity(Gravity.CENTER_VERTICAL);
            editor.setBackground(Fluid.pill(accent));
            editor.setPadding(dp(12), 0, dp(12), 0);
            field = new android.widget.EditText(activity);
            field.setBackground(null);
            field.setPadding(0, 0, 0, 0);
            field.setIncludeFontPadding(false);
            field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            field.setTextColor(Color.WHITE);
            field.setTypeface(Fluid.BOLD);
            field.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            field.setSingleLine(true);
            field.setSelectAllOnFocus(true);
            field.setHighlightColor(0x66FFFFFF);
            field.setMinWidth(dp(14));
            if (Build.VERSION.SDK_INT >= 29) {
                GradientDrawable cursor = new GradientDrawable();
                cursor.setColor(Color.WHITE);
                cursor.setSize(dp(2), dp(18));
                field.setTextCursorDrawable(cursor);
            }
            field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                    | (s.min < 0 ? android.text.InputType.TYPE_NUMBER_FLAG_SIGNED : 0));
            field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
            // Only numbers in the setting's range can be typed: a key that would go over the top
            // (or under 0) does nothing. One still on its way up to a higher minimum, like the 4 of
            // 48, is let through and lifted to the minimum when typing ends.
            field.setFilters(new android.text.InputFilter[]{(source, start, end, dest, dstart, dend) -> {
                String next = dest.subSequence(0, dstart) + source.subSequence(start, end).toString()
                        + dest.subSequence(dend, dest.length());
                if (next.isEmpty() || (s.min < 0 && next.equals("-"))) return null;
                try {
                    long v = Long.parseLong(next);
                    if (v > s.max || v < Math.min(0, s.min) || next.length() > String.valueOf(s.max).length() + 1) return "";
                    return null;
                } catch (NumberFormatException e) {
                    return "";
                }
            }});
            field.setContentDescription(s.title + ", type a value from " + s.min + " to " + s.max);
            field.setText(String.valueOf(value(s)));
            editor.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            TextView unit = Fluid.text(activity, "%".equals(s.unit) ? "%" : " " + s.unit, 15, Color.WHITE, Fluid.BOLD);
            editor.addView(unit);
            editor.setVisibility(View.GONE);
            FrameLayout.LayoutParams editorLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34),
                    Gravity.END | Gravity.CENTER_VERTICAL);
            editorLp.rightMargin = dp(5);
            addView(editor, editorLp);

            Runnable commit = () -> {
                String typed = field.getText().toString().trim();
                int v = value(s);
                try {
                    v = Math.max(s.min, Math.min(s.max, Integer.parseInt(typed)));
                } catch (NumberFormatException ignored) {
                }
                field.setText(String.valueOf(v));
                if (v != value(s)) {
                    setFocus(part);
                    set(s, v);
                }
                if (typing == part) typing = null;
                if (focus == part) releaseFocus();
            };
            // The stage follows as you type, once the number is in range.
            field.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence c, int a, int b, int n) {
                }

                @Override
                public void onTextChanged(CharSequence c, int a, int b, int n) {
                }

                @Override
                public void afterTextChanged(android.text.Editable e) {
                    // A digit typed after a lone 0 replaces it: 0 then 5 is 5, not 05.
                    int zeros = 0;
                    while (zeros < e.length() - 1 && e.charAt(zeros) == '0') zeros++;
                    if (zeros > 0) {
                        e.delete(0, zeros);
                        return;
                    }
                    if (!field.hasFocus()) return;
                    try {
                        int v = Integer.parseInt(e.toString().trim());
                        if (v >= s.min && v <= s.max && v != value(s)) {
                            setFocus(part);
                            set(s, v);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            });
            field.setOnEditorActionListener((v, action, event) -> {
                field.clearFocus();
                return true;
            });
            field.setOnFocusChangeListener((v, has) -> {
                if (has) return;
                commit.run();
                hideKeyboard(field);
                editor.animate().cancel();
                editor.setVisibility(View.GONE);
            });
        }

        /** Where value {@code v} sits along the slider, for the chip over it. */
        private float chipX(int v) {
            float h = slider.getHeight();
            float f = s.max == s.min ? 0f : (v - s.min) / (float) (s.max - s.min);
            return h / 2f + f * (slider.getWidth() - h);
        }

        void openEditor() {
            typing = part;
            setFocus(part);
            field.setText(String.valueOf(value(s)));
            editor.setVisibility(View.VISIBLE);
            editor.setScaleX(0.8f);
            editor.setScaleY(0.8f);
            editor.setAlpha(0f);
            editor.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(260).setInterpolator(SPRING).start();
            editValue(field);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            if (editor.getVisibility() == View.VISIBLE) return super.dispatchTouchEvent(e);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX();
                    downY = e.getY();
                    downAt = e.getEventTime();
                    touching = true;
                    stopSweep();
                    setFocus(part);
                    atDown = value(s);
                    if (super.dispatchTouchEvent(e)) return true;
                    // Not taken (a disabled slider): no up will come to let go.
                    touching = false;
                    releaseFocus();
                    return false;
                case MotionEvent.ACTION_UP: {
                    boolean tap = Math.abs(e.getX() - downX) < slop && Math.abs(e.getY() - downY) < slop
                            && e.getEventTime() - downAt < android.view.ViewConfiguration.getLongPressTimeout();
                    if (tap && e.getX() > getWidth() - dp(76)) {
                        // On the value: type one, instead of setting the slider to the far end.
                        MotionEvent cancel = MotionEvent.obtain(e);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(cancel);
                        cancel.recycle();
                        touching = false;
                        openEditor();
                        return true;
                    }
                    boolean handled = super.dispatchTouchEvent(e);
                    touching = false;
                    return handled;
                }
                case MotionEvent.ACTION_CANCEL: {
                    boolean handled = super.dispatchTouchEvent(e);
                    touching = false;
                    return handled;
                }
                default:
                    return super.dispatchTouchEvent(e);
            }
        }
    }

    /** The id of a slider's "Type a value" action for TalkBack; any not used by Android's own. */
    private static final int TYPE_ACTION = 0x7f5a2000;

    /**
     * One slim line under a setting that another one can hide, the same height either way so
     * dragging the other setting never moves the page: a mark, why it's hidden and a fix while
     * it is; a check and a quiet note while it shows.
     */
    private View maskHint(Part part) {
        if (part.maskedBy == null) return null;
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), 0, 0, 0);
        StatusMark mark = new StatusMark();
        row.addView(mark, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView why = text("", 13, subColor, false);
        // Two lines, so the warning reads whole next to its fix button.
        why.setMaxLines(2);
        why.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams whyLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        whyLp.leftMargin = dp(8);
        row.addView(why, whyLp);
        TextView fix = Fluid.text(activity, part.fixLabel, 12, Color.WHITE, Fluid.BOLD);
        fix.setGravity(Gravity.CENTER);
        fix.setBackground(Fluid.pill(warn));
        fix.setPadding(dp(12), 0, dp(12), 0);
        fix.setOnClickListener(v -> {
            if (masked(part) == null) return;
            setFocus(part);
            set(part.maskedBy, part.fixValue);
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            releaseFocus();
        });
        pressable(fix);
        LinearLayout.LayoutParams fixLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(28));
        fixLp.leftMargin = dp(8);
        row.addView(fix, fixLp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(32));
        lp.topMargin = dp(6);
        row.setLayoutParams(lp);

        boolean[] warned = {masked(part) != null};
        Runnable look = () -> {
            boolean warnNow = warned[0];
            why.setTextColor(warnNow ? warn : subColor);
            fix.setVisibility(warnNow ? View.VISIBLE : View.GONE);
        };
        Runnable update = () -> {
            String hidden = masked(part);
            String text = hidden != null ? hidden
                    : part.maskOk != null ? part.maskOk
                    : "Shows: nothing covers it at " + part.maskedBy.title + " " + format(part.maskedBy, value(part.maskedBy)) + ".";
            if (!text.contentEquals(why.getText())) why.setText(text);
            boolean warnNow = hidden != null;
            if (warnNow == warned[0]) return;
            warned[0] = warnNow;
            mark.set(warnNow, true);
            look.run();
            if (warnNow) {
                fix.setAlpha(0f);
                fix.setScaleX(0.8f);
                fix.setScaleY(0.8f);
                fix.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(240).setInterpolator(SPRING).start();
            }
        };
        mark.set(warned[0], false);
        look.run();
        refreshers.add(update);
        update.run();
        return row;
    }

    /** A small round mark: a "!" or a check, turning from one to the other. */
    private final class StatusMark extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private boolean warn;

        StatusMark() {
            super(activity);
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
            ink.setColor(Color.WHITE);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void set(boolean warn, boolean animate) {
            this.warn = warn;
            animate().cancel();
            if (!animate) {
                setScaleX(1f);
                setScaleY(1f);
                invalidate();
                return;
            }
            setScaleX(0.5f);
            setScaleY(0.5f);
            animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(SPRING).start();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), c = w / 2f, d = density;
            fill.setColor(warn ? GlassGarage.this.warn : good);
            canvas.drawCircle(c, h / 2f, Math.min(w, h) / 2f, fill);
            ink.setStrokeWidth(1.8f * d);
            path.reset();
            if (warn) {
                canvas.drawLine(c, h / 2f - 4 * d, c, h / 2f + 0.5f * d, ink);
                canvas.drawPoint(c, h / 2f + 3.5f * d, ink);
            } else {
                path.moveTo(c - 3.5f * d, h / 2f);
                path.lineTo(c - 1 * d, h / 2f + 2.5f * d);
                path.lineTo(c + 3.8f * d, h / 2f - 2.8f * d);
                canvas.drawPath(path, ink);
            }
        }
    }

    private static void bump(View view) {
        view.animate().cancel();
        view.setScaleX(0.9f);
        view.setScaleY(0.9f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(220).setInterpolator(SPRING).start();
    }

    private View switchPart(LinearLayout box, Part part, BooleanSetting s) {
        box.setPadding(0, 0, 0, 0);
        SpringSwitch toggle = new SpringSwitch(activity, pal.dark, accent);
        toggle.setChecked(value(s) != 0, false);
        toggle.setContentDescription(s.title);
        toggle.setListener(checked -> {
            setFocus(part);
            set(s, checked ? 1 : 0);
            releaseFocus();
        });
        LinearLayout row = Fluid.switchRow(activity, pal, s.title, s.summary, toggle);
        box.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        refreshers.add(() -> {
            boolean on = value(s) != 0;
            if (toggle.isChecked() != on) toggle.setChecked(on, true);
        });
        return box;
    }

    private View swatchPart(LinearLayout box, Part part, ChoiceSetting s) {
        box.setPadding(dp(6), dp(4), dp(6), dp(6));
        Swatches swatches = new Swatches(part, s);
        box.addView(swatches, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        View wheel = customWheel(part, s);
        box.addView(wheel);
        refreshers.add(() -> {
            swatches.invalidate();
            if (Build.VERSION.SDK_INT >= 30) swatches.setStateDescription(format(s, value(s)));
            boolean custom = s.isCustom(value(s));
            if (custom != (wheel.getVisibility() == View.VISIBLE)) {
                wheel.setVisibility(custom ? View.VISIBLE : View.GONE);
                if (custom) {
                    wheel.setAlpha(0f);
                    wheel.animate().alpha(1f).setDuration(220).setInterpolator(EASE).start();
                }
            }
        });
        return box;
    }

    /** The Custom tint's color, as the draft has it. */
    private int customColor(ChoiceSetting s) {
        Integer c = draft.get(s.customKey());
        return (c != null ? c : s.getCustomColor()) | 0xFF000000;
    }

    private int customIndex(ChoiceSetting s) {
        for (int i = 0; i < s.labels.length; i++) if (s.isCustom(i)) return i;
        return -1;
    }

    /** A color wheel and brightness bar for the Custom tint, shown while it's the tint. */
    private View customWheel(Part part, ChoiceSetting s) {
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(10), 0, dp(10), 0);
        ColorWheelView wheel = new ColorWheelView(activity);
        LinearLayout.LayoutParams wheelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        wheelLp.topMargin = dp(10);
        panel.addView(wheel, wheelLp);
        ColorWheelView.BrightnessBar brightness = new ColorWheelView.BrightnessBar(activity);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        barLp.topMargin = dp(6);
        panel.addView(brightness, barLp);
        wheel.attach(brightness);
        wheel.setColor(customColor(s));
        wheel.setListener((color, fromUser) -> {
            if (!fromUser) return;
            draft.put(s.customKey(), color | 0xFF000000);
            int custom = customIndex(s);
            if (custom >= 0 && value(s) != custom) draft.put(s.key, custom);
            changed();
        });
        wheel.setContentDescription("Custom tint color wheel");
        panel.setVisibility(s.isCustom(value(s)) ? View.VISIBLE : View.GONE);
        return panel;
    }

    /**
     * The tints as a grid of circles, five to a row, each named under it and the chosen one ringed
     * with a check. Slide across them to put each on the stage, let go to keep it.
     */
    private final class Swatches extends View {
        private static final int COLUMNS = 5;
        private final Part part;
        private final ChoiceSetting s;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path check = new Path();
        /** The Custom circle's rainbow rim, made once its place is known. */
        private android.graphics.Shader rainbow;
        private int hover = -1;
        private int atDown;

        Swatches(Part part, ChoiceSetting s) {
            super(activity);
            this.part = part;
            this.s = s;
            label.setTextAlign(Paint.Align.CENTER);
            label.setTextSize(12 * density);
            float d = density;
            check.moveTo(-4.2f * d, 0.3f * d);
            check.lineTo(-1.3f * d, 3.2f * d);
            check.lineTo(4.4f * d, -2.8f * d);
            setContentDescription("Tint");
        }

        private float rowHeight() {
            return 74 * density;
        }

        private float centerX(int k) {
            return (k % COLUMNS + 0.5f) * getWidth() / (float) COLUMNS;
        }

        private float centerY(int k) {
            return 14 * density + (k / COLUMNS) * rowHeight() + 20 * density;
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int rows = (s.labels.length + COLUMNS - 1) / COLUMNS;
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(14 * density + rows * rowHeight()));
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            super.onSizeChanged(w, h, oldW, oldH);
            int custom = customIndex(s);
            rainbow = custom < 0 ? null : new android.graphics.SweepGradient(centerX(custom), centerY(custom),
                    new int[]{0xFFFF375F, 0xFFFFD60A, 0xFF30D158, 0xFF0A84FF, 0xFFBF5AF2, 0xFFFF375F}, null);
        }

        // To TalkBack: the tint chosen, and swipes up or down step through the others.
        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            if (Build.VERSION.SDK_INT >= 30) info.setStateDescription(format(s, value(s)));
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            int k = value(s);
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) k++;
            else if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) k--;
            else return super.performAccessibilityAction(action, arguments);
            k = Math.floorMod(k, s.labels.length);
            setFocus(part);
            set(s, k);
            releaseFocus();
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float d = density, r0 = 20 * d;
            int chosen = value(s);
            for (int i = 0; i < s.labels.length; i++) {
                float cx = centerX(i), cy = centerY(i);
                float r = r0 * (i == hover ? 1.12f : 1f);
                boolean on = i == chosen;
                if (on) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2 * d);
                    paint.setColor(accent);
                    canvas.drawCircle(cx, cy, r + 4.5f * d, paint);
                }
                if (i == 0) {
                    // None: an empty ring, struck through.
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.5f * d);
                    paint.setColor(pal.off);
                    canvas.drawCircle(cx, cy, r - 0.75f * d, paint);
                    paint.setStrokeWidth(2 * d);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setColor(bad);
                    float k = 9.2f * d * (r / r0);
                    canvas.drawLine(cx - k, cy + k, cx + k, cy - k, paint);
                    paint.setStrokeCap(Paint.Cap.BUTT);
                } else {
                    int color = s.isCustom(i) ? customColor(s) : s.colorAt(i);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(color);
                    canvas.drawCircle(cx, cy, r, paint);
                    if (s.isCustom(i) && rainbow != null) {
                        // A rainbow rim: this one is any color, picked on a wheel.
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(3 * d);
                        paint.setShader(rainbow);
                        canvas.drawCircle(cx, cy, r - 1.5f * d, paint);
                        paint.setShader(null);
                    } else if (Color.red(color) > 225 && Color.green(color) > 225 && Color.blue(color) > 225) {
                        // White on a light card: a thin edge so it shows.
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(1.5f * d);
                        paint.setColor(pal.off);
                        canvas.drawCircle(cx, cy, r - 0.75f * d, paint);
                    }
                }
                if (on) {
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(0x59000000);
                    canvas.drawCircle(cx, cy, 9 * d, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.2f * d);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setStrokeJoin(Paint.Join.ROUND);
                    paint.setColor(Color.WHITE);
                    canvas.save();
                    canvas.translate(cx, cy);
                    canvas.drawPath(check, paint);
                    canvas.restore();
                    paint.setStrokeCap(Paint.Cap.BUTT);
                }
                label.setTypeface(on ? Fluid.BOLD : Fluid.MEDIUM);
                label.setColor(on ? accentInk : subColor);
                canvas.drawText(s.labels[i], cx, cy + r0 + 8 * d - label.ascent(), label);
            }
        }

        private int optionAt(float x, float y) {
            int col = Math.max(0, Math.min(COLUMNS - 1, (int) (x / Math.max(1f, getWidth() / (float) COLUMNS))));
            int row = Math.max(0, (int) ((y - 4 * density) / rowHeight()));
            return Math.max(0, Math.min(s.labels.length - 1, row * COLUMNS + col));
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            return scrub.onTouch(e);
        }

        private final Scrub scrub = new Scrub(this, new ScrubHost() {
            @Override
            public void scrubStart(float x, float y) {
                atDown = value(s);
                setFocus(part);
                hoverOn(optionAt(x, y));
            }

            @Override
            public void scrubMove(float x, float y) {
                hoverOn(optionAt(x, y));
            }

            @Override
            public void scrubEnd(boolean keep) {
                // The tint under the finger is already on the stage: letting go keeps it.
                if (keep) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                else set(s, atDown);
                hover = -1;
                hideChip();
                releaseFocus();
                invalidate();
            }
        });

        /** Puts the tint under the finger on the stage, with its name above the finger. */
        private void hoverOn(int k) {
            if (k != hover) {
                if (hover != -1) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                hover = k;
                set(s, k);
                invalidate();
            }
            showChip(this, centerX(k), s.labels[k], k == atDown ? "now" : "was " + s.labels[atDown]);
        }
    }

    /** Two cards to pick how a pressed tab moves, each with a radio dot. */
    private View styleCards(LinearLayout box, Part part) {
        box.setPadding(dp(16), dp(10), dp(16), dp(6));
        LinearLayout row = new LinearLayout(activity);
        row.setBaselineAligned(false);
        String[][] cards = {{"iOS", "Grey capsule, glides along the bar"}, {"southstar21", "Swells into a drop, bar leans in"}};
        List<View> views = new ArrayList<>();
        List<RadioDot> dots = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            int on = i;
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout top = new LinearLayout(activity);
            top.setGravity(Gravity.CENTER_VERTICAL);
            RadioDot dot = new RadioDot();
            top.addView(dot, new LinearLayout.LayoutParams(dp(18), dp(18)));
            TextView name = Fluid.text(activity, cards[i][0], 15, textColor, Fluid.BOLD);
            name.setPadding(dp(8), 0, 0, 0);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            top.addView(name);
            card.addView(top);
            TextView sub = Fluid.text(activity, cards[i][1], 12, subColor, Typeface.DEFAULT);
            sub.setLineSpacing(0, 1.2f);
            sub.setPadding(0, dp(6), 0, 0);
            card.addView(sub);
            card.setContentDescription(cards[i][0] + " style: " + cards[i][1]);
            card.setOnClickListener(v -> {
                setFocus(part);
                set(part.setting, on);
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                releaseFocus();
            });
            pressable(card);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i == 1) lp.leftMargin = dp(10);
            row.addView(card, lp);
            views.add(card);
            dots.add(dot);
        }
        box.addView(row);
        int[] last = {-1};
        refreshers.add(() -> {
            int v = value(part.setting);
            if (v == last[0]) return;
            last[0] = v;
            for (int i = 0; i < views.size(); i++) {
                boolean on = i == v;
                GradientDrawable d = new GradientDrawable();
                d.setCornerRadius(dp(18));
                d.setStroke(on ? dp(2) : Math.max(1, dp(1)), on ? accent : pal.off);
                views.get(i).setBackground(d);
                views.get(i).setSelected(on);
                dots.get(i).set(on);
            }
        });
        return box;
    }

    /** A radio button's dot: a ring, filled in the middle while chosen. */
    private final class RadioDot extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean on;

        RadioDot() {
            super(activity);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void set(boolean on) {
            if (this.on == on) return;
            this.on = on;
            if (on) {
                setScaleX(0.7f);
                setScaleY(0.7f);
                animate().scaleX(1f).scaleY(1f).setDuration(300).setInterpolator(SPRING).start();
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float c = getWidth() / 2f, d = density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * d);
            paint.setColor(on ? accent : pal.off);
            canvas.drawCircle(c, c, c - d, paint);
            if (!on) return;
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(c, c, 5 * d, paint);
        }
    }

    // endregion

    // region Focus, caption and annotations

    private void setFocus(Part part) {
        handler.removeCallbacks(unfocus);
        if (part == null) fitStage();
        if (part == focus) {
            updateCaption();
            return;
        }
        focus = part;
        if (part != null && part.dark != null && part.dark != preview.isDark()) {
            setTheme(part.dark, part.dark ? "Switched to Dark: clear edge only shows in dark mode."
                    : "Switched to Light: end glare only shows in light mode.");
        } else if (part != null) {
            themeNote = null;
        }
        // The grid while a setting that bends the backdrop is touched; the picked backdrop after.
        boolean grid = part != null && part.grid;
        boolean backdropChanged = grid != gridOn;
        if (backdropChanged) {
            gridOn = grid;
            preview.garageBackdrop(grid ? 4 : backdrop);
        }
        // Pressed looks show on a press and glide the stage acts out while the setting is touched.
        preview.garageGlide(part != null && part.press);
        zoomEnd(part == null || !part.loupe ? 0 : "leftEnd".equals(part.at) ? -1 : 1);
        updateCaption();
        annotations.invalidate();
        if (backdropChanged) wipeAfterFade();
        else syncWipe();
    }

    /**
     * Retakes the picture of your bar once the stage's backdrop has faded over to the new one:
     * taken at once, it would still show the old backdrop on your bar's side.
     */
    private void wipeAfterFade() {
        handler.removeCallbacks(syncWipe);
        handler.postDelayed(syncWipe, 320);
    }

    private void releaseFocus() {
        handler.removeCallbacks(unfocus);
        if (sweeping != null) return;
        handler.postDelayed(unfocus, UNFOCUS_MS);
    }

    private void updateCaption() {
        Part part = comparing ? null : focus;
        if (part == null) {
            if (caption.getVisibility() == View.VISIBLE) {
                caption.animate().alpha(0f).translationY(-dp(6)).setDuration(160)
                        .withEndAction(() -> caption.setVisibility(View.GONE)).start();
                // Visible once this starts: the hiding's end, cut short, would hide them again.
                for (View b : new View[]{headerShare, headerBack}) {
                    b.setVisibility(View.VISIBLE);
                    b.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(SPRING)
                            .withStartAction(() -> b.setVisibility(View.VISIBLE)).start();
                }
            }
            return;
        }
        int v = value(part.setting);
        captionName.setText(part.title());
        captionValue.setText(format(part.setting, v));
        String say = part.say != null ? part.say.say(v) : "";
        if (part.press) say += " The stage acts it out.";
        // What hides the setting is on its card, with the fix; here only what the stage did and why.
        String note = themeNote != null ? themeNote : part.note;
        if (part.minSdk > 0 && Build.VERSION.SDK_INT < part.minSdk) {
            note = "This phone's Android is too old for it, so it won't show here or on your bar.";
        }
        captionSay.setText(TextUtils.isEmpty(note) ? say : say + " " + note);
        if (caption.getVisibility() != View.VISIBLE) {
            caption.setVisibility(View.VISIBLE);
            caption.setAlpha(0f);
            caption.setTranslationY(-dp(6));
            caption.animate().alpha(1f).translationY(0f).setDuration(220).setInterpolator(EASE).start();
            // The caption takes the top: its buttons make way (a finger is on a setting meanwhile).
            for (View b : new View[]{headerShare, headerBack}) {
                b.animate().alpha(0f).scaleX(0.9f).scaleY(0.9f).setDuration(140).setInterpolator(EASE)
                        .withEndAction(() -> b.setVisibility(View.INVISIBLE)).start();
            }
        }
        caption.setContentDescription(part.title() + ", " + format(part.setting, v) + ". " + say);
    }

    /** The bar's pill, the tab width and the selected capsule, in the stage's coordinates. */
    private final class Geometry {
        final RectF pill = new RectF(), capsule = new RectF();
        float tabW, inner, radius;

        Geometry() {
            update();
        }

        /** Measures again, for the stage as it is now. */
        Geometry update() {
            NavbarStyle st = stageStyle();
            float w = preview.getWidth(), h = preview.getHeight();
            float side = st.sideMarginDp * density;
            float max = 520 * density;
            if (w - 2 * side > max) side = (w - max) / 2;
            float gap = st.bottomGapDp * density, height = st.heightDp * density;
            pill.set(side, h - gap - height, w - side, h - gap);
            radius = height / 2f * st.roundness;
            inner = st.tabInsetDp * density;
            tabW = (pill.width() - 2 * inner) / 5f;
            int sel = preview.selectedTab();
            float cx = pill.left + inner + tabW * (sel + 0.5f);
            float cw = Math.min(tabW + st.selectionWidthDp * density, pill.width());
            float inset = st.selectionInsetDp * density;
            capsule.set(cx - cw / 2, pill.top + inset, cx + cw / 2, pill.bottom - inset);
            return this;
        }
    }

    /**
     * Drawn over the stage while a setting is touched: a dot where it acts (pulsing), a line up
     * to the caption, rulers with their measures for sizes, an outline for shapes, and a shade
     * over everything but the bar for settings that change only the bar.
     */
    private final class Annotations extends View {
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();
        private final DashPathEffect dash;
        private Geometry geometry;

        Annotations() {
            super(activity);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeCap(Paint.Cap.ROUND);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            label.setTextAlign(Paint.Align.CENTER);
            dash = new DashPathEffect(new float[]{4 * density, 4 * density}, 0);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Part part = focus;
            if (part == null || comparing || preview.getWidth() == 0) return;
            // Measured again every frame while it shows, in the same object.
            Geometry g = geometry == null ? (geometry = new Geometry()) : geometry.update();
            float d = density;
            boolean split = compare.showing();

            // Not with the line on the stage: the shade would cover your bar, left of it.
            if (part.dim && !split) {
                path.reset();
                path.setFillType(Path.FillType.EVEN_ODD);
                path.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
                rect.set(g.pill);
                rect.inset(-6 * d, -6 * d);
                path.addRoundRect(rect, g.radius + 6 * d, g.radius + 6 * d, Path.Direction.CW);
                fill.setColor(0x73000000);
                canvas.drawPath(path, fill);
            }

            if (part.dims != null) drawDims(canvas, part.dims, g);
            postInvalidateOnAnimation();
        }

        private void ruler(Canvas canvas, float x1, float y1, float x2, float y2) {
            float d = density;
            line.setColor(ORANGE);
            line.setStrokeWidth(1.5f * d);
            canvas.drawLine(x1, y1, x2, y2, line);
            double a = Math.atan2(y2 - y1, x2 - x1);
            float px = (float) (-Math.sin(a) * 5 * d), py = (float) (Math.cos(a) * 5 * d);
            canvas.drawLine(x1 - px, y1 - py, x1 + px, y1 + py, line);
            canvas.drawLine(x2 - px, y2 - py, x2 + px, y2 + py, line);
        }

        private void tag(Canvas canvas, float x, float y, String text) {
            float d = density;
            label.setTextSize(11 * d);
            float w = label.measureText(text) + 12 * d, h = 18 * d;
            x = Math.max(w / 2 + 4 * d, Math.min(getWidth() - w / 2 - 4 * d, x));
            rect.set(x - w / 2, y - h / 2, x + w / 2, y + h / 2);
            fill.setColor(ORANGE);
            canvas.drawRoundRect(rect, h / 2, h / 2, fill);
            label.setColor(Color.BLACK);
            Paint.FontMetrics fm = label.getFontMetrics();
            canvas.drawText(text, x, y - (fm.ascent + fm.descent) / 2, label);
        }

        private void drawDims(Canvas canvas, String dims, Geometry g) {
            float d = density;
            NavbarStyle st = stageStyle();
            RectF p = g.pill;
            switch (dims) {
                case "h":
                    ruler(canvas, p.left + 18 * d, p.top, p.left + 18 * d, p.bottom);
                    tag(canvas, p.left + 18 * d, p.top - 16 * d, st.heightDp + " dp");
                    break;
                case "side":
                    ruler(canvas, 0, p.centerY(), p.left, p.centerY());
                    ruler(canvas, p.right, p.centerY(), getWidth(), p.centerY());
                    tag(canvas, Math.max(30 * d, p.left / 2), p.top - 16 * d, st.sideMarginDp + " dp");
                    break;
                case "gap":
                    ruler(canvas, getWidth() / 2f, p.bottom, getWidth() / 2f, getHeight() - 1);
                    tag(canvas, getWidth() / 2f + 44 * d, p.bottom + Math.max(9 * d, (getHeight() - p.bottom) / 2), st.bottomGapDp + " dp");
                    break;
                case "round":
                    line.setColor(ORANGE);
                    line.setStrokeWidth(2 * d);
                    canvas.drawRoundRect(p, g.radius, g.radius, line);
                    tag(canvas, p.left + 56 * d, p.top - 16 * d, "corners " + Math.round(g.radius / d) + " dp");
                    break;
                case "tabInset":
                    ruler(canvas, p.left, p.bottom - 8 * d, p.left + g.inner, p.bottom - 8 * d);
                    ruler(canvas, p.right - g.inner, p.bottom - 8 * d, p.right, p.bottom - 8 * d);
                    tag(canvas, p.left + 30 * d, p.top - 16 * d, st.tabInsetDp + " dp");
                    break;
                case "selW":
                    ruler(canvas, g.capsule.left, p.top - 6 * d, g.capsule.right, p.top - 6 * d);
                    tag(canvas, g.capsule.centerX(), p.top - 22 * d, "tab + " + st.selectionWidthDp + " dp");
                    break;
                case "selIn": {
                    float x = g.capsule.centerX();
                    if (st.selectionInsetDp > 0) {
                        ruler(canvas, x, p.top, x, g.capsule.top);
                        ruler(canvas, x, g.capsule.bottom, x, p.bottom);
                    }
                    line.setColor(ORANGE);
                    line.setStrokeWidth(2 * d);
                    float cr = g.capsule.height() / 2f * st.roundness;
                    canvas.drawRoundRect(g.capsule, cr, cr, line);
                    tag(canvas, x, p.top - 16 * d, st.selectionInsetDp + " dp");
                    break;
                }
                default:
                    break;
            }
        }
    }

    // endregion

    // region Close-up

    private FrameLayout zoomLayer;
    /** Which end of the bar the stage is zoomed on (-1 left, 1 right, 0 none), and while it's getting there or back. */
    private int zoomOn;
    private boolean zooming;

    /**
     * Zooms the stage in on one end of the bar ({@code side} -1 left, 1 right, 0 back out), for
     * settings that act on its edge: the line splits the close-up, the bar as it is on the left
     * and the new look on the right.
     */
    private void zoomEnd(int side) {
        if (zoomLayer == null || side == zoomOn) return;
        zoomOn = side;
        float s = 1f, tx = 0f, ty = 0f;
        if (side != 0 && preview.getWidth() > 0) {
            Geometry g = new Geometry();
            float w = preview.getWidth(), h = preview.getHeight();
            s = Math.max(1.3f, Math.min(2.6f, (h - 12 * density) / g.pill.height()));
            // The end's tip a little in from the stage's edge, the bar centered top to bottom.
            tx = side > 0 ? (w - 14 * density) - g.pill.right * s : 14 * density - g.pill.left * s;
            ty = h / 2f - g.pill.centerY() * s;
        }
        zooming = true;
        zoomLayer.setPivotX(0f);
        zoomLayer.setPivotY(0f);
        zoomLayer.animate().cancel();
        zoomLayer.animate().scaleX(s).scaleY(s).translationX(tx).translationY(ty)
                .setDuration(320).setInterpolator(EASE)
                // Your bar's side follows the line through the zoom.
                .setUpdateListener(an -> yourBarClip.invalidate())
                .withEndAction(() -> {
                    zooming = false;
                    syncWipe();
                }).start();
    }

    // endregion

    // region Value chip

    private LinearLayout buildChip() {
        LinearLayout c = new LinearLayout(activity);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setBackground(Fluid.card(activity, pal, 16));
        c.setPadding(dp(12), dp(6), dp(12), dp(7));
        c.setElevation(dp(8));
        chipValue = text("", 17, textColor, true);
        c.addView(chipValue);
        chipWas = text("", 11, subColor, false);
        c.addView(chipWas);
        return c;
    }

    /**
     * Shows the value under the finger, and what it was, over {@code anchor} at {@code x} (in its
     * coordinates). Just two lines of text: the look itself shows on the stage.
     */
    private void showChip(View anchor, float x, String value, String was) {
        int[] a = new int[2], r = new int[2];
        anchor.getLocationInWindow(a);
        root.getLocationInWindow(r);
        if (!value.contentEquals(chipValue.getText())) {
            chipValue.setText(value);
            if (chip.getVisibility() == View.VISIBLE) bump(chipValue);
        }
        if (!was.contentEquals(chipWas.getText())) chipWas.setText(was);
        chip.measure(View.MeasureSpec.makeMeasureSpec(root.getWidth(), View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int cw = chip.getMeasuredWidth(), ch = chip.getMeasuredHeight();
        float left = a[0] - r[0] + x - cw / 2f;
        left = Math.max(dp(6), Math.min(root.getWidth() - cw - dp(6), left));
        chip.setTranslationX(left);
        // Above the setting, but never over the category tabs or the stage.
        float top = a[1] - r[1] - ch - dp(8);
        float clear = 0f;
        int[] c = new int[2];
        if (stageHolder != null && stageHolder.isShown()) {
            stageHolder.getLocationInWindow(c);
            if (c[1] < a[1]) clear = c[1] - r[1] + stageHolder.getHeight();
        }
        if (categoryRow != null && categoryRow.isShown()) {
            categoryRow.getLocationInWindow(c);
            if (c[1] < a[1]) clear = Math.max(clear, c[1] - r[1] + categoryRow.getHeight());
        }
        if (top < clear) {
            // No room: the caption at the top shows the value meanwhile.
            hideChip();
            return;
        }
        chip.setTranslationY(top);
        if (chip.getVisibility() != View.VISIBLE) {
            chip.setVisibility(View.VISIBLE);
            chip.setPivotX(cw / 2f);
            chip.setPivotY(ch);
            chip.setScaleX(0.6f);
            chip.setScaleY(0.6f);
            chip.setAlpha(0f);
            chip.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(200).setInterpolator(SPRING).start();
        }
    }

    private void hideChip() {
        if (chip != null && chip.getVisibility() == View.INVISIBLE) chip.setVisibility(View.GONE);
        if (chip == null || chip.getVisibility() != View.VISIBLE) return;
        chip.animate().scaleX(0.7f).scaleY(0.7f).alpha(0f).setDuration(130).setInterpolator(EASE)
                .withEndAction(() -> chip.setVisibility(View.GONE)).start();
    }

    // endregion

    // region Your bar | New

    /** The bar's height and the gap under it, in dp, for a set of values. */
    private static int barSpan(Map<String, Integer> values) {
        Integer h = values.get(NavbarStyle.HEIGHT.key), g = values.get(NavbarStyle.BOTTOM_GAP.key);
        return (h != null ? h : 64) + (g != null ? g : 8);
    }

    /** Just the bar and a little room above it, for whichever of the two bars is taller. */
    private int stageHeight() {
        return dp(Math.max(barSpan(saved), barSpan(draft)) + HEADROOM_DP);
    }

    /**
     * Grows or shrinks the stage to fit the bars. Only once a setting is let go: resizing under a
     * finger would move the slider it's on.
     */
    private void fitStage() {
        if (stageHolder == null || closing) return;
        ViewGroup.LayoutParams lp = stageHolder.getLayoutParams();
        ViewGroup.LayoutParams slotLp = stageSlot.getLayoutParams();
        int target = dockHeight();
        if (lp == null || slotLp == null || (lp.height == target && stageResize == null)) return;
        if (stageResize != null) stageResize.cancel();
        ValueAnimator a = ValueAnimator.ofInt(lp.height, target);
        a.setDuration(280);
        a.setInterpolator(EASE);
        // The stage and its place in the list grow together, so what's under it moves along.
        a.addUpdateListener(v -> {
            lp.height = (int) v.getAnimatedValue();
            slotLp.height = lp.height;
            stageHolder.requestLayout();
            stageSlot.requestLayout();
        });
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (stageResize != a) return;
                stageResize = null;
                stageView.post(GlassGarage.this::syncWipe);
            }
        });
        stageResize = a;
        a.start();
    }

    /** Whether the stage should show the line: the draft differs from the bar and nothing else is playing. */
    private boolean wipeWanted() {
        return !closing && !driving && stageView != null && stageView.getWidth() > 0 && changes() > 0;
    }

    private final Runnable syncWipe = this::syncWipe;

    /** Shows the line while the draft differs from the bar, hides it otherwise. */
    private void syncWipe() {
        stir();
        if (stageView == null || comparing) return;
        if (!wipeWanted()) {
            endCompare();
            return;
        }
        if (!compareOn) {
            compareOn = true;
            compare.reveal(180);
            stir();
        }
        compare.invalidate();
        yourBarClip.invalidate();
    }

    /** Hides the line. */
    private void endCompare() {
        endCompare(200);
    }

    private void endCompare(long fadeMs) {
        if (!compareOn) return;
        compareOn = false;
        if (compare != null) compare.conceal(fadeMs);
    }

    /**
     * Over the stage: the picture of the bar as it is left of the line, the live stage right of
     * it, a handle on the line in the room above the bar, and a tag in each top corner. Dragging
     * anywhere but on the bar moves the line; the bar's tabs still take taps.
     */
    private final class Compare extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path chevron = new Path();
        private boolean shown, dragging;

        Compare() {
            super(activity);
            label.setTypeface(COND);
            label.setTextAlign(Paint.Align.CENTER);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(0xFF111113);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        boolean showing() {
            return shown && !comparing;
        }

        float lineX() {
            return getWidth() * wipeAt;
        }

        void reveal(long fadeMs) {
            animate().cancel();
            yourBarClip.animate().cancel();
            yourBar.letGo();
            yourBarClip.setVisibility(View.VISIBLE);
            shown = true;
            if (fadeMs <= 0) {
                setAlpha(1f);
                yourBarClip.setAlpha(1f);
            } else {
                setAlpha(0f);
                animate().alpha(1f).setDuration(fadeMs).setInterpolator(EASE).start();
                yourBarClip.animate().alpha(1f).setDuration(fadeMs).setInterpolator(EASE).start();
            }
            invalidate();
        }

        /** Your bar's side goes: out of sight, it stops drawing. */
        private void hideYourBar(long fadeMs) {
            yourBarClip.animate().cancel();
            if (fadeMs <= 0) {
                yourBarClip.setVisibility(View.GONE);
                yourBar.hold();
                return;
            }
            yourBarClip.animate().alpha(0f).setDuration(fadeMs).setInterpolator(EASE)
                    .withEndAction(() -> {
                        if (shown) return;
                        yourBarClip.setVisibility(View.GONE);
                        // Held while hidden; reveal lets it go again.
                        yourBar.hold();
                    }).start();
        }

        void conceal(long fadeMs) {
            animate().cancel();
            dragging = false;
            if (shown) hideYourBar(fadeMs);
            if (shown && fadeMs <= 0) {
                setAlpha(0f);
                shown = false;
                if (!compareOn && !driving && changes() == 0) preview.feedSpeed(1f);
                invalidate();
                return;
            }
            if (!shown) {
                if (!driving && changes() == 0) preview.feedSpeed(1f);
                return;
            }
            animate().alpha(0f).setDuration(fadeMs).setInterpolator(EASE).withEndAction(() -> {
                shown = false;
                // Still while there are changes, so the stage doesn't jump when the line comes back.
                if (!compareOn && !driving && changes() == 0) preview.feedSpeed(1f);
                invalidate();
            }).start();
        }

        /** The top of the taller of the two bars. */
        private float barsTop() {
            NavbarStyle now = stageStyle(), was = savedStyle();
            float tallest = Math.max(now.bottomGapDp + now.heightDp, was.bottomGapDp + was.heightDp);
            return getHeight() - tallest * density;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (!showing()) return;
            float w = getWidth(), h = getHeight(), d = density;
            float x = lineX();

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x59000000);
            rect.set(x - 1.75f * d, 0, x + 1.75f * d, h);
            canvas.drawRect(rect, paint);
            paint.setColor(Color.WHITE);
            rect.set(x - d, 0, x + d, h);
            canvas.drawRect(rect, paint);

            // The handle and the tags make way for the rulers and labels of a touched setting.
            if (focus != null) return;
            float cy = Math.max(15 * d, barsTop() / 2f);
            paint.setColor(0x47000000);
            canvas.drawCircle(x, cy + 1.5f * d, 15 * d, paint);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x, cy, 14 * d, paint);
            stroke.setStrokeWidth(2 * d);
            chevron.reset();
            chevron.moveTo(x - 2 * d, cy - 4.5f * d);
            chevron.lineTo(x - 6.5f * d, cy);
            chevron.lineTo(x - 2 * d, cy + 4.5f * d);
            chevron.moveTo(x + 2 * d, cy - 4.5f * d);
            chevron.lineTo(x + 6.5f * d, cy);
            chevron.lineTo(x + 2 * d, cy + 4.5f * d);
            canvas.drawPath(chevron, stroke);

            tag(canvas, true, cy, x, "Your bar", 0xE61C1C1E, STAGE_TEXT);
            tag(canvas, false, cy, x, "New", accent, Color.WHITE);
        }

        /** A tag in a top corner, faded out while the handle passes over it. */
        private void tag(Canvas canvas, boolean left, float cy, float lineX, String text, int bg, int fg) {
            float d = density;
            label.setTextSize(12 * d);
            String s = text;
            float tw = label.measureText(s) + 16 * d, th = 20 * d;
            float x0 = left ? 10 * d : getWidth() - 10 * d - tw;
            rect.set(x0, cy - th / 2, x0 + tw, cy + th / 2);
            float gap = left ? lineX - 16 * d - rect.right : rect.left - (lineX + 16 * d);
            float alpha = Math.max(0f, Math.min(1f, gap / (12 * d)));
            if (alpha <= 0f) return;
            paint.setColor(bg);
            paint.setAlpha(Math.round(Color.alpha(bg) * alpha));
            canvas.drawRoundRect(rect, th / 2, th / 2, paint);
            label.setColor(fg);
            label.setAlpha(Math.round(255 * alpha));
            Paint.FontMetrics fm = label.getFontMetrics();
            canvas.drawText(s, rect.centerX(), cy - (fm.ascent + fm.descent) / 2, label);
            paint.setAlpha(255);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (!showing() && !dragging) return false;
            float x = e.getX(), y = e.getY(), d = density;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    // On the bar, away from the line, the touch is the bar's: a tap on a tab.
                    boolean nearLine = Math.abs(x - lineX()) < 24 * d;
                    if (!nearLine && y >= barsTop() - 4 * d) return false;
                    dragging = true;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    moveTo(x);
                    return true;
                }
                case MotionEvent.ACTION_MOVE:
                    if (dragging) moveTo(x);
                    return dragging;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    return true;
                default:
                    return dragging;
            }
        }

        private void moveTo(float x) {
            float at = Math.max(0.03f, Math.min(0.97f, x / Math.max(1, getWidth())));
            if (at == wipeAt) return;
            wipeAt = at;
            invalidate();
            yourBarClip.invalidate();
            annotations.invalidate();
        }
    }

    // endregion

    // region Play, test drive and apply

    private void startSweep(Part part, IntSetting s) {
        if (sweeping != null) {
            stopSweep();
            return;
        }
        setFocus(part);
        int orig = value(s);
        int[] range = NavbarStyle.demoRange(s);
        int lo = range[0], hi = range[1];
        sweeping = part;
        sweep = ValueAnimator.ofFloat(0f, 1f);
        sweep.setDuration(3000);
        sweep.setInterpolator(new android.view.animation.LinearInterpolator());
        sweep.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            float v;
            if (f < 1 / 3f) v = orig + (hi - orig) * ease(f * 3);
            else if (f < 2 / 3f) v = hi + (lo - hi) * ease((f - 1 / 3f) * 3);
            else v = lo + (orig - lo) * ease((f - 2 / 3f) * 3);
            set(s, Math.round(v));
        });
        sweep.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                set(s, orig);
                sweeping = null;
                sweep = null;
                refresh();
                releaseFocus();
            }
        });
        sweep.start();
        refresh();
    }

    private static float ease(float t) {
        return t < 0.5f ? 2 * t * t : 1 - (float) Math.pow(-2 * t + 2, 2) / 2;
    }

    private void stopSweep() {
        if (sweep != null) sweep.end();
    }

    /** The floating glass bar at the bottom: Test drive, and Apply. */
    private View buttons() {
        Fluid.Glass bar = new Fluid.Glass(activity, pal, Fluid.Glass.BAR);
        bar.setSource(partsScroll);
        bar.setPadding(dp(7), dp(7), dp(7), dp(7));
        LinearLayout row = new LinearLayout(activity);
        TextView drive = Fluid.button(activity, pal, "Test drive", false, this::testDrive);
        drive.setSingleLine(true);
        row.addView(drive, new LinearLayout.LayoutParams(0, dp(52), 1f));
        applyButton = Fluid.button(activity, pal, "Apply", true, () -> {
            if (changes() > 0) apply();
        });
        applyButton.setSingleLine(true);
        applyButton.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1.25f);
        lp.leftMargin = dp(10);
        row.addView(applyButton, lp);
        bar.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return bar;
    }

    /** Drives the bar for a few seconds: the feed rushes past and the selection hops along the tabs. */
    private void testDrive() {
        if (driving) return;
        driving = true;
        setFocus(null);
        // Straight away: with nothing focused, setFocus leaves the line alone.
        endCompare(120);
        driveLabel.setVisibility(View.VISIBLE);
        driveLabel.setAlpha(0f);
        driveLabel.animate().alpha(1f).setDuration(180).start();
        preview.feedSpeed(4f);
        int start = preview.selectedTab();
        int[] order = {1, 2, 3, 4, 3, start};
        for (int i = 0; i < order.length; i++) {
            int tab = order[i];
            handler.postDelayed(() -> preview.selectTab(tab), 350L + i * 520L);
        }
        handler.postDelayed(() -> {
            preview.feedSpeed(1f);
            driving = false;
            // The tag goes first, then the line comes back: its handle and tags share that corner.
            driveLabel.animate().alpha(0f).setDuration(160).withEndAction(() -> {
                driveLabel.setVisibility(View.GONE);
                if (!driving) syncWipe();
            }).start();
        }, 350L + order.length * 520L);
    }

    /** Stores the draft on the bar, with a few seconds to undo it. */
    private void apply() {
        Map<String, Integer> before = new HashMap<>(saved);
        NavbarStyle.store(draft);
        saved = new HashMap<>(draft);
        refresh();
        fitStage();
        applyButton.performHapticFeedback(Build.VERSION.SDK_INT >= 30
                ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.CLOCK_TICK);
        showToast("Applied to your bar", () -> {
            NavbarStyle.store(before);
            saved = before;
            refresh();
            fitStage();
        });
    }

    private View toast;

    private void showToast(String message, Runnable undo) {
        if (toast != null) root.removeView(toast);
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(Fluid.card(activity, pal, 24));
        bar.setPadding(dp(18), dp(4), dp(6), dp(4));
        bar.setElevation(dp(10));
        bar.addView(text(message, 15, textColor, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView undoText = text("Undo", 15, accentInk, true);
        undoText.setPadding(dp(14), dp(13), dp(14), dp(13));
        pressable(undoText);
        bar.addView(undoText);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        // Over the floating bar on the garage, over the save button on the builds page.
        lp.setMargins(dp(16) + insetLeft, 0, dp(16) + insetRight, insetBottom + dp(buildsPage != null ? 82 : 96));
        root.addView(bar, lp);
        toast = bar;
        Runnable hide = () -> {
            if (toast != bar) return;
            bar.animate().translationY(dp(40)).alpha(0f).setDuration(200)
                    .withEndAction(() -> root.removeView(bar)).start();
            toast = null;
        };
        undoText.setOnClickListener(v -> {
            undo.run();
            hide.run();
        });
        bar.setTranslationY(dp(60));
        bar.animate().translationY(0f).setDuration(380).setInterpolator(SPRING).start();
        handler.postDelayed(hide, 4000);
    }

    // endregion

    private GradientDrawable applyIdle, applyReady;

    private void refresh() {
        for (Runnable r : refreshers) r.run();
        if (stats != null) stats.update();
        if (presetStrip != null) presetStrip.update();
        int count = changes();
        buildName.setText(statusLine());
        applyButton.setText(count == 0 ? "On your bar" : count == 1 ? "Apply 1 change" : "Apply " + count + " changes");
        // Nothing to apply: a faint wash with grey words.
        if (applyIdle == null) {
            applyIdle = Fluid.pill(pal.idle);
            applyReady = Fluid.pill(accent);
        }
        android.graphics.drawable.Drawable applyBg = count == 0 ? applyIdle : applyReady;
        if (applyButton.getBackground() != applyBg) applyButton.setBackground(applyBg);
        applyButton.setTextColor(count == 0 ? subColor : Color.WHITE);
        if (resetButton != null) {
            resetButton.setAlpha(count == 0 ? 0.4f : 1f);
            resetButton.setEnabled(count > 0);
        }
        updateCaption();
        if (annotations != null) annotations.invalidate();
        syncWipe();
        cleanShown = count == 0;
    }
}
