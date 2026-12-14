// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.Chrome;

/// <summary>
/// morphe.software's page for adding a patch source, in Chrome: "Do you want to add this patch source to Morphe?", and
/// "Open in Morphe", which hands the source to Morphe Manager. The page is read through Chrome's DevTools
/// (<see cref="ChromeDevTools"/>), and "Open in Morphe" tapped on the screen.
/// </summary>
public sealed class MorpheAddSource(AndroidDriver driver)
{
    private const string Question = "Do you want to add this patch source to Morphe?";

    // The page's "Open in Morphe" button: the link with that text that has a size (its text starts with its icon's name,
    // "open_in_new"; a hidden link of the same text has none).
    private const string OpenInMorphe =
        "[...document.querySelectorAll('a, button')].find(e => e.textContent.includes('Open in Morphe') && e.getBoundingClientRect().width > 0)";

    /// <summary>
    /// Waits until the page asks to add the source, with its "Open in Morphe" laid out: the page shows its text before its
    /// button has a size.
    /// </summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilAsync(
            () => ChromeDevTools.ShowsText(Question) && ChromeDevTools.CenterOnScreen(driver, OpenInMorphe) is not null,
            TimeSpan.FromSeconds(30),
            "morphe.software's \"Do you want to add this patch source to Morphe?\"");

    /// <summary>Taps "Open in Morphe".</summary>
    public Task ClickOpenInMorpheAsync() =>
        OnScreen.PressAtAsync(driver, () => ChromeDevTools.CenterOnScreen(driver, OpenInMorphe) ?? throw new InvalidOperationException("morphe.software's page shows no \"Open in Morphe\"."));
}
