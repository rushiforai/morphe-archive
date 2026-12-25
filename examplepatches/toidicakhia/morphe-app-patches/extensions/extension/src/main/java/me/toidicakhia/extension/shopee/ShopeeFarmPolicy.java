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

import java.net.URI;
import java.util.Locale;
import java.util.regex.Pattern;

/** Bilingual EN/VI policy checks, strict Farm URL allowlist, and screen matchers for Shopee VN and Shopee PH. */
public final class ShopeeFarmPolicy {
    public static final String PACKAGE_NAME = "com.shopee.vn";
    public static final String PACKAGE_NAME_PH = "com.shopee.ph";
    public static final String COINS_URL = "https://shopee.vn/shopee-coins/";
    public static final String COINS_URL_PH = "https://shopee.ph/shopee-coins/";
    public static final String FARM_HOST = "games.shopee.vn";
    public static final String FARM_HOST_PH = "games.shopee.ph";
    public static final String HELP_CHECKIN_URL = "https://help.shopee.vn/portal/4/article/79246";
    public static final String HELP_COINS_FAQ_URL = "https://help.shopee.vn/portal/4/article/79144";
    public static final String HELP_PRIZES_URL = "https://help.shopee.vn/portal/4/article/79252";
    public static final String HELP_CHECKIN_URL_PH = "https://help.shopee.ph/portal/4/article/79246";
    public static final String HELP_COINS_FAQ_URL_PH = "https://help.shopee.ph/portal/4/article/79144";
    public static final String HELP_PRIZES_URL_PH = "https://help.shopee.ph/portal/4/article/79252";

    /** Region-specific runtime strings derived from the installed app package. */
    public static final class Region {
        public final String packageName;
        public final String code;
        public final String appName;
        public final String countryName;
        public final String timeZoneId;
        public final String utcOffset;
        public final String currency;
        public final String coinsUrl;
        public final String farmHost;
        public final String helpHost;
        public final String helpCheckinUrl;
        public final String helpCoinsFaqUrl;
        public final String helpPrizesUrl;

        private Region(String packageName, String code, String countryName, String timeZoneId,
                       String utcOffset, String currency, String coinsUrl, String farmHost,
                       String helpHost, String helpCheckinUrl, String helpCoinsFaqUrl,
                       String helpPrizesUrl) {
            this.packageName = packageName;
            this.code = code;
            this.appName = "Shopee " + code;
            this.countryName = countryName;
            this.timeZoneId = timeZoneId;
            this.utcOffset = utcOffset;
            this.currency = currency;
            this.coinsUrl = coinsUrl;
            this.farmHost = farmHost;
            this.helpHost = helpHost;
            this.helpCheckinUrl = helpCheckinUrl;
            this.helpCoinsFaqUrl = helpCoinsFaqUrl;
            this.helpPrizesUrl = helpPrizesUrl;
        }
    }

    private static final Region VN_REGION = new Region(
            PACKAGE_NAME, "VN", "Vietnam", "Asia/Ho_Chi_Minh", "UTC+7", "Xu",
            COINS_URL, FARM_HOST, "help.shopee.vn",
            HELP_CHECKIN_URL, HELP_COINS_FAQ_URL, HELP_PRIZES_URL);
    private static final Region PH_REGION = new Region(
            PACKAGE_NAME_PH, "PH", "Philippines", "Asia/Manila", "UTC+8", "Coins",
            COINS_URL_PH, FARM_HOST_PH, "help.shopee.ph",
            HELP_CHECKIN_URL_PH, HELP_COINS_FAQ_URL_PH, HELP_PRIZES_URL_PH);

    public static boolean isSupportedPackage(String packageName) {
        return PACKAGE_NAME.equals(packageName) || PACKAGE_NAME_PH.equals(packageName);
    }

    public static boolean isPhilippines(String packageName) {
        return PACKAGE_NAME_PH.equals(packageName);
    }

    public static Region regionFor(String packageName) {
        return PACKAGE_NAME_PH.equals(packageName) ? PH_REGION : VN_REGION;
    }

