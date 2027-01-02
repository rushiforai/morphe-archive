package dev.ytmruskippper.skipper;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A row with statistics, which its key selects. Updates itself while it is on the screen. */
@SuppressWarnings("deprecation")
public final class StatusPreference extends Preference {
    private static final long UPDATE_INTERVAL_MS = 2000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService READER = Executors.newSingleThreadExecutor();

    private View row;
    private final Runnable update = this::update;

    public StatusPreference(Context context, AttributeSet attributes) {
        super(context, attributes);
        setSelectable(false);
        setSummary("…");
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        TextView summary = view.findViewById(android.R.id.summary);
        if (summary != null) summary.setMaxLines(Integer.MAX_VALUE);
        row = view;
        MAIN.removeCallbacks(update);
        MAIN.post(update);
    }

    private void update() {
        // Rows are bound before they are attached, and the next bind starts the updates again.
        if (row == null || !row.isAttachedToWindow()) {
            row = null;
            return;
        }
        READER.execute(() -> {
            String text = text();
            MAIN.post(() -> {
                // A new text binds the row again. Either way there is only one update waiting.
                setSummary(text);
                MAIN.removeCallbacks(update);
                MAIN.postDelayed(update, UPDATE_INTERVAL_MS);
            });
        });
    }

    private String text() {
        try {
            switch (getKey()) {
                case "ytm_ru_skip_stats_artists": return TrackSkipper.cacheStatistics().artistsText();
                case "ytm_ru_skip_stats_countries": return TrackSkipper.cacheStatistics().countriesText();
                case "ytm_ru_skip_stats_lookups": return CacheStatistics.lookupsText(
                        Statistics.get(Statistics.CACHE_HITS), Statistics.get(Statistics.LOOKUPS),
                        Statistics.get(Statistics.FAILED_LOOKUPS), Statistics.since());
                case "ytm_ru_skip_stats_storage": return TrackSkipper.cacheStatistics().storageText();
                case "ytm_ru_skip_stats_prefill_state": return CachePrefill.status().stateText();
                case "ytm_ru_skip_stats_prefill_progress": return CachePrefill.status().progressText();
                case "ytm_ru_skip_stats_prefill_pace": return CachePrefill.status().paceText();
                default: return "";
            }
        } catch (RuntimeException error) {
            Log.w("YtmRuSkipper", "Could not read the statistics", error);
            return "Not available";
        }
    }
}
