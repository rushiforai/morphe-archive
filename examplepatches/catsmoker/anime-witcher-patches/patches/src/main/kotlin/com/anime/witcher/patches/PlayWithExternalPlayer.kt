package com.anime.witcher.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val AW_PLAYER_READER = "com.awystudio.awplayer.activities.manga.MangaReaderActivity"
private const val MANGA_READER = "Lcom/anime/witcher/MangaReader;"

/**
 * Plays media outside the stock player.
 *
 * - Episodes: [OpenStreamActivityFingerprint] is replaced with a system intent chooser so the
 *   user can pick VLC, MX Player, etc. Never touches the stock player.
 * - Manga: every manga launch builds an explicit Intent for the external "AW Player" app.
 *   Those `startActivity` calls are routed to [MangaReader] (in `extensions/extension.mpe`),
 *   which renders the chapter pages in-app. The stock "install AW Player" dialog is therefore
 *   never shown, because the launch can no longer fail.
 */
val playWithExternalPlayerPatch = bytecodePatch(
    name = "Play with external player",
    description = "Opens episodes in a system intent chooser (VLC, MX Player, etc.) and reads manga chapters in a built-in reader instead of requiring the AW Player app. Original APK: https://www.animewitcher.com/",
    default = true
) {
    compatibleWith(COMPATIBILITY_ANIME_WITCHER)
    extendWith("extensions/extension.mpe")

    execute {
        // Episode player (ServersActivity.openStreamActivity)
        OpenStreamActivityFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
                move-result-object v0

                new-instance v1, Landroid/content/Intent;
                const-string v2, "android.intent.action.VIEW"
                invoke-direct {v1, v2, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

                const-string v2, "video/*"
                invoke-virtual {v1, v0, v2}, Landroid/content/Intent;->setDataAndType(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/Intent;

                const-string v3, "Open with"
                invoke-static {v1, v3}, Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;
                move-result-object v1

                invoke-virtual {p0, v1}, Lcom/anime/witcher/activites/ServersActivity;->startActivity(Landroid/content/Intent;)V

                return-void
            """
        )

        // Manga: the stock app only launches a chapter when its isAwPlayerInstalled() gate is
        // true; otherwise it shows the "install AW Player" dialog. Force the gate to true for
        // anime.witcher classes so the chapter intent is always built and handed to the
        // redirect below. Any other Z-returning gate method is left untouched.
        var gates = 0
        classDefForEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                if (method.name == "isAwPlayerInstalled" &&
                    method.returnType == "Z" &&
                    method.parameters.isEmpty() &&
                    method.definingClass.startsWith("Lcom/anime/witcher/")
                ) {
                    method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
                    gates++
                }
            }
        }
        check(gates > 0) { "No isAwPlayerInstalled gate found" }

        // Manga reader: redirect every startActivity() in a method that launches AW Player to
        // the in-app reader. The helper forwards any non-AW-Player intent unchanged, so it is
        // safe to replace all of them.
        var hooks = 0
        classDefForEach { classDef ->
            val methods = mutableClassDefBy(classDef).methods
            for (method in methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                val launchesAwPlayer = instructions.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference.let { reference ->
                        reference is StringReference && reference.string == AW_PLAYER_READER
                    }
                }
                if (!launchesAwPlayer) continue

                for (index in instructions.indices.reversed()) {
                    val instruction = instructions[index]
                    if (instruction.opcode != Opcode.INVOKE_VIRTUAL &&
                        instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE
                    ) {
                        continue
                    }
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: continue
                    if (reference.name != "startActivity" || reference.returnType != "V") continue
                    if (reference.parameterTypes.size != 1 ||
                        reference.parameterTypes[0] != "Landroid/content/Intent;"
                    ) {
                        continue
                    }

                    val registers = when (instruction) {
                        is FiveRegisterInstruction -> {
                            if (instruction.registerCount != 2) continue
                            instruction.registerC to instruction.registerD
                        }

                        is RegisterRangeInstruction -> {
                            if (instruction.registerCount != 2) continue
                            instruction.startRegister to (instruction.startRegister + 1)
                        }

                        else -> continue
                    }

                    method.replaceInstruction(
                        index,
                        "invoke-static {v${registers.first}, v${registers.second}}, " +
                            "$MANGA_READER->start(Ljava/lang/Object;Landroid/content/Intent;)V"
                    )
                    hooks++
                }
            }
        }
        check(hooks > 0) { "No AW Player launch call sites found" }
    }
}
