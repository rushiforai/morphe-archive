package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP_NATIVE
import app.jumpjump.patches.shared.hexToBytes
import app.jumpjump.patches.shared.patchBytesChecked
import app.jumpjump.patches.shared.recordFeature
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private data class UiOffsets(
    val version: String,
    val is64Bit: Boolean,
    val shrinkStubHex: String,
    val homeMailOff: Int,
    val homeMailOrigHex: String,
    val securityOff: Int,
    val securityOrigHex: String,
    val accountOff: Int,
    val accountOrigHex: String,
    val appListLenOff: Int,
    val appListLenOrigHex: String,
    val appListLenNewHex: String,
    val appListEntriesOff: Int,
    val appListEntriesOrigHex: String,
    val appListEntriesNewHex: String,
    val appGrowableLenOff: Int,
    val appGrowableLenOrigHex: String,
    val appGrowableLenNewHex: String,
)

private const val ARM64_HOME_MAIL_ORIG = "fd79bfa9fd030faaef2100d1"
private const val ARM64_SECURITY_ORIG = "fd79bfa9fd030faaef2101d1"
private const val ARM64_ACCOUNT_ORIG = "fd79bfa9fd030faaef6100d1"
private const val ARM64_APP_TAIL_ORIG =
    "a0835df8403001b8a0835cf8407001b8a0035cf840b001b8" +
        "a0835bf840f001b8a0035ff8403002b8a0035af8407002b8a0835af840b002b8"
private val ARM64_APP_TAIL_NEW = "a0035af8403001b8" + "1f2003d5".repeat(12)

private const val ARM32_HOME_MAIL_ORIG = "00482de900b08de204d04de2"
private const val ARM32_SECURITY_ORIG = "00482de900b08de224d04de2"
private const val ARM32_ACCOUNT_ORIG = "00482de900b08de20cd04de2"
private const val ARM32_APP_TAIL_ORIG =
    "14001be50f3081e2000083e5" + // slot 1: fp-0x14
        "1c001be5133081e2000083e5" + // slot 2
        "20001be5173081e2000083e5" + // slot 3
        "24001be51b3081e2000083e5" + // slot 4
        "08001be51f3081e2000083e5" + // slot 5
        "30001be5233081e2000083e5" + // slot 6: fp-0x30 (Versions - KEEP)
        "2c001be5273081e2000083e5"   // slot 7
private val ARM32_APP_TAIL_NEW =
    "30001be50f3081e2000083e5" + "00f020e3".repeat(18)

private val UI_PROFILES_64 = listOf(
    UiOffsets(
        version = "3.6.6-arm64",
        is64Bit = true,
        shrinkStubHex = "6097409100c844f9c0035fd6", // PP[0x25990]
        homeMailOff = 0x77ABFC,
        homeMailOrigHex = ARM64_HOME_MAIL_ORIG,
        securityOff = 0x78A290,
        securityOrigHex = ARM64_SECURITY_ORIG,
        accountOff = 0x787F10,
        accountOrigHex = ARM64_ACCOUNT_ORIG,
        appListLenOff = 0x76C160,
        appListLenOrigHex = "020280d2",
        appListLenNewHex = "820080d2",
        appListEntriesOff = 0x76C178,
        appListEntriesOrigHex = ARM64_APP_TAIL_ORIG,
        appListEntriesNewHex = ARM64_APP_TAIL_NEW,
        appGrowableLenOff = 0x76C1CC,
        appGrowableLenOrigHex = "000280d2",
        appGrowableLenNewHex = "800080d2",
    ),
    UiOffsets(
        version = "3.6.5-arm64",
        is64Bit = true,
        shrinkStubHex = "60974091004844f9c0035fd6", // PP[0x25890]
        homeMailOff = 0x803DC4,
        homeMailOrigHex = ARM64_HOME_MAIL_ORIG,
        securityOff = 0x813458,
        securityOrigHex = ARM64_SECURITY_ORIG,
        accountOff = 0x8110D8,
        accountOrigHex = ARM64_ACCOUNT_ORIG,
        appListLenOff = 0x7F5878,
        appListLenOrigHex = "020280d2",
        appListLenNewHex = "820080d2",
        appListEntriesOff = 0x7F5890,
        appListEntriesOrigHex = ARM64_APP_TAIL_ORIG,
        appListEntriesNewHex = ARM64_APP_TAIL_NEW,
        appGrowableLenOff = 0x7F58E4,
        appGrowableLenOrigHex = "000280d2",
        appGrowableLenNewHex = "800080d2",
    ),
)

