/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Hide Paid link pins (#6): a pin Pinterest tags Paid link leaves the lists on Hide shopping's hook,
 * on its own switch. Pinterest draws the tag for a pin with an affiliate link, or one whose story
 * data holds affiliate products, the way 14.46.0's grid label does.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PaidLinkPinsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    static final class User {
        @Json("id") String id;

        User(String id) {
            this.id = id;
        }
    }

    /** 14.46.0's story data (mxa0), where an idea pin says it holds affiliate products. */
    static final class StoryData {
        @Json("has_affiliate_products") Boolean affiliateProducts;
    }

    /** 14.46.0's pin (ihw) with the fields its Paid link tag reads. */
    static final class Pin {
        @Json("id") String id;
        @Json("grid_title") String title = "";
        @Json("affiliate_link") String affiliateLink;
        @Json("affiliate_disclosure") String disclosure;
        @Json("story_pin_data") StoryData story;
        @Json("pinner") User pinner;

        Pin(String id) {
            this.id = id;
        }

        @Override public String toString() {
            return id;
        }
    }

    @Before
    public void install() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_SHOPPING));
    }

    @After
    public void restore() {
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Settings.HIDE_SHOPPING.resetToDefault();
        Settings.HIDE_PAID_LINKS.resetToDefault();
        ModelFields.clearForTests();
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

    private static Pin linked(String id) {
        Pin pin = new Pin(id);
        pin.affiliateLink = "https://shop.example/" + id;
        return pin;
    }

    @Test
    public void itStartsOffAndHideShoppingAloneKeepsPaidLinkPins() {
        assertFalse(Settings.HIDE_PAID_LINKS.defaultValue);
        List<Pin> page = Arrays.asList(linked("desk"), new Pin("plain"));
        assertSame(page, FeedFilter.filter(page));
        Settings.HIDE_SHOPPING.save(true);
        assertSame("a Paid link pin isn't a product pin", page, FeedFilter.filter(page));
    }

    @Test
    public void aPinWithAnAffiliateLinkOrAffiliateProductsGoes() {
        Settings.HIDE_PAID_LINKS.save(true);
        Pin products = new Pin("products");
        products.story = new StoryData();
        products.story.affiliateProducts = true;
        Pin noProducts = new Pin("noProducts");
        noProducts.story = new StoryData();
        noProducts.story.affiliateProducts = false;
        Pin blank = new Pin("blank");
        blank.affiliateLink = "  ";
        // A disclosure alone only words the tag; Pinterest draws none without a link or products.
        Pin worded = new Pin("worded");
        worded.disclosure = "Paid link";
        List<?> shown = FeedFilter.filter(Arrays.asList(linked("desk"), products, noProducts, blank, worded, new Pin("plain")));
        assertEquals("[noProducts, blank, worded, plain]", shown.toString());
        assertTrue(report(), report().contains("Paid link pin removed"));
        assertFalse(report(), report().contains("shopping placement removed"));
    }

    @Test
    public void yourOwnPaidLinkPinStays() {
        signedIn("me");
        Settings.HIDE_PAID_LINKS.save(true);
        Pin mine = linked("mine");
        mine.pinner = new User("me");
        Pin theirs = linked("theirs");
        theirs.pinner = new User("someone");
        assertEquals("[mine]", FeedFilter.filter(Arrays.asList(mine, theirs)).toString());
        assertTrue(report(), report().contains("pin of yours left in"));
    }

    @Test
    public void pauseAndAMissingListHookKeepEveryPin() {
        Settings.HIDE_PAID_LINKS.save(true);
        List<Pin> page = Collections.singletonList(linked("desk"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame(page, FeedFilter.filter(page));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(Collections.emptySet());
        assertSame(page, FeedFilter.filter(page));
    }
}
