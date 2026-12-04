import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Read-only R8 rename mapper between two builds of the same app.
 * usage: DexMap <old-dex-dir> <new-dex-dir> <queries.txt>
 * Each query line is an old type (Lg3/q;), method (Lg3/v;->k(Lg3/i2;)Ljava/lang/Object;)
 * or field (Lkotlin/Unit;->a:Lkotlin/Unit;). Output: best new candidate, votes, existence.
 * Types are seeded from identically named non-obfuscated classes; signatures and
 * instruction-aligned references of matched methods vote for renamed types and members.
 */
public class DexMap {
    static Map<String, ClassDef> load(String dir) throws Exception {
        Map<String, ClassDef> out = new HashMap<>();
        try (var files = Files.list(Path.of(dir))) {
            for (Path p : files.filter(f -> f.toString().endsWith(".dex")).sorted().toList()) {
                var dex = DexBackedDexFile.fromInputStream(null, new BufferedInputStream(Files.newInputStream(p)));
                for (ClassDef c : dex.getClasses()) out.putIfAbsent(c.getType(), c);
            }
        }
        return out;
    }
    static Map<String, ClassDef> OLD, NEW;
    static Map<String, String> tmap = new HashMap<>();
    static Map<String, Map<String, Integer>> tvotes = new HashMap<>(), mvotes = new HashMap<>();

