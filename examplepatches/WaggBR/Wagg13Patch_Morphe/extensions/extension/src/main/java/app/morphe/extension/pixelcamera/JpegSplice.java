// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.JpegSplice.java
package app.morphe.extension.pixelcamera;

import java.io.ByteArrayOutputStream;

/**
 * Sostituisce solo l'immagine principale di un JPEG, tenendo tutto il resto dell'originale:
 * EXIF, XMP (anche quello esteso con i dati HDR+ e il Motion Photo), MPF, e in coda la gain map Ultra HDR e il
 * video del Motion Photo. Gli offset MPF delle immagini secondarie vengono spostati della differenza di lunghezza.
 */
final class JpegSplice {
    private JpegSplice() {}

    /** Restituisce il nuovo file, o null se l'originale non si lascia analizzare (si userà la copia semplice). */
    static byte[] splice(byte[] original, byte[] encoded) {
        int headerEnd = headersEnd(original);
        int primaryEnd = primaryEnd(original, headerEnd);
        int bodyStart = headersEnd(encoded);
        if (headerEnd < 0 || primaryEnd < 0 || bodyStart < 0) return null;

        ByteArrayOutputStream out = new ByteArrayOutputStream(original.length + encoded.length);
        out.write(original, 0, headerEnd);                       // SOI + APPn/COM dell'originale
        out.write(encoded, bodyStart, encoded.length - bodyStart); // tabelle, dati e EOI nuovi
        int newPrimaryEnd = out.size();
        out.write(original, primaryEnd, original.length - primaryEnd); // gain map, video Motion Photo, ...
        byte[] result = out.toByteArray();

        fixMpf(result, headerEnd, newPrimaryEnd, newPrimaryEnd - primaryEnd);
        return result;
    }

    /** Fine dei segmenti iniziali (SOI, APP0..APP15, COM): da lì comincia l'immagine vera e propria. */
    private static int headersEnd(byte[] b) {
        if (b.length < 4 || (b[0] & 0xff) != 0xFF || (b[1] & 0xff) != 0xD8) return -1;
        int p = 2;
        while (p + 4 <= b.length) {
            if ((b[p] & 0xff) != 0xFF) return -1;
            int m = b[p + 1] & 0xff;
            boolean app = m >= 0xE0 && m <= 0xEF;
            if (!app && m != 0xFE) return p;
            int len = ((b[p + 2] & 0xff) << 8) | (b[p + 3] & 0xff);
            p += 2 + len;
        }
        return -1;
    }

    /** Posizione subito dopo l'EOI dell'immagine principale. */
    private static int primaryEnd(byte[] b, int from) {
        int p = from;
        while (p + 4 <= b.length) {
            if ((b[p] & 0xff) != 0xFF) return -1;
            int m = b[p + 1] & 0xff;
            if (m == 0xD9) return p + 2;
            if (m == 0x01 || (m >= 0xD0 && m <= 0xD7)) { p += 2; continue; }
            int len = ((b[p + 2] & 0xff) << 8) | (b[p + 3] & 0xff);
            p += 2 + len;
            if (m == 0xDA) {
                // Dati compressi: fino al prossimo marcatore che non sia FF00 o un RST.
                while (p + 1 < b.length) {
                    if ((b[p] & 0xff) == 0xFF) {
                        int n = b[p + 1] & 0xff;
                        if (n != 0x00 && !(n >= 0xD0 && n <= 0xD7)) break;
                    }
                    p++;
                }
            }
        }
        return -1;
    }

    /** Aggiorna dimensione dell'immagine principale e offset delle secondarie nella tabella MPF (APP2 "MPF\0"). */
    private static void fixMpf(byte[] b, int headerEnd, int newPrimarySize, int delta) {
        int p = 2;
        while (p + 4 <= headerEnd) {
            int m = b[p + 1] & 0xff;
            int len = ((b[p + 2] & 0xff) << 8) | (b[p + 3] & 0xff);
            if (m == 0xE2 && len > 8 && b[p + 4] == 'M' && b[p + 5] == 'P' && b[p + 6] == 'F' && b[p + 7] == 0) {
                int tiff = p + 8;
                boolean le = b[tiff] == 'I';
                int ifd = tiff + u32(b, tiff + 4, le);
                int count = u16(b, ifd, le);
                for (int i = 0; i < count; i++) {
                    int e = ifd + 2 + i * 12;
                    if (u16(b, e, le) != 0xB002) continue;
                    int n = u32(b, e + 4, le);       // byte della tabella (16 per immagine)
                    int off = tiff + u32(b, e + 8, le);
                    for (int k = 0; k + 16 <= n; k += 16) {
                        int entry = off + k;
                        if (k == 0) {
                            put32(b, entry + 4, newPrimarySize, le);
                        } else {
                            int o = u32(b, entry + 8, le);
                            if (o != 0) put32(b, entry + 8, o + delta, le);
                        }
                    }
                }
                return;
            }
            p += 2 + len;
        }
    }

    private static int u16(byte[] b, int p, boolean le) {
        return le ? (b[p] & 0xff) | ((b[p + 1] & 0xff) << 8) : ((b[p] & 0xff) << 8) | (b[p + 1] & 0xff);
    }

    private static int u32(byte[] b, int p, boolean le) {
        return le ? (b[p] & 0xff) | ((b[p + 1] & 0xff) << 8) | ((b[p + 2] & 0xff) << 16) | ((b[p + 3] & 0xff) << 24)
                : ((b[p] & 0xff) << 24) | ((b[p + 1] & 0xff) << 16) | ((b[p + 2] & 0xff) << 8) | (b[p + 3] & 0xff);
    }

    private static void put32(byte[] b, int p, int v, boolean le) {
        if (le) {
            b[p] = (byte) v; b[p + 1] = (byte) (v >> 8); b[p + 2] = (byte) (v >> 16); b[p + 3] = (byte) (v >> 24);
        } else {
            b[p] = (byte) (v >> 24); b[p + 1] = (byte) (v >> 16); b[p + 2] = (byte) (v >> 8); b[p + 3] = (byte) v;
        }
    }
}
