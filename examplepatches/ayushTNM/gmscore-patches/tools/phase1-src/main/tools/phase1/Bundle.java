package tools.phase1;

import app.morphe.patcher.patch.ApkFileType;
import app.morphe.patcher.patch.AppTarget;
import app.morphe.patcher.patch.Compatibility;
import app.morphe.patcher.patch.FormFactor;
import app.morphe.patcher.patch.Option;
import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchKt;
import app.morphe.patcher.patch.SupportedAbi;
import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Verify all declarations and their shared graph before selecting any profile. */
final class Bundle {
    private Bundle() {}

    enum Profile { BASE, FULL, HUAWEI, LOGIN, PLAIN, ALONE }

    /** Unnamed dependencies execute first, followed by each selected root, in order. */
    record Selection(List<Patch> roots, List<Patch> dependencies) {}

    /** Names that must not appear in a bundle: the tools, their test runner, modes and fixtures. */
    private static final List<String> FORBIDDEN_STRINGS =
            List.of("tools/phase1", "tools.phase1", "Ltools/", "TestMain", "FixtureWorker", "resources-check", "test.invalid");

    static Selection select(Path mpp, Profile profile) throws Mg1, IOException {
        File file = mpp.toFile();
        checkContents(file);

        Map<File, Set<Patch>> loaded = PatchKt.loadPatchesFromJar(Set.of(file)).getByPatchesFile();
        Mg1.require(loaded.keySet().equals(Set.of(file)), "bundle", "metadata");
        return selectDeclarations(loaded.get(file), profile);
    }

    /** Also used to verify the declarations discovered by the isolated JVM fixture host. */
    static Selection selectDeclarations(Set<Patch> patches, Profile profile) throws Mg1 {
        if (patches.size() != 4) throw new Mg1("bundle", "selection", 4, patches.size());
        Patch entry = named(patches, Pins.PATCH_NAME, Pins.PATCH_DESCRIPTION, true);
        Patch accounts = named(patches, Pins.ACCOUNTS_NAME, Pins.ACCOUNTS_DESCRIPTION, true);
        Patch huawei = named(patches, Pins.HUAWEI_NAME, Pins.HUAWEI_DESCRIPTION, false);
        Patch theme = named(patches, Pins.THEME_NAME, Pins.THEME_DESCRIPTION, true);
        checkOption(theme);
        Mg1.require(entry.getAvailability() != null, "bundle", "metadata");

        // A linear chain of unnamed dependencies without declarations of their own.
        List<Patch> chain = new ArrayList<>();
        Patch current = entry;
        while (!current.getDependencies().isEmpty()) {
            Mg1.require(current.getDependencies().size() == 1, "bundle", "metadata");
            current = current.getDependencies().iterator().next();
            Mg1.require(current.getName() == null && current.getDescription() == null, "bundle", "metadata");
            Mg1.require(current.getCompatibility() == null && current.getOptions().isEmpty(), "bundle", "metadata");
            Mg1.require(!chain.contains(current) && current != entry, "bundle", "metadata");
            chain.add(current);
        }
        Mg1.require(chain.size() == Pins.DEPENDENCY_DEPTH, "bundle", "metadata");
        Collections.reverse(chain);
        // The other patches need only the check of the input, and edit after everything else.
        for (Patch extra : List.of(accounts, huawei, theme)) {
            Mg1.require(extra.getAvailability() != null && extra.getDependencies().equals(Set.of(chain.get(0)))
                    && extra.getFinalizeBlock$morphe_patcher() != null, "bundle", "metadata");
        }
        List<Patch> roots = switch (profile) {
            case BASE -> List.of(entry, theme);
            case FULL, LOGIN -> List.of(entry, theme, accounts);
            case HUAWEI -> List.of(entry, theme, accounts, huawei);
            case PLAIN -> List.of(entry, accounts);
            // The accounts patch has to leave the app alone here.
            case ALONE -> List.of(theme, huawei, accounts);
        };
        if (profile == Profile.LOGIN) theme.getOptions().set(Pins.OPTION_KEY, true);
        return new Selection(roots, profile == Profile.ALONE ? List.of(chain.get(0)) : List.copyOf(chain));
    }

