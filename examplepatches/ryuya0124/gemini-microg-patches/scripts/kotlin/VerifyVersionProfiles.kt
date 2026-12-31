import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import java.io.File

/** Assert unsupported inputs fail; keep reviewable JSON records in sync with executable profiles. */
fun main(args: Array<String>) {
    require(args.size in 1..2)
    val root = File(args[0])
    val write = args.getOrNull(1) == "--write"
    val declaredInputs = mutableMapOf<String, MutableSet<String>>()
    for (profile in VersionHookRegistry.profiles) {
        check(profile.versionCode.all(Char::isDigit))
        check(profile.validation.isNotEmpty())
        if (profile.packageName == "com.google.android.apps.bard") {
            val launcher = profile.hooks.getValue(HookId.GEMINI_TARGET_REDIRECT)
            check(!launcher.className.isNullOrBlank() && launcher.methodName == "onCreate" &&
                launcher.methodDescriptor == "(Landroid/os/Bundle;)V") { "Missing launcher MPP check for ${profile.versionName}" }
        }
        if (profile.packageName == "com.google.android.googlequicksearchbox") {
            val required = listOf(
                HookId.GEMINI_DRIVE_SELECTION, HookId.GEMINI_TASK_SWITCH, HookId.GEMINI_PRIMARY_LOCALE, HookId.GEMINI_VOICE_LANGUAGES,
                HookId.GEMINI_ACCOUNT_AVATAR, HookId.GEMINI_TASK_HISTORY, HookId.GEMINI_LOCATION_FALLBACK,
                HookId.GEMINI_NATIVE_UI, HookId.GEMINI_MANAGED_PROFILE_GATE
            )
            val ui = profile.hooks.getValue(HookId.GEMINI_NATIVE_UI)
            check(ui.expectedMatches == ui.values.size &&
                ui.values.keys.containsAll(listOf("45711848", "45716822", "45752743", "45755069", "45827031", "45800160", "45806255", "45808993")) &&
                "45815656" !in ui.values) { "Check video templates, settings, model offers and independent Task option for ${profile.versionName}" }
            check(profile.hooks.getValue(HookId.GEMINI_TASK_SWITCH).anchorStrings == listOf("45815656"))
            val avatar = profile.hooks.getValue(HookId.GEMINI_ACCOUNT_AVATAR)
            val legacyReaders = profile.versionCode.toInt() < 301851796
            if (legacyReaders) check("45851975" in ui.values)
            check(avatar.methodSignatures.distinct().size == avatar.expectedMatches &&
                avatar.expectedMatches == (if (legacyReaders) 2 else 1))
            check(profile.hooks[HookId.GEMINI_MODEL_POLICY]?.enabled == true)
            check(profile.hooks.getValue(HookId.GEMINI_TASK_HISTORY).value("combinedHistoryField").isNotBlank())
            val overlay = profile.hooks[HookId.GEMINI_ASSISTANT_ACTIVATION]
            check(overlay?.enabled == true && !overlay.className.isNullOrBlank() && overlay.className != overlay.value("checkerClass")) {
                "Missing assistant activation target for ${profile.versionName}"
            }
            val missing = required.filterNot(profile.hooks::containsKey)
            check(missing.isEmpty()) { "Missing Google hook profiles for ${profile.versionName}: $missing" }
        }
        check(VersionHookRegistry.findProfile(profile.packageName, profile.versionName + ".unverified") == null)
        check(runCatching { VersionHookRegistry.requireProfile(profile.packageName, "unknown") }.isFailure)
        check(runCatching {
            VersionHookRegistry.requireProfile(profile.packageName, profile.versionName, "0")
        }.isFailure) { "Mismatched versionCode must fail" }
        for ((file, sha) in profile.inputSha256) {
            check(sha.matches(Regex("[0-9a-f]{64}")))
            declaredInputs.getOrPut(file) { mutableSetOf() }.add(sha)
        }
        for ((id, spec) in profile.hooks) {
            val selection = runCatching { VersionHookRegistry.getTargetSpec(id, profile.packageName, profile.versionName) }
            check(selection.isSuccess == spec.enabled) { "Disabled experiments must fail before editing DEX: $id" }
            if (!spec.enabled) check(selection.exceptionOrNull()!!.message!!.contains("Unsupported historical experiment"))

            spec.expectedMatches?.let { check(it > 0) }
            if (id == HookId.MICROG_RUNTIME_PERMISSIONS) {
                val scratch = listOf("scratchArray", "scratchIndex", "scratchString").map(spec::int)
                check(scratch.distinct().size == 3)
                check(scratch.all { it >= 0 && it < spec.int("minRegisters") - spec.int("thisParameterOffset") })
            }
        }
        val file = File(root, "docs/versions/${profile.packageName}/${profile.versionName}.json")
        val json = encodeJson(mapOf(
            "appName" to profile.appName, "packageName" to profile.packageName,
            "versionName" to profile.versionName, "versionCode" to profile.versionCode,
            "minSdk" to profile.minSdk,
            "inputSha256" to profile.inputSha256, "validation" to profile.validation,
            "hooks" to profile.hooks.mapKeys { it.key.name }.mapValues { (_, spec) -> mapOf(
                "className" to spec.className, "methodName" to spec.methodName,
                "methodDescriptor" to spec.methodDescriptor, "fieldName" to spec.fieldName,
                "fieldType" to spec.fieldType, "anchorStrings" to spec.anchorStrings,
                "methodSignatures" to spec.methodSignatures, "expectedMatches" to spec.expectedMatches,
                "integers" to spec.integers, "values" to spec.values,
                "enabled" to spec.enabled, "description" to spec.description
            ) }
        )) + "\n"
        if (write) {
            file.parentFile.mkdirs()
            file.writeText(json)
        } else check(file.isFile && file.readText() == json) {
            "Stale version record: $file. Compile patches, then scripts/check-hook-profiles.sh --write"
        }
    }
    for (packageName in VersionHookRegistry.profiles.map { it.packageName }.distinct()) {
        val profiles = VersionHookRegistry.profiles.filter { it.packageName == packageName }
        val records = File(root, "docs/versions/$packageName").listFiles().orEmpty()
            .filter { it.extension == "json" }.map { it.nameWithoutExtension }.toSet()
        check(records == profiles.map { it.versionName }.toSet()) { "Stale or missing version records for $packageName" }
        val targets = VersionHookRegistry.compatibility(packageName).single().targets.orEmpty()
        check(targets.map { it.version } == profiles.map { it.versionName })
        check(targets.zip(profiles).all { (target, profile) ->
            val abis = if (packageName == "com.google.android.googlequicksearchbox") {
                setOf(SupportedAbi.ARM64_V8A)
            } else {
                SupportedAbi.values().toSet()
            }
            target.minSdk == profile.minSdk && profile.minSdk > 0 &&
                target.versionCodes == abis.associateWith { profile.versionCode.toInt() }
        }) { "Morphe must receive the exact supported APK versionCodes, SDKs and ABIs for $packageName" }
    }
    check(VersionHookRegistry.findProfile("com.google.android.apps.bard", "1.0.958859967") == null)
    val google = "com.google.android.googlequicksearchbox"
    check(VersionHookRegistry.findProfile(google, "17.54.18.ve.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.70.11.ve.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.72.17.ve.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.76.20.ve.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.78.14.ve.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.78.15.sa.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.80.18.ve.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.80.18.sa.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.80.19.ve.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.82.15.sa.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.82.15.ve.arm64") == null)
    check(VersionHookRegistry.findProfile(google, "17.82.19.ve.arm64") == null)
    val assistantTargets = VersionHookRegistry.compatibility(google, hook = HookId.GEMINI_ASSISTANT_ACTIVATION)
        .single().targets.orEmpty()
    check(assistantTargets.map { it.version } == VersionHookRegistry.profiles.filter {
        it.packageName == google
    }.map { it.versionName })
    val managedTargets = VersionHookRegistry.compatibility(google, hook = HookId.GEMINI_MANAGED_PROFILE_GATE)
        .single().targets.orEmpty().map { it.version }.toSet()
    check(managedTargets == VersionHookRegistry.profiles.filter {
        it.hooks[HookId.GEMINI_MANAGED_PROFILE_GATE]?.enabled == true
    }.map { it.versionName }.toSet())
    val lockedInputs = File(root, "config/inputs.sha256").readLines().filter { it.isNotBlank() }.associate {
        val parts = it.trim().split(Regex("\\s+")); parts[1] to parts[0]
    }
    check(lockedInputs.all { (file, sha) -> sha in declaredInputs[file].orEmpty() })
    val active = VersionHookRegistry.profiles.filter { profile ->
        profile.inputSha256.all { (file, sha) -> lockedInputs[file] == sha }
    }
    check(active.map { it.packageName }.toSet() == VersionHookRegistry.profiles.map { it.packageName }.toSet()) {
        "config/inputs.sha256 must select a complete recorded version for each app"
    }
    check(active.flatMap { it.inputSha256.entries }.associate { it.toPair() } == lockedInputs)
    println("Version profiles verified: exact versions/codes, unknown-version rejection, input hashes, JSON records")
}

// Small JSON writer for the deliberately limited record types; no runtime dependencies.
private fun quote(value: String): String = buildString {
    append('"')
    for (character in value) when (character) {
        '"' -> append("\\\"")
        '\\' -> append("\\\\")
        '\n' -> append("\\n")
        '\r' -> append("\\r")
        '\t' -> append("\\t")
        else -> if (character.code < 32) append("\\u%04x".format(character.code)) else append(character)
    }
    append('"')
}
private fun encodeJson(value: Any?, depth: Int = 0): String {
    val indent = "  ".repeat(depth)
    val child = "  ".repeat(depth + 1)
    return when (value) {
        null -> "null"
        is String -> quote(value)
        is Int, is Boolean -> value.toString()
        is Map<*, *> -> if (value.isEmpty()) "{}" else value.entries.joinToString(
            ",\n", "{\n", "\n$indent}"
        ) { child + quote(it.key as String) + ": " + encodeJson(it.value, depth + 1) }
        is List<*> -> if (value.isEmpty()) "[]" else value.joinToString(
            ",\n", "[\n", "\n$indent]"
        ) { child + encodeJson(it, depth + 1) }
        else -> error("Unsupported JSON record type: ${value.javaClass}")
    }
}
