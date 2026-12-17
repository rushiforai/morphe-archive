package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongConsumer;

import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpFile;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpFileSystemFactory;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpFileSystemView;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpUser;

/** Per-connection pure-Java FTP control session and passive data socket manager. */
final class LanFtpSession implements Runnable {
    private static final int MAX_CONTROL_LINE_BYTES = 8192;
    private static final int DATA_CONNECTION_IDLE_MILLIS = 60_000;
    private static final int CONTROL_READ_SLICE_MILLIS = 30_000;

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
    private final Object writeLock = new Object();
    private final Object dataLock = new Object();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final AtomicReference<LanFtpConnectionAdmissionFilter.Admission> admission =
            new AtomicReference<>();

    private OutputStream controlOutput;
    private String pendingUsername;
    private FtpUser authenticatedUser;
    private FtpFileSystemView fileSystemView;
    private volatile boolean loggedIn;
    private volatile boolean disconnectRequested;
    private volatile long loginTimeMillis;
    private volatile long lastActivityMillis = System.currentTimeMillis();
    private int loginFailures;
    private long fileOffset;
    private FtpFile renameFrom;

    private ServerSocket passiveServerSocket;
    private Socket activeDataSocket;

    private volatile String activeCommand = "IDLE";
    private volatile String activePath = "";
    private volatile String activeDirection = "idle";
    private volatile long bytesTransferred;
    private volatile long totalBytes = -1L;
    private volatile long bytesPerSecond;
    private volatile long speedSampleNanos = -1L;
    private volatile LongConsumer progressCallback;

    LanFtpSession(
            Socket controlSocket,
            InetAddress bindAddress,
            LanFtpServerConfig config,
            LanFtpUserManager userManager,
            FtpFileSystemFactory fileSystemFactory,
            LanFtpTransferCoordinator transfers,
            LanFtpLoginRateLimiter loginRateLimiter,
            LanFtpActivityObserver observer,
            LanFtpCommandDispatcher dispatcher,
            AtomicInteger passivePortCursor,
            Set<LanFtpSession> activeSessions,
            Set<UUID> loggedInSessions) {
        this.controlSocket = controlSocket;
        this.bindAddress = bindAddress;
        this.config = config;
        this.userManager = userManager;
        this.fileSystemFactory = fileSystemFactory;
        this.transfers = transfers;
        this.loginRateLimiter = loginRateLimiter;
        this.observer = observer == null ? LanFtpActivityObserver.NONE : observer;
        this.dispatcher = dispatcher;
        this.passivePortCursor = passivePortCursor;
        this.activeSessions = activeSessions;
        this.loggedInSessions = loggedInSessions;
        InetAddress remote = controlSocket.getInetAddress();
        this.peerHostAddress = remote == null ? "unknown" : remote.getHostAddress();
    }

