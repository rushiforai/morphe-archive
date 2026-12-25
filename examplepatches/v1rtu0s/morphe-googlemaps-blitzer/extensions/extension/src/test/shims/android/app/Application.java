package android.app;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import java.util.ArrayList;
import java.util.List;

/**
 * JVM Application shim supporting ActivityLifecycleCallbacks without Stub! constructors.
 */
public class Application extends ContextWrapper {
    public interface ActivityLifecycleCallbacks {
        void onActivityCreated(Activity activity, Bundle savedInstanceState);
        void onActivityStarted(Activity activity);
        void onActivityResumed(Activity activity);
        void onActivityPaused(Activity activity);
        void onActivityStopped(Activity activity);
        void onActivitySaveInstanceState(Activity activity, Bundle outState);
        void onActivityDestroyed(Activity activity);
    }

    private final List<ActivityLifecycleCallbacks> lifecycleCallbacks = new ArrayList<>();

    public Application() {
        super(null);
    }

    public Application(Context base) {
        super(base);
    }

    @Override
    public Context getApplicationContext() {
        return this;
    }

    public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
        if (callback != null) {
            synchronized (lifecycleCallbacks) {
                lifecycleCallbacks.add(callback);
            }
        }
    }

    public void unregisterActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
        if (callback != null) {
            synchronized (lifecycleCallbacks) {
                lifecycleCallbacks.remove(callback);
            }
        }
    }
}
