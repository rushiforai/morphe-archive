use std::io::{self, Cursor, Write};
use std::slice;

use image::codecs::{bmp::BmpDecoder, png::PngEncoder};
use image::{
    DynamicImage, ImageDecoder, ImageEncoder, ImageFormat, ImageReader, Limits, RgbaImage,
};
use windows::core::w;
use windows::Win32::System::Memory::GlobalSize;

use super::{
    clipboard_data, has_format, is_private, register_format, write_formats, Clipboard,
    LockedMemory, MovableMemory,
};
use crate::proto::{MAX_IMAGE_BYTES, MAX_IMAGE_PIXELS, MAX_IMAGE_SIDE};

const DIB: u32 = 8; // CF_DIB
const DIB_V5: u32 = 17; // CF_DIBV5
const DIB_V5_HEADER_SIZE: usize = 124;
const DIB_LIMIT: usize = MAX_IMAGE_PIXELS as usize * 4 + 64 * 1024;
const PNG_LIMIT: usize = MAX_IMAGE_BYTES as usize;
const DECODE_LIMIT: u64 = MAX_IMAGE_PIXELS * 8;

pub(crate) fn read_image() -> io::Result<Option<Vec<u8>>> {
    {
        let _clipboard = Clipboard::open(None)?;
        if is_private()? {
            return Ok(None);
        }
        for png in [w!("PNG"), w!("image/png")] {
            if let Some(bytes) = copy_format(register_format(png)?, PNG_LIMIT)? {
                if png_dimensions(&bytes).is_some_and(valid_dimensions) {
                    return Ok(Some(bytes));
                }
            }
        }
    }

    // Windows can synthesize a DIB for legacy bitmap sources. Decode after
    // closing the clipboard so another application can still copy while we work.
    for format in [DIB_V5, DIB] {
        let bytes = {
            let _clipboard = Clipboard::open(None)?;
            if is_private()? {
                return Ok(None);
            }
            copy_format(format, DIB_LIMIT)?
        };
        if let Some(bytes) = bytes {
            if let Ok(image) = decode_dib(&bytes) {
                if let Ok(png) = encode_png(&image.into_rgba8()) {
                    return Ok(Some(png));
                }
            }
        }
    }
    Ok(None)
}

pub(crate) fn write_image(
    bytes: &[u8],
    mime: &str,
    width: u32,
    height: u32,
    expected_sequence: u32,
) -> io::Result<u32> {
    let image = decode_wire_image(bytes, mime, (width, height))?;
    let mut rgba = image.into_rgba8();
    let png = if mime == "image/png" {
        Some(MovableMemory::copy_from(bytes)?)
    } else {
        // Some devices produce a JPEG or GIF whose PNG representation exceeds
        // the transfer limit. The Windows bitmap is still available to paste.
        encode_png(&rgba)
            .ok()
            .map(|png| MovableMemory::copy_from(&png))
            .transpose()?
    };
    let header = dib_v5_header(width, height, rgba.as_raw().len() as u32);
    for pixel in rgba.as_chunks_mut::<4>().0 {
        pixel.swap(0, 2); // RGBA to Win32 BGRA.
    }
    let bitmap = MovableMemory::copy_from_parts(&[&header, rgba.as_raw()])?;
    let mut formats = vec![(DIB_V5, bitmap)];
    if let Some(png) = png {
        formats.push((register_format(w!("PNG"))?, png));
    }

    write_formats(&mut formats, expected_sequence)
}

fn copy_format(format: u32, max_bytes: usize) -> io::Result<Option<Vec<u8>>> {
    if !has_format(format) {
        return Ok(None);
    }
    let memory = clipboard_data(format)?;
    // SAFETY: The caller has the clipboard open. These bitmap and PNG formats
    // are backed by an HGLOBAL rather than a GDI bitmap handle.
    let size = unsafe { GlobalSize(memory) };
    if size == 0 || size > max_bytes {
        return Ok(None);
    }
    let locked = LockedMemory::new(memory)?;
    // SAFETY: The allocation was validated and remains locked for the copy.
    Ok(Some(
        unsafe { slice::from_raw_parts(locked.ptr.cast::<u8>().as_ptr(), size) }.to_vec(),
    ))
}

