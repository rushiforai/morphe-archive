/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Jetpack Compose non-consuming long-press hook for Locket avatars.

package me.toidicakhia.extension.locket.ui;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import android.view.accessibility.AccessibilityNodeInfo;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Attaches a non-consuming Jetpack Compose {@code pointerInput} long-press detector onto Locket's
 * shared avatar composables ({@code ce7.k} and avatar-tagged {@code gv9.e}) so long-pressing any
 * profile picture opens {@link LocketAvatarDialog} without disturbing short taps or scrolling.
 */
@SuppressWarnings("unused")
public final class LocketAvatarHook {

    private static final String LOG_TAG = "LocketAvatarHook";
    private static final float DEFAULT_TOUCH_SLOP_PX = 24f;
    private static final long DEFAULT_LONG_PRESS_TIMEOUT_MS = 400L;

    public static final int ACTION_VIEW_FULL_RES_AVATAR_ID = 0x5F4C4F43;
    public static final String ACTION_VIEW_FULL_RES_AVATAR_LABEL =
            "View full-res profile picture";

    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile String lastSeenAvatarUrl;
    private static volatile ModifierChainer modifierChainerOverride;
    private static volatile ComposeBridge cachedBridge;
    private static volatile boolean bridgeResolutionFailed;
    private static volatile boolean loggedReflectionWarning;
    private static volatile boolean loggedAttach;

    private LocketAvatarHook() {
    }

    /**
     * Called from {@code MainActivity.onResume()} to track the active foreground Activity.
     */
    public static void onActivityResumed(Activity activity) {
        if (activity != null) {
            Activity prev = currentActivity.get();
            if (prev != activity) {
                lastSeenAvatarUrl = null;
            }
            currentActivity = new WeakReference<>(activity);
            installDecorAccessibilityAction(activity);
        }
    }

    /** Returns the most recently rendered sanitized avatar URL, if any. */
    public static String getLastSeenAvatarUrl() {
        return lastSeenAvatarUrl;
    }

    /** Clears the cached last-seen avatar URL (e.g. on navigation or logout). */
    public static void clearLastSeenAvatarUrl() {
        lastSeenAvatarUrl = null;
    }

