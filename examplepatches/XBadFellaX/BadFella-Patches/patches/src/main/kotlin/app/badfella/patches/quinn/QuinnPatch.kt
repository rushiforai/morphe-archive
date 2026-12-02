package app.badfella.patches.quinn

import app.badfella.patches.util.commitAll
import app.badfella.patches.util.loadDexHandles
import app.badfella.patches.util.resolveUniqueClass
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val CAPTURE_PROTECTION_TYPE = "Lcom/captureprotection/CaptureProtectionModule;"
private const val PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"

@Suppress("unused")
val quinnPremiumPatch = resourcePatch(
    name = "Quinn Premium features",
    description = "Enables local subscription entitlement (login required) for unlimited listening and downloads, and removes screen-recording and capture-protection restrictions.",
) {
    compatibleWith(Compatibility(
        name = "Quinn",
        packageName = "com.quinn.android",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1A1A1A,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Any version (experimental). Every patch verifies its own anchors.",
            ),
            AppTarget(
                version = "4.5.12",
                versionCode = 799,
                description = "Version 4.5.12, build 799.",
            ),
        ),
    ))
    execute {
        val bundle = get("assets/index.android.bundle")
        bundle.writeBytes(patchQuinnBundle(bundle.readBytes()))

        val dexes = loadDexHandles(this)
        val (handle, cls) = dexes.resolveUniqueClass(CAPTURE_PROTECTION_TYPE)
        var patchedPrevent = 0
        var patchedRecording = 0
        var patchedListener = 0

        val methods = cls.methods.map { method ->
            val params = method.parameterTypes.map { it.toString() }
            when {
                method.name == "prevent" && params == listOf(PROMISE_TYPE) -> {
                    patchedPrevent++
                    resolvePromiseBooleanMethod(method, "TRUE")
                }
                method.name == "isScreenRecording" && params == listOf(PROMISE_TYPE) -> {
                    patchedRecording++
                    resolvePromiseBooleanMethod(method, "FALSE")
                }
                method.name == "addListener" && params == listOf("Ljava/lang/String;") -> {
                    patchedListener++
                    ImmutableMethod(
                        method.definingClass,
                        method.name,
                        method.parameters,
                        method.returnType,
                        method.accessFlags,
                        method.annotations,
                        method.hiddenApiRestrictions,
                        ImmutableMethodImplementation(2, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), emptyList(), emptyList()),
                    )
                }
                else -> method
            }
        }

        check(patchedPrevent == 1 && patchedRecording == 1 && patchedListener == 1) {
            "Quinn CaptureProtectionModule methods changed (prevent=$patchedPrevent, isScreenRecording=$patchedRecording, addListener=$patchedListener)"
        }

        handle.replaceClass(
            cls,
            ImmutableClassDef(
                cls.type,
                cls.accessFlags,
                cls.superclass,
                cls.interfaces,
                cls.sourceFile,
                cls.annotations,
                cls.fields,
                methods,
            ),
        )
        dexes.commitAll()
    }
}

private fun resolvePromiseBooleanMethod(method: com.android.tools.smali.dexlib2.iface.Method, fieldName: String): ImmutableMethod {
    val instructions = listOf(
        ImmutableInstruction21c(
            Opcode.SGET_OBJECT,
            0,
            ImmutableFieldReference("Ljava/lang/Boolean;", fieldName, "Ljava/lang/Boolean;"),
        ),
        ImmutableInstruction35c(
            Opcode.INVOKE_INTERFACE,
            2,
            2, 0, 0, 0, 0,
            ImmutableMethodReference(PROMISE_TYPE, "resolve", listOf("Ljava/lang/Object;"), "V"),
        ),
        ImmutableInstruction10x(Opcode.RETURN_VOID),
    )
    return ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(3, instructions, emptyList(), emptyList()),
    )
}
