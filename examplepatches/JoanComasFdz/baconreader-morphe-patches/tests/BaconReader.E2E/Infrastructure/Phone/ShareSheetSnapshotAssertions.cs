// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure.Reddit;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone;

/// <summary>What a test checks on Android's share sheet.</summary>
public static class ShareSheetSnapshotAssertions
{
    /// <summary>The share sheet shows "Sharing link", and shares the address of <paramref name="page"/>.</summary>
    public static AssertingThat<ShareSheetSnapshot> SharesTheLinkTo(this AssertingThat<ShareSheetSnapshot> that, WebPage page)
    {
        var sheet = that.InstanceToAssert;
        Assert.True(sheet.Headline == "Sharing link", $"The share sheet shows \"{sheet.Headline}\", but \"Sharing link\" was expected.");
        Assert.True(sheet.SharedText == page.Address, $"The share sheet shares \"{sheet.SharedText}\", but \"{page.Address}\" was expected.");
        return that;
    }
}
