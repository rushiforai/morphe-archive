package cv.nguoiquanli.nqlpatches.patches.tuya

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Constants.COMPATIBILITY_TUYA_SMART
import org.w3c.dom.Document
import org.w3c.dom.Element

private fun Document.strings(): Map<String, Element> {
    val entries = getElementsByTagName("string")
    return (0 until entries.length).map { entries.item(it) as Element }.associateBy { it.getAttribute("name") }
}

private val formatToken = Regex("""%(?:\d+[$])?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z%]""")
private fun tokens(text: String) = formatToken.findAll(text).map { it.value }.toList()

// The app can supply its own language list independently of Android locales.
// Preserve all regions and ordering. Ignore an unknown format on future builds.
private fun includeVietnamese(entry: Element?) {
    if (entry == null) return
    val text = entry.textContent
    if (!Regex("""mult_language\s*:\s*\[""").containsMatchIn(text) ||
        !Regex("""code\s*:\s*en\s*,""").containsMatchIn(text) ||
        Regex("""code\s*:\s*vi\b""").containsMatchIn(text)) return
    val end = Regex("""}\s*]\s*}\s*$""").find(text) ?: return
    val at = end.range.first + 1
    entry.textContent = text.substring(0, at) +
        ", { type: Tiếng Việt, code: vi, region: auto }" + text.substring(at)
}

val tuyaLanguagesPatch = patch(
    name = "Add extra languages",
    description = "Adds missing Vietnamese interface translations while preserving existing Tuya translations.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUYA_SMART)
    category("Interface")
    val vi = booleanOption(key = "vi", title = "Tiếng Việt", default = true, description = "Vietnamese")

    extendWith("extensions/extension.mpe")
    execute {
        if (vi.value != true) return@execute
        hookDeviceSettings("translate")
        val dst = "res/values-vi/strings.xml"
        val target = resourceFile(dst)
        if (!target.exists()) {
            target.parentFile.mkdirs()
            target.writeText("<resources/>")
        }
        val translations = object {}.javaClass.getResourceAsStream("/tuya/strings-vi.xml")
            ?: throw PatchException("Missing Tuya Vietnamese resources")
        translations.use { stream ->
            document(stream).use { source ->
                document("res/values/strings.xml").use { base ->
                    val defaults = base.strings()
                    includeVietnamese(defaults["multi_language_switching_android"])
                    document(dst).use { localized ->
                        val existing = localized.strings()
                        val deviceLabels = mapOf(
                            "check_firmware_update" to "Cập nhật phần mềm",
                            "check_update" to "Cập nhật phần mềm",
                            "firmware_info" to "Cập nhật phần mềm",
                            "ipc_firmware_check_update_txt" to "Cập nhật phần mềm",
                            "firmware_no_update_title" to "Đã cập nhật",
                            "thing_device_detail_display_remote_control" to "Hiển thị điều khiển từ xa",
                            "thing_device_detail_evaluation_device_title" to "Đánh giá thiết bị",
                            "thing_device_detail_evaluation_entry_title" to "Đánh giá thiết bị",
                            "thing_device_detail_open" to "Bật",
                            "thing_device_detail_close" to "Tắt",
                            "thing_net_pool_device_net_name" to "Mạng thiết bị",
                            "thing_net_pool_set_device_net" to "Mạng thiết bị",
                            "ipc_settings_device_wf_title" to "Mạng thiết bị",
                            "panel_accessories_manager" to "Quản lý phụ kiện",
                            "all_light_on" to "Bật tất cả",
                            "all_light_off" to "Tắt tất cả",
                        )
                        for ((key, replacement) in deviceLabels) {
                            if (key !in defaults || tokens(defaults.getValue(key).textContent).isNotEmpty()) continue
                            val label = existing[key] ?: localized.createElement("string").also {
                                it.setAttribute("name", key)
                                localized.documentElement.appendChild(it)
                            }
                            label.textContent = replacement
                        }
                        for ((key, value) in source.strings()) {
                            if (key in deviceLabels) continue
                            val original = defaults[key] ?: continue
                            if (original.getAttribute("translatable") == "false" ||
                                original.getElementsByTagName("*").length != 0 ||
                                original.textContent == key) continue
                            val args = tokens(original.textContent)
                            val translated = when {
                                args == tokens(value.textContent) -> value.textContent
                                // Older Home Security builds insert the notification channel at runtime.
                                key == "hs_set_email_address_desc" && args == listOf("%s") ->
                                    "Vui lòng điền thông tin cá nhân trước khi bật thông báo %s."
                                else -> continue
                            }
                            val old = existing[key]
                            if (old != null && old.textContent.isNotBlank() &&
                                old.textContent != original.textContent) continue
                            val node = localized.importNode(value, true) as Element
                            node.textContent = translated
                            if (original.hasAttribute("formatted")) {
                                node.setAttribute("formatted", original.getAttribute("formatted"))
                            }
                            if (old == null) localized.documentElement.appendChild(node)
                            else old.parentNode.replaceChild(node, old)
                        }
                    }
                }
            }
        }
    }
}
