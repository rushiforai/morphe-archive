package app.showshin.extension.chesscom.stockfish;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Times your computer's Stockfish on one position at each of the four review budgets. Engine startup
 * is measured separately, since a review reuses each process across many positions.
 */
public final class BridgeBenchmark {
    /** Ten moves into a middlegame: the kind of position a review spends its budget on. */
    private static final String FEN =
        "r1bq1rk1/pp2ppbp/2np1np1/8/2BNP3/2N1BP2/PPPQ2PP/R3K2R w KQ - 0 10";
    /** LocalAnalysisFlow's budgets: Fast, Standard, Deep, Maximum, one position each. */
    public static final long[] BUDGETS = {100_000, 300_000, 1_000_000, 5_000_000};
    private static final int SEARCH_TIMEOUT_MS = 180_000;

    public static final class Report {
        /** Opening the socket, authenticating and starting Stockfish: paid once per review. */
        public final long startupMillis;
        public final int threads, hashMb;
        /** How long each budget took to search, in BUDGETS order. */
        public final long[] millis;

        Report(long startupMillis, int threads, int hashMb, long[] millis) {
            this.startupMillis = startupMillis;
            this.threads = threads;
            this.hashMb = hashMb;
            this.millis = millis;
        }
    }

    private BridgeBenchmark() {}

    /** Runs the benchmark; throws with a message the settings screen can show. Called off the UI thread. */
    public static Report run() throws IOException {
        String host = BridgeSettings.host();
        int port = BridgeSettings.port();
        String token = BridgeSettings.token();
        if (host.isEmpty()) throw new IOException("Set your computer's address first");
        if (token.isEmpty()) throw new IOException("Set the bridge token first");

        long[] millis = new long[BUDGETS.length];
        String pinned = BridgeSettings.fingerprint();
        boolean allowTofu = pinned.isEmpty();
        long opened = System.nanoTime();
        BridgeSocket.Session session = BridgeSocket.open(
            host, port, NetEngine.CONNECT_TIMEOUT_MS, NetEngine.AUTH_TIMEOUT_MS, pinned, allowTofu);
        try (Socket socket = session.socket) {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8), 1 << 16);
            PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            String greeting = reader.readLine();
            if (greeting == null) throw new IOException("The bridge said nothing at " + host + ":" + port);
            int cores = NetEngine.coresIn(greeting);
            // Time one position at a time, using the review hash size and the full thread budget.
            int threads = BridgeSettings.threads();
            int hash = BridgeSettings.hashMb();
            if (threads == 0) threads = NetEngine.automaticThreads(cores);
            if (hash == 0) hash = NetEngine.AUTO_HASH_MB;

            String authLine = BridgeSocket.buildAuthLine(token, greeting);
            writer.println(authLine + "\nuci\nsetoption name Threads value " + threads
                + "\nsetoption name Hash value " + hash + "\nsetoption name MultiPV value 1\nisready");
            String answer = reader.readLine();
            if (answer == null) throw new IOException("The bridge disconnected during authentication");
            if (!"auth ok".equals(answer)) throw new IOException("The bridge refused the token");
            if (allowTofu && !session.peerFingerprint.isEmpty()) {
                BridgeSettings.setFingerprint(session.peerFingerprint);
            }

            socket.setSoTimeout(0);
            try (UciOutput output = new UciOutput(reader)) {
                if (!output.await("uciok", Engine.READY_TIMEOUT_MS)) throw new IOException("Stockfish did not answer");
                if (!output.await("readyok", Engine.READY_TIMEOUT_MS)) throw new IOException("Stockfish did not get ready");
                long startup = (System.nanoTime() - opened) / 1_000_000L;

                for (int i = 0; i < BUDGETS.length; i++) {
                    long started = System.nanoTime();
                    writer.println("ucinewgame\nposition fen " + FEN + "\ngo nodes " + BUDGETS[i]);
                    long deadline = UciOutput.deadline(SEARCH_TIMEOUT_MS);
                    String line;
                    do {
                        line = output.read(deadline);
                        if (line == null) throw new IOException("The search did not finish");
                    } while (!line.startsWith("bestmove "));
                    millis[i] = Math.max(1, (System.nanoTime() - started) / 1_000_000L);
                }
                writer.println("quit");
                return new Report(startup, threads, hash, millis);
            }
        }
    }
}
