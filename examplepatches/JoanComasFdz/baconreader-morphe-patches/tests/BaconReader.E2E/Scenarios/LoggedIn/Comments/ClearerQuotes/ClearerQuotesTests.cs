// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;
using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Scenarios.LoggedIn.Comments;

/// <summary>
/// "Clearer quotes": a quote's line is thicker and set apart from its text, in a color picked from circles, the theme's
/// color of user names by default, in every theme.
/// </summary>
public sealed class ClearerQuotesTests : BaseE2E
{
    private const string Quote = "In dark mode this quote blends in with the text";

    [Theory, PlayOnPhone]
    [PatchedWithEveryPatch]
    [TestDescription("""
        @phone
        Scenario: Clearer quotes sets a quote apart with a thicker line in a color picked from circles, in every theme
          Given Reddit has a post "Quotes" in r/e2e
          And the post "Quotes" has a comment "Before the quote", then the quote "In dark mode this quote blends in with the text", then "After the quote"
          And the post "Quotes" has a comment with the quote "Outer quote" holding the quote "Inner quote"
          And Reddit has a post "Quoted post" in r/e2e with the text "Before the quote" and the quote "A quote in a post"
          And BaconReader is patched with every patch
          And the test account is logged in
          And BaconReader is open
          When I tap the post "Quotes"
          # The theme is "Light", BaconReader's default, and the line the theme's color of user names.
          Then the comment "Before the quote" shows "Before the quote", "In dark mode this quote blends in with the text" and "After the quote"
          # Read from a screenshot of the comment's text: the line's color is left to the GIF.
          And a line runs down the left of "In dark mode this quote blends in with the text"
          And the text of "In dark mode this quote blends in with the text" starts clear of its line
          And no line runs down the left of "Before the quote" or "After the quote"
          When I scroll to the comment "Outer quote"
          Then the comment "Outer quote" shows "Outer quote" and "Inner quote"
          # A quote inside a quote gets a line of its own, after the outer one.
          And two lines run down the left of "Inner quote"
          And the text of "Inner quote" starts clear of its second line
          When I go back to the posts
          And I tap the post "Quoted post"
          Then the post's text shows "Before the quote" and "A quote in a post"
          And a line runs down the left of "A quote in a post"
          And the text of "A quote in a post" starts clear of its line
          When I go back to the posts
          And I open the left menu
          And I tap "Settings"
          And I tap "Patches"
          Then "Quote line color" shows "Theme: user names"
          When I tap "Quote line color"
          # The theme's colors first, then Account colors' colors.
          Then "Quote line color" offers "Theme: user names", "Theme: upvotes", "Theme: downvotes", "Theme: text", "Red", "Pink", "Purple", "Indigo", "Blue", "Cyan", "Teal", "Green", "Lime", "Yellow", "Orange" and "Brown"
          And the circle "Theme: user names" is outlined
          When I tap "Theme: text"
          Then "Quote line color" shows "Theme: text"
          When I go back to the posts
          And I tap the post "Quotes"
          # The line takes the color of the quote's own text.
          Then a line runs down the left of "In dark mode this quote blends in with the text"
          And the text of "In dark mode this quote blends in with the text" starts clear of its line
          When I go back to the posts
          And I open the left menu
          And I tap "Settings"
          And I tap "Patches"
          And I tap "Quote line color"
          Then the circle "Theme: text" is outlined
          When I tap "Teal"
          Then "Quote line color" shows "Teal"
          When I go back to the posts
          And I tap the post "Quotes"
          Then a line runs down the left of "In dark mode this quote blends in with the text"
          And the text of "In dark mode this quote blends in with the text" starts clear of its line
          When I go back to the posts
          And I open the left menu
          And I tap "Settings"
          And I tap "Appearance"
          And I tap "Theme"
          And I select "Dark"
          # Picking a theme opens BaconReader's settings again, at their first page.
          And I go back to the posts
          And I tap the post "Quotes"
          Then a line runs down the left of "In dark mode this quote blends in with the text"
          And the text of "In dark mode this quote blends in with the text" starts clear of its line
          When I go back to the posts
          And I open the left menu
          And I tap "Settings"
          And I tap "Appearance"
          And I tap "Theme"
          And I select "Black"
          And I go back to the posts
          And I tap the post "Quotes"
          Then a line runs down the left of "In dark mode this quote blends in with the text"
          And the text of "In dark mode this quote blends in with the text" starts clear of its line
        """)]
    public async Task ClearerQuotesSetsAQuoteApartWithAThickerLineInAColorPickedFromCirclesInEveryTheme(Screen screen)
    {
        // Given
        Reddit.HasAPost("Quotes", "e2e");
        Reddit.ThePost("Quotes").HasACommentThenTheQuoteThen("Before the quote", Quote, "After the quote");
        Reddit.ThePost("Quotes").HasACommentWithTheQuoteHoldingTheQuote("Outer quote", "Inner quote");
        Reddit.HasAPostWithTheTextAndTheQuote("Quoted post", "e2e", "Before the quote", "A quote in a post");
        Reddit.TheTestAccountIsLoggedIn();
        await Phone.BaconReader.OpenAsync();

        // When
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Quotes");
        await Phone.BaconReader.Detail.WaitUntilShownAsync();
        await Phone.BaconReader.Detail.Comments.WaitUntilCommentStartingWithShownAsync("Before the quote");

        // Then
        // The theme is "Light", BaconReader's default, and the line the theme's color of user names.
        var comment = await Phone.BaconReader.Detail.Comments.ReadAsync("Before the quote");
        // Read from a screenshot of the comment's text: the line's color is left to the GIF.
        var lines = await Phone.BaconReader.Detail.Comments.ReadQuoteLinesAsync("Before the quote");
        Asserting.That(comment).ShowsTheParagraphs("Before the quote", Quote, "After the quote");
        Asserting.That(lines)
            .ShowsALineDownTheLeftOf(Quote)
            .ShowsTheTextClearOfItsLine(Quote)
            .ShowsNoLineDownTheLeftOf("Before the quote", "After the quote");

        // When
        await Phone.BaconReader.Detail.Comments.ScrollToCommentAsync("Outer quote");

        // Then
        var nested = await Phone.BaconReader.Detail.Comments.ReadAsync("Outer quote");
        // A quote inside a quote gets a line of its own, after the outer one.
        var nestedLines = await Phone.BaconReader.Detail.Comments.ReadQuoteLinesAsync("Outer quote");
        Asserting.That(nested).ShowsTheParagraphs("Outer quote", "Inner quote");
        Asserting.That(nestedLines)
            .ShowsTwoLinesDownTheLeftOf("Inner quote")
            .ShowsTheTextClearOfItsSecondLine("Inner quote");

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Quoted post");
        await Phone.BaconReader.Detail.WaitUntilShownAsync();
        await Phone.BaconReader.Detail.PostText.WaitUntilTextShownAsync("A quote in a post");

        // Then
        var post = await Phone.BaconReader.Detail.PostText.ReadAsync();
        var postLines = await Phone.BaconReader.Detail.PostText.ReadQuoteLinesAsync();
        Asserting.That(post).ShowsTheParagraphs("Before the quote", "A quote in a post");
        Asserting.That(postLines)
            .ShowsALineDownTheLeftOf("A quote in a post")
            .ShowsTheTextClearOfItsLine("A quote in a post");

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.Patches());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.Patches());
        await Phone.BaconReader.PatchesSettings.WaitUntilShownAsync();
        await Phone.BaconReader.PatchesSettings.ScrollToRowAsync(new PatchSetting.QuoteLineColor());

        // Then
        var byDefault = await Phone.BaconReader.PatchesSettings.ReadQuoteLineColorAsync();
        Asserting.That(byDefault).Shows(new QuoteLineColorChoice.ThemeUserNames());

        // When
        await Phone.BaconReader.PatchesSettings.ClickAsync(new PatchSetting.QuoteLineColor());
        await Phone.BaconReader.QuoteLineColorPicker.WaitUntilShownAsync();

        // Then
        // The theme's colors first, then Account colors' colors.
        var picker = await Phone.BaconReader.QuoteLineColorPicker.ReadAsync();
        Asserting.That(picker).Offers(
            "Quote line color",
            new QuoteLineColorChoice.ThemeUserNames(),
            new QuoteLineColorChoice.ThemeUpvotes(),
            new QuoteLineColorChoice.ThemeDownvotes(),
            new QuoteLineColorChoice.ThemeText(),
            new QuoteLineColorChoice.Red(),
            new QuoteLineColorChoice.Pink(),
            new QuoteLineColorChoice.Purple(),
            new QuoteLineColorChoice.Indigo(),
            new QuoteLineColorChoice.Blue(),
            new QuoteLineColorChoice.Cyan(),
            new QuoteLineColorChoice.Teal(),
            new QuoteLineColorChoice.Green(),
            new QuoteLineColorChoice.Lime(),
            new QuoteLineColorChoice.Yellow(),
            new QuoteLineColorChoice.Orange(),
            new QuoteLineColorChoice.Brown());
        Asserting.That(picker).ShowsOutlined(new QuoteLineColorChoice.ThemeUserNames());

        // When
        await Phone.BaconReader.QuoteLineColorPicker.ClickAsync(new QuoteLineColorChoice.ThemeText());
        await Phone.BaconReader.QuoteLineColorPicker.WaitUntilClosedAsync();

        // Then
        var text = await Phone.BaconReader.PatchesSettings.ReadQuoteLineColorAsync();
        Asserting.That(text).Shows(new QuoteLineColorChoice.ThemeText());

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Quotes");
        await Phone.BaconReader.Detail.WaitUntilShownAsync();
        await Phone.BaconReader.Detail.Comments.WaitUntilCommentStartingWithShownAsync("Before the quote");

        // Then
        // The line takes the color of the quote's own text.
        var textLines = await Phone.BaconReader.Detail.Comments.ReadQuoteLinesAsync("Before the quote");
        Asserting.That(textLines)
            .ShowsALineDownTheLeftOf(Quote)
            .ShowsTheTextClearOfItsLine(Quote);

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.Patches());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.Patches());
        await Phone.BaconReader.PatchesSettings.WaitUntilShownAsync();
        await Phone.BaconReader.PatchesSettings.ScrollToRowAsync(new PatchSetting.QuoteLineColor());
        await Phone.BaconReader.PatchesSettings.ClickAsync(new PatchSetting.QuoteLineColor());
        await Phone.BaconReader.QuoteLineColorPicker.WaitUntilShownAsync();

        // Then
        var textPicked = await Phone.BaconReader.QuoteLineColorPicker.ReadAsync();
        Asserting.That(textPicked).ShowsOutlined(new QuoteLineColorChoice.ThemeText());

        // When
        await Phone.BaconReader.QuoteLineColorPicker.ClickAsync(new QuoteLineColorChoice.Teal());
        await Phone.BaconReader.QuoteLineColorPicker.WaitUntilClosedAsync();

        // Then
        var teal = await Phone.BaconReader.PatchesSettings.ReadQuoteLineColorAsync();
        Asserting.That(teal).Shows(new QuoteLineColorChoice.Teal());

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Quotes");
        await Phone.BaconReader.Detail.WaitUntilShownAsync();
        await Phone.BaconReader.Detail.Comments.WaitUntilCommentStartingWithShownAsync("Before the quote");

        // Then
        var tealLines = await Phone.BaconReader.Detail.Comments.ReadQuoteLinesAsync("Before the quote");
        Asserting.That(tealLines)
            .ShowsALineDownTheLeftOf(Quote)
            .ShowsTheTextClearOfItsLine(Quote);

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.Appearance());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.Appearance());
        await Phone.BaconReader.Settings.WaitUntilSectionShownAsync(new SettingsSection.Appearance());
        await Phone.BaconReader.Settings.ClickAsync(new BaconReaderSetting.Theme());
        await Phone.BaconReader.Settings.WaitUntilChoiceShownAsync(new Theme.Dark());
        await Phone.BaconReader.Settings.SelectAsync(new Theme.Dark());
        // Picking a theme opens BaconReader's settings again, at their first page.
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Quotes");
        await Phone.BaconReader.Detail.WaitUntilShownAsync();
        await Phone.BaconReader.Detail.Comments.WaitUntilCommentStartingWithShownAsync("Before the quote");

        // Then
        var dark = await Phone.BaconReader.Detail.Comments.ReadQuoteLinesAsync("Before the quote");
        Asserting.That(dark)
            .ShowsALineDownTheLeftOf(Quote)
            .ShowsTheTextClearOfItsLine(Quote);

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.Appearance());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.Appearance());
        await Phone.BaconReader.Settings.WaitUntilSectionShownAsync(new SettingsSection.Appearance());
        await Phone.BaconReader.Settings.ClickAsync(new BaconReaderSetting.Theme());
        await Phone.BaconReader.Settings.WaitUntilChoiceShownAsync(new Theme.Black());
        await Phone.BaconReader.Settings.SelectAsync(new Theme.Black());
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Quotes");
        await Phone.BaconReader.Detail.WaitUntilShownAsync();
        await Phone.BaconReader.Detail.Comments.WaitUntilCommentStartingWithShownAsync("Before the quote");

        // Then
        var black = await Phone.BaconReader.Detail.Comments.ReadQuoteLinesAsync("Before the quote");
        Asserting.That(black)
            .ShowsALineDownTheLeftOf(Quote)
            .ShowsTheTextClearOfItsLine(Quote);
    }
}
