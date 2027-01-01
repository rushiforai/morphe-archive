import AppKit

let application = NSApplication.shared
application.setActivationPolicy(.accessory)
if CommandLine.arguments.dropFirst().first == "--self-test" {
    do {
        try runSelfTest()
        print("macOS menu, pairing QR, private pasteboard, and image checks passed.")
        exit(EXIT_SUCCESS)
    } catch {
        fputs("macOS self-test failed: \(error.localizedDescription)\n", stderr)
        exit(EXIT_FAILURE)
    }
}

let delegate = ClinkApp(clipboard: Clipboard(pasteboard: .general))
application.delegate = delegate
withExtendedLifetime(delegate) { application.run() }
