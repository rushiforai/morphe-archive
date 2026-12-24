package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Build
import android.util.Size
import android.widget.ImageView
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.LocalCreationDownloader
import app.morphe.extension.shared.requests.TrustedGoogleMedia
import java.io.File
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit

/**
 * Small preview images for media items: the device first, then Photos' own image loader, then HTTP.
 */
internal object ThumbnailLoader {
    private const val GLIDE_EDGE_PX = 128

    @JvmStatic
    fun fetch(context: Context?, url: String?, account: StorageScanner.AccountInfo?): Bitmap? {
        val ctx = context ?: Utils.getContext()
        if (ctx == null || url.isNullOrBlank()) {
            return null
        }
        val local = if (LocalThumbnails.isLocal(url)) LocalThumbnails.load(ctx, url) else null
        return local
            ?: GlideBridge.thumbnail(ctx, url, GLIDE_EDGE_PX)
            ?: HttpThumbnail.fetch(ctx, url, account)
    }
}

private fun rgb565(): BitmapFactory.Options =
    BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.RGB_565 }

private object LocalThumbnails {
    private const val EDGE_PX = 384
    private const val MIN_HALF_EDGE_PX = 192
    private const val FILE_SCHEME = "file://"
    private const val CONTENT_SCHEME = "content://"

    fun isLocal(url: String): Boolean =
        url.startsWith(CONTENT_SCHEME) || url.startsWith(FILE_SCHEME) || url.startsWith("/")

    fun load(context: Context, url: String): Bitmap? =
        runCatching {
                if (url.startsWith(CONTENT_SCHEME)) {
                    fromContent(context, Uri.parse(url))
                } else {
                    fromFile(if (url.startsWith(FILE_SCHEME)) Uri.parse(url).path else url)
                }
            }
            .getOrNull()

    private fun fromContent(context: Context, uri: Uri): Bitmap? {
        val system =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                        context.contentResolver.loadThumbnail(uri, Size(EDGE_PX, EDGE_PX), null)
                    }
                    .getOrNull()
            } else {
                null
            }
        return system
            ?: runCatching {
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, rgb565())
                    }
                }
                .getOrNull()
    }

    private fun fromFile(path: String?): Bitmap? {
        val file = path?.let(::File)?.takeIf { it.exists() && it.canRead() } ?: return null
        val system =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                        ThumbnailUtils.createImageThumbnail(file, Size(EDGE_PX, EDGE_PX), null)
                    }
                    .getOrNull()
            } else {
                null
            }
        return system ?: decodeSampled(file.path)
    }

    private fun decodeSampled(path: String): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null
        }
        val options =
            rgb565().apply { inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight) }
        return BitmapFactory.decodeFile(path, options)
    }

    private fun sampleSize(width: Int, height: Int): Int =
        generateSequence(1) { it * 2 }
            .first { height / 2 / it < MIN_HALF_EDGE_PX || width / 2 / it < MIN_HALF_EDGE_PX }
}

private object HttpThumbnail {
    private const val UNAUTHORIZED = 401
    private const val FORBIDDEN = 403

    fun fetch(context: Context, url: String, account: StorageScanner.AccountInfo?): Bitmap? =
        runCatching {
                val connection = open(context, url.replace("=s0-d", "=s140-c"), account)
                try {
                    connection.inputStream.use { BitmapFactory.decodeStream(it, null, rgb565()) }
                } finally {
                    connection.disconnect()
                }
            }
            .getOrNull()

    private fun open(context: Context, url: String, account: StorageScanner.AccountInfo?) =
        TrustedGoogleMedia.open(url, null).let { first ->
            val status = first.responseCode
            if (account != null && (status == UNAUTHORIZED || status == FORBIDDEN)) {
                first.disconnect()
                val token = LocalCreationDownloader.getAuthToken(context, account.accountName)
                TrustedGoogleMedia.open(url, token)
            } else {
                first
            }
        }
}

/**
 * Reaches Photos' obfuscated Glide by shape (method signatures), since its names change per build.
 */
private object GlideBridge {
    private const val FUTURE_TIMEOUT_SECONDS = 8L
    private val MANAGER_LOADERS = listOf("l", "m", "j", "load")
    private val BUILDER_LOADERS = listOf("k", "l", "m", "load")
    private val NOT_LOADERS = setOf("equals", "e", "d", "a", "c", "b")

    @Suppress("SpreadOperator") // resolved once, from a short list
    private val singleton: Method? by lazy {
        ToolkitBindings.candidates(
                ToolkitBindings.getGlideSingletonClass(),
                *ToolkitMappings.GLIDE_SINGLETON_CLASSES,
            )
            .firstNotNullOfOrNull { name ->
                runCatching { Class.forName(name).getMethod("e", Context::class.java) }
                    .getOrNull()
                    ?.also { Logger.printInfo { "Resolved Glide singleton via: $name" } }
            }
    }

