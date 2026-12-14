// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using OpenQA.Selenium;
using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone;

/// <summary>
/// Android's share sheet (com.android.intentresolver), which an app's "Share" opens: a headline ("Sharing link"), a
/// preview of the text it shares, and the apps to share it with. It shows the shared text, not its subject.
/// </summary>
public sealed class ShareSheet(AndroidDriver driver)
{
    private static readonly By Headline = Locate.IntentResolverId("headline");
    private static readonly By SharedText = Locate.IntentResolverId("content_preview_text");

    /// <summary>Waits until the share sheet shows its headline and the text it shares.</summary>
    public async Task WaitUntilShownAsync()
    {
        await Waiting.UntilShownAsync(driver, Headline, TimeSpan.FromSeconds(10), "The share sheet's headline");
        await Waiting.UntilShownAsync(driver, SharedText, TimeSpan.FromSeconds(10), "The text the share sheet shares");
    }

    /// <summary>What the share sheet shows: its headline and the text it shares.</summary>
    public Task<ShareSheetSnapshot> ReadAsync() =>
        OnScreen.ReadAsync(driver, () => new ShareSheetSnapshot(
            driver.FindElement(Headline).Text.Trim(),
            driver.FindElement(SharedText).Text.Trim()));
}

/// <summary>What Android's share sheet shows: its headline ("Sharing link") and the text it shares.</summary>
public sealed record ShareSheetSnapshot(string Headline, string SharedText);
