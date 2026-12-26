package app.noam.patches.bump.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.key
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.stringReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val LOCATION = "Landroid/location/Location;"
private const val LONG_CLICK_LISTENER = "com.google.android.gms.maps.internal.IOnMapLongClickListener"

@Suppress("unused")
val fakeLocationPatch = bytecodePatch(
    name = "Fake my location",
    description = "Adds a switch in Noam's Patches. When it's on, friends see you at a spot you pick instead of " +
        "where you really are. Hold a spot on Bump's map to pick it. It doesn't use a mock location app, so Bump " +
        "doesn't mark the location as faked.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("fakeLocation")

        // The enum of the marks Bump puts on a faked location (OS_MOCK_FLAG and the others).
        val marks = findMethods { _, method, code ->
            method.name == "<clinit>" && code.any { it.stringReference == "OS_MOCK_FLAG" }
        }.map { it.type }.distinct().singleOrNull() ?: throw PatchException("No mock location marks found")

        // The one method that turns an Android location into the record Bump sends, marks included.
        val converter = findMethods { _, method, code ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map { it.toString() } == listOf(LOCATION) &&
                code.any { it.methodReference?.let { ref -> ref.definingClass == LOCATION && ref.name == "getLatitude" } == true } &&
                code.any {
                    it.opcode == Opcode.SGET_OBJECT &&
                        ((it as ReferenceInstruction).reference as FieldReference).definingClass == marks
                }
        }.singleOrNull() ?: throw PatchException("No location converter found")

        mutable(converter).addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, ${Constants.FAKE_LOCATION}->apply($LOCATION)$LOCATION
                move-result-object p0
            """,
        )

        // A long press on Bump's map asks whether to put the location there. Bump sets no long-press listener
        // (maps-compose only adds one when the app passes onMapLongClick), so each new map gets ours. Ours is
        // the SDK's own listener stub, made without the maps-compose callback it normally forwards to.
        val stub = findMethods { _, method, code ->
            method.name == "<init>" && method.parameterTypes.size == 2 &&
                method.parameterTypes.first().toString() != "Landroid/os/IBinder;" &&
                code.any { it.stringReference == LONG_CLICK_LISTENER }
        }.singleOrNull()?.type ?: throw PatchException("No map long-press listener found")
        val stubClass = classDefBy(stub)
        val stubInit = stubClass.methods.single { it.name == "<init>" }
        val map = stubInit.parameterTypes[0].toString()
        val listenerInterface = stubClass.interfaces.singleOrNull { type ->
            classDefBy(type).methods.any { it.parameterTypes.size == 1 }
        } ?: throw PatchException("No listener interface on $stub")
        val pressMethod = classDefBy(listenerInterface).methods.single()

        // The map's delegate method that takes that listener (other delegates take it too).
        val delegateTypes = classDefBy(map).fields.map { it.type }.toSet()
        val setter = findMethods { _, _, code ->
            code.any { instruction ->
                instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    instruction.methodReference?.parameterTypes?.map { it.toString() } == listOf(listenerInterface)
            }
        }.flatMap { found ->
            classDefBy(found.type).methods.single { it.key() == found.key }.code().mapNotNull { instruction ->
                instruction.methodReference?.takeIf {
                    instruction.opcode == Opcode.INVOKE_INTERFACE && it.parameterTypes.map { type -> type.toString() } == listOf(listenerInterface)
                }
            }
        }.filter { it.definingClass in delegateTypes }.map { it.definingClass to it.name }.distinct().singleOrNull()
            ?: throw PatchException("No single map method takes $listenerInterface")

        mutableClassDefBy(map).methods.single { it.name == "<init>" }.apply {
            if (parameterTypes.map { it.toString() } != listOf(setter.first)) throw PatchException("$map is not made from its delegate alone")
            val end = code().indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(end, "invoke-static/range { p0 .. p1 }, ${Constants.MAP_PICK}->attach(Ljava/lang/Object;Ljava/lang/Object;)V")
        }

        mutableClassDefBy(stub).methods.single { it.name == pressMethod.name && it.parameterTypes == pressMethod.parameterTypes }.apply {
            val latLng = parameterTypes.single().toString()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p1 }, ${Constants.MAP_PICK}->longPress(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, $latLng
                    if-nez p1, :noam_forward
                    return-void
                """,
                ExternalLabel("noam_forward", getInstruction(0)),
            )
        }

        val names = mapOf("listenerClass" to stub.removePrefix("L").removeSuffix(";").replace('/', '.'), "setterName" to setter.second)
        names.forEach { (method, value) ->
            mutableClassDefBy(Constants.MAP_PICK).methods.single { it.name == method }
                .replaceInstruction(0, "const-string v0, \"$value\"")
        }
    }
}
