package tools.audit;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.dexbacked.instruction.DexBackedInstruction;
import com.reandroid.arsc.chunk.xml.ResXmlAttribute;
import com.reandroid.arsc.chunk.xml.ResXmlDocument;
import com.reandroid.arsc.chunk.xml.ResXmlElement;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Comparator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Self-tests of the audit: {@code selftest INPUT OUTPUT CHANGES}. OUTPUT is a real patched APK with accounts. It must
 * pass, and each copy with one damaged detail must fail with the named assertion, never just any failure.
 */
public final class TestMain {
    private int passed;
    private int failed;

    public static void main(String[] args) {
        int status;
        try {
            status = new TestMain().run(args);
        } catch (IOException e) {
            System.err.println("ERROR infrastructure: " + e);
            status = 3;
        } catch (RuntimeException e) {
            System.err.println("ERROR internal: " + e);
            e.printStackTrace();
            status = 3;
        }
        System.exit(status);
    }

    int run(String[] args) throws IOException {
        byte[] apk = Pins.readRegular(Path.of(args[1]));
        Pins.requireStandard(apk, "INPUT");
        byte[] patched = Pins.readRegular(Path.of(args[2]));
        List<String> reviewed = new String(Pins.readRegular(Path.of(args[3])), java.nio.charset.StandardCharsets.UTF_8).lines().toList();
        Path temp = Files.createTempDirectory(Files.createDirectories(Path.of("build")), "audit-selftest", PosixFilePermissions.asFileAttribute(
                PosixFilePermissions.fromString("rwx------")));
        try {
            alignment();
            changes(apk, ZipFixture.read(patched), patched, reviewed);
            archive(apk, ZipFixture.read(apk), ZipFixture.read(patched), temp);
        } finally {
            deleteTree(temp);
        }
        System.out.println("selftest: " + passed + " passed, " + failed + " failed");
        return failed == 0 ? 0 : 1;
    }

    // ---- changes ------------------------------------------------------------------------------------

    private void alignment() throws IOException {
        positive("changes/align", () -> {
            var got = Changes.align(List.of("a", "b", "c", "d"), List.of("a", "x", "c", "y", "d"));
            AuditFailure.require(java.util.Arrays.equals(got, new int[] {0, -1, 2, 4, 5}), "align", java.util.Arrays.toString(got));
            var none = Changes.align(List.of(), List.of("a"));
            AuditFailure.require(java.util.Arrays.equals(none, new int[] {1}), "align", java.util.Arrays.toString(none));
        });
    }

