/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/booking/shared/BookingHookEngine.kt

package app.zaxor.patches.booking.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.booking.shared.BookingConstants.APP_CLASS
import app.zaxor.patches.booking.shared.BookingConstants.HOOKS_CLASS
import app.zaxor.patches.shared.availableLocalScratchRegisters
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry

internal fun BytecodePatchContext.ensureBookingAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("BookingHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markBookingFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureBookingTelemetryHook() {
    val consentTargets = listOf(
        "Lcom/booking/appsflyerservices/consent/AppsFlyerMarketingConsentTracker;" to setOf("setConsent"),
        "Lcom/booking/appsflyerservices/consent/AppsFlyerConsentHelper;" to setOf("setDMAConsentOnAppsFlyer"),
    )
    var idx = 0
    for ((clsName, methodNames) in consentTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name in methodNames && m.returnType == "V" && m.implementation != null) {
                idx++
                m.injectSafeVoidGuardAtEntry(
                    HOOKS_CLASS,
                    "shouldSuppressTelemetry",
                    "zaxor_bk_allow_af_consent_$idx",
                )
            }
        }
    }
}

internal fun BytecodePatchContext.ensureBookingScreenshotShieldHook() {
    val cls = mutableClassDefByOrNull("Lcom/booking/debug/screenshot/ScreenshotDetector;") ?: return
    val start = cls.methods.firstOrNull {
        it.name == "start" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
    } ?: return
    start.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldBlockScreenshotDetector",
        "zaxor_bk_allow_ss",
    )
}

internal fun BytecodePatchContext.ensureBookingSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lio/embrace/android/embracesdk/Embrace;" to setOf(
            "addBreadcrumb",
            "logMessage",
            "logInfo",
            "logWarning",
            "logError",
            "start",
        ),
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/facebook/appevents/AppEventsLogger;" to setOf("logEvent"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
    )
    var idx = 0
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            idx++
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldSuppressTelemetry",
                "zaxor_bk_allow_sdk_$idx",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureBookingSurveyAndShareHook() {
    val surveyActivities = listOf(
        "Lcom/booking/survey/gizmo/GizmoWebViewActivity;",
        "Lcom/booking/survey/cancellation/SurveyActivity;",
    )
    for ((idx, clsName) in surveyActivities.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptSurveyActivity",
            "zaxor_bk_allow_survey_$idx",
            "onSurveyActivityCreated",
        )
    }

    val shareCls = mutableClassDefByOrNull("Lcom/booking/sharing/MinimalistShareActivity;")
    val shareOnCreate = shareCls?.methods?.firstOrNull {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    }
    shareOnCreate?.injectSafePostSuperOnCreateInterceptor(
        HOOKS_CLASS,
        "interceptMinimalistShareActivity",
        "zaxor_bk_allow_min_share",
        "onMinimalistShareCreated",
    )
}

internal fun BytecodePatchContext.ensureBookingAllInclusiveAndPerNightHook() {
    val priceDetailsCls = mutableClassDefByOrNull("Lcom/booking/common/data/HotelPriceDetails;")
    if (priceDetailsCls != null) {
        val getGross = priceDetailsCls.methods.firstOrNull {
            it.name == "getGrossPrice" && it.parameterTypes.isEmpty() &&
                it.returnType == "Lcom/booking/common/data/price/Price;" && it.implementation != null
        }
        if (getGross != null && getGross.availableLocalScratchRegisters() >= 1 &&
            getGross.implementation!!.instructions.none { it.toString().contains("shouldForceAllInclusivePrice") }
        ) {
            getGross.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldForceAllInclusivePrice()Z
                    move-result v0
                    if-eqz v0, :zaxor_bk_gross_orig
                    invoke-virtual/range {p0 .. p0}, Lcom/booking/common/data/HotelPriceDetails;->getAllInclusivePrice()Lcom/booking/common/data/price/Price;
                    move-result-object v0
                    if-eqz v0, :zaxor_bk_gross_orig
                    return-object v0
                    :zaxor_bk_gross_orig
                    nop
                """.trimIndent(),
            )
        }

        val getWithout = priceDetailsCls.methods.firstOrNull {
            it.name == "getPriceWithoutExcludedCharges" && it.parameterTypes.isEmpty() &&
                it.returnType == "D" && it.implementation != null
        }
        if (getWithout != null && getWithout.availableLocalScratchRegisters() >= 2 &&
            getWithout.implementation!!.instructions.none { it.toString().contains("shouldForceAllInclusivePrice") }
        ) {
            getWithout.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldForceAllInclusivePrice()Z
                    move-result v0
                    if-eqz v0, :zaxor_bk_without_orig
                    invoke-virtual/range {p0 .. p0}, Lcom/booking/common/data/HotelPriceDetails;->getPriceIncludedExcludedCharges()D
                    move-result-wide v0
                    return-wide v0
                    :zaxor_bk_without_orig
                    nop
                """.trimIndent(),
            )
        }
    }

    val compositeCls = mutableClassDefByOrNull("Lcom/booking/common/data/price/BPriceBreakdownComposite;")
    val perNight = compositeCls?.methods?.firstOrNull {
        it.name == "isBeExpValuePerNightPricesInVariant" && it.parameterTypes.isEmpty() &&
            it.returnType == "Z" && it.implementation != null
    }
    perNight?.injectSafeBooleanOverrideAtEntry(
        HOOKS_CLASS,
        "shouldForcePerNightPrice",
        true,
        "zaxor_bk_per_night_orig",
    )
}

