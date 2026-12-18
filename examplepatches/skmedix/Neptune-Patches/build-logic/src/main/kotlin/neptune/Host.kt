package neptune

private val os = System.getProperty("os.name")

val isWindows = os.startsWith("Windows")

/** On Windows, python3 is the Microsoft Store stub; the real interpreter is python. */
val python = if (isWindows) "python" else "python3"

/** The folder of the hermes-compiler npm package that holds this host's hermesc (macOS's is universal). */
val hermescFolder = when {
    isWindows -> "win64-bin"
    os.startsWith("Mac") -> "osx-bin"
    else -> "linux64-bin"
}

val hermescName = if (isWindows) "hermesc.exe" else "hermesc"
