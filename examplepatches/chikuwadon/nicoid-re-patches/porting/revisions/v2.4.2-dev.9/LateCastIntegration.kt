package app.nicoid.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.io.InputStream
import java.lang.reflect.Modifier
import java.util.zip.ZipInputStream

private const val sender = "Lcom/sauzask/nicoid/NicoidChormecastSenderService"
private val retiredCallbacks = setOf("$sender\$b;", "$sender\$c;", "$sender\$c\$a;", "$sender\$d;")
private val replacedEntrypoints = setOf("$sender;", "$sender\$a;", "Lcom/sauzask/nicoid/NicoidChromecastReceiverSelect;")

private fun readCastClasses(data: InputStream): Map<String, ClassDef> {
    val classes = LinkedHashMap<String, ClassDef>()
    ZipInputStream(data).use { archive ->
        var part = 0
        while (true) {
            val entry = archive.nextEntry ?: break
            check(!entry.isDirectory && entry.name == if (part == 0) "entrypoints.dex" else "sdk-$part.dex") {
                "Unexpected Cast DEX payload entry: ${entry.name}"
            }
            val dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), archive.readBytes().inputStream())
            check(part != 0 || dex.classes.map { it.type }.toSet() == replacedEntrypoints)
            for (definition in dex.classes) {
                check(classes.put(definition.type, definition) == null) { "Duplicate Cast DEX type: ${definition.type}" }
            }
            archive.closeEntry()
            part++
        }
        check(part == 4) { "Incomplete Cast SDK payload" }
    }
    return classes
}

/** Run after the verified Cast cleanup, with or without optional pruning. */
internal fun BytecodePatchContext.installCastSdk(data: InputStream) {
    val payload = readCastClasses(data)
    val patchClasses = LegacyOkHttpPrune262.patcherMethod(javaClass,"getPatchClasses\$morphe_patcher").invoke(this)
    @Suppress("UNCHECKED_CAST")
    val classMap = LegacyOkHttpPrune262.patcherMethod(patchClasses.javaClass,"getClassMap\$morphe_patcher")
        .invoke(patchClasses) as MutableMap<String, Any>
    val sdk = classMap.keys.filterTo(mutableSetOf()) {
        it.startsWith("Le/d/b/b/") || it.startsWith("Lcom/google/android/gms/")
    }
    val previousSize = classMap.size
    check(sdk.size == 527) { "Unexpected legacy Cast SDK inventory" }
    check(classMap.keys.containsAll(retiredCallbacks + replacedEntrypoints))
    check(retiredCallbacks.none(payload::containsKey))
    check(payload.keys.none { it.startsWith("Le/d/b/b/") })
    check(payload.keys.none { it in classMap && it !in sdk && it !in replacedEntrypoints }) {
        "Cast DEX payload collides with an app class"
    }
    val add = LegacyOkHttpPrune262.patcherMethod(patchClasses.javaClass, "addClass\$morphe_patcher", ClassDef::class.java)
    val remove = (sdk + retiredCallbacks) - payload.keys
    val replacing = payload.keys intersect classMap.keys
    val wrapper = classMap.getValue(replacedEntrypoints.first()).javaClass
    val replaceDefinition = wrapper.getMethod("setClassDef", ClassDef::class.java)
    check(!Modifier.isStatic(add.modifiers) && add.returnType == Void.TYPE)
    check(!Modifier.isStatic(replaceDefinition.modifiers) && replaceDefinition.returnType == Void.TYPE)
    val removedWrappers = LinkedHashMap<String, Any>()
    val previousDefinitions = LinkedHashMap<String, ClassDef>()
    for (type in remove) removedWrappers[type] = classMap.getValue(type)
    for (type in replacing) {
        check(wrapper.isInstance(classMap.getValue(type)))
        previousDefinitions[type] = checkNotNull(classDefByOrNull(type))
    }
    val added = payload.keys - replacing
    try {
        for (type in remove) classMap.remove(type)
        for (definition in payload.values) {
            val current = classMap[definition.type]
            if (current == null) {
                add.invoke(patchClasses, definition)
            } else {
                // STRIP_SAFE associates the original definition with its wrapper ordinal.
                replaceDefinition.invoke(current, MutableClass(definition))
            }
        }
        check(classMap.size == previousSize - remove.size + added.size)
        for (type in payload.keys) check(classDefByOrNull(type)?.type == type) { "Missing Cast type $type" }
    } catch (failure: Exception) {
        for (type in added) classMap.remove(type)
        classMap.putAll(removedWrappers)
        for ((type, definition) in previousDefinitions) {
            replaceDefinition.invoke(classMap.getValue(type), definition)
        }
        throw failure
    }
}
