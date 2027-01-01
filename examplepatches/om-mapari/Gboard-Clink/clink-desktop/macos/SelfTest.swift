import AppKit
import ImageIO
import UniformTypeIdentifiers

func runSelfTest() throws {
    func check(_ condition: @autoclosure () -> Bool, _ message: String) throws {
        if !condition() {
            throw NSError(domain: "ClinkSelfTest", code: 1, userInfo: [NSLocalizedDescriptionKey: message])
        }
    }

    let pasteboard = NSPasteboard.withUniqueName()
    defer { pasteboard.releaseGlobally() }
    let clipboard = Clipboard(pasteboard: pasteboard)
    let app = ClinkApp(clipboard: clipboard)
    app.installMenu()
    app.setStatus("Ready")
    try check(pairingImage(link: "clink://pair?v=1") != nil, "The pairing window could not render a QR code")

    let original = clipboard.sequence
    let local = "Mac café 🙂\nsecond line"
    pasteboard.clearContents()
    try check(pasteboard.setString(local, forType: .string), "Could not seed a test pasteboard")
    try check(clipboard.readText(limit: 256) == Array(local.utf8), "Unicode text did not round trip")
    try check(clipboard.readText(limit: 4).isEmpty, "Oversized text was read")
    try check(clipboard.writeText("stale", expected: original) == .changed, "A remote write overwrote a new local copy")

    let remote = "Phone café 🙂"
    try check(clipboard.writeText(remote, expected: clipboard.sequence) == .written(clipboard.sequence),
              "Writing a remote copy returned the wrong change count")
    try check(pasteboard.string(forType: .string) == remote, "The remote copy could not be pasted")
    try check(clipboard.readText(limit: 256).isEmpty, "A remote copy would be sent back to the phone")

    let privateItem = NSPasteboardItem()
    try check(privateItem.setString("private fixture", forType: .string), "Could not set a private test item")
    try check(privateItem.setData(Data(), forType: Clipboard.concealed), "Could not set a privacy marker")
    pasteboard.clearContents()
    try check(pasteboard.writeObjects([privateItem]), "Could not seed a private test item")
    try check(clipboard.readText(limit: 256).isEmpty, "Concealed text would be sent to the phone")

    try runImageSelfTest(pasteboard: pasteboard, clipboard: clipboard, check: check)
}

private func runImageSelfTest(
    pasteboard: NSPasteboard, clipboard: Clipboard, check: (@autoclosure () -> Bool, String) throws -> Void
) throws {
    let limit = 16 * 1024 * 1024
    let png = try testImage(width: 64, height: 48, type: .png)
    let tiff = try testImage(width: 64, height: 48, type: .tiff)
    let jpeg = try testImage(width: 64, height: 48, type: .jpeg)
    let rotated = try testImage(width: 64, height: 48, type: .jpeg, orientation: 6)

    func copy(_ contents: [(NSPasteboard.PasteboardType, Data)]) throws {
        let item = NSPasteboardItem()
        for (type, data) in contents {
            try check(item.setData(data, forType: type), "Could not set a test image")
        }
        pasteboard.clearContents()
        try check(pasteboard.writeObjects([item]), "Could not seed a test image")
    }

    try copy([(.png, png)])
    let copied = clipboard.readImage()
    try check(copied == png, "A copied screenshot was not read")
    try check(ClipboardImage.png(from: png, limit: limit) == png, "A PNG was changed before sending")
    try check(clipboard.readText(limit: 256).isEmpty, "A screenshot was read as text")

    try copy([(.tiff, tiff)])
    let converted = clipboard.readImage().flatMap { ClipboardImage.png(from: $0, limit: limit) }
    try check(pngSize(converted) == [64, 48], "A TIFF was not converted to PNG")

    try copy([(.png, png), (.string, Data("cell".utf8))])
    try check(clipboard.readImage() == nil, "An image replaced the text of a mixed copy")
    try copy([(.png, png), (Clipboard.concealed, Data())])
    try check(clipboard.readImage() == nil, "A concealed image would be sent to the phone")

    let noise = try testImage(width: 512, height: 256, type: .png, noise: true)
    let smaller = ClipboardImage.png(from: noise, limit: noise.count / 2)
    try check(pngSize(smaller) == [256, 128], "An image over the transfer limit was not scaled down")
    try check(ClipboardImage.png(from: Data("bad".utf8), limit: limit) == nil, "Invalid image data was accepted")

    let formats = ClipboardImage.formats(for: jpeg, mime: "image/jpeg", width: 64, height: 48) ?? []
    try check(formats.map(\.type) == [.png, .jpeg], "A JPEG from the phone has the wrong formats")
    try check(clipboard.writeImage(formats, expected: clipboard.sequence &- 1) == .changed,
              "A remote image overwrote a new local copy")
    try check(clipboard.writeImage(formats, expected: clipboard.sequence) == .written(clipboard.sequence),
              "Writing a remote image returned the wrong change count")
    try check(pngSize(pasteboard.data(forType: .png)) == [64, 48], "The remote image could not be pasted")
    try check(clipboard.readImage() == nil, "A remote image would be sent back to the phone")

    let upright = ClipboardImage.formats(for: rotated, mime: "image/jpeg", width: 64, height: 48)
    try check(pngSize(upright?.first?.data) == [48, 64], "The rotation of a phone photo was lost")
    try check(ClipboardImage.formats(for: jpeg, mime: "image/png", width: 64, height: 48) == nil,
              "An image with the wrong type was accepted")
    try check(ClipboardImage.formats(for: png, mime: "image/png", width: 65, height: 48) == nil,
              "An image with the wrong size was accepted")
}

private func testImage(
    width: Int, height: Int, type: UTType, orientation: Int = 1, noise: Bool = false
) throws -> Data {
    let failure = NSError(domain: "ClinkSelfTest", code: 2, userInfo: [
        NSLocalizedDescriptionKey: "Could not make a test image",
    ])
    var state: UInt32 = 1
    var pixels = (0..<(width * height * 4)).map { index -> UInt8 in
        if index % 4 == 3 { return 255 }
        guard noise else { return UInt8(truncatingIfNeeded: index) }
        state = state &* 1_664_525 &+ 1_013_904_223
        return UInt8(state >> 24)
    }
    let output = NSMutableData()
    guard let context = CGContext(
        data: &pixels, width: width, height: height, bitsPerComponent: 8, bytesPerRow: width * 4,
        space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue
    ), let image = context.makeImage(), let destination = CGImageDestinationCreateWithData(
        output, type.identifier as CFString, 1, nil
    ) else { throw failure }
    CGImageDestinationAddImage(destination, image, [
        kCGImagePropertyOrientation: orientation,
    ] as CFDictionary)
    guard CGImageDestinationFinalize(destination) else { throw failure }
    return output as Data
}

private func pngSize(_ data: Data?) -> [Int]? {
    guard let data, let image = NSBitmapImageRep(data: data) else { return nil }
    return [image.pixelsWide, image.pixelsHigh]
}
