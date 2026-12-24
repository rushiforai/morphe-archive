/*
 * Copyright 2025 Morphe (https://github.com/MorpheApp/morphe-patches)
 * Hard forked from ReVanced (https://gitlab.com/ReVanced/revanced-patches).
 * Licensed under GNU GPLv3 with Additional Terms under Section 7 (see NOTICE).
 * Section 7b attribution satisfied by retaining this comment block.
 */
package app.morphe.patches.shared.misc.mapping

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

enum class ResourceType(val value: String) {
    ANIM("anim"), ANIMATOR("animator"), ARRAY("array"), ATTR("attr"), BOOL("bool"), COLOR("color"),
    DIMEN("dimen"), DRAWABLE("drawable"), FONT("font"), FRACTION("fraction"), ID("id"),
    INTEGER("integer"), INTERPOLATOR("interpolator"), LAYOUT("layout"), MENU("menu"), MIPMAP("mipmap"),
    NAVIGATION("navigation"), PLURALS("plurals"), RAW("raw"), STRING("string"), STYLE("style"),
    STYLEABLE("styleable"), TRANSITION("transition"), VALUES("values"), XML("xml");

    companion object {
        private val VALUE_MAP = entries.associateBy { it.value }
        fun fromValue(value: String) = VALUE_MAP[value] ?: throw IllegalArgumentException("Unknown resource type: $value")
    }
}

data class ResourceElement(val type: ResourceType, val name: String, val id: Long)

private lateinit var resourceMappings: MutableMap<String, ResourceElement>

fun getResourceId(type: ResourceType, name: String) = resourceMappings["${type.value}:$name"]?.id
    ?: throw PatchException("Could not find resource type: $type name: $name")

fun hasResourceId(type: ResourceType, name: String) = resourceMappings["${type.value}:$name"] != null

val resourceMappingPatch = resourcePatch {
    execute {
        document(get("res/values/public.xml").inputStream()).use { doc ->
            val resources = doc.documentElement.childNodes
            val len = resources.length
            resourceMappings = HashMap(2 * len)
            for (i in 0 until len) {
                val node = resources.item(i) as? Element ?: continue
                if (node.nodeName != "public") continue
                val name = node.getAttribute("name")
                if (name.startsWith("APKTOOL")) continue
                val type = ResourceType.fromValue(node.getAttribute("type"))
                val id = node.getAttribute("id").substring(2).toLong(16)
                resourceMappings["${type.value}:$name"] = ResourceElement(type, name, id)
            }
        }
    }
}
