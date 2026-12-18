package app.packpatches.extension.deliveries;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Amazon now signs in with a "unified claim" page first. Posting it to /ap/signin, as the app does,
 * answers with the classic sign-in form (email already filled in) instead of signing in.
 * The patch makes the app post that classic form once more, with the same credentials.
 */
@SuppressWarnings("unused")
public final class AmazonSignInPatch {

    private static final Pattern SIGN_IN_FORM = Pattern.compile(
            "<form[^>]*name=[\"']signIn[\"'][^>]*>(.*?)</form>", Pattern.DOTALL);
    private static final Pattern INPUT = Pattern.compile("<input[^>]*>");
    private static final Pattern ATTRIBUTE = Pattern.compile(
            "\\s(type|name|value)=(?:\"([^\"]*)\"|'([^']*)')");

    // checkLogin runs on several threads (one per Amazon account).
    private static final ThreadLocal<String> lastSignInBody = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> resubmitted = new ThreadLocal<>();

    /** Injected at the start of checkLogin. */
    public static void reset() {
        lastSignInBody.remove();
        resubmitted.remove();
    }

    /** Injected before the POST to /ap/signin, with its form body. */
    public static void rememberSignInBody(String body) {
        lastSignInBody.set(body);
    }

    /**
     * Injected after the response of the POST to /ap/signin.
     *
     * @return the body to post to /ap/signin again, or null to keep the original behavior.
     */
    public static String nextSignInBody(String page) {
        if (Boolean.TRUE.equals(resubmitted.get())) return null;

        String body = classicSignInBody(page, lastSignInBody.get());
        if (body != null) resubmitted.set(true);
        return body;
    }

    /**
     * @param page         HTML of the response.
     * @param previousBody form body that was posted, with URL encoded email and password.
     * @return the body of the classic sign-in form of the page, or null if the page has none.
     */
    static String classicSignInBody(String page, String previousBody) {
        if (page == null || previousBody == null) return null;

        Matcher form = SIGN_IN_FORM.matcher(page);
        if (!form.find()) return null;
        String formHtml = form.group(1);
        // The unified claim page also has a signIn form, but without workflowState.
        if (!formHtml.contains("workflowState")) return null;

        String email = parameter(previousBody, "email");
        String password = parameter(previousBody, "password");
        if (email == null || password == null) return null;

        StringBuilder body = new StringBuilder();
        Matcher input = INPUT.matcher(formHtml);
        while (input.find()) {
            String type = null, name = null, value = "";
            Matcher attribute = ATTRIBUTE.matcher(input.group());
            while (attribute.find()) {
                String attributeValue = attribute.group(2) != null ? attribute.group(2) : attribute.group(3);
                switch (attribute.group(1)) {
                    case "type": type = attributeValue; break;
                    case "name": name = attributeValue; break;
                    default: value = attributeValue; break;
                }
            }
            if (!"hidden".equals(type) || name == null) continue;
            append(body, encode(name), encode(unescapeHtml(value)));
        }
        append(body, "email", email);
        append(body, "password", password);
        append(body, "rememberMe", "true");
        return body.toString();
    }

    /** @return the raw (still URL encoded) value of a parameter of a form body. */
    private static String parameter(String body, String name) {
        for (String pair : body.split("&")) {
            if (pair.startsWith(name + "=")) return pair.substring(name.length() + 1);
        }
        return null;
    }

    private static void append(StringBuilder body, String name, String value) {
        if (body.length() > 0) body.append('&');
        body.append(name).append('=').append(value);
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String unescapeHtml(String value) {
        return value.replace("&quot;", "\"").replace("&#39;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
    }
}
