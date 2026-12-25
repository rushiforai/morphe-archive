package app.template.extension.xswipe;

import java.util.HashSet;
import java.util.Set;

/**
 * Diag helper for the "Swipe video to dismiss" patch.
 *
 * X gates the any-direction swipe-to-dismiss video gesture (lean flights)
 * behind server feature switches that roll out per account. The patch hooks
 * FeatureSwitchesRepositoryImpl.getBoolean/peekBoolean and asks here whether
 * the key being read is one of the shared-element switches; if so the read
 * returns true regardless of what the server sent. Every other key is left
 * exactly as X would have read it.
 */
public final class SwipeVideoDismiss {
    private static final Set<String> FORCED_KEYS = new HashSet<>();

    static {
        FORCED_KEYS.add("android_xlite_shared_element_lean_flights_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_video_transitions_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_transitions_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_post_zoom_transitions_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_post_zoom_in_flight_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_visible_page_flights_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_transitions_early_input_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_post_zoom_close_early_input_enabled");
        FORCED_KEYS.add("x_android_performance_lean_flight_chrome_layers_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_skip_kept_screen_measure_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_post_zoom_hw_layer_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_bounded_flight_layers_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_lazy_tile_layers_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_skip_root_lookahead_enabled");
        FORCED_KEYS.add("android_xlite_shared_element_lean_flights_keep_screen_enabled");
    }

    private SwipeVideoDismiss() {
    }

    /** True when this feature-switch key must read as enabled. */
    public static boolean isForced(String key) {
        return key != null && FORCED_KEYS.contains(key);
    }
}
