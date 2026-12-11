/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE and NOTICE).
 */

package app.morphe.extension.redditisfun.privacy;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.settings.OAuthSettings;

/**
 * Full-screen subreddit search results screen styled to match RIF's post search results.
 */
public final class SubredditSearchActivity extends Activity {
    public static final String EXTRA_QUERY = "query";
    public static final String EXTRA_INCLUDE_NSFW = "include_nsfw";

    private static final String TAG = "RifpatchSubSearch";
    private static final int COLOR_TOOLBAR = 0xFF1F1F1F;
    private static final int COLOR_BG = 0xFF000000;
    private static final int COLOR_DIVIDER = 0xFF262626;
    private static final int COLOR_ACCENT = 0xFF81D4FA;
    private static final int COLOR_TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int COLOR_TEXT_SECONDARY = 0xFF9E9E9E;
    private static final int COLOR_TEXT_DESC = 0xFFBDBDBD;
    private static final int COLOR_NSFW = 0xFFEF5350;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private String query;
    private boolean includeNsfw;
    private boolean sortBySubscribers;

    private final List<SubredditResult> relevanceResults = new ArrayList<>();
    private final List<SubredditResult> displayedResults = new ArrayList<>();

    private ProgressBar progressBar;
    private TextView emptyView;
    private ListView listView;
    private ResultAdapter adapter;
    private TextView tabRelevance;
    private TextView tabSubscribers;
    private View indicatorRelevance;
    private View indicatorSubscribers;

    private static final class SubredditResult {
        final String name;
        final long subscribers;
        final boolean over18;
        final String description;

