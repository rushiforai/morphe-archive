/*
 * Copyright (C) 2026 toidicakhia
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.util

import app.morphe.patcher.PatcherConfig
import java.io.Closeable
import java.io.File

/**
 * Opens a [PatcherContext] for tests that exercise the global patch functions, then decodes
 * resources in full mode. Closing the returned [Closeable] clears the current context.
 */
internal fun openResourceTestContext(apkFile: File, workDir: File): Closeable {
    val config = PatcherConfig(apkFile = apkFile, temporaryFilesPath = workDir)
    PatcherConfig::class.java
        .getMethod("initializeTemporaryFilesDirectories\$morphe_patcher")
        .invoke(config)

    val contextClass = Class.forName("app.morphe.patcher.PatcherContext")
    val context = contextClass.getConstructor(PatcherConfig::class.java).newInstance(config)
    val resourceContext = contextClass
        .getMethod("getResourceContext\$morphe_patcher")
        .invoke(context)!!
    val modeEnum = Class.forName("app.morphe.patcher.resource.ResourceMode")
        .getField("FULL")
        .get(null)
    resourceContext.javaClass
        .getMethod("decodeResources\$morphe_patcher", modeEnum.javaClass)
        .invoke(resourceContext, modeEnum)

    return context as Closeable
}
