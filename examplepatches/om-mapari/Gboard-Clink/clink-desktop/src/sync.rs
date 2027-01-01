//! Clipboard sync between the desktop clipboard and a paired phone.

use std::io;
use std::sync::atomic::{AtomicBool, Ordering};
use std::time::Duration;

use tokio::io::{AsyncRead, AsyncWrite};
use tokio::sync::mpsc;
use tokio::time::{self, Instant, MissedTickBehavior};

use crate::client::resolve_connection;
use crate::discovery::MdnsDiscovery;
use crate::identity::{default_identity_dir, Identity};
use crate::image_sync::{ImageData, ImageError, ImageReceive, ImageSend, ReceivedImage};
use crate::proto::{read_frame, write_frame, Message, MAX_FRAME};
use crate::store::Store;
use crate::text_sync::{IncomingText, TextSync};
#[cfg(windows)]
use crate::windows_clipboard;
use crate::{Error, Result};

const POLL_INTERVAL: Duration = Duration::from_millis(200);
const PING_INTERVAL: Duration = Duration::from_secs(30);
const REPLY_DEADLINE: Duration = Duration::from_secs(75);
const WRITE_DEADLINE: Duration = Duration::from_secs(5);
const IMAGE_DEADLINE: Duration = Duration::from_secs(60);

pub(crate) enum Status {
    Waiting,
    Connected(String),
    Images(Option<bool>),
    Disconnected,
    Revoked,
}

/// Sync newly copied text and images until interrupted or the phone revokes its pairing.
#[cfg(windows)]
pub async fn run(name: &str) -> Result<()> {
    let (_sender, controls) = mpsc::channel(1);
    run_with_controls(name, controls, |status| match status {
        Status::Waiting => println!("Waiting for the paired phone. Press Ctrl+C to stop."),
        Status::Connected(name) => println!("Connected to {name}."),
        Status::Images(_) => {}
        Status::Disconnected => println!("Connection lost. Waiting for the paired phone."),
        Status::Revoked => println!("The phone removed this pairing."),
    })
    .await
}

#[cfg(windows)]
pub(crate) async fn run_with_controls(
    name: &str,
    controls: mpsc::Receiver<bool>,
    report: impl FnMut(Status) + Send,
) -> Result<()> {
    run_with_clipboard(name, WindowsClipboard, controls, report).await
}

pub(crate) async fn run_with_clipboard(
    name: &str,
    mut clipboard: impl Clipboard,
    mut controls: mpsc::Receiver<bool>,
    mut report: impl FnMut(Status) + Send,
) -> Result<()> {
    let _active = lock_operation()?;
    let store = Store::new(Store::default_path()?);
    if store.load()?.is_none() {
        return Err(Error::NotPaired);
    }
    let identity = Identity::load_or_create(&default_identity_dir()?)?;
    let mut text = TextSync::default();
    let mut sequence = clipboard.sequence();
    let images_supported = clipboard.supports_images();
    let mut delay = Duration::from_secs(1);
    report(Status::Waiting);
    loop {
        if let Ok(session) = resolve_connection(
            &MdnsDiscovery,
            &store,
            &identity,
            name,
            Duration::from_secs(4),
            images_supported,
        )
        .await
        {
            let phone_id = session.phone().phone_id.clone();
            let supports_settings = session.supports_image_settings();
            while controls.try_recv().is_ok() {}
            report(Status::Connected(session.phone().phone_name.clone()));
            report(Status::Images(None));
            if let Ok(()) = sync_session(
                session.into_stream(),
                &mut clipboard,
                &mut text,
                SessionOptions {
                    device_id: identity.device_id(),
                    phone_id: &phone_id,
                    supports_settings,
                    last_sequence: &mut sequence,
                    controls: &mut controls,
                    report: &mut report,
                },
            )
            .await
            {
                store.clear()?;
                report(Status::Revoked);
                return Ok(());
            }
            report(Status::Disconnected);
            delay = Duration::from_secs(1);
        }
        time::sleep(delay).await;
        delay = (delay * 2).min(Duration::from_secs(10));
    }
}

