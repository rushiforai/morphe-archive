// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>
/// "Media failed to load", which "Error details" opens over media that failed ("Improve post media loading"): what the
/// post is, the addresses BaconReader loaded and each error, in the patches' error dialog. Its texts have no ids: its
/// title is found by its text, its details by their heading "What failed:", and its close icon by its description.
/// </summary>
public sealed class MediaFailedToLoad(AndroidDriver driver)
{
    private const string TitleText = "Media failed to load";
    private static readonly OpenQA.Selenium.By Title = Locate.Text(TitleText);
    private static readonly OpenQA.Selenium.By Details = Locate.TextContaining("What failed:");
    private static readonly OpenQA.Selenium.By Close = Locate.Description("Close");

    /// <summary>Waits until the dialog shows its details.</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Details, TimeSpan.FromSeconds(10), $"The \"{TitleText}\" dialog");

    /// <summary>Waits until the dialog is gone.</summary>
    public Task WaitUntilClosedAsync() =>
        Waiting.UntilAsync(() => driver.FindElements(Details).Count == 0, TimeSpan.FromSeconds(10), $"The \"{TitleText}\" dialog closing");

    /// <summary>The dialog's title and its details.</summary>
    public Task<MediaFailedToLoadSnapshot> ReadAsync() =>
        OnScreen.ReadAsync(driver, () => new MediaFailedToLoadSnapshot(
            driver.FindElements(Title).FirstOrDefault(title => title.Displayed)?.Text,
            driver.FindElement(Details).Text));

    /// <summary>Taps "Close", the dialog's close icon, which closes it.</summary>
    public Task ClickCloseAsync() => OnScreen.PressAsync(driver, Close);
}

/// <summary>What "Media failed to load" shows: its title (null when it shows another), and its details.</summary>
public sealed record MediaFailedToLoadSnapshot(string? Title, string Details);