internal fun BytecodePatchContext.ensureBookingPropertyIntelHook() {
    val hotelCls = mutableClassDefByOrNull("Lcom/booking/common/data/Hotel;")
    val updateFromBlock = hotelCls?.methods?.firstOrNull {
        it.name == "updateFromHotelBlock" && it.returnType == "V" && it.implementation != null
    }
    if (updateFromBlock != null &&
        updateFromBlock.implementation!!.instructions.none { it.toString().contains("observeHotelModel") }
    ) {
        updateFromBlock.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->observeHotelModel(Ljava/lang/Object;)V",
        )
    }

    val propActCls = mutableClassDefByOrNull("Lcom/booking/property/detail/PropertyPageActivity;")
    val loadHotel = propActCls?.methods?.firstOrNull {
        it.name == "loadHotelObjectV2" && it.returnType == "V" && it.implementation != null
    }
    if (loadHotel != null &&
        loadHotel.implementation!!.instructions.none { it.toString().contains("onPropertyPageLoading") }
    ) {
        loadHotel.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onPropertyPageLoading(Landroid/app/Activity;)V",
        )
    }

    val reviewSortCls = mutableClassDefByOrNull("Lcom/booking/ugc/ui/reviews/content/ReviewSortState;")
    val reviewSortCtor = reviewSortCls?.methods?.firstOrNull {
        it.name == "<init>" && it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == "Lcom/booking/ugc/review/model/Filter;" &&
            it.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            it.returnType == "V" && it.implementation != null
    }
    if (reviewSortCtor != null &&
        reviewSortCtor.implementation!!.instructions.none { it.toString().contains("resolveReviewSortOption") }
    ) {
        reviewSortCtor.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, $HOOKS_CLASS->resolveReviewSortOption(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureBookingGeoPricingShieldHook() {
    val userLocCls = mutableClassDefByOrNull("Lcom/booking/location/UserLocation;")
    val getUsersCountry = userLocCls?.methods?.firstOrNull {
        it.name == "getUsersCountryCode" && it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            it.returnType == "Ljava/lang/String;" && it.implementation != null
    }
    if (getUsersCountry != null && getUsersCountry.availableLocalScratchRegisters() >= 1 &&
        getUsersCountry.implementation!!.instructions.none { it.toString().contains("getSpoofedCountryCodeIfActive") }
    ) {
        getUsersCountry.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->getSpoofedCountryCodeIfActive()Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :zaxor_bk_geo_country_orig
                return-object v0
                :zaxor_bk_geo_country_orig
                nop
            """.trimIndent(),
        )
    }

    val priceLocCls = mutableClassDefByOrNull("Lcom/booking/price/common/utils/PriceModeUserLocationUtility;")
    val isFromUs = priceLocCls?.methods?.firstOrNull {
        it.name == "isUserFromUS" && it.parameterTypes.isEmpty() &&
            it.returnType == "Z" && it.implementation != null
    }
    if (isFromUs != null && isFromUs.availableLocalScratchRegisters() >= 1 &&
        isFromUs.implementation!!.instructions.none { it.toString().contains("shouldOverrideUsPricing") }
    ) {
        isFromUs.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->shouldOverrideUsPricing()Z
                move-result v0
                if-eqz v0, :zaxor_bk_geo_us_orig
                invoke-static {}, $HOOKS_CLASS->getSpoofedIsUserFromUS()Z
                move-result v0
                return v0
                :zaxor_bk_geo_us_orig
                nop
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureBookingSortAndStaysFocusHook() {
    val sortTypeCls = mutableClassDefByOrNull("Lcom/booking/searchquery/SortType;")
    if (sortTypeCls != null) {
        val fromId = sortTypeCls.methods.firstOrNull {
            it.name == "fromId" && it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                it.returnType == "Lcom/booking/searchquery/SortType;" && it.implementation != null
        }
        if (fromId != null &&
            fromId.implementation!!.instructions.none { it.toString().contains("onSortIdSelected") }
        ) {
            fromId.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onSortIdSelected(Ljava/lang/String;)V",
            )
        }

        val getDefault = sortTypeCls.methods.firstOrNull {
            it.name == "getDefaultType" && it.parameterTypes.isEmpty() &&
                it.returnType == "Lcom/booking/searchquery/SortType;" && it.implementation != null
        }
        if (getDefault != null && getDefault.availableLocalScratchRegisters() >= 1 &&
            getDefault.implementation!!.instructions.none { it.toString().contains("getRememberedSortId") }
        ) {
            getDefault.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->getRememberedSortId()Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :zaxor_bk_sort_orig
                    invoke-static {v0}, Lcom/booking/searchquery/SortType;->fromId(Ljava/lang/String;)Lcom/booking/searchquery/SortType;
                    move-result-object v0
                    if-eqz v0, :zaxor_bk_sort_orig
                    return-object v0
                    :zaxor_bk_sort_orig
                    nop
                """.trimIndent(),
            )
        }
    }

    val navBarCls = mutableClassDefByOrNull("Lcom/booking/appindexcomponents/verticalnavigationbar/VerticalNavigationBarKt;")
    val navBar = navBarCls?.methods?.firstOrNull {
        it.name == "VerticalNavigationBar" && it.returnType == "V" && it.implementation != null
    }
    navBar?.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldHideNonStaysVerticals",
        "zaxor_bk_allow_vertical_nav",
    )
}

