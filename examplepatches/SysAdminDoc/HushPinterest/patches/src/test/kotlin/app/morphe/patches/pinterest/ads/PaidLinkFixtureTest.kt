/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * Hide Paid link pins (#6) reads a pin's `affiliate_link` and its `story_pin_data`'s
 * `has_affiliate_products` by their JSON names. Each declared build has to still draw the Paid link
 * tag from exactly those: a method that reads the tag's text calls the affiliate link's getter, and
 * it or a helper it calls reads the story data and its affiliate products flag through their getters.
 * A renamed field, or a tag drawn from something else, fails here.
 */
@Category(FixtureTests::class)
class PaidLinkFixtureTest {
    private fun Field.json(): String? = annotations.flatMap { it.elements }.firstNotNullOfOrNull {
        if (it.name == "value") (it.value as? StringEncodedValue)?.value else null
    }

    private fun Method.references() = (implementation?.instructions ?: emptyList())
        .mapNotNull { (it as? ReferenceInstruction)?.reference }

    /** The no-argument methods [method] calls, as owner->name. */
    private fun Method.getterCalls() = references().filterIsInstance<MethodReference>()
        .filter { it.parameterTypes.isEmpty() }.map { "${it.definingClass}->${it.name}" }.toSet()

    @Test fun `each declared build draws the Paid link tag from the two fields Hide Paid link pins reads`() {
        for (build in Fixtures.declaredBuilds()) {
            // Each JSON name, to the getters returning a field serialized with it.
            val getters = PAID_LINK_FIELDS.associateWith { mutableSetOf<String>() }
            val labels = mutableListOf<Method>()
            FixtureDex.forEach(build) { dex ->
                for (model in dex.classes) {
                    val named = model.fields.mapNotNull { field ->
                        field.json()?.takeIf { it in PAID_LINK_FIELDS }?.let { "${model.type}->${field.name}" to (it to field.type) }
                    }.toMap()
                    for (method in model.methods) {
                        val references = method.references()
                        if (references.any { (it as? FieldReference)?.name == PAID_LINK_LABEL }) labels += ImmutableMethod.of(method)
                        if (named.isEmpty() || method.parameterTypes.isNotEmpty() || method.name == "toString") continue
                        if ((method.implementation?.instructions?.count() ?: 0) > 8) continue
                        for (read in references.filterIsInstance<FieldReference>()) {
                            val (json, type) = named["${read.definingClass}->${read.name}"] ?: continue
                            if (method.returnType == type) getters.getValue(json) += "${model.type}->${method.name}"
                        }
                    }
                }
            }
            for ((json, found) in getters) assertTrue("${build.name}: no getter returns a field serialized as $json", found.isNotEmpty())
            assertTrue("${build.name}: nothing reads $PAID_LINK_LABEL", labels.isNotEmpty())

            val called = labels.flatMap { label -> label.references().filterIsInstance<MethodReference>().map { it.toString() } }.toSet()
            val helpers = mutableMapOf<String, Method>()
            FixtureDex.forEach(build) { dex ->
                for (owner in dex.classes) for (method in owner.methods) {
                    if (method.toString() in called) helpers[method.toString()] = ImmutableMethod.of(method)
                }
            }
            val link = getters.getValue(AFFILIATE_LINK)
            val story = getters.getValue(STORY_DATA)
            val products = getters.getValue(AFFILIATE_PRODUCTS)
            val drawn = labels.filter { label ->
                val reach = listOf(label) + label.references().filterIsInstance<MethodReference>().mapNotNull { helpers[it.toString()] }
                label.getterCalls().any { it in link } &&
                    reach.any { method -> method.getterCalls().let { calls -> calls.any { it in story } && calls.any { it in products } } }
            }
            assertTrue(
                "${build.name}: no method draws the Paid link tag from $AFFILIATE_LINK and $STORY_DATA.$AFFILIATE_PRODUCTS " +
                    "(${labels.size} read the tag's text)",
                drawn.isNotEmpty(),
            )
        }
    }

    private companion object {
        const val PAID_LINK_LABEL = "story_pin_feed_affiliate_link_indicator_text"
        const val AFFILIATE_LINK = "affiliate_link"
        const val STORY_DATA = "story_pin_data"
        const val AFFILIATE_PRODUCTS = "has_affiliate_products"
        val PAID_LINK_FIELDS = setOf(AFFILIATE_LINK, STORY_DATA, AFFILIATE_PRODUCTS)
    }
}
