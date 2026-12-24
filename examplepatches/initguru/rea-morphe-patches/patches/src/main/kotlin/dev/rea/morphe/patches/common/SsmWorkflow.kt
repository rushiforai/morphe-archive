package dev.rea.morphe.patches.common

internal object SsmWorkflow {
    private val CERTIFICATE_SHA1 = Regex("[0-9a-f]{40}")

    fun registration(spec: SsmSpec, mode: SpecMode = SSM_SPEC_MODE): SpecRegistration<SsmSpec> {
        require(spec.packageName == SSM_PACKAGE_NAME && spec.versionName == SSM_VERSION_NAME) {
            "SSM spec targets ${spec.packageName} ${spec.versionName}, " +
                "but this patch targets $SSM_PACKAGE_NAME $SSM_VERSION_NAME"
        }
        return SpecRegistration(
            id = SSM_REGISTRATION_ID,
            packageName = SSM_PACKAGE_NAME,
            signerPolicyId = SSM_SIGNER_POLICY_ID,
            mode = mode,
            knownVersions = setOf(spec.versionName),
            payload = spec,
        )
    }

    /**
     * Validates the spec's declared site counts, input/output ownership, and deletion rules.
     * Hosts call this before reading inputs so malformed specs fail without acquisition.
     */
    fun validateSpec(spec: SsmSpec) {
        val dexSites = spec.dexTargets.sumOf { it.sites.size } + 1
        require(dexSites == spec.expectedDexSites) {
            "SSM spec expected ${spec.expectedDexSites} DEX sites, found $dexSites"
        }
        val nativeSites = spec.nativePatches.sumOf { it.sites.size }
        require(nativeSites == spec.expectedNativeSites) {
            "SSM spec expected ${spec.expectedNativeSites} native sites, found $nativeSites"
        }
        require(spec.dbDat.innerDexNames.isNotEmpty() &&
            spec.dbDat.innerDexNames.size == spec.dbDat.innerDexNames.toSet().size
        ) { "SSM spec innerDexNames must be unique and non-empty" }
        for (name in spec.dbDat.innerDexNames) require(name.isRootEntryName()) {
            "unsafe SSM inner DEX entry name"
        }
        require(spec.targetDex in spec.dbDat.innerDexNames) {
            "SSM target DEX ${spec.targetDex} is not in the unpacked inner DEX set"
        }
        require(spec.addonDex.resource.isNotBlank()) { "SSM addon DEX resource is blank" }
        require(spec.addonDex.outputName.isRootEntryName()) { "unsafe SSM addon DEX entry name" }
        require(spec.addonDex.outputName !in spec.dbDat.innerDexNames) {
            "SSM addon DEX output collides with an inner DEX: ${spec.addonDex.outputName}"
        }
        require(spec.dbDat.entry.isSafeEntryName()) { "unsafe SSM db.dat entry name" }
        require(spec.dbDat.packerLibrary.isSafeEntryName()) { "unsafe SSM packer library entry name" }
        require(spec.dbDat.entry !in spec.deletedEntries) { "SSM spec deletes its db.dat input" }
        require(spec.dbDat.packerLibrary in spec.deletedEntries) {
            "SSM spec does not delete the packer library ${spec.dbDat.packerLibrary}"
        }
        require(spec.deletedEntries.size == spec.deletedEntries.toSet().size) {
            "SSM spec contains duplicate deleted entries"
        }
        for (entry in spec.deletedEntries) require(entry.isSafeEntryName()) {
            "unsafe SSM deleted entry name"
        }
        val nativeEntries = HashSet<String>()
        for (library in spec.nativePatches) {
            require(library.entry.isSafeEntryName()) { "unsafe SSM native entry name" }
            require(nativeEntries.add(library.entry)) {
                "SSM spec contains duplicate native library entry ${library.entry}"
            }
            require(library.entry !in spec.deletedEntries) {
                "SSM spec patches and deletes ${library.entry}"
            }
            require(library.entry != spec.dbDat.entry && library.entry != spec.dbDat.packerLibrary &&
                library.entry !in spec.dbDat.innerDexNames && library.entry != spec.addonDex.outputName
            ) { "SSM native library entry collides with another artifact: ${library.entry}" }
        }
        val protected = protectedEntries(spec)
        for (entry in spec.deletedEntries) {
            require(entry !in protected) { "SSM spec deletes required entry $entry" }
        }
    }

