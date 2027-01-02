//! Catches the panics of TinyASR, so that an error in it ends one dictation and not the keyboard.
//!
//! `guarded_x` calls `x` from tinyasr.h or tinylid.h. After a panic it returns `failed`, and
//! `guard_take_panic` tells the caller once. What the call worked on must then only be freed.

use core::ffi::{c_char, c_void};
use std::cell::Cell;
use std::panic::{AssertUnwindSafe, catch_unwind};

use tinyasr as _;

#[cfg(not(panic = "unwind"))]
compile_error!("panics can only be caught with panic = \"unwind\"");

thread_local! {
    static PANICKED: Cell<bool> = const { Cell::new(false) };
}

/// 1 if a guarded call on this thread panicked since the last time this was asked.
#[unsafe(no_mangle)]
pub extern "C" fn guard_take_panic() -> i32 {
    PANICKED.replace(false) as i32
}

fn guard<R>(failed: R, call: impl FnOnce() -> R) -> R {
    match catch_unwind(AssertUnwindSafe(call)) {
        Ok(result) => result,
        // The message is not passed on, as it can hold the user's words.
        Err(_) => {
            PANICKED.set(true);
            failed
        }
    }
}

macro_rules! guarded {
    ($($guarded:ident = $name:ident($($arg:ident: $type:ty),*) $(-> $result:ty, $failed:expr)?;)*) => {
        // The build turns these from "C" into "C-unwind" functions: a panic can't leave a "C" one.
        unsafe extern "C-unwind" {
            $(fn $name($($arg: $type),*) $(-> $result)?;)*
        }
        $(
            /// # Safety: as for the function it calls.
            #[unsafe(no_mangle)]
            pub unsafe extern "C" fn $guarded($($arg: $type),*) $(-> $result)? {
                // SAFETY: the caller keeps to the contract of the function in tinyasr.h or tinylid.h.
                guard(($($failed)?), || unsafe { $name($($arg),*) })
            }
        )*
    };
}

const NONE: *mut c_void = core::ptr::null_mut();
const NO_TEXT: *const c_char = core::ptr::null();

guarded! {
    guarded_tinyasr_load_file = tinyasr_load_file(
        asr: *const c_char, vad: *const c_char, err: *mut c_char, err_len: usize) -> *mut c_void, NONE;
    guarded_tinyasr_set_para_file = tinyasr_set_para_file(
        m: *mut c_void, para: *const c_char, err: *mut c_char, err_len: usize) -> i32, 0;
    guarded_tinyasr_free = tinyasr_free(m: *mut c_void);
    guarded_tinyasr_set_threads = tinyasr_set_threads(m: *mut c_void, threads: u32);
    guarded_tinyasr_session_new = tinyasr_session_new(
        m: *const c_void, lang: *const c_char, clock: *const c_void, beam: u32, low_cpu: i32,
        err: *mut c_char, err_len: usize) -> *mut c_void, NONE;
    guarded_tinyasr_session_set_context = tinyasr_session_set_context(
        s: *mut c_void, title: *const c_char, description: *const c_char, caption: *const c_char,
        score: f32);
    guarded_tinyasr_session_push = tinyasr_session_push(
        s: *mut c_void, pcm: *const f32, n: usize) -> *const c_char, NO_TEXT;
    guarded_tinyasr_session_finish = tinyasr_session_finish(s: *mut c_void) -> *const c_char, NO_TEXT;
    guarded_tinyasr_session_free = tinyasr_session_free(s: *mut c_void);
    guarded_tinyasr_file_new = tinyasr_file_new(
        m: *const c_void, lang: *const c_char, beam: u32, err: *mut c_char, err_len: usize)
        -> *mut c_void, NONE;
    guarded_tinyasr_file_set_context = tinyasr_file_set_context(
        f: *mut c_void, title: *const c_char, description: *const c_char, caption: *const c_char,
        score: f32);
    guarded_tinyasr_file_push = tinyasr_file_push(f: *mut c_void, pcm: *const f32, n: usize);
    guarded_tinyasr_file_finish = tinyasr_file_finish(f: *mut c_void);
    guarded_tinyasr_file_next = tinyasr_file_next(f: *mut c_void) -> *const c_char, NO_TEXT;
    guarded_tinyasr_file_free = tinyasr_file_free(f: *mut c_void);
    guarded_tinylid_load = tinylid_load(data: *const u8, len: usize) -> *mut c_void, NONE;
    guarded_tinylid_set_vad = tinylid_set_vad(h: *mut c_void, data: *const u8, len: usize) -> i32, -1;
    guarded_tinylid_speech = tinylid_speech(
        h: *const c_void, audio: *const f32, n: usize, out: *mut f32) -> i64, -1;
    guarded_tinylid_predict = tinylid_predict(
        h: *const c_void, audio: *const f32, n: usize, sample_rate: u32, exact: i32, probs: *mut f32)
        -> i32, -1;
    guarded_tinylid_free = tinylid_free(h: *mut c_void);
}
