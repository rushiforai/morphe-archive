package dev.rea.morphe.patches.common

import java.io.InputStream

internal const val SSM_PACKAGE_NAME = "com.sktelecom.ssm"
internal const val SSM_VERSION_NAME = "5.5.14.2648"
internal const val SSM_REGISTRATION_ID = "ssm-pinned-5.5.14.2648"
internal const val SSM_SIGNER_POLICY_ID = "ssm-release-signer"
internal const val SSM_SPEC_RESOURCE = "ssm/v5_5_14_2648.json"
internal const val SSM_MANIFEST_PATH = "AndroidManifest.xml"
internal const val SSM_RESOURCES_ARSC_PATH = "resources.arsc"
internal val SSM_SPEC_MODE = SpecMode.PINNED

private const val SSM_SPEC_NAME = "SSM"

internal data class SsmSpec(
    val schemaVersion: Int,
    val packageName: String,
    val versionName: String,
    val dbDat: DbDatSpec,
    val targetDex: String,
    val dexTargets: List<PinnedDexTarget>,
    val certificateReference: DexCertificateReferenceSpec,
    val addonDex: AddonDexSpec,
    val nativePatches: List<NativeLibrarySpec>,
    val manifest: ManifestSpec,
    val deletedEntries: List<String>,
    val expectedDexSites: Int,
    val expectedNativeSites: Int,
)

internal data class AddonDexSpec(
    val resource: String,
    val outputName: String,
)

internal data class ManifestSpec(
    val applicationClassFrom: String,
    val applicationClassTo: String,
    val decoyAttributeName: String,
    val decoyLookupKey: String,
    val removedPermissions: Set<String>,
    val removedServices: Set<String>,
    val scrubStrings: Set<String>,
    val compileSdkVersion: Int,
    val compileSdkVersionCodename: String,
    val platformBuildVersionCode: Int,
    val platformBuildVersionName: Int,
    val targetSdkVersion: Int,
    val inPlaceVersionCode: Int,
)

internal object SsmSpecLoader {
    const val SCHEMA_VERSION = 1

    fun load(stream: InputStream): SsmSpec {
        val json = parseJsonSpecObject(stream, SSM_SPEC_NAME)
        val schemaVersion = json.requireInt("schemaVersion", SSM_SPEC_NAME)
        require(schemaVersion == SCHEMA_VERSION) {
            "Unsupported SSM spec schemaVersion $schemaVersion (expected $SCHEMA_VERSION)"
        }
        val db = json.requireObject("db", SSM_SPEC_NAME)
        val dexPatches = json.requireObject("dexPatches", SSM_SPEC_NAME)
        val addonDex = json.requireObject("addonDex", SSM_SPEC_NAME)
        val counts = json.requireObject("counts", SSM_SPEC_NAME)
        return SsmSpec(
            schemaVersion = schemaVersion,
            packageName = json.requireString("packageName", SSM_SPEC_NAME),
            versionName = json.requireString("versionName", SSM_SPEC_NAME),
            dbDat = parseDbDat(db),
            targetDex = dexPatches.requireString("targetDex", SSM_SPEC_NAME),
            dexTargets = dexPatches.requireArray("targets", SSM_SPEC_NAME).mapIndexed { index, element ->
                parseLegacyDexTarget(element.requireObject("dexPatches.targets[$index]"), SSM_SPEC_NAME, false)
            },
            certificateReference = parseCertificateReference(
                dexPatches.requireObject("certificateReference", SSM_SPEC_NAME)
            ),
            addonDex = AddonDexSpec(
                resource = addonDex.requireString("resource", SSM_SPEC_NAME),
                outputName = addonDex.requireString("outputName", SSM_SPEC_NAME),
            ),
            nativePatches = json.requireArray("nativePatches", SSM_SPEC_NAME).mapIndexed { index, element ->
                parseNativeLibrary(element.requireObject("nativePatches[$index]"))
            },
            manifest = parseManifest(json.requireObject("manifest", SSM_SPEC_NAME)),
            deletedEntries = json.requireArray("deletedEntries", SSM_SPEC_NAME).mapIndexed { index, element ->
                element.requireString("deletedEntries[$index]")
            }.also { entries ->
                require(entries.size == entries.toSet().size) {
                    "deletedEntries contains duplicate paths"
                }
            },
            expectedDexSites = counts.requireInt("dexSites", SSM_SPEC_NAME),
            expectedNativeSites = counts.requireInt("nativeSites", SSM_SPEC_NAME),
        )
    }

