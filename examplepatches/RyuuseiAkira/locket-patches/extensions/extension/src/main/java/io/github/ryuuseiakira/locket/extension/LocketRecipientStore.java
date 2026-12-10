// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketRecipientStore.java
// Java / Android API 26+ / Atomic composer recipient presets & last-used selection store

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Persists composer recipient presets and last-used recipient selections atomically in
 * {@code files/locket_recipient_presets.json} and pushes live JSON payloads to JS over
 * {@link LocketJsChannel}.
 */
@SuppressWarnings("unused")
public final class LocketRecipientStore {

    public static final String FILE_NAME = "locket_recipient_presets.json";
    public static final String ALL_FRIENDS_SENTINEL = "__ALL_FRIENDS__";
    public static final String MODE_REMEMBER_LAST = "remember_last";
    public static final String MODE_ACTIVE_PRESET = "active_preset";
    public static final int MAX_PRESETS = 24;
    public static final int MAX_PRESET_NAME_LEN = 48;
    private static final int MAX_FRIENDS_PER_SELECTION = 200;

    private static final Object LOCK = new Object();
    private static final Object IO_LOCK = new Object();
    private static final AtomicLong PERSIST_GEN = new AtomicLong(0L);
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketRecipientStoreIO");
        t.setDaemon(true);
        return t;
    });

    private static volatile File storeDir;
    private static volatile boolean loaded;

    private static Selection lastSelection;
    private static String activePresetName = "";
    private static final List<Preset> PRESETS = new ArrayList<>();

    private LocketRecipientStore() {
    }

    /** Immutable recipient selection (either a friend UID list / {@code __ALL_FRIENDS__} or a groupId). */
    public static final class Selection {
        public final List<String> friends;
        public final String groupId;

        public Selection(List<String> friends, String groupId) {
            this.friends = Collections.unmodifiableList(sanitizeFriends(friends));
            this.groupId = cleanGroupId(groupId);
        }

        public boolean isEmpty() {
            return groupId == null && friends.isEmpty();
        }

        public boolean isEveryone() {
            return groupId == null
                    && (friends.isEmpty() || friends.contains(ALL_FRIENDS_SENTINEL));
        }

        public String toPayloadJson() {
            if (isEmpty()) {
                return "";
            }
            StringBuilder sb = new StringBuilder(64 + friends.size() * 28);
            appendSelectionJson(sb, this);
            return sb.toString();
        }
    }

    /** Immutable named recipient preset. */
    public static final class Preset {
        public final String name;
        public final List<String> friends;
        public final String groupId;

        public Preset(String name, List<String> friends, String groupId) {
            this.name = cleanPresetName(name);
            this.friends = Collections.unmodifiableList(sanitizeFriends(friends));
            this.groupId = cleanGroupId(groupId);
        }

        public Selection toSelection() {
            return new Selection(friends, groupId);
        }

        public boolean isEveryone() {
            return groupId == null
                    && (friends.isEmpty() || friends.contains(ALL_FRIENDS_SENTINEL));
        }
    }

    /** Initializes store directory from {@link Context} and loads persisted state once. */
    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        Context effective = app != null ? app : context;
        File dir = effective.getFilesDir();
        if (dir == null) {
            return;
        }
        final boolean needLoad;
        synchronized (LOCK) {
            if (!dir.equals(storeDir)) {
                storeDir = dir;
                loaded = false;
                lastSelection = null;
                activePresetName = "";
                PRESETS.clear();
            }
            needLoad = !loaded;
        }
        if (needLoad) {
            IO_EXECUTOR.execute(() -> {
                synchronized (LOCK) {
                    ensureLoadedLocked();
                }
            });
        }
    }

    /** Package-private deterministic initializer for JVM unit tests. */
    static void initDir(File dir) {
        synchronized (LOCK) {
            storeDir = dir;
            loaded = false;
            lastSelection = null;
            activePresetName = "";
            PRESETS.clear();
            ensureLoadedLocked();
        }
    }

    /** Package-private helper to drain async persistence writes before test teardown. */
    static void awaitPendingIoForTest() {
        try {
            IO_EXECUTOR.submit(() -> {
            }).get();
        } catch (Exception ignored) {
        }
    }

    /**
     * Records the last sent recipients JSON ({@code {"friends":[...],"groupId":null|"id"}}),
     * persists atomically, and pushes an updated live payload to JS when in {@code remember_last} mode.
     */
    public static void recordLastRecipients(Context context, String json) {
        if (json == null || json.trim().isEmpty()) {
            return;
        }
        if (context != null) {
            init(context);
        } else {
            ensureContextFallbackIfNeeded();
        }
        Selection parsed = parseSelectionJson(json);
        if (parsed == null || parsed.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            lastSelection = parsed;
            schedulePersistAsyncLocked();
        }
        if (MODE_REMEMBER_LAST.equals(LocketPatchesSettings.getOptionString(LocketPatchOption.RECIPIENTS_MODE))) {
            pushLiveUpdate(context);
        }
    }

    /** Creates or updates a named recipient preset atomically and pushes live updates to JS. */
    public static boolean savePreset(Context context, String name, List<String> uids, String groupId) {
        String cleanName = cleanPresetName(name);
        if (cleanName.isEmpty()) {
            return false;
        }
        String cleanGid = cleanGroupId(groupId);
        List<String> cleanFriends = cleanGid != null ? Collections.<String>emptyList() : sanitizeFriends(uids);
        if (cleanGid == null && cleanFriends.isEmpty()) {
            return false;
        }
        if (context != null) {
            init(context);
        } else {
            ensureContextFallbackIfNeeded();
        }
        Preset preset = new Preset(cleanName, cleanFriends, cleanGid);
        synchronized (LOCK) {
            ensureLoadedLocked();
            int existingIdx = findPresetIndexLocked(cleanName);
            if (existingIdx >= 0) {
                String oldName = PRESETS.get(existingIdx).name;
                PRESETS.set(existingIdx, preset);
                if (activePresetName.equalsIgnoreCase(oldName)) {
                    activePresetName = preset.name;
                }
            } else {
                if (PRESETS.size() >= MAX_PRESETS) {
                    return false;
                }
                PRESETS.add(preset);
                if (activePresetName.isEmpty()) {
                    activePresetName = preset.name;
                }
            }
            schedulePersistAsyncLocked();
        }
        pushLiveUpdate(context);
        LocketPatchesLogger.info("Recipients", "Saved recipient preset '" + cleanName + "'");
        return true;
    }

    /** Deletes a named preset atomically and pushes live updates to JS. */
    public static boolean deletePreset(Context context, String name) {
        String cleanName = cleanPresetName(name);
        if (cleanName.isEmpty()) {
            return false;
        }
        if (context != null) {
            init(context);
        } else {
            ensureContextFallbackIfNeeded();
        }
        boolean removed = false;
        synchronized (LOCK) {
            ensureLoadedLocked();
            int idx = findPresetIndexLocked(cleanName);
            if (idx >= 0) {
                String removedName = PRESETS.remove(idx).name;
                if (activePresetName.equalsIgnoreCase(removedName)) {
                    activePresetName = PRESETS.isEmpty() ? "" : PRESETS.get(0).name;
                }
                removed = true;
                schedulePersistAsyncLocked();
            }
        }
        if (removed) {
            pushLiveUpdate(context);
            LocketPatchesLogger.info("Recipients", "Deleted recipient preset '" + cleanName + "'");
        }
        return removed;
    }

    /** Selects the active preset by name (or clears it when {@code name} is null/blank) and pushes live updates. */
    public static void setActivePreset(Context context, String name) {
        if (context != null) {
            init(context);
        } else {
            ensureContextFallbackIfNeeded();
        }
        String cleanName = cleanPresetName(name);
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (cleanName.isEmpty()) {
                activePresetName = "";
            } else {
                int idx = findPresetIndexLocked(cleanName);
                if (idx >= 0) {
                    activePresetName = PRESETS.get(idx).name;
                }
            }
            schedulePersistAsyncLocked();
        }
        pushLiveUpdate(context);
    }

    /** Returns the currently active preset name, or {@code ""} if none is active. */
    public static String getActivePresetName(Context context) {
        if (context != null) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            return activePresetName;
        }
    }

    /** Returns an immutable snapshot list of all saved recipient presets. */
    public static List<Preset> listPresets(Context context) {
        if (context != null) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            return Collections.unmodifiableList(new ArrayList<>(PRESETS));
        }
    }

    /** Returns the last recorded recipient selection, or {@code null} if none has been recorded yet. */
    public static Selection getLastSelection(Context context) {
        if (context != null) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            return lastSelection;
        }
    }

    /**
     * Exports the active composer payload JSON ({@code {"friends":[...],"groupId":null|"id"}})
     * matching {@link LocketPatchOption#RECIPIENTS_MODE}, or {@code ""} if the feature is disabled
     * or no selection/preset exists.
     */
    public static String exportActivePayloadJson(Context context) {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.REMEMBER_RECIPIENTS)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.REMEMBER_RECIPIENTS)) {
            return "";
        }
        if (context != null) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        String mode = LocketPatchesSettings.getOptionString(LocketPatchOption.RECIPIENTS_MODE);
        return exportActivePayloadJsonForMode(mode);
    }

    /** Package-private mode-explicit payload builder for deterministic JVM testing. */
    static String exportActivePayloadJsonForMode(String mode) {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (MODE_ACTIVE_PRESET.equals(mode)) {
                Preset active = findActivePresetLocked();
                return active != null ? active.toSelection().toPayloadJson() : "";
            }
            return lastSelection != null ? lastSelection.toPayloadJson() : "";
        }
    }

    /** Emits the current effective recipient payload over {@link LocketJsChannel} ({@code type="recipients"}). */
    public static void pushLiveUpdate(Context context) {
        String payload = exportActivePayloadJson(context);
        LocketJsChannel.emitJson("recipients", payload);
    }

    /** Exports full store state as JSON for {@link LocketBackupManager}, or {@code null} if empty. */
    public static String exportRawJson() {
        ensureLoadedIfNeeded();
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (lastSelection == null && PRESETS.isEmpty() && activePresetName.isEmpty()) {
                return null;
            }
            return serializeLocked();
        }
    }

    /** Validates and atomically imports store state from {@link LocketBackupManager} JSON. */
    public static void importRawJson(Context context, String rawJson) {
        if (context != null) {
            init(context);
        }
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return;
        }
        String trimmed = rawJson.trim();
        Map<String, Object> root;
        try {
            root = LocketJsonParser.parseObject(trimmed);
        } catch (IllegalArgumentException ex) {
            LocketPatchesLogger.warn("Recipients", "Invalid recipientPresets backup JSON: " + ex.getMessage());
            return;
        }
        Selection importedLast = parseSelectionObject(LocketJsonParser.optObject(root, "last"));
        List<Preset> importedPresets = parsePresetsArray(LocketJsonParser.optArray(root, "presets"));
        String importedActive = cleanPresetName(LocketJsonParser.optString(root, "activePreset", ""));
        boolean activeMatches = false;
        for (Preset p : importedPresets) {
            if (p.name.equalsIgnoreCase(importedActive)) {
                importedActive = p.name;
                activeMatches = true;
                break;
            }
        }
        if (!activeMatches) {
            importedActive = importedPresets.isEmpty() ? "" : importedPresets.get(0).name;
        }

        final File target;
        final String snapshot;
        final boolean empty;
        final long gen;
        synchronized (LOCK) {
            ensureLoadedLocked();
            lastSelection = importedLast;
            PRESETS.clear();
            PRESETS.addAll(importedPresets);
            activePresetName = importedActive;
            gen = PERSIST_GEN.incrementAndGet();
            target = storeFile();
            empty = lastSelection == null && PRESETS.isEmpty() && activePresetName.isEmpty();
            snapshot = empty ? null : serializeLocked();
        }
        writeSyncSnapshot(target, empty, snapshot, gen);
        pushLiveUpdate(context);
        LocketPatchesLogger.info("Recipients", "Imported recipient presets (" + importedPresets.size() + " presets)");
    }

    private static Preset findActivePresetLocked() {
        if (PRESETS.isEmpty()) {
            return null;
        }
        if (!activePresetName.isEmpty()) {
            int idx = findPresetIndexLocked(activePresetName);
            if (idx >= 0) {
                return PRESETS.get(idx);
            }
        }
        return null;
    }

    private static int findPresetIndexLocked(String name) {
        for (int i = 0; i < PRESETS.size(); i++) {
            if (PRESETS.get(i).name.equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static void ensureLoadedIfNeeded() {
        if (loaded) {
            return;
        }
        ensureContextFallbackIfNeeded();
        synchronized (LOCK) {
            ensureLoadedLocked();
        }
    }

    private static void ensureContextFallbackIfNeeded() {
        if (storeDir != null) {
            return;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
        if (ctx == null) {
            ctx = LocketJsChannel.resolveAppContext();
        }
        if (ctx != null) {
            init(ctx);
        }
    }

    private static File storeFile() {
        File dir = storeDir;
        return dir != null ? new File(dir, FILE_NAME) : null;
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        loaded = true;
        lastSelection = null;
        activePresetName = "";
        PRESETS.clear();
        File file = storeFile();
        if (file == null || !file.isFile()) {
            return;
        }
        String content;
        synchronized (IO_LOCK) {
            content = readFileUtf8(file);
        }
        if (content == null || content.trim().isEmpty()) {
            return;
        }
        try {
            Map<String, Object> root = LocketJsonParser.parseObject(content);
            lastSelection = parseSelectionObject(LocketJsonParser.optObject(root, "last"));
            PRESETS.addAll(parsePresetsArray(LocketJsonParser.optArray(root, "presets")));
            String rawActive = cleanPresetName(LocketJsonParser.optString(root, "activePreset", ""));
            if (!rawActive.isEmpty()) {
                int idx = findPresetIndexLocked(rawActive);
                if (idx >= 0) {
                    activePresetName = PRESETS.get(idx).name;
                }
            }
        } catch (IllegalArgumentException ex) {
            LocketPatchesLogger.warn("Recipients", "Corrupt recipient presets JSON; resetting: " + ex.getMessage());
        }
    }

    private static String serializeLocked() {
        StringBuilder sb = new StringBuilder(128 + PRESETS.size() * 96);
        sb.append("{\"last\":");
        if (lastSelection != null && !lastSelection.isEmpty()) {
            appendSelectionJson(sb, lastSelection);
        } else {
            sb.append("null");
        }
        sb.append(",\"activePreset\":");
        LocketJsonParser.appendJsonString(sb, activePresetName);
        sb.append(",\"presets\":[");
        for (int i = 0; i < PRESETS.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            Preset p = PRESETS.get(i);
            sb.append("{\"name\":");
            LocketJsonParser.appendJsonString(sb, p.name);
            sb.append(",\"friends\":[");
            if (p.groupId == null) {
                for (int j = 0; j < p.friends.size(); j++) {
                    if (j > 0) {
                        sb.append(',');
                    }
                    LocketJsonParser.appendJsonString(sb, p.friends.get(j));
                }
            }
            sb.append("],\"groupId\":");
            if (p.groupId != null) {
                LocketJsonParser.appendJsonString(sb, p.groupId);
            } else {
                sb.append("null");
            }
            sb.append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    private static void appendSelectionJson(StringBuilder sb, Selection sel) {
        sb.append("{\"friends\":[");
        if (sel.groupId == null) {
            for (int i = 0; i < sel.friends.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                LocketJsonParser.appendJsonString(sb, sel.friends.get(i));
            }
        }
        sb.append("],\"groupId\":");
        if (sel.groupId != null) {
            LocketJsonParser.appendJsonString(sb, sel.groupId);
        } else {
            sb.append("null");
        }
        sb.append('}');
    }

    private static void schedulePersistAsyncLocked() {
        final File target = storeFile();
        if (target == null) {
            return;
        }
        final long gen = PERSIST_GEN.incrementAndGet();
        final boolean empty = lastSelection == null && PRESETS.isEmpty() && activePresetName.isEmpty();
        final String snapshot = empty ? null : serializeLocked();
        IO_EXECUTOR.execute(() -> {
            if (PERSIST_GEN.get() != gen) {
                return;
            }
            writeSyncSnapshot(target, empty, snapshot, gen);
        });
    }

    private static void writeSyncSnapshot(File target, boolean empty, String snapshot, long gen) {
        if (target == null) {
            return;
        }
        synchronized (IO_LOCK) {
            if (PERSIST_GEN.get() != gen) {
                return;
            }
            if (empty || snapshot == null) {
                if (target.exists() && !target.delete()) {
                    LocketPatchesLogger.debug("Recipients", "Could not remove empty store file");
                }
                return;
            }
            LocketStoreIo.writeAtomicUtf8(target, FILE_NAME + ".tmp", snapshot, "Recipients");
        }
    }

    private static String readFileUtf8(File file) {
        return LocketStoreIo.readUtf8Bounded(file, 2 * 1024 * 1024L, "Recipients");
    }

    static Selection parseSelectionJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return parseSelectionObject(LocketJsonParser.parseObject(raw.trim()));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static Selection parseSelectionObject(Map<String, Object> obj) {
        if (obj == null) {
            return null;
        }
        String gid = LocketJsonParser.isNull(obj, "groupId")
                ? null
                : cleanGroupId(LocketJsonParser.optString(obj, "groupId", null));
        List<String> friends = parseStringList(LocketJsonParser.optArray(obj, "friends"));
        Selection sel = new Selection(gid != null ? Collections.<String>emptyList() : friends, gid);
        return sel.isEmpty() ? null : sel;
    }

    @SuppressWarnings("unchecked")
    private static List<Preset> parsePresetsArray(List<Object> arr) {
        List<Preset> out = new ArrayList<>();
        if (arr == null) {
            return out;
        }
        Set<String> seenNames = new LinkedHashSet<>();
        for (int i = 0; i < arr.size() && out.size() < MAX_PRESETS; i++) {
            Object rawItem = arr.get(i);
            if (!(rawItem instanceof Map)) {
                continue;
            }
            Map<String, Object> item = (Map<String, Object>) rawItem;
            String name = cleanPresetName(LocketJsonParser.optString(item, "name", ""));
            if (name.isEmpty()) {
                continue;
            }
            String lower = name.toLowerCase(java.util.Locale.US);
            if (!seenNames.add(lower)) {
                continue;
            }
            String gid = LocketJsonParser.isNull(item, "groupId")
                    ? null
                    : cleanGroupId(LocketJsonParser.optString(item, "groupId", null));
            List<String> friends = gid != null
                    ? Collections.<String>emptyList()
                    : parseStringList(LocketJsonParser.optArray(item, "friends"));
            if (gid == null && friends.isEmpty()) {
                continue;
            }
            out.add(new Preset(name, friends, gid));
        }
        return out;
    }

    private static List<String> parseStringList(List<Object> arr) {
        if (arr == null) {
            return Collections.emptyList();
        }
        List<String> raw = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            Object item = arr.get(i);
            if (item instanceof String) {
                raw.add((String) item);
            }
        }
        return sanitizeFriends(raw);
    }

    private static List<String> sanitizeFriends(List<String> input) {
        if (input == null || input.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String item : input) {
            if (item == null) {
                continue;
            }
            String trimmed = item.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (ALL_FRIENDS_SENTINEL.equals(trimmed)) {
                return Collections.singletonList(ALL_FRIENDS_SENTINEL);
            }
            unique.add(trimmed);
            if (unique.size() >= MAX_FRIENDS_PER_SELECTION) {
                break;
            }
        }
        return new ArrayList<>(unique);
    }

    private static String cleanGroupId(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed)) {
            return null;
        }
        return trimmed;
    }

    private static String cleanPresetName(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.length() > MAX_PRESET_NAME_LEN) {
            trimmed = trimmed.substring(0, MAX_PRESET_NAME_LEN).trim();
        }
        return trimmed;
    }
}
