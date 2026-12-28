package dev.coloros17.gboard.extension.settings;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/** Versioned, authenticated, bounded archive. No Android dependencies or device keys. */
final class ClipArchive {
    static final int MAGIC = 0x41514301;
    private static final int MAX_BYTES = 12 * 1024 * 1024;
    private static final int MAX_ITEMS = 2000;

    static final class Item {
        final String text;
        final boolean pinned;
        final long time;

        Item(String text, boolean pinned, long time) throws IOException {
            if (text == null || text.isEmpty() || text.length() > 100000 || time <= 0)
                throw new IOException();
            this.text = text;
            this.pinned = pinned;
            this.time = time;
        }
    }

    private static Cipher cipher(int mode, char[] password, byte[] salt, byte[] nonce) throws Exception {
        byte[] key = derive(password, salt);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
            return cipher;
        } finally {
            Arrays.fill(key, (byte) 0);
        }
    }

    static byte[] derive(char[] password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    static void write(OutputStream stream, List<Item> items, char[] password) throws Exception {
        if (items.isEmpty()) throw new IOException();
        byte[] plain = encode(items);
        byte[] salt = new byte[16], nonce = new byte[12];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);
        random.nextBytes(nonce);
        byte[] encrypted = cipher(Cipher.ENCRYPT_MODE, password, salt, nonce).doFinal(plain);
        Arrays.fill(plain, (byte) 0);
        DataOutputStream out = new DataOutputStream(stream);
        out.writeInt(MAGIC);
        out.write(salt);
        out.write(nonce);
        out.writeInt(encrypted.length);
        out.write(encrypted);
        out.flush();
    }

    static byte[] encode(List<Item> items) throws IOException {
        if (items.size() > MAX_ITEMS) throw new IOException();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream body = new DataOutputStream(bytes);
        body.writeInt(items.size());
        for (Item item : items) {
            byte[] value = item.text.getBytes(StandardCharsets.UTF_8);
            body.writeBoolean(item.pinned);
            body.writeLong(item.time);
            body.writeInt(value.length);
            body.write(value);
            if (bytes.size() > MAX_BYTES) throw new IOException();
        }
        return bytes.toByteArray();
    }

    static List<Item> read(InputStream stream, char[] password) throws Exception {
        DataInputStream in = new DataInputStream(stream);
        if (in.readInt() != MAGIC) throw new IOException();
        byte[] salt = new byte[16], nonce = new byte[12];
        in.readFully(salt);
        in.readFully(nonce);
        int size = in.readInt();
        if (size < 20 || size > MAX_BYTES + 16) throw new IOException();
        byte[] encrypted = new byte[size];
        in.readFully(encrypted);
        if (in.read() != -1) throw new IOException();
        byte[] plain = cipher(Cipher.DECRYPT_MODE, password, salt, nonce).doFinal(encrypted);
        return decode(plain);
    }

    static List<Item> decode(byte[] plain) throws IOException {
        try (DataInputStream body = new DataInputStream(new ByteArrayInputStream(plain))) {
            int count = body.readInt();
            if (count < 0 || count > MAX_ITEMS) throw new IOException();
            List<Item> items = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                boolean pinned = body.readBoolean();
                long time = body.readLong();
                int length = body.readInt();
                if (length <= 0 || length > 400000 || length > body.available()) throw new IOException();
                byte[] value = new byte[length];
                body.readFully(value);
                items.add(new Item(new String(value, StandardCharsets.UTF_8), pinned, time));
            }
            if (body.available() != 0) throw new IOException();
            return items;
        } finally {
            Arrays.fill(plain, (byte) 0);
        }
    }
}
