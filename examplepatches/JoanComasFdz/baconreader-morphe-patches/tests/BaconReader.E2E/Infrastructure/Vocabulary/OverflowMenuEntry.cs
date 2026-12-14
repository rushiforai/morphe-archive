// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using Dunet;

namespace BaconReader.E2E.Infrastructure.Vocabulary;

/// <summary>An entry of the menu the main screen's "More options" opens, as it names it. A case is added when a test needs it.</summary>
[Union]
public partial record OverflowMenuEntry
{
    public partial record ListView;

    /// <summary>Offered instead of "List View" while the list shows posts as rows.</summary>
    public partial record CardView;

    /// <summary>The feed's subreddit's sidebar: greyed out by "Disable unavailable sidebar" on feeds without one.</summary>
    public partial record ViewSidebar;

    /// <summary>In the media viewer's "More options": saves the post's media, to the device or the profile.</summary>
    public partial record Save;

    /// <summary>The feed's subreddit's wiki, after "View Sidebar" ("Subreddit wikis"): greyed out on feeds without one.</summary>
    public partial record ViewWiki;

    /// <summary>In BaconReader's browser's "More options": opens the page in the phone's browser, or the app for it.</summary>
    public partial record OpenInBrowser;

    /// <summary>In BaconReader's browser's "More options": shares the page's address.</summary>
    public partial record Share;

    /// <summary>In BaconReader's browser's "More options", on a wiki page ("Subreddit wikis"): the find bar.</summary>
    public partial record FindInPage;

    /// <summary>What the app shows that no case names yet: a failing assertion names it as the app shows it.</summary>
    public partial record Unlisted(string Shown);
}

public static class OverflowMenuEntryShowing
{
    private static readonly OverflowMenuEntry[] Listed = [new OverflowMenuEntry.ListView(), new OverflowMenuEntry.CardView(), new OverflowMenuEntry.ViewSidebar(), new OverflowMenuEntry.Save(), new OverflowMenuEntry.ViewWiki(), new OverflowMenuEntry.OpenInBrowser(), new OverflowMenuEntry.Share(), new OverflowMenuEntry.FindInPage()];

    /// <summary>What the app shows for <paramref name="value"/>.</summary>
    public static string ToShownText(this OverflowMenuEntry value) =>
        value.Match(
            listView => "List View",
            cardView => "Card View",
            viewSidebar => "View Sidebar",
            save => "Save",
            viewWiki => "View Wiki",
            openInBrowser => "Open in Browser",
            share => "Share",
            findInPage => "Find in page",
            unlisted => unlisted.Shown);

    /// <summary>The case the app's <paramref name="shown"/> text names, or <see cref="OverflowMenuEntry.Unlisted"/>.</summary>
    public static OverflowMenuEntry ReadOverflowMenuEntry(string shown) =>
        Listed.FirstOrDefault(value => value.ToShownText() == shown) ?? new OverflowMenuEntry.Unlisted(shown);
}
