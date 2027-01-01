/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.overlaybutton;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The rules of the overlay button order: how the setting is stored and how it is merged with the buttons
 * a build really has. It has no view code, so the player overlay and the settings screen share one meaning.
 * <p>
 * The setting is a comma separated list of {@link OverlayButton#getKey() button keys}. It is empty until the
 * user edits the order, and then the overlay keeps the order of the layout.
 */
public final class OverlayButtonOrder {

    private OverlayButtonOrder() {
    }

    /**
     * Reads a stored order. Blank and repeated entries are dropped and keys are compared in lower case.
     * Keys this version does not know are kept here, and {@link #merge} drops them.
     */
    public static List<String> parse(@Nullable String serialized) {
        if (serialized == null || serialized.trim().isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> keys = new LinkedHashSet<>();
        for (String value : serialized.split(",")) {
            String key = value.trim().toLowerCase(Locale.ROOT);
            if (!key.isEmpty()) {
                keys.add(key);
            }
        }
        return List.copyOf(keys);
    }

    /**
     * @return The order to store, which is empty for the default order so the setting stays unset until
     * the user changes something, and a build with more buttons later still shows them where the layout has them.
     */
    public static String serialize(List<OverlayButton> order, List<OverlayButton> defaultOrder) {
        if (order.equals(defaultOrder)) {
            return "";
        }

        StringBuilder serialized = new StringBuilder();
        for (OverlayButton button : order) {
            if (serialized.length() > 0) {
                serialized.append(',');
            }
            serialized.append(button.getKey());
        }
        return serialized.toString();
    }

    /**
     * Merges a saved order with the buttons a build has.
     * <p>
     * The keys of the saved order that the build has come first, in the saved order. Keys the build does not
     * have (a button of another build, or a key from an import) are dropped. The buttons the saved order does
     * not mention, such as a button added by a newer version, follow in their default order.
     *
     * @param savedKeys    The saved order, as {@link #parse(String) parsed}.
     * @param defaultOrder The buttons of the build, in their default order.
     * @return The buttons of the build in their final order. It always has every button of the build once.
     */
    public static List<OverlayButton> merge(List<String> savedKeys, List<OverlayButton> defaultOrder) {
        if (savedKeys.isEmpty()) {
            return new ArrayList<>(defaultOrder);
        }

        Set<OverlayButton> available = new LinkedHashSet<>(defaultOrder);
        Set<OverlayButton> merged = new LinkedHashSet<>();
        for (String key : savedKeys) {
            OverlayButton button = OverlayButton.fromKey(key);
            if (button != null && available.contains(button)) {
                merged.add(button);
            }
        }
        merged.addAll(defaultOrder);
        return new ArrayList<>(merged);
    }

    /** The old player understands comma-only bottom orders but cannot represent a two-row layout. */
    public static String effectiveOrder(String saved, boolean fixed) {
        return fixed && saved.contains("|") ? "" : saved;
    }

    /** A vertical bar separates the rows. Older orders contain only bottom buttons. */
    public record Rows(List<OverlayButton> buttons, int topCount) {
        public String encode(List<OverlayButton> defaults) {
            var top = buttons.subList(0, topCount);
            var bottom = buttons.subList(topCount, buttons.size());
            var original = rows("", defaults);
            if (top.equals(original.buttons.subList(0, original.topCount))) {
                return serialize(bottom, original.buttons.subList(original.topCount, defaults.size()));
            }
            return serialize(top, List.of()) + "|" + serialize(bottom, List.of());
        }
    }

    public static Rows rows(String saved, List<OverlayButton> defaults) {
        int split = saved.indexOf('|');
        Set<OverlayButton> remaining = new LinkedHashSet<>(defaults);
        List<OverlayButton> top = new ArrayList<>();
        List<OverlayButton> bottom = new ArrayList<>();
        if (split >= 0) {
            for (String key : parse(saved.substring(0, split))) {
                OverlayButton button = OverlayButton.fromKey(key);
                if (remaining.remove(button)) top.add(button);
            }
        }
        for (String key : parse(saved.substring(split + 1))) {
            OverlayButton button = OverlayButton.fromKey(key);
            if (button != null && (split >= 0 || !button.startsOnTop()) && remaining.remove(button)) {
                bottom.add(button);
            }
        }
        for (OverlayButton button : remaining) {
            (button.startsOnTop() ? top : bottom).add(button);
        }
        int topCount = top.size();
        top.addAll(bottom);
        return new Rows(top, topCount);
    }

    /** @return The order the settings screen starts from, for the buttons the build has. */
    public static List<OverlayButton> editorOrder(@Nullable String serialized, List<OverlayButton> defaultOrder) {
        return merge(parse(serialized), defaultOrder);
    }
}
