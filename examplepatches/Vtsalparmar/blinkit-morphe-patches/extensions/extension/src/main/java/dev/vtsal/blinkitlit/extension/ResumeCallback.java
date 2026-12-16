package dev.vtsal.blinkitlit.extension;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

/** Only interested in resumed activities; no other lifecycle changes. */
abstract class ResumeCallback implements Application.ActivityLifecycleCallbacks {
    @Override public void onActivityCreated(Activity a, Bundle b) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) {}
}