    private fun parseDbDat(json: JsonObject): DbDatSpec = DbDatSpec(
        entry = json.requireString("entry", SSM_SPEC_NAME),
        packerLibrary = json.requireString("packerLibrary", SSM_SPEC_NAME),
        blowfishOffset = json.requireInt("blowfishOffset", SSM_SPEC_NAME),
        blowfishLength = json.requireInt("blowfishLength", SSM_SPEC_NAME),
        blockHeaderSize = json.requireInt("blockHeaderSize", SSM_SPEC_NAME),
        hmacAlgorithm = json.requireString("hmacAlgorithm", SSM_SPEC_NAME),
        maskHex = json.requireString("maskHex", SSM_SPEC_NAME),
        keySeedHex = json.requireString("keySeedHex", SSM_SPEC_NAME),
        hmacMessageHex = json.requireString("hmacMessageHex", SSM_SPEC_NAME),
        innerDexNames = json.requireArray("innerDexNames", SSM_SPEC_NAME).mapIndexed { index, element ->
            element.requireString("db.innerDexNames[$index]")
        },
    )

    private fun parseCertificateReference(json: JsonObject): DexCertificateReferenceSpec =
        DexCertificateReferenceSpec(
            targetId = json.requireString("targetId", SSM_SPEC_NAME),
            relativeOffset = json.requireInt("relativeOffset", SSM_SPEC_NAME),
            originalHex = json.requireString("originalHex", SSM_SPEC_NAME),
            shortOpcodeHex = json.requireString("shortOpcodeHex", SSM_SPEC_NAME),
            longOpcodeHex = json.requireString("longOpcodeHex", SSM_SPEC_NAME),
            defaultCertificateSha1 = json.requireString("defaultCertificateSha1", SSM_SPEC_NAME),
        )

    private fun parseNativeLibrary(json: JsonObject): NativeLibrarySpec = NativeLibrarySpec(
        entry = json.requireString("entry", SSM_SPEC_NAME),
        sites = json.requireArray("sites", SSM_SPEC_NAME).mapIndexed { index, element ->
            val site = element.requireObject("sites[$index]")
            ElfSiteSpec(
                symbol = site.requireString("symbol", SSM_SPEC_NAME),
                offset = site.requireLong("offset", SSM_SPEC_NAME),
                originalHex = site.requireString("originalHex", SSM_SPEC_NAME),
                replacementHex = site.requireString("replacementHex", SSM_SPEC_NAME),
            )
        },
    )

    private fun parseManifest(json: JsonObject): ManifestSpec {
        val applicationClass = json.requireObject("applicationClassName", SSM_SPEC_NAME)
        val decoyAttribute = json.requireObject("decoyAttribute", SSM_SPEC_NAME)
        val decoyName = decoyAttribute.requireString("name", SSM_SPEC_NAME)
        val decoyLookupKey = decoyAttribute.requireString("lookupKey", SSM_SPEC_NAME)
        require(decoyLookupKey == ":$decoyName") {
            "manifest.decoyAttribute.lookupKey must address the no-namespace attribute"
        }
        return ManifestSpec(
            applicationClassFrom = applicationClass.requireString("from", SSM_SPEC_NAME),
            applicationClassTo = applicationClass.requireString("to", SSM_SPEC_NAME),
            decoyAttributeName = decoyName,
            decoyLookupKey = decoyLookupKey,
            removedPermissions = json.requireStringSet("removedPermissions", SSM_SPEC_NAME),
            removedServices = json.requireStringSet("removedServices", SSM_SPEC_NAME),
            scrubStrings = json.requireStringSet("scrubStrings", SSM_SPEC_NAME),
            compileSdkVersion = json.requireInt("compileSdkVersion", SSM_SPEC_NAME),
            compileSdkVersionCodename = json.requireString("compileSdkVersionCodename", SSM_SPEC_NAME),
            platformBuildVersionCode = json.requireInt("platformBuildVersionCode", SSM_SPEC_NAME),
            platformBuildVersionName = json.requireInt("platformBuildVersionName", SSM_SPEC_NAME),
            targetSdkVersion = json.requireInt("targetSdkVersion", SSM_SPEC_NAME),
            inPlaceVersionCode = json.requireInt("inPlaceVersionCode", SSM_SPEC_NAME),
        )
    }
}

internal fun loadBundledSsmSpec(): SsmSpec {
    val stream = SsmSpecLoader::class.java.classLoader?.getResourceAsStream(SSM_SPEC_RESOURCE)
        ?: throw IllegalStateException("Bundled SSM spec not found: $SSM_SPEC_RESOURCE")
    return stream.use { SsmSpecLoader.load(it) }
}
