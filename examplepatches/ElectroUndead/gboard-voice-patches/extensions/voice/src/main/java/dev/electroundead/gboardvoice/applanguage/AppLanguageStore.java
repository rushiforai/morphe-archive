package dev.electroundead.gboardvoice.applanguage;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * The chosen keyboard language of each app, kept in a small text file in Gboard's private files
 * folder ("package<TAB>language tag" per line). A plain file is used instead of SharedPreferences
 * so the settings screen and the keyboard always see the latest choices, even from another process.
 */
final class AppLanguageStore {
    private static final String FILE_NAME = "app_keyboard_languages.txt";

    private AppLanguageStore() {
    }

    static Map<String, String> read(Context context) {
        Map<String, String> map = new HashMap<>();
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.isFile()) {
            return map;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab > 0 && tab < line.length() - 1) {
                    map.put(line.substring(0, tab), line.substring(tab + 1));
                }
            }
        } catch (IOException ignored) {
            // Treat an unreadable file as "nothing chosen".
        }
        return map;
    }

    static void write(Context context, Map<String, String> map) {
        File dir = context.getFilesDir();
        File temp = new File(dir, FILE_NAME + ".tmp");
        File file = new File(dir, FILE_NAME);
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                writer.write(entry.getKey() + "\t" + entry.getValue() + "\n");
            }
        } catch (IOException e) {
            return;
        }
        if (!temp.renameTo(file)) {
            file.delete();
            temp.renameTo(file);
        }
    }
}
