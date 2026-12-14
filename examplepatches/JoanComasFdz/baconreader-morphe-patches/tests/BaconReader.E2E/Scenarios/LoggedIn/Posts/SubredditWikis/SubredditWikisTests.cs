// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;
using BaconReader.E2E.Infrastructure.Phone.Chrome;
using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Scenarios.LoggedIn.Posts;

/// <summary>
/// "Subreddit wikis": "View Wiki" in the post list's "More options" and "WIKI" in a subreddit's sidebar open its wiki in
/// BaconReader's browser, which closes Reddit's "View in Reddit App" bar, opens the wiki's links as from a comment and
/// finds a text with "Find in page".
/// </summary>
public sealed class SubredditWikisTests : BaseE2E
{
    [Theory, PlayOnPhone]
    [PatchedWithEveryPatch]
    [TestDescription("""
        @phone
        Scenario: Subreddit wikis opens a subreddit's wiki from the menu and the sidebar, follows its links and finds a text in it
          Given Reddit has a post "Hello from r/e2e" in r/e2e
          And r/e2e's wiki page "index" says "year" 3 times
          And r/e2e's wiki page "index" links to its page "rules", to the post "Hello from r/e2e" and to a web page
          And r/e2e's wiki shows Reddit's "View in Reddit App" bar
          And BaconReader is patched with every patch
          And the test account is logged in
          And BaconReader is open
          When I tap "More options" in the toolbar
          # The toolbar shows the "Front Page" feed, which has no wiki.
          Then the menu offers "View Wiki" after "View Sidebar"
          And "View Wiki" is greyed out
          When I tap Back
          And I select the "Popular" feed
          And I tap "More options" in the toolbar
          # BaconReader counts Popular as a subreddit, but it has no wiki.
          Then "View Wiki" is greyed out
          When I tap Back
          And I select the "e2e" feed
          And I tap "More options" in the toolbar
          Then "View Wiki" is enabled
          When I tap "View Wiki"
          Then BaconReader's browser shows r/e2e's wiki page "index"
          And the page doesn't show "View in Reddit App"
          When I tap Back
          And I tap "More options" in the toolbar
          And I tap "View Sidebar"
          Then "WIKI" sits under "MODERATORS"
          When I tap "WIKI"
          Then BaconReader's browser shows r/e2e's wiki page "index"
          When I tap "More options" in the toolbar
          Then the menu offers "Find in page" after "Open in Browser"
          When I tap "Find in page"
          And I type "year" in "Find in page"
          Then "Find in page" shows "1/3"
          When I tap "Next match"
          Then "Find in page" shows "2/3"
          When I tap "Previous match"
          Then "Find in page" shows "1/3"
          When I type "zzzz" in "Find in page"
          Then "Find in page" shows "0/0"
          When I tap "Close search"
          Then the find bar is gone
          When I tap "More options" in the toolbar
          And I tap "Find in page"
          # The keyboard is up for the field: the first Back hides it.
          And I tap Back
          And I tap Back
          # Back closes the find bar before it leaves the page.
          Then the find bar is gone
          And BaconReader's browser shows r/e2e's wiki page "index"
          When I tap the wiki's link to "rules"
          Then BaconReader's browser shows r/e2e's wiki page "rules"
          When I tap Back
          And I tap the wiki's link to the post "Hello from r/e2e"
          # Opened as from a comment: BaconReader's own screen for the post.
          Then BaconReader shows the post "Hello from r/e2e"
          When I tap Back
          And I tap the wiki's link to the web page
          # Another site opens in a browser screen of its own, not in the wiki's.
          Then BaconReader's browser shows the web page
          # Not a wiki page: "Open in Browser" fits in the toolbar, with no "More options".
          And the toolbar doesn't offer "Find in page"
          When I tap "Open in Browser" in the toolbar
          # The phone's browser is Chrome: the link button opens the site there, not BaconReader's browser again.
          Then Chrome shows the web page
          When I go back to BaconReader
          Then BaconReader's browser shows the web page
        """)]
    public async Task SubredditWikisOpensASubredditsWikiFromTheMenuAndTheSidebarFollowsItsLinksAndFindsATextInIt(Screen screen)
    {
        // Given
        Reddit.HasAPost("Hello from r/e2e", "e2e");
        Reddit.TheWikiPage("e2e", "index").Says("year", 3);
        Reddit.TheWikiPage("e2e", "index").LinksToItsPageToThePostAndToAWebPage("rules", "Hello from r/e2e");
        Reddit.TheWikiShowsTheAppBar("e2e");
        Reddit.TheTestAccountIsLoggedIn();
        await Phone.BaconReader.OpenAsync();

        // When
        await Phone.BaconReader.Main.Toolbar.ClickMoreOptionsAsync();
        await Phone.BaconReader.Main.Toolbar.MoreOptions.WaitUntilShownAsync();

        // Then
        // The toolbar shows the "Front Page" feed, which has no wiki.
        var frontPage = await Phone.BaconReader.Main.Toolbar.MoreOptions.ReadAsync();
        Asserting.That(frontPage)
            .OffersAfter(new OverflowMenuEntry.ViewWiki(), new OverflowMenuEntry.ViewSidebar())
            .IsGreyedOut(new OverflowMenuEntry.ViewWiki());

        // When
        await Phone.GoBackAsync();
        await Phone.BaconReader.Main.Toolbar.SelectFeedAsync(new Feed.Popular());
        await Phone.BaconReader.Main.Toolbar.WaitUntilFeedShownAsync(new Feed.Popular());
        await Phone.BaconReader.Main.Toolbar.ClickMoreOptionsAsync();
        await Phone.BaconReader.Main.Toolbar.MoreOptions.WaitUntilShownAsync();

        // Then
        // BaconReader counts Popular as a subreddit, but it has no wiki.
        var popular = await Phone.BaconReader.Main.Toolbar.MoreOptions.ReadAsync();
        Asserting.That(popular).IsGreyedOut(new OverflowMenuEntry.ViewWiki());

        // When
        await Phone.GoBackAsync();
        await Phone.BaconReader.Main.Toolbar.SelectFeedAsync(new Feed.Subreddit("e2e"));
        await Phone.BaconReader.Main.Toolbar.WaitUntilFeedShownAsync(new Feed.Subreddit("e2e"));
        await Phone.BaconReader.Main.Toolbar.ClickMoreOptionsAsync();
        await Phone.BaconReader.Main.Toolbar.MoreOptions.WaitUntilShownAsync();

        // Then
        var subreddit = await Phone.BaconReader.Main.Toolbar.MoreOptions.ReadAsync();
        Asserting.That(subreddit).IsEnabled(new OverflowMenuEntry.ViewWiki());

        // When
        await Phone.BaconReader.Main.Toolbar.MoreOptions.ClickAsync(new OverflowMenuEntry.ViewWiki());
        await Phone.BaconReader.Browser.WaitUntilWikiPageShownAsync("index");

        // Then
        var wikiFromTheMenu = await Phone.BaconReader.Browser.ReadAsync();
        Asserting.That(wikiFromTheMenu)
            .ShowsTheWikiPage("index")
            .DoesNotShow("View in Reddit App");

        // When
        await Phone.GoBackAsync();
        await Phone.BaconReader.Main.Toolbar.ClickMoreOptionsAsync();
        await Phone.BaconReader.Main.Toolbar.MoreOptions.WaitUntilShownAsync();
        await Phone.BaconReader.Main.Toolbar.MoreOptions.ClickAsync(new OverflowMenuEntry.ViewSidebar());
        await Phone.BaconReader.Sidebar.WaitUntilShownAsync();

        // Then
        var sidebar = await Phone.BaconReader.Sidebar.ReadLayoutAsync();
        Asserting.That(sidebar).ShowsWikiUnderModerators();

        // When
        await Phone.BaconReader.Sidebar.ClickWikiAsync();
        await Phone.BaconReader.Browser.WaitUntilWikiPageShownAsync("index");

        // Then
        var wikiFromTheSidebar = await Phone.BaconReader.Browser.ReadAsync();
        Asserting.That(wikiFromTheSidebar).ShowsTheWikiPage("index");

        // When
        await Phone.BaconReader.Browser.ClickMoreOptionsAsync();
        await Phone.BaconReader.Browser.MoreOptions.WaitUntilEntryShownAsync(new OverflowMenuEntry.FindInPage());

        // Then
        var browserMenu = await Phone.BaconReader.Browser.MoreOptions.ReadAsync();
        Asserting.That(browserMenu).OffersAfter(new OverflowMenuEntry.FindInPage(), new OverflowMenuEntry.OpenInBrowser());

        // When
        await Phone.BaconReader.Browser.MoreOptions.ClickAsync(new OverflowMenuEntry.FindInPage());
        await Phone.BaconReader.Browser.FindBar.WaitUntilShownAsync();
        await Phone.BaconReader.Browser.FindBar.TypeAsync("year");
        await Phone.BaconReader.Browser.FindBar.WaitUntilFoundAsync();

        // Then
        var found = await Phone.BaconReader.Browser.FindBar.ReadAsync();
        Asserting.That(found).ShowsTheCount("1/3");

        // When
        await Phone.BaconReader.Browser.FindBar.ClickNextMatchAsync();
        await Phone.BaconReader.Browser.FindBar.WaitUntilFoundAsync();

        // Then
        var next = await Phone.BaconReader.Browser.FindBar.ReadAsync();
        Asserting.That(next).ShowsTheCount("2/3");

        // When
        await Phone.BaconReader.Browser.FindBar.ClickPreviousMatchAsync();
        await Phone.BaconReader.Browser.FindBar.WaitUntilFoundAsync();

        // Then
        var previous = await Phone.BaconReader.Browser.FindBar.ReadAsync();
        Asserting.That(previous).ShowsTheCount("1/3");

        // When
        await Phone.BaconReader.Browser.FindBar.TypeAsync("zzzz");
        await Phone.BaconReader.Browser.FindBar.WaitUntilFoundAsync();

        // Then
        var none = await Phone.BaconReader.Browser.FindBar.ReadAsync();
        Asserting.That(none).ShowsTheCount("0/0");

        // When
        await Phone.BaconReader.Browser.FindBar.ClickCloseSearchAsync();
        await Phone.BaconReader.Browser.FindBar.WaitUntilClosedAsync();

        // Then
        var closed = await Phone.BaconReader.Browser.FindBar.ReadAsync();
        Asserting.That(closed).IsGone();

        // When
        await Phone.BaconReader.Browser.ClickMoreOptionsAsync();
        await Phone.BaconReader.Browser.MoreOptions.WaitUntilEntryShownAsync(new OverflowMenuEntry.FindInPage());
        await Phone.BaconReader.Browser.MoreOptions.ClickAsync(new OverflowMenuEntry.FindInPage());
        await Phone.BaconReader.Browser.FindBar.WaitUntilShownAsync();
        await Phone.BaconReader.Browser.FindBar.WaitUntilKeyboardShownAsync();
        await Phone.GoBackAsync();
        await Phone.GoBackAsync();
        await Phone.BaconReader.Browser.FindBar.WaitUntilClosedAsync();

        // Then
        // Back closes the find bar before it leaves the page.
        var closedByBack = await Phone.BaconReader.Browser.FindBar.ReadAsync();
        var stillTheWiki = await Phone.BaconReader.Browser.ReadAsync();
        Asserting.That(closedByBack).IsGone();
        Asserting.That(stillTheWiki).ShowsTheWikiPage("index");

        // When
        await Phone.BaconReader.Browser.ClickLinkAsync("rules");
        await Phone.BaconReader.Browser.WaitUntilWikiPageShownAsync("rules");

        // Then
        var rules = await Phone.BaconReader.Browser.ReadAsync();
        Asserting.That(rules).ShowsTheWikiPage("rules");

        // When
        await Phone.GoBackAsync();
        await Phone.BaconReader.Browser.WaitUntilWikiPageShownAsync("index");
        await Phone.BaconReader.Browser.ClickLinkAsync("Hello from r/e2e");
        await Phone.BaconReader.Detail.WaitUntilPostShownAsync("Hello from r/e2e");

        // Then
        // Opened as from a comment: BaconReader's own screen for the post.
        var post = await Phone.BaconReader.Detail.ReadPostAsync();
        Asserting.That(post).ShowsThePost("Hello from r/e2e");

        // When
        await Phone.GoBackAsync();
        await Phone.BaconReader.Browser.WaitUntilWikiPageShownAsync("index");
        await Phone.BaconReader.Browser.ClickLinkAsync("A web page");
        await Phone.BaconReader.Browser.WaitUntilPageShownAsync("A page outside Reddit");

        // Then
        // Another site opens in a browser screen of its own, not in the wiki's.
        var webPage = await Phone.BaconReader.Browser.ReadAsync();
        var toolbar = await Phone.BaconReader.Browser.ReadToolbarAsync();
        Asserting.That(webPage).ShowsTheWebPageTheWikiLinksTo();
        // Not a wiki page: "Open in Browser" fits in the toolbar, with no "More options".
        Asserting.That(toolbar).DoesNotOffer(new OverflowMenuEntry.FindInPage());

        // When
        await Phone.BaconReader.Browser.ClickOpenInBrowserAsync();
        await Phone.Chrome.WaitUntilPageShownAsync();

        // Then
        // The phone's browser is Chrome: the link button opens the site there, not BaconReader's browser again.
        var chrome = await Phone.Chrome.ReadAsync();
        Asserting.That(chrome).ShowsThePage(Reddit.TheWikiPage("e2e", "index").TheWebPageItLinksTo());

        // When
        await Phone.Chrome.GoBackToBaconReaderAsync();
        await Phone.BaconReader.Browser.WaitUntilPageShownAsync("A page outside Reddit");

        // Then
        var backInBaconReader = await Phone.BaconReader.Browser.ReadAsync();
        Asserting.That(backInBaconReader).ShowsTheWebPageTheWikiLinksTo();
    }
}
