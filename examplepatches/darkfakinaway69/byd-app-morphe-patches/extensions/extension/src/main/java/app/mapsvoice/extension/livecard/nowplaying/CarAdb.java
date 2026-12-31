package app.mapsvoice.extension.livecard.nowplaying;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.util.Arrays;
import java.util.Base64;

/**
 * One command through the head unit's own ADB (127.0.0.1:5555), without a computer: BYD's Android has no screen for
 * notification access. Android asks the driver "Allow USB debugging?" first. Not on the main thread.
 * <p>
 * The key is only kept while it is needed: {@link #forget} once the access is given, so Maps can't use ADB afterwards.
 */
final class CarAdb {
    /** ADB can't be reached: not on (or not a head unit). */
    static final class Unreachable extends IOException {
        Unreachable(Throwable cause) {
            super("ADB isn't on", cause);
        }
    }

    /** The question on the screen was refused, or not answered in time. */
    static final class NotAllowed extends IOException {
        NotAllowed() {
            super("USB debugging wasn't allowed");
        }
    }

    static final int PORT = 5555;
    private static final int CONNECT = word("CNXN"), AUTH = word("AUTH"), OPEN = word("OPEN"), OKAY = word("OKAY"),
            WRITE = word("WRTE"), CLOSE = word("CLSE");
    private static final int TOKEN = 1, SIGNATURE = 2, PUBLIC_KEY = 3;
    private static final int VERSION = 0x01000000, MAX_DATA = 4096, HEADER = 24;
    private static final int CONNECT_MS = 3_000, ANSWER_MS = 10_000, DRIVER_MS = 60_000;
    private static final int KEY_BITS = 2048, KEY_BYTES = KEY_BITS / 8;
    /** What comes before a SHA-1 hash in an RSA signature (PKCS #1); ADB's token takes the hash's place. */
    private static final byte[] SHA1_PREFIX = {0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e, 0x03, 0x02, 0x1a, 0x05,
            0x00, 0x04, 0x14};

    private CarAdb() {
    }

    /** What [command] printed. [keyFile]: where the key is kept until {@link #forget}. */
    static String run(int port, File keyFile, String command) throws Exception {
        try (Socket socket = new Socket()) {
            try {
                socket.connect(new InetSocketAddress("127.0.0.1", port), CONNECT_MS);
            } catch (IOException e) {
                throw new Unreachable(e);
            }
            socket.setSoTimeout(ANSWER_MS);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            OutputStream out = socket.getOutputStream();
            logIn(socket, in, out, keyFile);

            int id = 1;
            send(out, OPEN, id, 0, text("shell:" + command));
            ByteArrayOutputStream printed = new ByteArrayOutputStream();
            while (true) {
                Message m = read(in);
                if (m.to != id) continue;
                if (m.kind == WRITE) {
                    printed.write(m.data);
                    send(out, OKAY, id, m.from, new byte[0]);
                } else if (m.kind == CLOSE) {
                    return new String(printed.toByteArray(), StandardCharsets.UTF_8).trim();
                }
            }
        }
    }

    static void forget(File keyFile) {
        if (keyFile.exists() && !keyFile.delete()) keyFile.deleteOnExit();
    }

    private static void logIn(Socket socket, DataInputStream in, OutputStream out, File keyFile) throws Exception {
        send(out, CONNECT, VERSION, MAX_DATA, text("host::"));
        BigInteger[] key = null;
        boolean asked = false;
        while (true) {
            Message m;
            try {
                m = read(in);
            } catch (SocketTimeoutException | java.io.EOFException e) {
                if (asked) throw new NotAllowed();
                throw new Unreachable(e);
            }
            if (m.kind == CONNECT) break;
            if (m.kind != AUTH || m.from != TOKEN) throw new IOException("unexpected answer from ADB");
            if (key == null) {   // a key the car may know already
                key = key(keyFile);
                send(out, AUTH, SIGNATURE, 0, sign(key, m.data));
            } else if (!asked) {   // it doesn't: Android asks the driver
                asked = true;
                socket.setSoTimeout(DRIVER_MS);
                send(out, AUTH, PUBLIC_KEY, 0, text(publicKey(key[0]) + " maps@byd"));
            } else {
                throw new NotAllowed();
            }
        }
        socket.setSoTimeout(ANSWER_MS);
    }

    // Messages: six numbers (kind, two arguments, size, sum of the bytes, kind inverted), then the data.

    private static final class Message {
        int kind, from, to;
        byte[] data;
    }

