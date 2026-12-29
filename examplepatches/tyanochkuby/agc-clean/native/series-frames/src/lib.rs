//! Merges fewer frames per photo during a fast series, so the shutter keeps up. Other photos keep every frame.
//! Loaded with `System.loadLibrary("seriesframes")`. Made for AGC 9.6.19 V5.0; does nothing if the camera library differs.

use std::{ffi::c_void, fs, mem::transmute, ptr, sync::{atomic::{AtomicUsize, Ordering::SeqCst}, Mutex}, thread, time::{Duration, Instant}};

const SERIES_FRAMES: i32 = 5;
const SERIES_GAP: Duration = Duration::from_secs(3);
/// The `mode` of ordinary photos; other modes keep every frame.
const ORDINARY_PHOTO: i32 = 1;

const LIBRARY: &str = "libgcastartup.so";
/// The library's step that drops the least sharp frames, called once per photo, and its first four instructions.
const DROP_FRAMES: usize = 0x330_5a64;
const DROP_FRAMES_START: [u32; 4] = [0xfc19_0fe8, 0xa901_7bfd, 0xa902_6ffc, 0xa903_67fa];
const PAGE: usize = 0x4000;
const READ_WRITE_EXECUTE: i32 = 7;
const PRIVATE_ANONYMOUS: i32 = 0x22;
const JNI_VERSION_1_6: i32 = 0x0001_0006;

/// `wanted` is how many frames to keep.
type DropFrames = unsafe extern "C" fn(tuning: *mut c_void, params: *mut c_void, mode: i32, base: i32, wanted: i32, log: *mut c_void, frames: *mut c_void);

extern "C" {
    fn mmap(address: *mut c_void, length: usize, protection: i32, flags: i32, file: i32, offset: i64) -> *mut c_void;
    fn mprotect(address: *mut c_void, length: usize, protection: i32) -> i32;
    fn __android_log_write(priority: i32, tag: *const u8, text: *const u8) -> i32;
}

static ORIGINAL: AtomicUsize = AtomicUsize::new(0);
static PREVIOUS_PHOTO: Mutex<Option<Instant>> = Mutex::new(None);

/// Called by Android when the app loads this library, which can be before the camera library is there.
#[no_mangle]
pub extern "C" fn JNI_OnLoad(_vm: *mut c_void, _reserved: *mut c_void) -> i32 {
    let _ = thread::Builder::new().name("seriesframes".into()).spawn(|| loop {
        if let Some(base) = library_base() {
            let ready = unsafe { redirect(base + DROP_FRAMES) };
            return log(&format!("ready: {ready}\0"));
        }
        thread::sleep(Duration::from_millis(100));
    });
    JNI_VERSION_1_6
}

/// Stands in for the library's own step.
unsafe extern "C" fn drop_frames(tuning: *mut c_void, params: *mut c_void, mode: i32, base: i32, _wanted: i32, log_target: *mut c_void, frames: *mut c_void) {
    let previous = PREVIOUS_PHOTO.lock().unwrap_or_else(|poisoned| poisoned.into_inner()).replace(Instant::now());
    let in_series = previous.is_some_and(|previous| previous.elapsed() < SERIES_GAP);
    if in_series && mode == ORDINARY_PHOTO {
        let original: DropFrames = transmute(ORIGINAL.load(SeqCst));
        original(tuning, params, mode, base, SERIES_FRAMES, log_target, frames);
    }
}

/// Sends calls of `target` to `drop_frames` and keeps the original callable. Leaves unexpected code alone.
unsafe fn redirect(target: usize) -> bool {
    if ptr::read(target as *const [u32; 4]) != DROP_FRAMES_START { return false }
    let start_copy = mmap(ptr::null_mut(), PAGE, READ_WRITE_EXECUTE, PRIVATE_ANONYMOUS, -1, 0);
    if start_copy as isize == -1 { return false }
    let start_copy = start_copy as usize;
    ptr::copy_nonoverlapping(target as *const u8, start_copy as *mut u8, 16);
    ptr::copy_nonoverlapping(jump(target + 16).as_ptr(), (start_copy + 16) as *mut u8, 16);
    refresh(start_copy);
    ORIGINAL.store(start_copy, SeqCst);
    let redirected = overwrite(target, &jump(drop_frames as *const () as usize));
    refresh(target);
    redirected
}

/// Changes the library's code or constants. The pages stay writable, as AGC leaves them: it patches the same ones at launch and would
/// crash if they were locked again.
unsafe fn overwrite(at: usize, bytes: &[u8]) -> bool {
    let first_page = at & !(PAGE - 1);
    if mprotect(first_page as *mut c_void, at + bytes.len() - first_page, READ_WRITE_EXECUTE) != 0 { return false }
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
unsafe fn refresh(at: usize) {
    for address in (at & !15..at + 32).step_by(16) {
        std::arch::asm!("dc cvau, {0}", "dsb ish", "ic ivau, {0}", "dsb ish", "isb", in(reg) address);
    }
}

/// Where the camera library's code starts. While loading it, Android first maps only the file's header, which isn't executable.
fn library_base() -> Option<usize> {
    let maps = fs::read_to_string("/proc/self/maps").ok()?;
    let is_code_start = |line: &&str| line.ends_with(LIBRARY) && matches!(line.split_whitespace().collect::<Vec<_>>()[..], [_, access, "00000000", ..] if access.contains('x'));
    usize::from_str_radix(maps.lines().find(is_code_start)?.split('-').next()?, 16).ok()
}

fn log(text: &str) {
    unsafe { __android_log_write(4, c"seriesframes".as_ptr().cast(), text.as_ptr()) };
}
