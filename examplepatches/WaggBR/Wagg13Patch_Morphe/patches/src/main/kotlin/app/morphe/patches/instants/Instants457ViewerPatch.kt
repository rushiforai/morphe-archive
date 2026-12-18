package app.morphe.patches.instants

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SAVE_HELPER_457 = "Lapp/morphe/extension/instants/InstantsSaveImage;"
private const val STRINGS_HELPER_457 = "Lapp/morphe/extension/instants/InstantsStrings;"
private const val CONSUMPTION_VM_457 = "Lcom/instagram/quicksnap/viewer/viewmodel/QuickSnapConsumptionViewModel;"

// The 457 build has no Compose trace strings, so the viewer is located by what is not obfuscated:
// the factory of a menu item builds its id from the string below.
private const val MENU_ITEM_ID_PREFIX_457 = "quick_snap_context_menu_"

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** Factory of one menu item: static (composer, action enum, text) -> item. */
private object ViewerMenuItemFactory457Fingerprint : Fingerprint(
    returnType = "L",
    custom = { method, _ ->
        method.parameterTypes.size == 3 &&
            method.parameterTypes[2].toString() == "Ljava/lang/String;" &&
            method.implementation?.instructions?.any { instruction ->
                (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                    (((instruction as ReferenceInstruction).reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)
                        ?.string == MENU_ITEM_ID_PREFIX_457)
            } == true
    },
)

// Set before the fingerprints below are resolved (fingerprints are matched lazily, on first use).
private var factoryClass457 = ""
private var factoryName457 = ""
private var builderClass457 = ""
private var builderName457 = ""

/** Builds the viewer's context menu items: calls the item factory once per entry (5 entries). */
private object ViewerMenuItems457Fingerprint : Fingerprint(
    custom = { method, _ ->
        factoryName457.isNotEmpty() &&
            method.implementation?.instructions?.count { instruction ->
                val ref = instruction.methodRef()
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    ref?.definingClass == factoryClass457 && ref.name == factoryName457
            }.let { it != null && it >= 4 }
    },
)

/** The viewer composable: the one that builds the menu and receives the consumption view model. */
private object ViewerScreen457Fingerprint : Fingerprint(
    custom = { method, _ ->
        builderName457.isNotEmpty() &&
            method.parameterTypes.any { it.toString() == CONSUMPTION_VM_457 } &&
            method.implementation?.instructions?.any { instruction ->
                val ref = instruction.methodRef()
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    ref?.definingClass == builderClass457 && ref.name == builderName457
            } == true
    },
)

private var menuEnumType457 = ""

private fun List<Instruction>.selectedItemIdReadIndexes457(enumType: String): List<Int> =
    indices.filter { index ->
        val instruction = this[index]
        if (instruction.opcode != Opcode.IGET) return@filter false
        val field = (instruction as ReferenceInstruction).reference as? FieldReference ?: return@filter false
        if (field.type != "I") return@filter false
        val castBefore = (maxOf(0, index - 8) until index).any {
            this[it].opcode == Opcode.CHECK_CAST &&
                ((this[it] as ReferenceInstruction).reference as? TypeReference)?.type == field.definingClass
        }
        val entriesAfter = ((index + 1)..minOf(lastIndex, index + 3)).any {
            this[it].opcode == Opcode.SGET_OBJECT &&
                ((this[it] as ReferenceInstruction).reference as? FieldReference).let { entries ->
                    entries != null && entries.type == "Lkotlin/enums/EnumEntries;" &&
                        entries.definingClass == enumType
                }
        }
        castBefore && entriesAfter
    }

/** The menu click handler: maps the selected item's id to an entry of the menu action enum. */
private object ViewerMenuSelection457Fingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        menuEnumType457.isNotEmpty() &&
            method.implementation?.instructions?.toList()
                ?.selectedItemIdReadIndexes457(menuEnumType457)?.isNotEmpty() == true
    },
)

