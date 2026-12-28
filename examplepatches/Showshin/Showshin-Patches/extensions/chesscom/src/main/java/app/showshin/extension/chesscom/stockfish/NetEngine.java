package app.showshin.extension.chesscom.stockfish;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.gamereview.GameReview;

/**
 * The same Stockfish, running on the computer instead of the phone: the UCI conversation goes over a
 * socket to sf-bridge, which starts a Stockfish per connection and passes every line through
 * untouched. Everything above this class (FishnetSearch, LocalAnalysisFlow, the review's marks)
 * cannot tell the two apart — the Result is built the same way from the same info lines.
 *
 * The bridge speaks one line of its own first: it greets with "sf-bridge 1 cores 8", expects
 * "auth &lt;token&gt;" and answers "auth ok" (or "auth fail" and hangs up). After that it is plain UCI.
 */
public final class NetEngine extends Engine {
    static final int CONNECT_TIMEOUT_MS = 5_000;
    static final int AUTH_TIMEOUT_MS = 8_000;
    static final int AUTO_HASH_MB = 64;
    private static final long BATCH_MIN_RTT_NS = 10_000_000L;
    /** Fallback for older bridges that do not report their core count. */
    private static final int UNKNOWN_CORES = 8;

    private Socket socket;
    private int hostCores;
    private boolean reviewBatches;
    private String connectedAddress;
    private final String fixedAddress, token;
    private final boolean allowParallel;

    /** Sized for the computer: its threads and hash from the settings, or its own when none are set. */
    public NetEngine() {
        this(false);
    }

    NetEngine(boolean allowParallel) {
        this(allowParallel, BridgeSettings.threads(), BridgeSettings.hashMb(), null, BridgeSettings.token());
    }

    private NetEngine(boolean allowParallel, int threads, int hash, String fixedAddress, String token) {
        super(threads, hash);
        this.allowParallel = allowParallel && threads == 0 && hash == 0;
        this.fixedAddress = fixedAddress;
        this.token = token;
    }

    boolean canStartSecondary() {
        return allowParallel;
    }

    boolean supportsReviewBatches(long nodes) {
        // At the shorter budgets, transport waits make up more of the time per position.
        return reviewBatches && nodes > 0 && nodes <= 300_000;
    }

    boolean startReviewBatch(List<String> positions, long nodes, int lines) {
        if (positions.size() < 2 || positions.size() > 6 || !ready()) return false;
        for (String position : positions) {
            if (position.length() > 8192 || position.indexOf('\t') >= 0 || position.indexOf('\n') >= 0
                || position.indexOf('\r') >= 0) return false;
        }
        prepareSearchLines(lines);
        send("batch " + nodes + "\t" + String.join("\t", positions));
        return true;
    }

    Result nextReviewResult(String positionFen, int lines) {
        return receiveResult(!positionFen.contains(" b "), 0, lines, null);
    }

    NetEngine secondary() {
        return connectedAddress != null && splitsReview()
            ? new NetEngine(false, automaticThreads(hostCores) / 2, AUTO_HASH_MB, connectedAddress, token)
            : null;
    }

    private boolean splitsReview() {
        return allowParallel && hostCores >= 8;
    }

    @Override
    public boolean start(Context context) {
        if (token.isEmpty()) {
            Utils.log("Computer Stockfish: no token set");
            return false;
        }
        if (fixedAddress != null) return connect(context, fixedAddress);
        // The address that is set, then the ones a review connected through before. The router can
        // hand the computer a different address, and the saved ones are then where it is found.
        for (String candidate : BridgeSettings.candidates()) {
            if (Thread.currentThread().isInterrupted()) return false;
            if (connect(context, candidate)) return true;
        }
        if (Thread.currentThread().isInterrupted() || !GameReview.networkScan() || !BridgeSettings.autoScan()) return false;
        // Nothing answered at any known address. The computer may have moved on this network, so
        // sweep it once and use the first bridge that says hello.
        Utils.log("Computer Stockfish: nothing answered at the set or saved addresses, looking around");
        for (BridgeDiscovery.Device device : BridgeDiscovery.find(BridgeSettings.port()).devices) {
            if (Thread.currentThread().isInterrupted()) return false;
            if (connect(context, device.host + ":" + device.port)) {
                Utils.log("Computer Stockfish: found it at " + device.host + ":" + device.port);
                return true;
            }
        }
        return false;
    }

