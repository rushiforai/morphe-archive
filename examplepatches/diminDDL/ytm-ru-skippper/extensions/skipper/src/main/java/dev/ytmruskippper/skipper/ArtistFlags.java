package dev.ytmruskippper.skipper;

import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Formats only the full player's existing artist TextView, on the main thread. */
public final class ArtistFlags {
    private static final Set<String> COUNTRY_CODES = new HashSet<>(Arrays.asList(Locale.getISOCountries()));
    /** A flag or an icon for each artist name. */
    private static final Map<String, CharSequence> statuses = new HashMap<>();
    private static WeakReference<TextView> artistView = new WeakReference<>(null);
    private static CharSequence original;
    private static String lastRendered;
    private static NotificationTrack current;

    private ArtistFlags() {}

    public static void onArtistTextBound(TextView view) {
        artistView = new WeakReference<>(view);
        original = TextUtils.stringOrSpannedString(view.getText());
        lastRendered = null;
        render();
    }

    static void onTrack(NotificationTrack track) {
        if (current == track) return;
        current = track;
        statuses.clear();
        render();
    }

    /** Shows the flag of the artist's country, or an icon that says why there is none. */
    static void onOrigin(NotificationTrack track, String name, ArtistOrigin origin) {
        String code = countryCode(origin.country);
        if (code != null) show(track, name, flag(code));
        else if (!origin.found) showIcon(track, name, StatusIcon.NOT_FOUND);
        else showIcon(track, name, origin.hasCountry() ? StatusIcon.AREA : StatusIcon.NO_COUNTRY);
    }

    static void showIcon(NotificationTrack track, String name, StatusIcon icon) {
        if (SkipperSettings.statusIconsEnabled()) show(track, name, icon.asText());
    }

    static void clearPending() {
        String pending = StatusIcon.LOOKING_UP.asText().toString();
        statuses.values().removeIf(status -> pending.contentEquals(status));
        render();
    }

    private static void show(NotificationTrack track, String name, CharSequence status) {
        if (track != current) return;
        statuses.put(name, status);
        render();
    }

    /** MusicBrainz gives an area name instead of a code to some artists, such as "Russia". */
    private static String countryCode(String country) {
        if (COUNTRY_CODES.contains(country)) return country;
        for (String code : COUNTRY_CODES) {
            if (new Locale("", code).getDisplayCountry(Locale.ENGLISH).equalsIgnoreCase(country)) return code;
        }
        return null;
    }

    /** A flag emoji is the code's two letters as regional indicator symbols. */
    private static String flag(String code) {
        int first = 0x1F1E6 + code.charAt(0) - 'A';
        int second = 0x1F1E6 + code.charAt(1) - 'A';
        return new String(new int[]{first, second}, 0, 2);
    }

    /** Called while an animated icon is drawn. */
    static void drawNextFrame() {
        TextView view = artistView.get();
        if (view != null) view.postInvalidateOnAnimation();
    }

    static void render() {
        TextView view = artistView.get();
        if (view == null || original == null) return;
        CharSequence actual = view.getText();
        // A late lookup can only update the text from the binding we captured.
        if (!TextUtils.equals(actual, lastRendered == null ? original : lastRendered)) return;

        CharSequence result = original;
        if (SkipperSettings.flagsEnabled() && current != null && !statuses.isEmpty()
                && TextUtils.equals(original, current.artistCredit)) {
            result = withStatuses(original, current);
        }
        if (!TextUtils.equals(actual, result)) view.setText(result);
        lastRendered = TextUtils.equals(result, original) ? null : result.toString();
    }

    /**
     * Inserts each flag or icon after its artist. The displayed credit is the concatenation of the byline
     * runs, so the runs are matched from the end of the text. Returns the text unchanged when it
     * does not line up with the runs. Inserting into the spanned text keeps the artist links.
     */
    private static CharSequence withStatuses(CharSequence text, NotificationTrack track) {
        String raw = text.toString();
        int end = raw.length();
        SpannableStringBuilder decorated = new SpannableStringBuilder(text);
        for (int i = track.runs.size() - 1; i >= 0; i--) {
            NotificationTrack.CreditRun run = track.runs.get(i);
            if (run.text == null) return text;
            int start = end - run.text.length();
            if (start < 0 || !raw.startsWith(run.text, start)) return text;
            CharSequence status = run.linked ? statuses.get(run.text.trim()) : null;
            if (status != null) decorated.insert(end, status).insert(end, " ");
            end = start;
        }
        return end == 0 ? decorated : text;
    }
}
