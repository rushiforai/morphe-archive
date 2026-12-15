/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/1685
 *
 * Modified by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import android.media.AudioAttributes;
import android.media.MediaDataSource;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.media.audiofx.LoudnessEnhancer;
import android.util.Base64;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.shared.VideoInformation;

/**
 * Synthesizes speech via the Microsoft Edge TTS WebSocket API and plays the result
 * through Android's MediaPlayer on the NAVIGATION_GUIDANCE audio channel (independent
 * volume from YouTube's media stream).
 *
 * <p>One instance is shared for the lifetime of the patch, with one decoder for video speech
 * or voice previews.
 *
 * <p>The underlying WebSocket connection is kept alive across calls and only torn down
 * on an explicit error or when the server closes it.
 *
 * <p>State management is performed on the main thread to avoid complex synchronization.
 */
final class TtsEngine {

    public static final TtsEngine INSTANCE = new TtsEngine();

    private static final int WS_PORT = 443;
    private static final String AUDIO_FORMAT = "audio-24khz-48kbitrate-mono-mp3";

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS    = 20_000;
    // Close the persistent socket if it has been idle longer than this to avoid
    // "Connection reset" when the server drops an idle WebSocket connection.
    private static final long SOCKET_MAX_IDLE_MS = 20_000;

    /** Rough natural speech rate (~15 chars/sec) used to estimate audio duration from text length. */
    public static final long ESTIMATED_MS_PER_CHAR = 65;
    /** Maximum drift (in either direction) that {@link #adjustPlaybackTimes} may apply to a slot. */
    public final long SEGMENT_START_END_MAX_MOVEMENT_FROM_ORIGINAL_MS = 4000;

    // All fields below (except synthesisLock related) must be accessed ONLY on the main thread.
    private boolean stopped;
    private MediaPlayer currentPlayer;
    private boolean prepared;
    private boolean playing;
    private boolean hasStarted;
    private boolean aligning;
    private boolean aligned;
    private long resumeFloor;
    private float appliedRate;
    private boolean followsVideo;
    private Runnable onDone;
    /**
     * Boosts TTS playback gain above MediaPlayer's 1.0 ceiling so Edge MP3 (normalized to ~-16 LUFS)
     * matches YouTube media loudness (~-14 LUFS or louder). Null when no playback is active or when
     * the device does not support {@link LoudnessEnhancer}.
     */
    private LoudnessEnhancer currentEnhancer;
    /** Gain applied to TTS playback in millibels. +6 dB approximately doubles perceived loudness. */
    private static final int TTS_GAIN_MILLIBELS = 600;
    /** Tracks the active synthesis/playback session to prevent overlapping segments. */
    private long playbackId;

    // Ensures only one synthesis turn happens on the WebSocket at a time.
    private final Object synthesisLock = new Object();
    @GuardedBy("synthesisLock")
    private long lastSocketUseMs;
    @GuardedBy("synthesisLock")
    private SSLSocket persistentSocket;
    @GuardedBy("synthesisLock")
    private InputStream persistentIn;
    @GuardedBy("synthesisLock")
    private OutputStream persistentOut;
    @GuardedBy("synthesisLock")
    private boolean configSent;

    private TtsEngine() {}

    /**
     * High-level entry point for Edge TTS speech at natural speed. Synthesizes in the
     * background and plays through MediaPlayer at the current video playback speed.
     */
    void speak(String text, String voiceId, String lang, float volume, Runnable onDone) {
        Utils.verifyOnMainThread();
        final long id = beginPlayback();

        Utils.runOnBackgroundThread(() -> {
            try {
                byte[] cached = TtsCache.getPreview(voiceId, lang, text);
                byte[] data = cached != null ? cached : prefetch(text, voiceId, lang);
                if (cached == null && data.length > 0) TtsCache.putPreview(voiceId, lang, text, data);
                Utils.runOnMainThread(() -> {
                    if (data.length > 0 && !stopped && id == playbackId) {
                        playPreview(data, volume, id, VideoInformation.getPlaybackSpeed(), onDone);
                    } else if (!stopped && id == playbackId) {
                        onDone.run();
                    }
                });
            } catch (Exception ex) {
                GoogleVoiceOverTranslationPatch.logError(() -> "Edge TTS speak failed", ex);
                Utils.runOnMainThread(() -> {
                    if (!stopped && id == playbackId) {
                        onDone.run();
                    }
                });
            }
        });
    }

