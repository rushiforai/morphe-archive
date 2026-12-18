package me.toidicakhia.patches.gnav

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val GNAV_MAIN_ACTIVITY_DESCRIPTOR = "Lcom/gnavigation/mobile/MainActivity;"
internal const val HUAWEI_HEALTH_PACKAGE_NAME = "com.huawei.health"
internal const val GNAV_ORIGINAL_CERT_SHA1 = "177dee4a9790e7bf529b45c16c11c68065445f70"
internal const val GNAV_SIGNATURE_SHA1_BASE64 = "F33uSpeQ579Sm0XBbBHGgGVEX3A="
internal const val GNAV_SIGNATURE_SHA256 =
    "aa43e2978fcc41aa7e6d0714b52e49b2e9b7c7d93b3f374ed3cff72230db8a07"
internal const val GNAV_SIGNATURE_SHA256_UPPER =
    "AA43E2978FCC41AA7E6D0714B52E49B2E9B7C7D93B3F374ED3CFF72230DB8A07"
internal const val GNAV_RELEASE_CERT_DER_BASE64 =
    "MIIFSzCCAzOgAwIBAgIIQdX0XEqK+I8wDQYJKoZIhvcNAQEMBQAwUzELMAkGA1UEBhMCVk4xFTATBgNVBAoTDEcgTmF2aWdhdGlvbjEPMA0GA1UECxMGTW9iaWxlMRwwGgYDVQQDExNHIE5hdmlnYXRpb24gVXBsb2FkMCAXDTI2MDgxNzA5NDcxNFoYDzIwNTQwMTAyMDk0NzE0WjBTMQswCQYDVQQGEwJWTjEVMBMGA1UEChMMRyBOYXZpZ2F0aW9uMQ8wDQYDVQQLEwZNb2JpbGUxHDAaBgNVBAMTE0cgTmF2aWdhdGlvbiBVcGxvYWQwggIiMA0GCSqGSIb3DQEBAQUAA4ICDwAwggIKAoICAQDJrb+ZAij6rNmiMX05LDhmMzCZrVDgt7bhZ6TKYwPFx1EhI8ISLOLwqFgobPgHUK0k231EFpu+MfJwG/1uUTQSl6jsb20rvieegHDWM2qv+dcIB7pr+gfZgb4QGn86CDm9VxtW+W+z/j/WhQMCqrET2bp9fGYPONIQ+VzI5ytbJoubqqrEx+gg6+u6G53Ipo/vNyVEg1r/rET4MvqVwzmebqZUM3Ea4uwcj1RYPxKjXIriVJaxRpL96ZbaEOYCT0KchuzPpqzZ9Ab7/tEjKuvkM5OdyGNcMiHAsS0xb5+Pfmnubr1tvz/H6lNj/9c+4ztgXpsn+8u3WC1tEYqt84xx6h3a86NFmd0YTbAZCPWBVIJW201jbuomCuw9F9VSgbTuBcMMboNXcCLPw9zwnMdaaK3WwlXfIiE50Pfj9PGuW1t3U+BNYUy37pVFdjGmMXmXLYze1nBzdS7c/QdvG24uVh7btUManJ5Lji4i7RbyVbRUxMMxCJmGNJCr2lznU8rv98u9E03dW2m5/vrpH0NhVCcM+1Os+raIHV1JK0qcFcuJDjogZa7F0Q8JjTdJK2u/ME2cVthUitwyGLFTUMCwAaMt9Mks1UmHcY9EJh+LhpDSzDJP2U5as4K7WOdkVOViPndjQCjoGilO4Ch4ZHcJPUXWoYKwglzNfNfZeigScQIDAQABoyEwHzAdBgNVHQ4EFgQUMFptwftItU/NeKQVub7q7yqm80gwDQYJKoZIhvcNAQEMBQADggIBAF1lZn3i1ym7gmbYfDZ4k59af4nd47bp7fuSFLtt8p8nV08Nj4wNJo9HDKdG/NExenM1PaqVuy2znrwwYGX1t3QYaY2svs8IK9Ywegddy0e4rJG3PkEoJLsy/TTqmGyld6A3ld0CBjPq4hygJYlENUvgt59UcOORajbZv7VwrbdaRLHUHubhwEEUxBarTj5HDg9eLQaM5ih9II4c+JDAw2CNlJs/WHK3hISgHYMDqoNNnAk1zyGoF3I+CA9QXdmUwV6+P+SP21vMDKeIRWlwsx77fPewKHRXhEAEKSiRBYa29XZtUmymU6BI1uBQ8FgZrnBPF3BoWQa39Ai8t127czPJbVaQqOXn+xlkjYe/fbio1YGMqj6QqFTlBXDC4gglV/Kiy4urimF8SCL/r6GbB91Zpfh9bhD+8An/VwwmigFqi+FzeKhA+xJrtNen8MymC1TJB6mbn0u8ICLBWQ22w80cklrFmY/V/b0qTTxgtwiBgzz/HdXTt9/uT0cO+cFxBB2sFcfCzx255VDDfEQPNJmaO1qDco9CkSzis08m3ZyXGSt+eEtdjkO25KarX55X/G7Nn+p2qpFmXKXi1tUvWO2rtFeuM+3p4HttPOlPpsu3ISP9F3oVgEb2NwI5e9kprng8FmW6aduv02zmboKnOhrprGXKbbHRIXsOl7J/UGGW"
