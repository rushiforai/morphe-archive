package app.purepatches.extension;

import java.lang.reflect.Array;

public final class FacebookLogin {
    private FacebookLogin() {
    }

    public static Object loginBehavior() {
        int index = Prefs.facebook() ? 3 : 0;
        try {
            Class<?> behavior = Class.forName("com.facebook.login.LoginBehavior");
            Object values = behavior.getMethod("valuesCustom").invoke(null);
            return Array.get(values, index);
        } catch (Throwable ignored) {
        }
        try {
            Class<?> behavior = Class.forName("com.facebook.login.LoginBehavior");
            Object values = behavior.getMethod("values").invoke(null);
            return Array.get(values, index);
        } catch (Throwable ignored) {
        }
        return null;
    }
}
