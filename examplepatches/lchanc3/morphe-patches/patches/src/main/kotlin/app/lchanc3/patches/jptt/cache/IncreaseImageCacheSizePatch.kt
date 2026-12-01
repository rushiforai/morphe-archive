package app.lchanc3.patches.jptt.cache

import app.lchanc3.patches.jptt.shared.Constants.COMPATIBILITY_JPTT
import app.lchanc3.patches.jptt.shared.Constants.EXTENSION_IMAGE_MEMORY_CACHE_CLASS
import app.lchanc3.patches.jptt.shared.Constants.EXTENSION_PATCH_SETTINGS_CLASS
import app.lchanc3.patches.jptt.shared.JpttApplicationOnCreateFingerprint
import app.lchanc3.patches.jptt.shared.requireFreeLocals
import app.lchanc3.patches.jptt.shared.extensionHookPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.lchanc3.patches.jptt.shared.fillBridge
import app.lchanc3.patches.jptt.shared.single
import app.lchanc3.patches.jptt.shared.smali
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intSliderOption
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val increaseImageCacheSizePatch = bytecodePatch(
    name = "Increase image cache size",
    description = "Keeps the images of the article you are reading in memory, so they are " +
        "not read again when you scroll back, and gives the memory back once the app has " +
        "been in the background for a while. A disk cache behind it covers coming back " +
        "after that.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JPTT)

    dependsOn(extensionHookPatch)

    val memoryCacheSizeMb by intSliderOption(
        key = "memoryCacheSizeMb",
        min = 0,
        max = 1536,
        default = 256,
        step = 16,
        title = "Image memory cache size (MB)",
        description = "Starting value for the memory the image cache may use while the " +
            "app is open. 0 turns it off. Changeable in the app afterwards, under " +
            "Settings > Morphe.",
    )

    val releaseAfterMinutes by intSliderOption(
        key = "releaseAfterMinutes",
        min = 0,
        max = 120,
        default = 5,
        step = 1,
        title = "Release memory cache after (minutes)",
        description = "Starting value for how long the app may sit in the background " +
            "before the image memory cache is emptied. Changeable in the app afterwards, " +
            "under Settings > Morphe.",
    )

    val cacheSizeMb by intSliderOption(
        key = "cacheSizeMb",
        min = 16,
        max = 4096,
        default = 64,
        step = 8,
        title = "Image disk cache size (MB)",
        description = "Starting value for the maximum disk space the image cache may " +
            "use. Changeable in the app afterwards, under Settings > Morphe.",
    )

    execute {
        // The options are now only defaults: they are handed to the settings page,
        // which is what the values are actually read from.
        val onCreate = JpttApplicationOnCreateFingerprint.method
        requireFreeLocals(onCreate, 3)
        onCreate.addInstructions(
            0,
            """
                const/16 v0, $memoryCacheSizeMb
                const/16 v1, $releaseAfterMinutes
                const/16 v2, $cacheSizeMb
                invoke-static { v0, v1, v2 }, $EXTENSION_PATCH_SETTINGS_CLASS->registerImageCaches(III)V
                invoke-static { p0 }, $EXTENSION_IMAGE_MEMORY_CACHE_CLASS->install(Landroid/app/Application;)V
            """,
        )

        // Fresco's 4MB for encoded images, replaced by the extension's sizes each
        // time the cache asks. The rest of the method is left unreached.
        val supplier = EncodedMemoryCacheParamsFingerprint.method
        val params = supplier.returnType
        requireFreeLocals(supplier, 1)
        supplier.addInstructions(
            0,
            """
                invoke-static { }, $EXTENSION_IMAGE_MEMORY_CACHE_CLASS->params()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $params
                return-object v0
            """,
        )
        hookCountingMemoryCache(params, supplier.definingClass)

        val match = DiskCacheConfigBuilderFingerprint.instructionMatches.first()
        val method = DiskCacheConfigBuilderFingerprint.method
        val register = method.getInstruction<OneRegisterInstruction>(match.index).registerA

        // Fresco's own default, replaced by whatever the setting says at the time
        // the cache is configured. The register pair the constant occupied takes
        // the returned long.
        method.removeInstruction(match.index)
        method.addInstructions(
            match.index,
            """
                invoke-static { }, $EXTENSION_PATCH_SETTINGS_CLASS->imageCacheBytes()J
                move-result-wide v$register
            """,
        )
    }
}

