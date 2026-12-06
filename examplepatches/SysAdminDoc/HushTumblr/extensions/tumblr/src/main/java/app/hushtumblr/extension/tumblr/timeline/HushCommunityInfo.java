/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

/**
 * What Hide posts from communities you haven't joined reads from the community a post was shared
 * to. The community post bridge patch makes Tumblr's {@code ShortCommunityInfo} implement it, its
 * method calling the getter Moshi's adapter writes under "is_member": the same flag Tumblr's post
 * header and footer read to offer Join or show the community's reactions. Nothing in the extension
 * implements it, so without the patch no community counts as one the account has joined.
 */
public interface HushCommunityInfo {
    /** Whether the signed-in account is a member of the community, as Tumblr sent it. */
    boolean hushCommunityMember();
}
