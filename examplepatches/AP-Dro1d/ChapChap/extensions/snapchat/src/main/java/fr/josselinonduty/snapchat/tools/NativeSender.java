package fr.josselinonduty.snapchat.tools;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Experimental native sender: talks to Snapchat's own ConversationManager.sendMessageWithContent
 * through reflection instead of Snap Web. The ConversationManager instance is captured by a hook
 * on ConversationManager$CppProxy methods (see the Deleted messages patch). Conversation titles
 * come from MessageVault (learned when the chat list binds rows), and the text payload is the same
 * field-2/field-1 pebble proto the native client uses for a CHAT message.
 *
 * Text messages only; no snap/camera capture.
 */
public final class NativeSender {
    private static final String TAG = "SnapTweaksNativeSend";

    public interface Listener {
        void onResult(boolean ok, String message);
    }

    private static volatile Object manager;
    private static volatile boolean reflTried;
    private static volatile boolean reflOk;
    private static volatile String initError = "";
    private static Constructor<?> ctorDest, ctorLocal, ctorAnalytics, ctorUuid, ctorSendCb, ctorCallback;
    private static Method mSend;
    private static Object enumChat, enumLifetime, enumText, enumNoMedia, enumNoneSrc, enumNoneSend;
    private static Object enumSnap, enumMetricsSnap, enumMediaImage;
    private static Constructor<?> ctorLocalMediaRef;
    private static Class<?> cCompletableEmitter, cFunction1;
    private static final Handler main = new Handler(Looper.getMainLooper());

    private NativeSender() {}

