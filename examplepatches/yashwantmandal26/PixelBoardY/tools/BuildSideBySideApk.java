import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference;
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import com.reandroid.arsc.chunk.TableBlock;
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock;
import com.reandroid.arsc.chunk.xml.ResXmlDocument;
import com.reandroid.arsc.chunk.xml.ResXmlElement;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/** Builds an unsigned test variant of a patched PixelBoard APK. Align and sign the output with Android build-tools. */
public final class BuildSideBySideApk {
    private static final String ORIGINAL_PACKAGE = "com.akshaykadam.pixelboard";
    private static final String TEST_PACKAGE = ORIGINAL_PACKAGE + ".test";
    private static final Pattern PACKAGE_ID = Pattern.compile(
            Pattern.quote(ORIGINAL_PACKAGE) + "(?![A-Za-z0-9_]|\\.extension\\b)");
    private static final Pattern SIGNATURE_ENTRY = Pattern.compile(
            "META-INF/(?:MANIFEST\\.MF|[^/]+\\.(?:SF|RSA|DSA|EC))", Pattern.CASE_INSENSITIVE);
    private static final Pattern DEX_ENTRY = Pattern.compile("classes[0-9]*\\.dex");
    private static final String ANDROID_MANIFEST = "AndroidManifest.xml";
    private static final String RESOURCE_TABLE = "resources.arsc";
    private static final int ANDROID_LABEL = 0x01010001;
    private static final int ANDROID_NAME = 0x01010003;
    private static final int ANDROID_SETTINGS_KEY = 0x010101e8;
    private static final int ANDROID_VERSION_CODE = 0x0101021b;

    public static void main(String[] args) throws Exception {
        if (args.length != 4 || !args[2].matches("\\d+\\.\\d+\\.\\d+")) {
            throw new IllegalArgumentException(
                    "Usage: java -cp tools/patcher.jar tools/BuildSideBySideApk.java INPUT OUTPUT PATCH_VERSION VERSION_CODE");
        }
        Path input = Path.of(args[0]).toAbsolutePath().normalize();
        Path output = Path.of(args[1]).toAbsolutePath().normalize();
        if (input.equals(output)) {
            throw new IllegalArgumentException("The test APK must have a separate output path");
        }

        int versionCode = Integer.parseInt(args[3]);
        var dex = DexFileFactory.loadDexContainer(input.toFile(), null);
        Path stage = Files.createTempFile(output.getParent(), ".pixelboard-test-", ".apk");
        try {
            try (var original = new ZipFile(input.toFile());
                    var archive = new ZipOutputStream(Files.newOutputStream(stage))) {
                var entries = original.entries();
                while (entries.hasMoreElements()) {
                    var entry = entries.nextElement();
                    String name = entry.getName();
                    if (SIGNATURE_ENTRY.matcher(name).matches()) {
                        continue;
                    }
                    byte[] bytes;
                    try (var stream = original.getInputStream(entry)) {
                        bytes = stream.readAllBytes();
                    }
                    if (ANDROID_MANIFEST.equals(name)) {
                        bytes = testManifest(bytes, args[2], versionCode);
                    } else if (RESOURCE_TABLE.equals(name)) {
                        bytes = testResourceTable(bytes);
                    } else if (DEX_ENTRY.matcher(name).matches() && hasPackageName(bytes)) {
                        bytes = testDex(dex.getEntry(name).getDexFile(), args[2]);
                    } else if (name.startsWith("res/") && name.endsWith(".xml") && hasPackageName(bytes)) {
                        var xml = new ResXmlDocument();
                        xml.readBytes(new ByteArrayInputStream(bytes));
                        // The upstream updater supplies official APKs for the original application ID.
                        removeOfficialUpdateEntry(xml);
                        renameXmlStrings(xml);
                        bytes = xml.getBytes();
                    }
                    writeEntry(archive, entry, bytes);
                }
            }
            Files.move(stage, output, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(stage);
        }
    }

    private static byte[] testManifest(byte[] bytes, String patchVersion, int versionCode) throws Exception {
        AndroidManifestBlock manifest = AndroidManifestBlock.load(new ByteArrayInputStream(bytes));
        if (!ORIGINAL_PACKAGE.equals(manifest.getPackageName()) || versionCode <= manifest.getVersionCode()) {
            throw new IllegalArgumentException("Expected a patched PixelBoard APK and a higher version code");
        }
        renameXmlStrings(manifest);
        String label = "PixelBoard Test " + patchVersion;
        var root = manifest.getManifestElement();
        root.searchAttributeByResourceId(ANDROID_VERSION_CODE).setData(versionCode);
        var application = Objects.requireNonNull(root.getElement("application"));
        application.getOrCreateAndroidAttribute("label", ANDROID_LABEL).setValueAsString(label);
        var services = application.getElements("service");
        while (services.hasNext()) {
            var service = (ResXmlElement) services.next();
            var name = service.searchAttributeByResourceId(ANDROID_NAME);
            if (name != null && "com.android.inputmethod.latin.LatinIME".equals(name.getValueAsString())) {
                service.getOrCreateAndroidAttribute("label", ANDROID_LABEL).setValueAsString(label);
            }
        }
        manifest.refreshFull();
        return manifest.getBytes();
    }

    private static void removeOfficialUpdateEntry(ResXmlDocument xml) {
        var updateEntries = new ArrayList<ResXmlElement>();
        for (var elements = xml.recursiveElements(); elements.hasNext();) {
            var element = (ResXmlElement) elements.next();
            var key = element.searchAttributeByResourceId(ANDROID_SETTINGS_KEY);
            if (key != null && "pixelboard_updates_entry".equals(key.getValueAsString())) {
                updateEntries.add(element);
            }
        }
        updateEntries.forEach(ResXmlElement::removeSelf);
    }

    private static void renameXmlStrings(ResXmlDocument xml) {
        for (var strings = xml.getStringPool().iterator(); strings.hasNext();) {
            var item = strings.next();
            String oldValue = item.get();
            if (oldValue != null) {
                String newValue = testPackageId(oldValue);
                if (!oldValue.equals(newValue)) {
                    item.set(newValue);
                }
            }
        }
        xml.refreshFull();
    }

    private static byte[] testResourceTable(byte[] bytes) throws Exception {
        var table = TableBlock.load(new ByteArrayInputStream(bytes));
        for (var resourcePackage : table.listPackages()) {
            if (ORIGINAL_PACKAGE.equals(resourcePackage.getName())) {
                resourcePackage.setName(TEST_PACKAGE);
            }
        }
        return table.getBytes();
    }

    private static byte[] testDex(DexBackedDexFile dex, String patchVersion) throws Exception {
        var pool = new DexPool(dex.getOpcodes());
        for (var definition : dex.getClasses()) {
            boolean pixelBoardExtension = definition.getType().startsWith("Lcom/akshaykadam/pixelboard/extension/");
            MutableClass updated = null;
            for (Method method : definition.getMethods()) {
                if (method.getImplementation() == null) {
                    continue;
                }
                if (hasUpdatedString(method, pixelBoardExtension, patchVersion)) {
                    updated = new MutableClass(definition);
                    break;
                }
            }
            if (updated == null) {
                pool.internClass(definition);
                continue;
            }
            for (var method : updated.getMethods()) {
                var implementation = method.getImplementation();
                if (implementation == null) {
                    continue;
                }
                var instructions = implementation.getInstructions();
                for (int i = 0; i < instructions.size(); i++) {
                    var instruction = instructions.get(i);
                    String value = replacementString(instruction, pixelBoardExtension, patchVersion);
                    if (value == null) {
                        continue;
                    }
                    int register = ((OneRegisterInstruction) instruction).getRegisterA();
                    var reference = new ImmutableStringReference(value);
                    var replacement = instruction.getOpcode() == Opcode.CONST_STRING
                            ? new BuilderInstruction21c(Opcode.CONST_STRING, register, reference)
                            : new BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, reference);
                    implementation.replaceInstruction(i, replacement);
                }
            }
            pool.internClass(updated);
        }
        var contents = new MemoryDataStore();
        try {
            pool.writeTo(contents);
            return contents.getData();
        } finally {
            contents.close();
        }
    }

