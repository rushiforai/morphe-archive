//! Halide's image description, as passed between the camera library's steps.

use std::slice;

const HOST_CHANGED: u64 = 1;
const DEVICE_CHANGED: u64 = 2;

#[repr(C)]
#[derive(Clone, Copy)]
pub struct Side { pub min: i32, pub extent: i32, pub stride: i32, pub flags: u32 }

#[repr(C)]
pub struct Image { pub device: u64, pub device_interface: u64, pub host: *mut u8, pub flags: u64, pub kind: u8, pub bits: u8, pub lanes: u16, pub dimensions: i32, pub sides: *const Side, pub padding: u64 }

/// A pixel type with Halide's code for it.
pub trait Pixel: Copy { const KIND: u8; }
impl Pixel for i16 { const KIND: u8 = 0; }
impl Pixel for u16 { const KIND: u8 = 1; }
impl Pixel for u8 { const KIND: u8 = 1; }
impl Pixel for f32 { const KIND: u8 = 2; }

impl Image {
    /// Whether the caller only asks which size it needs.
    pub fn is_size_query(&self) -> bool { self.host.is_null() }

    /// The pixels, if they are in main memory with exactly these (extent, stride) sides. `sides` must leave no gaps.
    pub unsafe fn pixels<T: Pixel>(&self, sides: &[(usize, usize)]) -> Option<&[T]> {
        self.matches::<T>(sides).then(|| slice::from_raw_parts(self.host.cast(), length(sides)))
    }

    /// The same for a result. Marks it as changed.
    pub unsafe fn result<T: Pixel>(&mut self, sides: &[(usize, usize)]) -> Option<&mut [T]> {
        if !self.matches::<T>(sides) { return None }
        self.flags |= HOST_CHANGED;
        Some(slice::from_raw_parts_mut(self.host.cast(), length(sides)))
    }

    /// The bytes of a two-dimensional byte image with `width` bytes per row, and its stride. Rows may have gaps between them.
    pub unsafe fn rows(&self, width: usize, height: usize) -> Option<(&[u8], usize)> {
        if self.dimensions != 2 { return None }
        let stride = (*self.sides.add(1)).stride.max(0) as usize;
        (stride >= width && self.matches::<u8>(&[(width, 1), (height, stride)])).then(|| (slice::from_raw_parts(self.host, stride * (height - 1) + width), stride))
    }

    /// Type and (first, extent, stride) of every side, for the log.
    pub unsafe fn describe(&self) -> String {
        let sides: Vec<_> = slice::from_raw_parts(self.sides, self.dimensions.clamp(0, 5) as usize).iter().map(|side| format!("{}+{}*{}", side.min, side.extent, side.stride)).collect();
        format!("[type {} bits {} flags {}: {}]", self.kind, self.bits, self.flags, sides.join(", "))
    }

    pub unsafe fn matches<T: Pixel>(&self, sides: &[(usize, usize)]) -> bool {
        !self.host.is_null() && self.flags & DEVICE_CHANGED == 0
            && (self.kind, self.bits as usize, self.lanes) == (T::KIND, size_of::<T>() * 8, 1)
            && self.dimensions as usize == sides.len()
            && slice::from_raw_parts(self.sides, sides.len()).iter().zip(sides).all(|(side, &(extent, stride))| (side.min, side.extent, side.stride) == (0, extent as i32, stride as i32))
    }
}

fn length(sides: &[(usize, usize)]) -> usize { sides.iter().map(|(extent, _)| extent).product() }
