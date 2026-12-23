/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.settings;

import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.hushthreads.ads.RepostSettings;
import app.morphe.extension.hushthreads.comments.CommentSettings;
import app.morphe.extension.hushthreads.download.SaveSettings;
import app.morphe.extension.hushthreads.misc.ShareDomain;
import app.morphe.extension.hushthreads.misc.SimRegions;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.SettingsJson;

/**
 * Keeps a setting nobody touched on the value it had when a later build changes its default.
 *
 * <p>A switch left at its default isn't stored, so it reads the default of whichever build runs,
 * and a new default would turn it without a word. So the main process keeps a receipt in the
 * settings store: the families this build carries and the default of every switch this install
 * has had. When the switches load, one that isn't stored and whose default isn't the receipt's gets
 * the receipt's default saved as its value, before anything reads it, in one commit that also marks
 * it settled in the receipt. Only once that's saved is the receipt replaced with this build's, when
 * Threads' start finishes. A stored switch is the person's choice and is never touched.
 *
 * <p>A switch whose family was never in a build on this phone isn't in the receipt, so it starts on
 * the new build's default, as a new switch does. One whose family a build leaves out stays in the
 * receipt, so it's still known when the family comes back. An install with no receipt, or one this
 * build can't read, isn't guessed at: its switches keep the current defaults, and the receipt
 * starts there.
 *
 * <p>Only stored values and defaults are compared, never what a paused Threads is answered, so a
 * pause or safe mode can't turn into saved choices. Another process runs on the same values in
 * memory and writes nothing. No setting has the receipt's name, so a settings file never carries
 * it and an import can't write it.
 *
 * <p>The two steps are apart because {@link PatchFamily}, which knows the families, loads
 * {@link Settings}: the switches' own loading can't ask it without the two classes loading each
 * other, which two threads could do at once and wait on each other forever.
 *
 * <p>The settings that aren't switches (the save folder, the SIM region and the rest) are declared
 * outside {@link Settings}, so for the same reason they're compared in the second step. What
 * Threads read of one before its start finished keeps this build's default until the next start.
 * The receipt names their defaults apart from the switches', where a build from before it had them
 * doesn't look.
 */
public final class SettingsUpgrade {
    /** The receipt's key in the settings store. */
    static final String RECEIPT = "hushthreads_settings_receipt";
    /** The receipt shape this build writes and reads. Any other is read as no receipt. */
    static final int SCHEMA = 1;
    /** Far more than a receipt needs: one naming every family and switch of 0.0.19 is about 2 KB. */
    static final int MAX_BYTES = 8192;

    static final String SCHEMA_NAME = "schema";
    static final String FAMILIES_NAME = "families";
    static final String DEFAULTS_NAME = "defaults";
    /** The defaults of the settings that aren't switches, each as the text the store would hold. */
    static final String VALUES_NAME = "values";

    private static final SettingsJson.Limits LIMITS = new SettingsJson.Limits(3, 256, 64, 64, MAX_BYTES);

    /**
     * Whether this process kept every earlier default it had to, so the receipt naming them may
     * be replaced. Only the main process sets it.
     */
    private static volatile boolean earlierDefaultsSaved;

    private SettingsUpgrade() {
    }

    /** From {@link Settings}' static initializer, once every switch it declares has loaded. */
    static void onSwitchesLoaded(Class<?> holder) {
        earlierDefaultsSaved = false;
        try {
            int kept = keepEarlierDefaults(store(), declaredSwitches(holder));
            earlierDefaultsSaved = kept >= 0 && Utils.isMainProcess();
        } catch (RuntimeException failure) {
            Logger.printException(() -> "Settings upgrade: couldn't compare the switches with the last build", failure);
        }
    }

    /** From the end of Threads' start, in the main process: this build's receipt. */
    static void onThreadsStarted() {
        try {
            // Nothing may have read a switch by the end of Threads' start, and then the switches
            // haven't loaded or been compared. PatchFamily loads them, so ask it first.
            Set<PatchFamily> families = PatchFamily.inThisBuild();
            if (!earlierDefaultsSaved || !keepEarlierValues(store(), values().keySet())) {
                Logger.printInfo(() -> "Settings upgrade: the receipt waits until the earlier defaults are saved");
                return;
            }
            replaceReceipt(store(), families);
        } catch (RuntimeException failure) {
            Logger.printException(() -> "Settings upgrade: couldn't save the receipt", failure);
        }
    }

    /** The store every switch is saved in. */
    private static SharedPreferences store() {
        return Setting.preferences.preferences;
    }

