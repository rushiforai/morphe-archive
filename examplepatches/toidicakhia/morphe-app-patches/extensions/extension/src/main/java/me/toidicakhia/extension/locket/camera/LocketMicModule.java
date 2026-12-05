package me.toidicakhia.extension.locket.camera;

import com.facebook.react.bridge.NativeModule;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * React Native bridge for the camera-screen microphone button.
 *
 * <p>The button is a normal React component; this module publishes the Locket
 * Extra mic preference for the initial button state and writes the current
 * state for the next recording.
 */
public final class LocketMicModule extends ReactContextBaseJavaModule {

    public LocketMicModule(ReactApplicationContext context) {
        super(context);
        LocketSettings.init(context);
    }

    /** Adds the module to Locket's existing React package. */
    public static void install(List<NativeModule> modules, ReactApplicationContext context) {
        modules.add(new LocketMicModule(context));
    }

    @Override
    public String getName() {
        return "LocketMic";
    }

    /** Publishes the stored value synchronously for the initial button state. */
    @Override
    public Map<String, Object> getConstants() {
        LocketSettings.init(getReactApplicationContext());
        return Collections.singletonMap(
            "enabled",
            LocketSettings.isMicrophoneEnabled()
        );
    }

    @ReactMethod
    public void setEnabled(boolean enabled) {
        ReactApplicationContext context = getReactApplicationContext();
        LocketSettings.init(context);
        LocketSettings.setMicrophoneEnabled(context, enabled);
        if (enabled) {
            LocketMicrophone.requestIfNeeded(context.getCurrentActivity());
        }
    }
}
