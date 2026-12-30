package app.template.extension.zalo.schedule;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONObject;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Hands messages to Zalo without any chat screen, through the calls its share sheet makes.
 *
 * <p>Zalo 26.12.01, all members checked by ScheduleMessagesPatch: text {@code h8o.O}; photos and videos
 * {@code h8o.T(lmn)}, one by one with the same album mark ({@code jbc}) as {@code gp1.run} builds in a chat; files
 * {@code cm6.C(bm6)} then {@code wln.d(uln)}, as call recordings are sent. Each returns the message ({@code h04}),
 * whose client id is looked up in the states Zalo reports to {@code h04.a7(int)}: 2..4 sent, 0 failed.
 */
public final class ScheduleSender {
    private ScheduleSender() { }

    private static final String TAG = "ScheduleSender";
    private static final String SOURCE = "chat_send";
    private static final int TYPE_PHOTO = 3;
    private static final int TYPE_PHOTO_HD = 4;
    private static final int TYPE_VIDEO = 19;
    /** {@code lng.c} of an animated image sent as a video. */
    private static final int KIND_GIF = 1003;
    private static final int FILE_SOURCE_CHAT_ATTACH = 2;

    /** Client message id to its last state. Kept after a run: a retry asks whether a slow message made it after all. */
    private static final Map<String, Integer> STATES = new ConcurrentHashMap<>();
    private static volatile boolean watching;

    /** Zalo resends by itself for a while, so states are still recorded for ids already known. */
    static void watch(boolean on) {
        watching = on;
    }

    static boolean wasSent(String messageId) {
        Integer state = messageId == null ? null : STATES.get(messageId);
        return state != null && state >= 2 && state <= 4;
    }

    static boolean wasRefused(String messageId) {
        Integer state = messageId == null ? null : STATES.get(messageId);
        return state != null && state == 0;
    }

