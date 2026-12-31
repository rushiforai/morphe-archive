package io.github.sabopura.violatv.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.watch.Digest;
import io.github.sabopura.violatv.watch.Rhythm;
import io.github.sabopura.violatv.watch.Watch;

/**
 * The morning digest (H7) as one card, in the settings' look: who streamed last night, when and how long, the games
 * in their order, and up to three clips each with its picture, title, length and views. A clip opens in this app as
 * its clips.twitch.tv link, a name as the channel's twitch.tv link. A channel that didn't stream and has no clip
 * says so in one line. The clips share the width, three to a row, so a narrow screen shows them all; their pictures
 * are read off the screen's thread. A kept digest that can't be read shows as none yet. Opened from the digest's
 * notification only (the manifest doesn't export it).
 */
public final class DigestActivity extends Activity {
    /** The height of a clip's picture, from its width: 16:9. */
    static final int THUMB_WIDE = 16;
    static final int THUMB_HIGH = 9;
    /** The smallest a tap's target is (Android's 48dp). */
    static final int TAP = 48;
    /** Reads the clips' pictures (a field so tests can read them at once). */
    static Executor reader = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            Palette palette = Palette.of(this);
            boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
            FrameLayout root = new FrameLayout(this);
            SettingsActivity.leftToRight(root);
            root.setBackgroundColor(palette.background);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                SettingsActivity.padForBars(view, insets, Build.VERSION.SDK_INT);
                return insets;
            });
            ScrollView scroll = new ScrollView(this);
            String kept = getSharedPreferences(Watch.FILE, MODE_PRIVATE).getString(Digest.KEY, null);
            TwitchStyle style = TwitchStyle.of(this);
            File pictures = new File(getCacheDir(), Digest.FOLDER);
            LinearLayout page;
            try {
                page = page(this, palette, style, kept == null ? null : new JSONObject(kept), pictures, japanese);
            } catch (JSONException unreadable) {
                // A digest kept broken is no reason to stop the feature: it shows as none, and the next morning replaces it.
                page = page(this, palette, style, null, pictures, japanese);
            }
            scroll.addView(page);
            root.addView(scroll);
            setContentView(root);
        CustomFonts.watch(root);
            getWindow().setStatusBarColor(palette.background);
            getWindow().setNavigationBarColor(palette.background);
            SettingsActivity.barIcons(getWindow(), palette.dark, Build.VERSION.SDK_INT);
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_WATCH, error);
            finish();
        }
    }

    /** The card of [card] (null before the first digest), its pictures in [pictures]. */
    static LinearLayout page(Context context, Palette palette, TwitchStyle style, JSONObject card, File pictures, boolean japanese) throws Exception {
        float density = context.getResources().getDisplayMetrics().density;
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(text(context, japanese ? "昨夜の配信" : "Last night", style.semibold, TwitchStyle.BAR + 2, palette.text, density, 16, 16, 4));
        if (card == null) {
            page.addView(text(context, japanese ? "まだありません。朝、充電中で Wi-Fi のときに作ります。" : "None yet. It is made in the morning while the phone charges on Wi-Fi.",
                    style.regular, TwitchStyle.BODY, palette.secondary, density, 16, 0, 16));
            return page;
        }
        SimpleDateFormat clock = new SimpleDateFormat("H:mm", Locale.ROOT);
        SimpleDateFormat date = new SimpleDateFormat(japanese ? "M 月 d 日 H:mm" : "MMM d, H:mm", japanese ? Locale.JAPAN : Locale.ENGLISH);
        String since = date.format(new Date(card.getLong("from")));
        String made = clock.format(new Date(card.getLong("made")));
        page.addView(text(context, japanese ? since + " から今朝まで ・ " + made + " に作成" : "From " + since + " to this morning · made at " + made,
                style.regular, TwitchStyle.BODY - 2, palette.secondary, density, 16, 0, 10));
        JSONArray channels = card.getJSONArray("channels");
        for (int i = 0; i < channels.length(); i++) {
            JSONObject channel = channels.getJSONObject(i);
            page.addView(line(context, palette, density));
            page.addView(channel(context, palette, style, channel, pictures, clock, japanese, density));
        }
        page.addView(line(context, palette, density));
        page.addView(text(context, japanese ? "クリップを押すと Twitch で開きます。サムネイルは次のまとめで入れ替わります。"
                : "A clip opens in Twitch. The pictures are replaced by the next digest.", style.regular, TwitchStyle.BODY - 2, palette.faint, density, 16, 10, 16));
        return page;
    }

    /** One channel: its name and time, its games, and its clips. */
    static LinearLayout channel(Context context, Palette palette, TwitchStyle style, JSONObject channel, File pictures, SimpleDateFormat clock,
            boolean japanese, float density) throws Exception {
        LinearLayout block = new LinearLayout(context);
        block.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * density);
        block.setPadding(pad, Math.round(12 * density), pad, Math.round(12 * density));
        LinearLayout head = new LinearLayout(context);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = text(context, channel.getString("name"), style.semibold, TwitchStyle.TITLE, palette.text, density, 0, 0, 0);
        name.setMinHeight(Math.round(TAP * density));
        name.setGravity(Gravity.CENTER_VERTICAL);
        name.setOnClickListener(v -> open(context, "https://www.twitch.tv/" + channel.optString("login")));
        head.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        int minutes = channel.getInt("minutes");
        String until = channel.optBoolean("live") ? (japanese ? "配信中" : "live now") : clock.format(new Date(channel.getLong("end")));
        String when = minutes == 0 ? (japanese ? "配信の記録なし" : "No stream on record")
                : clock.format(new Date(channel.getLong("start"))) + "〜" + until + " ・ " + Rhythm.span(minutes, japanese);
        head.addView(text(context, when, style.regular, TwitchStyle.BODY - 2, palette.secondary, density, 8, 0, 0));
        block.addView(head);
        JSONArray games = channel.getJSONArray("games");
        if (games.length() > 0) {
            String[] names = new String[games.length()];
            for (int i = 0; i < names.length; i++) names[i] = games.getString(i);
            block.addView(text(context, TextUtils.join(" → ", names), style.regular, TwitchStyle.BODY - 1, palette.secondary, density, 0, 4, 0));
        }
        JSONArray clips = channel.getJSONArray("clips");
        if (clips.length() == 0) return block;
        LinearLayout row = new LinearLayout(context);
        row.setPadding(0, Math.round(4 * density), 0, 0);
        // Each clip a third of the row, so one or two keep the size three have.
        row.setWeightSum(Digest.CLIPS);
        for (int i = 0; i < clips.length(); i++) {
            row.addView(clip(context, palette, style, clips.getJSONObject(i), pictures, japanese, density, i < Digest.CLIPS - 1));
        }
        block.addView(row);
        return block;
    }

    /**
     * A clip, a third of the row ([gap] after it but the last): its picture (a plain box when there is none) with its
     * length, its title on two lines, and its views.
     */
    static LinearLayout clip(Context context, Palette palette, TwitchStyle style, JSONObject clip, File pictures, boolean japanese, float density,
            boolean gap) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        place.setMargins(0, 0, gap ? Math.round(8 * density) : 0, 0);
        box.setLayoutParams(place);
        FrameLayout frame = new Thumb(context);
        GradientDrawable plain = new GradientDrawable();
        plain.setColor(palette.field);
        plain.setCornerRadius(4 * density);
        frame.setBackground(plain);
        frame.setClipToOutline(true);
        String file = clip.optString("picture");
        if (!file.isEmpty()) {
            ImageView image = new ImageView(context);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            frame.addView(image, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            String path = new File(pictures, file).getPath();
            reader.execute(() -> {
                Bitmap picture = BitmapFactory.decodeFile(path);
                if (picture != null) image.post(() -> image.setImageBitmap(picture));
            });
        }
        int seconds = clip.optInt("seconds");
        String time = seconds / 60 + ":" + String.format(Locale.ROOT, "%02d", seconds % 60);
        TextView length = text(context, time, style.semibold, 10, 0xffffffff, density, 0, 0, 0);
        GradientDrawable dark = new GradientDrawable();
        dark.setColor(0xA6000000);
        dark.setCornerRadius(2 * density);
        length.setBackground(dark);
        length.setPadding(Math.round(4 * density), 0, Math.round(4 * density), 0);
        FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        corner.setMargins(0, 0, Math.round(4 * density), Math.round(3 * density));
        frame.addView(length, corner);
        box.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView title = text(context, clip.optString("title"), style.regular, TwitchStyle.BODY - 2, palette.text, density, 0, 4, 0);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        box.addView(title);
        String views = String.format(Locale.ROOT, "%,d", clip.optLong("views"));
        String watched = japanese ? views + " 回" : views + " views";
        box.addView(text(context, watched, style.regular, TwitchStyle.BODY - 3, palette.secondary, density, 0, 0, 0));
        String slug = clip.optString("slug");
        // A screen reader reads the clip as one: its title, length and views.
        box.setContentDescription(clip.optString("title") + ", " + time + ", " + watched);
        box.setOnClickListener(v -> open(context, "https://clips.twitch.tv/" + slug));
        return box;
    }

    static TextView text(Context context, String words, android.graphics.Typeface face, float sp, int color, float density, int left, int top, int bottom) {
        TextView text = new TextView(context);
        text.setText(words);
        text.setTypeface(face);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(color);
        text.setPadding(Math.round(left * density), Math.round(top * density), Math.round(left * density), Math.round(bottom * density));
        return text;
    }

    static View line(Context context, Palette palette, float density) {
        View line = new View(context);
        line.setBackgroundColor(palette.line);
        line.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(density))));
        return line;
    }

    /** A clip's picture box: as high as 9/16 of the width the row gives it. */
    static final class Thumb extends FrameLayout {
        Thumb(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int width, int height) {
            int high = MeasureSpec.getSize(width) * THUMB_HIGH / THUMB_WIDE;
            super.onMeasure(width, MeasureSpec.makeMeasureSpec(high, MeasureSpec.EXACTLY));
        }
    }

    /** Opens [link] in this app, as a link from a browser would. */
    static void open(Context context, String link) {
        try {
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
            view.setPackage(context.getPackageName());
            context.startActivity(view);
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_WATCH, error);
        }
    }
}
