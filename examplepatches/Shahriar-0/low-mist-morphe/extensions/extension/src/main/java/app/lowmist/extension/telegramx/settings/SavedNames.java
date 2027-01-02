package app.lowmist.extension.telegramx.settings;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * Chats or people with a name for each, saved as JSON in a setting. Can be used by any thread.
 */
public final class SavedNames {

    private final StringSetting setting;
    private final Map<Long, String> names = new ConcurrentHashMap<>();

    public SavedNames(StringSetting setting) {
        this.setting = setting;
        names.putAll(parse(setting.get()));
    }

    static Map<Long, String> parse(String json) {
        Map<Long, String> parsed = new ConcurrentHashMap<>();
        if (json.isEmpty()) return parsed;

        try {
            JSONObject object = new JSONObject(json);
            for (Iterator<String> keys = object.keys(); keys.hasNext(); ) {
                String id = keys.next();
                parsed.put(Long.parseLong(id), object.getString(id));
            }
        } catch (JSONException | NumberFormatException ex) {
            Logger.printException(() -> "Could not load saved names", ex);
        }
        return parsed;
    }

    @Nullable
    public String get(long id) {
        return names.get(id);
    }

    public boolean contains(long id) {
        return names.containsKey(id);
    }

    public Map<Long, String> getAll() {
        return Collections.unmodifiableMap(names);
    }

    public synchronized void put(long id, String name) {
        names.put(id, name);
        save();
    }

    public synchronized void remove(long id) {
        names.remove(id);
        save();
    }

    private void save() {
        try {
            JSONObject object = new JSONObject();
            for (Map.Entry<Long, String> entry : names.entrySet()) {
                object.put(String.valueOf(entry.getKey()), entry.getValue());
            }
            setting.save(names.isEmpty() ? "" : object.toString());
        } catch (JSONException ex) {
            Logger.printException(() -> "Could not save names", ex);
        }
    }
}
