// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure;
using BaconReader.E2E.Infrastructure.Phone;
using BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;
using BaconReader.E2E.Infrastructure.Reddit;
using BaconReader.E2E.Infrastructure.Vocabulary;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Scenarios.LoggedIn.Media;

/// <summary>
/// "Imgur proxy": BaconReader loads the images on i.imgur.com through the proxy "Imgur proxy" picks, DuckDuckGo's or the
/// one "Custom proxy URL" names, and every other image as before. The post's image is at Imgur's own address, which
/// "E2E fake Reddit" doesn't move: the fake answers it only through a proxy. With the proxy off, the phone would ask the
/// real Imgur, so no round opens it then.
/// </summary>
public sealed class ImgurProxyTests : BaseE2E
{
    [Theory, PlayOnPhone]
    [PatchedWithEveryPatch]
    [TestDescription("""
        @phone
        Scenario: Imgur proxy loads Imgur's images through the proxy picked in its setting
          Given Reddit has an image post "Imgur photo" in r/e2e whose image is on Imgur
          And Reddit has an image post "Imgur picture" in r/e2e whose image is on Imgur
          And Reddit has an image post "Reddit photo" in r/e2e
          And BaconReader is patched with every patch
          And the test account is logged in
          And BaconReader is open
          When I select the "e2e" feed
          And I tap "More options" in the toolbar
          And I tap "List View"
          And I open the left menu
          And I tap "Settings"
          And I tap "Patches"
          And I scroll to "Imgur proxy"
          And I tap "Imgur proxy"
          Then "Imgur proxy" offers "Off", "DuckDuckGo" and "Custom", in this order
          And "Off" is selected
          When I select "DuckDuckGo"
          And I go back to the posts
          And I tap the thumbnail of "Imgur photo"
          Then BaconReader shows the image of "Imgur photo"
          # On the setup page: the fake DuckDuckGo records what BaconReader asked it for.
          And DuckDuckGo's image proxy served the image of "Imgur photo"
          When I go back to the posts
          And I tap the thumbnail of "Reddit photo"
          Then BaconReader shows the image of "Reddit photo"
          # Only Imgur's images go through the proxy.
          And DuckDuckGo's image proxy served nothing for "Reddit photo"
          When I go back to the posts
          And I open the left menu
          And I tap "Settings"
          And I tap "Patches"
          And I scroll to "Custom proxy URL"
          And I tap "Custom proxy URL"
          And I type the fake image proxy's address in "Custom proxy URL"
          And I tap "OK"
          And I tap "Imgur proxy"
          And I select "Custom"
          And I go back to the posts
          # Another of Imgur's images: BaconReader keeps the ones it loaded, and wouldn't ask for "Imgur photo" again.
          And I tap the thumbnail of "Imgur picture"
          Then BaconReader shows the image of "Imgur picture"
          # On the setup page: the fake image proxy records what BaconReader asked it for.
          And the custom image proxy served the image of "Imgur picture"
          When I tap "More options" in the toolbar
          And I tap "Save"
          And I tap "SAVE TO DEVICE" on "Where do you want to save?"
          And I tap "OPEN" on "Image storage location"
          And I choose the folder Downloads/BaconReader
          # "Save" downloads the image again, through the proxy too.
          Then Downloads/BaconReader holds "imgur_picture.jpg", not empty
          And the custom image proxy served the image of "Imgur picture" again
        """)]
    public async Task ImgurProxyLoadsImgursImagesThroughTheProxyPickedInItsSetting(Screen screen)
    {
        // Given
        Reddit.HasAnImagePostWhoseImageIsOnImgur("Imgur photo", "e2e");
        Reddit.HasAnImagePostWhoseImageIsOnImgur("Imgur picture", "e2e");
        Reddit.HasAnImagePost("Reddit photo", "e2e");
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
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.Patches());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.Patches());
        await Phone.BaconReader.PatchesSettings.WaitUntilShownAsync();
        await Phone.BaconReader.PatchesSettings.ScrollToAsync(new PatchSetting.ImgurProxy());
        await Phone.BaconReader.PatchesSettings.ClickAsync(new PatchSetting.ImgurProxy());
        await Phone.BaconReader.PatchesSettings.WaitUntilChoiceShownAsync(new ImgurProxyChoice.Custom());

        // Then
        var choices = await Phone.BaconReader.PatchesSettings.ReadImgurProxyChoicesAsync();
        Asserting.That(choices)
            .OffersInThisOrder(new ImgurProxyChoice.Off(), new ImgurProxyChoice.DuckDuckGo(), new ImgurProxyChoice.Custom())
            .HasSelected(new ImgurProxyChoice.Off());

        // When
        await Phone.BaconReader.PatchesSettings.SelectAsync(new ImgurProxyChoice.DuckDuckGo());
        await Phone.BaconReader.PatchesSettings.WaitUntilDialogClosedAsync(new PatchSetting.ImgurProxy());
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickThumbnailAsync("Imgur photo");
        await Phone.BaconReader.MediaViewer.WaitUntilImageShownAsync();
        await Reddit.WaitUntilDuckDuckGoServedTheImageOfAsync("Imgur photo");

        // Then
        var throughDuckDuckGo = await Phone.BaconReader.MediaViewer.ReadAsync();
        // On the setup page: the fake DuckDuckGo records what BaconReader asked it for.
        var duckDuckGo = Reddit.ReadRequestsToDuckDuckGoForTheImageOf("Imgur photo");
        Asserting.That(throughDuckDuckGo).ShowsAnImage();
        Asserting.That(duckDuckGo).Served();

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.Posts.ClickThumbnailAsync("Reddit photo");
        await Phone.BaconReader.MediaViewer.WaitUntilImageShownAsync();

        // Then
        var fromReddit = await Phone.BaconReader.MediaViewer.ReadAsync();
        // Only Imgur's images go through the proxy.
        var notThroughDuckDuckGo = Reddit.ReadRequestsToDuckDuckGoForTheImageOf("Reddit photo");
        Asserting.That(fromReddit).ShowsAnImage();
        Asserting.That(notThroughDuckDuckGo).ServedNothing();

        // When
        await Phone.BaconReader.GoBackToThePostsAsync();
        await Phone.BaconReader.Main.LeftMenu.OpenAsync();
        await Phone.BaconReader.Main.LeftMenu.WaitUntilShownAsync();
        await Phone.BaconReader.Main.LeftMenu.ClickAsync(new MenuEntry.Settings());
        await Phone.BaconReader.Settings.WaitUntilShownAsync(new SettingsSection.Patches());
        await Phone.BaconReader.Settings.ClickAsync(new SettingsSection.Patches());
        await Phone.BaconReader.PatchesSettings.WaitUntilShownAsync();
        await Phone.BaconReader.PatchesSettings.ScrollToAsync(new PatchSetting.CustomProxyUrl());
        await Phone.BaconReader.PatchesSettings.ClickAsync(new PatchSetting.CustomProxyUrl());
        await Phone.BaconReader.PatchesSettings.WaitUntilTextFieldShownAsync();
        await Phone.BaconReader.PatchesSettings.TypeAsync(Reddit.TheFakeImageProxysAddress);
        await Phone.BaconReader.PatchesSettings.ClickOkAsync();
        await Phone.BaconReader.PatchesSettings.WaitUntilDialogClosedAsync(new PatchSetting.CustomProxyUrl());
        await Phone.BaconReader.PatchesSettings.ClickAsync(new PatchSetting.ImgurProxy());
        await Phone.BaconReader.PatchesSettings.WaitUntilChoiceShownAsync(new ImgurProxyChoice.Custom());
        await Phone.BaconReader.PatchesSettings.SelectAsync(new ImgurProxyChoice.Custom());
        await Phone.BaconReader.PatchesSettings.WaitUntilDialogClosedAsync(new PatchSetting.ImgurProxy());
        await Phone.BaconReader.GoBackToThePostsAsync();
        // Another of Imgur's images: BaconReader keeps the ones it loaded, and wouldn't ask for "Imgur photo" again.
        await Phone.BaconReader.Main.Posts.ClickThumbnailAsync("Imgur picture");
        await Phone.BaconReader.MediaViewer.WaitUntilImageShownAsync();
        await Reddit.WaitUntilTheCustomImageProxyServedTheImageOfAsync("Imgur picture");

        // Then
        var throughTheCustomProxy = await Phone.BaconReader.MediaViewer.ReadAsync();
        // On the setup page: the fake image proxy records what BaconReader asked it for.
        var customProxy = Reddit.ReadRequestsToTheCustomImageProxyForTheImageOf("Imgur picture");
        Asserting.That(throughTheCustomProxy).ShowsAnImage();
        Asserting.That(customProxy).Served();

        // When
        await Phone.BaconReader.MediaViewer.ClickMoreOptionsAsync();
        await Phone.BaconReader.MediaViewer.MoreOptions.WaitUntilEntryShownAsync(new OverflowMenuEntry.Save());
        await Phone.BaconReader.MediaViewer.MoreOptions.ClickAsync(new OverflowMenuEntry.Save());
        await Phone.BaconReader.WhereToSave.WaitUntilShownAsync();
        await Phone.BaconReader.WhereToSave.ClickSaveToDeviceAsync();
        await Phone.BaconReader.ImageStorageLocation.WaitUntilShownAsync();
        await Phone.BaconReader.ImageStorageLocation.ClickOpenAsync();
        await Phone.FolderPicker.WaitUntilShownAsync();
        await Phone.FolderPicker.ChooseDownloadsBaconReaderAsync();
        await Phone.Downloads.WaitUntilFileSavedAsync("imgur_picture.jpg");
        await Reddit.WaitUntilTheCustomImageProxyServedTheImageOfAsync("Imgur picture");

        // Then
        // "Save" downloads the image again, through the proxy too.
        var saved = await Phone.Downloads.ReadAsync();
        var customProxyAgain = Reddit.ReadRequestsToTheCustomImageProxyForTheImageOf("Imgur picture");
        Asserting.That(saved).Holds("imgur_picture.jpg");
        Asserting.That(customProxyAgain).ServedAgain();
    }
}
