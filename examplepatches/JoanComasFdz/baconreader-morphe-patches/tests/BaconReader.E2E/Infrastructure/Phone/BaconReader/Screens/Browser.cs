// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Collections.Immutable;
using System.Diagnostics;
using OpenQA.Selenium;
using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>
/// BaconReader's own browser (BrowserActivity), which a link to a wiki and "Subreddit wikis"' "View Wiki" and "WIKI"
/// open: a web page under a toolbar of icons, named by their descriptions ("Share", "Refresh", "Open in Browser"), and
/// "More options" when they don't all fit. The fake Reddit answers wiki pages with plain pages of its own, whose texts
/// and links the screen's tree shows.
/// </summary>
public sealed class Browser(AndroidDriver driver)
{
    private static readonly By WebPage = Locate.AnyWebPage();
    private static readonly By MoreOptionsButton = Locate.Description("More options");
    // The toolbar's icons, named by their descriptions.
    private static readonly By ToolbarIcons = Locate.Described();
    // How long Reddit's "View in Reddit App" bar may show over a wiki that has just loaded, before the patch closes it.
    private static readonly TimeSpan AppBarClosing = TimeSpan.FromSeconds(5);

    /// <summary>The menu of the toolbar's "More options".</summary>
    public OverflowMenu MoreOptions { get; } = new(driver);

    /// <summary>The find bar "Find in page" opens under the toolbar.</summary>
    public BrowserFindBar FindBar { get; } = new(driver);

    /// <summary>
    /// Waits until the browser shows the wiki page <paramref name="page"/>, its name as its heading, and Reddit's
    /// "View in Reddit App" bar has had the time to show and be closed: until it's gone, at most a few seconds.
    /// </summary>
    public async Task WaitUntilWikiPageShownAsync(string page)
    {
        await Waiting.UntilAsync(() => Texts().Contains(page), TimeSpan.FromSeconds(15), $"BaconReader's browser showing the wiki page \"{page}\"");
        var since = Stopwatch.StartNew();
        while (since.Elapsed < AppBarClosing && Texts().Contains(FakeReddit.World.Wiki.AppBarText))
        {
            await Task.Delay(250);
        }
    }

    /// <summary>Waits until the browser shows the page whose heading is <paramref name="heading"/>.</summary>
    public Task WaitUntilPageShownAsync(string heading) =>
        Waiting.UntilAsync(() => Texts().Contains(heading), TimeSpan.FromSeconds(15), $"BaconReader's browser showing \"{heading}\"");

    /// <summary>
    /// Waits until the browser shows the page a link post to a page that links to another page links to, by its
    /// heading.
    /// </summary>
    public Task WaitUntilLinkedPageShownAsync() => WaitUntilPageShownAsync(FakeReddit.World.PostBuilder.LinkedPageHeading);

    /// <summary>Waits until the browser shows the page the link "Next page" leads to, by its heading.</summary>
    public Task WaitUntilNextPageShownAsync() => WaitUntilPageShownAsync(FakeReddit.World.PostBuilder.NextPageHeading);

    /// <summary>Taps the link "Next page" of the page a link post to a page that links to another page links to.</summary>
    public Task ClickNextPageLinkAsync() => ClickLinkAsync(FakeReddit.World.PostBuilder.NextPageLinkText);

    /// <summary>Taps the page's link "<paramref name="text"/>".</summary>
    public Task ClickLinkAsync(string text) =>
        OnScreen.PressAsync(driver, () => driver.FindElement(WebPage).FindElement(Locate.Text(text)));

    /// <summary>Taps "More options" in the toolbar, which opens its menu.</summary>
    public Task ClickMoreOptionsAsync() => OnScreen.PressAsync(driver, MoreOptionsButton);

    /// <summary>Taps the toolbar's icon "Open in Browser", which opens the page in the phone's browser.</summary>
    public Task ClickOpenInBrowserAsync() => OnScreen.PressAsync(driver, Locate.Description("Open in Browser"));

    /// <summary>What the browser shows: its page's texts, top to bottom.</summary>
    public Task<BrowserSnapshot> ReadAsync() => OnScreen.ReadAsync(driver, () => new BrowserSnapshot([.. Texts()]));

    /// <summary>What the toolbar offers: its icons, by their descriptions, and whether it has "More options".</summary>
    public Task<BrowserToolbarSnapshot> ReadToolbarAsync() =>
        OnScreen.ReadAsync(driver, () =>
        {
            var toolbar = driver.FindElement(Locate.AppId("toolbar"));
            var icons = toolbar.FindElements(ToolbarIcons).Select(icon => icon.GetAttribute("content-desc") ?? "").Where(shown => shown.Length > 0).ToImmutableArray();
            return new BrowserToolbarSnapshot(icons.Remove("More options"), icons.Contains("More options"));
        });

