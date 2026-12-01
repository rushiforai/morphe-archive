package dev.zioyre.ramblercustomendpoint.audio;

import java.io.IOException;

/** A 16 kHz mono {@code pcm_s16le} producer (real microphone or a test fixture). */
public interface PcmSource {
    void start() throws IOException;

    /** Blocks until {@code buffer.length} bytes were read; returns bytes read or −1 at end. */
    int read(byte[] buffer) throws IOException;

    void stop();
}
