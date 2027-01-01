//! End-to-end tests against a fake phone that speaks protocol v1.

mod support;

use std::net::{IpAddr, SocketAddr};
use std::sync::Arc;
use std::time::Duration;

use clink_desktop::client::{connect_paired, pair, resolve_and_connect};
use clink_desktop::discovery::{BoxFuture, Candidate, Discovery, SubnetProbe};
use clink_desktop::identity::Identity;
use clink_desktop::pairing::{PairingSecret, QrPayload};
use clink_desktop::proto::{read_frame, write_frame, Message, MAX_FRAME, MAX_FRAME_PRE_AUTH};
use clink_desktop::store::Store;
use clink_desktop::transport::{client_config, connect_tls, server_config, ServerTrust};
use clink_desktop::util::{b64u_encode, new_device_id, now_unix, random_bytes, sha256_hex};
use clink_desktop::{Error, Result};
use support::{FakePhone, Mitm, PhoneState};
use tokio::io::AsyncWriteExt;

const NAME: &str = "Test PC";
const WAIT: Duration = Duration::from_secs(2);

/// Discovery that returns fixed candidates (no network).
struct MockDiscovery(Vec<Candidate>);

impl Discovery for MockDiscovery {
    fn find<'a>(
        &'a self,
        phone_id: Option<&'a str>,
        _timeout: Duration,
    ) -> BoxFuture<'a, Result<Vec<Candidate>>> {
        let items = self.0.clone();
        let _ = phone_id;
        Box::pin(async move { Ok(items) })
    }
}

fn qr_for(desktop: &Identity, now: u64) -> QrPayload {
    QrPayload::new(desktop.device_id(), NAME, now).unwrap()
}

/// Start a phone, make a desktop, and open the pairing window for a fresh QR code.
async fn setup() -> (FakePhone, Identity, QrPayload, u64) {
    let now = now_unix();
    let phone = FakePhone::start_new().await;
    let desktop = Identity::generate().unwrap();
    let qr = qr_for(&desktop, now);
    phone.open_window(&qr.secret, qr.expires_at);
    (phone, desktop, qr, now)
}

#[tokio::test]
async fn successful_pairing_then_paired_session() {
    let (phone, desktop, qr, now) = setup().await;
    let record = pair(phone.addr, &desktop, NAME, &qr, now).await.unwrap();
    assert_eq!(record.fingerprint, phone.fingerprint());
    assert_eq!(record.phone_id, phone.phone_id());
    assert_eq!(record.last_addr, Some(phone.addr));
    assert_eq!(phone.paired_fingerprints(), vec![desktop.fingerprint()]);
    // The window is single use.
    assert!(phone
        .state
        .lock()
        .unwrap()
        .window
        .as_ref()
        .unwrap()
        .is_closed());

    // A paired connection works: HELLO, PING, and a text clip.
    let mut session = connect_paired(phone.addr, &desktop, NAME, &record)
        .await
        .unwrap();
    session.send(&Message::Ping { n: 7 }).await.unwrap();
    assert_eq!(
        session.recv_timeout(WAIT).await.unwrap(),
        Message::Pong { n: 7 }
    );
    let text = "hello clipboard";
    session
        .send(&Message::ClipText {
            id: "11111111-1111-4111-8111-111111111111".into(),
            origin: desktop.device_id().to_string(),
            hash: sha256_hex(text.as_bytes()),
            ts: 1,
            text: text.into(),
        })
        .await
        .unwrap();
    assert_eq!(
        session.recv_timeout(WAIT).await.unwrap(),
        Message::Ack {
            id: "11111111-1111-4111-8111-111111111111".into()
        }
    );
    assert_eq!(
        phone.state.lock().unwrap().received_texts,
        vec![text.to_string()]
    );
}

