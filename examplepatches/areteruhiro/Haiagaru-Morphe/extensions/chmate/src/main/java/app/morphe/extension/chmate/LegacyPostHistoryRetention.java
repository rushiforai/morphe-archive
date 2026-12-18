package app.morphe.extension.chmate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;

/** ChMate keeps sent posts and unsent drafts in the same native list. */
public final class LegacyPostHistoryRetention {
    public static void trimSent(ArrayList<?> rows, int limit) {
        if (rows.size() <= Math.max(0, limit) || rows.isEmpty()) return;
        try {
            String type = rows.get(0).getClass().getName();
            String timestamp;
            switch (type) {
                case "o.n7a": timestamp = "a"; break;
                case "o.setBorderWidth": timestamp = "g"; break;
                case "jp.syoboi.a2chMate.postdata.PostData": timestamp = "j"; break;
                default: return;
            }
            Field postedAt = NativeFields.find(rows.get(0).getClass(), timestamp);
            int sent = 0;
            for (Object row : rows) {
                if (postedAt.getLong(row) > 0) sent++;
            }
            int excess = sent - Math.max(0, limit);
            if (excess <= 0) return;
            Iterator<?> entries = rows.iterator();
            while (excess > 0 && entries.hasNext()) {
                if (postedAt.getLong(entries.next()) > 0) {
                    entries.remove();
                    excess--;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            android.util.Log.w("Haiagaru", "Unable to trim sent post history safely", error);
        }
    }

    private LegacyPostHistoryRetention() {}
}
