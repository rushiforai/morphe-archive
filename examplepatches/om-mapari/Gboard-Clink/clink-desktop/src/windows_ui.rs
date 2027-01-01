//! Native Windows system tray UI with a foreground-only popup menu and QR pairing window.

mod icon;
mod model;
mod startup;

use std::cell::RefCell;
use std::ffi::c_void;
use std::future::Future;
use std::sync::mpsc::{self, Receiver, Sender};
use std::time::Duration;

use qrcode::{Color, QrCode};
use tokio::runtime::{Builder, Runtime};
use tokio::sync::{mpsc as tokio_mpsc, oneshot};
use windows::core::{w, PCWSTR, PWSTR};
use windows::Win32::Foundation::{
    CloseHandle, GetLastError, ERROR_ALREADY_EXISTS, HANDLE, HINSTANCE, HWND,
    LPARAM, LRESULT, POINT, RECT, WPARAM,
};
use windows::Win32::Graphics::Gdi::{
    BeginPaint, CreateFontIndirectW, DeleteObject, EndPaint, FillRect, GetStockObject,
    GetSysColorBrush, InvalidateRect, BLACK_BRUSH, COLOR_WINDOW, DEFAULT_GUI_FONT, HBRUSH,
    HFONT, HGDIOBJ, LOGFONTW, PAINTSTRUCT, WHITE_BRUSH,
};
use windows::Win32::System::LibraryLoader::GetModuleHandleW;
use windows::Win32::System::Threading::CreateMutexW;
use windows::Win32::UI::HiDpi::{
    AdjustWindowRectExForDpi, GetDpiForSystem, GetDpiForWindow, GetSystemMetricsForDpi,
    SetProcessDpiAwarenessContext, SystemParametersInfoForDpi,
    DPI_AWARENESS_CONTEXT_PER_MONITOR_AWARE_V2,
};
use windows::Win32::UI::Input::KeyboardAndMouse::SetFocus;
use windows::Win32::UI::Shell::{
    Shell_NotifyIconW, NIF_ICON, NIF_MESSAGE, NIF_SHOWTIP, NIF_TIP, NIM_ADD, NIM_DELETE,
    NIM_MODIFY, NIM_SETVERSION, NIN_SELECT, NOTIFYICONDATAW, NOTIFYICONDATAW_0,
    NOTIFYICON_VERSION_4,
};
use windows::Win32::UI::WindowsAndMessaging::*;

use crate::client::{default_desktop_name, wait_for_pairing};
use crate::discovery::MdnsDiscovery;
use crate::identity::{app_data_dir, default_identity_dir, Identity};
use crate::pairing::QrPayload;
use crate::store::{PairedPhone, Store};
use crate::sync::{self, Status};
use crate::util::{now_unix, sha256_hex};
use crate::{Error, Result};

use icon::create_hicon;
use model::{IconState, MenuModel, SyncPhase, UiState};
use startup::{is_run_on_startup_enabled, set_run_on_startup};

const TITLE: PCWSTR = w!("Gboard Clink");
const QR_FRAME: WINDOW_STYLE = WINDOW_STYLE(WS_CAPTION.0 | WS_SYSMENU.0 | WS_MINIMIZEBOX.0);
const EX_STYLE: WINDOW_EX_STYLE = WINDOW_EX_STYLE(0);

const TRAY_ICON_ID: u32 = 1;
const ACTIVITY_TIMER: usize = 1;
const WM_TRAY_CALLBACK: u32 = WM_APP + 1;
const WM_APP_FOCUS_EXISTING: u32 = WM_APP + 2;
const NIN_KEYSELECT: u32 = NIN_SELECT | 1;

const CMD_STATUS: u32 = 1001;
const CMD_TOGGLE_SYNC: u32 = 1002;
const CMD_TOGGLE_IMAGES: u32 = 1003;
const CMD_PAIR: u32 = 1004;
const CMD_TOGGLE_STARTUP: u32 = 1005;
const CMD_QUIT: u32 = 1006;

const QR_WIDTH: i32 = 406;
const QR_HEIGHT: i32 = 410;
const QR_CANCEL_ID: usize = IDCANCEL.0 as usize;

struct PairingCode {
    width: i32,
    pixels: Vec<Color>,
    expires: u64,
    remaining: u64,
}

#[derive(Clone, Copy, PartialEq, Eq)]
enum JobKind {
    Sync,
    Pairing,
}

enum Finished {
    Paired(PairedPhone),
    Revoked,
    Cancelled,
}

enum Event {
    Status(u64, Status),
    Finished(u64, Result<Finished>),
}

struct QrControls {
    heading: HWND,
    detail: HWND,
    cancel: HWND,
}

struct TrayIcon {
    owner: HWND,
    added: bool,
    state: Option<IconState>,
    hicon: Option<HICON>,
    last_tip: String,
}

impl TrayIcon {
    fn new(owner: HWND) -> Self {
        Self {
            owner,
            added: false,
            state: None,
            hicon: None,
            last_tip: String::new(),
        }
    }

    fn nid(&self, icon: Option<HICON>, tip: Option<&str>) -> NOTIFYICONDATAW {
        let mut flags = NIF_MESSAGE | NIF_SHOWTIP;
        if icon.is_some() {
            flags |= NIF_ICON;
        }
        if tip.is_some() {
            flags |= NIF_TIP;
        }
        let mut nid = NOTIFYICONDATAW {
            cbSize: size_of::<NOTIFYICONDATAW>() as u32,
            hWnd: self.owner,
            uID: TRAY_ICON_ID,
            uFlags: flags,
            uCallbackMessage: WM_TRAY_CALLBACK,
            hIcon: icon.unwrap_or_default(),
            Anonymous: NOTIFYICONDATAW_0 {
                uVersion: NOTIFYICON_VERSION_4,
            },
            ..Default::default()
        };
        if let Some(tip) = tip {
            copy_wide_truncated(tip, &mut nid.szTip);
        }
        nid
    }

    fn ensure_icon(&mut self, state: IconState) -> Option<HICON> {
        if self.state == Some(state) && self.hicon.is_some() {
            return None;
        }
        // SAFETY: Queries the system small-icon metric for the current system DPI.
        let size = unsafe { GetSystemMetricsForDpi(SM_CXSMICON, GetDpiForSystem()) }.max(16);
        let hicon = create_hicon(state, size).ok()?;
        self.state = Some(state);
        self.hicon.replace(hicon)
    }

    fn add_or_restore(&mut self, state: IconState, tip: &str) {
        let old = self.ensure_icon(state);
        let nid = self.nid(self.hicon, Some(tip));
        // SAFETY: `nid` points to a valid initialized `NOTIFYICONDATAW` owned by this UI thread.
        unsafe {
            if !Shell_NotifyIconW(NIM_ADD, &nid).as_bool() {
                let _ = Shell_NotifyIconW(NIM_DELETE, &nid);
                if !Shell_NotifyIconW(NIM_ADD, &nid).as_bool() {
                    if let Some(old) = old {
                        let _ = DestroyIcon(old);
                    }
                    self.added = false;
                    return;
                }
            }
            let _ = Shell_NotifyIconW(NIM_SETVERSION, &nid);
        }
        if let Some(old) = old {
            // SAFETY: `old` is no longer referenced by the shell icon after `NIM_ADD`.
            let _ = unsafe { DestroyIcon(old) };
        }
        self.added = true;
        self.last_tip = tip.to_owned();
    }

