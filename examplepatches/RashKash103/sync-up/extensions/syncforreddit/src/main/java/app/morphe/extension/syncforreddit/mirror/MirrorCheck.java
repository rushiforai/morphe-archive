package app.morphe.extension.syncforreddit.mirror;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.http.ArchiveRequests;

/**
 * Asking the instance whether it is there, which is the one thing a reader cannot tell from the
 * settings screen.
 *
 * <p>Everything about this feature fails the same way from the outside — a post that will not
 * show — and the reasons are all different: the address is wrong, the server is not running, the
 * password is wrong, the certificate is not the one it wanted. Asking once, on purpose, from a
 * row that says what came back separates those out before a reader goes looking at posts.
 *
 * <p>What it asks for is the site's own cheapest endpoint — Kittygram's `/api/info`, which
 * answers JSON naming the instance's own version. It has to cost the instance nothing and say
 * plainly that it is the right kind of server, without spending any of its rate limit.
 */
public final class MirrorCheck {
    /** Long enough for a server waking up, short enough to wait out while looking at the row. */
    private static final int LONG_ENOUGH = 10000;

    private MirrorCheck() {}

    /** @return What to put on the row, in a few words a reader can act on. */
    public static String tryIt(MirrorSite site) {
        String instance = MirrorAddress.instance(site);
        if (instance == null || instance.isEmpty()) {
            return "No address set yet";
        }
        String asked = instance + site.checkPath();
        try {
            Map<String, String> headers = new HashMap<>(1);
            String authorization = MirrorServer.authorization(site);
            if (authorization != null) {
                headers.put("Authorization", authorization);
            }
            ArchiveRequests.Said said = ArchiveRequests.getEvenIfRefused(
                    asked, "application/json", LONG_ENOUGH, headers.isEmpty() ? null : headers);

            if (said.answered()) {
                // It answers its own version, which is worth showing: it is the one thing that
                // says this is the right front end rather than something else at that address.
                String version = between(said.body, "\"version\":\"", "\"");
                return version == null
                        ? "Answered. It is there and talking"
                        : "Answered. " + site.frontEnd() + " " + version;
            }

            switch (said.code) {
                case 401:
                case 403:
                    return MirrorServer.asksForAPassword(site)
                            ? "Refused the password. Check the username and password"
                            : "Asked for a password. Turn that on above and fill it in";
                case 404:
                    return "Answered, but not as a " + site.frontEnd() + ". Check the address";
                case 502:
                case 503:
                case 504:
                    return "Reached something, but not the instance behind it. Is it running?";
                default:
                    return "Answered " + said.code;
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "mirror: could not reach " + asked + ": " + ex);
            String said = String.valueOf(ex);
            if (said.contains("SSLHandshakeException") || said.contains("CertPath")) {
                return MirrorServer.asksForACertificate(site)
                        ? "Would not take the certificate. Check it and its password"
                        : "Wanted a certificate. Turn that on below and attach one";
            }
            if (said.contains("UnknownHostException")) {
                return "Could not find that host. Check the address";
            }
            return "Could not be reached on this network";
        }
    }

    /** @return What sits between the two, or null where either is not there. */
    private static String between(String said, String after, String before) {
        if (said == null) {
            return null;
        }
        int from = said.indexOf(after);
        if (from < 0) {
            return null;
        }
        from += after.length();
        int to = said.indexOf(before, from);
        return to < 0 ? null : said.substring(from, to);
    }
}
