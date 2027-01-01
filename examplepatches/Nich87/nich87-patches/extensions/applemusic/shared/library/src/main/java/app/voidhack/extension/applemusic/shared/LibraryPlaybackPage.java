package app.voidhack.extension.applemusic.shared;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.appearance.SettingsPage;

public abstract class LibraryPlaybackPage extends SettingsPage implements Application.ActivityLifecycleCallbacks {
    protected final LinearLayout selectors = column();
    protected final LibraryQueuePlayer playback = new LibraryQueuePlayer(activity, this::updatePlayback);
    protected ExecutorService worker;
    protected AtomicBoolean cancelled = new AtomicBoolean();

    private final String prefix;
    private final ExecutorService artwork = Executors.newFixedThreadPool(3);
    private final LruCache<String, Bitmap> covers = new LruCache<>(48);
    private final LinearLayout player = new LinearLayout(activity);
    private final TextView nowTitle = line("", 15, primary);
    private final TextView nowArtist = line("", 13, secondary);
    private final ImageButton playPause = iconButton("play", playerLabel("play"), playback::toggle);
    private boolean showingPause;

    public LibraryPlaybackPage(Activity activity, String prefix) {
        super(activity, LibraryStrings.text(activity, prefix + "title"), LibraryStrings.text(activity, "playback_back"));
        this.prefix = prefix;
        selectors.setPadding(dp(20), 0, dp(20), dp(8));
        root.addView(selectors);
        activity.registerActivityLifecycleCallbacks(this);
        dialog.setOnDismissListener(ignored -> {
            activity.unregisterActivityLifecycleCallbacks(this);
            cancelled.set(true);
            if (worker != null) worker.shutdownNow();
            artwork.shutdownNow();
            playback.close();
            onClosed();
        });
    }

    protected void onClosed() {}
    protected abstract void updateRows();

    @Override public void onActivityDestroyed(Activity owner) { dialog.dismiss(); }
    @Override public void onActivityCreated(Activity owner, Bundle state) {}
    @Override public void onActivityStarted(Activity owner) {}
    @Override public void onActivityResumed(Activity owner) {}
    @Override public void onActivityPaused(Activity owner) {}
    @Override public void onActivityStopped(Activity owner) {}
    @Override public void onActivitySaveInstanceState(Activity owner, Bundle state) {}