    private static Message read(DataInputStream in) throws IOException {
        byte[] header = new byte[HEADER];
        in.readFully(header);
        ByteBuffer numbers = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
        Message m = new Message();
        m.kind = numbers.getInt();
        m.from = numbers.getInt();
        m.to = numbers.getInt();
        int size = numbers.getInt();
        if (size < 0 || size > 1 << 20) throw new IOException("not ADB");
        m.data = new byte[size];
        in.readFully(m.data);
        return m;
    }

    private static void send(OutputStream out, int kind, int first, int second, byte[] data) throws IOException {
        int sum = 0;
        for (byte b : data) sum += b & 0xFF;
        ByteBuffer message = ByteBuffer.allocate(HEADER + data.length).order(ByteOrder.LITTLE_ENDIAN);
        message.putInt(kind).putInt(first).putInt(second).putInt(data.length).putInt(sum).putInt(~kind).put(data);
        out.write(message.array());
        out.flush();
    }

    private static int word(String name) {
        return ByteBuffer.wrap(name.getBytes(StandardCharsets.US_ASCII)).order(ByteOrder.LITTLE_ENDIAN).getInt();
    }

    /** ADB's texts end with a zero. */
    private static byte[] text(String s) {
        return (s + "\0").getBytes(StandardCharsets.UTF_8);
    }

    // The key: {modulus, private exponent}, kept as two lines of text.

    private static synchronized BigInteger[] key(File file) throws Exception {
        if (file.isFile()) {
            try {
                String[] lines = new String(Files.readAllBytes(file.toPath()), StandardCharsets.US_ASCII).split("\n");
                BigInteger[] saved = {new BigInteger(lines[0], 16), new BigInteger(lines[1], 16)};
                if (saved[0].bitLength() == KEY_BITS) return saved;
            } catch (RuntimeException unreadable) {
                // Made anew below.
            }
        }
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(new java.security.spec.RSAKeyGenParameterSpec(KEY_BITS,
                java.security.spec.RSAKeyGenParameterSpec.F4));
        KeyPair pair = generator.generateKeyPair();
        RSAPrivateKey made = (RSAPrivateKey) pair.getPrivate();
        BigInteger[] key = {made.getModulus(), made.getPrivateExponent()};
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write((key[0].toString(16) + "\n" + key[1].toString(16) + "\n").getBytes(StandardCharsets.US_ASCII));
        }
        return key;
    }

    /** 00 01 FF … FF 00, the SHA-1 prefix, the token; to the power of the private exponent. */
    static byte[] sign(BigInteger[] key, byte[] token) {
        byte[] block = new byte[KEY_BYTES];
        Arrays.fill(block, (byte) 0xFF);
        block[0] = 0;
        block[1] = 1;
        int at = KEY_BYTES - token.length - SHA1_PREFIX.length;
        block[at - 1] = 0;
        System.arraycopy(SHA1_PREFIX, 0, block, at, SHA1_PREFIX.length);
        System.arraycopy(token, 0, block, KEY_BYTES - token.length, token.length);
        byte[] signature = littleEndian(new BigInteger(1, block).modPow(key[1], key[0]));
        for (int i = 0, j = KEY_BYTES - 1; i < j; i++, j--) {
            byte b = signature[i];
            signature[i] = signature[j];
            signature[j] = b;
        }
        return signature;
    }

    /** Android's own form of a public key: words, -1 / modulus mod 2^32, modulus, 2^4096 mod modulus, exponent. */
    static String publicKey(BigInteger modulus) {
        BigInteger word = BigInteger.ONE.shiftLeft(32);
        ByteBuffer key = ByteBuffer.allocate(4 + 4 + KEY_BYTES + KEY_BYTES + 4).order(ByteOrder.LITTLE_ENDIAN);
        key.putInt(KEY_BYTES / 4);
        key.putInt(modulus.modInverse(word).negate().mod(word).intValue());
        key.put(littleEndian(modulus));
        key.put(littleEndian(BigInteger.ONE.shiftLeft(2 * KEY_BITS).mod(modulus)));
        key.putInt(java.security.spec.RSAKeyGenParameterSpec.F4.intValue());
        return Base64.getEncoder().encodeToString(key.array());
    }

    private static byte[] littleEndian(BigInteger number) {
        byte[] big = number.toByteArray(), little = new byte[KEY_BYTES];
        for (int i = 0; i < KEY_BYTES && i < big.length; i++) little[i] = big[big.length - 1 - i];
        return little;
    }
}
