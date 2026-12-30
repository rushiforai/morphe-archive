package dev.electroundead.gboardvoice;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class VoiceSpacebarRuntime {
    private static final String TAG = "GboardVoice.Spacebar";
    private static final String SOFT_KEY_VIEW_CLASS =
            "com.google.android.libraries.inputmethod.widgets.SoftKeyView";
    private static final String SOFT_KEY_DEF_CLASS =
            "com.google.android.libraries.inputmethod.metadata.SoftKeyDef";
    private static final String ACTION_DEF_CLASS =
            "com.google.android.libraries.inputmethod.metadata.ActionDef";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long HOLD_DELAY_MS = 260L;

    private static boolean sHoldingVoice = false;
    private static boolean sDispatchingCancel = false;
    private static float sDownX;
    private static float sDownY;
    private static Runnable sHoldRunnable;

    private static volatile SpaceKeyHandles sHandles;
    private static volatile boolean sHandlesResolved = false;

    private VoiceSpacebarRuntime() {}

    /** Wired by VoiceSpacebarHookPatch at patch time as fallback to Gboard's internal voice trigger. */
    public static boolean dispatchVoiceImeViaGboard(InputMethodService ims) {
        return false;
    }

    public static void afterSoftKeyBind(View softKeyView) {
        if (softKeyView == null) return;
        Context ctx = softKeyView.getContext();
        VoiceRuntime.seedAppContext(ctx);
        String name = resolveViewIdName(softKeyView);
        if (name != null && VoiceSettings.isHideHeaderMic(ctx)
                && ("key_pos_header_voice".equals(name) || "key_pos_header_power_key".equals(name))) {
            CharSequence desc = softKeyView.getContentDescription();
            String descLower = desc != null ? desc.toString().toLowerCase(Locale.ROOT) : "";
            if ("key_pos_header_voice".equals(name)
                    || descLower.contains("voice")
                    || descLower.contains("голос")) {
                softKeyView.setVisibility(View.INVISIBLE);
                softKeyView.setEnabled(false);
            }
        }
    }

    public static boolean onHolderTouch(View holder, MotionEvent event) {
        if (holder == null || event == null || sDispatchingCancel) return false;
        Context ctx = holder.getContext();
        VoiceRuntime.seedAppContext(ctx);
        if (!VoiceSettings.isSpacebarVoiceEnabled(ctx) || !VoiceSettings.isInterceptEnabled(ctx)) {
            return false;
        }

        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            float rawX = event.getRawX();
            float rawY = event.getRawY();
            View hitKey = findSoftKeyViewAt(holder, true, rawX, rawY, new int[2]);
            if (hitKey == null || !isSpaceSoftKey(hitKey)) {
                return false;
            }
            int[] spaceLoc = new int[2];
            hitKey.getLocationOnScreen(spaceLoc);
            float sx = Math.abs(hitKey.getScaleX());
            float sy = Math.abs(hitKey.getScaleY());
            float visualW = sx > 0f ? hitKey.getWidth() * sx : hitKey.getWidth();
            float visualH = sy > 0f ? hitKey.getHeight() * sy : hitKey.getHeight();
            float localX = rawX - spaceLoc[0];
            float localY = rawY - spaceLoc[1];
            boolean inRightHalf = localX >= visualW * 0.55f && localX <= visualW
                    && localY >= 0 && localY <= visualH;
            if (!inRightHalf) {
                return false;
            }

            sDownX = rawX;
            sDownY = rawY;
            sHoldingVoice = false;
            cancelHoldTimer();
            final View spaceKey = hitKey;
            sHoldRunnable = () -> {
                sHoldingVoice = true;
                try {
                    sDispatchingCancel = true;
                    long now = android.os.SystemClock.uptimeMillis();
                    MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0);
                    holder.dispatchTouchEvent(cancel);
                    cancel.recycle();
                } catch (Throwable ignored) {
                } finally {
                    sDispatchingCancel = false;
                }
                Log.i(TAG, "Spacebar PTT hold triggered");
                spaceKey.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                VoiceRuntime.startFromSpacebar(ctx);
            };
            MAIN.postDelayed(sHoldRunnable, HOLD_DELAY_MS);
            return false;
        }
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            if (!sHoldingVoice) {
                cancelHoldTimer();
            }
            return sHoldingVoice;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            if (!sHoldingVoice && sHoldRunnable != null) {
                float dx = Math.abs(event.getRawX() - sDownX);
                float dy = Math.abs(event.getRawY() - sDownY);
                if (dx > 24f || dy > 24f) {
                    cancelHoldTimer();
                }
            }
            return sHoldingVoice;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            cancelHoldTimer();
            if (sHoldingVoice) {
                sHoldingVoice = false;
                Log.i(TAG, "Spacebar PTT released");
                // Push-to-talk: releasing the spacebar always stops and inserts.
                VoiceRuntime.stopFromSpacebar();
                return true;
            }
        }
        return false;
    }

    private static void cancelHoldTimer() {
        if (sHoldRunnable != null) {
            MAIN.removeCallbacks(sHoldRunnable);
            sHoldRunnable = null;
        }
    }

    private static View findSoftKeyViewAt(
            View root, boolean isRootHolder, float rawX, float rawY, int[] loc) {
        if (root == null || root.getVisibility() != View.VISIBLE || !root.isShown()) {
            return null;
        }
        if (isSoftKeyViewInstance(root)) {
            return containsRawPoint(root, rawX, rawY, loc) ? root : null;
        }
        if (root instanceof ViewGroup vg) {
            if (!isRootHolder && vg.getClipChildren() && !containsRawPoint(root, rawX, rawY, loc)) {
                return null;
            }
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View match = findSoftKeyViewAt(vg.getChildAt(i), false, rawX, rawY, loc);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static boolean containsRawPoint(View view, float rawX, float rawY, int[] loc) {
        int w = view.getWidth();
        int h = view.getHeight();
        if (w <= 0 || h <= 0) return false;
        float sx = Math.abs(view.getScaleX());
        float sy = Math.abs(view.getScaleY());
        float vw = sx > 0f ? w * sx : w;
        float vh = sy > 0f ? h * sy : h;
        view.getLocationOnScreen(loc);
        return rawX >= loc[0] && rawX < loc[0] + vw && rawY >= loc[1] && rawY < loc[1] + vh;
    }

    private static boolean isSoftKeyViewInstance(View view) {
        if (view == null) return false;
        for (Class<?> c = view.getClass(); c != null; c = c.getSuperclass()) {
            if (SOFT_KEY_VIEW_CLASS.equals(c.getName())) return true;
        }
        return false;
    }

    private static boolean isSpaceSoftKey(View softKeyView) {
        if (softKeyView == null || softKeyView.getWidth() <= 0 || softKeyView.getHeight() <= 0) {
            return false;
        }
        // Spacebar is always wider than it is tall; fast-reject square/tall keys.
        if (softKeyView.getWidth() <= softKeyView.getHeight()) {
            return false;
        }
        // 1. Primary version-independent check: SoftKeyDef PRESS action has KeyEvent.KEYCODE_SPACE (62).
        SpaceKeyHandles h = getHandles(softKeyView.getClass().getClassLoader());
        if (h != null && h.isSpaceKey(softKeyView)) {
            return true;
        }
        // 2. Fallback by id, tag, or description.
        String idName = resolveViewIdName(softKeyView);
        if (idName != null && ("key_pos_space".equals(idName) || idName.contains("space_bar"))) {
            return true;
        }
        if (hasSpaceBarTag(softKeyView, 3)) {
            return true;
        }
        if (softKeyView.getWidth() >= softKeyView.getHeight() * 2) {
            CharSequence desc = softKeyView.getContentDescription();
            if (desc != null) {
                String d = desc.toString().toLowerCase(Locale.ROOT);
                if (d.contains("space") || d.contains("пробел")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasSpaceBarTag(View v, int depth) {
        if (v == null || depth < 0) return false;
        Object tag = v.getTag();
        if (tag instanceof CharSequence cs) {
            String t = cs.toString();
            if (".space_bar".equals(t) || t.startsWith(".space_bar.") || t.contains(".space_bar")) {
                return true;
            }
        }
        if (depth > 0 && v instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasSpaceBarTag(vg.getChildAt(i), depth - 1)) return true;
            }
        }
        return false;
    }

    private static SpaceKeyHandles getHandles(ClassLoader cl) {
        if (sHandlesResolved) return sHandles;
        if (cl == null) return null;
        synchronized (VoiceSpacebarRuntime.class) {
            if (sHandlesResolved) return sHandles;
            try {
                sHandles = SpaceKeyHandles.discover(cl);
                if (sHandles != null) {
                    Log.i(TAG, "SpaceKeyHandles discovered: skdFields=" + sHandles.softKeyDefFields.size()
                            + ", lookups=" + sHandles.pressLookups.size()
                            + ", entryFields=" + sHandles.actionEntriesFields.size());
                } else {
                    Log.w(TAG, "SpaceKeyHandles discovery returned null");
                }
            } catch (Throwable t) {
                Log.w(TAG, "SpaceKeyHandles reflection discovery failed", t);
                sHandles = null;
            }
            sHandlesResolved = true;
            return sHandles;
        }
    }

    private static final class ActionLookup {
        final Method method;
        final Object pressEnumValue;
        final List<Field> actionTypeFields;

        ActionLookup(Method method, Object pressEnumValue, List<Field> actionTypeFields) {
            this.method = method;
            this.pressEnumValue = pressEnumValue;
            this.actionTypeFields = actionTypeFields;
        }
    }

    /**
     * Discovers SoftKeyView -> SoftKeyDef -> ActionDef(PRESS) -> keycode fields dynamically by
     * non-obfuscated Gboard metadata types (no hardcoded obfuscated class/field/method names).
     * Inspects ALL matching lookup methods and ALL List/array container fields on ActionDef so
     * reflection field ordering or multiple List fields (e.g., d + n in Gboard 18.8.3) never miss.
     */
    private static final class SpaceKeyHandles {
        final List<Field> softKeyDefFields;
        final List<ActionLookup> pressLookups;
        final List<Field> actionEntriesFields;
        final Map<Class<?>, List<Field>> intFieldsCache = new ConcurrentHashMap<>();

        SpaceKeyHandles(
                List<Field> softKeyDefFields,
                List<ActionLookup> pressLookups,
                List<Field> actionEntriesFields) {
            this.softKeyDefFields = softKeyDefFields;
            this.pressLookups = pressLookups;
            this.actionEntriesFields = actionEntriesFields;
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        static SpaceKeyHandles discover(ClassLoader cl) throws Throwable {
            Class<?> skvClass = Class.forName(SOFT_KEY_VIEW_CLASS, false, cl);
            Class<?> skdClass = Class.forName(SOFT_KEY_DEF_CLASS, false, cl);
            Class<?> adClass = Class.forName(ACTION_DEF_CLASS, false, cl);

            List<Field> skdFields = new ArrayList<>();
            for (Field f : skvClass.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == skdClass) {
                    f.setAccessible(true);
                    skdFields.add(f);
                }
            }
            if (skdFields.isEmpty()) return null;

            List<ActionLookup> lookups = new ArrayList<>();
            for (Method m : skdClass.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                if (m.getReturnType() != adClass || m.getParameterCount() != 1) continue;
                Class<?> pType = m.getParameterTypes()[0];
                if (!pType.isEnum()) continue;
                try {
                    Object press = Enum.valueOf((Class<? extends Enum>) pType.asSubclass(Enum.class), "PRESS");
                    m.setAccessible(true);
                    List<Field> adTypeFields = new ArrayList<>();
                    for (Field adf : adClass.getDeclaredFields()) {
                        if (!Modifier.isStatic(adf.getModifiers()) && adf.getType() == pType) {
                            adf.setAccessible(true);
                            adTypeFields.add(adf);
                        }
                    }
                    lookups.add(new ActionLookup(m, press, adTypeFields));
                } catch (IllegalArgumentException ignored) {
                }
            }
            if (lookups.isEmpty()) return null;

            List<Field> entryFields = new ArrayList<>();
            for (Field f : adClass.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (List.class.isAssignableFrom(ft)) {
                    f.setAccessible(true);
                    entryFields.add(f);
                } else if (ft.isArray()) {
                    Class<?> comp = ft.getComponentType();
                    if (comp != null
                            && !comp.isPrimitive()
                            && !CharSequence.class.isAssignableFrom(comp)
                            && !comp.isEnum()) {
                        f.setAccessible(true);
                        entryFields.add(f);
                    }
                }
            }
            if (entryFields.isEmpty()) return null;

            return new SpaceKeyHandles(skdFields, lookups, entryFields);
        }

        boolean isSpaceKey(View softKeyView) {
            try {
                for (Field skdField : softKeyDefFields) {
                    Object skd = skdField.get(softKeyView);
                    if (skd == null) continue;
                    for (ActionLookup lookup : pressLookups) {
                        Object actionDef = lookup.method.invoke(skd, lookup.pressEnumValue);
                        if (actionDef == null) continue;
                        if (!matchesPressAction(actionDef, lookup)) continue;
                        if (actionDefHasSpaceKeycode(actionDef)) {
                            return true;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            return false;
        }

        private boolean matchesPressAction(Object actionDef, ActionLookup lookup) throws IllegalAccessException {
            if (lookup.actionTypeFields.isEmpty()) return true;
            for (Field f : lookup.actionTypeFields) {
                if (f.get(actionDef) == lookup.pressEnumValue) return true;
            }
            return false;
        }

        private boolean actionDefHasSpaceKeycode(Object actionDef) throws IllegalAccessException {
            for (Field field : actionEntriesFields) {
                Object rawEntries = field.get(actionDef);
                Object first = null;
                if (rawEntries instanceof List<?> list && !list.isEmpty()) {
                    first = list.get(0);
                } else if (rawEntries != null && rawEntries.getClass().isArray() && Array.getLength(rawEntries) > 0) {
                    first = Array.get(rawEntries, 0);
                }
                if (first == null
                        || first instanceof CharSequence
                        || first instanceof Number
                        || first instanceof Boolean
                        || first instanceof Enum<?>) {
                    continue;
                }
                List<Field> intFields = getIntFields(first.getClass());
                for (Field intField : intFields) {
                    if (intField.getInt(first) == KeyEvent.KEYCODE_SPACE) {
                        return true;
                    }
                }
            }
            return false;
        }

        private List<Field> getIntFields(Class<?> cls) {
            return intFieldsCache.computeIfAbsent(cls, c -> {
                List<Field> list = new ArrayList<>();
                for (Class<?> cur = c; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
                    for (Field f : cur.getDeclaredFields()) {
                        if (!Modifier.isStatic(f.getModifiers()) && f.getType() == int.class) {
                            f.setAccessible(true);
                            list.add(f);
                        }
                    }
                }
                return list;
            });
        }
    }

    private static String resolveViewIdName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return null;
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
