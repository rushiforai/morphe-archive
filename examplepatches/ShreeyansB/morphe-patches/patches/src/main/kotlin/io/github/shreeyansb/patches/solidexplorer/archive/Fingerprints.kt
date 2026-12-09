package io.github.shreeyansb.patches.solidexplorer.archive

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val SOS_MANAGER_CLASS = "Lpl/solidexplorer/operations/SOSManager;"
internal const val EXTRACT_OPERATION_CLASS = "Lpl/solidexplorer/plugins/archiver/ExtractSosOperation;"
internal const val ARCHIVE_FILE_SYSTEM_CLASS = "Lpl/solidexplorer/filesystem/archive/ArchiveFileSystem;"
internal const val ARCHIVE_FILE_MAP_CLASS = "Lpl/solidexplorer/filesystem/archive/ArchiveFileMap;"
internal const val FILE_SYSTEM_CLASS = "Lpl/solidexplorer/filesystem/FileSystem;"
internal const val SE_FILE_CLASS = "Lpl/solidexplorer/filesystem/SEFile;"
internal const val OPERATION_JOB_CLASS = "Lpl/solidexplorer/operations/OperationJob;"

private fun isAppClass(type: String) = type.startsWith("Lpl/solidexplorer/")

/**
 * Callback of the folder picker of the extract button shown inside an opened archive.
 * It enqueues an extract job with the file system of the archive as the target file system.
 */
internal object ArchiveBrowserExtractFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = ARCHIVE_FILE_SYSTEM_CLASS, name = "getEncoding"),
        methodCall(definingClass = EXTRACT_OPERATION_CLASS, name = "buildInputData"),
        methodCall(
            definingClass = SOS_MANAGER_CLASS,
            name = "enqueueJob",
            parameters = listOf(
                "Ljava/lang/Class;",
                "Ljava/util/Collection;",
                FILE_SYSTEM_CLASS,
                SE_FILE_CLASS,
                FILE_SYSTEM_CLASS,
                "Landroid/content/Intent;",
                "Landroidx/work/Data;"
            ),
            returnType = OPERATION_JOB_CLASS
        )
    ),
    custom = { _, classDef -> isAppClass(classDef.type) }
)

/**
 * Method that enqueues every file operation job, such as copying files.
 */
internal object EnqueueJobFingerprint : Fingerprint(
    definingClass = SOS_MANAGER_CLASS,
    name = "enqueueJob",
    isStatic = false,
    returnType = OPERATION_JOB_CLASS,
    custom = { method, _ ->
        method.parameterTypes.map { it.toString() }.take(5) == listOf(
            "Lkotlin/reflect/KClass;",
            "Ljava/util/Collection;",
            FILE_SYSTEM_CLASS,
            SE_FILE_CLASS,
            FILE_SYSTEM_CLASS
        )
    }
)

/**
 * Constructor of the state of an extract job, with the entries of the archive to extract.
 */
internal object ExtractArchiveStateConstructorFingerprint : Fingerprint(
    name = "<init>",
    custom = { method, classDef ->
        classDef.type.startsWith(EXTRACT_OPERATION_CLASS.removeSuffix(";") + "$") &&
            method.parameterTypes.firstOrNull()?.toString() == EXTRACT_OPERATION_CLASS &&
            method.parameterTypes.any { it.toString() == ARCHIVE_FILE_MAP_CLASS }
    }
)
