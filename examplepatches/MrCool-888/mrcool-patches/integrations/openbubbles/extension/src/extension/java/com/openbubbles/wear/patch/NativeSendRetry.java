package com.openbubbles.wear.patch;

import android.util.Log;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import com.localob.messaging.backend.AppContext;
import com.localob.messaging.backend.db.Database;
import com.localob.messaging.backend.db.Message;
import com.localob.messaging.backend.db.Message_;
import com.localob.messaging.backend.db.Registries;
import com.localob.messaging.backend.rust.MessageInst;
import com.localob.messaging.backend.rust.MessageType;
import com.localob.messaging.backend.rust.NormalMessage;
import com.localob.messaging.backend.rust.PushChatMessage;
import com.localob.messaging.backend.rust.RustBridgeException;
import com.localob.messaging.backend.rust.Rust_bridge_androidKt;
import com.localob.messaging.backend.rust.SharedPushStateHandle;
import com.openbubbles.wear.bridge.EmbeddedRuntime;
import com.openbubbles.wear.bridge.NativeSendTimeoutKt;
import io.objectbox.query.Query;
import io.objectbox.query.QueryBuilder;
import java.util.Locale;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

public final class NativeSendRetry {
    private NativeSendRetry() {}

    private static final class ActiveRetries {
        static final SnapshotStateMap<String, String> byMessage = SnapshotStateKt.mutableStateMapOf();
    }

    public static Object sendMessage(SharedPushStateHandle session, MessageInst message, Message outgoing,
                                     Continuation<? super Boolean> continuation) throws RustBridgeException {
        if (!(message.getMessage() instanceof PushChatMessage.Message)) {
            return Rust_bridge_androidKt.sendMessage(session, message, continuation);
        }
        NormalMessage content = ((PushChatMessage.Message) message.getMessage()).getV1();
        if (!(content.getService() instanceof MessageType.IMessage) || content.getScheduled() != null) {
            return Rust_bridge_androidKt.sendMessage(session, message, continuation);
        }
        String guid = message.getId();
        return NativeSendTimeoutKt.retryNativeSendTimeout(
                next -> Rust_bridge_androidKt.sendMessage(session, message, next),
                () -> {
                    if (!retryEnabled()) return null;
                    MessageInst replacement = prepareReplacement(message, outgoing);
                    return replacement == null ? null
                            : next -> Rust_bridge_androidKt.sendMessage(session, replacement, next);
                },
                error -> isNativeTimeout(error) && retryEnabled(),
                retrying -> {
                    setRetrying(guid, retrying);
                    return Unit.INSTANCE;
                }, continuation);
    }

    private static MessageInst prepareReplacement(MessageInst original, Message outgoing) {
        String oldGuid = original.getId();
        MessageInst replacement;
        try {
            replacement = Rust_bridge_androidKt.newMsg(
                    original.getConversation(), original.getSender(), original.getMessage());
            replacement.setId(replacement.getId().toUpperCase(Locale.ROOT));
            replacement.setTarget(original.getTarget());
            if (!replacePendingMessage(outgoing, oldGuid, replacement.getId())) return null;
        } catch (Exception error) {
            Log.w("OpenBubblesWear", "Could not prepare a new message for timeout retry");
            return null;
        }

        // The native sender finishes delivery bookkeeping on this same live entity.
        outgoing.setGuid(replacement.getId());
        try {
            Registries.INSTANCE.getMessages().invalidate(oldGuid);
            Registries.INSTANCE.getMessages().put(replacement.getId(), outgoing);
        } catch (RuntimeException error) {
            Log.w("OpenBubblesWear", "Could not refresh the replacement message in memory");
        }
        return replacement;
    }

    private static boolean replacePendingMessage(Message outgoing, String oldGuid, String newGuid) throws Exception {
        if (!oldGuid.equals(outgoing.getGuid()) || oldGuid.equals(newGuid)) return false;
        return Database.INSTANCE.getStore().callInTx(() -> {
            Message current = pendingMessage(oldGuid);
            if (current == null || current.getId() != outgoing.getId()) return false;
            // Replace the old GUID in one write, retaining the bubble's position and attachments.
            current.setGuid(newGuid);
            Database.INSTANCE.getMessages().put(current);
            return true;
        });
    }

    static boolean isNativeTimeout(Exception error) {
        return error instanceof RustBridgeException.Other
                && "Send timeout; try again".equals(((RustBridgeException.Other) error).getV1());
    }

    private static boolean retryEnabled() {
        try {
            return PatchSettings.isSendRetryEnabled(AppContext.INSTANCE.getContext());
        } catch (RuntimeException error) {
            Log.w("OpenBubblesWear", "Could not read the send retry setting");
            return false;
        }
    }

    public static String sendingLabel(com.localob.messaging.backend.domain.Message message) {
        return isRetrying(message.getGuid()) ? "Retrying" : "Sending\u2026";
    }

    static boolean isRetrying(String guid) {
        return guid != null && ActiveRetries.byMessage.containsKey(guid);
    }

    private static void setRetrying(String guid, boolean retrying) {
        try {
            String chatGuid;
            if (retrying) {
                Message message = pendingMessage(guid);
                if (message == null) return;
                chatGuid = message.getChatGuid();
                ActiveRetries.byMessage.put(guid, chatGuid);
            } else {
                chatGuid = ActiveRetries.byMessage.remove(guid);
            }
            if (chatGuid != null) EmbeddedRuntime.onRetryStatusChanged(chatGuid, retrying);
        } catch (RuntimeException error) {
            Log.w("OpenBubblesWear", "Could not update retry status");
        }
    }

    private static Message pendingMessage(String guid) {
        try (Query<Message> query = Database.INSTANCE.getMessages().query()
                .equal(Message_.guid, guid, QueryBuilder.StringOrder.CASE_SENSITIVE).build()) {
            Message message = query.findUnique();
            if (message != null && message.getDateDeleted() == null
                    && message.getDateDelivered() == null && message.getDateRead() == null
                    && !Boolean.TRUE.equals(message.isDelivered())
                    && message.getSendingServiceId() != null && message.getErrorMessage() == null) return message;
        } catch (RuntimeException error) {
            Log.w("OpenBubblesWear", "Could not verify pending message for timeout retry");
        }
        return null;
    }
}
