// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on BaconReader's browser.</summary>
public static class BrowserSnapshotAssertions
{
    /// <summary>The browser shows the wiki page <paramref name="page"/>: the fake's page, its name as its heading.</summary>
    public static AssertingThat<BrowserSnapshot> ShowsTheWikiPage(this AssertingThat<BrowserSnapshot> that, string page)
    {
        var shown = that.InstanceToAssert.Texts;
        Assert.True(shown.Contains(page), $"BaconReader's browser shows {Listed(shown)}, but the wiki page \"{page}\" was expected.");
        return that;
    }

    /// <summary>The browser shows the web page outside Reddit a wiki links to, by its heading.</summary>
    public static AssertingThat<BrowserSnapshot> ShowsTheWebPageTheWikiLinksTo(this AssertingThat<BrowserSnapshot> that)
    {
        var shown = that.InstanceToAssert.Texts;
        var heading = FakeReddit.World.Wiki.WebPageHeading;
        Assert.True(shown.Contains(heading), $"BaconReader's browser shows {Listed(shown)}, but the web page \"{heading}\" was expected.");
        return that;
    }

    /// <summary>The browser shows the page a link post to a page that links to another page links to, by its heading.</summary>
    public static AssertingThat<BrowserSnapshot> ShowsTheLinkedPage(this AssertingThat<BrowserSnapshot> that) =>
        ShowsTheHeading(that, FakeReddit.World.PostBuilder.LinkedPageHeading);

    /// <summary>The browser shows the page the link "Next page" leads to, by its heading.</summary>
    public static AssertingThat<BrowserSnapshot> ShowsTheNextPage(this AssertingThat<BrowserSnapshot> that) =>
        ShowsTheHeading(that, FakeReddit.World.PostBuilder.NextPageHeading);

    /// <summary>The browser's page doesn't show <paramref name="text"/>.</summary>
    public static AssertingThat<BrowserSnapshot> DoesNotShow(this AssertingThat<BrowserSnapshot> that, string text)
    {
        var shown = that.InstanceToAssert.Texts;
        Assert.False(shown.Contains(text), $"BaconReader's browser shows \"{text}\", but it wasn't expected.");
        return that;
    }

    /// <summary>
    /// The browser's toolbar doesn't offer <paramref name="entry"/>: no icon names it, and it has no "More options"
    /// that could hold it.
    /// </summary>
    public static AssertingThat<BrowserToolbarSnapshot> DoesNotOffer(this AssertingThat<BrowserToolbarSnapshot> that, Vocabulary.OverflowMenuEntry entry)
    {
        var toolbar = that.InstanceToAssert;
        var shown = Vocabulary.OverflowMenuEntryShowing.ToShownText(entry);
        Assert.False(toolbar.Icons.Contains(shown), $"The browser's toolbar offers \"{shown}\", but it wasn't expected.");
        Assert.False(toolbar.HasMoreOptions, $"The browser's toolbar has \"More options\", which can offer \"{shown}\", but only icons ({Listed(toolbar.Icons)}) were expected.");
        return that;
    }

    /// <summary>The find bar shows the count <paramref name="count"/>: the current match of all ("1/3").</summary>
    public static AssertingThat<BrowserFindBarSnapshot> ShowsTheCount(this AssertingThat<BrowserFindBarSnapshot> that, string count)
    {
        var bar = that.InstanceToAssert;
        Assert.True(bar.Shown, "The find bar doesn't show, but it was expected.");
        Assert.True(bar.Count == count, $"The find bar shows \"{bar.Count}\", but \"{count}\" was expected.");
        return that;
    }

    /// <summary>The find bar is gone.</summary>
    public static AssertingThat<BrowserFindBarSnapshot> IsGone(this AssertingThat<BrowserFindBarSnapshot> that)
    {
        Assert.False(that.InstanceToAssert.Shown, "The find bar shows, but it was expected to be gone.");
        return that;
    }

    private static AssertingThat<BrowserSnapshot> ShowsTheHeading(AssertingThat<BrowserSnapshot> that, string heading)
    {
        var shown = that.InstanceToAssert.Texts;
        Assert.True(shown.Contains(heading), $"BaconReader's browser shows {Listed(shown)}, but the page \"{heading}\" was expected.");
        return that;
    }

    private static string Listed(IEnumerable<string> texts) => string.Join(", ", texts.Select(text => $"\"{text}\""));
}
