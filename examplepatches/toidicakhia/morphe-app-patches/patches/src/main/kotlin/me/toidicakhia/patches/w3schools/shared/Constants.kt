// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/shared/Constants.kt
package me.toidicakhia.patches.w3schools.shared

import me.toidicakhia.patches.shared.Constants.W3SCHOOLS_COMPATIBILITY

object Constants {
    const val W3S_PACKAGE_NAME = "com.w3schools.app.prod"
    const val W3S_SIGNATURE_SHA1 = "30e99cb56f09534acd558f3427bbd15e57dc0db1"

    const val CHUNKS_PREFIX = "assets/public/_next/static/chunks/"
    const val IDENT = """[A-Za-z_${'$'}][\w${'$'}]*"""

    const val CATEGORY_LEARNING = "Learning"
    const val CATEGORY_INTERFACE = "Interface"
    const val CATEGORY_PRIVACY = "Privacy"
    const val CATEGORY_SYSTEM = "System"
    const val CATEGORY_INTEGRATIONS = "Integrations"

    val CATEGORY_ORDER: List<String> = listOf(
        CATEGORY_LEARNING,
        CATEGORY_INTERFACE,
        CATEGORY_PRIVACY,
        CATEGORY_SYSTEM,
        CATEGORY_INTEGRATIONS,
    )

    val COMPATIBILITY_W3SCHOOLS = W3SCHOOLS_COMPATIBILITY
}
