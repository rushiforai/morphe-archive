package dev.materialtidal.patches.tidal.layout.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXPRESSIVE_COMPOSE_COVER_DRAW_ADAPTER_CLASS
import dev.materialtidal.patches.shared.EXPRESSIVE_COVER_SHAPE_VIEWS_CLASS
import dev.materialtidal.patches.shared.EXPRESSIVE_HOME_BRIDGE_CLASS
import dev.materialtidal.patches.shared.EXPRESSIVE_HOME_TOP_BLUR_DRAW_ADAPTER_CLASS
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS
import dev.materialtidal.patches.shared.MATERIAL_YOU_ENGINE_CLASS
import dev.materialtidal.patches.tidal.theme.materialyou.MarketColorToStringFingerprint
import dev.materialtidal.patches.tidal.theme.materialyou.materialYouThemePatch

private val HOME_STYLE_PRESET_CHOICES = mapOf(
    "Expressive (PixelPlayer-inspired, recommended)" to "expressive",
    "Clean M3 (Rhythm / Metrolist-inspired)" to "clean",
)

private val HOME_HEADER_STYLE_CHOICES = mapOf(
    "Auto (follows preset, recommended)" to "auto",
    "Time-of-day greeting + tonal icons" to "greeting",
    "Original title + tonal icons" to "original",
    "Minimal (original title & icons)" to "minimal",
)

private val HOME_AMBIENT_GLOW_CHOICES = mapOf(
    "Auto (follows preset, recommended)" to "auto",
    "Monet top glow" to "monet",
    "Subtle wash" to "subtle",
    "Off" to "off",
)

private val HOME_ARTIST_SHAPE_CHOICES = mapOf(
    "Auto (follows preset, recommended)" to "auto",
    "Organic M3E pebble + ring" to "organic",
    "Squircle + ring" to "squircle",
    "Circle + Monet ring" to "circle_ring",
    "Plain circle" to "circle_plain",
)

private val HOME_RADIUS_CHOICES = mapOf(
    "Squircle (20dp, recommended)" to "expressive",
    "Rounded (14dp)" to "rounded",
    "Subtle (8dp)" to "subtle",
)

private fun stylePresetChoiceToInt(choice: String?): Int = when (choice) {
    "expressive" -> 0
    "clean" -> 1
    else -> throw PatchException("Invalid homeStylePreset option value: $choice")
}

private fun headerStyleChoiceToInt(choice: String?): Int = when (choice) {
    "auto" -> 0
    "greeting" -> 1
    "original" -> 2
    "minimal" -> 3
    else -> throw PatchException("Invalid homeHeaderStyle option value: $choice")
}

private fun ambientGlowChoiceToInt(choice: String?): Int = when (choice) {
    "auto" -> 0
    "monet" -> 1
    "subtle" -> 2
    "off" -> 3
    else -> throw PatchException("Invalid homeAmbientGlow option value: $choice")
}

private fun artistShapeChoiceToInt(choice: String?): Int = when (choice) {
    "auto" -> 0
    "organic" -> 1
    "squircle" -> 2
    "circle_ring" -> 3
    "circle_plain" -> 4
    else -> throw PatchException("Invalid homeArtistShape option value: $choice")
}

private fun radiusChoiceToDpInt(choice: String?): Int = when (choice) {
    "expressive" -> 20
    "rounded" -> 14
    "subtle" -> 8
    else -> throw PatchException("Invalid homeCoverRadiusStyle option value: $choice")
}

private fun isRegOverwrittenWithConstBeforeRead(
    method: MutableMethod,
    startIndex: Int,
    reg: Int,
    maxLookahead: Int = 8,
): Boolean {
    val insns = method.instructions
    val end = minOf(insns.size, startIndex + maxLookahead)
    for (i in startIndex until end) {
        val insn = insns[i]
        val isPureConstWrite = when (insn.opcode) {
            Opcode.CONST_4,
            Opcode.CONST_16,
            Opcode.CONST,
            Opcode.CONST_HIGH16 -> (insn as OneRegisterInstruction).registerA == reg
            else -> false
        }
        if (isPureConstWrite) {
            return true
        }
        if (insn.opcode == Opcode.RETURN_VOID ||
            insn.opcode == Opcode.RETURN ||
            insn.opcode == Opcode.RETURN_OBJECT ||
            insn.opcode == Opcode.RETURN_WIDE
        ) {
            return false
        }
        if (insn is FiveRegisterInstruction) {
            val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                .take(insn.registerCount)
            if (reg in regs) {
                return false
            }
        }
        if (insn is TwoRegisterInstruction && insn.registerB == reg) {
            return false
        }
        if (insn is OneRegisterInstruction && insn.registerA == reg) {
            return false
        }
    }
    return false
}

private fun isRegDeadAfter(
    method: MutableMethod,
    startIndex: Int,
    reg: Int,
): Boolean {
    val impl = method.implementation ?: return false
    if (impl.tryBlocks.isNotEmpty()) return false

    val insns = method.instructions
    if (startIndex !in insns.indices) return false

    val offsets = IntArray(insns.size)
    val offsetToIdx = HashMap<Int, Int>(insns.size)
    var pc = 0
    for (i in insns.indices) {
        offsets[i] = pc
        offsetToIdx[pc] = i
        pc += insns[i].codeUnits
    }

    fun isWideDestOp(opcode: Opcode): Boolean = when (opcode) {
        Opcode.MOVE_WIDE,
        Opcode.MOVE_WIDE_FROM16,
        Opcode.MOVE_WIDE_16,
        Opcode.MOVE_RESULT_WIDE,
        Opcode.CONST_WIDE_16,
        Opcode.CONST_WIDE_32,
        Opcode.CONST_WIDE,
        Opcode.CONST_WIDE_HIGH16,
        Opcode.IGET_WIDE,
        Opcode.SGET_WIDE,
        Opcode.AGET_WIDE,
        Opcode.NEG_LONG,
        Opcode.NOT_LONG,
        Opcode.NEG_DOUBLE,
        Opcode.INT_TO_LONG,
        Opcode.INT_TO_DOUBLE,
        Opcode.FLOAT_TO_LONG,
        Opcode.FLOAT_TO_DOUBLE,
        Opcode.LONG_TO_DOUBLE,
        Opcode.DOUBLE_TO_LONG,
        Opcode.ADD_LONG,
        Opcode.SUB_LONG,
        Opcode.MUL_LONG,
        Opcode.DIV_LONG,
        Opcode.REM_LONG,
        Opcode.AND_LONG,
        Opcode.OR_LONG,
        Opcode.XOR_LONG,
        Opcode.SHL_LONG,
        Opcode.SHR_LONG,
        Opcode.USHR_LONG,
        Opcode.ADD_DOUBLE,
        Opcode.SUB_DOUBLE,
        Opcode.MUL_DOUBLE,
        Opcode.DIV_DOUBLE,
        Opcode.REM_DOUBLE,
        Opcode.ADD_LONG_2ADDR,
        Opcode.SUB_LONG_2ADDR,
        Opcode.MUL_LONG_2ADDR,
        Opcode.DIV_LONG_2ADDR,
        Opcode.REM_LONG_2ADDR,
        Opcode.AND_LONG_2ADDR,
        Opcode.OR_LONG_2ADDR,
        Opcode.XOR_LONG_2ADDR,
        Opcode.SHL_LONG_2ADDR,
        Opcode.SHR_LONG_2ADDR,
        Opcode.USHR_LONG_2ADDR,
        Opcode.ADD_DOUBLE_2ADDR,
        Opcode.SUB_DOUBLE_2ADDR,
        Opcode.MUL_DOUBLE_2ADDR,
        Opcode.DIV_DOUBLE_2ADDR,
        Opcode.REM_DOUBLE_2ADDR -> true
        else -> false
    }

    fun isWideSrcOp(opcode: Opcode): Boolean = when (opcode) {
        Opcode.MOVE_WIDE,
        Opcode.MOVE_WIDE_FROM16,
        Opcode.MOVE_WIDE_16,
        Opcode.RETURN_WIDE,
        Opcode.IPUT_WIDE,
        Opcode.SPUT_WIDE,
        Opcode.APUT_WIDE,
        Opcode.CMP_LONG,
        Opcode.CMPL_DOUBLE,
        Opcode.CMPG_DOUBLE,
        Opcode.NEG_LONG,
        Opcode.NOT_LONG,
        Opcode.NEG_DOUBLE,
        Opcode.LONG_TO_INT,
        Opcode.LONG_TO_FLOAT,
        Opcode.LONG_TO_DOUBLE,
        Opcode.DOUBLE_TO_INT,
        Opcode.DOUBLE_TO_LONG,
        Opcode.DOUBLE_TO_FLOAT,
        Opcode.ADD_LONG,
        Opcode.SUB_LONG,
        Opcode.MUL_LONG,
        Opcode.DIV_LONG,
        Opcode.REM_LONG,
        Opcode.AND_LONG,
        Opcode.OR_LONG,
        Opcode.XOR_LONG,
        Opcode.SHL_LONG,
        Opcode.SHR_LONG,
        Opcode.USHR_LONG,
        Opcode.ADD_DOUBLE,
        Opcode.SUB_DOUBLE,
        Opcode.MUL_DOUBLE,
        Opcode.DIV_DOUBLE,
        Opcode.REM_DOUBLE,
        Opcode.ADD_LONG_2ADDR,
        Opcode.SUB_LONG_2ADDR,
        Opcode.MUL_LONG_2ADDR,
        Opcode.DIV_LONG_2ADDR,
        Opcode.REM_LONG_2ADDR,
        Opcode.AND_LONG_2ADDR,
        Opcode.OR_LONG_2ADDR,
        Opcode.XOR_LONG_2ADDR,
        Opcode.SHL_LONG_2ADDR,
        Opcode.SHR_LONG_2ADDR,
        Opcode.USHR_LONG_2ADDR,
        Opcode.ADD_DOUBLE_2ADDR,
        Opcode.SUB_DOUBLE_2ADDR,
        Opcode.MUL_DOUBLE_2ADDR,
        Opcode.DIV_DOUBLE_2ADDR,
        Opcode.REM_DOUBLE_2ADDR -> true
        else -> false
    }

    fun isShiftLongOp(opcode: Opcode): Boolean = when (opcode) {
        Opcode.SHL_LONG,
        Opcode.SHR_LONG,
        Opcode.USHR_LONG,
        Opcode.SHL_LONG_2ADDR,
        Opcode.SHR_LONG_2ADDR,
        Opcode.USHR_LONG_2ADDR -> true
        else -> false
    }

    fun is2AddrOp(opcode: Opcode): Boolean = opcode.name.endsWith("_2ADDR")

    fun isIfTwoRegOp(opcode: Opcode): Boolean = when (opcode) {
        Opcode.IF_EQ,
        Opcode.IF_NE,
        Opcode.IF_LT,
        Opcode.IF_GE,
        Opcode.IF_GT,
        Opcode.IF_LE -> true
        else -> false
    }

    fun isIputOp(opcode: Opcode): Boolean = when (opcode) {
        Opcode.IPUT,
        Opcode.IPUT_WIDE,
        Opcode.IPUT_OBJECT,
        Opcode.IPUT_BOOLEAN,
        Opcode.IPUT_BYTE,
        Opcode.IPUT_CHAR,
        Opcode.IPUT_SHORT -> true
        else -> false
    }

    fun isAputOp(opcode: Opcode): Boolean = when (opcode) {
        Opcode.APUT,
        Opcode.APUT_WIDE,
        Opcode.APUT_OBJECT,
        Opcode.APUT_BOOLEAN,
        Opcode.APUT_BYTE,
        Opcode.APUT_CHAR,
        Opcode.APUT_SHORT -> true
        else -> false
    }

    fun isOneRegWriteOnlyOp(opcode: Opcode): Boolean = when (opcode) {
        Opcode.CONST_4,
        Opcode.CONST_16,
        Opcode.CONST,
        Opcode.CONST_HIGH16,
        Opcode.CONST_WIDE_16,
        Opcode.CONST_WIDE_32,
        Opcode.CONST_WIDE,
        Opcode.CONST_WIDE_HIGH16,
        Opcode.CONST_STRING,
        Opcode.CONST_STRING_JUMBO,
        Opcode.CONST_CLASS,
        Opcode.CONST_METHOD_HANDLE,
        Opcode.CONST_METHOD_TYPE,
        Opcode.NEW_INSTANCE,
        Opcode.SGET,
        Opcode.SGET_WIDE,
        Opcode.SGET_OBJECT,
        Opcode.SGET_BOOLEAN,
        Opcode.SGET_BYTE,
        Opcode.SGET_CHAR,
        Opcode.SGET_SHORT,
        Opcode.MOVE_RESULT,
        Opcode.MOVE_RESULT_WIDE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.MOVE_EXCEPTION -> true
        else -> false
    }

    fun isOneRegReadOnlyOp(opcode: Opcode): Boolean = when (opcode) {
        Opcode.CHECK_CAST,
        Opcode.IF_EQZ,
        Opcode.IF_NEZ,
        Opcode.IF_LTZ,
        Opcode.IF_GEZ,
        Opcode.IF_GTZ,
        Opcode.IF_LEZ,
        Opcode.RETURN,
        Opcode.RETURN_WIDE,
        Opcode.RETURN_OBJECT,
        Opcode.THROW,
        Opcode.MONITOR_ENTER,
        Opcode.MONITOR_EXIT,
        Opcode.SPUT,
        Opcode.SPUT_WIDE,
        Opcode.SPUT_OBJECT,
        Opcode.SPUT_BOOLEAN,
        Opcode.SPUT_BYTE,
        Opcode.SPUT_CHAR,
        Opcode.SPUT_SHORT,
        Opcode.PACKED_SWITCH,
        Opcode.SPARSE_SWITCH,
        Opcode.FILL_ARRAY_DATA -> true
        else -> false
    }

    fun addReg(target: MutableSet<Int>, r: Int, wide: Boolean) {
        target.add(r)
        if (wide) target.add(r + 1)
    }

    val visited = BooleanArray(insns.size)
    val worklist = ArrayDeque<Int>()
    worklist.add(startIndex)
    visited[startIndex] = true

    while (worklist.isNotEmpty()) {
        val idx = worklist.removeFirst()
        val insn = insns[idx]
        val op = insn.opcode

        val reads = HashSet<Int>()
        val writes = HashSet<Int>()

        when (insn) {
            is FiveRegisterInstruction -> {
                val args = intArrayOf(
                    insn.registerC,
                    insn.registerD,
                    insn.registerE,
                    insn.registerF,
                    insn.registerG,
                )
                for (i in 0 until minOf(insn.registerCount, 5)) {
                    reads.add(args[i])
                }
            }
            is RegisterRangeInstruction -> {
                for (r in insn.startRegister until (insn.startRegister + insn.registerCount)) {
                    reads.add(r)
                }
            }
            is ThreeRegisterInstruction -> {
                val wideDest = isWideDestOp(op)
                val wideSrc = isWideSrcOp(op)
                if (isAputOp(op)) {
                    addReg(reads, insn.registerA, op == Opcode.APUT_WIDE)
                    reads.add(insn.registerB)
                    reads.add(insn.registerC)
                } else {
                    addReg(writes, insn.registerA, wideDest)
                    addReg(reads, insn.registerB, wideSrc)
                    addReg(reads, insn.registerC, wideSrc && !isShiftLongOp(op))
                }
            }
            is TwoRegisterInstruction -> {
                val wideDest = isWideDestOp(op)
                val wideSrc = isWideSrcOp(op)
                when {
                    isIfTwoRegOp(op) -> {
                        reads.add(insn.registerA)
                        reads.add(insn.registerB)
                    }
                    isIputOp(op) -> {
                        addReg(reads, insn.registerA, op == Opcode.IPUT_WIDE)
                        reads.add(insn.registerB)
                    }
                    is2AddrOp(op) -> {
                        addReg(reads, insn.registerA, wideDest)
                        addReg(reads, insn.registerB, wideSrc && !isShiftLongOp(op))
                        addReg(writes, insn.registerA, wideDest)
                    }
                    else -> {
                        addReg(reads, insn.registerB, wideSrc)
                        addReg(writes, insn.registerA, wideDest)
                    }
                }
            }
            is OneRegisterInstruction -> {
                when {
                    isOneRegWriteOnlyOp(op) -> addReg(writes, insn.registerA, isWideDestOp(op))
                    isOneRegReadOnlyOp(op) -> addReg(reads, insn.registerA, isWideSrcOp(op))
                    else -> return false
                }
            }
            else -> {
                when (op) {
                    Opcode.NOP,
                    Opcode.RETURN_VOID,
                    Opcode.GOTO,
                    Opcode.GOTO_16,
                    Opcode.GOTO_32 -> Unit
                    else -> return false
                }
            }
        }

        if (reg in reads) return false
        if (reg in writes) continue

        when (op) {
            Opcode.RETURN_VOID,
            Opcode.RETURN,
            Opcode.RETURN_WIDE,
            Opcode.RETURN_OBJECT,
            Opcode.THROW -> Unit
            Opcode.PACKED_SWITCH,
            Opcode.SPARSE_SWITCH -> return false
            else -> {
                if (insn is OffsetInstruction) {
                    val targetIdx = offsetToIdx[offsets[idx] + insn.codeOffset] ?: return false
                    if (!visited[targetIdx]) {
                        visited[targetIdx] = true
                        worklist.add(targetIdx)
                    }
                    if (op != Opcode.GOTO && op != Opcode.GOTO_16 && op != Opcode.GOTO_32) {
                        val nextIdx = idx + 1
                        if (nextIdx < insns.size && !visited[nextIdx]) {
                            visited[nextIdx] = true
                            worklist.add(nextIdx)
                        }
                    }
                } else {
                    val nextIdx = idx + 1
                    if (nextIdx < insns.size && !visited[nextIdx]) {
                        visited[nextIdx] = true
                        worklist.add(nextIdx)
                    }
                }
            }
        }
    }

    return true
}

