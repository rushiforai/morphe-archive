// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks of Santa's sleigh.</summary>
public static class SleighSnapshotAssertions
{
    /// <summary>Santa's sleigh crosses the bottom of the screen, from left to right.</summary>
    public static AssertingThat<SleighSnapshot> CrossesTheScreen(this AssertingThat<SleighSnapshot> that)
    {
        Assert.True(that.InstanceToAssert.Shown, "The bottom of the screen shows no sleigh, but Santa's was expected.");
        Assert.True(that.InstanceToAssert.MovesRight, "Santa's sleigh doesn't move to the right, but it was expected to cross the screen.");
        return that;
    }
}
