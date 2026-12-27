package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException.Reason;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import org.jsoup.Jsoup;

/** Sends one composer submission through the mailbox's own web session. */
public final class MessageSender {
    private final SendReconciliation reconciliation;
    private final WebSession session;
    private final MailboxBinding binding;
    private final Identity identity;

    public interface Identity {
        boolean current() throws Exception;
    }

    public MessageSender(SendReconciliation reconciliation, WebSession session, MailboxBinding binding, Identity identity) {
        this.reconciliation = reconciliation;
        this.session = session;
        this.binding = binding;
        this.identity = identity;
    }

    /** @param started when the app's request began */
    public JsonObject send(JsonObject message, long started) throws Exception {
        synchronized (reconciliation) {
            checkIdentity();
            JsonObject payload = payload(message);
            String globalKey = MessageMapper.text(payload, "globalKey");
            String fingerprint = reconciliation.fingerprint(binding, payload);
            SendReconciliation.Attempt attempt = reconciliation.previous(fingerprint, globalKey);
            if (attempt != null) {
                JsonObject row = sent(attempt, MessageMapper.text(payload, "tytul"));
                if (row != null) return confirm(attempt, row, payload, started);
                // A confirmed message that has left Sent was removed by the owner, who now sends it anew.
                boolean removed = attempt.confirmedAt != 0 || removed(attempt, payload);
                if (!removed || attempt.globalKey.equals(globalKey)) throw new SessionException(Reason.UNAVAILABLE);
            }
            authorize(payload);
            JsonArray before = WebFolder.SENT.page(session, binding.box, 0, WebFolder.PAGE);
            checkIdentity();
            attempt = reconciliation.start(fingerprint, globalKey, before.size() == 0 ? 0 : id(before.get(0)));
            try {
                session.write("POST", payload.has("odpowiedziana") ? "api/WiadomoscOdpowiedzPrzekaz" : "api/WiadomoscNowa", payload);
            } catch (Exception ex) {
                if (ex instanceof SessionException && ((SessionException) ex).unprocessed) {
                    reconciliation.abandon(attempt);
                    throw ex;
                }
                // The server might have committed the message. Only a read can establish that outcome.
                checkIdentity();
            }
            JsonObject row = sent(attempt, MessageMapper.text(payload, "tytul"));
            if (row == null) throw new SessionException(Reason.UNAVAILABLE);
            return confirm(attempt, row, payload, started);
        }
    }

    private JsonObject payload(JsonObject message) throws Exception {
        String globalKey = uuid(MessageMapper.text(message, "GlobalKey"));
        uuid(MessageMapper.text(message, "Id"));
        String thread = uuid(MessageMapper.text(message, "ThreadKey"));
        String subject = MessageMapper.text(message, "Subject");
        String content = MessageMapper.text(message, "Content");
        if (!binding.box.equals(MessageMapper.text(message, "Owner")) || !binding.box.equals(contact(message.getAsJsonObject("Sender"), binding.box)))
            throw new SessionException(Reason.IDENTITY);
        if (message.get("Folder").getAsInt() != 2 || message.getAsJsonArray("Attachments").size() != 0 || subject.trim().isEmpty() || content.trim().isEmpty())
            throw new SessionException(Reason.UNAVAILABLE);
        Set<String> recipientKeys = new TreeSet<>();
        for (JsonElement value : message.getAsJsonArray("Receiver")) {
            if (!recipientKeys.add(contact(value.getAsJsonObject(), binding.box))) throw new SessionException(Reason.IDENTITY);
        }
        if (recipientKeys.isEmpty()) throw new SessionException(Reason.IDENTITY);
        JsonObject payload = new JsonObject();
        payload.addProperty("globalKey", globalKey);
        payload.addProperty("watekGlobalKey", thread);
        payload.addProperty("nadawcaSkrzynkaGlobalKey", binding.box);
        JsonArray recipients = new JsonArray();
        for (String key : recipientKeys) recipients.add(key);
        payload.add("adresaciSkrzynkiGlobalKeys", recipients);
        payload.addProperty("tytul", subject);
        payload.addProperty("tresc", html(content));
        payload.add("zalaczniki", new JsonArray());
        if (!thread.equals(globalKey)) payload.addProperty("odpowiedziana", thread);
        return payload;
    }

