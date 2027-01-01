package app.voidhack.extension.applemusic.smartplaylist;

import android.app.Activity;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistLibrary.Track;

/** A read-only preview of the evaluated order. Playback stays on Apple's playlist page. */
final class SmartPlaylistPreview extends SmartPlaylistPage {
    SmartPlaylistPreview(Activity activity, List<Track> tracks) {
        super(activity, "preview_title");
        new SmartPlaylistDialog(activity, dialog, null, null);
        TextView count = text(tracks.isEmpty() ? label("empty")
                : label(tracks.size() == 1 ? "result_one" : "result", tracks.size()), 15, true, ui.secondary);
        count.setPadding(dp(20), dp(10), dp(20), dp(14));
        root.addView(count);
        ListView list = new ListView(activity);
        list.setDivider(null);
        list.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return tracks.size(); }
            @Override public Track getItem(int i) { return tracks.get(i); }
            @Override public long getItemId(int i) { return i; }
            @Override public boolean isEnabled(int position) { return false; }
            @Override public boolean areAllItemsEnabled() { return false; }
            @Override public View getView(int i, View recycled, ViewGroup parent) {
                Row row = recycled instanceof Row ? (Row) recycled : new Row();
                Track track = getItem(i);
                row.index.setText(Integer.toString(i + 1));
                row.setAlpha(track.playable ? 1 : .55f);
                row.title.setText(track.label("getTitle"));
                row.artist.setText(track.playable ? track.label("getArtistName") : label("unavailable"));
                return row;
            }
        });
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private final class Row extends LinearLayout {
        final TextView index = text("", 13, false, ui.secondary);
        final TextView title = text("", 16, false, ui.primary);
        final TextView artist = text("", 13, false, ui.secondary);
        Row() {
            super(activity);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(dp(60));
            setPadding(dp(20), dp(6), dp(16), dp(6));
            addView(index, new LayoutParams(dp(46), -2));
            LinearLayout labels = ui.group(true);
            artist.setPadding(0, dp(3), 0, 0);
            for (TextView label : new TextView[]{title, artist}) {
                label.setSingleLine();
                label.setEllipsize(TextUtils.TruncateAt.END);
                labels.addView(label);
            }
            addView(labels, new LayoutParams(0, -2, 1));
        }
    }
}
