/*
 * Copyright 2026 Morphe.
 * Modified by lavin33, 2026-12-04.
 * https://github.com/MorpheApp/morphe-patches/pull/6807
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.components;

import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.protobuf.MessageLite;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.regex.Matcher;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.patches.components.ByteArrayFilterGroup;
import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.queue.PlaylistQueueRenderer;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.RootView;

/** Marks only text that is both a video title in the model and part of a feed component. */
@SuppressWarnings("unused")
public final class FeedTitlePatch {
    private static final boolean ENABLED = Settings.SHOW_FULL_FEED_TITLES.get();
    private static final boolean HIDE_TAGS = Settings.HIDE_PLAYLIST_SHORTS_HASHTAGS.get();
    private static final int MAX_TITLES = 512;
    private static final Object TITLE_MARK = new Object();

    private FeedTitlePatch() {
    }

    private static final class Cards {
        static final String[] TEMPLATES = {
                "video_lockup_with_attachment.e", "lockup.e", "lockup_css.e",
                "video_with_context.e", "home_video_with_context.e",
                "compact_video.e", "grid_video_wrapper.e",
                "metadata.e", "video_metadata.e", "metadata_content.e", "lockup_metadata_ue.e",
                "horizontal_shelf.e", "horizontal_shelf_slots.e",
                "shorts_video_cell.e", "shorts_lockup.e", "shorts_shelf.e"
        };
        static final ByteArrayFilterGroup templates = new ByteArrayFilterGroup(null, TEMPLATES);
        static final Set<String> titles = Collections.newSetFromMap(
                Collections.synchronizedMap(Utils.createSizeRestrictedMap(MAX_TITLES)));
    }