    fn update(&mut self, state: IconState, tip: &str) {
        if !self.added {
            self.add_or_restore(state, tip);
            return;
        }
        let icon_changed = self.state != Some(state) || self.hicon.is_none();
        let old = if icon_changed {
            self.ensure_icon(state)
        } else {
            None
        };
        let tip_changed = self.last_tip != tip;
        if !icon_changed && !tip_changed {
            return;
        }
        let nid = self.nid(
            icon_changed.then_some(self.hicon).flatten(),
            tip_changed.then_some(tip),
        );
        // SAFETY: `nid` is initialized on the UI thread that owns `self.owner`.
        let ok = unsafe { Shell_NotifyIconW(NIM_MODIFY, &nid).as_bool() };
        if let Some(old) = old {
            // SAFETY: `old` was replaced in `self.hicon`.
            let _ = unsafe { DestroyIcon(old) };
        }
        if ok {
            if tip_changed {
                self.last_tip = tip.to_owned();
            }
        } else {
            self.add_or_restore(state, tip);
        }
    }

    fn remove(&mut self) {
        if self.added {
            let nid = self.nid(None, None);
            // SAFETY: Removes the tray icon owned by `self.owner`.
            let _ = unsafe { Shell_NotifyIconW(NIM_DELETE, &nid) };
            self.added = false;
        }
        if let Some(hicon) = self.hicon.take() {
            // SAFETY: Destroys the last cached `HICON` owned by `TrayIcon`.
            let _ = unsafe { DestroyIcon(hicon) };
        }
        self.state = None;
    }
}

impl Drop for TrayIcon {
    fn drop(&mut self) {
        self.remove();
    }
}

struct InstanceMutex(HANDLE);

impl InstanceMutex {
    fn acquire(scope_tag: &str) -> std::io::Result<Option<Self>> {
        let name = to_wide(&format!("Local\\ClinkTray_{scope_tag}"));
        // SAFETY: `name` is a NUL-terminated UTF-16 string.
        let handle = unsafe { CreateMutexW(None, false, PCWSTR(name.as_ptr())) }?;
        // SAFETY: `GetLastError` checks immediately whether `CreateMutexW` opened an existing mutex.
        if unsafe { GetLastError() } == ERROR_ALREADY_EXISTS {
            // SAFETY: `handle` is valid and we must close it before exiting.
            let _ = unsafe { CloseHandle(handle) };
            return Ok(None);
        }
        Ok(Some(Self(handle)))
    }
}

impl Drop for InstanceMutex {
    fn drop(&mut self) {
        // SAFETY: `self.0` is an open Win32 mutex handle owned by this process.
        let _ = unsafe { CloseHandle(self.0) };
    }
}

struct App {
    instance: HINSTANCE,
    tray_window: HWND,
    qr_window: HWND,
    qr_class: Vec<u16>,
    qr_controls: Option<QrControls>,
    qr_icon_small: Option<HICON>,
    qr_icon_big: Option<HICON>,
    qr_font: Option<HFONT>,
    taskbar_created_msg: u32,
    tray: Option<TrayIcon>,
    runtime: Runtime,
    events: Sender<Event>,
    messages: Receiver<Event>,
    next_job_id: u64,
    active_job_id: Option<u64>,
    active_job_kind: Option<JobKind>,
    cancel: Option<oneshot::Sender<()>>,
    controls_tx: Option<tokio_mpsc::Sender<bool>>,
    pairing_code: Option<PairingCode>,
    state: UiState,
    pending_error: Option<Error>,
    modal_open: bool,
    quitting: bool,
}

impl App {
    fn new(instance: HINSTANCE, qr_class: Vec<u16>, taskbar_created_msg: u32) -> std::io::Result<Self> {
        let (events, messages) = mpsc::channel();
        let paired = Store::default_path()
            .and_then(|path| Store::new(path).load())
            .ok()
            .flatten();
        let mut state = UiState::new(paired);
        state.run_on_startup = is_run_on_startup_enabled();
        Ok(Self {
            instance,
            tray_window: HWND::default(),
            qr_window: HWND::default(),
            qr_class,
            qr_controls: None,
            qr_icon_small: None,
            qr_icon_big: None,
            qr_font: None,
            taskbar_created_msg,
            tray: None,
            runtime: Builder::new_multi_thread()
                .worker_threads(2)
                .enable_all()
                .build()?,
            events,
            messages,
            next_job_id: 0,
            active_job_id: None,
            active_job_kind: None,
            cancel: None,
            controls_tx: None,
            pairing_code: None,
            state,
            pending_error: None,
            modal_open: false,
            quitting: false,
        })
    }

    fn refresh_tray(&mut self) {
        let model = self.state.menu_model();
        if let Some(tray) = self.tray.as_mut() {
            tray.update(model.icon, &model.tooltip);
        }
    }

    fn start_job<F>(
        &mut self,
        kind: JobKind,
        make_job: impl FnOnce(u64) -> F,
    ) -> Result<u64>
    where
        F: Future<Output = Result<Finished>> + Send + 'static,
    {
        // SAFETY: `self.tray_window` is a live window owned by this UI thread.
        if unsafe { SetTimer(Some(self.tray_window), ACTIVITY_TIMER, 200, None) } == 0 {
            return Err(std::io::Error::last_os_error().into());
        }
        self.next_job_id += 1;
        let job_id = self.next_job_id;
        let job = make_job(job_id);
        let (cancel, requested) = oneshot::channel();
        let events = self.events.clone();
        self.active_job_id = Some(job_id);
        self.active_job_kind = Some(kind);
        self.cancel = Some(cancel);
        self.runtime.spawn(async move {
            let outcome = tokio::select! {
                biased;
                _ = requested => Ok(Finished::Cancelled),
                outcome = job => outcome,
            };
            let _ = events.send(Event::Finished(job_id, outcome));
        });
        Ok(job_id)
    }

    fn start_sync(&mut self) -> Result<()> {
        if self.active_job_id.is_some() || self.state.pairing_active {
            return Ok(());
        }
        self.refresh_pairing_from_store();
        if self.state.paired.is_none() {
            self.refresh_tray();
            return Err(Error::NotPaired);
        }
        let (controls_tx, controls_rx) = tokio_mpsc::channel(8);
        let events = self.events.clone();
        self.controls_tx = Some(controls_tx);
        if let Err(err) = self.start_job(JobKind::Sync, |job_id| async move {
            sync::run_with_controls(&default_desktop_name(), controls_rx, |status| {
                let _ = events.send(Event::Status(job_id, status));
            })
            .await?;
            Ok(Finished::Revoked)
        }) {
            self.controls_tx = None;
            return Err(err);
        }
        self.state.start_sync();
        self.refresh_tray();
        Ok(())
    }

