package app.template.extension.telegram;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.template.extension.forwarding.ForwardingCoordinator;
import app.template.extension.forwarding.ForwardingMessage;
import app.template.extension.forwarding.ForwardingRule;
import app.template.extension.forwarding.TelegramMessageGateway;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Connects Morphe forwarding rules to Telegram's already-authenticated account stack.
 * Telegram 13.3.1 and 13.4.x Android/Web R8 profiles are selected by the patch's
 * startup hook; older profiles remain available for already-supported builds.
 * The no-argument entry point is retained for older, unobfuscated targets.
 */
public final class MorpheForwardingRuntime {
    private static final String TAG = "MorpheForwarding";
    private static final int PROFILE_UNSET = -2;
    private static final int PROFILE_LEGACY = -1;
    private static final int PROFILE_TELEGRAM_ANDROID_1331 = 0;
    private static final int PROFILE_TELEGRAM_WEB_1331 = 1;
    private static final int PROFILE_TELEGRAM_ANDROID_1340 = 2;
    private static final int PROFILE_TELEGRAM_WEB_1340 = 3;
    private static final int PROFILE_TELEGRAM_ANDROID_1341 = 4;
    private static final int PROFILE_TELEGRAM_WEB_1341 = 5;
    private static final int PROFILE_TELEGRAM_ANDROID_1342 = 6;
    private static final int PROFILE_TELEGRAM_WEB_1342 = 7;
    private static final int PROFILE_TELEGRAM_ANDROID_1343 = 8;
    private static final int PROFILE_TELEGRAM_WEB_1343 = 9;
    private static final int PROFILE_TELEGRAM_ANDROID_1344 = 10;
    private static final int PROFILE_TELEGRAM_WEB_1344 = 11;

    private static final ArrayList<Object> OBSERVERS = new ArrayList<>();
    private static final Set<Integer> REGISTERED_ACCOUNTS = new HashSet<>();
    private static volatile boolean installed;
    private static volatile Context applicationContextOverride;

    /** Application context cached from the Application.onCreate startup hook. */
    public static Context getApplicationContext() {
        return applicationContextOverride;
    }
    private static int activeProfile = PROFILE_UNSET;
    private static int installRetryCount;
    private static volatile String lastAccountRegistrationError = "";
    private static final int MAX_INSTALL_RETRIES = 20;
    private static volatile ForwardingCoordinator coordinator;
    private static volatile SharedPreferencesForwardingRuleStore store;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean FIRST_INCOMING_REPORTED = new AtomicBoolean(false);
    private static final AtomicBoolean PAYLOAD_ERROR_REPORTED = new AtomicBoolean(false);
    private static final AtomicBoolean MESSAGE_ADAPTER_ERROR_REPORTED = new AtomicBoolean(false);
    private static final AtomicBoolean SECRET_FILTER_ERROR_REPORTED = new AtomicBoolean(false);

    private MorpheForwardingRuntime() { }

    /** Legacy entry point kept for previously supported Telegram builds. */
    public static synchronized void install() {
        installInternal(PROFILE_LEGACY, null);
    }

    /** Backward-compatible profile entry point for previously patched builds. */
    public static synchronized void install(int profile) {
        install(profile, null);
    }

    /**
     * R8 profile entry point. Application.onCreate passes its own Application instance so
     * runtime setup does not depend on an obfuscated static applicationContext field.
     */
    public static synchronized void install(int profile, Object application) {
        if (profile != PROFILE_TELEGRAM_ANDROID_1331 && profile != PROFILE_TELEGRAM_WEB_1331
                && profile != PROFILE_TELEGRAM_ANDROID_1340 && profile != PROFILE_TELEGRAM_WEB_1340
                && profile != PROFILE_TELEGRAM_ANDROID_1341 && profile != PROFILE_TELEGRAM_WEB_1341
                && profile != PROFILE_TELEGRAM_ANDROID_1342 && profile != PROFILE_TELEGRAM_WEB_1342
                && profile != PROFILE_TELEGRAM_ANDROID_1343 && profile != PROFILE_TELEGRAM_WEB_1343
                && profile != PROFILE_TELEGRAM_ANDROID_1344 && profile != PROFILE_TELEGRAM_WEB_1344) {
            installInternal(PROFILE_LEGACY, application);
            return;
        }
        installInternal(profile, application);
    }

    private static synchronized void installInternal(int profile) {
        installInternal(profile, null);
    }

    private static synchronized void installInternal(int profile, Object application) {
        if (installed && activeProfile == profile) return;
        if (activeProfile != profile) {
            // A process only contains one Telegram application variant. Ignore stale retry
            // callbacks from a previously selected profile rather than mixing mappings.
            if (activeProfile != PROFILE_UNSET) return;
            activeProfile = profile;
        }
        try {
            Context context = applicationContext(profile, application);
            if (context != null) applicationContextOverride = context;
            if (context == null) {
                updateRuntimeStatus("Waiting for Telegram application context");
                scheduleInstallRetry(profile);
                return;
            }
            MorpheRulesBackup.schedule(context);
            if (store == null) store = new SharedPreferencesForwardingRuleStore(context);
            if (store.isEnabled()) {
                MorpheTelegramKeepAlive.onAutomationChanged(context, true);
                startBackgroundKeepAlive(context);
            }
            updateRuntimeStatus("Registering Telegram message listener");
            if (coordinator == null) {
                // Keep event matching ordered, but isolate the two delivery modes. A slow
                // FORWARD operation must not stall COPY rules and vice versa. Every queue is
                // bounded; rejected work is counted by the coordinator instead of disappearing.
                ThreadPoolExecutor eventExecutor = createQueue("MorpheEvents", 2048);
                ThreadPoolExecutor forwardExecutor = createQueue("MorpheForward", 4096);
                ThreadPoolExecutor copyExecutor = createQueue("MorpheCopy", 4096);
                coordinator = new ForwardingCoordinator(store, new NativeGateway(profile),
                        eventExecutor, forwardExecutor, copyExecutor);
                coordinator.start();
            }

            RuntimeProfile mapping = RuntimeProfile.forId(profile);
            ClassLoader loader = context.getClassLoader();
            Class<?> notificationClass = Class.forName(mapping.notificationClass, false, loader);
            Class<?> delegateClass = Class.forName(mapping.delegateClass, false, loader);
            Method getInstance = notificationClass.getMethod(mapping.notificationGetInstance, int.class);
            Method addObserver = notificationClass.getMethod(mapping.notificationAddObserver, delegateClass, int.class);
            int maxAccounts = mapping.maxAccounts;

            for (int account = 0; account < maxAccounts; account++) {
                if (REGISTERED_ACCOUNTS.contains(account)) continue;
                try {
                    Object center = getInstance.invoke(null, account);
                    Object observer = Proxy.newProxyInstance(loader, new Class<?>[]{delegateClass},
                            new NotificationHandler(account, mapping.eventId, mapping));
                    addObserver.invoke(center, observer, mapping.eventId);
                    OBSERVERS.add(observer);
                    REGISTERED_ACCOUNTS.add(account);
                } catch (Throwable accountError) {
                    // Keep successful account registrations and retry missing slots only.
                    // Surface the failure class: otherwise a broken account slot looks like
                    // a healthy listener with fewer accounts and is impossible to diagnose
                    // without ADB/logcat.
                    lastAccountRegistrationError = unwrap(accountError).getClass().getSimpleName();
                }
            }
            installed = REGISTERED_ACCOUNTS.size() >= maxAccounts;
            if (!installed) {
                String status = "Listener partially registered: " + REGISTERED_ACCOUNTS.size() + "/" + maxAccounts + " accounts";
                if (!lastAccountRegistrationError.isEmpty()) status += "; last error: " + lastAccountRegistrationError;
                updateRuntimeStatus(status);
                scheduleInstallRetry(profile);
            } else {
                installRetryCount = 0;
                lastAccountRegistrationError = "";
                updateRuntimeStatus("Ready — listening on " + REGISTERED_ACCOUNTS.size() + " Telegram accounts");
            }
        } catch (Throwable error) {
            // A version mismatch must never be allowed to interrupt Telegram startup.
            installed = false;
            updateRuntimeStatus("Listener setup failed: " + unwrap(error).getClass().getSimpleName());
            scheduleInstallRetry(profile);
        }
    }

    /**
     * Keeps Telegram's in-process NotificationCenter listener alive while automation is enabled.
     * The foreground service does not perform forwarding itself; it keeps the host process
     * eligible to remain running so the registered listener/coordinator can receive updates.
     */
    public static void setAutomationEnabled(Context context, boolean enabled) {
        if (context == null) return;
        MorpheTelegramKeepAlive.onAutomationChanged(context.getApplicationContext(), enabled);
        if (enabled) startBackgroundKeepAlive(context.getApplicationContext());
        else {
            try { context.getApplicationContext().stopService(
                    new Intent(context.getApplicationContext(), MorpheForwardingKeepAliveService.class)); }
            catch (Throwable error) {
                updateRuntimeStatus("Could not stop background automation service: "
                        + error.getClass().getSimpleName());
            }
        }
    }

