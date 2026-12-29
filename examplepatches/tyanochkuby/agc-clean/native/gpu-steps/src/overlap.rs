//! Starts merging the next photo while the previous one is still being resolved, its last and longest step on the processor.
//! `setprop debug.agc.overlap 0` before the app starts turns it off.
//!
//! The camera library merges one photo at a time: its scheduler has one slot for "the photo being merged", one merge thread and one merge
//! engine, whose buffers a second photo would overwrite. Here there are two threads and two engines, and the slot is free once the frames are combined.

use crate::hooks::{library, log, overwrite, property, redirect, refresh, READ_WRITE_EXECUTE};
use std::{alloc::{alloc_zeroed, Layout}, arch::naked_asm, cell::Cell, mem::transmute, ptr, sync::{atomic::{AtomicUsize, Ordering::SeqCst}, Mutex, OnceLock}, time::Instant};

const MERGE: usize = 0x32c_7110;
const DISPATCH: usize = 0x32c_6e0c;
const RUN_ENGINE: usize = 0x348_a0bc;
const GRAPHICS_JOB: usize = 0x349_10e4;
const RESOLVE: usize = 0x349_66e0;
const CREATE_ENGINE: usize = 0x348_9240;
const LOCK: usize = 0x5f6_46a0;
const UNLOCK: usize = 0x5f6_5a7c;

/// Where the scheduler sets the number of threads for merging and finishing: `movi v8.2s, #1` becomes `#2`. It still finishes one photo at a time.
const THREADS: (usize, u32, u32) = (0x32c_78cc, 0x0f00_0428, 0x0f00_0448);
/// Where a merge marks its photo as merged, without the scheduler's lock when it runs on a `Desk`. `merge` does it instead.
const MARK_MERGED: (usize, u32, u32) = (0x32c_7464, 0xb900_0909, 0xd503_201f);

const ENGINE: Layout = match Layout::from_size_align(0x4d0, 16) { Ok(layout) => layout, Err(_) => panic!() };
const ENGINE_THREAD_PRIORITY: i32 = 10;
const MERGED: i32 = 3;

/// The library's queue entry of a photo.
#[repr(C)]
struct Entry { id: i32, _weight: f32, state: i32, _padding: i32, shot: usize, lock: usize, cancelled: bool }

/// The start of the library's scheduler. `changes` wakes it up.
#[repr(C)]
struct Scheduler { lock: usize, _entries: [usize; 3], merging: *mut Entry, _finishing: *mut Entry, _stopping: [usize; 4], changes: i32 }

/// Stands in for the scheduler during one merge, so that the library's code keeps seeing its own photo after the real slot is free.
type Desk = Scheduler;

#[derive(Clone, Copy)]
struct Merge { scheduler: *mut Scheduler, entry: *mut Entry, engine: usize, start: Instant }
// Only used while the photo is being merged, and its fields under the scheduler's lock.
unsafe impl Send for Merge {}

static MERGES: Mutex<Vec<Merge>> = Mutex::new(Vec::new());
static SECOND_ENGINE: OnceLock<usize> = OnceLock::new();
static BASE: AtomicUsize = AtomicUsize::new(0);
static ORIGINAL_MERGE: AtomicUsize = AtomicUsize::new(0);
static ORIGINAL_DISPATCH: AtomicUsize = AtomicUsize::new(0);
static ORIGINAL_RUN: AtomicUsize = AtomicUsize::new(0);
static ORIGINAL_JOB: AtomicUsize = AtomicUsize::new(0);
static ORIGINAL_RESOLVE: AtomicUsize = AtomicUsize::new(0);

thread_local! {
    /// The photo a merge thread works on.
    static ENTRY: Cell<*mut Entry> = const { Cell::new(ptr::null_mut()) };
    /// The merge an engine's graphics thread works on.
    static DRAWING: Cell<Option<Merge>> = const { Cell::new(None) };
}

