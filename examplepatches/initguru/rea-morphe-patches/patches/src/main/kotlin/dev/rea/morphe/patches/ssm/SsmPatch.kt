package dev.rea.morphe.patches.ssm

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import dev.rea.morphe.patches.common.DiagnosticCode
import dev.rea.morphe.patches.common.MorpheHost
import dev.rea.morphe.patches.common.SSM_MANIFEST_PATH
import dev.rea.morphe.patches.common.SSM_PACKAGE_NAME
import dev.rea.morphe.patches.common.SSM_RESOURCES_ARSC_PATH
import dev.rea.morphe.patches.common.SSM_SIGNER_POLICY_ID
import dev.rea.morphe.patches.common.SSM_SPEC_MODE
import dev.rea.morphe.patches.common.SSM_SPEC_RESOURCE
import dev.rea.morphe.patches.common.SSM_VERSION_NAME
import dev.rea.morphe.patches.common.SsmSpec
import dev.rea.morphe.patches.common.SsmSpecLoader
import dev.rea.morphe.patches.common.SsmWorkflow
import dev.rea.morphe.patches.common.ValidationPhase
import dev.rea.morphe.patches.common.compatibilityTargets
import dev.rea.morphe.patches.common.currentSigningCertificateSha1
import dev.rea.morphe.patches.common.failDiagnostic
import dev.rea.morphe.patches.common.selectSsmSpec
import java.io.File
import java.io.InputStream

private val SSM_COMPATIBILITY = Compatibility(
    packageName = SSM_PACKAGE_NAME,
    name = "SSM",
    apkFileType = ApkFileType.APK,
    targets = compatibilityTargets(SSM_SPEC_MODE, setOf(SSM_VERSION_NAME)),
)

val ssmPatch = patch(
    name = "SSM Patch",
    description = "Removes SSM packer restrictions and patches its policy, native, and manifest checks for direct boot.",
    default = true,
) {
    compatibleWith(SSM_COMPATIBILITY)

    val bumpVersionCodeOption = booleanOption(
        key = "bumpVersionCode",
        default = true,
        title = "Bump versionCode for in-place updates",
        description = "Set android:versionCode to 9102648 (keeping versionName 5.5.14.2648 unchanged) " +
            "so non-root Android installers overwrite cleanly.",
    )

    val allowUnverifiedVersionOption = booleanOption(
        key = "allowUnverifiedVersion",
        default = false,
        title = "Allow unverified app versions",
        description = "When this patch bundle registers a portable spec for SSM, allow applying it to versions not " +
            "listed as tested. Requires a complete preflight and leaves the host publication guarantee unchanged.",
    )

    execute {
        val spec = openBundledResource(SSM_SPEC_RESOURCE).use { SsmSpecLoader.load(it) }
        val selection = selectSsmSpec(
            spec = spec,
            packageName = packageMetadata.packageName,
            versionName = packageMetadata.versionName,
            allowUnverifiedVersion = allowUnverifiedVersionOption.value == true,
        )
        // Current bundles select PINNED. If a portable registration is bundled later, its portable
        // targets reach PatchTransaction.plan without host-verified authorization and fail closed
        // with TRUST_REQUIRED before any resource write.
        applySsmSpec(selection.registration.payload, bumpVersionCodeOption.value != false)
    }
}

