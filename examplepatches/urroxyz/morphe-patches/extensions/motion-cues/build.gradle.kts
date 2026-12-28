extension { name = "extensions/motion-cues.mpe" }
android { namespace = "xyz.urro.motioncues" }
configurations.configureEach { exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib") }
