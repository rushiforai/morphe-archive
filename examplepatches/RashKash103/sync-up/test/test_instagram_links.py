# /// script
# requires-python = ">=3.9"
# dependencies = []
# ///
"""Check what a mirrored Instagram post hands out, offline, with a JDK alone.

Usage: uv run test/test_instagram_links.py [--java-home /path/to/jdk]

Two of these are privacy guarantees rather than conveniences, which is why they are checked
here rather than only on a device: an address of ours names a post Reddit has never had, and a
picture's address names the server the reader runs. Both are handed out by Sync's own share and
copy, and an emulator under load is a poor place to prove something that must always hold.

The stubs below exist only in a temporary directory and are never packaged. Every stub method
throws, so a stub that is reached is a test that is wrong about what it is measuring.
"""

import argparse
import os
from pathlib import Path
import shutil
import subprocess
import tempfile


STUBS = {
    "android/view/View.java": """
package android.view;
public class View {}
""",
    "app/morphe/extension/syncforreddit/ui/ScreenMap.java": """
package app.morphe.extension.syncforreddit.ui;
public class ScreenMap<K, V> extends java.util.WeakHashMap<K, V> {}
""",
    "app/morphe/extension/syncforreddit/settings/StyleLocks.java": """
package app.morphe.extension.syncforreddit.settings;
public final class StyleLocks {
    static Object locked(android.content.SharedPreferences settings, String key) { return null; }
}
""",
    "androidx/annotation/NonNull.java": """
package androidx.annotation;
public @interface NonNull {}
""",
    "androidx/annotation/Nullable.java": """
package androidx.annotation;
public @interface Nullable {}
""",
    "app/morphe/extension/shared/Logger.java": """
package app.morphe.extension.shared;
public class Logger {
    public interface LogMessage { String buildMessageString(); }
    public static void printDebug(LogMessage message) {}
    public static void printInfo(LogMessage message) {}
    public static void printInfo(LogMessage message, Throwable error) {}
}
""",
    "app/morphe/extension/shared/Utils.java": """
package app.morphe.extension.shared;
public class Utils {
    // A real one, so that anything reading the reader's own settings can be tested rather than
    // quietly answering null. Nothing here touches a device: it is a map.
    private static final android.content.Context THE_ONE = new android.content.Context();
    public static android.content.Context getContext() { return THE_ONE; }
    public static void runOnMainThread(Runnable runnable) { throw new AssertionError(); }
}
""",
    "android/content/Context.java": """
package android.content;
public class Context {
    public static final int MODE_PRIVATE = 0;
    private static final java.util.Map<String, java.util.Map<String, String>> FILES =
            new java.util.HashMap<>();
    public SharedPreferences getSharedPreferences(String name, int mode) {
        final java.util.Map<String, String> held =
                FILES.computeIfAbsent(name, which -> new java.util.HashMap<>());
        return new SharedPreferences() {
            public String getString(String key, String fallback) {
                String there = held.get(key);
                return there == null ? fallback : there;
            }
            public boolean getBoolean(String key, boolean fallback) {
                String there = held.get(key);
                return there == null ? fallback : Boolean.parseBoolean(there);
            }
            public int getInt(String key, int fallback) {
                String there = held.get(key);
                return there == null ? fallback : Integer.parseInt(there);
            }
            public boolean contains(String key) {
                return held.containsKey(key);
            }
            public java.util.Map<String, ?> getAll() {
                return held;
            }
            public void registerOnSharedPreferenceChangeListener(
                    OnSharedPreferenceChangeListener told) {
                throw new AssertionError();
            }
            public Editor edit() {
                return new Editor() {
                    public Editor putString(String key, String value) {
                        held.put(key, value);
                        return this;
                    }
                    public Editor putBoolean(String key, boolean value) {
                        held.put(key, Boolean.toString(value));
                        return this;
                    }
                    public Editor remove(String key) {
                        held.remove(key);
                        return this;
                    }
                    public void apply() {}
                };
            }
        };
    }
}
""",
    "android/content/SharedPreferences.java": """
package android.content;
public interface SharedPreferences {
    String getString(String key, String fallback);
    boolean getBoolean(String key, boolean fallback);
    int getInt(String key, int fallback);
    boolean contains(String key);
    java.util.Map<String, ?> getAll();
    void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener told);
    Editor edit();
    interface Editor {
        Editor putString(String key, String value);
        Editor putBoolean(String key, boolean value);
        Editor remove(String key);
        void apply();
    }
    interface OnSharedPreferenceChangeListener {
        void onSharedPreferenceChanged(SharedPreferences changed, String key);
    }
}
""",
    # The gate on the mirror reads the switch out of Sync's own settings, and Sync keeps one
    # file per account. None of this is reached by what is under test; a stub that is reached
    # is a test that is wrong about what it is measuring, so every one of these throws.
    "android/preference/PreferenceManager.java": """
package android.preference;
public class PreferenceManager {
    public static android.content.SharedPreferences getDefaultSharedPreferences(
            android.content.Context context) {
        throw new AssertionError();
    }
}
""",
    "t7/z.java": """
package t7;
public final class z {
    // Sync keeps one set of settings per account and names the file after the account. Named
    // here so the switch the mirror is gated on can be set, which is the whole reason the
    // settings are reachable from these checks at all.
    public static boolean i() { return true; }
    public static String a() { return "an-account"; }
    public static android.content.SharedPreferences c() { throw new AssertionError(); }
}
""",
    # Encoding is the real thing's job and this only has to be reversible enough to match what
    # the instance is asked for, so the few characters that matter in an Instagram address are
    # escaped and the rest left alone.
    "android/net/Uri.java": """
package android.net;
public class Uri {
    private final String raw;
    private Uri(String raw) { this.raw = raw; }
    // Enough of one to tell an address that could be an instance from one that could not:
    // a scheme this bundle will talk, and a host to talk it to.
    public static Uri parse(String address) { return new Uri(address); }
    public String getScheme() {
        int at = raw == null ? -1 : raw.indexOf("://");
        return at < 0 ? null : raw.substring(0, at);
    }
    public String getHost() {
        int at = raw == null ? -1 : raw.indexOf("://");
        if (at < 0) return null;
        String rest = raw.substring(at + 3);
        int end = rest.length();
        for (String stop : new String[]{"/", "?", "#"}) {
            int where = rest.indexOf(stop);
            if (where >= 0 && where < end) end = where;
        }
        String host = rest.substring(0, end);
        int colon = host.indexOf(':');
        if (colon >= 0) host = host.substring(0, colon);
        return host.isEmpty() ? null : host;
    }
    /** The two-argument form, which keeps whatever is named as allowed. */
    public static String encode(String raw, String allow) {
        if (raw == null) return null;
        StringBuilder out = new StringBuilder();
        for (int each = 0; each < raw.length(); each++) {
            char letter = raw.charAt(each);
            boolean plain = (letter >= 'a' && letter <= 'z') || (letter >= 'A' && letter <= 'Z')
                    || (letter >= '0' && letter <= '9') || "-_.~".indexOf(letter) >= 0
                    || (allow != null && allow.indexOf(letter) >= 0);
            if (plain) {
                out.append(letter);
            } else {
                out.append('%').append(String.format("%02X", (int) letter));
            }
        }
        return out.toString();
    }

    public static String encode(String raw) {
        if (raw == null) return null;
        StringBuilder out = new StringBuilder();
        for (int each = 0; each < raw.length(); each++) {
            char letter = raw.charAt(each);
            boolean plain = (letter >= 'a' && letter <= 'z') || (letter >= 'A' && letter <= 'Z')
                    || (letter >= '0' && letter <= '9') || "-_.~".indexOf(letter) >= 0;
            if (plain) {
                out.append(letter);
            } else {
                out.append('%').append(String.format("%02X", (int) letter));
            }
        }
        return out.toString();
    }
}
""",
    "com/laurencedawson/reddit_sync/ui/activities/CasualActivity.java": """
package com.laurencedawson.reddit_sync.ui.activities;
import android.content.Context;

/**
 * Stands in for the app's own way of opening a profile by name. The real one starts an
 * activity; what matters offline is which handle it would be handed, so the last one is
 * remembered and nothing is started.
 */
public class CasualActivity {
    public static String opened;

    public static void e1(Context context, String named) {
        opened = named;
    }
}
""",
    "okhttp3/HttpUrl.java": """
package okhttp3;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
public final class HttpUrl {
    private final URI parsed;
    private HttpUrl(URI parsed) { this.parsed = parsed; }
    public static HttpUrl parse(String address) {
        try {
            URI uri = new URI(address);
            return uri.getHost() == null ? null : new HttpUrl(uri);
        } catch (Exception ex) {
            return null;
        }
    }
    public String host() { return parsed.getHost(); }
    public List<String> pathSegments() {
        // As okhttp does, which matters: a trailing slash leaves an empty last segment, so
        // "/nasa/" is two segments and not one. A stub that tidied them away was why a check
        // on the count passed here and failed on a device.
        List<String> segments = new ArrayList<>();
        String path = parsed.getPath() == null ? "" : parsed.getPath();
        if (path.startsWith("/")) path = path.substring(1);
        if (path.isEmpty()) return segments;
        for (String each : path.split("/", -1)) {
            segments.add(each);
        }
        return segments;
    }
}
""",
}


