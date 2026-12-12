package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public final class LibrarySettings {
    private static WeakReference<Activity> owner = new WeakReference<>(null);

    private LibrarySettings() {}

    public static void attach(Object fragment) {
        try { owner = new WeakReference<>((Activity) MusicReflection.call(fragment, "getActivity")); }
        catch (ReflectiveOperationException | RuntimeException exception) {
            Log.w("AppleMusicLibraryTools", "Could not attach library settings", exception);
        }
    }

    public static Object settingsAction(String title, Runnable onClick) throws ReflectiveOperationException {
        return MusicReflection.create("com.apple.android.music.settings2.model.b$b$b",
                title, null, false, null, null, MusicReflection.action(onClick::run), 382);
    }

    public static List<?> withActionCategory(List<?> items, String category, String title, String summary,
                                             Runnable action) throws ReflectiveOperationException {
        Object row = MusicReflection.create("com.apple.android.music.settings2.model.b$b$b", title,
                summary, false, null, null, MusicReflection.action(action::run), 378);
        Object group = MusicReflection.create("com.apple.android.music.settings2.model.b$a", category,
                java.util.Collections.singletonList(row), null, 58);
        List<Object> result = new ArrayList<>(items);
        result.add(Math.min(1, result.size()), group);
        return result;
    }

    public static Activity activity() { return owner.get(); }

    public static List<?> withTools(List<?> items) {
        WeakReference<Activity> reference = owner;
        Activity activity = reference.get();
        if (activity == null || activity.isFinishing()) return items;
        try {
            List<Object> actions = new ArrayList<>();
            String[] labels = {"export_all", "export_playlists", "import_backup"};
            for (int i = 0; i < labels.length; i++) {
                final int index = i;
                actions.add(settingsAction(LibraryStrings.text(activity, labels[i]), () -> {
                    Activity current = reference.get();
                    if (current != null && !current.isFinishing()) LibraryTools.open(current, index);
                }));
            }
            Object category = MusicReflection.create("com.apple.android.music.settings2.model.b$a",
                    LibraryStrings.text(activity, "title"), actions, null, 58);
            List<Object> result = new ArrayList<>(items);
            result.add(Math.min(1, result.size()), category);
            return result;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            Log.w("AppleMusicLibraryTools", "Could not create library settings", exception);
            return items;
        }
    }
}
