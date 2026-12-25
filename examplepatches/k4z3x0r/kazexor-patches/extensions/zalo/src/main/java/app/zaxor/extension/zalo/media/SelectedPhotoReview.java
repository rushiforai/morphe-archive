/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/** Routes the gallery count to the existing gallery preview, without submitting the selection. */
public final class SelectedPhotoReview {
    private static final String GALLERY = "com.zing.zalo.ui.picker.gallerypicker.GalleryPickerView";
    private static final String ITEM = "com.zing.zalo.data.mediapicker.model.MediaItem";

    private SelectedPhotoReview() { }

    public static String selectionMethod() { return ""; }
    public static String visibleItemsMethod() { return ""; }
    public static String parentMethod() { return ""; }
    public static String activePickerField() { return ""; }
    public static String previewMethod() { return ""; }
    public static String previewAnchorType() { return ""; }
    public static String previewTransitionType() { return ""; }

    public static void attach(Object picker, View root) {
        if (picker == null || root == null) return;
        int id = root.getResources().getIdentifier(
            "selected_photo_count_text", "id", root.getContext().getPackageName());
        View count = id == 0 ? null : root.findViewById(id);
        if (count == null || count.isClickable() || count.hasOnClickListeners()) return;
        try {
            Method parent = ZaloReflectCache.findPublicMethod(picker.getClass(), parentMethod());
            Method selection = ZaloReflectCache.findPublicMethod(picker.getClass(), selectionMethod());
            Method visibleItems = ZaloReflectCache.findPublicMethod(picker.getClass(), visibleItemsMethod());
            if (parent == null || selection == null || visibleItems == null) return;
            Object gallery = parent.invoke(picker);
            if (gallery == null || !GALLERY.equals(gallery.getClass().getName())) return;
            Field activePicker = ZaloReflectCache.findField(gallery.getClass(), activePickerField());
            if (activePicker == null) return;
            ClassLoader loader = picker.getClass().getClassLoader();
            Class<?> itemClass = ZaloReflectCache.findClass(loader, ITEM);
            Class<?> anchor = ZaloReflectCache.findClass(loader, previewAnchorType());
            Class<?> transition = ZaloReflectCache.findClass(loader, previewTransitionType());
            if (itemClass == null || anchor == null || transition == null) return;
            Method preview = ZaloReflectCache.findPublicMethod(
                gallery.getClass(), previewMethod(), itemClass, anchor, transition);
            if (preview == null) return;
            count.setOnClickListener(clicked -> {
                if (!clicked.isShown() || !clicked.isAttachedToWindow()) return;
                try {
                    if (parent.invoke(picker) != gallery || activePicker.get(gallery) != picker) return;
                    Object value = selection.invoke(picker);
                    Object visible = visibleItems.invoke(picker);
                    if (!(value instanceof List<?>) || !(visible instanceof List<?>)) return;
                    for (Object item : (List<?>) value) {
                        if (itemClass.isInstance(item) && ((List<?>) visible).contains(item)) {
                            preview.invoke(gallery, item, null, null);
                            return;
                        }
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // A stale picker must not submit or change the selection.
                }
            });
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Leave the stock count alone when a native binding is unavailable.
        }
    }
}
