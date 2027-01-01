/*
 * [INPUT]: SymbolResolver、PrimarySubtitleSymbolResolver 與 extension.mpe
 * [OUTPUT]: Dual Official Subtitles 補丁
 * [POS]: 寫入符號並注入播放、主字幕、選單與設定頁回呼
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.patches.netflix.dualsubs

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import io.github.nekoouo.patches.netflix.dualsubs.Constants.COMPATIBILITY_NETFLIX

private const val RUNTIME_CLASS = "Lio/github/nekoouo/extension/netflix/dualsubs/DualSubsRuntime;"
private const val CONFIG_CLASS = "Lio/github/nekoouo/extension/netflix/dualsubs/DualSubsConfig;"

@Suppress("unused")
val dualOfficialSubtitlesPatch = bytecodePatch(
    name = "Dual Official Subtitles",
    description = "Display two official Netflix subtitle tracks with adaptive line fitting, relative positioning and matching typography.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NETFLIX)

    extendWith("extensions/extension.mpe")

    execute {
        val hooks = SymbolResolver.resolve(this)

        // 1. Inject verified obfuscated symbol names into DualSubsConfig getters.
        val configClass = mutableClassDefBy(CONFIG_CLASS)
        val primary = PrimarySubtitleSymbolResolver(this)
        val symbols = hooks.configMap + primary.resolve()
        val getters = configClass.methods.filter { it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() }
        if (getters.map { it.name }.toSet() != symbols.keys) throw PatchException("Incomplete DualSubsConfig mapping")
        symbols.forEach { (getterName, resolvedValue) ->
            val getter = configClass.methods.singleOrNull { m ->
                m.name == getterName && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;"
            } ?: throw PatchException("Missing DualSubsConfig getter: $getterName")

            val insns = getter.implementation?.instructions
                ?: throw PatchException("DualSubsConfig.$getterName has no implementation")
            if (insns.size < 2 ||
                (insns[0].opcode != Opcode.CONST_STRING && insns[0].opcode != Opcode.CONST_STRING_JUMBO) ||
                insns[1].opcode != Opcode.RETURN_OBJECT
            ) {
                throw PatchException("Unexpected bytecode shape in DualSubsConfig.$getterName")
            }
            getter.replaceInstruction(0, "const-string v0, \"${escapeSmaliString(resolvedValue)}\"")
        }

        // dispatchDraw uses more than 16 registers. The range form addresses p0 directly.
        val draw = mutableClassDefBy(primary.draw.definingClass).methods.single {
            it.name == primary.draw.name && it.parameterTypes == primary.draw.parameterTypes
        }
        draw.addInstruction(0, "invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->preparePrimarySubtitleDraw(Landroid/view/View;)V")

        // 2. Hook PlaylistVideoView.setCurrentSession(session) right after writing this.g.
        val pvvMutable = mutableClassDefBy(hooks.pvvClass.type)
        val setSessionMutable = pvvMutable.methods.first { m ->
            m.name == hooks.setCurrentSessionMethod.name &&
                m.parameterTypes == hooks.setCurrentSessionMethod.parameterTypes
        }
        setSessionMutable.addInstruction(
            hooks.setCurrentSessionIputIndex + 1,
            "invoke-static {p0, p1}, $RUNTIME_CLASS->onSessionAttached(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // 3. Hook PlaylistVideoView release methods e() and m().
        val releaseEMutable = pvvMutable.methods.first { m ->
            m.name == hooks.releaseMethodE.name && m.parameterTypes.isEmpty() && m.returnType == "V"
        }
        releaseEMutable.addInstruction(
            0,
            "invoke-static {p0}, $RUNTIME_CLASS->onViewReleased(Ljava/lang/Object;)V"
        )

        val releaseMMutable = pvvMutable.methods.first { m ->
            m.name == hooks.releaseMethodM.name && m.parameterTypes.isEmpty() && m.returnType == "V"
        }
        releaseMMutable.addInstruction(
            0,
            "invoke-static {p0}, $RUNTIME_CLASS->onViewReleased(Ljava/lang/Object;)V"
        )

        val settings = mutableClassDefBy(hooks.settingsCreate.definingClass)
        val create = settings.methods.single { method ->
            method.name == hooks.settingsCreate.name && method.parameterTypes == hooks.settingsCreate.parameterTypes
        }
        create.addInstruction(
            hooks.settingsInsetsIndex + 1,
            "invoke-static {v${hooks.settingsViewRegister}}, $RUNTIME_CLASS->onAppSettings(Landroid/view/View;)V"
        )

        val dialog = mutableClassDefBy(hooks.dialogMethod.definingClass)
        val setup = dialog.methods.single { method ->
            method.name == hooks.dialogMethod.name && method.parameterTypes.isEmpty() && method.returnType == "V"
        }
        setup.addInstruction(
            hooks.windowLayoutIndex + 1,
            "invoke-static {v${hooks.windowRegister}}, $RUNTIME_CLASS->onLanguageDialog(Landroid/view/Window;)V"
        )
    }
}

private fun escapeSmaliString(value: String): String =
    buildString(value.length) {
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }
