// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

namespace BaconReader.E2E.Infrastructure;

/// <summary><see cref="SwipeStyle"/> reads <c>E2E_SWIPE</c> and <c>E2E_SWIPE_VIDEO</c>, and refuses what it can't read.</summary>
public sealed class SwipeStyleTests
{
    [Fact]
    public void Parse_GivesTheDefaultWhenUnset()
    {
        Assert.Equal(SwipeStyle.Default, SwipeStyle.Parse(null));
        Assert.Equal(SwipeStyle.Default, SwipeStyle.Parse(" "));
    }

    [Fact]
    public void Parse_ReadsAppiumMoves()
    {
        var style = SwipeStyle.Parse("5x40");

        Assert.False(style.Input);
        Assert.Equal(new SwipeStyle(5, TimeSpan.FromMilliseconds(40)), style);
        Assert.Equal("5x40", style.ToString());
    }

    [Fact]
    public void Parse_ReadsAndroidsInputSwipe()
    {
        var style = SwipeStyle.Parse("input:150");

        Assert.True(style.Input);
        Assert.Equal(TimeSpan.FromMilliseconds(150), style.Each);
        Assert.Equal("input:150", style.ToString());
    }

    [Theory]
    [InlineData("fast")]
    [InlineData("0x20")]
    [InlineData("10x")]
    [InlineData("input:")]
    [InlineData("input:-5")]
    public void Parse_RefusesWhatItCantRead(string text)
    {
        Assert.Throws<ArgumentException>(() => SwipeStyle.Parse(text));
    }
}