    /** Verify recipients and obtain the real reply thread before the first POST. A recorded attempt only needs reads of Sent. */
    private void authorize(JsonObject payload) throws Exception {
        Set<String> recipientKeys = new TreeSet<>();
        for (JsonElement key : payload.getAsJsonArray("adresaciSkrzynkiGlobalKeys")) recipientKeys.add(key.getAsString());
        if (!payload.has("odpowiedziana")) {
            JsonArray contacts = ContactsMapper.addressBook(session, binding.box);
            Set<String> allowed = new TreeSet<>();
            for (JsonElement item : contacts) allowed.add(MessageMapper.text(item.getAsJsonObject(), "GlobalKey"));
            if (!allowed.containsAll(recipientKeys)) throw new SessionException(Reason.IDENTITY);
        } else {
            // ThreadKey in a stored received message is its inbox row key. This uniquely locates the reply target,
            // even when different messages from the same conversation share a web thread identifier.
            String target = MessageMapper.text(payload, "odpowiedziana");
            JsonObject row = WebFolder.RECEIVED.find(session, binding.box, target);
            if (row == null || MessageMapper.flag(row, "wycofana")) throw new SessionException(Reason.UNAVAILABLE);
            JsonObject context = context(row);
            String sender = MessageMapper.text(context, "nadawcaSkrzynkaGlobalKey");
            if (recipientKeys.size() != 1 || !recipientKeys.contains(sender)) throw new SessionException(Reason.IDENTITY);
            payload.addProperty("watekGlobalKey", uuid(MessageMapper.text(context, "apiGlobalKey")));
        }
    }

    private JsonObject context(JsonObject row) throws Exception {
        JsonObject context = session.get("api/WiadomoscOdpowiedzPrzekaz?apiGlobalKey=" + PortalSite.encode(MessageMapper.text(row, "apiGlobalKey"))).getAsJsonObject();
        if (!row.get("id").equals(context.get("id")) || !binding.box.equals(MessageMapper.text(context, "uzytkownikSkrzynkaGlobalKey")))
            throw new SessionException(Reason.IDENTITY);
        return context;
    }

    private JsonObject confirm(SendReconciliation.Attempt attempt, JsonObject row, JsonObject payload, long started) throws Exception {
        JsonObject result = answer(row, payload);
        reconciliation.confirmed(attempt, started);
        return result;
    }

    /** The Sent list exposes mailbox-row keys. Its reply context exposes the underlying message key. */
    private JsonObject sent(SendReconciliation.Attempt attempt, String subject) throws Exception {
        return newer(WebFolder.SENT, attempt, subject, row -> {
            // A withdrawn message has no reply context.
            if (MessageMapper.flag(row, "wycofana")) return false;
            if (attempt.globalKey.equals(MessageMapper.text(row, "apiGlobalKey"))) return true;
            JsonObject context = context(row);
            return binding.box.equals(MessageMapper.text(context, "nadawcaSkrzynkaGlobalKey")) && attempt.globalKey.equals(MessageMapper.text(context, "apiGlobalKey"));
        });
    }

    /**
     * Whether the owner has withdrawn the attempted message or moved it to the trash. Neither place reveals its
     * underlying key, so the subject, the text and the position after the attempt identify it.
     */
    private boolean removed(SendReconciliation.Attempt attempt, JsonObject payload) throws Exception {
        String subject = MessageMapper.text(payload, "tytul");
        String text = plain(MessageMapper.text(payload, "tresc"));
        return newer(WebFolder.SENT, attempt, subject, row -> MessageMapper.flag(row, "wycofana") && sameText(row, text, false)) != null ||
            newer(WebFolder.DELETED, attempt, subject, row -> sameText(row, text, true)) != null;
    }

