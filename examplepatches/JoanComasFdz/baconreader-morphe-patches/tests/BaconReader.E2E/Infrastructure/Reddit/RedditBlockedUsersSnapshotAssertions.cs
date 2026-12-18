// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Reddit;

/// <summary>What a test checks on the users Reddit got blocked by the test account.</summary>
public static class RedditBlockedUsersSnapshotAssertions
{
    /// <summary>Reddit got the test account's block of u/<paramref name="user"/>.</summary>
    public static AssertingThat<RedditBlockedUsersSnapshot> GotTheBlockOf(this AssertingThat<RedditBlockedUsersSnapshot> that, string user)
    {
        var users = that.InstanceToAssert.Users;
        Assert.True(
            users.Contains(user),
            $"Reddit got {(users.IsEmpty ? "no user" : string.Join(", ", users.Select(blocked => $"u/{blocked}")))} blocked, but u/{user} was expected.");
        return that;
    }
}
