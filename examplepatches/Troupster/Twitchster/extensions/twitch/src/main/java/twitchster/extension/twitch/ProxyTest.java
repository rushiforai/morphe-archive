package twitchster.extension.twitch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tests ad-free stream proxies from this phone and its connection. For each server it asks for
 * a live channel's stream playlist the way a player would, then reads the first part of the
 * stream and looks for Twitch's ad markers. A new viewing session usually starts with ads
 * where Twitch serves them, so a server whose session has none is likely ad-free. Twitch
 * itself is tested first, to show the test sees ads where they are.
 *
 * Besides the proxies (those of ViolaTV and PurpleTV 2.4_r2, found in its app), Twitch itself is
 * asked as several kinds of player, among them the way PurpleTV's player asks: Twitch's older
 * Android player type, with the user agent "okhttp/4.9.1" on the stream requests. A tap on a result
 * copies its address, in ViolaTV's custom proxy format, to the clipboard.
 */
final class ProxyTest {
    private static final String QUERY = "?allow_source=true&allow_audio_only=true&fast_bread=true&type=any&player=twitchweb";
    /**
     * Twitch itself, asked as "twitch:platform:player type:user agent of the stream requests:app version:login",
     * where the last two may be left out, and login "me" uses the signed-in user's own login.
     */
    private static final String DIRECT = "twitch:";
    /** The user agent PurpleTV gives Twitch's player for its stream requests. */
    private static final String OKHTTP = "okhttp/4.9.1";
    /** {name, address with {channel}}. */
    private static final String[][] SERVERS = {
            {"Twitch, web player (baseline)", "twitch:web:site:"},
            {"This app's own last stream request, replayed", "app:full"},
            {"This app's last request, token only", "app:plain"},
            {"PurpleTV with its Exo player, signed in as you", "twitch:android:mobile_player:" + OKHTTP + ":18.2.0:me:Exo2"},
            {"PurpleTV with its Exo player, signed out", "twitch:android:mobile_player:" + OKHTTP + ":18.2.0::Exo2"},
            {"This app asking as the Exo player, signed in as you", "twitch:android:mobile_player::32.5.0:me:Exo2"},
            {"PurpleTV's app identity (Twitch 18.2.0), signed out", "twitch:android:mobile_player:" + OKHTTP + ":18.2.0:"},
            {"PurpleTV's app identity (Twitch 18.2.0), signed in as you", "twitch:android:mobile_player:" + OKHTTP + ":18.2.0:me"},
            {"This app's identity (Twitch 32.5.0), signed in as you", "twitch:android:mobile_player::32.5.0:me"},
            {"Twitch, Android mobile_player", "twitch:android:mobile_player:"},
            {"Twitch, Android mobile_player + PurpleTV agent", "twitch:android:mobile_player:" + OKHTTP},
            {"Twitch, Android picture-in-picture + PurpleTV agent", "twitch:android:android_pip:" + OKHTTP},
            {"Twitch, Android background audio + PurpleTV agent", "twitch:android:background_audio:" + OKHTTP},
            {"Twitch, Android preview + PurpleTV agent", "twitch:android:preview_theatre_mode:" + OKHTTP},
            {"Twitch, Android autoplay + PurpleTV agent", "twitch:android:autoplay:" + OKHTTP},
            {"Twitch, web player + PurpleTV agent", "twitch:web:site:" + OKHTTP},
            {"Luminous Asia", "https://as.luminous.dev/live/{channel}" + QUERY},
            {"Luminous Europe", "https://eu.luminous.dev/live/{channel}" + QUERY},
            {"Luminous Europe 2", "https://eu2.luminous.dev/live/{channel}" + QUERY},
            {"PerfProd Asia", "https://lb-as.cdn-perfprod.com/live/{channel}" + QUERY},
    };
    /** Twitch's public web client, as the web player and ViolaTV use for this request. */
    private static final String CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko";
    /** Twitch's Android app client, as ViolaTV uses for Android player types. */
    private static final String ANDROID_CLIENT_ID = "kd1unb4b3q4t58fwlpcbzcbnm76a8fp";
    private static final String DEVICE_ID = java.util.UUID.randomUUID().toString().replace("-", "");
    private static final int TIMEOUT_MS = 5000;
    private static final int MOST_BYTES = 512 * 1024;
    private static final Pattern COUNTRY = Pattern.compile("USER-COUNTRY=\"([A-Z]{2})\"");
    private static final String[] AD_MARKERS = {
            "stitched-ad", "twitch-stitched-ad", "Amazon|", "X-TV-TWITCH-AD", "twitch-ad-quartile", "CLASS=\"twitch-ad",
    };
    private static final String PREFERENCE = "proxy_test_channel";

