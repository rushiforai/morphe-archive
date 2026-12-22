package cv.nguoiquanli.nqlpatches.patches.tuya

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Constants.COMPATIBILITY_TUYA_SMART
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Constants.HIDE_APP_CREATION

private const val SMART_HOME = "Lcom/thingclips/smart/scene/home/tab/newhome/NewSceneHomeFragment;"
private val Instruction.ref get() = (this as? ReferenceInstruction)?.reference

// The title, app list and empty-state adapter are updated together, even after refresh.
private object AppSection : Fingerprint(
    definingClass = SMART_HOME,
    returnType = "V",
    parameters = emptyList(),
    custom = { method, _ ->
        val calls = method.implementation?.instructions?.mapNotNull { it.ref as? MethodReference }.orEmpty()
        calls.count { it.name == "submitList" } >= 2 &&
            calls.any { it.name == "emptyList" } && calls.any { it.name == "listOf" }
    },
)

// The guide layout introduced in 7.14.3 installs additional adapters before
// the app list is submitted. Use the fragment's own scenes-only layout.
private object LoadTemplates : Fingerprint(
    definingClass = SMART_HOME,
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("arg_load_templates"),
)

// The pager builds this list from local and remote tab configuration.
// Filter before it derives both the title positions and fragment factories.
private object SmartTabOrder : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = emptyList(),
    strings = listOf("SceneViewPagerFragment_ScenePagerAdapter", "tab compose: ngBase="),
)

private object SmartEntries : Fingerprint(
    definingClass = SMART_HOME,
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    custom = { method, _ ->
        val fields = method.implementation?.instructions?.mapNotNull { (it.ref as? FieldReference)?.name }.orEmpty()
        fields.containsAll(listOf("AUTOMATION", "MANUAL", "TEMPLATE"))
    },
)

private object SmartMenu : Fingerprint(
    returnType = "V",
    strings = listOf("scene_new_home_create", "auto", "manual", "app"),
)

val hideAppCreationPatch = patch(
    name = "Hide app creation",
    description = "Hides recommended app templates, My apps and Create app in Smart, and app creation cards on Home.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUYA_SMART)
    category("Layout")
    dependsOn(switchRow(HIDE_APP_CREATION), settingsSwitchesPatch)

    execute {
        AppSection.methodOrNull?.whenSwitchOn(HIDE_APP_CREATION.id, "return-void")
        LoadTemplates.methodOrNull?.let { templates ->
            val methods = mutableClassDefByOrNull(SMART_HOME)?.methods.orEmpty()
            val view = methods.singleOrNull { it.name == "onViewCreated" }
            val flags = view?.implementation?.instructions?.toList().orEmpty().mapNotNull {
                it.ref as? MethodReference
            }.filter { it.definingClass == SMART_HOME && it.returnType == "Z" && it.parameterTypes.isEmpty() }
            // The first flag controls the entire app area. The second selects
            // the template grid versus My apps. Never change the global AI service.
            if (flags.size == 2 && flags.last().name == templates.name) {
                methods.singleOrNull { method ->
                    method.name == flags.first().name && method.returnType == "Z" &&
                        method.parameterTypes.isEmpty() && method.implementation?.instructions?.any {
                            (it.ref as? MethodReference)?.definingClass == "Lkotlin/Lazy;"
                        } == true
                }?.whenSwitchOn(HIDE_APP_CREATION.id, "const/4 v0, 0x0\nreturn v0")
            }
            templates.whenSwitchOn(HIDE_APP_CREATION.id, "const/4 v0, 0x0\nreturn v0")
        }
        SmartTabOrder.methodOrNull?.apply {
            val code = implementation!!.instructions.toList()
            code.indices.reversed().filter { code[it].opcode == Opcode.RETURN_OBJECT }.forEach { index ->
                val reg = (code[index] as OneRegisterInstruction).registerA
                addInstructions(index, "invoke-static/range {v$reg .. v$reg}, " +
                    "Lcv/nguoiquanli/nqlpatches/extension/tuya/Switches;->filterSmartTabs(Ljava/util/ArrayList;)V")
            }
        }
        SmartEntries.methodOrNull?.apply {
            val code = implementation!!.instructions.toList()
            // The entry is an enum on older builds and a wrapper on newer builds.
            // Filter its insertion without disturbing Automation, Manual or Recommend.
            val start = code.indexOfFirst { (it.ref as? FieldReference)?.name == "TEMPLATE" }
            val add = (start + 1 until code.size).firstOrNull {
                val call = code[it].ref as? MethodReference
                call?.definingClass == "Ljava/util/List;" && call.name == "add" && call.returnType == "Z"
            } ?: throw PatchException("Tuya Smart: template insertion changed")
            if ((start + 1 until add).any { (code[it].ref as? FieldReference)?.name == "RECOMMEND" })
                throw PatchException("Tuya Smart: ambiguous template insertion")
            val invoke = code[add] as? FiveRegisterInstruction
                ?: throw PatchException("Tuya Smart: unknown entry registers")
            if (invoke.registerCount != 2) throw PatchException("Tuya Smart: unexpected list overload")
            replaceInstruction(add, "invoke-static { v${invoke.registerC}, v${invoke.registerD} }, " +
                "Lcv/nguoiquanli/nqlpatches/extension/tuya/Switches;->addTemplate(Ljava/util/List;Ljava/lang/Object;)Z")
        }

        SmartMenu.methodOrNull?.apply {
            val code = implementation!!.instructions.toList()
            val app = code.indexOfFirst { (it.ref as? StringReference)?.string == "app" }
            val start = (app - 1 downTo 0).firstOrNull { code[it].opcode == Opcode.NEW_INSTANCE }
                ?: throw PatchException("Tuya Smart: missing Create app item")
            val end = (app + 1 until code.lastIndex).firstOrNull {
                val call = code[it].ref as? MethodReference
                call?.definingClass?.endsWith("/AbsHomeHubService;") == true &&
                    call.returnType == "V" && call.parameterTypes.size == 2
            } ?: throw PatchException("Tuya Smart: missing Create app registration")
            val temp = (code[start] as OneRegisterInstruction).registerA
            if (temp > 15 || (start + 1 until end).any { code[it].opcode == Opcode.NEW_INSTANCE })
                throw PatchException("Tuya Smart: ambiguous Create app item")
            // NEW_INSTANCE overwrites the temporary when the switch is off.
            addInstructions(start, """
                ${switchOn(HIDE_APP_CREATION.id, "v$temp")}
                if-nez v$temp, :afterApp
            """, ExternalLabel("afterApp", getInstruction(end + 1)))
        }

        AddUiCardFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                instance-of v0, p1, Lcom/thingclips/smart/home/adv/card/HomeVibeCodingCard;
                if-eqz v0, :original
                ${switchOn(HIDE_APP_CREATION.id, "v0")}
                if-eqz v0, :original
                return-void
            """, ExternalLabel("original", getInstruction(0)))
        }
    }
}
