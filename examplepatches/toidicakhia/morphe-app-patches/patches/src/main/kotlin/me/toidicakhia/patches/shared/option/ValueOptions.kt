/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.shared.option

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchBuilder
import app.morphe.patcher.patch.stringOption
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * Typed option helpers built on Morphe's string/boolean options.
 *
 * The underlying [Option] is registered with the patch exactly as if
 * [stringOption] had been called directly (same key, default, values,
 * title, description and required flag), so patch metadata is unchanged.
 * Reading the delegated property applies the validation/normalization that
 * call sites previously repeated by hand (trim + membership check, trim +
 * non-empty fallback, trim + case folding), mirroring LiquidBounce's
 * ListValue/TextValue validation.
 */

private class TransformedStringProperty(
    private val option: Option<String>,
    private val transform: (String?) -> String?,
) : ReadWriteProperty<Any?, String?> {
    override fun getValue(thisRef: Any?, property: KProperty<*>): String? = transform(option.value)

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: String?) {
        option.value = value
    }
}

/**
 * A dropdown option whose read value is trimmed and guaranteed to be one of
 * [values] (or [default] when unset/outside the set).
 */
fun PatchBuilder<*>.choiceOption(
    key: String,
    default: String,
    values: Map<String, String>,
    title: String,
    description: String,
    required: Boolean? = null,
    validator: (String?) -> Boolean = { it?.trim() in values.values },
): ReadWriteProperty<Any?, String> {
    val option = if (required == null) {
        stringOption(key, default, values, title, description, validator = { validator(it) })
    } else {
        stringOption(key, default, values, title, description, required, validator = { validator(it) })
    }
    val choices = values.values.toSet()
    return object : ReadWriteProperty<Any?, String> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): String =
            option.value?.trim()?.takeIf { it in choices } ?: default

        override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) {
            option.value = value
        }
    }
}

/**
 * A free-text option whose read value is trimmed, falling back to
 * [fallback] when blank or unset.
 */
fun PatchBuilder<*>.textOption(
    key: String,
    default: String?,
    title: String,
    description: String,
    fallback: String,
    values: Map<String, String>? = null,
    required: Boolean? = null,
    validator: (String?) -> Boolean = { true },
): ReadWriteProperty<Any?, String> {
    val option = if (required == null) {
        stringOption(key, default, values, title, description, validator = { validator(it) })
    } else {
        stringOption(key, default, values, title, description, required, validator = { validator(it) })
    }
    return object : ReadWriteProperty<Any?, String> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): String =
            option.value?.trim()?.takeIf { it.isNotEmpty() } ?: fallback

        override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) {
            option.value = value
        }
    }
}

/**
 * A certificate SHA-1 option whose read value is trimmed and case-folded
 * ([uppercase] = true for X-Android-Cert style values, false for the
 * lowercase form MicroG presents).
 */
fun PatchBuilder<*>.certSha1Option(
    key: String,
    default: String?,
    title: String,
    description: String,
    uppercase: Boolean = true,
    required: Boolean = true,
    validator: (String?) -> Boolean = { true },
): ReadWriteProperty<Any?, String?> {
    val option = stringOption(key, default, null, title, description, required, validator = { validator(it) })
    return TransformedStringProperty(option) { value ->
        value?.trim()?.let { if (uppercase) it.uppercase() else it.lowercase() }
    }
}
