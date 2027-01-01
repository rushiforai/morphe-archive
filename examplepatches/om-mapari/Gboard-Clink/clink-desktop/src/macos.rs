//! C interface for the native macOS menu bar app. AppKit owns clipboard access.

use std::{
    ffi::{CStr, CString},
    io,
    os::raw::c_char,
    time::Duration,
};

use crate::client::{display_name, wait_for_pairing};
use crate::discovery::MdnsDiscovery;
use crate::identity::{default_identity_dir, Identity};
use crate::image_sync::ImageData;
use crate::pairing::QrPayload;
use crate::proto::{MAX_IMAGE_BYTES, MAX_TEXT_BYTES};
use crate::store::Store;
use crate::sync::{self, Clipboard, Status};
use crate::util::now_unix;
use crate::{Error, Result};

// Keep the callback types and event values in sync with ClinkCore.h.
#[repr(C)]
pub struct Callbacks {
    cancelled: extern "C" fn(usize) -> bool,
    event: extern "C" fn(usize, Event, *const u8, usize),
    sequence: extern "C" fn(usize) -> u32,
    read_text: extern "C" fn(usize, *mut u8, usize) -> usize,
    write_text: extern "C" fn(usize, *const u8, usize, u32, *mut u32) -> i32,
    read_image: extern "C" fn(usize, *mut u8, usize) -> usize,
    write_image:
        extern "C" fn(usize, *const u8, usize, *const c_char, u32, u32, u32, *mut u32) -> i32,
}

#[repr(u32)]
enum Event {
    Qr = 1,
    Waiting,
    Connected,
    Disconnected,
    Revoked,
    Error,
}

fn emit(callbacks: &Callbacks, context: usize, event: Event, text: &str) {
    (callbacks.event)(context, event, text.as_ptr(), text.len());
}

struct MacClipboard<'a> {
    callbacks: &'a Callbacks,
    context: usize,
    buffer: Vec<u8>,
}

impl Clipboard for MacClipboard<'_> {
    fn sequence(&self) -> u32 {
        (self.callbacks.sequence)(self.context)
    }

    fn read_text(&mut self) -> io::Result<Option<String>> {
        let length =
            (self.callbacks.read_text)(self.context, self.buffer.as_mut_ptr(), self.buffer.len());
        let text = self
            .buffer
            .get(..length)
            .filter(|bytes| !bytes.is_empty())
            .and_then(|bytes| std::str::from_utf8(bytes).ok())
            .map(str::to_owned);
        self.buffer.fill(0);
        Ok(text)
    }

    fn write_text(&mut self, text: &str, expected: u32) -> io::Result<u32> {
        let mut sequence = expected;
        let result = (self.callbacks.write_text)(
            self.context,
            text.as_ptr(),
            text.len(),
            expected,
            &mut sequence,
        );
        write_result(result, sequence)
    }

    fn read_image(&mut self) -> io::Result<Option<Vec<u8>>> {
        let mut bytes = vec![0; MAX_IMAGE_BYTES as usize];
        let length = (self.callbacks.read_image)(self.context, bytes.as_mut_ptr(), bytes.len());
        bytes.truncate(length);
        bytes.shrink_to_fit();
        Ok((!bytes.is_empty()).then_some(bytes))
    }

    fn write_image(&mut self, image: &ImageData, expected: u32) -> io::Result<u32> {
        let mime = CString::new(image.mime.as_str())?;
        let mut sequence = expected;
        let result = (self.callbacks.write_image)(
            self.context,
            image.bytes.as_ptr(),
            image.bytes.len(),
            mime.as_ptr(),
            image.width,
            image.height,
            expected,
            &mut sequence,
        );
        write_result(result, sequence)
    }
}

fn write_result(result: i32, sequence: u32) -> io::Result<u32> {
    match result {
        0 => Ok(sequence),
        1 => Err(io::ErrorKind::Interrupted.into()),
        -2 => Err(io::ErrorKind::InvalidData.into()),
        _ => Err(io::Error::other("could not write to the pasteboard")),
    }
}

#[no_mangle]
pub extern "C" fn clink_macos_pairing_saved() -> i32 {
    match Store::default_path().and_then(|path| Store::new(path).load()) {
        Ok(Some(_)) => 1,
        Ok(None) => 0,
        Err(_) => -1,
    }
}

/// Runs an operation on the caller's worker thread until it finishes or is cancelled.
///
/// SAFETY: The name must be a valid NUL-terminated string. All callbacks must
/// be valid for this call and only use Rust-provided pointers synchronously.
#[no_mangle]
pub unsafe extern "C" fn clink_macos_run(
    pair: bool,
    name: *const c_char,
    context: usize,
    callbacks: Callbacks,
) -> bool {
    let name = unsafe { CStr::from_ptr(name) }
        .to_str()
        .ok()
        .and_then(display_name)
        .unwrap_or_else(|| "Mac".into());
    let result = tokio::runtime::Builder::new_current_thread()
        .enable_all()
        .build()
        .map_err(Error::from)
        .and_then(|runtime| {
            runtime.block_on(async {
                tokio::select! {
                    biased;
                    _ = wait_for_cancel(context, &callbacks) => Ok(false),
                    result = operate(pair, &name, context, &callbacks) => result.map(|()| true),
                }
            })
        });
    match result {
        Ok(completed) => completed,
        Err(error) => {
            let message = match error {
                Error::Busy => "Clink is already active in another window or console.",
                Error::QrExpired => "The pairing code expired. Choose Pair Phone to try again.",
                Error::NotPaired => "Pair a phone before starting sync.",
                Error::Discovery(_) => "Clink couldn’t discover your phone. Check Wi-Fi and allow Local Network access in System Settings.",
                _ => "Clink couldn’t complete the operation.",
            };
            emit(&callbacks, context, Event::Error, message);
            false
        }
    }
}

