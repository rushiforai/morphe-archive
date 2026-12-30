package app.morphe.extension.tiktok.plus.social;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Main-thread correlation. Only a native success matched to a recent video sheet counts. */
final class PendingShares {
    static final long TTL = 15_000;
    private static final int CAP = 64;
    private final List<Seen> rows = new ArrayList<>();

    private static final class Seen {
        final WeakReference<Object> contact;
        final String account, video, recipient;
        long seenAt;
        Seen(Object contact, String account, String video, String recipient, long when) {
            this.contact = new WeakReference<>(contact);
            this.account = account;
            this.video = video;
            this.recipient = recipient;
            seenAt = when;
        }
    }

    void reset() { rows.clear(); }

    void observe(Object contact, String account, String video, String recipient, long now) {
        if (contact == null || !ShareLedger.valid(account) || !ShareLedger.valid(video)
                || !ShareLedger.valid(recipient)) return;
        for (Iterator<Seen> it = rows.iterator(); it.hasNext();) {
            Seen previous = it.next();
            if (!previous.account.equals(account) || now - previous.seenAt >= TTL
                    || previous.contact.get() == null) {
                it.remove();
            } else if (contact == previous.contact.get() && previous.recipient.equals(recipient)
                    && previous.video.equals(video)) {
                previous.seenAt = now;
                return;
            }
        }
        if (rows.size() >= CAP) rows.remove(0);
        rows.add(new Seen(contact, account, video, recipient, now));
    }

    String confirmed(Object contact, String account, String recipient, boolean success, long now) {
        if (!success || contact == null) return null;
        String video = null;
        boolean exact = false;
        for (Seen row : rows) {
            if (!row.account.equals(account) || !row.recipient.equals(recipient)
                    || now < row.seenAt || now - row.seenAt >= TTL) continue;
            // Do not guess if the same recipient was shown for more than one item.
            if (video != null && !video.equals(row.video)) return null;
            video = row.video;
            exact |= row.contact.get() == contact;
        }
        if (!exact) return null;
        if (video != null) {
            for (Iterator<Seen> it = rows.iterator(); it.hasNext();) {
                Seen row = it.next();
                if (row.recipient.equals(recipient) && row.account.equals(account)) it.remove();
            }
        }
        return video;
    }
}
