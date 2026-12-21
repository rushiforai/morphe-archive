/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3287
 * https://github.com/MorpheApp/morphe-patches/pull/3451
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-02
 * Modified by lavinhoque33, 2026-12-10
 * Modified by lavinhoque33, 2026-12-20
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.shortsicons;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * Replaces an icon of the app's Shorts action buttons with the selected icon style.
 * <p>
 * The patch moves the original drawable to a new name and puts a {@code <drawable class>}
 * pointing to a subclass in its place, so every place that loads the icon gets this wrapper.
 */
@SuppressWarnings("unused")
public abstract class ShortsIconDrawable extends DrawableWrapper {

    public static final class ShortsHeart extends ShortsIconDrawable {
        public ShortsHeart() {
            super(Dim.dp32, "morphe_shorts_heart", "morphe_youtube_shorts_heart_outline_32dp");
        }
    }

    public static final class ShortsHeartFill extends ShortsIconDrawable {
        public ShortsHeartFill() {
            super(Dim.dp32, "morphe_shorts_heart_fill", "morphe_youtube_shorts_heart_fill_32dp");
        }
    }

    public static final class ShortsHeartOff extends ShortsIconDrawable {
        public ShortsHeartOff() {
            super(Dim.dp32, "morphe_shorts_heart_fill", "morphe_youtube_shorts_heart_off_32dp");
        }
    }

    public static final class ShortsComment extends ShortsIconDrawable {
        public ShortsComment() {
            super(Dim.dp32, "morphe_shorts_comment", "morphe_youtube_shorts_comment_outline_32dp");
        }
    }

    public static final class ShortsSave extends ShortsIconDrawable {
        public ShortsSave() {
            super(Dim.dp32, "morphe_shorts_save", "morphe_youtube_shorts_save_outline_32dp");
        }
    }

    public static final class ShortsSaveFill extends ShortsIconDrawable {
        public ShortsSaveFill() {
            super(Dim.dp32, "morphe_shorts_save_fill", "morphe_youtube_shorts_save_fill_32dp");
        }
    }

    public static final class ShortsShare extends ShortsIconDrawable {
        public ShortsShare() {
            super(Dim.dp32, "morphe_shorts_share", "morphe_youtube_shorts_share_outline_32dp");
        }
    }

    public static final class ShortsRemix extends ShortsIconDrawable {
        public ShortsRemix() {
            super(Dim.dp32, "morphe_shorts_remix", "morphe_youtube_shorts_remix_outline_32dp");
        }
    }

    public static final class ShortsLike extends ShortsIconDrawable {
        public ShortsLike() {
            super(Dim.dp32, "morphe_shorts_like", "morphe_youtube_shorts_like_outline_32dp");
        }
    }

    public static final class ShortsLikeFill extends ShortsIconDrawable {
        public ShortsLikeFill() {
            super(Dim.dp32, "morphe_shorts_like_fill", "morphe_youtube_shorts_like_fill_32dp");
        }
    }

    public static final class ShortsDislike extends ShortsIconDrawable {
        public ShortsDislike() {
            super(Dim.dp32, "morphe_shorts_dislike", "morphe_youtube_shorts_dislike_outline_32dp");
        }
    }

    public static final class ShortsDislikeFill extends ShortsIconDrawable {
        public ShortsDislikeFill() {
            super(Dim.dp32, "morphe_shorts_dislike_fill", "morphe_youtube_shorts_dislike_fill_32dp");
        }
    }

    public static final class DelhiHeart extends ShortsIconDrawable {
        public DelhiHeart() {
            super(Dim.dp24, "morphe_shorts_heart", "morphe_yt_delhi_heart_outline_24dp");
        }
    }

    public static final class DelhiHeartFill extends ShortsIconDrawable {
        public DelhiHeartFill() {
            super(Dim.dp24, "morphe_shorts_heart_fill", "morphe_yt_delhi_heart_fill_white_24dp");
        }
    }

    public static final class DelhiComment extends ShortsIconDrawable {
        public DelhiComment() {
            super(Dim.dp24, "morphe_shorts_comment", "morphe_yt_delhi_comment_24dp");
        }
    }

    public static final class DelhiSave extends ShortsIconDrawable {
        public DelhiSave() {
            super(Dim.dp24, "morphe_shorts_save", "morphe_yt_delhi_bookmark_not_filled_24dp");
        }
    }

