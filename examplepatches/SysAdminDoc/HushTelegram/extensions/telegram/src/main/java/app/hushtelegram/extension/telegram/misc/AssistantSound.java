/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The sound of one voice message or round video on its way to the person's own AI service, for Read as
 * text with that switch on. A voice message goes as the Opus file it is. Of anything else only the
 * sound goes, as WAV, so the picture of a round video never leaves the phone. The file's name and
 * place stay behind too.
 */
final class AssistantSound {
    /** The most that goes in one request. Services take 25 MB, which is hours of a voice message. */
    static final int MAX = 24 * 1024 * 1024;
    private static final int WAV_HEADER = 44;
    private static final byte[] OGG = "OggS".getBytes(StandardCharsets.US_ASCII);

    /** Writes bytes out, the same ones every time. */
    interface Writer {
        void to(OutputStream out) throws IOException;
    }

    private final String name;
    private final String type;
    private final long length;
    private final Writer bytes;

    private AssistantSound(String name, String type, long length, Writer bytes) {
        this.name = name;
        this.type = type;
        this.length = length;
        this.bytes = bytes;
    }

    /** The sound of [file], or null when there's none in it. Reads and decodes, so it runs on a worker thread. */
    @Nullable
    static AssistantSound of(File file, AtomicBoolean stopped) throws IOException {
        if (ogg(file)) {
            long size = file.length();
            if (size > MAX) throw new AssistantClient.Failed(AssistantClient.Why.TOO_BIG, 0);
            return new AssistantSound("voice.ogg", "audio/ogg", size, out -> copy(file, size, out));
        }
        ByteArrayOutputStream pcm = new ByteArrayOutputStream();
        boolean[] full = {false};
        long samples = VoiceDecoder.decode(file, (data, count) -> {
            full[0] = pcm.size() + count > MAX - WAV_HEADER;
            if (!full[0]) pcm.write(data, 0, count);
            return !full[0];
        }, stopped);
        if (full[0]) throw new AssistantClient.Failed(AssistantClient.Why.TOO_BIG, 0);
        if (samples <= 0) return null;
        return new AssistantSound("voice.wav", "audio/wav", WAV_HEADER + pcm.size(), out -> {
            out.write(wavHeader(pcm.size()));
            pcm.writeTo(out);
        });
    }

    private static boolean ogg(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            for (byte each : OGG) if (in.read() != each) return false;
            return true;
        }
    }

    /** Exactly [size] bytes, which is what the request has said it holds. */
    private static void copy(File file, long size, OutputStream out) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[16 * 1024];
            for (long left = size; left > 0; ) {
                int n = in.read(buffer, 0, (int) Math.min(buffer.length, left));
                if (n < 0) throw new EOFException("the file got shorter");
                out.write(buffer, 0, n);
                left -= n;
            }
        }
    }

    private static byte[] wavHeader(int size) {
        return ByteBuffer.allocate(WAV_HEADER).order(ByteOrder.LITTLE_ENDIAN)
                .put(ascii("RIFF")).putInt(WAV_HEADER - 8 + size).put(ascii("WAVE"))
                .put(ascii("fmt ")).putInt(16).putShort((short) 1).putShort((short) 1)
                .putInt(VoicePcm.RATE).putInt(VoicePcm.RATE * 2).putShort((short) 2).putShort((short) 16)
                .put(ascii("data")).putInt(size).array();
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    /** The form a transcription request sends: which model, what kind of answer, and the sound. */
    static final class Form {
        final String type;
        final long length;
        private final byte[] before;
        private final byte[] after;
        private final AssistantSound sound;

        Form(String model, AssistantSound sound) {
            String boundary = UUID.randomUUID().toString();
            this.sound = sound;
            type = "multipart/form-data; boundary=" + boundary;
            // A line break in the model's name would end its part of the form early.
            before = (part(boundary, "model") + "\r\n\r\n" + model.replaceAll("[\r\n]+", " ") + "\r\n"
                    + part(boundary, "response_format") + "\r\n\r\njson\r\n"
                    + part(boundary, "file") + "; filename=\"" + sound.name + "\"\r\nContent-Type: " + sound.type + "\r\n\r\n")
                    .getBytes(StandardCharsets.UTF_8);
            after = ascii("\r\n--" + boundary + "--\r\n");
            length = before.length + sound.length + after.length;
        }

        private static String part(String boundary, String field) {
            return "--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + field + "\"";
        }

        void write(OutputStream out) throws IOException {
            out.write(before);
            sound.bytes.to(out);
            out.write(after);
        }
    }
}
