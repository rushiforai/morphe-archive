//! Message types and the frame codec.
//!
//! A frame is a 4-byte big-endian length followed by one UTF-8 JSON object.
//! The length is checked before the payload is read.

use serde::{Deserialize, Serialize};
use tokio::io::{AsyncRead, AsyncReadExt, AsyncWrite, AsyncWriteExt};

use crate::util::{is_valid_device_id, is_valid_hex256};
use crate::{Error, Result};

/// Protocol version.
pub const PROTOCOL_VERSION: u32 = 1;
/// Frame limit before the peer is authenticated (bytes).
pub const MAX_FRAME_PRE_AUTH: usize = 4096;
/// Frame limit after authentication (bytes).
pub const MAX_FRAME: usize = 1_048_576;
/// Maximum clip text size (UTF-8 bytes).
pub const MAX_TEXT_BYTES: usize = 131_072;
/// Maximum encoded image size (bytes).
pub const MAX_IMAGE_BYTES: u64 = 16 * 1024 * 1024;
/// Maximum image width or height.
pub const MAX_IMAGE_SIDE: u32 = 16_384;
/// Maximum image pixel count.
pub const MAX_IMAGE_PIXELS: u64 = 67_108_864;
/// Maximum number of image chunks.
pub const MAX_IMAGE_CHUNKS: u32 = 256;
/// Maximum bytes of image data in one chunk (before base64url).
pub const MAX_CHUNK_BYTES: usize = 196_608;
/// Maximum length of a device name in bytes.
pub const MAX_NAME_BYTES: usize = 64;
/// Allowed image types.
pub const IMAGE_MIME_TYPES: [&str; 4] = ["image/png", "image/jpeg", "image/webp", "image/gif"];

/// Role of a device in a `HELLO` message.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "lowercase")]
pub enum Role {
    /// The phone (TLS server).
    Phone,
    /// The desktop (TLS client).
    Desktop,
}