    fn stop_sync(&mut self, pair_after: bool) {
        self.controls_tx = None;
        self.state.begin_stop_sync(pair_after);
        if let Some(cancel) = self.cancel.take() {
            let _ = cancel.send(());
        }
        self.refresh_tray();
    }

    fn pair(&mut self, resume_sync: bool) -> Result<()> {
        if self.state.pairing_active {
            self.focus_qr_window();
            return Ok(());
        }
        if self.active_job_id.is_some() {
            self.state.pending_pair_after_stop = true;
            return Ok(());
        }
        let operation = sync::lock_operation()?;
        let identity = Identity::load_or_create(&default_identity_dir()?)?;
        let store = Store::new(Store::default_path()?);
        let payload = QrPayload::new(identity.device_id(), &default_desktop_name(), now_unix())?;
        let qr = QrCode::new(payload.to_link())
            .map_err(|_| Error::QrInvalid("pairing QR could not be generated".into()))?;
        let code = PairingCode {
            width: qr.width() as i32,
            pixels: qr.to_colors(),
            expires: payload.expires_at,
            remaining: payload.expires_at.saturating_sub(now_unix()),
        };
        self.pairing_code = Some(code);
        if let Err(err) = self.open_or_reuse_qr_window() {
            self.pairing_code = None;
            return Err(err);
        }
        if let Err(err) = self.start_job(JobKind::Pairing, |_| async move {
            let _operation = operation;
            let phone = wait_for_pairing(&MdnsDiscovery, &identity, &payload, |_, _| {}).await?;
            store.save(&phone)?;
            Ok(Finished::Paired(phone))
        }) {
            self.pairing_code = None;
            self.close_qr_window();
            return Err(err);
        }
        self.state.start_pairing(resume_sync);
        self.render_qr_window();
        self.refresh_tray();
        Ok(())
    }

    fn cancel_pairing(&mut self) {
        self.pairing_code = None;
        self.close_qr_window();
        if let Some(cancel) = self.cancel.take() {
            let _ = cancel.send(());
        }
    }

    fn refresh_pairing_from_store(&mut self) {
        if let Ok(phone) = Store::default_path().and_then(|path| Store::new(path).load()) {
            self.state.paired = phone;
        }
    }

    fn open_or_reuse_qr_window(&mut self) -> Result<()> {
        if !self.qr_window.0.is_null() {
            self.focus_qr_window();
            return Ok(());
        }
        // SAFETY: All window, GDI, and icon calls execute on the UI thread owning `App`.
        unsafe {
            let sys_dpi = GetDpiForSystem().max(96);
            let rect = qr_outer_rect(sys_dpi);
            let width = rect.right - rect.left;
            let height = rect.bottom - rect.top;
            let (x, y) = centered_pos(width, height);
            // `GWLP_USERDATA` for the QR window points to the same `RefCell<App>` stored in `tray_window`.
            let app_ref = GetWindowLongPtrW(self.tray_window, GWLP_USERDATA) as *const c_void;
            let window = CreateWindowExW(
                EX_STYLE,
                PCWSTR(self.qr_class.as_ptr()),
                TITLE,
                QR_FRAME,
                x,
                y,
                width,
                height,
                None,
                None,
                Some(self.instance),
                Some(app_ref),
            )
            .map_err(std::io::Error::other)?;
            let controls = match qr_controls_for(window, self.instance) {
                Ok(controls) => controls,
                Err(error) => {
                    let _ = DestroyWindow(window);
                    return Err(std::io::Error::other(error).into());
                }
            };
            let window_dpi = dpi(window);
            let small_size = GetSystemMetricsForDpi(SM_CXSMICON, window_dpi).max(16);
            if let Ok(icon) = create_hicon(IconState::Pairing, small_size) {
                self.qr_icon_small = Some(icon);
                SendMessageW(
                    window,
                    WM_SETICON,
                    Some(WPARAM(ICON_SMALL as usize)),
                    Some(LPARAM(icon.0 as isize)),
                );
            }
            let big_size = GetSystemMetricsForDpi(SM_CXICON, window_dpi).max(32);
            if let Ok(icon) = create_hicon(IconState::Pairing, big_size) {
                self.qr_icon_big = Some(icon);
                SendMessageW(
                    window,
                    WM_SETICON,
                    Some(WPARAM(ICON_BIG as usize)),
                    Some(LPARAM(icon.0 as isize)),
                );
            }
            self.qr_window = window;
            let cancel = controls.cancel;
            self.qr_controls = Some(controls);
            self.apply_qr_font(window_dpi);
            self.fit_qr_window();
            self.render_qr_window();
            let _ = ShowWindow(window, SW_SHOW);
            let _ = SetForegroundWindow(window);
            let _ = SetFocus(Some(cancel));
        }
        Ok(())
    }

    fn focus_qr_window(&mut self) {
        if self.qr_window.0.is_null() || unsafe { !IsWindow(Some(self.qr_window)).as_bool() } {
            self.qr_window = HWND::default();
            self.qr_controls = None;
            if self.pairing_code.is_some() {
                let _ = self.open_or_reuse_qr_window();
            }
            return;
        }
        // SAFETY: `self.qr_window` is a live window owned by this UI thread.
        unsafe {
            let show_cmd = if IsIconic(self.qr_window).as_bool() {
                SW_RESTORE
            } else {
                SW_SHOW
            };
            let _ = ShowWindow(self.qr_window, show_cmd);
            let _ = SetForegroundWindow(self.qr_window);
        }
    }

    fn apply_qr_font(&mut self, window_dpi: u32) {
        let Some(controls) = &self.qr_controls else {
            return;
        };
        let mut lf = LOGFONTW::default();
        // SAFETY: Queries the DPI-scaled UI message/icon title font metrics for `window_dpi`.
        let ok = unsafe {
            SystemParametersInfoForDpi(
                SPI_GETICONTITLELOGFONT.0,
                size_of::<LOGFONTW>() as u32,
                Some((&mut lf as *mut LOGFONTW).cast()),
                0,
                window_dpi,
            )
        }
        .is_ok();
        let new_font = if ok {
            // SAFETY: `lf` is initialized by `SystemParametersInfoForDpi`.
            let font = unsafe { CreateFontIndirectW(&lf) };
            (!font.0.is_null()).then_some(font)
        } else {
            None
        };
        let wparam = match new_font {
            Some(font) => WPARAM(font.0 as usize),
            // SAFETY: Fallback to system-owned `DEFAULT_GUI_FONT`.
            None => WPARAM(unsafe { GetStockObject(DEFAULT_GUI_FONT) }.0 as usize),
        };
        for handle in [controls.heading, controls.detail, controls.cancel] {
            // SAFETY: Controls belong to this UI thread.
            unsafe {
                SendMessageW(handle, WM_SETFONT, Some(wparam), Some(LPARAM(1)));
            }
        }
        if let Some(old) = self.qr_font.take() {
            // SAFETY: `old` is no longer selected into any control.
            let _ = unsafe { DeleteObject(HGDIOBJ(old.0)) };
        }
        self.qr_font = new_font;
    }

