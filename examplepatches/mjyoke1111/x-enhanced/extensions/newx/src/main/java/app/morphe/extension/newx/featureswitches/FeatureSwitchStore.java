package app.morphe.extension.newx.featureswitches;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.settings.StringSetting;

public final class FeatureSwitchStore {
    private static final int SCHEMA_VERSION = 1;
    private static final String PERSISTENCE_KEY = "newx.advanced.feature_switches.overrides";
    private static final String SEEN_PERSISTENCE_KEY = "newx.advanced.feature_switches.seen";
    private static final Map<String, OverrideValue> PATCH_OVERRIDES = new ConcurrentHashMap<>();
    private static final Map<String, List<SettingOverrideRule>> SETTING_OVERRIDES = new ConcurrentHashMap<>();

    public enum ValueType {
        BOOLEAN,
        INT,
        LONG,
        FLOAT,
        DOUBLE,
        STRING,
        STRING_LIST,
    }

    public static final class Entry {
        private final String key;
        private final ValueType type;
        @Nullable private final Object observedValue;
        @Nullable private final Object effectiveValue;
        private final boolean overridden;
        private final boolean hasUserOverride;
        @Nullable private final ValueType mismatchedOverrideType;
        private final boolean isNew;

        private Entry(
                String key,
                ValueType type,
                @Nullable Object observedValue,
                @Nullable Object effectiveValue,
                boolean overridden,
                boolean hasUserOverride,
                @Nullable ValueType mismatchedOverrideType,
                boolean isNew
        ) {
            this.key = key;
            this.type = type;
            this.observedValue = copyValue(observedValue);
            this.effectiveValue = copyValue(effectiveValue);
            this.overridden = overridden;
            this.hasUserOverride = hasUserOverride;
            this.mismatchedOverrideType = mismatchedOverrideType;
            this.isNew = isNew;
        }

        public String getKey() {
            return key;
        }

        public ValueType getType() {
            return type;
        }

        @Nullable
        public Object getObservedValue() {
            return copyValue(observedValue);
        }

        @Nullable
        public Object getEffectiveValue() {
            return copyValue(effectiveValue);
        }

        public boolean isOverridden() {
            return overridden;
        }

        public boolean hasUserOverride() {
            return hasUserOverride;
        }

        public boolean hasMismatchedUserOverride() {
            return mismatchedOverrideType != null;
        }

        @Nullable
        public ValueType getMismatchedOverrideType() {
            return mismatchedOverrideType;
        }

        public boolean isNew() {
            return isNew;
        }
    }

    interface Persistence {
        String read();
        void write(String value);
    }

    private static final class Observation {
        final ValueType type;
        @Nullable final Object value;

        Observation(ValueType type, @Nullable Object value) {
            this.type = type;
            this.value = copyValue(value);
        }

        boolean matches(ValueType currentType, @Nullable Object currentValue) {
            return type == currentType && Objects.equals(value, currentValue);
        }
    }

    private static final class OverrideValue {
        final ValueType type;
        final Object value;

        OverrideValue(ValueType type, Object value) {
            this.type = type;
            this.value = copyValue(value);
        }
    }

    private static final class SettingOverrideRule {
        final String settingId;
        final OverrideValue override;

        SettingOverrideRule(String settingId, boolean value) {
            this.settingId = settingId;
            this.override = new OverrideValue(ValueType.BOOLEAN, value);
        }
    }

    private final Object loadLock = new Object();
    private final Object persistenceLock = new Object();
    private final Object seenLock = new Object();
    private final Persistence persistence;
    private final Persistence seenPersistence;
    private final Predicate<String> settingEnabledCheck;
    private final Map<String, Observation> observations = new ConcurrentHashMap<>();
    private final Map<String, OverrideValue> overrides = new ConcurrentHashMap<>();
    private final Set<String> seenKeys = ConcurrentHashMap.newKeySet();
    private volatile boolean loaded;
    private volatile boolean seenLoaded;
    private volatile boolean baselineEstablished;

    FeatureSwitchStore(Persistence persistence) {
        this(persistence, new MemoryPersistence(), FeatureSwitchStore::isSettingEnabledDefault);
    }

