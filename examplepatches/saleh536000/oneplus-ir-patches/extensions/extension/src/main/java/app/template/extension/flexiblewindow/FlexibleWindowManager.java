package com.oplus.flexiblewindow;

import android.app.Activity;

public class FlexibleWindowManager {
    public static FlexibleWindowManager getInstance() {
        return new FlexibleWindowManager();
    }

    public int getFlexibleWindowState(Activity activity) {
        return 0;
    }
}
