package app.southstar21.extension.shared.bar;

import android.app.Activity;
import android.graphics.Bitmap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import app.southstar21.extension.shared.settings.Tr;

/**
 * What a garage is about: what can be set, where it is kept, its looks, their codes and the stage. The
 * kit has its own ({@link GarageKind}: the glass, the Expressive and the solid bar); an app with a bar
 * of its own hands {@link BarMenu#openGarage(Activity, android.view.View, GarageSource, Runnable)} one
 * like it.
 * <p>
 * All values are ints by key: a slider's value, a choice's index, a switch as 0 or 1. The settings in
 * {@link #categories} only describe them (key, title, range, unit, default): the garage never reads or
 * stores one by itself. All texts are English and go through {@link Tr}.
 */
public abstract class GarageSource {
    // region What an app's own has to say

    /** Its name, on top of the garage: "Glass garage". */
    public abstract String title();

    /** Its pages. One without items holds the looks: leave it out for a garage without. Asked once per garage. */
    public abstract List<GarageItem.Category> categories();

    /** What is in use now, all of it. */
    public abstract Map<String, Integer> stored();

    /** Puts {@code values} in use. Also called to undo that. */
    public abstract void store(Map<String, Integer> values);

    /**
     * A stage that shows what {@code values} gives, each time it is told to look again. Asked twice per
     * garage: the second lies over the first, left of the line that compares the two, and is given the
     * same touches.
     */
    public abstract GarageStage stage(Activity activity, Supplier<Map<String, Integer>> values, Bitmap picture);

    // endregion

    // region What has an answer already

    /** The garage's page for the bar in the menu, where Back goes: "Navigation bar". */
    public String home() {
        return "Navigation bar";
    }

    /** What a look is when nothing is set, for the ready-made ones to change: the settings' own defaults. */
    public Map<String, Integer> defaults() {
        return BarStyle.defaults(settings());
    }

    /** Ready-made looks by name, each with what it changes about {@link #defaults}. */
    public Map<String, Map<String, Integer>> looks() {
        return Collections.emptyMap();
    }

    /** The format of its looks as codes, or null for a garage that saves and shares none. */
    public LookCode codes() {
        return null;
    }

    /** The setting with the colors when one of them is the user's own ({@link ChoiceSetting#CUSTOM_COLOR}), or null. */
    public ChoiceSetting colors() {
        return null;
    }

    /** A line for the top of its pages, why none of this shows now for example, or null. */
    public String note() {
        return null;
    }

    /** The welcome note's first words, on the first garage ever opened. */
    public String welcome() {
        return "This is the Glass garage, where you make the navigation bar your own. Here's what you can do:";
    }

    /** The picture the stages stand on, now and again when a better one is ready. */
    public void picture(Consumer<Bitmap> then) {
        StylePicture.detailed(then);
    }

    /** The one that is ready now, or null. */
    public Bitmap pictureNow() {
        Bitmap now = StylePicture.detailedNow();
        return now != null ? now : StylePicture.last();
    }

    /** How high the stage at the top of the garage is, in dp. More for a bar with a second row. */
    public int stageDp() {
        return Garage.STAGE_DP;
    }

    /** How high the stage on the card that opens the garage is, in dp. */
    public int cardStageDp() {
        return GarageCard.STAGE_DP;
    }

    /**
     * What the stage's sun and moon button does ({@link GarageStage#setDark}), in English, for a screen
     * reader. Null for no button.
     *
     * @param dark what it shows now
     */
    public String themeButton(boolean dark) {
        return dark ? "Bar in dark mode. Switches to light." : "Bar in light mode. Switches to dark.";
    }

    /** A look for a small picture of it, {@code heightPx} high and as wide as the screen. Touches never reach it. */
    public GarageStage still(Activity activity, Map<String, Integer> values, Bitmap picture, int heightPx) {
        return stage(activity, () -> values, picture);
    }

    // endregion

    /**
     * Runs {@code changed} whenever what's stored changes, until {@link #unwatch}. The kit's own settings by
     * default; an app that stores its values itself has to answer for them.
     */
    public void watch(Runnable changed) {
        BarStyle.watch(changed);
    }

    public void unwatch(Runnable changed) {
        BarStyle.unwatch(changed);
    }

    // region Working with looks

    /** Bouncy shapes in its own controls, as the Expressive garage has them. */
    boolean expressive() {
        return false;
    }

    /** Every setting on its pages. */
    List<Setting> settings() {
        List<Setting> all = new ArrayList<>();
        for (GarageItem.Category category : categories()) for (GarageItem item : category.items) all.add(item.setting);
        return all;
    }

    final String customKey() {
        ChoiceSetting colors = colors();
        return colors != null ? colors.customKey() : null;
    }

    /** A ready-made look's values, all of them. */
    Map<String, Integer> look(String name) {
        Map<String, Integer> values = new HashMap<>(defaults());
        values.putAll(looks().get(name));
        return values;
    }

    /** The ready-made look {@code values} are exactly, or null. */
    final String lookMatching(Map<String, Integer> values) {
        for (String name : looks().keySet()) {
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
    final int changes(Map<String, Integer> a, Map<String, Integer> b) {
        ChoiceSetting colors = colors();
        Integer color = colors != null ? a.get(colors.key) : null;
        boolean custom = color != null && colors.isCustom(color);
        int count = 0;
        for (Map.Entry<String, Integer> e : a.entrySet()) {
            if (!custom && e.getKey().equals(customKey())) continue;
            if (!e.getValue().equals(b.get(e.getKey()))) count++;
        }
        return count;
    }

    /** A choice this version doesn't have (codes have room for more) becomes the default, as the bar shows it. */
    final Map<String, Integer> known(Map<String, Integer> values) {
        Map<String, Integer> map = new HashMap<>(values);
        for (Setting setting : settings()) {
            if (!(setting instanceof ChoiceSetting)) continue;
            ChoiceSetting choice = (ChoiceSetting) setting;
            Integer v = map.get(choice.key);
            if (v != null && (v < 0 || v >= choice.labels.length)) map.put(choice.key, choice.getDefault());
        }
        return map;
    }

    /** What {@code values} are called, in a few words, for the card that opens the garage. */
    final String nameOf(Map<String, Integer> values) {
        LookCode codes = codes();
        if (codes != null) {
            String code = codes.write(values);
            for (SavedLooks.Build build : SavedLooks.all(codes)) if (build.code.equals(code)) return build.name;
        }
        String look = lookMatching(values);
        if (look != null) return Tr.t(look);
        return Tr.t(looks().isEmpty() && asItComes(values) ? "As it comes" : "Your own mix");
    }

    boolean asItComes(Map<String, Integer> values) {
        return changes(defaults(), values) == 0;
    }

    // endregion
}