    fun thumbnail(context: Context, url: String, edgePx: Int): Bitmap? {
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return null
        }
        val manager = singleton?.let { runCatching { it.invoke(null, context) }.getOrNull() }
        val request = manager?.let { requestFor(it, url) }
        return request?.let { submit(it, edgePx) }
    }

    private fun requestFor(manager: Any, url: String): Any? {
        val model: Any =
            if (url.startsWith("content://") || url.startsWith("file://")) Uri.parse(url) else url
        return load(manager, methodsNamed(manager, MANAGER_LOADERS), model)
            ?: bareBuilder(manager)?.let { load(it, methodsNamed(it, BUILDER_LOADERS), model) }
            ?: load(manager, scannedLoaders(manager), model)
    }

    private fun methodsNamed(target: Any, names: List<String>): Sequence<Method> =
        names.asSequence().flatMap { name -> target.javaClass.methods.filter { it.name == name } }

    private fun scannedLoaders(manager: Any): Sequence<Method> =
        manager.javaClass.methods.asSequence().filter {
            val returned = it.returnType
            it.name !in NOT_LOADERS &&
                returned != Void.TYPE &&
                !returned.isPrimitive &&
                returned != Any::class.java &&
                returned != java.lang.Boolean::class.java
        }

    private fun load(target: Any, methods: Sequence<Method>, model: Any): Any? =
        methods
            .filter { m ->
                val type = m.parameterTypes.singleOrNull()
                type != null && (type == Any::class.java || type.isInstance(model))
            }
            .firstNotNullOfOrNull { m -> invoke(target, m, model)?.takeIf(::usable) }

    private fun invoke(target: Any, method: Method, vararg args: Any): Any? =
        runCatching {
                method.isAccessible = true
                method.invoke(target, *args)
            }
            .getOrNull()

    private fun bareBuilder(manager: Any): Any? {
        val methods = manager.javaClass.methods.asSequence()
        val typed =
            methods
                .filter {
                    it.parameterTypes.singleOrNull() == Class::class.java &&
                        !it.returnType.isPrimitive
                }
                .flatMap { m ->
                    sequenceOf(Bitmap::class.java, Drawable::class.java).mapNotNull {
                        invoke(manager, m, it)
                    }
                }
        val untyped =
            methods
                .filter {
                    it.parameterCount == 0 &&
                        !it.returnType.isPrimitive &&
                        it.returnType != Any::class.java &&
                        it.returnType != Void.TYPE
                }
                .mapNotNull { invoke(manager, it) }
        return (typed + untyped).firstOrNull(::acceptsImageView)
    }

    private fun usable(builder: Any): Boolean = acceptsImageView(builder) && isModelSet(builder)

    private fun acceptsImageView(builder: Any): Boolean =
        transcodesToImage(builder) &&
            builder.javaClass.methods.any { m ->
                m.parameterTypes.singleOrNull()?.let(ImageView::class.java::isAssignableFrom) ==
                    true
            }

    private fun hierarchy(target: Any): Sequence<Class<*>> =
        generateSequence<Class<*>>(target.javaClass) { it.superclass }
            .takeWhile { it != Any::class.java }

    private fun booleanFields(target: Any): Sequence<Field> =
        hierarchy(target)
            .flatMap { it.declaredFields.asSequence() }
            .filter { it.type == java.lang.Boolean.TYPE }

    private fun readBoolean(field: Field, target: Any): Boolean =
        runCatching {
                field.isAccessible = true
                field.getBoolean(target)
            }
            .getOrDefault(false)

    private fun isModelSet(builder: Any): Boolean {
        // Glide sets one flag once a model is loaded; its field name changes, so any set flag
        // counts.
        val named =
            hierarchy(builder)
                .mapNotNull { runCatching { it.getDeclaredField("H") }.getOrNull() }
                .firstOrNull { it.type == java.lang.Boolean.TYPE }
        return if (named != null) {
            readBoolean(named, builder)
        } else {
            booleanFields(builder).any { readBoolean(it, builder) }
        }
    }

    private fun transcodesToImage(builder: Any): Boolean {
        // A builder that targets a File can never produce an image.
        val verdicts =
            hierarchy(builder)
                .flatMap { it.declaredFields.asSequence() }
                .filter { it.type == Class::class.java }
                .mapNotNull {
                    runCatching {
                            it.isAccessible = true
                            it.get(builder) as? Class<*>
                        }
                        .getOrNull()
                }
                .mapNotNull { target ->
                    when {
                        File::class.java.isAssignableFrom(target) -> false
                        Bitmap::class.java.isAssignableFrom(target) ||
                            Drawable::class.java.isAssignableFrom(target) -> true
                        else -> null
                    }
                }
                .firstOrNull()
        return verdicts ?: true
    }

    private fun submit(request: Any, edgePx: Int): Bitmap? =
        runCatching {
                val submitter =
                    request.javaClass.methods.firstOrNull {
                        it.parameterTypes.contentEquals(
                            arrayOf(Int::class.java, Int::class.java)
                        ) && Future::class.java.isAssignableFrom(it.returnType)
                    }
                val future = submitter?.let { invoke(request, it, edgePx, edgePx) } as? Future<*>
                toBitmap(future?.get(FUTURE_TIMEOUT_SECONDS, TimeUnit.SECONDS), edgePx)
            }
            .onFailure { Logger.printInfo { "Glide thumbnail failed: ${it.cause ?: it}" } }
            .getOrNull()

    private fun toBitmap(result: Any?, edgePx: Int): Bitmap? =
        when (result) {
            is Bitmap -> result
            is BitmapDrawable -> result.bitmap
            is Drawable -> draw(result, edgePx)
            else -> null
        }

    private fun draw(drawable: Drawable, edgePx: Int): Bitmap {
        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: edgePx
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: edgePx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        drawable.setBounds(0, 0, width, height)
        drawable.draw(Canvas(bitmap))
        return bitmap
    }
}
