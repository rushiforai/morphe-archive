package app.jumpjump.patches.native

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP_NATIVE
import app.jumpjump.patches.shared.GoElfResolver
import app.jumpjump.patches.shared.hexToBytes
import app.jumpjump.patches.shared.patchBytesChecked
import app.jumpjump.patches.shared.recordFeature
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val ORIG_CERT_SUMMARY =
    "Cert e53ae7ef98d93786b2179f817840178b58321e71, valid from 2023-07-10T02:49:23Z to " +
        "2053-07-10T02:49:23Z, Subject: C=US, ST=California, L=Mountain View, O=Google Inc., " +
        "OU=Android, CN=Android, Issuer: C=US, ST=California, L=Mountain View, O=Google Inc., " +
        "OU=Android, CN=Android"

private const val ARM64_RET = "c0035fd6"
private const val ARM64_RET_NULL = "e0031faac0035fd6"
private const val ARM64_RET_ERR_NIL = "e0031faae1031faac0035fd6"

private val ARM32_BX_LR = hexToBytes("1eff2fe1")
private val ARM32_RET_FALSE_SUBMIT = hexToBytes("0000a0e31400cde51eff2fe1") // mov r0,#0; strb r0,[sp,#0x14]; bx lr
private val ARM32_PROM_RET_NULL = hexToBytes("2900a0e30c008de51eff2fe1") // mov r0,#0x29; str r0,[sp,#0xc]; bx lr
private val ARM32_CGO_PROM_RET_NULL = hexToBytes("04109de52900a0e3080081e51eff2fe1") // ldr r1,[sp,#4]; mov r0,#0x29; str r0,[r1,#8]; bx lr

private val GO_TELEMETRY_SYMBOLS = listOf(
    "x_sdk/utils.(*LoggerService).submitLogItems",
    "x_sdk/utils.(*LoggerService).AddLogs",
    "x_sdk/utils.(*ApiCallLogger).AddLogs",
    "x_sdk/utils.(*AdxService).OnCreativeShow",
    "x_sdk/utils.(*AdxService).OnCreativeClick",
    "x_sdk/utils.(*AdxService).UpdateGroups",
    "x_sdk/utils.(*AdxService).UpdateCreatives",
)

private val CHECK_RUNTIME_SIG = hexToBytes("5fe001b1") // cmn x2, #0x78
private val CHECK_RUNTIME_BLT_EXIT = hexToBytes("8b000054") // b.lt +0x10
private val CHECK_RUNTIME_BLT_LOOP = hexToBytes("0bfaff54") // b.lt -0xc0
private val ARM32_CHECK_SIG = hexToBytes("77b0e0e30b0052e1") // mvn fp, #0x77 ; cmp r2, fp
private val ARM32_NOP = hexToBytes("00f020e3")

@Suppress("unused")
val coreCertAndTimerPatch = patch(
    name = "Verify bypass & no timeout",
    description = "Remove the native 90-minute cutoff, change how the app reports its signing certificate and disable native telemetry.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP_NATIVE)

    execute {
        val abiLibs = listOf("lib/arm64-v8a/libgojni.so", "lib/armeabi-v7a/libgojni.so")
            .map { resourceFile(it) }
            .filter { it.exists() }
        check(abiLibs.isNotEmpty()) { "No supported libgojni.so (arm64-v8a / armeabi-v7a) found" }

        for (soFile in abiLibs) {
            val so = soFile.readBytes()
            val elf = GoElfResolver(so)
            if (elf.is64Bit) {
                patchGoArm64(so, elf)
            } else {
                patchGoArm32(so, elf)
            }
            soFile.writeBytes(so)
        }
        recordFeature("core")
    }
}

