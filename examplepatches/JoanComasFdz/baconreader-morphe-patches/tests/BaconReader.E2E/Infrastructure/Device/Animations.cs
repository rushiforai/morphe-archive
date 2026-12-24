// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Globalization;

namespace BaconReader.E2E.Infrastructure.Device;

/// <summary>
/// The phone's animations: "Animator duration scale" in its developer options, off on the test phone, which makes the
/// scenarios faster. A scenario about something that moves turns them on before it opens the app, and BaseE2E puts them
/// back after it, also when it fails.
/// </summary>
public static class Animations
{
    private const string Scale = "global animator_duration_scale";

    // What the phone had before the scenario turned them on; null while nothing is to be put back.
    private static string? before;

    /// <summary>Turns the phone's animations on, at their normal speed.</summary>
    public static async Task TurnOnAsync()
    {
        var had = await Commands.ShellAsync($"settings get {Scale}");
        // "null": never set, which is on.
        if (!float.TryParse(had, CultureInfo.InvariantCulture, out var scale) || scale == 1)
        {
            return;
        }

        before = had;
        await Commands.ShellAsync($"settings put {Scale} 1");
    }

    /// <summary>Puts the phone's animations back as they were before <see cref="TurnOnAsync"/>, if it changed them.</summary>
    public static async Task PutBackAsync()
    {
        if (before is { } had)
        {
            await Commands.ShellAsync($"settings put {Scale} {had}");
            before = null;
        }
    }
}
