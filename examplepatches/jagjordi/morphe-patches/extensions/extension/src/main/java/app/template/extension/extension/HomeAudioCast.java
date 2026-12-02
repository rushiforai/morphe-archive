package app.template.extension.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Home audio entries of the Cast button list.
 *
 * yt-fifo (https://github.com/jagjordi/yt-fifo) is a self-hosted server that plays the audio of
 * a video on a Snapcast multi-room setup. It is reached over its small HTTP API, and the only
 * thing to set up is its base URL: a long press on the Cast button asks for it, and the patch
 * can provide a default.
 */
@SuppressWarnings("unused")
public final class HomeAudioCast {
    private static final String TAG = "HomeAudioCast";

    private static final String PREFERENCES = "jagjordi_home_audio";
    private static final String KEY_SERVER_URL = "yt_fifo_url";

    private static final int CONNECT_TIMEOUT_MS = 5000;
    // yt-fifo resolves the video with yt-dlp before answering, which can take several seconds.
    private static final int READ_TIMEOUT_MS = 90_000;

    /** Status code and body of a response. */
    private static final class Response {
        final int code;
        final String body;

        Response(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }

    private HomeAudioCast() {
    }

    /**
     * Replaced by the Home audio Cast patch to return true.
     */
    public static boolean isEnabled() {
        return false;
    }

    /**
     * Replaced by the Home audio Cast patch with its serverUrl option, if set.
     */
    public static String getDefaultServerUrl() {
        return "";
    }

    /**
     * @return whether the entries are offered: the patch is applied and a server URL is set.
     */
    static boolean isAvailable(Context context) {
        return isEnabled() && getServerUrl(context) != null;
    }

    static void addEntries(Context context, String videoId, boolean fromPlayer,
                           List<CastButton.Entry> entries) {
        if (!isAvailable(context)) {
            return;
        }
        entries.add(new CastButton.Entry("home_audio", "Play on home audio", CastVideoMenu.ICON_VOLUME_UP,
                () -> send(context, videoId, true, fromPlayer),
                () -> send(context, videoId, false, fromPlayer)));
    }

    /**
     * @return the server URL without a trailing slash, with {@code http://} prepended when no
     *         scheme was typed, or null when none is set. A URL typed in the app, also an empty
     *         one, takes the place of the default of the patch.
     */
    static String getServerUrl(Context context) {
        String url = preferences(context).getString(KEY_SERVER_URL, null);
        if (url == null) {
            url = getDefaultServerUrl();
        }
        return normalize(url);
    }

    static String normalize(String url) {
        if (url == null) {
            return null;
        }
        url = url.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (url.isEmpty()) {
            return null;
        }
        if (!url.contains("://")) {
            url = "http://" + url;
        }
        return url;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /**
     * Long click listener of the Cast button: asks for the server URL.
     *
     * @return true if the dialog was shown.
     */
    static boolean showServerDialog(View castButton) {
        try {
            Activity activity = CastButton.findActivity(castButton.getContext());
            if (activity == null || activity.isFinishing()) {
                return false;
            }

            EditText input = new EditText(activity);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
            input.setHint("http://192.168.1.10:8888");
            input.setSingleLine(true);
            String current = getServerUrl(activity);
            if (current != null) {
                input.setText(current);
                input.setSelection(current.length());
            }

            int margin = (int) (20 * activity.getResources().getDisplayMetrics().density);
            FrameLayout container = new FrameLayout(activity);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(margin, margin / 2, margin, 0);
            container.addView(input, params);

            new AlertDialog.Builder(activity)
                    .setTitle("Home audio server (yt-fifo)")
                    .setMessage("URL of your yt-fifo server. When set, the Cast button offers "
                            + "to play or queue the open video on home audio. Leave empty to "
                            + "turn it off.")
                    .setView(container)
                    .setPositiveButton(android.R.string.ok, (dialog, which) ->
                            preferences(activity).edit()
                                    .putString(KEY_SERVER_URL, input.getText().toString().trim())
                                    .apply())
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not show the server dialog", t);
            return false;
        }
    }

    /**
     * Sends the video to the server on a background thread and reports the outcome in a toast:
     * the resolved title on success, the error message of the server otherwise.
     *
     * @param playNow true to interrupt what is playing and play this video right away, false to
     *                append it to the queue.
     */
    private static void send(Context caller, String videoId, boolean playNow, boolean fromPlayer) {
        Context context = caller.getApplicationContext();
        String server = getServerUrl(context);
        if (server == null) {
            return;
        }
        String videoUrl = "https://www.youtube.com/watch?v=" + videoId;

        // The audio moves to the speakers, so the phone stops like it does when a Cast starts.
        if (playNow && fromPlayer) {
            CastButton.pausePlayback(context);
        }

        new Thread(() -> {
            String message;
            try {
                JSONObject body = new JSONObject();
                body.put("url", videoUrl);
                body.put("play_now", playNow);

                Response response = post(server + "/queue", body.toString());
                if (response.code >= 200 && response.code < 300) {
                    message = (playNow ? "Playing on home audio: " : "Queued on home audio: ")
                            + firstTitle(response.body, videoUrl);
                } else {
                    message = "Home audio: " + errorMessage(response.body, response.code);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Could not reach yt-fifo at " + server, t);
                message = "Home audio: " + (t.getMessage() == null ? t.toString() : t.getMessage());
            }
            String toast = message;
            new Handler(Looper.getMainLooper())
                    .post(() -> Toast.makeText(context, toast, Toast.LENGTH_LONG).show());
        }, "home-audio").start();
    }

    /**
     * @param json a {@code POST /queue} response: {@code {"enqueued": [{"title": ...}, ...]}}
     * @return the title of the first enqueued track, or the fallback when it is missing.
     */
    static String firstTitle(String json, String fallback) {
        try {
            String title = new JSONObject(json).getJSONArray("enqueued")
                    .getJSONObject(0).optString("title", "");
            return title.isEmpty() ? fallback : title;
        } catch (Exception e) {
            return fallback;
        }
    }

    /**
     * @param json an error response: {@code {"error": "..."}}
     * @return a message for the user, the HTTP status when the body carries none.
     */
    static String errorMessage(String json, int code) {
        try {
            String message = new JSONObject(json).optString("error", "");
            return message.isEmpty() ? "HTTP " + code : message;
        } catch (Exception e) {
            return "HTTP " + code;
        }
    }

    private static Response post(String url, String json) throws IOException {
        URL parsed = new URL(url);
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        if ("http".equalsIgnoreCase(parsed.getProtocol())) {
            return postPlain(parsed, body);
        }

        HttpURLConnection connection = (HttpURLConnection) parsed.openConnection();
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(body.length);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body);
            }
            int code = connection.getResponseCode();
            InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String text = stream == null ? "" : new String(readAll(stream), StandardCharsets.UTF_8);
            return new Response(code, text);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Plain HTTP request over a socket. The network security configuration of YouTube forbids
     * cleartext traffic, which the HTTP client of the platform enforces, and a yt-fifo server on
     * the home network is usually reached without TLS.
     */
    private static Response postPlain(URL url, byte[] body) throws IOException {
        int port = url.getPort() == -1 ? 80 : url.getPort();
        String path = url.getFile().isEmpty() ? "/" : url.getFile();
        String host = url.getHost();
        String head = "POST " + path + " HTTP/1.1\r\n"
                + "Host: " + (url.getPort() == -1 ? host : host + ":" + port) + "\r\n"
                + "Content-Type: application/json; charset=utf-8\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Connection: close\r\n\r\n";

        byte[] raw;
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            socket.setSoTimeout(READ_TIMEOUT_MS);
            OutputStream out = socket.getOutputStream();
            out.write(head.getBytes(StandardCharsets.US_ASCII));
            out.write(body);
            out.flush();
            raw = readAll(socket.getInputStream());
        }
        return parseResponse(raw);
    }

    /**
     * Parses a complete HTTP/1.1 response that was read until the server closed the connection.
     */
    static Response parseResponse(byte[] raw) throws IOException {
        int headEnd = indexOf(raw, new byte[]{'\r', '\n', '\r', '\n'}, 0);
        if (headEnd < 0) {
            throw new IOException("Not an HTTP response");
        }
        String[] headLines = new String(raw, 0, headEnd, StandardCharsets.ISO_8859_1).split("\r\n");
        String[] status = headLines[0].split(" ");
        if (status.length < 2 || !status[0].startsWith("HTTP/")) {
            throw new IOException("Not an HTTP response");
        }
        int code;
        try {
            code = Integer.parseInt(status[1]);
        } catch (NumberFormatException e) {
            throw new IOException("Not an HTTP response");
        }

        boolean chunked = false;
        for (int i = 1; i < headLines.length; i++) {
            String line = headLines[i].toLowerCase(Locale.ROOT);
            if (line.startsWith("transfer-encoding:") && line.contains("chunked")) {
                chunked = true;
            }
        }

        int bodyStart = headEnd + 4;
        byte[] body;
        if (chunked) {
            ByteArrayOutputStream decoded = new ByteArrayOutputStream();
            int position = bodyStart;
            while (true) {
                int lineEnd = indexOf(raw, new byte[]{'\r', '\n'}, position);
                if (lineEnd < 0) {
                    break;
                }
                String sizeLine = new String(raw, position, lineEnd - position, StandardCharsets.ISO_8859_1);
                int extension = sizeLine.indexOf(';');
                int size;
                try {
                    size = Integer.parseInt((extension < 0 ? sizeLine : sizeLine.substring(0, extension)).trim(), 16);
                } catch (NumberFormatException e) {
                    throw new IOException("Bad chunk in the response");
                }
                position = lineEnd + 2;
                if (size == 0 || position + size > raw.length) {
                    break;
                }
                decoded.write(raw, position, size);
                position += size + 2;
            }
            body = decoded.toByteArray();
        } else {
            body = new byte[raw.length - bodyStart];
            System.arraycopy(raw, bodyStart, body, 0, body.length);
        }
        return new Response(code, new String(body, StandardCharsets.UTF_8));
    }

    private static int indexOf(byte[] data, byte[] pattern, int from) {
        outer:
        for (int i = Math.max(from, 0); i <= data.length - pattern.length; i++) {
            for (int j = 0; j < pattern.length; j++) {
                if (data[i + j] != pattern[j]) {
                    continue outer;
                }
            }
            return i;
        }
        return -1;
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }
}
