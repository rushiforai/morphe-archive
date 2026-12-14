/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ShortsMenuOriginTest {
    private static final int REEL = 1;
    private static final int REEL_HEADER = 2;
    private static final int ELEMENTS_HEADER = 3;
    private static final int PANEL = 4;
    private static final int TOOLBAR = 5;
    private static final int APP_BAR = 6;

    @Test
    public void feedToolbarOutsideReelOwnsActionsButNotInAnEngagementPanel() {
        var bar = group(APP_BAR);
        var toolbar = group(TOOLBAR);
        var menu = anchor(toolbar);
        assertFalse(isPlayerAnchor(menu));

        bar.addView(toolbar);
        assertTrue(isPlayerAnchor(menu));
        assertFalse(isPlayerAnchor(anchor(bar)));

        group(PANEL).addView(bar);
        assertFalse(isPlayerAnchor(menu));
    }

    @Test
    public void onlyTheActualReelHeaderOwnsShortsActions() {
        var reel = group(REEL);
        var header = group(REEL_HEADER);
        var comments = group(PANEL);
        reel.addView(header);
        reel.addView(comments);

        assertTrue(isPlayerAnchor(anchor(header)));
        assertFalse(isPlayerAnchor(anchor(comments)));
        assertFalse(isPlayerAnchor(anchor(reel)));
        assertFalse(isPlayerAnchor(anchor(group(ELEMENTS_HEADER))));
        assertFalse(isPlayerAnchor(null));
    }

    @Test
    public void sameAnchorIsReevaluatedAfterRebindAndPanelWinsOverGenericHeader() {
        var reel = group(REEL);
        var panel = group(PANEL);
        var header = group(ELEMENTS_HEADER);
        reel.addView(panel);
        reel.addView(header);
        var button = anchor(header);

        assertTrue(isPlayerAnchor(button));

        reel.removeView(header);
        panel.addView(header);
        assertFalse(isPlayerAnchor(button));

        panel.removeView(header);
        reel.addView(header);
        assertTrue(isPlayerAnchor(button));
    }

    @Test
    public void nestedCommentSheetCannotUseOrConsumePlayerSheetTemplate() {
        var sheets = new ShortsMenuOrigin.Sheets();
        var playerMenu = new Object();
        var commentMenu = new Object();
        var playerRow = new Object();

        sheets.bind(playerMenu, true);
        sheets.rememberTemplate(playerMenu, playerRow, false);
        sheets.bind(commentMenu, false);
        sheets.rememberTemplate(commentMenu, new Object(), false);

        assertNull(sheets.takeTemplate(commentMenu));
        assertSame(playerRow, sheets.takeTemplate(playerMenu));
    }

    @Test
    public void reusedSheetDoesNotInheritOwnershipOrTemplateFromPreviousBuild() {
        var sheets = new ShortsMenuOrigin.Sheets();
        var sheet = new Object();
        var firstPlayerRow = new Object();
        var nextPlayerRow = new Object();

        sheets.bind(sheet, true);
        sheets.rememberTemplate(sheet, firstPlayerRow, false);
        assertSame(firstPlayerRow, sheets.takeTemplate(sheet));
        sheets.markCustomRowsAdded(sheet);
        assertTrue(sheets.hasCustomRows(sheet));

        sheets.bind(sheet, false);
        sheets.rememberTemplate(sheet, new Object(), false);
        assertFalse(sheets.hasCustomRows(sheet));
        assertNull(sheets.takeTemplate(sheet));

        sheets.bind(sheet, true);
        sheets.rememberTemplate(sheet, new Object(), true);
        sheets.rememberTemplate(sheet, nextPlayerRow, false);
        sheets.rememberTemplate(sheet, new Object(), false);
        assertSame(nextPlayerRow, sheets.takeTemplate(sheet));
        assertNull(sheets.takeTemplate(sheet));
        assertFalse(sheets.hasCustomRows(sheet));
    }

    private static FrameLayout group(int id) {
        var group = new FrameLayout(RuntimeEnvironment.getApplication());
        group.setId(id);
        return group;
    }

    private static View anchor(FrameLayout parent) {
        var view = new View(RuntimeEnvironment.getApplication());
        parent.addView(view);
        return view;
    }

    private static boolean isPlayerAnchor(View anchor) {
        return ShortsMenuOrigin.isPlayerAnchor(anchor, REEL, new int[]{REEL_HEADER, ELEMENTS_HEADER},
                new int[]{PANEL}, TOOLBAR, APP_BAR);
    }
}
