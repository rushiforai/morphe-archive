// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on the choices of "Christmas theme".</summary>
public static class ChristmasThemeChoicesSnapshotAssertions
{
    /// <summary>"Christmas theme" offers <paramref name="choices"/>.</summary>
    public static AssertingThat<ChristmasThemeChoicesSnapshot> Offers(this AssertingThat<ChristmasThemeChoicesSnapshot> that, params ChristmasThemeChoice[] choices)
    {
        var shown = that.InstanceToAssert.Choices;
        Assert.True(
            shown.ToHashSet().SetEquals(choices),
            $"\"Christmas theme\" offers {Quoted(shown)}, but {Quoted(choices)} was expected.");
        return that;
    }

    private static string Quoted(IEnumerable<ChristmasThemeChoice> choices) =>
        string.Join(", ", choices.Select(choice => $"\"{choice.ToShownText()}\"")) is { Length: > 0 } list ? list : "nothing";
}
