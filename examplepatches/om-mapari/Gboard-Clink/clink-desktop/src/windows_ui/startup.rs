//! Per-user Windows startup registration for the tray app.

use windows::core::{w, PCWSTR};
use windows::Win32::Foundation::ERROR_FILE_NOT_FOUND;
use windows::Win32::System::Registry::{
    RegCloseKey, RegCreateKeyExW, RegDeleteValueW, RegOpenKeyExW, RegQueryValueExW, RegSetValueExW,
    HKEY, HKEY_CURRENT_USER, KEY_QUERY_VALUE, KEY_SET_VALUE, REG_EXPAND_SZ,
    REG_OPTION_NON_VOLATILE, REG_SZ, REG_VALUE_TYPE,
};

use super::to_wide;
use crate::Result;

const RUN_KEY_PATH: PCWSTR = w!("Software\\Microsoft\\Windows\\CurrentVersion\\Run");
const RUN_VALUE_NAME: PCWSTR = w!("Clink");
const LEGACY_RUN_VALUE_NAME: PCWSTR = w!("Clipboard Link");

struct RegKey(HKEY);

impl Drop for RegKey {
    fn drop(&mut self) {
        // SAFETY: `self.0` is a live registry key handle opened by `RegOpenKeyExW`.
        let _ = unsafe { RegCloseKey(self.0) };
    }
}

fn open_run_key(
    access: windows::Win32::System::Registry::REG_SAM_FLAGS,
) -> std::io::Result<RegKey> {
    let mut key = HKEY::default();
    // SAFETY: `RUN_KEY_PATH` is a static NUL-terminated UTF-16 string and `key` is writable.
    let status =
        unsafe { RegOpenKeyExW(HKEY_CURRENT_USER, RUN_KEY_PATH, Some(0), access, &mut key) };
    if status.0 != 0 {
        return Err(std::io::Error::from_raw_os_error(status.0 as i32));
    }
    Ok(RegKey(key))
}

fn create_run_key(
    access: windows::Win32::System::Registry::REG_SAM_FLAGS,
) -> std::io::Result<RegKey> {
    let mut key = HKEY::default();
    // SAFETY: `RUN_KEY_PATH` is a static NUL-terminated UTF-16 string and `key` is writable.
    let status = unsafe {
        RegCreateKeyExW(
            HKEY_CURRENT_USER,
            RUN_KEY_PATH,
            Some(0),
            PCWSTR::null(),
            REG_OPTION_NON_VOLATILE,
            access,
            None,
            &mut key,
            None,
        )
    };
    if status.0 != 0 {
        return Err(std::io::Error::from_raw_os_error(status.0 as i32));
    }
    Ok(RegKey(key))
}

