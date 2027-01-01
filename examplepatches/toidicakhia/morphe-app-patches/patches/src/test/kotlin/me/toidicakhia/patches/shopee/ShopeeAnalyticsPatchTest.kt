/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.shopee

import app.morphe.patcher.Fingerprint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ShopeeAnalyticsPatchTest {
    @Suppress("UNCHECKED_CAST")
    private fun <T> Fingerprint.internalGetter(name: String): T =
        javaClass.getMethod(name).invoke(this) as T

    private fun assertFingerprint(
        fingerprint: Fingerprint,
        definingClass: String,
        name: String,
        parameters: List<String>,
        returnType: String,
    ) {
        assertEquals(definingClass, fingerprint.internalGetter<String?>("getDefiningClass\$morphe_patcher"))
        assertEquals(name, fingerprint.internalGetter<String?>("getName\$morphe_patcher"))
        assertEquals(parameters, fingerprint.internalGetter<List<String>?>("getParameters\$morphe_patcher"))
        assertEquals(returnType, fingerprint.internalGetter<String?>("getReturnType\$morphe_patcher"))
    }

    @Test
    fun `patch metadata targets Shopee VN and PH and is enabled by default`() {
        assertEquals("Disable analytics / telemetry", shopeeDisableAnalyticsPatch.name)
        assertTrue(shopeeDisableAnalyticsPatch.default)
        assertNotNull(shopeeDisableAnalyticsPatch.description)
        val packages = shopeeDisableAnalyticsPatch.compatibility.orEmpty().map { it.packageName }.toSet()
        assertEquals(setOf("com.shopee.vn", "com.shopee.ph"), packages)
    }

    @Test
    fun `residual tracker fingerprints pin the exact 3 88 18 sender signatures`() {
        // Homepage /__t__ Retrofit wrapper; Observable.empty() is injected at index 0.
        assertFingerprint(
            ShopeeHomeTrackingApiPostFingerprint,
            "Lcom/shopee/app/biz/home/service/HomepageComponentServiceImpl\$a;",
            "a",
            listOf("Lokhttp3/RequestBody;"),
            "Lio/reactivex/l;",
        )

        // Native-home tracker k.c(String) posts the raw text/plain body directly.
        assertFingerprint(
            ShopeeHomeTrackerSendFingerprint,
            "Lcom/shopee/app/biz/home/ui/home/native_home/tracker/k;",
            "c",
            listOf("Ljava/lang/String;"),
            "V",
        )

        // SZ tracking kit single funnel for reportPB / livestream events.
        assertFingerprint(
            ShopeeSztrackingReportFingerprint,
            "Lcom/shopee/sz/ssztracking/c;",
            "d",
            listOf("Lcom/squareup/wire/Message;"),
            "V",
        )

        // xlog/Patronus uploader init runnable scheduled by LogUploaderContentProvider.
        assertFingerprint(
            ShopeeLogUploaderInitFingerprint,
            "Lcom/shopee/sz/logupprepare/a;",
            "run",
            emptyList(),
            "V",
        )

        // Ad/UBT tracking SDK sender; b$a$b success result is returned instead.
        assertFingerprint(
            ShopeeAdsTrackingSendFingerprint,
            "Lcom/shopee/adstracking/b;",
            "c",
            listOf(
                "Lcom/shopee/adstracking/models/AdsTrackingConfig;",
                "Lkotlin/coroutines/f;",
            ),
            "Ljava/lang/Object;",
        )

        // Facebook SDK deferred app link posted even when AutoLogAppEventsEnabled=false.
        assertFingerprint(
            ShopeeFacebookDeferredAppLinkFingerprint,
            "Lcom/facebook/applinks/AppLinkData;",
            "fetchDeferredAppLinkData",
            listOf("Landroid/content/Context;", "Lcom/facebook/applinks/AppLinkData\$CompletionHandler;"),
            "V",
        )
    }
}