    /** The only option of the bundle: one that is off by default. */
    private static void checkOption(Patch theme) throws Mg1 {
        Mg1.require(theme.getOptions().keySet().equals(Set.of(Pins.OPTION_KEY)), "bundle", "metadata");
        Option<?> option = theme.getOptions().get(Pins.OPTION_KEY);
        Mg1.require(Boolean.FALSE.equals(option.getDefault()) && Boolean.FALSE.equals(option.getValue()), "bundle", "metadata");
        Mg1.require(Pins.OPTION_TITLE.equals(option.getTitle()) && Pins.OPTION_DESCRIPTION.equals(option.getDescription()), "bundle", "metadata");
    }

    private static Patch named(Set<Patch> patches, String name, String description, boolean byDefault) throws Mg1 {
        Patch patch = patches.stream().filter(p -> name.equals(p.getName())).findFirst()
                .orElseThrow(() -> new Mg1("bundle", "selection", 1, 0));
        Mg1.require(description.equals(patch.getDescription()), "bundle", "metadata");
        Mg1.require(patch.getDefault() == byDefault && (patch.getOptions().isEmpty() || name.equals(Pins.THEME_NAME)), "bundle", "metadata");
        Mg1.require(patch.getCategory() == null, "bundle", "metadata");
        Mg1.require(patch.getCompatibility() != null && patch.getCompatibility().size() == 1, "bundle", "metadata");
        Mg1.require(compatibilityMatches(patch.getCompatibility().get(0)), "bundle", "metadata");
        return patch;
    }

    /** The pinned package, name, file type, signer and one target for every ABI. */
    private static boolean compatibilityMatches(Compatibility compatibility) {
        if (compatibility.getTargets().size() != Pins.RELEASES.size()) return false;
        for (int i = 0; i < Pins.RELEASES.size(); i++) {
            if (!targetMatches(compatibility.getTargets().get(i), Pins.RELEASES.get(i))) return false;
        }
        return Pins.PACKAGE_NAME.equals(compatibility.getPackageName())
                && Pins.APP_NAME.equals(compatibility.getName())
                && compatibility.getDescription() == null
                && compatibility.getApkFileType() == ApkFileType.APK_REQUIRED
                && compatibility.getAppIconColor() == null
                && Set.of(Pins.SIGNER_SHA256).equals(compatibility.getSignatures())
                && compatibility.getFormFactor() == FormFactor.MOBILE;
    }

    private static boolean targetMatches(AppTarget target, Pins.Release release) {
        Map<SupportedAbi, Integer> codes = new HashMap<>();
        for (SupportedAbi abi : SupportedAbi.values()) codes.put(abi, release.versionCode());
        return release.versionName().equals(target.getVersion())
                && codes.equals(target.getVersionCodes())
                && !target.isExperimental()
                && target.getMinSdk() == null
                && Objects.equals(release.note(), target.getDescription());
    }

    /** The selection matches what the external verification of the file established. */
    static void matchClaims(Selection selection, Preflight.Claims claims) throws Mg1 {
        for (Patch root : selection.roots()) matchClaims(root.getCompatibility().get(0), claims);
    }

    private static void matchClaims(Compatibility compatibility, Preflight.Claims claims) throws Mg1 {
        Mg1.require(
                claims.packageName().equals(compatibility.getPackageName())
                        && compatibility.getTargets().stream().anyMatch(target -> claims.versionName().equals(target.getVersion())
                                && target.getVersionCodes().values().stream().allMatch(code -> code == claims.versionCode()))
                        && Set.of(claims.signerSha256()).equals(compatibility.getSignatures()),
                "bundle",
                "selection");
    }

