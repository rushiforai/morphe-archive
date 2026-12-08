/*
 * Derived from quwi26/Quwis-Patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.stockfish;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.gamereview.GameReview;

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
    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int AUTH_TIMEOUT_MS = 8_000;
    /** When an older bridge does not say: a typical desktop, and half of it for a review. */
    private static final int UNKNOWN_CORES = 8;

    private Socket socket;
    private volatile boolean hungUp;
    /** The computer's cores, from the bridge's greeting: what Auto threads and hash are sized for. */
    private int hostCores = UNKNOWN_CORES;

    /** Sized for the computer: its threads and hash from the settings, or its own when none are set. */
    public NetEngine() {
        super(BridgeSettings.threads(), BridgeSettings.hashMb());
    }

    @Override
    public boolean start(Context context) {
        if (BridgeSettings.token().isEmpty()) {
            Utils.log("Computer Stockfish: no token set");
            return false;
        }
        // The address that is set, then the ones a review connected through before. The router can
        // hand the computer a different address, and the saved ones are then where it is found.
        for (String candidate : BridgeSettings.candidates()) {
            if (connect(context, candidate)) return true;
        }
        if (!GameReview.networkScan() || !BridgeSettings.autoScan()) return false;
        // Nothing answered at any known address. The computer may have moved on this network, so
        // sweep it once and use the first bridge that says hello.
        Utils.log("Computer Stockfish: nothing answered at the set or saved addresses, looking around");
        for (BridgeDiscovery.Device device : BridgeDiscovery.find(BridgeSettings.port()).devices) {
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
        try {
            InetAddress addr = InetAddress.getByName(host);
            if (!isLanAddress(addr)) {
                Utils.log("Computer Stockfish: refusing non-LAN host " + host);
                return false;
            }
            if (port < 1 || port > 65535) {
                Utils.log("Computer Stockfish: refusing invalid port " + port);
                return false;
            }
            String token = BridgeSettings.token();
            if (!isValidToken(token)) {
                Utils.log("Computer Stockfish: refusing malformed bridge token");
                return false;
            }
            Socket opened = new Socket();
            opened.connect(new InetSocketAddress(addr, port), CONNECT_TIMEOUT_MS);
            opened.setTcpNoDelay(true);
            opened.setSoTimeout(AUTH_TIMEOUT_MS);
            socket = opened;

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(opened.getInputStream(), StandardCharsets.UTF_8), 1 << 16);
            PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(opened.getOutputStream(), StandardCharsets.UTF_8), true);

            String greeting = reader.readLine();
            if (!isBridgeGreeting(greeting)) {
                throw new IOException(greeting == null ? "the bridge said nothing" : "unexpected service greeting");
            }
            int cores = coresIn(greeting);
            if (cores > 0) hostCores = cores;
            writer.println("auth " + token);
            String answer = reader.readLine();
            if (!"auth ok".equals(answer)) {
                throw new IOException(answer == null ? "the bridge hung up" : "the bridge refused the token");
            }
            // A search can take a minute: from here on reads block until Stockfish answers.
            opened.setSoTimeout(0);
            // A refused address before this one hung the engine up; this socket is alive.
            hungUp = false;
            if (!handshake(context, reader, writer)) return false;
            BridgeSettings.setHost(host);
            BridgeSettings.setPort(port);
            BridgeSettings.remember(host, port);
            return true;
        } catch (IOException | SecurityException e) {
            Utils.logError("Computer Stockfish did not connect to " + candidate, e);
            quit();
            return false;
        }
    }

    @Override
    protected boolean alive() {
        Socket current = socket;
        return !hungUp && current != null && current.isConnected() && !current.isClosed();
    }

    @Override
    protected void closeTransport() {
        hungUp = true;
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

    /** Auto on the computer means every one of its cores: nothing else is using them during a review. */
    @Override
    protected int autoThreads(Context context) {
        return Math.max(1, Math.min(32, hostCores));
    }

    /** Auto hash on the computer: 32 MB a core, kept between 128 MB and 1 GB. */
    @Override
    protected int autoHashMb(Context context) {
        return Math.max(128, Math.min(1_024, hostCores * 32));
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

    /** Rejects empty tokens and any whitespace, ASCII control, or non-ASCII/Unicode line-break characters. */
    public static boolean isValidToken(String token) {
        if (token == null || token.isEmpty()) return false;
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (c <= 0x20 || c >= 0x7F) return false;
        }
        return true;
    }

    /** Verifies the peer identifies itself as sf-bridge before sending the auth token in plaintext. */
    public static boolean isBridgeGreeting(String greeting) {
        return greeting != null && greeting.startsWith("sf-bridge");
    }

    /** Returns true only for RFC1918 site-local, loopback, or non-metadata link-local LAN addresses (blocks SSRF). */
    public static boolean isLanAddress(InetAddress addr) {
        if (addr == null || addr.isAnyLocalAddress() || addr.isMulticastAddress()) return false;
        byte[] raw = addr.getAddress();
        if (raw != null && raw.length == 4
                && (raw[0] & 0xFF) == 169 && (raw[1] & 0xFF) == 254
                && (raw[2] & 0xFF) == 169 && (raw[3] & 0xFF) == 254) {
            return false; // Explicitly deny cloud metadata endpoint 169.254.169.254
        }
        return addr.isSiteLocalAddress() || addr.isLoopbackAddress() || addr.isLinkLocalAddress();
    }

    /**
     * Asks the computer whether it is there: connects, sends the token and waits for Stockfish's
     * uciok. Null when all is well, otherwise what is wrong, in words the settings screen can show.
     * Called off the UI thread.
     */
    public static String ping() {
        String host = BridgeSettings.host();
        int port = BridgeSettings.port();
        if (host.isEmpty()) return "Set your computer's address first";
        if (port < 1 || port > 65535) return "Invalid bridge port: " + port;
        String token = BridgeSettings.token();
        if (token.isEmpty()) return "Set the bridge token first";
        if (!isValidToken(token)) return "Invalid bridge token";

        Socket opened = new Socket();
        try {
            InetAddress addr = InetAddress.getByName(host);
            if (!isLanAddress(addr)) {
                return "Refused non-LAN host: " + host;
            }
            opened.connect(new InetSocketAddress(addr, port), CONNECT_TIMEOUT_MS);
            opened.setSoTimeout(AUTH_TIMEOUT_MS);
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(opened.getInputStream(), StandardCharsets.UTF_8), 1 << 16);
            PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(opened.getOutputStream(), StandardCharsets.UTF_8), true);

            String greeting = reader.readLine();
            if (!isBridgeGreeting(greeting)) {
                return greeting == null
                    ? "The bridge said nothing at " + host + ":" + port
                    : "Host at " + host + ":" + port + " is not an sf-bridge server";
            }
            writer.println("auth " + token);
            String answer = reader.readLine();
            if (!"auth ok".equals(answer)) {
                return answer == null ? "The bridge hung up" : "The bridge refused the token";
            }
            writer.println("uci");
            long deadline = System.currentTimeMillis() + AUTH_TIMEOUT_MS;
            while (System.currentTimeMillis() < deadline) {
                String line = reader.readLine();
                if (line == null) return "The bridge hung up before Stockfish answered";
                if (line.startsWith("uciok")) {
                    writer.println("quit");
                    return null;
                }
            }
            return "Connected, but Stockfish did not answer";
        } catch (IOException | SecurityException e) {
            return "No bridge at " + host + ":" + port + " (" + e.getMessage() + ")";
        } finally {
            try {
                opened.close();
            } catch (IOException ignored) {
                // Already gone.
            }
        }
    }
}
