// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Drawing;
using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>Whether an image of a text is drawn across the text's width, to the right edge of its view.</summary>
public sealed record ImageDrawingSnapshot(bool DrawnToItsRightEdge);

// Reads whether an image of a text is drawn to the right edge of its view, from a screenshot.
internal static class ImageDrawing
{
    // The share of the image's width, at its right, that must show the image.
    private const double RightStrip = 0.1;

    /// <summary>
    /// Whether the right strip of <paramref name="image"/> differs from the plain background at the top right corner of
    /// <paramref name="text"/>, the text's view, which its padding keeps empty.
    /// </summary>
    public static ImageDrawingSnapshot Read(AndroidDriver driver, Rectangle image, Rectangle text)
    {
        var strip = Math.Max(1, (int)(image.Width * RightStrip));
        var spot = new Rectangle(image.Right - strip, image.Top, strip, image.Height);
        var background = new Point(text.Right - 2, text.Top + 1);
        return new ImageDrawingSnapshot(Screenshots.Differs(driver.GetScreenshot().AsByteArray, spot, background));
    }
}
