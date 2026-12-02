/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-25. Modified by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertFalse;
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

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.Filter.FilterContentType;
import app.morphe.extension.shared.patches.components.LazyBufferFilter.Buffer;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.CollectionPrimaryThumbnail;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.CollectionThumbnailViewModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ComponentType;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ContentImage;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.Element;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementType;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.LockupInlinePlayback;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.LockupModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.LockupViewModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.LockupViewModelHolder;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ThumbnailViewModel;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ShortsShelfFilterTest {
    private static final String CARD_ID = "lockup.eml-fe|8c3f407b04ae7a1f";
    private static final String CARD_ROOT = CARD_ID + "|CellType|";
    private static final Buffer UNEXPECTED_BUFFER = () -> {
        throw new AssertionError("Only an enabled outer card can request the element bytes");
    };

    private ShortsShelfFilter filter;
    private StringFilterGroup cardGroup;

    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, application);

        Field navigation = NavigationButton.class.getDeclaredField("selectedNavigationButton");
        navigation.setAccessible(true);
        navigation.set(null, NavigationButton.HOME);
        Settings.HIDE_SHORTS_SHELF.save(true);
        Settings.HIDE_SHORTS_SHELF_HOME_RELATED_VIDEOS.save(true);

        filter = new ShortsShelfFilter();
        Field paths = Filter.class.getDeclaredField("pathCallbacks");
        paths.setAccessible(true);
        cardGroup = ((List<?>) paths.get(filter)).stream()
                .map(StringFilterGroup.class::cast)
                .filter(group -> Arrays.asList(group.filters).contains("lockup.e"))
                .findFirst().orElseThrow();
    }

    @Test
    public void hidesTypedShortOnlyAtItsOuterCard() {
        byte[] shortCard = lockup(3, ByteString.EMPTY);
        assertTrue(filterCard(CARD_ROOT, () -> shortCard));
        assertTrue(filterCard("lockup.eml-js|a10a05c2e4d51bc1|CellType|", () -> shortCard));
        assertFalse(filterCard(CARD_ROOT + "ContainerType|lockup_thumbnail.eml|0abc|", UNEXPECTED_BUFFER));
        assertFalse(filterCard("horizontal_shelf.eml|0abc|CellType|" + CARD_ROOT, UNEXPECTED_BUFFER));
        assertFalse(filterCard(CARD_ROOT + CARD_ROOT, UNEXPECTED_BUFFER));
    }

    @Test
    public void hidesTypedShortAtItsOuterCardOfTheNewerTemplateNames() {
        byte[] shortCard = lockup(3, ByteString.EMPTY);
        assertTrue(filterCard("lockup.e|8c3f407b04ae7a1f|CellType|", () -> shortCard));
        assertTrue(filterCard("lockup.e-w|8c3f407b04ae7a1f|CellType|", () -> shortCard));
        assertTrue(filterCard("lockup.e-js-fe|a10a05c2e4d51bc1|CellType|", () -> shortCard));
        assertFalse(filterCard("lockup.e|8c3f407b04ae7a1f|CellType|ContainerType|lockup_thumbnail.e|0abc|",
                UNEXPECTED_BUFFER));
        assertFalse(filterCard("horizontal_shelf.e|0abc|CellType|lockup.e|8c3f407b04ae7a1f|CellType|",
                UNEXPECTED_BUFFER));
    }

    @Test
    public void keepsCardsWhoseNameOnlyStartsWithTheLockupTemplate() {
        for (String name : new String[] {"lockup.eml_x", "lockup.element", "lockup.e_x", "lockup.emlx"}) {
            assertFalse(name, filterCard(name + "|8c3f407b04ae7a1f|CellType|", UNEXPECTED_BUFFER));
        }
        assertFalse(filterCard("video_lockup.e|8c3f407b04ae7a1f|CellType|", UNEXPECTED_BUFFER));
        assertFalse(filterCard("lockup.e", UNEXPECTED_BUFFER));
    }

    @Test
    public void keepsOrdinaryCardsEvenWithNestedShortMetadata() {
        ByteString nestedShort = ByteString.copyFrom(lockup(3, ByteString.EMPTY));
        assertFalse(filterCard(CARD_ROOT, () -> lockup(1, nestedShort)));
        assertFalse(filterCard(CARD_ROOT, () -> lockup(0, nestedShort)));
        assertFalse(filterCard(CARD_ROOT, () -> lockup(2, ByteString.EMPTY)));

        byte[] shortCard = lockup(3, ByteString.EMPTY);
        assertFalse(filterCard(CARD_ROOT, () -> Arrays.copyOf(shortCard, shortCard.length - 1)));
    }

    // The cards below are synthetic: the bytes of the card reported in issue 95 were never captured.
    @Test
    public void hidesCardWithAShortsThumbnailWhateverItsContentType() {
        for (String marker : new String[] {"/oardefault.jpg", "/frame0.jpg", "/oar1.jpg", "/oar2.jpg", "/oar3.jpg"}) {
            ContentImage image = thumbnail("https://i.ytimg.com/vi/AbCdEfGhIjK" + marker + "?sqp=abc");
            assertTrue(marker, filterCard(CARD_ROOT, () -> lockup(1, image)));
            assertTrue(marker, filterCard(CARD_ROOT, () -> lockup(0, image)));
            assertTrue(marker, filterCard(CARD_ROOT, () -> lockup(3, image)));
        }
    }

    @Test
    public void keepsCardsWithOrdinaryThumbnailsOrOnlyMarkersOutsideTheThumbnail() {
        for (String name : new String[] {"hqdefault", "mqdefault", "maxresdefault", "hq720"}) {
            ContentImage image = thumbnail("https://i.ytimg.com/vi/AbCdEfGhIjK/" + name + ".jpg?sqp=abc");
            assertFalse(name, filterCard(CARD_ROOT, () -> lockup(1, image)));
        }
        assertFalse(filterCard(CARD_ROOT, () -> lockup(1, ContentImage.getDefaultInstance())));

        // A marker in another field of the card is not its thumbnail.
        ByteString marker = ByteString.copyFromUtf8("https://i.ytimg.com/vi/AbCdEfGhIjK/oardefault.jpg");
        assertFalse(filterCard(CARD_ROOT, () -> lockup(1, marker)));

        // Playlists and mixes use a collection of thumbnails instead of the thumbnail of a video.
        ThumbnailViewModel collectionThumbnail = ThumbnailViewModel.newBuilder().setImage(marker).build();
        ContentImage collection = ContentImage.newBuilder().setCollectionThumbnailViewModel(
                CollectionThumbnailViewModel.newBuilder().setPrimaryThumbnail(
                        CollectionPrimaryThumbnail.newBuilder().setThumbnailViewModel(collectionThumbnail))).build();
        assertFalse(filterCard(CARD_ROOT, () -> lockup(2, collection)));
    }

    @Test
    public void thumbnailCardsAreStillOnlyHiddenAtTheirOuterCardAndSurface() {
        ContentImage image = thumbnail("https://i.ytimg.com/vi/AbCdEfGhIjK/oardefault.jpg");
        assertFalse(filterCard("horizontal_shelf.eml|0abc|CellType|" + CARD_ROOT, UNEXPECTED_BUFFER));
        assertFalse(filterCard(CARD_ROOT + CARD_ROOT, UNEXPECTED_BUFFER));

        Settings.HIDE_SHORTS_SHELF_HOME_RELATED_VIDEOS.save(false);
        assertFalse(filterCard(CARD_ROOT, UNEXPECTED_BUFFER));

        Settings.HIDE_SHORTS_SHELF_HOME_RELATED_VIDEOS.save(true);
        assertTrue(filterCard(CARD_ROOT, () -> lockup(1, image)));
    }

    @Test
    public void respectsHomeAndMasterTogglesBeforeReadingBytes() {
        Settings.HIDE_SHORTS_SHELF_HOME_RELATED_VIDEOS.save(false);
        assertFalse(filterCard(CARD_ROOT, UNEXPECTED_BUFFER));

        Settings.HIDE_SHORTS_SHELF_HOME_RELATED_VIDEOS.save(true);
        Settings.HIDE_SHORTS_SHELF.save(false);
        assertFalse(filterCard(CARD_ROOT, UNEXPECTED_BUFFER));
    }

    @Test
    public void doesNotUseTheLegacySharedBuffer() {
        assertFalse(filter.isFilteredLazy(CARD_ROOT, CARD_ID, "", UNEXPECTED_BUFFER,
                cardGroup, FilterContentType.PATH, 0));
    }

    @Test
    public void hidesShortsShelfCellsOnHomeOnlyWhileTheMasterSwitchIsOn() throws Exception {
        // A fresh install has the master switch off and the Home switch on. The 21.45.90 emulator run kept its
        // Home Shorts shelf (shorts_video_cell) with exactly those values.
        String cell = "shorts_video_cell.eml-fe|854bb92f65b732b6";
        StringFilterGroup shelfCells = identifierGroup("shorts_video_cell");
        assertTrue(filterIdentifier(shelfCells, cell));

        Settings.HIDE_SHORTS_SHELF.save(false);
        assertFalse(filterIdentifier(shelfCells, cell));

        Settings.HIDE_SHORTS_SHELF.save(true);
        Settings.HIDE_SHORTS_SHELF_HOME_RELATED_VIDEOS.save(false);
        assertFalse(filterIdentifier(shelfCells, cell));
    }

    private StringFilterGroup identifierGroup(String identifier) throws ReflectiveOperationException {
        Field identifiers = Filter.class.getDeclaredField("identifierCallbacks");
        identifiers.setAccessible(true);
        return ((List<?>) identifiers.get(filter)).stream()
                .map(StringFilterGroup.class::cast)
                .filter(group -> Arrays.asList(group.filters).contains(identifier))
                .findFirst().orElseThrow();
    }

    private boolean filterIdentifier(StringFilterGroup group, String identifier) {
        var match = group.check(identifier);
        return match.isFiltered() && filter.isFilteredLazy(null, identifier, "", identifier + "|CellType|",
                UNEXPECTED_BUFFER, group, FilterContentType.IDENTIFIER, match.getMatchedIndex());
    }

    private boolean filterCard(String path, Buffer buffer) {
        var match = cardGroup.check(path);
        return match.isFiltered() && filter.isFilteredLazy(null, CARD_ID, "", path, buffer,
                cardGroup, FilterContentType.PATH, match.getMatchedIndex());
    }

    private static byte[] lockup(int contentType, ByteString inlinePlayback) {
        return element(LockupViewModel.newBuilder().setContentType(contentType)
                .setInlinePlayback(LockupInlinePlayback.newBuilder().setInlinePlayback(inlinePlayback)));
    }

    private static byte[] lockup(int contentType, ContentImage image) {
        return element(LockupViewModel.newBuilder().setContentType(contentType).setContentImage(image));
    }

    private static ContentImage thumbnail(String url) {
        return ContentImage.newBuilder().setThumbnailViewModel(
                ThumbnailViewModel.newBuilder().setImage(ByteString.copyFromUtf8(url))).build();
    }

    private static byte[] element(LockupViewModel.Builder viewModel) {
        var model = LockupModel.newBuilder().setViewModel(
                LockupViewModelHolder.newBuilder().setLockupViewModel(viewModel));
        var component = ComponentType.newBuilder().setModel(ElementModel.newBuilder().setLockupModel(model));
        return Element.newBuilder().setType(ElementType.newBuilder().setComponentType(component))
                .build().toByteArray();
    }
}
