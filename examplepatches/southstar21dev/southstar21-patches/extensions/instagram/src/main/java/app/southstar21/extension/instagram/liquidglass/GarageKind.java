package app.southstar21.extension.instagram.liquidglass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.Tr;

/** What one of the two garages is about: its settings, its ready-made looks and how to draw a look. */
final class GarageKind {
    static final GarageKind GLASS = new GarageKind(false), EXPRESSIVE = new GarageKind(true);

    final boolean expressive;
    final String title;
    final BuildCode codes;
    /** Looks to start from, by name: what each changes about the defaults. */
    final Map<String, Map<String, Integer>> looks;

    private GarageKind(boolean expressive) {
        this.expressive = expressive;
        title = expressive ? "Expressive garage" : "Glass garage";
        codes = expressive ? BuildCode.EXPRESSIVE : BuildCode.GLASS;
        looks = expressive ? expressiveLooks() : NavbarStyle.PRESETS;
    }

    /** The garage for the bar as it is now. */
    static GarageKind now() {
        return LiquidGlassNavBarPatch.expressiveChosen() ? EXPRESSIVE : GLASS;
    }

    static List<Setting> expressiveSettings() {
        List<Setting> all = new ArrayList<>(Arrays.asList(LiquidGlassNavBarPatch.EXPRESSIVE_BAR,
                LiquidGlassNavBarPatch.EXPRESSIVE_COLORS, LiquidGlassNavBarPatch.EXPRESSIVE_NAMES));
        Collections.addAll(all, ExpressiveLook.settings());
        return all;
    }

    List<Setting> settings() {
        return expressive ? expressiveSettings() : NavbarStyle.lookSettings();
    }

    /** The setting with the colors, and with a color of one's own. */
    ChoiceSetting colors() {
        return expressive ? LiquidGlassNavBarPatch.EXPRESSIVE_COLORS : NavbarStyle.TINT;
    }

    Map<String, Integer> stored() {
        return NavbarStyle.stored(settings(), colors());
    }

    Map<String, Integer> defaults() {
        return NavbarStyle.defaults(settings());
    }

    void store(Map<String, Integer> values) {
        NavbarStyle.store(values, settings(), colors());
    }

    /** A ready-made look's values, all of them. */
    Map<String, Integer> look(String name) {
        Map<String, Integer> values = defaults();
        values.putAll(looks.get(name));
        return values;
    }

    /** The ready-made look {@code values} are exactly, or null. */
    String lookMatching(Map<String, Integer> values) {
        for (String name : looks.keySet()) {
            boolean same = true;
            // Only the settings: the Custom color is no part of a look.
            for (Map.Entry<String, Integer> e : look(name).entrySet()) {
                same &= e.getValue().equals(values.get(e.getKey()));
            }
            if (same) return name;
        }
        return null;
    }

    /** How many of the settings differ between two looks; the Custom color only counts while it shows. */
    int changes(Map<String, Integer> a, Map<String, Integer> b) {
        ChoiceSetting colors = colors();
        Integer color = a.get(colors.key);
        boolean custom = color != null && colors.isCustom(color);
        int count = 0;
        for (Map.Entry<String, Integer> e : a.entrySet()) {
            if (!custom && e.getKey().equals(colors.customKey())) continue;
            if (!e.getValue().equals(b.get(e.getKey()))) count++;
        }
        return count;
    }

    /**
     * {@code values} as a style: always this garage's kind of bar, whatever the bar is set to now,
     * and without a buzz as a stage changes tabs.
     */
    NavbarStyle style(Map<String, Integer> values) {
        Map<String, Integer> map = known(values);
        map.put(LiquidGlassNavBarPatch.SOLID.key, expressive ? 1 : 0);
        map.put(LiquidGlassNavBarPatch.EXPRESSIVE.key, expressive ? 1 : 0);
        map.put(LiquidGlassNavBarPatch.HAPTICS.key, 0);
        return NavbarStyle.withOverrides(map);
    }

    /** A choice this version doesn't have (codes have room for more) becomes the default, as the bar shows it. */
    Map<String, Integer> known(Map<String, Integer> values) {
        Map<String, Integer> map = new HashMap<>(values);
        for (Setting setting : settings()) {
            if (!(setting instanceof ChoiceSetting)) continue;
            ChoiceSetting choice = (ChoiceSetting) setting;
            Integer v = map.get(choice.key);
            if (v != null && (v < 0 || v >= choice.labels.length)) map.put(choice.key, choice.getDefault());
        }
        return map;
    }

    /** What the bar is set to, in a few words, for the card that opens the garage. */
    String nameOf(Map<String, Integer> values) {
        String code = codes.write(values);
        for (SavedBuilds.Build build : SavedBuilds.all(codes)) if (build.code.equals(code)) return build.name;
        String look = lookMatching(values);
        return Tr.t(look != null ? look : "Your own mix");
    }

    /** Why the bar shows none of this garage now, or null when it does. */
    String note() {
        if (expressive) {
            return LiquidGlassNavBarPatch.expressiveChosen() ? null : "Your bar isn't Material 3 Expressive now: "
                    + "what you apply here shows once you pick it on the Style page.";
        }
        if (LiquidGlassNavBarPatch.SOLID.get()) {
            return "Your bar isn't Liquid Glass now: what you apply here shows once you pick it on the Style page.";
        }
        if (LiquidGlassNavBarPatch.solidNow()) {
            return "Your bar is Solid while another app's setting clashes with the glass (see Compatibility): "
                    + "what you apply here shows once that's off.";
        }
        return null;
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