    /**
     * Marks the engine as busy before synthesis or playback begins.
     * @return the unique ID for this playback session.
     */
    private long beginPlayback() {
        Utils.verifyOnMainThread();
        releasePlayer();
        stopped = false;
        playbackId++;
        return playbackId;
    }

    /** Synthesizes {@code text} via Edge TTS at natural speed. Must be called off the main thread. */
    byte[] prefetch(String text, String voice, String lang) throws Exception {
        return synthesizeEdge(text, voice, lang);
    }

    /**
     * Pre-establishes the WebSocket so the first real synthesis does not pay TLS handshake
     * and HTTP upgrade cost on top of the synthesis itself. Must be called off the main thread.
     */
    void warmConnection() throws Exception {
        Utils.verifyOffMainThread();
        synchronized (synthesisLock) {
            ensureConnected();
        }
    }

    /**
     * Returns the duration in milliseconds of an MP3 produced by this engine.
     * Valid only for {@link #AUDIO_FORMAT} (48 kbps CBR = 6000 bytes/second).
     */
    static long mp3DurationMs(int byteCount) {
        return byteCount * 1000L / 6000L;
    }

    private void playPreview(byte[] mp3, float volume, long id, float rate, Runnable onDone) {
        if (stopped || id != playbackId) return;
        prepare(mp3, null, volume, false, () -> startPlayer(rate), onDone);
    }

    /** Open the WAV synchronously by descriptor so the caller can unlink it immediately. */
    void prepareVideo(@Nullable byte[] mp3, @Nullable File wav, float volume,
                      Runnable stateChanged, Runnable onDone) {
        beginPlayback();
        followsVideo = true;
        prepare(mp3, wav, volume, true, stateChanged, onDone);
    }

    boolean isVideoReady() {
        return prepared && !aligning;
    }

    boolean isVideoAdvancing() {
        return playing;
    }

    boolean hasStarted() {
        return hasStarted;
    }

    boolean mayAlign() {
        return !aligned;
    }

    int duration() {
        return currentPlayer.getDuration();
    }

    int position() {
        return currentPlayer.getCurrentPosition();
    }

    /** Exact seek: the next scheduling pass after onSeekComplete rechecks the video clock. */
    void align(long offset, long position) {
        aligning = true;
        aligned = true;
        resumeFloor = hasStarted ? position : 0;
        try {
            currentPlayer.seekTo(offset, MediaPlayer.SEEK_CLOSEST);
        } catch (Exception ex) {
            Logger.printDebug(() -> "MediaPlayer seek failed", ex);
            // Do not play an unaligned clip from the beginning.
            finishPlayer(currentPlayer);
        }
    }

    boolean startVideo(float rate) {
        if (VideoInformation.isPlayerPlaying()) startPlayer(rate);
        return playing;
    }

    private void startPlayer(float rate) {
        if (currentPlayer == null || !prepared || aligning || playing) return;
        try {
            currentPlayer.setPlaybackParams(new PlaybackParams().setSpeed(rate));
            currentPlayer.start();
            appliedRate = rate;
            hasStarted = true;
            playing = true;
        } catch (Exception ex) {
            Logger.printDebug(() -> "MediaPlayer start failed", ex);
            finishPlayer(currentPlayer);
        }
    }

    void pauseVideo() {
        Utils.verifyOnMainThread();
        if (!followsVideo || !playing) return;
        try {
            currentPlayer.pause();
            playing = false;
            aligned = false;
        } catch (Exception ex) {
            Logger.printDebug(() -> "MediaPlayer pause failed", ex);
            finishPlayer(currentPlayer);
        }
    }

