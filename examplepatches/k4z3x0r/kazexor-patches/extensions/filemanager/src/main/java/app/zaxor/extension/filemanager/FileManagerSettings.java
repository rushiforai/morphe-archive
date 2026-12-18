/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/filemanager/src/main/java/app/zaxor/extension/filemanager/FileManagerSettings.java

package app.zaxor.extension.filemanager;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class FileManagerSettings {

    private static final String PREFS_NAME = "kazexor_filemanager_x0r_prefs";
    private static final String KEY_MASTER_PAUSED = "fm_master_paused";
    private static final String KEY_FLOATING_PILL = "fm_floating_pill";
    private static final String KEY_PINNED_FOLDERS = "fm_pinned_folders";
    private static final String KEY_CUSTOM_FOLDERS = "fm_custom_folders";

    private static volatile SharedPreferences prefs;
    private static volatile Context appContext;
    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final ConcurrentHashMap<String, Boolean> MEM_FLAGS = new ConcurrentHashMap<>();

    private FileManagerSettings() {}

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (prefs == null) {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED.add(featureId);
        }
    }

    public static boolean isApplied(FileManagerPatchFeature f) {
        return f != null && APPLIED.contains(f.id);
    }

    public static int getAppliedCount() {
        int count = 0;
        for (FileManagerPatchFeature f : FileManagerPatchFeature.values()) {
            if (isApplied(f)) count++;
        }
        return count;
    }

    public static int getActiveCount() {
        int count = 0;
        for (FileManagerPatchFeature f : FileManagerPatchFeature.values()) {
            if (isFeatureActive(f)) count++;
        }
        return count;
    }

    public static boolean isMasterPaused() {
        SharedPreferences sp = prefs;
        if (sp != null) return sp.getBoolean(KEY_MASTER_PAUSED, false);
        Boolean b = MEM_FLAGS.get(KEY_MASTER_PAUSED);
        return b != null && b;
    }

    public static void setMasterPaused(boolean paused) {
        MEM_FLAGS.put(KEY_MASTER_PAUSED, paused);
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putBoolean(KEY_MASTER_PAUSED, paused).apply();
    }

    /** Floating X0R Pill is strictly OFF by default (Zero-Clutter invariant). */
    public static boolean isFloatingPillEnabled() {
        SharedPreferences sp = prefs;
        if (sp != null) return sp.getBoolean(KEY_FLOATING_PILL, false);
        Boolean b = MEM_FLAGS.get(KEY_FLOATING_PILL);
        return b != null && b;
    }

    public static void setFloatingPillEnabled(boolean enabled) {
        MEM_FLAGS.put(KEY_FLOATING_PILL, enabled);
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putBoolean(KEY_FLOATING_PILL, enabled).apply();
    }

    public static boolean isFeatureToggledOn(FileManagerPatchFeature f) {
        if (f == null) return false;
        SharedPreferences sp = prefs;
        if (sp != null) return sp.getBoolean("feat_" + f.id, f.defaultOn);
        Boolean b = MEM_FLAGS.get("feat_" + f.id);
        return b != null ? b : f.defaultOn;
    }

    public static void setFeatureToggledOn(FileManagerPatchFeature f, boolean on) {
        if (f == null) return;
        MEM_FLAGS.put("feat_" + f.id, on);
        SharedPreferences sp = prefs;
        if (sp != null) sp.edit().putBoolean("feat_" + f.id, on).apply();
    }

    public static boolean isFeatureActive(FileManagerPatchFeature f) {
        return f != null && !isMasterPaused() && isApplied(f) && isFeatureToggledOn(f);
    }

    public static List<String> getPinnedFolders() {
        return readList(KEY_PINNED_FOLDERS);
    }

    public static boolean togglePinnedFolder(String path) {
        if (path == null || path.trim().isEmpty()) return false;
        List<String> list = new ArrayList<>(getPinnedFolders());
        boolean pinned;
        if (list.contains(path)) {
            list.remove(path);
            pinned = false;
        } else {
            list.add(0, path);
            pinned = true;
        }
        writeList(KEY_PINNED_FOLDERS, list);
        return pinned;
    }

    public static List<String> getCustomFolders() {
        return readList(KEY_CUSTOM_FOLDERS);
    }

    public static void addCustomFolder(String path, boolean pin) {
        if (path == null || path.trim().isEmpty()) return;
        List<String> list = new ArrayList<>(getCustomFolders());
        if (!list.contains(path)) {
            list.add(0, path);
            writeList(KEY_CUSTOM_FOLDERS, list);
        }
        if (pin && !getPinnedFolders().contains(path)) {
            togglePinnedFolder(path);
        }
    }

    public static void removeCustomFolder(String path) {
        List<String> custom = new ArrayList<>(getCustomFolders());
        if (custom.remove(path)) writeList(KEY_CUSTOM_FOLDERS, custom);
        List<String> pinned = new ArrayList<>(getPinnedFolders());
        if (pinned.remove(path)) writeList(KEY_PINNED_FOLDERS, pinned);
    }

    private static List<String> readList(String key) {
        SharedPreferences sp = prefs;
        String raw = sp != null ? sp.getString(key, "") : "";
        if (raw == null || raw.trim().isEmpty()) return Collections.emptyList();
        Set<String> out = new LinkedHashSet<>();
        for (String line : raw.split("\n")) {
            String t = line.trim();
            if (!t.isEmpty()) out.add(t);
        }
        return new ArrayList<>(out);
    }

    private static void writeList(String key, List<String> list) {
        SharedPreferences sp = prefs;
        if (sp == null) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(list.get(i));
        }
        sp.edit().putString(key, sb.toString()).apply();
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static void resetForTests() {
        APPLIED.clear();
        MEM_FLAGS.clear();
        prefs = null;
    }
}
