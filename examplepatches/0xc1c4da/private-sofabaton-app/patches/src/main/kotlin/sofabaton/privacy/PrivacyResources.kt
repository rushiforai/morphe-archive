package sofabaton.privacy

import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

internal fun privacyResources() {
    resourceXml("AndroidManifest.xml").use { stripComponents(it.root) }
    resourceXml("res/layout/x_fragment_personal_center.xml").use { xml ->
        val root = xml.root
        root.view("cv_wenjuan").also { it.view("iv_exitwenjuan") }.remove()
        for (action in listOf("tv_changjianwenti", "tv_diaoyan", "v_shouhoufankui")) {
            val row = root.view(action)
            val divider = row.parent?.children?.getOrNull(row.index - 1)
            check(divider?.attribute("android:background") == "@color/x_dividing_line" &&
                !divider.hasAttribute("android:id")) { "Privacy: missing divider before $action" }
            row.remove()
            divider.remove()
        }
    }
    layout("setup_zero") {
        val tip = view("tv_tip2")
        tip.setAttribute("android:text", "@string/customer_support_tip6")
        view("tv_tip3").transferMarginTo(tip)
    }
    layout("survey_completed0") {
        textView("survey_complete_msg0").remove()
        view("btn_exit").remove()
        view("tv_retake").remove()
    }
    layout("test_fail") {
        view("btn_learning")
        view("tv_contact").remove()
        textView("ceshishibai2").setAttribute("android:text",
            "@string/to_add_this_device_you_can_learn_commands_from_your_original_remote")
    }
    layout("troubleshooting") { view("tv_tip").remove() }
    layout("troubleshooting_ac") { view("tv_tip10").transferMarginTo(view("tv_tip6")) }
    layout("troubleshooting_device") { view("tv_tip10").transferMarginTo(textView("devicetroubleshooting_tip9")) }
    for (locale in listOf("", "-en-rUS", "-de", "-fr", "-ja-rJP", "-zh-rCN", "-zh-rTW")) {
        val path = "res/values$locale/strings.xml"
        resourceXml(path).use { xml ->
            val message = xml.root.children("string").filter { it.attribute("name") == "x_no_brand_to_as" }
                .unique("$path: x_no_brand_to_as")
            message.text = "@string/x_brand_not_found"
        }
    }
}

internal fun stripComponents(manifest: XmlElement) {
    val app = manifest.children("application").unique("manifest application")
    val pkg = "www.romateck.com.u1"
    fun child(tag: String, name: String) =
        app.children(tag).filter { it.attribute("android:name") == name }.unique("manifest $tag $name")

    check(app.attribute("android:name") == "$pkg.SofabatonApp") { "Privacy: unexpected application" }
    child("activity", "$pkg.WelcomeActivity").elements("category")
        .filter { it.attribute("android:name") == "android.intent.category.LAUNCHER" }.toList().unique("launcher")
    child("service", "$pkg.ble.BleService3")
    child("provider", "com.just.agentweb.AgentWebFileProvider")
    manifest.children("uses-permission").filter { it.attribute("android:name") == "android.permission.INTERNET" }
        .unique("INTERNET")
    val firebase = "com.google.firebase"
    val measurement = "com.google.android.gms.measurement.AppMeasurement"
    listOf(
        child("service", "$pkg.MyFirebaseMessagingService"),
        child("receiver", "$firebase.iid.FirebaseInstanceIdReceiver"),
        child("service", "$firebase.messaging.FirebaseMessagingService"),
        child("service", "$firebase.components.ComponentDiscoveryService"),
        child("receiver", "${measurement}Receiver"),
        child("service", "${measurement}Service"),
        child("service", "${measurement}JobService"),
        child("provider", "$firebase.provider.FirebaseInitProvider"),
        child("meta-data", "EASEMOB_APPKEY"),
        child("receiver", "$pkg.EasemobReceiver")
    ).forEach { it.remove() }
}

private fun layout(name: String, edit: XmlElement.() -> Unit) =
    resourceXml("res/layout/x_activity_$name.xml").use { it.root.edit() }

private fun XmlElement.view(name: String) = elements().filter {
    it.attribute("android:id") in listOf("@id/$name", "@+id/$name")
}.toList().unique("$tag: id/$name")

private fun XmlElement.textView(name: String) =
    elements("TextView").filter { it.attribute("android:text") == "@string/$name" }.toList().unique("$tag: $name")

private fun XmlElement.transferMarginTo(retained: XmlElement) {
    val key = "android:layout_marginBottom"
    retained.setAttribute(key, checkNotNull(attribute(key)) { "Privacy: missing $key on ${attribute("android:id")}" })
    remove()
}
