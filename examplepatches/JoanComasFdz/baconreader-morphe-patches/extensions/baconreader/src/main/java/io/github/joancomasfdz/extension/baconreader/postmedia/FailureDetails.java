// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.postmedia;

import static app.morphe.extension.shared.StringRef.str;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.TypedValue;
import android.widget.TextView;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import io.github.joancomasfdz.extension.baconreader.ImgurProxyPatch;
import io.github.joancomasfdz.extension.baconreader.errors.ErrorDialog;

/**
 * What failed while loading a post's media, and why, in the words of the loader that failed. The details button
 * shows it in a dialog that can be copied or saved, so a failure that depends on the phone, the network or the day
 * can be reported.
 */
final class FailureDetails {
    /** Enough for a failure and the retries after it; a repeating one must not grow the list. */
    private static final int MAX_FAILURES = 10;
    /** Causes of a cause: ExoPlayer and OkHttp nest them a few levels deep. */
    private static final int MAX_CAUSES = 8;
    private static final int CHECK_TIMEOUT_MS = 10000;

    private final List<String> failures = new ArrayList<>();

    void clear() {
        failures.clear();
    }

    void add(String step, String url, Throwable error) {
        add(step, url, error, null);
    }

    /**
     * Adds a failure: {@code step} what loaded, {@code url} what it loaded, {@code error} why it failed, or
     * {@code answer} what the server answered when there is no error. The same failure twice is kept once.
     */
    void add(String step, String url, Throwable error, String answer) {
        StringBuilder text = new StringBuilder(step);
        if (url != null) text.append(": ").append(url);
        text.append('\n');
        if (answer != null) text.append("Answer: ").append(answer).append('\n');
        if (error != null) text.append(describe(error));
        if (answer == null && error == null) text.append("No error given\n");
        String failure = text.toString();
        if (!failures.contains(failure) && failures.size() < MAX_FAILURES) failures.add(failure);
    }

    /** {@code media} is what the media is: the post and the URLs it loads, a line each. */
    String text(Context context, String media) {
        StringBuilder text = new StringBuilder(media);
        text.append("\nWhat failed:\n");
        if (failures.isEmpty()) text.append("Nothing told why\n");
        for (int index = 0; index < failures.size(); index++) {
            text.append(index + 1).append(". ")
                    .append(failures.get(index).replaceAll("\\s+$", "").replace("\n", "\n   ")).append('\n');
        }
        text.append("\nNetwork: ").append(network(context)).append('\n');
        text.append(ErrorDialog.environment());
        return text.toString();
    }

    /** What the server answered when asked again for a URL: its status, or the error of the request. */
    static final class CheckedAgain {
        final String answer;
        final Throwable error;

        CheckedAgain(String answer, Throwable error) {
            this.answer = answer;
            this.error = error;
        }
    }

    /** Asks the server for {@code url} again and keeps only its status. Blocks. */
    static CheckedAgain checkAgain(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(ImgurProxyPatch.url(url)).openConnection();
            connection.setConnectTimeout(CHECK_TIMEOUT_MS);
            connection.setReadTimeout(CHECK_TIMEOUT_MS);
            int status = connection.getResponseCode();
            String reason = connection.getResponseMessage();
            return new CheckedAgain(("HTTP " + status + " " + (reason == null ? "" : reason)).trim(), null);
        } catch (Exception ex) {
            return new CheckedAgain(null, ex);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** The error and its causes, a line each, with what ExoPlayer keeps of the request that failed. */
    private static String describe(Throwable error) {
        StringBuilder text = new StringBuilder();
        Throwable cause = error;
        for (int depth = 0; cause != null && depth < MAX_CAUSES; depth++) {
            text.append(depth == 0 ? "Error: " : "Caused by: ").append(cause.getClass().getName());
            if (cause.getMessage() != null) text.append(": ").append(cause.getMessage());
            text.append('\n');
            String request = request(cause);
            if (request != null) text.append("Request: ").append(request).append('\n');
            String type = playbackErrorType(cause);
            if (type != null) text.append("Player error type: ").append(type).append('\n');
            cause = cause.getCause() == cause ? null : cause.getCause();
        }
        return text.toString();
    }

    /** The URL of ExoPlayer's HttpDataSourceException, which its message leaves out. */
    private static String request(Throwable error) {
        try {
            Object dataSpec = error.getClass().getField("dataSpec").get(error);
            if (dataSpec == null) return null;
            Object uri = dataSpec.getClass().getField("uri").get(dataSpec);
            return uri == null ? null : uri.toString();
        } catch (Exception ex) {
            return null;
        }
    }

    /** ExoPlaybackException.type, whose message is often empty. */
    private static String playbackErrorType(Throwable error) {
        if (!"com.google.android.exoplayer2.ExoPlaybackException".equals(error.getClass().getName())) return null;
        try {
            int type = error.getClass().getField("type").getInt(error);
            switch (type) {
                case 0:
                    return "source (loading the video)";
                case 1:
                    return "renderer (decoding the video)";
                case 2:
                    return "unexpected";
                case 3:
                    return "remote";
                case 4:
                    return "out of memory";
                case 5:
                    return "timeout";
                default:
                    return String.valueOf(type);
            }
        } catch (Exception ex) {
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private static String network(Context context) {
        try {
            ConnectivityManager connectivity =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo network = connectivity == null ? null : connectivity.getActiveNetworkInfo();
            if (network == null) return "none";
            if (!network.isConnected()) return network.getTypeName() + ", not connected";
            return network.getTypeName();
        } catch (Exception ex) {
            return "unknown";
        }
    }

    /** The text of the details, built when the button is tapped. */
    interface Text {
        String get();
    }

    /** The "Error details" button, shown over media that failed to load. */
    static TextView detailsButton(Context context, int accent, Text details) {
        TextView button = new TextView(context);
        button.setText(str("revanced_post_media_error_details"));
        button.setContentDescription(str("revanced_post_media_error_details"));
        button.setTextColor(0xFFFFFFFF);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        int horizontal = dp(context, 14);
        int vertical = dp(context, 8);
        button.setPadding(horizontal, vertical, horizontal, vertical);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xCC000000);
        background.setStroke(dp(context, 1), accent);
        background.setCornerRadius(dp(context, 18));
        button.setBackground(background);
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(v -> {
            Activity activity = activityOf(context);
            if (activity == null) {
                Logger.printInfo(() -> "No screen to show the details on");
                return;
            }
            ErrorDialog.showDetails(activity, str("revanced_post_media_loading_failed"), details.get());
        });
        return button;
    }

    private static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) return (Activity) current;
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }
}
