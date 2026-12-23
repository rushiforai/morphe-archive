package io.github.jordanwoodson.extension.shared.twitch;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.util.AtomicFile;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;
import java.util.Map;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/** Selects verified Hermes edits and the bounded compiled predicate at process startup; no eval. */
public final class TwitchBundle {
    private static Context context;
    private static String prepared;
    private static boolean embedded;

    private TwitchBundle() { }

    public static void init(Context application) {
        context = application.getApplicationContext();
    }

    /** Called only at React Native's embedded asset loader. A reload uses the same settings snapshot. */
    public static synchronized String prepare(AssetManager assets, String assetUrl) {
        if (!"assets://index.android.bundle".equals(assetUrl)) return null;
        if (prepared != null || embedded) return prepared;
        try {
            if (context == null) throw new IllegalStateException("No application context");
            byte[] manifestBytes = read(assets, "lurk-hermes.json", 1024 * 1024);
            JSONObject manifest = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8));
            if (manifest.getInt("format") != 2 || manifest.getInt("version") != 99) {
                throw new IllegalArgumentException("Unknown bundle manifest");
            }
            JSONArray edits = manifest.getJSONArray("edits");
            // Each process gets a single snapshot: "true" or "false" for a switch, the number for a choice. A
            // TreeMap keeps its text stable for the sidecar.
            Map<String, String> snapshot = new TreeMap<>();
            boolean defaults = true;
            for (int i = 0; i < edits.length(); i++) {
                JSONObject edit = edits.getJSONObject(i);
                String key = edit.getString("key");
                if (!snapshot.containsKey(key)) {
                    snapshot.put(key, edit.has("values") ? String.valueOf(Settings.getInt(key)) : String.valueOf(selected(key)));
                }
                if (!snapshot.get(key).equals(String.valueOf(edit.get("default")))) defaults = false;
            }
            JSONObject append = manifest.optJSONObject("append");
            if (append != null) {
                String key = append.getString("key");
                if (!"chat_show_deleted".equals(key) || !append.getBoolean("default")) {
                    throw new IllegalArgumentException("Unsupported predicate selection");
                }
                snapshot.put(key, String.valueOf(Settings.isEnabled(key)));
                if (!Boolean.parseBoolean(snapshot.get(key))) defaults = false;
            }
            File output = new File(context.getCodeCacheDir(), "lurk-twitch.hbc");
            File sidecar = new File(context.getCodeCacheDir(), "lurk-twitch.json");
            if (defaults) {
                // The embedded asset already has the patch-time defaults: don't copy 28 MB every start.
                embedded = true;
                sidecar.delete();
                output.delete();
                Logger.d("Twitch Hermes: every setting is at its default, using the embedded bundle");
                return null;
            }
            String embeddedHash = manifest.getString("embeddedSha256");
            // What the private copy was made from: this APK's manifest and embedded bundle, and the switches.
            String selection = new JSONObject()
                    .put("format", 1)
                    .put("manifestSha256", hex(MessageDigest.getInstance("SHA-256").digest(manifestBytes)))
                    .put("embeddedSha256", embeddedHash)
                    .put("snapshot", new JSONObject(snapshot).toString())
                    .toString();
            if (reusable(sidecar, output, selection)) {
                prepared = output.getAbsolutePath();
                Logger.d("Twitch Hermes: settings unchanged since the last start, reusing the prepared bundle");
                return prepared;
            }
            // A sidecar must never describe a copy it didn't see written.
            sidecar.delete();
            // Twitch's embedded Hermes bundle exceeds 32 MiB; keep a bounded ceiling with headroom.
            byte[] bundle = read(assets, "index.android.bundle", 64 * 1024 * 1024);
            if (!hex(MessageDigest.getInstance("SHA-256").digest(bundle)).equals(embeddedHash)) {
                throw new IllegalArgumentException("Embedded bundle hash mismatch");
            }
            int previousEnd = 0;
            for (int i = 0; i < edits.length(); i++) {
                JSONObject edit = edits.getJSONObject(i);
                int offset = edit.getInt("offset");
                byte[] original = unhex(edit.getString("original"));
                if (original.length == 0 || offset < previousEnd || offset > bundle.length - 20 - original.length) {
                    throw new IllegalArgumentException("Invalid bundle edit range");
                }
                byte[] expected = bytesFor(edit, String.valueOf(edit.get("default")), original);
                if (!Arrays.equals(expected, Arrays.copyOfRange(bundle, offset, offset + expected.length))) {
                    throw new IllegalArgumentException("Bundle edit mismatch");
                }
                byte[] selected = bytesFor(edit, snapshot.get(edit.getString("key")), original);
                System.arraycopy(selected, 0, bundle, offset, selected.length);
                previousEnd = offset + original.length;
            }
            int bundleLength = bundle.length;
            if (append != null) {
                int originalLength = append.getInt("originalLength");
                int headerOffset = append.getInt("headerOffset");
                byte[] originalHeader = unhex(append.getString("originalHeader"));
                byte[] replacementHeader = unhex(append.getString("replacementHeader"));
                byte[] tail = unhex(append.getString("tail"));
                if (originalLength < 148 || originalLength > bundle.length || tail.length == 0 || tail.length > 2048 ||
                        bundle.length != originalLength + tail.length || originalHeader.length != 12 || replacementHeader.length != 12 ||
                        headerOffset < 128 || (headerOffset - 128) % 12 != 0 || headerOffset > originalLength - 32 ||
                        !Arrays.equals(replacementHeader, Arrays.copyOfRange(bundle, headerOffset, headerOffset + 12)) ||
                        !Arrays.equals(tail, Arrays.copyOfRange(bundle, originalLength - 20, bundle.length - 20))) {
                    throw new IllegalArgumentException("Invalid appended predicate");
                }
                if (!Boolean.parseBoolean(snapshot.get("chat_show_deleted"))) {
                    bundleLength = originalLength;
                    System.arraycopy(originalHeader, 0, bundle, headerOffset, 12);
                    for (int i = 0; i < 4; i++) bundle[32 + i] = (byte) (originalLength >>> (8 * i));
                }
            }
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            sha1.update(bundle, 0, bundleLength - 20);
            System.arraycopy(sha1.digest(), 0, bundle, bundleLength - 20, 20);
            // Atomic replacement tolerates interrupted starts.
            write(output, bundle, bundleLength);
            // The sidecar names the copy by its length and modification time, so a copy rewritten after it
            // (an interrupted start with other settings) doesn't match.
            write(sidecar, new JSONObject()
                    .put("selection", selection)
                    .put("length", output.length())
                    .put("modified", output.lastModified())
                    .toString().getBytes(StandardCharsets.UTF_8));
            prepared = output.getAbsolutePath();
            Logger.d("Twitch Hermes: selected " + edits.length() + " edits across " + snapshot.size() + " settings");
            return prepared;
        } catch (Throwable e) {
            // The APK still has the validated patch-time defaults. Do not load a stale private copy. Every
            // failure ends here, an OutOfMemoryError over the 28 MB copy included: this runs at each start,
            // also of a paused Lurk, and must not be what stops the app.
            Logger.w("Twitch Hermes: Lurk settings that change Twitch's JavaScript can't be applied, so their "
                    + "patch-time defaults are in effect: " + e);
            Settings.report(Strings.later("Twitch's JavaScript settings don't apply right now."),
                    Strings.later("Lurk couldn't prepare Twitch's JavaScript for your settings, so the settings "
                            + "that need a restart are at their patch-time defaults. Restart Twitch; if this "
                            + "stays, report a problem below."));
            return null;
        }
    }

    /**
     * The bytes an edit writes for a setting value: a switch's replacement while "true", a choice's entry for the
     * value, or else the original. Every candidate must have the original's length.
     */
    private static byte[] bytesFor(JSONObject edit, String value, byte[] original) throws Exception {
        JSONObject values = edit.optJSONObject("values");
        String selected = values == null ? ("true".equals(value) ? edit.getString("replacement") : null)
                : values.optString(value, null);
        byte[] bytes = selected == null ? original : unhex(selected);
        if (bytes.length != original.length) throw new IllegalArgumentException("Invalid bundle edit length");
        return bytes;
    }

    /** Whether the edits of the switch {@code key} apply: its switch is on, or, for Home's tab row, the choice says so. */
    private static boolean selected(String key) {
        return TwitchHome.TAB_ROW.equals(key) ? TwitchHome.withoutTabRow() : Settings.isEnabled(key);
    }

    /**
     * Whether the private copy was made from this {@code selection} and is still the file that was written
     * then. Android clears the code cache when the app is updated, and the manifest's hash covers a reinstall.
     */
    private static boolean reusable(File sidecar, File output, String selection) {
        if (!sidecar.isFile() || !output.isFile()) return false;
        try {
            JSONObject recorded = new JSONObject(new String(readFile(sidecar, 64 * 1024), StandardCharsets.UTF_8));
            return selection.equals(recorded.getString("selection")) &&
                    recorded.getLong("length") == output.length() &&
                    recorded.getLong("modified") == output.lastModified();
        } catch (Exception e) {
            return false;
        }
    }

    private static void write(File file, byte[] bytes) throws Exception {
        write(file, bytes, bytes.length);
    }

    private static void write(File file, byte[] bytes, int length) throws Exception {
        AtomicFile atomic = new AtomicFile(file);
        FileOutputStream stream = null;
        try {
            stream = atomic.startWrite();
            stream.write(bytes, 0, length);
            atomic.finishWrite(stream);
        } catch (Exception e) {
            if (stream != null) atomic.failWrite(stream);
            throw e;
        }
    }

    private static byte[] readFile(File file, int limit) throws Exception {
        if (file.length() > limit) throw new IllegalArgumentException("Sidecar exceeds size limit");
        try (InputStream input = new java.io.FileInputStream(file); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            for (int count; (count = input.read(buffer)) != -1; ) output.write(buffer, 0, count);
            return output.toByteArray();
        }
    }

    /** Reads into a single exact buffer when AssetManager reports the size, avoiding ByteArrayOutputStream doubling past 32 MiB. */
    private static byte[] read(AssetManager assets, String path, int limit) throws Exception {
        int hint = -1;
        try (AssetFileDescriptor fd = assets.openFd(path)) {
            long len = fd.getLength();
            if (len > limit) throw new IllegalArgumentException("Asset exceeds size limit");
            if (len >= 0) hint = (int) len;
        } catch (FileNotFoundException ignored) {
            // Compressed asset: fall back to InputStream.available() below.
        }
        try (InputStream input = assets.open(path)) {
            if (hint < 0) {
                int available = input.available();
                if (available > 0 && available <= limit) hint = available;
            }
            int total = 0;
            List<byte[]> chunks = null;
            if (hint >= 0) {
                byte[] exact = new byte[hint];
                while (total < hint) {
                    int count = input.read(exact, total, hint - total);
                    if (count == -1) return Arrays.copyOf(exact, total);
                    total += count;
                }
                int extra = input.read();
                if (extra == -1) return exact;
                if (total >= limit) throw new IllegalArgumentException("Asset exceeds size limit");
                chunks = new ArrayList<>();
                chunks.add(exact);
                chunks.add(new byte[]{(byte) extra});
                total++;
            } else {
                chunks = new ArrayList<>();
            }
            int chunkSize = Math.min(limit, 1024 * 1024);
            while (true) {
                byte[] block = new byte[Math.min(chunkSize, limit - total + 1)];
                int filled = 0;
                while (filled < block.length) {
                    int count = input.read(block, filled, block.length - filled);
                    if (count == -1) break;
                    filled += count;
                }
                if (filled > limit - total) throw new IllegalArgumentException("Asset exceeds size limit");
                if (filled > 0) {
                    chunks.add(filled == block.length ? block : Arrays.copyOf(block, filled));
                    total += filled;
                }
                if (filled < block.length) break;
            }
            byte[] result = new byte[total];
            int offset = 0;
            for (byte[] chunk : chunks) {
                System.arraycopy(chunk, 0, result, offset, chunk.length);
                offset += chunk.length;
            }
            return result;
        }
    }

    private static byte[] unhex(String value) {
        if (value.length() % 2 != 0) throw new IllegalArgumentException("Odd hex length");
        byte[] result = new byte[value.length() / 2];
        for (int i = 0; i < result.length; i++) {
            int high = Character.digit(value.charAt(i * 2), 16);
            int low = Character.digit(value.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) throw new IllegalArgumentException("Invalid hex");
            result[i] = (byte) ((high << 4) | low);
        }
        return result;
    }

    private static String hex(byte[] value) {
        StringBuilder result = new StringBuilder(value.length * 2);
        for (byte b : value) result.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
        return result.toString();
    }
}