internal const val GNAV_DEBUG_SIGNATURE_SHA256 =
    "aa3789b31095b7b602352fa8bf64bce3813cc7eb69f14ea4a1c00692cdb4d46d"
internal const val LIFETIME_PRODUCT_ID = "nav_premium_lifetime"

internal fun MutableMethod.stubVoid(): Boolean {
    addInstructions(0, "return-void")
    return true
}

internal fun MutableMethod.stubReturnBoolean(value: Boolean): Boolean {
    val lit = if (value) "0x1" else "0x0"
    addInstructions(
        0,
        """
            const/4 v0, $lit
            return v0
        """,
    )
    return true
}

internal fun MutableMethod.stubReturnNull(): Boolean {
    addInstructions(
        0,
        """
            const/4 v0, 0x0
            return-object v0
        """,
    )
    return true
}

internal fun BytecodePatchContext.stubVoid(fingerprint: Fingerprint): Boolean {
    val target = fingerprint.methodOrNull ?: return false
    return target.stubVoid()
}

internal fun BytecodePatchContext.stubReturnBoolean(fingerprint: Fingerprint, value: Boolean): Boolean {
    val target = fingerprint.methodOrNull ?: return false
    return target.stubReturnBoolean(value)
}

internal fun BytecodePatchContext.stubReturnNull(fingerprint: Fingerprint): Boolean {
    val target = fingerprint.methodOrNull ?: return false
    return target.stubReturnNull()
}

internal fun Method.referencesString(value: String): Boolean =
    implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference
        (ref as? StringReference)?.string == value
    } == true

internal fun Method.referencesDescriptorSubstring(fragment: String): Boolean =
    implementation?.instructions?.any { insn ->
        (insn as? ReferenceInstruction)?.reference?.toString()?.contains(fragment) == true
    } == true

internal fun MutableMethod.setRegisterConstAfter(moveResultIndex: Int, value: Int) {
    val insn = getInstruction(moveResultIndex)
    if (insn.opcode != Opcode.MOVE_RESULT) {
        throw PatchException(
            "Expected MOVE_RESULT at index $moveResultIndex in $definingClass->$name, found ${insn.opcode}",
        )
    }
    if (value !in Short.MIN_VALUE..Short.MAX_VALUE) {
        throw PatchException(
            "Constant value $value out of 16-bit signed range in $definingClass->$name",
        )
    }
    val reg = (insn as OneRegisterInstruction).registerA
    val lit = if (value < 0) "-0x${(-value).toString(16)}" else "0x${value.toString(16)}"
    val constInsn = if (reg < 16 && value in -8..7) {
        "const/4 v$reg, $lit"
    } else {
        "const/16 v$reg, $lit"
    }
    addInstruction(moveResultIndex + 1, constInsn)
}

internal fun extractInvokeRegisters(insn: Instruction): List<Int>? = when (insn) {
    is FiveRegisterInstruction -> buildList {
        val count = insn.registerCount
        if (count > 0) add(insn.registerC)
        if (count > 1) add(insn.registerD)
        if (count > 2) add(insn.registerE)
        if (count > 3) add(insn.registerF)
        if (count > 4) add(insn.registerG)
    }
    is RegisterRangeInstruction -> (0 until insn.registerCount).map { insn.startRegister + it }
    else -> null
}

internal fun requireMinMatches(groupName: String, matched: Int, minRequired: Int = 1) {
    if (matched < minRequired) {
        throw PatchException(
            "Bytecode group '$groupName' matched $matched fingerprint(s) (expected at least $minRequired).",
        )
    }
}
