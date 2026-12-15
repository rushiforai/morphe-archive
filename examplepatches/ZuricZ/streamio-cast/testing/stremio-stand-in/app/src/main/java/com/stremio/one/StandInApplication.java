package com.stremio.one;

import android.app.Application;
import android.util.Log;

/** Like Stremio's MainApplication: named in the manifest, so the patch can find it. */
public class StandInApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Log.i("StandIn", "Application created");
    }
}
