package semicoloncolonel.mobilestream.extension.primevideotv;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** The recap and intro times in Prime Video's TimelineChange message. */
final class SkipTimes {
    /** A part of a title, in milliseconds. */
    static final class Part {
        final boolean recap;
        final long start;
        final long end;

        Part(boolean recap, long start, long end) {
            this.recap = recap;
            this.start = start;
            this.end = end;
        }

        boolean sameAs(Part other) {
            return other != null && recap == other.recap && start == other.start && end == other.end;
        }
    }

    private SkipTimes() {
    }

    /**
     * Reads the parts of each title in the message, by title ID. A title with
     * neither a recap nor an intro has an empty list. The credits and next-up
     * entries in the same list have no end time and are left out.
     */
    static Map<String, List<Part>> parse(String message) throws JSONException {
        Map<String, List<Part>> titles = new HashMap<>();
        JSONObject event = new JSONObject(new JSONObject(message).getString("payload"));
        JSONArray payloads = event.getJSONArray("payloads");
        for (int i = 0; i < payloads.length(); i++) {
            JSONObject payload = payloads.optJSONObject(i);
            JSONObject contents = payload == null ? null : payload.optJSONObject("contentInfos");
            if (contents == null) continue;
            for (Iterator<String> keys = contents.keys(); keys.hasNext(); ) {
                JSONObject content = contents.optJSONObject(keys.next());
                JSONObject times = content == null ? null : content.optJSONObject("transitionTimecodes");
                JSONArray elements = times == null ? null : times.optJSONArray("skipElements");
                if (elements == null) continue;
                String title = content.optString("titleId");
                if (title.isEmpty()) continue;
                titles.put(title, parts(elements));
            }
        }
        return titles;
    }

    /** The part that the position is in, or null. */
    static Part at(List<Part> parts, long position) {
        Part found = null;
        for (Part part : parts) {
            if (position >= part.start && position < part.end) found = part;
        }
        return found;
    }

    private static List<Part> parts(JSONArray elements) {
        List<Part> parts = new ArrayList<>();
        for (int i = 0; i < elements.length(); i++) {
            JSONObject element = elements.optJSONObject(i);
            if (element == null) continue;
            String type = element.optString("elementType");
            boolean recap = type.equals("RECAP");
            if (!recap && !type.equals("INTRO")) continue;
            long start = element.optLong("startTimecodeMs", -1);
            long end = element.optLong("endTimecodeMs", -1);
            if (start >= 0 && end > start) parts.add(new Part(recap, start, end));
        }
        return parts;
    }
}
