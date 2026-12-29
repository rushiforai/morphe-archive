//! The finishing steps with the camera library's own arguments. `None` means the call is unfamiliar and nothing was changed.

use crate::{finish::{Finish, Noise, Resolve}, image::{Image, Pixel}};

/// A half-precision number, untouched.
#[derive(Clone, Copy)]
pub struct Half(#[allow(dead_code)] u16);
impl Pixel for Half { const KIND: u8 = 2; }

const WIDTH: usize = 4096;
const HEIGHT: usize = 3072;
/// Raw and finished photos are a bit narrower than the images in between.
const PHOTO_WIDTH: usize = 4080;
const LOOK: (usize, usize) = (PHOTO_WIDTH / 4, HEIGHT / 4);
const FULL_LEVEL: i32 = 2;

fn plane(width: usize, height: usize) -> [(usize, usize); 2] { [(width, 1), (height, width)] }
fn planes(width: usize, height: usize) -> [(usize, usize); 3] { [(width, 1), (height, width), (3, width * height)] }

/// Column and row where the result starts, by the camera library's number for the sensor's colour order.
fn first_pixel(order: i32) -> [i32; 2] {
    match order { 2 => [1, 1], 3 => [1, 0], 4 => [0, 1], _ => [0, 0] }
}

const PACKED_ROW: usize = PHOTO_WIDTH / 4 * 5;

/// Turns the merged photo into a full-colour raw photo. `order` is the colour order of the sensor.
pub unsafe fn resolve(gpu: &mut Finish, order: i32, merged: &Image, gains: &Image, black: &Image, white: i32, raw: &mut Image, [sharpness, share_scale, share_bias, merged_white]: [f32; 4]) -> Option<()> {
    let sides = [(PHOTO_WIDTH, 4), (HEIGHT, 4 * PHOTO_WIDTH), (4, 1)];
    if !raw.matches::<u16>(&planes(PHOTO_WIDTH, HEIGHT)) { return None }
    let colour = |image: &Image| image.pixels::<f32>(&[(3, 1)]).map(|c| [c[0], c[1], c[2], 0.0]);
    let settings = Resolve { sharpness, share_scale, share_bias, merged_white, gains: colour(gains)?, black: colour(black)?, white, first: first_pixel(order) };
    let input = match merged.pixels::<Half>(&sides) { Some(pixels) => gpu.cl.lend(pixels), None => gpu.cl.lend(merged.pixels::<u16>(&sides)?) };
    gpu.cl.write_into(raw.result::<u16>(&planes(PHOTO_WIDTH, HEIGHT))?);
    let result = gpu.resolve(&input, &settings, (PHOTO_WIDTH, HEIGHT));
    gpu.cl.download_into(&result, raw.result::<u16>(&planes(PHOTO_WIDTH, HEIGHT))?);
    for buffer in [input, result] { gpu.cl.release(buffer) }
    Some(())
}

/// The grey image that frames are aligned with, from a raw frame packed into 10 bits per pixel.
pub unsafe fn grey(gpu: &mut Finish, raw: &Image, black: &Image, grey: &mut Image, gain: f32) -> Option<()> {
    let (width, height) = (PHOTO_WIDTH / 2, HEIGHT / 2);
    let black = black.pixels::<f32>(&[(4, 1)])?;
    let (pixels, stride) = raw.rows(PACKED_ROW, HEIGHT)?;
    if !grey.matches::<i16>(&plane(width, height)) { return None }
    let input = gpu.cl.lend(pixels);
    gpu.cl.write_into(grey.result::<i16>(&plane(width, height))?);
    let result = gpu.grey(&input, stride, black.iter().sum::<f32>() / 4.0, gain, (width, height));
    gpu.cl.download_into(&result, grey.result::<i16>(&plane(width, height))?);
    for buffer in [input, result] { gpu.cl.release(buffer) }
    Some(())
}

/// `limits` and `scales` are the plain arguments of the original that were the same in every recorded call.
pub unsafe fn raw_to_yuv(gpu: &mut Finish, raw: &Image, black: &Image, white_balance: &Image, limits: [i32; 2], lens: &Image, yuv: &mut Image, scales: [f32; 3]) -> Option<()> {
    if limits != [16368, 16383] || scales != [32.0 / 4079.0, 24.0 / 3071.0, 1.0] || !yuv.matches::<i16>(&planes(WIDTH, HEIGHT)) { return None }
    let colour = |image: &Image| image.pixels::<f32>(&[(3, 1)]).map(|c| [c[0], c[1], c[2], 0.0]);
    let (black, white_balance) = (colour(black)?, colour(white_balance)?);
    // Channels come first in the lens mesh.
    let (raw, lens) = (raw.pixels::<u16>(&planes(PHOTO_WIDTH, HEIGHT))?, lens.pixels::<f32>(&[(33, 3), (25, 99), (3, 1)])?);
    let inputs = [gpu.cl.lend(raw), gpu.cl.lend(lens)];
    gpu.cl.write_into(yuv.result::<i16>(&planes(WIDTH, HEIGHT))?);
    let result = gpu.raw_to_yuv(&inputs[0], &inputs[1], black, white_balance, (PHOTO_WIDTH, WIDTH, HEIGHT));
    gpu.cl.download_into(&result, yuv.result::<i16>(&planes(WIDTH, HEIGHT))?);
    for buffer in inputs.into_iter().chain([result]) { gpu.cl.release(buffer) }
    Some(())
}

/// One size of the noise removal. `noisy` and `clean` are the next smaller size before and after its own noise removal.
pub unsafe fn remove_noise(gpu: &mut Finish, noisy: &Image, clean: &Image, image: &Image, map: &Image, level: i32, result: &mut Image, floats: [f32; 8], revert: f32) -> Option<()> {
    if !(0..=FULL_LEVEL).contains(&level) || revert != 1.0 { return None }
    let (width, height) = (WIDTH >> (FULL_LEVEL - level), HEIGHT >> (FULL_LEVEL - level));
    let (size, half) = (plane(width, height), plane(width / 2, height / 2));
    if !result.matches::<i16>(&size) { return None }
    let (noisy, clean, image, map) = (noisy.pixels::<i16>(&half)?, clean.pixels::<i16>(&half)?, image.pixels::<i16>(&size)?, map.pixels::<u16>(&planes(LOOK.0, LOOK.1))?);
    let inputs = [gpu.cl.lend(noisy), gpu.cl.lend(clean), gpu.cl.lend(image), gpu.cl.lend(map)];
    gpu.cl.write_into(result.result::<i16>(&size)?);
    let filtered = gpu.remove_noise(&inputs[0], &inputs[1], &inputs[2], &inputs[3], &Noise { level, floats }, (width, height));
    gpu.cl.download_into(&filtered, result.result::<i16>(&size)?);
    for buffer in inputs.into_iter().chain([filtered]) { gpu.cl.release(buffer) }
    Some(())
}

/// `offsets` was zero in every recorded call. `scale` is the size ratio of `guide` and `look`.
pub unsafe fn upsample(gpu: &mut Finish, guide: &Image, small_guide: &Image, look: &Image, scale: i32, curves: &Image, offsets: &Image, rgb: &mut Image, [start, slack, share]: [f32; 3]) -> Option<()> {
    let size = [(PHOTO_WIDTH, 3), (HEIGHT, 3 * PHOTO_WIDTH), (3, 1)];
    if scale != 4 || start != 0.0 || share != 1.0 || offsets.pixels::<f32>(&[(3, 1)])? != [0.0; 3] || !rgb.matches::<u8>(&size) { return None }
    let (guide, small_guide, look) = (guide.pixels::<i16>(&plane(WIDTH, HEIGHT))?, small_guide.pixels::<i16>(&plane(LOOK.0, LOOK.1))?, look.pixels::<i16>(&planes(LOOK.0, LOOK.1))?);
    let curves = curves.pixels::<f32>(&[(1, 1), (5, 1), (3, 5), (2, 15)])?;
    let inputs = [gpu.cl.lend(guide), gpu.cl.lend(small_guide), gpu.cl.lend(look)];
    gpu.cl.write_into(rgb.result::<u8>(&size)?);
    let photo = gpu.upsample(&inputs[0], &inputs[1], &inputs[2], curves, slack, WIDTH, (PHOTO_WIDTH, HEIGHT));
    gpu.cl.download_into(&photo, rgb.result::<u8>(&size)?);
    for buffer in inputs.into_iter().chain([photo]) { gpu.cl.release(buffer) }
    Some(())
}
