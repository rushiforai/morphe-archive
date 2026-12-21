package io.github.wunderwungiel.patches.eduvulcan.runtime;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException.Reason;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/** Answers the app's Messages operations from the web. */
public final class MessagesClient implements MessagesBackend {
    private static final String FIRST_PAGE = "-2147483648";
    private static final int MAX_BATCH = 50;
    /** Leaves a few seconds before the app's request times out, so that a large folder can be answered in parts. */
    private static final long SYNC_NS = TimeUnit.SECONDS.toNanos(14);

    public interface Host {
        /** The registered accounts as stored right now. */
        List<MailboxBinding> accounts() throws Exception;
        WebSession open(MailboxBinding binding) throws Exception;
        /** The messages that the app has stored for this mailbox, by key. */
        Map<String, FolderSync.Stored> stored(MailboxBinding binding) throws Exception;
        void loginNeeded(String account);
    }

    private interface Work {
        JsonElement run(MailboxBinding binding, WebSession session) throws Exception;
    }

    private static final class Entry {
        final MailboxBinding binding;
        final WebSession session;

        Entry(MailboxBinding binding, WebSession session) {
            this.binding = binding;
            this.session = session;
        }
    }

    private final Host host;
    private final SendReconciliation reconciliation;
    private final Map<String, Entry> sessions = new HashMap<>();
    /** Where the last sync of a large folder ended. Losing it only starts a new pass. */
    private final Map<String, Long> resume = new ConcurrentHashMap<>();
    /** Messages of each folder whose requests failed in the last syncs. */
    private final Map<String, Set<String>> failing = new ConcurrentHashMap<>();

    public MessagesClient(Host host, SendReconciliation reconciliation) {
        this.host = host;
        this.reconciliation = reconciliation;
    }

    @Override public JsonElement handle(Call call) throws Exception {
        switch (call.operation) {
            case RECEIVED: return sync(call, WebFolder.RECEIVED);
            case SENT: return sync(call, WebFolder.SENT);
            case DELETED: return sync(call, WebFolder.DELETED);
            case CONTACTS:
                return inSession(call.query.get("box"), call.query.get("pupilId"),
                    (binding, session) -> ContactsMapper.addressBook(session, binding.box));
            case SEND: return send(payload(call).getAsJsonObject(), call.started);
            default: return change(call);
        }
    }

    private JsonElement sync(Call call, WebFolder folder) throws Exception {
        long deadline = System.nanoTime() + SYNC_NS;
        return inSession(call.query.get("box"), call.query.get("pupilId"), (binding, session) -> {
            // One answer covers the whole folder, so the app's request for a next page has nothing to add.
            if (!FIRST_PAGE.equals(call.query.get("lastId"))) return new JsonArray();
            String place = binding.box + "/" + folder;
            FolderSync.Result result = FolderSync.run(new Source(session, folder, binding.box), folder.number, host.stored(binding),
                System::nanoTime, deadline, resume.getOrDefault(place, 0L),
                failing.computeIfAbsent(place, key -> ConcurrentHashMap.newKeySet()));
            resume.put(place, result.resume);
            return result.messages;
        });
    }

    private JsonElement send(JsonObject message, long started) throws Exception {
        String box = MessageMapper.text(message, "Owner");
        return inSession(box, null, (binding, session) -> new MessageSender(reconciliation, session, binding,
            () -> binding.equals(MailboxBinding.find(host.accounts(), box, null))).send(message, started));
    }

