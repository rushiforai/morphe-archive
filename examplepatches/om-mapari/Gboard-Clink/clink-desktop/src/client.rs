//! Desktop client flows: pair, connect to a paired phone, and reconnect by discovery.

use std::net::SocketAddr;
use std::time::Duration;

use tokio::net::TcpStream;
use tokio_rustls::client;

use crate::discovery::Discovery;
use crate::identity::Identity;
use crate::pairing::{proof_desktop, proof_phone, proofs_equal, QrPayload, NONCE_LEN};
use crate::proto::{
    read_frame, write_frame, Message, Role, MAX_FRAME, MAX_FRAME_PRE_AUTH, MAX_NAME_BYTES,
    PROTOCOL_VERSION,
};
use crate::store::{PairedPhone, Store};
use crate::transport::{client_config, connect_tls, server_fingerprint, ServerTrust};
use crate::util::{b64u_decode, b64u_encode, now_unix, random_bytes};
use crate::{Error, Result};

/// Time allowed for the TCP connect and the TLS handshake.
pub const HANDSHAKE_TIMEOUT: Duration = Duration::from_secs(5);
/// Time allowed for one answer during pairing and hello.
pub const REPLY_TIMEOUT: Duration = Duration::from_secs(10);

/// Default name shown to the phone during pairing.
pub fn default_desktop_name() -> String {
    ["COMPUTERNAME", "HOSTNAME"]
        .iter()
        .find_map(|key| std::env::var(key).ok().and_then(|name| display_name(&name)))
        .unwrap_or_else(|| "Computer".to_owned())
}

pub(crate) fn display_name(name: &str) -> Option<String> {
    let mut result = String::new();
    for ch in name.trim().chars().filter(|ch| !ch.is_control()) {
        if result.len() + ch.len_utf8() > MAX_NAME_BYTES {
            break;
        }
        result.push(ch);
    }
    (!result.trim().is_empty()).then(|| result.trim().to_owned())
}

/// Wait for a phone to accept a pairing link that is already on screen.
pub async fn wait_for_pairing(
    discovery: &dyn Discovery,
    identity: &Identity,
    payload: &QrPayload,
    mut attempt_failed: impl FnMut(SocketAddr, &Error),
) -> Result<PairedPhone> {
    let remaining = Duration::from_secs(payload.expires_at.saturating_sub(now_unix()));
    tokio::time::timeout(remaining, async {
        while !payload.is_expired(now_unix()) {
            for candidate in discovery.find(None, Duration::from_secs(4)).await? {
                match pair(
                    candidate.addr,
                    identity,
                    &payload.desktop_name,
                    payload,
                    now_unix(),
                )
                .await
                {
                    Ok(phone) => return Ok(phone),
                    Err(error) => attempt_failed(candidate.addr, &error),
                }
            }
        }
        Err(Error::QrExpired)
    })
    .await
    .map_err(|_| Error::QrExpired)?
}

/// An authenticated connection to the paired phone.
pub struct Session {
    stream: client::TlsStream<TcpStream>,
    phone: PairedPhone,
    image_settings: bool,
}

impl Session {
    #[cfg(any(windows, target_os = "macos"))]
    pub(crate) fn into_stream(self) -> client::TlsStream<TcpStream> {
        self.stream
    }

    /// The paired phone (with the address that worked).
    pub fn phone(&self) -> &PairedPhone {
        &self.phone
    }

    /// Whether the peer supports a shared image setting.
    pub fn supports_image_settings(&self) -> bool {
        self.image_settings
    }

    /// Send one message.
    pub async fn send(&mut self, message: &Message) -> Result<()> {
        write_frame(&mut self.stream, message, MAX_FRAME).await
    }

    /// Receive one message.
    pub async fn recv(&mut self) -> Result<Message> {
        read_frame(&mut self.stream, MAX_FRAME).await
    }

    /// Receive one message, with a time limit.
    pub async fn recv_timeout(&mut self, limit: Duration) -> Result<Message> {
        tokio::time::timeout(limit, self.recv())
            .await
            .map_err(|_| Error::Timeout("receive"))?
    }
}