    private void changes(byte[] apk, ZipFixture good, byte[] patched, List<String> reviewed) throws IOException {
        positive("changes/patched", () -> Main.verify(apk, patched, reviewed, Mode.parse("jvm"), PatchProfile.FULL, null, line -> System.out.println("  " + line)));
        Verify verify = (bytes, list, profile) -> Main.verify(apk, bytes, list, Mode.parse("jvm"), profile, null, QUIET);
        negative("changes/accounts-in-base", "changes", "", () -> verify.run(patched, reviewed, PatchProfile.BASE));
        for (int drop : new int[] {0, reviewed.size() / 2, reviewed.size() - 1}) {
            List<String> shorter = new ArrayList<>(reviewed);
            shorter.remove(drop);
            negative("changes/unreviewed-line-" + drop, "changes", "line ", () -> verify.run(patched, shorter, PatchProfile.FULL));
        }
        Map<String, ZipFixture> damaged = new java.util.LinkedHashMap<>();
        damaged.put("manifest-export", good.with(MANIFEST, manifest(good, doc -> element(doc, "org.microg.gms.auth.login.LoginActivity")
                .searchAttributeByResourceId(0x01010010).setValueAsBoolean(true))));
        damaged.put("manifest-permission", good.with(MANIFEST, manifest(good, doc -> ((ResXmlElement) doc.getDocumentElement())
                .newElement("uses-permission").getOrCreateAndroidAttribute("name", 0x01010003).setDataAsString("android.permission.READ_SMS"))));
        // Every kind of DEX location: untouched file, moved class, added method, and class flags.
        String manager = "Lorg/microg/gms/auth/AuthManager;";
        damaged.put("dex-signature-check", code(good, manager, "trustedClient", Opcode.IF_NEZ, 0, 0x01));
        damaged.put("dex-account-switch", code(good, manager, "accountClient", Opcode.MOVE_RESULT_OBJECT, 1, 0x01));
        damaged.put("dex-original-method-of-moved-class", code(good, manager, "isPermitted", Opcode.CONST_4, 1, 0x10));
        damaged.put("dex-untouched-file", code(good, null, null, Opcode.CONST_4, 1, 0x10));
        damaged.put("dex-class-flags", dex(good, "classes2.dex", b -> b[RawChunks.u32(b, 0x64) + 4] ^= 0x10));
        damaged.put("dex-version", dex(good, "classes7.dex", b -> b[6] = '9'));
        for (var e : damaged.entrySet()) {
            byte[] bytes = e.getValue().write();
            negative("changes/" + e.getKey(), "changes", "line ", () -> verify.run(bytes, reviewed, PatchProfile.FULL));
        }
        byte[] table = good.get("resources.arsc").clone();
        int entry = firstSimpleEntry(table);
        RawChunks.put32(table, entry + 12, RawChunks.u32(table, entry + 12) ^ 1);
        byte[] value = good.with("resources.arsc", table).write();
        negative("changes/table-value", "table/semantic", "entry", () -> verify.run(value, reviewed, PatchProfile.FULL));
        byte[] art = good.get(ArchiveFixture.ART_PROFILE).clone();
        art[0] ^= 1;
        byte[] profile = good.with(ArchiveFixture.ART_PROFILE, art).write();
        negative("changes/startup-profile", "profile/", "", () -> verify.run(profile, reviewed, PatchProfile.FULL));
    }

    private static final String MANIFEST = "AndroidManifest.xml";

    private interface Verify {
        void run(byte[] output, List<String> reviewed, PatchProfile profile);
    }

    private static byte[] manifest(ZipFixture apk, Consumer<ResXmlDocument> edit) throws IOException {
        ResXmlDocument document = new ResXmlDocument();
        document.readBytes(new java.io.ByteArrayInputStream(apk.get(MANIFEST)));
        edit.accept(document);
        document.refresh();
        return document.getBytes();
    }

    /** Flips {@code bits} in byte {@code at} of the first matching instruction, in the first matching method. */
    private static ZipFixture code(ZipFixture apk, String cls, String method, Opcode opcode, int at, int bits) throws IOException {
        for (ZipFixture.Item item : apk.items) {
            if (!item.name().matches("classes[0-9]*\\.dex")) continue;
            var dex = new DexBackedDexFile(Opcodes.getDefault(), java.nio.ByteBuffer.wrap(item.data()));
            for (var type : dex.getClasses()) {
                if (cls != null && !type.getType().equals(cls)) continue;
                for (var m : type.getMethods()) {
                    if (method != null && !m.getName().equals(method) || m.getImplementation() == null) continue;
                    for (var instruction : m.getImplementation().getInstructions()) {
                        if (opcode != null && instruction.getOpcode() != opcode) continue;
                        int start = ((DexBackedInstruction) instruction).instructionStart + dex.getBuffer().getBaseOffset();
                        return dex(apk, item.name(), b -> b[start + at] ^= (byte) bits);
                    }
                }
            }
        }
        throw new IllegalStateException("no " + cls + " " + method + " " + opcode);
    }

