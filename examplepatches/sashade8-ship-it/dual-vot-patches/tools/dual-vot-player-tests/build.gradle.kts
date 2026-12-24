plugins {
    java
}

repositories {
    // Google's Maven Central mirror avoids rate limits from shared CI runners.
    maven {
        url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
    }
    mavenCentral()
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    // The legacy event fixture uses the real Kotlin observer types.
    testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.0")
}

sourceSets.main {
    java {
        setSrcDirs(listOf("../../extensions/youtube/src/main/java"))
        include("app/morphe/extension/youtube/patches/voiceovertranslation/yandex/YandexPlayerEvents.java")
    }
}

tasks.test {
    useJUnit()
}
