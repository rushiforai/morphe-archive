//! TLS 1.3 with mutual authentication and pinned fingerprints.
//!
//! Trust is by fingerprint only. There is no certificate chain and no host name check.
//! The handshake signature is always verified with the public key in the certificate.

use std::fmt;
use std::net::SocketAddr;
use std::sync::Arc;
use std::time::Duration;

use rustls::client::danger::{HandshakeSignatureValid, ServerCertVerified, ServerCertVerifier};
use rustls::crypto::{CryptoProvider, WebPkiSupportedAlgorithms};
use rustls::pki_types::{CertificateDer, PrivateKeyDer, PrivatePkcs8KeyDer, ServerName, UnixTime};
use rustls::server::danger::{ClientCertVerified, ClientCertVerifier};
use rustls::{
    ClientConfig, DigitallySignedStruct, DistinguishedName, ServerConfig, SignatureScheme,
};
use tokio::net::TcpStream;
use tokio_rustls::{client, server, TlsAcceptor, TlsConnector};

use crate::identity::Identity;
use crate::util::{ct_eq, sha256_hex};
use crate::{Error, Result};

/// Server name that the desktop sends. The phone does not use it.
pub const SERVER_NAME: &str = "clink.local";

const MISMATCH_TEXT: &str = "clink: certificate fingerprint mismatch";

/// How the client checks the certificate of the phone.
#[derive(Debug, Clone)]
pub enum ServerTrust {
    /// The fingerprint must equal this value (64 lowercase hex characters).
    Pinned(String),
    /// Accept any certificate. The caller must check the fingerprint later.
    ///
    /// Use this only for pairing. The pairing proof binds the fingerprint.
    /// A probe can also use it and then compare the fingerprint itself.
    AcceptAny,
}

/// Decides if a client certificate fingerprint is allowed (phone side).
pub type ClientAllow = Arc<dyn Fn(&str) -> bool + Send + Sync>;

// The ing provider is marked deprecated only because it has no post-quantum key exchange.
// This protocol uses ECDHE and ECDSA P-256. The ws-lc-rs provider needs a C toolchain on Windows.
#[allow(deprecated)]
fn provider() -> Arc<CryptoProvider> {
    Arc::new(rustls::crypto::ring::default_provider())
}

#[allow(deprecated)]
fn algorithms() -> WebPkiSupportedAlgorithms {
    rustls::crypto::ring::default_provider().signature_verification_algorithms
}

fn tls12_refused() -> rustls::Error {
    rustls::Error::General("TLS 1.2 is not allowed".into())
}

#[derive(Debug)]
struct PinnedServerVerifier {
    trust: ServerTrust,
    algs: WebPkiSupportedAlgorithms,
}

impl ServerCertVerifier for PinnedServerVerifier {
    fn verify_server_cert(
        &self,
        end_entity: &CertificateDer<'_>,
        _intermediates: &[CertificateDer<'_>],
        _server_name: &ServerName<'_>,
        _ocsp_response: &[u8],
        _now: UnixTime,
    ) -> std::result::Result<ServerCertVerified, rustls::Error> {
        if let ServerTrust::Pinned(expected) = &self.trust {
            let actual = sha256_hex(end_entity.as_ref());
            if !ct_eq(actual.as_bytes(), expected.as_bytes()) {
                return Err(rustls::Error::General(MISMATCH_TEXT.into()));
            }
        }
        Ok(ServerCertVerified::assertion())
    }

    fn verify_tls12_signature(
        &self,
        _message: &[u8],
        _cert: &CertificateDer<'_>,
        _dss: &DigitallySignedStruct,
    ) -> std::result::Result<HandshakeSignatureValid, rustls::Error> {
        Err(tls12_refused())
    }

    fn verify_tls13_signature(
        &self,
        message: &[u8],
        cert: &CertificateDer<'_>,
        dss: &DigitallySignedStruct,
    ) -> std::result::Result<HandshakeSignatureValid, rustls::Error> {
        rustls::crypto::verify_tls13_signature(message, cert, dss, &self.algs)
    }

    fn supported_verify_schemes(&self) -> Vec<SignatureScheme> {
        self.algs.supported_schemes()
    }
}

struct PinnedClientVerifier {
    allow: ClientAllow,
    algs: WebPkiSupportedAlgorithms,
}

impl fmt::Debug for PinnedClientVerifier {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str("PinnedClientVerifier")
    }
}

impl ClientCertVerifier for PinnedClientVerifier {
    fn root_hint_subjects(&self) -> &[DistinguishedName] {
        &[]
    }

