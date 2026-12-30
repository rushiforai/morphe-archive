package app.southstar21.extension.instagram.look;

import app.southstar21.extension.shared.Background;

import android.annotation.SuppressLint;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.instagram.compat.Yields;
import app.southstar21.extension.instagram.liquidglass.GlassPresets;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.ui.ColorWheelView;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.ui.Restart;
import app.southstar21.extension.instagram.ui.StudioBase;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.RestartSplash;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The Look studio: previews of Home, Profile and Chat you swipe between, whole looks in a tap, and
 * one row for each part of a look (Color, Background, Shapes, Type, Layout, Glow) that opens that
 * part's own small page, with its own previews. Every value is a draft until Apply, which
 * stores it, builds the color table and restarts Instagram (the table is read once, at start).
 * Leaving with changes asks first; leaving without Apply throws the draft away.
 */
final class LookStudio extends StudioBase {
    private static final String TAG = "southstar21/Look";
    /** How far apart the previews sit, in dp. */
    private static final float STEP_DP = 158f;
    private static final int STAGES = 3;
    private static final String CUSTOM = LookSettings.STYLE.customKey();
    /** The parts of a look, each with its own small page. */
    private static final int COLOR = 0, BACKGROUND = 1, SHAPES = 2, TYPE = 3, LAYOUT = 4, GLOW = 5;
    private static final String[] SECTION_NAMES = {"Color", "Background", "Shapes", "Type", "Layout", "Glow"};
    private static final String[] SECTION_ICONS = {"palette", "moon", "corner", "type", "grid", "sparkle"};
    private static final String[] SECTION_LINES = {
            "What Instagram's blue turns into, and where it shows",
            "What's behind everything, in dark mode and in light mode",
            "Corners, buttons, profile pictures and posts",
            "One font for all of Instagram, and the text size",
            "Spacing, stories and the top of Home",
            "Posts glow in the colors of their own picture"};
    /** The preview each part's page starts on: Shapes on the profile, with its buttons and picture. */
    private static final int[] SECTION_STAGE = {0, 0, 1, 0, 0, 0};
    /** What the heart and icon rows say while the Instagram style is picked: unlike the others, they still apply. */
    private static final String STYLE_TOO = "Applies in the Instagram style too, in its blue.";
    /** The switches that still apply in the Instagram style, in Instagram's own blue. */
    private static final BooleanSetting[] STYLE_TOO_ROWS = {LookSettings.HEART, LookSettings.ICONS};
    /** What the rows that need a style with a color say while the Instagram style is picked. */
    private static final String NEEDS_STYLE = "Needs a style other than Instagram.";
    /** The switches that do nothing in the Instagram style, which keeps Instagram's own colors there. */
    private static final BooleanSetting[] STYLE_ONLY = {LookSettings.RINGS, LookSettings.BUBBLES,
            LookSettings.BADGES};

    private final Map<String, Integer> stored = new HashMap<>();
    private final Map<String, Integer> draft = new HashMap<>();
    private final List<Setting> settings = new ArrayList<>();
    /** The draft's glass: GlassPresets.OFF or ON, or CUSTOM while it is as the user has it. */
    private static final String GLASS = "look:glass";
    private String headerStored, headerDraft;
    /** Instagram's look was picked: Look goes off and its values go back to the defaults on Apply. */
    private boolean pendingStock;
    private final Typeface[] fonts = new Typeface[LookSettings.FONT_NAMES.length];
    private final boolean[] fontAsked = new boolean[LookSettings.FONT_NAMES.length];

    /** The page on show: the home page's list, or a part's while its page is open. */
    private LinearLayout list;
    private LinearLayout homeList;
    /** Each part's page and its row on the home page. */
    private final LinearLayout[] sectionLists = new LinearLayout[SECTION_NAMES.length];
    private final LinearLayout[] sectionRows = new LinearLayout[SECTION_NAMES.length];
    private Fluid.Glass band;
    private TextView subtitle;
    /** The styles as a grid of swatches on the Color page. */
    private LinearLayout styleGrid;
    private final List<View> styleTiles = new ArrayList<>();
    private SpringSwitch master;
    private LinearLayout masterRow;
    /** The patch's icon in the menu row the studio was opened from, and its tile on the switch card. */
    private View fromIcon;
    private ImageView headTile;
    /** Every set of previews, the home page's and each part's. */
    private final List<Stage> stages = new ArrayList<>();
    /** Every Day and Night switch, one under each set of previews; they move together. */
    private final List<Choice> dayNight = new ArrayList<>();
    private Choice darkChoice, lightChoice, cornerChoice;
    private Fluid.PillSlider tintSlider, postCornerSlider, strengthSlider, spreadSlider;
    private Choice glowChoice, buttonChoice, avatarChoice, densityChoice, headerChoice;
    private Fluid.PillSlider textSizeSlider;
    private final TextView[] fontNames = new TextView[LookSettings.FONT_NAMES.length];
    private final TextView[] fontSamples = new TextView[LookSettings.FONT_NAMES.length];
    private final View[] fontTicks = new View[LookSettings.FONT_NAMES.length];
    private LinearLayout fontCard, looksRow;
    private final List<LookPreview> lookThumbs = new ArrayList<>();
    private final List<FrameLayout> lookCards = new ArrayList<>();
    private final List<TextView> lookNames = new ArrayList<>();
    private TextView looksStatus;
    private EditText headerField;
    private Reveal headerReveal;
    private int matched = -2;
    private boolean built, settingText;
    /** Changes when a look's thumbnails need drawing again (night and day, a font that arrived). */
    private int thumbKey, thumbDrawn = -1;
    /** The tint and glow rows that open and close with their switch. */
    private Reveal tintReveal, glowReveal;
    private LinearLayout backgrounds, glowCard;
    private CornerSample cornerSample;
    /** Each setting's row (or block), for search to point at. */
    private final Map<Setting, View> rows = new HashMap<>();
    private final Map<BooleanSetting, SpringSwitch> switches = new HashMap<>();
    private final Map<BooleanSetting, LinearLayout> switchRows = new HashMap<>();
    /** Whether the style-only rows show as usable; null until first set. */
    private Boolean styleRowsOn;
    private boolean redrawQueued;
    /** Whether the previews show night (dark mode) or day. */
    private boolean night;
    private boolean applying;
    private Object covered;

    private LookStudio(Activity activity, Runnable onClose) {
        super(activity, onClose);
        this.night = p.dark;
        settings.add(LookPatch.SETTINGS.enabled);
        settings.add(LookSettings.STYLE);
        settings.add(LookSettings.DARK);
        settings.add(LookSettings.LIGHT);
        settings.add(LookSettings.TINT);
        settings.add(LookSettings.RINGS);
        settings.add(LookSettings.BUBBLES);
        settings.add(LookSettings.BADGES);
        settings.add(LookSettings.HEART);
        settings.add(LookSettings.ICONS);
        settings.add(LookSettings.CORNERS);
        settings.add(LookSettings.BUTTONS);
        settings.add(LookSettings.AVATARS);
        settings.add(LookSettings.POST_CORNERS);
        settings.add(LookSettings.POST_CARDS);
        settings.add(LookSettings.FONT);
        settings.add(LookSettings.TEXT_SIZE);
        settings.add(LookSettings.DENSITY);
        settings.add(LookSettings.LARGE_STORIES);
        settings.add(LookSettings.THICK_STORY_BAR);
        settings.add(LookSettings.HEADER);
        settings.add(LookSettings.GLOW);
        settings.add(LookSettings.GLOW_REELS);
        settings.add(LookSettings.GLOW_CHATS);
        settings.add(LookSettings.GLOW_STRENGTH);
        settings.add(LookSettings.GLOW_SPREAD);
        for (Setting s : settings) stored.put(s.key, read(s));
        stored.put(CUSTOM, LookSettings.STYLE.getCustomColor());
        stored.put(GLASS, GlassPresets.available() ? GlassPresets.state() : GlassPresets.CUSTOM);
        draft.putAll(stored);
        headerStored = LookSettings.HEADER_CUSTOM.get();
        headerDraft = headerStored;
    }

    /** The studio on screen, so a second tap on its card doesn't open another over it. */
    private static WeakReference<LookStudio> showing = new WeakReference<>(null);

