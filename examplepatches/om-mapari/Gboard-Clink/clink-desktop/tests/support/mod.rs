//! Test helpers: a fake phone that speaks protocol v1, and a relaying man in the middle.
#![allow(dead_code)]

use std::net::SocketAddr;
use std::sync::{Arc, Mutex};
use std::time::Duration;

use clink_desktop::identity::Identity;
use clink_desktop::pairing::{PairedDesktop, PairingSecret, PairingWindow, PhoneInfo};
use clink_desktop::proto::{
    read_frame, write_frame, Message, Role, MAX_FRAME, MAX_FRAME_PRE_AUTH, PROTOCOL_VERSION,
};
use clink_desktop::transport::{
    accept_tls, client_config, client_fingerprint, connect_tls, server_config, ServerTrust,
};
use clink_desktop::util::{new_device_id, now_unix};
use clink_desktop::Error;
use tokio::net::TcpListener;
use tokio::task::JoinHandle;

/// Everything that the fake phone knows and counts.
pub struct PhoneState {
    pub phone: PhoneInfo,
    pub paired: Vec<PairedDesktop>,
    pub window: Option<PairingWindow>,
    /// Clock of the phone, Unix seconds.
    pub now: u64,
    pub received_texts: Vec<String>,
    pub connections: u32,
    pub frames_read: u32,
    pub oversized_first_frames: u32,
    pub malformed_first_frames: u32,
    pub dropped_unpaired_first_frames: u32,
}

impl PhoneState {
    pub fn new() -> Arc<Mutex<PhoneState>> {
        Arc::new(Mutex::new(PhoneState {
            phone: PhoneInfo {
                phone_id: new_device_id(),
                phone_name: "Fake phone".into(),
            },
            paired: Vec::new(),
            window: None,
            now: now_unix(),
            received_texts: Vec::new(),
            connections: 0,
            frames_read: 0,
            oversized_first_frames: 0,
            malformed_first_frames: 0,
            dropped_unpaired_first_frames: 0,
        }))
    }
}

pub struct FakePhone {
    pub identity: Identity,
    pub state: Arc<Mutex<PhoneState>>,
    pub addr: SocketAddr,
    task: JoinHandle<()>,
}

impl FakePhone {
    /// Start a new phone with a new identity on a free port.
    pub async fn start_new() -> FakePhone {
        Self::start(Identity::generate().unwrap(), PhoneState::new(), 0).await
    }

    /// Start a phone with a given identity and state. Use port 0 for a free port.
    pub async fn start(identity: Identity, state: Arc<Mutex<PhoneState>>, port: u16) -> FakePhone {
        let listener = TcpListener::bind(("127.0.0.1", port)).await.unwrap();
        let addr = listener.local_addr().unwrap();
        let allow_state = state.clone();
        let allow = Arc::new(move |fingerprint: &str| {
            let st = allow_state.lock().unwrap();
            st.paired.iter().any(|d| d.fingerprint == fingerprint)
                || st.window.as_ref().is_some_and(|w| w.is_open(st.now))
        });
        let config = server_config(&identity, allow).unwrap();
        let own_fp = identity.fingerprint();
        let task_state = state.clone();
        let task = tokio::spawn(async move {
            loop {
                let Ok((tcp, _)) = listener.accept().await else {
                    return;
                };
                let config = config.clone();
                let state = task_state.clone();
                let own_fp = own_fp.clone();
                tokio::spawn(async move {
                    handle(tcp, config, own_fp, state).await;
                });
            }
        });
        FakePhone {
            identity,
            state,
            addr,
            task,
        }
    }

    /// Open a pairing window for the given secret.
    pub fn open_window(&self, secret: &PairingSecret, expires_at: u64) {
        self.state.lock().unwrap().window = Some(PairingWindow::open(secret.clone(), expires_at));
    }

    pub fn set_now(&self, now: u64) {
        self.state.lock().unwrap().now = now;
    }

    pub fn paired_fingerprints(&self) -> Vec<String> {
        let st = self.state.lock().unwrap();
        st.paired.iter().map(|d| d.fingerprint.clone()).collect()
    }

    pub fn phone_id(&self) -> String {
        self.state.lock().unwrap().phone.phone_id.clone()
    }

    pub fn fingerprint(&self) -> String {
        self.identity.fingerprint()
    }

    pub fn stop(self) {
        self.task.abort();
    }
}

