package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.os.Parcelable
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/**
 * Loads Photos' own media objects through its core loader, for a list of server keys or local row
 * ids, with a features request naming the data each object carries.
 */
internal object MediaLoader {
    private const val CHUNK = 100
    private const val REASON_CHARS = 200

    /** Photos' core loader and the type of its features request parameter. */
    private data class CoreLoader(val loader: Class<*>, val featuresType: Class<*>?)

    private val core: CoreLoader? by lazy { resolveCore() }

    // Photos' move-to-trash provider calls getClass() on these features of every item, so items
    // loaded without them make the trash task throw a NullPointerException.
    private val trashFeatures: Any? by lazy { resolveTrashFeatures() }

    /**
     * The chunk's items as Photos media objects carrying what the trash provider needs. Each
     * collection counts only when Photos returned all of it, since its media objects cannot be
     * matched back to single items.
     */
    fun loadForTrash(context: Context, accountId: Int, items: List<MediaItem>): TrashLoad {
        val features =
            trashFeatures
                ?: return TrashLoad.Unloaded("Photos' trash features request was not found")
        val keys = RemoteKeys.resolve(context, accountId, items)
        val byKey =
            keys.entries
                .groupBy({ it.value }, { it.key })
                .entries
                .toList()
                .chunked(CHUNK)
                .flatMap { chunk ->
                    TrashLoads.splitting(
                        chunk,
                        { part ->
                            val partKeys = part.map { it.key }
                            keysCollection(context, accountId, partKeys)?.let {
                                load(context, it, features)
                            } ?: Loaded.Failed("no keys collection for ${partKeys.size} keys")
                        },
                        { part, loaded ->
                            TrashLoads.group(part.flatMap { it.value }, part.map { it.key }, loaded)
                        },
                    )
                }
        // Only items with no server key go by local row: Photos cannot find a server-only item
        // by a local id.
        val ids = RemoteKeys.localIds(context, accountId, items.filter { it !in keys })
        val byId =
            ids.entries.toList().chunked(CHUNK).flatMap { chunk ->
                TrashLoads.splitting(
                    chunk,
                    { part ->
                        idCollection(accountId, part.map { it.value })?.let {
                            load(context, it, features)
                        } ?: Loaded.Failed("no id collection for ${part.size} ids")
                    },
                    { part, loaded -> TrashLoads.group(part.map { it.key }, emptyList(), loaded) },
                )
            }
        val unknown = items.count { it !in keys && it !in ids }
        return TrashLoads.combine(byKey + byId, unknown).also { load ->
            Logger.printInfo { "Trash load of ${items.size} items: ${TrashLoads.describe(load)}" }
        }
    }

    private fun load(context: Context, collection: Any, features: Any): Loaded {
        val loader = core?.loader ?: return Loaded.Failed("Photos' media loader was not found")
        val candidates =
            loader.methods.filter { m ->
                Modifier.isStatic(m.modifiers) &&
                    List::class.java.isAssignableFrom(m.returnType) &&
                    m.parameterCount >= 2 &&
                    m.parameterTypes[0] == Context::class.java &&
                    m.parameterTypes[1].isAssignableFrom(collection.javaClass)
            }
        val exact = candidates.filter { m ->
            m.parameterCount == 3 && m.parameterTypes[2].isAssignableFrom(features.javaClass)
        }
        var last: Loaded = Loaded.Failed("no loader method takes ${collection.javaClass.name}")
        val loaded =
            (exact + candidates)
                .asSequence()
                .map { method -> invoke(method, context, collection, features).also { last = it } }
                .firstOrNull { it is Loaded.Media }
        return loaded ?: last
    }

    private fun invoke(method: Method, context: Context, collection: Any, features: Any): Loaded {
        // Parameters past the collection take the features request, else their type's default `a`.
        val extra =
            method.parameterTypes.drop(2).map { type ->
                if (type.isAssignableFrom(features.javaClass)) {
                    features
                } else {
                    runCatching { type.getField("a").get(null) }.getOrNull()
                }
            }
        val args = (listOf<Any?>(context, collection) + extra).toTypedArray()
        // Method.invoke takes its arguments as an array; this spreads the one built above.
        @Suppress("SpreadOperator")
        val call = runCatching { method.invoke(null, *args) as? List<*> }
        return call.fold(
            onSuccess = { list ->
                list?.let { Loaded.Media(it.filterNotNull()) }
                    ?: Loaded.Failed("loader returned null")
            },
            onFailure = { t ->
                val cause = t.cause ?: t
                Logger.printInfo { "Loader ${method.name} error: $cause" }
                Loaded.Failed(cause.toString().take(REASON_CHARS))
            },
        )
    }