    /** Start of {@code h04.a7(int)}, for every message of the app. */
    public static void onMessageState(Object message, int state) {
        if (!watching && STATES.isEmpty()) return;
        try {
            String id = clientId(message);
            if (id != null && (watching || STATES.containsKey(id))) STATES.put(id, state);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.SCHEDULE_MESSAGES, TAG, "message state unreadable", failure);
        }
    }

    /** Gives every waiting part to Zalo and stores its message id; a part Zalo turns down is marked refused. */
    static void send(Context context, ScheduledMessage message) throws InterruptedException {
        int album = 0;
        for (ScheduledMessage.Part part : message.parts) if (part.isMedia() && part.state == ScheduledMessage.WAITING) album++;
        long stamp = System.currentTimeMillis();
        int index = 0;
        for (ScheduledMessage.Part part : message.parts) {
            if (part.state != ScheduledMessage.WAITING) continue;
            try {
                Object sent;
                if (ScheduledMessage.TEXT.equals(part.type)) {
                    sent = sendText(message.uid, part);
                } else if (ScheduledMessage.FILE.equals(part.type)) {
                    sent = sendFile(context, message.uid, part);
                } else {
                    Object mark = album > 1 ? Class.forName("jbc").getConstructor(long.class, int.class, int.class)
                        .newInstance(stamp, album, index++) : null;
                    sent = ScheduledMessage.PHOTO.equals(part.type) ? sendPhoto(message.uid, part, mark)
                        : sendVideo(context, message.uid, part, mark);
                }
                part.messageId = sent == null ? null : clientId(sent);
            } catch (ReflectiveOperationException | IOException | org.json.JSONException | RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.SCHEDULE_MESSAGES, TAG, "could not send a " + part.type, failure);
                part.messageId = null;
            }
            part.state = part.messageId == null ? ScheduledMessage.REFUSED : ScheduledMessage.HANDED;
            // Zalo's own pause: message times, and so their order, must differ.
            Thread.sleep(20);
        }
    }

    private static Object sendText(String uid, ScheduledMessage.Part part) throws ReflectiveOperationException, org.json.JSONException {
        Object rich = null;
        if (part.styles != null) {
            rich = Class.forName("zg4").getConstructor(JSONObject.class).newInstance(
                new JSONObject().put("title", part.text).put("action", "rtf").put("params", part.styles));
        }
        return Class.forName("h8o").getMethod("O", String.class, String.class, Class.forName("rf4"), Class.forName("p7o"),
            String.class, boolean.class).invoke(null, uid, part.text, rich, null, SOURCE, false);
    }

    private static Object sendPhoto(String uid, ScheduledMessage.Part part, Object albumMark) throws ReflectiveOperationException {
        Object size = Class.forName("paj").getMethod("a", String.class, boolean.class).invoke(null, part.path, true);
        Class<?> type = Class.forName("qg4");
        Object content = type.getConstructor(int.class, int.class, String.class, String.class, String.class, String.class)
            .newInstance(get(size, "a"), get(size, "b"), part.text, "", "", "");
        set(content, "Q", part.original);
        if (part.extra != null) set(content, "n", part.extra);
        type.getMethod("i", Class.forName("jbc")).invoke(content, albumMark);
        type.getMethod("o").invoke(content);
        return share(uid, part.path, part.hd ? TYPE_PHOTO_HD : TYPE_PHOTO, content, Class.forName("p7o").getConstructor().newInstance());
    }

    private static Object sendVideo(Context context, String uid, ScheduledMessage.Part part, Object albumMark)
            throws ReflectiveOperationException, IOException {
        boolean gif = ScheduledMessage.GIF.equals(part.type);
        Class<?> videoType = Class.forName("hrs");
        // Zalo writes the thumbnail here, or it is copied here: the private copies are deleted after the send.
        String thumbnail = (String) Class.forName("ee3").getMethod("a", long.class).invoke(null, System.currentTimeMillis());
        Object video;
        if (part.edit != null) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(part.edit))) {
                video = in.readObject();
            }
            copyIfPresent((String) get(video, "c"), new File(thumbnail));
            Object edits = get(video, "F");
            String overlay = edits == null ? null : (String) get(edits, "d");
            if (overlay != null && !overlay.isEmpty()) {
                // Zalo deletes the overlay it was given, and a repeating message needs it again.
                File copy = new File(context.getCacheDir(), "nezumi_" + System.currentTimeMillis() + "_" + new File(overlay).getName());
                copyIfPresent(overlay, copy);
                set(edits, "d", copy.getPath());
            }
        } else {
            video = videoType.getConstructor().newInstance();
            set(video, "a", part.path);
            set(video, "H", gif);
            Class.forName("u330").getMethod(gif ? "f" : "i", videoType).invoke(null, video);
            if (!gif && (Long) videoType.getMethod("d").invoke(video) == 0) {
                set(video, "g", Class.forName("e430").getMethod("i", String.class).invoke(null, part.path));
            }
        }
        set(video, "c", thumbnail);
        Class<?> markType = Class.forName("jbc");
        Object description = Class.forName("oh4").getMethod("a", videoType, markType).invoke(null, video, albumMark);
        Class<?> type = Class.forName("ph4");
        Object content = type.getConstructor(String.class, String.class, String.class, String.class, String.class, videoType)
            .newInstance(part.text, "", "", "", description, video);
        // Without this mark the video stays out of the album.
        type.getMethod("i", markType).invoke(content, albumMark);
        type.getMethod("q", boolean.class).invoke(content, part.hd);
        Object options = Class.forName("p7o").getConstructor().newInstance();
        int kind = gif ? KIND_GIF : (Integer) get(video, "G");
        if (kind > 0) {
            Object extra = Class.forName("lng").getConstructor().newInstance();
            set(extra, "c", kind);
            set(options, "a", extra);
        }
        return share(uid, part.path, TYPE_VIDEO, content, options);
    }

    private static Object share(String uid, String path, int type, Object content, Object options) throws ReflectiveOperationException {
        Object item = Class.forName("lmn").getConstructor(String.class, String.class, int.class, Class.forName("rf4"),
            Class.forName("p7o")).newInstance(uid, path, type, content, options);
        Class<?> origin = Class.forName("ppo");
        return Class.forName("h8o").getMethod("T", Class.forName("lmn"), String.class, origin, int.class)
            .invoke(null, item, SOURCE, origin.getField("UNDEFINE").get(null), -1);
    }

    private static Object sendFile(Context context, String uid, ScheduledMessage.Part part) throws ReflectiveOperationException {
        Object kclass = Class.forName("ugl").getMethod("a", Class.class).invoke(null, Class.forName("mkn"));
        Object useCase = context.getClass().getMethod("a", Class.forName("kz4")).invoke(context, kclass);
        Object factory = get(useCase, "s");
        File file = new File(part.path);
        int dot = part.name.lastIndexOf('.');
        Class<?> infoType = Class.forName("jca");
        Constructor<?> newInfo = infoType.getConstructor(String.class, String.class, String.class, long.class, long.class,
            long.class, String.class);
        Object info = newInfo.newInstance(part.path, part.name, dot < 0 ? "" : part.name.substring(dot + 1), file.length(), 0L,
            file.lastModified(), "");
        Object request = Class.forName("bm6").getConstructor(String.class, infoType, int.class)
            .newInstance(uid, info, FILE_SOURCE_CHAT_ATTACH);
        Object message = factory.getClass().getMethod("C", Object.class, Class.forName("kotlin.coroutines.Continuation"))
            .invoke(factory, request, null);
        Object queue = get(useCase, "t");
        Object queued = Class.forName("uln").getConstructor(Class.forName("h04"), String.class).newInstance(message, uid);
        queue.getClass().getMethod("d", Object.class, Class.forName("p33")).invoke(queue, queued, null);
        return message;
    }

    /** Keeps a trimmed or edited video ({@code hrs}) for later, reading from {@code path} instead of the original. */
    static void storeEdit(Object video, String path, File dir, OutputStream out) throws ReflectiveOperationException, IOException {
        // Work on a copy: the picker still uses the original object.
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        try (ObjectOutputStream copy = new ObjectOutputStream(bytes)) {
            copy.writeObject(video);
        }
        Object edit;
        try (ObjectInputStream in = new ObjectInputStream(new java.io.ByteArrayInputStream(bytes.toByteArray()))) {
            edit = in.readObject();
        }
        String original = (String) get(edit, "a");
        set(edit, "a", path);
        set(edit, "c", keep((String) get(edit, "c"), dir));
        Object blending = get(edit, "F");
        if (blending != null) {
            set(blending, "d", keep((String) get(blending, "d"), dir));
            if (original != null && original.equals(get(blending, "b"))) set(blending, "b", path);
        }
        try (ObjectOutputStream stored = new ObjectOutputStream(out)) {
            stored.writeObject(edit);
        }
    }

    private static String keep(String path, File dir) throws IOException {
        if (path == null || path.isEmpty() || !new File(path).isFile()) return path;
        File copy = new File(dir, "edit_" + new File(path).getName());
        copyIfPresent(path, copy);
        return copy.getPath();
    }

    private static void copyIfPresent(String from, File to) throws IOException {
        if (from == null || !new File(from).isFile()) return;
        Files.copy(new File(from).toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private static String clientId(Object message) throws ReflectiveOperationException {
        Object id = get(message, "b");
        return id == null ? null : (String) get(id, "a");
    }

    static Object get(Object owner, String name) throws ReflectiveOperationException {
        return find(owner, name).get(owner);
    }

    private static void set(Object owner, String name, Object value) throws ReflectiveOperationException {
        find(owner, name).set(owner, value);
    }

    private static Field find(Object owner, String name) throws NoSuchFieldException {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException inherited) {
                // Look in the superclass.
            }
        }
        throw new NoSuchFieldException(owner.getClass().getName() + "." + name);
    }
}
