/*
 * Copyright 2026 Save Instants contributors
 */
package app.saveinstants.extension;

import android.content.Context;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Date;

/** Saves the Instant that Instagram's viewer is showing when the button is tapped. */
public final class Viewer {
    private static Class<?> itemClass;
    private static Field mediaField;

    private Viewer() {}

    // The patch writes these methods when it finds the viewer's native accessor.
    public static boolean available() { return false; }
    static Object currentItem(Object viewModel) { return null; }
    static Class<?> mediaClass() { return null; }

    // ---- Saving ------------------------------------------------------------------------------------

    static void download(Context context, Object viewModel) {
        try {
            Object item = viewModel == null ? null : currentItem(viewModel);
            InstantsVault.Snapshot snapshot = InstantsVault.snapshot(mediaOf(item));
            if (snapshot == null) {
                Utils.showToastShort(L10n.t("Couldn't find this Instant's media"));
                return;
            }
            PostDetails details = PostDetails.of(snapshot.id, snapshot.username,
                    snapshot.takenAtMs == null ? null : new Date(snapshot.takenAtMs));
            if (snapshot.videoUrl != null) {
                MediaSave.saveVideo(context, Collections.singletonList(MediaSave.Rendition.of(snapshot.videoUrl)),
                        null, details);
            } else {
                MediaSave.savePhoto(context, Collections.singletonList(MediaSave.Rendition.of(snapshot.imageUrl)),
                        details);
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: the viewer download failed", failure);
            Utils.showToastShort(L10n.t("Couldn't save this Instant"));
        }
    }

    /**
     * The Media an Instant item holds, found by its type in this build.
     */
    private static Object mediaOf(Object item) throws IllegalAccessException {
        if (item == null) return null;
        Class<?> type = item.getClass();
        if (type != itemClass) {
            Class<?> media = mediaClass();
            if (media == null) return null;
            Field found = null;
            for (Class<?> c = type; c != null && c != Object.class && found == null; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (media.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        found = field;
                        break;
                    }
                }
            }
            mediaField = found;
            itemClass = type;
        }
        return mediaField == null ? null : mediaField.get(item);
    }
}
