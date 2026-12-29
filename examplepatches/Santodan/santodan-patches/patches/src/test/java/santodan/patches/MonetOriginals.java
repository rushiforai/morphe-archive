package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.immutable.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

/**
 * Original Monet classes for the any-version checks. Only 1.1.2 and 1.1.10 originals are still in the
 * workspace. 1.1.1 and 1.0.97 are recovered from retained patched outputs, and every recovered method must
 * match the SHA-256 contract that was reviewed on the true original, so nothing here is taken on trust.
 */
final class MonetOriginals {
    private MonetOriginals() {}
    static List<ClassDef> dex(byte[] bytes) throws IOException {
        return new ArrayList<>(DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(bytes)).getClasses());
    }
    static Map<String,byte[]> dexFiles(Path apk) throws IOException {
        Map<String,byte[]> result = new TreeMap<>();
        try (ZipFile zip = new ZipFile(apk.toFile())) {
            for (var e : Collections.list(zip.entries())) if (e.getName().matches("classes\\d*\\.dex"))
                try (var in = zip.getInputStream(e)) { result.put(e.getName(), in.readAllBytes()); }
        }
        return result;
    }
    static List<ClassDef> apk(Path apk) throws IOException {
        List<ClassDef> result = new ArrayList<>();
        for (byte[] bytes : dexFiles(apk).values()) result.addAll(dex(bytes));
        return result;
    }
    private static Map<String,ClassDef> byType(List<ClassDef> classes) {
        Map<String,ClassDef> result = new LinkedHashMap<>();
        for (ClassDef c : classes) if (result.put(c.getType(), c) != null) throw new AssertionError("Duplicate " + c.getType());
        return result;
    }

    /**
     * The patcher leaves the original classes.dex in place minus the classes it changed. Two bundles that
     * changed different classes therefore restore each other; a class both changed is returned in {@code shared}.
     */
    static List<ClassDef> merge(Path first, Path second, Set<String> shared) throws IOException {
        var a = byType(dex(Files.readAllBytes(first.resolve("classes.dex"))));
        var b = byType(dex(Files.readAllBytes(second.resolve("classes.dex"))));
        b.forEach(a::putIfAbsent);
        for (ClassDef c : dex(Files.readAllBytes(second.resolve("classes2.dex"))))
            if (!c.getType().startsWith("Lsoftware/santodan/") && a.putIfAbsent(c.getType(), c) == null) shared.add(c.getType());
        return new ArrayList<>(a.values());
    }

    /** 1.1.1: only the shared header class was changed by both bundles; its card summary call is undone. */
    static List<ClassDef> recover111(Path catalogBundle, Path cardsBundle) throws IOException {
        Set<String> shared = new TreeSet<>();
        var classes = merge(catalogBundle, cardsBundle, shared);
        if (!shared.equals(Set.of("La/bv3;"))) throw new AssertionError("Unexpected shared classes " + shared);
        for (int n = 0; n < classes.size(); n++) if (shared.contains(classes.get(n).getType())) {
            var copy = new MutableClass(classes.get(n));
            var header = copy.getMethods().stream().filter(m -> m.toString().equals(MonetCatalogChannels111.HEADER)).findFirst().orElseThrow();
            var original = MonetCatalogChannels111.withoutCardSummary(header);
            copy.getMethods().remove(header); copy.getMethods().add(original);
            classes.set(n, copy);
        }
        // Both reviewed contract sets: every hooked or bound method must hash to the original's value.
        MonetCatalogChannels111.validate(classes);
        MonetDisplayedCards111.validate(classes);
        return classes;
    }

    /** 1.0.97: original code items are still present, unreferenced, in the patched APK's classes.dex. */
    static List<ClassDef> recover1097(Path patchedApk) throws IOException {
        Map<String,String> contracts = new HashMap<>(MonetDisplayedCardsPatch.CONTRACTS);
        contracts.putAll(MonetCatalogChannelsPatch.CONTRACTS);
        var files = dexFiles(patchedApk);
        byte[] main = files.get("classes.dex");
        List<ClassDef> classes = new ArrayList<>();
        for (byte[] bytes : files.values()) for (ClassDef c : dex(bytes)) if (!c.getType().startsWith("Lsoftware/santodan/")) classes.add(c);
        Map<String,Method> changed = new HashMap<>();
        for (ClassDef c : classes) for (Method m : c.getMethods()) {
            String expected = contracts.get(m.toString());
            if (expected != null && !expected.equals(NuvioPlaybackButtonsPatch.fingerprint(new MutableMethod(m)))) changed.put(m.toString(), m);
        }
        Map<String,MethodImplementation> found = orphans(main, changed, contracts);
        if (!found.keySet().equals(changed.keySet())) {
            var missing = new TreeSet<>(changed.keySet()); missing.removeAll(found.keySet());
            throw new AssertionError("1.0.97 bodies not recovered: " + missing);
        }
        for (int n = 0; n < classes.size(); n++) {
            ClassDef c = classes.get(n);
            boolean hit = false; for (Method m : c.getMethods()) hit |= found.containsKey(m.toString());
            if (!hit) continue;
            List<Method> methods = new ArrayList<>();
            for (Method m : c.getMethods()) methods.add(!found.containsKey(m.toString()) ? m : new ImmutableMethod(m.getDefiningClass(), m.getName(),
                m.getParameters(), m.getReturnType(), m.getAccessFlags(), m.getAnnotations(), m.getHiddenApiRestrictions(), found.get(m.toString())));
            classes.set(n, new ImmutableClassDef(c.getType(), c.getAccessFlags(), c.getSuperclass(), c.getInterfaces(), c.getSourceFile(),
                c.getAnnotations(), c.getFields(), methods));
        }
        MonetCatalogChannelsPatch.validate(classes);
        MonetDisplayedCardsPatch.validate(classes);
        return classes;
    }

    private static int u4(byte[] b, int o) { return (b[o] & 255) | (b[o+1] & 255) << 8 | (b[o+2] & 255) << 16 | (b[o+3] & 255) << 24; }
    private static int u2(byte[] b, int o) { return (b[o] & 255) | (b[o+1] & 255) << 8; }

    /** Walk the code section and pick, by reviewed SHA-256 only, the original body of each changed method. */
    private static Map<String,MethodImplementation> orphans(byte[] b, Map<String,Method> wanted, Map<String,String> contracts) throws IOException {
        var file = DexBackedDexFile.fromInputStream(null, new ByteArrayInputStream(b));
        Map<String,MethodImplementation> found = new HashMap<>();
        int map = u4(b, 52), count = 0, at = 0;
        for (int n = 0, size = u4(b, map); n < size; n++) if (u2(b, map + 4 + n * 12) == 0x2001) { count = u4(b, map + 8 + n * 12); at = u4(b, map + 12 + n * 12); }
        for (int n = 0; n < count; n++) {
            at = (at + 3) & ~3;
            int registers = u2(b, at), tries = u2(b, at + 6), units = u4(b, at + 12);
            for (var e : wanted.entrySet()) {
                if (found.containsKey(e.getKey()) || registers != e.getValue().getImplementation().getRegisterCount()) continue;
                var code = new DexBackedMethodImplementation(file, null, at) {
                    @Override public Iterable<? extends com.android.tools.smali.dexlib2.iface.debug.DebugItem> getDebugItems() { return List.of(); }
                };
                var body = new ImmutableMethodImplementation(registers, code.getInstructions(), code.getTryBlocks(), List.of());
                Method m = e.getValue();
                var candidate = new ImmutableMethod(m.getDefiningClass(), m.getName(), m.getParameters(), m.getReturnType(), m.getAccessFlags(), Set.of(), Set.of(), body);
                if (contracts.get(e.getKey()).equals(NuvioPlaybackButtonsPatch.fingerprint(new MutableMethod(candidate)))) found.put(e.getKey(), body);
            }
            int end = at + 16 + units * 2;
            if (tries > 0) {
                end = (end + 3) & ~3; end += tries * 8;
                int[] p = {end}; int lists = uleb(b, p);
                for (int l = 0; l < lists; l++) {
                    int handlers = sleb(b, p);
                    for (int h = 0; h < Math.abs(handlers); h++) { uleb(b, p); uleb(b, p); }
                    if (handlers <= 0) uleb(b, p);
                }
                end = p[0];
            }
            at = end;
        }
        return found;
    }
    private static int uleb(byte[] b, int[] p) { int r = 0, s = 0, v; do { v = b[p[0]++]; r |= (v & 127) << s; s += 7; } while ((v & 128) != 0); return r; }
    private static int sleb(byte[] b, int[] p) {
        int r = 0, s = 0, v; do { v = b[p[0]++]; r |= (v & 127) << s; s += 7; } while ((v & 128) != 0);
        return s < 32 && (v & 64) != 0 ? r | -1 << s : r;
    }

    /** Every class and method body of {@code expected} is present and identical in {@code actual}. */
    static void requireSame(List<ClassDef> expected, List<ClassDef> actual) {
        var a = byType(expected); var b = byType(actual);
        if (!a.keySet().equals(b.keySet())) throw new AssertionError("Recovered class set differs");
        for (String type : a.keySet()) {
            Map<String,Method> methods = new HashMap<>(); for (Method m : b.get(type).getMethods()) methods.put(m.toString(), m);
            int count = 0;
            for (Method m : a.get(type).getMethods()) {
                count++; Method other = methods.get(m.toString());
                if (other == null || other.getAccessFlags() != m.getAccessFlags() || (other.getImplementation() == null) != (m.getImplementation() == null)
                    || m.getImplementation() != null && !NuvioPlaybackButtonsPatch.fingerprint(new MutableMethod(m)).equals(NuvioPlaybackButtonsPatch.fingerprint(new MutableMethod(other))))
                    throw new AssertionError("Recovered method differs: " + m);
            }
            if (count != methods.size()) throw new AssertionError("Recovered method set differs: " + type);
        }
    }
}
