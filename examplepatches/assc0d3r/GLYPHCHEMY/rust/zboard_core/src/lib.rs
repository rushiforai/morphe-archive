//! Z-Board native Rust core (`libzboard_core.so`) for arm64-v8a.
//! Zero external crate dependencies — pure raw JNI ABI for fast, tiny, reliable builds.
//!
//! Provides:
//! - High-speed native StackBlur for custom keyboard wallpapers (ARGB_8888 in-place)
//! - Native analytical spring damping helper for 120fps key-press motion
//! - Native version/health probe for verifying Rust core is loaded

use std::ffi::c_void;

// Minimal JNI types (avoiding external `jni` crate download for offline/fast build)
type JniEnv = *mut *const JniNativeInterface;
type JClass = *mut c_void;
type JIntArray = *mut c_void;
type JInt = i32;
type JFloat = f32;
type JBoolean = u8;

#[repr(C)]
pub struct JniNativeInterface {
    _reserved: [*const c_void; 171],
    get_array_length: Option<unsafe extern "system" fn(JniEnv, JIntArray) -> JInt>,
    _reserved2: [*const c_void; 15],
    get_int_array_elements: Option<unsafe extern "system" fn(JniEnv, JIntArray, *mut JBoolean) -> *mut JInt>,
    _reserved3: [*const c_void; 7],
    release_int_array_elements: Option<unsafe extern "system" fn(JniEnv, JIntArray, *mut JInt, JInt)>,
    _reserved4: [*const c_void; 15],
    set_int_array_region: Option<unsafe extern "system" fn(JniEnv, JIntArray, JInt, JInt, *const JInt)>,
}

/// Fast pure-Rust StackBlur (Mario Klingemann algorithm) operating in-place on ARGB_8888 pixels.
#[no_mangle]
pub unsafe extern "system" fn Java_com_zboard_extension_nativecore_ZBoardNativeCore_nativeStackBlur(
    env: JniEnv,
    _cls: JClass,
    pixels: JIntArray,
    width: JInt,
    height: JInt,
    radius: JInt,
) -> JBoolean {
    if env.is_null() || pixels.is_null() || width <= 0 || height <= 0 || radius < 1 {
        return 0;
    }
    let funcs = *env;
    if funcs.is_null() {
        return 0;
    }
    let get_len = match (*funcs).get_array_length {
        Some(f) => f,
        None => return 0,
    };
    let get_elems = match (*funcs).get_int_array_elements {
        Some(f) => f,
        None => return 0,
    };
    let rel_elems = match (*funcs).release_int_array_elements {
        Some(f) => f,
        None => return 0,
    };

    let expected = (width as usize).saturating_mul(height as usize);
    let len = get_len(env, pixels);
    if len <= 0 || (len as usize) < expected {
        return 0;
    }

    let mut is_copy: JBoolean = 0;
    let ptr = get_elems(env, pixels, &mut is_copy);
    if ptr.is_null() {
        return 0;
    }

    let slice = std::slice::from_raw_parts_mut(ptr, expected);
    stack_blur_argb(slice, width as usize, height as usize, radius.min(64) as usize);

    rel_elems(env, pixels, ptr, 0);
    1
}

/// Native analytical damped spring step (critically damped / underdamped).
#[no_mangle]
pub extern "system" fn Java_com_zboard_extension_nativecore_ZBoardNativeCore_nativeSpringStep(
    _env: JniEnv,
    _cls: JClass,
    value: JFloat,
    velocity: JFloat,
    target: JFloat,
    stiffness: JFloat,
    damping: JFloat,
    dt: JFloat,
) -> JFloat {
    let dt = dt.clamp(0.0, 0.05);
    let force = -stiffness * (value - target) - damping * velocity;
    let next_vel = velocity + force * dt;
    value + next_vel * dt
}

/// Health check returning the Rust core ABI version (321 = v3.2.1).
#[no_mangle]
pub extern "system" fn Java_com_zboard_extension_nativecore_ZBoardNativeCore_nativeCoreVersion(
    _env: JniEnv,
    _cls: JClass,
) -> JInt {
    321
}

