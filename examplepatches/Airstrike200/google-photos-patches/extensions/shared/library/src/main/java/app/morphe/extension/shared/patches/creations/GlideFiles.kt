package app.morphe.extension.shared.patches.creations

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import app.morphe.extension.shared.Logger
import java.io.File
import java.io.FileOutputStream
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit

/**
 * Loads a creation through Photos' obfuscated Glide, which already knows how to fetch its media
 * models: first as the cached original file, then as a bitmap re-encoded to JPEG.
 */
internal class GlideFiles(private val bindings: CreationBindings) {
    fun load(context: Context, mediaItem: Any, uri: Uri?, out: File): Boolean =
        runCatching { loadOrFail(context, listOfNotNull(mediaItem, uri?.toString(), uri), out) }
            .onFailure { Logger.printInfo { "tryLoadWithGlide failed: $it" } }
            .getOrDefault(false)

    private fun loadOrFail(context: Context, models: List<Any>, out: File): Boolean {
        val manager = requestManager(context) ?: return false
        return loadAs(manager, builderMethod(manager, AS_FILE), models) { builder, model ->
            copyFile(builder, model, out)
        } ||
            loadAs(manager, builderMethod(manager, AS_BITMAP), models) { builder, model ->
                saveBitmap(builder, model, out)
            }
    }

    private fun requestManager(context: Context): Any? {
        val glide =
            bindings.glideClasses.firstNotNullOfOrNull { name ->
                runCatching { Class.forName(name) }.getOrNull()
            }
        val withContext = glide?.let(::withMethod)
        val manager = withContext?.let { method ->
            runCatching { method.invoke(null, context) }.getOrNull()
        }
        if (manager == null) {
            Logger.printInfo { "Glide request manager not found (glide=$glide, with=$withContext)" }
        }
        return manager
    }

    // Glide.with(Context): a static one-Context method not returning Glide itself, else e() or
    // with().
    private fun withMethod(glide: Class<*>): Method? =
        glide.methods.firstOrNull { method ->
            Modifier.isStatic(method.modifiers) &&
                method.parameterTypes.singleOrNull() == Context::class.java &&
                method.returnType != glide &&
                method.returnType != Void.TYPE
        }
            ?: listOf("e", "with").firstNotNullOfOrNull { name ->
                runCatching { glide.getMethod(name, Context::class.java) }.getOrNull()
            }

    private fun builderMethod(manager: Any, names: BuilderNames): Method? =
        runCatching { manager.javaClass.getMethod(names.obfuscated) }
            .recoverCatching { manager.javaClass.getMethod(names.plain) }
            .getOrNull()
            ?: manager.javaClass.methods.firstOrNull { method ->
                method.parameterTypes.isEmpty() &&
                    (method.name == names.obfuscated ||
                        method.returnType.simpleName == REQUEST_BUILDER)
            }

    private fun loadAs(
        manager: Any,
        asType: Method?,
        models: List<Any>,
        fetchInto: (Any, Any) -> Boolean,
    ): Boolean =
        asType != null &&
            models.any { model ->
                runCatching {
                        val builder = asType.invoke(manager)
                        builder != null && fetchInto(builder, model)
                    }
                    .onFailure { Logger.printDebug { "Glide ${asType.name}() failed: $it" } }
                    .getOrDefault(false)
            }

    private fun copyFile(builder: Any, model: Any, out: File): Boolean {
        val source = fetch(builder, model) as? File
        if (source == null || !source.exists() || source.length() == 0L) {
            return false
        }
        source.copyTo(out, overwrite = true, bufferSize = COPY_BUFFER_BYTES)
        return out.length() > 0
    }

    private fun saveBitmap(builder: Any, model: Any, out: File): Boolean {
        val bitmap = fetch(builder, model) as? Bitmap ?: return false
        FileOutputStream(out).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
        }
        return out.length() > 0
    }

    // builder.load(model).submit(MIN, MIN) waits for the full-size result.
    private fun fetch(builder: Any, model: Any): Any? {
        val load = loadMethod(builder, model) ?: return null
        val loaded = load.invoke(builder, model) ?: builder
        val submit =
            runCatching { loaded.javaClass.getMethod("u", INT, INT) }.getOrNull()
                ?: loaded.javaClass.methods.firstOrNull { method ->
                    method.parameterTypes.contentEquals(arrayOf(INT, INT)) &&
                        Future::class.java.isAssignableFrom(method.returnType)
                }
        val future = submit?.invoke(loaded, Int.MIN_VALUE, Int.MIN_VALUE) as? Future<*>
        return future?.get(FUTURE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
    }

    private fun loadMethod(builder: Any, model: Any): Method? {
        val chainable = { method: Method ->
            method.parameterTypes.size == 1 && method.returnType.isAssignableFrom(builder.javaClass)
        }
        return builder.javaClass.methods.firstOrNull { method ->
            chainable(method) &&
                method.parameterTypes[0].isAssignableFrom(model.javaClass) &&
                method.name in LOAD_METHODS
        }
            ?: builder.javaClass.methods.firstOrNull { method ->
                chainable(method) && method.parameterTypes[0] == Any::class.java
            }
    }

    private data class BuilderNames(val obfuscated: String, val plain: String)

    private companion object {
        const val FUTURE_TIMEOUT_SECONDS = 20L
        const val JPEG_QUALITY = 95
        const val COPY_BUFFER_BYTES = 16_384
        const val REQUEST_BUILDER = "meu"
        val INT: Class<Int> = Int::class.javaPrimitiveType ?: error("int has a primitive class")
        val AS_FILE = BuilderNames("d", "asFile")
        val AS_BITMAP = BuilderNames("b", "asBitmap")
        val LOAD_METHODS = setOf("k", "l", "i", "load")
    }
}
