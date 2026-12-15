// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using Dunet;

namespace BaconReader.E2E.Infrastructure.Vocabulary;

/// <summary>A choice of "Imgur proxy": where BaconReader loads Imgur's images from.</summary>
[Union]
public partial record ImgurProxyChoice
{
    public partial record Off;
    public partial record DuckDuckGo;
    public partial record Custom;

    /// <summary>What the app shows that no case names yet: a failing assertion names it as the app shows it.</summary>
    public partial record Unlisted(string Shown);
}

public static class ImgurProxyChoiceShowing
{
    /// <summary>Every choice a case names.</summary>
    public static IReadOnlyList<ImgurProxyChoice> Listed { get; } =
        [new ImgurProxyChoice.Off(), new ImgurProxyChoice.DuckDuckGo(), new ImgurProxyChoice.Custom()];

    /// <summary>What the app shows for <paramref name="value"/>.</summary>
    public static string ToShownText(this ImgurProxyChoice value) =>
        value.Match(
            off => "Off",
            duckDuckGo => "DuckDuckGo",
            custom => "Custom",
            unlisted => unlisted.Shown);

    /// <summary>The case the app's <paramref name="shown"/> text names, or <see cref="ImgurProxyChoice.Unlisted"/>.</summary>
    public static ImgurProxyChoice ReadImgurProxyChoice(string shown) =>
        Listed.FirstOrDefault(value => value.ToShownText() == shown) ?? new ImgurProxyChoice.Unlisted(shown);
}