    /** Hooked at the start of several ConversationManager$CppProxy methods. No local registers used. */
    public static void captureManager(Object cm) {
        if (cm == null || manager != null) return;
        try {
            if (cm.getClass().getName().contains("ConversationManager")) {
                manager = cm;
                Log.i(TAG, "ConversationManager captured");
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isReady() {
        return manager != null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static synchronized boolean ensure() {
        if (reflTried) return reflOk;
        reflTried = true;
        try {
            Class<?> uuid = Class.forName("com.snapchat.client.messaging.UUID");
            ctorUuid = uuid.getConstructor(byte[].class);

            Class<?> ct = Class.forName("com.snapchat.client.messaging.ContentType");
            enumChat = Enum.valueOf((Class<Enum>) ct, "CHAT");
            enumSnap = Enum.valueOf((Class<Enum>) ct, "SNAP");

            Class<?> lmref = Class.forName("com.snapchat.client.messaging.LocalMediaReference");
            ctorLocalMediaRef = lmref.getConstructor(byte[].class);

            Class<?> dest = Class.forName("com.snapchat.client.messaging.MessageDestinations");
            ctorDest = dest.getConstructor(ArrayList.class, ArrayList.class, ArrayList.class, ArrayList.class);

            Class<?> sp = Class.forName("com.snapchat.client.messaging.SavePolicy");
            enumLifetime = Enum.valueOf((Class<Enum>) sp, "LIFETIME");

            Class<?> mmt = Class.forName("com.snapchat.client.messaging.MetricsMessageType");
            enumText = Enum.valueOf((Class<Enum>) mmt, "TEXT");
            enumMetricsSnap = Enum.valueOf((Class<Enum>) mmt, "SNAP");

            Class<?> mmmt = Class.forName("com.snapchat.client.messaging.MetricsMessageMediaType");
            enumNoMedia = Enum.valueOf((Class<Enum>) mmmt, "NO_MEDIA");
            enumMediaImage = Enum.valueOf((Class<Enum>) mmmt, "IMAGE");

            Class<?> rs = Class.forName("com.snapchat.client.messaging.ReactionSource");
            enumNoneSrc = Enum.valueOf((Class<Enum>) rs, "NONE");

            Class<?> rss = Class.forName("com.snapchat.client.messaging.ReactionSendSource");
            enumNoneSend = Enum.valueOf((Class<Enum>) rss, "NONE");

            Class<?> analytics = Class.forName("com.snapchat.client.messaging.PlatformAnalytics");
            for (Constructor<?> c : analytics.getConstructors()) {
                if (c.getParameterCount() == 8) ctorAnalytics = c;
            }

            Class<?> lmc = Class.forName("com.snapchat.client.messaging.LocalMessageContent");
            for (Constructor<?> c : lmc.getConstructors()) {
                if (c.getParameterCount() == 17) ctorLocal = c;
            }

            Class<?> cm = Class.forName("com.snapchat.client.messaging.ConversationManager");
            for (Method m : cm.getMethods()) {
                if ("sendMessageWithContent".equals(m.getName()) && m.getParameterCount() == 3) {
                    mSend = m;
                    break;
                }
            }
            if (mSend == null) {
                for (Class<?> c = cm; c != null && c != Object.class && mSend == null; c = c.getSuperclass()) {
                    for (Method m : c.getDeclaredMethods()) {
                        if ("sendMessageWithContent".equals(m.getName()) && m.getParameterCount() == 3) {
                            mSend = m;
                            break;
                        }
                    }
                }
            }

            cCompletableEmitter = Class.forName("io.reactivex.rxjava3.core.CompletableEmitter");
            cFunction1 = Class.forName("kotlin.jvm.functions.Function1");
            // SendMessageCallback wrapper: 14.33.1.0 = mfr0, 14.37.0.56 = cus0.
            // Generic Callback wrapper: 14.33.1.0 = sbf, 14.37.0.56 = akg.
            ctorSendCb = findWrapperCtor("com.snapchat.client.messaging.SendMessageCallback");
            ctorCallback = findWrapperCtor("com.snapchat.client.messaging.Callback");

            reflOk = ctorUuid != null && ctorDest != null && ctorAnalytics != null && ctorLocal != null
                    && mSend != null && ctorSendCb != null && enumChat != null && enumLifetime != null
                    && enumText != null && enumNoMedia != null && enumNoneSrc != null && enumNoneSend != null
                    && enumSnap != null && enumMetricsSnap != null && enumMediaImage != null && ctorLocalMediaRef != null;
            if (!reflOk) Log.w(TAG, "native sender reflection incomplete");
        } catch (Throwable t) {
            initError = t.getClass().getSimpleName() + ": " + t.getMessage();
            Log.e(TAG, "native sender init failed: " + initError, t);
            reflOk = false;
        }
        return reflOk;
    }

    /** Finds the obfuscated (CompletableEmitter, Function1) callback wrapper extending superName. */
    private static Constructor<?> findWrapperCtor(String superName) {
        String[] candidates = superName.endsWith("SendMessageCallback")
                ? new String[]{"mfr0", "cus0"} : new String[]{"sbf", "akg"};
        for (String name : candidates) {
            try {
                Class<?> c = Class.forName(name);
                Class<?> sup = c.getSuperclass();
                if (sup == null || !superName.equals(sup.getName())) continue;
                Constructor<?> ctor = c.getConstructor(cCompletableEmitter, cFunction1);
                Log.i(TAG, "callback wrapper " + superName + " -> " + name);
                return ctor;
            } catch (Throwable ignored) {
            }
        }
        Log.w(TAG, "callback wrapper not found for " + superName);
        return null;
    }

    private static byte[] hexToBytes(String hex) {
        try {
            if (hex == null || (hex.length() & 1) != 0) return null;
            byte[] out = new byte[hex.length() / 2];
            for (int i = 0; i < out.length; i++) {
                out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
            }
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void writeVarint(ByteArrayOutputStream out, int value) {
        int v = value;
        while ((v & ~0x7F) != 0) {
            out.write((v & 0x7F) | 0x80);
            v >>>= 7;
        }
        out.write(v);
    }

    /** CHAT content bytes: field 2 { field 1: UTF-8 text }. */
    private static byte[] encodeChatProto(String text) {
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream inner = new ByteArrayOutputStream(utf8.length + 8);
        inner.write(0x0A);
        writeVarint(inner, utf8.length);
        inner.write(utf8, 0, utf8.length);
        byte[] sub = inner.toByteArray();
        ByteArrayOutputStream outer = new ByteArrayOutputStream(sub.length + 8);
        outer.write(0x12);
        writeVarint(outer, sub.length);
        outer.write(sub, 0, sub.length);
        return outer.toByteArray();
    }

    private static Object defaultValue(Class<?> type) {
        if (type == void.class || !type.isPrimitive()) return null;
        if (type == boolean.class) return Boolean.FALSE;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == char.class) return (char) 0;
        return null;
    }

    private static void notifyListener(final Listener listener, final boolean ok, final String message) {
        if (listener == null) return;
        main.post(() -> {
            try {
                listener.onResult(ok, message);
            } catch (Throwable ignored) {
            }
        });
    }

    private static Object buildCallback(final Listener listener) throws Exception {
        Object emitter = Proxy.newProxyInstance(
                cCompletableEmitter.getClassLoader(), new Class<?>[]{cCompletableEmitter},
                (proxy, method, args) -> {
                    String n = method.getName();
                    if ("onComplete".equals(n)) {
                        notifyListener(listener, true, "Queued by Snapchat native messaging");
                    } else if ("onError".equals(n) || "tryOnError".equals(n) || "f".equals(n) || "g".equals(n)) {
                        String msg = (args != null && args.length > 0 && args[0] != null)
                                ? String.valueOf(args[0]) : "native error";
                        notifyListener(listener, false, "Native send error: " + msg);
                    }
                    return defaultValue(method.getReturnType());
                });
        Object fn = Proxy.newProxyInstance(
                cFunction1.getClassLoader(), new Class<?>[]{cFunction1},
                (proxy, method, args) -> {
                    if ("invoke".equals(method.getName())) {
                        return (args != null && args.length > 0) ? String.valueOf(args[0]) : "";
                    }
                    return defaultValue(method.getReturnType());
                });
        return ctorSendCb.newInstance(emitter, fn);
    }

    /**
     * Sends a plain text chat message through the native ConversationManager.
     * Returns null when the call was handed to native code (watch the listener), or an error string.
     */
    public static String sendText(String recipient, String text, Listener listener) {
        if (manager == null) {
            return "Native ConversationManager not captured yet — open a chat or the chat list in Snapchat once, then retry.";
        }
        if (!ensure()) return "Native sender unavailable in this build (reflection init failed"
                + (initError == null || initError.isEmpty() ? "" : ": " + initError) + ").";
        if (text == null || text.trim().isEmpty()) return "Message is empty.";
        String conv = MessageVault.findConversationHex(recipient);
        if (conv == null) {
            return "No learned conversation matches \"" + (recipient == null ? "" : recipient.trim())
                    + "\" - open Snapchat's chat list once (and scroll to that chat) so SnapTweaks learns the title.";
        }
        return sendTextHex(conv, text, listener);
    }

    /** Same as sendText but with a known conversation UUID hex (used by Auto Reply). */
    public static String sendTextHex(String conv, String text, Listener listener) {
        if (conv == null || conv.trim().isEmpty()) return "Stored conversation id is invalid.";
        return sendTextHexes(Collections.singletonList(conv), text, listener);
    }

    /**
     * Multi-recipient native text send: one ConversationManager.sendMessageWithContent call with
     * every target conversation UUID in MessageDestinations.mConversations (Snapchat's own
     * multi-select send rail).
     */
    public static String sendTextHexes(List<String> convHexes, String text, Listener listener) {
        if (manager == null) {
            return "Native ConversationManager not captured yet - open a chat or the chat list in Snapchat once, then retry.";
        }
        if (!ensure()) return "Native sender unavailable in this build (reflection init failed"
                + (initError == null || initError.isEmpty() ? "" : ": " + initError) + ").";
        if (text == null || text.trim().isEmpty()) return "Message is empty.";
        try {
            ArrayList<Object> convs = buildConversationUuids(convHexes);
            if (convs.isEmpty()) return "No valid target conversation ids.";
            Object destinations = ctorDest.newInstance(convs, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
            String outText = transformOutgoing(text.trim());
            if (outText == null || outText.trim().isEmpty()) outText = text.trim();
            byte[] body = encodeChatProto(outText);
            Object analytics = ctorAnalytics.newInstance(new byte[0], enumText, enumNoMedia, enumNoneSrc, enumNoneSend, null, null, null);
            Object content = ctorLocal.newInstance(body, enumChat, analytics, new ArrayList<>(), enumLifetime,
                    new ArrayList<>(), false, null, null, false, null, new ArrayList<>(), null, null, null, null, null);
            Object callback = buildCallback(listener);
            Log.i(TAG, "sendTextHexes destinations=" + convs.size() + " textLen=" + outText.length());
            mSend.invoke(manager, destinations, content, callback);
            return null;
        } catch (Throwable t) {
            Log.w(TAG, "sendTextHexes failed", t);
            String msg = t.getMessage();
            return "Native send failed: " + t.getClass().getSimpleName() + (msg == null ? "" : " - " + msg);
        }
    }

    private static ArrayList<Object> buildConversationUuids(List<String> convHexes) throws Exception {
        ArrayList<Object> convs = new ArrayList<>();
        if (convHexes == null) return convs;
        for (String conv : convHexes) {
            if (conv == null) continue;
            byte[] uuidBytes = hexToBytes(conv.trim());
            if (uuidBytes == null) continue;
            convs.add(ctorUuid.newInstance((Object) uuidBytes));
        }
        return convs;
    }

    private static Object buildSbfCallback() throws Exception {
        Object emitter = Proxy.newProxyInstance(
                cCompletableEmitter.getClassLoader(), new Class<?>[]{cCompletableEmitter},
                (proxy, method, args) -> defaultValue(method.getReturnType()));
        Object fn = Proxy.newProxyInstance(
                cFunction1.getClassLoader(), new Class<?>[]{cFunction1},
                (proxy, method, args) -> {
                    if ("invoke".equals(method.getName())) {
                        return (args != null && args.length > 0) ? String.valueOf(args[0]) : "";
                    }
                    return defaultValue(method.getReturnType());
                });
        if (ctorCallback == null) ctorCallback = findWrapperCtor("com.snapchat.client.messaging.Callback");
        if (ctorCallback == null) throw new IllegalStateException("Callback wrapper not found");
        return ctorCallback.newInstance(emitter, fn);
    }

    /**
     * Marks a message natively: displayedMessages(conv, messageId) for chat receipts and/or
     * updateMessage(conv, messageId, READ) for snaps. Returns null when handed to native code.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static String markRead(String convHex, long messageId, boolean chatDisplayed, boolean snapRead) {
        if (manager == null || !ensure()) return "not ready";
        if (convHex == null) return "bad conversation";
        try {
            byte[] uuidBytes = hexToBytes(convHex);
            if (uuidBytes == null) return "bad conversation";
            Object uuid = ctorUuid.newInstance((Object) uuidBytes);
            Class<?> uuidCls = ctorUuid.getDeclaringClass();
            Class<?> cm = Class.forName("com.snapchat.client.messaging.ConversationManager");
            Class<?> cbCls = Class.forName("com.snapchat.client.messaging.Callback");
            if (chatDisplayed) {
                Method m = cm.getMethod("displayedMessages", uuidCls, long.class, cbCls);
                m.invoke(manager, uuid, messageId, buildSbfCallback());
            }
            if (snapRead) {
                Class<?> mu = Class.forName("com.snapchat.client.messaging.MessageUpdate");
                Object read = Enum.valueOf((Class<Enum>) mu, "READ");
                Method m = cm.getMethod("updateMessage", uuidCls, long.class, mu, cbCls);
                m.invoke(manager, uuid, messageId, read, buildSbfCallback());
            }
            return null;
        } catch (Throwable t) {
            Log.w(TAG, "markRead failed: " + t);
            return String.valueOf(t.getMessage());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static String updateMessage(String convHex, long messageId, String updateName) {
        if (manager == null || !ensure()) return "not ready";
        if (convHex == null || updateName == null) return "bad args";
        try {
            byte[] uuidBytes = hexToBytes(convHex);
            if (uuidBytes == null) return "bad conversation";
            Object uuid = ctorUuid.newInstance((Object) uuidBytes);
            Class<?> uuidCls = ctorUuid.getDeclaringClass();
            Class<?> mu = Class.forName("com.snapchat.client.messaging.MessageUpdate");
            Object update = Enum.valueOf((Class<Enum>) mu, updateName);
            Class<?> cm = Class.forName("com.snapchat.client.messaging.ConversationManager");
            Class<?> cbCls = Class.forName("com.snapchat.client.messaging.Callback");
            Method m = cm.getMethod("updateMessage", uuidCls, long.class, mu, cbCls);
            m.invoke(manager, uuid, messageId, update, buildSbfCallback());
            return null;
        } catch (Throwable t) {
            Log.w(TAG, "updateMessage(" + updateName + ") failed: " + t);
            return String.valueOf(t.getMessage());
        }
    }

    public static String eraseMessage(String convHex, long messageId) {
        return updateMessage(convHex, messageId, "ERASE");
    }

    /**
     * Photo Snap via ConversationManager.sendMessageWithContent(ContentType.SNAP). The SnapDoc
     * proto bytes and the LocalMediaReference flatbuffer must be built by the caller; Snapchat's
     * own UploadDelegate resolves the media-session URI inside the local media reference, uploads
     * the media package(s) from its DB and sends the Snap.
     */
    public static String sendSnap(String recipient, byte[] snapDoc, byte[] localMediaRefId, Listener listener) {
        String conv = MessageVault.findConversationHex(recipient);
        if (conv == null) {
            return "No learned conversation matches \"" + (recipient == null ? "" : recipient.trim())
                    + "\" — open Snapchat's chat list once (and scroll to that chat) so SnapTweaks learns the title.";
        }
        return sendSnapHexes(Collections.singletonList(conv), snapDoc, localMediaRefId, listener);
    }

    /**
     * Multi-recipient Photo Snap: one media package + one sendMessageWithContent call addressed to
     * multiple conversation UUIDs in MessageDestinations.mConversations.
     */
    public static String sendSnapHexes(List<String> convHexes, byte[] snapDoc, byte[] localMediaRefId, Listener listener) {
        if (manager == null) {
            return "Native ConversationManager not captured yet — open a chat or the chat list in Snapchat once, then retry.";
        }
        if (!ensure()) return "Native sender unavailable in this build (reflection init failed"
                + (initError == null || initError.isEmpty() ? "" : ": " + initError) + ").";
        if (snapDoc == null || snapDoc.length == 0) return "SnapDoc is empty.";
        if (localMediaRefId == null || localMediaRefId.length == 0) return "Local media reference is empty.";
        try {
            ArrayList<Object> convs = buildConversationUuids(convHexes);
            if (convs.isEmpty()) return "No valid target conversation ids.";
            Object destinations = ctorDest.newInstance(convs, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
            Object analytics = ctorAnalytics.newInstance(new byte[0], enumMetricsSnap, enumMediaImage, enumNoneSrc, enumNoneSend, null, null, null);
            Object localRef = ctorLocalMediaRef.newInstance((Object) localMediaRefId);
            ArrayList<Object> refs = new ArrayList<>();
            refs.add(localRef);
            Object content = ctorLocal.newInstance(snapDoc, enumSnap, analytics, refs, enumLifetime,
                    new ArrayList<>(), false, null, null, false, null, new ArrayList<>(), null, null, null, null, null);
            Object callback = buildCallback(listener);
            Log.i(TAG, "sendSnapHexes destinations=" + convs.size() + " doc=" + snapDoc.length + " ref=" + localMediaRefId.length);
            mSend.invoke(manager, destinations, content, callback);
            return null;
        } catch (Throwable t) {
            Log.w(TAG, "sendSnapHexes failed", t);
            String msg = t.getMessage();
            return "Native snap send failed: " + t.getClass().getSimpleName() + (msg == null ? "" : " — " + msg);
        }
    }

    /**
     * Nukes a chat natively: ConversationManager.clearConversationHistory(uuid, callback).
     * Same recipient lookup as sendText (learned chat titles). Uses the app's sbf Callback wrapper
     * with CompletableEmitter / Function1 proxies (the messaging Callback is an abstract class, so
     * it cannot be proxied directly).
     */
    public static String clearChat(String recipient, Listener listener) {
        if (manager == null) {
            return "Native ConversationManager not captured yet — open a chat or the chat list in Snapchat once, then retry.";
        }
        if (!ensure()) return "Native sender unavailable in this build (reflection init failed"
                + (initError == null || initError.isEmpty() ? "" : ": " + initError) + ").";
        String conv = MessageVault.findConversationHex(recipient);
        if (conv == null) {
            return "No learned conversation matches \"" + (recipient == null ? "" : recipient.trim())
                    + "\" — open Snapchat's chat list once (and scroll to that chat) so SnapTweaks learns the title.";
        }
        try {
            byte[] uuidBytes = hexToBytes(conv);
            if (uuidBytes == null) return "Stored conversation id is invalid.";
            Object uuid = ctorUuid.newInstance((Object) uuidBytes);
            Object emitter = Proxy.newProxyInstance(
                    cCompletableEmitter.getClassLoader(), new Class<?>[]{cCompletableEmitter},
                    (proxy, method, args) -> {
                        String n = method.getName();
                        if ("onComplete".equals(n)) {
                            notifyListener(listener, true, "Conversation history cleared natively");
                        } else if ("onError".equals(n) || "tryOnError".equals(n) || "f".equals(n) || "g".equals(n)) {
                            String msg = (args != null && args.length > 0 && args[0] != null)
                                    ? String.valueOf(args[0]) : "native error";
                            notifyListener(listener, false, "Clear failed: " + msg);
                        }
                        return defaultValue(method.getReturnType());
                    });
            Object fn = Proxy.newProxyInstance(
                    cFunction1.getClassLoader(), new Class<?>[]{cFunction1},
                    (proxy, method, args) -> {
                        if ("invoke".equals(method.getName())) {
                            return (args != null && args.length > 0) ? String.valueOf(args[0]) : "";
                        }
                        return defaultValue(method.getReturnType());
                    });
            if (ctorCallback == null) ctorCallback = findWrapperCtor("com.snapchat.client.messaging.Callback");
            if (ctorCallback == null) throw new IllegalStateException("Callback wrapper not found");
            Object cb = ctorCallback.newInstance(emitter, fn);
            Class<?> cm = Class.forName("com.snapchat.client.messaging.ConversationManager");
            Class<?> cbBase = Class.forName("com.snapchat.client.messaging.Callback");
            Method m = cm.getMethod("clearConversationHistory", ctorUuid.getDeclaringClass(), cbBase);
            m.invoke(manager, uuid, cb);
            return null;
        } catch (Throwable t) {
            Log.w(TAG, "clearChat failed", t);
            String msg = t.getMessage();
            return "Clear failed: " + t.getClass().getSimpleName() + (msg == null ? "" : " — " + msg);
        }
    }

    private static final java.util.Map<Integer, String> SHORTCODES = new java.util.HashMap<>();

    static {
        SHORTCODES.put(0x1F525, ":fire:");
        SHORTCODES.put(0x2764, ":heart:");
        SHORTCODES.put(0x1F602, ":joy:");
        SHORTCODES.put(0x1F62D, ":sob:");
        SHORTCODES.put(0x1F44D, ":thumbsup:");
        SHORTCODES.put(0x1F60D, ":heart_eyes:");
        SHORTCODES.put(0x1F480, ":skull:");
        SHORTCODES.put(0x1F64F, ":pray:");
        SHORTCODES.put(0x2728, ":sparkles:");
        SHORTCODES.put(0x1F60A, ":blush:");
        SHORTCODES.put(0x1F97A, ":pleading:");
        SHORTCODES.put(0x1F60E, ":sunglasses:");
        SHORTCODES.put(0x1F4AF, ":100:");
        SHORTCODES.put(0x1F389, ":tada:");
        SHORTCODES.put(0x1F605, ":sweat_smile:");
        SHORTCODES.put(0x1F633, ":flushed:");
        SHORTCODES.put(0x1F923, ":rofl:");
        SHORTCODES.put(0x1F494, ":broken_heart:");
        SHORTCODES.put(0x1F440, ":eyes:");
        SHORTCODES.put(0x1F921, ":clown:");
        SHORTCODES.put(0x1F62E, ":open_mouth:");
        SHORTCODES.put(0x1F44C, ":ok_hand:");
    }

    /** Applies the outgoing-text emoji toggles (strip or shortcode) to native sendText bodies. */
    public static String transformOutgoing(String in) {
        try {
            String out = in;
            if (Prefs.getBool(Prefs.TEXT_NORMALIZE_NFKC, false)) {
                out = java.text.Normalizer.normalize(out, java.text.Normalizer.Form.NFKC);
            }
            if (Prefs.getBool(Prefs.EMOJI_CLEAN_INVISIBLE, false)) {
                out = stripInvisible(out);
            }
            if (Prefs.getBool(Prefs.EMOJI_NEUTRAL_TONE, false)) out = stripSkinTone(out);
            if (Prefs.getBool(Prefs.CUSTOM_EMOJI_ON, false)) out = applyCustomEmojiMap(out);
            if (Prefs.getBool(Prefs.EMOJI_EXPAND_SHORTCODES_SEND, false)) out = expandShortcodes(out);
            if (Prefs.getBool(Prefs.EMOJI_SHORTCODES_SEND, false)) out = shortcodeEmoji(out);
            if (Prefs.getBool(Prefs.EMOJI_STRIP_SEND, false)) out = stripEmoji(out);
            return out;
        } catch (Throwable ignored) {
        }
        return in;
    }

    private static volatile String emojiMapCache;
    private static volatile org.json.JSONObject emojiMapParsed;

    /** Replaces emoji keys using the custom JSON map: {"🔥":"FIRE","😭":"cry"}. */
    public static String applyCustomEmojiMap(String s) {
        if (s == null) return "";
        try {
            String raw = Prefs.getString(Prefs.CUSTOM_EMOJI_JSON, "");
            if (raw == null || raw.trim().isEmpty()) return s;
            org.json.JSONObject map;
            if (raw.equals(emojiMapCache) && emojiMapParsed != null) {
                map = emojiMapParsed;
            } else {
                map = new org.json.JSONObject(raw);
                emojiMapCache = raw;
                emojiMapParsed = map;
            }
            String out = s;
            java.util.Iterator<String> it = map.keys();
            while (it.hasNext()) {
                String key = it.next();
                if (key == null || key.isEmpty()) continue;
                String val = map.optString(key, null);
                if (val == null) continue;
                out = out.replace(key, val);
            }
            return out;
        } catch (Throwable t) {
            return s;
        }
    }

    /** Removes Fitzpatrick skin-tone modifiers (U+1F3FB..U+1F3FF) from emoji. */
    public static String stripSkinTone(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (cp >= 0x1F3FB && cp <= 0x1F3FF) continue;
            out.appendCodePoint(cp);
        }
        return out.toString();
    }

    public static String expandShortcodes(String s) {
        if (s == null) return "";
        String out = s;
        for (java.util.Map.Entry<Integer, String> e : SHORTCODES.entrySet()) {
            out = out.replace(e.getValue(), new String(Character.toChars(e.getKey())));
        }
        return out;
    }

    public static String stripInvisible(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            boolean invisible = (cp >= 0x200B && cp <= 0x200F) || (cp >= 0x202A && cp <= 0x202E)
                    || (cp >= 0x2060 && cp <= 0x2064) || cp == 0xFEFF || cp == 0x00AD || cp == 0x2066
                    || cp == 0x2067 || cp == 0x2068 || cp == 0x2069;
            if (!invisible) out.appendCodePoint(cp);
        }
        return out.toString().trim();
    }

    public static String stripEmoji(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (isEmojiCodePoint(cp)) continue;
            out.appendCodePoint(cp);
        }
        return out.toString().replaceAll("\\s{2,}", " ").trim();
    }

    public static String shortcodeEmoji(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == 0xFE0F || cp == 0x200D) continue;
            String code = SHORTCODES.get(cp);
            if (code != null) out.append(code);
            else out.appendCodePoint(cp);
        }
        return out.toString().trim();
    }

    private static boolean isEmojiCodePoint(int cp) {
        return (cp >= 0x1F000 && cp <= 0x1FAFF)
                || (cp >= 0x1F1E6 && cp <= 0x1F1FF)
                || (cp >= 0x2600 && cp <= 0x27BF)
                || (cp >= 0x2B00 && cp <= 0x2BFF)
                || cp == 0xFE0F || cp == 0x200D || cp == 0x20E3
                || cp == 0x3030 || cp == 0x303D || cp == 0x3297 || cp == 0x3299;
    }

    /** Learned conversation titles, for UI hints. */
    public static String knownConversationsHint() {
        String[] titles = MessageVault.knownTitles();
        if (titles.length == 0) return "No conversation titles learned yet.";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < titles.length && i < 12; i++) {
            if (i > 0) sb.append(", ");
            sb.append(titles[i]);
        }
        return "Known chats: " + sb;
    }
}
