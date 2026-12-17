package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.channels.ClosedSelectorException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpFileSystemFactory;

/** Zero-dependency pure-Java RFC 959/2428/3659 passive-only LAN FTP server engine. */
public final class LanFtpEngine implements AutoCloseable {
    private static final int MAX_ACTIVE_TRANSFERS = 2;
    private static final int MAX_PEER_LOGIN_FAILURES_PER_MINUTE = 5;
    private static final int MAX_GLOBAL_LOGIN_FAILURES_PER_MINUTE = 20;

    private final LanFtpServerConfig config;
    private final String bindAddress;
    private final FtpFileSystemFactory fileSystemFactory;
    private final LanFtpActivityObserver activityObserver;
    private final Object lifecycleLock = new Object();
    private final AtomicBoolean startAllowed = new AtomicBoolean(true);
    private final AtomicLong quiesceEpoch = new AtomicLong();
    private final AtomicInteger passivePortCursor = new AtomicInteger();

    private volatile ServerSocketChannel controlServerChannel;
    private volatile Selector controlSelector;
    private volatile Thread acceptThread;
    private volatile Set<LanFtpSession> activeSessions;
    private volatile Set<UUID> loggedInSessions;
    private volatile LanFtpTransferCoordinator transferCoordinator;
    private volatile ThreadPoolExecutor sessionExecutor;

    public LanFtpEngine(LanFtpServerConfig config, String bindAddress,
            FtpFileSystemFactory fileSystemFactory) {
        this(config, bindAddress, fileSystemFactory, LanFtpActivityObserver.NONE);
    }

    public LanFtpEngine(LanFtpServerConfig config, String bindAddress,
            FtpFileSystemFactory fileSystemFactory, LanFtpActivityObserver activityObserver) {
        this.config = Objects.requireNonNull(config, "config");
        this.bindAddress = requireAddress(bindAddress);
        this.fileSystemFactory = Objects.requireNonNull(
                fileSystemFactory, "fileSystemFactory");
        this.activityObserver = activityObserver == null
                ? LanFtpActivityObserver.NONE
                : activityObserver;
    }

