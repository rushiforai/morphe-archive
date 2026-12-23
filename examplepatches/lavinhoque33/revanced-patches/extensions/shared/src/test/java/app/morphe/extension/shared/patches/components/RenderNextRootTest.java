/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-22.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.patches.components;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import com.google.protobuf.ByteString;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.Element;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementIdentifierProperties;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementProperties;
import app.morphe.extension.youtube.patches.components.FeedComponentsFilter;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class RenderNextRootTest {
    private static final String ROOT = "video_metadata.e-wb|888e0b462bd24706";
    private static final ByteString ELEMENT = Element.newBuilder().setProperties(ElementProperties.newBuilder()
            .setIdentifierProperties(ElementIdentifierProperties.newBuilder().setIdentifier(ROOT))).build().toByteString();
    private static final ByteString ENABLED = ByteString.copyFrom(new byte[]{120, 1});

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.49.128";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }

    @Test
    public void templateWithNoInlineCssKeepsItsRendererInEitherFieldOrder() throws Exception {
        for (ByteString wire : new ByteString[]{ELEMENT.concat(ENABLED), ENABLED.concat(ELEMENT)}) {
            byte[] bytes = wire.toByteArray();
            assertEquals(ROOT, LithoFilterPatch.renderNextIdentifier(bytes));
            assertSame(bytes, LithoFilterPatch.filterRenderNextRoot(bytes));
        }
    }

    @Test
    public void subscriptionsHidesTheWholeRenderNextShelfButNotOrdinaryVideos() {
        Filter filter = new FeedComponentsFilter();
        boolean previous = Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.get();
        PlayerType.setFromString("NONE");
        FeedComponentsFilter.setBrowseId("FEsubscriptions");
        try {
            Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.save(true);
            assertTrue(hidesShelf(filter, "post_base_wrapper_slim.eml-fe|1"));
            assertTrue(hidesShelf(filter, "lockup.eml-fe|1 FEpost_home"));
            assertFalse(hidesShelf(filter, "video_card.eml-fe|1"));

            Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.save(false);
            assertFalse(hidesShelf(filter, "post_base_wrapper_slim.eml-fe|1"));
        } finally {
            Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.save(previous);
            FeedComponentsFilter.clearBrowseId();
        }
    }

    private static boolean hidesShelf(Filter filter, String card) {
        String identifier = "horizontal_shelf.eml-fe|285712ab5887a1d3";
        String path = LithoFilterPatch.renderNextRootPath(identifier);
        byte[] buffer = card.getBytes(StandardCharsets.US_ASCII);
        for (StringFilterGroup group : filter.pathCallbacks) {
            var match = group.check(path);
            if (match.isFiltered() && filter.isFiltered(path, identifier, "", buffer, group,
                    Filter.FilterContentType.PATH, match.getMatchedIndex())) return true;
        }
        return false;
    }

    @Test
    public void nestedOrDisabledFlagDoesNotSwitchALithoItem() throws Exception {
        ByteString nested = ByteString.copyFrom(new byte[]{10, 2, 120, 1});
        assertNull(LithoFilterPatch.renderNextIdentifier(nested.concat(ELEMENT).toByteArray()));
        assertNull(LithoFilterPatch.renderNextIdentifier(ELEMENT.concat(ByteString.copyFrom(new byte[]{120, 0}))
                .toByteArray()));
        byte[] truncated = {120, 1, 18, 10, 1};
        assertSame(truncated, LithoFilterPatch.filterRenderNextRoot(truncated));
    }
}
