// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;
using BaconReader.E2E.Infrastructure.Reddit;
using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Scenarios.LoggedIn.Misc;

/// <summary>
/// "Christmas theme": a Santa hat on the toolbar's title, snow over the toolbar, and Santa's sleigh across the bottom of
/// the screen every two minutes, at Christmas, all year or never.
/// </summary>
public sealed class ChristmasThemeTests : BaseE2E
{
    [Theory, PlayOnPhone]
    [PatchedWithEveryPatch]
    [TestDescription("""
        @phone
        Scenario: Christmas theme shows a Santa hat, snow and Santa's sleigh when its setting says so
          Given Reddit has a post "Hello from r/e2e" in r/e2e
          And the phone's animations are on
          And BaconReader is patched with every patch
          And the test account is logged in
          And BaconReader is open
          When I open the left menu
          And I tap "Settings"
          And I tap "Patches"
          And I tap "Christmas theme" in the "Christmas theme" section
          Then "Christmas theme" offers "Off", "December 1 to January 6" and "All year"
          # The default depends on the day the test runs, so the rounds are "Off" and "All year".
          When I tap "Off"
          And I go back to the posts
          Then the main screen's toolbar shows no Santa hat and no snow
          When I open the left menu
          And I tap "Settings"
          And I tap "Patches"
          And I tap "Christmas theme" in the "Christmas theme" section
          And I tap "All year"
          And I go back to the posts
          Then the main screen's toolbar shows a Santa hat on "Front Page"
          And snow falls over the toolbar
          # At most two minutes after the last one.
          And Santa's sleigh crosses the bottom of the screen
          When I tap the post "Hello from r/e2e"
          Then the post's toolbar shows a Santa hat and snow
        """)]
    public async Task ChristmasThemeShowsASantaHatSnowAndSantasSleighWhenItsSettingSaysSo(Screen screen)
    {
        // Given
        Reddit.HasAPost("Hello from r/e2e", "e2e");
        await Phone.TurnAnimationsOnAsync();
        Reddit.TheTestAccountIsLoggedIn();
        await Phone.BaconReader.OpenAsync();

        // When
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.Patches());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.Patches());
        await Phone.BaconReader.PatchesSettings.WaitUntilShownAsync();
        await Phone.BaconReader.PatchesSettings.ScrollToAsync(new PatchSetting.ChristmasTheme(), new PatchesSection.ChristmasTheme());
        await Phone.BaconReader.PatchesSettings.ClickAsync(new PatchSetting.ChristmasTheme(), new PatchesSection.ChristmasTheme());
        await Phone.BaconReader.PatchesSettings.WaitUntilChoiceShownAsync(new ChristmasThemeChoice.AllYear());

        // Then
        var choices = await Phone.BaconReader.PatchesSettings.ReadChristmasThemeChoicesAsync();
        Asserting.That(choices)
            .Offers(new ChristmasThemeChoice.Off(), new ChristmasThemeChoice.AtChristmas(), new ChristmasThemeChoice.AllYear());

        // When
        // The default depends on the day the test runs, so the rounds are "Off" and "All year".
        await Phone.BaconReader.PatchesSettings.SelectAsync(new ChristmasThemeChoice.Off());
        await Phone.BaconReader.PatchesSettings.WaitUntilChristmasThemeChoicesClosedAsync();
        await Phone.BaconReader.GoBackToThePostsAsync();

        // Then
        var off = await Phone.BaconReader.Main.Toolbar.ReadChristmasThemeAsync();
        Asserting.That(off).ShowsNoSantaHatAndNoSnow();

        // When
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.Patches());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.Patches());
        await Phone.BaconReader.PatchesSettings.WaitUntilShownAsync();
        await Phone.BaconReader.PatchesSettings.ScrollToAsync(new PatchSetting.ChristmasTheme(), new PatchesSection.ChristmasTheme());
        await Phone.BaconReader.PatchesSettings.ClickAsync(new PatchSetting.ChristmasTheme(), new PatchesSection.ChristmasTheme());
        await Phone.BaconReader.PatchesSettings.WaitUntilChoiceShownAsync(new ChristmasThemeChoice.AllYear());
        await Phone.BaconReader.PatchesSettings.SelectAsync(new ChristmasThemeChoice.AllYear());
        await Phone.BaconReader.PatchesSettings.WaitUntilChristmasThemeChoicesClosedAsync();
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.WaitUntilSleighShownAsync();

        // Then
        // At most two minutes after the last one.
        var sleigh = await Phone.BaconReader.Main.ReadSleighAsync();
        var toolbar = await Phone.BaconReader.Main.Toolbar.ReadChristmasThemeAsync();
        Asserting.That(toolbar)
            .ShowsASantaHatOn(new Feed.FrontPage())
            .ShowsSnowFalling();
        Asserting.That(sleigh).CrossesTheScreen();

        // When
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Hello from r/e2e");
        await Phone.BaconReader.Detail.WaitUntilShownAsync();

        // Then
        var post = await Phone.BaconReader.Detail.ReadChristmasThemeAsync();
        Asserting.That(post).ShowsASantaHatAndSnow();
    }
}
