/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

// Finding patch targets through the patcher's indexes, so a search does not decode every class of the app.

/**
 * The methods with an instruction that matches [filter], each with its class. The patcher's reference index picks the
 * classes that use what the filter names, so only those are decoded instead of every class of the app.
 *
 * @param filter What one instruction of the method matches.
 * @param accept The other checks a method must pass.
 * @return The class and method of each match, unchanged.
 */
internal fun methodsWith(
    filter: InstructionFilter,
    accept: (Method, ClassDef) -> Boolean = { _, _ -> true },
): List<Pair<ClassDef, Method>> =
    Fingerprint(filters = listOf(filter), custom = accept).matchAllOrNull().orEmpty()
        .map { it.originalClassDef to it.originalMethod }

/** The types of the classes whose toString has a string that starts with [start], found through the string index. */
internal fun printingStart(start: String): List<String> =
    methodsWith(string(start, StringComparisonType.STARTS_WITH)) { method, _ -> method.name == "toString" }
        .map { it.first.type }.distinct()

/** The classes whose toString has the string [text], found through the patcher's string index. */
internal fun classesPrinting(text: String): List<ClassDef> =
    methodsWith(string(text, StringComparisonType.EQUALS)) { method, _ -> method.name == "toString" }
        .map { it.first }.distinct()
