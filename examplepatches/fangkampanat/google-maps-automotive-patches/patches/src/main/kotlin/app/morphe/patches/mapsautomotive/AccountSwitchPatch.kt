package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.logging.Logger

// Google account switch: which of the Google accounts in MicroG-RE Maps uses, chosen in a "Google account" row in
// Maps' Settings or from outside (for example another app that keeps a profile per driver; from PR #29).
// The car build signs in with the first Google account it sees (both login controllers, nyq and nyl:
// "In eGMM we should always have 0 or 1 accounts") and has no account switcher. The patch
// - registers the login controller with the extension at the end of its constructor, so a switch can call
//   the controller's own sign-in-by-name method (nyl's makes the startup choice again, so the saved choice decides);
// - gives the extension the account list and the element 0 the startup choice took from it, so the preferred
//   account wins at every start;
// - adds the switch receivers: one for apps signed with Maps' key (a signature permission declared here),
//   one for the shell (android.permission.DUMP: adb, or a process running as the shell user);
// - adds the "Google account" row to Maps' Settings (MapsAccount).
// Required anchors: a missing or ambiguous controller or choice site fails the patch.

private const val MAPS_ACCOUNT = "Lapp/morphe/extension/mapsautomotive/patches/MapsAccount;"
private const val RECEIVER = "app.morphe.extension.mapsautomotive.patches.MapsAccount\$Receiver"
private const val SHELL_RECEIVER = "app.morphe.extension.mapsautomotive.patches.MapsAccount\$ShellReceiver"
private const val ACTION = "app.morphe.mapsautomotive.SWITCH_ACCOUNT"
// The same switch in Maps' own namespace, for senders that only send actions starting with the target's package.
private const val PACKAGE_ACTION = "$APP_PACKAGE_NAME.SWITCH_ACCOUNT"
private const val PERMISSION = "app.morphe.mapsautomotive.permission.SWITCH_ACCOUNT"
private const val LOGIN_CONTROLLER_TRACE = "LoginControllerImpl."
private const val ONE_ACCOUNT_WARNING = "In eGMM we should always have 0 or 1 accounts."
private const val LIST_GET = "Ljava/util/List;->get(I)Ljava/lang/Object;"
private val accountLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.AccountSwitchPatch")

private val accountSwitchManifestPatch = resourcePatch {
    dependsOn(manifestPatch)
    execute {
        document("AndroidManifest.xml").use { addAccountSwitch(it) }
    }
}