TEST = """
package app.morphe.extension.syncforreddit.http.instagram;

import android.content.Context;

import com.laurencedawson.reddit_sync.ui.activities.CasualActivity;

/** Checks what is handed out, and what an address of ours is read back as. */
public class InstagramLinksTest {
    private static int failures;

    private static void check(String what, Object got, Object wanted) {
        if (got == null ? wanted == null : got.equals(wanted)) {
            System.out.println("  ok   " + what);
        } else {
            failures++;
            System.out.println("  FAIL " + what);
            System.out.println("       wanted: " + wanted);
            System.out.println("       got:    " + got);
        }
    }

    public static void main(String[] args) {
        String instance = "http://192.168.1.9:8080";
        String shortcode = "Df-NlR0PjmN";
        String id = Instagram.idFor(shortcode);

        System.out.println("Naming");
        check("a shortcode survives being written into an id",
                Instagram.shortcodeIn(id), shortcode);
        check("and so does one with both of Instagram's own extra letters",
                Instagram.shortcodeIn(Instagram.idFor("a-b_cD9")), "a-b_cD9");
        check("a comment of ours answers with its thread",
                Instagram.shortcodeIn(Instagram.commentIdFor(shortcode, 7)), shortcode);
        check("an ordinary Reddit id is not ours", Instagram.shortcodeIn("1y8uprc"), null);
        check("and neither is one that merely starts the same way",
                Instagram.shortcodeIn("iguana"), null);
        check("nor one whose letters are not an address",
                Instagram.shortcodeIn("ig2020"), null);

        System.out.println("Reading a link");
        check("a post", InstagramLinks.postIn("https://www.instagram.com/p/" + shortcode + "/"),
                shortcode);
        check("a post under its author",
                InstagramLinks.postIn("https://instagram.com/nasa/p/" + shortcode), shortcode);
        check("a reel", InstagramLinks.postIn("https://www.instagram.com/reel/" + shortcode + "/"),
                shortcode);
        check("a profile is not a post",
                InstagramLinks.postIn("https://www.instagram.com/nasa/"), null);
        check("but it is an account",
                InstagramLinks.profileIn("https://www.instagram.com/nasa/"), "nasa");
        check("a post is not an account",
                InstagramLinks.profileIn("https://www.instagram.com/p/" + shortcode + "/"), null);
        check("and neither is a path Instagram keeps for itself",
                InstagramLinks.profileIn("https://www.instagram.com/explore/"), null);
        check("and neither is somebody else's host",
                InstagramLinks.postIn("https://instagram.com.example.test/p/" + shortcode), null);

        System.out.println("Opening an account in the app");
        // There is no address that reaches a mirrored feed, so a tapped account is opened by
        // name instead. What matters is that only an account is taken, and that the handle
        // handed over carries the `@` that keeps it from being read as a Reddit one.
        // Only asked once an instance is set, so a reader without the feature keeps the
        // behaviour they had — which is that the address goes to Instagram's own app.
        check("with no instance set, the tap is left to Sync",
                InstagramLinks.opensAccount(new Context(), "https://www.instagram.com/nasa/"),
                false);
        Instagram.setInstance(instance);
        CasualActivity.opened = null;
        check("an account is opened rather than handed out",
                InstagramLinks.opensAccount(new Context(), "https://www.instagram.com/nasa/"),
                true);
        check("by the name Sync opens a profile with",
                CasualActivity.opened, "@nasa");
        CasualActivity.opened = null;
        check("a post is left to Sync",
                InstagramLinks.opensAccount(
                        new Context(), "https://www.instagram.com/p/" + shortcode + "/"),
                false);
        check("and nothing was opened",
                CasualActivity.opened, null);
        check("a path Instagram keeps for itself is left to Sync",
                InstagramLinks.opensAccount(new Context(), "https://www.instagram.com/explore/"),
                false);
        check("somebody else's host is left to Sync",
                InstagramLinks.opensAccount(
                        new Context(), "https://instagram.com.example.test/nasa/"),
                false);

        // A username may hold a period and a post's shortcode may not, and checking an address
        // against the shortcode's alphabet left every handle with one in it to open in a
        // browser — measured on a device, where @majorly.mc opened one and @paramountplus did
        // not. The hyphen goes the other way: a shortcode may hold one and a username may not.
        CasualActivity.opened = null;
        check("a handle with a period in it is opened in the app",
                InstagramLinks.opensAccount(
                        new Context(), "https://www.instagram.com/majorly.mc/"),
                true);
        check("by the name Sync opens a profile with",
                CasualActivity.opened, "@majorly.mc");
        CasualActivity.opened = null;
        check("so is one with several",
                InstagramLinks.opensAccount(new Context(), "https://www.instagram.com/a.b.c/"),
                true);
        CasualActivity.opened = null;
        check("and one with an underscore and a digit",
                InstagramLinks.opensAccount(new Context(), "https://www.instagram.com/a_1/"),
                true);
        CasualActivity.opened = null;
        check("a name ending in a period is not a username",
                InstagramLinks.opensAccount(new Context(), "https://www.instagram.com/nasa./"),
                false);
        check("nor one with two periods running",
                InstagramLinks.opensAccount(new Context(), "https://www.instagram.com/a..b/"),
                false);
        check("nor one too long to be one",
                InstagramLinks.opensAccount(
                        new Context(), "https://www.instagram.com/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa/"),
                false);
        check("and nothing was opened for any of those",
                CasualActivity.opened, null);
        check("and so is a Reddit profile",
                InstagramLinks.opensAccount(
                        new Context(), "https://www.reddit.com/user/nasa/"),
                false);
        check("nothing at all is left to Sync",
                InstagramLinks.opensAccount(new Context(), null), false);
        Instagram.setInstance(null);

        System.out.println("Handing it out");
        String ours = "https://www.reddit.com/r/instagram/comments/" + id + "/_/";
        String instagram = "https://www.instagram.com/p/" + shortcode + "/";
        check("a thread of ours becomes Instagram's own address",
                InstagramLinks.outwards(ours), instagram);
        check("wherever it sits in what is being shared",
                InstagramLinks.outwards("Look at this: " + ours + " isn't it good"),
                "Look at this: " + instagram + " isn't it good");
        check("a comment of ours too",
                InstagramLinks.outwards(
                        "https://www.reddit.com/r/instagram/comments/" + id + "z3/"),
                instagram);
        check("an ordinary Reddit address is left alone",
                InstagramLinks.outwards("https://www.reddit.com/r/pics/comments/1y8uprc/_/"),
                "https://www.reddit.com/r/pics/comments/1y8uprc/_/");
        check("and so is text carrying no address at all",
                InstagramLinks.outwards("nothing to see"), "nothing to see");

        System.out.println("Keeping the reader's own server out of it");
        String picture = "https://scontent.cdninstagram.com/v/t51/919504392_n.jpg?stp=dst&oe=6B13";
        String proxied = Instagram.mediaAt(instance, picture, shortcode);
        check("a picture is served by the instance", proxied.startsWith(instance), true);
        check("and names the post it belongs to", proxied.contains("sync-up-p="), true);
        check("so handing it out names Instagram instead",
                InstagramLinks.outwards(proxied), instagram);
        check("even with words around it",
                InstagramLinks.outwards("see " + proxied), "see " + instagram);
        check("a picture that is not ours is left alone",
                InstagramLinks.outwards("https://i.redd.it/abc.jpg"),
                "https://i.redd.it/abc.jpg");

        System.out.println("What Sync draws by");
        check("the address *ends* in the kind of file it is",
                proxied.endsWith(".jpg"), true);
        check("and still names its post",
                proxied.contains("sync-up-p=" + shortcode), true);
        check("an mp4 says so",
                Instagram.mediaAt(instance, "https://scontent.cdninstagram.com/a/b.mp4?x=1",
                        shortcode).endsWith(".mp4"), true);
        check("and something unexpected is treated as a picture",
                Instagram.mediaAt(instance, "https://scontent.cdninstagram.com/a/b.bin",
                        shortcode).endsWith(".jpg"), true);

        System.out.println("What counts as an instance");
        check("a bare host is taken as https", Instagram.tidy("kittygr.am"),
                "https://kittygr.am");
        check("a scheme that was typed is kept", Instagram.tidy("http://192.168.1.9:8080"),
                "http://192.168.1.9:8080");
        check("a trailing slash is not part of it", Instagram.tidy("https://kittygr.am/"),
                "https://kittygr.am");
        check("nothing is nothing", Instagram.tidy("   "), null);
        check("and an address carrying a path is not an instance",
                Instagram.tidy("https://kittygr.am/p/abc"), null);

        System.out.println("Whether an address is the reader's own");
        check("with no instance set, nothing is",
                Instagram.isOurAddress("http://192.168.1.9:8080/p/abc"), false);
        Instagram.setInstance(instance);
        check("a picture served by the instance is",
                Instagram.isOurAddress(Instagram.mediaAt(instance, picture, shortcode)), true);
        check("and so is its own page", Instagram.isOurAddress(instance + "/p/" + shortcode),
                true);
        check("Instagram's own address is not",
                Instagram.isOurAddress("https://www.instagram.com/p/" + shortcode + "/"), false);
        check("a host that merely looks like it is not",
                Instagram.isOurAddress("http://192.168.1.9:8081/p/abc"), false);
        check("nor one that only begins with the same characters",
                Instagram.isOurAddress(instance + ".example.com/p/abc"), false);
        check("nothing is not", Instagram.isOurAddress(null), false);
        Instagram.setInstance(null);
        check("and once it is unset, nothing is again",
                Instagram.isOurAddress(instance + "/p/" + shortcode), false);

        if (failures > 0) {
            throw new AssertionError(failures + " failed");
        }
        System.out.println("All good");
    }
}
"""


