package app.morphe.extension.shared.patches.storyfonts

import app.morphe.extension.shared.Logger
import java.lang.reflect.AccessibleObject
import java.lang.reflect.Field
import java.lang.reflect.Method

/**
 * Member names StoryFontsAndMemoriesPatch binds at build time, with current builds' names as
 * defaults.
 */
internal data class FontBindings(
    val renderTargetMethod: String,
    val nameField: String,
    val weightField: String,
    val italicField: String,
)

/**
 * Reads Photos' Skottie render model (bgqv) and font descriptor (bgwh), caching members per class.
 */
internal class StoryRenderModel(private val bindings: FontBindings) {
    @Volatile private var targetGetter: CachedMember<Method>? = null
    @Volatile private var descriptorFields: CachedMember<DescriptorFields>? = null

    fun target(renderModel: Any?): RenderTarget {
        val value = renderModel?.let { model ->
            runCatching { targetMethod(model.javaClass).invoke(model)?.toString() }
                .onFailure {
                    Logger.printDebug { "Could not read the render target: ${it.message}" }
                }
                .getOrNull()
        }
        return if (value == THUMB) RenderTarget.THUMB else RenderTarget.STORY
    }

    /** The descriptor's font; throws when the bound fields are missing. */
    fun request(descriptor: Any?): FontRequest {
        if (descriptor == null) {
            return FontRequest(null, NORMAL_WEIGHT, false)
        }
        val fields = fieldsOf(descriptor.javaClass)
        return FontRequest(
            fields.name.get(descriptor) as? String,
            fields.weight.getInt(descriptor),
            fields.italic.getBoolean(descriptor),
        )
    }

    private fun targetMethod(type: Class<*>): Method =
        targetGetter?.takeIf { it.owner == type }?.member
            ?: accessible(type.getMethod(bindings.renderTargetMethod)).also { method ->
                targetGetter = CachedMember(type, method)
            }

    private fun fieldsOf(type: Class<*>): DescriptorFields =
        descriptorFields?.takeIf { it.owner == type }?.member
            ?: DescriptorFields(
                    accessible(type.getField(bindings.nameField)),
                    accessible(type.getField(bindings.weightField)),
                    accessible(type.getField(bindings.italicField)),
                )
                .also { fields -> descriptorFields = CachedMember(type, fields) }

    private fun <T : AccessibleObject> accessible(member: T): T {
        member.isAccessible = true
        return member
    }

    private data class CachedMember<T>(val owner: Class<*>, val member: T)

    private data class DescriptorFields(val name: Field, val weight: Field, val italic: Field)

    private companion object {
        const val THUMB = "THUMB"
        const val NORMAL_WEIGHT = 400
    }
}
