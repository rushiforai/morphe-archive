package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.GarageBuilds.knownTint;
import static app.southstar21.extension.instagram.liquidglass.GarageParts.bump;
import static app.southstar21.extension.instagram.liquidglass.GarageStyles.tick;
import static app.southstar21.extension.instagram.liquidglass.GarageDrive.solidNote;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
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
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.liquidglass.GarageCompare.Compare;

/**
 * The glass garage: a full screen builder for the liquid glass bar, like tuning a car in a game.
 * The real bar renders on a stage at the top from a draft of the look; touching a setting makes
 * the stage point at what it changes (a caption, rulers, a close-up), dragging along a slider
 * or across the tints and builds puts that look on the stage, and once it differs from the bar
 * a line splits the stage: the bar as it is on the left, the new look on the right, moved by
 * dragging. Play runs a setting through its range. Nothing is stored until Apply.
 */
final class GlassGarage {
    // Fixed colors: the stage's own marks, which sit on the stage's backdrop, not on the page.
    static final int ORANGE = SystemColors.ORANGE;
    static final int GREEN = SystemColors.GREEN;
    static final int STAGE_TEXT = SystemColors.TEXT_ON_DARK;
    /** Small labels: the same face as the rest of the menu, in capitals. */
    static final Typeface COND = Typeface.create("sans-serif-medium", Typeface.BOLD);
    private static final Typeface BOLD = Typeface.create("sans-serif-medium", Typeface.BOLD);
    private static final long UNFOCUS_MS = 1800;
    /** The stage's selected tab: the middle one, so the line splits the selection at the start. */
    private static final int SPLIT_TAB = 2;
    /** Room on the stage above the tallest of the two bars, for the line's handle and the rulers. */
    static final int HEADROOM_DP = 48;

    /** Each look setting's place in the garage and how it explains itself. */
    static final class Part {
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

        /** Other settings that can hide this one, and how to undo that; the first that hides it speaks. */
        final List<Mask> masks = new ArrayList<>();

        /**
         * Notes that {@code other} hides this setting while {@code hides} holds for its value:
         * the card and the caption then say why ({@code why}, with the value for %s) and offer
         * to set it to {@code fixValue}.
         */
        Part maskedBy(Setting other, Hides hides, String why, int fixValue, String fixLabel) {
            masks.add(new Mask(other, hides, why, fixValue, fixLabel));
            return this;
        }
    }

    /** Another setting that can hide a part, and how to undo that. */
    static final class Mask {
        final Setting by;
        final Hides hides;
        final String why;
        final int fixValue;
        final String fixLabel;

        Mask(Setting by, Hides hides, String why, int fixValue, String fixLabel) {
            this.by = by;
            this.hides = hides;
            this.why = why;
            this.fixValue = fixValue;
            this.fixLabel = fixLabel;
        }
    }

    private interface Say {
        String say(int value);
    }

    private interface Hides {
        boolean hides(int value);
    }

    /** Why Vibrancy, Clear edge and End glare do nothing at Refraction 0: they're part of the bend. */
    private static final String FLAT_WHY = "Refraction %s turns the glass flat, and this goes with it.";

    /** Opacity from which the material covers most of what the glass does to the backdrop. */
    private static final int OPAQUE_FROM = 60;

    /** Why {@code part} barely shows with the draft as it is, or null when nothing hides it. */
    String masked(Part part) {
        Mask mask = maskOf(part);
        return mask != null ? String.format(mask.why, format(mask.by, value(mask.by))) : null;
    }

    /**
     * 0 when nothing hides {@code part}, 2 when something does. 1 when it's Opacity at its stock
     * value: iOS's own look, so a note to know rather than a problem to fix.
     */
    int maskState(Part part) {
        Mask mask = maskOf(part);
        if (mask == null) return 0;
        boolean stockOpacity = mask.by == NavbarStyle.OPACITY
                && java.util.Objects.equals(draft.get(mask.by.key), stock.get(mask.by.key));
        return stockOpacity ? 1 : 2;
    }

    /** What hides {@code part} with the draft as it is, or null. */
    Mask maskOf(Part part) {
        for (Mask mask : part.masks) if (mask.hides.hides(value(mask.by))) return mask;
        return null;
    }

