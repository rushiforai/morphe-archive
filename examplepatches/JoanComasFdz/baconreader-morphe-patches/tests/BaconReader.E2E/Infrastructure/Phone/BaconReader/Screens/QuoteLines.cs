// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Collections.Immutable;
using System.Drawing;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>
/// The lines "Clearer quotes" draws down the left of a quote, inside a comment's or a post's text view. They aren't views,
/// so this reads a screenshot of the view (E2E-TEST-CODE-RULES.md, rule d), and only whether each pixel is drawn:
/// <list type="bullet">
/// <item>each paragraph of the text (a blank line apart) is a band of rows that show text, right of where the lines are;</item>
/// <item>a line is a few columns at the band's left that are drawn on every row of it, with a plain column after it: a
/// letter's stroke, such as a "B"'s, doesn't reach below the baseline, and a quote's line runs the whole height of its
/// lines;</item>
/// <item>the gap is how far the text starts after the last line.</item>
/// </list>
/// </summary>
internal static class QuoteLines
{
    // Left of this, a quote's lines: one line and its gap take 11 dp, two lines 22 dp; the text right of it tells the
    // paragraphs apart.
    private const double LinesZoneDp = 16;

    // Two bands of text rows further apart than this are two paragraphs; a paragraph's wrapped lines are closer.
    private const double ParagraphGapDp = 8;

    /// <summary>
    /// The paragraphs of the text view <paramref name="text"/>, named <paramref name="name"/>, and the lines down the left
    /// of each, read from the screenshot <paramref name="png"/>.
    /// </summary>
    public static QuoteLinesSnapshot Read(string name, ScreenNode text, byte[] png, double density)
    {
        var bounds = text.Bounds;
        // The view's top-right corner: the line's top padding, past where its text ends.
        var background = new Point(bounds.Right - 1, bounds.Top);
        var drawn = Screenshots.Drawn(png, bounds, background);
        var zone = Math.Min((int)Math.Round(LinesZoneDp * density), drawn.Width);
        var bands = Bands(drawn, zone, (int)Math.Round(ParagraphGapDp * density));
        var paragraphs = text.Text.Split("\n\n").Select(paragraph => paragraph.Trim()).Where(paragraph => paragraph.Length > 0).ToList();
        if (bands.Count != paragraphs.Count)
        {
            throw new InvalidOperationException(
                $"{name} shows {paragraphs.Count} paragraphs, but its screenshot shows {bands.Count} bands of text.");
        }

        return new QuoteLinesSnapshot(
            name,
            [.. paragraphs.Zip(bands, (paragraph, band) => Measure(paragraph, drawn, band, zone, density))]);
    }

    // The bands of rows that show text right of the lines' zone, top to bottom, as first and last row.
    private static List<(int Top, int Bottom)> Bands(Screenshots.DrawnPixels drawn, int zone, int paragraphGap)
    {
        var bands = new List<(int Top, int Bottom)>();
        for (var y = 0; y < drawn.Height; y++)
        {
            var row = y;
            if (!Enumerable.Range(zone, drawn.Width - zone).Any(x => drawn.At(x, row)))
            {
                continue;
            }

            if (bands.Count > 0 && y - bands[^1].Bottom <= paragraphGap)
            {
                bands[^1] = (bands[^1].Top, y);
            }
            else
            {
                bands.Add((y, y));
            }
        }

        return bands;
    }

    // The lines left of one paragraph's band, and how far its text starts after the last one.
    private static QuotedParagraph Measure(string paragraph, Screenshots.DrawnPixels drawn, (int Top, int Bottom) band, int zone, double density)
    {
        bool Full(int x) => Enumerable.Range(band.Top, band.Bottom - band.Top + 1).All(y => drawn.At(x, y));
        bool Plain(int x) => Enumerable.Range(band.Top, band.Bottom - band.Top + 1).All(y => !drawn.At(x, y));

        var lines = 0;
        var lastLineEnd = -1;
        for (var x = 0; x < zone; x++)
        {
            if (!Full(x))
            {
                continue;
            }

            var end = x;
            while (end + 1 < drawn.Width && Full(end + 1))
            {
                end++;
            }

            if (end + 1 < drawn.Width && Plain(end + 1))
            {
                lines++;
                lastLineEnd = end;
            }

            x = end;
        }

        if (lines == 0)
        {
            return new QuotedParagraph(paragraph, 0, null);
        }

        var textStart = lastLineEnd + 1;
        while (textStart < drawn.Width && Plain(textStart))
        {
            textStart++;
        }

        return new QuotedParagraph(paragraph, lines, (textStart - lastLineEnd - 1) / density);
    }
}

/// <summary>
/// The paragraphs of a comment's or a post's text, top to bottom, and the lines down the left of each: how a test names
/// the text (<paramref name="Name"/>), then each paragraph.
/// </summary>
public sealed record QuoteLinesSnapshot(string Name, ImmutableArray<QuotedParagraph> Paragraphs);

/// <summary>
/// A paragraph of a text, how many lines run down its left (two for a quote inside a quote), and how far its text starts
/// after the last one, in dp (null without a line).
/// </summary>
public sealed record QuotedParagraph(string Text, int Lines, double? GapDp);
