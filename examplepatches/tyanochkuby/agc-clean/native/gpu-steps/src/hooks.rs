//! Redirects the camera library's finishing steps to `steps`.
//! `setprop debug.agc.gpu <sum>` before the app starts picks the steps: 1 raw to YUV, 2 noise removal, 4 upsampling, 8 resolve, 16 grey images,
//! 32 remembering the brightness curve (on the CPU), 64 using the app's memory without copying it, which
//! needs 100 MB less but makes the steps slower. Default is 47, 0 turns everything off. `debug.agc.defer`: see `waiting`, `debug.agc.overlap`: see `overlap`.

use crate::{curve, finish::Finish, image::Image, overlap, steps, waiting};
use std::{ffi::{c_char, c_void, CString}, fs, mem::transmute, panic::{catch_unwind, AssertUnwindSafe}, ptr, sync::{atomic::{AtomicUsize, Ordering::SeqCst}, Mutex}, thread, time::{Duration, Instant}};

const LIBRARY: &str = "libgcastartup.so";
const PAGE: usize = 0x4000;
pub const READ_WRITE_EXECUTE: i32 = 7;
pub const READ_WRITE: i32 = 3;
const PRIVATE_ANONYMOUS: i32 = 0x22;
const JNI_VERSION_1_6: i32 = 0x0001_0006;
/// Time to leave to the app for opening the camera.
const LAUNCH: Duration = Duration::from_secs(1);
/// All but the grey images: in a series, copying them makes merging slower than on the CPU. Copying for resolve doesn't, because the next photo
/// is merged meanwhile (`overlap`).
const DEFAULT_STEPS: u32 = 47;
/// `mallopt` option M_CACHE_SIZE_MAX. Android keeps freed blocks up to this size for about a second, so the next photo can reuse them.
/// The camera library sets 32 MB, but a full image takes 75, and getting that much new memory takes longer than filling it.
const LARGEST_KEPT_BLOCK: i32 = -201;
const IMAGE_MEMORY: i32 = 96 << 20;
const LENDING: u32 = 64;
const CURVE: u32 = 32;

/// Eight whole-number or pointer arguments, eight floats (as `f64` to keep whole registers), then the stack.
type Step = unsafe extern "C" fn(u64, u64, u64, u64, u64, u64, u64, u64, f64, f64, f64, f64, f64, f64, f64, f64, u64, u64, u64, u64) -> i32;

