package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.function.LongConsumer;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.*;

final class LanFtpSession implements Runnable {
    private static final int MAX_CONTROL_LINE_BYTES = 8192, DATA_CONNECTION_IDLE_MILLIS = 60_000, CONTROL_READ_SLICE_MILLIS = 30_000;

    private final UUID sessionId = UUID.randomUUID();
    private final Socket controlSocket;
    private final InetAddress bindAddress;
    private final String peerHostAddress;
    private final LanFtpServerConfig config;
    private final LanFtpUserManager userManager;
    private final FtpFileSystemFactory fileSystemFactory;
    private final LanFtpTransferCoordinator transfers;
    private final LanFtpLoginRateLimiter loginRateLimiter;
    private final LanFtpActivityObserver observer;
    private final LanFtpCommandDispatcher dispatcher;
    private final AtomicInteger passivePortCursor;
    private final Set<LanFtpSession> activeSessions;
    private final Set<UUID> loggedInSessions;
    private final Object writeLock = new Object(), dataLock = new Object();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final AtomicReference<LanFtpConnectionAdmissionFilter.Admission> admission = new AtomicReference<>();

    private OutputStream controlOutput;
    private String pendingUsername;
    private FtpUser authenticatedUser;
    private FtpFileSystemView fileSystemView;
    private volatile boolean loggedIn, disconnectRequested;
    private volatile long loginTimeMillis, lastActivityMillis = System.currentTimeMillis();
    private int loginFailures;
    private long fileOffset;
    private FtpFile renameFrom;
    private ServerSocket passiveServerSocket;
    private Socket activeDataSocket;
    private volatile String activeCommand = "IDLE", activePath = "", activeDirection = "idle";
    private volatile long bytesTransferred, totalBytes = -1L, bytesPerSecond, speedSampleNanos = -1L;
    private volatile LongConsumer progressCallback;

    LanFtpSession(Socket controlSocket, InetAddress bindAddress, LanFtpServerConfig config, LanFtpUserManager userManager,
            FtpFileSystemFactory fileSystemFactory, LanFtpTransferCoordinator transfers, LanFtpLoginRateLimiter loginRateLimiter,
            LanFtpActivityObserver observer, LanFtpCommandDispatcher dispatcher, AtomicInteger passivePortCursor,
            Set<LanFtpSession> activeSessions, Set<UUID> loggedInSessions) {
        this.controlSocket = controlSocket; this.bindAddress = bindAddress; this.config = config;
        this.userManager = userManager; this.fileSystemFactory = fileSystemFactory; this.transfers = transfers;
        this.loginRateLimiter = loginRateLimiter; this.observer = observer == null ? LanFtpActivityObserver.NONE : observer;
        this.dispatcher = dispatcher; this.passivePortCursor = passivePortCursor;
        this.activeSessions = activeSessions; this.loggedInSessions = loggedInSessions;
        InetAddress remote = controlSocket.getInetAddress();
        this.peerHostAddress = remote == null ? "unknown" : remote.getHostAddress();
    }

