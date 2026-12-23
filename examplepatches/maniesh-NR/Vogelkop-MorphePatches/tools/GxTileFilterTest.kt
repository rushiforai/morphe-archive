package app.template.patches.opera.gx

fun main() {
    val organic = """{"title":"realUrl","url":"https://example.org/"}"""
    val title = """{"title":"test ?tag=operagx","url":"https://example.org/"}"""
    val fragment = """{"url":"https://example.org/#?tag=operagx"}"""
    val tagged = """{"url":"https://example.org/?language=en&tag=operagx-mob"}"""
    val redirect = """{"url":"https:\/\/operagx.gg\/offer"}"""
    val partner = """{"url":"https://example.org","realUrl":"https://other.example/"}"""
    val retained = "[$organic,$title,$fragment]"
    check(stripSponsoredEntries(retained) == null)
    check(stripSponsoredEntries("[$organic,$partner,$title,$redirect,$tagged,$fragment]") == (retained to 3))
    check(stripSponsoredEntries("[$partner]") == ("[]" to 1))
    check(runCatching { stripSponsoredEntries("[$partner,{}]") }.isFailure)
    check(runCatching { stripSponsoredEntries("[$partner,{]") }.isFailure)
    check(runCatching { stripSponsoredEntries("[$partner,null]") }.isFailure)
    check(stripSponsoredEntries("[  $organic , $partner ]") == ("[$organic]" to 1))
    println("PASS GX marker scope, escaped slashes, order, empty and malformed inputs")
}
