// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using JoanComasFdz.AssertingThat;

namespace BaconReader.E2E.Infrastructure.Phone.BaconReader.Screens;

/// <summary>What a test checks on how an image of a text is drawn.</summary>
public static class ImageDrawingSnapshotAssertions
{
    /// <summary>The image is drawn across the text's width, to the right edge of its view.</summary>
    public static AssertingThat<ImageDrawingSnapshot> FillsTheTextsWidth(this AssertingThat<ImageDrawingSnapshot> that)
    {
        Assert.True(
            that.InstanceToAssert.DrawnToItsRightEdge,
            "The image of the post's text leaves the right part of its view empty, but drawn across the text's width was expected.");
        return that;
    }
}
