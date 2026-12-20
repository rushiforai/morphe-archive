package app.bin0culars.extension.reddit;

import android.content.Context;
import android.view.View;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class QuickButtonsOverflow {

    static final String CHOICE_SAVE = "save";
    static final String CHOICE_FOLLOW = "follow";
    static final String CHOICE_HIDE = "hide";
    private static final String CHOICE_VIEWED = "viewed";
    private static final int POST_HIDDEN_LOCAL_ONLY_MASK = 464;

    private static final String EVENT_SAVE_POST =
            "com.reddit.postdetail.refactor.events.PostUnitEvents$SavePost";
    private static final String EVENT_UNSAVE_POST =
            "com.reddit.postdetail.refactor.events.PostUnitEvents$UnsavePost";
    private static final String EVENT_HIDE_POST =
            "com.reddit.postdetail.refactor.events.PostUnitEvents$HidePost";
    private static final String EVENT_SUBSCRIBE =
            "com.reddit.postdetail.refactor.events.PostUnitEvents$Subscription$Subscribe";
    private static final String EVENT_UNSUBSCRIBE =
            "com.reddit.postdetail.refactor.events.PostUnitEvents$Subscription$Unsubscribe";

    private static final String[] SAVE_LABELS = {
        "label_save_post",
        "label_unsave_post",
        "action_save",
        "action_unsave",
    };
    private static final String[] FOLLOW_LABELS = {
        "action_subscribe_to_post",
        "action_unsubscribe_from_post",
    };
    private static final String[] HIDE_LABELS = {
        "label_hide_post",
        "action_hide",
    };
    private static final String[] REPORT_LABELS = {
        "label_report_post",
        "action_report",
    };
    private static final String[] SHOW_FEWER_LABELS = {
        "recommended_context_post_show_fewer",
    };

    private static final Map<String, Object> EVENT_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> FOLLOW_OVERRIDES = new ConcurrentHashMap<>();

    private static volatile Field fOverflowThis0;
    private static volatile Field fContinuationLink;
    private static volatile boolean detailInitDone;
    private static volatile boolean detailInitOk;
    private static volatile boolean viewedInitDone;
    private static volatile boolean viewedInitOk;
    private static Class<?> function0Class;
    private static Class<?> overflowEventClass;
    private static Constructor<?> postHiddenCtor;
    private static volatile Field fOverflowEventLinkId;
    private static volatile Field fOverflowEventUniqueId;
    private static volatile Field fOverflowEventPromoted;
    private static Class<?> function1Class;
    private static Method function1Invoke;
    private static Class<?> detailViewModelClass;
    private static Class<?> linkClass;
    private static volatile Method mLinkGetId;
    private static volatile Method mLinkGetSaved;
    private static volatile Method mLinkGetFollowed;

    private QuickButtonsOverflow() {}

    static boolean isOverflowChoice(String choice) {
        return CHOICE_SAVE.equals(choice)
                || CHOICE_FOLLOW.equals(choice)
                || CHOICE_HIDE.equals(choice);
    }

    static String stringResourceName(String choice) {
        if (CHOICE_SAVE.equals(choice)) {
            return "action_save";
        }
        if (CHOICE_FOLLOW.equals(choice)) {
            return "action_subscribe_to_post";
        }
        if (CHOICE_HIDE.equals(choice)) {
            return "action_hide";
        }
        return null;
    }

    static String iconEnumName(String choice) {
        if (CHOICE_SAVE.equals(choice)) {
            return "Save";
        }
        if (CHOICE_FOLLOW.equals(choice)) {
            return "Notifications";
        }
        if (CHOICE_HIDE.equals(choice)) {
            return "Hide";
        }
        return null;
    }

    static boolean onFeedOverflowReady(Object continuation, String action) {
        if (continuation == null || action == null) {
            return false;
        }
        try {
            Object handler = getOverflowHandler(continuation);
            if (handler == null) {
                return false;
            }
            if (CHOICE_VIEWED.equals(action)) {
                return dispatchViewedHide(handler);
            }
            String[] resNames = targetResourceNames(action);
            if (resNames == null) {
                return false;
            }
            List<String> targetLabels = new ArrayList<>(resNames.length);
            for (String resName : resNames) {
                String label = QuickButtonsPatch.getRedditString(resName);
                if (label != null && !label.isEmpty()) {
                    targetLabels.add(label);
                }
            }
            if (targetLabels.isEmpty()) {
                return false;
            }
            Integer actionId = findMenuActionId(handler, targetLabels);
            if (actionId == null) {
                return false;
            }
            Method handleAction = handler.getClass().getMethod("handleAction", int.class);
            handleAction.setAccessible(true);
            handleAction.invoke(handler, actionId);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object getOverflowHandler(Object continuation) throws Exception {
        Field this0Field = fOverflowThis0;
        if (this0Field == null) {
            this0Field = continuation.getClass().getDeclaredField("this$0");
            this0Field.setAccessible(true);
            fOverflowThis0 = this0Field;
        }
        return this0Field.get(continuation);
    }

    static boolean onPostDetailAction(Object onClick, String action) {
        if (onClick == null || action == null || !ensureDetailInit()) {
            return false;
        }
        try {
            Object sink = findSingleFunction1Field(onClick);
            if (sink == null) {
                return false;
            }
            Object vm = findDetailViewModel(sink, detailViewModelClass);
            if (vm == null) {
                return false;
            }
            Object link = QuickButtonsPatch.getDetailLink(vm);
            if (link == null) {
                return false;
            }
            String id = CHOICE_FOLLOW.equals(action) ? getLinkId(link) : null;
            String eventClassName = resolveDetailEventClass(link, action, id);
            if (eventClassName == null) {
                return false;
            }
            Object event = getEventInstance(eventClassName);
            if (event == null) {
                return false;
            }
            function1Invoke.invoke(sink, event);
            if (id != null) {
                FOLLOW_OVERRIDES.put(id, EVENT_SUBSCRIBE.equals(eventClassName));
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String[] targetResourceNames(String action) {
        if (CHOICE_SAVE.equals(action)) {
            return SAVE_LABELS;
        }
        if (CHOICE_FOLLOW.equals(action)) {
            return FOLLOW_LABELS;
        }
        if (CHOICE_HIDE.equals(action)) {
            return HIDE_LABELS;
        }
        if ("report".equals(action)) {
            return REPORT_LABELS;
        }
        if ("show_fewer".equals(action)) {
            return SHOW_FEWER_LABELS;
        }
        return null;
    }

    static String feedLinkId(Object continuation) {
        if (continuation == null || !ensureDetailInit()) {
            return null;
        }
        try {
            Field linkField = fContinuationLink;
            if (linkField == null) {
                linkField = continuation.getClass().getDeclaredField("$link");
                linkField.setAccessible(true);
                fContinuationLink = linkField;
            }
            Object link = linkField.get(continuation);
            return link != null ? getLinkId(link) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean dispatchViewedHide(Object handler) throws Exception {
        if (!ensureViewedInit()) {
            return false;
        }
        for (Object option : collectMenuOptions(handler)) {
            if (tryDispatchFromOption(option)) {
                return true;
            }
        }
        return false;
    }

    private static boolean tryDispatchFromOption(Object option) throws Exception {
        for (Class<?> cls = option.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                    continue;
                }
                f.setAccessible(true);
                Object fn0 = f.get(option);
                if (fn0 == null || !function0Class.isInstance(fn0)) {
                    continue;
                }
                if (tryDispatchFromHolder(fn0)) {
                    return true;
                }
                for (Class<?> fc = fn0.getClass(); fc != null && fc != Object.class; fc = fc.getSuperclass()) {
                    for (Field hf : fc.getDeclaredFields()) {
                        if (Modifier.isStatic(hf.getModifiers()) || hf.getType().isPrimitive()) {
                            continue;
                        }
                        hf.setAccessible(true);
                        Object holder = hf.get(fn0);
                        if (holder != null && tryDispatchFromHolder(holder)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean tryDispatchFromHolder(Object holder) throws Exception {
        Field fEvent = findFieldByType(holder, overflowEventClass);
        Field fSink = findFieldByType(holder, function1Class);
        if (fEvent == null || fSink == null) {
            return false;
        }
        Object overflowEvent = fEvent.get(holder);
        Object sink = fSink.get(holder);
        if (overflowEvent == null || sink == null) {
            return false;
        }
        String linkId = (String) fOverflowEventLinkId.get(overflowEvent);
        String uniqueId = (String) fOverflowEventUniqueId.get(overflowEvent);
        boolean promoted = fOverflowEventPromoted.getBoolean(overflowEvent);
        SwipePostsPatch.markRemoveLocally(linkId);
        Object postHidden = postHiddenCtor.newInstance(
                linkId,
                uniqueId,
                promoted,
                Boolean.FALSE,
                null,
                null,
                null,
                null,
                Integer.valueOf(POST_HIDDEN_LOCAL_ONLY_MASK));
        function1Invoke.invoke(sink, postHidden);
        return true;
    }

    private static Field findFieldByType(Object obj, Class<?> type) {
        for (Class<?> cls = obj.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && type.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        return null;
    }

    private static List<Object> collectMenuOptions(Object handler) throws IllegalAccessException {
        List<Object> options = new ArrayList<>();
        for (Class<?> cls = handler.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                    continue;
                }
                f.setAccessible(true);
                Object val = f.get(handler);
                if (!(val instanceof LinkedHashMap)) {
                    continue;
                }
                for (Map.Entry<?, ?> entry : ((LinkedHashMap<?, ?>) val).entrySet()) {
                    if (entry.getKey() instanceof Integer && entry.getValue() != null) {
                        options.add(entry.getValue());
                    }
                }
            }
        }
        return options;
    }

    private static Integer findMenuActionId(Object handler, List<String> targetLabels)
            throws IllegalAccessException {
        for (Class<?> cls = handler.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                    continue;
                }
                f.setAccessible(true);
                Object val = f.get(handler);
                if (!(val instanceof LinkedHashMap)) {
                    continue;
                }
                for (Map.Entry<?, ?> entry : ((LinkedHashMap<?, ?>) val).entrySet()) {
                    Object key = entry.getKey();
                    Object option = entry.getValue();
                    if (key instanceof Integer
                            && option != null
                            && hasMatchingStringField(option, targetLabels)) {
                        return (Integer) key;
                    }
                }
            }
        }
        return null;
    }

    private static boolean hasMatchingStringField(Object option, List<String> targetLabels)
            throws IllegalAccessException {
        for (Class<?> cls = option.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                    continue;
                }
                f.setAccessible(true);
                Object fieldVal = f.get(option);
                if (!(fieldVal instanceof String)) {
                    continue;
                }
                String text = (String) fieldVal;
                for (String target : targetLabels) {
                    if (text.equalsIgnoreCase(target)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static synchronized boolean ensureViewedInit() {
        if (viewedInitDone) {
            return viewedInitOk;
        }
        viewedInitDone = true;
        if (!ensureDetailInit()) {
            return false;
        }
        try {
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0");
            Class<?> eventCls = Class.forName("com.reddit.feeds.ui.events.OnOverflowMenuOpened");
            Class<?> hiddenCls = Class.forName("com.reddit.feeds.ui.events.PostHidden");

            Constructor<?> ctor = null;
            for (Constructor<?> c : hiddenCls.getDeclaredConstructors()) {
                Class<?>[] params = c.getParameterTypes();
                if (params.length == 9 && params[8] == int.class) {
                    ctor = c;
                    break;
                }
            }
            if (ctor == null) {
                return false;
            }
            ctor.setAccessible(true);

            Field linkIdField = null;
            Field uniqueIdField = null;
            Field promotedField = null;
            for (Field f : eventCls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                if (f.getType() == String.class) {
                    if (linkIdField == null) {
                        linkIdField = f;
                    } else if (uniqueIdField == null) {
                        uniqueIdField = f;
                    }
                } else if (f.getType() == boolean.class && promotedField == null) {
                    promotedField = f;
                }
            }
            if (linkIdField == null || uniqueIdField == null || promotedField == null) {
                return false;
            }
            linkIdField.setAccessible(true);
            uniqueIdField.setAccessible(true);
            promotedField.setAccessible(true);

            function0Class = fn0Cls;
            overflowEventClass = eventCls;
            postHiddenCtor = ctor;
            fOverflowEventLinkId = linkIdField;
            fOverflowEventUniqueId = uniqueIdField;
            fOverflowEventPromoted = promotedField;
            viewedInitOk = true;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static synchronized boolean ensureDetailInit() {
        if (detailInitDone) {
            return detailInitOk;
        }
        detailInitDone = true;
        try {
            Class<?> fn1Class = Class.forName("kotlin.jvm.functions.Function1");
            Method fn1Invoke = fn1Class.getMethod("invoke", Object.class);
            Class<?> vmClass = Class.forName("com.reddit.postdetail.refactor.RedditPostDetailViewModel");
            Class<?> linkCls = Class.forName("com.reddit.domain.model.Link");
            function1Class = fn1Class;
            function1Invoke = fn1Invoke;
            detailViewModelClass = vmClass;
            linkClass = linkCls;
            detailInitOk = true;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object findSingleFunction1Field(Object obj) throws IllegalAccessException {
        Field matched = null;
        for (Class<?> cls = obj.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                if (function1Class.isAssignableFrom(f.getType())) {
                    if (matched != null) {
                        return null;
                    }
                    matched = f;
                }
            }
        }
        if (matched == null) {
            return null;
        }
        matched.setAccessible(true);
        return matched.get(obj);
    }

    private static Object findDetailViewModel(Object root, Class<?> vmClass)
            throws IllegalAccessException {
        if (vmClass.isInstance(root)) {
            return root;
        }
        IdentityHashMap<Object, Boolean> visited = new IdentityHashMap<>();
        visited.put(root, Boolean.TRUE);
        List<Object> current = new ArrayList<>();
        current.add(root);
        for (int depth = 0; depth < 3 && !current.isEmpty(); depth++) {
            List<Object> next = new ArrayList<>();
            for (Object obj : current) {
                for (Class<?> cls = obj.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                    for (Field f : cls.getDeclaredFields()) {
                        if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                            continue;
                        }
                        f.setAccessible(true);
                        Object val = f.get(obj);
                        if (val == null) {
                            continue;
                        }
                        if (vmClass.isInstance(val)) {
                            return val;
                        }
                        if (!shouldSkipRecursion(val) && visited.put(val, Boolean.TRUE) == null) {
                            next.add(val);
                        }
                    }
                }
            }
            current = next;
        }
        return null;
    }

    private static boolean shouldSkipRecursion(Object val) {
        if (val instanceof String
                || val instanceof CharSequence
                || val instanceof Number
                || val instanceof Boolean
                || val instanceof Character
                || val instanceof Context
                || val instanceof View
                || val instanceof Collection
                || val instanceof Map
                || val instanceof Class
                || val instanceof ClassLoader) {
            return true;
        }
        Class<?> cls = val.getClass();
        return cls.isArray() || cls.isEnum();
    }

    private static String getLinkId(Object link) throws Exception {
        Method getId = mLinkGetId;
        if (getId == null) {
            getId = linkClass.getMethod("getId");
            mLinkGetId = getId;
        }
        Object id = getId.invoke(link);
        return id instanceof String ? (String) id : null;
    }

    private static boolean isLinkFollowed(Object link) throws Exception {
        Method getFollowed = mLinkGetFollowed;
        if (getFollowed == null) {
            getFollowed = linkClass.getMethod("getFollowed");
            mLinkGetFollowed = getFollowed;
        }
        return Boolean.TRUE.equals(getFollowed.invoke(link));
    }

    private static String resolveDetailEventClass(Object link, String action, String id)
            throws Exception {
        if (CHOICE_SAVE.equals(action)) {
            Method getSaved = mLinkGetSaved;
            if (getSaved == null) {
                getSaved = linkClass.getMethod("getSaved");
                mLinkGetSaved = getSaved;
            }
            return Boolean.TRUE.equals(getSaved.invoke(link)) ? EVENT_UNSAVE_POST : EVENT_SAVE_POST;
        }
        if (CHOICE_FOLLOW.equals(action)) {
            Boolean override = id != null ? FOLLOW_OVERRIDES.get(id) : null;
            boolean followed = override != null ? override : isLinkFollowed(link);
            return followed ? EVENT_UNSUBSCRIBE : EVENT_SUBSCRIBE;
        }
        if (CHOICE_HIDE.equals(action)) {
            return EVENT_HIDE_POST;
        }
        return null;
    }

    private static Object getEventInstance(String className) throws Exception {
        Object cached = EVENT_CACHE.get(className);
        if (cached != null) {
            return cached;
        }
        Field instanceField = Class.forName(className).getField("INSTANCE");
        Object instance = instanceField.get(null);
        if (instance != null) {
            EVENT_CACHE.put(className, instance);
        }
        return instance;
    }
}