    public void start() throws IOException {
        synchronized (lifecycleLock) {
            if (!startAllowed.get()) {
                throw new IOException("LAN FTP engine generation was quiesced");
            }
            if (controlServerChannel != null && controlServerChannel.isOpen()) {
                return;
            }
            InetAddress bindInetAddress = InetAddress.getByName(bindAddress);
            if (bindInetAddress.isAnyLocalAddress()) {
                throw new IllegalArgumentException(
                        "Wildcard LAN FTP bindAddress is not allowed: " + bindAddress);
            }
            LanFtpTransferCoordinator configuredTransfers =
                    new LanFtpTransferCoordinator(activityObserver, MAX_ACTIVE_TRANSFERS);
            LanFtpUserManager userManager = new LanFtpUserManager(
                    config.username(),
                    config.password(),
                    config.allowAnonymous(),
                    config.readOnly(),
                    config.idleTimeoutSeconds(),
                    config.maxSessions());
            LanFtpLoginRateLimiter loginRateLimiter = new LanFtpLoginRateLimiter(
                    MAX_PEER_LOGIN_FAILURES_PER_MINUTE,
                    MAX_GLOBAL_LOGIN_FAILURES_PER_MINUTE,
                    60_000L);
            LanFtpConnectionAdmissionFilter admissionFilter =
                    new LanFtpConnectionAdmissionFilter(config.maxSessions());
            LanFtpCommandDispatcher dispatcher =
                    new LanFtpCommandDispatcher(configuredTransfers);
            ThreadPoolExecutor configuredSessionExecutor =
                    new LanFtpSessionExecutor(sessionThreadCount());
            Set<LanFtpSession> configuredSessions = ConcurrentHashMap.newKeySet();
            Set<UUID> configuredLoggedIn = ConcurrentHashMap.newKeySet();
            ServerSocketChannel configuredChannel = null;
            Selector configuredSelector = null;
            Thread configuredAcceptThread = null;
            try {
                configuredChannel = ServerSocketChannel.open();
                configuredChannel.configureBlocking(false);
                configuredChannel.socket().setReuseAddress(true);
                configuredChannel.socket().bind(
                        new InetSocketAddress(bindInetAddress, config.controlPort()),
                        Math.max(8, config.maxSessions() * 2));
                configuredSelector = Selector.open();
                configuredChannel.register(configuredSelector, SelectionKey.OP_ACCEPT);

                controlServerChannel = configuredChannel;
                controlSelector = configuredSelector;
                activeSessions = configuredSessions;
                loggedInSessions = configuredLoggedIn;
                transferCoordinator = configuredTransfers;
                sessionExecutor = configuredSessionExecutor;
                final ServerSocketChannel loopChannel = configuredChannel;
                final Selector loopSelector = configuredSelector;
                configuredAcceptThread = new Thread(
                        () -> acceptLoop(
                                loopChannel,
                                loopSelector,
                                bindInetAddress,
                                userManager,
                                loginRateLimiter,
                                admissionFilter,
                                dispatcher,
                                configuredTransfers,
                                configuredSessionExecutor,
                                configuredSessions,
                                configuredLoggedIn),
                        "LanFtpAcceptor");
                configuredAcceptThread.setDaemon(true);
                acceptThread = configuredAcceptThread;
                configuredAcceptThread.start();
                if (!startAllowed.get()) {
                    controlServerChannel = null;
                    controlSelector = null;
                    acceptThread = null;
                    activeSessions = null;
                    loggedInSessions = null;
                    transferCoordinator = null;
                    sessionExecutor = null;
                    quiesceResources(
                            configuredChannel,
                            configuredSelector,
                            configuredSessions,
                            configuredTransfers,
                            configuredSessionExecutor);
                    closeTransfers(configuredTransfers);
                    stopServer(
                            configuredChannel,
                            configuredSelector,
                            configuredSessions,
                            configuredSessionExecutor,
                            configuredAcceptThread);
                    throw new IOException("LAN FTP engine generation was quiesced");
                }
            } catch (Throwable throwable) {
                controlServerChannel = null;
                controlSelector = null;
                acceptThread = null;
                activeSessions = null;
                loggedInSessions = null;
                transferCoordinator = null;
                sessionExecutor = null;
                closeTransfers(configuredTransfers);
                stopServer(
                        configuredChannel,
                        configuredSelector,
                        configuredSessions,
                        configuredSessionExecutor,
                        configuredAcceptThread);
                if (throwable instanceof IOException ioException) {
                    throw ioException;
                }
                throw new IOException(
                        "Could not start LAN FTP server: "
                                + throwable.getClass().getSimpleName()
                                + ": " + throwable.getMessage(),
                        throwable);
            }
        }
    }

    public void stop() {
        synchronized (lifecycleLock) {
            long observedQuiesceEpoch = quiesceEpoch.get();
            boolean restoreStart = startAllowed.compareAndSet(true, false);
            ServerSocketChannel currentChannel = controlServerChannel;
            Selector currentSelector = controlSelector;
            Thread currentAcceptThread = acceptThread;
            Set<LanFtpSession> currentSessions = activeSessions;
            Set<UUID> currentLoggedIn = loggedInSessions;
            LanFtpTransferCoordinator currentTransfers = transferCoordinator;
            ThreadPoolExecutor currentSessionExecutor = sessionExecutor;
            controlServerChannel = null;
            controlSelector = null;
            acceptThread = null;
            activeSessions = null;
            loggedInSessions = null;
            transferCoordinator = null;
            sessionExecutor = null;
            quiesceResources(
                    currentChannel,
                    currentSelector,
                    currentSessions,
                    currentTransfers,
                    currentSessionExecutor);
            closeTransfers(currentTransfers);
            stopServer(
                    currentChannel,
                    currentSelector,
                    currentSessions,
                    currentSessionExecutor,
                    currentAcceptThread);
            if (currentLoggedIn != null && !currentLoggedIn.isEmpty()) {
                currentLoggedIn.clear();
                try {
                    activityObserver.onSessionCountChanged(0);
                } catch (Throwable ignored) {
                    // Teardown observer containment.
                }
            }
            if (restoreStart && quiesceEpoch.get() == observedQuiesceEpoch) {
                startAllowed.set(true);
            }
        }
    }