    @Override public void run() {
        try {
            controlSocket.setTcpNoDelay(true);
            int idleMillis = config.idleTimeoutSeconds() * 1000;
            controlSocket.setSoTimeout(Math.min(idleMillis, CONTROL_READ_SLICE_MILLIS));
            BufferedInputStream input = new BufferedInputStream(controlSocket.getInputStream(), 4096);
            controlOutput = controlSocket.getOutputStream();
            writeReply(220, "Service ready for new user.");
            byte[] buf = new byte[MAX_CONTROL_LINE_BYTES];
            CharsetDecoder utf8 = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT);
            while (!closed.get() && !disconnectRequested && !Thread.currentThread().isInterrupted()) {
                int len = readControlLine(input, buf, idleMillis);
                if (len == -1) break;
                if (len == -2) { writeReply(500, "Syntax error, command line too long."); break; }
                touch();
                String line;
                try { line = utf8.decode(ByteBuffer.wrap(buf, 0, len)).toString(); utf8.reset(); }
                catch (CharacterCodingException bad) { utf8.reset(); writeReply(501, "Invalid UTF-8 sequence in command."); continue; }
                if (containsControlCharacters(line)) { writeReply(501, "Invalid control character in command."); continue; }
                dispatcher.dispatch(this, line);
            }
        } catch (SocketTimeoutException timeout) {
            if (!closed.get()) writeReply(421, "Service not available, closing control connection.");
        } catch (IOException ignored) {
        } catch (Throwable ignored) {
        } finally { cleanupSession(); }
    }

    private int readControlLine(BufferedInputStream input, byte[] buf, int idleMillis) throws IOException {
        int len = 0;
        while (!closed.get()) {
            int val;
            try { val = input.read(); }
            catch (SocketTimeoutException slice) {
                if (transfers.hasActiveTransfer(sessionId) || (System.currentTimeMillis() - lastActivityMillis) < idleMillis) continue;
                throw slice;
            }
            if (val == -1) return len == 0 ? -1 : len;
            if (val == 0xFF) {
                input.mark(2); int cmd = input.read();
                if (cmd == -1) return len == 0 ? -1 : len;
                if (cmd == '\r' || cmd == '\n') input.reset();
                else if (cmd >= 251 && cmd <= 254) {
                    input.mark(1); int opt = input.read();
                    if (opt == '\r' || opt == '\n') input.reset();
                    continue;
                } else if (cmd != 0xFF) continue;
            }
            if (val == '\n') return len > 0 && buf[len - 1] == '\r' ? len - 1 : len;
            if (len >= buf.length) return -2;
            buf[len++] = (byte) val;
        }
        return -1;
    }

    private void cleanupSession() {
        activeSessions.remove(this);
        if (loggedInSessions.remove(sessionId)) { try { observer.onSessionCountChanged(loggedInSessions.size()); } catch (Throwable ignored) {} }
        try { transfers.cancelAndAwait(sessionId, 5_000L); } catch (Throwable ignored) {}
        closeNow();
        FtpFileSystemView v = fileSystemView; fileSystemView = null;
        if (v != null) { try { v.dispose(); } catch (Throwable ignored) {} }
        try { LanFtpConnectionAdmissionFilter.release(this); } catch (Throwable ignored) {}
    }

    UUID getSessionId() { return sessionId; } InetAddress getLocalAddress() { return controlSocket.getLocalAddress(); }
    InetAddress getRemoteAddress() { return controlSocket.getInetAddress(); } String getPeerHostAddress() { return peerHostAddress; }
    LanFtpServerConfig getConfig() { return config; } LanFtpUserManager getUserManager() { return userManager; }
    FtpFileSystemFactory getFileSystemFactory() { return fileSystemFactory; } LanFtpTransferCoordinator getTransfers() { return transfers; }
    LanFtpLoginRateLimiter getLoginRateLimiter() { return loginRateLimiter; } boolean isLoggedIn() { return loggedIn; }
    FtpUser getUser() { return authenticatedUser; } FtpFileSystemView getFileSystemView() { return fileSystemView; }
    String getPendingUsername() { return pendingUsername; } void setPendingUsername(String u) { this.pendingUsername = u; }
    int incrementLoginFailures() { return ++loginFailures; } long getFileOffset() { return fileOffset; }
    void setFileOffset(long off) { this.fileOffset = off; } FtpFile getRenameFrom() { return renameFrom; }
    void setRenameFrom(FtpFile r) { this.renameFrom = r; }
    FtpFile consumeRenameFrom() { FtpFile s = renameFrom; renameFrom = null; return s; }
    void clearRenameState() { renameFrom = null; } void resetState() { fileOffset = 0L; renameFrom = null; }
    void touch() { lastActivityMillis = System.currentTimeMillis(); }
    boolean attachAdmission(LanFtpConnectionAdmissionFilter.Admission t) { return admission.compareAndSet(null, t); }
    LanFtpConnectionAdmissionFilter.Admission detachAdmission() { return admission.getAndSet(null); }
    boolean hasPassiveEndpoint() { synchronized (dataLock) { return passiveServerSocket != null && !passiveServerSocket.isClosed(); } }

    void completeLogin(FtpUser user, FtpFileSystemView view) {
        this.authenticatedUser = user; this.fileSystemView = view; this.pendingUsername = null; this.loginFailures = 0;
        long now = System.currentTimeMillis(); this.loginTimeMillis = now; this.lastActivityMillis = now; this.loggedIn = true;
        if (loggedInSessions.add(sessionId)) { try { observer.onSessionCountChanged(loggedInSessions.size()); } catch (Throwable ignored) {} }
    }

    boolean hasMaxLoggedInCapacity() { return !loggedInSessions.contains(sessionId) && loggedInSessions.size() >= config.maxSessions(); }

    int openPassiveSocket() throws IOException {
        closeDataConnection();
        int start = config.passivePortStart(), end = config.passivePortEnd(), count = (end - start) + 1;
        int offset = Math.floorMod(passivePortCursor.getAndIncrement(), count);
        IOException last = null;
        for (int i = 0; i < count; i++) {
            ServerSocket candidate = new ServerSocket();
            try {
                candidate.setReuseAddress(true); candidate.setSoTimeout(DATA_CONNECTION_IDLE_MILLIS);
                candidate.bind(new InetSocketAddress(bindAddress, start + ((offset + i) % count)), 4);
                synchronized (dataLock) {
                    if (closed.get()) { closeQuietly(candidate); throw new IOException("FTP session is closed"); }
                    passiveServerSocket = candidate;
                }
                return candidate.getLocalPort();
            } catch (IOException f) { last = f; closeQuietly(candidate); }
        }
        throw new IOException("Could not bind a passive FTP data port", last);
    }

    LanFtpDataConnection openDataConnection() throws IOException {
        ServerSocket listener; synchronized (dataLock) { listener = passiveServerSocket; passiveServerSocket = null; }
        if (listener == null || listener.isClosed()) throw new IOException("No passive FTP listener is open");
        Socket data; try { data = listener.accept(); } finally { closeQuietly(listener); }
        InetAddress cp = controlSocket.getInetAddress(), dp = data.getInetAddress();
        if (cp == null || dp == null || !Arrays.equals(cp.getAddress(), dp.getAddress())) {
            closeQuietly(data); throw new IOException("Passive data connection rejected: peer IP mismatch");
        }
        data.setSoTimeout(DATA_CONNECTION_IDLE_MILLIS); data.setTcpNoDelay(true);
        synchronized (dataLock) {
            if (closed.get()) { closeQuietly(data); throw new IOException("FTP session closed while opening data socket"); }
            activeDataSocket = data;
        }
        return new LanFtpDataConnection(data);
    }

    void closeDataConnection() {
        ServerSocket l; Socket d;
        synchronized (dataLock) { l = passiveServerSocket; passiveServerSocket = null; d = activeDataSocket; activeDataSocket = null; }
        closeQuietly(d); closeQuietly(l);
    }

    void closeNow() { closed.set(true); closeDataConnection(); closeQuietly(controlSocket); }
    void requestDisconnect() { disconnectRequested = true; }

    void writeReply(int code, String msg) {
        OutputStream out = controlOutput;
        if (out == null || closed.get()) return;
        String safe = msg == null ? "" : msg;
        String[] lines = safe.split("\n", -1);
        StringBuilder fmt = new StringBuilder(safe.length() + 16);
        for (int i = 0; i < Math.max(1, lines.length) - 1; i++) fmt.append(code).append('-').append(stripCr(lines[i])).append("\r\n");
        fmt.append(code).append(' ').append(stripCr(lines.length == 0 ? "" : lines[lines.length - 1])).append("\r\n");
        byte[] bytes = fmt.toString().getBytes(StandardCharsets.UTF_8);
        synchronized (writeLock) {
            if (closed.get()) return;
            try { out.write(bytes); out.flush(); } catch (IOException ignored) {}
        }
    }

    void beginTransferState(String cmd, String path, String dir, long total, LongConsumer cb) {
        this.activeCommand = cmd == null ? "" : cmd; this.activePath = path == null ? "" : path;
        this.activeDirection = dir == null ? "" : dir; this.bytesTransferred = 0L;
        this.totalBytes = Math.max(-1L, total); this.bytesPerSecond = 0L;
        this.speedSampleNanos = System.nanoTime(); this.progressCallback = cb;
    }

    void publishTransferredBytes(long bytes) {
        long safe = Math.max(0L, bytes); this.bytesTransferred = safe; touch();
        LongConsumer cb = progressCallback; if (cb != null) cb.accept(safe);
    }

    void publishSpeed(long bps, long nanos) { this.bytesPerSecond = Math.max(0L, bps); this.speedSampleNanos = nanos; }

    void markIdleState() {
        this.progressCallback = null; this.activeCommand = "IDLE"; this.activeDirection = "idle";
        this.totalBytes = -1L; this.bytesPerSecond = 0L; this.speedSampleNanos = -1L;
    }

    LanFtpSessionInfo toSessionInfo() {
        long speed = (speedSampleNanos < 0L || System.nanoTime() - speedSampleNanos > 2_000_000_000L) ? 0L : bytesPerSecond;
        return new LanFtpSessionInfo(sessionId.toString(), peerHostAddress, loginTimeMillis, lastActivityMillis,
                activeCommand, activePath, activeDirection, bytesTransferred, totalBytes, speed);
    }

    private static boolean containsControlCharacters(String l) {
        for (int i = 0; i < l.length(); i++) if (l.charAt(i) < 0x20 && l.charAt(i) != '\t') return true;
        return false;
    }
    private static String stripCr(String v) { return v.endsWith("\r") ? v.substring(0, v.length() - 1) : v; }
    private static void closeQuietly(AutoCloseable c) { if (c != null) try { c.close(); } catch (Exception ignored) {} }
}