    FeatureSwitchStore(Persistence persistence, Persistence seenPersistence) {
        this(persistence, seenPersistence, FeatureSwitchStore::isSettingEnabledDefault);
    }

    FeatureSwitchStore(
            Persistence persistence,
            Persistence seenPersistence,
            Predicate<String> settingEnabledCheck
    ) {
        this.persistence = persistence;
        this.seenPersistence = seenPersistence;
        this.settingEnabledCheck = Objects.requireNonNull(settingEnabledCheck);
    }

    public static FeatureSwitchStore shared() {
        return Holder.INSTANCE;
    }

    /**
     * Registers a patch-provided Boolean default. Persisted user overrides remain higher priority.
     */
    public static void registerPatchOverride(String key, boolean value) {
        Objects.requireNonNull(key, "key");
        if (key.isEmpty()) throw new IllegalArgumentException("Feature switch key must not be empty");

        OverrideValue candidate = new OverrideValue(ValueType.BOOLEAN, value);
        OverrideValue existing = PATCH_OVERRIDES.putIfAbsent(key, candidate);
        if (existing != null && (existing.type != candidate.type || !Objects.equals(existing.value, candidate.value))) {
            throw new IllegalStateException(
                    "Conflicting patch overrides for NewX feature switch " + key +
                            ": existing=" + existing.value + ", requested=" + candidate.value
            );
        }
    }

    /**
     * Registers a setting-backed Boolean override that activates whenever the boolean NewX
     * setting {@code settingId} is enabled. Persisted user overrides still take highest priority.
     */
    public static void registerSettingOverride(String key, String settingId, boolean value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(settingId, "settingId");
        if (key.isEmpty()) throw new IllegalArgumentException("Feature switch key must not be empty");
        if (settingId.isEmpty()) throw new IllegalArgumentException("Feature switch settingId must not be empty");

        List<SettingOverrideRule> rules =
                SETTING_OVERRIDES.computeIfAbsent(key, ignored -> new CopyOnWriteArrayList<>());
        for (SettingOverrideRule existing : rules) {
            if (existing.settingId.equals(settingId) && Objects.equals(existing.override.value, value)) {
                return;
            }
        }
        rules.add(new SettingOverrideRule(settingId, value));
    }

    /**
     * Registers a compact {@code "settingId=flag1,flag2,..."} batch of setting-backed Boolean
     * overrides from patch initialization.
     */
    public static void registerSettingOverrides(String spec, boolean value) {
        if (spec == null || spec.isEmpty()) return;
        int eq = spec.indexOf('=');
        if (eq <= 0 || eq >= spec.length() - 1) {
            throw new IllegalArgumentException("Invalid feature switch setting spec: " + spec);
        }
        String settingId = spec.substring(0, eq).trim();
        String flagsPart = spec.substring(eq + 1);
        for (String rawFlag : flagsPart.split(",")) {
            String flag = rawFlag.trim();
            if (!flag.isEmpty()) {
                registerSettingOverride(flag, settingId, value);
            }
        }
    }

    public static boolean resolveBoolean(String key, boolean currentValue) {
        return shared().resolve(key, ValueType.BOOLEAN, currentValue, Boolean.class);
    }

    public static int resolveInt(String key, int currentValue) {
        return shared().resolve(key, ValueType.INT, currentValue, Integer.class);
    }

    public static long resolveLong(String key, long currentValue) {
        return shared().resolve(key, ValueType.LONG, currentValue, Long.class);
    }

    public static float resolveFloat(String key, float currentValue) {
        return shared().resolve(key, ValueType.FLOAT, currentValue, Float.class);
    }

    public static double resolveDouble(String key, double currentValue) {
        return shared().resolve(key, ValueType.DOUBLE, currentValue, Double.class);
    }

    @Nullable
    public static String resolveString(String key, @Nullable String currentValue) {
        return shared().resolve(key, ValueType.STRING, currentValue, String.class);
    }

    @Nullable
    public static List<?> resolveList(String key, @Nullable List<?> currentValue) {
        if (!isStringList(currentValue)) return currentValue;
        @SuppressWarnings("unchecked")
        List<String> strings = (List<String>) currentValue;
        return shared().resolve(key, ValueType.STRING_LIST, strings, List.class);
    }

