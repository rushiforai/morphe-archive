import app.morphe.patcher.dex.DexReadWrite;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import java.io.File;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Host-only boundary probe for the pinned Morphe writer; never modifies its APK input.
 * Uses real classes from two APK shards; no filler methods, dummy classes or patch code. */
public final class AppliedDexRollover {
    static final int METHOD_LIMIT = 1 << 16;

    static void require(boolean ok, String reason) {
        if (!ok) throw new IllegalStateException(reason);
    }

    static Set<String> types(DexBackedDexFile dex) {
        Set<String> out = new HashSet<>();
        for (ClassDef c : dex.getClasses()) require(out.add(c.getType()), "duplicate descriptor");
        return out;
    }

    static void probe(ZipFile apk, List<ZipEntry> entries, int sourceIndex) throws Exception {
        var source = read(apk, entries.get(sourceIndex));
        Set<String> expected = types(source);
        Set<MethodReference> existing = new HashSet<>(source.getMethodSection());
        require(existing.size() == METHOD_LIMIT, "fixture not exactly at the boundary");

        ClassDef donor = null;
        search: for (int offset = 1; offset < entries.size(); offset++) {
            var other = read(apk, entries.get((sourceIndex + offset) % entries.size()));
            for (ClassDef c : other.getClasses()) {
                require(!expected.contains(c.getType()), "duplicate descriptor across shards");
                for (var m : c.getMethods()) {
                    if (!existing.contains(m)) {
                        donor = c;
                        break search;
                    }
                }
            }
        }
        require(donor != null, "no independent donor with a new method ID");

        List<ClassDef> batch = new ArrayList<>(source.getClasses());
        batch.add(donor);
        // Always supply a NEW private child. Morphe recursively clears its output directory.
        Path tmp = Files.createTempDirectory("nicoid-rollover-");
        try {
            var outputs = DexReadWrite.INSTANCE.writeMultiDexFile$morphe_patcher(
                    tmp.resolve("output").toFile(), batch, source.getOpcodes(), 1, null, null);
            require(outputs.size() == 2, "expected one full shard and one rollover shard");
            var first = new DexBackedDexFile(null, ByteBuffer.wrap(Files.readAllBytes(outputs.get(0).toPath())));
            var second = new DexBackedDexFile(null, ByteBuffer.wrap(Files.readAllBytes(outputs.get(1).toPath())));
            require(types(first).equals(expected) && existing.equals(new HashSet<>(first.getMethodSection())),
                    "first shard lost a descriptor/method or changed its method table");
            require(types(second).equals(Set.of(donor.getType())), "overflowing class was not retried");
            Set<MethodReference> moved = new HashSet<>(second.getMethodSection());
            require(moved.size() <= METHOD_LIMIT && !existing.containsAll(moved), "no new method IDs in rollover");
            for (var m : donor.getMethods()) require(moved.contains(m), "missing donor method");
            System.out.printf("PASS: %s %d types / %d method IDs retained; %d real donor type / %d IDs in next shard%n",
                    entries.get(sourceIndex).getName(), expected.size(), existing.size(), types(second).size(), moved.size());
        } finally {
            try (var paths = Files.walk(tmp)) {
                for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
            }
        }
    }

    static DexBackedDexFile read(ZipFile apk, ZipEntry e) throws Exception {
        try (InputStream in = apk.getInputStream(e)) {
            return new DexBackedDexFile(null, ByteBuffer.wrap(in.readAllBytes()));
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("expected a trusted, already verified applied APK");
        try (var apk = new ZipFile(new File(args[0]))) {
            List<ZipEntry> dex = new ArrayList<>();
            var it = apk.entries();
            while (it.hasMoreElements()) {
                var e = it.nextElement();
                if (e.getName().matches("classes(?:[2-9]|[1-9][0-9]+)?[.]dex")) dex.add(e);
            }
            require(!dex.isEmpty(), "no root DEX files in APK");
            int full = -1;
            for (int i = 0; i < dex.size(); i++) {
                var d = read(apk, dex.get(i));
                int refs = d.getMethodSection().size();
                require(refs <= METHOD_LIMIT, "invalid method ID count");
                System.out.printf("%s: %d method IDs, %d free, %d types defined%n", dex.get(i).getName(), refs,
                        METHOD_LIMIT - refs, d.getClasses().size());
                if (refs == METHOD_LIMIT && full < 0) full = i;
            }
            if (full < 0) {
                System.out.println("NOT EXERCISED: no exactly-full method table; use the pinned boundary fixture");
                System.exit(3); // No boundary exercise must never be counted as a passing check.
                return;
            }
            probe(apk, dex, full);
        }
    }
}
