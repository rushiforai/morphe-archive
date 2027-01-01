package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Bridge to host XChat: sync, E2EE messaging, media decryption, and receipts. */
final class XChatBridge {

    interface BoolCallback {
        void onResult(boolean ok, String detail);
    }

    interface MediaCallback {
        void onResolved(String localPath);
    }

    interface SecurityStatusCallback {
        void onResult(MessagesModel.SecurityStatus status);
    }

    interface KeyRecoveryCallback {
        void onResult(MessagesModel.KeyRecoveryResult result);
    }

    interface SafetyNumberCallback {
        void onResult(MessagesModel.SafetyNumberResult result);
    }

    interface StringCallback {
        void onResult(String value);
    }

    interface CreateGroupCallback {
        void onResult(boolean ok, String conversationIdOrError);
    }

    private static final String TAG = "F4THarpy";
    private static final long TIMEOUT_SEC = 20L;
    private static final long LIVE_DEBOUNCE_MS = 220L;
    private static final int MAX_NICKNAME_LENGTH = 32;

    private static final ExecutorService POOL = Executors.newFixedThreadPool(2);
    private static final ExecutorService SUSPEND_POOL = Executors.newCachedThreadPool();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<String, String> CLASS_NAMES = new HashMap<>();

    private static volatile boolean refreshScheduled;

    private static final Runnable LIVE_REFRESH_TASK = new Runnable() {
        @Override
        public void run() {
            refreshScheduled = false;
            Context ctx = HarpyAccount.getAppContext();
            if (ctx != null) {
                DmStore.refresh(ctx);
            }
        }
    };

    private XChatBridge() {
    }

    static void registerClasses(String packedSpec) {
        if (packedSpec == null || packedSpec.isEmpty()) return;
        String[] parts = packedSpec.split("\\|");
        synchronized (CLASS_NAMES) {
            for (String part : parts) {
                int eq = part.indexOf('=');
                if (eq > 0 && eq < part.length() - 1) {
                    CLASS_NAMES.put(part.substring(0, eq).trim(), part.substring(eq + 1).trim());
                }
            }
        }
        Log.i(TAG, "XChat classes registered: " + CLASS_NAMES.size());
    }

    static boolean isReady() {
        return resolveActiveGraph() != null && getClassName("sendHandler") != null;
    }

    /** Resolves the XChat ObjectGraph for the active user. */
    private static Object resolveActiveGraph() {
        long activeUid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
        if (activeUid <= 0L) return null;
        return app.ra1nify.f4t.extension.twitter.stock.StockUserGraph
                .resolveXChatGraph(activeUid);
    }

    private static long extractGraphUserId(Object graph) {
        if (graph == null) return 0L;
        for (Field f : graph.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            Class<?> ft = f.getType();
            if (!ft.getName().startsWith("com.x.models.")) continue;
            try {
                f.setAccessible(true);
                Object v = f.get(graph);
                if (v == null) continue;
                Field[] inner = ft.getDeclaredFields();
                int longCount = 0;
                long found = 0L;
                for (Field inf : inner) {
                    if (Modifier.isStatic(inf.getModifiers())) continue;
                    if (inf.getType() == long.class) {
                        inf.setAccessible(true);
                        found = inf.getLong(v);
                        longCount++;
                    }
                }
                if (longCount == 1 && found > 10000L) return found;
            } catch (Throwable ignored) {
            }
        }
        return 0L;
    }

    static void onDmEntryWritten() {
        if (refreshScheduled) return;
        refreshScheduled = true;
        MAIN.removeCallbacks(LIVE_REFRESH_TASK);
        MAIN.postDelayed(LIVE_REFRESH_TASK, LIVE_DEBOUNCE_MS);
    }

