package com.waze.gw;

import android.util.Log;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Restores voice alerts for Waze Permanent Hazards (type 21) that Waze's local capping DB marks
 * with {@code SilentActivation.Familiar (1)} on repeated visits.
 *
 * <p>Clearing {@code silent_activation} on the Java protobuf snapshot prevents Waze's UI from
 * collapsing the banner into a silent/compact state, and triggering {@code playSoundNTV}
 * ({@code AlerterNativeManagerBase.h}) after {@code onAlertStartNTV} plays Waze's own localized
 * voice prompt while still respecting Waze's guidance mode, selected voice pack, AudioMixPolicy,
 * VoiceBoost, and BackgroundAudioGate.
 */
public final class FamiliarHazardAudio {
    private static final String TAG = "WazeGW-FamiliarAudio";
    static final String PREF_KEY = "permanent_hazard_sound_always";
    static final boolean DEFAULT_ENABLED = false;

    static final int TYPE_PERMANENT_HAZARD = 21;
    static final int SILENT_FAMILIAR = 1;
    static final int MAX_TRACKED = 128;

    private static final Tracker TRACKER = new Tracker(MAX_TRACKED);

    private static volatile Method repoGetDescriptorsList;
    private static volatile Method repoNewBuilder;
    private static volatile Method repoBuilderSetDescriptors;
    private static volatile Method repoBuilderBuild;
    private static volatile Method descGetAlertId;
    private static volatile Method descGetInfo;
    private static volatile Method descNewBuilder;
    private static volatile Method descBuilderSetInfo;
    private static volatile Method descBuilderBuild;
    private static volatile Method infoGetAlertId;
    private static volatile Method infoGetTypeValue;
    private static volatile Method infoHasSilentActivation;
    private static volatile Method infoGetSilentActivationValue;
    private static volatile Method infoNewBuilder;
    private static volatile Method infoBuilderClearSilent;
    private static volatile Method infoBuilderBuild;
    private static volatile Method idGetProviderId;
    private static volatile Method idGetUniqueId;
    private static volatile Method rejectedGetAlertId;

    private FamiliarHazardAudio() { }

    static boolean isMethodCachedFor(Method method, Class<?> receiverClass) {
        return method != null && receiverClass != null
                && method.getDeclaringClass().isAssignableFrom(receiverClass);
    }

    static boolean shouldUnsilence(int typeValue, boolean hasSilentActivation, int silentActivationValue) {
        return typeValue == TYPE_PERMANENT_HAZARD
                && hasSilentActivation
                && silentActivationValue == SILENT_FAMILIAR;
    }

    static String canonicalKey(String providerId, String uniqueId) {
        String provider = providerId == null ? "" : providerId.trim();
        String unique = uniqueId == null ? "" : uniqueId.trim();
        if (provider.length() == 0 && unique.length() == 0) return null;
        return provider + "\u0000" + unique;
    }

    static boolean isEnabled() {
        return Gateway.modEnabled() && Gateway.pref(PREF_KEY, DEFAULT_ENABLED);
    }

    static void onSettingChanged(boolean enabled) {
        if (!enabled) TRACKER.clear();
    }

    static Object patchRepository(Object repository) {
        if (repository == null) return null;
        if (!isEnabled()) {
            TRACKER.clear();
            return repository;
        }
        try {
            Class<?> repoClass = repository.getClass();
            Method getList = repoGetDescriptorsList;
            if (!isMethodCachedFor(getList, repoClass)) {
                getList = repoClass.getMethod("getDescriptorsList");
                repoGetDescriptorsList = getList;
            }
            Object rawList = getList.invoke(repository);
            if (!(rawList instanceof List)) return repository;
            List<?> descriptors = (List<?>) rawList;

            Set<String> presentKeys = new LinkedHashSet<String>();
            Set<String> unsilencedInBatch = new LinkedHashSet<String>();
            Object repoBuilder = null;

            for (int i = 0; i < descriptors.size(); i++) {
                Object desc = descriptors.get(i);
                if (desc == null || CustomNativeAlerts.isCustomDescriptor(desc)) continue;

                Object info = invokeCachedDescGetInfo(desc);
                if (info == null) continue;

                String key = keyFromDescriptor(desc, info);
                if (key != null) presentKeys.add(key);

                int typeValue = invokeInt(info, getInfoTypeMethod(info.getClass()));
                boolean hasSilent = invokeBoolean(info, getInfoHasSilentMethod(info.getClass()));
                int silentValue = hasSilent
                        ? invokeInt(info, getInfoGetSilentMethod(info.getClass()))
                        : -1;
                if (!shouldUnsilence(typeValue, hasSilent, silentValue)) continue;

                Object patchedInfo = clearSilentActivation(info);
                if (patchedInfo == null) continue;
                Object patchedDesc = replaceDescriptorInfo(desc, patchedInfo);
                if (patchedDesc == null) continue;

                if (repoBuilder == null) {
                    repoBuilder = newRepoBuilder(repository);
                    if (repoBuilder == null) return repository;
                }
                Method setDesc = repoBuilderSetDescriptors;
                if (!isMethodCachedFor(setDesc, repoBuilder.getClass())) {
                    setDesc = repoBuilder.getClass().getMethod("setDescriptors", Integer.TYPE, desc.getClass());
                    repoBuilderSetDescriptors = setDesc;
                }
                setDesc.invoke(repoBuilder, Integer.valueOf(i), patchedDesc);
                if (key != null) unsilencedInBatch.add(key);
            }

            if (repoBuilder == null) {
                TRACKER.syncSnapshot(presentKeys, unsilencedInBatch);
                return repository;
            }

            Method build = repoBuilderBuild;
            if (!isMethodCachedFor(build, repoBuilder.getClass())) {
                build = repoBuilder.getClass().getMethod("build");
                repoBuilderBuild = build;
            }
            Object built = build.invoke(repoBuilder);
            if (built == null) return repository;
            TRACKER.syncSnapshot(presentKeys, unsilencedInBatch);
            return built;
        } catch (Throwable error) {
            Log.w(TAG, "patchRepository failed: " + error.getClass().getSimpleName(), error);
            return repository;
        }
    }

