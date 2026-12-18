/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingHooks.java

package app.zaxor.extension.booking;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;

@SuppressWarnings("unused")
public final class BookingHooks {

    private BookingHooks() {}

    public static void onApplicationCreate(Application app) {
        BookingRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        BookingSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldBlockScreenshotDetector() {
        return BookingSettings.isActive(BookingPatchFeature.SCREENSHOT_DETECTOR_SILENCER)
                || BookingSettings.isActive(BookingPatchFeature.UNRESTRICTED_SCREENSHOTS);
    }

    public static boolean shouldForceAllInclusivePrice() {
        return BookingSettings.isActive(BookingPatchFeature.ALL_INCLUSIVE_PRICE_DISPLAY);
    }

    public static boolean shouldForcePerNightPrice() {
        return BookingSettings.isActive(BookingPatchFeature.PER_NIGHT_PRICE_DISPLAY);
    }

    public static boolean shouldHideInsuranceOffers() {
        return BookingSettings.isActive(BookingPatchFeature.HIDE_INSURANCE_OFFERS);
    }

    public static boolean shouldHideNonStaysVerticals() {
        return BookingSettings.isActive(BookingPatchFeature.STAYS_ONLY_MODE)
                || BookingSettings.isActive(BookingPatchFeature.HIDE_TOP_SERVICE_CHIPS);
    }

    public static boolean shouldBlockStartupPromotions() {
        return BookingSettings.isActive(BookingPatchFeature.DISABLE_STARTUP_PROMOTIONS);
    }

    public static boolean shouldBlockUpdatePrompts() {
        return BookingSettings.isActive(BookingPatchFeature.UPDATE_PROMPT_SILENCER)
                || BookingSettings.isActive(BookingPatchFeature.RATING_NAG_SILENCER);
    }

    public static boolean shouldFollowSystemTheme() {
        return BookingSettings.isActive(BookingPatchFeature.FOLLOW_SYSTEM_THEME);
    }

    public static String filterUrgencyMessage(String raw) {
        if (BookingSettings.isActive(BookingPatchFeature.URGENCY_DARKPATTERN_HIDER)) {
            return null;
        }
        return raw;
    }

    public static Object filterSponsoredListing(Object listing) {
        if (BookingSettings.isActive(BookingPatchFeature.PROMO_DECLUTTER)) {
            return null;
        }
        return listing;
    }

    public static int filterPreferredFlag(int rawFlag) {
        if (BookingSettings.isActive(BookingPatchFeature.PREFERRED_PARTNER_HIDER)
                && !BookingSettings.isActive(BookingPatchFeature.LABEL_PREFERRED_PROPERTIES)) {
            return 0;
        }
        return rawFlag;
    }

    public static void observeHotelModel(Object hotel) {
        if (hotel == null) return;
        BookingPropertyIntel.observeHotelModel(hotel);
    }

    public static void onPropertyPageLoading(Activity activity) {
        if (activity == null) return;
        BookingPropertyIntel.captureFromPropertyActivity(activity);
    }

    public static void onSortIdSelected(String sortId) {
        if (sortId == null || sortId.isEmpty()) return;
        String low = sortId.toLowerCase(java.util.Locale.US);
        if ("default".equals(low) || "auto".equals(low) || "popularity".equals(low)) return;
        if (BookingSettings.isActive(BookingPatchFeature.REMEMBER_RESULT_SORT)) {
            BookingSettings.setRememberedSortId(sortId);
        }
    }

    public static String getRememberedSortId() {
        if (!BookingSettings.isActive(BookingPatchFeature.REMEMBER_RESULT_SORT)) return null;
        return BookingSettings.getRememberedSortId();
    }

    public static boolean maybeOpenInExternalBrowser(android.content.Context context, Uri uri) {
        if (context == null || uri == null) return false;
        if (!BookingSettings.isActive(BookingPatchFeature.OPEN_LINKS_EXTERNAL_BROWSER)) return false;
        String url = uri.toString();
        String low = url.toLowerCase(java.util.Locale.US);
        // Never hijack payment, 3DS, OAuth, sign-in, or captcha flows
        if (low.contains("stripe") || low.contains("adyen") || low.contains("3ds")
                || low.contains("challenge") || low.contains("checkout") || low.contains("paynow")
                || low.contains("login") || low.contains("signin") || low.contains("oauth")
                || low.contains("auth") || low.contains("captcha")) {
            return false;
        }
        if (BookingSettings.isActive(BookingPatchFeature.LINK_SANITIZER)
                || BookingSettings.isActive(BookingPatchFeature.CLEAN_HOTEL_SHARE_URL)) {
            url = BookingLinkSanitizer.sanitizeUrl(url);
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean interceptStartupPromoActivity(Activity activity) {
        if (activity == null) return false;
        if (BookingRuntime.isPaymentOrSecurityProtectedActivity(activity)) return false;
        if (BookingSettings.isActive(BookingPatchFeature.DISABLE_STARTUP_PROMOTIONS)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onStartupPromoActivityCreated(Activity activity) {
        interceptStartupPromoActivity(activity);
    }

    /**
     * Clean-room hook for Booking's ReviewSortState.<init>(Filter, String):
     * when NEWEST_REVIEWS_FIRST is active and the current sort is default/relevance,
     * resolves the real newest/recent category ID from Filter.getCategories() via AuroraReflectCache.
     */
    public static String resolveReviewSortOption(Object filterObj, String currentOption) {
        if (!BookingSettings.isActive(BookingPatchFeature.NEWEST_REVIEWS_FIRST)) {
            return currentOption;
        }
        String low = currentOption == null ? "" : currentOption.trim().toLowerCase(java.util.Locale.US);
        boolean isDefaultOrRelevance = low.isEmpty()
                || low.contains("relevan")
                || low.equals("default")
                || low.equals("recommended")
                || low.equals("f_relevance");
        if (!isDefaultOrRelevance) {
            return currentOption;
        }
        try {
            if (filterObj != null) {
                Object cats = app.zaxor.aurora.AuroraReflectCache.invoke(filterObj, "getCategories");
                if (cats instanceof java.util.List) {
                    for (Object item : (java.util.List<?>) cats) {
                        if (item == null) continue;
                        Object idObj = app.zaxor.aurora.AuroraReflectCache.invoke(item, "getId");
                        Object labelObj = app.zaxor.aurora.AuroraReflectCache.invoke(item, "getDisplayValue");
                        String id = idObj instanceof CharSequence ? idObj.toString() : "";
                        String label = labelObj instanceof CharSequence ? labelObj.toString().toLowerCase(java.util.Locale.US) : "";
                        String idLow = id.toLowerCase(java.util.Locale.US);
                        if (!id.isEmpty() && (idLow.contains("recent") || idLow.contains("newest") || idLow.contains("date_desc")
                                || label.contains("newest") || label.contains("most recent") || label.contains("mới nhất"))) {
                            return id;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return "f_recent_desc";
    }

    public static String getSpoofedCountryCodeIfActive() {
        if (!BookingSettings.isActive(BookingPatchFeature.GEO_PRICING_SHIELD)) {
            return null;
        }
        return BookingSettings.getSpoofCountryCode();
    }

    public static boolean shouldOverrideUsPricing() {
        return BookingSettings.isActive(BookingPatchFeature.GEO_PRICING_SHIELD);
    }

    public static boolean getSpoofedIsUserFromUS() {
        String code = BookingSettings.getSpoofCountryCode();
        return "us".equalsIgnoreCase(code);
    }

    public static boolean shouldInterceptBackPress() {
        return BookingSettings.isActive(BookingPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null) return false;
        if (BookingRuntime.isPaymentOrSecurityProtectedActivity(activity)) return false;
        String cls = activity.getClass().getName();
        if (cls.contains("BookingStageActivity")
                && BookingSettings.isActive(BookingPatchFeature.CHECKOUT_ACCIDENTAL_BACK)) {
            return true;
        }
        return BookingSettings.isActive(BookingPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean interceptSurveyActivity(Activity activity) {
        if (activity == null) return false;
        if (BookingRuntime.isPaymentOrSecurityProtectedActivity(activity)) return false;
        if (BookingSettings.isActive(BookingPatchFeature.INAPP_SURVEY_SILENCER)
                || BookingSettings.isActive(BookingPatchFeature.RATING_NAG_SILENCER)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onSurveyActivityCreated(Activity activity) {
        interceptSurveyActivity(activity);
    }

    public static boolean interceptMinimalistShareActivity(Activity activity) {
        if (activity == null) return false;
        if (!BookingSettings.isActive(BookingPatchFeature.CLEAN_HOTEL_SHARE_URL)
                && !BookingSettings.isActive(BookingPatchFeature.LINK_SANITIZER)) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent != null) {
                sanitizeShareIntentInPlace(intent);
            }
        } catch (Throwable ignored) {}
        // Return false so MinimalistShareActivity continues rendering with sanitized extras.
        return false;
    }

    public static void onMinimalistShareCreated(Activity activity) {
        interceptMinimalistShareActivity(activity);
    }

    public static void sanitizeShareIntentInPlace(Intent intent) {
        if (intent == null) return;
        String extraText = intent.getStringExtra(Intent.EXTRA_TEXT);
        if (extraText != null && !extraText.isEmpty()) {
            String cleaned = BookingLinkSanitizer.sanitizeTextPayload(extraText);
            if (!extraText.equals(cleaned)) {
                intent.putExtra(Intent.EXTRA_TEXT, cleaned);
            }
        }
        Uri data = intent.getData();
        if (data != null) {
            String raw = data.toString();
            String cleaned = BookingLinkSanitizer.sanitizeUrl(raw);
            if (!raw.equals(cleaned)) {
                intent.setData(Uri.parse(cleaned));
            }
        }
    }
}
