package com.waze.gw;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Triggers native Waze alert lifecycle callbacks ({@code onAlertStartNTV}, {@code playSoundNTV},
 * {@code onAlertEndNTV}, {@code playZoneAlertExitSoundNTV}) while Waze runs headlessly under an
 * API-owned background session (e.g. auto-started by Google Maps Mod without {@code MainActivity}).
 *
 * <p>Waze's C++ {@code AlertsService} only plays audio when the Java alert collector calls
 * {@code onAlertStartNTV}. Without a UI activity attached, alerts still reach
 * {@code AlerterNativeManager.b} (and Maps' alert rail), but stay silent. This helper bridges
 * that gap only while {@code BackgroundSession.isApiOwned() && !BackgroundAudioGate.isMuted()},
 * and clears its state immediately on user takeover, Android Auto connect, mute, or lease expiry.
 */
public final class HeadlessAlertAudio {
    private static final String TAG = "WazeGW-HeadlessAudio";

    static final int ZONE_BEFORE = 0;
    static final int ZONE_IN = 1;
    static final int ZONE_LEFT = 2;

    static final int ZONE_ACTION_NONE = 0;
    static final int ZONE_ACTION_ENTER = 1;
    static final int ZONE_ACTION_EXIT = 2;

    static final int MAX_TRACKED = 128;

    private static final Tracker TRACKER = new Tracker(MAX_TRACKED);

    private static volatile Method repoGetDescriptorsList;
    private static volatile Method descGetAlertId;
    private static volatile Method descGetInfo;
    private static volatile Method descGetTriggerDistance;
    private static volatile Method descHasZoneAlertData;
    private static volatile Method descGetZoneAlertData;
    private static volatile Method zoneGetStateValue;
    private static volatile Method infoGetAlertId;
    private static volatile Method infoHasValidationResult;
    private static volatile Method infoGetValidationResult;
    private static volatile Method infoHasRequireDistanceInRange;
    private static volatile Method infoGetRequireDistanceInRange;
    private static volatile Method vrGetIsValid;
    private static volatile Method vrHasDistanceMeters;
    private static volatile Method vrGetDistanceMeters;
    private static volatile Method idGetProviderId;
    private static volatile Method idGetUniqueId;
    private static volatile Field managerDispatcher;
    private static volatile Method enqueue;
    private static volatile Method mgrStart;
    private static volatile Method mgrPlaySound;
    private static volatile Method mgrEnd;
    private static volatile Method mgrZoneExit;

    private HeadlessAlertAudio() { }

    /**
     * Mirrors Waze's {@code com.waze.alerters.a.o} trigger check. In {@code com.b.b.a.u#d},
     * an absent {@code requireDistanceInRange} proto field defaults to {@code true}.
     */
    static boolean shouldTriggerRegular(
            boolean isValid,
            boolean hasRequireDistanceInRange,
            boolean requireDistanceInRange,
            boolean hasDistanceMeters,
            int distanceMeters,
            int triggerDistanceMeters) {
        if (!isValid) return false;
        boolean requireInRange = !hasRequireDistanceInRange || requireDistanceInRange;
        if (!requireInRange) return true;
        return hasDistanceMeters && distanceMeters <= triggerDistanceMeters;
    }

    static boolean isSessionEligible(
            long ownerToken,
            long remainingLeaseMs,
            boolean pendingShutdown,
            boolean muteRequested,
            boolean userPresent) {
        return ownerToken != 0L
                && remainingLeaseMs > 0L
                && !pendingShutdown
                && !muteRequested
                && !userPresent;
    }

    static boolean isMethodCachedFor(Method method, Class<?> receiverClass) {
        return method != null && receiverClass != null
                && method.getDeclaringClass().isAssignableFrom(receiverClass);
    }

    @FunctionalInterface
    interface Callback {
        void run() throws ReflectiveOperationException;
    }

    static void clear() {
        TRACKER.clear();
    }

    /** Called from {@code AlerterNativeManager.b} right after {@code Gateway.onAlerts}. */
    public static void onRepositoryUpdate(Object alerterManager, Object repository) {
        try {
            if (alerterManager == null || repository == null || !Gateway.modEnabled()) return;
            long generation = BackgroundSession.headlessAudioGeneration();
            if (generation == 0) return;
            enqueue(alerterManager, () -> applyRepository(alerterManager, repository, generation));
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Cannot queue headless alert update", error);
        }
    }

    private static void applyRepository(Object alerterManager, Object repository, long generation) {
        try {
            if (generation != BackgroundSession.headlessAudioGeneration()) return;
            List<?> descriptors = getDescriptorsList(repository);
            if (descriptors == null) return;

            Set<String> presentKeys = new LinkedHashSet<String>();
            for (int i = 0; i < descriptors.size(); i++) {
                Object desc = descriptors.get(i);
                if (desc == null || CustomNativeAlerts.isCustomDescriptor(desc)) continue;

                Object info = invokeCached(desc, descGetInfo, "getInfo", 0);
                if (info == null) continue;

                Object alertId = invokeCached(desc, descGetAlertId, "getAlertId", 1);
                String key = keyFromAlerterId(alertId);
                if (key == null) {
                    alertId = invokeCached(info, infoGetAlertId, "getAlertId", 2);
                    key = keyFromAlerterId(alertId);
                }
                if (key == null || alertId == null) continue;
                presentKeys.add(key);
                final Object id = alertId;
                final String alertKey = key;

                if (invokeBoolean(desc, getDescHasZoneMethod(desc.getClass()))) {
                    Object zoneData = invokeCached(desc, descGetZoneAlertData, "getZoneAlertData", 3);
                    int zoneState = zoneData == null
                            ? -1
                            : invokeInt(zoneData, getZoneStateMethod(zoneData.getClass()));
                    BackgroundSession.runHeadlessAudio(generation, () -> {
                        int action = TRACKER.onZoneState(alertKey, id, zoneState);
                        if (action == ZONE_ACTION_ENTER) {
                            byte[] bytes = serializeId(id);
                            invokeManagerStart(alerterManager, bytes);
                            FamiliarHazardAudio.shouldPlayOnStart(id);
                            invokeManagerPlaySound(alerterManager, bytes);
                            Log.i(TAG, "headless zone enter " + readableKey(alertKey));
                        } else if (action == ZONE_ACTION_EXIT) {
                            invokeManagerZoneExit(alerterManager);
                            invokeManagerEnd(alerterManager, serializeId(id));
                            FamiliarHazardAudio.onAlertEnded(id);
                            Log.i(TAG, "headless zone exit " + readableKey(alertKey));
                        }
                    });
                    continue;
                }

                boolean hasVr = invokeBoolean(info, getInfoHasVrMethod(info.getClass()));
                Object vr = hasVr ? invokeCached(info, infoGetValidationResult, "getValidationResult", 4) : null;
                boolean isValid = vr != null && invokeBoolean(vr, getVrIsValidMethod(vr.getClass()));
                boolean hasDist = vr != null && invokeBoolean(vr, getVrHasDistMethod(vr.getClass()));
                int distM = hasDist
                        ? invokeInt(vr, getVrGetDistMethod(vr.getClass()))
                        : Integer.MAX_VALUE;
                int triggerM = invokeInt(desc, getDescTriggerDistMethod(desc.getClass()));
                boolean hasReq = invokeBoolean(info, getInfoHasReqRangeMethod(info.getClass()));
                boolean reqInRange = hasReq && invokeBoolean(info, getInfoGetReqRangeMethod(info.getClass()));

                if (shouldTriggerRegular(isValid, hasReq, reqInRange, hasDist, distM, triggerM)) {
                    BackgroundSession.runHeadlessAudio(generation, () -> {
                        if (!TRACKER.markRegularStarted(alertKey, id)) return;
                        byte[] bytes = serializeId(id);
                        invokeManagerStart(alerterManager, bytes);
                        if (FamiliarHazardAudio.shouldPlayOnStart(id)) {
                            invokeManagerPlaySound(alerterManager, bytes);
                        }
                        Log.i(TAG, "headless alert start " + readableKey(alertKey)
                                + " dist=" + distM + " trigger=" + triggerM);
                    });
                }
            }

            List<Object> ended = TRACKER.collectDisappeared(presentKeys);
            for (int i = 0; i < ended.size(); i++) {
                Object endedId = ended.get(i);
                BackgroundSession.runHeadlessAudio(generation, () -> {
                    invokeManagerEnd(alerterManager, serializeId(endedId));
                    FamiliarHazardAudio.onAlertEnded(endedId);
                });
            }
        } catch (Throwable error) {
            Log.w(TAG, "onRepositoryUpdate failed", error);
        }
    }

    private static String readableKey(String key) {
        return key == null ? "<null>" : key.replace('\u0000', ':');
    }

    private static List<?> getDescriptorsList(Object repository) throws Exception {
        Class<?> cls = repository.getClass();
        Method m = repoGetDescriptorsList;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("getDescriptorsList");
            repoGetDescriptorsList = m;
        }
        Object raw = m.invoke(repository);
        return raw instanceof List ? (List<?>) raw : null;
    }

    private static Object invokeCached(Object target, Method cached, String name, int slot) throws Exception {
        Class<?> cls = target.getClass();
        Method m = cached;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod(name);
            switch (slot) {
                case 0: descGetInfo = m; break;
                case 1: descGetAlertId = m; break;
                case 2: infoGetAlertId = m; break;
                case 3: descGetZoneAlertData = m; break;
                case 4: infoGetValidationResult = m; break;
                default: break;
            }
        }
        return m.invoke(target);
    }

    private static String keyFromAlerterId(Object alerterId) throws Exception {
        if (alerterId == null) return null;
        Class<?> cls = alerterId.getClass();
        Method getProvider = idGetProviderId;
        if (!isMethodCachedFor(getProvider, cls)) {
            getProvider = cls.getMethod("getProviderId");
            idGetProviderId = getProvider;
        }
        Method getUnique = idGetUniqueId;
        if (!isMethodCachedFor(getUnique, cls)) {
            getUnique = cls.getMethod("getUniqueId");
            idGetUniqueId = getUnique;
        }
        Object provider = getProvider.invoke(alerterId);
        Object unique = getUnique.invoke(alerterId);
        return FamiliarHazardAudio.canonicalKey(
                provider == null ? null : provider.toString(),
                unique == null ? null : unique.toString());
    }

    private static Method getDescTriggerDistMethod(Class<?> cls) throws Exception {
        Method m = descGetTriggerDistance;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("getTriggerDistanceMeters");
            descGetTriggerDistance = m;
        }
        return m;
    }

    private static Method getDescHasZoneMethod(Class<?> cls) throws Exception {
        Method m = descHasZoneAlertData;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("hasZoneAlertData");
            descHasZoneAlertData = m;
        }
        return m;
    }

    private static Method getZoneStateMethod(Class<?> cls) throws Exception {
        Method m = zoneGetStateValue;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("getStateValue");
            zoneGetStateValue = m;
        }
        return m;
    }

    private static Method getInfoHasVrMethod(Class<?> cls) throws Exception {
        Method m = infoHasValidationResult;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("hasValidationResult");
            infoHasValidationResult = m;
        }
        return m;
    }

    private static Method getInfoHasReqRangeMethod(Class<?> cls) throws Exception {
        Method m = infoHasRequireDistanceInRange;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("hasRequireDistanceInRange");
            infoHasRequireDistanceInRange = m;
        }
        return m;
    }

    private static Method getInfoGetReqRangeMethod(Class<?> cls) throws Exception {
        Method m = infoGetRequireDistanceInRange;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("getRequireDistanceInRange");
            infoGetRequireDistanceInRange = m;
        }
        return m;
    }

    private static Method getVrIsValidMethod(Class<?> cls) throws Exception {
        Method m = vrGetIsValid;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("getIsValid");
            vrGetIsValid = m;
        }
        return m;
    }

    private static Method getVrHasDistMethod(Class<?> cls) throws Exception {
        Method m = vrHasDistanceMeters;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("hasDistanceMeters");
            vrHasDistanceMeters = m;
        }
        return m;
    }

    private static Method getVrGetDistMethod(Class<?> cls) throws Exception {
        Method m = vrGetDistanceMeters;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("getDistanceMeters");
            vrGetDistanceMeters = m;
        }
        return m;
    }

    private static int invokeInt(Object target, Method method) throws Exception {
        Object value = method.invoke(target);
        return value instanceof Number ? ((Number) value).intValue() : -1;
    }

    private static boolean invokeBoolean(Object target, Method method) throws Exception {
        Object value = method.invoke(target);
        return value instanceof Boolean && ((Boolean) value).booleanValue();
    }

    // Queue on the same dispatcher as Waze's Java wrappers. Run JNI in this
    // task so ownership is checked after queueing, immediately before dispatch.
    private static void enqueue(Object manager, Runnable task) throws ReflectiveOperationException {
        Class<?> cls = manager.getClass();
        Field field = managerDispatcher;
        if (field == null || !field.getDeclaringClass().isAssignableFrom(cls)) {
            Class<?> base = Class.forName("com.waze.alerters.AlerterNativeManagerBase", false,
                    cls.getClassLoader());
            field = base.getDeclaredField("a");
            field.setAccessible(true);
            managerDispatcher = field;
        }
        Object dispatcher = field.get(manager);
        Method method = enqueue;
        if (!isMethodCachedFor(method, dispatcher.getClass())) {
            method = dispatcher.getClass().getMethod("e", Runnable.class, Runnable.class, long.class);
            enqueue = method;
        }
        method.invoke(dispatcher, task, null, 0L);
    }

    private static byte[] serializeId(Object alertId) throws ReflectiveOperationException {
        return (byte[]) alertId.getClass().getMethod("toByteArray").invoke(alertId);
    }

    private static void invokeManagerStart(Object manager, byte[] bytes) throws ReflectiveOperationException {
        Class<?> cls = manager.getClass();
        Method m = mgrStart;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("onAlertStartNTV", byte[].class);
            mgrStart = m;
        }
        m.invoke(manager, bytes);
    }

    private static void invokeManagerPlaySound(Object manager, byte[] bytes) throws ReflectiveOperationException {
        Class<?> cls = manager.getClass();
        Method m = mgrPlaySound;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("playSoundNTV", byte[].class);
            mgrPlaySound = m;
        }
        m.invoke(manager, bytes);
    }

    private static void invokeManagerEnd(Object manager, byte[] bytes) throws ReflectiveOperationException {
        Class<?> cls = manager.getClass();
        Method m = mgrEnd;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("onAlertEndNTV", byte[].class);
            mgrEnd = m;
        }
        m.invoke(manager, bytes);
    }

    private static void invokeManagerZoneExit(Object manager) throws ReflectiveOperationException {
        Class<?> cls = manager.getClass();
        Method m = mgrZoneExit;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("playZoneAlertExitSoundNTV");
            mgrZoneExit = m;
        }
        m.invoke(manager);
    }

    /** Bounded, thread-safe alert activation tracker (Android-free for unit testing). */
    static final class Tracker {
        private final int maxSize;
        private final LinkedHashMap<String, Object> activeAlerts = new LinkedHashMap<String, Object>();
        private final LinkedHashMap<String, Integer> zoneStates = new LinkedHashMap<String, Integer>();

        Tracker(int maxSize) {
            this.maxSize = Math.max(1, maxSize);
        }

        synchronized boolean markRegularStarted(String key, Object alertId) {
            if (key == null || alertId == null || activeAlerts.containsKey(key)) {
                return false;
            }
            putBounded(activeAlerts, key, alertId);
            return true;
        }

        synchronized int onZoneState(String key, Object alertId, int state) {
            if (key == null || alertId == null) return ZONE_ACTION_NONE;
            Integer previous = zoneStates.get(key);
            int prev = previous == null ? -1 : previous.intValue();
            if (state == ZONE_IN && prev != ZONE_IN) {
                putBounded(activeAlerts, key, alertId);
                putBounded(zoneStates, key, Integer.valueOf(ZONE_IN));
                return ZONE_ACTION_ENTER;
            }
            if (state == ZONE_LEFT) {
                boolean removed = activeAlerts.remove(key) != null;
                boolean wasInZone = prev == ZONE_IN || removed;
                putBounded(zoneStates, key, Integer.valueOf(ZONE_LEFT));
                return wasInZone ? ZONE_ACTION_EXIT : ZONE_ACTION_NONE;
            }
            putBounded(zoneStates, key, Integer.valueOf(state));
            return ZONE_ACTION_NONE;
        }

        synchronized List<Object> collectDisappeared(Set<String> presentKeys) {
            List<Object> ended = new ArrayList<Object>();
            Iterator<Map.Entry<String, Object>> it = activeAlerts.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();
                if (presentKeys == null || !presentKeys.contains(entry.getKey())) {
                    ended.add(entry.getValue());
                    it.remove();
                }
            }
            if (presentKeys == null || presentKeys.isEmpty()) {
                zoneStates.clear();
            } else {
                zoneStates.keySet().retainAll(presentKeys);
            }
            return ended;
        }

        synchronized void clear() {
            activeAlerts.clear();
            zoneStates.clear();
        }

        synchronized int activeCount() {
            return activeAlerts.size();
        }

        synchronized int zoneCount() {
            return zoneStates.size();
        }

        private <V> void putBounded(LinkedHashMap<String, V> map, String key, V value) {
            if (map.containsKey(key)) {
                map.remove(key);
            } else {
                while (map.size() >= maxSize) {
                    Iterator<String> it = map.keySet().iterator();
                    if (!it.hasNext()) break;
                    it.next();
                    it.remove();
                }
            }
            map.put(key, value);
        }
    }
}