    @Override
    public void run() {
        try {
            controlSocket.setTcpNoDelay(true);
            int idleMillis = config.idleTimeoutSeconds() * 1000;
            controlSocket.setSoTimeout(Math.min(idleMillis, CONTROL_READ_SLICE_MILLIS));
            BufferedInputStream input = new BufferedInputStream(
                    controlSocket.getInputStream(), 4096);
            controlOutput = controlSocket.getOutputStream();

            writeReply(220, "Service ready for new user.");
            byte[] lineBuffer = new byte[MAX_CONTROL_LINE_BYTES];
            CharsetDecoder utf8Decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);

            while (!closed.get() && !disconnectRequested
                    && !Thread.currentThread().isInterrupted()) {
                LineReadResult read = readControlLine(input, lineBuffer, idleMillis);
                if (read.eof) {
                    break;
                }
                if (read.tooLong) {
                    writeReply(500, "Syntax error, command line too long.");
                    break;
                }
                touch();
                String line;
                try {
                    CharBuffer decoded = utf8Decoder.decode(
                            ByteBuffer.wrap(lineBuffer, 0, read.length));
                    utf8Decoder.reset();
                    line = decoded.toString();
                } catch (CharacterCodingException malformed) {
                    utf8Decoder.reset();
                    writeReply(501, "Invalid UTF-8 sequence in command.");
                    continue;
                }
                if (containsControlCharacters(line)) {
                    writeReply(501, "Invalid control character in command.");
                    continue;
                }
                dispatcher.dispatch(this, line);
            }
        } catch (SocketTimeoutException timeout) {
            if (!closed.get()) {
                writeReply(421, "Service not available, closing control connection.");
            }
        } catch (IOException ignored) {
            // Peer closed or socket was closed by stop/quiesce/kick.
        } catch (Throwable ignored) {
            // Fail-closed containment boundary for any session-worker failure.
        } finally {
            cleanupSession();
        }
    }

    private LineReadResult readControlLine(BufferedInputStream input, byte[] buffer,
            int idleMillis) throws IOException {
        int len = 0;
        while (!closed.get()) {
            int value;
            try {
                value = input.read();
            } catch (SocketTimeoutException sliceTimeout) {
                if (transfers.hasActiveTransfer(sessionId)
                        || (System.currentTimeMillis() - lastActivityMillis) < idleMillis) {
                    continue;
                }
                throw sliceTimeout;
            }
            if (value == -1) {
                return len == 0 ? LineReadResult.EOF : LineReadResult.line(len);
            }
            if (value == 0xFF) {
                // Skip Telnet IAC sequences (RFC 959 ABOR synch) without swallowing CRLF.
                input.mark(2);
                int command = input.read();
                if (command == -1) {
                    return len == 0 ? LineReadResult.EOF : LineReadResult.line(len);
                }
                if (command == '\r' || command == '\n') {
                    input.reset();
                } else if (command >= 251 && command <= 254) {
                    input.mark(1);
                    int option = input.read();
                    if (option == '\r' || option == '\n') {
                        input.reset();
                    }
                    continue;
                } else if (command == 0xFF) {
                    // Escaped literal 0xFF falls through to byte append below.
                } else {
                    continue;
                }
            }
            if (value == '\n') {
                if (len > 0 && buffer[len - 1] == '\r') {
                    len--;
                }
                return LineReadResult.line(len);
            }
            if (len >= buffer.length) {
                return LineReadResult.TOO_LONG;
            }
            buffer[len++] = (byte) value;
        }
        return LineReadResult.EOF;
    }

    private void cleanupSession() {
        activeSessions.remove(this);
        boolean wasLoggedIn = loggedInSessions.remove(sessionId);
        if (wasLoggedIn) {
            notifySessionCount();
        }
        try {
            transfers.cancelAndAwait(sessionId, 5_000L);
        } catch (Throwable ignored) {
            // Best-effort worker cleanup before closing descriptors.
        }
        closeNow();
        FtpFileSystemView view = fileSystemView;
        fileSystemView = null;
        if (view != null) {
            try {
                view.dispose();
            } catch (Throwable ignored) {
                // Session teardown remains fail-closed.
            }
        }
        try {
            LanFtpConnectionAdmissionFilter.release(this);
        } catch (Throwable ignored) {
            // Admission cleanup is fail-closed.
        }
    }

    UUID getSessionId() {
        return sessionId;
    }

    InetAddress getLocalAddress() {
        return controlSocket.getLocalAddress();
    }

    InetAddress getRemoteAddress() {
        return controlSocket.getInetAddress();
    }

    String getPeerHostAddress() {
        return peerHostAddress;
    }

    LanFtpServerConfig getConfig() {
        return config;
    }

    LanFtpUserManager getUserManager() {
        return userManager;
    }

    FtpFileSystemFactory getFileSystemFactory() {
        return fileSystemFactory;
    }

    LanFtpTransferCoordinator getTransfers() {
        return transfers;
    }

    LanFtpLoginRateLimiter getLoginRateLimiter() {
        return loginRateLimiter;
    }

    boolean isLoggedIn() {
        return loggedIn;
    }

    FtpUser getUser() {
        return authenticatedUser;
    }

    FtpFileSystemView getFileSystemView() {
        return fileSystemView;
    }

    String getPendingUsername() {
        return pendingUsername;
    }

    void setPendingUsername(String pendingUsername) {
        this.pendingUsername = pendingUsername;
    }

    int incrementLoginFailures() {
        loginFailures++;
        return loginFailures;
    }

    void completeLogin(FtpUser user, FtpFileSystemView view) {
        this.authenticatedUser = user;
        this.fileSystemView = view;
        this.pendingUsername = null;
        this.loginFailures = 0;
        long now = System.currentTimeMillis();
        this.loginTimeMillis = now;
        this.lastActivityMillis = now;
        this.loggedIn = true;
        if (loggedInSessions.add(sessionId)) {
            notifySessionCount();
        }
    }

    boolean hasMaxLoggedInCapacity() {
        return !loggedInSessions.contains(sessionId)
                && loggedInSessions.size() >= config.maxSessions();
    }

    long getFileOffset() {
        return fileOffset;
    }

    void setFileOffset(long fileOffset) {
        this.fileOffset = fileOffset;
    }

    FtpFile getRenameFrom() {
        return renameFrom;
    }

    void setRenameFrom(FtpFile renameFrom) {
        this.renameFrom = renameFrom;
    }

    FtpFile consumeRenameFrom() {
        FtpFile source = renameFrom;
        renameFrom = null;
        return source;
    }

    void clearRenameState() {
        renameFrom = null;
    }

    void resetState() {
        fileOffset = 0L;
        renameFrom = null;
    }

    void touch() {
        lastActivityMillis = System.currentTimeMillis();
    }

    boolean attachAdmission(LanFtpConnectionAdmissionFilter.Admission token) {
        return admission.compareAndSet(null, token);
    }

    LanFtpConnectionAdmissionFilter.Admission detachAdmission() {
        return admission.getAndSet(null);
    }

    boolean hasPassiveEndpoint() {
        synchronized (dataLock) {
            return passiveServerSocket != null && !passiveServerSocket.isClosed();
        }
    }

    int openPassiveSocket() throws IOException {
        closeDataConnection();
        int start = config.passivePortStart();
        int end = config.passivePortEnd();
        int count = (end - start) + 1;
        int offset = Math.floorMod(passivePortCursor.getAndIncrement(), count);
        IOException lastFailure = null;
        for (int attempt = 0; attempt < count; attempt++) {
            int port = start + ((offset + attempt) % count);
            ServerSocket candidate = new ServerSocket();
            try {
                candidate.setReuseAddress(true);
                candidate.setSoTimeout(DATA_CONNECTION_IDLE_MILLIS);
                candidate.bind(new InetSocketAddress(bindAddress, port), 4);
                synchronized (dataLock) {
                    if (closed.get()) {
                        closeQuietly(candidate);
                        throw new IOException("FTP session is closed");
                    }
                    passiveServerSocket = candidate;
                }
                return candidate.getLocalPort();
            } catch (IOException failure) {
                lastFailure = failure;
                closeQuietly(candidate);
            }
        }
        throw new IOException("Could not bind a passive FTP data port", lastFailure);
    }

    LanFtpDataConnection openDataConnection() throws IOException {
        ServerSocket listener;
        synchronized (dataLock) {
            listener = passiveServerSocket;
            passiveServerSocket = null;
        }
        if (listener == null || listener.isClosed()) {
            throw new IOException("No passive FTP listener is open");
        }
        Socket dataSocket = null;
        try {
            dataSocket = listener.accept();
        } finally {
            closeQuietly(listener);
        }
        InetAddress controlPeer = controlSocket.getInetAddress();
        InetAddress dataPeer = dataSocket.getInetAddress();
        if (controlPeer == null || dataPeer == null
                || !Arrays.equals(controlPeer.getAddress(), dataPeer.getAddress())) {
            closeQuietly(dataSocket);
            throw new IOException("Passive data connection rejected: peer IP mismatch");
        }
        dataSocket.setSoTimeout(DATA_CONNECTION_IDLE_MILLIS);
        dataSocket.setTcpNoDelay(true);
        synchronized (dataLock) {
            if (closed.get()) {
                closeQuietly(dataSocket);
                throw new IOException("FTP session closed while opening data socket");
            }
            activeDataSocket = dataSocket;
        }
        return new LanFtpDataConnection(dataSocket);
    }

    void closeDataConnection() {
        ServerSocket listener;
        Socket data;
        synchronized (dataLock) {
            listener = passiveServerSocket;
            passiveServerSocket = null;
            data = activeDataSocket;
            activeDataSocket = null;
        }
        closeQuietly(data);
        closeQuietly(listener);
    }

    void closeNow() {
        closed.set(true);
        closeDataConnection();
        closeQuietly(controlSocket);
    }

    void requestDisconnect() {
        disconnectRequested = true;
    }

    void writeReply(int code, String message) {
        OutputStream output = controlOutput;
        if (output == null || closed.get()) {
            return;
        }
        String safe = message == null ? "" : message;
        String[] lines = safe.split("\n", -1);
        StringBuilder formatted = new StringBuilder(safe.length() + 16);
        if (lines.length <= 1) {
            formatted.append(code).append(' ')
                    .append(stripCr(lines.length == 0 ? "" : lines[0]))
                    .append("\r\n");
        } else {
            for (int index = 0; index < lines.length - 1; index++) {
                formatted.append(code).append('-')
                        .append(stripCr(lines[index]))
                        .append("\r\n");
            }
            formatted.append(code).append(' ')
                    .append(stripCr(lines[lines.length - 1]))
                    .append("\r\n");
        }
        byte[] bytes = formatted.toString().getBytes(StandardCharsets.UTF_8);
        synchronized (writeLock) {
            if (closed.get()) {
                return;
            }
            try {
                output.write(bytes);
                output.flush();
            } catch (IOException ignored) {
                // Control socket is closing or peer disconnected.
            }
        }
    }

    void beginTransferState(String command, String path, String direction,
            long totalBytes, LongConsumer callback) {
        this.activeCommand = command == null ? "" : command;
        this.activePath = path == null ? "" : path;
        this.activeDirection = direction == null ? "" : direction;
        this.bytesTransferred = 0L;
        this.totalBytes = Math.max(-1L, totalBytes);
        this.bytesPerSecond = 0L;
        this.speedSampleNanos = System.nanoTime();
        this.progressCallback = callback;
    }

    void publishTransferredBytes(long bytes) {
        long safeBytes = Math.max(0L, bytes);
        this.bytesTransferred = safeBytes;
        touch();
        LongConsumer callback = progressCallback;
        if (callback != null) {
            callback.accept(safeBytes);
        }
    }

    void publishSpeed(long bytesPerSecond, long sampleNanos) {
        this.bytesPerSecond = Math.max(0L, bytesPerSecond);
        this.speedSampleNanos = sampleNanos;
    }

    void markIdleState() {
        this.progressCallback = null;
        this.activeCommand = "IDLE";
        this.activeDirection = "idle";
        this.totalBytes = -1L;
        this.bytesPerSecond = 0L;
        this.speedSampleNanos = -1L;
    }

    LanFtpSessionInfo toSessionInfo() {
        long speed = currentBytesPerSecond();
        return new LanFtpSessionInfo(
                sessionId.toString(),
                peerHostAddress,
                loginTimeMillis,
                lastActivityMillis,
                activeCommand,
                activePath,
                activeDirection,
                bytesTransferred,
                totalBytes,
                speed);
    }

    private long currentBytesPerSecond() {
        long sampleNanos = speedSampleNanos;
        if (sampleNanos < 0L || System.nanoTime() - sampleNanos > 2_000_000_000L) {
            return 0L;
        }
        return bytesPerSecond;
    }

    private void notifySessionCount() {
        try {
            observer.onSessionCountChanged(loggedInSessions.size());
        } catch (Throwable ignored) {
            // Observer failure must never escape into the FTP control path.
        }
    }

    private static boolean containsControlCharacters(String line) {
        for (int index = 0; index < line.length(); index++) {
            char ch = line.charAt(index);
            if (ch < 0x20 && ch != '\t') {
                return true;
            }
        }
        return false;
    }

    private static String stripCr(String value) {
        return value.endsWith("\r") ? value.substring(0, value.length() - 1) : value;
    }

    private static void closeQuietly(Socket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Fail-closed cleanup.
            }
        }
    }

    private static void closeQuietly(ServerSocket serverSocket) {
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
                // Fail-closed cleanup.
            }
        }
    }

    private static final class LineReadResult {
        private static final LineReadResult EOF = new LineReadResult(true, false, 0);
        private static final LineReadResult TOO_LONG = new LineReadResult(false, true, 0);

        private final boolean eof;
        private final boolean tooLong;
        private final int length;

        private LineReadResult(boolean eof, boolean tooLong, int length) {
            this.eof = eof;
            this.tooLong = tooLong;
            this.length = length;
        }

        private static LineReadResult line(int length) {
            return new LineReadResult(false, false, length);
        }
    }
}
