package arpit.morphe.patches.qustodio.premium

import app.morphe.patcher.patch.PatchException

/**
 * Patches Qustodio's React web bundle in two places:
 *
 * 1. **License response** — the app is a Cordova shell around a React app, and its entire
 *    client-side plan state comes from `LicenseRecord.fromPayload(payload)` in
 *    `records/license.ts`. That maps the account license response into the Immutable record
 *    (`type`, `subtype`, `maxDevices`, `maxProfiles`, `endDate`) that every local gate reads.
 *    The override reports `premium_complete` / `LICENSE_PREMIUM` with high limits and a
 *    far-future expiry.
 * 2. **Features response** — the backend also answers
 *    `GET v2/accounts/{uid}/features` with per-feature statuses (`available`,
 *    `requires_upgrade`, `not_available`). The client maps those payloads in
 *    `requestReceiveFeatures` (`response.features.map(feature => FeaturesOperations.fromPayload(feature))`).
 *    The mapper is wrapped so `requires_upgrade` becomes `available`, unlocking the premium
 *    configuration/rules surfaces the backend still marks as upgrade-only. `not_available` is
 *    left intact because it means the feature does not exist on this build/platform, not that
 *    it needs a higher plan.
 *
 * The bundle is minified, so both hooks are located by structure (the license payload field
 * sequence and the features-map callback around `fromPayload`) rather than by minified class or
 * function names. Every anchor must be unique; anything else fails the patch instead of
 * corrupting the bundle.
 */
internal class QustodioLicenseBundle(private val source: String) {
    private companion object {
        /** The tail of the license record literal; unique per bundle. */
        const val SUBTYPE_FIELD = ".licenseSubType,isEligibleForManualTrial"

        /** The minified `fromPayload` function prefix. */
        const val FROM_PAYLOAD = ".fromPayload=function("

        /** How far before the subtype field the parser signature may sit. */
        const val MAX_SIGNATURE_DISTANCE = 2000

        const val PREMIUM_SUBTYPE = "premium_complete"
        const val PREMIUM_TYPE = "LICENSE_PREMIUM"

        /** A valid non-expiring-ish date so date formatting never renders `Invalid date`. */
        const val FAR_FUTURE_DATE = "2099-12-31 23:59:59"

        const val UNLIMITED_LIMIT = 999

        /**
         * The features response mapper, e.g.
         * `.features.map((function(e){return o.fromPayload(e)}))` in the minified bundle.
         * Group 1 is the callback parameter used by the `fromPayload` call.
         */
        val FEATURE_MAP_PATTERN = Regex(
            """\.features\.map\(\(function\(([A-Za-z_${'$'}][\w${'$'}]*)\)\{return [A-Za-z_${'$'}][\w${'$'}]*\.fromPayload\(\1\)\}\)\)""",
        )
    }

    fun unlockPremium(): String {
        val licensePatched = patchLicenseParser(source)
        return patchFeaturesResponse(licensePatched)
    }

    private fun patchLicenseParser(input: String): String {
        val fieldIndex = input.singleIndexOf(SUBTYPE_FIELD)
        val signatureStart = input.lastIndexOf(FROM_PAYLOAD, fieldIndex)
        if (signatureStart < 0 || fieldIndex - signatureStart > MAX_SIGNATURE_DISTANCE) {
            throw PatchException(
                "Qustodio license parser not found: the `$FROM_PAYLOAD` signature does not precede " +
                    "`$SUBTYPE_FIELD` in the web bundle.",
            )
        }

        val paramsStart = signatureStart + FROM_PAYLOAD.length
        val paramsEnd = input.indexOf(')', paramsStart)
        if (paramsEnd < 0 || paramsEnd - paramsStart > 64) {
            throw PatchException("Qustodio license parser has an unexpected signature near offset $signatureStart.")
        }
        val payload = input.substring(paramsStart, paramsEnd).trim()
        if (!payload.matches(Regex("[A-Za-z_$][A-Za-z0-9_$]*"))) {
            throw PatchException(
                "Qustodio license parser parameter is not a plain identifier: `$payload`.",
            )
        }

        val bodyStart = input.indexOf('{', paramsEnd)
        if (bodyStart < 0 || bodyStart - paramsEnd > 8) {
            throw PatchException("Qustodio license parser has no function body near offset $paramsEnd.")
        }

        // Mutate the payload before `fromPayload` reads it. Writing the payload instead of replacing
        // the returned record keeps every non-plan field (id, affiliate, purchase, campaign) from
        // the backend response intact.
        val injection = buildString {
            append(payload).append('=').append(payload).append("||{};")
            append(payload).append(".type=\"").append(PREMIUM_TYPE).append("\";")
            append(payload).append(".trial=false;")
            append(payload).append(".licenseSubType=\"").append(PREMIUM_SUBTYPE).append("\";")
            append(payload).append(".maxDevices=").append(UNLIMITED_LIMIT).append(';')
            append(payload).append(".maxProfiles=").append(UNLIMITED_LIMIT).append(';')
            append(payload).append(".endDate=\"").append(FAR_FUTURE_DATE).append("\";")
            append(payload).append(".autorenewal=false;")
            append(payload).append(".conversionElementsVisibility=false;")
            append(payload).append(".isEligibleForManualTrial=false;")
        }

        val patched = input.substring(0, bodyStart + 1) +
            injection +
            input.substring(bodyStart + 1)

        // Guard against a no-op replacement (e.g. accidentally matched wrong function).
        if (patched == input ||
            patched.substring(0, bodyStart + 1 + injection.length) !=
            input.substring(0, bodyStart + 1) + injection
        ) {
            throw PatchException("Qustodio license parser injection did not apply.")
        }

        return patched
    }

    private fun patchFeaturesResponse(input: String): String {
        val matches = FEATURE_MAP_PATTERN.findAll(input).toList()
        if (matches.size != 1) {
            throw PatchException(
                "Qustodio features mapper not found/ambiguous: expected one `features.map(... fromPayload(...))` " +
                    "callback, found ${matches.size}.",
            )
        }
        val match = matches.single()
        val payload = match.groupValues[1]
        val callback = match.value
        val bodyMarker = "){"
        val bodyAt = callback.indexOf(bodyMarker)
        if (bodyAt < 0) {
            throw PatchException("Qustodio features mapper callback has no body: `$callback`.")
        }

        // Upgrade-only features become available locally; `not_available` stays untouched because it
        // means the feature does not exist for this build/platform.
        val injection =
            "if($payload.status===\"requires_upgrade\")$payload.status=\"available\";"
        val replacement = callback.substring(0, bodyAt + bodyMarker.length) +
            injection +
            callback.substring(bodyAt + bodyMarker.length)

        return input.substring(0, match.range.first) +
            replacement +
            input.substring(match.range.last + 1)
    }

    private fun String.singleIndexOf(needle: String): Int {
        var found = -1
        var from = 0
        while (true) {
            val at = indexOf(needle, from)
            if (at < 0) break
            if (found >= 0) {
                throw PatchException(
                    "Qustodio web bundle is ambiguous: `$needle` occurs more than once " +
                        "(offsets $found and $at).",
                )
            }
            found = at
            from = at + 1
        }
        if (found < 0) {
            throw PatchException(
                "Qustodio web bundle no longer matches this version: `$needle` is missing.",
            )
        }
        return found
    }
}