    private static volatile boolean running;

    private ProxyTest() {
    }

    static void show(Activity activity) {
        float dp = activity.getResources().getDisplayMetrics().density;
        int pad = (int) (20 * dp);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(pad, (int) (8 * dp), pad, (int) (8 * dp));

        TextView intro = text(activity, "Enter a channel that is live now. Each way is asked for the start of "
                + "a new viewing session, where Twitch usually puts its ads. Tap a result to copy its address "
                + "for ViolaTV's custom proxy setting.", 13, 0xFFADADB8);
        list.addView(intro);

        EditText channel = new EditText(activity);
        channel.setHint("channel name");
        channel.setSingleLine(true);
        channel.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        channel.setTextColor(Color.WHITE);
        channel.setHintTextColor(0xFF7A7A85);
        channel.setText(activity.getSharedPreferences("twitchster", Context.MODE_PRIVATE).getString(PREFERENCE, ""));
        list.addView(channel, new LinearLayout.LayoutParams(-1, -2));

        Button run = new Button(activity);
        run.setText("Run test");
        run.setAllCaps(false);
        list.addView(run, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);
        list.addView(results, new LinearLayout.LayoutParams(-1, -2));

        run.setOnClickListener(v -> {
            String name = channel.getText().toString().trim().toLowerCase(Locale.ROOT).replaceAll("^.*/", "");
            if (!name.matches("[a-z0-9_]{2,25}")) {
                Toast.makeText(activity, "Enter a channel name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (running) return;
            activity.getSharedPreferences("twitchster", Context.MODE_PRIVATE).edit().putString(PREFERENCE, name).apply();
            results.removeAllViews();
            TextView[] rows = new TextView[SERVERS.length];
            for (int i = 0; i < SERVERS.length; i++) {
                TextView row = text(activity, SERVERS[i][0] + "\n   waiting", 14, Color.WHITE);
                row.setPadding(0, (int) (10 * dp), 0, 0);
                String address = SERVERS[i][1];
                if (address.startsWith(DIRECT) || address.startsWith("app:")) {
                    row.setOnClickListener(r -> Toast.makeText(activity,
                            "Not a proxy: a way of asking Twitch, which needs a patch", Toast.LENGTH_SHORT).show());
                } else {
                    row.setOnClickListener(r -> copy(activity, address));
                }
                results.addView(row);
                rows[i] = row;
            }
            running = true;
            run.setEnabled(false);
            new Thread(() -> {
                try {
                    for (int i = 0; i < SERVERS.length; i++) {
                        int at = i;
                        activity.runOnUiThread(() -> rows[at].setText(SERVERS[at][0] + "\n   testing…"));
                        Result result = test(activity.getApplicationContext(), name, SERVERS[i][1]);
                        activity.runOnUiThread(() -> {
                            rows[at].setText(SERVERS[at][0] + "\n   " + result.text);
                            rows[at].setTextColor(result.color);
                        });
                    }
                } finally {
                    running = false;
                    activity.runOnUiThread(() -> run.setEnabled(true));
                }
            }, "twitchster-proxy-test").start();
        });

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Test for ads")
                .setView(scroll)
                .setPositiveButton("Close", null)
                .show();
    }

    private static final class Result {
        final String text;
        final int color;

        Result(String text, int color) {
            this.text = text;
            this.color = color;
        }
    }

    private static Result test(Context context, String channel, String address) {
        long start = SystemClock.uptimeMillis();
        try {
            String masterUrl;
            String agent = null;
            String says = "";
            if (address.startsWith("app:")) {
                String recorded = Ads.lastStream;
                if (recorded == null) return new Result("skipped: open a stream in this app first", 0xFFADADB8);
                masterUrl = replay(recorded, address.equals("app:plain"));
                says = decision(android.net.Uri.parse(recorded).getQueryParameter("token"));
            } else if (address.startsWith(DIRECT)) {
                String[] parts = (address + ":::").split(":", -1);
                String backend = parts[6].isEmpty() ? null : parts[6];
                String version = parts[4].isEmpty() ? null : parts[4];
                String login = null;
                if ("me".equals(parts[5])) {
                    login = ownLogin(context);
                    if (login == null) return new Result("skipped: couldn't find your sign-in in this app", 0xFFADADB8);
                }
                String[] decision = new String[1];
                masterUrl = usher(channel, parts[1], parts[2], version, login, backend, decision);
                agent = parts[3].isEmpty() ? null : parts[3];
                says = decision[0];
            } else {
                masterUrl = address.replace("{channel}", channel);
            }
            Response master = get(masterUrl, agent);
            if (master.status != 200) return new Result("error: answered " + master.status + master.hint(), 0xFFFF8A80);
            if (!master.body.startsWith("#EXTM3U")) return new Result("error: not a stream playlist" + master.hint(), 0xFFFF8A80);
            Matcher country = COUNTRY.matcher(master.body);
            String from = country.find() ? "seen from " + country.group(1) + ", " : "";
            String variant = firstVariant(master.body, masterUrl);
            if (variant == null) return new Result("error: no stream in the playlist", 0xFFFF8A80);
            Response media = get(variant, agent);
            if (media.status != 200) return new Result(from + "error: stream answered " + media.status, 0xFFFF8A80);
            long millis = SystemClock.uptimeMillis() - start;
            boolean ads = hasAds(media.body);
            String timing = millis + " ms" + says;
            if (ads) return new Result(from + "ADS in the stream, " + timing, 0xFFFFB74D);
            return new Result(from + "no ads found, " + timing, 0xFF81C784);
        } catch (Throwable t) {
            String message = t.getClass().getSimpleName() + (t.getMessage() != null ? ": " + t.getMessage() : "");
            if (message.length() > 90) message = message.substring(0, 90);
            return new Result("error: " + message, 0xFFFF8A80);
        }
    }

    private static boolean hasAds(String playlist) {
        for (String marker : AD_MARKERS) {
            if (playlist.contains(marker)) return true;
        }
        return false;
    }

    /** The first stream address in a master playlist, made absolute. */
    private static String firstVariant(String master, String base) throws Exception {
        for (String line : master.split("\n")) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            return new URL(new URL(base), line).toString();
        }
        return null;
    }

    /** Twitch's own playlist address for an anonymous viewer of [platform] and [playerType]. */
    private static String usher(String channel, String platform, String playerType, String version, String login,
                                String backend, String[] decision) throws Exception {
        String graph = "{ streamPlaybackAccessToken(channelName: " + org.json.JSONObject.quote(channel)
                + ", params: {platform: " + org.json.JSONObject.quote(platform)
                + (backend != null ? "" : ", playerBackend: \"mediaplayer\"") + ", playerType: " + org.json.JSONObject.quote(playerType)
                + "}) { value signature } }";
        String query = new org.json.JSONObject().put("query", graph).toString();
        boolean android = "android".equals(platform);
        HttpURLConnection connection = (HttpURLConnection) new URL("https://gql.twitch.tv/gql").openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Client-ID", android ? ANDROID_CLIENT_ID : CLIENT_ID);
        if (android) connection.setRequestProperty("X-Device-Id", DEVICE_ID);
        if (version != null) {
            connection.setRequestProperty("X-App-Version", version);
            connection.setRequestProperty("Accept-Language", Locale.getDefault().getLanguage());
        }
        if (login != null) connection.setRequestProperty("Authorization", "OAuth " + login);
        connection.setRequestProperty("Content-Type", "text/plain;charset=UTF-8");
        try (OutputStream out = connection.getOutputStream()) {
            out.write(query.getBytes(StandardCharsets.UTF_8));
        }
        String body = read(connection);
        org.json.JSONObject token = new org.json.JSONObject(body).getJSONObject("data")
                .optJSONObject("streamPlaybackAccessToken");
        if (token == null) throw new IllegalStateException("channel is not live or does not exist");
        decision[0] = decision(token.getString("value"));
        return "https://usher.ttvnw.net/api/channel/hls/" + channel + ".m3u8"
                + "?allow_source=true&allow_audio_only=true&fast_bread=true&player_backend=" + (backend != null ? backend : "mediaplayer")
                + "&playlist_include_framerate=true&p=" + new Random().nextInt(9_999_999)
                + "&sig=" + java.net.URLEncoder.encode(token.getString("signature"), "UTF-8")
                + "&token=" + java.net.URLEncoder.encode(token.getString("value"), "UTF-8");
    }

    /**
     * The app's own recorded stream address, asked again as a new viewing session. With [plain],
     * only the token and the basic settings are kept, without the app's extra ones.
     */
    private static String replay(String recorded, boolean plain) {
        android.net.Uri uri = android.net.Uri.parse(recorded);
        android.net.Uri.Builder builder = uri.buildUpon().clearQuery();
        java.util.Set<String> basic = new java.util.HashSet<>(java.util.Arrays.asList(
                "token", "sig", "allow_source", "allow_audio_only", "fast_bread", "player_backend"));
        for (String name : uri.getQueryParameterNames()) {
            if (name.equals("cache_buster") || name.equals("p") || name.equals("play_session_id")) continue;
            if (plain && !basic.contains(name)) continue;
            for (String value : uri.getQueryParameters(name)) builder.appendQueryParameter(name, value);
        }
        builder.appendQueryParameter("p", String.valueOf(new Random().nextInt(9_999_999)));
        if (!plain) builder.appendQueryParameter("play_session_id", java.util.UUID.randomUUID().toString().replace("-", ""));
        return builder.build().toString();
    }

    /** What Twitch's stream token says about ads for this viewer, such as ", token: show_ads, server_ads". */
    private static String decision(String value) {
        try {
            org.json.JSONObject token = new org.json.JSONObject(value);
            StringBuilder said = new StringBuilder();
            for (String key : new String[]{"show_ads", "server_ads", "hide_ads", "turbo", "subscriber"}) {
                if (!token.has(key)) continue;
                Object flag = token.get(key);
                if (Boolean.TRUE.equals(flag)) said.append(said.length() == 0 ? "" : ", ").append(key);
                else if (Boolean.FALSE.equals(flag)) said.append(said.length() == 0 ? "" : ", ").append("no ").append(key);
            }
            return said.length() == 0 ? "" : "\n   token: " + said;
        } catch (Exception unreadable) {
            return "";
        }
    }

    /**
     * The signed-in user's own Twitch login, read from this app's saved settings, so Twitch can be
     * asked as them. It is only sent to Twitch, never to a proxy, and never shown.
     */
    private static String ownLogin(Context context) {
        try {
            java.io.File folder = new java.io.File(context.getApplicationInfo().dataDir, "shared_prefs");
            java.io.File[] files = folder.listFiles();
            if (files == null) return null;
            Pattern key = Pattern.compile("(?i).*(auth|oauth|access).*token.*");
            Pattern value = Pattern.compile("[a-z0-9]{30}");
            for (java.io.File file : files) {
                String name = file.getName();
                if (!name.endsWith(".xml")) continue;
                java.util.Map<String, ?> all = context.getSharedPreferences(name.substring(0, name.length() - 4),
                        Context.MODE_PRIVATE).getAll();
                for (java.util.Map.Entry<String, ?> entry : all.entrySet()) {
                    if (entry.getValue() instanceof String && key.matcher(entry.getKey()).matches()
                            && value.matcher((String) entry.getValue()).matches()) {
                        return (String) entry.getValue();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static final class Response {
        final int status;
        final String body;

        Response(int status, String body) {
            this.status = status;
            this.body = body;
        }

        /** The start of an error's text, as servers often say there why they refused. */
        String hint() {
            String start = body.replaceAll("\\s+", " ").trim();
            if (start.isEmpty()) return "";
            return " (" + (start.length() > 60 ? start.substring(0, 60) + "…" : start) + ")";
        }
    }

    private static Response get(String address, String agent) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        if (agent != null) connection.setRequestProperty("User-Agent", agent);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setInstanceFollowRedirects(true);
        int status = connection.getResponseCode();
        return new Response(status, read(connection));
    }

    private static String read(HttpURLConnection connection) throws Exception {
        InputStream in;
        try {
            in = connection.getInputStream();
        } catch (Exception failed) {
            in = connection.getErrorStream();
            if (in == null) return "";
        }
        try (InputStream stream = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            int read;
            while ((read = stream.read(buffer)) > 0 && out.size() < MOST_BYTES) out.write(buffer, 0, read);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            connection.disconnect();
        }
    }

    private static void copy(Activity activity, String address) {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Proxy address", address));
        Toast.makeText(activity, "Address copied", Toast.LENGTH_SHORT).show();
    }

    private static TextView text(Activity activity, String value, int size, int color) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }
}
