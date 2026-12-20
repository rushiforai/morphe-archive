package app.variablenine.archive.gql;

import org.json.JSONObject;
import org.json.JSONTokener;

import app.variablenine.archive.shift.ArcticShift;

/**
 * Reddit's answer to the question the top of a profile asks: who this is. Among much
 * else it says whether the person keeps posts or comments off their profile
 * ({@code isProfileContentFiltered}), which the app itself uses only for the words on
 * an empty list. Where it says so, a sign is put behind the name the top of the
 * profile shows.
 *
 * <p>The name shown there is the profile's title, or the user name where there is no
 * title. So the title is what is written: the one that is there, or the user name, with
 * the sign behind it. Nothing else of the answer is touched.</p>
 */
public final class ProfileHeader {

    /** The question. */
    public static final String OPERATION = "UserProfileDetails";

    /** See-no-evil: the same sign a row has that is not shown on its profile. */
    static final String MARK = "\uD83D\uDE48";

    private ProfileHeader() {
    }

    /**
     * @param text Reddit's answer
     * @return the user name, if the answer is about an account that is there and Reddit
     * says that it keeps posts or comments off its profile. Null otherwise.
     */
    public static String hides(String text) {
        JsonText.check(text);
        int[] who = who(text);
        if (who == null) return null;
        if (!Boolean.TRUE.equals(value(text, JsonText.member(text, who, "isProfileContentFiltered")))) return null;
        String name = string(text, JsonText.member(text, who, "name"));
        return ArcticShift.isUserName(name) ? name : null;
    }

    /**
     * @param text Reddit's answer, about which {@link #hides} gave a name
     * @return the answer with the sign behind the name that is shown. Null: there is no
     * place for it, and the answer stays as it is.
     */
    public static String mark(String text) throws Exception {
        String name = hides(text);
        if (name == null) return null;
        int[] profile = JsonText.member(text, who(text), "profileInfo");
        if (!isObject(text, profile)) return null;
        int[] title = JsonText.member(text, profile, "title");
        if (title == null) return null;
        String theirs = string(text, title);
        if (theirs == null && !JsonText.isNull(text, title)) return null;
        String shown = theirs == null || theirs.trim().isEmpty() ? name : theirs.trim();
        if (shown.endsWith(MARK)) return null;

        Splice splice = new Splice(text);
        splice.put(title, JSONObject.quote(shown + " " + MARK));
        return splice.done();
    }

    /** Where the account is. Null: the answer is about none that is there. */
    private static int[] who(String text) {
        int[] who = JsonText.find(text, "data", "redditorInfoByName");
        if (!isObject(text, who)) return null;
        return "Redditor".equals(string(text, JsonText.member(text, who, "__typename"))) ? who : null;
    }

    private static boolean isObject(String text, int[] range) {
        return range != null && range[0] < text.length() && text.charAt(range[0]) == '{';
    }

    private static Object value(String text, int[] range) {
        if (range == null) return null;
        try {
            return new JSONTokener(text.substring(range[0], range[1])).nextValue();
        } catch (Exception e) {
            return null;
        }
    }

    private static String string(String text, int[] range) {
        if (range == null || text.charAt(range[0]) != '"') return null;
        Object value = value(text, range);
        return value instanceof String ? (String) value : null;
    }
}
