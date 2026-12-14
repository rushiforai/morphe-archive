// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Drawing;
using OpenQA.Selenium;
using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>
/// A subreddit's sidebar (SidebarActivity), which "View Sidebar" opens: its subscribe buttons, then "MODERATORS" and
/// "MULTIREDDITS", and the row "Subreddit wikis" adds under them, "WIKI", once the subreddit has loaded.
/// </summary>
public sealed class Sidebar(AndroidDriver driver)
{
    private static readonly By Moderators = Locate.AppId("moderators");
    // A button the patch makes in code, under "MODERATORS", found by its text.
    private static readonly By Wiki = Locate.ButtonWithText("WIKI");

    /// <summary>Waits until the sidebar shows its subreddit: "MODERATORS" shows once it has loaded.</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Moderators, TimeSpan.FromSeconds(15), "The sidebar's \"MODERATORS\"");

    /// <summary>Taps "WIKI", which opens the subreddit's wiki in BaconReader's browser.</summary>
    public Task ClickWikiAsync() => OnScreen.PressAsync(driver, Wiki);

    /// <summary>Where "MODERATORS" and "WIKI" are on the screen; null for "WIKI" when it doesn't show.</summary>
    public Task<SidebarLayoutSnapshot> ReadLayoutAsync() =>
        OnScreen.ReadAsync(driver, () => new SidebarLayoutSnapshot(
            Bounds(driver.FindElement(Moderators)),
            driver.FindElements(Wiki).Where(wiki => wiki.Displayed).Select(Bounds).Cast<Rectangle?>().FirstOrDefault()));

    private static Rectangle Bounds(IWebElement element) => new(element.Location, element.Size);
}

/// <summary>Where the sidebar's "MODERATORS" and "WIKI" are on the screen, in pixels; null for "WIKI" when it doesn't show.</summary>
public sealed record SidebarLayoutSnapshot(Rectangle Moderators, Rectangle? Wiki);
