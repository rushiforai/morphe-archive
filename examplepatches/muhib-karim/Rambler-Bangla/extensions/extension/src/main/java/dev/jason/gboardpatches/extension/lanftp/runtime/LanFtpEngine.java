package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;
import java.net.*;
import java.nio.channels.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpFileSystemFactory;

public final class LanFtpEngine implements AutoCloseable {
    private static final int MAX_ACTIVE_TRANSFERS = 2;
    private static final int MAX_PEER_LOGIN_FAILURES_PER_MINUTE = 5, MAX_GLOBAL_LOGIN_FAILURES_PER_MINUTE = 20;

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

    public LanFtpEngine(LanFtpServerConfig cfg, String addr, FtpFileSystemFactory fs) { this(cfg, addr, fs, LanFtpActivityObserver.NONE); }

    public LanFtpEngine(LanFtpServerConfig cfg, String addr, FtpFileSystemFactory fs, LanFtpActivityObserver observer) {
        this.config = Objects.requireNonNull(cfg, "config");
        if (addr == null || addr.trim().isEmpty()) throw new IllegalArgumentException("bindAddress is empty");
        this.bindAddress = addr;
        this.fileSystemFactory = Objects.requireNonNull(fs, "fileSystemFactory");
        this.activityObserver = observer == null ? LanFtpActivityObserver.NONE : observer;
    }

