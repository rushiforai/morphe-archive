import android.content.Context;
import android.content.SharedPreferences;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeSeedData;
import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry;
import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.CuratedFlag;
import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry.FlagType;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

public final class FlagsAndSeederTest {
    private static int checks = 0;

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) throw new AssertionError(msg);
    }

    public static void main(String[] args) throws Exception {
        // 1. Validate curated flag registry consistency
        check(PhotoFlagsRegistry.CURATED_FLAGS.size() == PhotoFlagsRegistry.FLAG_MAP.size(),
                "Duplicate keys in PhotoFlagsRegistry: list=" + PhotoFlagsRegistry.CURATED_FLAGS.size()
                        + " map=" + PhotoFlagsRegistry.FLAG_MAP.size());
        check(PhotoFlagsRegistry.CURATED_FLAGS.size() >= 20, "Unexpectedly few curated flags");

        Set<String> seenKeys = new HashSet<>();
        for (CuratedFlag f : PhotoFlagsRegistry.CURATED_FLAGS) {
            check(f.key != null && !f.key.isBlank(), "Empty flag key");
            check(seenKeys.add(f.key), "Duplicate curated flag key: " + f.key);
            check(f.title != null && !f.title.isBlank(), "Empty title for " + f.key);
            check(f.category != null && !f.category.isBlank(), "Empty category for " + f.key);
            check(f.sinceVersion >= 1 && f.sinceVersion <= PhotoFlagsRegistry.CURATED_VERSION,
                    "Invalid sinceVersion " + f.sinceVersion + " on " + f.key);
            if (f.type == FlagType.BOOLEAN) check(f.defaultValue instanceof Boolean, "Expected Boolean for " + f.key);
            else if (f.type == FlagType.LONG) check(f.defaultValue instanceof Long, "Expected Long for " + f.key);
            else if (f.type == FlagType.STRING) check(f.defaultValue instanceof String, "Expected String for " + f.key);
            else if (f.type == FlagType.FLOAT) check(f.defaultValue instanceof Float, "Expected Float for " + f.key);
        }

        // 2. Validate PhenotypeSeedData against real asset XML + override preservation
        Path tmp = Files.createTempDirectory("morphe-flags-test");
        try {
            File assetsDir = Paths.get("extensions/shared/library/src/main/assets").toFile();
            Context ctx = new Context(tmp.toFile(), assetsDir);
            SharedPreferences pheno = ctx.getSharedPreferences("com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE);

            // Simulate pre-existing user overrides before initial seed / asset CRC update:
            // 1) Non-curated custom flag tracked in CUSTOM_FLAGS_KEY (realistic PhenotypeFlagManager behavior)
            // 2) Curated flag ("45724258" Ask Photos) toggled by user on an already-seeded installation (_presets_loaded=true)
            Set<String> customKeys = new HashSet<>();
            customKeys.add("99999901");
            pheno.edit()
                    .putStringSet(PhenotypeFlagManager.CUSTOM_FLAGS_KEY, customKeys)
                    .putLong("99999901", 42L)
                    .putBoolean("_presets_loaded", true)
                    .putBoolean("45724258", false)
                    .commit();

            long crc = PhenotypeSeedData.getAssetCrc(ctx);
            check(crc != 0L, "Real phenotype.xml asset missing or empty");

            PhenotypeSeedData.ensureSeeded(ctx);
            check(pheno.getBoolean("_presets_loaded", false), "_presets_loaded must be true after ensureSeeded");
            check(pheno.getAll().size() > 2000,
                    "Expected >2000 seeded official phenotype flags, got " + pheno.getAll().size());
            check(pheno.getLong("99999901", 0L) == 42L,
                    "Custom flag override in CUSTOM_FLAGS_KEY must be preserved across seed/asset upgrade");
            check(!pheno.getBoolean("45724258", true),
                    "Curated flag user toggle must be preserved across asset CRC upgrade when _presets_loaded=true");
            check(pheno.getBoolean("45763041", false),
                    "Curated v2 flag (Memories Explore) must be seeded on upgrade");

            // 3. Verify incremental curated version bump adds only sinceVersion > 1 flags without overwriting v1 user edits
            pheno.edit().putBoolean("45763041", false).putBoolean("3013", false).commit();
            int added = PhotoFlagsRegistry.applyCuratedDefaultsSince(pheno, 1);
            check(added >= 2, "Expected >=2 v2 curated flags, got " + added);
            check(pheno.getBoolean("45763041", false), "v2 curated flag must be seeded on version bump");
            check(!pheno.getBoolean("3013", true), "v1 flag should not be overwritten by applyCuratedDefaultsSince(1)");

            // 4. Verify restoreOfficialFlags(ctx, prefs, targetSet) reverts XML baseline flags and removes purely custom flags
            pheno.edit().putBoolean("45365795", false).putLong("99999901", 77L).commit();
            Set<String> revertTargets = new HashSet<>();
            revertTargets.add("45365795");
            revertTargets.add("99999901");
            PhenotypeSeedData.restoreOfficialFlags(ctx, pheno, revertTargets);
            check(pheno.getBoolean("45365795", false),
                    "restoreOfficialFlags(targetSet) must restore official XML flag 45365795 back to true");
            check(!pheno.contains("99999901"),
                    "restoreOfficialFlags(targetSet) must remove purely custom key absent from official XML");

            // 5. Verify syncActiveAccount handles String-typed key.active-account-key (ClassCastException fallback) and writes XML
            File accountXml = new File(new File(tmp.toFile(), "shared_prefs"), "phenotype_account_file.xml");
            Files.deleteIfExists(accountXml.toPath());
            SharedPreferences accountsPrefs = ctx.getSharedPreferences("accounts", Context.MODE_PRIVATE);
            accountsPrefs.edit().putString("key.active-account-key", "7").putString("7.account_name", "user@example.com").commit();
            pheno.edit().putString("__phenotype_snapshot_token", "old@example.com x x x x x x 0").commit();
            PhenotypeSeedData.syncActiveAccount(ctx);
            SharedPreferences phAccountPrefs = ctx.getSharedPreferences("phenotype_account_file", Context.MODE_PRIVATE);
            check(phAccountPrefs.getInt("account_id", -1) == 7,
                    "syncActiveAccount must parse String active-account-key via ClassCastException fallback");
            String updatedToken = pheno.getString("__phenotype_snapshot_token", "");
            check(updatedToken.startsWith("user@example.com ") && updatedToken.endsWith(" 7"),
                    "syncActiveAccount must update __phenotype_snapshot_token email and accountId: " + updatedToken);
            check(accountXml.exists() && Files.readString(accountXml.toPath()).contains("value=\"7\""),
                    "syncActiveAccount must write phenotype_account_file.xml");

            // 6. Verify when PhenotypeFlagManager patch is excluded, ensureSeeded restores official XML baseline
            // without applying curated presets (_presets_loaded stays false).
            Path tmpUnbundled = Files.createTempDirectory("morphe-flags-unbundled");
            try {
                PhenotypeFlagManager.sPatchIncluded = false;
                Context ctx2 = new Context(tmpUnbundled.toFile(), assetsDir);
                PhenotypeSeedData.ensureSeeded(ctx2);
                SharedPreferences pheno2 = ctx2.getSharedPreferences("com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE);
                check(!pheno2.getBoolean("_presets_loaded", false),
                        "ensureSeeded must not apply curated presets when PhenotypeFlagManager is excluded");
                check(pheno2.getAll().size() > 2000,
                        "ensureSeeded must still restore >2000 official XML baseline flags when PhenotypeFlagManager is excluded");
            } finally {
                PhenotypeFlagManager.sPatchIncluded = true;
                Files.walk(tmpUnbundled).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                });
            }

            // 7. Verify when PhenotypeFlagManager IS included but apply-curated-presets is false,
            // official baseline seeds without applying curated presets (_presets_loaded stays false).
            Path tmpStockFlags = Files.createTempDirectory("morphe-flags-stock");
            try {
                PhenotypeFlagManager.sPatchIncluded = true;
                PhenotypeFlagManager.sApplyCuratedPresets = false;
                Context ctx3 = new Context(tmpStockFlags.toFile(), assetsDir);
                PhenotypeSeedData.ensureSeeded(ctx3);
                SharedPreferences pheno3 = ctx3.getSharedPreferences("com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE);
                check(!pheno3.getBoolean("_presets_loaded", false),
                        "ensureSeeded must not apply curated presets when shouldApplyCuratedPresets() is false");
                check(pheno3.getAll().size() > 2000,
                        "ensureSeeded must restore >2000 official XML baseline flags when shouldApplyCuratedPresets() is false");
            } finally {
                PhenotypeFlagManager.sApplyCuratedPresets = true;
                Files.walk(tmpStockFlags).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                });
            }
        } finally {
            Files.walk(tmp).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
        System.out.println("Passed " + checks + " flags & seeder checks.");
    }
}
