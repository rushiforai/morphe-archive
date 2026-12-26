/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.text.Normalizer;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Board folders: a Download board batch goes into a folder named after its board, inside the folder
 * downloads go to.
 *
 * <p>Which board has which folder name is kept on the phone, so a second board with the same name
 * gets a folder of its own ("Art (2)") and the first one keeps getting the folder it had.
 */
public final class BoardFolders {
    private BoardFolders() {}

    static final String STORE = "hushpinterest_board_folders";
    /** `board id,folder name` lines, the one used last at the end. */
    static final String NAMES = "names_v1";
    /** How many folder names are remembered. The one used longest ago goes first. */
    static final int LIMIT = 500;

    public static boolean on() {
        return Utils.settingsReady() && Settings.BOARD_FOLDERS.get();
    }

    /**
     * The folder a download of [board], which Pinterest calls [title], goes to. Reads and writes the
     * remembered names, so it runs on a worker thread.
     */
    static String of(Context context, String board, @Nullable String title) {
        return DownloadFolder.inside(DownloadFolder.current(), name(context, board, title));
    }

    /**
     * Where a retried download that was in [folder] goes: the same place when that's a board's folder,
     * otherwise wherever downloads go now.
     */
    @Nullable
    static String retried(Context context, @Nullable String folder) {
        if (folder != null && on()) {
            try {
                int slash = folder.lastIndexOf('/');
                if (slash >= 0 && names(store(context)).containsKey(key(folder.substring(slash + 1)))) return folder;
            } catch (RuntimeException failure) {
                HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "read board folders", failure);
            }
        }
        return DownloadFolder.current();
    }

    /** The folder name that's [board]'s: its title, or the title and a number while another board has that one. */
    static synchronized String name(Context context, String board, @Nullable String title) {
        String cleaned = DownloadFolder.name(title, DownloadFolder.NAME_LENGTH);
        if (cleaned.isEmpty()) return "Board " + board;
        try {
            SharedPreferences store = store(context);
            LinkedHashMap<String, String> names = names(store);
            for (int copy = 1; ; copy++) {
                String number = copy == 1 ? "" : " (" + copy + ")";
                String name = DownloadFolder.name(cleaned, DownloadFolder.NAME_LENGTH - number.length()) + number;
                String key = key(name);
                String owner = names.get(key);
                if (owner != null && !owner.equals(board)) continue;
                names.remove(key);
                names.put(key, board);
                keep(store, names);
                return name;
            }
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_BOARD, "remember board folder", failure);
            // With no memory of who has the title, the board's id keeps two boards apart.
            return DownloadFolder.name(cleaned, DownloadFolder.NAME_LENGTH - board.length() - 1) + " " + board;
        }
    }

    /** Android's storage reads Art and art, or an accent spelled either way, as one folder. */
    private static String key(String name) {
        return Normalizer.normalize(name, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }

    private static SharedPreferences store(Context context) {
        return context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    /** The board each folder name belongs to, the one used longest ago first. */
    private static LinkedHashMap<String, String> names(SharedPreferences store) {
        LinkedHashMap<String, String> names = new LinkedHashMap<>();
        for (String line : store.getString(NAMES, "").split("\n")) {
            int comma = line.indexOf(',');
            String board = comma < 0 ? null : line.substring(0, comma);
            if (PinMedia.isNumericId(board) && comma + 1 < line.length()) names.put(line.substring(comma + 1), board);
        }
        return names;
    }

    private static void keep(SharedPreferences store, LinkedHashMap<String, String> names) {
        for (Iterator<String> oldest = names.keySet().iterator(); names.size() > LIMIT; ) {
            oldest.next();
            oldest.remove();
        }
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, String> name : names.entrySet()) {
            text.append(name.getValue()).append(',').append(name.getKey()).append('\n');
        }
        if (!store.edit().putString(NAMES, text.toString()).commit()) throw new IllegalStateException("Board folder names write failed");
    }
}
