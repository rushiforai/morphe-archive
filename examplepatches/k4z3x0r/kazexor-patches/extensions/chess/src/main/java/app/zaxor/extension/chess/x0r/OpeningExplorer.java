package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.gamereview.LichessSecurity;
import app.zaxor.extension.chess.settings.StudioComponents;
import app.zaxor.extension.chess.settings.StudioThemeEngine;

/**
 * Offline ECO Opening Identifier (transposition-proof FEN placement lookup) +
 * Live Lichess Masters Explorer dialog.
 * STRICT FAIR-PLAY LOCK: ONLY activates on finished/archived/standalone-analysis/review screens.
 * NEVER runs during live, daily, puzzle, bot, or coach matches.
 */
public final class OpeningExplorer {
    public static final class Opening {
        public final String eco;
        public final String name;

        public Opening(String eco, String name) {
            this.eco = eco;
            this.name = name;
        }

        public String badge() {
            return eco + " · " + name;
        }
    }

    private static final Map<String, Opening> ECO_BOOK;
    static {
        Map<String, Opening> m = new HashMap<>(160);
        // 1st-move & flank systems (A00-A99)
        put(m, "rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R", "A04", "Réti Opening");
        put(m, "rnbqkbnr/pppppppp/8/8/5P2/8/PPPPP1PP/RNBQKBNR", "A02", "Bird's Opening");
        put(m, "rnbqkbnr/pppppppp/8/8/2P5/8/PP1PPPPP/RNBQKBNR", "A10", "English Opening");
        put(m, "rnbqkbnr/pp1ppppp/8/2p5/2P5/8/PP1PPPPP/RNBQKBNR", "A30", "English: Symmetrical");
        put(m, "rnbqkbnr/pppp1ppp/8/4p3/2P5/8/PP1PPPPP/RNBQKBNR", "A20", "English: Reversed Sicilian");
        put(m, "rnbqkb1r/pppppppp/5n2/8/2P5/8/PP1PPPPP/RNBQKBNR", "A15", "Anglo-Indian Defense");
        put(m, "rnbqkb1r/pppppppp/5n2/8/3P4/8/PPP1PPPP/RNBQKBNR", "A45", "Indian Defense");
        put(m, "rnbqkb1r/pppppppp/5n2/6B1/3P4/8/PPP1PPPP/RN1QKBNR", "A45", "Trompowsky Attack");
        put(m, "rnbqkb1r/ppp1pppp/3p4/3nP3/2P5/8/PP3PPP/RNBQKBNR", "A52", "Budapest Gambit");
        put(m, "rnbqkb1r/pp1ppppp/5n2/2p5/2PP4/8/PP2PPPP/RNBQKBNR", "A56", "Benoni Defense");
        put(m, "rnbqkb1r/p2ppppp/5n2/1ppP4/2P5/8/PP2PPPP/RNBQKBNR", "A57", "Benko Gambit");
        put(m, "rnbqkb1r/pp1p1ppp/4pn2/2pP4/2P5/8/PP2PPPP/RNBQKBNR", "A60", "Modern Benoni");
        put(m, "rnbqkbnr/ppppp1pp/8/5p2/3P4/8/PPP1PPPP/RNBQKBNR", "A80", "Dutch Defense");
        put(m, "rnbqkb1r/pppp1ppp/4p3/5p2/2PP4/6P1/PP2PP1P/RNBQKBNR", "A81", "Dutch: Leningrad / Classical");
        put(m, "rnbqkbnr/pppp1ppp/8/4p3/3P4/8/PPP1PPPP/RNBQKBNR", "A40", "Englund Gambit");

        // Semi-open 1.e4 games (B00-B99)
        put(m, "rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR", "B01", "Scandinavian Defense");
        put(m, "rnb1kbnr/ppp1pppp/8/3q4/8/2N5/PPPP1PPP/R1BQKBNR", "B01", "Scandinavian: Mieses-Kotrc");
        put(m, "rnbqkb1r/pppppppp/5n2/8/4P3/8/PPPP1PPP/RNBQKBNR", "B02", "Alekhine's Defense");
        put(m, "rnbqkbnr/pppppp1p/6p1/8/4P3/8/PPPP1PPP/RNBQKBNR", "B06", "Modern Defense");
        put(m, "rnbqkb1r/ppp1pppp/3p1n2/8/3PP3/2N5/PPP2PPP/R1BQKBNR", "B07", "Pirc Defense");
        put(m, "rnbqkbnr/pp1ppppp/2p5/8/4P3/8/PPPP1PPP/RNBQKBNR", "B10", "Caro-Kann Defense");
        put(m, "rnbqkbnr/pp2pppp/2p5/3p4/3PP3/8/PPP2PPP/RNBQKBNR", "B12", "Caro-Kann: Main Line");
        put(m, "rnbqkbnr/pp2pppp/2p5/3pP3/3P4/8/PPP2PPP/RNBQKBNR", "B12", "Caro-Kann: Advance Variation");
        put(m, "rnbqkbnr/pp2pppp/2p5/3P4/3P4/8/PPP2PPP/RNBQKBNR", "B13", "Caro-Kann: Exchange");
        put(m, "rnbqkbnr/pp2pppp/8/3p4/2PP4/8/PP3PPP/RNBQKBNR", "B13", "Caro-Kann: Panov Attack");
        put(m, "rn1qkbnr/pp2pppp/2p5/5b2/3PN3/8/PPP2PPP/R1BQKBNR", "B18", "Caro-Kann: Classical");
        put(m, "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR", "B20", "Sicilian Defense");
        put(m, "rnbqkbnr/pp1ppppp/8/2p5/3PP3/2P5/PP3PPP/RNBQKBNR", "B21", "Sicilian: Smith-Morra Gambit");
        put(m, "rnbqkbnr/pp1ppppp/8/2p5/4P3/2P5/PP1P1PPP/RNBQKBNR", "B22", "Sicilian: Alapin Variation");
        put(m, "rnbqkbnr/pp1ppppp/8/2p5/4P3/2N5/PPPP1PPP/R1BQKBNR", "B23", "Sicilian: Closed");
        put(m, "r1bqkbnr/pp1ppppp/2n5/1Bp5/4P3/5N2/PPPP1PPP/RNBQK2R", "B30", "Sicilian: Rossolimo Attack");
        put(m, "r1bqkbnr/pp1ppp1p/2n3p1/8/3NP3/8/PPP2PPP/RNBQKB1R", "B35", "Sicilian: Accelerated Dragon");
        put(m, "r1bqkb1r/pp3ppp/2np1n2/4p3/3NP3/2N5/PPP2PPP/R1BQKB1R", "B33", "Sicilian: Sveshnikov");
        put(m, "rnbqkbnr/pp1p1ppp/4p3/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R", "B40", "Sicilian: Paulsen / Kan");
        put(m, "r1bqkbnr/pp1p1ppp/2n1p3/8/3NP3/8/PPP2PPP/RNBQKB1R", "B44", "Sicilian: Taimanov");
        put(m, "rnbqkb1r/pp2pppp/3p1n2/8/3NP3/2N5/PPP2PPP/R1BQKB1R", "B50", "Sicilian: Open Main Line");
        put(m, "rnbqkb1r/pp2pp1p/3p1np1/8/3NP3/2N5/PPP2PPP/R1BQKB1R", "B70", "Sicilian: Dragon Variation");
        put(m, "rnbqkb1r/pp3ppp/3ppn2/8/3NP3/2N5/PPP2PPP/R1BQKB1R", "B80", "Sicilian: Scheveningen");
        put(m, "rnbqkb1r/1p2pppp/p2p1n2/8/3NP3/2N5/PPP2PPP/R1BQKB1R", "B90", "Sicilian: Najdorf Variation");

        // Open 1.e4 e5 & French (C00-C99)
        put(m, "rnbqkbnr/pppp1ppp/4p3/8/4P3/8/PPPP1PPP/RNBQKBNR", "C00", "French Defense");
        put(m, "rnbqkbnr/ppp2ppp/4p3/3pP3/3P4/8/PPP2PPP/RNBQKBNR", "C02", "French: Advance Variation");
        put(m, "rnbqkbnr/ppp2ppp/4p3/3p4/3PP3/8/PPPN1PPP/R1BQKBNR", "C03", "French: Tarrasch Variation");
        put(m, "rnbqkbnr/ppp2ppp/4p3/3P4/3P4/8/PPP2PPP/RNBQKBNR", "C01", "French: Exchange Variation");
        put(m, "rnbqk1nr/ppp2ppp/4p3/3p4/1b1PP3/2N5/PPP2PPP/R1BQKBNR", "C15", "French: Winawer Variation");
        put(m, "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR", "C20", "King's Pawn Game");
        put(m, "rnbqkbnr/pppp1ppp/8/4p3/4P3/2N5/PPPP1PPP/R1BQKBNR", "C25", "Vienna Game");
        put(m, "rnbqkbnr/pppp1ppp/8/4p3/4PP2/8/PPPP2PP/RNBQKBNR", "C30", "King's Gambit");
        put(m, "rnbqkbnr/pppp1ppp/8/8/4Pp2/8/PPPP2PP/RNBQKBNR", "C33", "King's Gambit Accepted");
        put(m, "rnbqkbnr/ppp2ppp/3p4/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R", "C41", "Philidor Defense");
        put(m, "rnbqkb1r/pppp1ppp/5n2/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R", "C42", "Petrov's Defense");
        put(m, "r1bqkb1r/pppp1ppp/2n2n2/4N3/4P3/8/PPPP1PPP/RNBQKB1R", "C42", "Stafford Gambit");
        put(m, "r1bqkbnr/pppp1ppp/2n5/4p3/3PP3/5N2/PPP2PPP/RNBQKB1R", "C44", "Scotch Game");
        put(m, "r1bqkbnr/pppp1ppp/2n5/8/3NP3/8/PPP2PPP/RNBQKB1R", "C45", "Scotch: Classical");
        put(m, "r1bqkb1r/pppp1ppp/2n2n2/4p3/4P3/2N2N2/PPPP1PPP/R1BQKB1R", "C47", "Four Knights Game");
        put(m, "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R", "C50", "Italian Game");
        put(m, "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R", "C50", "Italian: Giuoco Piano");
        put(m, "r1bqk1nr/pppp1ppp/2n5/2b1p3/1PB1P3/5N2/P1PP1PPP/RNBQK2R", "C51", "Italian: Evans Gambit");
        put(m, "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R", "C55", "Italian: Two Knights Defense");
        put(m, "r1bqkb1r/ppp2ppp/2n2n2/3pp1N1/2B1P3/8/PPPP1PPP/RNBQK2R", "C57", "Two Knights: Fried Liver / Knight Attack");
        put(m, "r1bqk2r/pppp1ppp/2n2n2/2b1p1N1/2B1P3/8/PPPP1PPP/RNBQK2R", "C57", "Traxler Counterattack");
        put(m, "r1bqkbnr/pppp1ppp/2n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R", "C60", "Ruy Lopez (Spanish)");
        put(m, "r1bqkb1r/pppp1ppp/2n2n2/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R", "C65", "Ruy Lopez: Berlin Defense");
        put(m, "r1bqkbnr/1ppp1ppp/p1n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R", "C70", "Ruy Lopez: Morphy Defense");
        put(m, "r1bqk2r/1pppbppp/p1n2n2/4p3/B3P3/5N2/PPPP1PPP/RNBQ1RK1", "C78", "Ruy Lopez: Closed Morphy");
        put(m, "r1bq1rk1/2p1bppp/p1n2n2/1p1pp3/4P3/1BP2N2/PP1P1PPP/RNBQR1K1", "C89", "Ruy Lopez: Marshall Attack");

        // Closed 1.d4 d5 (D00-D99)
        put(m, "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR", "D00", "Queen's Pawn Game");
        put(m, "rnbqkb1r/ppp1pppp/5n2/3p4/3P1B2/5N2/PPP1PPPP/RN1QKB1R", "D02", "London System");
        put(m, "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR", "D06", "Queen's Gambit");
        put(m, "rnbqkbnr/pp2pppp/2p5/3p4/2PP4/8/PP2PPPP/RNBQKBNR", "D10", "Slav Defense");
        put(m, "rnbqkbnr/ppp1pppp/8/8/2pP4/8/PP2PPPP/RNBQKBNR", "D20", "Queen's Gambit Accepted");
        put(m, "rnbqkbnr/ppp2ppp/4p3/3p4/2PP4/8/PP2PPPP/RNBQKBNR", "D30", "Queen's Gambit Declined");
        put(m, "rnbqkb1r/ppp2ppp/4pn2/3p4/2PP4/2N5/PP2PPPP/R1BQKBNR", "D35", "QGD: Main Line");
        put(m, "rnbqkb1r/pp3ppp/2p1pn2/3p4/2PP4/2N2N2/PP2PPPP/R1BQKB1R", "D43", "Semi-Slav Defense");
        put(m, "rnbqkb1r/ppp1pp1p/5np1/3p4/2PP4/2N5/PP2PPPP/R1BQKBNR", "D80", "Grünfeld Defense");
        put(m, "rnbqkb1r/ppp1pp1p/6p1/3n4/3P4/2N5/PP2PPPP/R1BQKBNR", "D85", "Grünfeld: Exchange Variation");

        // Indian 1.d4 Nf6 2.c4 (E00-E99)
        put(m, "rnbqkb1r/pppp1ppp/4pn2/8/2PP4/6P1/PP2PP1P/RNBQKBNR", "E00", "Catalan Opening");
        put(m, "rnbqkb1r/p1pp1ppp/1p2pn2/8/2PP4/5N2/PP2PPPP/RNBQKB1R", "E12", "Queen's Indian Defense");
        put(m, "rnbqk2r/pppp1ppp/4pn2/8/1bPP4/2N5/PP2PPPP/R1BQKBNR", "E20", "Nimzo-Indian Defense");
        put(m, "rnbqkb1r/pppppp1p/5np1/8/2PP4/2N5/PP2PPPP/R1BQKBNR", "E60", "King's Indian Defense");
        put(m, "rnbqk2r/ppp1ppbp/3p1np1/8/2PPP3/2N2N2/PP3PPP/R1BQKB1R", "E90", "King's Indian: Classical");
        put(m, "rnbqk2r/ppp1ppbp/3p1np1/8/2PPP3/2N2P2/PP4PP/R1BQKBNR", "E80", "King's Indian: Sämisch");
        ECO_BOOK = Collections.unmodifiableMap(m);
    }

