package app.template.extension.zalo.export;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.RecalledMessages;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Reads a chat's locally stored messages from Zalo's message DAO ({@code wv6.b()} returns {@code yv6}) and turns
 * each {@code vv3} into an {@link ExportFormat.Entry}. All Zalo access is reflective; the obfuscated names are
 * Zalo 26.11.01's.
 *
 * <p>{@code yv6.T(fromIndex, loadSize, fromLast, threadId)} sorts the chat's rows by {@code TimeStamp}
 * ({@code fromLast} false: ascending, true: descending), skips {@code fromIndex} rows and returns up to
 * {@code loadSize}. Ascending pages are returned oldest first, so paging from 0 upward reads oldest to newest
 * and rows that arrive while exporting land after the last page.
 */
final class ExportMessages {
    private static final String TAG = "ExportMessages";

    /** One page of messages and how many rows the DAO returned. */
    static final class Page {
        final List<ExportFormat.Entry> entries = new ArrayList<>();
        int rows;
    }

    private final String threadId;
    private final boolean vi;
    private final Map<String, String> names = new HashMap<>();
    private Object dao;
    private Method load;
    private Method count;
    private Method lookup;
    private Method displayName;
    private final String account;

    ExportMessages(String threadId, boolean vi) {
        this.threadId = threadId;
        this.vi = vi;
        this.account = ZaloEnv.currentAccount(Patch.EXPORT_CHAT_HISTORY);
    }

    private void bind() throws ReflectiveOperationException {
        if (dao != null) return;
        Object instance = Class.forName("wv6").getMethod("b").invoke(null);
        if (instance == null) throw new IllegalStateException("message database unavailable");
        load = instance.getClass().getMethod("T", int.class, int.class, boolean.class, String.class);
        count = instance.getClass().getMethod("i", String.class);
        dao = instance;
    }

    /** Number of messages stored for the chat, or -1 when unavailable. */
    long count() {
        try {
            bind();
            Object total = count.invoke(dao, threadId);
            return total instanceof Number ? ((Number) total).longValue() : -1;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.EXPORT_CHAT_HISTORY, TAG, "message count unavailable (yv6.i)", failure);
            return -1;
        }
    }

    /** Messages {@code [from, from + size)} of the chat in time order, oldest first. */
    Page page(int from, int size) throws ReflectiveOperationException {
        bind();
        Object result;
        try {
            result = load.invoke(dao, from, size, false, threadId);
        } catch (InvocationTargetException failure) {
            Throwable cause = failure.getCause();
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            throw failure;
        }
        Page page = new Page();
        if (!(result instanceof List)) return page;
        for (Object message : (List<?>) result) {
            page.rows++;
            page.entries.add(entry(message));
        }
        return page;
    }

    private ExportFormat.Entry entry(Object message) {
        ExportFormat.Entry entry = new ExportFormat.Entry();
        try {
            Class<?> type = message.getClass();
            entry.type = type.getField("p").getInt(message);
            entry.timeMillis = type.getField("k").getLong(message);
            entry.senderUid = (String) type.getField("c").get(message);
            entry.mine = type.getField("r").getBoolean(message)
                || (account != null && !account.isEmpty() && account.equals(entry.senderUid));
            entry.text = (String) type.getField("f").get(message);
            if (!entry.mine) entry.senderName = senderName(entry.senderUid, (String) type.getField("o").get(message));
            entry.recalledKept = RecalledMessages.isMarkedRecall(message);
            content(message, type.getField("F1").get(message), entry);
            entry.quote = quote(type.getField("W1").get(message));
            if (ExportFormat.isPhoto(entry.type)) entry.localPath = photoPath(message);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.EXPORT_CHAT_HISTORY, TAG, "message fields unavailable (vv3 p/k/c/r/f/o)", failure);
            entry.type = -1;
        }
        return entry;
    }

    private static String photoPath(Object message) {
        try {
            return ExportBridge.photoPath(message);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.EXPORT_CHAT_HISTORY, TAG, "photo path unavailable (vv3.S0)", failure);
            return null;
        }
    }

    /** {@code vv3.F1} is the content object ({@code db4}): a = title, d = href, f = action; {@code lb4.l()} marks folders. */
    private void content(Object message, Object content, ExportFormat.Entry entry) {
        if (content == null) return;
        try {
            Class<?> type = content.getClass();
            entry.title = (String) type.getField("a").get(content);
            entry.href = (String) type.getField("d").get(content);
            entry.action = (String) type.getField("f").get(content);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.EXPORT_CHAT_HISTORY, TAG, "content fields unavailable (db4 a/d/f)", failure);
        }
        if (entry.type == ExportFormat.FILE) {
            try {
                Object folder = content.getClass().getMethod("l").invoke(content);
                entry.folder = Boolean.TRUE.equals(folder);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                // Not a folder-capable content object; treated as a file.
            }
        }
    }

    /** {@code vv3.W1} is the quoted message ({@code sel}): f = quoted text, b = quoted message type. */
    private String quote(Object quoted) {
        if (quoted == null) return null;
        try {
            Class<?> type = quoted.getClass();
            String text = (String) type.getField("f").get(quoted);
            if (text != null && !text.trim().isEmpty()) return text;
            switch (type.getField("b").getInt(quoted)) {
                case 32: return vi ? "[Ảnh]" : "[Photo]";
                case 31: return vi ? "[Tin nhắn thoại]" : "[Voice message]";
                case 46: return "[File]";
                case 49: return "[GIF]";
                case 36: return "[Sticker]";
                case 44: return "[Video]";
                case 43: return vi ? "[Vị trí]" : "[Location]";
                default: return vi ? "[Tin nhắn]" : "[Message]";
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.EXPORT_CHAT_HISTORY, TAG, "quote fields unavailable (sel f/b)", failure);
            return vi ? "[Tin nhắn]" : "[Message]";
        }
    }

    /**
     * Zalo's profile cache first ({@code huj.c(uid, null)}: memory, then the contact DB, never the network; then
     * {@code ContactProfile.u0(true)}, alias before display name), then the display name stored in the message
     * ({@code vv3.o}, which is how group members who are not contacts are named), else null.
     */
    private String senderName(String uid, String stored) {
        if (uid == null) return clean(stored);
        if (names.containsKey(uid)) return names.get(uid);
        String name = profileName(uid);
        if (name == null) name = clean(stored);
        names.put(uid, name);
        return name;
    }

    private String profileName(String uid) {
        try {
            if (lookup == null) {
                for (Method candidate : Class.forName("huj").getMethods()) {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if (candidate.getName().equals("c") && parameters.length == 2 && parameters[0] == String.class
                        && java.lang.reflect.Modifier.isStatic(candidate.getModifiers())) {
                        lookup = candidate;
                        break;
                    }
                }
                if (lookup == null) throw new NoSuchMethodException("huj.c(String, TrackingSource)");
            }
            Object profile = lookup.invoke(null, uid, null);
            if (profile == null) return null;
            if (displayName == null || !displayName.getDeclaringClass().isInstance(profile)) {
                displayName = profile.getClass().getMethod("u0", boolean.class);
            }
            Object value = displayName.invoke(profile, true);
            String text = value instanceof String ? ((String) value).trim() : "";
            return text.isEmpty() || text.equals(uid) ? null : text;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.EXPORT_CHAT_HISTORY, TAG, "contact name unavailable (huj.c / u0)", failure);
            return null;
        }
    }

    private static String clean(String value) {
        return value == null ? null : value.trim().isEmpty() ? null : value.trim();
    }
}
