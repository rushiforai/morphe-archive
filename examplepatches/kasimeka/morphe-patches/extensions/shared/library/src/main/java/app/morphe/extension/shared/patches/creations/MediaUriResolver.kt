package app.morphe.extension.shared.patches.creations

import android.content.Context
import android.net.Uri
import app.morphe.extension.shared.Logger

/**
 * Finds a creation's media URI: through Photos' service locator and MediaUriProvider at original
 * quality, then from the item's own getters, fields, text and nested features.
 */
internal class MediaUriResolver(private val bindings: CreationBindings) {
    fun resolve(context: Context, mediaItem: Any): Uri? =
        runCatching { viaServiceLocator(context, mediaItem) }.getOrNull()
            ?: uriGetter(mediaItem)
            ?: uriField(mediaItem)
            ?: runCatching { MediaText.urlIn(mediaItem.toString())?.let(Uri::parse) }
                .onFailure { Logger.printInfo { "Error matching URL in toString: $it" } }
                .getOrNull()
            ?: runCatching {
                    UrlSearch.find(mediaItem)?.takeIf { it.isNotEmpty() }?.let(Uri::parse)
                }
                .onFailure { Logger.printInfo { "Error searching media features for a URL: $it" } }
                .getOrNull()
            ?: unresolved()

    private fun unresolved(): Uri? {
        Logger.printInfo { "Failed resolving media URI via all providers" }
        return null
    }

    private fun viaServiceLocator(context: Context, mediaItem: Any): Uri? =
        bindings.serviceLocatorClasses
            .asSequence()
            .mapNotNull(::classOrNull)
            .firstNotNullOfOrNull { locator ->
                bindings.mediaUriProviderClasses
                    .asSequence()
                    .mapNotNull(::classOrNull)
                    .mapNotNull { provider -> locate(locator, provider, context) }
                    .firstNotNullOfOrNull { provider -> viaProvider(provider, mediaItem) }
                    ?: runCatching { viaRegistry(locator, context, mediaItem) }.getOrNull()
            }

    // Static locator(Context, Class): bound name first, then the names of current builds.
    private fun locate(locator: Class<*>, provider: Class<*>, context: Context): Any? =
        bindings.serviceLocatorMethods.firstNotNullOfOrNull { name ->
            runCatching {
                    locator
                        .getMethod(name, Context::class.java, Class::class.java)
                        .invoke(null, context, provider)
                }
                .getOrNull()
        }

    // When the provider class is not known, every binding in the locator's maps is tried.
    private fun viaRegistry(locator: Class<*>, context: Context, mediaItem: Any): Uri? {
        val registry =
            locator.getMethod("a", Context::class.java).invoke(null, context) ?: return null
        return registry.javaClass.declaredFields
            .asSequence()
            .filter { Map::class.java.isAssignableFrom(it.type) }
            .mapNotNull { field ->
                field.isAccessible = true
                field.get(registry) as? Map<*, *>
            }
            .flatMap { it.values.asSequence() }
            .flatMap { value ->
                if (value is Map<*, *>) value.values.asSequence() else sequenceOf(value)
            }
            .filterNotNull()
            .firstNotNullOfOrNull { provider -> viaProvider(provider, mediaItem) }
    }

    private fun viaProvider(wrapped: Any, mediaItem: Any): Uri? {
        val provider = unwrapProvider(wrapped)
        return runCatching { directUri(provider, mediaItem) }.getOrNull()
            ?: bindings.qualityEnumClasses
                .asSequence()
                .mapNotNull(::originalQuality)
                .firstNotNullOfOrNull { quality -> qualityUri(provider, mediaItem, quality) }
    }

    // Lazy providers (Component, ahtz) hand out the real provider from a().
    private fun unwrapProvider(provider: Any): Any {
        val inner = runCatching { provider.javaClass.getMethod("a").invoke(provider) }.getOrNull()
        return inner ?: provider
    }

    private fun directUri(provider: Any, mediaItem: Any): Uri? =
        provider.javaClass.methods
            .asSequence()
            .filter { method ->
                method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].isInstance(mediaItem) &&
                    Uri::class.java.isAssignableFrom(method.returnType)
            }
            .firstNotNullOfOrNull { method -> method.invoke(provider, mediaItem) as? Uri }

    private fun qualityUri(provider: Any, mediaItem: Any, quality: Any): Uri? =
        provider.javaClass.methods
            .asSequence()
            .filter { method ->
                method.parameterTypes.size == QUALITY_ARGS &&
                    method.parameterTypes[0].isInstance(mediaItem) &&
                    Uri::class.java.isAssignableFrom(method.returnType)
            }
            .firstNotNullOfOrNull { method ->
                runCatching { method.invoke(provider, mediaItem, quality, 0) as? Uri }.getOrNull()
            }

    private fun originalQuality(enumClass: String): Any? =
        runCatching {
                val type = Class.forName(enumClass)
                val bound =
                    bindings.qualityOriginalField?.let { field ->
                        runCatching { type.getField(field).get(null) }.getOrNull()
                    }
                bound ?: type.enumConstants?.firstOrNull { it?.toString() == "ORIGINAL" }
            }
            .getOrNull()

    private fun uriGetter(mediaItem: Any): Uri? =
        mediaItem.javaClass.methods
            .asSequence()
            .filter {
                it.parameterTypes.isEmpty() && Uri::class.java.isAssignableFrom(it.returnType)
            }
            .firstNotNullOfOrNull { method ->
                runCatching { method.invoke(mediaItem) as? Uri }.getOrNull()?.takeIf(::isNonEmpty)
            }

    private fun uriField(mediaItem: Any): Uri? =
        mediaItem.javaClass.declaredFields
            .asSequence()
            .filter { Uri::class.java.isAssignableFrom(it.type) }
            .firstNotNullOfOrNull { field ->
                runCatching {
                        field.isAccessible = true
                        field.get(mediaItem) as? Uri
                    }
                    .getOrNull()
                    ?.takeIf(::isNonEmpty)
            }

    private fun isNonEmpty(uri: Uri): Boolean = uri.toString().isNotEmpty()

    private fun classOrNull(name: String): Class<*>? =
        runCatching { Class.forName(name) }.getOrNull()

    private companion object {
        const val QUALITY_ARGS = 3
    }
}
