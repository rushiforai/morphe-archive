//! Pairing: secret, QR link, proofs, and the reference pairing window.
//!
//! The phone side must behave like `PairingWindow`. The protocol text is in
//! `research/clink_protocol_v1.md`, section 6.

use std::fmt;

use hmac::{Hmac, Mac};
use qrcode::render::{svg, unicode};
use qrcode::QrCode;
use sha2::Sha256;

use crate::proto::{Message, MAX_NAME_BYTES, PROTOCOL_VERSION};
use crate::util::{
    b64u_decode, b64u_encode, ct_eq, is_valid_device_id, is_valid_hex256, percent_decode,
    percent_encode, random_bytes,
};
use crate::{Error, Result};

/// Length of the pairing secret in bytes.
pub const SECRET_LEN: usize = 16;
/// Life time of a QR code and of a pairing window, in seconds.
pub const PAIRING_LIFETIME_SECS: u64 = 120;
/// Failed attempts that close a window.
pub const MAX_FAILED_ATTEMPTS: u8 = 3;
/// Length of a nonce in bytes.
pub const NONCE_LEN: usize = 16;

type HmacSha256 = Hmac<Sha256>;

/// The pairing secret `S` (16 random bytes). It is single use.
#[derive(Clone, PartialEq, Eq)]
pub struct PairingSecret([u8; SECRET_LEN]);

impl fmt::Debug for PairingSecret {
    // The secret must never appear in logs.
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str("PairingSecret(<hidden>)")
    }
}

impl Drop for PairingSecret {
    fn drop(&mut self) {
        for byte in self.0.iter_mut() {
            // A volatile write stops the compiler from removing the wipe.
            unsafe { std::ptr::write_volatile(byte, 0) };
        }
    }
}

impl PairingSecret {
    /// Make a new random secret.
    pub fn generate() -> Self {
        Self(random_bytes::<SECRET_LEN>())
    }

    /// Use fixed bytes (for tests).
    pub fn from_bytes(bytes: [u8; SECRET_LEN]) -> Self {
        Self(bytes)
    }

    /// The secret as base64url (22 characters).
    pub fn to_b64u(&self) -> String {
        b64u_encode(&self.0)
    }

    /// Read the secret from base64url. It must decode to exactly 16 bytes.
    pub fn from_b64u(text: &str) -> Result<Self> {
        let bytes = b64u_decode(text).map_err(|_| Error::QrInvalid("bad secret".into()))?;
        let array: [u8; SECRET_LEN] = bytes
            .try_into()
            .map_err(|_| Error::QrInvalid("secret must be 16 bytes".into()))?;
        Ok(Self(array))
    }

    fn as_bytes(&self) -> &[u8] {
        &self.0
    }
}

/// What the desktop shows in the QR code.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct QrPayload {
    /// The pairing secret.
    pub secret: PairingSecret,
    /// Desktop device ID.
    pub desktop_id: String,
    /// Desktop name.
    pub desktop_name: String,
    /// Expiry time, Unix seconds.
    pub expires_at: u64,
}

impl QrPayload {
    /// Make a new payload with a fresh secret. It expires after 120 seconds.
    pub fn new(desktop_id: &str, desktop_name: &str, now: u64) -> Result<Self> {
        Self::with_secret(
            PairingSecret::generate(),
            desktop_id,
            desktop_name,
            now + PAIRING_LIFETIME_SECS,
        )
    }

    /// Make a payload with a known secret and expiry time.
    pub fn with_secret(
        secret: PairingSecret,
        desktop_id: &str,
        desktop_name: &str,
        expires_at: u64,
    ) -> Result<Self> {
        if !is_valid_device_id(desktop_id) {
            return Err(Error::QrInvalid("bad desktop ID".into()));
        }
        if desktop_name.len() > MAX_NAME_BYTES {
            return Err(Error::QrInvalid("desktop name is too long".into()));
        }
        Ok(Self {
            secret,
            desktop_id: desktop_id.to_string(),
            desktop_name: desktop_name.to_string(),
            expires_at,
        })
    }

