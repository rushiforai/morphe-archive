// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Net;
using BaconReader.FakeReddit.Tests.Support;
using BaconReader.FakeReddit.World;

namespace BaconReader.FakeReddit.Tests;

/// <summary>
/// Subreddits' wikis, <c>www.reddit.com/r/&lt;sub&gt;/wiki/&lt;page&gt;</c>, where "E2E fake Reddit" moves www.reddit.com:
/// plain pages of the fake's own, not Reddit's website, which shows wikis to apps only as web pages.
/// </summary>
public sealed class WikiTests(FakeRedditFixture fixture) : FakeRedditTest(fixture)
{
    [Theory]
    [InlineData("/r/e2e/wiki/index")]
    [InlineData("/r/e2e/wiki/index/")]
    [InlineData("/r/e2e/wiki")]
    public async Task A_wiki_page_shows_its_name_its_lines_and_its_links(string path)
    {
        var post = World.AddPost("e2e", "Hello from r/e2e");
        World.Wiki.AddLinesWith("e2e", "index", "year", 3);
        World.Wiki.AddLinkToPage("e2e", "index", "rules");
        World.Wiki.AddLinkToPost("e2e", "index", post);
        var webPage = World.Wiki.AddLinkToAWebPage("e2e", "index");

        using var response = await SendAsync(HttpMethod.Get, path);

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Equal("text/html", response.Content.Headers.ContentType!.MediaType);
        var html = await response.Content.ReadAsStringAsync(TestContext.Current.CancellationToken);
        Assert.Contains("<h1>index</h1>", html);
        Assert.Equal(3, html.Split("year").Length - 1);
        Assert.Contains("<a href=\"/r/e2e/wiki/rules\">rules</a>", html);
        Assert.Contains($"<a href=\"https://www.reddit.com{post.Permalink}\">Hello from r/e2e</a>", html);
        Assert.Contains($"<a href=\"{webPage}\">{Wiki.WebPageLinkText}</a>", html);
        Assert.DoesNotContain(Wiki.AppBarText, html);
        Assert.Empty(World.Unhandled);
    }

    [Fact]
    public async Task A_page_another_page_links_to_is_there_too()
    {
        World.Wiki.AddLinkToPage("e2e", "index", "rules");

        using var response = await SendAsync(HttpMethod.Get, "/r/e2e/wiki/rules");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Contains("<h1>rules</h1>", await response.Content.ReadAsStringAsync(TestContext.Current.CancellationToken));
    }

    [Fact]
    public async Task The_web_page_a_wiki_links_to_shows_its_heading()
    {
        var webPage = World.Wiki.AddLinkToAWebPage("e2e", "index");

        using var response = await SendAsync(HttpMethod.Get, new Uri(webPage).PathAndQuery);

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Contains($"<h1>{Wiki.WebPageHeading}</h1>", await response.Content.ReadAsStringAsync(TestContext.Current.CancellationToken));
    }

    [Fact]
    public async Task A_wiki_with_the_app_bar_shows_it_as_Reddits_sheet_over_its_pages()
    {
        World.Wiki.AddLinesWith("e2e", "index", "year", 1);
        World.Wiki.ShowAppBar("e2e");

        using var response = await SendAsync(HttpMethod.Get, "/r/e2e/wiki/index");

        var html = await response.Content.ReadAsStringAsync(TestContext.Current.CancellationToken);
        Assert.Contains("id=\"xpromo-bottom-sheet\"", html);
        Assert.Contains($">{Wiki.AppBarText}</span>", html);
        Assert.Contains("icon-name=\"close\"", html);
        Assert.Contains("rpl-scroll-lock", html);
    }

    [Fact]
    public async Task A_page_the_wiki_doesnt_have_answers_404_as_Reddits_website_does()
    {
        using var response = await SendAsync(HttpMethod.Get, "/r/e2e/wiki/nothing");

        Assert.Equal(HttpStatusCode.NotFound, response.StatusCode);
        Assert.Contains(
            WebUtility.HtmlEncode(Wiki.Missing("nothing")),
            await response.Content.ReadAsStringAsync(TestContext.Current.CancellationToken));
    }

    [Fact]
    public async Task A_new_scenario_starts_with_no_wiki()
    {
        World.Wiki.AddLinesWith("e2e", "index", "year", 1);
        World.Wiki.ShowAppBar("e2e");
        World.Reset();

        using var response = await SendAsync(HttpMethod.Get, "/r/e2e/wiki/index");

        Assert.Equal(HttpStatusCode.NotFound, response.StatusCode);
        Assert.False(World.Wiki.ShowsAppBar("e2e"));
    }
}
