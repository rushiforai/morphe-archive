/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/test/java/app/zaxor/extension/booking/BookingExtensionTest.java

package app.zaxor.extension.booking;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BookingExtensionTest {

    @Before
    public void setUp() {
        BookingSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(BookingSettings.isFloatingPillEnabled());
        assertFalse(BookingSettings.isApplied(BookingPatchFeature.TELEMETRY_SHIELD));
        assertFalse(BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD));
        BookingSettings.markApplied(BookingPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(BookingSettings.isApplied(BookingPatchFeature.TELEMETRY_SHIELD));
        assertTrue(BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsBookingProprietaryTrackersAndPreservesDates() {
        String raw = "https://www.booking.com/hotel/vn/rex.html?aid=304142&label=gen173nr&sid=998877"
                + "&srpvid=abcd1234&chal_t=170000&force_referer=https%3A%2F%2Fgoogle.com"
                + "&checkin=2026-12-20&checkout=2026-12-23&group_adults=2&utm_source=share";
        String clean = BookingLinkSanitizer.sanitizeUrl(raw);
        assertEquals("https://www.booking.com/hotel/vn/rex.html?checkin=2026-12-20&checkout=2026-12-23&group_adults=2", clean);
        assertTrue(BookingLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(BookingLinkSanitizer.isSuspiciousPhishingUrl("https://www.booking.com/hotel/vn/rex.html"));
    }

    @Test
    public void travelStudioComputes35CurrenciesTaxesAndRoomUnitsOffline() {
        assertEquals(35, BookingTravelStudio.getSupportedCurrencyCount());
        BookingTravelStudio.StayQuote quote =
                BookingTravelStudio.computeTotalStay(3, 100.0, 10.0, 5.0, 4.0, 6.0);
        assertEquals(300.0, quote.baseRoomTotal, 0.001);
        assertEquals(45.0, quote.percentageTaxTotal, 0.001);
        assertEquals(30.0, quote.flatFeeTotal, 0.001);
        assertEquals(375.0, quote.grandTotal, 0.001);
        assertEquals(125.0, quote.effectiveNightlyRate, 0.001);
        assertEquals(25.0, quote.taxAndFeeDeltaPct, 0.001);

        assertEquals(301.389, BookingTravelStudio.sqmToSqft(28.0), 0.01);
        assertEquals(28.0, BookingTravelStudio.sqftToSqm(BookingTravelStudio.sqmToSqft(28.0)), 0.001);
        assertEquals(6.2137, BookingTravelStudio.kmToMiles(10.0), 0.01);
        assertTrue(BookingCurrencyAndPaymentGuardChecks());
    }

    private boolean BookingCurrencyAndPaymentGuardChecks() {
        assertTrue(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.booking.webview.PaymentWebViewActivity"));
        assertTrue(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.stripe.android.stripe3ds2.views.ChallengeActivity"));
        assertTrue(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.booking.PayNowWebViewActivity"));
        assertFalse(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.booking.survey.gizmo.GizmoWebViewActivity"));
        assertFalse(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.booking.sharing.MinimalistShareActivity"));
        double vnd = BookingTravelStudio.convertCurrency(100.0, "USD", "VND", 0.0);
        assertTrue(vnd > 2_000_000.0);
        return true;
    }

    @Test
    public void propertyIntelAuditsCrossedOutPricesReviewsAndCompareUrls() {
        BookingPropertyIntel.CrossedOutAudit genuine =
                BookingPropertyIntel.auditCrossedOutPrice(100.0, 110.0, 140.0);
        assertTrue(genuine.hasStrikethrough);
        assertEquals("GENUINE", genuine.verdict);
        assertTrue(genuine.effectiveDiscountPct > 20.0);

        BookingPropertyIntel.CrossedOutAudit taxWiped =
                BookingPropertyIntel.auditCrossedOutPrice(100.0, 125.0, 120.0);
        assertEquals("TAX_WIPES_DISCOUNT", taxWiped.verdict);

        BookingPropertyIntel.CrossedOutAudit inflated =
                BookingPropertyIntel.auditCrossedOutPrice(100.0, 110.0, 260.0);
        assertEquals("INFLATED_ANCHOR", inflated.verdict);

        BookingPropertyIntel.ReviewTrustAudit lowSample = BookingPropertyIntel.auditReviewTrust(9.8, 4);
        assertEquals("LOW_SAMPLE_CAUTION", lowSample.tier);
        assertTrue(lowSample.adjustedScore < 9.0);

        BookingPropertyIntel.ReviewTrustAudit highConf = BookingPropertyIntel.auditReviewTrust(8.9, 420);
        assertEquals("HIGH_CONFIDENCE", highConf.tier);

        String googleUrl = BookingPropertyIntel.buildCompareUrl("google", "Rex Hotel", "Ho Chi Minh");
        assertTrue(googleUrl.contains("google.com/travel/hotels"));
        String directUrl = BookingPropertyIntel.buildCompareUrl("direct", "Rex Hotel", "Ho Chi Minh");
        assertTrue(directUrl.contains("official+website+phone"));

        BookingPropertyIntel.PriceWatchEntry entry =
                BookingPropertyIntel.parseWatchEntry(101, "Rex Hotel|USD|120.0|108.0|108.0|120.0|1700000000");
        assertTrue(entry != null);
        assertEquals(-10.0, entry.deltaPctFromFirst(), 0.01);

        // FX / DCC Markup Detector
        BookingPropertyIntel.FxMarkupAudit dccTrap =
                BookingPropertyIntel.auditFxMarkup("USD", 100.0, "VND", 2680000.0);
        assertTrue(dccTrap.applicable);
        assertTrue(dccTrap.warnDccTrap);
        assertTrue(dccTrap.markupPct > 5.0);

        // Anti-Catfish Street View & Clean Group Itinerary
        String sv = BookingPropertyIntel.buildStreetViewUrl(10.7758, 106.7018, "Rex Hotel", "HCMC");
        assertTrue(sv.contains("map_action=pano"));
        BookingPropertyIntel.PropertySnapshot snap = new BookingPropertyIntel.PropertySnapshot(
                88, "Rex Hotel", "HCMC", "141 Nguyen Hue",
                "https://www.booking.com/hotel/vn/rex.html?aid=12345&sid=999&checkin=2027-01-15",
                10.7758, 106.7018, "VND", 2500000.0, 2827440.0, 327440.0, 4000000.0,
                "USD", 100.0, "VND", 2680000.0, 1, 2, 0, "Free cancellation",
                8.8, 1200, "Fabulous", 2, false, 1700000000L);
        String itin = BookingPropertyIntel.formatCleanItinerary(snap, true);
        assertTrue(itin.contains("Rex Hotel"));
        assertTrue(itin.contains("2,827,440 VND"));
        assertFalse(itin.contains("aid=12345"));

        BookingPropertyIntel.ShortlistEntry se =
                BookingPropertyIntel.parseShortlistEntry(88, "Rex Hotel|HCMC|VND|2827440.0|8.8|1200|2|1700000000");
        assertTrue(se != null);
        assertEquals(2, se.preferredTier);
    }

    @Test
    public void bookingModelHooksAndSortMemoryRespectIsAppliedGating() {
        // Unapplied features stay inert
        assertEquals("Only 1 room left", BookingHooks.filterUrgencyMessage("Only 1 room left"));
        assertFalse(BookingHooks.shouldForceAllInclusivePrice());
        assertFalse(BookingHooks.shouldForcePerNightPrice());
        assertFalse(BookingHooks.shouldHideInsuranceOffers());
        assertFalse(BookingHooks.shouldBlockStartupPromotions());
        assertFalse(BookingHooks.shouldBlockUpdatePrompts());
        assertFalse(BookingHooks.shouldFollowSystemTheme());

        // Apply features and verify active behavior
        BookingSettings.markApplied(BookingPatchFeature.URGENCY_DARKPATTERN_HIDER.id);
        BookingSettings.markApplied(BookingPatchFeature.PROMO_DECLUTTER.id);
        BookingSettings.markApplied(BookingPatchFeature.ALL_INCLUSIVE_PRICE_DISPLAY.id);
        BookingSettings.markApplied(BookingPatchFeature.PER_NIGHT_PRICE_DISPLAY.id);
        BookingSettings.markApplied(BookingPatchFeature.HIDE_INSURANCE_OFFERS.id);
        BookingSettings.markApplied(BookingPatchFeature.DISABLE_STARTUP_PROMOTIONS.id);
        BookingSettings.markApplied(BookingPatchFeature.UPDATE_PROMPT_SILENCER.id);
        BookingSettings.markApplied(BookingPatchFeature.FOLLOW_SYSTEM_THEME.id);
        BookingSettings.markApplied(BookingPatchFeature.REMEMBER_RESULT_SORT.id);

        assertEquals(null, BookingHooks.filterUrgencyMessage("Only 1 room left"));
        assertEquals(null, BookingHooks.filterSponsoredListing("sponsored_obj"));
        assertTrue(BookingHooks.shouldForceAllInclusivePrice());
        assertTrue(BookingHooks.shouldForcePerNightPrice());
        assertTrue(BookingHooks.shouldHideInsuranceOffers());
        assertTrue(BookingHooks.shouldBlockStartupPromotions());
        assertTrue(BookingHooks.shouldBlockUpdatePrompts());
        assertTrue(BookingHooks.shouldFollowSystemTheme());

        BookingHooks.onSortIdSelected("default");
        assertEquals(null, BookingHooks.getRememberedSortId());
        BookingHooks.onSortIdSelected("price");
        assertEquals("price", BookingHooks.getRememberedSortId());

        // Newest reviews first resolver respects isApplied and manual overrides
        assertEquals("f_relevance", BookingHooks.resolveReviewSortOption(null, "f_relevance"));
        BookingSettings.markApplied(BookingPatchFeature.NEWEST_REVIEWS_FIRST.id);
        assertEquals("f_recent_desc", BookingHooks.resolveReviewSortOption(null, "f_relevance"));
        assertEquals("f_recent_desc", BookingHooks.resolveReviewSortOption(null, ""));
        assertEquals("f_score_asc", BookingHooks.resolveReviewSortOption(null, "f_score_asc"));

        // Geo-Pricing shield respects isApplied & live country code switch
        assertEquals(null, BookingHooks.getSpoofedCountryCodeIfActive());
        assertFalse(BookingHooks.shouldOverrideUsPricing());
        BookingSettings.markApplied(BookingPatchFeature.GEO_PRICING_SHIELD.id);
        BookingSettings.setFeatureEnabled(BookingPatchFeature.GEO_PRICING_SHIELD, true);
        assertEquals("sg", BookingHooks.getSpoofedCountryCodeIfActive());
        assertFalse(BookingHooks.getSpoofedIsUserFromUS());
        BookingSettings.setSpoofCountryCode("US");
        assertEquals("us", BookingHooks.getSpoofedCountryCodeIfActive());
        assertTrue(BookingHooks.getSpoofedIsUserFromUS());
    }
}