    public static final class DelhiSaveFill extends ShortsIconDrawable {
        public DelhiSaveFill() {
            super(Dim.dp24, "morphe_shorts_save_fill", "morphe_yt_delhi_bookmark_filled_24dp");
        }
    }

    public static final class DelhiShare extends ShortsIconDrawable {
        public DelhiShare() {
            super(Dim.dp24, "morphe_shorts_share", "morphe_yt_delhi_share_24dp");
        }
    }

    public static final class DelhiRemix extends ShortsIconDrawable {
        public DelhiRemix() {
            super(Dim.dp24, "morphe_shorts_remix", "morphe_yt_delhi_remix_24dp");
        }
    }

    public static final class DelhiLike extends ShortsIconDrawable {
        public DelhiLike() {
            super(Dim.dp24, "morphe_shorts_like", "morphe_yt_delhi_thumbs_up_not_filled_24dp");
        }
    }

    public static final class DelhiLikeFill extends ShortsIconDrawable {
        public DelhiLikeFill() {
            super(Dim.dp24, "morphe_shorts_like_fill", "morphe_yt_delhi_thumbs_up_filled_24dp");
        }
    }

    public static final class DelhiDislike extends ShortsIconDrawable {
        public DelhiDislike() {
            super(Dim.dp24, "morphe_shorts_dislike", "morphe_yt_delhi_thumbs_down_not_filled_24dp");
        }
    }

    public static final class DelhiDislikeFill extends ShortsIconDrawable {
        public DelhiDislikeFill() {
            super(Dim.dp24, "morphe_shorts_dislike_fill", "morphe_yt_delhi_thumbs_down_filled_24dp");
        }
    }

    // The icons the Shorts player showed before 21.21 and still has in some layouts. They keep the names of
    // the app, with the bitmaps of the other styles under the base names of the roles they play.

    public static final class RightLike extends ShortsIconDrawable {
        public RightLike() {
            super(Dim.dp32, "morphe_shorts_like", "morphe_shorts_like", "morphe_ic_right_like_off_shadowed");
        }
    }

    public static final class RightLikeFill extends ShortsIconDrawable {
        public RightLikeFill() {
            super(Dim.dp32, "morphe_shorts_like_fill", "morphe_shorts_like_fill",
                    "morphe_ic_right_like_on_shadowed");
        }
    }

    public static final class RightLikeFill32c extends ShortsIconDrawable {
        public RightLikeFill32c() {
            super(Dim.dp32, "morphe_shorts_like_fill", "morphe_shorts_like_fill_32c",
                    "morphe_ic_right_like_on_32c");
        }
    }

    public static final class RightLike32c extends ShortsIconDrawable {
        public RightLike32c() {
            super(Dim.dp32, "morphe_shorts_like", "morphe_shorts_like_32c", "morphe_ic_right_like_off_32c");
        }
    }

    public static final class RightDislike extends ShortsIconDrawable {
        public RightDislike() {
            super(Dim.dp32, "morphe_shorts_dislike", "morphe_shorts_dislike",
                    "morphe_ic_right_dislike_off_shadowed");
        }
    }

    public static final class RightDislikeFill extends ShortsIconDrawable {
        public RightDislikeFill() {
            super(Dim.dp32, "morphe_shorts_dislike_fill", "morphe_shorts_dislike_fill",
                    "morphe_ic_right_dislike_on_shadowed");
        }
    }

    public static final class RightDislikeFill32c extends ShortsIconDrawable {
        public RightDislikeFill32c() {
            super(Dim.dp32, "morphe_shorts_dislike_fill", "morphe_shorts_dislike_fill_32c",
                    "morphe_ic_right_dislike_on_32c");
        }
    }

    public static final class RightDislike32c extends ShortsIconDrawable {
        public RightDislike32c() {
            super(Dim.dp32, "morphe_shorts_dislike", "morphe_shorts_dislike_32c", "morphe_ic_right_dislike_off_32c");
        }
    }

    public static final class RightComment extends ShortsIconDrawable {
        public RightComment() {
            super(Dim.dp32, "morphe_shorts_comment", "morphe_shorts_comment", "morphe_ic_right_comment_shadowed");
        }
    }

    public static final class RightComment32c extends ShortsIconDrawable {
        public RightComment32c() {
            super(Dim.dp32, "morphe_shorts_comment", "morphe_shorts_comment_32c", "morphe_ic_right_comment_32c");
        }
    }

