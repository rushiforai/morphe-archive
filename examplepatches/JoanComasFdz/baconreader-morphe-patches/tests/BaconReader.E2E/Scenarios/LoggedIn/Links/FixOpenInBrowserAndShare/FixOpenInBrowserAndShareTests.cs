// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure;
using BaconReader.E2E.Infrastructure.Phone;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;
using BaconReader.E2E.Infrastructure.Phone.Chrome;
using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Scenarios.LoggedIn.Links;

/// <summary>
/// "Fix Open in Browser and Share": once a link is followed inside BaconReader's browser, "Open in Browser" and "Share"
/// use the page it shows instead of the post's link, which they keep using on the post's own page.
/// </summary>
public sealed class FixOpenInBrowserAndShareTests : BaseE2E
{
    [Theory, PlayOnPhone]
    [PatchedWithEveryPatch]
    [TestDescription("""
        @phone
        Scenario: Fix Open in Browser and Share opens and shares the page BaconReader's browser shows
          Given Reddit has a link post "Article" in r/e2e to a page that links to another page
          And BaconReader is patched with every patch
          And the test account is logged in
          And BaconReader is open
          # The link icon is the chain icon in the post's bar.
          When I tap the link icon of the post "Article"
          Then BaconReader's browser shows the page of "Article"
          When I tap "More options" in the toolbar
          And I tap "Open in Browser"
          # On the post's own page, as before. The phone's browser is Chrome.
          Then Chrome shows the page of "Article"
          When I go back to BaconReader
          And I tap "More options" in the toolbar
          And I tap "Share"
          # Android's share sheet shows the address it shares, not its subject.
          Then the share sheet shows "Sharing link" with the address of the page of "Article"
          When I tap Back
          And I tap the page's link "Next page"
          Then BaconReader's browser shows the page "Next page" leads to
          When I tap "More options" in the toolbar
          And I tap "Open in Browser"
          Then Chrome shows the page "Next page" leads to
          When I go back to BaconReader
          And I tap "More options" in the toolbar
          And I tap "Share"
          Then the share sheet shows "Sharing link" with the address of the page "Next page" leads to
        """)]
    public async Task FixOpenInBrowserAndShareOpensAndSharesThePageBaconReadersBrowserShows(Screen screen)
    {
        // Given
        Reddit.HasALinkPostToAPageThatLinksToAnotherPage("Article", "e2e");
        Reddit.TheTestAccountIsLoggedIn();
        await Phone.BaconReader.OpenAsync();

        // When
        await Phone.BaconReader.Main.Posts.WaitUntilPostShownAsync("Article");
        await Phone.BaconReader.Main.Posts.ClickLinkIconAsync("Article");
        await Phone.BaconReader.Browser.WaitUntilLinkedPageShownAsync();

        // Then
        var linkedPage = await Phone.BaconReader.Browser.ReadAsync();
        Asserting.That(linkedPage).ShowsTheLinkedPage();

        // When
        await Phone.BaconReader.Browser.ClickMoreOptionsAsync();
        await Phone.BaconReader.Browser.MoreOptions.WaitUntilEntryShownAsync(new OverflowMenuEntry.OpenInBrowser());
        await Phone.BaconReader.Browser.MoreOptions.ClickAsync(new OverflowMenuEntry.OpenInBrowser());
        await Phone.Chrome.WaitUntilPageShownAsync();

        // Then
        // On the post's own page, as before. The phone's browser is Chrome.
        var linkedPageInChrome = await Phone.Chrome.ReadAsync();
        Asserting.That(linkedPageInChrome).ShowsThePage(Reddit.ThePageOf("Article"));

        // When
        await Phone.Chrome.GoBackToBaconReaderAsync();
        await Phone.BaconReader.Browser.WaitUntilLinkedPageShownAsync();
        await Phone.BaconReader.Browser.ClickMoreOptionsAsync();
        await Phone.BaconReader.Browser.MoreOptions.WaitUntilEntryShownAsync(new OverflowMenuEntry.Share());
        await Phone.BaconReader.Browser.MoreOptions.ClickAsync(new OverflowMenuEntry.Share());
        await Phone.ShareSheet.WaitUntilShownAsync();

        // Then
        // Android's share sheet shows the address it shares, not its subject.
        var linkedPageShared = await Phone.ShareSheet.ReadAsync();
        Asserting.That(linkedPageShared).SharesTheLinkTo(Reddit.ThePageOf("Article"));

        // When
        await Phone.GoBackAsync();
        await Phone.BaconReader.Browser.WaitUntilLinkedPageShownAsync();
        await Phone.BaconReader.Browser.ClickNextPageLinkAsync();
        await Phone.BaconReader.Browser.WaitUntilNextPageShownAsync();

        // Then
        var nextPage = await Phone.BaconReader.Browser.ReadAsync();
        Asserting.That(nextPage).ShowsTheNextPage();

        // When
        await Phone.BaconReader.Browser.ClickMoreOptionsAsync();
        await Phone.BaconReader.Browser.MoreOptions.WaitUntilEntryShownAsync(new OverflowMenuEntry.OpenInBrowser());
        await Phone.BaconReader.Browser.MoreOptions.ClickAsync(new OverflowMenuEntry.OpenInBrowser());
        await Phone.Chrome.WaitUntilPageShownAsync();

        // Then
        var nextPageInChrome = await Phone.Chrome.ReadAsync();
        Asserting.That(nextPageInChrome).ShowsThePage(Reddit.TheNextPageOf("Article"));

        // When
        await Phone.Chrome.GoBackToBaconReaderAsync();
        await Phone.BaconReader.Browser.WaitUntilNextPageShownAsync();
        await Phone.BaconReader.Browser.ClickMoreOptionsAsync();
        await Phone.BaconReader.Browser.MoreOptions.WaitUntilEntryShownAsync(new OverflowMenuEntry.Share());
        await Phone.BaconReader.Browser.MoreOptions.ClickAsync(new OverflowMenuEntry.Share());
        await Phone.ShareSheet.WaitUntilShownAsync();

        // Then
        var nextPageShared = await Phone.ShareSheet.ReadAsync();
        Asserting.That(nextPageShared).SharesTheLinkTo(Reddit.TheNextPageOf("Article"));
    }
}
