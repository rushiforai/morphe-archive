/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.shared.patches.components.Filter.FilterContentType.PATH;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.BrowseEndpoint;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ComponentType;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.Element;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementType;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.HorizontalShelfData;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.HorizontalShelfModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.InnertubeCommand;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.InnertubeCommandHolder;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ShelfHeaderButton;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ShelfHeaderData;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.TemplateConfig;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.UriTemplateConfig;
import app.morphe.extension.youtube.patches.feed.FeedCardLayoutPatch;
import app.morphe.extension.youtube.patches.feed.FeedCardLayoutPatch.FeedCardLayout;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.patches.components.MovieShelfFilterTest")
public class MovieShelfFilterTest {
    private static final String SHELF_TEMPLATE = "horizontal_shelf.eml-fe|b173026575f5293f";
    private static final String SHELF_ROOT = SHELF_TEMPLATE + "|CellType|";
    private static final String STOREFRONT = "FEstorefront";

    private FeedComponentsFilter filter;
    private List<StringFilterGroup> pathGroups;

    @Before
    @SuppressWarnings("unchecked")
    public void setUp() throws Exception {
        FeedFilterHarness.install("21.49.128");
        FeedComponentsFilter.setBrowseId("FEwhat_to_watch");
        Settings.HIDE_MOVIE_SHELF.save(true);
        Settings.HIDE_CAROUSEL_SHELF_HOME.save(false);
        filter = new FeedComponentsFilter();

        Field callbacks = Filter.class.getDeclaredField("pathCallbacks");
        callbacks.setAccessible(true);
        pathGroups = (List<StringFilterGroup>) callbacks.get(filter);
    }

    @Test
    public void hidesStorefrontShelfWithoutMovieChildTemplate() throws Exception {
        // Android sends storefront commands in these header fields. The linked Home variant is modeled here
        // without child cards to exercise the fallback; the Home variant was not captured on the device.
        var header = ShelfHeaderData.newBuilder().setTitle("Películas para ti")
                .setOnTap(browseTo(STOREFRONT, "ogUCKAU%3D"));
        byte[] movie = shelf(header);
        assertTrue(isHidden(SHELF_ROOT, applyLayout(movie, FeedCardLayout.CLASSIC)));
        assertTrue(isHidden(SHELF_ROOT, applyLayout(movie, FeedCardLayout.DEFAULT)));

        header.clearOnTap().setButton(ShelfHeaderButton.newBuilder().setOnTap(browseTo(STOREFRONT, "")));
        assertTrue(isHidden(SHELF_ROOT, shelf(header)));
    }

    @Test
    public void preservesOtherShelvesAndDoesNotFilterDescendants() {
        var header = ShelfHeaderData.newBuilder().setTitle("Primetime movies for you");
        assertFalse(isHidden(SHELF_ROOT, shelf(header.setOnTap(browseTo("FEhistory", "")))));
        assertFalse(isHidden(SHELF_ROOT, shelf(header.clearOnTap().setAccessibilityText(STOREFRONT))));

        // The stock Trending Primetime shows header opens a collection within the same storefront.
        assertFalse(isHidden(SHELF_ROOT, shelf(header.setOnTap(browseTo(STOREFRONT, "kgEDCO0HogUCKAU%3D")))));

        byte[] movie = shelf(header.setOnTap(browseTo(STOREFRONT, "")));
        assertFalse(isHidden(SHELF_ROOT + "ContainerType|", movie));
        assertFalse(isHidden("section.eml-fe|b1|CellType|" + SHELF_ROOT, movie));
    }

    @Test
    public void respectsMovieSettingAndKeepsTheMoviesDestination() throws Exception {
        byte[] linkedShelf = shelf(ShelfHeaderData.newBuilder().setOnTap(browseTo(STOREFRONT, "")));
        byte[] observedShelf = observedMovieCardShelf();

        for (FeedCardLayout layout : List.of(FeedCardLayout.CLASSIC, FeedCardLayout.DEFAULT)) {
            Settings.HIDE_MOVIE_SHELF.save(true);
            FeedComponentsFilter.setBrowseId("FEwhat_to_watch");
            byte[] renderedShelf = applyLayout(observedShelf, layout);
            assertTrue(isHidden(SHELF_ROOT, renderedShelf));

            FeedComponentsFilter.setBrowseId(STOREFRONT);
            assertFalse(isHidden(SHELF_ROOT, linkedShelf));
            assertFalse(isHidden(SHELF_ROOT, renderedShelf));

            FeedComponentsFilter.setBrowseId("FEwhat_to_watch");
            Settings.HIDE_MOVIE_SHELF.save(false);
            assertFalse(isHidden(SHELF_ROOT, linkedShelf));
            assertFalse(isHidden(SHELF_ROOT, renderedShelf));
        }
    }

    private boolean isHidden(String path, byte[] bytes) {
        for (StringFilterGroup group : pathGroups) {
            var match = group.check(path);
            if (match.isFiltered() && filter.isFilteredLazy(path, "", "", () -> bytes,
                    group, PATH, match.getMatchedIndex())) {
                return true;
            }
        }
        return false;
    }

    private static InnertubeCommandHolder browseTo(String browseId, String params) {
        return InnertubeCommandHolder.newBuilder().setInnertubeCommand(InnertubeCommand.newBuilder()
                .setBrowseEndpoint(BrowseEndpoint.newBuilder().setBrowseId(browseId).setParams(params))).build();
    }

    private static byte[] applyLayout(byte[] bytes, FeedCardLayout layout) throws ReflectiveOperationException {
        Method convert = FeedCardLayoutPatch.class.getDeclaredMethod("setFeedCardLayout",
                byte[].class, FeedCardLayout.class);
        convert.setAccessible(true);
        return (byte[]) convert.invoke(null, bytes, layout);
    }

    private static byte[] observedMovieCardShelf() throws IOException {
        // Keep only the header title and one movie-card template URI from the Movies & TV capture.
        // The repeated card path is from the Android 21.49.128 storefront protobuf.
        byte[] card = ProtoNode.encodeString(1, "movie_card.eml-fe|1a0b8e30655f96e3");
        int[] cardFields = {17, 2, 36905, 1, 1, 168777401, 3, 172035250};
        for (int index = cardFields.length - 1; index >= 0; index--) {
            card = ProtoNode.encodeMessage(cardFields[index], card);
        }

        var header = ShelfHeaderData.newBuilder().setTitle("Primetime movies for you");
        var minimalShelf = HorizontalShelfData.parseFrom(card).toBuilder().setHeader(header);
        return shelf(minimalShelf);
    }

    private static byte[] shelf(ShelfHeaderData.Builder header) {
        return shelf(HorizontalShelfData.newBuilder().setHeader(header));
    }

    private static byte[] shelf(HorizontalShelfData.Builder shelfData) {
        var model = ElementModel.newBuilder().setHorizontalShelfModel(HorizontalShelfModel.newBuilder()
                .setData(shelfData));
        var template = TemplateConfig.newBuilder().setUriTemplateConfig(
                UriTemplateConfig.newBuilder().setUri(SHELF_TEMPLATE));
        return Element.newBuilder().setType(ElementType.newBuilder().setComponentType(
                ComponentType.newBuilder().setModel(model).setTemplateConfig(template))).build().toByteArray();
    }
}