    /** Edits a DEX file and corrects its signature and checksum, so only the content is wrong. */
    private static ZipFixture dex(ZipFixture apk, String name, Consumer<byte[]> edit) {
        byte[] b = apk.get(name).clone();
        edit.accept(b);
        try {
            var sha = java.security.MessageDigest.getInstance("SHA-1");
            sha.update(b, 32, b.length - 32);
            System.arraycopy(sha.digest(), 0, b, 12, 20);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        var adler = new java.util.zip.Adler32();
        adler.update(b, 12, b.length - 12);
        RawChunks.put32(b, 8, (int) adler.getValue());
        return apk.with(name, b);
    }

    // ---- harness ------------------------------------------------------------------------------------

    interface Check {
        void run() throws IOException;
    }

    void positive(String name, Check check) throws IOException {
        try {
            check.run();
            pass(name, "passes");
        } catch (AuditFailure failure) {
            fail(name, "expected pass, got FAIL " + failure.getMessage());
        }
    }

    /** The mutant must fail with a check id starting with {@code expected} and a detail containing {@code detail}. */
    void negative(String name, String expected, String detail, Check check) throws IOException {
        try {
            check.run();
            fail(name, "expected FAIL " + expected + ", but the check passed");
        } catch (AuditFailure failure) {
            if (failure.check().startsWith(expected) && failure.getMessage().contains(detail)) {
                pass(name, "FAIL " + failure.getMessage());
            } else {
                fail(name, "expected FAIL " + expected + " (" + detail + "), got FAIL " + failure.getMessage());
            }
        }
    }

    void pass(String name, String what) {
        passed++;
        System.out.println("PASS " + name + ": " + what);
    }

    void fail(String name, String what) {
        failed++;
        System.out.println("FAIL " + name + ": " + what);
    }


    private static ResXmlElement element(ResXmlDocument document, String owner) {
        List<ResXmlElement> found = new ArrayList<>();
        for (Iterator<?> it = document.recursiveElements(); it.hasNext(); ) {
            ResXmlElement e = (ResXmlElement) it.next();
            var name = e.searchAttributeByResourceId(0x01010003);
            if (name != null && owner.equals(name.getValueString())) found.add(e);
        }
        if (found.size() != 1) throw new IllegalStateException(found.size() + " elements named " + owner);
        return found.get(0);
    }

    private static int firstSimpleEntry(byte[] b) {
        for (int at : RawChunks.packageChunks(b)) {
            if (RawChunks.u16(b, at) != 0x0201 || (b[at + 9] & 0x03) != 0) continue;
            int headerSize = RawChunks.u16(b, at + 2);
            int count = RawChunks.u32(b, at + 12);
            int start = at + RawChunks.u32(b, at + 16);
            for (int i = 0; i < count; i++) {
                int offset = RawChunks.u32(b, at + headerSize + i * 4);
                if (offset == -1) continue;
                int entry = start + offset;
                if ((RawChunks.u16(b, entry + 2) & 0x0009) == 0) return entry;
            }
        }
        throw new IllegalStateException("no simple entry");
    }

    private static int firstTypeChunk(byte[] b, boolean nonDefault) {
        for (int at : RawChunks.packageChunks(b)) {
            if (RawChunks.u16(b, at) != 0x0201 || (b[at + 9] & 0x01) != 0) continue;
            if (!nonDefault) return at;
            int size = RawChunks.u32(b, at + 20);
            for (int i = 4; i < size; i++) if (b[at + 20 + i] != 0) return at;
        }
        throw new IllegalStateException("no type chunk");
    }

    static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) return;
        try (Stream<Path> walk = Files.walk(root)) {
            for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
        }
    }

    private static final Consumer<String> QUIET = line -> { };

    private static final String ORIGINAL_SIGNER_PIN = "9bd06727e62796c0130eb6dab39b73157451582cbd138e86c468acc395d14165";

    // ---- archive ------------------------------------------------------------------------------------

    void archive(byte[] apk, ZipFixture original, ZipFixture unsigned, Path temp) throws IOException {
        ZipArchive in = ZipArchive.read(apk, "input");
        byte[] metadata = unsigned.get(ArchiveFixture.PROFILE_METADATA);
        byte[] jvm = unsigned.write();
        List<String> lines = new ArrayList<>();
        positive("archive/jvm-positive", () -> ArchiveAudit.check(in, ZipArchive.read(jvm, "output"), Mode.parse("jvm"), PatchProfile.FULL, null, lines::add));
        lines.forEach(line -> System.out.println("  " + line));
        byte[] shifted = unsigned.write(1);
        negative("archive/misaligned-table", "archive/alignment", "resources.arsc", () -> ArchiveAudit.check(in, ZipArchive.read(shifted, "output"),
                Mode.parse("jvm"), PatchProfile.FULL, null, QUIET));

        // ZIP integrity.
        String sameLength = equalLengthPair(unsigned);
        negative("archive/duplicate-name", "zip/duplicate", sameLength.split("\n")[0], () -> ZipArchive.read(
                ArchiveFixture.rename(jvm, sameLength.split("\n")[1], sameLength.split("\n")[0]), "output"));
        negative("archive/crc", "zip/crc", "resources.arsc", () -> ZipArchive.read(
                ArchiveFixture.corruptCrc(jvm, "resources.arsc", true), "output"));
        negative("archive/crc-central-only", "zip/format", "local CRC/sizes disagree", () -> ZipArchive.read(
                ArchiveFixture.corruptCrc(jvm, "resources.arsc", false), "output"));
        negative("archive/truncated", "zip/format", "", () -> ZipArchive.read(java.util.Arrays.copyOf(jvm, jvm.length - 30), "output"));

        // Payload rules.
        String asset = nonProfileAsset(unsigned);
        archiveMutant(in, "altered-asset", "archive/changed", asset, unsigned.with(asset, flip(unsigned.get(asset))));
        // Six resource payload entries: res/5M.xml changes, res/D5.xml and res/jO.xml must not.
        archiveMutant(in, "preferences-start-changed", "archive/changed", "res/D5.xml",
                unsigned.with("res/D5.xml", flip(unsigned.get("res/D5.xml"))));
        archiveMutant(in, "preferences-auth-changed", "archive/changed", "res/jO.xml",
                unsigned.with("res/jO.xml", flip(unsigned.get("res/jO.xml"))));
        archiveMutant(in, "preferences-accounts-unchanged", "archive/changed", "expected exactly",
                unsigned.with("res/5M.xml", original.get("res/5M.xml")));
        archiveMutant(in, "forged-meta-inf-v1", "signer/jvm", "META-INF/CERT.RSA",
                unsigned.plus("META-INF/CERT.RSA", original.get("META-INF/CERT.RSA"), ZipEntry.DEFLATED));
        archiveMutant(in, "forged-meta-inf-other", "archive/added", "META-INF/extra.properties",
                unsigned.plus("META-INF/extra.properties", new byte[] {'x'}, ZipEntry.DEFLATED));
        String meta = "META-INF/com/android/build/gradle/app-metadata.properties";
        archiveMutant(in, "changed-meta-inf-other", "archive/changed", meta, unsigned.with(meta, flip(unsigned.get(meta))));
        archiveMutant(in, "retained-v1", "signer/jvm", "META-INF/", unsigned.plus("META-INF/CERT.SF", original.get("META-INF/CERT.SF"), ZipEntry.DEFLATED));
        String lib = "lib/x86/libmapbox-gl.so";
        archiveMutant(in, "abi-removed", "archive/removed", lib, unsigned.without(lib));
        archiveMutant(in, "abi-altered", "archive/changed", lib, unsigned.with(lib, flip(unsigned.get(lib))));
        archiveMutant(in, "abi-tree-removed-jvm", "archive/removed", "lib/x86_64", ArchiveFixture.onlyAbi(unsigned, "arm64-v8a"));
        archiveMutant(in, "table-compressed", "archive/stored", "resources.arsc", restore(unsigned, "resources.arsc", ZipEntry.DEFLATED));
        // Baseline profile entry set.
        archiveMutant(in, "profile-extra-path", "archive/added", "assets/art-profile/baseline.profm",
                unsigned.plus("assets/art-profile/baseline.profm", metadata, ZipEntry.STORED));
        archiveMutant(in, "profile-art-missing", "archive/added", "not added", unsigned.without(ArchiveFixture.ART_PROFILE));
        archiveMutant(in, "profile-renamed", "archive/added", "assets/art-profile/baseline2.prof",
                unsigned.without(ArchiveFixture.ART_PROFILE).plus("assets/art-profile/baseline2.prof", unsigned.get(ArchiveFixture.ART_PROFILE), ZipEntry.STORED));
        archiveMutant(in, "profile-dexopt-missing", "archive/removed", ArchiveFixture.PROFILE_METADATA,
                unsigned.without(ArchiveFixture.PROFILE_METADATA));
        archiveMutant(in, "profile-left-out", "archive/removed", ArchiveFixture.PROFILE, unsigned.without(ArchiveFixture.PROFILE)
                .without(ArchiveFixture.PROFILE_METADATA).without(ArchiveFixture.ART_PROFILE));
        archiveMutant(in, "profile-unchanged", "archive/changed", "expected exactly",
                unsigned.with(ArchiveFixture.PROFILE, original.get(ArchiveFixture.PROFILE)));
        archiveMutant(in, "nonprofile-asset-in-profile-dir", "archive/added", "assets/dexopt/baseline.dm",
                unsigned.plus("assets/dexopt/baseline.dm", new byte[] {1}, ZipEntry.STORED));

        // Manager outputs: ephemeral signers, v2 only from API 26 unless stated. Each signed archive lives only
        // for its own case, to bound memory.
        SigningFixture.Signer a = SigningFixture.generate(temp, "fixture");
        SigningFixture.Signer b = SigningFixture.generate(temp, "fixture");
        List<String> managerLines = new ArrayList<>();
        managerCase(in, "manager-v2-positive", null, null, () -> SigningFixture.sign(temp, jvm, List.of(a), false, 26),
                "manager", a.sha256(), managerLines::add);
        managerLines.forEach(line -> System.out.println("  " + line));
        byte[] signedA = SigningFixture.sign(temp, jvm, List.of(a), false, 26);
        managerCase(in, "manager-in-jvm-mode", "signer/jvm", "APK Signing Block", () -> signedA, "jvm", null, QUIET);
        managerCase(in, "manager-wrong-pin", "signer/pin", "does not match", () -> signedA, "manager", b.sha256(), QUIET);
        managerCase(in, "manager-missing-pin", "signer/pin", "not set", () -> signedA, "manager", null, QUIET);
        managerCase(in, "manager-malformed-pin", "signer/pin", "lowercase hex", () -> signedA, "manager", a.sha256().toUpperCase(), QUIET);
        managerCase(in, "manager-original-pin", "signer/pin", "original release signer", () -> signedA, "manager",
                ORIGINAL_SIGNER_PIN, QUIET);
        managerCase(in, "manager-forged", "signer/manager", "apksig", () -> forge(signedA, "resources.arsc"), "manager", a.sha256(), QUIET);
        managerCase(in, "manager-unknown-block", "signer/manager", "unknown signing block id 0x5eed0001",
                () -> extraBlockPair(signedA, 0x5eed0001), "manager", a.sha256(), QUIET);
        managerCase(in, "manager-unsigned", "signer/manager", "no APK Signing Block", () -> jvm, "manager", a.sha256(), QUIET);
        managerCase(in, "manager-alternate-signer", "signer/pin", b.sha256(),
                () -> SigningFixture.sign(temp, jvm, List.of(b), false, 26), "manager", a.sha256(), QUIET);
        managerCase(in, "manager-two-signers", "signer/manager", "exactly one v2 signer",
                () -> SigningFixture.sign(temp, jvm, List.of(a, b), false, 26), "manager", a.sha256(), QUIET);
        managerCase(in, "manager-v1-v2-positive", null, null, () -> SigningFixture.sign(temp, jvm, List.of(a), true, 19),
                "manager", a.sha256(), line -> System.out.println("  " + line));
        managerCase(in, "manager-forged-meta-inf", "signer/manager", "v1", () -> SigningFixture.signKeeping(temp,
                unsigned.plus("META-INF/FORGED.RSA", original.get("META-INF/CERT.RSA"), ZipEntry.DEFLATED).write(),
                a, Set.of("META-INF/FORGED.RSA")), "manager", a.sha256(), QUIET);
        // ABI boundary under Manager.
        ZipFixture arm = ArchiveFixture.onlyAbi(unsigned, "arm64-v8a");
        byte[] armSigned = SigningFixture.sign(temp, arm.write(), List.of(a), false, 26);
        managerCase(in, "manager-abi-positive", null, null, () -> armSigned, "manager:arm64-v8a", a.sha256(), QUIET);
        // The signer rules hold in the ABI-filtered mode on their own, not only through the unfiltered mode.
        managerCase(in, "manager-abi-missing-pin", "signer/pin", "not set", () -> armSigned, "manager:arm64-v8a", null, QUIET);
        managerCase(in, "manager-abi-wrong-pin", "signer/pin", "does not match", () -> armSigned, "manager:arm64-v8a", b.sha256(), QUIET);
        managerCase(in, "manager-abi-malformed-pin", "signer/pin", "lowercase hex", () -> armSigned, "manager:arm64-v8a",
                a.sha256().toUpperCase(), QUIET);
        managerCase(in, "manager-abi-original-pin", "signer/pin", "original release signer", () -> armSigned, "manager:arm64-v8a",
                ORIGINAL_SIGNER_PIN, QUIET);
        managerCase(in, "manager-abi-forged", "signer/manager", "apksig", () -> forge(armSigned, "resources.arsc"),
                "manager:arm64-v8a", a.sha256(), QUIET);
        managerCase(in, "manager-abi-unsigned", "signer/manager", "no APK Signing Block", arm::write, "manager:arm64-v8a",
                a.sha256(), QUIET);
        managerCase(in, "manager-abi-alternate-signer", "signer/pin", b.sha256(),
                () -> SigningFixture.sign(temp, arm.write(), List.of(b), false, 26), "manager:arm64-v8a", a.sha256(), QUIET);
        managerCase(in, "manager-abi-two-signers", "signer/manager", "exactly one v2 signer",
                () -> SigningFixture.sign(temp, arm.write(), List.of(a, b), false, 26), "manager:arm64-v8a", a.sha256(), QUIET);
        managerCase(in, "manager-abi-unfiltered-mode", "archive/removed", "lib/x86", () -> armSigned, "manager", a.sha256(), QUIET);
        managerCase(in, "manager-abi-wrong-selection", "archive/removed", "lib/arm64-v8a", () -> armSigned, "manager:x86", a.sha256(), QUIET);
        managerCase(in, "manager-abi-partial-tree", "archive/removed", lib, () -> SigningFixture.sign(temp,
                arm.plus(lib, unsigned.get(lib), ZipEntry.DEFLATED).write(), List.of(a), false, 26), "manager:arm64-v8a", a.sha256(), QUIET);
        String selected = "lib/arm64-v8a/libcronet.102.0.5005.125.so";
        managerCase(in, "manager-abi-altered-resigned", "archive/changed", selected, () -> SigningFixture.sign(temp,
                arm.with(selected, flip(unsigned.get(selected))).write(), List.of(a), false, 26), "manager:arm64-v8a", a.sha256(), QUIET);
        managerCase(in, "manager-abi-selected-missing", "archive/removed", selected, () -> SigningFixture.sign(temp,
                arm.without(selected).write(), List.of(a), false, 26), "manager:arm64-v8a", a.sha256(), QUIET);
        if (Mode.parse("manager:mips") != null) fail("archive/unknown-abi", "manager:mips accepted");
        else pass("archive/unknown-abi", "manager:mips rejected as a mode");
    }

    interface Bytes {
        byte[] get() throws IOException;
    }

    /** A Manager-mode case; {@code expected} null means the case must pass. */
    private void managerCase(ZipArchive in, String name, String expected, String detail, Bytes output, String mode, String pin,
                             Consumer<String> report) throws IOException {
        Check check = () -> ArchiveAudit.check(in, ZipArchive.read(output.get(), "output"), Mode.parse(mode), PatchProfile.FULL, pin, report);
        if (expected == null) positive("archive/" + name, check);
        else negative("archive/" + name, expected, detail, check);
    }

    private void archiveMutant(ZipArchive in, String name, String expected, String detail, ZipFixture output) throws IOException {
        byte[] bytes = output.write();
        negative("archive/" + name, expected, detail, () -> ArchiveAudit.check(in, ZipArchive.read(bytes, "output"),
                Mode.parse("jvm"), PatchProfile.FULL, null, QUIET));
    }

    private static byte[] flip(byte[] data) {
        byte[] copy = data.clone();
        copy[copy.length / 2] ^= 0x01;
        return copy;
    }

    private static ZipFixture restore(ZipFixture fixture, String name, int method) {
        List<ZipFixture.Item> items = new ArrayList<>();
        for (ZipFixture.Item item : fixture.items) {
            items.add(item.name().equals(name) ? new ZipFixture.Item(name, item.data(), method) : item);
        }
        return new ZipFixture(items);
    }

    private static String nonProfileAsset(ZipFixture fixture) {
        for (ZipFixture.Item item : fixture.items) {
            if (item.name().startsWith("assets/") && !item.name().contains("baseline") && item.data().length > 0) return item.name();
        }
        throw new IllegalStateException("no asset");
    }

    /** Two entry names of equal length, "first\nsecond", neither DEX nor resource. */
    private static String equalLengthPair(ZipFixture fixture) {
        Map<Integer, String> byLength = new HashMap<>();
        for (ZipFixture.Item item : fixture.items) {
            if (!item.name().startsWith("res/") || List.of("res/fx.xml", "res/H_.xml", "res/-3.xml").contains(item.name())) continue;
            String other = byLength.putIfAbsent(item.name().length(), item.name());
            if (other != null) return other + "\n" + item.name();
        }
        throw new IllegalStateException("no pair");
    }

    /**
     * The signed archive with one more ID-value pair in its APK Signing Block (sizes and the central directory
     * offset adjusted). v2 digests do not cover the block, so apksig still verifies; only the block rule fails.
     */
    private static byte[] extraBlockPair(byte[] zip, int id) {
        int end = -1;
        for (int i = zip.length - 22; i >= 0; i--) {
            if (RawChunks.u32(zip, i) == 0x06054b50) {
                end = i;
                break;
            }
        }
        int cd = RawChunks.u32(zip, end + 16);
        int size = RawChunks.u32(zip, cd - 24); // block length after its first size field
        int start = cd - size - 8;
        int pairs = size - 24;
        byte[] out = new byte[zip.length + 16];
        System.arraycopy(zip, 0, out, 0, start);
        RawChunks.put32(out, start, size + 16);
        System.arraycopy(zip, start + 8, out, start + 8, pairs);
        int pair = start + 8 + pairs;
        RawChunks.put32(out, pair, 8); // u64 length: id + 4 value bytes
        RawChunks.put32(out, pair + 8, id);
        int tail = pair + 16;
        RawChunks.put32(out, tail, size + 16);
        System.arraycopy(zip, cd - 16, out, tail + 8, 16);
        System.arraycopy(zip, cd, out, cd + 16, zip.length - cd);
        RawChunks.put32(out, end + 16 + 16, cd + 16);
        return out;
    }

    /** One data byte of a stored entry flipped after signing, with CRCs fixed, so only the signature breaks. */
    private static byte[] forge(byte[] zip, String name) {
        byte[] copy = zip.clone();
        for (ArchiveFixture.Record r : ArchiveFixture.records(zip)) {
            if (!r.name().equals(name)) continue;
            int size = RawChunks.u32(zip, r.central() + 20);
            int data = r.local() + 30 + RawChunks.u16(zip, r.local() + 26) + RawChunks.u16(zip, r.local() + 28);
            copy[data + size / 2] ^= 0x01;
            CRC32 crc = new CRC32();
            crc.update(copy, data, size);
            RawChunks.put32(copy, r.central() + 16, (int) crc.getValue());
            RawChunks.put32(copy, r.local() + 14, (int) crc.getValue());
            return copy;
        }
        throw new IllegalStateException("no entry " + name);
    }
}
