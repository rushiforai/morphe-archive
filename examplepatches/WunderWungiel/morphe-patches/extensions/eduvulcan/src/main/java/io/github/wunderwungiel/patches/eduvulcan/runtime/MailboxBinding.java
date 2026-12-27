package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.util.List;

/** Ties one registered app account to its city and mailbox key. */
public final class MailboxBinding {
    public final String account;
    public final String tenant;
    public final String box;
    private final String pupil;

    private MailboxBinding(String account, String tenant, String box, String pupil) {
        this.account = account;
        this.tenant = tenant;
        this.box = box;
        this.pupil = pupil;
    }

    /** @return null unless the stored row is an active eduVULCAN account with a mailbox */
    @Nullable
    public static MailboxBinding parse(String account, String payload, int version, String tenant, String domain, String url) {
        try {
            URI mobile = URI.create(url);
            if (version < 0 || !"HebeCE".equals(domain) || !tenant.matches("[a-z0-9_-]{1,64}") || !"https".equals(mobile.getScheme()) ||
                mobile.getRawUserInfo() != null || !mobile.getHost().endsWith(".vulcan.net.pl") ||
                !mobile.getPath().startsWith("/" + tenant + "/")) return null;
            JsonObject values = JsonParser.parseString(payload).getAsJsonObject();
            if (values.get("state").getAsInt() != 0) return null;
            JsonElement mailbox = values.get("message_box");
            // An account without Messages.
            if (mailbox == null || mailbox.isJsonNull()) return null;
            String box = JsonParser.parseString(mailbox.getAsString()).getAsJsonObject().get("GlobalKey").getAsString();
            JsonElement pupil = values.get("pupil__id");
            return box.isEmpty() ? null : new MailboxBinding(account, tenant, box, pupil == null || pupil.isJsonNull() ? "" : pupil.getAsString());
        } catch (RuntimeException ex) {
            ErrorLog.log("Cannot read an account", ex);
            return null;
        }
    }

    /** @return the only account with this mailbox, or null when there is none, more than one, or another pupil is meant */
    @Nullable
    public static MailboxBinding find(List<MailboxBinding> accounts, String box, String pupil) {
        MailboxBinding found = null;
        for (MailboxBinding account : accounts) {
            if (!account.box.equals(box)) continue;
            if (found != null) return null;
            found = account;
        }
        boolean other = found != null && pupil != null && !pupil.isEmpty() && !found.pupil.isEmpty() && !pupil.equals(found.pupil);
        return other ? null : found;
    }

    public static boolean matches(String expected, List<String> keys) {
        int matches = 0;
        for (String key : keys) if (key.equals(expected)) matches++;
        return !expected.isEmpty() && matches == 1;
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof MailboxBinding)) return false;
        MailboxBinding that = (MailboxBinding) other;
        return account.equals(that.account) && tenant.equals(that.tenant) && box.equals(that.box) && pupil.equals(that.pupil);
    }

    @Override public int hashCode() {
        return account.hashCode() * 31 + box.hashCode();
    }
}
