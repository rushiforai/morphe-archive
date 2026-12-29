//! Prepares a finished photo for the video encoder: full-range BT.601 like a JPEG, colour at half size, plus a small RGB copy.

pub const REDUCTION: usize = 4;

/// All images as rows with gaps. `chroma` alternates blue and red difference.
pub struct Rows<T> { pub pixels: T, pub stride: usize }

/// `width` and `height` must be even.
pub fn split(rgb: Rows<&[u8]>, width: usize, height: usize, luma: Rows<&mut [u8]>, chroma: Rows<&mut [u8]>, small: Rows<&mut [u8]>) {
    let row = |y: usize| &rgb.pixels[y * rgb.stride..][..width * 3];
    for y in 0..height { brightness(row(y), &mut luma.pixels[y * luma.stride..][..width]) }
    for y in 0..height / 2 { colour(row(2 * y), row(2 * y + 1), &mut chroma.pixels[y * chroma.stride..][..width]) }
    let mut sums = vec![0u16; width / REDUCTION * 3];
    for y in 0..height / REDUCTION {
        sums.fill((REDUCTION * REDUCTION / 2) as u16);
        for line in 0..REDUCTION { add_reduced(row(y * REDUCTION + line), &mut sums) }
        for (to, &sum) in small.pixels[y * small.stride..].iter_mut().zip(&sums) { *to = (sum / (REDUCTION * REDUCTION) as u16) as u8 }
    }
}

fn brightness(rgb: &[u8], luma: &mut [u8]) {
    for (to, p) in luma.iter_mut().zip(rgb.chunks_exact(3)) {
        *to = ((19595 * p[0] as u32 + 38470 * p[1] as u32 + 7471 * p[2] as u32 + 32768) >> 16) as u8;
    }
}

fn colour(top: &[u8], bottom: &[u8], chroma: &mut [u8]) {
    for ((to, a), b) in chroma.chunks_exact_mut(2).zip(top.chunks_exact(6)).zip(bottom.chunks_exact(6)) {
        let sum = |c: usize| a[c] as i32 + a[c + 3] as i32 + b[c] as i32 + b[c + 3] as i32;
        let (red, green, blue) = (sum(0), sum(1), sum(2));
        // Four pixels summed, hence 18 bits. The offset is 128 plus rounding.
        let level = |v: i32| ((v + (128 << 18) + (1 << 17)) >> 18).min(255) as u8;
        to[0] = level(-11058 * red - 21710 * green + 32768 * blue);
        to[1] = level(32768 * red - 27439 * green - 5329 * blue);
    }
}

fn add_reduced(rgb: &[u8], sums: &mut [u16]) {
    for (to, block) in sums.chunks_exact_mut(3).zip(rgb.chunks_exact(3 * REDUCTION)) {
        for p in block.chunks_exact(3) { for c in 0..3 { to[c] += p[c] as u16 } }
    }
}

#[cfg(target_os = "android")]
mod java {
    use super::*;
    use std::{ffi::c_void, slice};

    type Env = *const *const *const c_void;
    const GET_DIRECT_BUFFER_ADDRESS: usize = 230;

    unsafe fn address(env: Env, buffer: *const c_void) -> *mut u8 {
        let get: extern "C" fn(Env, *const c_void) -> *mut u8 = std::mem::transmute(*(*env).add(GET_DIRECT_BUFFER_ADDRESS));
        get(env, buffer)
    }

    /// `HeicPhoto.split`. The caller guarantees that all images have the given sizes.
    #[no_mangle]
    unsafe extern "C" fn Java_app_agcclean_extension_heic_HeicPhoto_split(env: Env, _: *const c_void, rgb: *const u8, stride: i32, width: i32, height: i32,
        luma: *const c_void, luma_stride: i32, chroma: *const c_void, chroma_stride: i32, small: *mut u8, small_stride: i32) {
        let [stride, width, height, luma_stride, chroma_stride, small_stride] = [stride, width, height, luma_stride, chroma_stride, small_stride].map(|v| v as usize);
        let length = |stride: usize, rows: usize, last: usize| stride * (rows - 1) + last;
        split(
            Rows { pixels: slice::from_raw_parts(rgb, length(stride, height, width * 3)), stride }, width, height,
            Rows { pixels: slice::from_raw_parts_mut(address(env, luma), length(luma_stride, height, width)), stride: luma_stride },
            Rows { pixels: slice::from_raw_parts_mut(address(env, chroma), length(chroma_stride, height / 2, width)), stride: chroma_stride },
            Rows { pixels: slice::from_raw_parts_mut(small, length(small_stride, height / REDUCTION, width / REDUCTION * 3)), stride: small_stride });
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn splits_like_the_formula() {
        let (width, height, stride) = (64, 8, 200);
        let rgb: Vec<u8> = (0..stride * height).map(|i| (i * 7919 % 256) as u8).collect();
        let (mut luma, mut chroma, mut small) = (vec![0; 70 * height], vec![0; 80 * height / 2], vec![0; 50 * 2]);
        split(Rows { pixels: &rgb, stride }, width, height, Rows { pixels: &mut luma, stride: 70 }, Rows { pixels: &mut chroma, stride: 80 }, Rows { pixels: &mut small, stride: 50 });
        let at = |x: usize, y: usize, c: usize| rgb[y * stride + x * 3 + c] as f64;
        let mean = |x: usize, y: usize, size: usize, c: usize| (0..size * size).map(|i| at(x * size + i % size, y * size + i / size, c)).sum::<f64>() / (size * size) as f64;
        let close = |value: u8, wanted: f64| assert!((value as f64 - wanted.min(255.0)).abs() < 0.52, "{value} instead of {wanted}");
        for y in 0..height { for x in 0..width { close(luma[y * 70 + x], 0.299 * at(x, y, 0) + 0.587 * at(x, y, 1) + 0.114 * at(x, y, 2)) } }
        for y in 0..height / 2 { for x in 0..width / 2 {
            let (r, g, b) = (mean(x, y, 2, 0), mean(x, y, 2, 1), mean(x, y, 2, 2));
            let grey = 0.299 * r + 0.587 * g + 0.114 * b;
            close(chroma[y * 80 + 2 * x], 128.0 + (b - grey) / 1.772);
            close(chroma[y * 80 + 2 * x + 1], 128.0 + (r - grey) / 1.402);
        } }
        for y in 0..2 { for x in 0..16 { for c in 0..3 { close(small[y * 50 + x * 3 + c], mean(x, y, 4, c)) } } }
    }

    #[test]
    fn full_size_time() {
        let (width, height) = (4080, 3072);
        let rgb: Vec<u8> = (0..width * height * 3).map(|i| (i * 31 % 251) as u8).collect();
        let (mut luma, mut chroma, mut small) = (vec![0; width * height], vec![0; width * height / 2], vec![0; width * height * 3 / 16]);
        let start = std::time::Instant::now();
        split(Rows { pixels: &rgb, stride: width * 3 }, width, height, Rows { pixels: &mut luma, stride: width }, Rows { pixels: &mut chroma, stride: width }, Rows { pixels: &mut small, stride: width / 4 * 3 });
        println!("{:?}", start.elapsed());
    }
}
