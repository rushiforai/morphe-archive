/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.feed;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import android.app.Activity;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/**
 * Show author region on the feed: what the creator's row should say for the video on screen,
 * written once and put back exactly, and the row PineDrama bound to that video found among the
 * rows the pager keeps either side.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AuthorRegionTest {
    private static final int NAME_ID = 0x7f0a0001;

    /** Stands in for the Aweme the player says is on screen. */
    public static final class Clip {
        public final String aid;
        public final String region;
        public final Author author;

        Clip(String aid, String handle, String region) {
            this.aid = aid;
            this.region = region;
            this.author = new Author(handle);
        }
    }

    public static final class Author {
        public final String uniqueId;

        Author(String uniqueId) {
            this.uniqueId = uniqueId;
        }
    }

    /** Stands in for the creator row component, which hands over its container view. */
    public static final class RowComponent {
        public final Object containerView;

        RowComponent(Object containerView) {
            this.containerView = containerView;
        }
    }

    /** Stands in for the VideoItemParams the row is bound with. */
    public static final class Params {
        public final Object aweme;

        Params(Object aweme) {
            this.aweme = aweme;
        }
    }

    private boolean regionPatched;
    private boolean ratePatched;

    @Before public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        regionPatched = SettingsStatus.authorRegionEnabled;
        ratePatched = SettingsStatus.engagementRateEnabled;
        SettingsStatus.authorRegionEnabled = true;
        SettingsStatus.engagementRateEnabled = false;
        AuthorRegion.setNameViewId(NAME_ID);
        AuthorRegion.resetForTests();
    }

    @After public void tearDown() {
        AuthorRegion.resetForTests();
        AuthorRegion.setNameViewId(0);
        Settings.SHOW_AUTHOR_REGION.resetToDefault();
        Settings.SHOW_AUTHOR_HANDLE.resetToDefault();
        Settings.REGION_AS_FLAG.resetToDefault();
        SettingsStatus.authorRegionEnabled = regionPatched;
        SettingsStatus.engagementRateEnabled = ratePatched;
    }

    @Test public void eachSwitchOnlyEverAsksForItsOwnValue() {
        Clip clip = new Clip("1", " creator ", " gb ");
        assertNull("both switches start off", AuthorRegion.decoration(clip));

        Settings.SHOW_AUTHOR_REGION.save(true);
        assertArrayEquals(new String[]{null, "GB"}, AuthorRegion.decoration(clip));

        Settings.SHOW_AUTHOR_REGION.save(false);
        Settings.SHOW_AUTHOR_HANDLE.save(true);
        assertArrayEquals(new String[]{"creator", null}, AuthorRegion.decoration(clip));

        Settings.SHOW_AUTHOR_REGION.save(true);
        assertArrayEquals(new String[]{"creator", "GB"}, AuthorRegion.decoration(new Clip("2", "creator", "gb")));
        assertNull("a video with no region and no handle asks for nothing",
                AuthorRegion.decoration(new Clip("3", " ", null)));
    }

    /** A switch restored from a backup does nothing in a build without Show author region. */
    @Test public void theRegionSwitchesNeedTheirOwnPatch() {
        Settings.SHOW_AUTHOR_REGION.save(true);
        Settings.SHOW_AUTHOR_HANDLE.save(true);
        SettingsStatus.authorRegionEnabled = false;
        assertNull(AuthorRegion.decoration(new Clip("1", "creator", "gb")));
    }

    @Test public void theCountryIsAppendedOnceAndRemovedAgain() {
        TextView name = new TextView(RuntimeEnvironment.getApplication());
        name.setText("Ann");
        AuthorRegion.decorate(name, null, "GB");
        assertEquals("Ann" + AuthorRegion.SEPARATOR + "GB", name.getText().toString());
        AuthorRegion.decorate(name, null, "GB");
        assertEquals("written once, however often the row lays out",
                "Ann" + AuthorRegion.SEPARATOR + "GB", name.getText().toString());

        AuthorRegion.restore();
        assertEquals("Ann", name.getText().toString());
    }

    @Test public void theHandleReplacesTheDisplayName() {
        TextView name = new TextView(RuntimeEnvironment.getApplication());
        name.setText("Ann");
        AuthorRegion.decorate(name, "creator", "GB");
        assertEquals("@creator" + AuthorRegion.SEPARATOR + "GB", name.getText().toString());

        // PineDrama rebinds the row with the next creator's name; that text is left alone.
        name.setText("Bea");
        AuthorRegion.restore();
        assertEquals("Bea", name.getText().toString());
    }

    /** The pager keeps the rows either side attached, so the bound video decides which is meant. */
    @Test public void theRowBoundToTheVideoOnScreenIsFound() {
        ActivityController<Activity> feed = Robolectric.buildActivity(Activity.class).setup();
        try {
            LinearLayout content = new LinearLayout(feed.get());
            content.setOrientation(LinearLayout.VERTICAL);
            LinearLayout rowA = row(feed.get(), "Ann");
            LinearLayout rowB = row(feed.get(), "Bea");
            content.addView(rowA);
            content.addView(rowB);
            feed.get().setContentView(content);
            feed.visible();

            Clip a = new Clip("101", "ann", "gb");
            Clip b = new Clip("102", "bea", "fr");
            AuthorRegion.onRowBound(new RowComponent(rowA), new Params(a));
            AuthorRegion.onRowBound(new RowComponent(rowB), new Params(b));

            assertSame(rowA.findViewById(NAME_ID), AuthorRegion.findName(feed.get(), a));
            assertSame(rowB.findViewById(NAME_ID), AuthorRegion.findName(feed.get(), b));
            assertSame("the same video by id", rowA.findViewById(NAME_ID),
                    AuthorRegion.findName(feed.get(), new Clip("101", "ann", "gb")));
            assertNull("no row is bound to this video", AuthorRegion.findName(feed.get(), new Clip("103", "x", "us")));

            // A recycled row bound to another video belongs to that video now.
            AuthorRegion.onRowBound(new RowComponent(rowA), new Params(b));
            assertNull(AuthorRegion.findName(feed.get(), a));
        } finally {
            feed.pause().stop().destroy();
        }
    }

    private static LinearLayout row(Activity activity, String text) {
        LinearLayout row = new LinearLayout(activity);
        TextView name = new TextView(activity);
        name.setId(NAME_ID);
        name.setText(text);
        row.addView(name);
        return row;
    }
}