    public void start() throws IOException {
        synchronized (lifecycleLock) {
            if (!startAllowed.get()) throw new IOException("LAN FTP engine generation was quiesced");
            if (controlServerChannel != null && controlServerChannel.isOpen()) return;
            InetAddress bindInetAddress = InetAddress.getByName(bindAddress);
            if (bindInetAddress.isAnyLocalAddress()) throw new IllegalArgumentException("Wildcard LAN FTP bindAddress is not allowed: " + bindAddress);
            LanFtpTransferCoordinator configuredTransfers = new LanFtpTransferCoordinator(activityObserver, MAX_ACTIVE_TRANSFERS);
            LanFtpUserManager users = new LanFtpUserManager(config.username(), config.password(), config.allowAnonymous(), config.readOnly(), config.idleTimeoutSeconds(), config.maxSessions());
            LanFtpLoginRateLimiter limiter = new LanFtpLoginRateLimiter(MAX_PEER_LOGIN_FAILURES_PER_MINUTE, MAX_GLOBAL_LOGIN_FAILURES_PER_MINUTE, 60_000L);
            LanFtpConnectionAdmissionFilter admission = new LanFtpConnectionAdmissionFilter(config.maxSessions());
            LanFtpCommandDispatcher dispatcher = new LanFtpCommandDispatcher(configuredTransfers);
            ThreadPoolExecutor exec = new LanFtpSessionExecutor(Math.max(4, config.maxSessions() * 2));
            Set<LanFtpSession> sessions = ConcurrentHashMap.newKeySet();
            Set<UUID> loggedIn = ConcurrentHashMap.newKeySet();
            ServerSocketChannel ch = null; Selector sel = null; Thread acc = null;
            try {
                ch = ServerSocketChannel.open(); ch.configureBlocking(false); ch.socket().setReuseAddress(true);
                ch.socket().bind(new InetSocketAddress(bindInetAddress, config.controlPort()), Math.max(8, config.maxSessions() * 2));
                sel = Selector.open(); ch.register(sel, SelectionKey.OP_ACCEPT);
                controlServerChannel = ch; controlSelector = sel; activeSessions = sessions; loggedInSessions = loggedIn;
                transferCoordinator = configuredTransfers; sessionExecutor = exec;
                final ServerSocketChannel lc = ch; final Selector ls = sel;
                acc = new Thread(() -> acceptLoop(lc, ls, bindInetAddress, users, limiter, admission, dispatcher, configuredTransfers, exec, sessions, loggedIn), "LanFtpAcceptor");
                acc.setDaemon(true); acceptThread = acc; acc.start();
                if (!startAllowed.get()) {
                    clearState(); quiesceResources(ch, sel, sessions, configuredTransfers, exec);
                    closeTransfers(configuredTransfers); stopServer(ch, sel, sessions, exec, acc);
                    throw new IOException("LAN FTP engine generation was quiesced");
                }
            } catch (Throwable t) {
                clearState(); closeTransfers(configuredTransfers); stopServer(ch, sel, sessions, exec, acc);
                if (t instanceof IOException io) throw io;
                throw new IOException("Could not start LAN FTP server: " + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
            }
        }
    }

    public void stop() {
        synchronized (lifecycleLock) {
            long epoch = quiesceEpoch.get(); boolean restore = startAllowed.compareAndSet(true, false);
            ServerSocketChannel ch = controlServerChannel; Selector sel = controlSelector; Thread acc = acceptThread;
            Set<LanFtpSession> sessions = activeSessions; Set<UUID> logged = loggedInSessions;
            LanFtpTransferCoordinator currentTransfers = transferCoordinator; ThreadPoolExecutor exec = sessionExecutor;
            clearState(); quiesceResources(ch, sel, sessions, currentTransfers, exec);
            closeTransfers(currentTransfers); stopServer(ch, sel, sessions, exec, acc);
            if (logged != null && !logged.isEmpty()) { logged.clear(); try { activityObserver.onSessionCountChanged(0); } catch (Throwable ignored) {} }
            if (restore && quiesceEpoch.get() == epoch) startAllowed.set(true);
        }
    }

    public void quiesce() { quiesceEpoch.incrementAndGet(); startAllowed.set(false); quiesceResources(controlServerChannel, controlSelector, activeSessions, transferCoordinator, sessionExecutor); }
    public boolean isStopped() { ServerSocketChannel c = controlServerChannel; return c == null || !c.isOpen(); }
    public int connectedClientCount() { Set<LanFtpSession> s = activeSessions; return s == null || isStopped() ? 0 : s.size(); }

    public boolean kickSession(UUID sessionId) {
        Set<LanFtpSession> s = sessionId == null ? null : activeSessions;
        if (s == null) return false;
        for (LanFtpSession cur : s) if (sessionId.equals(cur.getSessionId())) { try { cur.closeNow(); return true; } catch (Throwable ignored) { return false; } }
        return false;
    }

    public List<LanFtpSessionInfo> sessionInfos() {
        Set<LanFtpSession> s = activeSessions;
        if (s == null || isStopped()) return Collections.emptyList();
        List<LanFtpSessionInfo> res = new ArrayList<>();
        for (LanFtpSession cur : s) if (cur.isLoggedIn()) res.add(cur.toSessionInfo());
        return Collections.unmodifiableList(res);
    }

    @Override public void close() { stop(); }
    static LanFtpCommandDispatcher buildCommandDispatcher(LanFtpTransferCoordinator t) { return new LanFtpCommandDispatcher(t); }

    private void clearState() { controlServerChannel = null; controlSelector = null; acceptThread = null; activeSessions = null; loggedInSessions = null; transferCoordinator = null; sessionExecutor = null; }

    private void acceptLoop(ServerSocketChannel ch, Selector sel, InetAddress bindAddr, LanFtpUserManager users,
            LanFtpLoginRateLimiter limiter, LanFtpConnectionAdmissionFilter adm, LanFtpCommandDispatcher disp,
            LanFtpTransferCoordinator tx, ThreadPoolExecutor exec, Set<LanFtpSession> sessions, Set<UUID> loggedIn) {
        while (startAllowed.get() && ch.isOpen() && sel.isOpen() && !Thread.currentThread().isInterrupted()) {
            try { sel.select(); sel.selectedKeys().clear(); } catch (ClosedSelectorException | IOException e) { break; }
            while (startAllowed.get() && ch.isOpen()) {
                SocketChannel client; try { client = ch.accept(); } catch (IOException e) { return; }
                if (client == null) break;
                if (!startAllowed.get() || !ch.isOpen()) { closeQuietly(client); return; }
                try { client.configureBlocking(true); } catch (IOException e) { closeQuietly(client); continue; }
                Socket sock = client.socket();
                LanFtpSession session = new LanFtpSession(sock, bindAddr, config, users, fileSystemFactory, tx, limiter, activityObserver, disp, passivePortCursor, sessions, loggedIn);
                if (!adm.accept(session)) { closeQuietly(sock); continue; }
                sessions.add(session);
                try { exec.execute(session); }
                catch (RejectedExecutionException rej) { sessions.remove(session); LanFtpConnectionAdmissionFilter.release(session); closeQuietly(sock); }
            }
        }
    }

    private static void closeSessions(Set<LanFtpSession> sessions) {
        if (sessions != null) for (LanFtpSession s : new ArrayList<>(sessions)) { try { s.closeNow(); } catch (Throwable ignored) {} }
    }

    private static void stopServer(ServerSocketChannel ch, Selector sel, Set<LanFtpSession> sessions, ThreadPoolExecutor exec, Thread acc) {
        closeQuietly(ch); closeQuietly(sel); closeSessions(sessions);
        shutdownExecutor(exec, true);
        if (acc != null && acc != Thread.currentThread()) {
            try { acc.join(5_000L); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } catch (Throwable ignored) {}
        }
    }

    private static void quiesceResources(ServerSocketChannel ch, Selector sel, Set<LanFtpSession> sessions,
            LanFtpTransferCoordinator currentTransfers, ThreadPoolExecutor currentSessionExecutor) {
        closeQuietly(ch); closeQuietly(sel);
        if (currentSessionExecutor != null) {
            try {
                currentSessionExecutor.shutdownNow();
            } catch (Throwable ignored) {
            }
        }
        closeSessions(sessions);
        if (currentTransfers != null) {
            try {
                currentTransfers.quiesce();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void shutdownExecutor(ThreadPoolExecutor exec, boolean await) {
        if (exec == null) return;
        try { exec.shutdownNow(); } catch (Throwable ignored) {}
        if (await) try { exec.awaitTermination(5L, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } catch (Throwable ignored) {}
    }

    private static void closeTransfers(LanFtpTransferCoordinator t) { if (t != null) try { t.close(); } catch (Throwable ignored) {} }
    private static void closeQuietly(AutoCloseable c) { if (c != null) try { c.close(); } catch (Throwable ignored) {} }
}
