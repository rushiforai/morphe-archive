/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.library

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

private const val NAMES = "Lapp/loki/extension/PhotosNames;"
private const val TRASH_TASK = "Lcom/google/android/apps/photos/trash/MoveToTrashActionWrapper;"

private fun Method.strings(): Set<String> = implementation?.instructions?.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}?.toSet().orEmpty()

private fun Method.calls(): List<MethodReference> = implementation?.instructions?.mapNotNull {
    (it as? ReferenceInstruction)?.reference as? MethodReference
}.orEmpty()

private fun javaName(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')

/**
 * Finds, in the Photos build being patched, the renamed pieces PhotosInternals needs, each by something Photos itself
 * keeps, and writes their names into PhotosNames.table():
 * - media: AllMedia, the class whose toString starts "AllMedia{accountId=" and whose data source is
 *   "com.google.android.apps.photos.allphotos.data.AllPhotosCore", with its 7-argument constructor;
 * - result.status: the int field Photos' TaskResult compares with 200 (the result of MoveToTrashActionWrapper's body);
 * - trash.source.*: the static (Context) method Photos' own MoveToTrashProviderR passes as the trash request's source.
 * A piece that is not found is left out (and logged): the feature that needs it then says it is not available.
 */
/**
 * Move to free storage's background service and its restart job, declared like Photos' own Free up space service
 * (foregroundServiceType dataSync; Photos already holds FOREGROUND_SERVICE_DATA_SYNC, POST_NOTIFICATIONS and
 * RECEIVE_BOOT_COMPLETED, so no permission is added).
 */
private val freeMoveManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("service").apply {
                setAttribute("android:name", "app.loki.extension.PhotosFreeMoveService")
                setAttribute("android:exported", "false")
                setAttribute("android:foregroundServiceType", "dataSync")
            })
            application.appendChild(document.createElement("service").apply {
                setAttribute("android:name", "app.loki.extension.PhotosFreeMoveService\$Restart")
                setAttribute("android:exported", "false")
                setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
            })
        }
    }
}

internal val photosNamesPatch = bytecodePatch {
    dependsOn(freeMoveManifest)

    execute {
        val log = Logger.getLogger("PhotosNames")
        val names = linkedMapOf<String, String>()

        val classes = mutableMapOf<String, ClassDef>()
        classDefForEach { if (!it.type.startsWith("Lapp/loki/")) classes[it.type] = it }

        // AllMedia
        classes.values.firstOrNull { def ->
            def.methods.any { it.name == "toString" && it.strings().any { s -> s.startsWith("AllMedia{accountId=") } } &&
                def.methods.any { "com.google.android.apps.photos.allphotos.data.AllPhotosCore" in it.strings() } &&
                def.methods.any { it.name == "<init>" && it.parameterTypes.size == 7 && it.parameterTypes[0].toString() == "I" }
        }?.let { names["media"] = javaName(it.type) }

        // TrashMedia, what Photos' Trash screen holds: needed to restore.
        classes.values.firstOrNull { def ->
            def.methods.any { it.name == "toString" && it.strings().any { s -> s.startsWith("TrashMedia{accountId=") } }
        }?.let { names["trash.media"] = javaName(it.type) }

        val trash = classes[TRASH_TASK]
        if (trash != null) {
            // TaskResult's status field: in the result class of the task body, the boolean method comparing an int
            // field of its own with 200.
            val body = trash.methods.firstOrNull {
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;") &&
                    it.returnType.startsWith("L") && it.returnType != "Ljava/util/concurrent/Executor;" &&
                    AccessFlags.ABSTRACT.value and it.accessFlags == 0
            }
            val result = body?.returnType?.let { classes[it] }
            result?.methods?.forEach { m ->
                if (m.returnType != "Z" || names.containsKey("result.status")) return@forEach
                val insns = m.implementation?.instructions?.toList() ?: return@forEach
                val has200 = insns.any { it is NarrowLiteralInstruction && it.narrowLiteral == 200 }
                val field = insns.firstNotNullOfOrNull {
                    if (it.opcode != Opcode.IGET) null
                    else ((it as ReferenceInstruction).reference as FieldReference).takeIf { f ->
                        f.definingClass == result.type && f.type == "I"
                    }
                }
                if (has200 && field != null) names["result.status"] = field.name
            }

            // The trash request's source, as MoveToTrashProviderR builds it.
            val sourceType = trash.methods.firstOrNull { it.name == "<init>" && it.parameterTypes.size == 4 }
                ?.parameterTypes?.get(3)?.toString()
            val provider = classes.values.firstOrNull { def ->
                def.methods.any { it.name == "<clinit>" && "MoveToTrashProviderR" in it.strings() }
            }
            if (sourceType != null && provider != null) {
                provider.methods.flatMap { it.calls() }.firstOrNull {
                    it.returnType == sourceType && it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;")
                }?.let {
                    val target = classes[it.definingClass]
                    val static = target?.methods?.any { m ->
                        m.name == it.name && m.returnType == sourceType && AccessFlags.STATIC.value and m.accessFlags != 0
                    } == true
                    if (static) {
                        names["trash.source.class"] = javaName(it.definingClass)
                        names["trash.source.method"] = it.name
                    }
                }
            }
        }

        // The data Photos' trash code needs on each item (its dedup key and Google's copy): the public static feature
        // request of the class that holds Photos' own Move to trash (its <clinit> names it "AllMoveToTrash"), and the
        // loader StartBackgroundUpload calls to load items with such a request: static (Context, List, request) -> List.
        val trashImpl = classes.values.firstOrNull { def ->
            def.methods.any { it.name == "<clinit>" && "AllMoveToTrash" in it.strings() }
        }
        val featureField = trashImpl?.fields?.firstOrNull { f ->
            AccessFlags.STATIC.value and f.accessFlags != 0 && AccessFlags.PUBLIC.value and f.accessFlags != 0 &&
                trashImpl.fields.count { o -> o.type == f.type && AccessFlags.STATIC.value and o.accessFlags != 0 } >= 3
        }
        val upload = classes["Lcom/google/android/apps/photos/upload/background/full/UploadInBackgroundManagerImpl\$StartBackgroundUpload;"]
        if (featureField != null && upload != null) {
            upload.methods.flatMap { it.calls() }.firstOrNull {
                it.returnType == "Ljava/util/List;" && it.parameterTypes.map { p -> p.toString() } ==
                    listOf("Landroid/content/Context;", "Ljava/util/List;", featureField.type)
            }?.let {
                names["load.class"] = javaName(it.definingClass)
                names["load.method"] = it.name
                names["trash.features.class"] = javaName(trashImpl.type)
                names["trash.features.field"] = featureField.name
            }
        }

        for (key in listOf("media", "result.status", "trash.source.class", "trash.source.method", "load.class",
            "trash.features.field")) {
            if (key !in names) log.warning("Google Photos: $key not found; Move to free storage will be off")
        }

        val table = mutableClassDefBy(NAMES).methods.first { it.name == "table" }
        val index = table.implementation!!.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "LOKI_PHOTOS_NAMES"
        }
        if (index < 0) throw PatchException("PhotosNames.table() placeholder not found")
        val register = (table.getInstruction(index) as OneRegisterInstruction).registerA
        val value = names.entries.joinToString(";") { "${it.key}=${it.value}" }
        table.replaceInstruction(index, "const-string v$register, \"$value\"")
    }
}