    /** Immediately rejects new work and closes listeners/sockets without awaiting workers. */
    public void quiesce() {
        quiesceEpoch.incrementAndGet();
        startAllowed.set(false);
        quiesceResources(
                controlServerChannel,
                controlSelector,
                activeSessions,
                transferCoordinator,
                sessionExecutor);
    }

    public boolean isStopped() {
        ServerSocketChannel current = controlServerChannel;
        return current == null || !current.isOpen();
    }

    public int connectedClientCount() {
        Set<LanFtpSession> sessions = activeSessions;
        if (sessions == null || isStopped()) {
            return 0;
        }
        return sessions.size();
    }

    public boolean kickSession(UUID sessionId) {
        if (sessionId == null) {
            return false;
        }
        Set<LanFtpSession> sessions = activeSessions;
        if (sessions == null) {
            return false;
        }
        for (LanFtpSession session : sessions) {
            if (!sessionId.equals(session.getSessionId())) {
                continue;
            }
            try {
                session.closeNow();
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    public List<LanFtpSessionInfo> sessionInfos() {
        Set<LanFtpSession> sessions = activeSessions;
        if (sessions == null || isStopped()) {
            return List.of();
        }
        List<LanFtpSessionInfo> result = new ArrayList<>();
        for (LanFtpSession session : sessions) {
            if (session.isLoggedIn()) {
                result.add(session.toSessionInfo());
            }
        }
        return List.copyOf(result);
    }

    @Override
    public void close() {
        stop();
    }

    static LanFtpCommandDispatcher buildCommandDispatcher(LanFtpTransferCoordinator transfers) {
        return new LanFtpCommandDispatcher(transfers);
    }

    private int sessionThreadCount() {
        return Math.max(4, config.maxSessions() * 2);
    }

    private void acceptLoop(
            ServerSocketChannel serverChannel,
            Selector selector,
            InetAddress bindInetAddress,
            LanFtpUserManager userManager,
            LanFtpLoginRateLimiter loginRateLimiter,
            LanFtpConnectionAdmissionFilter admissionFilter,
            LanFtpCommandDispatcher dispatcher,
            LanFtpTransferCoordinator transfers,
            ThreadPoolExecutor executor,
            Set<LanFtpSession> sessions,
            Set<UUID> loggedIn) {
        while (startAllowed.get() && serverChannel.isOpen() && selector.isOpen()
                && !Thread.currentThread().isInterrupted()) {
            try {
                selector.select();
                selector.selectedKeys().clear();
            } catch (ClosedSelectorException | IOException closedOrFailed) {
                break;
            }
            while (startAllowed.get() && serverChannel.isOpen()) {
                SocketChannel clientChannel;
                try {
                    clientChannel = serverChannel.accept();
                } catch (IOException closedOrFailed) {
                    return;
                }
                if (clientChannel == null) {
                    break;
                }
                if (!startAllowed.get() || !serverChannel.isOpen()) {
                    closeChannelQuietly(clientChannel);
                    return;
                }
                try {
                    clientChannel.configureBlocking(true);
                } catch (IOException failed) {
                    closeChannelQuietly(clientChannel);
                    continue;
                }
                Socket clientSocket = clientChannel.socket();
                LanFtpSession session = new LanFtpSession(
                        clientSocket,
                        bindInetAddress,
                        config,
                        userManager,
                        fileSystemFactory,
                        transfers,
                        loginRateLimiter,
                        activityObserver,
                        dispatcher,
                        passivePortCursor,
                        sessions,
                        loggedIn);
                if (!admissionFilter.accept(session)) {
                    closeSocketQuietly(clientSocket);
                    continue;
                }
                sessions.add(session);
                try {
                    executor.execute(session);
                } catch (RejectedExecutionException rejected) {
                    sessions.remove(session);
                    LanFtpConnectionAdmissionFilter.release(session);
                    closeSocketQuietly(clientSocket);
                }
            }
        }
    }

    private static void closeSessions(Set<LanFtpSession> currentSessions) {
        if (currentSessions == null) {
            return;
        }
        for (LanFtpSession session : Set.copyOf(currentSessions)) {
            try {
                session.closeNow();
            } catch (Throwable ignored) {
                // Listener and executor shutdown remain fail-closed.
            }
        }
    }

    private static void stopServer(
            ServerSocketChannel currentChannel,
            Selector currentSelector,
            Set<LanFtpSession> currentSessions,
            ThreadPoolExecutor currentSessionExecutor,
            Thread currentAcceptThread) {
        closeChannelQuietly(currentChannel);
        closeSelectorQuietly(currentSelector);
        closeSessions(currentSessions);
        if (currentSessionExecutor != null) {
            try {
                currentSessionExecutor.shutdownNow();
            } catch (Throwable ignored) {
                // Continue into bounded executor termination wait.
            }
            try {
                currentSessionExecutor.awaitTermination(5L, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (Throwable ignored) {
                // Service shutdown is fail-closed and idempotent.
            }
        }
        if (currentAcceptThread != null && currentAcceptThread != Thread.currentThread()) {
            try {
                currentAcceptThread.join(5_000L);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (Throwable ignored) {
                // Accept thread teardown is bounded and fail-closed.
            }
        }
    }

    private static void quiesceResources(
            ServerSocketChannel currentChannel,
            Selector currentSelector,
            Set<LanFtpSession> currentSessions,
            LanFtpTransferCoordinator currentTransfers,
            ThreadPoolExecutor currentSessionExecutor) {
        closeChannelQuietly(currentChannel);
        closeSelectorQuietly(currentSelector);
        if (currentSessionExecutor != null) {
            try {
                currentSessionExecutor.shutdownNow();
            } catch (Throwable ignored) {
                // stopServer repeats both server and executor teardown.
            }
        }
        closeSessions(currentSessions);
        if (currentTransfers != null) {
            try {
                currentTransfers.quiesce();
            } catch (Throwable ignored) {
                // Continue closing the independently owned control executor.
            }
        }
    }

    private static void closeTransfers(LanFtpTransferCoordinator currentTransfers) {
        if (currentTransfers == null) {
            return;
        }
        try {
            currentTransfers.close();
        } catch (Throwable ignored) {
            // Server and control-executor teardown remain authoritative.
        }
    }

    private static void closeChannelQuietly(ServerSocketChannel channel) {
        if (channel == null) {
            return;
        }
        try {
            channel.close();
        } catch (Throwable ignored) {
            // Fail-closed cleanup.
        }
    }

    private static void closeChannelQuietly(SocketChannel channel) {
        if (channel == null) {
            return;
        }
        try {
            channel.close();
        } catch (Throwable ignored) {
            // Fail-closed cleanup.
        }
    }

    private static void closeSelectorQuietly(Selector selector) {
        if (selector == null) {
            return;
        }
        try {
            selector.close();
        } catch (Throwable ignored) {
            // Fail-closed cleanup.
        }
    }

    private static void closeSocketQuietly(Socket socket) {
        if (socket == null) {
            return;
        }
        try {
            socket.close();
        } catch (Throwable ignored) {
            // Fail-closed cleanup.
        }
    }

    private static String requireAddress(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("bindAddress is empty");
        }
        return value;
    }
}
