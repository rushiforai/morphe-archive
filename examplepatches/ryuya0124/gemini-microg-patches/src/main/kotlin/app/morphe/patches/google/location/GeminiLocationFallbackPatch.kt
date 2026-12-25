package app.morphe.patches.google.location

import app.morphe.patches.google.microg.microgExtension
import app.morphe.patches.google.microg.microgProviderPatch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val FUTURE = "Lcom/google/common/util/concurrent/ListenableFuture;"
private const val CONTEXT = "Landroid/content/Context;"
private const val REQUEST = "Lcom/google/android/gms/location/CurrentLocationRequest;"
private const val STATUS = "Lcom/google/android/gms/common/api/Status;"
private const val LOCATION_SERVICE = "com.google.android.location.internal.GoogleLocationManagerService.START"

private fun isLocationService(instruction: Instruction) =
    ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == LOCATION_SERVICE

val geminiLocationFallbackPatch = bytecodePatch(
    name = "Gemini location fallback",
    description = "Uses microG for location and checks for a newer Android fix when permitted. Keeps chat usable if location is unavailable.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox", hook = HookId.GEMINI_LOCATION_FALLBACK))
    dependsOn(microgProviderPatch)
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream(microgExtension("gemini-location.bin")))
    })

    execute {
        val spec = VersionHookRegistry.target(HookId.GEMINI_LOCATION_FALLBACK, packageMetadata)
        val fetcher = mutableClassDefBy(classDefBy(requireNotNull(spec.className))).methods.single { spec.matches(it) }
        val instructions = fetcher.instructions.toList()
        check(instructions.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "LocationFetcher.fetchFreshLocation"
        })
        val index = instructions.indices.single {
            val call = (instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
            instructions[it].opcode == Opcode.INVOKE_VIRTUAL &&
                call?.toString() == spec.value("locationCall")
        }
        check(instructions[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val call = (instructions[index] as ReferenceInstruction).reference as MethodReference
        val registers = instructions[index] as FiveRegisterInstruction
        check(call.returnType == FUTURE && call.parameterTypes.takeLast(2) == listOf("I", REQUEST))
        check(call.parameterTypes.size == 3 && registers.registerCount == 4)

        val oracle = mutableClassDefBy(classDefBy(call.definingClass))
        val context = oracle.fields.single { it.type == CONTEXT && !AccessFlags.STATIC.isSet(it.accessFlags) }
        check(context.name == spec.fieldName && context.type == spec.fieldType)
        val exception = classDefBy(spec.value("exception"))
        val status = exception.fields.single { it.name == spec.value("exceptionStatus") && it.type == STATUS }
        val code = classDefBy(STATUS).fields.single { it.name == spec.value("statusCode") && it.type == "I" }
        check(AccessFlags.PUBLIC.isSet(status.accessFlags) && AccessFlags.PUBLIC.isSet(code.accessFlags))

        val name = "morpheFetchGeminiNetworkLocation"
        check(oracle.methods.none { it.name == name })
        val parameters = listOf(oracle.type) + call.parameterTypes.map(CharSequence::toString)
        val helper = MutableMethod(ImmutableMethod(
            oracle.type, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
            FUTURE, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
            emptySet(), emptySet(), ImmutableMethodImplementation(9, emptyList(), emptyList(), emptyList())
        ))
        helper.addInstructions(0, """
            invoke-virtual {p0, p1, p2, p3}, $call
            move-result-object v0
            iget-object v1, p0, $context
            const-class v2, ${exception.type}
            const-string v3, "${status.name}"
            const-string v4, "${code.name}"
            invoke-static {v0, v1, v2, v3, v4}, Lapp/geminipatch/extension/GeminiLocationFallback;->wrap(Ljava/lang/Object;Landroid/content/Context;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $FUTURE
            return-object v0
        """.trimIndent())
        oracle.methods.add(helper)
        val args = listOf(registers.registerC, registers.registerD, registers.registerE, registers.registerF)
        fetcher.replaceInstruction(index, "invoke-static {${args.joinToString { "v$it" }}}, ${oracle.type}->$name(${parameters.joinToString("")})$FUTURE")
        VersionHookRegistry.logHook(HookId.GEMINI_LOCATION_FALLBACK, "profile", "fresh location future hooked")
        // Normal chat reads the last fix through a separate coroutine. Keep its permission,
        // coarse-location and car paths intact, including the handling of absent results.
        val owner = mutableClassDefBy(classDefBy(requireNotNull(spec.className)))
        val last = owner.methods.singleOrNull { candidate ->
            candidate.implementation != null && candidate.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "LocationFetcher.getLocation"
            }
        }
        if (last != null) {
            val body = last.instructions.toList()
            val cast = body.indices.singleOrNull { i ->
                body[i].opcode == Opcode.CHECK_CAST &&
                    (body[i] as ReferenceInstruction).reference.toString() == "Landroid/location/Location;"
            }
            if (cast != null) {
                val r = (body[cast] as OneRegisterInstruction).registerA
                last.addInstructions(cast + 1, """
                    invoke-static/range {v$r .. v$r}, Lapp/geminipatch/extension/GeminiLocationFallback;->newer(Landroid/location/Location;)Landroid/location/Location;
                    move-result-object v$r
                """.trimIndent())
                VersionHookRegistry.logHook(HookId.GEMINI_LOCATION_FALLBACK, "last", "last location freshness check installed")
            }
        }

        // The name of the service identifies the client, whatever its class is called in this version.
        val client = classDefByStrings(LOCATION_SERVICE).singleOrNull()
        if (client == null) {
            VersionHookRegistry.logHook(HookId.GEMINI_LOCATION_FALLBACK, "service", "no single location client, only the fallback is used")
            return@execute
        }
        val startAction = mutableClassDefBy(client).methods.single { method -> method.implementation != null && method.instructions.any(::isLocationService) }
        val start = startAction.instructions.indexOfFirst(::isLocationService)
        val action = (startAction.getInstruction(start) as OneRegisterInstruction).registerA
        startAction.addInstructions(start + 1, """
            invoke-static/range {v$action .. v$action}, Lapp/geminipatch/extension/GeminiLocationFallback;->serviceAction(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$action
        """.trimIndent())
        VersionHookRegistry.logHook(HookId.GEMINI_LOCATION_FALLBACK, "service", "microG location service connected")
    }
}
