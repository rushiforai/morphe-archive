package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.LocatorSpecV2
import dev.rea.morphe.patches.common.SSM_REGISTRATION_ID
import dev.rea.morphe.patches.common.STORE_REGISTRATION_ID
import dev.rea.morphe.patches.common.SpecMode
import dev.rea.morphe.patches.common.SpecRegistration
import dev.rea.morphe.patches.common.decodeLocatorV2
import dev.rea.morphe.patches.common.parseJsonSpecObject

/**
 * Resolves a CLI `--spec-id` to one of the bundled portable locator registrations.
 *
 * Pinned registrations are intentionally not registered here; `stage` is portable-only.
 */
internal object PortableSpecs {
    const val STORE_NATIVE_V2_ID = "store-portable-native-v2"
    private const val STORE_NATIVE_V2_RESOURCE = "portable/store_native_v2_1_26_0.json"

    private val bundled = mapOf(
        STORE_NATIVE_V2_ID to STORE_NATIVE_V2_RESOURCE,
    )
    private val pinnedRegistrationIds = setOf(
        SSM_REGISTRATION_ID,
        STORE_REGISTRATION_ID,
    )

    sealed interface Resolution {
        data class Portable(val registration: SpecRegistration<LocatorSpecV2>) : Resolution
        data object Pinned : Resolution
        data object Unknown : Resolution
    }

    fun isPinned(id: String): Boolean = id in pinnedRegistrationIds

    fun resolve(specId: String): Resolution {
        if (isPinned(specId)) return Resolution.Pinned
        val resource = bundled[specId] ?: return Resolution.Unknown
        val stream = checkNotNull(PortableSpecs::class.java.classLoader.getResourceAsStream(resource)) {
            "bundled portable spec is missing"
        }
        val spec = stream.use { decodeLocatorV2(parseJsonSpecObject(it, resource), resource) }
        require(spec.mode == SpecMode.PORTABLE) { "bundled spec is not portable" }
        return Resolution.Portable(
            SpecRegistration(
                id = specId,
                packageName = spec.packageName,
                signerPolicyId = spec.signerPolicyId,
                mode = spec.mode,
                knownVersions = spec.knownVersions,
                payload = spec,
            ),
        )
    }
}
