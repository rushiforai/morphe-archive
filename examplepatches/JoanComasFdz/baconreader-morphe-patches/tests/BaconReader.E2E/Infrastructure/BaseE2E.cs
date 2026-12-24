// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Diagnostics;
using System.Reflection;
using System.Runtime.CompilerServices;
using System.Text.Json;
using BaconReader.E2E.Infrastructure.Device;
using BaconReader.E2E.Infrastructure.Phone;
using BaconReader.E2E.Infrastructure.Reddit;
using BaconReader.E2E.Infrastructure.Steps;
using BaconReader.E2E.Infrastructure.Vocabulary;
using BaconReader.FakeReddit;
using OpenQA.Selenium;
using OpenQA.Selenium.Appium;
using OpenQA.Selenium.Appium.Android;
using Xunit.v3;

namespace BaconReader.E2E.Infrastructure;

/// <summary>
/// Everything around a scenario that isn't the scenario (E2E-TEST-CODE-RULES.md, rule b):
/// - skips it unless <c>E2E_APPIUM_URL</c> points at the phone's Appium (README, "The phone");
/// - the fake Reddit the app talks to (README, "The fake Reddit"): started once per run, in this process, on
///   <c>E2E_FAKE_REDDIT_URL</c>'s port, which the phone reaches through <c>adb reverse</c> (<see cref="FakeRedditLink"/>);
///   emptied before each scenario, with the test account (<see cref="TestAccount"/>) made again; the scenario builds
///   its Reddit data through <see cref="Reddit"/>; after it, the scenario fails if the app made a request the fake
///   couldn't answer (<see cref="UnhandledRequests"/>);
/// - patches the clean BaconReader APK with the scenario's patches, a Startup scenario's <see cref="PatchedWithAttribute"/>
///   patches, the fewest it needs, or a LoggedIn scenario's every patch (<see cref="PatchedWithEveryPatchAttribute"/>),
///   and the ones every scenario needs (<see cref="PatchedApps.Always"/>: "E2E fake Reddit"…), and installs it
///   (<see cref="PatchedApps"/>: once per set of patches and bundle, and only when it isn't the one installed already;
///   <see cref="ScenarioOrder"/> runs the scenarios of one set together);
/// - a fresh app per scenario: stopped and its data cleared, as just installed but with its notifications denied (so
///   Android doesn't ask, on any device), and Downloads/BaconReader emptied, so scenarios share nothing (no login, no setting, no cache, no
///   saved image); a LoggedIn scenario's app starts logged in with the test account, as the fake hands it the login at
///   its start, once its Given says "the test account is logged in" (<see cref="Reddit.Reddit.TheTestAccountIsLoggedIn"/>);
/// - for a Manager scenario (<see cref="PatchSet.ByTheManager"/>), none of the patching: the phone as a user has it
///   before patching the first time, the patcher's manager installed, as just installed, no BaconReader, and the clean
///   APK in Downloads (<see cref="TheManager"/>); after it, BaconReader, which the manager signed, uninstalled;
/// - an Appium session on the phone (<see cref="Screen.Phone"/>, the scenario's <c>[PlayOnPhone]</c>) that leaves the
///   app alone until the scenario opens it: one for the run, which the next scenario plays on too (opening one took
///   ~10 s and closing it ~2 s, 6 min of a 59 min run of the LoggedIn scenarios, 2026-11-07); a new one when it is gone
///   or after a scenario that failed, which may have left it broken;
/// - when the run records (<c>E2E_VIDEO_DIR</c>): records the screen from before the app opens to the end
///   (<see cref="ScreenRecording"/>), with a ring drawn where each tap lands, before it (<see cref="OnScreen"/>), and
///   saves the video, also when the scenario fails,
///   with its record next to it (title, Gherkin, screen, patches, GIF name, domain folder, when the main screen first
///   showed, whether it passed);
/// - puts the phone's animations back as they were, when the scenario turned them on (<see cref="Animations"/>);
/// - gives the scenario its <see cref="Phone"/>.
/// </summary>
public abstract class BaseE2E : IAsyncLifetime
{
    private static readonly TimeSpan CommandTimeout = TimeSpan.FromMinutes(2);
    private const string DownloadsFolder = Infrastructure.Phone.Downloads.Folder;
    private static readonly SemaphoreSlim StartingFakeReddit = new(1, 1);
    private static FakeRedditServer? fakeReddit;
    private static AndroidDriver? session;

