// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using Dunet;

namespace BaconReader.E2E.Infrastructure.Vocabulary;

/// <summary>A choice of "Christmas theme": when BaconReader shows it.</summary>
[Union]
public partial record ChristmasThemeChoice
{
    public partial record Off;
    public partial record AtChristmas;
    public partial record AllYear;

    /// <summary>What the app shows that no case names yet: a failing assertion names it as the app shows it.</summary>
    public partial record Unlisted(string Shown);
}

public static class ChristmasThemeChoiceShowing
{
    /// <summary>Every choice a case names.</summary>
    public static IReadOnlyList<ChristmasThemeChoice> Listed { get; } =
        [new ChristmasThemeChoice.Off(), new ChristmasThemeChoice.AtChristmas(), new ChristmasThemeChoice.AllYear()];

    /// <summary>What the app shows for <paramref name="value"/>.</summary>
    public static string ToShownText(this ChristmasThemeChoice value) =>
        value.Match(
            off => "Off",
            atChristmas => "December 1 to January 6",
            allYear => "All year",
            unlisted => unlisted.Shown);

    /// <summary>The case the app's <paramref name="shown"/> text names, or <see cref="ChristmasThemeChoice.Unlisted"/>.</summary>
    public static ChristmasThemeChoice ReadChristmasThemeChoice(string shown) =>
        Listed.FirstOrDefault(value => value.ToShownText() == shown) ?? new ChristmasThemeChoice.Unlisted(shown);
}
