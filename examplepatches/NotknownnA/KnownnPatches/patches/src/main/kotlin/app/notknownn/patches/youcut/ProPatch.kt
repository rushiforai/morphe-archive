package app.notknownn.patches.youcut

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.notknownn.patches.youcut.Constants.COMPATIBILITY_YOUCUT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Resource ids from res/values/public.xml in YouCut 1.730.1226. They are the only stable anchor
// for the two hidden items: the title const is unique inside each list-building method, while the
// item ids are not (see below).
private const val STRING_ENHANCE = 0x7f1301d1 // string/enhance  ("Enhance" / "Mejorar")
private const val STRING_AI_TRIM = 0x7f13004f // string/ai_trim  ("AI Trim" / "Recorte IA")

// LC9/z.a is the dispatch key, and it differs per list. It is used only to confirm the right
// construction was found, never to filter a dispatcher: 0x22 is AI Trim in the primary strip but
// Rotate in the secondary menu, so an id-level filter would break Rotate/crop.
private const val ID_ENHANCE_PRIMARY = 0x124
private const val ID_AI_TRIM_PRIMARY = 0x22
private const val ID_ENHANCE_SECONDARY = 0x124
private const val ID_AI_TRIM_SECONDARY = 0x225
private const val ID_ENHANCE_PIP = 0x157

// Every item is built as `const <id>` ... `const <title>` `LC9/z.<init>(IZZII)V` `ArrayList.add`.
// Only a handful of consts (badge flag, icon, title) sit between the id and the title, so the id
// search is bounded to keep an unrelated literal further up from matching.
private const val CONSTRUCTION_LOOKBEHIND = 12

// Parameter list of the LC9/z constructor used by every item built in these lists.
private val LC9_Z_ITEM_PARAMETERS = listOf("I", "Z", "Z", "I", "I")

private const val YOUCUT_VERSION_HINT = "This patch was written for YouCut 1.730.1226."

@Suppress("unused")
val youcutProPatch = patch(
    name = "Enable pro",
    description = "Unlocks pro features, removes ads and the export watermark, and hides the " +
        "Enhance and AI Trim entries that cannot work without the cloud backend.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUCUT)

    execute {
        // billing/c.d(Context)Z - the entitlement truth source.
        // Prepending the return short-circuits all five OR-ed sources (SubscribePro,
        // com.camerasideas.trimmer.vip, User.expireType, SubscribeProOfHw, MMKV fup/redeem) and
        // every one of the 101 invoke sites, which is what unlocks premium filters/effects too.
        // The fallback fingerprint keeps the hook working if a literal moves out of the body.
        val proEntitlementMethod = ProEntitlementFingerprint.methodOrNull
            ?: ProEntitlementFallbackFingerprint.methodOrNull
            ?: throw PatchException("Could not find the YouCut entitlement check (billing/c.d).")

        proEntitlementMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // BannerAds.b(ViewGroup, String)V - no banner is ever attached. Two of the five banner call
        // sites (AlbumWallPresenter.M and the R8 lambda in com/applovin/impl/X) consult neither
        // AdDeploy.e() nor billing/c.d, so the pro hook alone leaves them alive.
        val bannerLoadMethod = BannerLoadFingerprint.methodOrNull
            ?: BannerLoadFallbackFingerprint.methodOrNull
            ?: throw PatchException("Could not find the YouCut banner entry point (mobileads/c.b).")

        bannerLoadMethod.addInstructions(0, "return-void")

        // ------------------------------------------------------------
        // Remove the cloud-only AI tool entries (Enhance + "Recorte IA").
        // They need the cloud AI backend and cannot run on a patched install, so the whole button
        // is dropped from every menu that builds it. These edits used to live in their own patch.
        // ------------------------------------------------------------

        // 1. Editor primary tool strip. VideoToolsMenuLayout is inflated from
        //    res/layout/video_edit_tools_layout.xml (@id/video_menu_rv) and builds its OWN
        //    ArrayList<LC9/z> in <init>, which it hands to VideoToolsMenuAdapter. It is not fed
        //    by the C9/w model, so it has to be patched independently.
        val primaryMenu = VideoToolsMenuLayoutCtorFingerprint.methodOrNull
            ?: throw PatchException(
                "Could not find VideoToolsMenuLayout.<init>(Context, AttributeSet), which builds " +
                    "the editor tool strip. $YOUCUT_VERSION_HINT"
            )

        primaryMenu.dropToolItem(
            itemId = ID_ENHANCE_PRIMARY,
            titleRes = STRING_ENHANCE,
            toolName = "Enhance",
            site = "VideoToolsMenuLayout.<init>"
        )
        primaryMenu.dropToolItem(
            itemId = ID_AI_TRIM_PRIMARY,
            titleRes = STRING_AI_TRIM,
            toolName = "AI Trim",
            site = "VideoToolsMenuLayout.<init>"
        )

        // 2. Editor secondary tool menu (shown when a clip is selected). C9/w.getMenuList()
        //    rebuilds VideoSecondaryMenuDelegate.p/q on every selection (it clears both lists
        //    first), so dropping the item here is re-evaluated every time and carries no state.
        val secondaryMenu = SecondaryToolsMenuListFingerprint.methodOrNull
            ?: throw PatchException(
                "Could not find C9/w.getMenuList(), which builds the editor secondary tool menu. " +
                    YOUCUT_VERSION_HINT
            )

        secondaryMenu.dropToolItem(
            itemId = ID_ENHANCE_SECONDARY,
            titleRes = STRING_ENHANCE,
            toolName = "Enhance",
            site = "C9/w.getMenuList"
        )
        secondaryMenu.dropToolItem(
            itemId = ID_AI_TRIM_SECONDARY,
            titleRes = STRING_AI_TRIM,
            toolName = "AI Trim",
            site = "C9/w.getMenuList"
        )

        // 3. PIP secondary tool menu. C9/h.getMenuList() builds the list for the T delegate.
        //    Only Enhance exists there; AI Trim is not offered in the PIP menu.
        val pipMenu = PipToolsMenuListFingerprint.methodOrNull
            ?: throw PatchException(
                "Could not find C9/h.getMenuList(), which builds the PIP secondary tool menu. " +
                    YOUCUT_VERSION_HINT
            )

        pipMenu.dropToolItem(
            itemId = ID_ENHANCE_PIP,
            titleRes = STRING_ENHANCE,
            toolName = "Enhance",
            site = "C9/h.getMenuList"
        )
    }
}

