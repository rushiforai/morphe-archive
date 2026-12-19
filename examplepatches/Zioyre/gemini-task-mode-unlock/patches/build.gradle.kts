import java.util.zip.ZipFile

group = "dev.zioyre.geminipatches"

patches {
    about {
        name = "Gemini Task Mode Unlock"
        description = "Unlocks the Gemini Task mode / Chat-Task switcher in the Google app (AGSA) when Google does not deliver the regional feature gates. Targets com.google.android.googlequicksearchbox 17.82.15.ve.arm64."
        source = "git@github.com:Zioyre/gemini-task-mode-unlock.git"
        author = "Zioyre"
        contact = "https://github.com/Zioyre/gemini-task-mode-unlock/issues"
        website = "https://github.com/Zioyre/gemini-task-mode-unlock"
        license = "GPLv3"
    }
}

dependencies {
    testImplementation(libs.junit)
}

tasks {
    matching { it.name == "buildAndroid" }.configureEach {
        doLast {
            val mpp = layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile
            check(mpp.isFile) { "Expected Android patch bundle at $mpp" }
            ZipFile(mpp).use { zip ->
                check(zip.getEntry("classes.dex") != null) {
                    "Android patch bundle $mpp is missing classes.dex (Morphe Manager requires it)"
                }
            }
        }
    }
}
