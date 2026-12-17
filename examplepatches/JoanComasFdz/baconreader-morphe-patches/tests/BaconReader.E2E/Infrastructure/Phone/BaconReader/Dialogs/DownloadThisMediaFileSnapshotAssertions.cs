// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>What a test checks on "Download this media file?".</summary>
public static class DownloadThisMediaFileSnapshotAssertions
{
    /// <summary>The dialog shows, with "CANCEL" and "OK".</summary>
    public static AssertingThat<DownloadThisMediaFileSnapshot> ShowsCancelAndOk(this AssertingThat<DownloadThisMediaFileSnapshot> that)
    {
        var dialog = that.InstanceToAssert;
        Assert.True(dialog.Shown, "\"Download this media file?\" doesn't show, but it was expected with \"CANCEL\" and \"OK\".");
        var offered = new[] { (dialog.OffersCancel, "\"CANCEL\""), (dialog.OffersOk, "\"OK\"") }
            .Where(button => button.Item1).Select(button => button.Item2).ToList();
        Assert.True(
            dialog is { OffersCancel: true, OffersOk: true },
            $"\"Download this media file?\" shows {(offered.Count == 0 ? "no button" : string.Join(" and ", offered))}, but \"CANCEL\" and \"OK\" were expected.");
        return that;
    }

    /// <summary>The dialog doesn't show.</summary>
    public static AssertingThat<DownloadThisMediaFileSnapshot> IsNotShown(this AssertingThat<DownloadThisMediaFileSnapshot> that)
    {
        Assert.False(that.InstanceToAssert.Shown, "\"Download this media file?\" shows, but it wasn't expected.");
        return that;
    }
}