    /// True when `now` is after the expiry time.
    pub fn is_expired(&self, now: u64) -> bool {
        now > self.expires_at
    }

    /// Build the link: `clink://pair?v=1&s=..&d=..&n=..&t=..`.
    pub fn to_link(&self) -> String {
        format!(
            "clink://pair?v={}&s={}&d={}&n={}&t={}",
            PROTOCOL_VERSION,
            self.secret.to_b64u(),
            self.desktop_id,
            percent_encode(&self.desktop_name),
            self.expires_at
        )
    }

    /// Parse a link. The link must be valid and not expired at `now`.
    pub fn parse(link: &str, now: u64) -> Result<Self> {
        let query = link
            .strip_prefix("clink://pair?")
            .ok_or_else(|| Error::QrInvalid("not a clink pair link".into()))?;
        let (mut v, mut s, mut d, mut n, mut t) = (None, None, None, None, None);
        for pair in query.split('&') {
            let (key, value) = pair
                .split_once('=')
                .ok_or_else(|| Error::QrInvalid("bad query".into()))?;
            let slot = match key {
                "v" => &mut v,
                "s" => &mut s,
                "d" => &mut d,
                "n" => &mut n,
                "t" => &mut t,
                _ => continue,
            };
            if slot.is_some() {
                return Err(Error::QrInvalid(format!("repeated field {key}")));
            }
            *slot = Some(value);
        }
        let missing = |name: &str| Error::QrInvalid(format!("missing field {name}"));
        if v.ok_or_else(|| missing("v"))? != "1" {
            return Err(Error::QrInvalid("unsupported version".into()));
        }
        let secret = PairingSecret::from_b64u(s.ok_or_else(|| missing("s"))?)?;
        let desktop_name = percent_decode(n.ok_or_else(|| missing("n"))?)?;
        let expires_at: u64 = t
            .ok_or_else(|| missing("t"))?
            .parse()
            .map_err(|_| Error::QrInvalid("bad expiry".into()))?;
        let payload = Self::with_secret(
            secret,
            d.ok_or_else(|| missing("d"))?,
            &desktop_name,
            expires_at,
        )?;
        if payload.is_expired(now) {
            return Err(Error::QrExpired);
        }
        Ok(payload)
    }
}

/// Proof from the desktop:
/// `B64U(HMAC-SHA256(S, "clink-pair-v1|desktop|" + fp_p + "|" + fp_d + "|" + nonceD))`.
pub fn proof_desktop(secret: &PairingSecret, fp_p: &str, fp_d: &str, nonce_d: &str) -> String {
    let text = format!("clink-pair-v1|desktop|{fp_p}|{fp_d}|{nonce_d}");
    mac_b64u(secret, &text)
}

/// Proof from the phone:
/// `B64U(HMAC-SHA256(S, "clink-pair-v1|phone|" + fp_p + "|" + fp_d + "|" + nonceD + "|" + nonceP))`.
pub fn proof_phone(
    secret: &PairingSecret,
    fp_p: &str,
    fp_d: &str,
    nonce_d: &str,
    nonce_p: &str,
) -> String {
    let text = format!("clink-pair-v1|phone|{fp_p}|{fp_d}|{nonce_d}|{nonce_p}");
    mac_b64u(secret, &text)
}

fn mac_b64u(secret: &PairingSecret, text: &str) -> String {
    let mut mac =
        HmacSha256::new_from_slice(secret.as_bytes()).expect("HMAC accepts any key length");
    mac.update(text.as_bytes());
    b64u_encode(&mac.finalize().into_bytes())
}

/// Compare two proofs in constant time.
pub fn proofs_equal(expected: &str, received: &str) -> bool {
    ct_eq(expected.as_bytes(), received.as_bytes())
}