    private static void installDecorAccessibilityAction(Activity activity) {
        try {
            Window window = activity.getWindow();
            View decor = window != null ? window.getDecorView() : null;
            if (decor == null || decor.getAccessibilityDelegate() != null) {
                return;
            }
            decor.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    if (LocketSettings.FULL_RES_AVATAR.isActive() && lastSeenAvatarUrl != null) {
                        info.addAction(new AccessibilityNodeInfo.AccessibilityAction(
                                ACTION_VIEW_FULL_RES_AVATAR_ID,
                                ACTION_VIEW_FULL_RES_AVATAR_LABEL
                        ));
                    }
                }

                @Override
                public boolean performAccessibilityAction(View host, int action, Bundle args) {
                    if (action == ACTION_VIEW_FULL_RES_AVATAR_ID) {
                        String url = lastSeenAvatarUrl;
                        return url != null && triggerLongPress(url);
                    }
                    return super.performAccessibilityAction(host, action, args);
                }
            });
        } catch (Throwable ignored) {
            // Fail-open when decor view is not yet attached or delegate is unavailable.
        }
    }

    /**
     * Chains a non-consuming Compose long-press modifier onto {@code modifier} when the feature is
     * active and {@code url} passes {@link LocketAvatarDialog#sanitizeAvatarUrl(String)}.
     * Fail-open: returns {@code modifier} unchanged on any error or when inactive.
     */
    public static Object wrapAvatarModifier(String url, Object modifier) {
        if (!LocketSettings.FULL_RES_AVATAR.isActive()) {
            lastSeenAvatarUrl = null;
            return modifier;
        }
        if (modifier == null) {
            return null;
        }
        String sanitized = LocketAvatarDialog.sanitizeAvatarUrl(url);
        if (sanitized == null) {
            return modifier;
        }
        lastSeenAvatarUrl = sanitized;
        if (!loggedAttach) {
            loggedAttach = true;
            LocketLogger.d(LOG_TAG, "Avatar long-press attached");
        }
        ModifierChainer testChainer = modifierChainerOverride;
        if (testChainer != null) {
            return testChainer.chain(modifier, sanitized);
        }
        try {
            ComposeBridge bridge = getBridge(modifier.getClass().getClassLoader());
            if (bridge == null) {
                return modifier;
            }
            return bridge.wrapModifier(modifier, sanitized);
        } catch (Throwable error) {
            warnOnce("Failed to attach avatar long-press modifier", error);
            return modifier;
        }
    }

    /**
     * Wraps {@code modifier} for {@code gv9.e} only when {@code tag} identifies an avatar image
     * (e.g. {@code "group-byline-avatar"}, {@code "group-avatar-upload"}).
     */

    /**
     * Locket's friend-row and profile composables draw real profile pictures through the
     * generic remote image composable without an avatar tag. Restrict the tag-less fallback to
     * Firebase Storage paths under {@code users/.../profile_pic*} so moments and chat media do
     * not gain the avatar viewer.
     */
    private static boolean isProfileAvatarUrl(String url) {
        if (LocketAvatarDialog.sanitizeAvatarUrl(url) == null) {
            return false;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        boolean underUsers = lower.contains("/o/users%2f") || lower.contains("/o/users/");
        boolean profilePic = lower.contains("profile_pic") || lower.contains("profile-picture")
                || lower.contains("profile_picture");
        return underUsers && profilePic;
    }

    public static Object wrapTaggedImageModifier(String url, String tag, Object modifier) {
        boolean avatarTag = tag != null && tag.toLowerCase(Locale.ROOT).contains("avatar");
        boolean avatarUrl = isProfileAvatarUrl(url);
        if (!avatarTag && !avatarUrl) {
            return modifier;
        }
        return wrapAvatarModifier(url, modifier);
    }

    static void setModifierChainerForTest(ModifierChainer chainer) {
        modifierChainerOverride = chainer;
    }

    static void resetForTest() {
        modifierChainerOverride = null;
        currentActivity = new WeakReference<>(null);
        lastSeenAvatarUrl = null;
    }

    /**
     * Reflectively invokes {@code method} and unwraps {@link InvocationTargetException} so
     * {@link Proxy} {@link InvocationHandler} frames rethrow the original target exception
     * (such as Compose's {@code CancellationException}) rather than wrapping it in
     * {@link java.lang.reflect.UndeclaredThrowableException}.
     */
    static Object invokeUnwrapped(Method method, Object target, Object... args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getTargetException();
            throw cause != null ? cause : ex;
        }
    }

    /**
     * Wraps {@code error} into a Kotlin {@code kotlin.Result.Failure} instance via reflection
     * ({@code kotlin.ResultKt.createFailure(Throwable)} with fallback to
     * {@code kotlin.Result$Failure(Throwable)}) so manual {@code Continuation.resumeWith}
     * propagations deliver a real Kotlin failure instead of hanging the enclosing coroutine.
     */
    static Object createCoroutineFailure(ClassLoader loader, Throwable error) {
        Throwable unwrapped = unwrapTargetException(error);
        ClassLoader cl = loader != null ? loader : LocketAvatarHook.class.getClassLoader();
        try {
            Class<?> resultKt = Class.forName("kotlin.ResultKt", false, cl);
            Method createFailure = resultKt.getMethod("createFailure", Throwable.class);
            return createFailure.invoke(null, unwrapped);
        } catch (Throwable ignored) {
        }
        try {
            Class<?> failureClass = Class.forName("kotlin.Result$Failure", false, cl);
            Constructor<?> ctor = failureClass.getDeclaredConstructor(Throwable.class);
            ctor.setAccessible(true);
            return ctor.newInstance(unwrapped);
        } catch (Throwable ignored) {
        }
        return null;
    }

    static Throwable unwrapTargetException(Throwable error) {
        if (error instanceof InvocationTargetException) {
            Throwable target = ((InvocationTargetException) error).getTargetException();
            if (target != null) {
                return target;
            }
        }
        return error;
    }

    interface ModifierChainer {
        Object chain(Object modifier, String sanitizedUrl);
    }

    private static void warnOnce(String message, Throwable error) {
        if (!loggedReflectionWarning) {
            loggedReflectionWarning = true;
            LocketLogger.w(LOG_TAG, message, error);
        }
    }

    private static ComposeBridge getBridge(ClassLoader preferredLoader) {
        ComposeBridge bridge = cachedBridge;
        if (bridge != null) {
            return bridge;
        }
        if (bridgeResolutionFailed) {
            return null;
        }
        synchronized (LocketAvatarHook.class) {
            if (cachedBridge != null) {
                return cachedBridge;
            }
            if (bridgeResolutionFailed) {
                return null;
            }
            try {
                ClassLoader loader = preferredLoader != null
                        ? preferredLoader
                        : LocketAvatarHook.class.getClassLoader();
                cachedBridge = new ComposeBridge(loader);
                return cachedBridge;
            } catch (Throwable error) {
                bridgeResolutionFailed = true;
                warnOnce("Could not initialize Compose pointerInput bridge", error);
                return null;
            }
        }
    }

    private static boolean triggerLongPress(String sanitizedUrl) {
        if (!LocketSettings.FULL_RES_AVATAR.isActive()) {
            return false;
        }
        Activity activity = currentActivity.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            LocketLogger.w(LOG_TAG, "Long press ignored: no foreground activity");
            return false;
        }
        try {
            boolean suppressHaptics = LocketSettings.DISABLE_HAPTICS.isApplied()
                    && LocketSettings.DISABLE_HAPTICS.get();
            if (!suppressHaptics) {
                Window window = activity.getWindow();
                View decor = window != null ? window.getDecorView() : null;
                if (decor != null) {
                    decor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                }
            }
        } catch (Throwable ignored) {
        }
        LocketLogger.d(LOG_TAG, "Long press opened avatar preview");
        LocketAvatarDialog.showForUrl(activity, sanitizedUrl);
        return true;
    }

    private static float resolveTouchSlopPx() {
        Activity activity = currentActivity.get();
        if (activity != null) {
            try {
                return ViewConfiguration.get(activity).getScaledTouchSlop();
            } catch (Throwable ignored) {
            }
        }
        return DEFAULT_TOUCH_SLOP_PX;
    }

    private static long resolveLongPressTimeoutMs() {
        try {
            long timeout = ViewConfiguration.getLongPressTimeout();
            return timeout > 0L ? timeout : DEFAULT_LONG_PRESS_TIMEOUT_MS;
        } catch (Throwable ignored) {
            return DEFAULT_LONG_PRESS_TIMEOUT_MS;
        }
    }

    /**
     * Value-equality key stored in {@code Ljdf;->b} ({@code SuspendPointerInputElement.key1})
     * so we can detect already-wrapped modifiers across recompositions and keep Compose
     * {@code Modifier.equals()} stable.
     */
    private static final class AvatarPointerKey {
        final String url;

        AvatarPointerKey(String url) {
            this.url = url;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof AvatarPointerKey)) {
                return false;
            }
            return Objects.equals(this.url, ((AvatarPointerKey) other).url);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(url);
        }
    }

    /**
     * Reflection bridge to Locket 2.5.2's verified Jetpack Compose pointerInput classes:
     * {@code La5a;} (Modifier), {@code Lx4a;} (Modifier.Companion), {@code Ld73;} (CombinedModifier),
     * {@code Ljdf;} (SuspendPointerInputElement), {@code Lodf;} (SuspendingPointerInputModifierNodeImpl),
     * {@code Lwi5;} (PointerEventHandlerCoroutine), {@code Ltnb;} (PointerEventPass),
     * {@code Lsnb;} (PointerEvent), {@code Laob;} (PointerInputChange),
     * {@code Lem3;} (Continuation), {@code Lfp3;} (CoroutineSingletons).
     */
    private static final class ComposeBridge {
        final ClassLoader loader;
        final Class<?> modifierIface;           // La5a;
        final Method modifierThen;              // La5a;->H(La5a;)La5a;
        final Object modifierCompanion;         // Lx4a;->a
        final Class<?> combinedModifierClass;   // Ld73;
        final Field combinedOuterField;         // Ld73;->a:La5a;
        final Field combinedInnerField;         // Ld73;->b:La5a;

        final Class<?> suspendElementClass;     // Ljdf;
        final Constructor<?> suspendElementCtor;// Ljdf;-><init>(Obj,Obj,[Obj,PointerInputEventHandler,I)
        final Field suspendElementKey1Field;    // Ljdf;->b:Ljava/lang/Object;

        final Class<?> pointerHandlerIface;     // Landroidx/compose/ui/input/pointer/PointerInputEventHandler;
        final Class<?> function2Iface;          // Lkotlin/jvm/functions/Function2;
        final Class<?> continuationIface;       // Lem3;
        final Method continuationGetContext;    // Lem3;->getContext()Lkotlin/coroutines/CoroutineContext;
        final Method continuationResumeWith;    // Lem3;->resumeWith(Ljava/lang/Object;)V
        final Object emptyCoroutineContext;     // Lkotlin/coroutines/g;->a
        final Object coroutineSuspended;        // Lfp3;->a

        final Method awaitPointerEventScope;    // Lodf;->n1(Function2;Lem3;)Ljava/lang/Object;
        final Method awaitPointerEvent;         // Lwi5;->a(Ltnb;Lem3;)Ljava/lang/Object;
        final Object pointerEventPassInitial;   // Ltnb;->a (Initial)

        final Class<?> pointerEventClass;       // Lsnb;
        final Field pointerEventChangesField;   // Lsnb;->a:Ljava/util/List;
        final Method pointerEventMotionEvent;   // Lsnb;->a()Landroid/view/MotionEvent;

        final Field changeIdField;              // Laob;->a:J
        final Field changePositionField;        // Laob;->c:J
        final Field changePressedField;         // Laob;->d:Z
        final Field changePrevPressedField;     // Laob;->h:Z
        final Method changeConsumeMethod;       // Laob;->a()V
        final ComposeSemanticsBridge semanticsBridge; // optional fail-open Compose a11y bridge

        ComposeBridge(ClassLoader loader) throws Exception {
            this.loader = loader;

            this.modifierIface = Class.forName("a5a", false, loader);
            this.modifierThen = modifierIface.getMethod("H", modifierIface);

            Class<?> companionClass = Class.forName("x4a", false, loader);
            Field companionField = companionClass.getField("a");
            this.modifierCompanion = companionField.get(null);

            this.combinedModifierClass = Class.forName("d73", false, loader);
            this.combinedOuterField = combinedModifierClass.getField("a");
            this.combinedInnerField = combinedModifierClass.getField("b");

            this.pointerHandlerIface = Class.forName(
                    "androidx.compose.ui.input.pointer.PointerInputEventHandler", false, loader);
            this.suspendElementClass = Class.forName("jdf", false, loader);
            this.suspendElementCtor = suspendElementClass.getConstructor(
                    Object.class, Object.class, Object[].class, pointerHandlerIface, int.class);
            this.suspendElementKey1Field = suspendElementClass.getField("b");

            this.function2Iface = Class.forName("kotlin.jvm.functions.Function2", false, loader);
            this.continuationIface = Class.forName("em3", false, loader);
            this.continuationGetContext = continuationIface.getMethod("getContext");
            this.continuationResumeWith = continuationIface.getMethod("resumeWith", Object.class);

            Class<?> emptyContextClass = Class.forName("kotlin.coroutines.g", false, loader);
            this.emptyCoroutineContext = emptyContextClass.getField("a").get(null);

            Class<?> singletonsClass = Class.forName("fp3", false, loader);
            this.coroutineSuspended = singletonsClass.getField("a").get(null);

            Class<?> nodeImplClass = Class.forName("odf", false, loader);
            this.awaitPointerEventScope = nodeImplClass.getMethod("n1", function2Iface, continuationIface);

            Class<?> passClass = Class.forName("tnb", false, loader);
            this.pointerEventPassInitial = passClass.getField("a").get(null);

            Class<?> awaitScopeClass = Class.forName("ndf", false, loader);
            this.awaitPointerEvent = awaitScopeClass.getMethod("a", passClass, continuationIface);

            this.pointerEventClass = Class.forName("snb", false, loader);
            this.pointerEventChangesField = pointerEventClass.getField("a");
            this.pointerEventMotionEvent = pointerEventClass.getMethod("a");

            Class<?> changeClass = Class.forName("aob", false, loader);
            this.changeIdField = changeClass.getField("a");
            this.changePositionField = changeClass.getField("c");
            this.changePressedField = changeClass.getField("d");
            this.changePrevPressedField = changeClass.getField("h");
            this.changeConsumeMethod = changeClass.getMethod("a");
            this.semanticsBridge = ComposeSemanticsBridge.tryCreate(loader, modifierIface);
        }

        Object wrapModifier(Object modifier, String sanitizedUrl) throws Exception {
            if (!modifierIface.isInstance(modifier)) {
                return modifier;
            }
            // Prevent stacking duplicate pointerInput elements when Compose recomposes.
            Object baseModifier = modifier;
            if (suspendElementClass.isInstance(modifier)) {
                Object key = suspendElementKey1Field.get(modifier);
                if (key instanceof AvatarPointerKey) {
                    if (sanitizedUrl.equals(((AvatarPointerKey) key).url)) {
                        return modifier;
                    }
                    baseModifier = modifierCompanion;
                }
            } else if (combinedModifierClass.isInstance(modifier)) {
                Object inner = combinedInnerField.get(modifier);
                if (suspendElementClass.isInstance(inner)) {
                    Object key = suspendElementKey1Field.get(inner);
                    if (key instanceof AvatarPointerKey) {
                        if (sanitizedUrl.equals(((AvatarPointerKey) key).url)) {
                            return modifier;
                        }
                        baseModifier = combinedOuterField.get(modifier);
                    }
                }
            }

            Object handlerProxy = Proxy.newProxyInstance(
                    loader,
                    new Class<?>[]{pointerHandlerIface},
                    new PointerEventHandlerProxy(this, sanitizedUrl)
            );
            // Constructor mask 6 (0b110) defaults key2 and keys to null, keeping key1 + handler.
            Object pointerElement = suspendElementCtor.newInstance(
                    new AvatarPointerKey(sanitizedUrl),
                    null,
                    null,
                    handlerProxy,
                    6
            );
            Object chained = modifierThen.invoke(baseModifier, pointerElement);
            Object result = chained != null ? chained : modifier;
            if (semanticsBridge != null) {
                Object withSemantics = semanticsBridge.tryAttachCustomAction(
                        result, modifierThen, sanitizedUrl);
                if (withSemantics != null) {
                    result = withSemantics;
                }
            }
            return result;
        }
    }

    /**
     * Optional fail-open Jetpack Compose semantics bridge. When Compose semantics classes are
     * available unobfuscated on the host classpath, attaches a {@code CustomAccessibilityAction}
     * ("View full-res profile picture") so TalkBack users can invoke the full-res avatar viewer
     * directly on the avatar node.
     */
    private static final class ComposeSemanticsBridge {
        private final ClassLoader loader;
        private final Constructor<?> appendedSemanticsCtor;
        private final Class<?> function0Iface;
        private final Class<?> function1Iface;
        private final Constructor<?> customActionCtor;
        private final Method setCustomActionsMethod;
        private final Object kotlinUnit;

        private ComposeSemanticsBridge(
                ClassLoader loader,
                Constructor<?> appendedSemanticsCtor,
                Class<?> function0Iface,
                Class<?> function1Iface,
                Constructor<?> customActionCtor,
                Method setCustomActionsMethod,
                Object kotlinUnit
        ) {
            this.loader = loader;
            this.appendedSemanticsCtor = appendedSemanticsCtor;
            this.function0Iface = function0Iface;
            this.function1Iface = function1Iface;
            this.customActionCtor = customActionCtor;
            this.setCustomActionsMethod = setCustomActionsMethod;
            this.kotlinUnit = kotlinUnit;
        }

        static ComposeSemanticsBridge tryCreate(ClassLoader loader, Class<?> modifierIface) {
            try {
                Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0", false, loader);
                Class<?> function1 = Class.forName("kotlin.jvm.functions.Function1", false, loader);
                Class<?> unitClass = Class.forName("kotlin.Unit", false, loader);
                Object unit = unitClass.getField("INSTANCE").get(null);

                Class<?> appendedClass = Class.forName(
                        "androidx.compose.ui.semantics.AppendedSemanticsElement", false, loader);
                if (!modifierIface.isAssignableFrom(appendedClass)) {
                    return null;
                }
                Constructor<?> appendedCtor =
                        appendedClass.getConstructor(boolean.class, function1);

                Class<?> customActionClass = Class.forName(
                        "androidx.compose.ui.semantics.CustomAccessibilityAction", false, loader);
                Constructor<?> actionCtor =
                        customActionClass.getConstructor(String.class, function0);

                Class<?> receiverIface = Class.forName(
                        "androidx.compose.ui.semantics.SemanticsPropertyReceiver", false, loader);
                Class<?> propsKt = Class.forName(
                        "androidx.compose.ui.semantics.SemanticsPropertiesKt", false, loader);
                Method setActions = propsKt.getMethod(
                        "setCustomActions", receiverIface, List.class);

                return new ComposeSemanticsBridge(
                        loader, appendedCtor, function0, function1, actionCtor, setActions, unit);
            } catch (Throwable ignored) {
                // Obfuscated or absent in host APK; DecorView + Friend info provide fallback.
                return null;
            }
        }

        Object tryAttachCustomAction(Object modifier, Method modifierThen, String sanitizedUrl) {
            try {
                Object actionCallback = Proxy.newProxyInstance(
                        loader,
                        new Class<?>[]{function0Iface},
                        (proxy, method, args) -> {
                            String name = method.getName();
                            if ("invoke".equals(name)) {
                                return triggerLongPress(sanitizedUrl);
                            }
                            if ("equals".equals(name)) {
                                return args != null && args.length > 0 && args[0] == proxy;
                            }
                            if ("hashCode".equals(name)) {
                                return sanitizedUrl.hashCode();
                            }
                            return "LocketAvatarA11yAction";
                        }
                );
                Object customAction = customActionCtor.newInstance(
                        ACTION_VIEW_FULL_RES_AVATAR_LABEL, actionCallback);
                List<Object> actionList = Collections.singletonList(customAction);

                Object propertiesBlock = Proxy.newProxyInstance(
                        loader,
                        new Class<?>[]{function1Iface},
                        (proxy, method, args) -> {
                            String name = method.getName();
                            if ("invoke".equals(name) && args != null && args.length == 1) {
                                setCustomActionsMethod.invoke(null, args[0], actionList);
                                return kotlinUnit;
                            }
                            if ("equals".equals(name)) {
                                return args != null && args.length > 0 && args[0] == proxy;
                            }
                            if ("hashCode".equals(name)) {
                                return sanitizedUrl.hashCode();
                            }
                            return "LocketAvatarSemantics";
                        }
                );
                Object semanticsElement = appendedSemanticsCtor.newInstance(false, propertiesBlock);
                return modifierThen.invoke(modifier, semanticsElement);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    /**
     * {@link InvocationHandler} for {@code PointerInputEventHandler}. Implements value-based
     * {@code equals}/{@code hashCode} on {@code sanitizedUrl} so Compose skips unnecessary
     * pointerInput coroutine restarts on recomposition.
     */
    private static final class PointerEventHandlerProxy implements InvocationHandler {
        private final ComposeBridge bridge;
        private final String sanitizedUrl;

        PointerEventHandlerProxy(ComposeBridge bridge, String sanitizedUrl) {
            this.bridge = bridge;
            this.sanitizedUrl = sanitizedUrl;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("equals".equals(name)) {
                Object other = args != null && args.length > 0 ? args[0] : null;
                if (other == proxy) {
                    return true;
                }
                if (other != null && Proxy.isProxyClass(other.getClass())) {
                    InvocationHandler ih = Proxy.getInvocationHandler(other);
                    if (ih instanceof PointerEventHandlerProxy) {
                        return Objects.equals(sanitizedUrl, ((PointerEventHandlerProxy) ih).sanitizedUrl);
                    }
                }
                return false;
            }
            if ("hashCode".equals(name)) {
                return sanitizedUrl.hashCode();
            }
            if ("toString".equals(name)) {
                return "LocketAvatarPointerHandler(" + sanitizedUrl + ")";
            }
            if ("invoke".equals(name) && args != null && args.length == 2) {
                Object pointerInputScope = args[0];
                Object outerCont = args[1];
                Object block = Proxy.newProxyInstance(
                        bridge.loader,
                        new Class<?>[]{bridge.function2Iface},
                        new AwaitScopeBlockProxy(bridge, sanitizedUrl)
                );
                return invokeUnwrapped(
                        bridge.awaitPointerEventScope, pointerInputScope, block, outerCont);
            }
            return null;
        }
    }

    /**
     * Entry lambda for {@code Lodf;->n1(Function2, Continuation)} ({@code awaitPointerEventScope}).
     * Starts a non-blocking continuation loop awaiting {@code PointerEventPass.Initial} events.
     */
    private static final class AwaitScopeBlockProxy implements InvocationHandler {
        private final ComposeBridge bridge;
        private final String sanitizedUrl;

        AwaitScopeBlockProxy(ComposeBridge bridge, String sanitizedUrl) {
            this.bridge = bridge;
            this.sanitizedUrl = sanitizedUrl;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("invoke".equals(name) && args != null && args.length == 2) {
                Object awaitScope = args[0];
                Object completionCont = args[1];
                PointerEventLoop loop = new PointerEventLoop(
                        bridge, awaitScope, completionCont, sanitizedUrl);
                return loop.start();
            }
            if ("toString".equals(name)) {
                return "LocketAvatarAwaitBlock";
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(this);
            }
            if ("equals".equals(name)) {
                return args != null && args.length > 0 && args[0] == proxy;
            }
            return null;
        }
    }

    /**
     * Manual continuation state machine that observes {@code PointerEvent}s on
     * {@code PointerEventPass.Initial} without consuming short taps or scrolls. Fires
     * {@link #triggerLongPress(String)} only when a single pointer remains pressed within
     * {@code ViewConfiguration.getScaledTouchSlop()} for {@code ViewConfiguration.getLongPressTimeout()}.
     */
    private static final class PointerEventLoop implements InvocationHandler {
        private final ComposeBridge bridge;
        private final Object awaitScope;
        private final Object completionCont;
        private final String sanitizedUrl;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private final Object loopContProxy;

        private long activePointerId = -1L;
        private float downX;
        private float downY;
        private boolean longPressTriggered;
        private Runnable pendingLongPress;
        private boolean stopped;

        PointerEventLoop(ComposeBridge bridge, Object awaitScope, Object completionCont, String sanitizedUrl) {
            this.bridge = bridge;
            this.awaitScope = awaitScope;
            this.completionCont = completionCont;
            this.sanitizedUrl = sanitizedUrl;
            this.loopContProxy = Proxy.newProxyInstance(
                    bridge.loader,
                    new Class<?>[]{bridge.continuationIface},
                    this
            );
        }

        Object start() throws Throwable {
            invokeUnwrapped(
                    bridge.awaitPointerEvent, awaitScope, bridge.pointerEventPassInitial, loopContProxy);
            return bridge.coroutineSuspended;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("getContext".equals(name)) {
                try {
                    Object ctx = bridge.continuationGetContext.invoke(completionCont);
                    return ctx != null ? ctx : bridge.emptyCoroutineContext;
                } catch (Throwable ignored) {
                    return bridge.emptyCoroutineContext;
                }
            }
            if ("resumeWith".equals(name) && args != null && args.length == 1) {
                onResume(args[0]);
                return null;
            }
            if ("toString".equals(name)) {
                return "LocketAvatarPointerLoop";
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(this);
            }
            if ("equals".equals(name)) {
                return args != null && args.length > 0 && args[0] == proxy;
            }
            return null;
        }

        private void onResume(Object result) {
            if (stopped) {
                return;
            }
            // Cancellation / failure delivers a kotlin.Result failure, not a PointerEvent (Lsnb;).
            if (!bridge.pointerEventClass.isInstance(result)) {
                stopped = true;
                cancelPendingLongPress();
                try {
                    bridge.continuationResumeWith.invoke(completionCont, result);
                } catch (Throwable ignored) {
                }
                return;
            }
            try {
                handlePointerEvent(result);
            } catch (Throwable error) {
                cancelPendingLongPress();
                warnOnce("Error handling avatar pointer event", error);
            }
            if (!stopped) {
                try {
                    bridge.awaitPointerEvent.invoke(
                            awaitScope, bridge.pointerEventPassInitial, loopContProxy);
                } catch (Throwable error) {
                    stopped = true;
                    cancelPendingLongPress();
                    Throwable cause = unwrapTargetException(error);
                    Object failure = createCoroutineFailure(bridge.loader, cause);
                    if (failure != null) {
                        try {
                            bridge.continuationResumeWith.invoke(completionCont, failure);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        }

        private void handlePointerEvent(Object event) throws Exception {
            MotionEvent motionEvent = (MotionEvent) bridge.pointerEventMotionEvent.invoke(event);
            if (motionEvent != null && motionEvent.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                cancelPendingLongPress();
                longPressTriggered = false;
                return;
            }
            List<?> changes = (List<?>) bridge.pointerEventChangesField.get(event);
            if (changes == null || changes.isEmpty()) {
                cancelPendingLongPress();
                return;
            }
            if (changes.size() > 1) {
                // Multi-touch cancels long press.
                cancelPendingLongPress();
                return;
            }
            Object change = changes.get(0);
            if (change == null) {
                cancelPendingLongPress();
                return;
            }
            long pointerId = bridge.changeIdField.getLong(change);
            long packedPos = bridge.changePositionField.getLong(change);
            float x = Float.intBitsToFloat((int) (packedPos >>> 32));
            float y = Float.intBitsToFloat((int) (packedPos & 0xFFFFFFFFL));
            boolean pressed = bridge.changePressedField.getBoolean(change);
            boolean prevPressed = bridge.changePrevPressedField.getBoolean(change);

            if (pressed && !prevPressed) {
                // Pointer DOWN: arm long-press timer without consuming the event.
                cancelPendingLongPress();
                activePointerId = pointerId;
                downX = x;
                downY = y;
                longPressTriggered = false;
                scheduleLongPress();
            } else if (pressed) {
                // Pointer MOVE / HOLD: cancel if finger drifted beyond touchSlop or pointer changed.
                if (pointerId != activePointerId) {
                    cancelPendingLongPress();
                    return;
                }
                float slop = resolveTouchSlopPx();
                float dx = x - downX;
                float dy = y - downY;
                if (dx * dx + dy * dy > slop * slop) {
                    cancelPendingLongPress();
                }
            } else {
                // Pointer UP or synthetic cancel: always cancel pending timer.
                cancelPendingLongPress();
                if (longPressTriggered) {
                    // Consume only the trailing UP after our dialog has already been opened so
                    // an enclosing clickable row does not also fire onClick behind the sheet.
                    longPressTriggered = false;
                    bridge.changeConsumeMethod.invoke(change);
                }
            }
        }

        private void scheduleLongPress() {
            final Runnable task = new Runnable() {
                @Override
                public void run() {
                    if (stopped || pendingLongPress != this) {
                        return;
                    }
                    pendingLongPress = null;
                    activePointerId = -1L;
                    longPressTriggered = triggerLongPress(sanitizedUrl);
                }
            };
            pendingLongPress = task;
            mainHandler.postDelayed(task, resolveLongPressTimeoutMs());
        }

        private void cancelPendingLongPress() {
            Runnable task = pendingLongPress;
            pendingLongPress = null;
            activePointerId = -1L;
            if (task != null) {
                mainHandler.removeCallbacks(task);
            }
        }
    }
}