fn png_dimensions(bytes: &[u8]) -> Option<(u32, u32)> {
    if !bytes.starts_with(b"\x89PNG\r\n\x1a\n\x00\x00\x00\x0dIHDR") {
        return None;
    }
    let width = u32::from_be_bytes(bytes.get(16..20)?.try_into().ok()?);
    let height = u32::from_be_bytes(bytes.get(20..24)?.try_into().ok()?);
    Some((width, height))
}

fn valid_dimensions((width, height): (u32, u32)) -> bool {
    width != 0
        && height != 0
        && width <= MAX_IMAGE_SIDE
        && height <= MAX_IMAGE_SIDE
        && u64::from(width) * u64::from(height) <= MAX_IMAGE_PIXELS
}

fn decoder_limits() -> Limits {
    let mut limits = Limits::default();
    limits.max_image_width = Some(MAX_IMAGE_SIDE);
    limits.max_image_height = Some(MAX_IMAGE_SIDE);
    limits.max_alloc = Some(DECODE_LIMIT);
    limits
}

fn decode_dib(bytes: &[u8]) -> io::Result<DynamicImage> {
    let field = |offset| {
        bytes
            .get(offset..offset + 4)
            .and_then(|field| field.try_into().ok())
            .map(u32::from_le_bytes)
    };
    if let Some(header @ (108 | 124)) = field(0) {
        if field(16) == Some(3) && field(32) == Some(0) {
            // The RGB masks in these packed headers are already inside the DIB
            // header. Supply the pixel offset explicitly to the BMP decoder.
            let mut bmp = Vec::with_capacity(bytes.len() + 14);
            bmp.extend_from_slice(b"BM");
            bmp.extend_from_slice(&((bytes.len() + 14) as u32).to_le_bytes());
            bmp.extend_from_slice(&[0; 4]);
            bmp.extend_from_slice(&(header + 14).to_le_bytes());
            bmp.extend_from_slice(bytes);
            let mut decoder = BmpDecoder::new(Cursor::new(bmp)).map_err(codec_error)?;
            decoder.set_limits(decoder_limits()).map_err(codec_error)?;
            return decode(decoder);
        }
    }
    let mut decoder =
        BmpDecoder::new_without_file_header(Cursor::new(bytes)).map_err(codec_error)?;
    decoder.set_limits(decoder_limits()).map_err(codec_error)?;
    decode(decoder)
}

fn decode_wire_image(bytes: &[u8], mime: &str, dimensions: (u32, u32)) -> io::Result<DynamicImage> {
    if bytes.is_empty() || bytes.len() > PNG_LIMIT || !valid_dimensions(dimensions) {
        return Err(invalid_image("image exceeds clipboard limits"));
    }
    let format = match mime {
        "image/png" => ImageFormat::Png,
        "image/jpeg" => ImageFormat::Jpeg,
        "image/webp" => ImageFormat::WebP,
        "image/gif" => ImageFormat::Gif,
        _ => return Err(invalid_image("unsupported image type")),
    };
    let mut reader = ImageReader::with_format(Cursor::new(bytes), format);
    reader.limits(decoder_limits());
    let decoder = reader.into_decoder().map_err(codec_error)?;
    if decoder.dimensions() != dimensions {
        return Err(invalid_image(
            "decoded image dimensions do not match metadata",
        ));
    }
    decode(decoder)
}

fn decode(decoder: impl ImageDecoder) -> io::Result<DynamicImage> {
    if !valid_dimensions(decoder.dimensions()) || decoder.total_bytes() > DECODE_LIMIT {
        return Err(invalid_image("image exceeds clipboard limits"));
    }
    DynamicImage::from_decoder(decoder).map_err(codec_error)
}

