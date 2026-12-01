package app.rvzo.patches.twitter.refreshlimit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.rvzo.patches.twitter.settings.settingsPatch
import app.rvzo.patches.twitter.shared.Constants.COMPATIBILITY_X
import app.rvzo.patches.twitter.shared.Constants.EXTENSION_PACKAGE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/twitter/RefreshLimit;"
private const val URT_REPOSITORY_PACKAGE = "Lcom/x/repositories/urt/"
private const val ENUM = "Ljava/lang/Enum;"
private const val LIST = "Ljava/util/List;"
private const val FLOW_PACKAGE = "Lkotlinx/coroutines/flow/"

// X's request type enum (com.x.models.timelines.d in 12.46.1). Enum names are not obfuscated.
private object RequestTypeEnumFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("PULL_TO_REFRESH"),
        string("VIEWPORT_AWARE_AUTO_REFRESH"),
        string("OLDER_THAN"),
    ),
)

@Suppress("unused")
val homeRefreshLimitPatch = patch(
    name = "Limit home timeline refreshes",
    description = "Adds a cooldown between home timeline refreshes and limits how many older " +
        "pages can load after each refresh. Change the limits in \"RVZO6 settings\" " +
        "(long-press the X icon).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_X)
    dependsOn(settingsPatch)

    execute {
        val requestType = RequestTypeEnumFingerprint.classDef.type

        // The URT timeline repository method that starts a request:
        // (requestType, cursor) -> void, in com.x.repositories.urt (h0.B in 12.46.1).
        val candidates = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith(URT_REPOSITORY_PACKAGE)) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.implementation != null && method.returnType == "V" &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString() == requestType &&
                    method.parameterTypes[1].toString().startsWith("L")
                ) {
                    candidates += classDef to method
                }
            }
        }
        val (repositoryOriginal, requestOriginal) = candidates.singleOrNull()
            ?: throw PatchException(
                "Expected one URT repository request method, found ${candidates.size}: " +
                    candidates.joinToString { "${it.first.type}->${it.second.name}" },
            )
        val repository = mutableClassDefBy(repositoryOriginal.type)
        val requestMethod = repository.methods.single {
            it.name == requestOriginal.name && it.parameterTypes == requestOriginal.parameterTypes
        }

        // The timeline type getter: no parameters, returns an enum (com.x.models.timelines.u).
        val timelineGetter = repository.methods.filter { method ->
            method.parameterTypes.isEmpty() && method.returnType.startsWith("L") &&
                classDefByOrNull(method.returnType)?.superclass == ENUM
        }.singleOrNull() ?: throw PatchException("Could not find the repository timeline type getter")
        val timelineEnum = classDefByOrNull(timelineGetter.returnType)!!
        val timelineNames = timelineEnum.fields.map { it.name }.toSet()
        listOf("FOR_YOU", "FOLLOWING").filter { it !in timelineNames }.let { missing ->
            if (missing.isNotEmpty()) throw PatchException("Timeline enum misses: $missing")
        }

        // The timeline data flow getter: no parameters, returns a flow interface, reads exactly one
        // repository field whose class implements that interface directly, and the interface has
        // exactly one List getter (the replay cache). Same rules as Piko's NewX refresh patch.
        data class DataGetter(val method: Method, val listGetter: Method, val isInterface: Boolean)
        val dataGetters = repository.methods.mapNotNull { method ->
            val flowType = method.returnType
            if (method.parameterTypes.isNotEmpty() || !flowType.startsWith(FLOW_PACKAGE)) return@mapNotNull null
            val fieldReads = method.implementation?.instructions
                ?.filter { it.opcode == Opcode.IGET_OBJECT }
                ?.mapNotNull { it.getReference<FieldReference>() }
                ?.filter { it.definingClass == repository.type }
                ?.distinctBy { it.name }
                .orEmpty()
            val field = fieldReads.singleOrNull() ?: return@mapNotNull null
            val fieldClass = classDefByOrNull(field.type) ?: return@mapNotNull null
            if (flowType !in fieldClass.interfaces) return@mapNotNull null
            val flowClass = classDefByOrNull(flowType) ?: return@mapNotNull null
            val listGetter = flowClass.methods.filter {
                it.parameterTypes.isEmpty() && it.returnType == LIST
            }.singleOrNull() ?: return@mapNotNull null
            DataGetter(method, listGetter, AccessFlags.INTERFACE.isSet(flowClass.accessFlags))
        }
        val dataGetter = dataGetters.singleOrNull()
            ?: throw PatchException("Expected one timeline data flow getter, found ${dataGetters.size}")

        val registerCount = requestMethod.implementation!!.registerCount
        val requestRegister = registerCount - 2 // p1 (p0 is this, p2 is the cursor).
        if (registerCount - 3 < 2 || requestRegister > 15) {
            throw PatchException("Unexpected registers in the repository request method")
        }
        val flowType = dataGetter.method.returnType
        val invokeList = if (dataGetter.isInterface) "invoke-interface" else "invoke-virtual"

        // Ask the extension before the request starts. A blocked request returns before the
        // repository sets its loading state, so no spinner starts.
        requestMethod.addInstructionsWithLabels(
            0,
            """
            invoke-virtual {p0}, ${repository.type}->${timelineGetter.name}()${timelineGetter.returnType}
            move-result-object v0
            invoke-virtual {p0}, ${repository.type}->${dataGetter.method.name}()$flowType
            move-result-object v1
            $invokeList {v1}, $flowType->${dataGetter.listGetter.name}()$LIST
            move-result-object v1
            invoke-static {v0, v$requestRegister, v1}, $EXTENSION_CLASS->shouldBlock($ENUM$ENUM$LIST)Z
            move-result v0
            if-eqz v0, :rvzo_send
            return-void
            """.trimIndent(),
            ExternalLabel("rvzo_send", requestMethod.getInstruction(0)),
        )
    }
}