pub fn is_on() -> bool { property(c"debug.agc.overlap") != "0" }

/// Has to run before the camera opens, which is when the library creates its scheduler. Changes nothing unless all the code is as expected.
pub fn install() {
    let base = library();
    BASE.store(base, SeqCst);
    let steps: [(usize, [u32; 4], usize, &AtomicUsize); 5] = [
        (MERGE, [0xd105_c3ff, 0xf900_9bfd, 0xa914_5ffe, 0xa915_57f6], merge as *const () as usize, &ORIGINAL_MERGE),
        (DISPATCH, [0xd102_43ff, 0xa904_6ffe, 0xa905_67fa, 0xa906_5ff8], dispatch as *const () as usize, &ORIGINAL_DISPATCH),
        (RUN_ENGINE, [0xfc18_0fea, 0x6d01_23e9, 0xa902_7bfd, 0xa903_6ffc], run_engine as *const () as usize, &ORIGINAL_RUN),
        (GRAPHICS_JOB, [0xa9ba_7bfd, 0xa901_6ffc, 0xa902_67fa, 0xa903_5ff8], graphics_job as *const () as usize, &ORIGINAL_JOB),
        (RESOLVE, [0x6db7_33ed, 0x6d01_2beb, 0x6d02_23e9, 0xa903_7bfd], resolve as *const () as usize, &ORIGINAL_RESOLVE),
    ];
    let is_known = unsafe {
        steps.iter().all(|&(at, start, ..)| ptr::read((base + at) as *const [u32; 4]) == start)
            && [THREADS, MARK_MERGED].iter().all(|&(at, old, _)| ptr::read((base + at) as *const u32) == old)
    };
    if !is_known { return log("overlap: unfamiliar library, left alone") }
    let changed = unsafe {
        steps.iter().all(|&(at, start, replacement, original)| redirect(base + at, start, replacement, original))
            && [THREADS, MARK_MERGED].iter().all(|&(at, _, new)| { let done = overwrite(base + at, &new.to_le_bytes(), READ_WRITE_EXECUTE); refresh(base + at); done })
    };
    log(&format!("overlap: on: {changed}"));
}

unsafe fn original(address: &AtomicUsize) -> unsafe extern "C" fn(*mut Scheduler) { transmute(address.load(SeqCst)) }

unsafe fn with_lock<T>(lock: *mut usize, action: impl FnOnce() -> T) -> T {
    let call = |at: usize| transmute::<usize, unsafe extern "C" fn(*mut usize)>(BASE.load(SeqCst) + at)(lock);
    call(LOCK);
    let result = action();
    call(UNLOCK);
    result
}

/// Merges the photo in the scheduler's slot, on one of the merge threads.
unsafe extern "C" fn merge(scheduler: *mut Scheduler) {
    let lock = &raw mut (*scheduler).lock;
    let entry = with_lock(lock, || (*scheduler).merging);
    let mut desk = Desk { lock: 0, _entries: [0; 3], merging: entry, _finishing: ptr::null_mut(), _stopping: [0; 4], changes: 0 };
    let start = Instant::now();
    MERGES.lock().unwrap().push(Merge { scheduler, entry, engine: 0, start });
    ENTRY.set(entry);
    original(&ORIGINAL_MERGE)(&mut desk);
    ENTRY.set(ptr::null_mut());
    log(&format!("overlap: photo {} merged after {} ms", (*entry).id, start.elapsed().as_millis()));
    with_lock(lock, || {
        (*entry).state = MERGED;
        MERGES.lock().unwrap().retain(|merge| merge.entry != entry);
        free_slot(scheduler, entry);
        (*scheduler).changes += 1;
    });
}

/// Lets the scheduler start the next photo. Needs its lock.
unsafe fn free_slot(scheduler: *mut Scheduler, entry: *mut Entry) {
    if (*scheduler).merging != entry { return }
    (*scheduler).merging = ptr::null_mut();
    (*scheduler).changes += 1;
}

