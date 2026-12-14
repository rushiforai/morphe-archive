// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

namespace BaconReader.FakeReddit.World;

/// <summary>
/// Subreddits' wikis, <c>https://www.reddit.com/r/&lt;sub&gt;/wiki/&lt;page&gt;</c>, which "Subreddit wikis" opens in
/// BaconReader's browser and "E2E fake Reddit" moves to <c>&lt;base&gt;/r/&lt;sub&gt;/wiki/&lt;page&gt;</c> with the rest
/// of www.reddit.com. Reddit's wiki pages are its website's, which shows them to apps only as a web page, so the fake
/// answers with plain pages of its own: the page's name as its heading, then its lines and its links. A wiki can show
/// a stand-in of the "View in Reddit App" bar Reddit's website shows logged-in visitors over a wiki.
/// </summary>
public sealed class Wiki
{
    private readonly object sync;
    private readonly RedditWorld world;
    private readonly Dictionary<(string Subreddit, string Page), WikiPageContent> pages = [];
    private readonly HashSet<string> appBars = new(StringComparer.OrdinalIgnoreCase);

    internal Wiki(RedditWorld world)
    {
        this.world = world;
        sync = world.Sync;
    }

    /// <summary>The text of Reddit's bar over a wiki, as Reddit's website shows it.</summary>
    public const string AppBarText = "View in Reddit App";

    /// <summary>The heading of the web page <see cref="AddLinkToAWebPage"/> links to.</summary>
    public const string WebPageHeading = "A page outside Reddit";

    /// <summary>The text of the link <see cref="AddLinkToAWebPage"/> adds.</summary>
    public const string WebPageLinkText = "A web page";

    /// <summary>What a missing page says, as Reddit's website does: <c>"&lt;page&gt;" does not exist</c>.</summary>
    public static string Missing(string page) => $"\"{page}\" does not exist";

    /// <summary>
    /// Adds <paramref name="times"/> lines to <paramref name="subreddit"/>'s wiki page <paramref name="page"/>, each
    /// with <paramref name="word"/> once, and no other word that contains it.
    /// </summary>
    public void AddLinesWith(string subreddit, string page, string word, int times)
    {
        lock (sync)
        {
            var content = Page(subreddit, page);
            for (var line = 1; line <= times; line++)
            {
                content.Lines.Add($"Line {line} says {word}.");
            }
        }
    }

    /// <summary>
    /// Adds a link to <paramref name="subreddit"/>'s wiki page <paramref name="target"/> to its page
    /// <paramref name="page"/>, by the target's name, at its address on the page's own site, as Reddit's wikis link
    /// their pages. The target page is made too.
    /// </summary>
    public void AddLinkToPage(string subreddit, string page, string target)
    {
        lock (sync)
        {
            Page(subreddit, target);
            Page(subreddit, page).Links.Add(new WikiLink(target, $"/r/{subreddit}/wiki/{target}"));
        }
    }

    /// <summary>Adds a link to <paramref name="post"/> to the page, by its title, at its Reddit address.</summary>
    public void AddLinkToPost(string subreddit, string page, Post post)
    {
        lock (sync)
        {
            Page(subreddit, page).Links.Add(new WikiLink(post.Title, "https://www.reddit.com" + post.Permalink));
        }
    }

    /// <summary>
    /// Adds a link "<see cref="WebPageLinkText"/>" to the page, to a web page the fake serves outside Reddit, under
    /// <c>&lt;base&gt;/_media/example.com/</c>, whose heading is <see cref="WebPageHeading"/>. Returns its address.
    /// </summary>
    public string AddLinkToAWebPage(string subreddit, string page)
    {
        var html = "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width\">"
            + $"<title>{WebPageHeading}</title></head><body><h1>{WebPageHeading}</h1></body></html>";
        var address = world.AddMedia($"example.com/{world.NewId()}wikilink.html", "text/html", System.Text.Encoding.UTF8.GetBytes(html));
        lock (sync)
        {
            Page(subreddit, page).Links.Add(new WikiLink(WebPageLinkText, address));
        }

        return address;
    }

    /// <summary>
    /// <paramref name="subreddit"/>'s wiki shows a stand-in of Reddit's "View in Reddit App" bar over each of its pages,
    /// built as Reddit's website builds it.
    /// </summary>
    public void ShowAppBar(string subreddit)
    {
        lock (sync)
        {
            appBars.Add(subreddit);
        }
    }

    /// <summary>The page, or null when the wiki has none by that name.</summary>
    public WikiPageContent? Find(string subreddit, string page)
    {
        lock (sync)
        {
            return pages.TryGetValue((subreddit.ToLowerInvariant(), page.ToLowerInvariant()), out var content)
                ? new WikiPageContent([.. content.Lines], [.. content.Links])
                : null;
        }
    }

    /// <summary>Whether <paramref name="subreddit"/>'s wiki shows the "View in Reddit App" bar.</summary>
    public bool ShowsAppBar(string subreddit)
    {
        lock (sync)
        {
            return appBars.Contains(subreddit);
        }
    }

    internal void Reset()
    {
        pages.Clear();
        appBars.Clear();
    }

    private WikiPageContent Page(string subreddit, string page)
    {
        var key = (subreddit.ToLowerInvariant(), page.ToLowerInvariant());
        if (!pages.TryGetValue(key, out var content))
        {
            content = new WikiPageContent([], []);
            pages[key] = content;
        }

        return content;
    }
}

/// <summary>A wiki page: its lines, then its links, in the order they were added.</summary>
public sealed record WikiPageContent(List<string> Lines, List<WikiLink> Links);

/// <summary>A link of a wiki page: its text and its address.</summary>
public sealed record WikiLink(string Text, string Address);
