package app.aapam.extension.hotstar;

/**
 * Rewrites JioHotstar Android TV client identification headers to match the Android mobile client
 * on playback/content requests while preserving TV headers for login/UI endpoints.
 */
public final class HeaderSpoofHelper {

    private static final String MOBILE_PLATFORM = "android";
    private static final String MOBILE_APP_VERSION_CODE = "13332";

    private static final ThreadLocal<String> CURRENT_URL = new ThreadLocal<>();
    private static final ThreadLocal<Object> CURRENT_REQUEST = new ThreadLocal<>();
    private static volatile String lastDetailPagePath;
    private static volatile Class<?> unsupportedPlayerItemClass;
    private static volatile boolean debugLoggingEnabled = false;
    private static final int HTTP_LOG_LIMIT = 200;
    private static volatile int httpLogCount;

    public static boolean isDebugLoggingEnabled() {
        return debugLoggingEnabled || HotstarSettings.isDebugLogsEnabled();
    }

    private static void logDebug(String message) {
        if (isDebugLoggingEnabled()) {
            android.util.Log.d("HotstarNet", message);
        }
    }

    private HeaderSpoofHelper() {
    }

    public static void setCurrentChain(Object chain) {
        if (chain == null) {
            CURRENT_URL.remove();
            CURRENT_REQUEST.remove();
            return;
        }
        try {
            Object req = chain.getClass().getMethod("request").invoke(chain);
            CURRENT_REQUEST.set(req);
            HotstarAccounts.captureIdentityFromHttp(req, null);
            Object url = req.getClass().getMethod("url").invoke(req);
            String urlStr = url != null ? url.toString() : null;
            CURRENT_URL.set(urlStr);
            if (urlStr != null) {
                int detailIdx = urlStr.indexOf("/v2/pages/detail");
                if (detailIdx >= 0) {
                    String path = urlStr.substring(detailIdx);
                    int capIdx = path.indexOf("&client_capabilities=");
                    if (capIdx >= 0) {
                        path = path.substring(0, capIdx);
                    }
                    lastDetailPagePath = path;
                }
            }
        } catch (Throwable ignored) {
            CURRENT_URL.remove();
            CURRENT_REQUEST.remove();
        }
    }

    private static boolean shouldSpoofCurrentUrl() {
        if (!HotstarSettings.isSpoofMobileClientEnabled()) {
            return false;
        }
        String url = CURRENT_URL.get();
        if (url == null) {
            return true;
        }
        if (url.contains("/v2/start")
            || url.contains("/v2/config")
            || url.contains("/string-store/")
            || url.contains("/login")
            || url.contains("/identity")
            || url.contains("/auth")
            || url.contains("/qr")
            || url.contains("/otp")
            || url.contains("/onboarding")) {
            return false;
        }
        if (url.contains("/v2/pages/")) {
            return url.contains("/v2/pages/watch")
                || url.contains("page_enum=watch");
        }
        return true;
    }

    public static String spoofHeaderValue(String name, String value) {
        if (name == null || value == null || !shouldSpoofCurrentUrl()) {
            return value;
        }
        if ("X-HS-Platform".equalsIgnoreCase(name)) {
            return MOBILE_PLATFORM;
        }
        if ("X-HS-App".equalsIgnoreCase(name)) {
            return MOBILE_APP_VERSION_CODE;
        }
        if ("X-HS-Client".equalsIgnoreCase(name)) {
            return value
                .replace("platform:androidtv", "platform:android")
                .replace("platform:firetv", "platform:android")
                .replace(";os:dplush;", ";os:Android;");
        }
        if ("User-Agent".equalsIgnoreCase(name) && value.contains(" (Android/")) {
            return value.replaceFirst("\\.\\d+ \\(Android/", "." + MOBILE_APP_VERSION_CODE + " (Android/");
        }
        return value;
    }

