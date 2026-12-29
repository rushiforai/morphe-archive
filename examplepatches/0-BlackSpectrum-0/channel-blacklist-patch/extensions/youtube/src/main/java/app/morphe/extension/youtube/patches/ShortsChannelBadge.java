/*
 * Fork addition: the icon and name of the channel on the thumbnails of Shorts.
 */

package app.morphe.extension.youtube.patches;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.requests.ShortsChannelRequest;
import app.morphe.extension.youtube.settings.Settings;

/**
 * A small pill in the top left corner of the thumbnail of a Short, or the top right corner in right to
 * left languages. The channel is not part of the card, so it is fetched once for each Short.
 */
@SuppressWarnings("unused")
public final class ShortsChannelBadge extends Drawable implements View.OnAttachStateChangeListener {

    public static final boolean ENABLED = HiddenCardRows.isPatchIncluded() && Settings.SHORTS_CHANNEL_BADGE.get();

    private static final int HEIGHT_DP = 24;
    private static final int AVATAR_DP = 20;
    private static final int MARGIN_DP = 6;
    private static final int GAP_DP = 2;
    private static final int TEXT_GAP_DP = 5;
    private static final int END_PADDING_DP = 8;
    /** Room of the three dot button of the Short. */
    private static final int MENU_DP = 40;
    private static final float TEXT_SP = 11f;
    private static final int BACKGROUND_COLOR = 0xA6000000;
    private static final long FAILED_MILLIS = 30 * 1000;

    private static final class Channel {
        final String name;
        @Nullable
        final Bitmap avatar;

        Channel(String name, @Nullable Bitmap avatar) {
            this.name = name;
            this.avatar = avatar;
        }
    }

