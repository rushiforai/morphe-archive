// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Net;
using System.Text.Json;
using BaconReader.FakeReddit.Tests.Support;

namespace BaconReader.FakeReddit.Tests;

/// <summary>What a subreddit's sidebar asks for besides its about: its rules and the account's user flair there.</summary>
public sealed class SidebarTests(FakeRedditFixture fixture) : FakeRedditTest(fixture)
{
    [Fact]
    public async Task A_subreddit_has_no_rules_of_its_own_nor_Reddits()
    {
        var rules = await GetJsonAsync("/r/e2e/about/rules.json");

        Assert.Empty(rules.GetProperty("rules").EnumerateArray());
        Assert.Empty(rules.GetProperty("site_rules").EnumerateArray());
        Assert.Empty(World.Unhandled);
    }

    [Fact]
    public async Task The_accounts_user_flair_in_a_subreddit_is_none_with_nothing_to_choose()
    {
        using var response = await SendAsync(HttpMethod.Post, "/api/flairselector", await ReaderAsync(), new Dictionary<string, string> { ["r"] = "e2e" });

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        using var json = JsonDocument.Parse(await response.Content.ReadAsStringAsync(TestContext.Current.CancellationToken));
        Assert.Empty(json.RootElement.GetProperty("current").EnumerateObject());
        Assert.Empty(json.RootElement.GetProperty("choices").EnumerateArray());
        Assert.Empty(World.Unhandled);
    }
}
