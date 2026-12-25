package app.jumpjump.patches.native

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP_365
import app.jumpjump.patches.shared.encodeAdrp
import app.jumpjump.patches.shared.hexToBytes
import app.jumpjump.patches.shared.patchBytesChecked
import app.jumpjump.patches.shared.writeUInt32LE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val ORIG_CERT_SUMMARY =
    "Cert e53ae7ef98d93786b2179f817840178b58321e71, valid from 2023-07-10T02:49:23Z to " +
        "2053-07-10T02:49:23Z, Subject: C=US, ST=California, L=Mountain View, O=Google Inc., " +
        "OU=Android, CN=Android, Issuer: C=US, ST=California, L=Mountain View, O=Google Inc., " +
        "OU=Android, CN=Android"

private const val CERT_FN_VA = 0x30B3FB0L
private const val CERT_FN_FO = 0x30AFFB0
private const val CERT_PAD_VA = 0xAA7B78L
private const val CERT_PAD_FO = 0xAA7B78

private const val GO_FN_PROLOGUE_8 = "900b40f9ff6330eb"
private const val ARM64_RET = "c0035fd6"
private const val ARM64_RET_NULL = "e0031faac0035fd6"
private const val ARM64_RET_ERR_NIL = "e0031faae1031faac0035fd6"

private val GO_TELEMETRY_STUBS = listOf(
    0x31149C0 to "900b40f9f18311d13f0210eba93b0054", // LoggerService.submitLogItems
    0x31133A0 to "900b40f9f1c304d13f0210eba9220054", // LoggerService.AddLogs
    0x30F1670 to "900b40f9f10303d13f0210eb29400054", // ApiCallLogger.AddLogs
    0x30ECA10 to "900b40f9f1c300d13f0210eb69220054", // AdxService.OnCreativeShow
    0x30ED2A0 to "900b40f9f14302d13f0210eb29260054", // AdxService.OnCreativeClick
    0x30EE350 to "900b40f9f1c301d13f0210eb690d0054", // AdxService.UpdateGroups
    0x30EEDC0 to "900b40f9f1c301d13f0210eb690d0054", // AdxService.UpdateCreatives
)

@Suppress("unused")
val coreCertAndTimerPatch = patch(
    name = "Verify bypass & no timeout",
    description = "Returns the original Play Store signing cert summary inside libgojni.so (fixes server upgrade/52004 errors), removes the 90-minute runtime cutoff, and disables native Go telemetry, pprof, and Prometheus endpoints.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP_365)

    execute {
        val soFile = resourceFile("lib/arm64-v8a/libgojni.so")
        val so = soFile.readBytes()

        // 1. (*CertInfo).String() -> Play Store cert summary in .rodata NUL slot
        val certBytes = ORIG_CERT_SUMMARY.toByteArray(Charsets.US_ASCII)
        val zeroSlot = ByteArray(certBytes.size)
        patchBytesChecked(so, CERT_PAD_FO, zeroSlot, certBytes, "libgojni.so cert NUL slot")

        val adrpOff = (CERT_PAD_VA and 0xFFFL).toInt()
        val certStub = ByteArray(16)
        writeUInt32LE(certStub, 0, encodeAdrp(0, CERT_FN_VA, CERT_PAD_VA))
        writeUInt32LE(certStub, 4, 0x91000000.toInt() or ((adrpOff and 0xFFF) shl 10))
        writeUInt32LE(certStub, 8, 0x52800000.toInt() or ((certBytes.size and 0xFFFF) shl 5) or 1)
        writeUInt32LE(certStub, 12, 0xD65F03C0.toInt())
        patchBytesChecked(
            so,
            CERT_FN_FO,
            hexToBytes("900b40f9f1c300d13f0210eb89080054"),
            certStub,
            "libgojni.so CertInfo.String",
        )

        // 2. Disable InitPprof and PromHttpServerStart (Go + cgoexp wrappers)
        val prologue8 = hexToBytes(GO_FN_PROLOGUE_8)
        val ret = hexToBytes(ARM64_RET)
        val retNull = hexToBytes(ARM64_RET_NULL)
        for (fo in listOf(0x43CBE40, 0x43CEE80)) {
            patchBytesChecked(so, fo, prologue8.copyOfRange(0, 4), ret, "libgojni.so InitPprof@0x${fo.toString(16)}")
        }
        for (fo in listOf(0x43CC0D0, 0x43CF640)) {
            patchBytesChecked(so, fo, prologue8, retNull, "libgojni.so PromHttpServerStart@0x${fo.toString(16)}")
        }

        // 3. Stub LoggerService / ApiCallLogger / AdxService
        val retErrNil = hexToBytes(ARM64_RET_ERR_NIL)
        for ((fo, origHex) in GO_TELEMETRY_STUBS) {
            patchBytesChecked(so, fo, hexToBytes(origHex).copyOfRange(0, retErrNil.size), retErrNil, "libgojni.so telemetry@0x${fo.toString(16)}")
        }

        // 4. ProxyService.checkRunTimeRoutine timeout + clock-skew disable
        patchBytesChecked(so, 0x43A3D5C, hexToBytes("8b000054"), hexToBytes("1f2003d5"), "checkRunTimeRoutine nop")
        patchBytesChecked(so, 0x43A3D68, hexToBytes("0bfaff54"), hexToBytes("d0ffff17"), "checkRunTimeRoutine loop")

        soFile.writeBytes(so)
    }
}