    fn free_qr_resources(&mut self) {
        if let Some(icon) = self.qr_icon_small.take() {
            // SAFETY: `qr_window` is already destroyed or closing.
            let _ = unsafe { DestroyIcon(icon) };
        }
        if let Some(icon) = self.qr_icon_big.take() {
            // SAFETY: `qr_window` is already destroyed or closing.
            let _ = unsafe { DestroyIcon(icon) };
        }
        if let Some(font) = self.qr_font.take() {
            // SAFETY: Controls are destroyed with `qr_window`.
            let _ = unsafe { DeleteObject(HGDIOBJ(font.0)) };
        }
    }

    fn close_qr_window(&mut self) {
        self.qr_controls = None;
        if !self.qr_window.0.is_null() {
            let window = self.qr_window;
            self.qr_window = HWND::default();
            // SAFETY: Destroying the QR window on the UI thread; `WM_DESTROY` only cleans up QR state.
            let _ = unsafe { DestroyWindow(window) };
        }
        self.free_qr_resources();
    }

    fn fit_qr_window(&self) {
        if self.qr_window.0.is_null() {
            return;
        }
        let rect = qr_outer_rect(dpi(self.qr_window));
        // SAFETY: `self.qr_window` is live and owned by this UI thread.
        let _ = unsafe {
            SetWindowPos(
                self.qr_window,
                None,
                0,
                0,
                rect.right - rect.left,
                rect.bottom - rect.top,
                SWP_NOMOVE | SWP_NOZORDER | SWP_NOACTIVATE,
            )
        };
    }

    fn render_qr_window(&self) {
        let (Some(controls), Some(code)) = (&self.qr_controls, &self.pairing_code) else {
            return;
        };
        if self.qr_window.0.is_null() {
            return;
        }
        set_text(controls.heading, "Scan to pair");
        set_text(
            controls.detail,
            &format!(
                "Scan with your phone and confirm pairing. Expires in {} s.",
                code.remaining
            ),
        );
        set_text(controls.cancel, "Cancel");

        let d = dpi(self.qr_window);
        let s = |v| scale(v, d);
        let mut rect = RECT::default();
        // SAFETY: `self.qr_window` and child controls are live on this UI thread.
        unsafe {
            let _ = GetClientRect(self.qr_window, &mut rect);
            let margin = s(22);
            let width = rect.right - margin * 2;
            let _ = MoveWindow(controls.heading, margin, s(20), width, s(22), true);
            let _ = MoveWindow(controls.detail, margin, s(48), width, s(38), true);
            let _ = MoveWindow(
                controls.cancel,
                margin,
                rect.bottom - s(51),
                s(116),
                s(30),
                true,
            );
            let _ = InvalidateRect(Some(self.qr_window), None, true);
        }
    }

    fn update_qr_countdown(&self) {
        let (Some(controls), Some(code)) = (&self.qr_controls, &self.pairing_code) else {
            return;
        };
        if self.qr_window.0.is_null() {
            return;
        }
        set_text(
            controls.detail,
            &format!(
                "Scan with your phone and confirm pairing. Expires in {} s.",
                code.remaining
            ),
        );
        if code.remaining == 0 {
            // SAFETY: `self.qr_window` is live on this UI thread.
            let _ = unsafe { InvalidateRect(Some(self.qr_window), None, true) };
        }
    }

    fn paint_qr(&self) {
        if self.qr_window.0.is_null() {
            return;
        }
        let mut paint = PAINTSTRUCT::default();
        // SAFETY: `WM_PAINT` is on the owning UI thread; `EndPaint` always follows `BeginPaint`.
        unsafe {
            let dc = BeginPaint(self.qr_window, &mut paint);
            if let Some(code) = &self.pairing_code {
                if code.remaining > 0 {
                    let d = dpi(self.qr_window);
                    let module = (scale(240, d) / (code.width + 8)).max(1);
                    let side = (code.width + 8) * module;
                    let left = (scale(QR_WIDTH, d) - side) / 2;
                    let top = scale(99, d);
                    let white = HBRUSH(GetStockObject(WHITE_BRUSH).0);
                    let black = HBRUSH(GetStockObject(BLACK_BRUSH).0);
                    FillRect(
                        dc,
                        &RECT {
                            left,
                            top,
                            right: left + side,
                            bottom: top + side,
                        },
                        white,
                    );
                    for (index, &pixel) in code.pixels.iter().enumerate() {
                        if pixel == Color::Dark {
                            let x = left + (4 + index as i32 % code.width) * module;
                            let y = top + (4 + index as i32 / code.width) * module;
                            FillRect(
                                dc,
                                &RECT {
                                    left: x,
                                    top: y,
                                    right: x + module,
                                    bottom: y + module,
                                },
                                black,
                            );
                        }
                    }
                }
            }
            let _ = EndPaint(self.qr_window, &paint);
        }
    }

    fn poll(&mut self) -> Option<Error> {
        let mut tray_changed = false;
        let mut qr_changed = false;
        let mut deferred_error: Option<Error> = None;

        while let Ok(event) = self.messages.try_recv() {
            match event {
                Event::Status(job_id, status) => {
                    if self.active_job_id == Some(job_id) && self.active_job_kind == Some(JobKind::Sync) {
                        self.state.on_status(status);
                        tray_changed = true;
                    }
                }
                Event::Finished(job_id, outcome) => {
                    if self.active_job_id != Some(job_id) {
                        continue;
                    }
                    let kind = self.active_job_kind.take();
                    self.active_job_id = None;
                    self.cancel = None;
                    self.controls_tx = None;
                    // SAFETY: The timer and `tray_window` are owned by this UI thread.
                    let _ = unsafe { KillTimer(Some(self.tray_window), ACTIVITY_TIMER) };

                    match kind {
                        Some(JobKind::Pairing) => {
                            self.pairing_code = None;
                            self.close_qr_window();
                            let phone = match outcome {
                                Ok(Finished::Paired(phone)) => Some(phone),
                                Ok(Finished::Cancelled) | Ok(Finished::Revoked) => None,
                                Err(err) => {
                                    deferred_error = Some(err);
                                    None
                                }
                            };
                            let should_start = self.state.finish_pairing(phone);
                            if should_start && !self.quitting {
                                if let Err(err) = self.start_sync() {
                                    deferred_error.get_or_insert(err);
                                }
                            }
                        }
                        Some(JobKind::Sync) => match outcome {
                            Ok(Finished::Revoked) => {
                                self.state.finish_sync_revoked();
                            }
                            Ok(Finished::Cancelled) | Ok(Finished::Paired(_)) => {
                                self.state.finish_sync_stopped();
                            }
                            Err(err) => {
                                self.refresh_pairing_from_store();
                                self.state.finish_sync_stopped();
                                self.state.pending_pair_after_stop = false;
                                deferred_error = Some(err);
                            }
                        },
                        None => {}
                    }
                    tray_changed = true;

                    if !self.quitting && self.state.pending_pair_after_stop {
                        self.state.pending_pair_after_stop = false;
                        if let Err(err) = self.pair(true) {
                            let _ = self.start_sync();
                            deferred_error = Some(err);
                        }
                    }
                }
            }
        }

        if let Some(code) = &mut self.pairing_code {
            let remaining = code.expires.saturating_sub(now_unix());
            if code.remaining != remaining {
                code.remaining = remaining;
                qr_changed = true;
            }
        }

        if qr_changed {
            self.update_qr_countdown();
        }
        if tray_changed {
            self.refresh_tray();
        }
        deferred_error
    }

