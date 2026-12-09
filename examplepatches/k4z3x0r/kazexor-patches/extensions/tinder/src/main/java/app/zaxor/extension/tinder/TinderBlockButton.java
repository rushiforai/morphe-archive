// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderBlockButton.java
// Java / Android API 26+ / Dynamic zero-hardcoded-R8 Block User Button + Confirm Super Like + Swipe Stats hook
// Inspired by WaggBR/Wagg13Patch_Morphe TinderSwipeBlockUserPatch (GPL-3.0), upgraded to dynamic resolution & live toggle.

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;
import android.view.View;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class TinderBlockButton {

    private static final String FIRST_IMPRESSION_CLASS = "com.tinder.gamepad.view.FirstImpressionButton";
    private static final String USER_BLOCKING_ACTIVITY = "com.tinder.userblocking.internal.UserBlockingActivity";
    private static final String SINGLE_USER_PAYLOAD = "com.tinder.userblocking.internal.UserBlockingPayload$SingleUser";
    private static final String BLOCKING_SOURCE_ENUM = "com.tinder.userblockingmodel.analytics.UserBlockingSource";
    private static final String BLOCKING_ENTERED_ENUM = "com.tinder.userblockingmodel.usecase.UserBlockingSourceEnteredFrom";

    private static volatile int cachedBlockIconId = -1;
    private static volatile int cachedBlockDescId = -1;
    private static final AtomicBoolean BYPASS_NEXT_SUPER_LIKE_CONFIRM = new AtomicBoolean(false);
    private static final AtomicBoolean BYPASS_NEXT_PASS_CONFIRM = new AtomicBoolean(false);

    private TinderBlockButton() {
    }

    private static boolean isFirstImpressionButton(View view) {
        return view != null && FIRST_IMPRESSION_CLASS.equals(view.getClass().getName());
    }

    public static Integer overrideIconRes(View view, Integer originalRes) {
        if (!isFirstImpressionButton(view)) return originalRes;
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.BLOCK_USER_BUTTON)) return originalRes;
        int id = resolveBlockIconId(view.getContext());
        if (id != 0) {
            TinderHooks.recordHit(TinderPatchFeature.BLOCK_USER_BUTTON.featureId);
            return id;
        }
        return originalRes;
    }

    public static Integer overrideIconTint(View view, Integer originalTint) {
        if (!isFirstImpressionButton(view)) return originalTint;
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.BLOCK_USER_BUTTON)) return originalTint;
        return -1;
    }

    public static boolean overrideContentDescription(View view) {
        if (!isFirstImpressionButton(view)) return false;
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.BLOCK_USER_BUTTON)) return false;
        try {
            Context ctx = view.getContext();
            int resId = resolveBlockDescId(ctx);
            String desc = resId != 0
                    ? ctx.getString(resId)
                    : TinderI18n.t("Block user", "Chặn người dùng");
            view.setContentDescription(desc);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int resolveBlockIconId(Context ctx) {
        int cached = cachedBlockIconId;
        if (cached > 0) return cached;
        if (ctx == null) return 0;
        try {
            int id = ctx.getResources().getIdentifier("ds_icon_block", "drawable", ctx.getPackageName());
            if (id != 0) cachedBlockIconId = id;
            return id;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int resolveBlockDescId(Context ctx) {
        int cached = cachedBlockDescId;
        if (cached > 0) return cached;
        if (ctx == null) return 0;
        try {
            int id = ctx.getResources().getIdentifier("sparks_action_block_user", "string", ctx.getPackageName());
            if (id != 0) cachedBlockDescId = id;
            return id;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Intercepts GamepadView listener events (Function1.invoke(Object)):
     * 1. Tracks swipe stats (Like / Pass / SuperLike / Rewind).
     * 2. Optionally confirms Super Like taps before dispatching.
     * 3. Repurposes OnFirstImpressionClick to open Tinder's native UserBlockingActivity for the top card.
     *
     * @return true if the event was consumed and caller should return Kotlin Unit immediately.
     */
    public static boolean handleGamepadEvent(Object listener, Object fragment, Object event) {
        if (event == null) return false;
        String eventStr;
        try {
            eventStr = String.valueOf(event);
        } catch (Throwable ignored) {
            return false;
        }

        if (eventStr.startsWith("OnLikeClick")) {
            if (TinderSettings.isFeatureActive(TinderPatchFeature.SWIPE_STATS)) {
                TinderSwipeStats.recordLike();
                TinderHooks.recordHit(TinderPatchFeature.SWIPE_STATS.featureId);
            }
            TinderWaveVController.recordSessionSwipe(TinderRuntime.getTopHostActivity());
            return false;
        }
        if (eventStr.startsWith("OnPassClick")) {
            if (TinderSettings.isFeatureActive(TinderPatchFeature.PASS_UNMATCH_CONFIRM_GUARD)) {
                if (BYPASS_NEXT_PASS_CONFIRM.compareAndSet(true, false)) {
                    if (TinderSettings.isFeatureActive(TinderPatchFeature.SWIPE_STATS)) {
                        TinderSwipeStats.recordPass();
                        TinderHooks.recordHit(TinderPatchFeature.SWIPE_STATS.featureId);
                    }
                    TinderWaveVController.recordSessionSwipe(TinderRuntime.getTopHostActivity());
                    return false;
                }
                if (showPassConfirmDialog(listener, fragment, event)) {
                    TinderHooks.recordHit(TinderPatchFeature.PASS_UNMATCH_CONFIRM_GUARD.featureId);
                    return true;
                }
            }
            if (TinderSettings.isFeatureActive(TinderPatchFeature.SWIPE_STATS)) {
                TinderSwipeStats.recordPass();
                TinderHooks.recordHit(TinderPatchFeature.SWIPE_STATS.featureId);
            }
            TinderWaveVController.recordSessionSwipe(TinderRuntime.getTopHostActivity());
            return false;
        }
        if (eventStr.startsWith("OnSuperLikeClick") || eventStr.startsWith("OnSuperLikeSwipe")) {
            boolean confirmBase = TinderSettings.isFeatureActive(TinderPatchFeature.CONFIRM_SUPER_LIKE);
            boolean confirmWaveV = TinderWaveVController.isAccidentalSuperLikeGuardActive();
            if (confirmBase || confirmWaveV) {
                if (BYPASS_NEXT_SUPER_LIKE_CONFIRM.compareAndSet(true, false)) {
                    if (TinderSettings.isFeatureActive(TinderPatchFeature.SWIPE_STATS)) {
                        TinderSwipeStats.recordSuperLike();
                    }
                    TinderWaveVController.recordSessionSwipe(TinderRuntime.getTopHostActivity());
                    return false;
                }
                if (showSuperLikeConfirmDialog(listener, fragment, event)) {
                    if (confirmBase) {
                        TinderHooks.recordHit(TinderPatchFeature.CONFIRM_SUPER_LIKE.featureId);
                    }
                    if (confirmWaveV) {
                        TinderHooks.recordHit(TinderPatchFeature.TINDER_ACCIDENTAL_SUPERLIKE_GUARD.featureId);
                    }
                    return true;
                }
            }
            if (TinderSettings.isFeatureActive(TinderPatchFeature.SWIPE_STATS)) {
                TinderSwipeStats.recordSuperLike();
            }
            TinderWaveVController.recordSessionSwipe(TinderRuntime.getTopHostActivity());
            return false;
        }
        if (eventStr.startsWith("OnFirstImpressionClick")) {
            if (!TinderSettings.isFeatureActive(TinderPatchFeature.BLOCK_USER_BUTTON)) {
                return false;
            }
            if (launchBlockFlowForTopRec(fragment)) {
                TinderHooks.recordHit(TinderPatchFeature.BLOCK_USER_BUTTON.featureId);
                return true;
            }
            // If card isn't a blockable user profile (e.g., empty deck), swallow safely so First Impression paywall doesn't pop.
            return true;
        }
        return false;
    }

    private static boolean showPassConfirmDialog(Object listener, Object fragment, Object event) {
        Context ctx = resolveContext(fragment);
        if (!(ctx instanceof Activity)) return false;
        Activity act = (Activity) ctx;
        if (act.isFinishing() || act.isDestroyed()) return false;
        try {
            AlertDialog dialog = new AlertDialog.Builder(act)
                    .setTitle(TinderI18n.t("Confirm Pass", "Xác nhận Bỏ qua (Pass)"))
                    .setMessage(TinderI18n.t(
                            "Pass on this profile?",
                            "Bạn có chắc muốn bỏ qua hồ sơ này?"))
                    .setNegativeButton(TinderI18n.t("Cancel", "Hủy"), null)
                    .setPositiveButton(TinderI18n.t("Pass", "Bỏ qua"), (d, w) -> {
                        try {
                            BYPASS_NEXT_PASS_CONFIRM.set(true);
                            Method invoke = listener.getClass().getMethod("invoke", Object.class);
                            invoke.invoke(listener, event);
                        } catch (Throwable e) {
                            BYPASS_NEXT_PASS_CONFIRM.set(false);
                            TinderLogger.warn("Re-dispatch Pass failed", e);
                        }
                    })
                    .create();
            TinderAppLock.secureDialog(dialog);
            TinderAppLock.trackOwnedDialog(dialog);
            dialog.show();
            return true;
        } catch (Throwable e) {
            TinderLogger.warn("Pass confirm dialog failed", e);
            return false;
        }
    }

    private static boolean showSuperLikeConfirmDialog(Object listener, Object fragment, Object event) {
        Context ctx = resolveContext(fragment);
        if (!(ctx instanceof Activity)) return false;
        Activity act = (Activity) ctx;
        if (act.isFinishing() || act.isDestroyed()) return false;
        try {
            AlertDialog dialog = new AlertDialog.Builder(act)
                    .setTitle(TinderI18n.t("Confirm Super Like", "Xác nhận Super Like"))
                    .setMessage(TinderI18n.t(
                            "Send a Super Like to this profile?",
                            "Bạn có chắc muốn gửi Super Like cho hồ sơ này?"))
                    .setNegativeButton(TinderI18n.t("Cancel", "Hủy"), null)
                    .setPositiveButton(TinderI18n.t("Send Super Like", "Gửi Super Like"), (d, w) -> {
                        try {
                            BYPASS_NEXT_SUPER_LIKE_CONFIRM.set(true);
                            Method invoke = listener.getClass().getMethod("invoke", Object.class);
                            invoke.invoke(listener, event);
                        } catch (Throwable e) {
                            BYPASS_NEXT_SUPER_LIKE_CONFIRM.set(false);
                            TinderLogger.warn("Re-dispatch Super Like failed", e);
                        }
                    })
                    .create();
            TinderAppLock.secureDialog(dialog);
            TinderAppLock.trackOwnedDialog(dialog);
            dialog.show();
            return true;
        } catch (Throwable e) {
            TinderLogger.warn("Super Like confirm dialog failed", e);
            return false;
        }
    }

    private static boolean launchBlockFlowForTopRec(Object fragment) {
        Context ctx = resolveContext(fragment);
        if (ctx == null) return false;
        try {
            String[] recInfo = findTopUserRecIdAndName(fragment);
            if (recInfo == null || recInfo[0] == null || recInfo[1] == null) {
                TinderLogger.info("Block button: no active single-user rec on top of stack");
                return false;
            }
            String userId = recInfo[0];
            String userName = recInfo[1];

            ClassLoader cl = ctx.getClassLoader();
            Class<?> actCls = Class.forName(USER_BLOCKING_ACTIVITY, false, cl);
            Class<?> payloadCls = Class.forName(SINGLE_USER_PAYLOAD, false, cl);
            Class<?> sourceEnum = Class.forName(BLOCKING_SOURCE_ENUM, false, cl);
            Class<?> enteredEnum = Class.forName(BLOCKING_ENTERED_ENUM, false, cl);

            @SuppressWarnings({"unchecked", "rawtypes"})
            Object srcProfile = Enum.valueOf((Class<Enum>) sourceEnum, "PROFILE");
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object enteredRec = Enum.valueOf((Class<Enum>) enteredEnum, "REC");

            Constructor<?> ctor = payloadCls.getConstructor(String.class, String.class, sourceEnum, enteredEnum);
            Parcelable payload = (Parcelable) ctor.newInstance(userName, userId, srcProfile, enteredRec);

            Intent intent = new Intent(ctx, actCls);
            intent.putExtra("key_payload", payload);
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
            TinderLogger.info("Launched native UserBlockingActivity from swipe deck");
            return true;
        } catch (Throwable e) {
            TinderLogger.warn("Block user flow reflection failed", e);
            return false;
        }
    }

    private static Context resolveContext(Object fragment) {
        if (fragment == null) return null;
        try {
            Method getActivity = fragment.getClass().getMethod("getActivity");
            Object act = getActivity.invoke(fragment);
            if (act instanceof Context) return (Context) act;
        } catch (Throwable ignored) {
        }
        try {
            Method getContext = fragment.getClass().getMethod("getContext");
            Object ctx = getContext.invoke(fragment);
            if (ctx instanceof Context) return (Context) ctx;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static final int MAX_REC_SCAN_NODES = 192;

    /**
     * Safely locates the current top UserRec (getId() + getName() + user RecType) inside MainCardStackRecsViewFragment's
     * ViewModel StateFlow / Lazy / LiveData without invoking arbitrary R8 methods or hardcoding obfuscated names.
     */
    private static String[] findTopUserRecIdAndName(Object fragment) {
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        int[] budget = new int[]{MAX_REC_SCAN_NODES};
        return searchForRec(fragment, 0, seen, budget);
    }

    private static boolean isAllowedValueHolder(Class<?> cls) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            String n = c.getName();
            if ("androidx.lifecycle.LiveData".equals(n) || "androidx.lifecycle.MutableLiveData".equals(n)) {
                return true;
            }
            for (Class<?> iface : c.getInterfaces()) {
                String iname = iface.getName();
                if ("kotlinx.coroutines.flow.StateFlow".equals(iname)
                        || "kotlinx.coroutines.flow.MutableStateFlow".equals(iname)
                        || "kotlin.Lazy".equals(iname)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String[] searchForRec(Object obj, int depth, IdentityHashMap<Object, Boolean> seen, int[] budget) {
        if (obj == null || depth > 5 || budget[0]-- <= 0 || seen.put(obj, Boolean.TRUE) != null) return null;

        // 1. Direct check: does this object expose getId():String, getName():String, and a user RecType?
        String[] direct = tryExtractRec(obj);
        if (direct != null) return direct;

        // 2. Inspect ONLY the top card (index 0) of List/Collection containers so we never pick a stale/background card.
        if (obj instanceof List) {
            List<?> list = (List<?>) obj;
            if (!list.isEmpty()) {
                return searchForRec(list.get(0), depth + 1, seen, budget);
            }
            return null;
        }
        if (obj instanceof Collection) {
            Iterator<?> it = ((Collection<?>) obj).iterator();
            if (it.hasNext()) {
                return searchForRec(it.next(), depth + 1, seen, budget);
            }
            return null;
        }

        if (obj instanceof Context || obj instanceof View || obj instanceof ClassLoader || obj instanceof Class) {
            return null;
        }

        Class<?> cls = obj.getClass();
        String clsName = cls.getName();
        if (clsName.startsWith("java.") || clsName.startsWith("javax.")
                || clsName.startsWith("android.")
                || clsName.startsWith("dagger.")
                || clsName.startsWith("com.google.")
                || (clsName.startsWith("androidx.") && !clsName.startsWith("androidx.lifecycle."))) {
            return null;
        }

        // 3. Strictly allowlisted pure getter invocation: getValue() ONLY on StateFlow / Lazy / LiveData.
        if (isAllowedValueHolder(cls)) {
            try {
                Method getValue = cls.getMethod("getValue");
                Object val = getValue.invoke(obj);
                if (val != null) {
                    String[] hit = searchForRec(val, depth + 1, seen, budget);
                    if (hit != null) return hit;
                }
            } catch (Throwable ignored) {
            }
        }

        // 4. Pure field-only traversal (zero arbitrary method invocation).
        for (Field f : cls.getDeclaredFields()) {
            if (budget[0] <= 0) break;
            if (Modifier.isStatic(f.getModifiers())) continue;
            Class<?> ft = f.getType();
            if (ft.isPrimitive() || ft == String.class || ft.isEnum()) continue;
            try {
                f.setAccessible(true);
                Object val = f.get(obj);
                if (val != null) {
                    String[] hit = searchForRec(val, depth + 1, seen, budget);
                    if (hit != null) return hit;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String[] tryExtractRec(Object candidate) {
        try {
            Class<?> c = candidate.getClass();
            Method getType = c.getMethod("getType");
            if (!"com.tinder.library.recs.model.RecType".equals(getType.getReturnType().getName())) {
                return null;
            }
            Object recTypeVal = getType.invoke(candidate);
            if (recTypeVal == null) return null;
            String typeName = String.valueOf(recTypeVal).toUpperCase(Locale.ROOT);
            // Strictly accept real user profile recs; reject AD, BRAND, BOOST, PROMO, etc.
            if (!typeName.contains("USER") && !typeName.contains("TOP_PICK")) {
                return null;
            }
            Method getId = c.getMethod("getId");
            Method getName = c.getMethod("getName");
            Object id = getId.invoke(candidate);
            Object name = getName.invoke(candidate);
            if (id instanceof String && !((String) id).isEmpty()
                    && name instanceof String && !((String) name).isEmpty()) {
                return new String[]{(String) id, (String) name};
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