    // Everything below is used only on the main thread.
    private static final Map<String, Channel> channels = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Channel> eldest) {
            return size() > 300;
        }
    };
    private static final Set<String> loading = new HashSet<>();
    private static final Map<String, Long> failed = new HashMap<>();
    /** Column of a row of Shorts -> host -> badge. */
    private static final Map<Integer, Map<View, ShortsChannelBadge>> columnBadges = new HashMap<>();

    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint avatarPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Matrix matrix = new Matrix();
    private final Rect thumbnail = new Rect();
    private final float density;
    @Nullable
    private String videoId;
    private String text = "";
    @Nullable
    private Bitmap avatar;
    private boolean rtl;
    private boolean confirmed = true;
    private boolean added;

    private ShortsChannelBadge(View host) {
        host.addOnAttachStateChangeListener(this);
        density = host.getResources().getDisplayMetrics().density;
        backgroundPaint.setColor(BACKGROUND_COLOR);
        textPaint.setColor(0xFFFFFFFF);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textPaint.setTextSize(TEXT_SP * density * host.getResources().getConfiguration().fontScale);
    }

    private static boolean isBadged(@Nullable String videoId, @Nullable FeedViewCountPatch.ThumbnailFrame frame) {
        return ENABLED && videoId != null && videoId.length() == 11
                && frame != null && frame.thumbnail() != null
                && FeedVideoCardsPatch.isShortVideo(videoId);
    }

    /**
     * @return The height that the badge takes at the top of the thumbnail, for the like counts of the same corner.
     */
    static int topInset(@Nullable String videoId, @Nullable FeedViewCountPatch.ThumbnailFrame frame, float density) {
        return isBadged(videoId, frame) ? Math.round((HEIGHT_DP + GAP_DP) * density) : 0;
    }

    /**
     * Injection point, called with every card and thumbnail, see {@link WatchedMarkerPatch#onCardLaidOutBadges}.
     */
    public static void onCardLaidOut(View host, @Nullable String videoId,
                                     @Nullable FeedViewCountPatch.ThumbnailFrame frame) {
        if (!ENABLED) {
            return;
        }
        try {
            Map<View, ShortsChannelBadge> badges = columnBadges.computeIfAbsent(
                    frame == null ? 0 : frame.column(), column -> new WeakHashMap<>());
            ShortsChannelBadge badge = badges.get(host);
            if (!isBadged(videoId, frame)) {
                if (badge != null) {
                    host.removeOnAttachStateChangeListener(badge);
                    badge.hide(host);
                    badges.remove(host);
                }
                return;
            }
            if (badge == null) {
                badge = new ShortsChannelBadge(host);
                badges.put(host, badge);
            }
            badge.videoId = videoId;
            badge.thumbnail.set(frame.thumbnail());
            badge.rtl = FeedViewCountPatch.isRtl(host);
            badge.confirmed = true;
            load(videoId);
            badge.place(host);
        } catch (Exception ex) {
            Logger.printException(() -> "Shorts channel badge failure", ex);
        }
    }

    private static void load(String videoId) {
        Long failedAt = failed.get(videoId);
        if (channels.containsKey(videoId)
                || (failedAt != null && System.currentTimeMillis() - failedAt < FAILED_MILLIS)
                || !loading.add(videoId)) {
            return;
        }
        Utils.runOnBackgroundThread(() -> {
            ShortsChannelRequest.Channel channel = ShortsChannelRequest.fetch(videoId);
            Bitmap bitmap = channel == null ? null : loadImage(channel.avatarUrl());
            Utils.runOnMainThread(() -> onLoaded(videoId, channel == null ? null : new Channel(channel.name(), bitmap)));
        });
    }

    @Nullable
    private static Bitmap loadImage(String url) {
        if (url.isEmpty()) {
            return null;
        }
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(
                    url.startsWith("//") ? "https:" + url : url).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            try (InputStream stream = connection.getInputStream()) {
                return BitmapFactory.decodeStream(stream);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "Channel icon failed: " + ex);
            return null;
        }
    }

    private static void onLoaded(String videoId, @Nullable Channel channel) {
        try {
            loading.remove(videoId);
            if (channel == null) {
                failed.put(videoId, System.currentTimeMillis());
                return;
            }
            failed.remove(videoId);
            channels.put(videoId, channel);
            for (Map<View, ShortsChannelBadge> badges : columnBadges.values()) {
                for (Map.Entry<View, ShortsChannelBadge> entry : badges.entrySet()) {
                    View host = entry.getKey();
                    if (host != null && videoId.equals(entry.getValue().videoId)) {
                        entry.getValue().place(host);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Shorts channel badge update failure", ex);
        }
    }

    private void place(View host) {
        // Added before the channel is loaded, so covers added later are drawn above the badge.
        if (!added) {
            host.getOverlay().add(this);
            added = true;
        }
        Channel channel = videoId == null ? null : channels.get(videoId);
        final int margin = px(MARGIN_DP);
        final int textSpace = thumbnail.width() - margin - px(MENU_DP)
                - px(GAP_DP + AVATAR_DP + TEXT_GAP_DP + END_PADDING_DP);
        if (channel == null || channel.name.isEmpty() || textSpace <= 0) {
            text = "";
            avatar = null;
            setBounds(0, 0, 0, 0);
            invalidateSelf();
            return;
        }
        text = TextUtils.ellipsize(channel.name, textPaint, textSpace, TextUtils.TruncateAt.END).toString();
        avatar = channel.avatar;
        final int width = px(GAP_DP + AVATAR_DP + TEXT_GAP_DP + END_PADDING_DP)
                + (int) Math.ceil(textPaint.measureText(text));
        final int left = rtl ? thumbnail.right - margin - width : thumbnail.left + margin;
        final int top = thumbnail.top + margin;
        setBounds(left, top, left + width, top + px(HEIGHT_DP));
        invalidateSelf();
    }

    private int px(float dp) {
        return Math.round(dp * density);
    }

    private void hide(View host) {
        if (added) {
            host.getOverlay().remove(this);
            added = false;
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        if (!confirmed || text.isEmpty() || bounds.isEmpty()) {
            return;
        }
        rect.set(bounds);
        canvas.drawRoundRect(rect, bounds.height() / 2f, bounds.height() / 2f, backgroundPaint);

        final float size = px(AVATAR_DP);
        final float left = rtl ? bounds.right - px(GAP_DP) - size : bounds.left + px(GAP_DP);
        final float top = bounds.exactCenterY() - size / 2;
        if (avatar != null) {
            BitmapShader shader = new BitmapShader(avatar, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            matrix.setScale(size / avatar.getWidth(), size / avatar.getHeight());
            matrix.postTranslate(left, top);
            shader.setLocalMatrix(matrix);
            avatarPaint.setShader(shader);
        } else {
            avatarPaint.setShader(null);
            avatarPaint.setColor(0xFF777777);
        }
        canvas.drawCircle(left + size / 2, top + size / 2, size / 2, avatarPaint);

        Paint.FontMetrics metrics = textPaint.getFontMetrics();
        final float textLeft = rtl ? bounds.left + px(END_PADDING_DP) : left + size + px(TEXT_GAP_DP);
        canvas.drawText(text, textLeft, bounds.exactCenterY() - (metrics.ascent + metrics.descent) / 2, textPaint);
    }

    @Override
    public void onViewAttachedToWindow(@NonNull View view) {
        if (view instanceof ViewGroup host) {
            FeedVideoCardsPatch.requestUpdate(host);
        }
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull View view) {
        confirmed = false;
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
    }

    @Deprecated
    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
