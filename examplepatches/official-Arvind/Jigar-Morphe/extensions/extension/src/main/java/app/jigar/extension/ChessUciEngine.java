/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.Context;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Multi-backend live chess engine controller:
 * 1. Native Stockfish binary (bundled libstockfish.so, custom path, or Termux stockfish via direct/root exec)
 * 2. Local TCP UCI bridge (e.g. Stockfish 19 running in Termux on 127.0.0.1:5050 — works root & non-root)
 * 3. Inbuilt Jigar pure-Java PeSTO engine (instant zero-dependency fallback)
 */
public final class ChessUciEngine {

    public static final class AnalysisSnapshot {
        public final String fen;
        public final String engineName;
        public final String backendTag; // SF19, SF-TCP, JIGAR
        public final int depth;
        public final long nodes;
        public final long nps;
        public final boolean finished;
        public final List<ChessBuiltinEngine.Line> lines;

        public AnalysisSnapshot(String fen, String engineName, String backendTag, int depth, long nodes, long nps,
                                boolean finished, List<ChessBuiltinEngine.Line> lines) {
            this.fen = fen;
            this.engineName = engineName;
            this.backendTag = backendTag;
            this.depth = depth;
            this.nodes = nodes;
            this.nps = nps;
            this.finished = finished;
            this.lines = lines;
        }
    }

    public interface Listener {
        void onAnalysis(AnalysisSnapshot snapshot);
        void onStatus(String status);
    }

    private final Context context;
    private final Listener listener;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final ChessBuiltinEngine builtin = new ChessBuiltinEngine();
    private final AtomicInteger generation = new AtomicInteger(0);
    private volatile AtomicBoolean currentStop = new AtomicBoolean(false);

    private volatile Process activeProcess;
    private volatile Socket activeSocket;
    private volatile BufferedWriter uciOut;
    private volatile BufferedReader uciIn;
    private volatile String engineName = "Jigar Built-in";
    private volatile String backendTag = "JIGAR";
    private volatile boolean isUciConnected = false;
    private volatile String connectedMode = "";
    private volatile String lastOptionsSig = "";

    public ChessUciEngine(Context context, Listener listener) {
        this.context = context.getApplicationContext();
        ChessPrefs.ensureOptimizedDefaults(this.context);
        this.listener = listener;
    }

    public String engineName() { return engineName; }
    public String backendTag() { return backendTag; }
    public boolean isUciConnected() { return isUciConnected; }

    public void analyze(final String fen) {
        if (fen == null || fen.isEmpty()) return;
        final int gen = generation.incrementAndGet();
        stopCurrent();
        final AtomicBoolean stop = new AtomicBoolean(false);
        currentStop = stop;

        worker.execute(new Runnable() {
            @Override
            public void run() {
                if (gen != generation.get() || stop.get()) return;
                try {
                    runSearch(fen, gen, stop);
                } catch (Throwable error) {
                    JigarLog.note("chess engine: search failed: " + error);
                    disconnectUci();
                    if (gen == generation.get() && !stop.get()) {
                        runBuiltin(fen, gen, stop);
                    }
                }
            }
        });
    }

    public void stop() {
        generation.incrementAndGet();
        stopCurrent();
    }

    public void resetConnection() {
        generation.incrementAndGet();
        stopCurrent();
        worker.execute(new Runnable() {
            @Override
            public void run() {
                disconnectUci();
                lastOptionsSig = "";
            }
        });
    }

    public void shutdown() {
        stop();
        worker.execute(new Runnable() {
            @Override
            public void run() {
                disconnectUci();
            }
        });
        worker.shutdownNow();
    }

    private void stopCurrent() {
        currentStop.set(true);
        try {
            BufferedWriter w = uciOut;
            if (w != null && isUciConnected) {
                w.write("stop\n");
                w.flush();
            }
        } catch (Throwable ignored) {}
    }

    private void runSearch(String fen, int gen, AtomicBoolean stop) throws Exception {
        String wantMode = ChessPrefs.engineMode(context);
        if (!"builtin".equals(wantMode)) {
            if (!isUciConnected || !wantMode.equals(connectedMode)) {
                disconnectUci();
                tryConnectUci(wantMode);
            }
            if (isUciConnected && gen == generation.get() && !stop.get()) {
                runUciSearch(fen, gen, stop);
                return;
            }
        } else if (isUciConnected) {
            disconnectUci();
        }
        if (gen == generation.get() && !stop.get()) {
            runBuiltin(fen, gen, stop);
        }
    }

