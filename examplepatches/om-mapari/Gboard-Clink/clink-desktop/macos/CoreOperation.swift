import Foundation

final class CoreOperation {
    enum Kind {
        case pair
        case sync
    }

    let kind: Kind
    private let clipboard: Clipboard
    private let onEvent: (UInt32, String) -> Void
    private let lock = NSLock()
    private var cancelled = false

    init(kind: Kind, clipboard: Clipboard, onEvent: @escaping (UInt32, String) -> Void) {
        self.kind = kind
        self.clipboard = clipboard
        self.onEvent = onEvent
    }

    func cancel() {
        lock.lock()
        cancelled = true
        lock.unlock()
    }

    var isCancelled: Bool {
        lock.lock()
        defer { lock.unlock() }
        return cancelled
    }

    func run(name: String) -> Bool {
        let context = UInt(bitPattern: Unmanaged.passUnretained(self).toOpaque())
        return withExtendedLifetime(self) {
            name.withCString { clink_macos_run(kind == .pair, $0, context, Self.callbacks) }
        }
    }

    private static func operation(_ context: UInt) -> CoreOperation {
        Unmanaged<CoreOperation>.fromOpaque(UnsafeRawPointer(bitPattern: context)!)
            .takeUnretainedValue()
    }

    private static let callbacks = ClinkCallbacks(
        cancelled: { context in CoreOperation.operation(context).isCancelled },
        event: { context, event, bytes, length in
            let task = CoreOperation.operation(context)
            let text = String(decoding: UnsafeBufferPointer(start: bytes, count: length), as: UTF8.self)
            DispatchQueue.main.async {
                if !task.isCancelled {
                    task.onEvent(event, text)
                }
            }
        },
        sequence: { context in
            let task = CoreOperation.operation(context)
            return DispatchQueue.main.sync { task.clipboard.sequence }
        },
        read_text: { context, output, capacity in
            let task = CoreOperation.operation(context)
            let data = DispatchQueue.main.sync {
                task.isCancelled ? [] : task.clipboard.readText(limit: capacity)
            }
            return data.withUnsafeBufferPointer { bytes in
                if let start = bytes.baseAddress, !bytes.isEmpty {
                    output.update(from: start, count: bytes.count)
                }
                return bytes.count
            }
        },
        write_text: { context, bytes, length, expected, sequence in
            let task = CoreOperation.operation(context)
            let text = String(decoding: UnsafeBufferPointer(start: bytes, count: length), as: UTF8.self)
            let result = DispatchQueue.main.sync {
                task.isCancelled ? Clipboard.WriteResult.changed :
                    task.clipboard.writeText(text, expected: expected)
            }
            return report(result, to: sequence)
        },
        read_image: { context, output, capacity in
            let task = CoreOperation.operation(context)
            let copied = DispatchQueue.main.sync {
                task.isCancelled ? nil : task.clipboard.readImage()
            }
            // Encode on this worker thread so a large screenshot does not block the menu.
            guard let copied, let png = ClipboardImage.png(from: copied, limit: capacity) else {
                return 0
            }
            png.copyBytes(to: output, count: png.count)
            return png.count
        },
        write_image: { context, bytes, length, mime, width, height, expected, sequence in
            let task = CoreOperation.operation(context)
            guard let formats = ClipboardImage.formats(
                for: Data(bytes: bytes, count: length), mime: String(cString: mime),
                width: Int(width), height: Int(height)
            ) else {
                return -2
            }
            let result = DispatchQueue.main.sync {
                task.isCancelled ? Clipboard.WriteResult.changed :
                    task.clipboard.writeImage(formats, expected: expected)
            }
            return report(result, to: sequence)
        }
    )

    private static func report(
        _ result: Clipboard.WriteResult, to sequence: UnsafeMutablePointer<UInt32>
    ) -> Int32 {
        switch result {
        case .written(let updated):
            sequence.pointee = updated
            return 0
        case .changed:
            return 1
        case .failed:
            return -1
        }
    }
}
