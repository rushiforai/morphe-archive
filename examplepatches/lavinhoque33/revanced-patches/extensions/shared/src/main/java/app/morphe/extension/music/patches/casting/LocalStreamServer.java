/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import static app.morphe.extension.music.patches.casting.PcmConverter.OUTPUT_BITS_PER_SAMPLE;
import static app.morphe.extension.music.patches.casting.PcmConverter.OUTPUT_BYTES_PER_FRAME;
import static app.morphe.extension.music.patches.casting.PcmConverter.OUTPUT_BYTES_PER_SECOND;
import static app.morphe.extension.music.patches.casting.PcmConverter.OUTPUT_CHANNELS;
import static app.morphe.extension.music.patches.casting.PcmConverter.OUTPUT_SAMPLE_RATE;
import static app.morphe.extension.shared.cast.LocalHttpServer.STATUS_NOT_FOUND;
import static app.morphe.extension.shared.cast.LocalHttpServer.STATUS_OK;
import static app.morphe.extension.shared.cast.LocalHttpServer.writeHead;

import android.os.Process;
import android.os.SystemClock;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import app.morphe.extension.shared.cast.LocalHttpServer;
import app.morphe.extension.shared.utils.Logger;

/** Serves each connection an endless WAV file starting with a burst from the recent PCM history. */
final class LocalStreamServer {
    private static final String STREAM_PREFIX = "live-";
    private static final String STREAM_SUFFIX = ".wav";
    private static final String COVER_PATH = "cover.jpg";
    private static final String CORS = "Access-Control-Allow-Origin: *";
    private static final String NO_CACHE = "Cache-Control: no-cache, no-store";
    private static final int BURST_BYTES = OUTPUT_BYTES_PER_SECOND;
    private static final int HISTORY_SECONDS = 15;
    private static final int HISTORY_BYTES = HISTORY_SECONDS * OUTPUT_BYTES_PER_SECOND;
    private static final long PLAY_FROM_MARK_MILLIS = 5000;
    private static final long SILENCE_AFTER_MILLIS = 1500;
    private static final long CHUNK_MILLIS = 20;
    private static final long FLUSH_INTERVAL_MILLIS = 250;
    private static final byte[] SILENCE = new byte[OUTPUT_BYTES_PER_SECOND * (int) CHUNK_MILLIS / 1000];
    private static final byte[] START_MARK = new byte[0];
    private static final byte[] WAV_HEADER = wavHeader();
    private static final int QUEUE_CHUNKS = 512;
    private static final int CLIENT_IDLE_SECONDS = 30;
    private static final int SEND_BUFFER_BYTES = 512 * 1024;
    private static final int OUTPUT_BUFFER_BYTES = 64 * 1024;

    @Nullable
    private static volatile LocalStreamServer current;

    private final InetAddress speaker;
    private final LocalHttpServer server;
    private final String streamUrlPrefix;
    private final Thread pump;
    /** PCM interleaved with ordered seek marks and load checkpoints. */
    private final ArrayDeque<Object> liveQueue = new ArrayDeque<>();
    @Nullable
    private volatile Load load;
    /** Also guards client membership, so a client gets each chunk from the burst or the live queue, not both. */
    private final ArrayDeque<byte[]> history = new ArrayDeque<>();
    @GuardedBy("history")
    private final Set<Client> clients = new LinkedHashSet<>();
    @GuardedBy("history")
    private long historyStart;
    @GuardedBy("history")
    private long streamEnd;
    @GuardedBy("history")
    private long markPosition;
    @GuardedBy("history")
    private long playFromMarkUntil;
    @GuardedBy("history")
    private int playFromMarkMaxBytes;
    @Nullable
    private volatile byte[] coverArt;

    static final class Load {
        final long sequence;
        final String path;
        final String url;
        final AtomicLong lastDelivery = new AtomicLong(-1);
        // PCM queued before this checkpoint may be played as a burst but does not prove fresh delivery.
        volatile long checkpoint = Long.MAX_VALUE;
        @Nullable
        volatile Client latestClient;

        Load(String urlPrefix, long sequence) {
            this.sequence = sequence;
            path = STREAM_PREFIX + sequence + STREAM_SUFFIX;
            url = urlPrefix + sequence + STREAM_SUFFIX;
        }
    }

