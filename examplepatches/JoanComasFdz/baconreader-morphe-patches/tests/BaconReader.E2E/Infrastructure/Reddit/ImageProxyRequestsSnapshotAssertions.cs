// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Reddit;

/// <summary>What a test checks of what an image proxy got: the requests for an image.</summary>
public static class ImageProxyRequestsSnapshotAssertions
{
    /// <summary>The proxy served the image, 200.</summary>
    public static AssertingThat<ImageProxyRequestsSnapshot> Served(this AssertingThat<ImageProxyRequestsSnapshot> that)
    {
        var requests = that.InstanceToAssert;
        Assert.True(requests.Statuses.Contains(200), $"{Capitalized(requests.Proxy)} didn't serve {requests.What}: {Answered(requests)}.");
        return that;
    }

    /// <summary>The proxy served the image again since it was last read, 200.</summary>
    public static AssertingThat<ImageProxyRequestsSnapshot> ServedAgain(this AssertingThat<ImageProxyRequestsSnapshot> that)
    {
        var requests = that.InstanceToAssert;
        Assert.True(requests.ServedSinceLastRead > 0, $"{Capitalized(requests.Proxy)} didn't serve {requests.What} again: {Answered(requests)}.");
        return that;
    }

    /// <summary>The proxy got no request for the image.</summary>
    public static AssertingThat<ImageProxyRequestsSnapshot> ServedNothing(this AssertingThat<ImageProxyRequestsSnapshot> that)
    {
        var requests = that.InstanceToAssert;
        Assert.True(requests.Statuses.IsEmpty, $"{Capitalized(requests.Proxy)} got requests for {requests.What}, answered {string.Join(", ", requests.Statuses)}, but none was expected.");
        return that;
    }

    private static string Answered(ImageProxyRequestsSnapshot requests) =>
        requests.Statuses.IsEmpty ? "BaconReader never asked it" : $"it answered {string.Join(", ", requests.Statuses)}";

    private static string Capitalized(string text) => char.ToUpperInvariant(text[0]) + text[1..];
}
