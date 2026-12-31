package app.tikkamasalla.stremio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.tikkamasalla.stremio.introskip.Constants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val HOME_BOARD_FIX = "Lapp/tikkamasalla/stremio/HomeBoardFix;"
private const val GROUP_CATALOG = -99717640L
private const val GROUP_SINGLE_GRID = 1429499477L
private const val GROUP_MULTI_ROWS = 1429812453L

/**
 * Fixes a Stremio Android Mobile bug (2.4.0–2.7.1) where the Home screen renders completely blank
 * whenever no Board catalog rows are active (e.g. Cinemeta hidden/search-only and other catalogs
 * hidden), even though Continue Watching has items.
 *
 * CatalogKt.Catalog takes the single-row CatalogGrid branch whenever rows.size() == 1, and
 * CatalogGrid only handles CatalogRow and LibraryRow — silently dropping ContinueWatchingRow.
 * Routing a single-element [ContinueWatchingRow] list to CatalogRows displays Continue Watching
 * normally while keeping Library, Discover, and Search grids untouched.
 */
@Suppress("unused")
val fixBlankHomeScreenPatch = bytecodePatch(
    name = "Fix blank Home screen",
    description = "Fixes Stremio's Home screen rendering completely blank on Android phone when " +
        "all catalog rows are hidden, so Continue Watching still displays.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val all = mutableListOf<ClassDef>()
        classDefForEach { all += it }

        // 1. Locate ContinueWatchingRow class (obfuscated on 2.5.0/2.7.1, plain on 2.4.0).
        //    TV builds do not use Mobile's CatalogKt.Catalog, so absent targets exit quietly.
        var cwType: String? = null
        outerCw@ for (cls in all) {
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                for (ins in impl.instructions) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? StringReference ?: continue
                    if (ref.string.startsWith("ContinueWatchingRow(")) {
                        cwType = cls.type
                        break@outerCw
                    }
                }
            }
        }
        val resolvedCwType = cwType ?: return@execute

        // 2. Locate CatalogKt.Catalog via its stable Compose group keys and List parameter.
        var catalogClsType: String? = null
        var catalogMethodName: String? = null
        var catalogParamTypes: List<String>? = null
        var catalogRetType: String? = null
        outerCat@ for (cls in all) {
            for (m in cls.methods) {
                val params = m.parameterTypes
                if (params.size < 9 || params[0].toString() != "Ljava/util/List;") continue
                val impl = m.implementation ?: continue
                var hasCatalog = false
                var hasGrid = false
                var hasRows = false
                for (ins in impl.instructions) {
                    if (ins is WideLiteralInstruction) {
                        when (ins.wideLiteral) {
                            GROUP_CATALOG -> hasCatalog = true
                            GROUP_SINGLE_GRID -> hasGrid = true
                            GROUP_MULTI_ROWS -> hasRows = true
                        }
                    }
                }
                if (hasCatalog && hasGrid && hasRows) {
                    catalogClsType = cls.type
                    catalogMethodName = m.name
                    catalogParamTypes = params.map { it.toString() }
                    catalogRetType = m.returnType
                    break@outerCat
                }
            }
        }
        val targetCls = catalogClsType ?: return@execute

        // 3. Patch CatalogKt.Catalog: replace List.size() right before GROUP_SINGLE_GRID
        //    with HomeBoardFix.effectiveRowCount(List)I (zero extra registers, no branch edits).
        tryHook("Mobile Home CatalogKt.Catalog") {
            // Ensure ContinueWatchingRow is public so HomeBoardFix can instance-of it cleanly.
            val cwMut = mutableClassDefBy(resolvedCwType)
            cwMut.accessFlags = (cwMut.accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or
                AccessFlags.PUBLIC.value

            val mutCls = mutableClassDefBy(targetCls)
            val mutMethod = mutCls.methods.single {
                it.name == catalogMethodName &&
                    it.returnType == catalogRetType &&
                    it.parameterTypes.map { p -> p.toString() } == catalogParamTypes
            }
            val impl = mutMethod.implementation ?: error("CatalogKt.Catalog has no implementation")
            val insns = impl.instructions
            val gridIdx = insns.indexOfFirst {
                it is WideLiteralInstruction && it.wideLiteral == GROUP_SINGLE_GRID
            }
            check(gridIdx > 0) { "GROUP_SINGLE_GRID not found" }

            var sizeIdx = -1
            for (i in gridIdx - 1 downTo maxOf(0, gridIdx - 12)) {
                val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == "Ljava/util/List;" && ref.name == "size" && ref.returnType == "I") {
                    sizeIdx = i
                    break
                }
            }
            check(sizeIdx >= 0) { "List.size() before GROUP_SINGLE_GRID not found" }

            val helperRef = ImmutableMethodReference(
                HOME_BOARD_FIX,
                "effectiveRowCount",
                listOf("Ljava/util/List;"),
                "I",
            )
            when (val orig = insns[sizeIdx]) {
                is BuilderInstruction35c -> mutMethod.replaceInstruction(
                    sizeIdx,
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        1,
                        orig.registerC,
                        0,
                        0,
                        0,
                        0,
                        helperRef,
                    ),
                )
                is BuilderInstruction3rc -> mutMethod.replaceInstruction(
                    sizeIdx,
                    BuilderInstruction3rc(
                        Opcode.INVOKE_STATIC_RANGE,
                        1,
                        orig.startRegister,
                        helperRef,
                    ),
                )
                else -> error("Unexpected List.size() instruction format: ${orig.javaClass.simpleName}")
            }

            // 4. Replace HomeBoardFix.isContinueWatchingRow(Object)Z with direct instance-of check.
            val fixCls = mutableClassDefBy(HOME_BOARD_FIX)
            val oldIsCw = fixCls.methods.single {
                it.name == "isContinueWatchingRow" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Object;") &&
                    it.returnType == "Z"
            }
            val flags = oldIsCw.accessFlags
            fixCls.methods.remove(oldIsCw)
            val newIsCw = ImmutableMethod(
                HOME_BOARD_FIX,
                "isContinueWatchingRow",
                listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
                "Z",
                flags,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable()
            newIsCw.addInstructions(
                0,
                """
                    instance-of v0, p0, $resolvedCwType
                    return v0
                """.trimIndent(),
            )
            fixCls.methods.add(newIsCw)
            hookLog.info("Fix blank Home screen: hooked $targetCls->$catalogMethodName with cw=$resolvedCwType")
        }
    }
}