    private static final String[] ATTENTION_MARKERS = {
            // English markers
            "log in to shopee",
            "login to claim",
            "enter otp",
            "captcha",
            "verify your identity",
            "verification",
            "slide to verify",
            "slide to complete the puzzle",
            "unusual activity",
            "log in to start earning coins",
            "log in to earn coins",
            // Vietnamese markers
            "đăng nhập",
            "đăng nhập để nhận xu",
            "nhập vào mã xác minh",
            "mã xác thực (otp)",
            "mã otp",
            "vui lòng nhập mã để tiếp tục",
            "phát hiện hoạt động bất thường",
            "dấu hiệu bất thường",
            "(b05)",
            "xác minh danh tính",
            "trượt để xác minh",
            "trượt để hoàn thành",
            "xác nhận bảo mật"
    };

    private static final String[] VN_COINS_CONTEXT_MARKERS = {
            "nhận ngay",
            "nhấn để nhận ngay",
            "quay lại vào ngày mai",
            "săn thêm xu",
            "phiên chợ voucher",
            "xu của tôi",
            "lịch sử",
            "nông trại shopee",
            "điểm danh",
            "trồng cây"
    };

    private static final String[] EN_COINS_CONTEXT_MARKERS = {
            "check in today",
            "come back tomorrow",
            "my coins",
            "redeem your coins",
            "earn shopee coins",
            "history",
            "shopee farm",
            "check-in daily to earn",
            "plant & win"
    };

    private static final String[] CHECKIN_ALREADY_CLAIMED_MARKERS = {
            "quay lại vào ngày mai để nhận",
            "come back tomorrow to get",
            "(b04)"
    };

    private static final String[] CHECKIN_BUTTON_CLAIMED_MARKERS = {
            "nhận thêm",
            "earn more",
            "đã nhận",
            "đã điểm danh",
            "checked in",
            "claimed"
    };

    private static final String[] CHECKIN_CONTROL_EXCLUSIONS = {
            "quay lại vào ngày mai",
            "come back tomorrow",
            "đã nhận",
            "nhận thêm",
            "earn more",
            "đổi",
            "redeem",
            "đăng nhập",
            "log in",
            "nạp",
            "mua",
            "thanh toán",
            "voucher"
    };

    private static final String[] CHECKIN_TEST_IDS = {
            "COINS_HOME.main_checkin_button",
            "COINS_HOME.check_in_today",
            "COINS_HOME.ObservableComponent.check_in_today",
            "buttonCheckIn"
    };

    private static final String[] CHECKIN_SHORT_EN_LABELS = {
            "check in",
            "check-in",
            "check in now",
            "check-in now",
            "check in today",
            "check-in today"
    };

    private static final Pattern CHECKIN_VI_RECEIVE_NOW_PATTERN = Pattern.compile(
            "^nhận ngay (?:lên tới )?\\d[\\d.,]*(?:\\s*(?:xu|hôm nay))?!?$"
    );

    private static final Pattern CHECKIN_VI_TAP_PATTERN = Pattern.compile(
            "^nhấn để nhận ngay(?:\\s+\\d[\\d.,]*(?:\\s*(?:xu|hôm nay))?)?!?$"
    );

    private static final Pattern CHECKIN_VI_CHECKIN_PATTERN = Pattern.compile(
            "^điểm danh(?:\\s+ngay|\\s+nhận(?:\\s+ngay)?(?:\\s+lên tới)?\\s+\\d[\\d.,]*(?:\\s*(?:xu|hôm nay))?)!?$"
    );

    private static final Pattern CHECKIN_EN_PATTERN = Pattern.compile(
            "^check[\\s-]*in\\s+(?:today\\s+to\\s+get|to\\s+earn)(?:\\s+up\\s+to)?(?:\\s+\\d[\\d.,]*(?:\\s*(?:coins?|today))?)?!?$"
    );

