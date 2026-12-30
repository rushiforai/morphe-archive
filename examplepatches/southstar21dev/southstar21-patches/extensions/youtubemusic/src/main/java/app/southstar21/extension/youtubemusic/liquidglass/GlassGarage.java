package app.southstar21.extension.youtubemusic.liquidglass;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.view.View;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.Supplier;

import app.southstar21.extension.shared.bar.BarApp;
import app.southstar21.extension.shared.bar.BarKit;
import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarTab;
import app.southstar21.extension.shared.bar.BooleanSetting;
import app.southstar21.extension.shared.bar.ChoiceSetting;
import app.southstar21.extension.shared.bar.CommunityLooks;
import app.southstar21.extension.shared.bar.GarageItem;
import app.southstar21.extension.shared.bar.GarageSource;
import app.southstar21.extension.shared.bar.GarageStage;
import app.southstar21.extension.shared.bar.IntSetting;
import app.southstar21.extension.shared.bar.LookCode;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * YouTube Music's Glass garage: the shared kit's screens ({@link GarageSource}) over this app's own
 * glass, its values ({@link GlassLook}), ready-made looks and codes, and {@link LookStage} on the
 * stage. The settings here only describe the values to the kit: it never reads or stores one by
 * itself.
 */
public final class GlassGarage extends GarageSource {
    private final Activity activity;
    private List<GarageItem.Category> categories;

    private GlassGarage(Activity activity) {
        this.activity = activity;
    }

    /**
     * Its looks for Community. The stages have two pictures of their own behind the glass, and the app is always
     * dark.
     */
    public static CommunityLooks looksToShare() {
        return new CommunityLooks() {
            @Override
            protected GarageSource garage(Activity activity) {
                init(Settings.context());
                return new GlassGarage(activity);
            }

            @Override
            public String roundness() {
                return GlassLook.ROUNDNESS;
            }

            @Override
            protected float besideDp() {
                return LookStage.dockDp();
            }

            @Override
            public String[] backdrops() {
                return new String[]{"Dark", "Light"};
            }

            @Override
            protected void backdrop(GarageStage stage, GarageSource garage, int index, boolean dark) {
                stage.setDark(index == 0);
            }
        };
    }

    /** The garage of {@code activity}. */
    static GlassGarage of(Activity activity) {
        init(activity);
        return new GlassGarage(activity);
    }

    /**
     * The card at the top of the Liquid Glass page: the bar and mini player as they look now,
     * which the garage grows out of. {@code refresh} runs once the garage has closed.
     */
    public static View card(Activity activity, Runnable refresh) {
        View card = BarMenu.garageCard(activity, of(activity), refresh);
        // It sits in the page's own card.
        card.setBackground(null);
        return card;
    }

    /** The kit is only used for the garage here: the app's bar and mini player draw themselves. */
    static void init(Context context) {
        BarKit.init(context, app());
    }

    private static BarApp app() {
        return new App();
    }

    private static final class App extends BarApp {
        @Override
        public String name() {
            return "YouTube Music";
        }

        @Override
        public char codeLetter() {
            return 'M';
        }

        /** The kit's own previews aren't used: {@link LookStage} is the preview. */
        @Override
        public List<BarTab> previewTabs(Activity activity) {
            return Collections.emptyList();
        }

        @Override
        public boolean dark(Context context) {
            return true;
        }

        /** As the settings menu, which is dark whatever the phone is set to. */
        @Override
        public boolean garageDark(Context context) {
            return true;
        }
    }

    /** Held here: the preferences only keep listeners weakly. */
    private SharedPreferences.OnSharedPreferenceChangeListener listener;

    /** The kit would read its own settings, and some of theirs are stored here as another type. */
    @Override
    public void watch(Runnable changed) {
        unwatch(changed);
        SharedPreferences prefs = Settings.preferences();
        if (prefs == null) return;
        listener = (stored, key) -> changed.run();
        prefs.registerOnSharedPreferenceChangeListener(listener);
    }

