package oto.lastfm;

import java.io.IOException;
import java.util.Objects;

public final class DeliveryQueue {
    public enum Result { SENT, DISCARDED, RETRY, REAUTHENTICATE }

    public static final class Entry {
        public final String id;
        public final String account;
        public final Listening.Play play;

        public Entry(String id, String account, Listening.Play play) {
            this.id = id;
            this.account = account;
            this.play = play;
        }
    }

    public interface Store {
        Entry first(String account);
        void remove(String id);
    }

    public interface Sender {
        Result send(Listening.Play play) throws IOException;
    }

    private final Store store;

    public DeliveryQueue(Store store) {
        this.store = store;
    }

    public Result sendFirst(String account, Sender sender) {
        Entry entry = store.first(account);
        if (entry == null) return Result.SENT;
        return send(account, entry, sender);
    }

    Result send(String account, Entry entry, Sender sender) {
        if (!Objects.equals(account, entry.account)) throw new IllegalStateException("Outbox account mismatch");
        Result result;
        try {
            result = sender.send(entry.play);
        } catch (IOException ignored) {
            return Result.RETRY;
        }
        if (result == Result.SENT || result == Result.DISCARDED) store.remove(entry.id);
        return result;
    }
}
