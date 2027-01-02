package org.classicbudget.patch;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import org.json.JSONArray;
import org.json.JSONObject;

/** The portable settings shown in Plus, with an explicit allowlist separate from sync state. */
final class PlusSettingsBackup {
    static final int EXPORT = 701;
    static final int IMPORT = 702;
    private static final String FORMAT = "classic-budget-plus-settings";
    private static final int MAX_BYTES = 2 * 1024 * 1024;

    private final Context context;
    private final Map<String, Group> groups = new LinkedHashMap<>();

    private PlusSettingsBackup(Context context) {
        this.context = context;
        group("display", Display.PREFS)
            .choice(PlusLang.KEY, "system", "en", "pl")
            .choice(Display.DARK, "system", "on", "off")
            .choice(PlusTheme.DARK_STYLE, "gray", "black")
            .choice(Display.MOTION, "on", "off")
            .choice(Display.BALANCE_TOAST, "above", "original", "off")
            .choice(PlusMenu.BUTTON, "on", "off")
            .choice("entry_layout", "original", "compact")
            .bool(SuggestionSource.SHOW_RULE_STATUS);
        Group reports = group("reports", ReportData.PREFS).choice("alerts", "on", "off").bool("hide_amounts");
        reports.fields.put("device_labels_json", PlusSettingsBackup::validateLabels);
        for (String report : new String[]{"upcoming", "person", "analysis", "comparison"}) {
            reports.bool("visible." + report);
        }
        Group accounts = group("accounts", AccountSuggest.PREFS)
            .choice("payee_mode", "original", "mine", "my_accounts")
            .choice("default_mode", "original", "mine", "my_accounts");
        accounts.fields.put("excluded", PlusSettingsBackup::validateAccountSet);
        accounts.fields.put("extra_devices", PlusSettingsBackup::validateDeviceList);
        accounts.fields.put("rules", PlusSettingsBackup::validateRules);
        group("location", null).bool("useGps");
        // Notification and bank names → YNAB payee (Notification profiles → Accounts and payees, rule creator).
        Group payees = group("payees", "cb-enable-banking");
        payees.fields.put("payee_rules", PlusSettingsBackup::validatePayeeRules);
        // Bank text → always a transfer between two accounts (by account GUID).
        payees.fields.put(TransferRules.KEY, PlusSettingsBackup::validateTransferRules);
        // Notification profiles with their switches; the notification samples and catalog state stay on the phone.
        Group profiles = group("notification_profiles", AlertProfileListener.STORE).bool(AlertProfilesActivity.ASK_SHARE_OFF);
        profiles.prefixes.put("profile/", PlusSettingsBackup::validateProfile);
        for (String key : new String[]{"on/", "inbox/", AlertProfilesActivity.CONFIRM}) {
            profiles.prefixes.put(key, (pkg, value) -> { requirePackage(pkg); require(value instanceof Boolean); });
        }
        // Account mask → YNAB account, per budget (hashed); the list of seen notifications is not exported.
        group("notification_accounts", "cb-merchant-names").prefixes.put("notification_account:", PlusSettingsBackup::validateMask);
        // Kept only on the phone, by budget folder: the same budget on a new phone gets them back.
        group("budget_goals", "cb-plus-budget-goals").prefixes.put("", (key, value) ->
            require(validKey(key) && value instanceof String && ((String) value).matches("[MR][1-9][0-9]{0,14}")));
        group("transaction_filters", "cb-plus-transaction-filters").prefixes.put("", PlusSettingsBackup::validateFilters);
        Group choices = group("budget_choices", "cb-budget-choices");
        choices.prefixes.put("balance-only-negative:", (key, value) -> { require(validKey(key) && value instanceof Boolean); });
        for (String prefix : new String[]{"balance-excluded:", "zero-excluded:", "quick-excluded:", "folded-groups:"}) {
            choices.prefixes.put(prefix, (key, value) -> { require(validKey(key)); validateIds(value); });
        }
        Group bank = group("bank_options", "cb-enable-banking").bool("import_pending").bool("auto_save");
        bank.fields.put("sync_interval", value -> {
            boolean known = false;
            for (int minutes : BankSync.INTERVALS) known |= Integer.valueOf(minutes).equals(value);
            require(known);
        });
    }

