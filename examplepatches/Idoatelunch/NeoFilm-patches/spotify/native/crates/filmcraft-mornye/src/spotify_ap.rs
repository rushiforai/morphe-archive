//! Spotify Access Point (AP) handshake & OAuth token-to-reusable-credentials exchange.
//!
//! Protocol fields and constants follow the MIT-licensed librespot protocol definitions
//! (https://github.com/librespot-org/librespot):
//!   - `ClientHello` / `APResponseMessage` / `ClientResponsePlaintext` (keyexchange.proto)
//!   - `ClientResponseEncrypted` / `APWelcome` / `APLoginFailed` (authentication.proto)
//!
//! Security properties:
//!   - Verifies the AP server's Diffie-Hellman key (`gs`) against Spotify's RSA-2048 public key
//!     (PKCS#1 v1.5 SHA-1) before deriving session keys.
//!   - Zeroizes sensitive buffers (`access_token`, `shared_secret`, `reusable_auth_credentials`).
//!   - Never logs tokens or credential bytes.

use base64::{Engine as _, engine::general_purpose::STANDARD as BASE64_STD};
use hmac::{Hmac, KeyInit, Mac};
use num_bigint::BigUint;
use sha1::{Digest, Sha1};
use shannon::Shannon;
use std::io::{Read, Write};
use std::net::{TcpStream, ToSocketAddrs};
use std::time::Duration;
use zeroize::Zeroizing;

type HmacSha1 = Hmac<Sha1>;

const MAX_HANDSHAKE_SIZE: usize = 64 * 1024;
const CMD_LOGIN: u8 = 0xab;
const CMD_AP_WELCOME: u8 = 0xac;
const CMD_AUTH_FAILURE: u8 = 0xad;

const AUTH_TYPE_SPOTIFY_TOKEN: u64 = 0x03;
const SPOTIFY_DESKTOP_PROTO_VERSION: u64 = 124_200_290;
const SPOTIFY_DESKTOP_VERSION_STR: &str = "1.2.52.442";
const PLATFORM_LINUX_ARM: u64 = 0x11;
const PLATFORM_LINUX_X86_64: u64 = 0x08;
const CPU_ARM: u64 = 0x05;
const CPU_X86_64: u64 = 0x02;
const OS_ANDROID: u64 = 0x07;

// SHA-1 PKCS#1 v1.5 DigestInfo prefix (RFC 8017 §9.2).
const SHA1_DIGEST_INFO: [u8; 15] = [
    0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e, 0x03, 0x02, 0x1a, 0x05, 0x00, 0x04, 0x14,
];

// Spotify AP 768-bit Diffie-Hellman prime (RFC 2409 Oakley Group 1).
const DH_PRIME: [u8; 96] = [
    0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xc9, 0x0f, 0xda, 0xa2, 0x21, 0x68, 0xc2, 0x34,
    0xc4, 0xc6, 0x62, 0x8b, 0x80, 0xdc, 0x1c, 0xd1, 0x29, 0x02, 0x4e, 0x08, 0x8a, 0x67, 0xcc, 0x74,
    0x02, 0x0b, 0xbe, 0xa6, 0x3b, 0x13, 0x9b, 0x22, 0x51, 0x4a, 0x08, 0x79, 0x8e, 0x34, 0x04, 0xdd,
    0xef, 0x95, 0x19, 0xb3, 0xcd, 0x3a, 0x43, 0x1b, 0x30, 0x2b, 0x0a, 0x6d, 0xf2, 0x5f, 0x14, 0x37,
    0x4f, 0xe1, 0x35, 0x6d, 0x6d, 0x51, 0xc2, 0x45, 0xe4, 0x85, 0xb5, 0x76, 0x62, 0x5e, 0x7e, 0xc6,
    0xf4, 0x4c, 0x42, 0xe9, 0xa6, 0x3a, 0x36, 0x20, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
];