/// Error codes of `PAIR_ERROR`.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum PairErrorCode {
    /// No window is open.
    NoWindow,
    /// The proof is wrong.
    BadProof,
    /// The window is past its expiry time.
    Expired,
    /// The third failed attempt. The window is closed.
    TooManyAttempts,
    /// The request has a bad format.
    BadRequest,
    /// The protocol version is not supported.
    Version,
}

impl PairErrorCode {
    /// The code text for the `PAIR_ERROR` message.
    pub fn as_str(self) -> &'static str {
        match self {
            PairErrorCode::NoWindow => "no_window",
            PairErrorCode::BadProof => "bad_proof",
            PairErrorCode::Expired => "expired",
            PairErrorCode::TooManyAttempts => "too_many_attempts",
            PairErrorCode::BadRequest => "bad_request",
            PairErrorCode::Version => "version",
        }
    }

    /// Make the `PAIR_ERROR` message.
    pub fn to_message(self) -> Message {
        Message::PairError {
            code: self.as_str().to_string(),
            message: None,
        }
    }
}

/// Facts about the phone that go in `PAIR_OK`.
#[derive(Debug, Clone)]
pub struct PhoneInfo {
    /// Phone device ID.
    pub phone_id: String,
    /// Phone name.
    pub phone_name: String,
}

/// A desktop that the phone has just paired.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct PairedDesktop {
    /// Desktop device ID.
    pub desktop_id: String,
    /// Desktop name.
    pub desktop_name: String,
    /// Desktop certificate fingerprint.
    pub fingerprint: String,
}

/// Reference implementation of the phone pairing window.
///
/// - The window is open until success, expiry, or the third failed attempt.
/// - It is single use. The secret is deleted when the window closes.
#[derive(Debug)]
pub struct PairingWindow {
    secret: Option<PairingSecret>,
    expires_at: u64,
    failed: u8,
}

impl PairingWindow {
    /// Open a window for `secret`. It works until `expires_at` (Unix seconds).
    pub fn open(secret: PairingSecret, expires_at: u64) -> Self {
        Self {
            secret: Some(secret),
            expires_at,
            failed: 0,
        }
    }

    /// True while the window can accept a pairing at `now`.
    pub fn is_open(&self, now: u64) -> bool {
        self.secret.is_some() && now <= self.expires_at
    }

    /// True after the window closed for any reason.
    pub fn is_closed(&self) -> bool {
        self.secret.is_none()
    }

    /// Number of failed attempts so far.
    pub fn failed_attempts(&self) -> u8 {
        self.failed
    }

    /// Close the window and delete the secret.
    pub fn close(&mut self) {
        self.secret = None;
    }

    fn fail(&mut self, code: PairErrorCode) -> PairErrorCode {
        self.failed += 1;
        if self.failed >= MAX_FAILED_ATTEMPTS {
            self.close();
            return PairErrorCode::TooManyAttempts;
        }
        code
    }