    /** Updates the active playback volume. No-op if there is no active player. */
    void setVolume(float volume) {
        Utils.verifyOnMainThread();
        if (currentPlayer == null) return;
        try {
            currentPlayer.setVolume(volume, volume);
        } catch (Exception ex) {
            Logger.printDebug(() -> "MediaPlayer volume change failed", ex);
        }
    }

    void setVideoRate(float rate) {
        if (!playing || appliedRate == rate) return;
        try {
            currentPlayer.setPlaybackParams(new PlaybackParams().setSpeed(rate));
            appliedRate = rate;
        } catch (Exception ex) {
            Logger.printDebug(() -> "MediaPlayer rate change failed", ex);
            finishPlayer(currentPlayer);
        }
    }

    void stop() {
        Utils.verifyOnMainThread();
        stopped = true;
        releasePlayer();
    }

    private void finishPlayer(MediaPlayer player) {
        if (currentPlayer != player) return;
        Runnable finished = onDone;
        stop();
        if (finished != null) Utils.runOnMainThread(finished);
    }

    private void releasePlayer() {
        onDone = null;
        followsVideo = false;
        prepared = false;
        playing = false;
        hasStarted = false;
        aligning = false;
        aligned = false;
        if (currentPlayer != null) {
            releaseEnhancerInternal();
            currentPlayer.release();
            currentPlayer = null;
        }
    }

    /**
     * Releases the active {@link LoudnessEnhancer}. Must be called before releasing the MediaPlayer
     * it was attached to, since the effect is bound to the player's audio session.
     */
    private void releaseEnhancerInternal() {
        if (currentEnhancer == null) return;
        try {
            currentEnhancer.release();
        } catch (Exception ex) {
            Logger.printDebug(() -> "LoudnessEnhancer release failed", ex);
        }
        currentEnhancer = null;
    }

