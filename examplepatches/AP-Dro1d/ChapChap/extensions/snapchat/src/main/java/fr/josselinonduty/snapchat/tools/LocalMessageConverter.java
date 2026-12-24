package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Local Convert Message Edit (SnapEnhance ConvertMessageLocally port):
 * records recently built SNAP messages (live Message + MessageContent references), converts the
 * newest SNAP content proto field 11 payload into an EXTERNAL_MEDIA container field 3 { 3: data }
 * by mutating mContent / mContentType via reflection, and pushes the updated message through
 * ConversationManagerDelegate.onConversationUpdated (gfh) so Snapchat re-renders the bubble.
 * Restore sets the original bytes and SNAP type back. Nothing is sent to the server.
 */
public final class LocalMessageConverter {
    private static final String TAG = "SnapTweaksConvertMsg";
    private static final int MAX_RECENT = 25;
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Deque<SnapRef> recent = new ArrayDeque<>();
    private static volatile Object delegate;

    private static final class SnapRef {
        Object msg;
        Object content;
        Object descriptor;
        String convHex;
        long orderKey;
        long messageId;
        String contentType;
        byte[] originalBytes;
        byte[] convertedBytes;
        boolean converted;
    }

    private LocalMessageConverter() {}

    /** gfh.<init> tail hook (gfh extends ConversationManagerDelegate). */
    public static void captureDelegate(Object d) {
        if (d == null || delegate != null) return;
        try {
            delegate = d;
            android.util.Log.i(TAG, "ConversationManagerDelegate captured: " + d.getClass().getName());
        } catch (Throwable ignored) {
        }
    }

    /** Called from MessageVault.onMessageBuilt after content bytes were read. */
    public static void onMessageBuilt(Object msg, Object content, Object descriptor, String convHex,
                                      long orderKey, String ct, byte[] bytes) {
        try {
            if (!Prefs.getBool(Prefs.CONVERT_MESSAGE_EDIT, false)) return;
            if (msg == null || content == null || ct == null) return;
            if (!"SNAP".equals(ct) || bytes == null || bytes.length == 0) return;
            synchronized (recent) {
                for (SnapRef r : recent) {
                    boolean sameMsg = r.msg == msg;
                    boolean sameKey = r.convHex != null && r.convHex.equals(convHex) && r.orderKey == orderKey;
                    if (sameMsg || sameKey) {
                        r.msg = msg;
                        r.content = content;
                        r.descriptor = descriptor;
                        if (!r.converted) {
                            r.originalBytes = bytes;
                            r.contentType = ct;
                        }
                        return;
                    }
                }
                SnapRef r = new SnapRef();
                r.msg = msg;
                r.content = content;
                r.descriptor = descriptor;
                r.convHex = convHex;
                r.orderKey = orderKey;
                r.messageId = descriptor != null ? readMessageId(descriptor) : 0L;
                r.contentType = ct;
                r.originalBytes = bytes;
                r.convertedBytes = null;
                r.converted = false;
                recent.addFirst(r);
                while (recent.size() > MAX_RECENT) recent.removeLast();
            }
        } catch (Throwable ignored) {
        }
    }

    public static String summary() {
        int total = 0, converted = 0;
        synchronized (recent) {
            total = recent.size();
            for (SnapRef r : recent) if (r.converted) converted++;
        }
        return "Recent SNAP refs: " + total + ", converted: " + converted +
                ", delegate: " + (delegate != null ? "captured" : "not captured yet");
    }

    public static boolean convertLatest(Activity activity) {
        if (!Prefs.getBool(Prefs.CONVERT_MESSAGE_EDIT, false)) {
            toast(activity, "Enable Convert message edit first");
            return false;
        }
        SnapRef r = null;
        synchronized (recent) {
            for (SnapRef x : recent) {
                if (!x.converted && x.content != null && x.originalBytes != null) {
                    r = x;
                    break;
                }
            }
        }
        if (r == null) {
            setStatus("No convertible SNAP yet - open a chat containing a SNAP first");
            toast(activity, "No recent SNAP recorded");
            return false;
        }
        byte[] converted = ProtoEdit.convertSnapToExternal(r.originalBytes);
        if (converted == null) {
            setStatus("Convert failed: SNAP content field 11 missing");
            toast(activity, "Could not parse SNAP content");
            return false;
        }
        if (!applyContent(r.content, converted, "EXTERNAL_MEDIA")) {
            setStatus("Convert failed: MessageContent reflection error");
            toast(activity, "Failed to update message content");
            return false;
        }
        r.convertedBytes = converted;
        r.converted = true;
        String status = "Converted " + label(r) + " to EXTERNAL_MEDIA (" + converted.length + " bytes)";
        setStatus(status);
        android.util.Log.i(TAG, status);
        pushUpdate(r);
        toast(activity, "Converted locally");
        return true;
    }

