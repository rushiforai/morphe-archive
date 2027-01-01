package dev.mozkey.bridge;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import androidx.preference.Preference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The rows of 「12キーの形」 that are not in its XML: the shapes to choose from, with
 * Gboard's own rows of two parts (the name opens the shape to adjust it, the radio takes it).
 * Gboard's androidx.preference has its methods renamed (18.8.3 and 18.8.4); they are called by those names.
 */
final class FitSettings {
    static final String PAGE = "setting_panta_fit";
    private static final String MINE = "panta_fit_mine", SAMPLES = "panta_fit_samples",
        MEASURE = "panta_fit_measure", TAPS = "panta_fit_measure_taps";
    private static final String ROW =
        "com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference";

    private FitSettings() {}

    static int page(Context ctx) {
        return ctx.getResources().getIdentifier(PAGE, "xml", ctx.getPackageName());
    }

    private static final class Rows {
        final Map<Preference, String> ids = new LinkedHashMap<>();
        final Map<Preference, Preference> groups = new LinkedHashMap<>();
    }

    private static final Map<Object, Rows> pages = new WeakHashMap<>();

    static void fill(FitSettingsFragment page, Context ctx) {
        try {
            Rows old = pages.remove(page);
            if (old != null) {
                for (Map.Entry<Preference, Preference> e : old.groups.entrySet()) {
                    call(e.getValue(), "ao", Preference.class, e.getKey());  // removePreference
                }
            }
            Rows rows = new Rows();
            pages.put(page, rows);
            FitLayouts l = FitLayouts.load(ctx);
            String cur = l.current().id;
            for (FitLayouts.Layout a : l.all()) {
                Preference group = page.m(a.mine ? MINE : SAMPLES);
                if (group == null) continue;
                Preference row = (Preference) Class.forName(ROW)
                    .getConstructor(Context.class, android.util.AttributeSet.class).newInstance(ctx, null);
                call(row, "V", CharSequence.class, a.name);  // setTitle
                String id = a.id;
                onRadio(row, () -> choose(rows, ctx, id));
                View.OnClickListener more = v -> FitActivity.adjust(ctx, id);
                call(row, "an", View.OnClickListener.class, more);  // setExtraWidgetOnClickListener
                call(group, "an", Preference.class, row);  // addPreference
                call(row, "k", boolean.class, a.id.equals(cur));  // setChecked; adding it cleared it
                rows.ids.put(row, a.id);
                rows.groups.put(row, group);
            }
        } catch (Throwable t) {
            MozkeyBridge.trace("fit settings rows failed " + t);
        }
    }

    static boolean tapped(FitSettingsFragment page, Context ctx, Preference p) {
        try {
            Rows rows = pages.get(page);
            String id = rows == null ? null : rows.ids.get(p);
            if (id != null) {  // as Gboard's rows of this kind: the name opens it, the radio takes it
                FitActivity.adjust(ctx, id);
                return true;
            }
            if (p == page.m(MEASURE)) return start(ctx, FitActivity.measuring(ctx, true));
            if (p == page.m(TAPS)) return start(ctx, FitActivity.measuring(ctx, false));
        } catch (Throwable t) {
            MozkeyBridge.trace("fit settings tap failed " + t);
        }
        return false;
    }

    private static void choose(Rows rows, Context ctx, String id) {
        try {
            FitLayouts l = FitLayouts.load(ctx);
            if (!id.equals(l.current().id)) {
                l.choose(id);
                l.save(ctx);
            }
            for (Map.Entry<Preference, String> e : new ArrayList<>(rows.ids.entrySet())) {
                call(e.getKey(), "k", boolean.class, e.getValue().equals(id));
            }
        } catch (Throwable t) {
            MozkeyBridge.trace("fit settings choice failed " + t);
        }
    }

    /** SelectorWithWidgetPreference's own listener: its radio button does not count as the row. */
    private static void onRadio(Preference row, Runnable tap) throws Exception {
        java.lang.reflect.Field f = row.getClass().getSuperclass().getField("c");
        if (!f.getType().isInterface()) return;
        f.set(row, java.lang.reflect.Proxy.newProxyInstance(row.getClass().getClassLoader(),
            new Class<?>[] {f.getType()}, (p, m, a) -> {
                if (m.getDeclaringClass() == Object.class) {
                    return m.getName().equals("hashCode") ? (Object) System.identityHashCode(p)
                        : m.getName().equals("equals") ? (Object) (p == a[0]) : "radio";
                }
                tap.run();
                return null;
            }));
    }

    private static boolean start(Context ctx, Intent i) {
        ctx.startActivity(i);
        return true;
    }

    private static void call(Object o, String name, Class<?> type, Object arg) throws Exception {
        o.getClass().getMethod(name, type).invoke(o, arg);
    }
}
