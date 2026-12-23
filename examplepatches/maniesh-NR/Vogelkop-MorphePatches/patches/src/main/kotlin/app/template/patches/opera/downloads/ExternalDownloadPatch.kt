package app.template.patches.opera.downloads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXT = "Lapp/template/extension/downloads/ExternalDownload;"
private const val CONTEXT = "Lcom/opera/android/browser/chromium/OperaBrowserContext;"
private const val ITEM = "Lcom/opera/android/downloads/DownloadItem;"
private data class Layout(val sheet: String, val model: String, val observer: String, val version: String)
private val targets = listOf(
    Layout("Lqb7;", "Ldb7;", "Lkc7;", "103.3.5234.91185"),
    Layout("Lpf7;", "Laf7;", "Lig7;", "105.1.5290.92006"),
)

val externalDownloadManager = bytecodePatch(
    name = "External download manager",
    description = "Choose ADM or 1DM in the download sheet for public file links. Remember the choice per site. Keep Opera as fallback.",
    default = false,
) {
    compatibleWith(Compatibility(
        name = "Opera Browser", packageName = "com.opera.browser",
        apkFileType = ApkFileType.APK, appIconColor = 0xFF1B36,
        targets = targets.map { AppTarget(version = it.version, isExperimental = true) },
    ))
    extendWith("extensions/downloads.mpe")
    execute {
        var matches = 0
        // Only accept the measured register layouts and the original URL read.
        classDefForEach { cls ->
            val t = targets.firstOrNull { it.sheet == cls.type } ?: return@classDefForEach
            val show = cls.methods.singleOrNull {
                it.name == "a" && it.returnType == "Landroid/view/View;" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
                    it.implementation?.registerCount == 7
            } ?: return@classDefForEach
            val insns = show.implementation!!.instructions.toList()
            if (insns.none {
                val m = (it as? ReferenceInstruction)?.reference as? MethodReference
                m?.definingClass == ITEM && m.name == "getUrl"
            }) return@classDefForEach
            require(insns.count { it.opcode == Opcode.RETURN_OBJECT } == 1 &&
                insns.last().opcode == Opcode.RETURN_OBJECT &&
                (insns.last() as OneRegisterInstruction).registerA == 6)
            require(cls.fields.any { it.name == "w" && it.type == t.model })
            val sheet = mutableClassDefBy(cls)
            val confirm = sheet.methods.single {
                it.name == "h" && it.returnType == "V" && it.implementation?.registerCount == 4 &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/net/Uri;", "Ljava/lang/String;")
            }
            // Keep Opera's ordinary dismissal and cancellation path. Only skip the
            // built-in transfer when Android accepted the explicit intent.
            confirm.addInstructions(0, """
                invoke-static {v1, v3}, $EXT->handoff(Ljava/lang/Object;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :stock
                return-void
                :stock
                nop
            """.trimIndent())
            val bind = sheet.methods.single { it.name == show.name && it.returnType == show.returnType &&
                it.parameterTypes == show.parameterTypes }
            bind.addInstructions(insns.lastIndex, """
                iget-object v0, v5, ${t.sheet}->w:${t.model}
                iget-object v1, v0, ${t.model}->a:${t.observer}
                iget-object v2, v0, ${t.model}->t:$ITEM
                nop
                invoke-interface {v2}, $ITEM->getUrl()Ljava/lang/String;
                move-result-object v2
                invoke-static {v5, v6, v1, v2}, $EXT->bind(Ljava/lang/Object;Landroid/view/View;Ljava/lang/Object;Ljava/lang/String;)V
            """.trimIndent())
            // Bind the null guard in the destination method. A snippet-local label
            // inserted at this nonzero offset can instead point into the original code.
            val code = bind.implementation!!
            val end = code.instructions.lastIndex
            require(code.instructions[end].opcode == Opcode.RETURN_OBJECT)
            val guard = insns.lastIndex + 3
            require(code.instructions[guard].opcode == Opcode.NOP)
            bind.replaceInstruction(guard, BuilderInstruction21t(
                Opcode.IF_EQZ, 2, code.newLabelForIndex(end)
            ))
            matches++
        }
        require(matches == 1) { "Unknown download confirmation layout" }
        var owners = 0
        classDefForEach { cls ->
            if (targets.none { it.observer == cls.type } ||
                cls.superclass != "Lcom/opera/android/downloads/DownloadManagerObserver;") return@classDefForEach
            val ctor = mutableClassDefBy(cls).methods.single {
                it.name == "<init>" && it.parameterTypes.size == 3 &&
                    it.parameterTypes[1].toString() == CONTEXT && it.implementation?.registerCount == 4
            }
            val code = ctor.implementation!!.instructions.toList()
            require(code.last().opcode == Opcode.RETURN_VOID)
            // v0 = observer, v2 = original browser context, v1 is dead here.
            ctor.addInstructions(code.lastIndex, """
                iget-boolean v1, v2, $CONTEXT->a:Z
                invoke-static {v0, v1}, $EXT->profile(Ljava/lang/Object;Z)V
            """.trimIndent())
            owners++
        }
        require(owners == 1) { "Unknown download profile layout" }
    }
}
