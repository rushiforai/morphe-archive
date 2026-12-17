/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.cast;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.junit.Test;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.ByteRange;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;

public class VirtualMp4Test {
    @Test(timeout = 3_000)
    public void firstSeekReferenceCoversLeadingAudioAndPartialReadsStillPatchTrackIds() throws Exception {
        Track video = Track.create(100, 2);
        Track audio = Track.create(0, 1);
        try (RangeOrigin origin = new RangeOrigin(video.data, audio.data)) {
            VirtualMp4 mp4 = new VirtualMp4(video.stream(origin.url("video"), true),
                    audio.stream(origin.url("audio"), false), "cast", 2.1);
            int mediaStart = (int) mp4.length() - 3 * Track.FRAGMENT_BYTES;
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            mp4.write(output, mediaStart - 56, 56);
            ByteBuffer index = ByteBuffer.wrap(output.toByteArray());
            assertEquals(0, index.getInt(24)); // first_offset
            assertEquals(2 * Track.FRAGMENT_BYTES, index.getInt(32));
            assertEquals(Track.FRAGMENT_BYTES, index.getInt(44));

            output.reset();
            mp4.write(output, mediaStart + 46, 6); // two bytes of audio track ID, then the next moof size
            assertArrayEquals(new byte[]{0, 2, 0, 0, 0, 48}, output.toByteArray());

            output.reset();
            mp4.write(output, mediaStart + index.getInt(32) + 20, 4);
            assertEquals(3, ByteBuffer.wrap(output.toByteArray()).getInt());
        }
    }

    private record Track(byte[] data, int initializationEnd, int indexEnd) {
        private static final int FRAGMENT_BYTES = 48;

        static Track create(int startTime, int count) {
            byte[] ftyp = box("ftyp", bytes("isom"));
            byte[] mvhd = box("mvhd", ByteBuffer.allocate(100).putInt(12, 1_000).array());
            byte[] trak = box("trak", box("tkhd", new byte[16]));
            byte[] mvex = box("mvex", box("trex", new byte[8]));
            byte[] moov = box("moov", mvhd, trak, mvex);
            ByteBuffer references = ByteBuffer.allocate(24 + count * 12)
                    .putInt(0).putInt(3).putInt(1_000).putInt(startTime).putInt(0)
                    .putShort((short) 0).putShort((short) count);
            for (int reference = 0; reference < count; reference++) {
                references.putInt(FRAGMENT_BYTES).putInt(1_000).putInt(0);
            }
            byte[] sidx = box("sidx", references.array());
            ByteBuffer fragment = ByteBuffer.allocate(FRAGMENT_BYTES)
                    .putInt(FRAGMENT_BYTES).put(bytes("moof"))
                    .putInt(16).put(bytes("mfhd")).putInt(0).putInt(10)
                    .putInt(24).put(bytes("traf")).putInt(16).put(bytes("tfhd")).putInt(0).putInt(3);
            int initializationSize = ftyp.length + moov.length;
            int headerSize = initializationSize + sidx.length;
            ByteBuffer track = ByteBuffer.allocate(headerSize + count * FRAGMENT_BYTES)
                    .put(ftyp).put(moov).put(sidx);
            for (int reference = 0; reference < count; reference++) track.put(fragment.array());
            return new Track(track.array(), initializationSize - 1, headerSize - 1);
        }

        CastStreams.Stream stream(String url, boolean video) {
            return new CastStreams.Stream(Format.newBuilder().setUrl(url).setContentLength(data.length)
                    .setMimeType(video ? "video/mp4; codecs=\"avc1\"" : "audio/mp4; codecs=\"mp4a\"")
                    .setInitRange(ByteRange.newBuilder().setEnd(initializationEnd))
                    .setIndexRange(ByteRange.newBuilder().setStart(initializationEnd + 1).setEnd(indexEnd)).build());
        }
    }

    private static byte[] box(String type, byte[]... parts) {
        int length = 8;
        for (byte[] part : parts) length += part.length;
        ByteBuffer box = ByteBuffer.allocate(length).putInt(length).put(bytes(type));
        for (byte[] part : parts) box.put(part);
        return box.array();
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    private static final class RangeOrigin implements AutoCloseable {
        private final ServerSocket listener = new ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"));

        RangeOrigin(byte[] video, byte[] audio) throws IOException {
            Thread server = new Thread(() -> {
                while (!listener.isClosed()) {
                    try (Socket connection = listener.accept()) {
                        connection.setSoTimeout(1_000);
                        BufferedReader input = new BufferedReader(new InputStreamReader(
                                connection.getInputStream(), StandardCharsets.US_ASCII));
                        String request = input.readLine();
                        if (request == null) continue;
                        byte[] data = request.startsWith("GET /video ") ? video : audio;
                        String range = null;
                        for (String line; (line = input.readLine()) != null && !line.isEmpty();) {
                            if (line.toLowerCase(Locale.ROOT).startsWith("range: bytes=")) {
                                range = line.substring("Range: bytes=".length());
                            }
                        }
                        if (range == null) continue;
                        int dash = range.indexOf('-');
                        int start = Integer.parseInt(range.substring(0, dash));
                        int end = Integer.parseInt(range.substring(dash + 1));
                        int size = end - start + 1;
                        connection.getOutputStream().write(bytes("HTTP/1.1 206 Partial Content\r\n"
                                + "Content-Range: bytes " + range + "/" + data.length + "\r\n"
                                + "Content-Length: " + size + "\r\nConnection: close\r\n\r\n"));
                        connection.getOutputStream().write(data, start, size);
                    } catch (IOException error) {
                        if (!listener.isClosed()) throw new AssertionError(error);
                    }
                }
            }, "Cast VirtualMp4 test origin");
            server.setDaemon(true);
            server.start();
        }

        String url(String resource) {
            return "http://127.0.0.1:" + listener.getLocalPort() + '/' + resource;
        }

        @Override
        public void close() throws IOException {
            listener.close();
        }
    }
}
