package dev.jason.gboardpatches.extension.clipboard;

import android.content.Context;
import android.view.View;

import java.lang.reflect.Field;

/**
 * Entry point for the Clear unpinned clipboard button on JSON-era (18.8.1) builds, where the
 * clipboard keyboard owns its RecyclerView directly. The stock clipboard keyboard passes itself
 * so the recycler can be read from its own fields; everything after that is the shared runtime.
 */
public final class GboardClipboardClearAllEntry {

    private GboardClipboardClearAllEntry() {
    }

    public static void syncFromKeyboard(Object keyboard) {
        try {
            if (!(keyboard instanceof View)) return;
            View view = (View) keyboard;
            Context context = view.getContext();
            if (context == null) return;
            if (!GboardClipboardSettings.readClipboardClearAllButton(context)) return;
            View recycler = findRecycler(keyboard);
            if (recycler == null) return;
            GboardClipboardRuntimeSupport support = new GboardClipboardRuntimeSupport();
            GboardClipboardClearAllButton.sync(recycler, context, true, support);
        } catch (Throwable ignored) {
            // The stock clipboard header stays authoritative when the button cannot be placed.
        }
    }

    private static View findRecycler(Object target) {
        Class<?> cursor = target.getClass();
        while (cursor != null && cursor != Object.class) {
            for (Field field : cursor.getDeclaredFields()) {
                if (!View.class.isAssignableFrom(field.getType())) continue;
                if (!field.getType().getName().endsWith("RecyclerView")) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(target);
                    if (value instanceof View) return (View) value;
                } catch (Throwable ignored) {
                }
            }
            cursor = cursor.getSuperclass();
        }
        return null;
    }
}