#[tokio::test]
async fn reconnect_refreshes_the_authenticated_phone_name_without_pairing_again() {
    let (phone, desktop, qr, now) = setup().await;
    let record = pair(phone.addr, &desktop, NAME, &qr, now).await.unwrap();
    let folder = tempfile::tempdir().unwrap();
    let store = Store::new(folder.path().join("paired-phone.json"));
    store.save(&record).unwrap();
    let new_name = "OnePlus 11R";
    phone.state.lock().unwrap().phone.phone_name = new_name.into();

    let session = resolve_and_connect(&MockDiscovery(vec![]), &store, &desktop, NAME, WAIT)
        .await
        .unwrap();
    assert_eq!(session.phone().phone_name, new_name);
    let updated = store.load().unwrap().unwrap();
    assert_eq!(updated.phone_name, new_name);
    assert_eq!(updated.phone_id, record.phone_id);
    assert_eq!(updated.fingerprint, record.fingerprint);
}

#[tokio::test]
async fn wrong_secret_is_rejected() {
    let now = now_unix();
    let phone = FakePhone::start_new().await;
    let desktop = Identity::generate().unwrap();
    let qr = qr_for(&desktop, now);
    // The phone has another secret than the QR code.
    phone.open_window(&PairingSecret::generate(), qr.expires_at);
    let err = pair(phone.addr, &desktop, NAME, &qr, now)
        .await
        .unwrap_err();
    assert!(
        matches!(&err, Error::PairingRejected(code) if code == "bad_proof"),
        "unexpected error: {err:?}"
    );
    assert!(phone.paired_fingerprints().is_empty());
    assert_eq!(
        phone
            .state
            .lock()
            .unwrap()
            .window
            .as_ref()
            .unwrap()
            .failed_attempts(),
        1
    );
}

#[tokio::test]
async fn window_closes_after_three_wrong_attempts() {
    let now = now_unix();
    let phone = FakePhone::start_new().await;
    let desktop = Identity::generate().unwrap();
    let good = qr_for(&desktop, now);
    // The window holds the secret of `good`. A guesser uses another secret.
    phone.open_window(&good.secret, good.expires_at);
    let guess = QrPayload::with_secret(
        PairingSecret::generate(),
        desktop.device_id(),
        NAME,
        good.expires_at,
    )
    .unwrap();
    for _ in 0..3 {
        assert!(pair(phone.addr, &desktop, NAME, &guess, now).await.is_err());
    }
    {
        let st = phone.state.lock().unwrap();
        let window = st.window.as_ref().unwrap();
        assert!(window.is_closed());
        assert_eq!(window.failed_attempts(), 3);
    }
    // Now even the right secret fails, because the window is closed.
    assert!(pair(phone.addr, &desktop, NAME, &good, now).await.is_err());
    assert!(phone.paired_fingerprints().is_empty());
}
#[tokio::test]
async fn expired_secret_is_rejected() {
    let (phone, desktop, qr, now) = setup().await;
    // The desktop refuses an expired QR code and does not connect.
    let late = qr.expires_at + 1;
    let err = pair(phone.addr, &desktop, NAME, &qr, late)
        .await
        .unwrap_err();
    assert!(matches!(err, Error::QrExpired));
    assert_eq!(phone.state.lock().unwrap().connections, 0);

    // The phone clock is past the expiry time. The phone refuses the connection.
    phone.set_now(qr.expires_at + 1);
    assert!(pair(phone.addr, &desktop, NAME, &qr, now).await.is_err());
    assert!(phone.paired_fingerprints().is_empty());
}

#[tokio::test]
async fn replayed_secret_is_rejected() {
    let (phone, desktop, qr, now) = setup().await;
    pair(phone.addr, &desktop, NAME, &qr, now).await.unwrap();

    // The same desktop sends the same QR secret again.
    let err = pair(phone.addr, &desktop, NAME, &qr, now)
        .await
        .unwrap_err();
    assert!(
        matches!(&err, Error::PairingRejected(code) if code == "no_window"),
        "unexpected error: {err:?}"
    );

    // Another desktop that copied the QR secret also fails.
    let other = Identity::generate().unwrap();
    let copied =
        QrPayload::with_secret(qr.secret.clone(), other.device_id(), "Copy", qr.expires_at)
            .unwrap();
    assert!(pair(phone.addr, &other, "Copy", &copied, now)
        .await
        .is_err());
    assert_eq!(phone.paired_fingerprints(), vec![desktop.fingerprint()]);
}

