package app.morphe.extension.tiktok.stickers;

import android.util.Log;

import java.lang.reflect.Method;

/** Reads the logged-in TikTok account through the app's own service holder. */
final class StickerAccount {
    private static final String TAG = "MorpheStickers";

    private StickerAccount() {}

    static String currentUid() {
        try {
            Class<?> holder = Class.forName("X.07LV");
            Method getService = holder.getDeclaredMethod("LIZ");
            getService.setAccessible(true);
            Object account = getService.invoke(null);
            if (account == null) return null;

            Object login = call(account, "isLogin");
            if (login instanceof Boolean && !((Boolean) login)) return null;

            Object uid = call(account, "getCurUserId");
            if (uid instanceof String) {
                String value = ((String) uid).trim();
                return value.isEmpty() ? null : value;
            }
            return null;
        } catch (Throwable throwable) {
            Log.w(TAG, "Unable to read TikTok account state: " + throwable.getClass().getSimpleName());
            return null;
        }
    }

    static String requireUid() throws StickerException {
        String uid = currentUid();
        if (uid == null) throw new StickerException("Log in to TikTok to transfer stickers.");
        return uid;
    }

    private static Object call(Object target, String name) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
                // Check the next supertype.
            }
        }
        // Interfaces are not walked above; fall back to public lookup.
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }
}