    public static final class RightShare extends ShortsIconDrawable {
        public RightShare() {
            super(Dim.dp32, "morphe_shorts_share", "morphe_shorts_share", "morphe_ic_right_share_shadowed");
        }
    }

    public static final class RightShare32c extends ShortsIconDrawable {
        public RightShare32c() {
            super(Dim.dp32, "morphe_shorts_share", "morphe_shorts_share_32c", "morphe_ic_right_share_32c");
        }
    }

    public static final class RightRemix extends ShortsIconDrawable {
        public RightRemix() {
            super(Dim.dp32, "morphe_shorts_remix", "morphe_shorts_remix", "morphe_ic_remix_filled_white_shadowed");
        }
    }

    public static final class RightRemix24 extends ShortsIconDrawable {
        public RightRemix24() {
            super(Dim.dp24, "morphe_shorts_remix", "morphe_shorts_remix_24", "morphe_ic_remix_filled_white_24");
        }
    }

    // The icons of the buttons that this fork adds to the Shorts action buttons. The styles that have no icon for
    // a button, and the app's own style, get the icon of this fork, which has the shadow already.

    public static final class RailDownload extends ShortsIconDrawable {
        public RailDownload() {
            super(Dim.dp24, "morphe_shorts_download", "revanced_shorts_download_button_icon");
        }
    }

    public static final class RailDescription extends ShortsIconDrawable {
        public RailDescription() {
            super(Dim.dp24, "morphe_shorts_description", "revanced_shorts_description_button_icon");
        }
    }

    public static final class RailQuality extends ShortsIconDrawable {
        public RailQuality() {
            super(Dim.dp24, "morphe_shorts_quality", "revanced_shorts_quality_button_icon");
        }
    }

    public static final class RailViewCount extends ShortsIconDrawable {
        public RailViewCount() {
            super(Dim.dp24, "morphe_shorts_view_count", "revanced_shorts_view_count_icon");
            useWhiteAppIcon(APP_PLAY_ICON);
        }
    }

    /**
     * Icon of a button that this fork adds to the Shorts action buttons.
     */
    public enum RailIcon {
        DOWNLOAD,
        DESCRIPTION,
        QUALITY,
        VIEW_COUNT
    }

    /**
     * @return The icon of the button in the selected icon style. The app has set its context by the time the
     * Shorts player is shown, so the style can be read.
     */
    public static Drawable createRailIcon(Context context, RailIcon icon) {
        ShortsIconDrawable drawable = switch (icon) {
            case DOWNLOAD -> new RailDownload();
            case DESCRIPTION -> new RailDescription();
            case QUALITY -> new RailQuality();
            case VIEW_COUNT -> new RailViewCount();
        };
        drawable.loadIcon(context.getResources(), context.getTheme());
        return drawable;
    }

    // The icons above the Shorts player, which the bitmap styles other than Cairo replace with bold ones.

    public static final class TopCamera extends ShortsIconDrawable {
        public TopCamera() {
            super("morphe_shorts_top_camera", "morphe_reel_camera_bold_24dp");
        }
    }

    public static final class TopMore extends ShortsIconDrawable {
        public TopMore() {
            super("morphe_shorts_top_more", "morphe_reel_more_vertical_bold_24dp");
        }
    }

    public static final class TopSearch extends ShortsIconDrawable {
        public TopSearch() {
            super("morphe_shorts_top_search", "morphe_reel_search_bold_24dp");
        }
    }

    /**
     * The outline play icon of the app, which has the weight and the extent of its heart and comment icons.
     * It is in YouTube 21.13 and newer, and the icon of this fork is used where it is missing.
     */
    private static final String APP_PLAY_ICON = "yt_outline_experimental_play_vd_theme_24";

    private final String styleBaseName;
    private final String bitmapBaseName;
    private final String originalName;
    private final int size;
    private final boolean topBar;

    // The style is a setting, which cannot be read before the app has set the context, so the icon is
    // resolved when it is inflated.
    private String drawableName;
    // The vector style icons have no shadow, unlike the app's originals and the bitmap styles, so one is drawn.
    private boolean styled;
    @Nullable
    private Bitmap shadow;
    // An icon of the app that is used while it exists, in white with the shadow drawn here, as the app does.
    @Nullable
    private String whiteAppIconName;
    private boolean whiteAppIcon;

