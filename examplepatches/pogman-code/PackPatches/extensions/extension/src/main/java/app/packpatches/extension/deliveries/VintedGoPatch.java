package app.packpatches.extension.deliveries;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class VintedGoPatch {
    // Other languages give a 404.
    private static final List<String> LANGUAGES = Arrays.asList("en", "es", "fi", "fr", "it", "nl", "pt");
    private static final Pattern LINK = Pattern.compile("^https?://(?:www\\.)?vintedgo\\.com/(?:[a-z]{2}/)?tracking/([^/?#&]+)");
    private static final Pattern CHUNK = Pattern.compile("self\\.__next_f\\.push\\((\\[1,.*?\\])\\)</script>", Pattern.DOTALL);
    private static final String EVENTS = "\"trackingEvents\":";

    private VintedGoPatch() {
    }

    public static String link(String trackingNumber) {
        return link(trackingNumber, Locale.getDefault());
    }

    static String link(String trackingNumber, Locale locale) {
        if (trackingNumber == null || trackingNumber.isEmpty()) return null;
        String language = LANGUAGES.contains(locale.getLanguage()) ? locale.getLanguage() : "en";
        return "https://vintedgo.com/" + language + "/tracking/" + trackingNumber;
    }

    /**
     * The tracking number of a Vinted Go link, or null for another link.
     */
    public static String trackingNumber(String link) {
        Matcher matcher = LINK.matcher(link);
        return matcher.find() ? matcher.group(1) : null;
    }

    /**
     * The events of the tracking page, oldest first: date, text and location (or null).
     * They are read from the data embedded in the page: the visible part only has the main steps, without year.
     */
    public static String[][] events(String html) {
        List<String[]> events = new ArrayList<>();
        try {
            String data = embeddedData(html);
            int start = data.indexOf(EVENTS + "[");
            if (start < 0) return new String[0][];
            JSONArray array = (JSONArray) new JSONTokener(data.substring(start + EVENTS.length())).nextValue();

            // The site shows the UTC time as is, the app shows the local time.
            SimpleDateFormat utc = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            utc.setTimeZone(TimeZone.getTimeZone("UTC"));
            SimpleDateFormat stored = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            for (int i = 0; i < array.length(); i++) {
                JSONObject event = array.getJSONObject(i);
                if (event.isNull("message") || event.isNull("timestamp")) continue;
                // "$D" marks a date in this format.
                Date date = utc.parse(event.getString("timestamp").replace("$D", ""));
                JSONObject metadata = event.optJSONObject("metadata");
                String location = metadata == null || metadata.isNull("address") ? null : metadata.getString("address");
                events.add(new String[]{stored.format(date), event.getString("message"), location});
            }
        } catch (JSONException | ParseException e) {
            return new String[0][];
        }
        return events.toArray(new String[0][]);
    }

    // The page's data is a text cut into JavaScript calls: self.__next_f.push([1,"..."]).
    private static String embeddedData(String html) throws JSONException {
        StringBuilder data = new StringBuilder();
        if (html != null) {
            Matcher matcher = CHUNK.matcher(html);
            while (matcher.find()) data.append(new JSONArray(matcher.group(1)).getString(1));
        }
        return data.toString();
    }
}