#[tokio::test]
async fn relaying_man_in_the_middle_cannot_pair() {
    let (phone, desktop, qr, now) = setup().await;
    let mitm = Mitm::start(phone.addr).await;
    // The desktop connects to the man in the middle (a fake address from discovery).
    let err = pair(mitm.addr, &desktop, NAME, &qr, now).await.unwrap_err();
    assert!(
        matches!(err, Error::PairingRejected(_) | Error::ProofMismatch),
        "unexpected error: {err:?}"
    );
    // The phone did not pair anyone.
    assert!(phone.paired_fingerprints().is_empty());
}

#[tokio::test]
async fn fake_phone_without_the_secret_is_rejected_by_the_desktop() {
    let now = now_unix();
    let desktop = Identity::generate().unwrap();
    let qr = qr_for(&desktop, now);
    let rogue = Identity::generate().unwrap();
    let listener = tokio::net::TcpListener::bind("127.0.0.1:0").await.unwrap();
    let addr = listener.local_addr().unwrap();
    let config = server_config(&rogue, Arc::new(|_| true)).unwrap();
    tokio::spawn(async move {
        let (tcp, _) = listener.accept().await.unwrap();
        let mut stream = clink_desktop::transport::accept_tls(tcp, config, WAIT)
            .await
            .unwrap();
        let _request = read_frame(&mut stream, MAX_FRAME_PRE_AUTH).await.unwrap();
        // The rogue phone has no secret. It sends a random proof.
        let reply = Message::PairOk {
            v: 1,
            phone_id: new_device_id(),
            phone_name: "Rogue".into(),
            nonce_p: b64u_encode(&random_bytes::<16>()),
            proof_p: b64u_encode(&random_bytes::<32>()),
        };
        write_frame(&mut stream, &reply, MAX_FRAME_PRE_AUTH)
            .await
            .unwrap();
    });
    let err = pair(addr, &desktop, NAME, &qr, now).await.unwrap_err();
    assert!(
        matches!(err, Error::ProofMismatch),
        "unexpected error: {err:?}"
    );
}

#[tokio::test]
async fn different_certificate_after_pairing_is_rejected() {
    let (phone, desktop, qr, now) = setup().await;
    let record = pair(phone.addr, &desktop, NAME, &qr, now).await.unwrap();

    // Another phone with another certificate listens on another address.
    let impostor = FakePhone::start_new().await;
    let err = connect_paired(impostor.addr, &desktop, NAME, &record)
        .await
        .err()
        .expect("must fail");
    assert!(
        matches!(err, Error::FingerprintMismatch),
        "unexpected error: {err:?}"
    );
    // The desktop sent no frame to the impostor.
    assert_eq!(impostor.state.lock().unwrap().frames_read, 0);
}

#[tokio::test]
async fn reconnects_after_the_phone_moves_to_another_port() {
    let (phone, desktop, qr, now) = setup().await;
    let record = pair(phone.addr, &desktop, NAME, &qr, now).await.unwrap();
    let dir = tempfile::tempdir().unwrap();
    let store = Store::new(dir.path().join("paired-phone.json"));
    store.save(&record).unwrap();

    // The phone stops and comes back with the same identity on a new port.
    let identity = phone.identity.clone();
    let state = phone.state.clone();
    let old_addr = phone.addr;
    phone.stop();
    let moved = FakePhone::start(identity, state, 0).await;
    assert_ne!(moved.addr, old_addr);

    let discovery = MockDiscovery(vec![
        Candidate {
            addr: "127.0.0.1:9".parse().unwrap(), // nothing listens here
            phone_id: None,
        },
        Candidate {
            addr: moved.addr,
            phone_id: Some(moved.phone_id()),
        },
    ]);
    let mut session = resolve_and_connect(&discovery, &store, &desktop, NAME, WAIT)
        .await
        .unwrap();
    assert_eq!(session.phone().last_addr, Some(moved.addr));
    assert_eq!(store.load().unwrap().unwrap().last_addr, Some(moved.addr));
    session.send(&Message::Ping { n: 1 }).await.unwrap();
    assert_eq!(
        session.recv_timeout(WAIT).await.unwrap(),
        Message::Pong { n: 1 }
    );
}

