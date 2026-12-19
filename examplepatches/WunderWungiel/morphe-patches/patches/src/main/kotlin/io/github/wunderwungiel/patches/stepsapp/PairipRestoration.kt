package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.*
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.io.ByteArrayInputStream

internal object PairipRestoration {
    fun apply(asset: ByteArray, classBy: (String) -> MutableClass) {
        val values = PairipStrings.recover(asset)
        val recovered = DexBackedDexFile.fromInputStream(Opcodes.getDefault(),
            ByteArrayInputStream(PairipStrings.recoverDex(asset)))
        val holders = values.map { (type, fields) ->
            val owner = classBy(type)
            if (owner.methods.isNotEmpty() || owner.staticFields.map { it.name }.toSet() != fields.keys ||
                owner.fields.count() != fields.size || owner.fields.any { it.type != "Ljava/lang/String;" || it.initialValue != null }) {
                throw PatchException("StepsApp protected string holder differs from the analyzed build: $type")
            }
            owner to fields
        }
        val lifecycle = recovered.classes.flatMap { it.methods }.map { target ->
            if (!target.definingClass.contains("\$c202006") ||
                target.accessFlags and AccessFlags.STATIC.value == 0 || target.parameterTypes.isEmpty()) {
                throw PatchException("Unexpected embedded StepsApp lifecycle method.")
            }
            val owner = classBy(target.definingClass.substringBefore("\$c202006") + ";")
            val method = owner.exactMethod(target.name, target.parameterTypes.drop(1).map(CharSequence::toString), target.returnType)
            if (method.implementation?.instructions?.none { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    reference?.type == "Ljava/lang/reflect/Method;"
                } != false) {
                throw PatchException("StepsApp lifecycle method is not the analyzed reflection wrapper.")
            }
            Triple(owner, method, target)
        }
        if (lifecycle.size != 11) throw PatchException("Expected eleven protected StepsApp lifecycle methods.")
        val checks = listOf(
            Triple("Lcom/pairip/StartupLauncher;", "launch", emptyList()),
            Triple("Lcom/pairip/VMRunner;", "<clinit>", emptyList()),
            Triple("Lcom/pairip/SignatureCheck;", "verifyIntegrity", listOf("Landroid/content/Context;")),
            Triple("Lcom/pairip/licensecheck/LicenseClient;", "initializeLicenseCheck", emptyList()),
        ).map { (type, name, parameters) ->
            val owner = classBy(type)
            val method = owner.exactMethod(name, parameters, "V")
            if (method.implementation == null) throw PatchException("Missing StepsApp protection entry body.")
            owner to method
        }
        holders.forEach { (owner, fields) ->
            val body = MutableMethodImplementation(1)
            owner.staticFields.forEach { field ->
                body.addInstruction(BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 0, ImmutableStringReference(fields.getValue(field.name))))
                body.addInstruction(BuilderInstruction21c(Opcode.SPUT_OBJECT, 0, field))
            }
            body.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
            owner.methods.add(ImmutableMethod(owner.type, "<clinit>", emptyList(), "V",
                AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value, null, null, body).toMutable())
        }
        lifecycle.forEach { (owner, method, target) ->
            val count = target.parameterTypes.size
            val body = MutableMethodImplementation(count + 1)
            body.addInstruction(BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 1, count, target))
            if (target.returnType == "V") body.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
            else {
                body.addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0))
                body.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
            }
            owner.replaceBody(method, body)
        }
        checks.forEach { (owner, method) ->
            val body = MutableMethodImplementation(method.implementation!!.registerCount)
            body.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
            owner.replaceBody(method, body)
        }
    }
}
