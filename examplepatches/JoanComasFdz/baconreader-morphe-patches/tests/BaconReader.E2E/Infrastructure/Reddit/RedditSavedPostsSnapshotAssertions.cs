// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Reddit;

/// <summary>What a test checks on the posts Reddit got saved to the test account's profile.</summary>
public static class RedditSavedPostsSnapshotAssertions
{
    /// <summary>Reddit got the post titled <paramref name="post"/> saved to the test account's profile.</summary>
    public static AssertingThat<RedditSavedPostsSnapshot> SavedToTheProfile(this AssertingThat<RedditSavedPostsSnapshot> that, string post)
    {
        var posts = that.InstanceToAssert.Posts;
        Assert.True(
            posts.Contains(post),
            $"Reddit got {(posts.IsEmpty ? "no post" : string.Join(", ", posts.Select(saved => $"\"{saved}\"")))} saved to the profile, but \"{post}\" was expected.");
        return that;
    }
}
