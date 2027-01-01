package app.voidhack.extension.applemusic.recommendations;

import app.voidhack.extension.applemusic.shared.LibraryPlaybackPage;
import app.voidhack.extension.applemusic.shared.AmpCatalog;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.recommendations.RecentPlayback.Item;

final class PlaybackHistoryPage extends LibraryPlaybackPage {
    private static final int DEVICE = 0, SONGS = 1, COLLECTIONS = 2;

    private final List<Item> items = new ArrayList<>();
    private final ListView list = new ListView(activity);
    private final HistoryAdapter adapter = new HistoryAdapter();
    private final TextView heading = sectionHeader("");
    private final TextView status = text("", 15, false, secondary);
    private final TextView more;
    private int section;
    private int nextOffset;

    PlaybackHistoryPage(Activity activity) {
        super(activity, "history_");
        LinearLayout toolbar = new LinearLayout(activity);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPaddingRelative(dp(20), 0, dp(12), 0);
        heading.setPadding(0, 0, dp(8), 0);
        toolbar.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        TextView refresh = refreshButton(() -> show(section));
        refresh.setPadding(dp(10), 0, dp(10), 0);
        toolbar.addView(refresh);
        root.addView(toolbar);

        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(24), dp(24), dp(24), dp(16));
        root.addView(status);
        list.setPaddingRelative(dp(20), 0, dp(20), dp(12));
        list.setClipToPadding(false);
        list.setDivider(new ColorDrawable(separator));
        list.setDividerHeight(1);
        more = button(label("more"), () -> load(nextOffset));
        LinearLayout footer = column();
        footer.addView(more);
        list.addFooterView(footer, null, false);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (position < items.size()) select(items.get(position));
        });
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        addPlayer();
        show(DEVICE);
    }

    private void show(int target) {
        restart();
        section = target;
        selectors.removeAllViews();
        addSegments(selectors, new int[]{DEVICE, SONGS, COLLECTIONS},
                new String[]{label("device"), label("music"), label("collections")}, section,
                selected -> { if (selected != section) show(selected); });
        heading.setText(label(section == DEVICE ? "on_device" : section == SONGS ? "recent_songs" : "recent_collections"));
        items.clear();
        adapter.notifyDataSetChanged();
        list.setSelection(0);
        load(0);
    }

    private void load(int offset) {
        AtomicBoolean stop = cancelled;
        int source = section;
        status.setVisibility(offset == 0 ? View.VISIBLE : View.GONE);
        status.setText(label("loading"));
        more.setEnabled(false);
        more.setVisibility(offset == 0 ? View.GONE : View.VISIBLE);
        more.setText(label("loading"));
        worker.execute(() -> {
            if (stop.get()) return;
            try {
                RecentPlayback page;
                if (source == DEVICE) {
                    page = RecentPlayback.device(activity.getPackageName(), stop);
                } else {
                    boolean collections = source == COLLECTIONS;
                    byte[] response = new AmpCatalog(stop).ampGet(
                            "recent_playback", RecentPlayback.url(collections, offset));
                    page = RecentPlayback.parse(response, collections, offset);
                }
                post(stop, () -> {
                    items.addAll(page.items);
                    nextOffset = page.nextOffset;
                    more.setText(label("more"));
                    more.setEnabled(true);
                    more.setVisibility(nextOffset < 0 ? View.GONE : View.VISIBLE);
                    status.setText(label(source == DEVICE ? "device_empty" : "empty"));
                    status.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
                    adapter.notifyDataSetChanged();
                });
            } catch (ReflectiveOperationException | IOException | RuntimeException failure) {
                post(stop, () -> {
                    if (offset == 0) {
                        status.setText(label(source == DEVICE ? "device_failed" : "failed"));
                    } else {
                        more.setText(label("retry"));
                        more.setEnabled(true);
                    }
                });
            }
        });
    }

    private void select(Item item) {
        if (!item.enabled()) return;
        if (item.url.isEmpty()) {
            playIds(Collections.singletonList(item.id));
            return;
        }
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(item.url)).setPackage(activity.getPackageName()));
            dialog.dismiss();
        } catch (ActivityNotFoundException | SecurityException failure) {
            Toast.makeText(activity, label("open_failed"), Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void updateRows() {
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child instanceof TrackView) ((TrackView) child).updatePlayback();
        }
    }

    private final class HistoryAdapter extends BaseAdapter {
        @Override public int getCount() { return items.size(); }
        @Override public Item getItem(int position) { return items.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public boolean areAllItemsEnabled() { return false; }
        @Override public boolean isEnabled(int position) { return getItem(position).enabled(); }

        @Override public View getView(int position, View recycled, ViewGroup parent) {
            TrackView row = recycled instanceof TrackView ? (TrackView) recycled : new TrackView();
            Item item = getItem(position);
            boolean song = item.url.isEmpty();
            String detail = song ? item.album : label(item.type);
            if (!item.enabled()) detail = label("unavailable");
            row.bind(song ? item.id : "", item.title, item.artist, detail, item.artwork);
            return row;
        }
    }
}
