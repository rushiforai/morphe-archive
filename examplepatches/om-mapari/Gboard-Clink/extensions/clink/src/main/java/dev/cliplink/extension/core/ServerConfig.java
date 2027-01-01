package dev.cliplink.extension.core;

import java.net.InetAddress;
import java.security.SecureRandom;

/** Settings for {@link ClinkServer}. Build one with {@link #builder(String)}. */
public final class ServerConfig {
    public final String phoneName;
    public final Clock clock;
    public final Logger logger;
    /** TCP port. 0 means a free port. */
    public final int port;
    /** Address to bind. Null means any address. */
    public final InetAddress bindAddress;
    public final SecureRandom random;
    public final long firstFrameTimeoutMs;
    public final long idleTimeoutMs;
    public final long pingAfterMs;
    /** A write that is blocked for longer than this closes the connection. */
    public final long writeStallMs;
    /** Initial state of shared image synchronization. */
    public final boolean imageSyncEnabled;

    private ServerConfig(Builder b) {
        this.phoneName = b.phoneName;
        this.clock = b.clock;
        this.logger = b.logger;
        this.port = b.port;
        this.bindAddress = b.bindAddress;
        this.random = b.random;
        this.firstFrameTimeoutMs = b.firstFrameTimeoutMs;
        this.idleTimeoutMs = b.idleTimeoutMs;
        this.pingAfterMs = b.pingAfterMs;
        this.writeStallMs = b.writeStallMs;
        this.imageSyncEnabled = b.imageSyncEnabled;
    }

    public static Builder builder(String phoneName) {
        return new Builder(phoneName);
    }

    public static final class Builder {
        private final String phoneName;
        private Clock clock = Clock.SYSTEM;
        private Logger logger = Logger.NONE;
        private int port;
        private InetAddress bindAddress;
        private SecureRandom random = new SecureRandom();
        private long firstFrameTimeoutMs = Limits.FIRST_FRAME_TIMEOUT_MS;
        private long idleTimeoutMs = Limits.IDLE_TIMEOUT_MS;
        private long pingAfterMs = Limits.PING_AFTER_MS;
        private long writeStallMs = Limits.WRITE_STALL_MS;
        private boolean imageSyncEnabled = true;

        private Builder(String phoneName) {
            this.phoneName = phoneName;
        }

        public Builder clock(Clock value) {
            this.clock = value;
            return this;
        }

        public Builder logger(Logger value) {
            this.logger = value;
            return this;
        }

        public Builder port(int value) {
            this.port = value;
            return this;
        }

        public Builder bindAddress(InetAddress value) {
            this.bindAddress = value;
            return this;
        }

        public Builder random(SecureRandom value) {
            this.random = value;
            return this;
        }

        /** Timeouts. The defaults come from the protocol spec. Tests use shorter values. */
        public Builder timeouts(long firstFrameMs, long idleMs, long pingAfterMs) {
            this.firstFrameTimeoutMs = firstFrameMs;
            this.idleTimeoutMs = idleMs;
            this.pingAfterMs = pingAfterMs;
            return this;
        }

        /** The longest time that one write may block. The default is 30 seconds. */
        public Builder writeStallMs(long value) {
            this.writeStallMs = value;
            return this;
        }

        /** Sets the initial state of shared image synchronization. The default is true. */
        public Builder imageSyncEnabled(boolean value) {
            this.imageSyncEnabled = value;
            return this;
        }

        public ServerConfig build() {
            if (phoneName == null || Message.utf8Length(phoneName) > Limits.MAX_NAME_BYTES) {
                throw new IllegalArgumentException("phone name must have 64 bytes or less");
            }
            if (port < 0 || port > 65535) {
                throw new IllegalArgumentException("bad port");
            }
            if (firstFrameTimeoutMs <= 0 || idleTimeoutMs <= 0 || pingAfterMs <= 0 || writeStallMs <= 0) {
                throw new IllegalArgumentException("timeouts must be positive");
            }
            return new ServerConfig(this);
        }
    }
}
