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
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.functions.Function0;

public final class QuickButtonsPatch {

    interface FeedActionCallback {
        void onResult(boolean done, Object continuation);
    }

    private static final String KEY_SLOT_1 = "quick_button_1";
    private static final String KEY_SLOT_2 = "quick_button_2";
    private static final String LEGACY_KEY = "repost_button_download";

    private static final String CHOICE_NONE = "none";
    private static final String CHOICE_REPOST = "repost";
    private static final String CHOICE_SHARE = "share";
    private static final String CHOICE_DOWNLOAD = "download";
    private static final String CHOICE_COPY_LINK = "copy_link";
    private static final String CHOICE_COPY_TEXT = "copy_text";
    private static final String CHOICE_AWARD = "award";

    private static final Map<Object, Map<String, WeakReference<Object>>> PROXY_CACHE = new WeakHashMap<>();
    private static final Map<Object, WeakReference<Object>> FORWARD_PROXY_CACHE = new WeakHashMap<>();
    private static final Map<Object, Object> ORIGINAL_ACTIONS = new WeakHashMap<>();
    private static final Map<String, String> STRING_CACHE = new ConcurrentHashMap<>();

    private static volatile boolean migrated;
    private static volatile boolean initDone;
    private static volatile boolean initOk;
    private static volatile boolean iconInitDone;
    private static volatile boolean iconInitOk;
    private static volatile String pendingAction;
    private static volatile String pendingFeedAction;
    private static volatile FeedActionCallback pendingFeedCallback;
    private static volatile Field fContinuationThis0;
    private static volatile WeakReference<Object> shareSheetViewModelRef;
    private static volatile Object originalShare;
    private static volatile Object stockRepostIcon;
    private static volatile Object stockShareIcon;

    private static Class<?> function0Class;
    private static Method function0Invoke;
    private static Constructor<?> actionCtor;
    private static Field fContentDescription;
    private static Field fLabel;
    private static Field fModifier;
    private static Field fEnabled;
    private static Field fOnClick;
    private static Field fLongVal;
    private static Field fIntVal;

    private static Method iconEnumValueOf;
    private static Method iconEnumGetIcon;
    private static Method function2Invoke;
    private static volatile Method mOnEvent;
    private static volatile Constructor<?> actionItemCtor;

    private QuickButtonsPatch() {}

    public static Object secondSlot(Object repost, Object share) {
        originalShare = share;
        if (isOurAction(share)) {
            return share;
        }
        return build(choice(KEY_SLOT_2), share, repost, share, false);
    }

    public static Object firstSlot(Object repost, Object newShare) {
        Object share = originalShare;
        originalShare = null;
        if (isOurAction(repost)) {
            return repost;
        }
        return build(choice(KEY_SLOT_1), repost, repost, share, true);
    }

    public static Object firstSlotIcon(Object icon, Object composer) {
        if (icon != null) {
            stockRepostIcon = icon;
        }
        return resolveSlotIcon(choice(KEY_SLOT_1), CHOICE_REPOST, icon, composer);
    }

    public static Object secondSlotIcon(Object icon, Object composer) {
        if (icon != null) {
            stockShareIcon = icon;
        }
        return resolveSlotIcon(choice(KEY_SLOT_2), CHOICE_SHARE, icon, composer);
    }

    public static void onShareSheetViewModel(Object vm) {
        if (vm != null) {
            shareSheetViewModelRef = new WeakReference<>(vm);
        }
    }

