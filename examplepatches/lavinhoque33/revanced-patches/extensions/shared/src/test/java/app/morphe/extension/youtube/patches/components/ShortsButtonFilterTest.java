/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-05.
 */
package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.Filter.FilterContentType;
import app.morphe.extension.shared.patches.components.LazyBufferFilter.Buffer;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/**
 * Hide Lens button, Hide Trends button and Hide paused overlay buttons (issue 117).
 * <p>
 * The paths and buffers of the paused state buttons below are the ones logged on YouTube 21.39.525 (the binary
 * framing between the strings is left out). The pill above the pause button, the shopping button and the legacy
 * layout are synthetic: they were never captured.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ShortsButtonFilterTest {
    private static final String ROOT = "shorts_paused_state.eml-fe|338f0f520eb21cdb";
    private static final String ROW_PATH = ROOT + "|ContainerType|";
    private static final String BUTTON_PATH = ROW_PATH
            + "reel_carousel.eml-fe|5c83d2c9a694fa7c|ScrollableContainerType|";
    private static final String INNER_PATH = BUTTON_PATH + "button.eml-fe|655a9194309d8d21|";
    private static final String LENS_PILL_PATH = "lens_paused_state.eml-fe|8d3f2a1b6c4e5f70|ContainerType|";
    private static final String LEGACY_BUTTON_PATH = ROW_PATH
            + "reel_carousel.eml|5c83d2c9a694fa7c|ScrollableContainerType|ContainerType|button.eml|655a9194309d8d21|";

    private static final String LENS_BUTTON = button(
            ",yt_outline_experimental_google_lens_black_24", "Lens unavailable. Try again later.",
            "Rotate your device to portrait to use this feature", "%id.ui.shorts_paused_state.lens_button", "Lens");
    private static final String TRENDS_BUTTON = button(
            ")yt_outline_experimental_trending_black_24", "FEsfv_inspiration",
            "'id.ui.shorts_paused_state.trends_button", "Trends");
    private static final String SUBSCRIPTIONS_BUTTON = button(
            ".yt_outline_experimental_subscriptions_black_24", "reel",
            ".id.ui.shorts_paused_state.subscriptions_button", "Subscriptions");
    private static final String LIVE_BUTTON = button(
            "%yt_outline_experimental_live_black_24", "immersive_live",
            "%id.ui.shorts_paused_state.live_button", "Live");
    private static final String SHOPPING_BUTTON = button("yt_outline_experimental_bag_black_24", "Shopping");

    /**
     * YouTube 21.39.525 also emits one element with the path of a single button whose buffer is every button.
     */
    private static final String ALL_BUTTONS = SUBSCRIPTIONS_BUTTON + LIVE_BUTTON + LENS_BUTTON + TRENDS_BUTTON;
    private static final String ROW_BUFFER = "reel_carousel.eml-fe|5c83d2c9a694fa7c\0" + ALL_BUTTONS;

    private ShortsButtonFilter filter;
    private StringFilterGroup pausedStateGroup;
    private StringFilterGroup lensPillGroup;

    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.39.525";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);
        Settings.HIDE_SHORTS_LENS_BUTTON.save(false);
        Settings.HIDE_SHORTS_TRENDS_BUTTON.save(false);
        Settings.HIDE_SHORTS_SHOPPING_BUTTON.save(false);
        Settings.HIDE_SHORTS_PAUSED_OVERLAY_BUTTONS.save(false);

        filter = new ShortsButtonFilter();
        pausedStateGroup = pathGroup("shorts_paused_state");
        lensPillGroup = pathGroup("lens_paused_state");
    }

    private static byte[] overlay(byte[] actions, boolean nativeRenderer) throws Exception {
        byte[] data = actions;
        for (int field : new int[]{1092, 3, 2041, 1, 413471385, 5, 168777401, 1}) {
            data = ProtoNode.encodeMessage(field, data);
        }
        return ProtoNode.concat(data, ProtoNode.encodeString(8, "reel_player_overlay.eml"),
                ProtoNode.encode(output -> output.writeBool(15, nativeRenderer)));
    }

    @Test
    public void nativeOverlayRemovesOnlySelectedActionsAndPreservesOpaqueSiblings() throws Exception {
        Settings.HIDE_SHORTS_SHARE_BUTTON.save(true);
        byte[] other = ProtoNode.encodeMessage(1, ProtoNode.encodeString(999, "keep"));
        byte[] share = ProtoNode.encodeMessage(1, ProtoNode.encodeMessage(461054335,
                ProtoNode.encodeString(17, "id.reel_share_button")));
        byte[] actions = ProtoNode.concat(share, other, share);
        org.junit.Assert.assertArrayEquals(overlay(other, true),
                ShortsButtonFilter.hidePlayerOverlayComponents(overlay(actions, true)));
        byte[] litho = overlay(actions, false);
        org.junit.Assert.assertSame(litho, ShortsButtonFilter.hidePlayerOverlayComponents(litho));
        Settings.HIDE_SHORTS_SHARE_BUTTON.save(false);
        byte[] stock = overlay(actions, true);
        org.junit.Assert.assertSame(stock, ShortsButtonFilter.hidePlayerOverlayComponents(stock));
    }
    @Test
    public void productPanelCommandBelongsToBothPlayers() throws Exception {
        var group = pathGroup("suggested_action.e");
        String action = "suggested_action.eml-fe|ContainerType|";
        String products = "PAproduct_listZ";
        var previous = ShortsPlayerState.getCurrent();
        boolean hide = Settings.HIDE_SHORTS_TAGGED_PRODUCTS.get();
        try {
            Settings.HIDE_SHORTS_TAGGED_PRODUCTS.save(true);
            ShortsPlayerState.set(ShortsPlayerState.CLOSED);
            assertFalse(isFiltered(group, action, products));
            assertFalse(isFiltered(group, "products_in_video.eml|" + action, products));
            assertTrue(isFiltered(group, "reel_player_overlay.eml|" + action, products));

            ShortsPlayerState.set(ShortsPlayerState.OPEN);
            assertTrue(isFiltered(group, action, products));
            Settings.HIDE_SHORTS_TAGGED_PRODUCTS.save(false);
            assertFalse(isFiltered(group, action, products));
        } finally {
            ShortsPlayerState.set(previous);
            Settings.HIDE_SHORTS_TAGGED_PRODUCTS.save(hide);
        }
    }

    @Test
    public void hidesTheLensButtonOfThePausedRowOnlyWithHideLensButton() {
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, LENS_BUTTON));

        Settings.HIDE_SHORTS_LENS_BUTTON.save(true);
        assertTrue(isFiltered(pausedStateGroup, BUTTON_PATH, LENS_BUTTON));

        Settings.HIDE_SHORTS_LENS_BUTTON.save(false);
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, LENS_BUTTON));
    }

    @Test
    public void keepsTheOtherButtonsWhenOnlyHideLensButtonIsOn() {
        Settings.HIDE_SHORTS_LENS_BUTTON.save(true);

        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, SUBSCRIPTIONS_BUTTON));
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, LIVE_BUTTON));
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, TRENDS_BUTTON));
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, SHOPPING_BUTTON));
    }

    @Test
    public void keepsTheRowThatHoldsEveryButtonWhenOnlyHideLensButtonIsOn() {
        Settings.HIDE_SHORTS_LENS_BUTTON.save(true);

        assertFalse(isFiltered(pausedStateGroup, ROW_PATH, ROW_BUFFER));
        assertFalse(isFiltered(pausedStateGroup, ROW_PATH,
                ROOT + "\0shorts_paused_state_attention_logging\0" + ROW_BUFFER));
    }

    @Test
    public void keepsTheElementOfTheButtonPathThatHoldsEveryButton() {
        Settings.HIDE_SHORTS_LENS_BUTTON.save(true);
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, ALL_BUTTONS));
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, SUBSCRIPTIONS_BUTTON + LENS_BUTTON));

        Settings.HIDE_SHORTS_LENS_BUTTON.save(false);
        Settings.HIDE_SHORTS_TRENDS_BUTTON.save(true);
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, ALL_BUTTONS));
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, LIVE_BUTTON + TRENDS_BUTTON));

        Settings.HIDE_SHORTS_PAUSED_OVERLAY_BUTTONS.save(true);
        assertTrue(isFiltered(pausedStateGroup, BUTTON_PATH, ALL_BUTTONS));
    }

    @Test
    public void keepsTheElementsInsideAButton() {
        Settings.HIDE_SHORTS_LENS_BUTTON.save(true);

        String innerPath = INNER_PATH + "button_inner.eml-fe|791d8c36f7325156|525000029|";

        assertFalse(isFiltered(pausedStateGroup, INNER_PATH, "$button_inner.eml-fe|791d8c36f7325156\0" + LENS_BUTTON));
        assertFalse(isFiltered(pausedStateGroup, innerPath + "ImageType|",
                ",yt_outline_experimental_google_lens_black_24"));
        assertFalse(isFiltered(pausedStateGroup, innerPath + "TextType|", "Lens"));
    }

    @Test
    public void hidesTheTrendsButtonOnlyWithHideTrendsButton() {
        Settings.HIDE_SHORTS_LENS_BUTTON.save(true);
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, TRENDS_BUTTON));

        Settings.HIDE_SHORTS_TRENDS_BUTTON.save(true);
        assertTrue(isFiltered(pausedStateGroup, BUTTON_PATH, TRENDS_BUTTON));
        assertTrue(isFiltered(pausedStateGroup, BUTTON_PATH, LENS_BUTTON));
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, SUBSCRIPTIONS_BUTTON));
    }

    @Test
    public void hidesTheShoppingButtonOnlyWithHideShoppingButton() {
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, SHOPPING_BUTTON));

        Settings.HIDE_SHORTS_SHOPPING_BUTTON.save(true);
        assertTrue(isFiltered(pausedStateGroup, BUTTON_PATH, SHOPPING_BUTTON));
        assertFalse(isFiltered(pausedStateGroup, BUTTON_PATH, LENS_BUTTON));
    }

    @Test
    public void hidesTheLensPillAboveThePauseButtonWithHideLensButtonOrHidePausedOverlayButtons() {
        assertFalse(isFiltered(lensPillGroup, LENS_PILL_PATH, ""));

        Settings.HIDE_SHORTS_LENS_BUTTON.save(true);
        assertTrue(isFiltered(lensPillGroup, LENS_PILL_PATH, ""));

        Settings.HIDE_SHORTS_LENS_BUTTON.save(false);
        Settings.HIDE_SHORTS_PAUSED_OVERLAY_BUTTONS.save(true);
        assertTrue(isFiltered(lensPillGroup, LENS_PILL_PATH, ""));
    }

    @Test
    public void hidesTheWholePausedStateWithHidePausedOverlayButtons() {
        Settings.HIDE_SHORTS_PAUSED_OVERLAY_BUTTONS.save(true);

        assertTrue(isFiltered(pausedStateGroup, ROW_PATH, ROW_BUFFER));
        assertTrue(isFiltered(pausedStateGroup, BUTTON_PATH, SUBSCRIPTIONS_BUTTON));
        assertTrue(isFiltered(pausedStateGroup, BUTTON_PATH, LENS_BUTTON));
    }

    @Test
    public void keepsHidingButtonsOfTheLegacyLayout() {
        Settings.HIDE_SHORTS_LENS_BUTTON.save(true);

        assertTrue(isFiltered(pausedStateGroup, LEGACY_BUTTON_PATH, LENS_BUTTON));
        assertFalse(isFiltered(pausedStateGroup, LEGACY_BUTTON_PATH, SUBSCRIPTIONS_BUTTON));
    }

    /**
     * The buffer of one button: its own element, its strings and the theme that every button ends with.
     */
    private static String button(String... strings) {
        return "button.eml-fe|655a9194309d8d21\0" + String.join("\0", strings) + "\0theme|aea40b40ac2fb307\0";
    }

    private StringFilterGroup pathGroup(String pattern) throws Exception {
        Field paths = Filter.class.getDeclaredField("pathCallbacks");
        paths.setAccessible(true);
        return ((List<?>) paths.get(filter)).stream()
                .map(StringFilterGroup.class::cast)
                .filter(group -> Arrays.asList(group.filters).contains(pattern))
                .findFirst().orElseThrow();
    }

    /**
     * Runs the way litho filtering does: the group matches the path, then the filter decides. Both overloads
     * the litho bridges call must agree.
     */
    private boolean isFiltered(StringFilterGroup group, String path, String buffer) {
        var match = group.check(path);
        if (!match.isFiltered()) return false;

        Buffer bytes = () -> buffer.getBytes(StandardCharsets.US_ASCII);
        boolean modern = filter.isFilteredLazy(null, ROOT, "", path, bytes,
                group, FilterContentType.PATH, match.getMatchedIndex());
        boolean legacy = filter.isFilteredLazy(path, ROOT, "", bytes,
                group, FilterContentType.PATH, match.getMatchedIndex());
        assertEquals(modern, legacy);

        return modern;
    }
}
