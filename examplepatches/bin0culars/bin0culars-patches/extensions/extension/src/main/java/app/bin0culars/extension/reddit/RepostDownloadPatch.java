package app.bin0culars.extension.reddit;

import android.content.Context;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.WeakHashMap;

public final class RepostDownloadPatch {

    private static final String SETTING_KEY = "repost_button_download";
    private static final Map<Object, WeakReference<Object>> PROXY_CACHE = new WeakHashMap<>();

    private static volatile boolean initDone;
    private static volatile boolean initOk;
    private static volatile boolean pendingDownload;
    private static volatile String downloadLabel;
    private static volatile Field fContinuationThis0;

    private static Class<?> function0Class;
    private static Method function0Invoke;
    private static Constructor<?> actionCtor;
    private static Field fContentDescription;
    private static Field fModifier;
    private static Field fOnClick;

    private RepostDownloadPatch() {}

    public static Object downloadAction(Object repost, Object share) {
        if (repost == null || share == null || !BinocularsMods.isEnabled(SETTING_KEY)) {
            return repost;
        }
        try {
            if (!ensureInit(repost.getClass())) {
                return repost;
            }
            Object repostOnClick = fOnClick.get(repost);
            if (repostOnClick != null
                    && Proxy.isProxyClass(repostOnClick.getClass())
                    && Proxy.getInvocationHandler(repostOnClick) instanceof ShareClickHandler) {
                return repost;
            }
            Object shareOnClick = fOnClick.get(share);
            if (shareOnClick == null) {
                return repost;
            }
            String contentDescription = getDownloadContentDescription(repost);
            Object modifier = fModifier.get(repost);
            Object proxy = getOrCreateProxy(shareOnClick);
            return actionCtor.newInstance(
                    contentDescription,
                    null,
                    modifier,
                    Boolean.TRUE,
                    proxy,
                    0L,
                    0);
        } catch (Throwable ignored) {
            return repost;
        }
    }

    public static Object repostIcon(Object icon) {
        if (!BinocularsMods.isEnabled(SETTING_KEY)) {
            return icon;
        }
        Object dlIcon = downloadIcon();
        return dlIcon != null ? dlIcon : icon;
    }

    public static void onShareSheetLinkLoaded(Object continuation) {
        if (!pendingDownload) {
            return;
        }
        pendingDownload = false;
        if (continuation == null) {
            return;
        }
        try {
            Field field = fContinuationThis0;
            if (field == null) {
                field = continuation.getClass().getDeclaredField("this$0");
                field.setAccessible(true);
                fContinuationThis0 = field;
            }
            Object eventHandler = field.get(continuation);
            if (eventHandler != null) {
                launchDownload(eventHandler);
            }
        } catch (Throwable ignored) {
            pendingDownload = false;
        }
    }

    private static synchronized boolean ensureInit(Class<?> actionClass) {
        if (initDone) {
            return initOk;
        }
        initDone = true;
        try {
            Class<?> fn0Class = Class.forName("kotlin.jvm.functions.Function0");
            Method invokeMethod = fn0Class.getMethod("invoke");

            Constructor<?> ctor7 = null;
            for (Constructor<?> c : actionClass.getDeclaredConstructors()) {
                if (c.getParameterTypes().length == 7) {
                    ctor7 = c;
                    break;
                }
            }
            if (ctor7 == null) {
                return false;
            }
            ctor7.setAccessible(true);

            Class<?>[] paramTypes = ctor7.getParameterTypes();
            Class<?> modifierType = paramTypes[2];

            Field contentDescField = null;
            Field modifierField = null;
            Field onClickField = null;
            for (Field f : actionClass.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                Class<?> type = f.getType();
                if (type == String.class && contentDescField == null) {
                    contentDescField = f;
                } else if (type == modifierType && modifierField == null) {
                    modifierField = f;
                } else if (type == fn0Class && onClickField == null) {
                    onClickField = f;
                }
            }
            if (contentDescField == null || modifierField == null || onClickField == null) {
                return false;
            }
            contentDescField.setAccessible(true);
            modifierField.setAccessible(true);
            onClickField.setAccessible(true);

            function0Class = fn0Class;
            function0Invoke = invokeMethod;
            actionCtor = ctor7;
            fContentDescription = contentDescField;
            fModifier = modifierField;
            fOnClick = onClickField;
            initOk = true;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String getDownloadContentDescription(Object repost) {
        String cached = downloadLabel;
        if (cached != null) {
            return cached;
        }
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (context != null) {
                int resId = context.getResources().getIdentifier(
                        "action_download", "string", context.getPackageName());
                if (resId != 0) {
                    String text = context.getString(resId);
                    if (text != null && !text.isEmpty()) {
                        downloadLabel = text;
                        return text;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Object desc = fContentDescription.get(repost);
            return desc instanceof String ? (String) desc : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object getOrCreateProxy(Object shareOnClick) {
        synchronized (PROXY_CACHE) {
            WeakReference<Object> ref = PROXY_CACHE.get(shareOnClick);
            Object existing = ref != null ? ref.get() : null;
            if (existing != null) {
                return existing;
            }
            Object proxy = Proxy.newProxyInstance(
                    function0Class.getClassLoader(),
                    new Class<?>[]{function0Class},
                    new ShareClickHandler(shareOnClick));
            // Weak value avoids retaining the key via ShareClickHandler.shareOnClick.
            PROXY_CACHE.put(shareOnClick, new WeakReference<>(proxy));
            return proxy;
        }
    }

    private static final class ShareClickHandler implements InvocationHandler {
        private final Object shareOnClick;

        ShareClickHandler(Object shareOnClick) {
            this.shareOnClick = shareOnClick;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            int argCount = args == null ? 0 : args.length;
            if ("equals".equals(name) && argCount == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name) && argCount == 0) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name) && argCount == 0) {
                return "RepostDownloadProxy@" + Integer.toHexString(System.identityHashCode(proxy));
            }
            if ("invoke".equals(name) && argCount == 0) {
                pendingDownload = true;
                try {
                    return function0Invoke.invoke(shareOnClick);
                } catch (InvocationTargetException e) {
                    throw e.getTargetException();
                }
            }
            try {
                return method.invoke(shareOnClick, args);
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            }
        }
    }

    private static Object downloadIcon() {
        // Modified during patching.
        return null;
    }

    private static void launchDownload(Object eventHandler) {
        // Modified during patching.
    }
}