    /// Handle one `PAIR_REQUEST`.
    ///
    /// `fp_p` is the fingerprint of the phone certificate. `fp_d` is the
    /// fingerprint of the certificate that the desktop showed in the handshake.
    /// On success the window closes and the function returns the `PAIR_OK`
    /// message and the new desktop.
    pub fn handle_request(
        &mut self,
        now: u64,
        request: &Message,
        fp_p: &str,
        fp_d: &str,
        phone: &PhoneInfo,
    ) -> std::result::Result<(Message, PairedDesktop), PairErrorCode> {
        if self.secret.is_none() {
            return Err(PairErrorCode::NoWindow);
        }
        if now > self.expires_at {
            self.close();
            return Err(PairErrorCode::Expired);
        }
        let Message::PairRequest {
            v,
            desktop_id,
            desktop_name,
            nonce_d,
            proof_d,
        } = request
        else {
            return Err(self.fail(PairErrorCode::BadRequest));
        };
        if *v != PROTOCOL_VERSION {
            return Err(self.fail(PairErrorCode::Version));
        }
        let nonce_ok = b64u_decode(nonce_d).is_ok_and(|b| b.len() == NONCE_LEN);
        let proof_ok = b64u_decode(proof_d).is_ok_and(|b| b.len() == 32);
        if !is_valid_device_id(desktop_id)
            || desktop_name.len() > MAX_NAME_BYTES
            || !nonce_ok
            || !proof_ok
            || !is_valid_hex256(fp_p)
            || !is_valid_hex256(fp_d)
        {
            return Err(self.fail(PairErrorCode::BadRequest));
        }
        let secret = self.secret.as_ref().expect("checked above");
        let expected = proof_desktop(secret, fp_p, fp_d, nonce_d);
        if !proofs_equal(&expected, proof_d) {
            return Err(self.fail(PairErrorCode::BadProof));
        }
        let nonce_p = b64u_encode(&random_bytes::<NONCE_LEN>());
        let proof_p = proof_phone(secret, fp_p, fp_d, nonce_d, &nonce_p);
        let reply = Message::PairOk {
            v: PROTOCOL_VERSION,
            phone_id: phone.phone_id.clone(),
            phone_name: phone.phone_name.clone(),
            nonce_p,
            proof_p,
        };
        let desktop = PairedDesktop {
            desktop_id: desktop_id.clone(),
            desktop_name: desktop_name.clone(),
            fingerprint: fp_d.to_string(),
        };
        self.close();
        Ok((reply, desktop))
    }
}

/// Draw the link as a QR code in text (two rows of pixels per text line).
pub fn qr_text(link: &str) -> Result<String> {
    let code = QrCode::new(link.as_bytes()).map_err(|e| Error::QrInvalid(e.to_string()))?;
    Ok(code
        .render::<unicode::Dense1x2>()
        .dark_color(unicode::Dense1x2::Light)
        .light_color(unicode::Dense1x2::Dark)
        .quiet_zone(true)
        .build())
}

