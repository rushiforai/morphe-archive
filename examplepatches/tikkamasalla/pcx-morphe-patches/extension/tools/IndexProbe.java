package app.pcx.rev;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;

/** Desktop probe: matches "brand TAB name" lines against the index asset. usage: IndexProbe chick-index.bin corpus.tsv */
public final class IndexProbe {
    public static void main(String[] a) throws Exception {
        long t0 = System.nanoTime();
        RevIndex x = RevIndex.parse(new FileInputStream(a[0]));
        System.out.println("loaded " + x.size() + " in " + (System.nanoTime() - t0) / 1000000 + " ms");
        RevIndex.use(x);
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(a[1]), "UTF-8"));
        String l;
        int n = 0, hit = 0;
        long tot = 0, worst = 0;
        while ((l = br.readLine()) != null) {
            String[] f = l.split("\t");
            if (f.length < 2) continue;
            RevMatch.Prod p = new RevMatch.Prod();
            p.code = "c" + n;
            p.brand = f[0];
            p.name = f[1];
            int v = RevMatch.variantOf(p.name);
            p.variant = v;
            long s = System.nanoTime();
            RevIndex.Hit h = RevIndex.match(p);
            long d = System.nanoTime() - s;
            tot += d;
            worst = Math.max(worst, d);
            n++;
            if (h != null) hit++;
            System.out.println((h == null ? "NONE  " : "HIT   ") + "[" + f[0] + " | " + f[1] + "]" + (h == null ? "" : "  ->  " + String.join(" + ", h.names) + "  " + h.avg + " (" + h.count + ") " + RevIndex.keyOf(h)) + "   " + d / 1000 + "us");
        }
        System.out.println("products " + n + " hits " + hit + " avg " + (tot / Math.max(1, n)) / 1000 + "us worst " + worst / 1000 + "us");
    }
}