    static final class Client {
        final ArrayBlockingQueue<byte[]> queue = new ArrayBlockingQueue<>(QUEUE_CHUNKS);
        final Load load;
        final Socket socket;
        final OutputStream output;
        volatile long sentBytes;
        long position;
        boolean freshPcmBuffered;
        long lastFlush;

        Client(Load load, Socket socket, OutputStream output) {
            this.load = load;
            this.socket = socket;
            this.output = output;
        }

        void write(byte[] audio, int offset, int length) throws IOException {
            output.write(audio, offset, length);
            sentBytes += length;
        }

        void writePcm(byte[] chunk, int offset) throws IOException {
            int length = chunk.length - offset;
            write(chunk, offset, length);
            position += length;
            freshPcmBuffered |= chunk != SILENCE && position > load.checkpoint;
        }

        void flush() throws IOException {
            output.flush();
            lastFlush = SystemClock.elapsedRealtime();
            if (freshPcmBuffered) {
                load.lastDelivery.accumulateAndGet(lastFlush, Math::max);
                freshPcmBuffered = false;
            }
        }
    }

    private record Burst(List<byte[]> chunks, int skip, int silenceBytes, long start) {
    }

    private LocalStreamServer(InetAddress speaker) throws IOException {
        this.speaker = speaker;
        // A separate speaker app can retrieve cover art using the unguessable URL, but not live PCM.
        server = new LocalHttpServer(speaker, null, "rvx-casting-stream", this::handle);
        streamUrlPrefix = server.getUrl(STREAM_PREFIX);
        pump = new Thread(this::pumpLoop, "rvx-casting-pump");
        pump.setDaemon(true);
        pump.start();
    }

    static synchronized void start(String speakerIp) throws IOException {
        stop();
        current = new LocalStreamServer(InetAddress.getByName(speakerIp));
    }

    static synchronized void stop() {
        LocalStreamServer stream = current;
        if (stream == null) {
            return;
        }
        current = null;
        stream.pump.interrupt();
        try {
            stream.server.close();
        } catch (IOException ex) {
            Logger.printInfo(() -> "Could not close the stream server", ex);
        }
    }

    @Nullable
    private static Load currentLoad() {
        LocalStreamServer stream = current;
        return stream == null ? null : stream.load;
    }

    static boolean hasClients() {
        Load load = currentLoad();
        return load != null && load.latestClient != null;
    }

    static boolean hasDeliveredPcm() {
        return lastPcmDeliveryMillis() >= 0;
    }

    /** When fresh PCM last flushed for the current load, in elapsed realtime, or -1 before any such flush. */
    static long lastPcmDeliveryMillis() {
        Load load = currentLoad();
        return load == null ? -1 : load.lastDelivery.get();
    }

    /** Starts a delivery checkpoint and returns the only WAV URL accepted for new requests. */
    @Nullable
    static String beginLoad() {
        LocalStreamServer stream = current;
        if (stream == null) {
            return null;
        }
        synchronized (stream.liveQueue) {
            Load previous = stream.load;
            if (previous != null) {
                stream.liveQueue.remove(previous);
            }
            Load next = new Load(stream.streamUrlPrefix, previous == null ? 1 : previous.sequence + 1);
            stream.enqueue(next);
            stream.load = next;
            return next.url;
        }
    }

    @Nullable
    static String getStreamUrl() {
        Load load = currentLoad();
        return load == null ? null : load.url;
    }

    /** An older URL of the same server still belongs to us while the receiver processes a replacement load. */
    static boolean ownsStreamUrl(String url) {
        LocalStreamServer stream = current;
        Load load = stream == null ? null : stream.load;
        if (load == null) {
            return false;
        }
        if (load.url.equals(url)) {
            return true;
        }
        int start = stream.streamUrlPrefix.length();
        int end = url.length() - STREAM_SUFFIX.length();
        if (end <= start || !url.startsWith(stream.streamUrlPrefix) || !url.endsWith(STREAM_SUFFIX)
                || url.charAt(start) == '0') {
            return false;
        }
        long sequence = 0;
        for (int index = start; index < end; index++) {
            int digit = url.charAt(index) - '0';
            if (digit < 0 || digit > 9 || sequence > (Long.MAX_VALUE - digit) / 10) {
                return false;
            }
            sequence = sequence * 10 + digit;
        }
        return sequence < load.sequence;
    }

