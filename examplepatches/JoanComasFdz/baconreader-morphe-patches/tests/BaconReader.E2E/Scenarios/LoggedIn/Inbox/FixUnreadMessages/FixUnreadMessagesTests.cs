// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;
using BaconReader.E2E.Infrastructure.Reddit;
using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Scenarios.LoggedIn.Inbox;

/// <summary>
/// "Fix unread messages": "Mark read" on the last unread message turns the orange inbox envelope back to normal, and
/// clears the new messages notification; opening the inbox marks as read the unread messages past its first page, and
/// only that page sets the envelope; "Mark unread", which Reddit answers with 404, is gone. The notification isn't
/// played: the tests deny BaconReader's notifications, and BaconReader's own background check posts it.
/// </summary>
public sealed class FixUnreadMessagesTests : BaseE2E
{
    [Theory, PlayOnPhone]
    [PatchedWithEveryPatch]
    [TestDescription("""
        @phone
        Scenario: Fix unread messages turns the inbox envelope back to normal once every message is read
          Given the test account has an unread message "Old subject" saying "Old message"
          And the test account has 100 read messages
          And the test account has an unread message "First subject" saying "First message"
          And the test account has an unread message "Second subject" saying "Second message"
          And Reddit has a post "Hello from r/e2e" in r/e2e
          And BaconReader is patched with every patch
          And the test account is logged in
          And BaconReader is open
          When I open the left menu
          And I tap "Inbox"
          # The inbox's first page holds 100 messages, so "Old subject" is on its second page, behind the read ones.
          # Opening the inbox marks it read: nothing else would.
          And I tap the message "Second message"
          Then the message's menu offers "Reply", "Mark read", "Open profile" and "Block user", in this order
          When I tap "Mark read"
          # The second page has no unread message.
          And I scroll to the end of the inbox
          And I go back to the posts
          # "First subject" is still unread: the second page doesn't turn the envelope back to normal.
          Then the left menu's button shows the orange envelope
          When I open the left menu
          And I tap "Inbox"
          And I tap the message "Second message"
          # A read message: the patch removed "Mark unread", which Reddit answers with 404.
          Then the message's menu offers "Reply", "Open profile" and "Block user", in this order
          When I tap Back
          And I tap the message "First message"
          And I tap "Mark read"
          And I go back to the posts
          # Without the fix, "Old subject" keeps the envelope orange here.
          Then the left menu's button shows no orange envelope
          # On the setup page: the fake Reddit records what BaconReader sent.
          And Reddit got "First subject", "Old subject" and "Second subject" marked as read
        """)]
    public async Task FixUnreadMessagesTurnsTheInboxEnvelopeBackToNormalOnceEveryMessageIsRead(Screen screen)
    {
        // Given
        Reddit.TheTestAccountHasAnUnreadMessage("Old subject", "Old message");
        Reddit.TheTestAccountHasReadMessages(100);
        Reddit.TheTestAccountHasAnUnreadMessage("First subject", "First message");
        Reddit.TheTestAccountHasAnUnreadMessage("Second subject", "Second message");
        Reddit.HasAPost("Hello from r/e2e", "e2e");
        Reddit.TheTestAccountIsLoggedIn();
        await Phone.BaconReader.OpenAsync();

        // When
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Inbox());
        await Phone.BaconReader.Inbox.WaitUntilShownAsync();
        // The inbox's first page holds 100 messages, so "Old subject" is on its second page, behind the read ones.
        // Opening the inbox marks it read: nothing else would.
        await Phone.BaconReader.Inbox.ClickMessageAsync("Second message");
        await Phone.BaconReader.MessageMenu.WaitUntilShownAsync();

        // Then
        var unreadMenu = await Phone.BaconReader.MessageMenu.ReadAsync();
        Asserting.That(unreadMenu).OffersInThisOrder(
            new MessageMenuEntry.Reply(),
            new MessageMenuEntry.MarkRead(),
            new MessageMenuEntry.OpenProfile(),
            new MessageMenuEntry.BlockUser());

        // When
        await Phone.BaconReader.MessageMenu.ClickAsync(new MessageMenuEntry.MarkRead());
        // The second page has no unread message.
        await Phone.BaconReader.Inbox.ScrollToTheEndAsync();
        await Phone.BaconReader.GoBackToThePostsAsync();

        // Then
        // "First subject" is still unread: the second page doesn't turn the envelope back to normal.
        var oneUnread = await Phone.BaconReader.Main.LeftMenu.ReadButtonAsync();
        Asserting.That(oneUnread).ShowsTheOrangeEnvelope();

        // When
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Inbox());
        await Phone.BaconReader.Inbox.WaitUntilShownAsync();
        await Phone.BaconReader.Inbox.ClickMessageAsync("Second message");
        await Phone.BaconReader.MessageMenu.WaitUntilShownAsync();

        // Then
        // A read message: the patch removed "Mark unread", which Reddit answers with 404.
        var readMenu = await Phone.BaconReader.MessageMenu.ReadAsync();
        Asserting.That(readMenu).OffersInThisOrder(
            new MessageMenuEntry.Reply(),
            new MessageMenuEntry.OpenProfile(),
            new MessageMenuEntry.BlockUser());

        // When
        await Phone.GoBackAsync();
        await Phone.BaconReader.Inbox.ClickMessageAsync("First message");
        await Phone.BaconReader.MessageMenu.WaitUntilShownAsync();
        await Phone.BaconReader.MessageMenu.ClickAsync(new MessageMenuEntry.MarkRead());
        await Phone.BaconReader.GoBackToThePostsAsync();

        // Then
        // Without the fix, "Old subject" keeps the envelope orange here.
        var noneUnread = await Phone.BaconReader.Main.LeftMenu.ReadButtonAsync();
        // On the setup page: the fake Reddit records what BaconReader sent.
        var read = Reddit.ReadMessagesMarkedAsRead();
        Asserting.That(noneUnread).ShowsNoOrangeEnvelope();
        Asserting.That(read).MarkedAsRead("First subject", "Old subject", "Second subject");
    }
}
