package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** Read the native palette instead of the extension Activity's fixed Android theme. */
internal fun BytecodePatchContext.patchNativeUiTheme(version: String) {
    val (type, getterName) = when (version) {
        "0.8.10.191 dev" -> "Lo/r8lambda0m18vyepBPbBImKp0mAya80YXc8;" to "d"
        "0.8.10.226 dev" -> "Lo/addConnectException;" to "b"
        "0.8.10.241" -> "Lo/getPageMargin;" to "a"
        "0.8.10.242 dev" -> "Lo/onTextChanged;" to "a"
        else -> return
    }
    val theme = mutableClassDefBy(type)
    val getter = theme.methods.single {
        it.name == getterName && it.accessFlags and 9 == 9 &&
            it.parameterTypes == listOf("Landroid/content/Context;") && it.returnType == type
    }
    val keys = listOf("windowBackgroundColor", "textPrimaryColor", "primaryColor",
        "dialogBackgroundColor", "progressBarPrimaryColor", "progressBarBackgroundColor",
        "listBackgroundColor")
    val fields = keys.map { key ->
        val matches = theme.methods.flatMap { method ->
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            instructions.indices.mapNotNull { index ->
                val string = ((instructions[index] as? ReferenceInstruction)?.reference as? StringReference)?.string
                if (string != key) return@mapNotNull null
                val next = instructions.getOrNull(index + 1)
                val field = (next as? ReferenceInstruction)?.reference as? FieldReference
                field?.takeIf { next?.opcode == Opcode.IGET && it.definingClass == type && it.type == "I" }
            }
        }.distinctBy { it.name }
        val field = matches.singleOrNull() ?: error("$version native theme key changed: $key")
        check(theme.fields.any { it.name == field.name && it.type == "I" && it.accessFlags and 1 != 0 }) {
            "$version native theme field is not public: $key"
        }
        field
    }
    val bridge = mutableClassDefBy("Lapp/morphe/extension/chmate/NativeThemeColors;")
    val original = bridge.methods.single { it.name == "colors" && it.returnType == "[I" &&
        it.parameterTypes == listOf("Landroid/content/Context;") }
    // Only the extension stub is replaced; no native method, register, or branch is changed.
    val replacement = MutableMethod(ImmutableMethod(bridge.type, original.name, original.parameters,
        original.returnType, original.accessFlags, original.annotations, original.hiddenApiRestrictions,
        ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList())))
    replacement.addInstructions(0, buildString {
        appendLine("invoke-static/range {p0 .. p0}, $getter")
        appendLine("move-result-object v0")
        appendLine("if-eqz v0, :unavailable")
        appendLine("const/4 v1, ${fields.size}")
        appendLine("new-array v1, v1, [I")
        fields.forEachIndexed { index, field ->
            appendLine("iget v2, v0, $field")
            appendLine("const/4 v3, $index")
            appendLine("aput v2, v1, v3")
        }
        appendLine("return-object v1")
        appendLine(":unavailable")
        appendLine("const/4 v1, 0x0")
        appendLine("return-object v1")
    })
    bridge.methods.remove(original)
    bridge.methods.add(replacement)
    println("$version Haiagaru UI: validated native theme palette (${fields.size} colors)")
}


/** Substitute the effective theme in both the native cache comparison and palette loader. */
internal fun BytecodePatchContext.patchDeviceThemeSelection(version: String) {
    val (owner, names, preference) = when (version) {
        "0.8.10.191 dev" -> Triple("Lo/lo;", setOf("D", "H"), "Ljp/syoboi/a2chMate/Prefs;->b(Lo/m1b\$ActivityResult;)Ljava/lang/String;")
        "0.8.10.226 dev" -> Triple("Ljp/syoboi/a2chMate/RoidonApp;", setOf("H"), "Ljp/syoboi/a2chMate/Prefs;->d(Lo/readToken\$suggest;)Ljava/lang/String;")
        "0.8.10.242 dev" -> Triple("Ljp/syoboi/a2chMate/RoidonApp;", setOf("B"), "Ljp/syoboi/a2chMate/prefs/Prefs;->a(Lo/ApiAnyClient\$r8lambda7IJBVrN0sHyidCAZufWEJFc7yY;)Ljava/lang/String;")
        else -> return
    }
    var found = 0
    mutableClassDefBy(owner).methods.filter { it.name in names && it.parameterTypes.isEmpty() }.forEach { method ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        for (index in instructions.indices.reversed()) {
            val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.toString() != preference) continue
            val result = instructions[index + 1]
            check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
            val register = (result as OneRegisterInstruction).registerA
            method.addInstructions(index + 2, """
                invoke-static/range {v$register .. v$register}, Lapp/morphe/extension/chmate/NativeThemeSync;->selected(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$register
            """.trimIndent())
            found++
        }
    }
    check(found >= 2) { "$version native theme selection read sites changed" }
}

