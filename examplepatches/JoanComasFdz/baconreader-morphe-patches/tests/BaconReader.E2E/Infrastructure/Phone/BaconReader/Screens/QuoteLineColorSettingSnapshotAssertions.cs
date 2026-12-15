// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on "Clearer quotes"' "Quote line color" setting.</summary>
public static class QuoteLineColorSettingSnapshotAssertions
{
    /// <summary>"Quote line color" shows <paramref name="color"/>, the color picked.</summary>
    public static AssertingThat<QuoteLineColorSettingSnapshot> Shows(this AssertingThat<QuoteLineColorSettingSnapshot> that, QuoteLineColorChoice color)
    {
        var shown = that.InstanceToAssert.Shown;
        Assert.True(shown == color, $"\"Quote line color\" shows \"{shown.ToShownText()}\", but \"{color.ToShownText()}\" was expected.");
        return that;
    }
}
