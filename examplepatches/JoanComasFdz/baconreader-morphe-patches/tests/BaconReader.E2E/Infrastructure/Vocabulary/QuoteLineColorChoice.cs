// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using Dunet;

namespace BaconReader.E2E.Infrastructure.Vocabulary;

/// <summary>
/// A color of "Clearer quotes"' "Quote line color", named as its circles read to TalkBack and as the setting shows the
/// one picked: the theme's colors, then "Account colors"' colors.
/// </summary>
[Union]
public partial record QuoteLineColorChoice
{
    /// <summary>The default: the theme's color of user names.</summary>
    public partial record ThemeUserNames;
    public partial record ThemeUpvotes;
    public partial record ThemeDownvotes;

    /// <summary>The color of the quote's own text.</summary>
    public partial record ThemeText;
    public partial record Red;
    public partial record Pink;
    public partial record Purple;
    public partial record Indigo;
    public partial record Blue;
    public partial record Cyan;
    public partial record Teal;
    public partial record Green;
    public partial record Lime;
    public partial record Yellow;
    public partial record Orange;
    public partial record Brown;

    /// <summary>What the app shows that no case names yet: a failing assertion names it as the app shows it.</summary>
    public partial record Unlisted(string Shown);
}

/// <summary>What the app shows for each <see cref="QuoteLineColorChoice"/>: the only place those strings live.</summary>
public static class QuoteLineColorChoiceShowing
{
    /// <summary>Every color a case names, in the picker's order.</summary>
    public static IReadOnlyList<QuoteLineColorChoice> Listed { get; } =
    [
        new QuoteLineColorChoice.ThemeUserNames(),
        new QuoteLineColorChoice.ThemeUpvotes(),
        new QuoteLineColorChoice.ThemeDownvotes(),
        new QuoteLineColorChoice.ThemeText(),
        new QuoteLineColorChoice.Red(),
        new QuoteLineColorChoice.Pink(),
        new QuoteLineColorChoice.Purple(),
        new QuoteLineColorChoice.Indigo(),
        new QuoteLineColorChoice.Blue(),
        new QuoteLineColorChoice.Cyan(),
        new QuoteLineColorChoice.Teal(),
        new QuoteLineColorChoice.Green(),
        new QuoteLineColorChoice.Lime(),
        new QuoteLineColorChoice.Yellow(),
        new QuoteLineColorChoice.Orange(),
        new QuoteLineColorChoice.Brown(),
    ];

    /// <summary>What the app shows for <paramref name="value"/>: a circle's description, and the setting's text once picked.</summary>
    public static string ToShownText(this QuoteLineColorChoice value) =>
        value.Match(
            themeUserNames => "Theme: user names",
            themeUpvotes => "Theme: upvotes",
            themeDownvotes => "Theme: downvotes",
            themeText => "Theme: text",
            red => "Red",
            pink => "Pink",
            purple => "Purple",
            indigo => "Indigo",
            blue => "Blue",
            cyan => "Cyan",
            teal => "Teal",
            green => "Green",
            lime => "Lime",
            yellow => "Yellow",
            orange => "Orange",
            brown => "Brown",
            unlisted => unlisted.Shown);

    /// <summary>The case the app's <paramref name="shown"/> text names, or <see cref="QuoteLineColorChoice.Unlisted"/>.</summary>
    public static QuoteLineColorChoice ReadQuoteLineColorChoice(string shown) =>
        Listed.FirstOrDefault(value => value.ToShownText() == shown) ?? new QuoteLineColorChoice.Unlisted(shown);
}
