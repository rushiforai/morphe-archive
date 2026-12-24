package app.morphe.extension.shared.patches.map

/** The Places grid scrolls positions 0 and 1 to the top header instead of past it. */
internal fun scrollPosition(position: Int): Int = if (position <= 1) 0 else position

internal fun scrollOffset(position: Int, offset: Int): Int = if (position <= 1) 0 else offset

internal fun isMapDelegateDescriptor(descriptor: String?): Boolean =
    descriptor?.endsWith("IGoogleMapDelegate") == true

/** Map sub-interfaces that hold binders but cannot take a location source. */
internal fun isRejectedBinderDescriptor(descriptor: String?): Boolean =
    descriptor != null && rejectedBinderParts.any { it in descriptor }

internal fun isCameraIdleDescriptor(descriptor: String?): Boolean =
    descriptor?.lowercase()?.contains("cameraidle") == true

/** Obfuscated classes have names of up to four letters; the SDK class keeps its own name. */
internal fun isCameraFactoryCandidate(className: String): Boolean {
    val simpleName = className.substringAfterLast('.')
    return simpleName.length <= MAX_OBFUSCATED_NAME || simpleName.endsWith("CameraUpdateFactory")
}

private const val MAX_OBFUSCATED_NAME = 4
private val rejectedBinderParts = listOf("UiSettings", "Projection", "Panorama", "LocationSource")
