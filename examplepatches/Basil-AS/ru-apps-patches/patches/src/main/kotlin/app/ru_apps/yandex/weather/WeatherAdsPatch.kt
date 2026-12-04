package app.ru_apps.yandex.weather

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.privacy.patches.vpn.appInterfaceHash
import app.shared.intConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil

/** Complete method identity, operands, branches, register count and try regions. */
internal data class WeatherMethodGuard(val descriptor: String, val size: Int, val sha256: String)

internal data class WeatherBooleanGate(
    val guard: WeatherMethodGuard,
    val index: Int,
    val field: String,
)

internal fun Method.requireWeatherMethod(guard: WeatherMethodGuard) {
    require(ReferenceUtil.getMethodDescriptor(this) == guard.descriptor) { "Weather method identity changed" }
    require(implementation?.instructions?.count() == guard.size) { "Weather method size changed" }
    require(appInterfaceHash(0, guard.size - 1) == guard.sha256) {
        "Weather fingerprint changed for ${guard.descriptor}; refusing an unverified build"
    }
}

/** Only an existing Boolean field read may become the existing disabled branch. */
internal fun Method.prepareWeatherGate(spec: WeatherBooleanGate): Int {
    requireWeatherMethod(spec.guard)
    val instruction = implementation!!.instructions.elementAt(spec.index)
    val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
    require(instruction.opcode == Opcode.IGET_BOOLEAN && field != null && field.type == "Z" &&
        ReferenceUtil.getFieldDescriptor(field) == spec.field) { "Weather Boolean gate changed" }
    return (instruction as TwoRegisterInstruction).registerA
}

internal val currentWeatherGates = listOf(
    WeatherBooleanGate(
        WeatherMethodGuard("Ltq;->isEnabled()Z", 29,
            "934015fc7320ecbd9e9dde7b2bf9f1c8c4a75e2f91109d703ed5bdb7700bdde8"),
        4, "Lew;->e:Z",
    ),
    // R8 inlined the same test into this suspend lambda. Patching only isEnabled
    // leaves AdManager.h/i able to load both primary and fallback advertisements.
    WeatherBooleanGate(
        WeatherMethodGuard("Lsq;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;", 32,
            "65bfddc781fadb845cc38b3f3af6af15c5f6e750782d6dce1f2bb2babcd508f1"),
        9, "Lew;->e:Z",
    ),
    WeatherBooleanGate(
        WeatherMethodGuard("Lcd8;->invoke(Ljava/lang/Object;)Ljava/lang/Object;", 20,
            "d339ef344e68bc4f67f4d03e446dc20239c4ed7ddb7a7c72dc807479c5b0232b"),
        7, "Lzv;->a:Z",
    ),
)

internal val legacyWeatherGuards = listOf(
    WeatherMethodGuard("LT7;-><init>(LPS2;Z)V", 6,
        "aee3e840f4ca663e4d65b757590ec0c2e11a4c196756f548b07e73241eca3da9"),
    WeatherMethodGuard("LT7;->a(LBY;)Ljava/lang/Object;", 66,
        "d8bdba7a350f6161ce2f7c3d2913e0dba63c6d1c4ff11fb17a8a5ff09a1baca3"),
    WeatherMethodGuard("LT7\$a\$a;->emit(Ljava/lang/Object;LyY;)Ljava/lang/Object;", 46,
        "239514bf3b39c8757daee100386f8ec114e96279b207b0733329d1174d38ce47"),
)

@Suppress("unused")
val disableYandexWeatherAdsPatch = bytecodePatch(
    name = "Disable Yandex Weather ads",
    description = "Uses the built-in ads-disabled flag in Weather 25.8.20, or the native-ad and web-map " +
        "configuration gates in 26.11.32. Pins complete method fingerprints and preserves coroutine, " +
        "callback and no-ad handling. Experimental; other Yandex apps are not covered.",
    default = false,
) {
    compatibleWith(Compatibility(
        packageName = "ru.yandex.weatherplugin",
        name = "Yandex Weather",
        targets = listOf(
            AppTarget(version = "25.8.20", versionCode = 250080020, minSdk = 26, isExperimental = true),
            AppTarget(version = "26.11.32", versionCode = 260110032, minSdk = 26, isExperimental = true),
        ),
    ))
    execute {
        require(packageMetadata.packageName == "ru.yandex.weatherplugin") { "Unsupported Weather package" }
        val legacy = when (packageMetadata.versionName to packageMetadata.versionCode) {
            "25.8.20" to "250080020" -> true
            "26.11.32" to "260110032" -> false
            else -> throw PatchException("Unsupported Weather version; both versionName and versionCode must match")
        }
        fun findMethod(guard: WeatherMethodGuard): Method {
            val clazz = classDefByOrNull(guard.descriptor.substringBefore("->"))
                ?: throw PatchException("Weather class is missing: ${guard.descriptor}")
            return clazz.methods.singleOrNull { ReferenceUtil.getMethodDescriptor(it) == guard.descriptor }
                ?: throw PatchException("Weather method is missing or ambiguous: ${guard.descriptor}")
        }
        if (legacy) {
            // Validate the constructor and BOTH consumers before changing the
            // built-in isAdvertDisabled flag. Never stub or skip the constructor.
            val verified = legacyWeatherGuards.map { guard ->
                findMethod(guard).also { it.requireWeatherMethod(guard) }
            }
            val original = verified.first()
            val write = original.implementation!!.instructions.elementAt(4)
            val field = (write as? ReferenceInstruction)?.reference as? FieldReference
            require(write.opcode == Opcode.IPUT_BOOLEAN && field != null &&
                ReferenceUtil.getFieldDescriptor(field) == "LT7;->b:Z") { "Weather disabled flag changed" }
            val register = (write as TwoRegisterInstruction).registerA
            val method = mutableClassDefBy(classDefByOrNull(original.definingClass)!!).methods.single {
                ReferenceUtil.getMethodDescriptor(it) == legacyWeatherGuards.first().descriptor
            }
            method.addInstructions(4, intConstant(register, 1))
            println("Disable Yandex Weather ads: enabled the verified legacy ads-disabled flag")
        } else {
            // Resolve and validate every method before the first mutation. A
            // changed native or map gate rejects the whole profile.
            val prepared = currentWeatherGates.map { spec ->
                val original = findMethod(spec.guard)
                Triple(original, spec, original.prepareWeatherGate(spec))
            }
            prepared.forEach { (original, spec, register) ->
                val method = mutableClassDefBy(classDefByOrNull(original.definingClass)!!).methods.single {
                    ReferenceUtil.getMethodDescriptor(it) == spec.guard.descriptor
                }
                method.replaceInstruction(spec.index, intConstant(register))
                if (spec.guard.descriptor == "Lcd8;->invoke(Ljava/lang/Object;)Ljava/lang/Object;") {
                    // This mapper also has a null-config branch (const null;
                    // return-object). Null otherwise omits hide_ads completely.
                    // Return its existing AdsDisabled singleton in that branch,
                    // so map suppression does not require a downloaded config.
                    // The complete mapper was already verified before editing.
                    method.replaceInstruction(5, "sget-object v2, Lyv\$a;->a:Lyv\$a;")
                }
            }
            println("Disable Yandex Weather ads: disabled 2 native gates and 1 web-map gate")
        }
    }
}
