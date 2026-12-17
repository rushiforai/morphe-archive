// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>
/// "Download this media file?", which a long press on a Reddit gallery's or an Imgur album's image opens while "Long
/// press to download" is on, with "CANCEL" and "OK".
/// </summary>
public sealed class DownloadThisMediaFile(AndroidDriver driver)
{
    /// <summary>How long BaconReader takes at most to show the dialog once the finger lifts.</summary>
    private static readonly TimeSpan ShowsWithin = TimeSpan.FromSeconds(3);

    private static readonly OpenQA.Selenium.By Title = Locate.Text("Download this media file?");
    private static readonly OpenQA.Selenium.By Cancel = Locate.ButtonWithText("CANCEL");
    private static readonly OpenQA.Selenium.By Ok = Locate.ButtonWithText("OK");

    /// <summary>Waits until the dialog is shown.</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Title, TimeSpan.FromSeconds(10), "The \"Download this media file?\" dialog");

    /// <summary>Waits as long as BaconReader takes to show the dialog, for a long press or a pinch that shouldn't.</summary>
    public async Task WaitUntilNotShownAsync() =>
        await Waiting.FindWithinAsync(driver, Title, ShowsWithin, "The \"Download this media file?\" dialog");

    /// <summary>Taps "CANCEL", which closes the dialog without downloading.</summary>
    public Task ClickCancelAsync() => OnScreen.PressAsync(driver, Cancel);

    /// <summary>Whether the dialog shows, and whether it offers "CANCEL" and "OK".</summary>
    public Task<DownloadThisMediaFileSnapshot> ReadAsync() =>
        OnScreen.ReadAsync(driver, () => new DownloadThisMediaFileSnapshot(
            driver.FindElements(Title).Any(title => title.Displayed),
            driver.FindElements(Cancel).Any(button => button.Displayed),
            driver.FindElements(Ok).Any(button => button.Displayed)));
}

/// <summary>Whether "Download this media file?" shows, and whether it offers "CANCEL" and "OK".</summary>
public sealed record DownloadThisMediaFileSnapshot(bool Shown, bool OffersCancel, bool OffersOk);