    /**
     * Gives each of [switches] that isn't stored the default the receipt in [store] names, when
     * that isn't its default now. The main process saves them in one commit first. Another
     * process only runs on them.
     *
     * @return how many switches got their earlier default, or -1 when the commit failed and
     * nothing changed.
     */
    static int keepEarlierDefaults(SharedPreferences store, List<BooleanSetting> switches) {
        Receipt earlier = Receipt.parse(receiptText(store));
        if (earlier == null) return 0;
        Map<BooleanSetting, Boolean> kept = new LinkedHashMap<>();
        for (BooleanSetting setting : switches) {
            Boolean before = earlier.defaults.get(setting.key);
            if (before != null && !before.equals(setting.defaultValue) && !store.contains(setting.key)) {
                kept.put(setting, before);
            }
        }
        if (kept.isEmpty()) return 0;
        if (Utils.isMainProcess()) {
            try {
                SharedPreferences.Editor editor = store.edit();
                // The same commit marks each kept switch with today's default in the receipt. If the
                // full receipt is never written, a switch the person turns to today's default later
                // isn't taken back to the earlier one on the next start.
                Map<String, Boolean> settled = new LinkedHashMap<>(earlier.defaults);
                for (Map.Entry<BooleanSetting, Boolean> entry : kept.entrySet()) {
                    editor.putBoolean(entry.getKey().key, entry.getValue());
                    settled.put(entry.getKey().key, entry.getKey().defaultValue);
                }
                editor.putString(RECEIPT, Receipt.write(earlier.families, settled, earlier.values));
                if (!editor.commit()) throw new IllegalStateException("The settings store refused the commit");
            } catch (RuntimeException failure) {
                // Nothing changes. The receipt stays, so the next start tries again.
                Logger.printException(() -> "Settings upgrade: couldn't keep the earlier defaults", failure);
                return -1;
            }
            Logger.printInfo(() -> "Settings upgrade: kept the earlier default of " + kept.keySet());
        }
        for (Map.Entry<BooleanSetting, Boolean> entry : kept.entrySet()) {
            BooleanSetting.privateSetValue(entry.getKey(), entry.getValue());
        }
        return kept.size();
    }

    /**
     * The same for the settings that aren't switches: each of [settings] that isn't stored gets the
     * default the receipt in [store] names, when that isn't its default now and this build still
     * has it. For the main process only.
     *
     * @return false when the commit failed and nothing changed.
     */
    static boolean keepEarlierValues(SharedPreferences store, Collection<Setting<?>> settings) {
        // Every setting's save holds this lock, so none lands between the look and the commit.
        synchronized (Setting.class) {
            Receipt earlier = Receipt.parse(receiptText(store));
            if (earlier == null) return true;
            Map<Setting<?>, String> kept = new LinkedHashMap<>();
            Map<String, String> settled = new LinkedHashMap<>(earlier.values);
            for (Setting<?> setting : settings) {
                String before = earlier.values.get(setting.key);
                String now = storedText(setting.defaultValue);
                if (before == null || before.equals(now) || store.contains(setting.key) || !canHold(setting, before)) continue;
                kept.put(setting, before);
                settled.put(setting.key, now);
            }
            if (kept.isEmpty()) return true;
            try {
                SharedPreferences.Editor editor = store.edit();
                for (Map.Entry<Setting<?>, String> entry : kept.entrySet()) {
                    editor.putString(entry.getKey().key, entry.getValue());
                }
                editor.putString(RECEIPT, Receipt.write(earlier.families, earlier.defaults, settled));
                if (!editor.commit()) throw new IllegalStateException("The settings store refused the commit");
            } catch (RuntimeException failure) {
                Logger.printException(() -> "Settings upgrade: couldn't keep the earlier values", failure);
                return false;
            }
            for (Map.Entry<Setting<?>, String> entry : kept.entrySet()) {
                Setting.privateSetValueFromString(entry.getKey(), entry.getValue());
            }
            Logger.printInfo(() -> "Settings upgrade: kept the earlier default of " + kept.size() + " settings that aren't switches");
            return true;
        }
    }

    /** What the settings store holds for [value], a setting's that isn't a switch. */
    private static String storedText(Object value) {
        return value instanceof Enum ? ((Enum<?>) value).name() : value.toString();
    }

