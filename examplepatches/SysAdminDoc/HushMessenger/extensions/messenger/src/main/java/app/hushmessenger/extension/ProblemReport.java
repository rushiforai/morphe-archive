package app.hushmessenger.extension;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Report a problem row's GitHub link: a new issue with the versions, the phone and the controls that are on
 * filled in, and the two questions left for the person to answer. The repository's bug form
 * (.github/ISSUE_TEMPLATE/bug_report.yml) is for people who arrive through GitHub; this link opens a blank issue with
 * everything in the body instead, so it keeps working from every installed version, and the title is left for them.
 *
 * <p>It carries only what a report needs: version names, the Messenger build it was patched from (which Spoof package
 * version hides from Android's version code), the phone's maker and model, Android's version, whether
 * changes are paused or in safe mode, whether notifications can pop up (switches, permissions and channel ids with their
 * importance), the English titles of the controls that are on with the ones Messenger hasn't used yet marked, the
 * controls whose hook stopped with an error (the exception's class and where it hit HushMessenger's code, never its
 * message), and for a crash in the last three
 * days the exception's class names and top code frames (never its message). No account, serial number, package name,
 * file path or log line goes in. The text is for the maintainer, so it stays English whatever the
 * phone's language. The whole address is held to MAX_LENGTH characters: the list of controls is shortened first,
 * ending with how many were left out, so the questions always fit.
 */
final class ProblemReport {
    static final String NEW_ISSUE = "https://github.com/SysAdminDoc/HushMessenger/issues/new";
    /** The longest address handed to the browser. GitHub and browsers take more, but not much more. */
    static final int MAX_LENGTH = 6000;
    /** No single fact gets longer than this, so a strange model name can't crowd out the questions. */
    static final int MAX_FACT = 120;
    static final String WHAT_HAPPENED = "What happened:";
    static final String WHAT_EXPECTED = "What I expected:";
    /** The notifications line is longer than one fact, since it names each channel that can't pop up. */
    static final int MAX_NOTIFICATIONS = 400;
    /** Channels named below high, at most. The rest are counted. */
    static final int MAX_LOWERED = 12;
    /** Failed controls named one by one, at most. The rest are counted. */
    static final int MAX_ERRORS = 5;
    /** One failed control's title and failure, at most. */
    static final int MAX_ERROR = 2 * MAX_FACT;
    /** After the title of a control that's on and that Messenger hasn't used yet, as its settings row says. */
    static final String NOT_USED = " (not used yet)";
    /** Every Messenger channel id starts with this, so the report leaves it off. */
    static final String CHANNEL_PREFIX = "messenger_orca_";
    private static final Pattern CHANNEL_ID = Pattern.compile("[A-Za-z0-9_.-]{1,48}");
    /** 586 ends each channel id with "@" and a UUID, "messenger_orca_050_messaging@1704fb3d-6537-415c-a1bd-3ed1d6a7018b". */
    private static final Pattern CHANNEL_UUID =
        Pattern.compile("@[0-9A-Fa-f]{8}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{12}$");

    private ProblemReport() { }

    /** The Messenger build the patch started from, as HostScreens.originalBuild carries it: name, code and mapping. */
    static final Pattern ORIGINAL =Pattern.compile("([0-9][0-9A-Za-z.]{0,31})\\|([1-9][0-9]{0,9})\\|([0-9A-Za-z]{1,16})");

    /**
     * "591.1.0.72.94 (348119500, base mapping)": the build the patch started from, which Android's own version code
     * stops saying once Spoof package version is in. "unknown" for a build patched before the patch wrote it down or a
     * value that doesn't parse, never a guess from the installed version.
     */
    static String patchedFrom(String original, boolean preview) {
        if (preview) return "none, UI preview";
        Matcher parts = ORIGINAL.matcher(original == null ? "" : original);
        if (!parts.matches()) return "unknown";
        return parts.group(1) + " (" + parts.group(2) + ", " + parts.group(3) + " mapping)";
    }

    /** The key morphe-signing.pub publishes. Every official bundle is signed with it. */
    static final String OFFICIAL_KEY = "pILfM6XBAkLIsBqcZOcJwc8X0aSiyEn02TkUWKrbs8w=";

    /**
     * Which bundle the patch came from, as far as the APK can say. A fork published a bundle under the same version
     * number and asset name, so the version alone doesn't identify the code: only the official bundle is signed with
     * the official key. [signedKey] is the public key the build signed with, empty for an unsigned build.
     */
    static String bundle(String signedKey) {
        if (signedKey == null || signedKey.isEmpty()) return "unsigned, not an official release";
        if (OFFICIAL_KEY.equals(signedKey)) return "official, signed";
        String start = signedKey.replaceAll("[^A-Za-z0-9+/=]", "");
        return "signed with another key (" + start.substring(0, Math.min(8, start.length())) + ")";
    }

    /** What the report says about this install. Built from the phone by SettingsActivity, or by hand in a test. */
    static final class Facts {
        final String hushVersion, messengerVersion, patchedFrom, bundle, manufacturer, model, androidRelease;
        final long messengerCode;
        final int sdk;
        final boolean paused, safeMode;
        final List<String> controlsOn;
        final String galleryOutcome;
        final String lastCrash;
        final String notifications;
        final List<String> errors;
        /** How the video player's framed embed was doing, from {@link LinkPlayerSheet#reportLine()}, or empty. */
        final String videoPlayer;

        Facts(String hushVersion, String messengerVersion, long messengerCode, String patchedFrom, String manufacturer,
                String model, String androidRelease, int sdk, boolean paused, boolean safeMode, List<String> controlsOn) {
            this(hushVersion, messengerVersion, messengerCode, patchedFrom, manufacturer, model, androidRelease, sdk,
                paused, safeMode, controlsOn, "NOT_USED");
        }

        Facts(String hushVersion, String messengerVersion, long messengerCode, String patchedFrom, String manufacturer,
                String model, String androidRelease, int sdk, boolean paused, boolean safeMode, List<String> controlsOn,
                String galleryOutcome) {
            this(hushVersion, messengerVersion, messengerCode, patchedFrom, manufacturer, model, androidRelease, sdk,
                paused, safeMode, controlsOn, galleryOutcome, "");
        }

        Facts(String hushVersion, String messengerVersion, long messengerCode, String patchedFrom, String manufacturer,
                String model, String androidRelease, int sdk, boolean paused, boolean safeMode, List<String> controlsOn,
                String galleryOutcome, String lastCrash) {
            this(hushVersion, messengerVersion, messengerCode, patchedFrom, manufacturer, model, androidRelease, sdk,
                paused, safeMode, controlsOn, galleryOutcome, lastCrash, "");
        }

        Facts(String hushVersion, String messengerVersion, long messengerCode, String patchedFrom, String manufacturer,
                String model, String androidRelease, int sdk, boolean paused, boolean safeMode, List<String> controlsOn,
                String galleryOutcome, String lastCrash, String notifications) {
            this(hushVersion, messengerVersion, messengerCode, patchedFrom, manufacturer, model, androidRelease, sdk,
                paused, safeMode, controlsOn, galleryOutcome, lastCrash, notifications, Collections.<String>emptyList());
        }

        Facts(String hushVersion, String messengerVersion, long messengerCode, String patchedFrom, String manufacturer,
                String model, String androidRelease, int sdk, boolean paused, boolean safeMode, List<String> controlsOn,
                String galleryOutcome, String lastCrash, String notifications, List<String> errors) {
            this(hushVersion, messengerVersion, messengerCode, patchedFrom, manufacturer, model, androidRelease, sdk, paused,
                safeMode, controlsOn, galleryOutcome, lastCrash, notifications, errors, "");
        }

        Facts(String hushVersion, String messengerVersion, long messengerCode, String patchedFrom, String manufacturer,
                String model, String androidRelease, int sdk, boolean paused, boolean safeMode, List<String> controlsOn,
                String galleryOutcome, String lastCrash, String notifications, List<String> errors, String videoPlayer) {
            this(hushVersion, messengerVersion, messengerCode, patchedFrom, bundle(BundleKey.SIGNED), manufacturer, model,
                androidRelease, sdk, paused, safeMode, controlsOn, galleryOutcome, lastCrash, notifications, errors, videoPlayer);
        }

        Facts(String hushVersion, String messengerVersion, long messengerCode, String patchedFrom, String bundle,
                String manufacturer, String model, String androidRelease, int sdk, boolean paused, boolean safeMode,
                List<String> controlsOn, String galleryOutcome, String lastCrash, String notifications) {
            this(hushVersion, messengerVersion, messengerCode, patchedFrom, bundle, manufacturer, model, androidRelease, sdk,
                paused, safeMode, controlsOn, galleryOutcome, lastCrash, notifications, Collections.<String>emptyList(), "");
        }

        Facts(String hushVersion, String messengerVersion, long messengerCode, String patchedFrom, String bundle,
                String manufacturer, String model, String androidRelease, int sdk, boolean paused, boolean safeMode,
                List<String> controlsOn, String galleryOutcome, String lastCrash, String notifications, List<String> errors,
                String videoPlayer) {
            this.hushVersion = clean(hushVersion);
            this.messengerVersion = clean(messengerVersion);
            this.messengerCode = messengerCode;
            this.patchedFrom = clean(patchedFrom);
            this.bundle = clean(bundle);
            this.manufacturer = clean(manufacturer);
            this.model = clean(model);
            this.androidRelease = clean(androidRelease);
            this.sdk = sdk;
            this.paused = paused;
            this.safeMode = safeMode;
            List<String> titles = new ArrayList<>();
            if (controlsOn != null) for (String title : controlsOn) if (!clean(title).isEmpty()) titles.add(clean(title));
            this.controlsOn = Collections.unmodifiableList(titles);
            // Only fixed categories are included. Provider URIs and exception text never enter a report.
            this.galleryOutcome = galleryCategory(galleryOutcome);
            // Class names, code frames and Android's own words, as LastCrash saved them. Cleaned again so nothing else
            // can ride along.
            this.lastCrash = LastCrash.clean(lastCrash);
            this.notifications = clean(notifications, MAX_NOTIFICATIONS);
            List<String> failed = new ArrayList<>();
            if (errors != null) for (String error : errors) if (!clean(error, MAX_ERROR).isEmpty()) failed.add(clean(error, MAX_ERROR));
            this.errors = Collections.unmodifiableList(failed);
            this.videoPlayer = clean(videoPlayer, MAX_ERROR);
        }
    }

    /**
     * The Controls on titles, in [controls] order ({key, English title, ...}): each one whose switch is [on], marked
     * NOT_USED while Messenger hasn't used it and it hasn't failed either, the way its settings row reads, then the
     * switches under it that are on, from [subSwitchesOn].
     */
    static List<String> titlesOn(List<String[]> controls, Predicate<String> on, ToLongFunction<String> used,
            Map<String, String> failures, Map<String, List<String>> subSwitchesOn) {
        List<String> titles = new ArrayList<>();
        for (String[] spec : controls) {
            if (!on.test(spec[0])) continue;
            boolean waiting = used.applyAsLong(spec[0]) == 0 && !failedSince(failures.get(spec[0]), 0);
            String title = waiting ? spec[1] + NOT_USED : spec[1];
            List<String> under = subSwitchesOn.getOrDefault(spec[0], Collections.emptyList());
            titles.add(under.isEmpty() ? title : title + " (with " + String.join(", ", under) + ")");
        }
        return titles;
    }

    /**
     * #267: the switches under a control that are on, by the control they sit under, in [owners] order ({switch key:
     * owner key}). A report said Allow screenshots was on and left out whether the Save button under it was.
     */
    static Map<String, List<String>> subSwitchesOn(Map<String, String> owners, Predicate<String> on,
            Function<String, String> names) {
        Map<String, List<String>> found = new LinkedHashMap<>();
        for (Map.Entry<String, String> sub : owners.entrySet()) {
            if (on.test(sub.getKey())) found.computeIfAbsent(sub.getValue(), owner -> new ArrayList<>()).add(names.apply(sub.getKey()));
        }
        return found;
    }

    /**
     * "Chat bar buttons in the + menu (java.lang.IllegalStateException at ChatBarPlus.look:141)" for each of [controls]
     * whose last failure, as Settings records one ("<exception class> at <where>|<time>"), came at or after its last
     * use, switch on or off: the settings row shows the same error then.
     */
    static List<String> errors(List<String[]> controls, ToLongFunction<String> used, Map<String, String> failures) {
        List<String> lines = new ArrayList<>();
        for (String[] spec : controls) {
            String record = failures.get(spec[0]);
            if (failedSince(record, used.applyAsLong(spec[0]))) lines.add(spec[1] + " (" + record.substring(0, record.lastIndexOf('|')) + ")");
        }
        return lines;
    }

    private static boolean failedSince(String record, long used) {
        if (record == null) return false;
        int split = record.lastIndexOf('|');
        if (split <= 0) return false;
        try {
            long at = Long.parseLong(record.substring(split + 1));
            return at > 0 && at >= used;
        } catch (NumberFormatException malformed) {
            return false;
        }
    }

    /** The errors line with the first MAX_ERRORS failed controls, and how many more there are. */
    static String errorsLine(List<String> errors) {
        StringBuilder line = new StringBuilder("Errors: ");
        int kept = Math.min(errors.size(), MAX_ERRORS);
        for (int i = 0; i < kept; i++) line.append(i > 0 ? ", " : "").append(errors.get(i));
        if (errors.size() > kept) line.append(", and ").append(errors.size() - kept).append(" more");
        return line.toString();
    }

    /**
     * "Notifications: on, chat bubbles stock, draw over apps no, full-screen yes, 14 channels can pop up, under high:
     * 050_messaging 3". Whether Messenger's notifications can pop up at all (#126): Android's switch for the app, the
     * bubble choice, the two permissions a chat head and a ringing call need, and each channel below high by its id and
     * importance, since one below high never pops up. [overlay] and [fullScreen] are null on an Android without them.
     * [channels] holds {id, importance} pairs. Ids only: an id that isn't a plain word, such as a conversation's own
     * channel that names its chat, is left out and counted.
     */
    static String notificationsLine(boolean allowed, String bubbles, Boolean overlay, Boolean fullScreen, List<String[]> channels) {
        StringBuilder line = new StringBuilder("Notifications: ").append(allowed ? "on" : "off")
            .append(", chat bubbles ").append(bubbles == null ? "unknown" : bubbles);
        if (overlay != null) line.append(", draw over apps ").append(overlay ? "yes" : "no");
        if (fullScreen != null) line.append(", full-screen ").append(fullScreen ? "yes" : "no");
        int high = 0, other = 0;
        List<String> lowered = new ArrayList<>();
        for (String[] channel : channels == null ? Collections.<String[]>emptyList() : channels) {
            String id = channel[0] == null ? "" : channel[0];
            if (id.startsWith(CHANNEL_PREFIX)) id = id.substring(CHANNEL_PREFIX.length());
            id = CHANNEL_UUID.matcher(id).replaceFirst("");
            int importance;
            try {
                importance = Integer.parseInt(channel[1]);
            } catch (NumberFormatException odd) {
                importance = -1;
            }
            if (!CHANNEL_ID.matcher(id).matches() || importance < 0) other++;
            else if (importance >= 4) high++;
            else lowered.add(id + " " + importance);
        }
        Collections.sort(lowered);
        line.append(", ").append(high).append(high == 1 ? " channel" : " channels").append(" can pop up");
        if (lowered.isEmpty()) line.append(", none under high");
        else {
            line.append(", under high: ");
            int kept = Math.min(lowered.size(), MAX_LOWERED);
            for (int i = 0; i < kept; i++) line.append(i > 0 ? ", " : "").append(lowered.get(i));
            if (lowered.size() > kept) line.append(", and ").append(lowered.size() - kept).append(" more");
        }
        if (other > 0) line.append(", ").append(other).append(" not listed");
        return line.toString();
    }

    private static String galleryCategory(String value) {
        if (value == null) return "NOT_USED";
        switch (value) {
            case "PICKER_MISSING": case "COMPONENT_MISSING": case "LAUNCH_FAILED": case "RESULT_INVALID":
            case "RESULT_REVOKED": case "RESULT_TIMEOUT": case "RESULT_BUSY": case "CANCELED": case "SELECTED":
                return value;
            default: return "NOT_USED";
        }
    }

    /** "HushMessenger 0.23.0 on Messenger 582.0.0.33.110 (346415686)". */
    static String versionsLine(Facts facts) {
        String code = facts.messengerCode > 0 ? " (" + facts.messengerCode + ")" : "";
        return "HushMessenger " + orUnknown(facts.hushVersion) + " on Messenger " + orUnknown(facts.messengerVersion) + code;
    }

    /** "samsung SM-S901U, Android 16 (SDK 36)". The maker is left out when the model already starts with it. */
    static String phoneLine(Facts facts) {
        String maker = facts.manufacturer, model = facts.model;
        String phone = maker.isEmpty() || model.toLowerCase(Locale.ROOT).startsWith(maker.toLowerCase(Locale.ROOT)) ? model : maker + " " + model;
        if (phone.trim().isEmpty()) phone = "unknown phone";
        return phone.trim() + ", Android " + orUnknown(facts.androidRelease) + " (SDK " + facts.sdk + ")";
    }

    /** The controls line with the first [shown] titles, and how many more there are. */
    static String controlsLine(List<String> titles, int shown) {
        if (titles.isEmpty()) return "Controls on: none";
        int kept = Math.max(0, Math.min(shown, titles.size()));
        StringBuilder line = new StringBuilder("Controls on: ");
        for (int i = 0; i < kept; i++) line.append(i > 0 ? ", " : "").append(titles.get(i));
        int left = titles.size() - kept;
        if (left > 0) line.append(kept > 0 ? ", and " : "").append(left).append(" more");
        return line.toString();
    }

    /** Everything the report says: the versions, the phone, any pause, the controls, then the two questions. */
    static String body(Facts facts) { return body(facts, facts.controlsOn.size()); }

    static String body(Facts facts, int shown) {
        StringBuilder body = new StringBuilder()
            .append("Versions: ").append(versionsLine(facts)).append('\n')
            .append("Patched from: ").append(orUnknown(facts.patchedFrom)).append('\n')
            .append("Bundle: ").append(orUnknown(facts.bundle)).append('\n')
            .append("Phone: ").append(phoneLine(facts)).append('\n');
        if (facts.notifications.startsWith("Notifications: ")) body.append(facts.notifications).append('\n');
        if (facts.safeMode) body.append("Safe mode: on\n");
        if (facts.paused) body.append("Pause all changes: on\n");
        if (!"NOT_USED".equals(facts.galleryOutcome)) body.append("Gallery result: ").append(facts.galleryOutcome).append('\n');
        if (!facts.videoPlayer.isEmpty()) body.append("Video player: ").append(facts.videoPlayer).append('\n');
        if (!facts.lastCrash.isEmpty()) body.append("Last crash: ").append(facts.lastCrash).append('\n');
        if (!facts.errors.isEmpty()) body.append(errorsLine(facts.errors)).append('\n');
        return body.append(controlsLine(facts.controlsOn, shown)).append("\n\n")
            .append(WHAT_HAPPENED).append("\n\n\n").append(WHAT_EXPECTED).append("\n\n").toString();
    }

    /** The new-issue address with [facts] filled in, at most MAX_LENGTH characters. Control titles come off the end first. */
    static String issueUrl(Facts facts) {
        for (int shown = facts.controlsOn.size(); shown >= 0; shown--) {
            String url = url(body(facts, shown));
            if (url.length() <= MAX_LENGTH) return url;
        }
        // Not reached in practice: five free-text facts of 120 characters, nine each once encoded, come to 5,400, and the
        // patched-from and bundle lines are short ASCII lines patchedFrom and bundle built. A crash line adds at most 1,200 more, the
        // notifications line, plain ASCII, about 600 encoded, and the errors line five entries of 240, and only when
        // those are at their longest does this run. Kept so odd facts can't push the questions out.
        return url(WHAT_HAPPENED + "\n\n\n" + WHAT_EXPECTED + "\n\n");
    }

    private static String url(String body) {
        return NEW_ISSUE + "?title=&body=" + encode(body);
    }

    /** Percent-encoded for a query, a space as %20 rather than the + a form would send. */
    static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static String orUnknown(String value) { return value.isEmpty() ? "unknown" : value; }

    /** One line with no control characters, so a title or model name can't add lines of its own, and no longer than MAX_FACT. */
    static String clean(String value) { return clean(value, MAX_FACT); }

    static String clean(String value, int max) {
        if (value == null) return "";
        String line = value.replaceAll("[\\p{Cc}\\p{Cf}]+", " ").replaceAll("\\s+", " ").trim();
        if (line.length() <= max) return line;
        // Never split a surrogate pair, which would leave half an emoji to encode.
        int end = Character.isHighSurrogate(line.charAt(max - 1)) ? max - 1 : max;
        return line.substring(0, end);
    }
}
