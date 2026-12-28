package app.polishapps.patches.vulcan.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_VULCAN
import app.polishapps.patches.shared.Constants.VULCAN_26_08_00
import app.polishapps.patches.shared.Constants.VULCAN_26_09_00
import app.polishapps.patches.shared.Constants.VULCAN_26_09_01
import app.polishapps.patches.shared.Constants.VULCAN_26_09_02
import app.polishapps.patches.shared.targetsFor
import app.polishapps.patches.vulcan.DART_FALSE
import app.polishapps.patches.vulcan.DART_TRUE
import app.polishapps.patches.vulcan.ENTER_FRAME
import app.polishapps.patches.vulcan.blInstruction
import app.polishapps.patches.vulcan.containsSnapshotBuildId
import app.polishapps.patches.vulcan.expectBytes
import app.polishapps.patches.vulcan.nativeLibrary
import app.polishapps.patches.vulcan.textFileOffset

private data class PremiumTargets(
    val libPath: String,
    val snapshotBuildId: String,
    val capabilitiesRemoveCall: Long,
    val setRemoveStub: Long,
    val setAddStub: Long,
    val hasPremium: Long,
    val revalidateParameter: Long,
    val revalidateParameterSecond: Long,
    val capabilityViolationBranch: Long,
    /** The conditional branch that leads to the account refresh, as found at [capabilityViolationBranch]. */
    val capabilityViolationRefresh: ByteArray,
    /** An unconditional branch to the early return of the same function. */
    val capabilityViolationReturn: ByteArray,
    val premiumOverrideCheck: Long,
    val billingLockVisibilityCheck: Long,
    val premiumLockIsLocked: Long,
)

private val targetsByVersion = mapOf(
    VULCAN_26_08_00 to PremiumTargets(
        libPath = "lib/arm64-v8a/libapp.so",
        snapshotBuildId = "46f40cc6f5777dd7a3243151dd563afa",
        capabilitiesRemoveCall = 0x0107b0bc,
        setRemoveStub = 0x00a3e374,
        setAddStub = 0x011b8498,
        hasPremium = 0x00871338,
        revalidateParameter = 0x0087d0fc,
        revalidateParameterSecond = 0x0087d194,
        capabilityViolationBranch = 0x00881428,
        // `tbz w0, #4, 0x8814a8` replaced by `b 0x881520`.
        capabilityViolationRefresh = byteArrayOf(0x00, 0x04, 0x20, 0x36),
        capabilityViolationReturn = byteArrayOf(0x3e, 0x00, 0x00, 0x14),
        premiumOverrideCheck = 0x00eaff10,
        billingLockVisibilityCheck = 0x00eafce8,
        premiumLockIsLocked = 0x00df24c0,
    ),
    VULCAN_26_09_00 to PremiumTargets(
        libPath = "lib/arm64-v8a/libapp.so",
        snapshotBuildId = "dea2acbd149dea29c7d8f3b4f6039d4c",
        capabilitiesRemoveCall = 0x010b7fec,
        setRemoveStub = 0x010de6a8,
        setAddStub = 0x0125ce00,
        hasPremium = 0x008b7c70,
        revalidateParameter = 0x008c3e0c,
        revalidateParameterSecond = 0x008c3ea4,
        capabilityViolationBranch = 0x008c6fa8,
        // `tbnz w0, #4, 0x8c702c` (return unless the capabilities differ) replaced by `b 0x8c702c`.
        capabilityViolationRefresh = byteArrayOf(0x20, 0x04, 0x20, 0x37),
        capabilityViolationReturn = byteArrayOf(0x21, 0x00, 0x00, 0x14),
        premiumOverrideCheck = 0x00f61f80,
        billingLockVisibilityCheck = 0x00f61d58,
        premiumLockIsLocked = 0x00e56dac,
    ),
    VULCAN_26_09_01 to PremiumTargets(
        libPath = "lib/arm64-v8a/libapp.so",
        snapshotBuildId = "7937c376ff2f181c921ad22829b5fa4c",
        capabilitiesRemoveCall = 0x00f3caf8,
        setRemoveStub = 0x010f7654,
        setAddStub = 0x010fc808,
        hasPremium = 0x008c8498,
        revalidateParameter = 0x008d4440,
        revalidateParameterSecond = 0x008d44d8,
        capabilityViolationBranch = 0x008d7578,
        // `tbnz w0, #4, 0x8d75fc` (return unless the capabilities differ) replaced by `b 0x8d75fc`.
        capabilityViolationRefresh = byteArrayOf(0x20, 0x04, 0x20, 0x37),
        capabilityViolationReturn = byteArrayOf(0x21, 0x00, 0x00, 0x14),
        premiumOverrideCheck = 0x00fb1f8c,
        billingLockVisibilityCheck = 0x00fb1d5c,
        premiumLockIsLocked = 0x00e90658,
    ),
    VULCAN_26_09_02 to PremiumTargets(
        libPath = "lib/arm64-v8a/libapp.so",
        snapshotBuildId = "cfca41d7d2f55440324a7c3b047afed7",
        capabilitiesRemoveCall = 0x010c8e8c,
        setRemoveStub = 0x010f60ec,
        setAddStub = 0x010fdc28,
        hasPremium = 0x008c4e98,
        revalidateParameter = 0x008d0e40,
        revalidateParameterSecond = 0x008d0ed8,
        capabilityViolationBranch = 0x008d3f78,
        // `tbnz w0, #4, 0x8d3ffc` (return unless the capabilities differ) replaced by `b 0x8d3ffc`.
        capabilityViolationRefresh = byteArrayOf(0x20, 0x04, 0x20, 0x37),
        capabilityViolationReturn = byteArrayOf(0x21, 0x00, 0x00, 0x14),
        premiumOverrideCheck = 0x00fa8c88,
        billingLockVisibilityCheck = 0x00fa8a60,
        premiumLockIsLocked = 0x00e92410,
    ),
)