    /**
     * Opens the studio and, once it is in, scrolls to {@code focus} and points it out (search
     * opens it this way). {@code fromIcon} is the patch's icon it was opened from, which flies
     * into the studio's own, or null.
     */
    static void open(Activity activity, Setting focus, Runnable onClose, View fromIcon) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LookStudio open = showing.get();
        if (open != null && !open.closing && open.dialog != null && open.dialog.isShowing()
                && !open.activity.isDestroyed()) return;
        LookStudio studio = new LookStudio(activity, onClose);
        studio.fromIcon = fromIcon;
        showing = new WeakReference<>(studio);
        studio.show();
        if (focus != null) studio.root.postDelayed(() -> studio.reveal(focus), 480);
    }

    // region Values

    private static int read(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get() ? 1 : 0;
        if (s instanceof ChoiceSetting) return ((ChoiceSetting) s).get();
        return ((IntSetting) s).get();
    }

    private static void write(Setting s, int v) {
        if (s instanceof BooleanSetting) ((BooleanSetting) s).set(v != 0);
        else if (s instanceof ChoiceSetting) ((ChoiceSetting) s).set(v);
        else ((IntSetting) s).set(v);
    }

    private static int defaultOf(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).getDefault() ? 1 : 0;
        if (s instanceof ChoiceSetting) return ((ChoiceSetting) s).getDefault();
        return ((IntSetting) s).getDefault();
    }

    private int v(Setting s) {
        Integer v = draft.get(s.key);
        return v != null ? v : read(s);
    }

    private boolean b(BooleanSetting s) {
        return v(s) != 0;
    }

    @Override
    protected List<Setting> changed() {
        return changedOf(settings, s -> counts(s) && !stored.get(s.key).equals(draft.get(s.key)));
    }

    /**
     * Whether {@code s} does anything with the draft as it is. The tint strength only counts with
     * a tinted background, the glow's strength, spread, reels and chats switches only with the
     * glow on, and rings, bubbles and badges only with a style that has its own color. Changes to
     * settings that don't count aren't counted, applied or stored.
     */
    private boolean counts(Setting s) {
        if (s == LookSettings.TINT) return tinted();
        if (glowOnly(s)) return glowOn();
        if (styleOnly(s)) return styled();
        return true;
    }

    /** The settings that sit in the glow box, hidden while the glow is off. */
    private static boolean glowOnly(Setting s) {
        return s == LookSettings.GLOW_STRENGTH || s == LookSettings.GLOW_SPREAD
                || s == LookSettings.GLOW_REELS || s == LookSettings.GLOW_CHATS;
    }

    private static boolean styleOnly(Setting s) {
        for (BooleanSetting o : STYLE_ONLY) if (o == s) return true;
        return false;
    }

    /** Whether the draft picks a style with its own color (any but Instagram's). */
    private boolean styled() {
        return v(LookSettings.STYLE) != LookSettings.STYLE_INSTAGRAM;
    }

    /** Whether the draft turns the glow on, the only time its strength and spread do anything. */
    private boolean glowOn() {
        return v(LookSettings.GLOW) != LookSettings.GLOW_OFF;
    }

    /** Whether the draft picks a tinted background, the only time the tint strength does anything. */
    private boolean tinted() {
        return v(LookSettings.DARK) == LookSettings.SURFACE_TINTED
                || v(LookSettings.LIGHT) == LookSettings.LIGHT_TINTED;
    }

    @Override
    protected int changes() {
        // With Look off in the draft the other values do nothing, so only the switch counts, and
        // Instagram's look, which also sends what was stored back to the defaults.
        if (!b(LookPatch.SETTINGS.enabled)) {
            int n = stored.get(LookPatch.SETTINGS.enabled.key) != 0 ? 1 : 0;
            return pendingStock && n == 0 && !storedIsDefault() ? 1 : n;
        }
        int n = changed().size();
        boolean customChosen = LookSettings.STYLE.isCustom(v(LookSettings.STYLE));
        if (customChosen && !stored.get(CUSTOM).equals(draft.get(CUSTOM))) n++;
        if (headerTextCounts() && !headerDraft.equals(headerStored)) n++;
        if (glassChanged()) n++;
        return n;
    }

    /** Whether every stored value is its default. */
    private boolean storedIsDefault() {
        for (Setting s : settings) {
            if (s != LookPatch.SETTINGS.enabled && !stored.get(s.key).equals(defaultOf(s))) return false;
        }
        return headerStored.isEmpty();
    }

    /** The header's text only counts while the header says it. */
    private boolean headerTextCounts() {
        return v(LookSettings.HEADER) == LookSettings.HEADER_TEXT;
    }

    /** Whether the draft turns the glass on or off, which only a look does. */
    private boolean glassChanged() {
        if (!GlassPresets.available()) return false;
        int now = draft.get(GLASS);
        return now != GlassPresets.CUSTOM && now != stored.get(GLASS);
    }

    /** What the previews draw: the draft while Look is on, Instagram's own look while it's off. */
    private LookSettings.Values values() {
        if (!b(LookPatch.SETTINGS.enabled)) {
            return stockValues();
        }
        return valuesOf(draft);
    }

    private static LookSettings.Values stockValues() {
        return new LookSettings.Values(LookSettings.STYLE_INSTAGRAM, LookSettings.STYLE_COLORS[0],
                LookSettings.SURFACE_INSTAGRAM, LookSettings.LIGHT_WHITE, LookSettings.TINT.getDefault(),
                false, false, false, false, false, LookSettings.CORNERS_INSTAGRAM, 100,
                LookSettings.BUTTONS_INSTAGRAM, LookSettings.DENSITY_INSTAGRAM, false, false);
    }

    /** The values a set of settings (the draft, or a look's) paints, as LookSettings.read has them. */
    private LookSettings.Values valuesOf(Map<String, Integer> m) {
        int style = m.get(LookSettings.STYLE.key);
        int accent;
        if (style == LookSettings.STYLE_WALLPAPER) accent = LookSettings.wallpaperAccent(activity);
        else if (LookSettings.STYLE.isCustom(style)) accent = draft.get(CUSTOM);
        else accent = LookSettings.STYLE_COLORS[style];
        int dark = m.get(LookSettings.DARK.key), light = m.get(LookSettings.LIGHT.key);
        boolean tinted = dark == LookSettings.SURFACE_TINTED || light == LookSettings.LIGHT_TINTED;
        return new LookSettings.Values(style, accent, dark, light,
                tinted ? m.get(LookSettings.TINT.key) : LookSettings.TINT.getDefault(),
                m.get(LookSettings.RINGS.key) != 0, m.get(LookSettings.BUBBLES.key) != 0,
                m.get(LookSettings.BADGES.key) != 0, m.get(LookSettings.HEART.key) != 0,
                m.get(LookSettings.ICONS.key) != 0, m.get(LookSettings.CORNERS.key), 100,
                m.get(LookSettings.BUTTONS.key), m.get(LookSettings.DENSITY.key),
                m.get(LookSettings.LARGE_STORIES.key) != 0, m.get(LookSettings.THICK_STORY_BAR.key) != 0);
    }

    /** A look's values by setting key, the way the draft has them. */
    private static Map<String, Integer> keyed(LookPresets.Preset look) {
        Map<String, Integer> m = new HashMap<>();
        for (Map.Entry<Setting, Integer> e : look.values.entrySet()) m.put(e.getKey().key, e.getValue());
        return m;
    }

    /**
     * Puts a value in the draft. A change while Look is off turns it on, since there is no point
     * picking a look that isn't used; not one that does nothing with the draft (see {@link #counts}).
     */
    private void put(Setting s, int value) {
        if (applying) return;
        pendingStock = false;
        draft.put(s.key, value);
        if (s != LookPatch.SETTINGS.enabled && counts(s)) turnOnInDraft();
        redraw();
    }

    /** Turns Look on in the draft if it is off there. */
    private void turnOnInDraft() {
        if (b(LookPatch.SETTINGS.enabled)) return;
        draft.put(LookPatch.SETTINGS.enabled.key, 1);
        if (master != null) master.setChecked(true, true);
        Fluid.setRowSub(masterRow, masterSub());
    }

    /** Every preview and the status, from the draft. Only runs when something changed. */
    private void redraw() {
        LookSettings.Values values = values();
        Palette.Preview colors = Palette.preview(values, night);
        if (cornerSample != null) cornerSample.setLook(values);
        // The post effects only show while Look is on, like the rest of the draft.
        boolean on = b(LookPatch.SETTINGS.enabled);
        int corners = on ? v(LookSettings.POST_CORNERS) : 0;
        boolean cards = on && b(LookSettings.POST_CARDS);
        boolean glow = on && glowOn();
        for (Stage stage : stages) {
            for (LookPreview preview : stage.previews) {
                preview.setLook(values, colors, night);
                preview.setPost(corners, cards, glow, v(LookSettings.GLOW_STRENGTH), v(LookSettings.GLOW_SPREAD));
                typeAndLayout(preview, on);
            }
        }
        if (tintReveal != null) tintReveal.show(tinted(), true);
        if (glowReveal != null) glowReveal.show(glowOn(), true);
        if (headerReveal != null) headerReveal.show(on && headerTextCounts(), true);
        markStyleRows();
        markLooks();
        updateSections();
        updateStatus();
    }

    /** Each part's row on the home page says what the draft has for it. */
    private void updateSections() {
        setRowValue(sectionRows[COLOR], colorSummary());
        setRowValue(sectionRows[BACKGROUND], Tr.f("%1$s at night, %2$s by day", Tr.t(LookSettings.DARK.labels[v(LookSettings.DARK)]),
                lower(Tr.t(LookSettings.LIGHT.labels[v(LookSettings.LIGHT)]))));
        setRowValue(sectionRows[SHAPES], shapesSummary());
        int size = v(LookSettings.TEXT_SIZE);
        setRowValue(sectionRows[TYPE], size == 100 ? Tr.f("%s, normal size", Tr.t(fontLabel(v(LookSettings.FONT))))
                : Tr.f("%1$s, %2$s%% size", Tr.t(fontLabel(v(LookSettings.FONT))), size));
        setRowValue(sectionRows[LAYOUT], layoutSummary());
        setRowValue(sectionRows[GLOW], glowOn() ? Tr.f("%1$s, %2$s%% strength", Tr.t(LookSettings.GLOW.labels[v(LookSettings.GLOW)]),
                v(LookSettings.GLOW_STRENGTH)) : "Off");
    }

    private String colorSummary() {
        int style = v(LookSettings.STYLE);
        if (style == LookSettings.STYLE_INSTAGRAM) {
            return b(LookSettings.HEART) || b(LookSettings.ICONS) ? Tr.f("Instagram's blue, on %s", join(
                    b(LookSettings.HEART) ? "hearts" : null, b(LookSettings.ICONS) ? "icons" : null)) : "Instagram's blue";
        }
        String where = join(b(LookSettings.RINGS) ? "rings" : null, b(LookSettings.BUBBLES) ? "bubbles" : null,
                b(LookSettings.BADGES) ? "badges" : null, b(LookSettings.HEART) ? "hearts" : null,
                b(LookSettings.ICONS) ? "icons" : null);
        String name = LookSettings.STYLE_NAMES[style];
        return where.isEmpty() ? name : Tr.f("%1$s, on %2$s", Tr.t(name), where);
    }

    private String shapesSummary() {
        int corners = v(LookSettings.CORNERS), buttons = v(LookSettings.BUTTONS);
        String text = join(corners == LookSettings.CORNERS_INSTAGRAM ? "Instagram's corners"
                        : Tr.f("%s corners", Tr.t(LookSettings.CORNERS.labels[corners])),
                buttons == LookSettings.BUTTONS_INSTAGRAM ? null : Tr.f("%s buttons", lower(Tr.t(LookSettings.BUTTONS.labels[buttons]))),
                v(LookSettings.AVATARS) != LookSettings.AVATARS_CIRCLE ? "rounded pictures" : null,
                v(LookSettings.POST_CORNERS) > 0 ? "rounded posts" : null,
                b(LookSettings.POST_CARDS) ? "posts as cards" : null);
        return text;
    }

    private String layoutSummary() {
        int density = v(LookSettings.DENSITY), header = v(LookSettings.HEADER);
        return join(density == LookSettings.DENSITY_INSTAGRAM ? "Instagram's spacing"
                        : Tr.f("%s spacing", Tr.t(LookSettings.DENSITY.labels[density])),
                b(LookSettings.LARGE_STORIES) ? "large stories" : null,
                b(LookSettings.THICK_STORY_BAR) ? "thick story bar" : null,
                header == LookSettings.HEADER_LOGO ? null : header == LookSettings.HEADER_TEXT ? "your text on top"
                        : "a greeting on top");
    }

    private static String fontLabel(int font) {
        if (font == LookSettings.FONT_INSTAGRAM) return "Instagram's font";
        if (font == LookSettings.FONT_PHONE) return "Your phone's font";
        return LookSettings.FONT_NAMES[font];
    }

    private static String lower(String s) {
        return s.isEmpty() ? s : s.substring(0, 1).toLowerCase(Tr.locale()) + s.substring(1);
    }

    /** The words given, translated, with commas and an "and" before the last; nulls left out. */
    private static String join(String... parts) {
        List<String> on = new ArrayList<>();
        for (String part : parts) if (part != null) on.add(Tr.t(part));
        return Tr.list(on);
    }

    /** The font, text size, picture shape and header the draft gives a preview (Instagram's while Look is off). */
    private void typeAndLayout(LookPreview preview, boolean on) {
        preview.setType(on ? fonts[v(LookSettings.FONT)] : null, on ? v(LookSettings.TEXT_SIZE) : 100);
        preview.setLayout(on ? v(LookSettings.AVATARS) : LookSettings.AVATARS_CIRCLE,
                on ? v(LookSettings.HEADER) : LookSettings.HEADER_LOGO, headerDraft);
    }

    /** Redraws on the next frame, once however many changes come before it (the color wheel's drag). */
    private void redrawSoon() {
        if (redrawQueued) return;
        redrawQueued = true;
        root.postOnAnimation(() -> {
            redrawQueued = false;
            if (closing) return;
            redraw();
            markStyles();
        });
    }

    // endregion

    // region Window

    private void show() {
        dialog = newDialog();
        root = newRoot();

        homeList = new LinearLayout(activity);
        list = homeList;
        scroll = addScroll(list);

        boolean supported = LookEngine.supported();

        band = addBand(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(100), Gravity.TOP));
        // What each thing does, then Reset, as in the Glass studio.
        FrameLayout top = addTopRow(supported ? this::showHelp : null, supported ? this::resetAll : null);

        FrameLayout.LayoutParams barLp = null;
        if (supported) {
            // The bottom: Apply on a floating glass bar.
            apply = applyText(() -> {
                if (changes() > 0 && !applying) applySheet();
            });
            barLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            barLp.setMarginStart(dp(16));
            barLp.setMarginEnd(dp(16));
            addBar(apply, barLp);
        }

        FrameLayout.LayoutParams bottomBar = barLp;
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            // The bars, a cutout (the sides too, in landscape) and the keyboard while the header
            // text is typed.
            Bars bars = Bars.of(insets);
            int t = bars.top, b = Math.max(bars.bottom, bars.keyboard), l = bars.left, r = bars.right;
            ((FrameLayout.LayoutParams) band.getLayoutParams()).height = t + dp(84);
            FrameLayout.LayoutParams topLp = (FrameLayout.LayoutParams) top.getLayoutParams();
            topLp.topMargin = t;
            topLp.leftMargin = l;
            topLp.rightMargin = r;
            if (bottomBar != null) {
                bottomBar.bottomMargin = b + dp(18);
                bottomBar.leftMargin = l + dp(16);
                bottomBar.rightMargin = r + dp(16);
            }
            padPages(l, t + dp(54), r, b + dp(110));
            root.requestLayout();
            return insets.consumeSystemWindowInsets();
        });

        if (supported) buildContent(list);
        else buildUnsupported(list);

        host = new FrameLayout(activity);
        host.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        fillWindow(true);
        dialog.setOnDismissListener(d -> {
            closing = true;
            cancelReveals();
            uncover();
            if (onClose != null && !activity.isDestroyed()) onClose.run();
        });
        // A field tapped: it comes into view as the keyboard slides in.
        root.getViewTreeObserver().addOnGlobalFocusChangeListener((was, now) -> {
            if (now == headerField && now != null) root.postDelayed(this::keepFieldInView, 350);
        });
        // Gone with its activity if that is recreated under it.
        BottomSheet.dismissWithActivity(activity, dialog);
        if (supported) redraw();
        root.setAlpha(0f);
        root.setScaleX(0.94f);
        root.setScaleY(0.94f);
        dialog.show();
        // The patch's icon flies in from its row once the page is laid out.
        if (fromIcon != null) {
            root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    root.getViewTreeObserver().removeOnPreDrawListener(this);
                    // After the first frame, which is a heavy one: started now, it would skip ahead.
                    if (headTile != null) headTile.setAlpha(0f);
                    root.post(() -> root.postOnAnimation(() -> {
                        if (!flyIcon(true, null) && headTile != null) headTile.setAlpha(1f);
                    }));
                    return true;
                }
            });
        }
        growIn()
                // Over the whole screen now: the live previews under it pause.
                // Not if it went with its activity meanwhile: nothing would uncover them then.
                .withEndAction(() -> {
                    if (!closing && covered == null && dialog.isShowing() && root.isAttachedToWindow()) {
                        covered = LiquidGlassNavBarPatch.coverStagesUnder(root);
                    }
                }).start();
    }

    private void keepFieldInView() {
        if (closing || headerField == null || !headerField.isShown()) return;
        int top = topInList(headerField);
        if (top >= 0) scrollToShow(top, headerField.getHeight(), dp(16));
    }

    private void uncover() {
        if (covered == null) return;
        LiquidGlassNavBarPatch.uncoverStages(covered);
        covered = null;
    }

    @Override
    protected void close() {
        if (closing) return;
        closing = true;
        cancelReveals();
        uncover();
        Runnable dismiss = () -> {
            if (dialog.isShowing()) dialog.dismiss();
        };
        // The icon flies back into its row as the studio fades; it closes once it has landed.
        boolean flying = flyIcon(false, dismiss);
        shrinkOut().withEndAction(flying ? null : dismiss).start();
    }

    /**
     * Flies a copy of the patch's icon between its menu row and the studio's switch card, over
     * the page, hiding both meanwhile. Both ends are looked up every frame, as the page grows in
     * or shrinks away while it flies.
     *
     * @return false if there's nothing to fly (no row, or it's off screen): nothing runs then
     */
    private boolean flyIcon(boolean in, Runnable end) {
        if (fromIcon == null || headTile == null || !fromIcon.isAttachedToWindow() || fromIcon.getWidth() == 0
                || headTile.getWidth() == 0) return false;
        int[] at = new int[2];
        fromIcon.getLocationOnScreen(at);
        if (at[1] + fromIcon.getHeight() < 0 || at[1] > root.getHeight()) return false;
        ImageView copy = new ImageView(activity);
        copy.setImageDrawable(PatchIcons.tile(LookPatch.SETTINGS, density, 34));
        copy.setPivotX(0f);
        copy.setPivotY(0f);
        copy.setElevation(dp(8));
        host.addView(copy, new FrameLayout.LayoutParams(headTile.getWidth(), headTile.getHeight()));
        fromIcon.setAlpha(0f);
        headTile.setAlpha(0f);
        int[] hostAt = new int[2], rowAt = new int[2], tileAt = new int[2];
        android.animation.ValueAnimator flight = android.animation.ValueAnimator.ofFloat(0f, 1f);
        flight.setDuration(in ? 440 : 300);
        flight.setInterpolator(Motion.SPRING);
        flight.addUpdateListener(a -> {
            host.getLocationOnScreen(hostAt);
            fromIcon.getLocationOnScreen(rowAt);
            headTile.getLocationOnScreen(tileAt);
            float f = (float) a.getAnimatedValue();
            if (!in) f = 1f - f;
            float rowScale = fromIcon.getWidth() / (float) headTile.getWidth();
            float tileScale = root.getScaleX();
            copy.setX(rowAt[0] + (tileAt[0] - rowAt[0]) * f - hostAt[0]);
            copy.setY(rowAt[1] + (tileAt[1] - rowAt[1]) * f - hostAt[1]);
            float scale = rowScale + (tileScale - rowScale) * f;
            copy.setScaleX(scale);
            copy.setScaleY(scale);
        });
        flight.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                headTile.setAlpha(1f);
                fromIcon.setAlpha(1f);
                host.removeView(copy);
                if (end != null) end.run();
            }
        });
        flight.start();
        return true;
    }

    /** Back: a part's page goes back to the home page; the home page closes, first asking about changes. */
    @Override
    protected void requestClose() {
        if (applying) return;
        if (onSmallPage()) {
            // Still sliding in: Back waits for it.
            if (pageMoving) return;
            hideKeyboard();
            popPage(null);
            list = homeList;
            return;
        }
        int count = changes();
        if (count == 0) {
            close();
            return;
        }
        askApply(count, false, null, null);
    }

    // endregion

    // region Page

    private void buildUnsupported(LinearLayout list) {
        LinearLayout head = new LinearLayout(activity);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(24), dp(2), dp(24), 0);
        head.addView(Fluid.title(activity, "Look", p));
        subtitle = Fluid.text(activity, "Look needs Android 11 or newer.", 14, p.sub, Typeface.DEFAULT);
        subtitle.setPadding(0, dp(6), 0, 0);
        head.addView(subtitle);
        list.addView(head);
        LinearLayout card = card();
        TextView note = Fluid.text(activity, "This phone runs an older Android, so Look has nothing to change here. "
                + "Instagram keeps its own colors.", 15, p.text, Typeface.DEFAULT);
        note.setLineSpacing(0, 1.2f);
        note.setPadding(dp(20), dp(16), dp(20), dp(10));
        card.addView(note);
        list.addView(card, cardLp(18));
    }

    private void buildContent(LinearLayout list) {
        int accent = b(LookPatch.SETTINGS.enabled) ? LookSettings.read(activity).accent : p.accent;
        list.addView(app.southstar21.extension.instagram.preview.PageHeroes.look(activity, accent),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(app.southstar21.extension.instagram.preview.Hero.HEIGHT_DP)));
        subtitle = addPageHead(list, "Look", "");

        // Centered under the header, as every page's title is.
        if (subtitle.getParent() instanceof LinearLayout) {
            LinearLayout head = (LinearLayout) subtitle.getParent();
            head.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
            for (int k = 0; k < head.getChildCount(); k++) {
                View v = head.getChildAt(k);
                if (v instanceof TextView) ((TextView) v).setGravity(android.view.Gravity.CENTER);
            }
        }

        // The patch's own switch, with its icon.
        LinearLayout masterCard = card();
        master = new SpringSwitch(activity, p.dark, p.accent);
        master.setChecked(b(LookPatch.SETTINGS.enabled), false);
        masterRow = Fluid.switchRow(activity, p, "Look", masterSub(), master);
        master.setListener(on -> {
            put(LookPatch.SETTINGS.enabled, on ? 1 : 0);
            Fluid.setRowSub(masterRow, masterSub());
        });
        ImageView tile = new ImageView(activity);
        headTile = tile;
        tile.setImageDrawable(PatchIcons.tile(LookPatch.SETTINGS, density, 34));
        LinearLayout.LayoutParams tileLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        tileLp.setMarginEnd(dp(14));
        masterRow.addView(tile, 0, tileLp);
        masterRow.setPaddingRelative(dp(16), masterRow.getPaddingTop(), masterRow.getPaddingEnd(),
                masterRow.getPaddingBottom());
        masterCard.addView(masterRow);
        list.addView(masterCard, cardLp(16));
        rows.put(LookPatch.SETTINGS.enabled, masterCard);
        View stopped = app.southstar21.extension.instagram.ui.StoppedNote.line(activity, p,
                LookPatch.SETTINGS.title, 32);
        if (stopped != null) list.addView(stopped);
        View status = app.southstar21.extension.instagram.ui.StatusNote.lines(activity, p, LookPatch.SETTINGS.title, 32);
        if (status != null) list.addView(status);
        TextView taken = takenNote();
        if (taken != null) list.addView(taken);

        addStage(list, 0);
        looksSection();

        // One row for each part of a look, opening its own page.
        list.addView(heading("Make it yours", ""));
        LinearLayout parts = card();
        for (int i = 0; i < SECTION_NAMES.length; i++) {
            final int section = i;
            sectionRows[i] = openRow(SECTION_ICONS[i], SECTION_NAMES[i], null, () -> openSection(section));
            sectionRows[i].setContentDescription(Tr.f("%s, opens its page", Tr.t(SECTION_NAMES[i])));
            parts.addView(sectionRows[i]);
        }
        list.addView(parts, cardLp(0));
        if (GlassPresets.available()) {
            TextView glassNote = Fluid.text(activity, "Glass has a page of its own, under Style in the menu. Looks "
                    + "marked + glass turn it on too, and Apply says so.", 13, p.sub, Typeface.DEFAULT);
            glassNote.setLineSpacing(0, 1.2f);
            glassNote.setPadding(dp(32), dp(14), dp(32), 0);
            list.addView(glassNote);
        }
        TextView note = Fluid.text(activity, "Every change shows after Instagram restarts.", 13, p.sub,
                Typeface.DEFAULT);
        note.setLineSpacing(0, 1.2f);
        note.setPadding(dp(32), dp(10), dp(32), dp(8));
        list.addView(note);

        // Each part's page is built once the studio is in, one a frame, and kept, so the draft,
        // reset and search reach every control. Built all at once here, they held the studio's
        // opening back. Anything that needs them first builds what's left (ensureSections).
        homeList.postDelayed(this::buildNextSection, 460);
    }

    /** The previews and their controls, starting on screen {@code start}. */
    private void addStage(LinearLayout page, int start) {
        Stage stage = new Stage(start);
        stages.add(stage);
        // The box reaches into the room its phones keep for their shadows, above and below, so
        // the page doesn't cut them off; everything else stays where it was.
        int room = dp(app.southstar21.extension.instagram.liquidglass.PhoneFrame.SHADOW_ROOM_DP);
        LinearLayout.LayoutParams carouselLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(282) + 2 * room);
        carouselLp.topMargin = dp(12) - room;
        carouselLp.bottomMargin = -room;
        page.addView(stage.box, carouselLp);
        page.addView(stage.controls());
    }

    /** Builds the next part's page not built yet; then the next, on the frame after. */
    private void buildNextSection() {
        if (closing || built) return;
        for (int i = 0; i < SECTION_NAMES.length; i++) {
            if (sectionLists[i] == null) {
                buildSectionPage(i);
                if (!built) homeList.postOnAnimation(this::buildNextSection);
                return;
            }
        }
    }

    /** Every part's page, now: for what needs their controls before they were built later on. */
    private void ensureSections() {
        if (built) return;
        for (int i = 0; i < SECTION_NAMES.length; i++) {
            if (sectionLists[i] == null) buildSectionPage(i);
        }
    }

    private void buildSectionPage(int i) {
        LinearLayout page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        sectionLists[i] = page;
        LinearLayout was = this.list;
        this.list = page;
        addPageHead(page, SECTION_NAMES[i], SECTION_LINES[i]);
        addStage(page, SECTION_STAGE[i]);
        buildSection(i);
        this.list = was;
        for (LinearLayout l : sectionLists) if (l == null) return;
        // The last one: the fonts load, and the new previews take the draft.
        built = true;
        for (int f = 0; f < fonts.length; f++) requestFont(f);
        redraw();
    }

    /** Opens a part's page over the home page. */
    private void openSection(int section) {
        if (applying || closing || onSmallPage()) return;
        ensureSections();
        list = sectionLists[section];
        pushPage(list);
    }

    /** The part a setting is on, or -1 for the home page's. */
    private static int sectionOf(Setting s) {
        if (s == LookSettings.STYLE || s == LookSettings.RINGS || s == LookSettings.BUBBLES
                || s == LookSettings.BADGES || s == LookSettings.HEART || s == LookSettings.ICONS) return COLOR;
        if (s == LookSettings.DARK || s == LookSettings.LIGHT || s == LookSettings.TINT) return BACKGROUND;
        if (s == LookSettings.CORNERS || s == LookSettings.BUTTONS || s == LookSettings.AVATARS
                || s == LookSettings.POST_CORNERS || s == LookSettings.POST_CARDS) return SHAPES;
        if (s == LookSettings.FONT || s == LookSettings.TEXT_SIZE) return TYPE;
        if (s == LookSettings.DENSITY || s == LookSettings.LARGE_STORIES || s == LookSettings.THICK_STORY_BAR
                || s == LookSettings.HEADER || s == LookSettings.HEADER_CUSTOM) return LAYOUT;
        if (s == LookSettings.GLOW || glowOnly(s)) return GLOW;
        return -1;
    }

    /** A part's cards, into {@link #list} (its page). */
    private void buildSection(int section) {
        switch (section) {
            case COLOR:
                colorSection();
                break;
            case BACKGROUND:
                backgroundSection();
                break;
            case SHAPES:
                shapesSection();
                break;
            case TYPE:
                typeSection();
                break;
            case LAYOUT:
                layoutSection();
                break;
            default:
                glowSection();
                break;
        }
    }

    private void colorSection() {
        list.addView(heading(LookSettings.STYLE.title, ""));
        styleGrid = card();
        styleGrid.setPadding(dp(6), dp(8), dp(6), dp(12));
        list.addView(styleGrid, cardLp(0));
        rows.put(LookSettings.STYLE, styleGrid);
        fillStyles();
        list.addView(heading("Shows on", ""));
        LinearLayout where = card();
        for (BooleanSetting s : new BooleanSetting[]{LookSettings.RINGS, LookSettings.BUBBLES, LookSettings.BADGES,
                LookSettings.HEART, LookSettings.ICONS}) {
            where.addView(toggle(s));
        }
        list.addView(where, cardLp(0));
    }

    private void backgroundSection() {
        backgrounds = card();
        darkChoice = choice(LookSettings.DARK, i -> put(LookSettings.DARK, i));
        backgrounds.addView(darkChoice.block);
        lightChoice = choice(LookSettings.LIGHT, i -> put(LookSettings.LIGHT, i));
        backgrounds.addView(lightChoice.block);
        tintSlider = new Fluid.PillSlider(activity, p, LookSettings.TINT.title, LookSettings.TINT.min,
                LookSettings.TINT.max, v(LookSettings.TINT));
        tintSlider.setStock(defaultOf(LookSettings.TINT));
        tintSlider.setFormat(value -> value + "%");
        tintSlider.setListener((value, fromUser) -> {
            if (fromUser) put(LookSettings.TINT, value);
        });
        FrameLayout.LayoutParams sliderLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        sliderLp.setMargins(dp(22), dp(10), dp(22), dp(4));
        tintReveal = new Reveal(tintSlider, sliderLp, dp(14), tinted());
        backgrounds.addView(tintReveal.box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                tintReveal.startHeight()));
        rows.put(LookSettings.TINT, tintReveal.box);
        list.addView(backgrounds, cardLp(18));
    }

    private void shapesSection() {
        LinearLayout shapes = card();
        cornerChoice = choice(LookSettings.CORNERS, i -> put(LookSettings.CORNERS, i));
        shapes.addView(cornerChoice.block);
        buttonChoice = choice(LookSettings.BUTTONS, i -> put(LookSettings.BUTTONS, i));
        shapes.addView(buttonChoice.block);
        avatarChoice = choice(LookSettings.AVATARS, i -> put(LookSettings.AVATARS, i));
        shapes.addView(avatarChoice.block);
        cornerSample = new CornerSample();
        LinearLayout.LayoutParams sampleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(112));
        sampleLp.setMargins(dp(22), dp(10), dp(22), dp(4));
        shapes.addView(cornerSample, sampleLp);
        postCornerSlider = new Fluid.PillSlider(activity, p, LookSettings.POST_CORNERS.title,
                LookSettings.POST_CORNERS.min, LookSettings.POST_CORNERS.max, v(LookSettings.POST_CORNERS));
        postCornerSlider.setStock(defaultOf(LookSettings.POST_CORNERS));
        postCornerSlider.setFormat(value -> value == 0 ? "Square" : value + " dp");
        postCornerSlider.setListener((value, fromUser) -> {
            if (fromUser) put(LookSettings.POST_CORNERS, value);
        });
        shapes.addView(sliderRow(postCornerSlider, LookSettings.POST_CORNERS));
        shapes.addView(toggle(LookSettings.POST_CARDS));
        list.addView(shapes, cardLp(18));
    }

    private void glowSection() {
        glowCard = card();
        glowChoice = choice(LookSettings.GLOW, 11.5f, i -> put(LookSettings.GLOW, i));
        glowCard.addView(glowChoice.block);
        strengthSlider = new Fluid.PillSlider(activity, p, LookSettings.GLOW_STRENGTH.title,
                LookSettings.GLOW_STRENGTH.min, LookSettings.GLOW_STRENGTH.max, v(LookSettings.GLOW_STRENGTH));
        strengthSlider.setStock(defaultOf(LookSettings.GLOW_STRENGTH));
        strengthSlider.setFormat(value -> value + "%");
        strengthSlider.setListener((value, fromUser) -> {
            if (fromUser) put(LookSettings.GLOW_STRENGTH, value);
        });
        spreadSlider = new Fluid.PillSlider(activity, p, LookSettings.GLOW_SPREAD.title,
                LookSettings.GLOW_SPREAD.min, LookSettings.GLOW_SPREAD.max, v(LookSettings.GLOW_SPREAD));
        spreadSlider.setStock(defaultOf(LookSettings.GLOW_SPREAD));
        spreadSlider.setFormat(value -> value + "%");
        spreadSlider.setListener((value, fromUser) -> {
            if (fromUser) put(LookSettings.GLOW_SPREAD, value);
        });
        LinearLayout glowSliders = new LinearLayout(activity);
        glowSliders.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.setMargins(dp(22), dp(10), dp(22), dp(4));
        glowSliders.addView(strengthSlider, pillLp);
        glowSliders.addView(spreadSlider, pillLp);
        // Reels and chats only light up with the glow on: hidden with the sliders while it is off.
        glowSliders.addView(toggle(LookSettings.GLOW_REELS));
        glowSliders.addView(toggle(LookSettings.GLOW_CHATS));
        FrameLayout.LayoutParams glowLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        glowReveal = new Reveal(glowSliders, glowLp, 0, glowOn());
        glowCard.addView(glowReveal.box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                glowReveal.startHeight()));
        rows.put(LookSettings.GLOW_STRENGTH, glowReveal.box);
        rows.put(LookSettings.GLOW_SPREAD, glowReveal.box);
        TextView glowNote = Fluid.text(activity, "A small cost: reads 16 colors from each picture, and once a second "
                + "while it follows a video. Pauses on Battery Saver.", 13, p.sub, Typeface.DEFAULT);
        glowNote.setLineSpacing(0, 1.2f);
        glowNote.setPadding(dp(20), dp(10), dp(20), dp(4));
        glowCard.addView(glowNote);
        list.addView(glowCard, cardLp(18));
    }

    /** A small grey heading over a card, with words at its end (or none). */
    private LinearLayout heading(String title, String endWords) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(32), dp(22), dp(32), dp(10));
        row.addView(Fluid.text(activity, title, 14, p.sub, Fluid.MEDIUM), new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView end = Fluid.text(activity, endWords, 12.5f, p.sub, Fluid.MEDIUM);
        row.addView(end);
        return row;
    }

    // region Help

    /** What each part of the studio does, in one sheet. */
    private static final String[][] HELP = {
            {"The previews", "Home, a profile and a chat with your draft on them. Swipe or tap one at the "
                    + "side to switch, and see them by day or by night. Each part's page has its own."},
            {"Looks", "Whole looks in one tap: each sets the style, backgrounds, shapes, type, layout and "
                    + "glow. The ones marked + glass (Glass, Soft, Neon and Calm) turn Liquid Glass on too. "
                    + "Change anything after to make it your own mix."},
            {"Make it yours", "One row for each part of a look. Its value is under its name; tap it to open "
                    + "that part's page, and Back to come back here."},
            {"Style", "The color Instagram's blue turns into. Wallpaper takes your phone's accent color, "
                    + "Custom any color you pick. In the Instagram style, Like heart and Icons still apply, in "
                    + "Instagram's blue."},
            {"What it costs", "Almost nothing: the colors, shapes, type and layout are set once, as "
                    + "Instagram starts. Only the glow draws a little as posts and chats appear, and it "
                    + "pauses on Battery Saver."},
            {"Type", "One font for all of Instagram, and the text size on top of your phone's. Google's "
                    + "fonts download through Play services."},
            {"Apply", "Nothing changes in Instagram until you press it, and Instagram restarts to show it. "
                    + "Reset puts every value back to its default."},
    };

    private void showHelp() {
        LinearLayout sheet = BottomSheet.card(activity, p);
        sheet.addView(BottomSheet.title(activity, p, "What each thing does"));
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(24), dp(4), dp(24), dp(4));
        for (String[] row : HELP) {
            TextView name = Fluid.text(activity, row[0], 15, p.text, Fluid.BOLD);
            name.setPadding(0, dp(14), 0, 0);
            rows.addView(name);
            TextView say = Fluid.text(activity, row[1], 14, p.sub, Typeface.DEFAULT);
            say.setLineSpacing(0, 1.2f);
            say.setPadding(0, dp(3), 0, 0);
            rows.addView(say);
        }
        ScrollView scroller = new ScrollView(activity);
        scroller.setVerticalScrollBarEnabled(false);
        scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroller.addView(rows);
        int max = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.62f);
        FrameLayout box = new FrameLayout(activity) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
            }
        };
        box.addView(scroller);
        sheet.addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        Runnable[] dismiss = new Runnable[1];
        sheet.addView(BottomSheet.buttons(activity, Fluid.button(activity, p, "Got it", true,
                () -> dismiss[0].run())));
        dismiss[0] = BottomSheet.present(activity, sheet, 0.3f, p.dark, false, null);
    }

    // endregion

    // region Looks

    /** The looks as small previews you tap to try, and which one the draft matches. */
    private void looksSection() {
        LinearLayout head = heading("Looks", "");
        looksStatus = (TextView) head.getChildAt(1);
        list.addView(head);
        HorizontalScrollView strip = new HorizontalScrollView(activity);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setOverScrollMode(View.OVER_SCROLL_NEVER);
        strip.setClipToPadding(false);
        looksRow = new LinearLayout(activity);
        looksRow.setPadding(dp(16), 0, dp(16), dp(4));
        strip.addView(looksRow);
        list.addView(strip);
        for (int i = 0; i < LookPresets.ALL.length; i++) {
            final int index = i;
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout frame = new FrameLayout(activity);
            frame.setPadding(dp(3), dp(3), dp(3), dp(3));
            FrameLayout clip = new FrameLayout(activity);
            clip.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(12));
                }
            });
            clip.setClipToOutline(true);
            LookPreview thumb = new LookPreview(activity, LookPreview.HOME);
            clip.addView(thumb, new FrameLayout.LayoutParams(dp(78), dp(144)));
            frame.addView(clip, new FrameLayout.LayoutParams(dp(78), dp(144)));
            lookThumbs.add(thumb);
            lookCards.add(frame);
            tile.addView(frame, new LinearLayout.LayoutParams(dp(84), dp(150)));
            TextView name = Fluid.text(activity, LookPresets.ALL[i].name, 13, p.sub, Fluid.BOLD);
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            name.setPadding(0, dp(7), 0, 0);
            tile.addView(name);
            lookNames.add(name);
            // Which looks turn Liquid Glass on, since it has its own page now.
            boolean glass = GlassPresets.available() && LookPresets.ALL[i].glass == GlassPresets.ON;
            TextView plus = Fluid.text(activity, glass ? "+ glass" : "", 11.5f, p.accentInk, Fluid.MEDIUM);
            plus.setGravity(Gravity.CENTER_HORIZONTAL);
            plus.setPadding(0, dp(2), 0, 0);
            plus.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            tile.addView(plus);
            tile.setClickable(true);
            tile.setContentDescription(Tr.f("%s look.", Tr.t(LookPresets.ALL[i].name)) + " " + Tr.t(LookPresets.ALL[i].note));
            tile.setOnClickListener(v -> {
                tick(v);
                pickLook(index);
            });
            Fluid.press(tile, 0.94f, 0.92f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(90), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(3), dp(4), dp(3), 0);
            looksRow.addView(tile, lp);
        }
        thumbKey++;
    }

    /** Draws each look's thumbnail for the draft's day or night and the fonts that have arrived. */
    private void drawThumbs() {
        if (thumbDrawn == thumbKey) return;
        thumbDrawn = thumbKey;
        for (int i = 0; i < lookThumbs.size(); i++) {
            LookPresets.Preset look = LookPresets.ALL[i];
            Map<String, Integer> m = keyed(look);
            LookSettings.Values values = valuesOf(m);
            LookPreview thumb = lookThumbs.get(i);
            thumb.setLook(values, Palette.preview(values, night), night);
            thumb.setPost(m.get(LookSettings.POST_CORNERS.key), m.get(LookSettings.POST_CARDS.key) != 0,
                    m.get(LookSettings.GLOW.key) != LookSettings.GLOW_OFF, m.get(LookSettings.GLOW_STRENGTH.key),
                    m.get(LookSettings.GLOW_SPREAD.key));
            thumb.setType(fonts[m.get(LookSettings.FONT.key)], m.get(LookSettings.TEXT_SIZE.key));
            thumb.setLayout(m.get(LookSettings.AVATARS.key), m.get(LookSettings.HEADER.key), look.headerText);
        }
    }

    /** The look the draft matches: Instagram's while Look is off, -1 for none. */
    private int matchedLook() {
        if (!b(LookPatch.SETTINGS.enabled)) return 0;
        for (int i = 1; i < LookPresets.ALL.length; i++) if (matches(LookPresets.ALL[i])) return i;
        return -1;
    }

    private boolean matches(LookPresets.Preset look) {
        for (Map.Entry<Setting, Integer> e : look.values.entrySet()) {
            Setting s = e.getKey();
            // What the draft ignores doesn't tell looks apart.
            if (counts(s) && v(s) != e.getValue()) return false;
        }
        if (look.values.get(LookSettings.HEADER) == LookSettings.HEADER_TEXT
                && !headerDraft.trim().equals(look.headerText)) {
            return false;
        }
        return !GlassPresets.available() || look.glass == LookPresets.GLASS_KEEP || draft.get(GLASS) == look.glass;
    }

    /** Rings the matching look's card and says its name (or that it is your own mix). */
    private void markLooks() {
        drawThumbs();
        int now = matchedLook();
        if (now == matched) return;
        matched = now;
        for (int i = 0; i < lookCards.size(); i++) {
            boolean on = i == now;
            GradientDrawable ring = new GradientDrawable();
            ring.setCornerRadius(dp(15));
            ring.setStroke(on ? dp(2.5f) : Math.max(1, dp(1)), on ? p.accent : p.rim);
            lookCards.get(i).setBackground(ring);
            lookNames.get(i).setTextColor(on ? p.text : p.sub);
            ((View) lookCards.get(i).getParent()).setSelected(on);
        }
        looksStatus.setText(Tr.t(now >= 0 ? LookPresets.ALL[now].name : "Your own mix"));
    }

    /** Puts a look in the draft: every setting it covers, and its glass when Liquid Glass is there. */
    private void pickLook(int index) {
        if (applying) return;
        LookPresets.Preset look = LookPresets.ALL[index];
        if (index == 0) {
            // Instagram's look: Look off, and what Look has stored back to its defaults on Apply.
            // Meanwhile the controls show Instagram's own values, not the defaults (Grape...).
            for (Setting s : settings) {
                if (s == LookPatch.SETTINGS.enabled) continue;
                Integer stock = look.values.get(s);
                draft.put(s.key, stock != null ? stock : defaultOf(s));
            }
            headerDraft = "";
            // Look's glass goes with it on Apply (GlassPresets.release); nothing new is switched on.
            if (GlassPresets.available()) draft.put(GLASS, stored.get(GLASS));
            draft.put(LookPatch.SETTINGS.enabled.key, 0);
            if (master != null) master.setChecked(false, true);
            Fluid.setRowSub(masterRow, masterSub());
            pendingStock = true;
        } else {
            pendingStock = false;
            for (Map.Entry<Setting, Integer> e : look.values.entrySet()) draft.put(e.getKey().key, e.getValue());
            if (look.values.get(LookSettings.HEADER) == LookSettings.HEADER_TEXT) headerDraft = look.headerText;
            if (GlassPresets.available() && look.glass != LookPresets.GLASS_KEEP) draft.put(GLASS, look.glass);
            turnOnInDraft();
        }
        refreshControls();
        redraw();
    }

    // endregion

    // region Type and layout

    private void typeSection() {
        fontCard = card();
        for (int i = 0; i < LookSettings.FONT_NAMES.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPaddingRelative(dp(20), dp(11), dp(16), dp(11));
            row.setMinimumHeight(dp(60));
            LinearLayout words = new LinearLayout(activity);
            words.setOrientation(LinearLayout.VERTICAL);
            TextView name = Fluid.text(activity, LookSettings.FONT_NAMES[i], 17, p.text, Typeface.DEFAULT);
            TextView sample = Fluid.text(activity, fontSample(i), 13, p.sub, Typeface.DEFAULT);
            sample.setPadding(0, dp(3), 0, 0);
            words.addView(name);
            words.addView(sample);
            fontNames[i] = name;
            fontSamples[i] = sample;
            row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            ImageView tickView = new ImageView(activity);
            tickView.setImageDrawable(Fluid.icon(activity, Fluid.Icon.CHECK, p.accent, 22));
            fontTicks[i] = tickView;
            row.addView(tickView, new LinearLayout.LayoutParams(dp(26), dp(26)));
            row.setClickable(true);
            row.setOnClickListener(v -> pickFont(index));
            Fluid.press(row, 0.98f, 0.96f);
            fontCard.addView(row);
        }
        markFonts();
        rows.put(LookSettings.FONT, fontCard);
        textSizeSlider = new Fluid.PillSlider(activity, p, LookSettings.TEXT_SIZE.title, LookSettings.TEXT_SIZE.min,
                LookSettings.TEXT_SIZE.max, v(LookSettings.TEXT_SIZE));
        textSizeSlider.setStock(defaultOf(LookSettings.TEXT_SIZE));
        textSizeSlider.setFormat(value -> value == 100 ? "Instagram's" : value + "%");
        textSizeSlider.setListener((value, fromUser) -> {
            if (fromUser) put(LookSettings.TEXT_SIZE, value);
        });
        fontCard.addView(sliderRow(textSizeSlider, LookSettings.TEXT_SIZE));
        TextView fontNote = Fluid.text(activity, "Google's fonts download through Play services when they first "
                + "show here: regular and bold for the previews, the other weights when you apply one.", 13, p.sub,
                Typeface.DEFAULT);
        fontNote.setPadding(dp(20), dp(10), dp(20), dp(4));
        fontCard.addView(fontNote);
        list.addView(fontCard, cardLp(18));
    }

    private String fontSample(int index) {
        if (index == LookSettings.FONT_INSTAGRAM) return "As it ships";
        if (index == LookSettings.FONT_PHONE) return "Follows Android";
        if (index == LookSettings.FONT_FILE) {
            String file = LookFonts.pickedFileName(activity);
            return file == null ? ".ttf or .otf" : file;
        }
        return "Golden hour on the ridge, 1,204 likes";
    }

    /** Each font's name and sample in the font itself, and a tick on the chosen one. */
    private void markFonts() {
        int chosen = v(LookSettings.FONT);
        for (int i = 0; i < fontNames.length; i++) {
            if (fontNames[i] == null) continue;
            Typeface face = fonts[i] == null ? Typeface.DEFAULT : fonts[i];
            fontNames[i].setTypeface(face, Typeface.BOLD);
            fontSamples[i].setTypeface(face);
            fontSamples[i].setText(Tr.t(fontSample(i)));
            fontTicks[i].setVisibility(i == chosen ? View.VISIBLE : View.INVISIBLE);
            View row = (View) fontNames[i].getParent().getParent();
            row.setContentDescription(Tr.f("%s font", Tr.t(LookSettings.FONT_NAMES[i])));
            row.setSelected(i == chosen);
        }
    }

    /** Loads font {@code index} for the previews once; the callback may come at once or later. */
    private void requestFont(int index) {
        if (fontAsked[index]) return;
        if (index == LookSettings.FONT_FILE && LookFonts.pickedFileName(activity) == null) return;
        fontAsked[index] = true;
        LookFonts.preview(activity, index, face -> {
            fonts[index] = face;
            if (!built || closing) return;
            markFonts();
            thumbKey++;
            redraw();
        });
    }

    private void pickFont(int index) {
        if (applying) return;
        if (index == LookSettings.FONT_FILE && (v(LookSettings.FONT) == index
                || LookFonts.pickedFileName(activity) == null)) {
            // A new file: the first one, or another one when this is already the chosen font.
            LookFonts.pickFile(activity, () -> {
                if (closing) return;
                fontAsked[index] = false;
                requestFont(index);
                put(LookSettings.FONT, index);
                markFonts();
            });
            return;
        }
        put(LookSettings.FONT, index);
        requestFont(index);
        markFonts();
    }

    private void layoutSection() {
        LinearLayout card = card();
        densityChoice = choice(LookSettings.DENSITY, i -> put(LookSettings.DENSITY, i));
        card.addView(densityChoice.block);
        card.addView(toggle(LookSettings.LARGE_STORIES));
        card.addView(toggle(LookSettings.THICK_STORY_BAR));
        headerChoice = choice(LookSettings.HEADER, i -> put(LookSettings.HEADER, i));
        card.addView(headerChoice.block);
        headerField = new EditText(activity);
        headerField.setText(headerDraft);
        headerField.setHint(Tr.t(LookSettings.HEADER_CUSTOM.hint));
        headerField.setHintTextColor(p.sub);
        headerField.setTextColor(p.text);
        headerField.setTextSize(16);
        headerField.setSingleLine(true);
        headerField.setInputType(InputType.TYPE_CLASS_TEXT);
        headerField.setImeOptions(EditorInfo.IME_ACTION_DONE);
        headerField.setFilters(new InputFilter[]{new InputFilter.LengthFilter(LookSettings.HEADER_CUSTOM.maxLength)});
        headerField.setBackground(Fluid.card(activity, p, 14));
        headerField.setPadding(dp(16), dp(12), dp(16), dp(12));
        headerField.setContentDescription(Tr.t(LookSettings.HEADER_CUSTOM.title));
        headerField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (settingText || applying) return;
                pendingStock = false;
                headerDraft = s.toString();
                redraw();
            }
        });
        headerField.setOnEditorActionListener((v, action, event) -> {
            hideKeyboard();
            return true;
        });
        FrameLayout.LayoutParams fieldLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        fieldLp.setMargins(dp(22), dp(10), dp(22), dp(4));
        headerReveal = new Reveal(headerField, fieldLp, dp(14), headerTextCounts() && b(LookPatch.SETTINGS.enabled));
        card.addView(headerReveal.box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                headerReveal.startHeight()));
        rows.put(LookSettings.HEADER_CUSTOM, headerReveal.box);
        list.addView(card, cardLp(18));
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && headerField != null) imm.hideSoftInputFromWindow(headerField.getWindowToken(), 0);
        if (root != null) root.requestFocus();
    }

    // endregion

    private LinearLayout card() {
        // Its rows' presses stay inside its corners and reach its edges.
        LinearLayout card = new Fluid.RowCard(activity, dp(4), dp(10));
        card.setBackground(Fluid.card(activity, p, 24));
        return card;
    }

    private LinearLayout.LayoutParams cardLp(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(16), dp(top), dp(16), 0);
        return lp;
    }

    /** A pill slider with the margins the cards give theirs, as one row for search to point at. */
    private View sliderRow(Fluid.PillSlider slider, Setting s) {
        FrameLayout row = new FrameLayout(activity);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(22), dp(10), dp(22), dp(4));
        row.addView(slider, lp);
        rows.put(s, row);
        return row;
    }

    /** A choice setting's block: its title over its segmented control, which TalkBack reads as one. */
    private Choice choice(ChoiceSetting s, Fluid.Segmented.Listener listener) {
        return choice(s, 12.5f, listener);
    }

    private Choice choice(ChoiceSetting s, float textSp, Fluid.Segmented.Listener listener) {
        Choice choice = new Choice(s.title, s.labels, v(s), 42, textSp, listener);
        LinearLayout block = new LinearLayout(activity);
        block.setOrientation(LinearLayout.VERTICAL);
        TextView label = Fluid.text(activity, s.title, 14, p.sub, Fluid.MEDIUM);
        // The control says its name itself.
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        labelLp.setMargins(dp(20), dp(14), dp(20), dp(8));
        block.addView(label, labelLp);
        LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        segLp.setMargins(dp(16), 0, dp(16), dp(4));
        block.addView(choice, segLp);
        choice.block = block;
        rows.put(s, block);
        return choice;
    }

    /**
     * A {@link Fluid.Segmented} with its name, as one item for TalkBack: it says the name and the
     * choice, a double tap picks the next one, and scrolling (the volume keys) steps through them.
     */
    private final class Choice extends FrameLayout {
        final Fluid.Segmented seg;
        private final String name;
        private final String[] labels;
        private final Fluid.Segmented.Listener listener;
        /** The title and the control together, for search to point at. */
        LinearLayout block;

        Choice(String name, String[] labels, int chosen, float heightDp, float textSp,
               Fluid.Segmented.Listener listener) {
            super(activity);
            this.name = name;
            this.labels = labels;
            this.listener = listener;
            seg = new Fluid.Segmented(activity, p, labels, chosen, heightDp, textSp);
            seg.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            seg.setListener(i -> {
                describe();
                listener.onPicked(i);
            });
            addView(seg, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
            describe();
        }

        /** Shows {@code index} without telling the listener (the draft already has it). */
        void set(int index, boolean animate) {
            seg.setChosen(index, animate);
            describe();
        }

        private void describe() {
            int i = seg.chosen();
            setContentDescription(Tr.f("%1$s, %2$s, %3$s of %4$s", Tr.t(name), Tr.t(labels[i]), i + 1, labels.length));
        }

        /** Picks {@code index} as a tap would. */
        private void pick(int index) {
            if (applying || index == seg.chosen()) return;
            set(index, true);
            listener.onPicked(index);
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClickable(true);
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK,
                    "pick the next one"));
            if (seg.chosen() < labels.length - 1) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            }
            if (seg.chosen() > 0) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            int i = seg.chosen();
            if (action == AccessibilityNodeInfo.ACTION_CLICK) {
                pick((i + 1) % labels.length);
                return true;
            }
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD && i < labels.length - 1) {
                pick(i + 1);
                return true;
            }
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD && i > 0) {
                pick(i - 1);
                return true;
            }
            return super.performAccessibilityAction(action, arguments);
        }
    }

    /** A switch row with the setting's own title and summary, as search shows them. */
    private View toggle(BooleanSetting s) {
        SpringSwitch sw = new SpringSwitch(activity, p.dark, p.accent);
        sw.setChecked(b(s), false);
        sw.setListener(checked -> put(s, checked ? 1 : 0));
        LinearLayout row = Fluid.switchRow(activity, p, s.title, s.summary, sw);
        switches.put(s, sw);
        switchRows.put(s, row);
        rows.put(s, row);
        return row;
    }

    /**
     * Dims the rows that need a style with its own color while the Instagram style is picked,
     * and says so under them. Still usable: their values wait for a style.
     */
    private void markStyleRows() {
        boolean on = styled();
        if (styleRowsOn != null && styleRowsOn == on) return;
        boolean animate = styleRowsOn != null;
        styleRowsOn = on;
        for (BooleanSetting s : STYLE_ONLY) {
            LinearLayout row = switchRows.get(s);
            if (row == null) continue;
            Fluid.setRowSub(row, on ? s.summary : NEEDS_STYLE);
            float alpha = on ? 1f : 0.45f;
            row.animate().cancel();
            if (animate) row.animate().alpha(alpha).setDuration(Motion.BASE).setInterpolator(Motion.EASE).start();
            else row.setAlpha(alpha);
        }
        for (BooleanSetting s : STYLE_TOO_ROWS) {
            LinearLayout row = switchRows.get(s);
            if (row != null) Fluid.setRowSub(row, on ? s.summary : STYLE_TOO);
        }
    }

    private void cancelReveals() {
        if (tintReveal != null) tintReveal.cancel();
        if (glowReveal != null) glowReveal.cancel();
        if (headerReveal != null) headerReveal.cancel();
    }

    /**
     * A row that opens and closes with a switch, easing its height so nothing below jumps. A turn
     * while one is under way starts from where that one got to.
     */
    private final class Reveal {
        final FrameLayout box;
        private final View content;
        private final FrameLayout.LayoutParams contentLp;
        /** The content's top and bottom margins, which the open height includes. */
        private final int extra;
        boolean shown;
        /** The height animation, cancelled when the row turns again or the studio closes. */
        private ValueAnimator anim;

        Reveal(View content, FrameLayout.LayoutParams lp, int extra, boolean shown) {
            box = new FrameLayout(activity);
            box.setClipChildren(true);
            box.addView(content, lp);
            this.content = content;
            this.contentLp = lp;
            this.extra = extra;
            this.shown = shown;
            box.setAlpha(shown ? 1f : 0f);
            box.setVisibility(shown ? View.VISIBLE : View.GONE);
        }

        /** The box's height to start with: it wraps its content while open. */
        int startHeight() {
            return shown ? ViewGroup.LayoutParams.WRAP_CONTENT : 0;
        }

        /** The open height, measured at the card's width: the list's less the cards' 16 dp margins. */
        private int openHeight() {
            int w = list != null && list.getWidth() > 0 ? list.getWidth()
                    : activity.getResources().getDisplayMetrics().widthPixels;
            w -= dp(32) + contentLp.leftMargin + contentLp.rightMargin;
            content.measure(View.MeasureSpec.makeMeasureSpec(Math.max(0, w), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            return content.getMeasuredHeight() + extra;
        }

        /** Stops the height and the fade where they are. */
        void cancel() {
            if (anim != null) anim.cancel();
            anim = null;
            box.animate().cancel();
        }

        void show(boolean on, boolean animate) {
            if (on == shown) return;
            shown = on;
            cancel();
            ViewGroup.LayoutParams lp = box.getLayoutParams();
            int from = lp.height >= 0 ? lp.height : box.getHeight(), to = on ? openHeight() : 0;
            if (on) box.setVisibility(View.VISIBLE);
            if (!animate) {
                lp.height = on ? ViewGroup.LayoutParams.WRAP_CONTENT : 0;
                box.setLayoutParams(lp);
                box.setAlpha(on ? 1f : 0f);
                box.setVisibility(on ? View.VISIBLE : View.GONE);
                return;
            }
            ValueAnimator grow = ValueAnimator.ofInt(from, to);
            grow.setDuration(Motion.LONG);
            grow.setInterpolator(Motion.SPRING);
            grow.addUpdateListener(a -> {
                lp.height = (int) a.getAnimatedValue();
                box.setLayoutParams(lp);
            });
            grow.addListener(new AnimatorListenerAdapter() {
                private boolean cancelled;

                @Override
                public void onAnimationCancel(Animator animation) {
                    cancelled = true;
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    // A cancelled one leaves the row to whatever cancelled it.
                    if (cancelled) return;
                    if (anim == animation) anim = null;
                    if (!shown) {
                        box.setVisibility(View.GONE);
                    } else {
                        // Open, it wraps its content, so a wider or narrower card never clips it.
                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        box.setLayoutParams(lp);
                    }
                }
            });
            anim = grow;
            grow.start();
            box.animate().alpha(on ? 1f : 0f).setDuration(240).setInterpolator(Motion.EASE).start();
        }
    }

    /**
     * What HushGram or Piko take over from Look right now: the parts Instagram shows theirs of while
     * their setting is on, whatever is picked here. Null when they take nothing.
     */
    private TextView takenNote() {
        List<Yields.Yield> taken = Yields.takingOverLook();
        if (taken.isEmpty()) return null;
        StringBuilder text = new StringBuilder();
        for (Yields.Yield y : taken) {
            if (text.length() > 0) text.append('\n');
            text.append(Tr.f("%1$s's %2$s is on, so %3$s in place of Look's %4$s.", y.source.title, y.theirs,
                    Tr.t(y.result), Tr.t(y.lookPart())));
        }
        text.append('\n').append(Tr.t("What you pick here for those shows once theirs is off."));
        TextView note = Fluid.text(activity, text.toString(), 13, p.sub, Typeface.DEFAULT);
        note.setLineSpacing(0, 1.15f);
        note.setPadding(dp(32), dp(12), dp(32), 0);
        return note;
    }

    private String masterSub() {
        return b(LookPatch.SETTINGS.enabled) ? "On" : "Off, Instagram looks as it does";
    }

    /** The title's line and the Apply button, from the draft. */
    private void updateStatus() {
        int count = changes();
        subtitle.setText(count == 0 ? Tr.t("Colors, shapes and type for all of Instagram")
                : Tr.n(count, "1 change not applied yet", "%s changes not applied yet"));
        if (applying) apply.setText(Tr.t("Applying..."));
        else apply.setText(count == 0 ? Tr.t("Applied") : Tr.n(count, "Apply 1 change", "Apply %s changes"));
        apply.setContentDescription(Tr.t(count == 0 && !applying ? "Applied, nothing to apply" : null));
        apply.setTextColor(count == 0 ? p.sub : Color.WHITE);
        apply.setBackground(Fluid.pill(count == 0 ? p.idle : p.accent));
    }

    // endregion

    // region Previews

    /**
     * One set of previews: the three screens side by side, the chosen one in the middle (swipe or
     * tap a neighbor), with the screen's name, its dots and the Day and Night switch under them.
     * The home page has one, and so does each part's page.
     */
    private final class Stage {
        final FrameLayout[] frames = new FrameLayout[STAGES];
        final LookPreview[] previews = new LookPreview[STAGES];
        final FrameLayout box;
        int stage;
        private TextView stageName;
        private LinearLayout dots;

        Stage(int start) {
            stage = start;
            box = carousel();
        }

        @SuppressLint("ClickableViewAccessibility")
        private FrameLayout carousel() {
            FrameLayout box = new FrameLayout(activity) {
                private float downX, downY, anchorX;
                private boolean swiping;
                private int startStage, nearest;
                private android.view.VelocityTracker velocity;
                private final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();

                @Override
                public boolean dispatchTouchEvent(MotionEvent e) {
                    if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        if (velocity != null) velocity.recycle();
                        velocity = android.view.VelocityTracker.obtain();
                    }
                    if (velocity != null) velocity.addMovement(e);
                    return super.dispatchTouchEvent(e);
                }

                @Override
                public boolean onInterceptTouchEvent(MotionEvent e) {
                    if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        downX = e.getX();
                        downY = e.getY();
                        swiping = false;
                    } else if (e.getActionMasked() == MotionEvent.ACTION_MOVE && sideways(e)) {
                        startSwipe(e);
                        return true;
                    }
                    return false;
                }

                @Override
                public boolean onTouchEvent(MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downX = e.getX();
                            downY = e.getY();
                            swiping = false;
                            break;
                        case MotionEvent.ACTION_MOVE:
                            if (!swiping && sideways(e)) startSwipe(e);
                            if (swiping) follow(e.getX());
                            break;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            if (swiping) settle();
                            swiping = false;
                            break;
                        default:
                            break;
                    }
                    return true;
                }

                private boolean sideways(MotionEvent e) {
                    float dx = Math.abs(e.getX() - downX), dy = Math.abs(e.getY() - downY);
                    return dx > slop && dx > dy;
                }

                private void startSwipe(MotionEvent e) {
                    swiping = true;
                    anchorX = e.getX();
                    startStage = stage;
                    nearest = stage;
                    getParent().requestDisallowInterceptTouchEvent(true);
                }

                /** The previews follow the finger; past the first or last they give way slowly. */
                private void follow(float x) {
                    float position = startStage - dir() * (x - anchorX) / dp(STEP_DP);
                    if (position < 0f) position *= 0.3f;
                    else if (position > STAGES - 1) position = STAGES - 1 + (position - (STAGES - 1)) * 0.3f;
                    layoutFrames(position);
                    int now = Math.round(Math.max(0f, Math.min(STAGES - 1, position)));
                    if (now != nearest) {
                        nearest = now;
                        tick(this);
                        showName(now);
                    }
                }

                /** On to the nearest, or one on in a quick flick's direction. */
                private void settle() {
                    int target = nearest;
                    if (velocity != null) {
                        velocity.computeCurrentVelocity(1000);
                        float vx = velocity.getXVelocity();
                        if (Math.abs(vx) > dp(350)) {
                            target = Math.max(0, Math.min(STAGES - 1, startStage + (vx * dir() < 0 ? 1 : -1)));
                            if (Math.abs(target - startStage) < Math.abs(nearest - startStage)) target = nearest;
                        }
                    }
                    if (target != nearest) tick(this);
                    if (target != stage) pick(target);
                    else {
                        placeFrames(true);
                        showName(stage);
                    }
                }
            };
            box.setClipChildren(false);
            box.setClipToPadding(false);
            for (int i = 0; i < STAGES; i++) {
                final int which = i;
                FrameLayout frame = new FrameLayout(activity) {
                    @Override
                    public boolean dispatchTouchEvent(MotionEvent e) {
                        // The room around the phone is only for its shadow.
                        if (e.getActionMasked() == MotionEvent.ACTION_DOWN
                                && !app.southstar21.extension.instagram.liquidglass.PhoneFrame.onPhone(this, e)) {
                            return false;
                        }
                        return super.dispatchTouchEvent(e);
                    }

                    @Override
                    public boolean onInterceptTouchEvent(MotionEvent e) {
                        // The previews only show: a tap picks the screen.
                        return true;
                    }
                };
                frame.setClipChildren(false);
                frame.setClipToPadding(false);
                frame.setOnClickListener(v -> {
                    if (which == stage) return;
                    tick(v);
                    pick(which);
                });
                // In a phone, its screen shaped like the user's own, as in the Liquid Glass studio.
                LookPreview preview = new LookPreview(activity, i);
                previews[i] = preview;
                app.southstar21.extension.instagram.liquidglass.PhoneFrame phone =
                        new app.southstar21.extension.instagram.liquidglass.PhoneFrame(activity, preview, p.dark,
                                dp(266), dp(300));
                phone.setElevation(dp(10));
                frame.addView(phone, new FrameLayout.LayoutParams(phone.fullWidth(), dp(266), Gravity.CENTER));
                frame.setContentDescription(Tr.f("%s preview", Tr.t(LookPreview.NAMES[i])));
                frames[i] = frame;
                // With room for the shadow all round (see PhoneFrame#SHADOW_ROOM_DP).
                int room = dp(app.southstar21.extension.instagram.liquidglass.PhoneFrame.SHADOW_ROOM_DP);
                box.addView(frame, new FrameLayout.LayoutParams(dp(150) + 2 * room, dp(270) + 2 * room,
                        Gravity.TOP | Gravity.CENTER_HORIZONTAL));
            }
            placeFrames(false);
            return box;
        }

        private void placeFrames(boolean animate) {
            for (int i = 0; i < STAGES; i++) {
                int d = i - stage;
                FrameLayout f = frames[i];
                f.setTranslationZ(d == 0 ? dp(4) : 0);
                f.setClickable(Math.abs(d) == 1);
                float x = dir() * d * dp(STEP_DP), scale = frameScale(d), alpha = frameAlpha(d);
                if (animate) {
                    f.animate().translationX(x).scaleX(scale).scaleY(scale).alpha(alpha).setDuration(460)
                            .setInterpolator(Motion.SPRING).start();
                } else {
                    f.setTranslationX(x);
                    f.setScaleX(scale);
                    f.setScaleY(scale);
                    f.setAlpha(alpha);
                }
            }
        }

        /** The previews mid-drag, {@code position} being the screen (fractional) in the middle. */
        private void layoutFrames(float position) {
            for (int i = 0; i < STAGES; i++) {
                float d = i - position;
                FrameLayout f = frames[i];
                f.animate().cancel();
                f.setTranslationX(dir() * d * dp(STEP_DP));
                f.setScaleX(frameScale(d));
                f.setScaleY(frameScale(d));
                f.setAlpha(frameAlpha(d));
                f.setTranslationZ(Math.abs(d) < 0.5f ? dp(4) : 0);
            }
        }

        private void pick(int which) {
            if (which == stage) return;
            stage = which;
            placeFrames(true);
            showName(stage);
        }

        private void showName(int which) {
            stageName.setText(Tr.t(LookPreview.NAMES[which]));
            for (int i = 0; i < dots.getChildCount(); i++) {
                View dot = dots.getChildAt(i);
                boolean on = i == which;
                dot.setBackground(Fluid.pill(on ? p.accent : p.off));
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) dot.getLayoutParams();
                lp.width = dp(on ? 18 : 6);
                dot.setLayoutParams(lp);
            }
        }

        /** The screen's name, its dots, and the Day and Night switch. */
        View controls() {
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL);
            column.setPadding(dp(24), dp(6), dp(24), 0);
            stageName = Fluid.text(activity, LookPreview.NAMES[stage], 19, p.text, Fluid.BOLD);
            stageName.setGravity(Gravity.CENTER);
            column.addView(stageName, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            dots = new LinearLayout(activity);
            dots.setGravity(Gravity.CENTER);
            dots.setPadding(0, dp(8), 0, 0);
            for (int i = 0; i < STAGES; i++) {
                View dot = new View(activity);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(6), dp(6));
                lp.setMargins(dp(3), 0, dp(3), 0);
                dots.addView(dot, lp);
            }
            column.addView(dots);
            showName(stage);
            Choice[] self = new Choice[1];
            Choice daynight = new Choice("Previews", new String[]{"Day", "Night"}, night ? 1 : 0, 38, 13, i -> {
                night = i == 1;
                // The other pages' switches follow, so every preview shows the same time of day.
                for (Choice other : dayNight) if (other != self[0]) other.set(i, false);
                thumbKey++;
                redraw();
            });
            self[0] = daynight;
            dayNight.add(daynight);
            LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(dp(200), ViewGroup.LayoutParams.WRAP_CONTENT);
            segLp.topMargin = dp(14);
            column.addView(daynight, segLp);
            return column;
        }
    }

    /** The middle one full size, its neighbours a little smaller: never bigger than full size. */
    private static float frameScale(float d) {
        return 1f - 0.14f * Math.min(1f, Math.abs(d));
    }

    private static float frameAlpha(float d) {
        float a = Math.abs(d);
        return a <= 1f ? 1f - 0.45f * a : Math.max(0f, 0.55f * (2f - a));
    }

    private void tick(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    // endregion

    // region Styles

    /** The styles as round swatches, five to a line, with their names under them. */
    private void fillStyles() {
        styleGrid.removeAllViews();
        styleTiles.clear();
        LinearLayout line = null;
        int column = 0;
        for (int i = 0; i < LookSettings.STYLE_NAMES.length; i++) {
            if (i == LookSettings.STYLE_WALLPAPER && Build.VERSION.SDK_INT < 31) continue;
            if (column % 5 == 0) {
                line = new LinearLayout(activity);
                styleGrid.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            final int index = i;
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            Swatch swatch = new Swatch(index);
            tile.addView(swatch, new LinearLayout.LayoutParams(dp(56), dp(56)));
            TextView name = Fluid.text(activity, LookSettings.STYLE_NAMES[i], 12.5f, p.sub, Fluid.BOLD);
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            name.setPadding(dp(2), dp(6), dp(2), 0);
            // One line: with large text a long name gets smaller instead of breaking mid-word.
            name.setMaxLines(1);
            name.setAutoSizeTextTypeUniformWithConfiguration(9, 13, 1, TypedValue.COMPLEX_UNIT_SP);
            tile.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            tile.setTag(new Object[]{swatch, name, index});
            tile.setClickable(true);
            tile.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                pickStyle(index);
            });
            // On the tile, which gets the whole touch; the swatch alone would only see the down.
            Fluid.press(tile, 0.92f, 0.9f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(0, dp(6), 0, dp(4));
            line.addView(tile, lp);
            styleTiles.add(tile);
            column++;
        }
        // The last line keeps the same columns.
        while (column % 5 != 0) {
            line.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
            column++;
        }
        markStyles();
    }

    private void pickStyle(int index) {
        if (applying) return;
        put(LookSettings.STYLE, index);
        markStyles();
        if (LookSettings.STYLE.isCustom(index)) customSheet();
    }

    private void markStyles() {
        int style = v(LookSettings.STYLE);
        for (View tile : styleTiles) {
            Object[] tag = (Object[]) tile.getTag();
            int index = (int) tag[2];
            boolean on = index == style;
            ((Swatch) tag[0]).invalidate();
            ((TextView) tag[1]).setTextColor(on ? p.text : p.sub);
            tile.setContentDescription(Tr.f("%s style", Tr.t(LookSettings.STYLE_NAMES[index])));
            tile.setSelected(on);
        }
    }

    /** The color wheel for the Custom style, in a sheet. Changes go to the draft as the wheel moves. */
    private void customSheet() {
        LinearLayout sheet = BottomSheet.card(activity, p);
        sheet.addView(BottomSheet.title(activity, p, "Custom color"));
        ColorWheelView wheel = new ColorWheelView(activity);
        LinearLayout.LayoutParams wheelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        wheelLp.setMargins(dp(16), dp(10), dp(16), 0);
        sheet.addView(wheel, wheelLp);
        ColorWheelView.BrightnessBar brightness = new ColorWheelView.BrightnessBar(activity);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        barLp.setMargins(dp(16), dp(6), dp(16), 0);
        sheet.addView(brightness, barLp);
        wheel.attach(brightness);
        wheel.setColor(draft.get(CUSTOM) | 0xFF000000);
        wheel.setListener((color, fromUser) -> {
            if (!fromUser || applying) return;
            draft.put(CUSTOM, color | 0xFF000000);
            // The wheel reports every move; the previews redraw once a frame at most.
            redrawSoon();
        });
        wheel.setContentDescription(Tr.t("Custom color wheel"));
        Runnable[] dismiss = new Runnable[1];
        sheet.addView(BottomSheet.buttons(activity, Fluid.button(activity, p, "Done", true, () -> dismiss[0].run())));
        dismiss[0] = BottomSheet.present(activity, sheet, 0.3f, p.dark, false, null);
    }

    /** A style's round swatch: its color, ringed when chosen. Custom shows a rainbow until picked. */
    private final class Swatch extends View {
        private final int index;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** Custom's rainbow, made for the swatch's size. */
        private SweepGradient rainbow;

        Swatch(int index) {
            super(activity);
            this.index = index;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            super.onSizeChanged(w, h, oldW, oldH);
            if (!LookSettings.STYLE.isCustom(index)) return;
            rainbow = new SweepGradient(w / 2f, h / 2f, new int[]{SystemColors.PINK, SystemColors.YELLOW, SystemColors.GREEN, SystemColors.BLUE,
                    SystemColors.PURPLE, SystemColors.PINK}, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), cx = w / 2f, cy = h / 2f;
            boolean on = v(LookSettings.STYLE) == index;
            float r = Math.min(w, h) / 2f - dp(on ? 7 : 4);
            int color;
            if (index == LookSettings.STYLE_WALLPAPER) color = LookSettings.wallpaperAccent(activity);
            else if (LookSettings.STYLE.isCustom(index)) color = draft.get(CUSTOM);
            else color = LookSettings.STYLE_COLORS[index];
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            if (LookSettings.STYLE.isCustom(index) && !on && rainbow != null) {
                paint.setShader(rainbow);
            } else {
                paint.setColor(color | 0xFF000000);
            }
            canvas.drawCircle(cx, cy, r, paint);
            paint.setShader(null);
            // A light swatch needs an edge against the card.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density));
            paint.setColor(p.off);
            canvas.drawCircle(cx, cy, r, paint);
            if (on) {
                paint.setStrokeWidth(2.5f * density);
                paint.setColor(p.icon);
                canvas.drawCircle(cx, cy, Math.min(w, h) / 2f - 2.5f * density, paint);
            }
        }
    }

    // endregion

    /** A button, a chip, a card and a sheet top, drawn with the corners the draft picks. */
    private final class CornerSample extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint words = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();
        private final float[] radii = new float[8];
        private LookSettings.Values look;
        /**
         * The button and card fill as Instagram would draw them, and their text color, in the
         * studio's own mode: the sample sits on the studio's surfaces, not in a preview.
         */
        private Palette.Preview colors;

        CornerSample() {
            super(activity);
            words.setTypeface(Fluid.BOLD);
            words.setTextAlign(Paint.Align.CENTER);
        }

        void setLook(LookSettings.Values look) {
            this.look = look;
            colors = look == null ? null : Palette.preview(look, p.dark);
            invalidate();
        }

        private float r(float dp) {
            return dp(look == null ? dp : Shapes.previewRadius(look, dp));
        }

        /** A text button's corner: the corners', or the Buttons choice's, as the app works them out. */
        private float br(float dp, float height) {
            if (look == null) return dp(dp);
            switch (look.buttons) {
                case LookSettings.BUTTONS_ROUNDER:
                    return Math.max(r(dp), dp(Shapes.ROUNDER_DP));
                case LookSettings.BUTTONS_PILL:
                    return height / 2f;
                case LookSettings.BUTTONS_SQUARE:
                    return dp(Math.min(dp, Shapes.SQUARE_DP));
                default:
                    return r(dp);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (look == null || colors == null) return;
            int accent = colors.accent;
            float w = getWidth(), h = getHeight(), gap = dp(10);
            float tile = (w - 3 * gap) / 4f;
            paint.setStyle(Paint.Style.FILL);
            // Button.
            float top = dp(6), bottom = h - dp(6);
            float x = 0;
            float bh = dp(34);
            float cy = h / 2f;
            rect.set(x, cy - bh / 2f, x + tile, cy + bh / 2f);
            paint.setColor(accent);
            float rb = Math.min(br(10, bh), bh / 2f);
            canvas.drawRoundRect(rect, rb, rb, paint);
            words.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11,
                    getResources().getDisplayMetrics()));
            words.setColor(colors.onAccent);
            canvas.drawText("Button", rect.centerX(), rect.centerY() + dp(4), words);
            // Chip.
            x += tile + gap;
            float ch = dp(26);
            rect.set(x, cy - ch / 2f, x + tile, cy + ch / 2f);
            paint.setColor(p.idle);
            // Chips follow Corners; Buttons is for text buttons only.
            float rc = Math.min(r(8), ch / 2f);
            canvas.drawRoundRect(rect, rc, rc, paint);
            words.setColor(p.text);
            canvas.drawText("Chip", rect.centerX(), rect.centerY() + dp(4), words);
            // Card.
            x += tile + gap;
            rect.set(x, top, x + tile, bottom);
            paint.setColor(p.idle);
            float cr = Math.min(r(14), tile / 2f);
            canvas.drawRoundRect(rect, cr, cr, paint);
            paint.setColor(accent);
            rect.set(x + dp(8), top + dp(8), x + tile - dp(8), top + dp(26));
            canvas.drawRoundRect(rect, dp(4), dp(4), paint);
            paint.setColor(p.off);
            rect.set(x + dp(8), top + dp(34), x + tile - dp(20), top + dp(40));
            canvas.drawRoundRect(rect, dp(3), dp(3), paint);
            // Sheet top: rounded above, flat below.
            x += tile + gap;
            rect.set(x, top, x + tile, bottom);
            float sr = Math.min(r(22), tile / 2f);
            path.reset();
            radii[0] = radii[1] = radii[2] = radii[3] = sr;
            path.addRoundRect(rect, radii, Path.Direction.CW);
            paint.setColor(p.idle);
            canvas.drawPath(path, paint);
            paint.setColor(p.off);
            rect.set(x + tile / 2f - dp(10), top + dp(7), x + tile / 2f + dp(10), top + dp(10));
            canvas.drawRoundRect(rect, dp(2), dp(2), paint);
        }
    }

    // region Focus

    /**
     * Scrolls to {@code s} and lights it up for a moment, so the eye finds it. The tint strength
     * is hidden without a tinted background: then it points out the Backgrounds card that shows it.
     */
    private void reveal(Setting s) {
        // Before Android 11 the page only says what Look needs: there are no controls to point out.
        if (closing || applying || list == null || !LookEngine.supported()) return;
        ensureSections();
        // On a part's page: that page opens first, then the setting is pointed out once it's in.
        int section = sectionOf(s);
        if (section >= 0 && !onSmallPage()) {
            openSection(section);
            root.postDelayed(() -> revealHere(s), Motion.SLOW + 120);
            return;
        }
        revealHere(s);
    }

    private void revealHere(Setting s) {
        if (closing || applying || list == null) return;
        boolean on = b(LookPatch.SETTINGS.enabled);
        View target = s == LookSettings.HEADER_CUSTOM && !(on && headerTextCounts()) ? rows.get(LookSettings.HEADER)
                : s == LookSettings.TINT && !tinted() ? backgrounds
                : glowOnly(s) && !glowOn() ? glowCard
                : rows.get(s);
        if (target == null || !target.isShown()) return;
        int y = topInList(target);
        if (y < 0) return;
        scrollToShow(y, target.getHeight(), dp(16));
        GradientDrawable lit = new GradientDrawable();
        lit.setColor((p.accent & 0x00FFFFFF) | 0x1F000000);
        boolean wide = target == backgrounds || target == glowCard || target == styleGrid
                || target == rows.get(LookPatch.SETTINGS.enabled);
        lit.setCornerRadius(dp(wide ? 24 : 18));
        lit.setStroke(dp(2), p.accent);
        target.setForeground(lit);
        // It fades out, then the row is as it was.
        root.postDelayed(() -> {
            ValueAnimator fade = ValueAnimator.ofInt(255, 0);
            fade.setDuration(Motion.SLOW);
            fade.addUpdateListener(a -> lit.setAlpha((int) a.getAnimatedValue()));
            fade.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (target.getForeground() == lit) target.setForeground(null);
                }
            });
            fade.start();
        }, 1400);
    }

    /** Where {@code v} is in the list, or -1 if it isn't in it. */
    private int topInList(View v) {
        int y = 0;
        while (v != null && v != list) {
            y += v.getTop();
            v = v.getParent() instanceof View ? (View) v.getParent() : null;
        }
        return v == list ? y : -1;
    }

    /**
     * Scrolls as little as it takes to show {@code height} px from {@code top} of the list (and
     * {@code gap} round it) between the glass band at the top and the Apply bar at the bottom.
     */
    private void scrollToShow(int top, int height, int gap) {
        int y = scroll.getScrollY();
        // The list starts under the round buttons; the band's glass reaches a little lower.
        int under = Math.max(0, band.getLayoutParams().height - scroll.getPaddingTop());
        // The bottom padding keeps the list clear of the bar.
        int seen = scroll.getHeight() - scroll.getPaddingTop() - scroll.getPaddingBottom();
        int to = y;
        if (top - gap < y + under) {
            to = top - gap - under;
        } else if (top + height + gap > y + seen) {
            // Its bottom into view, but never its top out of it.
            to = Math.min(top - gap - under, top + height + gap - seen);
        }
        if (to != y) scroll.smoothScrollTo(0, Math.max(0, to));
    }

    // endregion

    // region Reset, turn off and apply

    /**
     * Every value back to its default, but not the patch's own switch. Like any other change, a
     * reset that changes something turns Look on.
     */
    private void resetAll() {
        if (applying) return;
        ensureSections();
        Map<String, Integer> before = new HashMap<>(draft);
        for (Setting s : settings) {
            if (s != LookPatch.SETTINGS.enabled) draft.put(s.key, defaultOf(s));
        }
        // Only what does something after the reset counts, as in changed() and Apply: the tint
        // strength with no tinted background, say, doesn't.
        boolean any = false;
        for (Setting s : settings) {
            if (s == LookPatch.SETTINGS.enabled || !counts(s)) continue;
            if (!before.get(s.key).equals(draft.get(s.key))) any = true;
        }
        if (!headerDraft.isEmpty()) any = true;
        headerDraft = "";
        pendingStock = false;
        // A reset leaves Liquid Glass as it is: drop a look's glass that was waiting for Apply.
        if (GlassPresets.available()) draft.put(GLASS, stored.get(GLASS));
        if (any) turnOnInDraft();
        refreshControls();
        redraw();
    }

    /** The controls from the draft, after it changed without them (a reset). */
    private void refreshControls() {
        ensureSections();
        darkChoice.set(v(LookSettings.DARK), true);
        lightChoice.set(v(LookSettings.LIGHT), true);
        cornerChoice.set(v(LookSettings.CORNERS), true);
        glowChoice.set(v(LookSettings.GLOW), true);
        buttonChoice.set(v(LookSettings.BUTTONS), true);
        avatarChoice.set(v(LookSettings.AVATARS), true);
        if (densityChoice != null) densityChoice.set(v(LookSettings.DENSITY), true);
        headerChoice.set(v(LookSettings.HEADER), true);
        settingText = true;
        headerField.setText(headerDraft);
        settingText = false;
        textSizeSlider.setValue(v(LookSettings.TEXT_SIZE));
        markFonts();
        tintSlider.setValue(v(LookSettings.TINT));
        postCornerSlider.setValue(v(LookSettings.POST_CORNERS));
        strengthSlider.setValue(v(LookSettings.GLOW_STRENGTH));
        spreadSlider.setValue(v(LookSettings.GLOW_SPREAD));
        for (Map.Entry<BooleanSetting, SpringSwitch> e : switches.entrySet()) {
            e.getValue().setChecked(b(e.getKey()), true);
        }
        markStyles();
    }

    /** Says what Apply does, then stores the draft, builds the table and restarts (or waits for the next start). */
    @Override
    protected void applySheet() {
        if (applying || changes() == 0) return;
        boolean off = !b(LookPatch.SETTINGS.enabled);
        LinearLayout sheet = BottomSheet.card(activity, p);
        sheet.addView(BottomSheet.title(activity, p, off ? "Turn off Look?" : "Apply your look?"));
        String glass = "";
        if (!off && glassChanged()) {
            glass = draft.get(GLASS) == GlassPresets.ON ? "The look turns Liquid Glass on too."
                    : "Liquid Glass goes off with it.";
        }
        sheet.addView(BottomSheet.note(activity, p, off
                ? "Instagram goes back to its own colors after it restarts."
                : Tr.t("Instagram restarts to paint the new look.") + (glass.isEmpty() ? "" : " " + Tr.t(glass))));
        Runnable[] dismiss = new Runnable[1];
        sheet.addView(BottomSheet.buttons(activity,
                BottomSheet.plain(activity, p, "Restart later", () -> {
                    dismiss[0].run();
                    applyNow(false);
                }),
                Fluid.button(activity, p, "Restart now", true, () -> {
                    dismiss[0].run();
                    applyNow(true);
                })));
        dismiss[0] = BottomSheet.present(activity, sheet, 0.3f, p.dark, false, null);
    }

    /**
     * Stores the draft, then builds the table for it off the main thread (Instagram reads it at
     * its next start), then restarts or closes. From here on the page takes no more input: it
     * only closes or restarts after this.
     */
    private void applyNow(boolean restart) {
        if (applying) return;
        applying = true;
        shield();
        boolean on = b(LookPatch.SETTINGS.enabled);
        // Against what is stored now, not what was stored when the studio opened.
        for (Setting s : settings) {
            // Turning Look off keeps the stored look for when it is turned on again.
            if (!on && s != LookPatch.SETTINGS.enabled) continue;
            // Only what does something: the tint strength with a tinted background (see
            // LookSettings.read), rings, bubbles and badges with a style that has a color.
            if (!counts(s)) continue;
            int value = draft.get(s.key);
            if (read(s) != value) write(s, value);
        }
        int custom = draft.get(CUSTOM);
        if (on && LookSettings.STYLE.getCustomColor() != custom) LookSettings.STYLE.setCustomColor(custom);
        if (on) {
            if (headerTextCounts() && !headerDraft.equals(LookSettings.HEADER_CUSTOM.get())) {
                LookSettings.HEADER_CUSTOM.set(headerDraft);
            }
            if (glassChanged()) GlassPresets.apply(draft.get(GLASS) == GlassPresets.ON);
        } else {
            // Look off (Instagram's look or Turn off): the glass a look switched on goes too.
            GlassPresets.release();
        }
        if (!on && pendingStock) {
            // Instagram's look: what was stored goes back to the defaults, and Look stays off.
            for (Setting s : settings) {
                if (s != LookPatch.SETTINGS.enabled && read(s) != defaultOf(s)) write(s, defaultOf(s));
            }
            LookSettings.HEADER_CUSTOM.set("");
        }
        for (Setting s : settings) stored.put(s.key, read(s));
        stored.put(CUSTOM, LookSettings.STYLE.getCustomColor());
        headerStored = LookSettings.HEADER_CUSTOM.get();
        if (GlassPresets.available()) stored.put(GLASS, GlassPresets.state());
        updateStatus();
        Context app = activity.getApplicationContext();
        if (!on || !LookEngine.supported()) {
            finishApply(restart, app);
            return;
        }
        int font = LookSettings.FONT.get();
        Background.runLong(() -> {
            // A look's font may not be on the phone yet: get it now, so the restart shows it.
            boolean fontReady = true;
            if (font > LookSettings.FONT_PHONE && font < LookSettings.FONT_FILE) {
                try {
                    fontReady = FontFetch.fetchAll(app, font);
                } catch (Throwable t) {
                    fontReady = false;
                    Log.e(TAG, "Fetching the font failed", t);
                }
            }
            try {
                LookEngine.prepare(app);
            } catch (Throwable t) {
                Log.e(TAG, "Building the look failed", t);
            }
            boolean fontLater = !fontReady;
            // Without Google's font provider no start will get it either.
            boolean fontNever = fontLater && !FontFetch.providerUsable(app);
            activity.runOnUiThread(() -> {
                if (fontNever) {
                    Toast.makeText(app, Tr.f("%s can't download on this phone: it needs Google Play services. "
                            + "Instagram keeps its own font.", LookSettings.FONT_NAMES[font]), Toast.LENGTH_LONG).show();
                } else if (fontLater) {
                    Toast.makeText(app, Tr.f("%s couldn't download yet. It shows from the next start.",
                            LookSettings.FONT_NAMES[font]), Toast.LENGTH_LONG).show();
                }
                finishApply(restart, app);
            });
        });
    }

    /** After the values are stored and the table built: the restart, or closing until the next start. */
    private void finishApply(boolean restart, Context app) {
        Background.assertMain("LookStudio.finishApply");
        if (!activity.isDestroyed()) {
            if (restart) RestartSplash.restart(activity, Restart.SPLASH);
            else close();
        } else if (restart) {
            // The activity went (recreated) meanwhile; the restart was asked for, so do it from the app.
            Restart.restartApp(app);
        }
    }

    /** A clear layer over the whole page that eats every touch, so nothing changes the draft while applying. */
    private void shield() {
        View shield = new View(activity);
        shield.setClickable(true);
        shield.setSoundEffectsEnabled(false);
        shield.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        // Above the glass bars, which sit higher and would get touches first; no shadow.
        shield.setOutlineProvider(null);
        shield.setElevation(dp(40));
        root.addView(shield, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        root.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
    }

    // endregion
}
