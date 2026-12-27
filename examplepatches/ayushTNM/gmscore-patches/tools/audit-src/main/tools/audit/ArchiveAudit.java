package tools.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * G1 archive stage: exact payload comparison of every entry by its inflated bytes. Only these may differ:
 * the five resource entries and the two carried-over dexopt profile entries change; the embedded ART profile
 * is added; the original v1 files are removed; DEX entries may change or be added by the Patcher (judged by
 * the DEX stage); Manager output may add only its verified v1 files; {@code manager:<abi>} removes exactly
 * the complete trees of the other ABIs. Every other entry, including all other META-INF and assets entries,
 * must be byte-identical. Compression, order and padding are not compared; resources.arsc must be STORED and
 * the alignment of stored entries is reported.
 */
final class ArchiveAudit {
    static final Set<String> V1_INPUT = Set.of("META-INF/CERT.RSA", "META-INF/CERT.SF", "META-INF/MANIFEST.MF");
    static final String PROFILE = "assets/dexopt/baseline.prof";
    static final String PROFILE_METADATA = "assets/dexopt/baseline.profm";
    static final String ART_PROFILE = "assets/art-profile/baseline.prof";
    /**
     * The changed payload: exactly seven resource entries (ruling resources-4 adds res/5M.xml, the login layout is res/_B.xml; res/D5.xml, res/jO.xml
     * and every other res/** entry stay byte-identical) plus the two changed dexopt profiles.
     */
    static final Set<String> CHANGED = Set.of("AndroidManifest.xml", "resources.arsc", "res/fx.xml", "res/-3.xml",
            "res/H_.xml", "res/5M.xml", PROFILE, PROFILE_METADATA);
    /** The same without the companion. */
    static final Set<String> ALONE = Set.of("AndroidManifest.xml", "resources.arsc", PROFILE, PROFILE_METADATA);
    /** The sign-in layout, which only the sign-in theme changes. The reviewed list tells whether it should. */
    static final String THEMED = "res/_B.xml";
    static final List<String> LIBRARIES = List.of("libc++_shared.so", "libconscrypt_gmscore_jni.so",
            "libcronet.102.0.5005.125.so", "libimage_processing_util_jni.so", "libmapbox-gl.so", "libopencv_java4.so");
    static final int INPUT_DEX = 6;
    static final Pattern DEX = Pattern.compile("classes([2-9]|[1-9][0-9]+)?\\.dex");

    /** The DEX layout the DEX stage judges: output DEX names in order, which originals changed, which were added. */
    record DexLayout(List<String> output, Set<String> changed, List<String> added) {
    }

    private ArchiveAudit() {
    }

    static String dexName(int n) {
        return n == 1 ? "classes.dex" : "classes" + n + ".dex";
    }