/// Guard pairing and clipboard sync against concurrent desktop processes.
pub fn lock_operation() -> Result<std::fs::File> {
    use std::fs::{self, OpenOptions, TryLockError};

    let directory = crate::identity::app_data_dir()?;
    fs::create_dir_all(&directory)?;
    let file = OpenOptions::new()
        .create(true)
        .truncate(false)
        .read(true)
        .write(true)
        .open(directory.join("active.lock"))?;
    match file.try_lock() {
        Ok(()) => Ok(file),
        Err(TryLockError::WouldBlock) => Err(Error::Busy),
        Err(TryLockError::Error(error)) => Err(error.into()),
    }
}
pub(crate) trait Clipboard {
    fn supports_images(&self) -> bool {
        true
    }

    fn sequence(&self) -> u32;
    fn read_text(&mut self) -> io::Result<Option<String>>;
    fn read_image(&mut self) -> io::Result<Option<Vec<u8>>>;
    fn write_text(&mut self, text: &str, expected: u32) -> io::Result<u32>;
    fn write_image(&mut self, image: &ImageData, expected: u32) -> io::Result<u32>;
}

#[cfg(windows)]
struct WindowsClipboard;

#[cfg(windows)]
impl Clipboard for WindowsClipboard {
    fn sequence(&self) -> u32 {
        windows_clipboard::get_sequence()
    }

    fn read_text(&mut self) -> io::Result<Option<String>> {
        windows_clipboard::read_text()
    }

    fn read_image(&mut self) -> io::Result<Option<Vec<u8>>> {
        windows_clipboard::read_image()
    }

    fn write_text(&mut self, text: &str, expected: u32) -> io::Result<u32> {
        windows_clipboard::write_text(text, expected)
    }

    fn write_image(&mut self, image: &ImageData, expected: u32) -> io::Result<u32> {
        windows_clipboard::write_image(
            &image.bytes,
            &image.mime,
            image.width,
            image.height,
            expected,
        )
    }
}

async fn send(writer: &mut (impl AsyncWrite + Unpin), message: &Message) -> Result<()> {
    time::timeout(WRITE_DEADLINE, write_frame(writer, message, MAX_FRAME))
        .await
        .map_err(|_| Error::Timeout("send"))?
}

enum Outbound {
    Frame(Message),
    Image(ImageSend),
}

async fn send_loop(
    mut writer: impl AsyncWrite + Unpin,
    mut priority: mpsc::Receiver<Message>,
    mut pending: mpsc::Receiver<Outbound>,
    images_enabled: &AtomicBool,
) -> Result<()> {
    loop {
        while let Ok(ctrl) = priority.try_recv() {
            send(&mut writer, &ctrl).await?;
        }
        let item = tokio::select! {
            biased;
            ctrl = priority.recv() => match ctrl {
                Some(msg) => {
                    send(&mut writer, &msg).await?;
                    continue;
                }
                None => return Ok(()),
            },
            item = pending.recv() => match item {
                Some(item) => item,
                None => return Ok(()),
            },
        };
        match item {
            Outbound::Frame(frame) => send(&mut writer, &frame).await?,
            Outbound::Image(image) => {
                if !images_enabled.load(Ordering::Relaxed) {
                    continue;
                }
                while let Ok(ctrl) = priority.try_recv() {
                    send(&mut writer, &ctrl).await?;
                }
                send(&mut writer, image.meta()).await?;
                for chunk in image.chunks() {
                    while let Ok(ctrl) = priority.try_recv() {
                        send(&mut writer, &ctrl).await?;
                    }
                    send(&mut writer, &chunk).await?;
                }
            }
        }
    }
}

async fn enqueue(priority: &mpsc::Sender<Message>, frame: Message) -> Result<()> {
    time::timeout(WRITE_DEADLINE, priority.send(frame))
        .await
        .map_err(|_| Error::Timeout("send queue"))?
        .map_err(|_| Error::Closed)
}

async fn reply_error(priority: &mpsc::Sender<Message>, code: &str) -> Result<()> {
    enqueue(
        priority,
        Message::Error {
            code: code.into(),
            message: None,
        },
    )
    .await
}

fn png_image(bytes: Vec<u8>) -> Option<ImageData> {
    if !bytes.starts_with(b"\x89PNG\r\n\x1a\n\0\0\0\rIHDR") {
        return None;
    }
    let width = u32::from_be_bytes(bytes.get(16..20)?.try_into().ok()?);
    let height = u32::from_be_bytes(bytes.get(20..24)?.try_into().ok()?);
    Some(ImageData {
        bytes,
        mime: "image/png".into(),
        width,
        height,
    })
}