/**
 * NOPs the `ArrayList.add` that appends the [toolName] item to the list built in this method.
 *
 * The item is located at patch time, never by a hard-coded index:
 * `const <itemId>` ... `const <titleRes>` `LC9/z.<init>(IZZII)V` `ArrayList.add`.
 * The add result is unused, so replacing that single instruction with `nop` only drops the
 * entry; the item construction and every neighbouring item are left untouched.
 *
 * Throws [PatchException] instead of silently leaving a dead button in place.
 */
private fun MutableMethod.dropToolItem(
    itemId: Int,
    titleRes: Int,
    toolName: String,
    site: String
) {
    val instructions = implementation?.instructions
        ?: throw PatchException("$site has no method body. $YOUCUT_VERSION_HINT")

    // The title string resource is unique inside each of these methods, so it anchors the item.
    // Requiring exactly one match makes a duplicated/moved literal fail loudly.
    val titleIndices = instructions.indices.filter {
        instructions[it].narrowLiteralOrNull() == titleRes
    }
    if (titleIndices.size != 1) {
        throw PatchException(
            "Expected exactly one $toolName title reference " +
                "(string 0x${titleRes.toString(16)}) in $site, found ${titleIndices.size}. " +
                YOUCUT_VERSION_HINT
        )
    }
    val titleIndex = titleIndices.single()

    // Confirm the id belongs to the same construction instead of a neighbour or a dispatcher.
    val idIndex = (maxOf(0, titleIndex - CONSTRUCTION_LOOKBEHIND)..titleIndex).lastOrNull {
        instructions[it].narrowLiteralOrNull() == itemId
    }
    if (idIndex == null) {
        throw PatchException(
            "The $toolName item in $site does not carry the expected id " +
                "0x${itemId.toString(16)} next to title 0x${titleRes.toString(16)}. " +
                YOUCUT_VERSION_HINT
        )
    }

    // The item is constructed with LC9/z.<init>(IZZII)V right after its title const. The other
    // LC9/z constructors ((III)V) are used by different items and are skipped by the filter.
    val constructorIndex = (titleIndex until instructions.size).firstOrNull { index ->
        val reference = instructions[index].methodReferenceOrNull
        reference != null &&
            reference.definingClass == "LC9/z;" &&
            reference.name == "<init>" &&
            reference.parameterTypes.map { it.toString() } == LC9_Z_ITEM_PARAMETERS
    } ?: throw PatchException(
        "Could not find the LC9/z.<init>(IZZII)V construction of the $toolName item in $site. " +
            YOUCUT_VERSION_HINT
    )

    // The add that appends the freshly built item. `add(Object)` only: the two-argument
    // `add(int, Object)` belongs to the "Update" promo item, which must be left alone.
    val addIndex = (constructorIndex until instructions.size).firstOrNull { index ->
        val instruction = instructions[index]
        val reference = instruction.methodReferenceOrNull
        reference != null &&
            reference.definingClass == "Ljava/util/ArrayList;" &&
            reference.name == "add" &&
            reference.parameterTypes.size == 1 &&
            (instruction.opcode == Opcode.INVOKE_VIRTUAL ||
                instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE)
    } ?: throw PatchException(
        "Could not find the ArrayList.add call that appends the $toolName item in $site. " +
            YOUCUT_VERSION_HINT
    )

    // Drop the item from the list.
    replaceInstruction(addIndex, "nop")
}

/** The literal of a `const`/`const/4`/`const/16`, or null for every other instruction. */
private fun Instruction.narrowLiteralOrNull(): Int? =
    (this as? NarrowLiteralInstruction)?.narrowLiteral

/** The method this instruction calls, or null for fields/types and non-reference opcodes. */
private val Instruction.methodReferenceOrNull: MethodReference?
    get() = ((this as? ReferenceInstruction)?.reference as? MethodReference)
