package app.morphe.extension.shared.patches.toolkit;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.CRC32;

public final class ExportStampTest {
    private static int checks;
    private static final String TEXT = "morphe-test source=abc";

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    private static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] p : parts) out.write(p, 0, p.length);
        return out.toByteArray();
    }

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static byte[] be32(long v) {
        return bytes((int) (v >>> 24), (int) (v >>> 16), (int) (v >>> 8), (int) v);
    }

    private static byte[] le32(long v) {
        return bytes((int) v, (int) (v >>> 8), (int) (v >>> 16), (int) (v >>> 24));
    }

    private static byte[] stamped(File dir, String name, byte[] original) throws IOException {
        File file = new File(dir, name);
        Files.write(file.toPath(), original);
        check(ExportStamp.stampFile(file, TEXT), name + " must be stampable");
        check(!new File(file.getPath() + ".stamp").exists(), name + " must leave no temporary file");
        return Files.readAllBytes(file.toPath());
    }

    private static boolean startsWith(byte[] whole, byte[] prefix) {
        return whole.length >= prefix.length && Arrays.equals(Arrays.copyOf(whole, prefix.length), prefix);
    }

    private static byte[] tail(byte[] whole, int from) {
        return Arrays.copyOfRange(whole, from, whole.length);
    }

    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("morphe-stamp-test").toFile();
        try {
            byte[] jpeg = bytes(0xFF, 0xD8, 0xFF, 0xE0, 0x00, 0x04, 0x4A, 0x46, 0xFF, 0xD9);
            byte[] jpegOut = stamped(dir, "a.jpg", jpeg);
            byte[] com = ExportStamp.jpegComment(TEXT);
            check(startsWith(jpegOut, concat(bytes(0xFF, 0xD8), com)) && com[0] == (byte) 0xFF && com[1] == (byte) 0xFE,
                    "JPEG gets a COM segment straight after SOI");
            check(Arrays.equals(tail(jpegOut, 2 + com.length), tail(jpeg, 2)), "JPEG scan data is untouched");
            check(((com[2] & 0xFF) << 8 | (com[3] & 0xFF)) == TEXT.length() + 2, "JPEG COM length covers its own two bytes");

            byte[] ihdr = concat(be32(13), ascii("IHDR"), new byte[13], be32(0));
            byte[] iend = concat(be32(0), ascii("IEND"), be32(0xAE426082L));
            byte[] png = concat(bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A), ihdr, iend);
            byte[] pngOut = stamped(dir, "a.png", png);
            byte[] text = ExportStamp.pngText(TEXT);
            check(Arrays.equals(Arrays.copyOf(pngOut, 33), Arrays.copyOf(png, 33)), "PNG signature and IHDR are untouched");
            check(Arrays.equals(Arrays.copyOfRange(pngOut, 33, 33 + text.length), text), "PNG tEXt chunk follows IHDR");
            check(Arrays.equals(tail(pngOut, 33 + text.length), tail(png, 33)), "PNG chunks after IHDR are untouched");
            CRC32 crc = new CRC32();
            crc.update(text, 4, text.length - 8);
            check(((text[text.length - 4] & 0xFFL) << 24 | (text[text.length - 3] & 0xFFL) << 16
                            | (text[text.length - 2] & 0xFFL) << 8 | (text[text.length - 1] & 0xFFL)) == crc.getValue(),
                    "PNG tEXt chunk has a valid CRC");

            byte[] gif = concat(ascii("GIF89a"), bytes(1, 0, 1, 0, 0, 0, 0), bytes(0x3B));
            byte[] gifOut = stamped(dir, "a.gif", gif);
            byte[] gifComment = ExportStamp.gifComment(TEXT);
            check(Arrays.equals(Arrays.copyOf(gifOut, gif.length - 1), Arrays.copyOf(gif, gif.length - 1)),
                    "GIF body is untouched");
            check(Arrays.equals(Arrays.copyOfRange(gifOut, gif.length - 1, gif.length - 1 + gifComment.length), gifComment)
                            && gifOut[gifOut.length - 1] == 0x3B,
                    "GIF comment goes before the trailer, which stays last");

            byte[] webpBody = concat(ascii("WEBP"), ascii("VP8L"), le32(4), bytes(1, 2, 3, 4));
            byte[] webp = concat(ascii("RIFF"), le32(webpBody.length), webpBody);
            byte[] webpOut = stamped(dir, "a.webp", webp);
            byte[] chunk = ExportStamp.webpChunk(TEXT);
            check(Arrays.equals(tail(webpOut, webp.length), chunk) && chunk.length % 2 == 0,
                    "WebP chunk is appended and padded to an even length");
            check(Arrays.equals(Arrays.copyOfRange(webpOut, 4, 8), le32(webpOut.length - 8)),
                    "WebP RIFF size covers the added chunk");
            check(Arrays.equals(Arrays.copyOfRange(webpOut, 8, webp.length), Arrays.copyOfRange(webp, 8, webp.length)),
                    "WebP existing chunks are untouched");

            byte[] mp4 = concat(be32(16), ascii("ftyp"), ascii("isom"), be32(0));
            byte[] mp4Out = stamped(dir, "a.mp4", mp4);
            byte[] free = ExportStamp.isoFreeBox(TEXT);
            check(Arrays.equals(tail(mp4Out, mp4.length), free) && Arrays.equals(Arrays.copyOf(mp4Out, mp4.length), mp4),
                    "ISO media gets a free box appended");
            check(Arrays.equals(Arrays.copyOf(free, 4), be32(free.length)) && free[4] == 'f' && free[5] == 'r',
                    "The free box size covers the whole box");

            File bmp = new File(dir, "a.bmp");
            byte[] bmpBytes = concat(ascii("BM"), new byte[30]);
            Files.write(bmp.toPath(), bmpBytes);
            check(!ExportStamp.stampFile(bmp, TEXT) && Arrays.equals(Files.readAllBytes(bmp.toPath()), bmpBytes),
                    "An unsupported format is reported and left untouched");

            File badPng = new File(dir, "bad.png");
            byte[] badBytes = concat(bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A), new byte[40]);
            Files.write(badPng.toPath(), badBytes);
            boolean threw = false;
            try {
                ExportStamp.stampFile(badPng, TEXT);
            } catch (IOException expected) {
                threw = true;
            }
            check(threw && Arrays.equals(Files.readAllBytes(badPng.toPath()), badBytes),
                    "A PNG without IHDR fails and keeps its original bytes");

            File jpgFile = new File(dir, "a.jpg");
            long once = jpgFile.length();
            ExportStamp.stampFile(jpgFile, TEXT);
            check(jpgFile.length() > once, "Stamping twice stamps twice");

        } finally {
            for (File f : dir.listFiles()) f.delete();
            dir.delete();
        }
        System.out.println("Passed " + checks + " export stamp checks.");
    }
}
