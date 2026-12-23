/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-22.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.*;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.music.sponsorblock.objects.CategoryBehaviour;
import app.morphe.extension.music.sponsorblock.objects.SegmentCategory;
import app.morphe.extension.music.sponsorblock.objects.SponsorSegment;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class SavedSkipTimesTest {
    @Rule public final TemporaryFolder folder = new TemporaryFolder();
    private SavedSkipTimes cache;

    @Before public void setup() {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "9.45.51";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        cache = new SavedSkipTimes(folder.getRoot());
    }

    @Test public void cachedSegmentsFollowCurrentBehaviourAndNeverCarrySkipOnceAcrossPlays() throws Exception {
        SegmentCategory intro = SegmentCategory.INTRO;
        var previous = intro.behaviour;
        try {
            var segment = new SponsorSegment(intro, "uuid", 0, 15_250, true);
            cache.write("clip", "server", "intro", new SponsorSegment[]{segment});
            intro.behaviour = CategoryBehaviour.SKIP_AUTOMATICALLY_ONCE;
            var first = cache.read("clip", "server")[0];
            assertEquals(segment, first);
            assertTrue(first.isLocked);
            first.didAutoSkipped = true;
            assertFalse(first.shouldAutoSkip());

            var reopened = new SavedSkipTimes(folder.getRoot());
            assertTrue(reopened.read("clip", "server")[0].shouldAutoSkip());
            intro.behaviour = CategoryBehaviour.IGNORE;
            assertFalse(reopened.read("clip", "server")[0].shouldAutoSkip());
            assertNull(reopened.read("song", "server"));
            assertNull(reopened.read("clip", "another"));
        } finally {
            intro.behaviour = previous;
        }
    }

    @Test public void emptyAnswersExpireForRefreshButRemainUsableOffline() throws Exception {
        cache.write("song", "server", "intro", new SponsorSegment[0]);
        long saved = new File(folder.getRoot(), "song").lastModified();
        assertTrue(cache.fresh("song", "server", "intro", saved));
        assertFalse(cache.fresh("song", "server", "outro", saved));
        assertFalse(cache.fresh("song", "server", "intro", saved + TimeUnit.DAYS.toMillis(8)));
        assertEquals(0, cache.read("song", "server").length);
    }

    @Test public void incompleteWritesNeverReplaceGoodSkipsAndCleanupKeepsOnlyOwnedCopies() throws Exception {
        var skip = new SponsorSegment(SegmentCategory.OUTRO, "id", 201_010, 212_000, false);
        cache.write("clip", "server", "outro", new SponsorSegment[]{skip});
        cache.write("clip", "server", "outro", new SponsorSegment[]{
                new SponsorSegment(SegmentCategory.INTRO, null, 0, 700, true)});
        assertArrayEquals(new SponsorSegment[]{skip}, cache.read("clip", "server"));
        Files.write(new File(folder.getRoot(), "song").toPath(), new byte[]{0, 0, 0, 1, 1});
        assertNull(cache.read("song", "server"));
        cache.retainOnly("clip"::equals);
        assertFalse(new File(folder.getRoot(), "song").exists());
        assertEquals(skip, cache.read("clip", "server")[0]);
        cache.delete("clip");
        assertNull(cache.read("clip", "server"));
    }
}
