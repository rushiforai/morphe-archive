import app.template.patches.opera.analytics.rewriteTrackerAddress

fun main() {
    val target = "doubleclick.net"
    fun rewrite(s: String) = rewriteTrackerAddress(s, target)
    check(rewrite("https://googleads.g.doubleclick.net:443/a?x=1#y") == "https://measurement.invalid:443/a?x=1#y")
    check(rewrite("doubleclick.net") == "measurement.invalid")
    check(rewrite("//a.doubleclick.net/") == "//measurement.invalid/")
    check(rewrite("https://doubleclick.net./") == "https://measurement.invalid/")
    check(rewriteTrackerAddress("https://a.tiktokpangle-b.us/x", "tiktokpangle") == "https://measurement.invalid/x")
    check(rewriteTrackerAddress("a.i18n-pglstatp.com", "pglstatp") == "measurement.invalid")
    for (s in listOf(
        ".doubleclick.net", "=; Max-Age=-1; path=/; domain=.doubleclick.net",
        "https://example.org/a?dest=doubleclick.net", "https://otherdoubleclick.net",
        "https://doubleclick.net.example.org", "https://doubleclick.net@example.org/",
        "https://measurement.invalid/", "https://firebasestorage.googleapis.com"
    )) check(rewrite(s) == s) { s }
    val ads = "mobileads.google.com"
    check(rewriteTrackerAddress(ads, ads) == "measurement.invalid")
    check(rewriteTrackerAddress("https://mobileads.google.com/path", ads) == "https://measurement.invalid/path")
    for (s in listOf("https://accounts.google.com", "https://mobileads.google.com.example.org",
        "https://example.org/?url=mobileads.google.com", "window.open('https://mobileads.google.com')"))
        check(rewriteTrackerAddress(s, ads) == s)
    println("PASS endpoint and preservation checks")
}
