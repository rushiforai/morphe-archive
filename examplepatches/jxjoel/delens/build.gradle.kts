// The settings plugin wires the patch and extension modules.
// These constraints apply to the patching JVM. The installed Morphe host supplies its own libraries.
project(":patches") {
    pluginManager.withPlugin("java") {
        dependencies {
            constraints {
                for (module in listOf("bcprov", "bcutil", "bcpkix")) {
                    add("runtimeOnly", "org.bouncycastle:$module-jdk18on:1.86")
                }
                add("runtimeOnly", "com.google.guava:guava:33.7.2-jre")
            }
        }
    }
}
