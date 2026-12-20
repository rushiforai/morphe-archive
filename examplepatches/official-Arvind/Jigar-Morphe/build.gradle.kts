plugins {
    alias(libs.plugins.spotless)
}

spotless {
    val excludedFromHeaders = arrayOf("**/build/**") + providers
        .fileContents(layout.projectDirectory.file("spotless/header-exempt.txt"))
        .asText.get()
        .lines()
        .map { it.trim() }
        .filter { it.isNotBlank() && !it.startsWith("#") }

    kotlin {
        target("patches/**/*.kt")
        targetExclude(*excludedFromHeaders)
        licenseHeaderFile("spotless/copyright-kotlin.txt", "(package |@file:)")
    }

    java {
        target("extensions/**/*.java")
        targetExclude(*excludedFromHeaders)
        licenseHeaderFile("spotless/copyright-block.txt", "(package|import) ")
    }
}
