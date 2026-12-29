//! Lets merged photos wait while more are being taken, so that finishing them doesn't slow down the camera. The first photos of a series don't wait.
//! `setprop debug.agc.defer <n>` before the app starts lets up to n photos wait, 24 by default. Their pixels move to storage, which frees 75 MB of memory each.
//! If the app is closed, waiting photos are lost, as before.

use std::{env, ffi::c_void, fs::{self, File}, io::Write, os::fd::AsRawFd, slice, sync::{atomic::{AtomicUsize, Ordering::SeqCst}, LazyLock, Mutex}, thread, time::{Duration, Instant}};

use crate::{hooks::{log, mmap, property, READ_WRITE}, image::Image};

/// Finishing continues when nothing has been merged for this long.
const PAUSE: Duration = Duration::from_millis(1500);
/// How many quick photos in a row are finished right away.
const FINISHED_AT_ONCE: usize = 3;
const DEFAULT_LIMIT: usize = 24;
const PAGE: usize = 0x4000;
const CHUNK: usize = 64 * PAGE;
const PRIVATE: i32 = 2;
const FIXED: i32 = 0x10;
const ANONYMOUS: i32 = 0x20;

/// A photo whose whole pages, `start..start + length`, are backed by a file.
struct Photo { start: usize, length: usize, _file: File }

impl Photo {
    /// Whether this is the photo at `host`.
    fn is_at(&self, host: *mut u8) -> bool { self.start == (host as usize & (usize::MAX >> 8)).next_multiple_of(PAGE) }
}

static LIMIT: LazyLock<usize> = LazyLock::new(|| property(c"debug.agc.defer").parse().unwrap_or(DEFAULT_LIMIT));
/// Photos merged since the last pause.
static SERIES: AtomicUsize = AtomicUsize::new(0);
static PHOTOS: Mutex<Vec<Photo>> = Mutex::new(Vec::new());
static LAST_MERGE: Mutex<Option<Instant>> = Mutex::new(None);

/// Notes that a photo is being merged.
pub fn merging() { *LAST_MERGE.lock().unwrap() = Some(Instant::now()) }

/// Must run before a buffer gets a new merged photo.
pub fn prepare(host: *mut u8) {
    if !is_shooting() { SERIES.store(0, SeqCst) }
    SERIES.fetch_add(1, SeqCst);
    merging();
    bring_back(host)
}

fn is_shooting() -> bool { LAST_MERGE.lock().unwrap().is_some_and(|last| last.elapsed() < PAUSE) }

/// Moves a merged photo to storage. Its pixels stay readable at the same address.
pub unsafe fn put(photo: &Image) {
    merging();
    if *LIMIT == 0 || SERIES.load(SeqCst) <= FINISHED_AT_ONCE { return }
    let begin = Instant::now();
    let sides = slice::from_raw_parts(photo.sides, photo.dimensions as usize);
    let bytes = sides.iter().map(|side| side.extent as usize).product::<usize>() * photo.bits as usize / 8;
    match park(photo.host as usize, bytes) {
        Some(parked) => { let mut photos = PHOTOS.lock().unwrap(); photos.push(parked); log(&format!("waiting: {} photos, stored in {:.0?}", photos.len(), begin.elapsed())) }
        None => log("waiting: could not store the photo, it stays in memory"),
    }
}

/// Waits for a pause in shooting or until too many photos wait, then brings the photo back into memory.
pub fn take(host: *mut u8) {
    if !PHOTOS.lock().unwrap().iter().any(|photo| photo.is_at(host)) { return }
    let begin = Instant::now();
    while is_shooting() && PHOTOS.lock().unwrap().len() <= *LIMIT { thread::sleep(Duration::from_millis(30)) }
    let waited = begin.elapsed();
    bring_back(host);
    log(&format!("waiting: finishing after {waited:.0?}, brought back in {:.0?}", begin.elapsed() - waited));
}

fn bring_back(host: *mut u8) {
    let photo = { let mut photos = PHOTOS.lock().unwrap(); photos.iter().position(|photo| photo.is_at(host)).map(|index| photos.remove(index)) };
    if let Some(photo) = photo { unsafe { unpark(&photo) } }
}

/// Replaces the memory by a private view of a file with the same content. Changes to it stay in memory.
unsafe fn park(host: usize, bytes: usize) -> Option<Photo> {
    // Android marks heap addresses in the top byte, which `mmap` rejects.
    let host = host & (usize::MAX >> 8);
    let start = host.next_multiple_of(PAGE);
    let length = ((host + bytes) & !(PAGE - 1)).checked_sub(start)?;
    // Android points this to the app's own cache folder.
    let path = env::temp_dir().join(format!("waiting-{host:x}"));
    let mut file = File::options().read(true).write(true).create(true).truncate(true).open(&path).ok()?;
    // Storage is freed as soon as the file is closed, even after a crash.
    fs::remove_file(&path).ok()?;
    file.write_all(slice::from_raw_parts(start as *const u8, length)).ok()?;
    let mapped = mmap(start as *mut c_void, length, READ_WRITE, PRIVATE | FIXED, file.as_raw_fd(), 0);
    (mapped as usize == start).then_some(Photo { start, length, _file: file })
}

/// Turns the view back into ordinary memory with the current content, because the memory's owner may hand it back to the system.
unsafe fn unpark(photo: &Photo) {
    let mut chunk = vec![0u8; CHUNK];
    for at in (photo.start..photo.start + photo.length).step_by(CHUNK) {
        let part = &mut chunk[..CHUNK.min(photo.start + photo.length - at)];
        part.copy_from_slice(slice::from_raw_parts(at as *const u8, part.len()));
        let mapped = mmap(at as *mut c_void, part.len(), READ_WRITE, PRIVATE | FIXED | ANONYMOUS, -1, 0);
        // On failure the view of the file stays, with the same content.
        if mapped as usize == at { slice::from_raw_parts_mut(at as *mut u8, part.len()).copy_from_slice(part) }
    }
}
