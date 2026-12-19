package app.larptok.extension;

import java.lang.reflect.Method;

/**
 * The signed-in account's uid, read from TikTok's account service:
 * ServiceManager.get().getService(IAccountUserService.class), then isLogin() and getCurUserId().
 * The lookups are cached; the uid itself is read on every call, so an account switch is seen.
 */
public final class OwnUser {
    private static final String SERVICE_MANAGER = "com.ss.android.ugc.aweme.framework.services.ServiceManager";
    private static final String ACCOUNT_SERVICE = "com.ss.android.ugc.aweme.IAccountUserService";

    private static volatile Object service;
    private static volatile Method isLogin;
    private static volatile Method curUserId;
    private static volatile boolean warned;

    private OwnUser() {
    }

    /** The signed-in uid, or null when signed out or the service can't be reached. */
    public static String id() {
        try {
            Object account = service();
            if (account == null) return null;
            if (!Boolean.TRUE.equals(isLogin.invoke(account))) return null;
            Object uid = curUserId.invoke(account);
            return uid instanceof String && !((String) uid).isEmpty() && !"0".equals(uid) ? (String) uid : null;
        } catch (Throwable t) {
            warnOnce(t);
            return null;
        }
    }

    private static Object service() throws Exception {
        Object cached = service;
        if (cached != null) return cached;
        synchronized (OwnUser.class) {
            if (service != null) return service;
            Class<?> manager = Class.forName(SERVICE_MANAGER);
            Class<?> type = Class.forName(ACCOUNT_SERVICE);
            Object instance = manager.getMethod("get").invoke(null);
            Object account = manager.getMethod("getService", Class.class).invoke(instance, type);
            if (account == null) return null;
            isLogin = type.getMethod("isLogin");
            curUserId = type.getMethod("getCurUserId");
            service = account;
            return account;
        }
    }

    private static void warnOnce(Throwable t) {
        if (warned) return;
        warned = true;
        LarptokLog.w("Could not read the signed-in account: " + t);
    }
}
