//! Runs the finishing steps on the GPU. Sizes and arguments follow the camera library's own functions.

use crate::cl::{Arg, Buffer, Cl};
use std::time::Instant;

const HALO: usize = 8;
const BORDER: usize = 4;
/// Columns beside a tile for which comparisons are kept, and the work group size of the noise filter.
const MARGIN: usize = 4;
const TILE: [usize; 2] = [8, 16];

/// With `time_steps` every step is waited for and timed, which adds a pause after each.
pub struct Finish { pub cl: Cl, sharing: bool, pub time_steps: bool, pub times: Vec<(&'static str, f64)> }

/// Noise removal settings of one pyramid level, as passed to the camera library.
pub struct Noise { pub level: i32, pub floats: [f32; 8] }

/// Settings of the resolve step, as passed to the camera library. The demosaic's share of a pixel is `merged weight * share_scale + share_bias`.
/// The result starts at column and row `first` of the photo, where the sensor's colour pattern begins with red.
pub struct Resolve { pub sharpness: f32, pub share_scale: f32, pub share_bias: f32, pub merged_white: f32, pub gains: [f32; 4], pub black: [f32; 4], pub white: i32, pub first: [i32; 2] }

impl Finish {
    /// `sharing` makes noise removal reuse comparisons between pixels.
    pub fn new(sharing: bool) -> Result<Self, String> {
        let source = concat!(include_str!("finish.cl"), include_str!("resolve.cl"), include_str!("align.cl"));
        Ok(Finish { cl: Cl::new(&format!("#define SHARING {}\n#define TILE_ITEMS {}\n#define TILE_ROWS {}\n{source}", sharing as i32, TILE[0], TILE[1]))?, sharing, time_steps: true, times: vec![] })
    }

    pub fn run(&mut self, name: &'static str, columns: usize, rows: usize, arguments: &[Arg]) {
        self.launch(name, columns, rows, None, arguments);
    }

    /// Runs a kernel in work groups of size `group`.
    pub fn run_grouped(&mut self, name: &'static str, columns: usize, rows: usize, group: [usize; 2], arguments: &[Arg]) {
        self.launch(name, columns, rows, Some(group), arguments);
    }

    fn launch(&mut self, name: &'static str, columns: usize, rows: usize, group: Option<[usize; 2]>, arguments: &[Arg]) {
        let start = Instant::now();
        self.cl.run(name, columns, rows, group, arguments);
        if self.time_steps {
            self.cl.wait();
            self.times.push((name, start.elapsed().as_secs_f64() * 1e3));
        }
    }

    /// `merged` holds red, green, blue and weight as half floats; the result is planar.
    pub fn resolve(&mut self, merged: &Buffer, settings: &Resolve, (width, height): (usize, usize)) -> Buffer {
        let (w, h, white, sharpness) = (width as i32, height as i32, settings.merged_white, (settings.sharpness * 65536.0).clamp(0.0, 65535.0) as i32);
        let [pattern, green] = [(); 2].map(|_| self.cl.empty::<i16>((width + 2 * BORDER) * (height + 2 * BORDER)));
        let raw = self.cl.empty::<u16>(width * height * 3);
        self.run("pick_bayer", width + 2 * BORDER, height + 2 * BORDER, &[merged.into(), (&pattern).into(), white.into(), sharpness.into(), settings.first.into(), w.into(), h.into()]);
        self.run("fill_green", width + 2, height + 2, &[(&pattern).into(), (&green).into(), w.into(), h.into()]);
        self.run("finish_colour", width, height, &[merged.into(), (&pattern).into(), (&green).into(), (&raw).into(), white.into(), settings.share_scale.into(), settings.share_bias.into(), settings.gains.into(), settings.black.into(), (settings.white as f32).into(), settings.first.into(), w.into(), h.into()]);
        for buffer in [pattern, green] { self.cl.release(buffer) }
        raw
    }

    pub fn raw_to_yuv(&mut self, raw: &Buffer, lens: &Buffer, black: [f32; 4], white_balance: [f32; 4], (raw_width, width, height): (usize, usize, usize)) -> Buffer {
        let yuv = self.cl.empty::<i16>(width * height * 3);
        self.run("raw_to_yuv", width, height, &[raw.into(), lens.into(), (&yuv).into(), black.into(), white_balance.into(), (raw_width as i32).into(), (width as i32).into(), (height as i32).into()]);
        yuv
    }

    /// `noisy` and `clean` are the next coarser level before and after its own noise removal.
    pub fn remove_noise(&mut self, noisy: &Buffer, clean: &Buffer, image: &Buffer, map: &Buffer, noise: &Noise, (width, height): (usize, usize)) -> Buffer {
        let (w, h, half_w, half_h) = (width as i32, height as i32, width / 2, height / 2);
        let (split, detail, filtered) = (self.cl.empty::<[i16; 2]>(half_w * half_h), self.with_halo(width, height), self.with_halo(width, height));
        let result = self.cl.empty::<i16>(width * height);
        let settings = |slope: f32, floor: f32| [(slope * 256.0).round_ties_even() as i32, floor.round_ties_even() as i32];
        let enough = |share: f32| (share * 16.0).round_ties_even() as i32;
        let f = noise.floats;
        self.run("split_coarse", half_w, half_h, &[noisy.into(), clean.into(), (&split).into(), noise.level.into(), (w / 2).into(), (h / 2).into()]);
        self.run("detail_layer", width / 8, height, &[image.into(), (&split).into(), (&detail).into(), w.into(), h.into()]);
        let tiles = [(width / 8).div_ceil(TILE[0]), height.div_ceil(TILE[1])];
        let busy = self.cl.empty::<u8>(tiles[0] * tiles[1]);
        self.run("mark_busy", tiles[0], tiles[1], &[map.into(), (&busy).into(), noise.level.into(), w.into(), h.into()]);
        self.filter("filter_wide", 2, (width, height), vec![image.into(), map.into(), (&detail).into(), (&filtered).into(), settings(f[1], f[2]).into(), enough(f[6]).into(), noise.level.into(), w.into(), h.into(), (&busy).into()]);
        self.filter("filter_narrow", 1, (width, height), vec![image.into(), map.into(), (&detail).into(), (&filtered).into(), (&split).into(), (&result).into(), settings(f[4], f[5]).into(), enough(f[7]).into(), noise.level.into(), w.into(), h.into(), (&busy).into()]);
        for buffer in [split, detail, filtered, busy] { self.cl.release(buffer) }
        result
    }

    /// Runs a filter pass that compares pixels at distance `step`.
    fn filter<'a>(&mut self, name: &'static str, step: usize, (width, height): (usize, usize), mut arguments: Vec<Arg<'a>>) {
        if self.sharing { arguments.push(Arg::Local((TILE[0] * 8 + 2 * MARGIN) * 4 * (TILE[1] + 3 * step) * 2)) }
        self.run_grouped(name, width / 8, height, TILE, &arguments);
    }

    /// `guide` is the full-size brightness, `small_guide` the same at quarter size, `look` the finished quarter-size YUV.
    pub fn upsample(&mut self, guide: &Buffer, small_guide: &Buffer, look: &Buffer, curves: &[f32], slack: f32, guide_width: usize, (width, height): (usize, usize)) -> Buffer {
        let (w, h, look_w, look_h) = (width as i32, height as i32, width / 4, height / 4);
        let (nodes_x, nodes_y) = (look_w / 2, look_h / 2);
        let lines = self.cl.empty::<[f32; 8]>(nodes_x * nodes_y);
        let [luma, blur1, blur2] = [(); 3].map(|_| self.with_halo(width, height));
        let dither = self.cl.upload(include_bytes!("dither.bin"));
        let rgb = self.cl.empty::<u8>(width * height * 3);
        self.run("fit_look", nodes_x, nodes_y, &[small_guide.into(), look.into(), (&lines).into(), (look_w as i32).into(), (look_h as i32).into()]);
        self.run("apply_look", width / 8, height, &[guide.into(), (&lines).into(), (&luma).into(), (guide_width as i32).into(), w.into(), h.into(), (nodes_x as i32).into(), (nodes_y as i32).into()]);
        self.run("blur", width / 8, height, &[(&luma).into(), (&blur1).into(), 1.into(), w.into(), h.into()]);
        self.run("blur", width / 8, height, &[(&blur1).into(), (&blur2).into(), 2.into(), w.into(), h.into()]);
        self.run("sharpen_to_rgb", width / 8, height, &[(&luma).into(), (&blur1).into(), (&blur2).into(), look.into(), (&dither).into(), (&rgb).into(), curve(curves, 0).into(), curve(curves, 1).into(), curve(curves, 2).into(), slack.into(), w.into(), h.into()]);
        for buffer in [lines, luma, blur1, blur2, dither] { self.cl.release(buffer) }
        rgb
    }

    fn with_halo(&self, width: usize, height: usize) -> Buffer { self.cl.empty::<i16>((width + 2 * HALO) * height) }
}

/// Turns one of the three sharpening curves into (slope with 8 bit fraction, offset below the knee, knee, offset above it).
fn curve(points: &[f32], index: usize) -> [i32; 4] {
    let (x, y) = (&points[index * 5..], &points[15 + index * 5..]);
    let slope = (y[2] - y[1]) / (x[2] - x[1]);
    let units = |value: f32| (value * 4080.0).round() as i32;
    [(slope * 256.0).round() as i32, units(y[1] - slope * x[1]), units(x[2]), units(y[2] - x[2])]
}
