package app.template.patches.helium.undobar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.helium.titaniumCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val OBJECT = "Ljava/lang/Object;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val COMMIT_HELPER = "titaniumCommitClosedTabs"
// Chromium UMA / trace strings stay in the APK; obfuscated class names do not.
private const val CLOSE_UNDO_UMA = "Tab.CloseUndoBar.Dismissed"
private const val TAB_GRID_TRACE = "dismissSingleTabSnackbar"

private val INVOKES = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
    Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
)
private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

private val compatibility = titaniumCompatibility()

private fun Method.calls(): List<MethodReference> = implementation?.instructions?.toList().orEmpty().mapNotNull {
    (it as? ReferenceInstruction)?.reference as? MethodReference
}

private fun Method.strings(): List<String> = implementation?.instructions?.toList().orEmpty().mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}

private fun ClassDef.containsString(value: String) = methods.any { value in it.strings() }

private fun MethodReference.params() = parameterTypes.map(CharSequence::toString)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The undo bar's SnackbarController: `(Object)V` callback pair on a single interface. */
private fun isSnackbarController(iface: ClassDef?): Boolean =
    iface != null && AccessFlags.INTERFACE.isSet(iface.accessFlags) &&
        iface.virtualMethods.toList().let { methods ->
            methods.size == 2 && methods.all {
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT)
            }
        }

private data class ShowSite(
    val ownerClass: String,
    val controllerInterface: String,
    val showMethod: Method,
    val showIndices: List<Int>,
    val snackbarType: String,
    val managerType: String,
)

private fun snackbarRegister(show: Instruction) = when (show) {
    is RegisterRangeInstruction -> show.startRegister + 1
    is FiveRegisterInstruction -> show.registerD
    else -> throw PatchException("Unexpected snackbar show instruction: ${show.opcode}")
}

private fun invokeStatic(register: Int, method: String) =
    if (register < 16) "invoke-static {v$register}, $method"
    else "invoke-static/range {v$register .. v$register}, $method"

private fun BytecodePatchContext.findShowSites(owner: ClassDef): List<ShowSite> {
    val sites = mutableListOf<ShowSite>()
    owner.methods.forEach { method ->
        if (method.returnType != "V" || AccessFlags.STATIC.isSet(method.accessFlags)) return@forEach
        val instructions = method.implementation?.instructions?.toList() ?: return@forEach
        val factory = instructions.firstNotNullOfOrNull { insn ->
            insn.methodRef()?.takeIf { ref ->
                insn.opcode in STATIC_INVOKES && ref.returnType.startsWith("L") &&
                    CHAR_SEQUENCE in ref.params() &&
                    ref.params().count { isSnackbarController(classDefByOrNull(it)) } == 1
            }
        } ?: return@forEach
        val controllerInterface = factory.params().single { isSnackbarController(classDefByOrNull(it)) }
        val snackbarType = factory.returnType
        val showIndices = instructions.mapIndexedNotNull { index, insn ->
            val ref = insn.methodRef() ?: return@mapIndexedNotNull null
            if (insn.opcode in INVOKES && ref.returnType == "V" && ref.params() == listOf(snackbarType) &&
                ref.definingClass != snackbarType) index else null
        }
        if (showIndices.isEmpty()) return@forEach
        val managerType = instructions[showIndices.first()].methodRef()!!.definingClass
        if (showIndices.any { instructions[it].methodRef()!!.definingClass != managerType }) {
            throw PatchException("Snackbar show manager must be unique in ${owner.type}->${method.name}")
        }
        sites += ShowSite(owner.type, controllerInterface, method, showIndices, snackbarType, managerType)
    }
    return sites
}

