// CI only. Create a second, disposable copy of the APK with a test entry point.
// Neither this extra call nor the probe DEX is present in the candidate bundle.
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation;
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import java.io.*;
import java.util.*;
import java.util.zip.*;

class ProbeCopy {
    static final String LAUNCHER = "Lcom/ss/android/ugc/aweme/splash/SplashActivity;";
    static final String JOURNEY = "Lcom/ss/android/ugc/aweme/journey/NewUserJourneyActivity;";
    static final String PROBE = "Ldev/blueit/smoke/BlueITProbe;";

    static byte[] instrument(byte[] bytes) throws Exception {
        DexBackedDexFile file = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(bytes));
        List<ClassDef> classes = new ArrayList<>();
        boolean changed = false;
        for (ClassDef cls : file.getClasses()) {
            if (!cls.getType().equals(LAUNCHER) && !cls.getType().equals(JOURNEY)) {
                classes.add(cls);
                continue;
            }
            List<Method> methods = new ArrayList<>();
            for (Method method : cls.getMethods()) {
                MethodImplementation original = method.getImplementation();
                if (original == null || !method.getName().equals("onCreate") ||
                        method.getParameterTypes().size() != 1 ||
                        !method.getParameterTypes().get(0).toString().equals("Landroid/os/Bundle;")) {
                    methods.add(method);
                    continue;
                }
                MutableMethodImplementation body = new MutableMethodImplementation(original);
                var entry = new ImmutableMethodReference(PROBE, "boot", List.of("Landroid/app/Activity;"), "V");
                body.addInstruction(0, new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
                        original.getRegisterCount() - 2, 1, entry));
                methods.add(new ImmutableMethod(method.getDefiningClass(), method.getName(), method.getParameters(),
                        method.getReturnType(), method.getAccessFlags(), method.getAnnotations(),
                        method.getHiddenApiRestrictions(), body));
                changed = true;
                System.out.println("Disposable test entry " + method);
            }
            classes.add(new ImmutableClassDef(cls.getType(), cls.getAccessFlags(), cls.getSuperclass(),
                    cls.getInterfaces(), cls.getSourceFile(), cls.getAnnotations(), cls.getFields(), methods));
        }
        if (!changed) return bytes;
        MemoryDataStore out = new MemoryDataStore();
        DexPool.writeTo(out, new ImmutableDexFile(file.getOpcodes(), classes));
        return out.getData();
    }

    static void put(ZipOutputStream target, String name, byte[] bytes, boolean store) throws IOException {
        ZipEntry next = new ZipEntry(name);
        if (store) {
            CRC32 crc = new CRC32();
            crc.update(bytes);
            next.setMethod(ZipEntry.STORED);
            next.setSize(bytes.length);
            next.setCrc(crc.getValue());
        }
        target.putNextEntry(next);
        target.write(bytes);
        target.closeEntry();
    }

    public static void main(String[] args) throws Exception {
        int count = 0, index = 1;
        try (ZipFile apk = new ZipFile(args[0]); ZipFile probe = new ZipFile(args[1]);
             ZipOutputStream target = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(args[2])))) {
            for (ZipEntry e : Collections.list(apk.entries())) {
                String name = e.getName();
                // The test DEX has new checksums and method indexes. The original ART
                // baseline is optional and its entries no longer describe the test copy.
                if (name.equals("assets/art-profile/baseline.prof") ||
                        name.equals("assets/art-profile/baseline.profm")) continue;
                byte[] original;
                try (InputStream input = apk.getInputStream(e)) { original = input.readAllBytes(); }
                byte[] bytes = original;
                if (name.matches("classes[0-9]*\\.dex")) {
                    bytes = instrument(original);
                    if (bytes != original) count++;
                    if (name.length() > 11) index = Math.max(index, Integer.parseInt(name.substring(7, name.length() - 4)));
                }
                put(target, name, bytes, e.getMethod() == ZipEntry.STORED);
            }
            if (count < 1) throw new IllegalStateException("Missing startup method");
            try (InputStream in = probe.getInputStream(probe.getEntry("classes.dex"))) {
                put(target, "classes" + (index + 1) + ".dex", in.readAllBytes(), true);
            }
        }
    }
}