    protected final LinearLayout column() {
        LinearLayout view = new LinearLayout(activity);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    protected final String label(String key, Object... args) {
        return LibraryStrings.text(activity, prefix + key, args);
    }

    private String playerLabel(String key) {
        return LibraryStrings.text(activity, "playback_" + key);
    }

    protected final TextView refreshButton(Runnable action) {
        return button(playerLabel("refresh"), action);
    }

    protected final TextView button(String title, Runnable action) {
        TextView view = text(title, 16, true, accent);
        view.setGravity(Gravity.CENTER);
        view.setMinimumHeight(dp(48));
        view.setBackground(ripple(null));
        view.setFocusable(true);
        view.setOnClickListener(v -> action.run());
        return view;
    }

    protected final void post(AtomicBoolean stop, Runnable action) {
        activity.runOnUiThread(() -> {
            if (!stop.get() && dialog.isShowing() && !activity.isDestroyed() && !activity.isFinishing()) action.run();
        });
    }

    protected final AtomicBoolean restart() {
        cancelled.set(true);
        if (worker != null) worker.shutdownNow();
        worker = Executors.newFixedThreadPool(2);
        cancelled = new AtomicBoolean();
        return cancelled;
    }

    protected final TextView line(String value, int size, int color) {
        TextView view = text(value, size, false, color);
        view.setSingleLine();
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    protected final int icon(String name) {
        return LibraryStrings.id(activity, "drawable", "media3_icon_" + name);
    }

    protected final ImageButton iconButton(String name, String description, Runnable action) {
        ImageButton button = new ImageButton(activity);
        button.setImageResource(icon(name));
        button.setImageTintList(ColorStateList.valueOf(primary));
        button.setContentDescription(description);
        button.setScaleType(ImageView.ScaleType.FIT_CENTER);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setBackground(ripple(null));
        button.setOnClickListener(v -> action.run());
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        return button;
    }

    protected final void addPlayer() {
        player.setVisibility(View.GONE);
        player.setGravity(Gravity.CENTER_VERTICAL);
        player.setBackground(round(cardFill, 12));
        player.setPaddingRelative(dp(14), dp(6), dp(6), dp(6));
        LinearLayout info = column();
        info.addView(nowTitle);
        info.addView(nowArtist);
        player.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        player.addView(iconButton("previous", playerLabel("previous"), () -> playback.skip(false)));
        player.addView(playPause);
        player.addView(iconButton("next", playerLabel("next"), () -> playback.skip(true)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dp(12), dp(4), dp(12), dp(8));
        root.addView(player, params);
        playback.connect();
    }

    private void updatePlayback() {
        String title = playback.title();
        player.setVisibility(TextUtils.isEmpty(title) ? View.GONE : View.VISIBLE);
        nowTitle.setText(title);
        nowArtist.setText(playback.artist());
        if (showingPause != playback.playing()) {
            showingPause = playback.playing();
            String action = showingPause ? "pause" : "play";
            playPause.setImageResource(icon(action));
            playPause.setContentDescription(playerLabel(action));
        }
        updateRows();
    }

    protected final void playIds(List<String> ids) {
        if (!playback.play(ids)) Toast.makeText(activity, playerLabel("play_failed"), Toast.LENGTH_LONG).show();
    }

    public final class TrackView extends LinearLayout {
        private final ImageView cover = new ImageView(activity);
        private final ImageView action = new ImageView(activity);
        private final TextView title = line("", 16, primary);
        private final TextView artist = line("", 14, secondary);
        private final TextView detail = line("", 12, secondary);
        private String id;
        private volatile String coverKey;
        private AtomicBoolean coverLoad;

        public TrackView() {
            super(activity);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(0, dp(9), 0, dp(9));
            FrameLayout sleeve = new FrameLayout(activity);
            sleeve.setBackground(round(cardFill, 6));
            sleeve.setClipToOutline(true);
            cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
            sleeve.addView(cover, new FrameLayout.LayoutParams(-1, -1));
            action.setImageTintList(ColorStateList.valueOf(Color.WHITE));
            action.setBackgroundColor(0x40000000);
            action.setPadding(dp(15), dp(15), dp(15), dp(15));
            sleeve.addView(action, new FrameLayout.LayoutParams(-1, -1));
            addView(sleeve, new LayoutParams(dp(56), dp(56)));
            LinearLayout info = column();
            info.setPaddingRelative(dp(12), 0, dp(4), 0);
            info.addView(title);
            info.addView(artist);
            info.addView(detail);
            addView(info, new LayoutParams(0, -2, 1));
        }

        public void bind(String catalogId, String name, String byline, String subtitle, String image) {
            id = catalogId;
            title.setText(name);
            artist.setText(byline);
            artist.setVisibility(byline.isEmpty() ? GONE : VISIBLE);
            detail.setText(subtitle);
            detail.setVisibility(subtitle.isEmpty() ? GONE : VISIBLE);
            updatePlayback();
            if (image.equals(coverKey) && coverLoad == cancelled) return;
            coverLoad = cancelled;
            coverKey = image;
            Bitmap cached = covers.get(image);
            cover.setImageBitmap(cached);
            if (cached != null || image.isEmpty()) return;
            boolean local = image.startsWith("content://") && LibraryArtwork.isArtworkAuthority(
                    activity.getPackageName(), Uri.parse(image).getAuthority());
            if (!local && !LibraryArtwork.isAllowedArtworkUrl(image)) return;
            AtomicBoolean stop = cancelled;
            artwork.execute(() -> {
                if (stop.get() || !image.equals(coverKey)) return;
                Bitmap bitmap = local
                        ? LibraryArtwork.decodeContentArtwork(activity.getApplicationContext(), image, 160)
                        : LibraryArtwork.downloadBitmap(image);
                if (bitmap == null || stop.get()) return;
                covers.put(image, bitmap);
                LibraryPlaybackPage.this.post(stop, () -> {
                    if (image.equals(coverKey)) cover.setImageBitmap(bitmap);
                });
            });
        }

        public void updatePlayback() {
            boolean current = !id.isEmpty() && id.equals(playback.currentId());
            title.setTextColor(current ? accent : primary);
            action.setVisibility(id.isEmpty() ? GONE : VISIBLE);
            if (id.isEmpty()) return;
            String control = current && playback.playing() ? "pause" : "play";
            action.setImageResource(icon(control));
            action.setContentDescription(playerLabel(control));
        }
    }
}
