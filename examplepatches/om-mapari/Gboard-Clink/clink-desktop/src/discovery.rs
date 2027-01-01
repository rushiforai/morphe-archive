//! Find the phone: mDNS browse, and a probe of the local /24 as fallback.
//!
//! A discovery result is only a hint. The caller must check the pinned fingerprint.

use std::future::Future;
use std::net::{IpAddr, Ipv4Addr, SocketAddr, UdpSocket};
use std::pin::Pin;
use std::sync::Arc;
use std::time::{Duration, Instant};

use mdns_sd::{ServiceDaemon, ServiceEvent};
use tokio::sync::Semaphore;
use tokio::task::JoinSet;

use crate::identity::Identity;
use crate::transport::{client_config, connect_tls, server_fingerprint, ServerTrust};
use crate::util::ct_eq;
use crate::{Error, Result};

/// mDNS service type of the phone.
pub const SERVICE_TYPE: &str = "_clink._tcp.local.";

/// A boxed future (keeps the trait usable as `dyn`).
pub type BoxFuture<'a, T> = Pin<Box<dyn Future<Output = T> + Send + 'a>>;

/// A place where the phone can be.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Candidate {
    /// Socket address to try.
    pub addr: SocketAddr,
    /// Phone ID from the mDNS record, if known.
    pub phone_id: Option<String>,
}

/// A way to find the phone.
pub trait Discovery: Send + Sync {
    /// Find candidates. If `phone_id` is `Some`, return only that phone.
    fn find<'a>(
        &'a self,
        phone_id: Option<&'a str>,
        timeout: Duration,
    ) -> BoxFuture<'a, Result<Vec<Candidate>>>;
}

fn is_link_local_v6(ip: &std::net::Ipv6Addr) -> bool {
    (ip.segments()[0] & 0xffc0) == 0xfe80
}

/// Turn the data of one resolved mDNS record into candidates.
///
/// - The record must have `v=1`.
/// - If `wanted` is set, the `id` must be equal.
/// - IPv4 addresses come first. Link-local IPv6 addresses are skipped.
pub fn candidates_from_record(
    version: Option<&str>,
    id: Option<&str>,
    port: u16,
    addrs: impl IntoIterator<Item = IpAddr>,
    wanted: Option<&str>,
) -> Vec<Candidate> {
    if version != Some("1") {
        return Vec::new();
    }
    if let Some(wanted) = wanted {
        if id != Some(wanted) {
            return Vec::new();
        }
    }
    let mut v4 = Vec::new();
    let mut v6 = Vec::new();
    for ip in addrs {
        match ip {
            IpAddr::V4(_) => v4.push(ip),
            IpAddr::V6(v) if !is_link_local_v6(&v) => v6.push(ip),
            IpAddr::V6(_) => {}
        }
    }
    v4.sort();
    v6.sort();
    v4.into_iter()
        .chain(v6)
        .map(|ip| Candidate {
            addr: SocketAddr::new(ip, port),
            phone_id: id.map(str::to_owned),
        })
        .collect()
}

/// Browse `_clink._tcp.local.` with mDNS.
#[derive(Debug, Default, Clone, Copy)]
pub struct MdnsDiscovery;

impl Discovery for MdnsDiscovery {
    fn find<'a>(
        &'a self,
        phone_id: Option<&'a str>,
        timeout: Duration,
    ) -> BoxFuture<'a, Result<Vec<Candidate>>> {
        let wanted = phone_id.map(str::to_owned);
        Box::pin(async move {
            tokio::task::spawn_blocking(move || browse_blocking(wanted.as_deref(), timeout))
                .await
                .map_err(|e| Error::Discovery(e.to_string()))?
        })
    }
}

fn browse_blocking(wanted: Option<&str>, timeout: Duration) -> Result<Vec<Candidate>> {
    let daemon = ServiceDaemon::new().map_err(|e| Error::Discovery(e.to_string()))?;
    let receiver = daemon
        .browse(SERVICE_TYPE)
        .map_err(|e| Error::Discovery(e.to_string()))?;
    let deadline = Instant::now() + timeout;
    let mut found: Vec<Candidate> = Vec::new();
    loop {
        let left = deadline.saturating_duration_since(Instant::now());
        if left.is_zero() {
            break;
        }
        match receiver.recv_timeout(left) {
            Ok(ServiceEvent::ServiceResolved(info)) => {
                let addrs = info.get_addresses().iter().map(|a| a.to_ip_addr());
                let items = candidates_from_record(
                    info.get_property_val_str("v"),
                    info.get_property_val_str("id"),
                    info.get_port(),
                    addrs,
                    wanted,
                );
                for item in items {
                    if !found.contains(&item) {
                        found.push(item);
                    }
                }
                if wanted.is_some() && !found.is_empty() {
                    break;
                }
            }
            Ok(_) => {}
            Err(_) => break,
        }
    }
    let _ = daemon.shutdown();
    Ok(found)
}

/// The IPv4 address of the main network interface (no packet is sent).
pub fn local_ipv4() -> Option<Ipv4Addr> {
    let socket = UdpSocket::bind("0.0.0.0:0").ok()?;
    socket.connect("192.0.2.1:9").ok()?;
    match socket.local_addr().ok()?.ip() {
        IpAddr::V4(ip) if !ip.is_loopback() && !ip.is_unspecified() => Some(ip),
        _ => None,
    }
}

/// Probe hosts and ports. A host counts only if its certificate has the expected fingerprint.
///
/// The probe uses a fresh throw-away certificate. It does not show the real desktop certificate.
pub struct SubnetProbe {
    hosts: Vec<IpAddr>,
    ports: Vec<u16>,
    expected_fingerprint: String,
    connect_timeout: Duration,
    probe_identity: Identity,
}

