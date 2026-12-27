package io.github.wunderwungiel.patches.shared

import app.morphe.patcher.PackageMetadata

/** The patcher gives patches this metadata but keeps its constructor internal. */
internal fun packageMetadata(packageName: String, version: String, code: String): PackageMetadata =
    PackageMetadata::class.java.declaredConstructors.single { !it.isSynthetic }
        .newInstance(packageName, version, code, null, emptyMap<String, Any>(), false, null) as PackageMetadata
