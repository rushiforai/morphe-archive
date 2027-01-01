//! Windows clipboard I/O. Clipboard data stays under the Win32 lock until copied.

use std::ffi::c_void;
use std::io;
use std::ptr::{self, NonNull};
use std::slice;

use windows::core::{w, PCWSTR};
use windows::Win32::Foundation::{GlobalFree, HANDLE, HGLOBAL, HWND};
use windows::Win32::System::DataExchange::{
    CloseClipboard, EmptyClipboard, GetClipboardData, GetClipboardSequenceNumber,
    IsClipboardFormatAvailable, OpenClipboard, RegisterClipboardFormatW, SetClipboardData,
};
use windows::Win32::System::Memory::{
    GlobalAlloc, GlobalLock, GlobalSize, GlobalUnlock, GMEM_MOVEABLE,
};
use windows::Win32::UI::WindowsAndMessaging::{
    CreateWindowExW, DestroyWindow, HWND_MESSAGE, WINDOW_EX_STYLE, WINDOW_STYLE,
};

use crate::proto::MAX_TEXT_BYTES;

mod images;
pub(crate) use images::{read_image, write_image};

// Win32's standard CF_UNICODETEXT format identifier.
const UNICODE_TEXT: u32 = 13;
const CLOUD_FORMAT: PCWSTR = w!("CanUploadToCloudClipboard");

pub(crate) fn get_sequence() -> u32 {
    // SAFETY: This function has no arguments and does not acquire the clipboard.
    unsafe { GetClipboardSequenceNumber() }
}

pub(crate) fn read_text() -> io::Result<Option<String>> {
    let _clipboard = Clipboard::open(None)?;
    if !has_format(UNICODE_TEXT) || is_private()? {
        return Ok(None);
    }

    let memory = clipboard_data(UNICODE_TEXT)?;
    // SAFETY: CF_UNICODETEXT owns an HGLOBAL while the clipboard is open.
    let units = unsafe { GlobalSize(memory) } / size_of::<u16>();
    if units == 0 {
        return Ok(None);
    }
    let locked = LockedMemory::new(memory)?;
    // SAFETY: An HGLOBAL allocation is aligned and holds at least `units` UTF-16 code units.
    // Inspect only the maximum transferable size plus the terminating NUL.
    let text = unsafe {
        slice::from_raw_parts(
            locked.ptr.cast::<u16>().as_ptr(),
            units.min(MAX_TEXT_BYTES + 1),
        )
    };
    let Some(end) = text.iter().position(|&unit| unit == 0) else {
        return Ok(None);
    };
    Ok(String::from_utf16(&text[..end])
        .ok()
        .filter(|text| !text.is_empty() && text.len() <= MAX_TEXT_BYTES))
}

pub(crate) fn write_text(text: &str, expected_sequence: u32) -> io::Result<u32> {
    if text.is_empty() || text.len() > MAX_TEXT_BYTES || text.contains('\0') {
        return Err(io::Error::new(
            io::ErrorKind::InvalidInput,
            "invalid clipboard text",
        ));
    }
    let wide: Vec<u16> = text.encode_utf16().chain(std::iter::once(0)).collect();
    let text = MovableMemory::copy_from(&wide)?;
    write_formats(&mut [(UNICODE_TEXT, text)], expected_sequence)
}

fn write_formats(formats: &mut [(u32, MovableMemory)], expected_sequence: u32) -> io::Result<u32> {
    let cloud_format = register_format(CLOUD_FORMAT)?;
    let mut no_cloud = MovableMemory::copy_from(&[0u32])?;
    let owner = ClipboardOwner::new()?;
    let _clipboard = open_clipboard_with_retry(Some(owner.0))?;
    if get_sequence() != expected_sequence {
        return Err(io::Error::new(
            io::ErrorKind::Interrupted,
            "clipboard changed",
        ));
    }

    // SAFETY: The clipboard is open with a valid owner. Prepare all allocations
    // before clearing it, then publish the privacy marker before publishing data.
    unsafe { EmptyClipboard() }.map_err(io::Error::other)?;
    no_cloud.transfer(cloud_format)?;
    for (format, memory) in formats {
        memory.transfer(*format)?;
    }
    Ok(get_sequence())
}

fn open_clipboard_with_retry(owner: Option<HWND>) -> io::Result<Clipboard> {
    for attempt in 0..5 {
        match Clipboard::open(owner) {
            Ok(clipboard) => return Ok(clipboard),
            Err(error) if error.kind() == io::ErrorKind::WouldBlock && attempt < 4 => {
                std::thread::sleep(std::time::Duration::from_millis(15));
            }
            Err(error) => return Err(error),
        }
    }
    unreachable!()
}

fn is_private() -> io::Result<bool> {
    for name in [
        w!("ExcludeClipboardContentFromMonitorProcessing"),
        w!("Clipboard Viewer Ignore"),
    ] {
        if has_format(register_format(name)?) {
            return Ok(true);
        }
    }
    for name in [w!("CanIncludeInClipboardHistory"), CLOUD_FORMAT] {
        let format = register_format(name)?;
        if !has_format(format) {
            continue;
        }
        let memory = clipboard_data(format)?;
        // SAFETY: These formats are defined to hold a DWORD in global memory.
        if unsafe { GlobalSize(memory) } < size_of::<u32>() {
            return Ok(true);
        }
        let locked = LockedMemory::new(memory)?;
        // SAFETY: The validated block contains a DWORD and is still locked.
        if unsafe { locked.ptr.cast::<u32>().as_ptr().read_unaligned() } == 0 {
            return Ok(true);
        }
    }
    Ok(false)
}