private fun patchGoArm64(so: ByteArray, elf: GoElfResolver) {
    // 1. (*CertInfo).String() -> Play Store cert summary embedded inline after stub (leaves .rodata/GCData untouched)
    val certFn = elf.resolve(GoElfResolver.SYM_CERT_STRING)
    val certBytes = ORIG_CERT_SUMMARY.toByteArray(Charsets.US_ASCII)
    GoElfResolver.patchInlineStringReturn(
        so,
        certFn,
        certBytes,
        is64Bit = true,
        label = "arm64 libgojni.so CertInfo.String",
    )

    // 2. Disable InitPprof and PromHttpServerStart (Go + cgoexp wrappers)
    val ret = hexToBytes(ARM64_RET)
    val retNull = hexToBytes(ARM64_RET_NULL)
    for (fn in listOf(
        elf.resolve("main.proxyxvpnmobilesdk__InitPprof"),
        elf.resolveCgoExport("proxyxvpnmobilesdk__InitPprof"),
    )) {
        if (!so.copyOfRange(fn.fo, fn.fo + ret.size).contentEquals(ret)) {
            patchBytesChecked(so, fn.fo, GoElfResolver.GO_STACK_CHECK, ret, "arm64 libgojni.so ${fn.name}")
        }
    }
    for (fn in listOf(
        elf.resolve("main.proxyxvpnmobilesdk__PromHttpServerStart"),
        elf.resolveCgoExport("proxyxvpnmobilesdk__PromHttpServerStart"),
    )) {
        if (!so.copyOfRange(fn.fo, fn.fo + retNull.size).contentEquals(retNull)) {
            require(so.copyOfRange(fn.fo, fn.fo + 4).contentEquals(GoElfResolver.GO_STACK_CHECK)) {
                "Unexpected arm64 prologue for ${fn.name} at 0x${fn.fo.toString(16)}"
            }
            System.arraycopy(retNull, 0, so, fn.fo, retNull.size)
        }
    }

    // 3. Stub LoggerService / ApiCallLogger / AdxService
    val retErrNil = hexToBytes(ARM64_RET_ERR_NIL)
    for (sym in GO_TELEMETRY_SYMBOLS) {
        val fn = elf.resolve(sym)
        if (!so.copyOfRange(fn.fo, fn.fo + retErrNil.size).contentEquals(retErrNil)) {
            require(so.copyOfRange(fn.fo, fn.fo + 4).contentEquals(GoElfResolver.GO_STACK_CHECK)) {
                "Unexpected arm64 prologue for $sym at 0x${fn.fo.toString(16)}"
            }
            System.arraycopy(retErrNil, 0, so, fn.fo, retErrNil.size)
        }
    }

    // 4. ProxyService.checkRunTimeRoutine timeout + clock-skew disable
    val timerFn = elf.resolve("x_sdk/proxy.(*ProxyService).checkRunTimeRoutine")
    val nop = hexToBytes("1f2003d5")
    val loop = hexToBytes("d0ffff17")
    var patchedTimer = false
    var pos = timerFn.fo
    val end = timerFn.fo + timerFn.size - 16
    while (pos <= end) {
        if (so.copyOfRange(pos, pos + 4).contentEquals(CHECK_RUNTIME_SIG)) {
            val exitBytes = so.copyOfRange(pos + 4, pos + 8)
            val loopBytes = so.copyOfRange(pos + 16, pos + 20)
            val matchesOrig = exitBytes.contentEquals(CHECK_RUNTIME_BLT_EXIT) &&
                loopBytes.contentEquals(CHECK_RUNTIME_BLT_LOOP)
            val matchesPatched = exitBytes.contentEquals(nop) &&
                loopBytes.contentEquals(loop)
            if (matchesOrig || matchesPatched) {
                patchBytesChecked(so, pos + 4, CHECK_RUNTIME_BLT_EXIT, nop, "arm64 checkRunTimeRoutine nop")
                patchBytesChecked(so, pos + 16, CHECK_RUNTIME_BLT_LOOP, loop, "arm64 checkRunTimeRoutine loop")
                patchedTimer = true
                break
            }
        }
        pos += 4
    }
    check(patchedTimer) {
        "Failed to locate arm64 checkRunTimeRoutine timeout branches inside 0x${timerFn.fo.toString(16)}..+0x${timerFn.size.toString(16)}"
    }
}