    @Override
    public void unwatch(Runnable changed) {
        SharedPreferences prefs = Settings.preferences();
        if (listener != null && prefs != null) prefs.unregisterOnSharedPreferenceChangeListener(listener);
        listener = null;
    }

    @Override
    public String title() {
        return "Glass garage";
    }

    @Override
    public String home() {
        return "Liquid Glass";
    }

    @Override
    public List<GarageItem.Category> categories() {
        if (categories == null) categories = build();
        return categories;
    }

    private static List<GarageItem.Category> build() {
        ChoiceSetting glass = choice(GlassLook.LIGHTWEIGHT, "Glass style", 1, "Full Liquid Glass", "Lightweight");
        ChoiceSetting drop = choice(GlassLook.DROP, "Selection style", GlassLook.defaultOf(GlassLook.DROP),
                "Capsule", "Liquid drop");
        IntPredicate light = v -> v != 0;
        BooleanSetting blur = toggle(GlassLook.BOTTOM_BLUR, "Blur along the bottom");
        GarageItem[] full = {
                new GarageItem(slider(GlassLook.REFRACTION, "Refraction", "%")).act(GarageItem.LEFT_END).sdk(33),
                new GarageItem(slider(GlassLook.VIBRANCY, "Color boost", "%")).sdk(33),
                new GarageItem(slider(GlassLook.EDGE_CLARITY, "Clear edges", "%")).act(GarageItem.LEFT_END).sdk(33),
                new GarageItem(blur),
                new GarageItem(toggle(GlassLook.EDGE_ONLY, "Edge only")).when(g -> g.value(blur) != 0),
        };
        for (GarageItem item : full) fullGlassOnly(item, glass, light);

        return Arrays.asList(
                new GarageItem.Category("Looks", "grid"),
                new GarageItem.Category("Glass", "glass",
                        new GarageItem(glass),
                        new GarageItem(slider(GlassLook.BLUR, "Blur", "dp")).sdk(31),
                        new GarageItem(slider(GlassLook.OPACITY, "Tint strength", "%")),
                        full[0], full[1], full[2], full[3], full[4]),
                new GarageItem.Category("Shape", "corner",
                        new GarageItem(slider(GlassLook.HEIGHT, "Height", "dp")),
                        new GarageItem(slider(GlassLook.SIDE_MARGIN, "Space at the sides", "dp")),
                        new GarageItem(slider(GlassLook.BOTTOM_GAP, "Space below", "dp")),
                        new GarageItem(slider(GlassLook.ROUNDNESS, "Roundness", "%")),
                        new GarageItem(slider(GlassLook.TAB_INSET, "Space at the ends", "dp"))),
                new GarageItem.Category("Selected", "pill",
                        new GarageItem(drop).act(GarageItem.PRESS),
                        new GarageItem(slider(GlassLook.SELECTION_SHADE, "Shade", "%")),
                        new GarageItem(slider(GlassLook.SELECTION_WIDTH, "Extra width", "dp")),
                        new GarageItem(slider(GlassLook.SELECTION_INSET, "Space above and below", "dp")),
                        new GarageItem(slider(GlassLook.DROP_SIZE, "Size while pressed", "%")).act(GarageItem.PRESS)
                                .when(g -> g.value(drop) != 0),
                        fullGlassOnly(new GarageItem(slider(GlassLook.EDGE_COLORS, "Edge colors", "%"))
                                .act(GarageItem.PRESS).sdk(33).when(g -> g.value(drop) != 0), glass, light),
                        new GarageItem(toggle(GlassLook.HAPTICS, "Vibrate on a new tab")).act(GarageItem.HOP)),
                new GarageItem.Category("Mini player", "note",
                        new GarageItem(slider(GlassLook.SONG_HEIGHT, "Song bar height", "dp"))
                                .when(g -> Dock.widthDp() > 0),
                        new GarageItem(slider(GlassLook.SONG_OPACITY, "Song bar tint", "%")),
                        new GarageItem(choice(GlassLook.RING, "Progress ring", GlassLook.RING_RED, "Red", "White", "Off"))
                                .when(g -> Dock.widthDp() > 0)),
                new GarageItem.Category("Light", "light",
                        new GarageItem(slider(GlassLook.SHADOW, "Shadow", "%"))));
    }