    /** Whether [setting] can hold [text] in this build: a choice or a number has to be one it still knows. */
    private static boolean canHold(Setting<?> setting, String text) {
        if (setting.defaultValue instanceof Enum) {
            for (Object choice : ((Enum<?>) setting.defaultValue).getDeclaringClass().getEnumConstants()) {
                if (((Enum<?>) choice).name().equals(text)) return true;
            }
            return false;
        }
        if (setting.defaultValue instanceof Integer) {
            try {
                Integer.parseInt(text);
            } catch (NumberFormatException notANumber) {
                return false;
            }
        }
        return true;
    }

    /**
     * Replaces the receipt in [store] with this [build]'s families and the defaults of the
     * settings this install has had, and writes nothing when that's what it holds already.
     *
     * @return whether the store holds this build's receipt now.
     */
    static boolean replaceReceipt(SharedPreferences store, Set<PatchFamily> build) {
        if (!Utils.isMainProcess()) return false;
        String text = receiptText(store);
        Receipt earlier = Receipt.parse(text);
        Map<String, Boolean> defaults = new LinkedHashMap<>();
        for (Map.Entry<BooleanSetting, PatchFamily> entry : switches().entrySet()) {
            BooleanSetting setting = entry.getKey();
            PatchFamily family = entry.getValue();
            // Once a switch is stored, or has been in a build, it's this install's: left at this
            // build's default later, that default is what the person had.
            if (family == null || build.contains(family) || store.contains(setting.key)
                    || (earlier != null && earlier.defaults.containsKey(setting.key))) {
                defaults.put(setting.key, setting.defaultValue);
            }
        }
        Map<String, String> values = new LinkedHashMap<>();
        for (Map.Entry<Setting<?>, Set<PatchFamily>> entry : values().entrySet()) {
            Setting<?> setting = entry.getKey();
            if (!Collections.disjoint(build, entry.getValue()) || store.contains(setting.key)
                    || (earlier != null && earlier.values.containsKey(setting.key))) {
                values.put(setting.key, storedText(setting.defaultValue));
            }
        }
        List<String> families = new ArrayList<>();
        for (PatchFamily family : PatchFamily.values()) {
            if (build.contains(family)) families.add(family.name());
        }
        String receipt = Receipt.write(families, defaults, values);
        if (receipt.equals(text)) return true;
        if (earlier != null) {
            logFamilies(earlier.families, build);
        } else if (text != null) {
            Logger.printInfo(() -> "Settings upgrade: replaced a receipt this build can't read, without guessing");
        }
        try {
            if (!store.edit().putString(RECEIPT, receipt).commit()) {
                throw new IllegalStateException("The settings store refused the commit");
            }
            return true;
        } catch (RuntimeException failure) {
            // The receipt from before stays, and with it what the next start compares against.
            Logger.printException(() -> "Settings upgrade: couldn't save the receipt", failure);
            return false;
        }
    }

    /** Every switch the receipt can hold, with its family, or null for the settings entry's own. */
    static Map<BooleanSetting, PatchFamily> switches() {
        Map<BooleanSetting, PatchFamily> all = new LinkedHashMap<>();
        for (BooleanSetting setting : PatchFamily.ENTRY_SWITCHES) all.put(setting, null);
        for (PatchFamily family : PatchFamily.values()) {
            for (BooleanSetting setting : family.switches) all.put(setting, family);
        }
        return all;
    }

    /** Every setting the receipt can hold that isn't a switch, with the families that read it. */
    static Map<Setting<?>, Set<PatchFamily>> values() {
        Map<Setting<?>, Set<PatchFamily>> all = new LinkedHashMap<>();
        all.put(CommentSettings.FILTER_COMMENT_PATTERNS, EnumSet.of(PatchFamily.FILTER_COMMENTS, PatchFamily.FILTER_FEED_POSTS));
        all.put(RepostSettings.ACCOUNTS, EnumSet.of(PatchFamily.HIDE_REPOSTS));
        Set<PatchFamily> save = EnumSet.of(PatchFamily.SAVE_MEDIA);
        all.put(SaveSettings.DOWNLOAD_QUALITY, save);
        all.put(SaveSettings.SAVE_FOLDER, save);
        all.put(SaveSettings.FILENAME_TEMPLATE, save);
        all.put(SaveSettings.REPLY_LIMIT, save);
        all.put(SaveSettings.REPLY_DEPTH, save);
        all.put(SimRegions.REGION, EnumSet.of(PatchFamily.SPOOF_SIM_REGION));
        all.put(ShareDomain.DOMAIN, EnumSet.of(PatchFamily.SANITIZE_SHARING_LINKS));
        return all;
    }

