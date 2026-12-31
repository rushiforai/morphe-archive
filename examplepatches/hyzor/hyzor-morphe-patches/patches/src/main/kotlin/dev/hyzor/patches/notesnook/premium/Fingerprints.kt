/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from the Notesnook fingerprints in hxreborn/morphe-patches (GPLv3),
 * re-resolved for 3.4.18: React Native's Kotlin rewrite moved the OkHttp callback
 * out of NetworkingModule$ResponseHandler into sendRequestInternal$2. The same
 * shape holds in 3.4.19.
 */

package dev.hyzor.patches.notesnook.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * The OkHttp callback React Native's networking module registers for every request.
 *
 * In the RN build Notesnook 3.4.19 ships, the callback no longer lives on
 * `NetworkingModule$ResponseHandler` itself (that class became a data holder with
 * `supports()`/`toResponseData()`); the `okhttp3.Callback` implementation is the anonymous
 * class `NetworkingModule$sendRequestInternal$2`. Its `onResponse` reads the response body
 * into a byte array and hands it to every registered response handler's
 * `toResponseData([B)` — which is exactly the value the subscription rewrite wraps.
 *
 * The method is anchored by name and signature; the filter requires the
 * `NetworkingModule$ResponseHandler.toResponseData([B)` call so none of the app's other
 * `okhttp3.Callback` implementations can match. `/…;` is an ends-with descriptor, so the
 * filter survives RN package moves.
 */
internal object ResponseHandlerFingerprint : Fingerprint(
    name = "onResponse",
    returnType = "V",
    parameters = listOf("Lokhttp3/Call;", "Lokhttp3/Response;"),
    filters = listOf(
        methodCall(
            definingClass = "/NetworkingModule\$ResponseHandler;",
            name = "toResponseData",
            parameters = listOf("[B"),
            returnType = "Lcom/facebook/react/bridge/WritableMap;",
        ),
    ),
)