impl SubnetProbe {
    /// Probe the given hosts and ports.
    pub fn new(hosts: Vec<IpAddr>, ports: Vec<u16>, expected_fingerprint: String) -> Result<Self> {
        Ok(Self {
            hosts,
            ports,
            expected_fingerprint,
            connect_timeout: Duration::from_millis(600),
            probe_identity: Identity::generate()?,
        })
    }

    /// Probe all 254 addresses of the /24 around `local` (except `local`).
    pub fn for_slash24(
        local: Ipv4Addr,
        ports: Vec<u16>,
        expected_fingerprint: String,
    ) -> Result<Self> {
        let [a, b, c, own] = local.octets();
        let hosts = (1..=254u8)
            .filter(|last| *last != own)
            .map(|last| IpAddr::V4(Ipv4Addr::new(a, b, c, last)))
            .collect();
        Self::new(hosts, ports, expected_fingerprint)
    }

    /// Change the TCP and TLS time limit for each target.
    pub fn with_connect_timeout(mut self, timeout: Duration) -> Self {
        self.connect_timeout = timeout;
        self
    }
}

impl Discovery for SubnetProbe {
    fn find<'a>(
        &'a self,
        _phone_id: Option<&'a str>,
        timeout: Duration,
    ) -> BoxFuture<'a, Result<Vec<Candidate>>> {
        Box::pin(async move {
            let config = client_config(&self.probe_identity, ServerTrust::AcceptAny)?;
            let limit = Arc::new(Semaphore::new(64));
            let mut tasks = JoinSet::new();
            for host in &self.hosts {
                for port in &self.ports {
                    let addr = SocketAddr::new(*host, *port);
                    let config = config.clone();
                    let limit = limit.clone();
                    let expected = self.expected_fingerprint.clone();
                    let connect_timeout = self.connect_timeout;
                    tasks.spawn(async move {
                        let _permit = limit.acquire_owned().await.ok()?;
                        let stream = connect_tls(addr, config, connect_timeout).await.ok()?;
                        let actual = server_fingerprint(&stream)?;
                        ct_eq(actual.as_bytes(), expected.as_bytes()).then_some(addr)
                    });
                }
            }
            let mut found: Vec<SocketAddr> = Vec::new();
            let collect = async {
                while let Some(result) = tasks.join_next().await {
                    if let Ok(Some(addr)) = result {
                        found.push(addr);
                    }
                }
            };
            // On timeout the unfinished tasks are dropped with the JoinSet.
            let _ = tokio::time::timeout(timeout, collect).await;
            found.sort();
            Ok(found
                .into_iter()
                .map(|addr| Candidate {
                    addr,
                    phone_id: None,
                })
                .collect())
        })
    }
}

/// Try several discovery methods in order. Return the first non-empty result.
pub struct FallbackChain {
    items: Vec<Box<dyn Discovery>>,
}

impl FallbackChain {
    /// Make a chain.
    pub fn new(items: Vec<Box<dyn Discovery>>) -> Self {
        Self { items }
    }
}

impl Discovery for FallbackChain {
    fn find<'a>(
        &'a self,
        phone_id: Option<&'a str>,
        timeout: Duration,
    ) -> BoxFuture<'a, Result<Vec<Candidate>>> {
        Box::pin(async move {
            let mut last_error = None;
            for item in &self.items {
                match item.find(phone_id, timeout).await {
                    Ok(found) if !found.is_empty() => return Ok(found),
                    Ok(_) => {}
                    Err(e) => last_error = Some(e),
                }
            }
            match last_error {
                Some(e) => Err(e),
                None => Ok(Vec::new()),
            }
        })
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn ip(text: &str) -> IpAddr {
        text.parse().unwrap()
    }

    #[test]
    fn record_filter_checks_version_and_id() {
        let addrs = || vec![ip("192.168.1.20")];
        let ok = candidates_from_record(Some("1"), Some("abc"), 4000, addrs(), Some("abc"));
        assert_eq!(ok.len(), 1);
        assert_eq!(ok[0].addr, "192.168.1.20:4000".parse().unwrap());
        assert!(candidates_from_record(Some("2"), Some("abc"), 4000, addrs(), None).is_empty());
        assert!(candidates_from_record(None, Some("abc"), 4000, addrs(), None).is_empty());
        assert!(
            candidates_from_record(Some("1"), Some("xyz"), 4000, addrs(), Some("abc")).is_empty()
        );
        assert!(candidates_from_record(Some("1"), None, 4000, addrs(), Some("abc")).is_empty());
        assert_eq!(
            candidates_from_record(Some("1"), Some("xyz"), 4000, addrs(), None).len(),
            1
        );
    }

    #[test]
    fn record_filter_orders_and_skips_addresses() {
        let found = candidates_from_record(
            Some("1"),
            Some("abc"),
            1,
            vec![
                ip("fe80::1"),
                ip("2001:db8::5"),
                ip("10.0.0.9"),
                ip("10.0.0.2"),
            ],
            None,
        );
        let addrs: Vec<String> = found.iter().map(|c| c.addr.to_string()).collect();
        assert_eq!(addrs, ["10.0.0.2:1", "10.0.0.9:1", "[2001:db8::5]:1"]);
    }

    #[test]
    fn slash24_has_253_hosts_and_skips_own_address() {
        let probe =
            SubnetProbe::for_slash24(Ipv4Addr::new(192, 168, 1, 7), vec![1234], "f".repeat(64))
                .unwrap();
        assert_eq!(probe.hosts.len(), 253);
        assert!(!probe.hosts.contains(&ip("192.168.1.7")));
        assert!(probe.hosts.contains(&ip("192.168.1.1")));
        assert!(probe.hosts.contains(&ip("192.168.1.254")));
    }
}