    /**
     * Connects to one "host:port" and says hello. The first that works stays the socket, becomes the
     * address reviews start with, and is saved for the next network.
     */
    private boolean connect(Context context, String candidate) {
        int colon = candidate.lastIndexOf(':');
        if (colon <= 0) return false;
        String host = candidate.substring(0, colon);
        int port;
        try {
            port = Integer.parseInt(candidate.substring(colon + 1));
        } catch (NumberFormatException e) {
            return false;
        }
        Socket opened = new Socket();
        socket = opened;
        try {
            opened.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            opened.setTcpNoDelay(true);
            opened.setSoTimeout(AUTH_TIMEOUT_MS);

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(opened.getInputStream(), StandardCharsets.UTF_8), 1 << 16);
            PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(opened.getOutputStream(), StandardCharsets.UTF_8), true);

            String greeting = reader.readLine();
            if (greeting == null) throw new IOException("the bridge said nothing");
            hostCores = coresIn(greeting);
            long authSent = System.nanoTime();
            // The bridge forwards UCI lines in order after it validates the token.
            writer.println("auth " + token + "\nuci\n" + startupOptions(context));
            String answer = reader.readLine();
            long authRoundTrip = System.nanoTime() - authSent;
            if (!"auth ok".equals(answer)) {
                throw new IOException(answer == null ? "the bridge hung up" : "the bridge refused the token");
            }
            // Authentication is acknowledged before Stockfish starts, so this measures transport delay.
            reviewBatches = greeting.endsWith(" batch 1") && authRoundTrip >= BATCH_MIN_RTT_NS;
            // After authentication, UciOutput applies the deadlines for UCI and search.
            opened.setSoTimeout(0);
            if (!handshake(context, reader, writer, true)) return false;
            connectedAddress = candidate;
            if (fixedAddress == null) {
                BridgeSettings.setHost(host);
                BridgeSettings.setPort(port);
                BridgeSettings.remember(host, port);
            }
            return true;
        } catch (IOException e) {
            Utils.logError("Computer Stockfish did not connect to " + candidate, e);
            quit();
            return false;
        }
    }

    @Override
    protected boolean alive() {
        Socket current = socket;
        return current != null && current.isConnected() && !current.isClosed();
    }

    @Override
    protected void closeTransport() {
        Socket current = socket;
        socket = null;
        if (current != null) {
            try {
                current.close();
            } catch (IOException ignored) {
                // Already gone.
            }
        }
    }

    @Override
    protected int autoThreads(Context context) {
        int threads = automaticThreads(hostCores);
        return splitsReview() ? (threads + 1) / 2 : threads;
    }

    static int automaticThreads(int cores) {
        return Math.min(32, cores > 0 ? cores : UNKNOWN_CORES);
    }

    /** Fishnet clears the hash every few positions, so size Auto for a review chunk. */
    @Override
    protected int autoHashMb(Context context) {
        return AUTO_HASH_MB;
    }

    /** The computer's cores from the bridge's greeting ("sf-bridge 1 cores 8"), or 0 when it names none. */
    static int coresIn(String greeting) {
        String[] parts = greeting.trim().split("\\s+");
        for (int i = 0; i + 1 < parts.length; i++) {
            if (!parts[i].equals("cores")) continue;
            try {
                return Integer.parseInt(parts[i + 1]);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    /**
     * Asks the computer whether it is there: connects, sends the token and waits for Stockfish's
     * readyok. Null when all is well, otherwise what is wrong, in words the settings screen can show.
     * Called off the UI thread.
     */
    public static String ping() {
        String host = BridgeSettings.host();
        int port = BridgeSettings.port();
        if (host.isEmpty()) return "Set your computer's address first";
        if (BridgeSettings.token().isEmpty()) return "Set the bridge token first";

        try (Socket opened = new Socket()) {
            opened.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            opened.setTcpNoDelay(true);
            opened.setSoTimeout(AUTH_TIMEOUT_MS);
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(opened.getInputStream(), StandardCharsets.UTF_8), 1 << 16);
            PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(opened.getOutputStream(), StandardCharsets.UTF_8), true);

            String greeting = reader.readLine();
            if (greeting == null) return "The bridge said nothing at " + host + ":" + port;
            writer.println("auth " + BridgeSettings.token() + "\nuci\nisready");
            String answer = reader.readLine();
            if (!"auth ok".equals(answer)) {
                return answer == null ? "The bridge hung up" : "The bridge refused the token";
            }
            opened.setSoTimeout(0);
            try (UciOutput output = new UciOutput(reader)) {
                if (!output.await("uciok", READY_TIMEOUT_MS)) {
                    return "The bridge disconnected before Stockfish answered";
                }
                if (!output.await("readyok", READY_TIMEOUT_MS)) return "Stockfish stopped before it was ready";
                writer.println("quit");
                return null;
            } catch (IOException e) {
                return "Connected to the bridge, but Stockfish did not get ready";
            }
        } catch (IOException e) {
            return "Could not reach or authenticate with the bridge at " + host + ":" + port;
        }
    }
}
