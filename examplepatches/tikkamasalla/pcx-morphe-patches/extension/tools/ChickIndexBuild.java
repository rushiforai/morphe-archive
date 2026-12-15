package app.pcx.rev;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.zip.Deflater;
import java.util.zip.GZIPOutputStream;

/**
 * Host-side builder of the star index asset (see RevIndex). Input: TSV "name TAB slug TAB avg*10 TAB count" (test18/py/export_tsv.py), output:
 * the gzip index. The word keys are made with the app's own RevMatch.tokens, so the app finds exactly what it was built with.
 * usage: java -cp classes app.pcx.rev.ChickIndexBuild items.tsv chick-index.bin
 */
public final class ChickIndexBuild {
    public static void main(String[] a) throws Exception {
        ByteArrayOutputStream data = new ByteArrayOutputStream(8 << 20);
        TreeMap<String, ArrayList<Integer>> keys = new TreeMap<>();
        // brand-like first words: the word starts at least a quarter of the names it occurs in ("oreo" yes, "pizza" no); only such words may stand for a brand the
        // candidate's name does not spell out (RevIndex: OREO filed under Christie)
        java.util.HashMap<String, int[]> first = new java.util.HashMap<>();
        int n = 0, derived = 0, brand = 0;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(a[0]), StandardCharsets.UTF_8))) {
            String l;
            while ((l = br.readLine()) != null) {
                String[] f = l.split("\t");
                if (f.length != 4) continue;
                String name = f[0].trim();
                if (name.isEmpty()) continue;
                boolean same = RevIndex.slugify(name).equals(f[1]);
                if (same) derived++;
                data.write((name + "\t" + (same ? "" : f[1]) + "\t" + f[2] + "\t" + f[3] + "\n").getBytes(StandardCharsets.UTF_8));
                List<String> t = RevMatch.tokens(name, true);
                for (int i = 0; i < t.size(); i++) {
                    if (t.indexOf(t.get(i)) != i) continue;
                    int[] c = first.get(t.get(i));
                    if (c == null) first.put(t.get(i), c = new int[2]);
                    c[1]++;
                    if (i == 0) c[0]++;
                }
                for (int i = 0; i < Math.min(3, t.size()); i++) {
                    ArrayList<Integer> ids = keys.get(t.get(i));
                    if (ids == null) keys.put(t.get(i), ids = new ArrayList<>());
                    if (ids.isEmpty() || ids.get(ids.size() - 1) != n) ids.add(n);
                }
                n++;
            }
        }
        byte[] d = data.toByteArray();
        try (OutputStream fo = new FileOutputStream(a[1]);
             GZIPOutputStream gz = new GZIPOutputStream(fo, 65536) {{ def.setLevel(Deflater.BEST_COMPRESSION); }};
             Writer w = new OutputStreamWriter(gz, StandardCharsets.UTF_8)) {
            w.write("PCXIDX1\t" + n + "\t" + keys.size() + "\t" + d.length + "\n");
            w.flush();
            gz.write(d);
            for (java.util.Map.Entry<String, ArrayList<Integer>> e : keys.entrySet()) {
                StringBuilder sb = new StringBuilder(e.getKey()).append('\t');
                ArrayList<Integer> ids = e.getValue();
                for (int i = 0; i < ids.size(); i++) sb.append(i == 0 ? "" : ";").append(ids.get(i));
                int[] c = first.get(e.getKey());
                if (c != null && c[0] >= 3 && c[0] * 4 >= c[1]) {
                    sb.append("\tb");
                    brand++;
                }
                w.write(sb.append('\n').toString());
            }
            w.flush();
        }
        System.out.println("entries " + n + " keys " + keys.size() + " data bytes " + d.length + " brand words " + brand + " slugs derived " + derived + " -> " + new java.io.File(a[1]).length() + " bytes gz");
    }
}
