tasks.register<Exec>("setupTools") {
    description = "Fetch and verify the pinned official Morphe Desktop release."
    commandLine("bash", "scripts/setup-tools.sh")
}
