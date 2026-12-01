package app.rvzo.patches.twitter.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.rvzo.patches.twitter.shared.Constants.EXTENSION_PACKAGE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DRAWER_PACKAGE = "Lcom/x/main/drawer/"
private const val ICONS_PACKAGE = "Lcom/x/icons/"
private const val DRAWER_CLASS = "$EXTENSION_PACKAGE/settings/RvzoDrawer;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val STRING = "Ljava/lang/String;"

private fun Method.params() = parameterTypes.map { it.toString() }
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

/**
 * Adds an "RVZO6 settings" row to the sidebar (drawer), right after X's Settings row, the same
 * way Piko adds its own row:
 *
 * The sidebar draws each item with one row function (icon, style, click, title, modifier,
 * composer, flags), and the item's icon comes from an icon mapper. Right after that call, when
 * the icon is X's Settings icon, the patch calls the row function again with its own title and
 * click handler (and the same gear icon).
 */
internal fun addDrawerSettingsRow() {
    val drawerClasses = mutableListOf<ClassDef>()
    classDefForEach { if (it.type.startsWith(DRAWER_PACKAGE)) drawerClasses += it }

    // The row function: static (Icon, L, Function0, String, Modifier, Composer, I) -> V.
    val renderers = drawerClasses.flatMap { c -> c.methods.map { c to it } }.filter { (_, m) ->
        val p = m.params()
        m.isStatic() && m.returnType == "V" && p.size == 7 && p[0].startsWith(ICONS_PACKAGE) &&
            p[2] == FUNCTION0 && p[3] == STRING && p[4] == "Landroidx/compose/ui/Modifier;" &&
            p[5] == "Landroidx/compose/runtime/Composer;" && p[6] == "I"
    }
    val (rendererClass, renderer) = renderers.singleOrNull()
        ?: throw PatchException("Expected one sidebar row function, found ${renderers.size}")
    val iconType = renderer.params()[0]

    // The icon mapper: static (Item) -> Icon, in the same class.
    val mappers = rendererClass.methods.filter { m ->
        m.isStatic() && m.returnType == iconType && m.parameterTypes.size == 1 &&
            m.params()[0].startsWith("Lcom/x/main/api/")
    }
    val mapper = mappers.singleOrNull()
        ?: throw PatchException("Expected one sidebar icon mapper, found ${mappers.size}")

    // X's Settings icon: the icon built from ic_vector_settings_stroke.
    val settingsDrawable = resourceId(ResourceType.DRAWABLE, "ic_vector_settings_stroke").toInt()
    val settingsIcons = mutableListOf<FieldReference>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(ICONS_PACKAGE)) return@classDefForEach
        val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val code = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
        code.forEachIndexed { index, instruction ->
            if ((instruction as? NarrowLiteralInstruction)?.narrowLiteral == settingsDrawable) {
                code.drop(index + 1).take(4).firstOrNull {
                    it.opcode == Opcode.SPUT_OBJECT && it.getReference<FieldReference>()?.type == iconType
                }?.getReference<FieldReference>()?.let { settingsIcons += it }
            }
        }
    }
    val settingsIcon = settingsIcons.distinctBy { it.toString() }.singleOrNull()
        ?: throw PatchException("Expected one Settings icon field, found ${settingsIcons.size}")

    // The call that draws a mapped item: the icon register of the row call is the mapper result.
    data class Anchor(
        val classDef: ClassDef,
        val method: Method,
        val index: Int,
        val start: Int,
        val mapperResultIndex: Int,
    )
    val anchors = mutableListOf<Anchor>()
    drawerClasses.forEach { classDef ->
        classDef.methods.forEach methods@{ method ->
            val code = method.implementation?.instructions?.toList() ?: return@methods
            var mapperResult: Int? = null
            var mapperResultIndex = -1
            code.forEachIndexed { index, instruction ->
                val reference = instruction.getReference<MethodReference>()
                if (instruction.opcode == Opcode.INVOKE_STATIC && reference?.isSame(mapper, rendererClass) == true) {
                    mapperResult = (code.getOrNull(index + 1) as? OneRegisterInstruction)
                        ?.takeIf { code[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT }?.registerA
                    mapperResultIndex = index + 1
                } else if (instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    reference?.isSame(renderer, rendererClass) == true
                ) {
                    val range = instruction as Instruction3rc
                    if (mapperResult != null && range.startRegister == mapperResult) {
                        anchors += Anchor(classDef, method, index, range.startRegister, mapperResultIndex)
                    }
                    mapperResult = null
                }
            }
        }
    }
    val anchor = anchors.singleOrNull()
        ?: throw PatchException("Expected one sidebar item row call, found ${anchors.size}")

    val iconRegister = anchor.start

    val method = mutableClassDefBy(anchor.classDef.type).methods.single {
        it.name == anchor.method.name && it.parameterTypes == anchor.method.parameterTypes &&
            it.returnType == anchor.method.returnType
    }
    val rendererReference = "${rendererClass.type}->${renderer.name}(${renderer.params().joinToString("")})V"

    val params = renderer.params()
    val styleRegister = anchor.start + 1
    val modifierRegister = anchor.start + 4
    val composerRegister = anchor.start + 5
    val flagsRegister = anchor.start + 6

    // A helper in the extension class draws the extra row. It is added here in smali because the
    // row function and its types are obfuscated. Keeping the row call out of X's sidebar code
    // keeps Piko's own sidebar patch working: Piko checks that sidebar method strictly.
    val helperName = "drawRowAfterSettings"
    val helperClass = mutableClassDefBy(DRAWER_CLASS)
    if (helperClass.methods.none { it.name == helperName }) {
        val helper = ImmutableMethod(
            DRAWER_CLASS,
            helperName,
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "I").map {
                ImmutableMethodParameter(it, null, null)
            },
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(11),
        ).toMutable()
        // Registers: v0..v6 locals, p0..p3 = v7..v10.
        helper.addInstructionsWithLabels(
            0,
            """
            sget-object v0, $settingsIcon
            invoke-static {v0}, $DRAWER_CLASS->isLastIcon(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :rvzo_skip
            move-object v1, p0
            check-cast v1, ${params[1]}
            invoke-static {}, $DRAWER_CLASS->clickHandler()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $FUNCTION0
            invoke-static {}, $DRAWER_CLASS->title()$STRING
            move-result-object v3
            move-object v4, p1
            check-cast v4, ${params[4]}
            move-object v5, p2
            check-cast v5, ${params[5]}
            move v6, p3
            invoke-static/range {v0 .. v6}, $rendererReference
            :rvzo_skip
            return-void
            """.trimIndent(),
        )
        helperClass.methods.add(helper)
    }

    if (flagsRegister > 15) throw PatchException("Sidebar row registers are not 4-bit")
    // Insert after the call first, so the call index stays valid.
    method.addInstructions(
        anchor.index + 1,
        "invoke-static {v$styleRegister, v$modifierRegister, v$composerRegister, v$flagsRegister}, " +
            "$DRAWER_CLASS->$helperName(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V",
    )
    // Record the icon just before the row call. (Not right after the lookup: Piko expects
    // X's null check there.)
    method.addInstructions(
        anchor.index,
        "invoke-static {v$iconRegister}, $DRAWER_CLASS->noteIcon(Ljava/lang/Object;)V",
    )
}

private fun MethodReference.isSame(method: Method, owner: ClassDef) =
    definingClass == owner.type && name == method.name && returnType == method.returnType &&
        parameterTypes.map { it.toString() } == method.parameterTypes.map { it.toString() }