struct SessionOptions<'a> {
    device_id: &'a str,
    phone_id: &'a str,
    supports_settings: bool,
    last_sequence: &'a mut u32,
    controls: &'a mut mpsc::Receiver<bool>,
    report: &'a mut (dyn FnMut(Status) + Send),
}

// A successful return means the phone revoked the pairing.
async fn sync_session(
    stream: impl AsyncRead + AsyncWrite + Unpin,
    clipboard: &mut impl Clipboard,
    text_state: &mut TextSync,
    options: SessionOptions<'_>,
) -> Result<()> {
    let (reader, writer) = tokio::io::split(stream);
    let (priority_tx, priority_rx) = mpsc::channel(16);
    let (pending, writes) = mpsc::channel(2);
    // An older phone does not advertise a shared setting. Preserve its existing
    // image behavior. A capable phone confirms its preference after HELLO.
    let images_enabled = AtomicBool::new(clipboard.supports_images() && !options.supports_settings);
    tokio::select! {
        result = receive_loop(reader, priority_tx, pending, clipboard, text_state, options, &images_enabled) => result,
        result = send_loop(writer, priority_rx, writes, &images_enabled) => result.and(Err(Error::Closed)),
    }
}

async fn receive_loop(
    mut reader: impl AsyncRead + Unpin,
    priority: mpsc::Sender<Message>,
    pending: mpsc::Sender<Outbound>,
    clipboard: &mut impl Clipboard,
    text_state: &mut TextSync,
    options: SessionOptions<'_>,
    images_enabled: &AtomicBool,
) -> Result<()> {
    let SessionOptions {
        device_id,
        phone_id,
        supports_settings,
        last_sequence: sequence,
        controls,
        report,
    } = options;
    let mut tick = time::interval(POLL_INTERVAL);
    tick.set_missed_tick_behavior(MissedTickBehavior::Skip);
    let mut last_received = Instant::now();
    let mut last_ping = last_received;
    let mut ping_number = 0;
    let mut receiving_image: Option<(ImageReceive, u32, Instant, bool)> = None;
    let mut setting_confirmed = false;

    loop {
        // Keep the same read alive across UI polling and keepalives. Dropping a
        // partially read frame would lose bytes and corrupt the next message.
        let message = {
            let read = read_frame(&mut reader, MAX_FRAME);
            tokio::pin!(read);
            loop {
                tokio::select! {
                    message = &mut read => break message?,
                    requested = controls.recv(), if setting_confirmed && !controls.is_closed() => {
                        if let Some(enabled) = requested {
                            enqueue(&priority, Message::SetImageSync { enabled }).await?;
                        }
                    }
                    _ = tick.tick() => {
                        let now = Instant::now();
                        if now.duration_since(last_received) >= REPLY_DEADLINE {
                            return Err(Error::Timeout("phone reply"));
                        }
                        if receiving_image.as_ref().is_some_and(|(_, _, started, _)| {
                            now.duration_since(*started) >= IMAGE_DEADLINE
                        }) {
                            return Err(Error::Timeout("image transfer"));
                        }
                        if now.duration_since(last_received.max(last_ping)) >= PING_INTERVAL {
                            ping_number += 1;
                            enqueue(&priority, Message::Ping { n: ping_number }).await?;
                            last_ping = now;
                        }
                        if !supports_settings || setting_confirmed {
                            let current = clipboard.sequence();
                            if current != *sequence {
                                if let Ok(slot) = pending.try_reserve() {
                                    poll_clipboard(clipboard, text_state, device_id, sequence, current, slot, images_enabled.load(Ordering::Relaxed));
                                }
                            }
                        }
                    }
                }
            }
        };
        last_received = Instant::now();
        if receiving_image.is_some()
            && matches!(
                message,
                Message::ClipText { .. } | Message::ClipImageMeta { .. }
            )
        {
            return Err(Error::Malformed("interleaved clipboard transfers".into()));
        }
        match message {
            Message::ClipText {
                id,
                origin,
                hash,
                text,
                ..
            } => {
                let applied = match text_state.inbound_valid(&id, &origin, phone_id, &hash, &text) {
                    IncomingText::Apply => match clipboard.write_text(&text, *sequence) {
                        Ok(updated) => {
                            *sequence = updated;
                            true
                        }
                        Err(error) if error.kind() == io::ErrorKind::Interrupted => false,
                        Err(_) => {
                            reply_error(&priority, "busy").await?;
                            continue;
                        }
                    },
                    IncomingText::Duplicate | IncomingText::UnsupportedText => false,
                    IncomingText::InvalidOrigin | IncomingText::InvalidHash => {
                        let code = if origin != phone_id {
                            "bad_request"
                        } else {
                            "bad_hash"
                        };
                        reply_error(&priority, code).await?;
                        if code == "bad_request" {
                            return Err(Error::Malformed("unexpected clipboard origin".into()));
                        }
                        continue;
                    }
                };
                text_state.remember(id.clone(), applied.then_some(hash));
                enqueue(&priority, Message::Ack { id }).await?;
            }
            meta @ Message::ClipImageMeta { .. } => {
                let receiver = ImageReceive::new(meta, phone_id)
                    .map_err(|_| Error::Malformed("invalid image metadata".into()))?;
                receiving_image = Some((
                    receiver,
                    *sequence,
                    last_received,
                    images_enabled.load(Ordering::Relaxed),
                ));
            }
            chunk @ Message::ImageChunk { .. } => {
                let Some((receiver, expected, _, permitted)) = receiving_image.as_mut() else {
                    return Err(Error::Malformed("unexpected image chunk".into()));
                };
                match receiver.push(chunk) {
                    Ok(Some(ReceivedImage { id, hash, image })) => {
                        let expected = *expected;
                        let permitted = *permitted;
                        receiving_image = None;
                        let mut applied = false;
                        if permitted && !text_state.is_duplicate(&id, &hash) {
                            match clipboard.write_image(&image, expected) {
                                Ok(updated) => {
                                    *sequence = updated;
                                    applied = true;
                                }
                                Err(error) if error.kind() == io::ErrorKind::Interrupted => {}
                                Err(error) if error.kind() == io::ErrorKind::InvalidData => {
                                    reply_error(&priority, "unsupported").await?;
                                    continue;
                                }
                                Err(_) => {
                                    reply_error(&priority, "busy").await?;
                                    continue;
                                }
                            }
                        }
                        text_state.remember(id.clone(), applied.then_some(hash));
                        enqueue(&priority, Message::Ack { id }).await?;
                    }
                    Ok(None) => {}
                    Err(ImageError::BadHash) => {
                        receiving_image = None;
                        reply_error(&priority, "bad_hash").await?;
                    }
                    Err(ImageError::InvalidFrame) => {
                        return Err(Error::Malformed("invalid image chunk".into()));
                    }
                }
            }
            Message::ImageSyncState { enabled } if supports_settings => {
                setting_confirmed = true;
                images_enabled.store(enabled && clipboard.supports_images(), Ordering::Relaxed);
                if !enabled {
                    if let Some((_, _, _, permitted)) = receiving_image.as_mut() {
                        *permitted = false;
                    }
                }
                report(Status::Images(Some(enabled)));
            }
            Message::Ping { n } => enqueue(&priority, Message::Pong { n }).await?,
            Message::Revoke { .. } => return Ok(()),
            _ => {}
        }
    }
}

