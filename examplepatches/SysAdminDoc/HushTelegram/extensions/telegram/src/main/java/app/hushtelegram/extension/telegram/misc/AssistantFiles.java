/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.util.Base64;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Pictures and text files for Ask assistant (#133), when the person lets it see them: which
 * messages hold one, what's in it, and how it goes into the request.
 *
 * <p>Only a file already on the phone is read. A picture is drawn again smaller, so its location,
 * camera and other hidden details never leave. View-once and timed media never goes, nor does the
 * picture of a link preview, which nobody picked.
 */
final class AssistantFiles {
    private AssistantFiles() {}

    /** The most pictures one question may hold. */
    static final int MAX_PICTURES = 10;
    /** A picture's longer side. Services scale anything larger down to about this before they look at it. */
    static final int SIDE = 1568;
    private static final int QUALITY = 85;
    /** A letter takes at most four bytes, so a longer file can't fit in a question. */
    static final int MAX_FILE = 4 * Assistant.MAX_TEXT;
    /** Telegram's types for a sticker and an animated one. */
    private static final int STICKER = 13, ANIMATED_STICKER = 15;

    private static final Set<String> PICTURES = new HashSet<>(Arrays.asList("image/jpeg", "image/jpg", "image/png", "image/webp",
            "image/heic", "image/heif"));
    private static final Set<String> TEXTS = new HashSet<>(Arrays.asList("application/json", "application/xml", "application/yaml",
            "application/x-yaml", "application/x-subrip", "application/sql", "application/javascript"));
    /** Phones and computers often send these with a type that says nothing. */
    private static final Set<String> ENDINGS = new HashSet<>(Arrays.asList("txt", "md", "csv", "tsv", "log", "json", "xml", "yml", "yaml",
            "toml", "ini", "conf", "srt", "vtt", "sql", "html", "css", "js", "ts", "py", "java", "kt", "c", "h", "cpp", "cs", "go", "rs",
            "rb", "php", "sh", "bat", "ps1", "diff", "patch"));

    /** Whether the person lets the assistant see them. */
    static boolean on() {
        return MessageMenu.on(Settings.MESSAGE_MENU_ASSISTANT_FILES) && Assistant.on();
    }

    /** Whether the message, or another in its album, holds one that can go. */
    static boolean offered(Object chat, Object message) {
        if (!on()) return false;
        for (Object each : MessageMenu.batch(chat, message)) if (picture(each) || textFile(each)) return true;
        return false;
    }

    static boolean picture(Object message) {
        if (!MessageMenu.photo(message)) {
            int type = MessageMenu.type(message);
            if (type == STICKER || type == ANIMATED_STICKER || !PICTURES.contains(mime(message))) return false;
        }
        return allowed(message);
    }

    static boolean textFile(Object message) {
        String mime = mime(message);
        if (mime.isEmpty()) return false;
        return (mime.startsWith("text/") || TEXTS.contains(mime) || ENDINGS.contains(ending(MessageMenu.documentName(message)))) && allowed(message);
    }

    private static String mime(Object message) {
        String mime = MessageMenu.mime(message);
        return mime == null ? "" : mime.trim().toLowerCase(Locale.ROOT);
    }

    private static String ending(@Nullable String name) {
        int dot = name == null ? -1 : name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * Whether the message's file may leave the phone. The timer is read from the message itself, since
     * the switches that also know about one belong to patches this build may not have. One that
     * can't be read counts as set.
     */
    static boolean allowed(Object message) {
        if (MessageMenu.blocked(message)) return false;
        try {
            Object owner = HostNames.field(message.getClass(), "messageOwner").get(message);
            Object media = owner == null ? null : PickedFilters.get(owner, "media");
            Object seconds = media == null ? null : PickedFilters.get(media, "ttl_seconds");
            return seconds instanceof Integer && (Integer) seconds == 0 && PickedFilters.get(media, "webpage") == null;
        } catch (ReflectiveOperationException | RuntimeException unreadable) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant file check", unreadable);
            return false;
        }
    }

    /** What one message adds to a question. */
    static final class Item {
        final Object message;
        final String words;
        @Nullable private File picture;
        @Nullable private String fileName;
        @Nullable private String fileText;
        /** It holds something that could go, but isn't on the phone yet. */
        private boolean missing;
        private boolean tooLong;

        /** Reads the message, and with [files] its picture or text file too. */
        Item(Object message, boolean files) {
            this.message = message;
            String text = MessageMenu.text(message);
            words = text == null ? "" : text.trim();
            if (!files) return;
            boolean seen = picture(message);
            if (!seen && !textFile(message)) return;
            File file = MessageMenu.downloaded(message);
            if (file == null) {
                missing = true;
            } else if (seen) {
                picture = file;
            } else if (file.length() > MAX_FILE) {
                tooLong = true;
            } else {
                fileText = read(file);
                String name = MessageMenu.documentName(message);
                fileName = name == null ? "" : name.trim();
            }
        }

        boolean empty() {
            return words.isEmpty() && picture == null && fileText == null && !tooLong;
        }
    }

    /** The file's text, or null when it isn't text after all. */
    @Nullable
    private static String read(File file) {
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0 && all.size() <= MAX_FILE) all.write(buffer, 0, n);
        } catch (IOException unreadable) {
            return null;
        }
        byte[] bytes = all.toByteArray();
        Charset charset = StandardCharsets.UTF_8;
        // Windows marks the two-byte kind with these two bytes at the front.
        if (bytes.length > 1 && (bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xfe || bytes[0] == (byte) 0xfe && bytes[1] == (byte) 0xff)) {
            charset = StandardCharsets.UTF_16;
        } else {
            for (byte each : bytes) if (each == 0) return null;
        }
        String text = new String(bytes, charset);
        if (!text.isEmpty() && text.charAt(0) == (char) 0xfeff) text = text.substring(1);
        text = text.trim();
        return text.isEmpty() ? null : text;
    }

    /** Everything that goes with one question, in the order it was written: words and pictures in turn. */
    static final class Material implements Assistant.Source {
        /** A String for words, a File for a picture. Two Strings never follow each other. */
        private final List<Object> parts = new ArrayList<>();
        private int pictures;
        private int length;
        private boolean files;
        private boolean missing;
        private boolean tooLong;

        static Material of(String words) {
            Material only = new Material();
            only.words(words);
            return only;
        }

        /** Adds a message, with who wrote it unless [name] is empty. */
        void add(String name, Item item) {
            missing |= item.missing;
            tooLong |= item.tooLong;
            files |= item.picture != null || item.fileText != null;
            StringBuilder said = new StringBuilder(item.words);
            if (item.fileText != null) {
                if (said.length() > 0) said.append("\n\n");
                said.append("File ").append(item.fileName).append(":\n").append(item.fileText);
            }
            if (!name.isEmpty()) {
                if (said.length() == 0 && item.picture != null) said.append("(a picture)");
                if (said.length() > 0) said.insert(0, name + ": ");
            }
            if (said.length() > 0) words(said.toString());
            if (item.picture != null) {
                parts.add(item.picture);
                pictures++;
            }
        }

        private void words(String more) {
            length += more.length();
            int last = parts.size() - 1;
            if (last >= 0 && parts.get(last) instanceof String) parts.set(last, parts.get(last) + "\n\n" + more);
            else parts.add(more);
        }

        boolean empty() {
            if (pictures > 0 || tooLong) return false;
            return parts.isEmpty() || ((String) parts.get(0)).trim().isEmpty();
        }

        boolean tooLong() {
            return tooLong || length > Assistant.MAX_TEXT;
        }

        boolean tooManyPictures() {
            return pictures > MAX_PICTURES;
        }

        /** Whether something that could have gone isn't on the phone yet. */
        boolean missing() {
            return missing;
        }

        @Override public boolean files() {
            return files;
        }

        @Override public boolean pictures() {
            return pictures > 0;
        }

        @Override public boolean told(AssistantStore.Service service) {
            return AssistantStore.told(service, files);
        }

        @Override public void markTold(AssistantStore.Service service) {
            AssistantStore.markTold(service, files);
        }

        /** Plain words, or with pictures a list of parts. The pictures are drawn again here. */
        @Override public Object content(AssistantClient.Call call) throws AssistantClient.Failed, JSONException {
            if (pictures == 0) return parts.isEmpty() ? "" : parts.get(0);
            JSONArray content = new JSONArray();
            int drawn = 0;
            for (Object part : parts) {
                if (call.cancelled()) throw new AssistantClient.Failed(AssistantClient.Why.CANCELLED, 0);
                String picture = part instanceof File ? drawn((File) part) : null;
                if (picture != null) {
                    drawn++;
                    content.put(new JSONObject().put("type", "image_url").put("image_url", new JSONObject().put("url", picture)));
                } else {
                    content.put(new JSONObject().put("type", "text")
                            .put("text", part instanceof File ? "(a picture that couldn't be opened)" : part));
                }
            }
            if (drawn == 0) throw new AssistantClient.Failed(AssistantClient.Why.UNREADABLE, 0);
            return content;
        }
    }

    /** The picture as a data link, at most {@link #SIDE} long, on white, with nothing of the file but what it shows. */
    @Nullable
    private static String drawn(File file) {
        if (file.length() > SavedPicture.MAX_BYTES) return null;
        Bitmap bitmap = SavedPicture.fitted(file, SIDE);
        if (bitmap == null) return null;
        try {
            // JPEG has no see-through parts and would make them black.
            new Canvas(bitmap).drawColor(Color.WHITE, PorterDuff.Mode.DST_OVER);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, out)) return null;
            return "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        } finally {
            bitmap.recycle();
        }
    }
}