#[tokio::test]
async fn discovery_skips_an_impostor_and_finds_the_real_phone() {
    let (phone, desktop, qr, now) = setup().await;
    let record = pair(phone.addr, &desktop, NAME, &qr, now).await.unwrap();
    let dir = tempfile::tempdir().unwrap();
    let store = Store::new(dir.path().join("p.json"));
    let mut stale = record.clone();
    stale.last_addr = None;
    store.save(&stale).unwrap();

    let impostor = FakePhone::start_new().await;
    let discovery = MockDiscovery(vec![
        Candidate {
            addr: impostor.addr,
            phone_id: None,
        },
        Candidate {
            addr: phone.addr,
            phone_id: None,
        },
    ]);
    let session = resolve_and_connect(&discovery, &store, &desktop, NAME, WAIT)
        .await
        .unwrap();
    assert_eq!(session.phone().last_addr, Some(phone.addr));
    assert_eq!(impostor.state.lock().unwrap().frames_read, 0);
}

#[tokio::test]
async fn unknown_client_certificate_is_rejected_outside_the_pairing_window() {
    let phone = FakePhone::start_new().await; // no window is open
    let stranger = Identity::generate().unwrap();
    // The desktop knows the phone fingerprint, but the phone does not know the desktop.
    let record = clink_desktop::store::PairedPhone {
        phone_id: phone.phone_id(),
        phone_name: "x".into(),
        fingerprint: phone.fingerprint(),
        last_addr: None,
        paired_at: 0,
    };
    let result = connect_paired(phone.addr, &stranger, NAME, &record).await;
    assert!(result.is_err(), "the phone must not accept the stranger");
    assert!(phone.paired_fingerprints().is_empty());
    assert_eq!(phone.state.lock().unwrap().frames_read, 0);

    // Pairing without a window fails too.
    let qr = qr_for(&stranger, now_unix());
    assert!(pair(phone.addr, &stranger, NAME, &qr, now_unix())
        .await
        .is_err());
}

#[tokio::test]
async fn unpaired_client_can_send_only_pair_request() {
    let (phone, desktop, _qr, _now) = setup().await; // window is open
    let config = client_config(&desktop, ServerTrust::AcceptAny).unwrap();
    let mut stream = connect_tls(phone.addr, config, WAIT).await.unwrap();
    write_frame(&mut stream, &Message::Ping { n: 1 }, MAX_FRAME)
        .await
        .unwrap();
    assert!(read_frame(&mut stream, MAX_FRAME).await.is_err());
    wait_until(|| phone.state.lock().unwrap().dropped_unpaired_first_frames == 1).await;
    assert!(phone.paired_fingerprints().is_empty());
}

#[tokio::test]
async fn oversized_first_frame_is_rejected() {
    let (phone, desktop, _qr, _now) = setup().await;
    let config = client_config(&desktop, ServerTrust::AcceptAny).unwrap();
    let mut stream = connect_tls(phone.addr, config, WAIT).await.unwrap();
    // Announce 5000 bytes. The limit before authentication is 4096.
    stream.write_all(&5000u32.to_be_bytes()).await.unwrap();
    stream.write_all(&[b'x'; 64]).await.unwrap();
    stream.flush().await.unwrap();
    assert!(read_frame(&mut stream, MAX_FRAME).await.is_err());
    wait_until(|| phone.state.lock().unwrap().oversized_first_frames == 1).await;
    assert!(phone.paired_fingerprints().is_empty());
}

