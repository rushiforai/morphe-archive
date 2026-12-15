// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>
/// "Where do you want to save?", which "Save" in the media viewer's "More options" and in a post's menu opens, with
/// "SAVE TO DEVICE" and "SAVE TO PROFILE".
/// </summary>
public sealed class WhereToSave(AndroidDriver driver)
{
    private const string ToDevice = "SAVE TO DEVICE";
    private const string ToProfile = "SAVE TO PROFILE";
    private static readonly OpenQA.Selenium.By Title = Locate.Text("Where do you want to save?");
    private static readonly OpenQA.Selenium.By SaveToDevice = Locate.ButtonWithText(ToDevice);
    private static readonly OpenQA.Selenium.By SaveToProfile = Locate.ButtonWithText(ToProfile);

    /// <summary>Waits until the dialog is shown.</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Title, TimeSpan.FromSeconds(10), "The \"Where do you want to save?\" dialog");

    /// <summary>Taps "SAVE TO DEVICE": BaconReader saves the media in the folder chosen for it, or asks for one first.</summary>
    public Task ClickSaveToDeviceAsync() => OnScreen.PressAsync(driver, SaveToDevice);

    /// <summary>Taps "SAVE TO PROFILE": BaconReader saves the post to the account's profile on Reddit.</summary>
    public Task ClickSaveToProfileAsync() => OnScreen.PressAsync(driver, SaveToProfile);

    /// <summary>What the dialog offers: whether it shows "SAVE TO DEVICE" and "SAVE TO PROFILE".</summary>
    public Task<WhereToSaveSnapshot> ReadAsync() =>
        OnScreen.ReadAsync(driver, () => new WhereToSaveSnapshot(
            driver.FindElements(SaveToDevice).Any(button => button.Displayed),
            driver.FindElements(SaveToProfile).Any(button => button.Displayed)));
}

/// <summary>What "Where do you want to save?" offers: "SAVE TO DEVICE" and "SAVE TO PROFILE".</summary>
public sealed record WhereToSaveSnapshot(bool OffersSaveToDevice, bool OffersSaveToProfile);

/// <summary>
/// "Image storage location", which BaconReader shows the first time it saves to the device: "Please select a save
/// location to download." with "OPEN", which opens Android's folder picker.
/// </summary>
public sealed class ImageStorageLocation(AndroidDriver driver)
{
    private static readonly OpenQA.Selenium.By Title = Locate.Text("Image storage location");
    private static readonly OpenQA.Selenium.By Open = Locate.ButtonWithText("OPEN");

    /// <summary>Waits until the dialog is shown.</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Title, TimeSpan.FromSeconds(10), "The \"Image storage location\" dialog");

    /// <summary>Taps "OPEN", which opens Android's folder picker.</summary>
    public Task ClickOpenAsync() => OnScreen.PressAsync(driver, Open);
}
