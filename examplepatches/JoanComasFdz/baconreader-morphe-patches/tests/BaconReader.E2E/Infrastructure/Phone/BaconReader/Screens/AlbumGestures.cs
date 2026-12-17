// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Drawing;
using OpenQA.Selenium.Appium.Android;
using OpenQA.Selenium.Interactions;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>
/// The gestures on an album's image or video, a Reddit gallery's or an Imgur album's ("Swipe through albums"), and on the
/// full-screen viewer's image ("Embed comment images"): a quick swipe across it, from near one side to near the other, a
/// pinch that zooms in on it, a slow one whose first finger rests before the second lands, and a long press. Each goes
/// through <see cref="OnScreen"/>, so the recording draws a ring following each finger.
/// </summary>
internal static class AlbumGestures
{
    /// <summary>
    /// Swipes across <paramref name="media"/>, a little above its middle, where the arrows are: toward its left side
    /// (<paramref name="toTheLeft"/>), which goes to the next image, or toward its right, which goes to the one before.
    /// Android's own swipe (<see cref="OnScreen.InputSwipe"/>): Appium's reach the phone too slowly to be a fling.
    /// </summary>
    public static void Swipe(AndroidDriver driver, Rectangle media, bool toTheLeft)
    {
        var y = media.Top + (media.Height * 2 / 5);
        var near = media.Left + (media.Width / 6);
        var far = media.Right - (media.Width / 6);
        var (from, to) = toTheLeft ? (far, near) : (near, far);
        OnScreen.InputSwipe(driver, new Point(from, y), new Point(to, y), TimeSpan.FromMilliseconds(150));
    }

    /// <summary>Zooms in on <paramref name="media"/>: two fingers at its middle move apart, along its width.</summary>
    public static void ZoomIn(AndroidDriver driver, Rectangle media)
    {
        var x = media.Left + (media.Width / 2);
        var y = media.Top + (media.Height / 2);
        var start = media.Width / 12;
        var end = media.Width / 3;
        var (first, firstPath) = Finger("first", new Point(x - start, y), new Point(x - end, y));
        var (second, secondPath) = Finger("second", new Point(x + start, y), new Point(x + end, y));
        OnScreen.PerformPinch(driver, first, firstPath, second, secondPath);
    }

    /// <summary>How long the first finger of a slow pinch rests: longer than Android's long press (0.5 s).</summary>
    private static readonly TimeSpan Rest = TimeSpan.FromMilliseconds(800);

    /// <summary>
    /// Zooms in on <paramref name="media"/> as a slow pinch does: one finger rests at its middle for <see cref="Rest"/>,
    /// which Android takes for a long press, then a second lands and the two move apart, along its width
    /// (<see cref="OnScreen.PerformSlowPinch"/>: Appium can't play it).
    /// </summary>
    public static void ZoomInRestingOneFingerFirst(AndroidDriver driver, Rectangle media)
    {
        var center = new Point(media.Left + (media.Width / 2), media.Top + (media.Height / 2));
        OnScreen.PerformSlowPinch(driver, center, media.Width / 12, media.Width / 3, Rest);
    }

    /// <summary>Long presses <paramref name="media"/> at its middle, with UiAutomator's long click.</summary>
    public static Task LongPressAsync(AndroidDriver driver, Func<Rectangle> media) =>
        OnScreen.TouchAtAsync(
            driver,
            () =>
            {
                var shown = media();
                return new Point(shown.Left + (shown.Width / 2), shown.Top + (shown.Height / 2));
            },
            middle => driver.ExecuteScript("mobile: longClickGesture", new Dictionary<string, object>
            {
                ["x"] = middle.X,
                ["y"] = middle.Y,
            }));

    private static (ActionSequence Moves, (Point From, Point To) Path) Finger(string name, Point from, Point to)
    {
        var finger = new PointerInputDevice(PointerKind.Touch, name);
        var moves = new ActionSequence(finger, 0);
        moves.AddAction(finger.CreatePointerMove(CoordinateOrigin.Viewport, from.X, from.Y, TimeSpan.Zero));
        moves.AddAction(finger.CreatePointerDown(MouseButton.Touch));
        moves.AddAction(finger.CreatePointerMove(CoordinateOrigin.Viewport, to.X, to.Y, TimeSpan.FromMilliseconds(500)));
        moves.AddAction(finger.CreatePointerUp(MouseButton.Touch));
        return (moves, (from, to));
    }
}
