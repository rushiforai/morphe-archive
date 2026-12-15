// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on the lines down the left of a text's quotes ("Clearer quotes").</summary>
public static class QuoteLinesSnapshotAssertions
{
    // Android's own quote line is 2 px from its text: under 1 dp on the phone. "Clearer quotes" leaves 8 dp.
    private const double ClearDp = 4;

    /// <summary>One line runs down the left of the paragraph <paramref name="text"/>.</summary>
    public static AssertingThat<QuoteLinesSnapshot> ShowsALineDownTheLeftOf(this AssertingThat<QuoteLinesSnapshot> that, string text) =>
        ShowsLines(that, text, 1);

    /// <summary>Two lines run down the left of the paragraph <paramref name="text"/>: a quote inside a quote.</summary>
    public static AssertingThat<QuoteLinesSnapshot> ShowsTwoLinesDownTheLeftOf(this AssertingThat<QuoteLinesSnapshot> that, string text) =>
        ShowsLines(that, text, 2);

    /// <summary>No line runs down the left of any of the paragraphs <paramref name="texts"/>.</summary>
    public static AssertingThat<QuoteLinesSnapshot> ShowsNoLineDownTheLeftOf(this AssertingThat<QuoteLinesSnapshot> that, params string[] texts)
    {
        foreach (var text in texts)
        {
            var paragraph = Paragraph(that.InstanceToAssert, text);
            Assert.True(
                paragraph.Lines == 0,
                $"{that.InstanceToAssert.Name} shows {Lines(paragraph.Lines)} down the left of \"{text}\", but none was expected.");
        }

        return that;
    }

    /// <summary>The text of the paragraph <paramref name="text"/> starts clear of the line down its left: a few dp after it.</summary>
    public static AssertingThat<QuoteLinesSnapshot> ShowsTheTextClearOfItsLine(this AssertingThat<QuoteLinesSnapshot> that, string text) =>
        ShowsTheTextClear(that, text, "its line");

    /// <summary>The text of the paragraph <paramref name="text"/> starts clear of the second line down its left.</summary>
    public static AssertingThat<QuoteLinesSnapshot> ShowsTheTextClearOfItsSecondLine(this AssertingThat<QuoteLinesSnapshot> that, string text) =>
        ShowsTheTextClear(that, text, "its second line");

    private static AssertingThat<QuoteLinesSnapshot> ShowsLines(AssertingThat<QuoteLinesSnapshot> that, string text, int lines)
    {
        var paragraph = Paragraph(that.InstanceToAssert, text);
        Assert.True(
            paragraph.Lines == lines,
            $"{that.InstanceToAssert.Name} shows {Lines(paragraph.Lines)} down the left of \"{text}\", but {Lines(lines)} was expected.");
        return that;
    }

    private static AssertingThat<QuoteLinesSnapshot> ShowsTheTextClear(AssertingThat<QuoteLinesSnapshot> that, string text, string line)
    {
        var paragraph = Paragraph(that.InstanceToAssert, text);
        Assert.True(paragraph.GapDp is not null, $"{that.InstanceToAssert.Name} shows no line down the left of \"{text}\".");
        Assert.True(
            paragraph.GapDp >= ClearDp,
            $"The text of \"{text}\" starts {paragraph.GapDp:0.#} dp after {line}, but at least {ClearDp} dp was expected.");
        return that;
    }

    private static QuotedParagraph Paragraph(QuoteLinesSnapshot shown, string text) =>
        shown.Paragraphs.FirstOrDefault(paragraph => paragraph.Text == text)
        ?? throw new Xunit.Sdk.XunitException(
            $"{shown.Name} shows no paragraph \"{text}\": it shows {string.Join(", ", shown.Paragraphs.Select(paragraph => $"\"{paragraph.Text}\""))}.");

    private static string Lines(int lines) => lines switch { 0 => "no line", 1 => "one line", _ => $"{lines} lines" };
}
