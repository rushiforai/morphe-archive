package app.saketh.patches.webnovel.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ICONS = "Lapp/saketh/extension/theme/ThemeIcons;"
private const val CONTEXT = "Landroid/content/Context;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val RESOURCES = "Landroid/content/res/Resources;"
private const val RESOURCES_THEME = "Landroid/content/res/Resources\$Theme;"

// Match exact action vectors. In particular, do not map logos, payment icons, badges, or state selectors.
private data class Action(val path: String, val names: List<String>, val fill: Boolean, val catppuccin: String?)
private fun action(path: String, vararg names: String, fill: Boolean = false, catppuccin: String? = null) =
    Action(path, names.toList(), fill, catppuccin)
private val actions = listOf(
    action("M16 16l4.8 4.8M18 10.5a7.5 7.5 0 1 1-15 0 7.5 7.5 0 1 1 15 0z",
        "s_c_search", "s_c_search_fill", "ic_menu_search", "ic_menu_search_night",
        catppuccin = "M17 17l4 4M5 8V4l4 2c2-1 4-1 6 0l4-2v4c4 7-1 11-7 11S1 15 5 8z"),
    action("M4 12a1.5 1.5 0 1 0 3 0 1.5 1.5 0 1 0-3 0zM10.5 12a1.5 1.5 0 1 0 3 0 1.5 1.5 0 1 0-3 0zM17 12a1.5 1.5 0 1 0 3 0 1.5 1.5 0 1 0-3 0z", "s_c_more", "s_c_more_horiz", fill = true),
    action("M10.5 5.5a1.5 1.5 0 1 0 3 0 1.5 1.5 0 1 0-3 0zM10.5 12a1.5 1.5 0 1 0 3 0 1.5 1.5 0 1 0-3 0zM10.5 18.5a1.5 1.5 0 1 0 3 0 1.5 1.5 0 1 0-3 0z", "s_c_more_vert", fill = true),
    action("M6 6l12 12M18 6 6 18", "s_c_x", "ic_library_close", "ic_library_close_night"),
    action("M20 12H4m7-7-7 7 7 7", "s_c_arrow_left", "ic_arrow_back_black_24"),
    action("M15 5l-7 7 7 7", "s_c_chevron_left"),
    action("M9 5l7 7-7 7", "s_c_chevron_right", "s_c_chevron_right_night", "ic_chevron_right"),
    action("M6 9l6 6 6-6", "s_c_chevron_down", "ic_chevron_down"),
    action("M6 15l6-6 6 6", "s_c_chevron_up"),
    action("M4 9h16v11H4zM3 9h18V6H3zM12 6v14m0-14C8 6 6 5 6 3.5 6 1 10 2 12 6c2-4 6-5 6-2.5C18 5 16 6 12 6z", "s_c_gift", "s_c_gift_outlined"),
    action("M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0ZM3 12h18m-9-9c5 5 5 13 0 18-5-5-5-13 0-18z", "s_c_global"),
    action("M4 6h16M4 12h16M4 18h16M8 4v4m8 2v4m-6 2v4", "s_c_setting"),
    action("M4 4h16v16H4zM8 7v4m8-1v4m-6 1v3", "s_c_setting_fill"),
    action("M20 15.4A8 8 0 0 1 8.6 4 8.5 8.5 0 1 0 20 15.4z", "s_c_moon", "ic_menu_dark"),
    action("M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0zM12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.5 1.5m11 11L19 19M19 5l-1.5 1.5m-11 11L5 19", "s_c_sun"),
    action("M17 12a5 5 0 1 1-10 0 5 5 0 1 1 10 0zM11 2h2v3h-2zM11 19h2v3h-2zM2 11h3v2H2zM19 11h3v2h-3zM4 5.5 5.5 4l2 2L6 7.5zm12.5 12 1.5-1.5 2 2-1.5 1.5zM16.5 6l2-2L20 5.5l-2 2zM4 18.5l2-2L7.5 18l-2 2z", "s_c_sun_fill", fill = true),
    action("M20 15.4A8 8 0 0 1 8.6 4 8.5 8.5 0 1 0 20 15.4zM17 3l1 2.5L20.5 7 18 8l-1 2.5L16 8l-2.5-1L16 5.5z", "s_c_moon_fill", fill = true),
    action("M7 5h10v15l-5-3.5-5 3.5z", "s_c_bookmark",
        catppuccin = "M7 7q0-2 2-2h6q2 0 2 2v12q0 1-1 .4l-4-2.9-4 2.9q-1 .6-1-.4z"),
    action("M6 4h12v17l-6-4-6 4z", "s_c_bookmark_fill", fill = true),
    action("M5 4h10v15l-5-3-5 3zM16 8h6m-3-3v6", "ic_menu_mark_add"),
    action("M5 4h10v15l-5-3-5 3zM17 8h5", "ic_menu_mark_remove", "s_c_unbookmarked"),
    action("M12 3v12m-5-5 5 5 5-5M4 17v3h16v-3", "s_c_download", "ic_download", "ic_download_night", "ic_menu_download"),
    action("M12 16V3m-5 5 5-5 5 5M5 14v6h14v-6", "s_c_share", "s_c_share_outlined", "ic_menu_share", "ic_menu_share_night"),
    action("M5 5h14a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2h-8l-5 4v-4H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2zM8 10h8m-8 3h5", "s_c_comment", "s_c_comment_outlined", "s_c_chapter_comment", "ic_comment", "ic_menu_comments"),
    action("M8 5h12M8 12h12M8 19h12M3 5h1.5M3 12h1.5M3 19h1.5", "s_c_menu", "ic_menu_content"),
    action("M4 9h4l5-4v14l-5-4H4zM16 9a4 4 0 0 1 0 6m2-9a8 8 0 0 1 0 12", "s_c_audio", "ic_menu_tts"),
    action("M5 4h13v16H5zm3 4h7m-7 4h7m-7 4h4", "ic_menu_aboutbook"),
    action("M5 5v5h5M5 10a8 8 0 1 1 0 6m7-9v5l4 2", "s_c_history", "ic_library_icon_history_on_menu_night"),
    action("M3 6h11M8 3v3m4 0c-1 4-4 7-8 9m2-7c1 3 3 5 6 6m1 7 4-10 4 10m-6.5-3h5", "s_c_translate"),
    action("M5 6h14v12H5zM5 7l7 5 7-5", "s_c_mail", "s_c_inbox"),
    action("M7 4 3 8l3 4 2-1v9h8v-9l2 1 3-4-4-4c-1 3-9 3-10 0z", "s_c_clothes"),
    action("M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0zM9 9a3 3 0 1 1 5 2c-1.5 1-2 2-2 3m-.75 3h1.5", "s_c_help", "s_c_help_outlined"),
    action("M12 20 5 13c-6-5 1-12 7-6 6-6 13 1 7 6z", "s_c_heart"),
    action("M4 7h16M7 7l1 13h8l1-13m-7 0V4h4v3m-4 3v7m4-7v7", "s_c_delete"),
    action("M4 20l1-5L16 4l4 4L9 19zm10-14 4 4", "s_c_edit", "s_c_pen"),
    action("M4 4h16v16H4zM7 16l4-5 3 3 2-2 4 4M7.25 8h1.5", "s_c_image"),
    action("M4 6h16v12H4zM8.5 9.5h-2v5h2V12h-1m4-2.5v5m3-5v5m0-5h3m-3 2h2", "s_c_gif"),
    action("M5 8h14M5 16h14M9 5v6m6 2v6", "s_c_progress"),
    action("M4 6h16v4H4zm0 8h16v4H4z", "s_c_progress_fill", fill = true),
    action("M12 20V4m-7 7 7-7 7 7", "s_c_arrow_up"),
    action("M4 4h6v6H4zm10 0h6v6h-6zM4 14h6v6H4zm10 0h6v6h-6z", "s_c_layout_grid"),
    action("M4 5h16v3H4zm0 6h16v3H4zm0 6h16v3H4z", "s_c_layout_list"),
    action("M5 20V4m0 1c5-5 9 4 14 0v9c-5 4-9-5-14 0", "s_c_flag"),
    action("M4 19l5-14 5 14M6 14h6", "s_c_font"),
    action("M3 19l5-14 5 14M5 14h6m5-3h5m-2.5-2.5v5", "s_c_font_size_up"),
    action("M3 19l5-14 5 14M5 14h6m5-3h5", "s_c_font_size_down"),
    action("M5 5h9M5 10h7M5 15h6M16 10l5 4-5 4z", "s_c_autoscrolling"),
    action("M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0z", "s_c_brighterness_low"),
    action("M17 12a5 5 0 1 1-10 0 5 5 0 1 1 10 0zM12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.5 1.5m11 11L19 19M19 5l-1.5 1.5m-11 11L5 19", "s_c_brighterness_high"),
    action("M3 5h5q2 0 4 2 2-2 4-2h5v13h-5q-2 0-4 2-2-2-4-2H3zM12 7v13", "s_c_read_page"),
    action("M3 5h4q2 0 4 2v13q-2-2-4-2H3zm18 0h-4q-2 0-4 2v13q2-2 4-2h4z", "s_c_read_page_fill", fill = true),
    action("M6 4h12v16H6zM10 8h4m-4 4h4m-4 4h4", "s_c_read_scroll"),
    action("M5 3h14v18H5zm3 5v2h8V8zm0 4v2h8v-2zm0 4v2h5v-2z", "s_c_read_scroll_fill", fill = true),
    action("M4 6l6 6-6 6m8-12 6 6-6 6", "s_c_fast"),
    action("M8 6l6 6-6 6", "s_c_slow"),
    action("M5 5h14v14H5z", "s_c_checkbox"),
    action("M5 5h14v14H5zm3 7 3 3 5-6", "s_c_checkbox_checked"),
    action("M5 12l5 5 9-10", "s_c_chackmark", "s_c_checkmark"),
    action("M4 12h16m-8-8v16", "s_c_plus"),
    action("M4 7h8M4 12h6m-6 5h14m-5-5 1-4 4-4 3 3-4 4z", "s_c_correction"),
    action("M5 5h10v14H5zM8 9h4m-4 4h2m5-3h4v6h-4", "s_c_side_story"),
    action("M3 5h5q2 0 4 2 2-2 4-2h5v9m-9-7v13q-2-2-4-2H3zM15 18l2 2 4-4", "s_c_pickbook"),
    action("M4 7l4 3 4-5 4 5 4-3-2 10H6zm3 13h10", "s_c_privilege"),
    action("M5 5l2-2 2 2 3-2 3 2 2-2 2 2v15l-2 1-2-1-3 1-3-1-2 1-2-1zM8 9h8m-8 4h8m-8 4h5", "s_c_shop"),
    action("M4 7h16v3c-3 0-3 4 0 4v3H4v-3c3 0 3-4 0-4zm9 3h1m-1 4h1", "s_c_redeem"),
    action("M4 4h13v10h-7l-5 4v-4H4zm7 12v3h4l5 2v-2h1V9h-2", "s_c_forum"),
    action("M4 13V11a8 8 0 0 1 16 0v6q0 3-3 3h-5M4 12h4v6H4zm12 0h4v6h-4z", "s_c_service"),
)