struct Hook { name: &'static str, switch: u32, address: usize, start: [u32; 4], replacement: Step, original: AtomicUsize }

/// The first instructions of the finishing steps, and of the two before merging.
const START: [u32; 4] = [0x6db6_3bef, 0x6d01_33ed, 0x6d02_2beb, 0x6d03_23e9];
const RESOLVE_START: [u32; 4] = [0xfc16_0fee, 0x6d01_33ed, 0x6d02_2beb, 0x6d03_23e9];
const GREY_START: [u32; 4] = [0xfc19_0fe8, 0xa901_7bfd, 0xa902_6ffc, 0xa903_67fa];
static HOOKS: [Hook; 6] = [
    Hook { name: "raw to YUV", switch: 1, address: 0x4a1_98b8, start: START, replacement: replaced::<0>, original: AtomicUsize::new(0) },
    Hook { name: "noise removal", switch: 2, address: 0x4f1_95c0, start: START, replacement: replaced::<1>, original: AtomicUsize::new(0) },
    Hook { name: "full-size noise removal", switch: 2, address: 0x4f0_9324, start: START, replacement: replaced::<2>, original: AtomicUsize::new(0) },
    Hook { name: "upsampling", switch: 4, address: 0x4ab_3b88, start: START, replacement: replaced::<3>, original: AtomicUsize::new(0) },
    Hook { name: "resolve", switch: 8, address: 0x34a_55d4, start: RESOLVE_START, replacement: replaced::<4>, original: AtomicUsize::new(0) },
    Hook { name: "grey", switch: 16, address: 0x3bb_279c, start: GREY_START, replacement: replaced::<5>, original: AtomicUsize::new(0) },
];

/// Which arguments of each step are images.
const IMAGES: [&[usize]; 6] = [&[1, 2, 3, 6, 7], &[1, 2, 3, 4, 6], &[1, 2, 3, 4, 6], &[1, 3, 4, 7, 8, 9], &[2, 3, 4, 6], &[1, 2, 3]];

struct Gpu(Finish);
// Used by one thread at a time, which OpenCL allows.
unsafe impl Send for Gpu {}
/// Empty until the GPU programs are compiled, and again after a failure.
static GPU: Mutex<Option<Gpu>> = Mutex::new(None);

extern "C" {
    pub fn mmap(address: *mut c_void, length: usize, protection: i32, flags: i32, file: i32, offset: i64) -> *mut c_void;
    fn mprotect(address: *mut c_void, length: usize, protection: i32) -> i32;
    fn __android_log_write(priority: i32, tag: *const c_char, text: *const c_char) -> i32;
    fn mallopt(option: i32, value: i32) -> i32;
    fn __system_property_get(name: *const c_char, value: *mut c_char) -> i32;
}

/// Called by Android when the app loads this library, which can be before the camera library is there.
#[no_mangle]
pub extern "C" fn JNI_OnLoad(_vm: *mut c_void, _reserved: *mut c_void) -> i32 {
    if overlap::is_on() { let _ = thread::Builder::new().name("overlap".into()).spawn(overlap::install); }
    let switches = property(c"debug.agc.gpu").parse().unwrap_or(DEFAULT_STEPS);
    if switches != 0 { let _ = thread::Builder::new().name("gpusteps".into()).spawn(move || start(switches)); }
    JNI_VERSION_1_6
}

/// Only redirects the camera library once the GPU works.
fn start(switches: u32) {
    thread::sleep(LAUNCH);
    let begin = Instant::now();
    match catch_unwind(|| Finish::new(true)) {
        Ok(Ok(mut finish)) => { finish.time_steps = false; finish.cl.lending = switches & LENDING != 0; *GPU.lock().unwrap() = Some(Gpu(finish)) }
        Ok(Err(error)) => return log(&format!("no GPU: {error}")),
        Err(_) => return log("no GPU: failed to start"),
    }
    log(&format!("GPU ready after {:.0?}", begin.elapsed()));
    redirect_steps(switches);
}

/// Waits for the camera library, then redirects the chosen steps. They run the original as long as there is no GPU.
pub fn redirect_steps(switches: u32) {
    let base = library();
    log(&format!("image memory reused: {}", unsafe { mallopt(LARGEST_KEPT_BLOCK, IMAGE_MEMORY) } == 1));
    for hook in HOOKS.iter().filter(|hook| hook.switch & switches != 0) {
        log(&format!("{} redirected: {}", hook.name, unsafe { redirect(base + hook.address, hook.start, hook.replacement as usize, &hook.original) }));
    }
    if switches & CURVE != 0 { log(&format!("curve remembered: {}", unsafe { curve::install(base) })) }
}

unsafe extern "C" fn replaced<const N: usize>(a0: u64, a1: u64, a2: u64, a3: u64, a4: u64, a5: u64, a6: u64, a7: u64, f0: f64, f1: f64, f2: f64, f3: f64, f4: f64, f5: f64, f6: f64, f7: f64, s0: u64, s1: u64, s2: u64, s3: u64) -> i32 {
    let arguments = [a0, a1, a2, a3, a4, a5, a6, a7, s0, s1];
    let floats = [f0, f1, f2, f3, f4, f5, f6, f7].map(|value| f32::from_bits(value.to_bits() as u32));
    let result = arguments[[7, 6, 6, 9, 6, 3][N]] as *const Image;
    let original: Step = transmute(HOOKS[N].original.load(SeqCst));
    let run_original = || original(a0, a1, a2, a3, a4, a5, a6, a7, f0, f1, f2, f3, f4, f5, f6, f7, s0, s1, s2, s3);
    if (*result).is_size_query() { return run_original() }
    match HOOKS[N].name {
        "raw to YUV" => waiting::take((*(a1 as *const Image)).host),
        "resolve" => waiting::prepare((*result).host),
        "grey" => waiting::merging(),
        _ => {}
    }
    let code = if on_gpu::<N>(&arguments, floats) { 0 } else { run_original() };
    if HOOKS[N].name == "resolve" && code == 0 { waiting::put(&*result) }
    code
}

/// Returns false if the original has to run: for an unfamiliar call, without a GPU, or after a failure.
unsafe fn on_gpu<const N: usize>(arguments: &[u64; 10], f: [f32; 8]) -> bool {
    let Ok(mut gpu) = GPU.lock() else { return false };
    let Some(Gpu(finish)) = gpu.as_mut() else { return false };
    let image = |index: usize| &*(arguments[index] as *const Image);
    let result = |index: usize| &mut *(arguments[index] as *mut Image);
    let number = |index: usize| arguments[index] as i32;
    let start = Instant::now();
    let outcome = catch_unwind(AssertUnwindSafe(|| match N {
        0 => steps::raw_to_yuv(finish, image(1), image(2), image(3), [number(4), number(5)], image(6), result(7), [f[0], f[1], f[2]]),
        1 | 2 => steps::remove_noise(finish, image(1), image(2), image(3), image(4), number(5), result(6), f, f32::from_bits(arguments[8] as u32)),
        4 => steps::resolve(finish, number(1), image(2), image(3), image(4), number(5), result(6), [f[0], f[1], f[2], f[3]]),
        5 => steps::grey(finish, image(1), image(2), result(3), f[0]),
        _ => steps::upsample(finish, image(1), image(3), image(4), number(6), image(7), image(8), result(9), [f[0], f[1], f[2]]),
    }));
    let name = HOOKS[N].name;
    match outcome {
        Ok(Some(())) => { log(&format!("{name}: {:.1} ms, copying {:.1} ms, {} MB", start.elapsed().as_secs_f64() * 1e3, finish.cl.copying().as_secs_f64() * 1e3, finish.cl.allocated() >> 20)); true }
        Ok(None) => {
            let images: Vec<_> = IMAGES[N].iter().map(|&index| image(index).describe()).collect();
            log(&format!("{name}: left to the original, floats {f:?}, x1 {} x5 {}, images {}", number(1), number(5), images.join(" ")));
            false
        }
        Err(_) => { log(&format!("{name}: GPU failed, turned off")); *gpu = None; false }
    }
}

/// Sends calls of the function at `target` to `replacement` and keeps the `original` callable. Leaves code alone that doesn't begin with `start`.
pub unsafe fn redirect(target: usize, start: [u32; 4], replacement: usize, original: &AtomicUsize) -> bool {
    if ptr::read(target as *const [u32; 4]) != start { return false }
    let start_copy = mmap(ptr::null_mut(), PAGE, READ_WRITE_EXECUTE, PRIVATE_ANONYMOUS, -1, 0);
    if start_copy as isize == -1 { return false }
    let start_copy = start_copy as usize;
    ptr::copy_nonoverlapping(target as *const u8, start_copy as *mut u8, 16);
    ptr::copy_nonoverlapping(jump(target + 16).as_ptr(), (start_copy + 16) as *mut u8, 16);
    refresh(start_copy);
    original.store(start_copy, SeqCst);
    let redirected = overwrite(target, &jump(replacement), READ_WRITE_EXECUTE);
    refresh(target);
    redirected
}

/// Changes the library's code (`READ_WRITE_EXECUTE`) or data (`READ_WRITE`). The pages stay writable, as AGC leaves them: it patches the same ones at launch and would
/// crash if they were locked again.
pub unsafe fn overwrite(at: usize, bytes: &[u8], protection: i32) -> bool {
    let first_page = at & !(PAGE - 1);
    if mprotect(first_page as *mut c_void, at + bytes.len() - first_page, protection) != 0 { return false }
    ptr::copy_nonoverlapping(bytes.as_ptr(), at as *mut u8, bytes.len());
    true
}

/// `ldr x16, #8; br x16; <destination>`.
fn jump(destination: usize) -> [u8; 16] {
    let mut code = [0; 16];
    code[..4].copy_from_slice(&0x5800_0050u32.to_le_bytes());
    code[4..8].copy_from_slice(&0xd61f_0200u32.to_le_bytes());
    code[8..].copy_from_slice(&destination.to_le_bytes());
    code
}

/// Makes the processor see new code at `at`.
pub unsafe fn refresh(at: usize) {
    for address in (at & !15..at + 32).step_by(16) {
        std::arch::asm!("dc cvau, {0}", "dsb ish", "ic ivau, {0}", "dsb ish", "isb", in(reg) address);
    }
}

/// Waits for the camera library and returns where its code starts.
pub fn library() -> usize {
    loop {
        if let Some(base) = library_base() { return base }
        thread::sleep(Duration::from_millis(20));
    }
}

/// Where the camera library's code starts. While loading it, Android first maps only the file's header, which isn't executable.
fn library_base() -> Option<usize> {
    let maps = fs::read_to_string("/proc/self/maps").ok()?;
    let is_code_start = |line: &&str| line.ends_with(LIBRARY) && matches!(line.split_whitespace().collect::<Vec<_>>()[..], [_, access, "00000000", ..] if access.contains('x'));
    usize::from_str_radix(maps.lines().find(is_code_start)?.split('-').next()?, 16).ok()
}

pub fn property(name: &std::ffi::CStr) -> String {
    let mut value = [0u8; 92];
    let length = unsafe { __system_property_get(name.as_ptr(), value.as_mut_ptr().cast()) };
    String::from_utf8_lossy(&value[..length.max(0) as usize]).into_owned()
}

pub fn log(text: &str) {
    if let Ok(text) = CString::new(text) { unsafe { __android_log_write(4, c"gpusteps".as_ptr(), text.as_ptr()) }; }
}