    /**
     * Reshapes playback windows for the block of contiguous segments containing {@code index}
     * so longer-than-slot speech can borrow time from the gap on either side. Two phases:
     *
     * <ol>
     *   <li>Expand the block boundaries outward (up to {@link #SEGMENT_START_END_MAX_MOVEMENT_FROM_ORIGINAL_MS}
     *       and at most half of the gap to the neighboring block) if total spoken duration
     *       exceeds the original window;</li>
     *   <li>Redistribute internal segment boundaries proportionally to spoken duration so each
     *       segment gets the share of the window it needs.</li>
     * </ol>
     *
     * Skips entirely while a segment in this block is mid-playback - shifting boundaries
     * under the player would desync or end audio prematurely.
     */
    void adjustPlaybackTimes(List<TranscriptSegment> segments, int index, int currentlyPlayingIndex,
                             String videoId, String voice, String lang, long videoTimeMs) {
        if (index < 0 || index >= segments.size()) return;

        // Find contiguous block
        int startIdx = index;
        while (startIdx > 0 && segments.get(startIdx).startMs == segments.get(startIdx - 1).endMs) {
            startIdx--;
        }
        int endIdx = index;
        while (endIdx < segments.size() - 1 && segments.get(endIdx).endMs == segments.get(endIdx + 1).startMs) {
            endIdx++;
        }

        // Skip while a segment in this block is mid-playback; shifting its boundaries
        // out from under the player can desync audio or end it early.
        if (currentlyPlayingIndex >= startIdx && currentlyPlayingIndex <= endIdx) {
            return;
        }

        // Calculate total spoken duration
        long totalSpokenMs = 0;
        final long originalDurationMs = segments.get(endIdx).endMs - segments.get(startIdx).startMs;

        for (int i = startIdx; i <= endIdx; i++) {
            TranscriptSegment s = segments.get(i);
            long duration = s.durationMs;
            if (duration <= 0) {
                duration = TtsCache.getDuration(videoId, i, voice, lang, s.text);
                if (duration > 0) s.durationMs = duration;
            }
            if (duration <= 0) {
                duration = s.text.length() * ESTIMATED_MS_PER_CHAR;
            }
            totalSpokenMs += duration;
        }

        // Calculate limits
        final long originalStart = segments.get(startIdx).startMs;
        final long originalEnd = segments.get(endIdx).endMs;

        final long gapStart;
        gapStart = startIdx > 0 ? segments.get(startIdx - 1).endMs : 0;
        final long gapEnd;
        gapEnd = endIdx < segments.size() - 1 ? segments.get(endIdx + 1).startMs : Long.MAX_VALUE;

        // Available expansion at start is half the gap to the previous non-contiguous segment
        final long maxExpandStart = Math.min(SEGMENT_START_END_MAX_MOVEMENT_FROM_ORIGINAL_MS,
                (originalStart - gapStart) / 2);
        // Available expansion at end is half the gap to the next non-contiguous segment
        final long maxExpandEnd = Math.min(SEGMENT_START_END_MAX_MOVEMENT_FROM_ORIGINAL_MS, (gapEnd - originalEnd) / 2);

        long limitStart = originalStart - maxExpandStart;
        long limitEnd = originalEnd + maxExpandEnd;

        // Expand block if needed
        long newStart = originalStart;
        long newEnd = originalEnd;

        if (totalSpokenMs > originalDurationMs) {
            long needed = totalSpokenMs - originalDurationMs;

            // Prefer end expansion
            final long expandEnd = Math.min(needed, limitEnd - originalEnd);
            newEnd += expandEnd;
            needed -= expandEnd;

            if (needed > 0) {
                final long expandStart = Math.min(needed, originalStart - limitStart);
                newStart -= expandStart;
            }
        }

        // Never move an already-due slot in response to late synthesis.
        if (videoTimeMs >= Math.min(newStart, segments.get(startIdx).playbackStartMs)) return;

        // Redistribute internal boundaries.
        long currentPos = newStart;
        final long totalWindow = newEnd - newStart;

        for (int i = startIdx; i <= endIdx; i++) {
            TranscriptSegment s = segments.get(i);
            long spoken = s.durationMs;
            if (spoken <= 0) {
                spoken = TtsCache.getDuration(videoId, i, voice, lang, s.text);
                if (spoken > 0) s.durationMs = spoken;
            }
            if (spoken <= 0) {
                spoken = s.text.length() * ESTIMATED_MS_PER_CHAR;
            }

            s.playbackStartMs = currentPos;
            long segmentWindow;
            if (i < endIdx) {
                // Proportional share of the total window
                segmentWindow = (spoken * totalWindow) / totalSpokenMs;
                // Clamp so the boundary does not move more than max movement
                final long originalBoundary = s.endMs;
                final long clampedEnd = Math.max(
                        originalBoundary - SEGMENT_START_END_MAX_MOVEMENT_FROM_ORIGINAL_MS,
                        Math.min(originalBoundary + SEGMENT_START_END_MAX_MOVEMENT_FROM_ORIGINAL_MS,
                                currentPos + segmentWindow));
                segmentWindow = clampedEnd - currentPos;
            } else {
                // Last segment gets the remainder of the block window, clamped
                final long clampedEnd = Math.max(
                        originalEnd - SEGMENT_START_END_MAX_MOVEMENT_FROM_ORIGINAL_MS,
                        Math.min(limitEnd, newEnd));
                segmentWindow = clampedEnd - currentPos;
            }
            currentPos += segmentWindow;
            s.playbackEndMs = currentPos;
        }
    }

