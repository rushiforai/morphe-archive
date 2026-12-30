package app.southstar21.extension.shared.menu;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.bar.BooleanSetting;
import app.southstar21.extension.shared.bar.ChoiceSetting;
import app.southstar21.extension.shared.bar.IntSetting;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.settings.Tr;

/** A setting's value whatever its type: a Boolean for a switch, an Integer for a number or a choice. */
final class Values {
    private Values() {
    }

    static Object get(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get();
        if (s instanceof IntSetting) return ((IntSetting) s).get();
        return s instanceof ChoiceSetting ? ((ChoiceSetting) s).get() : null;
    }

    static void set(Setting s, Object value) {
        if (s instanceof BooleanSetting) ((BooleanSetting) s).set((Boolean) value);
        else if (s instanceof IntSetting) ((IntSetting) s).set((Integer) value);
        else if (s instanceof ChoiceSetting) ((ChoiceSetting) s).set((Integer) value);
    }

    /** What it is set to, in the menu's language. */
    static String text(Setting s) {
        return words(s, get(s));
    }

    static String defaultText(Setting s) {
        return words(s, s instanceof BooleanSetting ? (Object) ((BooleanSetting) s).getDefault()
                : s instanceof IntSetting ? (Object) ((IntSetting) s).getDefault()
                : s instanceof ChoiceSetting ? (Object) ((ChoiceSetting) s).getDefault() : null);
    }

    private static String words(Setting s, Object value) {
        if (s instanceof BooleanSetting) return Tr.t((Boolean) value ? "On" : "Off");
        if (s instanceof IntSetting) return number((IntSetting) s, (Integer) value);
        return s instanceof ChoiceSetting ? Tr.t(((ChoiceSetting) s).labels[(Integer) value]) : "";
    }

    static String number(IntSetting s, int value) {
        return "%".equals(s.unit) ? value + "%" : value + " " + Tr.t(s.unit);
    }

    /** Whether its row shows. */
    static boolean shown(Setting s) {
        return s.shownWhen == null || s.shownWhen.get();
    }

    /** Whether it does something now: greyed out when not. */
    static boolean applies(Setting s) {
        return s.appliesWhen == null || s.appliesWhen.getAsBoolean();
    }

    /** The values of those that have been changed, to put back after a reset. */
    static Map<Setting, Object> changed(List<Setting> settings) {
        Map<Setting, Object> values = new LinkedHashMap<>();
        for (Setting s : settings) if (s.isChanged()) values.put(s, get(s));
        return values;
    }

    /** {@code settings} without those that are in it twice, by key. */
    static List<Setting> once(List<Setting> settings) {
        Map<String, Setting> byKey = new LinkedHashMap<>();
        for (Setting s : settings) if (!byKey.containsKey(s.key)) byKey.put(s.key, s);
        return new ArrayList<>(byKey.values());
    }
}
