// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using Dunet;

namespace BaconReader.E2E.Infrastructure.Vocabulary;

/// <summary>A choice of BaconReader's "Theme", in its "Appearance" settings. A case is added when a test needs it.</summary>
[Union]
public partial record Theme
{
    public partial record Dark;
    public partial record Black;

    /// <summary>What the app shows that no case names yet: a failing assertion names it as the app shows it.</summary>
    public partial record Unlisted(string Shown);
}

/// <summary>What the app shows for each <see cref="Theme"/>: the only place those strings live.</summary>
public static class ThemeShowing
{
    /// <summary>What the app shows for <paramref name="value"/>.</summary>
    public static string ToShownText(this Theme value) =>
        value.Match(
            dark => "Dark",
            black => "Black",
            unlisted => unlisted.Shown);
}
