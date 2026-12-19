/*
 * Copyright (C) 2026 AbShaheen184
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Local replacement for Morphe's patch library helper, which this bundle does not depend on.
 */
package app.morphe.patches.shared

import java.io.InputStream

private val classLoader = object {}.javaClass.classLoader

/** Opens a resource bundled in this patches file, such as "moviebox/dashhook.dex". */
internal fun bundledResource(directory: String, name: String): InputStream? =
    classLoader.getResourceAsStream("$directory/$name")
