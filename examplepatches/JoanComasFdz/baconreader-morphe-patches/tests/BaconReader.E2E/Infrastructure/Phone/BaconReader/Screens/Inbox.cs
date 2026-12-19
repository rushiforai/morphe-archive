// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Drawing;
using OpenQA.Selenium.Appium.Android;
using OpenQA.Selenium.Interactions;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>The inbox (InboxActivity), which the left menu's "Inbox" opens: the account's messages, newest first.</summary>
public sealed class Inbox(AndroidDriver driver)
{
    private static readonly OpenQA.Selenium.By Body = Locate.AppId("bodyView");
    private static readonly OpenQA.Selenium.By Label = Locate.AppId("labelView");
    private static readonly OpenQA.Selenium.By Subject = Locate.AppId("subjectView");

    /// <summary>Waits until the inbox shows a message.</summary>
    public Task WaitUntilShownAsync() =>
        Waiting.UntilShownAsync(driver, Body, TimeSpan.FromSeconds(10), "A message in the inbox");

    /// <summary>
    /// The label over the message "<paramref name="subject"/>": "&lt;subject&gt;: from &lt;author&gt;", with the author's
    /// avatar before the name when "Show user avatars" is on.
    /// </summary>
    public Task<InboxMessageSnapshot> ReadMessageAsync(string subject) =>
        OnScreen.ReadAsync(driver, () => new InboxMessageSnapshot(
            subject,
            driver.FindElements(Label).Select(label => label.Text).FirstOrDefault(label => label.StartsWith(subject + ": ", StringComparison.Ordinal))
                ?? throw new InvalidOperationException($"The message \"{subject}\" isn't in the inbox.")));

    /// <summary>What the inbox shows: the subjects of its messages on the screen, top to bottom.</summary>
    public Task<InboxSnapshot> ReadAsync() =>
        OnScreen.ReadAsync(driver, () => new InboxSnapshot([.. driver.FindElements(Subject).OrderBy(subject => subject.Location.Y).Select(subject => subject.Text.Trim())]));

    /// <summary>Taps the private message "<paramref name="subject"/>", by its subject, which opens its menu.</summary>
    public Task ClickTheMessageAsync(string subject) => OnScreen.PressAsync(driver, Locate.AppIdWithText("subjectView", subject));

    /// <summary>
    /// Scrolls the inbox to its end, a flick at a time, until it moves no more: it loads its next page of 100 messages
    /// as it gets there, so a list that stopped is flicked again once the page had time to come.
    /// </summary>
    public Task ScrollToTheEndAsync() =>
        OnScreen.DoAsync(driver, () =>
        {
            var flicks = 0;
            var shown = Listed();
            while (true)
            {
                if (++flicks == 200)
                {
                    throw new InvalidOperationException("The inbox didn't reach its end after 200 flicks.");
                }

                var moved = FlickDown(ref shown);
                if (!moved)
                {
                    Thread.Sleep(NextPage);
                    if (!FlickDown(ref shown))
                    {
                        return;
                    }
                }
            }
        });

    /// <summary>Taps the message saying "<paramref name="body"/>", which opens its menu.</summary>
    public Task ClickMessageAsync(string body) => OnScreen.PressAsync(driver, Locate.AppIdWithText("bodyView", body));

    // How long the inbox's next page takes to come from the fake Reddit, at most.
    private static readonly TimeSpan NextPage = TimeSpan.FromSeconds(3);

    // A flick up the screen's middle; true when the messages on the screen moved.
    private bool FlickDown(ref string shown)
    {
        var screen = driver.Manage().Window.Size;
        var x = screen.Width / 2;
        var from = new Point(x, screen.Height * 3 / 4);
        var to = new Point(x, screen.Height / 4);
        var finger = new PointerInputDevice(PointerKind.Touch, "finger");
        var swipe = new ActionSequence(finger, 0);
        swipe.AddAction(finger.CreatePointerMove(CoordinateOrigin.Viewport, from.X, from.Y, TimeSpan.Zero));
        swipe.AddAction(finger.CreatePointerDown(MouseButton.Touch));
        swipe.AddAction(finger.CreatePointerMove(CoordinateOrigin.Viewport, to.X, to.Y, TimeSpan.FromMilliseconds(50)));
        swipe.AddAction(finger.CreatePointerUp(MouseButton.Touch));
        OnScreen.PerformSwipe(driver, swipe, from, to);
        var before = shown;
        shown = Listed();
        return shown != before;
    }

    // The messages on the screen: each one's place and text.
    private string Listed()
    {
        var screen = ScreenSnapshot.Take(driver);
        return string.Join('\n', screen.WithAppId("subjectView").Concat(screen.WithAppId("bodyView")).Select(view => $"{view.Bounds.Y} {view.Text}"));
    }
}

/// <summary>The inbox: the subjects of the messages on the screen, top to bottom.</summary>
public sealed record InboxSnapshot(System.Collections.Immutable.ImmutableArray<string> Subjects);

/// <summary>A message of the inbox: its subject, and the label over it ("Hello: from ￼ e2e_sender").</summary>
public sealed record InboxMessageSnapshot(string Subject, string Label);
