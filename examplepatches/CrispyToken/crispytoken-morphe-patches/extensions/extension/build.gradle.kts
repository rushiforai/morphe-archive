extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.crispytoken.extension"
}

dependencies {
    // Compile-time-only stubs of REDCON's obfuscated game classes (o3.z0, c1.a, mojo.*, ...).
    // The fort-mod-loader code references them by their real dex names; the actual game
    // classes satisfy those references at runtime. Never packaged into the .mpe.
    compileOnly(project(":redcon-stubs"))
}
