use std::env;
use std::fs;
use std::path::PathBuf;
use std::process::Command;

#[path = "src/icon_pixels.rs"]
mod icon_pixels;

fn render_bgra(size: u32) -> Vec<u8> {
    icon_pixels::render_bgra(icon_pixels::IconVariant::Connected, size)
}

fn build_ico(sizes: &[u32]) -> Vec<u8> {
    let mut images = Vec::with_capacity(sizes.len());
    for &size in sizes {
        let pixels = render_bgra(size);
        let and_stride = ((size as usize).div_ceil(32)) * 4;
        let xor_len = (size * size * 4) as usize;
        let and_len = and_stride * size as usize;
        let mut dib = Vec::with_capacity(40 + xor_len + and_len);

        // BITMAPINFOHEADER
        dib.extend_from_slice(&40u32.to_le_bytes());
        dib.extend_from_slice(&(size as i32).to_le_bytes());
        dib.extend_from_slice(&((size * 2) as i32).to_le_bytes());
        dib.extend_from_slice(&1u16.to_le_bytes());
        dib.extend_from_slice(&32u16.to_le_bytes());
        dib.extend_from_slice(&0u32.to_le_bytes());
        dib.extend_from_slice(&(xor_len as u32).to_le_bytes());
        dib.extend_from_slice(&[0u8; 16]);

        // Bottom-up XOR mask
        for y in (0..size as usize).rev() {
            let start = y * size as usize * 4;
            dib.extend_from_slice(&pixels[start..start + size as usize * 4]);
        }

        // Bottom-up 1bpp AND mask
        for y in (0..size as usize).rev() {
            let mut row = vec![0u8; and_stride];
            for x in 0..size as usize {
                let alpha = pixels[(y * size as usize + x) * 4 + 3];
                if alpha == 0 {
                    row[x / 8] |= 0x80 >> (x % 8);
                }
            }
            dib.extend_from_slice(&row);
        }
        images.push((size, dib));
    }

    let mut ico = Vec::new();
    ico.extend_from_slice(&0u16.to_le_bytes());
    ico.extend_from_slice(&1u16.to_le_bytes());
    ico.extend_from_slice(&(images.len() as u16).to_le_bytes());

    let mut offset = 6 + images.len() * 16;
    for (size, dib) in &images {
        let dim = if *size >= 256 { 0u8 } else { *size as u8 };
        ico.push(dim);
        ico.push(dim);
        ico.push(0);
        ico.push(0);
        ico.extend_from_slice(&1u16.to_le_bytes());
        ico.extend_from_slice(&32u16.to_le_bytes());
        ico.extend_from_slice(&(dib.len() as u32).to_le_bytes());
        ico.extend_from_slice(&(offset as u32).to_le_bytes());
        offset += dib.len();
    }
    for (_, dib) in images {
        ico.extend_from_slice(&dib);
    }
    ico
}

fn find_windres(target_arch: &str) -> PathBuf {
    let compiler = match target_arch {
        "x86_64" => "x86_64-w64-mingw32-gcc.exe",
        "x86" => "i686-w64-mingw32-gcc.exe",
        _ => "",
    };
    if !compiler.is_empty() {
        if let Some(path_var) = env::var_os("PATH") {
            for dir in env::split_paths(&path_var) {
                if dir.join(compiler).is_file() {
                    let candidate = dir.join("windres.exe");
                    if candidate.is_file() {
                        return candidate;
                    }
                }
            }
        }
    }
    PathBuf::from("windres")
}

fn main() {
    println!("cargo:rerun-if-changed=build.rs");
    println!("cargo:rerun-if-changed=src/icon_pixels.rs");
    if env::var("CARGO_CFG_TARGET_OS").as_deref() != Ok("windows") {
        return;
    }

    let out_dir = PathBuf::from(env::var_os("OUT_DIR").expect("OUT_DIR missing"));
    let ico_path = out_dir.join("clink.ico");
    let rc_path = out_dir.join("clink.rc");
    let res_path = out_dir.join("clink_res.o");

    fs::write(&ico_path, build_ico(&[16, 24, 32, 48, 64, 128]))
        .expect("failed to write clink.ico");

    let version = concat!(
        env!("CARGO_PKG_VERSION_MAJOR"),
        ".",
        env!("CARGO_PKG_VERSION_MINOR"),
        ".",
        env!("CARGO_PKG_VERSION_PATCH"),
        ".0"
    );
    let resource_version = version.replace('.', ",");
    let rc = format!(
        "1 ICON \"{}\"\n\
         1 VERSIONINFO\n\
         FILEVERSION {resource_version}\n\
         PRODUCTVERSION {resource_version}\n\
         FILEFLAGSMASK 0x3fL\n\
         FILEFLAGS 0x0L\n\
         FILEOS 0x40004L\n\
         FILETYPE 0x1L\n\
         FILESUBTYPE 0x0L\n\
         BEGIN\n\
           BLOCK \"StringFileInfo\"\n\
           BEGIN\n\
             BLOCK \"040904B0\"\n\
             BEGIN\n\
               VALUE \"CompanyName\", \"Gboard Clink\"\n\
               VALUE \"FileDescription\", \"Gboard Clink\"\n\
               VALUE \"FileVersion\", \"{version}\"\n\
               VALUE \"InternalName\", \"gboard-clink\"\n\
               VALUE \"OriginalFilename\", \"gboard-clink.exe\"\n\
               VALUE \"ProductName\", \"Gboard Clink\"\n\
               VALUE \"ProductVersion\", \"{version}\"\n\
             END\n\
           END\n\
           BLOCK \"VarFileInfo\"\n\
           BEGIN\n\
             VALUE \"Translation\", 0x409, 1200\n\
           END\n\
         END\n",
        ico_path.to_string_lossy().replace('\\', "/")
    );
    fs::write(&rc_path, rc).expect("failed to write clink.rc");

    let target_env = env::var("CARGO_CFG_TARGET_ENV").unwrap_or_default();
    if target_env == "gnu" {
        let target_arch = env::var("CARGO_CFG_TARGET_ARCH").unwrap_or_default();
        let windres = find_windres(&target_arch);
        let windres_target = match target_arch.as_str() {
            "x86_64" => Some("pe-x86-64"),
            "x86" => Some("pe-i386"),
            _ => None,
        };
        let mut cmd = Command::new(&windres);
        if let Some(target) = windres_target {
            cmd.args(["-F", target]);
        }
        let status = cmd
            .args([
                "-i",
                rc_path.to_str().unwrap(),
                "-o",
                res_path.to_str().unwrap(),
                "-O",
                "coff",
            ])
            .status()
            .expect("failed to run windres");
        assert!(status.success(), "windres failed with {status}");
        println!("cargo:rustc-link-arg-bin=gboard-clink={}", res_path.display());
    }
}
