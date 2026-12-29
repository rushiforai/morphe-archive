package app.sjshb57.patches.tieba.profile

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.skipOptionalField
import app.sjshb57.patches.tieba.tiebaExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PROFILE = "Ltbclient/Profile/DataRes;"
private const val ZONE = "Ltbclient/Profile/ZoneInfo;"
private const val COMMON = "Ltbclient/Profile/CommonFuncInfo;"
private const val FILTER = "Lapp/sjshb57/extension/tieba/ProfileFilter;"

private val profileZonesPatch = patch {
    dependsOn(tiebaExtensionPatch)

    execute {
        val method = profileConverter("zone_info", PROFILE)
        val instructions = checkNotNull(method.implementation).instructions
        val key = instructions.indices.single {
            instructions[it].getReference<StringReference>()?.string == "zone_info"
        }
        val call = instructions[key + 1]
        val reference = call.getReference<MethodReference>()
        check(call.opcode == Opcode.INVOKE_STATIC &&
            reference?.parameterTypes == listOf("Lorg/json/JSONObject;", "Ljava/lang/String;", "Ljava/lang/Object;") &&
            call.registersUsed[1] == instructions[key].registersUsed.single())
        val array = method.registerName(call.registersUsed.last())
        method.addInstruction(key + 1, "invoke-static/range {$array .. $array}, $FILTER->filterZones(Lorg/json/JSONArray;)V")
    }
}

@Suppress("unused")
val hideProfileTaskCardsPatch = profilePatch(
    name = "Hide Profile Task Cards",
    description = "Hides the store, badge and task cards below the profile shortcuts."
) {
    val common = profileConverter("common_func_noraml", COMMON)
    common.emptyJsonList(COMMON, "common_func_other")
    if (common.hasString("common_func_other_new")) {
        common.emptyJsonList(COMMON, "common_func_other_new")
    }

    val view = mutableClassDefBy("Lcom/baidu/tieba/personpage/view/PersonCommonFuncView;")
    val setup = view.methods.single {
        it.returnType == "V" && it.parameterTypes.isEmpty() &&
            it.calls("Lcom/baidu/tieba/personpage/adapter/PersonPageOftenActionsAdapter;")
    }
    val instructions = checkNotNull(setup.implementation).instructions
    val read = instructions.indices.single {
        instructions[it].opcode == Opcode.IGET_OBJECT &&
            instructions[it].getReference<FieldReference>()?.type == "Lcom/baidu/adp/widget/ListView/BdRecyclerView;"
    }
    val list = (instructions[read] as TwoRegisterInstruction).registerA
    val guard = instructions[read + 1]
    check(guard.opcode == Opcode.IF_EQZ && (guard as OneRegisterInstruction).registerA == list)
    setup.addInstructions(read + 2, """
        const/16 t0, 0x8
        invoke-virtual {${setup.registerName(list)}, t0}, Landroid/view/View;->setVisibility(I)V
        return-void
    """.trimIndent())
}

@Suppress("unused")
val hideProfileWalletPatch = profilePatch(
    name = "Hide Profile Wallet",
    description = "Hides the wallet and loan offers on the profile tab.",
    zoneFilter = true
) {
    val data = profileConverter("zone_info", PROFILE)
    data.skipOptionalField(PROFILE, "finance_tab")
    data.skipOptionalField(PROFILE, "namoaixud_entry")
    hideZone("commerce", "hideWallet", "commerce")
}

@Suppress("unused")
val hideProfileBannersPatch = profilePatch(
    name = "Hide Profile Banners",
    description = "Hides promotional banners below the profile shortcuts and keeps the membership header.",
    zoneFilter = true
) {
    val data = profileConverter("zone_info", PROFILE)
    data.emptyJsonList(PROFILE, "banner")
    hideZone("banner", "hideBanners", "banner_list")
}

@Suppress("unused")
val hideProfileGamesPatch = profilePatch(
    name = "Hide Profile Games",
    description = "Hides the games section on the profile tab.",
    zoneFilter = true
) {
    hideZone("game", "hideGames")
}

private fun profilePatch(name: String, description: String, zoneFilter: Boolean = false, edit: () -> Unit) =
    patch(name = name, description = description, default = true) {
        compatibleWith(AppCompatibilities.BAIDU_TIEBA)
        category("Profile")
        if (zoneFilter) dependsOn(profileZonesPatch)

        execute { edit() }
    }

private fun profileConverter(key: String, input: String) =
    classDefByStrings(key).flatMap { it.methods }.single {
        it.parameterTypes == listOf(input) && it.returnType == "Lorg/json/JSONObject;" && it.hasString(key)
    }.getMutableMethod()

private fun MutableMethod.emptyJsonList(owner: String, name: String) {
    val instructions = checkNotNull(implementation).instructions
    val read = instructions.indices.single { i ->
        instructions[i].getReference<FieldReference>()?.toString() == "$owner->$name:Ljava/util/List;" &&
            instructions[i + 1].getReference<MethodReference>()?.toString() ==
            "Ljava/util/List;->iterator()Ljava/util/Iterator;"
    }
    check(instructions[read - 1].getReference<MethodReference>()?.toString() == "Lorg/json/JSONArray;-><init>()V")
    val end = (read + 1 until instructions.size).first { instructions[it].opcode == Opcode.IF_EQZ }
    val target = (instructions[end] as BuilderOffsetInstruction).target
    check(instructions[target.location.index].getReference<StringReference>()?.string == name)
    replaceInstruction(read, BuilderInstruction20t(Opcode.GOTO_16, target))
}

private fun hideZone(type: String, filter: String, listField: String? = null) {
    classDefByStrings("start build zone info").flatMap { it.methods }.single {
        it.parameterTypes == listOf(PROFILE) && it.returnType == "V" && it.hasString(type)
    }.getMutableMethod().skipOptionalField(ZONE, type, listField)
    mutableClassDefBy(FILTER).methods.single {
        it.name == filter && it.returnType == "Z" && it.parameterTypes.isEmpty()
    }.returnEarly(true)
}
