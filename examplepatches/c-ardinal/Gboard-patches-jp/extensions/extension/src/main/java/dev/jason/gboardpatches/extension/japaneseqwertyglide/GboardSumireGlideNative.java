package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import android.content.Context;
import android.os.Build;
import android.util.Base64;
import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;

/**
 * sumire-glide JNI engine (third_party/sumire-glide, Apache-2.0) embedded in the extension.
 * The library and both models are materialized from {@link GboardSumireGlidePayload}.
 */
final class GboardSumireGlideNative implements GboardRomajiGlideBackend {
    private static final String PAYLOAD_DIR = "sumire-glide";
    private static final int TOP_K = 5;

    private final long handle;

    private GboardSumireGlideNative(long handle) {
        this.handle = handle;
    }

    /** Loads the library and models; slow (gunzip and model parse), so call it off the main thread. */
    static GboardSumireGlideNative create(Context context) throws IOException {
        if (GboardSumireGlidePayload.LIBRARY.length == 0) {
            throw new UnsatisfiedLinkError("sumire-glide library is not bundled in this build");
        }
        if (!supportsAbi()) {
            throw new UnsatisfiedLinkError("sumire-glide only supports " + GboardSumireGlidePayload.ABI);
        }
        System.load(materializeLibrary(context).getAbsolutePath());
        byte[] model = verified(inflate(GboardSumireGlidePayload.MODEL),
                GboardSumireGlidePayload.MODEL_SHA256);
        byte[] languageModel = verified(inflate(GboardSumireGlidePayload.LANGUAGE_MODEL),
                GboardSumireGlidePayload.LANGUAGE_MODEL_SHA256);
        long handle = nativeCreate(model, languageModel);
        if (handle == 0) {
            throw new IllegalStateException("sumire-glide rejected the bundled models");
        }
        Log.i(GboardJapaneseRomajiGlide.TAG, "sumire: engine ready");
        return new GboardSumireGlideNative(handle);
    }

    @Override
    public void setLayout(float[] coords, byte[] mask) {
        nativeSetLayout(handle, coords, mask);
    }

    @Override
    public List<GboardRomajiReading> decode(float[] packedPoints) {
        List<GboardRomajiReading> readings = new ArrayList<GboardRomajiReading>();
        String[] rows = nativeDecode(handle, packedPoints, TOP_K);
        if (rows == null) {
            return readings;
        }
        for (String row : rows) {
            GboardRomajiReading reading = parse(row);
            if (reading != null) {
                readings.add(reading);
            }
        }
        return readings;
    }

    /** Parses a JNI row "hiragana\tscore"; a missing or malformed score becomes 0. */
    static GboardRomajiReading parse(String row) {
        if (row == null) {
            return null;
        }
        int tab = row.indexOf('\t');
        String text = tab >= 0 ? row.substring(0, tab) : row;
        if (text.isEmpty()) {
            return null;
        }
        double score = 0;
        if (tab >= 0) {
            try {
                score = Double.parseDouble(row.substring(tab + 1).trim());
            } catch (NumberFormatException ignored) {
                score = 0;
            }
        }
        return new GboardRomajiReading(text, score);
    }

    private static boolean supportsAbi() {
        String[] abis = Build.SUPPORTED_ABIS;
        if (abis == null) {
            return false;
        }
        for (String abi : abis) {
            if (GboardSumireGlidePayload.ABI.equals(abi)) {
                return true;
            }
        }
        return false;
    }

    /** Writes the library once per content hash; Android 17 refuses writable System.load files. */
    private static File materializeLibrary(Context context) throws IOException {
        File directory = new File(context.getDir(PAYLOAD_DIR, Context.MODE_PRIVATE),
                GboardSumireGlidePayload.ABI);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Failed to create " + directory);
        }
        File target = new File(directory, GboardSumireGlidePayload.LIBRARY_NAME);
        if (target.isFile() && GboardSumireGlidePayload.LIBRARY_SHA256.equals(sha256(readAll(target)))) {
            return readOnly(target);
        }
        byte[] bytes = verified(inflate(GboardSumireGlidePayload.LIBRARY),
                GboardSumireGlidePayload.LIBRARY_SHA256);
        File temp = new File(directory, GboardSumireGlidePayload.LIBRARY_NAME + ".tmp");
        replaceable(temp);
        FileOutputStream output = new FileOutputStream(temp, false);
        try {
            output.write(bytes);
        } finally {
            output.close();
        }
        replaceable(target);
        if (!temp.renameTo(target)) {
            throw new IOException("Failed to finalize " + target);
        }
        return readOnly(target);
    }

    private static File readOnly(File file) throws IOException {
        if (file.canWrite() && !file.setReadOnly()) {
            throw new IOException("Failed to mark " + file + " read-only");
        }
        return file;
    }

    private static void replaceable(File file) throws IOException {
        if (file.exists() && (!file.setWritable(true) || !file.delete())) {
            throw new IOException("Failed to replace " + file);
        }
    }

    static byte[] inflate(String[] chunks) throws IOException {
        StringBuilder base64 = new StringBuilder();
        for (String chunk : chunks) {
            base64.append(chunk);
        }
        byte[] compressed = Base64.decode(base64.toString(), Base64.DEFAULT);
        GZIPInputStream input = new GZIPInputStream(new ByteArrayInputStream(compressed));
        try {
            return readStream(input);
        } finally {
            input.close();
        }
    }

    private static byte[] verified(byte[] bytes, String expectedSha256) {
        if (!expectedSha256.equals(sha256(bytes))) {
            throw new IllegalStateException("sumire-glide payload checksum mismatch");
        }
        return bytes;
    }

    private static byte[] readAll(File file) throws IOException {
        FileInputStream input = new FileInputStream(file);
        try {
            return readStream(input);
        } finally {
            input.close();
        }
    }

    private static byte[] readStream(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[64 * 1024];
        int read;
        while ((read = input.read(buffer)) > 0) {
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    static String sha256(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder builder = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                builder.append(String.format("%02x", value & 0xff));
            }
            return builder.toString();
        } catch (Exception failure) {
            return "";
        }
    }

    private static native long nativeCreate(byte[] model, byte[] languageModel);

    private static native void nativeSetLayout(long handle, float[] coords, byte[] mask);

    private static native String[] nativeDecode(long handle, float[] packedPoints, int topK);
}
