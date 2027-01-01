package app.voidhack.patches.applemusic.auto

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.voidhack.patches.applemusic.shared.appleMusicAutoExtension
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val BROWSER = "Landroid/service/media/MediaBrowserService"
private const val RESULT = "$BROWSER\$Result;"
private const val LISTS = "Lapp/voidhack/extension/applemusic/auto/LibraryLists;"
private const val STRING = "Ljava/lang/String;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val OBJECT = "Ljava/lang/Object;"
private const val LIST = "Ljava/util/List;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"

private object PlatformBrowserRoot : Fingerprint(
    name = "onGetRoot",
    parameters = listOf(STRING, "I", BUNDLE),
    returnType = "$BROWSER\$BrowserRoot;",
    filters = listOf(string("extra_client_version"), string("extra_messenger")),
)

private object PlatformChildrenWithOptions : Fingerprint(
    name = "onLoadChildren",
    parameters = listOf(STRING, RESULT, BUNDLE),
    filters = listOf(methodCall(name = "<init>", parameters = listOf(RESULT))),
)

private object LegacyChildrenResult : Fingerprint(
    name = "run",
    filters = listOf(
        methodCall(parameters = listOf(LIST), returnType = ARRAY_LIST),
        string("Library operation failed"),
    ),
)

private val Instruction.call get() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MutableMethod.platformResultType(): String {
    val constructors = instructions.mapNotNull { it.call }.filter { it.name == "<init>" }
    val frameworkWrapper = constructors.single { it.parameterTypes == listOf(RESULT) }.definingClass
    return constructors.single { it.parameterTypes.contains(frameworkWrapper) }.definingClass
}

internal val androidAutoLibraryTransport = bytecodePatch {
    dependsOn(appleMusicAutoExtension)

    execute {
        val root = PlatformBrowserRoot.method
        val platformChildren = mutableClassDefBy(root.definingClass).methods.single {
            it.name == "onLoadChildren" && it.parameterTypes == listOf(STRING, RESULT)
        }
        val platformResults = listOf(platformChildren, PlatformChildrenWithOptions.method).map {
            it.platformResultType()
        }
        val resultClass = checkNotNull(classDefBy(platformResults.first()).superclass)
        check(platformResults.all { classDefBy(it).superclass == resultClass })
        val resultKey = classDefBy(resultClass).fields.single { it.type == OBJECT }

        val callback = LegacyChildrenResult.method
        val code = callback.instructions
        val truncate = code.indices.single { index ->
            code[index].call?.let { it.parameterTypes == listOf(LIST) && it.returnType == ARRAY_LIST } == true
        }
        val truncateMethod = checkNotNull(code[truncate].call)
        check(classDefBy(truncateMethod.definingClass).methods.single { it.name == truncateMethod.name }
            .implementation!!.instructions.any { it.call?.let { ref ->
                ref.definingClass == "Landroid/os/Parcel;" && ref.name == "dataSize"
            } == true })
        val send = code[truncate + 2] as FiveRegisterInstruction
        check(code[truncate + 2].call?.let { it.definingClass == resultClass && it.parameterTypes == listOf(OBJECT) } == true)
        val rows = (code[truncate] as FiveRegisterInstruction).registerC
        val owner = mutableClassDefBy(callback.definingClass)
        val bridge = ImmutableMethod(owner.type, "voidhackChildrenForTransport",
            listOf(LIST, resultClass).map { ImmutableMethodParameter(it, null, null) }, ARRAY_LIST,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(3)).toMutable()
        bridge.addInstructions(0, """
            instance-of v0, p1, ${platformResults[0]}
            if-nez v0, :platform
            instance-of v0, p1, ${platformResults[1]}
            if-eqz v0, :bounded
            :platform
            iget-object v0, p1, $resultKey
            invoke-static {v0}, $LISTS->sendCompleteList($OBJECT)Z
            move-result v0
            if-eqz v0, :bounded
            instance-of v0, p0, $ARRAY_LIST
            if-eqz v0, :copy
            check-cast p0, $ARRAY_LIST
            return-object p0
            :copy
            new-instance v0, $ARRAY_LIST
            invoke-direct {v0, p0}, $ARRAY_LIST-><init>(Ljava/util/Collection;)V
            return-object v0
            :bounded
            invoke-static {p0}, $truncateMethod
            move-result-object v0
            return-object v0
        """)
        owner.methods.add(bridge)
        callback.replaceInstruction(truncate, "invoke-static {v$rows, v${send.registerC}}, $bridge")
        root.addInstructions(0, """
            move-object/from16 v0, p1
            move-object/from16 v1, p3
            invoke-static {v0, v1}, $LISTS->platformRootHints($STRING$BUNDLE)$BUNDLE
            move-result-object p3
        """)
    }
}
