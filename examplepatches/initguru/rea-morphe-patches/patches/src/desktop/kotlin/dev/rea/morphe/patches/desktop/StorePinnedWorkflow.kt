package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.AuthorizedSnapshot
import dev.rea.morphe.patches.common.SSM_PACKAGE_NAME
import dev.rea.morphe.patches.common.SSM_REGISTRATION_ID
import dev.rea.morphe.patches.common.STORE_PACKAGE_NAME
import dev.rea.morphe.patches.common.STORE_REGISTRATION_ID
import dev.rea.morphe.patches.common.STORE_SIGNER_POLICY_ID
import dev.rea.morphe.patches.common.STORE_SPEC_RESOURCE
import dev.rea.morphe.patches.common.STORE_VERSION_NAME
import dev.rea.morphe.patches.common.StoreSpecLoader
import dev.rea.morphe.patches.common.StoreWorkflow

internal object StorePinnedWorkflow : PinnedPatchWorkflow {
    override val policyId = STORE_SIGNER_POLICY_ID
    override val packageName = STORE_PACKAGE_NAME
    override val versionName = STORE_VERSION_NAME

    override fun prepare(source: AuthorizedSnapshot, outputCertificateSha1: String, bumpVersionCode: Boolean):
        PinnedWork {
        val stream = checkNotNull(StoreSpecLoader::class.java.classLoader?.getResourceAsStream(STORE_SPEC_RESOURCE)) {
            "bundled Store spec is missing"
        }
        val spec = stream.use { StoreSpecLoader.load(it) }
        require(spec.packageName == packageName && spec.versionName == versionName) {
            "bundled Store spec identity mismatch"
        }
        return PinnedWork(StoreWorkflow.jobs(spec, outputCertificateSha1), emptyList(), manifestEdit = null)
    }
}

internal object BundledWorkflows {
    val storePinned: PinnedPatchWorkflow get() = StorePinnedWorkflow
    val ssmPinned: PinnedPatchWorkflow get() = SsmPinnedWorkflow

    fun resolveExplicit(id: String): PinnedPatchWorkflow? = when (id) {
        STORE_REGISTRATION_ID -> storePinned
        SSM_REGISTRATION_ID -> ssmPinned
        else -> null
    }

    fun defaultFor(packageName: String): PinnedPatchWorkflow? = when (packageName) {
        STORE_PACKAGE_NAME -> storePinned
        SSM_PACKAGE_NAME -> ssmPinned
        else -> null
    }
}
