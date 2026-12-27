package io.github.wunderwungiel.patches.eduvulcan.runtime;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/** Reads what the app has stored of one mailbox. It never changes the app's database. */
final class AppMessages {
    private AppMessages() { }

    static Map<String, FolderSync.Stored> read(Context context, String box) {
        Map<String, FolderSync.Stored> messages = new HashMap<>();
        File file = AppDatabase.file(context, "hebe.db");
        if (!file.isFile()) return messages;
        // Only the recipients of sent messages matter, because the others have no read state.
        try (SQLiteDatabase db = AppDatabase.open(file);
             Cursor row = db.rawQuery("SELECT id, folder, read_at IS NOT NULL, importance, withdrawn, " +
                 "CASE folder WHEN 2 THEN receiver END, sender__global_key FROM Messages WHERE owner = ?", new String[]{box})) {
            while (row.moveToNext()) {
                JsonArray receivers = row.isNull(5) ? new JsonArray() : JsonParser.parseString(row.getString(5)).getAsJsonArray();
                int readers = 0;
                for (JsonElement receiver : receivers) {
                    JsonElement read = receiver.getAsJsonObject().get("HasRead");
                    if (read != null && read.isJsonPrimitive() && "1".equals(read.getAsString())) readers++;
                }
                messages.put(row.getString(0), new FolderSync.Stored(row.getInt(1), row.getInt(2) == 1, row.getInt(3) == 1,
                    row.getInt(4) == 1, readers, receivers.size(), !row.getString(6).isEmpty()));
            }
        }
        return messages;
    }
}
