// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>What a test checks on "Where do you want to save?".</summary>
public static class WhereToSaveSnapshotAssertions
{
    /// <summary>The dialog offers "SAVE TO DEVICE" and "SAVE TO PROFILE".</summary>
    public static AssertingThat<WhereToSaveSnapshot> OffersSavingToTheDeviceAndToTheProfile(this AssertingThat<WhereToSaveSnapshot> that)
    {
        var dialog = that.InstanceToAssert;
        var offered = new[] { (dialog.OffersSaveToDevice, "\"SAVE TO DEVICE\""), (dialog.OffersSaveToProfile, "\"SAVE TO PROFILE\"") }
            .Where(button => button.Item1).Select(button => button.Item2).ToList();
        Assert.True(
            dialog is { OffersSaveToDevice: true, OffersSaveToProfile: true },
            $"\"Where do you want to save?\" offers {(offered.Count == 0 ? "nothing" : string.Join(" and ", offered))}, but \"SAVE TO DEVICE\" and \"SAVE TO PROFILE\" were expected.");
        return that;
    }
}
