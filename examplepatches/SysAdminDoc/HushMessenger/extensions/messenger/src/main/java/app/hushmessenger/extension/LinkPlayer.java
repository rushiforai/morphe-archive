package app.hushmessenger.extension;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reads a tapped link and says whether it is a video page one of the four platforms will play on its own, and if it is,
 * which page to load (#188). Nothing here fetches a stream: each platform publishes an embed of its own, meant to be
 * put in a frame by anyone, and that embed is all Hush loads. The one page read is a Facebook share link's, once and
 * without cookies, since Facebook's frame plays a video only from the address that page names (#330, FacebookShare).
 * A link that doesn't match one of the shapes below is never touched, so Messenger opens it the way it always did.
 *
 * <p>Short links (youtu.be aside, where the code is the whole path) are left alone on purpose. vm.tiktok.com and
 * fb.watch only say which video they mean after the server answers, and a round trip before the tap does anything
 * would leave the user staring at a chat wondering whether their tap registered.
 */
final class LinkPlayer {
    static final String KEY = "link_player";

    private LinkPlayer() {}

    /** YouTube's ids are eleven characters of its own alphabet, which is what keeps a channel or playlist link out. */
    private static final Pattern YOUTUBE_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    /** TikTok numbers its videos. */
    private static final Pattern TIKTOK_ID = Pattern.compile("[0-9]{6,25}");
    /** The same number in base 36 behind an "e", the way Messenger's own preview cards write it (#246). */
    private static final Pattern TIKTOK_SHORT_ID = Pattern.compile("e[0-9a-z]{4,13}");
    /** Instagram's shortcode, the part of the address after /p/, /reel/ or /tv/. */
    private static final Pattern INSTAGRAM_CODE = Pattern.compile("[A-Za-z0-9_-]{5,30}");
    private static final List<String> INSTAGRAM_KINDS = Arrays.asList("p", "reel", "reels", "tv");
    /** Facebook numbers its videos too, and its newer share links use a short code instead. */
    private static final Pattern FACEBOOK_ID = Pattern.compile("[0-9]{6,25}");
    private static final Pattern FACEBOOK_SHARE = Pattern.compile("[A-Za-z0-9_-]{5,40}");

    static final String YOUTUBE = "YouTube";
    static final String TIKTOK = "TikTok";
    static final String INSTAGRAM = "Instagram";
    static final String FACEBOOK = "Facebook";

    /**
     * YouTube's privacy host, which it publishes for exactly this and which doesn't set its cookies until you play.
     * Some phones and routers block it by name, so a load that fails there is tried once on the ordinary host rather
     * than leaving a blank frame.
     */
    static final String YOUTUBE_HOST = "https://www.youtube-nocookie.com";
    static final String YOUTUBE_FALLBACK_HOST = "https://www.youtube.com";

    /** What a link turns into. [page] is loaded in the frame, and [link] is still what the platform button opens. */
    static final class Embed {
        final String platform;
        final String page;
        final String host;
        final String fallbackPage;
        /** Hush draws the play, replay and full-screen controls itself. Only YouTube's embed answers to them. */
        final boolean ownControls;
        /**
         * The embed plays in a frame on a page of Hush's own rather than being the page itself, the way the sites mean
         * their embeds to be used. YouTube's is, for its buttons, and Facebook's is, since as the page itself its video
         * played with sound and no picture on some phones while YouTube's framed one showed (#246). TikTok's is, since
         * its player says what went wrong only to the page around it (#330).
         */
        final boolean framed;
        /**
         * The link is a Facebook share code, which the frame answers with "Video Unavailable" (#330). The window reads
         * which video the code stands for first, and [page] waits until then.
         */
        final boolean lookup;

        Embed(String platform, String page, String host, String fallbackPage, boolean ownControls, boolean framed) {
            this(platform, page, host, fallbackPage, ownControls, framed, false);
        }

        Embed(String platform, String page, String host, String fallbackPage, boolean ownControls, boolean framed,
              boolean lookup) {
            this.platform = platform;
            this.page = page;
            this.host = host;
            this.fallbackPage = fallbackPage;
            this.ownControls = ownControls;
            this.framed = framed;
            this.lookup = lookup;
        }
    }

    /** Whether [link] is a web address, http or https in any case, the only kind the player plays or hands on. */
    static boolean web(Uri link) {
        String scheme = link == null ? null : link.getScheme();
        return scheme != null && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"));
    }

    /** The link's host without the prefix that only says which size of the site it is. */
    static String host(Uri link) {
        String host = link == null ? null : link.getHost();
        if (host == null) return "";
        host = host.toLowerCase(Locale.ROOT);
        for (String prefix : new String[] {"www.", "m.", "web.", "mobile."}) {
            if (host.startsWith(prefix)) {
                host = host.substring(prefix.length());
                break;
            }
        }
        return host;
    }

    /** The path split on slashes, with the empty pieces the leading and trailing slashes leave dropped. */
    private static List<String> segments(Uri link) {
        String path = link == null ? null : link.getPath();
        if (path == null || path.isEmpty()) return java.util.Collections.emptyList();
        String[] parts = path.split("/");
        java.util.ArrayList<String> kept = new java.util.ArrayList<>(parts.length);
        for (String part : parts) if (!part.isEmpty()) kept.add(part);
        return kept;
    }

    private static String query(Uri link, String name) {
        try {
            return link.getQueryParameter(name);
        } catch (RuntimeException notAHierarchicalUri) {
            // An opaque link like a mailto: has no query to read, which is an answer of no rather than a failure.
            return null;
        }
    }

    private static boolean matches(Pattern pattern, String value) {
        return value != null && pattern.matcher(value).matches();
    }

    /** The page that plays [link], or null when it isn't one of the four platforms' video pages. */
    static Embed embedFor(Uri link) {
        if (!web(link)) return null;
        String host = host(link);
        List<String> path = segments(link);
        if (host.equals("youtube.com") || host.equals("music.youtube.com")) return youtube(path, query(link, "v"));
        if (host.equals("youtu.be")) return youtube(java.util.Collections.<String>emptyList(), path.isEmpty() ? null : path.get(0));
        if (host.equals("tiktok.com")) return tiktok(path);
        if (host.equals("instagram.com") || host.equals("instagr.am")) return instagram(path);
        if (host.equals("facebook.com") || host.equals("fb.com")) return facebook(link, path);
        return null;
    }

    /** /watch?v=, /shorts/, /live/, /embed/ and a youtu.be code all name one video. A channel or playlist doesn't. */
    private static Embed youtube(List<String> path, String watching) {
        String id = watching;
        if (id == null && path.size() >= 2 && Arrays.asList("shorts", "live", "embed", "v").contains(path.get(0))) id = path.get(1);
        if (!matches(YOUTUBE_ID, id)) return null;
        // No related videos at the end, no keyboard controls, and the frame's own buttons off since Hush draws them.
        String tail = "/embed/" + id + "?enablejsapi=1&playsinline=1&controls=0&rel=0&modestbranding=1&fs=0&disablekb=1";
        return new Embed(YOUTUBE, YOUTUBE_HOST + tail, YOUTUBE_HOST, YOUTUBE_FALLBACK_HOST + tail, true, true);
    }

    /**
     * /@someone/video/<number>, and /v/<number>.html as the older shape. The page is TikTok's Embed Player, the one its
     * developer pages document and its own embed code hands out now. It starts playing by itself, unlike the older
     * /embed/v2/ page, and tells the page around it when TikTok won't play the video there (#330).
     */
    private static Embed tiktok(List<String> path) {
        String id = null;
        if (path.size() >= 3 && path.get(0).startsWith("@") && path.get(1).equals("video")) id = tiktokNumber(path.get(2));
        else if (path.size() >= 2 && path.get(0).equals("v")) id = path.get(1).replace(".html", "");
        if (!matches(TIKTOK_ID, id)) return null;
        String host = "https://www.tiktok.com";
        return new Embed(TIKTOK, host + "/player/v1/" + id + "?autoplay=1&rel=0", host, null, false, true);
    }

    /** The video's number, from the plain number or from the base 36 one Messenger's cards carry. */
    private static String tiktokNumber(String id) {
        if (!matches(TIKTOK_SHORT_ID, id)) return id;
        try {
            long number = Long.parseLong(id.substring(1), 36);
            return number > 0 ? Long.toString(number) : null;
        } catch (NumberFormatException tooBig) {
            return null;
        }
    }

    /**
     * /p/, /reel/, /reels/ and /tv/ each take the embed suffix. A profile or a story doesn't have one. Messenger's own
     * cards put the account first, /someone/reel/<code>/, which is the same post (#246).
     */
    private static Embed instagram(List<String> path) {
        if (path.size() >= 3 && !INSTAGRAM_KINDS.contains(path.get(0)) && INSTAGRAM_KINDS.contains(path.get(1))) path = path.subList(1, path.size());
        if (path.size() < 2 || !INSTAGRAM_KINDS.contains(path.get(0))) return null;
        if (!matches(INSTAGRAM_CODE, path.get(1))) return null;
        String kind = path.get(0).equals("reels") ? "reel" : path.get(0);
        String host = "https://www.instagram.com";
        return new Embed(INSTAGRAM, host + "/" + kind + "/" + path.get(1) + "/embed/", host, null, false, false);
    }

    /**
     * Facebook's video frame takes the whole address rather than an id, so the shape check is what keeps an ordinary
     * Facebook link out of it: /watch with a v, /reel/<number>, /<page>/videos/<number> (with the title in between or
     * not) and the newer /share/v/ and /share/r/ codes. The frame doesn't take a share code (#330), so those are marked
     * for the window to look up first. Stories have no frame of their own and are left to Messenger.
     */
    private static Embed facebook(Uri link, List<String> path) {
        boolean video = false;
        boolean share = false;
        if (!path.isEmpty() && path.get(0).equals("watch")) video = matches(FACEBOOK_ID, query(link, "v"));
        else if (path.size() >= 2 && path.get(0).equals("reel")) video = matches(FACEBOOK_ID, path.get(1));
        else if (path.size() >= 2 && path.get(0).equals("videos")) video = matches(FACEBOOK_ID, path.get(1));
        else if (path.size() >= 3 && path.get(1).equals("videos"))
            video = matches(FACEBOOK_ID, path.get(2)) || (path.size() >= 4 && matches(FACEBOOK_ID, path.get(3)));
        else if (path.size() >= 3 && path.get(0).equals("share") && Arrays.asList("v", "r").contains(path.get(1)))
            video = share = matches(FACEBOOK_SHARE, path.get(2));
        if (!video) return null;
        String host = "https://www.facebook.com";
        String page = host + "/plugins/video.php?href=" + Uri.encode(link.toString()) + "&show_text=false&autoplay=true";
        return new Embed(FACEBOOK, page, host, null, false, true, share);
    }

    /**
     * The frame for the address a Facebook share link's page named (#330), or null when that address isn't one of
     * Facebook's video pages: a share code can stand for a post, a photo or a page as well.
     */
    static Embed facebookVideo(String address) {
        if (address == null) return null;
        Uri found = Uri.parse(address);
        if (!"https".equalsIgnoreCase(found.getScheme()) || !host(found).equals("facebook.com")) return null;
        Embed embed = facebook(found, segments(found));
        return embed == null || embed.lookup ? null : embed;
    }

    /**
     * Puts [link] up in the player over [context]. Answers no, and leaves the tap to Messenger, when the link isn't a
     * video page or the player couldn't reach the screen, so a link is never swallowed by a window that didn't open.
     */
    static boolean play(Context context, Uri link) {
        Embed embed = embedFor(link);
        if (embed == null) return false;
        return LinkPlayerSheet.show(context, link, embed);
    }

    /** The apps a link on [link]'s site opens in, best first, or none when it isn't one of the four platforms. */
    static List<String> appsFor(Uri link) {
        String host = host(link);
        if (host.equals("facebook.com") || host.equals("fb.com") || host.equals("fb.watch"))
            return Arrays.asList("com.facebook.katana");
        if (host.equals("instagram.com") || host.equals("instagr.am")) return Arrays.asList("com.instagram.android");
        if (host.equals("tiktok.com") || host.endsWith(".tiktok.com"))
            return Arrays.asList("com.zhiliaoapp.musically", "com.ss.android.ugc.trill");
        if (host.equals("youtube.com") || host.equals("youtu.be")) return Arrays.asList("com.google.android.youtube");
        return java.util.Collections.emptyList();
    }

    /**
     * [open] sent to the first screen of the first of its site's apps that takes it, or null when none on the phone does
     * (#269). A patched app is signed by whoever patched it, so Android doesn't count it as the site's own and sends a
     * plain link to the browser, where a friends-only video asks for a login. Facebook also has two screens for a link,
     * and naming one keeps Android from asking which.
     */
    static Intent inApp(PackageManager packages, Intent open) {
        for (String app : appsFor(open.getData())) {
            Intent candidate = new Intent(open).setPackage(app);
            List<ResolveInfo> screens = packages.queryIntentActivities(candidate, PackageManager.MATCH_DEFAULT_ONLY);
            if (screens == null || screens.isEmpty() || screens.get(0).activityInfo == null) continue;
            ActivityInfo screen = screens.get(0).activityInfo;
            return candidate.setClassName(screen.packageName, screen.name);
        }
        return null;
    }
}
