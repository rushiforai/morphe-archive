package app.dabrogost.extension.twitch.proxy;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Passively tracks the live connection state of the configured Twitch split-tunnel proxy by
 * observing real proxied playback-token, playlist, and ad-edge requests already made by Twitch.
 *
 * <p>Performs zero background pings, timers, or extra network traffic.
 */
public final class ProxyConnectionStatus {
    public enum State {
        /** Proxy is disabled or unconfigured in Twitch Settings. */
        DISABLED,
        /** Proxy is enabled and waiting for the next proxied request to complete. */
        STANDBY,
        /** Most recent proxied request succeeded through the active proxy. */
        CONNECTED,
        /** Most recent proxied request failed (excluding canceled requests). */
        ERROR
    }

    public static final class Snapshot {
        public final State state;
        public final String proxyRawUrl;
        public final String proxyHost;
        public final String protocolLabel;
        public final String errorSummary;
        public final long updatedAtMs;

        Snapshot(
                State state,
                String proxyRawUrl,
                String proxyHost,
                String protocolLabel,
                String errorSummary,
                long updatedAtMs
        ) {
            this.state = state;
            this.proxyRawUrl = proxyRawUrl;
            this.proxyHost = proxyHost;
            this.protocolLabel = protocolLabel;
            this.errorSummary = errorSummary;
            this.updatedAtMs = updatedAtMs;
        }
    }

    public interface Listener {
        void onProxyStatusChanged(Snapshot snapshot);
    }

    private static final CopyOnWriteArraySet<Listener> LISTENERS = new CopyOnWriteArraySet<>();

    private static volatile Snapshot current = new Snapshot(
            State.DISABLED,
            null,
            null,
            null,
            null,
            0L
    );

    private ProxyConnectionStatus() {
    }

    public static Snapshot getSnapshot() {
        return current;
    }

    public static void addListener(Listener listener) {
        if (listener != null) {
            LISTENERS.add(listener);
        }
    }

    public static void removeListener(Listener listener) {
        if (listener != null) {
            LISTENERS.remove(listener);
        }
    }

    /**
     * Synchronizes status with the currently active {@link ProxyConfig.ParsedProxy}.
     */
    public static void syncWithConfig(ProxyConfig.ParsedProxy activeProxy) {
        Snapshot toNotify = null;
        synchronized (ProxyConnectionStatus.class) {
            Snapshot prev = current;
            if (activeProxy == null) {
                if (prev.state != State.DISABLED || prev.proxyRawUrl != null) {
                    current = new Snapshot(
                            State.DISABLED,
                            null,
                            null,
                            null,
                            null,
                            System.currentTimeMillis()
                    );
                    toNotify = current;
                }
            } else {
                boolean sameProxy = activeProxy.rawUrl.equals(prev.proxyRawUrl);
                if (!sameProxy || prev.state == State.DISABLED) {
                    current = new Snapshot(
                            State.STANDBY,
                            activeProxy.rawUrl,
                            activeProxy.host,
                            protocolLabel(activeProxy),
                            null,
                            System.currentTimeMillis()
                    );
                    toNotify = current;
                }
            }
        }
        if (toNotify != null) {
            notifyListeners(toNotify);
        }
    }

    /**
     * Records that a real proxied request completed through {@code attemptedProxy}.
     * Stale completions from an older or now-disabled proxy configuration are ignored.
     */
    public static void recordSuccess(ProxyConfig.ParsedProxy attemptedProxy) {
        if (!matchesCurrentActiveProxy(attemptedProxy)) {
            return;
        }
        Snapshot toNotify = null;
        synchronized (ProxyConnectionStatus.class) {
            if (!matchesCurrentActiveProxy(attemptedProxy)) {
                return;
            }
            Snapshot prev = current;
            boolean alreadyConnected = prev.state == State.CONNECTED
                    && attemptedProxy.rawUrl.equals(prev.proxyRawUrl);
            current = new Snapshot(
                    State.CONNECTED,
                    attemptedProxy.rawUrl,
                    attemptedProxy.host,
                    protocolLabel(attemptedProxy),
                    null,
                    System.currentTimeMillis()
            );
            if (!alreadyConnected) {
                toNotify = current;
            }
        }
        if (toNotify != null) {
            notifyListeners(toNotify);
        }
    }

