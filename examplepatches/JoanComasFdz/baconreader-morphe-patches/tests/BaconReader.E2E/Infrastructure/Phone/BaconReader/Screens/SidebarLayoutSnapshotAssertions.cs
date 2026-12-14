// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks of where the sidebar's buttons are.</summary>
public static class SidebarLayoutSnapshotAssertions
{
    /// <summary>"WIKI" sits under "MODERATORS": below it, in the same column.</summary>
    public static AssertingThat<SidebarLayoutSnapshot> ShowsWikiUnderModerators(this AssertingThat<SidebarLayoutSnapshot> that)
    {
        var layout = that.InstanceToAssert;
        Assert.True(layout.Wiki is not null, "The sidebar shows no \"WIKI\", but one under \"MODERATORS\" was expected.");
        var wiki = layout.Wiki.Value;
        Assert.True(
            wiki.Top >= layout.Moderators.Bottom - 2,
            $"The sidebar shows \"WIKI\" at {wiki.Top} px from the top, but under \"MODERATORS\", which ends at {layout.Moderators.Bottom} px, was expected.");
        Assert.True(
            Math.Abs(wiki.Left - layout.Moderators.Left) <= 2 && Math.Abs(wiki.Right - layout.Moderators.Right) <= 2,
            $"The sidebar shows \"WIKI\" from {wiki.Left} to {wiki.Right} px, but in the column of \"MODERATORS\", from {layout.Moderators.Left} to {layout.Moderators.Right} px, was expected.");
        return that;
    }
}