    private static boolean hasUpdatedString(Method method, boolean extension, String patchVersion) {
        for (var instruction : method.getImplementation().getInstructions()) {
            if (replacementString(instruction, extension, patchVersion) != null) {
                return true;
            }
        }
        return false;
    }

    private static String replacementString(Instruction instruction, boolean extension, String patchVersion) {
        if (!(instruction instanceof ReferenceInstruction reference)
                || !(reference.getReference() instanceof StringReference literal)) {
            return null;
        }
        String original = literal.getString();
        String replacement = extension && "1.4.0".equals(original)
                ? patchVersion : testPackageId(original);
        return original.equals(replacement) ? null : replacement;
    }

    private static String testPackageId(String value) {
        return PACKAGE_ID.matcher(value).replaceAll(TEST_PACKAGE);
    }

    private static boolean hasPackageName(byte[] bytes) {
        return new String(bytes, StandardCharsets.ISO_8859_1).contains(ORIGINAL_PACKAGE)
                || new String(bytes, StandardCharsets.UTF_16LE).contains(ORIGINAL_PACKAGE);
    }

    private static void writeEntry(ZipOutputStream archive, ZipEntry original, byte[] bytes) throws Exception {
        var entry = new ZipEntry(original.getName());
        entry.setMethod(original.getMethod());
        if (original.getLastModifiedTime() != null) {
            entry.setLastModifiedTime(original.getLastModifiedTime());
        }
        if (entry.getMethod() == ZipEntry.STORED) {
            var crc = new CRC32();
            crc.update(bytes);
            entry.setSize(bytes.length);
            entry.setCrc(crc.getValue());
        }
        archive.putNextEntry(entry);
        archive.write(bytes);
        archive.closeEntry();
    }
}