    /** Triggers immediate XChat sync. */
    static void triggerSync() {
        final Object graph = resolveActiveGraph();
        if (graph == null) return;
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Class<?> syncCls = loadClass("syncController");
                    if (syncCls == null) {
                        Log.w(TAG, "XChat triggerSync: syncController type not registered");
                        return;
                    }
                    Object syncCtrl = getSingleton(graph, "syncController");
                    if (!syncCls.isInstance(syncCtrl)) {
                        Log.w(TAG, "XChat triggerSync: sync controller type mismatch");
                        return;
                    }
                    // Invoke known sync entry points.
                    Method preferredC = null;
                    Method preferredD = null;
                    java.util.List<Method> fallbacks = new java.util.ArrayList<>();
                    for (Method m : syncCls.getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers()) || m.isSynthetic()) continue;
                        if (m.getParameterTypes().length != 0) continue;
                        if (m.getReturnType() != void.class) continue;
                        String methodName = m.getName().toLowerCase(java.util.Locale.ROOT);
                        if (methodName.contains("stop") || methodName.contains("close")
                                || methodName.contains("clear") || methodName.contains("destroy")
                                || methodName.contains("shutdown") || methodName.contains("dispose")
                                || methodName.contains("release") || methodName.contains("disconnect")
                                || methodName.contains("logout") || methodName.contains("delete")) {
                            continue;
                        }
                        if ("c".equals(m.getName())) {
                            if (preferredC == null) preferredC = m;
                        } else if ("d".equals(m.getName())) {
                            if (preferredD == null) preferredD = m;
                        } else {
                            fallbacks.add(m);
                        }
                    }
                    java.util.List<Method> ordered = new java.util.ArrayList<>();
                    if (preferredC != null) ordered.add(preferredC);
                    if (preferredD != null) ordered.add(preferredD);
                    ordered.addAll(fallbacks);
                    int invoked = 0;
                    for (Method m : ordered) {
                        if (invoked >= 2) break;
                        m.setAccessible(true);
                        try {
                            m.invoke(syncCtrl);
                            invoked++;
                            Log.i(TAG, "XChat triggerSync invoked " + m.getName()
                                    + " on " + syncCls.getName());
                        } catch (Throwable inner) {
                            Log.w(TAG, "XChat sync method " + m.getName() + " failed", inner);
                        }
                    }
                    if (invoked == 0) {
                        Log.w(TAG, "XChat triggerSync: no sync entry point invoked on "
                                + syncCls.getName());
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "XChat triggerSync failed", t);
                }
            }
        });
    }

    /** Sends a text or link message directly through the host E2EE MessageSendHandler. */
    static void sendText(final String conversationId, final String text,
                         final BoolCallback callback) {
        sendReplyText(conversationId, text, null, callback);
    }

    /** Sends a reply message. */
    static void sendReplyText(final String conversationId, final String text,
                              final MessagesModel.Message replyTarget,
                              final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()
                || text == null || text.trim().isEmpty()) {
            notifyBool(callback, false, "empty");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        final long activeUid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = getSingleton(graph, "sendHandler");
                    if (handler == null) {
                        notifyBool(callback, false, "send_handler_missing");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    if (convIdObj == null) {
                        notifyBool(callback, false, "invalid_conv_id");
                        return;
                    }
                    Object sentFrom = resolveEnum("sentFromEnum", "ConversationScreenComposer");
                    Object replyItem = (replyTarget != null && replyTarget.sequenceNumber > 0L)
                            ? buildReplyMessageProxy(graph.getClass().getClassLoader(), replyTarget)
                            : null;
                    Object params = buildSendTextParams(convIdObj, sentFrom, text.trim(),
                            Collections.emptyList(), replyItem);
                    if (params == null) {
                        notifyBool(callback, false, "params_build_failed");
                        return;
                    }
                    Object res = invokeSendHandler(handler, params);
                    boolean ok = res != null && !isFailureResult(res);
                    Log.i(TAG, "XChat sendText conv=" + conversationId
                            + " reply=" + (replyItem != null)
                            + " activeUid=" + activeUid
                            + " graphUid=" + extractGraphUserId(graph)
                            + " ok=" + ok + " res=" + res);
                    notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat sendText failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Forwards a message to a conversation. */
    static void forwardMessage(final Context context, final String sourceConversationId,
                               final String targetConversationId,
                               final MessagesModel.Message message,
                               final BoolCallback callback) {
        if (targetConversationId == null || targetConversationId.isEmpty()) {
            notifyBool(callback, false, "invalid_forward");
            return;
        }
        forwardMessageToMany(context, sourceConversationId,
                java.util.Collections.singletonList(targetConversationId), message, callback);
    }

    /** Forwards a message to up to five conversations. */
    static void forwardMessageToMany(final Context context, final String sourceConversationId,
                                     final List<String> targetConversationIds,
                                     final MessagesModel.Message message,
                                     final BoolCallback callback) {
        final List<String> targets = new java.util.ArrayList<String>();
        if (targetConversationIds != null) {
            java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<String>();
            for (int i = 0; i < targetConversationIds.size() && seen.size() < 5; i++) {
                String id = targetConversationIds.get(i);
                if (id != null) {
                    String trimmed = id.trim();
                    if (!trimmed.isEmpty()) seen.add(trimmed);
                }
            }
            targets.addAll(seen);
        }
        if (targets.isEmpty() || message == null) {
            notifyBool(callback, false, "invalid_forward");
            return;
        }
        final String text = message.text != null ? message.text.trim() : "";
        final MessagesModel.Attachment att =
                (message.attachments != null && !message.attachments.isEmpty())
                        ? message.attachments.get(0) : null;
        if (att != null && att.localPath != null && !att.localPath.isEmpty()) {
            File f = new File(att.localPath);
            if (f.exists() && f.length() > 0L) {
                fanOutMediaForward(context, targets, f, guessMimeForAttachment(att), text, callback);
                return;
            }
        }
        if (att != null && att.url != null && !att.url.isEmpty() && context != null) {
            final String decryptConvId =
                    (sourceConversationId != null && !sourceConversationId.isEmpty())
                            ? sourceConversationId : targets.get(0);
            resolveEncryptedMedia(context, decryptConvId, message, att,
                    new MediaCallback() {
                        @Override
                        public void onResolved(String path) {
                            if (path != null && !path.isEmpty()) {
                                File f = new File(path);
                                if (f.exists() && f.length() > 0L) {
                                    fanOutMediaForward(context, targets, f,
                                            guessMimeForAttachment(att), text, callback);
                                    return;
                                }
                            }
                            if (!text.isEmpty()) {
                                fanOutTextForward(targets, text, callback);
                            } else {
                                notifyBool(callback, false, "media_resolve_failed");
                            }
                        }
                    });
            return;
        }
        if (text.isEmpty()) {
            notifyBool(callback, false, "empty");
            return;
        }
        fanOutTextForward(targets, text, callback);
    }

    private static void fanOutMediaForward(final Context context, final List<String> targets,
                                           final File file, final String mime,
                                           final String text, final BoolCallback callback) {
        final int total = targets.size();
        final java.util.concurrent.atomic.AtomicInteger remaining =
                new java.util.concurrent.atomic.AtomicInteger(total);
        final java.util.concurrent.atomic.AtomicInteger okCount =
                new java.util.concurrent.atomic.AtomicInteger(0);
        final Uri uri = Uri.fromFile(file);
        for (int i = 0; i < total; i++) {
            final String targetId = targets.get(i);
            sendMedia(context, targetId, uri, mime, text, new BoolCallback() {
                @Override
                public void onResult(boolean ok, String detail) {
                    if (ok) okCount.incrementAndGet();
                    if (remaining.decrementAndGet() == 0) {
                        int succ = okCount.get();
                        notifyBool(callback, succ > 0, succ + "/" + total);
                    }
                }
            });
        }
    }

    private static void fanOutTextForward(final List<String> targets, final String text,
                                          final BoolCallback callback) {
        final int total = targets.size();
        final java.util.concurrent.atomic.AtomicInteger remaining =
                new java.util.concurrent.atomic.AtomicInteger(total);
        final java.util.concurrent.atomic.AtomicInteger okCount =
                new java.util.concurrent.atomic.AtomicInteger(0);
        for (int i = 0; i < total; i++) {
            final String targetId = targets.get(i);
            sendText(targetId, text, new BoolCallback() {
                @Override
                public void onResult(boolean ok, String detail) {
                    if (ok) okCount.incrementAndGet();
                    if (remaining.decrementAndGet() == 0) {
                        int succ = okCount.get();
                        notifyBool(callback, succ > 0, succ + "/" + total);
                    }
                }
            });
        }
    }

    private static String guessMimeForAttachment(MessagesModel.Attachment att) {
        if (att == null) return "image/jpeg";
        if (att.isVideo()) return "video/mp4";
        if (att.isGif()) return "image/gif";
        if (att.isAudio()) return "audio/mp4";
        if (att.localPath != null) {
            String low = att.localPath.toLowerCase(java.util.Locale.ROOT);
            if (low.endsWith(".png")) return "image/png";
            if (low.endsWith(".webp")) return "image/webp";
            if (low.endsWith(".gif")) return "image/gif";
            if (low.endsWith(".mp4")) return "video/mp4";
        }
        return "image/jpeg";
    }

    /** Calls host XChat l7 (MessageRequests): op "a"=Delete, "b"=Accept, "c"=Block. */
    static void handleMessageRequest(final String conversationId, final String opName,
                                     final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()) {
            notifyBool(callback, false, "empty");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object ifaceTarget = resolveMessageRequestsImpl(graph);
                    if (ifaceTarget == null) {
                        notifyBool(callback, false, "message_requests_unavailable");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    if (convIdObj == null) {
                        notifyBool(callback, false, "invalid_conv_id");
                        return;
                    }
                    Class<?> l7Cls = loadClass("messageRequestsInterface");
                    Class<?> targetCls = l7Cls != null ? l7Cls : ifaceTarget.getClass();
                    Method target = null;
                    for (Method m : targetCls.getDeclaredMethods()) {
                        Class<?>[] p = m.getParameterTypes();
                        if (opName.equals(m.getName()) && p.length == 2
                                && p[0].isInstance(convIdObj) && isContinuationParam(p[1])) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        notifyBool(callback, false, "message_requests_method_missing");
                        return;
                    }
                    target.setAccessible(true);
                    Object res = invokeSuspend(ifaceTarget, target, new Object[]{convIdObj, null});
                    boolean ok = res != null && !isFailureResult(res);
                    Log.i(TAG, "XChat messageRequest op=" + opName + " conv=" + conversationId
                            + " ok=" + ok + " res=" + res);
                    notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat messageRequest op=" + opName + " failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    private static Object resolveMessageRequestsImpl(Object graph) {
        Object repo = findSingletonDeep(graph, "messageRequestsRepo");
        if (repo != null) return repo;
        Class<?> l7Cls = loadClass("messageRequestsInterface");
        if (l7Cls == null) return null;
        try {
            return searchGraphRecursive(graph, l7Cls, 0,
                    new java.util.IdentityHashMap<Object, Boolean>());
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Pins or edits a pinned message via host XChat y1.c(w9, n8, int, boolean, Continuation). */
    static void pinMessage(final String conversationId, final long sequenceNumber,
                           final boolean isEdit, final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty() || sequenceNumber <= 0L) {
            notifyBool(callback, false, "invalid_pin_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = findSingletonDeep(graph, "pinMessageHandler");
                    if (handler == null) {
                        notifyBool(callback, false, "pin_handler_missing");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    Object seqObj = constructSingleLongWrapper(loadClass("seqIdClass"), sequenceNumber);
                    if (convIdObj == null || seqObj == null) {
                        notifyBool(callback, false, "invalid_pin_params");
                        return;
                    }
                    Method target = null;
                    for (Method m : handler.getClass().getDeclaredMethods()) {
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 5 && p[0].isInstance(convIdObj)
                                && p[1].isInstance(seqObj) && p[2] == int.class
                                && p[3] == boolean.class && isContinuationParam(p[4])) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        notifyBool(callback, false, "pin_method_missing");
                        return;
                    }
                    target.setAccessible(true);
                    Object res = invokeSuspend(handler, target,
                            new Object[]{convIdObj, seqObj, 0, isEdit ? Boolean.TRUE : Boolean.FALSE, null});
                    boolean ok = !isFailureResult(res);
                    Log.i(TAG, "XChat pinMessage conv=" + conversationId + " seq=" + sequenceNumber
                            + " ok=" + ok + " res=" + res);
                    notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat pinMessage failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Unpins a message via host XChat n3.h(w9, n8, int, Continuation). */
    static void unpinMessage(final String conversationId, final long sequenceNumber,
                             final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty() || sequenceNumber <= 0L) {
            notifyBool(callback, false, "invalid_unpin_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = findSingletonDeep(graph, "unpinMessageHandler");
                    if (handler == null) {
                        notifyBool(callback, false, "unpin_handler_missing");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    Object seqObj = constructSingleLongWrapper(loadClass("seqIdClass"), sequenceNumber);
                    if (convIdObj == null || seqObj == null) {
                        notifyBool(callback, false, "invalid_unpin_params");
                        return;
                    }
                    Method target = null;
                    for (Method m : handler.getClass().getDeclaredMethods()) {
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 4 && p[0].isInstance(convIdObj)
                                && p[1].isInstance(seqObj) && p[2] == int.class
                                && isContinuationParam(p[3])) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        notifyBool(callback, false, "unpin_method_missing");
                        return;
                    }
                    target.setAccessible(true);
                    Object res = invokeSuspend(handler, target,
                            new Object[]{convIdObj, seqObj, 0, null});
                    boolean ok = !isFailureResult(res);
                    Log.i(TAG, "XChat unpinMessage conv=" + conversationId + " seq=" + sequenceNumber
                            + " ok=" + ok + " res=" + res);
                    notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat unpinMessage failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Adds an emoji reaction via host XChat d2.a(w9, String, a3, n8, Continuation). */
    static void addReaction(final String conversationId, final long sequenceNumber,
                            final String emoji, final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()
                || sequenceNumber <= 0L || emoji == null || emoji.trim().isEmpty()) {
            notifyBool(callback, false, "invalid_reaction_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = findSingletonDeep(graph, "reactionHandler");
                    if (handler == null) {
                        notifyBool(callback, false, "reaction_handler_missing");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    Object seqObj = constructSingleLongWrapper(loadClass("seqIdClass"), sequenceNumber);
                    if (convIdObj == null || seqObj == null) {
                        notifyBool(callback, false, "invalid_reaction_params");
                        return;
                    }
                    Method target = null;
                    for (Method m : handler.getClass().getDeclaredMethods()) {
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 5 && p[0].isInstance(convIdObj)
                                && p[1] == String.class && p[3].isInstance(seqObj)
                                && isContinuationParam(p[4])) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        notifyBool(callback, false, "reaction_method_missing");
                        return;
                    }
                    target.setAccessible(true);
                    Object res = invokeSuspend(handler, target,
                            new Object[]{convIdObj, emoji.trim(), null, seqObj, null});
                    boolean ok = !isFailureResult(res);
                    Log.i(TAG, "XChat addReaction conv=" + conversationId + " seq=" + sequenceNumber
                            + " ok=" + ok);
                    notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat addReaction failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Removes an emoji reaction by invoking the inlined XChat c2 SuspendLambda. */
    static void removeReaction(final String conversationId, final long sequenceNumber,
                               final String emoji, final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()
                || sequenceNumber <= 0L || emoji == null || emoji.trim().isEmpty()) {
            notifyBool(callback, false, "invalid_reaction_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = findSingletonDeep(graph, "reactionHandler");
                    Class<?> lambdaCls = loadClass("reactionRemoveLambda");
                    if (handler == null || lambdaCls == null) {
                        notifyBool(callback, false, "reaction_remove_unavailable");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    Object seqObj = constructSingleLongWrapper(loadClass("seqIdClass"), sequenceNumber);
                    if (convIdObj == null || seqObj == null) {
                        notifyBool(callback, false, "invalid_reaction_params");
                        return;
                    }
                    Constructor<?> ctor = null;
                    for (Constructor<?> c : lambdaCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 6 && p[1].isInstance(handler)
                                && p[2].isInstance(convIdObj) && p[3].isInstance(seqObj)
                                && p[4] == String.class && isContinuationParam(p[5])) {
                            ctor = c;
                            break;
                        }
                    }
                    if (ctor == null) {
                        notifyBool(callback, false, "reaction_remove_ctor_missing");
                        return;
                    }
                    ClassLoader cl = graph.getClass().getClassLoader();
                    final CountDownLatch latch = new CountDownLatch(1);
                    final Object[] box = new Object[1];
                    Object cont = newProxyContinuation(cl, latch, box);
                    ctor.setAccessible(true);
                    final Object lambda = ctor.newInstance(null, handler, convIdObj, seqObj,
                            emoji.trim(), cont);
                    final Method invokeSuspendMethod = lambdaCls.getDeclaredMethod(
                            "invokeSuspend", Object.class);
                    invokeSuspendMethod.setAccessible(true);
                    Class<?> unitCls = Class.forName("kotlin.Unit", false, cl);
                    final Object unit = unitCls.getField("INSTANCE").get(null);
                    Future<Object> future = SUSPEND_POOL.submit(new Callable<Object>() {
                        @Override
                        public Object call() throws Exception {
                            Object ret = invokeSuspendMethod.invoke(lambda, unit);
                            if (isSuspended(ret)) {
                                if (!latch.await(TIMEOUT_SEC, TimeUnit.SECONDS)) {
                                    throw new TimeoutException(
                                            "XChat removeReaction timed out");
                                }
                                ret = box[0];
                            }
                            return ret;
                        }
                    });
                    Object ret;
                    try {
                        ret = future.get(TIMEOUT_SEC + 5L, TimeUnit.SECONDS);
                    } catch (ExecutionException e) {
                        Throwable cause = e.getCause();
                        if (cause instanceof Exception) throw (Exception) cause;
                        if (cause instanceof Error) throw (Error) cause;
                        throw e;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw e;
                    }
                    boolean ok = !isFailureResult(ret);
                    Log.i(TAG, "XChat removeReaction conv=" + conversationId
                            + " seq=" + sequenceNumber + " ok=" + ok);
                    notifyBool(callback, ok, ok ? "" : String.valueOf(ret));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat removeReaction failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Pins or unpins a conversation via pinConvHandler's db.j1.y and job.r0.a(Pins). */
    static void setConversationPinned(final String conversationId, final boolean pinned,
                                      final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()) {
            notifyBool(callback, false, "invalid_pin_conv_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = findSingletonDeep(graph, "pinConvHandler");
                    if (handler == null) {
                        notifyBool(callback, false, "pin_conv_handler_missing");
                        return;
                    }
                    Class<?> syncJobCls = loadClass("userMetadataSyncJob");
                    if (syncJobCls == null) {
                        notifyBool(callback, false, "metadata_sync_job_unavailable");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    if (convIdObj == null) {
                        notifyBool(callback, false, "invalid_conv_id");
                        return;
                    }
                    Class<?> seqCls = loadClass("seqIdClass");
                    Object dbObj = null;
                    Object syncJobObj = null;
                    Method updateMethod = null;
                    for (Field f : handler.getClass().getDeclaredFields()) {
                        if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                        Class<?> ft = f.getType();
                        if (ft.isPrimitive() || isCoroutineContextType(ft)) continue;
                        f.setAccessible(true);
                        Object val = f.get(handler);
                        if (val == null) continue;
                        if (syncJobCls.isAssignableFrom(ft) || syncJobCls.isInstance(val)) {
                            if (syncJobObj == null) syncJobObj = val;
                        } else if (dbObj == null) {
                            Method candidate = findPinConvDbMethod(val, convIdObj, seqCls);
                            if (candidate != null) {
                                dbObj = val;
                                updateMethod = candidate;
                            }
                        }
                    }
                    if (dbObj == null || updateMethod == null) {
                        notifyBool(callback, false, "pin_conv_db_missing");
                        return;
                    }
                    if (syncJobObj == null) {
                        notifyBool(callback, false, "metadata_sync_job_missing");
                        return;
                    }
                    Object syncTypeEnum = resolveEnum("userMetadataSyncType", "Pins");
                    if (syncTypeEnum == null) {
                        notifyBool(callback, false, "metadata_sync_type_missing");
                        return;
                    }
                    Method syncMethod = findMetadataSyncMethod(syncJobObj, syncTypeEnum);
                    if (syncMethod == null) {
                        notifyBool(callback, false, "metadata_sync_method_missing");
                        return;
                    }
                    updateMethod.setAccessible(true);
                    Object res = invokeSuspend(dbObj, updateMethod,
                            new Object[]{convIdObj, pinned ? Boolean.TRUE : Boolean.FALSE, null, null});
                    boolean ok = !isFailureResult(res);
                    if (ok) {
                        syncMethod.setAccessible(true);
                        syncMethod.invoke(syncJobObj, syncTypeEnum);
                    }
                    Log.i(TAG, "XChat setConversationPinned conv=" + conversationId
                            + " pinned=" + pinned + " ok=" + ok + " res=" + res);
                    notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat setConversationPinned failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Sets or clears a peer user's nickname via host XChat nicknameHandler.a(jh, new, orig, cont). */
    static void setUserNickname(final String peerUserId, final String newNickname,
                                final String originalNickname, final BoolCallback callback) {
        final long peerUid = parseLongSafe(peerUserId);
        if (peerUid <= 0L) {
            notifyBool(callback, false, "invalid_peer_id");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        final String cleanNew;
        if (newNickname == null || newNickname.trim().isEmpty()) {
            cleanNew = null;
        } else {
            String trimmed = newNickname.trim();
            if (trimmed.length() > MAX_NICKNAME_LENGTH) {
                int end = MAX_NICKNAME_LENGTH;
                if (Character.isHighSurrogate(trimmed.charAt(end - 1))) {
                    end--;
                }
                cleanNew = trimmed.substring(0, end);
            } else {
                cleanNew = trimmed;
            }
        }
        final String origOrNull = (originalNickname == null || originalNickname.trim().isEmpty())
                ? null : originalNickname;
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = findSingletonDeep(graph, "nicknameHandler");
                    if (handler == null) {
                        notifyBool(callback, false, "nickname_handler_missing");
                        return;
                    }
                    Object jhObj = wrapUserIdForGraph(graph.getClass().getClassLoader(), peerUid);
                    if (jhObj == null) {
                        notifyBool(callback, false, "user_id_wrap_failed");
                        return;
                    }
                    Method target = null;
                    Method fallback = null;
                    for (Method m : handler.getClass().getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers()) || m.isSynthetic()) continue;
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 4 && p[0].isInstance(jhObj)
                                && p[1] == String.class && p[2] == String.class
                                && isContinuationParam(p[3])) {
                            if ("a".equals(m.getName())) {
                                target = m;
                                break;
                            }
                            if (fallback == null) fallback = m;
                        }
                    }
                    if (target == null) target = fallback;
                    if (target == null) {
                        notifyBool(callback, false, "nickname_method_missing");
                        return;
                    }
                    target.setAccessible(true);
                    Object res = invokeSuspend(handler, target,
                            new Object[]{jhObj, cleanNew, origOrNull, null});
                    boolean ok = !isFailureResult(res);
                    Log.i(TAG, "XChat setUserNickname cleared=" + (cleanNew == null)
                            + " ok=" + ok + " res=" + res);
                    notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat setUserNickname failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Reads a peer user's nickname via host XChat nicknameHandler's db.v9.d(jh, cont). */
    static void getUserNickname(final String peerUserId, final StringCallback callback) {
        if (callback == null) return;
        final long peerUid = parseLongSafe(peerUserId);
        if (peerUid <= 0L) {
            notifyString(callback, "");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyString(callback, "");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                String nickname = "";
                try {
                    Object handler = findSingletonDeep(graph, "nicknameHandler");
                    if (handler == null) {
                        notifyString(callback, "");
                        return;
                    }
                    Object jhObj = wrapUserIdForGraph(graph.getClass().getClassLoader(), peerUid);
                    if (jhObj == null) {
                        notifyString(callback, "");
                        return;
                    }
                    Class<?> syncJobCls = loadClass("userMetadataSyncJob");
                    Object dbObj = null;
                    Method target = null;
                    for (Field f : handler.getClass().getDeclaredFields()) {
                        if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                        Class<?> ft = f.getType();
                        if (ft.isPrimitive() || isCoroutineContextType(ft)) continue;
                        if (syncJobCls != null && syncJobCls.isAssignableFrom(ft)) continue;
                        f.setAccessible(true);
                        Object candidate = f.get(handler);
                        if (candidate == null) continue;
                        if (syncJobCls != null && syncJobCls.isInstance(candidate)) continue;
                        Method m = findUserIdSuspendMethod(candidate, jhObj);
                        if (m != null) {
                            dbObj = candidate;
                            target = m;
                            break;
                        }
                    }
                    if (dbObj == null || target == null) {
                        notifyString(callback, "");
                        return;
                    }
                    target.setAccessible(true);
                    Object res = invokeSuspend(dbObj, target, new Object[]{jhObj, null});
                    if (res instanceof String) {
                        nickname = (String) res;
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "XChat getUserNickname failed", t);
                }
                notifyString(callback, nickname);
            }
        });
    }

    /** Minimal Proxy implementing com.x.dm.api.model.x5 for structured reply u7.e. */
    private static Object buildReplyMessageProxy(ClassLoader cl,
                                                 final MessagesModel.Message msg) {
        final Class<?> x5Cls = loadClass("messageItemInterface");
        final Class<?> seqCls = loadClass("seqIdClass");
        if (x5Cls == null || !x5Cls.isInterface() || seqCls == null) return null;
        final Object seqObj = constructSingleLongWrapper(seqCls, msg.sequenceNumber);
        if (seqObj == null) return null;
        try {
            return Proxy.newProxyInstance(cl, new Class<?>[]{x5Cls},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args)
                                throws Throwable {
                            String n = method.getName();
                            if ("getId".equals(n)) return msg.id != null ? msg.id : "";
                            if ("i".equals(n)) return seqObj;
                            if ("r".equals(n)) return msg.text != null ? msg.text : "";
                            if ("c".equals(n) || "l".equals(n)) return Collections.emptyList();
                            if ("e".equals(n) || "n".equals(n) || "u".equals(n)
                                    || "f".equals(n) || "j".equals(n)) return null;
                            if ("toString".equals(n)) return "HarpyReplyItem(" + msg.id + ")";
                            if ("hashCode".equals(n)) return msg.id != null ? msg.id.hashCode() : 0;
                            if ("equals".equals(n)) return proxy == (args != null && args.length > 0 ? args[0] : null);
                            Class<?> rt = method.getReturnType();
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return 0;
                            if (rt == long.class) return 0L;
                            return null;
                        }
                    });
        } catch (Throwable t) {
            Log.w(TAG, "buildReplyMessageProxy failed", t);
            return null;
        }
    }

    /** Sends a local media URI through the host E2EE send handler. */
    static void sendMedia(final Context context, final String conversationId,
                          final Uri uri, final String mimeType, final String caption,
                          final BoolCallback callback) {
        if (context == null || conversationId == null || conversationId.isEmpty() || uri == null) {
            notifyBool(callback, false, "invalid_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        final Context app = context.getApplicationContext();
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = getSingleton(graph, "sendHandler");
                    if (handler == null) {
                        notifyBool(callback, false, "send_handler_missing");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    if (convIdObj == null) {
                        notifyBool(callback, false, "invalid_conv_id");
                        return;
                    }
                    File staged = stageLocalMediaFile(app, uri, mimeType);
                    if (staged == null || !staged.exists() || staged.length() <= 0) {
                        notifyBool(callback, false, "stage_failed");
                        return;
                    }
                    boolean submitted = false;
                    try {
                        Object pendingAttachment = buildPendingMediaAttachment(staged, mimeType);
                        if (pendingAttachment == null) {
                            notifyBool(callback, false, "pending_attachment_failed");
                            return;
                        }
                        Object sentFrom = resolveEnum("sentFromEnum", "ConversationScreenComposer");
                        List<Object> attachments = Collections.singletonList(pendingAttachment);
                        String trimmed = caption != null ? caption.trim() : "";
                        Object params = !trimmed.isEmpty()
                                ? buildSendTextParams(convIdObj, sentFrom, trimmed, attachments, null)
                                : buildSendAttachmentParams(convIdObj, sentFrom, attachments);
                        if (params == null) {
                            notifyBool(callback, false, "params_build_failed");
                            return;
                        }
                        Object res = invokeSendHandler(handler, params);
                        boolean ok = res != null && !isFailureResult(res);
                        submitted = ok;
                        Log.i(TAG, "XChat sendMedia conv=" + conversationId + " ok=" + ok + " res=" + res);
                        notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                    } finally {
                        if (!submitted) {
                            try {
                                staged.delete();
                            } catch (Throwable ignored) {
                            }
                        } else {
                            cleanupOldStagedMedia(staged.getParentFile());
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "XChat sendMedia failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Sends a server-side MarkConversationReadEvent via LastSeenSendHandler. */
    static void markReadOnServer(final String conversationId, final long sequenceNumber) {
        if (conversationId == null || conversationId.isEmpty() || sequenceNumber <= 0L) return;
        final Object graph = resolveActiveGraph();
        if (graph == null) return;
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = getSingleton(graph, "lastSeenHandler");
                    if (handler == null) return;
                    Object convIdObj = parseConversationId(conversationId);
                    if (convIdObj == null) return;
                    Method target5 = null;
                    Method target3 = null;
                    for (Method m : handler.getClass().getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers())) continue;
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 5 && "b".equals(m.getName())
                                && p[0].isInstance(convIdObj)
                                && List.class.isAssignableFrom(p[1])
                                && (p[2] == boolean.class || p[2] == Boolean.class)
                                && isContinuationParam(p[4])) {
                            target5 = m;
                            break;
                        }
                        if (p.length == 3 && p[0].isInstance(convIdObj)
                                && isContinuationParam(p[2])) {
                            target3 = m;
                        }
                    }
                    if (target5 != null) {
                        Class<?> elemType = null;
                        java.lang.reflect.Type genList = target5.getGenericParameterTypes()[1];
                        if (genList instanceof java.lang.reflect.ParameterizedType) {
                            java.lang.reflect.Type[] typeArgs =
                                    ((java.lang.reflect.ParameterizedType) genList).getActualTypeArguments();
                            if (typeArgs.length == 1 && typeArgs[0] instanceof Class<?>) {
                                elemType = (Class<?>) typeArgs[0];
                            }
                        }
                        if (elemType == null && target3 != null) {
                            elemType = target3.getParameterTypes()[1];
                        }
                        Object seqObj = elemType != null
                                ? constructSingleLongWrapper(elemType, sequenceNumber) : null;
                        if (seqObj != null) {
                            Class<?> p3 = target5.getParameterTypes()[3];
                            Object arg3 = (p3 == boolean.class || p3 == Boolean.class)
                                    ? Boolean.FALSE : null;
                            target5.setAccessible(true);
                            invokeSuspend(handler, target5, new Object[]{
                                    convIdObj,
                                    java.util.Collections.singletonList(seqObj),
                                    Boolean.TRUE,
                                    arg3,
                                    null
                            });
                            return;
                        }
                    }
                    if (target3 == null) return;
                    Object seqObj = constructSingleLongWrapper(target3.getParameterTypes()[1],
                            sequenceNumber);
                    if (seqObj == null) return;
                    target3.setAccessible(true);
                    invokeSuspend(handler, target3, new Object[]{convIdObj, seqObj, null});
                } catch (Throwable t) {
                    Log.w(TAG, "XChat markReadOnServer failed", t);
                }
            }
        });
    }

    /** Requests host decryption of an E2EE attachment and resolves its local path. */
    static void resolveEncryptedMedia(final Context context,
                                      final String conversationId,
                                      final MessagesModel.Message msg,
                                      final MessagesModel.Attachment att,
                                      final MediaCallback callback) {
        if (context == null || conversationId == null || msg == null || att == null
                || att.mediaHashKey == null || att.mediaHashKey.isEmpty()) {
            notifyMedia(callback, null);
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyMedia(callback, null);
            return;
        }
        final Context app = context.getApplicationContext();
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                String resolvedPath = null;
                try {
                    Object resolver = getSingleton(graph, "mediaResolver");
                    Object convIdObj = parseConversationId(conversationId);
                    if (resolver != null && convIdObj != null) {
                        Object specObj = buildNeedsResolving(msg, att);
                        if (specObj != null) {
                            Method target = null;
                            for (Method m : resolver.getClass().getDeclaredMethods()) {
                                if (Modifier.isStatic(m.getModifiers())) continue;
                                Class<?>[] p = m.getParameterTypes();
                                if (p.length == 4 && p[0].isInstance(convIdObj)
                                        && p[1].isInstance(specObj)
                                        && isContinuationParam(p[3])) {
                                    target = m;
                                    break;
                                }
                            }
                            if (target != null) {
                                target.setAccessible(true);
                                invokeSuspend(resolver, target,
                                        new Object[]{convIdObj, specObj, null, null});
                                resolvedPath = DmStore.lookupLocalAttachmentPath(
                                        app, msg.id, att.attachmentId);
                            }
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "XChat resolveEncryptedMedia failed", t);
                }
                notifyMedia(callback, resolvedPath);
            }
        });
    }

    /** Computes canonical 1:1 conversation ID for (myUserId, peerUserId). */
    static String canonicalOneToOneId(String myUserId, String peerUserId) {
        if (myUserId == null || peerUserId == null
                || myUserId.isEmpty() || peerUserId.isEmpty()) {
            return "";
        }
        try {
            long a = Long.parseLong(myUserId.trim());
            long b = Long.parseLong(peerUserId.trim());
            return a <= b ? (a + ":" + b) : (b + ":" + a);
        } catch (Throwable ignored) {
            return myUserId + ":" + peerUserId;
        }
    }

    /** Computes the 12x5-digit safety number from two keys. */
    static List<String> computeSafetyNumberBlocks(long myUserId, byte[] myKey,
                                                  long peerUserId, byte[] peerKey) {
        if (myKey == null || peerKey == null || myKey.length < 20 || peerKey.length < 20) {
            return Collections.emptyList();
        }
        byte[] a = myUserId < peerUserId ? myKey : peerKey;
        byte[] b = myUserId < peerUserId ? peerKey : myKey;
        int minLen = Math.min(a.length, b.length);
        long[] limbs = new long[12];
        for (int i = 0; i < minLen; i++) {
            long sum = (a[i] + b[i]) & 0xFFL;
            long carry = 0L;
            for (int j = 0; j < 12; j++) {
                long v = (limbs[j] << 8) + carry;
                limbs[j] = v % 100000L;
                carry = v / 100000L;
            }
            for (int j = 0; j < 12; j++) {
                long v = limbs[j] + sum;
                limbs[j] = v % 100000L;
                sum = v / 100000L;
                if (sum == 0L) break;
            }
        }
        java.util.ArrayList<String> blocks = new java.util.ArrayList<>(12);
        for (int i = 11; i >= 0; i--) {
            String digits = String.valueOf(limbs[i]);
            StringBuilder padded = new StringBuilder(5);
            for (int p = digits.length(); p < 5; p++) {
                padded.append('0');
            }
            padded.append(digits);
            blocks.add(padded.toString());
        }
        return blocks;
    }

    /** Reads non-secret local key security state plus optional host Juicebox bridge status. */
    static void fetchSecurityStatus(final Context context, final SecurityStatusCallback cb) {
        if (cb == null) return;
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                final MessagesModel.SecurityStatus status =
                        DmStore.readLocalSecurityStatus(context);
                Object graph = resolveActiveGraph();
                Object keypairMgr = graph != null
                        ? findSingletonDeep(graph, "keypairManager") : null;
                status.hostBridgeAvailable = keypairMgr != null;
                if (keypairMgr != null) {
                    try {
                        Method checkMethod = findSuspendNoArgMethod(keypairMgr, "l");
                        if (checkMethod != null) {
                            Object res = invokeSuspend(keypairMgr, checkMethod, new Object[]{null});
                            if (res != null) {
                                status.hostBackupState = formatBackupState(res);
                            }
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "XChat checkBackupState failed", t);
                    }
                }
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        cb.onResult(status);
                    }
                });
            }
        });
    }

    /** Runs the host Juicebox PIN recovery flow. */
    static void recoverKeyWithPin(final String pin, final KeyRecoveryCallback cb) {
        if (pin == null || pin.trim().isEmpty()) {
            MessagesModel.KeyRecoveryResult empty = new MessagesModel.KeyRecoveryResult();
            empty.success = false;
            empty.reason = MessagesModel.KeyRecoveryResult.INVALID_PIN;
            notifyRecovery(cb, empty);
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            MessagesModel.KeyRecoveryResult unavailable = new MessagesModel.KeyRecoveryResult();
            unavailable.success = false;
            unavailable.reason = MessagesModel.KeyRecoveryResult.UNAVAILABLE;
            unavailable.message = "XChat graph unavailable";
            notifyRecovery(cb, unavailable);
            return;
        }
        final String secret = pin.trim();
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                MessagesModel.KeyRecoveryResult out = new MessagesModel.KeyRecoveryResult();
                try {
                    Object keypairMgr = findSingletonDeep(graph, "keypairManager");
                    if (keypairMgr == null) {
                        out.success = false;
                        out.reason = MessagesModel.KeyRecoveryResult.UNAVAILABLE;
                        out.message = "keypair manager unavailable";
                        notifyRecovery(cb, out);
                        return;
                    }
                    Method recoverMethod = findRecoverPinMethod(keypairMgr);
                    if (recoverMethod == null) {
                        out.success = false;
                        out.reason = MessagesModel.KeyRecoveryResult.UNAVAILABLE;
                        out.message = "recovery method unavailable";
                        notifyRecovery(cb, out);
                        return;
                    }
                    recoverMethod.setAccessible(true);
                    Object res = invokeSuspend(keypairMgr, recoverMethod,
                            new Object[]{secret, null});
                    parseJuiceboxRecoveryResult(res, out);
                    if (out.success) {
                        Context ctx = HarpyAccount.getAppContext();
                        if (ctx != null) DmStore.refresh(ctx);
                        triggerSync();
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "XChat key recovery failed");
                    out.success = false;
                    out.reason = MessagesModel.KeyRecoveryResult.TRANSIENT;
                    out.message = t.getClass().getSimpleName();
                }
                notifyRecovery(cb, out);
            }
        });
    }

    /** Creates an XChat passcode backup of device keys. */
    static void createPasscode(final String pin, final BoolCallback cb) {
        if (pin == null || pin.trim().isEmpty()) {
            notifyBool(cb, false, "invalid_pin");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(cb, false, "xchat_graph_unavailable");
            return;
        }
        final String secret = pin.trim();
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object keypairMgr = findSingletonDeep(graph, "keypairManager");
                    if (keypairMgr == null) {
                        notifyBool(cb, false, "keypair_manager_unavailable");
                        return;
                    }
                    Class<?> customCls = loadClass("passcodeCustomType");
                    if (customCls == null) {
                        notifyBool(cb, false, "passcode_type_unavailable");
                        return;
                    }
                    Object customObj = constructSingleStringWrapper(customCls, secret);
                    if (customObj == null) {
                        notifyBool(cb, false, "passcode_type_unavailable");
                        return;
                    }
                    Method createMethod = findCreatePasscodeMethod(keypairMgr, customCls);
                    if (createMethod == null) {
                        notifyBool(cb, false, "create_passcode_unavailable");
                        return;
                    }
                    createMethod.setAccessible(true);
                    Object res = invokeSuspend(keypairMgr, createMethod,
                            new Object[]{customObj, null});
                    String detail = parsePasscodeCreateResult(res);
                    boolean ok = detail == null;
                    Log.i(TAG, "XChat createPasscode via " + createMethod.getName()
                            + " -> " + (res != null ? res.getClass().getSimpleName() : "null"));
                    if (ok) {
                        Context ctx = HarpyAccount.getAppContext();
                        if (ctx != null) DmStore.refresh(ctx);
                        triggerSync();
                    }
                    notifyBool(cb, ok, ok ? "ok" : detail);
                } catch (Throwable t) {
                    Log.w(TAG, "XChat createPasscode failed", t);
                    notifyBool(cb, false, t.getClass().getSimpleName());
                }
            }
        });
    }

    private static Method findCreatePasscodeMethod(Object keypairMgr, Class<?> customCls) {
        Method fallback = null;
        for (Method m : keypairMgr.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == customCls && isContinuationParam(p[1])) {
                if ("e".equals(m.getName())) return m;
                if (fallback == null) fallback = m;
            }
        }
        return fallback;
    }

    /** Returns null on host Success, otherwise a short non-secret failure reason. */
    private static String parsePasscodeCreateResult(Object res) {
        if (res == null) return "Transient";
        String text = String.valueOf(res);
        if (text.startsWith("Success")) return null;
        if (text.startsWith("Failure")) {
            String reason = extractBetween(text, "reason=", ")");
            return reason.isEmpty() ? "Failure" : reason.trim();
        }
        for (Field f : res.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object v = f.get(res);
                if (v instanceof Enum<?>) return ((Enum<?>) v).name();
            } catch (Throwable ignored) {
            }
        }
        return res.getClass().getSimpleName();
    }

    /** Deletes local XChat key material. */
    static void deleteLocalKeys(final BoolCallback cb) {
        if (cb == null) return;
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                Context ctx = HarpyAccount.getAppContext();
                if (ctx == null) {
                    notifyBool(cb, false, "app_context_unavailable");
                    return;
                }
                int deleted = DmStore.deleteLocalKeyMaterial(ctx);
                if (deleted > 0) {
                    DmStore.refresh(ctx);
                    notifyBool(cb, true, "deleted_" + deleted);
                } else if (deleted == 0) {
                    notifyBool(cb, false, "no_local_keys");
                } else {
                    notifyBool(cb, false, "live_db_unavailable");
                }
            }
        });
    }

    /** Fetches safety number blocks for a 1:1 peer. */
    static void fetchSafetyNumber(final Context context, final String peerUserId,
                                  final SafetyNumberCallback cb) {
        if (cb == null) return;
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                final MessagesModel.SafetyNumberResult result =
                        DmStore.readCachedSafetyNumber(context, peerUserId);
                long peerUidNum = parseLongSafe(peerUserId);
                Object graph = resolveActiveGraph();
                if (graph != null && peerUidNum > 0L) {
                    try {
                        Object handler = findSingletonDeep(graph, "safetyNumberHandler");
                        if (handler != null) {
                            Method compute = findSafetyComputeMethod(handler);
                            if (compute != null) {
                                Object jhObj = constructSingleLongWrapper(
                                        compute.getParameterTypes()[0], peerUidNum);
                                if (jhObj != null) {
                                    compute.setAccessible(true);
                                    Object res = invokeSuspend(handler, compute,
                                            new Object[]{jhObj, null});
                                    if (res instanceof List) {
                                        List<?> list = (List<?>) res;
                                        if (list.size() == 12) {
                                            result.blocks.clear();
                                            for (Object item : list) {
                                                if (item != null) {
                                                    result.blocks.add(String.valueOf(item));
                                                }
                                            }
                                            result.source = "host";
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "XChat host safety number fetch failed, using cache", t);
                    }
                }
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        cb.onResult(result);
                    }
                });
            }
        });
    }

    /** Persists verified status in host {@code dm_verified} and triggers VerifiedUsers sync. */
    static void setPeerVerified(final String peerUserId, final boolean verified,
                                final BoolCallback cb) {
        long peerUidNum = parseLongSafe(peerUserId);
        if (peerUidNum <= 0L) {
            notifyBool(cb, false, "invalid_peer_id");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(cb, false, "xchat_graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = findSingletonDeep(graph, "safetyNumberHandler");
                    if (handler == null) {
                        notifyBool(cb, false, "safety_handler_unavailable");
                        return;
                    }
                    Method setMethod = findSafetyVerifyMethod(handler);
                    if (setMethod == null) {
                        notifyBool(cb, false, "verify_method_unavailable");
                        return;
                    }
                    Object jhObj = constructSingleLongWrapper(
                            setMethod.getParameterTypes()[0], peerUidNum);
                    if (jhObj == null) {
                        notifyBool(cb, false, "user_id_wrap_failed");
                        return;
                    }
                    setMethod.setAccessible(true);
                    invokeSuspend(handler, setMethod,
                            new Object[]{jhObj, Boolean.valueOf(verified), null});
                    notifyBool(cb, true, verified ? "verified" : "unverified");
                } catch (Throwable t) {
                    Log.w(TAG, "XChat setPeerVerified failed", t);
                    notifyBool(cb, false, t.getMessage());
                }
            }
        });
    }

    /** Launches a 1:1 audio or video call via host {@code com.x.calling.navigator.b0.u(...)}. */
    static void startCall(final String conversationId, final String peerUserId,
                          final boolean audioOnly, final BoolCallback cb) {
        final java.util.concurrent.atomic.AtomicBoolean done =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        if (conversationId == null || conversationId.isEmpty()) {
            if (done.compareAndSet(false, true)) {
                notifyBool(cb, false, "invalid_conversation_id");
            }
            return;
        }
        final long activeUid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
        final String navClassName = getClassName("callingNavigator");
        if (navClassName == null || navClassName.isEmpty() || activeUid <= 0L) {
            if (done.compareAndSet(false, true)) {
                notifyBool(cb, false, "calling_navigator_unavailable");
            }
            return;
        }
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Object navigator = app.ra1nify.f4t.extension.twitter.stock.StockUserGraph
                            .resolveUserObjectByClass(activeUid, navClassName);
                    if (navigator == null) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "calling_navigator_unavailable");
                        }
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    if (convIdObj == null) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "conv_id_wrap_failed");
                        }
                        return;
                    }
                    Method target = null;
                    for (Method m : navigator.getClass().getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers())) continue;
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 4 && p[0].isInstance(convIdObj)
                                && List.class.isAssignableFrom(p[1])
                                && (p[2] == boolean.class || p[2] == Boolean.class)
                                && p[3].isInterface()) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "start_call_method_unavailable");
                        }
                        return;
                    }
                    List<Object> participants = new java.util.ArrayList<>();
                    long peerNum = parseLongSafe(peerUserId);
                    if (peerNum > 0L) {
                        Object jhPeer = wrapUserIdForGraph(navigator.getClass().getClassLoader(),
                                peerNum);
                        if (jhPeer != null) participants.add(jhPeer);
                    }
                    Class<?> fn1 = target.getParameterTypes()[3];
                    Object navCb = Proxy.newProxyInstance(
                            fn1.getClassLoader(), new Class<?>[]{fn1},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    if ("invoke".equals(method.getName())) {
                                        Object route = (args != null && args.length > 0)
                                                ? args[0] : null;
                                        if (route != null) {
                                            Log.i(TAG, "XChat startCall route=" + route);
                                            if (done.compareAndSet(false, true)) {
                                                notifyBool(cb, true, audioOnly ? "audio" : "video");
                                            }
                                        }
                                    }
                                    return null;
                                }
                            });
                    target.setAccessible(true);
                    target.invoke(navigator, convIdObj, participants,
                            Boolean.valueOf(audioOnly), navCb);
                    if (done.compareAndSet(false, true)) {
                        notifyBool(cb, true, audioOnly ? "audio" : "video");
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "XChat startCall failed", t);
                    if (done.compareAndSet(false, true)) {
                        notifyBool(cb, false, t.getMessage());
                    }
                }
            }
        });
    }

    /** Launches a group audio or video call via host {@code com.x.calling.navigator.b0.m(...)}. */
    static void startGroupCall(final String conversationId, final String groupTitle,
                               final boolean audioOnly, final BoolCallback cb) {
        final java.util.concurrent.atomic.AtomicBoolean done =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        if (conversationId == null || conversationId.isEmpty()) {
            if (done.compareAndSet(false, true)) {
                notifyBool(cb, false, "invalid_conversation_id");
            }
            return;
        }
        final long activeUid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
        final String navClassName = getClassName("callingNavigator");
        if (navClassName == null || navClassName.isEmpty() || activeUid <= 0L) {
            if (done.compareAndSet(false, true)) {
                notifyBool(cb, false, "calling_navigator_unavailable");
            }
            return;
        }
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Object navigator = app.ra1nify.f4t.extension.twitter.stock.StockUserGraph
                            .resolveUserObjectByClass(activeUid, navClassName);
                    if (navigator == null) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "calling_navigator_unavailable");
                        }
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    if (convIdObj == null) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "conv_id_wrap_failed");
                        }
                        return;
                    }
                    Method target = null;
                    for (Method m : navigator.getClass().getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers())) continue;
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 4 && p[0].isInstance(convIdObj)
                                && p[1] == String.class
                                && (p[2] == boolean.class || p[2] == Boolean.class)
                                && p[3].isInterface()) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "start_group_call_method_unavailable");
                        }
                        return;
                    }
                    Class<?> fn1 = target.getParameterTypes()[3];
                    Object navCb = Proxy.newProxyInstance(
                            fn1.getClassLoader(), new Class<?>[]{fn1},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    if ("invoke".equals(method.getName())) {
                                        Object route = (args != null && args.length > 0)
                                                ? args[0] : null;
                                        if (route != null) {
                                            Log.i(TAG, "XChat startGroupCall route=" + route);
                                            if (done.compareAndSet(false, true)) {
                                                notifyBool(cb, true, audioOnly ? "audio" : "video");
                                            }
                                        }
                                    }
                                    return null;
                                }
                            });
                    target.setAccessible(true);
                    target.invoke(navigator, convIdObj,
                            groupTitle != null ? groupTitle : "",
                            Boolean.valueOf(audioOnly), navCb);
                    if (done.compareAndSet(false, true)) {
                        notifyBool(cb, true, audioOnly ? "audio" : "video");
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "XChat startGroupCall failed", t);
                    if (done.compareAndSet(false, true)) {
                        notifyBool(cb, false, t.getMessage());
                    }
                }
            }
        });
    }

    /** Joins a call link via host {@code com.x.calling.navigator.b0.v(String, Function1)}. */
    static void joinCallLink(final String url, final BoolCallback cb) {
        final java.util.concurrent.atomic.AtomicBoolean done =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        if (url == null || url.trim().isEmpty()) {
            if (done.compareAndSet(false, true)) {
                notifyBool(cb, false, "invalid_call_link");
            }
            return;
        }
        final String trimmed = url.trim();
        final long activeUid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
        final String navClassName = getClassName("callingNavigator");
        if (navClassName == null || navClassName.isEmpty() || activeUid <= 0L) {
            if (done.compareAndSet(false, true)) {
                notifyBool(cb, false, "calling_navigator_unavailable");
            }
            return;
        }
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Object navigator = app.ra1nify.f4t.extension.twitter.stock.StockUserGraph
                            .resolveUserObjectByClass(activeUid, navClassName);
                    if (navigator == null) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "calling_navigator_unavailable");
                        }
                        return;
                    }
                    Method target = null;
                    for (Method m : navigator.getClass().getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers())) continue;
                        Class<?>[] p = m.getParameterTypes();
                        Class<?> ret = m.getReturnType();
                        if (p.length == 2 && p[0] == String.class && p[1].isInterface()
                                && (ret == boolean.class || ret == Boolean.class)) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "join_call_method_unavailable");
                        }
                        return;
                    }
                    Class<?> fn1 = target.getParameterTypes()[1];
                    Object navCb = Proxy.newProxyInstance(
                            fn1.getClassLoader(), new Class<?>[]{fn1},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    if ("invoke".equals(method.getName())) {
                                        Object route = (args != null && args.length > 0)
                                                ? args[0] : null;
                                        if (route != null) {
                                            Log.i(TAG, "XChat joinCallLink route=" + route);
                                            if (done.compareAndSet(false, true)) {
                                                notifyBool(cb, true, "joined");
                                            }
                                        }
                                    }
                                    return null;
                                }
                            });
                    target.setAccessible(true);
                    Object result = target.invoke(navigator, trimmed, navCb);
                    if (Boolean.TRUE.equals(result)) {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, true, "joined");
                        }
                    } else {
                        if (done.compareAndSet(false, true)) {
                            notifyBool(cb, false, "invalid_call_link");
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "XChat joinCallLink failed", t);
                    if (done.compareAndSet(false, true)) {
                        notifyBool(cb, false, t.getMessage());
                    }
                }
            }
        });
    }

    // ---- ObjectGraph & reflection helpers ----

    private static Object findSingletonDeep(Object root, String key) {
        Class<?> targetClass = loadClass(key);
        if (targetClass == null || root == null) return null;
        Object direct = getSingleton(root, key);
        if (direct != null) return direct;
        return searchGraphRecursive(root, targetClass, 0, new java.util.IdentityHashMap<Object, Boolean>());
    }

    private static Object searchGraphRecursive(Object node, Class<?> targetClass, int depth,
                                               java.util.IdentityHashMap<Object, Boolean> visited) {
        if (node == null || depth > 2 || visited.containsKey(node)) return null;
        visited.put(node, Boolean.TRUE);
        for (Field f : node.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object raw = f.get(node);
                if (raw == null) continue;
                if (targetClass.isInstance(raw)) return raw;
                Object unwrapped = unwrapLazyOrMetro(raw);
                if (targetClass.isInstance(unwrapped)) return unwrapped;
                Object next = unwrapped != null ? unwrapped : raw;
                String name = next.getClass().getName();
                if (name.startsWith("com.x.dms.di.") || name.startsWith("com.x.dm.di.")) {
                    Object found = searchGraphRecursive(next, targetClass, depth + 1, visited);
                    if (found != null) return found;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Object unwrapLazyOrMetro(Object holder) {
        if (holder == null) return null;
        Object lazy = unwrapLazy(holder);
        if (lazy != null) return lazy;
        String name = holder.getClass().getName();
        if (!name.startsWith("dev.zacsweers.metro.")) return null;
        for (Field f : holder.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object val = f.get(holder);
                if (val == null) continue;
                String vn = val.getClass().getName();
                if (vn.startsWith("com.x.dms.") || vn.startsWith("com.x.dm.")
                        || vn.startsWith("com.x.calling.")) {
                    return val;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Method findSuspendNoArgMethod(Object target, String preferredName) {
        Method fallback = null;
        for (Method m : target.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 1 && isContinuationParam(p[0])) {
                if (preferredName.equals(m.getName())) return m;
                if (fallback == null && m.getReturnType() == Object.class) fallback = m;
            }
        }
        return fallback;
    }

    private static Method findRecoverPinMethod(Object keypairMgr) {
        Method fallback = null;
        for (Method m : keypairMgr.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == String.class && isContinuationParam(p[1])) {
                if ("v".equals(m.getName())) return m;
                if (fallback == null && m.getReturnType() == Object.class) fallback = m;
            }
        }
        return fallback;
    }

    private static Method findSafetyComputeMethod(Object handler) {
        for (Method m : handler.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && isContinuationParam(p[1])
                    && p[0].getName().startsWith("com.x.models.")) {
                if ("a".equals(m.getName())) return m;
            }
        }
        for (Method m : handler.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && isContinuationParam(p[1])
                    && p[0].getName().startsWith("com.x.models.")) {
                return m;
            }
        }
        return null;
    }

    private static Method findSafetyVerifyMethod(Object handler) {
        for (Method m : handler.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 3 && isContinuationParam(p[2])
                    && (p[1] == boolean.class || p[1] == Boolean.class)
                    && p[0].getName().startsWith("com.x.models.")) {
                return m;
            }
        }
        return null;
    }

    private static boolean isCoroutineContextType(Class<?> cls) {
        if (cls == null) return false;
        if ("kotlin.coroutines.CoroutineContext".equals(cls.getName())) return true;
        for (Class<?> iface : cls.getInterfaces()) {
            if (isCoroutineContextType(iface)) return true;
        }
        return isCoroutineContextType(cls.getSuperclass());
    }

    private static Method findPinConvDbMethod(Object dbObj, Object convIdObj, Class<?> seqCls) {
        Method fallback = null;
        for (Method m : dbObj.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) || m.isSynthetic()) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 4 && p[0].isInstance(convIdObj)
                    && p[1] == boolean.class && isContinuationParam(p[3])) {
                if (seqCls != null && p[2].isAssignableFrom(seqCls)) return m;
                if (fallback == null) fallback = m;
            }
        }
        return fallback;
    }

    private static Method findMetadataSyncMethod(Object syncJobObj, Object syncTypeEnum) {
        Method fallback = null;
        for (Method m : syncJobObj.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) || m.isSynthetic()) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 1 && m.getReturnType() == void.class
                    && p[0].isInstance(syncTypeEnum)) {
                if ("a".equals(m.getName())) return m;
                if (fallback == null) fallback = m;
            }
        }
        return fallback;
    }

    private static Method findUserIdSuspendMethod(Object target, Object userIdObj) {
        Method fallback = null;
        for (Method m : target.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) || m.isSynthetic()) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && m.getReturnType() == Object.class
                    && p[0].isInstance(userIdObj) && isContinuationParam(p[1])) {
                if ("d".equals(m.getName())) return m;
                if (fallback == null) fallback = m;
            }
        }
        return fallback;
    }

    private static Object wrapUserIdForGraph(ClassLoader cl, long userId) {
        try {
            Object graph = resolveActiveGraph();
            if (graph != null) {
                Object handler = findSingletonDeep(graph, "safetyNumberHandler");
                if (handler != null) {
                    Method m = findSafetyComputeMethod(handler);
                    if (m != null) {
                        return constructSingleLongWrapper(m.getParameterTypes()[0], userId);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void parseJuiceboxRecoveryResult(Object res,
                                                    MessagesModel.KeyRecoveryResult out) {
        if (res == null) {
            out.success = false;
            out.reason = MessagesModel.KeyRecoveryResult.TRANSIENT;
            return;
        }
        // Success result wraps recovered key bytes.
        for (Field f : res.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType() == byte[].class) {
                out.success = true;
                out.reason = MessagesModel.KeyRecoveryResult.OK;
                return;
            }
        }
        String text = String.valueOf(res);
        if (text.startsWith("JuiceboxFailure(")) {
            out.success = false;
            out.reason = extractBetween(text, "reason=", ",");
            if (out.reason.isEmpty()) out.reason = extractBetween(text, "reason=", ")");
            String guesses = extractBetween(text, "guessesRemaining=", ")");
            if (!guesses.isEmpty() && !"null".equalsIgnoreCase(guesses)) {
                try {
                    out.guessesRemaining = Integer.parseInt(guesses.trim());
                } catch (Throwable ignored) {
                }
            }
            return;
        }
        for (Field f : res.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object v = f.get(res);
                if (v instanceof Enum<?>) {
                    out.success = false;
                    out.reason = ((Enum<?>) v).name();
                } else if (v instanceof Short) {
                    out.guessesRemaining = ((Short) v).intValue();
                } else if (v instanceof Integer) {
                    out.guessesRemaining = (Integer) v;
                }
            } catch (Throwable ignored) {
            }
        }
        if (!out.reason.isEmpty()) {
            out.success = false;
            return;
        }
        if (text.contains("NoJuiceboxTokens")) {
            out.reason = MessagesModel.KeyRecoveryResult.NO_JUICEBOX_TOKENS;
        } else if (text.contains("KeyReconstructionFailure")) {
            out.reason = MessagesModel.KeyRecoveryResult.KEY_RECONSTRUCTION_FAILURE;
        } else {
            out.reason = MessagesModel.KeyRecoveryResult.TRANSIENT;
            out.message = res.getClass().getSimpleName();
        }
        out.success = false;
    }

    private static String formatBackupState(Object state) {
        if (state == null) return "";
        String s = String.valueOf(state);
        if (s.contains("NOT_REGISTERED")) return "NOT_REGISTERED";
        if (s.contains("REGISTERED")) return "REGISTERED";
        if (s.contains("BackendUnavailable") || s.contains("Unavailable")) return "UNAVAILABLE";
        if (s.contains("PermanentlySuspended")) return "SUSPENDED";
        return state.getClass().getSimpleName();
    }

    private static String extractBetween(String src, String start, String end) {
        int i = src.indexOf(start);
        if (i < 0) return "";
        int from = i + start.length();
        int j = src.indexOf(end, from);
        if (j < 0) return "";
        return src.substring(from, j).trim();
    }

    private static long parseLongSafe(String raw) {
        if (raw == null || raw.isEmpty()) return 0L;
        try {
            return Long.parseLong(raw.trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static void notifyRecovery(final KeyRecoveryCallback cb,
                                       final MessagesModel.KeyRecoveryResult result) {
        if (cb == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                cb.onResult(result);
            }
        });
    }

    // ---- ObjectGraph & reflection helpers (existing) ----

    private static Object getSingleton(Object graph, String key) {
        Class<?> targetClass = loadClass(key);
        if (targetClass == null || graph == null) return null;
        // 1. Try public/declared zero-arg getters returning targetClass.
        for (Method m : graph.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            if (m.getParameterTypes().length != 0) continue;
            if (targetClass.isAssignableFrom(m.getReturnType())) {
                try {
                    m.setAccessible(true);
                    Object v = m.invoke(graph);
                    if (targetClass.isInstance(v)) return v;
                } catch (Throwable ignored) {
                }
            }
        }
        // 2. Scan fields directly and unwrap kotlin.Lazy / kotlin.d holders.
        for (Field f : graph.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object raw = f.get(graph);
                if (raw == null) continue;
                if (targetClass.isInstance(raw)) return raw;
                Object unwrapped = unwrapLazy(raw);
                if (targetClass.isInstance(unwrapped)) return unwrapped;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Object unwrapLazy(Object holder) {
        if (holder == null) return null;
        String name = holder.getClass().getName();
        if (!name.startsWith("kotlin.")) return null;
        for (Method m : holder.getClass().getMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            if (m.getParameterTypes().length != 0) continue;
            String mn = m.getName();
            if ("getValue".equals(mn) || "getA".equals(mn)) {
                try {
                    return m.invoke(holder);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static Object parseConversationId(String convId) {
        Class<?> compClass = loadClass("convIdCompanion");
        if (compClass == null) return null;
        try {
            for (Method m : compClass.getDeclaredMethods()) {
                if (!Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == String.class
                        && m.getReturnType() != void.class
                        && m.getReturnType() != String.class) {
                    m.setAccessible(true);
                    try {
                        Object parsed = m.invoke(null, convId);
                        if (parsed != null) return parsed;
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "parseConversationId failed for " + convId, t);
        }
        return null;
    }

    private static Object buildSendTextParams(Object convIdObj, Object sentFrom,
                                              String text, List<Object> attachments,
                                              Object replyItem) {
        Class<?> cls = loadClass("sendTextParams");
        if (cls == null) return null;
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 9 && p[0].isInstance(convIdObj) && p[2] == String.class
                    && p[3] == List.class && p[6] == boolean.class && p[8] == int.class) {
                try {
                    c.setAccessible(true);
                    int mask = (replyItem == null ? 16 : 0) | 32 | 128 | 256;
                    return c.newInstance(convIdObj, sentFrom, text, attachments,
                            replyItem, null, Boolean.TRUE, null, Integer.valueOf(mask));
                } catch (Throwable t) {
                    Log.w(TAG, "buildSendTextParams ctor failed", t);
                }
            }
        }
        return null;
    }

    private static Object buildSendAttachmentParams(Object convIdObj, Object sentFrom,
                                                    List<Object> attachments) {
        Class<?> cls = loadClass("sendAttachmentParams");
        if (cls == null) return null;
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 6 && p[0].isInstance(convIdObj)
                    && p[2] == List.class && p[5] == boolean.class) {
                try {
                    c.setAccessible(true);
                    return c.newInstance(convIdObj, sentFrom, attachments,
                            null, null, Boolean.TRUE);
                } catch (Throwable t) {
                    Log.w(TAG, "buildSendAttachmentParams ctor failed", t);
                }
            }
        }
        return null;
    }

    private static Object invokeSendHandler(Object handler, Object params) throws Exception {
        for (Method m : handler.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0].isAssignableFrom(params.getClass())
                    && isContinuationParam(p[1])) {
                m.setAccessible(true);
                return invokeSuspend(handler, m, new Object[]{params, null});
            }
        }
        throw new IllegalStateException("SendHandler suspend method not found");
    }

    private static void cleanupOldStagedMedia(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - 10L * 60L * 1000L;
        for (File f : files) {
            try {
                if (f != null && f.isFile() && f.lastModified() < cutoff) {
                    f.delete();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /** Wraps a result as NeedsProcessing for host cast compatibility. */
    private static Object buildPendingMediaAttachment(File file, String mimeType) {
        Class<?> needsProcCls = loadClass("needsProcessingAttachment");
        Class<?> unprocessedCls = loadClass("unprocessedMedia");
        Class<?> attIdCls = loadClass("attachmentId");
        Class<?> dimCls = loadClass("mediaDimension");
        Class<?> fileSizeCls = loadClass("mediaFileSize");
        Class<?> sourceEnumCls = loadClass("mediaSourceEnum");
        if (needsProcCls == null || unprocessedCls == null || attIdCls == null
                || dimCls == null || fileSizeCls == null || sourceEnumCls == null) {
            Log.w(TAG, "buildPendingMediaAttachment missing registered wrapper classes");
            return null;
        }
        String mime = mimeType != null ? mimeType.toLowerCase(java.util.Locale.ROOT) : "";
        boolean isGif = mime.contains("gif");
        boolean isVideo = !isGif && mime.startsWith("video/");

        int width = 0;
        int height = 0;
        long durationMs = 0L;
        if (!isVideo) {
            try {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
                width = Math.max(0, opts.outWidth);
                height = Math.max(0, opts.outHeight);
            } catch (Throwable ignored) {
            }
        } else {
            android.media.MediaMetadataRetriever mmr = null;
            try {
                mmr = new android.media.MediaMetadataRetriever();
                mmr.setDataSource(file.getAbsolutePath());
                String wStr = mmr.extractMetadata(
                        android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                String hStr = mmr.extractMetadata(
                        android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                String dStr = mmr.extractMetadata(
                        android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
                if (wStr != null) width = Math.max(0, Integer.parseInt(wStr));
                if (hStr != null) height = Math.max(0, Integer.parseInt(hStr));
                if (dStr != null) durationMs = Math.max(0L, Long.parseLong(dStr));
            } catch (Throwable ignored) {
            } finally {
                if (mmr != null) {
                    try {
                        mmr.release();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        try {
            Object dims = constructDimensions(dimCls, width, height);
            Object fileSize = constructSingleLongWrapper(fileSizeCls, file.length());
            Object sourceUnknown = resolveEnum("mediaSourceEnum", "UNKNOWN");
            if (dims == null || fileSize == null || sourceUnknown == null) {
                Log.w(TAG, "buildPendingMediaAttachment failed to construct media value objects");
                return null;
            }
            String uriStr = Uri.fromFile(file).toString();
            String fileName = file.getName() != null ? file.getName() : "";
            Object mediaObj = null;

            if (isGif) {
                Class<?> gifCls = loadClass("mediaGif");
                if (gifCls != null) {
                    for (Constructor<?> c : gifCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 9 && p[1] == String.class && p[2] == dimCls
                                && p[6] == fileSizeCls && p[7] == List.class
                                && p[8] == sourceEnumCls) {
                            c.setAccessible(true);
                            mediaObj = c.newInstance(null, uriStr, dims, uriStr, null,
                                    fileName, fileSize, Collections.emptyList(), sourceUnknown);
                            break;
                        }
                    }
                }
            } else if (isVideo) {
                Class<?> videoCls = loadClass("mediaVideo");
                Class<?> trimCls = loadClass("videoTrimSpec");
                Object trimSpec = trimCls != null ? constructNoArg(trimCls) : null;
                if (videoCls != null && trimSpec != null) {
                    for (Constructor<?> c : videoCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 29 && p[1] == String.class && p[2] == dimCls
                                && p[5] == long.class && p[7] == fileSizeCls
                                && p[9] == sourceEnumCls && p[19] == trimCls) {
                            c.setAccessible(true);
                            mediaObj = c.newInstance(
                                    null, uriStr, dims, uriStr, Collections.emptySet(),
                                    durationMs, fileName, fileSize, Collections.emptyList(),
                                    sourceUnknown, null, null, null,
                                    Boolean.FALSE, Boolean.TRUE, Boolean.TRUE, Boolean.FALSE,
                                    Collections.emptyList(), null, trimSpec, null, null,
                                    Collections.emptyList(), null, Boolean.FALSE,
                                    null, null, null, null);
                            break;
                        }
                    }
                }
            } else {
                Class<?> imgCls = loadClass("mediaImage");
                if (imgCls != null) {
                    for (Constructor<?> c : imgCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 13 && p[1] == String.class && p[2] == dimCls
                                && p[6] == fileSizeCls && p[7] == List.class
                                && p[8] == sourceEnumCls && p[11] == boolean.class
                                && p[12] == boolean.class) {
                            c.setAccessible(true);
                            mediaObj = c.newInstance(null, uriStr, dims, null,
                                    Collections.emptySet(), fileName, fileSize,
                                    Collections.emptyList(), sourceUnknown, null, null,
                                    Boolean.FALSE, Boolean.TRUE);
                            break;
                        }
                    }
                }
            }

            if (mediaObj == null) {
                Log.w(TAG, "buildPendingMediaAttachment failed to construct k1 for mime=" + mime);
                return null;
            }
            Constructor<?> idCtor = attIdCls.getDeclaredConstructor(String.class);
            idCtor.setAccessible(true);
            Object attId = idCtor.newInstance(java.util.UUID.randomUUID().toString());

            Object unprocessed = null;
            for (Constructor<?> c : unprocessedCls.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 2 && p[0].isInstance(mediaObj) && p[1] == attIdCls) {
                    c.setAccessible(true);
                    unprocessed = c.newInstance(mediaObj, attId);
                    break;
                }
            }
            if (unprocessed == null) return null;

            Constructor<?> wrapCtor = needsProcCls.getDeclaredConstructor(unprocessedCls);
            wrapCtor.setAccessible(true);
            return wrapCtor.newInstance(unprocessed);
        } catch (Throwable t) {
            Log.w(TAG, "buildPendingMediaAttachment failed", t);
            return null;
        }
    }

    private static Object constructNoArg(Class<?> cls) {
        if (cls == null) return null;
        try {
            Constructor<?> c = cls.getDeclaredConstructor();
            c.setAccessible(true);
            return c.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object buildNeedsResolving(MessagesModel.Message msg,
                                              MessagesModel.Attachment att) {
        Class<?> needsCls = loadClass("needsResolving");
        Class<?> specCls = loadClass("decryptSpec");
        if (needsCls == null || specCls == null) return null;

        Object trustState = resolveEnum("trustStateEnum", "Trusted");
        for (Constructor<?> nc : needsCls.getDeclaredConstructors()) {
            Class<?>[] np = nc.getParameterTypes();
            if (np.length != 6 || np[0] != String.class || !specCls.isAssignableFrom(np[1])
                    || np[2] != String.class) {
                continue;
            }
            try {
                Object decryptSpec = buildDecryptSpec(specCls, msg, att);
                if (decryptSpec == null) return null;
                Object sizeObj = constructSingleLongWrapper(np[3], Math.max(1L, att.fileSize));
                if (sizeObj == null) return null;
                Long cKeyVer = msg.conversationKeyVersion > 0L
                        ? Long.valueOf(msg.conversationKeyVersion) : null;
                String filename = (att.filename != null && !att.filename.isEmpty())
                        ? att.filename : "media.bin";
                nc.setAccessible(true);
                return nc.newInstance(att.mediaHashKey, decryptSpec, filename,
                        sizeObj, cKeyVer, trustState);
            } catch (Throwable t) {
                Log.w(TAG, "buildNeedsResolving failed", t);
            }
        }
        return null;
    }

    private static Object buildDecryptSpec(Class<?> specCls, MessagesModel.Message msg,
                                           MessagesModel.Attachment att) {
        for (Constructor<?> c : specCls.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 4 && p[1] == String.class) {
                try {
                    Object senderObj = constructSingleLongWrapper(p[0], msg.senderId);
                    if (senderObj == null) continue;
                    Object attIdObj = (att.attachmentId != null && !att.attachmentId.isEmpty())
                            ? constructSingleStringWrapper(p[2], att.attachmentId) : null;
                    Short encVer = msg.contentsEncryptionVersion > 0
                            ? Short.valueOf((short) msg.contentsEncryptionVersion) : null;
                    c.setAccessible(true);
                    return c.newInstance(senderObj, msg.id, attIdObj, encVer);
                } catch (Throwable t) {
                    Log.w(TAG, "buildDecryptSpec failed", t);
                }
            }
        }
        return null;
    }

    private static Object constructDimensions(Class<?> cls, int width, int height) {
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 2 && p[0] == int.class && p[1] == int.class) {
                try {
                    c.setAccessible(true);
                    return c.newInstance(Integer.valueOf(width), Integer.valueOf(height));
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static Object constructSingleLongWrapper(Class<?> cls, long value) {
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 1 && p[0] == long.class) {
                try {
                    c.setAccessible(true);
                    return c.newInstance(Long.valueOf(value));
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static Object constructSingleStringWrapper(Class<?> cls, String value) {
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 1 && p[0] == String.class) {
                try {
                    c.setAccessible(true);
                    return c.newInstance(value);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static File stageLocalMediaFile(Context context, Uri uri, String mimeType) {
        InputStream in = null;
        FileOutputStream out = null;
        File dest = null;
        try {
            String displayName = queryDisplayName(context, uri);
            if (displayName == null || displayName.trim().isEmpty()) {
                String ext = ".jpg";
                if (mimeType != null) {
                    String m = mimeType.toLowerCase(java.util.Locale.ROOT);
                    if (m.contains("png")) ext = ".png";
                    else if (m.contains("gif")) ext = ".gif";
                    else if (m.contains("webp")) ext = ".webp";
                    else if (m.contains("mp4") || m.startsWith("video/")) ext = ".mp4";
                }
                displayName = "harpy_dm_" + System.currentTimeMillis() + ext;
            }
            File dir = new File(context.getCacheDir(), "harpy_dm_upload");
            if (!dir.exists()) dir.mkdirs();
            dest = new File(dir, System.currentTimeMillis() + "_"
                    + displayName.replaceAll("[^A-Za-z0-9._-]", "_"));
            in = context.getContentResolver().openInputStream(uri);
            if (in == null) return null;
            out = new FileOutputStream(dest);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
            return dest;
        } catch (Throwable t) {
            Log.w(TAG, "stageLocalMediaFile failed", t);
            if (dest != null) {
                try {
                    dest.delete();
                } catch (Throwable ignored) {
                }
            }
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
            try {
                if (out != null) out.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String queryDisplayName(Context context, Uri uri) {
        Cursor c = null;
        try {
            c = context.getContentResolver().query(uri,
                    new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null);
            if (c != null && c.moveToFirst() && !c.isNull(0)) {
                return c.getString(0);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    // ---- Coroutine ContinuationImpl bridge ----

    private static boolean isContinuationParam(Class<?> cls) {
        String name = cls.getName();
        return "kotlin.coroutines.Continuation".equals(name)
                || "kotlin.coroutines.jvm.internal.ContinuationImpl".equals(name);
    }

    private static Object invokeSuspend(final Object target, final Method method,
                                        final Object[] args)
            throws Exception {
        ClassLoader cl = target.getClass().getClassLoader();
        Class<?>[] pTypes = method.getParameterTypes();
        int contIdx = pTypes.length - 1;
        final CountDownLatch latch = new CountDownLatch(1);
        final Object[] box = new Object[1];

        Object proxyCont = newProxyContinuation(cl, latch, box);
        Object contArg = "kotlin.coroutines.jvm.internal.ContinuationImpl"
                .equals(pTypes[contIdx].getName())
                ? wrapAsContinuationImpl(cl, proxyCont)
                : proxyCont;
        args[contIdx] = contArg;

        // Run invoke+await on a dedicated pool.
        Future<Object> future = SUSPEND_POOL.submit(new Callable<Object>() {
            @Override
            public Object call() throws Exception {
                Object ret = method.invoke(target, args);
                if (isSuspended(ret)) {
                    if (!latch.await(TIMEOUT_SEC, TimeUnit.SECONDS)) {
                        throw new TimeoutException("XChat suspend call timed out");
                    }
                    ret = box[0];
                }
                if (ret != null && "kotlin.Result$Failure".equals(ret.getClass().getName())) {
                    Field excField = ret.getClass().getDeclaredField("exception");
                    excField.setAccessible(true);
                    Object exc = excField.get(ret);
                    if (exc instanceof Exception) throw (Exception) exc;
                    if (exc instanceof Throwable) throw new RuntimeException((Throwable) exc);
                    throw new RuntimeException("XChat suspend call failed");
                }
                return ret;
            }
        });
        try {
            return future.get(TIMEOUT_SEC + 5L, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw e;
        } catch (TimeoutException e) {
            future.cancel(true);
            throw e;
        }
    }

    private static Object newProxyContinuation(ClassLoader cl,
                                               final CountDownLatch latch,
                                               final Object[] box) throws Exception {
        Class<?> contClass = Class.forName("kotlin.coroutines.Continuation", true, cl);
        final Object emptyContext = resolveEmptyCoroutineContext(cl);
        return Proxy.newProxyInstance(cl, new Class<?>[]{contClass},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("getContext".equals(name)) return emptyContext;
                        if ("resumeWith".equals(name)) {
                            box[0] = (args != null && args.length > 0) ? args[0] : null;
                            latch.countDown();
                            return null;
                        }
                        if ("toString".equals(name)) return "HarpyXChatContinuation";
                        if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                        if ("equals".equals(name)) return args != null && args.length == 1
                                && args[0] == proxy;
                        return null;
                    }
                });
    }

    /** Wraps a proxy continuation in a ContinuationImpl subclass. */
    private static Object wrapAsContinuationImpl(ClassLoader cl, Object completionProxy)
            throws Exception {
        Class<?> implClass = Class.forName(
                "kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsJvmKt$createCoroutineFromSuspendFunction$2",
                true, cl);
        Object emptyCtx = resolveEmptyCoroutineContext(cl);
        Object instance = null;
        for (Constructor<?> c : implClass.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 2 && p[0].getName().equals("kotlin.coroutines.Continuation")) {
                c.setAccessible(true);
                instance = c.newInstance(completionProxy, emptyCtx);
                break;
            }
            if (p.length == 1 && p[0].getName().equals("kotlin.coroutines.Continuation")) {
                c.setAccessible(true);
                instance = c.newInstance(completionProxy);
                break;
            }
        }
        if (instance == null) {
            // Allocate ContinuationImpl via Unsafe and populate completion/context.
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method alloc = unsafeClass.getMethod("allocateInstance", Class.class);
            instance = alloc.invoke(unsafe, implClass);
            for (Class<?> sc = implClass.getSuperclass(); sc != null && sc != Object.class;
                 sc = sc.getSuperclass()) {
                for (Field f : sc.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    String fn = f.getName();
                    String ft = f.getType().getName();
                    if ("completion".equals(fn)
                            || ("kotlin.coroutines.Continuation".equals(ft)
                            && !"intercepted".equals(fn))) {
                        f.setAccessible(true);
                        f.set(instance, completionProxy);
                    } else if ("_context".equals(fn)
                            || "kotlin.coroutines.CoroutineContext".equals(ft)) {
                        f.setAccessible(true);
                        f.set(instance, emptyCtx);
                    }
                }
            }
        }
        // Set state=1 for completion forwarding.
        for (Field f : implClass.getDeclaredFields()) {
            if (f.getType() == byte.class) {
                f.setAccessible(true);
                f.setByte(instance, (byte) 1);
                break;
            }
            if (f.getType() == int.class) {
                f.setAccessible(true);
                f.setInt(instance, 1);
                break;
            }
        }
        return instance;
    }

    private static Object resolveEmptyCoroutineContext(ClassLoader cl) throws Exception {
        Class<?> emptyCtxClass = Class.forName("kotlin.coroutines.EmptyCoroutineContext", true, cl);
        for (Field field : emptyCtxClass.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) continue;
            if (!emptyCtxClass.isAssignableFrom(field.getType())) continue;
            field.setAccessible(true);
            Object v = field.get(null);
            if (v != null) return v;
        }
        throw new IllegalStateException("EmptyCoroutineContext singleton unavailable");
    }

    private static boolean isSuspended(Object ret) {
        return ret != null && ret.getClass().getName().endsWith("CoroutineSingletons")
                && "COROUTINE_SUSPENDED".equals(String.valueOf(ret));
    }

    private static boolean isFailureResult(Object res) {
        if (res == null) return true;
        String name = res.getClass().getName();
        if (name.endsWith("Result$Failure")) return true;
        String s = String.valueOf(res);
        if ("Sent".equals(s)) return false;
        return "Generic".equals(s)
                || s.startsWith("RateLimitUpsell")
                || s.startsWith("RecipientHasNoPublicKey")
                || s.startsWith("Failure(")
                || s.contains("Error(");
    }

    private static Object resolveEnum(String key, String enumName) {
        Class<?> cls = loadClass(key);
        if (cls == null) return null;
        Object[] constants = cls.getEnumConstants();
        if (constants != null) {
            for (Object c : constants) {
                if (enumName.equals(String.valueOf(c))) return c;
            }
        }
        return null;
    }

    private static String getClassName(String key) {
        synchronized (CLASS_NAMES) {
            return CLASS_NAMES.get(key);
        }
    }

    private static Class<?> loadClass(String key) {
        String name = getClassName(key);
        if (name == null || name.isEmpty()) return null;
        try {
            Object graph = resolveActiveGraph();
            ClassLoader cl = graph != null
                    ? graph.getClass().getClassLoader() : XChatBridge.class.getClassLoader();
            return Class.forName(name, false, cl);
        } catch (Throwable t) {
            Log.w(TAG, "XChat loadClass failed: " + key + "=" + name, t);
            return null;
        }
    }

    private static void notifyBool(final BoolCallback cb, final boolean ok, final String detail) {
        if (cb == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                cb.onResult(ok, detail != null ? detail : "");
            }
        });
    }

    private static void notifyMedia(final MediaCallback cb, final String path) {
        if (cb == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                cb.onResolved(path);
            }
        });
    }

    private static void notifyString(final StringCallback cb, final String value) {
        if (cb == null) return;
        final String safe = value != null ? value : "";
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                cb.onResult(safe);
            }
        });
    }

    private static void notifyCreateGroup(final CreateGroupCallback cb, final boolean ok,
                                          final String value) {
        if (cb == null) return;
        final String safe = value != null ? value : "";
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                cb.onResult(ok, safe);
            }
        });
    }

    /** Edits a previously sent E2EE message via host XChat handler.q0 SuspendLambda. */
    static void editMessage(final String conversationId, final long sequenceNumber,
                            final String newText, final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty() || sequenceNumber <= 0L
                || newText == null || newText.trim().isEmpty()) {
            notifyBool(callback, false, "invalid_edit_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        final String trimmed = newText.trim();
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object handler = findSingletonDeep(graph, "messageEditHandler");
                    Class<?> lambdaCls = loadClass("editMessageLambda");
                    if (handler == null || lambdaCls == null) {
                        notifyBool(callback, false, "edit_unavailable");
                        return;
                    }
                    Object convIdObj = parseConversationId(conversationId);
                    Object seqObj = constructSingleLongWrapper(
                            loadClass("seqIdClass"), sequenceNumber);
                    if (convIdObj == null || seqObj == null) {
                        notifyBool(callback, false, "invalid_edit_params");
                        return;
                    }
                    Constructor<?> ctor = null;
                    for (Constructor<?> c : lambdaCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 5 && p[0] == String.class && p[1].isInstance(handler)
                                && p[2].isInstance(seqObj) && p[3].isInstance(convIdObj)
                                && isContinuationParam(p[4])) {
                            ctor = c;
                            break;
                        }
                    }
                    if (ctor == null) {
                        notifyBool(callback, false, "edit_ctor_missing");
                        return;
                    }
                    ClassLoader cl = graph.getClass().getClassLoader();
                    Object res = runSuspendLambda(cl, lambdaCls, ctor, new Object[]{
                            trimmed, handler, seqObj, convIdObj, null}, 4, "editMessage");
                    boolean ok = (res instanceof Boolean)
                            ? ((Boolean) res).booleanValue()
                            : !isFailureResult(res);
                    Log.i(TAG, "XChat editMessage conv=" + conversationId + " seq=" + sequenceNumber
                            + " ok=" + ok + " res=" + res);
                    if (ok) onDmEntryWritten();
                    notifyBool(callback, ok, ok ? "" : String.valueOf(res));
                } catch (Throwable t) {
                    Log.w(TAG, "XChat editMessage failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Creates an E2EE group conversation via host XChat j7 SuspendLambda. */
    static void createGroup(final String name, final List<String> memberUserIds,
                            final CreateGroupCallback callback) {
        if (memberUserIds == null || memberUserIds.isEmpty()) {
            notifyCreateGroup(callback, false, "no_members");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyCreateGroup(callback, false, "graph_unavailable");
            return;
        }
        final String cleanName = (name != null && !name.trim().isEmpty()) ? name.trim() : null;
        final List<String> copyIds = new java.util.ArrayList<String>(memberUserIds);
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    ClassLoader cl = graph.getClass().getClassLoader();
                    Object manager = findSingletonDeep(graph, "groupManager");
                    Class<?> lambdaCls = loadClass("createGroupLambda");
                    Object normalType = resolveEnum("groupTypeEnum", "Normal");
                    if (manager == null || lambdaCls == null || normalType == null) {
                        notifyCreateGroup(callback, false, "create_group_unavailable");
                        return;
                    }
                    long selfUid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                    Object selfJh = resolveSelfUserId(manager, cl, selfUid);
                    Set<Object> members = wrapUserIdSet(cl, copyIds, selfUid);
                    if (members.isEmpty() || selfJh == null) {
                        notifyCreateGroup(callback, false, "invalid_group_members");
                        return;
                    }
                    // Include creator in group admins.
                    Set<Object> allMembers = new LinkedHashSet<Object>(members);
                    allMembers.add(selfJh);
                    Set<Object> admins = Collections.singleton(selfJh);
                    Constructor<?> ctor = null;
                    for (Constructor<?> c : lambdaCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 11 && p[0] == boolean.class && p[1] == boolean.class
                                && p[2] == String.class && p[3].isInstance(normalType)
                                && p[4].isInstance(manager) && p[5] == Set.class
                                && p[9] == Set.class && isContinuationParam(p[10])) {
                            ctor = c;
                            break;
                        }
                    }
                    if (ctor == null) {
                        notifyCreateGroup(callback, false, "create_group_ctor_missing");
                        return;
                    }
                    Class<?> fn1Cls = ctor.getParameterTypes()[6];
                    Object noOpFn1 = newNoOpFunction1(cl, fn1Cls);
                    Object res = runSuspendLambda(cl, lambdaCls, ctor, new Object[]{
                            Boolean.FALSE, Boolean.FALSE, cleanName, normalType, manager,
                            allMembers, noOpFn1, null, null, admins, null}, 10, "createGroup");
                    String err = extractXResultError(res);
                    if (err != null) {
                        Log.w(TAG, "XChat createGroup failed: " + err);
                        notifyCreateGroup(callback, false, err);
                        return;
                    }
                    String convId = extractConversationIdFromResult(res);
                    Log.i(TAG, "XChat createGroup ok conv=" + convId);
                    onDmEntryWritten();
                    notifyCreateGroup(callback, true, convId);
                } catch (Throwable t) {
                    Log.w(TAG, "XChat createGroup failed", t);
                    notifyCreateGroup(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Adds members to an E2EE group conversation via host XChat r6 SuspendLambda. */
    static void addGroupMembers(final String conversationId, final List<String> memberUserIds,
                                final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()
                || memberUserIds == null || memberUserIds.isEmpty()) {
            notifyBool(callback, false, "invalid_add_members_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        final List<String> copyIds = new java.util.ArrayList<String>(memberUserIds);
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    ClassLoader cl = graph.getClass().getClassLoader();
                    Object manager = findSingletonDeep(graph, "groupManager");
                    Class<?> lambdaCls = loadClass("addMembersLambda");
                    Object reason = resolveEnum("addMembersReasonEnum", "AddMemberScreen");
                    Object convIdObj = parseConversationId(conversationId);
                    if (manager == null || lambdaCls == null || reason == null || convIdObj == null) {
                        notifyBool(callback, false, "add_members_unavailable");
                        return;
                    }
                    long selfUid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                    Set<Object> members = wrapUserIdSet(cl, copyIds, selfUid);
                    if (members.isEmpty()) {
                        notifyBool(callback, false, "invalid_group_members");
                        return;
                    }
                    Constructor<?> ctor = null;
                    for (Constructor<?> c : lambdaCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 5 && p[0].isInstance(manager) && p[1].isInstance(reason)
                                && p[2].isInstance(convIdObj) && p[3] == Set.class
                                && isContinuationParam(p[4])) {
                            ctor = c;
                            break;
                        }
                    }
                    if (ctor == null) {
                        notifyBool(callback, false, "add_members_ctor_missing");
                        return;
                    }
                    Object res = runSuspendLambda(cl, lambdaCls, ctor, new Object[]{
                            manager, reason, convIdObj, members, null}, 4, "addGroupMembers");
                    String err = extractXResultError(res);
                    boolean ok = (err == null);
                    Log.i(TAG, "XChat addGroupMembers conv=" + conversationId
                            + " count=" + members.size() + " ok=" + ok);
                    if (ok) onDmEntryWritten();
                    notifyBool(callback, ok, ok ? "" : err);
                } catch (Throwable t) {
                    Log.w(TAG, "XChat addGroupMembers failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Removes members from (or leaves) an E2EE group via host XChat x7 SuspendLambda. */
    static void removeGroupMembers(final String conversationId, final List<String> memberUserIds,
                                   final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()
                || memberUserIds == null || memberUserIds.isEmpty()) {
            notifyBool(callback, false, "invalid_remove_members_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        final List<String> copyIds = new java.util.ArrayList<String>(memberUserIds);
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    ClassLoader cl = graph.getClass().getClassLoader();
                    Object manager = findSingletonDeep(graph, "groupManager");
                    Class<?> lambdaCls = loadClass("removeMembersLambda");
                    Object convIdObj = parseConversationId(conversationId);
                    if (manager == null || lambdaCls == null || convIdObj == null) {
                        notifyBool(callback, false, "remove_members_unavailable");
                        return;
                    }
                    long selfUid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                    boolean hasSelf = false;
                    boolean hasOther = false;
                    Set<Object> targets = new LinkedHashSet<Object>();
                    for (String idStr : copyIds) {
                        long uid = parsePositiveLong(idStr);
                        if (uid <= 0L) continue;
                        if (uid == selfUid) hasSelf = true;
                        else hasOther = true;
                        Object jh = wrapUserIdForGraph(cl, uid);
                        if (jh != null) targets.add(jh);
                    }
                    // Handle self-leave separately from member removal.
                    if (targets.isEmpty() || (hasSelf && hasOther)) {
                        notifyBool(callback, false, "invalid_remove_targets");
                        return;
                    }
                    Constructor<?> ctor = null;
                    for (Constructor<?> c : lambdaCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 4 && p[0] == Set.class && p[1].isInstance(manager)
                                && p[2].isInstance(convIdObj) && isContinuationParam(p[3])) {
                            ctor = c;
                            break;
                        }
                    }
                    if (ctor == null) {
                        notifyBool(callback, false, "remove_members_ctor_missing");
                        return;
                    }
                    Object res = runSuspendLambda(cl, lambdaCls, ctor, new Object[]{
                            targets, manager, convIdObj, null}, 3, "removeGroupMembers");
                    String err = extractXResultError(res);
                    boolean ok = (err == null);
                    Log.i(TAG, "XChat removeGroupMembers conv=" + conversationId
                            + " self=" + hasSelf + " ok=" + ok);
                    if (ok) onDmEntryWritten();
                    notifyBool(callback, ok, ok ? "" : err);
                } catch (Throwable t) {
                    Log.w(TAG, "XChat removeGroupMembers failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Updates group title and/or description via host XChat q8.q (null leaves unchanged). */
    static void updateGroupInfo(final String conversationId, final String newTitle,
                                final String newDescription, final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()
                || (newTitle == null && newDescription == null)) {
            notifyBool(callback, false, "invalid_group_info_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object manager = findSingletonDeep(graph, "groupManager");
                    Object convIdObj = parseConversationId(conversationId);
                    Class<?> titleChangeCls = loadClass("groupTitleChange");
                    Class<?> descChangeCls = loadClass("groupDescChange");
                    if (manager == null || convIdObj == null
                            || titleChangeCls == null || descChangeCls == null) {
                        notifyBool(callback, false, "group_info_unavailable");
                        return;
                    }
                    Object titleArg = null;
                    if (newTitle != null) {
                        String t = newTitle.trim();
                        if (t.isEmpty()) {
                            titleArg = getKotlinObjectSingleton(loadClass("groupTitleRemoved"));
                        } else {
                            Constructor<?> c = titleChangeCls.getDeclaredConstructor(String.class);
                            c.setAccessible(true);
                            titleArg = c.newInstance(t);
                        }
                    }
                    Object descArg = null;
                    if (newDescription != null) {
                        String d = newDescription.trim();
                        if (d.isEmpty()) {
                            descArg = getKotlinObjectSingleton(loadClass("groupDescRemoved"));
                        } else {
                            Constructor<?> c = descChangeCls.getDeclaredConstructor(String.class);
                            c.setAccessible(true);
                            descArg = c.newInstance(d);
                        }
                    }
                    Method target = null;
                    for (Method m : manager.getClass().getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers()) || m.isSynthetic()) continue;
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 7 && p[0].isInstance(convIdObj)
                                && p[2].isAssignableFrom(titleChangeCls)
                                && p[3].isAssignableFrom(descChangeCls)
                                && p[4] == boolean.class
                                && isContinuationParam(p[6])) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        notifyBool(callback, false, "group_info_method_missing");
                        return;
                    }
                    target.setAccessible(true);
                    Object res = invokeSuspend(manager, target, new Object[]{
                            convIdObj, null, titleArg, descArg, Boolean.FALSE, null, null});
                    String err = extractXResultError(res);
                    boolean ok = (err == null);
                    Log.i(TAG, "XChat updateGroupInfo conv=" + conversationId + " ok=" + ok);
                    if (ok) onDmEntryWritten();
                    notifyBool(callback, ok, ok ? "" : err);
                } catch (Throwable t) {
                    Log.w(TAG, "XChat updateGroupInfo failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Updates or removes the E2EE group avatar via host XChat q8.q (arg[1] = l1 / n1.a). */
    static void updateGroupAvatar(final Context context, final String conversationId,
                                  final Uri avatarUri, final boolean remove,
                                  final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()
                || (!remove && (context == null || avatarUri == null))) {
            notifyBool(callback, false, "invalid_group_avatar_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        final Context appCtx = context != null && context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Object manager = findSingletonDeep(graph, "groupManager");
                    Object convIdObj = parseConversationId(conversationId);
                    Class<?> avatarChangeCls = loadClass("groupAvatarChange");
                    if (manager == null || convIdObj == null || avatarChangeCls == null) {
                        notifyBool(callback, false, "group_avatar_unavailable");
                        return;
                    }
                    Object avatarArg;
                    if (remove) {
                        avatarArg = getKotlinObjectSingleton(loadClass("groupAvatarRemoved"));
                        if (avatarArg == null) {
                            notifyBool(callback, false, "group_avatar_removed_missing");
                            return;
                        }
                    } else {
                        Class<?> sourceCls = loadClass("contentUriSource");
                        if (sourceCls == null) {
                            notifyBool(callback, false, "content_uri_source_missing");
                            return;
                        }
                        Constructor<?> srcCtor = sourceCls.getDeclaredConstructor(
                                android.content.ContentResolver.class, Uri.class);
                        srcCtor.setAccessible(true);
                        Object sourceObj = srcCtor.newInstance(
                                appCtx.getContentResolver(), avatarUri);
                        Constructor<?> avatarCtor = null;
                        for (Constructor<?> c : avatarChangeCls.getDeclaredConstructors()) {
                            Class<?>[] p = c.getParameterTypes();
                            if (p.length == 2 && p[0].isInstance(sourceObj)
                                    && p[1] == String.class) {
                                avatarCtor = c;
                                break;
                            }
                        }
                        if (avatarCtor == null) {
                            notifyBool(callback, false, "group_avatar_ctor_missing");
                            return;
                        }
                        avatarCtor.setAccessible(true);
                        avatarArg = avatarCtor.newInstance(sourceObj, avatarUri.toString());
                    }
                    Method target = null;
                    for (Method m : manager.getClass().getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers()) || m.isSynthetic()) continue;
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 7 && p[0].isInstance(convIdObj)
                                && p[1].isAssignableFrom(avatarArg.getClass())
                                && p[4] == boolean.class
                                && isContinuationParam(p[6])) {
                            target = m;
                            break;
                        }
                    }
                    if (target == null) {
                        notifyBool(callback, false, "group_avatar_method_missing");
                        return;
                    }
                    target.setAccessible(true);
                    Object res = invokeSuspend(manager, target, new Object[]{
                            convIdObj, avatarArg, null, null, Boolean.FALSE, null, null});
                    String err = extractXResultError(res);
                    boolean ok = (err == null);
                    Log.i(TAG, "XChat updateGroupAvatar conv=" + conversationId
                            + " remove=" + remove + " ok=" + ok);
                    if (ok) onDmEntryWritten();
                    notifyBool(callback, ok, ok ? "" : err);
                } catch (Throwable t) {
                    Log.w(TAG, "XChat updateGroupAvatar failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Updates E2EE group admin permissions via host XChat m8 SuspendLambda (6 flags). */
    static void updateGroupAdminSettings(final String conversationId,
                                         final boolean addMembers,
                                         final boolean editGroupInfo,
                                         final boolean sendMessages,
                                         final boolean startGroupCall,
                                         final boolean disappearingMessages,
                                         final boolean blockScreenshots,
                                         final BoolCallback callback) {
        if (conversationId == null || conversationId.isEmpty()) {
            notifyBool(callback, false, "invalid_admin_settings_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    ClassLoader cl = graph.getClass().getClassLoader();
                    Object manager = findSingletonDeep(graph, "groupManager");
                    Class<?> lambdaCls = loadClass("groupAdminSettingsLambda");
                    Object convIdObj = parseConversationId(conversationId);
                    if (manager == null || lambdaCls == null || convIdObj == null) {
                        notifyBool(callback, false, "admin_settings_unavailable");
                        return;
                    }
                    Constructor<?> ctor = null;
                    for (Constructor<?> c : lambdaCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 9 && p[0].isInstance(manager)
                                && p[1].isInstance(convIdObj)
                                && p[2] == boolean.class && p[3] == boolean.class
                                && p[4] == boolean.class && p[5] == boolean.class
                                && p[6] == boolean.class && p[7] == boolean.class
                                && isContinuationParam(p[8])) {
                            ctor = c;
                            break;
                        }
                    }
                    if (ctor == null) {
                        notifyBool(callback, false, "admin_settings_ctor_missing");
                        return;
                    }
                    Object res = runSuspendLambda(cl, lambdaCls, ctor, new Object[]{
                            manager, convIdObj,
                            Boolean.valueOf(addMembers),
                            Boolean.valueOf(editGroupInfo),
                            Boolean.valueOf(sendMessages),
                            Boolean.valueOf(startGroupCall),
                            Boolean.valueOf(disappearingMessages),
                            Boolean.valueOf(blockScreenshots),
                            null}, 8, "updateGroupAdminSettings");
                    String err = extractXResultError(res);
                    boolean ok = (err == null);
                    Log.i(TAG, "XChat updateGroupAdminSettings conv=" + conversationId
                            + " ok=" + ok);
                    if (ok) onDmEntryWritten();
                    notifyBool(callback, ok, ok ? "" : err);
                } catch (Throwable t) {
                    Log.w(TAG, "XChat updateGroupAdminSettings failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    /** Promotes/demotes a group admin or rejects a join request via host XChat q6 (mode 0/1/2). */
    static void setGroupMemberAdmin(final String conversationId, final String targetUserId,
                                    final int mode, final BoolCallback callback) {
        final long targetUid = parsePositiveLong(targetUserId);
        if (conversationId == null || conversationId.isEmpty() || targetUid <= 0L
                || mode < 0 || mode > 2) {
            notifyBool(callback, false, "invalid_admin_role_args");
            return;
        }
        final Object graph = resolveActiveGraph();
        if (graph == null) {
            notifyBool(callback, false, "graph_unavailable");
            return;
        }
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    ClassLoader cl = graph.getClass().getClassLoader();
                    Object manager = findSingletonDeep(graph, "groupManager");
                    Class<?> lambdaCls = loadClass("groupAdminRoleLambda");
                    Object convIdObj = parseConversationId(conversationId);
                    Object jh = wrapUserIdForGraph(cl, targetUid);
                    if (manager == null || lambdaCls == null || convIdObj == null || jh == null) {
                        notifyBool(callback, false, "admin_role_unavailable");
                        return;
                    }
                    Constructor<?> ctor = null;
                    for (Constructor<?> c : lambdaCls.getDeclaredConstructors()) {
                        Class<?>[] p = c.getParameterTypes();
                        if (p.length == 5 && p[0].isInstance(manager)
                                && p[1].isInstance(convIdObj)
                                && p[2].isInstance(jh)
                                && isContinuationParam(p[3])
                                && p[4] == byte.class) {
                            ctor = c;
                            break;
                        }
                    }
                    if (ctor == null) {
                        notifyBool(callback, false, "admin_role_ctor_missing");
                        return;
                    }
                    Object res = runSuspendLambda(cl, lambdaCls, ctor, new Object[]{
                            manager, convIdObj, jh, null, Byte.valueOf((byte) mode)},
                            3, "setGroupMemberAdmin");
                    String err = extractXResultError(res);
                    boolean ok = (err == null);
                    Log.i(TAG, "XChat setGroupMemberAdmin conv=" + conversationId
                            + " target=" + targetUid + " mode=" + mode + " ok=" + ok);
                    if (ok) onDmEntryWritten();
                    notifyBool(callback, ok, ok ? "" : err);
                } catch (Throwable t) {
                    Log.w(TAG, "XChat setGroupMemberAdmin failed", t);
                    notifyBool(callback, false, t.getMessage());
                }
            }
        });
    }

    private static Object runSuspendLambda(ClassLoader cl, Class<?> lambdaCls,
                                           Constructor<?> ctor, Object[] args,
                                           int contIndex, final String label) throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);
        final Object[] box = new Object[1];
        args[contIndex] = newProxyContinuation(cl, latch, box);
        ctor.setAccessible(true);
        final Object lambda = ctor.newInstance(args);
        final Method invokeSuspendMethod = lambdaCls.getDeclaredMethod(
                "invokeSuspend", Object.class);
        invokeSuspendMethod.setAccessible(true);
        Class<?> unitCls = Class.forName("kotlin.Unit", false, cl);
        final Object unit = unitCls.getField("INSTANCE").get(null);
        Future<Object> future = SUSPEND_POOL.submit(new Callable<Object>() {
            @Override
            public Object call() throws Exception {
                Object ret = invokeSuspendMethod.invoke(lambda, unit);
                if (isSuspended(ret)) {
                    if (!latch.await(TIMEOUT_SEC, TimeUnit.SECONDS)) {
                        throw new TimeoutException("XChat " + label + " timed out");
                    }
                    return box[0];
                }
                return ret;
            }
        });
        try {
            return future.get(TIMEOUT_SEC + 2L, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw new RuntimeException(cause);
        }
    }

    private static Object resolveSelfUserId(Object groupManager, ClassLoader cl, long selfUid) {
        if (selfUid > 0L) {
            Object wrapped = wrapUserIdForGraph(cl, selfUid);
            if (wrapped != null) return wrapped;
        }
        try {
            for (Field f : groupManager.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (!ft.getName().startsWith("Lcom.x.models.".substring(1))
                        && !ft.getName().startsWith("com.x.models.")) continue;
                f.setAccessible(true);
                Object v = f.get(groupManager);
                if (v != null && v.getClass().getDeclaredFields().length == 1) {
                    Field inner = v.getClass().getDeclaredFields()[0];
                    if (inner.getType() == long.class) return v;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Set<Object> wrapUserIdSet(ClassLoader cl, List<String> userIds, long excludeUid) {
        Set<Object> set = new LinkedHashSet<Object>();
        if (userIds == null) return set;
        for (String idStr : userIds) {
            long uid = parsePositiveLong(idStr);
            if (uid <= 0L || (excludeUid > 0L && uid == excludeUid)) continue;
            Object jh = wrapUserIdForGraph(cl, uid);
            if (jh != null) set.add(jh);
        }
        return set;
    }

    private static long parsePositiveLong(String s) {
        if (s == null) return -1L;
        String t = s.trim();
        if (t.isEmpty()) return -1L;
        try {
            long v = Long.parseLong(t);
            return v > 0L ? v : -1L;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    private static Object newNoOpFunction1(final ClassLoader cl, Class<?> fn1Cls) throws Exception {
        final Object unit = Class.forName("kotlin.Unit", false, cl).getField("INSTANCE").get(null);
        return Proxy.newProxyInstance(cl, new Class<?>[]{fn1Cls}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String n = method.getName();
                if ("toString".equals(n)) return "F4TNoOpFn1";
                if ("hashCode".equals(n)) return System.identityHashCode(proxy);
                if ("equals".equals(n)) return proxy == (args != null && args.length > 0 ? args[0] : null);
                return unit;
            }
        });
    }

    private static Object getKotlinObjectSingleton(Class<?> cls) {
        if (cls == null) return null;
        try {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && cls.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object v = f.get(null);
                    if (v != null) return v;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String extractXResultError(Object res) {
        if (res == null) return "null_result";
        if (isFailureResult(res)) return String.valueOf(res);
        // Result classes: Failure holds Throwable; Success holds Object.
        try {
            for (Field f : res.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (Throwable.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object t = f.get(res);
                    if (t instanceof Throwable) {
                        String m = ((Throwable) t).getMessage();
                        return (m != null && !m.isEmpty()) ? m : t.getClass().getSimpleName();
                    }
                    return String.valueOf(res);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String extractConversationIdFromResult(Object res) {
        if (res == null) return "";
        try {
            for (Field f : res.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object inner = f.get(res);
                if (inner == null) continue;
                if (inner instanceof String) return (String) inner;
                for (Field sf : inner.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(sf.getModifiers())) continue;
                    if (sf.getType() == String.class) {
                        sf.setAccessible(true);
                        Object val = sf.get(inner);
                        if (val instanceof String && !((String) val).isEmpty()) {
                            return (String) val;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }
}
