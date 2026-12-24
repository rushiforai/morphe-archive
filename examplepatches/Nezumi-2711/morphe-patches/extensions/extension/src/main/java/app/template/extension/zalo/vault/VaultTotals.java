package app.template.extension.zalo.vault;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The bucket added up for the charts, in the order and colours of {@link VaultCharts}. */
final class VaultTotals {
    static final int MONTHS = 6;
    int files;
    long bytes;
    final long[] kinds = new long[VaultEntry.Kind.values().length];
    /** Uploaded bytes per month and kind, oldest first, the last one is the current month. */
    final long[][] months = new long[MONTHS][VaultEntry.Kind.values().length];
    final Map<String, long[]> chats = new HashMap<>();
    final List<VaultEntry> largest = new ArrayList<>();

    static VaultTotals of(List<VaultEntry> all, long now) {
        VaultTotals totals = new VaultTotals();
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(now);
        int current = calendar.get(Calendar.YEAR) * 12 + calendar.get(Calendar.MONTH);
        for (VaultEntry entry : all) {
            int kind = entry.kind().ordinal();
            totals.bytes += entry.size;
            totals.kinds[kind] += entry.size;
            if (kind == VaultEntry.Kind.MESSAGES.ordinal()) continue;
            totals.files++;
            totals.largest.add(entry);
            calendar.setTimeInMillis(entry.uploadedAt);
            int ago = current - (calendar.get(Calendar.YEAR) * 12 + calendar.get(Calendar.MONTH));
            if (ago >= 0 && ago < MONTHS) totals.months[MONTHS - 1 - ago][kind] += entry.size;
            if (!entry.hasChat()) continue;
            long[] chat = totals.chats.get(entry.owner);
            if (chat == null) totals.chats.put(entry.owner, chat = new long[VaultEntry.Kind.values().length]);
            chat[kind] += entry.size;
        }
        Collections.sort(totals.largest, (a, b) -> Long.compare(b.size, a.size));
        return totals;
    }

    static long sum(long[] values) {
        long sum = 0;
        for (long value : values) sum += value;
        return sum;
    }
}