/// The scheduler's round, called with its lock held. It deletes cancelled photos that aren't in a slot, so those still being merged look uncancelled meanwhile.
unsafe extern "C" fn dispatch(scheduler: *mut Scheduler) {
    let hidden: Vec<_> = MERGES.lock().unwrap().iter().filter(|merge| merge.scheduler == scheduler && (*merge.entry).cancelled).map(|merge| merge.entry).collect();
    for &entry in &hidden { (*entry).cancelled = false }
    original(&ORIGINAL_DISPATCH)(scheduler);
    for &entry in &hidden { (*entry).cancelled = true }
}

/// Picks the engine for this thread's photo: the library's own, or the second one while that is busy.
extern "C" fn pick_engine(own: usize) -> usize {
    let entry = ENTRY.get();
    let mut merges = MERGES.lock().unwrap();
    let is_busy = merges.iter().any(|merge| merge.engine == own && merge.entry != entry);
    let engine = if is_busy { *SECOND_ENGINE.get_or_init(create_engine) } else { own };
    if let Some(merge) = merges.iter_mut().find(|merge| merge.entry == entry) { merge.engine = engine }
    engine
}

/// Kept until the app is closed.
fn create_engine() -> usize {
    unsafe {
        let engine = alloc_zeroed(ENGINE) as usize;
        transmute::<usize, unsafe extern "C" fn(usize, i32)>(BASE.load(SeqCst) + CREATE_ENGINE)(engine, ENGINE_THREAD_PRIORITY);
        engine
    }
}

/// `job` holds its engine in the second field.
unsafe extern "C" fn note_engine(job: usize) -> usize {
    let engine = ptr::read((job + 8) as *const usize);
    DRAWING.set(MERGES.lock().unwrap().iter().find(|merge| merge.engine == engine).copied());
    job
}

/// All frames are combined, so the next photo can start.
unsafe extern "C" fn finish_drawing(argument: usize) -> usize {
    if let Some(Merge { scheduler, entry, start, .. }) = DRAWING.take() {
        log(&format!("overlap: photo {} combined after {} ms", (*entry).id, start.elapsed().as_millis()));
        with_lock(&raw mut (*scheduler).lock, || free_slot(scheduler, entry));
    }
    argument
}

/// Passes the first argument through a function on the way to the original. All other arguments stay as they are.
macro_rules! passing_through {
    ($name:ident, $function:ident, $original:ident) => {
        #[unsafe(naked)]
        unsafe extern "C" fn $name() {
            naked_asm!(
                "stp x29, x30, [sp, #-208]!", "mov x29, sp",
                "stp x1, x2, [sp, #16]", "stp x3, x4, [sp, #32]", "stp x5, x6, [sp, #48]", "stp x7, x8, [sp, #64]",
                "stp q0, q1, [sp, #80]", "stp q2, q3, [sp, #112]", "stp q4, q5, [sp, #144]", "stp q6, q7, [sp, #176]",
                "bl {function}",
                "ldp x1, x2, [sp, #16]", "ldp x3, x4, [sp, #32]", "ldp x5, x6, [sp, #48]", "ldp x7, x8, [sp, #64]",
                "ldp q0, q1, [sp, #80]", "ldp q2, q3, [sp, #112]", "ldp q4, q5, [sp, #144]", "ldp q6, q7, [sp, #176]",
                "ldp x29, x30, [sp], #208",
                "adrp x16, {original}", "ldr x16, [x16, :lo12:{original}]", "br x16",
                function = sym $function, original = sym $original,
            )
        }
    };
}
passing_through!(run_engine, pick_engine, ORIGINAL_RUN);
passing_through!(graphics_job, note_engine, ORIGINAL_JOB);
passing_through!(resolve, finish_drawing, ORIGINAL_RESOLVE);
