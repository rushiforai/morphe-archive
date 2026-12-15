// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Collections.Immutable;
using System.Drawing;
using BaconReader.E2E.Infrastructure.Vocabulary;
using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>
/// "Quote line color", the dialog a tap on "Clearer quotes"' setting opens: round swatches, named by their descriptions
/// ("Theme: user names"… "Brown"), four a row, as "Account colors"' picker. The one picked is outlined. A tap on one
/// picks it and closes the dialog.
/// </summary>
public sealed class QuoteLineColorPicker(AndroidDriver driver)
{
    // The swatches' circles: 36 dp, in the middle of a 56 dp square each.
    private const double CircleDp = 36;

    private static readonly OpenQA.Selenium.By Title = Locate.AndroidIdWithText("alertTitle", "Quote line color");
    private static readonly OpenQA.Selenium.By Swatch = Locate.Described();
    private double? density;

    /// <summary>Waits until the dialog shows, titled "Quote line color".</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Title, TimeSpan.FromSeconds(10), "\"Quote line color\"");

    /// <summary>Taps <paramref name="color"/>'s circle, which picks it and closes the dialog.</summary>
    public Task ClickAsync(QuoteLineColorChoice color) => OnScreen.PressAsync(driver, Locate.Description(color.ToShownText()));

    /// <summary>Waits until the dialog has closed.</summary>
    public Task WaitUntilClosedAsync() =>
        Waiting.UntilAsync(() => driver.FindElements(Title).Count == 0, TimeSpan.FromSeconds(10), "\"Quote line color\" closing");

    /// <summary>
    /// What the dialog shows: its title, its colors row by row, and which are outlined. The outline isn't a view, so it is
    /// read from a screenshot: whether the circle's rim differs from its middle (E2E-TEST-CODE-RULES.md, rule d).
    /// </summary>
    public Task<QuoteLineColorPickerSnapshot> ReadAsync() =>
        OnScreen.ReadAsync(driver, () =>
        {
            var swatches = ScreenSnapshot.Take(driver).Root.Descendants()
                .Where(found => found.Displayed && found.Description.Length > 0)
                .Select(found => (found, color: QuoteLineColorChoiceShowing.ReadQuoteLineColorChoice(found.Description)))
                .Where(found => found.color is not QuoteLineColorChoice.Unlisted)
                .OrderBy(found => found.found.Bounds.Top).ThenBy(found => found.found.Bounds.Left)
                .ToList();
            var png = driver.GetScreenshot().AsByteArray;
            var radius = (int)Math.Round(CircleDp * Density() / 2);
            var rim = Math.Max(1, (int)Math.Round(Density()));
            return new QuoteLineColorPickerSnapshot(
                driver.FindElement(Title).Text.Trim(),
                [.. swatches.Select(found => found.color)],
                [
                    .. swatches
                        .Where(found =>
                        {
                            var middle = found.found.Center;
                            // A small square inside the circle's left edge: the outline when it has one, else its fill.
                            var spot = new Rectangle(middle.X - radius + rim, middle.Y - rim, rim, 2 * rim);
                            return Screenshots.Differs(png, spot, middle);
                        })
                        .Select(found => found.color),
                ]);
        });

    private double Density() =>
        density ??= driver.ExecuteScript("mobile: deviceInfo") is IDictionary<string, object> info
            ? Convert.ToDouble(info["displayDensity"], System.Globalization.CultureInfo.InvariantCulture) / 160
            : throw new InvalidOperationException("Appium's mobile: deviceInfo didn't answer the screen's density.");
}

/// <summary>What "Quote line color" shows: its title, its colors in order, and the ones outlined.</summary>
public sealed record QuoteLineColorPickerSnapshot(string Title, ImmutableArray<QuoteLineColorChoice> Colors, ImmutableArray<QuoteLineColorChoice> Outlined);