fn encode_png(image: &RgbaImage) -> io::Result<Vec<u8>> {
    let mut output = BoundedPng::default();
    PngEncoder::new(&mut output)
        .write_image(
            image.as_raw(),
            image.width(),
            image.height(),
            image::ExtendedColorType::Rgba8,
        )
        .map_err(codec_error)?;
    Ok(output.0)
}

#[derive(Default)]
struct BoundedPng(Vec<u8>);

impl Write for BoundedPng {
    fn write(&mut self, data: &[u8]) -> io::Result<usize> {
        if data.len() > PNG_LIMIT - self.0.len() {
            return Err(invalid_image(
                "encoded PNG exceeds the clipboard transfer limit",
            ));
        }
        self.0.extend_from_slice(data);
        Ok(data.len())
    }

    fn flush(&mut self) -> io::Result<()> {
        Ok(())
    }
}

fn dib_v5_header(width: u32, height: u32, bytes: u32) -> [u8; DIB_V5_HEADER_SIZE] {
    let mut header = [0; DIB_V5_HEADER_SIZE];
    for (offset, value) in [
        (0, DIB_V5_HEADER_SIZE as u32),
        (4, width),
        (8, (-(height as i32)) as u32), // Top-down rows.
        (16, 3),                        // BI_BITFIELDS.
        (20, bytes),
        (40, 0x00ff_0000), // Red.
        (44, 0x0000_ff00), // Green.
        (48, 0x0000_00ff), // Blue.
        (52, 0xff00_0000), // Alpha.
        (56, 0x7352_4742), // LCS_sRGB.
        (108, 4),          // LCS_GM_IMAGES.
    ] {
        header[offset..offset + 4].copy_from_slice(&value.to_le_bytes());
    }
    header[12..14].copy_from_slice(&1u16.to_le_bytes()); // Planes.
    header[14..16].copy_from_slice(&32u16.to_le_bytes()); // Bits per pixel.
    header
}

fn invalid_image(message: &'static str) -> io::Error {
    io::Error::new(io::ErrorKind::InvalidData, message)
}

fn codec_error(_: image::ImageError) -> io::Error {
    invalid_image("unable to decode or encode clipboard image")
}

#[cfg(test)]
mod tests {
    use super::*;
    use image::Rgba;

    #[test]
    fn native_bitmap_retains_colors_alpha_and_row_order() {
        let mut dib = dib_v5_header(2, 2, 16).to_vec();
        dib.extend_from_slice(&[
            21, 40, 91, 255, 1, 80, 201, 173, 137, 9, 45, 77, 99, 89, 79, 42,
        ]);
        let decoded = decode_dib(&dib).unwrap().into_rgba8();
        assert_eq!(decoded.get_pixel(0, 0), &Rgba([91, 40, 21, 255]));
        assert_eq!(decoded.get_pixel(1, 0), &Rgba([201, 80, 1, 173]));
        assert_eq!(decoded.get_pixel(0, 1), &Rgba([45, 9, 137, 77]));
        let png = encode_png(&decoded).unwrap();
        assert_eq!(png_dimensions(&png), Some((2, 2)));
        assert_eq!(
            decode_wire_image(&png, "image/png", (2, 2))
                .unwrap()
                .into_rgba8(),
            decoded
        );
        assert!(decode_wire_image(&png, "image/png", (1, 4)).is_err());
    }

    #[test]
    fn rejects_oversized_or_truncated_images() {
        let dib = dib_v5_header(MAX_IMAGE_SIDE, MAX_IMAGE_SIDE, 0);
        assert!(decode_dib(&dib).is_err());
        assert!(decode_wire_image(b"not an image", "image/png", (1, 1)).is_err());
        let mut png = BoundedPng(vec![0; PNG_LIMIT]);
        assert!(png.write(&[1]).is_err());
        assert_eq!(png.0.len(), PNG_LIMIT);
    }
}
