// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.premium

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// The tutorial and both lists render the same description.
internal val muteNoticePatch = resourcePatch {
    execute {
        val notices = mapOf(
            "values" to "New tag and artist mutes stay on this device and do not sync. Unmuting a cloud entry affects all devices.",
            "values-zh-rCN" to "新增的屏蔽标签和作者只保存在本机，不会同步到其他设备。取消云端屏蔽会在所有设备上生效。",
            "values-zh-rTW" to "新增的靜音標籤和創作者只會儲存在本機，不會同步到其他裝置。解除雲端靜音會在所有裝置上生效。",
            "values-ja" to "新しくミュートしたタグとユーザーはこの端末にのみ保存され、同期されません。クラウドのミュートを解除すると、すべての端末に反映されます。",
            "values-ko" to "새로 뮤트한 태그와 크리에이터는 이 기기에만 저장되며 동기화되지 않습니다. 클라우드에 저장된 뮤트를 해제하면 모든 기기에 반영됩니다.",
            "values-ms" to "Tag dan artis yang baru dibisukan hanya disimpan pada peranti ini dan tidak disegerakkan. Membatalkan tetapan bisu dalam awan akan berkuat kuasa pada semua peranti.",
            "values-th" to "แท็กและผู้สร้างสรรค์ที่ปิดเสียงใหม่จะบันทึกไว้ในอุปกรณ์นี้เท่านั้นและจะไม่ซิงค์ การยกเลิกการปิดเสียงที่บันทึกไว้บนคลาวด์จะมีผลกับทุกอุปกรณ์"
        )
        for ((folder, notice) in notices) {
            val path = "res/$folder/strings.xml"
            if (folder != "values" && !get(path).exists()) continue
            document(path).use { doc ->
                val strings = doc.getElementsByTagName("string")
                for (i in 0 until strings.length) {
                    val entry = strings.item(i) as Element
                    if (entry.getAttribute("name") == "feature_mute_setting_description") {
                        entry.textContent = notice
                        break
                    }
                }
            }
        }
    }
}