    fn quit(&mut self) {
        self.quitting = true;
        self.state.pending_pair_after_stop = false;
        self.controls_tx = None;
        if let Some(cancel) = self.cancel.take() {
            let _ = cancel.send(());
        }
        self.close_qr_window();
        if let Some(tray) = self.tray.as_mut() {
            tray.remove();
        }
        if !self.tray_window.0.is_null() {
            let window = self.tray_window;
            self.tray_window = HWND::default();
            // SAFETY: Destroying `tray_window` triggers `PostQuitMessage(0)` on this UI thread.
            let _ = unsafe { DestroyWindow(window) };
        }
    }
}

fn error_message(error: &Error) -> String {
    match error {
        Error::Busy => "Gboard Clink is active in another window or console.".into(),
        Error::NotPaired => "No phone is paired. Select Pair phone to connect a phone.".into(),
        Error::QrExpired => {
            "The pairing code expired. Open Gboard Clink in the tray to try again.".into()
        }
        Error::PairingRejected(code) => format!("The phone rejected pairing ({code})."),
        Error::ProofMismatch => "Pairing verification failed. Check the pairing code and try again.".into(),
        Error::Discovery(_) => "Could not find a phone on the local network.".into(),
        _ => "Gboard Clink stopped. Check your phone and try again.".into(),
    }
}

fn build_popup_menu(model: &MenuModel) -> windows::core::Result<HMENU> {
    // SAFETY: Creates a new Win32 popup menu owned until `DestroyMenu`.
    let menu = unsafe { CreatePopupMenu() }?;
    let mut pos = 0u32;

    let mut insert = |id: u32, ftype: MENU_ITEM_TYPE, fstate: MENU_ITEM_STATE, label: Option<&str>| -> windows::core::Result<()> {
        let mut wide = label.map(to_wide).unwrap_or_default();
        let info = MENUITEMINFOW {
            cbSize: size_of::<MENUITEMINFOW>() as u32,
            fMask: MIIM_ID | MIIM_FTYPE | MIIM_STATE | if label.is_some() { MIIM_STRING } else { MENU_ITEM_MASK(0) },
            fType: ftype,
            fState: fstate,
            wID: id,
            dwTypeData: if label.is_some() {
                PWSTR(wide.as_mut_ptr())
            } else {
                PWSTR::null()
            },
            ..Default::default()
        };
        // SAFETY: `menu` is valid and `wide` stays alive through `InsertMenuItemW`.
        unsafe { InsertMenuItemW(menu, pos, true, &info) }?;
        pos += 1;
        Ok(())
    };

    if let Err(err) = (|| -> windows::core::Result<()> {
        insert(CMD_STATUS, MFT_STRING, MFS_DISABLED, Some(&model.status_text))?;
        insert(0, MFT_SEPARATOR, MFS_ENABLED, None)?;

        let sync_state = if model.toggle_sync_enabled {
            MFS_ENABLED
        } else {
            MFS_DISABLED
        };
        insert(CMD_TOGGLE_SYNC, MFT_STRING, sync_state, Some(model.toggle_sync_label))?;

        let mut img_state = if model.images_enabled {
            MFS_ENABLED
        } else {
            MFS_DISABLED
        };
        if model.images_checked {
            img_state |= MFS_CHECKED;
        }
        insert(CMD_TOGGLE_IMAGES, MFT_STRING, img_state, Some("Sync &Screenshots"))?;

        let pair_state = if model.pair_enabled {
            MFS_ENABLED
        } else {
            MFS_DISABLED
        };
        insert(CMD_PAIR, MFT_STRING, pair_state, Some(model.pair_label))?;

        let mut startup_state = MFS_ENABLED;
        if model.run_on_startup_checked {
            startup_state |= MFS_CHECKED;
        }
        insert(CMD_TOGGLE_STARTUP, MFT_STRING, startup_state, Some("Run on &startup"))?;

        insert(0, MFT_SEPARATOR, MFS_ENABLED, None)?;
        insert(CMD_QUIT, MFT_STRING, MFS_ENABLED, Some("&Quit"))?;
        Ok(())
    })() {
        // SAFETY: Clean up the partially built menu on failure.
        let _ = unsafe { DestroyMenu(menu) };
        return Err(err);
    }

    Ok(menu)
}

fn show_error_dialog(data: &RefCell<App>, error: Error) {
    let text = error_message(&error);
    {
        let Ok(mut app) = data.try_borrow_mut() else {
            return;
        };
        if app.quitting {
            return;
        }
        if app.modal_open {
            if app.pending_error.is_none() {
                app.pending_error = Some(error);
            }
            return;
        }
        app.modal_open = true;
    }
    let wide = to_wide(&text);
    // SAFETY: No `RefCell<App>` borrow is held across this modal `MessageBoxW` loop.
    unsafe {
        MessageBoxW(
            None,
            PCWSTR(wide.as_ptr()),
            TITLE,
            MB_OK | MB_ICONWARNING | MB_SETFOREGROUND,
        );
    }
    let queued = if let Ok(mut app) = data.try_borrow_mut() {
        app.modal_open = false;
        if app.quitting {
            None
        } else {
            app.pending_error.take()
        }
    } else {
        None
    };
    if let Some(next_err) = queued {
        show_error_dialog(data, next_err);
    }
}

