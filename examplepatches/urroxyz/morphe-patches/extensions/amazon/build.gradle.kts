extension { name = "extensions/amazon.mpe" }
android { namespace = "xyz.urro.amazon" }
configurations.configureEach { exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib") }
