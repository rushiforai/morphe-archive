extension {
    name = "extensions/all/microg.mpe"
}

android {
    namespace = "app.morphe.extension.microg"

    defaultConfig {
        minSdk = 26
    }

    buildTypes {
        release {
            // Mesmo padrão do extensions/openprime/shared: regras locais, sem depender do proguardFiles global.
            proguardFiles(projectDir.resolve("proguard-rules.pro").absolutePath)
        }
    }
}

dependencies {
    compileOnly(libs.annotation)
}