    private static void put(Map<String, Opening> m, String placement, String eco, String name) {
        m.put(placement, new Opening(eco, name));
    }

    private OpeningExplorer() {}

    public static boolean enabled() {
        return Features.openingExplorerPatched() && Features.isEnabled(Features.OPENING_EXPLORER);
    }

    /** Offline transposition-proof ECO opening match from any full or placement-only FEN. */
    public static Opening identify(String fen) {
        if (fen == null) return null;
        String trimmed = fen.trim();
        if (trimmed.isEmpty()) return null;
        int space = trimmed.indexOf(' ');
        String placement = space > 0 ? trimmed.substring(0, space) : trimmed;
        return ECO_BOOK.get(placement);
    }

    public static int bookSize() {
        return ECO_BOOK.size();
    }

    /**
     * Opens the post-game Offline ECO + Live Lichess Masters Explorer sheet.
     * STRICT FAIR-PLAY: refuses to open outside post-game/archived/standalone analysis screens.
     */
    public static void showExplorerDialog(Activity activity, String fen) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!enabled() || !PgnExport.isAllowedPostGameScreen(activity.getClass().getName())) return;
        if (fen == null || fen.trim().isEmpty()) {
            Utils.toast(ChessI18n.t("Chưa có thế cờ hậu-ván để tra cứu", "No post-game position loaded yet"));
            return;
        }

        StudioThemeEngine.Tokens t = StudioThemeEngine.resolve(activity);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);

        Opening offline = identify(fen);
        LinearLayout ecoCard = StudioComponents.card(activity, t);
        ecoCard.setPadding(Utils.dp(14), Utils.dp(12), Utils.dp(14), Utils.dp(12));
        TextView ecoView = StudioComponents.text(activity,
            offline != null
                ? ("ECO " + offline.eco + " · " + offline.name)
                : ChessI18n.t("Đang tra cứu cơ sở dữ liệu Đại Kiện Tướng Lichess...", "Querying Lichess Masters database..."),
            15f, t.accent, true);
        ecoCard.addView(ecoView);

        TextView summaryView = StudioComponents.text(activity,
            ChessI18n.t("Đang tải thống kê ván đấu GM...", "Loading Master game statistics..."),
            12.5f, t.textSecondary, false);
        summaryView.setPadding(0, Utils.dp(4), 0, 0);
        ecoCard.addView(summaryView);
        body.addView(ecoCard);

        LinearLayout movesBox = new LinearLayout(activity);
        movesBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mLp.topMargin = Utils.dp(10);
        body.addView(movesBox, mLp);

        Dialog[] holder = new Dialog[1];
        TextView lichessBtn = StudioComponents.primaryButton(activity, t,
            ChessI18n.t("Mở phân tích trên Lichess ↗", "Open on Lichess Analysis ↗"), v -> {
                String url = PgnExport.lichessAnalysisUrl(fen);
                if (LichessSecurity.isSafeExternalBrowserUrl(url)) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        intent.addCategory(Intent.CATEGORY_BROWSABLE);
                        activity.startActivity(intent);
                    } catch (Throwable ignored) {}
                }
                if (holder[0] != null) holder[0].dismiss();
            });

        Dialog dialog = StudioComponents.createBottomSheet(activity, t,
            ChessI18n.t("Tra cứu Khai cuộc & Đại Kiện Tướng", "Opening Book & Masters Explorer"),
            ChessI18n.t("Dữ liệu ECO ngoại tuyến + Thống kê Lichess Masters", "Offline ECO book + Live Lichess Masters statistics"),
            body, lichessBtn);
        if (dialog == null) return;
        holder[0] = dialog;
        dialog.show();

        new Thread(() -> {
            MastersResult res = fetchMasters(fen);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed() || !dialog.isShowing()) return;
                if (res == null) {
                    summaryView.setText(ChessI18n.t(
                        "Ngoại tuyến hoặc không kết nối được Lichess Explorer (chỉ hiện dữ liệu ECO cục bộ).",
                        "Offline or unable to reach Lichess Explorer (showing offline ECO book only)."
                    ));
                    return;
                }
                if (res.openingLabel != null && !res.openingLabel.isEmpty()) {
                    ecoView.setText(res.openingLabel);
                }
                long total = res.white + res.draws + res.black;
                if (total <= 0) {
                    summaryView.setText(ChessI18n.t(
                        "Thế cờ mới (chưa xuất hiện trong kho ván đấu Đại Kiện Tướng).",
                        "Novelty — no recorded Master games in this exact position."
                    ));
                    return;
                }
                int wPct = (int) Math.round(res.white * 100.0 / total);
                int dPct = (int) Math.round(res.draws * 100.0 / total);
                int bPct = Math.max(0, 100 - wPct - dPct);
                summaryView.setText(String.format(Locale.US,
                    ChessI18n.t(
                        "%,d ván GM · Trắng %d%% · Hòa %d%% · Đen %d%%",
                        "%,d Master games · White %d%% · Draw %d%% · Black %d%%"
                    ), total, wPct, dPct, bPct));

                movesBox.removeAllViews();
                LinearLayout movesCard = StudioComponents.card(activity, t);
                movesCard.setPadding(Utils.dp(14), Utils.dp(8), Utils.dp(14), Utils.dp(8));
                int added = 0;
                for (MoveStat mv : res.moves) {
                    long mt = mv.white + mv.draws + mv.black;
                    if (mt <= 0) continue;
                    if (added > 0) movesCard.addView(StudioComponents.divider(activity, t, 0));
                    int mw = (int) Math.round(mv.white * 100.0 / mt);
                    int md = (int) Math.round(mv.draws * 100.0 / mt);
                    int mb = Math.max(0, 100 - mw - md);

                    LinearLayout mvCol = new LinearLayout(activity);
                    mvCol.setOrientation(LinearLayout.VERTICAL);
                    mvCol.setPadding(0, Utils.dp(6), 0, Utils.dp(6));

                    LinearLayout topLine = new LinearLayout(activity);
                    topLine.setOrientation(LinearLayout.HORIZONTAL);
                    topLine.setGravity(Gravity.CENTER_VERTICAL);
                    TextView sanTv = StudioComponents.text(activity, mv.san, 14.5f, t.textPrimary, true);
                    sanTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                    topLine.addView(sanTv, new LinearLayout.LayoutParams(Utils.dp(64), ViewGroup.LayoutParams.WRAP_CONTENT));
                    topLine.addView(StudioComponents.text(activity, String.format(Locale.US, "%,d", mt), 12f, t.textSecondary, false),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    topLine.addView(StudioComponents.text(activity,
                        String.format(Locale.US, "%d%% · %d%% · %d%%", mw, md, mb), 11.5f, t.textSecondary, true));
                    mvCol.addView(topLine);

                    // Proportional W / D / B bar (visible White segment on both Light and Dark surfaces)
                    LinearLayout bar = new LinearLayout(activity);
                    bar.setOrientation(LinearLayout.HORIZONTAL);
                    bar.setBackground(StudioComponents.roundedRect(t.cardElevated, Utils.dp(4), Math.max(1, Utils.dp(1)), t.border));
                    bar.setClipToOutline(true);
                    int barH = Utils.dp(7);
                    if (mw > 0) {
                        View wv = new View(activity);
                        wv.setBackgroundColor(t.isLight ? 0xFFCBD5E1 : 0xFFF1F5F9);
                        bar.addView(wv, new LinearLayout.LayoutParams(0, barH, mw));
                    }
                    if (md > 0) {
                        View dv = new View(activity);
                        dv.setBackgroundColor(t.isLight ? 0xFF64748B : 0xFF94A3B8);
                        bar.addView(dv, new LinearLayout.LayoutParams(0, barH, md));
                    }
                    if (mb > 0) {
                        View bv = new View(activity);
                        bv.setBackgroundColor(t.isLight ? 0xFF1E293B : 0xFF334155);
                        bar.addView(bv, new LinearLayout.LayoutParams(0, barH, mb));
                    }
                    LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barH);
                    bLp.topMargin = Utils.dp(5);
                    mvCol.addView(bar, bLp);

                    movesCard.addView(mvCol);
                    added++;
                }
                if (added > 0) movesBox.addView(movesCard);
            });
        }, "X0RMastersExplorer").start();
    }

    private static MastersResult fetchMasters(String fen) {
        HttpURLConnection conn = null;
        try {
            String encoded = URLEncoder.encode(fen.trim(), StandardCharsets.UTF_8.name());
            URL url = new URL("https://explorer.lichess.ovh/masters?fen=" + encoded + "&moves=6&topGames=0");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "KazeXor-ChessX0R/1.0");
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                char[] buf = new char[4096];
                int n;
                while ((n = br.read(buf)) != -1) {
                    int remaining = 65_536 - sb.length();
                    if (remaining <= 0) break;
                    sb.append(buf, 0, Math.min(n, remaining));
                }
            }
            JSONObject obj = new JSONObject(sb.toString());
            MastersResult res = new MastersResult();
            res.white = obj.optLong("white", 0);
            res.draws = obj.optLong("draws", 0);
            res.black = obj.optLong("black", 0);
            JSONObject op = obj.optJSONObject("opening");
            if (op != null) {
                String eco = op.isNull("eco") ? "" : op.optString("eco", "");
                String name = op.isNull("name") ? "" : op.optString("name", "");
                if (!eco.isEmpty() || !name.isEmpty()) {
                    res.openingLabel = (eco.isEmpty() ? "" : ("ECO " + eco + " · ")) + name;
                }
            }
            JSONArray arr = obj.optJSONArray("moves");
            if (arr != null) {
                int cap = Math.min(arr.length(), 6);
                java.util.List<MoveStat> list = new java.util.ArrayList<>(cap);
                for (int i = 0; i < cap; i++) {
                    JSONObject m = arr.optJSONObject(i);
                    if (m == null) continue;
                    String san = m.isNull("san") ? "?" : m.optString("san", "?");
                    list.add(new MoveStat(
                        san,
                        m.optLong("white", 0),
                        m.optLong("draws", 0),
                        m.optLong("black", 0)
                    ));
                }
                res.moves = list.toArray(new MoveStat[0]);
            } else {
                res.moves = new MoveStat[0];
            }
            return res;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static final class MastersResult {
        long white, draws, black;
        String openingLabel;
        MoveStat[] moves = new MoveStat[0];
    }

    private static final class MoveStat {
        final String san;
        final long white, draws, black;
        MoveStat(String san, long w, long d, long b) {
            this.san = san; this.white = w; this.draws = d; this.black = b;
        }
    }
}
