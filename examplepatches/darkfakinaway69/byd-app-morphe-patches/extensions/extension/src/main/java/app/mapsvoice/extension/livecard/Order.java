package app.mapsvoice.extension.livecard;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** An order the user chose in the settings, kept as ids separated by commas. */
public final class Order {
    private Order() {
    }

    /** [saved]'s order (null: none yet) of [all]: ids it doesn't know are left out, ones it lacks come last. */
    public static List<String> of(String saved, List<String> all) {
        List<String> order = new ArrayList<>();
        if (saved != null) {
            for (String id : saved.split(",")) if (all.contains(id) && !order.contains(id)) order.add(id);
        }
        for (String id : all) if (!order.contains(id)) order.add(id);
        return order;
    }

    public static List<String> of(String saved, String... all) {
        return of(saved, Arrays.asList(all));
    }

    /** [order] with [id] one place up (-1) or down (+1), to save. */
    public static String moved(List<String> order, String id, int step) {
        List<String> moved = new ArrayList<>(order);
        int at = moved.indexOf(id), to = at + step;
        if (at >= 0 && to >= 0 && to < moved.size()) Collections.swap(moved, at, to);
        return TextUtils.join(",", moved);
    }
}
