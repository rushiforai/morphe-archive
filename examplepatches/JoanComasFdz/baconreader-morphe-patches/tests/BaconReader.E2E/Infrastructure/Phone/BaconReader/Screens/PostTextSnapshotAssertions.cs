// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on a text post's text.</summary>
public static class PostTextSnapshotAssertions
{
    /// <summary>The post's text shows the paragraphs <paramref name="paragraphs"/>, in this order, and no other.</summary>
    public static AssertingThat<PostTextSnapshot> ShowsTheParagraphs(this AssertingThat<PostTextSnapshot> that, params string[] paragraphs)
    {
        var shown = Paragraphs(that.InstanceToAssert.Text);
        Assert.True(
            shown.SequenceEqual(paragraphs),
            $"The post's text shows {Listed(shown)}, but {Listed(paragraphs)} was expected.");
        return that;
    }

    private static string[] Paragraphs(string text) =>
        [.. text.Split("\n\n").Select(paragraph => paragraph.Trim()).Where(paragraph => paragraph.Length > 0)];

    private static string Listed(IEnumerable<string> paragraphs) => string.Join(", ", paragraphs.Select(paragraph => $"\"{paragraph}\""));

    /// <summary>The post's text is <paramref name="text"/>, and shows <paramref name="images"/> images under it.</summary>
    public static AssertingThat<PostTextSnapshot> ShowsTheTextWithImages(this AssertingThat<PostTextSnapshot> that, string text, int images)
    {
        var post = that.InstanceToAssert;
        Assert.True(
            post.Text == text && post.Images == images,
            $"The post's text shows \"{post.Text}\" and {post.Images} images, but \"{text}\" and {images} images were expected.");
        return that;
    }
}
