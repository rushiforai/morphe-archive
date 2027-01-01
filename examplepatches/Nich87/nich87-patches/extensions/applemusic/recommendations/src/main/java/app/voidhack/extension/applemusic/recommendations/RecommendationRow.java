package app.voidhack.extension.applemusic.recommendations;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.MusicLibrary;

import android.app.Activity;

import java.lang.ref.WeakReference;

public final class RecommendationRow {
    private static WeakReference<Object> fragment = new WeakReference<>(null);
    private static WeakReference<Activity> owner = new WeakReference<>(null);
    public static RecommendationRow recommendations;
    public static RecommendationRow history;
    public final String key;
    public final int title;
    public final int icon;
    public final Object action;

    private RecommendationRow(String key, int title, int icon, Object action) {
        this.key = key;
        this.title = title;
        this.icon = icon;
        this.action = action;
    }

    public static Object fragment() { return fragment.get(); }

    public static void attach(Object source) {
        try {
            Activity activity = (Activity) MusicReflection.call(source, "getActivity");
            if (activity == null) return;
            if (fragment.get() != source) fragment = new WeakReference<>(source);
            if (owner.get() == activity) return;
            WeakReference<Activity> reference = new WeakReference<>(activity);
            recommendations = create(activity, reference, "voidhack_library_rec_title",
                    "ic_library_link_icon_madeforyou", RecommendationPage::new);
            history = create(activity, reference, "voidhack_library_history_title",
                    "ic_library_link_icon_recentlyadded", PlaybackHistoryPage::new);
            owner = reference;
        } catch (ReflectiveOperationException | RuntimeException e) {
            recommendations = history = null;
            owner.clear();
            PatchLog.w("MusicLibrary", "Library sections unavailable", e);
        }
    }

    private interface Page { void open(Activity activity); }

    private static RecommendationRow create(Activity activity, WeakReference<Activity> reference,
            String titleName, String iconName, Page page) throws ReflectiveOperationException {
        // Each optional patch installs only its own title resource.
        int title = activity.getResources().getIdentifier(titleName, "string", activity.getPackageName());
        if (title == 0) return null;
        int icon = activity.getResources().getIdentifier(iconName, "drawable", activity.getPackageName());
        if (icon == 0) return null;
        return new RecommendationRow(titleName, title, icon, MusicReflection.action(() -> {
            Activity current = reference.get();
            if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                page.open(current);
            }
        }));
    }
}
