// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Globalization;

namespace BaconReader.E2E.Infrastructure;

/// <summary>
/// How a scenario swipes an Imgur album in a comment (<c>E2E_SWIPE</c>, <c>E2E_SWIPE_VIDEO</c>): Appium's moves,
/// <see cref="Moves"/> of <see cref="Each"/> each (<c>10x20</c>), or, with <see cref="Moves"/> 0, Android's own
/// <c>input swipe</c> in <see cref="Each"/> (<c>input:150</c>).
/// </summary>
public sealed record SwipeStyle(int Moves, TimeSpan Each)
{
    /// <summary>Ten Appium moves of 20 ms.</summary>
    public static readonly SwipeStyle Default = new(10, TimeSpan.FromMilliseconds(20));

    /// <summary>Whether the swipe is Android's <c>input swipe</c>, in <see cref="Each"/>, instead of Appium's moves.</summary>
    public bool Input => Moves == 0;

    /// <summary>
    /// The style <paramref name="text"/> names: <c>&lt;moves&gt;x&lt;ms&gt;</c> or <c>input:&lt;ms&gt;</c>, or
    /// <see cref="Default"/> when it is empty. Anything else throws: a run doesn't play with a swipe it wasn't asked for.
    /// </summary>
    public static SwipeStyle Parse(string? text)
    {
        if (string.IsNullOrWhiteSpace(text))
        {
            return Default;
        }

        var parts = text.Trim().Split(':');
        if (parts is ["input", var ms] && Positive(ms) is { } duration)
        {
            return new SwipeStyle(0, TimeSpan.FromMilliseconds(duration));
        }

        parts = text.Trim().Split('x');
        if (parts is [var moves, var each] && Positive(moves) is { } count && Positive(each) is { } ms2)
        {
            return new SwipeStyle(count, TimeSpan.FromMilliseconds(ms2));
        }

        throw new ArgumentException($"\"{text}\" isn't a swipe: write <moves>x<ms> (10x20) or input:<ms> (input:150).");
    }

    public override string ToString() =>
        Input ? $"input:{Each.TotalMilliseconds:0}" : string.Create(CultureInfo.InvariantCulture, $"{Moves}x{Each.TotalMilliseconds:0}");

    private static int? Positive(string text) =>
        int.TryParse(text, NumberStyles.None, CultureInfo.InvariantCulture, out var value) && value > 0 ? value : null;
}