    private void tryConnectUci(String wantMode) {
        String host = ChessPrefs.tcpHost(context);
        int port = ChessPrefs.tcpPort(context);
        String customPath = ChessPrefs.uciPath(context);
        boolean allowRoot = ChessPrefs.useRootExec(context);

        if ("auto".equals(wantMode) || "native".equals(wantMode)) {
            // 1. Non-root & standard install: nativeLibraryDir/libstockfish.so (always executable)
            String nativeDir = context.getApplicationInfo().nativeLibraryDir;
            if (nativeDir != null) {
                File bundled = new File(nativeDir, "libstockfish.so");
                if (bundled.exists() && connectProcess(new String[]{bundled.getAbsolutePath()}, "SF")) {
                    connectedMode = wantMode;
                    return;
                }
            }
            // 2. App-private binary (filesDir/stockfish — also auto-extracted from base.apk for Root Mount)
            File privateBin = ensureExtractedStockfish();
            if (privateBin != null && privateBin.exists()) {
                if (privateBin.canExecute() && connectProcess(new String[]{privateBin.getAbsolutePath()}, "SF")) {
                    connectedMode = wantMode;
                    return;
                }
                if (allowRoot && connectProcess(new String[]{"su", "-c", privateBin.getAbsolutePath()}, "SF-ROOT")) {
                    connectedMode = wantMode;
                    return;
                }
            }
            // 3. Direct or root exec customPath (e.g. Termux Stockfish 19)
            if (customPath != null && !customPath.isEmpty()) {
                File bin = new File(customPath);
                if (bin.exists() && bin.canExecute() && connectProcess(new String[]{customPath}, "SF")) {
                    connectedMode = wantMode;
                    return;
                }
                if (allowRoot && connectProcess(new String[]{"su", "-c", customPath}, "SF-ROOT")) {
                    connectedMode = wantMode;
                    return;
                }
            }
        }

        if ("auto".equals(wantMode) || "tcp".equals(wantMode)) {
            if (connectTcp(host, port)) {
                connectedMode = wantMode;
                backendTag = "SF-TCP";
                return;
            }
        }

        engineName = "Jigar Built-in";
        backendTag = "JIGAR";
        isUciConnected = false;
    }