    private AndroidDriver? driver;
    private ScreenRecording? recording;
    private GherkinMarking? marking;
    private Phone.Phone phone = null!;
    private Reddit.Reddit reddit = null!;
    private PatchSet patches = new PatchSet.Only([]);
    private Screen screen;
    private readonly Stopwatch sinceRecording = new();
    private readonly Stopwatch playing = new();
    private double? appShownAt;

    /// <summary>
    /// The phone as the user holds it: Android's screens and BaconReader on it. Asking for it starts a statement of the
    /// scenario, which the recording marks (<see cref="GherkinMarking"/>).
    /// </summary>
    protected Phone.Phone Phone
    {
        [MethodImpl(MethodImplOptions.NoInlining)]
        get
        {
            marking?.NoteCaller();
            return phone;
        }

        private set => phone = value;
    }

    /// <summary>
    /// The fake Reddit the app talks to: a Given builds the scenario's Reddit data here. Asking for it starts a statement,
    /// as <see cref="Phone"/> does.
    /// </summary>
    protected Reddit.Reddit Reddit
    {
        [MethodImpl(MethodImplOptions.NoInlining)]
        get
        {
            marking?.NoteCaller(reddit: true);
            return reddit;
        }

        private set => reddit = value;
    }

    /// <summary>
    /// The Appium session itself, for the explorer only (<c>Exploring/</c>), which taps whatever a command names. A
    /// scenario goes through <see cref="Phone"/> (E2E-TEST-CODE-RULES.md, rule a).
    /// </summary>
    private protected AndroidDriver Driver => driver ?? throw new InvalidOperationException("The Appium session isn't open.");

    /// <summary>
    /// The fake Reddit's world, for the explorer only, which lists what the app sent. A scenario goes through
    /// <see cref="Reddit"/>.
    /// </summary>
    private protected FakeReddit.World.RedditWorld World =>
        fakeReddit?.World ?? throw new InvalidOperationException("The fake Reddit isn't running.");

    public async ValueTask InitializeAsync()
    {
        Assert.SkipWhen(
            E2EDevice.AppiumUrl is null,
            "E2E_APPIUM_URL isn't set: end-to-end tests need the phone (README, \"The phone\").");
        RunLog.Started();
        playing.Start();

        var fake = await StartFakeRedditAsync();
        fake.World.Reset();
        fake.World.AddAccount(TestAccount.UserName, TestAccount.Password);
        Reddit = new Reddit.Reddit(fake.World);

        screen = ReadScreen();
        patches = ReadPatches();
        fake.World.MarkScenarioStart();
        if (patches is PatchSet.ByTheManager)
        {
            // A Manager scenario patches the app itself, through the patcher's manager, as a user does the first time.
            await TheManager.PrepareAsync();
        }
        else
        {
            var apk = await PatchedApps.PatchAsync(patches);
            await PatchedApps.InstallAsync(apk);
            await FakeRedditLink.EnsureAsync();
            await PatchedApps.ResetAsync();
        }

        await HomeScreen.ShowAsync();
        await Commands.ShellAsync($"rm -rf {DownloadsFolder}");
        driver = await Task.Run(OpenOrReuseSession);
        Phone = new Phone.Phone(driver, patches, NoteAppShown);

        if (E2EDevice.VideoDirectory is not null)
        {
            try
            {
                // A Manager scenario's Given sets up no fake Reddit: its video starts on the home screen.
                if (patches is not PatchSet.ByTheManager)
                {
                    await SetupPage.ShowAsync();
                }

                recording = await ScreenRecording.StartAsync();
                sinceRecording.Start();
                OnScreen.DrawTapsOn(driver, recording);
                marking = StartMarking(recording);
            }
            catch (Exception)
            {
                // xunit doesn't dispose a test whose start failed.
                await CloseAsync(passed: false);
                throw;
            }
        }
    }

    public async ValueTask DisposeAsync()
    {
        var unhandled = fakeReddit is null ? [] : UnhandledRequests.Of(fakeReddit.World);
        var passed = TestContext.Current.TestState?.Result == TestResult.Passed && unhandled.IsEmpty;
        await CloseAsync(passed);
        if (playing.IsRunning)
        {
            RunLog.Ended(passed, playing.Elapsed);
        }
        GC.SuppressFinalize(this);
        if (!unhandled.IsEmpty)
        {
            throw new Xunit.Sdk.XunitException(UnhandledRequests.Describe(unhandled));
        }
    }