    private boolean sameText(JsonObject row, String text, boolean checkSender) throws Exception {
        JsonObject details = session.get("api/WiadomoscSzczegoly?apiGlobalKey=" + PortalSite.encode(MessageMapper.text(row, "apiGlobalKey"))).getAsJsonObject();
        // The trash also holds received messages.
        if (checkSender && !MessageMapper.text(row, "skrzynka").equals(MessageMapper.text(details, "nadawca"))) return false;
        JsonElement body = details.get("tresc");
        // The portal may hide the text of a withdrawn message.
        if (body == null || body.isJsonNull() || body.getAsString().isEmpty()) return MessageMapper.flag(row, "wycofana");
        return text.equals(plain(body.getAsString()));
    }

    private static String plain(String html) {
        return Jsoup.parse(html).text();
    }

    private interface Match {
        boolean test(JsonObject row) throws Exception;
    }

    /** @return the newest matching row with this subject that appeared after the attempt, or null */
    @Nullable
    private JsonObject newer(WebFolder folder, SendReconciliation.Attempt attempt, String subject, Match match) throws Exception {
        long cursor = 0;
        for (int page = 0; page < WebFolder.MAX_PAGES; page++) {
            JsonArray rows = folder.page(session, binding.box, cursor, WebFolder.PAGE);
            for (JsonElement item : rows) {
                JsonObject row = item.getAsJsonObject();
                if (id(row) <= attempt.after) return null;
                if (id(row) == cursor || !subject.equals(MessageMapper.text(row, "temat"))) continue;
                if (match.test(row)) return row;
            }
            if (rows.size() < WebFolder.PAGE) break;
            long next = id(rows.get(rows.size() - 1));
            if (next <= 0 || next == cursor) throw new SessionException(Reason.UNAVAILABLE);
            cursor = next;
        }
        return null;
    }

    private static long id(JsonElement row) {
        return row.getAsJsonObject().get("id").getAsLong();
    }

    private JsonObject answer(JsonObject row, JsonObject payload) throws Exception {
        String query = "?apiGlobalKey=" + PortalSite.encode(MessageMapper.text(row, "apiGlobalKey"));
        JsonObject details = session.get("api/WiadomoscSzczegoly" + query).getAsJsonObject();
        JsonArray readers = session.get("api/WiadomoscOdbiorcy" + query).getAsJsonArray();
        if (!MessageMapper.text(payload, "tytul").equals(MessageMapper.text(details, "temat")) ||
            readers.size() != payload.getAsJsonArray("adresaciSkrzynkiGlobalKeys").size()) throw new SessionException(Reason.UNAVAILABLE);
        JsonObject answer = MessageMapper.sent(row, details, readers, binding.box);
        checkIdentity();
        return answer;
    }

    private void checkIdentity() throws Exception {
        if (!identity.current()) throw new SessionException(Reason.CLOSED);
    }

    private static String contact(JsonObject contact, String box) throws Exception {
        String key = MessageMapper.text(contact, "GlobalKey");
        String id = MessageMapper.text(contact, "Id");
        // ContactsSyncWorker stores Id as owner-GlobalKey, while fresh and reply contacts can still use GlobalKey.
        if (key.isEmpty() || !(key.equals(id) || (box + "-" + key).equals(id))) throw new SessionException(Reason.IDENTITY);
        JsonElement owner = contact.get("Owner");
        if (owner != null && !owner.isJsonNull() && !box.equals(MessageMapper.text(contact, "Owner"))) throw new SessionException(Reason.IDENTITY);
        return key;
    }

    private static String uuid(String value) {
        if (!UUID.fromString(value).toString().equalsIgnoreCase(value)) throw new IllegalStateException("Invalid message key");
        return value;
    }

    private static String html(String content) {
        return content.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\r\n", "\n").replace("\r", "\n").replace("\n", "<br>");
    }
}
