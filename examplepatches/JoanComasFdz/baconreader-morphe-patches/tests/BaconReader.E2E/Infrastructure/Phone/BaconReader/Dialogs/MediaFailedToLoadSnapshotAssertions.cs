// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Dialogs;

/// <summary>What a test checks on "Media failed to load".</summary>
public static class MediaFailedToLoadSnapshotAssertions
{
    /// <summary>The dialog is "Media failed to load".</summary>
    public static AssertingThat<MediaFailedToLoadSnapshot> IsMediaFailedToLoad(this AssertingThat<MediaFailedToLoadSnapshot> that)
    {
        var title = that.InstanceToAssert.Title;
        Assert.True(title == "Media failed to load", $"The dialog's title is \"{title}\", but \"Media failed to load\" was expected.");
        return that;
    }

    /// <summary>The details name the post "<paramref name="title"/>": "Title: …".</summary>
    public static AssertingThat<MediaFailedToLoadSnapshot> ShowsThePost(this AssertingThat<MediaFailedToLoadSnapshot> that, string title) =>
        Shows(that, $"Title: {title}", $"the post \"{title}\"");

    /// <summary>The details show the address <paramref name="address"/>, a path the fake Reddit serves media at.</summary>
    public static AssertingThat<MediaFailedToLoadSnapshot> ShowsTheAddress(this AssertingThat<MediaFailedToLoadSnapshot> that, string address) =>
        Shows(that, address, $"the address {address}");

    /// <summary>The details show the error "<paramref name="error"/>".</summary>
    public static AssertingThat<MediaFailedToLoadSnapshot> ShowsTheError(this AssertingThat<MediaFailedToLoadSnapshot> that, string error) =>
        Shows(that, error, $"\"{error}\"");

    private static AssertingThat<MediaFailedToLoadSnapshot> Shows(AssertingThat<MediaFailedToLoadSnapshot> that, string text, string what)
    {
        var details = that.InstanceToAssert.Details;
        Assert.True(details.Contains(text, StringComparison.Ordinal), $"The details of \"Media failed to load\" don't show {what}; they show:\n{details}");
        return that;
    }
}
