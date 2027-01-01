//! Pure-Rust tray UI state machine and menu presentation model.

use crate::store::PairedPhone;
use crate::sync::Status;

const MAX_DISPLAY_NAME_CHARS: usize = 36;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub(super) enum IconState {
    Unpaired,
    Paused,
    Waiting,
    Connected,
    Pairing,
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub(super) enum SyncPhase {
    Paused,
    Waiting,
    Connected {
        phone_name: String,
        images: Option<bool>,
    },
    Stopping,
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub(super) struct MenuModel {
    pub status_text: String,
    pub toggle_sync_label: &'static str,
    pub toggle_sync_enabled: bool,
    pub images_enabled: bool,
    pub images_checked: bool,
    pub pair_label: &'static str,
    pub pair_enabled: bool,
    pub run_on_startup_checked: bool,
    pub tooltip: String,
    pub icon: IconState,
}

#[derive(Debug, Clone)]
pub(super) struct UiState {
    pub paired: Option<PairedPhone>,
    pub sync: SyncPhase,
    pub pairing_active: bool,
    pub pending_pair_after_stop: bool,
    resume_sync_after_pairing: bool,
    pub run_on_startup: bool,
}

impl UiState {
    pub fn new(paired: Option<PairedPhone>) -> Self {
        Self {
            paired,
            sync: SyncPhase::Paused,
            pairing_active: false,
            pending_pair_after_stop: false,
            resume_sync_after_pairing: false,
            run_on_startup: false,
        }
    }

    pub fn on_status(&mut self, status: Status) {
        if matches!(self.sync, SyncPhase::Stopping) || self.pairing_active {
            return;
        }
        match status {
            Status::Waiting | Status::Disconnected => {
                self.sync = SyncPhase::Waiting;
            }
            Status::Connected(phone_name) => {
                let display = non_empty_display_name(&phone_name, self.paired.as_ref());
                self.sync = SyncPhase::Connected {
                    phone_name: display,
                    images: None,
                };
            }
            Status::Images(setting) => {
                if let SyncPhase::Connected { images, .. } = &mut self.sync {
                    *images = setting;
                }
            }
            Status::Revoked => {
                self.sync = SyncPhase::Stopping;
            }
        }
    }

    pub fn start_sync(&mut self) {
        self.pending_pair_after_stop = false;
        self.sync = SyncPhase::Waiting;
    }

    pub fn begin_stop_sync(&mut self, pair_after: bool) {
        self.pending_pair_after_stop = pair_after;
        self.sync = SyncPhase::Stopping;
    }

    pub fn start_pairing(&mut self, resume_sync: bool) {
        self.pending_pair_after_stop = false;
        self.pairing_active = true;
        self.resume_sync_after_pairing = resume_sync;
        self.sync = SyncPhase::Paused;
    }

    pub fn finish_pairing(&mut self, phone: Option<PairedPhone>) -> bool {
        self.pairing_active = false;
        let resume_sync = std::mem::take(&mut self.resume_sync_after_pairing);
        let should_start = phone.is_some() || resume_sync;
        if let Some(phone) = phone {
            self.paired = Some(phone);
        }
        self.sync = SyncPhase::Paused;
        should_start && self.paired.is_some()
    }

    pub fn finish_sync_revoked(&mut self) {
        self.paired = None;
        self.pending_pair_after_stop = false;
        self.sync = SyncPhase::Paused;
    }

    pub fn finish_sync_stopped(&mut self) {
        self.sync = SyncPhase::Paused;
    }

    /// Returns the requested new `sync_images` state only when connected and known.
    /// Never mutates local state; the UI waits for `Status::Images` from the phone.
    pub fn toggle_images_request(&self) -> Option<bool> {
        if self.pairing_active {
            return None;
        }
        match self.sync {
            SyncPhase::Connected {
                images: Some(current),
                ..
            } => Some(!current),
            _ => None,
        }
    }

    pub fn menu_model(&self) -> MenuModel {
        let (status_raw, icon) = if self.pairing_active {
            let label = if self.paired.is_some() {
                "Changing phone\u{2026}".to_owned()
            } else {
                "Pairing\u{2026}".to_owned()
            };
            (label, IconState::Pairing)
        } else if self.paired.is_none() {
            ("Unpaired".to_owned(), IconState::Unpaired)
        } else {
            match &self.sync {
                SyncPhase::Paused => ("Sync paused".to_owned(), IconState::Paused),
                SyncPhase::Waiting => ("Waiting for phone".to_owned(), IconState::Waiting),
                SyncPhase::Connected { phone_name, .. } => {
                    (format!("Connected to {phone_name}"), IconState::Connected)
                }
                SyncPhase::Stopping => ("Pausing sync\u{2026}".to_owned(), IconState::Paused),
            }
        };

        let (toggle_sync_label, toggle_sync_enabled) = if self.pairing_active || self.paired.is_none()
        {
            ("&Start sync", false)
        } else {
            match self.sync {
                SyncPhase::Paused => ("&Start sync", true),
                SyncPhase::Waiting | SyncPhase::Connected { .. } => ("&Pause sync", true),
                SyncPhase::Stopping => ("Pausing\u{2026}", false),
            }
        };

        let (images_enabled, images_checked) = if self.pairing_active {
            (false, false)
        } else if let SyncPhase::Connected {
            images: Some(checked),
            ..
        } = self.sync
        {
            (true, checked)
        } else {
            (false, false)
        };

        let (pair_label, pair_enabled) = if self.pairing_active {
            ("Show &pairing code\u{2026}", true)
        } else if self.paired.is_some() {
            (
                "&Change phone\u{2026}",
                !matches!(self.sync, SyncPhase::Stopping),
            )
        } else {
            ("&Pair phone\u{2026}", true)
        };

        let tooltip = truncate_chars(&status_raw, 120);

        MenuModel {
            status_text: escape_menu_mnemonic(&status_raw),
            toggle_sync_label,
            toggle_sync_enabled,
            images_enabled,
            images_checked,
            pair_label,
            pair_enabled,
            run_on_startup_checked: self.run_on_startup,
            tooltip,
            icon,
        }
    }
}

pub(super) fn sanitize_display_name(raw: &str) -> String {
    let cleaned: String = raw
        .chars()
        .filter(|c| !c.is_control())
        .collect::<String>()
        .trim()
        .to_owned();
    truncate_chars(&cleaned, MAX_DISPLAY_NAME_CHARS)
}

pub(super) fn escape_menu_mnemonic(text: &str) -> String {
    text.replace('&', "&&")
}

fn non_empty_display_name(raw: &str, paired: Option<&PairedPhone>) -> String {
    let sanitized = sanitize_display_name(raw);
    if !sanitized.is_empty() {
        return sanitized;
    }
    paired
        .map(|p| sanitize_display_name(&p.phone_name))
        .filter(|s| !s.is_empty())
        .unwrap_or_else(|| "phone".to_owned())
}

fn truncate_chars(text: &str, max_chars: usize) -> String {
    let count = text.chars().count();
    if count <= max_chars {
        return text.to_owned();
    }
    let mut out: String = text.chars().take(max_chars.saturating_sub(1)).collect();
    out.push('\u{2026}');
    out
}

#[cfg(test)]
mod tests {
    use super::*;

    fn paired_phone(name: &str) -> PairedPhone {
        PairedPhone {
            phone_id: "a".repeat(26),
            phone_name: name.into(),
            fingerprint: "b".repeat(64),
            last_addr: None,
            paired_at: 1_700_000_000,
        }
    }

    #[test]
    fn launch_unpaired_is_idle_and_shows_pair_phone() {
        let state = UiState::new(None);
        let menu = state.menu_model();
        assert_eq!(menu.status_text, "Unpaired");
        assert_eq!(menu.toggle_sync_label, "&Start sync");
        assert!(!menu.toggle_sync_enabled);
        assert!(!menu.images_enabled);
        assert!(!menu.images_checked);
        assert_eq!(menu.pair_label, "&Pair phone\u{2026}");
        assert!(menu.pair_enabled);
        assert_eq!(menu.icon, IconState::Unpaired);
        assert_eq!(state.toggle_images_request(), None);
    }

    #[test]
    fn paused_sync_offers_start_and_change_phone() {
        let state = UiState::new(Some(paired_phone("Pixel 8")));
        let menu = state.menu_model();
        assert_eq!(menu.status_text, "Sync paused");
        assert_eq!(menu.toggle_sync_label, "&Start sync");
        assert!(menu.toggle_sync_enabled);
        assert!(!menu.images_enabled);
        assert!(!menu.images_checked);
        assert_eq!(menu.pair_label, "&Change phone\u{2026}");
        assert!(menu.pair_enabled);
        assert_eq!(menu.icon, IconState::Paused);
    }

    #[test]
    fn connected_images_state_follows_phone_reports_and_resets_offline() {
        let mut state = UiState::new(Some(paired_phone("Phone")));
        state.start_sync();
        assert_eq!(state.menu_model().status_text, "Waiting for phone");
        assert_eq!(state.menu_model().toggle_sync_label, "&Pause sync");
        assert!(!state.menu_model().images_enabled);
        assert_eq!(state.toggle_images_request(), None);

        // Connected without image setting yet: disabled and unchecked.
        state.on_status(Status::Connected("Pixel & 9\n".into()));
        let menu = state.menu_model();
        assert_eq!(menu.status_text, "Connected to Pixel && 9");
        assert_eq!(menu.tooltip, "Connected to Pixel & 9");
        assert_eq!(menu.icon, IconState::Connected);
        assert!(!menu.images_enabled);
        assert!(!menu.images_checked);
        assert_eq!(state.toggle_images_request(), None);

        // Phone reports images = Some(false): enabled, unchecked, toggle asks true.
        state.on_status(Status::Images(Some(false)));
        let menu = state.menu_model();
        assert!(menu.images_enabled);
        assert!(!menu.images_checked);
        assert_eq!(state.toggle_images_request(), Some(true));
        // Toggle request must never fake state locally.
        assert!(!state.menu_model().images_checked);

        // Phone reports images = Some(true): enabled, checked, toggle asks false.
        state.on_status(Status::Images(Some(true)));
        let menu = state.menu_model();
        assert!(menu.images_enabled);
        assert!(menu.images_checked);
        assert_eq!(state.toggle_images_request(), Some(false));

        // Phone reports unknown None: disabled and unchecked.
        state.on_status(Status::Images(None));
        assert!(!state.menu_model().images_enabled);
        assert!(!state.menu_model().images_checked);
        assert_eq!(state.toggle_images_request(), None);

        // Disconnected resets to waiting and disables images.
        state.on_status(Status::Images(Some(true)));
        state.on_status(Status::Disconnected);
        let menu = state.menu_model();
        assert_eq!(menu.status_text, "Waiting for phone");
        assert_eq!(menu.icon, IconState::Waiting);
        assert!(!menu.images_enabled);
        assert!(!menu.images_checked);
        assert_eq!(state.toggle_images_request(), None);
    }

    #[test]
    fn revoked_clears_pairing_and_stops_sync() {
        let mut state = UiState::new(Some(paired_phone("Pixel 8")));
        state.start_sync();
        state.on_status(Status::Connected("Pixel 8".into()));
        state.on_status(Status::Images(Some(true)));
        state.on_status(Status::Revoked);
        assert_eq!(state.menu_model().status_text, "Pausing sync\u{2026}");
        assert!(!state.menu_model().images_enabled);

        state.finish_sync_revoked();
        let menu = state.menu_model();
        assert_eq!(menu.status_text, "Unpaired");
        assert_eq!(menu.pair_label, "&Pair phone\u{2026}");
        assert!(!menu.toggle_sync_enabled);
    }

    #[test]
    fn pairing_cancels_cleanly_while_preserving_existing_pairing() {
        let mut state = UiState::new(Some(paired_phone("Existing")));
        state.start_pairing(false);
        let menu = state.menu_model();
        assert_eq!(menu.status_text, "Changing phone\u{2026}");
        assert_eq!(menu.pair_label, "Show &pairing code\u{2026}");
        assert!(!menu.toggle_sync_enabled);
        assert_eq!(menu.icon, IconState::Pairing);

        assert!(!state.finish_pairing(None));
        assert_eq!(state.menu_model().status_text, "Sync paused");
        assert_eq!(
            state.paired.as_ref().map(|p| p.phone_name.as_str()),
            Some("Existing")
        );
    }

    #[test]
    fn successful_pairing_requests_sync_and_cancel_restores_previous_activity() {
        let mut state = UiState::new(None);
        state.start_pairing(false);
        assert!(state.finish_pairing(Some(paired_phone("New phone"))));

        state.start_sync();
        state.start_pairing(true);
        assert!(state.finish_pairing(None));
        assert_eq!(state.paired.as_ref().unwrap().phone_name, "New phone");
    }

    #[test]
    fn menu_model_reflects_run_on_startup_flag() {
        let mut state = UiState::new(None);
        assert!(!state.menu_model().run_on_startup_checked);
        state.run_on_startup = true;
        assert!(state.menu_model().run_on_startup_checked);
    }
}
