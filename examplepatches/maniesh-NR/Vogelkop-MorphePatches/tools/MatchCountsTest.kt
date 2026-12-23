package app.template.patches.opera.ads

fun main() {
    val targets = listOf("a", "b", "c")
    check(invalidMatchCounts(targets, targets.associateWith { 1 }).isEmpty())
    check(invalidMatchCounts(targets, mapOf("a" to 2, "b" to 1)) == mapOf("a" to 2, "c" to 0))
    check(invalidMatchCounts(targets, emptyMap()).size == 3)
    check(invalidMatchCounts(targets, targets.associateWith { 2 }).size == 3)
    println("PASS exact, duplicate plus absent, missing and repeated matches")
}