fn poll_clipboard(
    clipboard: &mut impl Clipboard,
    state: &mut TextSync,
    origin: &str,
    sequence: &mut u32,
    current: u32,
    slot: mpsc::Permit<'_, Outbound>,
    images_enabled: bool,
) {
    let image = if images_enabled {
        clipboard.read_image()
    } else {
        Ok(None)
    };
    let item = match image {
        Ok(Some(bytes)) => png_image(bytes)
            .and_then(|image| ImageSend::new(image, origin).ok())
            .filter(|image| !state.same_content(image.hash()))
            .map(Outbound::Image),
        Ok(None) => match clipboard.read_text() {
            Ok(text) => text
                .and_then(|text| state.local(text, origin))
                .map(Outbound::Frame),
            Err(_) => return,
        },
        Err(_) => return,
    };
    if clipboard.sequence() != current {
        return;
    }
    *sequence = current;
    if let Some(item) = item {
        match &item {
            Outbound::Image(image) => state.sent(image.hash()),
            Outbound::Frame(Message::ClipText { hash, .. }) => state.sent(hash),
            _ => {}
        }
        slot.send(item);
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::proto::encode_frame;
    use crate::util::sha256_hex;
    use std::{cell::RefCell, rc::Rc};
    use tokio::io::AsyncWriteExt;

    #[derive(Clone, Default)]
    struct TestState {
        sequence: u32,
        text: String,
        image: Option<Vec<u8>>,
    }

    #[derive(Clone)]
    struct TestClipboard(Rc<RefCell<TestState>>);

    impl TestClipboard {
        fn copy(&self, value: &str) {
            let mut state = self.0.borrow_mut();
            state.sequence += 1;
            state.text = value.to_owned();
            state.image = None;
        }

        fn copy_image(&self, value: Vec<u8>) {
            let mut state = self.0.borrow_mut();
            state.sequence += 1;
            state.text.clear();
            state.image = Some(value);
        }
    }

    impl Clipboard for TestClipboard {
        fn sequence(&self) -> u32 {
            self.0.borrow().sequence
        }

        fn read_text(&mut self) -> io::Result<Option<String>> {
            Ok(Some(self.0.borrow().text.clone()))
        }

        fn read_image(&mut self) -> io::Result<Option<Vec<u8>>> {
            Ok(self.0.borrow().image.clone())
        }

        fn write_text(&mut self, text: &str, expected: u32) -> io::Result<u32> {
            if self.sequence() != expected {
                return Err(io::ErrorKind::Interrupted.into());
            }
            self.copy(text);
            Ok(self.sequence())
        }

        fn write_image(&mut self, image: &ImageData, expected: u32) -> io::Result<u32> {
            if self.sequence() != expected {
                return Err(io::ErrorKind::Interrupted.into());
            }
            self.copy_image(image.bytes.clone());
            Ok(self.sequence())
        }
    }

    #[tokio::test]
    async fn syncs_text_both_ways_with_fragmented_frames_and_no_echo() {
        const PHONE: &str = "aaaaaaaaaaaaaaaaaaaaaaaaaa";
        const DESKTOP: &str = "bbbbbbbbbbbbbbbbbbbbbbbbbb";
        let (desktop, mut phone) = tokio::io::duplex(4096);
        let local = TestClipboard(Rc::new(RefCell::new(TestState {
            sequence: 1,
            text: "existing".into(),
            image: None,
        })));
        let mut backend = local.clone();
        let mut state = TextSync::default();
        let mut seq = local.sequence();
        let (_requests, mut controls) = mpsc::channel(1);
        let mut report = |_| {};
        let app = sync_session(
            desktop,
            &mut backend,
            &mut state,
            SessionOptions {
                device_id: DESKTOP,
                phone_id: PHONE,
                supports_settings: false,
                last_sequence: &mut seq,
                controls: &mut controls,
                report: &mut report,
            },
        );
        let peer = async move {
            assert!(time::timeout(
                Duration::from_millis(300),
                read_frame(&mut phone, MAX_FRAME)
            )
            .await
            .is_err());
            let incoming = "नमस्ते from Android";
            let frame = encode_frame(
                &Message::ClipText {
                    id: "phone-clip".into(),
                    origin: PHONE.into(),
                    hash: sha256_hex(incoming.as_bytes()),
                    ts: 1,
                    text: incoming.into(),
                },
                MAX_FRAME,
            )
            .unwrap();
            phone.write_all(&frame[..2]).await.unwrap();
            local.copy("Hello from Windows");
            assert!(matches!(
                read_frame(&mut phone, MAX_FRAME).await.unwrap(),
                Message::ClipText { text, origin, .. } if text == "Hello from Windows" && origin == DESKTOP
            ));
            phone.write_all(&frame[2..]).await.unwrap();
            assert!(matches!(
                read_frame(&mut phone, MAX_FRAME).await.unwrap(),
                Message::Ack { id } if id == "phone-clip"
            ));
            assert_eq!(local.0.borrow().text, incoming);
            assert!(time::timeout(
                Duration::from_millis(300),
                read_frame(&mut phone, MAX_FRAME)
            )
            .await
            .is_err());
            write_frame(&mut phone, &Message::Revoke { reason: None }, MAX_FRAME)
                .await
                .unwrap();
        };
        let (result, ()) = time::timeout(Duration::from_secs(5), async { tokio::join!(app, peer) })
            .await
            .unwrap();
        result.unwrap();
    }

    #[tokio::test]
    async fn transfers_images_both_ways_and_drains_frames_while_sending() {
        const PHONE: &str = "aaaaaaaaaaaaaaaaaaaaaaaaaa";
        const DESKTOP: &str = "bbbbbbbbbbbbbbbbbbbbbbbbbb";
        let (desktop, phone) = tokio::io::duplex(512);
        let (mut phone_read, mut phone_write) = tokio::io::split(phone);
        let local = TestClipboard(Rc::new(RefCell::new(TestState::default())));
        let mut backend = local.clone();
        let mut state = TextSync::default();
        let mut seq = local.sequence();
        let (_requests, mut controls) = mpsc::channel(1);
        let mut report = |_| {};
        let app = sync_session(
            desktop,
            &mut backend,
            &mut state,
            SessionOptions {
                device_id: DESKTOP,
                phone_id: PHONE,
                supports_settings: false,
                last_sequence: &mut seq,
                controls: &mut controls,
                report: &mut report,
            },
        );
        let peer = async move {
            let png = |fill| {
                let mut bytes = b"\x89PNG\r\n\x1a\n\0\0\0\rIHDR\0\0\0\x20\0\0\0\x18".to_vec();
                bytes.resize(220_000, fill);
                bytes
            };
            let desktop_bytes = png(17);
            let phone_bytes = png(42);
            time::sleep(Duration::from_millis(60)).await;
            local.copy_image(desktop_bytes.clone());
            let start = read_frame(&mut phone_read, MAX_FRAME).await.unwrap();
            let mut desktop_image = ImageReceive::new(start, DESKTOP).unwrap();
            let phone_image =
                ImageSend::new(png_image(phone_bytes.clone()).unwrap(), PHONE).unwrap();

            let send_phone = async {
                send(&mut phone_write, phone_image.meta()).await.unwrap();
                for chunk in phone_image.chunks() {
                    send(&mut phone_write, &chunk).await.unwrap();
                }
            };
            let read_desktop = async {
                loop {
                    let frame = read_frame(&mut phone_read, MAX_FRAME).await.unwrap();
                    if let Some(image) = desktop_image.push(frame).unwrap() {
                        assert_eq!(image.image.bytes, desktop_bytes);
                        break;
                    }
                }
            };
            tokio::join!(send_phone, read_desktop);
            assert!(matches!(
                read_frame(&mut phone_read, MAX_FRAME).await.unwrap(),
                Message::Ack { .. }
            ));
            assert_eq!(
                local.0.borrow().image.as_deref(),
                Some(phone_bytes.as_slice())
            );
            assert!(time::timeout(
                Duration::from_millis(300),
                read_frame(&mut phone_read, MAX_FRAME)
            )
            .await
            .is_err());
            send(&mut phone_write, &Message::Revoke { reason: None })
                .await
                .unwrap();
        };
        let (result, ()) = time::timeout(Duration::from_secs(5), async { tokio::join!(app, peer) })
            .await
            .unwrap();
        result.unwrap();
    }

    #[tokio::test]
    async fn the_confirmed_image_setting_applies_in_both_directions() {
        const PHONE: &str = "aaaaaaaaaaaaaaaaaaaaaaaaaa";
        const DESKTOP: &str = "bbbbbbbbbbbbbbbbbbbbbbbbbb";
        let (desktop, mut phone) = tokio::io::duplex(4096);
        let local = TestClipboard(Rc::new(RefCell::new(TestState::default())));
        let mut backend = local.clone();
        let mut state = TextSync::default();
        let mut seq = local.sequence();
        let (requests, mut controls) = mpsc::channel(1);
        let (reports, mut setting) = mpsc::unbounded_channel();
        let mut report = move |status| {
            if let Status::Images(Some(enabled)) = status {
                reports.send(enabled).unwrap();
            }
        };
        let app = sync_session(
            desktop,
            &mut backend,
            &mut state,
            SessionOptions {
                device_id: DESKTOP,
                phone_id: PHONE,
                supports_settings: true,
                last_sequence: &mut seq,
                controls: &mut controls,
                report: &mut report,
            },
        );
        let peer = async move {
            send(&mut phone, &Message::ImageSyncState { enabled: false })
                .await
                .unwrap();
            assert_eq!(setting.recv().await, Some(false));
            let png = b"\x89PNG\r\n\x1a\n\0\0\0\rIHDR\0\0\0\x20\0\0\0\x18".to_vec();
            local.copy_image(png.clone());
            assert!(time::timeout(
                Duration::from_millis(300),
                read_frame(&mut phone, MAX_FRAME)
            )
            .await
            .is_err());

            let incoming = ImageSend::new(png_image(png.clone()).unwrap(), PHONE).unwrap();
            let sequence = local.sequence();
            send(&mut phone, incoming.meta()).await.unwrap();
            for chunk in incoming.chunks() {
                send(&mut phone, &chunk).await.unwrap();
            }
            assert!(matches!(
                read_frame(&mut phone, MAX_FRAME).await.unwrap(),
                Message::Ack { .. }
            ));
            assert_eq!(local.sequence(), sequence);

            requests.send(true).await.unwrap();
            assert!(matches!(
                read_frame(&mut phone, MAX_FRAME).await.unwrap(),
                Message::SetImageSync { enabled: true }
            ));
            send(&mut phone, &Message::ImageSyncState { enabled: true })
                .await
                .unwrap();
            assert_eq!(setting.recv().await, Some(true));
            assert!(time::timeout(
                Duration::from_millis(300),
                read_frame(&mut phone, MAX_FRAME)
            )
            .await
            .is_err());
            local.copy_image(png);
            assert!(matches!(
                read_frame(&mut phone, MAX_FRAME).await.unwrap(),
                Message::ClipImageMeta { .. }
            ));
            assert!(matches!(
                read_frame(&mut phone, MAX_FRAME).await.unwrap(),
                Message::ImageChunk { .. }
            ));
            send(&mut phone, &Message::Revoke { reason: None })
                .await
                .unwrap();
        };
        let (result, ()) = time::timeout(Duration::from_secs(5), async { tokio::join!(app, peer) })
            .await
            .unwrap();
        result.unwrap();
    }

    #[tokio::test]
    async fn catches_up_clipboard_copied_while_disconnected_after_image_setting_arrives() {
        const PHONE: &str = "aaaaaaaaaaaaaaaaaaaaaaaaaa";
        const DESKTOP: &str = "bbbbbbbbbbbbbbbbbbbbbbbbbb";
        let (desktop, mut phone) = tokio::io::duplex(4096);
        let local = TestClipboard(Rc::new(RefCell::new(TestState {
            sequence: 1,
            text: "before disconnect".into(),
            image: None,
        })));
        let mut seq = local.sequence();
        // Simulate a screenshot copied on Windows while the phone was offline.
        let png = b"\x89PNG\r\n\x1a\n\0\0\0\rIHDR\0\0\0\x20\0\0\0\x18".to_vec();
        local.copy_image(png.clone());

        let mut backend = local.clone();
        let mut state = TextSync::default();
        let (_requests, mut controls) = mpsc::channel(1);
        let mut report = |_| {};
        let app = sync_session(
            desktop,
            &mut backend,
            &mut state,
            SessionOptions {
                device_id: DESKTOP,
                phone_id: PHONE,
                supports_settings: true,
                last_sequence: &mut seq,
                controls: &mut controls,
                report: &mut report,
            },
        );
        let peer = async move {
            // Nothing is polled or dropped before ImageSyncState confirms image settings.
            assert!(time::timeout(
                Duration::from_millis(250),
                read_frame(&mut phone, MAX_FRAME)
            )
            .await
            .is_err());

            send(&mut phone, &Message::ImageSyncState { enabled: true })
                .await
                .unwrap();
            assert!(matches!(
                read_frame(&mut phone, MAX_FRAME).await.unwrap(),
                Message::ClipImageMeta { .. }
            ));
            assert!(matches!(
                read_frame(&mut phone, MAX_FRAME).await.unwrap(),
                Message::ImageChunk { .. }
            ));
            send(&mut phone, &Message::Revoke { reason: None })
                .await
                .unwrap();
        };
        let (result, ()) = time::timeout(Duration::from_secs(5), async { tokio::join!(app, peer) })
            .await
            .unwrap();
        result.unwrap();
    }
}