/// All protocol messages. The JSON field `type` holds the name.
#[derive(Debug, Clone, PartialEq, Serialize, Deserialize)]
#[serde(tag = "type", rename_all_fields = "camelCase")]
pub enum Message {
    /// Desktop asks to pair.
    #[serde(rename = "PAIR_REQUEST")]
    PairRequest {
        /// Protocol version.
        v: u32,
        /// Desktop device ID.
        desktop_id: String,
        /// Desktop name.
        desktop_name: String,
        /// Random nonce, base64url (16 bytes).
        nonce_d: String,
        /// Proof, base64url (32 bytes).
        proof_d: String,
    },
    /// Phone accepts the pairing.
    #[serde(rename = "PAIR_OK")]
    PairOk {
        /// Protocol version.
        v: u32,
        /// Phone device ID.
        phone_id: String,
        /// Phone name.
        phone_name: String,
        /// Random nonce, base64url (16 bytes).
        nonce_p: String,
        /// Proof, base64url (32 bytes).
        proof_p: String,
    },
    /// Phone refuses the pairing.
    #[serde(rename = "PAIR_ERROR")]
    PairError {
        /// Error code.
        code: String,
        /// Optional text.
        #[serde(default, skip_serializing_if = "Option::is_none")]
        message: Option<String>,
    },
    /// First message after the handshake of a paired connection.
    #[serde(rename = "HELLO")]
    Hello {
        /// Protocol version.
        v: u32,
        /// Device ID of the sender.
        device_id: String,
        /// Device name of the sender.
        device_name: String,
        /// Role of the sender.
        role: Role,
        /// Support for changing the paired devices' shared image setting.
        #[serde(default, skip_serializing_if = "Option::is_none")]
        image_settings: Option<bool>,
    },
    /// Change the phone's persisted image setting over a capable paired session.
    #[serde(rename = "SET_IMAGE_SYNC")]
    SetImageSync {
        /// Whether both devices should sync images.
        enabled: bool,
    },
    /// The phone's authoritative image setting.
    #[serde(rename = "IMAGE_SYNC_STATE")]
    ImageSyncState {
        /// Whether both devices should sync images.
        enabled: bool,
    },
    /// Clipboard text.
    #[serde(rename = "CLIP_TEXT")]
    ClipText {
        /// Clip event ID (UUID v4).
        id: String,
        /// Device ID where the copy happened.
        origin: String,
        /// SHA-256 hex of the UTF-8 text.
        hash: String,
        /// Time of the copy, milliseconds.
        ts: u64,
        /// The text.
        text: String,
    },
    /// Start of a clipboard image.
    #[serde(rename = "CLIP_IMAGE_META")]
    ClipImageMeta {
        /// Clip event ID (UUID v4).
        id: String,
        /// Device ID where the copy happened.
        origin: String,
        /// SHA-256 hex of the encoded image bytes.
        hash: String,
        /// Time of the copy, milliseconds.
        ts: u64,
        /// Image type.
        mime: String,
        /// Encoded size in bytes.
        size: u64,
        /// Declared width in pixels.
        width: u32,
        /// Declared height in pixels.
        height: u32,
        /// Number of chunks.
        chunks: u32,
    },
    /// One part of an image.
    #[serde(rename = "IMAGE_CHUNK")]
    ImageChunk {
        /// Clip event ID.
        id: String,
        /// Chunk number, starts at 0.
        index: u32,
        /// Image bytes, base64url.
        data: String,
    },
    /// Acknowledge a clip.
    #[serde(rename = "ACK")]
    Ack {
        /// Clip event ID.
        id: String,
    },
    /// Keep-alive request.
    #[serde(rename = "PING")]
    Ping {
        /// Number to echo.
        n: u64,
    },
    /// Keep-alive answer.
    #[serde(rename = "PONG")]
    Pong {
        /// Number from the `PING`.
        n: u64,
    },
    /// Remove the pairing.
    #[serde(rename = "REVOKE")]
    Revoke {
        /// Optional reason.
        #[serde(default, skip_serializing_if = "Option::is_none")]
        reason: Option<String>,
    },
    /// Error report.
    #[serde(rename = "ERROR")]
    Error {
        /// Error code.
        code: String,
        /// Optional text.
        #[serde(default, skip_serializing_if = "Option::is_none")]
        message: Option<String>,
    },
}

fn malformed<T>(text: &str) -> Result<T> {
    Err(Error::Malformed(text.to_string()))
}

