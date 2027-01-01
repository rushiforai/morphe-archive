import AppKit
import CoreImage

final class ClinkApp: NSObject, NSApplicationDelegate, NSWindowDelegate {
    private let clipboard: Clipboard
    private let worker = DispatchQueue(label: "dev.cliplink.macos.sync")
    private let statusItem = NSStatusBar.system.statusItem(withLength: NSStatusItem.squareLength)
    private let menu = NSMenu()
    private let status = NSMenuItem()
    private let sync = NSMenuItem()
    private let pair = NSMenuItem()
    private var operation: CoreOperation?
    private var startPairingAfterStop = false
    private var resumeAfterPairing = false
    private var pairingWindow: NSWindow?
    private var savedPairing = false

    init(clipboard: Clipboard) {
        self.clipboard = clipboard
        super.init()
    }

    func applicationDidFinishLaunching(_ notification: Notification) {
        installMenu()
        switch clink_macos_pairing_saved() {
        case 1:
            savedPairing = true
            start(.sync)
        case 0:
            setStatus("Phone not paired")
        default:
            setStatus("Couldn’t read the saved pairing")
        }
    }

    func installMenu() {
        if let button = statusItem.button {
            button.image = NSImage(systemSymbolName: "clipboard", accessibilityDescription: "Gboard Clink")
            if button.image == nil { button.title = "Gboard Clink" }
        }
        menu.autoenablesItems = false
        status.isEnabled = false
        menu.addItem(status)
        menu.addItem(.separator())
        sync.action = #selector(toggleSync)
        sync.target = self
        menu.addItem(sync)
        pair.action = #selector(pairPhone)
        pair.target = self
        menu.addItem(pair)
        menu.addItem(.separator())
        let quit = NSMenuItem(title: "Quit Gboard Clink", action: #selector(NSApplication.terminate(_:)), keyEquivalent: "q")
        quit.target = NSApp
        menu.addItem(quit)
        statusItem.menu = menu
        updateActions()
    }

    func setStatus(_ text: String) {
        status.title = text
        statusItem.button?.toolTip = "Gboard Clink — \(text)"
    }

    private func updateActions() {
        let stopping = operation?.isCancelled == true
        sync.title = operation?.kind == .sync ? "Pause Sync" : "Start Sync"
        sync.isEnabled = savedPairing && operation?.kind != .pair && !stopping
        pair.title = savedPairing ? "Pair Another Phone…" : "Pair Phone…"
        pair.isEnabled = operation?.kind != .pair && !stopping
    }

    @objc private func toggleSync() {
        if let operation {
            operation.cancel()
            setStatus("Pausing sync…")
            updateActions()
        } else if savedPairing {
            start(.sync)
        }
    }

    @objc private func pairPhone() {
        if let operation {
            guard operation.kind == .sync else { return }
            startPairingAfterStop = true
            resumeAfterPairing = true
            operation.cancel()
            setStatus("Preparing to pair…")
            updateActions()
        } else {
            start(.pair)
        }
    }

    private func start(_ kind: CoreOperation.Kind) {
        setStatus(kind == .pair ? "Preparing pairing code…" : "Looking for phone…")
        let task = CoreOperation(kind: kind, clipboard: clipboard) { [weak self] event, text in
            self?.receive(event, text: text)
        }
        operation = task
        updateActions()
        let name = Host.current().localizedName ?? "Mac"
        worker.async {
            let completed = task.run(name: name)
            DispatchQueue.main.async { [weak self] in
                self?.finished(task, completed: completed)
            }
        }
    }

    private func receive(_ event: UInt32, text: String) {
        switch event {
        case UInt32(CLINK_EVENT_QR):
            guard let qr = pairingImage(link: text) else {
                operation?.cancel()
                showError("Gboard Clink couldn’t display the pairing code.")
                return
            }
            setStatus("Waiting for pairing")
            showPairingWindow(qr)
        case UInt32(CLINK_EVENT_WAITING):
            setStatus("Looking for phone…")
        case UInt32(CLINK_EVENT_CONNECTED):
            setStatus("Connected to \(text)")
        case UInt32(CLINK_EVENT_DISCONNECTED):
            setStatus("Connection lost. Reconnecting…")
        case UInt32(CLINK_EVENT_REVOKED):
            setStatus("Pairing removed by phone")
        case UInt32(CLINK_EVENT_ERROR):
            closePairingWindow()
            showError(text)
        default:
            break
        }
    }

    private func finished(_ task: CoreOperation, completed: Bool) {
        operation = nil
        savedPairing = clink_macos_pairing_saved() == 1
        closePairingWindow()
        if startPairingAfterStop {
            startPairingAfterStop = false
            start(.pair)
        } else if task.kind == .pair {
            let shouldSync = savedPairing && (resumeAfterPairing || completed)
            resumeAfterPairing = false
            if shouldSync {
                start(.sync)
            } else {
                setStatus(savedPairing ? "Sync paused" : "Phone not paired")
            }
        } else {
            if !completed {
                setStatus(savedPairing ? "Sync paused" : "Phone not paired")
            }
        }
        updateActions()
    }

    private func showPairingWindow(_ qr: NSImage) {
        let window = NSWindow(
            contentRect: NSRect(x: 0, y: 0, width: 360, height: 388),
            styleMask: [.titled, .closable],
            backing: .buffered,
            defer: false
        )
        window.title = "Pair a Phone"
        window.isReleasedWhenClosed = false
        window.delegate = self
        let instructions = NSTextField(labelWithString: "Scan from Gboard Clink Patches on your phone.")
        let expiry = NSTextField(labelWithString: "This code expires in two minutes.")
        let image = NSImageView(image: qr)
        let background = NSView()
        background.wantsLayer = true
        background.layer?.backgroundColor = NSColor.white.cgColor
        image.translatesAutoresizingMaskIntoConstraints = false
        background.addSubview(image)
        NSLayoutConstraint.activate([
            background.widthAnchor.constraint(equalToConstant: 304),
            background.heightAnchor.constraint(equalTo: background.widthAnchor),
            image.widthAnchor.constraint(equalToConstant: qr.size.width),
            image.heightAnchor.constraint(equalToConstant: qr.size.height),
            image.centerXAnchor.constraint(equalTo: background.centerXAnchor),
            image.centerYAnchor.constraint(equalTo: background.centerYAnchor),
        ])
        let stack = NSStackView(views: [instructions, background, expiry])
        stack.orientation = .vertical
        stack.alignment = .centerX
        stack.spacing = 12
        stack.translatesAutoresizingMaskIntoConstraints = false
        if let view = window.contentView {
            view.addSubview(stack)
            NSLayoutConstraint.activate([
                stack.centerXAnchor.constraint(equalTo: view.centerXAnchor),
                stack.centerYAnchor.constraint(equalTo: view.centerYAnchor),
            ])
        }
        pairingWindow = window
        window.center()
        window.makeKeyAndOrderFront(nil)
        activate()
    }

    private func closePairingWindow() {
        pairingWindow?.delegate = nil
        pairingWindow?.close()
        pairingWindow = nil
    }

    func windowWillClose(_ notification: Notification) {
        pairingWindow = nil
        operation?.cancel()
    }

    private func showError(_ text: String) {
        let alert = NSAlert()
        alert.messageText = "Gboard Clink"
        alert.informativeText = text
        activate()
        alert.runModal()
    }

    private func activate() {
        if #available(macOS 14, *) {
            NSApp.activate()
        } else {
            NSApp.activate(ignoringOtherApps: true)
        }
    }
}

func pairingImage(link: String) -> NSImage? {
    let filter = CIFilter(name: "CIQRCodeGenerator", parameters: [
        "inputMessage": Data(link.utf8),
        "inputCorrectionLevel": "M",
    ])
    guard let code = filter?.outputImage, code.extent.width > 0 else { return nil }
    let scale = floor(256 / code.extent.width)
    guard scale >= 1 else { return nil }
    let scaled = code.transformed(by: CGAffineTransform(scaleX: scale, y: scale))
    guard let image = CIContext().createCGImage(scaled, from: scaled.extent) else { return nil }
    return NSImage(cgImage: image, size: scaled.extent.size)
}