    private fun keysCollection(context: Context, accountId: Int, keys: List<String>): Any? {
        val factory =
            ToolkitBindings.pairCandidates(
                    ToolkitBindings.getKeysCollectionClass(),
                    ToolkitBindings.getKeysCollectionMethod(),
                    ToolkitMappings.KEYS_COLLECTION_FACTORIES,
                )
                .firstNotNullOfOrNull { (owner, name) ->
                    ReflectionCache.findClassOrNull(owner)
                        ?.let { ReflectionCache.getMethodOrNull(it, name, INT, List::class.java) }
                        ?.let { runCatching { it.invoke(null, accountId, keys) }.getOrNull() }
                }
        val builders =
            ToolkitBindings.candidates(
                ToolkitBindings.getKeysCollectionBuilder(),
                ToolkitMappings.KEYS_COLLECTION_BUILDERS,
            )
        return factory
            ?: builders.firstNotNullOfOrNull { name ->
                ReflectionCache.findClassOrNull(name)?.let {
                    StructuralSymbolResolver.buildKeysCollection(it, accountId, keys)
                }
            }
            ?: StructuralSymbolResolver.resolveKeysMediaCollection(context, accountId, keys)
    }

    private fun idCollection(accountId: Int, ids: List<Long>): Any? {
        val idType =
            ToolkitMappings.MEDIA_ID_CLASSES.firstNotNullOfOrNull { name ->
                ReflectionCache.findClassOrNull(name)?.let {
                    runCatching { it.getConstructor(LONG) }.getOrNull()
                }
            }
        val wrapped =
            runCatching { ids.map { id -> idType?.newInstance(id) ?: id } }
                .onFailure {
                    Logger.printInfo { "Error building media collection for ids: ${it.message}" }
                }
                .getOrElse {
                    return null
                }
        return ToolkitMappings.MEDIA_ID_COLLECTION_CLASSES.firstNotNullOfOrNull { name ->
            ReflectionCache.findClassOrNull(name)?.let { owner ->
                runCatching {
                        owner.getConstructor(INT, List::class.java).newInstance(accountId, wrapped)
                    }
                    .getOrNull()
            }
        }
    }

    private fun resolveCore(): CoreLoader? {
        val loader =
            ToolkitBindings.candidates(
                    ToolkitBindings.getCoreMediaLoaderClass(),
                    ToolkitMappings.CORE_MEDIA_LOADER_CLASSES,
                )
                .firstNotNullOfOrNull { name ->
                    ReflectionCache.findClassOrNull(name)
                        ?.takeIf { loaderMethods(it, 2).any() }
                        ?.also {
                            Logger.printInfo { "Resolved core media loader via: $name" }
                        }
                }
        if (loader == null) {
            Logger.printInfo {
                "Core media loader: none of ${
                    ToolkitBindings.candidates(
                        ToolkitBindings.getCoreMediaLoaderClass(),
                        ToolkitMappings.CORE_MEDIA_LOADER_CLASSES,
                    )
                } has the expected loader methods"
            }
            return null
        }
        // The type of the loader's features parameter, which has a static default instance `a`.
        val fromLoader =
            loaderMethods(loader, 3)
                .map { it.parameterTypes[2] }
                .firstOrNull { type ->
                    runCatching { type.getField("a").get(null) }.getOrNull() != null
                }
        val fromNames =
            ToolkitBindings.candidates(
                    ToolkitBindings.getFeaturesRequestClass(),
                    ToolkitMappings.FEATURES_REQUEST_CLASSES,
                )
                .mapNotNull(ReflectionCache::findClassOrNull)
                .firstOrNull { type ->
                    Parcelable::class.java.isAssignableFrom(type) &&
                        runCatching { type.getField("a").get(null) }.getOrNull() != null
                }
        return CoreLoader(loader, fromLoader ?: fromNames)
    }

    private fun resolveTrashFeatures(): Any? {
        val loader = core
        if (loader == null) {
            Logger.printInfo { "Trash features: the core media loader was not found" }
            return null
        }
        val type = loader.featuresType
        if (type == null) {
            Logger.printInfo {
                "Trash features: the core loader ${loader.loader.name} was found, but not its " +
                    "features request type"
            }
            return null
        }
        val providers =
            ToolkitBindings.providerCandidates(
                ToolkitBindings.getTrashFeaturesProviders(),
                ToolkitMappings.TRASH_PROVIDER_CLASSES.map { it to "a" },
            )
        return providers.firstNotNullOfOrNull { (name, field) ->
            val provider = ReflectionCache.findClassOrNull(name)
            if (provider == null) {
                Logger.printInfo { "Trash features: class $name does not exist" }
                return@firstNotNullOfOrNull null
            }
            val instance = runCatching { provider.getField(field).get(null) }.getOrNull()
            when {
                instance == null -> {
                    Logger.printInfo { "Trash features: $name has no static field '$field'" }
                    null
                }
                !type.isInstance(instance) -> {
                    Logger.printInfo {
                        "Trash features: $name.$field is ${instance.javaClass.name}, not a " +
                            type.name
                    }
                    null
                }
                else ->
                    instance.also {
                        Logger.printInfo { "Resolved trash features request via: $name.$field" }
                    }
            }
        }
    }

    private fun loaderMethods(loader: Class<*>, minParameters: Int): Sequence<Method> =
        loader.methods.asSequence().filter { m ->
            Modifier.isStatic(m.modifiers) &&
                List::class.java.isAssignableFrom(m.returnType) &&
                m.parameterCount >= minParameters &&
                m.parameterTypes[0] == Context::class.java
        }
}