#[tokio::test]
async fn malformed_json_first_frame_is_rejected() {
    let (phone, desktop, _qr, _now) = setup().await;
    let config = client_config(&desktop, ServerTrust::AcceptAny).unwrap();
    let mut stream = connect_tls(phone.addr, config, WAIT).await.unwrap();
    let garbage = b"{not json";
    stream
        .write_all(&(garbage.len() as u32).to_be_bytes())
        .await
        .unwrap();
    stream.write_all(garbage).await.unwrap();
    stream.flush().await.unwrap();
    assert!(read_frame(&mut stream, MAX_FRAME).await.is_err());
    wait_until(|| phone.state.lock().unwrap().malformed_first_frames == 1).await;
    assert!(phone.paired_fingerprints().is_empty());
}

#[tokio::test]
async fn revoke_removes_the_pairing_on_the_phone() {
    let (phone, desktop, qr, now) = setup().await;
    let record = pair(phone.addr, &desktop, NAME, &qr, now).await.unwrap();
    let mut session = connect_paired(phone.addr, &desktop, NAME, &record)
        .await
        .unwrap();
    session
        .send(&Message::Revoke { reason: None })
        .await
        .unwrap();
    wait_until(|| phone.paired_fingerprints().is_empty()).await;
    // The phone does not accept this desktop any more.
    assert!(connect_paired(phone.addr, &desktop, NAME, &record)
        .await
        .is_err());
}

#[tokio::test]
async fn subnet_probe_finds_the_pinned_phone_only() {
    let (phone, _desktop, _qr, _now) = setup().await;
    let hosts: Vec<IpAddr> = vec!["127.0.0.1".parse().unwrap()];
    let closed_port = 9u16;
    let probe = SubnetProbe::new(
        hosts.clone(),
        vec![closed_port, phone.addr.port()],
        phone.fingerprint(),
    )
    .unwrap()
    .with_connect_timeout(Duration::from_millis(800));
    let found = probe.find(None, Duration::from_secs(5)).await.unwrap();
    assert_eq!(
        found.iter().map(|c| c.addr).collect::<Vec<SocketAddr>>(),
        vec![phone.addr]
    );

    // A different fingerprint finds nothing.
    let wrong = SubnetProbe::new(hosts, vec![phone.addr.port()], sha256_hex(b"other"))
        .unwrap()
        .with_connect_timeout(Duration::from_millis(800));
    assert!(wrong
        .find(None, Duration::from_secs(5))
        .await
        .unwrap()
        .is_empty());
}

#[tokio::test]
async fn state_helper_makes_unique_phones() {
    let a = PhoneState::new();
    let b = PhoneState::new();
    assert_ne!(
        a.lock().unwrap().phone.phone_id,
        b.lock().unwrap().phone.phone_id
    );
}

/// Real mDNS on the local network. It needs multicast, so it is ignored by default.
/// Run it with: `cargo test -- --ignored real_mdns`.
#[tokio::test]
#[ignore]
async fn real_mdns_advertise_and_browse() {
    use clink_desktop::discovery::{MdnsDiscovery, SERVICE_TYPE};
    use mdns_sd::{ServiceDaemon, ServiceInfo};
    use std::collections::HashMap;

    let phone = FakePhone::start_new().await;
    let phone_id = phone.phone_id();
    let mut props = HashMap::new();
    props.insert("v".to_string(), "1".to_string());
    props.insert("id".to_string(), phone_id.clone());
    let info = ServiceInfo::new(
        SERVICE_TYPE,
        "testinst",
        "clink-test-host.local.",
        "",
        phone.addr.port(),
        props,
    )
    .unwrap()
    .enable_addr_auto();
    let daemon = ServiceDaemon::new().unwrap();
    daemon.register(info).unwrap();

    let found = MdnsDiscovery
        .find(Some(&phone_id), Duration::from_secs(10))
        .await
        .unwrap();
    assert!(
        found.iter().any(|c| c.addr.port() == phone.addr.port()),
        "not found: {found:?}"
    );
    let _ = daemon.shutdown();
}

async fn wait_until(mut condition: impl FnMut() -> bool) {
    for _ in 0..100 {
        if condition() {
            return;
        }
        tokio::time::sleep(Duration::from_millis(20)).await;
    }
    panic!("condition not met in time");
}