// Spotify AP RSA-2048 server verification modulus (e = 65537).
const SERVER_KEY_N: [u8; 256] = [
    0xac, 0xe0, 0x46, 0x0b, 0xff, 0xc2, 0x30, 0xaf, 0xf4, 0x6b, 0xfe, 0xc3, 0xbf, 0xbf, 0x86, 0x3d,
    0xa1, 0x91, 0xc6, 0xcc, 0x33, 0x6c, 0x93, 0xa1, 0x4f, 0xb3, 0xb0, 0x16, 0x12, 0xac, 0xac, 0x6a,
    0xf1, 0x80, 0xe7, 0xf6, 0x14, 0xd9, 0x42, 0x9d, 0xbe, 0x2e, 0x34, 0x66, 0x43, 0xe3, 0x62, 0xd2,
    0x32, 0x7a, 0x1a, 0x0d, 0x92, 0x3b, 0xae, 0xdd, 0x14, 0x02, 0xb1, 0x81, 0x55, 0x05, 0x61, 0x04,
    0xd5, 0x2c, 0x96, 0xa4, 0x4c, 0x1e, 0xcc, 0x02, 0x4a, 0xd4, 0xb2, 0x0c, 0x00, 0x1f, 0x17, 0xed,
    0xc2, 0x2f, 0xc4, 0x35, 0x21, 0xc8, 0xf0, 0xcb, 0xae, 0xd2, 0xad, 0xd7, 0x2b, 0x0f, 0x9d, 0xb3,
    0xc5, 0x32, 0x1a, 0x2a, 0xfe, 0x59, 0xf3, 0x5a, 0x0d, 0xac, 0x68, 0xf1, 0xfa, 0x62, 0x1e, 0xfb,
    0x2c, 0x8d, 0x0c, 0xb7, 0x39, 0x2d, 0x92, 0x47, 0xe3, 0xd7, 0x35, 0x1a, 0x6d, 0xbd, 0x24, 0xc2,
    0xae, 0x25, 0x5b, 0x88, 0xff, 0xab, 0x73, 0x29, 0x8a, 0x0b, 0xcc, 0xcd, 0x0c, 0x58, 0x67, 0x31,
    0x89, 0xe8, 0xbd, 0x34, 0x80, 0x78, 0x4a, 0x5f, 0xc9, 0x6b, 0x89, 0x9d, 0x95, 0x6b, 0xfc, 0x86,
    0xd7, 0x4f, 0x33, 0xa6, 0x78, 0x17, 0x96, 0xc9, 0xc3, 0x2d, 0x0d, 0x32, 0xa5, 0xab, 0xcd, 0x05,
    0x27, 0xe2, 0xf7, 0x10, 0xa3, 0x96, 0x13, 0xc4, 0x2f, 0x99, 0xc0, 0x27, 0xbf, 0xed, 0x04, 0x9c,
    0x3c, 0x27, 0x58, 0x04, 0xb6, 0xb2, 0x19, 0xf9, 0xc1, 0x2f, 0x02, 0xe9, 0x48, 0x63, 0xec, 0xa1,
    0xb6, 0x42, 0xa0, 0x9d, 0x48, 0x25, 0xf8, 0xb3, 0x9d, 0xd0, 0xe8, 0x6a, 0xf9, 0x48, 0x4d, 0xa1,
    0xc2, 0xba, 0x86, 0x30, 0x42, 0xea, 0x9d, 0xb3, 0x08, 0x6c, 0x19, 0x0e, 0x48, 0xb3, 0x9d, 0x66,
    0xeb, 0x00, 0x06, 0xa2, 0x5a, 0xee, 0xa1, 0x1b, 0x13, 0x87, 0x3c, 0xd7, 0x19, 0xe6, 0x55, 0xbd,
];

pub struct ApCredentials {
    pub username: String,
    pub auth_blob_b64: String,
    pub cred_type: u64,
}

#[derive(Debug)]
pub enum ApError {
    TryAnotherAp,
    LoginFailed { code: u64, message: String },
    Other(String),
}

impl std::fmt::Display for ApError {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self {
            ApError::TryAnotherAp => write!(f, "Access point asked to retry another server"),
            ApError::LoginFailed { code, message } => {
                write!(f, "Spotify AP login rejected ({code}): {message}")
            }
            ApError::Other(msg) => write!(f, "{msg}"),
        }
    }
}

