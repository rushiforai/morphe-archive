plugins {
    java
}

repositories {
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
