//! Runs steps of the camera library on the GPU inside the app. Loaded with `System.loadLibrary("gpusteps")`.
//! Made for AGC 9.6.19 V5.0. Every step falls back to the library's own code if the GPU fails or a call looks different from the recorded ones.

#[path = "gpu/align.rs"]
#[allow(dead_code)]
mod align;
#[path = "gpu/cl.rs"]
#[allow(dead_code)]
mod cl;
#[path = "gpu/finish.rs"]
#[allow(dead_code)]
mod finish;
#[cfg(target_os = "android")]
mod hooks;
#[cfg(target_os = "android")]
mod curve;
#[cfg(target_os = "android")]
mod overlap;
#[cfg(target_os = "android")]
mod waiting;
mod image;
#[cfg_attr(not(target_os = "android"), allow(dead_code))]
mod photo;
#[cfg_attr(not(target_os = "android"), allow(dead_code))]
mod steps;
