extension {
    name = "extensions/twitch.mpe"
}

android {
    namespace = "io.github.luckylunch6727.twitch.extension"
}

dependencies {
    compileOnly(project(":extensions:twitch:stub"))
}
