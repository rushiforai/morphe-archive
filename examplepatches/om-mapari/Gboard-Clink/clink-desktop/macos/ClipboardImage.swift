import Foundation
import ImageIO
import UniformTypeIdentifiers

/// Converts between pasteboard images and the formats that the phone sends and accepts.
enum ClipboardImage {
    struct Format {
        let type: UTType
        let data: Data
    }

    // Keep these limits in sync with proto.rs.
    private static let maxSide = 16_384
    private static let maxPixels = 67_108_864

    /// Returns a PNG that fits the transfer limits. An image that is too large is scaled down.
    static func png(from data: Data, limit: Int) -> Data? {
        guard let source = CGImageSourceCreateWithData(data as CFData, nil),
              let size = pixelSize(source) else { return nil }
        let isPNG = CGImageSourceGetType(source) as String? == UTType.png.identifier
        let fits = max(size.width, size.height) <= maxSide && size.width * size.height <= maxPixels
        if isPNG, fits, data.count <= limit { return data }

        var side = max(size.width, size.height)
        if !fits {
            side = min(side, 8_192) // A square of this size is exactly the pixel limit.
        } else if isPNG {
            side /= 2
        }
        while side > 0 {
            guard let image = render(source, side: side), let png = encodePNG(image) else { return nil }
            if png.count <= limit { return png }
            side /= 2
        }
        return nil
    }

    /// Returns the pasteboard formats for an image from the phone, or nil if it does not decode to
    /// the declared type and size. Every image includes a PNG because few apps paste WebP.
    static func formats(for data: Data, mime: String, width: Int, height: Int) -> [Format]? {
        guard let type = UTType(mimeType: mime),
              let source = CGImageSourceCreateWithData(data as CFData, nil),
              CGImageSourceGetType(source) as String? == type.identifier,
              let size = pixelSize(source), size == (width, height),
              let image = render(source, side: max(width, height)) else { return nil }
        if type == .png { return [Format(type: .png, data: data)] }
        guard let png = encodePNG(image) else { return nil }
        return [Format(type: .png, data: png), Format(type: type, data: data)]
    }

    private static func pixelSize(_ source: CGImageSource) -> (width: Int, height: Int)? {
        guard let properties = CGImageSourceCopyPropertiesAtIndex(source, 0, nil) as? [CFString: Any],
              let width = properties[kCGImagePropertyPixelWidth] as? Int,
              let height = properties[kCGImagePropertyPixelHeight] as? Int,
              width > 0, height > 0 else { return nil }
        return (width, height)
    }

    /// Decodes with the EXIF rotation applied, because phone photos often rely on it.
    private static func render(_ source: CGImageSource, side: Int) -> CGImage? {
        CGImageSourceCreateThumbnailAtIndex(source, 0, [
            kCGImageSourceCreateThumbnailFromImageAlways: true,
            kCGImageSourceCreateThumbnailWithTransform: true,
            kCGImageSourceThumbnailMaxPixelSize: side,
        ] as CFDictionary)
    }

    private static func encodePNG(_ image: CGImage) -> Data? {
        let output = NSMutableData()
        guard let destination = CGImageDestinationCreateWithData(
            output, UTType.png.identifier as CFString, 1, nil
        ) else { return nil }
        CGImageDestinationAddImage(destination, image, nil)
        return CGImageDestinationFinalize(destination) ? output as Data : nil
    }
}