    public static boolean restoreLatest(Activity activity) {
        SnapRef r = null;
        synchronized (recent) {
            for (SnapRef x : recent) {
                if (x.converted && x.content != null && x.originalBytes != null) {
                    r = x;
                    break;
                }
            }
        }
        if (r == null) {
            toast(activity, "Nothing converted to restore");
            return false;
        }
        if (!applyContent(r.content, r.originalBytes, "SNAP")) {
            toast(activity, "Failed to restore message content");
            return false;
        }
        r.converted = false;
        r.convertedBytes = null;
        String status = "Restored " + label(r) + " to SNAP (" + r.originalBytes.length + " bytes)";
        setStatus(status);
        android.util.Log.i(TAG, status);
        pushUpdate(r);
        toast(activity, "Restored original SNAP");
        return true;
    }

    private static boolean applyContent(Object content, byte[] bytes, String typeName) {
        if (content == null || bytes == null) return false;
        try {
            Field fBytes = findField(content.getClass(), "mContent");
            Field fType = findField(content.getClass(), "mContentType");
            if (fBytes == null || fType == null) return false;
            fBytes.setAccessible(true);
            fType.setAccessible(true);
            Class<?> typeClass = fType.getType();
            if (!typeClass.isEnum()) return false;
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object enumValue = Enum.valueOf((Class<Enum>) typeClass, typeName);
            fBytes.set(content, bytes);
            fType.set(content, enumValue);
            return true;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "applyContent failed: " + t);
            return false;
        }
    }

    private static void pushUpdate(final SnapRef r) {
        final Object d = delegate;
        if (d == null || r == null || r.msg == null || r.convHex == null) {
            android.util.Log.w(TAG, "pushUpdate skipped (delegate=" + (d != null) + ")");
            return;
        }
        main.post(() -> {
            try {
                byte[] id = hexToBytes(r.convHex);
                if (id == null) return;
                Class<?> uuidClass = Class.forName("com.snapchat.client.messaging.UUID");
                Object uuid = uuidClass.getConstructor(byte[].class).newInstance((Object) id);
                Method target = null;
                for (Method m : d.getClass().getMethods()) {
                    if ("onConversationUpdated".equals(m.getName()) && m.getParameterCount() == 4) {
                        target = m;
                        break;
                    }
                }
                if (target == null) return;
                ArrayList<Object> messages = new ArrayList<>();
                messages.add(r.msg);
                ArrayList<Object> descriptors = new ArrayList<>();
                target.invoke(d, uuid, null, messages, descriptors);
                android.util.Log.i(TAG, "onConversationUpdated pushed for " + label(r));
            } catch (Throwable t) {
                android.util.Log.w(TAG, "pushUpdate failed: " + t);
            }
        });
    }

    private static long readMessageId(Object descriptor) {
        try {
            for (String name : new String[]{"mMessageId", "messageId"}) {
                Field f = findField(descriptor.getClass(), name);
                if (f == null) continue;
                f.setAccessible(true);
                Object v = f.get(descriptor);
                if (v instanceof Number) return ((Number) v).longValue();
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private static byte[] hexToBytes(String hex) {
        if (hex == null || (hex.length() & 1) != 0) return null;
        try {
            byte[] out = new byte[hex.length() / 2];
            for (int i = 0; i < out.length; i++) {
                out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
            }
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String label(SnapRef r) {
        return "SNAP" + (r.messageId != 0L ? " id=" + r.messageId : "") +
                (r.convHex != null ? " in " + r.convHex.substring(0, Math.min(12, r.convHex.length())) : "");
    }

    private static void setStatus(String status) {
        try {
            Prefs.setString("convert_message_status", status);
        } catch (Throwable ignored) {
        }
    }

    private static void toast(final Activity activity, final String msg) {
        try {
            if (activity != null && !activity.isFinishing()) {
                activity.runOnUiThread(() -> Toast.makeText(activity, Loc.t(msg), Toast.LENGTH_SHORT).show());
            }
        } catch (Throwable ignored) {
        }
    }
}
