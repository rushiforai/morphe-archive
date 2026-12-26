package io.github.ayushtnm.microg.core

import java.util.Collections

/** An immutable list of distinct values. A duplicate fails construction. */
internal fun frozenList(vararg values: String): List<String> {
    val distinct = LinkedHashSet<String>()
    values.forEach { require(distinct.add(it)) { "Duplicate source key" } }
    return Collections.unmodifiableList(values.toList())
}

/** An immutable set of distinct values, in the given order. A duplicate fails construction. */
internal fun frozenSet(vararg values: String): Set<String> = Collections.unmodifiableSet(LinkedHashSet(frozenList(*values)))

/** An immutable map in the given order. A duplicate source key fails construction. */
internal fun frozenMap(pairs: Iterable<Pair<String, String>>): Map<String, String> {
    val map = LinkedHashMap<String, String>()
    pairs.forEach { (source, target) -> require(map.put(source, target) == null) { "Duplicate source key" } }
    return Collections.unmodifiableMap(map)
}

/** An immutable list of distinct rows. A duplicate fails construction. */
internal fun <T> frozenRows(vararg values: T): List<T> {
    val distinct = HashSet<T>()
    values.forEach { require(distinct.add(it)) { "Duplicate row" } }
    return Collections.unmodifiableList(values.toList())
}

/** An immutable map of counts in the given order. A duplicate key fails construction. */
internal fun frozenCounts(vararg pairs: Pair<String, Int>): Map<String, Int> {
    val map = LinkedHashMap<String, Int>()
    pairs.forEach { (key, count) -> require(map.put(key, count) == null) { "Duplicate key" } }
    return Collections.unmodifiableMap(map)
}

/** An immutable copy of this list. */
internal fun <T> List<T>.frozen(): List<T> = Collections.unmodifiableList(ArrayList(this))