    /** Called from {@code com/waze/alerters/a/k.d} immediately after {@code AlerterNativeManagerBase.f}. */
    public static boolean shouldPlayOnStart(Object alerterId) {
        try {
            if (!isEnabled() || alerterId == null) return false;
            String key = keyFromAlerterId(alerterId);
            boolean play = TRACKER.consumePlayOnStart(key);
            if (play) {
                Log.i(TAG, "triggering sound for familiar permanent hazard " + readableKey(key));
            }
            return play;
        } catch (Throwable error) {
            Log.w(TAG, "shouldPlayOnStart failed", error);
            return false;
        }
    }

    /** Called from {@code com/waze/alerters/a/k.f} to avoid double-play on zone alerts. */
    public static boolean shouldSuppressDuplicatePlaySound(Object alerterId) {
        try {
            if (!isEnabled() || alerterId == null) return false;
            String key = keyFromAlerterId(alerterId);
            return TRACKER.shouldSuppressDuplicatePlaySound(key);
        } catch (Throwable error) {
            Log.w(TAG, "shouldSuppressDuplicatePlaySound failed", error);
            return false;
        }
    }

    /** Called from {@code com/waze/alerters/a/k.b} after {@code AlerterNativeManagerBase.d}. */
    public static void onAlertEnded(Object alerterId) {
        try {
            if (alerterId == null) return;
            TRACKER.onAlertEnded(keyFromAlerterId(alerterId));
        } catch (Throwable error) {
            Log.w(TAG, "onAlertEnded failed", error);
        }
    }

    /** Called from {@code com/waze/alerters/a/k.c} after {@code AlerterNativeManagerBase.e}. */
    public static void onAlertRejected(Object rejectedAlert) {
        try {
            if (rejectedAlert == null) return;
            Class<?> cls = rejectedAlert.getClass();
            Method getId = rejectedGetAlertId;
            if (!isMethodCachedFor(getId, cls)) {
                getId = cls.getMethod("getAlertId");
                rejectedGetAlertId = getId;
            }
            onAlertEnded(getId.invoke(rejectedAlert));
        } catch (Throwable error) {
            Log.w(TAG, "onAlertRejected failed", error);
        }
    }

    private static String readableKey(String key) {
        return key == null ? "<null>" : key.replace('\u0000', ':');
    }

    private static Object invokeCachedDescGetInfo(Object desc) throws Exception {
        Class<?> cls = desc.getClass();
        Method m = descGetInfo;
        if (!isMethodCachedFor(m, cls)) {
            m = cls.getMethod("getInfo");
            descGetInfo = m;
        }
        return m.invoke(desc);
    }

    private static String keyFromDescriptor(Object desc, Object info) throws Exception {
        Class<?> descCls = desc.getClass();
        Method getDescId = descGetAlertId;
        if (!isMethodCachedFor(getDescId, descCls)) {
            getDescId = descCls.getMethod("getAlertId");
            descGetAlertId = getDescId;
        }
        String key = keyFromAlerterId(getDescId.invoke(desc));
        if (key != null) return key;

        Class<?> infoCls = info.getClass();
        Method getInfoId = infoGetAlertId;
        if (!isMethodCachedFor(getInfoId, infoCls)) {
            getInfoId = infoCls.getMethod("getAlertId");
            infoGetAlertId = getInfoId;
        }
        return keyFromAlerterId(getInfoId.invoke(info));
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
        return canonicalKey(
                provider == null ? null : provider.toString(),
                unique == null ? null : unique.toString());
    }

    private static Method getInfoTypeMethod(Class<?> infoCls) throws Exception {
        Method m = infoGetTypeValue;
        if (!isMethodCachedFor(m, infoCls)) {
            m = infoCls.getMethod("getTypeValue");
            infoGetTypeValue = m;
        }
        return m;
    }