    // The fake Reddit, started by the first scenario of the run, on the port the phone's forward reaches.
    private static async Task<FakeRedditServer> StartFakeRedditAsync()
    {
        await StartingFakeReddit.WaitAsync();
        try
        {
            return fakeReddit ??= await FakeRedditServer.StartAsync(E2EDevice.FakeRedditUrl);
        }
        finally
        {
            StartingFakeReddit.Release();
        }
    }

    // Ends the recording and the scenario on the Appium session (once), and saves the video with the scenario's record.
    private async Task CloseAsync(bool passed)
    {
        var closing = driver;
        driver = null;
        await Animations.PutBackAsync();
        if (recording is not null)
        {
            var stopping = recording;
            recording = null;
            if (marking is not null)
            {
                var ending = marking;
                marking = null;
                await ending.EndAsync(passed, TestContext.Current.TestState?.ExceptionStackTraces ?? []);
            }

            await SaveRecordingAsync(stopping, passed);
        }

        if (closing is not null)
        {
            // Stopped over adb, not with Appium's TerminateApp: after a recording of minutes, the "dumpsys activity
            // processes" it runs first timed out at Appium's 20 s over the slow link, and failed a scenario that passed.
            await Commands.ShellAsync($"am force-stop {E2EDevice.Package}");
            if (patches is PatchSet.ByTheManager)
            {
                await TheManager.CleanUpAsync();
            }
            else if (E2EDevice.VideoDirectory is not null)
            {
                await SetupPage.CloseAsync();
            }

            OnScreen.ForgetScenarioOn(closing);
            if (!passed)
            {
                session = null;
                await Task.Run(() => Quit(closing));
            }
        }
    }

    // The run's session, if it still answers, or a new one. Scenarios play one after another (xunit.runner.json), so
    // one session at a time. Asking the screen's orientation is one round trip to UiAutomator2 on the phone (~0.19 s);
    // asking whether the keyboard shows ran a system query there and took ~4.4 s (2026-11-08).
    private static AndroidDriver OpenOrReuseSession()
    {
        if (session is not null)
        {
            try
            {
                _ = session.Orientation;
                return session;
            }
            catch (WebDriverException)
            {
                Quit(session);
            }
        }

        session = OpenDriver();
        AppDomain.CurrentDomain.ProcessExit -= QuitSession;
        AppDomain.CurrentDomain.ProcessExit += QuitSession;
        return session;
    }

    private static void QuitSession(object? sender, EventArgs e)
    {
        if (session is not null)
        {
            Quit(session);
        }
    }

    private static void Quit(AndroidDriver ending)
    {
        try
        {
            ending.Quit();
        }
        catch (WebDriverException)
        {
            // Gone already: Appium ends a session it hasn't heard from in newCommandTimeout.
        }
    }

    // A session that doesn't touch the app: BaseE2E installs and resets it, the scenario opens it.
    // skipServerInstallation / skipDeviceInitialization: Appium's helper apps stay installed on the phone (README, "The phone").
    private static AndroidDriver OpenDriver()
    {
        var options = new AppiumOptions
        {
            PlatformName = "Android",
            AutomationName = "UiAutomator2",
        };
        options.AddAdditionalAppiumOption("udid", E2EDevice.AppiumUdid);
        options.AddAdditionalAppiumOption("noReset", true);
        options.AddAdditionalAppiumOption("autoLaunch", false);
        options.AddAdditionalAppiumOption("newCommandTimeout", 300);
        // UiAutomator2 waits for the app to go idle before each command, up to 10 s, and BaconReader's dialogs never
        // do: each lookup on one stood still for those 10 s, on screen. The scenarios wait for what they need themselves.
        options.AddAdditionalAppiumOption("waitForIdleTimeout", 0);
        if (Environment.GetEnvironmentVariable("E2E_APPIUM_INSTALL_HELPERS") is not "1")
        {
            options.AddAdditionalAppiumOption("skipServerInstallation", true);
            options.AddAdditionalAppiumOption("skipDeviceInitialization", true);
        }
        else
        {
            // Installing the helper apps over a slow link to the phone (a cloud session's, ~3–4 Mbit/s) takes longer
            // than Appium's 20 s defaults.
            options.AddAdditionalAppiumOption("uiautomator2ServerInstallTimeout", 180_000);
            options.AddAdditionalAppiumOption("adbExecTimeout", 180_000);
        }

        return new AndroidDriver(E2EDevice.AppiumUrl!, options, CommandTimeout);
    }

    // The setup page in Chrome and the app, which a recording switches between (GherkinMarking). Off the test's own
    // thread: GherkinMarking stands still in a property's getter, which can't await.
    private sealed class Screens(BaseE2E scenario) : IRecordedScreens
    {
        public void ShowSetupPage() => Task.Run(SetupPage.BringToFrontAsync).GetAwaiter().GetResult();

