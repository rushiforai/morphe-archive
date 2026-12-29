package xyz.russianmusicarchive.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val SESSION = "Landroid/media/session/MediaSession;"
private const val SPICETIFY = "Lapp/spicetify/extension/spotify/settings/SpicetifySettingsScreen;"
private const val ARCHIVE = "Lxyz/russianmusicarchive/spotify/Archive;"

// Системные вызовы, которые обфускатор переименовать не может: патч не привязан к версии Spotify.
private val HOOKS = mapOf(
    "$SESSION-><init>(Landroid/content/Context;Ljava/lang/String;)V" to "onCreate(Landroid/content/Context;)V",
    "$SESSION-><init>(Landroid/content/Context;Ljava/lang/String;Landroid/os/Bundle;)V" to "onCreate(Landroid/content/Context;)V",
    "$SESSION->setMetadata(Landroid/media/MediaMetadata;)V" to "onMetadata(${SESSION}Landroid/media/MediaMetadata;)V",
    "$SESSION->setPlaybackState(Landroid/media/session/PlaybackState;)V" to "onState(${SESSION}Landroid/media/session/PlaybackState;)V",
)

private fun hook(instruction: Instruction) = (instruction as? ReferenceInstruction)?.reference?.toString()?.let(HOOKS::get)

private fun registers(instruction: Instruction) = when (instruction) {
    is FiveRegisterInstruction -> instruction.registerC to instruction.registerD
    is RegisterRangeInstruction -> instruction.startRegister to instruction.startRegister + 1
    else -> throw PatchException("Неизвестный вызов MediaSession")
}

@Suppress("unused")
val russianMusicArchivePatch = bytecodePatch(
    name = "Russian Music Archive",
    description = "Играет запись из russianmusicarchive.xyz вместо цензурной версии в Spotify. Нужен Android 9 или новее.",
    default = true,
) {
    // Morphe подсказывает эту версию и открывает нужную страницу загрузки. Сам патч к версии не привязан.
    compatibleWith(
        Compatibility(
            name = "Spotify",
            packageName = "com.spotify.music",
            apkFileType = ApkFileType.APKM,
            appIconColor = 0x1DB954,
            targets = listOf(AppTarget(version = "9.2.4.2644")),
        ),
    )
    extendWith("rma.mpe")

    execute {
        val found = mutableSetOf<String>()
        val targets = mutableListOf<ClassDef>()
        classDefForEach { type ->
            if (type.type != ARCHIVE && type.methods.any { m -> m.implementation?.instructions?.any { hook(it) != null } == true }) targets += type
        }
        for (target in targets) for (method in mutableClassDefBy(target).methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            for (index in code.indices.reversed()) {
                val hook = hook(code[index]) ?: continue
                val (first, second) = registers(code[index])
                // Вставляем перед вызовом: регистры ещё целы. У конструктора берём Context, он второй.
                method.addInstructions(
                    index,
                    if (hook.startsWith("onCreate")) "invoke-static/range {v$second .. v$second}, $ARCHIVE->$hook"
                    else if (second == first + 1) "invoke-static/range {v$first .. v$second}, $ARCHIVE->$hook"
                    else "invoke-static {v$first, v$second}, $ARCHIVE->$hook",
                )
                found += hook.substringBefore('(')
            }
        }
        if (found.size != 3) throw PatchException("В этом Spotify нет вызовов MediaSession, найдено: $found")
    }

    // Класс Spicetify появляется, только если его патчи тоже выбраны, поэтому ищем после всех патчей.
    finalize {
        val page = mutableClassDefByOrNull(SPICETIFY)?.methods?.firstOrNull {
            it.name == "buildRoot" && it.parameterTypes == listOf("Landroid/widget/LinearLayout;")
        }
        page?.addInstructions(0, "invoke-static/range {p1 .. p1}, Lxyz/russianmusicarchive/spotify/Settings;->addRow(Landroid/widget/LinearLayout;)V")
    }
}