    private static Method getInfoHasSilentMethod(Class<?> infoCls) throws Exception {
        Method m = infoHasSilentActivation;
        if (!isMethodCachedFor(m, infoCls)) {
            m = infoCls.getMethod("hasSilentActivation");
            infoHasSilentActivation = m;
        }
        return m;
    }

    private static Method getInfoGetSilentMethod(Class<?> infoCls) throws Exception {
        Method m = infoGetSilentActivationValue;
        if (!isMethodCachedFor(m, infoCls)) {
            m = infoCls.getMethod("getSilentActivationValue");
            infoGetSilentActivationValue = m;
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

    private static Object clearSilentActivation(Object info) throws Exception {
        Class<?> infoCls = info.getClass();
        Method newBuilder = infoNewBuilder;
        if (!isMethodCachedFor(newBuilder, infoCls)) {
            newBuilder = infoCls.getMethod("newBuilder", infoCls);
            infoNewBuilder = newBuilder;
        }
        Object builder = newBuilder.invoke(null, info);
        if (builder == null) return null;
        Class<?> builderCls = builder.getClass();
        Method clear = infoBuilderClearSilent;
        if (!isMethodCachedFor(clear, builderCls)) {
            clear = builderCls.getMethod("clearSilentActivation");
            infoBuilderClearSilent = clear;
        }
        clear.invoke(builder);
        Method build = infoBuilderBuild;
        if (!isMethodCachedFor(build, builderCls)) {
            build = builderCls.getMethod("build");
            infoBuilderBuild = build;
        }
        return build.invoke(builder);
    }

    private static Object replaceDescriptorInfo(Object desc, Object patchedInfo) throws Exception {
        Class<?> descCls = desc.getClass();
        Method newBuilder = descNewBuilder;
        if (!isMethodCachedFor(newBuilder, descCls)) {
            newBuilder = descCls.getMethod("newBuilder", descCls);
            descNewBuilder = newBuilder;
        }
        Object builder = newBuilder.invoke(null, desc);
        if (builder == null) return null;
        Class<?> builderCls = builder.getClass();
        Method setInfo = descBuilderSetInfo;
        if (!isMethodCachedFor(setInfo, builderCls)) {
            setInfo = builderCls.getMethod("setInfo", patchedInfo.getClass());
            descBuilderSetInfo = setInfo;
        }
        setInfo.invoke(builder, patchedInfo);
        Method build = descBuilderBuild;
        if (!isMethodCachedFor(build, builderCls)) {
            build = builderCls.getMethod("build");
            descBuilderBuild = build;
        }
        return build.invoke(builder);
    }

    private static Object newRepoBuilder(Object repository) throws Exception {
        Class<?> repoCls = repository.getClass();
        Method newBuilder = repoNewBuilder;
        if (!isMethodCachedFor(newBuilder, repoCls)) {
            newBuilder = repoCls.getMethod("newBuilder", repoCls);
            repoNewBuilder = newBuilder;
        }
        return newBuilder.invoke(null, repository);
    }

    /** Bounded, thread-safe state tracker (Android-free so it is directly unit-testable). */
    static final class Tracker {
        private final int maxSize;
        private final LinkedHashMap<String, Boolean> unsilencedKeys = new LinkedHashMap<String, Boolean>();
        private final LinkedHashMap<String, Boolean> playedKeys = new LinkedHashMap<String, Boolean>();

        Tracker(int maxSize) {
            this.maxSize = Math.max(1, maxSize);
        }

        synchronized void syncSnapshot(Set<String> presentKeys, Set<String> newlyUnsilenced) {
            if (presentKeys == null || presentKeys.isEmpty()) {
                unsilencedKeys.clear();
                playedKeys.clear();
            } else {
                unsilencedKeys.keySet().retainAll(presentKeys);
                playedKeys.keySet().retainAll(presentKeys);
            }
            if (newlyUnsilenced != null) {
                for (String key : newlyUnsilenced) {
                    if (key == null) continue;
                    putBounded(unsilencedKeys, key);
                }
            }
        }

        synchronized boolean consumePlayOnStart(String key) {
            if (key == null || !unsilencedKeys.containsKey(key) || playedKeys.containsKey(key)) {
                return false;
            }
            putBounded(playedKeys, key);
            return true;
        }

        synchronized boolean shouldSuppressDuplicatePlaySound(String key) {
            return key != null && playedKeys.containsKey(key);
        }

        synchronized void onAlertEnded(String key) {
            if (key != null) playedKeys.remove(key);
        }

        synchronized void clear() {
            unsilencedKeys.clear();
            playedKeys.clear();
        }

        synchronized int unsilencedCount() {
            return unsilencedKeys.size();
        }

        synchronized int playedCount() {
            return playedKeys.size();
        }

        private void putBounded(LinkedHashMap<String, Boolean> map, String key) {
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
            map.put(key, Boolean.TRUE);
        }
    }
}
