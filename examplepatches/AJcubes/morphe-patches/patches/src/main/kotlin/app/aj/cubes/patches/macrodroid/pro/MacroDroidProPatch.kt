package app.aj.cubes.patches.macrodroid.pro

import app.aj.cubes.patches.shared.Constants.MACRODROID_COMPATIBILITY
import app.aj.cubes.patches.shared.gms.gmsCorePatch
import app.aj.cubes.patches.shared.installer.spoofInstallSourcePatch
import app.aj.cubes.patches.shared.signature.spoofSignatureVerificationPatch
import app.aj.cubes.patches.shared.debuggable.enableDebuggablePatch
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

private fun <T> resolveQuiet(block: () -> T): T? = runCatching(block).getOrNull()

private fun isCandidateStateReturnType(returnType: String): Boolean {
    if (!returnType.startsWith("L") || !returnType.endsWith(";")) return false
    val blockedPrefixes = listOf(
        "Ljava/lang/Object;",
        "Ljava/",
        "Landroid/",
        "Lkotlin/",
        "Lkotlinx/",
        "Lj$/",
    )
    return blockedPrefixes.none { prefix ->
        if (prefix.endsWith(";")) returnType == prefix else returnType.startsWith(prefix)
    }
}

private fun BytecodePatchContext.resolveProStatusMethod() = run {
    val proKeys = listOf("proValveEnabled", "pro_valve_enabled", "isProEnabled")
    var matchedKey: String? = null
    val stringMatches = proKeys.firstNotNullOfOrNull { key ->
        val matches = resolveQuiet {
            classDefByStrings(key, StringComparisonType.EQUALS)
        }.orEmpty()
        if (matches.isNotEmpty()) {
            matchedKey = key
            matches
        } else {
            null
        }
    }.orEmpty()

    if (stringMatches.isEmpty()) {
        println("[MacroDroidProPatch] WARN ProStatusResolver: no classes matched keys=$proKeys")
        return@run null
    }

    if (matchedKey != "proValveEnabled") {
        println("[MacroDroidProPatch] WARN ProStatusResolver: using fallback key=\"$matchedKey\"")
    }

    val candidates = stringMatches.asSequence()
        .distinctBy { it.type }
        .flatMap { classDef ->
            classDef.methods.asSequence()
                .filter { method ->
                    method.parameterTypes.isEmpty() &&
                        isCandidateStateReturnType(method.returnType)
                }
                .map { method -> classDef to method }
        }
        .toList()

    if (candidates.isEmpty()) {
        val sample = stringMatches.take(3).joinToString { it.type }
        println("[MacroDroidProPatch] WARN ProStatusResolver: no 0-arg state getter in [$sample]")
        return@run null
    }

    val verified = candidates.firstOrNull { (_, method) ->
        val baseType = method.returnType.dropLast(1)
        val stateClassType = "$baseType\$c;"
        val stateClass = mutableClassDefByOrNull(stateClassType) ?: classDefByOrNull(stateClassType)
        stateClass?.fields?.any { it.name == "a" && it.type == stateClassType } == true
    }

    if (verified == null) {
        val details = candidates.joinToString { (cls, m) ->
            "${cls.type}->${m.name}():${m.returnType}"
        }
        println("[MacroDroidProPatch] WARN ProStatusResolver: \$c singleton mismatch, skipping injection; candidates=[$details]")
        return@run null
    }

    val (classDef, method) = verified
    mutableClassDefByOrNull(classDef.type)?.methods?.firstOrNull {
        it.name == method.name &&
            it.returnType == method.returnType &&
            it.parameterTypes == method.parameterTypes
    }
}