async fn handle(
    tcp: tokio::net::TcpStream,
    config: Arc<rustls::ServerConfig>,
    own_fp: String,
    state: Arc<Mutex<PhoneState>>,
) {
    state.lock().unwrap().connections += 1;
    let Ok(mut stream) = accept_tls(tcp, config, Duration::from_secs(5)).await else {
        return;
    };
    let Some(peer_fp) = client_fingerprint(&stream) else {
        return;
    };
    let paired = state
        .lock()
        .unwrap()
        .paired
        .iter()
        .any(|d| d.fingerprint == peer_fp);
    let max = if paired {
        MAX_FRAME
    } else {
        MAX_FRAME_PRE_AUTH
    };
    let first =
        match tokio::time::timeout(Duration::from_secs(5), read_frame(&mut stream, max)).await {
            Ok(Ok(message)) => message,
            Ok(Err(Error::FrameTooLarge { .. })) => {
                state.lock().unwrap().oversized_first_frames += 1;
                return;
            }
            Ok(Err(Error::Malformed(_))) => {
                state.lock().unwrap().malformed_first_frames += 1;
                return;
            }
            _ => return,
        };
    state.lock().unwrap().frames_read += 1;
    match first {
        Message::PairRequest { .. } => {
            let outcome = {
                let mut st = state.lock().unwrap();
                let now = st.now;
                let phone = st.phone.clone();
                match st.window.as_mut() {
                    None => Err(clink_desktop::pairing::PairErrorCode::NoWindow),
                    Some(window) => {
                        let result = window.handle_request(now, &first, &own_fp, &peer_fp, &phone);
                        if let Ok((_, desktop)) = &result {
                            st.paired.push(desktop.clone());
                        }
                        result.map(|(reply, _)| reply)
                    }
                }
            };
            let reply = match outcome {
                Ok(reply) => reply,
                Err(code) => code.to_message(),
            };
            let _ = write_frame(&mut stream, &reply, MAX_FRAME_PRE_AUTH).await;
        }
        Message::Hello {
            role: Role::Desktop,
            ..
        } if paired => {
            let phone = state.lock().unwrap().phone.clone();
            let hello = Message::Hello {
                v: PROTOCOL_VERSION,
                device_id: phone.phone_id,
                device_name: phone.phone_name,
                role: Role::Phone,
                image_settings: None,
            };
            if write_frame(&mut stream, &hello, MAX_FRAME).await.is_err() {
                return;
            }
            loop {
                let Ok(Ok(message)) = tokio::time::timeout(
                    Duration::from_secs(30),
                    read_frame(&mut stream, MAX_FRAME),
                )
                .await
                else {
                    return;
                };
                state.lock().unwrap().frames_read += 1;
                let reply = match message {
                    Message::Ping { n } => Some(Message::Pong { n }),
                    Message::ClipText { id, text, .. } => {
                        state.lock().unwrap().received_texts.push(text);
                        Some(Message::Ack { id })
                    }
                    Message::Revoke { .. } => {
                        state
                            .lock()
                            .unwrap()
                            .paired
                            .retain(|d| d.fingerprint != peer_fp);
                        return;
                    }
                    _ => None,
                };
                if let Some(reply) = reply {
                    if write_frame(&mut stream, &reply, MAX_FRAME).await.is_err() {
                        return;
                    }
                }
            }
        }
        _ => {
            state.lock().unwrap().dropped_unpaired_first_frames += 1;
        }
    }
}

/// A man in the middle. It accepts any desktop and relays the first frame to the real phone.
pub struct Mitm {
    pub addr: SocketAddr,
    pub identity: Identity,
    task: JoinHandle<()>,
}

impl Mitm {
    pub async fn start(real_phone: SocketAddr) -> Mitm {
        let identity = Identity::generate().unwrap();
        let listener = TcpListener::bind(("127.0.0.1", 0)).await.unwrap();
        let addr = listener.local_addr().unwrap();
        let server = server_config(&identity, Arc::new(|_| true)).unwrap();
        let outgoing = client_config(&identity, ServerTrust::AcceptAny).unwrap();
        let task = tokio::spawn(async move {
            let Ok((tcp, _)) = listener.accept().await else {
                return;
            };
            let Ok(mut desktop_side) = accept_tls(tcp, server, Duration::from_secs(5)).await else {
                return;
            };
            let Ok(mut phone_side) =
                connect_tls(real_phone, outgoing, Duration::from_secs(5)).await
            else {
                return;
            };
            let Ok(request) = read_frame(&mut desktop_side, MAX_FRAME_PRE_AUTH).await else {
                return;
            };
            if write_frame(&mut phone_side, &request, MAX_FRAME_PRE_AUTH)
                .await
                .is_err()
            {
                return;
            }
            let Ok(reply) = read_frame(&mut phone_side, MAX_FRAME_PRE_AUTH).await else {
                return;
            };
            let _ = write_frame(&mut desktop_side, &reply, MAX_FRAME_PRE_AUTH).await;
        });
        Mitm {
            addr,
            identity,
            task,
        }
    }
}

impl Drop for Mitm {
    fn drop(&mut self) {
        self.task.abort();
    }
}

impl Drop for FakePhone {
    fn drop(&mut self) {
        self.task.abort();
    }
}
