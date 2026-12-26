package app.yihome.patches

import app.morphe.patcher.patch.*
import org.w3c.dom.Element

private const val MS_NS = "http://schemas.android.com/apk/res/android"
private const val MS_ACTIVITY = "Lcom/ants360/yicamera/account/activity/AppSettingActivity;"
private const val MS_HEADER = "yi_home_patch_morphe_settings_header"
private const val MS_GROUP = "yi_home_patch_morphe_settings_group"
private const val MS_LABEL = "com.xiaoyi.base.view.LabelLayout"

internal const val MORPHE_SETTINGS_SHOW = "yiPatchShowMorpheSettings"

internal data class MorpheSettingRow(
    val tag: String,
    val title: String,
    val templateId: String = "llOptOutSplash",
)

// Explicit display order, independent of patch selection / execution order.
private val msOrder = listOf(
    "yi_home_patch_dark_mode",
    "yi_home_patch_pip",
    "yi_home_patch_stream_info",
    "yi_home_patch_video_quality",
    "yi_home_patch_default_quality",
    "yi_home_patch_sd_autoplay",
    "yi_home_patch_sd_seeking",
)
private val msStockIds = listOf("llClearCache", "llNetWork", "llDecode", "llOptOutSplash", "llChatBot")

private fun Element.msChildren(): List<Element> =
    (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
private fun Element.msId() = getAttributeNS(MS_NS, "id").substringAfterLast('/')
private fun Element.msTag() = getAttributeNS(MS_NS, "tag")
private fun Element.msAttr(name: String, value: String) = setAttributeNS(MS_NS, "android:$name", value)

private fun Element.msStockGroup(): Boolean =
    tagName == "LinearLayout" &&
        msChildren().map { it.msId() } == msStockIds &&
        msChildren().all { it.tagName == MS_LABEL }

// Only installed setting-producing patches call this helper. The first call
// creates the section; subsequent calls reuse it. Keep the original root,
// IDs, rows, header and debug controls, and reuse its ScrollView so all rows
// remain reachable on short screens, in landscape and at large font sizes.
internal fun addMorpheSettingsRows(vararg settings: MorpheSettingRow) {
    document("res/layout/activity_app_settings.xml").use { doc ->
        val root = doc.documentElement
        val groups = root.getElementsByTagName("LinearLayout").let { nodes ->
            (0 until nodes.length).map { nodes.item(it) as Element }
        }
        val stock = groups.singleOrNull { it.msStockGroup() }
            ?: throw PatchException("[YI Morphe settings] Native settings group missing or changed")
        val existing = groups.filter { it.msTag() == MS_GROUP }
        val group = when (existing.size) {
            0 -> {
                val children = root.msChildren()
                if (root.tagName != "LinearLayout" || children.size != 4 ||
                    children[0].tagName != "TextView" || children[0].msId() != "section_tit" ||
                    !children[1].isSameNode(stock) || children[2].tagName != "TextView" ||
                    children[2].msId() != "section_debug" || children[3].tagName != "ScrollView")
                    throw PatchException("[YI Morphe settings] Unexpected native section structure")
                val title = children[0]
                val debugTitle = children[2]
                val scroll = children[3]
                val debugGroup = scroll.msChildren().singleOrNull()
                    ?.takeIf { it.tagName == "LinearLayout" }
                    ?: throw PatchException("[YI Morphe settings] Native debug content missing")

                // Copy only the section presentation, not any original IDs or controls.
                val header = (title.cloneNode(true) as Element).apply {
                    removeAttributeNS(MS_NS, "id")
                    msAttr("text", "Morphe Settings")
                    msAttr("tag", MS_HEADER)
                    msAttr("visibility", "gone")
                }
                val morphe = (stock.cloneNode(false) as Element).apply {
                    removeAttributeNS(MS_NS, "id")
                    msAttr("tag", MS_GROUP)
                    msAttr("visibility", "gone")
                }
                val content = doc.createElement("LinearLayout").apply {
                    msAttr("orientation", "vertical")
                    msAttr("layout_width", "match_parent")
                    msAttr("layout_height", "wrap_content")
                }

                // Reparent existing nodes (never copy stock views). The original
                // debug-only ScrollView becomes the single scrolling settings body.
                scroll.removeChild(debugGroup)
                scroll.appendChild(content)
                content.appendChild(title)
                content.appendChild(stock)
                content.appendChild(header)
                content.appendChild(morphe)
                content.appendChild(debugTitle)
                content.appendChild(debugGroup)
                morphe
            }
            1 -> existing.single()
            else -> throw PatchException("[YI Morphe settings] Duplicate section")
        }

        for (setting in settings) {
            val position = msOrder.indexOf(setting.tag)
            if (position < 0 || group.msChildren().any { it.msTag() == setting.tag })
                throw PatchException("[YI Morphe settings] Unknown or duplicate row: ${setting.tag}")
            val template = stock.msChildren().singleOrNull { it.msId() == setting.templateId }
                ?: throw PatchException("[YI Morphe settings] Missing native row template")
            val row = (template.cloneNode(true) as Element).apply {
                removeAttributeNS(MS_NS, "id")
                val label = (0 until attributes.length).map { attributes.item(it) }
                    .singleOrNull { it.nodeName.substringAfter(':') == "layout_title" }
                    ?: throw PatchException("[YI Morphe settings] Native row label missing")
                label.nodeValue = setting.title
                msAttr("tag", setting.tag)
                msAttr("visibility", "gone")
            }
            val anchor = group.msChildren().firstOrNull {
                val index = msOrder.indexOf(it.msTag())
                if (index < 0) throw PatchException("[YI Morphe settings] Unexpected row")
                index > position
            }
            group.insertBefore(row, anchor)
        }
    }

    // No additional onCreate hook: each existing init reveals the section
    // only AFTER it has successfully made one of its own rows visible.
    // Thus unsupported Android versions or failed/absent settings never
    // leave a visible empty header. Tags and preference keys stay unchanged.
    val owner = mutableClassDefBy(MS_ACTIVITY)
    if (owner.methods.none { it.name == MORPHE_SETTINGS_SHOW }) {
        owner.methods.add(renderingMethod(MS_ACTIVITY, MORPHE_SETTINGS_SHOW, emptyList(), "V", 4, 1, """
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v0
            const-string/jumbo v1, "$MS_HEADER"
            invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :done
            const-string/jumbo v2, "$MS_GROUP"
            invoke-virtual {v0, v2}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
            move-result-object v2
            if-eqz v2, :done
            const/4 v0, 0x0
            invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V
            invoke-virtual {v2, v0}, Landroid/view/View;->setVisibility(I)V
            :done
            nop
        """))
    }
}
