/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import app.fakh.extension.shared.Features;
import java.util.ArrayList;

/** Leaves the items the user hid out of the list of the repository screen. */
public final class RepositoryMenu {
    /** The key of the Fakh Patches row that opens the sheet of items. */
    static final String FEATURE = "fakh_repository_menu";
    private static final String HIDE = "fakh_repository_menu_hide_";

    /** The items, each with the name of the app's own kind for it, its label, and the icon and color the app gives it. */
    static final String[][] ITEMS = {
        {"PULL_REQUESTS", "Pull requests", "ic_git_pull_request_16", "blue_400"},
        {"ISSUES", "Issues", "ic_issue_opened_16", "green_400"},
        {"DISCUSSIONS", "Discussions", "ic_comment_discussion_16", "purple_500"},
        {"MERGE_QUEUE", "Merge queue", "ic_git_merge_queue_16", "menuButtonOtherBackground"},
        {"ACTIONS", "Actions", "ic_play_16", "yellow_500"},
        {"AGENT_TASKS", "Agents", "ic_agent_16", "pink_600"},
        {"PROJECTS", "Projects", "ic_table_16", "gray_400"},
        {"RELEASES", "Releases", "ic_tag_16", "gray_700"},
        {"CONTRIBUTORS", "Contributors", "ic_people_16", "orange_600"},
        {"WATCHERS", "Watchers", "ic_eye_16", "yellow_500"},
        {"LICENSE", "License", "ic_law_16", "red_500"},
        {"BROWSE_CODE", "Code", "ic_file_code_16", "menuButtonOtherBackground"},
        {"COMMITS", "Commits", "ic_git_commit_16", "menuButtonOtherBackground"},
    };

    private RepositoryMenu() {
    }

    /** A row of the repository screen that is one of the items. The patch makes the app's rows implement it. */
    public interface Row {
        /** The name of the item the row opens. */
        String fakhKind();
    }

    /**
     * Adds a row of the repository screen to its list unless the row is an item the user hid. The patch calls this in
     * place of the list's own add while the app builds the screen.
     *
     * @param list The rows of the screen.
     * @param row  The row to add.
     * @return What the list's add returns.
     */
    public static boolean add(ArrayList<Object> list, Object row) {
        if (row instanceof Row && hidden(((Row) row).fakhKind())) return true;
        return list.add(row);
    }

    /** Whether the user hid the item of this kind. */
    static boolean hidden(String kind) {
        if (!Features.has(FEATURE)) return false;
        // More only expands these three, so it has nothing to open once they are all hidden.
        if ("MORE".equals(kind)) {
            return hidden("CONTRIBUTORS") && hidden("WATCHERS") && hidden("LICENSE");
        }
        return Features.value(HIDE + kind, false);
    }

    /** Hides or shows an item. */
    static void hide(String kind, boolean hide) {
        Features.set(HIDE + kind, hide);
    }
}
