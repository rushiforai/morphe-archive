// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;
using BaconReader.E2E.Infrastructure.Reddit;
using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Scenarios.LoggedIn.Comments;

/// <summary>
/// "Keep replies to blocked users": once I block a user with "Block User" in the menu of their comment, and with
/// BaconReader's "Hide Blocked User comments" on, as it is by default, the thread opened again shows their comment as
/// only "Comment from a blocked user", and its replies under it, where BaconReader left them out with it. Off,
/// BaconReader shows the comment as any other, and the patch leaves it as it is.
/// </summary>
public sealed class KeepRepliesToBlockedUsersTests : BaseE2E
{
    [Theory, PlayOnPhone]
    [PatchedWithEveryPatch]
    [TestDescription("""
        @phone
        Scenario: Keep replies to blocked users shows the replies to the comment of a user I block under a placeholder
          Given Reddit has a post "Blocked thread" in r/e2e
          And the post "Blocked thread" has a comment by u/e2e_troll "Troll comment"
          And the comment "Troll comment" has a reply "Reply to the troll"
          And the comment "Reply to the troll" has a reply "Nested reply"
          And the post "Blocked thread" has a comment "Normal comment"
          And BaconReader is patched with every patch
          And the test account is logged in
          And BaconReader is open
          When I tap the post "Blocked thread"
          Then the comment by u/e2e_troll shows "Troll comment"
          And the comment "Reply to the troll" shows one level under the comment by u/e2e_troll
          When I swipe the comment "Troll comment" to its action bar
          And I tap "More options" in the comment's action bar
          And I tap "Block User"
          And I tap "OK" on "Are you sure you want to block this user?"
          # On the setup page: the fake Reddit records what BaconReader sent.
          Then Reddit got the test account's block of u/e2e_troll
          # The comment shows its action bar until Back. BaconReader shows the open thread as it was: the next one it opens has the block.
          When I tap Back
          And I go back to the posts
          And I tap the post "Blocked thread"
          # "Hide Blocked User comments" (Settings → Detail View) is on by default.
          Then the comment by u/e2e_troll shows only "Comment from a blocked user"
          And the post shows no "Troll comment"
          And the comment "Reply to the troll" shows one level under the comment by u/e2e_troll
          And the comment "Nested reply" shows one level under "Reply to the troll"
          And the comment "Normal comment" shows at the top level
          When I go back to the posts
          And I open the left menu
          And I tap "Settings"
          And I tap "Detail View"
          And I tap "Hide Blocked User comments"
          And I go back to the posts
          And I tap the post "Blocked thread"
          # Off, BaconReader shows a blocked user's comment as any other: the patch leaves it as it is.
          Then the comment by u/e2e_troll shows "Troll comment"
          And the comment "Reply to the troll" shows one level under the comment by u/e2e_troll
        """)]
    public async Task KeepRepliesToBlockedUsersShowsTheRepliesToTheCommentOfAUserIBlockUnderAPlaceholder(Screen screen)
    {
        // Given
        Reddit.HasAPost("Blocked thread", "e2e");
        Reddit.ThePost("Blocked thread").HasACommentBy("Troll comment", "e2e_troll");
        Reddit.ThePost("Blocked thread").TheComment("Troll comment").HasAReply("Reply to the troll");
        Reddit.ThePost("Blocked thread").TheComment("Reply to the troll").HasAReply("Nested reply");
        Reddit.ThePost("Blocked thread").HasAComment("Normal comment");
        Reddit.TheTestAccountIsLoggedIn();
        await Phone.BaconReader.OpenAsync();

        // When
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Blocked thread");
        await Phone.BaconReader.Detail.Comments.WaitUntilShownAsync();

        // Then
        var before = await Phone.BaconReader.Detail.Comments.ReadShownAsync();
        Asserting.That(before)
            .ShowsTheCommentBy("e2e_troll", "Troll comment")
            .ShowsOneLevelUnder("Reply to the troll", "Troll comment");

        // When
        await Phone.BaconReader.Detail.Comments.SwipeToActionBarAsync("Troll comment");
        await Phone.BaconReader.Detail.Comments.WaitUntilActionBarShownAsync();
        await Phone.BaconReader.Detail.Comments.ClickActionBarMoreOptionsAsync();
        await Phone.BaconReader.PostMenu.WaitUntilShownAsync();
        await Phone.BaconReader.PostMenu.ClickAsync(new PostMenuEntry.BlockUser());
        await Phone.BaconReader.BlockUserConfirmation.WaitUntilShownAsync();
        await Phone.BaconReader.BlockUserConfirmation.ClickOkAsync();
        await Reddit.WaitUntilUserBlockedAsync("e2e_troll");

        // Then
        // On the setup page: the fake Reddit records what BaconReader sent.
        var blocks = Reddit.ReadBlockedUsers();
        Asserting.That(blocks).GotTheBlockOf("e2e_troll");

        // When
        await Phone.GoBackAsync();
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Blocked thread");
        await Phone.BaconReader.Detail.Comments.WaitUntilShownAsync();

        // Then
        // "Hide Blocked User comments" (Settings → Detail View) is on by default.
        var blocked = await Phone.BaconReader.Detail.Comments.ReadShownAsync();
        Asserting.That(blocked)
            .ShowsOnly("Comment from a blocked user")
            .ShowsNoComment("Troll comment")
            .ShowsOneLevelUnder("Reply to the troll", "Comment from a blocked user")
            .ShowsOneLevelUnder("Nested reply", "Reply to the troll")
            .ShowsAtTheTopLevel("Normal comment");

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.DetailView());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.DetailView());
        await Phone.BaconReader.Settings.WaitUntilSectionShownAsync(new SettingsSection.DetailView());
        await Phone.BaconReader.Settings.TickAsync(new BaconReaderSetting.HideBlockedUserComments());
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Blocked thread");
        await Phone.BaconReader.Detail.Comments.WaitUntilShownAsync();

        // Then
        // Off, BaconReader shows a blocked user's comment as any other: the patch leaves it as it is.
        var shown = await Phone.BaconReader.Detail.Comments.ReadShownAsync();
        Asserting.That(shown)
            .ShowsTheCommentBy("e2e_troll", "Troll comment")
            .ShowsOneLevelUnder("Reply to the troll", "Troll comment");
    }
}