        SubredditResult(String name, long subscribers, boolean over18, String description) {
            this.name = name;
            this.subscribers = subscribers;
            this.over18 = over18;
            this.description = description;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setStatusBarColor(COLOR_BG);

        query = getIntent().getStringExtra(EXTRA_QUERY);
        if (query == null) query = "";
        includeNsfw = getIntent().getBooleanExtra(EXTRA_INCLUDE_NSFW, false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);

        root.addView(buildToolbar());
        root.addView(buildTabs());

        FrameLayout content = new FrameLayout(this);
        content.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        listView = new ListView(this);
        listView.setBackgroundColor(COLOR_BG);
        listView.setDivider(new ColorDrawable(COLOR_DIVIDER));
        listView.setDividerHeight(dp(1));
        adapter = new ResultAdapter();
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= displayedResults.size()) return;
            SubredditResult item = displayedResults.get(position);
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.reddit.com/r/" + item.name));
            intent.setPackage(getPackageName());
            startActivity(intent);
        });
        content.addView(listView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        progressBar = new ProgressBar(this);
        FrameLayout.LayoutParams pbLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pbLp.gravity = Gravity.CENTER;
        content.addView(progressBar, pbLp);

        emptyView = new TextView(this);
        emptyView.setText("No matching subreddits found");
        emptyView.setTextColor(COLOR_TEXT_SECONDARY);
        emptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        emptyView.setVisibility(View.GONE);
        FrameLayout.LayoutParams evLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        evLp.gravity = Gravity.CENTER;
        content.addView(emptyView, evLp);

        root.addView(content);
        setContentView(root);

        updateTabStyles();
        loadResults();
    }

    private View buildToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(COLOR_TOOLBAR);
        bar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        bar.setPadding(dp(4), 0, dp(4), 0);

        TextView back = new TextView(this);
        back.setText("\u2190");
        back.setTextColor(COLOR_TEXT_PRIMARY);
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        back.setGravity(Gravity.CENTER);
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        back.setOnClickListener(v -> finish());
        bar.addView(back);

        TextView title = new TextView(this);
        title.setText("\"" + query + "\" subreddit results");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.setMargins(dp(8), 0, dp(8), 0);
        title.setLayoutParams(titleLp);
        bar.addView(title);

        TextView refresh = new TextView(this);
        refresh.setText("\u21BB");
        refresh.setTextColor(COLOR_TEXT_PRIMARY);
        refresh.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        refresh.setGravity(Gravity.CENTER);
        refresh.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        refresh.setOnClickListener(v -> loadResults());
        bar.addView(refresh);

        return bar;
    }

    private View buildTabs() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBackgroundColor(COLOR_TOOLBAR);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        tabRelevance = new TextView(this);
        indicatorRelevance = new View(this);
        row.addView(buildTabCell(tabRelevance, indicatorRelevance, "RELEVANCE", false));

        tabSubscribers = new TextView(this);
        indicatorSubscribers = new View(this);
        row.addView(buildTabCell(tabSubscribers, indicatorSubscribers, "SUBSCRIBERS", true));

        return row;
    }

    private View buildTabCell(TextView label, View indicator, String text, boolean bySubscribers) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        label.setText(text);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setGravity(Gravity.CENTER);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        cell.addView(label);

        indicator.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(2)));
        cell.addView(indicator);

        cell.setOnClickListener(v -> {
            if (sortBySubscribers != bySubscribers) {
                sortBySubscribers = bySubscribers;
                updateTabStyles();
                applySort();
            }
        });
        return cell;
    }

    private void updateTabStyles() {
        tabRelevance.setTextColor(sortBySubscribers ? COLOR_TEXT_SECONDARY : COLOR_TEXT_PRIMARY);
        indicatorRelevance.setBackgroundColor(sortBySubscribers ? Color.TRANSPARENT : COLOR_ACCENT);
        tabSubscribers.setTextColor(sortBySubscribers ? COLOR_TEXT_PRIMARY : COLOR_TEXT_SECONDARY);
        indicatorSubscribers.setBackgroundColor(sortBySubscribers ? COLOR_ACCENT : Color.TRANSPARENT);
    }

    private void applySort() {
        displayedResults.clear();
        displayedResults.addAll(relevanceResults);
        if (sortBySubscribers) {
            Collections.sort(displayedResults, (a, b) -> Long.compare(b.subscribers, a.subscribers));
        }
        adapter.notifyDataSetChanged();
    }

    private void loadResults() {
        progressBar.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        listView.setVisibility(View.INVISIBLE);

        EXECUTOR.execute(() -> {
            try {
                String token = AnonymousBrowsing.getAnonymousToken(null);
                String encoded = URLEncoder.encode(query, "UTF-8");
                String url = "https://oauth.reddit.com/subreddits/search.json?q=" + encoded
                        + "&limit=50&include_over_18=" + (includeNsfw ? "on" : "off")
                        + "&raw_json=1";
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                try {
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(15_000);
                    conn.setReadTimeout(15_000);
                    conn.setRequestProperty("Authorization", "Bearer " + token);
                    String ua = OAuthSettings.getConfiguredUserAgent();
                    if (ua != null && !ua.isEmpty()) {
                        conn.setRequestProperty("User-Agent", ua);
                    }
                    int code = conn.getResponseCode();
                    String body = AnonymousBrowsing.readStream(
                            code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
                    if (code < 200 || code >= 300) {
                        throw new IOException("HTTP " + code);
                    }
                    JSONObject root = new JSONObject(body);
                    JSONArray children = root.optJSONObject("data") != null
                            ? root.optJSONObject("data").optJSONArray("children") : null;
                    List<SubredditResult> parsed = new ArrayList<>();
                    if (children != null) {
                        for (int i = 0; i < children.length(); i++) {
                            JSONObject child = children.optJSONObject(i);
                            JSONObject data = child != null ? child.optJSONObject("data") : null;
                            if (data == null) continue;
                            String name = data.optString("display_name", "");
                            if (name.isEmpty()) continue;
                            boolean over18 = data.optBoolean("over18", false);
                            if (!includeNsfw && over18) continue;
                            long subs = data.optLong("subscribers", -1L);
                            String desc = data.optString("public_description", "").trim();
                            parsed.add(new SubredditResult(name, subs, over18, desc));
                        }
                    }
                    MAIN.post(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        progressBar.setVisibility(View.GONE);
                        relevanceResults.clear();
                        relevanceResults.addAll(parsed);
                        applySort();
                        if (displayedResults.isEmpty()) {
                            emptyView.setVisibility(View.VISIBLE);
                            listView.setVisibility(View.GONE);
                        } else {
                            emptyView.setVisibility(View.GONE);
                            listView.setVisibility(View.VISIBLE);
                        }
                    });
                } finally {
                    conn.disconnect();
                }
            } catch (Exception e) {
                Log.w(TAG, "Subreddit search failed", e);
                MAIN.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    progressBar.setVisibility(View.GONE);
                    emptyView.setText("Search failed: " + e.getMessage());
                    emptyView.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Subreddit search failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private final class ResultAdapter extends BaseAdapter {
        private final NumberFormat numberFormat = NumberFormat.getIntegerInstance(Locale.getDefault());

        @Override
        public int getCount() {
            return displayedResults.size();
        }

        @Override
        public Object getItem(int position) {
            return displayedResults.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row = new LinearLayout(SubredditSearchActivity.this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(16), dp(12), dp(16), dp(12));

            SubredditResult item = displayedResults.get(position);

            LinearLayout header = new LinearLayout(SubredditSearchActivity.this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);

            TextView nameView = new TextView(SubredditSearchActivity.this);
            nameView.setText("r/" + item.name);
            nameView.setTextColor(COLOR_TEXT_PRIMARY);
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            nameView.setTypeface(Typeface.DEFAULT_BOLD);
            header.addView(nameView);

            if (item.over18) {
                TextView nsfwView = new TextView(SubredditSearchActivity.this);
                nsfwView.setText("NSFW");
                nsfwView.setTextColor(COLOR_NSFW);
                nsfwView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                nsfwView.setTypeface(Typeface.DEFAULT_BOLD);
                LinearLayout.LayoutParams nsfwLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nsfwLp.setMargins(dp(8), 0, 0, 0);
                nsfwView.setLayoutParams(nsfwLp);
                header.addView(nsfwView);
            }
            row.addView(header);

            if (item.subscribers >= 0) {
                TextView meta = new TextView(SubredditSearchActivity.this);
                meta.setText(numberFormat.format(item.subscribers) + " subscribers");
                meta.setTextColor(COLOR_TEXT_SECONDARY);
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                meta.setPadding(0, dp(2), 0, 0);
                row.addView(meta);
            }

            if (!item.description.isEmpty()) {
                TextView desc = new TextView(SubredditSearchActivity.this);
                desc.setText(item.description);
                desc.setTextColor(COLOR_TEXT_DESC);
                desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                desc.setMaxLines(2);
                desc.setEllipsize(TextUtils.TruncateAt.END);
                desc.setPadding(0, dp(4), 0, 0);
                row.addView(desc);
            }

            return row;
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
