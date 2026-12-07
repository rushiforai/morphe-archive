package com.soundcloud.android.foundation.navigation;

import java.util.List;

/** Compile-only stub for SoundCloud's bottom bar NavigationModel. */
public class NavigationModel {
    public List<Target> getItems() {
        return null;
    }

    public abstract static class Target {
        public abstract int getIcon();

        public abstract int getName();
    }
}