        public void ShowApp() => Task.Run(SetupPage.ShowAppAsync).GetAwaiter().GetResult();

        // Says in the log how long it holds for how many new words, to tune GherkinMarking.ReadingTime, and when the page
        // doesn't show it in time: the recording then goes on without it.
        public TimeSpan WaitUntilSetupPageShowsTheFake()
        {
            if (fakeReddit is not { } fake)
            {
                return GherkinMarking.SetupHold;
            }

            if (fake.World.WaitUntilSetupShown(SetupPage.ShowingTimeout) is not { } words)
            {
                TestContext.Current.SendDiagnosticMessage(
                    $"{scenario.GetType().Name}: the setup page didn't show the fake's setup within {SetupPage.ShowingTimeout.TotalSeconds:0} s.");
                return GherkinMarking.SetupHold;
            }

            var hold = GherkinMarking.ReadingTime(words);
            TestContext.Current.SendDiagnosticMessage($"{scenario.GetType().Name}: setup page: {words} new words, held {hold.TotalSeconds:0.0} s.");
            return hold;
        }
    }

    // The first time the main screen shows, in seconds into the video: the run's startup time in the PR's post.
    private void NoteAppShown()
    {
        if (appShownAt is null && sinceRecording.IsRunning)
        {
            appShownAt = sinceRecording.Elapsed.TotalSeconds;
        }
    }

    // The screen the scenario's [PlayOnPhone] row plays it on (its one argument).
    private static Screen ReadScreen() =>
        TestContext.Current.Test is IXunitTest { TestMethodArguments: [Screen played] } ? played : Screen.Phone;

    private PatchSet ReadPatches() =>
        (ReadMethod() is { } method ? PatchSet.Of(method) : null) ?? new PatchSet.Only([]);

    private MethodInfo? ReadMethod() =>
        TestContext.Current.TestMethod?.MethodName is { } name ? GetType().GetMethod(name) : null;

    // Marks the Gherkin's lines in the recording as the scenario plays them; none when its code doesn't follow its Gherkin
    // line for line (ScenarioStepsTests says where), or for the explorer, which has no Gherkin.
    private GherkinMarking? StartMarking(ScreenRecording started)
    {
        var at = Stopwatch.GetTimestamp();
        var method = ReadMethod();
        var gherkin = method?.GetCustomAttribute<TestDescriptionAttribute>()?.Gherkin;
        if (method is null || gherkin is null)
        {
            return null;
        }

        return ScenarioSteps.Read(method, Gherkin.Read(gherkin).Text).Match<GherkinMarking?>(
            read => new GherkinMarking(read.Steps, started, GetType(), at, patches is PatchSet.ByTheManager ? null : new Screens(this)),
            failed =>
            {
                TestContext.Current.SendDiagnosticMessage($"{GetType().Name}.{method.Name}: no Gherkin marks: {failed.Why}");
                return null;
            });
    }

    private async Task SaveRecordingAsync(ScreenRecording stopping, bool passed)
    {
        var videos = E2EDevice.VideoDirectory!;
        var method = TestContext.Current.TestMethod?.MethodName ?? "unnamed";
        var gherkin = Gherkin.Read(ReadMethod()?.GetCustomAttribute<TestDescriptionAttribute>()?.Gherkin ?? "");
        var domain = ScenarioNaming.ToDomainFolder(GetType());
        var gifName = ScenarioNaming.ToGifName(method, screen);
        var folder = Path.Combine(videos, domain);
        var marks = await stopping.StopAsync(Path.Combine(folder, gifName + ".mp4"));
        var record = new ScenarioRecording(
            domain,
            GetType().Name,
            method,
            gherkin.Title.Length > 0 ? gherkin.Title : method,
            gherkin.Text,
            screen.ToString().ToLowerInvariant(),
            gifName,
            patches.ToShownText(),
            appShownAt,
            passed,
            marks);
        await File.WriteAllTextAsync(Path.Combine(folder, gifName + ".json"), JsonSerializer.Serialize(record, RecordingJson));
        TestContext.Current.SendDiagnosticMessage($"{GetType().Name}.{method}: recorded {sinceRecording.Elapsed.TotalSeconds:0} s");
    }

    private static readonly JsonSerializerOptions RecordingJson = new() { WriteIndented = true, PropertyNamingPolicy = JsonNamingPolicy.CamelCase };
}
