/*
 * Modified by lavin33, 2026-12-04.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-26.
 * Modified by lavinhoque33, 2026-11-10.
 * Written by lavinhoque33, 2026-11-10.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.widget.Button;
import android.widget.HorizontalScrollView;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.music.shared.VideoInformation;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.patches.flyout.SongMenus;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * The page of No Playlist: the songs that have a stream copy and belong to no downloaded playlist or album. It is our
 * own full screen page over the Downloads view, as the songs list has no page of the app to open, online or offline;
 * Back returns to the Downloads view. A tap plays the list in its shown order from the tapped song, from the copies:
 * offline as one queue; online as the app's own watch of the song (so radio and lyrics stay).
 * Every song has a check at the right end and the app's regular song menu just left of it. Remove download asks the
 * same confirmation as any other song menu and updates this page once the copy is gone.
 */
final class NoPlaylistDialog {
    private static final int ROW_HEIGHT_DP = 64;
    private static final int COVER_DP = 48;
    private static final int COVER_PIXELS = 96;
    private static final int HEADER_HEIGHT_DP = 56;
    private static final int CHECK_DP = 20;
    private static final int MENU_DP = 40;
    private static volatile WeakReference<SongsAdapter> displayedAdapter = new WeakReference<>(null);
    private static final CoalescedRunner refresh = new CoalescedRunner(
            Utils::runOnBackgroundThread, NoPlaylistDialog::refreshRows);

    private NoPlaylistDialog() {}

    /** Shows the rows before loading the visible covers. */
    static void show() {
        Utils.runOnBackgroundThread(() -> {
            try {
                List<OfflineWatchNext.Item> songs = OfflineReplay.queueOf(OfflineReplay.SONGS);
                Utils.runOnMainThread(() -> display(songs));
                SongMenus.backfill();
            } catch (Exception ex) {
                Logger.printException(() -> "NoPlaylistDialog: could not read the songs", ex);
            }
        });
    }

    private static Bitmap coverOf(String videoId) {
        byte[] bytes = OfflineStreamBrowse.thumbnail(videoId);
        if (bytes == null) return null;

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = Math.max(1, Math.min(bounds.outWidth, bounds.outHeight) / COVER_PIXELS);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
    }

    private static void display(List<OfflineWatchNext.Item> songs) {
        Activity activity = Utils.getActivity();
        if (activity == null) {
            Logger.printDebug(() -> "NoPlaylistDialog: no activity to show the list in");
            return;
        }
        try {
            Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
            LinearLayout page = new LinearLayout(activity);
            page.setOrientation(LinearLayout.VERTICAL);
            page.setFitsSystemWindows(true);
            page.setBackgroundColor(BaseThemeUtils.getAppBackgroundColor());
            TextView count = new TextView(activity);
            page.addView(headerOf(activity, count, dialog));
            ListView list = listOf(activity, songs, dialog, count);
            SongsAdapter adapter = (SongsAdapter) list.getAdapter();
            page.addView(CustomDialog.createSearchBar(activity, str("morphe_music_transfer_search"),
                    adapter::search));
            page.addView(adapter.actions());
            page.addView(list,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            showCount(count, songs.size());

            dialog.setContentView(page);
            dialog.show();
            refresh.request();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        } catch (WindowManager.BadTokenException ex) {
            Logger.printException(() -> "Could not show the No Playlist page", ex);
        }
    }

    /** The back arrow, the title and the count of songs. */
    private static LinearLayout headerOf(Context context, TextView count, Dialog dialog) {
        int foreground = BaseThemeUtils.getAppForegroundColor();
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Utils.dipToPixels(HEADER_HEIGHT_DP)));

        TextView back = new TextView(context);
        back.setText("\u2190");
        back.setTextSize(24);
        back.setTextColor(foreground);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(view -> dialog.dismiss());
        header.addView(back, new LinearLayout.LayoutParams(Utils.dipToPixels(HEADER_HEIGHT_DP),
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(context);
        title.setText(str("morphe_music_downloads_no_playlist"));
        title.setTextSize(20);
        title.setTextColor(foreground);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);
        count.setTextSize(13);
        count.setTextColor(foreground & 0xB3FFFFFF);
        texts.addView(count);
        header.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return header;
    }

    private static void showCount(TextView count, int songs) {
        count.setText(songs == 1
                ? str("morphe_music_offline_library_song_one")
                : str("morphe_music_offline_library_songs_count", songs));
    }

