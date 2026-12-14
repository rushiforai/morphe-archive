// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.FakeReddit.World;

namespace BaconReader.E2E.Infrastructure.Reddit;

public sealed partial class Reddit
{
    /// <summary>"r/&lt;subreddit&gt;'s wiki page "&lt;page&gt;" …": the page, which the Given gives its lines and links.</summary>
    public RedditWikiPage TheWikiPage(string subreddit, string page) => new(world, subreddit, page);

    /// <summary>
    /// "r/&lt;subreddit&gt;'s wiki shows Reddit's "View in Reddit App" bar": a stand-in of the bar Reddit's website shows
    /// logged-in visitors over a wiki, built as Reddit builds it (BaconReader.FakeReddit's <c>Wikis</c>).
    /// </summary>
    public void TheWikiShowsTheAppBar(string subreddit) => world.Wiki.ShowAppBar(subreddit);
}

/// <summary>A page of a subreddit's wiki on the fake Reddit: a plain page of the fake's own, its name as its heading.</summary>
public sealed class RedditWikiPage(RedditWorld world, string subreddit, string page)
{
    /// <summary>"… says "&lt;word&gt;" &lt;times&gt; times": that many lines, each with the word once.</summary>
    public void Says(string word, int times) => world.Wiki.AddLinesWith(subreddit, page, word, times);

    /// <summary>
    /// "… links to its page "&lt;target&gt;", to the post "&lt;title&gt;" and to a web page": a link to the wiki's page
    /// <paramref name="target"/> by its name, one to the post by its title, at its Reddit address, and one
    /// "A web page" to a page outside Reddit.
    /// </summary>
    public void LinksToItsPageToThePostAndToAWebPage(string target, string title)
    {
        world.Wiki.AddLinkToPage(subreddit, page, target);
        world.Wiki.AddLinkToPost(subreddit, page, world.Posts.Single(post => post.Title == title));
        world.Wiki.AddLinkToAWebPage(subreddit, page);
    }

    /// <summary>The web page outside Reddit the page links to.</summary>
    public WebPage TheWebPageItLinksTo() =>
        new((world.Wiki.Find(subreddit, page) ?? throw new InvalidOperationException($"r/{subreddit}'s wiki has no page \"{page}\"."))
            .Links.Single(link => link.Text == Wiki.WebPageLinkText).Address);
}
