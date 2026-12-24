// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Drawing;
using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>
/// What "Christmas theme" draws over a screen: a Santa hat on the first letter of the toolbar's title, snow over the
/// toolbar, and Santa's sleigh along the bottom. None of it is a view, so whether it is drawn is read from screenshots
/// (E2E-TEST-CODE-RULES.md, rule d).
/// </summary>
internal static class ChristmasDrawing
{
    private const string ToolbarView = "toolbar";
    private const string TitleView = "toolbarTitle";
    private const string ContentView = "android:id/content";

    // BaconReader's toolbar is 56 dp high: the screen's pixels in a dp.
    private const float ToolbarHeight = 56;

    // The hat covers most of its spot; a flake or two that fall through it don't.
    private const double HatShare = 0.6;

    // A flake is 5 to 90 pixels on the Pixel 6 Pro: with none, nothing at all is drawn where the spot is.
    private const int FewestSnowPixels = 20;

    // The sleigh and its reindeer have thousands of pixels: this many are more than its first tip, coming in.
    private const int FewestSleighPixels = 500;

    /// <summary>
    /// Whether the toolbar on the screen shows the hat and the snow, from two screenshots one after the other: snow that
    /// falls is elsewhere in the second one.
    /// </summary>
    public static Task<ChristmasToolbarSnapshot> ReadToolbarAsync(AndroidDriver driver) =>
        OnScreen.ReadAsync(driver, () =>
        {
            var screen = ScreenSnapshot.Take(driver);
            var toolbar = screen.WithAppId(ToolbarView).First(shown => shown.Displayed).Bounds;
            var title = screen.WithAppId(TitleView).First(shown => shown.Displayed);
            var dp = toolbar.Height / ToolbarHeight;
            // Above the title's first letter, where the toolbar shows nothing of its own.
            var hat = new Rectangle(title.Bounds.Left - (int)(3 * dp), toolbar.Top + (int)(9 * dp), (int)(9 * dp), (int)(10 * dp));
            // Along the toolbar's bottom, under its title and its buttons.
            var snow = new Rectangle(toolbar.Left, toolbar.Bottom - (int)(13 * dp), toolbar.Width, (int)(12 * dp));
            var first = driver.GetScreenshot().AsByteArray;
            var second = driver.GetScreenshot().AsByteArray;
            var hatPixels = Screenshots.Drawn(first, hat, toolbar);
            var before = Screenshots.Drawn(first, snow, toolbar);
            var after = Screenshots.Drawn(second, snow, toolbar);
            return new ChristmasToolbarSnapshot(
                title.Text.Trim(),
                Hat: hatPixels.Count > HatShare * hatPixels.Pixels.Length,
                Snow: before.Count >= FewestSnowPixels || after.Count >= FewestSnowPixels,
                SnowMoves: !before.Pixels.SequenceEqual(after.Pixels));
        });

    /// <summary>Waits up to <paramref name="timeout"/> until the sleigh comes in along the bottom of the screen.</summary>
    public static async Task WaitUntilSleighShownAsync(AndroidDriver driver, TimeSpan timeout)
    {
        var path = await Task.Run(() => SleighPath(driver));
        await Waiting.UntilAsync(() => ReadSleigh(driver, path) is not null, timeout, "Santa's sleigh crossing the bottom of the screen");
    }

    /// <summary>Whether the sleigh shows along the bottom of the screen, further right in the second of two screenshots.</summary>
    public static Task<SleighSnapshot> ReadSleighAsync(AndroidDriver driver) =>
        OnScreen.ReadAsync(driver, () =>
        {
            var path = SleighPath(driver);
            var first = ReadSleigh(driver, path);
            var second = ReadSleigh(driver, path);
            return new SleighSnapshot(Shown: first is not null, MovesRight: second > first);
        });

    // Where the sleigh crosses: a strip over the content's bottom, where the posts of a short feed don't reach.
    private static Rectangle SleighPath(AndroidDriver driver)
    {
        var screen = ScreenSnapshot.Take(driver);
        var dp = screen.WithAppId(ToolbarView).First(shown => shown.Displayed).Bounds.Height / ToolbarHeight;
        var content = screen.Root.Descendants().First(view => view.ResourceId == ContentView).Bounds;
        return new Rectangle(content.Left, content.Bottom - (int)(60 * dp), content.Width, (int)(48 * dp));
    }

    // The middle of what is drawn in the sleigh's path, from its left, or null when nothing is.
    private static double? ReadSleigh(AndroidDriver driver, Rectangle path)
    {
        var drawn = Screenshots.Drawn(driver.GetScreenshot().AsByteArray, path, path);
        return drawn.Count < FewestSleighPixels
            ? null
            : Enumerable.Range(0, drawn.Pixels.Length).Where(pixel => drawn.Pixels[pixel]).Average(pixel => pixel % drawn.Width);
    }
}

/// <summary>What "Christmas theme" shows on a toolbar titled <paramref name="Title"/>: a hat, snow, and whether the snow moves.</summary>
public sealed record ChristmasToolbarSnapshot(string Title, bool Hat, bool Snow, bool SnowMoves);

/// <summary>Whether Santa's sleigh shows along the bottom of the screen, and whether it moves to the right.</summary>
public sealed record SleighSnapshot(bool Shown, bool MovesRight);
