package app.morphe.extension.youtube.addon;

import android.view.View;

import java.util.function.Consumer;
import java.util.function.LongConsumer;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.youtube.shared.VideoState;

public final class AddOnApi {
    public static void addPlayerOverlayButtonsListener(Consumer<View> listener) {
    }

    public static void addNewVideoStartedListener(Runnable listener) {
    }

    public static void addVideoIdListener(Consumer<String> listener) {
    }

    public static void addVideoStateListener(Consumer<VideoState> listener) {
    }

    public static void addVideoTimeListener(LongConsumer listener) {
    }
}
