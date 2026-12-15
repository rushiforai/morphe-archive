// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using BaconReader.E2E.Infrastructure.Reddit;
using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on the media viewer.</summary>
public static class MediaViewerSnapshotAssertions
{
    /// <summary>The media shows its loading bar with "<paramref name="size"/>", such as "GIF · 0.4 MB".</summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsItsLoadingBarWith(this AssertingThat<MediaViewerSnapshot> that, string size)
    {
        var shown = that.InstanceToAssert.Loading;
        Assert.True(
            shown == $"Loading media, {size}",
            shown is null ? $"The media shows no loading bar, but one with \"{size}\" was expected." : $"The media's loading bar shows \"{shown}\", but \"Loading media, {size}\" was expected.");
        return that;
    }

    /// <summary>The media shows its loading bar as failed: "Media failed to load".</summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsItsLoadingBarAsFailed(this AssertingThat<MediaViewerSnapshot> that)
    {
        var shown = that.InstanceToAssert.Loading;
        Assert.True(
            shown == "Media failed to load",
            shown is null ? "The media shows no loading bar, but one that failed was expected." : $"The media's loading bar shows \"{shown}\", but \"Media failed to load\" was expected.");
        return that;
    }

    /// <summary>
    /// The gallery shows its strip of thumbnails, and its image's loading bar as failed: "Media failed to load".
    /// </summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsTheGalleryWithItsLoadingBarAsFailed(this AssertingThat<MediaViewerSnapshot> that)
    {
        var viewer = that.InstanceToAssert;
        Assert.True(
            viewer.GalleryThumbnails > 0 && viewer.Loading == "Media failed to load",
            viewer.GalleryThumbnails == 0
                ? "The media viewer shows no gallery, but one whose image failed to load was expected."
                : viewer.Loading is null ? "The gallery's image shows no loading bar, but one that failed was expected." : $"The gallery's loading bar shows \"{viewer.Loading}\", but \"Media failed to load\" was expected.");
        return that;
    }

    /// <summary>The media's player plays a video.</summary>
    public static AssertingThat<MediaViewerSnapshot> PlaysTheVideo(this AssertingThat<MediaViewerSnapshot> that)
    {
        Assert.True(that.InstanceToAssert.PlaysAVideo, "The media viewer shows no video, but one playing was expected.");
        return that;
    }

    /// <summary>The media shows no loading bar.</summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsNoLoadingBar(this AssertingThat<MediaViewerSnapshot> that)
    {
        var shown = that.InstanceToAssert.Loading;
        Assert.True(shown is null, $"The media shows its loading bar, \"{shown}\", but none was expected.");
        return that;
    }

    /// <summary>
    /// The gallery shows, its image over a strip of its <paramref name="count"/> thumbnails, its loading bar gone: the
    /// first image, which Reddit served whole (<c>RedditGalleryRequestsSnapshot</c>).
    /// </summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsTheGalleryWith(this AssertingThat<MediaViewerSnapshot> that, int count)
    {
        var viewer = that.InstanceToAssert;
        Assert.True(
            viewer.GalleryThumbnails == count && viewer.Loading is null,
            $"The gallery shows {viewer.GalleryThumbnails} thumbnails{(viewer.Loading is null ? "" : $" and its loading bar, \"{viewer.Loading}\"")}, but its first image over {count} thumbnails was expected.");
        return that;
    }

    /// <summary>
    /// The gallery shows its image <paramref name="position"/> of <paramref name="count"/>: its image over
    /// <paramref name="count"/> thumbnails, with an arrow to the image before unless it's the first, and one to the image
    /// after unless it's the last.
    /// </summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsItsImage(this AssertingThat<MediaViewerSnapshot> that, int position, int count)
    {
        var viewer = that.InstanceToAssert;
        Assert.True(
            viewer.GalleryThumbnails == count && viewer.ShowsGalleryBack == position > 1 && viewer.ShowsGalleryForward == position < count,
            $"The gallery shows {viewer.GalleryThumbnails} thumbnails, {(viewer.ShowsGalleryBack ? "an" : "no")} arrow to the image before and "
            + $"{(viewer.ShowsGalleryForward ? "an" : "no")} arrow to the image after, but its image {position} of {count} was expected.");
        return that;
    }

    /// <summary>The media shows the message "<paramref name="text"/>" in its place.</summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsTheMessage(this AssertingThat<MediaViewerSnapshot> that, string text)
    {
        var shown = that.InstanceToAssert.Message;
        Assert.True(
            shown == text,
            shown is null ? $"The media shows no message, but \"{text}\" was expected." : $"The media shows the message \"{shown}\", but \"{text}\" was expected.");
        return that;
    }

    /// <summary>The media shows an image.</summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsAnImage(this AssertingThat<MediaViewerSnapshot> that)
    {
        Assert.True(that.InstanceToAssert.ShowsAnImage, "BaconReader shows no image, but one was expected.");
        return that;
    }

    /// <summary>BaconReader's browser shows <paramref name="page"/>: a web page, its host in the toolbar.</summary>
    public static AssertingThat<MediaViewerSnapshot> ShowsThePage(this AssertingThat<MediaViewerSnapshot> that, WebPage page)
    {
        var viewer = that.InstanceToAssert;
        Assert.True(viewer.ShowsAPage, "BaconReader's browser shows no web page, but one was expected.");
        Assert.True(
            viewer.Title == page.Host,
            $"BaconReader's browser shows a page of \"{viewer.Title}\", but one of \"{page.Host}\" was expected.");
        return that;
    }
}