/// Draw the link as a QR code in SVG.
pub fn qr_svg(link: &str) -> Result<String> {
    let code = QrCode::new(link.as_bytes()).map_err(|e| Error::QrInvalid(e.to_string()))?;
    Ok(code
        .render::<svg::Color>()
        .min_dimensions(256, 256)
        .quiet_zone(true)
        .build())
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::util::{new_device_id, sha256_hex};

    // Fixed test vectors. The Java side must produce the same values.
    const VEC_SECRET: [u8; 16] = *b"0123456789abcdef";
    const VEC_FP_P: &str = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    const VEC_FP_D: &str = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
    const VEC_NONCE_D: &str = "AAECAwQFBgcICQoLDA0ODw";
    const VEC_NONCE_P: &str = "EBESExQVFhcYGRobHB0eHw";

    #[test]
    fn proof_test_vectors() {
        let secret = PairingSecret::from_bytes(VEC_SECRET);
        assert_eq!(secret.to_b64u(), "MDEyMzQ1Njc4OWFiY2RlZg");
        assert_eq!(
            proof_desktop(&secret, VEC_FP_P, VEC_FP_D, VEC_NONCE_D),
            "zQuYHpJfFEnDYbM6exRx-TSCIrvsJZYBEyZN0C_5rCo"
        );
        assert_eq!(
            proof_phone(&secret, VEC_FP_P, VEC_FP_D, VEC_NONCE_D, VEC_NONCE_P),
            "FgmOtrKcFVnIm3oYUyBwEIDqI7oKpCMTXDZw6G_Qg20"
        );
    }

    #[test]
    fn proofs_depend_on_every_input() {
        let s = PairingSecret::from_bytes(VEC_SECRET);
        let base = proof_desktop(&s, VEC_FP_P, VEC_FP_D, VEC_NONCE_D);
        let other_secret = PairingSecret::from_bytes([9; 16]);
        assert_ne!(
            base,
            proof_desktop(&other_secret, VEC_FP_P, VEC_FP_D, VEC_NONCE_D)
        );
        assert_ne!(base, proof_desktop(&s, VEC_FP_D, VEC_FP_D, VEC_NONCE_D));
        assert_ne!(base, proof_desktop(&s, VEC_FP_P, VEC_FP_P, VEC_NONCE_D));
        assert_ne!(base, proof_desktop(&s, VEC_FP_P, VEC_FP_D, VEC_NONCE_P));
        // The role label separates the two proofs.
        let phone = proof_phone(&s, VEC_FP_P, VEC_FP_D, VEC_NONCE_D, "");
        assert_ne!(base, phone);
    }

    #[test]
    fn link_test_vector() {
        let secret = PairingSecret::from_bytes(VEC_SECRET);
        let payload =
            QrPayload::with_secret(secret, "mfrggzdfmztwq2lknnwg23tpoa", "My PC", 1_767_000_120)
                .unwrap();
        assert_eq!(
            payload.to_link(),
            "clink://pair?v=1&s=MDEyMzQ1Njc4OWFiY2RlZg&d=mfrggzdfmztwq2lknnwg23tpoa&n=My%20PC&t=1767000120"
        );
    }

    #[test]
    fn link_round_trip_and_expiry() {
        let id = new_device_id();
        let payload = QrPayload::new(&id, "Dhiraj\u{2019}s PC & more", 1000).unwrap();
        assert_eq!(payload.expires_at, 1000 + PAIRING_LIFETIME_SECS);
        let link = payload.to_link();
        let parsed = QrPayload::parse(&link, 1050).unwrap();
        assert_eq!(parsed, payload);
        assert!(!parsed.is_expired(1000 + PAIRING_LIFETIME_SECS));
        assert!(matches!(
            QrPayload::parse(&link, 1000 + PAIRING_LIFETIME_SECS + 1),
            Err(Error::QrExpired)
        ));
    }

    #[test]
    fn bad_links_are_rejected() {
        let id = new_device_id();
        let good = QrPayload::new(&id, "PC", 0).unwrap().to_link();
        assert!(QrPayload::parse(&good, 0).is_ok());
        assert!(QrPayload::parse("http://example.com", 0).is_err());
        assert!(QrPayload::parse(&good.replace("v=1", "v=2"), 0).is_err());
        assert!(QrPayload::parse(&good.replace("&n=PC", ""), 0).is_err());
        assert!(QrPayload::parse(&format!("{good}&s=AAAA"), 0).is_err());
        // The secret must be exactly 16 bytes.
        let short = format!("clink://pair?v=1&s=AAAA&d={id}&n=PC&t=100");
        assert!(QrPayload::parse(&short, 0).is_err());
        let bad_id = "clink://pair?v=1&s=MDEyMzQ1Njc4OWFiY2RlZg&d=SHORT&n=PC&t=100";
        assert!(QrPayload::parse(bad_id, 0).is_err());
    }

    #[test]
    fn secret_debug_is_hidden() {
        let s = PairingSecret::from_bytes(VEC_SECRET);
        assert!(!format!("{s:?}").contains("MDEy"));
    }

    fn make_request(secret: &PairingSecret, fp_p: &str, fp_d: &str) -> (Message, String) {
        let nonce_d = b64u_encode(&random_bytes::<16>());
        let proof_d = proof_desktop(secret, fp_p, fp_d, &nonce_d);
        (
            Message::PairRequest {
                v: 1,
                desktop_id: new_device_id(),
                desktop_name: "PC".into(),
                nonce_d: nonce_d.clone(),
                proof_d,
            },
            nonce_d,
        )
    }

    fn phone() -> PhoneInfo {
        PhoneInfo {
            phone_id: new_device_id(),
            phone_name: "Phone".into(),
        }
    }

    #[test]
    fn window_accepts_good_proof_once() {
        let secret = PairingSecret::from_bytes(VEC_SECRET);
        let mut window = PairingWindow::open(secret.clone(), 1000);
        let (request, nonce_d) = make_request(&secret, VEC_FP_P, VEC_FP_D);
        assert!(window.is_open(1000));
        let (reply, desktop) = window
            .handle_request(500, &request, VEC_FP_P, VEC_FP_D, &phone())
            .unwrap();
        assert_eq!(desktop.fingerprint, VEC_FP_D);
        let Message::PairOk {
            nonce_p, proof_p, ..
        } = reply
        else {
            panic!("expected PAIR_OK");
        };
        assert_eq!(
            proof_p,
            proof_phone(&secret, VEC_FP_P, VEC_FP_D, &nonce_d, &nonce_p)
        );
        // Single use.
        assert!(window.is_closed());
        assert!(!window.is_open(500));
        let (again, _) = make_request(&secret, VEC_FP_P, VEC_FP_D);
        assert_eq!(
            window
                .handle_request(501, &again, VEC_FP_P, VEC_FP_D, &phone())
                .unwrap_err(),
            PairErrorCode::NoWindow
        );
    }

    #[test]
    fn window_rejects_wrong_secret_and_closes_after_three() {
        let secret = PairingSecret::from_bytes(VEC_SECRET);
        let wrong = PairingSecret::from_bytes([7; 16]);
        let mut window = PairingWindow::open(secret, 1000);
        let (bad, _) = make_request(&wrong, VEC_FP_P, VEC_FP_D);
        for expected in [
            PairErrorCode::BadProof,
            PairErrorCode::BadProof,
            PairErrorCode::TooManyAttempts,
        ] {
            assert_eq!(
                window
                    .handle_request(1, &bad, VEC_FP_P, VEC_FP_D, &phone())
                    .unwrap_err(),
                expected
            );
        }
        assert!(window.is_closed());
        assert_eq!(window.failed_attempts(), 3);
        assert_eq!(
            window
                .handle_request(1, &bad, VEC_FP_P, VEC_FP_D, &phone())
                .unwrap_err(),
            PairErrorCode::NoWindow
        );
    }

    #[test]
    fn window_rejects_proof_for_other_certificates() {
        // A man in the middle changes a fingerprint. The proof then fails.
        let secret = PairingSecret::from_bytes(VEC_SECRET);
        let mut window = PairingWindow::open(secret.clone(), 1000);
        let other_fp = sha256_hex(b"other certificate");
        let (request, _) = make_request(&secret, &other_fp, VEC_FP_D);
        assert_eq!(
            window
                .handle_request(1, &request, VEC_FP_P, VEC_FP_D, &phone())
                .unwrap_err(),
            PairErrorCode::BadProof
        );
    }

    #[test]
    fn window_rejects_expired_and_bad_requests() {
        let secret = PairingSecret::from_bytes(VEC_SECRET);
        let mut window = PairingWindow::open(secret.clone(), 1000);
        let (request, _) = make_request(&secret, VEC_FP_P, VEC_FP_D);
        assert_eq!(
            window
                .handle_request(1001, &request, VEC_FP_P, VEC_FP_D, &phone())
                .unwrap_err(),
            PairErrorCode::Expired
        );
        assert!(window.is_closed());

        let mut window = PairingWindow::open(secret, 1000);
        let hello = Message::Ping { n: 1 };
        assert_eq!(
            window
                .handle_request(1, &hello, VEC_FP_P, VEC_FP_D, &phone())
                .unwrap_err(),
            PairErrorCode::BadRequest
        );
        assert_eq!(window.failed_attempts(), 1);
    }

    #[test]
    fn qr_renders() {
        let link = QrPayload::new(&new_device_id(), "PC", 0).unwrap().to_link();
        let text = qr_text(&link).unwrap();
        assert!(text.lines().count() > 10);
        let svg = qr_svg(&link).unwrap();
        assert!(svg.starts_with("<?xml") || svg.contains("<svg"));
    }
}
