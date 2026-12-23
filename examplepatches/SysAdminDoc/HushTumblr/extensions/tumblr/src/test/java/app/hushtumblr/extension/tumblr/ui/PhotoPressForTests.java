/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.os.Bundle;
import android.view.View;

import org.robolectric.RuntimeEnvironment;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.timeline.HushPost;
import app.hushtumblr.extension.tumblr.timeline.HushPostIds;
import app.hushtumblr.extension.tumblr.timeline.HushTrail;

/** Photo posts as Tumblr's cards show them, and the photo menu they open. */
public final class PhotoPressForTests {
    static final String FIRST = "https://64.media.tumblr.com/a1/s1280x1920/tumblr_first.jpg";
    static final String SECOND = "https://64.media.tumblr.com/b2/s1280x1920/tumblr_second.pnj";
    static final String[] TUMBLRS = {"Download photo", "Share photo"};

    private PhotoPressForTests() {}

    /** A photo block whose sizes have these addresses, the largest first. */
    static HushPhotoBlock photo(String... addresses) {
        HushPhotoFile[] sizes = new HushPhotoFile[addresses.length];
        for (int i = 0; i < sizes.length; i++) {
            String address = addresses[i];
            sizes[i] = () -> address;
        }
        return () -> Arrays.asList(sizes);
    }

    /** A card showing a post by [blog] with [content], under the reblogged posts in [trail]. */
    static HushBlockPost card(String blog, String id, List<?> trail, Object... content) {
        PhotoPost post = new PhotoPost(blog, id, trail, Arrays.asList(content));
        return () -> post;
    }

    static HushTrail reblogged(Object... content) {
        return () -> Arrays.asList(content);
    }

    /** What Tumblr hands its photo menu for a long press on the photo at [address]. */
    static Bundle asked(String address) {
        Bundle asked = new Bundle();
        asked.putString(PhotoPress.PRESSED, address);
        return asked;
    }

    /** PausedHooksTest's probe for Download all photos. */
    public static boolean theMenuOffersThemAll() {
        try {
            PhotoPress.pressed(new View(RuntimeEnvironment.getApplication()), card("staff", "123", null, photo(FIRST), photo(SECOND)));
            return PhotoPress.choices(TUMBLRS, asked(FIRST)).length == 3;
        } finally {
            PhotoPress.forgetForTests();
        }
    }

    /** PausedHooksTest's probe for Name files after the post, which needs its main switch on. */
    public static boolean namesPhotosAfterThePost() {
        boolean before = Settings.SAVE_ALL_PHOTOS.savedValue();
        Settings.SAVE_ALL_PHOTOS.save(true);
        try {
            Bundle asked = asked(FIRST);
            PhotoPress.pressed(new View(RuntimeEnvironment.getApplication()), card("staff", "123", null, photo(FIRST), photo(SECOND)));
            PhotoPress.choices(TUMBLRS, asked);
            List<String> names = asked.getStringArrayList(PhotoPress.NAMES);
            return names != null && names.equals(Arrays.asList("staff_123_1.jpg", "staff_123_2.png"));
        } finally {
            Settings.SAVE_ALL_PHOTOS.save(before);
            PhotoPress.forgetForTests();
        }
    }

    private static final class PhotoPost implements HushPost, HushPostIds {
        private final String blog, id;
        private final List<?> trail, content;

        PhotoPost(String blog, String id, List<?> trail, List<?> content) {
            this.blog = blog;
            this.id = id;
            this.trail = trail;
            this.content = content;
        }

        @Override public List<?> hushContent() { return content; }
        @Override public List<?> hushTrail() { return trail; }
        @Override public List<?> hushTags() { return Collections.emptyList(); }
        @Override public String hushSummary() { return null; }
        @Override public String hushRebloggedFrom() { return null; }
        @Override public String hushBlogName() { return blog; }
        @Override public String hushPostId() { return id; }
        @Override public String hushReblogRootId() { return null; }
        @Override public String hushReblogParentId() { return null; }
    }
}
