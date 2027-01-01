#![cfg_attr(windows, windows_subsystem = "windows")]

#[cfg(windows)]
fn main() -> std::process::ExitCode {
    use windows::core::w;
    use windows::Win32::UI::WindowsAndMessaging::{MessageBoxW, MB_ICONERROR, MB_OK};

    if clink_desktop::windows_ui::run().is_ok() {
        return std::process::ExitCode::SUCCESS;
    }
    // SAFETY: The strings are static and NUL-terminated, and there is no owner window.
    unsafe {
        MessageBoxW(
            None,
            w!("Gboard Clink could not open."),
            w!("Gboard Clink"),
            MB_OK | MB_ICONERROR,
        );
    }
    std::process::ExitCode::FAILURE
}

#[cfg(target_os = "macos")]
fn main() -> std::process::ExitCode {
    eprintln!("Open Gboard Clink.app on macOS.");
    std::process::ExitCode::FAILURE
}

#[cfg(not(any(windows, target_os = "macos")))]
fn main() -> std::process::ExitCode {
    eprintln!("Run gboard-clink.exe to open Gboard Clink on Windows.");
    std::process::ExitCode::FAILURE
}