    /**
     * Records that a real proxied request failed through {@code attemptedProxy}.
     * Canceled calls and stale failures from an older or now-disabled proxy config are ignored.
     */
    public static void recordFailure(ProxyConfig.ParsedProxy attemptedProxy, Throwable error) {
        if (isCanceledError(error)) {
            return;
        }
        String summary = summarizeError(error);
        recordFailureSummary(attemptedProxy, summary);
    }

    public static void recordFailureSummary(
            ProxyConfig.ParsedProxy attemptedProxy,
            String summary
    ) {
        if (!matchesCurrentActiveProxy(attemptedProxy)) {
            return;
        }
        String cleanSummary = (summary == null || summary.trim().isEmpty())
                ? "Connection failed"
                : summary.trim();
        Snapshot toNotify = null;
        synchronized (ProxyConnectionStatus.class) {
            if (!matchesCurrentActiveProxy(attemptedProxy)) {
                return;
            }
            Snapshot prev = current;
            boolean sameError = prev.state == State.ERROR
                    && attemptedProxy.rawUrl.equals(prev.proxyRawUrl)
                    && cleanSummary.equals(prev.errorSummary);
            current = new Snapshot(
                    State.ERROR,
                    attemptedProxy.rawUrl,
                    attemptedProxy.host,
                    protocolLabel(attemptedProxy),
                    cleanSummary,
                    System.currentTimeMillis()
            );
            if (!sameError) {
                toNotify = current;
            }
        }
        if (toNotify != null) {
            notifyListeners(toNotify);
        }
    }

    static boolean isCanceledError(Throwable error) {
        if (error == null) {
            return false;
        }
        String msg = error.getMessage();
        if (msg != null && "Canceled".equalsIgnoreCase(msg.trim())) {
            return true;
        }
        if (error instanceof IOException && msg != null) {
            String lower = msg.trim().toLowerCase(java.util.Locale.ROOT);
            if ("canceled".equals(lower) || "socket closed".equals(lower)) {
                return true;
            }
        }
        return false;
    }

    static String summarizeError(Throwable error) {
        if (error == null) {
            return "Connection failed";
        }
        String msg = error.getMessage();
        if (msg != null && !msg.trim().isEmpty()) {
            String trimmed = msg.trim();
            return trimmed.length() > 64 ? trimmed.substring(0, 64) : trimmed;
        }
        return error.getClass().getSimpleName();
    }

    private static boolean matchesCurrentActiveProxy(ProxyConfig.ParsedProxy attemptedProxy) {
        if (attemptedProxy == null) {
            return false;
        }
        ProxyConfig.ParsedProxy active = ProxyConfig.getActiveProxy();
        return active != null && active.rawUrl.equals(attemptedProxy.rawUrl);
    }

    private static String protocolLabel(ProxyConfig.ParsedProxy proxy) {
        if (proxy == null || proxy.protocol == null) {
            return null;
        }
        return proxy.protocol.scheme.toUpperCase(java.util.Locale.ROOT);
    }

    private static void notifyListeners(Snapshot snapshot) {
        for (Listener listener : LISTENERS) {
            try {
                listener.onProxyStatusChanged(snapshot);
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Test helper to reset in-memory state cleanly between unit tests.
     */
    static void resetForTesting() {
        synchronized (ProxyConnectionStatus.class) {
            current = new Snapshot(State.DISABLED, null, null, null, null, 0L);
        }
        LISTENERS.clear();
    }
}