fn normalize_exe_path(path: &std::path::Path) -> String {
    let raw = path.to_string_lossy();
    let trimmed = raw.trim().trim_matches('"');
    let without_prefix = trimmed.strip_prefix(r"\\?\").unwrap_or(trimmed);
    without_prefix.to_ascii_lowercase()
}

fn parse_startup_exe_path(command: &str) -> Option<std::path::PathBuf> {
    let trimmed = command.trim();
    if trimmed.is_empty() {
        return None;
    }
    let path_str = if let Some(rest) = trimmed.strip_prefix('"') {
        rest.split('"').next()?
    } else {
        trimmed
    };
    let path_str = path_str.trim();
    (!path_str.is_empty()).then(|| std::path::PathBuf::from(path_str))
}

fn quote_startup_command(exe_path: &std::path::Path) -> String {
    let raw = exe_path.to_string_lossy();
    let trimmed = raw.trim_matches('"');
    let clean = trimmed.strip_prefix(r"\\?\").unwrap_or(trimmed);
    format!("\"{clean}\"")
}

fn read_run_value(key: &RegKey, value_name: PCWSTR) -> Option<String> {
    let mut value_type = REG_VALUE_TYPE::default();
    let mut bytes = 0u32;
    // SAFETY: Queries only the buffer size for `value_name`.
    let status = unsafe {
        RegQueryValueExW(
            key.0,
            value_name,
            None,
            Some(&mut value_type),
            None,
            Some(&mut bytes),
        )
    };
    if status.0 != 0 || bytes < 2 || (value_type != REG_SZ && value_type != REG_EXPAND_SZ) {
        return None;
    }
    let mut buf = vec![0u16; (bytes as usize).div_ceil(2)];
    let mut read_bytes = (buf.len() * 2) as u32;
    // SAFETY: `buf` is sized for `read_bytes` bytes of UTF-16 registry data.
    let status = unsafe {
        RegQueryValueExW(
            key.0,
            value_name,
            None,
            Some(&mut value_type),
            Some(buf.as_mut_ptr().cast()),
            Some(&mut read_bytes),
        )
    };
    if status.0 != 0 {
        return None;
    }
    let units = (read_bytes as usize / 2).min(buf.len());
    let len = buf[..units].iter().position(|&c| c == 0).unwrap_or(units);
    Some(String::from_utf16_lossy(&buf[..len]))
}

pub(super) fn is_run_on_startup_enabled() -> bool {
    let Ok(key) = open_run_key(KEY_QUERY_VALUE) else {
        return false;
    };
    let Ok(current_exe) = std::env::current_exe() else {
        return false;
    };
    let current_norm = normalize_exe_path(&current_exe);
    let Some(raw) = read_run_value(&key, RUN_VALUE_NAME) else {
        return false;
    };
    let Some(stored) = parse_startup_exe_path(&raw) else {
        return false;
    };
    stored.exists() && normalize_exe_path(&stored) == current_norm
}

fn delete_run_value_if_present(key: &RegKey, value_name: PCWSTR) -> Result<()> {
    // SAFETY: `value_name` is a static NUL-terminated UTF-16 string.
    let status = unsafe { RegDeleteValueW(key.0, value_name) };
    if status.0 != 0 && status != ERROR_FILE_NOT_FOUND {
        return Err(std::io::Error::from_raw_os_error(status.0 as i32).into());
    }
    Ok(())
}

pub(super) fn set_run_on_startup(enabled: bool) -> Result<()> {
    if enabled {
        let key = create_run_key(KEY_SET_VALUE)?;
        let exe = std::env::current_exe()?;
        let wide = to_wide(&quote_startup_command(&exe));
        // SAFETY: `wide` is NUL-terminated UTF-16 and lives for the duration of `RegSetValueExW`.
        let bytes = unsafe {
            std::slice::from_raw_parts(wide.as_ptr().cast::<u8>(), wide.len() * size_of::<u16>())
        };
        let status = unsafe { RegSetValueExW(key.0, RUN_VALUE_NAME, Some(0), REG_SZ, Some(bytes)) };
        if status.0 != 0 {
            return Err(std::io::Error::from_raw_os_error(status.0 as i32).into());
        }
        let _ = delete_run_value_if_present(&key, LEGACY_RUN_VALUE_NAME);
    } else {
        let key = match open_run_key(KEY_SET_VALUE) {
            Ok(key) => key,
            Err(err) if err.raw_os_error() == Some(ERROR_FILE_NOT_FOUND.0 as i32) => return Ok(()),
            Err(err) => return Err(err.into()),
        };
        delete_run_value_if_present(&key, RUN_VALUE_NAME)?;
        let _ = delete_run_value_if_present(&key, LEGACY_RUN_VALUE_NAME);
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn quote_startup_command_strips_extended_prefix_and_quotes() {
        let path = std::path::Path::new(r"\\?\C:\Program Files\Gboard Clink\gboard-clink.exe");
        assert_eq!(
            quote_startup_command(path),
            r#""C:\Program Files\Gboard Clink\gboard-clink.exe""#
        );
    }

    #[test]
    fn parse_startup_exe_path_handles_quoted_and_unquoted_paths() {
        assert_eq!(
            parse_startup_exe_path(r#""C:\Program Files\Gboard Clink\gboard-clink.exe""#),
            Some(std::path::PathBuf::from(
                r"C:\Program Files\Gboard Clink\gboard-clink.exe"
            ))
        );
        assert_eq!(
            parse_startup_exe_path(r"C:\Program Files\Gboard Clink\gboard-clink.exe"),
            Some(std::path::PathBuf::from(
                r"C:\Program Files\Gboard Clink\gboard-clink.exe"
            ))
        );
        assert_eq!(parse_startup_exe_path("   "), None);
    }
}