    static DexLayout check(ZipArchive in, ZipArchive out, Mode mode, PatchProfile profile, String pin, Consumer<String> report) {
        String c = "archive";
        // The input is the standard file's layout.
        for (String v1 : V1_INPUT) AuditFailure.require(in.entries.containsKey(v1), c + "/input", "input lacks " + v1);
        for (int i = 1; i <= INPUT_DEX; i++) AuditFailure.require(in.entries.containsKey(dexName(i)), c + "/input", "input lacks " + dexName(i));
        AuditFailure.require(!in.entries.containsKey(dexName(INPUT_DEX + 1)), c + "/input", "input has a seventh DEX");
        Set<String> libraries = new TreeSet<>();
        for (String name : in.order) if (name.startsWith("lib/")) libraries.add(name);
        Set<String> expectedLibraries = new TreeSet<>();
        for (String abi : Mode.ABIS) for (String lib : LIBRARIES) expectedLibraries.add("lib/" + abi + "/" + lib);
        AuditFailure.require(libraries.equals(expectedLibraries), c + "/input", "input native libraries " + libraries.size());
        for (String name : List.of(PROFILE, PROFILE_METADATA)) AuditFailure.require(in.entries.containsKey(name), c + "/input", "input lacks " + name);
        AuditFailure.require(!in.entries.containsKey(ART_PROFILE), c + "/input", "input has " + ART_PROFILE);

        Set<String> v1 = mode.manager() ? Signers.requireManager(out, pin, report) : Set.of();
        if (!mode.manager()) Signers.requireUnsigned(out, report);

        // The output's verified v1 files are the Manager's own, even where a name (MANIFEST.MF) repeats an input
        // v1 file: the input's v1 files count as removed, the output's as added.
        Set<String> kept = new TreeSet<>(out.entries.keySet());
        kept.removeAll(v1);
        Set<String> removed = new TreeSet<>(in.entries.keySet());
        removed.removeAll(kept);
        Set<String> expectedRemoved = new TreeSet<>(V1_INPUT);
        if (mode.abi() != null) {
            for (String abi : Mode.ABIS) {
                if (!abi.equals(mode.abi())) for (String lib : LIBRARIES) expectedRemoved.add("lib/" + abi + "/" + lib);
            }
        }
        AuditFailure.require(removed.equals(expectedRemoved), c + "/removed", "removed " + removed + ", expected " + expectedRemoved);

        Set<String> added = new TreeSet<>(out.entries.keySet());
        added.removeAll(in.entries.keySet());
        added.addAll(v1);
        List<String> addedDex = new ArrayList<>();
        Set<String> unexplained = new TreeSet<>();
        for (String name : added) {
            Matcher m = DEX.matcher(name);
            if (m.matches()) {
                addedDex.add(name);
            } else if (!name.equals(ART_PROFILE) && !v1.contains(name)) {
                unexplained.add(name);
            }
        }
        AuditFailure.require(unexplained.isEmpty(), c + "/added", "added " + unexplained);
        AuditFailure.require(added.contains(ART_PROFILE), c + "/added", ART_PROFILE + " not added");
        // Patcher-generated DEX continue the numbering without a gap.
        addedDex.sort((a, b) -> Integer.compare(dexNumber(a), dexNumber(b)));
        for (int i = 0; i < addedDex.size(); i++) {
            AuditFailure.require(addedDex.get(i).equals(dexName(INPUT_DEX + 1 + i)), c + "/added", "added DEX " + addedDex);
        }

        Set<String> changed = new TreeSet<>();
        Set<String> changedDex = new TreeSet<>();
        int same = 0;
        for (String name : in.order) {
            ZipArchive.Entry o = out.entries.get(name);
            if (o == null || V1_INPUT.contains(name)) continue;
            if (in.entries.get(name).sha256().equals(o.sha256()) && in.entries.get(name).size() == o.size()) {
                same++;
            } else if (DEX.matcher(name).matches()) {
                changedDex.add(name);
            } else {
                changed.add(name);
            }
        }
        changed.remove(THEMED);
        Set<String> expected = profile == PatchProfile.ALONE ? ALONE : CHANGED;
        AuditFailure.require(changed.equals(expected), c + "/changed", "changed " + changed + ", expected exactly " + new TreeSet<>(expected));

        ZipArchive.Entry table = out.entries.get(ResourceAudit.TABLE);
        AuditFailure.require(table.method() == ZipArchive.STORED, c + "/stored", "resources.arsc is compressed");
        // Android 11 and later refuse to install an app that targets them otherwise.
        AuditFailure.require(table.dataOffset() % 4 == 0, c + "/alignment", "resources.arsc at offset " + table.dataOffset());
        int stored = 0;
        int misaligned = 0;
        for (ZipArchive.Entry e : out.entries.values()) {
            if (e.method() != ZipArchive.STORED) continue;
            stored++;
            if (e.dataOffset() % 4 != 0) misaligned++;
        }
        List<String> outputDex = new ArrayList<>();
        for (int i = 1; i <= INPUT_DEX + addedDex.size(); i++) outputDex.add(dexName(i));
        report.accept("archive (" + mode + "): " + out.entries.size() + " entries; removed " + removed.size() + ", added "
                + added + ", changed " + changed.size() + " resource/profile + DEX " + changedDex + ", identical " + same);
        report.accept("alignment: resources.arsc STORED at offset mod 4 = " + table.dataOffset() % 4 + "; " + stored
                + " stored entries, " + misaligned + " not 4-byte aligned");
        for (String name : List.of(PROFILE, PROFILE_METADATA, ART_PROFILE)) {
            ZipArchive.Entry e = out.entries.get(name);
            report.accept("profile entry " + name + ": " + e.size() + " bytes, sha256 " + e.sha256()
                    + (e.method() == ZipArchive.STORED ? ", stored" : ", deflated"));
        }
        return new DexLayout(List.copyOf(outputDex), Set.copyOf(changedDex), List.copyOf(addedDex));
    }

    static int dexNumber(String name) {
        Matcher m = DEX.matcher(name);
        AuditFailure.require(m.matches(), "archive/dex", "not a DEX name " + name);
        return m.group(1) == null ? 1 : Integer.parseInt(m.group(1));
    }
}
