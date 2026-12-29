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
struct JniNativeInterface {
    _reserved: [*const c_void; 170],
    get_array_length: Option<unsafe extern "system" fn(JniEnv, JIntArray) -> JInt>,
    _reserved2: [*const c_void; 16],
    get_int_array_elements: Option<unsafe extern "system" fn(JniEnv, JIntArray, *mut JBoolean) -> *mut JInt>,
    _reserved3: [*const c_void; 7],
    release_int_array_elements: Option<unsafe extern "system" fn(JniEnv, JIntArray, *mut JInt, JInt)>,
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

/// Health check returning the Rust core ABI version (300 = v3.0.0).
#[no_mangle]
pub extern "system" fn Java_com_zboard_extension_nativecore_ZBoardNativeCore_nativeCoreVersion(
    _env: JniEnv,
    _cls: JClass,
) -> JInt {
    300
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