impl Message {
    /// Check the rules that JSON parsing cannot check.
    pub fn validate(&self) -> Result<()> {
        match self {
            Message::PairRequest {
                v,
                desktop_id,
                desktop_name,
                ..
            } => {
                if *v != PROTOCOL_VERSION {
                    return malformed("unsupported version");
                }
                if !is_valid_device_id(desktop_id) {
                    return malformed("bad desktop ID");
                }
                if desktop_name.len() > MAX_NAME_BYTES {
                    return malformed("desktop name too long");
                }
            }
            Message::PairOk {
                v,
                phone_id,
                phone_name,
                ..
            } => {
                if *v != PROTOCOL_VERSION {
                    return malformed("unsupported version");
                }
                if !is_valid_device_id(phone_id) {
                    return malformed("bad phone ID");
                }
                if phone_name.len() > MAX_NAME_BYTES {
                    return malformed("phone name too long");
                }
            }
            Message::Hello {
                v,
                device_id,
                device_name,
                ..
            } => {
                if *v != PROTOCOL_VERSION {
                    return malformed("unsupported version");
                }
                if !is_valid_device_id(device_id) {
                    return malformed("bad device ID");
                }
                if device_name.len() > MAX_NAME_BYTES {
                    return malformed("device name too long");
                }
            }
            Message::ClipText {
                id,
                origin,
                hash,
                text,
                ..
            } => {
                if id.is_empty() || id.len() > 64 {
                    return malformed("bad clip ID");
                }
                if !is_valid_device_id(origin) {
                    return malformed("bad origin");
                }
                if !is_valid_hex256(hash) {
                    return malformed("bad hash");
                }
                if text.is_empty() {
                    return malformed("empty text");
                }
                if text.len() > MAX_TEXT_BYTES {
                    return malformed("text too large");
                }
            }
            Message::ClipImageMeta {
                id,
                origin,
                hash,
                mime,
                size,
                width,
                height,
                chunks,
                ..
            } => {
                if id.is_empty() || id.len() > 64 {
                    return malformed("bad clip ID");
                }
                if !is_valid_device_id(origin) {
                    return malformed("bad origin");
                }
                if !is_valid_hex256(hash) {
                    return malformed("bad hash");
                }
                if !IMAGE_MIME_TYPES.contains(&mime.as_str()) {
                    return malformed("image type not allowed");
                }
                if *size == 0 || *size > MAX_IMAGE_BYTES {
                    return malformed("image size out of range");
                }
                if *width == 0
                    || *height == 0
                    || *width > MAX_IMAGE_SIDE
                    || *height > MAX_IMAGE_SIDE
                    || u64::from(*width) * u64::from(*height) > MAX_IMAGE_PIXELS
                {
                    return malformed("image dimensions out of range");
                }
                if *chunks == 0 || *chunks > MAX_IMAGE_CHUNKS {
                    return malformed("chunk count out of range");
                }
                let max_total = u64::from(*chunks) * MAX_CHUNK_BYTES as u64;
                if *size > max_total || u64::from(*chunks) > *size {
                    return malformed("chunk count does not fit the size");
                }
            }
            Message::ImageChunk { id, data, .. } => {
                if id.is_empty() || id.len() > 64 {
                    return malformed("bad clip ID");
                }
                // base64url grows data by 4/3. This check avoids a huge decode.
                if data.len() > MAX_CHUNK_BYTES.div_ceil(3) * 4 {
                    return malformed("chunk too large");
                }
            }
            Message::PairError { .. }
            | Message::SetImageSync { .. }
            | Message::ImageSyncState { .. }
            | Message::Ack { .. }
            | Message::Ping { .. }
            | Message::Pong { .. }
            | Message::Revoke { .. }
            | Message::Error { .. } => {}
        }
        Ok(())
    }
}

/// Encode a message as one frame (length prefix and JSON).
pub fn encode_frame(message: &Message, max: usize) -> Result<Vec<u8>> {
    message.validate()?;
    let payload = serde_json::to_vec(message)?;
    if payload.len() > max {
        return Err(Error::FrameTooLarge {
            len: payload.len(),
            max,
        });
    }
    let mut frame = Vec::with_capacity(payload.len() + 4);
    frame.extend_from_slice(&(payload.len() as u32).to_be_bytes());
    frame.extend_from_slice(&payload);
    Ok(frame)
}

/// Decode and validate one payload (without the length prefix).
pub fn decode_payload(payload: &[u8]) -> Result<Message> {
    let message: Message = serde_json::from_slice(payload)?;
    message.validate()?;
    Ok(message)
}

/// Read one frame. The length is checked before the payload is read.
pub async fn read_frame<R: AsyncRead + Unpin>(reader: &mut R, max: usize) -> Result<Message> {
    let mut prefix = [0u8; 4];
    match reader.read_exact(&mut prefix).await {
        Ok(_) => {}
        Err(e) if e.kind() == std::io::ErrorKind::UnexpectedEof => return Err(Error::Closed),
        Err(e) => return Err(Error::Io(e)),
    }
    let len = u32::from_be_bytes(prefix) as usize;
    if len == 0 {
        return malformed("empty frame");
    }
    if len > max {
        return Err(Error::FrameTooLarge { len, max });
    }
    let mut payload = vec![0u8; len];
    match reader.read_exact(&mut payload).await {
        Ok(_) => {}
        Err(e) if e.kind() == std::io::ErrorKind::UnexpectedEof => return Err(Error::Closed),
        Err(e) => return Err(Error::Io(e)),
    }
    decode_payload(&payload)
}

