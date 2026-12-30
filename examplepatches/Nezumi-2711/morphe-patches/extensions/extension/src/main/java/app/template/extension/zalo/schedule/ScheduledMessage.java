package app.template.extension.zalo.schedule;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

/** One scheduled send to one conversation: a text, files, or photos and videos, once or repeating. */
final class ScheduledMessage {
    static final String TEXT = "text";
    static final String FILE = "file";
    static final String PHOTO = "photo";
    static final String VIDEO = "video";
    static final String GIF = "gif";

    static final int WAITING = 0;
    /** Given to Zalo, result unknown. */
    static final int HANDED = 1;
    static final int SENT = 2;
    static final int REFUSED = 3;

    /** What becomes one Zalo message. */
    static final class Part {
        final String type;
        /** The text of a text part, the caption of a photo or video. */
        String text = "";
        /** Rich text styles of a text part, or null. */
        String styles;
        /** Private copy of the file. */
        String path;
        String name = "";
        boolean hd;
        boolean original;
        /** {@code MediaItem.n}, passed on to the photo as Zalo does. */
        String extra;
        /** The trim and edit of a video, serialized to a file, or null. */
        String edit;
        int state;
        String messageId;

        Part(String type) {
            this.type = type;
        }

        boolean isMedia() {
            return PHOTO.equals(type) || VIDEO.equals(type) || GIF.equals(type);
        }

        private JSONObject toJson() throws JSONException {
            return new JSONObject().put("type", type).put("text", text).put("styles", styles).put("path", path)
                .put("name", name).put("hd", hd).put("original", original).put("extra", extra).put("edit", edit)
                .put("state", state).put("message", messageId);
        }

        private static Part fromJson(JSONObject json) throws JSONException {
            Part part = new Part(json.getString("type"));
            part.text = json.optString("text");
            part.styles = string(json, "styles");
            part.path = string(json, "path");
            part.name = json.optString("name");
            part.hd = json.optBoolean("hd");
            part.original = json.optBoolean("original");
            part.extra = string(json, "extra");
            part.edit = string(json, "edit");
            part.state = json.optInt("state");
            part.messageId = string(json, "message");
            return part;
        }
    }

    final String id;
    /** The Zalo account that made it: it is never sent from another one. */
    final String account;
    final String uid;
    final List<Part> parts = new ArrayList<>();
    /** The next (or only) time, epoch ms. */
    long at;
    /** Weekday mask of a repeating message ({@link ScheduleRules#dayBit}), 0 for once. */
    int days;
    private int hour;
    private int minute;
    /** Being sent now; still set after a restart when the process died meanwhile. */
    boolean sending;
    boolean failed;
    /** Too late to send without asking. */
    boolean late;
    /** The user asked to send it right now. */
    boolean force;

    ScheduledMessage(String id, String account, String uid) {
        this.id = id;
        this.account = account;
        this.uid = uid;
    }

    void setTime(long at, int days) {
        this.at = at;
        this.days = days;
        Calendar time = Calendar.getInstance();
        time.setTimeInMillis(at);
        hour = time.get(Calendar.HOUR_OF_DAY);
        minute = time.get(Calendar.MINUTE);
        late = false;
    }

    boolean repeats() {
        return days != 0;
    }

    void advance(long now) {
        at = ScheduleRules.next(now, hour, minute, days, TimeZone.getDefault());
    }

    boolean isDue(long now, boolean enabled) {
        if (sending) return false;
        if (force) return true;
        return enabled && at <= now && (repeats() || !failed && !late);
    }

    void resetParts() {
        for (Part part : parts) {
            part.state = WAITING;
            part.messageId = null;
        }
    }

    Part text() {
        for (Part part : parts) if (TEXT.equals(part.type)) return part;
        return null;
    }

    JSONObject toJson() throws JSONException {
        JSONArray list = new JSONArray();
        for (Part part : parts) list.put(part.toJson());
        return new JSONObject().put("id", id).put("account", account).put("uid", uid).put("parts", list).put("at", at)
            .put("days", days).put("hour", hour).put("minute", minute).put("sending", sending).put("failed", failed)
            .put("late", late).put("force", force);
    }

    static ScheduledMessage fromJson(JSONObject json) throws JSONException {
        ScheduledMessage message = new ScheduledMessage(json.getString("id"), json.getString("account"), json.getString("uid"));
        JSONArray list = json.getJSONArray("parts");
        for (int index = 0; index < list.length(); index++) message.parts.add(Part.fromJson(list.getJSONObject(index)));
        message.at = json.getLong("at");
        message.days = json.optInt("days");
        message.hour = json.optInt("hour");
        message.minute = json.optInt("minute");
        message.sending = json.optBoolean("sending");
        message.failed = json.optBoolean("failed");
        message.late = json.optBoolean("late");
        message.force = json.optBoolean("force");
        return message;
    }

    private static String string(JSONObject json, String key) {
        return json.isNull(key) ? null : json.optString(key);
    }
}
