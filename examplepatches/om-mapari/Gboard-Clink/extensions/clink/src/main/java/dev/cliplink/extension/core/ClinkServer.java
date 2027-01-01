package dev.cliplink.extension.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.GeneralSecurityException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;

/**
 * The phone side of the Clipboard Link protocol: a TLS 1.3 server with mutual authentication.
 *
 * <p>The server has one accept thread, one thread for each connection, and one watchdog thread.
 * It follows research/clink_protocol_v1.md. It does no Android calls, and it never logs
 * clipboard content, secrets, or keys.
 *
 * <p>Send methods block while they write. Call them from a background thread.
 */
public final class ClinkServer {
    private static final int MAX_CONNECTIONS = 16;
    private static final int RECENT_IDS = 128;
    private static final long JOIN_MS = 3000L;

    private final Identity identity;
    private final PairedStore store;
    private final ServerListener listener;
    private final ServerConfig config;
    private final Logger log;

    private final Object lock = new Object();
    private final Object authLock = new Object();
    private final Object imageSyncStateLock = new Object();
    private boolean started;
    private volatile boolean running;
    private boolean imageSyncEnabled;
    private long imageSyncSeq;
    private ServerSocket serverSocket;
    private SSLContext sslContext;
    private Thread acceptThread;
    private ScheduledExecutorService watchdog;
    private PairingWindow window;
    private final Set<Session> sessions = Collections.newSetFromMap(new ConcurrentHashMap<Session, Boolean>());
    private final Map<String, Session> active = new HashMap<String, Session>();
    private final Map<String, Boolean> recentIds = new LinkedHashMap<String, Boolean>() {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > RECENT_IDS;
        }
    };

    public ClinkServer(Identity identity, PairedStore store, ServerListener listener, ServerConfig config) {
        this.identity = identity;
        this.store = store;
        this.listener = listener;
        this.config = config;
        this.log = config.logger;
        this.imageSyncEnabled = config.imageSyncEnabled;
    }

    // ---------------------------------------------------------------------------------------
    // Life cycle
    // ---------------------------------------------------------------------------------------

    /**
     * Opens the listening socket and starts the threads.
     *
     * @throws IOException when TLS 1.3 is not available or the port cannot be opened
     */
    public void start() throws IOException {
        synchronized (lock) {
            if (started) {
                throw new IllegalStateException("the server was started before");
            }
            if (!TlsSupport.isAvailable()) {
                throw new IOException("TLS 1.3 is not available on this system");
            }
            SSLContext context;
            try {
                context = TlsSupport.serverContext(identity, new TlsSupport.TrustPolicy() {
                    @Override
                    public boolean isAllowed(String fingerprint) {
                        return isFingerprintAllowed(fingerprint);
                    }
                }, config.random);
            } catch (GeneralSecurityException e) {
                throw new IOException("cannot set up TLS: " + e.getMessage(), e);
            }
            // A plain server socket gives us the raw TCP socket of each connection. We wrap it
            // for TLS ourselves. Then we can close the raw socket to cancel a blocked write.
            ServerSocket socket = new ServerSocket();
            try {
                socket.setReuseAddress(true);
                socket.bind(new InetSocketAddress(config.bindAddress, config.port), 16);
            } catch (IOException e) {
                socket.close();
                throw e;
            } catch (RuntimeException e) {
                socket.close();
                throw e;
            }
            serverSocket = socket;
            sslContext = context;
            started = true;
            running = true;
            watchdog = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "clink-watchdog");
                    t.setDaemon(true);
                    return t;
                }
            });
            watchdog.scheduleWithFixedDelay(new Runnable() {
                @Override
                public void run() {
                    watch();
                }
            }, 500, 500, TimeUnit.MILLISECONDS);
            acceptThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    acceptLoop();
                }
            }, "clink-accept");
            acceptThread.setDaemon(true);
            acceptThread.start();
        }
        log.info("server started");
    }

    /** The TCP port that the server listens on. */
    public int port() {
        synchronized (lock) {
            if (serverSocket == null) {
                throw new IllegalStateException("the server is not started");
            }
            return serverSocket.getLocalPort();
        }
    }

    /**
     * Stops the server. It closes the pairing window, closes all connections, and waits for the
     * threads. The server cannot start again. Do not call this from a listener callback.
     */
    public void stop() {
        PairingWindow oldWindow;
        ServerSocket socket;
        Thread accept;
        ScheduledExecutorService dog;
        synchronized (lock) {
            if (!running) {
                return;
            }
            running = false;
            oldWindow = window;
            window = null;
            socket = serverSocket;
            accept = acceptThread;
            dog = watchdog;
        }
        if (oldWindow != null) {
            oldWindow.close(PairingWindow.STOPPED);
            notifyWindowClosed(oldWindow.closeReason());
        }
        try {
            socket.close();
        } catch (IOException e) {
            // Nothing to do. The socket is closed or broken.
        }
        dog.shutdownNow();
        List<Session> all = new ArrayList<Session>(sessions);
        for (Session s : all) {
            s.close();
        }
        join(accept);
        for (Session s : all) {
            join(s.thread);
        }
        log.info("server stopped");
    }

    private void join(Thread thread) {
        if (thread == null || thread == Thread.currentThread()) {
            return;
        }
        try {
            thread.join(JOIN_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------------------------------------------------------------------------------------
    // Pairing window
    // ---------------------------------------------------------------------------------------

    /**
     * Opens the pairing window. An open window is replaced and reported as "cancelled".
     * The server copies the secret. The caller must wipe its own copy.
     *
     * @param secret16 the 16 secret bytes from the QR link
     * @param expiresAtSeconds the expiry time from the QR link, in Unix seconds
     */
    public void openPairingWindow(byte[] secret16, long expiresAtSeconds) {
        PairingWindow fresh = new PairingWindow(secret16, expiresAtSeconds, config.clock);
        PairingWindow old;
        synchronized (lock) {
            if (!running) {
                throw new IllegalStateException("the server is not running");
            }
            old = window;
            window = fresh;
        }
        if (old != null) {
            old.close(PairingWindow.CANCELLED);
            notifyWindowClosed(old.closeReason());
        }
        log.info("pairing window opened");
    }

    /** Closes the pairing window if one is open. The reason is "cancelled". */
    public void closePairingWindow() {
        PairingWindow old;
        synchronized (lock) {
            old = window;
            window = null;
        }
        if (old != null) {
            old.close(PairingWindow.CANCELLED);
            notifyWindowClosed(old.closeReason());
        }
    }

    public boolean isPairingWindowOpen() {
        return currentWindow() != null;
    }

    /** Returns the open window. A window that has closed is removed and reported. */
    private PairingWindow currentWindow() {
        PairingWindow w;
        synchronized (lock) {
            w = window;
            if (w == null) {
                return null;
            }
            if (w.isOpen()) {
                return w;
            }
            window = null;
        }
        notifyWindowClosed(w.closeReason());
        return null;
    }

    private void reportIfClosed(PairingWindow w) {
        synchronized (lock) {
            if (window != w || w.isOpen()) {
                return;
            }
            window = null;
        }
        notifyWindowClosed(w.closeReason());
    }

    private boolean isFingerprintAllowed(String fingerprint) {
        return findPaired(fingerprint) != null || currentWindow() != null;
    }

    private PairedDesktop findPaired(String fingerprint) {
        for (PairedDesktop d : store.list()) {
            if (d.fingerprint.equals(fingerprint)) {
                return d;
            }
        }
        return null;
    }

    private boolean isCurrentlyPaired(String desktopId, String fingerprint) {
        for (PairedDesktop d : store.list()) {
            if (d.desktopId.equals(desktopId) && d.fingerprint.equals(fingerprint)) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------------------------------
    // Sending
    // ---------------------------------------------------------------------------------------

    /** The number of sessions that finished the HELLO exchange. */
    public int activeSessionCount() {
        synchronized (lock) {
            return active.size();
        }
    }

    private List<Session> activeSessions() {
        synchronized (lock) {
            return new ArrayList<Session>(active.values());
        }
    }

    private List<Session> capableActiveSessionsLocked() {
        List<Session> targets = new ArrayList<Session>();
        for (Session s : active.values()) {
            if (s.supportsImageSettings) {
                targets.add(s);
            }
        }
        return targets;
    }

    /** Confirmed image-sync state snapshot ready to broadcast outside locks. */
    public static final class ImageSyncUpdate {
        final boolean enabled;
        final long seq;
        final List<Session> targets;

        private ImageSyncUpdate(boolean enabled, long seq, List<Session> targets) {
            this.enabled = enabled;
            this.seq = seq;
            this.targets = targets;
        }
    }

    /** Callback run under {@link #imageSyncStateLock} to persist and confirm image sync state. */
    public interface ImageSyncUpdater {
        boolean applyAndConfirm();
    }

    public boolean isImageSyncEnabled() {
        synchronized (lock) {
            return imageSyncEnabled;
        }
    }

    /** Updates the authoritative image-sync state and broadcasts it to all capable peers. */
    public void setImageSyncEnabled(final boolean enabled) {
        ImageSyncUpdate update = stageImageSyncUpdate(new ImageSyncUpdater() {
            @Override
            public boolean applyAndConfirm() {
                return enabled;
            }
        });
        broadcastImageSyncUpdate(update);
    }

    /**
     * Runs {@code updater} atomically with server state tracking and returns a broadcast payload
     * that can be sent on a background thread via {@link #broadcastImageSyncUpdate(ImageSyncUpdate)}.
     */
    public ImageSyncUpdate stageImageSyncUpdate(ImageSyncUpdater updater) {
        boolean confirmed;
        long seq;
        List<Session> targets;
        synchronized (imageSyncStateLock) {
            confirmed = updater.applyAndConfirm();
            synchronized (lock) {
                imageSyncEnabled = confirmed;
                seq = ++imageSyncSeq;
                targets = capableActiveSessionsLocked();
            }
        }
        return new ImageSyncUpdate(confirmed, seq, targets);
    }

    /** Sends a staged {@link ImageSyncUpdate} to all capable peers captured when it was staged. */
    public void broadcastImageSyncUpdate(ImageSyncUpdate update) {
        if (update == null) {
            return;
        }
        for (Session s : update.targets) {
            s.sendImageSyncState(update.enabled, update.seq);
        }
    }

    /**
     * Sends a text clip to every connected desktop.
     *
     * @param hash SHA-256 of the UTF-8 text as 64 lowercase hex characters
     * @throws IllegalArgumentException when a field breaks the protocol rules or the hash is wrong
     */
    public void sendClipText(String id, String hash, long ts, String text) {
        Message m = Message.clipText(id, identity.deviceId(), hash, ts, text);
        try {
            m.validate();
        } catch (ProtocolException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        if (!Hex.sha256HexOfText(text).equals(hash)) {
            throw new IllegalArgumentException("hash does not match the text");
        }
        markSeen(id);
        List<Message> frames = new ArrayList<Message>(1);
        frames.add(m);
        for (Session s : activeSessions()) {
            s.sendClip(frames);
        }
    }

    /**
     * Sends an image clip to every connected desktop in 192 KiB chunks.
     * One transfer at a time runs in each session.
     *
     * @param bytes the encoded image (PNG, JPEG, WebP, or GIF)
     * @param hash SHA-256 of {@code bytes} as 64 lowercase hex characters
     * @throws IllegalArgumentException when a field breaks the protocol rules or the hash is wrong
     */
    public void sendClipImage(String id, String hash, long ts, String mime, int w, int h, byte[] bytes) {
        int chunkCount = (bytes.length + Limits.MAX_CHUNK_BYTES - 1) / Limits.MAX_CHUNK_BYTES;
        Message meta = Message.clipImageMeta(id, identity.deviceId(), hash, ts, mime, bytes.length, w, h,
                chunkCount);
        try {
            meta.validate();
        } catch (ProtocolException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        if (!Hex.sha256Hex(bytes).equals(hash)) {
            throw new IllegalArgumentException("hash does not match the image");
        }
        if (!isImageSyncEnabled()) {
            return;
        }
        List<Message> frames = new ArrayList<Message>(chunkCount + 1);
        frames.add(meta);
        for (int i = 0; i < chunkCount; i++) {
            int from = i * Limits.MAX_CHUNK_BYTES;
            int to = Math.min(bytes.length, from + Limits.MAX_CHUNK_BYTES);
            frames.add(Message.imageChunk(id, i, B64U.encode(Arrays.copyOfRange(bytes, from, to))));
        }
        markSeen(id);
        for (Session s : activeSessions()) {
            s.sendClip(frames);
        }
    }

    /**
     * Removes the pairing: it sends REVOKE to the desktop (if connected), deletes the store entry,
     * and closes the session. This does not call {@link ServerListener#onRevoked}.
     */
    public void revoke(String desktopId) {
        Session session;
        synchronized (authLock) {
            store.remove(desktopId);
            synchronized (lock) {
                session = active.get(desktopId);
            }
        }
        if (session != null) {
            session.sendRevokeAndClose();
        }
    }

    private boolean markSeen(String id) {
        synchronized (recentIds) {
            if (recentIds.containsKey(id)) {
                return false;
            }
            recentIds.put(id, Boolean.TRUE);
            return true;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Threads
    // ---------------------------------------------------------------------------------------

    private void acceptLoop() {
        while (running) {
            Socket socket;
            try {
                socket = serverSocket.accept();
            } catch (IOException e) {
                if (!running) {
                    return;
                }
                log.warn("accept failed: " + e.getClass().getSimpleName());
                try {
                    Thread.sleep(200);
                } catch (InterruptedException ie) {
                    return;
                }
                continue;
            }
            if (sessions.size() >= MAX_CONNECTIONS) {
                log.warn("too many connections");
                closeQuietly(socket);
                continue;
            }
            SSLSocket tls;
            try {
                tls = (SSLSocket) sslContext.getSocketFactory().createSocket(socket, null, socket.getPort(), true);
                tls.setUseClientMode(false);
                tls.setNeedClientAuth(true);
                tls.setEnabledProtocols(new String[] {TlsSupport.PROTOCOL});
            } catch (IOException e) {
                log.warn("cannot start TLS: " + e.getClass().getSimpleName());
                closeQuietly(socket);
                continue;
            } catch (RuntimeException e) {
                log.warn("cannot start TLS: " + e.getClass().getSimpleName());
                closeQuietly(socket);
                continue;
            }
            Session session = new Session(socket, tls);
            sessions.add(session);
            Thread t = new Thread(session, "clink-session");
            t.setDaemon(true);
            session.thread = t;
            t.start();
        }
    }

    private void watch() {
        try {
            currentWindow();
            long now = System.nanoTime();
            for (Session s : sessions) {
                s.checkStall(now);
            }
        } catch (RuntimeException e) {
            log.warn("watchdog error: " + e.getClass().getSimpleName());
        }
    }

    private static void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException e) {
            // Nothing to do.
        }
    }

    // ---------------------------------------------------------------------------------------
    // Listener calls. A failing listener must not break the session thread.
    // ---------------------------------------------------------------------------------------

    private void listenerFailed(RuntimeException e) {
        log.warn("listener failed: " + e.getClass().getSimpleName());
    }

    private void notifyWindowClosed(String reason) {
        log.info("pairing window closed: " + reason);
        try {
            listener.onPairingWindowClosed(reason == null ? PairingWindow.STOPPED : reason);
        } catch (RuntimeException e) {
            listenerFailed(e);
        }
    }

    // ---------------------------------------------------------------------------------------
    // Session
    // ---------------------------------------------------------------------------------------

    private final class ImageRx {
        final Message meta;
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream(64 * 1024);
        long nextIndex;
        long total;

        ImageRx(Message meta) {
            this.meta = meta;
        }
    }

    private final class Session implements Runnable {
        final Socket raw;
        final SSLSocket socket;
        volatile Thread thread;
        private InputStream in;
        private OutputStream out;
        private PairedDesktop desktop;
        private boolean opened;
        private volatile boolean supportsImageSettings;
        private volatile boolean closed;
        private final Object writeLock = new Object();
        private final Object clipLock = new Object();
        private final Object imageSyncWriteLock = new Object();
        private long lastImageSyncSeqSent = -1L;
        private volatile long writeStartNs;
        private volatile long lastRxNs;
        private volatile long lastActivityNs;
        private long lastPingNs;
        private long pingCounter;
        private ImageRx rx;

        Session(Socket raw, SSLSocket socket) {
            this.raw = raw;
            this.socket = socket;
        }

        /**
         * Closes the connection now. The raw socket closes first. This wakes a thread that is
         * blocked in a write. Closing only the TLS socket can wait for that thread.
         */
        void close() {
            closed = true;
            closeQuietly(raw);
            closeQuietly(socket);
        }

        /** Closes with a TLS close_notify. If a write is blocked, it closes at once instead. */
        void closeGracefully() {
            closed = true;
            if (writeStartNs != 0) {
                close();
            } else {
                closeQuietly(socket);
                closeQuietly(raw);
            }
        }

        /** Closes the socket when one write has been blocked for too long. */
        void checkStall(long nowNs) {
            long started = writeStartNs;
            if (started != 0 && nowNs - started > config.writeStallMs * 1_000_000L) {
                log.warn("write stalled, closing the session");
                close();
            }
        }

        @Override
        public void run() {
            try {
                socket.setEnabledProtocols(new String[] {TlsSupport.PROTOCOL});
                socket.setSoTimeout((int) Math.min(Integer.MAX_VALUE, config.firstFrameTimeoutMs));
                socket.setTcpNoDelay(true);
                socket.startHandshake();
                in = socket.getInputStream();
                out = socket.getOutputStream();
                serve();
            } catch (IOException e) {
                if (!closed && running) {
                    log.info("connection ended: " + e.getClass().getSimpleName());
                }
            } catch (RuntimeException e) {
                log.warn("session error: " + e.getClass().getSimpleName());
            } finally {
                finish();
            }
        }

        private void finish() {
            closeGracefully();
            PairedDesktop d = desktop;
            boolean wasOpened = opened;
            if (d != null && wasOpened) {
                synchronized (lock) {
                    if (active.get(d.desktopId) == this) {
                        active.remove(d.desktopId);
                    }
                }
            }
            sessions.remove(this);
            if (d != null && wasOpened) {
                try {
                    listener.onSessionClosed(d);
                } catch (RuntimeException e) {
                    listenerFailed(e);
                }
            }
        }

        private void serve() throws IOException {
            String fingerprint = peerFingerprint();
            if (fingerprint == null) {
                return;
            }
            PairedDesktop paired = findPaired(fingerprint);
            int limit = paired != null ? Limits.MAX_FRAME : Limits.MAX_FRAME_PRE_AUTH;
            Message first;
            try {
                byte[] payload = Frames.read(in, limit, config.firstFrameTimeoutMs);
                if (payload == null) {
                    return;
                }
                first = Message.parseUnvalidated(payload);
            } catch (Frames.IdleTimeoutException e) {
                log.info("no first frame in time");
                return;
            } catch (ProtocolException e) {
                if (paired != null) {
                    sendQuiet(Message.error("bad_request", null));
                }
                return;
            }
            if (first.type == Message.Type.PAIR_REQUEST) {
                handlePairRequest(first, fingerprint);
                return;
            }
            if (paired == null) {
                log.warn("an unknown client sent a message other than PAIR_REQUEST");
                return;
            }
            try {
                first.validate();
            } catch (ProtocolException e) {
                sendQuiet(Message.error("bad_request", null));
                return;
            }
            if (first.type != Message.Type.HELLO || !paired.desktopId.equals(first.deviceId)
                    || !"desktop".equals(first.role)) {
                sendQuiet(Message.error("bad_request", null));
                return;
            }
            PairedDesktop currentDesktop;
            synchronized (authLock) {
                currentDesktop = updatePairedNameIfChanged(paired, first.deviceName);
            }
            if (currentDesktop == null) {
                log.warn("paired desktop was revoked before session activation");
                return;
            }
            desktop = currentDesktop;
            boolean supportsImages = Boolean.TRUE.equals(first.imageSettings);
            supportsImageSettings = supportsImages;
            write(Message.hello(identity.deviceId(), config.phoneName, "phone", true));
            long now = System.nanoTime();
            lastRxNs = now;
            lastActivityNs = now;
            boolean initialImageSync = false;
            long initialImageSyncSeq = -1L;
            Session old;
            synchronized (authLock) {
                boolean stillPaired = isCurrentlyPaired(currentDesktop.desktopId, currentDesktop.fingerprint);
                synchronized (lock) {
                    if (!running || !stillPaired) {
                        return;
                    }
                    if (supportsImages) {
                        initialImageSync = imageSyncEnabled;
                        initialImageSyncSeq = imageSyncSeq;
                    }
                    old = active.put(currentDesktop.desktopId, this);
                    opened = true;
                }
            }
            if (old != null) {
                old.close();
            }
            log.info("session opened");
            if (supportsImages) {
                sendImageSyncState(initialImageSync, initialImageSyncSeq);
            }
            try {
                listener.onSessionOpened(currentDesktop);
            } catch (RuntimeException e) {
                listenerFailed(e);
            }
            loop();
        }

        private PairedDesktop updatePairedNameIfChanged(PairedDesktop paired, String helloName) {
            String targetName = paired.name;
            if (helloName != null) {
                String trimmed = helloName.trim();
                if (!trimmed.isEmpty()) {
                    targetName = trimmed;
                }
            }
            try {
                return store.updateNameIfPresent(paired.desktopId, paired.fingerprint, targetName);
            } catch (RuntimeException e) {
                log.warn("cannot update the paired desktop name: " + e.getClass().getSimpleName());
                return isCurrentlyPaired(paired.desktopId, paired.fingerprint) ? paired : null;
            }
        }

        private String peerFingerprint() {
            try {
                Certificate[] chain = socket.getSession().getPeerCertificates();
                if (chain.length == 0 || !(chain[0] instanceof X509Certificate)) {
                    return null;
                }
                return Hex.sha256Hex(chain[0].getEncoded());
            } catch (IOException e) {
                return null;
            } catch (GeneralSecurityException e) {
                return null;
            }
        }

        private void handlePairRequest(Message request, String fingerprint) throws IOException {
            // Use the window as it is, even when its time has run out. Then the window itself
            // answers with "expired" and not with "no_window".
            PairingWindow w;
            synchronized (lock) {
                w = window;
            }
            Message reply;
            if (w == null) {
                reply = Message.pairError(PairingWindow.NO_WINDOW_CODE, null);
            } else {
                PairingWindow.Outcome outcome = w.handle(request, identity.fingerprint(), fingerprint,
                        identity.deviceId(), config.phoneName, config.random);
                reply = outcome.reply;
                if (outcome.isSuccess()) {
                    try {
                        synchronized (authLock) {
                            store.add(outcome.desktop);
                        }
                    } catch (RuntimeException e) {
                        log.warn("cannot save the paired desktop: " + e.getClass().getSimpleName());
                        reportIfClosed(w);
                        return;
                    }
                    write(reply);
                    log.info("paired");
                    try {
                        listener.onPaired(outcome.desktop);
                    } catch (RuntimeException e) {
                        listenerFailed(e);
                    }
                    reportIfClosed(w);
                    return;
                }
            }
            sendQuiet(reply);
            if (w != null) {
                reportIfClosed(w);
            }
        }

        // -----------------------------------------------------------------------------------
        // Writing
        // -----------------------------------------------------------------------------------

        void write(Message m) throws IOException {
            byte[] payload = m.toJsonUtf8();
            synchronized (writeLock) {
                writeStartNs = System.nanoTime();
                try {
                    Frames.write(out, payload, Limits.MAX_FRAME);
                } catch (ProtocolException e) {
                    throw new IOException(e.getMessage());
                } finally {
                    writeStartNs = 0;
                }
                lastActivityNs = System.nanoTime();
            }
        }

        private void sendQuiet(Message m) {
            try {
                write(m);
            } catch (IOException e) {
                // The connection is closing anyway.
            }
        }

        /** Sends all frames of one clip without frames of another clip between them. */
        void sendClip(List<Message> frames) {
            synchronized (clipLock) {
                try {
                    for (Message m : frames) {
                        if (closed) {
                            return;
                        }
                        write(m);
                    }
                } catch (IOException e) {
                    log.warn("send failed: " + e.getClass().getSimpleName());
                    close();
                }
            }
        }

        void sendRevokeAndClose() {
            sendQuiet(Message.revoke("removed on the phone"));
            close();
        }

        void sendImageSyncState(boolean enabled, long seq) {
            synchronized (imageSyncWriteLock) {
                if (closed || !supportsImageSettings || seq <= lastImageSyncSeqSent) {
                    return;
                }
                lastImageSyncSeqSent = seq;
                try {
                    write(Message.imageSyncState(enabled));
                } catch (IOException e) {
                    log.warn("send failed: " + e.getClass().getSimpleName());
                    close();
                }
            }
        }

        // -----------------------------------------------------------------------------------
        // Reading
        // -----------------------------------------------------------------------------------

        private void loop() throws IOException {
            long idleNs = config.idleTimeoutMs * 1_000_000L;
            long pingNs = config.pingAfterMs * 1_000_000L;
            long tickMs = Math.max(10L, Math.min(config.pingAfterMs, config.idleTimeoutMs) / 3L);
            socket.setSoTimeout((int) Math.min(Integer.MAX_VALUE, tickMs));
            while (running && !closed) {
                byte[] payload;
                try {
                    payload = Frames.read(in, Limits.MAX_FRAME);
                } catch (Frames.IdleTimeoutException e) {
                    long now = System.nanoTime();
                    if (now - lastRxNs >= idleNs) {
                        log.info("idle timeout");
                        return;
                    }
                    if (now - lastActivityNs >= pingNs && now - lastPingNs >= pingNs) {
                        lastPingNs = now;
                        pingCounter++;
                        write(Message.ping(pingCounter));
                    }
                    continue;
                } catch (ProtocolException e) {
                    boolean tooLarge = e.getMessage() != null && e.getMessage().contains("too large");
                    sendQuiet(Message.error(tooLarge ? "too_large" : "bad_request", null));
                    return;
                }
                if (payload == null) {
                    return;
                }
                lastRxNs = System.nanoTime();
                lastActivityNs = lastRxNs;
                Message m;
                try {
                    m = Message.parse(payload);
                } catch (ProtocolException e) {
                    sendQuiet(Message.error("bad_request", null));
                    return;
                }
                if (!dispatch(m)) {
                    return;
                }
            }
        }

        /** Handles one message. Returns false when the connection must close. */
        private boolean dispatch(Message m) throws IOException {
            switch (m.type) {
                case PING:
                    write(Message.pong(m.n));
                    return true;
                case PONG:
                    return true;
                case SET_IMAGE_SYNC:
                    return handleSetImageSync(m);
                case IMAGE_SYNC_STATE:
                    return violation();
                case CLIP_TEXT:
                    if (rx != null) {
                        return violation();
                    }
                    return handleText(m);
                case CLIP_IMAGE_META:
                    rx = new ImageRx(m);
                    return true;
                case IMAGE_CHUNK:
                    return handleChunk(m);
                case ACK:
                    try {
                        listener.onAck(desktop, m.id);
                    } catch (RuntimeException e) {
                        listenerFailed(e);
                    }
                    return true;
                case REVOKE:
                    synchronized (authLock) {
                        store.remove(desktop.desktopId);
                    }
                    log.info("revoked by the desktop");
                    try {
                        listener.onRevoked(desktop.desktopId);
                    } catch (RuntimeException e) {
                        listenerFailed(e);
                    }
                    return false;
                case ERROR:
                    try {
                        listener.onPeerError(desktop, m.code, m.message);
                    } catch (RuntimeException e) {
                        listenerFailed(e);
                    }
                    return !"bad_request".equals(m.code);
                default:
                    return violation();
            }
        }

        private boolean handleSetImageSync(Message m) {
            if (!supportsImageSettings) {
                return violation();
            }
            ImageSyncUpdate update;
            synchronized (imageSyncStateLock) {
                boolean confirmed;
                try {
                    confirmed = listener.onSetImageSync(desktop, m.enabled);
                } catch (RuntimeException e) {
                    listenerFailed(e);
                    return true;
                }
                synchronized (lock) {
                    imageSyncEnabled = confirmed;
                    long seq = ++imageSyncSeq;
                    update = new ImageSyncUpdate(confirmed, seq, capableActiveSessionsLocked());
                }
            }
            broadcastImageSyncUpdate(update);
            return true;
        }

        private boolean violation() {
            sendQuiet(Message.error("bad_request", null));
            return false;
        }

        private boolean handleText(Message m) throws IOException {
            if (!Hex.sha256HexOfText(m.text).equals(m.hash)) {
                write(Message.error("bad_hash", null));
                return true;
            }
            return deliver(m, null);
        }

        private boolean handleChunk(Message m) throws IOException {
            ImageRx r = rx;
            if (r == null || !r.meta.id.equals(m.id) || m.index != r.nextIndex) {
                return violation();
            }
            byte[] bytes = B64U.decodeOrNull(m.data);
            if (bytes == null || bytes.length == 0 || bytes.length > Limits.MAX_CHUNK_BYTES) {
                return violation();
            }
            r.total += bytes.length;
            r.nextIndex++;
            long remaining = r.meta.chunks - r.nextIndex;
            if (r.total > r.meta.size || r.meta.size - r.total < remaining) {
                return violation();
            }
            r.buffer.write(bytes, 0, bytes.length);
            if (remaining > 0) {
                return true;
            }
            rx = null;
            if (r.total != r.meta.size) {
                return violation();
            }
            byte[] image = r.buffer.toByteArray();
            if (!Hex.sha256Hex(image).equals(r.meta.hash)) {
                write(Message.error("bad_hash", null));
                return true;
            }
            return deliver(r.meta, image);
        }

        /** Applies a received clip, then sends ACK. {@code image} is null for a text clip. */
        private boolean deliver(Message m, byte[] image) throws IOException {
            if (!running || closed || desktop == null || !opened) {
                return false;
            }
            boolean skip = !markSeen(m.id) || identity.deviceId().equals(m.origin)
                    || (image != null && !isImageSyncEnabled());
            if (!skip) {
                try {
                    if (image == null) {
                        listener.onClipText(desktop, m.id, m.origin, m.hash, m.ts, m.text);
                    } else {
                        listener.onClipImage(desktop, m.id, m.origin, m.hash, m.ts, m.mime,
                                (int) m.width, (int) m.height, image);
                    }
                } catch (RuntimeException e) {
                    listenerFailed(e);
                    return true;
                }
            }
            write(Message.ack(m.id));
            return true;
        }
    }
}