private fun MutableMethod.addEarlyHideGuard(bridgeBooleanGetter: String) {
    if (p0Register < 1) {
        throw PatchException(
            "Cannot safely use v0 as scratch register at index 0 in ${this.definingClass}.${this.name} (p0=$p0Register)"
        )
    }
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->$bridgeBooleanGetter()Z
            move-result v0
            if-eqz v0, :mt_show_module
            return-void
            :mt_show_module
            nop
        """.trimIndent(),
    )
}

private fun replaceHomeBridgeMethod(
    bridgeClass: MutableClass,
    methodName: String,
    registerCount: Int,
    smali: String,
) {
    val oldMethod = bridgeClass.methods.singleOrNull { it.name == methodName }
        ?: throw PatchException("Bridge method not found: $EXPRESSIVE_HOME_BRIDGE_CLASS->$methodName")

    val newMethod = ImmutableMethod(
        bridgeClass.type,
        oldMethod.name,
        oldMethod.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
        oldMethod.returnType,
        oldMethod.accessFlags,
        oldMethod.annotations,
        oldMethod.hiddenApiRestrictions,
        MutableMethodImplementation(registerCount),
    ).toMutable()

    newMethod.addInstructionsWithLabels(0, smali.trimIndent())

    bridgeClass.methods.remove(oldMethod)
    bridgeClass.methods.add(newMethod)
}

@Suppress("unused")
val expressiveHomePatch = patch(
    name = "M3 homepage",
    description = "Redesigns the Homepage with selectable Expressive (PixelPlayer) and Clean M3 (Rhythm/Metrolist) presets, ambient top glow, greeting & tonal app bar pills, morphing Vibe chips, Hero Mix & Monet list cards, expressive Artist shapes, pull-to-refresh, and banner decluttering.",
    default = true,
) {
    dependsOn(materialYouThemePatch)

    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val homeStylePresetOption by stringOption(
        key = "homeStylePreset",
        default = "expressive",
        values = HOME_STYLE_PRESET_CHOICES,
        title = "Homepage style preset",
        description = "Expressive (PixelPlayer-inspired: greeting, Monet glow, organic artist pebbles, squircle Quick-Play) or Clean M3 (Rhythm/Metrolist-inspired: sleek cards, circle+ring artists, subtle wash). Also customizable live in Settings → MaterialTidal.",
        required = true,
    )

    val homeHeaderStyleOption by stringOption(
        key = "homeHeaderStyle",
        default = "auto",
        values = HOME_HEADER_STYLE_CHOICES,
        title = "Header & action bar style",
        description = "Controls time-of-day greeting and circular tonal action pills in the Homepage top bar (also adjustable in Settings → MaterialTidal).",
        required = true,
    )

    val homeAmbientGlowOption by stringOption(
        key = "homeAmbientGlow",
        default = "auto",
        values = HOME_AMBIENT_GLOW_CHOICES,
        title = "Ambient top glow",
        description = "Adds a soft vertical Monet wash behind the Homepage header (automatically disabled in AMOLED pure black mode; also adjustable in Settings → MaterialTidal).",
        required = true,
    )

    val homeArtistShapeOption by stringOption(
        key = "homeArtistShape",
        default = "auto",
        values = HOME_ARTIST_SHAPE_CHOICES,
        title = "Artist artwork shape",
        description = "Shape and Monet ring styling for circular Artist cards (also adjustable in Settings → MaterialTidal).",
        required = true,
    )

    val homeCoverRadiusStyleOption by stringOption(
        key = "homeCoverRadiusStyle",
        default = "expressive",
        values = HOME_RADIUS_CHOICES,
        title = "Cover & shortcut corner shape",
        description = "Corner radius style for album/playlist carousel artwork and quick-access shortcut cards (can also be changed in Settings → MaterialTidal; restart recommended).",
        required = true,
    )

    val enablePullToRefreshOption by booleanOption(
        key = "enableHomePullToRefresh",
        default = true,
        title = "Homepage pull-to-refresh",
        description = "Enables pull-to-refresh at the top of the Homepage feed (also toggleable in Settings → MaterialTidal).",
        required = true,
    )

    val hideHeadlinersBannerOption by booleanOption(
        key = "hideHomeHeadlinersBanner",
        default = true,
        title = "Hide Headliners upload banner",
        description = "Hides the top creator upload promotional banner on the Homepage (also adjustable live in Settings → MaterialTidal).",
        required = true,
    )

    val hidePromoModulesOption by booleanOption(
        key = "hideHomePromoModules",
        default = true,
        title = "Hide promo modules",
        description = "Hides promotional banners shown between Homepage music carousels (also adjustable live in Settings → MaterialTidal).",
        required = true,
    )

    val hideMerchModulesOption by booleanOption(
        key = "hideHomeMerchModules",
        default = true,
        title = "Hide merch store modules",
        description = "Hides merchandise shopping carousels from the Homepage (also adjustable live in Settings → MaterialTidal).",
        required = true,
    )

    execute {
        // 1. Configure MaterialYouConfig homepage options.
        val stylePresetInt = stylePresetChoiceToInt(homeStylePresetOption)
        val headerStyleInt = headerStyleChoiceToInt(homeHeaderStyleOption)
        val ambientGlowInt = ambientGlowChoiceToInt(homeAmbientGlowOption)
        val artistShapeInt = artistShapeChoiceToInt(homeArtistShapeOption)
        val radiusDp = radiusChoiceToDpInt(homeCoverRadiusStyleOption)

        val configClass = mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS)
        configClass.methods.single { it.name == "isExpressiveHomePatchInstalled" }.returnEarly(true)
        configClass.methods.single { it.name == "isExpressiveHomeEnabled" }.returnEarly(true)
        configClass.methods.single { it.name == "defaultHomeStylePreset" }.returnEarly(stylePresetInt)
        configClass.methods.single { it.name == "defaultHomeHeaderStyle" }.returnEarly(headerStyleInt)
        configClass.methods.single { it.name == "defaultHomeAmbientGlow" }.returnEarly(ambientGlowInt)
        configClass.methods.single { it.name == "defaultHomeArtistShape" }.returnEarly(artistShapeInt)
        configClass.methods.single { it.name == "defaultHomeCoverCornerRadiusInt" }.returnEarly(radiusDp)
        configClass.methods.single { it.name == "defaultHomeShortcutCornerRadiusInt" }.returnEarly(radiusDp)
        configClass.methods.single { it.name == "getHomeShortcutHeightInt" }.returnEarly(66)
        configClass.methods.single { it.name == "defaultHomePullToRefreshEnabled" }
            .returnEarly(enablePullToRefreshOption ?: true)
        configClass.methods.single { it.name == "defaultHideHomeHeadlinersBanner" }
            .returnEarly(hideHeadlinersBannerOption ?: true)
        configClass.methods.single { it.name == "defaultHideHomePromoModules" }
            .returnEarly(hidePromoModulesOption ?: true)
        configClass.methods.single { it.name == "defaultHideHomeMerchModules" }
            .returnEarly(hideMerchModulesOption ?: true)

        // 2. Populate ExpressiveHomeBridge Compose helper methods (keeping tidal.mpe 100% pure Android SDK).
        val homeBridgeClass = mutableClassDefBy(EXPRESSIVE_HOME_BRIDGE_CLASS)

        // Resolve Compose Function1 interface & Kotlin Unit singleton dynamically across TIDAL versions.
        val drawModifierClass = mutableClassDefBy("Landroidx/compose/ui/draw/DrawModifierKt;")
        val drawWithContentMethod = drawModifierClass.methods.singleOrNull {
            it.name == "drawWithContent" && it.parameterTypes.size == 2
        } ?: throw PatchException("Missing DrawModifierKt.drawWithContent")
        val function1Type = drawWithContentMethod.parameterTypes[1].toString()

        val titleLambdaMethod = HomeAppBarTitleLambdaFingerprint.matchSingle().method
        val unitSgetField = titleLambdaMethod.instructions
            .asReversed()
            .firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.SGET_OBJECT) {
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                        it.definingClass == it.type
                    }
                } else {
                    null
                }
            } ?: throw PatchException("Could not resolve Kotlin Unit singleton field from AppBar title lambda")
        val unitType = unitSgetField.definingClass
        val unitFieldName = unitSgetField.name

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyHomeRootBackground",
            registerCount = 9,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                invoke-static { p1 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->getOrCreateTopBlurDrawAdapter(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $function1Type
                invoke-static { p0, v0 }, Landroidx/compose/ui/draw/DrawModifierKt;->drawWithContent(Landroidx/compose/ui/Modifier;$function1Type)Landroidx/compose/ui/Modifier;
                move-result-object p0
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->isHomeAmbientGlowEnabled()Z
                move-result v0
                if-eqz v0, :mt_solid_bg
                new-instance v6, Ljava/util/ArrayList;
                const/4 v0, 0x2
                invoke-direct { v6, v0 }, Ljava/util/ArrayList;-><init>(I)V
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getHomeAmbientGlowTopCompose()J
                move-result-wide v0
                invoke-static { v0, v1 }, Landroidx/compose/ui/graphics/Color;->box-impl(J)Landroidx/compose/ui/graphics/Color;
                move-result-object v2
                invoke-virtual { v6, v2 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getHomeTopBarBgCompose()J
                move-result-wide v0
                invoke-static { v0, v1 }, Landroidx/compose/ui/graphics/Color;->box-impl(J)Landroidx/compose/ui/graphics/Color;
                move-result-object v2
                invoke-virtual { v6, v2 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                sget-object v0, Landroidx/compose/ui/graphics/Brush;->Companion:Landroidx/compose/ui/graphics/Brush${'$'}Companion;
                move-object v1, v6
                const/high16 v2, 0x43700000
                const/high16 v3, 0x44430000
                const/4 v4, 0x0
                const/16 v5, 0x8
                const/4 v6, 0x0
                invoke-static/range { v0 .. v6 }, Landroidx/compose/ui/graphics/Brush${'$'}Companion;->verticalGradient-8A-3gB4${'$'}default(Landroidx/compose/ui/graphics/Brush${'$'}Companion;Ljava/util/List;FFIILjava/lang/Object;)Landroidx/compose/ui/graphics/Brush;
                move-result-object v1
                move-object/from16 v0, p0
                const/4 v2, 0x0
                const/4 v3, 0x0
                const/4 v4, 0x6
                const/4 v5, 0x0
                invoke-static/range { v0 .. v5 }, Landroidx/compose/foundation/BackgroundKt;->background${'$'}default(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Brush;Landroidx/compose/ui/graphics/Shape;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
                :mt_solid_bg
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getHomeTopBarBgCompose()J
                move-result-wide v1
                move-object/from16 v0, p0
                const/4 v3, 0x0
                const/4 v4, 0x2
                const/4 v5, 0x0
                invoke-static/range { v0 .. v5 }, Landroidx/compose/foundation/BackgroundKt;->background-bw27NRU${'$'}default(Landroidx/compose/ui/Modifier;JLandroidx/compose/ui/graphics/Shape;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "readLazyListFirstVisibleIndex",
            registerCount = 2,
            """
                instance-of v0, p0, Landroidx/compose/foundation/lazy/LazyListState;
                if-eqz v0, :mt_zero
                check-cast p0, Landroidx/compose/foundation/lazy/LazyListState;
                invoke-virtual { p0 }, Landroidx/compose/foundation/lazy/LazyListState;->getFirstVisibleItemIndex()I
                move-result v0
                return v0
                :mt_zero
                const/4 v0, 0x0
                return v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "readLazyListFirstVisibleOffset",
            registerCount = 2,
            """
                instance-of v0, p0, Landroidx/compose/foundation/lazy/LazyListState;
                if-eqz v0, :mt_zero
                check-cast p0, Landroidx/compose/foundation/lazy/LazyListState;
                invoke-virtual { p0 }, Landroidx/compose/foundation/lazy/LazyListState;->getFirstVisibleItemScrollOffset()I
                move-result v0
                return v0
                :mt_zero
                const/4 v0, 0x0
                return v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "readTopBarHeightOffset",
            registerCount = 2,
            """
                instance-of v0, p0, Landroidx/compose/material3/TopAppBarScrollBehavior;
                if-eqz v0, :mt_zero
                check-cast p0, Landroidx/compose/material3/TopAppBarScrollBehavior;
                invoke-interface { p0 }, Landroidx/compose/material3/TopAppBarScrollBehavior;->getState()Landroidx/compose/material3/TopAppBarState;
                move-result-object v0
                if-eqz v0, :mt_zero
                invoke-virtual { v0 }, Landroidx/compose/material3/TopAppBarState;->getHeightOffset()F
                move-result v0
                return v0
                :mt_zero
                const/4 v0, 0x0
                return v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "readTopBarHeightOffsetLimit",
            registerCount = 2,
            """
                instance-of v0, p0, Landroidx/compose/material3/TopAppBarScrollBehavior;
                if-eqz v0, :mt_zero
                check-cast p0, Landroidx/compose/material3/TopAppBarScrollBehavior;
                invoke-interface { p0 }, Landroidx/compose/material3/TopAppBarScrollBehavior;->getState()Landroidx/compose/material3/TopAppBarState;
                move-result-object v0
                if-eqz v0, :mt_zero
                invoke-virtual { v0 }, Landroidx/compose/material3/TopAppBarState;->getHeightOffsetLimit()F
                move-result v0
                return v0
                :mt_zero
                const/4 v0, 0x0
                return v0
            """,
        )

        // Wire ExpressiveHomeTopBlurDrawAdapter -> Function1<ContentDrawScope, Unit>
        val topBlurDrawAdapterClass = mutableClassDefBy(EXPRESSIVE_HOME_TOP_BLUR_DRAW_ADAPTER_CLASS)
        if (!topBlurDrawAdapterClass.interfaces.contains(function1Type)) {
            topBlurDrawAdapterClass.interfaces.add(function1Type)
        }
        replaceHomeBridgeMethod(
            topBlurDrawAdapterClass,
            "invoke",
            registerCount = 14,
            """
                check-cast p1, Landroidx/compose/ui/graphics/drawscope/ContentDrawScope;
                invoke-interface { p1 }, Landroidx/compose/ui/graphics/drawscope/ContentDrawScope;->drawContent()V
                move-object v5, p1
                check-cast v5, Landroidx/compose/ui/graphics/drawscope/DrawScope;
                invoke-interface { v5 }, Landroidx/compose/ui/graphics/drawscope/DrawScope;->getSize-NH-jbRc()J
                move-result-wide v2
                move-object v0, v5
                check-cast v0, Landroidx/compose/ui/unit/Density;
                invoke-interface { v0 }, Landroidx/compose/ui/unit/Density;->getDensity()F
                move-result v4
                invoke-interface { v5 }, Landroidx/compose/ui/graphics/drawscope/DrawScope;->getDrawContext()Landroidx/compose/ui/graphics/drawscope/DrawContext;
                move-result-object v6
                invoke-interface { v6 }, Landroidx/compose/ui/graphics/drawscope/DrawContext;->getCanvas()Landroidx/compose/ui/graphics/Canvas;
                move-result-object v7
                invoke-static { v7 }, Landroidx/compose/ui/graphics/AndroidCanvas_androidKt;->getNativeCanvas(Landroidx/compose/ui/graphics/Canvas;)Landroid/graphics/Canvas;
                move-result-object v1
                move-object v0, p0
                invoke-virtual/range { v0 .. v4 }, $EXPRESSIVE_HOME_TOP_BLUR_DRAW_ADAPTER_CLASS->beginTopBlurCapture(Landroid/graphics/Canvas;JF)Landroid/graphics/RecordingCanvas;
                move-result-object v8
                if-eqz v8, :mt_skip_top_blur
                invoke-static { v8 }, Landroidx/compose/ui/graphics/AndroidCanvas_androidKt;->Canvas(Landroid/graphics/Canvas;)Landroidx/compose/ui/graphics/Canvas;
                move-result-object v9
                invoke-interface { v6, v9 }, Landroidx/compose/ui/graphics/drawscope/DrawContext;->setCanvas(Landroidx/compose/ui/graphics/Canvas;)V
                invoke-interface { p1 }, Landroidx/compose/ui/graphics/drawscope/ContentDrawScope;->drawContent()V
                invoke-interface { v6, v7 }, Landroidx/compose/ui/graphics/drawscope/DrawContext;->setCanvas(Landroidx/compose/ui/graphics/Canvas;)V
                move-object v0, p0
                invoke-virtual/range { v0 .. v4 }, $EXPRESSIVE_HOME_TOP_BLUR_DRAW_ADAPTER_CLASS->finishAndDrawTopBlur(Landroid/graphics/Canvas;JF)V
                :mt_skip_top_blur
                sget-object v0, $unitType->$unitFieldName:$unitType
                return-object v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyHomeAppBarIconOuter",
            registerCount = 9,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->shouldStyleAppBarIcons()Z
                move-result v0
                if-eqz v0, :mt_fallback
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getHomeAppBarIconCornerRadiusDp()F
                move-result v0
                invoke-static { v0 }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-0680j_4(F)Landroidx/compose/foundation/shape/RoundedCornerShape;
                move-result-object v6
                move-object/from16 v0, p0
                const/high16 v1, 0x40800000
                const/4 v2, 0x0
                invoke-static { v0, v1, v2 }, Landroidx/compose/foundation/layout/PaddingKt;->padding-VpY3zN4(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;
                move-result-object v0
                invoke-static { v0, v6 }, Landroidx/compose/ui/draw/ClipKt;->clip(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getHomeAppBarIconBgCompose()J
                move-result-wide v1
                invoke-static { v0, v1, v2, v6 }, Landroidx/compose/foundation/BackgroundKt;->background-bw27NRU(Landroidx/compose/ui/Modifier;JLandroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
                :mt_fallback
                move-object/from16 v0, p0
                move/from16 v1, p1
                invoke-static { v0, v1 }, Landroidx/compose/foundation/layout/PaddingKt;->padding-3ABfNKs(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyHomeAppBarIconInnerPadding",
            registerCount = 3,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->shouldStyleAppBarIcons()Z
                move-result v0
                if-eqz v0, :mt_skip
                const/high16 v1, 0x41000000
                invoke-static { p0, v1 }, Landroidx/compose/foundation/layout/PaddingKt;->padding-3ABfNKs(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
                :mt_skip
                return-object p0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyViewAllPillBackground",
            registerCount = 6,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                invoke-static {}, $MATERIAL_YOU_CONFIG_CLASS->isExpressiveHomeEnabled()Z
                move-result v0
                if-eqz v0, :mt_skip
                invoke-static {}, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->getCircleShape()Landroidx/compose/foundation/shape/RoundedCornerShape;
                move-result-object v4
                invoke-static { p0, v4 }, Landroidx/compose/ui/draw/ClipKt;->clip(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getViewAllPillBgCompose()J
                move-result-wide v1
                invoke-static { v0, v1, v2, v4 }, Landroidx/compose/foundation/BackgroundKt;->background-bw27NRU(Landroidx/compose/ui/Modifier;JLandroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
                :mt_skip
                return-object p0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyViewAllPillPadding",
            registerCount = 3,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                invoke-static {}, $MATERIAL_YOU_CONFIG_CLASS->isExpressiveHomeEnabled()Z
                move-result v0
                if-eqz v0, :mt_skip
                const/high16 v0, 0x41200000
                const/high16 v1, 0x40800000
                invoke-static { p0, v0, v1 }, Landroidx/compose/foundation/layout/PaddingKt;->padding-VpY3zN4(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
                :mt_skip
                return-object p0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyVibeChipBorder",
            registerCount = 4,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                return-object p0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyShortcutCardBorder",
            registerCount = 7,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                return-object p0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "getShortcutCardShape",
            registerCount = 8,
            """
                invoke-static { p0, p1 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardCornerMask(Ljava/lang/String;Ljava/lang/String;)I
                move-result v4
                const/4 v5, 0x1
                invoke-static { v4, v5 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardCornerDp(II)F
                move-result v0
                const/4 v5, 0x2
                invoke-static { v4, v5 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardCornerDp(II)F
                move-result v1
                const/4 v5, 0x4
                invoke-static { v4, v5 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardCornerDp(II)F
                move-result v2
                const/16 v5, 0x8
                invoke-static { v4, v5 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardCornerDp(II)F
                move-result v3
                invoke-static { v0, v1, v2, v3 }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-a9UjIt4(FFFF)Landroidx/compose/foundation/shape/RoundedCornerShape;
                move-result-object v0
                return-object v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "stripBorder",
            registerCount = 6,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                return-object p0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyQuickPlayIconColorFilter",
            registerCount = 6,
            """
                invoke-static {}, $MATERIAL_YOU_CONFIG_CLASS->isExpressiveHomeEnabled()Z
                move-result v0
                if-eqz v0, :mt_skip
                sget-object v0, Landroidx/compose/ui/graphics/ColorFilter;->Companion:Landroidx/compose/ui/graphics/ColorFilter${'$'}Companion;
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getQuickPlayIconTintCompose()J
                move-result-wide v1
                sget-object v4, Landroidx/compose/ui/graphics/BlendMode;->Companion:Landroidx/compose/ui/graphics/BlendMode${'$'}Companion;
                invoke-virtual { v4 }, Landroidx/compose/ui/graphics/BlendMode${'$'}Companion;->getSrcIn-0nO6VwU()I
                move-result v3
                invoke-virtual { v0, v1, v2, v3 }, Landroidx/compose/ui/graphics/ColorFilter${'$'}Companion;->tint-xETnrds(JI)Landroidx/compose/ui/graphics/ColorFilter;
                move-result-object v0
                return-object v0
                :mt_skip
                const/4 v0, 0x0
                return-object v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyArtistArtworkShapeAndRing",
            registerCount = 8,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getEffectiveHomeArtistShape()I
                move-result v0
                const/4 v1, 0x1
                if-ne v0, v1, :mt_not_organic
                const/16 v0, 0x2a
                const/16 v1, 0x18
                const/16 v2, 0x2a
                const/16 v3, 0x18
                invoke-static { v0, v1, v2, v3 }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape(IIII)Landroidx/compose/foundation/shape/RoundedCornerShape;
                move-result-object v6
                const/4 v5, 0x0
                goto :mt_clip
                :mt_not_organic
                const/4 v1, 0x2
                if-ne v0, v1, :mt_circle
                const/16 v0, 0x1e
                invoke-static { v0 }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape(I)Landroidx/compose/foundation/shape/RoundedCornerShape;
                move-result-object v6
                const/4 v5, 0x0
                goto :mt_clip
                :mt_circle
                invoke-static {}, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->getCircleShape()Landroidx/compose/foundation/shape/RoundedCornerShape;
                move-result-object v6
                const/4 v5, 0x0
                :mt_clip
                invoke-static { p0, v6 }, Landroidx/compose/ui/draw/ClipKt;->clip(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                if-eqz v5, :mt_done
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getArtistRingWidthDp()F
                move-result v1
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getArtistRingColorCompose()J
                move-result-wide v2
                move-object v4, v6
                invoke-static/range { v0 .. v4 }, Landroidx/compose/foundation/BorderKt;->border-xT4_qwU(Landroidx/compose/ui/Modifier;FJLandroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;
                move-result-object v0
                :mt_done
                return-object v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyArtistGridCardOuterModifier",
            registerCount = 10,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                return-object p0
            """,
        )

        // Wire ExpressiveComposeCoverDrawAdapter -> Function1<ContentDrawScope, Unit>
        val coverDrawAdapterClass = mutableClassDefBy(EXPRESSIVE_COMPOSE_COVER_DRAW_ADAPTER_CLASS)
        if (!coverDrawAdapterClass.interfaces.contains(function1Type)) {
            coverDrawAdapterClass.interfaces.add(function1Type)
        }
        replaceHomeBridgeMethod(
            coverDrawAdapterClass,
            "invoke",
            registerCount = 9,
            """
                check-cast p1, Landroidx/compose/ui/graphics/drawscope/ContentDrawScope;
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getComposePlayGenState()Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :mt_skip_gen
                invoke-static { v0 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->readComposeFloatState(Ljava/lang/Object;)F
                move-result v0
                :mt_skip_gen
                iget-object v0, p0, $EXPRESSIVE_COMPOSE_COVER_DRAW_ADAPTER_CLASS->imageKey:Ljava/lang/Object;
                iget-object v6, p0, $EXPRESSIVE_COMPOSE_COVER_DRAW_ADAPTER_CLASS->imageLoader:Ljava/lang/Object;
                invoke-static { v0, v6 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->isComposeCoverPlaying(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v4
                if-eqz v4, :mt_skip_tick
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getComposeAnimTickState()Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :mt_skip_tick
                invoke-static { v0 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->readComposeFloatState(Ljava/lang/Object;)F
                move-result v0
                :mt_skip_tick
                move-object v0, p1
                check-cast v0, Landroidx/compose/ui/graphics/drawscope/DrawScope;
                invoke-interface { v0 }, Landroidx/compose/ui/graphics/drawscope/DrawScope;->getSize-NH-jbRc()J
                move-result-wide v1
                invoke-interface { v0 }, Landroidx/compose/ui/graphics/drawscope/DrawScope;->getDrawContext()Landroidx/compose/ui/graphics/drawscope/DrawContext;
                move-result-object v0
                invoke-interface { v0 }, Landroidx/compose/ui/graphics/drawscope/DrawContext;->getCanvas()Landroidx/compose/ui/graphics/Canvas;
                move-result-object v0
                invoke-static { v0 }, Landroidx/compose/ui/graphics/AndroidCanvas_androidKt;->getNativeCanvas(Landroidx/compose/ui/graphics/Canvas;)Landroid/graphics/Canvas;
                move-result-object v0
                iget v3, p0, $EXPRESSIVE_COMPOSE_COVER_DRAW_ADAPTER_CLASS->shapeSeed:I
                invoke-static/range { v0 .. v4 }, $EXPRESSIVE_COVER_SHAPE_VIEWS_CLASS->beginComposeDraw(Landroid/graphics/Canvas;JIZ)Z
                move-result v5
                invoke-interface { p1 }, Landroidx/compose/ui/graphics/drawscope/ContentDrawScope;->drawContent()V
                if-eqz v5, :mt_after_draw
                invoke-static/range { v0 .. v4 }, $EXPRESSIVE_COVER_SHAPE_VIEWS_CLASS->endComposeDraw(Landroid/graphics/Canvas;JIZ)V
                :mt_after_draw
                sget-object v0, $unitType->$unitFieldName:$unitType
                return-object v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "createComposeFloatState",
            registerCount = 2,
            """
                invoke-static { p0 }, Landroidx/compose/runtime/PrimitiveSnapshotStateKt;->mutableFloatStateOf(F)Landroidx/compose/runtime/MutableFloatState;
                move-result-object v0
                return-object v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "readComposeFloatState",
            registerCount = 2,
            """
                check-cast p0, Landroidx/compose/runtime/MutableFloatState;
                invoke-interface { p0 }, Landroidx/compose/runtime/MutableFloatState;->getFloatValue()F
                move-result v0
                return v0
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "writeComposeFloatState",
            registerCount = 3,
            """
                check-cast p0, Landroidx/compose/runtime/MutableFloatState;
                invoke-interface { p0, p1 }, Landroidx/compose/runtime/MutableFloatState;->setFloatValue(F)V
                return-void
            """,
        )

        replaceHomeBridgeMethod(
            homeBridgeClass,
            "applyExpressiveSquareArtworkModifier",
            registerCount = 5,
            """
                check-cast p0, Landroidx/compose/ui/Modifier;
                invoke-static {}, $MATERIAL_YOU_CONFIG_CLASS->isExpressiveCoverShapesEnabled()Z
                move-result v0
                if-eqz v0, :mt_skip_sq
                new-instance v0, $EXPRESSIVE_COMPOSE_COVER_DRAW_ADAPTER_CLASS
                invoke-direct { v0, p2, p1 }, $EXPRESSIVE_COMPOSE_COVER_DRAW_ADAPTER_CLASS-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
                check-cast v0, $function1Type
                invoke-static { p0, v0 }, Landroidx/compose/ui/draw/DrawModifierKt;->drawWithContent(Landroidx/compose/ui/Modifier;$function1Type)Landroidx/compose/ui/Modifier;
                move-result-object v0
                return-object v0
                :mt_skip_sq
                return-object p0
            """,
        )

        // Resolve Square Market MarketColor descriptor dynamically (Lwha;) & ensure it has <init>(I)V.
        val marketColorClass = MarketColorToStringFingerprint.matchSingle().classDef
        val marketColorType = marketColorClass.type
        if (marketColorClass.methods.none {
                it.name == "<init>" && it.parameterTypes == listOf("I") && it.returnType == "V"
            }
        ) {
            throw PatchException("MarketColor class $marketColorType lacks expected <init>(I)V constructor")
        }

        // Hook A: Grid/carousel artwork corner radius in Ll78;.<clinit>()V (shared across Album, Mix, Playlist, Track, Video GridItemCells).
        val gridCellClass = AlbumGridItemCellFingerprint.matchSingle().classDef
        val gridCellClinit = gridCellClass.methods.singleOrNull { it.name == "<clinit>" }
            ?: throw PatchException("Missing <clinit> on ${gridCellClass.type}")
        gridCellClinit.let { m ->
            val dpIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/unit/Dp;" &&
                            it.name == "constructor-impl" &&
                            it.parameterTypes == listOf("F")
                    } == true
            }
            if (dpIdx < 0) {
                throw PatchException("Could not find Dp.constructor-impl in ${gridCellClass.type}.<clinit>")
            }
            val reg = (m.getInstruction(dpIdx) as FiveRegisterInstruction).registerC
            m.addInstructions(
                dpIdx,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getGridCoverCornerRadiusDp()F
                    move-result v$reg
                """,
            )
        }

        // Hook B: Shortcut card height (field 'a:F' initialized first in ShortcutListModuleKt.<clinit>).
        ShortcutListModuleClinitFingerprint.matchSingle().method.let { m ->
            val dpIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/unit/Dp;" &&
                            it.name == "constructor-impl" &&
                            it.parameterTypes == listOf("F")
                    } == true
            }
            if (dpIdx < 0) {
                throw PatchException("Could not find Dp.constructor-impl in ShortcutListModuleKt.<clinit>")
            }
            val reg = (m.getInstruction(dpIdx) as FiveRegisterInstruction).registerC
            m.addInstructions(
                dpIdx,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardHeightDp()F
                    move-result v$reg
                """,
            )
        }

        // Hook C: ShortcutCard per-position grouped corners, elevated Monet tonal container color, and subtle Monet border.
        ShortcutCardFingerprint.matchSingle().method.let { m ->
            if (m.parameterTypes.size < 6 ||
                m.parameterTypes[4] != "Ljava/lang/String;" ||
                m.parameterTypes[5] != "Ljava/lang/String;"
            ) {
                throw PatchException(
                    "Unexpected ShortcutCard parameter layout: ${m.parameterTypes}"
                )
            }
            val moduleUuidReg = m.p0Register + 4
            val itemIdReg = m.p0Register + 5

            val edits = mutableListOf<Pair<Int, String>>()

            val roundIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/shape/RoundedCornerShapeKt;" &&
                            it.name == "RoundedCornerShape-0680j_4" &&
                            it.parameterTypes == listOf("F")
                    } == true
            }
            if (roundIdx < 0) {
                throw PatchException("Could not find RoundedCornerShape in ShortcutCard")
            }
            val shapeMove = m.getInstruction(roundIdx + 1)
            if (shapeMove.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after RoundedCornerShape in ShortcutCard, got ${shapeMove.opcode}")
            }
            val shapeReg = (shapeMove as OneRegisterInstruction).registerA

            edits += (roundIdx + 2) to """
                invoke-static/range { v$moduleUuidReg .. v$itemIdReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardShape(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v$shapeReg
                check-cast v$shapeReg, Landroidx/compose/foundation/shape/RoundedCornerShape;
            """.trimIndent()

            val colorCallIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.parameterTypes == listOf(marketColorType) && it.returnType == "J"
                    } == true
            }
            if (colorCallIdx < 0) {
                throw PatchException("Could not find MarketColor->Compose Long converter in ShortcutCard")
            }
            val moveWide = m.getInstruction(colorCallIdx + 1)
            if (moveWide.opcode != Opcode.MOVE_RESULT_WIDE) {
                throw PatchException("Expected move-result-wide after MarketColor->J in ShortcutCard, got ${moveWide.opcode}")
            }
            val bgReg = (moveWide as OneRegisterInstruction).registerA
            edits += (colorCallIdx + 2) to """
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardBgCompose()J
                move-result-wide v$bgReg
            """.trimIndent()

            val bgCallIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/BackgroundKt;" &&
                            it.name.startsWith("background-bw27NRU")
                    } == true
            }
            if (bgCallIdx < 0) {
                throw PatchException("Could not find BackgroundKt.background-bw27NRU in ShortcutCard")
            }
            val modMove = m.getInstruction(bgCallIdx + 1)
            if (modMove.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after background in ShortcutCard, got ${modMove.opcode}")
            }
            val modReg = (modMove as OneRegisterInstruction).registerA
            if (modReg > 15 || shapeReg > 15) {
                throw PatchException("Register out of 4-bit range in ShortcutCard: mod=v$modReg, shape=v$shapeReg")
            }
            edits += (bgCallIdx + 2) to """
                invoke-static { v$modReg, v$shapeReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyShortcutCardBorder(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$modReg
                check-cast v$modReg, Landroidx/compose/ui/Modifier;
            """.trimIndent()

            val padIdx = (bgCallIdx + 1 until m.instructions.size).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/PaddingKt;" &&
                            it.name == "padding-3ABfNKs" &&
                            it.parameterTypes == listOf("Landroidx/compose/ui/Modifier;", "F")
                    } == true
            } ?: throw PatchException("Could not find PaddingKt.padding-3ABfNKs after background in ShortcutCard")
            val padReg = (m.getInstruction(padIdx) as FiveRegisterInstruction).registerD
            if (padReg > 15) {
                throw PatchException("Register out of 4-bit range in ShortcutCard padding: pad=v$padReg")
            }
            edits += padIdx to """
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutCardInnerPaddingDp()F
                move-result v$padReg
            """.trimIndent()

            for ((idx, smali) in edits.sortedByDescending { it.first }) {
                m.addInstructions(idx, smali)
            }
        }

        // Hook C2: Register shortcut grid row/column positions for outer/inner corners and enforce uniform 4dp gaps.
        ShortcutListContainerFingerprint.matchSingle().method.let { m ->
            val edits = mutableListOf<Pair<Int, String>>()

            val chunkIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.parameterTypes == listOf("Ljava/lang/Iterable;", "I") &&
                            it.returnType == "Ljava/util/ArrayList;"
                    } == true
            }
            if (chunkIdx < 0) {
                throw PatchException("Could not find chunked(Iterable, Int) ArrayList call in ShortcutsModule")
            }
            val rowsMove = m.getInstruction(chunkIdx + 1)
            if (rowsMove.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after chunked call in ShortcutsModule, got ${rowsMove.opcode}")
            }
            val rowsReg = (rowsMove as OneRegisterInstruction).registerA
            val itemsInputReg = (m.getInstruction(chunkIdx) as FiveRegisterInstruction).registerC
            val itemsIgetIdx = (chunkIdx - 1 downTo maxOf(0, chunkIdx - 6)).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.IGET_OBJECT &&
                    (insn as TwoRegisterInstruction).registerA == itemsInputReg
            } ?: throw PatchException("Could not find viewState items iget-object before chunked call in ShortcutsModule")
            val itemsIget = m.getInstruction(itemsIgetIdx) as TwoRegisterInstruction
            val viewStateReg = itemsIget.registerB
            val viewStateType = ((itemsIget as ReferenceInstruction).reference as FieldReference).definingClass
            val moduleUuidField = m.instructions.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                        it.definingClass == viewStateType && it.type == "Ljava/lang/String;"
                    }
                } else {
                    null
                }
            } ?: throw PatchException("Could not find moduleUuid String field on $viewStateType in ShortcutsModule")
            if (rowsReg > 15 || viewStateReg > 15) {
                throw PatchException("Register out of 4-bit range in ShortcutsModule: rows=v$rowsReg, viewState=v$viewStateReg")
            }
            val uuidReg = (0..15).firstOrNull { r ->
                r != rowsReg && r != viewStateReg && isRegDeadAfter(m, chunkIdx + 2, r)
            } ?: throw PatchException("No dead 4-bit scratch register found after chunked call in ShortcutsModule (rows=v$rowsReg, viewState=v$viewStateReg)")
            edits += (chunkIdx + 2) to """
                iget-object v$uuidReg, v$viewStateReg, ${moduleUuidField.definingClass}->${moduleUuidField.name}:${moduleUuidField.type}
                invoke-static { v$rowsReg, v$uuidReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->registerShortcutGridRows(Ljava/lang/Object;Ljava/lang/String;)V
            """.trimIndent()

            val spacedByIndices = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/foundation/layout/Arrangement;" &&
                                it.name == "spacedBy-0680j_4" &&
                                it.parameterTypes == listOf("F") &&
                                it.returnType == "Landroidx/compose/foundation/layout/Arrangement\$HorizontalOrVertical;"
                        } == true
                }
                .map { it.index }
            if (spacedByIndices.size != 2) {
                throw PatchException("Expected 2 Arrangement.spacedBy-0680j_4 calls in ShortcutsModule, found ${spacedByIndices.size}")
            }
            for (idx in spacedByIndices) {
                val gapReg = (m.getInstruction(idx) as FiveRegisterInstruction).registerD
                if (gapReg > 15) {
                    throw PatchException("Register out of 4-bit range in ShortcutsModule spacedBy: gap=v$gapReg")
                }
                edits += idx to """
                    invoke-static { v$gapReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->resolveShortcutGridGapDp(F)F
                    move-result v$gapReg
                """.trimIndent()
            }

            for ((idx, smali) in edits.sortedByDescending { it.first }) {
                m.addInstructions(idx, smali)
            }
        }

        // Hook D: Shortcut card inner thumbnail concentric corner radius.
        ShortcutPlayableItemFingerprint.matchSingle().method.let { m ->
            val roundIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/shape/RoundedCornerShapeKt;" &&
                            it.name == "RoundedCornerShape-0680j_4" &&
                            it.parameterTypes == listOf("F")
                    } == true
            }
            if (roundIdx < 0) {
                throw PatchException("Could not find RoundedCornerShape in ShortcutListPlayableContentItem")
            }
            val radiusReg = (m.getInstruction(roundIdx) as FiveRegisterInstruction).registerC
            m.addInstructions(
                roundIdx,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutArtworkCornerRadiusDp()F
                    move-result v$radiusReg
                """,
            )
        }

        // Hook D2: Deeplink shortcut card ("My Tracks", "Rewind", etc.) inner thumbnail corner radius.
        ShortcutDeeplinkContentItemFingerprint.matchSingle().method.let { m ->
            val roundIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/shape/RoundedCornerShapeKt;" &&
                            it.name == "RoundedCornerShape-0680j_4" &&
                            it.parameterTypes == listOf("F")
                    } == true
            }
            if (roundIdx < 0) {
                throw PatchException("Could not find RoundedCornerShape in ShortcutListDeeplinkContentItem")
            }
            val radiusReg = (m.getInstruction(roundIdx) as FiveRegisterInstruction).registerC
            m.addInstructions(
                roundIdx,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getShortcutArtworkCornerRadiusDp()F
                    move-result v$radiusReg
                """,
            )
        }

        // Hook E: Vibe picker filter chips (Leoj;.a -> VibeCell) — Monet colors, morphing squircle->pill shape, & outline.
        VibeCellFingerprint.matchSingle().method.let { m ->
            val edits = mutableListOf<Pair<Int, String>>()

            val tokenCalls = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Lcom/squareup/ui/market/core/theme/MarketStylesheet\$c;" &&
                                it.parameterTypes.isEmpty() &&
                                it.returnType == marketColorType
                        } == true
                }
                .map { it.index }

            if (tokenCalls.size != 4) {
                throw PatchException("Expected 4 MarketStylesheet\$c color token calls in VibeCell, found ${tokenCalls.size}")
            }

            // #0 = I0() selected label color, #2 = j0() unselected label color
            listOf(
                tokenCalls[0] to "getVibeChipSelectedTextArgb",
                tokenCalls[2] to "getVibeChipUnselectedTextArgb",
            ).forEach { (callIdx, bridgeMethod) ->
                val moveObj = m.getInstruction(callIdx + 1)
                if (moveObj.opcode != Opcode.MOVE_RESULT_OBJECT) {
                    throw PatchException("Expected move-result-object after MarketStylesheet\$c call in VibeCell, got ${moveObj.opcode}")
                }
                val textReg = (moveObj as OneRegisterInstruction).registerA
                val scratchReg = textReg + 1
                if (!isRegOverwrittenWithConstBeforeRead(m, callIdx + 2, scratchReg)) {
                    throw PatchException("Scratch register v$scratchReg after callIdx=$callIdx in VibeCell is not provably dead")
                }
                edits += (callIdx + 2) to """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->$bridgeMethod()I
                    move-result v$scratchReg
                    new-instance v$textReg, $marketColorType
                    invoke-direct/range { v$textReg .. v$scratchReg }, $marketColorType-><init>(I)V
                """.trimIndent()
            }

            val bgCalls = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.parameterTypes == listOf(marketColorType) && it.returnType == "J"
                        } == true
                }
                .map { it.index }

            if (bgCalls.size != 2) {
                throw PatchException("Expected 2 MarketColor->J calls in VibeCell, found ${bgCalls.size}")
            }

            // #0 = selected chip pill background, #1 = unselected chip container background
            listOf(
                bgCalls[0] to "getVibeChipSelectedBgCompose",
                bgCalls[1] to "getVibeChipUnselectedBgCompose",
            ).forEach { (callIdx, bridgeMethod) ->
                val moveWide = m.getInstruction(callIdx + 1)
                if (moveWide.opcode != Opcode.MOVE_RESULT_WIDE) {
                    throw PatchException("Expected move-result-wide after MarketColor->J in VibeCell, got ${moveWide.opcode}")
                }
                val bgReg = (moveWide as OneRegisterInstruction).registerA
                edits += (callIdx + 2) to """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->$bridgeMethod()J
                    move-result-wide v$bgReg
                """.trimIndent()
            }

            // Shape-morphing radius & subtle outline for unselected chips
            val isSelectedIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.IGET_BOOLEAN &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == "Z"
            }
            if (isSelectedIdx < 0) {
                throw PatchException("Could not find iget-boolean in VibeCell")
            }
            val isSelectedInsn = m.getInstruction(isSelectedIdx) as TwoRegisterInstruction
            val itemObjReg = isSelectedInsn.registerB
            val isSelectedFieldRef = (isSelectedInsn as ReferenceInstruction).reference as FieldReference

            val roundCalls = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/foundation/shape/RoundedCornerShapeKt;" &&
                                it.name == "RoundedCornerShape-0680j_4" &&
                                it.parameterTypes == listOf("F")
                        } == true
                }
                .map { it.index }

            if (roundCalls.size != 2) {
                throw PatchException("Expected 2 RoundedCornerShape calls in VibeCell, found ${roundCalls.size}")
            }

            val firstRoundIdx = roundCalls[0]
            val radiusReg = (m.getInstruction(firstRoundIdx) as FiveRegisterInstruction).registerC
            val firstShapeMove = m.getInstruction(firstRoundIdx + 1)
            val firstShapeReg = (firstShapeMove as OneRegisterInstruction).registerA
            if (itemObjReg > 15 || firstShapeReg > 15 || radiusReg > 15) {
                throw PatchException("Register out of 4-bit range in VibeCell shape hook")
            }
            if (firstShapeReg == itemObjReg) {
                throw PatchException("firstShapeReg v$firstShapeReg aliases itemObjReg in VibeCell")
            }
            edits += firstRoundIdx to """
                iget-boolean v$firstShapeReg, v$itemObjReg, ${isSelectedFieldRef.definingClass}->${isSelectedFieldRef.name}:${isSelectedFieldRef.type}
                invoke-static { v$firstShapeReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->getVibeChipCornerRadiusDp(Z)F
                move-result v$radiusReg
            """.trimIndent()

            val secondRoundIdx = roundCalls[1]
            val secondShapeMove = m.getInstruction(secondRoundIdx + 1)
            val secondShapeReg = (secondShapeMove as OneRegisterInstruction).registerA
            val clipIdx = (secondRoundIdx + 2 until minOf(m.instructions.size, secondRoundIdx + 6)).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/draw/ClipKt;" &&
                            it.name == "clip"
                    } == true
            } ?: throw PatchException("Could not find ClipKt.clip after second RoundedCornerShape in VibeCell")
            val clipInsn = m.getInstruction(clipIdx) as FiveRegisterInstruction
            val modReg = clipInsn.registerC
            val bgBetweenIdx = (firstRoundIdx + 1 until secondRoundIdx).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/BackgroundKt;" &&
                            it.name == "background-bw27NRU"
                    } == true
            }
            val bgBetweenInsn = bgBetweenIdx?.let { m.getInstruction(it) as? FiveRegisterInstruction }
            val candidates = (listOfNotNull(firstShapeReg, bgBetweenInsn?.registerD, bgBetweenInsn?.registerE) + (0..15))
                .distinct()
            val excluded = setOf(modReg, secondShapeReg, itemObjReg)
            val scratchBoolReg = candidates.firstOrNull { r ->
                r in 0..15 && r !in excluded && isRegDeadAfter(m, clipIdx + 1, r)
            } ?: throw PatchException(
                "No dead 4-bit scratch register found at ClipKt.clip in VibeCell (mod=v$modReg, shape=v$secondShapeReg, item=v$itemObjReg)"
            )
            if (modReg > 15 || secondShapeReg > 15 || scratchBoolReg > 15) {
                throw PatchException("Register out of 4-bit range in VibeCell border hook")
            }
            edits += clipIdx to """
                iget-boolean v$scratchBoolReg, v$itemObjReg, ${isSelectedFieldRef.definingClass}->${isSelectedFieldRef.name}:${isSelectedFieldRef.type}
                invoke-static { v$modReg, v$secondShapeReg, v$scratchBoolReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyVibeChipBorder(Ljava/lang/Object;Ljava/lang/Object;Z)Ljava/lang/Object;
                move-result-object v$modReg
                check-cast v$modReg, Landroidx/compose/ui/Modifier;
            """.trimIndent()

            for ((idx, smali) in edits.sortedByDescending { it.first }) {
                m.addInstructions(idx, smali)
            }
        }

        // Hook F: Homepage Top App Bar — always-opaque unscrolled header (glowTop or surfaceBase) & elevated scrolled container.
        HomeAppBarFingerprint.matchSingle().method.let { m ->
            val colorCalls = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.parameterTypes == listOf(marketColorType) && it.returnType == "J"
                        } == true
                }
                .map { it.index }

            if (colorCalls.size != 3) {
                throw PatchException("Expected 3 MarketColor->J calls in AppBarWithActions, found ${colorCalls.size}")
            }

            val transparentIdx = ((colorCalls[1] + 2) until colorCalls[2]).firstOrNull { idx ->
                val insn = m.getInstruction(idx)
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/graphics/Color\$Companion;" &&
                            it.name == "getTransparent-0d7_KjU"
                    } == true
            } ?: throw PatchException("Could not find Color.Transparent for scrolledContainerColor in AppBarWithActions")

            val edits = mutableListOf<Pair<Int, String>>()

            listOf(
                colorCalls[0] to "getHomeTopBarUnscrolledBgCompose",
                colorCalls[1] to "getHomeTopBarUnscrolledBgCompose",
                transparentIdx to "getHomeTopBarScrolledBgCompose",
                colorCalls[2] to "getHomeTopBarContentCompose",
            ).forEach { (callIdx, bridgeMethod) ->
                val moveWide = m.getInstruction(callIdx + 1)
                if (moveWide.opcode != Opcode.MOVE_RESULT_WIDE) {
                    throw PatchException("Expected move-result-wide after color call in AppBarWithActions, got ${moveWide.opcode}")
                }
                val colorReg = (moveWide as OneRegisterInstruction).registerA
                edits += (callIdx + 2) to """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->$bridgeMethod()J
                    move-result-wide v$colorReg
                """.trimIndent()
            }

            for ((idx, smali) in edits.sortedByDescending { it.first }) {
                m.addInstructions(idx, smali)
            }
            val p0 = m.p0Register
            m.addInstructions(
                0,
                "invoke-static/range { v$p0 .. v$p0 }, $EXPRESSIVE_HOME_BRIDGE_CLASS->onHomeTopBarComposed(Ljava/lang/Object;)V",
            )
        }

        // Hook F2: Guarantee HomeScreen Scaffold container background uses Monet surfaceBase.
        HomeScreenScaffoldFingerprint.matchSingle().method.let { m ->
            val colorCalls = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.parameterTypes == listOf(marketColorType) && it.returnType == "J"
                        } == true
                }
                .map { it.index }

            if (colorCalls.size != 1) {
                throw PatchException(
                    "Expected 1 MarketColor->J call in HomeScreenScaffold, found ${colorCalls.size}"
                )
            }

            val callIdx = colorCalls.single()
            val moveWide = m.getInstruction(callIdx + 1)
            if (moveWide.opcode != Opcode.MOVE_RESULT_WIDE) {
                throw PatchException(
                    "Expected move-result-wide after MarketColor->J in HomeScreenScaffold, got ${moveWide.opcode}"
                )
            }
            val colorReg = (moveWide as OneRegisterInstruction).registerA

            m.addInstructions(
                callIdx + 2,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getHomeTopBarBgCompose()J
                    move-result-wide v$colorReg
                """,
            )
        }

        // Hook F3: Paint Home LazyColumn directly with opaque vertical Ambient Glow (or solid surfaceBase when OFF/AMOLED)
        // and notify the fragment Compose host that async Home content has mounted.
        HomeScreenScrollableContentLazyColumnFingerprint.matchSingle().method.let { m ->
            val lazyCalls = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/foundation/lazy/LazyDslKt;" &&
                                it.name == "LazyColumn"
                        } == true
                }
                .map { it.index }

            if (lazyCalls.size != 1) {
                throw PatchException(
                    "Expected 1 LazyColumn call in ${m.definingClass}.${m.name}, found ${lazyCalls.size}"
                )
            }

            val lazyIdx = lazyCalls.single()
            val rangeInsn = m.getInstruction(lazyIdx) as RegisterRangeInstruction
            if (rangeInsn.registerCount != 13) {
                throw PatchException("Unexpected LazyColumn registerCount=${rangeInsn.registerCount}")
            }

            val modReg = rangeInsn.startRegister
            val stateReg = modReg + 1
            if (modReg > 15) {
                throw PatchException(
                    "Register out of 4-bit invoke-static range in ${m.definingClass}.${m.name}: mod=v$modReg"
                )
            }

            m.addInstructions(
                lazyIdx,
                """
                    invoke-static/range { v$modReg .. v$stateReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyHomeRootBackground(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$modReg
                    check-cast v$modReg, Landroidx/compose/ui/Modifier;
                    invoke-static {}, $MATERIAL_YOU_ENGINE_CLASS->notifyFragmentContentMounted()V
                """,
            )
        }

        // Hook G: Native Homepage Pull-to-Refresh (Lvze;.<clinit> + a$d.<init>).
        HomePullToRefreshFlagFingerprint.matchSingle().method.let { m ->
            val zeroIdx = m.instructions.indexOfFirst { insn ->
                insn is NarrowLiteralInstruction && insn.narrowLiteral == 0
            }
            if (zeroIdx < 0) {
                throw PatchException("Could not find false literal in home-page-pull-to-refresh <clinit>")
            }
            val reg = (m.getInstruction(zeroIdx) as OneRegisterInstruction).registerA
            m.replaceInstruction(
                zeroIdx,
                "invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->isPullToRefreshEnabled()Z",
            )
            m.addInstructions(zeroIdx + 1, "move-result v$reg")
        }

        HomeUiStateSuccessInitFingerprint.matchSingle().method.let { m ->
            val iputIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.IPUT_BOOLEAN &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "e"
            }
            if (iputIdx < 0) {
                throw PatchException("Could not find iput-boolean e:Z in home ui a\$d.<init>")
            }
            val reg = (m.getInstruction(iputIdx) as TwoRegisterInstruction).registerA
            m.addInstructions(
                iputIdx,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->isPullToRefreshEnabled()Z
                    move-result v$reg
                """,
            )
        }

        // Hook H: Homepage Declutter (Headliners banner, Promo modules, Merch modules).
        HeadlinersBannerFingerprint.matchSingle().method.addEarlyHideGuard("shouldHideHeadlinersBanner")
        PromoModuleRowFingerprint.matchSingle().method.addEarlyHideGuard("shouldHidePromoModules")
        MerchModuleRowFingerprint.matchSingle().method.addEarlyHideGuard("shouldHideMerchModules")

        // Hook I: AppBar dynamic time-of-day Greeting title (AppBarWithActions.<anonymous>).
        HomeAppBarTitleLambdaFingerprint.matchSingle().method.let { m ->
            val strResIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/res/StringResources_androidKt;" &&
                            it.name == "stringResource"
                    } == true
            }
            if (strResIdx < 0) {
                throw PatchException("Could not find stringResource in AppBarWithActions title lambda")
            }
            val moveObj = m.getInstruction(strResIdx + 1)
            if (moveObj.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after stringResource in AppBar title lambda")
            }
            val titleReg = (moveObj as OneRegisterInstruction).registerA
            if (titleReg > 15) {
                throw PatchException("Title register v$titleReg out of 4-bit range in AppBar title lambda")
            }
            m.addInstructions(
                strResIdx + 2,
                """
                    invoke-static { v$titleReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->resolveHomeTopBarTitle(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$titleReg
                """,
            )
        }

        // Hook J: Circular/squircle tonal pill chrome on Homepage AppBar icons (AppBarIcon) without clobbering modReg (captured by restart scope).
        HomeAppBarIconFingerprint.matchSingle().method.let { m ->
            val padIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/PaddingKt;" &&
                            it.name.startsWith("padding-")
                    } == true
            }
            if (padIdx < 0) {
                throw PatchException("Could not find PaddingKt.padding in AppBarIcon")
            }
            val padInsn = m.getInstruction(padIdx) as FiveRegisterInstruction
            val modReg = padInsn.registerC
            val padDpReg = padInsn.registerD
            val movePad = m.getInstruction(padIdx + 1)
            if (movePad.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after padding in AppBarIcon, got ${movePad.opcode}")
            }
            val outModReg = (movePad as OneRegisterInstruction).registerA
            if (modReg > 15 || padDpReg > 15 || outModReg > 15) {
                throw PatchException("Register out of 4-bit range in AppBarIcon padding hook")
            }

            val clickIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/ClickableKt;" &&
                            it.name.startsWith("clickable-")
                    } == true
            }
            if (clickIdx < 0) {
                throw PatchException("Could not find ClickableKt.clickable in AppBarIcon")
            }
            val moveClick = m.getInstruction(clickIdx + 1)
            if (moveClick.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after clickable in AppBarIcon, got ${moveClick.opcode}")
            }
            val clickOutReg = (moveClick as OneRegisterInstruction).registerA

            m.addInstructions(
                clickIdx + 2,
                """
                    invoke-static/range { v$clickOutReg .. v$clickOutReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyHomeAppBarIconInnerPadding(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$clickOutReg
                    check-cast v$clickOutReg, Landroidx/compose/ui/Modifier;
                """,
            )
            m.addInstructions(
                padIdx + 2,
                "check-cast v$outModReg, Landroidx/compose/ui/Modifier;",
            )
            m.replaceInstruction(
                padIdx,
                "invoke-static { v$modReg, v$padDpReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyHomeAppBarIconOuter(Ljava/lang/Object;F)Ljava/lang/Object;",
            )
        }

        // Hook K: Section "View all" Filled Tonal Pill button (ViewAllLabel.<anonymous>).
        ViewAllLabelLambdaFingerprint.matchSingle().method.let { m ->
            val edits = mutableListOf<Pair<Int, String>>()

            val colorTokenIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Lcom/squareup/ui/market/core/theme/MarketStylesheet\$c;" &&
                            it.parameterTypes.isEmpty() &&
                            it.returnType == marketColorType
                    } == true
            }
            if (colorTokenIdx < 0) {
                throw PatchException("Could not find MarketStylesheet\$c color token call in ViewAllLabel")
            }
            val moveColor = m.getInstruction(colorTokenIdx + 1)
            if (moveColor.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after MarketStylesheet\$c call in ViewAllLabel")
            }
            val textColorReg = (moveColor as OneRegisterInstruction).registerA
            val scratchReg = textColorReg + 1
            if (!isRegOverwrittenWithConstBeforeRead(m, colorTokenIdx + 2, scratchReg)) {
                throw PatchException("Scratch register v$scratchReg in ViewAllLabel is not provably dead")
            }
            edits += (colorTokenIdx + 2) to """
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getViewAllPillTextArgb()I
                move-result v$scratchReg
                new-instance v$textColorReg, $marketColorType
                invoke-direct/range { v$textColorReg .. v$scratchReg }, $marketColorType-><init>(I)V
            """.trimIndent()

            val clickIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/ClickableKt;" &&
                            it.name.startsWith("clickable-")
                    } == true
            }
            if (clickIdx < 0) {
                throw PatchException("Could not find ClickableKt.clickable in ViewAllLabel")
            }
            val preClickModReg = (m.getInstruction(clickIdx) as RegisterRangeInstruction).startRegister
            val postClickMove = m.getInstruction(clickIdx + 1)
            if (postClickMove.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after clickable in ViewAllLabel")
            }
            val postClickModReg = (postClickMove as OneRegisterInstruction).registerA

            edits += clickIdx to """
                invoke-static/range { v$preClickModReg .. v$preClickModReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyViewAllPillBackground(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$preClickModReg
                check-cast v$preClickModReg, Landroidx/compose/ui/Modifier;
            """.trimIndent()

            edits += (clickIdx + 2) to """
                invoke-static/range { v$postClickModReg .. v$postClickModReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyViewAllPillPadding(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$postClickModReg
                check-cast v$postClickModReg, Landroidx/compose/ui/Modifier;
            """.trimIndent()

            for ((idx, smali) in edits.sortedByDescending { it.first }) {
                m.addInstructions(idx, smali)
            }
        }

        // Hook L: Tactile Monet Quick-Play FABs (QuickPlayIconButton + icon ColorFilter).
        QuickPlayIconButtonFingerprint.matchSingle().method.let { m ->
            val bgIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/BackgroundKt;" &&
                            it.name.startsWith("background-bw27NRU")
                    } == true
            }
            if (bgIdx < 0) {
                throw PatchException("Could not find BackgroundKt.background-bw27NRU in QuickPlayIconButton")
            }
            val bgInsn = m.getInstruction(bgIdx) as FiveRegisterInstruction
            val bgColorReg = bgInsn.registerD
            val shapeReg = bgInsn.registerF
            if (bgColorReg > 15 || shapeReg > 15) {
                throw PatchException("Register out of 4-bit range in QuickPlayIconButton")
            }
            m.addInstructions(
                bgIdx,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getQuickPlayBgCompose()J
                    move-result-wide v$bgColorReg
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getQuickPlayCornerRadiusDp()F
                    move-result v$shapeReg
                    invoke-static { v$shapeReg }, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-0680j_4(F)Landroidx/compose/foundation/shape/RoundedCornerShape;
                    move-result-object v$shapeReg
                """,
            )
        }

        QuickPlayIconImageLambdaFingerprint.matchSingle().method.let { m ->
            val imgIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/ImageKt;" &&
                            it.name == "Image"
                    } == true
            }
            if (imgIdx < 0) {
                throw PatchException("Could not find ImageKt.Image in QuickPlayIconImageLambda")
            }
            val rangeInsn = m.getInstruction(imgIdx) as RegisterRangeInstruction
            if (rangeInsn.registerCount != 10) {
                throw PatchException("Unexpected ImageKt.Image registerCount=${rangeInsn.registerCount}")
            }
            val colorFilterReg = rangeInsn.startRegister + 6
            val defaultMaskReg = rangeInsn.startRegister + 9
            if (defaultMaskReg > 15) {
                throw PatchException("defaultMaskReg v$defaultMaskReg out of 4-bit range in QuickPlayIconImageLambda")
            }
            m.addInstructions(
                imgIdx,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyQuickPlayIconColorFilter()Ljava/lang/Object;
                    move-result-object v$colorFilterReg
                    check-cast v$colorFilterReg, Landroidx/compose/ui/graphics/ColorFilter;
                    const/16 v$defaultMaskReg, 0x38
                """,
            )
        }

        // Hook M: Hero MixCardItem dimensions & expressive corner radius.
        MixCardItemFingerprint.matchSingle().method.let { m ->
            val firstSget = m.instructions.firstOrNull { insn ->
                insn.opcode == Opcode.SGET &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == "F"
            } ?: throw PatchException("Could not find float sget in MixCardItem")
            val dimensClassType = ((firstSget as ReferenceInstruction).reference as FieldReference).definingClass
            val dimensClass = mutableClassDefBy(dimensClassType)
            val dimensClinit = dimensClass.methods.singleOrNull { it.name == "<clinit>" }
                ?: throw PatchException("Missing <clinit> on $dimensClassType")
            val dpCalls = dimensClinit.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/ui/unit/Dp;" &&
                                it.name == "constructor-impl" &&
                                it.parameterTypes == listOf("F")
                        } == true
                }
                .map { it.index }
            if (dpCalls.size != 2) {
                throw PatchException("Expected 2 Dp.constructor-impl calls in $dimensClassType.<clinit>, found ${dpCalls.size}")
            }
            // #0 = a (height), #1 = b (width)
            val clinitEdits = listOf(
                dpCalls[0] to "getMixCardHeightDp",
                dpCalls[1] to "getMixCardWidthDp",
            ).map { (idx, bridgeMethod) ->
                val reg = (dimensClinit.getInstruction(idx) as FiveRegisterInstruction).registerC
                idx to """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->$bridgeMethod()F
                    move-result v$reg
                """.trimIndent()
            }
            for ((idx, smali) in clinitEdits.sortedByDescending { it.first }) {
                dimensClinit.addInstructions(idx, smali)
            }

            val roundIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/shape/RoundedCornerShapeKt;" &&
                            it.name == "RoundedCornerShape-0680j_4" &&
                            it.parameterTypes == listOf("F")
                    } == true
            }
            if (roundIdx < 0) {
                throw PatchException("Could not find RoundedCornerShape in MixCardItem")
            }
            val radiusReg = (m.getInstruction(roundIdx) as FiveRegisterInstruction).registerC
            m.addInstructions(
                roundIdx,
                """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getHeroCardCornerRadiusDp()F
                    move-result v$radiusReg
                """,
            )
        }

        // Removes every BorderKt.border-xT4_qwU in the method by routing it through ExpressiveHomeBridge.stripBorder.
        fun MutableMethod.stripBorderCalls(callerName: String) {
            val indices = instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/foundation/BorderKt;" &&
                                it.name == "border-xT4_qwU"
                        } == true
                }
                .map { it.index }
            if (indices.isEmpty()) {
                throw PatchException("Could not find BorderKt.border-xT4_qwU in $callerName")
            }
            for (idx in indices.sortedDescending()) {
                val insn = getInstruction(idx) as FiveRegisterInstruction
                val move = getInstruction(idx + 1)
                if (move.opcode != Opcode.MOVE_RESULT_OBJECT) {
                    throw PatchException("Expected move-result-object after border in $callerName")
                }
                val outReg = (move as OneRegisterInstruction).registerA
                if (outReg > 15) throw PatchException("Register out of range in $callerName")
                replaceInstruction(
                    idx,
                    "invoke-static { v${insn.registerC}, v${insn.registerD}, v${insn.registerE}, v${insn.registerF}, v${insn.registerG} }, " +
                        "$EXPRESSIVE_HOME_BRIDGE_CLASS->stripBorder(Ljava/lang/Object;FJLjava/lang/Object;)Ljava/lang/Object;",
                )
                addInstructions(idx + 2, "check-cast v$outReg, Landroidx/compose/ui/Modifier;")
            }
        }

        // Zeroes ShadowKt elevation (e.g. 32dp dark halo on shortcut thumbnails) so no shadow halo is drawn.
        fun MutableMethod.stripShadowCalls(callerName: String) {
            val indices = instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/ui/draw/ShadowKt;" &&
                                it.name.startsWith("shadow-")
                        } == true
                }
                .map { it.index }
            if (indices.isEmpty()) {
                throw PatchException("Could not find ShadowKt.shadow in $callerName")
            }
            for (idx in indices.sortedDescending()) {
                val rangeInsn = getInstruction(idx) as RegisterRangeInstruction
                val elevationReg = rangeInsn.startRegister + 1
                addInstructions(idx, "const v$elevationReg, 0x0")
            }
        }

        // Hook N: VerticalListCard — replace hardcoded Color.Black with Monet tonal card surface, border & hero radius.
        VerticalListCardFingerprint.matchSingle().method.let { m ->
            val edits = mutableListOf<Pair<Int, String>>()

            val borderIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/BorderKt;" &&
                            it.name == "border-xT4_qwU"
                    } == true
            }
            if (borderIdx < 0) {
                throw PatchException("Could not find BorderKt.border-xT4_qwU in VerticalListCard")
            }
            val borderInsn = m.getInstruction(borderIdx) as FiveRegisterInstruction
            val borderColorReg = borderInsn.registerE
            edits += borderIdx to """
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getCardBorderCompose()J
                move-result-wide v$borderColorReg
            """.trimIndent()

            val roundCalls = m.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroidx/compose/foundation/shape/RoundedCornerShapeKt;" &&
                                it.name == "RoundedCornerShape-0680j_4" &&
                                it.parameterTypes == listOf("F")
                        } == true
                }
                .map { it.index }
            if (roundCalls.isEmpty()) {
                throw PatchException("Could not find RoundedCornerShape in VerticalListCard")
            }
            for (roundIdx in roundCalls) {
                val radiusReg = (m.getInstruction(roundIdx) as FiveRegisterInstruction).registerC
                edits += roundIdx to """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getHeroCardCornerRadiusDp()F
                    move-result v$radiusReg
                """.trimIndent()
            }

            val blackIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/graphics/Color\$Companion;" &&
                            it.name == "getBlack-0d7_KjU"
                    } == true
            }
            if (blackIdx < 0) {
                throw PatchException("Could not find Color.Black in VerticalListCard")
            }
            val moveBlack = m.getInstruction(blackIdx + 1)
            if (moveBlack.opcode != Opcode.MOVE_RESULT_WIDE) {
                throw PatchException("Expected move-result-wide after Color.Black in VerticalListCard")
            }
            val bgColorReg = (moveBlack as OneRegisterInstruction).registerA
            edits += (blackIdx + 2) to """
                invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getVerticalListCardBgCompose()J
                move-result-wide v$bgColorReg
            """.trimIndent()

            for ((idx, smali) in edits.sortedByDescending { it.first }) {
                m.addInstructions(idx, smali)
            }
            m.stripBorderCalls("VerticalListCard")
        }

        // Hooks O & Q: Artist CircleArtwork + InitialsCircleArtwork — configurable M3E shape + Monet Ring.
        fun MutableMethod.hookArtistClipWithShapeAndRing(callerName: String) {
            val clipIdx = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/draw/ClipKt;" &&
                            it.name == "clip"
                    } == true
            }
            if (clipIdx < 0) {
                throw PatchException("Could not find ClipKt.clip in $callerName")
            }
            val clipInsn = getInstruction(clipIdx) as FiveRegisterInstruction
            val rawModReg = clipInsn.registerC
            val moveClip = getInstruction(clipIdx + 1)
            if (moveClip.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after ClipKt.clip in $callerName")
            }
            val outModReg = (moveClip as OneRegisterInstruction).registerA
            if (rawModReg > 15 || outModReg > 15) {
                throw PatchException("Register out of 4-bit range in $callerName: in=v$rawModReg out=v$outModReg")
            }
            addInstructions(
                clipIdx + 2,
                """
                    invoke-static { v$rawModReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyArtistArtworkShapeAndRing(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$outModReg
                    check-cast v$outModReg, Landroidx/compose/ui/Modifier;
                """,
            )
        }

        CircleArtworkFingerprint.matchSingle().method.hookArtistClipWithShapeAndRing("CircleArtwork")
        InitialsCircleArtworkFingerprint.matchSingle().method.hookArtistClipWithShapeAndRing("InitialsCircleArtwork")

        // Hook P: GridCardItem circleArtworkModifier — suppress redundant outer CircleShape border when expressive artist shapes are active.
        GridCardCircleArtworkModifierFingerprint.matchSingle().method.let { m ->
            val borderIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/BorderKt;" &&
                            it.name == "border-xT4_qwU"
                    } == true
            }
            if (borderIdx < 0) {
                throw PatchException("Could not find BorderKt.border-xT4_qwU in circleArtworkModifier")
            }
            val borderInsn = m.getInstruction(borderIdx) as FiveRegisterInstruction
            val modReg = borderInsn.registerC
            val widthReg = borderInsn.registerD
            val colorLoReg = borderInsn.registerE
            val colorHiReg = borderInsn.registerF
            val shapeReg = borderInsn.registerG
            val moveBorder = m.getInstruction(borderIdx + 1)
            if (moveBorder.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after BorderKt.border-xT4_qwU in circleArtworkModifier")
            }
            val outReg = (moveBorder as OneRegisterInstruction).registerA
            if (modReg > 15 || widthReg > 15 || colorLoReg > 15 || colorHiReg > 15 || shapeReg > 15 || outReg > 15) {
                throw PatchException("Register out of 4-bit range in circleArtworkModifier")
            }
            m.replaceInstruction(
                borderIdx,
                "invoke-static { v$modReg, v$widthReg, v$colorLoReg, v$colorHiReg, v$shapeReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyArtistGridCardOuterModifier(Ljava/lang/Object;FJLjava/lang/Object;)Ljava/lang/Object;",
            )
            m.addInstructions(
                borderIdx + 2,
                "check-cast v$outReg, Landroidx/compose/ui/Modifier;",
            )
        }

        // Hook R: GridCardItem squareArtworkModifier — unify corner radius + Monet card border with GridItemCell.
        GridCardSquareArtworkModifierFingerprint.matchSingle().method.let { m ->
            val roundIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/shape/RoundedCornerShapeKt;" &&
                            it.name == "RoundedCornerShape-0680j_4" &&
                            it.parameterTypes == listOf("F")
                    } == true
            }
            if (roundIdx < 0) {
                throw PatchException("Could not find RoundedCornerShape in squareArtworkModifier")
            }
            val radiusReg = (m.getInstruction(roundIdx) as FiveRegisterInstruction).registerC
            if (radiusReg > 15) {
                throw PatchException("Register out of 4-bit range in squareArtworkModifier: radius=v$radiusReg")
            }

            val borderIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/foundation/BorderKt;" &&
                            it.name == "border-xT4_qwU"
                    } == true
            }
            if (borderIdx < 0) {
                throw PatchException("Could not find BorderKt.border-xT4_qwU in squareArtworkModifier")
            }
            val borderColorReg = (m.getInstruction(borderIdx) as FiveRegisterInstruction).registerE
            if (borderColorReg > 14) {
                throw PatchException("Wide register out of 4-bit range in squareArtworkModifier: color=v$borderColorReg")
            }

            val edits = listOf(
                borderIdx to """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getCardBorderCompose()J
                    move-result-wide v$borderColorReg
                """.trimIndent(),
                roundIdx to """
                    invoke-static {}, $EXPRESSIVE_HOME_BRIDGE_CLASS->getGridCoverCornerRadiusDp()F
                    move-result v$radiusReg
                """.trimIndent(),
            )
            for ((idx, smali) in edits.sortedByDescending { it.first }) {
                m.addInstructions(idx, smali)
            }
            m.stripBorderCalls("squareArtworkModifier")
        }

        VideoArtworkBoxFingerprint.matchSingle().method.stripBorderCalls("VideoArtworkBox")
        ShortcutArtistItemFingerprint.matchSingle().method.let { m ->
            m.stripBorderCalls("ShortcutListContentArtistItem")
            m.stripShadowCalls("ShortcutListContentArtistItem")
        }
        ShortcutPlayableItemBorderFingerprint.matchSingle().method.let { m ->
            m.stripBorderCalls("ShortcutListPlayableContentItem")
            m.stripShadowCalls("ShortcutListPlayableContentItem")
        }
        ShortcutDeeplinkItemFingerprint.matchSingle().method.let { m ->
            m.stripBorderCalls("ShortcutListDeeplinkContentItem")
            m.stripShadowCalls("ShortcutListDeeplinkContentItem")
        }
        ListItemCellFingerprint.matchSingle().method.stripBorderCalls("ListItemCell")

        // Hook S: Compose SquareArtwork — clip all song, playlist, album & mix covers to M3 Expressive shapes
        //         and smoothly spin & morph currently playing covers via DrawModifierKt.drawWithContent.
        SquareArtworkFingerprint.matchSingle().method.let { m ->
            val callIdx = m.instructions.indexOfLast { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.parameterTypes.size == 11 && it.returnType == "V"
                    } == true
            }
            if (callIdx < 0) {
                throw PatchException("Could not find TidalImage invoke-static/range in SquareArtwork")
            }
            val rangeInsn = m.getInstruction(callIdx) as RegisterRangeInstruction
            val start = rangeInsn.startRegister
            val loaderReg = start
            val modReg = start + 2
            val keyReg = start + 5
            if (keyReg > 15) {
                throw PatchException("SquareArtwork registers out of 4-bit range: start=$start")
            }
            m.addInstructions(
                callIdx,
                """
                    invoke-static { v$modReg, v$loaderReg, v$keyReg }, $EXPRESSIVE_HOME_BRIDGE_CLASS->applyExpressiveSquareArtworkModifier(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$modReg
                    check-cast v$modReg, Landroidx/compose/ui/Modifier;
                """.trimIndent(),
            )
        }
    }
}