    private File ensureExtractedStockfish() {
        File out = new File(context.getFilesDir(), "stockfish");
        if (out.exists() && out.length() > 100_000L) {
            if (!out.canExecute()) out.setExecutable(true, false);
            return out;
        }
        String apkPath = context.getApplicationInfo().sourceDir;
        if (apkPath == null || apkPath.isEmpty()) return out;
        ZipFile zf = null;
        try {
            zf = new ZipFile(apkPath);
            ZipEntry entry = zf.getEntry("lib/arm64-v8a/libstockfish.so");
            if (entry == null) return null;
            File tmp = new File(context.getFilesDir(), "stockfish.part");
            InputStream in = zf.getInputStream(entry);
            FileOutputStream fos = new FileOutputStream(tmp);
            try {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) fos.write(buf, 0, n);
            } finally {
                try { fos.close(); } catch (Throwable ignored) {}
                try { in.close(); } catch (Throwable ignored) {}
            }
            tmp.setExecutable(true, false);
            if (out.exists()) out.delete();
            if (!tmp.renameTo(out)) {
                tmp.delete();
                return null;
            }
            out.setExecutable(true, false);
            return out;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (zf != null) {
                try { zf.close(); } catch (Throwable ignored) {}
            }
        }
    }

    private boolean connectTcp(String host, int port) {
        Socket s = null;
        try {
            s = new Socket();
            s.connect(new InetSocketAddress(host, port), 450);
            s.setSoTimeout(3000);
            BufferedWriter w = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"));
            BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
            if (!handshake(w, r)) {
                s.close();
                return false;
            }
            s.setSoTimeout(0);
            activeSocket = s;
            uciOut = w;
            uciIn = r;
            isUciConnected = true;
            listener.onStatus("Connected: " + engineName + " (TCP :" + port + ")");
            return true;
        } catch (Throwable ignored) {
            if (s != null) {
                try { s.close(); } catch (Throwable ignored2) {}
            }
            return false;
        }
    }

    private boolean connectProcess(String[] cmd, String tag) {
        Process p = null;
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true);
            String nativeDir = context.getApplicationInfo().nativeLibraryDir;
            if (nativeDir != null && !nativeDir.isEmpty()) {
                Map<String, String> env = pb.environment();
                String prev = env.get("LD_LIBRARY_PATH");
                String extra = nativeDir + ":/data/data/com.termux/files/usr/lib";
                env.put("LD_LIBRARY_PATH", (prev == null || prev.isEmpty()) ? extra : (extra + ":" + prev));
            }
            p = pb.start();
            BufferedWriter w = new BufferedWriter(new OutputStreamWriter(p.getOutputStream(), "UTF-8"));
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), "UTF-8"));
            if (!handshake(w, r)) {
                p.destroy();
                return false;
            }
            activeProcess = p;
            uciOut = w;
            uciIn = r;
            backendTag = tag;
            isUciConnected = true;
            listener.onStatus("Connected: " + engineName);
            return true;
        } catch (Throwable ignored) {
            if (p != null) {
                try { p.destroy(); } catch (Throwable ignored2) {}
            }
            return false;
        }
    }

    private boolean handshake(BufferedWriter w, BufferedReader r) {
        try {
            w.write("uci\n");
            w.flush();
            long deadline = System.currentTimeMillis() + 2500L;
            String foundName = "Stockfish";
            while (System.currentTimeMillis() < deadline) {
                if (!r.ready()) {
                    Thread.sleep(15);
                    continue;
                }
                String line = r.readLine();
                if (line == null) return false;
                if (line.startsWith("id name ")) {
                    foundName = line.substring(8).trim();
                } else if ("uciok".equals(line.trim())) {
                    engineName = foundName;
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private void disconnectUci() {
        isUciConnected = false;
        connectedMode = "";
        try {
            if (uciOut != null) { uciOut.write("quit\n"); uciOut.flush(); }
        } catch (Throwable ignored) {}
        try { if (activeSocket != null) activeSocket.close(); } catch (Throwable ignored) {}
        try { if (activeProcess != null) activeProcess.destroy(); } catch (Throwable ignored) {}
        activeSocket = null;
        activeProcess = null;
        uciOut = null;
        uciIn = null;
        lastOptionsSig = "";
    }

    private void syncOptions(BufferedWriter w) throws Exception {
        int threads = ChessPrefs.threads(context);
        int hash = ChessPrefs.hashMb(context);
        int multipv = ChessPrefs.multiPv(context);
        int skill = ChessPrefs.skillLevel(context);
        boolean limit = ChessPrefs.limitStrength(context);
        int elo = ChessPrefs.uciElo(context);
        int contempt = ChessPrefs.contempt(context);
        String sig = threads + "|" + hash + "|" + multipv + "|" + skill + "|" + limit + "|" + elo + "|" + contempt;
        if (sig.equals(lastOptionsSig)) return;
        lastOptionsSig = sig;
        w.write("setoption name Threads value " + threads + "\n");
        w.write("setoption name Hash value " + hash + "\n");
        w.write("setoption name MultiPV value " + multipv + "\n");
        w.write("setoption name Skill Level value " + skill + "\n");
        w.write("setoption name UCI_LimitStrength value " + (limit ? "true" : "false") + "\n");
        if (limit) w.write("setoption name UCI_Elo value " + elo + "\n");
        w.write("isready\n");
        w.flush();
        long deadline = System.currentTimeMillis() + 2500L;
        while (System.currentTimeMillis() < deadline) {
            if (!uciIn.ready()) { Thread.sleep(10); continue; }
            String l = uciIn.readLine();
            if (l == null) throw new IllegalStateException("UCI stream closed");
            if (l.trim().equals("readyok")) break;
        }
    }

    private void runUciSearch(String fen, int gen, AtomicBoolean stop) throws Exception {
        BufferedWriter w = uciOut;
        BufferedReader r = uciIn;
        if (w == null || r == null) throw new IllegalStateException("UCI not ready");
        syncOptions(w);

        String mode = ChessPrefs.searchMode(context);
        String goCmd;
        if ("movetime".equals(mode)) {
            goCmd = "go movetime " + ChessPrefs.moveTimeMs(context);
        } else if ("infinite".equals(mode)) {
            goCmd = "go infinite";
        } else {
            goCmd = "go depth " + ChessPrefs.depth(context);
        }

        w.write("position fen " + fen + "\n");
        w.write(goCmd + "\n");
        w.flush();

        Map<Integer, ChessBuiltinEngine.Line> pvMap = new HashMap<>();
        int maxDepth = 0;
        long totalNodes = 0;
        long lastNps = 0;
        long lastEmit = 0;
        String shortTag = shortenTag(engineName, backendTag);

        while (true) {
            String line = r.readLine();
            if (line == null) throw new IllegalStateException("UCI engine closed");
            if (line.startsWith("bestmove")) {
                if (gen == generation.get()) {
                    List<ChessBuiltinEngine.Line> sorted = sortLines(pvMap);
                    if (sorted.isEmpty() && line.contains("(none)")) {
                        listener.onStatus("Game over");
                    }
                    listener.onAnalysis(new AnalysisSnapshot(fen, engineName, shortTag, maxDepth, totalNodes, lastNps, true, sorted));
                }
                break;
            }
            if (line.startsWith("info ") && line.contains(" pv ") && !line.contains("lowerbound") && !line.contains("upperbound")) {
                ChessBuiltinEngine.Line parsed = parseInfoLine(line);
                if (parsed != null) {
                    pvMap.put(parsed.pvIndex, parsed);
                    if (parsed.depth > maxDepth) maxDepth = parsed.depth;
                    if (parsed.nodes > totalNodes) totalNodes = parsed.nodes;
                    if (parsed.nps > 0) lastNps = parsed.nps;
                    long now = System.currentTimeMillis();
                    if (gen == generation.get() && !stop.get() && (now - lastEmit >= 90 || parsed.pvIndex == 1)) {
                        lastEmit = now;
                        listener.onAnalysis(new AnalysisSnapshot(fen, engineName, shortTag, maxDepth, totalNodes, lastNps, false, sortLines(pvMap)));
                    }
                }
            }
            if (stop.get()) {
                w.write("stop\n");
                w.flush();
            }
        }
    }

    private void runBuiltin(final String fen, final int gen, AtomicBoolean stop) {
        engineName = "Jigar Built-in";
        backendTag = "JIGAR";
        int maxDepth = Math.min(ChessPrefs.depth(context), 8);
        int maxTime = "infinite".equals(ChessPrefs.searchMode(context)) ? 6000 : Math.min(ChessPrefs.moveTimeMs(context), 3500);
        int mpv = ChessPrefs.multiPv(context);
        builtin.search(fen, maxDepth, maxTime, mpv, stop, new ChessBuiltinEngine.Callback() {
            @Override
            public void onUpdate(List<ChessBuiltinEngine.Line> lines, int depth, long nodes, long nps, boolean finished) {
                if (gen == generation.get()) {
                    listener.onAnalysis(new AnalysisSnapshot(fen, "Jigar Built-in", "JIGAR", depth, nodes, nps, finished, lines));
                }
            }
        });
    }

    public static ChessBuiltinEngine.Line parseInfoLine(String line) {
        String[] tok = line.trim().split("\\s+");
        int depth = 0, multipv = 1, scoreCp = 0, mateIn = 0;
        boolean isMate = false;
        long nodes = 0, nps = 0;
        List<String> pv = new ArrayList<>();
        for (int i = 0; i < tok.length; i++) {
            String t = tok[i];
            if ("depth".equals(t) && i + 1 < tok.length) {
                depth = parseInt(tok[++i], 0);
            } else if ("multipv".equals(t) && i + 1 < tok.length) {
                multipv = parseInt(tok[++i], 1);
            } else if ("nodes".equals(t) && i + 1 < tok.length) {
                nodes = parseLong(tok[++i], 0);
            } else if ("nps".equals(t) && i + 1 < tok.length) {
                nps = parseLong(tok[++i], 0);
            } else if ("score".equals(t) && i + 2 < tok.length) {
                String type = tok[++i];
                int val = parseInt(tok[++i], 0);
                if ("mate".equals(type)) {
                    isMate = true;
                    mateIn = val;
                    scoreCp = val > 0 ? (ChessBuiltinEngine.MATE_SCORE - val) : (-ChessBuiltinEngine.MATE_SCORE - val);
                } else {
                    scoreCp = val;
                }
            } else if ("pv".equals(t)) {
                pv.addAll(Arrays.asList(tok).subList(i + 1, tok.length));
                break;
            }
        }
        if (pv.isEmpty()) return null;
        return new ChessBuiltinEngine.Line(multipv, depth, scoreCp, isMate, mateIn, nodes, nps, pv);
    }

    private static List<ChessBuiltinEngine.Line> sortLines(Map<Integer, ChessBuiltinEngine.Line> map) {
        List<ChessBuiltinEngine.Line> list = new ArrayList<>(map.values());
        Collections.sort(list, new Comparator<ChessBuiltinEngine.Line>() {
            @Override
            public int compare(ChessBuiltinEngine.Line a, ChessBuiltinEngine.Line b) {
                return Integer.compare(a.pvIndex, b.pvIndex);
            }
        });
        return list;
    }

    private static String shortenTag(String name, String fallback) {
        if (name != null && name.toLowerCase().contains("stockfish")) {
            String[] p = name.split("\\s+");
            if (p.length >= 2 && p[1].matches("\\d+.*")) {
                return "SF" + p[1].split("\\.")[0];
            }
            return "SF";
        }
        return fallback;
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Throwable ignored) { return def; }
    }

    private static long parseLong(String s, long def) {
        try { return Long.parseLong(s); } catch (Throwable ignored) { return def; }
    }
}