pub fn exchange_oauth_token(
    access_token: &str,
    device_id: &str,
    endpoints: &[String],
) -> Result<ApCredentials, String> {
    if access_token.trim().is_empty() {
        return Err("OAuth access token is empty".into());
    }
    let token = Zeroizing::new(access_token.trim().as_bytes().to_vec());
    let default_eps = [
        "ap-gew1.spotify.com:4070".to_owned(),
        "ap-gue1.spotify.com:4070".to_owned(),
        "ap-gew4.spotify.com:443".to_owned(),
    ];
    let list: Vec<&str> = if endpoints.is_empty() {
        default_eps.iter().map(String::as_str).collect()
    } else {
        endpoints.iter().map(String::as_str).collect()
    };

    let mut last_err = String::from("No access points available");
    for ep in list.into_iter().take(6) {
        match exchange_single_ap(ep, &token, device_id) {
            Ok(creds) => return Ok(creds),
            Err(ApError::TryAnotherAp) => {
                last_err = format!("{ep}: requested another access point");
                continue;
            }
            Err(ApError::LoginFailed { code, message }) => {
                return Err(format!("Spotify AP login rejected ({code}): {message}"));
            }
            Err(ApError::Other(msg)) => {
                last_err = format!("{ep}: {msg}");
                continue;
            }
        }
    }
    Err(last_err)
}

