// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Drawing;
using System.Globalization;

namespace BaconReader.E2E.Infrastructure.Device;

/// <summary>
/// The touches Appium can't play, injected from adb's shell as Android's input command does
/// (<c>tools/e2e/touch/SlowPinch.java</c>, built into <c>build/e2e/touch.jar</c> by <c>tools/e2e/touch/build.sh</c>, which
/// <c>record.sh</c> and the "E2E on the phone" workflow run): a pinch whose first finger rests before the second lands.
/// UiAutomator2 gives that second finger's down its own time as the gesture's, and Android drops the rest of the gesture,
/// then every touch injected after it, as "pointers already down".
/// </summary>
public static class TouchInjector
{
    private const string OnThePhone = "/data/local/tmp/baconreader-e2e-touch.jar";

    private static readonly SemaphoreSlim Pushing = new(1, 1);
    private static bool pushed;

    /// <summary>
    /// A pinch at <paramref name="center"/>: the first finger lands <paramref name="start"/> pixels to its left and rests
    /// <paramref name="rest"/>, then the second lands <paramref name="start"/> pixels to its right, the two move apart to
    /// <paramref name="end"/> pixels each side in about 0.3 s, and lift.
    /// </summary>
    public static async Task SlowPinchAsync(Point center, int start, int end, TimeSpan rest)
    {
        await PushAsync();
        await Commands.ShellAsync(string.Create(
            CultureInfo.InvariantCulture,
            $"CLASSPATH={OnThePhone} app_process /system/bin SlowPinch {center.X} {center.Y} {(int)rest.TotalMilliseconds} {start} {end}"));
    }

    // The injector, sent to the phone once a run.
    private static async Task PushAsync()
    {
        await Pushing.WaitAsync();
        try
        {
            if (pushed)
            {
                return;
            }

            var jar = Path.Combine(E2EDevice.WorkFolder, "touch.jar");
            if (!File.Exists(jar))
            {
                throw new FileNotFoundException($"The touch injector isn't built: run tools/e2e/touch/build.sh ({jar}).", jar);
            }

            await Commands.AdbAsync("push", jar, OnThePhone);
            pushed = true;
        }
        finally
        {
            Pushing.Release();
        }
    }
}