    static final String[] CATEGORIES = {"Glass", "Light", "Paint", "Shape", "Selection", "Motion"};
    final List<List<Part>> parts = new ArrayList<>();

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
        glass.add(new Part(NavbarStyle.VIBRANCY).range("Muted", "Vivid").at("bar").sdk(33)
                .say(x -> x < 95 ? "Colors behind the bar are muted."
                        : x < 150 ? "Colors behind the bar are a little richer." : "Colors behind the bar pop.")
                .maskedBy(NavbarStyle.OPACITY, o -> o >= OPAQUE_FROM + 20,
                        "Opacity %s covers most of the colors.", 50,
                        "Lower to 50%")
                .maskedBy(LiquidGlassNavBarPatch.REFRACTION, r -> r == 0, FLAT_WHY, 60, "Raise to 60%"));

        light.add(new Part(NavbarStyle.RIM).range("None", "Bright").at("topEdge").dim()
                .say(x -> x < 30 ? "No visible outline." : x < 130 ? "A fine line traces the bar."
                        : "A bright, glowing outline."));
        light.add(new Part(NavbarStyle.EDGE_CLARITY).range("Hazy", "Clear").at("leftEnd").loupe().grid().onlyDark(true).sdk(33)
                .say(x -> x < 35 ? "The rim blurs what it bends." : x < 75 ? "The rim shows what it bends, softly."
                        : "The rim shows what it bends, sharply.")
                .maskedBy(LiquidGlassNavBarPatch.REFRACTION, r -> r == 0, FLAT_WHY, 60, "Raise to 60%")
                .maskOk("Shows: Refraction is on."));
        light.add(new Part(NavbarStyle.GLARE).range("None", "Strong").at("rightEnd").loupe().onlyDark(false).sdk(33)
                .say(x -> x < 10 ? "No glare on the ends." : x < 55 ? "A soft white sheen on the rounded ends."
                        : "Bright white glare on the rounded ends.")
                .maskedBy(LiquidGlassNavBarPatch.REFRACTION, r -> r == 0, FLAT_WHY, 60, "Raise to 60%")
                .maskOk("Shows: Refraction is on."));
        light.add(new Part(NavbarStyle.SHADOW).range("Flat", "Floating").at("under").dim().sdk(31)
                .say(x -> x < 15 ? "The bar sits flat on the page." : x < 60 ? "A soft shadow lifts the bar."
                        : "A deep shadow: the bar floats high."));
        light.add(new Part(LiquidGlassNavBarPatch.TILT_LIGHT).at("topEdge").dim().sdk(33)
                .say(x -> x != 0 ? "A glint slides along the rim as you tilt the phone."
                        : "The rim's light stays put."));

        paint.add(new Part(NavbarStyle.TINT).at("bar").dim().say(x -> x == 0 ? "Plain glass, no color mixed in."
                : "A color mixed into the whole glass: subtle in light mode, stronger in dark."));

        shape.add(new Part(NavbarStyle.HEIGHT).range("Slim", "Tall").dims("h").say(x -> "The bar is " + x + " dp tall."));
        shape.add(new Part(NavbarStyle.SIDE_MARGIN).range("Wide bar", "Narrow bar").dims("side")
                .say(x -> x + " dp between the bar and each screen edge."));
        shape.add(new Part(NavbarStyle.BOTTOM_GAP).range("Low", "High").dims("gap")
                .say(x -> "The bar sits " + x + " dp above the navigation bar."));
        shape.add(new Part(NavbarStyle.ROUNDNESS).range("Square", "Pill").dims("round")
                .say(x -> x >= 95 ? "A full pill." : x >= 50 ? "A rounded rectangle." : "Nearly square corners."));
        shape.add(new Part(NavbarStyle.TAB_INSET).range("Spread out", "Tucked in").dims("tabInset")
                .say(x -> "The outer tabs sit " + x + " dp in from the ends."));

