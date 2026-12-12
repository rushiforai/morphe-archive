package android.app;

import android.content.Context;

public class Activity extends Context {
    public Activity() {
        super(new java.io.File(System.getProperty("java.io.tmpdir"), "morphe-activity-root"),
                new java.io.File(System.getProperty("java.io.tmpdir"), "morphe-activity-assets"));
    }

    public void recreate() {}
}
