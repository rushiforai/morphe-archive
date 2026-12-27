package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/** A durable receipt for an attempted submission. Only hashes, submission IDs and times are stored. */
public final class SendReconciliation {
    private static final long DUPLICATE_MS = TimeUnit.MINUTES.toMillis(2);
    /** The app shows a failure after 20 s. A send confirmed later than this was probably never reported to it. */
    private static final long REPORTED_MS = TimeUnit.SECONDS.toMillis(19);
    /** How long an identical message counts as the retry of such a send. Later ones are meant as new messages. */
    private static final long LATE_MS = TimeUnit.MINUTES.toMillis(10);

    public interface Store {
        @Nullable
        String load(String key);
        void save(String key, String value);
        void remove(String key);
    }

    static final class Attempt {
        final String key;
        final String globalKey;
        final long confirmedAt;
        /** Confirmed, but too late for the app. */
        final boolean late;
        /** The newest Sent row before the submission, which can only appear above it. */
        final long after;

        Attempt(String key, String globalKey, long confirmedAt, boolean late, long after) {
            this.key = key;
            this.globalKey = globalKey;
            this.confirmedAt = confirmedAt;
            this.late = late;
            this.after = after;
        }
    }

    private final Store store;
    private final LongSupplier clock;

    public SendReconciliation(Store store, LongSupplier clock) {
        this.store = store;
        this.clock = clock;
    }

    /** The app generates new IDs on a retry. The mailbox, recipients, subject, body and reply target identify it. */
    String fingerprint(MailboxBinding binding, JsonObject payload) throws Exception {
        JsonObject identity = payload.deepCopy();
        identity.remove("globalKey");
        if (!identity.has("odpowiedziana")) identity.remove("watekGlobalKey");
        identity.addProperty("account", binding.account);
        identity.addProperty("tenant", binding.tenant);
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(identity.toString().getBytes(StandardCharsets.UTF_8));
        StringBuilder key = new StringBuilder();
        for (byte value : digest) key.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        return key.toString();
    }

    @Nullable
    Attempt previous(String key, String globalKey) {
        String exact = store.load("id." + globalKey);
        if (exact != null) {
            JsonObject receipt = JsonParser.parseString(exact).getAsJsonObject();
            if (!key.equals(MessageMapper.text(receipt, "fingerprint"))) throw new IllegalStateException("Submission identity changed");
            return attempt(key, receipt);
        }
        String value = store.load(key);
        if (value == null) return null;
        JsonObject row = JsonParser.parseString(value).getAsJsonObject();
        Attempt previous = attempt(key, row);
        // Pending attempts never expire. Identical confirmed messages can be sent again after the duplicate-tap window.
        if (previous.confirmedAt == 0 || previous.globalKey.equals(globalKey) || clock.getAsLong() - previous.confirmedAt < (previous.late ? LATE_MS : DUPLICATE_MS)) return previous;
        return null;
    }

    private static Attempt attempt(String key, JsonObject row) {
        // Receipts of earlier versions lack the last two fields.
        return new Attempt(key, MessageMapper.text(row, "globalKey"), row.get("confirmedAt").getAsLong(),
            row.has("late") && row.get("late").getAsBoolean(), row.has("after") ? row.get("after").getAsLong() : 0);
    }

    Attempt start(String key, String globalKey, long after) {
        Attempt attempt = new Attempt(key, globalKey, 0, false, after);
        save(attempt);
        return attempt;
    }

    /** The portal certainly did not take the message. */
    void abandon(Attempt attempt) {
        store.remove("id." + attempt.globalKey);
        store.remove(attempt.key);
    }

    /** @param started when the app's request began, on the same clock */
    void confirmed(Attempt attempt, long started) {
        boolean late = clock.getAsLong() - started >= REPORTED_MS;
        if (attempt.confirmedAt != 0 && (late || !attempt.late)) return;
        save(new Attempt(attempt.key, attempt.globalKey, clock.getAsLong(), late, attempt.after));
    }

    private void save(Attempt attempt) {
        JsonObject row = new JsonObject();
        row.addProperty("globalKey", attempt.globalKey);
        row.addProperty("fingerprint", attempt.key);
        row.addProperty("confirmedAt", attempt.confirmedAt);
        row.addProperty("late", attempt.late);
        row.addProperty("after", attempt.after);
        store.save("id." + attempt.globalKey, row.toString());
        store.save(attempt.key, row.toString());
    }
}