    fn verify_client_cert(
        &self,
        end_entity: &CertificateDer<'_>,
        _intermediates: &[CertificateDer<'_>],
        _now: UnixTime,
    ) -> std::result::Result<ClientCertVerified, rustls::Error> {
        let fingerprint = sha256_hex(end_entity.as_ref());
        if (self.allow)(&fingerprint) {
            Ok(ClientCertVerified::assertion())
        } else {
            Err(rustls::Error::InvalidCertificate(
                rustls::CertificateError::UnknownIssuer,
            ))
        }
    }

    fn verify_tls12_signature(
        &self,
        _message: &[u8],
        _cert: &CertificateDer<'_>,
        _dss: &DigitallySignedStruct,
    ) -> std::result::Result<HandshakeSignatureValid, rustls::Error> {
        Err(tls12_refused())
    }

    fn verify_tls13_signature(
        &self,
        message: &[u8],
        cert: &CertificateDer<'_>,
        dss: &DigitallySignedStruct,
    ) -> std::result::Result<HandshakeSignatureValid, rustls::Error> {
        rustls::crypto::verify_tls13_signature(message, cert, dss, &self.algs)
    }

    fn supported_verify_schemes(&self) -> Vec<SignatureScheme> {
        self.algs.supported_schemes()
    }
}

fn identity_parts(identity: &Identity) -> (Vec<CertificateDer<'static>>, PrivateKeyDer<'static>) {
    let cert = CertificateDer::from(identity.cert_der().to_vec());
    let key = PrivateKeyDer::from(PrivatePkcs8KeyDer::from(identity.key_der().to_vec()));
    (vec![cert], key)
}

/// Build the client configuration: TLS 1.3 only, with our client certificate.
pub fn client_config(identity: &Identity, trust: ServerTrust) -> Result<Arc<ClientConfig>> {
    let (certs, key) = identity_parts(identity);
    let verifier = PinnedServerVerifier {
        trust,
        algs: algorithms(),
    };
    let config = ClientConfig::builder_with_provider(provider())
        .with_protocol_versions(&[&rustls::version::TLS13])
        .map_err(|e| Error::Tls(e.to_string()))?
        .dangerous()
        .with_custom_certificate_verifier(Arc::new(verifier))
        .with_client_auth_cert(certs, key)
        .map_err(|e| Error::Tls(e.to_string()))?;
    Ok(Arc::new(config))
}

/// Build the server configuration (phone side, also used by the test phone).
///
/// The server requires a client certificate. `allow` decides by fingerprint.
pub fn server_config(identity: &Identity, allow: ClientAllow) -> Result<Arc<ServerConfig>> {
    let (certs, key) = identity_parts(identity);
    let verifier = PinnedClientVerifier {
        allow,
        algs: algorithms(),
    };
    let config = ServerConfig::builder_with_provider(provider())
        .with_protocol_versions(&[&rustls::version::TLS13])
        .map_err(|e| Error::Tls(e.to_string()))?
        .with_client_cert_verifier(Arc::new(verifier))
        .with_single_cert(certs, key)
        .map_err(|e| Error::Tls(e.to_string()))?;
    Ok(Arc::new(config))
}

fn map_handshake_error(err: std::io::Error) -> Error {
    if err.to_string().contains(MISMATCH_TEXT) {
        Error::FingerprintMismatch
    } else {
        Error::Tls(err.to_string())
    }
}

/// Open a TCP connection and do the TLS handshake.
pub async fn connect_tls(
    addr: SocketAddr,
    config: Arc<ClientConfig>,
    timeout: Duration,
) -> Result<client::TlsStream<TcpStream>> {
    let attempt = async {
        let tcp = TcpStream::connect(addr).await?;
        tcp.set_nodelay(true)?;
        let name = ServerName::try_from(SERVER_NAME).expect("fixed name is valid");
        TlsConnector::from(config)
            .connect(name, tcp)
            .await
            .map_err(map_handshake_error)
    };
    tokio::time::timeout(timeout, attempt)
        .await
        .map_err(|_| Error::Timeout("TLS connect"))?
}

/// Accept one TLS connection on an accepted TCP stream.
pub async fn accept_tls(
    tcp: TcpStream,
    config: Arc<ServerConfig>,
    timeout: Duration,
) -> Result<server::TlsStream<TcpStream>> {
    tcp.set_nodelay(true)?;
    tokio::time::timeout(timeout, TlsAcceptor::from(config).accept(tcp))
        .await
        .map_err(|_| Error::Timeout("TLS accept"))?
        .map_err(|e| Error::Tls(e.to_string()))
}

/// Fingerprint of the certificate that the server showed to the client.
pub fn server_fingerprint(stream: &client::TlsStream<TcpStream>) -> Option<String> {
    let certs = stream.get_ref().1.peer_certificates()?;
    certs.first().map(|c| sha256_hex(c.as_ref()))
}

/// Fingerprint of the certificate that the client showed to the server.
pub fn client_fingerprint(stream: &server::TlsStream<TcpStream>) -> Option<String> {
    let certs = stream.get_ref().1.peer_certificates()?;
    certs.first().map(|c| sha256_hex(c.as_ref()))
}