    private IReadOnlyList<string> Texts() =>
        driver.FindElements(WebPage).FirstOrDefault(page => page.Displayed)?.FindElements(Locate.AnyText())
            .Where(text => text.Displayed).OrderBy(text => text.Location.Y).Select(text => text.Text.Trim()).Distinct().ToList() ?? [];
}

/// <summary>What BaconReader's browser shows: its page's texts, top to bottom, none when it shows no page.</summary>
public sealed record BrowserSnapshot(ImmutableArray<string> Texts);

/// <summary>What the browser's toolbar offers: its icons, by their descriptions, and whether it has "More options".</summary>
public sealed record BrowserToolbarSnapshot(ImmutableArray<string> Icons, bool HasMoreOptions);

/// <summary>
/// The find bar "Find in page" opens under the browser's toolbar: its field, the count of matches ("1/3", the current
/// one of all) and its buttons, named by their descriptions. The patch names the field and the count
/// <c>baconreader_patches_wiki_find_field</c> and <c>baconreader_patches_wiki_find_count</c>. It finds a moment after
/// the field changes.
/// </summary>
public sealed class BrowserFindBar(AndroidDriver driver)
{
    private static readonly By Field = Locate.AppId("baconreader_patches_wiki_find_field");
    private static readonly By Count = Locate.AppId("baconreader_patches_wiki_find_count");
    // How long the count has to stay the same to be the search's: the patch finds 0.3 s after the field changes.
    private static readonly TimeSpan Settled = TimeSpan.FromSeconds(1);

    /// <summary>Waits until the find bar shows its field.</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Field, TimeSpan.FromSeconds(10), "The find bar's field, \"Find in page\"");

    /// <summary>Types <paramref name="text"/> in the field, instead of what it held.</summary>
    public Task TypeAsync(string text) =>
        OnScreen.ActAsync(driver, Field, field =>
        {
            field.Clear();
            field.SendKeys(text);
        });

    /// <summary>Taps "Next match", which moves to the next match.</summary>
    public Task ClickNextMatchAsync() => OnScreen.PressAsync(driver, Locate.Description("Next match"));

    /// <summary>Taps "Previous match", which moves to the match before.</summary>
    public Task ClickPreviousMatchAsync() => OnScreen.PressAsync(driver, Locate.Description("Previous match"));

    /// <summary>Taps "Close search", which closes the find bar.</summary>
    public Task ClickCloseSearchAsync() => OnScreen.PressAsync(driver, Locate.Description("Close search"));

    /// <summary>Waits until the find is done: the count shows and stays the same for a second.</summary>
    public Task WaitUntilFoundAsync()
    {
        string? last = null;
        var since = Stopwatch.StartNew();
        return Waiting.UntilAsync(
            () =>
            {
                var count = driver.FindElements(Count).FirstOrDefault()?.Text ?? "";
                if (count != last || count.Length == 0)
                {
                    last = count;
                    since.Restart();
                    return false;
                }

                return since.Elapsed >= Settled;
            },
            TimeSpan.FromSeconds(15),
            "Find in page finishing");
    }

    /// <summary>Waits until the keyboard is up for the field, as the find bar brings it up when it opens.</summary>
    public Task WaitUntilKeyboardShownAsync() =>
        Waiting.UntilAsync(driver.IsKeyboardShown, TimeSpan.FromSeconds(10), "The keyboard, for the find bar's field");

    /// <summary>Waits until the find bar is closed.</summary>
    public Task WaitUntilClosedAsync() =>
        Waiting.UntilAsync(() => !driver.FindElements(Field).Any(field => field.Displayed), TimeSpan.FromSeconds(10), "The find bar closing");

    /// <summary>What the find bar shows: whether it shows, and its count of matches ("" when it shows none).</summary>
    public Task<BrowserFindBarSnapshot> ReadAsync() =>
        OnScreen.ReadAsync(driver, () => new BrowserFindBarSnapshot(
            driver.FindElements(Field).Any(field => field.Displayed),
            driver.FindElements(Count).FirstOrDefault(count => count.Displayed)?.Text.Trim() ?? ""));
}

/// <summary>What the browser's find bar shows: whether it shows, and its count of matches ("1/3").</summary>
public sealed record BrowserFindBarSnapshot(bool Shown, string Count);
