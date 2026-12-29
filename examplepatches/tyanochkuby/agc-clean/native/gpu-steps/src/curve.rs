//! Remembers results of the brightness curve `x^(1/2.2)`, which the camera library calculates three times per pixel. Results are identical.

use std::{ptr, sync::atomic::{AtomicU64, Ordering::Relaxed}};

use crate::hooks::{overwrite, READ_WRITE};

extern "C" { fn powf(x: f32, y: f32) -> f32; }

/// Where the camera library keeps the address of `powf`.
const POWF_ADDRESS: usize = 0x615_77c8;
const CURVE: u32 = 0x3ee8_ba2e;
const SLOTS: usize = 1 << 17;
/// Each slot holds the bits of an input and of its result.
static KNOWN: [AtomicU64; SLOTS] = [const { AtomicU64::new(u64::MAX) }; SLOTS];

pub extern "C" fn remembered(x: f32, y: f32) -> f32 {
    if y.to_bits() != CURVE { return unsafe { powf(x, y) } }
    let slot = &KNOWN[(x.to_bits() >> 8) as usize & (SLOTS - 1)];
    let known = slot.load(Relaxed);
    if (known >> 32) as u32 == x.to_bits() { return f32::from_bits(known as u32) }
    let result = unsafe { powf(x, y) };
    slot.store((x.to_bits() as u64) << 32 | result.to_bits() as u64, Relaxed);
    result
}

/// Leaves the camera library alone if it doesn't point to Android's own `powf`.
pub unsafe fn install(library: usize) -> bool {
    let entry = (library + POWF_ADDRESS) as *mut usize;
    ptr::read(entry) == powf as *const () as usize && overwrite(entry as usize, &(remembered as *const () as usize).to_le_bytes(), READ_WRITE)
}