    private byte[] synthesizeEdge(String text, String voice, String lang) throws Exception {
        Utils.verifyOffMainThread();
        synchronized (synthesisLock) {
            IOException lastEx = null;
            for (int attempt = 1; attempt <= 2; attempt++) {
                try {
                    String timestamp = edgeTimestamp();
                    String requestId = uuidHex();
                    String ssml = buildSsml(text, voice, lang);

                    // Ensure we have a valid connection.
                    ensureConnected();

                    final boolean needsConfig = !configSent;
                    if (needsConfig) configSent = true;

                    // speech.config only needs to be sent once per connection.
                    if (needsConfig) {
                        sendText(persistentOut, "Path: speech.config\r\n"
                                + "Content-Type: application/json; charset=utf-8\r\n"
                                + "X-Timestamp: " + timestamp + "\r\n\r\n"
                                + "{\"context\":{\"synthesis\":{\"audio\":{"
                                + "\"metadataoptions\":{\"sentenceBoundaryEnabled\":\"false\","
                                + "\"wordBoundaryEnabled\":\"false\"},"
                                + "\"outputFormat\":\"" + AUDIO_FORMAT + "\"}}}}");
                    }

                    sendText(persistentOut, "Path: ssml\r\n"
                            + "X-RequestId: " + requestId + "\r\n"
                            + "X-Timestamp: " + timestamp + "\r\n"
                            + "Content-Type: application/ssml+xml\r\n\r\n" + ssml);

                    // Collect audio frames until the server signals turn.end.
                    ByteArrayOutputStream audioOut = new ByteArrayOutputStream();
                    collectAudio(persistentIn, audioOut);
                    if (audioOut.size() == 0) throw new IOException("Edge TTS returned no audio");

                    lastSocketUseMs = System.currentTimeMillis();
                    return audioOut.toByteArray();
                } catch (IOException ex) {
                    closeSocket();
                    lastEx = ex;
                    Logger.printDebug(() -> "TTS synthesis failed, retrying... ", ex);
                }
            }
            throw lastEx;
        }
    }

    private String buildSsml(String text, String voice, String lang) {
        String speakLang = lang != null && !lang.isEmpty() ? lang : localePart(voice);
        return "<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis'"
                + " xml:lang='" + speakLang + "'>"
                + "<voice name='" + voice + "'>" + escapeXml(text) + "</voice></speak>";
    }

    /**
     * Opens a new TLS connection and performs the WebSocket upgrade handshake.
     */
    @GuardedBy("synthesisLock")
    private void ensureConnected() throws Exception {
        Utils.verifyOffMainThread();
        if (persistentSocket != null && !persistentSocket.isClosed()) {
            // Proactively close the socket if it has been idle long enough for the
            // server to have dropped it; avoids a "Connection reset" on the first send.
            if (System.currentTimeMillis() - lastSocketUseMs <= SOCKET_MAX_IDLE_MS) return;
            closeSocket();
        }

        SSLSocket socket = (SSLSocket) SSLSocketFactory.getDefault().createSocket();
        try {
            socket.connect(new InetSocketAddress(EdgeTtsConfig.HOST, WS_PORT), CONNECT_TIMEOUT_MS);
            socket.setSoTimeout(READ_TIMEOUT_MS);
            socket.startHandshake();
            InputStream in = socket.getInputStream();
            sendHttpUpgrade(socket, upgradePath(System.currentTimeMillis(), uuidHex()));
            readHttpUpgrade(in);
            persistentSocket = socket;
            persistentOut    = socket.getOutputStream();
            persistentIn     = in;
            configSent       = false;
            lastSocketUseMs  = System.currentTimeMillis();
        } catch (Exception e) {
            try { socket.close(); } catch (IOException ignored) {}
            throw e;
        }
    }

    /**
     * Closes and nulls the persistent socket. Must be called with synthesisLock held.
     */
    @GuardedBy("synthesisLock")
    private void closeSocket() {
        Utils.verifyOffMainThread();
        if (persistentSocket != null) {
            try { persistentSocket.close(); } catch (Exception ignored) {}
            persistentSocket = null;
            persistentIn     = null;
            persistentOut    = null;
            configSent       = false;
        }
    }

    /** Build the speech request target using the same version-2 token as voice discovery. */
    static String upgradePath(long now, String connectionId) {
        return "/consumer/speech/synthesize/readaloud/edge/v1"
                + "?TrustedClientToken=" + EdgeTtsConfig.TRUSTED_CLIENT_TOKEN
                + "&ConnectionId=" + connectionId
                + "&Sec-MS-GEC=" + EdgeTtsV2Token.generate(now, EdgeTtsConfig.TRUSTED_CLIENT_TOKEN)
                + "&Sec-MS-GEC-Version=" + EdgeTtsConfig.SEC_MS_GEC_VERSION;
    }

