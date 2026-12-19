package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ENTRY = "Lapp/morphe/extension/chmate/InlineSettingsEntry;"
private const val PAGE = "Lapp/morphe/extension/chmate/NativeSettingsPage;"
private const val STOCK_PAGE = "Ljp/syoboi/a2chMate/ui/setting/SettingPageFragment;"

internal fun BytecodePatchContext.patchInlineSettingsEntry(version: String) {
    val build = when (version) {
        "0.8.10.191 dev" -> 191
        "0.8.10.226 dev" -> 226
        "0.8.10.242 dev" -> 242
        else -> return
    }
    if (build != 242) {
        patchNativePreferenceStars(build)
        val header = mutableClassDefBy(if (build == 191) "Lo/r8lambdayz2pCzvVmnexmCv6tMZH_Qkr75k;" else "Lo/RDhmc;")
        val populate = header.methods.single { it.name == (if (build == 191) "g" else "f") &&
            it.parameterTypes.isEmpty() && it.returnType == "V" }
        val code = populate.implementation!!.instructions.toList()
        val screen = code.withIndex().single {
            ((it.value as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Landroidx/preference/PreferenceScreen;"
        }.index
        check((code[screen + 1] as OneRegisterInstruction).registerA == 1)
        populate.addInstructions(screen + 2, """
            const/16 v2, $build
            invoke-static {v0, v1, v2}, $ENTRY->legacy(Landroid/content/Context;Ljava/lang/Object;I)V
        """.trimIndent())
        if (build == 191) {
            // The older header dispatches to its fragment before the preference listener.
            val click = header.methods.single { it.name == "d" &&
                it.parameterTypes == listOf("Landroidx/preference/Preference;") && it.returnType == "Z" }
            val original = click.implementation!!.instructions.first()
            check(click.implementation!!.registerCount == 5)
            click.addInstructionsWithLabels(0, """
                invoke-static {p0, p1}, $ENTRY->selectHaiagaruHeader191(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :stock_header_click
                return v0
            """.trimIndent(), ExternalLabel("stock_header_click", original))
        }

        val activity = mutableClassDefBy("Ljp/syoboi/a2chMate/activity/SettingActivity;")
        val onCreate = activity.methods.single { it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;") }
        val title = onCreate.implementation!!.instructions.withIndex().single {
            val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "setTitle" && ref.parameterTypes == listOf("I")
        }
        val registers = when (val call = title.value) {
            is FiveRegisterInstruction -> "invoke-static {v${call.registerC}, v${call.registerD}}"
            is RegisterRangeInstruction -> "invoke-static/range {v${call.startRegister} .. v${call.startRegister + 1}}"
            else -> error("Unsupported stock settings title instruction")
        }
        onCreate.replaceInstruction(title.index, "$registers, $ENTRY->setLegacyTitle(Landroid/app/Activity;I)V")
        onCreate.addInstructions(0, "invoke-static/range {p0 .. p0}, $PAGE->prepareLegacyEditor$build(Landroid/app/Activity;)V")
    } else {
        val catalog = mutableClassDefBy("Lo/zzakg;").methods.single { it.name == "<clinit>" }
        val store = catalog.implementation!!.instructions.withIndex().single {
            val field = (it.value as? ReferenceInstruction)?.reference as? FieldReference
            it.value.opcode == Opcode.SPUT_OBJECT && field?.definingClass == "Lo/zzakg;" && field.type == "Ljava/util/List;"
        }
        check((store.value as OneRegisterInstruction).registerA == 0)
        catalog.addInstructions(store.index, """
            invoke-static {v0}, $ENTRY->catalog242(Ljava/util/List;)Ljava/util/List;
            move-result-object v0
        """.trimIndent())
        // Take the direct route before the stock click opens a preference page.
        for (name in listOf("Lo/zzaku;", "Lo/zzalx;", "Lo/zzamr;", "Lo/zzand;")) {
            val click = mutableClassDefBy(name).methods.single {
                it.name == "c" && it.parameterTypes == List(4) { "Ljava/lang/Object;" } &&
                    it.returnType == "Ljava/lang/Object;"
            }
            val original = click.implementation!!.instructions.first()
            check(click.implementation!!.registerCount == if (name == "Lo/zzamr;" || name == "Lo/zzand;") 9 else 11)
            click.addInstructionsWithLabels(0, """
                invoke-static {p1}, $ENTRY->selectHaiagaruRow242(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :stock_settings_click
                sget-object v0, Lo/zzbwq;->INSTANCE:Lo/zzbwq;
                return-object v0
            """.trimIndent(), ExternalLabel("stock_settings_click", original))
        }
        patchNativeCategoryRenderer242()
    }

    val settingsActivity = mutableClassDefBy("Ljp/syoboi/a2chMate/activity/SettingActivity;")
    val navigate = settingsActivity.methods.singleOrNull {
        it.name == "onOptionsItemSelected" && it.parameterTypes == listOf("Landroid/view/MenuItem;") && it.returnType == "Z"
    }
    if (navigate != null) {
        val original = navigate.implementation!!.instructions.first()
        navigate.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p1}, $PAGE->handleUp(Landroid/app/Activity;Landroid/view/MenuItem;)Z
            move-result v0
            if-eqz v0, :native_settings_up
            const/4 v0, 0x1
            return v0
        """.trimIndent(), ExternalLabel("native_settings_up", original))
    }

    val page = mutableClassDefBy(if (build == 191) "Lo/pja;" else STOCK_PAGE)
    val create = page.methods.single { it.name == "onViewCreated" &&
        it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;") && it.returnType == "V" }
    // Install the editor after the stock page initializes, without replacing its activity or navigation.
    create.addInstructions(0, "invoke-static/range {p0 .. p1}, $PAGE->attach(Ljava/lang/Object;Landroid/view/View;)V")
    val load = if (build == 191) page.methods.single {
        it.parameterTypes == listOf("Landroid/os/Bundle;", "Ljava/lang/String;") &&
            it.returnType == "V" && it.name == "Wj_"
    } else create
    val code = load.implementation!!.instructions.toList()
    val screen = code.withIndex().single {
        ((it.value as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Landroidx/preference/PreferenceScreen;"
    }.index
    check(code[screen + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
    val result = (code[screen + 1] as OneRegisterInstruction).registerA
    val fragment = if (build == 191) "p0" else "v1"
    load.addInstructions(screen + 2, "invoke-static {$fragment, v$result}, $PAGE->bind$build(Ljava/lang/Object;Ljava/lang/Object;)V")
}

private fun BytecodePatchContext.patchNativePreferenceStars(build: Int) {
    val preference = mutableClassDefBy("Landroidx/preference/Preference;")
    val expectedHolder = if (build == 191) "Lo/in;" else "Lo/v2ExternalSyntheticLambda2;"
    val method = preference.methods.single {
        it.name == (if (build == 191) "e" else "a") &&
            it.parameterTypes == listOf(expectedHolder) && it.returnType == "V"
    }
    val helper = "Lapp/morphe/extension/chmate/NativeSettingsStars;"
    val bind = if (build == 191) "bind191" else "bind226"
    method.addInstructions(0, "invoke-static {p0, p1}, $helper->$bind(Ljava/lang/Object;Ljava/lang/Object;)V")
}


private fun BytecodePatchContext.patchNativeCategoryRenderer242() {
    val page = mutableClassDefBy("Lo/zzajy;").methods.single { it.name == "b" }
    val modelCall = page.implementation!!.instructions.withIndex().single {
        ((it.value as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Lo/zzahr;"
    }
    val screen = (modelCall.value as FiveRegisterInstruction).registerD
    val model = (page.implementation!!.instructions.elementAt(modelCall.index + 1) as OneRegisterInstruction).registerA
    page.addInstructions(modelCall.index + 2, "invoke-static {v$screen, v$model}, $PAGE->categoryModel242(Ljava/lang/Object;Ljava/lang/Object;)V")

    val renderer = mutableClassDefBy("Lo/zzahq;")
    val rows = renderer.methods.single { it.name == "e" && it.parameterTypes.firstOrNull() == "Lo/zzahr;" }
    val stateCall = rows.implementation!!.instructions.withIndex().single {
        ((it.value as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Lo/saveOldPositions;"
    }.index
    val state = (rows.implementation!!.instructions.elementAt(stateCall + 1) as OneRegisterInstruction).registerA
    // v11 is the stock row model after the renderer's argument relocation.
    rows.addInstructions(stateCall + 2, "invoke-static {v11, v$state}, $PAGE->categoryList242(Ljava/lang/Object;Ljava/lang/Object;)V")

    val checkbox = renderer.methods.single { it.name == "d" && it.parameterTypes.firstOrNull() == "Lo/zzaje;" }
    val preferences = checkbox.implementation!!.instructions.withIndex().single {
        ((it.value as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
            ref.definingClass == "Lo/setSize;" && ref.name == "d"
        } == true
    }
    val registers = preferences.value as FiveRegisterInstruction
    check(registers.registerC == 8 && registers.registerD == 3 && registers.registerE == 4)
    // v5 is free here. Keep the original SharedPreferences register for all
    // later native dependency checks and replace only the toggle's writer.
    checkbox.replaceInstruction(preferences.index, "invoke-static {v5, v3, v4}, Lo/setSize;->d(Landroid/content/SharedPreferences;Ljava/lang/String;Z)Lo/setScopes;")
    checkbox.addInstructions(preferences.index, """
        invoke-static {v8, v3}, $PAGE->checkbox242(Landroid/content/SharedPreferences;Ljava/lang/String;)Landroid/content/SharedPreferences;
        move-result-object v5
    """.trimIndent())
}
