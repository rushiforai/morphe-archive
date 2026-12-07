// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/SquareProfilePicturesPatch.kt
// Kotlin / Morphe Patcher 2.7 / Square & rounded-square avatars across Vito RoundingOptions, UserTile & Story Rings

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_W3_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureStoryRingHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.indexAfterSuperCall
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val squareProfilePicturesPatch = bytecodePatch(
    name = "Square profile pictures",
    description = "Reshapes Messenger profile pictures and story rings into crisp squares or rounded squares across Vito RoundingOptions, UserTile drawables, and Story rings. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SQUARE_PROFILE_PICTURES)
        var hooked = 0
        if (ensureStoryRingHooked()) hooked++

        var vitoClass: String? = null
        val tileShapeTargets = LinkedHashSet<Pair<String, String>>()
        val ovalDrawTargets = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            // 1) Vito RoundingOptions
            if (vitoClass == null && cls.methods.any {
                    it.name == "toString" && "RoundingOptions(isCircular=" in it.stringConstants()
                }
            ) {
                vitoClass = cls.type
            }

            // 2) UserTile shape setter (OvalShape + RectShape + ShapeDrawable.setShape)
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf("Z")
                ) {
                    val news = impl.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
                        .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }.toSet()
                    val setsShape = impl.instructions.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                            "Landroid/graphics/drawable/ShapeDrawable;->setShape(Landroid/graphics/drawable/shapes/Shape;)V"
                    }
                    if ("Landroid/graphics/drawable/shapes/OvalShape;" in news &&
                        "Landroid/graphics/drawable/shapes/RectShape;" in news &&
                        setsShape
                    ) {
                        tileShapeTargets.add(cls.type to m.hookId())
                    }
                }
                if (m.name == "draw" && m.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;") &&
                    cls.type.contains("UserTile", ignoreCase = true)
                ) {
                    val drawsOval = impl.instructions.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                            "Landroid/graphics/Canvas;->drawOval(Landroid/graphics/RectF;Landroid/graphics/Paint;)V"
                    }
                    if (drawsOval) ovalDrawTargets.add(cls.type to m.hookId())
                }
            }
        }

        vitoClass?.let { clsType ->
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                if (m.name != "<init>" || m.implementation == null) continue
                val pts = m.parameterTypes.map { it.toString() }
                val circIdx = pts.indexOfFirst { it == "Z" }
                val radIdx = pts.indexOfFirst { it == "F" }
                val radiiIdx = pts.indexOfFirst { it == "[F" }
                if (circIdx < 0) continue
                val circReg = m.parameterRegister(circIdx + 1)
                val lines = mutableListOf<String>()
                // Transform radius & radii FIRST while circReg still holds original wasCircular!
                if (radIdx >= 0) {
                    val radReg = m.parameterRegister(radIdx + 1)
                    if (circReg < 16 && radReg < 16) {
                        lines.add("invoke-static {v$circReg, v$radReg}, $APPEARANCE_W3_CLASS->avatarCornerRadius(ZF)F")
                        lines.add("move-result v$radReg")
                    }
                }
                if (radiiIdx >= 0) {
                    val radiiReg = m.parameterRegister(radiiIdx + 1)
                    if (circReg < 16 && radiiReg < 16) {
                        lines.add("invoke-static {v$circReg, v$radiiReg}, $APPEARANCE_W3_CLASS->avatarCornerRadii(Z[F)[F")
                        lines.add("move-result-object v$radiiReg")
                    }
                }
                lines.add("invoke-static/range {v$circReg .. v$circReg}, $APPEARANCE_W3_CLASS->avatarIsCircular(Z)Z")
                lines.add("move-result v$circReg")
                val afterSuper = m.indexAfterSuperCall("<init>")
                m.addInstructions(afterSuper, lines.joinToString("\n"))
                hooked++
            }
        }

        for ((clsType, methodId) in tileShapeTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (idx in code.indices) {
                val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.toString() == "Landroid/graphics/drawable/ShapeDrawable;->setShape(Landroid/graphics/drawable/shapes/Shape;)V") {
                    val regs = code[idx].invokeRegisters()
                    if (regs.size == 2 && regs[0] < 16 && regs[1] < 16) {
                        m.replaceInstruction(
                            idx,
                            "invoke-static {v${regs[0]}, v${regs[1]}}, $APPEARANCE_W3_CLASS->setAvatarTileShape(Landroid/graphics/drawable/ShapeDrawable;Landroid/graphics/drawable/shapes/Shape;)V",
                        )
                        hooked++
                    }
                }
            }
        }

        for ((clsType, methodId) in ovalDrawTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (idx in code.indices) {
                val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.toString() == "Landroid/graphics/Canvas;->drawOval(Landroid/graphics/RectF;Landroid/graphics/Paint;)V") {
                    val regs = code[idx].invokeRegisters()
                    if (regs.size == 3 && regs.all { it < 16 }) {
                        m.replaceInstruction(
                            idx,
                            "invoke-static {v${regs[0]}, v${regs[1]}, v${regs[2]}}, $APPEARANCE_W3_CLASS->drawAvatarOval(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/Paint;)V",
                        )
                        hooked++
                    }
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger squareProfilePictures: Could not hook Vito RoundingOptions, UserTile, or Story rings")
        }
    }
}