    private void sendHttpUpgrade(SSLSocket socket, String path) throws IOException {
        String key  = Base64.encodeToString(randomBytes(16), Base64.NO_WRAP);
        String muid = uuidHex().toUpperCase(Locale.US);
        String req = "GET " + path + " HTTP/1.1\r\n"
                + "Host: " + EdgeTtsConfig.HOST + "\r\n"
                + "Pragma: no-cache\r\n"
                + "Cache-Control: no-cache\r\n"
                + "Upgrade: websocket\r\n"
                + "Connection: Upgrade\r\n"
                + "Sec-WebSocket-Key: " + key + "\r\n"
                + "Sec-WebSocket-Version: 13\r\n"
                + "Origin: chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold\r\n"
                + "Accept-Language: en-US,en;q=0.9\r\n"
                + "User-Agent: " + EdgeTtsConfig.USER_AGENT + "\r\n"
                + "Cookie: muid=" + muid + "\r\n"
                + "\r\n";
        OutputStream out = socket.getOutputStream();
        out.write(req.getBytes(StandardCharsets.US_ASCII));
        out.flush();
    }

    private void readHttpUpgrade(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder(1024);
        for (int b; (b = in.read()) != -1; ) {
            sb.append((char) b);
            if (sb.length() > 16_384) throw new IOException("WebSocket upgrade headers too large");
            if (sb.length() >= 4 && "\r\n\r\n".contentEquals(sb.subSequence(sb.length() - 4, sb.length()))) {
                if (!sb.toString().startsWith("HTTP/1.1 101 ")) {
                    throw new IOException("WebSocket upgrade failed: " + sb.substring(0, Math.min(sb.length(), 120)));
                }
                return;
            }
        }
        throw new IOException("Connection closed during WebSocket handshake");
    }

    // WebSocket frame encoding - client-to-server frames must be masked per RFC 6455.
    private void sendText(OutputStream out, String text) throws IOException {
        byte[] payload = text.getBytes(StandardCharsets.UTF_8);
        byte[] mask    = randomBytes(4);
        int    len     = payload.length;

        // Frame header: FIN=1, opcode=0x1 (text), MASK=1.
        ByteArrayOutputStream buf = new ByteArrayOutputStream(len + 10);
        buf.write(0x81);
        if (len < 126) {
            buf.write(0x80 | len);
        } else if (len < 65536) {
            buf.write(0x80 | 126);
            buf.write((len >> 8) & 0xFF);
            buf.write(len & 0xFF);
        } else {
            buf.write(0x80 | 127);
            for (int i = 7; i >= 0; i--) buf.write((len >> (8 * i)) & 0xFF);
        }
        buf.write(mask);
        for (int i = 0; i < len; i++) buf.write(payload[i] ^ mask[i % 4]);

        out.write(buf.toByteArray());
        out.flush();
    }

    /**
     * Reads WebSocket frames until a {@code Path:turn.end} text frame or a close frame.
     * Binary frames carry MP3 chunks; the first two bytes are the header length - strip
     * them and append the rest to {@code audioOut}.
     */
    private void collectAudio(InputStream in, ByteArrayOutputStream audioOut) throws IOException {
        for (int b0, b1; (b0 = in.read()) >= 0 && (b1 = in.read()) >= 0; ) {
            int  opcode     = b0 & 0x0F;
            boolean masked  = (b1 & 0x80) != 0;
            long payloadLen = b1 & 0x7F;

            if (payloadLen == 126) {
                payloadLen = ((long)(in.read() & 0xFF) << 8) | (in.read() & 0xFF);
            } else if (payloadLen == 127) {
                payloadLen = 0;
                for (int i = 0; i < 8; i++) payloadLen = (payloadLen << 8) | (in.read() & 0xFF);
            }

            byte[] maskBytes = null;
            if (masked) {
                maskBytes = new byte[4];
                readFully(in, maskBytes);
            }

            if (payloadLen > 8L * 1024 * 1024) throw new IOException("WebSocket frame too large");
            byte[] payload = new byte[(int) payloadLen];
            readFully(in, payload);
            if (masked) {
                for (int i = 0; i < payload.length; i++) payload[i] ^= maskBytes[i % 4];
            }

            if (opcode == 0x8) throw new IOException("Edge TTS closed before turn.end");

            if (opcode == 0x1) { // text frame
                if (new String(payload, StandardCharsets.UTF_8).contains("Path:turn.end")) return;
            } else if (opcode == 0x2 && payload.length > 2) { // binary audio frame
                // First 2 bytes encode the header length; audio data starts after the header.
                int headerLen  = ((payload[0] & 0xFF) << 8) | (payload[1] & 0xFF);
                int audioStart = 2 + headerLen;
                if (audioStart < payload.length) {
                    audioOut.write(payload, audioStart, payload.length - audioStart);
                }
            }
            // opcode 0x0 (continuation), 0x9 (ping), 0xA (pong) - ignored
        }
        throw new IOException("Edge TTS socket ended before turn.end");
    }