private fun BytecodePatchContext.dismissCallback(site: ShowSite): String {
    // onDismissNoAction is the callback SnackbarManager.dismissSnackbars(controller)
    // fires. It commits the pending closures, exactly like the bar timing out.
    val callbackNames = { method: Method ->
        method.calls().filter {
            it.definingClass == site.controllerInterface && it.returnType == "V" && it.params() == listOf(OBJECT)
        }.map { it.name }
    }
    val bodyOf = { ref: MethodReference ->
        classDefByOrNull(ref.definingClass)?.methods?.singleOrNull { method ->
            method.name == ref.name && method.returnType == ref.returnType &&
                method.parameterTypes.map(CharSequence::toString) == ref.params()
        }
    }
    val dismissNames = classDefBy(site.managerType).methods.filter {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(site.controllerInterface)
    }.flatMap { method ->
        callbackNames(method) + method.calls()
            .filter { site.controllerInterface in it.params() }
            .flatMap { bodyOf(it)?.let(callbackNames).orEmpty() }
    }.toSet()
    return dismissNames.singleOrNull()
        ?: throw PatchException("SnackbarController dismiss callback not identified: $dismissNames")
}

private fun BytecodePatchContext.patchShowSite(site: ShowSite) {
    val dismiss = dismissCallback(site)
    val snackbar = classDefBy(site.snackbarType)
    fun snackbarField(type: String) = snackbar.instanceFields.filter { it.type == type }.singleOrNull()
        ?: throw PatchException("Snackbar field of type $type must be unique")
    val controllerField = snackbarField(site.controllerInterface)
    val payloadField = snackbarField(OBJECT)

    val owner = mutableClassDefBy(site.ownerClass)
    if (owner.methods.none { it.name == COMMIT_HELPER }) {
        owner.methods.add(
            MutableMethod(ImmutableMethod(
                owner.type, COMMIT_HELPER,
                listOf(ImmutableMethodParameter(site.snackbarType, emptySet(), null)), "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
                emptySet(), emptySet(), ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
            )).apply {
                addInstructions(0, """
                    iget-object v0, p0, ${site.snackbarType}->${controllerField.name}:${site.controllerInterface}
                    iget-object v1, p0, ${site.snackbarType}->${payloadField.name}:$OBJECT
                    invoke-interface {v0, v1}, ${site.controllerInterface}->$dismiss($OBJECT)V
                    return-void
                """)
            },
        )
    }

    val showMethod = owner.methods.single {
        it.name == site.showMethod.name && it.parameterTypes == site.showMethod.parameterTypes &&
            it.returnType == site.showMethod.returnType
    }
    val helper = "${owner.type}->$COMMIT_HELPER(${site.snackbarType})V"
    // Replace from the end so earlier instruction indices stay valid.
    site.showIndices.sortedDescending().forEach { index ->
        val show = showMethod.implementation!!.instructions.elementAt(index)
        showMethod.replaceInstruction(index, invokeStatic(snackbarRegister(show), helper))
    }
}

@Suppress("unused")
val hideTabCloseUndoSnackbarPatch = bytecodePatch(
    name = "Hide tab close undo snackbar",
    description = "Hides the Undo bar after closing a tab. Closed tabs stay in Recent tabs.",
    default = false,
) {
    compatibleWith(compatibility)

    execute {
        // Chromium 159 close-undo lives on the controller that records
        // Tab.CloseUndoBar.Dismissed. Its callbacks commit through helpers, so a
        // TabModel-in-callback fingerprint now uniquely matches the tab-group
        // snackbar instead. The tab-switcher undo bar is a second show path on
        // the TabGridDialogMediator helper that traces dismissSingleTabSnackbar.
        val closeUndoClasses = mutableListOf<ClassDef>()
        val tabGridClasses = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.containsString(CLOSE_UNDO_UMA)) closeUndoClasses += classDef
            if (classDef.containsString(TAB_GRID_TRACE)) tabGridClasses += classDef
        }
        val closeUndoClass = closeUndoClasses.singleOrNull()
            ?: throw PatchException("Tab close undo controller must be unique: ${closeUndoClasses.map { it.type }}")
        val tabGridClass = tabGridClasses.singleOrNull()
            ?: throw PatchException("Tab grid undo helper must be unique: ${tabGridClasses.map { it.type }}")

        val closeUndoSite = findShowSites(closeUndoClass).singleOrNull()
            ?: throw PatchException("Tab close undo show method must be unique on ${closeUndoClass.type}")
        val tabGridSite = findShowSites(tabGridClass).singleOrNull()
            ?: throw PatchException("Tab grid undo show method must be unique on ${tabGridClass.type}")

        patchShowSite(closeUndoSite)
        patchShowSite(tabGridSite)
    }
}
