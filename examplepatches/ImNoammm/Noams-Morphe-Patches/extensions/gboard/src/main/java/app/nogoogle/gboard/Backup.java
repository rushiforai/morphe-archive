package app.nogoogle.gboard;

import android.content.Context;
import android.content.pm.PackageManager;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Everything the keyboard keeps, in one zip: settings, languages, learned words, clipboard, themes and stickers. Without
 * Google nothing backs this app up, so a reinstall starts empty. Its two storages (the usual one, and the one readable
 * before the first unlock) are the folders "ce" and "de" in it; "build" says which Gboard made it. Downloaded voice and
 * translation models are not in it; dictionaries are, because Gboard's databases list them as downloaded.
 */
final class Backup {
    private static final String[] FOLDERS = {"shared_prefs", "databases", "files"};

    private Backup() {
    }

    private static File storage(Context c, String name) {
        return (name.equals("de") ? c.createDeviceProtectedStorageContext() : c).getDataDir();
    }

    /** The build number in the version name (18.5.4.993608717-release-arm64-v8a), which only grows. */
    private static long build(Context c) throws IOException {
        try {
            String version = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
            return Long.parseLong(version.replaceFirst("^(\\d+\\.){3}(\\d+).*", "$2"));
        } catch (PackageManager.NameNotFoundException | NumberFormatException e) {
            throw new IOException("this Gboard's version can't be read");
        }
    }

    static void save(Context c, OutputStream to) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(to))) {
            zip.putNextEntry(new ZipEntry("build"));
            zip.write(String.valueOf(build(c)).getBytes(StandardCharsets.US_ASCII));
            zip.closeEntry();
            for (String s : new String[]{"ce", "de"}) {
                for (String folder : FOLDERS) put(zip, new File(storage(c, s), folder), s + "/" + folder);
            }
        }
    }

    private static void put(ZipOutputStream zip, File f, String name) throws IOException {
        File[] inside = f.listFiles();
        if (inside != null) {
            for (File i : inside) put(zip, i, name + "/" + i.getName());
        } else if (f.isFile()) {
            zip.putNextEntry(new ZipEntry(name));
            try (InputStream in = new FileInputStream(f)) {
                copy(in, zip);
            }
            zip.closeEntry();
        }
    }

    /** Puts a backup's files in place of the current ones. The process must end right after, before it writes to them. */
    static void restore(Context c, InputStream from) throws IOException {
        try {
            try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(from))) {
                ZipEntry e = zip.getNextEntry();
                if (e == null || !e.getName().equals("build")) throw new IOException("this isn't a keyboard backup");
                ByteArrayOutputStream build = new ByteArrayOutputStream();
                copy(zip, build);
                // Gboard refuses to open databases a newer one has changed, and crashes.
                if (Long.parseLong(build.toString()) > build(c)) throw new IOException("it comes from a newer Gboard");
                while ((e = zip.getNextEntry()) != null) unpack(c, zip, e.getName());
            }
            for (String s : new String[]{"ce", "de"}) {
                for (String folder : FOLDERS) {
                    File now = new File(storage(c, s), folder);
                    delete(now);
                    //noinspection ResultOfMethodCallIgnored
                    new File(storage(c, s), "restored/" + folder).renameTo(now);
                }
            }
        } finally {
            for (String s : new String[]{"ce", "de"}) delete(new File(storage(c, s), "restored"));
        }
    }

    private static void unpack(Context c, InputStream from, String name) throws IOException {
        File to = new File(storage(c, name.substring(0, 2)), "restored");
        File f = new File(to, name.substring(3));
        if (!f.getCanonicalPath().startsWith(to.getCanonicalPath() + "/")) throw new IOException("bad file name");
        //noinspection ResultOfMethodCallIgnored
        f.getParentFile().mkdirs();
        try (OutputStream out = new FileOutputStream(f)) {
            copy(from, out);
        }
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[1 << 16];
        for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
    }

    static void delete(File f) {
        File[] inside = f.listFiles();
        if (inside != null) for (File i : inside) delete(i);
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