    private static GarageItem fullGlassOnly(GarageItem item, ChoiceSetting glass, IntPredicate light) {
        return item.hiddenBy(glass, light, "Lightweight glass doesn't draw this.", "Use full glass", 0);
    }

    private static IntSetting slider(String key, String title, String unit) {
        GlassLook.Range range = GlassLook.RANGES.get(key);
        return new IntSetting(key, title, null, false, range.min, range.max, unit, () -> GlassLook.defaultOf(key));
    }

    private static BooleanSetting toggle(String key, String title) {
        return new BooleanSetting(key, title, null, false, () -> GlassLook.defaultOf(key) != 0);
    }

    private static ChoiceSetting choice(String key, String title, int defaultIndex, String... labels) {
        return new ChoiceSetting(key, title, null, false, labels, null, defaultIndex);
    }

    /** Switches of their own, no part of a look: they stay as they are when another is chosen. */
    private static final String[] KEPT = {GlassLook.HAPTICS, GlassLook.BOTTOM_BLUR, GlassLook.EDGE_ONLY};

    /**
     * A look leaves alone which glass draws it, whether it ticks and the blur along the bottom:
     * those are as they are kept, here and in the ready-made looks.
     */
    @Override
    public Map<String, Integer> defaults() {
        Map<String, Integer> look = GlassLook.defaults();
        look.put(GlassLook.LIGHTWEIGHT, Settings.lightweightGlass() ? 1 : 0);
        Map<String, Integer> stored = GlassLook.stored();
        for (String key : KEPT) look.put(key, stored.get(key));
        return look;
    }

    @Override
    public Map<String, Integer> stored() {
        Map<String, Integer> look = GlassLook.stored();
        look.put(GlassLook.LIGHTWEIGHT, Settings.lightweightGlass() ? 1 : 0);
        return look;
    }

    @Override
    public void store(Map<String, Integer> values) {
        keep(values);
        LiquidGlassNavBarPatch.onLookChanged(YouTubeMusicHooks.mainOr(activity));
    }

    static void keep(Map<String, Integer> values) {
        Integer light = values.get(GlassLook.LIGHTWEIGHT);
        if (light != null) Settings.setLightweightGlass(light != 0);
        GlassLook.store(values);
    }

    /** Dark pages only, so each differs in how much glass shows, its shape and its light. */
    @Override
    public Map<String, Map<String, Integer>> looks() {
        Map<String, Map<String, Integer>> looks = new LinkedHashMap<>();
        // With the patch option set to the capsule, an untouched bar is "iOS".
        looks.put("southstar21", of(GlassLook.DROP, 1));
        looks.put("iOS", of(GlassLook.DROP, 0));
        looks.put("Clear", of(GlassLook.OPACITY, 16, GlassLook.SONG_OPACITY, 16, GlassLook.BLUR, 1,
                GlassLook.REFRACTION, 90, GlassLook.EDGE_CLARITY, 85, GlassLook.SHADOW, 25,
                GlassLook.SELECTION_SHADE, 60, GlassLook.RING, GlassLook.RING_WHITE));
        looks.put("Frosted", of(GlassLook.BLUR, 28, GlassLook.OPACITY, 68, GlassLook.SONG_OPACITY, 68,
                GlassLook.REFRACTION, 30, GlassLook.VIBRANCY, 170, GlassLook.ROUNDNESS, 70));
        looks.put("Midnight", of(GlassLook.OPACITY, 94, GlassLook.SONG_OPACITY, 94, GlassLook.BLUR, 12,
                GlassLook.REFRACTION, 20, GlassLook.EDGE_COLORS, 0, GlassLook.SHADOW, 90,
                GlassLook.SELECTION_SHADE, 200, GlassLook.RING, GlassLook.RING_WHITE));
        looks.put("Square", of(GlassLook.ROUNDNESS, 30, GlassLook.SIDE_MARGIN, 0, GlassLook.BOTTOM_GAP, 4,
                GlassLook.HEIGHT, 68, GlassLook.SONG_HEIGHT, 56, GlassLook.OPACITY, 78,
                GlassLook.SONG_OPACITY, 78, GlassLook.DROP, 0, GlassLook.SELECTION_SHADE, 160));
        return looks;
    }