    public List<Entry> snapshot(String query) {
        return snapshot(query, null);
    }

    public List<Entry> snapshot(String query, @Nullable Set<String> sessionNewKeys) {
        ensureLoaded();
        ensureSeenLoaded();
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Entry> entries = new ArrayList<>();
        observations.forEach((key, observation) -> {
            if (!matchesQuery(key, normalizedQuery)) return;
            OverrideValue userOverride = overrides.get(key);
            boolean hasUserOverride = userOverride != null && userOverride.type == observation.type;
            ValueType mismatchedType =
                    (userOverride != null && userOverride.type != observation.type)
                            ? userOverride.type
                            : null;
            OverrideValue settingOverride = resolveActiveSettingOverride(key);
            boolean hasSettingOverride = settingOverride != null && settingOverride.type == observation.type;
            OverrideValue patchOverride = PATCH_OVERRIDES.get(key);
            boolean hasPatchOverride = patchOverride != null && patchOverride.type == observation.type;
            OverrideValue effectiveOverride =
                    hasUserOverride ? userOverride
                            : hasSettingOverride ? settingOverride
                            : hasPatchOverride ? patchOverride
                            : null;
            boolean overridden = effectiveOverride != null;
            Object effective = overridden ? effectiveOverride.value : observation.value;
            boolean isNew = sessionNewKeys != null ? sessionNewKeys.contains(key) : isKeyNew(key);
            entries.add(new Entry(
                    key,
                    observation.type,
                    observation.value,
                    effective,
                    overridden,
                    hasUserOverride,
                    mismatchedType,
                    isNew
            ));
        });
        overrides.forEach((key, override) -> {
            if (observations.containsKey(key) || !matchesQuery(key, normalizedQuery)) return;
            boolean isNew = sessionNewKeys != null ? sessionNewKeys.contains(key) : isKeyNew(key);
            entries.add(new Entry(key, override.type, null, override.value, true, true, null, isNew));
        });
        Set<String> emittedSettingKeys = new HashSet<>();
        SETTING_OVERRIDES.forEach((key, ignoredRules) -> {
            if (observations.containsKey(key) || overrides.containsKey(key) || !matchesQuery(key, normalizedQuery)) {
                return;
            }
            OverrideValue active = resolveActiveSettingOverride(key);
            if (active == null) return;
            emittedSettingKeys.add(key);
            boolean isNew = sessionNewKeys != null ? sessionNewKeys.contains(key) : isKeyNew(key);
            entries.add(new Entry(key, active.type, null, active.value, true, false, null, isNew));
        });
        PATCH_OVERRIDES.forEach((key, override) -> {
            if (observations.containsKey(key)
                    || overrides.containsKey(key)
                    || emittedSettingKeys.contains(key)
                    || !matchesQuery(key, normalizedQuery)) return;
            boolean isNew = sessionNewKeys != null ? sessionNewKeys.contains(key) : isKeyNew(key);
            entries.add(new Entry(key, override.type, null, override.value, true, false, null, isNew));
        });
        entries.sort(
                Comparator.comparing(Entry::isOverridden).reversed()
                        .thenComparing(Comparator.comparing(Entry::isNew).reversed())
                        .thenComparing(Entry::getKey)
        );
        return Collections.unmodifiableList(entries);
    }

    public boolean isBaselineEstablished() {
        ensureSeenLoaded();
        return baselineEstablished;
    }

    public void establishBaseline() {
        ensureLoaded();
        ensureSeenLoaded();
        synchronized (seenLock) {
            baselineEstablished = true;
            seenKeys.addAll(observations.keySet());
            seenKeys.addAll(overrides.keySet());
            addActiveSettingOverrideKeys(seenKeys);
            seenKeys.addAll(PATCH_OVERRIDES.keySet());
            persistSeen();
        }
    }