    static void pick(Activity activity, int request) {
        Intent intent = new Intent(request == EXPORT ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE).setType("application/json");
        if (request == EXPORT) intent.putExtra(Intent.EXTRA_TITLE, "ynab-plus-settings.json");
        try {
            activity.startActivityForResult(intent, request);
        } catch (android.content.ActivityNotFoundException failure) {
            toast(activity, tr("No file picker is available.", "Brak aplikacji do wyboru pliku."));
        }
    }

    static void fileSelected(Activity activity, int request, Uri uri) {
        new Thread(() -> {
            try {
                PlusSettingsBackup backup = new PlusSettingsBackup(activity.getApplicationContext());
                if (request == EXPORT) {
                    backup.write(uri);
                    activity.runOnUiThread(() -> toast(activity, tr("Plus settings exported.", "Wyeksportowano ustawienia Plus.")));
                } else {
                    Map<Group, JSONObject> values = backup.read(uri);
                    activity.runOnUiThread(() -> {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        new PlusTheme.Alert(activity)
                            .setTitle(tr("Import Plus settings?", "Zaimportować ustawienia Plus?"))
                            .setMessage(tr("The file will replace the Plus settings it contains, including the account and payee rules, category goals and saved filters. "
                                    + "Notification profiles and bank account numbers from the file are added or updated; others stay.",
                                "Plik zastąpi zapisane w nim ustawienia Plus, w tym reguły kont i płatników, cele kategorii i zapisane filtry. "
                                    + "Profile powiadomień i numery rachunków z pliku zostaną dodane lub zaktualizowane, pozostałe zostają."))
                            .setNegativeButton(tr("Cancel", "Anuluj"), null)
                            .setPositiveButton(tr("Import", "Importuj"), (dialog, which) -> {
                                try {
                                    backup.apply(values);
                                    Display.applyNightMode(activity);
                                    toast(activity, tr("Plus settings imported.", "Zaimportowano ustawienia Plus."));
                                    activity.recreate();
                                } catch (Exception failure) {
                                    toast(activity, tr("Could not save the imported settings.", "Nie udało się zapisać importowanych ustawień."));
                                }
                            }).show();
                    });
                }
            } catch (Exception failure) {
                activity.runOnUiThread(() -> toast(activity, request == EXPORT
                    ? tr("Could not write the Plus settings file.", "Nie udało się zapisać pliku ustawień Plus.")
                    : tr("This file is not a supported Plus settings backup.", "Ten plik nie jest obsługiwaną kopią ustawień Plus.")));
            }
        }, "PlusSettingsBackup").start();
    }

    private Group group(String name, String preferenceFile) {
        SharedPreferences prefs = preferenceFile == null ? PreferenceManager.getDefaultSharedPreferences(context)
            : context.getSharedPreferences(preferenceFile, Context.MODE_PRIVATE);
        Group group = new Group(prefs);
        groups.put(name, group);
        return group;
    }

