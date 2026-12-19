package app.euthopiar.patches.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/euthopiar/extension/whatsapp/IosHeader;"
private const val HOME_ACTIVITY = "Lcom/whatsapp/home/ui/HomeActivity;"
private const val CONVERSATIONS_FRAGMENT = "Lcom/whatsapp/conversationslist/ConversationsFragment;"

// Spazio in alto della lista delle chat (56dp, l'altezza della barra) in WhatsApp 2.26.47.82.
private const val LIST_TOP_DIMEN = 0x7f07005fL

private val iosHeaderResourcePatch = resourcePatch {
    execute {
        // "+" dentro un cerchio, come i tre puntini. Il colore lo prende dal titolo.
        resourceFile("res/drawable/sf_ic_plus_circle.xml", false).apply {
            parentFile.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <vector xmlns:android="http://schemas.android.com/apk/res/android"
                    android:width="28dp" android:height="28dp"
                    android:viewportWidth="24" android:viewportHeight="24">
                    <path
                        android:fillColor="#00000000"
                        android:strokeColor="#FFFFFFFF"
                        android:strokeWidth="1.6"
                        android:pathData="M2.8,12 a9.2,9.2 0 1 0 18.4,0 a9.2,9.2 0 1 0 -18.4,0" />
                    <path
                        android:fillColor="#00000000"
                        android:strokeColor="#FFFFFFFF"
                        android:strokeWidth="1.6"
                        android:strokeLineCap="round"
                        android:pathData="M12,7.6 V16.4 M7.6,12 H16.4" />
                </vector>
                """.trimIndent(),
            )
        }

    }
}

@Suppress("unused")
val whatsAppIosHeaderPatch = bytecodePatch(
    name = "iOS header",
    description = "Barra in alto della schermata Chat come su iPhone: icone in alto, titolo grande sotto " +
        "su una riga tutta sua, e il tasto \"Nuova chat\" diventa un \"+\" in alto. " +
        "Funziona anche con l'installazione montata (root).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)

    dependsOn(iosHeaderResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        val home = mutableClassDefBy(HOME_ACTIVITY)

        // 1. Alla fine di onCreate: sposta il titolo sotto le icone e nasconde il tasto in basso.
        val onCreate = home.methods.first {
            it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        }
        onCreate.implementation!!.instructions
            .mapIndexedNotNull { i, ins -> i.takeIf { ins.opcode == Opcode.RETURN_VOID } }
            .reversed()
            .also { check(it.isNotEmpty()) { "HomeActivity.onCreate senza return-void" } }
            .forEach { index ->
                onCreate.addInstructions(index, "invoke-static { p0 }, $EXTENSION_CLASS->onHomeCreated(Landroid/app/Activity;)V")
            }

        // 2. Alla fine di onCreateOptionsMenu: aggiunge il "+" accanto alla fotocamera.
        val onCreateOptionsMenu = home.methods.first {
            it.name == "onCreateOptionsMenu" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/Menu;")
        }
        onCreateOptionsMenu.implementation!!.instructions
            .mapIndexedNotNull { i, ins -> i.takeIf { ins.opcode == Opcode.RETURN } }
            .reversed()
            .also { check(it.isNotEmpty()) { "HomeActivity.onCreateOptionsMenu senza return" } }
            .forEach { index ->
                onCreateOptionsMenu.addInstructions(
                    index,
                    "invoke-static { p0, p1 }, $EXTENSION_CLASS->onCreateOptionsMenu(Landroid/app/Activity;Landroid/view/Menu;)V",
                )
            }

        // 3. La lista delle chat parte più in basso, sotto la nuova riga del titolo.
        val fragment = mutableClassDefBy(CONVERSATIONS_FRAGMENT)
        var hooked = 0
        fragment.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            // Dal fondo, così gli indici di quelli prima non cambiano.
            instructions.indices.reversed().forEach { i ->
                val literal = instructions[i] as? WideLiteralInstruction ?: return@forEach
                if (instructions[i].opcode != Opcode.CONST || literal.wideLiteral != LIST_TOP_DIMEN) return@forEach
                val call = instructions.getOrNull(i + 1) ?: return@forEach
                val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                if (ref.name != "getDimensionPixelSize") return@forEach
                val move = instructions.getOrNull(i + 2) ?: return@forEach
                if (move.opcode != Opcode.MOVE_RESULT) return@forEach
                val register = (move as OneRegisterInstruction).registerA

                method.addInstructions(
                    i + 3,
                    """
                    invoke-static { v$register }, $EXTENSION_CLASS->listTop(I)I
                    move-result v$register
                    """,
                )
                hooked++
            }
        }
        check(hooked > 0) { "Spazio in alto della lista delle chat non trovato in questa versione di WhatsApp." }
    }
}