    /** The switches [holder] declares, read from its fields so its loading needs no other class. */
    static List<BooleanSetting> declaredSwitches(Class<?> holder) {
        List<BooleanSetting> found = new ArrayList<>();
        for (Field field : holder.getDeclaredFields()) {
            int modifiers = field.getModifiers();
            if (!Modifier.isStatic(modifiers) || !BooleanSetting.class.isAssignableFrom(field.getType())) continue;
            try {
                field.setAccessible(true);
                Object setting = field.get(null);
                if (setting != null) found.add((BooleanSetting) setting);
            } catch (IllegalAccessException unreadable) {
                throw new IllegalStateException(unreadable);
            }
        }
        return found;
    }

    @Nullable
    private static String receiptText(SharedPreferences store) {
        try {
            return store.getString(RECEIPT, null);
        } catch (ClassCastException notText) {
            return null;
        }
    }

    private static void logFamilies(Set<String> before, Set<PatchFamily> build) {
        List<String> added = new ArrayList<>();
        List<String> left = new ArrayList<>(before);
        for (PatchFamily family : build) {
            if (!left.remove(family.name())) added.add(family.name());
        }
        if (!added.isEmpty() || !left.isEmpty()) {
            Logger.printInfo(() -> "Settings upgrade: families added " + added + ", left out " + left);
        }
    }

    /** A receipt as one build wrote it. */
    static final class Receipt {
        /** Family names as the build wrote them, ones this build doesn't know included. */
        final Set<String> families;
        final Map<String, Boolean> defaults;
        /** Empty for a receipt from before it named the settings that aren't switches. */
        final Map<String, String> values;

        private Receipt(Set<String> families, Map<String, Boolean> defaults, Map<String, String> values) {
            this.families = families;
            this.defaults = defaults;
            this.values = values;
        }

        /** The receipt [text] holds, or null when there's none, or none this build can read. */
        @Nullable
        static Receipt parse(@Nullable String text) {
            if (text == null) return null;
            try {
                JSONObject root = SettingsJson.parseObject(text, LIMITS);
                Object schema = root.opt(SCHEMA_NAME);
                Object families = root.opt(FAMILIES_NAME);
                Object defaults = root.opt(DEFAULTS_NAME);
                Object others = root.has(VALUES_NAME) ? root.opt(VALUES_NAME) : new JSONObject();
                if (!(schema instanceof Integer) || (Integer) schema != SCHEMA
                        || !(families instanceof JSONArray) || !(defaults instanceof JSONObject)
                        || !(others instanceof JSONObject)) {
                    return null;
                }
                Set<String> names = new LinkedHashSet<>();
                JSONArray list = (JSONArray) families;
                for (int index = 0; index < list.length(); index++) {
                    Object name = list.opt(index);
                    if (!(name instanceof String)) return null;
                    names.add((String) name);
                }
                Map<String, Boolean> switches = new LinkedHashMap<>();
                JSONObject table = (JSONObject) defaults;
                for (Iterator<String> keys = table.keys(); keys.hasNext(); ) {
                    String key = keys.next();
                    Object value = table.opt(key);
                    if (!(value instanceof Boolean)) return null;
                    switches.put(key, (Boolean) value);
                }
                Map<String, String> values = new LinkedHashMap<>();
                JSONObject texts = (JSONObject) others;
                for (Iterator<String> keys = texts.keys(); keys.hasNext(); ) {
                    String key = keys.next();
                    Object value = texts.opt(key);
                    if (!(value instanceof String)) return null;
                    values.put(key, (String) value);
                }
                return new Receipt(names, switches, values);
            } catch (IOException | JSONException | RuntimeException unreadable) {
                return null;
            }
        }

        static String write(Collection<String> familyNames, Map<String, Boolean> defaults, Map<String, String> values) {
            try {
                JSONArray families = new JSONArray();
                for (String name : familyNames) families.put(name);
                JSONObject switches = new JSONObject();
                for (Map.Entry<String, Boolean> entry : defaults.entrySet()) {
                    switches.put(entry.getKey(), entry.getValue().booleanValue());
                }
                JSONObject others = new JSONObject();
                for (Map.Entry<String, String> entry : values.entrySet()) others.put(entry.getKey(), entry.getValue());
                return new JSONObject()
                        .put(SCHEMA_NAME, SCHEMA)
                        .put(FAMILIES_NAME, families)
                        .put(DEFAULTS_NAME, switches)
                        .put(VALUES_NAME, others)
                        .toString();
            } catch (JSONException impossible) {
                throw new IllegalStateException(impossible);
            }
        }
    }
}