private fun applySsmSpec(spec: SsmSpec, bumpVersionCode: Boolean) {
    SsmWorkflow.validateSpec(spec)

    val budget = MorpheHost.admissionBudget
    val dbFile = resourceFile(spec.dbDat.entry)
    val packerFile = resourceFile(spec.dbDat.packerLibrary)
    val dbLength = dbFile.length()
    val packerLength = packerFile.length()
    if (dbLength < 0L || packerLength < 0L || dbLength > Long.MAX_VALUE - packerLength) {
        failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED, detail = "input bytes")
    }
    MorpheHost.checkShellTotals(dbLength + packerLength, 0L, budget)

    var used = 0L
    val dbDatBytes = MorpheHost.readBounded(dbFile, budget.maxInputBytes - used, spec.dbDat.entry)
    used += dbDatBytes.size.toLong()
    val packerLibraryBytes = MorpheHost.readBounded(
        packerFile,
        budget.maxInputBytes - used,
        spec.dbDat.packerLibrary,
    )
    used += packerLibraryBytes.size.toLong()

    val innerDex = SsmWorkflow.unpackInnerDex(
        dbDatBytes,
        packerLibraryBytes,
        spec.dbDat,
        budget.maxStagedBytes,
    )

    val addonDex = openBundledResource(spec.addonDex.resource).use {
        MorpheHost.readBounded(it, budget.maxInputBytes - used, spec.addonDex.resource)
    }
    used += addonDex.size.toLong()
    SsmWorkflow.validateAddonDex(spec, innerDex, addonDex)

    val innerTotal = innerDex.values.sumOf { it.size.toLong() }
    if (addonDex.size.toLong() > Long.MAX_VALUE - innerTotal) {
        failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED, detail = "staged bytes")
    }
    val outputBeforeNative = innerTotal + addonDex.size.toLong()
    MorpheHost.checkShellTotals(used, outputBeforeNative, budget)

    val certificateSha1 = currentSigningCertificateSha1()
    val nativeFiles = LinkedHashMap<String, File>()
    for (library in spec.nativePatches) {
        nativeFiles[library.entry] = resourceFile(library.entry)
    }

    val sortedNativeFiles = nativeFiles.entries.sortedBy { it.key }
    var declaredNative = 0L
    for ((_, file) in sortedNativeFiles) {
        val length = file.length()
        if (length < 0L || declaredNative > Long.MAX_VALUE - length) {
            failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED, detail = "input bytes")
        }
        declaredNative += length
    }
    if (used > Long.MAX_VALUE - declaredNative || outputBeforeNative > Long.MAX_VALUE - declaredNative) {
        failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED, detail = "input bytes")
    }
    MorpheHost.checkShellTotals(used + declaredNative, outputBeforeNative + declaredNative, budget)

    val nativeInputs = LinkedHashMap<String, ByteArray>()
    for ((entry, file) in sortedNativeFiles) {
        val bytes = MorpheHost.readBounded(file, budget.maxInputBytes - used, entry)
        used += bytes.size.toLong()
        nativeInputs[entry] = bytes
    }

    val inputs = buildMap {
        put(spec.targetDex, innerDex.getValue(spec.targetDex))
        for ((entry, bytes) in nativeInputs) put(entry, bytes)
    }
    val targetDexSize = innerDex.getValue(spec.targetDex).size.toLong()
    val nativeInputTotal = nativeInputs.values.sumOf { it.size.toLong() }
    val shellResident = (innerTotal - targetDexSize) + addonDex.size.toLong() +
        dbDatBytes.size.toLong() + packerLibraryBytes.size.toLong()
    val transactionInput = targetDexSize + nativeInputTotal
    // In-place DEX and ELF writes preserve artifact length, so transaction output equals input.
    MorpheHost.checkCombinedWorkBudget(
        shellResidentBytes = shellResident,
        transactionInputBytes = transactionInput,
        transactionOutputBytes = transactionInput,
        budget = budget,
    )

    val staged = SsmWorkflow.plan(
        spec = spec,
        inputs = inputs,
        certificateSha1 = certificateSha1,
        budget = budget,
        host = MorpheHost.capabilities,
    )
    writeApkEntry(spec.targetDex, staged.bytes(spec.targetDex)!!)
    for ((name, bytes) in innerDex) {
        if (name != spec.targetDex) writeApkEntry(name, bytes)
    }
    writeApkEntry(spec.addonDex.outputName, addonDex)
    for ((entry, file) in nativeFiles) {
        file.writeBytes(staged.bytes(entry)!!)
    }

    val protectedEntries = SsmWorkflow.protectedEntries(spec)
    for (entry in spec.deletedEntries) {
        require(entry !in protectedEntries) { "SSM spec deletes required entry $entry" }
        deleteResource(entry)
    }

    patchManifest(spec, bumpVersionCode)
}

