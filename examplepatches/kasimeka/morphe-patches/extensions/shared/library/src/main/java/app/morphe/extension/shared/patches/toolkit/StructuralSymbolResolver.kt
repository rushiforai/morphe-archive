package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.util.concurrent.ConcurrentHashMap

/**
 * The fallback when neither the patch bindings nor the known names match this Photos build: finds
 * the symbol by its shape (parameter types, a marker string) and remembers what it found, per
 * Photos version, so the next start skips the search.
 */
internal object StructuralSymbolResolver {
    private const val PREFS = "morphe_toolkit_symbols"

    private val memory = ConcurrentHashMap<Slot, Found>()

    private enum class Slot(val key: String) {
        SERVICE_LOCATOR("service_locator"),
        KEYS_COLLECTION("keys_collection"),
    }

    /** How a remembered symbol is reached; stored as `class#method` or `class`. */
    private sealed interface Found {
        val owner: String

        data class StaticMethod(override val owner: String, val method: String) : Found

        data class Constructor(override val owner: String) : Found

        fun encode(): String =
            when (this) {
                is StaticMethod -> "$owner#$method"
                is Constructor -> owner
            }

        companion object {
            fun decode(text: String): Found? {
                val parts = text.split("#")
                return when (parts.size) {
                    1 -> Constructor(parts[0])
                    2 -> StaticMethod(parts[0], parts[1])
                    else -> null
                }
            }
        }
    }

    fun resolveServiceLocator(context: Context?, serviceClass: Class<*>?): Any? {
        if (context == null || serviceClass == null) {
            return null
        }
        val call = { found: Found.StaticMethod ->
            ReflectionCache.findClassOrNull(found.owner)
                ?.let {
                    ReflectionCache.getMethodOrNull(
                        it,
                        found.method,
                        Context::class.java,
                        Class::class.java,
                    )
                }
                ?.let { runCatching { it.invoke(null, context, serviceClass) }.getOrNull() }
        }
        (recalled(context, Slot.SERVICE_LOCATOR) as? Found.StaticMethod)?.let(call)?.let {
            return it
        }
        val names =
            ToolkitBindings.candidates(
                ToolkitBindings.getServiceLocatorClass(),
                ToolkitMappings.SERVICE_LOCATOR_CLASSES,
            ) + ACTION_WRAPPER
        return names.firstNotNullOfOrNull { name ->
            ReflectionCache.findClassOrNull(name)?.let { owner ->
                staticMethods(owner) {
                        it.size == 2 && it[0] == Context::class.java && it[1] == Class::class.java
                    }
                    .firstNotNullOfOrNull { method ->
                        runCatching { method.invoke(null, context, serviceClass) }
                            .getOrNull()
                            ?.also {
                                remember(
                                    context,
                                    Slot.SERVICE_LOCATOR,
                                    Found.StaticMethod(name, method.name),
                                )
                            }
                    }
            }
        }
    }

    fun resolveKeysMediaCollection(
        context: Context?,
        accountId: Int,
        mediaKeys: List<String>,
    ): Any? {
        if (mediaKeys.isEmpty()) {
            return null
        }
        recalled(context, Slot.KEYS_COLLECTION)?.let { found ->
            keysCollection(found, accountId, mediaKeys)?.let {
                return it
            }
        }
        val factories =
            ToolkitBindings.pairCandidates(
                    ToolkitBindings.getKeysCollectionClass(),
                    ToolkitBindings.getKeysCollectionMethod(),
                    ToolkitMappings.KEYS_COLLECTION_FACTORIES,
                )
                .asSequence()
                .flatMap { (owner, _) -> keysFactories(owner) }
        val builders =
            ToolkitBindings.candidates(
                    ToolkitBindings.getKeysCollectionBuilder(),
                    ToolkitMappings.KEYS_COLLECTION_BUILDERS,
                )
                .asSequence()
                .map(Found::Constructor)
        return (factories + builders).firstNotNullOfOrNull { found ->
            keysCollection(found, accountId, mediaKeys)?.also {
                remember(context, Slot.KEYS_COLLECTION, found)
                Logger.printInfo {
                    "StructuralSymbolResolver: Resolved keys collection via ${found.encode()}"
                }
            }
        }
    }

    /** Photos' keys collection builder: fields `a` account, `b` keys, `d`/`e` flags, then `a()`. */
    fun buildKeysCollection(builderClass: Class<*>, accountId: Int, mediaKeys: List<String>): Any? =
        runCatching {
                val builder = builderClass.getConstructor().newInstance()
                builderClass.getField("a").setInt(builder, accountId)
                builderClass.getField("b").set(builder, mediaKeys)
                runCatching {
                    builderClass.getField("d").setBoolean(builder, true)
                    builderClass.getField("e").setBoolean(builder, true)
                }
                builderClass.getMethod("a").invoke(builder)
            }
            .getOrNull()

    private fun keysCollection(found: Found, accountId: Int, mediaKeys: List<String>): Any? {
        val owner = ReflectionCache.findClassOrNull(found.owner) ?: return null
        return when (found) {
            is Found.StaticMethod ->
                ReflectionCache.getMethodOrNull(owner, found.method, INT, List::class.java)?.let {
                    runCatching { it.invoke(null, accountId, mediaKeys) }.getOrNull()
                }
            is Found.Constructor -> buildKeysCollection(owner, accountId, mediaKeys)
        }
    }

    private fun keysFactories(owner: String): Sequence<Found> =
        ReflectionCache.findClassOrNull(owner)
            ?.let { cls ->
                staticMethods(cls) {
                        it.size == 2 &&
                            it[0] == INT &&
                            (it[1] == List::class.java || it[1] == Collection::class.java)
                    }
                    .map { Found.StaticMethod(owner, it.name) }
            }
            .orEmpty()

    private fun staticMethods(
        owner: Class<*>,
        parameters: (Array<Class<*>>) -> Boolean,
    ): Sequence<Method> =
        owner.methods.asSequence().filter {
            Modifier.isStatic(it.modifiers) && parameters(it.parameterTypes)
        }

    private fun recalled(context: Context?, slot: Slot): Found? {
        memory[slot]?.let {
            return it
        }
        val stored = context?.let { ctx ->
            runCatching {
                    ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .getString(versionedKey(ctx, slot), null)
                }
                .getOrNull()
        }
        return stored?.let(Found::decode)?.also { memory[slot] = it }
    }

    private fun remember(context: Context?, slot: Slot, found: Found) {
        memory[slot] = found
        context?.let { ctx ->
            runCatching {
                ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(versionedKey(ctx, slot), found.encode())
                    .apply()
            }
        }
    }

    // Obfuscated names change with every Photos release, so remembered symbols are per version.
    private fun versionedKey(context: Context, slot: Slot): String {
        val version =
            runCatching {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName
                }
                .getOrDefault(null)
                .let { it ?: "unknown" }
        return "sym_${version}_${slot.key}"
    }
}
