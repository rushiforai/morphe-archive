package app.pvlang.patches.primevideo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.pvlang.patches.shared.Constants.COMPATIBILITY_PRIME_VIDEO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/pvlang/extension/primevideo/LanguageBadges;"
private const val TITLE_CARD_BADGE = "Lcom/amazon/pv/ui/card/TitleCardBadge;"
private const val TILE_ICONS_CLASS = "Lapp/pvlang/extension/primevideo/TileIcons;"
private const val USER_LISTS_CLASS = "Lapp/pvlang/extension/primevideo/UserLists;"
private const val MENU_OPTIONS_CLASS = "Lapp/pvlang/extension/primevideo/MenuOptions;"

/**
 * Replaces every `return-object vX` with:
 *   invoke-static/range {vX .. vX}, EXT->[exitMethod](Object)Object
 *   move-result-object vX
 *   check-cast vX, [castType]
 *   return-object vX
 *
 * replaceInstruction keeps the labels at the position of the original return-object,
 * so jumps to it land on the extension call.
 * The /range form allows a register with any number.
 */
private fun MutableMethod.wrapObjectReturns(
    exitMethod: String,
    castType: String,
    extensionClass: String = EXTENSION_CLASS,
) {
    val returns = instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index to (it.value as OneRegisterInstruction).registerA }
        .reversed()

    check(returns.isNotEmpty()) { "No return-object in $definingClass->$name" }

    returns.forEach { (index, register) ->
        replaceInstruction(
            index,
            "invoke-static/range {v$register .. v$register}, " +
                "$extensionClass->$exitMethod(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        addInstructions(
            index + 1,
            """
                move-result-object v$register
                check-cast v$register, $castType
                return-object v$register
            """,
        )
    }
}

/** At the start of the method, passes a single register (e.g. `this` or a parameter) to the extension. */
private fun MutableMethod.callEnter(register: String, enterMethod: String) {
    addInstruction(
        0,
        "invoke-static/range {$register .. $register}, $EXTENSION_CLASS->$enterMethod(Ljava/lang/Object;)V",
    )
}