    /** Read, trash, delete, importance and withdrawal. */
    private JsonElement change(Call call) throws Exception {
        JsonElement payload = payload(call);
        List<JsonObject> items = new ArrayList<>();
        if (payload.isJsonArray()) for (JsonElement item : payload.getAsJsonArray()) items.add(item.getAsJsonObject());
        else items.add(payload.getAsJsonObject());
        if (items.isEmpty() || items.size() > MAX_BATCH) throw new SessionException(Reason.UNAVAILABLE);
        if (call.operation != MessagesProtocol.Operation.STATUSES && items.size() != 1) throw new UnsupportedOperationException();
        JsonObject first = items.get(0);
        String box = MessageMapper.text(first, "BoxKey");
        List<String> keys = new ArrayList<>();
        for (JsonObject item : items) {
            if (!box.equals(MessageMapper.text(item, "BoxKey"))) throw new SessionException(Reason.IDENTITY);
            String key = MessageMapper.text(item, "MessageKey");
            if (key.isEmpty() || keys.contains(key)) throw new SessionException(Reason.UNAVAILABLE);
            keys.add(key);
        }
        // Only withdrawal carries a pupil ID, and the app omits it for an account without a positive one.
        JsonElement pupil = first.get("PupilId");
        return inSession(box, pupil == null || pupil.isJsonNull() ? null : pupil.getAsString(), (binding, session) -> {
            switch (call.operation) {
                case STATUS:
                    if (first.get("Status").getAsInt() != 1) throw new UnsupportedOperationException();
                    MessageActions.markRead(session, box, keys.get(0));
                    return JsonNull.INSTANCE;
                case IMPORTANCE:
                    MessageActions.setImportance(session, box, keys.get(0), first.get("Importance").getAsBoolean());
                    return JsonNull.INSTANCE;
                case STATUSES:
                    MessageActions.remove(session, box, items, keys);
                    return JsonNull.INSTANCE;
                case WITHDRAW:
                    MessageActions.withdraw(session, box, keys.get(0));
                    // The app updates its own message only if it receives true.
                    return new JsonPrimitive(true);
                default: throw new UnsupportedOperationException();
            }
        });
    }

    /** The app wraps every request body in a signed envelope with its own metadata. Only the payload matters here. */
    private static JsonElement payload(Call call) throws SessionException {
        if (call.body == null) throw new SessionException(Reason.UNAVAILABLE);
        JsonElement envelope = call.body.isJsonObject() ? call.body.getAsJsonObject().get("Envelope") : null;
        return envelope == null ? call.body : envelope;
    }

    /** Runs the work for the one account with this mailbox. Its answer is dropped if that account was removed or changed meanwhile. */
    private JsonElement inSession(String box, String pupil, Work work) throws Exception {
        MailboxBinding binding = binding(box, pupil);
        try {
            JsonElement answer = work.run(binding, session(binding));
            if (!binding.equals(binding(box, pupil))) throw new SessionException(Reason.CLOSED);
            return answer;
        } catch (SessionException ex) {
            if (ex.reason == Reason.LOGIN_NEEDED) host.loginNeeded(binding.account);
            throw ex;
        }
    }

    private MailboxBinding binding(String box, String pupil) throws Exception {
        MailboxBinding binding = MailboxBinding.find(host.accounts(), box, pupil);
        if (binding == null) throw new SessionException(Reason.IDENTITY);
        return binding;
    }

    private synchronized WebSession session(MailboxBinding binding) throws Exception {
        Entry entry = sessions.get(binding.account);
        if (entry == null || !entry.binding.equals(binding)) {
            forget(binding.account);
            entry = new Entry(binding, host.open(binding));
            sessions.put(binding.account, entry);
        }
        return entry.session;
    }

    /** Ends the account's session. Its running requests fail. */
    public synchronized void forget(String account) {
        Entry entry = sessions.remove(account);
        if (entry != null) entry.session.close();
    }

    /** Account removal or a changed mailbox invalidates the session even while a worker is using it. */
    public synchronized void retain(List<MailboxBinding> accounts) {
        Iterator<Entry> iterator = sessions.values().iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next();
            if (!accounts.contains(entry.binding)) {
                entry.session.close();
                iterator.remove();
            }
        }
    }

    private static final class Source implements FolderSync.Source {
        private final WebSession session;
        private final WebFolder folder;
        private final String box;

        Source(WebSession session, WebFolder folder, String box) {
            this.session = session;
            this.folder = folder;
            this.box = box;
        }

        @Override public JsonArray page(long cursor, int size) throws Exception {
            return folder.page(session, box, cursor, size);
        }

        @Override public JsonObject message(JsonObject row) throws Exception {
            String key = "?apiGlobalKey=" + PortalSite.encode(MessageMapper.text(row, "apiGlobalKey"));
            // Reading the details does not mark a message as read.
            JsonObject details = session.get("api/WiadomoscSzczegoly" + key).getAsJsonObject();
            switch (folder) {
                case RECEIVED:
                    JsonObject reply = MessageMapper.flag(row, "wycofana") ? null :
                        session.get("api/WiadomoscOdpowiedzPrzekaz" + key).getAsJsonObject();
                    return MessageMapper.received(row, details, box, reply);
                case SENT: return MessageMapper.sent(row, details, session.get("api/WiadomoscOdbiorcy" + key).getAsJsonArray(), box);
                default: return MessageMapper.deleted(row, details, box);
            }
        }
    }
}