    private static final Pattern ALLOWED_AUTHORITY = Pattern.compile(
            "^games\\.shopee\\.(?:vn|ph)(?::443)?$",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern FARM_TILE_PATTERN = Pattern.compile(
            "(?:nông\\s+trại\\s+shopee|shopee\\s+nông\\s+trại|\\bshopee\\s+farm\\b|\\bplant\\s*(?:&|and)\\s*win\\b|trồng\\s+cây\\s+nhận\\s+xu|\\btrồng\\s+cây\\b|giọt\\s+nước)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private ShopeeFarmPolicy() {
    }

    public static boolean needsAttention(String page) {
        if (page == null || page.isEmpty()) return false;
        String lower = page.toLowerCase(Locale.ROOT);
        for (String marker : ATTENTION_MARKERS) {
            if (lower.contains(marker)) return true;
        }
        return false;
    }

    public static boolean isCaptchaActivityClass(String className) {
        if (className == null || className.isEmpty()) return false;
        return className.toLowerCase(Locale.ROOT).contains("captcha");
    }

    public static boolean isAllowedFarmUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return false;
        try {
            URI uri = new URI(trimmed);
            if (!"https".equalsIgnoreCase(uri.getScheme())) return false;
            if (uri.getRawUserInfo() != null) return false;
            String host = uri.getHost();
            if (host == null
                    || (!FARM_HOST.equalsIgnoreCase(host) && !FARM_HOST_PH.equalsIgnoreCase(host))) {
                return false;
            }
            int port = uri.getPort();
            if (port != -1 && port != 443) return false;
            String rawAuthority = uri.getRawAuthority();
            if (rawAuthority == null || !ALLOWED_AUTHORITY.matcher(rawAuthority).matches()) {
                return false;
            }
            String path = uri.getPath();
            String rawPath = uri.getRawPath();
            return isAllowedFarmPath(path) && isAllowedFarmPath(rawPath);
        } catch (Exception ignored) {
            return false;
        }
    }

    public static boolean isCoinsPage(String page) {
        if (page == null || page.isEmpty()) return false;
        String lower = page.toLowerCase(Locale.ROOT);
        boolean hasEnHeader = lower.contains("coins rewards page")
                || lower.contains("coins reward page")
                || lower.contains("shopee coins");
        if (hasEnHeader) {
            for (String marker : EN_COINS_CONTEXT_MARKERS) {
                if (lower.contains(marker)) return true;
            }
        }
        boolean hasViHeader = lower.contains("shopee xu")
                || lower.contains("ưu đãi shopee xu");
        if (hasViHeader) {
            for (String marker : VN_COINS_CONTEXT_MARKERS) {
                if (lower.contains(marker)) return true;
            }
        }
        return false;
    }

    public static boolean isCheckinAlreadyClaimed(String page) {
        if (page == null || page.isEmpty()) return false;
        String lower = page.toLowerCase(Locale.ROOT);
        for (String marker : CHECKIN_ALREADY_CLAIMED_MARKERS) {
            if (lower.contains(marker)) return true;
        }
        return false;
    }

    public static boolean isCheckinButtonAlreadyClaimed(String buttonLabel) {
        if (buttonLabel == null || buttonLabel.isEmpty()) return false;
        if (isCheckinAlreadyClaimed(buttonLabel)) return true;
        String lower = buttonLabel.toLowerCase(Locale.ROOT);
        for (String marker : CHECKIN_BUTTON_CLAIMED_MARKERS) {
            if (lower.contains(marker)) return true;
        }
        return false;
    }

    public static boolean isCheckinTestId(Object tagOrDesc) {
        if (tagOrDesc == null) return false;
        String id = String.valueOf(tagOrDesc);
        for (String expected : CHECKIN_TEST_IDS) {
            if (expected.equals(id)) return true;
        }
        return false;
    }

    public static boolean isCheckinControlText(String text) {
        if (text == null) return false;
        String lower = text.trim().toLowerCase(Locale.ROOT);
        if (lower.isEmpty()) return false;
        for (String exclusion : CHECKIN_CONTROL_EXCLUSIONS) {
            if (lower.contains(exclusion)) return false;
        }
        if (CHECKIN_VI_RECEIVE_NOW_PATTERN.matcher(lower).matches()
                || CHECKIN_VI_TAP_PATTERN.matcher(lower).matches()
                || CHECKIN_VI_CHECKIN_PATTERN.matcher(lower).matches()
                || CHECKIN_EN_PATTERN.matcher(lower).matches()) {
            return true;
        }
        for (String label : CHECKIN_SHORT_EN_LABELS) {
            if (label.equals(lower)) return true;
        }
        return false;
    }

    public static boolean isCheckinConfirmed(String page) {
        if (page == null || page.isEmpty()) return false;
        String lower = page.toLowerCase(Locale.ROOT);
        return (lower.contains("chúc mừng! bạn nhận được") && lower.contains("xu"))
                || lower.contains("congrats! you got")
                || (lower.contains("you got ") && lower.contains("coins"))
                || lower.contains("congrats! you won")
                || lower.contains("congrats! you are rewarded");
    }

    public static boolean isFarmTileText(String text) {
        if (text == null || text.isEmpty()) return false;
        return FARM_TILE_PATTERN.matcher(text).find();
    }

    private static boolean isAllowedFarmPath(String path) {
        return "/farm".equals(path) || "/farm/".equals(path);
    }
}