private val UI_PROFILES_32 = listOf(
    UiOffsets(
        version = "3.6.6-arm32",
        is64Bit = false,
        shrinkStubHex = "130a85e26f0990e51eff2fe1", // add r0,r5,#0x13000; ldr r0,[r0,#0x96f]; bx lr
        homeMailOff = 0x927808,
        homeMailOrigHex = ARM32_HOME_MAIL_ORIG,
        securityOff = 0x937484,
        securityOrigHex = ARM32_SECURITY_ORIG,
        accountOff = 0x935060,
        accountOrigHex = ARM32_ACCOUNT_ORIG,
        appListLenOff = 0x918878,
        appListLenOrigHex = "1020a0e3", // mov r2, #0x10
        appListLenNewHex = "0420a0e3",  // mov r2, #4
        appListEntriesOff = 0x918894,
        appListEntriesOrigHex = ARM32_APP_TAIL_ORIG,
        appListEntriesNewHex = ARM32_APP_TAIL_NEW,
        appGrowableLenOff = 0x918904,
        appGrowableLenOrigHex = "1000a0e3", // mov r0, #0x10
        appGrowableLenNewHex = "0400a0e3",  // mov r0, #4
    ),
)

private fun detectProfile(data: ByteArray, is64Bit: Boolean): UiOffsets {
    val candidates = if (is64Bit) UI_PROFILES_64 else UI_PROFILES_32
    for (p in candidates) {
        val stub = hexToBytes(p.shrinkStubHex)
        val homeOrig = hexToBytes(p.homeMailOrigHex)
        val secOrig = hexToBytes(p.securityOrigHex)
        val acctOrig = hexToBytes(p.accountOrigHex)
        val homeSlice = data.copyOfRange(p.homeMailOff, p.homeMailOff + homeOrig.size)
        val secSlice = data.copyOfRange(p.securityOff, p.securityOff + secOrig.size)
        val acctSlice = data.copyOfRange(p.accountOff, p.accountOff + acctOrig.size)
        val homeOk = homeSlice.contentEquals(homeOrig) || homeSlice.contentEquals(stub)
        val secOk = secSlice.contentEquals(secOrig) || secSlice.contentEquals(stub)
        val acctOk = acctSlice.contentEquals(acctOrig) || acctSlice.contentEquals(stub)
        if (homeOk && secOk && acctOk) {
            return p
        }
    }
    error("Unsupported libapp.so layout (is64Bit=$is64Bit)")
}

private fun appLibs(resourceFile: (String) -> java.io.File): List<Pair<java.io.File, Boolean>> =
    listOf("lib/arm64-v8a/libapp.so" to true, "lib/armeabi-v7a/libapp.so" to false)
        .map { (path, is64) -> resourceFile(path) to is64 }
        .filter { (file, _) -> file.exists() }

@Suppress("unused")
val cleanUiPatch = patch(
    name = "Clean Home & Settings UI",
    description = "Remove Mail from Home and Security from Settings. Keep Languages and Versions under App.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP_NATIVE)

    execute {
        val targets = appLibs { resourceFile(it) }
        check(targets.isNotEmpty()) { "No supported libapp.so (arm64-v8a / armeabi-v7a) found" }

        for ((soFile, is64) in targets) {
            val data = soFile.readBytes()
            val p = detectProfile(data, is64)
            val shrinkStub = hexToBytes(p.shrinkStubHex)
            patchBytesChecked(data, p.homeMailOff, hexToBytes(p.homeMailOrigHex), shrinkStub, "libapp.so (${p.version}) HomeScreen Mail button")
            patchBytesChecked(data, p.securityOff, hexToBytes(p.securityOrigHex), shrinkStub, "libapp.so (${p.version}) Settings SECURITY section")
            patchBytesChecked(data, p.appListLenOff, hexToBytes(p.appListLenOrigHex), hexToBytes(p.appListLenNewHex), "libapp.so (${p.version}) APP list length")
            patchBytesChecked(data, p.appListEntriesOff, hexToBytes(p.appListEntriesOrigHex), hexToBytes(p.appListEntriesNewHex), "libapp.so (${p.version}) APP list entries")
            patchBytesChecked(data, p.appGrowableLenOff, hexToBytes(p.appGrowableLenOrigHex), hexToBytes(p.appGrowableLenNewHex), "libapp.so (${p.version}) APP growable length")
            soFile.writeBytes(data)
        }
        recordFeature("clean")
    }
}

@Suppress("unused")
val hideAccountSectionPatch = patch(
    name = "Hide Account section",
    description = "Hide the Account section in Settings. Leave this off to keep sign-in and registration.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP_NATIVE)

    execute {
        val targets = appLibs { resourceFile(it) }
        check(targets.isNotEmpty()) { "No supported libapp.so (arm64-v8a / armeabi-v7a) found" }

        for ((soFile, is64) in targets) {
            val data = soFile.readBytes()
            val p = detectProfile(data, is64)
            patchBytesChecked(
                data,
                p.accountOff,
                hexToBytes(p.accountOrigHex),
                hexToBytes(p.shrinkStubHex),
                "libapp.so (${p.version}) Settings ACCOUNT section",
            )
            soFile.writeBytes(data)
        }
        recordFeature("account")
    }
}