private fun BytecodePatchContext.resolveMacroLimitGetterMethod() = run {
    val fingerprintMatch = resolveQuiet { MacroLimitGetterFingerprint.method }
    if (fingerprintMatch != null) {
        return@run mutableClassDefByOrNull(fingerprintMatch.definingClass)?.methods?.firstOrNull {
            it.name == fingerprintMatch.name &&
                it.returnType == fingerprintMatch.returnType &&
                it.parameterTypes == fingerprintMatch.parameterTypes
        }
    }

    val matches = resolveQuiet {
        classDefByStrings("preferences:last_event_code", StringComparisonType.EQUALS)
    }.orEmpty()

    val target = matches.asSequence()
        .distinctBy { it.type }
        .flatMap { cls ->
            cls.methods.asSequence()
                .filter { method ->
                    AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.returnType == "I" &&
                        method.parameterTypes == listOf("Landroid/content/Context;")
                }
                .map { cls to it }
        }
        .firstOrNull()
        ?: return@run null

    val (cls, method) = target
    mutableClassDefByOrNull(cls.type)?.methods?.firstOrNull {
        it.name == method.name &&
            it.returnType == method.returnType &&
            it.parameterTypes == method.parameterTypes
    }
}

@Suppress("unused")
val macroDroidProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Pro for MacroDroid - Device Automation and clears initial welcome state.",
) {
    compatibleWith(MACRODROID_COMPATIBILITY)

    dependsOn(
        spoofSignatureVerificationPatch,
        spoofInstallSourcePatch,
        gmsCorePatch,
        enableDebuggablePatch,
    )

    execute {
        val resolverMethod = resolveProStatusMethod()
        if (resolverMethod != null) {
            val baseType = resolverMethod.returnType.dropLast(1)
            val proStateField = "$baseType\$c;->a:$baseType\$c;"
            resolverMethod.addInstructions(
                0,
                """
                    sget-object v0, $proStateField
                    return-object v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL ProStatusResolver")
        }

        val limitFreeUseMethod = resolveQuiet { LimitFreeUseFingerprint.method }
        if (limitFreeUseMethod != null) {
            val isStatic = AccessFlags.STATIC.isSet(limitFreeUseMethod.accessFlags)
            if (limitFreeUseMethod.returnType != "Z" || limitFreeUseMethod.parameterTypes.isNotEmpty() || isStatic) {
                println(
                    "[MacroDroidProPatch] WARN LimitFreeUse unexpected match: " +
                        "${limitFreeUseMethod.definingClass}.${limitFreeUseMethod.name}" +
                        "${limitFreeUseMethod.parameterTypes}:${limitFreeUseMethod.returnType} flags=0x${limitFreeUseMethod.accessFlags.toString(16)}",
                )
            }
            limitFreeUseMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL LimitFreeUse")
        }

        val macroLimitGetterMethod = resolveMacroLimitGetterMethod()
        if (macroLimitGetterMethod != null) {
            val isStatic = AccessFlags.STATIC.isSet(macroLimitGetterMethod.accessFlags)
            if (
                macroLimitGetterMethod.returnType != "I" ||
                macroLimitGetterMethod.parameterTypes != listOf("Landroid/content/Context;") ||
                !isStatic
            ) {
                println(
                    "[MacroDroidProPatch] WARN MacroLimitGetter unexpected match: " +
                        "${macroLimitGetterMethod.definingClass}.${macroLimitGetterMethod.name}" +
                        "${macroLimitGetterMethod.parameterTypes}:${macroLimitGetterMethod.returnType} flags=0x${macroLimitGetterMethod.accessFlags.toString(16)}",
                )
            }
            macroLimitGetterMethod.addInstructions(
                0,
                """
                    const v0, 0x7fffffff
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL MacroLimitGetter")
        }

        val homeResumeMethod = resolveQuiet { HomeScreenOnResumeFingerprint.method }
        if (homeResumeMethod != null) {
            val isStatic = AccessFlags.STATIC.isSet(homeResumeMethod.accessFlags)
            if (homeResumeMethod.returnType != "V" || homeResumeMethod.parameterTypes.isNotEmpty() || isStatic) {
                println(
                    "[MacroDroidProPatch] WARN HomeScreenOnResume unexpected match: " +
                        "${homeResumeMethod.definingClass}.${homeResumeMethod.name}" +
                        "${homeResumeMethod.parameterTypes}:${homeResumeMethod.returnType} flags=0x${homeResumeMethod.accessFlags.toString(16)}",
                )
            }
            homeResumeMethod.addInstructions(
                0,
                """
                    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object v0
                    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v0
                    const-string v1, "svw"
                    const/4 v2, 0x0
                    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL NewHomeScreenActivity.onResume")
        }
    }
}
