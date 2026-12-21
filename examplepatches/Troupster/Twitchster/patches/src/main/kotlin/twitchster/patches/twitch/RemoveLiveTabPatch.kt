package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import twitchster.patches.twitch.Constants.EXTENSION
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

private const val HOME_TABS = "Ltwitchster/extension/twitch/HomeTabs;"
private const val FEED_PAGE = "Ltv/twitch/android/models/feed/DiscoveryFeedPage;"
private const val LIVE_LOCATION = "Ltv/twitch/android/models/feed/FeedLocation\$Live;"
private const val CLIPS_LOCATION = "Ltv/twitch/android/models/feed/FeedLocation\$Clips;"

private fun Method.readsInstance(type: String) = implementation?.instructions?.any {
    it.opcode == Opcode.SGET_OBJECT &&
        ((it as ReferenceInstruction).reference as FieldReference).let { f -> f.definingClass == type && f.name == "INSTANCE" }
} == true

private fun Method.hasString(text: String) = implementation?.instructions?.any {
    it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string.contains(text)
} == true

/** Home's tab list, signed in or out: (boolean) to a List, naming the Live and Clips locations. */
private fun Method.isTabList() = returnType == "Ljava/util/List;" && parameters() == listOf("Z") &&
    readsInstance(LIVE_LOCATION) && readsInstance(CLIPS_LOCATION)

private fun Method.isOpeningPage() = returnType == FEED_PAGE &&
    hasString("DiscoveryFeedPage argument not supported for fragment ")

private fun Method.isFallbackIndex() = returnType == "I" && parameterTypes.isEmpty() &&
    !AccessFlags.STATIC.isSet(accessFlags)

/**
 * Sends every value [this] returns through [call] first. The return is replaced in place, so
 * jumps to it reach the new code too, and the call and return are added after it.
 */
private fun MutableMethod.wrapObjectReturns(call: String, cast: String) {
    val code = implementation?.instructions?.toList() ?: throw PatchException("$name has no code")
    code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed().forEach { index ->
        val register = (code[index] as OneRegisterInstruction).registerA
        replaceInstruction(index, "invoke-static/range {v$register .. v$register}, $call")
        addInstructions(
            index + 1,
            """
                move-result-object v$register
                check-cast v$register, $cast
                return-object v$register
            """,
        )
    }
}

/**
 * Three places, the ones ViolaTV's home tab hooks use (GPLv3, see NOTICE):
 * the two methods that list Home's tabs (signed in and signed out) lose their Live pages;
 * the "page to fall back to" of each list, a place in that list, becomes the first page;
 * and the page Home opens on, Live when nothing is asked for, becomes Following.
 */
@Suppress("unused")
val removeLiveTabPatch = patch(
    name = "Remove Live tab",
    description = "Removes the Live tab from the top of Home and opens Home on Following instead. If " +
        "another patch bundle has its own Live tab option, use only one of the two.",
) {
    compatibleWith(TWITCH_CHECKED)

    extendWith(EXTENSION)

    dependsOn(applicationHookPatch, classicHomePatch)

    execute {
        val tabLists = mutableListOf<String>()
        val openers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.isTabList() }) tabLists += classDef.type
            if (classDef.methods.any { it.isOpeningPage() }) openers += classDef.type
        }
        if (tabLists.isEmpty()) throw PatchException("Home's tab lists not found")
        val opener = openers.singleOrNull() ?: throw PatchException("Home's opening page: ${openers.size} candidates")

        tabLists.forEach { type ->
            val owner = mutableClassDefBy(type)
            owner.methods.filter { it.isTabList() }.forEach {
                it.wrapObjectReturns("$HOME_TABS->pages(Ljava/util/List;)Ljava/util/List;", "Ljava/util/List;")
            }
            val fallback = owner.methods.singleOrNull { it.isFallbackIndex() }
                ?: throw PatchException("$type has no single fallback page")
            val code = fallback.implementation?.instructions?.toList() ?: throw PatchException("Fallback page has no code")
            code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed().forEach { index ->
                val register = (code[index] as OneRegisterInstruction).registerA
                fallback.replaceInstruction(index, "const/16 v$register, 0x0")
                fallback.addInstructions(index + 1, "return v$register")
            }
        }

        mutableClassDefBy(opener).methods.single { it.isOpeningPage() }
            .wrapObjectReturns("$HOME_TABS->opening(Ljava/lang/Object;)Ljava/lang/Object;", FEED_PAGE)
        enableFeature("enableRemoveLiveTab")
    }
}
