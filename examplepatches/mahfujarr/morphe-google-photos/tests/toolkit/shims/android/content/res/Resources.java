package android.content.res;

import android.util.TypedValue;

public class Resources {
    public static class Theme {
        public boolean resolveAttribute(int resid, TypedValue outValue, boolean resolveRefs) {
            return false;
        }
    }

    public int getIdentifier(String name, String defType, String defPackage) {
        return 0;
    }

    public int getColor(int id, Theme theme) {
        return 0;
    }
}
