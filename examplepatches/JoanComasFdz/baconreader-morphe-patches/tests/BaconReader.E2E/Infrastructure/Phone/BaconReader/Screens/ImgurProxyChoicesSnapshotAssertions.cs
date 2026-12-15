// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on the choices of "Imgur proxy".</summary>
public static class ImgurProxyChoicesSnapshotAssertions
{
    /// <summary>"Imgur proxy" offers exactly <paramref name="choices"/>, in this order.</summary>
    public static AssertingThat<ImgurProxyChoicesSnapshot> OffersInThisOrder(this AssertingThat<ImgurProxyChoicesSnapshot> that, params ImgurProxyChoice[] choices)
    {
        var shown = that.InstanceToAssert.Choices;
        Assert.True(
            shown.SequenceEqual(choices),
            $"\"Imgur proxy\" offers {Quoted(shown)}, but {Quoted(choices)}, in this order, was expected.");
        return that;
    }

    /// <summary>"Imgur proxy" shows <paramref name="choice"/> selected.</summary>
    public static AssertingThat<ImgurProxyChoicesSnapshot> HasSelected(this AssertingThat<ImgurProxyChoicesSnapshot> that, ImgurProxyChoice choice)
    {
        var selected = that.InstanceToAssert.Selected;
        Assert.True(
            selected == choice,
            selected is null
                ? $"\"Imgur proxy\" shows no choice selected, but \"{choice.ToShownText()}\" was expected."
                : $"\"Imgur proxy\" shows \"{selected.ToShownText()}\" selected, but \"{choice.ToShownText()}\" was expected.");
        return that;
    }

    private static string Quoted(IEnumerable<ImgurProxyChoice> choices) =>
        string.Join(", ", choices.Select(choice => $"\"{choice.ToShownText()}\"")) is { Length: > 0 } list ? list : "nothing";
}