    @Nullable
    static String getCoverUrl(int version) {
        LocalStreamServer stream = current;
        return stream == null ? null : stream.server.getUrl(COVER_PATH + "?v=" + version);
    }

    static void setCoverArt(@Nullable byte[] jpeg) {
        LocalStreamServer stream = current;
        if (stream != null) {
            stream.coverArt = jpeg;
        }
    }

    @Nullable
    static Double getSentSeconds() {
        Load load = currentLoad();
        Client client = load == null ? null : load.latestClient;
        return client == null ? null : client.sentBytes / (double) OUTPUT_BYTES_PER_SECOND;
    }

    /** Takes ownership of fresh, frame-aligned PCM without waiting for the network. */
    static void offer(byte[] audio) {
        LocalStreamServer stream = current;
        if (stream != null && audio.length > 0) {
            stream.enqueue(audio);
        }
    }

    static void markStart() {
        LocalStreamServer stream = current;
        if (stream != null) {
            stream.enqueue(START_MARK);
        }
    }

    static void playFromMark(long maxMillis) {
        LocalStreamServer stream = current;
        if (stream != null) {
            synchronized (stream.history) {
                stream.playFromMarkUntil = SystemClock.elapsedRealtime() + PLAY_FROM_MARK_MILLIS;
                long boundedMillis = Math.min(HISTORY_SECONDS * 1000L, Math.max(1000L, maxMillis));
                stream.playFromMarkMaxBytes = (int) (boundedMillis * OUTPUT_SAMPLE_RATE / 1000)
                        * OUTPUT_BYTES_PER_FRAME;
            }
        }
    }

    private void enqueue(Object item) {
        synchronized (liveQueue) {
            if (item == START_MARK) {
                liveQueue.removeLastOccurrence(START_MARK);
            }
            if (liveQueue.size() == QUEUE_CHUNKS) {
                Object first = liveQueue.peekFirst();
                if (first instanceof byte[] && first != START_MARK) {
                    liveQueue.removeFirst();
                } else {
                    // Drop audio rather than the ordered markers preceding it.
                    for (Iterator<Object> iterator = liveQueue.iterator(); iterator.hasNext(); ) {
                        Object pending = iterator.next();
                        if (pending instanceof byte[] && pending != START_MARK) {
                            iterator.remove();
                            break;
                        }
                    }
                }
            }
            liveQueue.addLast(item);
            liveQueue.notify();
        }
    }

    @Nullable
    private Object nextChunk() throws InterruptedException {
        synchronized (liveQueue) {
            if (liveQueue.isEmpty()) {
                liveQueue.wait(CHUNK_MILLIS);
            }
            return liveQueue.pollFirst();
        }
    }

