package app.template.extension.zalo.media;

import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * What happens to the files picked in the external gallery app: Zalo's own code sends them at once
 * (ChatComposePanelNew.g via the picker's callback); here they are added to the quick picker's selection
 * instead, like tapping items of its grid, so the user reviews them and presses Zalo's send button
 * (quality toggle, caption). Items already in the grid are selected there so their checkmarks show.
 *
 * Zalo's classes are obfuscated and not on the extension's classpath, so they are reached by reflection
 * with the names of Zalo 26.12.01 (the only supported version). Any failure falls back to Zalo's own send.
 */
public final class GallerySelection {
    private static final String TAG = "GallerySelection";
    private static final String MEDIA_ITEM = "com.zing.zalo.data.mediapicker.model.MediaItem";

    /** Picked files that are not in the MediaStore list; Zalo's reload prune would drop them. Main thread only. */
    private static final List<Object> external = new ArrayList<>();
    /** The external items taken out of the selection while the prune runs. */
    private static final List<Object> stashed = new ArrayList<>();

    private GallerySelection() { }

    /**
     * Start of {@code v0g.m56844M()}, which runs after every media reload and removes the selected items
     * whose path is not in the loaded MediaStore list (files picked through the external app, for one).
     * Takes the external items out of the selection so the prune cannot see them; {@link #endPrune} puts them back.
     */
    public static void beginPrune(Object state) {
        try {
            if (external.isEmpty()) return;
            @SuppressWarnings("unchecked")
            List<Object> selected = (List<Object>) field(state, "Z1").get(state);
            external.retainAll(selected); // deselected or sent since: no longer ours
            stashed.clear();
            stashed.addAll(external);
            selected.removeAll(stashed);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_GALLERY_PICKER, TAG, "selection prune guard failed", failure);
        }
    }

    /** End of the prune: the external items go back into the selection. */
    public static void endPrune(Object state) {
        try {
            if (stashed.isEmpty()) return;
            @SuppressWarnings("unchecked")
            List<Object> selected = (List<Object>) field(state, "Z1").get(state);
            selected.addAll(stashed);
            stashed.clear();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOM_GALLERY_PICKER, TAG, "selection prune guard failed", failure);
        }
    }

    /**
     * Replaces {@code zvk.q(items, false, true)} at the end of the 11116 result handler (any thread).
     *
     * @param sender      Zalo's send callback (interface zvk), used only as the fallback
     * @param quickPicker the QuickPickerView
     * @param items       the validated MediaItem / VideoItem list built from the picked URIs
     */
    public static void addToSelection(Object sender, Object quickPicker, List<?> items) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                select(quickPicker, items);
            } catch (Throwable failure) {
                NezumiLog.e(Patch.CUSTOM_GALLERY_PICKER, TAG, "adding the picked media to the selection failed, sending directly", failure);
                sendDirectly(sender, items);
            }
        });
    }

    private static void sendDirectly(Object sender, List<?> items) {
        try {
            if (sender == null) return;
            Method send = sender.getClass().getMethod("q", List.class, boolean.class, boolean.class);
            send.invoke(sender, items, false, true);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.e(Patch.CUSTOM_GALLERY_PICKER, TAG, "direct send fallback failed", failure);
        }
    }

    private static void select(Object quickPicker, List<?> items) throws ReflectiveOperationException {
        Object mediaPicker = quickPicker.getClass().getField("V1").get(quickPicker);
        if (mediaPicker == null) throw new IllegalStateException("media picker not created");
        Object state = mediaPicker.getClass().getMethod("i7").invoke(mediaPicker);
        Class<?> mediaItem = Class.forName(MEDIA_ITEM);
        Method pathOf = mediaItem.getMethod("e0");
        Method idOf = mediaItem.getMethod("z");
        Method setId = mediaItem.getMethod("L1", long.class);
        Field selectedFlag = mediaItem.getField("j");
        Field validFlag = mediaItem.getField("B");
        Method gridItem = mediaPicker.getClass().getMethod("d7", String.class);
        // The grid tap's own entry point (pef.c -> v0g.m): validates, selects and notifies the UI flows.
        Method tap = state.getClass().getMethod("m", mediaItem, boolean.class, int.class, boolean.class, long.class);
        Method selectedCount = state.getClass().getMethod("v");
        int max = intField(state, "d");
        int extra = intField(state, "j");
        @SuppressWarnings("unchecked")
        List<Object> selected = (List<Object>) field(state, "Z1").get(state);

        int added = 0;
        for (Object item : items) {
            Object path = pathOf.invoke(item);
            if (isSelected(selected, pathOf, path)) continue;
            if ((Integer) selectedCount.invoke(state) + extra >= max) {
                // v0g.m shows Zalo's own limit message for this one.
                tap.invoke(state, item, true, 0, false, 0L);
                break;
            }
            Object target = gridItem.invoke(mediaPicker, path);
            if (target == null) {
                target = item;
                // Zalo keys the selection by the item id: give files outside the grid distinct ones.
                if ((Long) idOf.invoke(target) <= 0L) {
                    setId.invoke(target, -(long) (Math.abs(String.valueOf(path).hashCode()) + 1));
                }
            }
            // Zalo's send button only passes on items marked valid (Boolean.TRUE, set by the grid when it checks
            // an item); ydk's direct send bypassed that filter, so these items would be dropped silently.
            if (validFlag.get(target) == null) validFlag.set(target, Boolean.TRUE);
            tap.invoke(state, target, true, 0, false, 0L);
            if (selectedFlag.getBoolean(target)) {
                added++;
                if (target == item) external.add(item);
            }
        }
        NezumiLog.i(Patch.CUSTOM_GALLERY_PICKER, TAG, "added " + added + " of " + items.size()
            + " picked item(s) to the selection, " + selectedCount.invoke(state) + " selected now");
    }

    private static boolean isSelected(List<Object> selected, Method pathOf, Object path) throws ReflectiveOperationException {
        for (Object other : new ArrayList<>(selected)) {
            if (path != null && path.equals(pathOf.invoke(other))) return true;
        }
        return false;
    }

    private static Field field(Object target, String name) throws NoSuchFieldException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static int intField(Object target, String name) throws ReflectiveOperationException {
        return field(target, name).getInt(target);
    }
}