    public static void clearCurrentUrl(Object response) {
        try {
            String url = CURRENT_URL.get();
            Object req = CURRENT_REQUEST.get();
            if (response != null) {
                Object finalReq = null;
                try {
                    finalReq = response.getClass().getMethod("request").invoke(response);
                } catch (Throwable ignored) {
                }
                HotstarAccounts.captureIdentityFromHttp(finalReq != null ? finalReq : req, response);
            }
            if (response != null && url != null) {
                int code = (Integer) response.getClass().getMethod("code").invoke(response);
                if (isDebugLoggingEnabled() && httpLogCount++ < HTTP_LOG_LIMIT) {
                    // Diagnostic for account switching: which call changes the session. Never logs token values.
                    int q = url.indexOf('?');
                    logDebug("[HTTP] " + code + " " + (q >= 0 ? url.substring(0, q) : url)
                        + " reqToken=" + HotstarAccounts.describeToken(req)
                        + " respToken=" + HotstarAccounts.describeToken(response));
                }
                if (url.contains("/v2/pages/") || code >= 400) {
                    logDebug((shouldSpoofCurrentUrl() ? "SPOOF " : "PASS  ") + code + " " + url);
                }
                if (url.contains("/v2/pages/detail")) {
                    logDebug("DETAIL PAGE " + url);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            CURRENT_URL.remove();
            CURRENT_REQUEST.remove();
        }
    }

    public static void setUnsupportedPlayerItemClass(Class<?> itemClass) {
        unsupportedPlayerItemClass = itemClass;
    }

    public static java.util.List<?> filterUnsupportedPlayerItems(Object adapter, java.util.List<?> items) {
        if (!HotstarSettings.isSpoofMobileClientEnabled()) {
            return items;
        }
        Class<?> excluded = unsupportedPlayerItemClass;
        if (items == null || excluded == null) {
            return items;
        }
        boolean isTopBar = isTopBarAdapter(adapter);
        java.util.ArrayList<Object> filtered = new java.util.ArrayList<>(items.size() + 1);
        boolean hasSettingsItem = false;
        for (Object item : items) {
            if (excluded.isInstance(item)) {
                if (!isTopBar && hasNonEmptyCollectionField(item, excluded)) {
                    filtered.add(item);
                    hasSettingsItem = true;
                }
            } else {
                filtered.add(item);
            }
        }
        if (!isTopBar && !hasSettingsItem) {
            Object settingsItem = createTvSettingsItem(excluded);
            if (settingsItem != null) {
                filtered.add(settingsItem);
            }
        }
        return filtered;
    }

    private static boolean isTopBarAdapter(Object adapter) {
        if (adapter == null) {
            return true;
        }
        try {
            for (java.lang.reflect.Field field : adapter.getClass().getDeclaredFields()) {
                if (field.getType() == boolean.class) {
                    field.setAccessible(true);
                    return field.getBoolean(adapter);
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean hasNonEmptyCollectionField(Object item, Class<?> itemClass) {
        try {
            for (java.lang.reflect.Field field : itemClass.getDeclaredFields()) {
                if (java.util.Collection.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object val = field.get(item);
                    if (val instanceof java.util.Collection<?> && !((java.util.Collection<?>) val).isEmpty()) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object createTvSettingsItem(Class<?> itemClass) {
        try {
            Class<? extends Enum> typeClass = (Class<? extends Enum>) Class.forName(
                "com.hotstar.bff.models.feature.player.BffPlayerSettingsType"
            );
            java.util.ArrayList<Object> types = new java.util.ArrayList<>(2);
            for (String name : new String[]{"AUDIO_LANGUAGE", "SUBTITLE"}) {
                try {
                    types.add(Enum.valueOf(typeClass, name));
                } catch (IllegalArgumentException ignored) {
                }
            }
            if (types.isEmpty()) {
                return null;
            }
            for (java.lang.reflect.Constructor<?> ctor : itemClass.getConstructors()) {
                Class<?>[] p = ctor.getParameterTypes();
                if (p.length == 5
                    && p[0] == String.class
                    && p[1] == String.class
                    && p[2] == String.class
                    && java.util.List.class.isAssignableFrom(p[3])
                    && p[4] == boolean.class) {
                    return ctor.newInstance("Audio & Subtitles", "", "icon-settings", types, false);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isTvOnlyPaywallActions(java.util.List<?> actions) {
        if (actions == null || actions.isEmpty()) {
            return false;
        }
        try {
            Class<?> navActionClass = Class.forName("com.hotstar.bff.models.common.BffPageNavigationAction");
            boolean isPaywall = false;
            boolean hasHollywoodTag = false;
            for (Object action : actions) {
                if (!navActionClass.isInstance(action)) {
                    continue;
                }
                for (java.lang.reflect.Field f : navActionClass.getDeclaredFields()) {
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        Object val = f.get(action);
                        if (val instanceof String) {
                            String s = ((String) val).toLowerCase(java.util.Locale.US);
                            if (s.contains("paywall") || s.contains("subscribe") || s.contains("upgrade")) {
                                isPaywall = true;
                            }
                            if (s.contains("hollywood")) {
                                hasHollywoodTag = true;
                            }
                        }
                    }
                }
            }
            return isPaywall && !hasHollywoodTag;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String extractWatchPathFromActions(java.util.List<?> actions) {
        if (actions == null) {
            return null;
        }
        try {
            Class<?> navActionClass = Class.forName("com.hotstar.bff.models.common.BffPageNavigationAction");
            for (Object action : actions) {
                if (!navActionClass.isInstance(action)) {
                    continue;
                }
                for (java.lang.reflect.Field field : navActionClass.getDeclaredFields()) {
                    if (field.getType() != String.class) {
                        continue;
                    }
                    field.setAccessible(true);
                    Object value = field.get(action);
                    if (value instanceof String) {
                        String path = (String) value;
                        if (path.contains("/v2/pages/watch") && path.contains("content_id=")) {
                            return path;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static java.util.List<?> extractActionsFromButton(Object buttonObj) {
        if (buttonObj == null) {
            return null;
        }
        try {
            Class<?> bffActionsClass = Class.forName("com.hotstar.bff.models.common.BffActions");
            for (java.lang.reflect.Field f : buttonObj.getClass().getDeclaredFields()) {
                if (bffActionsClass.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object bffActions = f.get(buttonObj);
                    if (bffActions != null) {
                        for (java.lang.reflect.Field af : bffActionsClass.getDeclaredFields()) {
                            if (java.util.List.class.isAssignableFrom(af.getType())) {
                                af.setAccessible(true);
                                Object list = af.get(bffActions);
                                if (list instanceof java.util.List<?>) {
                                    return (java.util.List<?>) list;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static java.util.List<?> rewriteDetailCtaActions(java.util.List<?> actions) {
        if (!HotstarSettings.isSpoofMobileClientEnabled() || actions == null || actions.isEmpty()) {
            return actions;
        }
        String watchPath = extractWatchPathFromActions(actions);
        if (watchPath == null && lastDetailPagePath != null
            && !lastDetailPagePath.contains("content_type%3Dshow")
            && !lastDetailPagePath.contains("content_type=show")) {
            watchPath = lastDetailPagePath.replace("/v2/pages/detail", "/v2/pages/watch");
        }
        if (watchPath == null) {
            return actions;
        }
        if (!isTvOnlyPaywallActions(actions)) {
            return actions;
        }
        try {
            Class<?> navActionClass = Class.forName("com.hotstar.bff.models.common.BffPageNavigationAction");
            Object watchParams = createWatchParams();
            int flags = watchParams != null ? 0x0c : 0x1c;
            for (java.lang.reflect.Constructor<?> ctor : navActionClass.getConstructors()) {
                Class<?>[] p = ctor.getParameterTypes();
                if (p.length == 4
                    && p[0] == String.class
                    && p[1] == String.class
                    && p[3] == int.class) {
                    logDebug("REWRITE CTA -> " + watchPath);
                    Object watchAction = ctor.newInstance("WatchPage", watchPath, watchParams, flags);
                    return java.util.Collections.singletonList(watchAction);
                }
            }
        } catch (Throwable ignored) {
        }
        return actions;
    }

    public static String rewriteDetailCtaLabel(Object buttonObj, String label) {
        if (label == null || !HotstarSettings.isSpoofMobileClientEnabled()) {
            return label;
        }
        String lower = label.toLowerCase(java.util.Locale.US);
        if (!lower.contains("upgrade") && !lower.contains("subscribe")) {
            return label;
        }
        if (!isTvOnlyPaywallActions(extractActionsFromButton(buttonObj))) {
            return label;
        }
        String detailPath = lastDetailPagePath;
        if (detailPath != null
            && (detailPath.contains("content_type%3Dshow") || detailPath.contains("content_type=show"))) {
            return "Watch Latest";
        }
        return "Watch Now";
    }

    private static Object createWatchParams() {
        try {
            Class<?> paramsClass = Class.forName("com.hotstar.bff.models.common.BffWatchParams");
            for (java.lang.reflect.Constructor<?> ctor : paramsClass.getConstructors()) {
                Class<?>[] p = ctor.getParameterTypes();
                if (p.length == 7
                    && p[1] == boolean.class
                    && p[2] == Boolean.class
                    && p[3] == Integer.class
                    && p[4] == Integer.class
                    && p[5] == boolean.class
                    && p[6] == int.class) {
                    return ctor.newInstance(null, true, null, null, null, false, 0x30);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
