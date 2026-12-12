package app.sjshb57.patches.neatreader.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

private const val MAIN_ACTIVITY = "Lcom/gzhi/neatreader/r2/ui/MainActivity;"
private const val NAVIGATION_VIEW = "Lcom/google/android/material/bottomnavigation/BottomNavigationView;"
private const val MENU_SIZE = "Landroid/view/Menu;->size()I"
private const val MENU_ADD = "Landroid/view/Menu;->add(IIII)Landroid/view/MenuItem;"
private const val MENU_REMOVE = "Landroid/view/Menu;->removeItem(I)V"
private const val PREMIUM = "Lcom/gzhi/neatreader/r2/main/R${'$'}id;->im_premium:I"

private fun Method.hasReferences(vararg references: String): Boolean {
    val found = instructionsOrNull?.mapNotNull {
        it.getReference<Reference>()?.toString()
    } ?: emptyList()
    return references.all { it in found }
}

private val addPromotionFingerprint = Fingerprint(
    definingClass = MAIN_ACTIVITY,
    returnType = "V",
    parameters = listOf(NAVIGATION_VIEW, "I", "I", "Z"),
    custom = { method, _ -> method.hasReferences(MENU_SIZE, MENU_ADD, PREMIUM) },
)

private val removePromotionFingerprint = Fingerprint(
    custom = { method, owner ->
        (owner.type == MAIN_ACTIVITY || owner.type.startsWith(MAIN_ACTIVITY.removeSuffix(";") + "$")) &&
            method.hasReferences(MENU_SIZE, MENU_REMOVE, PREMIUM)
    },
)

private val onStartFingerprint = Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onStart",
    returnType = "V",
    parameters = emptyList(),
    custom = { method, _ -> method.hasReferences(MENU_SIZE) },
)

private fun MutableMethod.replaceMenuSize(size: Int) {
    val code = implementation!!.instructions
    val index = code.indices.single {
        code[it].opcode == Opcode.INVOKE_INTERFACE &&
            code[it].getReference<MethodReference>()?.toString() == MENU_SIZE &&
            code.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT &&
            code.getOrNull(it + 2)?.opcode == Opcode.CONST_4 &&
            (code[it + 2] as NarrowLiteralInstruction).narrowLiteral == 5
    } + 2
    val register = code[index].registersUsed.single()
    replaceInstruction(index, "const/4 v$register, $size")
}

@Suppress("unused")
val hideBottomNavigationItemsPatch = patch(
    name = "Hide Bottom Navigation Items",
    description = "Hides the selected cloud and membership tabs from the bottom navigation bar.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER)
    category("Navigation")

    val hideCloud = booleanOption(key = "hideCloud", default = true, title = "Hide cloud tab", required = true)
    val hidePremium = booleanOption(key = "hidePremium", default = true, title = "Hide premium tab", required = true)

    execute {
        val cloud = hideCloud.value == true
        val premium = hidePremium.value == true
        if (!cloud && !premium) return@execute

        val hidden = buildSet {
            if (cloud) add("im_cloud")
            if (premium) add("im_premium")
        }
        resourceXml("res/menu/menu_bottom_navigation.xml").use { menu ->
            val items = menu.root.children("item").filter { it.attribute("android:id")?.substringAfterLast('/') in hidden }
            check(items.size == hidden.size) { "Missing bottom navigation items" }
            items.forEach { it.remove() }
        }

        val addPromotion = addPromotionFingerprint.matchAll().single().method
        val removePromotion = removePromotionFingerprint.matchAll().single().method
        if (premium) {
            addPromotion.returnEarly()
            if (removePromotion.returnType == "V" && removePromotion.parameterTypes.map { it.toString() } == listOf(NAVIGATION_VIEW)) {
                removePromotion.returnEarly()
            }
        } else {
            addPromotion.replaceMenuSize(4)
            removePromotion.replaceMenuSize(4)
        }
        onStartFingerprint.matchAll().single().method.replaceMenuSize(5 - hidden.size)
    }
}
