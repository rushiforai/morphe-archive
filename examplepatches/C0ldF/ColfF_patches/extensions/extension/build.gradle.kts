extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"
}

dependencies {
    // Hidden API bypass used by PairIpSpoofHelper to reach ActivityThread/
    // ServiceManager internals on Android P+ (as in rushiforai/morphe-patches).
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:4.3")
}