/**
 * Hands the extension each memory cache as it is built, and writes the bridges
 * it resizes and empties the encoded one with. See Bridges.kt.
 *
 * Fresco has no call left in the APK that would empty a cache from outside, so
 * the extension does what the cache does when its params change: it swaps in
 * new ones and evicts down to them. That takes the cache's params field, the
 * time it last asked for them, and its eviction method, all obfuscated.
 */
private fun BytecodePatchContext.hookCountingMemoryCache(params: String, encodedSupplier: String) {
    val constructor = CountingMemoryCacheConstructorFingerprint.method
    val cacheClass = CountingMemoryCacheConstructorFingerprint.classDef
    val cache = cacheClass.type
    val instructions = constructor.implementation!!.instructions.toList()

    fun field(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
        (instruction as ReferenceInstruction).reference as FieldReference
    fun method(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
        (instruction as? ReferenceInstruction)?.reference as? MethodReference

    // The supplier is stored just before the constructor first asks it for params.
    val askIndex = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_INTERFACE && method(it)?.let { m ->
            m.name == "get" && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/Object;"
        } == true
    }
    val storeIndex = (askIndex - 1 downTo 0).firstOrNull { instructions[it].opcode == Opcode.IPUT_OBJECT }
        ?: throw PatchException("$cache no longer stores its params supplier before asking it.")
    val store = instructions[storeIndex] as TwoRegisterInstruction
    if (store.registerA > 15 || store.registerB > 15) {
        throw PatchException("$cache's constructor keeps its supplier out of reach of a plain call.")
    }

    val paramsField = cacheClass.fields.toList().single("a field of type $params in $cache") { it.type == params }
    val uptimeIndex = instructions.indexOfFirst {
        method(it)?.let { m -> m.definingClass == "Landroid/os/SystemClock;" && m.name == "uptimeMillis" } == true
    }
    val lastCheckField = instructions.drop(uptimeIndex + 1).firstOrNull { it.opcode == Opcode.IPUT_WIDE }
        ?.let(::field)
        ?.takeIf { uptimeIndex >= 0 }
        ?: throw PatchException("$cache's constructor no longer notes when it asked for params.")
    val evict = cacheClass.methods.toList().single("the eviction method of $cache") { candidate ->
        candidate.name != "<init>" && candidate.parameterTypes.isEmpty() && candidate.returnType == "V" &&
            !AccessFlags.STATIC.isSet(candidate.accessFlags) &&
            candidate.implementation?.instructions?.any {
                method(it)?.let { m -> m.definingClass == "Ljava/lang/Math;" && m.name == "min" } == true
            } == true
    }
    val evictCall = if (AccessFlags.PRIVATE.isSet(evict.accessFlags)) "invoke-direct" else "invoke-virtual"

    constructor.addInstructions(
        storeIndex + 1,
        """
            invoke-static { v${store.registerB}, v${store.registerA} }, $EXTENSION_IMAGE_MEMORY_CACHE_CLASS->onMemoryCacheCreated(Ljava/lang/Object;Ljava/lang/Object;)V
        """,
    )

    // v0 and the seven registers of (int, int, int, int, int, long) in a row.
    fillBridge(
        EXTENSION_IMAGE_MEMORY_CACHE_CLASS, "newParams", 8,
        """
            new-instance v0, $params
            invoke-direct/range { v0 .. v7 }, $params-><init>(IIIIIJ)V
            return-object v0
        """,
    )
    fillBridge(
        EXTENSION_IMAGE_MEMORY_CACHE_CLASS, "isEncodedParamsSupplier", 1,
        """
            instance-of p0, p0, $encodedSupplier
            return p0
        """,
    )
    fillBridge(
        EXTENSION_IMAGE_MEMORY_CACHE_CLASS, "setParams", 4,
        """
            check-cast p0, $cache
            check-cast p1, $params
            iput-object p1, p0, ${paramsField.smali}
            iput-wide p2, p0, ${lastCheckField.smali}
            return-void
        """,
    )
    fillBridge(
        EXTENSION_IMAGE_MEMORY_CACHE_CLASS, "evict", 1,
        """
            check-cast p0, $cache
            $evictCall { p0 }, ${evict.smali}
            return-void
        """,
    )
}
