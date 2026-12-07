// Recovers the 32-byte TABLE used by the InstaPrime asset cipher and decrypts roboto_core_N.ttf.
//
// Cipher (as documented in reference/.../instaprimecorev8.kt, not yet trusted for V8.1):
//   asset = XOR( LE32(dex_size) || zlib(dex), KS(index, pos) )
//   h     = fmix32((index * 0x9e3779b9) ^ pos)
//   KS    = ((pos * 0x25) ^ h ^ (h >> 8) ^ TABLE[pos & 31]) & 0xFF
//
// Known plaintext: pos 4 and 5 are the zlib header (0x78, FLG), so TABLE[4] and TABLE[5] are
// determined by the ciphertext. The table is searched as a 32-byte window in libprimemods.so and
// every candidate is validated by a full inflate that must yield a DEX file.
//
// Usage: java scripts/decrypt.java <core_N.ttf> <libprimemods.so> <index> [out.dex]
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.Inflater;

public class decrypt {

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

    static byte[] xor(byte[] core, int index, byte[] table, int len) {
        byte[] out = new byte[len];
        for (int p = 0; p < len; p++) {
            int ks = (a(index, p) ^ (table[p & 31] & 0xFF)) & 0xFF;
            out[p] = (byte) ((core[p] & 0xFF) ^ ks);
        }
        return out;
    }

    static boolean quickCheck(byte[] core, int index, byte[] table) {
        byte[] head = xor(core, index, table, 256);
        Inflater inf = new Inflater();
        try {
            inf.setInput(head, 4, head.length - 4);
            byte[] buf = new byte[64];
            int n = inf.inflate(buf);
            return n >= 16;
        } catch (Exception e) {
            return false;
        } finally {
            inf.end();
        }
    }

    static byte[] fullDecrypt(byte[] core, int index, byte[] table) throws Exception {
        byte[] plain = xor(core, index, table, core.length);
        int dexSize = (plain[0] & 0xFF) | (plain[1] & 0xFF) << 8 | (plain[2] & 0xFF) << 16 | (plain[3] & 0xFF) << 24;
        Inflater inf = new Inflater();
        inf.setInput(plain, 4, plain.length - 4);
        byte[] out = new byte[dexSize > 0 && dexSize < 64 * 1024 * 1024 ? dexSize : 64 * 1024 * 1024];
        int total = 0;
        while (!inf.finished() && total < out.length) {
            int n = inf.inflate(out, total, out.length - total);
            if (n == 0 && (inf.needsInput() || inf.needsDictionary())) break;
            total += n;
        }
        inf.end();
        byte[] dex = new byte[total];
        System.arraycopy(out, 0, dex, 0, total);
        return dex;
    }

    public static void main(String[] args) throws Exception {
        byte[] core = Files.readAllBytes(Path.of(args[0]));
        byte[] so = Files.readAllBytes(Path.of(args[1]));
        int index = Integer.parseInt(args[2]);
        int pos4 = core[4] & 0xFF;
        int pos5 = core[5] & 0xFF;
        int[] flgs = {0x01, 0x5E, 0x9C, 0xDA};

        int t4 = (pos4 ^ 0x78 ^ a(index, 4)) & 0xFF;
        int candidates = 0;
        int hits = 0;
        for (int o = 0; o + 32 <= so.length; o++) {
            if ((so[o + 4] & 0xFF) != t4) continue;
            int t5ok = -1;
            for (int f : flgs) {
                if (((pos5 ^ f ^ a(index, 5)) & 0xFF) == (so[o + 5] & 0xFF)) { t5ok = f; break; }
            }
            if (t5ok < 0) continue;
            candidates++;
            byte[] table = new byte[32];
            System.arraycopy(so, o, table, 0, 32);
            if (!quickCheck(core, index, table)) continue;
            byte[] dex;
            try {
                dex = fullDecrypt(core, index, table);
            } catch (Exception e) {
                continue;
            }
            if (dex.length > 8 && dex[0] == 'd' && dex[1] == 'e' && dex[2] == 'x' && dex[3] == '\n') {
                hits++;
                StringBuilder hex = new StringBuilder();
                for (byte b : table) hex.append(String.format("%02x", b & 0xFF));
                System.out.println("HIT offset=0x" + Integer.toHexString(o) + " table=" + hex + " dexBytes=" + dex.length);
                if (args.length > 3) Files.write(Path.of(args[3]), dex);
            }
        }
        System.out.println("candidates(after pos4/pos5)=" + candidates + " hits=" + hits);
    }
}
