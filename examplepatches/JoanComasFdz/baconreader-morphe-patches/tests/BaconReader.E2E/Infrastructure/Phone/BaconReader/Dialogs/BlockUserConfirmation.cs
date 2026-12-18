// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>
/// "Are you sure you want to block this user?", which "Block User" in a comment's or a post's menu opens while
/// "Confirm when Blocking User" (Settings → Other) is on, as it is by default, with "CANCEL" and "OK".
/// </summary>
public sealed class BlockUserConfirmation(AndroidDriver driver)
{
    private static readonly OpenQA.Selenium.By Title = Locate.Text("Are you sure you want to block this user?");
    private static readonly OpenQA.Selenium.By Ok = Locate.ButtonWithText("OK");

    /// <summary>Waits until the dialog is shown.</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Title, TimeSpan.FromSeconds(10), "The \"Are you sure you want to block this user?\" dialog");

    /// <summary>Taps "OK": BaconReader blocks the user on Reddit.</summary>
    public Task ClickOkAsync() => OnScreen.PressAsync(driver, Ok);
}
