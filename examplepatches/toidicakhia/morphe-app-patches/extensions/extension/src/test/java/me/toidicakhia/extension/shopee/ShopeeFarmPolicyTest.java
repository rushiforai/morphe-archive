/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia (https://github.com/toidicakhia/morphe-app-patches): adapted for Shopee VN (com.shopee.vn), in-app Farm & daily check-in scope, Vietnam time (Asia/Ho_Chi_Minh).
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shopee;

import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopeeFarmPolicyTest {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final ZoneId PH_ZONE = ZoneId.of("Asia/Manila");

    private static long vnMillis(int year, int month, int day, int hour, int minute, int second) {
        return ZonedDateTime.of(year, month, day, hour, minute, second, 0, VN_ZONE)
                .toInstant()
                .toEpochMilli();
    }

    private static long phMillis(int year, int month, int day, int hour, int minute, int second) {
        return ZonedDateTime.of(year, month, day, hour, minute, second, 0, PH_ZONE)
                .toInstant()
                .toEpochMilli();
    }

    @Test
    void dailyPolicyUsesVietnamTimezone() {
        assertEquals("Asia/Ho_Chi_Minh", ShopeeFarmDailyPolicy.ZONE.getID());

        // 2026-12-19 17:00:00 UTC is 2026-12-20 00:00:00 in Asia/Ho_Chi_Minh (UTC+7).
        long vnMidnight = vnMillis(2026, 12, 20, 0, 0, 0);
        assertEquals("2026-12-20", ShopeeFarmDailyPolicy.day(vnMidnight));

        long beforeDue = vnMillis(2026, 12, 20, 8, 59, 59);
        long atDue = vnMillis(2026, 12, 20, 9, 0, 0);
        long nextDay = vnMillis(2026, 12, 21, 9, 0, 0);

        assertFalse(ShopeeFarmDailyPolicy.due(beforeDue, null));
        assertTrue(ShopeeFarmDailyPolicy.due(atDue, null));
        assertFalse(ShopeeFarmDailyPolicy.due(atDue, "2026-12-20"));
        assertTrue(ShopeeFarmDailyPolicy.due(nextDay, "2026-12-20"));
    }

    @Test
    void dailyPolicyUsesPhilippinesTimezoneForPhPackage() {
        assertEquals("Asia/Ho_Chi_Minh", ShopeeFarmDailyPolicy.zoneFor("com.shopee.vn").getID());
        assertEquals("Asia/Manila", ShopeeFarmDailyPolicy.zoneFor("com.shopee.ph").getID());

        TimeZone phZone = ShopeeFarmDailyPolicy.zoneFor("com.shopee.ph");
        // 2026-12-19 16:00:00 UTC is 2026-12-20 00:00:00 in Asia/Manila (UTC+8).
        long phMidnight = phMillis(2026, 12, 20, 0, 0, 0);
        assertEquals("2026-12-20", ShopeeFarmDailyPolicy.day(phMidnight, phZone));

        long beforeDue = phMillis(2026, 12, 20, 8, 59, 59);
        long atDue = phMillis(2026, 12, 20, 9, 0, 0);
        long nextDay = phMillis(2026, 12, 21, 9, 0, 0);

        assertFalse(ShopeeFarmDailyPolicy.due(beforeDue, null, phZone));
        assertTrue(ShopeeFarmDailyPolicy.due(atDue, null, phZone));
        assertFalse(ShopeeFarmDailyPolicy.due(atDue, "2026-12-20", phZone));
        assertTrue(ShopeeFarmDailyPolicy.due(nextDay, "2026-12-20", phZone));

        assertEquals(phMillis(2026, 12, 20, 9, 0, 0), ShopeeFarmDailyPolicy.next(beforeDue, phZone));
        assertEquals(phMillis(2026, 12, 21, 9, 0, 0), ShopeeFarmDailyPolicy.next(atDue, phZone));
        assertEquals(phMillis(2026, 12, 20, 15, 30, 0),
                ShopeeFarmDailyPolicy.next(beforeDue, 15, 30, phZone));
    }

    @Test
    void dailyPolicySupportsCustomTimeAndNextComputation() {
        long beforeCustom = vnMillis(2026, 12, 20, 15, 29, 59);
        long atCustom = vnMillis(2026, 12, 20, 15, 30, 0);
        long afterCustom = vnMillis(2026, 12, 20, 15, 30, 1);

        assertFalse(ShopeeFarmDailyPolicy.due(beforeCustom, "2026-12-19", 15, 30));
        assertTrue(ShopeeFarmDailyPolicy.due(atCustom, "2026-12-19", 15, 30));
        assertFalse(ShopeeFarmDailyPolicy.due(afterCustom, "2026-12-20", 15, 30));

        long beforeDefault = vnMillis(2026, 12, 20, 8, 59, 59);
        long atDefault = vnMillis(2026, 12, 20, 9, 0, 0);
        long afterDefault = vnMillis(2026, 12, 20, 9, 0, 1);

        assertEquals(vnMillis(2026, 12, 20, 9, 0, 0), ShopeeFarmDailyPolicy.next(beforeDefault));
        assertEquals(vnMillis(2026, 12, 21, 9, 0, 0), ShopeeFarmDailyPolicy.next(atDefault));
        assertEquals(vnMillis(2026, 12, 21, 9, 0, 0), ShopeeFarmDailyPolicy.next(afterDefault));

        assertEquals(vnMillis(2026, 12, 20, 15, 30, 0), ShopeeFarmDailyPolicy.next(beforeCustom, 15, 30));
        assertEquals(vnMillis(2026, 12, 21, 15, 30, 0), ShopeeFarmDailyPolicy.next(atCustom, 15, 30));
        assertEquals(vnMillis(2026, 12, 21, 15, 30, 0), ShopeeFarmDailyPolicy.next(afterCustom, 15, 30));
    }

    @Test
    void dailyPolicyRejectsInvalidTimes() {
        long now = vnMillis(2026, 12, 20, 10, 0, 0);

        assertFalse(ShopeeFarmDailyPolicy.due(now, null, 24, 0));
        assertFalse(ShopeeFarmDailyPolicy.due(now, null, 9, 60));
        assertFalse(ShopeeFarmDailyPolicy.due(now, null, -1, 0));
        assertFalse(ShopeeFarmDailyPolicy.due(now, null, 9, -1));

        assertThrows(IllegalArgumentException.class, () -> ShopeeFarmDailyPolicy.next(now, 24, 0));
        assertThrows(IllegalArgumentException.class, () -> ShopeeFarmDailyPolicy.next(now, 9, 60));
        assertThrows(IllegalArgumentException.class, () -> ShopeeFarmDailyPolicy.next(now, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> ShopeeFarmDailyPolicy.next(now, 9, -1));
    }

    @Test
    void needsAttentionDetectsEnglishAndVietnameseMarkersOnly() {
        String[] attentionPages = {
                "Verification",
                "Please slide to complete the puzzle",
                "ENTER OTP",
                "Log in to Shopee",
                "Access restricted due to unusual activity",
                "Đăng nhập bằng mã OTP",
                "Nhập vào mã xác minh",
                "Mã xác thực (OTP)",
                "Vui lòng nhập mã để tiếp tục",
                "Phát hiện hoạt động bất thường",
                "Shopee Captcha",
                "Trượt để xác minh",
                "Dấu hiệu bất thường",
                "Mã lỗi (B05)",
                "Đăng nhập để nhận xu",
                "Log in to earn coins",
                "Log in to start earning coins"
        };
        for (String page : attentionPages) {
            assertTrue(ShopeeFarmPolicy.needsAttention(page), "Expected attention for: " + page);
        }

        assertFalse(ShopeeFarmPolicy.needsAttention(null));
        assertFalse(ShopeeFarmPolicy.needsAttention(""));
        assertFalse(ShopeeFarmPolicy.needsAttention("Shopee Xu\nNông Trại Shopee\n5 Xu"));
        assertFalse(ShopeeFarmPolicy.needsAttention("Harvest Now\n5 Coins"));
    }

    @Test
    void captchaActivityClassMatchesCaptchaActivities() {
        assertTrue(ShopeeFarmPolicy.isCaptchaActivityClass(
                "com.shopee.app.biz.user.ui.auth2.captcha.WebCaptchaPopupActivity"));
        assertTrue(ShopeeFarmPolicy.isCaptchaActivityClass("com.example.CAPTCHAOverlay"));
        assertFalse(ShopeeFarmPolicy.isCaptchaActivityClass("com.shopee.app.ui.webview.WebPageActivity"));
        assertFalse(ShopeeFarmPolicy.isCaptchaActivityClass(""));
        assertFalse(ShopeeFarmPolicy.isCaptchaActivityClass(null));
    }

    @Test
    void allowedFarmUrlAcceptsOnlyCanonicalShopeeVnAndPhFarmUrls() {
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.vn/farm/"));
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.vn/farm"));
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.vn/farm/?foo=bar"));
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("HTTPS://GAMES.SHOPEE.VN/farm/"));
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.vn:443/farm/"));
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.ph/farm/"));
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.ph/farm/?foo=bar"));
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("HTTPS://GAMES.SHOPEE.PH/farm/"));
        assertTrue(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.ph:443/farm/"));

        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl(null));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl(""));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("http://games.shopee.vn/farm/"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("http://games.shopee.ph/farm/"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.com.my/farm/"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.vn.evil.com/farm/"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.ph.evil.com/farm/"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.vn/other/"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.vn/farm/extra"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.ph/farm/extra"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("https://user@games.shopee.ph/farm/"));
        assertFalse(ShopeeFarmPolicy.isAllowedFarmUrl("https://games.shopee.vn:8443/farm/"));
    }

    @Test
    void isCoinsPageMatchesVnAndEnCoinsHomeScreens() {
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Shopee Xu\nĐiểm danh nhận xu\nNông Trại Shopee"));
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Shopee Xu\nNông Trại Shopee\n5 Xu"));
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Ưu đãi Shopee Xu\nNhấn để nhận ngay\nNông Trại Shopee"));
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Ưu đãi Shopee Xu\nPhiên chợ Voucher\nLịch sử"));
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Shopee Coins\nDaily Check-in\nShopee Farm"));
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Shopee Coins\nMy Coins\nEarn Rewards"));
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Coins Rewards Page\nCheck in today\nRedeem your coins"));
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Coins Reward Page\nCome back tomorrow\nHistory"));
        assertTrue(ShopeeFarmPolicy.isCoinsPage("Coins Rewards Page\nCheck-in daily to earn\nPlant & Win"));

        assertFalse(ShopeeFarmPolicy.isCoinsPage(null));
        assertFalse(ShopeeFarmPolicy.isCoinsPage(""));
        assertFalse(ShopeeFarmPolicy.isCoinsPage("Trang chủ\nFlash Sale\nShopeePay"));
        assertFalse(ShopeeFarmPolicy.isCoinsPage("Giỏ hàng\nDùng Shopee Xu"));
        assertFalse(ShopeeFarmPolicy.isCoinsPage("Cart\nApply Shopee Coins"));
        assertFalse(ShopeeFarmPolicy.isCoinsPage("Ưu đãi Shopee Xu"));
        assertFalse(ShopeeFarmPolicy.isCoinsPage("Coins Rewards Page"));
    }

    @Test
    void checkinTestIdsMatchKnownShopeeIdsOnly() {
        assertTrue(ShopeeFarmPolicy.isCheckinTestId("COINS_HOME.main_checkin_button"));
        assertTrue(ShopeeFarmPolicy.isCheckinTestId("COINS_HOME.check_in_today"));
        assertTrue(ShopeeFarmPolicy.isCheckinTestId("COINS_HOME.ObservableComponent.check_in_today"));
        assertTrue(ShopeeFarmPolicy.isCheckinTestId("buttonCheckIn"));

        assertFalse(ShopeeFarmPolicy.isCheckinTestId(null));
        assertFalse(ShopeeFarmPolicy.isCheckinTestId(""));
        assertFalse(ShopeeFarmPolicy.isCheckinTestId("COINS_HOME.other_button"));
        assertFalse(ShopeeFarmPolicy.isCheckinTestId("buttoncheckin"));
        assertFalse(ShopeeFarmPolicy.isCheckinTestId(12345));
    }

    @Test
    void checkinControlTextMatchesVerifiedUnclaimedPatternsAndExcludesFalsePositives() {
        String[] validLabels = {
                "Nhận ngay 100 xu",
                "Nhận ngay 100 xu!",
                "Nhận ngay lên tới 1.000 Xu",
                "Nhận ngay lên tới 2,500 xu!",
                "Nhận ngay 100 hôm nay!",
                "Điểm danh ngay",
                "Nhấn để nhận ngay",
                "Nhấn để nhận ngay!",
                "Nhấn để nhận ngay 100 xu",
                "Nhấn để nhận ngay 1.000 xu!",
                "Check in today to get 100 coins",
                "Check-in today to get up to 100 coins!",
                "Check in to earn 50 coins",
                "Check-in to earn up to 1,000 coins",
                "Check in today to get",
                "Check in",
                "Check-in",
                "Check in now",
                "Check-in now",
                "Check in today",
                "Check-in today"
        };
        for (String label : validLabels) {
            assertTrue(ShopeeFarmPolicy.isCheckinControlText(label), "Expected unclaimed check-in label: " + label);
        }

        String[] excludedLabels = {
                null,
                "",
                "   ",
                "Quay lại vào ngày mai để nhận 100 xu",
                "Come back tomorrow to get 100 coins",
                "Nhận thêm Xu",
                "Nhận thêm 25.300 hôm nay!",
                "Điểm danh",
                "Điểm danh hôm nay",
                "Điểm Danh Nhận Xu",
                "Nhấn để nhận ngay xu",
                "Earn more coins",
                "Nhận",
                "ĐỔI",
                "REDEEM",
                "Đã nhận",
                "Đăng nhập để nhận xu",
                "Log in to earn coins",
                "Nhận ngay voucher 50%"
        };
        for (String label : excludedLabels) {
            assertFalse(ShopeeFarmPolicy.isCheckinControlText(label), "Expected exclusion for: " + label);
        }
    }

    @Test
    void checkinAlreadyClaimedAndConfirmedDetectBilingualStates() {
        assertTrue(ShopeeFarmPolicy.isCheckinAlreadyClaimed("Quay lại vào ngày mai để nhận 100 xu"));
        assertTrue(ShopeeFarmPolicy.isCheckinAlreadyClaimed("Come back tomorrow to get 100 coins"));
        assertTrue(ShopeeFarmPolicy.isCheckinAlreadyClaimed("Đã điểm danh (B04)"));
        assertFalse(ShopeeFarmPolicy.isCheckinAlreadyClaimed("Nhận ngay 100 xu"));
        assertFalse(ShopeeFarmPolicy.isCheckinAlreadyClaimed("Nhận thêm 25.300 hôm nay!"));
        assertFalse(ShopeeFarmPolicy.isCheckinAlreadyClaimed(null));
        assertFalse(ShopeeFarmPolicy.isCheckinAlreadyClaimed(""));

        assertTrue(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed("Nhận thêm 25.300 hôm nay!"));
        assertTrue(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed("Earn more 25,300 today!"));
        assertTrue(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed("Đã nhận"));
        assertTrue(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed("Đã điểm danh"));
        assertTrue(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed("Checked in"));
        assertTrue(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed("Claimed"));
        assertTrue(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed("Quay lại vào ngày mai để nhận 100 xu"));
        assertFalse(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed("Nhận ngay 100 hôm nay!"));
        assertFalse(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed(null));
        assertFalse(ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed(""));

        assertTrue(ShopeeFarmPolicy.isCheckinConfirmed("Chúc mừng! Bạn nhận được 100 xu"));
        assertTrue(ShopeeFarmPolicy.isCheckinConfirmed("Congrats! You got 100 Coins"));
        assertTrue(ShopeeFarmPolicy.isCheckinConfirmed("You got 50 coins today"));
        assertTrue(ShopeeFarmPolicy.isCheckinConfirmed("Congrats! You won a reward"));
        assertTrue(ShopeeFarmPolicy.isCheckinConfirmed("Congrats! You are rewarded"));
        assertFalse(ShopeeFarmPolicy.isCheckinConfirmed("Chúc mừng! Bạn nhận được voucher"));
        assertFalse(ShopeeFarmPolicy.isCheckinConfirmed("Check in today to get 100 coins"));
        assertFalse(ShopeeFarmPolicy.isCheckinConfirmed(null));
        assertFalse(ShopeeFarmPolicy.isCheckinConfirmed(""));
    }

    @Test
    void helpUrlsUseOnlyVerifiedHelpShopeeVnAndPhArticles() {
        assertEquals("https://help.shopee.vn/portal/4/article/79246", ShopeeFarmPolicy.HELP_CHECKIN_URL);
        assertEquals("https://help.shopee.vn/portal/4/article/79144", ShopeeFarmPolicy.HELP_COINS_FAQ_URL);
        assertEquals("https://help.shopee.vn/portal/4/article/79252", ShopeeFarmPolicy.HELP_PRIZES_URL);
        assertEquals("https://help.shopee.ph/portal/4/article/79246", ShopeeFarmPolicy.HELP_CHECKIN_URL_PH);
        assertEquals("https://help.shopee.ph/portal/4/article/79144", ShopeeFarmPolicy.HELP_COINS_FAQ_URL_PH);
        assertEquals("https://help.shopee.ph/portal/4/article/79252", ShopeeFarmPolicy.HELP_PRIZES_URL_PH);
    }

    @Test
    void regionForSelectsVerifiedRegionalConstants() {
        assertEquals("com.shopee.vn", ShopeeFarmPolicy.PACKAGE_NAME);
        assertEquals("com.shopee.ph", ShopeeFarmPolicy.PACKAGE_NAME_PH);
        assertTrue(ShopeeFarmPolicy.isSupportedPackage("com.shopee.vn"));
        assertTrue(ShopeeFarmPolicy.isSupportedPackage("com.shopee.ph"));
        assertFalse(ShopeeFarmPolicy.isSupportedPackage("com.shopee.my"));
        assertFalse(ShopeeFarmPolicy.isSupportedPackage(null));

        ShopeeFarmPolicy.Region vn = ShopeeFarmPolicy.regionFor("com.shopee.vn");
        assertEquals("com.shopee.vn", vn.packageName);
        assertEquals("VN", vn.code);
        assertEquals("Shopee VN", vn.appName);
        assertEquals("Asia/Ho_Chi_Minh", vn.timeZoneId);
        assertEquals("UTC+7", vn.utcOffset);
        assertEquals("Xu", vn.currency);
        assertEquals("https://shopee.vn/shopee-coins/", vn.coinsUrl);
        assertEquals("games.shopee.vn", vn.farmHost);
        assertEquals("help.shopee.vn", vn.helpHost);

        ShopeeFarmPolicy.Region ph = ShopeeFarmPolicy.regionFor("com.shopee.ph");
        assertEquals("com.shopee.ph", ph.packageName);
        assertEquals("PH", ph.code);
        assertEquals("Shopee PH", ph.appName);
        assertEquals("Philippines", ph.countryName);
        assertEquals("Asia/Manila", ph.timeZoneId);
        assertEquals("UTC+8", ph.utcOffset);
        assertEquals("Coins", ph.currency);
        assertEquals("https://shopee.ph/shopee-coins/", ph.coinsUrl);
        assertEquals("games.shopee.ph", ph.farmHost);
        assertEquals("help.shopee.ph", ph.helpHost);
        assertEquals(ShopeeFarmPolicy.HELP_CHECKIN_URL_PH, ph.helpCheckinUrl);
        assertEquals(ShopeeFarmPolicy.HELP_COINS_FAQ_URL_PH, ph.helpCoinsFaqUrl);
        assertEquals(ShopeeFarmPolicy.HELP_PRIZES_URL_PH, ph.helpPrizesUrl);
    }

    @Test
    void isFarmTileTextMatchesShopeeFarmAndRejectsFarma() {
        assertTrue(ShopeeFarmPolicy.isFarmTileText("Nông Trại Shopee"));
        assertTrue(ShopeeFarmPolicy.isFarmTileText("Shopee Nông Trại"));
        assertTrue(ShopeeFarmPolicy.isFarmTileText("Shopee Farm"));
        assertTrue(ShopeeFarmPolicy.isFarmTileText("Plant & Win 500 Shopee Coins"));
        assertTrue(ShopeeFarmPolicy.isFarmTileText("Trồng cây nhận xu"));
        assertTrue(ShopeeFarmPolicy.isFarmTileText("NHẬN 1000 GIỌT NƯỚC NGAY"));

        assertFalse(ShopeeFarmPolicy.isFarmTileText("1 CLICK NHẬN QUÀ NGAY"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText("KHO XU 10 TRIỆU"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText("QUÀ 15.000 XU"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText("TRÚNG 10.000 XU"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText("SĂN 50.000 XU"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText("SĂN ĐẾN 250.000 XU"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText("SĂN VOUCHER 500.000Đ NGAY"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText("Shopee Farma Vouchers"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText("ShopeePay"));
        assertFalse(ShopeeFarmPolicy.isFarmTileText(""));
        assertFalse(ShopeeFarmPolicy.isFarmTileText(null));
    }

    @Test
    void reminderDeliveryRejectsStaleEarlyAndDuplicateAlarms() {
        java.util.TimeZone zone = ShopeeFarmDailyPolicy.ZONE;
        long planned = vnMillis(2026, 12, 20, 23, 58, 0);
        assertTrue(ShopeeFarmDailyPolicy.isDeliveryDue(planned + 60_000, planned, zone));
        assertFalse(ShopeeFarmDailyPolicy.isDeliveryDue(planned - 1, planned, zone));
        assertFalse(ShopeeFarmDailyPolicy.isDeliveryDue(planned + 120_000, planned, zone));
        assertFalse(ShopeeFarmDailyPolicy.isDeliveryDue(planned, 0L, zone));
    }

    @Test
    void missedReminderIsDeliveredOnceOnTheSameDay() {
        java.util.TimeZone zone = ShopeeFarmDailyPolicy.ZONE;
        long due = vnMillis(2026, 12, 20, 9, 0, 0);
        long later = vnMillis(2026, 12, 20, 10, 0, 0);
        long tomorrow = vnMillis(2026, 12, 21, 9, 0, 0);
        assertEquals(later, ShopeeFarmDailyPolicy.trigger(later, due, 9, 0, zone));
        assertEquals(tomorrow, ShopeeFarmDailyPolicy.trigger(later, 0L, 9, 0, zone));
        assertEquals(tomorrow, ShopeeFarmDailyPolicy.trigger(later, tomorrow, 9, 0, zone));
        // Off since yesterday, started before today's time.
        assertEquals(tomorrow, ShopeeFarmDailyPolicy.trigger(vnMillis(2026, 12, 21, 7, 0, 0), due, 9, 0, zone));
    }

    @Test
    void isMainProcessNameAcceptsOnlyExactShopeeVnOrPhProcess() {
        assertTrue(ShopeeFarmFeatures.isMainProcessName("com.shopee.vn", "com.shopee.vn"));
        assertTrue(ShopeeFarmFeatures.isMainProcessName("com.shopee.ph", "com.shopee.ph"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("com.shopee.vn:phoenix", "com.shopee.vn"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("com.shopee.vn:CoreService", "com.shopee.vn"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("com.shopee.ph:phoenix", "com.shopee.ph"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("com.shopee.ph", "com.shopee.vn"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("com.shopee.vn", "com.shopee.ph"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("com.shopee.my", "com.shopee.my"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("com.shopee.my", "com.shopee.vn"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName(null, "com.shopee.vn"));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("com.shopee.vn", null));
        assertFalse(ShopeeFarmFeatures.isMainProcessName("", "com.shopee.vn"));
    }
}