    static boolean obf(String t) {
        if (!t.startsWith("L")) return false;
        String s = t.substring(t.lastIndexOf('/') + 1, t.length() - 1);
        if (t.indexOf('/') < 0) s = t.substring(1, t.length() - 1);
        return s.length() <= 3 && !s.contains("$");
    }
    static boolean obfName(String n) { return n.length() <= 3 && !n.startsWith("<"); }
    static String mapType(String t) {
        if (t.startsWith("[")) { String m = mapType(t.substring(1)); return m == null ? null : "[" + m; }
        if (!t.startsWith("L")) return t;
        if (tmap.containsKey(t)) return tmap.get(t);
        if (!obf(t) && NEW.containsKey(t)) return t;
        if (!OLD.containsKey(t) && !obf(t)) return t; // framework type
        return null;
    }
    static void vote(Map<String, Map<String, Integer>> v, String a, String b) {
        v.computeIfAbsent(a, k -> new HashMap<>()).merge(b, 1, Integer::sum);
    }
    static void voteType(String a, String b) {
        while (a.startsWith("[") && b.startsWith("[")) { a = a.substring(1); b = b.substring(1); }
        if (a.startsWith("L") && b.startsWith("L") && (obf(a) || !a.equals(b))) vote(tvotes, a, b);
    }
    static List<Instruction> ins(Method m) {
        List<Instruction> r = new ArrayList<>();
        if (m.getImplementation() != null) for (var i : m.getImplementation().getInstructions()) r.add(i);
        return r;
    }
    static boolean sigCompatible(Method a, Method b) {
        if (a.getParameterTypes().size() != b.getParameterTypes().size()) return false;
        if (((a.getAccessFlags() ^ b.getAccessFlags()) & 8) != 0) return false;
        for (int i = 0; i < a.getParameterTypes().size(); i++) {
            String m = mapType(a.getParameterTypes().get(i).toString());
            String n = b.getParameterTypes().get(i).toString();
            if (m != null ? !m.equals(n) : (a.getParameterTypes().get(i).toString().startsWith("L") != n.startsWith("L"))) return false;
        }
        String m = mapType(a.getReturnType());
        return m != null ? m.equals(b.getReturnType()) : a.getReturnType().charAt(0) == b.getReturnType().charAt(0);
    }
    static void alignMethods(Method a, Method b) {
        for (int i = 0; i < a.getParameterTypes().size(); i++)
            voteType(a.getParameterTypes().get(i).toString(), b.getParameterTypes().get(i).toString());
        voteType(a.getReturnType(), b.getReturnType());
        vote(mvotes, a.toString(), b.toString());
        var x = ins(a); var y = ins(b);
        if (x.size() != y.size() || x.isEmpty()) return;
        for (int i = 0; i < x.size(); i++) if (x.get(i).getOpcode() != y.get(i).getOpcode()) return;
        for (int i = 0; i < x.size(); i++) {
            if (!(x.get(i) instanceof ReferenceInstruction) || !(y.get(i) instanceof ReferenceInstruction)) continue;
            Reference r = ((ReferenceInstruction) x.get(i)).getReference(), s = ((ReferenceInstruction) y.get(i)).getReference();
            if (r instanceof TypeReference && s instanceof TypeReference) voteType(r.toString(), s.toString());
            else if (r instanceof FieldReference f && s instanceof FieldReference g) {
                voteType(f.getDefiningClass(), g.getDefiningClass()); voteType(f.getType(), g.getType());
                vote(mvotes, f.toString(), g.toString());
            } else if (r instanceof MethodReference f && s instanceof MethodReference g) {
                voteType(f.getDefiningClass(), g.getDefiningClass());
                vote(mvotes, f.toString(), g.toString());
                if (f.getParameterTypes().size() == g.getParameterTypes().size())
                    for (int k = 0; k < f.getParameterTypes().size(); k++)
                        voteType(f.getParameterTypes().get(k).toString(), g.getParameterTypes().get(k).toString());
                voteType(f.getReturnType(), g.getReturnType());
            }
        }
    }
    static void round() {
        for (var e : OLD.entrySet()) {
            String nt = mapType(e.getKey());
            if (nt == null || !NEW.containsKey(nt)) continue;
            ClassDef o = e.getValue(), n = NEW.get(nt);
            voteType(o.getType(), n.getType());
            if (o.getSuperclass() != null && n.getSuperclass() != null) voteType(o.getSuperclass(), n.getSuperclass());
            List<Method> nm = new ArrayList<>(); n.getMethods().forEach(nm::add);
            for (Method m : o.getMethods()) {
                List<Method> c = new ArrayList<>();
                for (Method k : nm) {
                    if (!obfName(m.getName()) && !k.getName().equals(m.getName())) continue;
                    if (obfName(m.getName()) && !obfName(k.getName())) continue;
                    if (sigCompatible(m, k)) c.add(k);
                }
                if (c.size() == 1) alignMethods(m, c.get(0));
            }
            List<Field> nf = new ArrayList<>(); n.getFields().forEach(nf::add);
            for (Field f : o.getFields()) {
                List<Field> c = new ArrayList<>();
                String ft = mapType(f.getType());
                for (Field g : nf) {
                    if (((f.getAccessFlags() ^ g.getAccessFlags()) & 8) != 0) continue;
                    if (!obfName(f.getName()) && !g.getName().equals(f.getName())) continue;
                    if (obfName(f.getName()) && ft != null && !ft.equals(g.getType())) continue;
                    if (obfName(f.getName()) && ft == null) continue;
                    c.add(g);
                }
                if (c.size() == 1) { vote(mvotes, f.toString(), c.get(0).toString()); voteType(f.getType(), c.get(0).getType()); }
            }
        }
        for (var e : tvotes.entrySet()) {
            var best = e.getValue().entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow();
            int total = e.getValue().values().stream().mapToInt(Integer::intValue).sum();
            if (best.getValue() * 2 > total && NEW.containsKey(best.getKey())) tmap.put(e.getKey(), best.getKey());
        }
    }
    static boolean exists(String q) {
        if (!q.contains("->")) return NEW.containsKey(q);
        String owner = q.substring(0, q.indexOf("->"));
        ClassDef c = NEW.get(owner);
        if (c == null) return false;
        for (Method m : c.getMethods()) if (m.toString().equals(q)) return true;
        for (Field f : c.getFields()) if (f.toString().equals(q)) return true;
        return false;
    }
    static String top(Map<String, Integer> v) {
        if (v == null) return "-";
        StringBuilder sb = new StringBuilder();
        v.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(3)
            .forEach(e -> sb.append(e.getKey()).append(" x").append(e.getValue()).append(exists(e.getKey()) ? "" : " (MISSING)").append(" | "));
        return sb.toString();
    }
    public static void main(String[] a) throws Exception {
        OLD = load(a[0]); NEW = load(a[1]);
        for (int r = 0; r < 4; r++) { tvotes.clear(); mvotes.clear(); round(); }
        for (String q : Files.readAllLines(Path.of(a[2]))) {
            q = q.trim(); if (q.isEmpty() || q.startsWith("#")) continue;
            boolean same = exists(q);
            if (!q.contains("->")) System.out.println((same ? "SAME  " : "MAP   ") + q + " => " + (tmap.containsKey(q) ? tmap.get(q) : "?") + "   " + top(tvotes.get(q)));
            else System.out.println((same ? "SAME  " : "MAP   ") + q + " => " + top(mvotes.get(q)));
        }
    }
}
