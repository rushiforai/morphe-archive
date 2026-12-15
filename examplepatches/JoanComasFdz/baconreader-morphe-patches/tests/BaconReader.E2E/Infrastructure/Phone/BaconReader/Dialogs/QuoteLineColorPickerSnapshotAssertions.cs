// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>What a test checks on "Clearer quotes"' color picker.</summary>
public static class QuoteLineColorPickerSnapshotAssertions
{
    /// <summary>The dialog is titled <paramref name="title"/> and offers <paramref name="colors"/>, in this order, and nothing else.</summary>
    public static AssertingThat<QuoteLineColorPickerSnapshot> Offers(this AssertingThat<QuoteLineColorPickerSnapshot> that, string title, params QuoteLineColorChoice[] colors)
    {
        var shown = that.InstanceToAssert;
        Assert.True(shown.Title == title, $"The color picker is titled \"{shown.Title}\", but \"{title}\" was expected.");
        Assert.True(
            shown.Colors.SequenceEqual(colors),
            $"\"{shown.Title}\" offers {Listed(shown.Colors)}, but {Listed(colors)} was expected.");
        return that;
    }

    /// <summary>The circle <paramref name="color"/> is outlined, and no other: the color picked.</summary>
    public static AssertingThat<QuoteLineColorPickerSnapshot> ShowsOutlined(this AssertingThat<QuoteLineColorPickerSnapshot> that, QuoteLineColorChoice color)
    {
        var shown = that.InstanceToAssert;
        Assert.True(
            shown.Outlined.SequenceEqual([color]),
            $"\"{shown.Title}\" outlines {(shown.Outlined.IsEmpty ? "no circle" : Listed(shown.Outlined))}, but only \"{color.ToShownText()}\" was expected.");
        return that;
    }

    private static string Listed(IEnumerable<QuoteLineColorChoice> colors) =>
        string.Join(", ", colors.Select(color => $"\"{color.ToShownText()}\""));
}