    private void pumpLoop() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
        long lastAudioMillis = SystemClock.elapsedRealtime();
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Object item = nextChunk();
                long now = SystemClock.elapsedRealtime();
                if (item == START_MARK) {
                    synchronized (history) {
                        markPosition = streamEnd;
                    }
                } else if (item instanceof Load pending) {
                    // The pump alone advances streamEnd. Earlier queued PCM cannot satisfy this load.
                    pending.checkpoint = streamEnd;
                } else if (item instanceof byte[] chunk) {
                    lastAudioMillis = now;
                    broadcast(chunk);
                } else if (now - lastAudioMillis >= SILENCE_AFTER_MILLIS) {
                    broadcast(SILENCE);
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private void broadcast(byte[] chunk) {
        List<Client> stalled = null;
        synchronized (history) {
            history.addLast(chunk);
            streamEnd += chunk.length;
            while (streamEnd - historyStart > HISTORY_BYTES) {
                historyStart += history.removeFirst().length;
            }
            for (Client client : clients) {
                if (!client.queue.offer(chunk)) {
                    if (stalled == null) {
                        stalled = new ArrayList<>();
                    }
                    stalled.add(client);
                }
            }
        }
        if (stalled != null) {
            for (Client client : stalled) {
                // A stalled receiver must reconnect rather than getting a gap in the WAV stream.
                unregister(client);
                try {
                    client.socket.close();
                } catch (IOException ex) {
                    Logger.printDebug(() -> "Could not close stalled stream", ex);
                }
            }
        }
    }

    private void handle(LocalHttpServer.Request request, Socket socket, OutputStream output) throws IOException {
        boolean cover = COVER_PATH.equals(request.path());
        Load requested = load;
        boolean audio = requested != null && requested.path.equals(request.path())
                && speaker.equals(socket.getInetAddress());
        if (!cover && !audio) {
            writeHead(output, STATUS_NOT_FOUND, "Content-Length: 0");
            return;
        }
        if ("OPTIONS".equals(request.method())) {
            writeHead(output, STATUS_OK, CORS, "Access-Control-Allow-Methods: GET, HEAD, OPTIONS",
                    "Access-Control-Allow-Headers: Range", "Content-Length: 0");
            return;
        }
        boolean head = "HEAD".equals(request.method());
        if (cover) {
            sendCover(output, head);
        } else if (head) {
            writeHead(output, STATUS_OK, CORS, NO_CACHE, "Content-Type: audio/wav");
        } else {
            // An infinite real-time stream is not seekable. Ignore Range and return a complete 200 response.
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            socket.setTcpNoDelay(true);
            socket.setSendBufferSize(SEND_BUFFER_BYTES);
            sendStream(new Client(requested, socket, new BufferedOutputStream(output, OUTPUT_BUFFER_BYTES)));
        }
    }

    private void sendCover(OutputStream output, boolean head) throws IOException {
        byte[] cover = coverArt;
        if (cover == null) {
            writeHead(output, STATUS_NOT_FOUND, "Content-Length: 0");
            return;
        }
        writeHead(output, STATUS_OK, CORS, "Content-Type: image/jpeg", "Content-Length: " + cover.length);
        if (!head) {
            output.write(cover);
        }
    }

    private Burst register(Client client) {
        synchronized (history) {
            long firstByte = SystemClock.elapsedRealtime() < playFromMarkUntil
                    ? Math.max(markPosition, streamEnd - playFromMarkMaxBytes)
                    : streamEnd - BURST_BYTES;
            long start = Math.max(firstByte, historyStart);
            long position = historyStart;
            int skip = 0;
            List<byte[]> chunks = new ArrayList<>();
            for (byte[] chunk : history) {
                if (position + chunk.length > start) {
                    if (chunks.isEmpty()) {
                        skip = (int) (start - position);
                    }
                    chunks.add(chunk);
                }
                position += chunk.length;
            }
            clients.add(client);
            client.load.latestClient = client;
            return new Burst(chunks, skip, (int) Math.max(0, BURST_BYTES - (streamEnd - start)), start);
        }
    }

    private void unregister(Client client) {
        synchronized (history) {
            clients.remove(client);
            if (client.load.latestClient == client) {
                Client last = null;
                for (Client remaining : clients) {
                    if (remaining.load == client.load) {
                        last = remaining;
                    }
                }
                client.load.latestClient = last;
            }
        }
    }

    private void sendStream(Client client) throws IOException {
        Burst burst = register(client);
        try {
            writeHead(client.output, STATUS_OK, CORS, NO_CACHE, "Content-Type: audio/wav");
            client.output.write(WAV_HEADER);
            int silenceBytes = burst.silenceBytes();
            while (silenceBytes > 0) {
                int length = Math.min(silenceBytes, SILENCE.length);
                client.write(SILENCE, 0, length);
                silenceBytes -= length;
            }
            client.position = burst.start();
            int skip = burst.skip();
            for (byte[] chunk : burst.chunks()) {
                client.writePcm(chunk, skip);
                skip = 0;
            }
            client.flush();

            while (!Thread.currentThread().isInterrupted()) {
                byte[] chunk = client.queue.poll(CLIENT_IDLE_SECONDS, TimeUnit.SECONDS);
                if (chunk == null) {
                    return;
                }
                client.writePcm(chunk, 0);
                if (client.queue.isEmpty() || (client.freshPcmBuffered && (client.load.lastDelivery.get() < 0
                        || SystemClock.elapsedRealtime() - client.lastFlush >= FLUSH_INTERVAL_MILLIS))) {
                    client.flush();
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            unregister(client);
        }
    }

    static byte[] wavHeader() {
        ByteBuffer header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        header.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(-1);
        header.put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16);
        header.putShort((short) 1).putShort((short) OUTPUT_CHANNELS);
        header.putInt(OUTPUT_SAMPLE_RATE).putInt(OUTPUT_BYTES_PER_SECOND);
        header.putShort((short) OUTPUT_BYTES_PER_FRAME).putShort((short) OUTPUT_BITS_PER_SAMPLE);
        header.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(-1);
        return header.array();
    }
}