    private void readFully(InputStream in, byte[] buf) throws IOException {
        int off = 0;
        while (off < buf.length) {
            int n = in.read(buf, off, buf.length - off);
            if (n < 0) throw new IOException("Unexpected end of stream");
            off += n;
        }
    }

    private void prepare(@Nullable byte[] mp3, @Nullable File wav, float volume, boolean video,
                         Runnable onPrepared, Runnable onDone) {
        Utils.verifyOnMainThread();
        this.onDone = onDone;

        try {
            MediaPlayer player = new MediaPlayer();
            currentPlayer = player;
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build());
            player.setVolume(volume, volume);
            try {
                currentEnhancer = new LoudnessEnhancer(player.getAudioSessionId());
                currentEnhancer.setTargetGain(TTS_GAIN_MILLIBELS);
                currentEnhancer.setEnabled(true);
            } catch (Exception ex) {
                Logger.printDebug(() -> "LoudnessEnhancer attach failed", ex);
            }

            if (wav != null) {
                try (FileInputStream input = new FileInputStream(wav)) {
                    player.setDataSource(input.getFD());
                }
            } else {
                player.setDataSource(new MediaDataSource() {
                    @Override
                    public int readAt(long position, byte[] buffer, int offset, int size) {
                        if (position >= mp3.length) return -1;
                        int count = Math.min(size, mp3.length - (int) position);
                        System.arraycopy(mp3, (int) position, buffer, offset, count);
                        return count;
                    }

                    @Override
                    public long getSize() {
                        return mp3.length;
                    }

                    @Override
                    public void close() {}
                });
            }

            player.setOnPreparedListener(ready -> {
                if (currentPlayer != ready) return;
                prepared = true;
                onPrepared.run();
            });
            if (video) player.setOnSeekCompleteListener(seeked -> {
                if (currentPlayer != seeked) return;
                // If the codec rounded backward, do not replay audio already heard.
                if (resumeFloor > 0 && seeked.getCurrentPosition() < resumeFloor) {
                    finishPlayer(seeked);
                    return;
                }
                aligning = false;
                onPrepared.run();
            });
            player.setOnCompletionListener(this::finishPlayer);
            player.setOnErrorListener((failed, what, extra) -> {
                Logger.printDebug(() -> "MediaPlayer error what: " + what + " extra: " + extra);
                finishPlayer(failed);
                return true;
            });
            player.prepareAsync();
        } catch (Exception ex) {
            Logger.printDebug(() -> "MediaPlayer setup failed", ex);
            finishPlayer(currentPlayer);
        }
    }

    /** Extract locale portion from a voice name, e.g. "uk-UA-OstapNeural" → "uk-UA". */
    private static String localePart(String voice) {
        final int third = voice.indexOf('-', voice.indexOf('-') + 1);
        return third > 0 ? voice.substring(0, third) : "en-US";
    }

    private static String edgeTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    private static String uuidHex() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static byte[] randomBytes(int n) {
        byte[] b = new byte[n];
        new SecureRandom().nextBytes(b);
        return b;
    }

    private static String escapeXml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("'", "&apos;")
                .replace("\"", "&quot;");
    }
}