    fun protectedEntries(spec: SsmSpec): Set<String> = buildSet {
        add(SSM_MANIFEST_PATH)
        add(SSM_RESOURCES_ARSC_PATH)
        add(spec.dbDat.entry)
        addAll(spec.dbDat.innerDexNames)
        add(spec.addonDex.outputName)
        for (library in spec.nativePatches) add(library.entry)
    }

    fun transactionInputs(spec: SsmSpec): Set<String> =
        linkedSetOf(spec.targetDex).apply { spec.nativePatches.forEach { add(it.entry) } }

    fun unpackInnerDex(
        dbDat: ByteArray,
        packerLibrary: ByteArray,
        spec: DbDatSpec,
        maxTotalBytes: Long = Long.MAX_VALUE,
    ): Map<String, ByteArray> {
        val innerDex = DbDatUnpacker.unpackInnerDex(dbDat, packerLibrary, spec, maxTotalBytes)
        innerDex.forEach { (name, bytes) ->
            require(DexPatcher.isValid(bytes)) { "$name: invalid inner DEX checksums" }
        }
        return innerDex
    }

    fun validateAddonDex(spec: SsmSpec, innerDex: Map<String, ByteArray>, addonDex: ByteArray) {
        require(DexPatcher.isValid(addonDex)) {
            "${spec.addonDex.outputName}: invalid addon DEX checksums"
        }
        require(spec.addonDex.outputName !in innerDex) {
            "SSM addon DEX output collides with an inner DEX: ${spec.addonDex.outputName}"
        }
    }

    fun jobs(spec: SsmSpec, certificateSha1: String?): List<PatchJobSpec> {
        validateSpec(spec)
        if (certificateSha1 != null) {
            require(CERTIFICATE_SHA1.matches(certificateSha1)) { "invalid certificate SHA-1 binding" }
        }
        val jobs = ArrayList<PatchJobSpec>()
        jobs += DexPatchJob(spec.targetDex, spec.dexTargets, spec.certificateReference, certificateSha1)
        for (library in spec.nativePatches) jobs += ElfPatchJob(library.entry, library.sites)
        return jobs
    }

    fun plan(
        spec: SsmSpec,
        inputs: Map<String, ByteArray>,
        certificateSha1: String?,
        budget: AdmissionBudget,
        host: HostCapabilities,
    ): StagedPatch {
        val jobs = jobs(spec, certificateSha1)
        require(inputs.keys == transactionInputs(spec)) { "SSM workflow inputs mismatch" }
        return PatchTransaction.plan(inputs, jobs, budget, host)
    }

    private fun String.isRootEntryName(): Boolean =
        isSafeEntryName() && '/' !in this

    private fun String.isSafeEntryName(): Boolean =
        isNotBlank() && !startsWith('/') && !endsWith('/') && '\\' !in this && ':' !in this &&
            none(Char::isISOControl) && split('/').all { it.isNotEmpty() && it != "." && it != ".." }
}

internal fun selectSsmSpec(
    spec: SsmSpec,
    packageName: String,
    versionName: String,
    allowUnverifiedVersion: Boolean,
    mode: SpecMode = SSM_SPEC_MODE,
): SpecSelection<SsmSpec> {
    val registration = SsmWorkflow.registration(spec, mode)
    val selection = SpecRegistry(listOf(registration)).select(
        packageName = packageName,
        signerPolicyId = SSM_SIGNER_POLICY_ID,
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