/// Write one frame.
pub async fn write_frame<W: AsyncWrite + Unpin>(
    writer: &mut W,
    message: &Message,
    max: usize,
) -> Result<()> {
    let frame = encode_frame(message, max)?;
    writer.write_all(&frame).await?;
    writer.flush().await?;
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::util::{new_device_id, sha256_hex};

    fn sample_text() -> Message {
        Message::ClipText {
            id: "0b3c1a52-0000-4000-8000-000000000001".into(),
            origin: new_device_id(),
            hash: sha256_hex(b"hi"),
            ts: 1,
            text: "hi".into(),
        }
    }

    fn sample_image_meta() -> Message {
        Message::ClipImageMeta {
            id: "0b3c1a52-0000-4000-8000-000000000002".into(),
            origin: new_device_id(),
            hash: sha256_hex(b"img"),
            ts: 1,
            mime: "image/png".into(),
            size: 1000,
            width: 10,
            height: 10,
            chunks: 1,
        }
    }

    #[test]
    fn json_field_names_follow_the_spec() {
        let json = serde_json::to_value(Message::PairRequest {
            v: 1,
            desktop_id: new_device_id(),
            desktop_name: "PC".into(),
            nonce_d: "n".into(),
            proof_d: "p".into(),
        })
        .unwrap();
        assert_eq!(json["type"], "PAIR_REQUEST");
        for key in ["v", "desktopId", "desktopName", "nonceD", "proofD"] {
            assert!(json.get(key).is_some(), "missing {key}");
        }
        let json = serde_json::to_value(Message::Hello {
            v: 1,
            device_id: new_device_id(),
            device_name: "x".into(),
            role: Role::Phone,
            image_settings: Some(true),
        })
        .unwrap();
        assert_eq!(json["role"], "phone");
        assert_eq!(json["imageSettings"], true);
        assert_eq!(json["deviceId"].as_str().unwrap().len(), 26);
    }

    #[test]
    fn image_setting_is_negotiated_and_has_a_strict_boolean_value() {
        let old = format!(
            r#"{{"type":"HELLO","v":1,"deviceId":"{}","deviceName":"Phone","role":"phone"}}"#,
            new_device_id()
        );
        assert!(matches!(
            decode_payload(old.as_bytes()).unwrap(),
            Message::Hello {
                image_settings: None,
                ..
            }
        ));
        assert!(matches!(
            decode_payload(br#"{"type":"SET_IMAGE_SYNC","enabled":false}"#).unwrap(),
            Message::SetImageSync { enabled: false }
        ));
        assert!(decode_payload(br#"{"type":"IMAGE_SYNC_STATE","enabled":"true"}"#).is_err());
        assert!(decode_payload(br#"{"type":"IMAGE_SYNC_STATE"}"#).is_err());
    }

    #[test]
    fn frame_round_trip() {
        let msg = sample_text();
        let frame = encode_frame(&msg, MAX_FRAME).unwrap();
        let len = u32::from_be_bytes(frame[..4].try_into().unwrap()) as usize;
        assert_eq!(len, frame.len() - 4);
        assert_eq!(decode_payload(&frame[4..]).unwrap(), msg);
    }

    #[test]
    fn unknown_fields_are_ignored() {
        let json = br#"{"type":"PING","n":5,"extra":"ignored"}"#;
        assert_eq!(decode_payload(json).unwrap(), Message::Ping { n: 5 });
    }

    #[test]
    fn unknown_type_is_rejected() {
        assert!(decode_payload(br#"{"type":"NOPE"}"#).is_err());
        assert!(decode_payload(br#"{"n":1}"#).is_err());
    }

    #[test]
    fn malformed_json_is_rejected() {
        assert!(decode_payload(b"{not json").is_err());
        assert!(decode_payload(b"[]").is_err());
        assert!(decode_payload(&[0xff, 0xfe, 0x00]).is_err());
        assert!(decode_payload(br#"{"type":"PING","n":"text"}"#).is_err());
    }

    #[test]
    fn text_rules() {
        let mut msg = sample_text();
        if let Message::ClipText { text, .. } = &mut msg {
            *text = String::new();
        }
        assert!(msg.validate().is_err());
        if let Message::ClipText { text, .. } = &mut msg {
            *text = "a".repeat(MAX_TEXT_BYTES + 1);
        }
        assert!(msg.validate().is_err());
        if let Message::ClipText { text, .. } = &mut msg {
            *text = "a".repeat(MAX_TEXT_BYTES);
        }
        assert!(msg.validate().is_ok());
    }

    #[test]
    fn image_meta_rules() {
        assert!(sample_image_meta().validate().is_ok());
        let bad = |edit: fn(&mut Message)| {
            let mut msg = sample_image_meta();
            edit(&mut msg);
            msg.validate().is_err()
        };
        assert!(bad(|m| {
            if let Message::ClipImageMeta { mime, .. } = m {
                *mime = "image/svg+xml".into();
            }
        }));
        assert!(bad(|m| {
            if let Message::ClipImageMeta { size, .. } = m {
                *size = MAX_IMAGE_BYTES + 1;
            }
        }));
        assert!(bad(|m| {
            if let Message::ClipImageMeta { size, .. } = m {
                *size = 0;
            }
        }));
        assert!(bad(|m| {
            if let Message::ClipImageMeta { width, .. } = m {
                *width = MAX_IMAGE_SIDE + 1;
            }
        }));
        assert!(bad(|m| {
            if let Message::ClipImageMeta { width, height, .. } = m {
                *width = 16_384;
                *height = 8_192;
            }
        }));
        assert!(bad(|m| {
            if let Message::ClipImageMeta { chunks, .. } = m {
                *chunks = MAX_IMAGE_CHUNKS + 1;
            }
        }));
        // 1 chunk cannot hold 1 MiB.
        assert!(bad(|m| {
            if let Message::ClipImageMeta { size, .. } = m {
                *size = 1_048_576;
            }
        }));
    }

    #[test]
    fn chunk_data_limit() {
        let ok = Message::ImageChunk {
            id: "x".into(),
            index: 0,
            data: "A".repeat(262_144),
        };
        assert!(ok.validate().is_ok());
        let too_big = Message::ImageChunk {
            id: "x".into(),
            index: 0,
            data: "A".repeat(262_145),
        };
        assert!(too_big.validate().is_err());
    }

    #[tokio::test]
    async fn oversized_frame_is_rejected_before_the_payload_is_read() {
        // The length says 5000 bytes. Only the prefix is present.
        let mut data: &[u8] = &5000u32.to_be_bytes();
        let err = read_frame(&mut data, MAX_FRAME_PRE_AUTH).await.unwrap_err();
        assert!(matches!(
            err,
            Error::FrameTooLarge {
                len: 5000,
                max: 4096
            }
        ));
    }

    #[tokio::test]
    async fn zero_length_frame_is_rejected() {
        let mut data: &[u8] = &0u32.to_be_bytes();
        assert!(matches!(
            read_frame(&mut data, MAX_FRAME).await,
            Err(Error::Malformed(_))
        ));
    }

    #[tokio::test]
    async fn short_frame_means_closed() {
        let mut bytes = 10u32.to_be_bytes().to_vec();
        bytes.extend_from_slice(b"abc");
        let mut data: &[u8] = &bytes;
        assert!(matches!(
            read_frame(&mut data, MAX_FRAME).await,
            Err(Error::Closed)
        ));
    }

    #[tokio::test]
    async fn encode_refuses_oversized_message() {
        let msg = Message::ClipText {
            id: "x".into(),
            origin: new_device_id(),
            hash: sha256_hex(b"a"),
            ts: 0,
            text: "a".repeat(MAX_TEXT_BYTES),
        };
        assert!(matches!(
            encode_frame(&msg, MAX_FRAME_PRE_AUTH),
            Err(Error::FrameTooLarge { .. })
        ));
    }

    #[tokio::test]
    async fn write_then_read() {
        let (mut a, mut b) = tokio::io::duplex(1024);
        let msg = sample_text();
        write_frame(&mut a, &msg, MAX_FRAME).await.unwrap();
        assert_eq!(read_frame(&mut b, MAX_FRAME).await.unwrap(), msg);
    }
}
