package app.voidhack.extension.applemusic.glass;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.SettingsPage;

/** Inflate the host's current mini-player variant without binding its playback model. */
final class GlassPreviewPlayer extends FrameLayout {
    private static final String[] TRACKS = {"Daybreak", "Blue Hour", "Afterglow"};
    static final int[][] COLORS = {
            {0xffffbf74, 0xfffc4578, 0xff6532b1},
            {0xff95f4da, 0xff3084e8, 0xff241264},
            {0xfffa99c8, 0xffed6038, 0xff5a1760}
    };

    private final GlassPreview preview;
    private final SettingsPage page;
    private final ImageView cover;
    private final TextView title;
    private final TextView artist;
    private final ImageView play;
    private int track;
    private boolean playing;
    private boolean shuffle;
    private boolean lyrics;

    GlassPreviewPlayer(SettingsPage page, GlassPreview preview, boolean split) {
        super(page.activity);
        this.page = page;
        this.preview = preview;
        LayoutInflater.from(getContext()).inflate(id("layout", "mini_player"), this, true);
        ViewGroup content = (ViewGroup) LiquidGlass.find(this, "mini_player_content");
        if (split) {
            // The compact pane already accounts for the tablet's outer gutters.
            LayoutParams params = (LayoutParams) content.getLayoutParams();
            params.setMarginStart(page.dp(12));
            params.setMarginEnd(page.dp(12));
        }
        content.setMotionEventSplittingEnabled(false);
        content.setLongClickable(false);
        content.setOnClickListener(v -> toggle());
        LiquidGlass.find(content, "miniplayer_shareplay_textview").setVisibility(GONE);
        title = (TextView) LiquidGlass.find(content, "mini_player_title");
        artist = (TextView) LiquidGlass.find(content, "mini_player_artist");
        title.setTextColor(page.primary);
        artist.setTextColor(page.secondary);

        // Keep Apple's thumbnail frame, dimensions and corner radius. No video surface is needed.
        ViewGroup frame = (ViewGroup) LiquidGlass.find(content, "video_surface_container");
        frame.removeAllViews();
        cover = new ImageView(getContext());
        cover.setImageResource(id("drawable", "app_icon_music_note_cropped_tight"));
        cover.setColorFilter(Color.WHITE);
        int padding = page.dp(6);
        cover.setPadding(padding, padding, padding, padding);
        int size = frame.getLayoutParams().height;
        frame.addView(cover, new LayoutParams(size, size));

        play = button("mini_player_play_btn", "play_button", v -> toggle());
        button("mini_player_next_btn", "upnext_button_next_track", v -> skip(1))
                .setImageResource(id("drawable", "ic_nowplaying_mp_fforward"));
        ImageView previous = button("mini_player_back_btn", "upnext_button_previous_track", v -> skip(-1));
        if (previous != null) previous.setImageResource(id("drawable", "ic_nowplaying_mp_rewind"));
        ImageView shuffleButton = button("button_shuffle", "shuffle", v -> {
            shuffle = !shuffle;
            setMode((ImageView) v, shuffle);
        });
        if (shuffleButton != null) setMode(shuffleButton, false);
        ImageView repeat = button("button_repeat", "repeat", v -> setMode((ImageView) v, !v.isSelected()));
        if (repeat != null) setMode(repeat, false);
        button("lyrics_button", "lyrics_screen_setting", v -> {
            lyrics = !lyrics;
            v.setSelected(lyrics);
            ((ImageView) v).setColorFilter(lyrics ? page.accent : page.primary);
            updateLabels();
        });
        button("overflow_button", "more_options", this::showOptions);
        button("queue_button", "queue_section", this::showQueue);
        showTrack(0);
        addOnAttachStateChangeListener(new GlassMiniPlayer(this, preview, preview::backdrop, this::skip));
    }

    private int id(String type, String name) {
        return getResources().getIdentifier(name, type, getContext().getPackageName());
    }

    private ImageView button(String name, String description, OnClickListener listener) {
        ImageView button = (ImageView) LiquidGlass.find(this, name);
        if (button == null) return null;
        button.setContentDescription(getContext().getString(id("string", description)));
        button.setColorFilter(page.primary);
        button.setOnClickListener(listener);
        return button;
    }

    private void setMode(ImageView button, boolean enabled) {
        button.setSelected(enabled);
        button.setColorFilter(enabled ? page.accent : page.secondary);
        button.setStateDescription(getContext().getString(id("string", enabled ? "on" : "off")));
    }

    private void toggle() {
        playing = !playing;
        play.setImageResource(id("drawable", playing ? "ic_nowplaying_mp_pause" : "ic_nowplaying_mp_play"));
        play.setContentDescription(getContext().getString(id("string", playing ? "pause_button" : "play_button")));
    }

    private void showQueue(View anchor) {
        PopupMenu popup = new PopupMenu(getContext(), anchor);
        for (int i = 0; i < TRACKS.length; i++) {
            int index = i;
            popup.getMenu().add(TRACKS[i]).setOnMenuItemClickListener(item -> {
                showTrack(index);
                return true;
            });
        }
        popup.show();
    }

    private void showOptions(View anchor) {
        PopupMenu popup = new PopupMenu(getContext(), anchor);
        for (String name : new String[]{"mini_player_play_btn", "mini_player_back_btn", "mini_player_next_btn"}) {
            View control = LiquidGlass.find(this, name);
            if (control != null) popup.getMenu().add(control.getContentDescription())
                    .setOnMenuItemClickListener(item -> control.performClick());
        }
        popup.show();
    }

    private void skip(int delta) {
        showTrack(Math.floorMod(track + (shuffle ? -delta : delta), TRACKS.length));
    }

    private void updateLabels() {
        title.setText(TRACKS[track]);
        artist.setText(lyrics ? "♪ " + TRACKS[track] + " ♪" : "Nich87");
    }

    private void showTrack(int index) {
        track = index;
        updateLabels();
        cover.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, COLORS[track]));
        preview.changeTrack(track);
    }
}
