// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchBuilder
import app.morphe.patcher.patch.PatchDefinition
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

/** A patch's texts and default, which each app's generated `Catalog` takes from `catalog/<app>.toml`. */
internal class CatalogPatch(val name: String, val description: String, val default: Boolean)

/** An option's texts, from the same place. Morphe shows the key as its title. */
internal class CatalogOption(val key: String, val description: String)

/** A patch users see, named and described by its catalog [entry]. */
internal fun catalogPatch(
    entry: CatalogPatch,
    block: PatchDefinition.() -> Unit,
): Patch = patch(entry.name, entry.description, entry.default, block)

/** A required text option. Its [default] is the constant in `behaviour/` that both editions use. */
internal fun PatchBuilder<*>.catalogOption(
    entry: CatalogOption,
    default: String,
    isValid: (String?) -> Boolean,
) = stringOption(entry.key, default, description = entry.description, required = true) { isValid(it) }
