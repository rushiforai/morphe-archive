// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure;
using BaconReader.E2E.Infrastructure.Phone;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;
using BaconReader.E2E.Infrastructure.Reddit;
using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Scenarios.LoggedIn.Media;

/// <summary>
/// "Save RedGIFs videos": "Save" saves a RedGIFs post's video to the device. BaconReader only knew Gfycat's videos, so a
/// RedGIFs post's "Save" saved it to the profile without asking, and the video's menu had no "Save". The video is
/// saved in HD under RedGIFs' own name; a video RedGIFs deleted isn't saved, and BaconReader says why. The first save
/// asks for a folder: Downloads/BaconReader.
/// </summary>
public sealed class SaveRedgifsVideosTests : BaseE2E
{
    [Theory, PlayOnPhone]
    [PatchedWithEveryPatch]
    [TestDescription("""
        @phone
        Scenario: Save RedGIFs videos saves a RedGIFs post's video to the device
          Given Reddit has a RedGIFs post "Funny clip" in r/e2e
          And Reddit has a RedGIFs post "Second clip" in r/e2e
          And Reddit has a RedGIFs post "Deleted clip" in r/e2e whose video was deleted
          And BaconReader is patched with every patch
          And the test account is logged in
          And BaconReader is open
          When I select the "e2e" feed
          And I tap "More options" in the toolbar
          And I tap "List View"
          And I tap the thumbnail of "Funny clip"
          And I tap "More options" in the toolbar
          # BaconReader offered only "Share", "Comments", "Refresh" and "Open in Browser" on a RedGIFs video.
          Then the menu offers "Save" after "Open in Browser"
          When I tap "Save"
          And I tap "SAVE TO DEVICE" on "Where do you want to save?"
          And I tap "OPEN" on "Image storage location"
          And I choose the folder Downloads/BaconReader
          # RedGIFs' own name of the video, as in its address: redgifs.com/watch/efakea.
          Then Downloads/BaconReader holds only "efakea.mp4"
          # Not on the screen: the test reads the phone's files.
          And "efakea.mp4" is RedGIFs' HD video of "Funny clip"
          # A video not played yet: BaconReader looks it up as it saves it.
          When I go back to the posts
          And I tap the post "Second clip"
          And I tap the menu button of the post's bar
          And I tap "Save"
          # BaconReader saved a RedGIFs post to the profile without asking.
          Then "Where do you want to save?" offers "SAVE TO DEVICE" and "SAVE TO PROFILE"
          When I tap "SAVE TO DEVICE" on "Where do you want to save?"
          Then Downloads/BaconReader holds only "efakea.mp4" and "efakeb.mp4"
          When I tap the menu button of the post's bar
          And I tap "Save"
          And I tap "SAVE TO PROFILE" on "Where do you want to save?"
          # On the setup page: the fake Reddit records what BaconReader sent.
          Then Reddit got "Second clip" saved to the test account's profile
          When I go back to the posts
          And I tap the post "Deleted clip"
          And I tap the menu button of the post's bar
          And I tap "Save"
          And I tap "SAVE TO DEVICE" on "Where do you want to save?"
          # After BaconReader's own "Downloading has started", "Improve post media loading" tells why RedGIFs gave no video.
          Then BaconReader shows "This RedGIFs video was deleted"
          And Downloads/BaconReader holds only "efakea.mp4" and "efakeb.mp4"
        """)]
    public async Task SaveRedGIFsVideosSavesARedGIFsPostsVideoToTheDevice(Screen screen)
    {
        // Given
        Reddit.HasARedGifsPost("Funny clip", "e2e");
        Reddit.HasARedGifsPost("Second clip", "e2e");
        Reddit.HasARedGifsPostWhoseVideoWasDeleted("Deleted clip", "e2e");
        Reddit.TheTestAccountIsLoggedIn();
        await Phone.BaconReader.OpenAsync();

        // When
        await Phone.BaconReader.Main.Toolbar.SelectFeedAsync(new Feed.Subreddit("e2e"));
        await Phone.BaconReader.Main.Toolbar.WaitUntilFeedShownAsync(new Feed.Subreddit("e2e"));
        await Phone.BaconReader.Main.Posts.WaitUntilPostsShownAsync();
        await Phone.BaconReader.Main.Toolbar.ClickMoreOptionsAsync();
        await Phone.BaconReader.Main.Toolbar.MoreOptions.WaitUntilShownAsync();
        await Phone.BaconReader.Main.Toolbar.MoreOptions.ClickAsync(new OverflowMenuEntry.ListView());
        await Phone.BaconReader.Main.Posts.WaitUntilShownAsRowsAsync();
        await Phone.BaconReader.Main.Posts.ClickThumbnailAsync("Funny clip");
        await Phone.BaconReader.MediaViewer.WaitUntilVideoPlaysAsync();
        await Phone.BaconReader.MediaViewer.ClickMoreOptionsAsync();
        await Phone.BaconReader.MediaViewer.MoreOptions.WaitUntilEntryShownAsync(new OverflowMenuEntry.OpenInBrowser());

        // Then
        // BaconReader offered only "Share", "Comments", "Refresh" and "Open in Browser" on a RedGIFs video.
        var videoMenu = await Phone.BaconReader.MediaViewer.MoreOptions.ReadAsync();
        Asserting.That(videoMenu).OffersAfter(new OverflowMenuEntry.Save(), new OverflowMenuEntry.OpenInBrowser());

        // When
        await Phone.BaconReader.MediaViewer.MoreOptions.ClickAsync(new OverflowMenuEntry.Save());
        await Phone.BaconReader.WhereToSave.WaitUntilShownAsync();
        await Phone.BaconReader.WhereToSave.ClickSaveToDeviceAsync();
        await Phone.BaconReader.ImageStorageLocation.WaitUntilShownAsync();
        await Phone.BaconReader.ImageStorageLocation.ClickOpenAsync();
        await Phone.FolderPicker.WaitUntilShownAsync();
        await Phone.FolderPicker.ChooseDownloadsBaconReaderAsync();
        await Phone.Downloads.WaitUntilFileSavedAsync("efakea.mp4");

        // Then
        // RedGIFs' own name of the video, as in its address: redgifs.com/watch/efakea.
        var first = await Phone.Downloads.ReadAsync();
        // Not on the screen: the test reads the phone's files.
        var funnyClip = Reddit.ReadRedGifsVideoOf("Funny clip");
        Asserting.That(first)
            .HoldsOnly("efakea.mp4")
            .HoldsAsTheHdVideo("efakea.mp4", funnyClip);

        // When
        // A video not played yet: BaconReader looks it up as it saves it.
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Second clip");
        await Phone.BaconReader.Detail.WaitUntilPostShownAsync("Second clip");
        await Phone.BaconReader.Detail.ClickMenuButtonAsync();
        await Phone.BaconReader.PostMenu.WaitUntilShownAsync();
        await Phone.BaconReader.PostMenu.ClickAsync(new PostMenuEntry.Save());
        await Phone.BaconReader.WhereToSave.WaitUntilShownAsync();

        // Then
        // BaconReader saved a RedGIFs post to the profile without asking.
        var whereToSave = await Phone.BaconReader.WhereToSave.ReadAsync();
        Asserting.That(whereToSave).OffersSavingToTheDeviceAndToTheProfile();

        // When
        await Phone.BaconReader.WhereToSave.ClickSaveToDeviceAsync();
        await Phone.Downloads.WaitUntilFileSavedAsync("efakeb.mp4");

        // Then
        var second = await Phone.Downloads.ReadAsync();
        Asserting.That(second).HoldsOnly("efakea.mp4", "efakeb.mp4");

        // When
        await Phone.BaconReader.Detail.ClickMenuButtonAsync();
        await Phone.BaconReader.PostMenu.WaitUntilShownAsync();
        await Phone.BaconReader.PostMenu.ClickAsync(new PostMenuEntry.Save());
        await Phone.BaconReader.WhereToSave.WaitUntilShownAsync();
        await Phone.BaconReader.WhereToSave.ClickSaveToProfileAsync();
        await Reddit.WaitUntilPostSavedToTheProfileAsync("Second clip");

        // Then
        // On the setup page: the fake Reddit records what BaconReader sent.
        var saved = Reddit.ReadPostsSavedToTheProfile();
        Asserting.That(saved).SavedToTheProfile("Second clip");

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickPostAsync("Deleted clip");
        await Phone.BaconReader.Detail.WaitUntilPostShownAsync("Deleted clip");
        await Phone.BaconReader.Detail.ClickMenuButtonAsync();
        await Phone.BaconReader.PostMenu.WaitUntilShownAsync();
        await Phone.BaconReader.PostMenu.ClickAsync(new PostMenuEntry.Save());
        await Phone.BaconReader.WhereToSave.WaitUntilShownAsync();
        await Phone.BaconReader.WhereToSave.ClickSaveToDeviceAsync();
        await Phone.Toast.WaitUntilShownAsync("This RedGIFs video was deleted");

        // Then
        // After BaconReader's own "Downloading has started", "Improve post media loading" tells why RedGIFs gave no video.
        var toast = await Phone.Toast.ReadAsync();
        var third = await Phone.Downloads.ReadAsync();
        Asserting.That(toast).Says("This RedGIFs video was deleted");
        Asserting.That(third).HoldsOnly("efakea.mp4", "efakeb.mp4");
    }
}
