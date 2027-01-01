//! Interop client for the Java phone core.
//!
//! The Java test starts a phone server on loopback and runs this program against it.
//! The program prints simple lines (`KEY value`) so the test can check them.
//!
//! Commands:
//! - `id`: print `DESKTOP_ID <id>`. The Java test needs the ID to build the pairing link.
//! - `run --addr HOST:PORT --link LINK [--name NAME]`: pair, reconnect, then exchange
//!   PING, text clips and image clips in both directions, then send REVOKE.
//!
//! Set `CLINK_DATA_DIR` to a scratch folder. Then the program does not touch real app data.

use std::net::SocketAddr;
use std::process::ExitCode;
use std::time::{Duration, Instant};

use clink_desktop::client;
use clink_desktop::identity::{default_identity_dir, Identity};
use clink_desktop::pairing::QrPayload;
use clink_desktop::proto::{Message, MAX_CHUNK_BYTES};
use clink_desktop::util::{b64u_decode, b64u_encode, now_unix, sha256_hex};
use clink_desktop::Error;

const TEXT_FROM_DESKTOP: &str = "hello from rust \u{e9} \u{1F642}\nsecond line";
const IMAGE_LEN: usize = 300_000;
const OVERALL_LIMIT: Duration = Duration::from_secs(30);

/// The image bytes are a fixed pattern. The Java test builds the same bytes.
fn image_bytes() -> Vec<u8> {
    (0..IMAGE_LEN).map(|i| ((i * 31 + 7) % 251) as u8).collect()
}

fn arg_value(args: &[String], name: &str) -> Option<String> {
    let mut iter = args.iter();
    while let Some(arg) = iter.next() {
        if arg == name {
            return iter.next().cloned();
        }
    }
    None
}

fn now_ms() -> u64 {
    std::time::SystemTime::now()
        .duration_since(std::time::UNIX_EPOCH)
        .map(|d| d.as_millis() as u64)
        .unwrap_or(0)
}

fn fail(text: &str) -> Error {
    Error::Malformed(text.to_string())
}

/// State of an image that the phone sends to us.
struct ImageIn {
    id: String,
    hash: String,
    size: u64,
    chunks: u32,
    next: u32,
    bytes: Vec<u8>,
}

async fn run(args: Vec<String>) -> Result<(), Error> {
    let command = args.first().map(String::as_str).unwrap_or("");
    let identity = Identity::load_or_create(&default_identity_dir()?)?;
    match command {
        "id" => {
            println!("DESKTOP_ID {}", identity.device_id());
            Ok(())
        }
        "run" => {
            let addr: SocketAddr = arg_value(&args, "--addr")
                .ok_or_else(|| fail("missing --addr"))?
                .parse()
                .map_err(|_| fail("bad --addr"))?;
            let link = arg_value(&args, "--link").ok_or_else(|| fail("missing --link"))?;
            let name = arg_value(&args, "--name").unwrap_or_else(|| "Interop PC".to_string());
            interop(addr, &identity, &name, &link).await
        }
        _ => Err(fail("usage: interop_client <id|run> ...")),
    }
}