fn exchange_single_ap(
    endpoint: &str,
    access_token: &[u8],
    device_id: &str,
) -> Result<ApCredentials, ApError> {
    let addr = endpoint
        .to_socket_addrs()
        .map_err(|e| ApError::Other(format!("DNS resolve failed: {e}")))?
        .next()
        .ok_or_else(|| ApError::Other("no resolved addresses".into()))?;
    let mut stream = TcpStream::connect_timeout(&addr, Duration::from_secs(7))
        .map_err(|e| ApError::Other(format!("connect failed: {e}")))?;
    let _ = stream.set_read_timeout(Some(Duration::from_secs(10)));
    let _ = stream.set_write_timeout(Some(Duration::from_secs(10)));

    // 1. Diffie-Hellman local key pair.
    let mut priv_bytes = Zeroizing::new([0u8; 95]);
    getrandom::fill(&mut *priv_bytes)
        .map_err(|e| ApError::Other(format!("CSPRNG failed: {e}")))?;
    let dh_prime = BigUint::from_bytes_be(&DH_PRIME);
    let dh_gen = BigUint::from(2u32);
    let priv_key = BigUint::from_bytes_le(&*priv_bytes);
    let gc = dh_gen.modpow(&priv_key, &dh_prime).to_bytes_be();

    // 2. ClientHello.
    let mut client_nonce = [0u8; 16];
    getrandom::fill(&mut client_nonce)
        .map_err(|e| ApError::Other(format!("CSPRNG failed: {e}")))?;
    let hello_body = encode_client_hello(&gc, &client_nonce);
    let mut accumulator = Vec::with_capacity(6 + hello_body.len() + 512);
    accumulator.extend_from_slice(&[0x00, 0x04]);
    let hello_total = (2 + 4 + hello_body.len()) as u32;
    accumulator.extend_from_slice(&hello_total.to_be_bytes());
    accumulator.extend_from_slice(&hello_body);
    stream
        .write_all(&accumulator)
        .map_err(|e| ApError::Other(format!("send ClientHello failed: {e}")))?;

    // 3. APResponseMessage.
    let mut len_buf = [0u8; 4];
    stream
        .read_exact(&mut len_buf)
        .map_err(|e| ApError::Other(format!("read APResponse header failed: {e}")))?;
    let total_size = u32::from_be_bytes(len_buf) as usize;
    if !(4..=MAX_HANDSHAKE_SIZE).contains(&total_size) {
        return Err(ApError::Other(format!("invalid handshake packet size {total_size}")));
    }
    let mut resp_body = vec![0u8; total_size - 4];
    stream
        .read_exact(&mut resp_body)
        .map_err(|e| ApError::Other(format!("read APResponse body failed: {e}")))?;
    accumulator.extend_from_slice(&len_buf);
    accumulator.extend_from_slice(&resp_body);

    let (gs, gs_sig) = parse_ap_response(&resp_body)?;

    // 4. Verify server RSA-2048 signature on gs.
    verify_server_signature(&gs, &gs_sig)?;

    // 5. Compute DH shared secret & derive HMAC-SHA1 keys.
    let shared_secret = Zeroizing::new(
        BigUint::from_bytes_be(&gs)
            .modpow(&priv_key, &dh_prime)
            .to_bytes_be(),
    );
    let (challenge, send_key, recv_key) = compute_keys(&shared_secret, &accumulator)?;

    // 6. Send ClientResponsePlaintext.
    let resp_plain = encode_client_response_plaintext(&challenge);
    let plain_len = (4 + resp_plain.len()) as u32;
    stream
        .write_all(&plain_len.to_be_bytes())
        .map_err(|e| ApError::Other(format!("send plaintext header failed: {e}")))?;
    stream
        .write_all(&resp_plain)
        .map_err(|e| ApError::Other(format!("send plaintext body failed: {e}")))?;

    // 7. Encrypted Shannon framing for Login packet.
    let mut send_cipher = Shannon::new(&*send_key);
    let mut recv_cipher = Shannon::new(&*recv_key);

    let login_payload = Zeroizing::new(encode_client_response_encrypted(access_token, device_id));
    if login_payload.len() > u16::MAX as usize {
        return Err(ApError::Other("login payload exceeds frame limit".into()));
    }
    let mut frame = Zeroizing::new(Vec::with_capacity(3 + login_payload.len() + 4));
    frame.push(CMD_LOGIN);
    frame.extend_from_slice(&(login_payload.len() as u16).to_be_bytes());
    frame.extend_from_slice(&login_payload);
    send_cipher.nonce_u32(0);
    send_cipher.encrypt(&mut frame);
    let mut mac = [0u8; 4];
    send_cipher.finish(&mut mac);
    frame.extend_from_slice(&mac);
    stream
        .write_all(&frame)
        .map_err(|e| ApError::Other(format!("send Login packet failed: {e}")))?;

    // 8. Read encrypted response packet (APWelcome or AuthFailure).
    let mut hdr = [0u8; 3];
    stream
        .read_exact(&mut hdr)
        .map_err(|e| ApError::Other(format!("read response header failed: {e}")))?;
    recv_cipher.nonce_u32(0);
    recv_cipher.decrypt(&mut hdr);
    let cmd = hdr[0];
    let body_len = u16::from_be_bytes([hdr[1], hdr[2]]) as usize;
    let mut enc_buf = Zeroizing::new(vec![0u8; body_len + 4]);
    stream
        .read_exact(&mut enc_buf)
        .map_err(|e| ApError::Other(format!("read response payload failed: {e}")))?;
    recv_cipher.decrypt(&mut enc_buf[..body_len]);
    recv_cipher
        .check_mac(&enc_buf[body_len..])
        .map_err(|_| ApError::Other("AP response MAC check failed".into()))?;
    let payload = &enc_buf[..body_len];

    match cmd {
        CMD_AP_WELCOME => parse_ap_welcome(payload),
        CMD_AUTH_FAILURE => Err(parse_ap_login_failed(payload)),
        other => Err(ApError::Other(format!("unexpected AP packet 0x{other:02x}"))),
    }
}

fn verify_server_signature(gs: &[u8], sig: &[u8]) -> Result<(), ApError> {
    if sig.len() != SERVER_KEY_N.len() {
        return Err(ApError::Other("server signature length invalid".into()));
    }
    let n = BigUint::from_bytes_be(&SERVER_KEY_N);
    let e = BigUint::from(65537u32);
    let s = BigUint::from_bytes_be(sig);
    if s >= n {
        return Err(ApError::Other("server signature out of range".into()));
    }
    let em_raw = s.modpow(&e, &n).to_bytes_be();
    if em_raw.len() > 256 {
        return Err(ApError::Other("invalid RSA output length".into()));
    }
    let mut em = [0u8; 256];
    em[256 - em_raw.len()..].copy_from_slice(&em_raw);

    let digest = Sha1::digest(gs);
    let mut expected = [0u8; 256];
    expected[0] = 0x00;
    expected[1] = 0x01;
    let ps_end = 256 - 1 - SHA1_DIGEST_INFO.len() - digest.len();
    for b in &mut expected[2..ps_end] {
        *b = 0xff;
    }
    expected[ps_end] = 0x00;
    expected[ps_end + 1..ps_end + 1 + SHA1_DIGEST_INFO.len()].copy_from_slice(&SHA1_DIGEST_INFO);
    expected[ps_end + 1 + SHA1_DIGEST_INFO.len()..].copy_from_slice(&digest);

    let mut diff = 0u8;
    for (a, b) in em.iter().zip(expected.iter()) {
        diff |= a ^ b;
    }
    if diff != 0 {
        return Err(ApError::Other("AP server RSA signature verification failed".into()));
    }
    Ok(())
}

