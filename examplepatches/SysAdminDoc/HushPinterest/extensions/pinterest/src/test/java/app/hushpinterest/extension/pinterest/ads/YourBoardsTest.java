/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Boards on a profile go through the same list filter as pins (#60). Your own boards, and boards
 * Pinterest features for their creator, stay with Hide shopping and product pins on. A paid featured
 * board still goes with Hide ads, and someone else's shop board still goes with Hide shopping.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class YourBoardsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    /** 14.46.0's user (dke0), as a board's owner carries it. */
    static final class User {
        @Json("id") String id;

        User(String id) {
            this.id = id;
        }
    }

    /** 14.46.0's featured board details (aug): cover, subtitle, creator tag and the paid flag. */
    static final class FeaturedDetails {
        @Json("board_subtitle") String subtitle = "Picked by you";
        @Json("board_tag") String tag = "FEATURED_CREATOR";
        @Json("is_sponsored_content") Boolean sponsored;

        FeaturedDetails(Boolean sponsored) {
            this.sponsored = sponsored;
        }
    }

    /** 14.46.0's board (wn4) as a profile's board list carries it. */
    static final class Board {
        @Json("id") String id;
        @Json("name") String name;
        @Json("owner") User owner;
        @Json("collaborated_by_me") Boolean collaborating = false;
        @Json("is_shoppable") Boolean shoppable;
        @Json("featured_board_metadata") FeaturedDetails featured;

        Board(String id, String owner) {
            this.id = id;
            this.name = id;
            this.owner = new User(owner);
        }

        @Override public String toString() {
            return id;
        }
    }

    @Before
    public void install() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS, PatchFamily.Capability.FEED_SHOPPING));
        Settings.HIDE_ADS.save(true);
        Settings.HIDE_SHOPPING.save(true);
    }

    @After
    public void restore() {
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Settings.HIDE_ADS.resetToDefault();
        Settings.HIDE_SHOPPING.resetToDefault();
        ModelFields.clearForTests();
        ModuleItems.clearForTests();
        HookStatus.clear();
        signedIn(null);
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    private static void signedIn(String id) {
        SharedPreferences.Editor editor = RuntimeEnvironment.getApplication()
                .getSharedPreferences(YourPins.PREFERENCES, Context.MODE_PRIVATE).edit();
        (id == null ? editor.remove(YourPins.MY_ID) : editor.putString(YourPins.MY_ID, id)).commit();
    }

    private static List<?> filter(Object... boards) {
        return FeedFilter.filter(new ArrayList<Object>(Arrays.asList(boards)));
    }

    @Test
    public void yourFeaturedAndShopBoardsStayOnYourProfile() {
        signedIn("me");
        Board featured = new Board("featured", "me");
        featured.featured = new FeaturedDetails(false);
        Board shop = new Board("shop", "me");
        shop.shoppable = true;
        Board plain = new Board("plain", "me");
        assertEquals("[featured, shop, plain]", filter(featured, shop, plain).toString());
        assertTrue(report(), report().contains("board of yours left in"));
    }

    @Test
    public void aShopBoardYouCollaborateOnStays() {
        signedIn("me");
        Board shared = new Board("shared", "someone");
        shared.collaborating = true;
        shared.shoppable = true;
        assertEquals("[shared]", filter(shared).toString());
    }

    @Test
    public void aBoardFeaturedForItsCreatorIsNotShopping() {
        Board theirs = new Board("theirs", "someone");
        theirs.featured = new FeaturedDetails(null);
        Board picked = new Board("picked", "someone");
        picked.featured = new FeaturedDetails(false);
        assertEquals("[theirs, picked]", filter(theirs, picked).toString());
        assertFalse(report(), report().contains("shopping placement removed"));
    }

    @Test
    public void aPaidFeaturedBoardStillGoesWithHideAds() {
        signedIn("me");
        Board paid = new Board("paid", "brand");
        paid.featured = new FeaturedDetails(true);
        Board mine = new Board("mine", "me");
        assertEquals("[mine]", filter(paid, mine).toString());
    }

    @Test
    public void someoneElsesShopBoardStillGoesWithHideShopping() {
        signedIn("me");
        Board store = new Board("store", "brand");
        store.shoppable = true;
        Board mine = new Board("mine", "me");
        mine.shoppable = true;
        assertEquals("[mine]", filter(store, mine).toString());
    }

    @Test
    public void withHideShoppingOffEveryShopBoardStays() {
        Settings.HIDE_SHOPPING.save(false);
        Board store = new Board("store", "brand");
        store.shoppable = true;
        assertEquals("[store]", filter(store).toString());
    }
}
