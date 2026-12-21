package app.detox.extension;

import android.app.Application;

/**
 * Fallback {@link Application} subclass used only when the target app's manifest
 * does not declare a custom android:name attribute on &lt;application&gt;.
 */
@SuppressWarnings("unused")
public final class DetoxApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        LaunchDelay.install(this);
    }
}
