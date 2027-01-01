use std::collections::VecDeque;
use std::time::{SystemTime, UNIX_EPOCH};

use crate::proto::{encode_frame, Message, MAX_FRAME, MAX_TEXT_BYTES};
use crate::util::{hex_lower, is_valid_device_id, random_bytes, sha256_hex};

const HISTORY_LIMIT: usize = 64;

#[derive(Debug, PartialEq, Eq)]
pub(crate) enum IncomingText {
    Apply,
    Duplicate,
    InvalidOrigin,
    InvalidHash,
    UnsupportedText,
}

#[derive(Default)]
pub(crate) struct TextSync {
    last_hash: Option<String>,
    seen_ids: VecDeque<String>,
}

impl TextSync {
    pub(crate) fn local(&mut self, text: String, origin: &str) -> Option<Message> {
        if !is_sendable_text(&text) {
            return None;
        }
        let hash = sha256_hex(text.as_bytes());
        if self.same_content(&hash) {
            return None;
        }
        let ts = SystemTime::now()
            .duration_since(UNIX_EPOCH)
            .ok()
            .and_then(|duration| u64::try_from(duration.as_millis()).ok())
            .unwrap_or(0);
        let message = Message::ClipText {
            id: clip_id(),
            origin: origin.to_owned(),
            hash,
            ts,
            text,
        };
        encode_frame(&message, MAX_FRAME).ok()?;
        Some(message)
    }

    pub(crate) fn sent(&mut self, hash: &str) {
        self.last_hash = Some(hash.to_owned());
    }

    pub(crate) fn inbound_valid(
        &self,
        id: &str,
        origin: &str,
        phone_id: &str,
        hash: &str,
        text: &str,
    ) -> IncomingText {
        if origin != phone_id || !is_valid_device_id(origin) {
            return IncomingText::InvalidOrigin;
        }
        if sha256_hex(text.as_bytes()) != hash {
            return IncomingText::InvalidHash;
        }
        if !is_sendable_text(text) {
            return IncomingText::UnsupportedText;
        }
        if self.is_duplicate(id, hash) {
            return IncomingText::Duplicate;
        }
        IncomingText::Apply
    }

    pub(crate) fn same_content(&self, hash: &str) -> bool {
        self.last_hash.as_deref() == Some(hash)
    }

    pub(crate) fn is_duplicate(&self, id: &str, hash: &str) -> bool {
        self.seen_ids.iter().any(|seen| seen == id) || self.same_content(hash)
    }

    pub(crate) fn remember(&mut self, id: String, hash: Option<String>) {
        if !self.seen_ids.contains(&id) {
            if self.seen_ids.len() == HISTORY_LIMIT {
                self.seen_ids.pop_front();
            }
            self.seen_ids.push_back(id);
        }
        if let Some(hash) = hash {
            self.last_hash = Some(hash);
        }
    }
}

fn is_sendable_text(text: &str) -> bool {
    !text.is_empty() && text.len() <= MAX_TEXT_BYTES && !text.contains('\0')
}

pub(crate) fn clip_id() -> String {
    let mut bytes = random_bytes::<16>();
    bytes[6] = (bytes[6] & 0x0f) | 0x40;
    bytes[8] = (bytes[8] & 0x3f) | 0x80;
    let hex = hex_lower(&bytes);
    format!(
        "{}-{}-{}-{}-{}",
        &hex[..8],
        &hex[8..12],
        &hex[12..16],
        &hex[16..20],
        &hex[20..]
    )
}

#[cfg(test)]
mod tests {
    use super::*;

    const PHONE: &str = "aaaaaaaaaaaaaaaaaaaaaaaaaa";
    const DESKTOP: &str = "bbbbbbbbbbbbbbbbbbbbbbbbbb";

    fn sent_text(sync: &mut TextSync, text: &str) -> String {
        let Some(Message::ClipText { id, hash, .. }) = sync.local(text.to_owned(), DESKTOP) else {
            panic!("expected an outgoing clip");
        };
        sync.sent(&hash);
        id
    }

    #[test]
    fn same_text_can_be_sent_after_a_different_copy() {
        let mut sync = TextSync::default();
        let first = sent_text(&mut sync, "A");
        assert!(sync.local("A".to_owned(), DESKTOP).is_none());
        let _ = sent_text(&mut sync, "B");
        let next = sent_text(&mut sync, "A");
        assert_ne!(first, next);
        assert_eq!(next.as_bytes()[14], b'4');
        assert!(matches!(next.as_bytes()[19], b'8' | b'9' | b'a' | b'b'));
    }

    #[test]
    fn rejects_invalid_hash_origin_and_text_without_changing_state() {
        let sync = TextSync::default();
        let hash = sha256_hex(b"phone");
        assert_eq!(
            sync.inbound_valid("id", DESKTOP, PHONE, &hash, "phone"),
            IncomingText::InvalidOrigin
        );
        assert_eq!(
            sync.inbound_valid("id", PHONE, PHONE, &hash, "different"),
            IncomingText::InvalidHash
        );
        let with_nul = "part\0remainder";
        assert_eq!(
            sync.inbound_valid(
                "id",
                PHONE,
                PHONE,
                &sha256_hex(with_nul.as_bytes()),
                with_nul
            ),
            IncomingText::UnsupportedText
        );
        assert_eq!(
            sync.inbound_valid("id", PHONE, PHONE, &hash, "phone"),
            IncomingText::Apply
        );
    }

    #[test]
    fn applied_text_suppresses_its_clipboard_echo_and_repeated_remote_ids() {
        let mut sync = TextSync::default();
        let hash = sha256_hex("नमस्ते".as_bytes());
        sync.remember("id".to_owned(), Some(hash.clone()));
        assert!(sync.local("नमस्ते".to_owned(), DESKTOP).is_none());
        assert_eq!(
            sync.inbound_valid("new-id", PHONE, PHONE, &hash, "नमस्ते"),
            IncomingText::Duplicate
        );
        let _ = sent_text(&mut sync, "another clip");
        assert_eq!(
            sync.inbound_valid("id", PHONE, PHONE, &hash, "नमस्ते"),
            IncomingText::Duplicate
        );
    }
}
