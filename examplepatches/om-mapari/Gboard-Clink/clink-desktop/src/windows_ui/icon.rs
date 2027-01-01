//! Programmatic Win32 tray and window icons (pure Rust, DPI-scaled).

use std::ffi::c_void;
use std::ptr;

use windows::core::BOOL;
use windows::Win32::Graphics::Gdi::{
    CreateBitmap, CreateDIBSection, DeleteObject, BITMAPINFO, BITMAPINFOHEADER, BI_RGB,
    DIB_RGB_COLORS, HGDIOBJ,
};
use windows::Win32::UI::WindowsAndMessaging::{CreateIconIndirect, HICON, ICONINFO};

use super::model::IconState;

#[path = "../icon_pixels.rs"]
mod icon_pixels;

fn variant_for(state: IconState) -> icon_pixels::IconVariant {
    match state {
        IconState::Unpaired => icon_pixels::IconVariant::Unpaired,
        IconState::Paused => icon_pixels::IconVariant::Paused,
        IconState::Waiting => icon_pixels::IconVariant::Waiting,
        IconState::Connected => icon_pixels::IconVariant::Connected,
        IconState::Pairing => icon_pixels::IconVariant::Pairing,
    }
}

/// Render a 32-bit BGRA pixel buffer (`size * size * 4` bytes) for `state`.
pub(super) fn render_bgra(state: IconState, size: u32) -> Vec<u8> {
    icon_pixels::render_bgra(variant_for(state), size)
}

/// Build a native Win32 `HICON` of `size` x `size` pixels for `state`.
pub(super) fn create_hicon(state: IconState, size: i32) -> windows::core::Result<HICON> {
    let size = size.clamp(16, 128);
    let pixels = render_bgra(state, size as u32);
    let info = BITMAPINFO {
        bmiHeader: BITMAPINFOHEADER {
            biSize: size_of::<BITMAPINFOHEADER>() as u32,
            biWidth: size,
            biHeight: -size, // Top-down DIB.
            biPlanes: 1,
            biBitCount: 32,
            biCompression: BI_RGB.0,
            ..Default::default()
        },
        ..Default::default()
    };

    let mut bits: *mut c_void = ptr::null_mut();
    // SAFETY: `info` is initialized, and `bits` receives a writable pixel buffer owned by `color`.
    let color = unsafe { CreateDIBSection(None, &info, DIB_RGB_COLORS, &mut bits, None, 0) }?;
    if bits.is_null() {
        // SAFETY: `color` is a valid GDI bitmap handle.
        let _ = unsafe { DeleteObject(HGDIOBJ(color.0)) };
        return Err(windows::core::Error::from_thread());
    }
    // SAFETY: `CreateDIBSection` allocated `size * size * 4` bytes at `bits`.
    unsafe {
        ptr::copy_nonoverlapping(pixels.as_ptr(), bits.cast::<u8>(), pixels.len());
    }

    // 1bpp all-zero mask lets Windows use the 32-bit per-pixel alpha channel in `color`.
    let stride_bytes = (size as usize).div_ceil(16) * 2;
    let mask_bytes = vec![0u8; stride_bytes * size as usize];
    // SAFETY: `mask_bytes` has at least `stride_bytes * size` bytes for a 1bpp bitmap.
    let mask = unsafe { CreateBitmap(size, size, 1, 1, Some(mask_bytes.as_ptr().cast())) };
    if mask.is_invalid() {
        let _ = unsafe { DeleteObject(HGDIOBJ(color.0)) };
        return Err(windows::core::Error::from_thread());
    }

    let icon_info = ICONINFO {
        fIcon: BOOL(1),
        xHotspot: 0,
        yHotspot: 0,
        hbmMask: mask,
        hbmColor: color,
    };
    // SAFETY: `icon_info` references two live GDI bitmaps; `CreateIconIndirect` copies them.
    let icon = unsafe { CreateIconIndirect(&icon_info) };
    // SAFETY: Both bitmaps are no longer needed after `CreateIconIndirect`.
    unsafe {
        let _ = DeleteObject(HGDIOBJ(mask.0));
        let _ = DeleteObject(HGDIOBJ(color.0));
    }
    icon
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn icons_have_expected_size_transparency_and_distinct_states() {
        let states = [
            IconState::Connected,
            IconState::Waiting,
            IconState::Paused,
            IconState::Unpaired,
            IconState::Pairing,
        ];

        for &size in &[16u32, 20, 24, 32, 48, 64, 128] {
            let rendered: Vec<Vec<u8>> = states.iter().map(|&s| render_bgra(s, size)).collect();
            for buf in &rendered {
                assert_eq!(buf.len(), (size * size * 4) as usize);
                assert_eq!(buf[3], 0); // Top-left corner is transparent.
            }
            for i in 0..rendered.len() {
                for j in (i + 1)..rendered.len() {
                    assert_ne!(rendered[i], rendered[j]);
                }
            }
        }

        // Exact integer multiples of 16 render crisp uniform blocks without edge blur.
        let icon32 = render_bgra(IconState::Connected, 32);
        let icon16 = render_bgra(IconState::Connected, 16);
        for gy in 0..16usize {
            for gx in 0..16usize {
                let src = &icon16[(gy * 16 + gx) * 4..(gy * 16 + gx + 1) * 4];
                for dy in 0..2 {
                    for dx in 0..2 {
                        let px = gx * 2 + dx;
                        let py = gy * 2 + dy;
                        let dst = &icon32[(py * 32 + px) * 4..(py * 32 + px + 1) * 4];
                        assert_eq!(dst, src);
                    }
                }
            }
        }
    }

    #[test]
    fn create_hicon_succeeds_for_tray_and_window_sizes() {
        use windows::Win32::UI::WindowsAndMessaging::DestroyIcon;

        for &size in &[16, 24, 32] {
            for state in [
                IconState::Connected,
                IconState::Waiting,
                IconState::Paused,
                IconState::Unpaired,
                IconState::Pairing,
            ] {
                let hicon = create_hicon(state, size).expect("HICON creation should succeed");
                assert!(!hicon.is_invalid());
                // SAFETY: `hicon` was just created by `CreateIconIndirect`.
                unsafe { DestroyIcon(hicon).expect("DestroyIcon should succeed") };
            }
        }
    }
}