internal fun BytecodePatchContext.ensureBookingDeepModelFilterHook() {
    val hotelCls = mutableClassDefByOrNull("Lcom/booking/common/data/Hotel;")
    if (hotelCls != null) {
        for (mName in listOf("setUrgencyMessage", "setUrgencyRoomMessage")) {
            val m = hotelCls.methods.firstOrNull {
                it.name == mName && it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    it.returnType == "V" && it.implementation != null
            }
            if (m != null && m.implementation!!.instructions.none { it.toString().contains("filterUrgencyMessage") }) {
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {p1 .. p1}, $HOOKS_CLASS->filterUrgencyMessage(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object p1
                    """.trimIndent(),
                )
            }
        }

        val setSponsored = hotelCls.methods.firstOrNull {
            it.name == "setSponsoredListing" && it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Lcom/booking/sponsoredlistings/data/SponsoredListing;" &&
                it.returnType == "V" && it.implementation != null
        }
        if (setSponsored != null &&
            setSponsored.implementation!!.instructions.none { it.toString().contains("filterSponsoredListing") }
        ) {
            setSponsored.addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p1}, $HOOKS_CLASS->filterSponsoredListing(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, Lcom/booking/sponsoredlistings/data/SponsoredListing;
                """.trimIndent(),
            )
        }

        for (mName in listOf("setPreferred", "setPreferredPlus")) {
            val m = hotelCls.methods.firstOrNull {
                it.name == mName && it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString() == "I" &&
                    it.returnType == "V" && it.implementation != null
            }
            if (m != null && m.implementation!!.instructions.none { it.toString().contains("filterPreferredFlag") }) {
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {p1 .. p1}, $HOOKS_CLASS->filterPreferredFlag(I)I
                        move-result p1
                    """.trimIndent(),
                )
            }
        }
    }

    val insCls = mutableClassDefByOrNull("Lcom/booking/bookingprocess/insurance/provider/BpInsuranceEntryPointProvider;")
    val insContent = insCls?.methods?.firstOrNull {
        it.name == "Content" && it.returnType == "V" && it.implementation != null
    }
    insContent?.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldHideInsuranceOffers",
        "zaxor_bk_allow_insurance",
    )
}

internal fun BytecodePatchContext.ensureBookingStartupAndUpdateBlockerHook() {
    val onboardSheetCls = mutableClassDefByOrNull(
        "Lcom/booking/appindexcomponents/productpatterns/homelaunchsheet/fullscreenheet/OnboardingFullScreenSheet;",
    )
    val sheetContent = onboardSheetCls?.methods?.firstOrNull {
        it.name == "sheetContent" && it.returnType == "V" && it.implementation != null
    }
    sheetContent?.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldBlockStartupPromotions",
        "zaxor_bk_allow_onboard_sheet",
    )

    val pushConsentCls = mutableClassDefByOrNull(
        "Lcom/booking/subscriptions/pushconsent/components/onboarding/PushNotificationConsentActivity;",
    )
    val pushOnCreate = pushConsentCls?.methods?.firstOrNull {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    }
    pushOnCreate?.injectSafePostSuperOnCreateInterceptor(
        HOOKS_CLASS,
        "interceptStartupPromoActivity",
        "zaxor_bk_allow_push_consent",
        "onStartupPromoActivityCreated",
    )

    val updateDelegateCls = mutableClassDefByOrNull("Lcom/booking/inappupdate/InAppUpdateActivityDelegate;")
    if (updateDelegateCls != null) {
        val onActCreated = updateDelegateCls.methods.firstOrNull {
            it.name == "onActivityCreated" && it.returnType == "V" && it.implementation != null
        }
        onActCreated?.injectSafeVoidGuardAtEntry(
            HOOKS_CLASS,
            "shouldBlockUpdatePrompts",
            "zaxor_bk_allow_inapp_update_create",
        )

        val showWeb = updateDelegateCls.methods.firstOrNull {
            it.name == "showWebUpdateDialog" && it.returnType == "V" && it.implementation != null
        }
        showWeb?.injectSafeVoidGuardAtEntry(
            HOOKS_CLASS,
            "shouldBlockUpdatePrompts",
            "zaxor_bk_allow_web_update_dialog",
        )
    }
}

internal fun BytecodePatchContext.ensureBookingBrowserAndThemeHook() {
    val customTabsCls = mutableClassDefByOrNull("Landroidx/browser/customtabs/CustomTabsIntent;")
    val launchUrl = customTabsCls?.methods?.firstOrNull {
        it.name == "launchUrl" && it.returnType == "V" &&
            it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            it.parameterTypes[1].toString() == "Landroid/net/Uri;" &&
            it.implementation != null
    }
    if (launchUrl != null && launchUrl.availableLocalScratchRegisters() >= 1 &&
        launchUrl.implementation!!.instructions.none { it.toString().contains("maybeOpenInExternalBrowser") }
    ) {
        launchUrl.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p1 .. p2}, $HOOKS_CLASS->maybeOpenInExternalBrowser(Landroid/content/Context;Landroid/net/Uri;)Z
                move-result v0
                if-eqz v0, :zaxor_bk_custom_tab_orig
                return-void
                :zaxor_bk_custom_tab_orig
                nop
            """.trimIndent(),
        )
    }

    val darkUtilsCls = mutableClassDefByOrNull("Lcom/booking/shell/components/theme/DarkModeUtils;")
    val isDark = darkUtilsCls?.methods?.firstOrNull {
        it.name == "isDarkModeEnabled" && it.returnType == "Z" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            it.implementation != null
    }
    if (isDark != null && isDark.availableLocalScratchRegisters() >= 1 &&
        isDark.implementation!!.instructions.none { it.toString().contains("shouldFollowSystemTheme") }
    ) {
        isDark.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->shouldFollowSystemTheme()Z
                move-result v0
                if-eqz v0, :zaxor_bk_theme_orig
                invoke-static {}, Lcom/booking/shell/components/theme/DarkModeUtils;->isSystemInDarkMode()Z
                move-result v0
                return v0
                :zaxor_bk_theme_orig
                nop
            """.trimIndent(),
        )
    }
}
