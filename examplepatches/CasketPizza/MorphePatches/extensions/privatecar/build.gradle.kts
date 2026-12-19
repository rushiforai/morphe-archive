extension { name = "extensions/privatecar.mpe" }
dependencies { compileOnly(project(":extensions:privatecar:stub")) }
android {
    namespace = "local.privatecar"
    defaultConfig { minSdk = 32 }
}