fn compute_keys(
    shared_secret: &[u8],
    packets: &[u8],
) -> Result<([u8; 20], Zeroizing<[u8; 32]>, Zeroizing<[u8; 32]>), ApError> {
    let mut data = Zeroizing::new(Vec::with_capacity(100));
    for i in 1u8..=5 {
        let mut mac = <HmacSha1 as KeyInit>::new_from_slice(shared_secret)
            .map_err(|_| ApError::Other("HMAC key init failed".into()))?;
        mac.update(packets);
        mac.update(&[i]);
        data.extend_from_slice(&mac.finalize().into_bytes());
    }
    let mut chal_mac = <HmacSha1 as KeyInit>::new_from_slice(&data[..20])
        .map_err(|_| ApError::Other("challenge HMAC init failed".into()))?;
    chal_mac.update(packets);
    let mut challenge = [0u8; 20];
    challenge.copy_from_slice(&chal_mac.finalize().into_bytes());

    let mut send_key = Zeroizing::new([0u8; 32]);
    let mut recv_key = Zeroizing::new([0u8; 32]);
    send_key.copy_from_slice(&data[0x14..0x34]);
    recv_key.copy_from_slice(&data[0x34..0x54]);
    Ok((challenge, send_key, recv_key))
}

fn encode_client_hello(gc: &[u8], nonce: &[u8; 16]) -> Vec<u8> {
    let platform = if cfg!(target_arch = "aarch64") || cfg!(target_arch = "arm") {
        PLATFORM_LINUX_ARM
    } else {
        PLATFORM_LINUX_X86_64
    };
    let mut build_info = Vec::new();
    pb_varint_field(&mut build_info, 10, 0); // PRODUCT_CLIENT
    pb_varint_field(&mut build_info, 20, 0); // PRODUCT_FLAG_NONE
    pb_varint_field(&mut build_info, 30, platform);
    pb_varint_field(&mut build_info, 40, SPOTIFY_DESKTOP_PROTO_VERSION);

    let mut dh = Vec::new();
    pb_bytes_field(&mut dh, 10, gc);
    pb_varint_field(&mut dh, 20, 1); // server_keys_known

    let mut crypto_hello = Vec::new();
    pb_bytes_field(&mut crypto_hello, 10, &dh);

    let mut out = Vec::new();
    pb_bytes_field(&mut out, 10, &build_info);
    pb_varint_field(&mut out, 30, 0); // CRYPTO_SUITE_SHANNON
    pb_bytes_field(&mut out, 50, &crypto_hello);
    pb_bytes_field(&mut out, 60, nonce);
    pb_bytes_field(&mut out, 70, &[0x1e]); // padding
    out
}

fn encode_client_response_plaintext(challenge: &[u8; 20]) -> Vec<u8> {
    let mut dh_resp = Vec::new();
    pb_bytes_field(&mut dh_resp, 10, challenge);
    let mut login_resp = Vec::new();
    pb_bytes_field(&mut login_resp, 10, &dh_resp);

    let mut out = Vec::new();
    pb_bytes_field(&mut out, 10, &login_resp);
    pb_bytes_field(&mut out, 20, &[]); // pow_response
    pb_bytes_field(&mut out, 30, &[]); // crypto_response
    out
}