/// Integer-packed 0.5s fade-blur transition frame (zero float-array JNI overhead).
/// Uses `out: int[4]` with fixed-point scale `x1000` (e.g. alpha 0.85 -> 850, blur 24px -> 24000).
///
///   out[0] = contentAlpha * 1000 (180..1000)
///   out[1] = blurRadiusPx * 1000
///   out[2] = veilAlpha    * 1000 (0..380)
///   out[3] = scale        * 1000 (985..1000)
///
/// Returns 1 while active, 0 when finished.
#[no_mangle]
pub unsafe extern "system" fn Java_com_zboard_extension_nativecore_ZBoardNativeCore_nativeWindowFadeBlurFrameInt(
    env: JniEnv,
    _cls: JClass,
    elapsed_ms: JInt,
    duration_ms: JInt,
    target_blur_px: JInt,
    dark: JBoolean,
    out: JIntArray,
) -> JBoolean {
    if env.is_null() || out.is_null() || duration_ms <= 0 {
        return 0;
    }
    let funcs = *env;
    if funcs.is_null() {
        return 0;
    }
    let get_len = match (*funcs).get_array_length {
        Some(f) => f,
        None => return 0,
    };
    let set_region = match (*funcs).set_int_array_region {
        Some(f) => f,
        None => return 0,
    };
    if get_len(env, out) < 4 {
        return 0;
    }

    let t = (elapsed_ms as f32 / duration_ms as f32).clamp(0.0, 1.0);
    // C2-continuous quintic smootherstep (zero velocity & zero acceleration at endpoints)
    let smooth = t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    // Fast ease-out cubic so incoming window content becomes readable immediately
    let inv = 1.0 - t;
    let ease_out = 1.0 - inv * inv * inv;

    let content_alpha = 0.22 + 0.78 * ease_out;
    // Soft Gaussian-like blur bloom peaking at ~t=0.35 and settling cleanly to exact targetBlurPx
    let blur_target = target_blur_px.max(0) as f32;
    let blur_px = if blur_target > 0.5 {
        let swell = (std::f32::consts::PI * t.powf(0.82)).sin();
        let start_factor = 0.58 + 0.42 * smooth;
        let peak_boost = 0.20 * swell;
        (blur_target * (start_factor + peak_boost)).clamp(1.0, (blur_target * 1.28).max(blur_target + 6.0))
    } else {
        0.0
    };
    let max_veil = if dark != 0 { 0.36 } else { 0.26 };
    let veil_alpha = max_veil * (1.0 - smooth);
    let scale = 0.985 + 0.015 * smooth;

    let buf: [JInt; 4] = [
        (content_alpha * 1000.0).round() as i32,
        (blur_px * 1000.0).round() as i32,
        (veil_alpha * 1000.0).round() as i32,
        (scale * 1000.0).round() as i32,
    ];
    set_region(env, out, 0, 4, buf.as_ptr());
    if elapsed_ms < duration_ms { 1 } else { 0 }
}

/// Computes selected/unselected AI Writer squircle colors in pure Rust.
/// Guarantees selected option uses a vibrant blue fill and crisp pure white icon + text (never black).
///
/// Writes 4 ARGB ints into `out`:
///   out[0] = fillArgb
///   out[1] = textArgb
///   out[2] = borderArgb
///   out[3] = iconTintArgb
#[no_mangle]
pub unsafe extern "system" fn Java_com_zboard_extension_nativecore_ZBoardNativeCore_nativeAiSquircleColors(
    env: JniEnv,
    _cls: JClass,
    accent_argb: JInt,
    letter_fill_argb: JInt,
    dark: JBoolean,
    active: JBoolean,
    out: JIntArray,
) -> JBoolean {
    if env.is_null() || out.is_null() {
        return 0;
    }
    let funcs = *env;
    if funcs.is_null() {
        return 0;
    }
    let get_len = match (*funcs).get_array_length {
        Some(f) => f,
        None => return 0,
    };
    let set_region = match (*funcs).set_int_array_region {
        Some(f) => f,
        None => return 0,
    };
    if get_len(env, out) < 4 {
        return 0;
    }

    let buf: [JInt; 4] = if active != 0 {
        let ar = ((accent_argb >> 16) & 0xff) as i32;
        let ag = ((accent_argb >> 8) & 0xff) as i32;
        let ab = (accent_argb & 0xff) as i32;
        // Detect if accent is neutral/grey (ACCENT_MATCH_KEYS) or too muted; fall back to crisp Z-Board Blue.
        let max_c = ar.max(ag).max(ab);
        let min_c = ar.min(ag).min(ab);
        let chroma = max_c - min_c;
        let (br, bg, bb) = if chroma >= 48 && ab >= ar {
            (ar, ag, ab)
        } else if dark != 0 {
            (0x2B, 0x7F, 0xFF) // crisp vibrant dark-mode blue (#2B7FFF)
        } else {
            (0x1A, 0x73, 0xE8) // crisp vibrant light-mode blue (#1A73E8)
        };
        let fill = (0xF2u32 << 24) | ((br as u32) << 16) | ((bg as u32) << 8) | (bb as u32);
        // Never use black text/icon on the selected blue squircle: always crisp pure white.
        [fill as i32, 0xFFFFFFFFu32 as i32, 0x80FFFFFFu32 as i32, 0xFFFFFFFFu32 as i32]
    } else {
        let fg = if dark != 0 { 0xF2FFFFFFu32 as i32 } else { 0xE6000000u32 as i32 };
        let border = if dark != 0 { 0x2EFFFFFFu32 as i32 } else { 0x22000000u32 as i32 };
        [letter_fill_argb, fg, border, fg]
    };

    set_region(env, out, 0, 4, buf.as_ptr());
    1
}