    static void onCopiesChanged() {
        if (displayedAdapter.get() != null) refresh.request();
    }

    private static void refreshRows() {
        SongsAdapter adapter = displayedAdapter.get();
        if (adapter == null) return;
        try {
            List<OfflineWatchNext.Item> songs = OfflineReplay.queueOf(OfflineReplay.SONGS);
            Utils.runOnMainThread(() -> {
                if (displayedAdapter.get() == adapter) adapter.replaceSongs(songs);
            });
            SongMenus.backfill();
        } catch (Exception ex) {
            Logger.printException(() -> "NoPlaylistDialog: could not refresh the songs", ex);
        }
    }

    private static ListView listOf(Context context, List<OfflineWatchNext.Item> songs, Dialog dialog, TextView count) {
        ListView list = new ListView(context);
        list.setDivider(null);
        SongsAdapter adapter = new SongsAdapter(context, songs, dialog, count);
        list.setAdapter(adapter);
        displayedAdapter = new WeakReference<>(adapter);
        dialog.setOnDismissListener(ignored -> {
            if (displayedAdapter.get() == adapter) displayedAdapter.clear();
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (!(view.getTag() instanceof OfflineWatchNext.Item song)) return;
            if (!adapter.selected.isEmpty()) adapter.toggle(song.videoId());
            else adapter.play(song.videoId(), false);
        });
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            if (!(view.getTag() instanceof OfflineWatchNext.Item song)) return false;
            adapter.toggle(song.videoId());
            return true;
        });
        return list;
    }

    /** One row per song: its cover, its title, its artist with its length, its menu and its check. */
    private static final class SongsAdapter extends BaseAdapter {
        private final Context context;
        private List<OfflineWatchNext.Item> songs;
        private List<OfflineWatchNext.Item> all;
        private final java.util.Set<String> selected = new java.util.HashSet<>();
        private int sort;
        private String query = "";
        private final LruCache<String, Bitmap> covers = new LruCache<>(48);
        private final Dialog dialog;
        private final TextView count;

        SongsAdapter(Context context, List<OfflineWatchNext.Item> songs, Dialog dialog, TextView count) {
            this.context = context;
            this.all = songs;
            this.songs = songs;
            this.dialog = dialog;
            this.count = count;
        }

        void replaceSongs(List<OfflineWatchNext.Item> updated) {
            if (all.equals(updated)) return;
            all = updated;
            selected.retainAll(LooseSelection.select(all, java.util.Set.of(), false, ""));
            if (updated.isEmpty()) dialog.dismiss();
            else refreshList();
        }

        void search(String value) {
            query = value;
            selected.clear();
            refreshList();
        }

        private void refreshList() {
            songs = LooseSelection.filter(all, query, sort);
            updateCount();
        }

        private void updateCount() {
            if (selected.isEmpty()) showCount(count, songs.size());
            else count.setText(str("morphe_music_transfer_selected", selected.size()));
            notifyDataSetChanged();
        }

        void toggle(String id) {
            if (!selected.add(id)) selected.remove(id);
            updateCount();
        }

        void play(String id, boolean shuffle) {
            var ids = LooseSelection.select(songs, selected, shuffle, VideoInformation.getVideoId());
            if (ids.isEmpty()) return;
            if (OfflineReplay.playLooseSong(id == null ? ids.get(0) : id, ids)) dialog.dismiss();
            else Utils.showToastShort(str("morphe_music_offline_library_not_ready"));
        }

        private void enqueue(boolean next) {
            var ids = LooseSelection.select(songs, selected, false, "");
            if (next) java.util.Collections.reverse(ids);
            for (String id : ids) {
                if (!OfflineReplay.dispatchCommand(OnlineQueueCommand.insert(id, next))) {
                    Utils.showToastShort(str("morphe_music_offline_library_not_ready"));
                    return;
                }
            }
            selected.clear();
            updateCount();
        }

        View actions() {
            var scroll = new HorizontalScrollView(context);
            var row = new LinearLayout(context);
            scroll.addView(row);
            button(row, str("morphe_music_transfer_play"), () -> play(null, false));
            button(row, str("morphe_music_transfer_shuffle"), () -> play(null, true));
            Button order = button(row, str("morphe_music_transfer_order_0"), null);
            order.setOnClickListener(view -> {
                sort = (sort + 1) % 3;
                order.setText(str("morphe_music_transfer_order_" + sort));
                refreshList();
            });
            button(row, str("queue_play_next"), () -> enqueue(true));
            button(row, str("queue_add"), () -> enqueue(false));
            button(row, str("morphe_music_transfer_select"), () -> {
                if (selected.size() == songs.size()) selected.clear();
                else selected.addAll(LooseSelection.select(songs, java.util.Set.of(), false, ""));
                updateCount();
            });
            return scroll;
        }

        private Button button(LinearLayout row, String text, Runnable click) {
            Button button = CustomDialog.createButton(context, null, text, click, false, false);
            var params = new LinearLayout.LayoutParams(-2, Utils.dipToPixels(40));
            params.setMarginStart(Utils.dipToPixels(8));
            row.addView(button, params);
            return button;
        }

        @Override public int getCount() {
            return songs.size();
        }

        @Override public Object getItem(int position) {
            return songs.get(position);
        }

        @Override public long getItemId(int position) {
            return position;
        }

        @Override public View getView(int position, View recycled, ViewGroup parent) {
            OfflineWatchNext.Item song = songs.get(position);
            LinearLayout row = recycled instanceof LinearLayout view ? view : newRow();
            ImageView cover = (ImageView) row.getChildAt(0);
            LinearLayout texts = (LinearLayout) row.getChildAt(1);

            row.setTag(song);
            row.setBackgroundColor(selected.contains(song.videoId()) ? 0x334CAF50 : 0);
            row.setSelected(selected.contains(song.videoId()));
            loadCover(cover, song.videoId());
            ((TextView) texts.getChildAt(0)).setText(song.title());
            String subtitle = OfflineLibraryLogic.songSubtitle(song.artist(), song.durationMs());
            ((TextView) texts.getChildAt(1)).setText(subtitle);
            row.getChildAt(2).setOnClickListener(menu -> showMenu(menu, song));
            return row;
        }

        private void loadCover(ImageView view, String songId) {
            if (songId.equals(view.getTag())) return;
            view.setTag(songId);
            Bitmap cached = covers.get(songId);
            view.setImageBitmap(cached);
            if (cached != null) return;

            Utils.runOnBackgroundThread(() -> {
                Bitmap bitmap = coverOf(songId);
                if (bitmap == null) return;
                covers.put(songId, bitmap);
                Utils.runOnMainThread(() -> {
                    if (songId.equals(view.getTag())) view.setImageBitmap(bitmap);
                });
            });
        }

        private LinearLayout newRow() {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    Utils.dipToPixels(ROW_HEIGHT_DP)));

            int coverSize = Utils.dipToPixels(COVER_DP);
            ImageView cover = new ImageView(context);
            cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
            row.addView(cover, new LinearLayout.LayoutParams(coverSize, coverSize));

            LinearLayout texts = new LinearLayout(context);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(Utils.dipToPixels(12), 0, 0, 0);
            texts.addView(textView(16, true, BaseThemeUtils.getAppForegroundColor()));
            texts.addView(textView(13, false, BaseThemeUtils.getAppForegroundColor() & 0xB3FFFFFF));
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            // The menu is just left of the check, which stays at the right end of the row.
            TextView menu = new TextView(context);
            menu.setText("\u22EE");
            menu.setTextSize(22);
            menu.setTextColor(BaseThemeUtils.getAppForegroundColor());
            menu.setGravity(Gravity.CENTER);
            row.addView(menu, new LinearLayout.LayoutParams(Utils.dipToPixels(MENU_DP),
                    ViewGroup.LayoutParams.MATCH_PARENT));

            // The check of a stream copy sits at the right end of the row.
            Drawable check = DownloadedCheck.createDrawable(context);
            if (check != null) {
                DownloadedCheck.tint(check, BaseThemeUtils.isDarkModeEnabled());
                ImageView mark = new ImageView(context);
                mark.setImageDrawable(check);
                int size = Utils.dipToPixels(CHECK_DP);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
                params.setMarginEnd(Utils.dipToPixels(16));
                row.addView(mark, params);
            }
            return row;
        }

        private void showMenu(View anchor, OfflineWatchNext.Item song) {
            SongMenus.open(song.videoId(), anchor, dialog);
        }

        private TextView textView(int sizeSp, boolean bold, int color) {
            TextView view = new TextView(context);
            view.setTextSize(sizeSp);
            view.setTextColor(color);
            view.setSingleLine(true);
            view.setEllipsize(TextUtils.TruncateAt.END);
            if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
            return view;
        }
    }
}
