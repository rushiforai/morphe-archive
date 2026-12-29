package santodan.patches;

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Runs the version-free SWT import and Reddit guest resolvers on real app versions. Args: swt|guest, then label=path. */
public final class VerifyAnyVersionNames {
    public static void main(String[] args) throws Exception {
        for (String arg : Arrays.copyOfRange(args, 1, args.length)) {
            String label = arg.substring(0, arg.indexOf('='));
            Map<String, ClassDef> all = load(new File(arg.substring(arg.indexOf('=') + 1)));
            if (args[0].equals("swt")) swt(label, all); else guest(label, all);
        }
    }

    private static void swt(String label, Map<String, ClassDef> all) {
        String names = WeightTrackerImportPatch.resolve(new ArrayList<>(all.values()));
        Map<String, String> reviewed = Map.of("4.3.1", "io.realm.f,o0,j,e,a,g0,N0,e,b", "4.0.0", "io.realm.f,q0,i,e,a,j0,K0,e,b");
        require(names.equals(reviewed.get(label)), label + " resolved " + names);
        List<ClassDef> withoutRealm = new ArrayList<>(all.values());
        withoutRealm.removeIf(c -> c.getType().equals("Lio/realm/f;"));
        rejects(() -> WeightTrackerImportPatch.resolve(withoutRealm));
        System.out.println("PASS: Simple Weight Tracker " + label + " any-version names " + names);
    }

    private static void guest(String label, Map<String, ClassDef> all) {
        RedditGuestModePatch.Resolved resolved = RedditGuestModePatch.resolve(all);
        String[] names = resolved.names.split(",");
        require(names.length == 7, "Incomplete names " + resolved.names);
        // The pinned patch reads the same component through another accessor on 2026.37.0; both are native.
        if (label.equals("2026.52.0")) require(resolved.names.equals("zbc,a,w,tre0,u0,b5,D"), resolved.names);
        if (label.equals("2026.37.0")) require(resolved.names.equals("dvb,a,p,us70,Z,g5,x"), resolved.names);
        int pinnedHook = -1;
        if (label.equals("2026.52.0") || label.equals("2026.37.0")) {
            require(resolved.picker.equals(RedditGuestModePatch.CREDENTIAL_PICKER), resolved.picker);
            MutableMethod pinned = RedditGuestModePatch.findConstructor(new MutableClass(all.get(RedditGuestModePatch.VIEW_MODEL)), label);
            RedditGuestModePatch.hookGuestCallback(pinned, label);
            pinnedHook = schedule(pinned);
            require(pinnedHook > 0, "Pinned hook missing");
        }
        MutableClass viewModel = new MutableClass(all.get(RedditGuestModePatch.VIEW_MODEL));
        RedditGuestModePatch.hookConstructor(viewModel);
        MutableMethod constructor = viewModel.getMethods().stream().filter(m -> m.getName().equals("<init>")).findFirst().orElseThrow();
        List<Instruction> code = RedditContentFilterPatch.instructions(constructor);
        int hook = schedule(constructor);
        require(hook > 0 && code.get(hook - 1).getOpcode().name.startsWith("iput"), "Hook does not follow the last field write");
        // The any-version hook may follow later field writes, but nothing else may run in between.
        if (pinnedHook >= 0) for (Instruction between : code.subList(pinnedHook, hook))
            require(between.getOpcode().name.startsWith("iput") || between.getOpcode().name.startsWith("move"),
                "Hook moved past " + between.getOpcode().name);
        rejects(() -> RedditGuestModePatch.hookConstructor(viewModel));
        RedditGuestModePatch.suppressCredentialPicker(new MutableClass(all.get(resolved.picker)));
        Map<String, ClassDef> broken = new HashMap<>(all);
        broken.remove("Lcom/reddit/session/ui/SessionChangeActivity;");
        rejects(() -> RedditGuestModePatch.resolve(broken));
        System.out.println("PASS: Reddit " + label + " any-version guest names " + resolved.names);
    }

    private static int schedule(MutableMethod method) {
        List<Instruction> code = RedditContentFilterPatch.instructions(method);
        for (int i = 0; i < code.size(); i++) if (code.get(i) instanceof ReferenceInstruction
            && String.valueOf(((ReferenceInstruction) code.get(i)).getReference()).startsWith(RedditGuestModePatch.EXTENSION)) return i;
        return -1;
    }

    private static Map<String, ClassDef> load(File source) throws IOException {
        Map<String, ClassDef> all = new HashMap<>();
        if (source.isDirectory()) {
            File[] files = source.listFiles((d, n) -> n.matches("classes\\d*\\.dex"));
            Arrays.sort(files);
            for (File file : files) try (InputStream in = new BufferedInputStream(new FileInputStream(file))) { add(all, in); }
        } else try (ZipFile bundle = new ZipFile(source)) {
            for (ZipEntry entry : Collections.list(bundle.entries())) if (entry.getName().endsWith(".apk"))
                try (ZipInputStream apk = new ZipInputStream(new BufferedInputStream(bundle.getInputStream(entry)))) {
                    for (ZipEntry e; (e = apk.getNextEntry()) != null; ) if (e.getName().matches("classes\\d*\\.dex"))
                        add(all, new BufferedInputStream(new ByteArrayInputStream(apk.readAllBytes())));
                }
        }
        require(!all.isEmpty(), "No DEX in " + source);
        return all;
    }
    private static void add(Map<String, ClassDef> all, InputStream in) throws IOException {
        for (ClassDef c : DexBackedDexFile.fromInputStream(null, in).getClasses()) all.putIfAbsent(c.getType(), c);
    }
    private static void rejects(Runnable action) {
        try { action.run(); } catch (IllegalStateException expected) { return; }
        throw new AssertionError("Unsupported bytecode was accepted");
    }
    private static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
