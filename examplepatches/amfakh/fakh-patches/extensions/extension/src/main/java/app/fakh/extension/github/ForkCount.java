/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.util.Log;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.fakh.extension.shared.Features;

/**
 * The fork count of a pinned repository, drawn after its stars. The profile query has no fork count, so it is read from the
 * GraphQL API with the account's token and the chip appears once it is in.
 */
@SuppressWarnings("unused")
public final class ForkCount {
    private static final String TAG = "FakhForkCount";

    private static final String ENDPOINT = "https://api.github.com/graphql";

    private static final String QUERY = "query($id:ID!){node(id:$id){... on Repository{forkCount}}}";

    // The id in the toString of a pinned repository.
    private static final Pattern ID = Pattern.compile("^PinnedRepository\\(id=([^,]*),");

    private static final Map<String, Integer> READ = new HashMap<>();

    private static String pending;

    // Whether the chip of the stars was left out of the card that is being composed.
    private static boolean starsHidden;

    private ForkCount() {
    }

    /**
     * Injected before the fork chip is composed: remembers which repository the card that is being composed shows.
     *
     * @param repository The pinned repository model of the card.
     */
    public static void pending(Object repository) {
        pending = null;
        try {
            if (!Features.on("fakh_fork_count")) return;
            Matcher id = ID.matcher(String.valueOf(repository));
            if (id.find()) pending = id.group(1);
        } catch (RuntimeException error) {
            Log.w(TAG, "Pinned repository not read", error);
        }
    }

    /**
     * Whether the chip of the stars is left out of a pinned repository card.
     *
     * @param count The text of the star count the chip would show.
     * @return True when the count is 0 and zero counts are hidden.
     */
    public static boolean hideStars(String count) {
        starsHidden = "0".equals(count) && Features.on("fakh_hide_zero_counts");
        return starsHidden;
    }

    /** Whether the space before the language is left out, which is when no chip is left before it to space from. */
    public static boolean skipSpace() {
        return starsHidden;
    }

    /** The repository {@link #pending} was given, or null when there is no chip to draw. Asked for once per card. */
    public static String take() {
        String id = pending;
        pending = null;
        // A dash in front tells the chip it comes first in the row.
        return id != null && starsHidden ? "-" + id : id;
    }

    /**
     * The chip of a repository, which the app's factory callbacks ask for, once with a context and then with the view
     * itself.
     *
     * @param argument The context, or the view the app hands back to its update and release callbacks.
     * @param id       The node id of the repository.
     * @return The chip for a context, null otherwise.
     */
    public static Object view(Object argument, String marked) {
        if (!(argument instanceof Context)) return null;
        boolean first = marked.startsWith("-");
        String id = first ? marked.substring(1) : marked;
        Context context = (Context) argument;
        Activity activity = MaterialYou.activity(context);
        if (activity == null) activity = BranchDelete.top();
        int[] colors = activity != null ? ChoiceSheets.colors(activity)
                : new int[] {Color.WHITE, Color.BLACK, Color.GRAY, Color.BLACK};
        float density = context.getResources().getDisplayMetrics().density;
        LinearLayout chip = new LinearLayout(context);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        // The stars are drawn a little lower than a centered view, so the chip is moved down to sit on their line.
        chip.setPadding(first ? 0 : Math.round(8 * density), Math.round(2 * density), 0, first ? Math.round(8 * density) : 0);
        int icon = context.getResources().getIdentifier("ic_repo_forked_16", "drawable", context.getPackageName());
        if (icon != 0) {
            ImageView image = new ImageView(context);
            image.setImageResource(icon);
            image.setColorFilter(ContributionGraph.blend(colors[0], colors[1], 0.38f), PorterDuff.Mode.SRC_IN);
            chip.addView(image, new LinearLayout.LayoutParams(Math.round(16 * density), Math.round(16 * density)));
        }
        TextView count = ContributionGraph.label(context, "", ContributionGraph.blend(colors[0], colors[1], 0.55f));
        count.setTextSize(14);
        count.setIncludeFontPadding(false);
        count.setPadding(Math.round(8 * density), 0, 0, 0);
        chip.addView(count);
        chip.setVisibility(android.view.View.GONE);
        whenRead(id, forks -> {
            if (forks == null || (forks == 0 && Features.on("fakh_hide_zero_counts"))) return;
            count.setText(format(forks));
            chip.setVisibility(android.view.View.VISIBLE);
        });
        return chip;
    }

    /** A count the way the app writes the stars: 999, 1.2k, 54.5k. */
    private static String format(int count) {
        if (count < 1000) return String.valueOf(count);
        String thousands = String.format(Locale.US, "%.1f", count / 1000f);
        return (thousands.endsWith(".0") ? thousands.substring(0, thousands.length() - 2) : thousands) + "k";
    }

    private static void whenRead(String id, java.util.function.Consumer<Integer> done) {
        Integer known;
        synchronized (READ) {
            known = READ.get(id);
        }
        if (known != null) {
            done.accept(known);
            return;
        }
        new Thread(() -> {
            Integer forks = null;
            try {
                forks = read(id);
                synchronized (READ) {
                    READ.put(id, forks);
                }
            } catch (Exception error) {
                Log.w(TAG, "Fork count not read", error);
            }
            Integer result = forks;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> done.accept(result));
        }).start();
    }

    private static int read(String id) throws Exception {
        String token = NativeAssetDownload.token(Uri.parse(ENDPOINT));
        if (token == null) throw new IllegalStateException("No token");
        HttpURLConnection connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Authorization", "Bearer " + token);
            connection.setRequestProperty("Content-Type", "application/json");
            JSONObject request = new JSONObject().put("query", QUERY).put("variables", new JSONObject().put("id", id));
            try (OutputStream out = connection.getOutputStream()) {
                out.write(request.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + connection.getResponseCode());
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) > 0; ) bytes.write(buffer, 0, n);
            }
            return new JSONObject(bytes.toString("UTF-8")).getJSONObject("data").getJSONObject("node").getInt("forkCount");
        } finally {
            connection.disconnect();
        }
    }
}
