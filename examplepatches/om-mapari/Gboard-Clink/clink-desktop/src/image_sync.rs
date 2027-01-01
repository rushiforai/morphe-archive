//! Bounded image transfer over the paired connection.
//! The clipboard backend verifies the encoded image before displaying it.

use std::time::{SystemTime, UNIX_EPOCH};

use crate::proto::{Message, MAX_CHUNK_BYTES, MAX_IMAGE_BYTES};
use crate::text_sync::clip_id;
use crate::util::{b64u_decode, b64u_encode, sha256_hex};
use crate::{Error, Result};

/// Encoded clipboard image and its declared dimensions.
pub(crate) struct ImageData {
    pub(crate) bytes: Vec<u8>,
    pub(crate) mime: String,
    pub(crate) width: u32,
    pub(crate) height: u32,
}

/// Outgoing meta frame and lazy chunk encoding. Only one encoded chunk is allocated at a time.
pub(crate) struct ImageSend {
    meta: Message,
    bytes: Vec<u8>,
}

impl ImageSend {
    pub(crate) fn new(image: ImageData, origin: &str) -> Result<Self> {
        if image.bytes.is_empty() || image.bytes.len() > MAX_IMAGE_BYTES as usize {
            return Err(Error::Malformed("image size out of range".into()));
        }
        let ts = SystemTime::now()
            .duration_since(UNIX_EPOCH)
            .ok()
            .and_then(|duration| u64::try_from(duration.as_millis()).ok())
            .unwrap_or(0);
        let meta = Message::ClipImageMeta {
            id: clip_id(),
            origin: origin.to_owned(),
            hash: sha256_hex(&image.bytes),
            ts,
            mime: image.mime,
            size: image.bytes.len() as u64,
            width: image.width,
            height: image.height,
            chunks: image.bytes.len().div_ceil(MAX_CHUNK_BYTES) as u32,
        };
        meta.validate()?;
        Ok(Self {
            meta,
            bytes: image.bytes,
        })
    }

    pub(crate) fn meta(&self) -> &Message {
        &self.meta
    }

    pub(crate) fn hash(&self) -> &str {
        let Message::ClipImageMeta { hash, .. } = &self.meta else {
            unreachable!("ImageSend always contains image metadata");
        };
        hash
    }

    pub(crate) fn chunks(&self) -> impl Iterator<Item = Message> + '_ {
        let Message::ClipImageMeta { id, .. } = &self.meta else {
            unreachable!("ImageSend always contains image metadata");
        };
        self.bytes
            .chunks(MAX_CHUNK_BYTES)
            .enumerate()
            .map(|(index, bytes)| Message::ImageChunk {
                id: id.clone(),
                index: index as u32,
                data: b64u_encode(bytes),
            })
    }
}

#[derive(Debug, PartialEq, Eq)]
pub(crate) enum ImageError {
    InvalidFrame,
    BadHash,
}

pub(crate) struct ReceivedImage {
    pub(crate) id: String,
    pub(crate) hash: String,
    pub(crate) image: ImageData,
}

/// At most one inbound image transfer per connection.
pub(crate) struct ImageReceive {
    image: Option<ReceivedImage>,
    size: usize,
    chunks: u32,
    next: u32,
}

impl ImageReceive {
    pub(crate) fn new(meta: Message, phone_id: &str) -> std::result::Result<Self, ImageError> {
        meta.validate().map_err(|_| ImageError::InvalidFrame)?;
        let Message::ClipImageMeta {
            id,
            origin,
            hash,
            mime,
            size,
            width,
            height,
            chunks,
            ..
        } = meta
        else {
            return Err(ImageError::InvalidFrame);
        };
        if origin != phone_id {
            return Err(ImageError::InvalidFrame);
        }

        Ok(Self {
            image: Some(ReceivedImage {
                id,
                hash,
                image: ImageData {
                    // Do not allocate for the declared size until chunk data arrives.
                    bytes: Vec::new(),
                    mime,
                    width,
                    height,
                },
            }),
            size: size as usize,
            chunks,
            next: 0,
        })
    }

