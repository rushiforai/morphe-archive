// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks of what "Christmas theme" draws on a toolbar.</summary>
public static class ChristmasToolbarSnapshotAssertions
{
    /// <summary>The toolbar names <paramref name="feed"/>, with a Santa hat on it.</summary>
    public static AssertingThat<ChristmasToolbarSnapshot> ShowsASantaHatOn(this AssertingThat<ChristmasToolbarSnapshot> that, Feed feed)
    {
        Assert.Equal(feed.ToShownText(), that.InstanceToAssert.Title);
        Assert.True(that.InstanceToAssert.Hat, $"The toolbar shows no Santa hat on \"{that.InstanceToAssert.Title}\", but one was expected.");
        return that;
    }

    /// <summary>Snow falls over the toolbar.</summary>
    public static AssertingThat<ChristmasToolbarSnapshot> ShowsSnowFalling(this AssertingThat<ChristmasToolbarSnapshot> that)
    {
        Assert.True(that.InstanceToAssert.Snow, "The toolbar shows no snow, but falling snow was expected.");
        Assert.True(that.InstanceToAssert.SnowMoves, "The toolbar shows snow that doesn't move, but falling snow was expected.");
        return that;
    }

    /// <summary>The toolbar shows a Santa hat on its title, and snow falling.</summary>
    public static AssertingThat<ChristmasToolbarSnapshot> ShowsASantaHatAndSnow(this AssertingThat<ChristmasToolbarSnapshot> that)
    {
        Assert.True(that.InstanceToAssert.Hat, $"The toolbar shows no Santa hat on \"{that.InstanceToAssert.Title}\", but one was expected.");
        return that.ShowsSnowFalling();
    }

    /// <summary>The toolbar shows neither a Santa hat nor snow.</summary>
    public static AssertingThat<ChristmasToolbarSnapshot> ShowsNoSantaHatAndNoSnow(this AssertingThat<ChristmasToolbarSnapshot> that)
    {
        Assert.False(that.InstanceToAssert.Hat, $"The toolbar shows a Santa hat on \"{that.InstanceToAssert.Title}\", but none was expected.");
        Assert.False(that.InstanceToAssert.Snow, "The toolbar shows snow, but none was expected.");
        return that;
    }
}
