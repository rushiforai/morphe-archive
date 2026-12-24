extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.badminton.extension"
}

dependencies {
    compileOnly("androidx.fragment:fragment:1.6.2")
    compileOnly("com.google.android.gms:play-services-auth:21.2.0")
    compileOnly("com.google.firebase:firebase-auth:23.1.0")
}