    private static Map<String, Integer> of(Object... keysAndValues) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put((String) keysAndValues[i], (Integer) keysAndValues[i + 1]);
        }
        return map;
    }

    /**
     * SS21-MG1-... A code holds the look, not which glass draws it nor what {@link #KEPT} lists. Never
     * change, reorder or remove a field: shared codes depend on them.
     */
    @Override
    public LookCode codes() {
        return LookCode.own("Glass garage > Looks > Load a code",
                new LookCode.Field(GlassLook.DROP, 0, 1, 1),
                new LookCode.Field(GlassLook.BLUR, 0, 40, 4),
                new LookCode.Field(GlassLook.REFRACTION, 0, 100, 60),
                new LookCode.Field(GlassLook.OPACITY, 0, 100, 55),
                new LookCode.Field(GlassLook.VIBRANCY, 50, 200, 125),
                new LookCode.Field(GlassLook.EDGE_CLARITY, 0, 100, 55),
                new LookCode.Field(GlassLook.EDGE_COLORS, 0, 100, 50),
                new LookCode.Field(GlassLook.SHADOW, 0, 100, 50),
                new LookCode.Field(GlassLook.HEIGHT, 56, 80, 64),
                new LookCode.Field(GlassLook.SIDE_MARGIN, 0, 24, 8),
                new LookCode.Field(GlassLook.BOTTOM_GAP, 4, 24, 8),
                new LookCode.Field(GlassLook.ROUNDNESS, 10, 100, 100),
                new LookCode.Field(GlassLook.TAB_INSET, 9, 24, 9),
                new LookCode.Field(GlassLook.SELECTION_SHADE, 0, 300, 100),
                new LookCode.Field(GlassLook.SELECTION_WIDTH, 0, 18, 10),
                new LookCode.Field(GlassLook.SELECTION_INSET, 0, 10, 4),
                new LookCode.Field(GlassLook.DROP_SIZE, 100, 150, 130),
                new LookCode.Field(GlassLook.SONG_OPACITY, 0, 100, 55),
                new LookCode.Field(GlassLook.SONG_HEIGHT, 48, 64, 48),
                // Room for more ring colors.
                new LookCode.Field(GlassLook.RING, 0, 7, 0));
    }

    @Override
    public String welcome() {
        return "This is the Glass garage, where you make the navigation bar your own. Here's what you can do:";
    }

    private static Bitmap plain;

    /**
     * The stage draws its own picture: this one is only what the kit waits for before it makes a
     * card's or a look's stage, and shows until that is there.
     */
    @Override
    public void picture(Consumer<Bitmap> then) {
        then.accept(pictureNow());
    }

    @Override
    public Bitmap pictureNow() {
        if (plain == null) {
            Bitmap one = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888);
            one.eraseColor(0xFF1B1F4B);
            plain = one;
        }
        return plain;
    }

    /** Two rows, and the garage's buttons above them, even at the largest sizes. */
    @Override
    public int stageDp() {
        return 248;
    }

    @Override
    public int cardStageDp() {
        Map<String, Integer> look = stored();
        return LookStage.heightDp(look.get(GlassLook.HEIGHT), look.get(GlassLook.BOTTOM_GAP),
                look.get(GlassLook.SONG_HEIGHT));
    }

    /** The app is always dark: the button only changes what's behind the glass. */
    @Override
    public String themeButton(boolean dark) {
        return dark ? "Dark picture behind the bar. Switches to a bright one."
                : "Bright picture behind the bar. Switches to a dark one.";
    }

    @Override
    public GarageStage stage(Activity activity, Supplier<Map<String, Integer>> values, Bitmap picture) {
        return new StageForGarage(activity, values);
    }

    @Override
    public GarageStage still(Activity activity, Map<String, Integer> values, Bitmap picture, int heightPx) {
        return new StageForGarage(activity, () -> values);
    }
}