    private static void startBackgroundKeepAlive(Context context) {
        try {
            Intent intent = new Intent(context, MorpheForwardingKeepAliveService.class);
            if (android.os.Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent);
            else context.startService(intent);
        } catch (Throwable error) {
            updateRuntimeStatus("Background service could not start: "
                    + error.getClass().getSimpleName()
                    + ". Keep Telegram open and check system background restrictions.");
            Log.e(TAG, "Could not start forwarding keep-alive service", error);
        }
    }

    private static ThreadPoolExecutor createQueue(final String name, int capacity) {
        return new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<Runnable>(capacity), command -> {
                    Thread thread = new Thread(command, name);
                    thread.setPriority(Thread.NORM_PRIORITY - 1);
                    return thread;
                }, (command, executor) -> {
                    if (executor.isShutdown()) {
                        throw new java.util.concurrent.RejectedExecutionException(name + " executor is shut down");
                    }
                    // Preserve the single-worker send order under bursts. Block the producer
                    // until capacity is available rather than dropping or concurrently running
                    // a send on the caller thread.
                    Log.w(TAG, name + " queue saturated; applying producer backpressure");
                    try {
                        executor.getQueue().put(command);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw new java.util.concurrent.RejectedExecutionException(
                                name + " queue backpressure interrupted", interrupted);
                    }
                });
    }

    private static void scheduleInstallRetry(final int profile) {
        if (installRetryCount >= MAX_INSTALL_RETRIES) return;
        installRetryCount++;
        MAIN.postDelayed(new Runnable() {
            @Override public void run() { MorpheForwardingRuntime.installInternal(profile, applicationContextOverride); }
        }, 15000L);
    }

    private static void updateRuntimeStatus(String status) {
        SharedPreferencesForwardingRuleStore current = store;
        if (current != null) current.setRuntimeStatus(status);
    }

    private static Context applicationContext(int profile, Object application) {
        if (application instanceof Context) {
            Context supplied = (Context) application;
            Context appContext = supplied.getApplicationContext();
            return appContext != null ? appContext : supplied;
        }
        Context cached = applicationContextOverride;
        if (cached != null) return cached;
        RuntimeProfile mapping = RuntimeProfile.forId(profile);
        try {
            Class<?> appClass = Class.forName(mapping.applicationClass);
            Field field = appClass.getField(mapping.applicationContextField);
            Object value = field.get(null);
            return value instanceof Context ? (Context) value : null;
        } catch (Throwable ignored) { return null; }
    }

    private static boolean isSecretDialog(long dialogId, RuntimeProfile mapping, ClassLoader loader) {
        try {
            // Telegram 13.3.1's fork-specific R8 pass no longer exposes the old
            // DialogObject helper under i5/h5. Secret dialog IDs are encoded in
            // the upper 32 bits; normal user/group/channel dialog IDs are not.
            if (mapping.dialogIdClass == null || mapping.dialogIdClass.isEmpty()) {
                // Telegram encodes encrypted-chat dialog IDs with a positive, non-zero
                // high 32-bit component. Ordinary group/channel dialog IDs are negative
                // (sign-extended), so testing only the high bits incorrectly classifies
                // every group and channel as a secret chat and silently drops automation.
                return dialogId > 0L && (dialogId >> 32) != 0L;
            }
            Class<?> type = Class.forName(mapping.dialogIdClass, false, loader);
            Method method = type.getMethod(mapping.dialogIdMethod, long.class);
            return Boolean.TRUE.equals(method.invoke(null, dialogId));
        } catch (Throwable error) {
            // Fail closed: if this client variant's secret-chat predicate cannot be resolved,
            // do not pass the message to the automation engine. Surface the reason in Settings.
            if (SECRET_FILTER_ERROR_REPORTED.compareAndSet(false, true)) {
                updateRuntimeStatus("Safety filter unavailable; automation paused: " + unwrap(error).getClass().getSimpleName());
            }
            return true;
        }
    }

    private static final class NotificationHandler implements InvocationHandler {
        private final int accountId;
        private final int eventId;
        private final RuntimeProfile mapping;

        NotificationHandler(int accountId, int eventId, RuntimeProfile mapping) {
            this.accountId = accountId;
            this.eventId = eventId;
            this.mapping = mapping;
        }

        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            if ("toString".equals(method.getName())) return "MorpheNotificationObserver";
            if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
            if ("equals".equals(method.getName())) return proxy == (args == null ? null : args[0]);
            if (!"didReceivedNotification".equals(method.getName()) || args == null || args.length < 3) return null;
            try {
                int id = ((Number) args[0]).intValue();
                if (id != eventId || !(args[2] instanceof Object[])) return null;
                Object[] payload = (Object[]) args[2];
                if (payload.length < 2 || !(payload[0] instanceof Number)) {
                    if (PAYLOAD_ERROR_REPORTED.compareAndSet(false, true)) {
                        updateRuntimeStatus("Listener active but Telegram message payload was unexpected");
                    }
                    return null;
                }
                // NotificationCenter.didReceivedNewMessages (event 1) carries
                // [dialogId, per-dialog ArrayList<MessageObject>, isBroadcast, metadata...].
                // Index 2 is the broadcast flag, NOT a scheduled flag. Never filter it:
                // doing so suppresses channel/broadcast updates. Index 3 is treated as a
                // scheduled flag only when Telegram actually supplies Boolean.TRUE there;
                // the 13.4.x update path currently supplies Integer metadata in that slot.
                // Accept a single MessageObject as well for alternate update paths.
                if (payload.length > 3 && Boolean.TRUE.equals(payload[3])) return null;
                long dialogId = ((Number) payload[0]).longValue();
                List<?> messages;
                if (payload[1] instanceof List) {
                    messages = (List<?>) payload[1];
                } else if (isNativeMessageObject(payload[1], mapping)) {
                    messages = Collections.singletonList(payload[1]);
                } else {
                    if (PAYLOAD_ERROR_REPORTED.compareAndSet(false, true)) {
                        updateRuntimeStatus("Listener active but Telegram message object was unexpected");
                    }
                    return null;
                }
                if (messages.isEmpty()) return null;
                Object firstMessage = null;
                for (Object candidate : messages) if (candidate != null) { firstMessage = candidate; break; }
                if (firstMessage == null) return null;
                ClassLoader loader = firstMessage.getClass().getClassLoader();
                if (isSecretDialog(dialogId, mapping, loader)) return null;
                int converted = 0;
                for (Object nativeMessage : messages) {
                    ForwardingMessage message = toForwardingMessage(accountId, dialogId, nativeMessage, mapping);
                    if (message != null) {
                        converted++;
                        if (coordinator != null) coordinator.onIncomingMessage(message);
                    }
                }
                if (converted > 0 && FIRST_INCOMING_REPORTED.compareAndSet(false, true)) {
                    updateRuntimeStatus("Listener active — Telegram incoming messages detected");
                }
            } catch (Throwable error) {
                if (PAYLOAD_ERROR_REPORTED.compareAndSet(false, true)) {
                    updateRuntimeStatus("Listener update failed: " + unwrap(error).getClass().getSimpleName());
                }
            }
            return null;
        }
    }

    private static boolean isNativeMessageObject(Object value, RuntimeProfile mapping) {
        if (value == null) return false;
        try {
            value.getClass().getField(mapping.messageOwnerField);
            return true;
        } catch (Throwable ignored) { return false; }
    }

    private static ForwardingMessage toForwardingMessage(int accountId, long dialogId,
                                                           Object messageObject, RuntimeProfile mapping) {
        if (messageObject == null) return null;
        try {
            Class<?> messageType = messageObject.getClass();
            Object owner = messageType.getField(mapping.messageOwnerField).get(messageObject);
            if (owner == null) {
                Log.i(TAG, "ADAPTER skipped reason=no-owner source=" + dialogId);
                return null;
            }
            Class<?> ownerType = owner.getClass();
            int incomingMessageId = ownerType.getField("id").getInt(owner);
            if (ownerType.getField("out").getBoolean(owner)) return null;
            Object action = ownerType.getField("action").get(owner);
            // Telegram may attach TL_messageActionEmpty to an ordinary incoming message.
            // Do not treat every non-null action as a service message: HushTelegram's
            // verified message adapter excludes only non-empty MessageAction subclasses.
            // This matters for newer R8 channel/photo posts whose owner carries the
            // explicit empty-action instance; rejecting it here silently drops the post
            // before rule matching and native forwarding can run.
            if (action != null && !isEmptyMessageAction(action, messageType.getClassLoader())) {
                Log.i(TAG, "Skipping service-action message id="
                        + ownerType.getField("id").getInt(owner)
                        + " action=" + action.getClass().getName());
                return null;
            }
            boolean protectedContent = ownerType.getField("noforwards").getBoolean(owner);
            if (isSecretDialog(dialogId, mapping, messageType.getClassLoader())) {
                Log.i(TAG, "ADAPTER skipped reason=secret-chat source=" + dialogId
                        + " message=" + incomingMessageId);
                return null;
            }

            Object idValue = ownerType.getField("id").get(owner);
            int messageId = ((Number) idValue).intValue();
            long peerDialogId = resolveNativePeerDialogId(owner);
            long sourceChatId = peerDialogId != 0L ? peerDialogId : dialogId;
            Log.i(TAG, "ADAPTER source identity eventDialog=" + dialogId
                    + " peerDialog=" + peerDialogId + " selected=" + sourceChatId
                    + " message=" + messageId);
            CharSequence richText = null;
            try {
                Object value = messageType.getField(mapping.messageTextField).get(messageObject);
                if (value instanceof CharSequence) richText = (CharSequence) value;
            } catch (Throwable ignored) { }
            String text = richText == null ? "" : richText.toString();
            if (text.isEmpty()) {
                Object raw = ownerType.getField("message").get(owner);
                if (raw != null) text = String.valueOf(raw);
            }

            // Include document filenames in the rule-search corpus. Telegram stores
            // filenames separately from message/caption text in
            // TL_messageMediaDocument.document.attributes[TL_documentAttributeFilename].
            // Without this, a rule such as "mkv" silently rejects a post whose only
            // matching token is in the attached file name (as in Napa message 1878).
            Object mediaForSearch = ownerType.getField("media").get(owner);
            String attachmentNames = extractDocumentFilenames(mediaForSearch);
            if (!attachmentNames.isEmpty()) {
                text = text.isEmpty() ? attachmentNames : text + "\n" + attachmentNames;
            }

            // FORWARD follows Telegram's own eligibility predicate. COPY remains a
            // separate text-resend operation and does not claim to be a native forward.
            boolean canForward = false;
            try {
                canForward = Boolean.TRUE.equals(messageType.getMethod(mapping.messageCanForwardMethod).invoke(messageObject));
            } catch (Throwable ignored) { /* fail closed for forward mode */ }
            // Keep Telegram's effective predicate as metadata only. It is never used
            // to grant a native FORWARD: enqueueNativeForward() calls Telegram's native
            // p0(...) API, which remains authoritative for forwarding policy. COPY is a
            // separate new-message path; its Copy-only restriction handling is not reused
            // as a Forward eligibility override.
            Object media = ownerType.getField("media").get(owner);
            Object entities = ownerType.getField("entities").get(owner);
            int entityCount = entities instanceof List ? ((List<?>) entities).size() : -1;
            String mediaType = media == null ? "null" : media.getClass().getSimpleName();
            Log.i(TAG, "ADAPTER accepted profile=" + mapping.sendHelperClass
                    + " account=" + accountId + " source=" + sourceChatId + " eventDialog=" + dialogId + " peerDialog=" + peerDialogId + " message=" + messageId
                    + " media=" + mediaType + " searchableChars=" + text.length()
                    + " attachmentNames=" + (attachmentNames.isEmpty() ? "none" : attachmentNames)
                    + " entities=" + entityCount + " canForward=" + canForward
                    + " protected=" + protectedContent);
            return new ForwardingMessage(accountId, sourceChatId, messageId, text,
                    false, false, false, protectedContent, canForward,
                    messageObject);
        } catch (Throwable error) {
            Log.e(TAG, "ADAPTER failed source=" + dialogId + " error="
                    + unwrap(error).getClass().getSimpleName() + ": " + unwrap(error).getMessage(), unwrap(error));
            if (MESSAGE_ADAPTER_ERROR_REPORTED.compareAndSet(false, true)) {
                updateRuntimeStatus("Message adapter failed: " + unwrap(error).getClass().getSimpleName());
            }
            return null;
        }
    }


    /**
     * Reads only Telegram's stable document filename metadata; it does not stringify
     * the whole media object or add unrelated photo/web-page metadata to keyword matching.
     */
    private static String extractDocumentFilenames(Object media) {
        if (media == null) return "";
        try {
            String mediaName = media.getClass().getName().toLowerCase(java.util.Locale.ROOT);
            if (mediaName.contains("tl_messagemediawebpage")
                    || mediaName.contains("tl_messagemediaphoto")) return "";
            Field documentField = findField(media.getClass(), "document");
            if (documentField == null) return "";
            documentField.setAccessible(true);
            Object document = documentField.get(media);
            if (document == null) return "";
            Field attributesField = findField(document.getClass(), "attributes");
            if (attributesField == null) return "";
            attributesField.setAccessible(true);
            Object attributes = attributesField.get(document);
            if (!(attributes instanceof Iterable)) return "";
            StringBuilder names = new StringBuilder();
            for (Object attribute : (Iterable<?>) attributes) {
                if (attribute == null) continue;
                String typeName = attribute.getClass().getName().toLowerCase(java.util.Locale.ROOT);
                if (!typeName.contains("documentattributefilename")) continue;
                Field filenameField = findField(attribute.getClass(), "file_name");
                if (filenameField == null) filenameField = findField(attribute.getClass(), "fileName");
                if (filenameField == null) continue;
                filenameField.setAccessible(true);
                Object value = filenameField.get(attribute);
                if (!(value instanceof CharSequence)) continue;
                String filename = value.toString().trim();
                if (filename.isEmpty()) continue;
                if (names.length() > 0) names.append(' ');
                names.append(filename);
            }
            return names.toString();
        } catch (Throwable error) {
            Log.w(TAG, "Could not read Telegram document filename for rule matching", error);
            return "";
        }
    }

    /**
     * Telegram's TL_messageActionEmpty is a protocol placeholder, not a service action.
     * Match it by the stable generated TL class instead of assuming action == null.
     */
    private static boolean isEmptyMessageAction(Object action, ClassLoader loader) {
        if (action == null) return false;
        try {
            Class<?> emptyAction = Class.forName(
                    "org.telegram.tgnet.TLRPC$TL_messageActionEmpty", false, loader);
            return emptyAction.isInstance(action);
        } catch (Throwable ignored) {
            // If this protocol class is unavailable, preserve the previous fail-closed
            // behavior for unknown non-null actions rather than forwarding service events.
            return false;
        }
    }

    /**
     * Derive the canonical Telegram dialog ID from TL_message.peer_id. This is the same
     * identity used by Telegram's DialogObject.getPeerDialogId and by the Morphe source picker.
     * NotificationCenter's event dialog can refer to a linked discussion context; peer_id is
     * the actual peer that owns this message.
     */
    private static long resolveNativePeerDialogId(Object owner) {
        if (owner == null) return 0L;
        try {
            Field peerField = findField(owner.getClass(), "peer_id");
            if (peerField == null) return 0L;
            peerField.setAccessible(true);
            Object peer = peerField.get(owner);
            if (peer == null) return 0L;
            for (String fieldName : new String[] { "channel_id", "chat_id", "user_id" }) {
                Field idField = findField(peer.getClass(), fieldName);
                if (idField == null) continue;
                idField.setAccessible(true);
                Object value = idField.get(peer);
                if (!(value instanceof Number)) continue;
                long id = ((Number) value).longValue();
                if (id == 0L) continue;
                return "user_id".equals(fieldName) ? id : -Math.abs(id);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Could not resolve native peer_id; using NotificationCenter dialog ID", error);
        }
        return 0L;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try { return c.getDeclaredField(name); } catch (Throwable ignored) { }
        }
        return null;
    }

    private static final class NativeGateway implements TelegramMessageGateway {
        private final RuntimeProfile mapping;
        NativeGateway(int profile) { mapping = RuntimeProfile.forId(profile); }

        @Override public void forward(final int accountId, final ForwardingMessage source,
                                      final long destinationChatId, final boolean showSenderName,
                                      final ResultCallback callback) {
            // FORWARD alone uses Telegram's native forwardMessages RPC. The copy path
            // below never enters this method or the q0(...) overload.
            if (source == null) {
                if (callback != null) callback.onFailure(new IllegalArgumentException(
                        "Original Telegram message is unavailable"));
                return;
            }
            // Do not preflight with MessageObject.canForwardMessage() here. The
            // optional Bypass Content Restrictions patch deliberately changes
            // Telegram's native noforwards policy at the send/controller layer,
            // while this cached predicate can still report false for protected
            // channel content. Calling the native p0(...) path is the same path
            // Telegram uses for a manual forward; it remains authoritative for
            // eligibility and will surface any real failure through reflection.
            // The gateway flag means "show sender"; Telegram's first native flag
            // controls hiding the original author. The second hides captions and the
            // third controls notification delivery. Keep captions and enable notification.
            final boolean dropAuthor = !showSenderName;
            enqueueNativeForward(accountId, source, destinationChatId, dropAuthor, callback);
        }

        @Override public void copy(final int accountId, final ForwardingMessage source,
                                   final long destinationChatId, final boolean showSenderName,
                                   final ResultCallback callback) {
            // COPY remains distinct from FORWARD. Telegram 13.4.0–13.4.2 retain their
            // native b0(...) behavior. For 13.4.3/13.4.4, use Z(...) for plain text and
            // media captions (attachments are intentionally omitted in Copy mode); keep
            // b0(...) for webpage previews and rich text without media. Telegram 13.3.1
            // keeps its existing c0/a0/media paths unchanged.
            dispatchOnMain(new Runnable() {
                @Override public void run() {
                    try {
                        Object nativeMessage = source.getNativeMessage();
                        if (nativeMessage == null) throw new IllegalStateException("Original Telegram message is unavailable");
                        ClassLoader loader = nativeMessage.getClass().getClassLoader();
                        Log.i(TAG, "COPY start profile=" + mapping.sendHelperClass + " account=" + accountId
                                + " source=" + source.getSourceChatId() + " message=" + source.getMessageId()
                                + " destination=" + destinationChatId);
                        Class<?> helperClass = Class.forName(mapping.sendHelperClass, false, loader);
                        if (isTelegramWeb1344(mapping)
                                && (isAttachmentMedia(nativeMessage, mapping)
                                    || isTextOrWebPagePreview(nativeMessage, mapping))) {
                            // Web 13.4.4's Z(CharSequence, ...) helper rebuilds the text
                            // without carrying the source TL_message.entities or WebPage.
                            // For protected-channel COPY this loses formatting/URL entities
                            // and cannot retain/request the natural preview. Build a fresh
                            // SendMessageParams instead: copy raw message text + entities +
                            // optional webpage, but deliberately omit the original photo or
                            // document media. This is still a new-message send via q0, never
                            // the forwardMessages path.
                            if (!tryNativeWeb1344TextParamsCopy(helperClass, nativeMessage,
                                    destinationChatId, accountId, mapping, loader)) {
                                CharSequence caption = readNativeRichText(nativeMessage, mapping);
                                if (caption == null || caption.toString().trim().isEmpty()) {
                                    Log.i(TAG, "COPY skipped media-only message without caption source="
                                            + source.getSourceChatId() + " message=" + source.getMessageId()
                                            + " destination=" + destinationChatId);
                                    if (callback != null) callback.onSkipped("media-only message has no text caption");
                                    return;
                                }
                                throw new NoSuchMethodException("Telegram Web 13.4.4 text SendMessageParams composer unavailable");
                            }
                            Log.i(TAG, "COPY Web 13.4.4 text/entity composer returned account=" + accountId
                                    + " destination=" + destinationChatId + " attachment=omitted");
                        } else if (mapping.currentR8 && isAttachmentMedia(nativeMessage, mapping)) {
                            // Other current R8 profiles retain their independently verified
                            // native text composer for caption-only COPY.
                            CharSequence caption = readNativeRichText(nativeMessage, mapping);
                            if (caption == null || caption.toString().trim().isEmpty()) {
                                Log.i(TAG, "COPY skipped media-only message without caption source="
                                        + source.getSourceChatId() + " message=" + source.getMessageId()
                                        + " destination=" + destinationChatId);
                                if (callback != null) callback.onSkipped("media-only message has no text caption");
                                return;
                            }
                            if (!tryNativeTextCopy(helperClass, nativeMessage, caption,
                                    destinationChatId, accountId, mapping, loader)) {
                                throw new NoSuchMethodException("Telegram native text composer unavailable for media caption COPY");
                            }
                            Log.i(TAG, "COPY media caption text composer returned account=" + accountId
                                    + " destination=" + destinationChatId + " chars=" + caption.length()
                                    + " attachment=omitted");
                        } else if (mapping.copyAllViaNativeMessageComposer) {
                            // Keep Telegram's native MessageObject composer for genuine
                            // webpage-preview messages and ordinary rich text. This preserves
                            // TL_messageEntityTextUrl and Telegram's generated webpage preview.
                            Object helper = helperClass.getMethod(mapping.sendHelperInstance, int.class)
                                    .invoke(null, accountId);
                            if (!tryNativeMessageCopy(helperClass, helper, nativeMessage,
                                    destinationChatId, mapping, loader)) {
                                throw new NoSuchMethodException("Telegram 13.4 native MessageObject COPY composer not found");
                            }
                            Log.i(TAG, "COPY native MessageObject composer returned account=" + accountId
                                    + " destination=" + destinationChatId);
                        } else if (mapping.currentR8 && (isWebPagePreview(nativeMessage, mapping)
                                || hasNativeEntities(nativeMessage, mapping))) {
                            // Webpage previews and messages with native formatting/link entities
                            // must use Telegram's MessageObject composer. The CharSequence-only
                            // text path can lose TL_messageEntityTextUrl targets. c0/b0 creates
                            // a new-message copy; Telegram 13.3.1 and 13.4.x use different names.
                            Object helper = helperClass.getMethod(mapping.sendHelperInstance, int.class)
                                    .invoke(null, accountId);
                            if (!tryNativeMessageCopy(helperClass, helper, nativeMessage,
                                    destinationChatId, mapping, loader)) {
                                throw new NoSuchMethodException("Native webpage-preview COPY method not found");
                            }
                            Log.i(TAG, "COPY native rich/webpage composer returned account=" + accountId
                                    + " destination=" + destinationChatId);
                        } else if (mapping.currentR8 && isTextOrWebPagePreview(nativeMessage, mapping)) {
                            // Plain text COPY remains on Telegram's existing text composer.
                            // This path is already working and is intentionally not changed.
                            CharSequence richText = readNativeRichText(nativeMessage, mapping);
                            if (richText == null || richText.length() == 0) {
                                throw new IllegalStateException("Original Telegram rich text is unavailable for COPY");
                            }
                            Class<?> accountClass = Class.forName(mapping.accountInstanceClass, false, loader);
                            Object account = accountClass.getMethod(mapping.accountInstanceFactory, int.class).invoke(null, accountId);
                            Method textCopy = helperClass.getDeclaredMethod(mapping.copyMethod, accountClass,
                                    CharSequence.class, long.class, long.class, boolean.class, int.class, int.class);
                            if (!java.lang.reflect.Modifier.isStatic(textCopy.getModifiers())) {
                                throw new NoSuchMethodException("Telegram native text composer is not static: " + mapping.copyMethod);
                            }
                            textCopy.setAccessible(true);
                            // Verified from Telegram 13.3.1 DEX: a0(AccountInstance,
                            // CharSequence, long dialogId, long topicId, boolean notify,
                            // int scheduleDate, int scheduleRepeatPeriod). The destination
                            // dialogId must be the FIRST long argument; ordinary chats use
                            // topicId=0 as the SECOND long argument.
                            textCopy.invoke(null, account, richText, destinationChatId, 0L, false, 0, 0);
                            Log.i(TAG, "COPY native text composer returned account=" + accountId
                                    + " destination=" + destinationChatId + " chars=" + richText.length());
                        } else {
                            // Native media COPY still uses the independent new-message
                            // SendMessageParams path. It never falls back to q0/forwardMessages.
                            Object helper = helperClass.getMethod(mapping.sendHelperInstance, int.class).invoke(null, accountId);
                            if (mapping.currentR8 && mapping.copyMessageObjectMethod != null
                                    && !mapping.copyMessageObjectMethod.isEmpty()) {
                                // 13.4.3 DEX confirms b0(MessageObject, ...) builds native
                                // SendMessageParams and dispatches them through q0. Use it
                                // for media; plain text takes Telegram's standalone Z(...)
                                // composer above, which is the path used by Telegram UI.
                                if (!tryNativeMessageCopy(helperClass, helper, nativeMessage,
                                        destinationChatId, mapping, loader)) {
                                    throw new NoSuchMethodException("Telegram native media COPY composer not found");
                                }
                                Log.i(TAG, "COPY native media composer returned account=" + accountId
                                        + " destination=" + destinationChatId);
                            } else if (mapping.currentR8) {
                                if (!trySendParamsCopy(helperClass, helper, nativeMessage,
                                        destinationChatId, source.getSourceChatId())) {
                                    throw new NoSuchMethodException("Native media SendMessageParams copy factory not found or ambiguous");
                                }
                            } else if (!tryLegacySendParamsCopy(helperClass, helper, nativeMessage, destinationChatId)) {
                                throw new NoSuchMethodException("Legacy SendMessageParams copy factory not found");
                            }
                        }
                        if (callback != null) callback.onQueued();
                    } catch (Throwable error) {
                        Log.e(TAG, "COPY invocation failed account=" + accountId + " destination="
                                + destinationChatId + " source=" + (source == null ? 0L : source.getSourceChatId())
                                + " message=" + (source == null ? 0 : source.getMessageId()), unwrap(error));
                        updateRuntimeStatus("Copy request failed: " + unwrap(error).getClass().getSimpleName()
                                + (unwrap(error).getMessage() == null ? "" : ": " + unwrap(error).getMessage()));
                        if (callback != null) callback.onFailure(unwrap(error));
                    }
                }
            }, callback, "Copy");
        }

        private void enqueueNativeForward(final int accountId, final ForwardingMessage source,
                                          final long destinationChatId, final boolean dropAuthor,
                                          final ResultCallback callback) {
            dispatchOnMain(new Runnable() {
                @Override public void run() {
                    try {
                        Object nativeMessage = source.getNativeMessage();
                        if (nativeMessage == null) throw new IllegalStateException("Original Telegram message is unavailable");
                        ClassLoader loader = nativeMessage.getClass().getClassLoader();
                        Log.i(TAG, "FORWARD start profile=" + mapping.sendHelperClass + " method=" + mapping.forwardMethod
                                + " account=" + accountId + " source=" + source.getSourceChatId()
                                + " message=" + source.getMessageId() + " destination=" + destinationChatId);
                        Class<?> helperClass = Class.forName(mapping.sendHelperClass, false, loader);
                        Object helper = mapping.currentR8
                                ? helperClass.getMethod(mapping.sendHelperInstance, int.class).invoke(null, accountId)
                                : helperClass.getMethod("getInstance", int.class).invoke(null, accountId);
                        Method method = mapping.currentR8
                                ? currentForwardMethod(helperClass, mapping)
                                : legacyForwardMethod(helperClass, nativeMessage.getClass());
                        ArrayList<Object> messages = new ArrayList<>(Collections.singletonList(nativeMessage));
                        // Telegram's native forward API uses the same three flags as
                        // HushTelegram's verified 13.4.4 SendMessagesHelper.sendMessage call:
                        // (fromMyName/dropAuthor, hideCaption, notify). The third flag is
                        // NOT an isCopy flag: it must be true for a normal immediate send.
                        // The optional reply target and MessageSuggestionParams are null for
                        // ordinary forwards; the source MessageObject is already in messages.
                        // The final p0(...) argument is optional SuggestedPost metadata,
                        // not a required media-forward options object. The verified 13.4.4
                        // implementations guard it with if-eqz before calling c() and only
                        // attach message.suggested_post when it is non-null. Passing the
                        // a() factory result creates an explicit empty SuggestedPost and
                        // changes the outgoing forward payload; ordinary automation forwards
                        // must match Telegram's native UI path when no suggestion is selected.
                        Object nativeResult = method.invoke(helper, messages, destinationChatId,
                                dropAuthor, false, true,
                                0, 0, null, -1, 0L, 0L, null);
                        // HushTelegram's current auto-forward adapter invokes this exact
                        // SendMessagesHelper.sendMessage(ArrayList, long, Z, Z, Z, ...): 0
                        // means Telegram accepted the forward; nonzero means it refused it.
                        // The 13.4.x R8 p0 method retains that same original descriptor and
                        // return contract. Never report a nonzero result as a queued send.
                        int sendResult = ((Number) nativeResult).intValue();
                        if (sendResult != 0) {
                            throw new IllegalStateException(
                                    "Telegram refused the native forward request (code " + sendResult + ")");
                        }
                        Log.i(TAG, "FORWARD native send accepted result=" + sendResult + " account=" + accountId
                                + " destination=" + destinationChatId + " method=" + mapping.forwardMethod);
                        if (callback != null) callback.onQueued();
                    } catch (Throwable error) {
                        Log.e(TAG, "FORWARD invocation failed account=" + accountId + " destination="
                                + destinationChatId + " source=" + (source == null ? 0L : source.getSourceChatId())
                                + " message=" + (source == null ? 0 : source.getMessageId()), unwrap(error));
                        updateRuntimeStatus("Forward request failed: " + unwrap(error).getClass().getSimpleName()
                                + (unwrap(error).getMessage() == null ? "" : ": " + unwrap(error).getMessage()));
                        if (callback != null) callback.onFailure(unwrap(error));
                    }
                }
            }, callback, "Forward");
        }

        private static boolean isTelegramWeb1344(RuntimeProfile mapping) {
            return mapping != null && "e07".equals(mapping.messageObjectClass)
                    && "j3a".equals(mapping.sendHelperClass) && "h3a".equals(mapping.sendParamsClass);
        }

        /**
         * Telegram Web 13.4.4 protected-content COPY adapter. Rebuild a plain outgoing
         * message from the original protocol text/entities and optional WebPage, leaving
         * the source photo/document media out of SendMessageParams. The q0(SendMessageParams)
         * call is Telegram's normal new-message send pipeline, not native forwarding.
         */
        @SuppressWarnings("unchecked")
        private static boolean tryNativeWeb1344TextParamsCopy(Class<?> helperClass, Object nativeMessage,
                                                               long destinationChatId, int accountId,
                                                               RuntimeProfile mapping, ClassLoader loader)
                throws Exception {
            Field ownerField = findField(nativeMessage.getClass(), mapping.messageOwnerField);
            if (ownerField == null) return false;
            ownerField.setAccessible(true);
            Object owner = ownerField.get(nativeMessage);
            if (owner == null) return false;

            Field messageField = findField(owner.getClass(), "message");
            Field entitiesField = findField(owner.getClass(), "entities");
            Field mediaField = findField(owner.getClass(), "media");
            if (messageField == null || entitiesField == null) return false;
            messageField.setAccessible(true);
            entitiesField.setAccessible(true);
            String text = (String) messageField.get(owner);
            Object entitiesValue = entitiesField.get(owner);
            if (text == null || text.trim().isEmpty()) return false;
            ArrayList<?> entities = entitiesValue instanceof ArrayList
                    ? (ArrayList<?>) entitiesValue : new ArrayList<>();
            Object webPage = null;
            if (mediaField != null) {
                mediaField.setAccessible(true);
                Object media = mediaField.get(owner);
                if (media != null) {
                    Field webpageField = findField(media.getClass(), "webpage");
                    if (webpageField != null) {
                        webpageField.setAccessible(true);
                        webPage = webpageField.get(media);
                    }
                }
            }
            boolean forceWebPage = webPage != null;
            if (!forceWebPage) {
                for (Object entity : entities) {
                    if (entity == null) continue;
                    String entityName = entity.getClass().getName().toLowerCase(java.util.Locale.ROOT);
                    if (entityName.contains("messageentityurl")
                            || entityName.contains("messageentitytexturl")
                            || entityName.contains("messageentityemail")) {
                        forceWebPage = true;
                        break;
                    }
                }
            }

            Class<?> paramsClass = Class.forName(mapping.sendParamsClass, false, loader);
            Method factory = null;
            for (Method candidate : paramsClass.getDeclaredMethods()) {
                Class<?>[] p = candidate.getParameterTypes();
                if (!"b".equals(candidate.getName())
                        || !java.lang.reflect.Modifier.isStatic(candidate.getModifiers())
                        || !paramsClass.isAssignableFrom(candidate.getReturnType())
                        || p.length != 14 || p[0] != String.class || p[1] != long.class
                        || !p[2].getName().equals("e07") || !p[3].getName().equals("e07")
                        || !p[4].getName().equals("org.telegram.tgnet.TLRPC$WebPage")
                        || p[5] != boolean.class || p[6] != ArrayList.class
                        || !p[7].getName().equals("org.telegram.tgnet.TLRPC$ReplyMarkup")
                        || !p[8].getName().equals("java.util.HashMap") || p[9] != boolean.class
                        || p[10] != int.class || p[11] != int.class
                        || !p[12].getName().equals("a07") || p[13] != boolean.class) {
                    continue;
                }
                if (factory != null) throw new IllegalStateException("Ambiguous Web 13.4.4 SendMessageParams factory");
                factory = candidate;
            }
            if (factory == null) return false;
            factory.setAccessible(true);
            Object params = factory.invoke(null, text, destinationChatId,
                    null, null, webPage, forceWebPage, entities,
                    null, null, false, 0, 0, null, false);

            Object helper = helperClass.getMethod(mapping.sendHelperInstance, int.class)
                    .invoke(null, accountId);
            Method send = helperClass.getDeclaredMethod("q0", paramsClass);
            if (java.lang.reflect.Modifier.isStatic(send.getModifiers())) {
                throw new NoSuchMethodException("Web 13.4.4 q0(SendMessageParams) is not an instance method");
            }
            send.setAccessible(true);
            send.invoke(helper, params);
            return true;
        }

        private static boolean tryNativeTextCopy(Class<?> helperClass, Object nativeMessage,
                                                     CharSequence richText, long destinationChatId,
                                                     int accountId, RuntimeProfile mapping,
                                                     ClassLoader loader) throws Exception {
            if (richText == null || richText.length() == 0) return false;
            Class<?> accountClass = Class.forName(mapping.accountInstanceClass, false, loader);
            Object account = accountClass.getMethod(mapping.accountInstanceFactory, int.class)
                    .invoke(null, accountId);
            Method textCopy = helperClass.getDeclaredMethod(mapping.copyMethod, accountClass,
                    CharSequence.class, long.class, long.class, boolean.class, int.class, int.class);
            if (!java.lang.reflect.Modifier.isStatic(textCopy.getModifiers())) {
                throw new NoSuchMethodException("Telegram native text composer is not static: " + mapping.copyMethod);
            }
            textCopy.setAccessible(true);
            textCopy.invoke(null, account, richText, destinationChatId, 0L, false, 0, 0);
            return true;
        }

        private static CharSequence readNativeRichText(Object nativeMessage, RuntimeProfile mapping) {
            try {
                Field field = findField(nativeMessage.getClass(), mapping.messageTextField);
                if (field == null) return null;
                field.setAccessible(true);
                Object value = field.get(nativeMessage);
                return value instanceof CharSequence ? (CharSequence) value : null;
            } catch (Throwable ignored) { return null; }
        }

        private static boolean isWebPagePreview(Object nativeMessage, RuntimeProfile mapping) {
            try {
                Field ownerField = findField(nativeMessage.getClass(), mapping.messageOwnerField);
                if (ownerField == null) return false;
                ownerField.setAccessible(true);
                Object owner = ownerField.get(nativeMessage);
                if (owner == null) return false;
                Field mediaField = findField(owner.getClass(), "media");
                if (mediaField == null) return false;
                mediaField.setAccessible(true);
                Object media = mediaField.get(owner);
                if (media == null) return false;
                Field webpageField = findField(media.getClass(), "webpage");
                if (webpageField == null) return false;
                webpageField.setAccessible(true);
                return webpageField.get(media) != null;
            } catch (Throwable ignored) { return false; }
        }

        /** Returns true when the source TL_message carries formatting or link entities. */
        private static boolean hasNativeEntities(Object nativeMessage, RuntimeProfile mapping) {
            try {
                Field ownerField = findField(nativeMessage.getClass(), mapping.messageOwnerField);
                if (ownerField == null) return false;
                ownerField.setAccessible(true);
                Object owner = ownerField.get(nativeMessage);
                if (owner == null) return false;
                Field entitiesField = findField(owner.getClass(), "entities");
                if (entitiesField == null) return false;
                entitiesField.setAccessible(true);
                Object entities = entitiesField.get(owner);
                return entities instanceof List && !((List<?>) entities).isEmpty();
            } catch (Throwable ignored) { return false; }
        }

        /**
         * Uses Telegram's native MessageObject-to-new-message composer. Resolve the exact
         * profile-specific method by its DEX signature; 13.3.1 uses c0 while 13.4.x uses b0.
         * The method takes (MessageObject, long, long, long, options); the first long is
         * destination dialogId and the remaining two are zero for an immediate send.
         */
        private static boolean tryNativeMessageCopy(Class<?> helperClass, Object helper,
                                                     Object nativeMessage, long destinationChatId,
                                                     RuntimeProfile mapping, ClassLoader loader) throws Exception {
            Method copy = null;
            for (Method candidate : helperClass.getDeclaredMethods()) {
                Class<?>[] p = candidate.getParameterTypes();
                if (!mapping.copyMessageObjectMethod.equals(candidate.getName()) || p.length != 5
                        || java.lang.reflect.Modifier.isStatic(candidate.getModifiers())
                        || p[0] != nativeMessage.getClass()
                        || p[1] != long.class || p[2] != long.class || p[3] != long.class
                        || p[4].isPrimitive() || (mapping.copyAllViaNativeMessageComposer
                            && !p[4].getName().equals(mapping.forwardOptionsClass))) {
                    continue;
                }
                if (copy != null) {
                    throw new IllegalStateException("Ambiguous native MessageObject COPY composer");
                }
                copy = candidate;
            }
            if (copy == null) return false;
            copy.setAccessible(true);
            // The 13.4.x native b0 COPY composer forwards this options object into
            // p0(...) for special-media fallback. p0 calls options.c(), so null
            // breaks those COPY cases even though ordinary q0 SendMessageParams
            // paths may appear to work.
            Object options = defaultNativeSendOptions(mapping, loader);
            copy.invoke(helper, nativeMessage, destinationChatId, 0L, 0L, options);
            return true;
        }

        /**
         * Distinguishes an actual attached photo/document (including video documents)
         * from TL_messageMediaWebPage. The latter may itself contain a webpage photo and
         * must stay on Telegram's native webpage-preview composer path.
         */
        private static boolean isAttachmentMedia(Object nativeMessage, RuntimeProfile mapping) {
            try {
                Field ownerField = findField(nativeMessage.getClass(), mapping.messageOwnerField);
                if (ownerField == null) return false;
                ownerField.setAccessible(true);
                Object owner = ownerField.get(nativeMessage);
                if (owner == null) return false;
                Field mediaField = findField(owner.getClass(), "media");
                if (mediaField == null) return false;
                mediaField.setAccessible(true);
                Object media = mediaField.get(owner);
                if (media == null) return false;
                for (Class<?> type = media.getClass(); type != null && type != Object.class;
                     type = type.getSuperclass()) {
                    String name = type.getName().toLowerCase(java.util.Locale.ROOT);
                    if (name.contains("tl_messagemediawebpage")) return false;
                    if (name.contains("tl_messagemediaphoto")
                            || name.contains("tl_messagemediadocument")) return true;
                }
            } catch (Throwable error) {
                Log.w(TAG, "Could not classify COPY attachment media; retaining native composer", error);
            }
            return false;
        }

        private static boolean isTextOrWebPagePreview(Object nativeMessage, RuntimeProfile mapping) {
            try {
                Field ownerField = findField(nativeMessage.getClass(), mapping.messageOwnerField);
                if (ownerField == null) return false;
                ownerField.setAccessible(true);
                Object owner = ownerField.get(nativeMessage);
                if (owner == null) return false;
                Field mediaField = findField(owner.getClass(), "media");
                if (mediaField == null) return true;
                mediaField.setAccessible(true);
                Object media = mediaField.get(owner);
                if (media == null) return true;
                // Telegram's 13.3.1 generated type is TL_messageMediaWebPage. Keep
                // this explicit because R8 renames SendMessagesHelper/MessageObject but
                // leaves the generated TLRPC media type and its webpage field intact.
                for (Class<?> type = media.getClass(); type != null && type != Object.class;
                     type = type.getSuperclass()) {
                    String mediaName = type.getName().toLowerCase(java.util.Locale.ROOT);
                    // Telegram stores ordinary text messages with a non-null
                    // TL_messageMediaEmpty instance. Treating only null media as text
                    // sent these through b0(MessageObject, ...) instead of the native
                    // standalone Z(...) text composer on 13.4.3/13.4.4.
                    if (mediaName.contains("tl_messagemediaempty")
                            || mediaName.contains("tl_messagemediawebpage")
                            || mediaName.contains("webpage")) {
                        return true;
                    }
                    Field webpageField = findField(type, "webpage");
                    if (webpageField != null) {
                        webpageField.setAccessible(true);
                        return webpageField.get(media) != null;
                    }
                }
                return false;
            } catch (Throwable ignored) { return false; }
        }

        /** Finds the current R8-renamed SendMessageParams factory by its native input type. */
        private static boolean trySendParamsCopy(Class<?> helperClass, Object helper, Object nativeMessage,
                                                  long destinationChatId, long sourceDialogId) throws Exception {
            Class<?> messageClass = nativeMessage.getClass();
            Class<?> paramsClass = null;
            Method factory = null;
            for (Class<?> nested : helperClass.getDeclaredClasses()) {
                for (Method candidate : nested.getDeclaredMethods()) {
                    if (!java.lang.reflect.Modifier.isStatic(candidate.getModifiers())
                            || !"of".equals(candidate.getName()) || candidate.getParameterTypes().length != 1
                            || !candidate.getParameterTypes()[0].isAssignableFrom(messageClass)) continue;
                    if (factory != null) throw new IllegalStateException("Ambiguous native SendMessageParams factory");
                    factory = candidate;
                    paramsClass = nested;
                }
            }
            if (factory == null || paramsClass == null) return false;
            factory.setAccessible(true);
            Object params = factory.invoke(null, nativeMessage);
            Field peer = findField(paramsClass, "peer");
            if (peer != null && peer.getType() == long.class) {
                peer.setAccessible(true);
                peer.setLong(params, destinationChatId);
            } else {
                // Some builds rename the peer field. Only rewrite a unique long field
                // whose original value equals the source dialog; never guess among fields.
                Field candidate = null;
                for (Class<?> type = paramsClass; type != null && type != Object.class; type = type.getSuperclass()) {
                    for (Field field : type.getDeclaredFields()) {
                        if (field.getType() != long.class) continue;
                        field.setAccessible(true);
                        if (field.getLong(params) == sourceDialogId) {
                            if (candidate != null) throw new IllegalStateException("Ambiguous source dialog field in copy parameters");
                            candidate = field;
                        }
                    }
                }
                if (candidate == null) return false;
                candidate.setLong(params, destinationChatId);
            }
            Method send = null;
            for (Method candidate : helperClass.getMethods()) {
                if ("sendMessage".equals(candidate.getName())
                        && candidate.getParameterTypes().length == 1
                        && candidate.getParameterTypes()[0] == paramsClass) {
                    if (send != null) throw new IllegalStateException("Ambiguous native sendMessage(params) overload");
                    send = candidate;
                }
            }
            if (send == null) return false;
            send.setAccessible(true);
            send.invoke(helper, params);
            return true;
        }

        private static boolean tryLegacySendParamsCopy(Class<?> helperClass, Object helper,
                                                        Object nativeMessage, long destinationChatId) throws Exception {
            ClassLoader loader = nativeMessage.getClass().getClassLoader();
            Class<?> paramsClass = Class.forName("org.telegram.messenger.SendMessagesHelper$SendMessageParams", false, loader);
            Method factory = paramsClass.getMethod("of", nativeMessage.getClass());
            Object params = factory.invoke(null, nativeMessage);
            Field peer = findField(paramsClass, "peer");
            if (peer == null || peer.getType() != long.class) return false;
            peer.setAccessible(true);
            peer.setLong(params, destinationChatId);
            Method send = helperClass.getMethod("sendMessage", paramsClass);
            send.invoke(helper, params);
            return true;
        }

        private static Object defaultNativeSendOptions(RuntimeProfile mapping, ClassLoader loader)
                throws Exception {
            // copyAllViaNativeMessageComposer selects the COPY dispatch strategy; it does
            // not indicate whether p0/b0 requires its options argument. Telegram 13.4.3
            // uses b0 only for rich-text/webpage/media COPY, but that method can fall back
            // into p0(...), which dereferences the options object. The same non-null
            // profile-default object is required by native FORWARD on 13.4.x.
            // Keep the older 13.3.1 c0 profile unchanged until its options factory is audited.
            if (!mapping.currentR8 || !"b0".equals(mapping.copyMessageObjectMethod)) return null;
            Class<?> optionsClass = Class.forName(mapping.forwardOptionsClass, false, loader);
            Method factory = optionsClass.getMethod("a");
            if (!java.lang.reflect.Modifier.isStatic(factory.getModifiers())
                    || factory.getParameterTypes().length != 0
                    || !optionsClass.isAssignableFrom(factory.getReturnType())) {
                throw new NoSuchMethodException("Telegram 13.4 native default send-options factory is invalid: "
                        + optionsClass.getName() + ".a()");
            }
            Object options = factory.invoke(null);
            if (options == null || !optionsClass.isInstance(options)) {
                throw new IllegalStateException("Telegram 13.4 native default send-options factory returned null/wrong type");
            }
            return options;
        }

        private static Method currentForwardMethod(Class<?> helperClass,
                                                   RuntimeProfile mapping) throws NoSuchMethodException, ClassNotFoundException {
            ClassLoader loader = helperClass.getClassLoader();
            Class<?> forwardOptionsClass = Class.forName(mapping.forwardOptionsClass, false, loader);
            // The current R8 forward method has the verified 12-parameter signature:
            // ArrayList, dialogId, 3 flags, 2 ints, MessageObject, int, 2 longs,
            // then the profile-specific options descriptor (13.3.1 oj/kj; 13.4.x varies by target release).
            Class<?> messageClass = Class.forName(mapping.currentR8
                    ? (mapping.messageObjectClass.isEmpty()
                        ? (mapping.applicationClass.endsWith(".t0") ? "org.telegram.messenger.jj" : "org.telegram.messenger.fj")
                        : mapping.messageObjectClass)
                    : "org.telegram.messenger.MessageObject", false, loader);
            Method method = helperClass.getMethod(mapping.forwardMethod, ArrayList.class, long.class,
                    boolean.class, boolean.class, boolean.class, int.class, int.class,
                    messageClass, int.class, long.class, long.class, forwardOptionsClass);
            method.setAccessible(true);
            return method;
        }

        private static Method legacyForwardMethod(Class<?> helperClass, Class<?> messageClass) throws NoSuchMethodException {
            for (Method method : helperClass.getMethods()) {
                Class<?>[] p = method.getParameterTypes();
                if (!"sendMessage".equals(method.getName()) || p.length != 12) continue;
                if (p[0] == ArrayList.class && p[1] == long.class && p[2] == boolean.class
                        && p[3] == boolean.class && p[4] == boolean.class && p[5] == int.class
                        && p[6] == int.class && p[7].isAssignableFrom(messageClass)
                        && p[8] == int.class && p[9] == long.class && p[10] == long.class) {
                    method.setAccessible(true);
                    return method;
                }
            }
            throw new NoSuchMethodException("Legacy native SendMessagesHelper forward overload not found");
        }

        private static void dispatchOnMain(Runnable runnable, ResultCallback callback, String operation) {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                runnable.run();
            } else if (!MAIN.post(runnable)) {
                IllegalStateException rejected = new IllegalStateException(
                        "Telegram main-thread queue rejected the " + operation.toLowerCase(java.util.Locale.ROOT) + " request");
                updateRuntimeStatus(rejected.getMessage());
                if (callback != null) callback.onFailure(rejected);
            }
        }
    }

    private static Throwable unwrap(Throwable error) {
        return error instanceof InvocationTargetException && ((InvocationTargetException) error).getCause() != null
                ? ((InvocationTargetException) error).getCause() : error;
    }

    private static final class RuntimeProfile {
        final boolean currentR8;
        final String applicationClass, applicationContextField;
        final String notificationClass, delegateClass, notificationGetInstance, notificationAddObserver;
        final int eventId, maxAccounts;
        final String messageOwnerField, messageTextField, messageCanForwardMethod, dialogIdClass, dialogIdMethod;
        final String sendHelperClass, sendHelperInstance, forwardMethod, forwardOptionsClass, suggestionParamsClass;
        final String accountInstanceClass, accountInstanceFactory, copyMethod, sendParamsClass;
        final String messageObjectClass, copyMessageObjectMethod;
        final boolean copyAllViaNativeMessageComposer;

        RuntimeProfile(boolean currentR8, String applicationClass, String applicationContextField,
                       String notificationClass, String delegateClass, String notificationGetInstance,
                       String notificationAddObserver, int eventId, int maxAccounts,
                       String messageOwnerField, String messageTextField, String messageCanForwardMethod,
                       String dialogIdClass, String dialogIdMethod, String sendHelperClass,
                       String sendHelperInstance, String forwardMethod, String forwardOptionsClass,
                       String suggestionParamsClass, String accountInstanceClass, String accountInstanceFactory, String copyMethod,
                       String sendParamsClass) {
            this(currentR8, applicationClass, applicationContextField, notificationClass, delegateClass,
                    notificationGetInstance, notificationAddObserver, eventId, maxAccounts,
                    messageOwnerField, messageTextField, messageCanForwardMethod, dialogIdClass, dialogIdMethod,
                    sendHelperClass, sendHelperInstance, forwardMethod, forwardOptionsClass, suggestionParamsClass,
                    accountInstanceClass, accountInstanceFactory, copyMethod, sendParamsClass, "", "c0", false);
        }

        RuntimeProfile(boolean currentR8, String applicationClass, String applicationContextField,
                       String notificationClass, String delegateClass, String notificationGetInstance,
                       String notificationAddObserver, int eventId, int maxAccounts,
                       String messageOwnerField, String messageTextField, String messageCanForwardMethod,
                       String dialogIdClass, String dialogIdMethod, String sendHelperClass,
                       String sendHelperInstance, String forwardMethod, String forwardOptionsClass,
                       String suggestionParamsClass, String accountInstanceClass, String accountInstanceFactory, String copyMethod,
                       String sendParamsClass, String messageObjectClass, String copyMessageObjectMethod,
                       boolean copyAllViaNativeMessageComposer) {
            this.currentR8 = currentR8;
            this.applicationClass = applicationClass;
            this.applicationContextField = applicationContextField;
            this.notificationClass = notificationClass;
            this.delegateClass = delegateClass;
            this.notificationGetInstance = notificationGetInstance;
            this.notificationAddObserver = notificationAddObserver;
            this.eventId = eventId;
            this.maxAccounts = maxAccounts;
            this.messageOwnerField = messageOwnerField;
            this.messageTextField = messageTextField;
            this.messageCanForwardMethod = messageCanForwardMethod;
            this.dialogIdClass = dialogIdClass;
            this.dialogIdMethod = dialogIdMethod;
            this.sendHelperClass = sendHelperClass;
            this.sendHelperInstance = sendHelperInstance;
            this.forwardMethod = forwardMethod;
            this.forwardOptionsClass = forwardOptionsClass;
            this.suggestionParamsClass = suggestionParamsClass;
            this.accountInstanceClass = accountInstanceClass;
            this.accountInstanceFactory = accountInstanceFactory;
            this.copyMethod = copyMethod;
            this.sendParamsClass = sendParamsClass;
            this.messageObjectClass = messageObjectClass;
            this.copyMessageObjectMethod = copyMessageObjectMethod;
            this.copyAllViaNativeMessageComposer = copyAllViaNativeMessageComposer;
        }

        static RuntimeProfile forId(int id) {
            // 13.3.1 exact targets verified from Telegram 73461 and Web 73469 DEX:
            // Application context: t0.b / s0.b; NotificationCenter: ss in both APKs;
            // delegate: ns in both APKs; didReceivedNewMessages event ID: 1; ss.l0 (49) is unrelated.
            // MessageObject: jj / fj; selected account is
            // UserConfig y10.t0 / a20.t0. Native send helper is nz / pz.
            if (id == PROFILE_TELEGRAM_ANDROID_1331) return new RuntimeProfile(true,
                    "org.telegram.messenger.t0", "b", "org.telegram.messenger.ss",
                    "org.telegram.messenger.ns", "f", "b", 1, 4, "k", "v", "w",
                    "", "", "org.telegram.messenger.nz", "C", "q0", "org.telegram.messenger.oj", "",
                    "org.telegram.messenger.a", "a", "a0", null);
            if (id == PROFILE_TELEGRAM_WEB_1331) return new RuntimeProfile(true,
                    "org.telegram.messenger.s0", "b", "org.telegram.messenger.ss",
                    "org.telegram.messenger.ns", "f", "b", 1, 4, "k", "v", "w",
                    "", "", "org.telegram.messenger.pz", "C", "q0", "org.telegram.messenger.kj", "",
                    "org.telegram.messenger.a", "a", "a0", null);
            // Telegram 13.4.0 exact Android/Web DEX mappings (builds 73711/73719):
            // NotificationCenter he7/me7, delegate de7/ie7, getInstance=f, addObserver=b,
            // removeObserver=n, didReceivedNewMessages event=1. The update dispatcher posts
            // a four-slot Object[] with dialogId and the per-dialog message list first.
            // MessageObject=bw6/dw6. Native SendMessagesHelper binary names=ex9/dy9
            // (DEX descriptors Lex9;/Ldy9;), singleton=B(int),
            // forward=p0(...), options=ly6/oy6. COPY uses b0(MessageObject, dialogId, 0, 0,
            // native default options), which builds SendMessageParams and dispatches through q0(params);
            // its special-media fallback invokes p0 with drop-author=true, hide-caption=false, notify=true.
            // AccountInstance=h5/i5, factory=a(int).
            if (id == PROFILE_TELEGRAM_ANDROID_1340) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "he7", "de7", "f", "b", 1, 4,
                    "k", "v", "w", "", "", "ex9", "B", "p0", "ly6", "",
                    "h5", "a", "Z", null, "bw6", "b0", true);
            if (id == PROFILE_TELEGRAM_WEB_1340) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "me7", "ie7", "f", "b", 1, 4,
                    "k", "v", "w", "", "", "dy9", "B", "p0", "oy6", "",
                    "i5", "a", "Z", null, "dw6", "b0", true);
            // DEX class descriptors carry a leading L marker; Class.forName needs the
            // binary name between L and ;. These 13.4.1 helpers are default-package
            // classes, so use w0a/v1a, not Lw0a/Lv1a.
            if (id == PROFILE_TELEGRAM_ANDROID_1341) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "lh7", "hh7", "f", "a", 1, 4,
                    "k", "v", "w", "", "", "w0a", "B", "p0", "w07", "",
                    "h5", "a", "Z", "u0a", "my6", "b0", true);
            if (id == PROFILE_TELEGRAM_WEB_1341) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "qh7", "mh7", "f", "a", 1, 4,
                    "k", "v", "w", "", "", "v1a", "B", "p0", "y07", "",
                    "i5", "a", "Z", "t1a", "ny6", "b0", true);
            // Telegram 13.4.2 exact Android/Web 73941/73949 mappings:
            // NotificationCenter mi7/ri7, delegates ii7/ni7; getInstance=f,
            // addObserver=a, post=k, didReceivedNewMessages event=1.
            // MessageObject=jz6/lz6. SendMessagesHelper=z1a/y2a; singleton=B,
            // forward=p0, copy composer=b0, SendMessageParams enqueue=q0, text composer=Z.
            // Forward options=u17/x17. AccountInstance=h5/i5, factory=a.
            if (id == PROFILE_TELEGRAM_ANDROID_1342) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "mi7", "ii7", "f", "a", 1, 4,
                    "k", "v", "w", "", "", "z1a", "B", "p0", "u17", "",
                    "h5", "a", "Z", "x1a", "jz6", "b0", true);
            if (id == PROFILE_TELEGRAM_WEB_1342) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "ri7", "ni7", "f", "a", 1, 4,
                    "k", "v", "w", "", "", "y2a", "B", "p0", "x17", "",
                    "i5", "a", "Z", "w2a", "lz6", "b0", true);
            // Telegram 13.4.4 exact DEX profiles (Normal 74071 / Web 74079):
            // NotificationCenter=xi7/fj7, delegates=ti7/bj7; getInstance=f,
            // addObserver=a, didReceivedNewMessages event=1. MessageObject=zz6/e07;
            // SendMessagesHelper=j2a/j3a; singleton=B, forward=p0, copy=b0,
            // enqueue=q0, text composer=Z, options=k27/q27. AccountInstance=h5/i5.
            // Keep COPY's 13.4.3 split: plain text through Z; rich text/media through
            // b0 with Telegram's native default options and restricted-channel behavior.
            if (id == PROFILE_TELEGRAM_ANDROID_1344) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "xi7", "ti7", "f", "a", 1, 4,
                    "k", "v", "p5", "", "", "j2a", "B", "p0", "k27", "",
                    "h5", "a", "Z", "h2a", "zz6", "b0", false);
            if (id == PROFILE_TELEGRAM_WEB_1344) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "fj7", "bj7", "f", "a", 1, 4,
                    "k", "v", "p5", "", "", "j3a", "B", "p0", "q27", "",
                    "i5", "a", "Z", "h3a", "e07", "b0", false);
            // Telegram 13.4.3 exact DEX profiles (Android 74031 / Web 74039):
            // NotificationCenter xi7/fj7, delegates ti7/bj7; getInstance=f,
            // addObserver=a, post=k, event=didReceivedNewMessages (1).
            // MessageObject=yz6/d07; SendMessagesHelper=j2a/j3a; singleton=B,
            // native forward=p0, native copy composer=b0, enqueue=q0; options=j27/p27.
            // AccountInstance=h5/i5; static factory=a; text composer=Z.
            // Plain text uses Z (the same composer called by Telegram UI); b0 is
            // retained for webpage/entity-rich messages and media, where it builds
            // the native SendMessageParams and preserves Telegram's media handling.
            if (id == PROFILE_TELEGRAM_ANDROID_1343) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "xi7", "ti7", "f", "a", 1, 4,
                    "k", "v", "w", "", "", "j2a", "B", "p0", "j27", "",
                    "h5", "a", "Z", "h2a", "yz6", "b0", false);
            if (id == PROFILE_TELEGRAM_WEB_1343) return new RuntimeProfile(true,
                    "org.telegram.messenger.a", "b", "fj7", "bj7", "f", "a", 1, 4,
                    "k", "v", "w", "", "", "j3a", "B", "p0", "p27", "",
                    "i5", "a", "Z", "h3a", "d07", "b0", false);
            return new RuntimeProfile(false,
                    "org.telegram.messenger.ApplicationLoader", "applicationContext",
                    "org.telegram.messenger.NotificationCenter",
                    "org.telegram.messenger.NotificationCenter$NotificationCenterDelegate",
                    "getInstance", "addObserver", 1, 4, "messageOwner", "messageText", "canForwardMessage",
                    "org.telegram.messenger.DialogObject", "isEncryptedDialog",
                    "org.telegram.messenger.SendMessagesHelper", "getInstance", "sendMessage", "", "",
                    "", "", "", "org.telegram.messenger.SendMessagesHelper$SendMessageParams");
        }
    }
}
