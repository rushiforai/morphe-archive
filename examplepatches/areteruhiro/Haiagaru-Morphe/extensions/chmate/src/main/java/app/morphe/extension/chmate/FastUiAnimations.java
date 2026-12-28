package app.morphe.extension.chmate;

/** Lets users skip the slow native Compose transitions in ChMate 242. */
public final class FastUiAnimations {
    public static final String KEY = "skipSlowUiAnimations";

    public static boolean enabled() {
        return FeatureSwitches.enabled(KEY, true);
    }

    public static float finiteScale(float original) {
        android.app.Activity activity = Haiagaru.toolbarActivity(null);
        // Finite Compose animations also drive lazy-list scrolling and fling settling.
        // Standard settings must keep their normal scroll physics.
        if (activity == null || activity.getClass().getName().contains("SettingActivity")) return original;
        return enabled() ? 0f : original;
    }

    /** Native fragments on older builds use View animations for the same transitions. */
    public static android.view.animation.Animation animation() {
        if (!enabled()) return null;
        android.view.animation.Animation animation = new android.view.animation.Animation() {};
        animation.setDuration(0);
        return animation;
    }

    private FastUiAnimations() { }
}