async fn interop(
    addr: SocketAddr,
    identity: &Identity,
    name: &str,
    link: &str,
) -> Result<(), Error> {
    // 1. Pair with the secret from the link.
    let payload = QrPayload::parse(link, now_unix())?;
    println!("LINK_PARSED {}", payload.desktop_name);
    let phone = client::pair(addr, identity, name, &payload, now_unix()).await?;
    println!("PAIRED {} {}", phone.phone_id, phone.phone_name);

    // 2. Reconnect with the pinned phone certificate and say HELLO.
    let mut session = client::connect_paired(addr, identity, name, &phone).await?;
    println!("HELLO_OK {}", session.phone().phone_id);

    // 3. Send PING, one text clip, and one image clip.
    session.send(&Message::Ping { n: 7 }).await?;
    let text_id = format!("rust-text-{}", now_ms());
    session
        .send(&Message::ClipText {
            id: text_id.clone(),
            origin: identity.device_id().to_string(),
            hash: sha256_hex(TEXT_FROM_DESKTOP.as_bytes()),
            ts: now_ms(),
            text: TEXT_FROM_DESKTOP.to_string(),
        })
        .await?;
    let image = image_bytes();
    let image_id = format!("rust-image-{}", now_ms());
    let chunk_count = image.len().div_ceil(MAX_CHUNK_BYTES);
    session
        .send(&Message::ClipImageMeta {
            id: image_id.clone(),
            origin: identity.device_id().to_string(),
            hash: sha256_hex(&image),
            ts: now_ms(),
            mime: "image/png".to_string(),
            size: image.len() as u64,
            width: 300,
            height: 200,
            chunks: chunk_count as u32,
        })
        .await?;
    for (index, part) in image.chunks(MAX_CHUNK_BYTES).enumerate() {
        session
            .send(&Message::ImageChunk {
                id: image_id.clone(),
                index: index as u32,
                data: b64u_encode(part),
            })
            .await?;
    }

    // 4. Read until all expected events happened.
    let (mut pong, mut ack_text, mut ack_image) = (false, false, false);
    let (mut got_text, mut got_image) = (false, false);
    let mut incoming: Option<ImageIn> = None;
    let started = Instant::now();
    while !(pong && ack_text && ack_image && got_text && got_image) {
        if started.elapsed() > OVERALL_LIMIT {
            return Err(fail("timeout: not all events arrived"));
        }
        match session.recv_timeout(Duration::from_secs(10)).await? {
            Message::Pong { n } => {
                if n != 7 {
                    return Err(fail("wrong PONG number"));
                }
                pong = true;
                println!("PONG {n}");
            }
            Message::Ping { n } => session.send(&Message::Pong { n }).await?,
            Message::Ack { id } => {
                if id == text_id {
                    ack_text = true;
                    println!("ACK_TEXT");
                } else if id == image_id {
                    ack_image = true;
                    println!("ACK_IMAGE");
                } else {
                    return Err(fail("ACK for an unknown id"));
                }
            }
            Message::ClipText {
                id, hash, text, ..
            } => {
                if sha256_hex(text.as_bytes()) != hash {
                    return Err(fail("text hash mismatch"));
                }
                session.send(&Message::Ack { id }).await?;
                println!("GOT_TEXT {}", text.replace('\n', "\\n"));
                got_text = true;
            }
            Message::ClipImageMeta {
                id,
                hash,
                size,
                chunks,
                ..
            } => {
                incoming = Some(ImageIn {
                    id,
                    hash,
                    size,
                    chunks,
                    next: 0,
                    bytes: Vec::new(),
                });
            }
            Message::ImageChunk { id, index, data } => {
                let state = incoming
                    .as_mut()
                    .ok_or_else(|| fail("chunk without meta"))?;
                if id != state.id || index != state.next {
                    return Err(fail("chunk out of order"));
                }
                state.bytes.extend_from_slice(&b64u_decode(&data)?);
                state.next += 1;
                if state.next == state.chunks {
                    let done = incoming.take().ok_or_else(|| fail("no image"))?;
                    if done.bytes.len() as u64 != done.size || sha256_hex(&done.bytes) != done.hash
                    {
                        return Err(fail("image size or hash mismatch"));
                    }
                    session.send(&Message::Ack { id: done.id }).await?;
                    println!("GOT_IMAGE {} {}", done.size, &done.hash[..8]);
                    got_image = true;
                }
            }
            other => {
                return Err(fail(&format!(
                    "unexpected message: {:?}",
                    format!("{other:?}").chars().take(40).collect::<String>()
                )));
            }
        }
    }

    // 5. Remove the pairing.
    session
        .send(&Message::Revoke {
            reason: Some("interop test".to_string()),
        })
        .await?;
    println!("REVOKE_SENT");
    println!("DONE");
    Ok(())
}

#[tokio::main]
async fn main() -> ExitCode {
    let args: Vec<String> = std::env::args().skip(1).collect();
    match run(args).await {
        Ok(()) => ExitCode::SUCCESS,
        Err(e) => {
            println!("ERROR {e}");
            ExitCode::FAILURE
        }
    }
}
