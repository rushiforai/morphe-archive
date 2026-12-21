package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.shared.native.*

/** Bypasses local premium restrictions and hides the purchase prompts, locks and menu entry. */
internal object PremiumEdits {
    private val edits = listOf(
        // x22 holds Dart NULL; true is NULL+0x20 and false is NULL+0x30.
        // Return before entering the frame, preserving SP and the return address.
        NativeEdit(
            name = "EvPremiumCapabilityCheck.isSatisfied",
            pattern = NativePattern(hex(
                "fd79bfa9fd030faa502740f9ff0110eb89030054413041b821801c8b20f05ff8" +
                    "007c4cd364a741f9516d93d21e00118bbe7a7ef8c0033fd6e10300aa62334091",
            )),
            before = hex("fd79bfa9fd030faa"),
            replacement = NativeReplacement.Bytes(hex("c0820091c0035fd6")),
        ),
        // Returning false disables premium tap interception and billing locks.
        NativeEdit(
            name = "EvPremiumOverrideCapabilityCheck.isSatisfied",
            pattern = NativePattern(hex(
                "fd79bfa9fd030faaef2100d1502740f9ff0110eb69030054413041b821801c8b" +
                    "20f05ff8007c4cd364a741f9516d93d21e00118bbe7a7ef8c0033fd6e10300aa",
            )),
            before = hex("fd79bfa9fd030faa"),
            replacement = NativeReplacement.Bytes(hex("c0c20091c0035fd6")),
        ),
        // The PaymentRequiredWidget used by the widget pupil list checks this predicate.
        NativeEdit(
            name = "BillingLockVisibilityCheck.isSatisfied",
            pattern = NativePattern(hex(
                "fd79bfa9fd030faaef2100d1502740f9ff0110ebc9040054413041b821801c8b" +
                    "20f05ff8007c4cd364a741f9516d93d21e00118bbe7a7ef8c0033fd6e10300aa",
            )),
            before = hex("fd79bfa9fd030faa"),
            replacement = NativeReplacement.Bytes(hex("c0c20091c0035fd6")),
        ),
        // Preserve the local capability merge; change Set.remove to Set.add for the premium capability.
        NativeEdit(
            name = "HebeAccount.getCapabilities: Set.remove -> Set.add",
            pattern = NativePattern(hex(
                "0253e197e10300aa60c34cf920b001b83fb000b860c74cf920f000b83f3001b8" +
                    "3f7001b8e00301aae10300aaa0831ff862334091428c42f9d7ea0694a1835ef8",
            )),
            before = hex("d7ea0694"),
            replacement = NativeReplacement.BranchLink(NativePattern(hex(
                "fd79bfa9fd030faaef6100d1e40301aae30302aaa1831ff8a2031ff8502740f9" +
                    "ff0110eb09040054827040b842801c8be00303aae10316aa5f00166be0000054",
            ))),
            offset = 56,
        ),
        // Hide the purchase menu entry and billing support prompts. Keep InitAsync and branch to the
        // existing false/ReturnAsyncNotFuture epilogue.
        NativeEdit(
            name = "BillingVisibilityCapabilityCheck.isSatisfied",
            pattern = NativePattern(hex(
                "fd79bfa9fd030faaefa100d1b6831ff8a1031ff8f00302aae20301aae10310aa" +
                    "a1831ef8502740f9ff0110eb690c005460ef4ff983c40a94a2835ef8413041b8",
            )),
            before = hex("a2835ef8"),
            replacement = NativeReplacement.Bytes(hex("5e000014")),
            offset = 56,
        ),
    )

    private val build = EduVulcanBuild.nativeBuild(
        EduVulcanBuild.premiumSha256, edits, mapOf(EduVulcanBuild.messagesSha256 to EduVulcanBuild.combinedSha256),
    )

    fun apply(library: ByteArray): ByteArray = NativePatcher.apply(library, listOf(build))
}
