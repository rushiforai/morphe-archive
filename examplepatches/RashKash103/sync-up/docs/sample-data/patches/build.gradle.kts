group = "app.syncup.docs"

patches {
    about {
        name = "Sync Up sample data"
        description = "For the documentation's screenshots only: lets a local proxy stand in for Reddit"
        source = "git@github.com:RashKash103/sync-up.git"
        author = "RashKash103"
        contact = "https://github.com/RashKash103/sync-up/issues"
        website = "https://github.com/RashKash103/sync-up"
        license = "GPLv3. See the LICENSE and NOTICE files of the repository."
    }
}

dependencies {
    implementation(libs.morphe.patches.library)
}
