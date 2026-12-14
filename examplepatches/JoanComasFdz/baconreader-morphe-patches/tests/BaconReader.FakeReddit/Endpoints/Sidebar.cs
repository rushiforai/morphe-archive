// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using Microsoft.AspNetCore.Builder;
using Microsoft.AspNetCore.Http;

namespace BaconReader.FakeReddit.Endpoints;

/// <summary>
/// What a subreddit's sidebar asks for besides its about: <c>r/&lt;sub&gt;/about/rules.json</c>, the subreddit's rules
/// and Reddit's own, and <c>api/flairselector</c>, the account's user flair there. The fake's subreddits have no rules
/// and no flair: no rules, and a flair with no text and nothing to choose, as Reddit answers for such a subreddit.
/// </summary>
internal static class Sidebar
{
    public static void Map(WebApplication app)
    {
        app.MapGet("/r/{subreddit}/about/rules", () =>
            Answers.Json(new { Rules = Array.Empty<object>(), SiteRules = Array.Empty<string>() }));
        app.MapPost("/api/flairselector", () =>
            Answers.Json(new { Current = new { }, Choices = Array.Empty<object>() }));
    }
}