/**
 * Viewer features for Instants 457:
 *  - "Save to gallery" row in the friends' Instant menu (same extension code as 451);
 *  - the viewer state reported on every composition, which feeds "Go back" (the last Instant that
 *    was passed is replayed) and the save row. When no posts are left the state has no current
 *    model, which the tracker reads as "the last Instant was passed".
 */
@Suppress("unused")
val instantsViewer457Patch = bytecodePatch {
    compatibleWith(INSTANTS_457_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    dependsOn(instantsGallery457Patch)

    execute {
        val factory = ViewerMenuItemFactory457Fingerprint.method
        factoryClass457 = factory.definingClass
        factoryName457 = factory.name
        val enumType = factory.parameterTypes[1].toString()

        val menu = ViewerMenuItems457Fingerprint.method
        builderClass457 = menu.definingClass
        builderName457 = menu.name
        val menuInstructions = menu.implementation!!.instructions.toList()

        // ---- 1) the menu row -----------------------------------------------------------------
        val factoryCalls = menuInstructions.withIndex().filter { (_, instruction) ->
            val ref = instruction.methodRef()
            instruction.opcode == Opcode.INVOKE_STATIC &&
                ref?.definingClass == factory.definingClass && ref.name == factory.name
        }
        check(factoryCalls.size >= 2) { "Instants 457: expected the viewer menu item calls, found ${factoryCalls.size}" }

        fun enumFieldBefore(callIndex: Int): Int = (callIndex - 1 downTo 0).first { index ->
            menuInstructions[index].opcode == Opcode.SGET_OBJECT &&
                ((menuInstructions[index] as ReferenceInstruction).reference as FieldReference).type == enumType
        }

        val lastCall = factoryCalls.last()
        val lastCallInstruction = lastCall.value as FiveRegisterInstruction
        val composerRegister = lastCallInstruction.registerC
        val enumRegister = lastCallInstruction.registerD
        val textRegister = lastCallInstruction.registerE

        val addInstruction = (lastCall.index + 1 until menuInstructions.size).map { menuInstructions[it] }.first {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.name == "add"
        }
        val listRegister = (addInstruction as FiveRegisterInstruction).registerC
        val addReference = addInstruction.methodRef()!!
        check(listOf(composerRegister, enumRegister, textRegister, listRegister).all { it < 16 }) {
            "Instants 457: viewer menu registers do not fit a 4-bit encoding"
        }

        // The row is built by the app's own factory from an action enum (icon, id, destructive
        // flag), using the action of the second item ("Pular") as a base; its icon is then swapped
        // for the download icon with the factory's own painter function.
        val baseField = (menuInstructions[enumFieldBefore(factoryCalls[1].index)] as ReferenceInstruction).reference as FieldReference
        val factoryInstructions = factory.implementation!!.instructions.toList()
        val painterCallIndex = factoryInstructions.indexOfFirst { instruction ->
            val ref = instruction.methodRef()
            instruction.opcode == Opcode.INVOKE_STATIC && ref != null && ref.returnType != "V" &&
                ref.parameterTypes.size == 2 && ref.parameterTypes[1].toString() == "I"
        }
        check(painterCallIndex >= 0) { "Instants 457: icon painter call not found in the menu item factory" }
        val painterReference = factoryInstructions[painterCallIndex].methodRef()!!
        val painterResRegister = (factoryInstructions[painterCallIndex] as FiveRegisterInstruction).registerD
        val iconField = (0 until painterCallIndex).reversed().map { factoryInstructions[it] }.first {
            it.opcode == Opcode.IGET && (it as TwoRegisterInstruction).registerA == painterResRegister
        }.let { (it as ReferenceInstruction).reference as FieldReference }
        check(iconField.definingClass == enumType && iconField.type == "I") {
            "Instants 457: icon resource field not found on the menu action enum"
        }
        fun MethodReference.descriptor() =
            "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

        val insertAt = enumFieldBefore(lastCall.index)
        menu.addInstructions(
            insertAt,
            """
            sget-object v$enumRegister, ${baseField.definingClass}->${baseField.name}:${baseField.type}
            invoke-static {}, $STRINGS_HELPER_457->saveToGallery()Ljava/lang/String;
            move-result-object v$textRegister
            invoke-static {v$composerRegister, v$enumRegister, v$textRegister}, ${factory.let {
                "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}"
            }}
            move-result-object v$textRegister
            iget v$enumRegister, v$enumRegister, ${iconField.definingClass}->${iconField.name}:I
            invoke-static {v$enumRegister}, $SAVE_HELPER_457->downloadIcon(I)I
            move-result v$enumRegister
            invoke-static {v$composerRegister, v$enumRegister}, ${painterReference.descriptor()}
            move-result-object v$enumRegister
            invoke-static {v$textRegister, v$enumRegister}, $SAVE_HELPER_457->markMenuItem(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$textRegister
            invoke-virtual {v$listRegister, v$textRegister}, ${addReference.descriptor()}
            """.trimIndent(),
        )

        // ---- 2) the click: report the id of every selected item (our id matches no enum entry,
        //         which the app's handler ignores) ----------------------------------------------
        menuEnumType457 = enumType
        val selection = ViewerMenuSelection457Fingerprint.method
        val selectionInstructions = selection.implementation!!.instructions.toList()
        val idReads = selectionInstructions.selectedItemIdReadIndexes457(enumType)
        check(idReads.isNotEmpty()) { "Instants 457: menu selection handler not found" }
        for (idRead in idReads.sortedDescending()) {
            val idRegister = (selectionInstructions[idRead] as TwoRegisterInstruction).registerA
            selection.addInstructions(
                idRead + 1,
                "invoke-static/range {v$idRegister .. v$idRegister}, $SAVE_HELPER_457->onMenuSelected(I)V",
            )
        }

        // ---- 3) the viewer state, on every composition ----------------------------------------
        val screen = ViewerScreen457Fingerprint.method
        val screenInstructions = screen.implementation!!.instructions.toList()
        val menuCallIndex = screenInstructions.indexOfFirst { instruction ->
            val ref = instruction.methodRef()
            instruction.opcode == Opcode.INVOKE_STATIC &&
                ref?.definingClass == menu.definingClass && ref.name == menu.name
        }
        check(menuCallIndex >= 0) { "Instants 457: viewer menu call not found" }

        // The state is the receiver of the zero-argument accessor that resolves the current post
        // just before the menu is built (state.A0A() -> model that holds the Media and the User).
        val accessorIndex = (menuCallIndex - 1 downTo 0).first { index ->
            val instruction = screenInstructions[index]
            val ref = instruction.methodRef()
            (instruction.opcode == Opcode.INVOKE_VIRTUAL || instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ref != null && ref.parameterTypes.isEmpty() &&
                ref.returnType.startsWith("L") && ref.returnType != "Ljava/lang/String;" &&
                ref.returnType != "Ljava/lang/Boolean;"
        }
        val accessor = screenInstructions[accessorIndex]
        val stateType = accessor.methodRef()!!.definingClass
        val stateRegister = if (accessor is RegisterRangeInstruction) accessor.startRegister
        else (accessor as FiveRegisterInstruction).registerC

        // Where the state is first obtained (check-cast of the collected value), so that it is
        // reported even when the menu is not built (no posts left).
        val castIndex = screenInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CHECK_CAST &&
                ((instruction as ReferenceInstruction).reference as? TypeReference)?.type == stateType &&
                (instruction as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == stateRegister
        }
        val report = "invoke-static/range {v$stateRegister .. v$stateRegister}, $SAVE_HELPER_457->onViewerState(Ljava/lang/Object;)V"
        if (castIndex in 0 until menuCallIndex) {
            screen.addInstructions(castIndex + 1, report)
        } else {
            screen.addInstructions(menuCallIndex, report)
        }
    }
}