fn show_tray_menu(data: &RefCell<App>, mut x: i32, mut y: i32) {
    let deferred_err = {
        let Ok(mut app) = data.try_borrow_mut() else {
            return;
        };
        if app.modal_open || app.quitting {
            return;
        }
        app.poll()
    };
    if let Some(err) = deferred_err {
        show_error_dialog(data, err);
    }

    let (tray_window, menu, snap_sync_paused, snap_sync_active, snap_pairing_active) = {
        let Ok(mut app) = data.try_borrow_mut() else {
            return;
        };
        if app.modal_open || app.quitting {
            return;
        }
        app.state.run_on_startup = is_run_on_startup_enabled();
        let model = app.state.menu_model();
        let Ok(menu) = build_popup_menu(&model) else {
            return;
        };
        app.modal_open = true;
        let paused = matches!(app.state.sync, SyncPhase::Paused);
        let active = matches!(app.state.sync, SyncPhase::Waiting | SyncPhase::Connected { .. });
        (app.tray_window, menu, paused, active, app.state.pairing_active)
    };

    if x == 0 && y == 0 {
        let mut pt = POINT::default();
        // SAFETY: `pt` is writable.
        if unsafe { GetCursorPos(&mut pt) }.is_ok() {
            x = pt.x;
            y = pt.y;
        }
    }

    // SAFETY: Required by Win32 (`TrackPopupMenuEx`) so clicking outside or pressing Esc closes
    // the menu, and no `RefCell<App>` borrow is held during the modal menu message loop.
    let selected = unsafe {
        let _ = SetForegroundWindow(tray_window);
        let cmd = TrackPopupMenuEx(
            menu,
            (TPM_RIGHTBUTTON | TPM_RETURNCMD | TPM_NONOTIFY).0,
            x,
            y,
            tray_window,
            None,
        );
        let _ = PostMessageW(Some(tray_window), WM_NULL, WPARAM(0), LPARAM(0));
        let _ = DestroyMenu(menu);
        cmd.0 as u32
    };

    let (action_result, queued_err): (Option<std::result::Result<(), Error>>, Option<Error>) = {
        let Ok(mut app) = data.try_borrow_mut() else {
            return;
        };
        app.modal_open = false;
        if app.quitting {
            return;
        }
        let (res, queued) = match selected {
            CMD_TOGGLE_SYNC => {
                let r = if app.state.paired.is_some() && !app.state.pairing_active && !snap_pairing_active {
                    match &app.state.sync {
                        SyncPhase::Paused if snap_sync_paused => Some(app.start_sync()),
                        SyncPhase::Waiting | SyncPhase::Connected { .. } if snap_sync_active => {
                            app.stop_sync(false);
                            None
                        }
                        _ => None,
                    }
                } else {
                    None
                };
                (r, app.pending_error.take())
            }
            CMD_TOGGLE_IMAGES => {
                if let Some(requested) = app.state.toggle_images_request() {
                    if let Some(tx) = &app.controls_tx {
                        let _ = tx.try_send(requested);
                    }
                }
                (None, app.pending_error.take())
            }
            CMD_PAIR => {
                if app.state.pairing_active {
                    app.focus_qr_window();
                    (None, app.pending_error.take())
                } else if snap_pairing_active {
                    (None, app.pending_error.take())
                } else if let Some(phone) = app.state.paired.clone() {
                    let sync_running = matches!(
                        app.state.sync,
                        SyncPhase::Waiting | SyncPhase::Connected { .. }
                    );
                    let display_name = model::sanitize_display_name(&phone.phone_name);
                    let name = if display_name.is_empty() {
                        "your current phone"
                    } else {
                        &display_name
                    };
                    let prompt = if sync_running {
                        format!(
                            "Pair a different phone?\n\nSync will pause while pairing. Your current pairing with \"{name}\" stays saved until a new phone finishes pairing."
                        )
                    } else {
                        format!(
                            "Pair a different phone?\n\nYour current pairing with \"{name}\" stays saved until a new phone finishes pairing."
                        )
                    };
                    app.modal_open = true;
                    drop(app);

                    let wide_prompt = to_wide(&prompt);
                    // SAFETY: No `RefCell<App>` borrow is held across `MessageBoxW`.
                    let choice = unsafe {
                        MessageBoxW(
                            None,
                            PCWSTR(wide_prompt.as_ptr()),
                            TITLE,
                            MB_YESNO | MB_ICONQUESTION | MB_DEFBUTTON2 | MB_SETFOREGROUND,
                        )
                    };

                    let Ok(mut app) = data.try_borrow_mut() else {
                        return;
                    };
                    app.modal_open = false;
                    let r = if app.quitting || choice != IDYES || app.state.pairing_active {
                        None
                    } else if matches!(
                        app.state.sync,
                        SyncPhase::Waiting | SyncPhase::Connected { .. }
                    ) {
                        app.stop_sync(true);
                        None
                    } else {
                        Some(app.pair(false))
                    };
                    (r, app.pending_error.take())
                } else {
                    let r = Some(app.pair(false));
                    (r, app.pending_error.take())
                }
            }
            CMD_TOGGLE_STARTUP => {
                let target = !app.state.run_on_startup;
                let r = match set_run_on_startup(target) {
                    Ok(()) => {
                        app.state.run_on_startup = target;
                        None
                    }
                    Err(err) => Some(Err(err)),
                };
                (r, app.pending_error.take())
            }
            CMD_QUIT => {
                app.quit();
                (None, None)
            }
            _ => (None, app.pending_error.take()),
        };
        (res, queued)
    };

    if let Some(err) = queued_err {
        show_error_dialog(data, err);
    }
    if let Some(Err(error)) = action_result {
        show_error_dialog(data, error);
    }
}

fn scale(value: i32, dpi: u32) -> i32 {
    (value * dpi as i32 + 48) / 96
}

fn dpi(window: HWND) -> u32 {
    // SAFETY: Queries DPI for an existing HWND on this UI thread.
    unsafe { GetDpiForWindow(window) }.max(96)
}

fn qr_outer_rect(dpi: u32) -> RECT {
    let mut rect = RECT {
        left: 0,
        top: 0,
        right: scale(QR_WIDTH, dpi),
        bottom: scale(QR_HEIGHT, dpi),
    };
    // SAFETY: `rect` is initialized and writable.
    let _ = unsafe { AdjustWindowRectExForDpi(&mut rect, QR_FRAME, false, EX_STYLE, dpi) };
    rect
}

fn centered_pos(width: i32, height: i32) -> (i32, i32) {
    let mut work = RECT::default();
    // SAFETY: `work` is writable; falls back to `CW_USEDEFAULT` if `SystemParametersInfoW` fails.
    if unsafe { SystemParametersInfoW(SPI_GETWORKAREA, 0, Some((&mut work as *mut RECT).cast()), SYSTEM_PARAMETERS_INFO_UPDATE_FLAGS(0)) }.is_ok() {
        let x = work.left + ((work.right - work.left - width) / 2).max(0);
        let y = work.top + ((work.bottom - work.top - height) / 2).max(0);
        (x, y)
    } else {
        (CW_USEDEFAULT, CW_USEDEFAULT)
    }
}

fn to_wide(value: &str) -> Vec<u16> {
    value.encode_utf16().chain(Some(0)).collect()
}

fn copy_wide_truncated(value: &str, dest: &mut [u16]) {
    if dest.is_empty() {
        return;
    }
    dest.fill(0);
    let max_units = dest.len() - 1;
    let mut written = 0usize;
    for ch in value.chars() {
        let mut buf = [0u16; 2];
        let encoded = ch.encode_utf16(&mut buf);
        if written + encoded.len() > max_units {
            break;
        }
        dest[written..written + encoded.len()].copy_from_slice(encoded);
        written += encoded.len();
    }
}