/** Whether the constructor calls Object.<init> directly (i.e. it is the primary constructor, not an overload). */
private fun MutableMethod.callsObjectInit(): Boolean =
    instructionsOrNull.orEmpty().any { insn ->
        (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
            ((insn as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == "Ljava/lang/Object;" && ref.name == "<init>"
            }
    }


/** Before every return-void: passes `this` (p0) to the extension. */
private fun MutableMethod.callBeforeReturnVoid(extensionCall: String) {
    val returnVoids = instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .reversed()
    check(returnVoids.isNotEmpty()) { "No return-void in $definingClass->$name" }
    returnVoids.forEach { index ->
        replaceInstruction(index, "invoke-static/range {p0 .. p0}, $extensionCall")
        addInstruction(index + 1, "return-void")
    }
}

@Suppress("unused")
val languageBadgePatch = patch(
    name = "Language and availability badges",
    description = "Marks titles on tiles (carousels, search results) and on the detail page: " +
        "🔊 / CC icons show whether audio / subtitles exist in the chosen language (green = available, grey = missing), " +
        "and an open (green) or closed (red) lock shows whether the title is included in your subscription or costs extra. " +
        "Adds your own local lists: \"To watch\" and \"Hidden\" (buttons on tiles and in the long-press menu; " +
        "hidden titles are removed from carousels and search results), and a floating button with a panel " +
        "(language, filters that dim non-matching tiles, the lists, backup). " +
        "Also adds the mod name and version to the app info in Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PRIME_VIDEO)

    extendWith("extensions/extension.mpe")

    execute {
        // 0. Application context for the extension.
        ApplicationOnCreateFingerprint.method.callEnter("p0", "onApplicationCreate")

        // 1. Store languages in the cache whenever a HeaderModel is created (opening a title, prefetch, fetching for tiles).
        val headerModelClass = HeaderModelAudioLanguagesFingerprint.classDef
        val primaryConstructors = headerModelClass.methods.filter { it.name == "<init>" && it.callsObjectInit() }
        check(primaryConstructors.size == 1) {
            "Expected exactly one primary HeaderModel constructor, found ${primaryConstructors.size}"
        }
        primaryConstructors.single().apply {
            val returnVoids = instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .reversed()
            check(returnVoids.isNotEmpty()) { "No return-void in HeaderModel constructor" }
            returnVoids.forEach { index ->
                replaceInstruction(
                    index,
                    "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS->onHeaderModel(Ljava/lang/Object;)V",
                )
                addInstruction(index + 1, "return-void")
            }
        }

        // 2. Detail page (older variant): label computed from HeaderModel (parameter p1).
        DetailHeroBadgeFingerprint.method.apply {
            wrapObjectReturns("exitDetailBadge", TITLE_CARD_BADGE)
            callEnter("p1", "enterDetailBadge")
        }

        // 2b. Detail page (Rover): data from detailPageHeader (TitleAssetMetadataV1Output), stored in the cache.
        RoverHeroBadgeFingerprint.method.apply {
            wrapObjectReturns("exitRoverBadge", TITLE_CARD_BADGE)
            callEnter("p0", "enterRoverBadge")
        }

        // 3. Tiles: tile ASIN for the icons + background data fetch (tile badge unchanged).
        TitleCardBadgeFingerprint.method.apply {
            wrapObjectReturns("exitTileBadge", TITLE_CARD_BADGE)
            callEnter("p0", "enterTileBadge")
        }

        // 3a. Icons: card Modifier (4th parameter, p3) -> modifier.then(drawWithContent { icons }).
        TitleCarouselCardViewFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p3 .. p3}, $TILE_ICONS_CLASS->wrapCardModifier(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p3
                check-cast p3, Landroidx/compose/ui/Modifier;
            """,
        )

        // 3b. Icons on list cards (search results in list mode): the Modifier is the 5th parameter (p4).
        //     The parameter type is checked so a signature change in a new app version cannot break the registers.
        TitleListCardViewFingerprint.method.apply {
            check(parameterTypes.getOrNull(4)?.toString() == "Landroidx/compose/ui/Modifier;") {
                "PVUITitleListCardView: 5th parameter is not Modifier"
            }
            addInstructions(
                0,
                """
                    invoke-static/range {p4 .. p4}, $TILE_ICONS_CLASS->wrapCardModifier(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p4
                    check-cast p4, Landroidx/compose/ui/Modifier;
                """,
            )
        }

        // 3c. Icons on the detail page: the badge text from step 2/2b carries an invisible code;
        //     at the entry of PVUILabelBadge the code is turned into icons (p1 = Modifier) and removed from the text (p0).
        LabelBadgeFingerprint.method.apply {
            check(
                parameterTypes.getOrNull(0)?.toString() == "Ljava/lang/String;" &&
                    parameterTypes.getOrNull(1)?.toString() == "Landroidx/compose/ui/Modifier;",
            ) { "PVUILabelBadge: expected (String, Modifier, ...) parameters" }
            addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p1}, $TILE_ICONS_CLASS->wrapBadgeModifier(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, Landroidx/compose/ui/Modifier;
                    invoke-static/range {p0 .. p0}, $TILE_ICONS_CLASS->stripBadgeText(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p0
                """,
            )
        }

        // 4. Mod name and version in Settings (next to the app version number).
        ClientVersionFingerprint.method.wrapObjectReturns("decorateClientVersion", "Ljava/lang/String;")

        // 5. Own lists: remove hidden titles (and filtered ones, when dimming is off) from tile lists.
        listOf(TransformCollectionCardsFingerprint, SearchMapNotNullFingerprint, BrowseItemsFingerprint).forEach {
            it.method.wrapObjectReturns("filterTiles", "Ljava/util/List;", USER_LISTS_CLASS)
        }

        // 6. Long-press menu: "Add to To watch" / "Hide" appended to additionalOptions at the end of the constructor.
        val longClickConstructors = WatchOptionsLongClickFingerprint.classDef.methods.filter {
            it.name == "<init>" &&
                it.parameterTypes.size == 16 &&
                it.parameterTypes[3].toString() == "Lcom/amazon/avod/discovery/collections/BaseTitleCardViewModel;" &&
                it.parameterTypes[6].toString() == "Ljava/util/List;"
        }
        check(longClickConstructors.size == 1) {
            "Expected one WatchOptionsLongClickListener constructor, found ${longClickConstructors.size}"
        }
        longClickConstructors.single().callBeforeReturnVoid(
            "$MENU_OPTIONS_CLASS->onLongClickListener(Ljava/lang/Object;)V",
        )
    }
}
