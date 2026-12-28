package dev.coloros17.gboard.extension.settings;

import android.content.Context;
import android.graphics.BitmapFactory;
import java.io.*;
import java.nio.ByteBuffer;
import java.security.*;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.*;

/** V3 uses a file checksum for accidental corruption. V2 stays readable with its original password. */
final class AutoArchive {
    static final int MAGIC = 0x41514302;
    private static final int IMAGE = 2 << 20, TOTAL = 256 << 20;
    private static final String NAME = "[0-9a-f]{32}\\.png";
    static final int PORTABLE = 0x41514303;

    private static byte[] read(DataInputStream in, int n) throws IOException {
        byte[] data = new byte[n];
        in.readFully(data);
        return data;
    }

    private static Cipher cipher(int mode, byte[] key, byte[] id, int index, byte[] iv) throws Exception {
        Cipher aes = Cipher.getInstance("AES/GCM/NoPadding");
        aes.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        aes.updateAAD(ByteBuffer.allocate(20).put(id).putInt(index).array());
        return aes;
    }

    private static void put(DataOutputStream out, byte[] plain) throws IOException {
        out.writeInt(plain.length);
        out.write(plain);
    }

    private static DataInputStream get(DataInputStream in, byte[] key, byte[] id, int index) throws Exception {
        int n = in.readInt();
        if (n < (key == null ? 8 : 20) || n > (index == 0 ? 12 << 20 : IMAGE) + 64) throw new IOException();
        byte[] data = key == null ? read(in, n) : cipher(Cipher.DECRYPT_MODE, key, id, index, read(in, 12)).doFinal(read(in, n));
        return new DataInputStream(new ByteArrayInputStream(data));
    }

    static File directory(Context c) {
        return new File(c.getNoBackupFilesDir(), "aqua-stickers");
    }

    static File[] images(Context c) throws IOException {
        File dir = directory(c);
        if (!dir.exists()) return new File[0];
        File[] files = dir.listFiles(f -> f.getName().matches(NAME) && f.isFile());
        if (files == null || files.length > 2000) throw new IOException();
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        return files;
    }

    static void write(OutputStream stream, List<ClipArchive.Item> clips,
                      File[] files) throws Exception {
        MessageDigest hash = MessageDigest.getInstance("SHA-256");
        DataOutputStream out = new DataOutputStream(new DigestOutputStream(stream, hash));
        out.writeInt(PORTABLE);
        byte[] text = ClipArchive.encode(clips);
        put(out, ByteBuffer.allocate(4 + text.length).putInt(files.length).put(text).array());
        Arrays.fill(text, (byte) 0);
        int total = 0;
        for (File file : files) {
            long n = file.length();
            if (n < 1 || n > IMAGE || (total += (int)n) > TOTAL) throw new IOException();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            new DataOutputStream(bytes).writeUTF(file.getName());
            try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
                bytes.write(read(in, (int)n));
                if (in.read() != -1) throw new IOException();
            }
            put(out, bytes.toByteArray());
        }
        out.flush();
        stream.write(hash.digest());
        stream.flush();
    }

    static int restore(Context c, DataInputStream in, char[] password) throws Exception {
        MessageDigest hash = MessageDigest.getInstance("SHA-256");
        DataInputStream raw = in;
        in = new DataInputStream(new DigestInputStream(raw, hash));
        int version = in.readInt();
        byte[] id = null, key = null;
        if (version == MAGIC && password != null) {
            byte[] salt = read(in, 16);
            id = read(in, 16);
            key = ClipArchive.derive(password, salt);
        } else if (version != PORTABLE || password != null) {
            throw new IOException();
        }
        Map<File,File> pending = new LinkedHashMap<>();
        try {
            DataInputStream header = get(in, key, id, 0);
            int count = header.readInt();
            if (count < 0 || count > 2000) throw new IOException();
            List<ClipArchive.Item> clips = ClipArchive.decode(read(header, header.available()));
            int total = 0;
            for (int i = 1; i <= count; i++) {
                DataInputStream body = get(in, key, id, i);
                String name = body.readUTF();
                if (!name.matches(NAME) || body.available() > IMAGE || (total += body.available()) > TOTAL)
                    throw new IOException();
                byte[] png = read(body, body.available());
                BitmapFactory.Options opt = new BitmapFactory.Options();
                opt.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(png, 0, png.length, opt);
                if (!"image/png".equals(opt.outMimeType) || opt.outWidth <= 0 || opt.outWidth > 512 ||
                        opt.outHeight <= 0 || opt.outHeight > 512) throw new IOException();
                File dir = directory(c);
                if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException();
                File target = new File(dir, name);
                if (pending.containsKey(target)) throw new IOException();
                File tmp = File.createTempFile("restore", ".tmp", dir);
                pending.put(target, tmp);
                try (FileOutputStream out = new FileOutputStream(tmp)) { out.write(png); }
            }
            if (version == PORTABLE && !MessageDigest.isEqual(hash.digest(), read(raw, 32)))
                throw new IOException();
            if (raw.read() != -1) throw new IOException();
            int added = ClipboardBackup.merge(c, clips);
            for (Map.Entry<File,File> e : pending.entrySet()) {
                if (e.getKey().exists()) continue;
                if (!e.getValue().renameTo(e.getKey())) throw new IOException();
                added++;
            }
            if (count > 0) AutoBackup.changed(c, 2);
            return added;
        } finally {
            if (key != null) Arrays.fill(key, (byte) 0);
            for (File tmp : pending.values()) tmp.delete();
        }
    }
}
