package tw.maps;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opens https://maps.app.goo.gl links in the patched Maps, and any Google Maps address in a text shared to it.
 *
 * Maps never declares that host: Play services claims it and hands the link to stock Maps by package
 * name, so a renamed Maps is passed over and the link ends in the browser. This asks the link where it
 * leads, without following it, and gives the answer to Maps' own link activity.
 *
 * Sharing is for what never asks which app opens it: in Chrome, "Open in Maps" of a Google result stays on the web
 * page, and that page goes on to stock Maps by name.
 */
public final class ShortLinkActivity extends Activity {
    private static final String TAG = "MapsShortLink";
    static final String SHORT_HOST = "maps.app.goo.gl";
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final int MAX_HOPS = 4;
    private static final int TIMEOUT_MS = 8000;

    private static final String GOOGLE = "google\\.(com(\\.[a-z]{2})?|co\\.[a-z]{2}|[a-z]{2}|it\\.ao|cat)";
    private static final Pattern MAPS_HOST = Pattern.compile("maps\\." + GOOGLE), WEB_HOST = Pattern.compile("(www\\.)?" + GOOGLE);
    /** Letters of any language too: some apps share a place's name as it is written. */
    private static final Pattern ADDRESS =
            Pattern.compile("(?<![\\p{Alnum}+.-])https?://[\\p{L}\\p{M}\\p{N}\\-._~:/?#\\[\\]@!$&'()*+,;=%]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern NOT_ASCII = Pattern.compile("[^\\x21-\\x7E]");
    /** Longer than any address with some text around it. */
    private static final int LONGEST_TEXT = 20_000;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        boolean shared = Intent.ACTION_SEND.equals(getIntent().getAction());
        Uri link = shared ? sharedAddress(getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT)) : getIntent().getData();
        if (shared && link == null) {
            boolean chinese = Locale.getDefault().getLanguage().equals("zh");
            Toast.makeText(getApplicationContext(),
                    chinese ? "分享的內容裡沒有 Google 地圖的網址" : "No Google Maps address in what was shared", Toast.LENGTH_LONG).show();
        }
        if (shared && link != null && !isShortLink(link)) {
            open(link, link);
            finish();
            return;
        }
        if (!isShortLink(link)) {
            finish();
            return;
        }
        // Always https, whatever the link was written with.
        Uri secure = link.buildUpon().scheme("https").build();
        new Thread(() -> {
            Uri target = resolve(secure);
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                open(secure, target);
                finish();
            });
        }, "MapsShortLink").start();
    }

    private void open(Uri link, Uri target) {
        try {
            if (target != null) {
                startActivity(new Intent(Intent.ACTION_VIEW, target)
                        .setClassName(this, MAPS_ACTIVITY)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return;
            }
            // A browser by name of its category: a plain VIEW would come straight back here.
            Intent browser = new Intent(Intent.ACTION_VIEW, link).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            browser.setSelector(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER));
            startActivity(browser);
        } catch (ActivityNotFoundException e) {
            Log.w(TAG, "nothing to open the link with", e);
        }
    }

    /** The Maps address behind a short link, or null when it cannot be told. */
    private static Uri resolve(Uri link) {
        Uri at = link;
        try {
            for (int hop = 0; hop < MAX_HOPS; hop++) {
                HttpURLConnection http = Https.open(new URL(at.toString()));
                String location;
                try {
                    http.setInstanceFollowRedirects(false);
                    http.setConnectTimeout(TIMEOUT_MS);
                    http.setReadTimeout(TIMEOUT_MS);
                    // To an Android browser the server answers with an intent for Play services instead.
                    http.setRequestProperty("User-Agent", "Mozilla/5.0");
                    location = http.getResponseCode() / 100 == 3 ? http.getHeaderField("Location") : null;
                } finally {
                    http.disconnect();
                }
                if (location == null) return null;
                Uri next = Uri.parse(new URL(new URL(at.toString()), location).toString());
                Uri maps = mapsAddress(next);
                if (maps != null) return maps;
                if (!isShortLink(next) || !"https".equals(next.getScheme())) return null;
                at = next;
            }
        } catch (Exception e) {
            Log.w(TAG, "could not resolve the link: " + e.getClass().getSimpleName());
        }
        return null;
    }

    static boolean isShortLink(Uri uri) {
        if (uri == null || !uri.isHierarchical() || uri.getHost() == null) return false;
        if (!"https".equals(uri.getScheme()) && !"http".equals(uri.getScheme())) return false;
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        // The older ones, of a host that shortened anything.
        return SHORT_HOST.equals(host) || host.equals("goo.gl") && uri.getPath() != null && uri.getPath().startsWith("/maps/");
    }

    /** The first Google Maps address in a [text] shared by another app, with https; null if there is none. */
    static Uri sharedAddress(CharSequence text) {
        if (text == null) return null;
        Matcher found = ADDRESS.matcher(text.subSequence(0, Math.min(text.length(), LONGEST_TEXT)));
        while (found.find()) {
            Uri uri = shared(found.group());
            if (uri != null) return uri;
        }
        return null;
    }

    private static Uri shared(String address) {
        Uri uri = Uri.parse("https" + address.substring(address.indexOf(':')));
        String host = uri.getHost();
        // No user before the host and no port behind it: they make one host look like another.
        if (host == null || !host.equalsIgnoreCase(uri.getEncodedAuthority())) return null;
        if (isShortLink(uri)) {
            // These have no letters but ASCII ones, so others are the text going on without a space.
            Matcher end = NOT_ASCII.matcher(uri.toString());
            uri = Uri.parse(trimmed(end.find() ? uri.toString().substring(0, end.start()) : uri.toString()));
            return isShortLink(uri) && uri.getPath() != null && uri.getPath().length() > 1 ? uri : null;
        }
        uri = Uri.parse(trimmed(uri.toString()));
        if (uri.getPathSegments().contains("..")) return null;
        String name = host.toLowerCase(Locale.ROOT), path = uri.getPath() == null ? "" : uri.getPath();
        boolean maps = path.equals("/maps") || path.startsWith("/maps/");
        if (WEB_HOST.matcher(name).matches()) return maps ? uri : null;
        return MAPS_HOST.matcher(name).matches() && (maps || path.isEmpty() || path.equals("/")) ? uri : null;
    }

    /** Without the marks of the sentence it stands in. */
    private static String trimmed(String address) {
        int end = address.length();
        while (end > 0) {
            char last = address.charAt(end - 1);
            boolean closes = last == ')' && address.substring(0, end).chars().filter(c -> c == ')').count()
                    > address.substring(0, end).chars().filter(c -> c == '(').count();
            if (!closes && ".,;:!?'*]".indexOf(last) < 0) break;
            end--;
        }
        return address.substring(0, end);
    }

    /** [uri] when it is a Google Maps page, or the one a Google consent page leads on to; null otherwise. */
    static Uri mapsAddress(Uri uri) {
        if (uri == null || !uri.isHierarchical() || uri.getHost() == null || !"https".equals(uri.getScheme())) return null;
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (host.equals("consent.google.com")) {
            String on = uri.getQueryParameter("continue");
            Uri next = on == null ? null : Uri.parse(on);
            boolean again = next != null && next.getHost() != null && next.getHost().equalsIgnoreCase(host);
            return again ? null : mapsAddress(next);
        }
        if (MAPS_HOST.matcher(host).matches()) return uri;
        String path = uri.getPath() == null ? "" : uri.getPath();
        return WEB_HOST.matcher(host).matches() && (path.equals("/maps") || path.startsWith("/maps/")) ? uri : null;
    }
}