fn encode_client_response_encrypted(access_token: &[u8], device_id: &str) -> Vec<u8> {
    let cpu = if cfg!(target_arch = "aarch64") || cfg!(target_arch = "arm") {
        CPU_ARM
    } else {
        CPU_X86_64
    };
    let mut creds = Zeroizing::new(Vec::new());
    pb_varint_field(&mut creds, 20, AUTH_TYPE_SPOTIFY_TOKEN);
    pb_bytes_field(&mut creds, 30, access_token);

    let mut sys = Vec::new();
    pb_varint_field(&mut sys, 10, cpu);
    pb_varint_field(&mut sys, 60, OS_ANDROID);
    pb_bytes_field(&mut sys, 90, b"filmcraft-spotify-oauth");
    if !device_id.is_empty() {
        pb_bytes_field(&mut sys, 100, device_id.as_bytes());
    }

    let mut out = Vec::new();
    pb_bytes_field(&mut out, 10, &creds);
    pb_bytes_field(&mut out, 50, &sys);
    pb_bytes_field(&mut out, 70, SPOTIFY_DESKTOP_VERSION_STR.as_bytes());
    out
}

fn parse_ap_response(data: &[u8]) -> Result<(Vec<u8>, Vec<u8>), ApError> {
    let mut challenge_bytes = None;
    let mut failed_bytes = None;
    for (num, wt, val) in pb_iter(data)? {
        if wt == 2 && num == 10 {
            challenge_bytes = Some(val.to_bytes());
        } else if wt == 2 && num == 30 {
            failed_bytes = Some(val.to_bytes());
        }
    }
    if let Some(failed) = failed_bytes {
        return Err(parse_ap_login_failed(failed));
    }
    let ch = challenge_bytes.ok_or_else(|| ApError::Other("missing AP challenge".into()))?;
    let lcc = find_bytes_field(ch, 10)
        .ok_or_else(|| ApError::Other("missing login_crypto_challenge".into()))?;
    let dh = find_bytes_field(lcc, 10)
        .ok_or_else(|| ApError::Other("missing diffie_hellman challenge".into()))?;
    let gs = find_bytes_field(dh, 10)
        .ok_or_else(|| ApError::Other("missing server DH key".into()))?;
    let sig = find_bytes_field(dh, 30)
        .ok_or_else(|| ApError::Other("missing server DH signature".into()))?;
    Ok((gs.to_vec(), sig.to_vec()))
}

fn parse_ap_welcome(data: &[u8]) -> Result<ApCredentials, ApError> {
    let mut username = String::new();
    let mut cred_type = 0u64;
    let mut auth_blob = Zeroizing::new(Vec::new());
    for (num, wt, val) in pb_iter(data)? {
        match (num, wt) {
            (10, 2) => {
                username = String::from_utf8(val.to_bytes().to_vec())
                    .map_err(|_| ApError::Other("invalid username UTF-8".into()))?;
            }
            (30, 0) => cred_type = val.to_varint(),
            (40, 2) => {
                auth_blob.clear();
                auth_blob.extend_from_slice(val.to_bytes());
            }
            _ => {}
        }
    }
    if username.is_empty() || auth_blob.is_empty() {
        return Err(ApError::Other("APWelcome missing username or reusable credentials".into()));
    }
    Ok(ApCredentials {
        username,
        auth_blob_b64: BASE64_STD.encode(&*auth_blob),
        cred_type,
    })
}

fn parse_ap_login_failed(data: &[u8]) -> ApError {
    let mut code = 0u64;
    let mut desc = String::new();
    if let Ok(fields) = pb_iter(data) {
        for (num, wt, val) in fields {
            match (num, wt) {
                (10, 0) => code = val.to_varint(),
                (40, 2) => desc = String::from_utf8_lossy(val.to_bytes()).into_owned(),
                _ => {}
            }
        }
    }
    if code == 2 {
        return ApError::TryAnotherAp;
    }
    let label = match code {
        0 => "ProtocolError",
        5 => "BadConnectionId",
        9 => "TravelRestriction",
        11 => "PremiumAccountRequired",
        12 => "BadCredentials",
        13 => "CouldNotValidateCredentials",
        14 => "AccountExists",
        15 => "ExtraVerificationRequired",
        16 => "InvalidAppKey",
        17 => "ApplicationBanned",
        _ => "UnknownError",
    };
    let message = if desc.is_empty() {
        label.to_owned()
    } else {
        format!("{label}: {desc}")
    };
    ApError::LoginFailed { code, message }
}