    public Set<String> getUnseenKeys() {
        ensureLoaded();
        ensureSeenLoaded();
        if (!baselineEstablished) return Collections.emptySet();
        Set<String> unseen = new HashSet<>();
        observations.keySet().forEach(key -> {
            if (!seenKeys.contains(key)) unseen.add(key);
        });
        overrides.keySet().forEach(key -> {
            if (!seenKeys.contains(key)) unseen.add(key);
        });
        SETTING_OVERRIDES.keySet().forEach(key -> {
            if (!seenKeys.contains(key) && resolveActiveSettingOverride(key) != null) unseen.add(key);
        });
        PATCH_OVERRIDES.keySet().forEach(key -> {
            if (!seenKeys.contains(key)) unseen.add(key);
        });
        return Collections.unmodifiableSet(unseen);
    }

    public boolean isKeyNew(String key) {
        ensureSeenLoaded();
        return baselineEstablished && !seenKeys.contains(key);
    }

    public void markAllAsSeen() {
        ensureLoaded();
        ensureSeenLoaded();
        if (!baselineEstablished) {
            establishBaseline();
            return;
        }
        synchronized (seenLock) {
            seenKeys.addAll(observations.keySet());
            seenKeys.addAll(overrides.keySet());
            addActiveSettingOverrideKeys(seenKeys);
            seenKeys.addAll(PATCH_OVERRIDES.keySet());
            persistSeen();
        }
    }

