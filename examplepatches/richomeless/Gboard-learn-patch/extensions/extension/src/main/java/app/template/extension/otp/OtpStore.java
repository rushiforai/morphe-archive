package app.template.extension.otp;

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
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * The apps whose notifications are watched for codes, kept in a small text file in Gboard's
 * private files folder (one package name per line). The settings screen writes it and the
 * notification listener reads it, so a change takes effect at once, with no re-patching.
 * The listener asks for it on every notification, so the last read is kept until the file changes.
 */
final class OtpStore {
    private static final String FILE_NAME = "otp_allowed_apps.txt";

    private static Set<String> cached = Collections.emptySet();
    private static long cachedStamp = -1;

    private OtpStore() {
    }

    static synchronized Set<String> read(Context context) {
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.isFile()) {
            cached = Collections.emptySet();
            cachedStamp = -1;
            return cached;
        }
        long stamp = file.lastModified() * 31 + file.length();
        if (stamp == cachedStamp) {
            return cached;
        }
        Set<String> set = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    set.add(line);
                }
            }
        } catch (IOException ignored) {
            // An unreadable file means "no apps chosen".
        }
        cached = set;
        cachedStamp = stamp;
        return set;
    }

    static synchronized void write(Context context, Set<String> packages) {
        File dir = context.getFilesDir();
        File temp = new File(dir, FILE_NAME + ".tmp");
        File file = new File(dir, FILE_NAME);
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8)) {
            for (String pkg : packages) {
                writer.write(pkg + "\n");
            }
        } catch (IOException e) {
            return;
        }
        if (!temp.renameTo(file)) {
            file.delete();
            temp.renameTo(file);
        }
        cachedStamp = -1;
    }

    static boolean isAllowed(Context context, String pkg) {
        return read(context).contains(pkg);
    }
}