    public static void onShareSheetLinkLoaded(Object continuation) {
        String action = pendingAction;
        if (action == null) {
            return;
        }
        pendingAction = null;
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
            if (eventHandler == null) {
                return;
            }
            if (CHOICE_DOWNLOAD.equals(action)) {
                launchDownload(eventHandler);
                return;
            }
            dispatchSheetAction(eventHandler, action);
        } catch (Throwable ignored) {
        }
    }

    static boolean runFeedAction(Object longClick, String action, FeedActionCallback callback) {
        if (longClick == null || action == null) {
            return false;
        }
        pendingFeedAction = action;
        pendingFeedCallback = callback;
        try {
            ((Function0<?>) longClick).invoke();
            return true;
        } catch (Throwable ignored) {
            pendingFeedAction = null;
            pendingFeedCallback = null;
            return false;
        }
    }

    public static boolean onFeedOverflowReady(Object continuation) {
        String action = pendingFeedAction;
        FeedActionCallback callback = pendingFeedCallback;
        pendingFeedAction = null;
        pendingFeedCallback = null;
        if (action == null) {
            return false;
        }
        boolean done = QuickButtonsOverflow.onFeedOverflowReady(continuation, action);
        if (callback != null) {
            try {
                callback.onResult(done, continuation);
            } catch (Throwable ignored) {
            }
        }
        return done;
    }

    static boolean isHidePending() {
        return "hide".equals(pendingFeedAction);
    }

    static Object getDetailLink(Object viewModel) {
        return detailLink(viewModel);
    }

    private static String choice(String key) {
        if (!migrated) {
            synchronized (QuickButtonsPatch.class) {
                if (!migrated) {
                    if (BinocularsMods.getStoredString(KEY_SLOT_1, null) == null
                            && BinocularsMods.getStoredBoolean(LEGACY_KEY, false)) {
                        BinocularsMods.putStoredString(KEY_SLOT_1, CHOICE_DOWNLOAD);
                    }
                    migrated = true;
                }
            }
        }
        return BinocularsMods.getChoice(key);
    }

    private static Object build(
            String choice,
            Object stock,
            Object repost,
            Object share,
            boolean isFirstSlot) {
        try {
            if (CHOICE_NONE.equals(choice)) {
                return null;
            }
            if (CHOICE_REPOST.equals(choice)) {
                return isFirstSlot ? repost : buildForwardCopy(unwrapOriginal(repost));
            }
            if (CHOICE_SHARE.equals(choice)) {
                return isFirstSlot ? buildForwardCopy(unwrapOriginal(share)) : share;
            }
            String resName = stringResourceName(choice);
            if (resName == null) {
                return stock;
            }
            boolean overflowChoice = QuickButtonsOverflow.isOverflowChoice(choice);
            Object sourceShare = unwrapOriginal(share);
            Object sourceAction = overflowChoice
                    ? (repost != null ? unwrapOriginal(repost) : sourceShare)
                    : sourceShare;
            if (sourceAction == null) {
                return null;
            }
            if (!ensureInit(sourceAction.getClass())) {
                return stock;
            }
            Object stockOnClick = fOnClick.get(sourceAction);
            if (overflowChoice && stockOnClick == null && sourceShare != null && sourceShare != sourceAction) {
                sourceAction = sourceShare;
                stockOnClick = fOnClick.get(sourceShare);
            }
            if (stockOnClick == null) {
                return overflowChoice ? null : stock;
            }
            if (isOurProxy(stockOnClick)) {
                return stock;
            }
            Object source = stock != null ? stock : sourceAction;
            String contentDescription = getRedditString(resName);
            if (contentDescription == null) {
                Object desc = fContentDescription.get(source);
                contentDescription = desc instanceof String ? (String) desc : null;
            }
            Object modifier = fModifier.get(source);
            Object proxy = getOrCreateProxy(stockOnClick, choice);
            Object built = actionCtor.newInstance(
                    contentDescription,
                    null,
                    modifier,
                    Boolean.TRUE,
                    proxy,
                    0L,
                    0);
            recordOriginal(built, sourceAction);
            return built;
        } catch (Throwable ignored) {
            return stock;
        }
    }

    private static Object buildForwardCopy(Object source) throws Throwable {
        if (source == null) {
            return null;
        }
        if (!ensureInit(source.getClass())) {
            return source;
        }
        Object stockOnClick = fOnClick.get(source);
        if (stockOnClick == null || isOurProxy(stockOnClick)) {
            return source;
        }
        Object contentDesc = fContentDescription.get(source);
        Object label = fLabel != null ? fLabel.get(source) : null;
        Object modifier = fModifier.get(source);
        Object enabled = fEnabled != null ? fEnabled.get(source) : Boolean.TRUE;
        Object longVal = fLongVal != null ? fLongVal.get(source) : 0L;
        Object intVal = fIntVal != null ? fIntVal.get(source) : 0;
        Object forwardProxy = getOrCreateForwardProxy(stockOnClick);
        Object copy = actionCtor.newInstance(
                contentDesc,
                label,
                modifier,
                enabled,
                forwardProxy,
                longVal,
                intVal);
        recordOriginal(copy, source);
        return copy;
    }

    private static boolean isOurAction(Object action) {
        if (action == null) {
            return false;
        }
        try {
            if (!ensureInit(action.getClass())) {
                return false;
            }
            return isOurProxy(fOnClick.get(action));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isOurProxy(Object onClick) {
        if (onClick == null || !Proxy.isProxyClass(onClick.getClass())) {
            return false;
        }
        return Proxy.getInvocationHandler(onClick) instanceof BaseClickHandler;
    }

    private static Object unwrapOriginal(Object action) {
        if (action == null) {
            return null;
        }
        synchronized (ORIGINAL_ACTIONS) {
            Object current = action;
            for (int i = 0; i < 4; i++) {
                Object prev = ORIGINAL_ACTIONS.get(current);
                if (prev == null || prev == current) {
                    break;
                }
                current = prev;
            }
            return current;
        }
    }

    private static void recordOriginal(Object proxyAction, Object originalStock) {
        if (proxyAction == null || originalStock == null) {
            return;
        }
        synchronized (ORIGINAL_ACTIONS) {
            ORIGINAL_ACTIONS.put(proxyAction, originalStock);
        }
    }

    private static String stringResourceName(String choice) {
        if (CHOICE_DOWNLOAD.equals(choice)) {
            return "action_download";
        }
        if (CHOICE_COPY_LINK.equals(choice)) {
            return "label_copy_link_v2";
        }
        if (CHOICE_COPY_TEXT.equals(choice)) {
            return "label_copy_text";
        }
        if (CHOICE_AWARD.equals(choice)) {
            return "label_overflow_award_post";
        }
        return QuickButtonsOverflow.stringResourceName(choice);
    }

    private static Object resolveSlotIcon(
            String choice,
            String stockChoice,
            Object stockIcon,
            Object composer) {
        try {
            if (stockChoice.equals(choice) || CHOICE_NONE.equals(choice)) {
                return stockIcon;
            }
            if (CHOICE_REPOST.equals(choice)) {
                if (stockRepostIcon != null) {
                    return stockRepostIcon;
                }
                return getIconFromEnum("Crosspost", composer, stockIcon);
            }
            if (CHOICE_SHARE.equals(choice)) {
                if (stockShareIcon != null) {
                    return stockShareIcon;
                }
                return getIconFromEnum("Share", composer, stockIcon);
            }
            if (CHOICE_DOWNLOAD.equals(choice)) {
                return getIconFromEnum("Download", composer, stockIcon);
            }
            if (CHOICE_COPY_LINK.equals(choice)) {
                return getIconFromEnum("Link", composer, stockIcon);
            }
            if (CHOICE_COPY_TEXT.equals(choice)) {
                return getIconFromEnum("Duplicate", composer, stockIcon);
            }
            if (CHOICE_AWARD.equals(choice)) {
                return getIconFromEnum("Award", composer, stockIcon);
            }
            String overflowIcon = QuickButtonsOverflow.iconEnumName(choice);
            if (overflowIcon != null) {
                return getIconFromEnum(overflowIcon, composer, stockIcon);
            }
            return stockIcon;
        } catch (Throwable ignored) {
            return stockIcon;
        }
    }

    static Object getIconFromEnum(String enumName, Object composer, Object fallback) {
        if (composer == null || !ensureIconInit()) {
            return fallback;
        }
        try {
            Object enumConstant = iconEnumValueOf.invoke(null, enumName);
            if (enumConstant == null) {
                return fallback;
            }
            Object fn2 = iconEnumGetIcon.invoke(enumConstant);
            if (fn2 == null) {
                return fallback;
            }
            Object result = function2Invoke.invoke(fn2, composer, Integer.valueOf(0));
            return result != null ? result : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void dispatchSheetAction(Object eventHandler, String action) throws Throwable {
        WeakReference<Object> vmRef = shareSheetViewModelRef;
        Object vm = vmRef != null ? vmRef.get() : null;
        if (vm == null || !hasFieldWithValue(vm, eventHandler)) {
            return;
        }
        int id;
        if (CHOICE_COPY_LINK.equals(action)) {
            id = copyLinkId();
        } else if (CHOICE_COPY_TEXT.equals(action)) {
            id = copyTextId();
        } else if (CHOICE_AWARD.equals(action)) {
            id = awardId();
        } else {
            return;
        }
        String resName = stringResourceName(action);
        String label = resName != null ? getRedditString(resName) : null;
        if (label == null) {
            label = "";
        }
        Object item = sheetItem(id, label);
        if (item == null) {
            return;
        }
        Object event = clickEvent(item);
        if (event == null) {
            return;
        }
        getOnEventMethod(vm.getClass()).invoke(vm, event);
    }

    private static Object sheetItem(int id, String label) throws Throwable {
        Constructor<?> ctor = getActionItemCtor();
        if (ctor == null) {
            return null;
        }
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        boolean setFirstInt = false;
        boolean setFirstString = false;
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> type = paramTypes[i];
            if (type == int.class) {
                if (!setFirstInt) {
                    args[i] = Integer.valueOf(id);
                    setFirstInt = true;
                } else {
                    args[i] = Integer.valueOf(0);
                }
            } else if (type == boolean.class) {
                args[i] = Boolean.FALSE;
            } else if (type == String.class && !setFirstString) {
                args[i] = label;
                setFirstString = true;
            } else {
                args[i] = null;
            }
        }
        return ctor.newInstance(args);
    }

    private static Constructor<?> getActionItemCtor() throws ClassNotFoundException {
        Constructor<?> cached = actionItemCtor;
        if (cached != null) {
            return cached;
        }
        Class<?> cls = Class.forName("com.reddit.sharing.actions.ActionItem");
        Constructor<?> best = null;
        for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
            if (ctor.isSynthetic()) {
                continue;
            }
            if (best == null || ctor.getParameterTypes().length > best.getParameterTypes().length) {
                best = ctor;
            }
        }
        if (best != null) {
            best.setAccessible(true);
            actionItemCtor = best;
        }
        return best;
    }

    private static boolean hasFieldWithValue(Object target, Object expected) throws IllegalAccessException {
        for (Class<?> cls = target.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                if (f.get(target) == expected) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Method getOnEventMethod(Class<?> vmClass) throws NoSuchMethodException {
        Method cached = mOnEvent;
        if (cached != null) {
            return cached;
        }
        Method m;
        try {
            m = Class.forName("com.reddit.screen.presentation.CompositionViewModel")
                    .getMethod("onEvent", Object.class);
        } catch (Throwable ignored) {
            m = vmClass.getMethod("onEvent", Object.class);
        }
        m.setAccessible(true);
        mOnEvent = m;
        return m;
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
            Field labelField = null;
            Field modifierField = null;
            Field enabledField = null;
            Field onClickField = null;
            Field longField = null;
            Field intField = null;
            for (Field f : actionClass.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                Class<?> type = f.getType();
                if (type == String.class) {
                    if (contentDescField == null) {
                        contentDescField = f;
                    } else if (labelField == null) {
                        labelField = f;
                    }
                } else if (type == modifierType && modifierField == null) {
                    modifierField = f;
                } else if ((type == boolean.class || type == Boolean.class) && enabledField == null) {
                    enabledField = f;
                } else if (type == fn0Class && onClickField == null) {
                    onClickField = f;
                } else if ((type == long.class || type == Long.class) && longField == null) {
                    longField = f;
                } else if ((type == int.class || type == Integer.class) && intField == null) {
                    intField = f;
                }
            }
            if (contentDescField == null || modifierField == null || onClickField == null) {
                return false;
            }
            contentDescField.setAccessible(true);
            modifierField.setAccessible(true);
            onClickField.setAccessible(true);
            if (labelField != null) {
                labelField.setAccessible(true);
            }
            if (enabledField != null) {
                enabledField.setAccessible(true);
            }
            if (longField != null) {
                longField.setAccessible(true);
            }
            if (intField != null) {
                intField.setAccessible(true);
            }

            function0Class = fn0Class;
            function0Invoke = invokeMethod;
            actionCtor = ctor7;
            fContentDescription = contentDescField;
            fLabel = labelField;
            fModifier = modifierField;
            fEnabled = enabledField;
            fOnClick = onClickField;
            fLongVal = longField;
            fIntVal = intField;
            initOk = true;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static synchronized boolean ensureIconInit() {
        if (iconInitDone) {
            return iconInitOk;
        }
        iconInitDone = true;
        try {
            Class<?> enumCls = Class.forName("com.reddit.ui.compose.icons.IconEnum");
            Method valueOf = enumCls.getMethod("valueOf", String.class);
            Method getIcon = enumCls.getMethod("getIcon");
            Class<?> fn2Class = Class.forName("kotlin.jvm.functions.Function2");
            Method fn2Invoke = fn2Class.getMethod("invoke", Object.class, Object.class);
            iconEnumValueOf = valueOf;
            iconEnumGetIcon = getIcon;
            function2Invoke = fn2Invoke;
            iconInitOk = true;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static String getRedditString(String resName) {
        String cached = STRING_CACHE.get(resName);
        if (cached != null) {
            return cached;
        }
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (context != null) {
                int resId = context.getResources().getIdentifier(
                        resName, "string", context.getPackageName());
                if (resId != 0) {
                    String text = context.getString(resId);
                    if (text != null && !text.isEmpty()) {
                        STRING_CACHE.put(resName, text);
                        return text;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object getOrCreateProxy(Object shareOnClick, String action) {
        synchronized (PROXY_CACHE) {
            Map<String, WeakReference<Object>> byAction = PROXY_CACHE.get(shareOnClick);
            if (byAction == null) {
                byAction = new HashMap<>();
                PROXY_CACHE.put(shareOnClick, byAction);
            }
            WeakReference<Object> ref = byAction.get(action);
            Object existing = ref != null ? ref.get() : null;
            if (existing != null) {
                return existing;
            }
            InvocationHandler handler = QuickButtonsOverflow.isOverflowChoice(action)
                    ? new OverflowClickHandler(shareOnClick, action)
                    : new ShareClickHandler(shareOnClick, action);
            Object proxy = Proxy.newProxyInstance(
                    function0Class.getClassLoader(),
                    new Class<?>[]{function0Class},
                    handler);
            // Weak value avoids retaining the key via ShareClickHandler.shareOnClick.
            byAction.put(action, new WeakReference<>(proxy));
            return proxy;
        }
    }

    private static Object getOrCreateForwardProxy(Object stockOnClick) {
        synchronized (FORWARD_PROXY_CACHE) {
            WeakReference<Object> ref = FORWARD_PROXY_CACHE.get(stockOnClick);
            Object existing = ref != null ? ref.get() : null;
            if (existing != null) {
                return existing;
            }
            Object proxy = Proxy.newProxyInstance(
                    function0Class.getClassLoader(),
                    new Class<?>[]{function0Class},
                    new ForwardHandler(stockOnClick));
            // Weak value avoids retaining the key via ForwardHandler.stockOnClick.
            FORWARD_PROXY_CACHE.put(stockOnClick, new WeakReference<>(proxy));
            return proxy;
        }
    }

    private abstract static class BaseClickHandler implements InvocationHandler {
        final Object target;
        private final String tag;

        BaseClickHandler(Object target, String tag) {
            this.target = target;
            this.tag = tag;
        }

        abstract Object onInvoke() throws Throwable;

        @Override
        public final Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            int argCount = args == null ? 0 : args.length;
            if ("equals".equals(name) && argCount == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name) && argCount == 0) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name) && argCount == 0) {
                return tag + "@" + Integer.toHexString(System.identityHashCode(proxy));
            }
            if ("invoke".equals(name) && argCount == 0) {
                return onInvoke();
            }
            try {
                return method.invoke(target, args);
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            }
        }
    }

    private static final class ForwardHandler extends BaseClickHandler {
        ForwardHandler(Object stockOnClick) {
            super(stockOnClick, "QuickButtonsForwardProxy");
        }

        @Override
        Object onInvoke() throws Throwable {
            try {
                return function0Invoke.invoke(target);
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            }
        }
    }

    private static final class ShareClickHandler extends BaseClickHandler {
        private final String action;

        ShareClickHandler(Object shareOnClick, String action) {
            super(shareOnClick, "QuickButtonsProxy");
            this.action = action;
        }

        @Override
        Object onInvoke() throws Throwable {
            pendingAction = action;
            try {
                return function0Invoke.invoke(target);
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            }
        }
    }

    private static final class OverflowClickHandler extends BaseClickHandler {
        private final String action;

        OverflowClickHandler(Object stockClick, String action) {
            super(stockClick, "QuickButtonsOverflowProxy");
            this.action = action;
        }

        @Override
        Object onInvoke() {
            if (QuickButtonsOverflow.onPostDetailAction(target, action)) {
                return kotlinUnit();
            }
            pendingFeedCallback = null;
            pendingFeedAction = action;
            boolean opened = false;
            try {
                opened = feedOpenOverflow(target);
            } finally {
                if (!opened) {
                    pendingFeedAction = null;
                }
            }
            return kotlinUnit();
        }
    }

    private static boolean feedOpenOverflow(Object onClick) {
        // Modified during patching.
        return false;
    }

    private static Object detailLink(Object viewModel) {
        // Modified during patching.
        return null;
    }

    private static Object kotlinUnit() {
        // Modified during patching.
        return null;
    }

    private static int copyLinkId() {
        // Modified during patching.
        return 0;
    }

    private static int copyTextId() {
        // Modified during patching.
        return 0;
    }

    private static int awardId() {
        // Modified during patching.
        return 0;
    }

    private static int downloadId() {
        // Modified during patching.
        return 0;
    }

    private static Object clickEvent(Object actionItem) {
        // Modified during patching.
        return null;
    }

    private static void launchDownload(Object eventHandler) {
        // Modified during patching.
    }
}
