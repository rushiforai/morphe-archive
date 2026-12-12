package app.sjshb57.patches.vomic

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal fun MutableClass.replaceBody(method: MutableMethod, body: MethodImplementation) {
    val replacement = MutableMethod(ImmutableMethod(
        method.definingClass, method.name, method.parameters, method.returnType,
        method.accessFlags, method.annotations, method.hiddenApiRestrictions, body,
    ))
    check(methods.remove(method))
    check(methods.add(replacement))
}

internal fun removeFlutterPlugins(vararg names: String) {
    val registrant = mutableClassDefBy("Lio/flutter/plugins/GeneratedPluginRegistrant;")
    val method = registrant.methods.single { it.name == "registerWith" &&
        it.parameterTypes.map(CharSequence::toString) == listOf("Lio/flutter/embedding/engine/FlutterEngine;") && it.returnType == "V" }
    val body = method.implementation!!
    val instructions = body.instructions.toList()
    val addresses = IntArray(instructions.size + 1)
    instructions.forEachIndexed { index, instruction -> addresses[index + 1] = addresses[index] + instruction.codeUnits }
    fun indexAt(address: Int) = addresses.binarySearch(address).also { check(it >= 0) }
    val blocks = body.tryBlocks.toList()
    val gotos = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
    val ranges = mutableListOf<IntRange>()
    val removedBlocks = mutableSetOf<Int>()
    val removedTypes = mutableSetOf<String>()
    val targets = names.toSet()
    check(targets.size == names.size)
    val references = instructions.map { it.getReference<Reference>() }

    for (name in targets) {
        val message = references.indices.single { index ->
            (references[index] as? StringReference)?.string?.startsWith("Error registering plugin $name,") == true
        }
        val matches = blocks.indices.mapNotNull { blockIndex ->
            val block = blocks[blockIndex]
            val handler = block.exceptionHandlers.singleOrNull() ?: return@mapNotNull null
            val start = indexAt(block.startCodeAddress)
            val end = indexAt(block.startCodeAddress + block.codeUnitCount)
            val catch = indexAt(handler.handlerCodeAddress)
            if (end >= catch || catch > message || catch !in instructions.indices ||
                instructions[catch].opcode != Opcode.MOVE_EXCEPTION) return@mapNotNull null
            val jump = (end until catch).lastOrNull { instructions[it].opcode in gotos } ?: return@mapNotNull null
            if ((jump + 1 until catch).any { instructions[it].opcode != Opcode.NOP }) return@mapNotNull null
            val next = indexAt(addresses[jump] + (instructions[jump] as OffsetInstruction).codeOffset)
            if (next <= message || next !in instructions.indices) return@mapNotNull null
            Triple(blockIndex, start until next, end)
        }
        val (blockIndex, range, end) = matches.single()
        val type = (range.first until end).mapNotNull { index ->
            if (instructions[index].opcode == Opcode.NEW_INSTANCE) (references[index] as? TypeReference)?.type else null
        }.single()
        val calls = (range.first until end).mapNotNull { references[it] as? MethodReference }
        check(calls.any { it.definingClass == type && it.name == "<init>" } && calls.any {
            it.definingClass == "Lio/flutter/embedding/engine/plugins/PluginRegistry;" && it.name == "add" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Lio/flutter/embedding/engine/plugins/FlutterPlugin;") && it.returnType == "V"
        }) { "Unexpected registration for $name" }
        check(removedBlocks.add(blockIndex) && removedTypes.add(type))
        check(ranges.none { range.first <= it.last && it.first <= range.last })
        ranges += range
    }

    fun checkBranch(from: Int, to: Int) {
        ranges.forEach { range ->
            check(from in range || to !in range || to == range.first) { "Branch into removed plugin registration" }
            check(from !in range || to in range || to == range.last + 1) { "Branch out of removed plugin registration" }
        }
    }
    instructions.forEachIndexed { index, instruction ->
        if (instruction is OffsetInstruction) {
            val target = indexAt(addresses[index] + instruction.codeOffset)
            checkBranch(index, target)
            val payload = instructions.getOrNull(target) as? SwitchPayload
            payload?.switchElements?.forEach { checkBranch(index, indexAt(addresses[index] + it.offset)) }
        }
    }
    val keptBlocks = blocks.filterIndexed { index, _ -> index !in removedBlocks }
    keptBlocks.forEach { block ->
        val start = indexAt(block.startCodeAddress)
        val end = indexAt(block.startCodeAddress + block.codeUnitCount)
        check(ranges.none { range -> start <= range.last && range.first < end ||
            block.exceptionHandlers.any { indexAt(it.handlerCodeAddress) in range } }) { "Overlapping exception handler" }
    }
    val updated = MutableMethodImplementation(ImmutableMethodImplementation(
        body.registerCount, instructions, keptBlocks, body.debugItems,
    ))
    ranges.sortedByDescending { it.first }.forEach { range ->
        for (index in range.reversed()) updated.removeInstruction(index)
    }
    check(updated.tryBlocks.none { it.codeUnitCount <= 0 })
    check(updated.instructions.none { instruction ->
        when (val ref = instruction.getReference<Reference>()) {
            is TypeReference -> ref.type in removedTypes
            is MethodReference -> ref.definingClass in removedTypes
            is FieldReference -> ref.definingClass in removedTypes || ref.type in removedTypes
            is StringReference -> targets.any { ref.string.startsWith("Error registering plugin $it,") }
            else -> false
        }
    }) { "Removed plugin still referenced in registerWith" }
    registrant.replaceBody(method, updated)
}
