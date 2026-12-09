/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

/** What tests outside this package need of Full screen stays on the blog. */
public final class BlogViewerForTests {
    /** A blog page Tumblr answered with: a pinned post, then three posts newest first, and a next page. */
    public static final String PAGE = "{\"meta\":{\"status\":200,\"msg\":\"OK\"},\"response\":{\"blog\":{\"name\":\"staff\"},"
            + "\"posts\":["
            + "{\"object_type\":\"post\",\"id\":100,\"id_string\":\"100\",\"is_pinned\":true,\"content\":[{\"type\":\"text\"}]},"
            + "{\"object_type\":\"post\",\"id\":400,\"id_string\":\"400\",\"content\":[{\"type\":\"video\"}]},"
            + "{\"object_type\":\"post\",\"id\":300,\"id_string\":\"300\",\"content\":[{\"type\":\"image\"}],\"trail\":[{}]},"
            + "{\"object_type\":\"post\",\"id\":200,\"id_string\":\"200\",\"content\":[{\"type\":\"image\"}]}"
            + "],\"total_posts\":40,\"_links\":{\"next\":{\"href\":\"/v2/blog/staff.tumblr.com/posts?npf=true&page_number=abc\","
            + "\"method\":\"GET\",\"query_params\":{\"npf\":\"true\",\"page_number\":\"abc\"}}}}}";

    /** Where that page came from. */
    public static final String PAGE_PATH = "/v2/blog/staff.tumblr.com/posts?npf=true";

    private BlogViewerForTests() {
    }

    /** Whether a post opened full screen from a blog's Posts tab goes on into the blog's page it was on. */
    public static boolean keptOnTheBlog() {
        try {
            BlogPages.forget();
            BlogPages.remember(PAGE_PATH, PAGE);
            BlogViewer.opening("BlogPagesTabPosts");
            return !"/related".equals(BlogViewer.moreContent("staff", "400", "/related"));
        } catch (org.json.JSONException impossible) {
            throw new IllegalStateException(impossible);
        } finally {
            BlogPages.forget();
        }
    }
}