/** Skip Compose screen transitions that made HOME search feel laggy on 242. */
internal fun BytecodePatchContext.patchComposeMotionDurationScale(version: String) {
    if (version in setOf("0.8.10.191 dev", "0.8.10.226 dev", "0.8.10.242 dev")) {
        val old = version == "0.8.10.191 dev"
        val modern = version == "0.8.10.242 dev"
        val screens = listOf(
            if (old) "Lo/r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk;" else if (modern) "Ljp/syoboi/a2chMate/ui/home/HomeFragment;" else "Ljp/syoboi/a2chMate/fragment/HomeFragment;",
            if (old) "Lo/pa;" else "Ljp/syoboi/a2chMate/ui/reslist/ResListFragment;",
            if (old) "Ljp/syoboi/a2chMate/fragment/SearchFragment;" else if (modern) "Lo/GNk49;" else "Lo/setUtf8okio;"
        )
        screens.forEach { type ->
            val screen = mutableClassDefBy(type)
            val signature = listOf("I", "Z", "I")
            check(screen.methods.none { it.name == "onCreateAnimation" && it.parameterTypes == signature }) {
                "$version native animation override changed: $type"
            }
            val parameters = signature.map { ImmutableMethodParameter(it, emptySet(), null) }
            val override = MutableMethod(ImmutableMethod(type, "onCreateAnimation", parameters,
                "Landroid/view/animation/Animation;", 1, emptySet(), emptySet(),
                ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList())))
            override.addInstructionsWithLabels(0, """
                invoke-static {}, Lapp/morphe/extension/chmate/FastUiAnimations;->animation()Landroid/view/animation/Animation;
                move-result-object v0
                if-eqz v0, :native_animation
                return-object v0
                :native_animation
                invoke-super/range {p0 .. p3}, ${screen.superclass}->onCreateAnimation(IZI)Landroid/view/animation/Animation;
                move-result-object v0
                return-object v0
            """.trimIndent())
            screen.methods.add(override)
        }
        if (!modern) return
    }
    if (version != "0.8.10.242 dev") return
    // Leave InfiniteTransition's clock intact so indeterminate indicators keep spinning.
    val scaleRead = "Lo/setMargin;->c(Lo/zzcaa;)F"
    val finiteReaders = mapOf(
        "Lo/setMargin;" to 3,
        "Lo/setInteractionEnabled;" to 2,
        "Lo/setOnConstraintsChanged\$IconCompatParcelizer;" to 1
    )
    for ((owner, expected) in finiteReaders) {
        var patched = 0
        for (method in mutableClassDefBy(owner).methods) {
            val code = method.implementation?.instructions?.toList().orEmpty()
            for (index in code.indices.reversed()) {
                val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.toString() != scaleRead) continue
                val result = code[index + 1]
                check(result.opcode == Opcode.MOVE_RESULT)
                val register = (result as OneRegisterInstruction).registerA
                method.addInstructions(index + 2, """
                    invoke-static/range {v$register .. v$register}, Lapp/morphe/extension/chmate/FastUiAnimations;->finiteScale(F)F
                    move-result v$register
                """.trimIndent())
                patched++
            }
        }
        check(patched == expected) { "$version finite animation scale sites changed: $owner" }
    }
}