    private void write(Uri uri) throws Exception {
        JSONObject settings = new JSONObject();
        for (Map.Entry<String, Group> entry : groups.entrySet()) {
            settings.put(entry.getKey(), entry.getValue().snapshot());
        }
        byte[] data = new JSONObject().put("format", FORMAT).put("version", 1)
            .put("settings", settings).toString(2).getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_BYTES) throw new IOException("Settings file too large");
        try (OutputStream stream = context.getContentResolver().openOutputStream(uri, "wt")) {
            if (stream == null) throw new IOException("Settings file unavailable");
            stream.write(data);
        }
    }

    private Map<Group, JSONObject> read(Uri uri) throws Exception {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
            if (stream == null) throw new IOException("Settings file unavailable");
            byte[] buffer = new byte[4096];
            int size;
            while ((size = stream.read(buffer)) != -1) {
                if (data.size() + size > MAX_BYTES) throw new IOException("Settings file too large");
                data.write(buffer, 0, size);
            }
        }
        JSONObject backup = new JSONObject(new String(data.toByteArray(), StandardCharsets.UTF_8));
        require(FORMAT.equals(backup.getString("format")) && Integer.valueOf(1).equals(backup.get("version")));
        JSONObject settings = backup.getJSONObject("settings");
        Map<Group, JSONObject> result = new LinkedHashMap<>();
        for (Map.Entry<String, Group> entry : groups.entrySet()) {
            if (!settings.has(entry.getKey())) continue;
            Group group = entry.getValue();
            JSONObject source = settings.getJSONObject(entry.getKey());
            JSONObject valid = new JSONObject();
            java.util.Iterator<String> keys = source.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                Object value = source.get(key);
                Validator field = group.fields.get(key);
                if (field != null) {
                    if (value != JSONObject.NULL) field.validate(value);
                    valid.put(key, value);
                    continue;
                }
                String prefix = group.prefixOf(key);
                if (prefix == null) continue;
                require(value != JSONObject.NULL);
                group.prefixes.get(prefix).validate(key.substring(prefix.length()), value);
                valid.put(key, value);
            }
            if (valid.length() != 0) result.put(group, valid);
        }
        require(!result.isEmpty());
        return result;
    }

    private void apply(Map<Group, JSONObject> values) throws Exception {
        Map<Group, JSONObject> originals = new LinkedHashMap<>();
        List<Group> applied = new ArrayList<>();
        for (Group group : values.keySet()) originals.put(group, group.snapshot());
        try {
            for (Map.Entry<Group, JSONObject> entry : values.entrySet()) {
                applied.add(entry.getKey());
                if (!entry.getKey().save(entry.getValue(), false)) throw new IOException("Settings write failed");
            }
        } catch (Exception failure) {
            for (Group group : applied) group.save(originals.get(group), true);
            throw failure;
        }
    }

    private interface Validator {
        void validate(Object value) throws Exception;
    }

    private interface KeyValidator {
        void validate(String suffix, Object value) throws Exception;
    }

    private static final class Group {
        final SharedPreferences preferences;
        final Map<String, Validator> fields = new LinkedHashMap<>();
        /** Keys made of a prefix and a name (one per package or account mask); import adds or updates them. */
        final Map<String, KeyValidator> prefixes = new LinkedHashMap<>();

        Group(SharedPreferences preferences) {
            this.preferences = preferences;
        }

        Group choice(String key, String... options) {
            fields.put(key, value -> require(value instanceof String && Arrays.asList(options).contains(value)));
            return this;
        }

        Group bool(String key) {
            fields.put(key, value -> require(value instanceof Boolean));
            return this;
        }

        JSONObject snapshot() throws Exception {
            JSONObject result = new JSONObject();
            Map<String, ?> all = preferences.getAll();
            for (String key : fields.keySet()) {
                Object value = all.get(key);
                if (value instanceof java.util.Set) value = new JSONArray((java.util.Set<?>) value);
                result.put(key, value == null ? JSONObject.NULL : value);
            }
            for (Map.Entry<String, ?> entry : new java.util.TreeMap<>(all).entrySet()) {
                Object value = entry.getValue();
                if (value instanceof java.util.Set) value = new JSONArray((java.util.Set<?>) value);
                if (prefixOf(entry.getKey()) != null && value != null) result.put(entry.getKey(), value);
            }
            return result;
        }

        String prefixOf(String key) {
            for (String prefix : prefixes.keySet()) {
                if (key.startsWith(prefix) && key.length() > prefix.length()) return prefix;
            }
            return null;
        }

        /** exact: also remove prefixed keys missing from values (used to roll back a failed import). */
        boolean save(JSONObject values, boolean exact) throws Exception {
            SharedPreferences.Editor editor = preferences.edit();
            List<String> keys = new ArrayList<>(fields.keySet());
            java.util.Iterator<String> names = values.keys();
            while (names.hasNext()) {
                String key = names.next();
                if (!fields.containsKey(key) && prefixOf(key) != null) keys.add(key);
            }
            if (exact) {
                for (String key : preferences.getAll().keySet()) {
                    if (prefixOf(key) != null && !values.has(key)) editor.remove(key);
                }
            }
            for (String key : keys) {
                if (!values.has(key)) continue;
                Object value = values.get(key);
                if (value == JSONObject.NULL) editor.remove(key);
                else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
                else if (value instanceof String) editor.putString(key, (String) value);
                else if (value instanceof Integer) editor.putInt(key, (Integer) value);
                else if (value instanceof JSONArray) {
                    TreeSet<String> items = new TreeSet<>();
                    JSONArray list = (JSONArray) value;
                    for (int i = 0; i < list.length(); i++) items.add(list.getString(i));
                    editor.putStringSet(key, items);
                } else throw new IOException("Invalid preference type");
            }
            return editor.commit();
        }
    }

    private static void validateAccountSet(Object value) throws Exception {
        require(value instanceof JSONArray);
        JSONArray list = (JSONArray) value;
        for (int i = 0; i < list.length(); i++) {
            require(list.get(i) instanceof String && list.getString(i).matches("[A-Za-z0-9-]{1,64}"));
        }
    }

    private static boolean validKey(String key) {
        return !key.isEmpty() && key.length() <= 1000;
    }

    /** Category and group ids: a GUID, or a fixed one like "MasterCategory/__Hidden__". */
    private static void validateIds(Object value) throws Exception {
        require(value instanceof JSONArray);
        JSONArray list = (JSONArray) value;
        for (int i = 0; i < list.length(); i++) {
            require(list.get(i) instanceof String && list.getString(i).matches("[A-Za-z0-9_/:.-]{1,100}"));
        }
    }

    /** Named filters of one budget: {name: filter}. */
    private static void validateFilters(String budget, Object value) throws Exception {
        require(validKey(budget) && value instanceof String);
        JSONObject filters = new JSONObject((String) value);
        java.util.Iterator<String> names = filters.keys();
        while (names.hasNext()) TransactionFilter.decode(filters.getJSONObject(names.next()));
    }

    private static void validateDeviceList(Object value) throws Exception {
        require(value instanceof String);
        String list = ((String) value).trim();
        if (!list.isEmpty()) require(list.matches("[A-Z]{1,3}([,; ]+[A-Z]{1,3})*"));
    }

    private static void validateLabels(Object value) throws Exception {
        require(value instanceof String);
        JSONObject labels = new JSONObject((String) value);
        java.util.Iterator<String> keys = labels.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            require(key.matches("[A-Z]{1,3}") && labels.get(key) instanceof String);
        }
    }

    private static void validateRules(Object value) throws Exception {
        require(value instanceof String);
        JSONArray rules = new JSONArray((String) value);
        require(rules.length() <= 200);
        for (int i = 0; i < rules.length(); i++) {
            JSONObject rule = rules.getJSONObject(i);
            require(rule.get("text") instanceof String && !rule.getString("text").trim().isEmpty());
            require(Arrays.asList("is", "contains").contains(rule.get("match")));
            require(rule.get("account") instanceof String && rule.get("category") instanceof String);
        }
    }

    private static void validatePayeeRules(Object value) throws Exception {
        require(value instanceof String);
        String text = (String) value;
        if (text.isEmpty()) return;
        JSONArray rules = new JSONArray(text);
        require(rules.length() <= 500 && PayeeRules.decode(text).size() == rules.length());
    }

    private static void validateTransferRules(Object value) throws Exception {
        require(value instanceof String);
        String text = (String) value;
        if (text.isEmpty()) return;
        JSONArray rules = new JSONArray(text);
        require(rules.length() <= TransferRules.MAX && TransferRules.decode(text).size() == rules.length());
    }

    private static void validateProfile(String pkg, Object value) throws Exception {
        requirePackage(pkg);
        require(value instanceof String);
        new AlertProfile((String) value);
    }

    /** notification_account:{package}:{sha-256 of the budget}:{mask or @} → YNAB account id. */
    private static void validateMask(String suffix, Object value) throws Exception {
        String[] parts = suffix.split(":", 3);
        require(parts.length == 3 && parts[1].matches("[0-9a-f]{64}") && ("@".equals(parts[2]) || NotificationRules.validMask(parts[2])));
        requirePackage(parts[0]);
        require(value instanceof String && ((String) value).matches("[A-Za-z0-9-]{1,64}"));
    }

    private static void requirePackage(String pkg) throws IOException {
        require(pkg.length() <= 255 && pkg.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+"));
    }

    private static void require(boolean valid) throws IOException {
        if (!valid) throw new IOException("Invalid settings backup");
    }

    private static String tr(String en, String pl) {
        return PlusLang.tr(en, pl);
    }

    private static void toast(Activity activity, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }
}
