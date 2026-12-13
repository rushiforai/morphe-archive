/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Lists the app's methods whose code differs between an original APK (or .apkm, using its base.apk) and a patched APK,
 * one "Lclass;->name(params)return" per line. Classes added by patches (app/morphe/...) are ignored.
 *
 * Usage: java -cp dexlib2.jar:guava.jar DexDiff.java original.apk|apkm patched.apk
 */
public class DexDiff {
    public static void main(String[] args) throws Exception {
        Map<String, String> before = methods(new File(args[0]));
        Map<String, String> after = methods(new File(args[1]));
        TreeSet<String> changed = new TreeSet<>();
        for (Map.Entry<String, String> e : before.entrySet()) {
            String now = after.get(e.getKey());
            if (now != null && !now.equals(e.getValue())) changed.add(e.getKey());
        }
        for (String m : changed) System.out.println(m);
    }

    private static Map<String, String> methods(File file) throws Exception {
        Map<String, String> out = new HashMap<>();
        try (ZipFile zip = new ZipFile(file)) {
            ZipEntry base = zip.getEntry("base.apk");
            if (base != null) {
                File tmp = File.createTempFile("dexdiff-base-", ".apk");
                tmp.deleteOnExit();
                try (InputStream in = zip.getInputStream(base)) {
                    java.nio.file.Files.copy(in, tmp.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                return methods(tmp);
            }
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (!entry.getName().matches("classes\\d*\\.dex")) continue;
                byte[] bytes;
                try (InputStream in = zip.getInputStream(entry)) {
                    bytes = in.readAllBytes();
                }
                DexBackedDexFile dex = DexBackedDexFile.fromInputStream(
                    Opcodes.getDefault(), new BufferedInputStream(new ByteArrayInputStream(bytes)));
                for (ClassDef cls : dex.getClasses()) {
                    if (cls.getType().startsWith("Lapp/morphe/")) continue;
                    for (Method m : cls.getMethods()) {
                        String key = cls.getType() + "->" + m.getName() + "(" + String.join("", m.getParameterTypes())
                            + ")" + m.getReturnType();
                        out.put(key, code(m.getImplementation()));
                    }
                }
            }
        }
        return out;
    }

    /** The method's code as opcodes, references and literals; register numbers and dex indexes are left out. */
    private static String code(MethodImplementation impl) {
        if (impl == null) return "";
        StringBuilder sb = new StringBuilder();
        for (Instruction insn : impl.getInstructions()) {
            sb.append(insn.getOpcode().name);
            if (insn instanceof ReferenceInstruction) sb.append(' ').append(((ReferenceInstruction) insn).getReference());
            if (insn instanceof WideLiteralInstruction) sb.append(' ').append(((WideLiteralInstruction) insn).getWideLiteral());
            else if (insn instanceof NarrowLiteralInstruction) sb.append(' ').append(((NarrowLiteralInstruction) insn).getNarrowLiteral());
            sb.append('\n');
        }
        return sb.toString();
    }
}
