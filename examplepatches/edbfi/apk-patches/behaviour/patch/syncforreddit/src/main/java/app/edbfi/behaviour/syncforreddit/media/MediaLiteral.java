// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.media;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Sync kept its source file names after obfuscation. Before enabling a media handler, each patcher checks
 * that exactly one method from each named file still contains the corresponding string literal.
 */
public final class MediaLiteral {
    /** Album and single-image mirrors, upload and its status check, and album previews in comments and posts. */
    public static final List<MediaLiteral> IMGUR = Collections.unmodifiableList(Arrays.asList(
            new MediaLiteral("ExternalGallery.java", "https://images.syncforreddit.com/a/"),
            new MediaLiteral("SingleImage.java", "https://images.syncforreddit.com/image/"),
            new MediaLiteral("UploadImgurRequest.java", "https://imgur-apiv3.p.rapidapi.com/3/image"),
            new MediaLiteral("CheckUploadStatusRequest.java",
                    "https://raw.githubusercontent.com/laurencedawson/reddit-sync-development/master/api/upload.json"),
            new MediaLiteral("SpannableTextViewStringBuilder.java", "https://ap.syncforreddit.com/image?url=imgur-album-")));

    /** The three Volley requests in order, then Enhanced autoplay's image server URL. */
    public static final List<MediaLiteral> REDGIFS = Collections.unmodifiableList(Arrays.asList(
            new MediaLiteral("OAuthRedgifTokenRequest.java", "https://api.redgifs.com/v2/oauth/client"),
            new MediaLiteral("GrabIpRequest.java", "https://api.redgifs.com/info"),
            new MediaLiteral("GrabRedgifRequest.java", "https://api.redgifs.com/v2/gifs/"),
            new MediaLiteral("SimpleExoPlayerTextureView.java", "https://ap.syncforreddit.com/image?url=redgifs-")));

    /** Sync recognizes a Tenor link in the text builder and asks the preview helper for its image server URL. */
    public static final List<MediaLiteral> TENOR = Collections.unmodifiableList(Arrays.asList(
            new MediaLiteral("SpannableTextViewStringBuilder.java", "tenor.com"),
            new MediaLiteral("WebsitePreviewHelper.java", "https://ap.syncforreddit.com/image?url=")));

    public final String sourceFile;
    public final String value;

    private MediaLiteral(String sourceFile, String value) {
        this.sourceFile = sourceFile;
        this.value = value;
    }
}
