// Derives the 32-byte TABLE of the InstaPrime asset cipher from a known pair:
//   encrypted asset (roboto_core_N.ttf) and its decrypted dex (core_N.dex, pulled from code_cache).
// Assumes asset = XOR( LE32(dex_size) || zlib(dex, 9), KS(index, pos) ), see decrypt.java.
// The zlib stream is rebuilt with Deflater(9). If the length matches the asset, the table is
// checked for consistency across every key-stream residue class.
//
// Usage: java scripts/derive_table.java <core_N.ttf> <core_N.dex> <index>
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.Deflater;

public class derive_table {

    static int fmix32(int h) {
        h ^= h >>> 16;
        h *= 0x85ebca6b;
        h ^= h >>> 13;
        h *= 0xc2b2ae35;
        h ^= h >>> 16;
        return h;
    }

    static int a(int index, int pos) {
        int h = fmix32((int) ((long) index * 0x9e3779b9L) ^ pos);
        return ((pos * 0x25) ^ h ^ (h >> 8)) & 0xFF;
    }

    public static void main(String[] args) throws Exception {
        byte[] asset = Files.readAllBytes(Path.of(args[0]));
        byte[] dex = Files.readAllBytes(Path.of(args[1]));
        int index = Integer.parseInt(args[2]);

        Deflater def = new Deflater(9);
        def.setInput(dex);
        def.finish();
        byte[] buf = new byte[dex.length + 1024];
        int zlen = 0;
        while (!def.finished()) {
            zlen += def.deflate(buf, zlen, buf.length - zlen);
        }
        def.end();

        int plainLen = Math.min(asset.length, 4 + zlen);
        System.out.println("asset=" + asset.length + " plain(LE32+zlib)=" + (4 + zlen) + " common=" + plainLen);

        byte[] plain = new byte[plainLen];
        plain[0] = (byte) dex.length;
        plain[1] = (byte) (dex.length >>> 8);
        plain[2] = (byte) (dex.length >>> 16);
        plain[3] = (byte) (dex.length >>> 24);
        System.arraycopy(buf, 0, plain, 4, zlen);

        int[][] votes = new int[32][256];
        for (int p = 0; p < plainLen; p++) {
            int ks = (asset[p] & 0xFF) ^ (plain[p] & 0xFF);
            int t = (ks ^ a(index, p)) & 0xFF;
            votes[p & 31][t]++;
        }

        StringBuilder hex = new StringBuilder();
        int bad = 0;
        for (int r = 0; r < 32; r++) {
            int best = 0;
            int total = 0;
            for (int v = 0; v < 256; v++) {
                total += votes[r][v];
                if (votes[r][v] > votes[r][best]) best = v;
            }
            if (votes[r][best] != total) bad++;
            hex.append(String.format("%02x", best));
        }
        System.out.println("TABLE=" + hex);
        System.out.println("residues_inconsistent=" + bad + " of 32");
    }
}