    /**
     * @param size           Size of the app's icon, which the style icon takes over.
     * @param styleBaseName  Base name of the vector variants of the icon.
     * @param bitmapBaseName Base name of the bitmap variants of the icon.
     */
    private ShortsIconDrawable(int size, String styleBaseName, String bitmapBaseName, String originalName) {
        super(null);
        this.size = size;
        this.styleBaseName = styleBaseName;
        this.bitmapBaseName = bitmapBaseName;
        this.originalName = originalName;
        topBar = false;
    }

    private ShortsIconDrawable(int size, String styleBaseName, String originalName) {
        this(size, styleBaseName, styleBaseName, originalName);
    }

    private ShortsIconDrawable(String topBarName, String originalName) {
        super(null);
        size = 0;
        styleBaseName = topBarName;
        bitmapBaseName = topBarName;
        this.originalName = originalName;
        topBar = true;
    }

    protected final void useWhiteAppIcon(String appIconName) {
        whiteAppIconName = appIconName;
    }

    // The Shorts player shows the yt_delhi icons since 21.21, which the default style leaves as they are.
    private static boolean isCurrentPlayerIcon(String originalName) {
        return originalName.startsWith("morphe_yt_delhi_");
    }

    private void resolveIcon() {
        whiteAppIcon = whiteAppIconName != null && ShortsIcons.exists(whiteAppIconName);
        if (whiteAppIcon) {
            // The app tints it with a theme attribute and draws no shadow under it.
            drawableName = whiteAppIconName;
            styled = true;
            return;
        }

        if (topBar) {
            drawableName = ShortsIcons.resolveTopBar(styleBaseName, originalName);
            styled = false;
            return;
        }

        ShortsIcons.Style style = ShortsIcons.effectiveStyle(!isCurrentPlayerIcon(originalName));
        drawableName = ShortsIcons.resolve(style, styleBaseName, bitmapBaseName, originalName);
        styled = !style.bitmap && !drawableName.equals(originalName);
    }

    // The original icon is tinted with a theme attribute, so it is loaded with the theme of the caller.
    @Override
    public void inflate(@NonNull Resources r, @NonNull XmlPullParser parser,
                        @NonNull AttributeSet attrs, @Nullable Resources.Theme theme)
            throws XmlPullParserException, IOException {
        super.inflate(r, parser, attrs, theme);

        // Some devices inflate icons from a thread of their own while the app starts, before it has set the
        // context. Reading the style that early breaks the settings classes for the rest of the process, and
        // this wrapper has no constant state, so nothing keeps the empty copy: the next load resolves the icon.
        if (!Utils.isContextSet()) return;

        loadIcon(r, theme);
    }

    private void loadIcon(Resources r, @Nullable Resources.Theme theme) {
        resolveIcon();

        try {
            Drawable icon = r.getDrawable(
                    ResourceUtils.getIdentifierOrThrow(drawableName, ResourceType.DRAWABLE), theme);
            if (whiteAppIcon) {
                icon = icon.mutate();
                icon.setTint(Color.WHITE);
            }
            setDrawable(icon);
        } catch (Exception ex) {
            Logger.printException(() -> "Could not load Shorts icon: " + drawableName, ex);
        }
    }

    @Override
    public int getIntrinsicWidth() {
        return styled ? size : super.getIntrinsicWidth();
    }

    @Override
    public int getIntrinsicHeight() {
        return styled ? size : super.getIntrinsicHeight();
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        super.onBoundsChange(bounds);
        shadow = null;
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (styled && ShortsIconShadow.isAvailable()) {
            Drawable icon = getDrawable();
            Rect bounds = getBounds();
            if (shadow == null && icon != null && !bounds.isEmpty()) {
                shadow = ShortsIconShadow.build(icon, bounds.width(), bounds.height());
            }
            if (shadow != null) {
                canvas.drawBitmap(shadow, bounds.left, bounds.top, null);
            }
        }

        super.draw(canvas);
    }

    // Resources caches drawables by their constant state, and a copy made from it would be empty.
    @Nullable
    @Override
    public ConstantState getConstantState() {
        return null;
    }

    @NonNull
    @Override
    public Drawable mutate() {
        Drawable drawable = getDrawable();
        if (drawable != null) {
            drawable.mutate();
        }
        return this;
    }
}
