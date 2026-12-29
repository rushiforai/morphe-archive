//! Finds the motion between two raw frames on the GPU, from a small image up to a large one.

use crate::{cl::{Arg, Buffer}, finish::Finish};

/// One image size of a frame.
pub struct Level { pub image: Buffer, pub width: usize, pub height: usize }

/// Motion of every tile between two frames at one level.
pub struct Motion { pub tiles: Buffer, pub columns: usize, pub rows: usize, pub tile: usize }

impl Level { fn size(&self) -> [i32; 2] { [self.width as i32, self.height as i32] } }

impl Finish {
    /// Grey images at 1/2, 1/8 and 1/32 of a packed 10-bit raw photo.
    pub fn grey_levels(&mut self, raw: &Buffer, black: f32, gain: f32, (raw_width, raw_height): (usize, usize)) -> [Level; 3] {
        let (width, height) = (raw_width / 2, raw_height / 2);
        let large = Level { image: self.grey(raw, raw_width / 4 * 5, black, gain, (width, height)), width, height };
        let small = self.shrink_by_4(&large);
        let tiny = self.shrink_by_4(&small);
        [large, small, tiny]
    }

    /// The grey image of `size`, half as wide and high as the raw photo. `stride` is the number of bytes per raw row.
    pub fn grey(&mut self, raw: &Buffer, stride: usize, black: f32, gain: f32, (width, height): (usize, usize)) -> Buffer {
        let [image, sums] = [(); 2].map(|_| self.cl.empty::<i16>(width * height));
        let [w, h] = [width as i32, height as i32];
        self.run("sum_colours", width / 2, height, &[raw.into(), (&sums).into(), (stride as i32).into(), w.into()]);
        self.run("grey", width, height, &[(&sums).into(), (&image).into(), (black * 4.0).into(), gain.into(), w.into(), h.into()]);
        self.cl.release(sums);
        image
    }

    fn shrink_by_4(&mut self, level: &Level) -> Level {
        let ([w, h], margin) = (level.size(), 1);
        let (half_width, half_height, width, height) = (level.width / 2, level.height / 2, level.width / 4, level.height / 4);
        let (columns, rows) = (half_width + 2 * margin, half_height + 2 * margin);
        let (half, image) = (self.cl.empty::<i16>(columns * rows), self.cl.empty::<i16>(width * height));
        self.run("shrink", columns, rows, &[(&level.image).into(), (&half).into(), w.into(), h.into(), 0.into(), (margin as i32).into()]);
        self.run("shrink", width, height, &[(&half).into(), (&image).into(), (half_width as i32).into(), (half_height as i32).into(), (margin as i32).into(), 0.into()]);
        self.cl.release(half);
        Level { image, width, height }
    }

    /// A motion field for `level` without any motion yet.
    pub fn no_motion(&self, level: &Level, tile: usize) -> Motion {
        let (columns, rows) = (level.width / tile, level.height / tile);
        Motion { tiles: self.cl.upload(&vec![[0f32; 4]; columns * rows]), columns, rows, tile }
    }

    /// Carries motion over to a level that is `scale` times larger.
    pub fn pick_motion(&mut self, base: &Level, frame: &Level, coarse: &Motion, scale: usize, tile: usize) -> Motion {
        let ([w, h], motion) = (base.size(), self.empty_motion(base, tile));
        let ratio = (coarse.tile * scale / tile) as i32;
        self.run("pick_motion", motion.columns, motion.rows, &[(&base.image).into(), (&frame.image).into(), (&coarse.tiles).into(), (&coarse.tiles).into(), (&motion.tiles).into(), [coarse.columns as i32, coarse.rows as i32].into(), ratio.into(), (scale as f32).into(), 0.into(), w.into(), h.into(), (tile as i32).into()]);
        motion
    }

    /// Improves motion by trying every whole-pixel offset up to `radius`.
    pub fn search(&mut self, base: &Level, frame: &Level, start: &Motion, radius: i32) -> Motion {
        let ([w, h], motion, side) = (base.size(), self.empty_motion(base, start.tile), 2 * radius as usize + 1);
        self.run_grouped("search", motion.columns * side, motion.rows * side, [side, side], &[(&base.image).into(), (&frame.image).into(), (&start.tiles).into(), (&motion.tiles).into(), radius.into(), w.into(), h.into(), (start.tile as i32).into(), Arg::Local(side * side * 4)]);
        motion
    }

    /// Improves motion to fractions of a pixel.
    pub fn refine(&mut self, base: &Level, frame: &Level, start: &Motion, rounds: i32) -> Motion {
        let ([w, h], motion) = (base.size(), self.empty_motion(base, start.tile));
        self.run("refine", motion.columns, motion.rows, &[(&base.image).into(), (&frame.image).into(), (&start.tiles).into(), (&motion.tiles).into(), rounds.into(), w.into(), h.into(), (start.tile as i32).into()]);
        motion
    }

    fn empty_motion(&self, level: &Level, tile: usize) -> Motion {
        let (columns, rows) = (level.width / tile, level.height / tile);
        Motion { tiles: self.cl.empty::<[f32; 4]>(columns * rows), columns, rows, tile }
    }
}