private fun patchGoArm32(so: ByteArray, elf: GoElfResolver) {
    // 1. (*CertInfo).String() -> Play Store cert summary embedded inline after stub (ABI0: ptr=[sp,#8], len=[sp,#12])
    val certFn = elf.resolve(GoElfResolver.SYM_CERT_STRING)
    val certBytes = ORIG_CERT_SUMMARY.toByteArray(Charsets.US_ASCII)
    GoElfResolver.patchInlineStringReturn(
        so,
        certFn,
        certBytes,
        is64Bit = false,
        arm32PtrStackOff = 8,
        label = "arm32 libgojni.so CertInfo.String",
    )

    // 2. Disable InitPprof and PromHttpServerStart (Go + cgoexp wrappers)
    for (fn in listOf(
        elf.resolve("main.proxyxvpnmobilesdk__InitPprof"),
        elf.resolveCgoExport("proxyxvpnmobilesdk__InitPprof"),
    )) {
        if (!so.copyOfRange(fn.fo, fn.fo + ARM32_BX_LR.size).contentEquals(ARM32_BX_LR)) {
            patchBytesChecked(so, fn.fo, GoElfResolver.ARM32_STACK_CHECK, ARM32_BX_LR, "arm32 libgojni.so ${fn.name}")
        }
    }
    val promGo = elf.resolve("main.proxyxvpnmobilesdk__PromHttpServerStart")
    if (!so.copyOfRange(promGo.fo, promGo.fo + ARM32_PROM_RET_NULL.size).contentEquals(ARM32_PROM_RET_NULL)) {
        require(so.copyOfRange(promGo.fo, promGo.fo + 4).contentEquals(GoElfResolver.ARM32_STACK_CHECK)) {
            "Unexpected arm32 prologue for ${promGo.name} at 0x${promGo.fo.toString(16)}"
        }
        System.arraycopy(ARM32_PROM_RET_NULL, 0, so, promGo.fo, ARM32_PROM_RET_NULL.size)
    }
    val promCgo = elf.resolveCgoExport("proxyxvpnmobilesdk__PromHttpServerStart")
    if (!so.copyOfRange(promCgo.fo, promCgo.fo + ARM32_CGO_PROM_RET_NULL.size).contentEquals(ARM32_CGO_PROM_RET_NULL)) {
        require(so.copyOfRange(promCgo.fo, promCgo.fo + 4).contentEquals(GoElfResolver.ARM32_STACK_CHECK)) {
            "Unexpected arm32 prologue for ${promCgo.name} at 0x${promCgo.fo.toString(16)}"
        }
        System.arraycopy(ARM32_CGO_PROM_RET_NULL, 0, so, promCgo.fo, ARM32_CGO_PROM_RET_NULL.size)
    }

    // 3. Stub LoggerService / ApiCallLogger / AdxService (submitLogItems returns bool at [sp,#0x14]; rest are void)
    for (sym in GO_TELEMETRY_SYMBOLS) {
        val fn = elf.resolve(sym)
        val stub = if (sym.endsWith(".submitLogItems")) ARM32_RET_FALSE_SUBMIT else ARM32_BX_LR
        if (!so.copyOfRange(fn.fo, fn.fo + stub.size).contentEquals(stub)) {
            require(so.copyOfRange(fn.fo, fn.fo + 4).contentEquals(GoElfResolver.ARM32_STACK_CHECK)) {
                "Unexpected arm32 prologue for $sym at 0x${fn.fo.toString(16)}"
            }
            System.arraycopy(stub, 0, so, fn.fo, stub.size)
        }
    }

    // 4. ProxyService.checkRunTimeRoutine ARM32 timeout + clock-skew disable
    val timerFn = elf.resolve("x_sdk/proxy.(*ProxyService).checkRunTimeRoutine")
    var patchedTimer = false
    var pos = timerFn.fo
    val end = timerFn.fo + timerFn.size - 0x70
    while (pos <= end) {
        if (so.copyOfRange(pos, pos + ARM32_CHECK_SIG.size).contentEquals(ARM32_CHECK_SIG)) {
            val bneOff = pos + 0x24 // +0x284 -> +0x2a8
            val beqOff = pos + 0x6C // +0x284 -> +0x2f0
            val bneCond = so[bneOff + 3].toInt() and 0xFF
            val beqCond = so[beqOff + 3].toInt() and 0xFF
            val alreadyPatched = so.copyOfRange(bneOff, bneOff + 4).contentEquals(ARM32_NOP) && beqCond == 0xEA
            if (alreadyPatched || (bneCond == 0x1A && beqCond == 0x0A)) {
                if (!alreadyPatched) {
                    System.arraycopy(ARM32_NOP, 0, so, bneOff, 4)
                    so[beqOff + 3] = 0xEA.toByte() // beq -> unconditional b (keep imm24)
                }
                patchedTimer = true
                break
            }
        }
        pos += 4
    }
    check(patchedTimer) {
        "Failed to locate arm32 checkRunTimeRoutine timeout branches inside 0x${timerFn.fo.toString(16)}..+0x${timerFn.size.toString(16)}"
    }
}
