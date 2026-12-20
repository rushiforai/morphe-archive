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

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

/**
 * Actions & live formatters for Chess.com pages inside the Jigar Morphe settings menu.
 */
public final class ChessPages {
    private ChessPages() {}

    public static void copyBridgeCommand(Context context) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Stockfish 19 Bridge", ChessPrefs.bridgeCommand(context)));
                Toast.makeText(context, "Stockfish 19 TCP bridge command copied", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable error) {
            JigarLog.note("chess: copy bridge failed: " + error);
        }
    }

    public static void openCustomizer(Context context) {
        if (context instanceof Activity) ChessOverlay.showCustomizer((Activity) context);
    }

    public static void copyFen(Context context) {
        ChessOverlay.copyCurrentFen(context);
    }

    public static void copyPgn(Context context) {
        ChessOverlay.copyCurrentPgn(context);
    }

    public static void resetHudPos(Context context) {
        ChessPrefs.resetHudPos(context);
        ChessOverlay.refreshVisibility();
        Toast.makeText(context, "HUD position reset", Toast.LENGTH_SHORT).show();
    }

    public static void cyclePowerTier(Context context) {
        String[] order = {"good", "best", "beast"};
        String cur = ChessPrefs.powerTier(context);
        int idx = 0;
        for (int i = 0; i < order.length; i++) if (order[i].equals(cur)) idx = i;
        ChessPrefs.applyPowerTier(context, order[(idx + 1) % order.length]);
        ChessOverlay.triggerReanalyze();
    }

    public static String playingColorLabel(Context context) {
        String c = ChessPrefs.playingColor(context);
        if ("white".equals(c)) return "White (manual)";
        if ("black".equals(c)) return "Black (manual)";
        return "Auto";
    }

    public static void cyclePlayingColor(Context context) {
        String[] order = {"auto", "white", "black"};
        String cur = ChessPrefs.playingColor(context);
        int idx = 0;
        for (int i = 0; i < order.length; i++) if (order[i].equals(cur)) idx = i;
        ChessPrefs.setPlayingColor(context, order[(idx + 1) % order.length]);
        ChessOverlay.triggerReanalyze();
    }

    public static String backendLabel(Context context) {
        String mode = ChessPrefs.engineMode(context);
        if ("native".equals(mode)) return "Stockfish 19 (Inbuilt)";
        if ("tcp".equals(mode)) return "TCP Bridge (" + ChessPrefs.tcpHost(context) + ":" + ChessPrefs.tcpPort(context) + ")";
        if ("builtin".equals(mode)) return "Built-in PeSTO Fallback";
        return "Auto (Stockfish 19)";
    }

    public static void cycleBackend(Context context) {
        String[] order = {"auto", "native", "tcp", "builtin"};
        String cur = ChessPrefs.engineMode(context);
        int idx = 0;
        for (int i = 0; i < order.length; i++) if (order[i].equals(cur)) idx = i;
        ChessPrefs.setEngineMode(context, order[(idx + 1) % order.length]);
        ChessOverlay.reconnectEngine();
    }

    public static void cycleTheme(Context context) {
        String[] order = {"classic", "obsidian", "amoled"};
        String cur = ChessPrefs.theme(context);
        int idx = 0;
        for (int i = 0; i < order.length; i++) if (order[i].equals(cur)) idx = i;
        ChessPrefs.setTheme(context, order[(idx + 1) % order.length]);
        ChessOverlay.refreshVisibility();
    }
}