/// Fast branch-minimal ARGB linear blend in pure Rust.
#[no_mangle]
pub extern "system" fn Java_com_zboard_extension_nativecore_ZBoardNativeCore_nativeBlendArgb(
    _env: JniEnv,
    _cls: JClass,
    dst: JInt,
    src: JInt,
    t: JFloat,
) -> JInt {
    let t = t.clamp(0.0, 1.0);
    let inv = 1.0 - t;
    let da = ((dst as u32) >> 24) as f32;
    let dr = (((dst as u32) >> 16) & 0xff) as f32;
    let dg = (((dst as u32) >> 8) & 0xff) as f32;
    let db = ((dst as u32) & 0xff) as f32;

    let sa = ((src as u32) >> 24) as f32;
    let sr = (((src as u32) >> 16) & 0xff) as f32;
    let sg = (((src as u32) >> 8) & 0xff) as f32;
    let sb = ((src as u32) & 0xff) as f32;

    let a = (da * inv + sa * t).round().clamp(0.0, 255.0) as u32;
    let r = (dr * inv + sr * t).round().clamp(0.0, 255.0) as u32;
    let g = (dg * inv + sg * t).round().clamp(0.0, 255.0) as u32;
    let b = (db * inv + sb * t).round().clamp(0.0, 255.0) as u32;
    ((a << 24) | (r << 16) | (g << 8) | b) as i32
}

