package dev.rea.morphe.patches.common

import java.io.InputStream

internal const val STORE_PACKAGE_NAME = "com.skhy.store"
internal const val STORE_VERSION_NAME = "1.26.0"
internal const val STORE_REGISTRATION_ID = "store-pinned-1.26.0"
internal const val STORE_SIGNER_POLICY_ID = "store-release-signer"
internal const val STORE_SPEC_RESOURCE = "store/v1_26_0.json"
internal val STORE_SPEC_MODE = SpecMode.PINNED

private const val STORE_SPEC_NAME = "Store"

internal data class StoreSpec(
    val schemaVersion: Int,
    override val packageName: String,
    override val versionName: String,
    override val targetDex: String,
    val defaultCertificateSha1: String,
    override val dexTargets: List<PinnedDexTarget>,
    override val nativePatches: List<NativeLibrarySpec>,
    override val expectedDexSites: Int,
    override val expectedNativeSites: Int,
) : PinnedWorkflowSpec

internal object StoreSpecLoader {
    const val SCHEMA_VERSION = 1

    fun load(stream: InputStream): StoreSpec {
        val json = parseJsonSpecObject(stream, STORE_SPEC_NAME)
        val schemaVersion = json.requireInt("schemaVersion", STORE_SPEC_NAME)
        require(schemaVersion == SCHEMA_VERSION) {
            "Unsupported Store spec schemaVersion $schemaVersion (expected $SCHEMA_VERSION)"
        }
        val counts = json.requireObject("counts", STORE_SPEC_NAME)
        return StoreSpec(
            schemaVersion = schemaVersion,
            packageName = json.requireString("packageName", STORE_SPEC_NAME),
            versionName = json.requireString("versionName", STORE_SPEC_NAME),
            targetDex = json.requireString("targetDex", STORE_SPEC_NAME),
            defaultCertificateSha1 = json.requireString("defaultCertificateSha1", STORE_SPEC_NAME),
            dexTargets = json.requireArray("dexTargets", STORE_SPEC_NAME).mapIndexed { index, element ->
                parseLegacyDexTarget(element.requireObject("dexTargets[$index]"), STORE_SPEC_NAME, true)
            },
            nativePatches = json.requireArray("nativePatches", STORE_SPEC_NAME).mapIndexed { index, element ->
                parseNativeLibrary(element.requireObject("nativePatches[$index]"))
            },
            expectedDexSites = counts.requireInt("dexSites", STORE_SPEC_NAME),
            expectedNativeSites = counts.requireInt("nativeSites", STORE_SPEC_NAME),
        )
    }

    private fun parseNativeLibrary(json: JsonObject): NativeLibrarySpec = NativeLibrarySpec(
        entry = json.requireString("entry", STORE_SPEC_NAME),
        sites = json.requireArray("sites", STORE_SPEC_NAME).mapIndexed { index, element ->
            val site = element.requireObject("sites[$index]")
            ElfSiteSpec(
                symbol = site.requireString("symbol", STORE_SPEC_NAME),
                offset = site.requireLong("offset", STORE_SPEC_NAME),
                originalHex = site.requireString("originalHex", STORE_SPEC_NAME),
                replacementHex = site.requireString("replacementHex", STORE_SPEC_NAME),
            )
        },
    )
}

internal object StoreWorkflow {
    fun registration(spec: StoreSpec, mode: SpecMode = STORE_SPEC_MODE): SpecRegistration<StoreSpec> {
        require(spec.packageName == STORE_PACKAGE_NAME && spec.versionName == STORE_VERSION_NAME) {
            "Store spec targets ${spec.packageName} ${spec.versionName}, " +
                "but this patch targets $STORE_PACKAGE_NAME $STORE_VERSION_NAME"
        }
        return SpecRegistration(
            id = STORE_REGISTRATION_ID,
            packageName = STORE_PACKAGE_NAME,
            signerPolicyId = STORE_SIGNER_POLICY_ID,
            mode = mode,
            knownVersions = setOf(spec.versionName),
            payload = spec,
        )
    }

    fun jobs(spec: StoreSpec, certificateSha1: String): List<PatchJobSpec> =
        PinnedWorkflow.jobs(spec, certificateSha1)

    fun plan(
        spec: StoreSpec,
        inputs: Map<String, ByteArray>,
        certificateSha1: String,
        budget: AdmissionBudget,
        host: HostCapabilities,
    ): StagedPatch = PinnedWorkflow.plan(spec, inputs, certificateSha1, budget, host)
}

internal fun selectStoreSpec(
    spec: StoreSpec,
    packageName: String,
    versionName: String,
    allowUnverifiedVersion: Boolean,
    mode: SpecMode = STORE_SPEC_MODE,
): SpecSelection<StoreSpec> {
    val registration = StoreWorkflow.registration(spec, mode)
    val selection = SpecRegistry(listOf(registration)).select(
        packageName = packageName,
        signerPolicyId = STORE_SIGNER_POLICY_ID,
        versionName = versionName,
        allowUnverifiedVersion = allowUnverifiedVersion,
    )
    val validStatus = when (mode) {
        SpecMode.PINNED -> selection.status == SelectionStatus.KNOWN_PINNED
        SpecMode.PORTABLE -> selection.status == SelectionStatus.KNOWN_PORTABLE ||
            selection.status == SelectionStatus.UNVERIFIED_PORTABLE
    }
    if (!validStatus || selection.registration.payload !== spec) {
        failDiagnostic(ValidationPhase.SELECTION, DiagnosticCode.SELECTION_NONE, detail = "no matching spec")
    }
    return selection
}
