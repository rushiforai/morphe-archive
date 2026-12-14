// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on the text of an image, GIF or video post under its media.</summary>
public static class PostMediaTextSnapshotAssertions
{
    private const string SeeMore = "...see more";

    /// <summary>The post's text ends with "...see more": it shows short.</summary>
    public static AssertingThat<PostMediaTextSnapshot> ShowsSeeMore(this AssertingThat<PostMediaTextSnapshot> that)
    {
        var text = that.InstanceToAssert.Text ?? throw new Xunit.Sdk.XunitException($"The post's text doesn't show, but ending with \"{SeeMore}\" was expected.");
        Assert.True(text.EndsWith(SeeMore, StringComparison.Ordinal), $"The post's text shows \"{text}\", but ending with \"{SeeMore}\" was expected.");
        return that;
    }

    /// <summary>The post's text doesn't show "...see more": it shows whole.</summary>
    public static AssertingThat<PostMediaTextSnapshot> DoesNotShowSeeMore(this AssertingThat<PostMediaTextSnapshot> that)
    {
        var text = that.InstanceToAssert.Text ?? throw new Xunit.Sdk.XunitException($"The post's text doesn't show, but without \"{SeeMore}\" was expected.");
        Assert.False(text.Contains(SeeMore, StringComparison.Ordinal), $"The post's text shows \"{text}\", but no \"{SeeMore}\" was expected.");
        return that;
    }

    /// <summary>The post's text shows <paramref name="count"/> images under it.</summary>
    public static AssertingThat<PostMediaTextSnapshot> ShowsImages(this AssertingThat<PostMediaTextSnapshot> that, int count)
    {
        Assert.True(
            that.InstanceToAssert.Images == count,
            $"The post's text shows {that.InstanceToAssert.Images} image(s), but {count} were expected.");
        return that;
    }

    /// <summary>The post's media is taller than the part of the screen its text and the text's images take.</summary>
    public static AssertingThat<PostMediaTextSnapshot> TheMediaIsTallerThanTheText(this AssertingThat<PostMediaTextSnapshot> that)
    {
        var snapshot = that.InstanceToAssert;
        Assert.True(
            snapshot.Media.Height > snapshot.TextArea.Height,
            $"The post's image is {snapshot.Media.Height} px high and its text {snapshot.TextArea.Height} px, but the image taller was expected.");
        return that;
    }
}
