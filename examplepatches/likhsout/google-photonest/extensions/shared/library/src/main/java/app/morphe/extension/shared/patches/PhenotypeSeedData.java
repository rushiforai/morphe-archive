package app.morphe.extension.shared.patches;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import app.morphe.extension.shared.Logger;

/**
 * Embedded official Phenotype seed data for Google Photos.
 * Automatically seeds the complete official phenotype flags (2,500+ flags)
 * on first launch or after data wipe so non-root Morphe has 100% feature parity.
 */
public final class PhenotypeSeedData {

    private PhenotypeSeedData() {}

    public static int restoreOfficialFlags(Context context, SharedPreferences prefs) {
        if (context == null || prefs == null) return 0;
        int count = 0;
        try (java.io.InputStream is = context.getAssets().open("phenotype/com.google.android.apps.photos.phenotype.xml")) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            SharedPreferences.Editor edit = prefs.edit();
            NodeList children = doc.getDocumentElement().getChildNodes();
            for (int i = 0; i < children.getLength(); i++) {
                Node node = children.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) continue;
                Element el = (Element) node;
                String tagName = el.getTagName();
                String name = el.getAttribute("name");
                if (name == null || name.isEmpty()) continue;

                switch (tagName) {
                    case "boolean": {
                        String val = el.getAttribute("value");
                        edit.putBoolean(name, Boolean.parseBoolean(val));
                        count++;
                        break;
                    }
                    case "long": {
                        String val = el.getAttribute("value");
                        try {
                            edit.putLong(name, Long.parseLong(val));
                            count++;
                        } catch (NumberFormatException ignored) {}
                        break;
                    }
                    case "int": {
                        String val = el.getAttribute("value");
                        try {
                            edit.putInt(name, Integer.parseInt(val));
                            count++;
                        } catch (NumberFormatException ignored) {}
                        break;
                    }
                    case "float": {
                        String val = el.getAttribute("value");
                        try {
                            edit.putFloat(name, Float.parseFloat(val));
                            count++;
                        } catch (NumberFormatException ignored) {}
                        break;
                    }
                    case "string": {
                        String text = el.getTextContent();
                        edit.putString(name, text != null ? text : "");
                        count++;
                        break;
                    }
                }
            }
            edit.commit();
            final int finalCount = count;
            Logger.printInfo(() -> "PhenotypeSeedData: Restored " + finalCount + " official flags from asset baseline");
        } catch (Throwable t) {
            Logger.printException(() -> "PhenotypeSeedData: Failed to restore official flags from assets", t);
        }
        return count;
    }

    public static void restoreOfficialFlags(Context context, SharedPreferences prefs, java.util.Set<String> targetFlagNames) {
        if (context == null || prefs == null || targetFlagNames == null || targetFlagNames.isEmpty()) return;
        try (java.io.InputStream is = context.getAssets().open("phenotype/com.google.android.apps.photos.phenotype.xml")) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            SharedPreferences.Editor edit = prefs.edit();
            java.util.Set<String> remaining = new java.util.HashSet<>(targetFlagNames);
            NodeList children = doc.getDocumentElement().getChildNodes();
            for (int i = 0; i < children.getLength(); i++) {
                Node node = children.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) continue;
                Element el = (Element) node;
                String name = el.getAttribute("name");
                if (!remaining.contains(name)) continue;

                String tagName = el.getTagName();
                switch (tagName) {
                    case "boolean": {
                        edit.putBoolean(name, Boolean.parseBoolean(el.getAttribute("value")));
                        break;
                    }
                    case "long": {
                        try {
                            edit.putLong(name, Long.parseLong(el.getAttribute("value")));
                        } catch (NumberFormatException ignored) {}
                        break;
                    }
                    case "int": {
                        try {
                            edit.putInt(name, Integer.parseInt(el.getAttribute("value")));
                        } catch (NumberFormatException ignored) {}
                        break;
                    }
                    case "float": {
                        try {
                            edit.putFloat(name, Float.parseFloat(el.getAttribute("value")));
                        } catch (NumberFormatException ignored) {}
                        break;
                    }
                    case "string": {
                        String text = el.getTextContent();
                        edit.putString(name, text != null ? text : "");
                        break;
                    }
                }
                remaining.remove(name);
                if (remaining.isEmpty()) break;
            }
            // For any flags that were purely custom (never existed in the official baseline), remove them
            for (String notInOfficial : remaining) {
                edit.remove(notInOfficial);
            }
            edit.commit();
            Logger.printInfo(() -> "PhenotypeSeedData: Reverted " + targetFlagNames.size() + " custom overrides to official baseline values");
        } catch (Throwable t) {
            Logger.printException(() -> "PhenotypeSeedData: Failed to revert custom flags to official baseline", t);
        }
    }

    public static long getAssetCrc(Context context) {
        if (context == null) return 0L;
        try (java.io.InputStream is = context.getAssets().open("phenotype/com.google.android.apps.photos.phenotype.xml")) {
            java.util.zip.CRC32 crc = new java.util.zip.CRC32();
            byte[] buf = new byte[8192];
            int r;
            while ((r = is.read(buf)) != -1) {
                crc.update(buf, 0, r);
            }
            return crc.getValue();
        } catch (Throwable t) {
            return 0L;
        }
    }

    public static void ensureSeeded(Context context) {
        if (context == null) return;
        SharedPreferences seedPrefs = context.getSharedPreferences("morphe_seed_meta", Context.MODE_PRIVATE);
        long seededCrc = seedPrefs.getLong("seeded_asset_crc", 0L);
        long currentCrc = getAssetCrc(context);

        SharedPreferences phenoPrefs = context.getSharedPreferences(
            "com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE);
        boolean wasPresetsLoaded = phenoPrefs.getBoolean("_presets_loaded", false);
        boolean needSeed = (currentCrc != 0L && currentCrc != seededCrc) || !wasPresetsLoaded;
        if (needSeed) {
            // Backup user's custom manual flag overrides (and curated overrides on upgrade) so they are preserved
            java.util.Set<String> customKeys = phenoPrefs.getStringSet(
                PhenotypeFlagManager.CUSTOM_FLAGS_KEY, java.util.Collections.emptySet());
            java.util.Map<String, Object> customValues = new java.util.HashMap<>();
            java.util.Map<String, ?> allPrefs = phenoPrefs.getAll();
            if (customKeys != null && !customKeys.isEmpty()) {
                for (String k : customKeys) {
                    if (allPrefs.containsKey(k)) {
                        customValues.put(k, allPrefs.get(k));
                    }
                }
            }
            if (wasPresetsLoaded) {
                for (String curatedKey : app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.FLAG_MAP.keySet()) {
                    if (allPrefs.containsKey(curatedKey)) {
                        customValues.put(curatedKey, allPrefs.get(curatedKey));
                    }
                }
            }

            int restored = restoreOfficialFlags(context, phenoPrefs);
            boolean appliedCurated = PhenotypeFlagManager.isPatchIncluded()
                    && PhenotypeFlagManager.shouldApplyCuratedPresets();
            if (appliedCurated) {
                app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.applyCuratedDefaults(phenoPrefs);
            }

            // Re-apply preserved custom overrides
            if (!customValues.isEmpty()) {
                SharedPreferences.Editor edit = phenoPrefs.edit();
                for (java.util.Map.Entry<String, Object> entry : customValues.entrySet()) {
                    Object val = entry.getValue();
                    if (val instanceof Boolean) edit.putBoolean(entry.getKey(), (Boolean) val);
                    else if (val instanceof Long) edit.putLong(entry.getKey(), (Long) val);
                    else if (val instanceof Integer) edit.putInt(entry.getKey(), (Integer) val);
                    else if (val instanceof Float) edit.putFloat(entry.getKey(), (Float) val);
                    else if (val instanceof String) edit.putString(entry.getKey(), (String) val);
                }
                edit.commit();
            }

            seedPrefs.edit()
                .putLong("seeded_asset_crc", currentCrc)
                .putLong("seeded_preset_version", System.currentTimeMillis())
                .putInt("seeded_curated_version", appliedCurated
                        ? app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.CURATED_VERSION
                        : 0)
                .commit();

            Logger.printInfo(() -> "Seeded " + restored + " official baseline flags from updated asset (CRC " +
                Long.toHexString(currentCrc) + ")" + (appliedCurated
                        ? (" + " + app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.CURATED_FLAGS.size() + " curated flags")
                        : ""));
        } else if (PhenotypeFlagManager.isPatchIncluded()
                && PhenotypeFlagManager.shouldApplyCuratedPresets()
                && phenoPrefs.getBoolean("_presets_loaded", false)) {
            int seededCuratedVersion = seedPrefs.getInt("seeded_curated_version", 1);
            int currentCuratedVersion = app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.CURATED_VERSION;
            if (seededCuratedVersion < currentCuratedVersion) {
                int added = app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.applyCuratedDefaultsSince(
                    phenoPrefs, seededCuratedVersion);
                seedPrefs.edit()
                    .putInt("seeded_curated_version", currentCuratedVersion)
                    .commit();
                final int finalAdded = added;
                Logger.printInfo(() -> "Seeded " + finalAdded + " newly added curated flags (v" +
                    seededCuratedVersion + " -> v" + currentCuratedVersion + ")");
            }
        }
        syncActiveAccount(context);
    }

    public static void syncActiveAccount(Context context) {
        try {
            SharedPreferences accountsPrefs = context.getSharedPreferences("accounts", Context.MODE_PRIVATE);
            int activeAccountId = -1;
            if (accountsPrefs.contains("key.active-account-key")) {
                try {
                    activeAccountId = accountsPrefs.getInt("key.active-account-key", -1);
                } catch (ClassCastException e) {
                    try {
                        String str = accountsPrefs.getString("key.active-account-key", "-1");
                        activeAccountId = Integer.parseInt(str);
                    } catch (Exception ignored) {}
                }
            }

            SharedPreferences phAccountPrefs = context.getSharedPreferences("phenotype_account_file", Context.MODE_PRIVATE);
            if (activeAccountId != -1) {
                phAccountPrefs.edit().putInt("account_id", activeAccountId).commit();
                final int syncedId = activeAccountId;
                Logger.printDebug(() -> "Synced active account ID: " + syncedId + " to phenotype_account_file");

                try {
                    SharedPreferences phenoPrefs = context.getSharedPreferences("com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE);
                    String token = phenoPrefs.getString("__phenotype_snapshot_token", null);
                    if (token != null) {
                        String[] parts = token.split(" ");
                        boolean changed = false;
                        if (parts.length >= 8 && !parts[7].equals(String.valueOf(activeAccountId))) {
                            parts[7] = String.valueOf(activeAccountId);
                            changed = true;
                        }
                        String accountEmail = accountsPrefs.getString(activeAccountId + ".account_name", null);
                        if (accountEmail != null && !accountEmail.isEmpty() && parts.length > 0 && !parts[0].equals(accountEmail)) {
                            parts[0] = accountEmail;
                            changed = true;
                        }
                        if (changed) {
                            StringBuilder sb = new StringBuilder();
                            for (int i = 0; i < parts.length; i++) {
                                if (i > 0) sb.append(' ');
                                sb.append(parts[i]);
                            }
                            phenoPrefs.edit().putString("__phenotype_snapshot_token", sb.toString()).commit();
                            Logger.printDebug(() -> "Updated __phenotype_snapshot_token to match active account: " + syncedId + " (" + accountEmail + ")");
                        }
                    }
                } catch (Exception ignored) {}
            } else if (!phAccountPrefs.contains("account_id")) {
                phAccountPrefs.edit().putInt("account_id", 0).commit();
            }

            File dataDir = new File(context.getApplicationInfo().dataDir);
            File prefsDir = new File(dataDir, "shared_prefs");
            File accountXml = new File(prefsDir, "phenotype_account_file.xml");
            int targetId = (activeAccountId != -1) ? activeAccountId : phAccountPrefs.getInt("account_id", 0);
            if (!accountXml.exists() || accountXml.length() < 10) {
                try (FileOutputStream fos = new FileOutputStream(accountXml)) {
                    fos.write(("<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n    <int name=\"account_id\" value=\"" + targetId + "\" />\n</map>\n").getBytes(StandardCharsets.UTF_8));
                    fos.flush();
                }
                accountXml.setReadable(true, false);
                accountXml.setWritable(true, false);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to sync active account", t);
        }
    }
}
