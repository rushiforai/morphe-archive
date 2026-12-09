package dev.vtsal.blinkit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CONTROLLER = "Lcom/blinkit/consumerapp/ui/bottomnavbar/i;"
private const val TAB = "Lcom/blinkit/quickdelivery/config/models/PrimaryConfigData\$BottomNavBarData\$TabData;"
private const val STATE = "Lcom/blinkit/quickdelivery/config/constants/FetchConfigState;"
private object LegacyHistoryView : Fingerprint(
    definingClass = "Lcom/blinkit/commons/ui/base/ui/fragment/ViewBindingFragment;",
    name = "m3", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"), returnType = "V"
)
private object ComposeHistoryView : Fingerprint(
    definingClass = "Lcom/blinkit/commons/compose/screens/fragments/ComposeFragment;",
    name = "m3", parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"), returnType = "V"
)
private const val HINT = "Lcom/blinkit/commons/compose/data/elements/SearchBarHintData;"
private const val LEGACY_SEARCH_DATA = "Lcom/blinkit/commons/ui/ui/snippets/searchBar/QdSearchBarData;"
private object ComposeHintConverter : Fingerprint(
    definingClass = "Lcom/blinkit/commons/compose/converters/h;",
    name = "a", parameters = listOf(HINT), returnType = "Lkotlinx/collections/immutable/d;"
)
private object LegacySearchBind : Fingerprint(
    definingClass = "Lcom/blinkit/commons/ui/ui/snippets/searchBar/QdSearchBar;",
    name = "setData", parameters = listOf(LEGACY_SEARCH_DATA), returnType = "V"
)
private object NativeTabFragment : Fingerprint(
    definingClass = CONTROLLER, name = "u",
    parameters = listOf(TAB, STATE), returnType = "V"
)
@Suppress("unused")
val orderAgainHistory = patch(
    name = "Fixed Order Again tab",
    description = "Fixes the Order Again tab with native order history and a grocery search hint.",
    default = false
) {
    compatibleWith(Compatibility(name = "Blinkit", packageName = "com.grofers.customerapp",
        apkFileType = ApkFileType.APKM, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.44.0",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180440), isExperimental = false))))
    extendWith("extensions/extension.mpe")
    execute {
        val m = NativeTabFragment.method
        check(m.accessFlags == 17 && m.implementation?.registerCount == 23)
        val code = checkNotNull(m.implementation).instructions.toList()
        fun call(i: Int, owner: String, name: String, args: List<String>, result: String): Boolean {
            val ref = (code.getOrNull(i) as? ReferenceInstruction)?.reference as? MethodReference ?: return false
            return ref.definingClass == owner && ref.name == name &&
                ref.parameterTypes.map { it.toString() } == args && ref.returnType == result
        }
        val sites = code.indices.filter { i ->
            val put = code[i] as? FiveRegisterInstruction
            val next = code.getOrNull(i+1)
            val field = (next as? ReferenceInstruction)?.reference as? FieldReference
            code[i].opcode == Opcode.INVOKE_INTERFACE &&
                call(i, "Ljava/util/Map;", "put", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Ljava/lang/Object;") &&
                put?.registerCount == 3 && put.registerC == 5 && put.registerD == 2 && put.registerE == 8 &&
                next?.opcode == Opcode.IGET_OBJECT && field?.definingClass == CONTROLLER &&
                field.name == "b" && field.type == "Landroid/widget/FrameLayout;" &&
                (next as? TwoRegisterInstruction)?.registerA == 0 && next.registerB == 1 &&
                call(i+2, "Landroid/view/View;", "getId", emptyList(), "I") &&
                code.getOrNull(i+3)?.opcode == Opcode.MOVE_RESULT &&
                call(i+4, "Landroidx/fragment/app/a;", "j",
                    listOf("I", "Landroidx/fragment/app/Fragment;", "Ljava/lang/String;", "I"), "V")
        }
        check(sites.size == 1) { "Expected exactly one newly-created bottom-tab fragment insertion" }
        // At this point the stock fragment has been cached but is not attached.
        // v1=controller, v2=tab ID, v5=fragment map, v8=stock fragment.
        // v0 is immediately overwritten by the original container IGET.
        // All stock branches converge here after their Map.put; cached/attached
        // fragments keep the original show/hide and lifecycle behavior.
        m.addInstructions(sites.single()+1, """
            move-object/from16 v0, p1
            invoke-static {v1, v0, v8}, Ldev/vtsal/blinkit/extension/OrderHistoryNavigation;->embedded(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            if-eq v0, v8, :stock_fragment
            move-object v8, v0
            check-cast v8, Landroidx/fragment/app/Fragment;
            invoke-interface {v5, v2, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            :stock_fragment
            nop
        """.trimIndent())
        // Both exact APK lifecycle methods receive the root View in p1.
        // Scope the helper at runtime to fragments marked by embedded(), never
        // to ordinary pages or the standalone Profile Order History.
        val legacy = LegacyHistoryView.method
        val compose = ComposeHistoryView.method
        check(legacy.accessFlags == 1 && legacy.implementation?.registerCount == 4)
        check(compose.accessFlags == 17 && compose.implementation?.registerCount == 3)
        listOf(legacy, compose).forEach { method ->
            val instructions = checkNotNull(method.implementation).instructions.toList()
            val first = instructions.first()
            val ref = (first as? ReferenceInstruction)?.reference as? MethodReference
            check(first.opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == "Ljava/lang/Object;" && ref.name == "getClass")
            method.addInstructions(0, """
                invoke-static {p0, p1}, Ldev/vtsal/blinkit/extension/EmbeddedHistoryInsets;->attach(Ljava/lang/Object;Landroid/view/View;)V
            """.trimIndent())
        }
        // Normalize the exact grocery/e-gift placeholder pair at presentation binding.
        // Compose uses a fixed TextData plus a list of rotating TextData values.
        val hints = ComposeHintConverter.method
        check(hints.accessFlags == 25 && hints.implementation?.registerCount == 9)
        val hintCode = checkNotNull(hints.implementation).instructions.toList()
        check(hintCode.first().opcode == Opcode.INVOKE_STATIC &&
            hintCode.count {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == HINT && ref.name == "b" && ref.returnType == "Ljava/util/List;"
            } == 2)
        hints.addInstructions(0, """
            invoke-static {p0}, Ldev/vtsal/blinkit/extension/HistorySearchHints;->compose(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p0
            check-cast p0, $HINT
        """.trimIndent())
        // Legacy binder holds the original model in v1. Wrap only the native
        // fixed-hint result and both rotating-list results, without changing
        // the model, search actions, or any other animation.
        val binder = LegacySearchBind.method
        check(binder.accessFlags == 1 && binder.implementation?.registerCount == 40)
        val bindCode = checkNotNull(binder.implementation).instructions.toList()
        check(bindCode[0].opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (bindCode[0] as TwoRegisterInstruction).registerA == 0 &&
            (bindCode[0] as TwoRegisterInstruction).registerB == 38 &&
            bindCode[1].opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (bindCode[1] as TwoRegisterInstruction).registerA == 1 &&
            (bindCode[1] as TwoRegisterInstruction).registerB == 39)
        val bindSites = bindCode.indices.mapNotNull { i ->
            val ref = (bindCode[i] as? ReferenceInstruction)?.reference as? MethodReference
            if (bindCode[i].opcode != Opcode.INVOKE_VIRTUAL ||
                ref?.definingClass != LEGACY_SEARCH_DATA ||
                ref.name !in setOf("i3","j3") || ref.parameterTypes.isNotEmpty()) return@mapNotNull null
            val ret = if (ref.name == "i3") "Ljava/lang/String;" else "Ljava/util/List;"
            check(ref.returnType == ret)
            val call = bindCode[i] as FiveRegisterInstruction
            check(call.registerCount == 1 && call.registerC == 2)
            val move = bindCode[i+1]
            check(move.opcode == Opcode.MOVE_RESULT_OBJECT && (move as OneRegisterInstruction).registerA == 2)
            Triple(i+2, if (ref.name == "i3") "legacyFixed" else "legacyList", ret)
        }
        check(bindSites.count { it.second == "legacyFixed" } == 1 &&
            bindSites.count { it.second == "legacyList" } == 2)
        bindSites.sortedByDescending { it.first }.forEach { (index, helper, type) ->
            binder.addInstructions(index, """
                invoke-static {v1, v2}, Ldev/vtsal/blinkit/extension/HistorySearchHints;->$helper(Ljava/lang/Object;$type)$type
                move-result-object v2
            """.trimIndent())
        }
        document("AndroidManifest.xml").use { markInstalled(it, "order_history") }
    }
}