fn stack_blur_argb(pix: &mut [i32], w: usize, h: usize, radius: usize) {
    let wm = w - 1;
    let hm = h - 1;
    let wh = w * h;
    let div = radius + radius + 1;

    let mut r = vec![0i32; wh];
    let mut g = vec![0i32; wh];
    let mut b = vec![0i32; wh];
    let mut vmin = vec![0usize; w.max(h)];

    let mut divsum = (div + 1) >> 1;
    divsum *= divsum;
    let mut dv = vec![0i32; 256 * divsum];
    for (i, v) in dv.iter_mut().enumerate() {
        *v = (i / divsum) as i32;
    }

    let mut stack = vec![[0i32; 3]; div];
    let r1 = (radius + 1) as i32;

    let mut yw = 0usize;
    let mut yi = 0usize;

    for _y in 0..h {
        let (mut rinsum, mut ginsum, mut binsum) = (0i32, 0i32, 0i32);
        let (mut routsum, mut goutsum, mut boutsum) = (0i32, 0i32, 0i32);
        let (mut rsum, mut gsum, mut bsum) = (0i32, 0i32, 0i32);

        for i in -(radius as isize)..=(radius as isize) {
            let idx = yi + i.clamp(0, wm as isize) as usize;
            let p = pix[idx];
            let sir = &mut stack[(i + radius as isize) as usize];
            sir[0] = (p >> 16) & 0xff;
            sir[1] = (p >> 8) & 0xff;
            sir[2] = p & 0xff;
            let rbs = r1 - i.unsigned_abs() as i32;
            rsum += sir[0] * rbs;
            gsum += sir[1] * rbs;
            bsum += sir[2] * rbs;
            if i > 0 {
                rinsum += sir[0];
                ginsum += sir[1];
                binsum += sir[2];
            } else {
                routsum += sir[0];
                goutsum += sir[1];
                boutsum += sir[2];
            }
        }
        let mut stackpointer = radius;

        for x in 0..w {
            r[yi] = dv[rsum as usize];
            g[yi] = dv[gsum as usize];
            b[yi] = dv[bsum as usize];

            rsum -= routsum;
            gsum -= goutsum;
            bsum -= boutsum;

            let stackstart = (stackpointer + div - radius) % div;
            let sir = stack[stackstart];
            routsum -= sir[0];
            goutsum -= sir[1];
            boutsum -= sir[2];

            if yw == 0 {
                vmin[x] = (x + radius + 1).min(wm);
            }
            let p = pix[yw + vmin[x]];
            let s0 = (p >> 16) & 0xff;
            let s1 = (p >> 8) & 0xff;
            let s2 = p & 0xff;
            stack[stackstart] = [s0, s1, s2];

            rinsum += s0;
            ginsum += s1;
            binsum += s2;

            rsum += rinsum;
            gsum += ginsum;
            bsum += binsum;

            stackpointer = (stackpointer + 1) % div;
            let sir2 = stack[stackpointer];

            routsum += sir2[0];
            goutsum += sir2[1];
            boutsum += sir2[2];

            rinsum -= sir2[0];
            ginsum -= sir2[1];
            binsum -= sir2[2];

            yi += 1;
        }
        yw += w;
    }

    for x in 0..w {
        let (mut rinsum, mut ginsum, mut binsum) = (0i32, 0i32, 0i32);
        let (mut routsum, mut goutsum, mut boutsum) = (0i32, 0i32, 0i32);
        let (mut rsum, mut gsum, mut bsum) = (0i32, 0i32, 0i32);

        let mut yp = -(radius as isize) * w as isize;
        for i in -(radius as isize)..=(radius as isize) {
            let yi2 = yp.max(0) as usize + x;
            let sir = &mut stack[(i + radius as isize) as usize];
            sir[0] = r[yi2];
            sir[1] = g[yi2];
            sir[2] = b[yi2];
            let rbs = r1 - i.unsigned_abs() as i32;
            rsum += r[yi2] * rbs;
            gsum += g[yi2] * rbs;
            bsum += b[yi2] * rbs;
            if i > 0 {
                rinsum += sir[0];
                ginsum += sir[1];
                binsum += sir[2];
            } else {
                routsum += sir[0];
                goutsum += sir[1];
                boutsum += sir[2];
            }
            if i < hm as isize {
                yp += w as isize;
            }
        }
        let mut yi2 = x;
        let mut stackpointer = radius;
        for y in 0..h {
            let alpha = (pix[yi2] as u32) & 0xff000000;
            let out_rgb = ((dv[rsum as usize] as u32) << 16)
                | ((dv[gsum as usize] as u32) << 8)
                | (dv[bsum as usize] as u32);
            pix[yi2] = (alpha | out_rgb) as i32;

            rsum -= routsum;
            gsum -= goutsum;
            bsum -= boutsum;

            let stackstart = (stackpointer + div - radius) % div;
            let sir = stack[stackstart];
            routsum -= sir[0];
            goutsum -= sir[1];
            boutsum -= sir[2];

            if x == 0 {
                vmin[y] = (y + r1 as usize).min(hm) * w;
            }
            let p = x + vmin[y];
            let s0 = r[p];
            let s1 = g[p];
            let s2 = b[p];
            stack[stackstart] = [s0, s1, s2];

            rinsum += s0;
            ginsum += s1;
            binsum += s2;

            rsum += rinsum;
            gsum += ginsum;
            bsum += binsum;

            stackpointer = (stackpointer + 1) % div;
            let sir2 = stack[stackpointer];

            routsum += sir2[0];
            goutsum += sir2[1];
            boutsum += sir2[2];

            rinsum -= sir2[0];
            ginsum -= sir2[1];
            binsum -= sir2[2];

            yi2 += w;
        }
    }
}