    /** Change only the current playlist row, before either renderer creates its text. */
    public static byte[] onElementLoaded(byte[] bytes) {
        if (!ENABLED && !HIDE_TAGS) return bytes;

        try {
            if (Cards.templates.check(bytes).isFiltered()) {
                boolean playlist = HIDE_TAGS && isPlaylist();
                if (!ENABLED && !playlist) return bytes;
                Element original = Element.parseFrom(bytes);
                Element element = playlist ? FeedTitleModels.cleanShort(original) : original;
                if (element != original) {
                    var data = element.getType().getComponentType().getModel().getVideoWithContextModel().getData();
                    String title = data.getVideoData().getLockupMetadata().getLockupMetadataViewModel()
                            .getTitle().getContent();
                    int marker = FeedTitleModels.SHORT_CHECK.find(title);
                    if (marker >= 0) {
                        String id = FeedTitleModels.SHORT_CHECK.decode(title, marker);
                        if (id != null) PlaylistShorts.check(id);
                    }
                }
                if (ENABLED) FeedTitleModels.collect(element, Cards.titles);
                if (element != original) return element.toByteArray();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onElementLoaded failure", ex);
        }
        return bytes;
    }

    private static boolean isPlaylist() {
        return FeedComponentsFilter.getBrowseId().startsWith("VL") || RootView.getBrowseId().startsWith("VL");
    }

    private static boolean isCard(@Nullable ContextInterface context) {
        if (context == null) return false;

        String identifier = context.patch_getIdentifier();
        StringBuilder path = context.patch_getPathBuilder();
        for (String template : Cards.TEMPLATES) {
            if ((identifier != null && identifier.startsWith(template))
                    || (path != null && path.indexOf(template) >= 0)) {
                return true;
            }
        }
        return false;
    }

    // Keep the foreground color and other spans supplied by the renderer, including on vertical grids.
    private static CharSequence cleanTitle(CharSequence title) {
        if (!(title instanceof Spanned)) return FeedTitleModels.withoutHashtags(title.toString());
        Matcher match = FeedTitleModels.HASHTAG.matcher(title);
        if (!match.find()) return title;
        SpannableStringBuilder clean = new SpannableStringBuilder(title);
        int removed = 0;
        do {
            clean.delete(match.start() - removed, match.end() - removed);
            removed += match.end() - match.start();
        } while (match.find());
        int end = clean.length();
        while (end != 0 && Character.isWhitespace(clean.charAt(end - 1))) end--;
        if (end == 0) return title;
        return new SpannableString(clean.delete(end, clean.length()));
    }

    /** Injection point for Litho and RenderNext. The marker has no effect on appearance. */
    @Nullable
    public static CharSequence onLithoTextLoaded(@Nullable Object context,
                                                 @Nullable CharSequence text) {
        if ((!ENABLED && !HIDE_TAGS) || text == null || text.length() == 0) return text;

        try {
            if (HIDE_TAGS) {
                int marker = FeedTitleModels.SHORT_CHECK.find(text);
                if (marker >= 0) {
                    String id = FeedTitleModels.SHORT_CHECK.decode(text, marker);
                    if (id != null) {
                        PlaylistShorts result = PlaylistShorts.get(id);
                        return playlistTitle(text.subSequence(0, marker), result);
                    }
                }
            }
            // Playlist grids arrive as one Litho element, not as individual root video models.
            if (HIDE_TAGS && (TextUtils.indexOf(text, '#') >= 0 || TextUtils.indexOf(text, '＃') >= 0)
                    && context instanceof ContextInterface row) {
                StringBuilder path = row.patch_getPathBuilder();
                if (isPlaylist() && (path.indexOf("shorts_grid") >= 0 || path.indexOf("shorts_video_cell") >= 0
                        || path.indexOf("shorts_lockup") >= 0)) {
                    CharSequence clean = cleanTitle(text);
                    if (clean != text) return playlistTitle(clean, null);
                }
            }
            if (!ENABLED) return text;
            // Litho texts can pass through more than one text hook.
            if (isFeedTitle(text) || !Cards.titles.contains(text.toString())
                    || !(context instanceof ContextInterface card) || !isCard(card)) {
                return text;
            }
            SpannableString marked = new SpannableString(text);
            marked.setSpan(TITLE_MARK, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return marked;
        } catch (Exception ex) {
            Logger.printException(() -> "onLithoTextLoaded failure", ex);
            return text;
        }
    }

    private static CharSequence playlistTitle(CharSequence title, @Nullable PlaylistShorts check) {
        boolean confirmed = check != null && check.isOutdated();
        if (confirmed) title = cleanTitle(title);
        SpannableString marked = new SpannableString(title);
        if (ENABLED) marked.setSpan(TITLE_MARK, 0, marked.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (check != null && !confirmed) {
            marked.setSpan(check, 0, marked.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return marked;
    }

    /** Never expand subtitles, comments or the watch page title. */
    private static boolean isFeedTitle(@Nullable CharSequence text) {
        return text instanceof Spanned spans && spans.getSpanStart(TITLE_MARK) >= 0;
    }

    /**
     * Injection point for Litho and RenderNext layouts.
     */
    public static int getMaxLines(@Nullable CharSequence text, int maxLines) {
        if (!ENABLED) return maxLines;
        return isFeedTitle(text) ? Integer.MAX_VALUE : maxLines;
    }

    /**
     * Injection point for RenderNext layouts.
     */
    @Nullable
    public static TextUtils.TruncateAt getEllipsize(@Nullable CharSequence text,
                                                     @Nullable TextUtils.TruncateAt ellipsize) {
        if (!ENABLED) return ellipsize;
        return isFeedTitle(text) ? null : ellipsize;
    }

    /** Playlist panel binders pass the actual video renderer, unlike compact history rows. */
    public static void onPlaylistTitleBound(@Nullable TextView view, Object renderer) {
        if (view == null) return;
        onVideoTitleBound(view, null);
        if (!HIDE_TAGS || !(renderer instanceof MessageLite message)) return;
        CharSequence original = view.getText();
        if (TextUtils.indexOf(original, '#') < 0 && TextUtils.indexOf(original, '＃') < 0) return;
        try {
            var video = PlaylistQueueRenderer.Video.parseFrom(message.toByteArray());
            CharSequence clean = cleanTitle(original);
            if (TextUtils.equals(clean, original)) return;
            if (ShortsShelfFilter.isShortsThumbnail(video.getThumbnails().toByteArray())) {
                view.setText(clean);
                return;
            }
            var watch = video.getNavigationEndpoint().getWatchEndpoint();
            if (watch.getPlaylistId().isEmpty() || !watch.getVideoId().equals(video.getVideoId())) return;
            var length = video.getLengthText();
            String duration = length.getRunsCount() == 1 ? length.getRuns(0).getText() : length.getSimpleText();
            if (!FeedTitleModels.isShortDuration(duration)) return;
            PlaylistShorts result = PlaylistShorts.check(video.getVideoId());
            if (result == null) return;
            if (!result.isPending()) {
                if (result.isOutdated()) view.setText(clean);
                return;
            }
            // A recycled view may already show another video with the exact same title.
            Object binding = new Object();
            SpannableString marked = new SpannableString(original);
            marked.setSpan(binding, 0, marked.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            view.setText(marked);
            WeakReference<TextView> target = new WeakReference<>(view);
            result.onConfirmed(() -> {
                TextView current = target.get();
                if (current != null && current.getText() instanceof Spanned spans && spans.getSpanStart(binding) >= 0) {
                    current.setText(clean);
                }
            });
        } catch (com.google.protobuf.InvalidProtocolBufferException ex) {
            Logger.printDebug(() -> "Unknown playlist row: " + ex.getMessage());
        }
    }

    /**
     * Injection point for the titles of the compact videos and the playlist panel, which do not use Litho.
     */
    public static void onVideoTitleBound(@Nullable TextView view, @Nullable String videoId) {
        if (!ENABLED || view == null) return;

        try {
            // The views are reused, so only change them once.
            if (view.getMaxLines() != Integer.MAX_VALUE) {
                view.setSingleLine(false);
                view.setMaxLines(Integer.MAX_VALUE);
            }
            if (view.getEllipsize() != null) {
                view.setEllipsize(null);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onVideoTitleBound failure", ex);
        }
    }
}