    /**
     * Checks the manifest and that every class, in the jar and in its DEX file, belongs to the bundle package,
     * and that no tool or test name appears anywhere in the bundle. The patches file is unsigned.
     */
    static void checkContents(File file) throws Mg1, IOException {
        try (ZipFile zip = new ZipFile(file)) {
            Mg1.require(zip.getComment() == null || zip.getComment().isEmpty(), "bundle", "metadata");
            Set<String> names = new HashSet<>();
            boolean manifest = false;
            boolean dex = false;
            boolean indexed = false;
            String holder = Pins.BUNDLE_PACKAGE + "entry/EntryKt";
            Set<String> getters = new HashSet<>();
            for (ZipEntry entry : Collections.list(zip.entries())) {
                String name = entry.getName();
                Mg1.require(names.add(name), "bundle", "metadata");
                byte[] bytes = zip.getInputStream(entry).readAllBytes();
                String text = new String(bytes, StandardCharsets.ISO_8859_1);
                for (String forbidden : FORBIDDEN_STRINGS) Mg1.require(!text.contains(forbidden), "bundle", "metadata");

                if (name.equals("META-INF/MANIFEST.MF")) {
                    checkManifest(bytes);
                    manifest = true;
                } else if (name.equals("META-INF/morphe/patch-classes")) {
                    indexed = text.lines().filter(holder.replace('/', '.')::equals).count() == 1;
                } else if (name.equals("classes.dex")) {
                    DexBackedDexFile dexFile = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(bytes));
                    for (DexBackedClassDef classDef : dexFile.getClasses()) {
                        Mg1.require(classDef.getType().startsWith("L" + Pins.BUNDLE_PACKAGE), "bundle", "metadata");
                        if (!classDef.getType().equals("L" + holder + ";")) continue;
                        Mg1.require(AccessFlags.PUBLIC.isSet(classDef.getAccessFlags()), "bundle", "metadata");
                        for (var method : classDef.getMethods()) {
                            int flags = method.getAccessFlags();
                            if (AccessFlags.PUBLIC.isSet(flags) && AccessFlags.STATIC.isSet(flags)
                                    && method.getParameterTypes().isEmpty()
                                    && method.getReturnType().equals("Lapp/morphe/patcher/patch/Patch;")) {
                                getters.add(method.getName());
                            }
                        }
                    }
                    dex = true;
                } else if (!Pins.BUNDLE_RESOURCES.contains(name)) {
                    boolean packageDirectory = name.endsWith("/") && Pins.BUNDLE_PACKAGE.startsWith(name);
                    boolean packageEntry = name.startsWith(Pins.BUNDLE_PACKAGE) && (name.endsWith("/") || name.endsWith(".class"));
                    Mg1.require(packageDirectory || packageEntry, "bundle", "metadata");
                }
            }
            // The JVM loader alone would not notice a missing Android entry point.
            Mg1.require(manifest && dex && indexed && names.contains(holder + ".class"), "bundle", "metadata");
            Mg1.require(getters.equals(Set.of("getCompanion", "getMicrogCompanion", "getAccounts", "getHuaweiSignIn",
                    "getSignInTheme")), "bundle", "metadata");
        }
    }

    /**
     * Exactly the Foundation main attributes: continuation lines unfolded, keys compared without case and in
     * any order, no duplicate, extra attribute or further section, and a positive epoch millisecond Timestamp.
     */
    static void checkManifest(byte[] bytes) throws Mg1 {
        String text = new String(bytes, StandardCharsets.UTF_8).replace("\r\n", "\n").replace('\r', '\n');
        List<String> lines = new ArrayList<>();
        for (String line : text.split("\n", -1)) {
            if (line.startsWith(" ") && !lines.isEmpty()) {
                lines.set(lines.size() - 1, lines.get(lines.size() - 1) + line.substring(1));
            } else {
                lines.add(line);
            }
        }
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) lines.remove(lines.size() - 1);
        Map<String, String> attributes = new HashMap<>();
        for (String line : lines) {
            int colon = line.indexOf(": ");
            Mg1.require(colon > 0, "bundle", "metadata");
            String key = line.substring(0, colon).toLowerCase(java.util.Locale.ROOT);
            Mg1.require(attributes.put(key, line.substring(colon + 2)) == null, "bundle", "metadata");
        }
        String timestamp = attributes.remove(Pins.TIMESTAMP);
        Mg1.require(timestamp != null && timestamp.matches("[1-9][0-9]{0,18}"), "bundle", "metadata");
        try {
            Mg1.require(Long.parseLong(timestamp) > 0, "bundle", "metadata");
        } catch (NumberFormatException e) {
            throw new Mg1("bundle", "metadata", 1, 0);
        }
        Mg1.require(attributes.equals(Pins.BUNDLE_MANIFEST), "bundle", "metadata");
    }
}