@Suppress("unused")
val accountSwitchPatch = bytecodePatch(
    name = "Google account switch",
    description = "Choose which Morphe MicroG account Maps uses, in a Google account row in Settings. Another app " +
        "signed with your key, or adb, can switch it with the broadcast $ACTION or $PACKAGE_ACTION sent to Maps' package.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch, accountSwitchManifestPatch)

    execute {
        requireExtensionMethod(MAPS_ACCOUNT, "setController", listOf("Ljava/lang/Object;"), "V")
        requireExtensionMethod(MAPS_ACCOUNT, "preferredOf", listOf("Ljava/util/List;", "Ljava/lang/Object;"), "Ljava/lang/Object;")
        requireExtensionMethod(MAPS_ACCOUNT, "getSettingsTitle", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(MAPS_ACCOUNT, "getSettingsSummary", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(
            MAPS_ACCOUNT, "getSettingsAction",
            listOf("Landroid/content/Context;", "Landroid/view/View;"), "Ljava/lang/Runnable;",
        )

        val controllers = loginControllers()
        controllers.forEach { controller -> patchController(controller) }
        IncludedFeatures.features += "maps_account"
        IncludedFeatures.settingsRows += MAPS_ACCOUNT
    }
}

// Maps has two implementations of the login controller interface (nyq with the chooseAccount trace, nyl
// for the AccountManager-listening variant; nyl is the one the car build uses). Both take element 0 of
// the account list at startup and both have the sign-in-by-name method, so both are patched.
private fun BytecodePatchContext.patchController(controller: ClassDef) {
        // 1. Register the controller at the end of every constructor.
        val constructors = controller.methods.filter { it.name == "<init>" }
        if (constructors.isEmpty()) throw PatchException("No constructor in ${controller.type}")
        constructors.forEach { constructor ->
            val returns = constructor.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
            if (returns.isEmpty()) throw PatchException("No return-void in $constructor")
            val mutable = mutableMethodOf(constructor)
            returns.sortedDescending().forEach { index ->
                mutable.addInstructions(index, "invoke-static/range { p0 .. p0 }, $MAPS_ACCOUNT->setController(Ljava/lang/Object;)V")
            }
        }

        // 2. The startup choice: the preferred account in place of element 0.
        val choose = controller.methods.singleOrNull { method ->
            method.implementation?.instructions?.any { accountStringOf(it) == ONE_ACCOUNT_WARNING } == true
        } ?: throw PatchException("Expected one method with \"$ONE_ACCOUNT_WARNING\" in ${controller.type}")
        val code = choose.implementation!!.instructions.toList()
        val warning = code.indexOfFirst { accountStringOf(it) == ONE_ACCOUNT_WARNING }
        // The method's one List.get(I) (in 26.11.300005.E: nyl.s() and nyq.r()), after the warning.
        val gets = code.indices.filter { accountMethodKey(code[it]) == LIST_GET }
        val get = gets.singleOrNull()?.takeIf { it > warning && code[it].opcode == Opcode.INVOKE_INTERFACE }
            ?: throw PatchException("Expected one List.get(I) after the account warning in $choose, found at $gets")
        val list = (code[get] as FiveRegisterInstruction).registerC
        if (list > 15) throw PatchException("List register v$list out of range in $choose")
        val result = code.getOrNull(get + 1)
        if (result?.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("get(0) without move-result-object in $choose")
        val element = (result as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        // Maps' list stays as it is: Maps uses it as its own list type later in the method. Only the chosen entry is
        // swapped, right after get(0) and before its check-cast.
        if (element == list || element > 15) throw PatchException("Unexpected element register v$element (list v$list) in $choose")
        mutableMethodOf(choose).addInstructions(
            get + 2,
            """
                invoke-static { v$list, v$element }, $MAPS_ACCOUNT->preferredOf(Ljava/util/List;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$element
            """,
        )
        accountLogger.info(
            "Account switch: controller ${controller.type}, ${constructors.size} constructor(s), choice in ${choose.name} at $get (list v$list, element v$element)",
        )
}

// The login controllers: classes that hold the one-account warning and a LoginControllerImpl trace.
private fun BytecodePatchContext.loginControllers(): List<ClassDef> {
    val found = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        val strings = classDef.methods.flatMap { m -> m.implementation?.instructions?.mapNotNull { accountStringOf(it) } ?: emptyList() }
        if (ONE_ACCOUNT_WARNING in strings && strings.any { it.startsWith(LOGIN_CONTROLLER_TRACE) }) found += classDef
    }
    if (found.size != 2) throw PatchException("Expected two login controllers, found ${found.joinToString { it.type }}")
    return found
}

private fun accountStringOf(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): String? =
    ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun accountMethodKey(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): String? {
    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
}

private fun addAccountSwitch(document: Document) {
    val manifest = document.documentElement
    val application = document.getElementsByTagName("application").item(0) as Element
    val receivers = document.getElementsByTagName("receiver")
    for (index in 0 until receivers.length) {
        val name = (receivers.item(index) as Element).getAttribute("android:name")
        if (name == RECEIVER || name == SHELL_RECEIVER) throw PatchException("$name is already declared")
    }
    manifest.insertBefore(
        document.createElement("permission").apply {
            setAttribute("android:name", PERMISSION)
            setAttribute("android:protectionLevel", "signature")
        },
        application,
    )
    listOf(RECEIVER to PERMISSION, SHELL_RECEIVER to "android.permission.DUMP").forEach { (name, permission) ->
        application.appendChild(
            document.createElement("receiver").apply {
                setAttribute("android:name", name)
                setAttribute("android:exported", "true")
                setAttribute("android:permission", permission)
                appendChild(
                    document.createElement("intent-filter").apply {
                        appendChild(document.createElement("action").apply { setAttribute("android:name", ACTION) })
                        appendChild(document.createElement("action").apply { setAttribute("android:name", PACKAGE_ACTION) })
                    },
                )
            },
        )
    }
}
