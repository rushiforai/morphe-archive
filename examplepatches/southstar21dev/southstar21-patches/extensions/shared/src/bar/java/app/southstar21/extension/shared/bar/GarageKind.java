package app.southstar21.extension.shared.bar;

import android.app.Activity;
import android.graphics.Bitmap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The kit's own garages, one for each of the bar's styles: its settings, its ready-made looks and how to draw a look. */
final class GarageKind extends GarageSource {
    /** In the order of {@link BarMenu#STYLES}. */
    static final GarageKind SOLID = new GarageKind(BarMenu.SOLID), GLASS = new GarageKind(BarMenu.GLASS),
            EXPRESSIVE = new GarageKind(BarMenu.EXPRESSIVE);

    final int style;
    private final Map<String, Map<String, Integer>> looks;

    private GarageKind(int style) {
        this.style = style;
        looks = style == BarMenu.EXPRESSIVE ? expressiveLooks() : style == BarMenu.GLASS ? BarStyle.PRESETS
                : Collections.emptyMap();
    }

    static GarageKind of(int style) {
        return style == BarMenu.EXPRESSIVE ? EXPRESSIVE : style == BarMenu.GLASS ? GLASS : SOLID;
    }

    @Override
    public String title() {
        return expressive() ? "Expressive garage" : style == BarMenu.GLASS ? "Glass garage" : "Solid bar";
    }

    @Override
    public List<GarageItem.Category> categories() {
        return expressive() ? GarageItem.expressive() : style == BarMenu.GLASS ? GarageItem.glass() : GarageItem.solid();
    }

    @Override
    public Map<String, Map<String, Integer>> looks() {
        return looks;
    }

    /** The ready-made ones are looks of the bar: what the screen's edge does stays the user's. */
    @Override
    Map<String, Integer> look(String name) {
        Map<String, Integer> look = super.look(name);
        for (Setting setting : BarSettings.edge()) look.remove(setting.key);
        return look;
    }

    @Override
    boolean asItComes(Map<String, Integer> values) {
        Map<String, Integer> bar = new java.util.HashMap<>(values);
        for (Setting setting : BarSettings.edge()) bar.put(setting.key, defaults().get(setting.key));
        return super.asItComes(bar);
    }

    /** The solid bar's few settings are the glass one's too: its looks would only be half a look. */
    @Override
    public LookCode codes() {
        return expressive() ? LookCode.expressive() : style == BarMenu.GLASS ? LookCode.glass() : null;
    }

    static List<Setting> expressiveSettings() {
        List<Setting> all = new ArrayList<>(Arrays.asList(BarSettings.EXPRESSIVE_BAR,
                BarSettings.EXPRESSIVE_COLORS, BarSettings.EXPRESSIVE_NAMES));
        Collections.addAll(all, ExpressiveLook.settings());
        all.addAll(BarSettings.edge());
        return all;
    }

    @Override
    List<Setting> settings() {
        return expressive() ? expressiveSettings() : style == BarMenu.GLASS ? BarStyle.lookSettings() : BarSettings.solidLook();
    }

    @Override
    public ChoiceSetting colors() {
        return expressive() ? BarSettings.EXPRESSIVE_COLORS : BarStyle.TINT;
    }

    @Override
    boolean expressive() {
        return style == BarMenu.EXPRESSIVE;
    }

    @Override
    public Map<String, Integer> stored() {
        return BarStyle.stored(settings(), colors());
    }

    @Override
    public void store(Map<String, Integer> values) {
        BarStyle.store(values, settings(), colors());
    }

    /**
     * {@code values} as a style: always this garage's kind of bar, whatever the bar is set to now,
     * and without a buzz as a stage changes tabs.
     */
    BarStyle style(Map<String, Integer> values) {
        Map<String, Integer> map = known(values);
        map.put(BarSettings.SOLID.key, style == BarMenu.GLASS ? 0 : 1);
        map.put(BarSettings.EXPRESSIVE.key, expressive() ? 1 : 0);
        map.put(BarSettings.HAPTICS.key, 0);
        return BarStyle.withOverrides(map);
    }

    @Override
    public GarageStage stage(Activity activity, Supplier<Map<String, Integer>> values, Bitmap picture) {
        return BarPreview.stage(activity, new Draft(this, values), picture);
    }

    /** A style made from values that change under it: made again once it's told so. */
    static final class Draft implements BarStyle.Source {
        private final GarageKind kind;
        private final Supplier<Map<String, Integer>> values;
        private BarStyle style;

        Draft(GarageKind kind, Supplier<Map<String, Integer>> values) {
            this.kind = kind;
            this.values = values;
        }

        void changed() {
            style = null;
        }

        @Override
        public BarStyle get() {
            if (style == null) style = kind.style(values.get());
            return style;
        }
    }

    @Override
    public GarageStage still(Activity activity, Map<String, Integer> values, Bitmap picture, int heightPx) {
        return BarPreview.pictured(activity, style(values), picture).centeredIn(heightPx);
    }

    /** What the bar stands on: the silk, and for the glass one with something to blur and bend. */
    @Override
    public void picture(Consumer<Bitmap> then) {
        if (expressive()) new StylePicture().get(then);
        else StylePicture.detailed(then);
    }

    @Override
    public Bitmap pictureNow() {
        return expressive() ? StylePicture.last() : super.pictureNow();
    }

    /** Why the bar shows none of this garage now, or null when it does. */
    @Override
    public String note() {
        if (expressive()) {
            return BarSettings.expressiveChosen() ? null : "Your bar isn't Material 3 Expressive now: "
                    + "what you apply here shows once you pick it under Style.";
        }
        if (style == BarMenu.SOLID) {
            return BarMenu.style() == BarMenu.SOLID ? null
                    : "Your bar isn't Solid now: what you apply here shows once you pick it under Style.";
        }
        if (BarSettings.SOLID.get()) {
            return "Your bar isn't Liquid Glass now: what you apply here shows once you pick it under Style.";
        }
        if (BarSettings.solidNow()) {
            return "Your bar is Solid while another app's setting clashes with the glass (see Compatibility): "
                    + "what you apply here shows once that's off.";
        }
        return null;
    }

    @Override
    public String welcome() {
        return expressive() ? "This is the Expressive garage, where you make the navigation bar "
                + "your own. Here's what you can do:" : super.welcome();
    }

    private static Map<String, Map<String, Integer>> expressiveLooks() {
        Map<String, Map<String, Integer>> all = new LinkedHashMap<>();
        all.put("Material", new HashMap<>());
        all.put("Bloom", of("bar_colors", 4, "fill", ExpressiveLook.TINTED, "shape", 2, "bounce", 75));
        all.put("Blocks", of("bar", 1, "bar_colors", 2, "fill", ExpressiveLook.TINTED, "corners", 45));
        all.put("Pop", of("bar", 2, "bar_colors", 5, "fill", ExpressiveLook.VIVID, "bounce", 85));
        all.put("Aurora", of("bar", 4, "bar_colors", 3));
        all.put("Calm", of("bar", 3, "bar_colors", 9, "bounce", 10, "speed", 90));
        return all;
    }

    private static Map<String, Integer> of(Object... keysAndValues) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put("expressive_" + keysAndValues[i], (Integer) keysAndValues[i + 1]);
        }
        return map;
    }
}
