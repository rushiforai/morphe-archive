package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val TAB_ME = "Lcom/zing/zalo/ui/maintab/me/TabMeView;"

private val zenSettingsGearResource = resourcePatch {
    execute {
        val target = get("res/drawable/zen_settings_gear.xml")
        target.parentFile.mkdirs()
        checkNotNull(object {}.javaClass.classLoader.getResourceAsStream("zalo/zen_settings_gear.xml"))
            .use { source -> target.outputStream().use { source.copyTo(it) } }
    }
}

private object PersonalViewFingerprint : Fingerprint(
    name = "n5", definingClass = TAB_ME, returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
)

private object PersonalRowsFingerprint : Fingerprint(
    name = "P6",
    definingClass = TAB_ME,
    parameters = listOf(TAB_ME),
    returnType = "Ljava/util/ArrayList;",
    filters = listOf(string("tab_me_promote_ba"), string("tab_me_saved_message"), string("tab_me_z_cloud")),
)

@Suppress("unused")
val hidePersonalPromotionsPatch = bytecodePatch(
    name = "Ẩn zBusiness và zStyle",
    description = "Ẩn zBusiness và zStyle trong tab Cá nhân và thêm lối vào Zen Setting.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))

    dependsOn(zenSettingsGearResource)
    extendWith("extensions/extension.mpe")
    execute {
        val viewMethod = PersonalViewFingerprint.matchAll(1..1).single().method
        val returns = viewMethod.implementation!!.instructions.toList()
        val exitIndices = returns.indices.filter { returns[it].opcode == Opcode.RETURN_OBJECT }
        check(exitIndices.isNotEmpty())
        for (viewReturn in exitIndices.asReversed()) {
            val viewRegister = (returns[viewReturn] as OneRegisterInstruction).registerA
            viewMethod.replaceInstruction(viewReturn,
                "invoke-static/range {v$viewRegister .. v$viewRegister}, Lapp/template/extension/zalo/settings/ZenSettingsPage;->attachPersonal(Landroid/view/View;)V")
            viewMethod.addInstructionsWithLabels(viewReturn + 1, "return-object v$viewRegister")
        }
        // Render the editable Personal rows through Zalo's local adapter.
        val dynamicPersonal = mutableClassDefBy(TAB_ME).methods.single {
            it.name == "i7" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val dynamicBody = checkNotNull(dynamicPersonal.implementation).instructions.toList()
        check(dynamicBody.last().opcode == Opcode.RETURN)
        val enabledReturn = dynamicBody.indices.single {
            dynamicBody[it].opcode == Opcode.RETURN &&
                (dynamicBody[it] as OneRegisterInstruction).registerA == 2
        }
        dynamicPersonal.replaceInstruction(enabledReturn, "return v1")

        val personalClick = mutableClassDefBy("Lf0i;").methods.single {
            it.name == "d0" && it.parameterTypes == listOf("Lqdn;") && it.returnType == "V"
        }
        val nativeClick = checkNotNull(personalClick.implementation).instructions.first()
        personalClick.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p1}, Lapp/template/extension/zalo/settings/ZenSettingsPage;->handlePersonalSettingsRow(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :native_personal_click
            return-void
        """.trimIndent(), app.morphe.patcher.util.smali.ExternalLabel("native_personal_click", nativeClick))

        check(PersonalRowsFingerprint.matchAll(1..1).size == 1)
        val method = PersonalRowsFingerprint.method
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions.toList()
        val returnIndex = instructions.indices.single { instructions[it].opcode == Opcode.RETURN_OBJECT }
        check(implementation.registerCount == 23 && returnIndex == instructions.lastIndex)
        check((instructions[returnIndex] as OneRegisterInstruction).registerA == 3)

        // The original return targets a finalized list in v3. Use dead registers for filtering.
        method.replaceInstruction(returnIndex, "const/4 v4, 0x0")
        method.addInstructionsWithLabels(returnIndex + 1, """
            const/4 v8, 0x0
            :row
            invoke-virtual {v3}, Ljava/util/ArrayList;->size()I
            move-result v5
            if-ge v4, v5, :done
            invoke-virtual {v3, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
            move-result-object v5
            instance-of v6, v5, Lyk7;
            if-eqz v6, :native_row
            if-nez v8, :remove
            const/4 v8, 0x1
            goto :advance

            :native_row
            instance-of v6, v5, Lqdn;
            if-eqz v6, :promotion
            check-cast v5, Lqdn;
            iget-object v6, v5, Lqdn;->c:Lk49;
            sget-object v7, Lk49;->PROMOTE_BA:Lk49;
            if-eq v6, v7, :remove
            goto :keep

            :promotion
            instance-of v6, v5, Ljlw;
            if-eqz v6, :keep
            check-cast v5, Ljlw;
            iget-object v5, v5, Ljlw;->c:Lkow;
            if-eqz v5, :keep
            iget-object v5, v5, Lkow;->b:Lm5w;
            if-eqz v5, :keep
            invoke-virtual {v5}, Lm5w;->e()Lorg/json/JSONObject;
            move-result-object v5
            if-eqz v5, :keep
            invoke-virtual {v5}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
            move-result-object v5
            if-eqz v5, :keep
            sget-object v7, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
            invoke-virtual {v5, v7}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
            move-result-object v5
            const-string v7, "zstyle"
            invoke-virtual {v5, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v6
            if-eqz v6, :keep
            const-string v7, "nổi bật trên zalo"
            invoke-virtual {v5, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v6
            if-nez v6, :remove
            const-string v7, "nhạc cho cuộc gọi zalo"
            invoke-virtual {v5, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v6
            if-nez v6, :remove

            :keep
            const/4 v8, 0x0
            :advance
            add-int/lit8 v4, v4, 0x1
            goto :row
            :remove
            invoke-virtual {v3, v4}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;
            goto :row
            :done
            move-object/from16 v4, v22
            invoke-static {v3, v4}, Lapp/template/extension/zalo/settings/ZenSettingsPage;->insertPersonalSettingsRows(Ljava/util/ArrayList;Ljava/lang/Object;)V
            return-object v3
        """.trimIndent())
    }
}