/** `ldur x0, [fp, #-0x20]`, the billing reconciliation flag in `BillingComponent.revalidate`. */
private val REVALIDATE_FLAG = byteArrayOf(
    0xa0.toByte(), 0x03, 0x5e, 0xf8.toByte(),
)

/** `add x0, x22, #0x30`, the tagged Dart `false`. */
private val DART_FALSE_INTO_X0 = byteArrayOf(
    0xc0.toByte(), 0xc2.toByte(), 0x00, 0x91.toByte(),
)

@Suppress("unused")
val unlockPremiumPatch = resourcePatch(
    name = "Unlock premium",
    description = "Reports an active Premium capability on every student account and removes " +
        "the premium lock overlays. Billing and the store stay available.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VULCAN)

    execute {
        val targets = targetsFor(targetsByVersion)
        val file = nativeLibrary(targets.libPath)
        val bytes = file.readBytes()
        if (!bytes.containsSnapshotBuildId(targets.snapshotBuildId)) {
            throw PatchException(
                "${targets.libPath} does not contain the expected Dart snapshot build ID " +
                    targets.snapshotBuildId,
            )
        }

        val capabilitiesOffset = bytes.textFileOffset(targets.capabilitiesRemoveCall).toInt()
        bytes.expectBytes(
            capabilitiesOffset,
            blInstruction(targets.capabilitiesRemoveCall, targets.setRemoveStub),
            "capabilities remove call",
        )
        blInstruction(targets.capabilitiesRemoveCall, targets.setAddStub).copyInto(bytes, capabilitiesOffset)

        val hasPremiumOffset = bytes.textFileOffset(targets.hasPremium).toInt()
        bytes.expectBytes(hasPremiumOffset, ENTER_FRAME, "EduVulcanJWTToken.hasPremium prologue")
        DART_TRUE.copyInto(bytes, hasPremiumOffset)

        // BillingComponent.revalidate() adds "EDUVULCAN_PREMIUM" to the stored capability list when
        // this flag is true, then updates the domain and asks the UI to refresh. With the capability
        // forced active that repeats forever. Passing the tagged Dart false keeps the stored account
        // data untouched while the UI still sees the computed premium capability.
        val revalidateOffset = bytes.textFileOffset(targets.revalidateParameter).toInt()
        bytes.expectBytes(revalidateOffset, REVALIDATE_FLAG, "BillingComponent.revalidate flag")
        DART_FALSE_INTO_X0.copyInto(bytes, revalidateOffset)

        val revalidateSecondOffset = bytes.textFileOffset(targets.revalidateParameterSecond).toInt()
        bytes.expectBytes(revalidateSecondOffset, REVALIDATE_FLAG, "BillingComponent.revalidate demo flag")
        DART_FALSE_INTO_X0.copyInto(bytes, revalidateSecondOffset)

        // The server reports a capability violation when the app asks for data it does not own.
        // With the premium capability forced active that happens for premium endpoints, and the
        // handler updates the account and refreshes the app. Skip the refresh and return instead.
        val violationOffset = bytes.textFileOffset(targets.capabilityViolationBranch).toInt()
        bytes.expectBytes(violationOffset, targets.capabilityViolationRefresh, "capability violation refresh branch")
        targets.capabilityViolationReturn.copyInto(bytes, violationOffset)

        val overrideOffset = bytes.textFileOffset(targets.premiumOverrideCheck).toInt()
        bytes.expectBytes(overrideOffset, ENTER_FRAME, "EvPremiumOverrideCapabilityCheck.isSatisfied prologue")
        DART_FALSE.copyInto(bytes, overrideOffset)

        val lockOffset = bytes.textFileOffset(targets.billingLockVisibilityCheck).toInt()
        bytes.expectBytes(lockOffset, ENTER_FRAME, "BillingLockVisibilityCheck.isSatisfied prologue")
        DART_FALSE.copyInto(bytes, lockOffset)

        val isLockedOffset = bytes.textFileOffset(targets.premiumLockIsLocked).toInt()
        bytes.expectBytes(isLockedOffset, ENTER_FRAME, "PremiumLockTapOverrider.isLocked prologue")
        DART_FALSE.copyInto(bytes, isLockedOffset)

        file.writeBytes(bytes)
    }
}