private data class Pack(val id: String, val cap: String, val join: String, val width: Double, val inset: Double)
private val packs = listOf(
    Pack("parchment", "square", "miter", 1.65, .0),
    Pack("midnight", "butt", "bevel", 2.15, .0),
    Pack("moss", "round", "round", 2.4, .5),
    Pack("catppuccin", "round", "round", 1.85, .0),
)

internal val communityIconsPatch = patch {
    dependsOn(themeHooksPatch)

    execute {
        val names = actions.flatMap { it.names }
        check(names.size == names.toSet().size) { "Duplicate community icon source" }
        resourceXml("res/values/arrays.xml").use { xml ->
            (listOf("stock") + packs.map { it.id }).forEach { pack ->
                xml.root.appendChild("array") {
                    setAttribute("name", "saketh_icons_$pack")
                    names.forEach { name ->
                        val drawable = if (pack == "stock") name else "saketh_icon_${pack}_$name"
                        appendChild("item") { text = "@drawable/$drawable" }
                    }
                }
            }
        }
        for (action in actions) for (name in action.names) {
            resourceXml("res/drawable/$name.xml").use { xml ->
                val vector = xml.root
                check(vector.tag == "vector" && vector.children.all { it.tag == "path" }) { "Expected a simple action vector: $name" }
                val color = checkNotNull(vector.children.map { it.attribute("android:fillColor") }.distinct().single())
                val alpha = vector.children.map { it.attribute("android:fillAlpha") }.distinct().single()
                val attributes = listOf("width", "height", "tint", "tintMode", "alpha", "autoMirrored")
                    .mapNotNull { key -> vector.attribute("android:$key")?.let { "android:$key=\"$it\"" } }.joinToString(" ")
                for (pack in packs) {
                    val path = if (pack.id == "catppuccin") action.catppuccin ?: action.path else action.path
                    val paint = if (action.fill) "android:fillColor=\"$color\"" else
                        "android:strokeColor=\"$color\" android:strokeWidth=\"${pack.width}\" android:strokeLineCap=\"${pack.cap}\" android:strokeLineJoin=\"${pack.join}\""
                    val opacity = if (alpha == null) "" else "android:${if (action.fill) "fill" else "stroke"}Alpha=\"$alpha\""
                    resourceFile("res/drawable/saketh_icon_${pack.id}_$name.xml", copy = false).writeText("""
                        <vector xmlns:android="http://schemas.android.com/apk/res/android" $attributes android:viewportWidth="24" android:viewportHeight="24">
                            <group android:pivotX="12" android:pivotY="12" android:scaleX="${1 - pack.inset / 12}" android:scaleY="${1 - pack.inset / 12}">
                                <path android:pathData="$path" $paint $opacity />
                            </group>
                        </vector>
                    """.trimIndent())
                }
            }
        }

        // Route Profile's framework ImageViews through the same skin fallback as its other icons.
        resourceXml("res/layout/qd_usercenter_header_viewholder.xml").use { xml ->
            val actionIds = setOf("iconInbox", "iconPrivilege", "iconHistory", "iconForum", "iconHelp")
            val panels = xml.root.children.single { it.attribute("android:id") == "@id/user_info_layout" }.children
            val images = panels.flatMap { it.children }.flatMap { it.children }.filter {
                it.attribute("android:id")?.removePrefix("@id/") in actionIds
            }
            check(images.size == actionIds.size && images.all { it.tag == "ImageView" }) { "Missing plain Profile action icons" }
            images.forEach { it.tag = "skin.support.widget.SkinCompatImageView" }
        }

        // Compat resource IDs are selected before the drawable cache lookup.
        listOf("Lk/a;" to "b", "Landroidx/core/content/a;" to "getDrawable").forEach { (owner, name) ->
            mutableClassDefBy(owner).methods.single {
                it.name == name && it.parameterTypes == listOf(CONTEXT, "I") && it.returnType == DRAWABLE
            }.addInstructions(0, """
                invoke-static/range { p0 .. p1 }, $ICONS->resource(${CONTEXT}I)I
                move-result p1
            """)
        }

        // android:src is inflated by the framework before AppCompat attaches XML tint.
        val imageHelper = mutableClassDefBy("Landroidx/appcompat/widget/i;")
        val image = imageHelper.fields.single { it.type == "Landroid/widget/ImageView;" }
        imageHelper.methods.single { it.name == "g" && it.parameterTypes == listOf("Landroid/util/AttributeSet;", "I") }
            .addInstructions(0, """
                iget-object v0, p0, $image
                invoke-static { v0, p1 }, $ICONS->xmlSource(Landroid/widget/ImageView;Landroid/util/AttributeSet;)V
            """)

        // Remap stock day and night lookups after the skin resolver checks for downloaded artwork.
        listOf(
            Triple("Lskin/support/content/res/SkinCompatResources;", "getSkinDrawable", 1),
            Triple("Lnu/a;", "getDrawable", 4),
        ).forEach { (owner, name, expected) ->
            mutableClassDefBy(owner).methods.single { it.name == name }.apply {
                val stock = implementation!!.instructions.withIndex().filter {
                    val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
                    (ref?.definingClass == RESOURCES && ref.name == "getDrawable" && ref.parameterTypes.size == 2) ||
                        (ref?.definingClass == "Lf2/h;" && ref.name == "f" && ref.returnType == DRAWABLE)
                }
                check(stock.size == expected) { "Expected $expected stock drawable loads in $owner" }
                stock.forEach { (index, instruction) ->
                    val call = instruction as FiveRegisterInstruction
                    replaceInstruction(index, "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, " +
                        "$ICONS->stockDrawable(${RESOURCES}I$RESOURCES_THEME)$DRAWABLE")
                }
            }
        }

        // These reader controls obtain bookmark icons directly from Context.
        mutableClassDefBy("Lcom/qidian/Int/reader/read/menu/WReaderMenuMoreBaseView;").methods.forEach { method ->
            method.implementation?.instructions?.forEachIndexed { index, instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.definingClass == CONTEXT && ref.name == "getDrawable" && ref.parameterTypes == listOf("I")) {
                    val call = instruction as FiveRegisterInstruction
                    method.replaceInstruction(index, "invoke-static { v${call.registerC}, v${call.registerD} }, $ICONS->drawable(${CONTEXT}I)$DRAWABLE")
                }
            }
        }

        // More rows load both custom drawable attributes directly from TypedArray.
        mutableClassDefBy("Lcom/qidian/Int/reader/read/menu/WLineIconView;").methods.single {
            it.name == "b" && it.parameterTypes == listOf(CONTEXT, "Landroid/util/AttributeSet;", "I")
        }.apply {
            val loads = implementation!!.instructions.withIndex().filter {
                val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/content/res/TypedArray;" && ref.name == "getDrawable"
            }
            check(loads.size == 2) { "Expected both reader row icons" }
            loads.forEach { (index, instruction) ->
                val call = instruction as FiveRegisterInstruction
                replaceInstruction(index, "invoke-static { v${call.registerC}, v${call.registerD}, p0 }, " +
                    "$ICONS->readerRowDrawable(Landroid/content/res/TypedArray;ILandroid/view/View;)$DRAWABLE")
            }
        }
    }
}