private fun writeApkEntry(name: String, bytes: ByteArray) {
    require(name.isNotBlank() && '/' !in name && '\\' !in name && name != "." && name != "..") {
        "Refusing unsafe APK entry name: $name"
    }
    resourceFile(name, copy = false).writeBytes(bytes)
}

private fun patchManifest(spec: SsmSpec, bumpVersionCode: Boolean) {
    val manifestSpec = spec.manifest
    resourceXml(SSM_MANIFEST_PATH).use { xml ->
        val root = xml.root
        require(root.tag == "manifest") { "Unexpected manifest root element: ${root.tag}" }
        require(root.attribute("package") == spec.packageName) {
            "Unexpected manifest package: ${root.attribute("package")}"
        }
        require(root.attribute("android:versionName") == spec.versionName) {
            "Unexpected manifest versionName: ${root.attribute("android:versionName")}"
        }

        // The packer adds literal no-namespace "android:name" decoys. Some elements also have a
        // real framework android:name, so the leading colon targets only the no-namespace attribute.
        for (element in xml.elements()) {
            while (element.attribute(manifestSpec.decoyLookupKey) != null) {
                element.removeAttribute(manifestSpec.decoyLookupKey)
            }
            require(element.attribute(manifestSpec.decoyLookupKey) == null) {
                "Failed to strip decoy ${manifestSpec.decoyAttributeName} from <${element.tag}>"
            }
        }

        val applications = root.children("application")
        require(applications.size == 1) {
            "Expected one <application> element, found ${applications.size}"
        }
        val application = applications.single()
        require(application.attribute("android:name") == manifestSpec.applicationClassFrom) {
            "Unexpected application class: ${application.attribute("android:name")}"
        }
        application.setAttribute("android:name", manifestSpec.applicationClassTo)

        val removedPermissions = HashSet<String>()
        for (element in xml.elements("uses-permission").toList()) {
            val name = element.attribute("android:name") ?: continue
            if (name in manifestSpec.removedPermissions) {
                element.remove()
                removedPermissions += name
            }
        }
        require(removedPermissions == manifestSpec.removedPermissions) {
            "Manifest permission removals did not match the spec"
        }

        val removedServices = HashSet<String>()
        for (element in xml.elements("service").toList()) {
            val name = element.attribute("android:name") ?: continue
            if (name in manifestSpec.removedServices) {
                element.remove()
                removedServices += name
            }
        }
        require(removedServices == manifestSpec.removedServices) {
            "Manifest service removals did not match the spec"
        }

        root.setAttribute("android:compileSdkVersion", manifestSpec.compileSdkVersion.toString())
        root.setAttribute("android:compileSdkVersionCodename", manifestSpec.compileSdkVersionCodename)
        root.setAttribute("platformBuildVersionCode", manifestSpec.platformBuildVersionCode.toString())
        root.setAttribute("platformBuildVersionName", manifestSpec.platformBuildVersionName.toString())

        val usesSdk = root.children("uses-sdk")
        require(usesSdk.size == 1) { "Expected one <uses-sdk> element, found ${usesSdk.size}" }
        usesSdk.single().setAttribute("android:targetSdkVersion", manifestSpec.targetSdkVersion.toString())

        if (bumpVersionCode) {
            root.setAttribute("android:versionCode", manifestSpec.inPlaceVersionCode.toString())
        }

        for (element in xml.elements()) {
            for (attributeName in element.attributeNames) {
                val value = element.attribute(attributeName) ?: continue
                require(value !in manifestSpec.scrubStrings) {
                    "Manifest still references scrubbed string: $value"
                }
            }
        }
        require(application.attribute("android:name") == manifestSpec.applicationClassTo) {
            "Application class patch did not stick"
        }
        if (bumpVersionCode) {
            require(root.attribute("android:versionCode") == manifestSpec.inPlaceVersionCode.toString()) {
                "versionCode bump did not stick"
            }
        }
    }
}

private fun openBundledResource(path: String): InputStream {
    val normalized = path.removePrefix("/")
    return SsmSpecLoader::class.java.classLoader?.getResourceAsStream(normalized)
        ?: throw IllegalStateException("Bundled SSM resource not found: $normalized")
}