/// Pair with the phone at `addr`.
///
/// The phone must have its pairing window open. The QR code must not be expired at `now`.
/// On success the function returns the phone record. The caller must save it.
pub async fn pair(
    addr: SocketAddr,
    identity: &Identity,
    desktop_name: &str,
    qr: &QrPayload,
    now: u64,
) -> Result<PairedPhone> {
    if qr.is_expired(now) {
        return Err(Error::QrExpired);
    }
    if qr.desktop_id != identity.device_id() {
        return Err(Error::QrInvalid("QR desktop ID is not this device".into()));
    }
    let config = client_config(identity, ServerTrust::AcceptAny)?;
    let mut stream = connect_tls(addr, config, HANDSHAKE_TIMEOUT).await?;
    let fp_p =
        server_fingerprint(&stream).ok_or_else(|| Error::Tls("no phone certificate".into()))?;
    let fp_d = identity.fingerprint();

    let nonce_d = b64u_encode(&random_bytes::<NONCE_LEN>());
    let request = Message::PairRequest {
        v: PROTOCOL_VERSION,
        desktop_id: identity.device_id().to_string(),
        desktop_name: desktop_name.to_string(),
        proof_d: proof_desktop(&qr.secret, &fp_p, &fp_d, &nonce_d),
        nonce_d: nonce_d.clone(),
    };
    write_frame(&mut stream, &request, MAX_FRAME_PRE_AUTH).await?;

    let reply = tokio::time::timeout(REPLY_TIMEOUT, read_frame(&mut stream, MAX_FRAME_PRE_AUTH))
        .await
        .map_err(|_| Error::Timeout("pairing reply"))??;
    match reply {
        Message::PairOk {
            phone_id,
            phone_name,
            nonce_p,
            proof_p,
            ..
        } => {
            let nonce_len_ok = b64u_decode(&nonce_p).is_ok_and(|b| b.len() == NONCE_LEN);
            if !nonce_len_ok {
                return Err(Error::Malformed("bad phone nonce".into()));
            }
            let expected = proof_phone(&qr.secret, &fp_p, &fp_d, &nonce_d, &nonce_p);
            if !proofs_equal(&expected, &proof_p) {
                return Err(Error::ProofMismatch);
            }
            Ok(PairedPhone {
                phone_id,
                phone_name: display_name(&phone_name).unwrap_or_else(|| "Phone".to_owned()),
                fingerprint: fp_p,
                last_addr: Some(addr),
                paired_at: now,
            })
        }
        Message::PairError { code, .. } => Err(Error::PairingRejected(code)),
        other => Err(Error::Unexpected(
            format!("{other:?}").chars().take(40).collect(),
        )),
    }
}

/// Connect to the paired phone at `addr`. The certificate must match the pin.
///
/// The function sends `HELLO` only after the handshake proved the pinned certificate.
pub async fn connect_paired(
    addr: SocketAddr,
    identity: &Identity,
    desktop_name: &str,
    phone: &PairedPhone,
) -> Result<Session> {
    connect_paired_with_settings(addr, identity, desktop_name, phone, false).await
}

async fn connect_paired_with_settings(
    addr: SocketAddr,
    identity: &Identity,
    desktop_name: &str,
    phone: &PairedPhone,
    negotiate_images: bool,
) -> Result<Session> {
    let config = client_config(identity, ServerTrust::Pinned(phone.fingerprint.clone()))?;
    let mut stream = connect_tls(addr, config, HANDSHAKE_TIMEOUT).await?;
    let hello = Message::Hello {
        v: PROTOCOL_VERSION,
        device_id: identity.device_id().to_string(),
        device_name: desktop_name.to_string(),
        role: Role::Desktop,
        image_settings: negotiate_images.then_some(true),
    };
    write_frame(&mut stream, &hello, MAX_FRAME).await?;
    let reply = tokio::time::timeout(REPLY_TIMEOUT, read_frame(&mut stream, MAX_FRAME))
        .await
        .map_err(|_| Error::Timeout("hello reply"))??;
    let (phone_name, image_settings) = match reply {
        Message::Hello {
            device_id,
            device_name,
            role: Role::Phone,
            image_settings,
            ..
        } => {
            if device_id != phone.phone_id {
                return Err(Error::PhoneIdMismatch);
            }
            (
                device_name,
                negotiate_images && image_settings.unwrap_or(false),
            )
        }
        other => {
            return Err(Error::Unexpected(
                format!("{other:?}").chars().take(40).collect(),
            ))
        }
    };
    let mut phone = phone.clone();
    phone.last_addr = Some(addr);
    if let Some(name) = display_name(&phone_name) {
        phone.phone_name = name;
    }
    Ok(Session {
        stream,
        phone,
        image_settings,
    })
}

/// Connect to the paired phone. Try the last address, then use discovery.
///
/// A candidate with a wrong certificate is skipped. The desktop sends no data to it.
/// On success the new address is saved in the store.
pub async fn resolve_and_connect(
    discovery: &dyn Discovery,
    store: &Store,
    identity: &Identity,
    desktop_name: &str,
    discovery_timeout: Duration,
) -> Result<Session> {
    resolve_connection(
        discovery,
        store,
        identity,
        desktop_name,
        discovery_timeout,
        false,
    )
    .await
}

pub(crate) async fn resolve_connection(
    discovery: &dyn Discovery,
    store: &Store,
    identity: &Identity,
    desktop_name: &str,
    discovery_timeout: Duration,
    negotiate_images: bool,
) -> Result<Session> {
    let phone = store.load()?.ok_or(Error::NotPaired)?;
    let mut tried: Vec<SocketAddr> = Vec::new();
    if let Some(addr) = phone.last_addr {
        tried.push(addr);
        if let Ok(session) =
            connect_paired_with_settings(addr, identity, desktop_name, &phone, negotiate_images)
                .await
        {
            if session.phone() != &phone {
                store.save(session.phone())?;
            }
            return Ok(session);
        }
    }
    let candidates = discovery
        .find(Some(&phone.phone_id), discovery_timeout)
        .await?;
    for candidate in candidates {
        if tried.contains(&candidate.addr) {
            continue;
        }
        tried.push(candidate.addr);
        if let Ok(session) = connect_paired_with_settings(
            candidate.addr,
            identity,
            desktop_name,
            &phone,
            negotiate_images,
        )
        .await
        {
            store.save(session.phone())?;
            return Ok(session);
        }
    }
    Err(Error::Discovery("the paired phone was not found".into()))
}
