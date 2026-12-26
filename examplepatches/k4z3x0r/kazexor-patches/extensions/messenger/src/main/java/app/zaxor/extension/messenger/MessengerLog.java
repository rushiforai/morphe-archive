// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.content.Context;
import android.util.Log;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Plain-text copy of notified messages, kept in app-private storage so it survives an unsend. */
final class MessengerLog {
    private static final String FILE = "kzx_message_log.txt";
    static final int LIMIT = 1000;
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor();

    private MessengerLog() {}

    /** One line per message, or null when there is no text. */
    static String entry(long time, CharSequence chat, CharSequence sender, CharSequence text) {
        if (text == null || text.length() == 0) return null;
        StringBuilder line = new StringBuilder(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(time)));
        if (chat != null) line.append(" | ").append(chat);
        if (sender != null && (chat == null || !sender.toString().contentEquals(chat))) line.append(" | ").append(sender);
        return line.append(": ").append(text).toString().replace('\n', ' ').replace('\r', ' ');
    }

    /** Appends unseen lines and drops the oldest past the limit. Notifications repeat their history. */
    static List<String> merge(List<String> kept, List<String> added) {
        LinkedHashSet<String> all = new LinkedHashSet<>(kept);
        all.addAll(added);
        List<String> result = new ArrayList<>(all);
        return result.subList(Math.max(0, result.size() - LIMIT), result.size());
    }

    static void add(Context context, List<String> entries) {
        if (entries.isEmpty()) return;
        File file = file(context);
        WRITER.execute(() -> {
            try {
                Files.write(file.toPath(), merge(read(file), entries), StandardCharsets.UTF_8);
            } catch (Exception error) {
                Log.w("KzxMessenger", "message log write failed: " + error.getClass().getSimpleName());
            }
        });
    }

    static List<String> read(Context context) {
        return read(file(context));
    }

    static void clear(Context context) {
        File file = file(context);
        WRITER.execute(() -> file.delete());
    }

    private static File file(Context context) {
        return new File(context.getFilesDir(), FILE);
    }

    private static List<String> read(File file) {
        try {
            return file.exists() ? Files.readAllLines(file.toPath(), StandardCharsets.UTF_8) : new ArrayList<>();
        } catch (Exception unreadable) {
            return new ArrayList<>();
        }
    }
}