async fn wait_for_cancel(context: usize, callbacks: &Callbacks) {
    while !(callbacks.cancelled)(context) {
        tokio::time::sleep(Duration::from_millis(50)).await;
    }
}

async fn operate(pair: bool, name: &str, context: usize, callbacks: &Callbacks) -> Result<()> {
    if pair {
        let _active = sync::lock_operation()?;
        let identity = Identity::load_or_create(&default_identity_dir()?)?;
        let payload = QrPayload::new(identity.device_id(), name, now_unix())?;
        emit(callbacks, context, Event::Qr, &payload.to_link());
        let phone = wait_for_pairing(&MdnsDiscovery, &identity, &payload, |_, _| {}).await?;
        if !(callbacks.cancelled)(context) {
            Store::new(Store::default_path()?).save(&phone)?;
        }
        return Ok(());
    }

    let (_sender, controls) = tokio::sync::mpsc::channel(1);
    let clipboard = MacClipboard {
        callbacks,
        context,
        buffer: vec![0; MAX_TEXT_BYTES],
    };
    sync::run_with_clipboard(name, clipboard, controls, |status| {
        let (event, message) = match status {
            Status::Waiting => (Event::Waiting, ""),
            Status::Connected(name) => {
                emit(callbacks, context, Event::Connected, &name);
                return;
            }
            Status::Disconnected => (Event::Disconnected, ""),
            Status::Revoked => (Event::Revoked, ""),
            Status::Images(enabled) => {
                let _ = enabled;
                return;
            }
        };
        emit(callbacks, context, event, message);
    })
    .await
}

#[cfg(test)]
mod tests {
    use super::*;

    const PNG: &[u8] = b"\x89PNG fixture";

    extern "C" fn cancelled(_: usize) -> bool {
        false
    }
    extern "C" fn event(_: usize, _: Event, _: *const u8, _: usize) {}
    extern "C" fn sequence(_: usize) -> u32 {
        7
    }
    extern "C" fn read_text(_: usize, _: *mut u8, _: usize) -> usize {
        0
    }
    extern "C" fn write_text(_: usize, _: *const u8, _: usize, _: u32, _: *mut u32) -> i32 {
        -1
    }
    // The context selects the result in these two callbacks.
    extern "C" fn read_image(context: usize, output: *mut u8, capacity: usize) -> usize {
        assert_eq!(capacity as u64, MAX_IMAGE_BYTES);
        if context == 0 {
            return 0;
        }
        // SAFETY: The output has room for `capacity` bytes.
        unsafe { output.copy_from_nonoverlapping(PNG.as_ptr(), PNG.len()) };
        PNG.len()
    }
    extern "C" fn write_image(
        context: usize,
        bytes: *const u8,
        length: usize,
        mime: *const c_char,
        width: u32,
        height: u32,
        expected: u32,
        sequence: *mut u32,
    ) -> i32 {
        // SAFETY: The bridge passes valid pointers for the length of this call.
        unsafe {
            assert_eq!(std::slice::from_raw_parts(bytes, length), PNG);
            assert_eq!(CStr::from_ptr(mime).to_str(), Ok("image/png"));
            assert_eq!((width, height, expected), (3, 2, 7));
            *sequence = 9;
        }
        context as i32 - 2
    }

    #[test]
    fn images_cross_the_bridge_in_both_directions() {
        let callbacks = Callbacks {
            cancelled,
            event,
            sequence,
            read_text,
            write_text,
            read_image,
            write_image,
        };
        let clipboard = |context| MacClipboard {
            callbacks: &callbacks,
            context,
            buffer: Vec::new(),
        };
        assert!(clipboard(0).supports_images());
        assert_eq!(clipboard(0).read_image().unwrap(), None);
        assert_eq!(clipboard(1).read_image().unwrap().as_deref(), Some(PNG));

        let image = ImageData {
            bytes: PNG.to_vec(),
            mime: "image/png".into(),
            width: 3,
            height: 2,
        };
        assert_eq!(clipboard(2).write_image(&image, 7).unwrap(), 9);
        let error = |context| {
            clipboard(context)
                .write_image(&image, 7)
                .unwrap_err()
                .kind()
        };
        assert_eq!(error(3), io::ErrorKind::Interrupted);
        assert_eq!(error(0), io::ErrorKind::InvalidData);
        assert_eq!(error(1), io::ErrorKind::Other);
    }
}
