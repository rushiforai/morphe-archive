package app.morphe.extension.mfp.patches;

import android.app.Activity;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Date;

import app.morphe.extension.shared.Logger;

/**
 * Fixes the app returning to the dashboard instead of opening food or exercise search from the
 * diary, the first time after 30 minutes.
 * <p>
 * The app's base activity saves the time when one of its screens pauses. When one resumes over
 * 30 minutes later it opens the main screen, to start over after a long time away. The diary does
 * not extend that base activity, so it never saves the time: the first screen opened from it
 * looked idle since before the diary was opened.
 */
final class DiaryIdleFix {
    private static final String BASE_ACTIVITY = "com.myfitnesspal.shared.ui.activity.MfpActivity";

    private DiaryIdleFix() {
    }

    /** Saves the time whenever the diary pauses, which is before the next screen resumes. */
    static void attach(Activity diary) {
        diary.registerActivityLifecycleCallbacks(new DiaryTabPatch.SimpleLifecycle() {
            @Override
            public void onActivityPaused(Activity activity) {
                // When the diary closes, leave the main screen to refresh itself as usual.
                if (!activity.isFinishing()) saveActiveTime(activity);
            }
        });
    }

    private static void saveActiveTime(Activity activity) {
        try {
            Class<?> base = Class.forName(BASE_ACTIVITY, false, activity.getClassLoader());
            // The base activity's only static Long is the time it last paused.
            for (Field field : base.getDeclaredFields()) {
                if (field.getType() != Long.class || !Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                field.set(null, new Date().getTime());
                return;
            }
            Logger.printException(() -> "DiaryIdleFix: last active time not found");
        } catch (Exception ex) {
            Logger.printException(() -> "DiaryIdleFix failure", ex);
        }
    }
}