    public void markKeysAsSeen(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) return;
        ensureLoaded();
        ensureSeenLoaded();
        if (!baselineEstablished) {
            establishBaseline();
            return;
        }
        synchronized (seenLock) {
            seenKeys.addAll(keys);
            persistSeen();
        }
    }

    public boolean hasEntry(String key) {
        ensureLoaded();
        return observations.containsKey(key)
                || overrides.containsKey(key)
                || resolveActiveSettingOverride(key) != null
                || PATCH_OVERRIDES.containsKey(key);
    }

    public void setOverride(String key, ValueType type, Object value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(type);
        ensureLoaded();
        Object normalizedValue = normalizeValue(type, value);
        synchronized (persistenceLock) {
            overrides.put(key, new OverrideValue(type, normalizedValue));
            persistence.write(serialize(overrides));
        }
    }

    public void removeOverride(String key) {
        ensureLoaded();
        synchronized (persistenceLock) {
            if (overrides.remove(key) == null) return;
            persistence.write(serialize(overrides));
        }
    }

    public String exportOverrides() {
        ensureLoaded();
        synchronized (persistenceLock) {
            return serialize(overrides);
        }
    }

    public void importOverrides(String serialized) throws JSONException {
        Map<String, OverrideValue> importedOverrides = deserialize(serialized);
        ensureLoaded();
        synchronized (persistenceLock) {
            overrides.clear();
            overrides.putAll(importedOverrides);
            persistence.write(serialize(overrides));
        }
    }

    <T> T resolve(
            String key,
            ValueType type,
            @Nullable T currentValue,
            Class<?> expectedType
    ) {
        Objects.requireNonNull(key);
        ensureLoaded();
        // Equal reads dominate UI feature checks. Immutable observations let them avoid
        // a map write (and list copy); changed reads recheck under compute's per-key lock.
        Observation observed = observations.get(key);
        if (observed == null || !observed.matches(type, currentValue)) {
            observations.compute(key, (ignored, existing) ->
                    existing != null && existing.matches(type, currentValue)
                            ? existing : new Observation(type, currentValue));
        }
        OverrideValue override = overrides.get(key);
        if (override != null && override.type == type && expectedType.isInstance(override.value)) {
            @SuppressWarnings("unchecked")
            T resolved = (T) override.value;
            return resolved;
        }
        OverrideValue settingOverride = resolveActiveSettingOverride(key);
        if (settingOverride != null
                && settingOverride.type == type
                && expectedType.isInstance(settingOverride.value)) {
            @SuppressWarnings("unchecked")
            T resolved = (T) settingOverride.value;
            return resolved;
        }
        OverrideValue patchOverride = PATCH_OVERRIDES.get(key);
        if (patchOverride == null || patchOverride.type != type || !expectedType.isInstance(patchOverride.value)) {
            return currentValue;
        }
        @SuppressWarnings("unchecked")
        // OverrideValue owns an immutable snapshot, including an unmodifiable list copy.
        T resolved = (T) patchOverride.value;
        return resolved;
    }

    @Nullable
    private OverrideValue resolveActiveSettingOverride(String key) {
        List<SettingOverrideRule> rules = SETTING_OVERRIDES.get(key);
        if (rules == null || rules.isEmpty()) return null;
        for (SettingOverrideRule rule : rules) {
            if (settingEnabledCheck.test(rule.settingId)) {
                return rule.override;
            }
        }
        return null;
    }

    private void addActiveSettingOverrideKeys(Set<String> target) {
        SETTING_OVERRIDES.keySet().forEach(key -> {
            if (resolveActiveSettingOverride(key) != null) target.add(key);
        });
    }

    private static boolean isSettingEnabledDefault(String settingId) {
        if (settingId == null || settingId.isEmpty()) return false;
        if (!SettingsRegistry.isRegistered(settingId)) return false;
        try {
            return SettingsRegistry.getBooleanOrDefault(settingId, false);
        } catch (RuntimeException exception) {
            NewXLogger.printException(
                    () -> "Failed to read setting-backed feature switch toggle " + settingId,
                    exception
            );
            return false;
        }
    }

    private void ensureLoaded() {
        if (loaded) return;
        synchronized (loadLock) {
            if (loaded) return;
            String serialized = persistence.read();
            if (serialized != null && !serialized.isEmpty()) {
                try {
                    Map<String, OverrideValue> recovered = deserializeLenient(serialized);
                    synchronized (persistenceLock) {
                        overrides.putAll(recovered);
                    }
                } catch (JSONException | IllegalArgumentException exception) {
                    NewXLogger.printException(
                            () -> "Failed to read NewX feature switch overrides",
                            exception
                    );
                }
            }
            loaded = true;
        }
    }

    static String serialize(Map<String, OverrideValue> values) {
        try {
            JSONObject root = new JSONObject();
            root.put("version", SCHEMA_VERSION);
            JSONArray serializedOverrides = new JSONArray();
            values.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> serializedOverrides.put(serialize(entry.getKey(), entry.getValue())));
            root.put("overrides", serializedOverrides);
            return root.toString();
        } catch (JSONException exception) {
            throw new IllegalStateException("Could not serialize feature switch overrides", exception);
        }
    }

    private static JSONObject serialize(String key, OverrideValue override) {
        try {
            JSONObject serialized = new JSONObject();
            serialized.put("key", key);
            serialized.put("type", override.type.name());
            if (override.type == ValueType.STRING_LIST) {
                serialized.put("value", new JSONArray((List<?>) override.value));
            } else {
                serialized.put("value", override.value);
            }
            return serialized;
        } catch (JSONException exception) {
            throw new IllegalStateException("Could not serialize feature switch: " + key, exception);
        }
    }

    static Map<String, OverrideValue> deserialize(String serialized) throws JSONException {
        JSONObject root = new JSONObject(serialized);
        if (root.getInt("version") != SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported feature switch override schema");
        }
        Map<String, OverrideValue> values = new ConcurrentHashMap<>();
        JSONArray serializedOverrides = root.getJSONArray("overrides");
        for (int index = 0; index < serializedOverrides.length(); index++) {
            JSONObject serializedOverride = serializedOverrides.getJSONObject(index);
            String key = serializedOverride.getString("key");
            if (key.isEmpty() || values.containsKey(key)) {
                throw new IllegalArgumentException("Invalid or duplicate feature switch key");
            }
            ValueType type = ValueType.valueOf(serializedOverride.getString("type"));
            Object value = deserializeValue(type, serializedOverride.get("value"));
            values.put(key, new OverrideValue(type, value));
        }
        return values;
    }

    private static Map<String, OverrideValue> deserializeLenient(String serialized) throws JSONException {
        JSONObject root = new JSONObject(serialized);
        if (root.getInt("version") != SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported feature switch override schema");
        }
        Map<String, OverrideValue> values = new ConcurrentHashMap<>();
        JSONArray serializedOverrides = root.getJSONArray("overrides");
        for (int index = 0; index < serializedOverrides.length(); index++) {
            int entryIndex = index;
            try {
                JSONObject serializedOverride = serializedOverrides.getJSONObject(index);
                String key = serializedOverride.getString("key");
                if (key.isEmpty() || values.containsKey(key)) {
                    throw new IllegalArgumentException("Invalid or duplicate feature switch key: " + key);
                }
                ValueType type = ValueType.valueOf(serializedOverride.getString("type"));
                Object value = deserializeValue(type, serializedOverride.get("value"));
                values.put(key, new OverrideValue(type, value));
            } catch (JSONException | IllegalArgumentException exception) {
                NewXLogger.printException(
                        () -> "Skipping malformed NewX feature switch override at index " + entryIndex,
                        exception
                );
            }
        }
        return values;
    }

    private static boolean matchesQuery(String key, String normalizedQuery) {
        return normalizedQuery.isEmpty()
                || key.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    private static Object deserializeValue(ValueType type, Object value) throws JSONException {
        if (value == null || value == JSONObject.NULL) {
            throw new IllegalArgumentException("Feature switch value must not be null for type " + type);
        }
        return switch (type) {
            case BOOLEAN -> {
                if (!(value instanceof Boolean b)) {
                    throw new IllegalArgumentException("Expected boolean value, got " + value.getClass().getSimpleName());
                }
                yield b;
            }
            case INT -> {
                if (!(value instanceof Number number)) {
                    throw new IllegalArgumentException("Expected int value, got " + value.getClass().getSimpleName());
                }
                if (number instanceof Integer || number instanceof Short || number instanceof Byte) {
                    yield number.intValue();
                }
                if (number instanceof Long longVal) {
                    if (longVal < Integer.MIN_VALUE || longVal > Integer.MAX_VALUE) {
                        throw new IllegalArgumentException("Feature switch int out of range: " + longVal);
                    }
                    yield longVal.intValue();
                }
                double d = number.doubleValue();
                if (!Double.isFinite(d) || d != Math.rint(d) || d < Integer.MIN_VALUE || d > Integer.MAX_VALUE) {
                    throw new IllegalArgumentException("Feature switch int must be a finite integer: " + number);
                }
                yield number.intValue();
            }
            case LONG -> {
                if (!(value instanceof Number number)) {
                    throw new IllegalArgumentException("Expected long value, got " + value.getClass().getSimpleName());
                }
                if (number instanceof Long || number instanceof Integer || number instanceof Short || number instanceof Byte) {
                    yield number.longValue();
                }
                double d = number.doubleValue();
                if (!Double.isFinite(d) || d != Math.rint(d) || d < Long.MIN_VALUE || d > Long.MAX_VALUE) {
                    throw new IllegalArgumentException("Feature switch long must be a finite integer: " + number);
                }
                yield number.longValue();
            }
            case FLOAT -> {
                if (!(value instanceof Number number)) {
                    throw new IllegalArgumentException("Expected float value, got " + value.getClass().getSimpleName());
                }
                float f = number.floatValue();
                if (!Float.isFinite(f)) {
                    throw new IllegalArgumentException("Feature switch float must be finite");
                }
                yield f;
            }
            case DOUBLE -> {
                if (!(value instanceof Number number)) {
                    throw new IllegalArgumentException("Expected double value, got " + value.getClass().getSimpleName());
                }
                double d = number.doubleValue();
                if (!Double.isFinite(d)) {
                    throw new IllegalArgumentException("Feature switch double must be finite");
                }
                yield d;
            }
            case STRING -> {
                if (!(value instanceof String str)) {
                    throw new IllegalArgumentException("Expected string value, got " + value.getClass().getSimpleName());
                }
                yield str;
            }
            case STRING_LIST -> {
                if (!(value instanceof JSONArray array)) {
                    throw new IllegalArgumentException("Expected JSON array value, got " + value.getClass().getSimpleName());
                }
                List<String> strings = new ArrayList<>(array.length());
                for (int index = 0; index < array.length(); index++) {
                    Object element = array.get(index);
                    if (!(element instanceof String s)) {
                        throw new IllegalArgumentException("Expected string list element at index " + index);
                    }
                    strings.add(s);
                }
                yield Collections.unmodifiableList(strings);
            }
        };
    }

    private static Object normalizeValue(ValueType type, Object value) {
        Objects.requireNonNull(value);
        return switch (type) {
            case BOOLEAN -> requireType(value, Boolean.class);
            case INT -> requireType(value, Integer.class);
            case LONG -> requireType(value, Long.class);
            case FLOAT -> finite((Float) requireType(value, Float.class));
            case DOUBLE -> finite((Double) requireType(value, Double.class));
            case STRING -> requireType(value, String.class);
            case STRING_LIST -> normalizeStringList(value);
        };
    }

    private static Object requireType(Object value, Class<?> expectedType) {
        if (expectedType.isInstance(value)) return value;
        throw new IllegalArgumentException(
                "Expected " + expectedType.getSimpleName() + ", found "
                        + value.getClass().getSimpleName()
        );
    }

    private static Float finite(Float value) {
        if (Float.isFinite(value)) return value;
        throw new IllegalArgumentException("Feature switch float must be finite");
    }

    private static Double finite(Double value) {
        if (Double.isFinite(value)) return value;
        throw new IllegalArgumentException("Feature switch double must be finite");
    }

    private static List<String> normalizeStringList(Object value) {
        if (!(value instanceof List<?> list) || !isStringList(list)) {
            throw new IllegalArgumentException("Expected a list of strings");
        }
        List<String> strings = new ArrayList<>();
        for (Object item : list) strings.add((String) item);
        return Collections.unmodifiableList(strings);
    }

    private static boolean isStringList(@Nullable List<?> list) {
        if (list == null) return true;
        for (Object item : list) {
            if (!(item instanceof String)) return false;
        }
        return true;
    }

    @Nullable
    private static Object copyValue(@Nullable Object value) {
        if (!(value instanceof List<?> list)) return value;
        return Collections.unmodifiableList(new ArrayList<>(list));
    }

    static final class MemoryPersistence implements Persistence {
        private String value = "";

        MemoryPersistence() {
        }

        MemoryPersistence(String initialValue) {
            this.value = initialValue == null ? "" : initialValue;
        }

        @Override
        public String read() {
            return value;
        }

        @Override
        public void write(String updatedValue) {
            this.value = updatedValue == null ? "" : updatedValue;
        }
    }

    private void ensureSeenLoaded() {
        if (seenLoaded) return;
        synchronized (seenLock) {
            if (seenLoaded) return;
            String serialized = seenPersistence.read();
            if (serialized != null && !serialized.isEmpty()) {
                try {
                    JSONObject root = new JSONObject(serialized);
                    baselineEstablished = root.optBoolean("baseline", false);
                    JSONArray array = root.optJSONArray("seen");
                    if (array != null) {
                        for (int i = 0; i < array.length(); i++) {
                            seenKeys.add(array.getString(i));
                        }
                    }
                } catch (JSONException | IllegalArgumentException exception) {
                    NewXLogger.printException(
                            () -> "Failed to read NewX seen feature switches",
                            exception
                    );
                }
            }
            seenLoaded = true;
        }
    }

    private void persistSeen() {
        synchronized (seenLock) {
            try {
                JSONObject root = new JSONObject();
                root.put("version", SCHEMA_VERSION);
                root.put("baseline", baselineEstablished);
                JSONArray array = new JSONArray();
                seenKeys.stream().sorted().forEach(array::put);
                root.put("seen", array);
                seenPersistence.write(root.toString());
            } catch (JSONException exception) {
                NewXLogger.printException(
                        () -> "Failed to persist NewX seen feature switches",
                        exception
                );
            }
        }
    }

    private static final class Holder {
        private static final FeatureSwitchStore INSTANCE =
                new FeatureSwitchStore(
                        new SettingPersistence(PERSISTENCE_KEY),
                        new SettingPersistence(SEEN_PERSISTENCE_KEY)
                );
    }

    private static final class SettingPersistence implements Persistence {
        private final StringSetting setting;

        SettingPersistence(String key) {
            this.setting = new StringSetting(key, "");
        }

        @Override
        public String read() {
            return setting.get();
        }

        @Override
        public void write(String value) {
            setting.save(value);
        }
    }
}