// --- Minimal protobuf wire helpers ---

fn pb_write_varint(out: &mut Vec<u8>, mut v: u64) {
    loop {
        let mut b = (v & 0x7f) as u8;
        v >>= 7;
        if v != 0 {
            b |= 0x80;
        }
        out.push(b);
        if v == 0 {
            break;
        }
    }
}

fn pb_varint_field(out: &mut Vec<u8>, field_num: u64, value: u64) {
    pb_write_varint(out, (field_num << 3) | 0);
    pb_write_varint(out, value);
}

fn pb_bytes_field(out: &mut Vec<u8>, field_num: u64, data: &[u8]) {
    pb_write_varint(out, (field_num << 3) | 2);
    pb_write_varint(out, data.len() as u64);
    out.extend_from_slice(data);
}

enum PbVal<'a> {
    Varint(u64),
    Bytes(&'a [u8]),
}

impl<'a> PbVal<'a> {
    fn to_varint(&self) -> u64 {
        match self {
            PbVal::Varint(v) => *v,
            PbVal::Bytes(_) => 0,
        }
    }
    fn to_bytes(&self) -> &'a [u8] {
        match self {
            PbVal::Bytes(b) => b,
            PbVal::Varint(_) => &[],
        }
    }
}

fn pb_read_varint(data: &[u8], pos: &mut usize) -> Result<u64, ApError> {
    let mut val = 0u64;
    let mut shift = 0u32;
    loop {
        if *pos >= data.len() || shift >= 64 {
            return Err(ApError::Other("truncated protobuf varint".into()));
        }
        let b = data[*pos];
        *pos += 1;
        val |= ((b & 0x7f) as u64) << shift;
        if b & 0x80 == 0 {
            return Ok(val);
        }
        shift += 7;
    }
}

fn pb_iter(data: &[u8]) -> Result<Vec<(u64, u64, PbVal<'_>)>, ApError> {
    let mut out = Vec::new();
    let mut pos = 0usize;
    while pos < data.len() {
        let tag = pb_read_varint(data, &mut pos)?;
        let num = tag >> 3;
        let wt = tag & 7;
        let val = match wt {
            0 => PbVal::Varint(pb_read_varint(data, &mut pos)?),
            1 => {
                if pos + 8 > data.len() {
                    return Err(ApError::Other("truncated fixed64".into()));
                }
                pos += 8;
                PbVal::Varint(0)
            }
            2 => {
                let len = pb_read_varint(data, &mut pos)? as usize;
                if pos + len > data.len() {
                    return Err(ApError::Other("truncated bytes field".into()));
                }
                let slice = &data[pos..pos + len];
                pos += len;
                PbVal::Bytes(slice)
            }
            5 => {
                if pos + 4 > data.len() {
                    return Err(ApError::Other("truncated fixed32".into()));
                }
                pos += 4;
                PbVal::Varint(0)
            }
            _ => return Err(ApError::Other(format!("unsupported wire type {wt}"))),
        };
        out.push((num, wt, val));
    }
    Ok(out)
}

fn find_bytes_field(data: &[u8], target: u64) -> Option<&[u8]> {
    pb_iter(data)
        .ok()?
        .into_iter()
        .find(|(num, wt, _)| *num == target && *wt == 2)
        .map(|(_, _, val)| val.to_bytes())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn live_ap_handshake_rejects_dummy_token_cleanly() {
        let res = exchange_oauth_token("invalid_dummy_token_for_handshake_test", "filmcraft-test", &[]);
        match res {
            Err(msg) => {
                println!("AP live response: {msg}");
                assert!(
                    msg.contains("Spotify AP login rejected"),
                    "expected live AP authentication rejection after passing RSA+Shannon handshake, got: {msg}"
                );
            }
            Ok(_) => panic!("dummy token must not succeed"),
        }
    }
}