    pub(crate) fn push(
        &mut self,
        chunk: Message,
    ) -> std::result::Result<Option<ReceivedImage>, ImageError> {
        chunk.validate().map_err(|_| ImageError::InvalidFrame)?;
        let Message::ImageChunk { id, index, data } = chunk else {
            return Err(ImageError::InvalidFrame);
        };
        let image = self.image.as_mut().ok_or(ImageError::InvalidFrame)?;
        if id != image.id || index != self.next || self.next >= self.chunks {
            return Err(ImageError::InvalidFrame);
        }

        let bytes = b64u_decode(&data).map_err(|_| ImageError::InvalidFrame)?;
        if bytes.is_empty() || bytes.len() > MAX_CHUNK_BYTES {
            return Err(ImageError::InvalidFrame);
        }

        let buffer = &mut image.image.bytes;
        let received = buffer.len() + bytes.len();
        let remaining_chunks = (self.chunks - self.next - 1) as usize;
        if received > self.size {
            return Err(ImageError::InvalidFrame);
        }
        let remaining_bytes = self.size - received;
        if remaining_bytes < remaining_chunks
            || remaining_bytes > remaining_chunks * MAX_CHUNK_BYTES
        {
            return Err(ImageError::InvalidFrame);
        }

        if received > buffer.capacity() {
            // Grow as data arrives, but cap the capacity at the declared transfer size.
            let capacity = received.max((buffer.capacity() * 2).min(self.size));
            buffer
                .try_reserve_exact(capacity - buffer.len())
                .map_err(|_| ImageError::InvalidFrame)?;
        }
        buffer.extend_from_slice(&bytes);
        self.next += 1;
        if remaining_chunks > 0 {
            return Ok(None);
        }
        if sha256_hex(buffer) != image.hash {
            return Err(ImageError::BadHash);
        }
        Ok(self.image.take())
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::proto::{encode_frame, MAX_FRAME};

    const PHONE: &str = "aaaaaaaaaaaaaaaaaaaaaaaaaa";
    const DESKTOP: &str = "bbbbbbbbbbbbbbbbbbbbbbbbbb";

    fn image(size: usize) -> ImageData {
        ImageData {
            bytes: (0..size).map(|n| (n % 251) as u8).collect(),
            mime: "image/png".into(),
            width: 1024,
            height: 768,
        }
    }

    #[test]
    fn transfers_the_largest_allowed_image_in_valid_frames() {
        let source = image(MAX_IMAGE_BYTES as usize);
        let expected = source.bytes.clone();
        let outgoing = ImageSend::new(source, PHONE).unwrap();
        let mut incoming = ImageReceive::new(outgoing.meta().clone(), PHONE).unwrap();
        let mut received = None;
        for chunk in outgoing.chunks() {
            assert!(encode_frame(&chunk, MAX_FRAME).is_ok());
            received = incoming.push(chunk).unwrap();
        }
        let received = received.unwrap();
        let Message::ClipImageMeta { id, .. } = outgoing.meta() else {
            unreachable!();
        };
        assert_eq!(&received.id, id);
        assert_eq!(received.hash, outgoing.hash());
        assert_eq!(received.image.bytes, expected);
        assert_eq!(received.image.mime, "image/png");
        assert_eq!((received.image.width, received.image.height), (1024, 768));
    }

    #[test]
    fn rejects_foreign_origin_or_invalid_image_metadata() {
        let outgoing = ImageSend::new(image(32), PHONE).unwrap();
        assert!(matches!(
            ImageReceive::new(outgoing.meta().clone(), DESKTOP),
            Err(ImageError::InvalidFrame)
        ));
        let mut meta = outgoing.meta().clone();
        if let Message::ClipImageMeta { width, .. } = &mut meta {
            *width = 0;
        }
        assert!(matches!(
            ImageReceive::new(meta, PHONE),
            Err(ImageError::InvalidFrame)
        ));
    }

    #[test]
    fn rejects_unexpected_indices_and_impossible_remaining_sizes() {
        let outgoing = ImageSend::new(image(MAX_CHUNK_BYTES + 2), PHONE).unwrap();
        let mut incoming = ImageReceive::new(outgoing.meta().clone(), PHONE).unwrap();
        assert!(matches!(
            incoming.push(outgoing.chunks().nth(1).unwrap()),
            Err(ImageError::InvalidFrame)
        ));
        let mut chunk = outgoing.chunks().next().unwrap();
        if let Message::ImageChunk { data, .. } = &mut chunk {
            // The remaining chunk cannot cover the declared size.
            *data = b64u_encode(&[1]);
        }
        assert!(matches!(
            incoming.push(chunk),
            Err(ImageError::InvalidFrame)
        ));
    }

    #[test]
    fn rejects_an_image_with_a_valid_shape_but_altered_bytes() {
        let outgoing = ImageSend::new(image(32), PHONE).unwrap();
        let mut incoming = ImageReceive::new(outgoing.meta().clone(), PHONE).unwrap();
        let mut chunk = outgoing.chunks().next().unwrap();
        if let Message::ImageChunk { data, .. } = &mut chunk {
            *data = b64u_encode(&[251; 32]);
        }
        assert!(matches!(incoming.push(chunk), Err(ImageError::BadHash)));
    }
}