fn set_text(window: HWND, value: &str) {
    let wide = to_wide(value);
    // SAFETY: `SetWindowTextW` reads the NUL-terminated buffer before returning.
    let _ = unsafe { SetWindowTextW(window, PCWSTR(wide.as_ptr())) };
}

fn qr_controls_for(parent: HWND, instance: HINSTANCE) -> windows::core::Result<QrControls> {
    let make = |kind, style, id| unsafe {
        CreateWindowExW(
            EX_STYLE,
            kind,
            w!(""),
            WS_CHILD | WS_VISIBLE | style,
            0,
            0,
            1,
            1,
            Some(parent),
            Some(HMENU(id as *mut c_void)),
            Some(instance),
            None,
        )
    };
    let no_prefix = WINDOW_STYLE(0x80); // SS_NOPREFIX preserves ampersands.
    let controls = QrControls {
        heading: make(w!("STATIC"), no_prefix, 0)?,
        detail: make(w!("STATIC"), no_prefix, 0)?,
        cancel: make(
            w!("BUTTON"),
            WS_TABSTOP | WINDOW_STYLE(BS_DEFPUSHBUTTON as u32),
            QR_CANCEL_ID,
        )?,
    };
    // SAFETY: The controls belong to this UI thread; `DEFAULT_GUI_FONT` is system-owned.
    unsafe {
        let font = GetStockObject(DEFAULT_GUI_FONT);
        for handle in [controls.heading, controls.detail, controls.cancel] {
            SendMessageW(
                handle,
                WM_SETFONT,
                Some(WPARAM(font.0 as usize)),
                Some(LPARAM(1)),
            );
        }
    }
    Ok(controls)
}

unsafe extern "system" fn tray_procedure(
    window: HWND,
    message: u32,
    wparam: WPARAM,
    lparam: LPARAM,
) -> LRESULT {
    match message {
        WM_NCCREATE => {
            // SAFETY: `WM_NCCREATE` provides a valid `CREATESTRUCTW`.
            let create = unsafe { &*(lparam.0 as *const CREATESTRUCTW) };
            unsafe {
                SetWindowLongPtrW(window, GWLP_USERDATA, create.lpCreateParams as isize);
            }
        }
        WM_DESTROY => {
            let data = unsafe { GetWindowLongPtrW(window, GWLP_USERDATA) } as *const RefCell<App>;
            if let Some(data) = unsafe { data.as_ref() } {
                if let Ok(mut app) = data.try_borrow_mut() {
                    if let Some(tray) = app.tray.as_mut() {
                        tray.remove();
                    }
                }
            }
            unsafe { PostQuitMessage(0) };
            return LRESULT(0);
        }
        WM_NCDESTROY => unsafe {
            SetWindowLongPtrW(window, GWLP_USERDATA, 0);
        },
        _ => {}
    }

    let data = unsafe { GetWindowLongPtrW(window, GWLP_USERDATA) } as *const RefCell<App>;
    let Some(data) = (unsafe { data.as_ref() }) else {
        return unsafe { DefWindowProcW(window, message, wparam, lparam) };
    };

    if message == WM_TRAY_CALLBACK {
        let event = (lparam.0 & 0xFFFF) as u32;
        if matches!(event, NIN_SELECT | NIN_KEYSELECT | WM_CONTEXTMENU) {
            let x = (wparam.0 & 0xFFFF) as i16 as i32;
            let y = ((wparam.0 >> 16) & 0xFFFF) as i16 as i32;
            show_tray_menu(data, x, y);
            return LRESULT(0);
        }
        return LRESULT(0);
    }

    let taskbar_created_msg = {
        let Ok(app) = data.try_borrow() else {
            return unsafe { DefWindowProcW(window, message, wparam, lparam) };
        };
        app.taskbar_created_msg
    };
    if taskbar_created_msg != 0 && message == taskbar_created_msg {
        if let Ok(mut app) = data.try_borrow_mut() {
            let model = app.state.menu_model();
            if let Some(tray) = app.tray.as_mut() {
                tray.add_or_restore(model.icon, &model.tooltip);
            }
        }
        return LRESULT(0);
    }

    if !matches!(
        message,
        WM_APP_FOCUS_EXISTING | WM_CLOSE | WM_ENDSESSION | WM_TIMER
    ) || (message == WM_TIMER && wparam.0 != ACTIVITY_TIMER)
    {
        return unsafe { DefWindowProcW(window, message, wparam, lparam) };
    }

    let deferred_error = {
        let Ok(mut app) = data.try_borrow_mut() else {
            return unsafe { DefWindowProcW(window, message, wparam, lparam) };
        };
        match message {
            WM_TIMER if wparam.0 == ACTIVITY_TIMER => app.poll(),
            WM_APP_FOCUS_EXISTING => {
                app.focus_qr_window();
                None
            }
            WM_CLOSE => {
                app.quit();
                None
            }
            WM_ENDSESSION if wparam.0 != 0 => {
                app.quit();
                None
            }
            _ => None,
        }
    };

    if let Some(err) = deferred_error {
        show_error_dialog(data, err);
    }
    LRESULT(0)
}

unsafe extern "system" fn qr_procedure(
    window: HWND,
    message: u32,
    wparam: WPARAM,
    lparam: LPARAM,
) -> LRESULT {
    match message {
        WM_NCCREATE => {
            // SAFETY: `WM_NCCREATE` provides a valid `CREATESTRUCTW`.
            let create = unsafe { &*(lparam.0 as *const CREATESTRUCTW) };
            unsafe {
                SetWindowLongPtrW(window, GWLP_USERDATA, create.lpCreateParams as isize);
            }
        }
        WM_NCDESTROY => unsafe {
            SetWindowLongPtrW(window, GWLP_USERDATA, 0);
        },
        _ => {}
    }

    let data = unsafe { GetWindowLongPtrW(window, GWLP_USERDATA) } as *const RefCell<App>;
    let Some(data) = (unsafe { data.as_ref() }) else {
        return unsafe { DefWindowProcW(window, message, wparam, lparam) };
    };

    // Never hold `RefCell<App>` across `DefWindowProcW` (for example during `WM_SYSCOMMAND`,
    // which synchronously dispatches `WM_CLOSE` back to this procedure).
    let handled = matches!(message, WM_PAINT | WM_SIZE | WM_DPICHANGED | WM_CLOSE | WM_DESTROY)
        || (message == WM_COMMAND && wparam.0 & 0xFFFF == QR_CANCEL_ID);
    if !handled {
        return unsafe { DefWindowProcW(window, message, wparam, lparam) };
    }

    if let Ok(mut app) = data.try_borrow_mut() {
        match message {
            WM_COMMAND if wparam.0 & 0xFFFF == QR_CANCEL_ID => app.cancel_pairing(),
            WM_PAINT => app.paint_qr(),
            WM_SIZE => app.render_qr_window(),
            WM_DPICHANGED => {
                // SAFETY: `WM_DPICHANGED` supplies the proposed top-level window `RECT`.
                let rect = unsafe { &*(lparam.0 as *const RECT) };
                let _ = unsafe {
                    SetWindowPos(
                        window,
                        None,
                        rect.left,
                        rect.top,
                        rect.right - rect.left,
                        rect.bottom - rect.top,
                        SWP_NOZORDER | SWP_NOACTIVATE,
                    )
                };
                app.apply_qr_font(dpi(window));
                app.render_qr_window();
            }
            WM_CLOSE => app.cancel_pairing(),
            WM_DESTROY if app.qr_window == window => {
                app.qr_window = HWND::default();
                app.qr_controls = None;
                app.free_qr_resources();
                if app.state.pairing_active {
                    app.cancel_pairing();
                }
            }
            _ => {}
        }
        return LRESULT(0);
    }

    if message == WM_CLOSE {
        // Re-try on the message queue if a transient borrow is active rather than letting
        // `DefWindowProcW` destroy the window without cancelling pairing.
        let _ = unsafe { PostMessageW(Some(window), WM_CLOSE, WPARAM(0), LPARAM(0)) };
        return LRESULT(0);
    }

    unsafe { DefWindowProcW(window, message, wparam, lparam) }
}