        select.add(new Part(NavbarStyle.SELECTION_SHADE).range("Hidden", "Bold").at("cap").dim()
                .say(x -> x < 30 ? "The selected tab has almost no capsule."
                        : x < 150 ? "A grey capsule marks the selected tab." : "A bold capsule marks the selected tab.")
                .maskedBy(LiquidGlassNavBarPatch.GLASSY_PILL, g -> g != 0,
                        "The 3D selection pill draws its own body, so the shade doesn't change it.", 0, "Turn off 3D")
                .maskOk("Shows: the capsule is flat, not the 3D pill."));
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
                        : "The capsule stays grey while you drag it.")
                .maskedBy(LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE, st -> st != 0,
                        "The %s style always uses its glass drop.", 0, "Switch style")
                .maskOk("Shows: the iOS style uses it."));
        motion.add(new Part(LiquidGlassNavBarPatch.EDGE_COLORS).range("None", "Rainbow").at("cap").dim().press().sdk(33)
                .say(x -> x < 10 ? "No colored fringe on the pressed selection."
                        : "Rainbow fringes on the pressed selection's edge.")
                .maskedBy(LiquidGlassNavBarPatch.GLASS_WHILE_DRAGGING,
                        g -> g == 0 && value(LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE) == 0,
                        "Shows with Glass while dragging on.", 1, "Turn it on")
                .maskOk("Shows: the pressed selection is glass."));

        parts.add(glass);
        parts.add(light);
        parts.add(paint);
        parts.add(shape);
        parts.add(select);
        parts.add(motion);
    }

    final Activity activity;
    final float density;
    private final Runnable onClose;
    final Handler handler = new Handler(Looper.getMainLooper());
    private Dialog dialog;
    /** The window's content: the garage, and over it the welcome note on a first open. */
    FrameLayout frame;
    FrameLayout root;
    /** The garage's own page under the builds page: the scrolling list, the stage, the glass. */
    FrameLayout column;
    /** The window's insets, kept for the pages, sheets and notes laid out over them. */
    int insetLeft, insetTop, insetRight, insetBottom;
    private final android.graphics.RectF origin;

    /** The page's colors: the menu's look, light or dark with the system. */
    final Fluid.Palette pal;
    final int accent, accentInk, warn, good, bad, pageBg, cardBg, innerBg, trackColor,
            textColor, subColor, faintColor;

    /** The look being built, the look on the bar now, and the stock look; by setting key. */
    final Map<String, Integer> draft;
    Map<String, Integer> saved;
    private final Map<String, Integer> stock;
    private NavbarStyle draftStyle, stockStyle;
    private boolean styleStale = true;

    NavbarPreview preview;
    Annotations annotations;
    private LinearLayout caption;
    private TextView captionName, captionValue, captionSay;
    TextView stamp, driveLabel, buildName, applyButton;
    private Stats stats;
    LinearLayout partsList;
    ScrollView partsScroll;
    View categoryRow;
    int category;
    final List<Runnable> refreshers = new ArrayList<>();

    Part focus;
    private String themeNote;
    boolean comparing, driving, closing;
    ValueAnimator sweep;
    Part sweeping;
    final Runnable unfocus = () -> setFocus(null);

    /** The value under the finger while dragging, and what it was. */
    private LinearLayout chip;
    private TextView chipValue, chipWas;

    /**
     * Your bar | New: while the draft differs from the bar the feed stops, and the stage left of a
     * line the user drags shows a picture of the stage with the bar as it is, so the two looks
     * meet on the same backdrop.
     */
    FrameLayout stageView;
    View stageHolder;
    ValueAnimator stageResize;
    Compare compare;
    /**
     * The bar as it is, live: a second stage over the first, shown left of the line, in step
     * with it (feed, tab, glide, backdrop, theme, close-up), so both looks show at once.
     */
    NavbarPreview yourBar;
    FrameLayout yourBarClip;
    private Map<String, Integer> savedFor;
    NavbarStyle savedStyle;
    boolean compareOn;
    /** Where the line is, as a fraction of the stage's width. */
    float wipeAt = 0.5f;

    private boolean refreshPending;
    private final Choreographer.FrameCallback refreshFrame = t -> {
        refreshPending = false;
        refresh();
    };

    /** The garage's parts, each in its own class. */
    final GarageWelcome welcomeNote = new GarageWelcome(this);
    final GarageBuilds buildsPanel = new GarageBuilds(this);
    final GarageStyles startersPanel = new GarageStyles(this);
    final GarageParts partsPanel = new GarageParts(this);
    final GarageCompare yourBarNew = new GarageCompare(this);
    final GarageDrive playButtons = new GarageDrive(this);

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
        // Quieter than the subtitles, still easy to read (about 4.5:1 on the page and the cards).
        faintColor = dark ? 0xFF8A8A94 : 0xFF6A6A74;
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
            // Say why rather than do nothing at all.
            android.widget.Toast.makeText(activity, e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            if (onClose != null) onClose.run();
            return;
        }
        GlassGarage garage = new GlassGarage(activity, null, onClose);
        garage.show();
        garage.handler.postDelayed(() -> garage.buildsPanel.loadBuild(name, BuildCode.encode(values), garage.buildsPanel.loadable(values)), 420);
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
                partsPanel.categorySeg.setChosen(c, true);
                partsPanel.showCategory(c);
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

    int dp(float value) {
        return Dims.dp(density, value);
    }

    // region Looks

    /** What the stage shows: the draft, or the stock look while held. Always the glass. */
    NavbarStyle stageStyle() {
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
    NavbarStyle savedStyle() {
        if (savedFor != saved) {
            savedFor = saved;
            savedStyle = look(saved);
        }
        return savedStyle;
    }

    /**
     * A build's look on a stage: always the glass, whatever the bar is set to now (a Solid bar
     * would show every build as the same plain pill), and no buzz as the stage hops tabs.
     */
    static NavbarStyle look(Map<String, Integer> values) {
        Map<String, Integer> map = knownTint(values);
        map.put(LiquidGlassNavBarPatch.SOLID.key, 0);
        map.put(LiquidGlassNavBarPatch.HAPTICS.key, 0);
        return NavbarStyle.withOverrides(map);
    }

    int value(Setting setting) {
        Integer v = draft.get(setting.key);
        return v != null ? v : 0;
    }

    void set(Setting setting, int value) {
        Integer old = draft.get(setting.key);
        if (old != null && old == value) return;
        draft.put(setting.key, value);
        changed();
    }

    void setAll(Map<String, Integer> values) {
        // A build leaves the Custom tint's color alone.
        String customKey = NavbarStyle.TINT.customKey();
        Integer custom = draft.get(customKey);
        draft.clear();
        draft.putAll(values);
        if (custom != null && !values.containsKey(customKey)) draft.put(customKey, custom);
        changed();
    }

    /** Marks the draft changed; the page catches up once, on the next frame, however many changes come. */
    void changed() {
        styleStale = true;
        yourBarNew.syncWipe();
        if (refreshPending) return;
        refreshPending = true;
        Choreographer.getInstance().postFrameCallback(refreshFrame);
    }

    int changes() {
        // The Custom tint's color only counts while the tint is Custom: otherwise nothing shows it.
        String customKey = NavbarStyle.TINT.customKey();
        boolean custom = NavbarStyle.TINT.isCustom(value(NavbarStyle.TINT));
        int count = 0;
        for (Map.Entry<String, Integer> e : draft.entrySet()) {
            if (!custom && e.getKey().equals(customKey)) continue;
            if (!e.getValue().equals(saved.get(e.getKey()))) count++;
        }
        return count;
    }

    String format(Setting setting, int v) {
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
    static final int TOP_ROW_DP = 56;
    /** The page's color around the stage, above and below it, while it's docked under the top. */
    private static final int DOCK_TOP_DP = 8, DOCK_BOTTOM_DP = 10;
    /** The floating bar's height with its margins, which the list leaves room for at its end. */
    private static final int BAR_ROOM_DP = 100;

    /** The list's start, where the stage sits in it, and the room at its end (see {@link #fitTail}). */
    View topSpace, stageSlot, tail;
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
                if (buildsPanel.buildsPage != null) buildsPanel.closeBuilds();
                else if (welcomeNote.welcome != null) welcomeNote.dismissWelcome();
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
        root.setDefaultFocusHighlightEnabled(false);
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
        content.addView(Fluid.heading(activity, "Starter builds", pal));
        content.addView(startersPanel.presets());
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
        categoryRow = partsPanel.categories();
        content.addView(categoryRow);
        // One card for the category's settings.
        partsList = new Fluid.RowCard(activity, dp(6), dp(6));
        partsList.setBackground(Fluid.card(activity, pal, 24));
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.setMargins(dp(16), dp(12), dp(16), 0);
        content.addView(partsList, listLp);
        partsPanel.footnote = Fluid.text(activity, "", 13, subColor, Typeface.DEFAULT);
        partsPanel.footnote.setLineSpacing(0, 1.2f);
        partsPanel.footnote.setPadding(dp(32), dp(12), dp(32), 0);
        content.addView(partsPanel.footnote);
        TextView hint = Fluid.text(activity, "Touch any setting and the stage points at what it changes. Once your "
                + "build differs from your bar, a line splits the stage: your bar on the left, the new look on the "
                + "right. Drag it across to compare. Play runs a setting through its range.", 12, faintColor,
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
        actionBar = playButtons.buttons();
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
        Fluid.mirrorText(frame);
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
            playButtons.stopSweep();
            yourBarNew.endCompare();
            if (stageResize != null) stageResize.cancel();
            Choreographer.getInstance().removeFrameCallback(refreshFrame);
            handler.removeCallbacksAndMessages(null);
            if (onClose != null) onClose.run();
        });
        partsPanel.showCategory(0);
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
                    startersPanel.presetStrip.build();
                    handler.postDelayed(welcomeNote::maybeWelcome, 450);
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
        if (buildsPanel.buildsPage != null) {
            View col = buildsPanel.buildsPage.getChildAt(0);
            col.setPadding(left, top, right, bottom);
        }
        placeStage();
    }

    /** Where the stage docks: right under the round buttons. */
    private int pinnedStageY() {
        return insetTop + dp(TOP_ROW_DP - DOCK_TOP_DP);
    }

    /** How much of the page the docked stage covers from the top. */
    int stageCover() {
        return pinnedStageY() + (stageHolder != null ? stageHolder.getHeight() : dockHeight());
    }

    int dockHeight() {
        return yourBarNew.stageHeight() + dp(DOCK_TOP_DP + DOCK_BOTTOM_DP);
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
    void fitTail() {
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
        animator.setInterpolator(open ? Motion.SPRING : Motion.EASE);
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

    private void close() {
        if (closing) return;
        closing = true;
        preview.carryOut();
        // What's under the garage shows again as it shrinks away.
        uncoverMenu();
        if (onClosing != null) onClosing.run();
        playButtons.stopSweep();
        hideChip();
        yourBarNew.endCompare();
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
    void stir() {
        handler.removeCallbacks(idleHold);
        if (idleHeld) {
            idleHeld = false;
            preview.letGo();
        }
        if (compareOn && !closing) handler.postDelayed(idleHold, IDLE_HOLD_MS);
    }

    /** Closes, first asking what to do with changes that aren't on the bar yet. */
    private void requestClose() {
        playButtons.stopSweep();
        int count = changes();
        if (count == 0) {
            close();
            return;
        }
        LinearLayout card = buildsPanel.openSheet("Apply your build?", false);
        card.addView(buildsPanel.sheetText(count == 1 ? "You changed 1 setting that isn't on your bar yet."
                : "You changed " + count + " settings that aren't on your bar yet."));
        TextView applyNow = buildsPanel.sheetButton("Apply", true);
        applyNow.setOnClickListener(v -> {
            buildsPanel.closeSheet();
            playButtons.apply();
            close();
        });
        LinearLayout.LayoutParams applyLp = buildsPanel.below(18);
        applyLp.height = dp(52);
        card.addView(applyNow, applyLp);
        TextView discard = buildsPanel.sheetButton("Discard", false);
        discard.setTextColor(bad);
        discard.setOnClickListener(v -> {
            buildsPanel.closeSheet();
            close();
        });
        TextView keep = buildsPanel.sheetButton("Keep tuning", false);
        keep.setOnClickListener(v -> buildsPanel.closeSheet());
        card.addView(buildsPanel.sheetButtons(discard, keep), buildsPanel.below(10));
    }

    // endregion

    // region Header and stage

    TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(activity);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Fluid.BOLD);
        return t;
    }

    TextView cond(String s, float sp, int color) {
        // A small label in sentence case, like the menu's headings.
        TextView t = text(s, sp + 1, color, false);
        t.setTypeface(Fluid.MEDIUM);
        return t;
    }

    static GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    /** The menu's elastic press: squeezes a little while held, springs back when let go. */
    View pressable(View view) {
        Fluid.press(view);
        return view;
    }

    /**
     * A round button like the menu's, on the glass at the top of the page, with one of the garage's glyphs.
     */
    private View roundGlyph(String glyph, String description, Runnable action) {
        FrameLayout b = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(pal.glassFill);
        bg.setStroke(Math.max(1, dp(1)), pal.glassRim);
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
    View solidRound(Fluid.Icon icon, String description, Runnable action) {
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
            if (welcomeNote.welcome == null) welcomeNote.showWelcome();
        });
        title.setContentDescription("Glass garage. Shows what's new.");
        pressable(title);
        box.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        buildName = Fluid.text(activity, "My build", 14, subColor, Typeface.DEFAULT);
        buildName.setPadding(0, dp(6), 0, 0);
        box.addView(buildName);
        // Opened from search while the bar is Solid: what's applied here waits for the glass.
        String solidWhy = solidNote();
        if (solidWhy != null) {
            TextView note = Fluid.text(activity, solidWhy, 13, warn, Typeface.DEFAULT);
            note.setLineSpacing(0, 1.15f);
            note.setPadding(0, dp(6), 0, 0);
            box.addView(note);
        }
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
        tools.addView(roundGlyph("share", "Share this build",
                () -> {
                    // Not a value Play passes through on its way.
                    playButtons.stopSweep();
                    buildsPanel.openShare(buildsPanel.draftName(), BuildCode.encode(draft), new HashMap<>(draft));
                }),
                new LinearLayout.LayoutParams(dp(44), dp(44)));
        LinearLayout.LayoutParams buildsLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        buildsLp.setMarginStart(dp(8));
        tools.addView(Fluid.roundButton(activity, pal, Fluid.Icon.BUILDS, "My builds: save, load and share",
                buildsPanel::openBuilds), buildsLp);
        resetButton = Fluid.roundButton(activity, pal, Fluid.Icon.RESET, "Undo all changes, back to your bar",
                this::resetDraft);
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        resetLp.setMarginStart(dp(8));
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
        captionValue.setPaddingRelative(dp(8), 0, 0, 0);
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
        // It has to fit the top row: no font padding, and with large text one line of words
        // where two don't fit (TalkBack reads them all from the description).
        for (TextView t : new TextView[]{captionName, captionValue, captionSay}) t.setIncludeFontPadding(false);
        int room = dp(TOP_ROW_DP - CAPTION_GAP_DP) - caption.getPaddingTop() - caption.getPaddingBottom()
                - captionName.getLineHeight();
        captionSay.setMaxLines(Math.max(1, Math.min(2, room / Math.max(1, captionSay.getLineHeight()))));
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
        String wasCode = buildsPanel.loadedCode, wasName = buildsPanel.loadedName;
        playButtons.stopSweep();
        setAll(saved);
        playButtons.showToast("Back to your bar", () -> {
            buildsPanel.loadedCode = wasCode;
            buildsPanel.loadedName = wasName;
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
        // Light or dark with the system to start with; the button by the stage switches it.
        preview.garageTheme(pal.dark);
        // A tapped tab moves the selection on the New side: once it has glided over, the picture
        // of the bar as it is is taken again with the same tab.
        preview.onSelectionChange(() -> {
            handler.removeCallbacks(yourBarNew.syncWipe);
            handler.postDelayed(yourBarNew.syncWipe, 480);
        });
        stage.addOnLayoutChangeListener((v, l, top, r, bottom, ol, ot, or, ob) -> {
            if (r - l != or - ol || bottom - top != ob - ot) stage.post(yourBarNew::syncWipe);
        });

        compare = yourBarNew.new Compare();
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
        driveLp.setMargins(0, dp(12), 0, 0);
        driveLp.setMarginEnd(dp(14));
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
        themeLp.setMarginStart(dp(10));
        row.addView(theme, themeLp);

        LinearLayout hold = new LinearLayout(activity);
        hold.setGravity(Gravity.CENTER_VERTICAL);
        hold.setBackground(cardPill());
        hold.setPadding(dp(14), 0, dp(14), 0);
        ImageView eye = new ImageView(activity);
        eye.setImageDrawable(Fluid.icon(activity, Fluid.Icon.EYE, textColor, 16));
        hold.addView(eye, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView holdText = Fluid.text(activity, "Stock", 13, textColor, Fluid.BOLD);
        holdText.setPaddingRelative(dp(6), 0, 0, 0);
        hold.addView(holdText);
        hold.setContentDescription("Hold to see the stock iOS 26 look");
        // TalkBack can't hold: its double tap shows the stock look, and the next one goes back.
        hold.setOnClickListener(v -> setComparing(!comparing));
        hold.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                setComparing(true);
                v.animate().scaleX(0.92f).scaleY(0.88f).setDuration(Motion.FAST).setInterpolator(Motion.EASE).start();
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                setComparing(false);
                v.animate().scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
            }
            return true;
        });
        LinearLayout.LayoutParams holdLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        holdLp.setMarginStart(dp(10));
        row.addView(hold, holdLp);
        updateThemeButton();
        return row;
    }

    /** A card colored pill with the cards' thin edge: the small buttons by the stage. */
    GradientDrawable cardPill() {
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
            icon.animate().rotation(turn).setDuration(420).setInterpolator(Motion.SPRING).start();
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
        yourBarNew.syncWipe();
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
            stamp.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.SPRING).start();
            stamp.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        } else {
            stamp.animate().alpha(0f).setDuration(160).withEndAction(() -> stamp.setVisibility(View.GONE)).start();
        }
        annotations.invalidate();
        compare.invalidate();
        updateCaption();
        if (!on) yourBarNew.syncWipe();
    }

    // endregion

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
    final class Glyph extends View {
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

    /** What a {@link Scrub} drives: a slide across a row or grid of options, previewing each. */
    interface ScrubHost {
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
    final class Scrub {
        private static final long HOLD_MS = 220;
        private final View view;
        final ScrubHost host;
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
            // As the bar shows it: the draft's value, and how far that is from your bar's.
            StringBuilder s = new StringBuilder();
            for (int i : shown) {
                if (s.length() > 0) s.append(' ');
                s.append(names[i]).append(' ').append(now[i]);
                int delta = now[i] - was[i];
                if (delta != 0) s.append(delta > 0 ? ", " + delta + " more" : ", " + -delta + " less").append(" than your bar");
                s.append('.');
            }
            return s.toString();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (step()) postInvalidateOnAnimation();
            else lastFrame = 0;
            float colW = getWidth();
            // Right to left the name is on the right and the bar fills from there.
            boolean rtl = Dims.isRtl(this);
            for (int i : shown) {
                float x = 0f, y = 0f;
                paint.setTypeface(Fluid.MEDIUM);
                paint.setTextSize(12.5f * density);
                paint.setTextAlign(rtl ? Paint.Align.RIGHT : Paint.Align.LEFT);
                paint.setColor(subColor);
                canvas.drawText(names[i], rtl ? x + colW : x, y + 12 * density, paint);
                paint.setTypeface(Fluid.BOLD);
                paint.setTextSize(12 * density);
                paint.setTextAlign(rtl ? Paint.Align.LEFT : Paint.Align.RIGHT);
                paint.setColor(textColor);
                String value = String.valueOf(now[i]);
                canvas.drawText(value, rtl ? x : x + colW, y + 12 * density, paint);
                int d = now[i] - was[i];
                if (d != 0) {
                    paint.setColor(d > 0 ? good : bad);
                    String change = (d > 0 ? "+" : "") + d;
                    if (rtl) canvas.drawText("  " + change, x + paint.measureText(value), y + 12 * density, paint);
                    else canvas.drawText(change + "  ", x + colW - paint.measureText(value), y + 12 * density, paint);
                }
                float barY = y + 18 * density, barH = 5 * density;
                rect.set(x, barY, x + colW, barY + barH);
                paint.setColor(trackColor);
                canvas.drawRoundRect(rect, barH / 2, barH / 2, paint);
                float a = shownWas[i], b = shownNow[i];
                float lo = Math.min(a, b), hi = Math.max(a, b);
                if (rtl) rect.set(x + colW - colW * lo / 100f, barY, x + colW, barY + barH);
                else rect.set(x, barY, x + colW * lo / 100f, barY + barH);
                paint.setColor(pal.dark ? SystemColors.GREY_SEPARATOR_LIGHT : 0xFF6A6A74);
                canvas.drawRoundRect(rect, barH / 2, barH / 2, paint);
                if (hi - lo > 0.3f) {
                    if (rtl) rect.set(x + colW - colW * hi / 100f, barY, x + colW - colW * lo / 100f, barY + barH);
                    else rect.set(x + colW * lo / 100f, barY, x + colW * hi / 100f, barY + barH);
                    paint.setColor(b > a ? good : (bad & 0x00FFFFFF) | 0xB3000000);
                    canvas.drawRoundRect(rect, barH / 2, barH / 2, paint);
                }
            }
        }
    }

    // endregion

    // region Focus, caption and annotations

    void setFocus(Part part) {
        handler.removeCallbacks(unfocus);
        if (part == null) yourBarNew.fitStage();
        if (part == focus) {
            updateCaption();
            return;
        }
        focus = part;
        if (part != null && part.dark != null && part.dark != preview.isDark()) {
            setTheme(part.dark, part.dark ? "Switched to dark: Clear edge only shows in dark mode."
                    : "Switched to light: End glare only shows in light mode.");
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
        else yourBarNew.syncWipe();
    }

    /**
     * Retakes the picture of your bar once the stage's backdrop has faded over to the new one:
     * taken at once, it would still show the old backdrop on your bar's side.
     */
    private void wipeAfterFade() {
        handler.removeCallbacks(yourBarNew.syncWipe);
        handler.postDelayed(yourBarNew.syncWipe, 320);
    }

    void releaseFocus() {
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
                    b.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.SPRING)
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
            caption.animate().alpha(1f).translationY(0f).setDuration(Motion.BASE).setInterpolator(Motion.EASE).start();
            // The caption takes the top: its buttons make way (a finger is on a setting meanwhile).
            for (View b : new View[]{headerShare, headerBack}) {
                b.animate().alpha(0f).scaleX(0.9f).scaleY(0.9f).setDuration(140).setInterpolator(Motion.EASE)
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
            tabW = (pill.width() - 2 * inner) / Math.max(1, preview.tabCount());
            int sel = preview.selectedTab();
            float cx = pill.left + inner + tabW * (sel + 0.5f);
            float inset = st.selectionInsetDp * density;
            // As the lens has it: no wider than the bar inside its inset, and kept inside the bar.
            float cw = Math.min(tabW + st.selectionWidthDp * density, pill.width() - 2 * inset);
            cx = Math.max(pill.left + inset + cw / 2, Math.min(pill.right - inset - cw / 2, cx));
            capsule.set(cx - cw / 2, pill.top + inset, cx + cw / 2, pill.bottom - inset);
            return this;
        }
    }

    /**
     * Drawn over the stage while a setting is touched: a dot where it acts (pulsing), a line up
     * to the caption, rulers with their measures for sizes, an outline for shapes, and a shade
     * over everything but the bar for settings that change only the bar.
     */
    final class Annotations extends View {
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
                .setDuration(Motion.LONG).setInterpolator(Motion.EASE)
                // Your bar's side follows the line through the zoom.
                .setUpdateListener(an -> yourBarClip.invalidate())
                .withEndAction(() -> {
                    zooming = false;
                    yourBarNew.syncWipe();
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
    void showChip(View anchor, float x, String value, String was) {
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
            chip.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(200).setInterpolator(Motion.SPRING).start();
        }
    }

    void hideChip() {
        if (chip != null && chip.getVisibility() == View.INVISIBLE) chip.setVisibility(View.GONE);
        if (chip == null || chip.getVisibility() != View.VISIBLE) return;
        chip.animate().scaleX(0.7f).scaleY(0.7f).alpha(0f).setDuration(130).setInterpolator(Motion.EASE)
                .withEndAction(() -> chip.setVisibility(View.GONE)).start();
    }

    // endregion

    private GradientDrawable applyIdle, applyReady;

    void refresh() {
        for (Runnable r : refreshers) r.run();
        if (stats != null) stats.update();
        if (startersPanel.presetStrip != null) startersPanel.presetStrip.update();
        int count = changes();
        buildName.setText(buildsPanel.statusLine());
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
        yourBarNew.syncWipe();
    }
}
