package app.zaxor.patches.maps.ui.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.zaxor.patches.maps.ui.SHAPES
import app.zaxor.patches.maps.ui.markPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

/**
 * Car-side features that Google ships switched off, exposed as an "Android Auto" page in the
 * extension's Customization screen and read **at runtime**.
 *
 * Every switch is a `Shapes` boolean that `Shapes.wrap` refreshes from preferences at each Activity
 * attach, the same rail `HIDE_ADS` uses. The patch installs a read where the value is consumed:
 *
 * - satellite switches: Maps' own settings getter is `settings.V(bace.<flag>, false)`. Replacing the
 *   literal `false` with `sget-boolean vX, Shapes->CAR_SATELLITE:Z` keeps it a fallback, so a value
 *   the user set in Maps still wins, and no restart is needed to change it.
 * - navatar: the controller's private guard decides whether a car screen may see the avatar. A runtime
 *   test in front of it keeps Google's behaviour when the switch is off.
 *
 * These are convenience switches, not new capabilities: satellite imagery still needs the server
 * tiles the app already requests, navatars still need the model assets Maps fetched for the account,
 * and none of this touches Maps' entitlement checks.
 */
@Suppress("unused")
val androidAutoOptionsPatch = bytecodePatch(
    name = "Android Auto options",
    description = "Adds an Android Auto page to the Customization screen: satellite view in the car, " +
        "restoring satellite view on startup, and keeping your navatar on car screens. All three are read " +
        "live, so changing one takes effect without repatching, and Maps' own settings stay the fallback. " +
        "Nothing here changes Maps' entitlements or downloads extra content.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    // The switches live in the extension and are read from its Shapes class; activityContextHookPatch wires Shapes.wrap().
    dependsOn(sharedExtensionPatch, app.zaxor.patches.maps.ui.activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markPatched("carOptionsPatched")

        /**
         * Resolve the static preference-key field whose `<clinit>` assigns [keyName] (e.g. `"car_satellite"`).
         * Structural across Maps versions so obfuscated holder/key names never break compatibility.
         */
        fun resolvePrefKeyField(keyName: String): FieldReference {
            var resolved: FieldReference? = null
            classDefForEach { cls ->
                if (resolved != null || ownExtensionClass(cls.type)) return@classDefForEach
                if (cls.staticFields.count() < 50) return@classDefForEach
                val ins = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
                    ?: return@classDefForEach
                for (i in ins.indices) {
                    if (ins[i].opcode == Opcode.CONST_STRING &&
                        ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == keyName
                    ) {
                        val sput = (i + 1 until minOf(ins.size, i + 6)).firstOrNull { ins[it].opcode == Opcode.SPUT_OBJECT }
                        if (sput != null) {
                            resolved = (ins[sput] as ReferenceInstruction).reference as FieldReference
                            break
                        }
                    }
                }
            }
            return resolved ?: throw PatchException("Android Auto options: preference key '$keyName' not found")
        }

        /**
         * Hooks `settings.get(keyField, false)` sites to fall back to [shapesField] at runtime.
         * Supports both inline `const/4 vR, 0x0` default arguments and hoisted zero registers.
         */
        fun readSwitchAtDefaultSites(keyField: FieldReference, shapesField: String): Int {
            var changed = 0
            val expectedParams = listOf(keyField.type, "Z")
            classDefForEach { classDef ->
                if (ownExtensionClass(classDef.type) || classDef.type == keyField.definingClass) return@classDefForEach
                for (method in classDef.methods) {
                    val code = method.implementation?.instructions?.toList() ?: continue
                    // Pair(index, isInlineConst), deduplicated by instruction index.
                    val sites = mutableListOf<Pair<Int, Boolean>>()
                    val seenIndices = HashSet<Int>()
                    for (i in 0 until code.size - 2) {
                        val read = code[i] as? ReferenceInstruction ?: continue
                        if (read.opcode != Opcode.SGET_OBJECT) continue
                        val flag = read.reference as? FieldReference ?: continue
                        if (flag.definingClass != keyField.definingClass || flag.name != keyField.name) continue
                        val next = code[i + 1]
                        if (next.opcode == Opcode.CONST_4 && (next as NarrowLiteralInstruction).narrowLiteral == 0) {
                            val call = code[i + 2] as? ReferenceInstruction ?: continue
                            if (call.opcode != Opcode.INVOKE_INTERFACE) continue
                            val getter = call.reference as? MethodReference ?: continue
                            if (getter.returnType == "Z" && getter.parameterTypes.map(CharSequence::toString) == expectedParams &&
                                seenIndices.add(i + 1)
                            ) {
                                sites += (i + 1) to true
                            }
                        } else {
                            // Hoisted zero register (e.g. Laixu.run / Laixx.g in 26.44, Lajfa.run in 26.47).
                            val invokeIdx = (i + 1 until minOf(code.size - 2, i + 4)).firstOrNull { j ->
                                code[j].opcode == Opcode.INVOKE_INTERFACE &&
                                    ((code[j] as ReferenceInstruction).reference as? MethodReference)?.let { getter ->
                                        getter.returnType == "Z" && getter.parameterTypes.map(CharSequence::toString) == expectedParams
                                    } == true &&
                                    code[j + 1].opcode == Opcode.MOVE_RESULT
                            }
                            if (invokeIdx != null && invokeIdx + 2 < code.size && seenIndices.add(invokeIdx + 1)) {
                                sites += (invokeIdx + 1) to false
                            }
                        }
                    }
                    if (sites.isEmpty()) continue
                    val mutable = mutableClassDefBy(classDef.type).methods.single {
                        it.name == method.name && it.returnType == method.returnType &&
                            it.parameterTypes.map(CharSequence::toString) ==
                            method.parameterTypes.map(CharSequence::toString)
                    }
                    for ((index, isInlineConst) in sites.asReversed()) {
                        val register = (code[index] as OneRegisterInstruction).registerA
                        if (isInlineConst) {
                            mutable.replaceInstruction(index, "sget-boolean v$register, $SHAPES->$shapesField:Z")
                        } else {
                            val after = mutable.getInstruction(index + 1)
                            mutable.addInstructionsWithLabels(
                                index + 1,
                                """
                                    if-nez v$register, :zaxor_aa_keep
                                    sget-boolean v$register, $SHAPES->$shapesField:Z
                                """.trimIndent(),
                                ExternalLabel("zaxor_aa_keep", after),
                            )
                        }
                        changed++
                    }
                }
            }
            return changed
        }

        val carSatKey = resolvePrefKeyField("car_satellite")
        val satStartupKey = resolvePrefKeyField("satellite_on_at_startup")
        val satellite = readSwitchAtDefaultSites(carSatKey, "CAR_SATELLITE")
        if (satellite == 0) throw PatchException("car satellite setting has no read site any more")
        val startup = readSwitchAtDefaultSites(satStartupKey, "SATELLITE_STARTUP")
        if (startup == 0) throw PatchException("satellite-on-startup setting has no read site any more")
        println("Android Auto options: runtime switches at $satellite car-satellite and $startup startup sites")

        // The navatar controller's private guard: 26.49 Lvrp;->u(Lckpk;)Z (+ Lvrq;->y), 26.47 Lvot;->u, 26.44 Lvok;->u.
        val guards = listOf(
            Triple("Lvrp;", "u", "Lckpk;"),
            Triple("Lvrq;", "y", "Lckpk;"),
            Triple("Lvot;", "u", "Lckmg;"),
            Triple("Lvok;", "u", "Lckbl;"),
        ).mapNotNull { (owner, methodName, mode) ->
            val cls = classDefByOrNull(owner) ?: return@mapNotNull null
            val raw = cls.methods.singleOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == methodName && it.parameterTypes.map(CharSequence::toString) == listOf(mode) &&
                    it.returnType == "Z"
            } ?: return@mapNotNull null
            val mut = mutableClassDefBy(owner).methods.single {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == raw.name && it.parameterTypes.map(CharSequence::toString) == listOf(mode) &&
                    it.returnType == "Z"
            }
            owner to mut
        }
        if (guards.isEmpty()) throw PatchException("the Android Auto navatar guard has no known read site")
        for ((owner, method) in guards) {
            if (method.implementation!!.registerCount - method.parameterTypes.size - 1 < 1) {
                throw PatchException("$owner navatar guard has no local register")
            }
            val original = method.getInstruction(0)
            method.addInstructionsWithLabels(
                0,
                """
                    sget-boolean v0, $SHAPES->NAVATAR_KEEP:Z
                    if-eqz v0, :keep_native
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("keep_native", original),
            )
            println("Android Auto options: navatar switch at $owner->${method.name}")
        }
    }
}