X_TEST = r"""
package app.morphe.extension.syncforreddit.http.x;

import app.morphe.extension.syncforreddit.mirror.MirrorAddress;

/**
 * The same promise for X as the one above it keeps for Instagram: nothing this bundle hands
 * out may say where the reader's own server is.
 *
 * <p>A mirrored post's pictures and video are served by that server, and Sync's own
 * <i>Copy link</i> and <i>Share</i> hand an address out as readily as a browser would. An
 * address on it tells whoever receives it that the reader self-hosts and where -- which is
 * exactly the thing a front end exists to avoid saying.
 */
public final class XLinksTest {
    private static int checks;

    public static void main(String[] args) {
        String instance = "https://shitter.example";
        MirrorAddress.setInstance(XSite.IT, instance);

        // Anything on the reader's own server is handed out as X's own address instead.
        String media = instance + "/pic/media%2FabcDEF.jpg";
        check(!XLinks.outwardsToTheInstance(media).contains("shitter.example"),
                "A picture on the reader's own server was handed out as such");
        check(XLinks.outwardsToTheInstance(media).startsWith("https://x.com"),
                "A picture was not handed back to X: " + XLinks.outwardsToTheInstance(media));

        // And inside a sentence, which is what sharing text does.
        String said = "Look at " + instance + "/jack/status/20 for this";
        check(!XLinks.outwards(said).contains("shitter.example"),
                "The reader's own server survived inside shared text: " + XLinks.outwards(said));

        // A thread of ours is handed out as the post it mirrors rather than as our own name.
        String ours = "https://www.reddit.com/r/x/comments/" + X.idFor("20") + "/_/";
        String outwards = XLinks.outwards(ours);
        check(!outwards.contains("/r/x/comments/"),
                "A mirrored thread was handed out under our own name: " + outwards);
        check(outwards.contains("x.com"), "A mirrored thread lost its real address: " + outwards);

        // Everything else is left exactly as it was.
        for (String other : new String[] {
                "https://www.reddit.com/r/all/comments/abc123/_/",
                "https://example.com/shitter.example",
                "", "no address here at all",
        }) {
            check(other.equals(XLinks.outwards(other)),
                    "Changed something that was not ours: " + other);
        }

        // **A picture of X's own is never handed to the app.** Glide would fetch it straight
        // from X with the reader's own connection, so it is turned back into the instance's
        // `/pic/` form, which is what a profile's own picture arrives as.
        String theirs = "https://pbs.twimg.com/profile_images/1/jack_400x400.jpg";
        String routed = X.mediaAt(instance, theirs);
        check(routed.startsWith(instance + "/pic/"),
                "A picture on X's own host was not routed: " + routed);
        check(!routed.contains("pbs.twimg.com"),
                "X's own host survived the rewrite: " + routed);
        check(routed.contains("%2F"), "The path was not escaped: " + routed);

        // A path the instance already gave is made absolute, and told what it is.
        check(X.mediaAt(instance, "/pic/x.jpg").startsWith(instance + "/pic/x.jpg"),
                "A proxied path was mangled");

        // **Sync reads the kind of file off the end of the address with an `endsWith`**, and
        // the instance's own paths end in nothing it knows -- so what it did with one was draw
        // a website preview card with the whole address written across it, which on a reply
        // carrying a gif read `GIF` over the reader's own server. The ending is carried as a
        // parameter the instance ignores, and **it has to stay last**: anything appended after
        // it stops the address being media at all.
        for (String[] each : new String[][]{
                {"/pic/orig/media%2Fabc", ".jpg"},
                {"/pic/orig/media%2Fabc.png", ".png"},
                {"/video/abcdef/https%3A%2F%2Fvideo.twimg.com%2Fx.mp4%3Ftag=29", ".mp4"},
        }) {
            String ends = X.mediaAt(instance, each[0]);
            check(ends.endsWith("sync-up=" + each[1]),
                    "The ending was not last: " + ends);
            String withPost = X.mediaAt(instance, each[0], "1234567890");
            check(withPost.endsWith("sync-up=" + each[1]),
                    "The post pushed the ending off the end: " + withPost);
            check(withPost.contains("sync-up-s=1234567890"),
                    "The post it belongs to was lost: " + withPost);
        }

        // A video must say so as well, and Sync asks that by host rather than by ending -- so
        // the words it looks for are the name of a parameter, which keeps the ending last.
        String plays = X.mediaAt(instance, "/video/abc/x", "1234567890", true);
        check(plays.contains("v.redd.it"), "A video did not read as one: " + plays);
        check(plays.endsWith("sync-up=.mp4"), "The ending was not last: " + plays);
        String still = X.mediaAt(instance, "/pic/orig/media%2Fabc", "1234567890", false);
        check(!still.contains("v.redd.it"), "A picture read as a video: " + still);

        // With no instance set there is nothing of the reader's to leak, and nothing throws.
        MirrorAddress.setInstance(XSite.IT, null);
        check(media.equals(XLinks.outwardsToTheInstance(media)),
                "Rewrote an address with no instance set");

        System.out.println("Passed " + checks + " X link checks.");
    }

    private static void check(boolean passed, String failure) {
        if (!passed) {
            throw new AssertionError(failure);
        }
        checks++;
    }
}
"""


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--java-home", default=os.environ.get("JAVA_HOME"))
    args = parser.parse_args()

    def tool(name):
        executable = name + (".exe" if os.name == "nt" else "")
        found = str(Path(args.java_home) / "bin" / executable) if args.java_home else shutil.which(executable)
        if not found or not Path(found).is_file():
            raise SystemExit("Could not find " + name + "; pass --java-home or set JAVA_HOME.")
        return found

    project = Path(__file__).resolve().parent.parent
    instagram = project / "extensions/syncforreddit/src/main/java/app/morphe/extension/syncforreddit/http/instagram"

    sources = [
        instagram / "Instagram.java",
        instagram / "InstagramLinks.java",
        # The username rule lives here, so an address and a caption agree about what a
        # handle is.
        instagram / "InstagramCaptions.java",
        # The gate every injected hook asks lives in the shared mirror layer now, and is kept
        # light enough to compile here on purpose.
        instagram / "InstagramSite.java",
        instagram.parent.parent / "mirror/MirrorAddress.java",
        instagram.parent.parent / "mirror/MirrorSite.java",
        instagram.parent.parent / "mirror/MirrorSites.java",
        # The switch lives in Sync's own settings, so the gate reads them through this.
        instagram.parent.parent / "settings/SyncUpSettings.java",
        # Reached from `Instagram` for the wording of a mirrored profile's header.
        instagram.parent.parent / "mirrored/MirroredProfiles.java",
        instagram.parent.parent / "mirrored/MirroredHandles.java",
        project / "test/java/app/morphe/extension/syncforreddit/http/MirroredHandlesTest.java",
        # X keeps the same promise about the reader's own server, so it is checked the same
        # way and in the same run.
        instagram.parent.parent / "http/x/X.java",
        instagram.parent.parent / "http/x/XLinks.java",
        instagram.parent.parent / "http/x/XSite.java",
    ]
    for source in sources:
        if not source.is_file():
            raise SystemExit("Missing source: " + str(source))

    with tempfile.TemporaryDirectory(prefix="sync-up-instagram-tests-") as directory:
        temporary = Path(directory)
        classes = temporary / "classes"
        classes.mkdir()

        written = list(sources)
        for name, contents in STUBS.items():
            path = temporary / "stubs" / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(contents, encoding="utf-8")
            written.append(path)

        test = temporary / "stubs/app/morphe/extension/syncforreddit/http/instagram/InstagramLinksTest.java"
        test.parent.mkdir(parents=True, exist_ok=True)
        test.write_text(TEST, encoding="utf-8")
        written.append(test)

        xtest = temporary / "stubs/app/morphe/extension/syncforreddit/http/x/XLinksTest.java"
        xtest.parent.mkdir(parents=True, exist_ok=True)
        xtest.write_text(X_TEST, encoding="utf-8")
        written.append(xtest)

        subprocess.run([tool("javac"), "--release", "11", "-nowarn",
                        "-d", str(classes), *map(str, written)], check=True)
        subprocess.run([tool("java"), "-cp", str(classes),
                        "app.morphe.extension.syncforreddit.http.MirroredHandlesTest"],
                       check=True)
        subprocess.run([tool("java"), "-cp", str(classes),
                        "app.morphe.extension.syncforreddit.http.instagram.InstagramLinksTest"],
                       check=True)
        subprocess.run([tool("java"), "-cp", str(classes),
                        "app.morphe.extension.syncforreddit.http.x.XLinksTest"],
                       check=True)


if __name__ == "__main__":
    main()