fn register_format(name: PCWSTR) -> io::Result<u32> {
    // SAFETY: Only static NUL-terminated UTF-16 names are passed here.
    let format = unsafe { RegisterClipboardFormatW(name) };
    if format == 0 {
        return Err(io::Error::last_os_error());
    }
    Ok(format)
}

fn has_format(format: u32) -> bool {
    // SAFETY: This query accepts a standard or registered clipboard format ID.
    unsafe { IsClipboardFormatAvailable(format) }.is_ok()
}

fn clipboard_data(format: u32) -> io::Result<HGLOBAL> {
    // SAFETY: All callers hold the clipboard open and request an HGLOBAL-backed format.
    let handle = unsafe { GetClipboardData(format) }.map_err(io::Error::other)?;
    Ok(HGLOBAL(handle.0))
}

struct Clipboard;

impl Clipboard {
    fn open(owner: Option<HWND>) -> io::Result<Self> {
        // SAFETY: The owner, if present, is a live window on this thread.
        unsafe { OpenClipboard(owner) }
            .map_err(|error| io::Error::new(io::ErrorKind::WouldBlock, error))?;
        Ok(Self)
    }
}

impl Drop for Clipboard {
    fn drop(&mut self) {
        // SAFETY: OpenClipboard succeeded on this thread.
        let _ = unsafe { CloseClipboard() };
    }
}

struct ClipboardOwner(HWND);

impl ClipboardOwner {
    fn new() -> io::Result<Self> {
        // SAFETY: STATIC is a predefined class. A message-only window supplies
        // an owner without creating a visible window.
        let window = unsafe {
            CreateWindowExW(
                WINDOW_EX_STYLE(0),
                w!("STATIC"),
                w!(""),
                WINDOW_STYLE(0),
                0,
                0,
                0,
                0,
                Some(HWND_MESSAGE),
                None,
                None,
                None,
            )
        }
        .map_err(io::Error::other)?;
        Ok(Self(window))
    }
}

impl Drop for ClipboardOwner {
    fn drop(&mut self) {
        // SAFETY: The window was created on this thread. The clipboard guard
        // has already relinquished the clipboard before the window is destroyed.
        let _ = unsafe { DestroyWindow(self.0) };
    }
}

struct LockedMemory {
    memory: HGLOBAL,
    ptr: NonNull<c_void>,
}

impl LockedMemory {
    fn new(memory: HGLOBAL) -> io::Result<Self> {
        // SAFETY: The handle comes from the open clipboard or GlobalAlloc.
        let ptr =
            NonNull::new(unsafe { GlobalLock(memory) }).ok_or_else(io::Error::last_os_error)?;
        Ok(Self { memory, ptr })
    }
}

impl Drop for LockedMemory {
    fn drop(&mut self) {
        // SAFETY: This guard owns one successful lock. An unlocked block
        // can yield a zero return value even on success.
        let _ = unsafe { GlobalUnlock(self.memory) };
    }
}

struct MovableMemory(Option<HGLOBAL>);

impl MovableMemory {
    fn copy_from<T: Copy>(values: &[T]) -> io::Result<Self> {
        Self::copy_from_parts(&[values])
    }

    fn copy_from_parts<T: Copy>(parts: &[&[T]]) -> io::Result<Self> {
        let bytes = parts.iter().map(|part| size_of_val(*part)).sum();
        // SAFETY: All callers pass bounded, nonempty data buffers.
        let memory = unsafe { GlobalAlloc(GMEM_MOVEABLE, bytes) }.map_err(io::Error::other)?;
        let owned = Self(Some(memory));
        let locked = LockedMemory::new(memory)?;
        let mut offset = 0;
        for part in parts {
            // SAFETY: The new allocation is aligned, contains this entire part, and
            // does not overlap any input. Offset is measured in T elements.
            unsafe {
                ptr::copy_nonoverlapping(
                    part.as_ptr(),
                    locked.ptr.cast::<T>().as_ptr().add(offset),
                    part.len(),
                );
            }
            offset += part.len();
        }
        drop(locked);
        Ok(owned)
    }

    fn transfer(&mut self, format: u32) -> io::Result<()> {
        let memory = self.0.expect("clipboard memory transferred only once");
        // SAFETY: The clipboard is open and the global allocation is unlocked.
        unsafe { SetClipboardData(format, Some(HANDLE(memory.0))) }.map_err(io::Error::other)?;
        self.0 = None; // Windows owns the allocation after successful publication.
        Ok(())
    }
}

impl Drop for MovableMemory {
    fn drop(&mut self) {
        if let Some(memory) = self.0 {
            // SAFETY: This allocation has not been transferred to Windows.
            let _ = unsafe { GlobalFree(Some(memory)) };
        }
    }
}
