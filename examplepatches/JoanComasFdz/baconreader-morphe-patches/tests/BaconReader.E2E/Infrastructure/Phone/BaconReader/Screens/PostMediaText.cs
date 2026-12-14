// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Drawing;
using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>
/// The text of an image, GIF or video post under its media, in the media viewer and in the Slide Show View: short, ending
/// with "...see more", until a tap shows it whole. "Embed comment images" shows its images under it, and puts it with
/// them in a scroll that takes a part of the height (<c>baconreader_patches_post_media_text</c>), the media keeping the
/// rest. The screens are pagers that have the posts before and after ready, to each side of the screen: their views are
/// left out.
/// </summary>
public sealed class PostMediaText(AndroidDriver driver)
{
    private const string Media = "viewFlipper";
    private const string Text = "selfText";
    private const string Area = "baconreader_patches_post_media_text";
    private const string SeeMore = "...see more";

    /// <summary>Waits until the post shows its text under its media, with an image of the text loaded.</summary>
    public Task WaitUntilImageShownAsync() =>
        Waiting.UntilAsync(
            () =>
            {
                var screen = ScreenSnapshot.Take(driver);
                return OnThisPost(screen, Text) is not null && Images(screen).Count > 0;
            },
            TimeSpan.FromSeconds(15),
            "The post's text under its media, with its image");

    /// <summary>Taps the post's text, which shows it whole ("...see more") or short again.</summary>
    public Task ClickTextAsync() =>
        OnScreen.PressAtAsync(driver, () => (OnThisPost(ScreenSnapshot.Take(driver), Text) ?? throw new InvalidOperationException("The post shows no text under its media.")).Center);

    /// <summary>Waits until the post's text shows whole: it no longer ends with "...see more".</summary>
    public Task WaitUntilExpandedAsync() =>
        Waiting.UntilAsync(
            () => OnThisPost(ScreenSnapshot.Take(driver), Text) is { } text && !text.Text.TrimEnd().EndsWith(SeeMore, StringComparison.Ordinal),
            TimeSpan.FromSeconds(10),
            "The post's text showing whole");

    /// <summary>Scrolls the post's text and its images down, under the media, until they can't scroll further.</summary>
    public Task ScrollToItsEndAsync() =>
        OnScreen.ActAsync(driver, Locate.AppId(Area), _ =>
        {
            for (var swipes = 0; ; swipes++)
            {
                if (swipes == 10)
                {
                    throw new InvalidOperationException("The post's text could still scroll after 10 swipes.");
                }

                var area = driver.FindElements(Locate.AppId(Area)).First(view => view.Displayed && view.Location.X >= 0 && view.Location.X < 100);
                if (OnScreen.ScrollGesture(driver, area, "down", 0.75) is false)
                {
                    return;
                }
            }
        });

    /// <summary>
    /// What the post's text shows (null when it is scrolled off its part of the screen), how many images under it, and
    /// where the post's media and the part of the screen the text and its images take are, in pixels.
    /// </summary>
    public Task<PostMediaTextSnapshot> ReadAsync() =>
        OnScreen.ReadAsync(driver, () =>
        {
            var screen = ScreenSnapshot.Take(driver);
            var text = OnThisPost(screen, Text);
            var media = OnThisPost(screen, Media) ?? throw new InvalidOperationException("The post shows no media.");
            var area = OnThisPost(screen, Area) ?? throw new InvalidOperationException("The post's text shows in no scroll of its own.");
            return new PostMediaTextSnapshot(text?.Text.Trim(), Images(screen).Count, media.Bounds, area.Bounds);
        });

    /// <summary>
    /// Whether the first image of the post's text is drawn across the text's width, to the right edge of its view: a tall
    /// image shrunk to the view's height leaves its right part empty. The view is as wide either way, so this reads a
    /// screenshot (E2E-TEST-CODE-RULES.md, rule d).
    /// </summary>
    public Task<ImageDrawingSnapshot> ReadImageDrawingAsync() =>
        OnScreen.ReadAsync(driver, () =>
        {
            var screen = ScreenSnapshot.Take(driver);
            var text = OnThisPost(screen, Text) ?? throw new InvalidOperationException("The post shows no text under its media.");
            var image = Images(screen).FirstOrDefault() ?? throw new InvalidOperationException("The post's text shows no image.");
            return ImageDrawing.Read(driver, image.Bounds, text.Bounds);
        });

    private static IReadOnlyList<ScreenNode> Images(ScreenSnapshot screen) =>
        [.. screen.WithAppId(Screens.Media.Image).Where(image => Screens.Media.Loaded(image) && OnThisPost(image))];

    private static ScreenNode? OnThisPost(ScreenSnapshot screen, string id) => screen.WithAppId(id).FirstOrDefault(view => view.Displayed && OnThisPost(view));

    private static bool OnThisPost(ScreenNode view) => view.Bounds.Left >= 0 && view.Bounds.Left < 100;
}

/// <summary>
/// What an image, GIF or video post's text under its media shows: its text (null when it is scrolled off its part of the
/// screen), how many images under it, and where the post's media and the part of the screen its text and images take
/// are, in pixels.
/// </summary>
public sealed record PostMediaTextSnapshot(string? Text, int Images, Rectangle Media, Rectangle TextArea);