/// Start the native Windows system tray application. Auto-starts sync when a phone is paired.
pub fn run() -> std::result::Result<(), Box<dyn std::error::Error>> {
    let scope_tag = {
        let raw = app_data_dir()
            .map(|p| p.to_string_lossy().into_owned())
            .unwrap_or_else(|_| "default".to_owned());
        sha256_hex(raw.as_bytes())[..16].to_owned()
    };
    let tray_class = to_wide(&format!("ClinkTrayWindow_{scope_tag}"));
    let qr_class = to_wide(&format!("ClinkPairingQrWindow_{scope_tag}"));

    let Some(_instance_guard) = InstanceMutex::acquire(&scope_tag)? else {
        // Another instance for this data dir is already in the tray; avoid a duplicate icon.
        // SAFETY: `tray_class` is NUL-terminated.
        if let Ok(existing) = unsafe { FindWindowW(PCWSTR(tray_class.as_ptr()), PCWSTR::null()) } {
            let _ = unsafe { PostMessageW(Some(existing), WM_APP_FOCUS_EXISTING, WPARAM(0), LPARAM(0)) };
        }
        return Ok(());
    };

    // SAFETY: All Win32 window, menu, tray, and GDI calls run on this UI thread.
    // `app` stays alive until `tray_window` is destroyed and the message loop exits.
    let app = unsafe {
        let _ = SetProcessDpiAwarenessContext(DPI_AWARENESS_CONTEXT_PER_MONITOR_AWARE_V2);
        let instance = HINSTANCE(GetModuleHandleW(None)?.0);
        let taskbar_created_msg = RegisterWindowMessageW(w!("TaskbarCreated"));

        #[allow(clippy::manual_dangling_ptr)]
        let app_icon = LoadIconW(Some(instance), PCWSTR(1 as *const u16)).unwrap_or_default();
        let tray_wc = WNDCLASSW {
            hInstance: instance,
            hIcon: app_icon,
            lpszClassName: PCWSTR(tray_class.as_ptr()),
            lpfnWndProc: Some(tray_procedure),
            ..Default::default()
        };
        if RegisterClassW(&tray_wc) == 0 {
            return Err(windows::core::Error::from_thread().into());
        }

        let qr_wc = WNDCLASSW {
            hInstance: instance,
            hIcon: app_icon,
            lpszClassName: PCWSTR(qr_class.as_ptr()),
            lpfnWndProc: Some(qr_procedure),
            hCursor: LoadCursorW(None, IDC_ARROW)?,
            hbrBackground: GetSysColorBrush(COLOR_WINDOW),
            ..Default::default()
        };
        if RegisterClassW(&qr_wc) == 0 {
            return Err(windows::core::Error::from_thread().into());
        }

        let app = Box::new(RefCell::new(App::new(
            instance,
            qr_class.clone(),
            taskbar_created_msg,
        )?));

        // Hidden top-level owner window (not `HWND_MESSAGE`) so it receives `TaskbarCreated`.
        let tray_window = CreateWindowExW(
            EX_STYLE,
            PCWSTR(tray_class.as_ptr()),
            TITLE,
            WS_OVERLAPPED,
            0,
            0,
            0,
            0,
            None,
            None,
            Some(instance),
            Some((&*app as *const RefCell<App>).cast::<c_void>()),
        )?;

        {
            let mut app = app.borrow_mut();
            app.tray_window = tray_window;
            let model = app.state.menu_model();
            let mut tray = TrayIcon::new(tray_window);
            tray.add_or_restore(model.icon, &model.tooltip);
            app.tray = Some(tray);
            if app.state.paired.is_some() {
                let _ = app.start_sync();
            }
        }

        let mut message = MSG::default();
        let mut loop_error: Option<windows::core::Error> = None;
        loop {
            match GetMessageW(&mut message, None, 0, 0).0 {
                -1 => {
                    loop_error = Some(windows::core::Error::from_thread());
                    let _ = DestroyWindow(tray_window);
                    break;
                }
                0 => break,
                _ => {
                    let qr_window = app.borrow().qr_window;
                    if !qr_window.0.is_null() && IsDialogMessageW(qr_window, &message).as_bool() {
                        continue;
                    }
                    let _ = TranslateMessage(&message);
                    DispatchMessageW(&message);
                }
            }
        }
        (app, loop_error)
    };

    app.0
        .into_inner()
        .runtime
        .shutdown_timeout(Duration::from_secs(1));
    if let Some(err) = app.1 {
        return Err(err.into());
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn tooltip_copy_truncates_safely_within_128_u16_buffer() {
        let mut buf = [0u16; 128];
        let long = "😀".repeat(80);
        copy_wide_truncated(&long, &mut buf);
        assert_eq!(buf[127], 0);
        let end = buf.iter().position(|&c| c == 0).unwrap();
        assert!(end <= 127);
        assert!(String::from_utf16(&buf[..end]).is_ok());
    }

    #[test]
    fn tray_nid_includes_showtip_flag_for_version_4_hover_tooltip() {
        let tray = TrayIcon::new(HWND::default());
        let nid = tray.nid(None, Some("Connected to Pixel 9"));
        assert!(nid.uFlags.contains(NIF_SHOWTIP));
        assert!(nid.uFlags.contains(NIF_TIP));
        assert!(nid.uFlags.contains(NIF_MESSAGE));
        let end = nid.szTip.iter().position(|&c| c == 0).unwrap();
        assert_eq!(String::from_utf16(&nid.szTip[..end]).unwrap(), "Connected to Pixel 9");
    }
}
